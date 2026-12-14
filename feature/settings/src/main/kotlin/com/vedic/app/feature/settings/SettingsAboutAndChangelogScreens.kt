package com.vedic.app.feature.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SystemUpdate
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.vedic.app.core.designsystem.LocalVedicGlassPalette
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.network.update.VedicUpdateCheckResult
import com.vedic.app.core.ui.VedicDynamicAppLogo
import com.vedic.app.core.ui.VedicSettingsDivider
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSurfaceCard

private const val VEDIC_WEBSITE_URL = "https://vedicc.netlify.app/"
private const val VEDIC_GITHUB_URL = "https://github.com/jmm1112/Vedic"
private const val VEDIC_RELEASES_URL = "https://github.com/jmm1112/Vedic/releases"
private const val VEDIC_CREATOR_URL = "https://github.com/jmm1112"
private const val VEDIC_CREATOR_AVATAR_URL = "https://github.com/jmm1112.png?size=144"

/**
 * Clean, JM-Tube-inspired About Vedic screen featuring:
 * - Centered dynamic app logo that updates live with the user's selected launcher icon
 * - Creator & developer card linking to https://github.com/jmm1112
 * - App section with dedicated full-screen Changelog
 * - Contact section (Website + GitHub repository)
 * - Legal section (Licence screen housing Open-source licences at top, app notice & data source credits)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAboutRouteScreen(
    appMetadata: SettingsAppMetadata,
    onBack: () -> Unit,
    onOpenChangelog: () -> Unit,
    onOpenLicences: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenUpdater: () -> Unit = {},
    updateUiState: AppUpdateUiState = AppUpdateUiState(),
) {
    val uriHandler = LocalUriHandler.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val themeConfig = LocalVedicThemeConfig.current
    val openUrl: (String) -> Unit = { url ->
        if (url.isNotBlank()) {
            runCatching { uriHandler.openUri(url) }
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "About Vedic",
                onBack = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "about_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp)
                        .testTag("about_vedic_header"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    VedicDynamicAppLogo(
                        size = 76.dp,
                        appIcon = themeConfig.selectedAppIcon,
                        shape = RoundedCornerShape(22.dp),
                        contentDescription = "Vedic app logo",
                        modifier = Modifier.testTag("about_dynamic_app_logo"),
                    )
                    Text(
                        text = "Vedic",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "v${appMetadata.versionName} (${appMetadata.versionCode})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "about_creator") {
                VedicSettingsGroup {
                    AboutCreatorRow(
                        onClick = { openUrl(VEDIC_CREATOR_URL) },
                    )
                }
            }

            item(key = "about_app_header") {
                VedicSettingsSectionHeader("App")
            }

            item(key = "about_app_group") {
                val updateSubtitle = when {
                    updateUiState.isChecking -> "Checking GitHub Releases…"
                    updateUiState.result is VedicUpdateCheckResult.UpdateAvailable ->
                        "Update available: v${updateUiState.result.release.versionName}"
                    updateUiState.result is VedicUpdateCheckResult.UpToDate ->
                        "Up to date · Tap to check again"
                    updateUiState.result is VedicUpdateCheckResult.Error ->
                        "Last check failed · Tap to retry"
                    else -> "Check GitHub Releases for new versions"
                }
                val hasAvailableUpdate = updateUiState.result is VedicUpdateCheckResult.UpdateAvailable
                VedicSettingsGroup {
                    AboutActionRow(
                        icon = Icons.Outlined.SystemUpdate,
                        title = "Check for updates",
                        subtitle = updateSubtitle,
                        badgeLabel = if (hasAvailableUpdate) "New" else null,
                        onClick = onOpenUpdater,
                        modifier = Modifier.testTag("about_check_updates_row"),
                    )
                    VedicSettingsDivider()
                    AboutActionRow(
                        icon = Icons.Outlined.History,
                        title = "Changelog",
                        subtitle = "See what's new in v${appMetadata.versionName}",
                        onClick = onOpenChangelog,
                        modifier = Modifier.testTag("about_changelog_row"),
                    )
                }
            }

            item(key = "about_contact_header") {
                VedicSettingsSectionHeader("Contact")
            }

            item(key = "about_contact_group") {
                VedicSettingsGroup {
                    AboutActionRow(
                        icon = Icons.Outlined.Public,
                        title = "Website",
                        subtitle = VEDIC_WEBSITE_URL,
                        onClick = { openUrl(VEDIC_WEBSITE_URL) },
                        modifier = Modifier.testTag("about_website_row"),
                    )
                    VedicSettingsDivider()
                    AboutActionRow(
                        icon = GitHubBrandIcon,
                        title = "GitHub",
                        subtitle = "jmm1112/Vedic",
                        onClick = { openUrl(VEDIC_GITHUB_URL) },
                        modifier = Modifier.testTag("about_github_row"),
                    )
                }
            }

            item(key = "about_legal_header") {
                VedicSettingsSectionHeader("Legal")
            }

            item(key = "about_legal_group") {
                VedicSettingsGroup {
                    AboutActionRow(
                        icon = Icons.Outlined.Description,
                        title = "Licence",
                        subtitle = "Open-source licences, app licence & data source credits",
                        onClick = onOpenLicences,
                        modifier = Modifier.testTag("about_licence_row"),
                    )
                }
            }

            item(key = "about_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@Composable
private fun AboutCreatorRow(
    onClick: () -> Unit,
) {
    val glassPalette = LocalVedicGlassPalette.current
    val primaryInk = glassPalette?.cardContent ?: MaterialTheme.colorScheme.onSurface
    val secondaryInk = glassPalette?.cardSecondaryContent ?: MaterialTheme.colorScheme.onSurfaceVariant
    var avatarLoaded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 76.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("about_creator_row"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
            contentAlignment = Alignment.Center,
        ) {
            if (!avatarLoaded) {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
            AsyncImage(
                model = VEDIC_CREATOR_AVATAR_URL,
                contentDescription = "Jagamohan Mahapatra avatar",
                contentScale = ContentScale.Crop,
                onSuccess = { avatarLoaded = true },
                modifier = Modifier.matchParentSize(),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = "Creator",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Jagamohan Mahapatra",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = primaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Creator and developer of Vedic",
                style = MaterialTheme.typography.bodySmall,
                color = secondaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Icon(
            imageVector = GitHubBrandIcon,
            contentDescription = "Open GitHub profile",
            tint = secondaryInk,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun AboutActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeLabel: String? = null,
) {
    val glassPalette = LocalVedicGlassPalette.current
    val primaryInk = glassPalette?.cardContent ?: MaterialTheme.colorScheme.onSurface
    val secondaryInk = glassPalette?.cardSecondaryContent ?: MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(21.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = primaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = secondaryInk,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!badgeLabel.isNullOrBlank()) {
            ChangelogBadge(label = badgeLabel, highlighted = true)
        }
    }
}

@Immutable
private data class VedicChangelogSection(
    val title: String,
    val items: List<String>,
)

@Immutable
private data class VedicChangelogRelease(
    val version: String,
    val dateLabel: String,
    val preRelease: Boolean = false,
    val badgeLabel: String? = null,
    val sections: List<VedicChangelogSection>,
)

/**
 * Dedicated full-screen Changelog page (navigated as a separate screen rather than a modal sheet)
 * displaying expandable release cards styled cleanly with Vedic's design engine.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsChangelogScreen(
    appMetadata: SettingsAppMetadata,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uriHandler = LocalUriHandler.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val releases = remember { VEDIC_CHANGELOG_RELEASES }
    var expandedVersions by rememberSaveable {
        mutableStateOf(setOf(releases.firstOrNull()?.version.orEmpty()))
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            VedicSettingsTopAppBar(
                title = "Changelog",
                subtitle = "Release history · v${appMetadata.versionName}",
                onBack = onBack,
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("changelog_screen_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(releases, key = { _, rel -> rel.version }) { index, release ->
                val isInstalled = release.version.equals(appMetadata.versionName, ignoreCase = true)
                val isExpanded = release.version in expandedVersions
                ChangelogReleaseCard(
                    release = release,
                    installed = isInstalled,
                    expanded = isExpanded,
                    onToggle = {
                        expandedVersions = if (isExpanded) {
                            expandedVersions - release.version
                        } else {
                            expandedVersions + release.version
                        }
                    },
                    modifier = Modifier.testTag("changelog_release_card_$index"),
                )
            }

            item(key = "changelog_github_releases") {
                FilledTonalButton(
                    onClick = { runCatching { uriHandler.openUri(VEDIC_RELEASES_URL) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .testTag("changelog_all_releases_button"),
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding,
                ) {
                    Icon(
                        imageVector = GitHubBrandIcon,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text("All releases on GitHub")
                }
            }

            item(key = "changelog_spacer") {
                Spacer(Modifier.navigationBarsPadding().height(8.dp))
            }
        }
    }
}

@Composable
private fun ChangelogReleaseCard(
    release: VedicChangelogRelease,
    installed: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val glassPalette = LocalVedicGlassPalette.current
    val primaryInk = glassPalette?.cardContent ?: MaterialTheme.colorScheme.onSurface
    val secondaryInk = glassPalette?.cardSecondaryContent ?: MaterialTheme.colorScheme.onSurfaceVariant
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "changelogChevron",
    )

    VedicSurfaceCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        contentPadding = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 64.dp)
                    .clickable(role = Role.Button, onClick = onToggle)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "Version ${release.version}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = primaryInk,
                    )
                    Text(
                        text = release.dateLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryInk,
                    )
                }
                if (installed) {
                    ChangelogBadge(label = "Installed", highlighted = true)
                }
                if (!release.badgeLabel.isNullOrBlank()) {
                    ChangelogBadge(label = release.badgeLabel, highlighted = false)
                } else if (release.preRelease) {
                    ChangelogBadge(label = "Pre-release", highlighted = false)
                }
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Hide changes" else "Show changes",
                    tint = secondaryInk,
                    modifier = Modifier.graphicsLayer { rotationZ = chevronRotation },
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    VedicSettingsDivider(startIndent = false)
                    release.sections.forEach { section ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = section.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            section.items.forEach { line ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 7.dp)
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(secondaryInk),
                                    )
                                    Text(
                                        text = line,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = primaryInk,
                                    )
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
private fun ChangelogBadge(
    label: String,
    highlighted: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (highlighted) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        },
        contentColor = if (highlighted) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        )
    }
}

/** Crisp GitHub octocat brand mark vector (24x24). */
private val GitHubBrandIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "GitHub",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(12f, 0.297f)
            curveTo(5.37f, 0.297f, 0f, 5.67f, 0f, 12.297f)
            curveToRelative(0f, 5.303f, 3.438f, 9.8f, 8.205f, 11.385f)
            curveToRelative(0.6f, 0.113f, 0.82f, -0.258f, 0.82f, -0.577f)
            curveToRelative(0f, -0.285f, -0.01f, -1.04f, -0.015f, -2.04f)
            curveToRelative(-3.338f, 0.724f, -4.042f, -1.61f, -4.042f, -1.61f)
            curveTo(4.422f, 18.07f, 3.633f, 17.7f, 3.633f, 17.7f)
            curveToRelative(-1.087f, -0.744f, 0.084f, -0.729f, 0.084f, -0.729f)
            curveToRelative(1.205f, 0.084f, 1.838f, 1.236f, 1.838f, 1.236f)
            curveToRelative(1.07f, 1.835f, 2.809f, 1.305f, 3.495f, 0.998f)
            curveToRelative(0.108f, -0.776f, 0.417f, -1.305f, 0.76f, -1.605f)
            curveToRelative(-2.665f, -0.3f, -5.466f, -1.332f, -5.466f, -5.93f)
            curveToRelative(0f, -1.31f, 0.465f, -2.38f, 1.235f, -3.22f)
            curveToRelative(-0.135f, -0.303f, -0.54f, -1.523f, 0.105f, -3.176f)
            curveToRelative(0f, 0f, 1.005f, -0.322f, 3.3f, 1.23f)
            curveToRelative(0.96f, -0.267f, 1.98f, -0.399f, 3f, -0.405f)
            curveToRelative(1.02f, 0.006f, 2.04f, 0.138f, 3f, 0.405f)
            curveToRelative(2.28f, -1.552f, 3.285f, -1.23f, 3.285f, -1.23f)
            curveToRelative(0.645f, 1.653f, 0.24f, 2.873f, 0.12f, 3.176f)
            curveToRelative(0.765f, 0.84f, 1.23f, 1.91f, 1.23f, 3.22f)
            curveToRelative(0f, 4.61f, -2.805f, 5.625f, -5.475f, 5.92f)
            curveToRelative(0.42f, 0.36f, 0.81f, 1.096f, 0.81f, 2.22f)
            curveToRelative(0f, 1.606f, -0.015f, 2.896f, -0.015f, 3.286f)
            curveToRelative(0f, 0.315f, 0.21f, 0.69f, 0.825f, 0.57f)
            curveTo(20.565f, 22.092f, 24f, 17.592f, 24f, 12.297f)
            curveToRelative(0f, -6.627f, -5.373f, -12f, -12f, -12f)
            close()
        }
    }.build()
}

