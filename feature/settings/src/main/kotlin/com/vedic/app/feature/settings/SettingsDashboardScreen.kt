package com.vedic.app.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.ColorLens
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.VedicPalettes
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.ui.VedicDynamicAppLogo
import com.vedic.app.core.ui.VedicSettingsDivider
import com.vedic.app.core.ui.VedicSettingsGroup
import com.vedic.app.core.ui.VedicSettingsNavigationRow
import com.vedic.app.core.ui.VedicSettingsSectionHeader
import com.vedic.app.core.ui.VedicSettingsTopAppBar
import com.vedic.app.core.ui.VedicSurfaceCard

@Composable
fun SettingsDashboardRouteScreen(
    appMetadata: SettingsAppMetadata = SettingsAppMetadata(),
    onBack: () -> Unit,
    onOpenCategory: (SettingsCategory) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsDashboardScreen(
        uiState = uiState,
        appMetadata = appMetadata,
        onBack = onBack,
        onOpenCategory = onOpenCategory,
        onDismissBanner = viewModel::dismissBanner,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDashboardScreen(
    uiState: SettingsUiState,
    appMetadata: SettingsAppMetadata = SettingsAppMetadata(),
    onBack: () -> Unit,
    onOpenCategory: (SettingsCategory) -> Unit,
    onDismissBanner: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var searchActive by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val searchResults = remember(searchQuery) {
        SettingsSearchIndex.filterEntries(searchQuery)
    }

    val isDark = uiState.themeConfig.isDarkEffective(isSystemInDarkTheme())
    val isAmoled = uiState.themeConfig.isAmoledEffective(isSystemInDarkTheme())
    val activePaletteScheme = if (uiState.themeConfig.themePreset == ThemePreset.MATERIAL_YOU) {
        MaterialTheme.colorScheme
    } else {
        remember(
            uiState.themeConfig.themePreset,
            uiState.themeConfig.customSeedArgb,
            isDark,
            isAmoled,
        ) {
            VedicPalettes.schemeForPreset(
                preset = uiState.themeConfig.themePreset,
                isDark = isDark,
                customSeedArgb = uiState.themeConfig.customSeedArgb,
                isAmoled = isAmoled,
            )
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            if (searchActive) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f),
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                searchActive = false
                                searchQuery = ""
                            },
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close search")
                        }
                    },
                    title = {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search settings…") },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    actions = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                )
            } else {
                VedicSettingsTopAppBar(
                    title = "Settings",
                    onBack = onBack,
                    scrollBehavior = scrollBehavior,
                    actions = {
                        IconButton(onClick = { searchActive = true }) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search settings")
                        }
                    },
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            uiState.statusBanner?.let { banner ->
                item(key = "status_banner") {
                    VedicSurfaceCard(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = banner,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            TextButton(onClick = onDismissBanner) {
                                Text("OK")
                            }
                        }
                    }
                }
            }

            if (searchActive && searchQuery.isNotBlank()) {
                if (searchResults.isEmpty()) {
                    item(key = "no_search_results") {
                        VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No matching settings found for \"$searchQuery\".",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                } else {
                    item(key = "search_results_group") {
                        VedicSettingsGroup {
                            searchResults.forEachIndexed { index, entry ->
                                if (index > 0) VedicSettingsDivider()
                                VedicSettingsNavigationRow(
                                    icon = entry.category.icon(),
                                    title = entry.title,
                                    subtitle = "${entry.category.title} · ${entry.subtitle}",
                                    onClick = { onOpenCategory(entry.category) },
                                )
                            }
                        }
                    }
                }
            } else {
                SettingsGroupSection.entries.forEach { group ->
                    val categoriesInGroup = SettingsCategory.entries.filter { it.group == group }
                    item(key = "header_${group.name}") {
                        VedicSettingsSectionHeader(title = group.title)
                    }
                    item(key = "group_${group.name}") {
                        VedicSettingsGroup {
                            categoriesInGroup.forEachIndexed { index, category ->
                                if (index > 0) VedicSettingsDivider()
                                val badgeContent: (@Composable () -> Unit)? = when (category) {
                                    SettingsCategory.APPEARANCE -> {
                                        {
                                            PaletteMiniatureBadge(
                                                primary = activePaletteScheme.primary,
                                                secondary = activePaletteScheme.secondary,
                                                tertiary = activePaletteScheme.tertiary,
                                            )
                                        }
                                    }
                                    SettingsCategory.APP_ICON -> {
                                        {
                                            VedicDynamicAppLogo(
                                                size = 40.dp,
                                                appIcon = uiState.themeConfig.selectedAppIcon,
                                                shape = RoundedCornerShape(12.dp),
                                                contentDescription = uiState.themeConfig.selectedAppIcon.displayName,
                                            )
                                        }
                                    }
                                    else -> null
                                }
                                VedicSettingsNavigationRow(
                                    icon = category.icon(),
                                    title = category.title,
                                    subtitle = category.description,
                                    summaryValue = category.summaryFor(uiState, appMetadata),
                                    leadingBadgeContent = badgeContent,
                                    onClick = { onOpenCategory(category) },
                                )
                            }
                        }
                    }
                }

                item(key = "footer_space") {
                    Spacer(Modifier.navigationBarsPadding().height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun PaletteMiniatureBadge(
    primary: Color,
    secondary: Color,
    tertiary: Color,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(primary.copy(alpha = 0.14f))
            .border(1.dp, primary.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Box(modifier = Modifier.size(22.dp)) {
            Box(
                modifier = Modifier
                    .size(13.dp)
                    .align(Alignment.TopStart)
                    .clip(CircleShape)
                    .background(primary),
            )
            Box(
                modifier = Modifier
                    .size(11.dp)
                    .align(Alignment.BottomEnd)
                    .offset(x = 1.dp, y = 1.dp)
                    .clip(CircleShape)
                    .background(secondary)
                    .border(1.dp, MaterialTheme.colorScheme.surface, CircleShape),
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .align(Alignment.BottomStart)
                    .clip(CircleShape)
                    .background(tertiary),
            )
        }
    }
}

internal fun SettingsCategory.icon(): ImageVector = when (this) {
    SettingsCategory.APPEARANCE -> Icons.Outlined.ColorLens
    SettingsCategory.DESIGN_NAVIGATION -> Icons.Outlined.Style
    SettingsCategory.READING_PREFERENCES -> Icons.AutoMirrored.Outlined.MenuBook
    SettingsCategory.LANGUAGE_SCRIPT -> Icons.Outlined.Translate
    SettingsCategory.VEDIC_AI -> Icons.Outlined.AutoAwesome
    SettingsCategory.APP_ICON -> Icons.Outlined.Apps
    SettingsCategory.NOTIFICATIONS_WIDGETS -> Icons.Outlined.NotificationsActive
    SettingsCategory.DOWNLOADS_STORAGE -> Icons.Outlined.CloudDownload
    SettingsCategory.PRIVACY_SECURITY -> Icons.Outlined.Security
    SettingsCategory.BACKUP_RESTORE -> Icons.Outlined.Backup
    SettingsCategory.ACCESSIBILITY -> Icons.Outlined.AccessibilityNew
    SettingsCategory.ABOUT_VEDIC -> Icons.Outlined.Info
    SettingsCategory.LICENCES_PROVENANCE -> Icons.Outlined.Gavel
}
