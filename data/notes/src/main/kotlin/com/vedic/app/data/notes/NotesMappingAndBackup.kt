package com.vedic.app.data.notes

import com.vedic.app.core.database.user.AnnotationAnchorEntity
import com.vedic.app.core.database.user.BookmarkEntity
import com.vedic.app.core.database.user.CollectionEntity
import com.vedic.app.core.database.user.HighlightEntity
import com.vedic.app.core.database.user.NoteAnchorCrossRef
import com.vedic.app.core.database.user.NoteEntity
import com.vedic.app.core.database.user.NoteLinkEntity
import com.vedic.app.core.database.user.NoteTagCrossRef
import com.vedic.app.core.database.user.NotebookEntity
import com.vedic.app.core.database.user.TagEntity
import com.vedic.app.core.database.user.UserKnowledgeDao
import com.vedic.app.core.model.AnchorStatus
import com.vedic.app.core.model.AnnotationTargetKind
import kotlinx.coroutines.flow.first

internal data class NoteMetaBundle(
    val tagsById: Map<String, TagEntity>,
    val tagIdsByNote: Map<String, List<String>>,
    val anchorsById: Map<String, AnnotationAnchorEntity>,
    val anchorIdsByNote: Map<String, List<String>>,
    val outgoingBySource: Map<String, List<String>>,
    val incomingByTarget: Map<String, List<String>>,
)

internal fun NoteEntity.toModel(bundle: NoteMetaBundle): NoteModel = NoteModel(
    id = id,
    notebookId = notebookId,
    title = title,
    markdownBody = markdownBody,
    aiAssistedSummary = aiAssistedSummary,
    isPinned = isPinned,
    isArchived = isArchived,
    deletedAtEpochMs = deletedAtEpochMs,
    createdAtEpochMs = createdAtEpochMs,
    updatedAtEpochMs = updatedAtEpochMs,
    tags = bundle.tagIdsByNote[id].orEmpty()
        .mapNotNull { bundle.tagsById[it] }
        .map { TagModel(it.id, it.name, it.colorToken) },
    linkedAnchors = bundle.anchorIdsByNote[id].orEmpty()
        .mapNotNull { bundle.anchorsById[it]?.toModel() },
    outgoingNoteIds = bundle.outgoingBySource[id].orEmpty(),
    incomingBacklinkNoteIds = bundle.incomingByTarget[id].orEmpty(),
    colorToken = colorToken,
)

internal fun AnnotationAnchorEntity.toModel(): AnchorDetailModel = AnchorDetailModel(
    id = id,
    targetKind = runCatching { AnnotationTargetKind.valueOf(targetKind) }.getOrDefault(AnnotationTargetKind.VERSE),
    scriptureId = scriptureId,
    editionId = editionId,
    sectionId = sectionId,
    passageUrn = passageUrn,
    languageCode = languageCode,
    scriptCode = scriptCode,
    targetField = targetField,
    startOffset = startOffset,
    endOffset = endOffset,
    exactQuote = exactQuote,
    prefixContext = prefixContext,
    suffixContext = suffixContext,
    contentVersion = contentVersion,
    contentChecksum = contentChecksum,
    status = runCatching { AnchorStatus.valueOf(anchorStatus) }.getOrDefault(AnchorStatus.VALID),
    createdAtEpochMs = createdAtEpochMs,
)

internal object NotesBackupDelegate {

