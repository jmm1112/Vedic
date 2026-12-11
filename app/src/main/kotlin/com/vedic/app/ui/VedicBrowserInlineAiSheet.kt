package com.vedic.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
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
    onClear: () -> Unit,
    onGrantCloudConsent: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleCrossCheckScriptures: (Boolean) -> Unit = {},
    onOpenAiSettings: () -> Unit,
    onSaveToNotes: () -> Unit,
    onOpenSavedNote: (String) -> Unit,
    onOpenVerseInReader: (scriptureId: String, urn: String) -> Unit,
    onContinueInVedicAi: () -> Unit,
) {
    val page = state.pageContext ?: return
    val themeConfig = LocalVedicThemeConfig.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var customPrompt by rememberSaveable(page.url) { mutableStateOf("") }
    var languageMenuOpen by remember { mutableStateOf(false) }
    var copied by remember(state.outputMarkdown) { mutableStateOf(false) }
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val hostLabel = remember(page.url) {
        runCatching { URI(page.url).host.orEmpty().removePrefix("www.") }.getOrDefault("")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header with dynamic Vedic app icon + page identity + language & clear controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                VedicDynamicAppLogo(
                    size = 40.dp,
                    appIcon = themeConfig.selectedAppIcon,
                    shape = RoundedCornerShape(12.dp),
                    contentDescription = "Vedic AI logo",
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Vedic AI · Page Research",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = buildString {
                            append(page.title.ifBlank { hostLabel.ifBlank { page.url } })
                            if (hostLabel.isNotBlank() && !page.title.contains(hostLabel, ignoreCase = true)) {
                                append(" · $hostLabel")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box {
                    AssistChip(
                        onClick = { languageMenuOpen = true },
                        label = {
                            Text(
                                text = VedicLanguageCatalog.findByCode(state.responseLanguageCode).code.uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = "AI response language",
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.testTag("browser_ai_language_chip"),
                    )
                    DropdownMenu(
                        expanded = languageMenuOpen,
                        onDismissRequest = { languageMenuOpen = false },
                    ) {
                        VedicLanguageCatalog.all.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang.chipLabel) },
                                onClick = {
                                    languageMenuOpen = false
                                    onSelectLanguage(lang.code)
                                },
                                trailingIcon = if (lang.code == state.responseLanguageCode) {
                                    { Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                } else {
                                    null
                                },
                            )
                        }
                    }
                }
                if (state.outputMarkdown.isNotBlank() && !state.isStreaming) {
                    IconButton(onClick = onClear) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear AI summary")
                    }
                }
            }

            // Provider status strip + Settings shortcut
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = if (state.isProviderReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = state.activeProviderLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        onClick = onOpenAiSettings,
                        modifier = Modifier.testTag("browser_ai_open_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (state.isProviderReady) "AI Settings" else "Configure")
                    }
                }
            }

            // Incognito privacy notice
            if (page.isIncognito) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.VisibilityOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Incognito tab: nothing is sent automatically. Tap an action below only if you want Vedic AI to analyze this page.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }

            // Inline Cloud AI privacy consent card when needed
            if (state.requiresCloudConsent && state.isProviderReady && !state.isLocalOnlyBlocked) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Cloud AI Privacy Confirmation",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                        Text(
                            text = "To summarize webpages with your configured cloud AI provider, Vedic sends only the current page's extracted text to that provider. You can switch to Local-Only AI anytime in Settings.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onGrantCloudConsent,
                                modifier = Modifier.testTag("browser_ai_accept_consent"),
                            ) {
                                Text("Allow & Summarize")
                            }
                            OutlinedButton(onClick = onOpenAiSettings) {
                                Text("Use Local AI")
                            }
                        }
                    }
                }
            }

            // Toggle whether inline browser summaries & Q&A cross-check verified Reader scriptures
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                        contentDescription = null,
                        tint = if (state.crossCheckScripturesEnabled) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(20.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cross-check with Scriptures (Reader)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (state.crossCheckScripturesEnabled) {
                                "ON · Matches topics against verified scriptures with clickable Reader links"
                            } else {
                                "OFF · Summarizes webpage directly without scripture lookup"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = state.crossCheckScripturesEnabled,
                        onCheckedChange = onToggleCrossCheckScriptures,
                        enabled = !state.isStreaming,
                        modifier = Modifier.testTag("browser_ai_scripture_crosscheck_toggle"),
                    )
                }
            }

            // Quick 1-tap research preset chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                val visiblePresets = remember(state.crossCheckScripturesEnabled) {
                    if (state.crossCheckScripturesEnabled) {
                        BrowserAiAction.entries
                    } else {
                        BrowserAiAction.entries.filterNot { it == BrowserAiAction.SCRIPTURE_CROSS_CHECK }
                    }
                }
                visiblePresets.forEach { action ->
                    FilterChip(
                        selected = state.selectedActionLabel == action.label,
                        onClick = { onSelectPreset(action) },
                        label = { Text(action.shortLabel) },
                        enabled = !state.isStreaming,
                        modifier = Modifier.testTag("browser_ai_preset_${action.name.lowercase()}"),
                    )
                }
            }

            // Ask anything about this webpage
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = customPrompt,
                    onValueChange = { customPrompt = it },
                    placeholder = { Text("Ask Vedic AI about this page…") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (customPrompt.isNotBlank() && !state.isStreaming) {
                                val q = customPrompt
                                customPrompt = ""
                                onAskQuestion(q)
                            }
                        },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("browser_ai_question_input"),
                )
                if (state.isStreaming) {
                    FilledTonalButton(
                        onClick = onStop,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("browser_ai_stop_button"),
                    ) {
                        Icon(Icons.Filled.Stop, contentDescription = "Stop generating", modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = {
                            val q = customPrompt
                            customPrompt = ""
                            onAskQuestion(q)
                        },
                        enabled = customPrompt.isNotBlank(),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("browser_ai_send_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = "Ask Vedic AI", modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (state.isStreaming) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Error banner
            state.errorMessage?.let { error ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                        if (!state.isProviderReady || state.isLocalOnlyBlocked) {
                            OutlinedButton(onClick = onOpenAiSettings) {
                                Text("Open Settings → Vedic AI")
                            }
                        }
                    }
                }
            }

            val showIdlePromptCard = !state.isStreaming &&
                state.errorMessage == null &&
                !state.requiresCloudConsent &&
                state.isProviderReady &&
                !state.isLocalOnlyBlocked
            // Live streaming / completed Markdown summary card
            if (state.outputMarkdown.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = state.selectedActionLabel,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = if (state.isStreaming) "Streaming…" else "AI-assisted",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        VedicMarkdownContent(
                            markdown = state.outputMarkdown,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        // Verified clickable scripture citations (from Scripture Cross-Check)
                        if (state.crossCheckScripturesEnabled && state.verifiedCitations.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            Text(
                                text = "Verified Scripture Citations",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                state.verifiedCitations.forEach { citation ->
                                    AssistChip(
                                        onClick = {
                                            onDismiss()
                                            onOpenVerseInReader(citation.scriptureId, citation.canonicalUrn)
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        },
                                        label = { Text(citation.displayLabel) },
                                    )
                                }
                            }
                        }

                        if (!state.isStreaming) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(state.outputMarkdown))
                                        copied = true
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("browser_ai_copy_button"),
                                ) {
                                    Icon(
                                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (copied) "Copied" else "Copy")
                                }

                                if (state.savedNoteId != null) {
                                    FilledTonalButton(
                                        onClick = {
                                            val id = state.savedNoteId
                                            onDismiss()
                                            onOpenSavedNote(id)
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("browser_ai_open_saved_note_button"),
                                    ) {
                                        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Open Saved Note")
                                    }
                                } else {
                                    FilledTonalButton(
                                        onClick = onSaveToNotes,
                                        enabled = !state.isSavingNote,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("browser_ai_save_to_notes_button"),
                                    ) {
                                        if (state.isSavingNote) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp,
                                            )
                                        } else {
                                            Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        Text("Save to Notes")
                                    }
                                }

                                TextButton(
                                    onClick = {
                                        onDismiss()
                                        onContinueInVedicAi()
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("browser_ai_continue_in_chat_button"),
                                ) {
                                    Text("Continue in Vedic AI")
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            } else if (showIdlePromptCard) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = if (state.crossCheckScripturesEnabled) {
                                "Tap Summarize, Key Takeaways, or Scripture Check above — or ask any question about this page."
                            } else {
                                "Tap Summarize or Key Takeaways above for direct webpage analysis — or ask any question about this page."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
        }
    }
}
