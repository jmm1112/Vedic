package com.vedic.app.feature.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.data.learning.LearningRepository
import com.vedic.app.data.learning.VocabularyWordModel
import com.vedic.app.data.notes.AnchorDetailModel
import com.vedic.app.data.notes.BookmarkDetailModel
import com.vedic.app.data.notes.CollectionModel
import com.vedic.app.data.notes.HighlightDetailModel
import com.vedic.app.data.notes.KnowledgeGraphData
import com.vedic.app.data.notes.NoteModel
import com.vedic.app.data.notes.NoteVersionModel
import com.vedic.app.data.notes.NotebookModel
import com.vedic.app.data.notes.NotesRepository
import com.vedic.app.data.notes.TagModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class NotesTabSection(val label: String) {
    NOTES("All Notes"),
    FAVORITES("Pinned"),
    BOOKMARKS("Bookmarks"),
    HIGHLIGHTS("Highlights"),
    SAVED_WORDS("Saved Words"),
    REFERENCES("Scripture Refs"),
    NOTEBOOKS("Notebooks"),
    COLLECTIONS("Collections"),
    AI_ASSISTED("AI-Assisted"),
    RECENT("Recent"),
    ARCHIVED("Archived"),
    GRAPH("Graph"),
    TRASH("Trash"),
}

