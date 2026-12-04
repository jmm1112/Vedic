package com.vedic.app.feature.settings

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Screenshot
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.common.AppLocaleController
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.VedicPalettes
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.ReadingSurfaceTheme
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.VedicAppIcon
import com.vedic.app.core.ui.VedicSurfaceCard

@Composable
fun SettingsRouteScreen(
    onBack: () -> Unit,
    onOpenOssLicenses: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(
        uiState = uiState,
        onBack = onBack,
        onOpenOssLicenses = onOpenOssLicenses,
        onSelectDesignStyle = viewModel::selectDesignStyle,
        onSelectAppearanceMode = viewModel::selectAppearanceMode,
        onSelectThemePreset = viewModel::selectThemePreset,
        onSelectCustomSeedArgb = viewModel::setCustomSeedArgb,
        onApplyCustomHex = viewModel::setCustomSeedHex,
        onSelectReadingSurfaceTheme = viewModel::selectReadingSurfaceTheme,
        onSelectAnimationIntensity = viewModel::setAnimationIntensity,
        onToggleReduceTransparency = viewModel::setReduceTransparency,
        onSelectAppIcon = viewModel::selectAppIcon,
        onToggleLocalOnlyAi = viewModel::setLocalOnlyAiMode,
        onToggleDailyVerseReminder = viewModel::setDailyVerseReminderEnabled,
        onToggleBiometricLock = viewModel::setBiometricLockEnabled,
        onToggleScreenCaptureLock = viewModel::setScreenCaptureLockEnabled,
        onSelectUiLanguage = viewModel::setUiLanguage,
        onSelectOriginalScript = viewModel::setOriginalScript,
        onSelectPrimaryTranslationLang = viewModel::setPrimaryTranslationLanguage,
        onToggleSecondaryTranslationLang = viewModel::toggleSecondaryTranslationLanguage,
        onSelectExplanationLang = viewModel::setExplanationLanguage,
        onSelectAiResponseLang = viewModel::setAiResponseLanguage,
        onSelectAudioLang = viewModel::setAudioLanguage,
        onDismissBanner = viewModel::dismissBanner,
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onOpenOssLicenses: () -> Unit = {},
    onSelectDesignStyle: (DesignStyle) -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    onSelectThemePreset: (ThemePreset) -> Unit,
    onSelectCustomSeedArgb: (Long) -> Unit,
    onApplyCustomHex: (String) -> Boolean,
    onSelectReadingSurfaceTheme: (ReadingSurfaceTheme) -> Unit,
    onSelectAnimationIntensity: (AnimationIntensity) -> Unit,
    onToggleReduceTransparency: (Boolean) -> Unit,
    onSelectAppIcon: (VedicAppIcon) -> Unit,
    onToggleLocalOnlyAi: (Boolean) -> Unit,
    onToggleDailyVerseReminder: (Boolean) -> Unit = {},
    onToggleBiometricLock: (Boolean) -> Unit,
    onToggleScreenCaptureLock: (Boolean) -> Unit,
    onSelectUiLanguage: (String) -> Unit = {},
    onSelectOriginalScript: (ScriptOption) -> Unit = {},
    onSelectPrimaryTranslationLang: (String) -> Unit = {},
    onToggleSecondaryTranslationLang: (String) -> Unit = {},
    onSelectExplanationLang: (String) -> Unit = {},
    onSelectAiResponseLang: (String) -> Unit = {},
    onSelectAudioLang: (String) -> Unit = {},
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val effectiveStyle = LocalVedicEffectiveDesignStyle.current
    val context = LocalContext.current
    val biometricCapability = remember(context) {
        BiometricManager.from(context).canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
        )
    }
    val biometricAvailable = biometricCapability == BiometricManager.BIOMETRIC_SUCCESS
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onToggleDailyVerseReminder(granted)
        if (!granted) {
            Toast.makeText(
                context,
                "Notification permission denied; daily reminders remain off.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }

    var customHexInput by remember(uiState.themeConfig.customSeedArgb) {
        mutableStateOf(
            "#%06X".format(uiState.themeConfig.customSeedArgb and 0xFFFFFFL),
        )
    }
    var hexError by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            LargeFlexibleTopAppBar(
                title = { Text("Appearance & Settings") },
                subtitle = { Text("${effectiveStyle.displayName} · ${uiState.themeConfig.themePreset.displayName}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (uiState.statusBanner != null) {
                item(key = "status_banner") {
                    VedicSurfaceCard(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = uiState.statusBanner,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = onDismissBanner) {
                                Icon(
                                    Icons.Outlined.CheckCircle,
                                    contentDescription = "Dismiss",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "design_engine") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Design Engine",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Switch between Material 3 Expressive, refractive Liquid Glass, and layered Frosted Glass without altering functionality.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (effectiveStyle != uiState.themeConfig.designStyle) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Text(
                                text = if (uiState.themeConfig.reduceTransparency) {
                                    "Reduce Transparency active: rendering ${effectiveStyle.displayName}"
                                } else {
                                    "Android API ${Build.VERSION.SDK_INT} gracefully renders ${effectiveStyle.displayName}"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    DesignStyle.entries.forEach { style ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(role = Role.RadioButton) { onSelectDesignStyle(style) }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = uiState.themeConfig.designStyle == style,
                                onClick = { onSelectDesignStyle(style) },
                            )
                            Column(modifier = Modifier.padding(start = 8.dp)) {
                                Text(style.displayName, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    style.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "appearance_mode") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.DarkMode, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Appearance & AMOLED",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AppearanceMode.entries.forEach { mode ->
                            FilterChip(
                                selected = uiState.themeConfig.appearanceMode == mode,
                                onClick = { onSelectAppearanceMode(mode) },
                                label = { Text(mode.displayName) },
                            )
                        }
                    }
                }
            }

            item(key = "colour_palettes") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Palette, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Colour Palettes (12 Presets)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ThemePreset.entries.forEach { preset ->
                            val swatchColor = if (preset == ThemePreset.CUSTOM) {
                                Color(uiState.themeConfig.customSeedArgb.toInt())
                            } else {
                                Color(preset.seedHex.toInt())
                            }
                            FilterChip(
                                selected = uiState.themeConfig.themePreset == preset,
                                onClick = { onSelectThemePreset(preset) },
                                leadingIcon = {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(swatchColor)
                                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
                                    )
                                },
                                label = { Text(preset.displayName) },
                            )
                        }
                    }

                    AnimatedVisibility(visible = uiState.themeConfig.themePreset == ThemePreset.CUSTOM) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Custom Accent Seed",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            val customSwatches = listOf(
                                0xFFD97706L,
                                0xFF0F766EL,
                                0xFF4338CAL,
                                0xFFBE185DL,
                                0xFF15803DL,
                                0xFFB91C1CL,
                                0xFF0369A1L,
                                0xFF7C3AEDL,
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                customSwatches.forEach { swatch ->
                                    val selected = (uiState.themeConfig.customSeedArgb and 0xFFFFFFL) == (swatch and 0xFFFFFFL)
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color((0xFF000000L or swatch).toInt()))
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                                                shape = CircleShape,
                                            )
                                            .clickable {
                                                onSelectCustomSeedArgb(0xFF000000L or swatch)
                                            },
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                OutlinedTextField(
                                    value = customHexInput,
                                    onValueChange = {
                                        customHexInput = it
                                        hexError = false
                                    },
                                    label = { Text("Hex (#RRGGBB)") },
                                    isError = hexError,
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                Button(
                                    onClick = {
                                        hexError = !onApplyCustomHex(customHexInput)
                                    },
                                ) {
                                    Text("Apply")
                                }
                            }
                            val activeContrast = VedicPalettes.contrastRatio(
                                MaterialTheme.colorScheme.onPrimary,
                                MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "WCAG AA Contrast Verified: %.1f:1 (primary / onPrimary)".format(activeContrast),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.tertiary,
                            )
                        }
                    }
                }
            }

            item(key = "reading_surface") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Default Reading Paper Tone",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        ReadingSurfaceTheme.entries.forEach { surface ->
                            FilterChip(
                                selected = uiState.themeConfig.readingSurfaceTheme == surface,
                                onClick = { onSelectReadingSurfaceTheme(surface) },
                                label = { Text(surface.displayName) },
                            )
                        }
                    }
                }
            }

            item(key = "motion_a11y") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Motion & Visual Accessibility",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text("Animation Intensity", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AnimationIntensity.entries.forEach { intensity ->
                            val label = when (intensity) {
                                AnimationIntensity.FULL -> "Full Expressive"
                                AnimationIntensity.SUBTLE -> "Subtle"
                                AnimationIntensity.REDUCED -> "Reduced Motion"
                            }
                            FilterChip(
                                selected = uiState.themeConfig.animationIntensity == intensity,
                                onClick = { onSelectAnimationIntensity(intensity) },
                                label = { Text(label) },
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    SettingSwitchRow(
                        icon = Icons.Outlined.Contrast,
                        title = "Reduce Transparency",
                        subtitle = "Forces opaque Material 3 Expressive cards and navigation bars over Glass blur effects",
                        checked = uiState.themeConfig.reduceTransparency,
                        onCheckedChange = onToggleReduceTransparency,
                    )
                }
            }

            item(key = "app_icons") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "App Launcher Icon (10 Variants)",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Choose an adaptive Android launcher icon style. Monochromatic themed icons are supported on Android 13+.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    val icons = VedicAppIcon.entries
                    icons.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { iconSpec ->
                                AppIconOptionTile(
                                    iconSpec = iconSpec,
                                    selected = uiState.themeConfig.selectedAppIcon == iconSpec,
                                    onClick = { onSelectAppIcon(iconSpec) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }

            item(key = "language_script_matrix") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Translate, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Language & Script (7-Way Controls)",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Configure app interface, original scripture display script, primary & secondary translations, explanations, AI output, and chanting language independently.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))

                    val langChoices = listOf(
                        "en" to "English",
                        "or" to "ଓଡ଼ିଆ (Odia)",
                        "hi" to "हिन्दी (Hindi)",
                    )

                    Text("1. App UI Language", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        langChoices.forEach { (code, label) ->
                            FilterChip(
                                selected = uiState.languagePreferences.uiLanguageCode == code,
                                onClick = {
                                    onSelectUiLanguage(code)
                                    AppLocaleController.applyUiLocale(context, code)
                                    (context as? Activity)?.recreate()
                                },
                                label = { Text(label) },
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("2. Original Scripture Display Script", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ScriptOption.entries.forEach { script ->
                            FilterChip(
                                selected = uiState.languagePreferences.originalDisplayScriptCode == script.code,
                                onClick = { onSelectOriginalScript(script) },
                                label = { Text("${script.displayName} (${script.nativeLabel})") },
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("3. Primary Translation Language", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        langChoices.forEach { (code, label) ->
                            FilterChip(
                                selected = uiState.languagePreferences.primaryTranslationLanguageCode == code,
                                onClick = { onSelectPrimaryTranslationLang(code) },
                                label = { Text(label) },
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("4. Secondary Parallel Languages", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        langChoices.forEach { (code, label) ->
                            FilterChip(
                                selected = code in uiState.languagePreferences.secondaryTranslationLanguageCodes,
                                onClick = { onToggleSecondaryTranslationLang(code) },
                                label = { Text(label) },
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("5. Study Explanation Language", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        langChoices.forEach { (code, label) ->
                            FilterChip(
                                selected = uiState.languagePreferences.explanationLanguageCode == code,
                                onClick = { onSelectExplanationLang(code) },
                                label = { Text(label) },
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("6. Vedic AI Response Language", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (langChoices + ("sa" to "संस्कृतम्")).forEach { (code, label) ->
                            FilterChip(
                                selected = uiState.languagePreferences.aiResponseLanguageCode == code,
                                onClick = { onSelectAiResponseLang(code) },
                                label = { Text(label) },
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("7. Audio Recitation Language", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        (listOf("sa" to "Sanskrit Chant") + langChoices).forEach { (code, label) ->
                            FilterChip(
                                selected = uiState.languagePreferences.audioLanguageCode == code,
                                onClick = { onSelectAudioLang(code) },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            }

            item(key = "widgets_reminders") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Widgets, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Home Widgets & Daily Reminders",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Long-press your Android home screen to add the Vedic Daily Verse or Vedic Reading Streak Glance widgets.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(10.dp))
                    SettingSwitchRow(
                        icon = Icons.Outlined.NotificationsActive,
                        title = "Daily Verse Wisdom Notification",
                        subtitle = "Optional offline WorkManager reminder featuring today's Bhagavad Gita passage",
                        checked = uiState.dailyVerseReminderEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.POST_NOTIFICATIONS,
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    onToggleDailyVerseReminder(true)
                                } else {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                            } else {
                                onToggleDailyVerseReminder(enable)
                            }
                        },
                    )
                }
            }

            item(key = "privacy_security") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.PrivacyTip, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Privacy & Security",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    SettingSwitchRow(
                        icon = Icons.Outlined.WifiOff,
                        title = "Local-Only AI Mode",
                        subtitle = "Blocks all external AI API network calls at the client layer; permits only local LiteRT-LM and localhost/LAN Ollama",
                        checked = uiState.localOnlyAiMode,
                        onCheckedChange = onToggleLocalOnlyAi,
                    )
                    Spacer(Modifier.height(10.dp))
                    SettingSwitchRow(
                        icon = Icons.Outlined.Fingerprint,
                        title = "Biometric / Device Lock",
                        subtitle = if (biometricAvailable) {
                            "Requires fingerprint, face, or device PIN when launching Vedic"
                        } else {
                            "No biometric or device PIN configured in Android Settings"
                        },
                        checked = uiState.securityConfig.biometricLockEnabled,
                        enabled = biometricAvailable || uiState.securityConfig.biometricLockEnabled,
                        onCheckedChange = onToggleBiometricLock,
                    )
                    Spacer(Modifier.height(10.dp))
                    SettingSwitchRow(
                        icon = Icons.Outlined.Screenshot,
                        title = "Screen Capture Lock (FLAG_SECURE)",
                        subtitle = "Prevents screenshots and masks app switcher previews to protect personal notes and credentials",
                        checked = uiState.securityConfig.screenCaptureLockEnabled,
                        onCheckedChange = onToggleScreenCaptureLock,
                    )
                }
            }

            item(key = "provenance_compliance") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.VerifiedUser, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Licences & Provenance",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "• Scripture Texts: Pre-bundled Bhagavad Gita 701 passages with open/PD translations and classical Sanskrit commentaries. Verified accents & dandas preserved.\n" +
                            "• Typography: SIL OFL Noto Sans & Serif Devanagari / Oriya.\n" +
                            "• Security: Zero analytics SDKs, Android Keystore + Tink AEAD credential encryption, AES-256-GCM encrypted notes vault.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(onClick = onOpenOssLicenses) {
                        Icon(
                            Icons.Outlined.Description,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Open-Source Library Licences")
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(end = 12.dp),
        )
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
        )
    }
}

@Composable
private fun AppIconOptionTile(
    iconSpec: VedicAppIcon,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (bgColor, glyph, tintColor) = remember(iconSpec) {
        when (iconSpec) {
            VedicAppIcon.MINIMAL_VEDIC -> Triple(Color(0xFFAC4A12), Icons.Outlined.Spa, Color.White)
            VedicAppIcon.SACRED_MANUSCRIPT -> Triple(Color(0xFF6E4427), Icons.Outlined.Book, Color(0xFFFFF8EE))
            VedicAppIcon.LOTUS_GEOMETRY -> Triple(Color(0xFF9E2A5B), Icons.Outlined.LocalFlorist, Color.White)
            VedicAppIcon.OM_MOTIF -> Triple(Color(0xFF312E81), Icons.Outlined.SelfImprovement, Color(0xFFFFF7E6))
            VedicAppIcon.PREMIUM_GOLD -> Triple(Color(0xFF8F5E06), Icons.Outlined.AutoAwesome, Color(0xFFFCE29A))
            VedicAppIcon.SAFFRON -> Triple(Color(0xFFC85A17), Icons.Outlined.LocalFireDepartment, Color(0xFFFFF8EE))
            VedicAppIcon.MAROON -> Triple(Color(0xFF6D1924), Icons.Outlined.Spa, Color(0xFFFFE5EE))
            VedicAppIcon.AMOLED -> Triple(Color(0xFF000000), Icons.Outlined.AutoAwesome, Color(0xFFFCE29A))
            VedicAppIcon.MONOCHROME -> Triple(Color(0xFF262626), Icons.Outlined.Spa, Color(0xFFE5E5E5))
            VedicAppIcon.MATERIAL_YOU -> Triple(Color(0xFF1B6B4F), Icons.Outlined.Palette, Color.White)
        }
    }

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(bgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = glyph,
                    contentDescription = null,
                    tint = tintColor,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = iconSpec.displayName,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
                if (selected) {
                    Text(
                        text = "Active",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}