private val VEDIC_CHANGELOG_RELEASES: List<VedicChangelogRelease> = listOf(
    VedicChangelogRelease(
        version = "0.0.5",
        dateLabel = "December 14, 2026 · v0.0.5 Release",
        badgeLabel = "Latest",
        sections = listOf(
            VedicChangelogSection(
                title = "Startup",
                items = listOf(
                    "Vedic opens with one continuous Android splash screen. The Vedic emblem and compact orbit animate on Android 12 and newer before the splash fades into the app.",
                    "Android 8–11 use a static version of the same emblem during startup.",
                ),
            ),
            VedicChangelogSection(
                title = "Vedic Browser",
                items = listOf(
                    "Choose what to clear now and what to clear when you leave in Browser Settings → Privacy → Clear browsing data.",
                    "Clearing browsing history on exit also removes open tabs and their previews.",
                    "Downloads automatically retry after a connection reset or refusal.",
                ),
            ),
        ),
    ),
    VedicChangelogRelease(
        version = "0.0.4",
        dateLabel = "December 13, 2026 · v0.0.4 Release",
        sections = listOf(
            VedicChangelogSection(
                title = "Vedic Browser",
                items = listOf(
                    "Browser errors, notifications, settings, and exports now use the Vedic Browser name.",
                    "Pause keeps the background media card available. Play resumes playback, and Back and Forward jump 10 seconds.",
                    "Start-page wallpapers update as soon as you choose, replace, or remove an image.",
                ),
            ),
            VedicChangelogSection(
                title = "Notes",
                items = listOf(
                    "AI formatting opens in a rendered note view. Note cards show formatted excerpts, and the Edit button opens the Markdown editor.",
                ),
            ),
        ),
    ),
    VedicChangelogRelease(
        version = "0.0.3",
        dateLabel = "December 12, 2026 · v0.0.3 Release",
        sections = listOf(
            VedicChangelogSection(
                title = "Vedic Browser Rendering Fixes & Eddy 0.6.45-beta",
                items = listOf(
                    "Eliminated pure-white (#FFFFFF) bleed bands above and below browser content and fixed temporary blank white screens with missing toolbars during slow loads across Light, Dark, and AMOLED Dark modes.",
                    "Introduced explicit per-tab loading lifecycle stages, clipped WebView surfaces, elevated toolbar z-ordering, main-thread non-blocking content-blocker startup, and Activity WebView resume recovery without forcibly darkening websites.",
                    "Start-page wallpapers now apply immediately after choosing, replacing, or removing an image in Browser Settings.",
                    "Merged upstream Eddy Browser 0.6.45-beta (Apache-2.0): faster startup filter loading, multi-copy bookmark removal chooser, hardened private-session & redirected downloads, same-mode tab closing, and preserved Top toolbar + scroll-padding crash guard.",
                ),
            ),
            VedicChangelogSection(
                title = "In-App F-Droid Updater",
                items = listOf(
                    "F-Droid release builds can download, verify, cancel, retry, and hand off official Vedic APK updates directly from Settings → About Vedic → App Update.",
                ),
            ),
        ),
    ),
    VedicChangelogRelease(
        version = "0.0.2",
        dateLabel = "December 11, 2026 · v0.0.2 Release",
        preRelease = false,
        badgeLabel = null,
        sections = listOf(
            VedicChangelogSection(
                title = "Vedic Browser (Powered by Eddy) & Inline AI",
                items = listOf(
                    "Integrated native Eddy Browser (0.6.44-beta, Apache-2.0) as Vedic Browser (:feature:research-browser) with its bottom navigation bar tab now enabled by default, dynamic app logo sync, Picture-in-Picture support, ad/tracker/cookie filtering, biometric Saved Passwords, and centralized Settings → Browser Settings.",
                    "Added a Cross-check with Scriptures (Reader) toggle in inline Browser AI so users can switch cleanly between scripture-verified citations and pure webpage-only summarization or Q&A.",
                ),
            ),
            VedicChangelogSection(
                title = "Free Keyless Cloud AI & Corpus Restoration",
                items = listOf(
                    "Added zero-key cloud AI support with Pollinations AI (openai-fast) as the default out-of-the-box assistant alongside LLM7.io Gateway, AI Horde volunteer grid, and Custom Free Gateways — keeping BYOK keys, Ollama, LiteRT-LM, Local-Only mode, and explicit cloud consent intact.",
                    "Upgraded to v0.0.2 (versionCode 2), restored vedic APK naming and fdroid/playstore flavors, and restored all 701 MIT Hindi Bhagavad Gita translations inside the pre-populated SQLite corpus.",
                ),
            ),
        ),
    ),
    VedicChangelogRelease(
        version = "0.0.1",
        dateLabel = "December 9, 2026 · 1st Release APK",
        preRelease = false,
        badgeLabel = "1st Release",
        sections = listOf(
            VedicChangelogSection(
                title = "Scripture Corpus & Multilingual Reading",
                items = listOf(
                    "First signed public release APK delivering 41 bundled offline scriptures (143,997 passages) alongside the pre-populated 701-verse Bhagavad Gita database with 1,402 PD English translations, 701 MIT Hindi translations, and 13 classical commentators.",
                    "13-mode Immersive Reader with customizable typography, 6 paper tones, full untruncated chapter names across all 41 scriptures (incl. Devanagari Hindi titles), unique bundled sacred artworks, and bidirectional 11-script Indic transliteration (including Odia ↔ Devanagari).",
                    "Universal 3-tier Word Meaning across all 41 scriptures combining bundled glosses, bilingual English & 984-term Hindi offline Sanskrit/Vedic/Odia/Awadhi lexicon & sandhi decomposition, and locally cached user-AI word meanings.",
                    "First-class Odia, Hindi, and English UI localisation, verified offline Hindi editions across Bhagavad Gita (701), Hanuman Chalisa (43), and Chanakya Niti (276), plus dynamic Language & Script Coverage matrices.",
                ),
            ),
            VedicChangelogSection(
                title = "Sanskrit Academy, Notes Vault & Vedic AI",
                items = listOf(
                    "2-column Sanskrit Learning Academy with guided lessons, 48-letter Varṇamālā, Sandhi & grammar tables, SM-2 spaced-repetition flashcards, quizzes, structured reading plans, and inline AI Sanskrit Guru.",
                    "Google Keep-style Vedic Notes Knowledge Hub with 10 adaptive colours, gallery & camera image attachments, advanced category filters, expandable speed-dial FAB, [[WikiLinks]], knowledge graph, inline AI Formatter, and AES-256-GCM encrypted backups.",
                    "100% user-configured Vedic AI & CitationValidator supporting BYOK cloud providers (NVIDIA NIM at integrate.api.nvidia.com/v1, Gemini, OpenAI, Anthropic, Groq, OpenRouter), local LAN Ollama/llama.cpp, on-device LiteRT-LM, Gemini/ChatGPT-style inline prompt editing & regeneration, multimodal attachments, and live web search.",
                    "Full Vedic Research Browser (optional top-level tab toggle in Settings → Design & Navigation) featuring inline Vedic AI page analysis, exact vector Search Engine icons (Google AI Mode, DuckDuckGo, Google, Startpage, Brave, Wikipedia, Qwant) & custom engines, Clean/Minimal/Research Hub home layouts, '+' tab creation with swipe-to-close + 5s Undo, Chrome-style Incognito Lock (Fingerprint/Face/PIN or custom passcode auto-prompting on entry), OkHttp Download Manager with built-in Photo, Video, PDF, Word, Excel & Text Viewers, granular history cleanup, and Web Rendering & AMOLED Dark (Beta).",
                    "User-initiated GitHub Releases In-App Updater with semantic version checks, categorized release notes, direct LICENCE.md provenance audit link, and Play-compliant browser download handoff.",
                ),
            ),
            VedicChangelogSection(
                title = "Design, Architecture & Verification",
                items = listOf(
                    "Default Aether Prism liquid-glass visual system, scroll-hidden Modern Floating Pill navigation bar, and default Minimal Vedic (#AC4A12) color palette paired with Vedic Silk (M3E) and Himalayan Mist (frosted glass), 13 WCAG-AA palettes, AMOLED Dark mode, Odia sacred geometry backgrounds, and 10 adaptive launcher icons.",
                    "Dedicated full-screen About Vedic, Licences & Provenance, Changelog, App Update, Media3/TTS audio player, and Glance home widgets.",
                    "Signed 16 KB page-aligned FOSS production build (vedic-fdroid-release.apk) with zero tracking or proprietary GMS/Firebase blobs.",
                ),
            ),
        ),
    ),
)
