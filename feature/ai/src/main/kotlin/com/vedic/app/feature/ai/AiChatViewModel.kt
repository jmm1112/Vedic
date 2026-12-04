package com.vedic.app.feature.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.ai.AiAskRequest
import com.vedic.app.core.ai.AiConversationModel
import com.vedic.app.core.ai.AiMessageModel
import com.vedic.app.core.ai.AiProviderKind
import com.vedic.app.core.ai.AiProviderProfile
import com.vedic.app.core.ai.AiRepository
import com.vedic.app.core.ai.AiStreamEvent
import com.vedic.app.core.ai.DeviceAiCapability
import com.vedic.app.core.ai.LiteRtBackendPreference
import com.vedic.app.core.ai.LiteRtLmLocalEngine
import com.vedic.app.core.ai.LiteRtModelCatalog
import com.vedic.app.core.ai.LocalAiModelInfo
import com.vedic.app.core.ai.ProviderConnectionCheckResult
import com.vedic.app.core.ai.RecommendedLiteRtModel
import com.vedic.app.core.ai.VedicAiMode
import com.vedic.app.core.ai.VedicAiOrchestrator
import com.vedic.app.core.datastore.EncryptedCredentialStore
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.rag.ValidatedCitation
import com.vedic.app.data.notes.NotesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.InputStream
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PendingCloudConsent(
    val query: String,
    val provider: AiProviderProfile,
    val includesNotes: Boolean,
)

