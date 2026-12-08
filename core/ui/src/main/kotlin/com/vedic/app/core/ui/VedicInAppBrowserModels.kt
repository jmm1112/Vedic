package com.vedic.app.core.ui

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import android.os.Message
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Immutable
import java.net.URI
import java.net.URLEncoder
import java.util.UUID

@Immutable
data class BrowserTabState(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "",
    val title: String = "New Tab",
    val isNewTabPage: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isDesktopMode: Boolean = false,
    val textZoomPercent: Int = 100,
)

@Immutable
data class BrowserBookmark(
    val title: String,
    val url: String,
    val subtitle: String,
    val isSacredPreset: Boolean = false,
)

@Immutable
data class BrowserHistoryEntry(
    val title: String,
    val url: String,
    val visitedAtMillis: Long = System.currentTimeMillis(),
)

val VEDIC_QUICK_LINKS: List<BrowserBookmark> = listOf(
    BrowserBookmark(
        title = "WisdomLib",
        url = "https://www.wisdomlib.org/hinduism",
        subtitle = "Sanskrit dictionary & scripture archives",
        isSacredPreset = true,
    ),
    BrowserBookmark(
        title = "Gita Supersite",
        url = "https://www.gitasupersite.iitk.ac.in",
        subtitle = "IIT Kanpur classical commentaries",
        isSacredPreset = true,
    ),
    BrowserBookmark(
        title = "Sanskrit Wikisource",
        url = "https://sa.wikisource.org",
        subtitle = "Original Devanagari texts",
        isSacredPreset = true,
    ),
    BrowserBookmark(
        title = "Sacred Texts",
        url = "https://sacred-texts.com/hin/",
        subtitle = "Public-domain Hindu editions",
        isSacredPreset = true,
    ),
    BrowserBookmark(
        title = "Wikipedia · Hinduism",
        url = "https://en.wikipedia.org/wiki/Hinduism",
        subtitle = "Historical & philosophical overview",
        isSacredPreset = true,
    ),
    BrowserBookmark(
        title = "DuckDuckGo Search",
        url = "https://duckduckgo.com",
        subtitle = "Private web search",
        isSacredPreset = true,
    ),
)

internal const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

internal const val READABLE_EXCERPT_SCRIPT = """
(function() {
  try {
    var root = document.querySelector('article') || document.querySelector('main') || document.body;
    if (!root) return '';
    var text = (root.innerText || root.textContent || '').replace(/\s+/g, ' ').trim();
    return text.substring(0, 1800);
  } catch (e) {
    return '';
  }
})();
"""

/**
 * Strictly validates that a URL uses an allowed web scheme (`http` or `https`),
 * blocking `javascript:`, `file:`, `content:`, `data:`, `intent:`, and unknown schemes.
 */
fun isAllowedWebScheme(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return false
    return runCatching {
        val scheme = URI(trimmed).scheme?.lowercase()
        scheme == "http" || scheme == "https"
    }.getOrDefault(false)
}

fun normalizeSafeBrowserUrl(raw: String): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return "https://duckduckgo.com"
    if (trimmed.startsWith("https://", ignoreCase = true) || trimmed.startsWith("http://", ignoreCase = true)) {
        return if (isAllowedWebScheme(trimmed)) trimmed else "https://duckduckgo.com"
    }
    // Reject explicit non-http(s) schemes such as javascript:, file:, content:, data:, intent:
    if (trimmed.contains("://") || trimmed.substringBefore(':').matches(Regex("^[a-zA-Z][a-zA-Z0-9+.-]*$")) && trimmed.contains(':')) {
        return "https://duckduckgo.com"
    }
    return "https://$trimmed"
}

fun normalizeUserAddressOrSearch(input: String): String {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return "https://duckduckgo.com"
    if (trimmed.startsWith("https://", ignoreCase = true) || trimmed.startsWith("http://", ignoreCase = true)) {
        return if (isAllowedWebScheme(trimmed)) trimmed else searchFallbackUrl(trimmed)
    }
    val hasExplicitUnsafeScheme = trimmed.contains(':') &&
        trimmed.substringBefore(':').matches(Regex("^[a-zA-Z][a-zA-Z0-9+.-]*$")) &&
        !trimmed.substringAfter(':').matches(Regex("^\\d+(/.*)?$"))
    if (hasExplicitUnsafeScheme) {
        return searchFallbackUrl(trimmed)
    }
    if (!trimmed.contains(" ") && trimmed.contains(".")) {
        val candidate = "https://$trimmed"
        if (isAllowedWebScheme(candidate)) return candidate
    }
    return searchFallbackUrl(trimmed)
}

