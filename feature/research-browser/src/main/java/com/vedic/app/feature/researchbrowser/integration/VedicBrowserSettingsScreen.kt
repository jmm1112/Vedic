package com.vedic.app.feature.researchbrowser.integration

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.eddy.browser.R
import app.eddy.browser.browser.SourceScreenContent
import app.eddy.browser.passwords.PasswordsScreenContent
import app.eddy.browser.settings.EddySettingsViewModel
import app.eddy.browser.settings.SettingsScreen
import app.eddy.browser.ui.components.LocalFavicons
import app.eddy.browser.ui.theme.EddyTheme
import app.eddy.browser.ui.theme.LocalEddySecureScreenCallback
import app.eddy.browser.util.str

/**
 * Hosts Eddy Browser's complete functional settings inside `Vedic -> Settings -> Browser Settings`.
 *
 * Uses [EddySettingsViewModel] so opening Browser Settings NEVER creates a WebView or starts tabs,
 * while reading and writing the exact same live [app.eddy.browser.data.preferences.SettingsStore]
 * and Room database used by Research Browser.
 */
@Composable
fun VedicBrowserSettingsScreen(
    initialPageName: String? = null,
    onBack: () -> Unit,
    onOpenVedicAppearance: () -> Unit,
    onOpenSiteInBrowser: ((String) -> Unit)? = null,
    onSecureScreenChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val vm: EddySettingsViewModel = viewModel()
    val settings by vm.settingsState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val favicons = remember(context) { EddyRuntimeHost.container(context).favicons }

    LaunchedEffect(Unit) {
        VedicBrowserDataMigrator.migrateOnceAsync(
            context.applicationContext,
            EddyRuntimeHost.container(context),
        )
    }
    LaunchedEffect(initialPageName) {
        vm.applyInitialPage(initialPageName)
    }
    LaunchedEffect(vm) {
        vm.snackbars.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = msg.text,
                actionLabel = msg.actionLabel,
                duration = if (msg.actionLabel != null) SnackbarDuration.Long else SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) msg.action?.invoke()
        }
    }

    val showingOverlay = vm.showPasswordsOverlay || vm.openLogs != null
    BackHandler(enabled = showingOverlay) {
        vm.popSettingsPage()
    }

    ProvideVedicEddyAppearance {
        CompositionLocalProvider(
            LocalFavicons provides favicons,
            LocalEddySecureScreenCallback provides onSecureScreenChanged,
        ) {
            EddyTheme(settings = settings, incognito = false) {
                Box(
                    modifier = modifier
                        .fillMaxSize()
                        .testTag("vedic_browser_settings_root"),
                ) {
                    when {
                        vm.openLogs != null -> {
                            SourceScreenContent(
                                open = vm.openLogs!!,
                                onBack = { vm.closeLogs() },
                                onCopy = { vm.copyLogs() },
                            )
                        }
                        vm.showPasswordsOverlay -> {
                            PasswordsScreenContent(
                                passwords = vm.passwords,
                                unlocked = vm.passwordsUnlocked,
                                onUnlockedChange = { vm.passwordsUnlocked = it },
                                onBack = {
                                    vm.showPasswordsOverlay = false
                                    vm.passwordsUnlocked = false
                                },
                                onSnackbar = { vm.snackbar(it) },
                                onCopySecret = vm::copySecret,
                                onOpenSite = onOpenSiteInBrowser,
                                restoreSecureOnDispose = { false },
                            )
                        }
                        else -> {
                            SettingsScreen(
                                vm = vm,
                                settings = settings,
                                onExitSettings = onBack,
                                onOpenVedicAppearance = onOpenVedicAppearance,
                                rootTitle = str(R.string.vedic_browser_name) + " " + str(R.string.settings),
                            )
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) { data ->
                        Snackbar(snackbarData = data)
                    }
                }
            }
        }
    }
}
