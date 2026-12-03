package com.vedic.app.core.database.corpus

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CorpusDao {

    @Query("SELECT * FROM scriptures ORDER BY roman_title ASC")
    fun observeAllScriptures(): Flow<List<ScriptureEntity>>

    @Query("SELECT * FROM scriptures WHERE id = :scriptureId LIMIT 1")
    fun observeScriptureById(scriptureId: String): Flow<ScriptureEntity?>

    @Query("SELECT * FROM sections WHERE edition_id = :editionId ORDER BY display_order ASC")
    fun observeSections(editionId: String): Flow<List<SectionEntity>>

    @Query("SELECT * FROM verses WHERE section_id = :sectionId ORDER BY verse_order ASC")
    fun observeVersesInSection(sectionId: String): Flow<List<VerseEntity>>

    @Query("SELECT * FROM verses WHERE passage_urn = :passageUrn LIMIT 1")
    suspend fun getVerseByUrn(passageUrn: String): VerseEntity?

    @Query("SELECT * FROM translations WHERE passage_urn = :passageUrn")
    suspend fun getTranslationsForVerse(passageUrn: String): List<TranslationEntity>

    @Query("SELECT * FROM commentaries WHERE passage_urn = :passageUrn")
    suspend fun getCommentariesForVerse(passageUrn: String): List<CommentaryEntity>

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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLicenses(licenses: List<ContentLicenseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSources(sources: List<ContentSourceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScriptures(scriptures: List<ScriptureEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEditions(editions: List<EditionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSections(sections: List<SectionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVerses(verses: List<VerseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTranslations(translations: List<TranslationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCommentaries(commentaries: List<CommentaryEntity>)
}
