package com.vedic.app.feature.reader

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.app.core.designsystem.VedicScriptFonts
import com.vedic.app.core.localisation.IndicTransliterator
import com.vedic.app.core.model.LanguageCoverageEntry
import com.vedic.app.core.model.LanguageCoverageStatus
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.ui.ProvenanceBadge
import com.vedic.app.data.scripture.LanguageCoverageResolver
import com.vedic.app.data.scripture.PassageStudyModel
import com.vedic.app.data.scripture.ResolvedExplanationSection
import com.vedic.app.data.scripture.ScriptureDetailModel

/**
 * Collapses redundant blank lines and trailing whitespace in multi-line Sanskrit verses,
 * IAST transliterations, and secondary script renderings so verse hemistichs do not show
 * oversized blank vertical gaps inside Reader cards.
 */
internal fun normalizeVerseLinesForDisplay(text: String): String =
    text.replace("\r\n", "\n")
        .replace('\r', '\n')
        .lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString("\n")

@Composable
internal fun LanguageAndScriptSupportCard(
    scripture: ScriptureDetailModel?,
    passage: PassageStudyModel,
    coverage: List<LanguageCoverageEntry>,
    secondaryLanguageCodes: List<String>,
    primaryLanguageCode: String,
    fontSizeSp: Float,
    lineHeightMultiplier: Float,
    translationFont: FontFamily,
    cardBackground: Color,
    accentBorder: Color,
    primaryText: Color,
    mutedText: Color,
    highlightColor: Color,
    onOpenLanguageSettings: (() -> Unit)?,
) {
    val normalizedPrimary = primaryLanguageCode.lowercase()
    val secondaryCodes = remember(secondaryLanguageCodes, normalizedPrimary) {
        secondaryLanguageCodes.map { it.lowercase() }.distinct().filter { it != normalizedPrimary }
    }
    val secondaryTranslations = remember(passage.translations, secondaryCodes) {
        passage.translations.filter { it.languageCode.lowercase() in secondaryCodes }
    }
    val isDevanagariSource = (scripture?.primaryScriptCode ?: "Deva").equals("Deva", ignoreCase = true)
    val isOdiaSource = (scripture?.primaryScriptCode ?: "").equals("Orya", ignoreCase = true)
    val transliterableSecondaryScripts = remember(secondaryCodes, secondaryTranslations, isDevanagariSource, isOdiaSource) {
        if (!isDevanagariSource && !isOdiaSource) {
            emptyList()
        } else {
            val translatedLangs = secondaryTranslations.map { it.languageCode.lowercase() }.toSet()
            secondaryCodes
                .filterNot { it in translatedLangs }
                .mapNotNull { code ->
                    val script = LanguageCoverageResolver.scriptForLanguageCode(code)
                    val sameSource = (isDevanagariSource && script == ScriptOption.DEVANAGARI) ||
                        (isOdiaSource && script == ScriptOption.ODIA)
                    if (script != null && !sameSource) code to script else null
                }
        }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardBackground.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, accentBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reader_language_script_support_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Translate,
                        contentDescription = null,
                        tint = highlightColor,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = "LANGUAGE & SCRIPT SUPPORT",
                        style = MaterialTheme.typography.labelLarge,
                        color = highlightColor,
                        fontWeight = FontWeight.Bold,
                    )
                }
                if (onOpenLanguageSettings != null) {
                    TextButton(
                        onClick = onOpenLanguageSettings,
                        modifier = Modifier.testTag("reader_open_language_settings"),
                    ) {
                        Text("Configure", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            if (secondaryTranslations.isNotEmpty()) {
                val balancedTranslationLineHeight = (
                    fontSizeSp * (lineHeightMultiplier * 0.88f).coerceIn(1.22f, 1.46f)
                    ).sp
                secondaryTranslations.forEach { tr ->
                    val cleanTrText = remember(tr.text) { normalizeVerseLinesForDisplay(tr.text) }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${LanguageCoverageResolver.languageDisplayName(tr.languageCode)} · ${tr.translatorName}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = highlightColor,
                                modifier = Modifier.weight(1f),
                            )
                            ProvenanceBadge(classification = tr.classification)
                        }
                        Text(
                            text = cleanTrText,
                            style = TextStyle(
                                fontFamily = translationFont,
                                fontSize = fontSizeSp.sp,
                                lineHeight = balancedTranslationLineHeight,
                                color = primaryText,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both,
                                ),
                            ),
                        )
                    }
                }
                HorizontalDivider(color = accentBorder)
            }

            if (transliterableSecondaryScripts.isNotEmpty()) {
                val balancedScriptLineHeight = (
                    (fontSizeSp + 1f) * (lineHeightMultiplier * 0.85f).coerceIn(1.20f, 1.44f)
                    ).sp
                transliterableSecondaryScripts.forEach { (langCode, scriptOption) ->
                    val transliterated = remember(passage.originalText, scriptOption, isOdiaSource) {
                        val converted = if (isOdiaSource) {
                            IndicTransliterator.transliterateFromOdia(passage.originalText, scriptOption)
                        } else {
                            IndicTransliterator.transliterateFromDevanagari(passage.originalText, scriptOption)
                        }
                        normalizeVerseLinesForDisplay(converted)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "${LanguageCoverageResolver.languageDisplayName(langCode)} · ${scriptOption.displayName} Script Conversion (Transliteration Only)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = mutedText,
                        )
                        Text(
                            text = transliterated,
                            style = TextStyle(
                                fontFamily = when (scriptOption) {
                                    ScriptOption.ODIA -> VedicScriptFonts.OdiaSerif
                                    ScriptOption.DEVANAGARI -> VedicScriptFonts.DevanagariSerif
                                    else -> FontFamily.Serif
                                },
                                fontSize = (fontSizeSp + 1f).sp,
                                lineHeight = balancedScriptLineHeight,
                                color = primaryText,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both,
                                ),
                            ),
                        )
                    }
                }
                HorizontalDivider(color = accentBorder)
            }

            if (coverage.isNotEmpty()) {
                var showCoverageMatrix by remember(passage.passageUrn) { mutableStateOf(false) }
                val offlineReadyCount = remember(coverage) {
                    coverage.count { it.status == LanguageCoverageStatus.AVAILABLE_OFFLINE }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCoverageMatrix = !showCoverageMatrix }
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "$offlineReadyCount/${coverage.size} language roles ready offline · Tap for breakdown",
                        style = MaterialTheme.typography.labelSmall,
                        color = mutedText,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (showCoverageMatrix) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = if (showCoverageMatrix) "Collapse language coverage" else "Expand language coverage",
                        tint = highlightColor,
                        modifier = Modifier.size(18.dp),
                    )
                }
                AnimatedVisibility(visible = showCoverageMatrix) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        coverage.forEach { entry ->
                            LanguageCoverageRow(
                                entry = entry,
                                primaryText = primaryText,
                                mutedText = mutedText,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageCoverageRow(
    entry: LanguageCoverageEntry,
    primaryText: Color,
    mutedText: Color,
) {
    val badgeColors = when (entry.status) {
        LanguageCoverageStatus.AVAILABLE_OFFLINE -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        LanguageCoverageStatus.AVAILABLE_ONLINE -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        LanguageCoverageStatus.PARTIALLY_AVAILABLE -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
        LanguageCoverageStatus.TRANSLATION_NOT_VERIFIED,
        LanguageCoverageStatus.NOT_YET_AVAILABLE,
        -> MaterialTheme.colorScheme.surfaceVariant to MaterialTheme.colorScheme.onSurfaceVariant
        LanguageCoverageStatus.FONT_OR_RENDERING_ISSUE -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    }

    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${entry.roleLabel}: ${entry.languageName}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = primaryText,
                modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeColors.first,
            ) {
                Text(
                    text = entry.status.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColors.second,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
        Text(
            text = entry.detail,
            style = MaterialTheme.typography.bodySmall,
            color = mutedText,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RealExplanationCard(
    section: ResolvedExplanationSection,
    cardBackground: Color,
    accentBorder: Color,
    primaryText: Color,
    mutedText: Color,
    highlightColor: Color,
    isAutoEnriching: Boolean = false,
    autoEnrichmentError: String? = null,
    onRetryNativeFetch: (() -> Unit)? = null,
    onAskAi: (prompt: String, modeName: String) -> Unit,
    onAddPersonalNote: () -> Unit,
) {
    val sectionClassification = section.classification
    val sectionBody = section.body
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cardBackground.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, accentBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reader_explanation_${section.kind.name.lowercase()}"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = section.kind.displayTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = highlightColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                )
                if (sectionClassification != null) {
                    ProvenanceBadge(classification = sectionClassification)
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = if (isAutoEnriching) "Fetching…" else section.provenanceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (section.isAvailable && !sectionBody.isNullOrBlank()) {
                Text(
                    text = sectionBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = primaryText,
                )
                val provenanceCaption = listOfNotNull(section.provenanceLabel, section.sourceDetail)
                    .joinToString(" · ")
                if (provenanceCaption.isNotBlank()) {
                    Text(
                        text = provenanceCaption,
                        style = MaterialTheme.typography.labelSmall,
                        color = mutedText,
                    )
                }
                section.aiPromptSuggestion?.let { prompt ->
                    TextButton(
                        onClick = { onAskAi(prompt, aiModeForExplanation(section.kind.dbKey)) },
                        modifier = Modifier.align(Alignment.End),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.size(4.dp))
                        Text("Ask Vedic AI for follow-up", style = MaterialTheme.typography.labelMedium)
                    }
                }
            } else if (isAutoEnriching) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = highlightColor,
                    )
                    Text(
                        text = "Loading ${section.kind.displayTitle.lowercase()} automatically & caching offline…",
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedText,
                    )
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = mutedText,
                        modifier = Modifier.size(18.dp).padding(top = 2.dp),
                    )
                    Text(
                        text = autoEnrichmentError
                            ?: section.unavailableReason
                            ?: "No verified offline explanation is bundled for this section yet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedText,
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    if (onRetryNativeFetch != null) {
                        FilledTonalButton(onClick = onRetryNativeFetch) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Fetch Natively")
                        }
                    }
                    section.aiPromptSuggestion?.let { prompt ->
                        OutlinedButton(
                            onClick = { onAskAi(prompt, aiModeForExplanation(section.kind.dbKey)) },
                        ) {
                            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(6.dp))
                            Text("Ask Vedic AI")
                        }
                    }
                    OutlinedButton(onClick = onAddPersonalNote) {
                        Icon(Icons.Outlined.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Write Note")
                    }
                }
            }
        }
    }
}

