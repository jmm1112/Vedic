package com.vedic.app.feature.notes

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.RestoreFromTrash
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.model.AnchorStatus
import com.vedic.app.core.ui.VedicEmptyState
import com.vedic.app.core.ui.VedicLoadingState
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.data.notes.NoteModel
import java.io.File
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NotesHomeRouteScreen(
    onOpenNoteEditor: (noteId: String?) -> Unit,
    onOpenVerseInReader: (scriptureId: String, passageUrn: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NotesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showBackupSheet by remember { mutableStateOf(false) }
    var showCreateNotebookDialog by remember { mutableStateOf(false) }
    var passphraseDialogMode by remember { mutableStateOf<String?>(null) } // "EXPORT_ENC" or "IMPORT_ENC"
    val passphraseState = rememberTextFieldState("")
    var pendingImportBytes by remember { mutableStateOf<ByteArray?>(null) }

    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bytes = viewModel.exportJsonBytes()
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
            }
        }
    }

    val exportZipLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip"),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bytes = viewModel.exportMarkdownZipBytes()
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
            }
        }
    }

    val exportHtmlLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/html"),
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bytes = viewModel.exportHtmlBytes()
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
            }
        }
    }

    val exportEncLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri: Uri? ->
        val pass = passphraseState.text.toString().toCharArray()
        passphraseState.edit { replace(0, length, "") }
        if (uri != null && pass.size >= 6) {
            scope.launch {
                val bytes = viewModel.exportEncryptedVaultBytes(pass)
                context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@rememberLauncherForActivityResult
            val isEncryptedMagic = bytes.size > 7 && bytes.take(6).toByteArray().decodeToString() == "VEDICB"
            if (isEncryptedMagic) {
                pendingImportBytes = bytes
                passphraseDialogMode = "IMPORT_ENC"
            } else {
                viewModel.importBackupBytes(
                    bytes = bytes,
                    passphrase = null,
                    sandboxDir = File(context.cacheDir, "vault_restore").apply { mkdirs() },
                )
            }
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Vedic Notes") },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                actions = {
                    IconButton(onClick = { showCreateNotebookDialog = true }) {
                        Icon(Icons.Outlined.CreateNewFolder, contentDescription = "New Notebook")
                    }
                    IconButton(onClick = { showBackupSheet = true }) {
                        Icon(Icons.Outlined.Backup, contentDescription = "Backup & Export")
                    }
                },
            )
        },
        floatingActionButton = {
            if (uiState.activeSection == NotesTabSection.NOTES) {
                FloatingActionButton(
                    onClick = { onOpenNoteEditor(null) },
                    modifier = Modifier.padding(bottom = LocalVedicFloatingNavBottomPadding.current),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = "Create Study Note")
                }
            }
        },
    ) { padding ->
        if (uiState.isLoading) {
            VedicLoadingState("Opening personal knowledge base…", Modifier.padding(padding))
            return@Scaffold
        }

        val floatingBottomPadding = LocalVedicFloatingNavBottomPadding.current
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 16.dp + floatingBottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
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

            item(key = "search_notes") {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = viewModel::setSearchQuery,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    placeholder = { Text("Search personal notes, tags & anchors") },
                )
            }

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

            when (uiState.activeSection) {
                NotesTabSection.NOTES -> {
                    if (uiState.tags.isNotEmpty()) {
                        item(key = "tag_filter_row") {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                uiState.tags.forEach { tag ->
                                    FilterChip(
                                        selected = uiState.selectedTag == tag.name,
                                        onClick = { viewModel.selectTag(tag.name) },
                                        label = { Text("#${tag.name}") },
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.notes.isEmpty()) {
                        item(key = "empty_notes") {
                            VedicEmptyState(
                                title = "Begin your connected scripture journal",
                                description = "Anchor notes directly to Bhagavad Gita verses, organize in nested notebooks, and link concepts with [[Note Title]] and #tags.",
                                actionLabel = "Create First Note",
                                onActionClick = { onOpenNoteEditor(null) },
                            )
                        }
                    } else {
                        items(uiState.notes, key = { it.id }) { note ->
                            NoteSummaryCard(
                                note = note,
                                onOpen = { onOpenNoteEditor(note.id) },
                                onTogglePin = { viewModel.togglePin(note.id) },
                                onMoveToTrash = { viewModel.moveToTrash(note.id) },
                            )
                        }
                    }
                }

                NotesTabSection.BOOKMARKS -> {
                    if (uiState.bookmarks.isEmpty()) {
                        item(key = "empty_bm") {
                            VedicEmptyState(
                                title = "No bookmarks yet",
                                description = "Tap the Bookmark action inside the Verse Reader or Home Today's Verse card.",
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
                                description = "Source-anchored highlights preserve exact quotes & offsets safely across corpus pack upgrades.",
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

                NotesTabSection.NOTEBOOKS -> {
                    if (uiState.notebooks.isEmpty()) {
                        item(key = "empty_nb") {
                            VedicEmptyState(
                                title = "No notebooks yet",
                                description = "Create nested notebooks to organize Gita chapters, Darshana essays, and Sanskrit study.",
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
                            onOpenVerse = { urn -> onOpenVerseInReader("bhagavad-gita", urn) },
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

    if (showBackupSheet) {
        ModalBottomSheet(onDismissRequest = { showBackupSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Export & Encrypted Vault Backup", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    text = "Backups include notes, anchors, notebooks, tags, highlights & bookmarks. API keys stay safely excluded.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Button(
                    onClick = {
                        showBackupSheet = false
                        passphraseDialogMode = "EXPORT_ENC"
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Export Encrypted Vault (.vedicbackup)")
                }
                OutlinedButton(
                    onClick = {
                        showBackupSheet = false
                        exportJsonLauncher.launch("vedic_notes_backup.json")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Export JSON")
                }
                OutlinedButton(
                    onClick = {
                        showBackupSheet = false
                        exportZipLauncher.launch("vedic_notes_markdown.zip")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Export Markdown Bundle (.zip)")
                }
                OutlinedButton(
                    onClick = {
                        showBackupSheet = false
                        exportHtmlLauncher.launch("vedic_notes_export.html")
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Export Printable HTML")
                }
                OutlinedButton(
                    onClick = {
                        showBackupSheet = false
                        importBackupLauncher.launch(arrayOf("*/*"))
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Restore from .vedicbackup / JSON")
                }
                Spacer(Modifier.height(16.dp))
            }
        }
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

    if (passphraseDialogMode != null) {
        val isExport = passphraseDialogMode == "EXPORT_ENC"
        AlertDialog(
            onDismissRequest = {
                passphraseDialogMode = null
                pendingImportBytes = null
                passphraseState.edit { replace(0, length, "") }
            },
            title = { Text(if (isExport) "Encrypt Vault Backup" else "Decrypt Vault Backup") },
            text = {
                OutlinedSecureTextField(
                    state = passphraseState,
                    label = { Text("Passphrase (min 6 chars)") },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val mode = passphraseDialogMode
                        passphraseDialogMode = null
                        if (mode == "EXPORT_ENC") {
                            if (passphraseState.text.length >= 6) {
                                exportEncLauncher.launch("vedic_notes.vedicbackup")
                            }
                        } else {
                            val bytes = pendingImportBytes
                            val pass = passphraseState.text.toString().toCharArray()
                            pendingImportBytes = null
                            passphraseState.edit { replace(0, length, "") }
                            if (bytes != null) {
                                viewModel.importBackupBytes(
                                    bytes = bytes,
                                    passphrase = pass,
                                    sandboxDir = File(context.cacheDir, "vault_restore").apply { mkdirs() },
                                )
                            }
                        }
                    },
                ) { Text(if (isExport) "Continue" else "Decrypt & Restore") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        passphraseDialogMode = null
                        pendingImportBytes = null
                        passphraseState.edit { replace(0, length, "") }
                    },
                ) { Text("Cancel") }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NoteSummaryCard(
    note: NoteModel,
    onOpen: () -> Unit,
    onTogglePin: () -> Unit,
    onMoveToTrash: () -> Unit,
) {
    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = note.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            IconButton(onClick = onTogglePin) {
                Icon(
                    imageVector = if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                    contentDescription = "Pin note",
                    tint = if (note.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onMoveToTrash) {
                Icon(Icons.Outlined.Archive, contentDescription = "Move note to Trash")
            }
        }

        // Amber/gold TL;DR callout inspired by dark PKM visual reference
        note.aiAssistedSummary?.takeIf { it.isNotBlank() }?.let { summary ->
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
            ) {
                Text(
                    text = "TL;DR: $summary",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                    modifier = Modifier.padding(10.dp),
                )
            }
        }

        Text(
            text = note.markdownBody,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )

        if (note.tags.isNotEmpty() || note.linkedAnchors.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                note.linkedAnchors.forEach { anc ->
                    AssistChip(onClick = onOpen, label = { Text(anc.passageUrn) })
                }
                note.tags.forEach { tag ->
                    AssistChip(onClick = onOpen, label = { Text("#${tag.name}") })
                }
            }
        }
    }
}
