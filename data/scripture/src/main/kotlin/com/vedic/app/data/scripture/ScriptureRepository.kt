package com.vedic.app.data.scripture

import com.vedic.app.core.model.ScriptOption
import kotlinx.coroutines.flow.Flow

interface ScriptureRepository {

    fun observeBundledScriptures(): Flow<List<ScriptureDetailModel>>

    fun observePlannedCatalog(): Flow<List<LibraryRoadmapCatalogItem>>

    fun observeScriptureDetails(scriptureId: String): Flow<ScriptureDetailModel?>

    fun observeSections(editionId: String): Flow<List<SectionSummaryModel>>

    fun observeReadingStats(): Flow<ReadingStatsSummary>

    fun observeDailyVerse(): Flow<DailyVerseSnapshot?>

    fun observePassagesForScripture(
        scriptureId: String,
        editionId: String,
        displayScript: ScriptOption,
    ): Flow<List<PassageStudyModel>>

    fun observePassagesInSection(
        scriptureId: String,
        sectionId: String,
        displayScript: ScriptOption,
    ): Flow<List<PassageStudyModel>>

    suspend fun getPrimaryEditionId(scriptureId: String): String

    suspend fun toggleScriptureFavorite(scriptureId: String)

    suspend fun updateCurrentPosition(
        scriptureId: String,
        editionId: String,
        passageUrn: String,
        sectionId: String,
    )

    suspend fun recordVerifiedVerseRead(
        scriptureId: String,
        editionId: String,
        passageUrn: String,
        sectionId: String,
        dwellMs: Long,
        explicitComplete: Boolean? = null,
    )

    suspend fun toggleVerseBookmark(passage: PassageStudyModel)

    suspend fun searchCorpus(
        rawQuery: String,
        scriptureFilter: String? = null,
        limit: Int = 60,
    ): List<CorpusSearchHit>
}
