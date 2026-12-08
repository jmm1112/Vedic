package com.vedic.app.feature.learning

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.ai.AiProviderKind
import com.vedic.app.core.ai.AiProviderProfile
import com.vedic.app.core.ai.AiRepository
import com.vedic.app.core.ai.LocalAiModelInfo
import com.vedic.app.core.ai.VedicAiOrchestrator
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.model.VedicLanguageCatalog
import com.vedic.app.data.learning.LearningRepository
import com.vedic.app.data.learning.ReviewQuality
import com.vedic.app.data.learning.SanskritCurriculumCatalog
import com.vedic.app.data.learning.SanskritGrammarAnalyzer
import com.vedic.app.data.learning.SanskritQuizQuestion
import com.vedic.app.data.learning.SanskritWordAnalysis
import com.vedic.app.data.learning.StructuredReadingPlan
import com.vedic.app.data.learning.VocabularyWordModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LearningTabSection(val label: String) {
    OVERVIEW("Overview"),
    LESSONS("Lessons"),
    ALPHABET("Varṇamālā"),
    GRAMMAR_TABLES("Sandhi & Tables"),
    FLASHCARDS("Flashcards"),
    WORD_LAB("Word Lab"),
    QUIZ("Quiz"),
    AI_TUTOR("AI Guru"),
    READING_PLANS("Study Plans"),
}

data class QuizQuestionItem(
    val word: VocabularyWordModel,
    val options: List<String>,
    val correctMeaning: String,
)

data class InlineSanskritTutorMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val tagLabel: String? = null,
)

data class LearningUiState(
    val activeTab: LearningTabSection = LearningTabSection.OVERVIEW,
    val displayScript: ScriptOption = ScriptOption.DEVANAGARI,
    val vocabulary: List<VocabularyWordModel> = emptyList(),
    val dueVocabulary: List<VocabularyWordModel> = emptyList(),
    val masteredCount: Int = 0,
    val readingPlans: List<StructuredReadingPlan> = emptyList(),
    val completedLessonIds: Set<String> = emptySet(),
    val wordLabQuery: String = "कर्मण्येवाधिकारस्ते",
    val wordAnalysis: SanskritWordAnalysis = SanskritGrammarAnalyzer.analyze("कर्मण्येवाधिकारस्ते"),
    val cardFlipped: Boolean = false,
    val quizQuestion: QuizQuestionItem? = null,
    val quizAnsweredOption: String? = null,
    val quizCorrectCount: Int = 0,
    val quizAttemptCount: Int = 0,
    val curatedQuizIndex: Int = 0,
    val curatedQuizSelectedOption: Int? = null,
    val curatedQuizCorrectCount: Int = 0,
    val curatedQuizAttemptCount: Int = 0,
    val dailyGoalCards: Int = 10,
    val reviewedTodayCount: Int = 0,
    // Deep inline AI Sanskrit Guru state (powered by user's configured AI provider)
    val activeAiProvider: AiProviderProfile? = null,
    val localOnlyAiMode: Boolean = false,
    val aiTutorMessages: List<InlineSanskritTutorMessage> = emptyList(),
    val isAiTutorStreaming: Boolean = false,
    val aiTutorStreamingBuffer: String = "",
    val aiTutorError: String? = null,
    val statusMessage: String? = null,
) {
    val currentCuratedQuiz: SanskritQuizQuestion
        get() = SanskritCurriculumCatalog.quizQuestions[
            curatedQuizIndex % SanskritCurriculumCatalog.quizQuestions.size,
        ]
}

