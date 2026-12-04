package com.vedic.app.feature.library

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FileOpen
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.designsystem.VedicScriptFonts
import com.vedic.app.core.model.AvailabilityStatus
import com.vedic.app.core.model.ScriptureCategory
import com.vedic.app.core.ui.VedicEmptyState
import com.vedic.app.core.ui.VedicLoadingState
import com.vedic.app.core.ui.VedicSurfaceCard
import com.vedic.app.data.scripture.LibraryRoadmapCatalogItem
import com.vedic.app.data.scripture.PackCatalogEntry
import com.vedic.app.data.scripture.PackInstallState
import com.vedic.app.data.scripture.ScriptureDetailModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryRouteScreen(
    onOpenScriptureDetails: (String) -> Unit,
    onOpenReader: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val safPackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importPackFromUri(uri)
        }
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Scripture Library") },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                actions = {
                    IconButton(onClick = viewModel::toggleGridMode) {
                        Icon(
                            imageVector = if (uiState.isGridMode) {
                                Icons.AutoMirrored.Outlined.List
                            } else {
                                Icons.Outlined.GridView
                            },
                            contentDescription = "Toggle Grid or List View",
                        )
                    }
                },
            )
        },
    ) { padding ->
        if (uiState.isLoading) {
            VedicLoadingState(
                message = "Loading scriptures…",
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }

        val floatingBottomPadding = LocalVedicFloatingNavBottomPadding.current
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 16.dp + floatingBottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "filter_bar") {
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = viewModel::setQuery,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    placeholder = { Text("Filter scriptures by title, language or topic") },
                    shape = RoundedCornerShape(24.dp),
                )
            }

            item(key = "availability_chips") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(LibraryAvailabilityFilter.entries) { filter ->
                        FilterChip(
                            selected = uiState.availabilityFilter == filter,
                            onClick = { viewModel.selectFilter(filter) },
                            label = { Text(filter.label) },
                        )
                    }
                }
            }

            item(key = "category_chips") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ScriptureCategory.entries) { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category,
                            onClick = { viewModel.selectCategory(category) },
                            label = { Text(category.readableName()) },
                        )
                    }
                }
            }

            if (uiState.statusBanner != null) {
                item(key = "library_status_banner") {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = uiState.statusBanner.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                            )
                            TextButton(onClick = viewModel::dismissBanner) {
                                Text("Dismiss")
                            }
                        }
                    }
                }
            }

            if (uiState.bundledScriptures.isEmpty() && uiState.roadmapItems.isEmpty()) {
                item(key = "empty_library") {
                    VedicEmptyState(
                        title = "No matching scriptures",
                        description = "Clear filters or search another category.",
                        icon = Icons.Outlined.Info,
                    )
                }
            }

            if (uiState.bundledScriptures.isNotEmpty()) {
                item(key = "bundled_heading") {
                    Text(
                        text = "Available Offline Now",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                items(uiState.bundledScriptures, key = { it.id }) { item ->
                    BundledScriptureCard(
                        item = item,
                        onOpenDetails = { onOpenScriptureDetails(item.id) },
                        onOpenReader = { onOpenReader(item.id, item.lastPassageUrn) },
                        onToggleFavorite = { viewModel.toggleFavorite(item.id) },
                        onUninstall = if (item.id != "bhagavad-gita") {
                            { viewModel.uninstallPack(item.id) }
                        } else {
                            null
                        },
                    )
                }
            }

            if (uiState.roadmapItems.isNotEmpty()) {
                item(key = "roadmap_heading") {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Expansion Catalog (Phase 10 Packs)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedButton(
                                onClick = { safPackLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*")) },
                            ) {
                                Icon(Icons.Outlined.FileOpen, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Import .vpack")
                            }
                        }
                        Text(
                            text = "SHA-256 verified offline archives preserving all personal notes & highlights · Blocked/unverified works remain clearly marked",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (uiState.isGridMode) {
                    items(uiState.roadmapItems.chunked(2), key = { it.joinToString("-") { c -> c.id } }) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { card ->
                                val pack = uiState.availablePacksById[card.id]
                                RoadmapCatalogCard(
                                    item = card,
                                    pack = pack,
                                    installState = pack?.let { uiState.installStates[it.packId] },
                                    onInstall = { pack?.let { viewModel.installPack(it.packId) } },
                                    onImportCustom = {
                                        safPackLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    items(uiState.roadmapItems, key = { it.id }) { item ->
                        val pack = uiState.availablePacksById[item.id]
                        RoadmapCatalogCard(
                            item = item,
                            pack = pack,
                            installState = pack?.let { uiState.installStates[it.packId] },
                            onInstall = { pack?.let { viewModel.installPack(it.packId) } },
                            onImportCustom = {
                                safPackLauncher.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BundledScriptureCard(
    item: ScriptureDetailModel,
    onOpenDetails: () -> Unit,
    onOpenReader: () -> Unit,
    onToggleFavorite: () -> Unit,
    onUninstall: (() -> Unit)? = null,
) {
    VedicSurfaceCard(modifier = Modifier.clickable(onClick = onOpenDetails)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "OFFLINE BUNDLED · ${item.totalVerses} VERSES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = item.originalTitle,
                    fontFamily = if (item.originalTitle.any { it.code in 0x0B00..0x0B7F }) {
                        VedicScriptFonts.OdiaSerif
                    } else {
                        VedicScriptFonts.DevanagariSerif
                    },
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = item.romanTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row {
                if (onUninstall != null) {
                    IconButton(onClick = onUninstall) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "Uninstall expansion pack",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (item.isFavorite) "Remove favorite" else "Favorite scripture",
                        tint = if (item.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        val ratio = (item.completedVersesCount.toFloat() / item.totalVerses.coerceAtLeast(1)).coerceIn(0f, 1f)
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${item.completedVersesCount} / ${item.totalVerses} read",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = onOpenReader) {
                Text(if (item.lastPassageUrn != null) "Continue" else "Start Reading")
                Spacer(Modifier.width(4.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
            }
        }
    }
}

@Composable
private fun RoadmapCatalogCard(
    item: LibraryRoadmapCatalogItem,
    pack: PackCatalogEntry? = null,
    installState: PackInstallState? = null,
    onInstall: () -> Unit = {},
    onImportCustom: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val isBlocked = item.availability == AvailabilityStatus.UNAVAILABLE
    VedicSurfaceCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isBlocked) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                ) {
                    Text(
                        text = item.languageBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isBlocked) {
                            MaterialTheme.colorScheme.onErrorContainer
                        } else {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Text(
                text = item.originalTitle,
                fontFamily = if (item.originalTitle.any { it.code in 0x0B00..0x0B7F }) {
                    VedicScriptFonts.OdiaSerif
                } else {
                    VedicScriptFonts.DevanagariSerif
                },
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = item.romanTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = item.attributionSummary,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!isBlocked) {
                when (installState) {
                    is PackInstallState.Installing -> {
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { (installState.progressPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(
                            text = installState.stage,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    is PackInstallState.Failed -> {
                        Text(
                            text = installState.reason,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                        FilledTonalButton(
                            onClick = if (pack != null) onInstall else onImportCustom,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(if (pack != null) "Retry Install" else "Import .vpack")
                        }
                    }
                    else -> {
                        if (pack != null) {
                            val sizeLabel = if (pack.sizeBytes >= 1_048_576L) {
                                "%.1f MB".format(pack.sizeBytes / 1_048_576f)
                            } else {
                                "${(pack.sizeBytes / 1024L).coerceAtLeast(1L)} KB"
                            }
                            FilledTonalButton(
                                onClick = onInstall,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Outlined.CloudDownload, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Install Pack ($sizeLabel · ${pack.verseCount} verses)")
                            }
                        } else if (item.id == "valmiki-ramayana") {
                            OutlinedButton(
                                onClick = onImportCustom,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Outlined.FileOpen, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Import Local .vpack")
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ScriptureDetailsRouteScreen(
    scriptureId: String,
    onBack: () -> Unit,
    onOpenReader: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ScriptureDetailsViewModel = hiltViewModel(),
) {
    LaunchedEffect(scriptureId) {
        viewModel.loadScripture(scriptureId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(uiState.detail?.romanTitle ?: "Scripture Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    uiState.detail?.let { detail ->
                        IconButton(onClick = { viewModel.toggleFavorite(detail.id) }) {
                            Icon(
                                imageVector = if (detail.isFavorite) {
                                    Icons.Filled.Favorite
                                } else {
                                    Icons.Outlined.FavoriteBorder
                                },
                                contentDescription = "Favorite",
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
            )
        },
    ) { padding ->
        val detail = uiState.detail
        if (uiState.isLoading || detail == null) {
            VedicLoadingState(
                message = "Loading edition metadata…",
                modifier = Modifier.padding(padding),
            )
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(key = "overview") {
                VedicSurfaceCard {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = detail.originalTitle,
                            fontFamily = if (detail.originalTitle.any { it.code in 0x0B00..0x0B7F }) {
                                VedicScriptFonts.OdiaSerif
                            } else {
                                VedicScriptFonts.DevanagariSerif
                            },
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = detail.romanTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = detail.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            MetadataPill("${detail.totalVerses} Verses")
                            MetadataPill("${uiState.sections.size} Sections")
                            MetadataPill(detail.editionRecension.ifBlank { detail.editionId })
                            detail.licenseSpdxId?.let { MetadataPill(it) }
                        }
                        Spacer(Modifier.height(6.dp))
                        Button(
                            onClick = { onOpenReader(detail.id, detail.lastPassageUrn) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                if (detail.lastPassageUrn != null) {
                                    "Resume at ${detail.lastPassageUrn?.substringAfterLast(':')}"
                                } else {
                                    "Begin Reading Section 1"
                                },
                            )
                        }
                    }
                }
            }

            item(key = "provenance") {
                VedicSurfaceCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Recension & Content Attribution",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        detail.recensionNote?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        detail.sourceName?.let { src ->
                            Text(
                                text = "Primary source: $src (${detail.sourceCommitHash?.take(10) ?: "verified"})",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        detail.licenseName?.let { lic ->
                            Text(
                                text = "License: $lic · Public-domain translations (Shri Purohit Swami & Swami Sivananda) + 13 classical Sanskrit commentators. Restricted modern works excluded.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item(key = "chapters_title") {
                Text(
                    text = "Chapters",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            items(uiState.sections, key = { it.id }) { sec ->
                var expanded by remember(sec.id) { mutableStateOf(false) }
                VedicSurfaceCard(
                    modifier = Modifier.clickable {
                        onOpenReader(detail.id, sec.firstPassageUrn)
                    },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${sec.levelName} ${sec.sectionNumber} · ${sec.verseCount} passages",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "${sec.titleEn} (${sec.titleOriginal})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            if (!sec.summary.isNullOrBlank()) {
                                IconButton(onClick = { expanded = !expanded }) {
                                    Icon(Icons.Outlined.Info, contentDescription = "Toggle summary")
                                }
                            }
                        }
                        if (expanded && !sec.summary.isNullOrBlank()) {
                            Text(
                                text = sec.summary.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetadataPill(label: String) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

private fun ScriptureCategory.readableName(): String = when (this) {
    ScriptureCategory.SHRUTI_VEDAS -> "Vedas"
    ScriptureCategory.UPANISHADS -> "Upanishads"
    ScriptureCategory.ITIHASA_EPICS -> "Gita & Epics"
    ScriptureCategory.PURANAS -> "Puranas"
    ScriptureCategory.DEVOTIONAL_REGIONAL -> "Devotional & Odia"
    ScriptureCategory.DHARMA_SMRITI -> "Dharma & Smriti"
    ScriptureCategory.PHILOSOPHY_YOGA -> "Philosophy & Yoga"
    ScriptureCategory.AYURVEDA -> "Ayurveda"
    ScriptureCategory.JYOTISHA_ASTRONOMY -> "Jyotisha"
}
