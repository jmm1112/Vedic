package com.vedic.app.ui

import android.os.Build
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.School
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.kyant.backdrop.backdrops.layerBackdrop
import com.vedic.app.BuildConfig
import com.vedic.app.R
import com.vedic.app.core.designsystem.LocalVedicEffectiveDesignStyle
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.designsystem.LocalVedicHazeState
import com.vedic.app.core.designsystem.LocalVedicLayerBackdrop
import com.vedic.app.core.designsystem.LocalVedicNavBarIsDocked
import com.vedic.app.core.designsystem.LocalVedicRenderCapabilities
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.NavigationBarStyle
import com.vedic.app.core.navigation.InAppBrowserRoute
import com.vedic.app.core.navigation.LearningRoute
import com.vedic.app.core.navigation.NoteEditorRoute
import com.vedic.app.core.navigation.OssLicensesRoute
import com.vedic.app.core.navigation.PendingAiLaunchContext
import com.vedic.app.core.navigation.ReaderRoute
import com.vedic.app.core.navigation.ScriptureDetailsRoute
import com.vedic.app.core.navigation.SearchRoute
import com.vedic.app.core.navigation.SettingsAboutRoute
import com.vedic.app.core.navigation.SettingsAccessibilityRoute
import com.vedic.app.core.navigation.SettingsAiRoute
import com.vedic.app.core.navigation.SettingsAppIconRoute
import com.vedic.app.core.navigation.SettingsAppearanceRoute
import com.vedic.app.core.navigation.SettingsBackupRestoreRoute
import com.vedic.app.core.navigation.SettingsBrowserRoute
import com.vedic.app.core.navigation.SettingsChangelogRoute
import com.vedic.app.core.navigation.SettingsDesignNavigationRoute
import com.vedic.app.core.navigation.SettingsDownloadsStorageRoute
import com.vedic.app.core.navigation.SettingsLanguageScriptRoute
import com.vedic.app.core.navigation.SettingsLicencesProvenanceRoute
import com.vedic.app.core.navigation.SettingsNotificationsWidgetsRoute
import com.vedic.app.core.navigation.SettingsPrivacySecurityRoute
import com.vedic.app.core.navigation.SettingsReadingPreferencesRoute
import com.vedic.app.core.navigation.SettingsRoute
import com.vedic.app.core.navigation.SettingsUpdateRoute
import com.vedic.app.core.navigation.VedicNavigator
import com.vedic.app.core.navigation.VedicTopLevelRoute
import com.vedic.app.core.network.update.VedicAppRelease
import com.vedic.app.core.network.update.VedicSemanticVersion
import com.vedic.app.core.ui.LocalVedicNavigationScrollState
import com.vedic.app.core.ui.VedicDynamicAppLogo
import com.vedic.app.core.ui.VedicFloatingGlassBottomBar
import com.vedic.app.core.ui.VedicFloatingGlassSideRail
import com.vedic.app.core.ui.VedicNavItem
import com.vedic.app.core.ui.rememberVedicNavigationScrollState
import com.vedic.app.feature.ai.AiRouteScreen
import com.vedic.app.feature.home.HomeRouteScreen
import com.vedic.app.feature.learning.LearningRouteScreen
import com.vedic.app.feature.library.LibraryRouteScreen
import com.vedic.app.feature.library.ScriptureDetailsRouteScreen
import com.vedic.app.feature.notes.NoteEditorRouteScreen
import com.vedic.app.feature.notes.NotesHomeRouteScreen
import com.vedic.app.feature.reader.ReaderRouteScreen
import com.vedic.app.ai.VedicBrowserAiViewModel
import com.vedic.app.feature.researchbrowser.integration.BrowserAiPageContext
import com.vedic.app.feature.researchbrowser.integration.VedicBrowserSettingsScreen
import com.vedic.app.feature.researchbrowser.integration.VedicResearchBrowserScreen
import com.vedic.app.feature.search.SearchRouteScreen
import com.vedic.app.feature.settings.SettingsAppMetadata
import com.vedic.app.feature.settings.SettingsCategory
import com.vedic.app.feature.settings.SettingsCategoryRouteScreen
import com.vedic.app.feature.settings.SettingsChangelogScreen
import com.vedic.app.feature.settings.SettingsDashboardRouteScreen
import com.vedic.app.feature.settings.SettingsLicencesProvenanceRouteScreen
import com.vedic.app.feature.settings.SettingsUpdateRouteScreen
import dev.chrisbanes.haze.hazeSource
import kotlinx.coroutines.launch

