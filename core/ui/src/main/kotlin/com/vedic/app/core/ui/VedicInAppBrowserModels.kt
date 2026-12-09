package com.vedic.app.core.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.os.Build
import android.os.Message
import android.util.Base64
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.RenderProcessGoneDetail
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.VisibleForTesting
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Calendar
import java.util.Locale
import java.util.UUID

enum class BrowserHomeStyle(val displayName: String, val subtitle: String) {
    CLEAN("Clean", "Minimal Vedic emblem, search engine dropdown & clean search bar"),
    MINIMAL("Minimal", "Pure search bar only — zero extra clutter"),
    STANDARD("Research Hub", "Search bar, saved bookmarks & curated archive cards"),
}

enum class BrowserHistoryRange(val label: String) {
    TODAY("Today"),
    THIS_WEEK("This Week"),
    THIS_MONTH("This Month"),
    ALL_TIME("All Time"),
}

data class BrowserSearchEngine(
    val id: String,
    val name: String,
    val searchUrlTemplate: String,
    val homeUrl: String,
    val isCustom: Boolean = false,
) {
    fun formatSearchUrl(query: String): String {
        val encoded = runCatching { URLEncoder.encode(query, "UTF-8") }.getOrDefault(query)
        val built = if (searchUrlTemplate.contains("%s")) {
            searchUrlTemplate.replace("%s", encoded)
        } else {
            "$searchUrlTemplate$encoded"
        }
        return if (isAllowedWebScheme(built)) built else "https://duckduckgo.com/?q=$encoded"
    }
}

val VEDIC_BUILTIN_SEARCH_ENGINES: List<BrowserSearchEngine> = listOf(
    BrowserSearchEngine(
        id = "duckduckgo",
        name = "DuckDuckGo",
        searchUrlTemplate = "https://duckduckgo.com/?q=%s",
        homeUrl = "https://duckduckgo.com",
    ),
    BrowserSearchEngine(
        id = "google",
        name = "Google",
        searchUrlTemplate = "https://www.google.com/search?q=%s",
        homeUrl = "https://www.google.com",
    ),
    BrowserSearchEngine(
        id = "google_ai",
        name = "Google AI Mode",
        searchUrlTemplate = "https://www.google.com/search?udm=50&aep=11&q=%s",
        homeUrl = "https://www.google.com/search?udm=50&aep=11",
    ),
    BrowserSearchEngine(
        id = "startpage",
        name = "Startpage",
        searchUrlTemplate = "https://www.startpage.com/do/search?q=%s",
        homeUrl = "https://www.startpage.com",
    ),
    BrowserSearchEngine(
        id = "brave",
        name = "Brave",
        searchUrlTemplate = "https://search.brave.com/search?q=%s",
        homeUrl = "https://search.brave.com",
    ),
    BrowserSearchEngine(
        id = "wikipedia",
        name = "Wikipedia",
        searchUrlTemplate = "https://en.wikipedia.org/w/index.php?search=%s",
        homeUrl = "https://en.wikipedia.org",
    ),
    BrowserSearchEngine(
        id = "qwant",
        name = "Qwant",
        searchUrlTemplate = "https://www.qwant.com/?q=%s",
        homeUrl = "https://www.qwant.com",
    ),
)

data class BrowserTabState(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "",
    val title: String = "New Tab",
    val isNewTabPage: Boolean = true,
    val isIncognito: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isDesktopMode: Boolean = false,
    val textZoomPercent: Int = 100,
)

data class BrowserBookmark(
    val title: String,
    val url: String,
    val subtitle: String = "",
    val isSacredPreset: Boolean = false,
)

data class BrowserHistoryEntry(
    val title: String,
    val url: String,
    val visitedAtMillis: Long = System.currentTimeMillis(),
)

data class BrowserSearchHistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val query: String,
    val engineId: String,
    val searchedAtMillis: Long = System.currentTimeMillis(),
)

data class BrowserPreferences(
    val selectedSearchEngineId: String = "duckduckgo",
    val customSearchEngines: List<BrowserSearchEngine> = emptyList(),
    val homeStyle: BrowserHomeStyle = BrowserHomeStyle.CLEAN,
    val showQuickLinksOnHome: Boolean = false,
    val showBookmarksOnHome: Boolean = false,
    val forceDarkWebsites: Boolean? = null, // null = follow app dark mode; non-null = explicit user setting
    val forceDarkAmoled: Boolean = false,
    val lockIncognitoWhenLeaving: Boolean = false,
    val incognitoPinSalt: String = "",
    val incognitoPinHash: String = "",
) {
    val hasCustomIncognitoPin: Boolean
        get() = incognitoPinSalt.isNotBlank() && incognitoPinHash.isNotBlank()

    fun allSearchEngines(): List<BrowserSearchEngine> =
        VEDIC_BUILTIN_SEARCH_ENGINES + customSearchEngines

    fun activeSearchEngine(): BrowserSearchEngine =
        allSearchEngines().firstOrNull { it.id == selectedSearchEngineId }
            ?: VEDIC_BUILTIN_SEARCH_ENGINES.first()
}