@HiltViewModel
class LearningViewModel @Inject constructor(
    private val learningRepository: LearningRepository,
    private val settingsStore: VedicSettingsStore,
    private val aiRepository: AiRepository,
    private val orchestrator: VedicAiOrchestrator,
) : ViewModel() {

    private val activeTab = MutableStateFlow(LearningTabSection.OVERVIEW)
    private val tabBackStack = ArrayDeque<LearningTabSection>()
    private val wordQuery = MutableStateFlow("कर्मण्येवाधिकारस्ते")
    private val cardFlipped = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val completedLessons = MutableStateFlow<Set<String>>(emptySet())

    // Flashcard quiz state
    private val quizIndex = MutableStateFlow(0)
    private val quizAnsweredOption = MutableStateFlow<String?>(null)
    private val quizScore = MutableStateFlow(0 to 0)
    private val reviewedToday = MutableStateFlow(0)

    // Curated grammar/Sandhi quiz state
    private val curatedQuizIndex = MutableStateFlow(0)
    private val curatedQuizSelected = MutableStateFlow<Int?>(null)
    private val curatedQuizScore = MutableStateFlow(0 to 0)

    // Inline AI Sanskrit Tutor state
    private val aiTutorMessages = MutableStateFlow<List<InlineSanskritTutorMessage>>(emptyList())
    private val isAiTutorStreaming = MutableStateFlow(false)
    private val aiTutorStreamingBuffer = MutableStateFlow("")
    private val aiTutorError = MutableStateFlow<String?>(null)
    private var aiTutorJob: Job? = null

    init {
        viewModelScope.launch {
            runCatching { aiRepository.ensureDefaultProvidersSeeded() }
        }
    }

    private val quizStateFlow = combine(
        quizIndex,
        quizAnsweredOption,
        quizScore,
        reviewedToday,
        combine(curatedQuizIndex, curatedQuizSelected, curatedQuizScore) { ci, cs, csc -> Triple(ci, cs, csc) },
    ) { idx, ans, score, rev, curated ->
        QuizMeta(
            index = idx,
            answeredOption = ans,
            correctCount = score.first,
            attemptCount = score.second,
            reviewedToday = rev,
            curatedIndex = curated.first,
            curatedSelected = curated.second,
            curatedCorrect = curated.third.first,
            curatedAttempts = curated.third.second,
        )
    }

    private val aiTutorFlow = combine(
        aiRepository.observeProviders(),
        settingsStore.localOnlyAiMode,
        aiTutorMessages,
        isAiTutorStreaming,
        combine(aiTutorStreamingBuffer, aiTutorError) { buf, err -> buf to err },
    ) { providers, localOnly, msgs, streaming, (buf, err) ->
        val active = providers.firstOrNull { it.isActive } ?: providers.firstOrNull()
        AiTutorMeta(active, localOnly, msgs, streaming, buf, err)
    }

    val uiState: StateFlow<LearningUiState> = combine(
        activeTab,
        settingsStore.languagePreferences,
        learningRepository.observeVocabulary(),
        learningRepository.observeStructuredReadingPlans(),
        combine(wordQuery, cardFlipped, statusMessage, quizStateFlow, completedLessons) { q, flipped, msg, qm, lessons ->
            DraftBundle(q, flipped, msg, qm, lessons)
        },
        aiTutorFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val tab = values[0] as LearningTabSection
        val langPrefs = values[1] as com.vedic.app.core.model.LanguagePreferences
        @Suppress("UNCHECKED_CAST")
        val vocab = values[2] as List<VocabularyWordModel>
        @Suppress("UNCHECKED_CAST")
        val plans = values[3] as List<StructuredReadingPlan>
        val draft = values[4] as DraftBundle
        val ai = values[5] as AiTutorMeta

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
            completedLessonIds = draft.completedLessons,
            wordLabQuery = draft.query,
            wordAnalysis = analysis,
            cardFlipped = draft.flipped,
            quizQuestion = quizQuestion,
            quizAnsweredOption = draft.quiz.answeredOption,
            quizCorrectCount = draft.quiz.correctCount,
            quizAttemptCount = draft.quiz.attemptCount,
            curatedQuizIndex = draft.quiz.curatedIndex,
            curatedQuizSelectedOption = draft.quiz.curatedSelected,
            curatedQuizCorrectCount = draft.quiz.curatedCorrect,
            curatedQuizAttemptCount = draft.quiz.curatedAttempts,
            reviewedTodayCount = draft.quiz.reviewedToday,
            activeAiProvider = ai.activeProvider,
            localOnlyAiMode = ai.localOnly,
            aiTutorMessages = ai.messages,
            isAiTutorStreaming = ai.isStreaming,
            aiTutorStreamingBuffer = ai.streamingBuffer,
            aiTutorError = ai.error,
            statusMessage = draft.status,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LearningUiState(),
    )

    fun selectTab(section: LearningTabSection) {
        val current = activeTab.value
        if (section == current) return
        if (section == LearningTabSection.OVERVIEW) {
            tabBackStack.clear()
        } else {
            if (tabBackStack.lastOrNull() != current) {
                tabBackStack.addLast(current)
            }
        }
        activeTab.value = section
    }

    fun navigateBack(): Boolean {
        val previous = tabBackStack.removeLastOrNull()
        if (previous != null) {
            activeTab.value = previous
            return true
        }
        if (activeTab.value != LearningTabSection.OVERVIEW) {
            activeTab.value = LearningTabSection.OVERVIEW
            return true
        }
        return false
    }

    fun updateWordLabQuery(query: String) {
        wordQuery.value = query
    }

    fun flipCurrentCard() {
        cardFlipped.value = !cardFlipped.value
    }

    fun toggleLessonCompleted(lessonId: String) {
        val current = completedLessons.value
        completedLessons.value = if (lessonId in current) current - lessonId else current + lessonId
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

    fun seedVocabularyPack(packId: String, packTitle: String) {
        viewModelScope.launch {
            val count = learningRepository.seedVocabularyPack(packId)
            statusMessage.value = if (count > 0) {
                "Added $count curated terms from '$packTitle' to your SM-2 flashcards!"
            } else {
                "All words from '$packTitle' are already in your flashcard deck."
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

    fun answerCuratedQuiz(optionIndex: Int) {
        if (curatedQuizSelected.value != null) return
        val q = uiState.value.currentCuratedQuiz
        curatedQuizSelected.value = optionIndex
        val (correct, attempts) = curatedQuizScore.value
        curatedQuizScore.value = (correct + if (optionIndex == q.correctIndex) 1 else 0) to (attempts + 1)
        reviewedToday.value += 1
    }

    fun nextCuratedQuizQuestion() {
        curatedQuizSelected.value = null
        curatedQuizIndex.value += 1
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

    /**
     * Launches an inline Sanskrit AI Guru session directly inside the Study tab using
     * the user's configured AI provider (NVIDIA/Gemini/OpenAI/Anthropic/Ollama/LiteRT-LM).
     */
    fun askInlineSanskritTutor(
        prompt: String,
        tagLabel: String? = null,
        switchToTutorTab: Boolean = true,
    ) {
        val cleanPrompt = prompt.trim()
        if (cleanPrompt.isEmpty() || isAiTutorStreaming.value) return
        if (switchToTutorTab) {
            activeTab.value = LearningTabSection.AI_TUTOR
        }

        aiTutorJob?.cancel()
        aiTutorJob = viewModelScope.launch {
            aiTutorError.value = null
            val providers = aiRepository.observeProviders().first()
            val provider = providers.firstOrNull { it.isActive } ?: providers.firstOrNull()
            if (provider == null) {
                aiTutorError.value = "No AI provider configured yet. Open Settings → Vedic AI to add your API key or local model."
                return@launch
            }
            val localModel: LocalAiModelInfo? = if (provider.kind == AiProviderKind.LITERT_LM) {
                aiRepository.observeLocalModels().first().firstOrNull { it.isReady }
            } else {
                null
            }

            val langPrefs = settingsStore.languagePreferences.first()
            val responseLang = VedicLanguageCatalog.promptNameForCode(langPrefs.aiResponseLanguageCode)
            val strictLangDirective = VedicLanguageCatalog.buildStrictAiLanguageDirective(langPrefs.aiResponseLanguageCode)

            aiTutorMessages.value = aiTutorMessages.value + InlineSanskritTutorMessage(
                id = "u-${UUID.randomUUID().toString().take(8)}",
                isUser = true,
                text = cleanPrompt,
                tagLabel = tagLabel,
            )
            isAiTutorStreaming.value = true
            aiTutorStreamingBuffer.value = ""

            val systemPrompt = """
                You are Ācārya — an expert, encouraging Sanskrit Grammar & Scripture Tutor embedded inside the Vedic Learning Platform.
                $strictLangDirective
                Use clean Markdown (bold headers, bullet points, tables when helpful).
                Always show authentic Devanāgarī alongside accurate IAST transliteration, Sandhi splits, Vibhakti/Lakāra grammatical labels, and root (Dhātu) insights where relevant, while writing all explanations strictly in $responseLang.
                Keep explanations structured, scholarly, and directly actionable for learners.
            """.trimIndent()

            val effectiveUserPrompt = "$cleanPrompt\n\n$strictLangDirective"

            val sb = StringBuilder()
            orchestrator.streamDirectAssistant(
                provider = provider,
                localModel = localModel,
                systemPrompt = systemPrompt,
                userPrompt = effectiveUserPrompt,
                temperature = 0.35,
            ).catch { err ->
                isAiTutorStreaming.value = false
                aiTutorStreamingBuffer.value = ""
                aiTutorError.value = err.message ?: "Unable to reach ${provider.displayName}. Check your API key or Local AI setup in Settings → Vedic AI."
            }.collect { chunk ->
                sb.append(chunk)
                aiTutorStreamingBuffer.value = sb.toString()
            }

            val finalAnswer = sb.toString().trim()
            if (finalAnswer.isNotEmpty()) {
                aiTutorMessages.value = aiTutorMessages.value + InlineSanskritTutorMessage(
                    id = "a-${UUID.randomUUID().toString().take(8)}",
                    isUser = false,
                    text = finalAnswer,
                    tagLabel = "${provider.displayName} · ${provider.defaultModel}",
                )
            }
            isAiTutorStreaming.value = false
            aiTutorStreamingBuffer.value = ""
        }
    }

    fun stopInlineSanskritTutor() {
        aiTutorJob?.cancel()
        aiTutorJob = null
        val partial = aiTutorStreamingBuffer.value.trim()
        if (partial.isNotEmpty()) {
            aiTutorMessages.value = aiTutorMessages.value + InlineSanskritTutorMessage(
                id = "a-${UUID.randomUUID().toString().take(8)}",
                isUser = false,
                text = partial,
                tagLabel = "Stopped early",
            )
        }
        isAiTutorStreaming.value = false
        aiTutorStreamingBuffer.value = ""
    }

    fun clearInlineSanskritTutor() {
        aiTutorJob?.cancel()
        isAiTutorStreaming.value = false
        aiTutorStreamingBuffer.value = ""
        aiTutorError.value = null
        aiTutorMessages.value = emptyList()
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
        val curatedIndex: Int,
        val curatedSelected: Int?,
        val curatedCorrect: Int,
        val curatedAttempts: Int,
    )

    private data class DraftBundle(
        val query: String,
        val flipped: Boolean,
        val status: String?,
        val quiz: QuizMeta,
        val completedLessons: Set<String>,
    )

    private data class AiTutorMeta(
        val activeProvider: AiProviderProfile?,
        val localOnly: Boolean,
        val messages: List<InlineSanskritTutorMessage>,
        val isStreaming: Boolean,
        val streamingBuffer: String,
        val error: String?,
    )
}
