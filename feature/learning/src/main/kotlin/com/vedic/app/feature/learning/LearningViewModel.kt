package com.vedic.app.feature.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.data.learning.LearningRepository
import com.vedic.app.data.learning.ReviewQuality
import com.vedic.app.data.learning.SanskritGrammarAnalyzer
import com.vedic.app.data.learning.SanskritWordAnalysis
import com.vedic.app.data.learning.StructuredReadingPlan
import com.vedic.app.data.learning.VocabularyWordModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LearningTabSection(val label: String) {
    FLASHCARDS("Flashcards"),
    WORD_LAB("Word & Sandhi"),
    READING_PLANS("Reading Plans"),
}

data class LearningUiState(
    val activeTab: LearningTabSection = LearningTabSection.FLASHCARDS,
    val displayScript: ScriptOption = ScriptOption.DEVANAGARI,
    val vocabulary: List<VocabularyWordModel> = emptyList(),
    val dueVocabulary: List<VocabularyWordModel> = emptyList(),
    val readingPlans: List<StructuredReadingPlan> = emptyList(),
    val wordLabQuery: String = "कर्मण्येवाधिकारस्ते",
    val wordAnalysis: SanskritWordAnalysis = SanskritGrammarAnalyzer.analyze("कर्मण्येवाधिकारस्ते"),
    val cardFlipped: Boolean = false,
    val statusMessage: String? = null,
)

@HiltViewModel
class LearningViewModel @Inject constructor(
    private val learningRepository: LearningRepository,
    settingsStore: VedicSettingsStore,
) : ViewModel() {

    private val activeTab = MutableStateFlow(LearningTabSection.FLASHCARDS)
    private val wordQuery = MutableStateFlow("कर्मण्येवाधिकारस्ते")
    private val cardFlipped = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<LearningUiState> = combine(
        activeTab,
        settingsStore.languagePreferences,
        learningRepository.observeVocabulary(),
        learningRepository.observeStructuredReadingPlans(),
        combine(wordQuery, cardFlipped, statusMessage) { q, flipped, msg -> Triple(q, flipped, msg) },
    ) { tab, langPrefs, vocab, plans, (q, flipped, msg) ->
        val now = System.currentTimeMillis()
        val due = vocab.filter { it.dueEpochMs <= now }
        val script = ScriptOption.fromCode(langPrefs.originalDisplayScriptCode)
        val analysis = SanskritGrammarAnalyzer.analyze(q.ifBlank { "धर्मः" })

        LearningUiState(
            activeTab = tab,
            displayScript = script,
            vocabulary = vocab,
            dueVocabulary = due,
            readingPlans = plans,
            wordLabQuery = q,
            wordAnalysis = analysis,
            cardFlipped = flipped,
            statusMessage = msg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LearningUiState(),
    )

    fun selectTab(section: LearningTabSection) {
        activeTab.value = section
    }

    fun updateWordLabQuery(query: String) {
        wordQuery.value = query
    }

    fun flipCurrentCard() {
        cardFlipped.value = !cardFlipped.value
    }

    fun seedStarterVocabulary() {
        viewModelScope.launch {
            val count = learningRepository.seedStarterGitaVocabulary()
            statusMessage.value = if (count > 0) {
                "Added $count foundational Gita vocabulary flashcards."
            } else {
                "Starter vocabulary deck is already in your personal bank."
            }
        }
    }

    fun reviewDueWord(wordId: String, quality: ReviewQuality) {
        viewModelScope.launch {
            learningRepository.reviewFlashcard(wordId, quality)
            cardFlipped.value = false
            statusMessage.value = "Scheduled '${quality.displayName}' review interval via SM-2."
        }
    }

    fun saveAnalyzedWordToDeck(customMeaningEn: String? = null) {
        val analysis = SanskritGrammarAnalyzer.analyze(wordQuery.value.ifBlank { "धर्मः" })
        viewModelScope.launch {
            learningRepository.saveVocabularyTerm(
                termDevaOrIast = analysis.normalizedDeva,
                meaningEn = customMeaningEn ?: analysis.meaningEn,
                passageUrn = null,
                meaningOr = analysis.meaningOr,
                meaningHi = analysis.meaningHi,
            )
            statusMessage.value = "Saved '${analysis.normalizedDeva}' to your Flashcard Bank."
        }
    }

    fun deleteWord(wordId: String) {
        viewModelScope.launch {
            learningRepository.deleteVocabulary(wordId)
        }
    }

    fun dismissStatus() {
        statusMessage.value = null
    }
}