val VEDIC_QUICK_LINKS: List<BrowserBookmark> = listOf(
    BrowserBookmark(
        title = "Sanskrit Wikisource",
        url = "https://sa.wikisource.org/wiki/%E0%A4%AE%E0%A5%81%E0%A4%96%E0%A5%8D%E0%A4%AF%E0%A4%AA%E0%A5%83%E0%A4%B7%E0%A5%8D%E0%A4%A0%E0%A4%AE%E0%A5%8D",
        subtitle = "Primary Sanskrit editions (CC BY-SA)",
        isSacredPreset = true,
    ),
    BrowserBookmark(
        title = "Odia Wikisource",
        url = "https://or.wikisource.org/wiki/%E0%AC%AA%E0%AD%8D%E0%AC%B0%E0%AC%A7%E0%AC%BE%E0%AC%A8_%E0%AC%AA%E0%AD%83%E0%AC%B7%E0%AD%8D%E0%AC%A0%E0%AC%BE",
        subtitle = "Odia Bhagabata & classical Odisha texts",
        isSacredPreset = true,
    ),
    BrowserBookmark(
        title = "WisdomLib",
        url = "https://www.wisdomlib.org",
        subtitle = "Hinduism glossary & commentaries",
        isSacredPreset = true,
    ),
    BrowserBookmark(
        title = "GRETIL Archive",
        url = "https://gretil.sub.uni-goettingen.de",
        subtitle = "Göttingen Sanskrit electronic corpus",
        isSacredPreset = true,
    ),
    BrowserBookmark(
        title = "IITK Gita Supersite",
        url = "https://www.gitasupersite.iitk.ac.in",
        subtitle = "Multi-acharya Gita reference",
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
    return text.substring(0, 8000);
  } catch (e) {
    return '';
  }
})();
"""

fun computeHistoryCutoffMillis(
    range: BrowserHistoryRange,
    nowMillis: Long = System.currentTimeMillis(),
): Long = when (range) {
    BrowserHistoryRange.TODAY -> {
        Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
    BrowserHistoryRange.THIS_WEEK -> nowMillis - 7L * 24L * 60L * 60L * 1000L
    BrowserHistoryRange.THIS_MONTH -> nowMillis - 30L * 24L * 60L * 60L * 1000L
    BrowserHistoryRange.ALL_TIME -> 0L
}

internal fun isAllowedWebScheme(rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    if (trimmed.isEmpty()) return false
    return runCatching {
        val scheme = URI(trimmed).scheme?.lowercase(Locale.ROOT)
        scheme == "http" || scheme == "https"
    }.getOrDefault(false)
}

fun normalizeSafeBrowserUrl(
    raw: String,
    defaultEngine: BrowserSearchEngine = VEDIC_BUILTIN_SEARCH_ENGINES.first(),
): String {
    val trimmed = raw.trim()
    if (trimmed.isEmpty()) return defaultEngine.homeUrl
    if (trimmed.startsWith("https://", ignoreCase = true) || trimmed.startsWith("http://", ignoreCase = true)) {
        return if (isAllowedWebScheme(trimmed)) trimmed else defaultEngine.homeUrl
    }
    val hasExplicitScheme = trimmed.contains("://") ||
        (trimmed.contains(':') && trimmed.substringBefore(':').matches(Regex("^[a-zA-Z][a-zA-Z0-9+.-]*$")))
    if (hasExplicitScheme) {
        return defaultEngine.homeUrl
    }
    return "https://$trimmed"
}

fun isLikelySearchQuery(input: String): Boolean {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return false
    if (trimmed.startsWith("https://", ignoreCase = true) || trimmed.startsWith("http://", ignoreCase = true)) {
        return false
    }
    if (trimmed.contains(" ") || !trimmed.contains(".")) return true
    return trimmed.endsWith(".") || trimmed.startsWith(".")
}

fun normalizeUserAddressOrSearch(
    input: String,
    engine: BrowserSearchEngine = VEDIC_BUILTIN_SEARCH_ENGINES.first(),
): String {
    val trimmed = input.trim()
    if (trimmed.isEmpty()) return engine.homeUrl
    if (trimmed.startsWith("https://", ignoreCase = true) || trimmed.startsWith("http://", ignoreCase = true)) {
        return if (isAllowedWebScheme(trimmed)) trimmed else engine.formatSearchUrl(trimmed)
    }
    val hasExplicitUnsafeScheme = trimmed.contains(':') &&
        trimmed.substringBefore(':').matches(Regex("^[a-zA-Z][a-zA-Z0-9+.-]*$")) &&
        !trimmed.substringAfter(':').matches(Regex("^\\d+(/.*)?$"))
    if (hasExplicitUnsafeScheme) {
        return engine.formatSearchUrl(trimmed)
    }
    if (!trimmed.contains(" ") && trimmed.contains(".")) {
        val candidate = "https://$trimmed"
        if (isAllowedWebScheme(candidate)) return candidate
    }
    return engine.formatSearchUrl(trimmed)
}

fun extractBrowserHost(url: String): String = runCatching {
    URI(url).host?.removePrefix("www.")?.takeIf { it.isNotBlank() } ?: url
}.getOrDefault(url)

fun validateCustomSearchTemplate(name: String, rawTemplate: String): String? {
    if (name.trim().isEmpty()) return "Enter a search engine name."
    val trimmed = rawTemplate.trim()
    val probe = trimmed.replace("%s", "dharma")
    if (!isAllowedWebScheme(probe)) {
        return "Search URL must start with https:// or http://"
    }
    if (!trimmed.contains("%s")) {
        return "Search URL template must include %s where the query goes (e.g. https://site.org/?q=%s)."
    }
    return null
}

/**
 * Upgraded persistent Force-Dark & AMOLED DOM + CSS engine.
 *
 * Solves stubborn white containers, fixed white toolbars, transparent root canvas flashes,
 * CSS `color-scheme: only light`, and dynamically rendered React/Vue SPA elements via a
 * debounced `MutationObserver` + luminance-aware container darkening without inverting photos/videos/SVGs.
 */
internal fun buildForceDarkInjectionScript(isAmoled: Boolean): String {
    val bgHex = if (isAmoled) "#000000" else "#121212"
    val surfaceHex = if (isAmoled) "#0A0A0C" else "#1C1B1E"
    val elevatedHex = if (isAmoled) "#131317" else "#252429"
    val borderHex = if (isAmoled) "#26262C" else "#32323A"
    return """
        (function() {
          try {
            window.__vedicForceDark = true;
            window.__vedicAmoled = $isAmoled;
            var bgHex = '$bgHex';
            var surfaceHex = '$surfaceHex';
            var elevatedHex = '$elevatedHex';
            var borderHex = '$borderHex';

            if (document.head) {
              var meta = document.querySelector('meta[name="color-scheme"]');
              if (!meta) {
                meta = document.createElement('meta');
                meta.name = 'color-scheme';
                document.head.appendChild(meta);
              }
              meta.content = 'dark';
            }

            if (!window.__vedicOrigMatchMedia && window.matchMedia) {
              window.__vedicOrigMatchMedia = window.matchMedia.bind(window);
              window.matchMedia = function(q) {
                if (window.__vedicForceDark && typeof q === 'string' && q.indexOf('prefers-color-scheme') !== -1) {
                  var isDarkQuery = q.indexOf('dark') !== -1;
                  return {
                    matches: isDarkQuery,
                    media: q,
                    onchange: null,
                    addListener: function() {},
                    removeListener: function() {},
                    addEventListener: function() {},
                    removeEventListener: function() {},
                    dispatchEvent: function() { return false; }
                  };
                }
                return window.__vedicOrigMatchMedia(q);
              };
            }

            var styleId = 'vedic-force-dark-style';
            var style = document.getElementById(styleId);
            if (!style) {
              style = document.createElement('style');
              style.id = styleId;
              (document.head || document.documentElement).appendChild(style);
            }
            style.textContent =
              ':root, html { color-scheme: dark !important; background-color: ' + bgHex + ' !important; color: #ECE8E1 !important; } ' +
              'body { background-color: ' + bgHex + ' !important; color: #ECE8E1 !important; } ' +
              'input, textarea, select, [contenteditable="true"], [role="searchbox"], [role="combobox"] { background-color: ' + elevatedHex + ' !important; color: #F2EEE8 !important; border-color: ' + borderHex + ' !important; caret-color: #FFAD78 !important; } ' +
              'button, [role="button"] { border-color: ' + borderHex + ' !important; color: #ECE8E1; } ' +
              'a, a * { color: #FFAD78 !important; } ' +
              'table, th, td, blockquote, pre, code, hr { border-color: ' + borderHex + ' !important; } ' +
              'pre, code { background-color: ' + surfaceHex + ' !important; color: #EDE9E3 !important; } ' +
              '::placeholder { color: #A69E95 !important; opacity: 1 !important; } ' +
              'img, picture, video, canvas { color: inherit; }';

            function parseRgbLum(str) {
              if (!str || str === 'transparent') return null;
              var m = str.match(/rgba?\(\s*(\d+),\s*(\d+),\s*(\d+)(?:,\s*([\d.]+))?\s*\)/);
              if (!m) return null;
              var a = m[4] !== undefined ? parseFloat(m[4]) : 1;
              if (a < 0.10) return null;
              var r = parseInt(m[1], 10), g = parseInt(m[2], 10), b = parseInt(m[3], 10);
              return (0.299 * r + 0.587 * g + 0.114 * b) / 255.0;
            }

            function processElement(el) {
              if (!el || el.nodeType !== 1) return;
              var tag = el.tagName;
              if (tag === 'IMG' || tag === 'VIDEO' || tag === 'CANVAS' || tag === 'PICTURE' || tag === 'SCRIPT' || tag === 'STYLE' || tag === 'IFRAME') return;
              if (tag === 'SVG') {
                var rect = el.getBoundingClientRect ? el.getBoundingClientRect() : null;
                if (rect && rect.width > 0 && rect.width <= 38 && rect.height <= 38) {
                  var svgCs = null;
                  try { svgCs = window.getComputedStyle(el); } catch (_) {}
                  if (svgCs) {
                    var fLum = parseRgbLum(svgCs.fill);
                    if (fLum !== null && fLum < 0.30) el.style.setProperty('fill', '#ECE8E1', 'important');
                    var sLum = parseRgbLum(svgCs.stroke);
                    if (sLum !== null && sLum < 0.30) el.style.setProperty('stroke', '#ECE8E1', 'important');
                  }
                }
                return;
              }
              var cs = null;
              try { cs = window.getComputedStyle(el); } catch (_) { return; }
              if (!cs) return;
              var bgLum = parseRgbLum(cs.backgroundColor);
              if (bgLum !== null) {
                if (bgLum > 0.34) {
                  var isShell = (tag === 'BODY' || tag === 'HTML' || tag === 'MAIN');
                  var isInteractive = (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT' || tag === 'BUTTON' || el.getAttribute('role') === 'searchbox');
                  var targetBg = isShell ? bgHex : (isInteractive ? elevatedHex : surfaceHex);
                  el.style.setProperty('background-color', targetBg, 'important');
                  if (cs.backgroundImage && cs.backgroundImage.indexOf('gradient') !== -1 && cs.backgroundImage.indexOf('url(') === -1) {
                    el.style.setProperty('background-image', 'none', 'important');
                  }
                } else if (window.__vedicAmoled && bgLum < 0.16 && (tag === 'BODY' || tag === 'HTML' || tag === 'MAIN' || tag === 'HEADER' || tag === 'NAV' || tag === 'FOOTER')) {
                  el.style.setProperty('background-color', '#000000', 'important');
                }
              } else if (cs.backgroundImage && cs.backgroundImage.indexOf('gradient') !== -1 && cs.backgroundImage.indexOf('url(') === -1 && (tag === 'HEADER' || tag === 'NAV' || tag === 'BODY' || tag === 'DIV')) {
                el.style.setProperty('background-image', 'none', 'important');
              }
              var fgLum = parseRgbLum(cs.color);
              if (fgLum !== null && fgLum < 0.46 && tag !== 'A') {
                el.style.setProperty('color', '#ECE8E1', 'important');
              }
              var borderLum = parseRgbLum(cs.borderTopColor);
              if (borderLum !== null && borderLum > 0.45) {
                el.style.setProperty('border-color', borderHex, 'important');
              }
            }

            window.__vedicApplyDarkPass = function() {
              if (!window.__vedicForceDark) return;
              var nodes = document.querySelectorAll('body, header, nav, main, section, article, aside, footer, div, form, input, textarea, select, button, ul, ol, li, table, thead, tbody, tr, td, th, dl, dt, dd, blockquote, pre, code, p, span, label, strong, em, small, h1, h2, h3, h4, h5, h6, svg');
              var maxNodes = Math.min(nodes.length, 2400);
              for (var i = 0; i < maxNodes; i++) {
                processElement(nodes[i]);
              }
            };

            if (window.requestAnimationFrame) {
              window.requestAnimationFrame(window.__vedicApplyDarkPass);
            } else {
              window.__vedicApplyDarkPass();
            }

            if (!window.__vedicDarkObserver && document.documentElement && window.MutationObserver) {
              var timer = null;
              window.__vedicDarkObserver = new MutationObserver(function() {
                if (!window.__vedicForceDark) return;
                if (timer) return;
                timer = setTimeout(function() {
                  timer = null;
                  if (window.__vedicApplyDarkPass) window.__vedicApplyDarkPass();
                }, 120);
              });
              window.__vedicDarkObserver.observe(document.documentElement, {
                childList: true,
                subtree: true,
                attributes: false
              });
            }
          } catch (_) {}
        })();
    """.trimIndent()
}

internal fun buildRemoveForceDarkScript(): String = """
    (function() {
      try {
        window.__vedicForceDark = false;
        var existing = document.getElementById('vedic-force-dark-style');
        if (existing) existing.remove();
        var meta = document.querySelector('meta[name="color-scheme"]');
        if (meta) meta.content = 'light';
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
    runCatching {
        webView.settings.userAgentString = if (desktopMode) DESKTOP_USER_AGENT else defaultUserAgent.ifBlank { null }
        webView.settings.useWideViewPort = true
        webView.settings.loadWithOverviewMode = true
        if (reloadIfLoaded && !webView.url.isNullOrBlank()) {
            webView.reload()
        }
    }
}

internal fun clearAllBrowserData(webViews: Collection<WebView>) {
    webViews.forEach { wv ->
        wv.clearCache(true)
        wv.clearFormData()
        wv.clearHistory()
    }
    runCatching {
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData()
    }
}

internal fun scrubIncognitoSessionData(webViews: Collection<WebView>) {
    webViews.forEach { wv ->
        wv.clearCache(true)
        wv.clearFormData()
        wv.clearHistory()
    }
    runCatching {
        CookieManager.getInstance().removeSessionCookies(null)
        CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData()
    }
}

internal fun createConfiguredBrowserWebViewOrNull(
    context: Context,
    tabId: String,
    initialUrl: String,
    isIncognito: Boolean,
    initialDesktopMode: Boolean,
    initialTextZoom: Int,
    backgroundColorArgb: Int,
    shouldForceDark: (url: String) -> Boolean,
    isAmoledNow: () -> Boolean,
    currentShieldConfig: () -> VedicShieldConfig = { VedicShieldConfig() },
    onShieldBlocked: (VedicShieldBlockKind, String) -> Unit = { _, _ -> },
    onTabStateChange: (tabId: String, (BrowserTabState) -> BrowserTabState) -> Unit,
    onRecordHistory: (title: String, url: String) -> Unit,
    onOpenUrlInNewTab: (url: String, incognito: Boolean) -> Unit,
    onStartDownload: (url: String, userAgent: String, contentDisposition: String, mimeType: String, contentLength: Long) -> Unit,
    onFindMatchesChanged: (tabId: String, activeOrdinal: Int, totalMatches: Int) -> Unit,
    onWebRendererCrashed: (tabId: String) -> Unit = {},
): WebView? = runCatching {
    createConfiguredBrowserWebView(
        context = context,
        tabId = tabId,
        initialUrl = initialUrl,
        isIncognito = isIncognito,
        initialDesktopMode = initialDesktopMode,
        initialTextZoom = initialTextZoom,
        backgroundColorArgb = backgroundColorArgb,
        shouldForceDark = shouldForceDark,
        isAmoledNow = isAmoledNow,
        currentShieldConfig = currentShieldConfig,
        onShieldBlocked = onShieldBlocked,
        onTabStateChange = onTabStateChange,
        onRecordHistory = onRecordHistory,
        onOpenUrlInNewTab = onOpenUrlInNewTab,
        onStartDownload = onStartDownload,
        onFindMatchesChanged = onFindMatchesChanged,
        onWebRendererCrashed = onWebRendererCrashed,
    )
}.getOrNull()

@SuppressLint("SetJavaScriptEnabled")
internal fun createConfiguredBrowserWebView(
    context: Context,
    tabId: String,
    initialUrl: String,
    isIncognito: Boolean,
    initialDesktopMode: Boolean,
    initialTextZoom: Int,
    backgroundColorArgb: Int,
    shouldForceDark: (url: String) -> Boolean,
    isAmoledNow: () -> Boolean,
    currentShieldConfig: () -> VedicShieldConfig = { VedicShieldConfig() },
    onShieldBlocked: (VedicShieldBlockKind, String) -> Unit = { _, _ -> },
    onTabStateChange: (tabId: String, (BrowserTabState) -> BrowserTabState) -> Unit,
    onRecordHistory: (title: String, url: String) -> Unit,
    onOpenUrlInNewTab: (url: String, incognito: Boolean) -> Unit,
    onStartDownload: (url: String, userAgent: String, contentDisposition: String, mimeType: String, contentLength: Long) -> Unit,
    onFindMatchesChanged: (tabId: String, activeOrdinal: Int, totalMatches: Int) -> Unit,
    onWebRendererCrashed: (tabId: String) -> Unit = {},
): WebView {
    val defaultUa = runCatching { WebSettings.getDefaultUserAgent(context) }.getOrDefault("")
    return WebView(context).apply {
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
        setBackgroundColor(backgroundColorArgb)
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            @Suppress("DEPRECATION")
            databaseEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            setSupportMultipleWindows(true)
            javaScriptCanOpenWindowsAutomatically = false
            if (isIncognito) {
                cacheMode = WebSettings.LOAD_NO_CACHE
                @Suppress("DEPRECATION")
                saveFormData = false
            }
            textZoom = initialTextZoom.coerceIn(70, 180)
            if (initialDesktopMode) {
                userAgentString = DESKTOP_USER_AGENT
            } else if (defaultUa.isNotBlank()) {
                userAgentString = defaultUa
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                safeBrowsingEnabled = true
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                isAlgorithmicDarkeningAllowed = shouldForceDark(initialUrl)
            }
        }
        VedicShieldEngine.applyWebViewPrivacySettings(
            webView = this,
            pageUrl = initialUrl,
            config = currentShieldConfig(),
            isIncognito = isIncognito,
        )
        setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
            onFindMatchesChanged(tabId, activeMatchOrdinal, numberOfMatches)
        }
        setDownloadListener { url, userAgent, contentDisposition, mimetype, contentLength ->
            if (isAllowedWebScheme(url)) {
                onStartDownload(
                    url,
                    userAgent.orEmpty(),
                    contentDisposition.orEmpty(),
                    mimetype.orEmpty(),
                    contentLength,
                )
            }
        }
        webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val target = request?.url?.toString().orEmpty()
                if (!isAllowedWebScheme(target)) return true
                if (request?.isForMainFrame == true) {
                    val shieldCfg = currentShieldConfig()
                    val host = VedicShieldEngine.normalizeHost(target)
                    if (shieldCfg.malwareProtection &&
                        VedicShieldEngine.isMaliciousDomain(host) &&
                        !shieldCfg.isTemporarilyPaused(host) &&
                        !shieldCfg.isSiteAllowlisted(host)
                    ) {
                        onShieldBlocked(VedicShieldBlockKind.MALWARE, target)
                        val warnHtml = VedicShieldEngine.buildMalwareWarningHtml(target, host)
                        view?.post { view.loadDataWithBaseURL("about:blank", warnHtml, "text/html", "UTF-8", target) }
                        return true
                    }
                    val (cleaned, upgradeKind) = VedicShieldEngine.cleanNavigationUrl(target, shieldCfg)
                    if (upgradeKind != null) {
                        onShieldBlocked(upgradeKind, cleaned)
                    }
                    if (cleaned != target) {
                        view?.post { view.loadUrl(cleaned) }
                        return true
                    }
                }
                return false
            }

            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                val reqUrl = request?.url?.toString().orEmpty()
                if (reqUrl.isEmpty()) return null
                val shieldCfg = currentShieldConfig()
                val docUrl = view?.let { wv -> runCatching { wv.url }.getOrNull() }
                val resType = VedicShieldEngine.inferResourceType(request, reqUrl)
                val blockKind = VedicShieldEngine.evaluateSubresource(
                    url = reqUrl,
                    docUrl = docUrl,
                    resourceType = resType,
                    isMainFrame = request?.isForMainFrame == true,
                    config = shieldCfg,
                ) ?: return null
                onShieldBlocked(blockKind, docUrl ?: reqUrl)
                return VedicShieldEngine.createSyntheticBlockedResponse(reqUrl, resType)
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                val safeUrl = url?.takeIf { isAllowedWebScheme(it) }
                val shieldCfg = currentShieldConfig()
                if (view != null) {
                    VedicShieldEngine.applyWebViewPrivacySettings(view, safeUrl, shieldCfg, isIncognito)
                    view.evaluateJavascript(VedicShieldEngine.buildEarlyShieldScript(shieldCfg, safeUrl), null)
                }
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

            override fun onPageCommitVisible(view: WebView?, url: String?) {
                if (view != null) {
                    val shieldCfg = currentShieldConfig()
                    view.evaluateJavascript(VedicShieldEngine.buildEarlyShieldScript(shieldCfg, url), null)
                    if (shouldForceDark(url.orEmpty())) {
                        view.evaluateJavascript(buildForceDarkInjectionScript(isAmoled = isAmoledNow()), null)
                    }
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
                if (!isIncognito && safeUrl != null) {
                    onRecordHistory(resolvedTitle ?: extractBrowserHost(safeUrl), safeUrl)
                }
                if (view != null) {
                    val shieldCfg = currentShieldConfig()
                    view.evaluateJavascript(VedicShieldEngine.buildEarlyShieldScript(shieldCfg, safeUrl), null)
                    val script = if (shouldForceDark(safeUrl.orEmpty())) {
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

            override fun onRenderProcessGone(view: WebView?, detail: RenderProcessGoneDetail?): Boolean {
                runCatching {
                    (view?.parent as? ViewGroup)?.removeView(view)
                    view?.stopLoading()
                    view?.destroy()
                }
                onWebRendererCrashed(tabId)
                return true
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
                val shieldCfg = currentShieldConfig()
                val parentUrl = view?.url
                if (!VedicShieldEngine.shouldAllowPopupWindow(parentUrl, isUserGesture, shieldCfg)) {
                    onShieldBlocked(VedicShieldBlockKind.POPUP, parentUrl.orEmpty())
                    return false
                }
                val hitUrl = view?.hitTestResult?.extra?.takeIf { isAllowedWebScheme(it) }
                if (hitUrl != null) {
                    onOpenUrlInNewTab(hitUrl, isIncognito)
                    return false
                }
                val transport = resultMsg?.obj as? WebView.WebViewTransport ?: return false
                val probe = runCatching {
                    WebView(context).apply {
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(v: WebView?, request: WebResourceRequest?): Boolean {
                                val target = request?.url?.toString().orEmpty()
                                if (isAllowedWebScheme(target)) {
                                    onOpenUrlInNewTab(target, isIncognito)
                                }
                                v?.destroy()
                                return true
                            }
                        }
                    }
                }.getOrNull() ?: return false
                transport.webView = probe
                resultMsg.sendToTarget()
                return true
            }
        }
        if (initialUrl.isNotBlank() && isAllowedWebScheme(initialUrl)) {
            val (cleanedInitial, upgradeKind) = VedicShieldEngine.cleanNavigationUrl(initialUrl, currentShieldConfig())
            if (upgradeKind != null) {
                onShieldBlocked(upgradeKind, cleanedInitial)
            }
            loadUrl(cleanedInitial)
        }
    }
}

/**
 * Lightweight local persistence helper for Vedic Research Browser settings,
 * custom search engines, bookmarks, browsing history, search history, and downloads.
 */
internal class BrowserPersistenceStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("vedic_browser_prefs", Context.MODE_PRIVATE)

    fun loadPreferences(): BrowserPreferences {
        val raw = prefs.getString(KEY_PREFS, null) ?: return BrowserPreferences()
        return runCatching {
            val obj = JSONObject(raw)
            val customList = mutableListOf<BrowserSearchEngine>()
            val customArray = obj.optJSONArray("customSearchEngines") ?: JSONArray()
            for (i in 0 until customArray.length()) {
                val item = customArray.optJSONObject(i) ?: continue
                val id = item.optString("id")
                val name = item.optString("name")
                val template = item.optString("searchUrlTemplate")
                val home = item.optString("homeUrl")
                if (id.isNotBlank() && name.isNotBlank() && template.isNotBlank()) {
                    customList.add(
                        BrowserSearchEngine(
                            id = id,
                            name = name,
                            searchUrlTemplate = template,
                            homeUrl = home.ifBlank { extractBrowserHost(template) },
                            isCustom = true,
                        ),
                    )
                }
            }
            val homeStyle = runCatching {
                BrowserHomeStyle.valueOf(obj.optString("homeStyle", BrowserHomeStyle.CLEAN.name))
            }.getOrDefault(BrowserHomeStyle.CLEAN)

            val forceDark = if (obj.has("forceDarkWebsites") && !obj.isNull("forceDarkWebsites")) {
                obj.getBoolean("forceDarkWebsites")
            } else {
                null
            }

            BrowserPreferences(
                selectedSearchEngineId = obj.optString("selectedSearchEngineId", "duckduckgo"),
                customSearchEngines = customList,
                homeStyle = homeStyle,
                showQuickLinksOnHome = obj.optBoolean("showQuickLinksOnHome", false),
                showBookmarksOnHome = obj.optBoolean("showBookmarksOnHome", false),
                forceDarkWebsites = forceDark,
                forceDarkAmoled = obj.optBoolean("forceDarkAmoled", false),
                lockIncognitoWhenLeaving = obj.optBoolean("lockIncognitoWhenLeaving", false),
                incognitoPinSalt = obj.optString("incognitoPinSalt", ""),
                incognitoPinHash = obj.optString("incognitoPinHash", ""),
            )
        }.getOrDefault(BrowserPreferences())
    }

    fun savePreferences(config: BrowserPreferences) {
        val customArr = JSONArray()
        config.customSearchEngines.forEach { engine ->
            customArr.put(
                JSONObject().apply {
                    put("id", engine.id)
                    put("name", engine.name)
                    put("searchUrlTemplate", engine.searchUrlTemplate)
                    put("homeUrl", engine.homeUrl)
                },
            )
        }
        val payload = JSONObject().apply {
            put("selectedSearchEngineId", config.selectedSearchEngineId)
            put("customSearchEngines", customArr)
            put("homeStyle", config.homeStyle.name)
            put("showQuickLinksOnHome", config.showQuickLinksOnHome)
            put("showBookmarksOnHome", config.showBookmarksOnHome)
            if (config.forceDarkWebsites != null) {
                put("forceDarkWebsites", config.forceDarkWebsites)
            } else {
                put("forceDarkWebsites", JSONObject.NULL)
            }
            put("forceDarkAmoled", config.forceDarkAmoled)
            put("lockIncognitoWhenLeaving", config.lockIncognitoWhenLeaving)
            put("incognitoPinSalt", config.incognitoPinSalt)
            put("incognitoPinHash", config.incognitoPinHash)
        }
        prefs.edit().putString(KEY_PREFS, payload.toString()).apply()
    }

    fun loadUserBookmarks(): List<BrowserBookmark> {
        val raw = prefs.getString(KEY_BOOKMARKS, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val url = o.optString("url")
                    if (isAllowedWebScheme(url)) {
                        add(
                            BrowserBookmark(
                                title = o.optString("title"),
                                url = url,
                                subtitle = o.optString("subtitle"),
                                isSacredPreset = false,
                            ),
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveUserBookmarks(items: List<BrowserBookmark>) {
        val arr = JSONArray()
        items.filterNot { it.isSacredPreset }.forEach { bm ->
            arr.put(
                JSONObject().apply {
                    put("title", bm.title)
                    put("url", bm.url)
                    put("subtitle", bm.subtitle)
                },
            )
        }
        prefs.edit().putString(KEY_BOOKMARKS, arr.toString()).apply()
    }

    fun loadBrowsingHistory(): List<BrowserHistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val url = o.optString("url")
                    if (isAllowedWebScheme(url)) {
                        add(
                            BrowserHistoryEntry(
                                title = o.optString("title"),
                                url = url,
                                visitedAtMillis = o.optLong("visitedAtMillis", 0L),
                            ),
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveBrowsingHistory(entries: List<BrowserHistoryEntry>) {
        val arr = JSONArray()
        entries.take(200).forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("title", entry.title)
                    put("url", entry.url)
                    put("visitedAtMillis", entry.visitedAtMillis)
                },
            )
        }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun loadSearchHistory(): List<BrowserSearchHistoryEntry> {
        val raw = prefs.getString(KEY_SEARCH_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val query = o.optString("query")
                    if (query.isNotBlank()) {
                        add(
                            BrowserSearchHistoryEntry(
                                id = o.optString("id", UUID.randomUUID().toString()),
                                query = query,
                                engineId = o.optString("engineId", "duckduckgo"),
                                searchedAtMillis = o.optLong("searchedAtMillis", 0L),
                            ),
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveSearchHistory(entries: List<BrowserSearchHistoryEntry>) {
        val arr = JSONArray()
        entries.take(200).forEach { entry ->
            arr.put(
                JSONObject().apply {
                    put("id", entry.id)
                    put("query", entry.query)
                    put("engineId", entry.engineId)
                    put("searchedAtMillis", entry.searchedAtMillis)
                },
            )
        }
        prefs.edit().putString(KEY_SEARCH_HISTORY, arr.toString()).apply()
    }

    private companion object {
        const val KEY_PREFS = "browser_preferences_v1"
        const val KEY_BOOKMARKS = "browser_user_bookmarks_v1"
        const val KEY_HISTORY = "browser_browsing_history_v1"
        const val KEY_SEARCH_HISTORY = "browser_search_history_v1"
    }
}

private fun deriveIncognitoPinDigest(pin: String, saltBytes: ByteArray): ByteArray {
    var digest = ByteArray(0)
    val md = MessageDigest.getInstance("SHA-256")
    val pinBytes = pin.toByteArray(Charsets.UTF_8)
    repeat(2048) { round ->
        md.reset()
        md.update(saltBytes)
        md.update(pinBytes)
        if (round > 0) md.update(digest)
        digest = md.digest()
    }
    return digest
}

internal fun createBrowserIncognitoPinCredentials(pin: String): Pair<String, String> {
    val saltBytes = ByteArray(16).also { SecureRandom().nextBytes(it) }
    val digest = deriveIncognitoPinDigest(pin, saltBytes)
    return Base64.encodeToString(saltBytes, Base64.NO_WRAP) to
        Base64.encodeToString(digest, Base64.NO_WRAP)
}

internal fun verifyBrowserIncognitoPin(pin: String, prefs: BrowserPreferences): Boolean {
    if (!prefs.hasCustomIncognitoPin || pin.isEmpty()) return false
    val saltBytes = runCatching { Base64.decode(prefs.incognitoPinSalt, Base64.NO_WRAP) }.getOrNull() ?: return false
    val expected = runCatching { Base64.decode(prefs.incognitoPinHash, Base64.NO_WRAP) }.getOrNull() ?: return false
    val actual = deriveIncognitoPinDigest(pin, saltBytes)
    return MessageDigest.isEqual(expected, actual)
}

/**
 * Process-lifetime session holder so open Browser & Incognito tabs and lock state
 * survive tab navigation across Home, Library, Study, Notes, AI, and Settings.
 */
internal object VedicBrowserSessionHolder {
    var tabs: MutableList<BrowserTabState> = mutableListOf()
    var activeTabId: String = ""
    var isIncognitoLocked: Boolean = false
    var initialized: Boolean = false

    @VisibleForTesting
    internal fun reset() {
        tabs.clear()
        activeTabId = ""
        isIncognitoLocked = false
        initialized = false
    }
}

@VisibleForTesting
fun resetVedicBrowserSessionForTest() {
    VedicBrowserSessionHolder.reset()
}
