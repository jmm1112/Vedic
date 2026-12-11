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
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.ai.BrowserAiAction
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
            orchestrator.streamDirectAssistant(any(), any(), any(), any(), any())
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
        assertThat(vm.uiState.value.verifiedCitations).containsExactly(sampleCitation)
        assertThat(vm.buildContinueInAiContext()?.prompt).contains("Vedic scripture library")
        verify(exactly = 1) { orchestrator.askStream(any()) }

        // Turn OFF toggle -> both Summarize and Ask Page run pure webpage analysis without scripture RAG
        vm.setCrossCheckScripturesEnabled(false)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat(vm.uiState.value.crossCheckScripturesEnabled).isFalse()
        assertThat(vm.buildContinueInAiContext()?.prompt).doesNotContain("Vedic scripture library")

        vm.runPreset(BrowserAiAction.SUMMARIZE)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        assertThat(vm.uiState.value.outputMarkdown).isEqualTo("Direct webpage summary only.")
        assertThat(vm.uiState.value.verifiedCitations).isEmpty()

        vm.askCustomQuestion("What is the main point?")
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        verify(exactly = 2) { orchestrator.streamDirectAssistant(any(), any(), any(), any(), any()) }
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
                        outputMarkdown = "Summary text",
                        verifiedCitations = listOf(citation),
                    ),
                    onDismiss = {},
                    onSelectPreset = {},
                    onAskQuestion = {},
                    onStop = {},
                    onClear = {},
                    onGrantCloudConsent = {},
                    onSelectLanguage = {},
                    onToggleCrossCheckScriptures = { crossCheckEnabled = it },
                    onOpenAiSettings = {},
                    onSaveToNotes = {},
                    onOpenSavedNote = {},
                    onOpenVerseInReader = { _, _ -> },
                    onContinueInVedicAi = {},
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithText("Cross-check with Scriptures (Reader)").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_ai_preset_scripture_cross_check").assertIsDisplayed()
        composeRule.onNodeWithText("Bhagavad Gita 2.47").performScrollTo().assertIsDisplayed()

        // Turn OFF scripture cross-check toggle
        composeRule.onNodeWithTag("browser_ai_scripture_crosscheck_toggle").performScrollTo().performClick()
        composeRule.waitForIdle()

        assertThat(crossCheckEnabled).isFalse()
        assertThat(composeRule.onAllNodesWithTag("browser_ai_preset_scripture_cross_check").fetchSemanticsNodes())
            .isEmpty()
        composeRule.onNodeWithText("OFF · Summarizes webpage directly without scripture lookup").assertIsDisplayed()
    }
}
