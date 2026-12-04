package com.vedic.app.ui

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.kyant.backdrop.backdrops.layerBackdrop
import com.vedic.app.R
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.designsystem.LocalVedicHazeState
import com.vedic.app.core.designsystem.LocalVedicLayerBackdrop
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.navigation.LearningRoute
import com.vedic.app.core.navigation.NoteEditorRoute
import com.vedic.app.core.navigation.OssLicensesRoute
import com.vedic.app.core.navigation.PersonalisationRoute
import com.vedic.app.core.navigation.ReaderRoute
import com.vedic.app.core.navigation.ScriptureDetailsRoute
import com.vedic.app.core.navigation.VedicNavigator
import com.vedic.app.core.navigation.VedicTopLevelRoute
import com.vedic.app.core.ui.VedicFloatingGlassBottomBar
import com.vedic.app.core.ui.VedicFloatingGlassSideRail
import com.vedic.app.core.ui.VedicNavItem
import com.vedic.app.feature.ai.AiRouteScreen
import com.vedic.app.feature.home.HomeRouteScreen
import com.vedic.app.feature.learning.LearningRouteScreen
import com.vedic.app.feature.library.LibraryRouteScreen
import com.vedic.app.feature.library.ScriptureDetailsRouteScreen
import com.vedic.app.feature.notes.NoteEditorRouteScreen
import com.vedic.app.feature.notes.NotesHomeRouteScreen
import com.vedic.app.feature.reader.ReaderRouteScreen
import com.vedic.app.feature.search.SearchRouteScreen
import com.vedic.app.feature.settings.SettingsRouteScreen
import dev.chrisbanes.haze.hazeSource

private data class TopLevelTabSpec(
    val id: String,
    val route: VedicTopLevelRoute,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
)

