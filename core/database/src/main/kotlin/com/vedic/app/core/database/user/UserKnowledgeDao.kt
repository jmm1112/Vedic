package com.vedic.app.core.database.user

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface UserKnowledgeDao {

    @Query("SELECT * FROM reading_progress ORDER BY updated_at_epoch_ms DESC")
    fun observeAllReadingProgress(): Flow<List<ReadingProgressEntity>>

    @Query("SELECT * FROM reading_progress WHERE scripture_id = :scriptureId LIMIT 1")
    fun observeReadingProgress(scriptureId: String): Flow<ReadingProgressEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(progress: ReadingProgressEntity)

    @Query("SELECT * FROM verse_read_events ORDER BY first_read_epoch_ms DESC")
    fun observeAllVerseReadEvents(): Flow<List<VerseReadEventEntity>>

    @Query("SELECT passage_urn FROM verse_read_events WHERE scripture_id = :scriptureId AND marked_complete = 1")
    fun observeCompletedVerseUrns(scriptureId: String): Flow<List<String>>

    @Query("SELECT * FROM verse_read_events WHERE passage_urn = :passageUrn LIMIT 1")
    suspend fun getVerseReadEvent(passageUrn: String): VerseReadEventEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVerseReadEvent(event: VerseReadEventEntity)

    @Upsert
    suspend fun insertAnchor(anchor: AnnotationAnchorEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("SELECT COUNT(*) FROM bookmarks")
    fun observeBookmarkCount(): Flow<Int>

    @Query(
        """
        SELECT DISTINCT a.passage_urn FROM bookmarks b
        INNER JOIN annotation_anchors a ON b.anchor_id = a.id
        """,
    )
    fun observeBookmarkedPassageUrns(): Flow<List<String>>

    @Query("SELECT * FROM bookmarks ORDER BY created_at_epoch_ms DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query(
        """
        SELECT b.* FROM bookmarks b
        INNER JOIN annotation_anchors a ON b.anchor_id = a.id
        WHERE a.passage_urn = :passageUrn
        ORDER BY b.created_at_epoch_ms DESC
        """,
    )
    fun observeBookmarksForPassage(passageUrn: String): Flow<List<BookmarkEntity>>

    @Query("DELETE FROM bookmarks WHERE id = :bookmarkId")
    suspend fun deleteBookmarkById(bookmarkId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: HighlightEntity)

    @Upsert
    suspend fun upsertNotebook(notebook: NotebookEntity)

    @Upsert
    suspend fun upsertNote(note: NoteEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun linkNoteToAnchor(crossRef: NoteAnchorCrossRef)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun linkNotes(link: NoteLinkEntity)

    @Query("SELECT * FROM notes WHERE deleted_at_epoch_ms IS NULL AND is_archived = 0 ORDER BY is_pinned DESC, updated_at_epoch_ms DESC")
    fun observeActiveNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE deleted_at_epoch_ms IS NOT NULL ORDER BY deleted_at_epoch_ms DESC")
    fun observeTrashNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE deleted_at_epoch_ms IS NULL AND is_archived = 1 ORDER BY updated_at_epoch_ms DESC")
    fun observeArchivedNotes(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes WHERE id = :noteId LIMIT 1")
    suspend fun getNoteById(noteId: String): NoteEntity?

    @Query("DELETE FROM notes WHERE id = :noteId")
    suspend fun deleteNotePermanently(noteId: String)

    @Query("DELETE FROM note_links WHERE source_note_id = :sourceNoteId")
    suspend fun clearOutgoingNoteLinks(sourceNoteId: String)

    @Query("SELECT * FROM note_links")
    fun observeAllNoteLinks(): Flow<List<NoteLinkEntity>>

    @Query("SELECT * FROM note_anchors")
    fun observeAllNoteAnchors(): Flow<List<NoteAnchorCrossRef>>

    @Query("SELECT * FROM annotation_anchors ORDER BY created_at_epoch_ms DESC")
    fun observeAllAnchors(): Flow<List<AnnotationAnchorEntity>>

    @Query("SELECT * FROM annotation_anchors WHERE edition_id = :editionId")
    suspend fun getAnchorsForEdition(editionId: String): List<AnnotationAnchorEntity>

    @Query(
        """
        UPDATE annotation_anchors
        SET start_offset = :startOffset,
            end_offset = :endOffset,
            content_version = :contentVersion,
            content_checksum = :contentChecksum,
            anchor_status = :status
        WHERE id = :anchorId
        """,
    )
    suspend fun updateAnchorReconciliation(
        anchorId: String,
        startOffset: Int,
        endOffset: Int,
        contentVersion: String,
        contentChecksum: String,
        status: String,
    )

    @Query("SELECT * FROM highlights ORDER BY updated_at_epoch_ms DESC")
    fun observeAllHighlights(): Flow<List<HighlightEntity>>

    @Query("DELETE FROM highlights WHERE id = :highlightId")
    suspend fun deleteHighlightById(highlightId: String)

    @Query("SELECT * FROM notebooks WHERE deleted_at_epoch_ms IS NULL ORDER BY title ASC")
    fun observeActiveNotebooks(): Flow<List<NotebookEntity>>

    @Query("DELETE FROM notebooks WHERE id = :notebookId")
    suspend fun deleteNotebookById(notebookId: String)

    @Upsert
    suspend fun upsertTag(tag: TagEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun linkNoteToTag(crossRef: NoteTagCrossRef)

    @Query("DELETE FROM note_tags WHERE note_id = :noteId")
    suspend fun clearTagsForNote(noteId: String)

    @Query("SELECT * FROM tags ORDER BY name ASC")
    fun observeAllTags(): Flow<List<TagEntity>>

    @Query("SELECT * FROM note_tags")
    fun observeAllNoteTagCrossRefs(): Flow<List<NoteTagCrossRef>>

    @Upsert
    suspend fun upsertCollection(collection: CollectionEntity)

    @Query("SELECT * FROM collections ORDER BY created_at_epoch_ms DESC")
    fun observeCollections(): Flow<List<CollectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNoteVersion(version: NoteVersionEntity)

    @Query("SELECT * FROM note_versions WHERE note_id = :noteId ORDER BY saved_at_epoch_ms DESC LIMIT 25")
    fun observeNoteVersions(noteId: String): Flow<List<NoteVersionEntity>>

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

    @Upsert
    suspend fun upsertAiConversation(conversation: AiConversationEntity)

    @Query("SELECT * FROM ai_conversations ORDER BY updated_at_epoch_ms DESC")
    fun observeAiConversations(): Flow<List<AiConversationEntity>>

    @Query("SELECT * FROM ai_conversations WHERE id = :conversationId LIMIT 1")
    suspend fun getAiConversation(conversationId: String): AiConversationEntity?

    @Query("DELETE FROM ai_conversations WHERE id = :conversationId")
    suspend fun deleteAiConversation(conversationId: String)

    @Upsert
    suspend fun upsertAiMessage(message: AiMessageEntity)

    @Upsert
    suspend fun upsertAiMessages(messages: List<AiMessageEntity>)

    @Query("SELECT * FROM ai_messages WHERE conversation_id = :conversationId ORDER BY created_at_epoch_ms ASC")
    fun observeAiMessages(conversationId: String): Flow<List<AiMessageEntity>>

    @Query("SELECT * FROM ai_messages WHERE conversation_id = :conversationId ORDER BY created_at_epoch_ms ASC")
    suspend fun getAiMessages(conversationId: String): List<AiMessageEntity>

    @Query("DELETE FROM ai_messages WHERE id IN (:messageIds)")
    suspend fun deleteAiMessagesByIds(messageIds: List<String>)

    @Upsert
    suspend fun upsertAiProvider(provider: AiProviderEntity)

    @Query("SELECT * FROM ai_providers ORDER BY is_active DESC, display_name ASC")
    fun observeAiProviders(): Flow<List<AiProviderEntity>>

    @Query("SELECT * FROM ai_providers ORDER BY is_active DESC, display_name ASC")
    suspend fun getAllAiProviders(): List<AiProviderEntity>

    @Query("UPDATE ai_providers SET is_active = CASE WHEN id = :providerId THEN 1 ELSE 0 END")
    suspend fun setActiveAiProvider(providerId: String)

    @Query("DELETE FROM ai_providers WHERE id = :providerId")
    suspend fun deleteAiProvider(providerId: String)

    @Upsert
    suspend fun upsertLocalAiModel(model: LocalAiModelEntity)

    @Query("SELECT * FROM local_ai_models ORDER BY added_at_epoch_ms DESC")
    fun observeLocalAiModels(): Flow<List<LocalAiModelEntity>>

    @Query("DELETE FROM local_ai_models WHERE id = :modelId")
    suspend fun deleteLocalAiModel(modelId: String)

    @Query("SELECT * FROM vocabulary_entries ORDER BY due_epoch_ms ASC, created_at_epoch_ms DESC")
    fun observeVocabulary(): Flow<List<VocabularyEntity>>

    @Query("SELECT * FROM vocabulary_entries WHERE due_epoch_ms <= :nowEpochMs ORDER BY due_epoch_ms ASC")
    fun observeDueVocabulary(nowEpochMs: Long): Flow<List<VocabularyEntity>>

    @Upsert
    suspend fun upsertVocabulary(entry: VocabularyEntity)

    @Query("DELETE FROM vocabulary_entries WHERE id = :id")
    suspend fun deleteVocabulary(id: String)
}