data class NotesHomeUiState(
    val isLoading: Boolean = true,
    val activeSection: NotesTabSection = NotesTabSection.NOTES,
    val searchQuery: String = "",
    val selectedTag: String? = null,
    val selectedNotebookId: String? = null,
    val colorFilterToken: String? = null,
    val isGridView: Boolean = true,
    val selectedNoteIds: Set<String> = emptySet(),
    val notes: List<NoteModel> = emptyList(),
    val allActiveCount: Int = 0,
    val archivedNotes: List<NoteModel> = emptyList(),
    val trashNotes: List<NoteModel> = emptyList(),
    val notebooks: List<NotebookModel> = emptyList(),
    val tags: List<TagModel> = emptyList(),
    val collections: List<CollectionModel> = emptyList(),
    val bookmarks: List<BookmarkDetailModel> = emptyList(),
    val highlights: List<HighlightDetailModel> = emptyList(),
    val savedWords: List<VocabularyWordModel> = emptyList(),
    val scriptureReferences: List<AnchorDetailModel> = emptyList(),
    val knowledgeGraph: KnowledgeGraphData = KnowledgeGraphData(emptyList(), emptyList()),
    val statusBanner: String? = null,
) {
    val favoriteNotes: List<NoteModel> get() = notes.filter { it.isPinned }
    val pinnedNotes: List<NoteModel> get() = notes.filter { it.isPinned }
    val otherNotes: List<NoteModel> get() = notes.filter { !it.isPinned }
    val aiAssistedNotes: List<NoteModel> get() = notes.filter {
        !it.aiAssistedSummary.isNullOrBlank() ||
            it.tags.any { tag -> tag.name.equals("ai", ignoreCase = true) || tag.name.equals("ai-assisted", ignoreCase = true) }
    }
    val recentNotes: List<NoteModel> get() = notes.sortedByDescending { it.updatedAtEpochMs }.take(20)
    val isSelectionMode: Boolean get() = selectedNoteIds.isNotEmpty()
    val hasActiveFilters: Boolean get() = selectedTag != null || selectedNotebookId != null || colorFilterToken != null
}

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val notesRepository: NotesRepository,
    private val learningRepository: LearningRepository,
) : ViewModel() {

    private val sectionFlow = MutableStateFlow(NotesTabSection.NOTES)
    private val queryFlow = MutableStateFlow("")
    private val selectedTagFlow = MutableStateFlow<String?>(null)
    private val selectedNotebookFlow = MutableStateFlow<String?>(null)
    private val colorFilterFlow = MutableStateFlow<String?>(null)
    private val isGridViewFlow = MutableStateFlow(true)
    private val selectedNoteIdsFlow = MutableStateFlow<Set<String>>(emptySet())
    private val statusFlow = MutableStateFlow<String?>(null)

    private val coreCollectionsFlow = combine(
        notesRepository.observeActiveNotes(),
        notesRepository.observeArchivedNotes(),
        notesRepository.observeTrashNotes(),
        notesRepository.observeNotebooks(),
        notesRepository.observeTags(),
    ) { active, archived, trash, notebooks, tags ->
        CoreCollections(active, archived, trash, notebooks, tags)
    }

    private val secondaryCollectionsFlow = combine(
        notesRepository.observeCollections(),
        notesRepository.observeBookmarks(),
        notesRepository.observeHighlights(),
        notesRepository.observeKnowledgeGraph(),
        learningRepository.observeVocabulary(),
    ) { collections, bookmarks, highlights, graph, words ->
        SecondaryCollections(collections, bookmarks, highlights, graph, words)
    }

    private val filterControlsFlow = combine(
        sectionFlow,
        queryFlow,
        selectedTagFlow,
        selectedNotebookFlow,
        colorFilterFlow,
    ) { section, query, tag, notebook, color ->
        FilterControls(section, query, tag, notebook, color)
    }

    private val viewControlsFlow = combine(
        isGridViewFlow,
        selectedNoteIdsFlow,
        statusFlow,
    ) { isGrid, selectedIds, banner ->
        ViewControls(isGrid, selectedIds, banner)
    }

    val uiState: StateFlow<NotesHomeUiState> = combine(
        coreCollectionsFlow,
        secondaryCollectionsFlow,
        filterControlsFlow,
        viewControlsFlow,
    ) { core, secondary, filters, view ->
        val query = filters.query.trim()
        val activeIds = core.activeNotes.map { it.id }.toSet()
        val prunedSelection = view.selectedNoteIds.intersect(activeIds)

        val filteredNotes = core.activeNotes.filter { note ->
            (filters.selectedTag == null || note.tags.any { it.name == filters.selectedTag }) &&
                (filters.selectedNotebookId == null || note.notebookId == filters.selectedNotebookId) &&
                (filters.colorFilterToken == null || note.colorToken.equals(filters.colorFilterToken, ignoreCase = true)) &&
                (
                    query.isEmpty() ||
                        note.title.contains(query, ignoreCase = true) ||
                        note.markdownBody.contains(query, ignoreCase = true) ||
                        note.tags.any { it.name.contains(query, ignoreCase = true) } ||
                        note.linkedAnchors.any { it.passageUrn.contains(query, ignoreCase = true) }
                    )
        }

        val allRefs = (
            core.activeNotes.flatMap { it.linkedAnchors } +
                secondary.bookmarks.map { it.anchor } +
                secondary.highlights.map { it.anchor }
            ).distinctBy { it.passageUrn }
            .filter { anc ->
                query.isEmpty() ||
                    anc.passageUrn.contains(query, ignoreCase = true) ||
                    anc.exactQuote.contains(query, ignoreCase = true) ||
                    anc.scriptureId.contains(query, ignoreCase = true)
            }

        NotesHomeUiState(
            isLoading = false,
            activeSection = filters.section,
            searchQuery = filters.query,
            selectedTag = filters.selectedTag,
            selectedNotebookId = filters.selectedNotebookId,
            colorFilterToken = filters.colorFilterToken,
            isGridView = view.isGridView,
            selectedNoteIds = prunedSelection,
            notes = filteredNotes,
            allActiveCount = core.activeNotes.size,
            archivedNotes = core.archivedNotes,
            trashNotes = core.trashNotes,
            notebooks = core.notebooks,
            tags = core.tags,
            collections = secondary.collections,
            bookmarks = secondary.bookmarks,
            highlights = secondary.highlights,
            savedWords = secondary.savedWords.filter { w ->
                query.isEmpty() ||
                    w.wordDeva.contains(query, ignoreCase = true) ||
                    w.iast.contains(query, ignoreCase = true) ||
                    w.meaningEn.contains(query, ignoreCase = true)
            },
            scriptureReferences = allRefs,
            knowledgeGraph = secondary.graph,
            statusBanner = view.statusBanner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotesHomeUiState(),
    )

    fun selectSection(section: NotesTabSection) {
        sectionFlow.value = section
        selectedNoteIdsFlow.value = emptySet()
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

    fun selectColorFilter(colorToken: String?) {
        colorFilterFlow.value = if (colorFilterFlow.value == colorToken || colorToken == KeepNoteColor.DEFAULT.token) {
            null
        } else {
            colorToken
        }
    }

    fun clearAllFilters() {
        selectedTagFlow.value = null
        selectedNotebookFlow.value = null
        colorFilterFlow.value = null
        queryFlow.value = ""
    }

    fun toggleViewLayout() {
        isGridViewFlow.value = !isGridViewFlow.value
    }

    fun toggleNoteSelection(noteId: String) {
        val current = selectedNoteIdsFlow.value
        selectedNoteIdsFlow.value = if (noteId in current) current - noteId else current + noteId
    }

    fun clearSelection() {
        selectedNoteIdsFlow.value = emptySet()
    }

    fun batchPinSelected() {
        val ids = selectedNoteIdsFlow.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            ids.forEach { notesRepository.togglePin(it) }
            selectedNoteIdsFlow.value = emptySet()
            statusFlow.value = "Updated pin on ${ids.size} note${if (ids.size == 1) "" else "s"}"
        }
    }

    fun batchSetColorSelected(colorToken: String) {
        val ids = selectedNoteIdsFlow.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            ids.forEach { notesRepository.updateNoteColor(it, colorToken) }
            selectedNoteIdsFlow.value = emptySet()
            statusFlow.value = "Updated colour on ${ids.size} note${if (ids.size == 1) "" else "s"}"
        }
    }

    fun batchArchiveSelected() {
        val ids = selectedNoteIdsFlow.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            ids.forEach { notesRepository.toggleArchive(it) }
            selectedNoteIdsFlow.value = emptySet()
            statusFlow.value = "Archived ${ids.size} note${if (ids.size == 1) "" else "s"}"
        }
    }

    fun batchMoveToTrashSelected() {
        val ids = selectedNoteIdsFlow.value.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            ids.forEach { notesRepository.moveToTrash(it) }
            selectedNoteIdsFlow.value = emptySet()
            statusFlow.value = "Moved ${ids.size} note${if (ids.size == 1) "" else "s"} to Trash"
        }
    }

    fun setNoteColor(noteId: String, colorToken: String) {
        viewModelScope.launch {
            notesRepository.updateNoteColor(noteId, colorToken)
        }
    }

    fun toggleCardChecklistItem(noteId: String, lineIndex: Int) {
        viewModelScope.launch {
            notesRepository.toggleChecklistLine(noteId, lineIndex)
        }
    }

    fun duplicateNote(noteId: String) {
        viewModelScope.launch {
            val copyId = notesRepository.duplicateNote(noteId)
            if (copyId != null) {
                statusFlow.value = "Created a copy of the note"
            }
        }
    }

    fun createQuickChecklistNote(onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val id = notesRepository.createQuickChecklistNote()
            onCreated(id)
        }
    }

    fun clearStatusBanner() {
        statusFlow.value = null
    }

    fun togglePin(noteId: String) {
        viewModelScope.launch { notesRepository.togglePin(noteId) }
    }

    fun toggleArchive(noteId: String) {
        viewModelScope.launch {
            notesRepository.toggleArchive(noteId)
            statusFlow.value = "Updated archive status"
        }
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

    fun createCollection(title: String, description: String?) {
        viewModelScope.launch {
            notesRepository.createCollection(title, description, isSmart = false, ruleJson = null)
            statusFlow.value = "Created collection \"$title\""
        }
    }

    fun deleteBookmark(bookmarkId: String) {
        viewModelScope.launch { notesRepository.deleteBookmark(bookmarkId) }
    }

    fun deleteHighlight(highlightId: String) {
        viewModelScope.launch { notesRepository.deleteHighlight(highlightId) }
    }

    fun deleteSavedWord(wordId: String) {
        viewModelScope.launch { learningRepository.deleteVocabulary(wordId) }
    }

    private data class CoreCollections(
        val activeNotes: List<NoteModel>,
        val archivedNotes: List<NoteModel>,
        val trashNotes: List<NoteModel>,
        val notebooks: List<NotebookModel>,
        val tags: List<TagModel>,
    )

    private data class SecondaryCollections(
        val collections: List<CollectionModel>,
        val bookmarks: List<BookmarkDetailModel>,
        val highlights: List<HighlightDetailModel>,
        val graph: KnowledgeGraphData,
        val savedWords: List<VocabularyWordModel>,
    )

    private data class FilterControls(
        val section: NotesTabSection,
        val query: String,
        val selectedTag: String?,
        val selectedNotebookId: String?,
        val colorFilterToken: String?,
    )

    private data class ViewControls(
        val isGridView: Boolean,
        val selectedNoteIds: Set<String>,
        val statusBanner: String?,
    )
}

