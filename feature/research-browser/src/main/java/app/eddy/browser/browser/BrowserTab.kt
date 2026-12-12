package app.eddy.browser.browser

import android.graphics.Bitmap
import android.os.Bundle
import android.webkit.SslErrorHandler
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.eddy.browser.util.UrlUtils
import java.util.UUID

enum class Security { NONE, SECURE, INSECURE, ERROR }

enum class ErrorKind { OFFLINE, DNS, SSL, TIMEOUT, UNAVAILABLE, INSECURE, BLOCKED }

/**
 * Explicit rendering/loading lifecycle for a [BrowserTab] so the UI never reveals an unpainted
 * WebView frame or drops back to a white screen during slow networks or reused-WebView navigations.
 */
enum class BrowserLoadingStage {
    IDLE_HOME,
    STARTING,
    LOADING_BEFORE_FIRST_PAINT,
    AWAITING_VISUAL_COMMIT,
    CONTENT_VISIBLE,
    ERROR,
    RENDERER_RECOVERY,
}

class PageError(
    val kind: ErrorKind,
    val url: String,
    val detail: String,
    /** Held so the user can explicitly proceed; must be cancelled if unused. */
    val sslHandler: SslErrorHandler? = null,
)

/**
 * One browsing tab. UI-visible fields are snapshot state; the [webView] is created lazily and can be
 * destroyed while the tab is inactive ([savedState] / the persisted state file then restore it).
 */
