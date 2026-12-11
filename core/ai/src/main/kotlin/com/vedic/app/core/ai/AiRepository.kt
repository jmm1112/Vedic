package com.vedic.app.core.ai

import com.vedic.app.core.database.user.AiConversationEntity
import com.vedic.app.core.database.user.AiMessageEntity
import com.vedic.app.core.database.user.AiProviderEntity
import com.vedic.app.core.database.user.LocalAiModelEntity
import com.vedic.app.core.database.user.UserKnowledgeDao
import com.vedic.app.core.datastore.EncryptedCredentialStore
import com.vedic.app.core.rag.ValidatedCitation
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.io.InputStream
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AiConversationExportBundle(
    val exportedAtEpochMs: Long,
    val conversations: List<AiConversationExportRecord>,
)

@Serializable
data class AiConversationExportRecord(
    val id: String,
    val title: String,
    val folderName: String?,
    val aiMode: String,
    val providerId: String,
    val modelId: String,
    val updatedAtEpochMs: Long,
    val messages: List<AiMessageExportRecord>,
)

@Serializable
data class AiMessageExportRecord(
    val id: String,
    val role: String,
    val content: String,
    val retrievedUrns: List<String>,
    val isAiGenerated: Boolean,
    val createdAtEpochMs: Long,
)

interface AiRepository {
    suspend fun ensureDefaultProvidersSeeded()
    fun observeProviders(): Flow<List<AiProviderProfile>>
    fun observeLocalModels(): Flow<List<LocalAiModelInfo>>
    fun observeConversations(): Flow<List<AiConversationModel>>
    fun observeMessages(conversationId: String): Flow<List<AiMessageModel>>
    fun getDeviceAiCapability(): DeviceAiCapability

    suspend fun saveProviderConfig(
        providerId: String?,
        kind: AiProviderKind,
        displayName: String,
        baseUrl: String,
        defaultModel: String,
        apiKey: String?,
        activate: Boolean,
    ): String

    suspend fun setActiveProvider(providerId: String)
    suspend fun testProviderConnection(provider: AiProviderProfile): ProviderConnectionCheckResult
    suspend fun discoverModelsWithKey(
        kind: AiProviderKind,
        displayName: String,
        baseUrl: String,
        apiKey: String?,
        existingProviderId: String?,
    ): ProviderConnectionCheckResult
    suspend fun importLiteRtModel(
        displayName: String,
        fileName: String,
        inputStream: InputStream,
        backend: LiteRtBackendPreference,
        minRamGb: Int,
    ): LocalAiModelInfo

    suspend fun updateLocalModelBackend(model: LocalAiModelInfo, backend: LiteRtBackendPreference)
    suspend fun deleteLocalModel(model: LocalAiModelInfo)
    fun observeLoadedLocalModelPath(): StateFlow<String?>
    suspend fun preloadLocalModel(model: LocalAiModelInfo)
    suspend fun unloadLocalModel()

    suspend fun createConversation(
        title: String,
        folderName: String?,
        aiMode: VedicAiMode,
        providerId: String,
        modelId: String,
        parentConversationId: String? = null,
        branchedFromMessageId: String? = null,
    ): String

    suspend fun branchConversationFromMessage(
        sourceConversationId: String,
        branchMessageId: String,
    ): String

    suspend fun updateConversationMetadata(
        conversationId: String,
        title: String,
        folderName: String?,
        aiMode: VedicAiMode,
    )

    suspend fun deleteConversation(conversationId: String)
    suspend fun clearAllConversations()
    suspend fun exportConversationsJson(): String

    suspend fun appendMessage(
        conversationId: String,
        role: String,
        content: String,
        verifiedCitations: List<ValidatedCitation>,
        retrievedUrns: List<String>,
        isAiGenerated: Boolean,
    ): String

    /**
     * Updates an existing user prompt message in-place, deletes all trailing messages created
     * after it in the conversation, and returns the chronological turn pairs strictly preceding it.
     */
    suspend fun updateMessageAndTruncateAfter(
        conversationId: String,
        messageId: String,
        updatedContent: String,
    ): List<Pair<String, String>>
}

