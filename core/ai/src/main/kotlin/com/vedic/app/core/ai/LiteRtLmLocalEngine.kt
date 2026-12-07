package com.vedic.app.core.ai

import android.app.ActivityManager
import android.content.Context
import android.os.StatFs
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import com.vedic.app.core.network.AiClientException
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

object LiteRtModelCatalog {
    val recommendedModels: List<RecommendedLiteRtModel> = listOf(
        RecommendedLiteRtModel(
            id = "gemma-3-1b-it",
            displayName = "Gemma 3 1B Instruct (.litertlm)",
            minRamGb = 4,
            approxSizeLabel = "~650 MB",
            sourceHint = "Hugging Face litert-community/Gemma3-1B-IT",
        ),
        RecommendedLiteRtModel(
            id = "gemma-3n-e2b-it",
            displayName = "Gemma 3n E2B Instruct (.litertlm)",
            minRamGb = 6,
            approxSizeLabel = "~2.1 GB",
            sourceHint = "Hugging Face google/gemma-3n-E2B-it-litert-lm",
        ),
        RecommendedLiteRtModel(
            id = "qwen2.5-1.5b-it",
            displayName = "Qwen 2.5 1.5B Instruct (.litertlm)",
            minRamGb = 4,
            approxSizeLabel = "~980 MB",
            sourceHint = "Hugging Face litert-community/Qwen2.5-1.5B-Instruct",
        ),
        RecommendedLiteRtModel(
            id = "phi-4-mini-it",
            displayName = "Phi-4 Mini Instruct (.litertlm)",
            minRamGb = 6,
            approxSizeLabel = "~2.4 GB",
            sourceHint = "Hugging Face litert-community/Phi-4-mini-instruct",
        ),
    )
}

