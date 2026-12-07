package com.vedic.app.feature.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.ai.AiProviderKind
import com.vedic.app.core.ai.AiProviderProfile
import com.vedic.app.core.ai.AiRepository
import com.vedic.app.core.ai.DeviceAiCapability
import com.vedic.app.core.ai.LiteRtBackendPreference
import com.vedic.app.core.ai.LiteRtModelCatalog
import com.vedic.app.core.ai.LocalAiModelInfo
import com.vedic.app.core.ai.ProviderConnectionCheckResult
import com.vedic.app.core.ai.RecommendedLiteRtModel
import com.vedic.app.core.datastore.EncryptedCredentialStore
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.AiInferencePreferences
import com.vedic.app.data.learning.LearningRepository
import com.vedic.app.data.notes.BackupVerificationSummary
import com.vedic.app.data.notes.NotesBackupSerializer
import com.vedic.app.data.notes.NotesRepository
import com.vedic.app.data.scripture.ContentPackInstaller
import com.vedic.app.data.scripture.PackCatalogEntry
import com.vedic.app.data.scripture.PackInstallState
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.ScriptureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.InputStream
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

data class SettingsStorageUiState(
    val bundledScriptures: List<ScriptureDetailModel> = emptyList(),
    val packCatalog: List<PackCatalogEntry> = emptyList(),
    val installStates: Map<String, PackInstallState> = emptyMap(),
    val cacheSizeBytes: Long = 0L,
    val statusBanner: String? = null,
)

@HiltViewModel
class SettingsStorageViewModel @Inject constructor(
    scriptureRepository: ScriptureRepository,
    private val packInstaller: ContentPackInstaller,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    private val catalogFlow = flow { emit(packInstaller.loadCatalog()) }
    private val cacheRefreshTrigger = MutableStateFlow(0)
    private val statusBanner = MutableStateFlow<String?>(null)

    private val cacheBytesFlow = combine(cacheRefreshTrigger, packInstaller.installStates) { _, _ ->
        withContext(Dispatchers.IO) { computeDirectorySize(context.cacheDir) }
    }

    val uiState: StateFlow<SettingsStorageUiState> = combine(
        scriptureRepository.observeBundledScriptures(),
        catalogFlow,
        packInstaller.installStates,
        cacheBytesFlow,
        statusBanner,
    ) { scriptures, catalog, states, cacheBytes, banner ->
        SettingsStorageUiState(
            bundledScriptures = scriptures,
            packCatalog = catalog,
            installStates = states,
            cacheSizeBytes = cacheBytes,
            statusBanner = banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsStorageUiState(),
    )

    fun installBundledPack(packId: String) {
        viewModelScope.launch {
            val result = packInstaller.installBundledAssetPack(packId)
            statusBanner.value = result.fold(
                onSuccess = { "Installed ${it.scriptureId} (${it.verseCount} passages)" },
                onFailure = { it.message ?: "Pack installation failed" },
            )
            cacheRefreshTrigger.value += 1
        }
    }

    fun importPackFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = packInstaller.installFromSafUri(uri)
            statusBanner.value = result.fold(
                onSuccess = { "Imported ${it.scriptureId} (${it.verseCount} passages)" },
                onFailure = { it.message ?: "Pack import failed" },
            )
            cacheRefreshTrigger.value += 1
        }
    }

    fun clearTemporaryCache() {
        viewModelScope.launch {
            val deletedBytes = withContext(Dispatchers.IO) {
                val before = computeDirectorySize(context.cacheDir)
                context.cacheDir.listFiles().orEmpty().forEach { child ->
                    if (child.isDirectory) child.deleteRecursively() else child.delete()
                }
                val after = computeDirectorySize(context.cacheDir)
                (before - after).coerceAtLeast(0L)
            }
            cacheRefreshTrigger.value += 1
            statusBanner.value = "Cleared ${formatBytes(deletedBytes)} of temporary cache"
        }
    }

    fun dismissBanner() {
        statusBanner.value = null
    }
}