class BrowserTab(
    val id: String = UUID.randomUUID().toString(),
    val incognito: Boolean = false,
    initialUrl: String = "",
    initialTitle: String = "",
) {
    var url by mutableStateOf(initialUrl)
    var title by mutableStateOf(initialTitle)
    var favicon by mutableStateOf<Bitmap?>(null)
    var progress by mutableIntStateOf(0)
    var isLoading by mutableStateOf(false)
    var canGoBack by mutableStateOf(false)
    var canGoForward by mutableStateOf(false)
    var security by mutableStateOf(Security.NONE)
    var error by mutableStateOf<PageError?>(null)
    /** UI-visible count; mirrors [blockedRaw] at safe points so the network thread never drives recomposition. */
    var blockedCount by mutableIntStateOf(0)
    var thumbVersion by mutableIntStateOf(0)
    /** Explicit desktop-mode choice for this tab; null follows the site/global default. */
    var desktopOverride by mutableStateOf<Boolean?>(null)
    var desktopActive by mutableStateOf(false)
    /** Keeps the on-page developer tools open across navigations in this tab. */
    var devToolsActive by mutableStateOf(false)
    /** Keeps reader mode on across navigations in this tab. */
    var readerActive by mutableStateOf(false)
    /** The http:// URL this tab was upgraded from, so a failed upgrade can offer the original. */
    @Volatile var httpsUpgradedFrom: String? = null
    var webView by mutableStateOf<EddyWebView?>(null)
    var pullDistance by mutableIntStateOf(0)
    /** A pull-to-refresh reload is running; the spinner stays parked until it finishes. */
    var refreshing by mutableStateOf(false)

    /** Incremented on WebView's request thread for every blocked subresource. */
    @Volatile var blockedRaw: Int = 0

    @Volatile var pageHost: String = UrlUtils.host(initialUrl)
    @Volatile var blockingActive: Boolean = true
    @Volatile var trackerBlockingActive: Boolean = true

    var savedState: Bundle? = null
    /** Invalidates an asynchronous restore when the tab navigates, closes, or returns home. */
    var restoreVersion = 0
    var hasPersistedState = false
    var lastActive = System.currentTimeMillis()
    var lastHistoryId = 0L
    var lastHistoryUrl = ""
    var lastHistoryAt = 0L
    var openerId: String? = null
    /** Ad or tracker blocking is on in settings, so the toolbar shows the shield. */
    var shieldShown by mutableStateOf(false)
    /** The user turned blocking off for this site; the shield stays, crossed out, so it can be turned back on. */
    var siteBlockingOff by mutableStateOf(false)
    /** False until the active navigation commits its first real frame so blank WebView surfaces stay hidden. */
    var painted by mutableStateOf(initialUrl.isEmpty())
    /** The unpainted page was opened from the start page, which stays on screen until it draws. */
    var leftHome by mutableStateOf(false)
    /** Structured loading stage backing [painted], home-preservation, and error/recovery transitions. */
    var loadingStage by mutableStateOf(
        if (initialUrl.isEmpty()) BrowserLoadingStage.IDLE_HOME else BrowserLoadingStage.STARTING,
    )
    /** Monotonic token incremented on every navigation start/reset to ignore stale async callbacks. */
    var navigationId: Long = 0L
        private set
    /** Target URL for the in-flight navigation before the WebView commits it. */
    var pendingUrl by mutableStateOf(initialUrl)
    /** Tab-switcher folder name; null means ungrouped. */
    var group by mutableStateOf<String?>(null)
    /** Opened by the page through window.open; closes itself if it lands on a blocked ad host. */
    var popup = false

    /** Main thread only. */
    fun publishBlocked() { if (blockedCount != blockedRaw) blockedCount = blockedRaw }

    val isHome: Boolean get() = url.isEmpty()
    val host: String get() = UrlUtils.displayHost(url)

    fun beginNavigation(targetUrl: String, fromHome: Boolean): Long {
        navigationId++
        pendingUrl = targetUrl
        leftHome = fromHome
        painted = false
        isLoading = true
        progress = progress.coerceAtLeast(5)
        loadingStage = BrowserLoadingStage.STARTING
        return navigationId
    }

    fun markPageStarted(startedUrl: String): Long {
        if (loadingStage == BrowserLoadingStage.IDLE_HOME || loadingStage == BrowserLoadingStage.CONTENT_VISIBLE ||
            loadingStage == BrowserLoadingStage.ERROR || loadingStage == BrowserLoadingStage.RENDERER_RECOVERY
        ) {
            navigationId++
            leftHome = false
        }
        pendingUrl = startedUrl
        painted = false
        isLoading = true
        loadingStage = BrowserLoadingStage.LOADING_BEFORE_FIRST_PAINT
        return navigationId
    }

    fun markAwaitingVisualCommit(): Long {
        if (loadingStage == BrowserLoadingStage.STARTING || loadingStage == BrowserLoadingStage.LOADING_BEFORE_FIRST_PAINT) {
            loadingStage = BrowserLoadingStage.AWAITING_VISUAL_COMMIT
        }
        return navigationId
    }

    fun markContentVisible(expectedNavigationId: Long = navigationId): Boolean {
        if (expectedNavigationId != navigationId || isHome || error != null) return false
        painted = true
        leftHome = false
        loadingStage = BrowserLoadingStage.CONTENT_VISIBLE
        return true
    }

    fun markError(pageError: PageError, failedUrl: String = pageError.url) {
        navigationId++
        error?.sslHandler?.cancel()
        error = pageError
        url = failedUrl
        pendingUrl = failedUrl
        isLoading = false
        progress = 0
        painted = false
        leftHome = false
        loadingStage = BrowserLoadingStage.ERROR
    }

    fun markRendererRecovery(pageError: PageError) {
        navigationId++
        error?.sslHandler?.cancel()
        error = pageError
        isLoading = false
        progress = 0
        painted = false
        leftHome = false
        loadingStage = BrowserLoadingStage.RENDERER_RECOVERY
    }

    fun resetToHome() {
        navigationId++
        error?.sslHandler?.cancel()
        error = null
        url = ""
        pendingUrl = ""
        title = ""
        favicon = null
        isLoading = false
        progress = 0
        canGoBack = false
        canGoForward = false
        blockedRaw = 0
        blockedCount = 0
        painted = true
        leftHome = false
        loadingStage = BrowserLoadingStage.IDLE_HOME
    }

    fun displayTitle(fallback: String): String = when {
        title.isNotBlank() -> title
        host.isNotBlank() -> host
        else -> fallback
    }
}
