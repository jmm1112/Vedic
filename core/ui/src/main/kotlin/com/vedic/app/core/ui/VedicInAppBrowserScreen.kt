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
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.DesktopWindows
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import kotlinx.coroutines.delay
import org.json.JSONTokener
import java.util.UUID

/**
 * Full-featured, multi-tab, theme-aware In-App Browser for Vedic.
 *
 * Features:
 * - Multi-tab browsing with preserved live WebView sessions, Tab Switcher grid, and New Tab Start Page
 * - Automatic app-theme synchronization (Light / Dark / AMOLED Dark + accent palette) with
 *   smart Force-Dark web rendering (Android 13+ algorithmic darkening + media-safe dark CSS injector)
 * - Desktop Site toggle, Find in Page with live match navigation, Text Zoom controls,
 *   Bookmarks & Session History sheet, Copy Link, Share, External Open, Clear Browsing Data,
 *   and one-tap Save to Vedic Notes
 * - Security hardened: strict `http`/`https` scheme enforcement, no file/content/javascript navigation,
 *   safe browsing enabled, mixed content blocked, and deterministic WebView cleanup on tab close/exit
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VedicInAppBrowserScreen(
    initialUrl: String,
    initialTitle: String? = null,
    onBack: () -> Unit,
    onSavePageToNote: (title: String, url: String, excerpt: String, onSaved: (noteId: String) -> Unit) -> Unit,
    onOpenSavedNote: (noteId: String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val themeConfig = LocalVedicThemeConfig.current
    val systemDark = isSystemInDarkTheme()
    val isDarkAppTheme = themeConfig.isDarkEffective(systemDark)
    val isAmoledAppTheme = themeConfig.isAmoledEffective(systemDark)
    val cs = MaterialTheme.colorScheme
    val surfaceBgColor = if (isAmoledAppTheme) Color.Black else cs.background
    val chromeBgColor = if (isAmoledAppTheme) Color.Black else cs.surfaceContainerLow
    val defaultUserAgent = remember(context) { WebSettings.getDefaultUserAgent(context) }

    // Theme-synced Force Dark Websites setting (automatically follows app dark mode; user can override per session)
    var forceDarkWebsites by remember { mutableStateOf(isDarkAppTheme) }
    var userOverrodeForceDark by remember { mutableStateOf(false) }
    LaunchedEffect(isDarkAppTheme) {
        if (!userOverrodeForceDark) {
            forceDarkWebsites = isDarkAppTheme
        }
    }
    val latestForceDark by rememberUpdatedState(forceDarkWebsites)
    val latestIsAmoled by rememberUpdatedState(isAmoledAppTheme)
    val webViewBgArgb = remember(forceDarkWebsites, isAmoledAppTheme, surfaceBgColor) {
        when {
            forceDarkWebsites && isAmoledAppTheme -> Color.Black.toArgb()
            forceDarkWebsites -> Color(0xFF121212).toArgb()
            else -> surfaceBgColor.toArgb()
        }
    }

    // Multi-tab state & live WebView pool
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
    val tabs = remember { mutableStateListOf(initialTab) }
    var activeTabId by remember { mutableStateOf(initialTab.id) }
    val webViews = remember { mutableStateMapOf<String, WebView>() }

    // Bookmarks & session history
    val bookmarks = remember { mutableStateListOf<BrowserBookmark>().apply { addAll(VEDIC_QUICK_LINKS) } }
    val history = remember { mutableStateListOf<BrowserHistoryEntry>() }

    // Browser UI chrome state
    var isEditingUrl by remember { mutableStateOf(false) }
    var addressInput by remember { mutableStateOf(initialTab.url) }
    var showTabSwitcher by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showBookmarksHistorySheet by remember { mutableStateOf(false) }

    // Find-in-page state
    var showFindBar by remember { mutableStateOf(false) }
    var findQuery by remember { mutableStateOf("") }
    var findActiveOrdinal by remember { mutableIntStateOf(0) }
    var findTotalMatches by remember { mutableIntStateOf(0) }

    // Feedback / Save to Note state
    var isSavingNote by remember { mutableStateOf(false) }
    var savedNoteId by remember { mutableStateOf<String?>(null) }
    var transientMessage by remember { mutableStateOf<String?>(null) }

    val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.first()
    val activeWebView = webViews[activeTab.id]
    val isCurrentPageBookmarked = !activeTab.isNewTabPage && bookmarks.any { it.url == activeTab.url }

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
        if (history.size > 120) {
            history.removeAt(history.lastIndex)
        }
    }

    fun openUrlInNewTab(url: String, switchToTab: Boolean = true) {
        val safeUrl = normalizeSafeBrowserUrl(url)
        val newTab = BrowserTabState(
            id = UUID.randomUUID().toString(),
            url = safeUrl,
            title = extractBrowserHost(safeUrl),
            isNewTabPage = false,
            isLoading = true,
        )
        tabs.add(newTab)
        if (switchToTab) {
            activeTabId = newTab.id
            addressInput = safeUrl
            isEditingUrl = false
            showTabSwitcher = false
            showFindBar = false
        }
    }

    fun openBlankNewTab() {
        val newTab = BrowserTabState(
            id = UUID.randomUUID().toString(),
            url = "",
            title = "New Tab",
            isNewTabPage = true,
        )
        tabs.add(newTab)
        activeTabId = newTab.id
        addressInput = ""
        isEditingUrl = false
        showTabSwitcher = false
        showFindBar = false
    }

    fun getOrCreateWebView(tab: BrowserTabState): WebView {
        webViews[tab.id]?.let { return it }
        val created = createConfiguredBrowserWebView(
            context = context,
            tabId = tab.id,
            initialUrl = if (tab.isNewTabPage) "" else tab.url,
            initialDesktopMode = tab.isDesktopMode,
            initialTextZoom = tab.textZoomPercent,
            backgroundColorArgb = webViewBgArgb,
            shouldForceDark = { latestForceDark },
            isAmoledNow = { latestIsAmoled },
            onTabStateChange = { id, transform -> updateTab(id, transform) },
            onRecordHistory = ::recordHistory,
            onOpenUrlInNewTab = { url -> openUrlInNewTab(url, switchToTab = true) },
            onFindMatchesChanged = { tabId, activeOrdinal, totalMatches ->
                if (tabId == activeTabId) {
                    findActiveOrdinal = activeOrdinal
                    findTotalMatches = totalMatches
                }
            },
        )
        webViews[tab.id] = created
        return created
    }

    fun navigateActiveTab(rawInput: String) {
        val targetUrl = normalizeUserAddressOrSearch(rawInput)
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
        if (wv.url != targetUrl) {
            wv.loadUrl(targetUrl)
        }
    }

    fun closeTab(tabId: String) {
        val removedWebView = webViews.remove(tabId)
        if (removedWebView != null) {
            (removedWebView.parent as? ViewGroup)?.removeView(removedWebView)
            removedWebView.stopLoading()
            removedWebView.destroy()
        }
        val idx = tabs.indexOfFirst { it.id == tabId }
        if (idx >= 0) {
            tabs.removeAt(idx)
        }
        if (tabs.isEmpty()) {
            openBlankNewTab()
        } else if (activeTabId == tabId) {
            val nextIdx = (idx - 1).coerceIn(0, tabs.lastIndex)
            activeTabId = tabs[nextIdx].id
            addressInput = tabs[nextIdx].url
            showFindBar = false
        }
    }

    fun closeOtherTabs() {
        val keepId = activeTabId
        val toClose = tabs.filter { it.id != keepId }.map { it.id }
        toClose.forEach { closeTab(it) }
    }

    // Re-apply Force-Dark / AMOLED background across all live WebViews immediately on toggle or theme change
    LaunchedEffect(forceDarkWebsites, isAmoledAppTheme, webViewBgArgb) {
        webViews.values.forEach { wv ->
            applyWebViewThemeAndDarkMode(
                webView = wv,
                forceDarkWebsites = forceDarkWebsites,
                isAmoled = isAmoledAppTheme,
                backgroundColorArgb = webViewBgArgb,
            )
        }
    }

    // Keep address bar synced when active tab changes
    LaunchedEffect(activeTab.id, activeTab.url) {
        if (!isEditingUrl) {
            addressInput = activeTab.url
        }
    }

    // Auto-dismiss transient toast
    LaunchedEffect(transientMessage) {
        if (transientMessage != null) {
            delay(2400L)
            transientMessage = null
        }
    }

    // Deterministic cleanup of all pooled WebViews on exit
    DisposableEffect(Unit) {
        onDispose {
            webViews.values.forEach { wv ->
                (wv.parent as? ViewGroup)?.removeView(wv)
                wv.stopLoading()
                wv.destroy()
            }
            webViews.clear()
        }
    }

    // Layered BackHandler: dismiss chrome -> WebView history -> close extra tab -> exit browser
    BackHandler {
        when {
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
            showTabSwitcher -> {
                showTabSwitcher = false
            }
            !activeTab.isNewTabPage && activeWebView != null && activeWebView.canGoBack() -> {
                activeWebView.goBack()
            }
            tabs.size > 1 -> {
                closeTab(activeTab.id)
            }
            else -> onBack()
        }
    }

    fun triggerSaveToNote() {
        if (isSavingNote || activeTab.isNewTabPage || !isAllowedWebScheme(activeTab.url)) return
        isSavingNote = true
        savedNoteId = null
        val targetUrl = activeTab.url
        val targetTitle = activeTab.title.ifBlank { extractBrowserHost(targetUrl) }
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
                onSavePageToNote(targetTitle, targetUrl, extracted) { noteId ->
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
                    tonalElevation = if (isAmoledAppTheme) 0.dp else 2.dp,
                ) {
                    Column(modifier = Modifier.statusBarsPadding()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("browser_close_button"),
                            ) {
                                Icon(Icons.Outlined.Close, contentDescription = "Close browser")
                            }

                            // Interactive Omnibox Pill
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = if (isAmoledAppTheme) Color(0xFF141414) else cs.surfaceContainerHigh,
                                border = BorderStroke(
                                    width = if (isEditingUrl) 1.5.dp else 0.8.dp,
                                    color = if (isEditingUrl) cs.primary else cs.outlineVariant.copy(alpha = 0.45f),
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable {
                                        addressInput = activeTab.url
                                        isEditingUrl = true
                                    }
                                    .testTag("browser_address_bar"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = when {
                                            activeTab.isNewTabPage -> Icons.Outlined.Search
                                            activeTab.url.startsWith("https://", ignoreCase = true) -> Icons.Outlined.Lock
                                            else -> Icons.Outlined.Public
                                        },
                                        contentDescription = null,
                                        tint = if (!activeTab.isNewTabPage && activeTab.url.startsWith("https://", ignoreCase = true)) {
                                            cs.primary
                                        } else {
                                            cs.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(16.dp),
                                    )

                                    if (isEditingUrl) {
                                        BasicTextField(
                                            value = addressInput,
                                            onValueChange = { addressInput = it },
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = cs.onSurface),
                                            cursorBrush = SolidColor(cs.primary),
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
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = "Clear address",
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    } else {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (activeTab.isNewTabPage) {
                                                    "Search or enter URL"
                                                } else {
                                                    activeTab.title
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = if (activeTab.isNewTabPage) cs.onSurfaceVariant else cs.onSurface,
                                            )
                                            if (!activeTab.isNewTabPage) {
                                                Text(
                                                    text = extractBrowserHost(activeTab.url),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = cs.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Tab Count Badge Button [N]
                            IconButton(
                                onClick = {
                                    isEditingUrl = false
                                    focusManager.clearFocus()
                                    showTabSwitcher = true
                                },
                                modifier = Modifier
                                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("browser_tab_counter_button"),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.8.dp, cs.onSurfaceVariant),
                                    modifier = Modifier.size(24.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (tabs.size > 99) "∞" else "${tabs.size}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = cs.onSurface,
                                        )
                                    }
                                }
                            }

                            // Overflow Browser Controls Menu
                            Box {
                                IconButton(
                                    onClick = { showOverflowMenu = true },
                                    modifier = Modifier
                                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("browser_menu_button"),
                                ) {
                                    Icon(Icons.Outlined.MoreVert, contentDescription = "Browser menu")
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
                                            openBlankNewTab()
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                if (forceDarkWebsites) "Force Dark Websites: On" else "Force Dark Websites: Off",
                                            )
                                        },
                                        leadingIcon = { Icon(Icons.Outlined.DarkMode, contentDescription = null) },
                                        trailingIcon = {
                                            if (forceDarkWebsites) {
                                                Icon(
                                                    Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = cs.primary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        },
                                        onClick = {
                                            userOverrodeForceDark = true
                                            forceDarkWebsites = !forceDarkWebsites
                                            showOverflowMenu = false
                                            transientMessage = if (forceDarkWebsites) {
                                                "Force Dark enabled for web pages"
                                            } else {
                                                "Showing original website colors"
                                            }
                                        },
                                    )
                                    if (!activeTab.isNewTabPage) {
                                        DropdownMenuItem(
                                            text = { Text("Desktop Site") },
                                            leadingIcon = { Icon(Icons.Outlined.DesktopWindows, contentDescription = null) },
                                            trailingIcon = {
                                                if (activeTab.isDesktopMode) {
                                                    Icon(
                                                        Icons.Filled.Check,
                                                        contentDescription = null,
                                                        tint = cs.primary,
                                                        modifier = Modifier.size(18.dp),
                                                    )
                                                }
                                            },
                                            onClick = {
                                                val nextDesktop = !activeTab.isDesktopMode
                                                updateTab(activeTab.id) { it.copy(isDesktopMode = nextDesktop) }
                                                activeWebView?.let { wv ->
                                                    applyWebViewDesktopMode(wv, nextDesktop, defaultUserAgent)
                                                }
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
                                        // Inline Text Zoom control row
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = "Text Size",
                                                style = MaterialTheme.typography.bodyMedium,
                                            )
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
                                                    text = "${activeTab.textZoomPercent}%",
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
                                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                                        DropdownMenuItem(
                                            text = {
                                                Text(if (isCurrentPageBookmarked) "Remove Bookmark" else "Bookmark Page")
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    if (isCurrentPageBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                    contentDescription = null,
                                                )
                                            },
                                            onClick = {
                                                if (isCurrentPageBookmarked) {
                                                    bookmarks.removeAll { it.url == activeTab.url && !it.isSacredPreset }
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
                                                    transientMessage = "Bookmarked ${activeTab.title}"
                                                }
                                                showOverflowMenu = false
                                            },
                                        )
                                    }
                                    DropdownMenuItem(
                                        text = { Text("Bookmarks & History") },
                                        leadingIcon = { Icon(Icons.Outlined.Bookmarks, contentDescription = null) },
                                        onClick = {
                                            showOverflowMenu = false
                                            showBookmarksHistorySheet = true
                                        },
                                    )
                                    if (!activeTab.isNewTabPage) {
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
                                            leadingIcon = {
                                                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null)
                                            },
                                            onClick = {
                                                showOverflowMenu = false
                                                if (isAllowedWebScheme(activeTab.url)) {
                                                    runCatching {
                                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(activeTab.url)))
                                                    }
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
                                            history.clear()
                                            showOverflowMenu = false
                                            transientMessage = "Browsing cache, cookies & session history cleared"
                                        },
                                    )
                                }
                            }
                        }

                        // Inline Find-in-Page Bar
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
                            HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            },
            bottomBar = {
                Surface(
                    color = chromeBgColor,
                    tonalElevation = if (isAmoledAppTheme) 0.dp else 3.dp,
                ) {
                    Column(modifier = Modifier.navigationBarsPadding()) {
                        HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.4f))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { activeWebView?.goBack() },
                                    enabled = !activeTab.isNewTabPage && activeTab.canGoBack,
                                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                                ) {
                                    Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                                }
                                IconButton(
                                    onClick = { activeWebView?.goForward() },
                                    enabled = !activeTab.isNewTabPage && activeTab.canGoForward,
                                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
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
                                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                                ) {
                                    Icon(
                                        imageVector = if (activeTab.isLoading) Icons.Outlined.Close else Icons.Outlined.Refresh,
                                        contentDescription = if (activeTab.isLoading) "Stop loading" else "Reload page",
                                    )
                                }
                                IconButton(
                                    onClick = { openBlankNewTab() },
                                    modifier = Modifier
                                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("browser_bottom_new_tab_button"),
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = "Open new tab")
                                }
                            }

                            FilledTonalButton(
                                onClick = ::triggerSaveToNote,
                                enabled = !isSavingNote && !activeTab.isNewTabPage,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                modifier = Modifier.testTag("browser_save_to_note_button"),
                            ) {
                                Icon(
                                    imageVector = if (savedNoteId != null) Icons.Outlined.CheckCircle else Icons.Outlined.BookmarkAdd,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = when {
                                        isSavingNote -> "Saving…"
                                        savedNoteId != null -> "Saved"
                                        else -> "Save to Note"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                )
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
                if (activeTab.isNewTabPage) {
                    BrowserNewTabStartPage(
                        bookmarks = bookmarks,
                        forceDarkWebsites = forceDarkWebsites,
                        isAmoled = isAmoledAppTheme,
                        onToggleForceDark = {
                            userOverrodeForceDark = true
                            forceDarkWebsites = !forceDarkWebsites
                        },
                        onNavigate = { target -> navigateActiveTab(target) },
                    )
                } else {
                    val currentTabWebView = getOrCreateWebView(activeTab)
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
                                (currentTabWebView.parent as? ViewGroup)?.removeView(currentTabWebView)
                                container.addView(
                                    currentTabWebView,
                                    FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                    ),
                                )
                            }
                        },
                    )
                }

                // Saved-to-Note floating toast banner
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
                            Icon(
                                Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = cs.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Saved to Vedic Notes",
                                style = MaterialTheme.typography.labelLarge,
                                color = cs.onPrimaryContainer,
                            )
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

                // Transient status banner (Force Dark toggle, Bookmark, Copy Link, Clear Data)
                AnimatedVisibility(
                    visible = transientMessage != null && savedNoteId == null,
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
                isAmoled = isAmoledAppTheme,
                onSelectTab = { id ->
                    activeTabId = id
                    showTabSwitcher = false
                    showFindBar = false
                },
                onCloseTab = ::closeTab,
                onDuplicateTab = { tab ->
                    if (!tab.isNewTabPage) {
                        openUrlInNewTab(tab.url, switchToTab = true)
                    }
                },
                onNewTab = ::openBlankNewTab,
                onCloseOtherTabs = ::closeOtherTabs,
                onDismiss = { showTabSwitcher = false },
            )
        }

        // Bookmarks & Session History Modal Sheet
        if (showBookmarksHistorySheet) {
            BrowserBookmarksAndHistorySheet(
                bookmarks = bookmarks,
                history = history,
                onOpenUrl = { url -> navigateActiveTab(url) },
                onOpenInNewTab = { url -> openUrlInNewTab(url, switchToTab = true) },
                onRemoveBookmark = { url -> bookmarks.removeAll { it.url == url && !it.isSacredPreset } },
                onClearHistory = { history.clear() },
                onDismiss = { showBookmarksHistorySheet = false },
            )
        }
    }
}
