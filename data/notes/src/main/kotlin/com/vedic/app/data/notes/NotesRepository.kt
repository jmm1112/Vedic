package com.vedic.app.data.notes

import com.vedic.app.core.model.HighlightStyle
import java.io.File
import kotlinx.coroutines.flow.Flow

interface NotesRepository {

    fun observeActiveNotes(): Flow<List<NoteModel>>

    fun observeTrashNotes(): Flow<List<NoteModel>>

    fun observeArchivedNotes(): Flow<List<NoteModel>>

    fun observeNotebooks(): Flow<List<NotebookModel>>

    fun observeTags(): Flow<List<TagModel>>

    fun observeCollections(): Flow<List<CollectionModel>>

    fun observeHighlights(): Flow<List<HighlightDetailModel>>

    fun observeBookmarks(): Flow<List<BookmarkDetailModel>>

    fun observeNoteVersions(noteId: String): Flow<List<NoteVersionModel>>

    fun observeKnowledgeGraph(): Flow<KnowledgeGraphData>

    suspend fun getNoteById(noteId: String): NoteModel?

    suspend fun searchNotes(query: String): List<NoteModel>

    suspend fun createOrGetNoteForPassage(passageUrn: String, versePreview: String): String

    suspend fun saveNote(
        noteId: String?,
        title: String,
        markdownBody: String,
        aiAssistedSummary: String? = null,
        notebookId: String? = null,
        tags: List<String> = emptyList(),
        isPinned: Boolean = false,
        saveVersionSnapshot: Boolean = false,
        changeOrigin: String = "USER",
        colorToken: String? = null,
    ): String

    suspend fun restoreNoteVersion(noteId: String, version: NoteVersionModel)

    suspend fun togglePin(noteId: String)

    suspend fun toggleArchive(noteId: String)

    suspend fun updateNoteColor(noteId: String, colorToken: String)

    suspend fun toggleChecklistLine(noteId: String, lineIndex: Int)

    suspend fun duplicateNote(noteId: String): String?

    suspend fun createQuickChecklistNote(): String

    suspend fun appendToNote(
        noteId: String,
        markdownToAppend: String,
        changeOrigin: String = "AI_ASSISTED",
    )

    suspend fun moveToTrash(noteId: String)

    suspend fun restoreFromTrash(noteId: String)

    suspend fun deletePermanently(noteId: String)

    suspend fun createNotebook(title: String, parentFolderId: String? = null, colorToken: String = "indigo"): String

    suspend fun createCollection(title: String, description: String?, isSmart: Boolean, ruleJson: String?): String

    suspend fun createHighlight(
        scriptureId: String,
        editionId: String,
        sectionId: String,
        passageUrn: String,
        targetField: String,
        fullText: String,
        startOffset: Int,
        endOffset: Int,
        contentChecksum: String,
        colorToken: String,
        style: HighlightStyle,
    ): String

    suspend fun deleteHighlight(highlightId: String)

    suspend fun deleteBookmark(bookmarkId: String)

    suspend fun reconcileAnchorsForUpdatedPassage(
        editionId: String,
        passageUrn: String,
        updatedText: String,
        updatedVersion: String,
        updatedChecksum: String,
    ): Int

    suspend fun exportPayload(): VedicBackupPayload

    suspend fun exportEncryptedBackup(passphrase: CharArray): ByteArray

    suspend fun verifyEncryptedBackup(
        encryptedBytes: ByteArray,
        passphrase: CharArray,
        sandboxRoot: File,
    ): BackupVerificationSummary

    suspend fun importPayload(payload: VedicBackupPayload)

    suspend fun importEncryptedBackup(
        encryptedBytes: ByteArray,
        passphrase: CharArray,
        sandboxRoot: File,
    )
}
