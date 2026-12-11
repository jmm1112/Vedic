package com.vedic.app.feature.ai

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.ForkRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import coil3.compose.AsyncImage
import com.vedic.app.core.ai.AiAttachmentKind
import com.vedic.app.core.ai.AiAttachmentPayload
import com.vedic.app.core.ai.AiMessageModel
import com.vedic.app.core.ai.AiProviderKind
import com.vedic.app.core.ai.VedicAiMode
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.designsystem.LocalVedicNavBarIsDocked
import com.vedic.app.core.model.VedicLanguageCatalog
import com.vedic.app.core.navigation.PendingAiLaunchContext
import kotlinx.coroutines.launch
import com.vedic.app.core.ui.VedicDynamicAppLogo
import com.vedic.app.core.ui.VedicMarkdownContent
import com.vedic.app.core.ui.VedicTopBarActions
import com.vedic.app.data.notes.NoteModel
import kotlinx.coroutines.delay

private data class VedicStarterPrompt(
    val title: String,
    val subtitle: String,
    val prompt: String,
    val mode: VedicAiMode,
)

private val DEFAULT_STARTERS = listOf(
    VedicStarterPrompt(
        title = "Karma & Detachment",
        subtitle = "Bhagavad Gita core synthesis",
        prompt = "Explain Karma Yoga and detachment in the Bhagavad Gita with verified verse citations and practical daily examples.",
        mode = VedicAiMode.PHILOSOPHY_DEEP_DIVE,
    ),
    VedicStarterPrompt(
        title = "Advaita Insights",
        subtitle = "Ashtavakra vs Vivekachudamani",
        prompt = "Compare how Ashtavakra Gita and Vivekachudamani describe self-realization and liberation (moksha).",
        mode = VedicAiMode.VERSE_COMPARISON,
    ),
    VedicStarterPrompt(
        title = "Yoga Sutras Practice",
        subtitle = "Patanjali's eight limbs",
        prompt = "Summarize Patanjali's Ashtanga Yoga (eight limbs) from the Yoga Sutras and how to apply them in modern life.",
        mode = VedicAiMode.PRACTICAL_LIFE_GUIDANCE,
    ),
    VedicStarterPrompt(
        title = "Sanskrit Deep Dive",
        subtitle = "Dharma, Yoga & Atman roots",
        prompt = "Break down the Sanskrit roots, etymology, and nuanced meanings of Dharma, Atman, and Brahman across the scriptures.",
        mode = VedicAiMode.WORD_BY_WORD_GRAMMAR,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiRouteScreen(
    initialPassageUrn: String?,
    onConsumeInitialPassage: () -> Unit,
    onOpenReader: (scriptureId: String, passageUrn: String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenAiSettings: () -> Unit = onOpenSettings,
    onOpenWebUrl: (url: String, title: String?) -> Unit = { _, _ -> },
    pendingContext: PendingAiLaunchContext? = null,
    onConsumePendingContext: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: AiChatViewModel = hiltViewModel(),
) {
    LaunchedEffect(initialPassageUrn) {
        if (!initialPassageUrn.isNullOrBlank()) {
            viewModel.applyInitialContext(passageUrn = initialPassageUrn)
            onConsumeInitialPassage()
        }
    }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()

    var inputQuery by rememberSaveable { mutableStateOf("") }
    var editingMessageId by rememberSaveable(uiState.activeConversationId) { mutableStateOf<String?>(null) }
    var editingDraftText by rememberSaveable(uiState.activeConversationId) { mutableStateOf("") }
    var showHistorySheet by remember { mutableStateOf(false) }
    LaunchedEffect(pendingContext) {
        if (pendingContext != null) {
            if (pendingContext.openHistory) showHistorySheet = true
            viewModel.applyPendingContext(pendingContext)
            onConsumePendingContext()
        }
    }
    var showModeSheet by remember { mutableStateOf(false) }
    var showProviderModelSheet by remember { mutableStateOf(false) }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var historySearchQuery by remember { mutableStateOf("") }
    var folderDialogText by remember { mutableStateOf("") }
    var showFolderDialog by remember { mutableStateOf(false) }
    var showAttachNoteSheet by remember { mutableStateOf(false) }
    var appendTargetMessage by remember { mutableStateOf<AiMessageModel?>(null) }
    var pendingAppendConfirmation by remember { mutableStateOf<Pair<NoteModel, AiMessageModel>?>(null) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCaptureName by remember { mutableStateOf<String?>(null) }

    fun ingestAttachmentUri(uri: Uri, forcedKind: AiAttachmentKind? = null, fallbackName: String? = null) {
        coroutineScope.launch {
            viewModel.setProcessingAttachment(true)
            val result = AiAttachmentHelper.processUri(
                context = context,
                uri = uri,
                forcedKind = forcedKind,
                fallbackName = fallbackName,
            )
            viewModel.setProcessingAttachment(false)
            result.onSuccess { payload ->
                viewModel.addPendingAttachment(payload)
            }.onFailure { err ->
                viewModel.showStatusMessage("Could not attach file: ${err.message ?: "unsupported format"}")
            }
        }
    }

    val visualMediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) ingestAttachmentUri(uri)
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) ingestAttachmentUri(uri)
    }

    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingCaptureUri
        val name = pendingCaptureName
        if (success && uri != null) {
            ingestAttachmentUri(uri, forcedKind = AiAttachmentKind.IMAGE, fallbackName = name ?: "camera_photo.jpg")
        }
    }

    val captureVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo(),
    ) { success ->
        val uri = pendingCaptureUri
        val name = pendingCaptureName
        if (success && uri != null) {
            ingestAttachmentUri(uri, forcedKind = AiAttachmentKind.VIDEO, fallbackName = name ?: "camera_video.mp4")
        }
    }

    LaunchedEffect(uiState.prefillPrompt) {
        val prefill = uiState.prefillPrompt
        if (!prefill.isNullOrBlank()) {
            inputQuery = prefill
            viewModel.consumePrefillPrompt()
        }
    }

    val density = LocalDensity.current
    val isImeVisible = WindowInsets.ime.getBottom(density) > 0
    val listState = rememberLazyListState()
    LaunchedEffect(uiState.messages.size, uiState.isStreaming, uiState.streamingBuffer.length / 80, isImeVisible) {
        if (uiState.messages.isNotEmpty() || uiState.isStreaming) {
            val targetIdx = (listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)
            listState.animateScrollToItem(targetIdx)
        }
    }

    val bottomClearance = LocalVedicFloatingNavBottomPadding.current
    val isDockedNavBar = LocalVedicNavBarIsDocked.current

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                navigationIcon = {
                    IconButton(
                        onClick = { showHistorySheet = true },
                        modifier = Modifier.testTag("ai_history_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "Conversation threads",
                        )
                    }
                },
                title = {
                    val active = uiState.activeProvider
                    val readyLocalName = uiState.localModels.firstOrNull { it.isReady }?.displayName
                    val providerLabel = active?.headerStatusLabel(readyLocalName) ?: "Select AI Provider"
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showProviderModelSheet = true }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("ai_provider_header_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        VedicDynamicAppLogo(
                            size = 30.dp,
                            shape = RoundedCornerShape(9.dp),
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                            contentDescription = "Vedic AI logo",
                        )
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Vedic AI",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = "Switch AI provider and model",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = if (uiState.localOnlyAiMode) "Offline · $providerLabel" else providerLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.startNewConversation() },
                        modifier = Modifier.testTag("ai_new_conversation_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "New conversation",
                        )
                    }
                    VedicTopBarActions(
                        onOpenSearch = onOpenSearch,
                        onOpenSettings = onOpenSettings,
                    )
                },
            )
        },
        bottomBar = {
            VedicAiComposerBar(
                inputQuery = inputQuery,
                onInputChange = { inputQuery = it },
                isStreaming = uiState.isStreaming,
                selectedMode = uiState.selectedMode,
                aiResponseLanguageCode = uiState.aiResponseLanguageCode,
                includePersonalNotes = uiState.includePersonalNotesInRag,
                webSearchEnabled = uiState.webSearchEnabled,
                attachedNoteTitle = uiState.targetNoteTitleForSummaryPreview,
                focusPassageUrn = uiState.focusPassageUrn,
                localOnlyAiMode = uiState.localOnlyAiMode,
                pendingAttachments = uiState.pendingAttachments,
                isProcessingAttachment = uiState.isProcessingAttachment,
                bottomClearance = bottomClearance,
                isDockedNavBar = isDockedNavBar,
                onOpenAttachmentMenu = { showAttachmentSheet = true },
                onRemoveAttachment = viewModel::removePendingAttachment,
                onOpenModes = { showModeSheet = true },
                onOpenLanguagePicker = { showLanguageSheet = true },
                onToggleNotes = viewModel::toggleIncludePersonalNotes,
                onToggleWebSearch = viewModel::toggleWebSearch,
                onOpenAttachNote = { showAttachNoteSheet = true },
                onClearFocusPassage = viewModel::clearFocusPassage,
                onOpenAiSettings = onOpenAiSettings,
                onStopStreaming = viewModel::stopStreaming,
                onSend = {
                    val prompt = inputQuery.trim()
                    if (prompt.isNotEmpty() || uiState.pendingAttachments.isNotEmpty()) {
                        viewModel.submitQuery(prompt)
                        inputQuery = ""
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 820.dp),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                if (uiState.statusBanner != null) {
                    item(key = "status_banner") {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = uiState.statusBanner!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = viewModel::dismissStatusBanner) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }
                }

                if (!uiState.hasConfiguredBackend) {
                    item(key = "setup_model_banner") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.72f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = if (uiState.localOnlyAiMode) {
                                        "Offline-Only Mode Active"
                                    } else {
                                        "Connect Your AI Provider"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                Text(
                                    text = "Add an API key for NVIDIA AI (NIM), Google Gemini, OpenAI, Anthropic, or connect Local Ollama / on-device LiteRT-LM. Your active model also powers Reader explanations and translations.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { showProviderModelSheet = true },
                                        modifier = Modifier.testTag("ai_quick_configure_provider_cta"),
                                    ) {
                                        Text("Select Provider & Key")
                                    }
                                    OutlinedButton(
                                        onClick = onOpenAiSettings,
                                        modifier = Modifier.testTag("ai_open_provider_settings_cta"),
                                    ) {
                                        Text("Full AI Settings")
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.messages.isEmpty() && !uiState.isStreaming) {
                    item(key = "welcome_canvas") {
                        AiWelcomeCanvas(
                            selectedMode = uiState.selectedMode,
                            focusPassageUrn = uiState.focusPassageUrn,
                            onSelectStarter = { starter ->
                                viewModel.selectMode(starter.mode)
                                viewModel.submitQuery(starter.prompt)
                            },
                            onOpenModes = { showModeSheet = true },
                        )
                    }
                }

                items(uiState.messages, key = { it.id }) { msg ->
                    if (msg.role.equals("USER", ignoreCase = true)) {
                        val isEditingThis = editingMessageId == msg.id
                        ModernUserMessageBubble(
                            messageId = msg.id,
                            content = msg.content,
                            isEditing = isEditingThis,
                            editDraft = editingDraftText,
                            isStreaming = uiState.isStreaming,
                            onCopy = { clipboard.setText(AnnotatedString(msg.content)) },
                            onStartEdit = {
                                editingMessageId = msg.id
                                editingDraftText = msg.content
                            },
                            onEditDraftChange = { editingDraftText = it },
                            onCancelEdit = {
                                editingMessageId = null
                                editingDraftText = ""
                            },
                            onSaveEditAndRegenerate = {
                                val edited = editingDraftText.trim()
                                if (edited.isNotEmpty()) {
                                    editingMessageId = null
                                    editingDraftText = ""
                                    viewModel.editUserMessageAndRegenerate(
                                        messageId = msg.id,
                                        updatedPrompt = edited,
                                    )
                                }
                            },
                        )
                    } else {
                        ModernAssistantReply(
                            message = msg,
                            targetNoteTitle = uiState.targetNoteTitleForSummaryPreview,
                            showApplyToNote = uiState.targetNoteIdForSummaryPreview != null,
                            onCitationClick = onOpenReader,
                            onOpenWebUrl = onOpenWebUrl,
                            onCopy = { clipboard.setText(AnnotatedString(msg.content)) },
                            onShare = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, msg.content)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Vedic AI Study Note"))
                            },
                            onBranch = { viewModel.branchFromMessage(msg.id) },
                            onSaveToNotes = { viewModel.saveAssistantReplyAsNote(msg) },
                            onAppendToExistingNote = if (uiState.availableNotes.isNotEmpty()) {
                                { appendTargetMessage = msg }
                            } else {
                                null
                            },
                            onCreateFlashcards = { viewModel.createFlashcardsFromReply(msg) },
                            onApplyToTargetNote = { viewModel.applyPreviewSummaryToTargetNote(msg.content) },
                        )
                    }
                }

                if (uiState.isStreaming) {
                    item(key = "streaming_reply") {
                        ModernStreamingReply(
                            buffer = uiState.streamingBuffer,
                            retrievedCount = uiState.streamingRetrievedRefs.size,
                        )
                    }
                }

                item(key = "bottom_spacer") {
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }

    // Study Mode Selector Bottom Sheet (replaces cluttered 16-chip strip)
    if (showModeSheet) {
        ModalBottomSheet(onDismissRequest = { showModeSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Study Mode",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Tailor how Vedic AI grounds, explains, and structures responses across your scripture library.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                ) {
                    items(VedicAiMode.entries, key = { it.name }) { mode ->
                        val selected = mode == uiState.selectedMode
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = if (selected) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                            } else {
                                null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    viewModel.selectMode(mode)
                                    showModeSheet = false
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mode.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = mode.systemDirective,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = "Selected mode",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    uiState.pendingCloudConsent?.let { consent ->
        var dontAskAgain by remember(consent) { mutableStateOf(true) }
        AlertDialog(
            onDismissRequest = viewModel::dismissPendingCloudConsent,
            title = { Text("Cloud AI Privacy Confirmation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        buildString {
                            append("Sending this question and retrieved scripture snippets to external provider '${consent.provider.displayName}' (${consent.provider.baseUrl}).")
                            if (consent.provider.isFreeKeylessCloud) {
                                append("\n\nFree Keyless Public Gateway: No account or API key is required, though public nodes process prompts externally — avoid including personal secrets.")
                            }
                            if (consent.includesNotes) {
                                append("\n\nNote: 'My Notes' is enabled, so matching personal study notes will also be included in the prompt.")
                            } else {
                                append("\n\nPersonal notes are NOT included. You can switch to Local-Only AI anytime in Settings → Vedic AI.")
                            }
                        },
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { dontAskAgain = !dontAskAgain }
                            .testTag("cloud_consent_dont_ask_row"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Checkbox(
                                checked = dontAskAgain,
                                onCheckedChange = { dontAskAgain = it },
                                modifier = Modifier.testTag("cloud_consent_dont_ask_checkbox"),
                            )
                            Text(
                                text = "Don't ask me again for Cloud AI requests",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmPendingCloudConsent(dontAskAgain = dontAskAgain) },
                    modifier = Modifier.testTag("cloud_consent_approve_button"),
                ) {
                    Text("Approve & Send")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissPendingCloudConsent) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showAttachmentSheet) {
        ModalBottomSheet(onDismissRequest = { showAttachmentSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Attach to Vedic AI",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Upload images, JSON, text, PDFs, documents, or capture a live photo or video.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AiAttachTile(
                        icon = Icons.Outlined.PhotoCamera,
                        label = "Camera Photo",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_attach_camera_photo"),
                        onClick = {
                            showAttachmentSheet = false
                            runCatching {
                                val (uri, file) = AiAttachmentHelper.createCapturePhotoUri(context)
                                pendingCaptureUri = uri
                                pendingCaptureName = file.name
                                takePhotoLauncher.launch(uri)
                            }.onFailure {
                                viewModel.showStatusMessage("Camera unavailable on this device.")
                            }
                        },
                    )
                    AiAttachTile(
                        icon = Icons.Outlined.Videocam,
                        label = "Record Video",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_attach_record_video"),
                        onClick = {
                            showAttachmentSheet = false
                            runCatching {
                                val (uri, file) = AiAttachmentHelper.createCaptureVideoUri(context)
                                pendingCaptureUri = uri
                                pendingCaptureName = file.name
                                captureVideoLauncher.launch(uri)
                            }.onFailure {
                                viewModel.showStatusMessage("Video recorder unavailable on this device.")
                            }
                        },
                    )
                    AiAttachTile(
                        icon = Icons.Outlined.Image,
                        label = "Gallery",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_attach_gallery"),
                        onClick = {
                            showAttachmentSheet = false
                            visualMediaPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
                            )
                        },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AiAttachTile(
                        icon = Icons.Outlined.DataObject,
                        label = "JSON / Text",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_attach_json_text"),
                        onClick = {
                            showAttachmentSheet = false
                            documentPickerLauncher.launch(
                                arrayOf("application/json", "text/*", "application/xml"),
                            )
                        },
                    )
                    AiAttachTile(
                        icon = Icons.Outlined.UploadFile,
                        label = "PDF & Docs",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_attach_all_files"),
                        onClick = {
                            showAttachmentSheet = false
                            documentPickerLauncher.launch(arrayOf("*/*"))
                        },
                    )
                    AiAttachTile(
                        icon = Icons.Outlined.AttachFile,
                        label = "Study Note",
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_attach_study_note"),
                        onClick = {
                            showAttachmentSheet = false
                            showAttachNoteSheet = true
                        },
                    )
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showHistorySheet) {
        val filteredConvs = remember(uiState.conversations, historySearchQuery) {
            val q = historySearchQuery.trim()
            if (q.isEmpty()) {
                uiState.conversations
            } else {
                uiState.conversations.filter {
                    it.title.contains(q, ignoreCase = true) ||
                        it.folderName?.contains(q, ignoreCase = true) == true
                }
            }
        }
        ModalBottomSheet(onDismissRequest = { showHistorySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Threads", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (uiState.activeConversationId != null) {
                            TextButton(onClick = { showFolderDialog = true }) {
                                Icon(Icons.Outlined.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Folder")
                            }
                        }
                        FilledTonalButton(
                            onClick = {
                                viewModel.startNewConversation()
                                showHistorySheet = false
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New")
                        }
                    }
                }
                OutlinedTextField(
                    value = historySearchQuery,
                    onValueChange = { historySearchQuery = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    placeholder = { Text("Search threads or folders") },
                )
                if (filteredConvs.isEmpty()) {
                    Text(
                        "No conversations yet. Start asking about any scripture.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 12.dp),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(filteredConvs, key = { it.id }) { conv ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        viewModel.selectConversation(conv.id)
                                        showHistorySheet = false
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (conv.id == uiState.activeConversationId) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = conv.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        val sub = listOfNotNull(
                                            conv.aiMode.shortLabel,
                                            conv.folderName?.let { "Folder: $it" },
                                            if (conv.parentConversationId != null) "Branched" else null,
                                        ).joinToString(" · ")
                                        Text(
                                            text = sub,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteConversation(conv.id) }) {
                                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete conversation")
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showLanguageSheet) {
        ModalBottomSheet(onDismissRequest = { showLanguageSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Vedic AI Response Language",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Vedic AI will strictly reply in your chosen language — even if you ask in English.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(VedicLanguageCatalog.all, key = { it.code }) { lang ->
                        val selected = uiState.aiResponseLanguageCode.equals(lang.code, ignoreCase = true)
                        Surface(
                            onClick = {
                                viewModel.setAiResponseLanguage(lang.code)
                                showLanguageSheet = false
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.78f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_lang_option_${lang.code}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = lang.englishName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "${lang.nativeLabel} · ${lang.scriptHint}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selected language",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showAttachNoteSheet) {
        ModalBottomSheet(onDismissRequest = { showAttachNoteSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Attach Note Context", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (uiState.targetNoteIdForSummaryPreview != null) {
                        TextButton(
                            onClick = {
                                viewModel.clearAttachedNote()
                                showAttachNoteSheet = false
                            },
                        ) { Text("Clear") }
                    }
                }
                if (uiState.availableNotes.isEmpty()) {
                    Text(
                        "No notes yet. Create a note in Vedic Notes to attach it here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    uiState.availableNotes.take(12).forEach { note ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    viewModel.attachNoteContext(note)
                                    showAttachNoteSheet = false
                                },
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(note.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = note.markdownBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    val msgToAppend = appendTargetMessage
    if (msgToAppend != null) {
        ModalBottomSheet(onDismissRequest = { appendTargetMessage = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Append Reply to Note", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "Choose a destination note. A version snapshot is always saved before appending.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                uiState.availableNotes.take(12).forEach { note ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                appendTargetMessage = null
                                pendingAppendConfirmation = note to msgToAppend
                            },
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(note.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = note.markdownBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    pendingAppendConfirmation?.let { (note, msg) ->
        AlertDialog(
            onDismissRequest = { pendingAppendConfirmation = null },
            title = { Text("Confirm Append to Note") },
            text = {
                Text("Append this reply to '${note.title}'? Existing content stays untouched and a revision snapshot is saved automatically.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.appendAssistantReplyToNote(note.id, msg)
                        pendingAppendConfirmation = null
                    },
                ) { Text("Append") }
            },
            dismissButton = {
                TextButton(onClick = { pendingAppendConfirmation = null }) { Text("Cancel") }
            },
        )
    }

    if (showFolderDialog) {
        AlertDialog(
            onDismissRequest = { showFolderDialog = false },
            title = { Text("Assign Folder") },
            text = {
                OutlinedTextField(
                    value = folderDialogText,
                    onValueChange = { folderDialogText = it },
                    label = { Text("Folder name (e.g. Karma Yoga)") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.assignFolderToActiveConversation(folderDialogText)
                        folderDialogText = ""
                        showFolderDialog = false
                    },
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showFolderDialog = false }) { Text("Cancel") }
            },
        )
    }

    if (showProviderModelSheet) {
        AiQuickProviderAndModelSheet(
            uiState = uiState,
            onDismiss = { showProviderModelSheet = false },
            onSelectProvider = viewModel::selectProvider,
            onSelectModel = viewModel::selectModelForActiveProvider,
            onFetchModels = viewModel::fetchModelsForDraft,
            onSaveApiKeyAndModel = { provider, apiKey, modelId ->
                viewModel.saveProviderProfile(
                    providerId = provider.id,
                    kind = provider.kind,
                    displayName = provider.displayName,
                    baseUrl = provider.baseUrl,
                    defaultModel = modelId.ifBlank {
                        provider.visibleActiveModelOrNull().orEmpty()
                    },
                    apiKey = apiKey.takeIf { it.isNotBlank() },
                    activate = true,
                )
            },
            onOpenFullSettings = {
                showProviderModelSheet = false
                onOpenAiSettings()
            },
        )
    }
}

@Composable
private fun AiWelcomeCanvas(
    selectedMode: VedicAiMode,
    focusPassageUrn: String?,
    onSelectStarter: (VedicStarterPrompt) -> Unit,
    onOpenModes: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Dynamic App Logo Hero Emblem (syncs live with Settings -> App Icon)
        Box(
            modifier = Modifier
                .size(74.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            VedicDynamicAppLogo(
                size = 62.dp,
                shape = RoundedCornerShape(18.dp),
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.32f),
                borderWidth = 1.2.dp,
                contentDescription = "Vedic AI logo",
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Text(
                text = "What shall we study today?",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = "Grounded in your offline Vedic scripture library with verified verse citations.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (!focusPassageUrn.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "Focused on $focusPassageUrn",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        // 2x2 Gemini / ChatGPT-style starter prompt cards
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DEFAULT_STARTERS.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { starter ->
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectStarter(starter) },
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = starter.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = starter.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Subtle active mode pill
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onOpenModes),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Mode: ${selectedMode.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ModernUserMessageBubble(
    messageId: String,
    content: String,
    isEditing: Boolean,
    editDraft: String,
    isStreaming: Boolean,
    onCopy: () -> Unit,
    onStartEdit: () -> Unit,
    onEditDraftChange: (String) -> Unit,
    onCancelEdit: () -> Unit,
    onSaveEditAndRegenerate: () -> Unit,
) {
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1500)
            copied = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        horizontalAlignment = Alignment.End,
    ) {
        if (isEditing) {
            Surface(
                modifier = Modifier.fillMaxWidth(0.95f),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "Edit prompt & regenerate",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    OutlinedTextField(
                        value = editDraft,
                        onValueChange = onEditDraftChange,
                        minLines = 2,
                        maxLines = 8,
                        placeholder = { Text("Update your prompt…") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_user_edit_input"),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = onCancelEdit,
                            modifier = Modifier.testTag("ai_user_edit_cancel"),
                        ) {
                            Text("Cancel")
                        }
                        FilledTonalButton(
                            onClick = onSaveEditAndRegenerate,
                            enabled = editDraft.isNotBlank() && !isStreaming,
                            modifier = Modifier.testTag("ai_user_edit_save"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("Save & Regenerate")
                        }
                    }
                }
            }
        } else {
            Surface(
                modifier = Modifier.widthIn(max = 310.dp),
                shape = RoundedCornerShape(
                    topStart = 22.dp,
                    topEnd = 22.dp,
                    bottomStart = 22.dp,
                    bottomEnd = 6.dp,
                ),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ) {
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 23.sp),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(top = 2.dp),
            ) {
                IconButton(
                    onClick = {
                        onCopy()
                        copied = true
                    },
                    modifier = Modifier.size(30.dp),
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Copy prompt",
                        tint = if (copied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(15.dp),
                    )
                }
                IconButton(
                    onClick = onStartEdit,
                    enabled = !isStreaming,
                    modifier = Modifier
                        .size(30.dp)
                        .testTag("ai_user_edit_button_$messageId"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "Edit prompt",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(15.dp),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModernAssistantReply(
    message: AiMessageModel,
    targetNoteTitle: String?,
    showApplyToNote: Boolean,
    onCitationClick: (scriptureId: String, passageUrn: String) -> Unit,
    onOpenWebUrl: (url: String, title: String?) -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onBranch: () -> Unit,
    onSaveToNotes: () -> Unit,
    onAppendToExistingNote: (() -> Unit)?,
    onCreateFlashcards: () -> Unit,
    onApplyToTargetNote: () -> Unit,
) {
    var showMoreActions by remember(message.id) { mutableStateOf(false) }
    var copied by remember(message.id) { mutableStateOf(false) }
    val webLinks = remember(message.content) {
        com.vedic.app.core.ui.extractMarkdownWebLinks(message.content)
    }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Minimal editorial attribution header (ChatGPT / Gemini style — no heavy card wrapper)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            VedicDynamicAppLogo(
                size = 26.dp,
                shape = CircleShape,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f),
                contentDescription = "Vedic AI avatar",
            )
            Text(
                text = "Vedic AI",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (message.verifiedCitations.isNotEmpty()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Verified,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "${message.verifiedCitations.size} verified",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            if (webLinks.isNotEmpty()) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Language,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "${webLinks.size} web",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }
        }

        // Clean full-width editorial Markdown prose directly on the canvas
        VedicMarkdownContent(
            markdown = message.content,
            textColor = MaterialTheme.colorScheme.onSurface,
            accentColor = MaterialTheme.colorScheme.primary,
            mutedColor = MaterialTheme.colorScheme.onSurfaceVariant,
            onOpenUrl = { url -> onOpenWebUrl(url, null) },
        )

        // Sleek horizontal scrollable verified citation pills
        if (message.verifiedCitations.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(message.verifiedCitations, key = { it.canonicalUrn }) { citation ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onCitationClick(citation.scriptureId, citation.canonicalUrn) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = citation.displayLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // Clickable Web Reference Link Cards (open directly inside Vedic In-App Browser)
        if (webLinks.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
            ) {
                items(webLinks, key = { it.url }) { link ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.32f),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f),
                        ),
                        modifier = Modifier
                            .widthIn(max = 240.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenWebUrl(link.url, link.title) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = "Open in Vedic browser",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(15.dp),
                            )
                            Column {
                                Text(
                                    text = link.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = link.domain,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showApplyToNote) {
            FilledTonalButton(
                onClick = onApplyToTargetNote,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Icon(Icons.AutoMirrored.Outlined.NoteAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (!targetNoteTitle.isNullOrBlank()) {
                        "Apply to '${targetNoteTitle.take(24)}'"
                    } else {
                        "Apply Summary to Attached Note"
                    },
                )
            }
        }

        // Minimalist bottom action toolbar (ChatGPT / Gemini style)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            IconButton(
                onClick = {
                    onCopy()
                    copied = true
                },
                modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
            ) {
                AnimatedContent(targetState = copied, label = "copy_state") { isCopied ->
                    Icon(
                        imageVector = if (isCopied) Icons.Filled.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Copy response",
                        tint = if (isCopied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            IconButton(
                onClick = onSaveToNotes,
                modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.BookmarkAdd,
                    contentDescription = "Save to Notes",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            if (onAppendToExistingNote != null) {
                IconButton(
                    onClick = onAppendToExistingNote,
                    modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.NoteAdd,
                        contentDescription = "Append to existing note",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            IconButton(
                onClick = onShare,
                modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share response",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            Box {
                IconButton(
                    onClick = { showMoreActions = true },
                    modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.MoreHoriz,
                        contentDescription = "More response actions",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
                DropdownMenu(
                    expanded = showMoreActions,
                    onDismissRequest = { showMoreActions = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("Branch Conversation") },
                        leadingIcon = { Icon(Icons.Outlined.ForkRight, contentDescription = null) },
                        onClick = {
                            showMoreActions = false
                            onBranch()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Create Study Flashcards") },
                        leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null) },
                        onClick = {
                            showMoreActions = false
                            onCreateFlashcards()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ModernStreamingReply(
    buffer: String,
    retrievedCount: Int,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ai_thinking_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            VedicDynamicAppLogo(
                size = 26.dp,
                shape = CircleShape,
                borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                modifier = Modifier.alpha(pulseAlpha),
                contentDescription = "Vedic AI thinking",
            )
            Text(
                text = when {
                    buffer.isNotBlank() -> "Vedic AI"
                    retrievedCount > 0 -> "Synthesizing from $retrievedCount passage(s)…"
                    else -> "Searching sacred corpus…"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.alpha(if (buffer.isBlank()) pulseAlpha else 1f),
            )
        }

        if (buffer.isNotBlank()) {
            VedicMarkdownContent(
                markdown = buffer,
                textColor = MaterialTheme.colorScheme.onSurface,
                accentColor = MaterialTheme.colorScheme.primary,
                mutedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                isStreaming = true,
            )
        }
    }
}

@Composable
private fun VedicAiComposerBar(
    inputQuery: String,
    onInputChange: (String) -> Unit,
    isStreaming: Boolean,
    selectedMode: VedicAiMode,
    aiResponseLanguageCode: String,
    includePersonalNotes: Boolean,
    webSearchEnabled: Boolean,
    attachedNoteTitle: String?,
    focusPassageUrn: String?,
    localOnlyAiMode: Boolean,
    pendingAttachments: List<AiAttachmentPayload>,
    isProcessingAttachment: Boolean,
    bottomClearance: androidx.compose.ui.unit.Dp,
    isDockedNavBar: Boolean,
    onOpenAttachmentMenu: () -> Unit,
    onRemoveAttachment: (String) -> Unit,
    onOpenModes: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onToggleNotes: () -> Unit,
    onToggleWebSearch: () -> Unit,
    onOpenAttachNote: () -> Unit,
    onClearFocusPassage: () -> Unit,
    onOpenAiSettings: () -> Unit,
    onStopStreaming: () -> Unit,
    onSend: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        MaterialTheme.colorScheme.surface,
                    ),
                ),
            )
            .windowInsetsPadding(
                if (!isDockedNavBar) {
                    WindowInsets.navigationBars.union(WindowInsets.ime)
                } else {
                    WindowInsets.ime
                },
            )
            .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = bottomClearance + 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Pending multimodal attachment previews (images, videos, JSON, PDF, documents)
        if (pendingAttachments.isNotEmpty() || isProcessingAttachment) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(pendingAttachments, key = { it.id }) { att ->
                    AiAttachmentPreviewChip(
                        attachment = att,
                        onRemove = { onRemoveAttachment(att.id) },
                    )
                }
                if (isProcessingAttachment) {
                    item(key = "att_loading") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Text("Preparing file…", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // Compact context chips row above the floating pill
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            item(key = "mode_pill") {
                ComposerCompactChip(
                    label = selectedMode.shortLabel,
                    selected = selectedMode != VedicAiMode.GENERAL_ASK,
                    leadingIcon = Icons.Outlined.Tune,
                    onClick = onOpenModes,
                )
            }
            item(key = "ai_language_pill") {
                val activeLangSpec = remember(aiResponseLanguageCode) {
                    VedicLanguageCatalog.findByCode(aiResponseLanguageCode)
                }
                ComposerCompactChip(
                    label = if (activeLangSpec.code == "en") "English" else activeLangSpec.nativeLabel,
                    selected = activeLangSpec.code != "en",
                    leadingIcon = Icons.Outlined.Translate,
                    onClick = onOpenLanguagePicker,
                )
            }
            item(key = "web_search_pill") {
                ComposerCompactChip(
                    label = if (webSearchEnabled) "Web Search ON" else "Web Search",
                    selected = webSearchEnabled,
                    leadingIcon = Icons.Outlined.Language,
                    onClick = onToggleWebSearch,
                )
            }
            item(key = "notes_rag_pill") {
                ComposerCompactChip(
                    label = if (includePersonalNotes) "+ My Notes" else "Scriptures",
                    selected = includePersonalNotes,
                    onClick = onToggleNotes,
                )
            }
            item(key = "attach_note_pill") {
                ComposerCompactChip(
                    label = attachedNoteTitle?.take(18) ?: "Attach Note",
                    selected = attachedNoteTitle != null,
                    leadingIcon = Icons.Outlined.AttachFile,
                    onClick = onOpenAttachNote,
                )
            }
            if (focusPassageUrn != null) {
                item(key = "focus_urn_pill") {
                    ComposerCompactChip(
                        label = focusPassageUrn.substringAfter("vedic:"),
                        selected = true,
                        trailingIcon = Icons.Outlined.Close,
                        onClick = onClearFocusPassage,
                    )
                }
            }
            if (localOnlyAiMode) {
                item(key = "offline_lock_pill") {
                    ComposerCompactChip(
                        label = "Offline Lock",
                        selected = true,
                        leadingIcon = Icons.Outlined.WifiOff,
                        onClick = onOpenAiSettings,
                    )
                }
            }
        }

        // Sleek floating ChatGPT / Gemini pill input with `+` Multimodal Attach button
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
            tonalElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                IconButton(
                    onClick = onOpenAttachmentMenu,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.85f))
                        .testTag("ai_attach_plus_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Attach file, photo, video, JSON, or document",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .sizeIn(minHeight = 40.dp)
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (inputQuery.isEmpty()) {
                        Text(
                            text = if (pendingAttachments.isNotEmpty()) "Ask about attached file(s)…" else "Ask Vedic AI…",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        )
                    }
                    BasicTextField(
                        value = inputQuery,
                        onValueChange = onInputChange,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_prompt_input"),
                    )
                }

                if (isStreaming) {
                    IconButton(
                        onClick = onStopStreaming,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.errorContainer)
                            .testTag("ai_stop_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = "Stop generating",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                } else {
                    val canSend = inputQuery.isNotBlank() || pendingAttachments.isNotEmpty()
                    IconButton(
                        onClick = onSend,
                        enabled = canSend,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                if (canSend) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                },
                            )
                            .testTag("ai_send_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowUpward,
                            contentDescription = "Ask Vedic AI",
                            tint = if (canSend) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                            },
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiAttachTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AiAttachmentPreviewChip(
    attachment: AiAttachmentPayload,
    onRemove: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (!attachment.previewUri.isNullOrBlank()) {
                AsyncImage(
                    model = attachment.previewUri,
                    contentDescription = attachment.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp)),
                )
            } else {
                val icon = when (attachment.kind) {
                    AiAttachmentKind.IMAGE -> Icons.Outlined.Image
                    AiAttachmentKind.VIDEO -> Icons.Outlined.Videocam
                    AiAttachmentKind.JSON -> Icons.Outlined.DataObject
                    AiAttachmentKind.TEXT -> Icons.Outlined.Description
                    AiAttachmentKind.DOCUMENT -> if (attachment.mimeType == "application/pdf") {
                        Icons.Outlined.PictureAsPdf
                    } else {
                        Icons.Outlined.UploadFile
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = attachment.kind.label,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
            Column(modifier = Modifier.widthIn(max = 136.dp)) {
                Text(
                    text = attachment.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${attachment.kind.label} · ${AiAttachmentHelper.formatFileSize(attachment.sizeBytes)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Close,
                    contentDescription = "Remove attachment",
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun ComposerCompactChip(
    label: String,
    selected: Boolean,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
) {
    Surface(
        shape = CircleShape,
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            1.dp,
            if (selected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            },
        ),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
    }
}