private fun aiModeForExplanation(dbKey: String): String = when (dbKey) {
    "SIMPLE_MEANING" -> "BEGINNER_EXPLANATION"
    "PRACTICAL_EXAMPLES" -> "PRACTICAL_APPLICATION"
    "DETAILED_EXPLANATION" -> "EXPLAIN_VERSE"
    "CHAPTER_CONTEXT" -> "CHAPTER_SUMMARY"
    "HISTORICAL_CONTEXT" -> "PHILOSOPHICAL_QUERY"
    else -> "EXPLAIN_VERSE"
}

internal data class ReaderQuickAiAction(
    val title: String,
    val subtitle: String,
    val modeName: String,
    val promptBuilder: (scriptureTitle: String, ref: String, urn: String) -> String,
)

internal val READER_QUICK_AI_ACTIONS = listOf(
    ReaderQuickAiAction(
        title = "Explain Verse",
        subtitle = "Scripture-grounded commentary & meaning",
        modeName = "EXPLAIN_VERSE",
        promptBuilder = { title, ref, urn -> "Explain $title $ref ($urn) clearly, grounded strictly in the original text and verified translations." },
    ),
    ReaderQuickAiAction(
        title = "Beginner Explanation",
        subtitle = "Accessible breakdown with zero jargon",
        modeName = "BEGINNER_EXPLANATION",
        promptBuilder = { title, ref, urn -> "Give a simple beginner-friendly explanation of $title $ref ($urn)." },
    ),
    ReaderQuickAiAction(
        title = "Real-Life Application",
        subtitle = "Practical reflection points for daily living",
        modeName = "PRACTICAL_APPLICATION",
        promptBuilder = { title, ref, urn -> "Offer respectful, practical real-life applications grounded in $title $ref ($urn)." },
    ),
    ReaderQuickAiAction(
        title = "Compare Commentaries",
        subtitle = "Contrast classical philosophical perspectives",
        modeName = "COMPARE_COMMENTARIES",
        promptBuilder = { title, ref, urn -> "Compare the available classical commentaries and interpretive traditions on $title $ref ($urn)." },
    ),
    ReaderQuickAiAction(
        title = "Explain Word & Grammar",
        subtitle = "Sanskrit morphology, sandhi, and key terms",
        modeName = "WORD_GRAMMAR",
        promptBuilder = { title, ref, urn -> "Break down the key Sanskrit/original terms, sandhi, and grammar in $title $ref ($urn)." },
    ),
    ReaderQuickAiAction(
        title = "Translate to Preferred Language",
        subtitle = "Clearly labeled AI-assisted rendering",
        modeName = "TRANSLATION_ASSIST",
        promptBuilder = { title, ref, urn -> "Provide a faithful, clearly labeled AI translation of $title $ref ($urn) into my preferred language." },
    ),
    ReaderQuickAiAction(
        title = "Find Related Verses",
        subtitle = "Cross-scripture parallels in the local corpus",
        modeName = "FIND_RELATED",
        promptBuilder = { title, ref, urn -> "Find related passages across the installed corpus that connect philosophically with $title $ref ($urn)." },
    ),
    ReaderQuickAiAction(
        title = "Create Study Note",
        subtitle = "Structured Markdown note ready to save",
        modeName = "STUDY_SUMMARY",
        promptBuilder = { title, ref, urn -> "Draft a concise Markdown study note with key takeaways and reflection questions for $title $ref ($urn)." },
    ),
    ReaderQuickAiAction(
        title = "Generate Flashcards",
        subtitle = "Q&A revision cards for Study tab",
        modeName = "FLASHCARD_GEN",
        promptBuilder = { title, ref, urn -> "Generate 3 concise study flashcards (Front / Back) for key terms and insights in $title $ref ($urn)." },
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReaderQuickAiActionsSheet(
    scriptureTitle: String,
    passage: PassageStudyModel,
    onDismiss: () -> Unit,
    onRunAction: (prompt: String, modeName: String) -> Unit,
    onOpenFreeformChat: () -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "Vedic AI Study Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "Anchored to $scriptureTitle ${passage.canonicalRef} (${passage.passageUrn})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            READER_QUICK_AI_ACTIONS.forEach { action ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onRunAction(
                                action.promptBuilder(scriptureTitle, passage.canonicalRef, passage.passageUrn),
                                action.modeName,
                            )
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = action.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = action.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = onOpenFreeformChat,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Open Freeform Vedic AI Chat")
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