private data class TopLevelTabSpec(
    val id: String,
    val route: VedicTopLevelRoute,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
)

private val topLevelTabSpecs = listOf(
    TopLevelTabSpec("home", VedicTopLevelRoute.Home, R.string.nav_home, Icons.Outlined.Home),
    TopLevelTabSpec("library", VedicTopLevelRoute.Library, R.string.nav_library, Icons.AutoMirrored.Outlined.LibraryBooks),
    TopLevelTabSpec("study", VedicTopLevelRoute.Study, R.string.nav_study, Icons.Outlined.School),
    TopLevelTabSpec("notes", VedicTopLevelRoute.Notes, R.string.nav_notes, Icons.Outlined.Book),
    TopLevelTabSpec("ai", VedicTopLevelRoute.Ai, R.string.nav_ai, Icons.Outlined.AutoAwesome),
    TopLevelTabSpec("browser", VedicTopLevelRoute.Browser, R.string.nav_browser, Icons.Outlined.Public),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VedicAppShell(
    navigator: VedicNavigator,
    modifier: Modifier = Modifier,
    onIncognitoSecurityChanged: (Boolean) -> Unit = {},
    onFullscreenVideoActiveChanged: (Boolean) -> Unit = {},
    availableStartupUpdate: VedicAppRelease? = null,
    onDismissStartupUpdate: () -> Unit = {},
    onSkipStartupUpdate: (String) -> Unit = {},
) {
    val themeConfig = LocalVedicThemeConfig.current
    val effectiveStyle = LocalVedicEffectiveDesignStyle.current
    val capabilities = LocalVedicRenderCapabilities.current
    val chromeBackdrop = LocalVedicLayerBackdrop.current
    val chromeHazeState = LocalVedicHazeState.current

    val systemDark = isSystemInDarkTheme()
    val isDark = themeConfig.isDarkEffective(systemDark)
    val isAmoled = themeConfig.isAmoledEffective(systemDark)
    val isRobolectricHost = remember {
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true)
    }

    val navScrollState = rememberVedicNavigationScrollState(
        enabled = themeConfig.navBarHideOnScroll,
    )
    LaunchedEffect(navigator.currentTab, navigator.activeBackStack.size) {
        navScrollState.reveal()
    }

    val backgroundBrush = if (isAmoled) {
        Brush.verticalGradient(colors = listOf(Color.Black, Color.Black))
    } else {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.background,
                MaterialTheme.colorScheme.surfaceContainerLowest,
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = if (isDark) 0.14f else 0.16f),
            ),
        )
    }

    val visibleTabSpecs = remember(themeConfig.showResearchBrowserInNavBar) {
        if (themeConfig.showResearchBrowserInNavBar) {
            topLevelTabSpecs
        } else {
            topLevelTabSpecs.filter { it.route != VedicTopLevelRoute.Browser }
        }
    }
    LaunchedEffect(themeConfig.showResearchBrowserInNavBar, navigator.currentTab) {
        if (!themeConfig.showResearchBrowserInNavBar && navigator.currentTab == VedicTopLevelRoute.Browser) {
            navigator.selectTab(VedicTopLevelRoute.Home)
        }
    }

    val browserAiViewModel: VedicBrowserAiViewModel = hiltViewModel()
    val browserAiState by browserAiViewModel.uiState.collectAsStateWithLifecycle()
    var isBrowserFullscreen by remember { mutableStateOf(false) }
    val shellSnackbarHostState = remember { SnackbarHostState() }
    val shellScope = rememberCoroutineScope()

    LaunchedEffect(navigator.currentTab) {
        if (navigator.currentTab != VedicTopLevelRoute.Browser) {
            isBrowserFullscreen = false
        }
    }

    val selectedTabId = visibleTabSpecs.firstOrNull { it.route == navigator.currentTab }?.id ?: "home"
    val navItems = visibleTabSpecs.map { VedicNavItem(it.id, stringResource(it.labelRes), it.icon) }
    val showTopLevelChrome = navigator.activeBackStack.size <= 1 &&
        navigator.activeBackStack.lastOrNull() is VedicTopLevelRoute &&
        !(navigator.currentTab == VedicTopLevelRoute.Browser && isBrowserFullscreen)

    val browserBrandLogo: @Composable () -> Unit = {
        VedicDynamicAppLogo(
            size = 68.dp,
            appIcon = themeConfig.selectedAppIcon,
            shape = RoundedCornerShape(20.dp),
            contentDescription = "Vedic Browser logo",
        )
    }

    val handleSaveBrowserPageToNotes: (BrowserAiPageContext) -> Unit = { pageCtx ->
        browserAiViewModel.savePageDirectlyToNotes(pageCtx) { noteId, title ->
            shellScope.launch {
                shellSnackbarHostState.currentSnackbarData?.dismiss()
                val result = shellSnackbarHostState.showSnackbar(
                    message = "Saved \"$title\" to Vedic Notes",
                    actionLabel = "Open",
                )
                if (result == SnackbarResult.ActionPerformed) {
                    navigator.navigateTo(NoteEditorRoute(noteId = noteId))
                }
            }
        }
    }

    val appMetadata = remember {
        SettingsAppMetadata(
            versionName = BuildConfig.VERSION_NAME,
            versionCode = BuildConfig.VERSION_CODE.toLong(),
            applicationId = BuildConfig.APPLICATION_ID,
            canInstallGitHubUpdates = BuildConfig.DISTRIBUTION_CHANNEL == "fdroid" && !BuildConfig.DEBUG,
        )
    }

    val navigateToSettingsCategory: (SettingsCategory) -> Unit = { category ->
        navigator.navigateTo(category.toRoute())
    }
    val openGlobalSearch: () -> Unit = { navigator.navigateTo(SearchRoute()) }
    val openSettingsDashboard: () -> Unit = { navigator.navigateTo(SettingsRoute) }

    val isBrowserDestination = navigator.currentTab == VedicTopLevelRoute.Browser ||
        navigator.activeBackStack.lastOrNull() is InAppBrowserRoute
    val needsChromeBackdrop = showTopLevelChrome &&
        !isBrowserDestination &&
        !isRobolectricHost &&
        effectiveStyle == DesignStyle.LIQUID_GLASS &&
        capabilities.supportsLiquidGlass
    val needsChromeHaze = showTopLevelChrome &&
        !isBrowserDestination &&
        !isRobolectricHost &&
        effectiveStyle == DesignStyle.FROSTED_GLASS &&
        capabilities.supportsFrostedGlass

    val contentSourceModifier = Modifier
        .fillMaxSize()
        .nestedScroll(navScrollState.nestedScrollConnection)
        .let { base -> if (needsChromeBackdrop && chromeBackdrop != null) base.layerBackdrop(chromeBackdrop) else base }
        .let { base -> if (needsChromeHaze && chromeHazeState != null) base.hazeSource(chromeHazeState) else base }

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
                            onOpenReader = { scId, urn -> navigator.navigateTo(ReaderRoute(scId, urn)) },
                            onOpenScriptureDetails = { scId -> navigator.navigateTo(ScriptureDetailsRoute(scId)) },
                            onOpenLibrary = { navigator.selectTab(VedicTopLevelRoute.Library) },
                            onOpenStudy = { navigator.selectTab(VedicTopLevelRoute.Study) },
                            onOpenSearch = openGlobalSearch,
                            onOpenAi = { urn ->
                                if (urn.isNullOrBlank()) {
                                    navigator.selectTab(VedicTopLevelRoute.Ai)
                                } else {
                                    navigator.openAiWithContext(
                                        PendingAiLaunchContext(focusPassageUrn = urn),
                                    )
                                }
                            },
                            onOpenSettings = openSettingsDashboard,
                        )
                    }
                    entry<VedicTopLevelRoute.Library> {
                        LibraryRouteScreen(
                            onOpenScriptureDetails = { scId -> navigator.navigateTo(ScriptureDetailsRoute(scId)) },
                            onOpenReader = { scId, urn -> navigator.navigateTo(ReaderRoute(scId, urn)) },
                            onOpenSearch = openGlobalSearch,
                            onOpenSettings = openSettingsDashboard,
                        )
                    }
                    entry<VedicTopLevelRoute.Study> {
                        LearningRouteScreen(
                            onOpenVerseInReader = { scId, urn -> navigator.navigateTo(ReaderRoute(scId, urn)) },
                            onOpenSearch = openGlobalSearch,
                            onOpenSettings = openSettingsDashboard,
                            onOpenAiStudyPrompt = { prompt ->
                                navigator.openAiWithContext(
                                    PendingAiLaunchContext(
                                        prompt = prompt,
                                        modeName = "STUDY_PLAN_CREATOR",
                                    ),
                                )
                            },
                            onBack = null,
                        )
                    }
                    entry<SearchRoute> { route ->
                        SearchRouteScreen(
                            initialQuery = route.initialQuery,
                            initialScriptureId = route.initialScriptureId,
                            onBack = { navigator.goBack() },
                            onOpenSettings = openSettingsDashboard,
                            onOpenVerse = { scId, urn -> navigator.navigateTo(ReaderRoute(scId, urn)) },
                            onOpenNote = { noteId -> navigator.navigateTo(NoteEditorRoute(noteId = noteId)) },
                        )
                    }
                    entry<ScriptureDetailsRoute> { route ->
                        ScriptureDetailsRouteScreen(
                            scriptureId = route.scriptureId,
                            initialSectionId = route.initialSectionId,
                            onBack = { navigator.goBack() },
                            onOpenReader = { scId, urn -> navigator.navigateTo(ReaderRoute(scId, urn)) },
                            onOpenSearch = { navigator.navigateTo(SearchRoute(initialScriptureId = route.scriptureId)) },
                            onOpenSettings = openSettingsDashboard,
                        )
                    }
                    entry<ReaderRoute> { route ->
                        ReaderRouteScreen(
                            scriptureId = route.scriptureId,
                            passageUrn = route.passageUrn,
                            onBack = { navigator.goBack() },
                            onAskAiForPassage = { urn ->
                                navigator.openAiWithContext(
                                    PendingAiLaunchContext(focusPassageUrn = urn),
                                )
                            },
                            onCreateNoteForPassage = { urn -> navigator.navigateTo(NoteEditorRoute(null, urn)) },
                            onAskAiWithPrompt = { prompt, modeName, urn ->
                                navigator.openAiWithContext(
                                    PendingAiLaunchContext(
                                        focusPassageUrn = urn,
                                        prompt = prompt,
                                        modeName = modeName,
                                    ),
                                )
                            },
                            onOpenNotesForPassage = { _ -> navigator.selectTab(VedicTopLevelRoute.Notes) },
                            onOpenLanguageSettings = { navigator.navigateTo(SettingsLanguageScriptRoute) },
                        )
                    }
                    entry<VedicTopLevelRoute.Notes> {
                        NotesHomeRouteScreen(
                            onOpenNoteEditor = { id -> navigator.navigateTo(NoteEditorRoute(noteId = id)) },
                            onOpenNewChecklist = {
                                navigator.navigateTo(NoteEditorRoute(noteId = null, startAsChecklist = true))
                            },
                            onOpenVerseInReader = { scId, urn -> navigator.navigateTo(ReaderRoute(scId, urn)) },
                            onOpenSearch = openGlobalSearch,
                            onOpenSettings = openSettingsDashboard,
                            onAskAiWithNote = { prompt, modeName, noteId, focusUrn ->
                                navigator.openAiWithContext(
                                    PendingAiLaunchContext(
                                        focusPassageUrn = focusUrn,
                                        noteId = noteId,
                                        prompt = prompt,
                                        modeName = modeName,
                                        includeNotes = true,
                                    ),
                                )
                            },
                        )
                    }
                    entry<NoteEditorRoute> { route ->
                        NoteEditorRouteScreen(
                            noteId = route.noteId,
                            initialPassageUrn = route.initialPassageUrn,
                            startAsChecklist = route.startAsChecklist,
                            onBack = { navigator.goBack() },
                            onOpenLinkedNote = { targetNoteId -> navigator.navigateTo(NoteEditorRoute(targetNoteId)) },
                            onOpenVerseInReader = { scId, urn -> navigator.navigateTo(ReaderRoute(scId, urn)) },
                            onOpenWebUrl = { url, title ->
                                navigator.navigateTo(InAppBrowserRoute(url = url, title = title))
                            },
                            onAskAiForNote = { prompt, modeName, noteId, focusUrn ->
                                navigator.openAiWithContext(
                                    PendingAiLaunchContext(
                                        focusPassageUrn = focusUrn,
                                        noteId = noteId,
                                        prompt = prompt,
                                        modeName = modeName,
                                        includeNotes = true,
                                    ),
                                )
                            },
                        )
                    }
                    entry<VedicTopLevelRoute.Ai> {
                        AiRouteScreen(
                            initialPassageUrn = null,
                            onConsumeInitialPassage = {},
                            onOpenReader = { scId, urn -> navigator.navigateTo(ReaderRoute(scId, urn)) },
                            onOpenSettings = openSettingsDashboard,
                            onOpenSearch = openGlobalSearch,
                            onOpenAiSettings = { navigator.navigateTo(SettingsAiRoute) },
                            onOpenWebUrl = { url, title ->
                                navigator.navigateTo(InAppBrowserRoute(url = url, title = title))
                            },
                            pendingContext = navigator.pendingAiContext,
                            onConsumePendingContext = { navigator.consumePendingAiContext() },
                        )
                    }
                    entry<VedicTopLevelRoute.Browser> {
                        VedicResearchBrowserScreen(
                            initialUrl = null,
                            onOpenBrowserSettings = { initialPage ->
                                navigator.navigateTo(SettingsBrowserRoute(initialPage = initialPage))
                            },
                            onExitBrowser = { navigator.selectTab(VedicTopLevelRoute.Home) },
                            onIncognitoSecurityChanged = onIncognitoSecurityChanged,
                            onFullscreenVideoActiveChanged = onFullscreenVideoActiveChanged,
                            onBrowserFullscreenChanged = { isBrowserFullscreen = it },
                            brandLogo = browserBrandLogo,
                            hostBottomPadding = LocalVedicFloatingNavBottomPadding.current,
                            hostNavBarDocked = LocalVedicNavBarIsDocked.current,
                            onOpenVedicAi = { pageCtx -> browserAiViewModel.openForPage(pageCtx) },
                            onSavePageToNotes = handleSaveBrowserPageToNotes,
                        )
                    }
                    entry<InAppBrowserRoute> { route ->
                        VedicResearchBrowserScreen(
                            initialUrl = route.url.ifBlank { null },
                            openDownloadsOnLaunch = route.openDownloads,
                            onOpenBrowserSettings = { initialPage ->
                                navigator.navigateTo(SettingsBrowserRoute(initialPage = initialPage))
                            },
                            onExitBrowser = { navigator.goBack() },
                            onIncognitoSecurityChanged = onIncognitoSecurityChanged,
                            onFullscreenVideoActiveChanged = onFullscreenVideoActiveChanged,
                            brandLogo = browserBrandLogo,
                            hostBottomPadding = 0.dp,
                            hostNavBarDocked = false,
                            onOpenVedicAi = { pageCtx -> browserAiViewModel.openForPage(pageCtx) },
                            onSavePageToNotes = handleSaveBrowserPageToNotes,
                        )
                    }
                    entry<SettingsRoute> {
                        SettingsDashboardRouteScreen(
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                        )
                    }
                    entry<SettingsAppearanceRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.APPEARANCE,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsDesignNavigationRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.DESIGN_NAVIGATION,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsBrowserRoute> { route ->
                        VedicBrowserSettingsScreen(
                            initialPageName = route.initialPage,
                            onBack = { navigator.goBack() },
                            onOpenVedicAppearance = { navigator.navigateTo(SettingsAppearanceRoute) },
                            onOpenSiteInBrowser = { url ->
                                navigator.navigateTo(InAppBrowserRoute(url = url))
                            },
                            onSecureScreenChanged = onIncognitoSecurityChanged,
                        )
                    }
                    entry<SettingsReadingPreferencesRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.READING_PREFERENCES,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsLanguageScriptRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.LANGUAGE_SCRIPT,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsAiRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.VEDIC_AI,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsAppIconRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.APP_ICON,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsNotificationsWidgetsRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.NOTIFICATIONS_WIDGETS,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsDownloadsStorageRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.DOWNLOADS_STORAGE,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsPrivacySecurityRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.PRIVACY_SECURITY,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsBackupRestoreRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.BACKUP_RESTORE,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsAccessibilityRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.ACCESSIBILITY,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                        )
                    }
                    entry<SettingsAboutRoute> {
                        SettingsCategoryRouteScreen(
                            category = SettingsCategory.ABOUT_VEDIC,
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                            onOpenCategory = navigateToSettingsCategory,
                            onOpenAiWorkspace = { navigator.selectTab(VedicTopLevelRoute.Ai) },
                            onOpenChangelog = { navigator.navigateTo(SettingsChangelogRoute) },
                            onOpenUpdater = { navigator.navigateTo(SettingsUpdateRoute) },
                            onOpenLicencesProvenance = { navigator.navigateTo(SettingsLicencesProvenanceRoute) },
                        )
                    }
                    entry<SettingsUpdateRoute> {
                        SettingsUpdateRouteScreen(
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                        )
                    }
                    entry<SettingsChangelogRoute> {
                        SettingsChangelogScreen(
                            appMetadata = appMetadata,
                            onBack = { navigator.goBack() },
                        )
                    }
                    entry<SettingsLicencesProvenanceRoute> {
                        SettingsLicencesProvenanceRouteScreen(
                            onBack = { navigator.goBack() },
                            onOpenOssLicenses = { navigator.navigateTo(OssLicensesRoute) },
                        )
                    }
                    entry<OssLicensesRoute> {
                        OssLicensesScreen(onBack = { navigator.goBack() })
                    }
                    entry<LearningRoute> {
                        LearningRouteScreen(
                            onOpenVerseInReader = { scId, urn -> navigator.navigateTo(ReaderRoute(scId, urn)) },
                            onOpenSearch = openGlobalSearch,
                            onOpenSettings = openSettingsDashboard,
                            onOpenAiStudyPrompt = { prompt ->
                                navigator.openAiWithContext(
                                    PendingAiLaunchContext(
                                        prompt = prompt,
                                        modeName = "STUDY_PLAN_CREATOR",
                                    ),
                                )
                            },
                            onBack = { navigator.goBack() },
                        )
                    }
                },
            )
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val density = LocalDensity.current
        val isImeVisible = WindowInsets.ime.getBottom(density) > 0
        val isWideWindow = maxWidth >= 600.dp
        val showBottomNavChrome = showTopLevelChrome && !isImeVisible
        val useDockedM3eClassicLayout = !isWideWindow &&
            showTopLevelChrome &&
            themeConfig.navigationBarStyle == NavigationBarStyle.CLASSIC &&
            effectiveStyle == DesignStyle.MATERIAL_EXPRESSIVE &&
            !themeConfig.navBarHideOnScroll

        val animatedHideFraction by animateFloatAsState(
            targetValue = if (themeConfig.navBarHideOnScroll && !useDockedM3eClassicLayout) {
                navScrollState.hiddenFraction.coerceIn(0f, 1f)
            } else {
                0f
            },
            animationSpec = spring(dampingRatio = 0.88f, stiffness = 460f),
            label = "shellNavBottomClearance",
        )

        val baseBottomOverlapPadding = when {
            !showBottomNavChrome || isWideWindow || useDockedM3eClassicLayout -> 0.dp
            themeConfig.navigationBarStyle == NavigationBarStyle.MODERN -> 92.dp
            else -> 80.dp
        }
        val bottomOverlapPadding = bottomNavigationOverlapPadding(baseBottomOverlapPadding, animatedHideFraction)
        val startRailPadding = if (isWideWindow && showTopLevelChrome) 98.dp else 0.dp
        val onSelectId: (String) -> Unit = { id ->
            visibleTabSpecs.firstOrNull { it.id == id }?.let {
                navigator.selectTab(it.route)
            }
        }

        // Layer 1: Lightweight Ambient Gradient / AMOLED Background (no offscreen FBO allocation)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(if (isAmoled) Color.Black else MaterialTheme.colorScheme.background)
                .let { base -> if (isAmoled) base else base.background(backgroundBrush) },
        )

        // Layer 2 & Layer 3: Acyclic Screen Content + Sibling Navigation Overlay Chrome
        // Keep WebView/Browser free of LayerBackdrop/Haze offscreen FBO sampling to prevent GPU/RenderNode crashes.
        CompositionLocalProvider(
            LocalVedicFloatingNavBottomPadding provides bottomOverlapPadding,
            LocalVedicNavBarIsDocked provides (useDockedM3eClassicLayout && showBottomNavChrome),
            LocalVedicNavigationScrollState provides navScrollState,
            LocalVedicLayerBackdrop provides if (isBrowserDestination) null else chromeBackdrop,
            LocalVedicHazeState provides if (isBrowserDestination) null else chromeHazeState,
        ) {
            if (useDockedM3eClassicLayout) {
                Column(modifier = Modifier.fillMaxSize()) {
                    navDisplayContent(contentSourceModifier.weight(1f))
                    if (showBottomNavChrome) {
                        VedicFloatingGlassBottomBar(
                            items = navItems,
                            selectedId = selectedTabId,
                            onSelect = onSelectId,
                            navBarStyle = NavigationBarStyle.CLASSIC,
                        )
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize()) {
                    navDisplayContent(
                        contentSourceModifier.padding(start = startRailPadding),
                    )
                    if (showTopLevelChrome) {
                        if (isWideWindow) {
                            VedicFloatingGlassSideRail(
                                items = navItems,
                                selectedId = selectedTabId,
                                onSelect = onSelectId,
                                modifier = Modifier.align(Alignment.CenterStart),
                            )
                        } else if (showBottomNavChrome) {
                            VedicFloatingGlassBottomBar(
                                items = navItems,
                                selectedId = selectedTabId,
                                onSelect = onSelectId,
                                navBarStyle = themeConfig.navigationBarStyle,
                                selectedLabelBesideIcon = themeConfig.navBarSelectedLabelBesideIcon,
                                hideFraction = navScrollState.hiddenFraction,
                                modifier = Modifier.align(Alignment.BottomCenter),
                            )
                        }
                    }
                }
            }
        }

        val isOnUpdateScreen = navigator.activeBackStack.lastOrNull() is SettingsUpdateRoute
        if (availableStartupUpdate != null && !isOnUpdateScreen) {
            val currentClean = remember(appMetadata.versionName) {
                VedicSemanticVersion.normalizeDisplayVersion(appMetadata.versionName)
            }
            AlertDialog(
                onDismissRequest = onDismissStartupUpdate,
                icon = {
                    VedicDynamicAppLogo(
                        size = 44.dp,
                        appIcon = themeConfig.selectedAppIcon,
                        contentDescription = "Vedic app logo",
                    )
                },
                title = {
                    Text(text = "Vedic v${availableStartupUpdate.versionName} is available")
                },
                text = {
                    Text(
                        text = "A newer release (v$currentClean → v${availableStartupUpdate.versionName}) is published on GitHub. Open the update screen to read what's new and download.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDismissStartupUpdate()
                            navigator.navigateTo(SettingsUpdateRoute)
                        },
                    ) {
                        Text("View update")
                    }
                },
                dismissButton = {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = { onSkipStartupUpdate(availableStartupUpdate.tagName) }) {
                            Text("Skip")
                        }
                        TextButton(onClick = onDismissStartupUpdate) {
                            Text("Later")
                        }
                    }
                },
            )
        }
        SnackbarHost(
            hostState = shellSnackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = bottomOverlapPadding + 72.dp),
        )

        if (browserAiState.isSheetVisible) {
            VedicBrowserInlineAiSheet(
                state = browserAiState,
                onDismiss = { browserAiViewModel.dismiss() },
                onSelectPreset = { browserAiViewModel.runPreset(it) },
                onAskQuestion = { browserAiViewModel.askCustomQuestion(it) },
                onStop = { browserAiViewModel.stopStreaming() },
                onNewChat = { browserAiViewModel.startNewChat() },
                onGrantCloudConsent = { browserAiViewModel.grantCloudConsent() },
                onSelectLanguage = { browserAiViewModel.setResponseLanguage(it) },
                onToggleCrossCheckScriptures = { browserAiViewModel.setCrossCheckScripturesEnabled(it) },
                onOpenAiSettings = {
                    browserAiViewModel.dismiss()
                    navigator.navigateTo(SettingsAiRoute)
                },
                onSaveToNotes = { browserAiViewModel.saveCurrentSummaryToNotes() },
                onOpenSavedNote = { noteId ->
                    navigator.navigateTo(NoteEditorRoute(noteId = noteId))
                },
                onOpenVerseInReader = { scriptureId, urn ->
                    navigator.navigateTo(ReaderRoute(scriptureId, urn))
                },
                onContinueInVedicAi = {
                    browserAiViewModel.buildContinueInAiContext()?.let { launchContext ->
                        browserAiViewModel.closeForHistory()
                        navigator.openAiWithContext(launchContext)
                    }
                },
                onOpenHistory = {
                    browserAiViewModel.closeForHistory()
                    navigator.openAiWithContext(PendingAiLaunchContext(openHistory = true))
                },
            )
        }
    }
}

