package com.vedic.app.feature.settings

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Audiotrack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vedic.app.core.common.AppLocaleController
import com.vedic.app.core.designsystem.VedicScriptFonts
import com.vedic.app.core.localisation.IndicTransliterator
import com.vedic.app.core.model.LanguageCoverageStatus
import com.vedic.app.core.model.ReaderMode
import com.vedic.app.core.model.ReadingSurfaceTheme
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.model.VedicLanguageCatalog
import com.vedic.app.core.ui.VedicSettingsDivider
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsSwitchRow
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSettingsValueRow
import com.vedic.app.core.ui.VedicSurfaceCard
import kotlin.math.roundToInt

private data class PaperPreviewColors(
    val background: Color,
    val card: Color,
    val primaryInk: Color,
    val accentInk: Color,
)

@Composable
private fun previewColorsForPaper(theme: ReadingSurfaceTheme): PaperPreviewColors = when (theme) {
    ReadingSurfaceTheme.MATCH_APP -> PaperPreviewColors(
        background = MaterialTheme.colorScheme.background,
        card = MaterialTheme.colorScheme.surfaceContainerLow,
        primaryInk = MaterialTheme.colorScheme.onBackground,
        accentInk = MaterialTheme.colorScheme.primary,
    )
    ReadingSurfaceTheme.PAPER_WHITE -> PaperPreviewColors(
        background = Color(0xFFFCFCFA),
        card = Color(0xFFF3F1EA),
        primaryInk = Color(0xFF1F1B16),
        accentInk = Color(0xFF8C3B0C),
    )
    ReadingSurfaceTheme.WARM_PARCHMENT -> PaperPreviewColors(
        background = Color(0xFFFBF6EA),
        card = Color(0xFFE9E2C8),
        primaryInk = Color(0xFF2D1E10),
        accentInk = Color(0xFF7A3512),
    )
    ReadingSurfaceTheme.SEPIA_MANUSCRIPT -> PaperPreviewColors(
        background = Color(0xFFF2E6CE),
        card = Color(0xFFE6D5B3),
        primaryInk = Color(0xFF33210D),
        accentInk = Color(0xFF6B2D0B),
    )
    ReadingSurfaceTheme.SOFT_SLATE -> PaperPreviewColors(
        background = Color(0xFF161920),
        card = Color(0xFF212631),
        primaryInk = Color(0xFFECEEF3),
        accentInk = Color(0xFFF2B679),
    )
    ReadingSurfaceTheme.AMOLED_INK -> PaperPreviewColors(
        background = Color(0xFF000000),
        card = Color(0xFF111216),
        primaryInk = Color(0xFFF1ECE1),
        accentInk = Color(0xFFF5BC73),
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsReadingPreferencesScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onSelectReadingSurfaceTheme: (ReadingSurfaceTheme) -> Unit,
    onSelectReaderMode: (ReaderMode) -> Unit,
    onChangeSanskritSize: (Float) -> Unit,
    onChangeTranslationSize: (Float) -> Unit,
    onChangeLineHeight: (Float) -> Unit,
    onToggleSerifSanskrit: (Boolean) -> Unit,
    onToggleSerifTranslation: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val paperColors = previewColorsForPaper(uiState.themeConfig.readingSurfaceTheme)
    val readerPrefs = uiState.readerPreferences

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Reading Preferences",
                subtitle = "${uiState.themeConfig.readingSurfaceTheme.displayName} · ${readerPrefs.sanskritFontSizeSp.toInt()}sp",
                onBack = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "live_scripture_preview") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = paperColors.background,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "LIVE SCRIPTURE PREVIEW · SANSKRIT & TRANSLATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = paperColors.accentInk,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।",
                            fontFamily = if (readerPrefs.useSerifForSanskrit) {
                                VedicScriptFonts.DevanagariSerif
                            } else {
                                FontFamily.SansSerif
                            },
                            fontSize = readerPrefs.sanskritFontSizeSp.sp,
                            lineHeight = (readerPrefs.sanskritFontSizeSp * readerPrefs.lineHeightMultiplier).sp,
                            color = paperColors.primaryInk,
                        )
                        Text(
                            text = "You have a right to perform your prescribed duty alone, never to its fruits.",
                            fontFamily = if (readerPrefs.useSerifForTranslation) {
                                FontFamily.Serif
                            } else {
                                FontFamily.SansSerif
                            },
                            fontSize = readerPrefs.translationFontSizeSp.sp,
                            lineHeight = (readerPrefs.translationFontSizeSp * readerPrefs.lineHeightMultiplier).sp,
                            color = paperColors.primaryInk.copy(alpha = 0.86f),
                        )
                    }
                }
            }

            item(key = "paper_header") {
                VedicSettingsSectionHeader("Paper Tone (Independent of App Theme)")
            }

            item(key = "paper_grid") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReadingSurfaceTheme.entries.forEach { surface ->
                            val colors = previewColorsForPaper(surface)
                            val selected = uiState.themeConfig.readingSurfaceTheme == surface
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.background,
                                border = BorderStroke(
                                    width = if (selected) 2.2.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                modifier = Modifier.clickable { onSelectReadingSurfaceTheme(surface) },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(colors.card)
                                            .border(1.dp, colors.accentInk, CircleShape),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = colors.accentInk,
                                                modifier = Modifier.size(10.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = surface.displayName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.primaryInk,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "typography_header") {
                VedicSettingsSectionHeader("Global Typography & Spacing")
            }

            item(key = "typography_controls") {
                VedicSettingsGroup {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Sanskrit Font Size (${readerPrefs.sanskritFontSizeSp.toInt()}sp)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Slider(
                            value = readerPrefs.sanskritFontSizeSp,
                            onValueChange = onChangeSanskritSize,
                            valueRange = 18f..36f,
                        )
                        Text(
                            text = "Translation Font Size (${readerPrefs.translationFontSizeSp.toInt()}sp)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Slider(
                            value = readerPrefs.translationFontSizeSp,
                            onValueChange = onChangeTranslationSize,
                            valueRange = 13f..26f,
                        )
                        val formattedLine = ((readerPrefs.lineHeightMultiplier * 10f).roundToInt() / 10f).toString()
                        Text(
                            text = "Line Height Multiplier (${formattedLine}x)",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Slider(
                            value = readerPrefs.lineHeightMultiplier,
                            onValueChange = onChangeLineHeight,
                            valueRange = 1.2f..2.1f,
                        )
                    }
                    VedicSettingsDivider(startIndent = false)
                    VedicSettingsSwitchRow(
                        title = "Serif Font for Sanskrit",
                        subtitle = "Preserve classical calligraphic stroke forms in verse text",
                        checked = readerPrefs.useSerifForSanskrit,
                        onCheckedChange = onToggleSerifSanskrit,
                    )
                    VedicSettingsDivider(startIndent = false)
                    VedicSettingsSwitchRow(
                        title = "Serif Font for Translations",
                        subtitle = "Editorial serif body prose for comfortable long reading",
                        checked = readerPrefs.useSerifForTranslation,
                        onCheckedChange = onToggleSerifTranslation,
                    )
                }
            }

            item(key = "mode_header") {
                VedicSettingsSectionHeader("Default Reader Layout")
            }

            item(key = "mode_chips") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ReaderMode.entries.forEach { mode ->
                            FilterChip(
                                selected = readerPrefs.readerMode == mode,
                                onClick = { onSelectReaderMode(mode) },
                                label = { Text(mode.shortLabel) },
                            )
                        }
                    }
                }
            }

            item(key = "reading_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

private enum class LanguagePickerSlot {
    UI_LANGUAGE,
    ORIGINAL_SCRIPT,
    PRIMARY_TRANSLATION,
    SECONDARY_TRANSLATIONS,
    EXPLANATION_LANGUAGE,
    AI_LANGUAGE,
    AUDIO_LANGUAGE,
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsLanguageScriptScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onSelectUiLanguage: (String) -> Unit,
    onSelectOriginalScript: (ScriptOption) -> Unit,
    onSelectPrimaryTranslationLang: (String) -> Unit,
    onToggleSecondaryTranslationLang: (String) -> Unit,
    onSelectExplanationLang: (String) -> Unit,
    onSelectAiResponseLang: (String) -> Unit,
    onSelectAudioLang: (String) -> Unit,
    onApplyLanguageProfile: (String) -> Unit = { code ->
        onSelectPrimaryTranslationLang(code)
        onSelectExplanationLang(code)
        onSelectAiResponseLang(code)
    },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var activeSlot by remember { mutableStateOf<LanguagePickerSlot?>(null) }

    val langLabels = remember {
        VedicLanguageCatalog.all.associate { spec ->
            spec.code to spec.promptDisplayName
        }
    }

    val prefs = uiState.languagePreferences
    val activeScript = ScriptOption.fromCode(prefs.originalDisplayScriptCode)
    val secondarySummary = prefs.secondaryTranslationLanguageCodes
        .map { VedicLanguageCatalog.findByCode(it).englishName }
        .ifEmpty { listOf("None") }
        .joinToString(", ")

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Language & Script",
                subtitle = "${langLabels[prefs.uiLanguageCode] ?: "English"} · ${activeScript.displayName}",
                onBack = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "quick_language_profile") {
                val quickPresets = remember {
                    listOf("en", "hi", "or", "sa", "bn", "gu", "ta", "te")
                        .map { VedicLanguageCatalog.findByCode(it) }
                }
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Quick Reading & AI Language Profile",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Tap any language below to align Primary Translation, Study Explanations, and Strict Vedic AI Replies in one tap — or customize each role independently underneath.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            quickPresets.forEach { spec ->
                                val isAligned = prefs.primaryTranslationLanguageCode.equals(spec.code, ignoreCase = true) &&
                                    prefs.explanationLanguageCode.equals(spec.code, ignoreCase = true) &&
                                    prefs.aiResponseLanguageCode.equals(spec.code, ignoreCase = true)
                                FilterChip(
                                    selected = isAligned,
                                    onClick = { onApplyLanguageProfile(spec.code) },
                                    label = { Text(spec.chipLabel) },
                                )
                            }
                        }
                    }
                }
            }

            item(key = "app_script_group") {
                VedicSettingsGroup {
                    VedicSettingsValueRow(
                        icon = Icons.Outlined.Language,
                        title = "App UI Language",
                        subtitle = "Menus, tabs, navigation labels and controls (Offline localized: EN, HI, OR)",
                        value = langLabels[prefs.uiLanguageCode] ?: "English",
                        onClick = { activeSlot = LanguagePickerSlot.UI_LANGUAGE },
                    )
                    VedicSettingsDivider()
                    VedicSettingsValueRow(
                        icon = Icons.Outlined.Translate,
                        title = "Original Scripture Script",
                        subtitle = "Transliterate Sanskrit accurately across 11 Indic & Roman scripts",
                        value = "${activeScript.displayName} (${activeScript.nativeLabel})",
                        onClick = { activeSlot = LanguagePickerSlot.ORIGINAL_SCRIPT },
                    )
                }
            }

            item(key = "translations_header") {
                VedicSettingsSectionHeader("Translations & Commentary")
            }

            item(key = "translations_group") {
                VedicSettingsGroup {
                    VedicSettingsValueRow(
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        title = "Primary Translation",
                        subtitle = "Default language below each Sanskrit verse",
                        value = langLabels[prefs.primaryTranslationLanguageCode] ?: "English",
                        onClick = { activeSlot = LanguagePickerSlot.PRIMARY_TRANSLATION },
                    )
                    VedicSettingsDivider()
                    VedicSettingsValueRow(
                        icon = Icons.AutoMirrored.Outlined.MenuBook,
                        title = "Secondary Parallel Languages",
                        subtitle = "Additional translations & script rows visible in Reader",
                        value = secondarySummary,
                        onClick = { activeSlot = LanguagePickerSlot.SECONDARY_TRANSLATIONS },
                    )
                    VedicSettingsDivider()
                    VedicSettingsValueRow(
                        icon = Icons.Outlined.School,
                        title = "Study Explanation Language",
                        subtitle = "Strict language for verse meanings, real-life guidance & context",
                        value = langLabels[prefs.explanationLanguageCode] ?: "English",
                        onClick = { activeSlot = LanguagePickerSlot.EXPLANATION_LANGUAGE },
                    )
                }
            }

            item(key = "ai_audio_header") {
                VedicSettingsSectionHeader("Vedic AI & Recitation")
            }

            item(key = "ai_audio_group") {
                VedicSettingsGroup {
                    VedicSettingsValueRow(
                        icon = Icons.Outlined.AutoAwesome,
                        title = "Vedic AI Response Language (Strict)",
                        subtitle = "Strictly enforced across Vedic AI Chat, Sanskrit AI Guru & Notes AI",
                        value = langLabels[prefs.aiResponseLanguageCode] ?: "English",
                        onClick = { activeSlot = LanguagePickerSlot.AI_LANGUAGE },
                    )
                    VedicSettingsDivider()
                    VedicSettingsValueRow(
                        icon = Icons.Outlined.RecordVoiceOver,
                        title = "Audio Recitation Language",
                        subtitle = "Preferred voice track for chanting and read-aloud",
                        value = if (prefs.audioLanguageCode == "sa") {
                            "Sanskrit Chant"
                        } else {
                            langLabels[prefs.audioLanguageCode] ?: "Sanskrit Chant"
                        },
                        onClick = { activeSlot = LanguagePickerSlot.AUDIO_LANGUAGE },
                    )
                }
            }

            item(key = "coverage_header") {
                VedicSettingsSectionHeader("Language & Script Support Status")
            }

            item(key = "coverage_preview_card") {
                val sampleDeva = "धर्मक्षेत्रे कुरुक्षेत्रे समवेता युयुत्सवः"
                val renderedSample = remember(activeScript) {
                    IndicTransliterator.transliterateFromDevanagari(sampleDeva, activeScript)
                }
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Live Script Preview · ${activeScript.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = renderedSample,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = if (activeScript.isTransliteratedFromDevanagari) {
                                "Script transliteration converts Sanskrit characters into ${activeScript.displayName} script offline. It is separate from verified human translations."
                            } else {
                                "Original Devanagari Sanskrit source script preserved offline."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (uiState.languageCoverageMatrix.isNotEmpty()) {
                            VedicSettingsDivider(startIndent = false)
                            uiState.languageCoverageMatrix.forEach { entry ->
                                val badgeColor = when (entry.status) {
                                    LanguageCoverageStatus.AVAILABLE_OFFLINE -> MaterialTheme.colorScheme.tertiaryContainer
                                    LanguageCoverageStatus.AVAILABLE_ONLINE -> MaterialTheme.colorScheme.primaryContainer
                                    LanguageCoverageStatus.PARTIALLY_AVAILABLE -> MaterialTheme.colorScheme.secondaryContainer
                                    LanguageCoverageStatus.TRANSLATION_NOT_VERIFIED,
                                    LanguageCoverageStatus.NOT_YET_AVAILABLE,
                                    LanguageCoverageStatus.FONT_OR_RENDERING_ISSUE -> MaterialTheme.colorScheme.errorContainer
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = "${entry.roleLabel}: ${entry.languageName}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = badgeColor,
                                        ) {
                                            Text(
                                                text = entry.status.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                    Text(
                                        text = entry.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "lang_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }

    activeSlot?.let { slot ->
        LanguageSearchablePickerSheet(
            slot = slot,
            uiState = uiState,
            onDismiss = { activeSlot = null },
            onSelectUiLanguage = { code ->
                onSelectUiLanguage(code)
                AppLocaleController.applyUiLocale(context, code)
                (context as? Activity)?.recreate()
                activeSlot = null
            },
            onSelectOriginalScript = { script ->
                onSelectOriginalScript(script)
                activeSlot = null
            },
            onSelectPrimaryTranslationLang = { code ->
                onSelectPrimaryTranslationLang(code)
                activeSlot = null
            },
            onToggleSecondaryTranslationLang = onToggleSecondaryTranslationLang,
            onSelectExplanationLang = { code ->
                onSelectExplanationLang(code)
                activeSlot = null
            },
            onSelectAiResponseLang = { code ->
                onSelectAiResponseLang(code)
                activeSlot = null
            },
            onSelectAudioLang = { code ->
                onSelectAudioLang(code)
                activeSlot = null
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LanguageSearchablePickerSheet(
    slot: LanguagePickerSlot,
    uiState: SettingsUiState,
    onDismiss: () -> Unit,
    onSelectUiLanguage: (String) -> Unit,
    onSelectOriginalScript: (ScriptOption) -> Unit,
    onSelectPrimaryTranslationLang: (String) -> Unit,
    onToggleSecondaryTranslationLang: (String) -> Unit,
    onSelectExplanationLang: (String) -> Unit,
    onSelectAiResponseLang: (String) -> Unit,
    onSelectAudioLang: (String) -> Unit,
) {
    var filterQuery by remember(slot) { mutableStateOf("") }
    val uiLanguages = remember {
        VedicLanguageCatalog.uiSupported.map { it.code to it.promptDisplayName }
    }
    val allLanguages = remember {
        VedicLanguageCatalog.all.map { it.code to it.promptDisplayName }
    }
    val audioLanguages = remember {
        listOf("sa" to "Sanskrit Chant (संस्कृतम्)") +
            VedicLanguageCatalog.all.filterNot { it.code == "sa" }.map { it.code to it.promptDisplayName }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = when (slot) {
                    LanguagePickerSlot.UI_LANGUAGE -> "App UI Language"
                    LanguagePickerSlot.ORIGINAL_SCRIPT -> "Original Scripture Script"
                    LanguagePickerSlot.PRIMARY_TRANSLATION -> "Primary Translation Language"
                    LanguagePickerSlot.SECONDARY_TRANSLATIONS -> "Secondary Parallel Languages"
                    LanguagePickerSlot.EXPLANATION_LANGUAGE -> "Study Explanation Language"
                    LanguagePickerSlot.AI_LANGUAGE -> "Vedic AI Response Language"
                    LanguagePickerSlot.AUDIO_LANGUAGE -> "Audio Recitation Language"
                },
                style = MaterialTheme.typography.titleLarge,
            )

            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it },
                placeholder = { Text("Search language or script…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            val query = filterQuery.trim().lowercase()
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                if (slot == LanguagePickerSlot.ORIGINAL_SCRIPT) {
                    val filtered = ScriptOption.entries.filter {
                        query.isEmpty() ||
                            it.displayName.lowercase().contains(query) ||
                            it.nativeLabel.lowercase().contains(query) ||
                            it.code.lowercase().contains(query)
                    }
                    items(filtered, key = { it.code }) { script ->
                        val selected = uiState.languagePreferences.originalDisplayScriptCode == script.code
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectOriginalScript(script) }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            RadioButton(selected = selected, onClick = { onSelectOriginalScript(script) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(script.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = script.nativeLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                } else {
                    val options = when (slot) {
                        LanguagePickerSlot.UI_LANGUAGE -> uiLanguages
                        LanguagePickerSlot.AUDIO_LANGUAGE -> audioLanguages
                        else -> allLanguages
                    }.filter { (code, label) ->
                        query.isEmpty() || code.contains(query) || label.lowercase().contains(query)
                    }

                    items(options, key = { it.first }) { (code, label) ->
                        val isSelected = when (slot) {
                            LanguagePickerSlot.UI_LANGUAGE -> uiState.languagePreferences.uiLanguageCode == code
                            LanguagePickerSlot.PRIMARY_TRANSLATION -> uiState.languagePreferences.primaryTranslationLanguageCode == code
                            LanguagePickerSlot.SECONDARY_TRANSLATIONS -> code in uiState.languagePreferences.secondaryTranslationLanguageCodes
                            LanguagePickerSlot.EXPLANATION_LANGUAGE -> uiState.languagePreferences.explanationLanguageCode == code
                            LanguagePickerSlot.AI_LANGUAGE -> uiState.languagePreferences.aiResponseLanguageCode == code
                            LanguagePickerSlot.AUDIO_LANGUAGE -> uiState.languagePreferences.audioLanguageCode == code
                            LanguagePickerSlot.ORIGINAL_SCRIPT -> false
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    when (slot) {
                                        LanguagePickerSlot.UI_LANGUAGE -> onSelectUiLanguage(code)
                                        LanguagePickerSlot.PRIMARY_TRANSLATION -> onSelectPrimaryTranslationLang(code)
                                        LanguagePickerSlot.SECONDARY_TRANSLATIONS -> onToggleSecondaryTranslationLang(code)
                                        LanguagePickerSlot.EXPLANATION_LANGUAGE -> onSelectExplanationLang(code)
                                        LanguagePickerSlot.AI_LANGUAGE -> onSelectAiResponseLang(code)
                                        LanguagePickerSlot.AUDIO_LANGUAGE -> onSelectAudioLang(code)
                                        LanguagePickerSlot.ORIGINAL_SCRIPT -> Unit
                                    }
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            if (slot == LanguagePickerSlot.SECONDARY_TRANSLATIONS) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { onToggleSecondaryTranslationLang(code) },
                                )
                            } else {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        when (slot) {
                                            LanguagePickerSlot.UI_LANGUAGE -> onSelectUiLanguage(code)
                                            LanguagePickerSlot.PRIMARY_TRANSLATION -> onSelectPrimaryTranslationLang(code)
                                            LanguagePickerSlot.EXPLANATION_LANGUAGE -> onSelectExplanationLang(code)
                                            LanguagePickerSlot.AI_LANGUAGE -> onSelectAiResponseLang(code)
                                            LanguagePickerSlot.AUDIO_LANGUAGE -> onSelectAudioLang(code)
                                            LanguagePickerSlot.SECONDARY_TRANSLATIONS,
                                            LanguagePickerSlot.ORIGINAL_SCRIPT -> Unit
                                        }
                                    },
                                )
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
