package com.vedic.app.feature.settings

import android.content.Intent
import android.net.Uri
import android.text.format.Formatter
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.LocalVedicGlassPalette
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.network.update.NoteSection
import com.vedic.app.core.network.update.NoteSpan
import com.vedic.app.core.network.update.NoteText
import com.vedic.app.core.network.update.ReleaseNotes
import com.vedic.app.core.network.update.VedicAppRelease
import com.vedic.app.core.network.update.VedicSemanticVersion
import com.vedic.app.core.network.update.VedicUpdateCheckResult
import com.vedic.app.core.network.update.VedicUpdateUrlPolicy
import com.vedic.app.core.ui.VedicDynamicAppLogo
import com.vedic.app.core.ui.VedicSettingsDivider
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsSwitchRow
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSurfaceCard
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SettingsUpdateRouteScreen(
    appMetadata: SettingsAppMetadata,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsUpdateViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(appMetadata.versionName) {
        viewModel.checkIfNeeded(appMetadata.versionName)
    }

    val openVerifiedUrl: (String) -> Unit = { candidate ->
        val safeUrl = VedicUpdateUrlPolicy.sanitizeReleaseOrDownloadUrl(candidate)
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    val openNoteLink: (String) -> Unit = { candidate ->
        if (VedicUpdateUrlPolicy.isSafeReleaseNoteLink(candidate)) {
            runCatching {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(candidate)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }

    SettingsUpdateScreen(
        uiState = uiState,
        appMetadata = appMetadata,
        onBack = onBack,
        onCheckNow = { viewModel.checkNow(appMetadata.versionName) },
        onDownloadRelease = { release ->
            val apk = release.fdroidApk
            if (appMetadata.canInstallGitHubUpdates && apk != null) viewModel.downloadUpdate(apk)
            else openVerifiedUrl(release.releasePageUrl)
        },
        onCancelDownload = viewModel::cancelDownload,
        onInstallUpdate = { download -> viewModel.installUpdate(download, context::startActivity) },
        onOpenGitHubReleases = { release ->
            openVerifiedUrl(release?.releasePageUrl ?: VedicUpdateUrlPolicy.RELEASES_PAGE_URL)
        },
        onOpenNoteLink = openNoteLink,
        onToggleAutoCheck = viewModel::setAutoCheckEnabled,
        onTogglePreReleases = { enabled ->
            viewModel.setIncludePreReleases(enabled, appMetadata.versionName)
        },
        onSkipRelease = {
            viewModel.skipCurrentRelease()
            onBack()
        },
        onClearSkippedVersion = viewModel::clearSkippedVersion,
        onDismissStatus = viewModel::dismissStatusMessage,
        modifier = modifier,
    )
}

/**
 * JM-Tube-inspired App Update screen featuring:
 * - Dynamic Vedic app logo header with version transition, APK size & publish date fact pills
 * - Categorized segmented Release Notes cards (`New`, `Improved`, `Fixed`) with clickable HTTPS links
 * - Update channel & automatic background check preferences
 * - Sticky download progress and install actions for the F-Droid release variant
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsUpdateScreen(
    uiState: AppUpdateUiState,
    appMetadata: SettingsAppMetadata,
    onBack: () -> Unit,
    onCheckNow: () -> Unit,
    onDownloadRelease: (VedicAppRelease) -> Unit,
    onOpenGitHubReleases: (VedicAppRelease?) -> Unit,
    onOpenNoteLink: (String) -> Unit,
    onToggleAutoCheck: (Boolean) -> Unit,
    onTogglePreReleases: (Boolean) -> Unit,
    onSkipRelease: () -> Unit,
    onClearSkippedVersion: () -> Unit,
    onDismissStatus: () -> Unit,
    modifier: Modifier = Modifier,
    onCancelDownload: () -> Unit = {},
    onInstallUpdate: (AppUpdateDownload) -> Unit = {},
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val availableRelease = (uiState.result as? VedicUpdateCheckResult.UpdateAvailable)?.release
    val download = uiState.download?.takeIf {
        appMetadata.canInstallGitHubUpdates &&
            (it.isActive || availableRelease == null || it.releaseTag == availableRelease.tagName)
    }
    val installedVersion = remember(appMetadata.versionName) {
        VedicSemanticVersion.normalizeDisplayVersion(appMetadata.versionName)
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "App Update",
                subtitle = "v$installedVersion (${appMetadata.versionCode})",
                onBack = onBack,
                scrollBehavior = scrollBehavior,
                actions = {
                    UpdateOverflowMenu(
                        isChecking = uiState.isChecking,
                        hasUpdate = availableRelease != null,
                        onCheckAgain = onCheckNow,
                        onSkip = onSkipRelease,
                        onOpenGitHub = { onOpenGitHubReleases(availableRelease) },
                    )
                },
            )
        },
        bottomBar = {
            if (download?.isActive == true) {
                UpdateDownloadProgress(download, onCancelDownload)
            } else if (download?.stage == AppUpdateDownloadStage.READY) {
                UpdateBottomActionBar(
                    secondaryLabel = "Later",
                    onSecondary = onBack,
                    primaryLabel = "Install ${download.releaseTag}",
                    primaryIcon = Icons.Outlined.Verified,
                    onPrimary = { onInstallUpdate(download) },
                )
            } else if (!uiState.isChecking) {
                when (val res = uiState.result) {
                    is VedicUpdateCheckResult.UpdateAvailable -> {
                        val directDownload = appMetadata.canInstallGitHubUpdates && res.release.fdroidApk != null
                        UpdateBottomActionBar(
                            secondaryLabel = "Not now",
                            onSecondary = onBack,
                            primaryLabel = when {
                                !directDownload -> "Release page"
                                download?.stage == AppUpdateDownloadStage.FAILED -> "Retry download"
                                else -> "Download update"
                            },
                            primaryIcon = if (directDownload) Icons.Outlined.Download else Icons.AutoMirrored.Outlined.OpenInNew,
                            onPrimary = { onDownloadRelease(res.release) },
                        )
                    }
                    is VedicUpdateCheckResult.Error -> {
                        UpdateBottomActionBar(
                            secondaryLabel = "GitHub",
                            onSecondary = { onOpenGitHubReleases(null) },
                            primaryLabel = "Retry check",
                            primaryIcon = Icons.Outlined.Refresh,
                            onPrimary = onCheckNow,
                        )
                    }
                    else -> {
                        UpdateBottomActionBar(
                            secondaryLabel = "GitHub",
                            onSecondary = { onOpenGitHubReleases(null) },
                            primaryLabel = "Check again",
                            primaryIcon = Icons.Outlined.Refresh,
                            onPrimary = onCheckNow,
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            if (uiState.isChecking && uiState.result == null) {
                CheckingUpdateState(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .testTag("update_screen_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (download?.stage == AppUpdateDownloadStage.FAILED) {
                        item(key = "update_download_error") {
                            VedicSurfaceCard(containerColor = MaterialTheme.colorScheme.errorContainer) {
                                Text(
                                    download.error ?: "The downloaded update is unavailable. Download it again.",
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.testTag("update_download_error"),
                                )
                            }
                        }
                    }
                    uiState.statusMessage?.let { banner ->
                        item(key = "update_status_banner") {
                            VedicSurfaceCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = banner,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(onClick = onDismissStatus) {
                                        Text("OK")
                                    }
                                }
                            }
                        }
                    }

                    if (uiState.isChecking) {
                        item(key = "inline_checking_pill") {
                            VedicSurfaceCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                    )
                                    Text(
                                        text = "Checking GitHub Releases…",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }
                        }
                    }

                    when (val result = uiState.result) {
                        is VedicUpdateCheckResult.UpdateAvailable -> {
                            item(key = "release_header") {
                                ReleaseAvailableHeroHeader(
                                    release = result.release,
                                    installedVersion = installedVersion,
                                )
                            }

                            item(key = "update_install_notice") {
                                UpdateInstallNoticeCard(
                                    canDownload = appMetadata.canInstallGitHubUpdates && result.release.fdroidApk != null,
                                )
                            }

                            val notes = uiState.parsedNotes
                            if (notes != null && (notes.intro.isNotEmpty() || notes.sections.isNotEmpty())) {
                                releaseNotesItems(
                                    notes = notes,
                                    onOpenLink = onOpenNoteLink,
                                )
                            } else {
                                item(key = "empty_release_notes") {
                                    VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            text = "Release details are available on GitHub Releases.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        is VedicUpdateCheckResult.Error -> {
                            item(key = "update_error_card") {
                                UpdateErrorCard(
                                    message = result.message,
                                    onRetry = onCheckNow,
                                    onOpenGitHub = { onOpenGitHubReleases(null) },
                                )
                            }
                        }

                        is VedicUpdateCheckResult.UpToDate, null -> {
                            item(key = "up_to_date_hero") {
                                UpToDateHeroCard(
                                    installedVersion = installedVersion,
                                    versionCode = appMetadata.versionCode,
                                    lastCheckedEpochMs = uiState.preferences.lastCheckedEpochMs,
                                )
                            }
                        }
                    }

                    item(key = "update_preferences_header") {
                        VedicSettingsSectionHeader("Update preferences")
                    }

                    item(key = "update_preferences_group") {
                        VedicSettingsGroup {
                            VedicSettingsSwitchRow(
                                icon = Icons.Outlined.NotificationsActive,
                                title = "Automatic update checks",
                                subtitle = "Check GitHub Releases daily and on launch",
                                checked = uiState.preferences.autoCheckEnabled,
                                onCheckedChange = onToggleAutoCheck,
                                modifier = Modifier.testTag("update_auto_check_switch"),
                            )
                            VedicSettingsDivider()
                            VedicSettingsSwitchRow(
                                icon = Icons.Outlined.Science,
                                title = "Include pre-release builds",
                                subtitle = "Show alpha and beta releases from jmm1112/Vedic",
                                checked = uiState.preferences.includePreReleases,
                                onCheckedChange = onTogglePreReleases,
                                modifier = Modifier.testTag("update_prerelease_switch"),
                            )
                            if (!uiState.preferences.skippedVersionTag.isNullOrBlank()) {
                                VedicSettingsDivider()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 56.dp)
                                        .clickable(onClick = onClearSkippedVersion)
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                        .testTag("update_clear_skipped_row"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Skipped release: ${uiState.preferences.skippedVersionTag}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = "Tap to re-enable reminders for this version",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    TextButton(onClick = onClearSkippedVersion) {
                                        Text("Reset")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckingUpdateState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .padding(32.dp)
            .testTag("update_checking_indicator"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        CircularProgressIndicator()
        Text(
            text = "Checking GitHub Releases…",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = "Looking up the latest release for jmm1112/Vedic",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReleaseAvailableHeroHeader(
    release: VedicAppRelease,
    installedVersion: String,
) {
    val context = LocalContext.current
    val themeConfig = LocalVedicThemeConfig.current
    val formattedDate = remember(release.publishedAt) { formatPublishedDate(release.publishedAt) }
    val sizeText = remember(release.apkSizeBytes) {
        if (release.apkSizeBytes > 0L) Formatter.formatShortFileSize(context, release.apkSizeBytes) else ""
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp)
            .testTag("update_available_header"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.size(76.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                VedicDynamicAppLogo(
                    size = 52.dp,
                    appIcon = themeConfig.selectedAppIcon,
                    shape = RoundedCornerShape(16.dp),
                    contentDescription = "Vedic app logo",
                )
            }
        }

        Text(
            text = "Vedic v${release.versionName} is here",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReleaseFactPill(
                icon = Icons.Outlined.SyncAlt,
                label = "v$installedVersion → v${release.versionName}",
                highlighted = true,
            )
            if (sizeText.isNotBlank()) {
                ReleaseFactPill(
                    icon = Icons.Outlined.Download,
                    label = sizeText,
                )
            }
            if (formattedDate.isNotBlank()) {
                ReleaseFactPill(
                    icon = Icons.Outlined.CalendarToday,
                    label = formattedDate,
                )
            }
            if (release.isPreRelease) {
                ReleaseFactPill(
                    icon = Icons.Outlined.NewReleases,
                    label = "Pre-release",
                )
            }
        }
    }
}

@Composable
private fun ReleaseFactPill(
    icon: ImageVector,
    label: String,
    highlighted: Boolean = false,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        contentColor = if (highlighted) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
private fun UpdateInstallNoticeCard(canDownload: Boolean) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = if (canDownload) {
                    "Vedic downloads and verifies the update. Tap Install when it’s ready. Android may first ask you to allow installs from Vedic."
                } else {
                    "Open the GitHub release page for details and available downloads."
                },
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun UpdateDownloadProgress(download: AppUpdateDownload, onCancel: () -> Unit) {
    val context = LocalContext.current
    val downloading = download.stage == AppUpdateDownloadStage.DOWNLOADING
    val knownSize = downloading && download.totalBytes > 0
    val fraction = if (knownSize) {
        (download.receivedBytes.toDouble() / download.totalBytes).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val animatedProgress = animateFloatAsState(fraction, label = "updateDownloadProgress")
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(
            modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        when (download.stage) {
                            AppUpdateDownloadStage.WAITING -> "Waiting for the update download"
                            AppUpdateDownloadStage.VERIFYING -> "Verifying ${download.releaseTag}"
                            else -> "Downloading ${download.releaseTag}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                    )
                    if (downloading) {
                        val received = Formatter.formatShortFileSize(context, download.receivedBytes)
                        val detail = if (knownSize) {
                            val total = Formatter.formatShortFileSize(context, download.totalBytes)
                            "$received of $total · ${(fraction * 100).toInt()}%"
                        } else {
                            "$received downloaded"
                        }
                        Text(detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
                TextButton(onClick = onCancel) { Text("Cancel") }
            }
            val indicator = Modifier.fillMaxWidth().testTag("update_download_progress")
            if (knownSize) {
                LinearProgressIndicator(progress = { animatedProgress.value.coerceIn(0f, 1f) }, modifier = indicator)
            } else {
                LinearProgressIndicator(modifier = indicator)
            }
        }
    }
}

@Composable
private fun UpToDateHeroCard(
    installedVersion: String,
    versionCode: Long,
    lastCheckedEpochMs: Long,
) {
    val themeConfig = LocalVedicThemeConfig.current
    val glassPalette = LocalVedicGlassPalette.current
    val primaryInk = glassPalette?.cardContent ?: MaterialTheme.colorScheme.onSurface
    val secondaryInk = glassPalette?.cardSecondaryContent ?: MaterialTheme.colorScheme.onSurfaceVariant
    val lastCheckedLabel = remember(lastCheckedEpochMs) { formatLastChecked(lastCheckedEpochMs) }

    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_up_to_date_card"),
        shape = RoundedCornerShape(24.dp),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.size(80.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        VedicDynamicAppLogo(
                            size = 56.dp,
                            appIcon = themeConfig.selectedAppIcon,
                            shape = RoundedCornerShape(16.dp),
                            contentDescription = "Vedic app logo",
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(26.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Verified,
                            contentDescription = "Up to date",
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Text(
                text = "Vedic is up to date",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
                color = primaryInk,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Version $installedVersion (build $versionCode)",
                style = MaterialTheme.typography.bodyMedium,
                color = secondaryInk,
                textAlign = TextAlign.Center,
            )
            if (lastCheckedLabel.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Text(
                        text = "Last checked: $lastCheckedLabel",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateErrorCard(
    message: String,
    onRetry: () -> Unit,
    onOpenGitHub: () -> Unit,
) {
    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("update_error_card"),
        shape = RoundedCornerShape(22.dp),
        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
        contentPadding = PaddingValues(20.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(34.dp),
            )
            Text(
                text = "Couldn't check for updates",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                OutlinedButton(onClick = onOpenGitHub) {
                    Text("Open GitHub")
                }
                Button(onClick = onRetry) {
                    Text("Try again")
                }
            }
        }
    }
}

private fun LazyListScope.releaseNotesItems(
    notes: ReleaseNotes,
    onOpenLink: (String) -> Unit,
) {
    if (notes.intro.isNotEmpty()) {
        item(key = "notes_intro") {
            VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    notes.intro.forEach { line ->
                        NoteRichText(noteText = line, onOpenLink = onOpenLink)
                    }
                }
            }
        }
    }

    notes.sections.forEachIndexed { sectionIndex, section ->
        item(key = "notes_section_header_${sectionIndex}_${section.title}") {
            VedicSettingsSectionHeader(section.title)
        }
        item(key = "notes_section_body_${sectionIndex}_${section.title}") {
            ReleaseNotesSectionCard(
                section = section,
                onOpenLink = onOpenLink,
            )
        }
    }
}

@Composable
private fun ReleaseNotesSectionCard(
    section: NoteSection,
    onOpenLink: (String) -> Unit,
) {
    val dotColor = when (section.title.lowercase(Locale.ROOT)) {
        "new" -> MaterialTheme.colorScheme.primary
        "fixed" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }

    VedicSettingsGroup {
        section.items.forEachIndexed { idx, item ->
            if (idx > 0) VedicSettingsDivider(startIndent = false)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 7.dp)
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
                NoteRichText(
                    noteText = item,
                    onOpenLink = onOpenLink,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun NoteRichText(
    noteText: NoteText,
    onOpenLink: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val glassPalette = LocalVedicGlassPalette.current
    val primaryInk = glassPalette?.cardContent ?: MaterialTheme.colorScheme.onSurface
    val linkColor = MaterialTheme.colorScheme.primary

    val annotated = remember(noteText, linkColor) {
        buildAnnotatedString {
            noteText.spans.forEach { span ->
                when (span) {
                    is NoteSpan.Plain -> append(span.text)
                    is NoteSpan.Strong -> {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append(span.text)
                        }
                    }
                    is NoteSpan.Link -> {
                        withLink(
                            LinkAnnotation.Clickable(
                                tag = span.url,
                                styles = TextLinkStyles(
                                    style = SpanStyle(
                                        color = linkColor,
                                        fontWeight = FontWeight.Medium,
                                        textDecoration = TextDecoration.Underline,
                                    ),
                                ),
                                linkInteractionListener = { onOpenLink(span.url) },
                            ),
                        ) {
                            append(span.text)
                        }
                    }
                }
            }
        }
    }

    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium,
        color = primaryInk,
        modifier = modifier,
    )
}

@Composable
private fun UpdateBottomActionBar(
    secondaryLabel: String,
    onSecondary: () -> Unit,
    primaryLabel: String,
    primaryIcon: ImageVector,
    onPrimary: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 3.dp,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = onSecondary,
                    shape = CircleShape,
                    modifier = Modifier
                        .height(50.dp)
                        .testTag("update_secondary_action_button"),
                ) {
                    Text(
                        text = secondaryLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Button(
                    onClick = onPrimary,
                    shape = CircleShape,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("update_primary_action_button"),
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                ) {
                    Icon(
                        imageVector = primaryIcon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun UpdateOverflowMenu(
    isChecking: Boolean,
    hasUpdate: Boolean,
    onCheckAgain: () -> Unit,
    onSkip: () -> Unit,
    onOpenGitHub: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(
            onClick = { expanded = true },
            modifier = Modifier.testTag("update_overflow_menu_button"),
        ) {
            Icon(
                imageVector = Icons.Outlined.MoreVert,
                contentDescription = "More update options",
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            DropdownMenuItem(
                text = { Text("Check again") },
                leadingIcon = { Icon(Icons.Outlined.Refresh, contentDescription = null) },
                enabled = !isChecking,
                onClick = {
                    expanded = false
                    onCheckAgain()
                },
            )
            if (hasUpdate) {
                DropdownMenuItem(
                    text = { Text("Skip this version") },
                    leadingIcon = { Icon(Icons.Outlined.NotificationsOff, contentDescription = null) },
                    onClick = {
                        expanded = false
                        onSkip()
                    },
                )
            }
            DropdownMenuItem(
                text = { Text("Open in GitHub") },
                leadingIcon = { Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null) },
                onClick = {
                    expanded = false
                    onOpenGitHub()
                },
            )
        }
    }
}

private fun formatPublishedDate(isoTimestamp: String): String {
    if (isoTimestamp.isBlank()) return ""
    return runCatching {
        val instant = Instant.parse(isoTimestamp)
        val formatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())
        instant.atZone(ZoneId.systemDefault()).format(formatter)
    }.getOrDefault(isoTimestamp.substringBefore("T"))
}

private fun formatLastChecked(epochMs: Long): String {
    if (epochMs <= 0L) return ""
    return runCatching {
        val formatter = DateTimeFormatter.ofPattern("d MMM, h:mm a", Locale.getDefault())
        Instant.ofEpochMilli(epochMs).atZone(ZoneId.systemDefault()).format(formatter)
    }.getOrDefault("")
}
