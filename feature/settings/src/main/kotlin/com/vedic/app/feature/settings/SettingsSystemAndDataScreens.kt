package com.vedic.app.feature.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.ScreenshotMonitor
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicRenderCapabilities
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.ui.VedicSettingsDivider
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsNavigationRow
import com.vedic.app.core.ui.VedicSettingsRadioRow
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsSwitchRow
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.data.scripture.PackInstallState
import java.io.File
import kotlinx.coroutines.launch

@Composable
fun SettingsCategoryRouteScreen(
    category: SettingsCategory,
    appMetadata: SettingsAppMetadata,
    onBack: () -> Unit,
    onOpenCategory: (SettingsCategory) -> Unit,
    onOpenOssLicenses: () -> Unit,
    onOpenAiWorkspace: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (category) {
        SettingsCategory.APPEARANCE -> SettingsAppearanceScreen(
            uiState = uiState,
            onBack = onBack,
            onSelectAppearanceMode = viewModel::selectAppearanceMode,
            onToggleAmoledDark = viewModel::setAmoledDarkEnabled,
            onSelectThemePreset = viewModel::selectThemePreset,
            onSelectCustomSeedArgb = viewModel::setCustomSeedArgb,
            onApplyCustomHex = viewModel::setCustomSeedHex,
            onToggleDecorativeMandala = viewModel::setDecorativeMandalaEnabled,
            onSelectDecorativeMandalaStyle = viewModel::setDecorativeMandalaStyle,
            onToggleSyncThemeAndAppIcon = viewModel::setSyncThemeAndAppIcon,
            modifier = modifier,
        )
        SettingsCategory.DESIGN_NAVIGATION -> SettingsDesignNavigationScreen(
            uiState = uiState,
            onBack = onBack,
            onSelectDesignStyle = viewModel::selectDesignStyle,
            onSelectNavigationBarStyle = viewModel::selectNavigationBarStyle,
            onToggleNavBarHideOnScroll = viewModel::setNavBarHideOnScroll,
            onToggleNavBarSelectedLabelBesideIcon = viewModel::setNavBarSelectedLabelBesideIcon,
            modifier = modifier,
        )
        SettingsCategory.READING_PREFERENCES -> SettingsReadingPreferencesScreen(
            uiState = uiState,
            onBack = onBack,
            onSelectReadingSurfaceTheme = viewModel::selectReadingSurfaceTheme,
            onSelectReaderMode = viewModel::selectReaderMode,
            onChangeSanskritSize = viewModel::setReaderSanskritFontSize,
            onChangeTranslationSize = viewModel::setReaderTranslationFontSize,
            onChangeLineHeight = viewModel::setReaderLineHeight,
            onToggleSerifSanskrit = viewModel::setReaderSerifSanskrit,
            onToggleSerifTranslation = viewModel::setReaderSerifTranslation,
            modifier = modifier,
        )
        SettingsCategory.LANGUAGE_SCRIPT -> SettingsLanguageScriptScreen(
            uiState = uiState,
            onBack = onBack,
            onSelectUiLanguage = viewModel::setUiLanguage,
            onSelectOriginalScript = viewModel::setOriginalScript,
            onSelectPrimaryTranslationLang = viewModel::setPrimaryTranslationLanguage,
            onToggleSecondaryTranslationLang = viewModel::toggleSecondaryTranslationLanguage,
            onSelectExplanationLang = viewModel::setExplanationLanguage,
            onSelectAiResponseLang = viewModel::setAiResponseLanguage,
            onSelectAudioLang = viewModel::setAudioLanguage,
            onApplyLanguageProfile = viewModel::applyLanguageProfile,
            modifier = modifier,
        )
        SettingsCategory.APP_ICON -> SettingsAppIconScreen(
            uiState = uiState,
            onBack = onBack,
            onSelectAppIcon = viewModel::selectAppIcon,
            onToggleSyncThemeAndAppIcon = viewModel::setSyncThemeAndAppIcon,
            modifier = modifier,
        )
        SettingsCategory.VEDIC_AI -> SettingsAiRouteScreen(
            onBack = onBack,
            onOpenAiWorkspace = onOpenAiWorkspace,
            modifier = modifier,
        )
        SettingsCategory.NOTIFICATIONS_WIDGETS -> SettingsNotificationsWidgetsScreen(
            uiState = uiState,
            onBack = onBack,
            onToggleDailyVerseReminder = viewModel::setDailyVerseReminderEnabled,
            onRefreshWidgetsNow = viewModel::refreshWidgetsNow,
            onDismissBanner = viewModel::dismissBanner,
            modifier = modifier,
        )
        SettingsCategory.DOWNLOADS_STORAGE -> SettingsDownloadsStorageRouteScreen(
            onBack = onBack,
            modifier = modifier,
        )
        SettingsCategory.PRIVACY_SECURITY -> SettingsPrivacySecurityScreen(
            uiState = uiState,
            onBack = onBack,
            onToggleLocalOnlyAi = viewModel::setLocalOnlyAiMode,
            onToggleBiometricLock = viewModel::setBiometricLockEnabled,
            onToggleScreenCaptureLock = viewModel::setScreenCaptureLockEnabled,
            onOpenBackupRestore = { onOpenCategory(SettingsCategory.BACKUP_RESTORE) },
            modifier = modifier,
        )
        SettingsCategory.BACKUP_RESTORE -> SettingsBackupRestoreRouteScreen(
            onBack = onBack,
            modifier = modifier,
        )
        SettingsCategory.ACCESSIBILITY -> SettingsAccessibilityScreen(
            uiState = uiState,
            onBack = onBack,
            onSelectAnimationIntensity = viewModel::setAnimationIntensity,
            onToggleReduceTransparency = viewModel::setReduceTransparency,
            modifier = modifier,
        )
        SettingsCategory.ABOUT_VEDIC -> SettingsAboutRouteScreen(
            appMetadata = appMetadata,
            onBack = onBack,
            onOpenLicences = { onOpenCategory(SettingsCategory.LICENCES_PROVENANCE) },
            modifier = modifier,
        )
        SettingsCategory.LICENCES_PROVENANCE -> SettingsLicencesProvenanceRouteScreen(
            onBack = onBack,
            onOpenOssLicenses = onOpenOssLicenses,
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsNotificationsWidgetsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onToggleDailyVerseReminder: (Boolean) -> Unit,
    onRefreshWidgetsNow: () -> Unit,
    onDismissBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onToggleDailyVerseReminder(granted)
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Notifications & Widgets",
                subtitle = if (uiState.dailyVerseReminderEnabled) "Daily study reminder active" else "Reminders off",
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
            uiState.statusBanner?.let { banner ->
                item(key = "notif_banner") {
                    StatusBannerCard(message = banner, onDismiss = onDismissBanner)
                }
            }

            item(key = "reminder_header") {
                VedicSettingsSectionHeader("Reminders")
            }

            item(key = "reminder_group") {
                VedicSettingsGroup {
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.NotificationsActive,
                        title = "Daily Verse & Streak Reminder",
                        subtitle = "Schedule a gentle once-daily notification linking directly into the Scripture Reader",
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

            item(key = "widgets_header") {
                VedicSettingsSectionHeader("Home Screen Widgets (Glance)")
            }

            item(key = "widgets_card") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Outlined.Widgets, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Text("Available Vedic Widgets", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "• Vedic Daily Verse: Displays today's Sanskrit verse & translation with direct tap-to-read.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = "• Vedic Reading Streak: Tracks verified verses read and daily study continuity.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(onClick = onRefreshWidgetsNow) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null)
                            Spacer(Modifier.padding(horizontal = 4.dp))
                            Text("Refresh Home Screen Widgets")
                        }
                    }
                }
            }

            item(key = "notif_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDownloadsStorageRouteScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsStorageViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importPackFromUri(uri)
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Downloads & Storage",
                subtitle = "${uiState.bundledScriptures.size} texts installed · ${formatBytes(uiState.cacheSizeBytes)} cache",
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
            uiState.statusBanner?.let { banner ->
                item(key = "storage_banner") {
                    StatusBannerCard(message = banner, onDismiss = viewModel::dismissBanner)
                }
            }

            item(key = "storage_summary") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Offline Scripture Corpus", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${uiState.bundledScriptures.size} editions loaded · ${uiState.bundledScriptures.sumOf { it.totalVerses }} verified passages available 100% offline.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { importLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                            ) {
                                Icon(Icons.Outlined.UploadFile, contentDescription = null)
                                Spacer(Modifier.padding(horizontal = 4.dp))
                                Text("Import .vpack")
                            }
                        }
                    }
                }
            }

            if (uiState.packCatalog.isNotEmpty()) {
                item(key = "packs_header") {
                    VedicSettingsSectionHeader("Verified Content Packs")
                }

                items(uiState.packCatalog, key = { it.packId }) { pack ->
                    val installState = uiState.installStates[pack.packId]
                    val alreadyInstalled = uiState.bundledScriptures.any { it.id == pack.scriptureId }
                    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pack.romanTitle, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "${pack.verseCount} verses · ${formatBytes(pack.sizeBytes)} · SHA-256 verified",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Button(
                                    onClick = { viewModel.installBundledPack(pack.packId) },
                                    enabled = installState !is PackInstallState.Installing,
                                ) {
                                    Icon(Icons.Outlined.CloudDownload, contentDescription = null)
                                    Spacer(Modifier.padding(horizontal = 3.dp))
                                    Text(if (alreadyInstalled) "Re-verify" else "Install")
                                }
                            }
                            if (installState is PackInstallState.Installing) {
                                LinearProgressIndicator(
                                    progress = { installState.progressPercent / 100f },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Text(installState.stage, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item(key = "cache_header") {
                VedicSettingsSectionHeader("Temporary Cache")
            }

            item(key = "cache_card") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("App Staging & Image Cache", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Currently using ${formatBytes(uiState.cacheSizeBytes)} (clearing preserves all notes & offline scriptures)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(onClick = viewModel::clearTemporaryCache) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = null)
                            Spacer(Modifier.padding(horizontal = 3.dp))
                            Text("Clear")
                        }
                    }
                }
            }

            item(key = "storage_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPrivacySecurityScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onToggleLocalOnlyAi: (Boolean) -> Unit,
    onToggleBiometricLock: (Boolean) -> Unit,
    onToggleScreenCaptureLock: (Boolean) -> Unit,
    onOpenBackupRestore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Privacy & Security",
                subtitle = if (uiState.securityConfig.biometricLockEnabled) "App lock protected" else "Standard access",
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
            item(key = "security_controls") {
                VedicSettingsGroup {
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.Lock,
                        title = "Local-Only Offline AI Mode",
                        subtitle = "Block all external AI endpoints strictly; keep study prompts offline",
                        checked = uiState.localOnlyAiMode,
                        onCheckedChange = onToggleLocalOnlyAi,
                    )
                    VedicSettingsDivider()
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.Fingerprint,
                        title = "Biometric / Device Credential Lock",
                        subtitle = "Require fingerprint, face unlock, or PIN before opening Vedic",
                        checked = uiState.securityConfig.biometricLockEnabled,
                        onCheckedChange = onToggleBiometricLock,
                    )
                    VedicSettingsDivider()
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.ScreenshotMonitor,
                        title = "Screen Capture Protection (FLAG_SECURE)",
                        subtitle = "Prevent screenshots, screen recording, and task-switcher previews",
                        checked = uiState.securityConfig.screenCaptureLockEnabled,
                        onCheckedChange = onToggleScreenCaptureLock,
                    )
                }
            }

            item(key = "security_vault_link") {
                VedicSettingsGroup {
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.Backup,
                        title = "Backup & Data Management",
                        subtitle = "Manage encrypted .vedicbackup vaults, granular exports & verification",
                        onClick = onOpenBackupRestore,
                    )
                }
            }

            item(key = "security_note") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "API keys and sensitive credentials are encrypted at rest via Google Tink AEAD & Android Keystore.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "security_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAccessibilityScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onSelectAnimationIntensity: (AnimationIntensity) -> Unit,
    onToggleReduceTransparency: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val density = LocalDensity.current
    val effectiveStyle = LocalVedicEffectiveDesignStyle.current

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Accessibility",
                subtitle = "Scale ${(density.fontScale * 100).toInt()}% · ${effectiveStyle.displayName}",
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
            item(key = "motion_header") {
                VedicSettingsSectionHeader("Motion & Animation Intensity")
            }

            item(key = "motion_group") {
                VedicSettingsGroup {
                    AnimationIntensity.entries.forEachIndexed { idx, intensity ->
                        if (idx > 0) VedicSettingsDivider()
                        val subtitle = when (intensity) {
                            AnimationIntensity.FULL -> "Spring physics, Liquid Glide stretch & expressive transitions"
                            AnimationIntensity.SUBTLE -> "Calm damped motion with minimal displacement"
                            AnimationIntensity.REDUCED -> "Instant snaps for vestibular comfort & battery saving"
                        }
                        VedicSettingsRadioRow(
                            title = intensity.name.lowercase().replaceFirstChar { it.uppercase() },
                            subtitle = subtitle,
                            selected = uiState.themeConfig.animationIntensity == intensity,
                            onClick = { onSelectAnimationIntensity(intensity) },
                        )
                    }
                }
            }

            item(key = "clarity_header") {
                VedicSettingsSectionHeader("Visual Clarity & Contrast")
            }

            item(key = "clarity_group") {
                VedicSettingsGroup {
                    VedicSettingsSwitchRow(
                        icon = Icons.Outlined.VisibilityOff,
                        title = "Reduce Transparency",
                        subtitle = "Replace optical refraction & atmospheric blur with opaque high-contrast Vedic Silk surfaces",
                        checked = uiState.themeConfig.reduceTransparency,
                        onCheckedChange = onToggleReduceTransparency,
                    )
                }
            }

            item(key = "scaling_status") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "System Font Scale: ${(density.fontScale * 100).toInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "All screens adapt up to 200% scaling with WCAG AA contrast-verified surfaces and 48dp+ touch targets.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "acc_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAboutRouteScreen(
    appMetadata: SettingsAppMetadata,
    onBack: () -> Unit,
    onOpenLicences: () -> Unit,
    modifier: Modifier = Modifier,
    infoViewModel: SettingsInfoViewModel = hiltViewModel(),
) {
    val infoState by infoViewModel.uiState.collectAsStateWithLifecycle()
    val capabilities = LocalVedicRenderCapabilities.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "About Vedic",
                subtitle = "Version ${appMetadata.versionName} (${appMetadata.versionCode})",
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
            item(key = "about_hero") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Vedic", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Ancient Wisdom. Modern Understanding.",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = "Privacy-first Hindu scripture reading, study notes, and citation-grounded AI assistant.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item(key = "about_details") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Application Details", style = MaterialTheme.typography.titleMedium)
                        AboutDetailRow("Version", "${appMetadata.versionName} (Build ${appMetadata.versionCode})")
                        AboutDetailRow("Application ID", appMetadata.applicationId)
                        AboutDetailRow("Loaded Texts", "${infoState.bundledScriptures.size} scriptures (${infoState.totalVersesLoaded} passages)")
                        AboutDetailRow("Telemetry & Ads", "None · 100% local-first database")
                        AboutDetailRow(
                            "Graphics Tier",
                            "API ${capabilities.sdkInt} · ${
                                when {
                                    capabilities.supportsLiquidGlass -> "Aether Prism Ready"
                                    capabilities.supportsFrostedGlass -> "Himalayan Mist Ready"
                                    else -> "Vedic Silk"
                                }
                            }",
                        )
                    }
                }
            }

            item(key = "about_links") {
                VedicSettingsGroup {
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.Gavel,
                        title = "Licences & Provenance",
                        subtitle = "Inspect primary text editions and open-source notices",
                        onClick = onOpenLicences,
                    )
                }
            }

            item(key = "about_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsLicencesProvenanceRouteScreen(
    onBack: () -> Unit,
    onOpenOssLicenses: () -> Unit,
    modifier: Modifier = Modifier,
    infoViewModel: SettingsInfoViewModel = hiltViewModel(),
) {
    val infoState by infoViewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Licences & Provenance",
                subtitle = "Authentic public-domain corpus & OSS",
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
            item(key = "prov_policy") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Content Provenance Guarantee", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Primary Sanskrit verses use critical and scholarly digital editions (BORI / GRETIL). English translations originate exclusively from public-domain scholarship (Shri Purohit Swami, Swami Sivananda) paired with 13 classical Sanskrit commentators. Restricted copyrighted works are excluded.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (infoState.bundledScriptures.isNotEmpty()) {
                item(key = "prov_editions_header") {
                    VedicSettingsSectionHeader("Bundled Corpus Sources")
                }

                items(infoState.bundledScriptures, key = { it.id }) { sc ->
                    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(sc.romanTitle, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Edition: ${sc.editionTitle} · Source: ${sc.sourceName ?: "Canonical archive"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            sc.licenseName?.let { lic ->
                                Text(
                                    text = "License: $lic",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }

            item(key = "oss_group") {
                VedicSettingsGroup {
                    VedicSettingsNavigationRow(
                        icon = Icons.Outlined.Gavel,
                        title = "Open-Source Software Licences",
                        subtitle = "View third-party library licences (Compose, Navigation 3, Haze, Backdrop, Tink, Room)",
                        onClick = onOpenOssLicenses,
                    )
                }
            }

            item(key = "prov_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@Composable
private fun AboutDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
internal fun StatusBannerCard(
    message: String,
    onDismiss: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = onDismiss) {
                Text("OK")
            }
        }
    }
}
