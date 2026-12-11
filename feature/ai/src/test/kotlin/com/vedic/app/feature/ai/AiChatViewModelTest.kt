package com.vedic.app.feature.ai

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.ai.AiMessageModel
import com.vedic.app.core.ai.AiProviderKind
import com.vedic.app.core.ai.AiProviderProfile
import com.vedic.app.core.ai.AiRepository
import com.vedic.app.core.ai.AiStreamEvent
import com.vedic.app.core.ai.LiteRtLmLocalEngine
import com.vedic.app.core.ai.VedicAiMode
import com.vedic.app.core.ai.VedicAiOrchestrator
import com.vedic.app.core.datastore.EncryptedCredentialStore
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.AiInferencePreferences
import com.vedic.app.core.model.LanguagePreferences
import com.vedic.app.core.rag.ValidatedCitation
import com.vedic.app.data.notes.NotesRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AiChatViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun cloudSubmissionRequiresExplicitConsentBeforeStreaming() = runTest {
        val cloudProvider = AiProviderProfile(
            id = "gemini-cloud",
            kind = AiProviderKind.GEMINI,
            displayName = "Google Gemini",
            baseUrl = "https://generativelanguage.googleapis.com",
            defaultModel = "gemini-2.5-flash",
            isLocal = false,
            isActive = true,
            hasApiKeyConfigured = true,
        )

        val aiRepository = mockk<AiRepository>(relaxed = true)
        every { aiRepository.observeProviders() } returns flowOf(listOf(cloudProvider))
        every { aiRepository.observeLocalModels() } returns flowOf(emptyList())
        every { aiRepository.observeConversations() } returns flowOf(emptyList())
        every { aiRepository.observeMessages(any()) } returns flowOf(emptyList())
        coEvery { aiRepository.createConversation(any(), any(), any(), any(), any(), any(), any()) } returns "conv-1"
        coEvery { aiRepository.appendMessage(any(), any(), any(), any(), any(), any()) } returns "msg-1"

        val orchestrator = mockk<VedicAiOrchestrator>()
        val validated = ValidatedCitation(
            rawMention = "BG 2.47",
            canonicalUrn = "vedic:bg:2.47",
            scriptureId = "bhagavad-gita",
            canonicalRef = "2.47",
            displayLabel = "Bhagavad Gita 2.47",
            previewText = "Thy right is to work only...",
            isVerified = true,
        )
        every { orchestrator.askStream(any()) } returns flowOf(
            AiStreamEvent.Delta("Act without attachment "),
            AiStreamEvent.Completed(
                fullContent = "Act without attachment per BG 2.47.",
                verifiedCitations = listOf(validated),
                rejectedMentions = emptyList(),
                retrievedUrns = listOf("vedic:bg:2.47"),
            ),
        )

        val settingsStore = mockk<VedicSettingsStore>(relaxed = true)
        every { settingsStore.localOnlyAiMode } returns MutableStateFlow(false)
        every { settingsStore.cloudAiPrivacyConsentAccepted } returns MutableStateFlow(false)
        every { settingsStore.languagePreferences } returns flowOf(LanguagePreferences())
        every { settingsStore.aiInferencePreferences } returns flowOf(AiInferencePreferences())

        val notesRepository = mockk<NotesRepository>(relaxed = true)
        every { notesRepository.observeActiveNotes() } returns flowOf(emptyList())

        val vm = AiChatViewModel(
            aiRepository = aiRepository,
            orchestrator = orchestrator,
            settingsStore = settingsStore,
            credentialStore = mockk<EncryptedCredentialStore>(relaxed = true),
            notesRepository = notesRepository,
            learningRepository = mockk(relaxed = true),
            liteRtEngine = mockk<LiteRtLmLocalEngine>(relaxed = true),
        )

        // Ensure initial combine catches provider
        val readyState = vm.uiState.first { it.activeProvider != null }
        assertThat(readyState.activeProvider?.id).isEqualTo("gemini-cloud")

        // First submit without consent must prompt consent dialog rather than calling orchestrator
        vm.submitQuery("What does BG 2.47 teach?")
        assertThat(vm.uiState.value.pendingCloudConsent).isNotNull()

        // Confirming consent with dontAskAgain persists preference and dispatches the stream
        vm.confirmPendingCloudConsent(dontAskAgain = true)
        assertThat(vm.uiState.value.pendingCloudConsent).isNull()
        coVerify(exactly = 1) {
            settingsStore.setCloudAiPrivacyConsentAccepted(true)
        }
        coVerify(exactly = 1) {
            aiRepository.appendMessage("conv-1", "ASSISTANT", any(), listOf(validated), any(), true)
        }
    }

    @Test
    fun editingUserMessageTruncatesSubsequentMessagesAndRegenerates() = runTest {
        val localOllama = AiProviderProfile(
            id = "ollama-local",
            kind = AiProviderKind.OLLAMA,
            displayName = "Ollama (Local LAN)",
            baseUrl = "http://127.0.0.1:11434",
            defaultModel = "qwen2.5:7b",
            isLocal = true,
            isActive = true,
            hasApiKeyConfigured = false,
        )
        val initialMsgs = listOf(
            AiMessageModel(
                id = "m-user-1",
                conversationId = "conv-edit",
                role = "USER",
                content = "Explain Karma",
                verifiedCitations = emptyList(),
                retrievedUrns = emptyList(),
                isAiGenerated = false,
                createdAtEpochMs = 100L,
            ),
            AiMessageModel(
                id = "m-assistant-1",
                conversationId = "conv-edit",
                role = "ASSISTANT",
                content = "Initial reply",
                verifiedCitations = emptyList(),
                retrievedUrns = emptyList(),
                isAiGenerated = true,
                createdAtEpochMs = 200L,
            ),
        )

        val aiRepository = mockk<AiRepository>(relaxed = true)
        every { aiRepository.observeProviders() } returns flowOf(listOf(localOllama))
        every { aiRepository.observeLocalModels() } returns flowOf(emptyList())
        every { aiRepository.observeConversations() } returns flowOf(emptyList())
        every { aiRepository.observeMessages("conv-edit") } returns flowOf(initialMsgs)
        coEvery {
            aiRepository.updateMessageAndTruncateAfter("conv-edit", "m-user-1", "Explain Nishkama Karma")
        } returns emptyList()
        coEvery { aiRepository.appendMessage(any(), any(), any(), any(), any(), any()) } returns "m-assistant-2"

        val orchestrator = mockk<VedicAiOrchestrator>()
        every { orchestrator.askStream(any()) } returns flowOf(
            AiStreamEvent.Completed(
                fullContent = "Nishkama Karma means selfless action.",
                verifiedCitations = emptyList(),
                rejectedMentions = emptyList(),
                retrievedUrns = emptyList(),
            ),
        )

        val settingsStore = mockk<VedicSettingsStore>(relaxed = true)
        every { settingsStore.localOnlyAiMode } returns MutableStateFlow(true)
        every { settingsStore.cloudAiPrivacyConsentAccepted } returns MutableStateFlow(false)
        every { settingsStore.languagePreferences } returns flowOf(LanguagePreferences())
        every { settingsStore.aiInferencePreferences } returns flowOf(AiInferencePreferences())

        val vm = AiChatViewModel(
            aiRepository = aiRepository,
            orchestrator = orchestrator,
            settingsStore = settingsStore,
            credentialStore = mockk(relaxed = true),
            notesRepository = mockk<NotesRepository>(relaxed = true).apply {
                every { observeActiveNotes() } returns flowOf(emptyList())
            },
            learningRepository = mockk(relaxed = true),
            liteRtEngine = mockk(relaxed = true),
        )

        vm.selectConversation("conv-edit")
        vm.uiState.first { it.activeProvider != null && it.activeConversationId == "conv-edit" }

        vm.editUserMessageAndRegenerate(
            messageId = "m-user-1",
            updatedPrompt = "  Explain Nishkama Karma  ",
        )

        coVerify(exactly = 1) {
            aiRepository.updateMessageAndTruncateAfter("conv-edit", "m-user-1", "Explain Nishkama Karma")
        }
        coVerify(exactly = 1) {
            aiRepository.appendMessage("conv-edit", "ASSISTANT", "Nishkama Karma means selfless action.", emptyList(), emptyList(), true)
        }
    }

    @Test
    fun keylessCloudProviderIsImmediatelyReadyUnlessLocalOnlyIsEnabled() {
        val keyless = AiProviderProfile(
            id = "pollinations-free",
            kind = AiProviderKind.KEYLESS_CLOUD,
            displayName = "Pollinations AI (Free · No Key)",
            baseUrl = "https://text.pollinations.ai/openai",
            defaultModel = "openai-fast",
            isLocal = false,
            isActive = true,
            hasApiKeyConfigured = false,
        )
        assertThat(AiChatUiState(activeProvider = keyless, localOnlyAiMode = false).hasConfiguredBackend).isTrue()
        assertThat(AiChatUiState(activeProvider = keyless, localOnlyAiMode = true).hasConfiguredBackend).isFalse()
    }
}
