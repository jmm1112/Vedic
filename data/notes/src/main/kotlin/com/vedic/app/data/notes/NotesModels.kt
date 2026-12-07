package com.vedic.app.data.notes

import com.vedic.app.core.model.AnchorStatus
import com.vedic.app.core.model.AnnotationTargetKind
import com.vedic.app.core.model.HighlightStyle
import kotlinx.serialization.Serializable

data class NoteModel(
    val id: String,
    val notebookId: String?,
    val title: String,
    val markdownBody: String,
    val aiAssistedSummary: String?,
    val isPinned: Boolean,
    val isArchived: Boolean,
    val deletedAtEpochMs: Long?,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val tags: List<TagModel> = emptyList(),
    val linkedAnchors: List<AnchorDetailModel> = emptyList(),
    val outgoingNoteIds: List<String> = emptyList(),
    val incomingBacklinkNoteIds: List<String> = emptyList(),
    val colorToken: String = "DEFAULT",
)

data class TagModel(
    val id: String,
    val name: String,
    val colorToken: String,
)

data class NotebookModel(
    val id: String,
    val parentFolderId: String?,
    val title: String,
    val colorToken: String,
    val noteCount: Int = 0,
)

data class CollectionModel(
    val id: String,
    val title: String,
    val description: String?,
    val isSmart: Boolean,
    val ruleJson: String?,
)

data class NoteVersionModel(
    val id: String,
    val noteId: String,
    val title: String,
    val markdownBody: String,
    val savedAtEpochMs: Long,
    val changeOrigin: String,
)

data class AnchorDetailModel(
    val id: String,
    val targetKind: AnnotationTargetKind,
    val scriptureId: String,
    val editionId: String,
    val sectionId: String,
    val passageUrn: String,
    val languageCode: String,
    val scriptCode: String,
    val targetField: String,
    val startOffset: Int,
    val endOffset: Int,
    val exactQuote: String,
    val prefixContext: String,
    val suffixContext: String,
    val contentVersion: String,
    val contentChecksum: String,
    val status: AnchorStatus,
    val createdAtEpochMs: Long,
)

data class HighlightDetailModel(
    val id: String,
    val anchor: AnchorDetailModel,
    val colorToken: String,
    val style: HighlightStyle,
    val createdAtEpochMs: Long,
)

data class BookmarkDetailModel(
    val id: String,
    val anchor: AnchorDetailModel,
    val title: String,
    val category: String,
    val createdAtEpochMs: Long,
)

enum class KnowledgeGraphNodeKind {
    NOTE,
    VERSE,
    TAG,
    NOTEBOOK,
}

data class KnowledgeGraphNode(
    val id: String,
    val label: String,
    val kind: KnowledgeGraphNodeKind,
    val targetUrn: String? = null,
    val noteId: String? = null,
)

data class KnowledgeGraphEdge(
    val sourceId: String,
    val targetId: String,
    val relationLabel: String,
)

data class KnowledgeGraphData(
    val nodes: List<KnowledgeGraphNode>,
    val edges: List<KnowledgeGraphEdge>,
)

@Serializable
data class VedicBackupPayload(
    val schemaVersion: String = "1.0.0",
    val exportedAtEpochMs: Long,
    val appId: String = "com.vedic.app",
    val notebooks: List<BackupNotebook> = emptyList(),
    val notes: List<BackupNote> = emptyList(),
    val tags: List<BackupTag> = emptyList(),
    val noteTags: List<BackupNoteTag> = emptyList(),
    val anchors: List<BackupAnchor> = emptyList(),
    val noteAnchors: List<BackupNoteAnchor> = emptyList(),
    val noteLinks: List<BackupNoteLink> = emptyList(),
    val highlights: List<BackupHighlight> = emptyList(),
    val bookmarks: List<BackupBookmark> = emptyList(),
    val collections: List<BackupCollection> = emptyList(),
)

@Serializable
data class BackupNotebook(
    val id: String,
    val parentFolderId: String? = null,
    val title: String,
    val colorToken: String,
    val isArchived: Boolean = false,
    val deletedAtEpochMs: Long? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Serializable
data class BackupNote(
    val id: String,
    val notebookId: String? = null,
    val title: String,
    val markdownBody: String,
    val aiAssistedSummary: String? = null,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val deletedAtEpochMs: Long? = null,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
    val colorToken: String = "DEFAULT",
)

@Serializable
data class BackupTag(
    val id: String,
    val name: String,
    val colorToken: String,
)

@Serializable
data class BackupNoteTag(
    val noteId: String,
    val tagId: String,
)

@Serializable
data class BackupAnchor(
    val id: String,
    val targetKind: String,
    val scriptureId: String,
    val editionId: String,
    val sectionId: String,
    val passageUrn: String,
    val endPassageUrn: String? = null,
    val lineNumber: Int? = null,
    val languageCode: String,
    val scriptCode: String,
    val translationId: String? = null,
    val translatorId: String? = null,
    val commentaryId: String? = null,
    val targetField: String,
    val startOffset: Int,
    val endOffset: Int,
    val exactQuote: String,
    val prefixContext: String,
    val suffixContext: String,
    val contentVersion: String,
    val contentChecksum: String,
    val anchorStatus: String,
    val createdAtEpochMs: Long,
)

@Serializable
data class BackupNoteAnchor(
    val noteId: String,
    val anchorId: String,
)

@Serializable
data class BackupNoteLink(
    val sourceNoteId: String,
    val targetNoteId: String,
)

@Serializable
data class BackupHighlight(
    val id: String,
    val anchorId: String,
    val colorToken: String,
    val style: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Serializable
data class BackupBookmark(
    val id: String,
    val anchorId: String,
    val title: String,
    val category: String,
    val createdAtEpochMs: Long,
)

@Serializable
data class BackupCollection(
    val id: String,
    val title: String,
    val description: String? = null,
    val ruleJson: String? = null,
    val isSmart: Boolean = false,
    val createdAtEpochMs: Long,
)
