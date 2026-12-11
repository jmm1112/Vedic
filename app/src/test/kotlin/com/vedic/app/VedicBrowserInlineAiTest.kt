package com.vedic.app

import android.content.Context
import android.os.Looper
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.ai.BrowserAiAction
import com.vedic.app.ai.BrowserAiTurn
import com.vedic.app.ai.BrowserInlineAiUiState
import com.vedic.app.ai.VedicBrowserAiViewModel
import com.vedic.app.core.ai.AiProviderKind
import com.vedic.app.core.ai.AiProviderProfile
import com.vedic.app.core.ai.AiRepository
import com.vedic.app.core.ai.AiStreamEvent
import com.vedic.app.core.ai.VedicAiOrchestrator
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.designsystem.VedicTheme
import com.vedic.app.core.rag.ValidatedCitation
import com.vedic.app.data.notes.NotesRepository
import com.vedic.app.feature.researchbrowser.integration.BrowserAiPageContext
import com.vedic.app.ui.VedicBrowserInlineAiSheet
import com.vedic.app.ui.bottomNavigationOverlapPadding
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
@OptIn(ExperimentalCoroutinesApi::class)
class VedicBrowserInlineAiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun scrollToHideSpringOvershootKeepsBrowserPaddingInBounds() {
        assertThat(bottomNavigationOverlapPadding(92.dp, 1.02f)).isEqualTo(0.dp)
        assertThat(bottomNavigationOverlapPadding(92.dp, -0.02f)).isEqualTo(92.dp)
        assertThat(bottomNavigationOverlapPadding(92.dp, 0.5f)).isEqualTo(46.dp)
    }

    @Test
    fun turningOffScriptureCrossCheckSkipsScriptureRagForSummarizeAndAskPage() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val store = VedicSettingsStore(context)
        store.setCloudAiPrivacyConsentAccepted(true)

        val pollinations = AiProviderProfile(
            id = "pollinations-free",
            kind = AiProviderKind.KEYLESS_CLOUD,
            displayName = "Pollinations AI (Free · No Key)",
            baseUrl = "https://text.pollinations.ai/openai",
            defaultModel = "openai-fast",
            isLocal = false,
            isActive = true,
        )

        val aiRepository = mockk<AiRepository>(relaxed = true)
        every { aiRepository.observeProviders() } returns flowOf(listOf(pollinations))
        every { aiRepository.observeLocalModels() } returns flowOf(emptyList())
        coEvery {
            aiRepository.createConversation(any(), any(), any(), any(), any(), any(), any())
        } returns "browser-chat"

        val orchestrator = mockk<VedicAiOrchestrator>()
        val sampleCitation = ValidatedCitation(
            rawMention = "BG 2.47",
            canonicalUrn = "vedic:bg:2.47",
            scriptureId = "bhagavad-gita",
            canonicalRef = "2.47",
            displayLabel = "Bhagavad Gita 2.47",
            previewText = "Karmanye vadhikaraste...",
            isVerified = true,
        )
        every { orchestrator.askStream(any()) } returns flowOf(
            AiStreamEvent.Completed(
                fullContent = "Summary with scripture check [vedic:bg:2.47].",
                verifiedCitations = listOf(sampleCitation),
                rejectedMentions = emptyList(),
                retrievedUrns = listOf("vedic:bg:2.47"),
            ),
        )
        every {
            orchestrator.streamDirectAssistant(any(), any(), any(), any(), any(), any())
        } returns flowOf("Direct webpage summary only.")

        val notesRepository = mockk<NotesRepository>(relaxed = true)
        val vm = VedicBrowserAiViewModel(aiRepository, orchestrator, store, notesRepository)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        withTimeout(5_000) {
            vm.uiState.first { it.isProviderReady && !it.requiresCloudConsent }
        }

        val page = BrowserAiPageContext(
            url = "https://example.org/karma",
            title = "Understanding Action",
            extractedText = "A short essay about mindful action and service.",
            isIncognito = false,
        )

        // Default ON -> opening summarizes via scripture RAG + Reader citations
        vm.openForPage(page)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat(vm.uiState.value.crossCheckScripturesEnabled).isTrue()
        assertThat(vm.uiState.value.turns.last().citations).containsExactly(sampleCitation)
        assertThat(vm.buildContinueInAiContext()?.conversationId).isEqualTo("browser-chat")
        verify(exactly = 1) { orchestrator.askStream(any()) }

        // Turn OFF toggle -> both Summarize and Ask Page run pure webpage analysis without scripture RAG
        vm.setCrossCheckScripturesEnabled(false)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat(vm.uiState.value.crossCheckScripturesEnabled).isFalse()

        vm.runPreset(BrowserAiAction.SUMMARIZE)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat(vm.uiState.value.turns.last().answer).isEqualTo("Direct webpage summary only.")
        assertThat(vm.uiState.value.turns.last().citations).isEmpty()

        vm.askCustomQuestion("What is the main point?")
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        vm.askCustomQuestion("What did you mean by that?")
        assertThat(vm.uiState.value.turns.map { it.question }).containsExactly(
            "Summarize Page", "Summarize Page", "What is the main point?", "What did you mean by that?",
        ).inOrder()
        verify(exactly = 1) {
            orchestrator.streamDirectAssistant(any(), any(), any(), match { "What did you mean by that?" in it }, any(),
                match { ("user" to "What is the main point?") in it && ("assistant" to "Direct webpage summary only.") in it },
            )
        }
        coVerify(exactly = 1) {
            aiRepository.createConversation("Understanding Action", "Browser", any(), any(), any(), any(), any())
        }
        coVerify(exactly = 4) { aiRepository.appendMessage("browser-chat", "user", any(), any(), any(), false) }
        coVerify(exactly = 4) { aiRepository.appendMessage("browser-chat", "assistant", any(), any(), any(), true) }
        coVerify {
            aiRepository.appendMessage("browser-chat", "assistant", any(), listOf(sampleCitation), listOf("vedic:bg:2.47"), true)
        }
        vm.dismiss()
        vm.openForPage(page)
        assertThat(vm.uiState.value.turns).hasSize(4)
        vm.openForPage(page.copy(isIncognito = true))
        assertThat(vm.uiState.value.turns).isEmpty()
        vm.askCustomQuestion("Private follow-up")
        assertThat(vm.uiState.value.turns.single().answer).isEqualTo("Direct webpage summary only.")
        assertThat(vm.buildContinueInAiContext()).isNull()
        vm.dismiss()
        assertThat(vm.uiState.value.turns).isEmpty()
        coVerify(exactly = 8) { aiRepository.appendMessage(any(), any(), any(), any(), any(), any()) }
        verify(exactly = 1) { orchestrator.askStream(any()) }
    }

    @Test
    fun inlineAiSheetTogglesScriptureCheckChipAndCitationsVisibility() {
        val citation = ValidatedCitation(
            rawMention = "BG 2.47",
            canonicalUrn = "vedic:bg:2.47",
            scriptureId = "bhagavad-gita",
            canonicalRef = "2.47",
            displayLabel = "Bhagavad Gita 2.47",
            previewText = "Thy right is to work only...",
            isVerified = true,
        )
        var crossCheckEnabled by mutableStateOf(true)

        composeRule.setContent {
            VedicTheme {
                VedicBrowserInlineAiSheet(
                    state = BrowserInlineAiUiState(
                        pageContext = BrowserAiPageContext(
                            url = "https://en.wikipedia.org/wiki/Karma",
                            title = "Karma",
                            extractedText = "Karma means action.",
                            isIncognito = false,
                        ),
                        activeProviderLabel = "Pollinations AI (Free · No Key) · openai-fast (Free)",
                        isProviderReady = true,
                        crossCheckScripturesEnabled = crossCheckEnabled,
                        turns = listOf(BrowserAiTurn(question = "Summarize Page", answer = "Summary text", citations = listOf(citation))),
                    ),
                    onDismiss = {},
                    onSelectPreset = {},
                    onAskQuestion = {},
                    onStop = {},
                    onNewChat = {},
                    onGrantCloudConsent = {},
                    onSelectLanguage = {},
                    onToggleCrossCheckScriptures = { crossCheckEnabled = it },
                    onOpenAiSettings = {},
                    onSaveToNotes = {},
                    onOpenSavedNote = {},
                    onOpenVerseInReader = { _, _ -> },
                    onContinueInVedicAi = {},
                    onOpenHistory = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Use scripture references").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_ai_preset_scripture_cross_check").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_ai_transcript").performScrollToIndex(1)
        composeRule.onNodeWithText("Bhagavad Gita 2.47").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_ai_question_input").assertIsDisplayed()

        composeRule.onNodeWithTag("browser_ai_transcript").performScrollToIndex(0)
        composeRule.onNodeWithTag("browser_ai_scripture_crosscheck_toggle").performClick()
        composeRule.waitForIdle()

        assertThat(crossCheckEnabled).isFalse()
        assertThat(composeRule.onAllNodesWithTag("browser_ai_preset_scripture_cross_check").fetchSemanticsNodes())
            .isEmpty()
        composeRule.onNodeWithTag("browser_ai_transcript").performScrollToIndex(1)
        composeRule.onNodeWithText("Bhagavad Gita 2.47").assertIsDisplayed()
    }
}
