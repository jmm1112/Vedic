package com.vedic.app.core.database.user

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey @ColumnInfo(name = "scripture_id") val scriptureId: String,
    @ColumnInfo(name = "edition_id") val editionId: String,
    @ColumnInfo(name = "last_passage_urn") val lastPassageUrn: String,
    @ColumnInfo(name = "last_section_id") val lastSectionId: String,
    @ColumnInfo(name = "completed_verses_count") val completedVersesCount: Int,
    @ColumnInfo(name = "updated_at_epoch_ms") val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "verse_read_events",
    indices = [Index("scripture_id")],
)
data class VerseReadEventEntity(
    @PrimaryKey @ColumnInfo(name = "passage_urn") val passageUrn: String,
    @ColumnInfo(name = "scripture_id") val scriptureId: String,
    @ColumnInfo(name = "first_read_epoch_ms") val firstReadEpochMs: Long,
    @ColumnInfo(name = "dwell_ms") val dwellMs: Long,
    @ColumnInfo(name = "marked_complete") val markedComplete: Boolean,
)

@Entity(
    tableName = "annotation_anchors",
    indices = [
        Index("passage_urn"),
        Index("scripture_id"),
    ],
)
data class AnnotationAnchorEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "target_kind") val targetKind: String,
    @ColumnInfo(name = "scripture_id") val scriptureId: String,
    @ColumnInfo(name = "edition_id") val editionId: String,
    @ColumnInfo(name = "section_id") val sectionId: String,
    @ColumnInfo(name = "passage_urn") val passageUrn: String,
    @ColumnInfo(name = "end_passage_urn") val endPassageUrn: String?,
    @ColumnInfo(name = "line_number") val lineNumber: Int?,
    @ColumnInfo(name = "language_code") val languageCode: String,
    @ColumnInfo(name = "script_code") val scriptCode: String,
    @ColumnInfo(name = "translation_id") val translationId: String?,
    @ColumnInfo(name = "translator_id") val translatorId: String?,
    @ColumnInfo(name = "commentary_id") val commentaryId: String?,
    @ColumnInfo(name = "target_field") val targetField: String,
    @ColumnInfo(name = "start_offset") val startOffset: Int,
    @ColumnInfo(name = "end_offset") val endOffset: Int,
    @ColumnInfo(name = "exact_quote") val exactQuote: String,
    @ColumnInfo(name = "prefix_context") val prefixContext: String,
    @ColumnInfo(name = "suffix_context") val suffixContext: String,
    @ColumnInfo(name = "content_version") val contentVersion: String,
    @ColumnInfo(name = "content_checksum") val contentChecksum: String,
    @ColumnInfo(name = "anchor_status") val anchorStatus: String,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
)

@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = AnnotationAnchorEntity::class,
            parentColumns = ["id"],
            childColumns = ["anchor_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("anchor_id")],
)
data class BookmarkEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "anchor_id") val anchorId: String,
    val title: String,
    val category: String,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
)

@Entity(
    tableName = "highlights",
    foreignKeys = [
        ForeignKey(
            entity = AnnotationAnchorEntity::class,
            parentColumns = ["id"],
            childColumns = ["anchor_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("anchor_id")],
)
data class HighlightEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "anchor_id") val anchorId: String,
    @ColumnInfo(name = "color_token") val colorToken: String,
    val style: String,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
    @ColumnInfo(name = "updated_at_epoch_ms") val updatedAtEpochMs: Long,
)

@Entity(tableName = "notebooks")
data class NotebookEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "parent_folder_id") val parentFolderId: String?,
    val title: String,
    @ColumnInfo(name = "color_token") val colorToken: String,
    @ColumnInfo(name = "is_archived") val isArchived: Boolean = false,
    @ColumnInfo(name = "deleted_at_epoch_ms") val deletedAtEpochMs: Long? = null,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
    @ColumnInfo(name = "updated_at_epoch_ms") val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = NotebookEntity::class,
            parentColumns = ["id"],
            childColumns = ["notebook_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index("notebook_id"), Index("updated_at_epoch_ms")],
)
data class NoteEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "notebook_id") val notebookId: String?,
    val title: String,
    @ColumnInfo(name = "markdown_body") val markdownBody: String,
    @ColumnInfo(name = "ai_assisted_summary") val aiAssistedSummary: String? = null,
    @ColumnInfo(name = "is_pinned") val isPinned: Boolean = false,
    @ColumnInfo(name = "is_archived") val isArchived: Boolean = false,
    @ColumnInfo(name = "deleted_at_epoch_ms") val deletedAtEpochMs: Long? = null,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
    @ColumnInfo(name = "updated_at_epoch_ms") val updatedAtEpochMs: Long,
    @ColumnInfo(name = "color_token", defaultValue = "'DEFAULT'") val colorToken: String = "DEFAULT",
)

@Fts4(contentEntity = NoteEntity::class)
@Entity(tableName = "notes_fts")
data class NoteFtsEntity(
    val title: String,
    @ColumnInfo(name = "markdown_body") val markdownBody: String,
)

