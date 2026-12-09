package com.vedic.app.core.ui

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebSettings
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.vedic.app.core.designsystem.LocalVedicFloatingNavBottomPadding
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONTokener
import java.io.File
import java.util.UUID

private data class PendingClosedBrowserTab(
    val tab: BrowserTabState,
    val index: Int,
    val wasActive: Boolean,
    val webView: WebView?,
)

/**
 * Full-featured, multi-tab, theme-aware Vedic Research Browser.
 *
 * Capabilities:
 * - Multi-tab browsing + Incognito Mode with optional Chrome-exact biometric/PIN screen lock
 * - Inline Vedic AI page research sheet (Summarize, Key Takeaways, Cross-Check Scriptures, Q&A)
 * - Browser Settings panel with upgraded Force Dark (AMOLED #000000) DOM/CSS observer engine,
 *   customizable Clean / Minimal / Research Hub home styles, and default/custom Search Engines
 * - Firefox-style inline Search Engine dropdown right inside the Search Bar & Omnibox
 * - Tab Switcher with `+` action, horizontal swipe-to-close with 5-second Undo notification
 * - Live OkHttp Download Manager (speed, ETA, pause/resume/retry) + built-in Photo, Media3 Video,
 *   PDF (`PdfRenderer`), Word (`.docx`), Excel (`.xlsx`/`.csv`), PowerPoint (`.pptx`), & Code/Text Viewers
 * - Browsing History + Search History with granular clear options (Today, This Week, This Month, All Time)
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VedicInAppBrowserScreen(
    initialUrl: String,
    initialTitle: String? = null,
    isEmbeddedTopLevelTab: Boolean = false,
    aiBridge: BrowserAiBridge = BrowserAiBridge.Unconfigured,
    hasDeviceSecurityAvailable: () -> Boolean = { true },
    onAuthenticateDevice: (title: String, subtitle: String, onSuccess: () -> Unit, onFailure: () -> Unit) -> Unit = { _, _, onSuccess, _ ->
        onSuccess()
    },
    onIncognitoSecurityChanged: (isProtected: Boolean) -> Unit = {},
    onBack: () -> Unit,
    onSavePageToNote: (title: String, url: String, excerpt: String, onSaved: (noteId: String) -> Unit) -> Unit,
    onOpenSavedNote: (noteId: String) -> Unit = {},
    onOpenAiWorkspace: () -> Unit = {},
    onOpenScriptureCitation: (scriptureId: String, passageUrn: String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val themeConfig = LocalVedicThemeConfig.current
    val embeddedBottomPadding = if (isEmbeddedTopLevelTab) LocalVedicFloatingNavBottomPadding.current else 0.dp
    val systemDark = isSystemInDarkTheme()
    val isDarkAppTheme = themeConfig.isDarkEffective(systemDark)
    val isAmoledAppTheme = themeConfig.isAmoledEffective(systemDark)
    val cs = MaterialTheme.colorScheme
    var defaultUserAgent by remember { mutableStateOf("") }

    val persistenceStore = remember(context) { BrowserPersistenceStore(context) }
    val shieldStore = remember(context) { VedicShieldPersistenceStore(context) }
    var browserPrefs by remember { mutableStateOf(BrowserPreferences()) }
    var hasUserEditedPrefs by remember { mutableStateOf(false) }
    var shieldConfig by remember { mutableStateOf(VedicShieldConfig()) }
    var shieldStats by remember { mutableStateOf(VedicShieldStats()) }
    val sessionBlockedByHost = remember { mutableStateMapOf<String, Int>() }
    val latestShieldConfig by rememberUpdatedState(shieldConfig)

    fun updateBrowserPrefs(next: BrowserPreferences) {
        hasUserEditedPrefs = true
        browserPrefs = next
        coroutineScope.launch(Dispatchers.IO) { persistenceStore.savePreferences(next) }
    }

    fun updateShieldConfig(next: VedicShieldConfig) {
        shieldConfig = next
        coroutineScope.launch(Dispatchers.IO) { shieldStore.saveConfig(next) }
    }

    fun recordShieldBlockedEvent(kind: VedicShieldBlockKind, pageUrl: String) {
        val host = VedicShieldEngine.normalizeHost(pageUrl)
        coroutineScope.launch(Dispatchers.Main.immediate) {
            val nextStats = shieldStats.increment(kind)
            shieldStats = nextStats
            if (host.isNotEmpty()) {
                sessionBlockedByHost[host] = (sessionBlockedByHost[host] ?: 0) + 1
            }
            withContext(Dispatchers.IO) { shieldStore.saveStats(nextStats) }
        }
    }

    val effectiveForceDark = browserPrefs.forceDarkWebsites ?: isDarkAppTheme
    val effectiveAmoledWeb = effectiveForceDark && (browserPrefs.forceDarkAmoled || isAmoledAppTheme)
    val latestForceDark by rememberUpdatedState(effectiveForceDark)
    val latestAmoledWeb by rememberUpdatedState(effectiveAmoledWeb)

    val downloadController = remember(context) { BrowserDownloadController(context, coroutineScope) }
    var pendingExportItem by remember { mutableStateOf<BrowserDownloadItem?>(null) }
    val exportDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*"),
    ) { destUri ->
        val item = pendingExportItem
        pendingExportItem = null
        if (destUri != null && item != null) {
            coroutineScope.launch {
                val exported = withContext(Dispatchers.IO) {
                    runCatching {
                        val src = File(item.localPath)
                        if (!src.exists()) return@runCatching false
                        context.contentResolver.openOutputStream(destUri)?.use { out ->
                            src.inputStream().use { inp -> inp.copyTo(out) }
                        }
                        true
                    }.getOrDefault(false)
                }
                if (exported) {
                    downloadController.openExternalDownloadedFile(context, item)
                }
            }
        }
    }

    val safeInitialUrl = remember(initialUrl) {
        initialUrl.trim().takeIf { it.isNotEmpty() }?.let { normalizeSafeBrowserUrl(it) } ?: ""
    }
    val initialTab = remember(safeInitialUrl, initialTitle) {
        if (safeInitialUrl.isEmpty()) {
            BrowserTabState(title = "New Tab", isNewTabPage = true)
        } else {
            BrowserTabState(
                url = safeInitialUrl,
                title = initialTitle?.takeIf { it.isNotBlank() } ?: extractBrowserHost(safeInitialUrl),
                isNewTabPage = false,
                isLoading = true,
            )
        }
    }
    val restoredSession = remember(isEmbeddedTopLevelTab) {
        isEmbeddedTopLevelTab &&
            VedicBrowserSessionHolder.initialized &&
            VedicBrowserSessionHolder.tabs.isNotEmpty()
    }
    val tabs = remember(restoredSession) {
        mutableStateListOf<BrowserTabState>().apply {
            if (restoredSession) {
                addAll(VedicBrowserSessionHolder.tabs)
            } else {
                add(initialTab)
            }
        }
    }
    var activeTabId by remember(restoredSession) {
        mutableStateOf(
            if (restoredSession) VedicBrowserSessionHolder.activeTabId else initialTab.id,
        )
    }
    val webViews = remember { mutableStateMapOf<String, WebView>() }

    // Closed-tab 5-second undo queue
    var pendingClosedTab by remember { mutableStateOf<PendingClosedBrowserTab?>(null) }
    var undoExpiryJob by remember { mutableStateOf<Job?>(null) }

    // Persisted Bookmarks, Browsing History & Search History (loaded cleanly off Main thread)
    val bookmarks = remember {
        mutableStateListOf<BrowserBookmark>().apply {
            addAll(VEDIC_QUICK_LINKS)
        }
    }
    val history = remember { mutableStateListOf<BrowserHistoryEntry>() }
    val searchHistory = remember { mutableStateListOf<BrowserSearchHistoryEntry>() }
    var webViewInitRetryCounter by remember { mutableIntStateOf(0) }

    LaunchedEffect(persistenceStore, shieldStore, downloadController) {
        val loaded = withContext(Dispatchers.IO) {
            Triple(
                persistenceStore.loadPreferences(),
                Triple(
                    persistenceStore.loadUserBookmarks(),
                    persistenceStore.loadBrowsingHistory(),
                    persistenceStore.loadSearchHistory(),
                ),
                shieldStore.loadConfig() to shieldStore.loadStats(),
            )
        }
        if (!hasUserEditedPrefs) {
            browserPrefs = loaded.first
        }
        bookmarks.clear()
        bookmarks.addAll(loaded.second.first)
        bookmarks.addAll(VEDIC_QUICK_LINKS)
        history.clear()
        history.addAll(loaded.second.second)
        searchHistory.clear()
        searchHistory.addAll(loaded.second.third)
        shieldConfig = loaded.third.first
        shieldStats = loaded.third.second
        downloadController.initializeFromDisk()
    }

    // Incognito biometric / device credential / custom passcode lock state
    var isIncognitoLocked by remember(restoredSession) {
        mutableStateOf(
            if (restoredSession) VedicBrowserSessionHolder.isIncognitoLocked else false,
        )
    }
    var authFailureMessage by remember { mutableStateOf<String?>(null) }
    var isUnlockPromptInFlight by remember { mutableStateOf(false) }
    var autoPromptCycleId by remember { mutableIntStateOf(0) }
    var promptedLockKey by remember { mutableStateOf<String?>(null) }
    var showSetPinDialog by remember { mutableStateOf(false) }
    var pendingEnableLockAfterPin by remember { mutableStateOf(false) }
    var showVerifyPinDialog by remember { mutableStateOf(false) }
    var verifyPinTitle by remember { mutableStateOf("Unlock Incognito") }
    var pendingPinSuccessAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var reopenSettingsAfterPinDialog by remember { mutableStateOf(false) }

    // Sheets & overlays
    var isEditingUrl by remember { mutableStateOf(false) }
    var addressInput by remember { mutableStateOf(initialTab.url) }
    var showTabSwitcher by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showBookmarksHistorySheet by remember { mutableStateOf(false) }
    var showBrowserSettingsSheet by remember { mutableStateOf(false) }
    var showShieldSheet by remember { mutableStateOf(false) }
    var focusCustomSearchEngineInSettings by remember { mutableStateOf(false) }
    var showDownloadsSheet by remember { mutableStateOf(false) }
    var activeViewerItem by remember { mutableStateOf<BrowserDownloadItem?>(null) }

    // Inline Vedic AI sheet state
    var showAiSheet by remember { mutableStateOf(false) }
    var aiProviderLabel by remember { mutableStateOf("Vedic AI") }
    var aiIsLocalOnly by remember { mutableStateOf(false) }
    var aiPageExcerpt by remember { mutableStateOf("") }
    var aiSelectedAction by remember { mutableStateOf(BrowserAiResearchAction.SUMMARIZE_PAGE) }
    var aiLastQuestion by remember { mutableStateOf("") }
    var aiStreaming by remember { mutableStateOf(false) }
    var aiResponseMarkdown by remember { mutableStateOf("") }
    var aiCitations by remember { mutableStateOf<List<BrowserAiCitation>>(emptyList()) }
    var aiError by remember { mutableStateOf<String?>(null) }
    var aiRequiresCloudConsent by remember { mutableStateOf(false) }
    var aiStreamJob by remember { mutableStateOf<Job?>(null) }

    // Find in page
    var showFindBar by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var findActiveOrdinal by remember { mutableIntStateOf(0) }
    var findTotalMatches by remember { mutableIntStateOf(0) }

    // Feedback banners
    var isSavingNote by remember { mutableStateOf(false) }
    var savedNoteId by remember { mutableStateOf<String?>(null) }
    var transientMessage by remember { mutableStateOf<String?>(null) }

    val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
    val activeWebView = webViews[activeTab.id]
    val isIncognitoMode = activeTab.isIncognito
    val isCurrentPageBookmarked = !activeTab.isNewTabPage && bookmarks.any { it.url == activeTab.url }
    val activeDownloadsCount = downloadController.items.count {
        it.status == BrowserDownloadStatus.DOWNLOADING || it.status == BrowserDownloadStatus.QUEUED
    }

    val isBrowserDarkUi = effectiveForceDark || isIncognitoMode || isDarkAppTheme
    val isBrowserAmoledUi = isBrowserDarkUi && (effectiveAmoledWeb || isAmoledAppTheme)

    val surfaceBgColor = when {
        isIncognitoMode && isBrowserAmoledUi -> Color.Black
        isIncognitoMode -> Color(0xFF14131A)
        isBrowserAmoledUi -> Color.Black
        isBrowserDarkUi -> Color(0xFF111114)
        else -> cs.background
    }
    val chromeBgColor = when {
        isIncognitoMode && isBrowserAmoledUi -> Color.Black
        isIncognitoMode -> Color(0xFF1D1A28)
        isBrowserAmoledUi -> Color.Black
        isBrowserDarkUi -> Color(0xFF151419)
        else -> cs.surfaceContainerLow
    }
    val browserInk = when {
        isIncognitoMode -> Color(0xFFF3EFF7)
        isBrowserDarkUi -> Color(0xFFF3EDE6)
        else -> cs.onSurface
    }
    val browserMutedInk = when {
        isIncognitoMode -> Color(0xFFCBC4D6)
        isBrowserDarkUi -> Color(0xFFB7AFA5)
        else -> cs.onSurfaceVariant
    }
    val browserAccentInk = when {
        isIncognitoMode -> Color(0xFFD0BCFF)
        isBrowserDarkUi && !isDarkAppTheme -> Color(0xFFFFB68B)
        else -> cs.primary
    }
    val omniboxBgColor = when {
        isIncognitoMode -> Color(0xFF282238)
        isBrowserAmoledUi -> Color(0xFF121216)
        isBrowserDarkUi -> Color(0xFF201F26)
        else -> cs.surfaceContainerHigh
    }
    val dividerColor = if (isBrowserDarkUi) {
        Color(0xFF2B2B34)
    } else {
        cs.outlineVariant.copy(alpha = 0.4f)
    }
    val webViewBgArgb = remember(effectiveForceDark, isBrowserAmoledUi, isIncognitoMode, surfaceBgColor) {
        when {
            effectiveForceDark && isBrowserAmoledUi -> Color.Black.toArgb()
            effectiveForceDark -> Color(0xFF121212).toArgb()
            isIncognitoMode -> Color(0xFF14131A).toArgb()
            else -> surfaceBgColor.toArgb()
        }
    }

    fun openSetPinModal(
        enableLockAfterSave: Boolean,
        onVerifiedAfterSave: (() -> Unit)? = null,
    ) {
        if (showBrowserSettingsSheet) {
            reopenSettingsAfterPinDialog = true
            showBrowserSettingsSheet = false
        }
        pendingEnableLockAfterPin = enableLockAfterSave
        pendingPinSuccessAction = onVerifiedAfterSave
        showSetPinDialog = true
    }

    fun openVerifyPinModal(
        title: String,
        onVerified: () -> Unit,
    ) {
        if (showBrowserSettingsSheet) {
            reopenSettingsAfterPinDialog = true
            showBrowserSettingsSheet = false
        }
        verifyPinTitle = title
        pendingPinSuccessAction = onVerified
        showVerifyPinDialog = true
    }

    fun launchIncognitoAuthChallenge(
        title: String,
        subtitle: String,
        onVerified: () -> Unit,
    ) {
        if (browserPrefs.hasCustomIncognitoPin) {
            openVerifyPinModal(title = title, onVerified = onVerified)
            return
        }
        if (!hasDeviceSecurityAvailable()) {
            authFailureMessage = "No device lock found — create an Incognito passcode"
            openSetPinModal(enableLockAfterSave = false, onVerifiedAfterSave = onVerified)
            return
        }
        if (isUnlockPromptInFlight) return
        isUnlockPromptInFlight = true
        onAuthenticateDevice(
            title,
            subtitle,
            {
                isUnlockPromptInFlight = false
                authFailureMessage = null
                onVerified()
            },
            {
                isUnlockPromptInFlight = false
                authFailureMessage = "Verify fingerprint, PIN, or password to unlock Incognito"
            },
        )
    }

    fun handleToggleIncognitoLock(enabled: Boolean) {
        if (enabled) {
            if (!hasDeviceSecurityAvailable() && !browserPrefs.hasCustomIncognitoPin) {
                openSetPinModal(enableLockAfterSave = true, onVerifiedAfterSave = null)
                return
            }
            launchIncognitoAuthChallenge(
                title = "Enable Incognito Lock",
                subtitle = "Verify fingerprint, face, or password to lock Incognito tabs",
                onVerified = {
                    updateBrowserPrefs(browserPrefs.copy(lockIncognitoWhenLeaving = true))
                    transientMessage = "Incognito lock enabled"
                },
            )
        } else {
            launchIncognitoAuthChallenge(
                title = "Disable Incognito Lock",
                subtitle = "Verify to turn off Incognito lock",
                onVerified = {
                    updateBrowserPrefs(browserPrefs.copy(lockIncognitoWhenLeaving = false))
                    isIncognitoLocked = false
                    authFailureMessage = null
                    transientMessage = "Incognito lock turned off"
                },
            )
        }
    }

    fun lockIncognitoSessionNow() {
        if (tabs.any { it.isIncognito }) {
            isIncognitoLocked = true
            promptedLockKey = null
            autoPromptCycleId++
            isEditingUrl = false
            showFindBar = false
        }
    }

    LaunchedEffect(isIncognitoLocked) {
        if (!isIncognitoLocked) {
            promptedLockKey = null
            authFailureMessage = null
        }
    }

    val hasBlockingModalOpen =
        showTabSwitcher || showBrowserSettingsSheet || showVerifyPinDialog || showSetPinDialog
    val shouldAutoPromptUnlock =
        activeTab.isIncognito && isIncognitoLocked && !hasBlockingModalOpen
    LaunchedEffect(shouldAutoPromptUnlock, activeTab.id, autoPromptCycleId) {
        if (!shouldAutoPromptUnlock) return@LaunchedEffect
        val currentKey = "${activeTab.id}#$autoPromptCycleId"
        if (promptedLockKey != currentKey) {
            promptedLockKey = currentKey
            launchIncognitoAuthChallenge(
                title = "Unlock Incognito",
                subtitle = "Verify fingerprint, face, or password to enter Incognito",
                onVerified = { isIncognitoLocked = false },
            )
        }
    }

    // Protect Incognito screens with FLAG_SECURE & re-lock on leaving Vedic / Browser tab
    LaunchedEffect(activeTab.isIncognito, isIncognitoLocked) {
        onIncognitoSecurityChanged(activeTab.isIncognito)
    }
    val latestPrefs by rememberUpdatedState(browserPrefs)
    val latestIsUnlockInFlight by rememberUpdatedState(isUnlockPromptInFlight)
    DisposableEffect(lifecycleOwner, isEmbeddedTopLevelTab) {
        val observer = LifecycleEventObserver { _, event ->
            val hasIncognito = tabs.any { it.isIncognito }
            if (event == Lifecycle.Event.ON_STOP &&
                latestPrefs.lockIncognitoWhenLeaving &&
                hasIncognito &&
                !latestIsUnlockInFlight
            ) {
                isIncognitoLocked = true
                if (isEmbeddedTopLevelTab) {
                    VedicBrowserSessionHolder.isIncognitoLocked = true
                }
            } else if (event == Lifecycle.Event.ON_START &&
                isIncognitoLocked &&
                tabs.any { it.isIncognito } &&
                !latestIsUnlockInFlight
            ) {
                autoPromptCycleId++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (isEmbeddedTopLevelTab) {
                val shouldLockOnExit =
                    latestPrefs.lockIncognitoWhenLeaving && tabs.any { it.isIncognito }
                VedicBrowserSessionHolder.tabs = tabs.toMutableList()
                VedicBrowserSessionHolder.activeTabId = activeTabId
                VedicBrowserSessionHolder.isIncognitoLocked = isIncognitoLocked || shouldLockOnExit
                VedicBrowserSessionHolder.initialized = true
            }
            val orphanedWebViews = webViews.values.toList()
            webViews.clear()
            orphanedWebViews.forEach { wv ->
                runCatching {
                    (wv.parent as? ViewGroup)?.removeView(wv)
                    wv.stopLoading()
                    wv.destroy()
                }
            }
        }
    }

    fun updateTab(tabId: String, transform: (BrowserTabState) -> BrowserTabState) {
        val idx = tabs.indexOfFirst { it.id == tabId }
        if (idx >= 0) {
            tabs[idx] = transform(tabs[idx])
        }
    }

    fun recordHistory(title: String, url: String) {
        if (!isAllowedWebScheme(url)) return
        val latest = history.firstOrNull()
        if (latest?.url == url) return
        history.add(0, BrowserHistoryEntry(title = title.ifBlank { extractBrowserHost(url) }, url = url))
        if (history.size > 200) {
            history.removeAt(history.lastIndex)
        }
        persistenceStore.saveBrowsingHistory(history)
    }

    fun recordSearchQuery(rawQuery: String, engineId: String) {
        val cleaned = rawQuery.trim()
        if (cleaned.isEmpty()) return
        searchHistory.removeAll { it.query.equals(cleaned, ignoreCase = true) }
        searchHistory.add(0, BrowserSearchHistoryEntry(query = cleaned, engineId = engineId))
        if (searchHistory.size > 200) {
            searchHistory.removeAt(searchHistory.lastIndex)
        }
        persistenceStore.saveSearchHistory(searchHistory)
    }

    fun destroyWebViewNow(wv: WebView?) {
        if (wv != null) {
            runCatching {
                (wv.parent as? ViewGroup)?.removeView(wv)
                wv.stopLoading()
                wv.destroy()
            }
        }
    }

    fun openBlankNewTab(incognito: Boolean = false) {
        val enteringFromOutside = !activeTab.isIncognito || tabs.none { it.isIncognito }
        val newTab = BrowserTabState(
            id = UUID.randomUUID().toString(),
            url = "",
            title = if (incognito) "Incognito" else "New Tab",
            isNewTabPage = true,
            isIncognito = incognito,
        )
        tabs.add(newTab)
        activeTabId = newTab.id
        addressInput = ""
        isEditingUrl = false
        showTabSwitcher = false
        showFindBar = false
        if (incognito) {
            if (browserPrefs.lockIncognitoWhenLeaving && enteringFromOutside) {
                isIncognitoLocked = true
                autoPromptCycleId++
                promptedLockKey = "${newTab.id}#$autoPromptCycleId"
                launchIncognitoAuthChallenge(
                    title = "Unlock Incognito",
                    subtitle = "Verify fingerprint, face, or password to enter Incognito",
                    onVerified = { isIncognitoLocked = false },
                )
            } else if (tabs.none { it.isIncognito }) {
                isIncognitoLocked = false
            }
        }
    }

    fun openUrlInNewTab(url: String, incognito: Boolean = activeTab.isIncognito, switchToTab: Boolean = true) {
        val safeUrl = normalizeSafeBrowserUrl(url, browserPrefs.activeSearchEngine())
        val enteringFromOutside = incognito && switchToTab && (!activeTab.isIncognito || tabs.none { it.isIncognito })
        val newTab = BrowserTabState(
            id = UUID.randomUUID().toString(),
            url = safeUrl,
            title = extractBrowserHost(safeUrl),
            isNewTabPage = false,
            isIncognito = incognito,
            isLoading = true,
        )
        tabs.add(newTab)
        if (switchToTab) {
            activeTabId = newTab.id
            addressInput = safeUrl
            isEditingUrl = false
            showTabSwitcher = false
            showFindBar = false
            if (enteringFromOutside && browserPrefs.lockIncognitoWhenLeaving) {
                isIncognitoLocked = true
                autoPromptCycleId++
                promptedLockKey = "${newTab.id}#$autoPromptCycleId"
                launchIncognitoAuthChallenge(
                    title = "Unlock Incognito",
                    subtitle = "Verify fingerprint, face, or password to enter Incognito",
                    onVerified = { isIncognitoLocked = false },
                )
            }
        }
    }

    fun closeTab(tabId: String) {
        val idx = tabs.indexOfFirst { it.id == tabId }
        if (idx < 0) return
        val closingTab = tabs[idx]
        val wasActive = activeTabId == tabId
        val detachedWv = webViews.remove(tabId)
        (detachedWv?.parent as? ViewGroup)?.removeView(detachedWv)

        // Finalize any older pending-close tab before holding this one
        undoExpiryJob?.cancel()
        destroyWebViewNow(pendingClosedTab?.webView)

        tabs.removeAt(idx)
        pendingClosedTab = PendingClosedBrowserTab(
            tab = closingTab,
            index = idx,
            wasActive = wasActive,
            webView = detachedWv,
        )

        if (closingTab.isIncognito && tabs.none { it.isIncognito }) {
            isIncognitoLocked = false
            scrubIncognitoSessionData(webViews.values)
        }

        if (tabs.isEmpty()) {
            openBlankNewTab(incognito = false)
        } else if (wasActive) {
            val nextIdx = (idx - 1).coerceIn(0, tabs.lastIndex)
            activeTabId = tabs[nextIdx].id
            addressInput = tabs[nextIdx].url
            showFindBar = false
        }

        undoExpiryJob = coroutineScope.launch {
            delay(5_000L)
            val expired = pendingClosedTab
            pendingClosedTab = null
            destroyWebViewNow(expired?.webView)
        }
    }

    fun undoLastClosedTab() {
        val pending = pendingClosedTab ?: return
        undoExpiryJob?.cancel()
        pendingClosedTab = null
        val targetIndex = pending.index.coerceIn(0, tabs.size)
        tabs.add(targetIndex, pending.tab)
        if (pending.webView != null) {
            webViews[pending.tab.id] = pending.webView
        }
        activeTabId = pending.tab.id
        addressInput = pending.tab.url
        if (pending.tab.isIncognito && browserPrefs.lockIncognitoWhenLeaving) {
            // keep current lock state as-is
        }
    }

    fun closeAllIncognitoTabs() {
        undoExpiryJob?.cancel()
        pendingClosedTab?.let {
            if (it.tab.isIncognito) {
                destroyWebViewNow(it.webView)
                pendingClosedTab = null
            }
        }
        val incognitoIds = tabs.filter { it.isIncognito }.map { it.id }
        incognitoIds.forEach { id ->
            destroyWebViewNow(webViews.remove(id))
        }
        tabs.removeAll { it.isIncognito }
        isIncognitoLocked = false
        scrubIncognitoSessionData(webViews.values)
        if (tabs.isEmpty()) {
            openBlankNewTab(incognito = false)
        } else if (tabs.none { it.id == activeTabId }) {
            val fallback = tabs.first()
            activeTabId = fallback.id
            addressInput = fallback.url
        }
        transientMessage = "Incognito tabs closed and session scrubbed"
    }

    val latestActiveTabUrl by rememberUpdatedState(activeTab.url)

    fun getOrCreateWebView(tab: BrowserTabState): WebView? {
        webViews[tab.id]?.let { return it }
        val created = createConfiguredBrowserWebViewOrNull(
            context = context,
            tabId = tab.id,
            initialUrl = if (tab.isNewTabPage) "" else tab.url,
            isIncognito = tab.isIncognito,
            initialDesktopMode = tab.isDesktopMode,
            initialTextZoom = tab.textZoomPercent,
            backgroundColorArgb = webViewBgArgb,
            shouldForceDark = { url ->
                latestShieldConfig.isForceDarkForSite(url.ifBlank { latestActiveTabUrl }, latestForceDark)
            },
            isAmoledNow = { latestAmoledWeb },
            currentShieldConfig = { latestShieldConfig },
            onShieldBlocked = ::recordShieldBlockedEvent,
            onTabStateChange = { id, transform -> updateTab(id, transform) },
            onRecordHistory = ::recordHistory,
            onOpenUrlInNewTab = { url, inc -> openUrlInNewTab(url, incognito = inc, switchToTab = true) },
            onStartDownload = { url, ua, disp, mime, len ->
                val started = downloadController.startDownload(url, ua, disp, mime, len)
                transientMessage = if (started != null) {
                    "Downloading ${started.fileName}…"
                } else {
                    "Blocked unsafe download link"
                }
            },
            onFindMatchesChanged = { tabId, activeOrdinal, totalMatches ->
                if (tabId == activeTabId) {
                    findActiveOrdinal = activeOrdinal
                    findTotalMatches = totalMatches
                }
            },
            onWebRendererCrashed = { crashedTabId ->
                coroutineScope.launch {
                    val dead = webViews.remove(crashedTabId)
                    (dead?.parent as? ViewGroup)?.removeView(dead)
                    updateTab(crashedTabId) { it.copy(isLoading = false) }
                    transientMessage = "Web renderer recovered cleanly"
                }
            },
        ) ?: return null
        if (!tab.isDesktopMode && defaultUserAgent.isEmpty()) {
            defaultUserAgent = runCatching { created.settings.userAgentString.orEmpty() }.getOrDefault("")
        }
        webViews[tab.id] = created
        return created
    }

    fun navigateActiveTab(rawInput: String) {
        val trimmed = rawInput.trim()
        val engine = browserPrefs.activeSearchEngine()
        if (!activeTab.isIncognito && isLikelySearchQuery(trimmed)) {
            recordSearchQuery(trimmed, engine.id)
        }
        val normalized = normalizeUserAddressOrSearch(trimmed, engine)
        val (targetUrl, upgradeKind) = VedicShieldEngine.cleanNavigationUrl(normalized, shieldConfig)
        if (upgradeKind != null) {
            recordShieldBlockedEvent(upgradeKind, targetUrl)
        }
        val tab = tabs.firstOrNull { it.id == activeTabId } ?: return
        isEditingUrl = false
        focusManager.clearFocus()
        savedNoteId = null
        addressInput = targetUrl
        updateTab(tab.id) {
            it.copy(
                url = targetUrl,
                title = extractBrowserHost(targetUrl),
                isNewTabPage = false,
                isLoading = true,
                progress = 10,
            )
        }
        val wv = getOrCreateWebView(tab.copy(url = targetUrl, isNewTabPage = false))
        if (wv != null && wv.url != targetUrl) {
            wv.loadUrl(targetUrl)
        }
    }

    fun runAiResearch(
        action: BrowserAiResearchAction,
        customQuestion: String,
        grantConsentNow: Boolean = false,
    ) {
        aiStreamJob?.cancel()
        aiSelectedAction = action
        aiLastQuestion = customQuestion
        aiError = null
        aiRequiresCloudConsent = false
        aiResponseMarkdown = ""
        aiCitations = emptyList()
        aiStreaming = true

        val request = BrowserAiRequest(
            action = action,
            pageTitle = activeTab.title,
            pageUrl = activeTab.url,
            pageExcerpt = aiPageExcerpt,
            customQuestion = customQuestion,
        )
        aiStreamJob = coroutineScope.launch {
            aiBridge.streamPageResearch(request, grantCloudConsentNow = grantConsentNow).collect { state ->
                when (state) {
                    is BrowserAiStreamState.Streaming -> {
                        aiResponseMarkdown = state.partialMarkdown
                    }
                    is BrowserAiStreamState.Completed -> {
                        aiStreaming = false
                        aiResponseMarkdown = state.fullMarkdown
                        aiCitations = state.citations
                    }
                    is BrowserAiStreamState.Error -> {
                        aiStreaming = false
                        aiError = state.message
                        aiRequiresCloudConsent = state.requiresCloudConsent
                    }
                }
            }
        }
    }

    fun openInlineAiForCurrentPage() {
        if (activeTab.isNewTabPage || !isAllowedWebScheme(activeTab.url)) return
        val wv = activeWebView
        if (wv != null) {
            wv.evaluateJavascript(READABLE_EXCERPT_SCRIPT) { rawResult ->
                val extracted = runCatching {
                    if (rawResult.isNullOrBlank() || rawResult == "null") {
                        ""
                    } else {
                        JSONTokener(rawResult).nextValue()?.toString().orEmpty()
                    }
                }.getOrDefault("")
                aiPageExcerpt = extracted
                showAiSheet = true
                runAiResearch(BrowserAiResearchAction.SUMMARIZE_PAGE, "")
            }
        } else {
            aiPageExcerpt = ""
            showAiSheet = true
            runAiResearch(BrowserAiResearchAction.SUMMARIZE_PAGE, "")
        }
    }

    LaunchedEffect(effectiveForceDark, effectiveAmoledWeb, webViewBgArgb, shieldConfig) {
        webViews.values.forEach { wv ->
            val url = runCatching { wv.url.orEmpty() }.getOrDefault("")
            VedicShieldEngine.applyWebViewPrivacySettings(
                webView = wv,
                pageUrl = url,
                config = shieldConfig,
                isIncognito = activeTab.isIncognito,
            )
            applyWebViewThemeAndDarkMode(
                webView = wv,
                forceDarkWebsites = shieldConfig.isForceDarkForSite(url, effectiveForceDark),
                isAmoled = effectiveAmoledWeb,
                backgroundColorArgb = webViewBgArgb,
            )
        }
    }

    LaunchedEffect(showAiSheet, aiBridge) {
        if (showAiSheet) {
            val (label, localOnly) = withContext(Dispatchers.IO) { aiBridge.resolveUiSummary() }
            aiProviderLabel = label
            aiIsLocalOnly = localOnly
        }
    }

    LaunchedEffect(activeTab.id, activeTab.url) {
        if (!isEditingUrl) {
            addressInput = activeTab.url
        }
    }

    LaunchedEffect(transientMessage) {
        if (transientMessage != null) {
            delay(2500L)
            transientMessage = null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            onIncognitoSecurityChanged(false)
            undoExpiryJob?.cancel()
            aiStreamJob?.cancel()
            downloadController.dispose()
            destroyWebViewNow(pendingClosedTab?.webView)
            pendingClosedTab = null
            webViews.values.forEach { destroyWebViewNow(it) }
            webViews.clear()
        }
    }

    BackHandler {
        when {
            activeViewerItem != null -> activeViewerItem = null
            showAiSheet -> {
                aiStreamJob?.cancel()
                showAiSheet = false
            }
            showShieldSheet -> showShieldSheet = false
            showBrowserSettingsSheet -> showBrowserSettingsSheet = false
            showDownloadsSheet -> showDownloadsSheet = false
            showBookmarksHistorySheet -> showBookmarksHistorySheet = false
            isEditingUrl -> {
                isEditingUrl = false
                addressInput = activeTab.url
                focusManager.clearFocus()
            }
            showFindBar -> {
                showFindBar = false
                findQuery = ""
                activeWebView?.clearMatches()
            }
            showTabSwitcher -> showTabSwitcher = false
            !activeTab.isNewTabPage && activeWebView != null && activeWebView.canGoBack() -> {
                activeWebView.goBack()
            }
            tabs.size > 1 -> closeTab(activeTab.id)
            else -> onBack()
        }
    }

    fun triggerSaveToNote(customTitle: String? = null, customExcerpt: String? = null) {
        if (isSavingNote) return
        val targetUrl = activeTab.url
        val targetTitle = customTitle ?: activeTab.title.ifBlank { extractBrowserHost(targetUrl) }
        if (customExcerpt != null) {
            isSavingNote = true
            onSavePageToNote(targetTitle, targetUrl.ifBlank { "local://document" }, customExcerpt) { noteId ->
                isSavingNote = false
                if (noteId.isNotBlank()) savedNoteId = noteId
            }
            return
        }
        if (activeTab.isNewTabPage || !isAllowedWebScheme(activeTab.url)) return
        isSavingNote = true
        savedNoteId = null
        val wv = activeWebView
        if (wv != null) {
            wv.evaluateJavascript(READABLE_EXCERPT_SCRIPT) { rawResult ->
                val extracted = runCatching {
                    if (rawResult.isNullOrBlank() || rawResult == "null") "" else JSONTokener(rawResult).nextValue()?.toString().orEmpty()
                }.getOrDefault("")
                onSavePageToNote(targetTitle, targetUrl, extracted.take(2000)) { noteId ->
                    isSavingNote = false
                    if (noteId.isNotBlank()) savedNoteId = noteId
                }
            }
        } else {
            onSavePageToNote(targetTitle, targetUrl, "") { noteId ->
                isSavingNote = false
                if (noteId.isNotBlank()) savedNoteId = noteId
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = surfaceBgColor,
            topBar = {
                Surface(
                    color = chromeBgColor,
                    contentColor = browserInk,
                    tonalElevation = if (isBrowserAmoledUi || isIncognitoMode) 0.dp else 2.dp,
                ) {
                    CompositionLocalProvider(LocalContentColor provides browserInk) {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (!isEmbeddedTopLevelTab) {
                                    IconButton(
                                        onClick = onBack,
                                        modifier = Modifier
                                            .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                                            .testTag("browser_close_button"),
                                    ) {
                                        Icon(
                                            Icons.Outlined.Close,
                                            contentDescription = "Close browser",
                                            tint = browserInk,
                                        )
                                    }
                                }

                                // Interactive Omnibox Pill with inline Search Engine Dropdown when editing
                                val maskActiveIncognito = activeTab.isIncognito && isIncognitoLocked
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = omniboxBgColor,
                                    border = BorderStroke(
                                        width = if (isEditingUrl) 1.5.dp else 0.8.dp,
                                        color = when {
                                            isEditingUrl -> browserAccentInk
                                            isIncognitoMode -> Color(0xFF473E5C)
                                            isBrowserDarkUi -> Color(0xFF33333E)
                                            else -> cs.outlineVariant.copy(alpha = 0.45f)
                                        },
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clickable(enabled = !maskActiveIncognito) {
                                            addressInput = activeTab.url
                                            isEditingUrl = true
                                        }
                                        .testTag("browser_address_bar"),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = if (isEditingUrl) 6.dp else 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        if (isEditingUrl) {
                                            BrowserSearchEngineDropdownChip(
                                                activeEngine = browserPrefs.activeSearchEngine(),
                                                allEngines = browserPrefs.allSearchEngines(),
                                                isIncognito = isIncognitoMode,
                                                isDarkSurface = isBrowserDarkUi,
                                                onSelectEngine = { engine ->
                                                    updateBrowserPrefs(browserPrefs.copy(selectedSearchEngineId = engine.id))
                                                },
                                                onAddCustomEngine = {
                                                    isEditingUrl = false
                                                    focusManager.clearFocus()
                                                    focusCustomSearchEngineInSettings = true
                                                    showBrowserSettingsSheet = true
                                                },
                                            )
                                            BasicTextField(
                                                value = addressInput,
                                                onValueChange = { addressInput = it },
                                                singleLine = true,
                                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                    color = browserInk,
                                                ),
                                                cursorBrush = SolidColor(browserAccentInk),
                                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                                                keyboardActions = KeyboardActions(
                                                    onGo = { navigateActiveTab(addressInput) },
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("browser_address_input"),
                                            )
                                            if (addressInput.isNotEmpty()) {
                                                IconButton(
                                                    onClick = { addressInput = "" },
                                                    modifier = Modifier.size(28.dp),
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.Close,
                                                        contentDescription = "Clear address",
                                                        tint = browserMutedInk,
                                                        modifier = Modifier.size(16.dp),
                                                    )
                                                }
                                            }
                                        } else {
                                            Icon(
                                                imageVector = when {
                                                    isIncognitoMode -> Icons.Outlined.VisibilityOff
                                                    activeTab.isNewTabPage -> Icons.Outlined.Search
                                                    activeTab.url.startsWith("https://", ignoreCase = true) -> Icons.Outlined.Lock
                                                    else -> Icons.Outlined.Public
                                                },
                                                contentDescription = null,
                                                tint = when {
                                                    !activeTab.isNewTabPage && activeTab.url.startsWith("https://", ignoreCase = true) -> browserAccentInk
                                                    else -> browserMutedInk
                                                },
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = when {
                                                        maskActiveIncognito -> "Incognito tabs locked"
                                                        activeTab.isNewTabPage ->
                                                            "Search ${browserPrefs.activeSearchEngine().name} or URL"
                                                        else -> activeTab.title
                                                    },
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    color = if (activeTab.isNewTabPage || maskActiveIncognito) browserMutedInk else browserInk,
                                                )
                                                if (!activeTab.isNewTabPage && !maskActiveIncognito) {
                                                    Text(
                                                        text = extractBrowserHost(activeTab.url),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = browserMutedInk,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Live Vedic Shield & Privacy Quick Badge
                                val activeHostKey = VedicShieldEngine.normalizeHost(activeTab.url)
                                val siteBlockedCount = if (activeHostKey.isNotEmpty()) {
                                    sessionBlockedByHost[activeHostKey] ?: 0
                                } else {
                                    0
                                }
                                VedicShieldToolbarBadge(
                                    config = shieldConfig,
                                    currentUrl = activeTab.url,
                                    siteBlockedCount = siteBlockedCount,
                                    isIncognito = isIncognitoMode,
                                    isDarkSurface = isBrowserDarkUi,
                                    onClick = {
                                        isEditingUrl = false
                                        focusManager.clearFocus()
                                        showShieldSheet = true
                                    },
                                )

                                // Tab Count Badge Button [N]
                                IconButton(
                                    onClick = {
                                        isEditingUrl = false
                                        focusManager.clearFocus()
                                        showTabSwitcher = true
                                    },
                                    modifier = Modifier
                                        .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                                        .testTag("browser_tab_counter_button"),
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = when {
                                            isIncognitoMode -> Color(0xFF282238)
                                            isBrowserDarkUi -> Color(0xFF1A1A22)
                                            else -> Color.Transparent
                                        },
                                        border = BorderStroke(
                                            1.8.dp,
                                            if (isIncognitoMode) Color(0xFFD0BCFF) else browserMutedInk,
                                        ),
                                        modifier = Modifier.size(24.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = if (tabs.size > 99) "∞" else "${tabs.size}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = browserInk,
                                            )
                                        }
                                    }
                                }

                                // Overflow Menu
                                Box {
                                    IconButton(
                                        onClick = { showOverflowMenu = true },
                                        modifier = Modifier
                                            .sizeIn(minWidth = 44.dp, minHeight = 44.dp)
                                            .testTag("browser_menu_button"),
                                    ) {
                                        Icon(
                                            Icons.Outlined.MoreVert,
                                            contentDescription = "Browser menu",
                                            tint = browserInk,
                                        )
                                    }

                                DropdownMenu(
                                    expanded = showOverflowMenu,
                                    onDismissRequest = { showOverflowMenu = false },
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("New Tab") },
                                        leadingIcon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            openBlankNewTab(incognito = false)
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("New Incognito Tab") },
                                        leadingIcon = { Icon(Icons.Outlined.VisibilityOff, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            openBlankNewTab(incognito = true)
                                        },
                                    )
                                    if (tabs.any { it.isIncognito }) {
                                        DropdownMenuItem(
                                            text = { Text("Lock Incognito Tabs") },
                                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                lockIncognitoSessionNow()
                                            },
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Downloads (${downloadController.items.size})") },
                                        leadingIcon = { Icon(Icons.Outlined.Download, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            showDownloadsSheet = true
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Bookmarks & History") },
                                        leadingIcon = { Icon(Icons.Outlined.Bookmarks, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            showBookmarksHistorySheet = true
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Vedic Shield & Privacy") },
                                        leadingIcon = { Icon(Icons.Outlined.Shield, contentDescription = null, tint = cs.primary) },
                                        onClick = {
                                            showOverflowMenu = false
                                            showShieldSheet = true
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Browser Settings") },
                                        leadingIcon = { Icon(Icons.Outlined.Settings, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            focusCustomSearchEngineInSettings = false
                                            showBrowserSettingsSheet = true
                                        },
                                    )
                                    if (!activeTab.isNewTabPage) {
                                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                                        DropdownMenuItem(
                                            text = { Text("Ask Vedic AI About Page") },
                                            leadingIcon = { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = cs.primary) },
                                            onClick = {
                                                showOverflowMenu = false
                                                openInlineAiForCurrentPage()
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Desktop Site") },
                                            leadingIcon = { Icon(Icons.Outlined.DesktopWindows, contentDescription = null) },
                                            trailingIcon = {
                                                if (activeTab.isDesktopMode) {
                                                    Icon(Icons.Filled.Check, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                                                }
                                            },
                                            onClick = {
                                                val nextDesktop = !activeTab.isDesktopMode
                                                updateTab(activeTab.id) { it.copy(isDesktopMode = nextDesktop) }
                                                activeWebView?.let { wv -> applyWebViewDesktopMode(wv, nextDesktop, defaultUserAgent) }
                                                showOverflowMenu = false
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Find in Page") },
                                            leadingIcon = { Icon(Icons.Outlined.FindInPage, contentDescription = null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                showFindBar = true
                                            },
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text("Text Size", style = MaterialTheme.typography.bodyMedium)
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(
                                                    onClick = {
                                                        val nextZoom = (activeTab.textZoomPercent - 15).coerceAtLeast(70)
                                                        updateTab(activeTab.id) { it.copy(textZoomPercent = nextZoom) }
                                                        activeWebView?.settings?.textZoom = nextZoom
                                                    },
                                                    modifier = Modifier.size(36.dp),
                                                ) {
                                                    Icon(Icons.Outlined.Remove, contentDescription = "Decrease text size")
                                                }
                                                Text(
                                                    "${activeTab.textZoomPercent}%",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                )
                                                IconButton(
                                                    onClick = {
                                                        val nextZoom = (activeTab.textZoomPercent + 15).coerceAtMost(180)
                                                        updateTab(activeTab.id) { it.copy(textZoomPercent = nextZoom) }
                                                        activeWebView?.settings?.textZoom = nextZoom
                                                    },
                                                    modifier = Modifier.size(36.dp),
                                                ) {
                                                    Icon(Icons.Outlined.Add, contentDescription = "Increase text size")
                                                }
                                            }
                                        }
                                        DropdownMenuItem(
                                            text = { Text(if (isCurrentPageBookmarked) "Remove Bookmark" else "Bookmark Page") },
                                            leadingIcon = {
                                                Icon(
                                                    if (isCurrentPageBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                    contentDescription = null,
                                                )
                                            },
                                            onClick = {
                                                if (isCurrentPageBookmarked) {
                                                    bookmarks.removeAll { it.url == activeTab.url && !it.isSacredPreset }
                                                    persistenceStore.saveUserBookmarks(bookmarks)
                                                    transientMessage = "Bookmark removed"
                                                } else {
                                                    bookmarks.add(
                                                        0,
                                                        BrowserBookmark(
                                                            title = activeTab.title.ifBlank { extractBrowserHost(activeTab.url) },
                                                            url = activeTab.url,
                                                            subtitle = extractBrowserHost(activeTab.url),
                                                        ),
                                                    )
                                                    persistenceStore.saveUserBookmarks(bookmarks)
                                                    transientMessage = "Bookmarked ${activeTab.title}"
                                                }
                                                showOverflowMenu = false
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Copy Link") },
                                            leadingIcon = { Icon(Icons.Outlined.ContentCopy, contentDescription = null) },
                                            onClick = {
                                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                                cm?.setPrimaryClip(ClipData.newPlainText("Web link", activeTab.url))
                                                showOverflowMenu = false
                                                transientMessage = "Link copied to clipboard"
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Share") },
                                            leadingIcon = { Icon(Icons.Outlined.Share, contentDescription = null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                runCatching {
                                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_SUBJECT, activeTab.title)
                                                        putExtra(Intent.EXTRA_TEXT, "${activeTab.title}\n${activeTab.url}")
                                                    }
                                                    context.startActivity(Intent.createChooser(intent, "Share link"))
                                                }
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text("Open in External Browser") },
                                            leadingIcon = { Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null) },
                                            onClick = {
                                                showOverflowMenu = false
                                                if (isAllowedWebScheme(activeTab.url)) {
                                                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(activeTab.url))) }
                                                }
                                            },
                                        )
                                    }
                                    HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                                    DropdownMenuItem(
                                        text = { Text("Clear Cache & Cookies") },
                                        leadingIcon = { Icon(Icons.Outlined.DeleteSweep, contentDescription = null) },
                                        onClick = {
                                            clearAllBrowserData(webViews.values)
                                            showOverflowMenu = false
                                            transientMessage = "Web cache & cookies cleared"
                                        },
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = showFindBar && !activeTab.isNewTabPage) {
                            BrowserFindInPageBar(
                                query = findQuery,
                                activeMatchOrdinal = findActiveOrdinal,
                                totalMatches = findTotalMatches,
                                onQueryChange = { q ->
                                    findQuery = q
                                    if (q.isBlank()) {
                                        activeWebView?.clearMatches()
                                        findActiveOrdinal = 0
                                        findTotalMatches = 0
                                    } else {
                                        activeWebView?.findAllAsync(q)
                                    }
                                },
                                onFindPrev = { activeWebView?.findNext(false) },
                                onFindNext = { activeWebView?.findNext(true) },
                                onClose = {
                                    showFindBar = false
                                    findQuery = ""
                                    activeWebView?.clearMatches()
                                },
                            )
                        }

                        if (activeTab.isLoading && !activeTab.isNewTabPage) {
                            LinearProgressIndicator(
                                progress = { (activeTab.progress.coerceIn(5, 100)) / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.5.dp),
                            )
                        } else {
                            HorizontalDivider(color = dividerColor)
                        }
                    }
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = chromeBgColor,
                    contentColor = browserInk,
                    tonalElevation = if (isBrowserAmoledUi || isIncognitoMode) 0.dp else 3.dp,
                ) {
                    CompositionLocalProvider(LocalContentColor provides browserInk) {
                        Column(
                            modifier = Modifier
                                .then(if (isEmbeddedTopLevelTab) Modifier.padding(bottom = embeddedBottomPadding) else Modifier.navigationBarsPadding()),
                        ) {
                            HorizontalDivider(color = dividerColor)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { activeWebView?.goBack() },
                                        enabled = !activeTab.isNewTabPage && activeTab.canGoBack,
                                        modifier = Modifier.sizeIn(minWidth = 42.dp, minHeight = 42.dp),
                                    ) {
                                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                                    }
                                    IconButton(
                                        onClick = { activeWebView?.goForward() },
                                        enabled = !activeTab.isNewTabPage && activeTab.canGoForward,
                                        modifier = Modifier.sizeIn(minWidth = 42.dp, minHeight = 42.dp),
                                    ) {
                                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = "Forward")
                                    }
                                    IconButton(
                                        onClick = {
                                            if (activeTab.isLoading) {
                                                activeWebView?.stopLoading()
                                                updateTab(activeTab.id) { it.copy(isLoading = false) }
                                            } else {
                                                activeWebView?.reload()
                                            }
                                        },
                                        enabled = !activeTab.isNewTabPage,
                                        modifier = Modifier.sizeIn(minWidth = 42.dp, minHeight = 42.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (activeTab.isLoading) Icons.Outlined.Close else Icons.Outlined.Refresh,
                                            contentDescription = if (activeTab.isLoading) "Stop" else "Reload",
                                        )
                                    }
                                    IconButton(
                                        onClick = { showDownloadsSheet = true },
                                        modifier = Modifier
                                            .sizeIn(minWidth = 42.dp, minHeight = 42.dp)
                                            .testTag("browser_bottom_downloads_button"),
                                    ) {
                                        BadgedBox(
                                            badge = {
                                                if (activeDownloadsCount > 0) {
                                                    Badge { Text("$activeDownloadsCount") }
                                                }
                                            },
                                        ) {
                                            Icon(Icons.Outlined.Download, contentDescription = "Downloads")
                                        }
                                    }
                                    IconButton(
                                        onClick = { triggerSaveToNote() },
                                        enabled = !isSavingNote && !activeTab.isNewTabPage,
                                        modifier = Modifier
                                            .sizeIn(minWidth = 42.dp, minHeight = 42.dp)
                                            .testTag("browser_save_to_note_button"),
                                    ) {
                                        Icon(
                                            imageVector = if (savedNoteId != null) Icons.Outlined.CheckCircle else Icons.Outlined.BookmarkAdd,
                                            contentDescription = "Save to Note",
                                            tint = if (savedNoteId != null) browserAccentInk else browserInk,
                                        )
                                    }
                                }

                                FilledTonalButton(
                                    onClick = {
                                        if (activeTab.isNewTabPage) {
                                            onOpenAiWorkspace()
                                        } else {
                                            openInlineAiForCurrentPage()
                                        }
                                    },
                                    colors = if (isBrowserDarkUi && !isDarkAppTheme) {
                                        ButtonDefaults.filledTonalButtonColors(
                                            containerColor = Color(0xFF282430),
                                            contentColor = Color(0xFFF3EDE6),
                                        )
                                    } else {
                                        ButtonDefaults.filledTonalButtonColors()
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("browser_inline_ai_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = if (activeTab.isNewTabPage) "Vedic AI" else "Summarize / AI",
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (activeTab.isIncognito && isIncognitoLocked) {
                    BrowserIncognitoLockOverlay(
                        incognitoTabCount = tabs.count { it.isIncognito },
                        isAmoled = isAmoledAppTheme || effectiveAmoledWeb,
                        usesCustomPasscode = browserPrefs.hasCustomIncognitoPin,
                        statusMessage = authFailureMessage,
                        onUnlock = {
                            launchIncognitoAuthChallenge(
                                title = "Unlock Incognito",
                                subtitle = "Verify fingerprint, face, or password to access private tabs",
                                onVerified = { isIncognitoLocked = false },
                            )
                        },
                        onCloseIncognitoTabs = ::closeAllIncognitoTabs,
                    )
                } else if (activeTab.isNewTabPage) {
                    BrowserNewTabStartPage(
                        isIncognito = activeTab.isIncognito,
                        preferences = browserPrefs,
                        bookmarks = bookmarks,
                        recentSearchHistory = searchHistory,
                        isDarkSurface = isBrowserDarkUi,
                        isAmoled = isBrowserAmoledUi,
                        onSelectEngine = { engine ->
                            updateBrowserPrefs(browserPrefs.copy(selectedSearchEngineId = engine.id))
                        },
                        onToggleIncognitoLock = ::handleToggleIncognitoLock,
                        onOpenBrowserSettings = { focusCustom ->
                            focusCustomSearchEngineInSettings = focusCustom
                            showBrowserSettingsSheet = true
                        },
                        onNavigate = { target -> navigateActiveTab(target) },
                    )
                } else {
                    val currentTabWebView = remember(activeTab.id, webViewInitRetryCounter) {
                        getOrCreateWebView(activeTab)
                    }
                    if (currentTabWebView != null) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                FrameLayout(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                    )
                                    setBackgroundColor(webViewBgArgb)
                                }
                            },
                            update = { container ->
                                container.setBackgroundColor(webViewBgArgb)
                                if (container.childCount != 1 || container.getChildAt(0) !== currentTabWebView) {
                                    container.removeAllViews()
                                    runCatching { (currentTabWebView.parent as? ViewGroup)?.removeView(currentTabWebView) }
                                    runCatching {
                                        container.addView(
                                            currentTabWebView,
                                            FrameLayout.LayoutParams(
                                                ViewGroup.LayoutParams.MATCH_PARENT,
                                                ViewGroup.LayoutParams.MATCH_PARENT,
                                            ),
                                        )
                                    }
                                }
                            },
                            onRelease = { container ->
                                runCatching { container.removeAllViews() }
                            },
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Text(
                                    text = "Android WebView is initializing or unavailable.",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = "Retry opening this page or launch it in your default browser.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = cs.onSurfaceVariant,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = { webViewInitRetryCounter++ }) {
                                        Text("Retry")
                                    }
                                    if (isAllowedWebScheme(activeTab.url)) {
                                        Button(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(activeTab.url)))
                                                }
                                            },
                                        ) {
                                            Text("Open Externally")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Saved-to-Note floating banner
                AnimatedVisibility(
                    visible = savedNoteId != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cs.primaryContainer,
                        tonalElevation = 4.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = cs.primary, modifier = Modifier.size(18.dp))
                            Text("Saved to Vedic Notes", style = MaterialTheme.typography.labelLarge, color = cs.onPrimaryContainer)
                            TextButton(
                                onClick = {
                                    val id = savedNoteId ?: return@TextButton
                                    savedNoteId = null
                                    onOpenSavedNote(id)
                                },
                            ) {
                                Text("Open Note")
                            }
                        }
                    }
                }

                // 5-Second Undo Closed Tab notification in main viewport too
                AnimatedVisibility(
                    visible = pendingClosedTab != null && !showTabSwitcher && savedNoteId == null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cs.inverseSurface,
                        contentColor = cs.inverseOnSurface,
                        tonalElevation = 6.dp,
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "Closed ${pendingClosedTab?.tab?.title.orEmpty()}",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            TextButton(onClick = ::undoLastClosedTab) {
                                Text("UNDO", fontWeight = FontWeight.Bold, color = cs.inversePrimary)
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = transientMessage != null && savedNoteId == null && pendingClosedTab == null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(14.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cs.inverseSurface,
                        contentColor = cs.inverseOnSurface,
                        tonalElevation = 4.dp,
                    ) {
                        Text(
                            text = transientMessage.orEmpty(),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }

        // Full-Screen Tab Switcher Overlay
        AnimatedVisibility(
            visible = showTabSwitcher,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            BrowserTabSwitcherOverlay(
                tabs = tabs,
                activeTabId = activeTabId,
                isIncognitoLocked = isIncognitoLocked,
                isDarkSurface = isBrowserDarkUi,
                isAmoled = isBrowserAmoledUi,
                recentlyClosedTabTitle = pendingClosedTab?.tab?.title,
                onSelectTab = { id ->
                    val wasIncognito = activeTab.isIncognito
                    val chosen = tabs.firstOrNull { it.id == id }
                    if (wasIncognito && chosen?.isIncognito == false && browserPrefs.lockIncognitoWhenLeaving) {
                        isIncognitoLocked = true
                    }
                    activeTabId = id
                    showTabSwitcher = false
                    showFindBar = false
                    if (chosen?.isIncognito == true && isIncognitoLocked) {
                        autoPromptCycleId++
                        promptedLockKey = "${chosen.id}#$autoPromptCycleId"
                        launchIncognitoAuthChallenge(
                            title = "Unlock Incognito",
                            subtitle = "Verify fingerprint, face, or password to enter Incognito",
                            onVerified = { isIncognitoLocked = false },
                        )
                    }
                },
                onCloseTab = ::closeTab,
                onUndoCloseTab = ::undoLastClosedTab,
                onDuplicateTab = { tab ->
                    if (!tab.isNewTabPage) {
                        openUrlInNewTab(tab.url, incognito = tab.isIncognito, switchToTab = true)
                    }
                },
                onNewTab = { inc -> openBlankNewTab(incognito = inc) },
                onOpenSettings = {
                    focusCustomSearchEngineInSettings = false
                    showBrowserSettingsSheet = true
                },
                onDismiss = { showTabSwitcher = false },
            )
        }

        // Bookmarks, Browsing History & Search History Sheet
        if (showBookmarksHistorySheet) {
            BrowserBookmarksAndHistorySheet(
                bookmarks = bookmarks,
                history = history,
                searchHistory = searchHistory,
                onOpenUrl = { url -> navigateActiveTab(url) },
                onRunSearchQuery = { q -> navigateActiveTab(q) },
                onOpenInNewTab = { url -> openUrlInNewTab(url, incognito = activeTab.isIncognito, switchToTab = true) },
                onRemoveBookmark = { url ->
                    bookmarks.removeAll { it.url == url && !it.isSacredPreset }
                    persistenceStore.saveUserBookmarks(bookmarks)
                },
                onRemoveSearchEntry = { id ->
                    searchHistory.removeAll { it.id == id }
                    persistenceStore.saveSearchHistory(searchHistory)
                },
                onClearHistoryData = { range, clearBrowsing, clearSearch, clearSiteData ->
                    val cutoff = computeHistoryCutoffMillis(range)
                    if (clearBrowsing) {
                        if (range == BrowserHistoryRange.ALL_TIME) {
                            history.clear()
                        } else {
                            history.removeAll { it.visitedAtMillis >= cutoff }
                        }
                        persistenceStore.saveBrowsingHistory(history)
                    }
                    if (clearSearch) {
                        if (range == BrowserHistoryRange.ALL_TIME) {
                            searchHistory.clear()
                        } else {
                            searchHistory.removeAll { it.searchedAtMillis >= cutoff }
                        }
                        persistenceStore.saveSearchHistory(searchHistory)
                    }
                    if (clearSiteData) {
                        clearAllBrowserData(webViews.values)
                    }
                    transientMessage = "Cleared selected data (${range.label})"
                },
                onDismiss = { showBookmarksHistorySheet = false },
            )
        }

        // Browser Settings Panel (Vedic Shield, Force Dark AMOLED, Home Style, Custom Search Engines, Incognito Lock)
        if (showBrowserSettingsSheet) {
            BrowserSettingsSheet(
                preferences = browserPrefs,
                effectiveForceDark = effectiveForceDark,
                effectiveAmoledWeb = effectiveAmoledWeb,
                shieldConfig = shieldConfig,
                shieldBlockedTotal = shieldStats.totalAllBlocked,
                initialFocusCustomEngine = focusCustomSearchEngineInSettings,
                hasDeviceSecurity = hasDeviceSecurityAvailable(),
                hasOpenIncognitoTabs = tabs.any { it.isIncognito },
                onUpdatePreferences = { next ->
                    updateBrowserPrefs(next)
                },
                onToggleIncognitoLock = ::handleToggleIncognitoLock,
                onManageCustomPin = {
                    if (browserPrefs.hasCustomIncognitoPin) {
                        openVerifyPinModal("Verify Current Passcode") {
                            openSetPinModal(enableLockAfterSave = false)
                        }
                    } else {
                        openSetPinModal(enableLockAfterSave = browserPrefs.lockIncognitoWhenLeaving)
                    }
                },
                onClearCustomPin = {
                    openVerifyPinModal("Verify Incognito Passcode") {
                        updateBrowserPrefs(browserPrefs.copy(incognitoPinSalt = "", incognitoPinHash = ""))
                        transientMessage = "Switched to device screen lock"
                    }
                },
                onLockIncognitoNow = ::lockIncognitoSessionNow,
                onOpenShieldPrivacy = { showShieldSheet = true },
                onClearAllCacheAndCookies = {
                    clearAllBrowserData(webViews.values)
                    transientMessage = "Web cache & cookies cleared"
                },
                onOpenBookmarksAndHistory = { showBookmarksHistorySheet = true },
                onDismiss = {
                    focusCustomSearchEngineInSettings = false
                    showBrowserSettingsSheet = false
                },
            )
        }

        // Vedic Shield & Privacy Sheet
        if (showShieldSheet) {
            val hostKey = VedicShieldEngine.normalizeHost(activeTab.url)
            VedicShieldAndPrivacySheet(
                config = shieldConfig,
                stats = shieldStats,
                currentSiteUrl = if (activeTab.isNewTabPage) "" else activeTab.url,
                siteSessionBlockedCount = if (hostKey.isNotEmpty()) sessionBlockedByHost[hostKey] ?: 0 else 0,
                globalForceDark = effectiveForceDark,
                onUpdateConfig = ::updateShieldConfig,
                onResetStats = {
                    shieldStats = VedicShieldStats()
                    sessionBlockedByHost.clear()
                    coroutineScope.launch(Dispatchers.IO) { shieldStore.saveStats(VedicShieldStats()) }
                },
                onApplyAndReloadSite = {
                    activeWebView?.let { wv ->
                        VedicShieldEngine.applyWebViewPrivacySettings(wv, activeTab.url, shieldConfig, activeTab.isIncognito)
                        applyWebViewThemeAndDarkMode(
                            webView = wv,
                            forceDarkWebsites = shieldConfig.isForceDarkForSite(activeTab.url, effectiveForceDark),
                            isAmoled = effectiveAmoledWeb,
                            backgroundColorArgb = webViewBgArgb,
                        )
                        wv.reload()
                    }
                    transientMessage = "Shield settings applied"
                },
                onDismiss = { showShieldSheet = false },
            )
        }

        // Download Manager Sheet
        if (showDownloadsSheet) {
            BrowserDownloadsSheet(
                downloads = downloadController.items,
                onPause = downloadController::pauseDownload,
                onResume = downloadController::resumeDownload,
                onCancel = downloadController::cancelDownload,
                onDelete = downloadController::deleteDownload,
                onOpenViewer = { item -> activeViewerItem = item },
                onShareFile = { item -> downloadController.shareDownloadedFile(context, item) },
                onExportToDeviceDownloads = { item ->
                    pendingExportItem = item
                    exportDocumentLauncher.launch(item.fileName)
                },
                onDismiss = { showDownloadsSheet = false },
            )
        }

        // Built-In Photo, Video, PDF, Word, Excel, PowerPoint & Text Document Viewer
        val viewerTarget = activeViewerItem
        if (viewerTarget != null) {
            BrowserFileViewerDialog(
                item = viewerTarget,
                onSaveExcerptToNote = { docTitle, excerpt ->
                    triggerSaveToNote(customTitle = docTitle, customExcerpt = excerpt)
                },
                onShareFile = { item -> downloadController.shareDownloadedFile(context, item) },
                onOpenExternal = { item -> downloadController.openExternalDownloadedFile(context, item) },
                onDismiss = { activeViewerItem = null },
            )
        }

        // Inline Vedic AI Page Research Sheet
        if (showAiSheet) {
            BrowserAiResearchSheet(
                pageTitle = activeTab.title,
                pageUrl = activeTab.url,
                pageExcerpt = aiPageExcerpt,
                providerLabel = aiProviderLabel,
                isLocalOnly = aiIsLocalOnly,
                selectedAction = aiSelectedAction,
                isStreaming = aiStreaming,
                responseMarkdown = aiResponseMarkdown,
                citations = aiCitations,
                errorMessage = aiError,
                requiresCloudConsent = aiRequiresCloudConsent,
                onSelectActionAndRun = { action, question -> runAiResearch(action, question) },
                onGrantConsentAndRetry = { runAiResearch(aiSelectedAction, aiLastQuestion, grantConsentNow = true) },
                onStopStreaming = {
                    aiStreamJob?.cancel()
                    aiStreaming = false
                },
                onCopyResponse = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("Vedic AI Summary", aiResponseMarkdown))
                },
                onSaveAiNote = {
                    triggerSaveToNote(
                        customTitle = "AI Research: ${activeTab.title}",
                        customExcerpt = aiResponseMarkdown.take(3500),
                    )
                },
                onOpenInFullAiTab = onOpenAiWorkspace,
                onOpenScriptureCitation = { scId, urn ->
                    showAiSheet = false
                    onOpenScriptureCitation(scId, urn)
                },
                onOpenUrl = { url ->
                    showAiSheet = false
                    navigateActiveTab(url)
                },
                onDismiss = {
                    aiStreamJob?.cancel()
                    aiStreaming = false
                    showAiSheet = false
                },
            )
        }

        if (showSetPinDialog) {
            BrowserSetIncognitoPinDialog(
                isChangingExisting = browserPrefs.hasCustomIncognitoPin,
                onDismiss = {
                    showSetPinDialog = false
                    pendingEnableLockAfterPin = false
                    pendingPinSuccessAction = null
                    if (reopenSettingsAfterPinDialog) {
                        showBrowserSettingsSheet = true
                        reopenSettingsAfterPinDialog = false
                    }
                },
                onPinSaved = { salt, hash ->
                    val shouldEnable = pendingEnableLockAfterPin || browserPrefs.lockIncognitoWhenLeaving
                    updateBrowserPrefs(
                        browserPrefs.copy(
                            lockIncognitoWhenLeaving = shouldEnable,
                            incognitoPinSalt = salt,
                            incognitoPinHash = hash,
                        ),
                    )
                    showSetPinDialog = false
                    pendingEnableLockAfterPin = false
                    val pending = pendingPinSuccessAction
                    pendingPinSuccessAction = null
                    pending?.invoke()
                    if (reopenSettingsAfterPinDialog) {
                        showBrowserSettingsSheet = true
                        reopenSettingsAfterPinDialog = false
                    }
                    transientMessage = "Incognito passcode saved"
                },
            )
        }

        if (showVerifyPinDialog) {
            val osAvailable = hasDeviceSecurityAvailable()
            BrowserVerifyIncognitoPinDialog(
                preferences = browserPrefs,
                title = verifyPinTitle,
                canAlsoUseDeviceLock = osAvailable,
                onUseDeviceLock = {
                    val action = pendingPinSuccessAction
                    showVerifyPinDialog = false
                    pendingPinSuccessAction = null
                    isUnlockPromptInFlight = true
                    onAuthenticateDevice(
                        verifyPinTitle,
                        "Verify fingerprint, face, or device screen lock",
                        {
                            isUnlockPromptInFlight = false
                            authFailureMessage = null
                            action?.invoke()
                            if (!showSetPinDialog && reopenSettingsAfterPinDialog) {
                                showBrowserSettingsSheet = true
                                reopenSettingsAfterPinDialog = false
                            }
                        },
                        {
                            isUnlockPromptInFlight = false
                            authFailureMessage = "Verify fingerprint, PIN, or password to unlock Incognito"
                            if (reopenSettingsAfterPinDialog) {
                                showBrowserSettingsSheet = true
                                reopenSettingsAfterPinDialog = false
                            }
                        },
                    )
                },
                onVerified = {
                    val action = pendingPinSuccessAction
                    showVerifyPinDialog = false
                    pendingPinSuccessAction = null
                    authFailureMessage = null
                    action?.invoke()
                    if (!showSetPinDialog && reopenSettingsAfterPinDialog) {
                        showBrowserSettingsSheet = true
                        reopenSettingsAfterPinDialog = false
                    }
                },
                onDismiss = {
                    showVerifyPinDialog = false
                    pendingPinSuccessAction = null
                    if (reopenSettingsAfterPinDialog) {
                        showBrowserSettingsSheet = true
                        reopenSettingsAfterPinDialog = false
                    } else if (isIncognitoLocked) {
                        authFailureMessage = "Verify passcode to unlock Incognito"
                    }
                },
            )
        }
    }
}