@Singleton
class LiteRtLmLocalEngine @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "vedic-litertlm-engine").apply { isDaemon = true }
    }
    private val engineDispatcher = executor.asCoroutineDispatcher()
    private val scope = CoroutineScope(SupervisorJob() + engineDispatcher)
    private val mutex = Mutex()
    private val busy = AtomicBoolean(false)

    private var engine: Engine? = null
    private var conversation: Conversation? = null
    private var loadedModelPath: String? = null
    private var loadedSystemPrompt: String? = null
    private val _activeLoadedModelPath = MutableStateFlow<String?>(null)
    val activeLoadedModelPath: StateFlow<String?> = _activeLoadedModelPath.asStateFlow()

    fun inspectDeviceCapabilities(): DeviceAiCapability {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val totalRamGb = memInfo.totalMem.toDouble() / (1024.0 * 1024.0 * 1024.0)

        val modelsDir = modelStorageDirectory().apply { mkdirs() }
        val statFs = StatFs(modelsDir.absolutePath)
        val availMb = (statFs.availableBlocksLong * statFs.blockSizeLong) / (1024L * 1024L)

        return DeviceAiCapability(
            totalRamGb = totalRamGb,
            availableStorageMb = availMb,
            summary = "Device RAM: %.1f GB · Free Model Storage: %,d MB".format(totalRamGb, availMb),
        )
    }

    fun modelStorageDirectory(): File = File(context.filesDir, "litert_models").apply { mkdirs() }

    suspend fun importModelFromStream(
        displayFileName: String,
        inputStream: InputStream,
    ): ImportedModelFile = withContext(kotlinx.coroutines.Dispatchers.IO) {
        if (displayFileName.endsWith(".gguf", ignoreCase = true)) {
            throw IllegalArgumentException(
                "GGUF models run through a local Ollama or llama.cpp server. Configure your local server URL under Local Servers, or import a .litertlm / .task bundle for direct on-device LiteRT-LM execution.",
            )
        }
        val safeName = displayFileName
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "model_${System.currentTimeMillis()}.litertlm" }
        val target = File(modelStorageDirectory(), safeName)
        val digest = MessageDigest.getInstance("SHA-256")
        var totalBytes = 0L

        inputStream.use { input ->
            target.outputStream().use { out ->
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val read = input.read(buffer)
                    if (read <= 0) break
                    digest.update(buffer, 0, read)
                    out.write(buffer, 0, read)
                    totalBytes += read
                }
            }
        }

        if (totalBytes <= 0L) {
            target.delete()
            throw IllegalArgumentException("Selected .litertlm file is empty.")
        }

        val shaHex = digest.digest().joinToString("") { "%02x".format(it) }
        ImportedModelFile(
            filePath = target.absolutePath,
            sizeBytes = totalBytes,
            sha256 = shaHex,
        )
    }

    suspend fun preloadModel(
        modelPath: String,
        preferredBackend: LiteRtBackendPreference,
        topK: Int = 20,
        topP: Double = 0.92,
        temperature: Double = 0.45,
    ) {
        val modelFile = File(modelPath)
        if (!modelFile.exists() || !modelFile.isFile) {
            throw AiClientException.ConnectivityError(
                "On-device LiteRT-LM model file not found at $modelPath.",
            )
        }
        withContext(engineDispatcher) {
            mutex.withLock {
                ensureInitializedLocked(
                    modelPath = modelFile.absolutePath,
                    preferredBackend = preferredBackend,
                    systemPrompt = "You are Vedic AI, a grounded Sanatan Dharma scripture study assistant.",
                    topK = topK,
                    topP = topP,
                    temperature = temperature,
                )
            }
        }
    }

    fun streamCompletion(
        modelPath: String,
        preferredBackend: LiteRtBackendPreference,
        systemPrompt: String,
        userPrompt: String,
        topK: Int = 20,
        topP: Double = 0.92,
        temperature: Double = 0.45,
    ): Flow<String> = flow {
        val modelFile = File(modelPath)
        if (!modelFile.exists() || !modelFile.isFile) {
            throw AiClientException.ConnectivityError(
                "On-device LiteRT-LM model file not found at $modelPath. Import or download a .litertlm model first.",
            )
        }

        mutex.withLock {
            ensureInitializedLocked(
                modelPath = modelFile.absolutePath,
                preferredBackend = preferredBackend,
                systemPrompt = systemPrompt,
                topK = topK,
                topP = topP,
                temperature = temperature,
            )
            val conv = checkNotNull(conversation)
            busy.set(true)
            try {
                conv.sendMessageAsync(userPrompt).collect { chunk ->
                    val piece = chunk.toString()
                    if (piece.isNotEmpty()) emit(piece)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                throw AiClientException.ServerError(500, e.message ?: "LiteRT-LM inference failed")
            } finally {
                busy.set(false)
            }
        }
    }.flowOn(engineDispatcher)

    private suspend fun ensureInitializedLocked(
        modelPath: String,
        preferredBackend: LiteRtBackendPreference,
        systemPrompt: String,
        topK: Int,
        topP: Double,
        temperature: Double,
    ) {
        if (engine != null && conversation != null && loadedModelPath == modelPath && loadedSystemPrompt == systemPrompt) {
            return
        }
        val sampler = SamplerConfig(
            topK = topK.coerceIn(1, 100),
            topP = topP.coerceIn(0.1, 1.0),
            temperature = temperature.coerceIn(0.0, 1.5),
        )
        if (engine != null && loadedModelPath == modelPath) {
            while (busy.get()) {
                conversation?.cancelProcess()
                delay(50)
            }
            conversation?.close()
            conversation = checkNotNull(engine).createConversation(
                ConversationConfig(
                    systemInstruction = Contents.of(systemPrompt),
                    samplerConfig = sampler,
                ),
            )
            loadedSystemPrompt = systemPrompt
            return
        }

        releaseLocked()

        val cachePath = context.cacheDir.absolutePath
        val primaryBackend = if (preferredBackend == LiteRtBackendPreference.GPU) Backend.GPU() else Backend.CPU()
        var createdEngine: Engine? = null
        try {
            val candidate = Engine(
                EngineConfig(
                    modelPath = modelPath,
                    backend = primaryBackend,
                    cacheDir = cachePath,
                ),
            )
            candidate.initialize()
            createdEngine = candidate
        } catch (gpuFailure: Exception) {
            if (preferredBackend == LiteRtBackendPreference.GPU) {
                val cpuFallback = Engine(
                    EngineConfig(
                        modelPath = modelPath,
                        backend = Backend.CPU(),
                        cacheDir = cachePath,
                    ),
                )
                cpuFallback.initialize()
                createdEngine = cpuFallback
            } else {
                throw AiClientException.ConnectivityError(
                    "Unable to initialize LiteRT-LM engine: ${gpuFailure.message}",
                    gpuFailure,
                )
            }
        }

        engine = createdEngine
        conversation = createdEngine.createConversation(
            ConversationConfig(
                systemInstruction = Contents.of(systemPrompt),
                samplerConfig = sampler,
            ),
        )
        loadedModelPath = modelPath
        loadedSystemPrompt = systemPrompt
        _activeLoadedModelPath.value = modelPath
    }

    suspend fun cancelAndRelease() {
        withContext(scope.coroutineContext) {
            mutex.withLock {
                releaseLocked()
            }
        }
    }

    private suspend fun releaseLocked() {
        while (busy.get()) {
            conversation?.cancelProcess()
            delay(100)
        }
        conversation?.close()
        conversation = null
        engine?.close()
        engine = null
        loadedModelPath = null
        loadedSystemPrompt = null
        _activeLoadedModelPath.value = null
    }
}

data class ImportedModelFile(
    val filePath: String,
    val sizeBytes: Long,
    val sha256: String,
)
