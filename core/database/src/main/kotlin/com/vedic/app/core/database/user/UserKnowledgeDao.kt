package com.vedic.app.core.database.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserKnowledgeDao {

    @Query("SELECT * FROM reading_progress ORDER BY updated_at_epoch_ms DESC")
    fun observeAllReadingProgress(): Flow<List<ReadingProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: ReadingProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnchor(anchor: AnnotationAnchorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: HighlightEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotebook(notebook: NotebookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun linkNoteToAnchor(crossRef: NoteAnchorCrossRef)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun linkNotes(link: NoteLinkEntity)

    @Query("SELECT * FROM notes WHERE deleted_at_epoch_ms IS NULL AND is_archived = 0 ORDER BY is_pinned DESC, updated_at_epoch_ms DESC")
    fun observeActiveNotes(): Flow<List<NoteEntity>>

    @Query(
        """
        SELECT n.* FROM notes n
        JOIN notes_fts fts ON n.rowid = fts.rowid
        WHERE notes_fts MATCH :ftsQuery AND n.deleted_at_epoch_ms IS NULL
        ORDER BY n.updated_at_epoch_ms DESC
        """,
    )
    suspend fun searchNotesFts(ftsQuery: String): List<NoteEntity>

    @Query("SELECT * FROM annotation_anchors WHERE passage_urn = :passageUrn")
    suspend fun getAnchorsForPassage(passageUrn: String): List<AnnotationAnchorEntity>

    @Query(
        """
        SELECT n.* FROM notes n
        INNER JOIN note_links l ON n.id = l.source_note_id
        WHERE l.target_note_id = :noteId AND n.deleted_at_epoch_ms IS NULL
        """,
    )
    suspend fun getBacklinksForNote(noteId: String): List<NoteEntity>
}