private val topLevelTabSpecs = listOf(
    TopLevelTabSpec("home", VedicTopLevelRoute.Home, R.string.nav_home, Icons.Outlined.Home),
    TopLevelTabSpec("library", VedicTopLevelRoute.Library, R.string.nav_library, Icons.AutoMirrored.Outlined.LibraryBooks),
    TopLevelTabSpec("search", VedicTopLevelRoute.Search, R.string.nav_search, Icons.Outlined.Search),
    TopLevelTabSpec("notes", VedicTopLevelRoute.Notes, R.string.nav_notes, Icons.Outlined.Book),
    TopLevelTabSpec("ai", VedicTopLevelRoute.Ai, R.string.nav_ai, Icons.Outlined.AutoAwesome),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VedicAppShell(
    navigator: VedicNavigator,
    modifier: Modifier = Modifier,
) {
    val backdrop = LocalVedicLayerBackdrop.current
    val hazeState = LocalVedicHazeState.current
    val effectiveStyle = LocalVedicEffectiveDesignStyle.current

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            MaterialTheme.colorScheme.background,
            MaterialTheme.colorScheme.surfaceContainerLowest,
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.18f),
        ),
    )

    val sourceModifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.background)
        .background(backgroundBrush)
        .let { base -> if (backdrop != null) base.layerBackdrop(backdrop) else base }
        .let { base -> if (hazeState != null) base.hazeSource(hazeState) else base }

    val navItems = topLevelTabSpecs.map { VedicNavItem(it.id, stringResource(it.labelRes), it.icon) }
    val selectedTabId = topLevelTabSpecs.firstOrNull {
        it.route == navigator.currentTopLevelRoute
    }?.id ?: "home"
    val showTopLevelChrome = navigator.activeBackStack.size <= 1

    val navDisplayContent: @Composable (Modifier) -> Unit = { containerModifier ->
        Box(modifier = containerModifier) {
            NavDisplay(
                backStack = navigator.activeBackStack,
                onBack = { navigator.goBack() },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                ),
                entryProvider = entryProvider {
                    entry<VedicTopLevelRoute.Home> {
                        HomeRouteScreen(
                            onOpenReader = { scId, urn ->
                                navigator.navigateTo(ReaderRoute(scId, urn))
                            },
                            onOpenScriptureDetails = { scId ->
                                navigator.navigateTo(ScriptureDetailsRoute(scId))
                            },
                            onOpenLibrary = { navigator.selectTab(VedicTopLevelRoute.Library) },
                            onOpenAi = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                            onOpenPersonalisation = { navigator.navigateTo(PersonalisationRoute) },
                            onOpenLearning = { navigator.navigateTo(LearningRoute) },
                        )
                    }
                    entry<VedicTopLevelRoute.Library> {
                        LibraryRouteScreen(
                            onOpenScriptureDetails = { scId ->
                                navigator.navigateTo(ScriptureDetailsRoute(scId))
                            },
                            onOpenReader = { scId, urn ->
                                navigator.navigateTo(ReaderRoute(scId, urn))
                            },
                        )
                    }
                    entry<ScriptureDetailsRoute> { route ->
                        ScriptureDetailsRouteScreen(
                            scriptureId = route.scriptureId,
                            onBack = { navigator.goBack() },
                            onOpenReader = { scId, urn ->
                                navigator.navigateTo(ReaderRoute(scId, urn))
                            },
                        )
                    }
                    entry<ReaderRoute> { route ->
                        ReaderRouteScreen(
                            scriptureId = route.scriptureId,
                            passageUrn = route.passageUrn,
                            onBack = { navigator.goBack() },
                            onAskAiForPassage = { urn ->
                                navigator.openAiWithPassage(urn)
                            },
                            onCreateNoteForPassage = { urn ->
                                navigator.navigateTo(NoteEditorRoute(noteId = null, initialPassageUrn = urn))
                            },
                        )
                    }
                    entry<VedicTopLevelRoute.Search> {
                        SearchRouteScreen(
                            onOpenReader = { scId, urn ->
                                navigator.navigateTo(ReaderRoute(scId, urn))
                            },
                        )
                    }
                    entry<VedicTopLevelRoute.Notes> {
                        NotesHomeRouteScreen(
                            onOpenNoteEditor = { id ->
                                navigator.navigateTo(NoteEditorRoute(noteId = id))
                            },
                            onOpenVerseInReader = { scId, urn ->
                                navigator.navigateTo(ReaderRoute(scId, urn))
                            },
                        )
                    }
                    entry<NoteEditorRoute> { route ->
                        NoteEditorRouteScreen(
                            noteId = route.noteId,
                            initialPassageUrn = route.initialPassageUrn,
                            onBack = { navigator.goBack() },
                            onOpenLinkedNote = { targetNoteId ->
                                navigator.navigateTo(NoteEditorRoute(noteId = targetNoteId))
                            },
                            onOpenVerseInReader = { scId, urn ->
                                navigator.navigateTo(ReaderRoute(scId, urn))
                            },
                        )
                    }
                    entry<VedicTopLevelRoute.Ai> {
                        AiRouteScreen(
                            initialPassageUrn = navigator.pendingAiPassageUrn,
                            onConsumeInitialPassage = { navigator.consumePendingAiPassageUrn() },
                            onOpenReader = { scId, urn ->
                                navigator.navigateTo(ReaderRoute(scId, urn))
                            },
                            onOpenPersonalisation = { navigator.navigateTo(PersonalisationRoute) },
                        )
                    }
                    entry<PersonalisationRoute> {
                        SettingsRouteScreen(
                            onBack = { navigator.goBack() },
                            onOpenOssLicenses = { navigator.navigateTo(OssLicensesRoute) },
                        )
                    }
                    entry<OssLicensesRoute> {
                        OssLicensesScreen(onBack = { navigator.goBack() })
                    }
                    entry<LearningRoute> {
                        LearningRouteScreen(
                            onBack = { navigator.goBack() },
                            onOpenReader = { scId, urn ->
                                navigator.navigateTo(ReaderRoute(scId, urn))
                            },
                        )
                    }
                },
            )
        }
    }

    if (effectiveStyle == DesignStyle.MATERIAL_EXPRESSIVE) {
        CompositionLocalProvider(LocalVedicFloatingNavBottomPadding provides 0.dp) {
            NavigationSuiteScaffold(
                modifier = modifier,
                navigationSuiteItems = {
                    topLevelTabSpecs.forEach { tab ->
                        item(
                            selected = navigator.currentTopLevelRoute == tab.route,
                            onClick = { navigator.selectTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(stringResource(tab.labelRes)) },
                        )
                    }
                },
            ) {
                navDisplayContent(sourceModifier)
            }
        }
    } else {
        BoxWithConstraints(modifier = modifier.fillMaxSize()) {
            val isWideWindow = maxWidth >= 600.dp
            val bottomOverlapPadding = if (!isWideWindow && showTopLevelChrome) 92.dp else 0.dp
            val startRailPadding = if (isWideWindow && showTopLevelChrome) 104.dp else 0.dp

            CompositionLocalProvider(
                LocalVedicFloatingNavBottomPadding provides bottomOverlapPadding,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    navDisplayContent(
                        sourceModifier.padding(start = startRailPadding),
                    )
                    if (showTopLevelChrome) {
                        val onSelectId: (String) -> Unit = { id ->
                            topLevelTabSpecs.firstOrNull { it.id == id }?.let {
                                navigator.selectTab(it.route)
                            }
                        }
                        if (isWideWindow) {
                            VedicFloatingGlassSideRail(
                                items = navItems,
                                selectedId = selectedTabId,
                                onSelect = onSelectId,
                                modifier = Modifier.align(Alignment.CenterStart),
                            )
                        } else {
                            VedicFloatingGlassBottomBar(
                                items = navItems,
                                selectedId = selectedTabId,
                                onSelect = onSelectId,
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }
    }
}