// The sampled spring value can overshoot even though its targets are in 0..1.
internal fun bottomNavigationOverlapPadding(basePadding: Dp, hiddenFraction: Float): Dp {
    val safeBase = basePadding.coerceAtLeast(0.dp)
    val safeHidden = if (hiddenFraction.isFinite()) hiddenFraction.coerceIn(0f, 1f) else 0f
    return (safeBase * (1f - safeHidden)).coerceAtLeast(0.dp)
}

private fun SettingsCategory.toRoute(): NavKey = when (this) {
    SettingsCategory.APPEARANCE -> SettingsAppearanceRoute
    SettingsCategory.DESIGN_NAVIGATION -> SettingsDesignNavigationRoute
    SettingsCategory.BROWSER_SETTINGS -> SettingsBrowserRoute()
    SettingsCategory.READING_PREFERENCES -> SettingsReadingPreferencesRoute
    SettingsCategory.LANGUAGE_SCRIPT -> SettingsLanguageScriptRoute
    SettingsCategory.VEDIC_AI -> SettingsAiRoute
    SettingsCategory.APP_ICON -> SettingsAppIconRoute
    SettingsCategory.NOTIFICATIONS_WIDGETS -> SettingsNotificationsWidgetsRoute
    SettingsCategory.DOWNLOADS_STORAGE -> SettingsDownloadsStorageRoute
    SettingsCategory.PRIVACY_SECURITY -> SettingsPrivacySecurityRoute
    SettingsCategory.BACKUP_RESTORE -> SettingsBackupRestoreRoute
    SettingsCategory.ACCESSIBILITY -> SettingsAccessibilityRoute
    SettingsCategory.ABOUT_VEDIC -> SettingsAboutRoute
}
