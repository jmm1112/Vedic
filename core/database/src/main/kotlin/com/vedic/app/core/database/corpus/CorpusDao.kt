package com.vedic.app.core.database.corpus

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CorpusDao {

    @Query("SELECT * FROM scriptures ORDER BY roman_title ASC")
    fun observeAllScriptures(): Flow<List<ScriptureEntity>>

    @Query("SELECT * FROM scriptures WHERE id = :scriptureId LIMIT 1")
    fun observeScriptureById(scriptureId: String): Flow<ScriptureEntity?>

    @Query("UPDATE scriptures SET is_favorite = :isFavorite WHERE id = :scriptureId")
    suspend fun updateScriptureFavorite(scriptureId: String, isFavorite: Boolean)

    @Query("SELECT * FROM editions WHERE scripture_id = :scriptureId ORDER BY publication_year ASC")
    fun observeEditionsForScripture(scriptureId: String): Flow<List<EditionEntity>>

    @Query("SELECT * FROM editions WHERE id = :editionId LIMIT 1")
    suspend fun getEditionById(editionId: String): EditionEntity?

    @Query("SELECT * FROM content_sources WHERE source_id = :sourceId LIMIT 1")
    suspend fun getSourceById(sourceId: String): ContentSourceEntity?

    @Query("SELECT * FROM content_licenses WHERE license_id = :licenseId LIMIT 1")
    suspend fun getLicenseById(licenseId: String): ContentLicenseEntity?

    @Query("SELECT * FROM sections WHERE edition_id = :editionId ORDER BY display_order ASC")
    fun observeSections(editionId: String): Flow<List<SectionEntity>>

    @Query("SELECT * FROM verses WHERE section_id = :sectionId ORDER BY verse_order ASC")
    fun observeVersesInSection(sectionId: String): Flow<List<VerseEntity>>

    @Query("SELECT * FROM verses WHERE edition_id = :editionId ORDER BY verse_order ASC")
    fun observeVersesForEdition(editionId: String): Flow<List<VerseEntity>>

    @Query("SELECT * FROM verses WHERE passage_urn = :passageUrn LIMIT 1")
    suspend fun getVerseByUrn(passageUrn: String): VerseEntity?

    @Query("SELECT * FROM verses WHERE passage_urn IN (:passageUrns)")
    suspend fun getVersesByUrns(passageUrns: List<String>): List<VerseEntity>

    @Query("SELECT * FROM verses WHERE scripture_id = :scriptureId AND canonical_ref = :canonicalRef LIMIT 1")
    suspend fun getVerseByCanonicalRef(scriptureId: String, canonicalRef: String): VerseEntity?

    @Query("SELECT * FROM verses WHERE edition_id = :editionId AND verse_order = :verseOrder LIMIT 1")
    suspend fun getVerseByOrder(editionId: String, verseOrder: Int): VerseEntity?

    @Query("SELECT * FROM translations WHERE passage_urn = :passageUrn")
    suspend fun getTranslationsForVerse(passageUrn: String): List<TranslationEntity>

    @Query("SELECT * FROM translations WHERE passage_urn IN (:passageUrns)")
    suspend fun getTranslationsForVerses(passageUrns: List<String>): List<TranslationEntity>

    @Query("SELECT * FROM commentaries WHERE passage_urn = :passageUrn")
    suspend fun getCommentariesForVerse(passageUrn: String): List<CommentaryEntity>

    @Query("SELECT * FROM commentaries WHERE passage_urn IN (:passageUrns)")
    suspend fun getCommentariesForVerses(passageUrns: List<String>): List<CommentaryEntity>

    @Query("SELECT * FROM explanations WHERE passage_urn = :passageUrn")
    suspend fun getExplanationsForVerse(passageUrn: String): List<ExplanationEntity>

    @Query("SELECT * FROM cross_references WHERE source_urn = :passageUrn OR target_urn = :passageUrn")
    suspend fun getCrossReferencesForVerse(passageUrn: String): List<CrossReferenceEntity>

    @Query("SELECT * FROM cross_references WHERE source_urn IN (:passageUrns)")
    suspend fun getCrossReferencesForVerses(passageUrns: List<String>): List<CrossReferenceEntity>

    @Query(
        """
        SELECT v.* FROM verses v
        JOIN verses_fts fts ON v.rowid = fts.rowid
        WHERE verses_fts MATCH :ftsQuery
        ORDER BY v.verse_order ASC
        LIMIT :limit
        """,
    )
    suspend fun searchVersesFts(ftsQuery: String, limit: Int = 50): List<VerseEntity>

    @Query(
        """
        SELECT v.* FROM verses v
        JOIN verses_fts fts ON v.rowid = fts.rowid
        WHERE verses_fts MATCH :ftsQuery AND v.scripture_id = :scriptureId
        ORDER BY v.verse_order ASC
        LIMIT :limit
        """,
    )
    suspend fun searchVersesFtsInScripture(
        ftsQuery: String,
        scriptureId: String,
        limit: Int = 50,
    ): List<VerseEntity>

    @Upsert
    suspend fun upsertLicenses(licenses: List<ContentLicenseEntity>)

    @Upsert
    suspend fun upsertSources(sources: List<ContentSourceEntity>)

    @Upsert
    suspend fun upsertScriptures(scriptures: List<ScriptureEntity>)

    @Upsert
    suspend fun upsertEditions(editions: List<EditionEntity>)

    @Upsert
    suspend fun upsertSections(sections: List<SectionEntity>)

    @Upsert
    suspend fun upsertVerses(verses: List<VerseEntity>)

    @Upsert
    suspend fun upsertTranslations(translations: List<TranslationEntity>)

    @Upsert
    suspend fun upsertCommentaries(commentaries: List<CommentaryEntity>)

    @Query("SELECT * FROM scriptures ORDER BY roman_title ASC")
    suspend fun getAllScripturesOnce(): List<ScriptureEntity>

    @Query("SELECT * FROM verses WHERE canonical_ref = :canonicalRef ORDER BY verse_order ASC LIMIT 10")
    suspend fun getVersesByCanonicalRefAnyScripture(canonicalRef: String): List<VerseEntity>

    @Query("SELECT DISTINCT t.language_code FROM translations t INNER JOIN verses v ON t.passage_urn = v.passage_urn WHERE v.scripture_id = :scriptureId")
    suspend fun getAvailableTranslationLanguagesForScripture(scriptureId: String): List<String>

    @Upsert
    suspend fun upsertExplanations(explanations: List<ExplanationEntity>)

    @Upsert
    suspend fun upsertCrossReferences(crossReferences: List<CrossReferenceEntity>)

    @Query("DELETE FROM scriptures WHERE id = :scriptureId")
    suspend fun deleteScriptureById(scriptureId: String)

    @Query("SELECT id FROM editions WHERE scripture_id = :scriptureId ORDER BY publication_year ASC LIMIT 1")
    suspend fun getPrimaryEditionId(scriptureId: String): String?

    @Query("SELECT passage_urn FROM verses WHERE section_id = :sectionId ORDER BY verse_order ASC LIMIT 1")
    suspend fun getFirstPassageUrnInSection(sectionId: String): String?
}