@Entity(
    tableName = "note_anchors",
    primaryKeys = ["note_id", "anchor_id"],
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = AnnotationAnchorEntity::class,
            parentColumns = ["id"],
            childColumns = ["anchor_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("anchor_id")],
)
data class NoteAnchorCrossRef(
    @ColumnInfo(name = "note_id") val noteId: String,
    @ColumnInfo(name = "anchor_id") val anchorId: String,
)

@Entity(
    tableName = "note_links",
    primaryKeys = ["source_note_id", "target_note_id"],
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["source_note_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["target_note_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("target_note_id")],
)
data class NoteLinkEntity(
    @ColumnInfo(name = "source_note_id") val sourceNoteId: String,
    @ColumnInfo(name = "target_note_id") val targetNoteId: String,
)

@Entity(
    tableName = "vocabulary_entries",
    indices = [Index("passage_urn")],
)
data class VocabularyEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "word_deva") val wordDeva: String,
    val iast: String,
    @ColumnInfo(name = "meaning_en") val meaningEn: String,
    @ColumnInfo(name = "meaning_or") val meaningOr: String?,
    @ColumnInfo(name = "meaning_hi") val meaningHi: String?,
    @ColumnInfo(name = "passage_urn") val passageUrn: String?,
    @ColumnInfo(name = "ease_factor") val easeFactor: Double = 2.5,
    @ColumnInfo(name = "interval_days") val intervalDays: Int = 0,
    val repetitions: Int = 0,
    @ColumnInfo(name = "due_epoch_ms") val dueEpochMs: Long,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
)

@Entity(
    tableName = "tags",
    indices = [Index(value = ["name"], unique = true)],
)
data class TagEntity(
    @PrimaryKey val id: String,
    val name: String,
    @ColumnInfo(name = "color_token") val colorToken: String,
)

@Entity(
    tableName = "note_tags",
    primaryKeys = ["note_id", "tag_id"],
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["id"],
            childColumns = ["tag_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("tag_id")],
)
data class NoteTagCrossRef(
    @ColumnInfo(name = "note_id") val noteId: String,
    @ColumnInfo(name = "tag_id") val tagId: String,
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String?,
    @ColumnInfo(name = "rule_json") val ruleJson: String?,
    @ColumnInfo(name = "is_smart") val isSmart: Boolean = false,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
)

@Entity(
    tableName = "note_versions",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["note_id", "saved_at_epoch_ms"])],
)
data class NoteVersionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "note_id") val noteId: String,
    val title: String,
    @ColumnInfo(name = "markdown_body") val markdownBody: String,
    @ColumnInfo(name = "saved_at_epoch_ms") val savedAtEpochMs: Long,
    @ColumnInfo(name = "change_origin") val changeOrigin: String,
)

@Entity(
    tableName = "ai_conversations",
    indices = [Index(value = ["folder_name", "updated_at_epoch_ms"])],
)
data class AiConversationEntity(
    @PrimaryKey val id: String,
    val title: String,
    @ColumnInfo(name = "folder_name") val folderName: String?,
    @ColumnInfo(name = "parent_conversation_id") val parentConversationId: String?,
    @ColumnInfo(name = "branched_from_message_id") val branchedFromMessageId: String?,
    @ColumnInfo(name = "ai_mode") val aiMode: String,
    @ColumnInfo(name = "provider_id") val providerId: String,
    @ColumnInfo(name = "model_id") val modelId: String,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
    @ColumnInfo(name = "updated_at_epoch_ms") val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "ai_messages",
    foreignKeys = [
        ForeignKey(
            entity = AiConversationEntity::class,
            parentColumns = ["id"],
            childColumns = ["conversation_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index(value = ["conversation_id", "created_at_epoch_ms"])],
)
data class AiMessageEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "conversation_id") val conversationId: String,
    val role: String,
    val content: String,
    @ColumnInfo(name = "verified_citations_json") val verifiedCitationsJson: String,
    @ColumnInfo(name = "retrieved_urns_json") val retrievedUrnsJson: String,
    @ColumnInfo(name = "is_ai_generated") val isAiGenerated: Boolean,
    @ColumnInfo(name = "created_at_epoch_ms") val createdAtEpochMs: Long,
)

@Entity(tableName = "ai_providers")
data class AiProviderEntity(
    @PrimaryKey val id: String,
    val kind: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "base_url") val baseUrl: String,
    @ColumnInfo(name = "default_model") val defaultModel: String,
    @ColumnInfo(name = "is_local") val isLocal: Boolean,
    @ColumnInfo(name = "is_active") val isActive: Boolean,
)

@Entity(tableName = "local_ai_models")
data class LocalAiModelEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "display_name") val displayName: String,
    @ColumnInfo(name = "file_path") val filePath: String,
    val sha256: String,
    @ColumnInfo(name = "size_bytes") val sizeBytes: Long,
    @ColumnInfo(name = "preferred_backend") val preferredBackend: String,
    @ColumnInfo(name = "min_ram_gb") val minRamGb: Int,
    @ColumnInfo(name = "is_ready") val isReady: Boolean,
    @ColumnInfo(name = "added_at_epoch_ms") val addedAtEpochMs: Long,
)
