package com.vedic.app.feature.ai

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.ForkRight
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.SettingsInputComponent
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.ai.AiMessageModel
import com.vedic.app.core.ai.VedicAiMode
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.model.ExplanationClassification
import com.vedic.app.core.ui.ProvenanceBadge
import com.vedic.app.core.ui.VedicSurfaceCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiRouteScreen(
    initialPassageUrn: String?,
    onConsumeInitialPassage: () -> Unit,
    onOpenReader: (scriptureId: String, passageUrn: String) -> Unit,
    onOpenPersonalisation: () -> Unit,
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
    var inputQuery by rememberSaveable { mutableStateOf("") }
    var showProvidersSheet by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    var folderDialogText by remember { mutableStateOf("") }
    var showFolderDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    LaunchedEffect(uiState.messages.size, uiState.isStreaming) {
        if (uiState.messages.isNotEmpty() || uiState.isStreaming) {
            val lastIdx = (uiState.messages.size + 1).coerceAtLeast(0)
            listState.animateScrollToItem(lastIdx)
        }
    }

    val bottomClearance = LocalVedicFloatingNavBottomPadding.current

    Scaffold(
        modifier = modifier,
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                title = {
                    Column {
                        Text("Vedic AI", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        val providerLabel = uiState.activeProvider?.displayName ?: "Configure Provider"
                        Text(
                            text = if (uiState.localOnlyAiMode) "Local-Only · $providerLabel" else providerLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.startNewConversation() }) {
                        Icon(Icons.Outlined.Add, contentDescription = "New Conversation")
                    }
                    IconButton(onClick = { showHistorySheet = true }) {
                        Icon(Icons.Outlined.History, contentDescription = "Threads & Folders")
                    }
                    IconButton(onClick = { showProvidersSheet = true }) {
                        Icon(Icons.Outlined.SettingsInputComponent, contentDescription = "AI Providers & Models")
                    }
                },
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = bottomClearance),
                color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.94f),
                tonalElevation = 3.dp,
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilterChip(
                            selected = uiState.includePersonalNotesInRag,
                            onClick = viewModel::toggleIncludePersonalNotes,
                            label = { Text(if (uiState.includePersonalNotesInRag) "Notes Included" else "Scriptures Only") },
                        )
                        if (uiState.focusPassageUrn != null) {
                            AssistChip(
                                onClick = viewModel::clearFocusPassage,
                                label = { Text("Focus: ${uiState.focusPassageUrn}") },
                                trailingIcon = {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear focus", modifier = Modifier.size(16.dp))
                                },
                            )
                        }
                        if (uiState.localOnlyAiMode) {
                            AssistChip(
                                onClick = { showProvidersSheet = true },
                                leadingIcon = { Icon(Icons.Outlined.WifiOff, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Offline Lock") },
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = inputQuery,
                            onValueChange = { inputQuery = it },
                            placeholder = { Text("Ask a scripture question, BG ref, or grammar query…") },
                            modifier = Modifier.weight(1f),
                            maxLines = 3,
                            shape = RoundedCornerShape(24.dp),
                        )
                        if (uiState.isStreaming) {
                            IconButton(
                                onClick = viewModel::stopStreaming,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.errorContainer),
                            ) {
                                Icon(Icons.Outlined.Stop, contentDescription = "Stop generating", tint = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        } else {
                            IconButton(
                                onClick = {
                                    val prompt = inputQuery.trim()
                                    if (prompt.isNotEmpty()) {
                                        viewModel.submitQuery(prompt)
                                        inputQuery = ""
                                    }
                                },
                                enabled = inputQuery.isNotBlank(),
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Ask Vedic AI",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "mode_strip") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(VedicAiMode.entries, key = { it.name }) { mode ->
                        FilterChip(
                            selected = uiState.selectedMode == mode,
                            onClick = { viewModel.selectMode(mode) },
                            label = { Text(mode.shortLabel) },
                        )
                    }
                }
            }

            if (uiState.statusBanner != null) {
                item(key = "status_banner") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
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

            if (uiState.messages.isEmpty() && !uiState.isStreaming) {
                item(key = "starter_prompts") {
                    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Scripture-Grounded Research Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Active Mode: ${uiState.selectedMode.displayName}\n${uiState.selectedMode.systemDirective}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        val starters = listOf(
                            "Explain Bhagavad Gita 2.47 for a student without attachment",
                            "Break down Sanskrit words in BG 2.47",
                            "Compare BG 2.47 and BG 18.66 on surrender vs duty",
                        )
                        starters.forEach { sample ->
                            AssistChip(
                                onClick = { inputQuery = sample },
                                label = { Text(sample, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { showProvidersSheet = true }) {
                                Text("Configure Models / API Keys")
                            }
                            TextButton(onClick = onOpenPersonalisation) {
                                Text("Privacy Settings")
                            }
                        }
                    }
                }
            }

            items(uiState.messages, key = { it.id }) { msg ->
                if (msg.role.equals("USER", ignoreCase = true)) {
                    UserQueryBubble(content = msg.content)
                } else {
                    ResearchAnswerCard(
                        message = msg,
                        onCitationClick = onOpenReader,
                        onBranch = { viewModel.branchFromMessage(msg.id) },
                        onSaveToNotes = { viewModel.saveAssistantReplyAsNote(msg) },
                        showApplyToNote = uiState.targetNoteIdForSummaryPreview != null,
                        onApplyToTargetNote = { viewModel.applyPreviewSummaryToTargetNote(msg.content) },
                    )
                }
            }

            if (uiState.isStreaming) {
                item(key = "streaming_card") {
                    VedicSurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ProvenanceBadge(ExplanationClassification.AI_GENERATED)
                            Text(
                                text = "Grounding in ${uiState.streamingRetrievedRefs.size} passage(s)…",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = uiState.streamingBuffer.ifBlank { "Synthesizing grounded response…" },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }

    uiState.pendingCloudConsent?.let { consent ->
        AlertDialog(
            onDismissRequest = viewModel::dismissPendingCloudConsent,
            title = { Text("Cloud AI Privacy Confirmation") },
            text = {
                Text(
                    "Sending this question and retrieved scripture snippets to external provider '${consent.provider.displayName}' (${consent.provider.baseUrl})." +
                        if (consent.includesNotes) {
                            "\n\nWARNING: 'Notes Included' is enabled, so matching personal study notes will also be included in the prompt."
                        } else {
                            "\n\nPersonal notes are NOT included. You can switch to Local-Only AI (LiteRT-LM / Ollama) anytime."
                        },
                )
            },
            confirmButton = {
                Button(onClick = viewModel::confirmPendingCloudConsent) {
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

    if (showHistorySheet) {
        ModalBottomSheet(onDismissRequest = { showHistorySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Conversations & Folders", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    if (uiState.activeConversationId != null) {
                        TextButton(onClick = { showFolderDialog = true }) {
                            Icon(Icons.Outlined.Folder, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("Set Folder")
                        }
                    }
                }
                if (uiState.conversations.isEmpty()) {
                    Text(
                        "No saved threads yet. Start asking questions to organize folders or branch replies.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    uiState.conversations.forEach { conv ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectConversation(conv.id)
                                    showHistorySheet = false
                                },
                            shape = RoundedCornerShape(14.dp),
                            color = if (conv.id == uiState.activeConversationId) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(conv.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val sub = listOfNotNull(
                                        conv.aiMode.shortLabel,
                                        conv.folderName?.let { "Folder: $it" },
                                        if (conv.parentConversationId != null) "Branched" else null,
                                    ).joinToString(" · ")
                                    Text(sub, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { viewModel.deleteConversation(conv.id) }) {
                                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete conversation")
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(18.dp))
            }
        }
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

    if (showProvidersSheet) {
        AiProviderAndModelSheet(
            uiState = uiState,
            onDismiss = { showProvidersSheet = false },
            onSelectProvider = viewModel::selectProvider,
            onSaveProviderProfile = viewModel::saveProviderProfile,
            onTestProvider = viewModel::testProvider,
            onRemoveApiKey = viewModel::removeApiKey,
            onImportLiteRtModel = viewModel::importLiteRtModel,
            onUpdateLocalModelBackend = viewModel::updateLocalModelBackend,
            onDeleteLocalModel = viewModel::deleteLocalModel,
            onToggleLocalOnlyMode = viewModel::setLocalOnlyAiMode,
        )
    }
}

@Composable
private fun UserQueryBubble(content: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.84f),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 6.dp),
            color = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResearchAnswerCard(
    message: AiMessageModel,
    onCitationClick: (scriptureId: String, passageUrn: String) -> Unit,
    onBranch: () -> Unit,
    onSaveToNotes: () -> Unit,
    showApplyToNote: Boolean,
    onApplyToTargetNote: () -> Unit,
) {
    VedicSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProvenanceBadge(ExplanationClassification.AI_GENERATED)
            Row {
                IconButton(onClick = onBranch, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.ForkRight, contentDescription = "Branch from reply", modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onSaveToNotes, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Outlined.BookmarkAdd, contentDescription = "Save reply to Notes", modifier = Modifier.size(18.dp))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = message.content,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )

        if (message.verifiedCitations.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(Modifier.height(8.dp))
            Text(
                text = "SOURCES (CORPUS VERIFIED)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                message.verifiedCitations.forEach { citation ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onCitationClick(citation.scriptureId, citation.canonicalUrn) },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        Icons.AutoMirrored.Outlined.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = citation.displayLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Outlined.Verified,
                                        contentDescription = "Verified verse",
                                        tint = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.size(14.dp),
                                    )
                                }
                                Text(
                                    text = citation.previewText,
                                    style = MaterialTheme.typography.bodySmall,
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
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onApplyToTargetNote,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Preview Approved: Apply TL;DR to Note")
            }
        }
    }
}
