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
    OVERVIEW("Overview"),
    FLASHCARDS("Flashcards"),
    WORD_LAB("Grammar & Sandhi"),
    QUIZ("Quiz & Revision"),
    READING_PLANS("Study Plans"),
}

data class QuizQuestionItem(
    val word: VocabularyWordModel,
    val options: List<String>,
    val correctMeaning: String,
)

data class LearningUiState(
    val activeTab: LearningTabSection = LearningTabSection.OVERVIEW,
    val displayScript: ScriptOption = ScriptOption.DEVANAGARI,
    val vocabulary: List<VocabularyWordModel> = emptyList(),
    val dueVocabulary: List<VocabularyWordModel> = emptyList(),
    val masteredCount: Int = 0,
    val readingPlans: List<StructuredReadingPlan> = emptyList(),
    val wordLabQuery: String = "कर्मण्येवाधिकारस्ते",
    val wordAnalysis: SanskritWordAnalysis = SanskritGrammarAnalyzer.analyze("कर्मण्येवाधिकारस्ते"),
    val cardFlipped: Boolean = false,
    val quizQuestion: QuizQuestionItem? = null,
    val quizAnsweredOption: String? = null,
    val quizCorrectCount: Int = 0,
    val quizAttemptCount: Int = 0,
    val dailyGoalCards: Int = 10,
    val reviewedTodayCount: Int = 0,
    val statusMessage: String? = null,
)

@HiltViewModel
class LearningViewModel @Inject constructor(
    private val learningRepository: LearningRepository,
    settingsStore: VedicSettingsStore,
) : ViewModel() {

    private val activeTab = MutableStateFlow(LearningTabSection.OVERVIEW)
    private val wordQuery = MutableStateFlow("कर्मण्येवाधिकारस्ते")
    private val cardFlipped = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val quizIndex = MutableStateFlow(0)
    private val quizAnsweredOption = MutableStateFlow<String?>(null)
    private val quizScore = MutableStateFlow(0 to 0)
    private val reviewedToday = MutableStateFlow(0)

    private val quizStateFlow = combine(quizIndex, quizAnsweredOption, quizScore, reviewedToday) { idx, ans, score, rev ->
        QuizMeta(idx, ans, score.first, score.second, rev)
    }

    val uiState: StateFlow<LearningUiState> = combine(
        activeTab,
        settingsStore.languagePreferences,
        learningRepository.observeVocabulary(),
        learningRepository.observeStructuredReadingPlans(),
        combine(wordQuery, cardFlipped, statusMessage, quizStateFlow) { q, flipped, msg, qm ->
            DraftQuad(q, flipped, msg, qm)
        },
    ) { tab, langPrefs, vocab, plans, draft ->
        val now = System.currentTimeMillis()
        val due = vocab.filter { it.dueEpochMs <= now }
        val mastered = vocab.count { it.repetitions >= 3 && it.intervalDays >= 7 }
        val script = ScriptOption.fromCode(langPrefs.originalDisplayScriptCode)
        val analysis = SanskritGrammarAnalyzer.analyze(draft.query.ifBlank { "धर्मः" })
        val quizQuestion = buildQuizQuestion(vocab, draft.quiz.index)

        LearningUiState(
            activeTab = tab,
            displayScript = script,
            vocabulary = vocab,
            dueVocabulary = due,
            masteredCount = mastered,
            readingPlans = plans,
            wordLabQuery = draft.query,
            wordAnalysis = analysis,
            cardFlipped = draft.flipped,
            quizQuestion = quizQuestion,
            quizAnsweredOption = draft.quiz.answeredOption,
            quizCorrectCount = draft.quiz.correctCount,
            quizAttemptCount = draft.quiz.attemptCount,
            reviewedTodayCount = draft.quiz.reviewedToday,
            statusMessage = draft.status,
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
                "Added $count foundational Sanskrit vocabulary flashcards."
            } else {
                "Starter vocabulary deck is already in your personal bank."
            }
        }
    }

    fun reviewDueWord(wordId: String, quality: ReviewQuality) {
        viewModelScope.launch {
            learningRepository.reviewFlashcard(wordId, quality)
            cardFlipped.value = false
            reviewedToday.value += 1
            statusMessage.value = "Scheduled '${quality.displayName}' review interval via SM-2."
        }
    }

    fun answerQuizOption(option: String) {
        val current = uiState.value.quizQuestion ?: return
        if (quizAnsweredOption.value != null) return
        quizAnsweredOption.value = option
        val isCorrect = option == current.correctMeaning
        val (correct, attempts) = quizScore.value
        quizScore.value = (correct + if (isCorrect) 1 else 0) to (attempts + 1)
        reviewedToday.value += 1
        viewModelScope.launch {
            learningRepository.reviewFlashcard(
                current.word.id,
                if (isCorrect) ReviewQuality.GOOD else ReviewQuality.AGAIN,
            )
        }
    }

    fun nextQuizQuestion() {
        quizAnsweredOption.value = null
        quizIndex.value += 1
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

    private fun buildQuizQuestion(
        vocab: List<VocabularyWordModel>,
        index: Int,
    ): QuizQuestionItem? {
        if (vocab.size < 2) return null
        val target = vocab[index % vocab.size]
        val distractors = vocab
            .filter { it.id != target.id && it.meaningEn != target.meaningEn }
            .map { it.meaningEn }
            .distinct()
            .take(3)
        val options = (distractors + target.meaningEn).sortedBy { it.hashCode() xor index }
        return QuizQuestionItem(
            word = target,
            options = options,
            correctMeaning = target.meaningEn,
        )
    }

    private data class QuizMeta(
        val index: Int,
        val answeredOption: String?,
        val correctCount: Int,
        val attemptCount: Int,
        val reviewedToday: Int,
    )

    private data class DraftQuad(
        val query: String,
        val flipped: Boolean,
        val status: String?,
        val quiz: QuizMeta,
    )
}
