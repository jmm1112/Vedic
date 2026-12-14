package app.eddy.browser.settings

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import app.eddy.browser.R
import app.eddy.browser.data.models.CloseTabBehavior
import app.eddy.browser.data.models.DownloadLocation
import app.eddy.browser.data.models.ExternalLinks
import app.eddy.browser.data.models.HomepageMode
import app.eddy.browser.data.models.Settings
import app.eddy.browser.data.models.TabLayout
import app.eddy.browser.data.models.UserAgentMode
import app.eddy.browser.ui.animation.spatialSpring
import app.eddy.browser.ui.components.ConfirmDialog
import app.eddy.browser.ui.components.EddyIconButton
import app.eddy.browser.ui.components.ScreenScaffold
import app.eddy.browser.ui.components.SearchField
import app.eddy.browser.ui.components.TextInputDialog
import app.eddy.browser.util.readTextCapped
import app.eddy.browser.util.str
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    vm: EddySettingsController,
    settings: Settings,
    onExitSettings: () -> Unit,
    onOpenVedicAppearance: (() -> Unit)? = null,
    rootTitle: String = str(R.string.settings),
) {
    val page = vm.settingsStack.lastOrNull()
    val slide = spatialSpring<IntOffset>()
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    fun closeSearch() { searching = false; query = "" }
    BackHandler(enabled = searching && page == null) { closeSearch() }
    BackHandler(enabled = page != null) { vm.popSettingsPage() }
    ScreenScaffold(
        title = page?.title ?: rootTitle,
        onBack = {
            if (searching && page == null) closeSearch()
            else if (!vm.popSettingsPage()) onExitSettings()
        },
        actions = {
            if (page == null) {
                if (searching) EddyIconButton(Icons.Rounded.Close, str(R.string.close_search), ::closeSearch)
                else EddyIconButton(Icons.Rounded.Search, str(R.string.search_settings), { searching = true })
            }
        },
    ) { padding ->
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                // Pages are declared shallow-to-deep, so a higher ordinal means we are going deeper.
                val forward = (targetState?.ordinal ?: -1) > (initialState?.ordinal ?: -1)
                (slideInHorizontally(slide) { if (forward) it / 3 else -it / 3 } + fadeIn(tween(160))) togetherWith
                    (slideOutHorizontally(slide) { if (forward) -it / 3 else it / 3 } + fadeOut(tween(120))) using SizeTransform(clip = false)
            },
            label = "settingsPage",
            modifier = Modifier.padding(padding),
        ) { p ->
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(bottom = 24.dp)) {
                when (p) {
                    null -> RootPage(vm, searching, query) { query = it }
                    SettingsPage.GENERAL -> GeneralSettings(vm, settings)
                    SettingsPage.APPEARANCE -> AppearanceSettings(vm, settings, onOpenVedicAppearance)
                    SettingsPage.PRIVACY -> PrivacySettings(vm, settings)
                    SettingsPage.TABS -> TabSettings(vm, settings)
                    SettingsPage.ADVANCED -> AdvancedSettings(vm, settings)
                    SettingsPage.START_PAGE -> StartPageSettings(vm, settings)
                    SettingsPage.SITE_PERMISSIONS -> SitePermissionsSettings(vm)
                    SettingsPage.FILTER_LISTS -> FilterListsSettings(vm, settings)
                    SettingsPage.PRIVACY_REPORT -> PrivacyReport(vm, settings)
                    SettingsPage.CLEAR_BROWSING_DATA -> ClearBrowsingDataSettings(vm, settings)
                    SettingsPage.SEARCH_ENGINES -> SearchSettings(vm, settings)
                }
            }
        }
    }
}

