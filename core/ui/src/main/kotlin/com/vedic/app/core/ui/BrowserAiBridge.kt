package com.vedic.app.core.ui

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WifiOff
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

enum class BrowserAiResearchAction(
    val label: String,
    val promptInstruction: String,
) {
    SUMMARIZE_PAGE(
        label = "Summarize Page",
        promptInstruction = "Provide a structured executive summary of this webpage with clear sections and key conclusions.",
    ),
    KEY_TAKEAWAYS(
        label = "Key Takeaways",
        promptInstruction = "Extract 5-7 bulleted key takeaways, facts, and primary claims from this webpage.",
    ),
    COMPARE_SCRIPTURES(
        label = "Cross-Check Scriptures",
        promptInstruction = "Analyze this webpage's philosophical/dharmic themes and cross-check them against authentic local scripture passages.",
    ),
    EXPLAIN_TERMS(
        label = "Explain Terms",
        promptInstruction = "Identify Sanskrit, philosophical, or technical terms in this webpage and explain their meanings clearly.",
    ),
    FACT_CHECK_PROVENANCE(
        label = "Source & Provenance Check",
        promptInstruction = "Evaluate the scholarly rigor, primary citations, and potential biases or unverified claims in this page content.",
    ),
    CUSTOM_QUESTION(
        label = "Ask About Page",
        promptInstruction = "Answer the user's question directly using the provided webpage content and scripture library.",
    ),
}

@Immutable
data class BrowserAiCitation(
    val scriptureId: String,
    val canonicalUrn: String,
    val displayLabel: String,
    val previewText: String,
)

@Immutable
data class BrowserAiRequest(
    val action: BrowserAiResearchAction,
    val pageTitle: String,
    val pageUrl: String,
    val pageExcerpt: String,
    val customQuestion: String = "",
)

sealed interface BrowserAiStreamState {
    data class Streaming(
        val partialMarkdown: String,
        val providerLabel: String,
    ) : BrowserAiStreamState

    data class Completed(
        val fullMarkdown: String,
        val providerLabel: String,
        val isLocalProvider: Boolean,
        val citations: List<BrowserAiCitation> = emptyList(),
        val rejectedCitationCount: Int = 0,
    ) : BrowserAiStreamState

    data class Error(
        val message: String,
        val requiresCloudConsent: Boolean = false,
        val blockedByLocalOnly: Boolean = false,
    ) : BrowserAiStreamState
}

@Stable
interface BrowserAiBridge {
    fun describeActiveProvider(): String
    fun isLocalOnlyMode(): Boolean
    suspend fun resolveUiSummary(): Pair<String, Boolean> = describeActiveProvider() to isLocalOnlyMode()
    fun streamPageResearch(
        request: BrowserAiRequest,
        grantCloudConsentNow: Boolean = false,
    ): Flow<BrowserAiStreamState>

