package com.vedic.app.feature.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FindReplace
import androidx.compose.material.icons.outlined.ShortText
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vedic.app.core.ui.VedicMarkdownContent

enum class NoteAiFormatAction(
    val label: String,
    val instruction: String,
) {
    FORMAT_MARKDOWN(
        label = "Format & Structure",
        instruction = "Reformat and organize this note into clean, well-structured Markdown with clear headings, concise bullet points, and bold highlights while preserving every fact, quote, verse reference, and personal thought.",
    ),
    TO_CHECKLIST(
        label = "Make Checklist",
        instruction = "Convert this note into a clean, actionable checklist where every single line starts with `- [ ] ` (or `- [x] ` if already marked complete). Return ONLY the checklist lines with no extra prose.",
    ),
    POLISH_CLARITY(
        label = "Polish & Refine",
        instruction = "Improve grammar, flow, clarity, and readability of this note while preserving the author's voice, Sanskrit terms, and scripture references.",
    ),
    SUMMARIZE_POINTS(
        label = "Summarize",
        instruction = "Condense this note into a crisp structured summary with a 1-sentence core takeaway followed by concise bullet points.",
    ),
    EXPAND_STUDY(
        label = "Expand Study Notes",
        instruction = "Enrich and structure this study note with clear subheadings, brief clarifications of key Sanskrit or philosophical concepts mentioned, and 2 reflection questions at the end, keeping all original ideas intact.",
    ),
}

data class NoteInlineAiState(
    val activeProviderLabel: String? = null,
    val lastActionLabel: String? = null,
    val isFormattingResult: Boolean = false,
    val isStreaming: Boolean = false,
    val outputMarkdown: String = "",
    val errorMessage: String? = null,
)

/**
 * Strips outer ```markdown ... ``` code fences if an LLM wraps an entire formatted note in them.
 */
