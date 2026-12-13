package com.vedic.app.feature.notes

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.automirrored.outlined.Redo
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CheckBox
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ShortText
import androidx.compose.material.icons.outlined.Unarchive
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.vedic.app.core.ui.VedicMarkdownContent
import com.vedic.app.core.ui.compactMarkdownPreview
import com.vedic.app.core.ui.VedicSurfaceCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun NoteEditorRouteScreen(
    noteId: String?,
    initialPassageUrn: String?,
    startAsChecklist: Boolean = false,
    onBack: () -> Unit,
    onOpenLinkedNote: (String) -> Unit,
    onOpenVerseInReader: (String, String) -> Unit,
    onOpenWebUrl: ((url: String, title: String?) -> Unit)? = null,
    onAskAiForNote: ((prompt: String, modeName: String?, noteId: String, focusUrn: String?) -> Unit)? = null,
    modifier: Modifier = Modifier,
    viewModel: NoteEditorViewModel = hiltViewModel(),
) {
    LaunchedEffect(noteId, initialPassageUrn, startAsChecklist) {
        viewModel.loadOrInitialize(noteId, initialPassageUrn, startAsChecklist)
    }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val inlineAiState by viewModel.inlineAiState.collectAsStateWithLifecycle()

    var previewChoice by rememberSaveable(noteId, initialPassageUrn, startAsChecklist) { mutableStateOf<Boolean?>(null) }
    val previewMode = previewChoice ?: (noteId != null && initialPassageUrn.isNullOrBlank() && !uiState.isChecklistMode)
    var showMarkdownBar by remember { mutableStateOf(false) }
    var showTldrField by remember { mutableStateOf(false) }
    var showCheckedItems by remember { mutableStateOf(true) }

    var showAddSheet by remember { mutableStateOf(false) }
    var showColorSheet by remember { mutableStateOf(false) }
    var showLabelsSheet by remember { mutableStateOf(false) }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showVersionSheet by remember { mutableStateOf(false) }
    var showInlineAiSheet by remember { mutableStateOf(false) }
    var inlineAiInitialTab by remember { mutableStateOf(0) }
    var pendingCameraPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var fullScreenPreviewImage by remember { mutableStateOf<NoteEmbeddedImage?>(null) }

    val embeddedImages = remember(uiState.markdownBody) {
        NoteImageStorage.extractImages(uiState.markdownBody)
    }

    val pickNoteImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                NoteImageStorage.importImageToNoteStorage(context, uri).onSuccess { savedUri ->
                    viewModel.attachLocalImageUri(savedUri)
                }
            }
        }
    }

    val takeNotePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingCameraPhotoUri
        if (success && uri != null) {
            coroutineScope.launch {
                NoteImageStorage.importImageToNoteStorage(context, uri).onSuccess { savedUri ->
                    viewModel.attachLocalImageUri(savedUri)
                }
            }
        }
    }

    val handleBack: () -> Unit = {
        viewModel.cleanupIfEmptyOnExit(onBack)
    }
    BackHandler { handleBack() }

    val notePalette = remember(uiState.colorToken) { KeepNoteColor.fromToken(uiState.colorToken) }
    val targetBg = notePalette.resolveEditorBackground(MaterialTheme.colorScheme.background)
    val animatedBg by animateColorAsState(targetValue = targetBg, label = "keep_editor_bg")
    val editedTimeLabel = remember(uiState.updatedAtEpochMs, uiState.lastSavedStatus) {
        if (uiState.updatedAtEpochMs > 0L) {
            val fmt = SimpleDateFormat("HH:mm", Locale.getDefault())
            "Edited ${fmt.format(Date(uiState.updatedAtEpochMs))}"
        } else {
            uiState.lastSavedStatus
        }
    }

    Scaffold(
        modifier = modifier.imePadding(),
        containerColor = animatedBg,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = handleBack,
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {},
                actions = {
                    IconButton(
                        onClick = viewModel::undo,
                        enabled = uiState.canUndo,
                        modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = "Undo")
                    }
                    IconButton(
                        onClick = viewModel::redo,
                        enabled = uiState.canRedo,
                        modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Redo, contentDescription = "Redo")
                    }
                    IconButton(
                        onClick = viewModel::togglePinned,
                        modifier = Modifier
                            .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                            .testTag("note_editor_pin_toggle"),
                    ) {
                        Icon(
                            imageVector = if (uiState.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (uiState.isPinned) "Unpin note" else "Pin note",
                            tint = if (uiState.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    IconButton(
                        onClick = { previewChoice = !previewMode },
                        modifier = Modifier
                            .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                            .testTag("note_editor_preview_toggle"),
                    ) {
                        Icon(
                            imageVector = if (previewMode) Icons.Outlined.Edit else Icons.Outlined.Visibility,
                            contentDescription = if (previewMode) "Edit note" else "Read formatted note",
                            tint = if (previewMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    if (uiState.noteId != null) {
                        IconButton(
                            onClick = viewModel::toggleArchived,
                            modifier = Modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp),
                        ) {
                            Icon(
                                imageVector = if (uiState.isArchived) Icons.Outlined.Unarchive else Icons.Outlined.Archive,
                                contentDescription = if (uiState.isArchived) "Unarchive" else "Archive",
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
        bottomBar = {
            // Authentic Google Keep Bottom Action Bar
            Surface(
                color = animatedBg,
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(
                            onClick = { showAddSheet = true },
                            modifier = Modifier
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("keep_editor_add_button"),
                        ) {
                            Icon(Icons.Outlined.AddBox, contentDescription = "Add checkboxes or formatting")
                        }
                        IconButton(
                            onClick = { showColorSheet = true },
                            modifier = Modifier
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("keep_editor_color_button"),
                        ) {
                            Icon(Icons.Outlined.Palette, contentDescription = "Choose note colour")
                        }
                        IconButton(
                            onClick = { showLabelsSheet = true },
                            modifier = Modifier
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("keep_editor_labels_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Label, contentDescription = "Labels and notebook")
                        }
                        IconButton(
                            onClick = {
                                inlineAiInitialTab = 0
                                showInlineAiSheet = true
                            },
                            modifier = Modifier
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("keep_editor_ai_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = "Format or ask Vedic AI",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = editedTimeLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { showMoreSheet = true },
                            modifier = Modifier
                                .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("note_editor_overflow_menu"),
                        ) {
                            Icon(Icons.Outlined.MoreVert, contentDescription = "More note options")
                        }
                    }
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (previewMode) {
                    item(key = "markdown_preview") {
                        VedicSurfaceCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("note_editor_markdown_preview"),
                            shape = RoundedCornerShape(20.dp),
                        ) {
                            Text(
                                text = uiState.title.ifBlank { "Untitled Note" },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            if (uiState.tldrSummary.isNotBlank()) {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = remember(uiState.tldrSummary) { compactMarkdownPreview(uiState.tldrSummary) },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                            Spacer(Modifier.height(10.dp))
                            VedicMarkdownContent(
                                markdown = uiState.markdownBody.ifBlank { "_Nothing written yet._" },
                                onOpenUrl = onOpenWebUrl?.let { opener -> { url -> opener(url, null) } },
                            )
                        }
                    }
                } else {
                    // Attached Photos Gallery Strip (Google Keep style)
                    if (embeddedImages.isNotEmpty()) {
                        item(key = "keep_attached_photos") {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(vertical = 4.dp),
                            ) {
                                items(embeddedImages, key = { it.rawMarkdown }) { img ->
                                    Box(
                                        modifier = Modifier
                                            .size(width = 164.dp, height = 132.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable { fullScreenPreviewImage = img },
                                    ) {
                                        AsyncImage(
                                            model = img.uri,
                                            contentDescription = img.alt,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.Black.copy(alpha = 0.62f),
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .clickable { viewModel.removeEmbeddedImage(img) },
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = "Remove image",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Borderless Google Keep Title field
                    item(key = "keep_title_field") {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (uiState.title.isEmpty()) {
                                Text(
                                    text = "Title",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                )
                            }
                            BasicTextField(
                                value = uiState.title,
                                onValueChange = viewModel::updateTitle,
                                textStyle = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("keep_editor_title_input"),
                            )
                        }
                    }

                    // Optional TL;DR Summary field (visible when non-empty or toggled via + menu)
                    if (showTldrField || uiState.tldrSummary.isNotBlank()) {
                        item(key = "tldr_input") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "TL;DR",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (uiState.tldrSummary.isEmpty()) {
                                            Text(
                                                text = "Optional 1-line summary…",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        BasicTextField(
                                            value = uiState.tldrSummary,
                                            onValueChange = viewModel::updateTldr,
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.onSurface,
                                            ),
                                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Optional Markdown formatting ribbon (toggled from + menu)
                    if (showMarkdownBar && !uiState.isChecklistMode) {
                        item(key = "markdown_toolbar") {
                            val defaultUrnSnippet = (uiState.linkedAnchors.firstOrNull()?.passageUrn
                                ?: initialPassageUrn
                                ?: "vedic:bg:2.47") + " "
                            val toolbarItems = listOf(
                                "H1" to "\n# ",
                                "H2" to "\n## ",
                                "Bold" to "**bold** ",
                                "Italic" to "*italic* ",
                                "Bullet" to "\n- ",
                                "Quote" to "\n> ",
                                "+Verse URN" to defaultUrnSnippet,
                                "+[[Link]]" to "[[Note Title]] ",
                                "#Label" to "#dharma ",
                            )
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    items(toolbarItems) { (label, snippet) ->
                                        TextButton(onClick = { viewModel.insertMarkdownSnippet(snippet) }) {
                                            Text(label, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Body: Interactive Google Keep Checklist OR Borderless Note Canvas
                    if (uiState.isChecklistMode) {
                        item(key = "keep_checklist_editor") {
                            val parsed = remember(uiState.markdownBody) {
                                KeepChecklistCodec.parse(uiState.markdownBody)
                            }
                            val allItems = if (parsed.items.isEmpty()) {
                                listOf(ChecklistRow(id = "chk-0", text = "", checked = false, sourceLineIndex = 0))
                            } else {
                                parsed.items
                            }
                            val indexedUnchecked = allItems.mapIndexedNotNull { idx, item ->
                                if (!item.checked) idx to item else null
                            }
                            val indexedChecked = allItems.mapIndexedNotNull { idx, item ->
                                if (item.checked) idx to item else null
                            }

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                indexedUnchecked.forEach { (idx, row) ->
                                    KeepChecklistEditorRow(
                                        row = row,
                                        onToggleChecked = {
                                            val updated = allItems.toMutableList()
                                            updated[idx] = row.copy(checked = true)
                                            viewModel.updateChecklistItems(updated, parsed.nonChecklistLines)
                                        },
                                        onTextChange = { newText ->
                                            val updated = allItems.toMutableList()
                                            updated[idx] = row.copy(text = newText)
                                            viewModel.updateChecklistItems(updated, parsed.nonChecklistLines)
                                        },
                                        onRemove = {
                                            val updated = allItems.toMutableList().apply { removeAt(idx) }
                                            viewModel.updateChecklistItems(updated, parsed.nonChecklistLines)
                                        },
                                    )
                                }

                                // "+ List item" row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            val updated = allItems + ChecklistRow(
                                                id = "chk-${allItems.size}",
                                                text = "",
                                                checked = false,
                                                sourceLineIndex = allItems.size,
                                            )
                                            viewModel.updateChecklistItems(updated, parsed.nonChecklistLines)
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp)
                                        .testTag("keep_add_checklist_item"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Add,
                                        contentDescription = "Add list item",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Text(
                                        text = "List item",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                // Collapsible "N ticked items" section (signature Google Keep UX)
                                if (indexedChecked.isNotEmpty()) {
                                    Spacer(Modifier.height(6.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showCheckedItems = !showCheckedItems }
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (showCheckedItems) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = "${indexedChecked.size} ticked item${if (indexedChecked.size == 1) "" else "s"}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (showCheckedItems) {
                                        indexedChecked.forEach { (idx, row) ->
                                            KeepChecklistEditorRow(
                                                row = row,
                                                onToggleChecked = {
                                                    val updated = allItems.toMutableList()
                                                    updated[idx] = row.copy(checked = false)
                                                    viewModel.updateChecklistItems(updated, parsed.nonChecklistLines)
                                                },
                                                onTextChange = { newText ->
                                                    val updated = allItems.toMutableList()
                                                    updated[idx] = row.copy(text = newText)
                                                    viewModel.updateChecklistItems(updated, parsed.nonChecklistLines)
                                                },
                                                onRemove = {
                                                    val updated = allItems.toMutableList().apply { removeAt(idx) }
                                                    viewModel.updateChecklistItems(updated, parsed.nonChecklistLines)
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "keep_note_canvas") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 240.dp),
                            ) {
                                if (uiState.markdownBody.isEmpty()) {
                                    Text(
                                        text = "Note",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                                    )
                                }
                                BasicTextField(
                                    value = uiState.markdownBody,
                                    onValueChange = viewModel::updateBody,
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 240.dp)
                                        .testTag("keep_editor_body_input"),
                                )
                            }
                        }
                    }
                }

                // Compact Labels (#tags) & Notebook pills right beneath the note canvas
                val selectedNotebook = uiState.notebooks.firstOrNull { it.id == uiState.notebookId }
                if (selectedNotebook != null || uiState.tags.isNotEmpty()) {
                    item(key = "keep_labels_and_notebook_pills") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            selectedNotebook?.let { nb ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                    modifier = Modifier.clickable { showLabelsSheet = true },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(Icons.Outlined.Folder, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Text(nb.title, style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                            uiState.tags.forEach { tag ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                    modifier = Modifier.clickable { showLabelsSheet = true },
                                ) {
                                    Text(
                                        text = "#$tag",
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Anchored Scripture Passages
                if (uiState.linkedAnchors.isNotEmpty()) {
                    item(key = "anchored_verses") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Anchored Scripture Passages (${uiState.linkedAnchors.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            uiState.linkedAnchors.forEach { anc ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onOpenVerseInReader(anc.scriptureId, anc.passageUrn) },
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                    ) {
                                        Text(
                                            text = "${anc.scriptureId} · ${anc.passageUrn}",
                                            style = MaterialTheme.typography.labelMedium,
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
                                            text = "Tap to open in Reader",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Linked Notes & Backlinks
                val combinedConnected = (uiState.linkedNotes + uiState.backlinkNotes).distinctBy { it.id }
                if (combinedConnected.isNotEmpty()) {
                    item(key = "linked_backlinks") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Linked Notes & Backlinks (${combinedConnected.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(combinedConnected, key = { it.id }) { related ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.07f),
                                        modifier = Modifier
                                            .width(196.dp)
                                            .clickable { onOpenLinkedNote(related.id) },
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Text(
                                                text = related.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = remember(related.markdownBody) { compactMarkdownPreview(related.markdownBody) },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis,
                                            )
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

    // ── Bottom Sheet 1: `+` Add Sheet (Take Photo, Add Image, Checkboxes, Formatting, TL;DR, Scripture URN, WikiLink) ──
    if (showAddSheet) {
        ModalBottomSheet(onDismissRequest = { showAddSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                KeepSheetActionRow(
                    icon = Icons.Outlined.PhotoCamera,
                    label = "Take photo",
                    onClick = {
                        showAddSheet = false
                        runCatching {
                            val (uri, _) = NoteImageStorage.createCameraPhotoFile(context)
                            pendingCameraPhotoUri = uri
                            takeNotePhotoLauncher.launch(uri)
                        }
                    },
                )
                KeepSheetActionRow(
                    icon = Icons.Outlined.Image,
                    label = "Add image from gallery",
                    onClick = {
                        showAddSheet = false
                        pickNoteImageLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                )
                KeepSheetActionRow(
                    icon = Icons.Outlined.CheckBox,
                    label = if (uiState.isChecklistMode) "Hide checkboxes" else "Checkboxes",
                    onClick = {
                        showAddSheet = false
                        viewModel.toggleChecklistMode()
                    },
                )
                KeepSheetActionRow(
                    icon = Icons.Outlined.FormatBold,
                    label = if (showMarkdownBar) "Hide Markdown toolbar" else "Show Markdown formatting bar",
                    onClick = {
                        showAddSheet = false
                        showMarkdownBar = !showMarkdownBar
                    },
                )
                KeepSheetActionRow(
                    icon = Icons.Outlined.ShortText,
                    label = if (showTldrField) "Hide TL;DR summary" else "Add TL;DR summary",
                    onClick = {
                        showAddSheet = false
                        showTldrField = !showTldrField
                    },
                )
                KeepSheetActionRow(
                    icon = Icons.Outlined.MenuBook,
                    label = "Insert scripture verse URN",
                    onClick = {
                        showAddSheet = false
                        val urn = uiState.linkedAnchors.firstOrNull()?.passageUrn
                            ?: initialPassageUrn
                            ?: "vedic:bg:2.47"
                        viewModel.insertMarkdownSnippet("\nRef: $urn\n")
                    },
                )
                KeepSheetActionRow(
                    icon = Icons.Outlined.Link,
                    label = "Insert [[WikiLink]] to another note",
                    onClick = {
                        showAddSheet = false
                        viewModel.insertMarkdownSnippet(" [[Note Title]] ")
                    },
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    fullScreenPreviewImage?.let { previewImg ->
        AlertDialog(
            onDismissRequest = { fullScreenPreviewImage = null },
            title = { Text("Attached Image") },
            text = {
                AsyncImage(
                    model = previewImg.uri,
                    contentDescription = previewImg.alt,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                        .clip(RoundedCornerShape(14.dp)),
                )
            },
            confirmButton = {
                TextButton(onClick = { fullScreenPreviewImage = null }) {
                    Text("Close")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        viewModel.removeEmbeddedImage(previewImg)
                        fullScreenPreviewImage = null
                    },
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            },
        )
    }

    // ── Bottom Sheet 2: Keep Color Picker ──
    if (showColorSheet) {
        KeepColorPickerSheet(
            selectedToken = uiState.colorToken,
            title = "Note colour",
            onSelectColor = viewModel::setColorToken,
            onDismiss = { showColorSheet = false },
        )
    }

    // ── Bottom Sheet 3: Labels (#tags) & Notebook Selector ──
    if (showLabelsSheet) {
        var newLabelInput by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showLabelsSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Labels & Notebook", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        value = newLabelInput,
                        onValueChange = { newLabelInput = it },
                        label = { Text("Add label") },
                        placeholder = { Text("e.g., karma, study, daily") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                    )
                    Button(
                        onClick = {
                            if (newLabelInput.isNotBlank()) {
                                viewModel.addTag(newLabelInput)
                                newLabelInput = ""
                            }
                        },
                    ) { Text("Add") }
                }

                if (uiState.tags.isNotEmpty()) {
                    Text("Applied Labels", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        uiState.tags.forEach { tag ->
                            InputChip(
                                selected = true,
                                onClick = { viewModel.removeTag(tag) },
                                label = { Text("#$tag") },
                                trailingIcon = {
                                    Icon(Icons.Outlined.Close, contentDescription = "Remove label", modifier = Modifier.size(16.dp))
                                },
                            )
                        }
                    }
                }

                val suggestedTags = uiState.availableTags.filter { avail ->
                    uiState.tags.none { it.equals(avail.name, ignoreCase = true) }
                }
                if (suggestedTags.isNotEmpty()) {
                    Text("Existing Labels", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        suggestedTags.forEach { avail ->
                            FilterChip(
                                selected = false,
                                onClick = { viewModel.addTag(avail.name) },
                                label = { Text("#${avail.name}") },
                            )
                        }
                    }
                }

                if (uiState.notebooks.isNotEmpty()) {
                    HorizontalDivider()
                    Text("Study Notebook", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        uiState.notebooks.forEach { nb ->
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
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // ── Bottom Sheet 4: `⋮` More Options Sheet (Delete, Duplicate, Share, AI, Snapshot, History) ──
    if (showMoreSheet) {
        ModalBottomSheet(onDismissRequest = { showMoreSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                KeepSheetActionRow(
                    icon = Icons.Outlined.DeleteOutline,
                    label = "Delete",
                    onClick = {
                        showMoreSheet = false
                        viewModel.moveToTrash(onDeleted = onBack)
                    },
                )
                if (uiState.noteId != null) {
                    KeepSheetActionRow(
                        icon = Icons.Outlined.ContentCopy,
                        label = "Make a copy",
                        onClick = {
                            showMoreSheet = false
                            viewModel.duplicateCurrentNote { copyId ->
                                onOpenLinkedNote(copyId)
                            }
                        },
                    )
                }
                KeepSheetActionRow(
                    icon = Icons.Outlined.Share,
                    label = "Send / Share",
                    onClick = {
                        showMoreSheet = false
                        val shareText = buildString {
                            if (uiState.title.isNotBlank()) appendLine(uiState.title)
                            if (uiState.markdownBody.isNotBlank()) {
                                if (isNotEmpty()) appendLine()
                                append(uiState.markdownBody)
                            }
                        }
                        val sendIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, uiState.title.ifBlank { "Vedic Note" })
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Share note"))
                    },
                )
                KeepSheetActionRow(
                    icon = Icons.Outlined.AutoAwesome,
                    label = "Ask Vedic AI & Format Note",
                    onClick = {
                        showMoreSheet = false
                        inlineAiInitialTab = 1
                        showInlineAiSheet = true
                    },
                    modifier = Modifier.testTag("note_editor_ask_ai_button"),
                )
                KeepSheetActionRow(
                    icon = Icons.Outlined.Save,
                    label = "Save version snapshot",
                    onClick = {
                        showMoreSheet = false
                        viewModel.saveVersionSnapshot()
                    },
                )
                KeepSheetActionRow(
                    icon = Icons.Outlined.History,
                    label = "Version history",
                    onClick = {
                        showMoreSheet = false
                        showVersionSheet = true
                    },
                )
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    // ── Bottom Sheet 5: Version History ──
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
                    Text("Use Save version snapshot in the menu to archive a manual revision.", style = MaterialTheme.typography.bodySmall)
                } else {
                    uiState.versions.forEach { ver ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ver.title, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${fmt.format(Date(ver.savedAtEpochMs))} · ${ver.changeOrigin}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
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

    // ── Bottom Sheet 6: Inline Vedic AI (Format & Direct Replace + Ask About Note on same screen) ──
    if (showInlineAiSheet) {
        NoteInlineAiSheet(
            noteTitle = uiState.title,
            aiState = inlineAiState,
            initialTab = inlineAiInitialTab,
            onDismiss = { showInlineAiSheet = false },
            onRunAi = { instruction, label, isFormatting ->
                viewModel.runInlineNoteAi(instruction, label, isFormatting)
            },
            onStop = viewModel::stopInlineNoteAi,
            onClear = viewModel::clearInlineNoteAi,
            onReplaceNoteContent = {
                viewModel.applyInlineAiReplaceNote()
                val formatted = cleanAiFormattedNoteBody(inlineAiState.outputMarkdown)
                previewChoice = !KeepChecklistCodec.isPureChecklist(formatted)
            },
            onAppendToNote = {
                viewModel.applyInlineAiAppendNote()
                val formatted = cleanAiFormattedNoteBody(inlineAiState.outputMarkdown)
                previewChoice = uiState.markdownBody.isNotBlank() || !KeepChecklistCodec.isPureChecklist(formatted)
            },
            onSetAsTldr = viewModel::applyInlineAiAsTldr,
            onOpenInMainVedicAi = if (onAskAiForNote != null && uiState.noteId != null) {
                { prompt ->
                    val id = uiState.noteId ?: return@NoteInlineAiSheet
                    val urn = uiState.linkedAnchors.firstOrNull()?.passageUrn
                    onAskAiForNote(prompt, "NOTE_ASSISTANT", id, urn)
                }
            } else {
                null
            },
        )
    }
}

@Composable
private fun KeepChecklistEditorRow(
    row: ChecklistRow,
    onToggleChecked: () -> Unit,
    onTextChange: (String) -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = row.checked,
            onCheckedChange = { onToggleChecked() },
        )
        Box(modifier = Modifier.weight(1f)) {
            if (row.text.isEmpty()) {
                Text(
                    text = "List item",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                )
            }
            BasicTextField(
                value = row.text,
                onValueChange = onTextChange,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = if (row.checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                    textDecoration = if (row.checked) TextDecoration.LineThrough else TextDecoration.None,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        IconButton(
            onClick = onRemove,
            modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Close,
                contentDescription = "Remove list item",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun KeepSheetActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
