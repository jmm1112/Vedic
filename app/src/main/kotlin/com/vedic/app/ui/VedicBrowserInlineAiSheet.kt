package com.vedic.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vedic.app.ai.BrowserAiAction
import com.vedic.app.ai.BrowserInlineAiUiState
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.model.VedicLanguageCatalog
import com.vedic.app.core.ui.VedicDynamicAppLogo
import com.vedic.app.core.ui.VedicMarkdownContent
import java.net.URI

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun VedicBrowserInlineAiSheet(
    state: BrowserInlineAiUiState,
    onDismiss: () -> Unit,
    onSelectPreset: (BrowserAiAction) -> Unit,
    onAskQuestion: (String) -> Unit,
    onStop: () -> Unit,
    onNewChat: () -> Unit,
    onGrantCloudConsent: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleCrossCheckScriptures: (Boolean) -> Unit,
    onOpenAiSettings: () -> Unit,
    onSaveToNotes: () -> Unit,
    onOpenSavedNote: (String) -> Unit,
    onOpenVerseInReader: (scriptureId: String, urn: String) -> Unit,
    onContinueInVedicAi: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    val page = state.pageContext ?: return
    val themeConfig = LocalVedicThemeConfig.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val transcript = rememberLazyListState()
    var draft by rememberSaveable(page.url, page.isIncognito) { mutableStateOf("") }
    // Incognito drafts must never enter the saved instance state bundle.
    var privateDraft by remember(page.url) { mutableStateOf("") }
    val question = if (page.isIncognito) privateDraft else draft
    var optionsOpen by remember { mutableStateOf(false) }
    var languagesOpen by remember { mutableStateOf(false) }
    val host = remember(page.url) { runCatching { URI(page.url).host.orEmpty() }.getOrDefault("") }
    val canAsk = state.isProviderReady && !state.isLocalOnlyBlocked && !state.requiresCloudConsent
    val submitQuestion = {
        if (canAsk && !state.isStreaming && question.isNotBlank()) {
            onAskQuestion(question)
            if (page.isIncognito) privateDraft = "" else draft = ""
        }
    }
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    LaunchedEffect(state.turns.size) {
        if (state.turns.size > 1) transcript.scrollToItem(state.turns.size)
        if (state.turns.isEmpty()) transcript.scrollToItem(0)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(0.88f).imePadding()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                VedicDynamicAppLogo(
                    size = 40.dp,
                    appIcon = themeConfig.selectedAppIcon,
                    shape = RoundedCornerShape(12.dp),
                    contentDescription = null,
                )
                Column(Modifier.weight(1f)) {
                    Text("Vedic AI", style = MaterialTheme.typography.titleMedium)
                    Text(
                        page.title.ifBlank { host.ifBlank { page.url } },
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        listOf(host, state.activeProviderLabel).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box {
                    IconButton(onClick = { optionsOpen = true }) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = "Page chat options")
                    }
                    DropdownMenu(expanded = optionsOpen, onDismissRequest = { optionsOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("New page chat") },
                            enabled = state.turns.isNotEmpty() && !state.isStreaming,
                            onClick = {
                                optionsOpen = false
                                draft = ""
                                privateDraft = ""
                                onNewChat()
                            },
                        )
                        if (!page.isIncognito) {
                            DropdownMenuItem(
                                text = { Text("Chat history") },
                                enabled = !state.isStreaming,
                                onClick = onOpenHistory,
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Response language · ${state.responseLanguageName}") },
                            onClick = {
                                optionsOpen = false
                                languagesOpen = true
                            },
                        )
                        DropdownMenuItem(text = { Text("AI settings") }, onClick = onOpenAiSettings)
                    }
                    DropdownMenu(expanded = languagesOpen, onDismissRequest = { languagesOpen = false }) {
                        VedicLanguageCatalog.all.forEach { language ->
                            DropdownMenuItem(
                                text = { Text(language.chipLabel) },
                                onClick = {
                                    languagesOpen = false
                                    onSelectLanguage(language.code)
                                },
                            )
                        }
                    }
                }
            }
            HorizontalDivider()

            LazyColumn(
                state = transcript,
                modifier = Modifier.weight(1f).fillMaxWidth().testTag("browser_ai_transcript"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "page-actions") {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (page.isIncognito) {
                            Text(
                                "Incognito chat. Requests run when you send them and this chat is discarded when you close it.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        if (state.isLocalOnlyBlocked || !state.isProviderReady) {
                            Text(
                                if (state.isLocalOnlyBlocked) "Local-Only AI is on. Choose a local provider to use page chat."
                                else "Choose an available provider to use page chat.",
                            )
                            TextButton(onClick = onOpenAiSettings) { Text("Open AI settings") }
                        } else if (state.requiresCloudConsent) {
                            Text("Page chat shares readable text, the page address, and relevant recent messages with your configured cloud provider.")
                            Button(onClick = onGrantCloudConsent) { Text("Allow cloud AI") }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Use scripture references", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Look up relevant passages and link them in replies.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = state.crossCheckScripturesEnabled,
                                onCheckedChange = onToggleCrossCheckScriptures,
                                enabled = !state.isStreaming,
                                modifier = Modifier
                                    .semantics { contentDescription = "Use scripture references" }
                                    .testTag("browser_ai_scripture_crosscheck_toggle"),
                            )
                        }
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BrowserAiAction.entries
                                .filter { !it.usesScriptureRag || state.crossCheckScripturesEnabled }
                                .forEach { action ->
                                    AssistChip(
                                        onClick = { onSelectPreset(action) },
                                        enabled = canAsk && !state.isStreaming,
                                        label = { Text(action.shortLabel) },
                                        modifier = Modifier.testTag("browser_ai_preset_${action.name.lowercase()}"),
                                    )
                                }
                        }
                    }
                }
                itemsIndexed(state.turns, key = { _, turn -> turn.id }) { index, turn ->
                    val latest = index == state.turns.lastIndex
                    val streaming = latest && state.isStreaming
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            modifier = Modifier.align(Alignment.End),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(turn.question, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                        }
                        if (turn.answer.isNotBlank()) {
                            Text("Vedic AI", style = MaterialTheme.typography.labelLarge)
                            VedicMarkdownContent(markdown = turn.answer, modifier = Modifier.fillMaxWidth())
                        }
                        if (turn.citations.isNotEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                turn.citations.forEach { citation ->
                                    AssistChip(
                                        onClick = {
                                            onDismiss()
                                            onOpenVerseInReader(citation.scriptureId, citation.canonicalUrn)
                                        },
                                        label = { Text(citation.displayLabel) },
                                    )
                                }
                            }
                        }
                        if (streaming) {
                            LinearProgressIndicator(Modifier.fillMaxWidth())
                        } else if (turn.answer.isNotBlank()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                IconButton(onClick = { clipboard.setText(AnnotatedString(turn.answer)) }) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy answer")
                                }
                                if (latest && state.savedNoteId != null) {
                                    TextButton(onClick = {
                                        onDismiss()
                                        onOpenSavedNote(state.savedNoteId)
                                    }) {
                                        Text("Open saved note")
                                    }
                                } else if (latest) {
                                    TextButton(onClick = onSaveToNotes, enabled = !state.isSavingNote) {
                                        Text("Save to Notes")
                                    }
                                }
                                if (latest && state.conversationId != null) {
                                    TextButton(onClick = onContinueInVedicAi) { Text("Continue in Vedic AI") }
                                }
                            }
                        }
                    }
                }
            }

            // The composer stays below the transcript when the keyboard opens.
            HorizontalDivider()
            state.errorMessage?.let { error ->
                Text(
                    error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { if (page.isIncognito) privateDraft = it else draft = it },
                    label = { Text("Ask about this page") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitQuestion() }),
                    modifier = Modifier.weight(1f).testTag("browser_ai_question_input"),
                )
                if (state.isStreaming) {
                    FilledIconButton(onClick = onStop) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop generating")
                    }
                } else {
                    FilledIconButton(onClick = submitQuestion, enabled = canAsk && question.isNotBlank()) {
                        Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Send question")
                    }
                }
            }
        }
    }
}