    suspend fun exportPayload(userDao: UserKnowledgeDao): VedicBackupPayload {
        val notebooks = userDao.observeActiveNotebooks().first()
        val notes = userDao.observeActiveNotes().first() +
            userDao.observeArchivedNotes().first() +
            userDao.observeTrashNotes().first()
        val tags = userDao.observeAllTags().first()
        val noteTags = userDao.observeAllNoteTagCrossRefs().first()
        val anchors = userDao.observeAllAnchors().first()
        val noteAnchors = userDao.observeAllNoteAnchors().first()
        val noteLinks = userDao.observeAllNoteLinks().first()
        val highlights = userDao.observeAllHighlights().first()
        val bookmarks = userDao.observeAllBookmarks().first()
        val collections = userDao.observeCollections().first()

        return VedicBackupPayload(
            exportedAtEpochMs = System.currentTimeMillis(),
            notebooks = notebooks.map {
                BackupNotebook(it.id, it.parentFolderId, it.title, it.colorToken, it.isArchived, it.deletedAtEpochMs, it.createdAtEpochMs, it.updatedAtEpochMs)
            },
            notes = notes.map {
                BackupNote(it.id, it.notebookId, it.title, it.markdownBody, it.aiAssistedSummary, it.isPinned, it.isArchived, it.deletedAtEpochMs, it.createdAtEpochMs, it.updatedAtEpochMs, it.colorToken)
            },
            tags = tags.map { BackupTag(it.id, it.name, it.colorToken) },
            noteTags = noteTags.map { BackupNoteTag(it.noteId, it.tagId) },
            anchors = anchors.map {
                BackupAnchor(
                    it.id, it.targetKind, it.scriptureId, it.editionId, it.sectionId, it.passageUrn,
                    it.endPassageUrn, it.lineNumber, it.languageCode, it.scriptCode, it.translationId,
                    it.translatorId, it.commentaryId, it.targetField, it.startOffset, it.endOffset,
                    it.exactQuote, it.prefixContext, it.suffixContext, it.contentVersion,
                    it.contentChecksum, it.anchorStatus, it.createdAtEpochMs,
                )
            },
            noteAnchors = noteAnchors.map { BackupNoteAnchor(it.noteId, it.anchorId) },
            noteLinks = noteLinks.map { BackupNoteLink(it.sourceNoteId, it.targetNoteId) },
            highlights = highlights.map { BackupHighlight(it.id, it.anchorId, it.colorToken, it.style, it.createdAtEpochMs, it.updatedAtEpochMs) },
            bookmarks = bookmarks.map { BackupBookmark(it.id, it.anchorId, it.title, it.category, it.createdAtEpochMs) },
            collections = collections.map { BackupCollection(it.id, it.title, it.description, it.ruleJson, it.isSmart, it.createdAtEpochMs) },
        )
    }

    suspend fun importPayload(userDao: UserKnowledgeDao, payload: VedicBackupPayload) {
        payload.notebooks.forEach {
            userDao.upsertNotebook(NotebookEntity(it.id, it.parentFolderId, it.title, it.colorToken, it.isArchived, it.deletedAtEpochMs, it.createdAtEpochMs, it.updatedAtEpochMs))
        }
        payload.tags.forEach {
            userDao.upsertTag(TagEntity(it.id, it.name, it.colorToken))
        }
        payload.anchors.forEach {
            userDao.insertAnchor(
                AnnotationAnchorEntity(
                    it.id, it.targetKind, it.scriptureId, it.editionId, it.sectionId, it.passageUrn,
                    it.endPassageUrn, it.lineNumber, it.languageCode, it.scriptCode, it.translationId,
                    it.translatorId, it.commentaryId, it.targetField, it.startOffset, it.endOffset,
                    it.exactQuote, it.prefixContext, it.suffixContext, it.contentVersion,
                    it.contentChecksum, it.anchorStatus, it.createdAtEpochMs,
                ),
            )
        }
        payload.notes.forEach {
            userDao.upsertNote(
                NoteEntity(
                    it.id, it.notebookId, it.title, it.markdownBody, it.aiAssistedSummary,
                    it.isPinned, it.isArchived, it.deletedAtEpochMs, it.createdAtEpochMs, it.updatedAtEpochMs,
                    it.colorToken,
                ),
            )
        }
        payload.noteTags.forEach { userDao.linkNoteToTag(NoteTagCrossRef(it.noteId, it.tagId)) }
        payload.noteAnchors.forEach { userDao.linkNoteToAnchor(NoteAnchorCrossRef(it.noteId, it.anchorId)) }
        payload.noteLinks.forEach { userDao.linkNotes(NoteLinkEntity(it.sourceNoteId, it.targetNoteId)) }
        payload.highlights.forEach { userDao.insertHighlight(HighlightEntity(it.id, it.anchorId, it.colorToken, it.style, it.createdAtEpochMs, it.updatedAtEpochMs)) }
        payload.bookmarks.forEach { userDao.insertBookmark(BookmarkEntity(it.id, it.anchorId, it.title, it.category, it.createdAtEpochMs)) }
        payload.collections.forEach { userDao.upsertCollection(CollectionEntity(it.id, it.title, it.description, it.ruleJson, it.isSmart, it.createdAtEpochMs)) }
    }
}