data class NoteEditorUiState(
    val isLoading: Boolean = true,
    val noteId: String? = null,
    val title: String = "",
    val tldrSummary: String = "",
    val markdownBody: String = "",
    val colorToken: String = KeepNoteColor.DEFAULT.token,
    val isChecklistMode: Boolean = false,
    val isPinned: Boolean = false,
    val isArchived: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val notebookId: String? = null,
    val notebooks: List<NotebookModel> = emptyList(),
    val tags: List<String> = emptyList(),
    val availableTags: List<TagModel> = emptyList(),
    val linkedAnchors: List<AnchorDetailModel> = emptyList(),
    val linkedNotes: List<NoteModel> = emptyList(),
    val backlinkNotes: List<NoteModel> = emptyList(),
    val versions: List<NoteVersionModel> = emptyList(),
    val updatedAtEpochMs: Long = 0L,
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
    private val colorTokenFlow = MutableStateFlow(KeepNoteColor.DEFAULT.token)
    private val checklistModeFlow = MutableStateFlow(false)
    private val pinnedFlow = MutableStateFlow(false)
    private val archivedFlow = MutableStateFlow(false)
    private val notebookIdFlow = MutableStateFlow<String?>(null)
    private val explicitTagsFlow = MutableStateFlow<List<String>>(emptyList())
    private val updatedAtFlow = MutableStateFlow(0L)
    private val saveStatusFlow = MutableStateFlow("Synced locally")
    private val undoStack = ArrayDeque<String>()
    private val redoStack = ArrayDeque<String>()
    private val undoRedoFlagsFlow = MutableStateFlow(false to false)
    private var loadedForKey: String? = null

    private val editorMetaFlow = combine(
        colorTokenFlow,
        checklistModeFlow,
        explicitTagsFlow,
        updatedAtFlow,
        notesRepository.observeTags(),
    ) { color, checklist, tags, updatedAt, availableTags ->
        EditorMeta(color, checklist, tags, updatedAt, availableTags)
    }

    val uiState: StateFlow<NoteEditorUiState> = combine(
        noteIdFlow.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else notesRepository.observeNoteVersions(id)
        },
        notesRepository.observeNotebooks(),
        notesRepository.observeActiveNotes(),
        combine(noteIdFlow, titleFlow, tldrFlow, bodyFlow) { id, t, s, b -> DraftTuple(id, t, s, b) },
        combine(
            combine(pinnedFlow, archivedFlow, notebookIdFlow, saveStatusFlow, undoRedoFlagsFlow) { p, ar, nb, st, ur ->
                EditorFlags(p, ar, nb, st, ur.first, ur.second)
            },
            editorMetaFlow,
        ) { flags, meta -> flags to meta },
    ) { versions, notebooks, allNotes, draft, (flags, meta) ->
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
            colorToken = meta.colorToken,
            isChecklistMode = meta.isChecklistMode,
            isPinned = flags.isPinned,
            isArchived = flags.isArchived,
            canUndo = flags.canUndo,
            canRedo = flags.canRedo,
            notebookId = flags.notebookId,
            notebooks = notebooks,
            tags = meta.tags,
            availableTags = meta.availableTags,
            linkedAnchors = currentNote?.linkedAnchors.orEmpty(),
            linkedNotes = outgoing,
            backlinkNotes = incoming,
            versions = versions,
            updatedAtEpochMs = meta.updatedAtEpochMs,
            lastSavedStatus = flags.saveStatus,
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
        undoStack.clear()
        redoStack.clear()
        syncUndoRedoFlags()

        viewModelScope.launch {
            if (noteId != null) {
                val loaded = notesRepository.getNoteById(noteId)
                if (loaded != null) {
                    noteIdFlow.value = loaded.id
                    titleFlow.value = if (loaded.title == "Untitled Note" && loaded.markdownBody.trim() == "- [ ]") {
                        ""
                    } else {
                        loaded.title
                    }
                    tldrFlow.value = loaded.aiAssistedSummary.orEmpty()
                    bodyFlow.value = loaded.markdownBody
                    colorTokenFlow.value = loaded.colorToken
                    checklistModeFlow.value = KeepChecklistCodec.isPureChecklist(loaded.markdownBody)
                    pinnedFlow.value = loaded.isPinned
                    archivedFlow.value = loaded.isArchived
                    notebookIdFlow.value = loaded.notebookId
                    explicitTagsFlow.value = loaded.tags.map { it.name }
                    updatedAtFlow.value = loaded.updatedAtEpochMs
                }
            } else if (!initialPassageUrn.isNullOrBlank()) {
                val createdId = notesRepository.createOrGetNoteForPassage(initialPassageUrn, "")
                val loaded = notesRepository.getNoteById(createdId)
                noteIdFlow.value = createdId
                titleFlow.value = loaded?.title ?: "Reflection on $initialPassageUrn"
                tldrFlow.value = loaded?.aiAssistedSummary.orEmpty()
                bodyFlow.value = loaded?.markdownBody ?: "Ref: $initialPassageUrn\n\n"
                colorTokenFlow.value = loaded?.colorToken ?: KeepNoteColor.DEFAULT.token
                checklistModeFlow.value = false
                pinnedFlow.value = false
                archivedFlow.value = false
                notebookIdFlow.value = loaded?.notebookId
                explicitTagsFlow.value = loaded?.tags?.map { it.name } ?: listOf("study")
                updatedAtFlow.value = loaded?.updatedAtEpochMs ?: System.currentTimeMillis()
            } else {
                noteIdFlow.value = null
                titleFlow.value = ""
                tldrFlow.value = ""
                bodyFlow.value = ""
                colorTokenFlow.value = KeepNoteColor.DEFAULT.token
                checklistModeFlow.value = false
                pinnedFlow.value = false
                archivedFlow.value = false
                notebookIdFlow.value = null
                explicitTagsFlow.value = emptyList()
                updatedAtFlow.value = System.currentTimeMillis()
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
        val prev = bodyFlow.value
        if (prev != body) {
            undoStack.addLast(prev)
            if (undoStack.size > 40) undoStack.removeFirst()
            redoStack.clear()
            syncUndoRedoFlags()
            bodyFlow.value = body
            autosave()
        }
    }

    fun setColorToken(token: String) {
        colorTokenFlow.value = token
        saveNow(snapshotVersion = false)
    }

    fun toggleChecklistMode() {
        val enabling = !checklistModeFlow.value
        checklistModeFlow.value = enabling
        val transformed = if (enabling) {
            KeepChecklistCodec.convertPlainBodyToChecklist(bodyFlow.value)
        } else {
            KeepChecklistCodec.stripCheckboxesToPlainText(bodyFlow.value)
        }
        updateBody(transformed)
    }

    fun updateChecklistItems(items: List<ChecklistRow>, trailingLines: List<String>) {
        val serialized = KeepChecklistCodec.serialize(items, trailingLines)
        updateBody(serialized)
    }

    fun addTag(rawTag: String) {
        val cleaned = rawTag.trim().lowercase().removePrefix("#")
        if (cleaned.isEmpty()) return
        if (cleaned !in explicitTagsFlow.value) {
            explicitTagsFlow.value = explicitTagsFlow.value + cleaned
            saveNow(snapshotVersion = false)
        }
    }

    fun removeTag(tagName: String) {
        explicitTagsFlow.value = explicitTagsFlow.value.filterNot { it.equals(tagName, ignoreCase = true) }
        saveNow(snapshotVersion = false)
    }

    fun insertMarkdownSnippet(snippet: String) {
        if (checklistModeFlow.value) {
            checklistModeFlow.value = false
        }
        updateBody(bodyFlow.value + snippet)
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val current = bodyFlow.value
        val previous = undoStack.removeLast()
        redoStack.addLast(current)
        syncUndoRedoFlags()
        bodyFlow.value = previous
        autosave()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val current = bodyFlow.value
        val next = redoStack.removeLast()
        undoStack.addLast(current)
        syncUndoRedoFlags()
        bodyFlow.value = next
        autosave()
    }

    fun togglePinned() {
        pinnedFlow.value = !pinnedFlow.value
        saveNow(snapshotVersion = false)
    }

    fun toggleArchived() {
        val id = noteIdFlow.value ?: return
        archivedFlow.value = !archivedFlow.value
        viewModelScope.launch {
            notesRepository.toggleArchive(id)
            saveStatusFlow.value = if (archivedFlow.value) "Archived" else "Unarchived"
        }
    }

    fun duplicateCurrentNote(onDuplicated: (String) -> Unit) {
        val id = noteIdFlow.value ?: return
        viewModelScope.launch {
            val copyId = notesRepository.duplicateNote(id)
            if (copyId != null) {
                saveStatusFlow.value = "Made a copy"
                onDuplicated(copyId)
            }
        }
    }

    fun moveToTrash(onDeleted: () -> Unit) {
        val id = noteIdFlow.value
        if (id == null) {
            onDeleted()
            return
        }
        viewModelScope.launch {
            notesRepository.moveToTrash(id)
            onDeleted()
        }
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
            checklistModeFlow.value = KeepChecklistCodec.isPureChecklist(version.markdownBody)
            saveStatusFlow.value = "Restored snapshot"
        }
    }

    private fun syncUndoRedoFlags() {
        undoRedoFlagsFlow.value = undoStack.isNotEmpty() to redoStack.isNotEmpty()
    }

    private fun autosave() {
        saveNow(snapshotVersion = false)
    }

    private fun saveNow(snapshotVersion: Boolean) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val savedId = notesRepository.saveNote(
                noteId = noteIdFlow.value,
                title = titleFlow.value,
                markdownBody = bodyFlow.value,
                aiAssistedSummary = tldrFlow.value,
                notebookId = notebookIdFlow.value,
                tags = explicitTagsFlow.value,
                isPinned = pinnedFlow.value,
                saveVersionSnapshot = snapshotVersion,
                colorToken = colorTokenFlow.value,
            )
            if (noteIdFlow.value == null) {
                noteIdFlow.value = savedId
            }
            updatedAtFlow.value = now
            saveStatusFlow.value = if (snapshotVersion) "Snapshot saved" else "Saved"
        }
    }

    private data class DraftTuple(
        val id: String?,
        val title: String,
        val tldr: String,
        val body: String,
    )

    private data class EditorFlags(
        val isPinned: Boolean,
        val isArchived: Boolean,
        val notebookId: String?,
        val saveStatus: String,
        val canUndo: Boolean,
        val canRedo: Boolean,
    )

    private data class EditorMeta(
        val colorToken: String,
        val isChecklistMode: Boolean,
        val tags: List<String>,
        val updatedAtEpochMs: Long,
        val availableTags: List<TagModel>,
    )
}
