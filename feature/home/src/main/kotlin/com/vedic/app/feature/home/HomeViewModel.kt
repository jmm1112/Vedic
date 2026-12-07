package com.vedic.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.data.learning.LearningRepository
import com.vedic.app.data.scripture.BundledCorpusBootstrapper
import com.vedic.app.data.scripture.CorpusBootstrapState
import com.vedic.app.data.scripture.DailyVerseSnapshot
import com.vedic.app.data.scripture.ReadingStatsSummary
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.ScriptureRepository
import com.vedic.app.data.scripture.SectionSummaryModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val isLoading: Boolean = true,
    val bootstrapState: CorpusBootstrapState = CorpusBootstrapState.Idle,
    val activeScripture: ScriptureDetailModel? = null,
    val installedScriptures: List<ScriptureDetailModel> = emptyList(),
    val recentlyOpenedScriptures: List<ScriptureDetailModel> = emptyList(),
    val recommendedScripture: ScriptureDetailModel? = null,
    val dailyVerse: DailyVerseSnapshot? = null,
    val stats: ReadingStatsSummary = ReadingStatsSummary(0, 0, 0, 0),
    val activeSections: List<SectionSummaryModel> = emptyList(),
    val totalVocabularyWords: Int = 0,
    val dueFlashcardsCount: Int = 0,
    val activePlansCount: Int = 0,
)

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel @Inject constructor(
    private val scriptureRepository: ScriptureRepository,
    learningRepository: LearningRepository,
    corpusBootstrapper: BundledCorpusBootstrapper,
) : ViewModel() {

    private val installedScripturesFlow = scriptureRepository.observeBundledScriptures()

    private val activeScriptureAndSectionsFlow = installedScripturesFlow.flatMapLatest { scriptures ->
        val active = scriptures
            .filter { it.lastReadAtEpochMs != null }
            .maxByOrNull { it.lastReadAtEpochMs ?: 0L }
            ?: scriptures.firstOrNull { it.id == "bhagavad-gita" }
            ?: scriptures.firstOrNull()
        if (active == null) {
            flowOf(null to emptyList<SectionSummaryModel>())
        } else {
            scriptureRepository.observeSections(active.editionId).combine(flowOf(active)) { sections, sc ->
                sc to sections
            }
        }
    }

    private val learningSummaryFlow = combine(
        learningRepository.observeVocabulary(),
        learningRepository.observeStructuredReadingPlans(),
    ) { vocab, plans ->
        val now = System.currentTimeMillis()
        val dueCount = vocab.count { it.dueEpochMs <= now }
        Triple(vocab.size, dueCount, plans.size)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        installedScripturesFlow,
        activeScriptureAndSectionsFlow,
        scriptureRepository.observeDailyVerse(),
        scriptureRepository.observeReadingStats(),
        learningSummaryFlow,
        corpusBootstrapper.state,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val scriptures = values[0] as List<ScriptureDetailModel>
        @Suppress("UNCHECKED_CAST")
        val activePair = values[1] as Pair<ScriptureDetailModel?, List<SectionSummaryModel>>
        val daily = values[2] as DailyVerseSnapshot?
        val stats = values[3] as ReadingStatsSummary
        @Suppress("UNCHECKED_CAST")
        val learning = values[4] as Triple<Int, Int, Int>
        val bootstrap = values[5] as CorpusBootstrapState

        val activeScripture = activePair.first
        val recentlyOpened = scriptures
            .filter { it.lastReadAtEpochMs != null || it.completedVersesCount > 0 }
            .sortedByDescending { it.lastReadAtEpochMs ?: 0L }
            .ifEmpty { scriptures.take(4) }
            .take(5)

        val recommended = scriptures
            .firstOrNull { it.id != activeScripture?.id && it.completedVersesCount == 0 }
            ?: scriptures.firstOrNull { it.id != activeScripture?.id }
            ?: activeScripture

        HomeUiState(
            isLoading = false,
            bootstrapState = bootstrap,
            activeScripture = activeScripture,
            installedScriptures = scriptures,
            recentlyOpenedScriptures = recentlyOpened,
            recommendedScripture = recommended,
            dailyVerse = daily,
            stats = stats,
            activeSections = activePair.second,
            totalVocabularyWords = learning.first,
            dueFlashcardsCount = learning.second,
            activePlansCount = learning.third,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )
}