@Singleton
class OfflineAiRepository @Inject constructor(
    private val userKnowledgeDao: UserKnowledgeDao,
    private val credentialStore: EncryptedCredentialStore,
    private val remoteClient: RemoteAndOllamaProviderClient,
    private val liteRtEngine: LiteRtLmLocalEngine,
) : AiRepository {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    override suspend fun ensureDefaultProvidersSeeded() {
        val existing = userKnowledgeDao.getAllAiProviders()
        val pollinationsPreset = AiProviderEntity(
            id = "pollinations-free",
            kind = AiProviderKind.KEYLESS_CLOUD.name,
            displayName = "Pollinations AI (Free · No Key)",
            baseUrl = "https://text.pollinations.ai/openai",
            defaultModel = "openai-fast",
            isLocal = false,
            isActive = false,
        )
        val llm7Preset = AiProviderEntity(
            id = "llm7-free",
            kind = AiProviderKind.KEYLESS_CLOUD.name,
            displayName = "LLM7.io Gateway (Free · No Key)",
            baseUrl = "https://api.llm7.io/v1",
            defaultModel = "gpt-oss:20b",
            isLocal = false,
            isActive = false,
        )
        val aiHordePreset = AiProviderEntity(
            id = "ai-horde-free",
            kind = AiProviderKind.AI_HORDE.name,
            displayName = "AI Horde (Free Volunteer Grid)",
            baseUrl = "https://aihorde.net/api",
            defaultModel = "auto",
            isLocal = false,
            isActive = false,
        )
        val nvidiaPreset = AiProviderEntity(
            id = "nvidia-cloud",
            kind = AiProviderKind.NVIDIA.name,
            displayName = "NVIDIA AI (NIM)",
            baseUrl = AiProviderKind.NVIDIA.defaultBaseUrl,
            defaultModel = AiProviderKind.NVIDIA.defaultModel,
            isLocal = false,
            isActive = false,
        )
        if (existing.isNotEmpty()) {
            // Remove legacy built-in Firebase Gemini rows so AI uses only explicit user/free providers.
            val legacyBuiltIn = existing.filter { it.kind == "FIREBASE_GEMINI" || it.id == "firebase-gemini" }
            legacyBuiltIn.forEach { userKnowledgeDao.deleteAiProvider(it.id) }

            val remaining = existing.filterNot { it.kind == "FIREBASE_GEMINI" || it.id == "firebase-gemini" }.toMutableList()
            val hadFreeKeylessPresets = remaining.any { it.id == pollinationsPreset.id }
            val verifiedUrls = credentialStore.observeVerifiedBaseUrlsByProviderId().first()
            remaining.indices.forEach { index ->
                val row = remaining[index]
                val rowKind = runCatching { AiProviderKind.valueOf(row.kind) }
                    .getOrDefault(AiProviderKind.OPENAI_COMPATIBLE)
                val normalizedUrl = normalizeProviderBaseUrl(rowKind, row.baseUrl)
                val shouldUpgradeNvidiaDefault = rowKind == AiProviderKind.NVIDIA &&
                    row.id !in verifiedUrls &&
                    row.defaultModel == "meta/llama-3.3-70b-instruct"
                val nextModel = if (shouldUpgradeNvidiaDefault) AiProviderKind.NVIDIA.defaultModel else row.defaultModel
                if (normalizedUrl != row.baseUrl || nextModel != row.defaultModel) {
                    val migrated = row.copy(
                        baseUrl = normalizedUrl,
                        defaultModel = nextModel,
                    )
                    userKnowledgeDao.upsertAiProvider(migrated)
                    remaining[index] = migrated
                }
            }
            listOf(pollinationsPreset, llm7Preset, aiHordePreset, nvidiaPreset).forEach { preset ->
                if (remaining.none { it.id == preset.id }) {
                    userKnowledgeDao.upsertAiProvider(preset)
                    remaining.add(preset)
                }
            }

            val configuredKeys = credentialStore.observeConfiguredProviderIds().first()
            val currentActive = remaining.firstOrNull { it.isActive }
            val activeKind = currentActive?.let {
                runCatching { AiProviderKind.valueOf(it.kind) }.getOrNull()
            }
            val isUnconfiguredNvidia = currentActive?.id == "nvidia-cloud" &&
                activeKind?.requiresApiKey == true &&
                currentActive.id !in configuredKeys
            // Upgrade unconfigured default installs from key-gated NVIDIA onto Pollinations Free once,
            // while preserving any user-configured API keys, local Ollama/LiteRT-LM choices, or manual switches.
            if (!hadFreeKeylessPresets && isUnconfiguredNvidia) {
                userKnowledgeDao.setActiveAiProvider(pollinationsPreset.id)
            } else if (remaining.none { it.isActive } && remaining.isNotEmpty()) {
                val preferred = remaining.firstOrNull { it.id in configuredKeys }
                    ?: remaining.firstOrNull { it.id == pollinationsPreset.id }
                    ?: remaining.firstOrNull { it.id == "ollama-local" }
                    ?: remaining.first()
                userKnowledgeDao.setActiveAiProvider(preferred.id)
            }
            return
        }
        val defaults = listOf(
            pollinationsPreset.copy(isActive = true),
            llm7Preset,
            aiHordePreset,
            nvidiaPreset,
            AiProviderEntity(
                id = "gemini-cloud",
                kind = AiProviderKind.GEMINI.name,
                displayName = "Google Gemini (BYOK)",
                baseUrl = "https://generativelanguage.googleapis.com",
                defaultModel = "gemini-2.5-flash",
                isLocal = false,
                isActive = false,
            ),
            AiProviderEntity(
                id = "openai-cloud",
                kind = AiProviderKind.OPENAI_COMPATIBLE.name,
                displayName = "OpenAI / Compatible (BYOK)",
                baseUrl = "https://api.openai.com/v1",
                defaultModel = "gpt-4o-mini",
                isLocal = false,
                isActive = false,
            ),
            AiProviderEntity(
                id = "groq-cloud",
                kind = AiProviderKind.OPENAI_COMPATIBLE.name,
                displayName = "Groq OpenAI-Compat (BYOK)",
                baseUrl = "https://api.groq.com/openai/v1",
                defaultModel = "llama-3.3-70b-versatile",
                isLocal = false,
                isActive = false,
            ),
            AiProviderEntity(
                id = "anthropic-cloud",
                kind = AiProviderKind.ANTHROPIC.name,
                displayName = "Anthropic Claude (BYOK)",
                baseUrl = "https://api.anthropic.com",
                defaultModel = "claude-sonnet-4-20250514",
                isLocal = false,
                isActive = false,
            ),
            AiProviderEntity(
                id = "ollama-local",
                kind = AiProviderKind.OLLAMA.name,
                displayName = "Ollama (Localhost / LAN)",
                baseUrl = "http://127.0.0.1:11434",
                defaultModel = "gemma3:4b",
                isLocal = true,
                isActive = false,
            ),
            AiProviderEntity(
                id = "litert-local",
                kind = AiProviderKind.LITERT_LM.name,
                displayName = "On-Device LiteRT-LM",
                baseUrl = AiProviderKind.LITERT_LM.defaultBaseUrl,
                defaultModel = "gemma-3-1b-it",
                isLocal = true,
                isActive = false,
            ),
        )
        defaults.forEach { userKnowledgeDao.upsertAiProvider(it) }
    }

    override fun observeProviders(): Flow<List<AiProviderProfile>> = combine(
        userKnowledgeDao.observeAiProviders(),
        credentialStore.observeConfiguredProviderIds(),
        credentialStore.observeVerifiedBaseUrlsByProviderId(),
    ) { entities, keyedIds, verifiedUrls ->
        entities
            .filterNot { it.kind == "FIREBASE_GEMINI" || it.id == "firebase-gemini" }
            .map { entity ->
                val kind = runCatching { AiProviderKind.valueOf(entity.kind) }
                    .getOrDefault(AiProviderKind.OPENAI_COMPATIBLE)
                val normalizedUrl = normalizeProviderBaseUrl(kind, entity.baseUrl)
                val requiresAuth = kind.requiresApiKey && !entity.isLocal
                val hasKey = entity.id in keyedIds || !requiresAuth
                val verified = !requiresAuth ||
                    (entity.id in keyedIds && verifiedUrls[entity.id]?.equals(normalizedUrl, ignoreCase = true) == true)
                AiProviderProfile(
                    id = entity.id,
                    kind = kind,
                    displayName = entity.displayName,
                    baseUrl = normalizedUrl,
                    defaultModel = entity.defaultModel,
                    isLocal = entity.isLocal,
                    isActive = entity.isActive,
                    hasApiKeyConfigured = hasKey,
                    isApiKeyVerified = verified,
                )
            }
    }

    override fun observeLocalModels(): Flow<List<LocalAiModelInfo>> =
        userKnowledgeDao.observeLocalAiModels().map { list ->
            list.map { entity ->
                val exists = File(entity.filePath).exists()
                LocalAiModelInfo(
                    id = entity.id,
                    displayName = entity.displayName,
                    filePath = entity.filePath,
                    sha256 = entity.sha256,
                    sizeBytes = entity.sizeBytes,
                    preferredBackend = runCatching { LiteRtBackendPreference.valueOf(entity.preferredBackend) }
                        .getOrDefault(LiteRtBackendPreference.CPU),
                    minRamGb = entity.minRamGb,
                    isReady = entity.isReady && exists,
                )
            }
        }

    override fun observeConversations(): Flow<List<AiConversationModel>> =
        userKnowledgeDao.observeAiConversations().map { list ->
            list.map { it.toModel() }
        }

    override fun observeMessages(conversationId: String): Flow<List<AiMessageModel>> =
        userKnowledgeDao.observeAiMessages(conversationId).map { list ->
            list.map { entity ->
                AiMessageModel(
                    id = entity.id,
                    conversationId = entity.conversationId,
                    role = entity.role,
                    content = entity.content,
                    verifiedCitations = runCatching {
                        json.decodeFromString<List<ValidatedCitation>>(entity.verifiedCitationsJson)
                    }.getOrDefault(emptyList()),
                    retrievedUrns = runCatching {
                        json.decodeFromString<List<String>>(entity.retrievedUrnsJson)
                    }.getOrDefault(emptyList()),
                    isAiGenerated = entity.isAiGenerated,
                    createdAtEpochMs = entity.createdAtEpochMs,
                )
            }
        }

    override fun getDeviceAiCapability(): DeviceAiCapability = liteRtEngine.inspectDeviceCapabilities()

    override suspend fun saveProviderConfig(
        providerId: String?,
        kind: AiProviderKind,
        displayName: String,
        baseUrl: String,
        defaultModel: String,
        apiKey: String?,
        activate: Boolean,
    ): String {
        val id = providerId ?: "custom-${UUID.randomUUID().toString().take(8)}"
        val existingRow = userKnowledgeDao.getAllAiProviders().firstOrNull { it.id == id }
        val normalizedUrl = normalizeProviderBaseUrl(kind, baseUrl)
        val preservedOrNewModel = defaultModel.trim()
            .ifBlank { existingRow?.defaultModel?.takeIf { it.isNotBlank() } ?: kind.defaultModel }
        val isLocalProvider = existingRow?.isLocal ?: (kind.isLocal || id == "llamacpp-local")
        val entity = AiProviderEntity(
            id = id,
            kind = kind.name,
            displayName = displayName.trim().ifBlank { kind.displayName },
            baseUrl = normalizedUrl,
            defaultModel = preservedOrNewModel,
            isLocal = isLocalProvider,
            isActive = activate,
        )
        userKnowledgeDao.upsertAiProvider(entity)
        if (!apiKey.isNullOrBlank()) {
            credentialStore.putApiKey(id, apiKey)
        } else if (existingRow != null &&
            !normalizeProviderBaseUrl(kind, existingRow.baseUrl).equals(normalizedUrl, ignoreCase = true)
        ) {
            credentialStore.invalidateVerification(id)
        }
        if (activate) {
            userKnowledgeDao.setActiveAiProvider(id)
        }
        return id
    }

    override suspend fun setActiveProvider(providerId: String) {
        userKnowledgeDao.setActiveAiProvider(providerId)
    }

    override suspend fun testProviderConnection(provider: AiProviderProfile): ProviderConnectionCheckResult {
        val key = credentialStore.getApiKey(provider.id)
        return discoverModelsWithKey(
            kind = provider.kind,
            displayName = provider.displayName,
            baseUrl = provider.baseUrl,
            apiKey = key,
            existingProviderId = provider.id,
        )
    }

    override suspend fun discoverModelsWithKey(
        kind: AiProviderKind,
        displayName: String,
        baseUrl: String,
        apiKey: String?,
        existingProviderId: String?,
    ): ProviderConnectionCheckResult {
        val existingRow = existingProviderId?.let { id ->
            userKnowledgeDao.getAllAiProviders().firstOrNull { it.id == id }
        }
        val normalizedUrl = normalizeProviderBaseUrl(kind, baseUrl)
        val isLocalProvider = existingRow?.isLocal ?: (kind.isLocal || existingProviderId == "llamacpp-local")
        val requiresAuth = kind.requiresApiKey && !isLocalProvider
        val resolvedKey = when {
            !apiKey.isNullOrBlank() -> apiKey.trim()
            !existingProviderId.isNullOrBlank() -> credentialStore.getApiKey(existingProviderId)
            else -> null
        }
        val probeProfile = AiProviderProfile(
            id = existingProviderId ?: "probe-${kind.name.lowercase()}",
            kind = kind,
            displayName = displayName.ifBlank { kind.displayName },
            baseUrl = normalizedUrl,
            defaultModel = kind.defaultModel,
            isLocal = isLocalProvider,
            isActive = false,
            hasApiKeyConfigured = !resolvedKey.isNullOrBlank() || !requiresAuth,
            isApiKeyVerified = false,
        )
        val result = remoteClient.checkConnection(probeProfile, resolvedKey)
        if (result.success && !existingProviderId.isNullOrBlank()) {
            val wasVerifiedBefore = !requiresAuth ||
                credentialStore.observeVerifiedBaseUrlsByProviderId()
                    .first()[existingProviderId]
                    ?.equals(normalizedUrl, ignoreCase = true) == true
            if (requiresAuth && !resolvedKey.isNullOrBlank()) {
                credentialStore.markProviderVerified(existingProviderId, normalizedUrl, resolvedKey)
            }
            if (existingRow != null) {
                val updatedModel = when {
                    kind == AiProviderKind.NVIDIA &&
                        (!wasVerifiedBefore || existingRow.defaultModel.isBlank() || existingRow.defaultModel == "meta/llama-3.3-70b-instruct") ->
                        AiProviderKind.NVIDIA.defaultModel
                    result.discoveredModels.isNotEmpty() && existingRow.defaultModel.isBlank() ->
                        result.discoveredModels.first()
                    result.discoveredModels.isNotEmpty() &&
                        !wasVerifiedBefore &&
                        (kind == AiProviderKind.OPENAI_COMPATIBLE || kind == AiProviderKind.KEYLESS_CLOUD) &&
                        existingRow.defaultModel == kind.defaultModel &&
                        existingRow.defaultModel !in result.discoveredModels ->
                        result.discoveredModels.first()
                    else -> existingRow.defaultModel
                }
                if (updatedModel != existingRow.defaultModel || existingRow.baseUrl != normalizedUrl) {
                    userKnowledgeDao.upsertAiProvider(
                        existingRow.copy(
                            baseUrl = normalizedUrl,
                            defaultModel = updatedModel,
                        ),
                    )
                }
            }
        }
        return result
    }

    override suspend fun importLiteRtModel(
        displayName: String,
        fileName: String,
        inputStream: InputStream,
        backend: LiteRtBackendPreference,
        minRamGb: Int,
    ): LocalAiModelInfo {
        val imported = liteRtEngine.importModelFromStream(fileName, inputStream)
        val id = "litert-${UUID.randomUUID().toString().take(8)}"
        val entity = LocalAiModelEntity(
            id = id,
            displayName = displayName.trim().ifBlank { fileName },
            filePath = imported.filePath,
            sha256 = imported.sha256,
            sizeBytes = imported.sizeBytes,
            preferredBackend = backend.name,
            minRamGb = minRamGb,
            isReady = true,
            addedAtEpochMs = System.currentTimeMillis(),
        )
        userKnowledgeDao.upsertLocalAiModel(entity)
        return LocalAiModelInfo(
            id = id,
            displayName = entity.displayName,
            filePath = entity.filePath,
            sha256 = entity.sha256,
            sizeBytes = entity.sizeBytes,
            preferredBackend = backend,
            minRamGb = minRamGb,
            isReady = true,
        )
    }

    override suspend fun updateLocalModelBackend(
        model: LocalAiModelInfo,
        backend: LiteRtBackendPreference,
    ) {
        userKnowledgeDao.upsertLocalAiModel(
            LocalAiModelEntity(
                id = model.id,
                displayName = model.displayName,
                filePath = model.filePath,
                sha256 = model.sha256,
                sizeBytes = model.sizeBytes,
                preferredBackend = backend.name,
                minRamGb = model.minRamGb,
                isReady = File(model.filePath).exists(),
                addedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun deleteLocalModel(model: LocalAiModelInfo) {
        if (liteRtEngine.activeLoadedModelPath.value == model.filePath) {
            liteRtEngine.cancelAndRelease()
        }
        runCatching { File(model.filePath).delete() }
        userKnowledgeDao.deleteLocalAiModel(model.id)
    }

    override fun observeLoadedLocalModelPath(): StateFlow<String?> = liteRtEngine.activeLoadedModelPath

    override suspend fun preloadLocalModel(model: LocalAiModelInfo) {
        liteRtEngine.preloadModel(
            modelPath = model.filePath,
            preferredBackend = model.preferredBackend,
        )
    }

    override suspend fun unloadLocalModel() {
        liteRtEngine.cancelAndRelease()
    }

    override suspend fun createConversation(
        title: String,
        folderName: String?,
        aiMode: VedicAiMode,
        providerId: String,
        modelId: String,
        parentConversationId: String?,
        branchedFromMessageId: String?,
    ): String {
        val now = System.currentTimeMillis()
        val id = "conv-${UUID.randomUUID().toString().take(8)}"
        userKnowledgeDao.upsertAiConversation(
            AiConversationEntity(
                id = id,
                title = title.trim().ifBlank { "Scripture Inquiry" },
                folderName = folderName?.trim()?.takeIf { it.isNotEmpty() },
                parentConversationId = parentConversationId,
                branchedFromMessageId = branchedFromMessageId,
                aiMode = aiMode.name,
                providerId = providerId,
                modelId = modelId,
                createdAtEpochMs = now,
                updatedAtEpochMs = now,
            ),
        )
        return id
    }

    override suspend fun branchConversationFromMessage(
        sourceConversationId: String,
        branchMessageId: String,
    ): String {
        val source = userKnowledgeDao.getAiConversation(sourceConversationId)
            ?: throw IllegalArgumentException("Source conversation not found.")
        val sourceMsgs = userKnowledgeDao.getAiMessages(sourceConversationId)
        val cutIndex = sourceMsgs.indexOfFirst { it.id == branchMessageId }
            .let { if (it >= 0) it else sourceMsgs.lastIndex }
        val copiedMsgs = if (cutIndex >= 0) sourceMsgs.subList(0, cutIndex + 1) else emptyList()

        val newConvId = createConversation(
            title = "${source.title} (Branch)",
            folderName = source.folderName,
            aiMode = runCatching { VedicAiMode.valueOf(source.aiMode) }.getOrDefault(VedicAiMode.GENERAL_ASK),
            providerId = source.providerId,
            modelId = source.modelId,
            parentConversationId = source.id,
            branchedFromMessageId = branchMessageId,
        )
        if (copiedMsgs.isNotEmpty()) {
            userKnowledgeDao.upsertAiMessages(
                copiedMsgs.map { msg ->
                    msg.copy(
                        id = "msg-${UUID.randomUUID().toString().take(8)}",
                        conversationId = newConvId,
                    )
                },
            )
        }
        return newConvId
    }

    override suspend fun updateConversationMetadata(
        conversationId: String,
        title: String,
        folderName: String?,
        aiMode: VedicAiMode,
    ) {
        val existing = userKnowledgeDao.getAiConversation(conversationId) ?: return
        userKnowledgeDao.upsertAiConversation(
            existing.copy(
                title = title.trim().ifBlank { existing.title },
                folderName = folderName?.trim()?.takeIf { it.isNotEmpty() },
                aiMode = aiMode.name,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun deleteConversation(conversationId: String) {
        userKnowledgeDao.deleteAiConversation(conversationId)
    }

    override suspend fun clearAllConversations() {
        val all = userKnowledgeDao.observeAiConversations().first()
        all.forEach { userKnowledgeDao.deleteAiConversation(it.id) }
    }

    override suspend fun exportConversationsJson(): String {
        val convs = userKnowledgeDao.observeAiConversations().first()
        val records = convs.map { conv ->
            val msgs = userKnowledgeDao.getAiMessages(conv.id).map { msg ->
                AiMessageExportRecord(
                    id = msg.id,
                    role = msg.role,
                    content = msg.content,
                    retrievedUrns = runCatching {
                        json.decodeFromString<List<String>>(msg.retrievedUrnsJson)
                    }.getOrDefault(emptyList()),
                    isAiGenerated = msg.isAiGenerated,
                    createdAtEpochMs = msg.createdAtEpochMs,
                )
            }
            AiConversationExportRecord(
                id = conv.id,
                title = conv.title,
                folderName = conv.folderName,
                aiMode = conv.aiMode,
                providerId = conv.providerId,
                modelId = conv.modelId,
                updatedAtEpochMs = conv.updatedAtEpochMs,
                messages = msgs,
            )
        }
        val prettyJson = Json { prettyPrint = true; encodeDefaults = true }
        return prettyJson.encodeToString(
            AiConversationExportBundle(
                exportedAtEpochMs = System.currentTimeMillis(),
                conversations = records,
            ),
        )
    }

    override suspend fun appendMessage(
        conversationId: String,
        role: String,
        content: String,
        verifiedCitations: List<ValidatedCitation>,
        retrievedUrns: List<String>,
        isAiGenerated: Boolean,
    ): String {
        val now = System.currentTimeMillis()
        val msgId = "msg-${UUID.randomUUID().toString().take(8)}"
        userKnowledgeDao.upsertAiMessage(
            AiMessageEntity(
                id = msgId,
                conversationId = conversationId,
                role = role,
                content = content,
                verifiedCitationsJson = json.encodeToString(verifiedCitations),
                retrievedUrnsJson = json.encodeToString(retrievedUrns),
                isAiGenerated = isAiGenerated,
                createdAtEpochMs = now,
            ),
        )
        userKnowledgeDao.getAiConversation(conversationId)?.let { conv ->
            userKnowledgeDao.upsertAiConversation(conv.copy(updatedAtEpochMs = now))
        }
        return msgId
    }

    override suspend fun updateMessageAndTruncateAfter(
        conversationId: String,
        messageId: String,
        updatedContent: String,
    ): List<Pair<String, String>> {
        val now = System.currentTimeMillis()
        val messages = userKnowledgeDao.getAiMessages(conversationId)
        val targetIndex = messages.indexOfFirst { it.id == messageId }
        if (targetIndex < 0) return emptyList()

        val target = messages[targetIndex]
        val trailingIds = messages.drop(targetIndex + 1).map { it.id }
        if (trailingIds.isNotEmpty()) {
            trailingIds.chunked(200).forEach { chunk ->
                userKnowledgeDao.deleteAiMessagesByIds(chunk)
            }
        }
        userKnowledgeDao.upsertAiMessage(
            target.copy(
                content = updatedContent,
                verifiedCitationsJson = "[]",
                retrievedUrnsJson = "[]",
            ),
        )
        userKnowledgeDao.getAiConversation(conversationId)?.let { conv ->
            userKnowledgeDao.upsertAiConversation(conv.copy(updatedAtEpochMs = now))
        }
        return messages.take(targetIndex).map { it.role to it.content }
    }

    private fun AiConversationEntity.toModel() = AiConversationModel(
        id = id,
        title = title,
        folderName = folderName,
        parentConversationId = parentConversationId,
        branchedFromMessageId = branchedFromMessageId,
        aiMode = runCatching { VedicAiMode.valueOf(aiMode) }.getOrDefault(VedicAiMode.GENERAL_ASK),
        providerId = providerId,
        modelId = modelId,
        updatedAtEpochMs = updatedAtEpochMs,
    )
}

@Module
@InstallIn(SingletonComponent::class)
abstract class AiModule {

    @Binds
    abstract fun bindAiRepository(impl: OfflineAiRepository): AiRepository
}