data class AiChatUiState(
    val providers: List<AiProviderProfile> = emptyList(),
    val activeProvider: AiProviderProfile? = null,
    val localModels: List<LocalAiModelInfo> = emptyList(),
    val recommendedLiteRtModels: List<RecommendedLiteRtModel> = LiteRtModelCatalog.recommendedModels,
    val deviceCapability: DeviceAiCapability? = null,
    val conversations: List<AiConversationModel> = emptyList(),
    val activeConversationId: String? = null,
    val messages: List<AiMessageModel> = emptyList(),
    val selectedMode: VedicAiMode = VedicAiMode.GENERAL_ASK,
    val focusPassageUrn: String? = null,
    val targetNoteIdForSummaryPreview: String? = null,
    val targetNoteTitleForSummaryPreview: String? = null,
    val includePersonalNotesInRag: Boolean = false,
    val localOnlyAiMode: Boolean = false,
    val sessionConsentedProviderIds: Set<String> = emptySet(),
    val pendingCloudConsent: PendingCloudConsent? = null,
    val isStreaming: Boolean = false,
    val streamingBuffer: String = "",
    val streamingRetrievedRefs: List<String> = emptyList(),
    val connectionCheckResult: ProviderConnectionCheckResult? = null,
    val statusBanner: String? = null,
)

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val aiRepository: AiRepository,
    private val orchestrator: VedicAiOrchestrator,
    private val settingsStore: VedicSettingsStore,
    private val credentialStore: EncryptedCredentialStore,
    private val notesRepository: NotesRepository,
    private val liteRtEngine: LiteRtLmLocalEngine,
) : ViewModel() {

    private val activeConversationId = MutableStateFlow<String?>(null)
    private val selectedMode = MutableStateFlow(VedicAiMode.GENERAL_ASK)
    private val focusPassageUrn = MutableStateFlow<String?>(null)
    private val targetNoteId = MutableStateFlow<String?>(null)
    private val targetNoteTitle = MutableStateFlow<String?>(null)
    private val includeNotes = MutableStateFlow(false)
    private val consentedProviderIds = MutableStateFlow<Set<String>>(emptySet())
    private val pendingConsent = MutableStateFlow<PendingCloudConsent?>(null)
    private val isStreaming = MutableStateFlow(false)
    private val streamingBuffer = MutableStateFlow("")
    private val streamingRefs = MutableStateFlow<List<String>>(emptyList())
    private val connectionResult = MutableStateFlow<ProviderConnectionCheckResult?>(null)
    private val statusBanner = MutableStateFlow<String?>(null)

    private var activeGenerationJob: Job? = null

    init {
        viewModelScope.launch {
            aiRepository.ensureDefaultProvidersSeeded()
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val activeMessagesFlow = activeConversationId.flatMapLatest { convId ->
        if (convId == null) flowOf(emptyList()) else aiRepository.observeMessages(convId)
    }

    private data class CoreBundle(
        val providers: List<AiProviderProfile>,
        val localModels: List<LocalAiModelInfo>,
        val conversations: List<AiConversationModel>,
        val messages: List<AiMessageModel>,
        val localOnly: Boolean,
    )

    private val coreBundle = combine(
        aiRepository.observeProviders(),
        aiRepository.observeLocalModels(),
        aiRepository.observeConversations(),
        activeMessagesFlow,
        settingsStore.localOnlyAiMode,
    ) { providers, models, convs, msgs, localOnly ->
        CoreBundle(providers, models, convs, msgs, localOnly)
    }

    val uiState: StateFlow<AiChatUiState> = combine(
        coreBundle,
        activeConversationId,
        selectedMode,
        focusPassageUrn,
        combine(
            includeNotes,
            consentedProviderIds,
            pendingConsent,
            isStreaming,
            streamingBuffer,
        ) { incNotes, consented, consent, streaming, buf ->
            listOf(incNotes, consented, consent, streaming, buf)
        },
    ) { core, convId, mode, focusUrn, flags ->
        @Suppress("UNCHECKED_CAST")
        val incNotes = flags[0] as Boolean
        @Suppress("UNCHECKED_CAST")
        val consented = flags[1] as Set<String>
        val consent = flags[2] as PendingCloudConsent?
        val streaming = flags[3] as Boolean
        val buf = flags[4] as String
        val activeProvider = core.providers.firstOrNull { it.isActive } ?: core.providers.firstOrNull()

        AiChatUiState(
            providers = core.providers,
            activeProvider = activeProvider,
            localModels = core.localModels,
            deviceCapability = runCatching { aiRepository.getDeviceAiCapability() }.getOrNull(),
            conversations = core.conversations,
            activeConversationId = convId,
            messages = core.messages,
            selectedMode = mode,
            focusPassageUrn = focusUrn,
            targetNoteIdForSummaryPreview = targetNoteId.value,
            targetNoteTitleForSummaryPreview = targetNoteTitle.value,
            includePersonalNotesInRag = incNotes,
            localOnlyAiMode = core.localOnly,
            sessionConsentedProviderIds = consented,
            pendingCloudConsent = consent,
            isStreaming = streaming,
            streamingBuffer = buf,
            streamingRetrievedRefs = streamingRefs.value,
            connectionCheckResult = connectionResult.value,
            statusBanner = statusBanner.value,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AiChatUiState(),
    )

    fun applyInitialContext(
        passageUrn: String? = null,
        noteSummaryId: String? = null,
        noteSummaryTitle: String? = null,
    ) {
        if (!passageUrn.isNullOrBlank()) {
            focusPassageUrn.value = passageUrn
        }
        if (!noteSummaryId.isNullOrBlank()) {
            targetNoteId.value = noteSummaryId
            targetNoteTitle.value = noteSummaryTitle
            selectedMode.value = VedicAiMode.NOTE_SUMMARIZER
            includeNotes.value = true
        }
    }

    fun selectMode(mode: VedicAiMode) {
        selectedMode.value = mode
    }

    fun clearFocusPassage() {
        focusPassageUrn.value = null
    }

    fun toggleIncludePersonalNotes() {
        includeNotes.value = !includeNotes.value
    }

    fun setLocalOnlyAiMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setLocalOnlyAiMode(enabled)
        }
    }

    fun selectConversation(conversationId: String) {
        activeConversationId.value = conversationId
        val conv = uiState.value.conversations.firstOrNull { it.id == conversationId }
        if (conv != null) {
            selectedMode.value = conv.aiMode
        }
    }

    fun startNewConversation() {
        activeConversationId.value = null
        streamingBuffer.value = ""
        streamingRefs.value = emptyList()
    }

    fun submitQuery(rawQuery: String, grantCloudConsentNow: Boolean = false) {
        val query = rawQuery.trim()
        if (query.isEmpty() || isStreaming.value) return
        val provider = uiState.value.activeProvider ?: return

        if (grantCloudConsentNow) {
            consentedProviderIds.value = consentedProviderIds.value + provider.id
            pendingConsent.value = null
        }

        if (!provider.isLocal) {
            if (uiState.value.localOnlyAiMode) {
                statusBanner.value = "Blocked external request to ${provider.displayName} because Local-Only AI Mode is ON. Switch to Ollama or LiteRT-LM, or disable Local-Only Mode in Settings."
                return
            }
            if (provider.id !in consentedProviderIds.value) {
                pendingConsent.value = PendingCloudConsent(
                    query = query,
                    provider = provider,
                    includesNotes = includeNotes.value,
                )
                return
            }
        }

        launchGeneration(query = query, provider = provider)
    }

    fun confirmPendingCloudConsent() {
        val pending = pendingConsent.value ?: return
        submitQuery(pending.query, grantCloudConsentNow = true)
    }

    fun dismissPendingCloudConsent() {
        pendingConsent.value = null
    }

    fun stopStreaming() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        isStreaming.value = false
        viewModelScope.launch {
            liteRtEngine.cancelAndRelease()
        }
    }

    private fun launchGeneration(query: String, provider: AiProviderProfile) {
        activeGenerationJob?.cancel()
        activeGenerationJob = viewModelScope.launch {
            val langCode = settingsStore.languagePreferences.first().aiResponseLanguageCode
            val languageName = when (langCode.lowercase()) {
                "or" -> "Odia (ଓଡ଼ିଆ)"
                "hi" -> "Hindi (हिन्दी)"
                "sa" -> "Sanskrit"
                else -> "English"
            }

            val modelId = if (provider.kind == AiProviderKind.LITERT_LM) {
                uiState.value.localModels.firstOrNull { it.isReady }?.displayName ?: provider.defaultModel
            } else {
                provider.defaultModel
            }

            val convId = activeConversationId.value ?: aiRepository.createConversation(
                title = query.take(42),
                folderName = null,
                aiMode = selectedMode.value,
                providerId = provider.id,
                modelId = modelId,
            ).also { created ->
                activeConversationId.value = created
            }

            val historyPairs = uiState.value.messages.map { it.role to it.content }
            aiRepository.appendMessage(
                conversationId = convId,
                role = "USER",
                content = query,
                verifiedCitations = emptyList(),
                retrievedUrns = emptyList(),
                isAiGenerated = false,
            )

            isStreaming.value = true
            streamingBuffer.value = ""
            streamingRefs.value = emptyList()
            statusBanner.value = null

            val localModel = if (provider.kind == AiProviderKind.LITERT_LM) {
                uiState.value.localModels.firstOrNull { it.isReady }
            } else {
                null
            }

            orchestrator.askStream(
                AiAskRequest(
                    query = query,
                    mode = selectedMode.value,
                    provider = provider,
                    modelId = modelId,
                    localModel = localModel,
                    focusPassageUrn = focusPassageUrn.value,
                    includeUserNotes = includeNotes.value,
                    cloudConsentGranted = provider.isLocal || provider.id in consentedProviderIds.value,
                    responseLanguageName = languageName,
                    conversationHistory = historyPairs,
                ),
            ).collect { event ->
                when (event) {
                    is AiStreamEvent.ContextReady -> {
                        streamingRefs.value = event.bundle.retrievedUrns
                    }
                    is AiStreamEvent.Delta -> {
                        streamingBuffer.value += event.textChunk
                    }
                    is AiStreamEvent.Completed -> {
                        isStreaming.value = false
                        streamingBuffer.value = ""
                        streamingRefs.value = emptyList()
                        aiRepository.appendMessage(
                            conversationId = convId,
                            role = "ASSISTANT",
                            content = event.fullContent.ifBlank { "No response text was produced." },
                            verifiedCitations = event.verifiedCitations,
                            retrievedUrns = event.retrievedUrns,
                            isAiGenerated = true,
                        )
                        if (event.rejectedMentions.isNotEmpty()) {
                            statusBanner.value = "CitationValidator omitted ${event.rejectedMentions.size} unverified reference(s) not present in the local corpus."
                        }
                    }
                    is AiStreamEvent.Failed -> {
                        isStreaming.value = false
                        streamingBuffer.value = ""
                        statusBanner.value = event.error.userMessage
                    }
                }
            }
        }
    }

    fun branchFromMessage(messageId: String) {
        val currentId = activeConversationId.value ?: return
        viewModelScope.launch {
            val branched = aiRepository.branchConversationFromMessage(currentId, messageId)
            activeConversationId.value = branched
            statusBanner.value = "Created branched thread from selected reply."
        }
    }

    fun saveAssistantReplyAsNote(message: AiMessageModel) {
        viewModelScope.launch {
            val title = "Vedic AI Study Note"
            val citationsBlock = if (message.verifiedCitations.isNotEmpty()) {
                "\n\n### Verified References\n" + message.verifiedCitations.joinToString("\n") {
                    "- [${it.displayLabel}](${it.canonicalUrn})"
                }
            } else {
                ""
            }
            val body = "> Generated with AI assistance — verify against primary Sanskrit commentary.\n\n" +
                message.content + citationsBlock
            notesRepository.saveNote(
                noteId = null,
                title = title,
                markdownBody = body,
                aiAssistedSummary = "AI-assisted study export (${message.verifiedCitations.size} verified citations)",
                tags = listOf("vedic-ai"),
                saveVersionSnapshot = true,
                changeOrigin = "AI_EXPORT",
            )
            statusBanner.value = "Saved reply to Vedic Notes with AI provenance disclosure."
        }
    }

    fun applyPreviewSummaryToTargetNote(summaryText: String) {
        val noteId = targetNoteId.value ?: return
        viewModelScope.launch {
            val note = notesRepository.getNoteById(noteId) ?: return@launch
            notesRepository.saveNote(
                noteId = note.id,
                title = note.title,
                markdownBody = note.markdownBody,
                aiAssistedSummary = summaryText.take(320),
                notebookId = note.notebookId,
                tags = note.tags.map { it.name },
                isPinned = note.isPinned,
                saveVersionSnapshot = true,
                changeOrigin = "AI_ASSISTED",
            )
            targetNoteId.value = null
            targetNoteTitle.value = null
            statusBanner.value = "Applied approved AI TL;DR summary to '${note.title}'."
        }
    }

    fun assignFolderToActiveConversation(folderName: String) {
        val current = uiState.value.conversations.firstOrNull { it.id == activeConversationId.value } ?: return
        viewModelScope.launch {
            aiRepository.updateConversationMetadata(
                conversationId = current.id,
                title = current.title,
                folderName = folderName,
                aiMode = current.aiMode,
            )
        }
    }

    fun deleteConversation(conversationId: String) {
        viewModelScope.launch {
            aiRepository.deleteConversation(conversationId)
            if (activeConversationId.value == conversationId) {
                activeConversationId.value = null
            }
        }
    }

    fun selectProvider(providerId: String) {
        viewModelScope.launch {
            aiRepository.setActiveProvider(providerId)
            connectionResult.value = null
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
            }.onSuccess {
                statusBanner.value = "Saved ${displayName.ifBlank { kind.displayName }} profile (Tink key encrypted)."
            }.onFailure { err ->
                statusBanner.value = err.message ?: "Failed saving provider profile."
            }
        }
    }

    fun testProvider(provider: AiProviderProfile) {
        viewModelScope.launch {
            connectionResult.value = null
            connectionResult.value = aiRepository.testProviderConnection(provider)
        }
    }

    fun importLiteRtModel(
        displayName: String,
        fileName: String,
        inputStream: InputStream,
        backend: LiteRtBackendPreference,
        minRamGb: Int = 4,
    ) {
        viewModelScope.launch {
            runCatching {
                aiRepository.importLiteRtModel(displayName, fileName, inputStream, backend, minRamGb)
            }.onSuccess { model ->
                statusBanner.value = "Imported '${model.displayName}' (SHA-256: ${model.sha256.take(12)}…)."
            }.onFailure { err ->
                statusBanner.value = "Model import failed: ${err.message}"
            }
        }
    }

    fun updateLocalModelBackend(model: LocalAiModelInfo, backend: LiteRtBackendPreference) {
        viewModelScope.launch {
            aiRepository.updateLocalModelBackend(model, backend)
        }
    }

    fun deleteLocalModel(model: LocalAiModelInfo) {
        viewModelScope.launch {
            aiRepository.deleteLocalModel(model)
        }
    }

    fun removeApiKey(providerId: String) {
        viewModelScope.launch {
            credentialStore.removeApiKey(providerId)
            statusBanner.value = "Removed encrypted API key from Tink vault."
        }
    }

    fun dismissStatusBanner() {
        statusBanner.value = null
    }
}