@Composable
private fun RootPage(vm: EddySettingsController, searching: Boolean, query: String, onQuery: (String) -> Unit) {
    fun open(p: SettingsPage) = vm.settingsStack.add(p)
    if (searching) SearchField(query, onQuery, str(R.string.search_settings), Modifier.padding(top = 6.dp), autoFocus = true)
    if (searching && query.isNotBlank()) {
        val results = searchSettings(query)
        if (results.isEmpty()) {
            SettingsFootnote(str(R.string.no_settings_match, query.trim()))
        } else {
            SettingsGroup {
                results.forEachIndexed { i, entry ->
                    if (i > 0) GroupDivider()
                    NavRow(entry.title, { vm.settingsStack.addAll(entry.path) }, entry.where)
                }
            }
        }
        return
    }
    SettingsGroup {
        NavRow(str(R.string.general), { open(SettingsPage.GENERAL) }, str(R.string.search_homepage_links_downloads), Icons.Rounded.Settings)
        GroupDivider()
        NavRow(str(R.string.browser_interface), { open(SettingsPage.APPEARANCE) }, str(R.string.browser_interface_summary), Icons.Rounded.Palette)
        GroupDivider()
        NavRow(str(R.string.privacy_and_security), { open(SettingsPage.PRIVACY) }, str(R.string.blocking_cookies_permissions), Icons.Rounded.Security)
        GroupDivider()
        NavRow(str(R.string.tabs_2), { open(SettingsPage.TABS) }, str(R.string.restore_layout_closing), Icons.Rounded.Tab)
        GroupDivider()
        NavRow(str(R.string.advanced), { open(SettingsPage.ADVANCED) }, str(R.string.user_agent_developer), Icons.Rounded.Build)
    }
}

@Composable
private fun GeneralSettings(vm: EddySettingsController, s: Settings) {
    var editHome by remember { mutableStateOf(false) }
    SettingsGroup(str(R.string.search)) {
        NavRow(str(R.string.default_search_engine), { vm.settingsStack.add(SettingsPage.SEARCH_ENGINES) }, s.searchEngine.name, Icons.Rounded.Search)
        GroupDivider()
        SwitchRow(str(R.string.search_suggestions), s.searchSuggestions, { v -> vm.launchSettings { it.copy(searchSuggestions = v) } }, str(R.string.sends_what_you_type_to, s.searchEngine.name))
    }
    SettingsGroup(str(R.string.browsing)) {
        ChoiceRow(str(R.string.new_tab_opens), HomepageMode.entries, s.homepageMode, { if (it == HomepageMode.HOME) str(R.string.start_page) else str(R.string.custom_page) }, { v -> vm.launchSettings { it.copy(homepageMode = v) } })
        if (s.homepageMode == HomepageMode.CUSTOM) {
            GroupDivider()
            ActionRow(str(R.string.custom_page), { editHome = true }, s.homepageUrl.ifBlank { str(R.string.not_set) })
        }
        GroupDivider()
        ChoiceRow(
            str(R.string.open_links_in_other_apps), ExternalLinks.entries, s.externalLinks,
            { when (it) { ExternalLinks.ASK -> str(R.string.ask_first); ExternalLinks.ALWAYS -> str(R.string.always); ExternalLinks.NEVER -> str(R.string.never) } },
            { v -> vm.launchSettings { it.copy(externalLinks = v) } },
        )
    }
    SettingsGroup(str(R.string.downloads)) {
        ChoiceRow(
            str(R.string.download_location), DownloadLocation.entries, s.downloadLocation,
            { if (it == DownloadLocation.DOWNLOADS) str(R.string.downloads) else "${str(R.string.downloads)}/${DownloadLocation.BROWSER_FOLDER_NAME}" },
            { v -> vm.launchSettings { it.copy(downloadLocation = v) } },
        )
        SwitchRow(str(R.string.download_with_another_app), s.externalDownloads, { v -> vm.launchSettings { it.copy(externalDownloads = v) } }, str(R.string.download_with_another_app_summary))
    }
    if (editHome) {
        TextInputDialog(str(R.string.custom_page), s.homepageUrl, str(R.string.address), keyboardType = KeyboardType.Uri, onDismiss = { editHome = false }) { v ->
            vm.launchSettings { it.copy(homepageUrl = v) }
            editHome = false
        }
    }
}

