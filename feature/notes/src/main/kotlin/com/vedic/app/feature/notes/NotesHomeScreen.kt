package com.vedic.app.feature.notes

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.model.AnchorStatus
import com.vedic.app.core.model.PassageUrnResolver
import com.vedic.app.core.ui.VedicEmptyState
import com.vedic.app.core.ui.VedicLoadingState
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.core.ui.VedicTopBarActions
import com.vedic.app.data.notes.NoteModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NotesHomeRouteScreen(
    onOpenNoteEditor: (noteId: String?) -> Unit,
    onOpenVerseInReader: (scriptureId: String, passageUrn: String) -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onAskAiWithNote: ((prompt: String, modeName: String?, noteId: String, focusUrn: String?) -> Unit)? = null,
    modifier: Modifier = Modifier,
    viewModel: NotesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    var showCreateNotebookDialog by remember { mutableStateOf(false) }
    var showCreateCollectionDialog by remember { mutableStateOf(false) }
    var aiTargetNote by remember { mutableStateOf<NoteModel?>(null) }
    var colorPickerTargetNote by remember { mutableStateOf<NoteModel?>(null) }
    var showBatchColorPicker by remember { mutableStateOf(false) }
    var showColorFilterPicker by remember { mutableStateOf(false) }

    BackHandler(enabled = uiState.isSelectionMode) {
        viewModel.clearSelection()
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            if (uiState.isSelectionMode) {
                TopAppBar(
                    navigationIcon = {
                        IconButton(
                            onClick = viewModel::clearSelection,
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear selection")
                        }
                    },
                    title = {
                        Text(
                            text = "${uiState.selectedNoteIds.size} selected",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = viewModel::batchPinSelected,
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(Icons.Outlined.PushPin, contentDescription = "Pin or unpin selected")
                        }
                        IconButton(
                            onClick = { showBatchColorPicker = true },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(Icons.Outlined.Palette, contentDescription = "Change colour")
                        }
                        IconButton(
                            onClick = viewModel::batchArchiveSelected,
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(Icons.Outlined.Archive, contentDescription = "Archive selected")
                        }
                        IconButton(
                            onClick = viewModel::batchMoveToTrashSelected,
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Move selected to trash")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        actionIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                )
            } else {
                TopAppBar(
                    title = {
                        Text(
                            text = "Vedic Notes",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    actions = {
                        IconButton(
                            onClick = { showCreateNotebookDialog = true },
                            modifier = Modifier
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("notes_new_notebook_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CreateNewFolder,
                                contentDescription = "New Notebook",
                            )
                        }
                        VedicTopBarActions(
                            onOpenSearch = onOpenSearch,
                            onOpenSettings = onOpenSettings,
                        )
                    },
                )
            }
        },
        floatingActionButton = {
            if (!uiState.isSelectionMode && uiState.activeSection in setOf(
                    NotesTabSection.NOTES,
                    NotesTabSection.FAVORITES,
                    NotesTabSection.RECENT,
                    NotesTabSection.AI_ASSISTED,
                )
            ) {
                Row(
                    modifier = Modifier.padding(bottom = LocalVedicFloatingNavBottomPadding.current),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SmallFloatingActionButton(
                        onClick = {
                            viewModel.createQuickChecklistNote { newId ->
                                onOpenNoteEditor(newId)
                            }
                        },
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.testTag("notes_create_checklist_fab"),
                    ) {
                        Icon(Icons.Outlined.CheckBox, contentDescription = "New checklist")
                    }
                    FloatingActionButton(
                        onClick = { onOpenNoteEditor(null) },
                        modifier = Modifier.testTag("notes_create_fab"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = "Create Note")
                    }
                }
            }
        },
    ) { padding ->
        if (uiState.isLoading) {
            VedicLoadingState("Opening Vedic Notes…", Modifier.padding(padding))
            return@Scaffold
        }

        val floatingBottomPadding = LocalVedicFloatingNavBottomPadding.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 880.dp),
                contentPadding = PaddingValues(
                    start = 14.dp,
                    top = 4.dp,
                    end = 14.dp,
                    bottom = 84.dp + floatingBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Google Keep-style rounded search pill with inline Grid/List toggle & Color filter
                item(key = "keep_search_pill") {
                    KeepSearchPillBar(
                        query = uiState.searchQuery,
                        onQueryChange = viewModel::setSearchQuery,
                        isGridView = uiState.isGridView,
                        onToggleGridView = viewModel::toggleViewLayout,
                        activeColorFilter = uiState.colorFilterToken,
                        onOpenColorFilter = { showColorFilterPicker = true },
                    )
                }

                // Compact live summary subtitle
                item(key = "keep_stats_caption") {
                    Text(
                        text = "${uiState.allActiveCount} notes · ${uiState.bookmarks.size} bookmarks · ${uiState.highlights.size} highlights · ${uiState.savedWords.size} words",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )
                }

                uiState.statusBanner?.let { msg ->
                    item(key = "status_banner") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(msg, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                TextButton(onClick = viewModel::clearStatusBanner) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }
                }

                // PKM sections strip
                item(key = "pkm_sections") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(NotesTabSection.entries) { section ->
                            FilterChip(
                                selected = uiState.activeSection == section,
                                onClick = { viewModel.selectSection(section) },
                                label = { Text(section.label) },
                            )
                        }
                    }
                }

                // Active filter pills (selected notebook, label, or Keep colour)
                if (uiState.hasActiveFilters) {
                    item(key = "active_filter_chips") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            uiState.selectedNotebookId?.let { nbId ->
                                val nbTitle = uiState.notebooks.firstOrNull { it.id == nbId }?.title ?: "Notebook"
                                InputChip(
                                    selected = true,
                                    onClick = { viewModel.selectNotebook(null) },
                                    label = { Text("Notebook: $nbTitle") },
                                    trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = "Clear notebook", modifier = Modifier.size(16.dp)) },
                                )
                            }
                            uiState.selectedTag?.let { tag ->
                                InputChip(
                                    selected = true,
                                    onClick = { viewModel.selectTag(null) },
                                    label = { Text("#$tag") },
                                    trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = "Clear label", modifier = Modifier.size(16.dp)) },
                                )
                            }
                            uiState.colorFilterToken?.let { token ->
                                val palette = KeepNoteColor.fromToken(token)
                                InputChip(
                                    selected = true,
                                    onClick = { viewModel.selectColorFilter(null) },
                                    label = { Text("Colour: ${palette.label}") },
                                    trailingIcon = { Icon(Icons.Outlined.Close, contentDescription = "Clear colour", modifier = Modifier.size(16.dp)) },
                                )
                            }
                        }
                    }
                }

                when (uiState.activeSection) {
                    NotesTabSection.NOTES,
                    NotesTabSection.FAVORITES,
                    NotesTabSection.AI_ASSISTED,
                    NotesTabSection.RECENT,
                    -> {
                        if (uiState.activeSection == NotesTabSection.NOTES && uiState.tags.isNotEmpty()) {
                            item(key = "tag_filter_row") {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(uiState.tags, key = { it.id }) { tag ->
                                        FilterChip(
                                            selected = uiState.selectedTag == tag.name,
                                            onClick = { viewModel.selectTag(tag.name) },
                                            label = { Text("#${tag.name}") },
                                        )
                                    }
                                }
                            }
                        }

                        val displayedNotes = when (uiState.activeSection) {
                            NotesTabSection.FAVORITES -> uiState.favoriteNotes
                            NotesTabSection.AI_ASSISTED -> uiState.aiAssistedNotes
                            NotesTabSection.RECENT -> uiState.recentNotes
                            else -> uiState.notes
                        }

                        if (displayedNotes.isEmpty()) {
                            item(key = "empty_notes_${uiState.activeSection.name}") {
                                VedicEmptyState(
                                    title = when {
                                        uiState.hasActiveFilters || uiState.searchQuery.isNotBlank() -> "No matching notes"
                                        uiState.activeSection == NotesTabSection.FAVORITES -> "No pinned notes yet"
                                        uiState.activeSection == NotesTabSection.AI_ASSISTED -> "No AI-assisted notes yet"
                                        else -> "Capture your first note or checklist"
                                    },
                                    description = if (uiState.hasActiveFilters || uiState.searchQuery.isNotBlank()) {
                                        "Try clearing your active label, notebook, colour, or search filter."
                                    } else {
                                        "Create colour-coded notes and checklists, anchor reflections to scripture passages, connect ideas with [[WikiLinks]] and #labels, and long-press cards for batch actions."
                                    },
                                    actionLabel = if (uiState.hasActiveFilters || uiState.searchQuery.isNotBlank()) "Clear Filters" else "Create Note",
                                    onActionClick = {
                                        if (uiState.hasActiveFilters || uiState.searchQuery.isNotBlank()) {
                                            viewModel.clearAllFilters()
                                        } else {
                                            onOpenNoteEditor(null)
                                        }
                                    },
                                )
                            }
                        } else if (uiState.activeSection == NotesTabSection.NOTES) {
                            val pinned = uiState.pinnedNotes
                            val others = uiState.otherNotes

                            if (pinned.isNotEmpty()) {
                                item(key = "section_pinned_header") {
                                    KeepSectionHeader(label = "PINNED")
                                }
                                item(key = "section_pinned_notes") {
                                    KeepNotesLayout(
                                        notes = pinned,
                                        isGridView = uiState.isGridView,
                                        selectedIds = uiState.selectedNoteIds,
                                        isSelectionMode = uiState.isSelectionMode,
                                        onOpen = onOpenNoteEditor,
                                        onToggleSelect = viewModel::toggleNoteSelection,
                                        onToggleChecklistLine = viewModel::toggleCardChecklistItem,
                                        onOpenColorPicker = { colorPickerTargetNote = it },
                                        onTogglePin = viewModel::togglePin,
                                        onDuplicate = viewModel::duplicateNote,
                                        onToggleArchive = viewModel::toggleArchive,
                                        onMoveToTrash = viewModel::moveToTrash,
                                        onOpenAiActions = if (onAskAiWithNote != null) {
                                            { aiTargetNote = it }
                                        } else {
                                            null
                                        },
                                    )
                                }
                            }

                            if (others.isNotEmpty()) {
                                if (pinned.isNotEmpty()) {
                                    item(key = "section_others_header") {
                                        KeepSectionHeader(label = "OTHERS")
                                    }
                                }
                                item(key = "section_others_notes") {
                                    KeepNotesLayout(
                                        notes = others,
                                        isGridView = uiState.isGridView,
                                        selectedIds = uiState.selectedNoteIds,
                                        isSelectionMode = uiState.isSelectionMode,
                                        onOpen = onOpenNoteEditor,
                                        onToggleSelect = viewModel::toggleNoteSelection,
                                        onToggleChecklistLine = viewModel::toggleCardChecklistItem,
                                        onOpenColorPicker = { colorPickerTargetNote = it },
                                        onTogglePin = viewModel::togglePin,
                                        onDuplicate = viewModel::duplicateNote,
                                        onToggleArchive = viewModel::toggleArchive,
                                        onMoveToTrash = viewModel::moveToTrash,
                                        onOpenAiActions = if (onAskAiWithNote != null) {
                                            { aiTargetNote = it }
                                        } else {
                                            null
                                        },
                                    )
                                }
                            }
                        } else {
                            item(key = "section_filtered_notes_${uiState.activeSection.name}") {
                                KeepNotesLayout(
                                    notes = displayedNotes,
                                    isGridView = uiState.isGridView,
                                    selectedIds = uiState.selectedNoteIds,
                                    isSelectionMode = uiState.isSelectionMode,
                                    onOpen = onOpenNoteEditor,
                                    onToggleSelect = viewModel::toggleNoteSelection,
                                    onToggleChecklistLine = viewModel::toggleCardChecklistItem,
                                    onOpenColorPicker = { colorPickerTargetNote = it },
                                    onTogglePin = viewModel::togglePin,
                                    onDuplicate = viewModel::duplicateNote,
                                    onToggleArchive = viewModel::toggleArchive,
                                    onMoveToTrash = viewModel::moveToTrash,
                                    onOpenAiActions = if (onAskAiWithNote != null) {
                                        { aiTargetNote = it }
                                    } else {
                                        null
                                    },
                                )
                            }
                        }
                    }

                    NotesTabSection.BOOKMARKS -> {
                        if (uiState.bookmarks.isEmpty()) {
                            item(key = "empty_bm") {
                                VedicEmptyState(
                                    title = "No bookmarks yet",
                                    description = "Tap Bookmark inside any Scripture Reader passage or the Home verse card.",
                                )
                            }
                        } else {
                            items(uiState.bookmarks, key = { it.id }) { bm ->
                                VedicSurfaceCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onOpenVerseInReader(bm.anchor.scriptureId, bm.anchor.passageUrn)
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Icon(Icons.Outlined.Bookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(10.dp))
                                            Column {
                                                Text(bm.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                                Text(
                                                    text = bm.anchor.exactQuote,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                        IconButton(onClick = { viewModel.deleteBookmark(bm.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove bookmark")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NotesTabSection.HIGHLIGHTS -> {
                        if (uiState.highlights.isEmpty()) {
                            item(key = "empty_hl") {
                                VedicEmptyState(
                                    title = "No text highlights yet",
                                    description = "Source-anchored highlights preserve exact quotes and SHA-256 offsets safely across pack upgrades.",
                                )
                            }
                        } else {
                            items(uiState.highlights, key = { it.id }) { hl ->
                                VedicSurfaceCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onOpenVerseInReader(hl.anchor.scriptureId, hl.anchor.passageUrn)
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(hl.anchor.passageUrn, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                                if (hl.anchor.status != AnchorStatus.VALID) {
                                                    Text(hl.anchor.status.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                                                }
                                            }
                                            Text("\"${hl.anchor.exactQuote}\"", style = MaterialTheme.typography.bodyMedium)
                                        }
                                        IconButton(onClick = { viewModel.deleteHighlight(hl.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete highlight")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NotesTabSection.SAVED_WORDS -> {
                        if (uiState.savedWords.isEmpty()) {
                            item(key = "empty_words") {
                                VedicEmptyState(
                                    title = "No saved Sanskrit words yet",
                                    description = "Tap any word chip in the Reader or seed starter flashcards in the Study tab.",
                                )
                            }
                        } else {
                            items(uiState.savedWords, key = { it.id }) { word ->
                                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Icon(Icons.Outlined.Translate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(10.dp))
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "${word.wordDeva} · ${word.iast}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                                Text(
                                                    text = word.meaningEn,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                                Text(
                                                    text = "ଓଡ଼ିଆ: ${word.odiaScript} · Reviews: ${word.repetitions}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                        }
                                        IconButton(onClick = { viewModel.deleteSavedWord(word.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete saved word")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NotesTabSection.REFERENCES -> {
                        if (uiState.scriptureReferences.isEmpty()) {
                            item(key = "empty_refs") {
                                VedicEmptyState(
                                    title = "No anchored scripture references yet",
                                    description = "Mention any passage URN inside a note or bookmark/highlight verses to build your scripture cross-reference index.",
                                )
                            }
                        } else {
                            items(uiState.scriptureReferences, key = { it.id }) { anc ->
                                VedicSurfaceCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenVerseInReader(anc.scriptureId, anc.passageUrn) },
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(Icons.Outlined.Link, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = "${anc.scriptureId} · ${anc.passageUrn}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                            Text(
                                                text = anc.exactQuote,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "Edition: ${anc.editionId} · ${anc.languageCode}/${anc.scriptCode} · ${anc.status.name}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NotesTabSection.NOTEBOOKS -> {
                        if (uiState.notebooks.isEmpty()) {
                            item(key = "empty_nb") {
                                VedicEmptyState(
                                    title = "No study notebooks yet",
                                    description = "Create notebooks to organize scriptures, philosophical themes, and Sanskrit grammar studies.",
                                    actionLabel = "New Notebook",
                                    onActionClick = { showCreateNotebookDialog = true },
                                )
                            }
                        } else {
                            items(uiState.notebooks, key = { it.id }) { nb ->
                                VedicSurfaceCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.selectNotebook(nb.id)
                                            viewModel.selectSection(NotesTabSection.NOTES)
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Outlined.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(12.dp))
                                            Column {
                                                Text(nb.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                                Text("${nb.noteCount} notes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        if (onAskAiWithNote != null) {
                                            TextButton(
                                                onClick = {
                                                    onAskAiWithNote(
                                                        "Synthesize and summarize the main ideas in my study notebook '${nb.title}' using my personal notes.",
                                                        "NOTE_ASSISTANT",
                                                        nb.id,
                                                        null,
                                                    )
                                                },
                                            ) {
                                                Text("Ask AI")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NotesTabSection.COLLECTIONS -> {
                        if (uiState.collections.isEmpty()) {
                            item(key = "empty_collections") {
                                VedicEmptyState(
                                    title = "No collections yet",
                                    description = "Group cross-scripture insights into curated study collections.",
                                    actionLabel = "New Collection",
                                    onActionClick = { showCreateCollectionDialog = true },
                                )
                            }
                        } else {
                            items(uiState.collections, key = { it.id }) { col ->
                                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Icon(Icons.Outlined.CollectionsBookmark, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(col.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                            col.description?.takeIf { it.isNotBlank() }?.let {
                                                Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NotesTabSection.ARCHIVED -> {
                        if (uiState.archivedNotes.isEmpty()) {
                            item(key = "empty_archived") {
                                VedicEmptyState(
                                    title = "No archived notes",
                                    description = "Archive completed notes to keep your main grid uncluttered without deleting anything.",
                                )
                            }
                        } else {
                            items(uiState.archivedNotes, key = { it.id }) { note ->
                                val palette = KeepNoteColor.fromToken(note.colorToken)
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = palette.resolveCardBackground(),
                                    border = BorderStroke(1.dp, palette.resolveCardBorder()),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable { onOpenNoteEditor(note.id) },
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(note.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                text = note.markdownBody,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        IconButton(onClick = { viewModel.toggleArchive(note.id) }) {
                                            Icon(Icons.Outlined.Unarchive, contentDescription = "Unarchive note")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    NotesTabSection.GRAPH -> {
                        item(key = "knowledge_graph") {
                            KnowledgeGraphCard(
                                graph = uiState.knowledgeGraph,
                                onOpenNote = { onOpenNoteEditor(it) },
                                onOpenVerse = { urn ->
                                    val matchedScripture = uiState.scriptureReferences
                                        .firstOrNull { it.passageUrn == urn }
                                        ?.scriptureId
                                        ?: PassageUrnResolver.scriptureIdFromUrn(urn)
                                    onOpenVerseInReader(matchedScripture, urn)
                                },
                            )
                        }
                    }

                    NotesTabSection.TRASH -> {
                        if (uiState.trashNotes.isEmpty()) {
                            item(key = "empty_trash") {
                                VedicEmptyState(
                                    title = "Trash is empty",
                                    description = "Deleted notes stay recoverable here until permanently removed.",
                                )
                            }
                        } else {
                            items(uiState.trashNotes, key = { it.id }) { note ->
                                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(note.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        IconButton(onClick = { viewModel.restoreFromTrash(note.id) }) {
                                            Icon(Icons.Outlined.RestoreFromTrash, contentDescription = "Restore note")
                                        }
                                        IconButton(onClick = { viewModel.deletePermanently(note.id) }) {
                                            Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete permanently")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Color picker for single card
    colorPickerTargetNote?.let { target ->
        KeepColorPickerSheet(
            selectedToken = target.colorToken,
            title = "Note colour",
            onSelectColor = { token -> viewModel.setNoteColor(target.id, token) },
            onDismiss = { colorPickerTargetNote = null },
        )
    }

    // Color picker for multi-selected cards
    if (showBatchColorPicker) {
        KeepColorPickerSheet(
            selectedToken = KeepNoteColor.DEFAULT.token,
            title = "Colour ${uiState.selectedNoteIds.size} selected notes",
            onSelectColor = { token -> viewModel.batchSetColorSelected(token) },
            onDismiss = { showBatchColorPicker = false },
        )
    }

    // Color filter picker from Keep search pill
    if (showColorFilterPicker) {
        KeepColorPickerSheet(
            selectedToken = uiState.colorFilterToken ?: KeepNoteColor.DEFAULT.token,
            title = "Filter notes by colour",
            onSelectColor = { token -> viewModel.selectColorFilter(token) },
            onDismiss = { showColorFilterPicker = false },
        )
    }

    if (showCreateNotebookDialog) {
        var nbTitle by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateNotebookDialog = false },
            title = { Text("Create Notebook") },
            text = {
                OutlinedTextField(
                    value = nbTitle,
                    onValueChange = { nbTitle = it },
                    label = { Text("Notebook name") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (nbTitle.isNotBlank()) {
                            viewModel.createNotebook(nbTitle)
                            showCreateNotebookDialog = false
                        }
                    },
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateNotebookDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showCreateCollectionDialog) {
        var colTitle by remember { mutableStateOf("") }
        var colDesc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateCollectionDialog = false },
            title = { Text("Create Collection") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = colTitle,
                        onValueChange = { colTitle = it },
                        label = { Text("Collection title") },
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = colDesc,
                        onValueChange = { colDesc = it },
                        label = { Text("Description (optional)") },
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (colTitle.isNotBlank()) {
                            viewModel.createCollection(colTitle, colDesc.takeIf { it.isNotBlank() })
                            showCreateCollectionDialog = false
                        }
                    },
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateCollectionDialog = false }) { Text("Cancel") }
            },
        )
    }

    val targetNote = aiTargetNote
    if (targetNote != null && onAskAiWithNote != null) {
        NotesAiActionsSheet(
            note = targetNote,
            onDismiss = { aiTargetNote = null },
            onSelectAction = { prompt, modeName ->
                val urn = targetNote.linkedAnchors.firstOrNull()?.passageUrn
                aiTargetNote = null
                onAskAiWithNote(prompt, modeName, targetNote.id, urn)
            },
        )
    }
}

@Composable
private fun KeepSearchPillBar(
    query: String,
    onQueryChange: (String) -> Unit,
    isGridView: Boolean,
    onToggleGridView: () -> Unit,
    activeColorFilter: String?,
    onOpenColorFilter: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search your notes",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("notes_inline_search_input"),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = "Clear search",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            IconButton(
                onClick = onOpenColorFilter,
                modifier = Modifier
                    .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                    .testTag("notes_color_filter_button"),
            ) {
                if (activeColorFilter != null) {
                    val palette = KeepNoteColor.fromToken(activeColorFilter)
                    Surface(
                        shape = CircleShape,
                        color = palette.resolveCardBackground(MaterialTheme.colorScheme.primaryContainer),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.size(20.dp),
                    ) {}
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Palette,
                        contentDescription = "Filter by colour",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            IconButton(
                onClick = onToggleGridView,
                modifier = Modifier
                    .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                    .testTag("notes_layout_toggle_button"),
            ) {
                Icon(
                    imageVector = if (isGridView) Icons.Outlined.ViewAgenda else Icons.Outlined.GridView,
                    contentDescription = if (isGridView) "Switch to single-column list" else "Switch to 2-column grid",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun KeepSectionHeader(label: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 6.dp, top = 4.dp),
    )
}

@Composable
private fun KeepNotesLayout(
    notes: List<NoteModel>,
    isGridView: Boolean,
    selectedIds: Set<String>,
    isSelectionMode: Boolean,
    onOpen: (String) -> Unit,
    onToggleSelect: (String) -> Unit,
    onToggleChecklistLine: (String, Int) -> Unit,
    onOpenColorPicker: (NoteModel) -> Unit,
    onTogglePin: (String) -> Unit,
    onDuplicate: (String) -> Unit,
    onToggleArchive: (String) -> Unit,
    onMoveToTrash: (String) -> Unit,
    onOpenAiActions: ((NoteModel) -> Unit)?,
) {
    if (!isGridView || notes.size == 1) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            notes.forEach { note ->
                KeepNoteCard(
                    note = note,
                    isSelected = note.id in selectedIds,
                    isSelectionMode = isSelectionMode,
                    isCompactGrid = false,
                    onOpen = { onOpen(note.id) },
                    onToggleSelect = { onToggleSelect(note.id) },
                    onToggleChecklistLine = { lineIdx -> onToggleChecklistLine(note.id, lineIdx) },
                    onOpenColorPicker = { onOpenColorPicker(note) },
                    onTogglePin = { onTogglePin(note.id) },
                    onDuplicate = { onDuplicate(note.id) },
                    onToggleArchive = { onToggleArchive(note.id) },
                    onMoveToTrash = { onMoveToTrash(note.id) },
                    onOpenAiActions = onOpenAiActions?.let { cb -> { cb(note) } },
                )
            }
        }
    } else {
        // Balanced 2-column Keep staggered masonry grid
        val (leftCol, rightCol) = remember(notes) {
            val left = mutableListOf<NoteModel>()
            val right = mutableListOf<NoteModel>()
            var leftWeight = 0
            var rightWeight = 0
            notes.forEach { n ->
                val w = estimateKeepCardWeight(n)
                if (leftWeight <= rightWeight) {
                    left.add(n)
                    leftWeight += w
                } else {
                    right.add(n)
                    rightWeight += w
                }
            }
            left to right
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                leftCol.forEach { note ->
                    KeepNoteCard(
                        note = note,
                        isSelected = note.id in selectedIds,
                        isSelectionMode = isSelectionMode,
                        isCompactGrid = true,
                        onOpen = { onOpen(note.id) },
                        onToggleSelect = { onToggleSelect(note.id) },
                        onToggleChecklistLine = { lineIdx -> onToggleChecklistLine(note.id, lineIdx) },
                        onOpenColorPicker = { onOpenColorPicker(note) },
                        onTogglePin = { onTogglePin(note.id) },
                        onDuplicate = { onDuplicate(note.id) },
                        onToggleArchive = { onToggleArchive(note.id) },
                        onMoveToTrash = { onMoveToTrash(note.id) },
                        onOpenAiActions = onOpenAiActions?.let { cb -> { cb(note) } },
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rightCol.forEach { note ->
                    KeepNoteCard(
                        note = note,
                        isSelected = note.id in selectedIds,
                        isSelectionMode = isSelectionMode,
                        isCompactGrid = true,
                        onOpen = { onOpen(note.id) },
                        onToggleSelect = { onToggleSelect(note.id) },
                        onToggleChecklistLine = { lineIdx -> onToggleChecklistLine(note.id, lineIdx) },
                        onOpenColorPicker = { onOpenColorPicker(note) },
                        onTogglePin = { onTogglePin(note.id) },
                        onDuplicate = { onDuplicate(note.id) },
                        onToggleArchive = { onToggleArchive(note.id) },
                        onMoveToTrash = { onMoveToTrash(note.id) },
                        onOpenAiActions = onOpenAiActions?.let { cb -> { cb(note) } },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotesAiActionsSheet(
    note: NoteModel,
    onDismiss: () -> Unit,
    onSelectAction: (prompt: String, modeName: String) -> Unit,
) {
    val actions = listOf(
        Triple("Summarize Note", "NOTE_ASSISTANT", "Summarize my note titled '${note.title}' clearly into key takeaways and an optional TL;DR."),
        Triple("Suggest Tags & Connections", "NOTE_ASSISTANT", "Suggest relevant Sanskrit/philosophical #tags and connections for my note '${note.title}'."),
        Triple("Improve Structure & Clarity", "NOTE_ASSISTANT", "Suggest a clearer Markdown outline and refinements for my note '${note.title}' without overwriting my personal voice."),
        Triple("Find Related Passages", "FIND_RELATED", "Find verified scripture passages in my installed corpus related to my note '${note.title}'."),
        Triple("Compare with Source Verses", "COMPARE_COMMENTARIES", "Compare the ideas in my note '${note.title}' against its anchored source passages and classical commentaries."),
        Triple("Generate Study Questions", "STUDY_SUMMARY", "Create 4 deep reflection and study questions based on my note '${note.title}'."),
        Triple("Generate Flashcards", "FLASHCARD_GEN", "Generate concise Sanskrit/concept flashcards (Front / Back) from my note '${note.title}'."),
        Triple("Build Study Plan", "STUDY_PLAN", "Suggest a structured 5-day follow-up study plan based on my note '${note.title}'."),
    )
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Vedic AI for \"${note.title}\"", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                text = "Opens in Vedic AI with your note context attached. Your note is never modified unless you explicitly approve appending or saving.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            actions.forEach { (label, mode, prompt) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectAction(prompt, mode) },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
