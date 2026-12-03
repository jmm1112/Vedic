package com.vedic.app.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.data.notes.BookmarkDetailModel
import com.vedic.app.data.notes.CollectionModel
import com.vedic.app.data.notes.HighlightDetailModel
import com.vedic.app.data.notes.KnowledgeGraphData
import com.vedic.app.data.notes.NoteModel
import com.vedic.app.data.notes.NoteVersionModel
import com.vedic.app.data.notes.NotebookModel
import com.vedic.app.data.notes.NotesBackupSerializer
import com.vedic.app.data.notes.NotesRepository
import com.vedic.app.data.notes.TagModel
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NotesTabSection(val label: String) {
    NOTES("Notes"),
    BOOKMARKS("Bookmarks"),
    HIGHLIGHTS("Highlights"),
    NOTEBOOKS("Notebooks"),
    GRAPH("Graph"),
    TRASH("Trash"),
}

data class NotesHomeUiState(
    val isLoading: Boolean = true,
    val activeSection: NotesTabSection = NotesTabSection.NOTES,
    val searchQuery: String = "",
    val selectedTag: String? = null,
    val selectedNotebookId: String? = null,
    val notes: List<NoteModel> = emptyList(),
    val trashNotes: List<NoteModel> = emptyList(),
    val notebooks: List<NotebookModel> = emptyList(),
    val tags: List<TagModel> = emptyList(),
    val collections: List<CollectionModel> = emptyList(),
    val bookmarks: List<BookmarkDetailModel> = emptyList(),
    val highlights: List<HighlightDetailModel> = emptyList(),
    val knowledgeGraph: KnowledgeGraphData = KnowledgeGraphData(emptyList(), emptyList()),
    val statusBanner: String? = null,
)

