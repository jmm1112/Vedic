package com.vedic.app.feature.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.InputChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.designsystem.LocalVedicNavBarIsDocked
import com.vedic.app.core.model.ScriptureCategory
import com.vedic.app.core.model.hierarchyProfile
import com.vedic.app.core.ui.ScriptureArtworkThumbnail
import com.vedic.app.core.ui.VedicLoadingState
import com.vedic.app.core.ui.VedicSectionHeader
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.core.ui.VedicTopBarActions
import com.vedic.app.data.scripture.CorpusBootstrapState
import com.vedic.app.data.scripture.LibraryRoadmapCatalogItem
import com.vedic.app.data.scripture.PackCatalogEntry
import com.vedic.app.data.scripture.PackInstallState
import com.vedic.app.data.scripture.ScriptureDetailModel
import kotlin.math.roundToInt

/**
 * Scripture Library screen — permanent refined vertical list presentation with uniform
 * top-right Search + Settings header, responsive width constraints, category/favorite/sort
 * filtering, and clean offline pack management.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryRouteScreen(
    onOpenScriptureDetails: (String) -> Unit,
    onOpenReader: (String, String?) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var showFilterDropdown by remember { mutableStateOf(false) }
    val vpackImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importPackFromUri(uri)
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets.statusBars,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Scripture Library",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        val count = uiState.bundledScriptures.size
                        if (count > 0) {
                            Text(
                                text = "$count offline ${if (count == 1) "scripture" else "scriptures"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    VedicTopBarActions(
                        onOpenSearch = onOpenSearch,
                        onOpenSettings = onOpenSettings,
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.92f),
                ),
            )
        },
    ) { padding ->
        if (uiState.isLoading) {
            VedicLoadingState("Loading scripture catalog…", Modifier.padding(padding))
            return@Scaffold
        }

        val floatingBottomPadding = LocalVedicFloatingNavBottomPadding.current
        val isDockedNavBar = LocalVedicNavBarIsDocked.current
        val systemNavBarBottom = if (isDockedNavBar) {
            0.dp
        } else {
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
                    .testTag("library_scripture_list"),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = 6.dp,
                    end = 16.dp,
                    bottom = 20.dp + systemNavBarBottom + floatingBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val bootstrap = uiState.bootstrapState
                if (bootstrap is CorpusBootstrapState.Bootstrapping) {
                    item(key = "library_bootstrap_progress") {
                        VedicSurfaceCard(
                            modifier = Modifier.fillMaxWidth(),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Preloading bundled library (${bootstrap.completedPacks}/${bootstrap.totalPacks})…",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Installing ${bootstrap.currentTitle} for offline access.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                LinearProgressIndicator(
                                    progress = {
                                        if (bootstrap.totalPacks > 0) {
                                            (bootstrap.completedPacks.toFloat() / bootstrap.totalPacks.toFloat()).coerceIn(0f, 1f)
                                        } else {
                                            0f
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp)),
                                )
                            }
                        }
                    }
                }

                uiState.statusBanner?.let { banner ->
                    item(key = "pack_status_banner") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = banner,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = viewModel::dismissBanner) {
                                    Text("Dismiss")
                                }
                            }
                        }
                    }
                }

                item(key = "library_filter_search") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = viewModel::setSearchQuery,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("library_filter_input"),
                            placeholder = { Text("Search scriptures or traditions…") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            trailingIcon = if (uiState.searchQuery.isNotEmpty()) {
                                {
                                    IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                                    }
                                }
                            } else {
                                null
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(24.dp),
                        )

                        Box {
                            BadgedBox(
                                badge = {
                                    if (uiState.activeFilterCount > 0) {
                                        Badge {
                                            Text("${uiState.activeFilterCount}")
                                        }
                                    }
                                },
                            ) {
                                FilledTonalIconButton(
                                    onClick = { showFilterDropdown = true },
                                    modifier = Modifier
                                        .size(52.dp)
                                        .testTag("library_filter_popup_button"),
                                    colors = if (uiState.activeFilterCount > 0) {
                                        IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                        )
                                    } else {
                                        IconButtonDefaults.filledTonalIconButtonColors()
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Tune,
                                        contentDescription = "Filter and sort scriptures",
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showFilterDropdown,
                                onDismissRequest = { showFilterDropdown = false },
                                modifier = Modifier
                                    .widthIn(min = 250.dp, max = 300.dp)
                                    .testTag("library_filter_dropdown_menu"),
                            ) {
                                // Header row with Reset button
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Filter & Sort",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    if (uiState.activeFilterCount > 0) {
                                        TextButton(
                                            onClick = {
                                                viewModel.resetFilters()
                                                showFilterDropdown = false
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Text("Reset all", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }

                                // Section 1: Sort By (Single-Choice)
                                Text(
                                    text = "SORT BY",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                                LibrarySortOrder.entries.forEach { order ->
                                    val selected = uiState.sortOrder == order
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = order.label,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Outlined.Sort,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp),
                                                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        },
                                        trailingIcon = if (selected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "Selected",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        } else {
                                            null
                                        },
                                        onClick = {
                                            viewModel.selectSortOrder(order)
                                            showFilterDropdown = false
                                        },
                                    )
                                }

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                // Section 2: Collection (Favorites Toggle)
                                Text(
                                    text = "COLLECTION",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "Favorites Only",
                                            fontWeight = if (uiState.favoritesOnly) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (uiState.favoritesOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = if (uiState.favoritesOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp),
                                            tint = if (uiState.favoritesOnly) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    },
                                    trailingIcon = if (uiState.favoritesOnly) {
                                        {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Active",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    onClick = {
                                        viewModel.toggleFavoritesOnly()
                                        showFilterDropdown = false
                                    },
                                )

                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                                // Section 3: Tradition / Category (Single-Choice)
                                Text(
                                    text = "TRADITION / CATEGORY",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = "All Traditions",
                                            fontWeight = if (uiState.selectedCategory == null) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (uiState.selectedCategory == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        )
                                    },
                                    trailingIcon = if (uiState.selectedCategory == null) {
                                        {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = "Selected",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    onClick = {
                                        viewModel.selectCategory(null)
                                        showFilterDropdown = false
                                    },
                                )
                                ScriptureCategory.entries.forEach { category ->
                                    val selected = uiState.selectedCategory == category
                                    val count = uiState.categoryCounts[category] ?: 0
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = if (count > 0) "${category.displayName} ($count)" else category.displayName,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            )
                                        },
                                        trailingIcon = if (selected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = "Selected",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        } else {
                                            null
                                        },
                                        onClick = {
                                            viewModel.selectCategory(category)
                                            showFilterDropdown = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                // Active filter summary pills (only shown when non-default filters/sort are applied)
                if (uiState.activeFilterCount > 0) {
                    item(key = "library_active_filters_row") {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (uiState.sortOrder != LibrarySortOrder.RECENT) {
                                item(key = "active_sort") {
                                    InputChip(
                                        selected = true,
                                        onClick = { viewModel.selectSortOrder(LibrarySortOrder.RECENT) },
                                        label = { Text("Sort: ${uiState.sortOrder.label}") },
                                        trailingIcon = {
                                            Icon(Icons.Outlined.Close, contentDescription = "Reset sort", modifier = Modifier.size(16.dp))
                                        },
                                    )
                                }
                            }
                            if (uiState.favoritesOnly) {
                                item(key = "active_fav") {
                                    InputChip(
                                        selected = true,
                                        onClick = { viewModel.setFavoritesOnly(false) },
                                        label = { Text("Favorites") },
                                        leadingIcon = {
                                            Icon(Icons.Filled.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                                        },
                                        trailingIcon = {
                                            Icon(Icons.Outlined.Close, contentDescription = "Clear favorites filter", modifier = Modifier.size(16.dp))
                                        },
                                    )
                                }
                            }
                            uiState.selectedCategory?.let { cat ->
                                item(key = "active_cat") {
                                    InputChip(
                                        selected = true,
                                        onClick = { viewModel.selectCategory(null) },
                                        label = { Text(cat.displayName) },
                                        trailingIcon = {
                                            Icon(Icons.Outlined.Close, contentDescription = "Clear tradition filter", modifier = Modifier.size(16.dp))
                                        },
                                    )
                                }
                            }
                            if (uiState.activeFilterCount > 1) {
                                item(key = "clear_all_filters") {
                                    TextButton(onClick = viewModel::resetFilters) {
                                        Text("Clear all")
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.bundledScriptures.isEmpty()) {
                    item(key = "empty_installed_filter") {
                        VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "No matching offline scriptures",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Adjust your tradition, favorites, or search query to view your installed texts.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (uiState.activeFilterCount > 0 || uiState.searchQuery.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            viewModel.setSearchQuery("")
                                            viewModel.resetFilters()
                                        },
                                    ) {
                                        Text("Reset Filters")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(
                        items = uiState.bundledScriptures,
                        key = { it.id },
                        contentType = { "scripture_list_row" },
                    ) { item ->
                        ScriptureEditorialListRow(
                            item = item,
                            onOpenOverview = { onOpenScriptureDetails(item.id) },
                            onStartReading = { onOpenReader(item.id, item.lastPassageUrn) },
                            onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                            onUninstall = { viewModel.uninstallPack(item.id) },
                        )
                    }
                }

                if (uiState.roadmapItems.isNotEmpty()) {
                    item(key = "expansion_header") {
                        VedicSectionHeader(
                            title = "Additional Sacred Archives",
                            subtitle = "Install extra packs or import a signed .vpack archive",
                            actionLabel = "Import .vpack",
                            onActionClick = { vpackImportLauncher.launch(arrayOf("*/*")) },
                        )
                    }

                    items(
                        items = uiState.roadmapItems,
                        key = { it.id },
                        contentType = { "roadmap_pack_row" },
                    ) { item ->
                        val packEntry = uiState.packCatalogById[item.id]
                        val installState = packEntry?.let { uiState.packInstallStates[it.packId] }
                        RoadmapCatalogRow(
                            item = item,
                            packEntry = packEntry,
                            installState = installState,
                            onInstall = { packEntry?.let { viewModel.installPack(it.packId) } },
                        )
                    }
                } else {
                    item(key = "import_vpack_footer") {
                        OutlinedButton(
                            onClick = { vpackImportLauncher.launch(arrayOf("*/*")) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("library_import_vpack_button"),
                        ) {
                            Icon(Icons.Outlined.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Import Custom Scripture Pack (.vpack)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScriptureEditorialListRow(
    item: ScriptureDetailModel,
    onOpenOverview: () -> Unit,
    onStartReading: () -> Unit,
    onToggleFavorite: () -> Unit,
    onUninstall: (() -> Unit)? = null,
) {
    val profile = item.hierarchyTemplate.hierarchyProfile()
    val progress = if (item.totalVerses > 0) {
        (item.completedVersesCount.toFloat() / item.totalVerses.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    VedicSurfaceCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenOverview)
            .testTag("library_item_${item.id}"),
        shape = RoundedCornerShape(20.dp),
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                // Iconic Sacred Painting Artwork Thumbnail
                ScriptureArtworkThumbnail(
                    scriptureId = item.id,
                    category = item.category.name,
                    romanTitle = item.romanTitle,
                    fallbackGlyph = item.originalTitle.ifBlank { "ॐ" },
                    size = 68.dp,
                    shape = RoundedCornerShape(16.dp),
                )

                // Full Untruncated Editorial Title & Metadata Column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = item.romanTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                        ) {
                            Icon(
                                imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (item.isFavorite) "Remove from favorites" else "Add to favorites",
                                tint = if (item.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text(
                        text = item.originalTitle,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = buildString {
                            append(item.category.displayName)
                            append(" · ")
                            append(profile.formatLeafCount(item.totalVerses))
                            append(" · ")
                            append(item.primaryLanguageCode.uppercase())
                            if (item.completedVersesCount > 0) {
                                append(" · ${(progress * 100).roundToInt()}%")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (item.subtitle.isNotBlank()) {
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (item.completedVersesCount > 0) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp)),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (onUninstall != null) {
                    IconButton(
                        onClick = onUninstall,
                        modifier = Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("library_delete_${item.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Remove ${item.romanTitle}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                FilledTonalIconButton(
                    onClick = onStartReading,
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = if (item.lastPassageUrn != null) "Continue reading ${item.romanTitle}" else "Read ${item.romanTitle}",
                    )
                }
            }
        }
    }
}

@Composable
private fun RoadmapCatalogRow(
    item: LibraryRoadmapCatalogItem,
    packEntry: PackCatalogEntry?,
    installState: PackInstallState?,
    onInstall: () -> Unit,
) {
    VedicSurfaceCard(
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                ScriptureArtworkThumbnail(
                    scriptureId = item.id,
                    category = item.category.name,
                    romanTitle = item.romanTitle,
                    fallbackGlyph = item.originalTitle.ifBlank { "ॐ" },
                    size = 52.dp,
                    shape = RoundedCornerShape(12.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = item.romanTitle,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "${item.originalTitle} · ${item.category.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (packEntry != null) {
                    when (installState) {
                        is PackInstallState.Installing -> {
                            Text(
                                text = "${installState.progressPercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        else -> {
                            Button(
                                onClick = onInstall,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Install", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (installState is PackInstallState.Installing) {
                LinearProgressIndicator(
                    progress = { (installState.progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )
            }
            if (installState is PackInstallState.Failed) {
                Text(
                    text = installState.reason,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
