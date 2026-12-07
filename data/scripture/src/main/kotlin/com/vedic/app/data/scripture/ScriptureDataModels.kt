package com.vedic.app.data.scripture

import com.vedic.app.core.model.AvailabilityStatus
import com.vedic.app.core.model.ExplanationClassification
import com.vedic.app.core.model.HierarchyTemplate
import com.vedic.app.core.model.ScriptureCategory

data class ScriptureDetailModel(
    val id: String,
    val category: ScriptureCategory,
    val originalTitle: String,
    val romanTitle: String,
    val subtitle: String,
    val primaryLanguageCode: String,
    val primaryScriptCode: String,
    val hierarchyTemplate: HierarchyTemplate,
    val totalVerses: Int,
    val availability: AvailabilityStatus,
    val recensionNote: String?,
    val isFavorite: Boolean,
    val editionId: String,
    val editionTitle: String,
    val editionRecension: String,
    val sourceName: String?,
    val sourceRepositoryUrl: String?,
    val sourceCommitHash: String?,
    val licenseName: String?,
    val licenseSpdxId: String?,
    val completedVersesCount: Int = 0,
    val lastPassageUrn: String? = null,
    val lastReadAtEpochMs: Long? = null,
    val availableTranslationLanguages: List<String> = emptyList(),
)

data class SectionSummaryModel(
    val id: String,
    val editionId: String,
    val sectionNumber: Int,
    val code: String,
    val levelName: String,
    val titleOriginal: String,
    val titleEn: String,
    val titleHi: String?,
    val titleOr: String?,
    val summary: String?,
    val verseCount: Int,
    val displayOrder: Int,
    val firstPassageUrn: String? = null,
)

data class WordMeaningToken(
    val index: Int,
    val sanskritTerm: String,
    val meaning: String,
)

data class TranslationModel(
    val id: String,
    val languageCode: String,
    val translatorId: String,
    val translatorName: String,
    val sourceId: String,
    val licenseId: String,
    val classification: ExplanationClassification,
    val text: String,
)

data class CommentaryModel(
    val id: String,
    val languageCode: String,
    val authorId: String,
    val authorName: String,
    val tradition: String?,
    val sourceId: String,
    val licenseId: String,
    val classification: ExplanationClassification,
    val text: String,
)

data class CrossReferenceModel(
    val id: String,
    val sourceUrn: String,
    val targetUrn: String,
    val relationType: String,
    val note: String?,
)

data class PassageStudyModel(
    val passageUrn: String,
    val scriptureId: String,
    val editionId: String,
    val sectionId: String,
    val canonicalRef: String,
    val verseOrder: Int,
    val speaker: String?,
    val originalText: String,
    val displayScriptText: String,
    val displayScriptCode: String,
    val displayScriptIsTransliterated: Boolean,
    val transliterationIast: String?,
    val wordTokens: List<WordMeaningToken>,
    val contentChecksum: String,
    val isVariantRecension: Boolean,
    val translations: List<TranslationModel>,
    val commentaries: List<CommentaryModel>,
    val crossReferences: List<CrossReferenceModel>,
    val isCompleted: Boolean,
    val isBookmarked: Boolean,
    val linkedNoteCount: Int = 0,
)

data class DailyVerseSnapshot(
    val scriptureId: String,
    val scriptureTitle: String,
    val sectionTitle: String,
    val passageUrn: String,
    val canonicalRef: String,
    val originalText: String,
    val transliterationIast: String?,
    val primaryTranslation: String?,
    val translatorName: String?,
    val isBookmarked: Boolean,
)

data class ReadingStatsSummary(
    val totalVersesCompleted: Int,
    val versesCompletedToday: Int,
    val currentStreakDays: Int,
    val bookmarksCount: Int,
)

enum class SearchMatchKind(val label: String) {
    EXACT_REFERENCE("Exact Reference"),
    ORIGINAL_SCRIPT("Original Script"),
    TRANSLITERATION("Transliteration"),
    TRANSLATION("Translation"),
}

data class CorpusSearchHit(
    val passageUrn: String,
    val scriptureId: String,
    val scriptureTitle: String = "",
    val sectionId: String,
    val canonicalRef: String,
    val verseOrder: Int,
    val originalSnippet: String,
    val transliterationSnippet: String?,
    val translationSnippet: String?,
    val matchKind: SearchMatchKind,
)

data class LibraryRoadmapCatalogItem(
    val id: String,
    val category: ScriptureCategory,
    val originalTitle: String,
    val romanTitle: String,
    val subtitle: String,
    val languageBadge: String,
    val availability: AvailabilityStatus,
    val attributionSummary: String,
)
