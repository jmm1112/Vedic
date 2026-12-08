package com.vedic.app.feature.learning

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.ai.AiRepository
import com.vedic.app.core.ai.VedicAiOrchestrator
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.LanguagePreferences
import com.vedic.app.data.learning.LearningRepository
import com.vedic.app.data.learning.ReviewQuality
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LearningViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun savingWordAndReviewingFlashcardDelegatesToLearningRepository() = runTest {
        val repo = mockk<LearningRepository>(relaxed = true)
        every { repo.observeVocabulary() } returns flowOf(emptyList())
        every { repo.observeStructuredReadingPlans() } returns flowOf(emptyList())

        val settings = mockk<VedicSettingsStore>(relaxed = true)
        every { settings.languagePreferences } returns flowOf(LanguagePreferences())
        every { settings.localOnlyAiMode } returns flowOf(false)

        val aiRepo = mockk<AiRepository>(relaxed = true)
        every { aiRepo.observeProviders() } returns flowOf(emptyList())
        val orchestrator = mockk<VedicAiOrchestrator>(relaxed = true)

        val vm = LearningViewModel(repo, settings, aiRepo, orchestrator)
        vm.updateWordLabQuery("धर्मः")
        vm.saveAnalyzedWordToDeck()
        coVerify { repo.saveVocabularyTerm("धर्मः", any(), null, any(), any()) }

        vm.reviewDueWord("vocab-1", ReviewQuality.GOOD)
        coVerify { repo.reviewFlashcard("vocab-1", ReviewQuality.GOOD, any()) }
    }
}