internal fun cleanAiFormattedNoteBody(raw: String): String {
    val trimmed = raw.trim()
    val fenceRegex = Regex("(?is)^(`{3,}|~{3,})[ \\t]*(?:markdown|md|text)?[ \\t]*\\r?\\n(.*?)\\r?\\n\\1[ \\t]*$")
    val match = fenceRegex.find(trimmed)
    return (match?.groupValues?.getOrNull(2) ?: trimmed).trim()
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun NoteInlineAiSheet(
    noteTitle: String,
    aiState: NoteInlineAiState,
    initialTab: Int = 0, // 0 = Format & Rewrite, 1 = Ask About Note
    onDismiss: () -> Unit,
    onRunAi: (instruction: String, label: String, isFormattingMode: Boolean) -> Unit,
    onStop: () -> Unit,
    onClear: () -> Unit,
    onReplaceNoteContent: () -> Unit,
    onAppendToNote: () -> Unit,
    onSetAsTldr: (() -> Unit)? = null,
    onOpenInMainVedicAi: ((prompt: String) -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by rememberSaveable { mutableIntStateOf(initialTab) }
    var customInput by rememberSaveable { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf(false) }
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    val askPresets = listOf(
        "Key Insights" to "Extract the 4 most important insights and philosophical connections from this note.",
        "Related Verses" to "Suggest 3–4 authentic Hindu scripture verses (e.g., Bhagavad Gita or Upanishads) that connect deeply to this note and explain why.",
        "Generate TL;DR" to "Write a single crisp 1-sentence TL;DR summary of this note (plain text, max 25 words).",
        "Study Questions" to "Create 4 deep reflection and active-recall study questions based on this note.",
        "Suggest #Tags" to "Suggest 5 concise lowercase #tags and 2 [[WikiLink]] topic titles that fit this note.",
    )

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
                .padding(horizontal = 20.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(36.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Vedic AI · Note Assistant",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = buildString {
                                append(noteTitle.ifBlank { "Current Note" })
                                aiState.activeProviderLabel?.let { append(" · $it") }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (aiState.outputMarkdown.isNotBlank() && !aiState.isStreaming) {
                    IconButton(onClick = onClear) {
                        Icon(Icons.Outlined.DeleteOutline, contentDescription = "Clear AI result")
                    }
                }
            }

            // Segmented mode selector: Format & Rewrite vs Ask About Note
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = { Icon(Icons.Outlined.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("note_ai_tab_format"),
                ) {
                    Text("Format & Rewrite")
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("note_ai_tab_ask"),
                ) {
                    Text("Ask About Note")
                }
            }

            // Quick 1-tap chips
            if (selectedTab == 0) {
                Text(
                    text = "Transform your note with AI and replace it in one tap (a version snapshot is saved automatically):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    NoteAiFormatAction.entries.forEach { action ->
                        FilterChip(
                            selected = aiState.lastActionLabel == action.label,
                            onClick = {
                                copiedNotice = false
                                onRunAi(action.instruction, action.label, true)
                            },
                            enabled = !aiState.isStreaming,
                            label = { Text(action.label) },
                            leadingIcon = {
                                Icon(Icons.Outlined.AutoFixHigh, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                            modifier = Modifier.testTag("note_ai_format_${action.name.lowercase()}"),
                        )
                    }
                }
            } else {
                Text(
                    text = "Ask Vedic AI directly on this screen without leaving your note:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    askPresets.forEach { (label, prompt) ->
                        FilterChip(
                            selected = aiState.lastActionLabel == label,
                            onClick = {
                                copiedNotice = false
                                onRunAi(prompt, label, false)
                            },
                            enabled = !aiState.isStreaming,
                            label = { Text(label) },
                            leadingIcon = {
                                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                            },
                        )
                    }
                }
            }

            // Custom instruction / question input bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { customInput = it },
                    label = {
                        Text(
                            if (selectedTab == 0) "Custom formatting instruction" else "Ask anything about this note",
                        )
                    },
                    placeholder = {
                        Text(
                            if (selectedTab == 0) {
                                "e.g. Organize into numbered study notes with bold terms…"
                            } else {
                                "e.g. How does this connect to Karma Yoga?"
                            },
                        )
                    },
                    shape = RoundedCornerShape(16.dp),
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("note_inline_ai_input"),
                )
                if (aiState.isStreaming) {
                    IconButton(
                        onClick = onStop,
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.errorContainer),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Stop,
                            contentDescription = "Stop generating",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                } else {
                    IconButton(
                        onClick = {
                            val trimmed = customInput.trim()
                            if (trimmed.isNotEmpty()) {
                                copiedNotice = false
                                onRunAi(
                                    trimmed,
                                    if (selectedTab == 0) "Custom Format" else "Custom Question",
                                    selectedTab == 0,
                                )
                                customInput = ""
                            }
                        },
                        enabled = customInput.isNotBlank(),
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(
                                if (customInput.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
                            )
                            .testTag("note_inline_ai_send"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Send,
                            contentDescription = "Run Vedic AI",
                            tint = if (customInput.isNotBlank()) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Error notice
            aiState.errorMessage?.let { err ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // Live inline result preview card
            if (aiState.isStreaming || aiState.outputMarkdown.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("note_inline_ai_result_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = when {
                                    aiState.isStreaming && aiState.outputMarkdown.isBlank() -> "Vedic AI is writing…"
                                    aiState.isStreaming -> "${aiState.lastActionLabel ?: "Vedic AI"} (Live)"
                                    else -> aiState.lastActionLabel ?: "Vedic AI Result"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                            if (!aiState.isStreaming && aiState.outputMarkdown.isNotBlank()) {
                                TextButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(cleanAiFormattedNoteBody(aiState.outputMarkdown)))
                                        copiedNotice = true
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Icon(
                                        imageVector = if (copiedNotice) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (copiedNotice) "Copied" else "Copy", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        if (aiState.outputMarkdown.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 320.dp)
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                VedicMarkdownContent(
                                    markdown = if (aiState.isStreaming) aiState.outputMarkdown else cleanAiFormattedNoteBody(aiState.outputMarkdown),
                                    isStreaming = aiState.isStreaming,
                                )
                            }
                        }
                    }
                }
            }

            // Direct In-Place Replace / Append / TL;DR Action Bar
            if (!aiState.isStreaming && aiState.outputMarkdown.isNotBlank()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = {
                            onReplaceNoteContent()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("note_ai_replace_button"),
                    ) {
                        Icon(Icons.Outlined.FindReplace, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Replace Note")
                    }
                    FilledTonalButton(
                        onClick = {
                            onAppendToNote()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("note_ai_append_button"),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Append to Note")
                    }
                    if (onSetAsTldr != null) {
                        OutlinedButton(
                            onClick = {
                                onSetAsTldr()
                                onDismiss()
                            },
                        ) {
                            Icon(Icons.Outlined.ShortText, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Set as TL;DR")
                        }
                    }
                }
            }

            if (onOpenInMainVedicAi != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                TextButton(
                    onClick = {
                        val prompt = customInput.trim().ifBlank {
                            "Continue assisting me with my study note '${noteTitle.ifBlank { "Untitled Note" }}'."
                        }
                        onDismiss()
                        onOpenInMainVedicAi(prompt)
                    },
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text("Open full chat in Vedic AI")
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(15.dp))
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}