    companion object {
        val Unconfigured: BrowserAiBridge = object : BrowserAiBridge {
            override fun describeActiveProvider(): String = "No AI provider configured"
            override fun isLocalOnlyMode(): Boolean = true
            override fun streamPageResearch(
                request: BrowserAiRequest,
                grantCloudConsentNow: Boolean,
            ): Flow<BrowserAiStreamState> = emptyFlow()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun BrowserAiResearchSheet(
    pageTitle: String,
    pageUrl: String,
    pageExcerpt: String,
    providerLabel: String,
    isLocalOnly: Boolean,
    selectedAction: BrowserAiResearchAction,
    isStreaming: Boolean,
    responseMarkdown: String,
    citations: List<BrowserAiCitation>,
    errorMessage: String?,
    requiresCloudConsent: Boolean,
    onSelectActionAndRun: (BrowserAiResearchAction, String) -> Unit,
    onGrantConsentAndRetry: () -> Unit,
    onStopStreaming: () -> Unit,
    onCopyResponse: () -> Unit,
    onSaveAiNote: () -> Unit,
    onOpenInFullAiTab: () -> Unit,
    onOpenScriptureCitation: (scriptureId: String, passageUrn: String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    var customInput by remember { mutableStateOf("") }
    var copiedNotice by remember { mutableStateOf(false) }
    var savedNotice by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = cs.primary,
                    )
                    Column {
                        Text(
                            text = "Vedic AI Page Research",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = providerLabel + if (isLocalOnly) " · Local-Only Mode" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                TextButton(
                    onClick = {
                        onDismiss()
                        onOpenInFullAiTab()
                    },
                ) {
                    Text("Full AI Tab")
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = cs.surfaceContainerLow,
                border = BorderStroke(0.8.dp, cs.outlineVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Text(
                        text = pageTitle.ifBlank { extractBrowserHost(pageUrl) },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (pageExcerpt.isBlank()) pageUrl else "${pageExcerpt.length} chars captured · ${extractBrowserHost(pageUrl)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = cs.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                BrowserAiResearchAction.entries
                    .filter { it != BrowserAiResearchAction.CUSTOM_QUESTION }
                    .forEach { action ->
                        FilterChip(
                            selected = selectedAction == action,
                            onClick = {
                                copiedNotice = false
                                savedNotice = false
                                onSelectActionAndRun(action, "")
                            },
                            label = { Text(action.label) },
                        )
                    }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = customInput,
                    onValueChange = { customInput = it },
                    singleLine = true,
                    placeholder = { Text("Ask Vedic AI anything about this page…") },
                    shape = RoundedCornerShape(22.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (customInput.isNotBlank() && !isStreaming) {
                                copiedNotice = false
                                savedNotice = false
                                onSelectActionAndRun(BrowserAiResearchAction.CUSTOM_QUESTION, customInput)
                            }
                        },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("browser_ai_question_input"),
                )
                FilledTonalButton(
                    onClick = {
                        if (isStreaming) {
                            onStopStreaming()
                        } else if (customInput.isNotBlank()) {
                            copiedNotice = false
                            savedNotice = false
                            onSelectActionAndRun(BrowserAiResearchAction.CUSTOM_QUESTION, customInput)
                        }
                    },
                    enabled = isStreaming || customInput.isNotBlank(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowUpward,
                        contentDescription = if (isStreaming) "Stop" else "Ask",
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            if (isStreaming) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            if (errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = cs.errorContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.WifiOff, contentDescription = null, tint = cs.error, modifier = Modifier.size(18.dp))
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = cs.onErrorContainer,
                            )
                        }
                        if (requiresCloudConsent) {
                            FilledTonalButton(onClick = onGrantConsentAndRetry) {
                                Text("Allow & Analyze With $providerLabel")
                            }
                        }
                    }
                }
            }

            if (responseMarkdown.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cs.surfaceContainerLow,
                    border = BorderStroke(0.8.dp, cs.outlineVariant.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 120.dp, max = 320.dp),
                ) {
                    Column(
                        modifier = Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        VedicMarkdownContent(
                            markdown = responseMarkdown,
                            textColor = cs.onSurface,
                            accentColor = cs.primary,
                            mutedColor = cs.onSurfaceVariant,
                            onOpenUrl = onOpenUrl,
                        )
                        if (citations.isNotEmpty()) {
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                citations.forEach { citation ->
                                    FilterChip(
                                        selected = false,
                                        onClick = { onOpenScriptureCitation(citation.scriptureId, citation.canonicalUrn) },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Outlined.Verified,
                                                contentDescription = null,
                                                tint = cs.primary,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        },
                                        label = { Text(citation.displayLabel) },
                                        trailingIcon = {
                                            Icon(
                                                Icons.AutoMirrored.Outlined.MenuBook,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            onCopyResponse()
                            copiedNotice = true
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = if (copiedNotice) Icons.Outlined.CheckCircle else Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (copiedNotice) "Copied" else "Copy")
                    }
                    FilledTonalButton(
                        onClick = {
                            onSaveAiNote()
                            savedNotice = true
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = if (savedNotice) Icons.Outlined.CheckCircle else Icons.Outlined.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(if (savedNotice) "Saved Note" else "Save to Note")
                    }
                }
            } else if (!isStreaming && errorMessage == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Tap any research action above or ask a question about this page.",
                        style = MaterialTheme.typography.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
        }
    }
}