private fun searchFallbackUrl(query: String): String {
    val encoded = runCatching { URLEncoder.encode(query, "UTF-8") }.getOrDefault(query)
    return "https://duckduckgo.com/?q=$encoded"
}

fun extractBrowserHost(url: String): String = runCatching {
    URI(url).host?.removePrefix("www.")?.takeIf { it.isNotBlank() } ?: url
}.getOrDefault(url)

/**
 * Smart, idempotent CSS dark-mode injector that follows Vedic's Dark / AMOLED Dark theme.
 *
 * - Skips websites that already render natively with a dark background so they are never double-inverted.
 * - Preserves natural colors on images, videos, canvases, SVGs, and embedded media.
 */
internal fun buildForceDarkInjectionScript(isAmoled: Boolean): String {
    val bgHex = if (isAmoled) "#000000" else "#121212"
    return """
        (function() {
          try {
            var styleId = 'vedic-force-dark-style';
            var existing = document.getElementById(styleId);
            if (existing) existing.remove();

            var bodyBg = '';
            try {
              bodyBg = window.getComputedStyle(document.body || document.documentElement).backgroundColor || '';
            } catch (_) {}
            var rgb = bodyBg.match(/rgba?\((\d+),\s*(\d+),\s*(\d+)(?:,\s*([\d.]+))?\)/);
            if (rgb) {
              var alpha = rgb[4] !== undefined ? parseFloat(rgb[4]) : 1;
              if (alpha > 0.25) {
                var r = parseInt(rgb[1], 10), g = parseInt(rgb[2], 10), b = parseInt(rgb[3], 10);
                var luminance = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
                if (luminance < 0.32) {
                  // Page is already natively dark; only reinforce dark color-scheme + AMOLED background if requested.
                  var nativeStyle = document.createElement('style');
                  nativeStyle.id = styleId;
                  nativeStyle.textContent = 'html { color-scheme: dark !important;' + (${if (isAmoled) "' background-color: #000000 !important;'" else "''"}) + ' }';
                  (document.head || document.documentElement).appendChild(nativeStyle);
                  return;
                }
              }
            }

            var style = document.createElement('style');
            style.id = styleId;
            style.textContent =
              'html { color-scheme: dark !important; background-color: $bgHex !important; filter: invert(0.92) hue-rotate(180deg) !important; } ' +
              'img, picture, video, canvas, svg, iframe, [style*="background-image"] { filter: invert(1) hue-rotate(180deg) !important; } ' +
              'img img, svg svg, video video { filter: none !important; }';
            (document.head || document.documentElement).appendChild(style);
          } catch (_) {}
        })();
    """.trimIndent()
}

internal fun buildRemoveForceDarkScript(): String = """
    (function() {
      try {
        var existing = document.getElementById('vedic-force-dark-style');
        if (existing) existing.remove();
      } catch (_) {}
    })();
""".trimIndent()

internal fun applyWebViewThemeAndDarkMode(
    webView: WebView,
    forceDarkWebsites: Boolean,
    isAmoled: Boolean,
    backgroundColorArgb: Int,
) {
    webView.setBackgroundColor(backgroundColorArgb)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        webView.settings.isAlgorithmicDarkeningAllowed = forceDarkWebsites
    }
    if (!webView.url.isNullOrBlank()) {
        val script = if (forceDarkWebsites) {
            buildForceDarkInjectionScript(isAmoled = isAmoled)
        } else {
            buildRemoveForceDarkScript()
        }
        webView.evaluateJavascript(script, null)
    }
}

internal fun applyWebViewDesktopMode(
    webView: WebView,
    desktopMode: Boolean,
    defaultUserAgent: String,
    reloadIfLoaded: Boolean = true,
) {
    webView.settings.userAgentString = if (desktopMode) DESKTOP_USER_AGENT else defaultUserAgent
    webView.settings.useWideViewPort = true
    webView.settings.loadWithOverviewMode = true
    if (reloadIfLoaded && !webView.url.isNullOrBlank()) {
        webView.reload()
    }
}

internal fun clearAllBrowserData(webViews: Collection<WebView>) {
    webViews.forEach { wv ->
        wv.clearCache(true)
        wv.clearFormData()
    }
    runCatching {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
    }
}