@Composable
private fun TabSettings(vm: EddySettingsController, s: Settings) {
    SettingsGroup(str(R.string.behavior)) {
        SwitchRow(str(R.string.restore_tabs_on_launch), s.restoreTabs, { v -> vm.launchSettings { it.copy(restoreTabs = v) } }, str(R.string.eddy_does_not_restore_incognito_tabs))
        GroupDivider()
        SwitchRow(str(R.string.switch_to_tabs_opened_by_links), s.switchToNewTabs, { v -> vm.launchSettings { it.copy(switchToNewTabs = v) } }, str(R.string.when_off_they_open_in_the_background))
        GroupDivider()
        ChoiceRow(str(R.string.tab_switcher_layout), TabLayout.entries, s.tabLayout, { layout ->
            str(when (layout) {
                TabLayout.GRID -> R.string.grid
                TabLayout.LIST -> R.string.list
                TabLayout.COMPACT -> R.string.compact_list
            })
        }, { v -> vm.launchSettings { it.copy(tabLayout = v) } })
        GroupDivider()
        ChoiceRow(
            str(R.string.after_closing_a_tab_show), CloseTabBehavior.entries, s.closeTabBehavior,
            { if (it == CloseTabBehavior.ADJACENT) str(R.string.the_neighbouring_tab) else str(R.string.the_most_recently_used_tab) },
            { v -> vm.launchSettings { it.copy(closeTabBehavior = v) } },
        )
    }
}

@Composable
private fun AdvancedSettings(vm: EddySettingsController, s: Settings) {
    var editUa by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val json = vm.store.exportJson()
            runCatching { withContext(Dispatchers.IO) { context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) } ?: error("no stream") } }
                .onSuccess { vm.snackbar(str(R.string.settings_exported)) }.onFailure { vm.snackbar(str(R.string.export_failed)) }
        }
    }
    val import = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri ?: return@rememberLauncherForActivityResult
        scope.launch {
            val text = runCatching { withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)?.readTextCapped() } }.getOrNull()
            when {
                text == null -> vm.snackbar(str(R.string.could_not_read_the_file_files_over_16_mb))
                vm.store.importJson(text) -> vm.snackbar(str(R.string.settings_imported))
                else -> vm.snackbar(str(R.string.not_an_eddy_settings_file))
            }
        }
    }
    SettingsGroup(str(R.string.compatibility)) {
        ChoiceRow(
            str(R.string.user_agent), UserAgentMode.entries, s.userAgentMode,
            { when (it) { UserAgentMode.DEFAULT -> str(R.string.mobile_default); UserAgentMode.DESKTOP -> str(R.string.desktop_site_everywhere); UserAgentMode.CUSTOM -> str(R.string.custom) } },
            { v -> vm.launchSettings { it.copy(userAgentMode = v) } },
        )
        if (s.userAgentMode == UserAgentMode.CUSTOM) {
            GroupDivider()
            ActionRow(str(R.string.custom_user_agent), { editUa = true }, s.customUserAgent.ifBlank { str(R.string.not_set_uses_mobile_default) })
        }
    }
    SettingsGroup(str(R.string.back_up)) {
        ActionRow(str(R.string.export_settings), { export.launch("vedic-browser-settings.json") }, str(R.string.export_settings_hint))
        GroupDivider()
        ActionRow(str(R.string.import_settings), { import.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }, str(R.string.import_settings_hint))
    }
    SettingsGroup(str(R.string.developer)) {
        SwitchRow(str(R.string.web_debugging), s.webDebugging, { v -> vm.launchSettings { it.copy(webDebugging = v) } }, str(R.string.web_debugging_hint))
        GroupDivider()
        ActionRow(str(R.string.app_logs), vm::viewAppLogs, str(R.string.recent_log_output_from_eddy_for_bug_repo))
        GroupDivider()
        ActionRow(str(R.string.reset_all_settings), { confirmReset = true }, str(R.string.restores_defaults_bookmarks_and_history))
    }
    if (editUa) TextInputDialog(str(R.string.custom_user_agent), s.customUserAgent, str(R.string.user_agent_string), onDismiss = { editUa = false }) { v -> vm.launchSettings { it.copy(customUserAgent = v) }; editUa = false }
    if (confirmReset) {
        ConfirmDialog(str(R.string.reset_all_settings_2), str(R.string.eddy_restores_every_setting_to_its_defau), str(R.string.reset_2), { confirmReset = false }) {
            confirmReset = false
            vm.launchSettings { Settings(shortcuts = it.shortcuts, onboardingCompleted = it.onboardingCompleted, discordAnnounced = it.discordAnnounced, changelogSeen = it.changelogSeen) }
        }
    }
}
