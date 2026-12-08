package com.vedic.app.data.learning

import com.vedic.app.core.database.user.UserKnowledgeDao
import com.vedic.app.core.database.user.VocabularyEntity
import com.vedic.app.core.localisation.IndicTransliterator
import com.vedic.app.core.model.ScriptOption
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class ReadingPlanStep(
    val dayNumber: Int,
    val title: String,
    val scriptureId: String,
    val passageUrn: String,
    val canonicalRef: String,
    val focusSummary: String,
    val isCompleted: Boolean = false,
)

data class StructuredReadingPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val level: String,
    val steps: List<ReadingPlanStep>,
) {
    val completedCount: Int get() = steps.count { it.isCompleted }
    val progressFraction: Float get() = if (steps.isEmpty()) 0f else completedCount.toFloat() / steps.size
}

data class VocabularyWordModel(
    val id: String,
    val wordDeva: String,
    val odiaScript: String,
    val iast: String,
    val meaningEn: String,
    val meaningOr: String?,
    val meaningHi: String?,
    val passageUrn: String?,
    val easeFactor: Double,
    val intervalDays: Int,
    val repetitions: Int,
    val dueEpochMs: Long,
)

object ReadingPlansCatalog {
    val basePlans: List<StructuredReadingPlan> = listOf(
        StructuredReadingPlan(
            id = "plan-karma-7d",
            title = "7-Day Karma & Clarity",
            subtitle = "Core Bhagavad Gita verses on action without anxiety",
            level = "Beginner · 5 min/day",
            steps = listOf(
                ReadingPlanStep(1, "Action Without Anxiety", "bhagavad-gita", "vedic:bg:2.47", "2.47", "Right to action alone, never attachment to results"),
                ReadingPlanStep(2, "Yoga as Equanimity", "bhagavad-gita", "vedic:bg:2.48", "2.48", "Balanced composure in success and failure"),
                ReadingPlanStep(3, "Skill in Action", "bhagavad-gita", "vedic:bg:2.50", "2.50", "Yogah karmasu kaushalam"),
                ReadingPlanStep(4, "Selfless Duty", "bhagavad-gita", "vedic:bg:3.19", "3.19", "Performing necessary duty without ego-clinging"),
                ReadingPlanStep(5, "Own Swadharma", "bhagavad-gita", "vedic:bg:3.35", "3.35", "Walking one's authentic path honestly"),
                ReadingPlanStep(6, "Self as Friend", "bhagavad-gita", "vedic:bg:6.5", "6.5", "Elevating the mind by the mind itself"),
                ReadingPlanStep(7, "Compassion Without Ill-Will", "bhagavad-gita", "vedic:bg:12.13", "12.13", "Kindness toward all beings"),
            ),
        ),
        StructuredReadingPlan(
            id = "plan-sthitaprajna-5d",
            title = "5-Day Steady Mind Track",
            subtitle = "Gita teachings on mastering restless thoughts",
            level = "Students & Seekers",
            steps = listOf(
                ReadingPlanStep(1, "Who Is Steady in Wisdom?", "bhagavad-gita", "vedic:bg:2.54", "2.54", "Arjuna's question on inner steadiness"),
                ReadingPlanStep(2, "Contentment in the Self", "bhagavad-gita", "vedic:bg:2.55", "2.55", "Abandoning craving for restlessness"),
                ReadingPlanStep(3, "Unshaken in Adversity", "bhagavad-gita", "vedic:bg:2.56", "2.56", "Calm in sorrow and untouched by euphoria"),
                ReadingPlanStep(4, "Ocean of Peace", "bhagavad-gita", "vedic:bg:2.70", "2.70", "Serene depth absorbing passing waves"),
                ReadingPlanStep(5, "Practice & Detachment", "bhagavad-gita", "vedic:bg:6.35", "6.35", "Taming the restless mind through abhyasa and vairagya"),
            ),
        ),
        StructuredReadingPlan(
            id = "plan-18-chapters",
            title = "18-Day Chapter Overview",
            subtitle = "Opening gateway verse of every Gita chapter",
            level = "Complete Survey",
            steps = (1..18).map { ch ->
                ReadingPlanStep(
                    dayNumber = ch,
                    title = "Chapter $ch Opening",
                    scriptureId = "bhagavad-gita",
                    passageUrn = "vedic:bg:$ch.1",
                    canonicalRef = "$ch.1",
                    focusSummary = "Begin reading Chapter $ch in full Sanskrit, translation, and commentary",
                )
            },
        ),
    )
}

