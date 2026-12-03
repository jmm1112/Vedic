package com.vedic.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.kyant.backdrop.backdrops.layerBackdrop
import com.vedic.app.AppShellUiState
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicHazeState
import com.vedic.app.core.designsystem.LocalVedicLayerBackdrop
import com.vedic.app.core.designsystem.VedicScriptFonts
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.ExplanationClassification
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.navigation.PersonalisationRoute
import com.vedic.app.core.navigation.VedicNavigator
import com.vedic.app.core.navigation.VedicTopLevelRoute
import com.vedic.app.core.ui.ProvenanceBadge
import com.vedic.app.core.ui.VedicEmptyState
import com.vedic.app.core.ui.VedicSurfaceCard
import dev.chrisbanes.haze.hazeSource

private data class TopLevelTabSpec(
    val route: VedicTopLevelRoute,
    val label: String,
    val icon: ImageVector,
)

private val topLevelTabSpecs = listOf(
    TopLevelTabSpec(VedicTopLevelRoute.Home, "Home", Icons.Outlined.Home),
    TopLevelTabSpec(VedicTopLevelRoute.Library, "Library", Icons.AutoMirrored.Outlined.LibraryBooks),
    TopLevelTabSpec(VedicTopLevelRoute.Search, "Search", Icons.Outlined.Search),
    TopLevelTabSpec(VedicTopLevelRoute.Notes, "Notes", Icons.Outlined.Book),
    TopLevelTabSpec(VedicTopLevelRoute.Ai, "AI", Icons.Outlined.AutoAwesome),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VedicAppShell(
    navigator: VedicNavigator,
    uiState: AppShellUiState,
    onSelectDesignStyle: (DesignStyle) -> Unit,
    onSelectThemePreset: (ThemePreset) -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    onToggleReduceTransparency: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val backdrop = LocalVedicLayerBackdrop.current
    val hazeState = LocalVedicHazeState.current
    val effectiveStyle = LocalVedicEffectiveDesignStyle.current

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceContainerLowest,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.16f),
        ),
    )

    val sourceModifier = Modifier
        .fillMaxSize()
        .background(backgroundBrush)
        .let { base -> if (backdrop != null) base.layerBackdrop(backdrop) else base }
        .let { base -> if (hazeState != null) base.hazeSource(hazeState) else base }

    NavigationSuiteScaffold(
        modifier = modifier,
        navigationSuiteItems = {
            topLevelTabSpecs.forEach { tab ->
                item(
                    selected = navigator.currentTopLevelRoute == tab.route,
                    onClick = { navigator.selectTab(tab.route) },
                    icon = { Icon(tab.icon, contentDescription = null) },
                    label = { Text(tab.label) },
                )
            }
        },
    ) {
        Box(modifier = sourceModifier) {
            NavDisplay(
                backStack = navigator.activeBackStack,
                onBack = { navigator.goBack() },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<VedicTopLevelRoute.Home> {
                        HomeFoundationScreen(
                            uiState = uiState,
                            effectiveStyle = effectiveStyle,
                            onOpenPersonalisation = { navigator.navigateTo(PersonalisationRoute) },
                        )
                    }
                    entry<VedicTopLevelRoute.Library> {
                        SectionFoundationScreen(
                            title = "Scripture Library",
                            statusTitle = "Scripture Corpus Pipeline Pending (Phase 3)",
                            description = "Architecture and dual-DB schema ready. Verified Bhagavad Gita starter corpus and downloadable packs will populate here in Phases 3 and 10.",
                            onOpenPersonalisation = { navigator.navigateTo(PersonalisationRoute) },
                        )
                    }
                    entry<VedicTopLevelRoute.Search> {
                        SectionFoundationScreen(
                            title = "Universal Search",
                            statusTitle = "Room FTS4 Search Engine Ready (Phase 4)",
                            description = "Unicode-normalized Sanskrit, IAST, Odia, Hindi, and English full-text indices are wired in VedicCorpusDatabase and VedicUserDatabase.",
                            onOpenPersonalisation = { navigator.navigateTo(PersonalisationRoute) },
                        )
                    }
                    entry<VedicTopLevelRoute.Notes> {
                        SectionFoundationScreen(
                            title = "Vedic Notes",
                            statusTitle = "Source-Anchored Knowledge Vault Ready (Phase 5)",
                            description = "Isolated vedic_user.db schema with W3C text-quote anchors, bidirectional note links, notebooks, and Tink-encrypted backup guards is active.",
                            onOpenPersonalisation = { navigator.navigateTo(PersonalisationRoute) },
                        )
                    }
                    entry<VedicTopLevelRoute.Ai> {
                        SectionFoundationScreen(
                            title = "Vedic AI",
                            statusTitle = "Provider & RAG Architecture Ready (Phase 7)",
                            description = "Android Keystore + Tink AeadSerializer secret storage and local-only privacy controls are active; cloud/Ollama/LiteRT-LM providers connect in Phase 7.",
                            onOpenPersonalisation = { navigator.navigateTo(PersonalisationRoute) },
                        )
                    }
                    entry<PersonalisationRoute> {
                        PersonalisationFoundationScreen(
                            uiState = uiState,
                            effectiveStyle = effectiveStyle,
                            onBack = { navigator.goBack() },
                            onSelectDesignStyle = onSelectDesignStyle,
                            onSelectThemePreset = onSelectThemePreset,
                            onSelectAppearanceMode = onSelectAppearanceMode,
                            onToggleReduceTransparency = onToggleReduceTransparency,
                        )
                    }
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeFoundationScreen(
    uiState: AppShellUiState,
    effectiveStyle: DesignStyle,
    onOpenPersonalisation: () -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Vedic") },
                scrollBehavior = scrollBehavior,
                actions = {
                    IconButton(onClick = onOpenPersonalisation) {
                        Icon(Icons.Outlined.Palette, contentDescription = "Personalisation & Design Engine")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "hero", contentType = "hero") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Ancient Wisdom. Modern Understanding.",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Design Engine: ${effectiveStyle.displayName} · Palette: ${uiState.themeConfig.themePreset.displayName} · ${uiState.themeConfig.appearanceMode.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "indic-specimen", contentType = "specimen") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Indic Script & Accent Rendering Check",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        ProvenanceBadge(ExplanationClassification.VERIFIED_PUBLISHED_COMMENTARY)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "अ॒ग्निमी॑ळे पु॒रोहि॑तं य॒ज्ञस्य॑ दे॒वमृ॒त्विज॑म्।",
                        fontFamily = VedicScriptFonts.sanskritFamily(useSerif = true),
                        fontSize = 22.sp,
                        lineHeight = 36.sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "ଧର୍ମକ୍ଷେତ୍ରେ କୁରୁକ୍ଷେତ୍ରେ ସମବେତା ଯୁଯୁତ୍ସବଃ — ଓଡ଼ିଆ ପ୍ରଥମ ଶ୍ରେଣୀ ଲିପି",
                        fontFamily = VedicScriptFonts.odiaFamily(useSerif = false),
                        fontSize = 18.sp,
                        lineHeight = 30.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item(key = "phase-notice", contentType = "notice") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Phase 2 Foundation Build",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Multi-module Gradle build, Tink + Keystore encrypted store, dual Room FTS databases, Navigation 3, Noto Devanagari & Oriya variable typography, and Material 3 Expressive / Liquid Glass / Frosted Glass theme engines are active.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SectionFoundationScreen(
    title: String,
    statusTitle: String,
    description: String,
    onOpenPersonalisation: () -> Unit,
) {
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                actions = {
                    IconButton(onClick = onOpenPersonalisation) {
                        Icon(Icons.Outlined.Palette, contentDescription = "Personalisation")
                    }
                },
            )
        },
    ) { innerPadding ->
        VedicEmptyState(
            title = statusTitle,
            description = description,
            actionLabel = "Open Theme & Design Engine",
            onActionClick = onOpenPersonalisation,
            modifier = Modifier.padding(innerPadding),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun PersonalisationFoundationScreen(
    uiState: AppShellUiState,
    effectiveStyle: DesignStyle,
    onBack: () -> Unit,
    onSelectDesignStyle: (DesignStyle) -> Unit,
    onSelectThemePreset: (ThemePreset) -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    onToggleReduceTransparency: (Boolean) -> Unit,
) {
    Scaffold(
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text("Design Engine & Themes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = innerPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item(key = "style-picker", contentType = "picker") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text("UI Design Style (Effective: ${effectiveStyle.displayName})", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DesignStyle.entries.forEach { style ->
                            FilterChip(
                                selected = uiState.themeConfig.designStyle == style,
                                onClick = { onSelectDesignStyle(style) },
                                label = { Text(style.displayName) },
                            )
                        }
                    }
                }
            }

            item(key = "appearance-picker", contentType = "picker") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Appearance Mode", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

            item(key = "palette-picker", contentType = "picker") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Colour Palettes", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemePreset.entries.forEach { preset ->
                            FilterChip(
                                selected = uiState.themeConfig.themePreset == preset,
                                onClick = { onSelectThemePreset(preset) },
                                label = { Text(preset.displayName) },
                            )
                        }
                    }
                }
            }

            item(key = "a11y-transparency", contentType = "toggle") {
                VedicSurfaceCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text("Reduce Transparency", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Forces opaque Material 3 Expressive surfaces over Glass blur effects",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = uiState.themeConfig.reduceTransparency,
                            onCheckedChange = onToggleReduceTransparency,
                        )
                    }
                }
            }
        }
    }
}