@HiltViewModel
@OptIn(FlowPreview::class)
class NotesViewModel @Inject constructor(
    private val notesRepository: NotesRepository,
) : ViewModel() {

    private val sectionFlow = MutableStateFlow(NotesTabSection.NOTES)
    private val queryFlow = MutableStateFlow("")
    private val selectedTagFlow = MutableStateFlow<String?>(null)
    private val selectedNotebookFlow = MutableStateFlow<String?>(null)
    private val statusFlow = MutableStateFlow<String?>(null)

    private val coreCollectionsFlow = combine(
        notesRepository.observeActiveNotes(),
        notesRepository.observeTrashNotes(),
        notesRepository.observeNotebooks(),
        notesRepository.observeTags(),
        notesRepository.observeCollections(),
    ) { active, trash, notebooks, tags, collections ->
        CoreCollections(active, trash, notebooks, tags, collections)
    }

    private val secondaryCollectionsFlow = combine(
        notesRepository.observeBookmarks(),
        notesRepository.observeHighlights(),
        notesRepository.observeKnowledgeGraph(),
    ) { bookmarks, highlights, graph ->
        Triple(bookmarks, highlights, graph)
    }

    val uiState: StateFlow<NotesHomeUiState> = combine(
        coreCollectionsFlow,
        secondaryCollectionsFlow,
        sectionFlow,
        queryFlow,
        selectedTagFlow,
        selectedNotebookFlow,
        statusFlow,
    ) { values ->
        val core = values[0] as CoreCollections
        @Suppress("UNCHECKED_CAST")
        val secondary = values[1] as Triple<List<BookmarkDetailModel>, List<HighlightDetailModel>, KnowledgeGraphData>
        val section = values[2] as NotesTabSection
        val query = (values[3] as String).trim()
        val selectedTag = values[4] as String?
        val selectedNotebook = values[5] as String?
        val banner = values[6] as String?

        val filteredNotes = core.activeNotes.filter { note ->
            (selectedTag == null || note.tags.any { it.name == selectedTag }) &&
                (selectedNotebook == null || note.notebookId == selectedNotebook) &&
                (
                    query.isEmpty() ||
                        note.title.contains(query, ignoreCase = true) ||
                        note.markdownBody.contains(query, ignoreCase = true)
                    )
        }

        NotesHomeUiState(
            isLoading = false,
            activeSection = section,
            searchQuery = query,
            selectedTag = selectedTag,
            selectedNotebookId = selectedNotebook,
            notes = filteredNotes,
            trashNotes = core.trashNotes,
            notebooks = core.notebooks,
            tags = core.tags,
            collections = core.collections,
            bookmarks = secondary.first,
            highlights = secondary.second,
            knowledgeGraph = secondary.third,
            statusBanner = banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesHomeUiState(),
    )

    fun selectSection(section: NotesTabSection) {
        sectionFlow.value = section
    }

    fun setSearchQuery(q: String) {
        queryFlow.value = q
    }

    fun selectTag(tagName: String?) {
        selectedTagFlow.value = if (selectedTagFlow.value == tagName) null else tagName
    }

    fun selectNotebook(notebookId: String?) {
        selectedNotebookFlow.value = if (selectedNotebookFlow.value == notebookId) null else notebookId
    }

    fun clearStatusBanner() {
        statusFlow.value = null
    }

    fun togglePin(noteId: String) {
        viewModelScope.launch { notesRepository.togglePin(noteId) }
    }

    fun moveToTrash(noteId: String) {
        viewModelScope.launch {
            notesRepository.moveToTrash(noteId)
            statusFlow.value = "Moved note to Trash"
        }
    }

    fun restoreFromTrash(noteId: String) {
        viewModelScope.launch {
            notesRepository.restoreFromTrash(noteId)
            statusFlow.value = "Restored note"
        }
    }

    fun deletePermanently(noteId: String) {
        viewModelScope.launch {
            notesRepository.deletePermanently(noteId)
            statusFlow.value = "Deleted permanently"
        }
    }

    fun createNotebook(title: String, parentId: String? = null) {
        viewModelScope.launch {
            notesRepository.createNotebook(title, parentId)
            statusFlow.value = "Created notebook \"$title\""
        }
    }

    fun deleteBookmark(bookmarkId: String) {
        viewModelScope.launch { notesRepository.deleteBookmark(bookmarkId) }
    }

    fun deleteHighlight(highlightId: String) {
        viewModelScope.launch { notesRepository.deleteHighlight(highlightId) }
    }

    suspend fun exportJsonBytes(): ByteArray =
        NotesBackupSerializer.encodeJson(notesRepository.exportPayload()).toByteArray(Charsets.UTF_8)

    suspend fun exportMarkdownZipBytes(): ByteArray =
        NotesBackupSerializer.encodeMarkdownZip(notesRepository.exportPayload())

    suspend fun exportHtmlBytes(): ByteArray =
        NotesBackupSerializer.encodeHtml(notesRepository.exportPayload()).toByteArray(Charsets.UTF_8)

    suspend fun exportEncryptedVaultBytes(passphrase: CharArray): ByteArray =
        notesRepository.exportEncryptedBackup(passphrase)

    fun importBackupBytes(
        bytes: ByteArray,
        passphrase: CharArray?,
        sandboxDir: File,
    ) {
        viewModelScope.launch {
            runCatching {
                if (passphrase != null && passphrase.isNotEmpty()) {
                    notesRepository.importEncryptedBackup(bytes, passphrase, sandboxDir)
                } else {
                    val text = bytes.toString(Charsets.UTF_8)
                    val payload = NotesBackupSerializer.decodeJson(text)
                    notesRepository.importPayload(payload)
                }
            }.onSuccess {
                statusFlow.value = "Backup imported safely into Vedic Notes"
            }.onFailure { err ->
                statusFlow.value = "Import rejected: ${err.message ?: "Invalid or corrupt archive"}"
            }
        }
    }

    private data class CoreCollections(
        val activeNotes: List<NoteModel>,
        val trashNotes: List<NoteModel>,
        val notebooks: List<NotebookModel>,
        val tags: List<TagModel>,
        val collections: List<CollectionModel>,
    )
}

data class NoteEditorUiState(
    val isLoading: Boolean = true,
    val noteId: String? = null,
    val title: String = "",
    val tldrSummary: String = "",
    val markdownBody: String = "",
    val isPinned: Boolean = false,
    val notebookId: String? = null,
    val notebooks: List<NotebookModel> = emptyList(),
    val linkedAnchors: List<com.vedic.app.data.notes.AnchorDetailModel> = emptyList(),
    val linkedNotes: List<NoteModel> = emptyList(),
    val backlinkNotes: List<NoteModel> = emptyList(),
    val versions: List<NoteVersionModel> = emptyList(),
    val lastSavedStatus: String = "Synced locally",
)

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class NoteEditorViewModel @Inject constructor(
    private val notesRepository: NotesRepository,
) : ViewModel() {

    private val noteIdFlow = MutableStateFlow<String?>(null)
    private val titleFlow = MutableStateFlow("")
    private val tldrFlow = MutableStateFlow("")
    private val bodyFlow = MutableStateFlow("")
    private val pinnedFlow = MutableStateFlow(false)
    private val notebookIdFlow = MutableStateFlow<String?>(null)
    private val saveStatusFlow = MutableStateFlow("Synced locally")
    private var loadedForKey: String? = null

    val uiState: StateFlow<NoteEditorUiState> = combine(
        noteIdFlow.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else notesRepository.observeNoteVersions(id)
        },
        notesRepository.observeNotebooks(),
        notesRepository.observeActiveNotes(),
        combine(noteIdFlow, titleFlow, tldrFlow, bodyFlow) { id, t, s, b -> DraftTuple(id, t, s, b) },
        combine(pinnedFlow, notebookIdFlow, saveStatusFlow) { p, nb, st -> Triple(p, nb, st) },
    ) { versions, notebooks, allNotes, draft, flags ->
        val currentNote = draft.id?.let { id -> allNotes.firstOrNull { it.id == id } }
        val outgoing = currentNote?.outgoingNoteIds.orEmpty().mapNotNull { oid ->
            allNotes.firstOrNull { it.id == oid }
        }
        val incoming = currentNote?.incomingBacklinkNoteIds.orEmpty().mapNotNull { iid ->
            allNotes.firstOrNull { it.id == iid }
        }
        NoteEditorUiState(
            isLoading = false,
            noteId = draft.id,
            title = draft.title,
            tldrSummary = draft.tldr,
            markdownBody = draft.body,
            isPinned = flags.first,
            notebookId = flags.second,
            notebooks = notebooks,
            linkedAnchors = currentNote?.linkedAnchors.orEmpty(),
            linkedNotes = outgoing,
            backlinkNotes = incoming,
            versions = versions,
            lastSavedStatus = flags.third,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NoteEditorUiState(),
    )

    fun loadOrInitialize(noteId: String?, initialPassageUrn: String?) {
        val key = "${noteId ?: "new"}:${initialPassageUrn ?: ""}"
        if (loadedForKey == key) return
        loadedForKey = key

        viewModelScope.launch {
            if (noteId != null) {
                val loaded = notesRepository.getNoteById(noteId)
                if (loaded != null) {
                    noteIdFlow.value = loaded.id
                    titleFlow.value = loaded.title
                    tldrFlow.value = loaded.aiAssistedSummary.orEmpty()
                    bodyFlow.value = loaded.markdownBody
                    pinnedFlow.value = loaded.isPinned
                    notebookIdFlow.value = loaded.notebookId
                }
            } else if (!initialPassageUrn.isNullOrBlank()) {
                val createdId = notesRepository.createOrGetNoteForPassage(initialPassageUrn, "")
                val loaded = notesRepository.getNoteById(createdId)
                noteIdFlow.value = createdId
                titleFlow.value = loaded?.title ?: "Reflection on $initialPassageUrn"
                tldrFlow.value = loaded?.aiAssistedSummary.orEmpty()
                bodyFlow.value = loaded?.markdownBody ?: "Ref: $initialPassageUrn\n\n"
                pinnedFlow.value = false
                notebookIdFlow.value = loaded?.notebookId
            } else {
                noteIdFlow.value = null
                titleFlow.value = ""
                tldrFlow.value = ""
                bodyFlow.value = ""
                pinnedFlow.value = false
                notebookIdFlow.value = null
            }
        }
    }

    fun updateTitle(title: String) {
        titleFlow.value = title
        autosave()
    }

    fun updateTldr(summary: String) {
        tldrFlow.value = summary
        autosave()
    }

    fun updateBody(body: String) {
        bodyFlow.value = body
        autosave()
    }

    fun togglePinned() {
        pinnedFlow.value = !pinnedFlow.value
        saveNow(snapshotVersion = false)
    }

    fun selectNotebook(notebookId: String?) {
        notebookIdFlow.value = notebookId
        saveNow(snapshotVersion = false)
    }

    fun saveVersionSnapshot() = saveNow(snapshotVersion = true)

    fun restoreVersion(version: NoteVersionModel) {
        val id = noteIdFlow.value ?: return
        viewModelScope.launch {
            notesRepository.restoreNoteVersion(id, version)
            titleFlow.value = version.title
            bodyFlow.value = version.markdownBody
            saveStatusFlow.value = "Restored snapshot"
        }
    }

    private fun autosave() {
        saveNow(snapshotVersion = false)
    }

    private fun saveNow(snapshotVersion: Boolean) {
        viewModelScope.launch {
            val savedId = notesRepository.saveNote(
                noteId = noteIdFlow.value,
                title = titleFlow.value,
                markdownBody = bodyFlow.value,
                aiAssistedSummary = tldrFlow.value,
                notebookId = notebookIdFlow.value,
                isPinned = pinnedFlow.value,
                saveVersionSnapshot = snapshotVersion,
            )
            if (noteIdFlow.value == null) {
                noteIdFlow.value = savedId
            }
            saveStatusFlow.value = if (snapshotVersion) "Snapshot saved" else "Saved"
        }
    }

    private data class DraftTuple(
        val id: String?,
        val title: String,
        val tldr: String,
        val body: String,
    )
}