interface LearningRepository {
    fun observeVocabulary(): Flow<List<VocabularyWordModel>>
    fun observeDueVocabulary(nowEpochMs: Long = System.currentTimeMillis()): Flow<List<VocabularyWordModel>>
    fun observeStructuredReadingPlans(): Flow<List<StructuredReadingPlan>>
    suspend fun saveVocabularyTerm(
        termDevaOrIast: String,
        meaningEn: String,
        passageUrn: String?,
        meaningOr: String? = null,
        meaningHi: String? = null,
    ): String
    suspend fun seedStarterGitaVocabulary(): Int
    suspend fun seedVocabularyPack(packId: String): Int
    suspend fun reviewFlashcard(wordId: String, quality: ReviewQuality, nowEpochMs: Long = System.currentTimeMillis())
    suspend fun deleteVocabulary(wordId: String)
}

@Singleton
class OfflineLearningRepository @Inject constructor(
    private val userKnowledgeDao: UserKnowledgeDao,
) : LearningRepository {

    override fun observeVocabulary(): Flow<List<VocabularyWordModel>> =
        userKnowledgeDao.observeVocabulary().map { list -> list.map { it.toModel() } }

    override fun observeDueVocabulary(nowEpochMs: Long): Flow<List<VocabularyWordModel>> =
        userKnowledgeDao.observeDueVocabulary(nowEpochMs).map { list -> list.map { it.toModel() } }

    override fun observeStructuredReadingPlans(): Flow<List<StructuredReadingPlan>> =
        userKnowledgeDao.observeCompletedVerseUrns("bhagavad-gita").map { completed ->
            val completedSet = completed.toSet()
            ReadingPlansCatalog.basePlans.map { plan ->
                plan.copy(
                    steps = plan.steps.map { step ->
                        step.copy(isCompleted = step.passageUrn in completedSet)
                    },
                )
            }
        }

    override suspend fun saveVocabularyTerm(
        termDevaOrIast: String,
        meaningEn: String,
        passageUrn: String?,
        meaningOr: String?,
        meaningHi: String?,
    ): String {
        val analysis = SanskritGrammarAnalyzer.analyze(termDevaOrIast, meaningEn)
        val existing = userKnowledgeDao.observeVocabulary().first()
            .firstOrNull { it.wordDeva == analysis.normalizedDeva && it.iast.equals(analysis.iast, ignoreCase = true) }
        val now = System.currentTimeMillis()
        val id = existing?.id ?: "vocab-${UUID.randomUUID().toString().take(8)}"
        userKnowledgeDao.upsertVocabulary(
            VocabularyEntity(
                id = id,
                wordDeva = analysis.normalizedDeva,
                iast = analysis.iast,
                meaningEn = meaningEn.trim().ifBlank { analysis.meaningEn },
                meaningOr = meaningOr ?: analysis.meaningOr,
                meaningHi = meaningHi ?: analysis.meaningHi,
                passageUrn = passageUrn ?: existing?.passageUrn,
                easeFactor = existing?.easeFactor ?: 2.5,
                intervalDays = existing?.intervalDays ?: 0,
                repetitions = existing?.repetitions ?: 0,
                dueEpochMs = existing?.dueEpochMs ?: now,
                createdAtEpochMs = existing?.createdAtEpochMs ?: now,
            ),
        )
        return id
    }

    override suspend fun seedStarterGitaVocabulary(): Int {
        val existingKeys = userKnowledgeDao.observeVocabulary().first()
            .map { it.wordDeva }
            .toSet()
        var added = 0
        val now = System.currentTimeMillis()
        SanskritGrammarAnalyzer.starterVocabularySeeds.forEachIndexed { idx, seed ->
            if (seed.normalizedDeva !in existingKeys) {
                userKnowledgeDao.upsertVocabulary(
                    VocabularyEntity(
                        id = "vocab-seed-${idx + 1}",
                        wordDeva = seed.normalizedDeva,
                        iast = seed.iast,
                        meaningEn = seed.meaningEn,
                        meaningOr = seed.meaningOr,
                        meaningHi = seed.meaningHi,
                        passageUrn = "vedic:bg:2.47",
                        easeFactor = 2.5,
                        intervalDays = 0,
                        repetitions = 0,
                        dueEpochMs = now,
                        createdAtEpochMs = now + idx,
                    ),
                )
                added += 1
            }
        }
        return added
    }

    override suspend fun seedVocabularyPack(packId: String): Int {
        val pack = SanskritCurriculumCatalog.vocabularyPacks.firstOrNull { it.id == packId } ?: return 0
        val existingKeys = userKnowledgeDao.observeVocabulary().first()
            .map { it.wordDeva }
            .toSet()
        var added = 0
        val now = System.currentTimeMillis()
        pack.words.forEachIndexed { idx, word ->
            if (word.deva !in existingKeys) {
                userKnowledgeDao.upsertVocabulary(
                    VocabularyEntity(
                        id = "vocab-${pack.id}-${idx + 1}",
                        wordDeva = word.deva,
                        iast = word.iast,
                        meaningEn = word.meaningEn,
                        meaningOr = word.meaningOr,
                        meaningHi = word.meaningHi,
                        passageUrn = word.passageUrn,
                        easeFactor = 2.5,
                        intervalDays = 0,
                        repetitions = 0,
                        dueEpochMs = now,
                        createdAtEpochMs = now + idx,
                    ),
                )
                added += 1
            }
        }
        return added
    }

    override suspend fun reviewFlashcard(
        wordId: String,
        quality: ReviewQuality,
        nowEpochMs: Long,
    ) {
        val item = userKnowledgeDao.observeVocabulary().first().firstOrNull { it.id == wordId } ?: return
        val next = Sm2Scheduler.scheduleNext(
            current = Sm2State(
                easeFactor = item.easeFactor,
                intervalDays = item.intervalDays,
                repetitions = item.repetitions,
                dueEpochMs = item.dueEpochMs,
            ),
            quality = quality,
            nowEpochMs = nowEpochMs,
        )
        userKnowledgeDao.upsertVocabulary(
            item.copy(
                easeFactor = next.easeFactor,
                intervalDays = next.intervalDays,
                repetitions = next.repetitions,
                dueEpochMs = next.dueEpochMs,
            ),
        )
    }

    override suspend fun deleteVocabulary(wordId: String) {
        userKnowledgeDao.deleteVocabulary(wordId)
    }

    private fun VocabularyEntity.toModel(): VocabularyWordModel =
        VocabularyWordModel(
            id = id,
            wordDeva = wordDeva,
            odiaScript = IndicTransliterator.transliterateFromDevanagari(wordDeva, ScriptOption.ODIA),
            iast = iast,
            meaningEn = meaningEn,
            meaningOr = meaningOr,
            meaningHi = meaningHi,
            passageUrn = passageUrn,
            easeFactor = easeFactor,
            intervalDays = intervalDays,
            repetitions = repetitions,
            dueEpochMs = dueEpochMs,
        )
}

@Module
@InstallIn(SingletonComponent::class)
abstract class LearningDataModule {

    @Binds
    abstract fun bindLearningRepository(impl: OfflineLearningRepository): LearningRepository
}
