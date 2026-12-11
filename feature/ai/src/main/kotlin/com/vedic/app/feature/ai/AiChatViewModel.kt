package com.vedic.app.feature.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.ai.AiAskRequest
import com.vedic.app.core.ai.AiAttachmentPayload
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
import com.vedic.app.core.model.VedicLanguageCatalog
import com.vedic.app.core.navigation.PendingAiLaunchContext
import com.vedic.app.data.learning.LearningRepository
import com.vedic.app.data.notes.NoteModel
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
    val editTargetMessageId: String? = null,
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
    val availableNotes: List<NoteModel> = emptyList(),
    val selectedMode: VedicAiMode = VedicAiMode.GENERAL_ASK,
    val focusPassageUrn: String? = null,
    val targetNoteIdForSummaryPreview: String? = null,
    val targetNoteTitleForSummaryPreview: String? = null,
    val prefillPrompt: String? = null,
    val includePersonalNotesInRag: Boolean = false,
    val webSearchEnabled: Boolean = false,
    val localOnlyAiMode: Boolean = false,
    val aiResponseLanguageCode: String = "en",
    val hasPermanentCloudConsent: Boolean = false,
    val sessionConsentedProviderIds: Set<String> = emptySet(),
    val pendingCloudConsent: PendingCloudConsent? = null,
    val pendingAttachments: List<AiAttachmentPayload> = emptyList(),
    val isProcessingAttachment: Boolean = false,
    val isStreaming: Boolean = false,
    val streamingBuffer: String = "",
    val streamingRetrievedRefs: List<String> = emptyList(),
    val connectionCheckResult: ProviderConnectionCheckResult? = null,
    val discoveredModels: List<String> = emptyList(),
    val isFetchingModels: Boolean = false,
    val statusBanner: String? = null,
) {
    val hasConfiguredBackend: Boolean
        get() {
            val active = activeProvider ?: return false
            return when (active.kind) {
                AiProviderKind.LITERT_LM -> localModels.any { it.isReady }
                AiProviderKind.OLLAMA -> active.baseUrl.isNotBlank()
                else -> !localOnlyAiMode && (!active.requiresAuthKey || active.hasApiKeyConfigured)
            }
        }
}

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val aiRepository: AiRepository,
    private val orchestrator: VedicAiOrchestrator,
    private val settingsStore: VedicSettingsStore,
    private val credentialStore: EncryptedCredentialStore,
    private val notesRepository: NotesRepository,
    private val learningRepository: LearningRepository,
    private val liteRtEngine: LiteRtLmLocalEngine,
) : ViewModel() {

    private val activeConversationId = MutableStateFlow<String?>(null)
    private val selectedMode = MutableStateFlow(VedicAiMode.GENERAL_ASK)
    private val focusPassageUrn = MutableStateFlow<String?>(null)
    private val targetNoteId = MutableStateFlow<String?>(null)
    private val targetNoteTitle = MutableStateFlow<String?>(null)
    private val prefillPromptFlow = MutableStateFlow<String?>(null)
    private val includeNotes = MutableStateFlow(false)
    private val webSearchFlow = MutableStateFlow(false)
    private val consentedProviderIds = MutableStateFlow<Set<String>>(emptySet())
    private val pendingConsent = MutableStateFlow<PendingCloudConsent?>(null)
    private val pendingAttachmentsFlow = MutableStateFlow<List<AiAttachmentPayload>>(emptyList())
    private val isProcessingAttachmentFlow = MutableStateFlow(false)
    private val isStreaming = MutableStateFlow(false)
    private val streamingBuffer = MutableStateFlow("")
    private val streamingRefs = MutableStateFlow<List<String>>(emptyList())
    private val connectionResult = MutableStateFlow<ProviderConnectionCheckResult?>(null)
    private val discoveredModelsFlow = MutableStateFlow<List<String>>(emptyList())
    private val isFetchingModelsFlow = MutableStateFlow(false)
    private val statusBanner = MutableStateFlow<String?>(null)

    private var activeGenerationJob: Job? = null

    init {
        viewModelScope.launch {
            aiRepository.ensureDefaultProvidersSeeded()
            includeNotes.value = settingsStore.aiInferencePreferences.first().includePersonalNotesByDefault
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val activeMessagesFlow = activeConversationId.flatMapLatest { convId ->
        if (convId == null) flowOf(emptyList()) else aiRepository.observeMessages(convId)
    }

    private val coreBundle = combine(
        aiRepository.observeProviders(),
        aiRepository.observeLocalModels(),
        aiRepository.observeConversations(),
        activeMessagesFlow,
        combine(
            settingsStore.localOnlyAiMode,
            settingsStore.cloudAiPrivacyConsentAccepted,
            notesRepository.observeActiveNotes(),
            settingsStore.languagePreferences,
        ) { l, consentAccepted, n, langPrefs ->
            listOf(l, consentAccepted, n, langPrefs.aiResponseLanguageCode)
        },
    ) { providers, models, convs, msgs, metaList ->
        @Suppress("UNCHECKED_CAST")
        AiCoreBundle(
            providers = providers,
            localModels = models,
            conversations = convs,
            messages = msgs,
            localOnly = metaList[0] as Boolean,
            permanentCloudConsent = metaList[1] as Boolean,
            notes = metaList[2] as List<NoteModel>,
            aiResponseLanguageCode = metaList[3] as String,
        )
    }

    val uiState: StateFlow<AiChatUiState> = combine(
        coreBundle,
        activeConversationId,
        selectedMode,
        combine(focusPassageUrn, prefillPromptFlow) { f, p -> f to p },
        combine(
            includeNotes,
            consentedProviderIds,
            pendingConsent,
            isStreaming,
            streamingBuffer,
        ) { incNotes, consented, consent, streaming, buf ->
            listOf(incNotes, consented, consent, streaming, buf)
        },
        combine(
            connectionResult,
            discoveredModelsFlow,
            isFetchingModelsFlow,
            statusBanner,
            combine(webSearchFlow, pendingAttachmentsFlow, isProcessingAttachmentFlow) { ws, atts, proc ->
                Triple(ws, atts, proc)
            },
        ) { conn, models, fetching, banner, extraTriple ->
            listOf(conn, models, fetching, banner, extraTriple)
        },
    ) { values ->
        AiChatNoteStudyHelper.buildUiState(
            values = values,
            targetNoteId = targetNoteId.value,
            targetNoteTitle = targetNoteTitle.value,
            streamingRefs = streamingRefs.value,
            deviceCapability = runCatching { aiRepository.getDeviceAiCapability() }.getOrNull(),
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

    fun applyPendingContext(context: PendingAiLaunchContext) {
        context.conversationId?.let { conversationId ->
            selectConversation(conversationId)
            return
        }
        val passageUrn = context.focusPassageUrn
        if (!passageUrn.isNullOrBlank()) {
            focusPassageUrn.value = passageUrn
        }
        if (context.includeNotes) {
            includeNotes.value = true
        }
        val noteId = context.noteId
        if (!noteId.isNullOrBlank()) {
            targetNoteId.value = noteId
            val providedTitle = context.noteTitle
            if (!providedTitle.isNullOrBlank()) {
                targetNoteTitle.value = providedTitle
            } else {
                viewModelScope.launch {
                    targetNoteTitle.value = notesRepository.getNoteById(noteId)?.title
                }
            }
        }
        context.modeName?.let { raw ->
            selectedMode.value = resolveAiModeFromName(raw)
        }
        val prompt = context.prompt
        if (!prompt.isNullOrBlank()) {
            prefillPromptFlow.value = prompt
        }
    }

    fun consumePrefillPrompt() {
        prefillPromptFlow.value = null
    }

    fun selectMode(mode: VedicAiMode) {
        selectedMode.value = mode
    }

    fun clearFocusPassage() {
        focusPassageUrn.value = null
    }

    fun attachNoteContext(note: NoteModel) {
        targetNoteId.value = note.id
        targetNoteTitle.value = note.title
        includeNotes.value = true
        statusBanner.value = "Attached note '${note.title}' as context."
    }

    fun clearAttachedNote() {
        targetNoteId.value = null
        targetNoteTitle.value = null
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

    fun toggleWebSearch() {
        if (uiState.value.localOnlyAiMode) {
            statusBanner.value = "Web Search is disabled while Local-Only AI Mode is ON."
            return
        }
        webSearchFlow.value = !webSearchFlow.value
    }

    fun addPendingAttachment(attachment: AiAttachmentPayload) {
        val existing = pendingAttachmentsFlow.value
        if (existing.size >= 5) {
            statusBanner.value = "You can attach up to 5 files per message."
            return
        }
        pendingAttachmentsFlow.value = existing + attachment
    }

    fun removePendingAttachment(attachmentId: String) {
        pendingAttachmentsFlow.value = pendingAttachmentsFlow.value.filterNot { it.id == attachmentId }
    }

    fun clearPendingAttachments() {
        pendingAttachmentsFlow.value = emptyList()
    }

    fun setProcessingAttachment(processing: Boolean) {
        isProcessingAttachmentFlow.value = processing
    }

    fun showStatusMessage(message: String) {
        statusBanner.value = message
    }

    fun submitQuery(rawQuery: String, grantCloudConsentNow: Boolean = false) {
        val attachments = pendingAttachmentsFlow.value
        val trimmed = rawQuery.trim()
        val query = when {
            trimmed.isNotEmpty() -> trimmed
            attachments.isNotEmpty() -> "Analyze the attached ${if (attachments.size == 1) attachments.first().kind.label.lowercase() else "files"} and explain key insights."
            else -> ""
        }
        if (query.isEmpty() || isStreaming.value) return
        val provider = uiState.value.activeProvider ?: return

        if (!canDispatchWithPrivacyCheck(query = query, provider = provider, grantCloudConsentNow = grantCloudConsentNow, editTargetMessageId = null)) {
            return
        }

        pendingAttachmentsFlow.value = emptyList()
        launchGeneration(query = query, provider = provider, attachments = attachments)
    }

    /**
     * Edits a previously sent user prompt inline (Gemini / ChatGPT style), removes all messages
     * generated after that turn, and regenerates a fresh response from that conversation point.
     */
    fun editUserMessageAndRegenerate(
        messageId: String,
        updatedPrompt: String,
        grantCloudConsentNow: Boolean = false,
    ) {
        val convId = activeConversationId.value ?: return
        val cleanedQuery = updatedPrompt.trim()
        if (cleanedQuery.isEmpty() || isStreaming.value) return
        val provider = uiState.value.activeProvider ?: return

        if (
            !canDispatchWithPrivacyCheck(
                query = cleanedQuery,
                provider = provider,
                grantCloudConsentNow = grantCloudConsentNow,
                editTargetMessageId = messageId,
            )
        ) {
            return
        }

        activeGenerationJob?.cancel()
        activeGenerationJob = viewModelScope.launch {
            val langCode = settingsStore.languagePreferences.first().aiResponseLanguageCode
            val languageName = VedicLanguageCatalog.promptNameForCode(langCode)
            val modelId = resolveEffectiveModelId(provider)
            val priorHistory = aiRepository.updateMessageAndTruncateAfter(
                conversationId = convId,
                messageId = messageId,
                updatedContent = cleanedQuery,
            )
            collectOrchestratorStream(
                convId = convId,
                query = cleanedQuery,
                provider = provider,
                modelId = modelId,
                languageName = languageName,
                historyPairs = priorHistory,
                attachments = emptyList(),
            )
        }
    }

    private fun canDispatchWithPrivacyCheck(
        query: String,
        provider: AiProviderProfile,
        grantCloudConsentNow: Boolean,
        editTargetMessageId: String?,
    ): Boolean {
        if (grantCloudConsentNow) {
            consentedProviderIds.value = consentedProviderIds.value + provider.id
            pendingConsent.value = null
        }

        val hasConsent = provider.isLocal ||
            uiState.value.hasPermanentCloudConsent ||
            provider.id in consentedProviderIds.value

        if (!provider.isLocal) {
            if (uiState.value.localOnlyAiMode) {
                statusBanner.value = "Blocked external request to ${provider.displayName} because Local-Only AI Mode is ON. Switch to Ollama or LiteRT-LM, or adjust privacy in Settings → Vedic AI."
                return false
            }
            if (!hasConsent) {
                pendingConsent.value = PendingCloudConsent(
                    query = query,
                    provider = provider,
                    includesNotes = includeNotes.value,
                    editTargetMessageId = editTargetMessageId,
                )
                return false
            }
        }
        return true
    }

    fun confirmPendingCloudConsent(dontAskAgain: Boolean = false) {
        val pending = pendingConsent.value ?: return
        if (dontAskAgain) {
            viewModelScope.launch {
                settingsStore.setCloudAiPrivacyConsentAccepted(true)
            }
        }
        if (pending.editTargetMessageId != null) {
            editUserMessageAndRegenerate(
                messageId = pending.editTargetMessageId,
                updatedPrompt = pending.query,
                grantCloudConsentNow = true,
            )
        } else {
            submitQuery(pending.query, grantCloudConsentNow = true)
        }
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

    fun setAiResponseLanguage(languageCode: String) {
        viewModelScope.launch {
            settingsStore.updateLanguagePreferences { it.copy(aiResponseLanguageCode = languageCode) }
            val spec = VedicLanguageCatalog.findByCode(languageCode)
            statusBanner.value = "Vedic AI responses strictly set to ${spec.promptDisplayName}."
        }
    }

    private fun resolveEffectiveModelId(provider: AiProviderProfile): String =
        if (provider.kind == AiProviderKind.LITERT_LM) {
            uiState.value.localModels.firstOrNull { it.isReady }?.displayName ?: provider.defaultModel
        } else {
            provider.defaultModel
        }

    private fun launchGeneration(
        query: String,
        provider: AiProviderProfile,
        attachments: List<AiAttachmentPayload> = emptyList(),
    ) {
        activeGenerationJob?.cancel()
        activeGenerationJob = viewModelScope.launch {
            val langCode = settingsStore.languagePreferences.first().aiResponseLanguageCode
            val languageName = VedicLanguageCatalog.promptNameForCode(langCode)
            val modelId = resolveEffectiveModelId(provider)

            val convId = activeConversationId.value ?: aiRepository.createConversation(
                title = query.take(42),
                folderName = null,
                aiMode = selectedMode.value,
                providerId = provider.id,
                modelId = modelId,
            ).also { created ->
                activeConversationId.value = created
            }

            val savedUserText = if (attachments.isEmpty()) {
                query
            } else {
                val badgeLine = attachments.joinToString("  ") { "[${it.kind.label}: ${it.displayName}]" }
                "$badgeLine\n\n$query"
            }

            val historyPairs = uiState.value.messages.map { it.role to it.content }
            aiRepository.appendMessage(
                conversationId = convId,
                role = "USER",
                content = savedUserText,
                verifiedCitations = emptyList(),
                retrievedUrns = emptyList(),
                isAiGenerated = false,
            )

            collectOrchestratorStream(
                convId = convId,
                query = query,
                provider = provider,
                modelId = modelId,
                languageName = languageName,
                historyPairs = historyPairs,
                attachments = attachments,
            )
        }
    }

    private suspend fun collectOrchestratorStream(
        convId: String,
        query: String,
        provider: AiProviderProfile,
        modelId: String,
        languageName: String,
        historyPairs: List<Pair<String, String>>,
        attachments: List<AiAttachmentPayload>,
    ) {
        isStreaming.value = true
        streamingBuffer.value = ""
        streamingRefs.value = emptyList()
        statusBanner.value = null
        val localModel = if (provider.kind == AiProviderKind.LITERT_LM) {
            uiState.value.localModels.firstOrNull { it.isReady }
        } else {
            null
        }
        val request = AiAskRequest(
            query = query,
            mode = selectedMode.value,
            provider = provider,
            modelId = modelId,
            localModel = localModel,
            focusPassageUrn = focusPassageUrn.value,
            includeUserNotes = includeNotes.value,
            enableWebSearch = webSearchFlow.value && !uiState.value.localOnlyAiMode,
            cloudConsentGranted = provider.isLocal ||
                uiState.value.hasPermanentCloudConsent ||
                provider.id in consentedProviderIds.value,
            responseLanguageName = languageName,
            conversationHistory = historyPairs,
            attachments = attachments,
        )
        AiChatNoteStudyHelper.streamReplyIntoConversation(
            conversationId = convId,
            request = request,
            orchestrator = orchestrator,
            aiRepository = aiRepository,
            onRefsReady = { streamingRefs.value = it },
            onDelta = { streamingBuffer.value += it },
            onCompleted = { rejectedCount ->
                isStreaming.value = false
                streamingBuffer.value = ""
                streamingRefs.value = emptyList()
                if (rejectedCount > 0) {
                    statusBanner.value = "CitationValidator omitted $rejectedCount unverified reference(s) not present in the local corpus."
                }
            },
            onFailed = { message ->
                isStreaming.value = false
                streamingBuffer.value = ""
                statusBanner.value = message
            },
        )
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
            AiChatNoteStudyHelper.saveAssistantReplyAsNote(
                notesRepository = notesRepository,
                focusPassageUrn = uiState.value.focusPassageUrn,
                message = message,
            )
            statusBanner.value = "Saved reply to Vedic Notes with AI provenance disclosure."
        }
    }

    fun appendAssistantReplyToNote(noteId: String, message: AiMessageModel) {
        viewModelScope.launch {
            val title = AiChatNoteStudyHelper.appendAssistantReplyToNote(notesRepository, noteId, message)
                ?: return@launch
            statusBanner.value = "Appended AI insight to '$title' (previous version preserved in history)."
        }
    }

    fun createFlashcardsFromReply(message: AiMessageModel) {
        viewModelScope.launch {
            val count = AiChatNoteStudyHelper.createFlashcardsFromReply(
                learningRepository = learningRepository,
                focusPassageUrn = uiState.value.focusPassageUrn,
                message = message,
            )
            statusBanner.value = if (count == 1) {
                "Saved 1 study flashcard to Study → Flashcards."
            } else {
                "Created $count flashcards in Study → Flashcards."
            }
        }
    }

    fun applyPreviewSummaryToTargetNote(summaryText: String) {
        val noteId = targetNoteId.value ?: return
        viewModelScope.launch {
            val title = AiChatNoteStudyHelper.applyPreviewSummaryToTargetNote(notesRepository, noteId, summaryText)
                ?: return@launch
            targetNoteId.value = null
            targetNoteTitle.value = null
            statusBanner.value = "Applied approved AI TL;DR summary to '$title'."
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
            discoveredModelsFlow.value = emptyList()
            val selected = uiState.value.providers.firstOrNull { it.id == providerId } ?: return@launch
            val canAutoFetch = selected.kind != AiProviderKind.LITERT_LM &&
                (selected.isLocal || !uiState.value.localOnlyAiMode) &&
                (!selected.requiresAuthKey || selected.hasApiKeyConfigured)
            if (canAutoFetch) {
                fetchModelsForDraft(selected.kind, selected.displayName, selected.baseUrl, null, selected.id)
            }
        }
    }

    fun selectModelForActiveProvider(modelId: String) {
        val active = uiState.value.activeProvider ?: return
        val trimmed = modelId.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            aiRepository.saveProviderConfig(active.id, active.kind, active.displayName, active.baseUrl, trimmed, null, true)
            statusBanner.value = "Switched model to $trimmed"
        }
    }

    fun fetchModelsForDraft(kind: AiProviderKind, displayName: String, baseUrl: String, typedApiKey: String?, existingProviderId: String?) {
        viewModelScope.launch {
            isFetchingModelsFlow.value = true
            try {
                val res = aiRepository.discoverModelsWithKey(kind, displayName, baseUrl, typedApiKey, existingProviderId)
                connectionResult.value = res
                discoveredModelsFlow.value = res.discoveredModels
            } finally {
                isFetchingModelsFlow.value = false
            }
        }
    }

    fun saveProviderProfile(providerId: String?, kind: AiProviderKind, displayName: String, baseUrl: String, defaultModel: String, apiKey: String?, activate: Boolean) {
        viewModelScope.launch {
            AiChatNoteStudyHelper.saveAndOptionallyDiscoverProvider(
                aiRepository = aiRepository,
                providerId = providerId,
                kind = kind,
                displayName = displayName,
                baseUrl = baseUrl,
                defaultModel = defaultModel,
                apiKey = apiKey,
                activate = activate,
                onBanner = { statusBanner.value = it },
                onDiscoveryState = { loading, res ->
                    isFetchingModelsFlow.value = loading
                    if (res != null) {
                        connectionResult.value = res
                        discoveredModelsFlow.value = res.discoveredModels
                    }
                },
            )
        }
    }

    fun testProvider(provider: AiProviderProfile) =
        fetchModelsForDraft(provider.kind, provider.displayName, provider.baseUrl, null, provider.id)

    fun importLiteRtModel(displayName: String, fileName: String, inputStream: InputStream, backend: LiteRtBackendPreference, minRamGb: Int = 4) {
        viewModelScope.launch {
            statusBanner.value = AiChatNoteStudyHelper.importLiteRtModelWithMessage(
                aiRepository, displayName, fileName, inputStream, backend, minRamGb,
            )
        }
    }

    fun updateLocalModelBackend(model: LocalAiModelInfo, backend: LiteRtBackendPreference) { viewModelScope.launch { aiRepository.updateLocalModelBackend(model, backend) } }
    fun deleteLocalModel(model: LocalAiModelInfo) { viewModelScope.launch { aiRepository.deleteLocalModel(model) } }
    fun removeApiKey(providerId: String) {
        viewModelScope.launch {
            credentialStore.removeApiKey(providerId)
            statusBanner.value = "Removed encrypted API key from Tink vault."
        }
    }
    fun dismissStatusBanner() { statusBanner.value = null }
    private fun resolveAiModeFromName(raw: String): VedicAiMode = AiChatNoteStudyHelper.resolveAiModeFromName(raw)
}
