package com.vedic.app.feature.notes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.ui.VedicSurfaceCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteEditorRouteScreen(
    noteId: String?,
    initialPassageUrn: String?,
    onBack: () -> Unit,
    onOpenLinkedNote: (String) -> Unit,
    onOpenVerseInReader: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: NoteEditorViewModel = hiltViewModel(),
) {
    LaunchedEffect(noteId, initialPassageUrn) {
        viewModel.loadOrInitialize(noteId, initialPassageUrn)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var previewMode by remember { mutableStateOf(false) }
    var showVersionSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Column {
                        Text(
                            text = if (uiState.noteId == null) "New Note" else "Edit Note",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = uiState.lastSavedStatus,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { previewMode = !previewMode }) {
                        Icon(Icons.Outlined.Visibility, contentDescription = "Toggle Markdown preview")
                    }
                    IconButton(onClick = viewModel::togglePinned) {
                        Icon(
                            imageVector = if (uiState.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = "Pin",
                        )
                    }
                    IconButton(onClick = { showVersionSheet = true }) {
                        Icon(Icons.Outlined.History, contentDescription = "Version History")
                    }
                    IconButton(onClick = viewModel::saveVersionSnapshot) {
                        Icon(Icons.Outlined.Save, contentDescription = "Save Snapshot")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (uiState.notebooks.isNotEmpty()) {
                item(key = "notebook_selector") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.notebooks, key = { it.id }) { nb ->
                            FilterChip(
                                selected = uiState.notebookId == nb.id,
                                onClick = {
                                    viewModel.selectNotebook(if (uiState.notebookId == nb.id) null else nb.id)
                                },
                                label = { Text(nb.title) },
                            )
                        }
                    }
                }
            }

            item(key = "title_input") {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::updateTitle,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Note Title") },
                    singleLine = true,
                )
            }

            item(key = "tldr_input") {
                OutlinedTextField(
                    value = uiState.tldrSummary,
                    onValueChange = viewModel::updateTldr,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("TL;DR Summary (optional)") },
                    singleLine = true,
                )
            }

            item(key = "markdown_toolbar") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        TextButton(onClick = { viewModel.updateBody("${uiState.markdownBody}\n## ") }) {
                            Text("H2")
                        }
                    }
                    item {
                        TextButton(onClick = { viewModel.updateBody("${uiState.markdownBody}**bold** ") }) {
                            Text("Bold")
                        }
                    }
                    item {
                        TextButton(onClick = { viewModel.updateBody("${uiState.markdownBody}\n> ") }) {
                            Text("Quote")
                        }
                    }
                    item {
                        TextButton(onClick = { viewModel.updateBody("${uiState.markdownBody}vedic:bg:2.47 ") }) {
                            Text("+Verse URN")
                        }
                    }
                    item {
                        TextButton(onClick = { viewModel.updateBody("${uiState.markdownBody}[[Note Title]] ") }) {
                            Text("+[[Link]]")
                        }
                    }
                    item {
                        TextButton(onClick = { viewModel.updateBody("${uiState.markdownBody}#karma ") }) {
                            Text("#Tag")
                        }
                    }
                }
            }

            item(key = "body_editor") {
                if (previewMode) {
                    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = uiState.title.ifBlank { "Untitled Note" },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = uiState.markdownBody.ifBlank { "Nothing written yet." },
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = uiState.markdownBody,
                        onValueChange = viewModel::updateBody,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        label = { Text("Markdown Reflection (supports [[WikiLinks]], #tags & vedic:bg:2.47)") },
                    )
                }
            }

            if (uiState.linkedAnchors.isNotEmpty()) {
                item(key = "anchored_verses") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "ANCHORED SCRIPTURE PASSAGES",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        uiState.linkedAnchors.forEach { anc ->
                            VedicSurfaceCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenVerseInReader(anc.scriptureId, anc.passageUrn) },
                            ) {
                                Text(anc.passageUrn, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(anc.exactQuote, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            val combinedConnected = (uiState.linkedNotes + uiState.backlinkNotes).distinctBy { it.id }
            if (combinedConnected.isNotEmpty()) {
                item(key = "linked_backlinks") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "LINKED & BACKLINKS (${combinedConnected.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(combinedConnected, key = { it.id }) { related ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier
                                        .width(196.dp)
                                        .clickable { onOpenLinkedNote(related.id) },
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(related.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(related.markdownBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVersionSheet) {
        val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }
        ModalBottomSheet(onDismissRequest = { showVersionSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Version History", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                if (uiState.versions.isEmpty()) {
                    Text("Tap Save Snapshot to archive a manual revision.", style = MaterialTheme.typography.bodySmall)
                } else {
                    uiState.versions.forEach { ver ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ver.title, style = MaterialTheme.typography.titleSmall)
                                Text("${fmt.format(Date(ver.savedAtEpochMs))} · ${ver.changeOrigin}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            TextButton(
                                onClick = {
                                    viewModel.restoreVersion(ver)
                                    showVersionSheet = false
                                },
                            ) { Text("Restore") }
                        }
                        HorizontalDivider()
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