@SuppressLint("SetJavaScriptEnabled")
internal fun createConfiguredBrowserWebView(
    context: Context,
    tabId: String,
    initialUrl: String,
    initialDesktopMode: Boolean,
    initialTextZoom: Int,
    backgroundColorArgb: Int,
    shouldForceDark: () -> Boolean,
    isAmoledNow: () -> Boolean,
    onTabStateChange: (tabId: String, (BrowserTabState) -> BrowserTabState) -> Unit,
    onRecordHistory: (title: String, url: String) -> Unit,
    onOpenUrlInNewTab: (url: String) -> Unit,
    onFindMatchesChanged: (tabId: String, activeOrdinal: Int, totalMatches: Int) -> Unit,
): WebView {
    val defaultUa = WebSettings.getDefaultUserAgent(context)
    return WebView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
        setBackgroundColor(backgroundColorArgb)
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            setSupportMultipleWindows(true)
            javaScriptCanOpenWindowsAutomatically = false
            textZoom = initialTextZoom.coerceIn(70, 180)
            userAgentString = if (initialDesktopMode) DESKTOP_USER_AGENT else defaultUa
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                safeBrowsingEnabled = true
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                isAlgorithmicDarkeningAllowed = shouldForceDark()
            }
        }
        setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
            onFindMatchesChanged(tabId, activeMatchOrdinal, numberOfMatches)
        }
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val target = request?.url?.toString().orEmpty()
                if (!isAllowedWebScheme(target)) {
                    // Block file://, content://, javascript:, data:, intent://, etc.
                    return true
                }
                return false
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                val safeUrl = url?.takeIf { isAllowedWebScheme(it) }
                onTabStateChange(tabId) { current ->
                    current.copy(
                        url = safeUrl ?: current.url,
                        isNewTabPage = false,
                        isLoading = true,
                        canGoBack = view?.canGoBack() == true,
                        canGoForward = view?.canGoForward() == true,
                    )
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                val safeUrl = url?.takeIf { isAllowedWebScheme(it) }
                val resolvedTitle = view?.title?.takeIf { it.isNotBlank() }
                onTabStateChange(tabId) { current ->
                    val nextUrl = safeUrl ?: current.url
                    current.copy(
                        url = nextUrl,
                        title = resolvedTitle ?: extractBrowserHost(nextUrl),
                        isNewTabPage = false,
                        isLoading = false,
                        progress = 100,
                        canGoBack = view?.canGoBack() == true,
                        canGoForward = view?.canGoForward() == true,
                    )
                }
                if (safeUrl != null) {
                    onRecordHistory(resolvedTitle ?: extractBrowserHost(safeUrl), safeUrl)
                }
                if (view != null) {
                    val script = if (shouldForceDark()) {
                        buildForceDarkInjectionScript(isAmoled = isAmoledNow())
                    } else {
                        buildRemoveForceDarkScript()
                    }
                    view.evaluateJavascript(script, null)
                }
            }

            override fun doUpdateVisitedHistory(view: WebView?, url: String?, isReload: Boolean) {
                val safeUrl = url?.takeIf { isAllowedWebScheme(it) }
                onTabStateChange(tabId) { current ->
                    current.copy(
                        url = safeUrl ?: current.url,
                        canGoBack = view?.canGoBack() == true,
                        canGoForward = view?.canGoForward() == true,
                    )
                }
            }
        }
        webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                onTabStateChange(tabId) { current ->
                    current.copy(
                        progress = newProgress,
                        isLoading = newProgress in 1..99,
                    )
                }
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                if (!title.isNullOrBlank()) {
                    onTabStateChange(tabId) { current -> current.copy(title = title) }
                }
            }

            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: Message?,
            ): Boolean {
                val hitUrl = view?.hitTestResult?.extra?.takeIf { isAllowedWebScheme(it) }
                if (hitUrl != null) {
                    onOpenUrlInNewTab(hitUrl)
                    return false
                }
                // Capture target="_blank" URL safely without leaving the in-app browser.
                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                val probe = WebView(context).apply {
                    settings.allowFileAccess = false
                    settings.allowContentAccess = false
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(v: WebView?, request: WebResourceRequest?): Boolean {
                            val target = request?.url?.toString().orEmpty()
                            if (isAllowedWebScheme(target)) {
                                onOpenUrlInNewTab(target)
                            }
                            v?.destroy()
                            return true
                        }
                    }
                }
                transport.webView = probe
                resultMsg.sendToTarget()
                return true
            }
        }
        if (initialUrl.isNotBlank() && isAllowedWebScheme(initialUrl)) {
            loadUrl(initialUrl)
        }
    }
}