data class StorageUsageBreakdown(
    val corpusDbBytes: Long = 0L,
    val userDbBytes: Long = 0L,
    val localModelsBytes: Long = 0L,
    val cacheBytes: Long = 0L,
) {
    val totalBytes: Long get() = corpusDbBytes + userDbBytes + localModelsBytes + cacheBytes
}

data class SettingsBackupUiState(
    val activeNotesCount: Int = 0,
    val notebooksCount: Int = 0,
    val bookmarksCount: Int = 0,
    val highlightsCount: Int = 0,
    val savedWordsCount: Int = 0,
    val aiConversationsCount: Int = 0,
    val allowAiConversationExport: Boolean = false,
    val storageUsage: StorageUsageBreakdown = StorageUsageBreakdown(),
    val lastVerificationSummary: BackupVerificationSummary? = null,
    val statusBanner: String? = null,
)

@HiltViewModel
class SettingsBackupViewModel @Inject constructor(
    private val notesRepository: NotesRepository,
    private val learningRepository: LearningRepository,
    private val aiRepository: AiRepository,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    private val allowAiExportFlow = MutableStateFlow(false)
    private val verificationSummaryFlow = MutableStateFlow<BackupVerificationSummary?>(null)
    private val storageRefreshTick = MutableStateFlow(0)
    private val statusBanner = MutableStateFlow<String?>(null)

    private val storageUsageFlow = storageRefreshTick.combine(notesRepository.observeActiveNotes()) { _, _ ->
        withContext(Dispatchers.IO) {
            StorageUsageBreakdown(
                corpusDbBytes = dbSize("vedic_corpus.db"),
                userDbBytes = dbSize("vedic_user.db"),
                localModelsBytes = computeDirectorySize(File(context.filesDir, "litert_models")),
                cacheBytes = computeDirectorySize(context.cacheDir),
            )
        }
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<SettingsBackupUiState> = combine(
        notesRepository.observeActiveNotes(),
        notesRepository.observeNotebooks(),
        notesRepository.observeBookmarks(),
        notesRepository.observeHighlights(),
        learningRepository.observeVocabulary(),
        aiRepository.observeConversations(),
        allowAiExportFlow,
        storageUsageFlow,
        verificationSummaryFlow,
        statusBanner,
    ) { values ->
        SettingsBackupUiState(
            activeNotesCount = (values[0] as List<*>).size,
            notebooksCount = (values[1] as List<*>).size,
            bookmarksCount = (values[2] as List<*>).size,
            highlightsCount = (values[3] as List<*>).size,
            savedWordsCount = (values[4] as List<*>).size,
            aiConversationsCount = (values[5] as List<*>).size,
            allowAiConversationExport = values[6] as Boolean,
            storageUsage = values[7] as StorageUsageBreakdown,
            lastVerificationSummary = values[8] as BackupVerificationSummary?,
            statusBanner = values[9] as String?,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsBackupUiState(),
    )

    fun setAllowAiConversationExport(enabled: Boolean) {
        allowAiExportFlow.value = enabled
    }

    fun refreshStorageUsage() {
        storageRefreshTick.value += 1
    }

    suspend fun buildPlainJsonBackup(): String =
        NotesBackupSerializer.encodeJson(notesRepository.exportPayload())

    suspend fun buildMarkdownZipBackup(): ByteArray =
        NotesBackupSerializer.encodeMarkdownZip(notesRepository.exportPayload())

    suspend fun buildHtmlBackup(): String =
        NotesBackupSerializer.encodeHtml(notesRepository.exportPayload())

    suspend fun buildBookmarksJsonBackup(): String =
        NotesBackupSerializer.encodeBookmarksJson(notesRepository.exportPayload())

    suspend fun buildHighlightsJsonBackup(): String =
        NotesBackupSerializer.encodeHighlightsJson(notesRepository.exportPayload())

    suspend fun buildStudyMaterialsJsonBackup(): String {
        val vocab = learningRepository.observeVocabulary().first()
        val plans = learningRepository.observeStructuredReadingPlans().first()
        val pretty = Json { prettyPrint = true }
        val root = buildJsonObject {
            put("exportedAtEpochMs", System.currentTimeMillis())
            put("vocabularyCount", vocab.size)
            put(
                "vocabulary",
                buildJsonArray {
                    vocab.forEach { w ->
                        addJsonObject {
                            put("id", w.id)
                            put("wordDeva", w.wordDeva)
                            put("odiaScript", w.odiaScript)
                            put("iast", w.iast)
                            put("meaningEn", w.meaningEn)
                            w.meaningOr?.let { put("meaningOr", it) }
                            w.meaningHi?.let { put("meaningHi", it) }
                            w.passageUrn?.let { put("passageUrn", it) }
                            put("easeFactor", w.easeFactor)
                            put("intervalDays", w.intervalDays)
                            put("repetitions", w.repetitions)
                            put("dueEpochMs", w.dueEpochMs)
                        }
                    }
                },
            )
            put(
                "readingPlans",
                buildJsonArray {
                    plans.forEach { p ->
                        addJsonObject {
                            put("id", p.id)
                            put("title", p.title)
                            put("completedSteps", p.completedCount)
                            put("totalSteps", p.steps.size)
                        }
                    }
                },
            )
        }
        return pretty.encodeToString(kotlinx.serialization.json.JsonObject.serializer(), root)
    }

    suspend fun buildAiConversationsJsonBackup(): String =
        aiRepository.exportConversationsJson()

    suspend fun buildEncryptedVaultBackup(passphrase: CharArray): ByteArray =
        notesRepository.exportEncryptedBackup(passphrase)

    fun verifyBackupBytes(
        bytes: ByteArray,
        passphrase: CharArray?,
        sandboxDir: File,
    ) {
        viewModelScope.launch {
            runCatching {
                if (NotesBackupSerializer.isEncryptedBackupBytes(bytes)) {
                    val pass = passphrase ?: throw IllegalArgumentException("Passphrase required for encrypted .vedicbackup verification.")
                    notesRepository.verifyEncryptedBackup(bytes, pass, sandboxDir)
                } else {
                    val payload = NotesBackupSerializer.decodeJson(bytes.decodeToString())
                    NotesBackupSerializer.summarize(payload, isEncrypted = false)
                }
            }.onSuccess { summary ->
                verificationSummaryFlow.value = summary
                statusBanner.value = "Backup verified: ${summary.noteCount} notes, ${summary.bookmarkCount} bookmarks, ${summary.highlightCount} highlights (no local data modified)."
            }.onFailure { err ->
                verificationSummaryFlow.value = null
                statusBanner.value = "Verification failed: ${err.message ?: "invalid or corrupted archive"}"
            }
        }
    }

    fun importBackupBytes(
        bytes: ByteArray,
        passphrase: CharArray?,
        sandboxDir: File,
    ) {
        viewModelScope.launch {
            runCatching {
                if (passphrase != null) {
                    notesRepository.importEncryptedBackup(bytes, passphrase, sandboxDir)
                } else {
                    val payload = NotesBackupSerializer.decodeJson(bytes.decodeToString())
                    notesRepository.importPayload(payload)
                }
            }.onSuccess {
                refreshStorageUsage()
                statusBanner.value = "Backup restored cleanly without losing schema compatibility."
            }.onFailure { err ->
                statusBanner.value = "Restore failed: ${err.message ?: "invalid backup"}"
            }
        }
    }

    fun reportStatus(message: String) {
        statusBanner.value = message
    }

    fun dismissBanner() {
        statusBanner.value = null
    }

    private fun dbSize(dbName: String): Long {
        val db = context.getDatabasePath(dbName)
        val wal = File("${db.absolutePath}-wal")
        val shm = File("${db.absolutePath}-shm")
        return listOf(db, wal, shm).sumOf { if (it.exists()) it.length() else 0L }
    }
}

data class SettingsAiUiState(
    val localOnlyAiMode: Boolean = false,
    val providers: List<AiProviderProfile> = emptyList(),
    val localModels: List<LocalAiModelInfo> = emptyList(),
    val loadedLocalModelPath: String? = null,
    val recommendedLiteRtModels: List<RecommendedLiteRtModel> = LiteRtModelCatalog.recommendedModels,
    val deviceCapability: DeviceAiCapability = DeviceAiCapability(0.0, 0L, ""),
    val inferencePreferences: AiInferencePreferences = AiInferencePreferences(),
    val aiResponseLanguageCode: String = "en",
    val conversationCount: Int = 0,
    val connectionCheckResult: ProviderConnectionCheckResult? = null,
    val discoveredModels: List<String> = emptyList(),
    val isFetchingModels: Boolean = false,
    val isBusy: Boolean = false,
    val statusBanner: String? = null,
) {
    val activeProvider: AiProviderProfile?
        get() = providers.firstOrNull { it.isActive } ?: providers.firstOrNull()
}

@HiltViewModel
class SettingsAiViewModel @Inject constructor(
    private val aiRepository: AiRepository,
    private val settingsStore: VedicSettingsStore,
    private val credentialStore: EncryptedCredentialStore,
) : ViewModel() {

    private val statusBanner = MutableStateFlow<String?>(null)
    private val connectionResult = MutableStateFlow<ProviderConnectionCheckResult?>(null)
    private val discoveredModelsFlow = MutableStateFlow<List<String>>(emptyList())
    private val isFetchingModelsFlow = MutableStateFlow(false)
    private val busyFlow = MutableStateFlow(false)
    private val capabilityFlow = flow {
        aiRepository.ensureDefaultProvidersSeeded()
        emit(aiRepository.getDeviceAiCapability())
    }

    private val modelDiscoveryState = combine(
        connectionResult,
        discoveredModelsFlow,
        isFetchingModelsFlow,
    ) { res, models, fetching -> Triple(res, models, fetching) }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<SettingsAiUiState> = combine(
        settingsStore.localOnlyAiMode,
        aiRepository.observeProviders(),
        aiRepository.observeLocalModels(),
        aiRepository.observeLoadedLocalModelPath(),
        capabilityFlow,
        settingsStore.aiInferencePreferences,
        settingsStore.languagePreferences,
        aiRepository.observeConversations(),
        modelDiscoveryState,
        busyFlow,
        statusBanner,
    ) { values ->
        val langPrefs = values[6] as com.vedic.app.core.model.LanguagePreferences
        val discovery = values[8] as Triple<ProviderConnectionCheckResult?, List<String>, Boolean>
        SettingsAiUiState(
            localOnlyAiMode = values[0] as Boolean,
            providers = values[1] as List<AiProviderProfile>,
            localModels = values[2] as List<LocalAiModelInfo>,
            loadedLocalModelPath = values[3] as String?,
            deviceCapability = values[4] as DeviceAiCapability,
            inferencePreferences = values[5] as AiInferencePreferences,
            aiResponseLanguageCode = langPrefs.aiResponseLanguageCode,
            conversationCount = (values[7] as List<*>).size,
            connectionCheckResult = discovery.first,
            discoveredModels = discovery.second,
            isFetchingModels = discovery.third,
            isBusy = values[9] as Boolean,
            statusBanner = values[10] as String?,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsAiUiState(),
    )

    fun setLocalOnlyAiMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setLocalOnlyAiMode(enabled)
        }
    }

    fun selectActiveProvider(providerId: String) {
        viewModelScope.launch {
            aiRepository.setActiveProvider(providerId)
            connectionResult.value = null
            discoveredModelsFlow.value = emptyList()
            val selected = uiState.value.providers.firstOrNull { it.id == providerId }
            if (selected != null && selected.kind != AiProviderKind.LITERT_LM) {
                val canAutoFetch = (selected.isLocal || !uiState.value.localOnlyAiMode) &&
                    (!selected.kind.requiresApiKey || selected.hasApiKeyConfigured)
                if (canAutoFetch) {
                    fetchModelsInternal(
                        kind = selected.kind,
                        displayName = selected.displayName,
                        baseUrl = selected.baseUrl,
                        typedApiKey = null,
                        existingProviderId = selected.id,
                        silentStatus = true,
                    )
                }
            }
        }
    }

    fun saveProviderProfile(
        providerId: String?,
        kind: AiProviderKind,
        displayName: String,
        baseUrl: String,
        defaultModel: String,
        apiKey: String?,
        activate: Boolean,
    ) {
        viewModelScope.launch {
            runCatching {
                aiRepository.saveProviderConfig(
                    providerId = providerId,
                    kind = kind,
                    displayName = displayName,
                    baseUrl = baseUrl,
                    defaultModel = defaultModel,
                    apiKey = apiKey,
                    activate = activate,
                )
            }.onSuccess { savedId ->
                statusBanner.value = "Saved '${displayName.ifBlank { kind.displayName }}'${if (!apiKey.isNullOrBlank()) " (key encrypted)" else ""}"
                val canAutoFetch = kind != AiProviderKind.LITERT_LM &&
                    (kind.isLocal || !uiState.value.localOnlyAiMode) &&
                    (!kind.requiresApiKey || !apiKey.isNullOrBlank() || providerId != null)
                if (canAutoFetch) {
                    fetchModelsInternal(
                        kind = kind,
                        displayName = displayName.ifBlank { kind.displayName },
                        baseUrl = baseUrl.ifBlank { kind.defaultBaseUrl },
                        typedApiKey = apiKey,
                        existingProviderId = savedId,
                        silentStatus = false,
                    )
                }
            }.onFailure { err ->
                statusBanner.value = "Could not save provider: ${err.message ?: "check inputs"}"
            }
        }
    }

    fun selectModelForProvider(provider: AiProviderProfile, modelId: String) {
        val trimmed = modelId.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            aiRepository.saveProviderConfig(
                providerId = provider.id,
                kind = provider.kind,
                displayName = provider.displayName,
                baseUrl = provider.baseUrl,
                defaultModel = trimmed,
                apiKey = null,
                activate = provider.isActive,
            )
            statusBanner.value = "Selected model '$trimmed'"
        }
    }

    fun fetchModelsForDraft(
        kind: AiProviderKind,
        displayName: String,
        baseUrl: String,
        typedApiKey: String?,
        existingProviderId: String?,
    ) {
        viewModelScope.launch {
            fetchModelsInternal(
                kind = kind,
                displayName = displayName,
                baseUrl = baseUrl,
                typedApiKey = typedApiKey,
                existingProviderId = existingProviderId,
                silentStatus = false,
            )
        }
    }

    private suspend fun fetchModelsInternal(
        kind: AiProviderKind,
        displayName: String,
        baseUrl: String,
        typedApiKey: String?,
        existingProviderId: String?,
        silentStatus: Boolean,
    ) {
        isFetchingModelsFlow.value = true
        try {
            val result = aiRepository.discoverModelsWithKey(
                kind = kind,
                displayName = displayName,
                baseUrl = baseUrl,
                apiKey = typedApiKey,
                existingProviderId = existingProviderId,
            )
            connectionResult.value = result
            discoveredModelsFlow.value = result.discoveredModels
            if (!silentStatus) {
                statusBanner.value = result.message
            }
        } finally {
            isFetchingModelsFlow.value = false
        }
    }

    fun removeApiKey(providerId: String) {
        viewModelScope.launch {
            credentialStore.removeApiKey(providerId)
            discoveredModelsFlow.value = emptyList()
            connectionResult.value = null
            statusBanner.value = "Encrypted API key removed from Tink vault"
        }
    }

    fun testProviderConnection(provider: AiProviderProfile) {
        viewModelScope.launch {
            fetchModelsInternal(
                kind = provider.kind,
                displayName = provider.displayName,
                baseUrl = provider.baseUrl,
                typedApiKey = null,
                existingProviderId = provider.id,
                silentStatus = false,
            )
        }
    }

    fun importLiteRtModel(
        displayName: String,
        fileName: String,
        inputStream: InputStream,
        backend: LiteRtBackendPreference,
        minRamGb: Int,
    ) {
        viewModelScope.launch {
            busyFlow.value = true
            try {
                runCatching {
                    aiRepository.importLiteRtModel(
                        displayName = displayName,
                        fileName = fileName,
                        inputStream = inputStream,
                        backend = backend,
                        minRamGb = minRamGb,
                    )
                }.onSuccess { imported ->
                    statusBanner.value = "Imported LiteRT-LM model '${imported.displayName}' (${formatBytes(imported.sizeBytes)})"
                }.onFailure { err ->
                    statusBanner.value = err.message ?: "Model import failed"
                }
            } finally {
                busyFlow.value = false
            }
        }
    }

    fun updateLocalModelBackend(model: LocalAiModelInfo, backend: LiteRtBackendPreference) {
        viewModelScope.launch {
            aiRepository.updateLocalModelBackend(model, backend)
            statusBanner.value = "${model.displayName} set to ${backend.name} backend"
        }
    }

    fun loadLocalModel(model: LocalAiModelInfo) {
        viewModelScope.launch {
            busyFlow.value = true
            try {
                runCatching {
                    aiRepository.preloadLocalModel(model)
                    aiRepository.setActiveProvider("litert-local")
                }.onSuccess {
                    statusBanner.value = "Loaded '${model.displayName}' into LiteRT-LM runtime"
                }.onFailure { err ->
                    statusBanner.value = "Unable to load model: ${err.message ?: "check device memory"}"
                }
            } finally {
                busyFlow.value = false
            }
        }
    }

    fun unloadLocalModel() {
        viewModelScope.launch {
            busyFlow.value = true
            try {
                aiRepository.unloadLocalModel()
                statusBanner.value = "Unloaded on-device LiteRT-LM model and freed memory"
            } finally {
                busyFlow.value = false
            }
        }
    }

    fun deleteLocalModel(model: LocalAiModelInfo) {
        viewModelScope.launch {
            aiRepository.deleteLocalModel(model)
            statusBanner.value = "Deleted local model '${model.displayName}'"
        }
    }

    fun updateInferencePreferences(transform: (AiInferencePreferences) -> AiInferencePreferences) {
        viewModelScope.launch {
            settingsStore.updateAiInferencePreferences(transform)
        }
    }

    fun setAiResponseLanguage(code: String) {
        viewModelScope.launch {
            settingsStore.updateLanguagePreferences { it.copy(aiResponseLanguageCode = code) }
            statusBanner.value = "AI response language updated"
        }
    }

    fun clearAllConversations() {
        viewModelScope.launch {
            aiRepository.clearAllConversations()
            statusBanner.value = "Cleared all local Vedic AI conversations"
        }
    }

    fun dismissBanner() {
        statusBanner.value = null
    }
}

data class SettingsInfoUiState(
    val bundledScriptures: List<ScriptureDetailModel> = emptyList(),
    val totalVersesLoaded: Int = 0,
)

@HiltViewModel
class SettingsInfoViewModel @Inject constructor(
    scriptureRepository: ScriptureRepository,
) : ViewModel() {
    val uiState: StateFlow<SettingsInfoUiState> = combine(
        scriptureRepository.observeBundledScriptures(),
        scriptureRepository.observePlannedCatalog(),
    ) { scriptures, _ ->
        SettingsInfoUiState(
            bundledScriptures = scriptures,
            totalVersesLoaded = scriptures.sumOf { it.totalVerses },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsInfoUiState(),
    )
}

private fun computeDirectorySize(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    var total = 0L
    dir.listFiles().orEmpty().forEach { child ->
        total += if (child.isDirectory) computeDirectorySize(child) else child.length()
    }
    return total
}

internal fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "%.1f KB".format(kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return "%.1f MB".format(mb)
    val gb = mb / 1024.0
    return "%.2f GB".format(gb)
}
