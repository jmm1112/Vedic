package app.eddy.browser.browser

import app.eddy.browser.R
import app.eddy.browser.util.str
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.os.Message
import android.util.Log
import android.webkit.HttpAuthHandler
import android.webkit.RenderProcessGoneDetail
import android.webkit.SslErrorHandler
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import app.eddy.browser.data.models.ExternalLinks
import app.eddy.browser.privacy.ContentBlocker
import app.eddy.browser.privacy.NetworkRule
import app.eddy.browser.util.UrlUtils
import java.io.ByteArrayInputStream

class EddyWebViewClient(
    private val tab: BrowserTab,
    private val host: BrowserHost,
    private val factory: WebViewFactory,
) : WebViewClient() {

    /**
     * A blocked image answers with a transparent pixel: an error made WebView draw its broken-image placeholder
     * where the ad used to be. Anything else fails like a network error, as in other blockers, so scripts and
     * fetches see the request was blocked instead of loading an empty file.
     */
    private fun blocked(request: WebResourceRequest): WebResourceResponse {
        val accept = request.requestHeaders["Accept"].orEmpty()
        val url = request.url.toString().substringBefore('?').lowercase()
        val image = accept.contains("image/") || IMAGE_SUFFIXES.any { url.endsWith(it) }
        val mime = when {
            image -> "image/gif"
            accept.contains("text/css") || url.endsWith(".css") -> "text/css"
            accept.contains("javascript") || url.endsWith(".js") -> "application/javascript"
            accept.contains("text/html") -> "text/html"
            else -> "text/plain"
        }
        if (image) return WebResourceResponse(mime, null, 200, "OK", mapOf("Cache-Control" to "no-store"), ByteArrayInputStream(TRANSPARENT_GIF))
        return WebResourceResponse(mime, null, 200, "OK", mapOf("Cache-Control" to "no-store"), FailingStream)
    }

    override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
        val uri = request.url
        val scheme = uri.scheme?.lowercase().orEmpty()
        when (scheme) {
            "http", "https" -> {
                val url = uri.toString()
                if (request.isForMainFrame && blockAdNavigation(view, url, request.hasGesture() && !request.isRedirect)) return true
                if (request.isForMainFrame && request.hasGesture() && openInApp(view, uri)) return true
                val upgraded = factory.upgrade(url)
                // The upgraded page redirects straight back to http: upgrading again would loop forever.
                if (request.isForMainFrame && request.isRedirect && upgraded != url &&
                    tab.httpsUpgradedFrom?.let { UrlUtils.host(it) == UrlUtils.host(url) } == true
                ) {
                    view.stopLoading()
                    (view as? EddyWebView)?.let(factory::applyUnpaintedBackground)
                    tab.markError(PageError(ErrorKind.INSECURE, url, ""), url)
                    tab.security = Security.INSECURE
                    return true
                }
                if (request.isForMainFrame && upgraded != url) {
                    tab.httpsUpgradedFrom = url
                    view.loadUrl(upgraded)
                    return true
                }
                if (request.isForMainFrame) {
                    // Keep the marker for the upgraded URL itself; drop it once the tab moves somewhere else.
                    if (tab.httpsUpgradedFrom?.let { UrlUtils.host(it) != UrlUtils.host(url) } == true) tab.httpsUpgradedFrom = null
                    (view as? EddyWebView)?.let { factory.prepare(tab, it, url) }
                    val clean = factory.stripTracking(tab, url)
                    if (clean != url) {
                        view.loadUrl(clean)
                        return true
                    }
                }
                return false
            }
            "about", "data", "blob", "file", "javascript", "view-source" -> return false
            "intent" -> {
                if (!request.isForMainFrame) return true
                val raw = uri.toString()
                runCatching { Intent.parseUri(raw, Intent.URI_INTENT_SCHEME) }.getOrNull()?.let {
                    // Strip anything that could target our own components or carry selectors.
                    it.selector = null
                    it.component = null
                    host.handleExternalIntent(tab, it, request.hasGesture(), it.getStringExtra("browser_fallback_url"))
                }
                return true
            }
            else -> {
                if (!request.isForMainFrame) return true
                host.handleExternalIntent(tab, Intent(Intent.ACTION_VIEW, uri), request.hasGesture(), null)
                return true
            }
        }
    }

    /**
     * A tapped link to another site that an app claims (TikTok, WhatsApp, Telegram, Play Store…) opens in that app,
     * like Chrome does. Links within the current site stay here, so browsing tiktok.com in Eddy keeps working.
     * shortcut: Android 11+ only (FLAG_ACTIVITY_REQUIRE_NON_BROWSER); Android 10 would need QUERY_ALL_PACKAGES.
     */
    private fun openInApp(view: WebView, uri: Uri): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || host.settings.externalLinks == ExternalLinks.NEVER) return false
        if (UrlUtils.host(uri.toString()) == UrlUtils.host(tab.url)) return false
        val intent = Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE)
            .addFlags(Intent.FLAG_ACTIVITY_REQUIRE_NON_BROWSER or Intent.FLAG_ACTIVITY_NEW_TASK)
        // Throws ActivityNotFoundException when only browsers handle the link.
        if (runCatching { view.context.startActivity(intent) }.isFailure) return false
        // A new tab opened only to reach the app would be left empty behind it, like Chrome closes it.
        if (tab.popup && !UrlUtils.isWebUrl(tab.url)) view.post { (view as? EddyWebView)?.let(host::closeWindow) }
        return true
    }

    /**
     * Popunder ads open a window and send it to an ad server, often on a real tap, so the popup gesture
     * check lets them through; tab-under and redirect ads send the current tab there instead. Main-frame
     * loads skip [shouldInterceptRequest], so check the destination here: a popup closes, any other tab
     * stays on its page. A tap the user made shows a warning they can click through instead.
     * Same-site navigations pass so a blocked vendor's own site still works.
     */
    private fun blockAdNavigation(view: WebView, url: String, userTap: Boolean = false): Boolean {
        val h = UrlUtils.host(url)
        if (h.isEmpty() || (!tab.popup && !ContentBlocker.isThirdParty(h, tab.pageHost))) return false
        if (!host.blocker.isBlocked(h, tab.blockingActive, tab.trackerBlockingActive)) return false
        // Private browsing leaves no hosts in the app log.
        if (!tab.incognito) Log.d("ContentBlocker", "Stopped navigation to $h")
        tab.blockedRaw++
        host.blocker.blockedTotal.incrementAndGet()
        tab.publishBlocked()
        if (tab.popup) {
            view.stopLoading()
            view.post { (view as? EddyWebView)?.let(host::closeWindow) }
        } else if (userTap) {
            tab.error = PageError(ErrorKind.BLOCKED, url, "")
        }
        return true
    }

    override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
        if (tab.webView !== view) return
        if (url.startsWith(ERROR_SCHEME) || isIgnoredBlankDocument(url) || (tab.popup && blockAdNavigation(view, url))) return
        tab.pageHost = UrlUtils.host(url)
        val newPage = tab.url != url
        tab.url = url
        tab.progress = tab.progress.coerceAtLeast(5)
        tab.error?.sslHandler?.cancel()
        tab.error = null
        tab.markPageStarted(url)
        (view as? EddyWebView)?.let(factory::applyUnpaintedBackground)
        if (newPage) { tab.blockedRaw = 0; tab.blockedCount = 0 }
        tab.security = securityFor(url)
        tab.favicon = host.favicons.peek(UrlUtils.displayHost(url))
        syncNav(view)
    }

    override fun onPageCommitVisible(view: WebView, url: String) {
        if (tab.webView !== view) return
        if (url.startsWith(ERROR_SCHEME) || isIgnoredBlankDocument(url)) return
        if (tab.error != null || tab.isHome) return
        val expectedNavId = tab.markAwaitingVisualCommit()
        if (tab.markContentVisible(expectedNavId)) {
            (view as? EddyWebView)?.let(factory::applyCommittedPageBackground)
        }
    }

    override fun onPageFinished(view: WebView, url: String) {
        if (tab.webView !== view) return
        if (url.startsWith(ERROR_SCHEME) || isIgnoredBlankDocument(url)) return
        tab.isLoading = false
        tab.progress = 100
        tab.publishBlocked()
        host.blocker.saveStats()
        syncNav(view)
        if (tab.error == null && !tab.isHome) {
            if (!tab.painted) {
                val expectedNavId = tab.markAwaitingVisualCommit()
                if (tab.markContentVisible(expectedNavId)) {
                    (view as? EddyWebView)?.let(factory::applyCommittedPageBackground)
                }
            }
            // The panel lives in the page, so a navigation wipes it; put it back where the user left it on.
            if (tab.devToolsActive) DevTools.show(view.context, view)
            // Reader mode rewrites the document, so a navigation wipes it too.
            if (tab.readerActive) ReaderMode.show(view.context, view) { ok -> if (!ok) tab.readerActive = false }
            host.onPageFinished(tab)
        }
    }

    override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
        if (tab.webView !== view) return
        if (url.startsWith(ERROR_SCHEME) || isIgnoredBlankDocument(url)) return
        tab.url = url
        if (tab.error == null) tab.security = securityFor(url)
        syncNav(view)
    }

    override fun onReceivedError(view: WebView, request: WebResourceRequest, error: WebResourceError) {
        if (tab.webView !== view || !request.isForMainFrame) return
        val url = request.url.toString()
        // Compare hosts, not whole URLs: WebView normalises the URL it reports (a trailing slash, for one).
        val upgradedFrom = tab.httpsUpgradedFrom?.takeIf { UrlUtils.isHttps(url) && UrlUtils.host(it) == UrlUtils.host(url) }
        val kind = when {
            !factory.isOnline() -> ErrorKind.OFFLINE
            // The page exists over http and only the upgrade failed, so say that instead of "not available".
            upgradedFrom != null -> ErrorKind.INSECURE
            error.errorCode == ERROR_HOST_LOOKUP -> ErrorKind.DNS
            error.errorCode == ERROR_TIMEOUT -> ErrorKind.TIMEOUT
            error.errorCode == ERROR_FAILED_SSL_HANDSHAKE -> ErrorKind.SSL
            else -> ErrorKind.UNAVAILABLE
        }
        (view as? EddyWebView)?.let(factory::applyUnpaintedBackground)
        tab.markError(
            PageError(
                kind,
                if (kind == ErrorKind.INSECURE) upgradedFrom!! else url,
                error.description?.toString().orEmpty(),
            ),
            failedUrl = url,
        )
        tab.security = if (kind == ErrorKind.SSL) Security.ERROR else securityFor(url)
    }

    override fun onReceivedSslError(view: WebView, handler: SslErrorHandler, error: SslError) {
        if (tab.webView !== view) { handler.cancel(); return }
        val url = error.url ?: view.url.orEmpty()
        // Sub-resource certificate problems must never be waved through.
        if (url != tab.url && url != view.url) { handler.cancel(); return }
        val reason = when (error.primaryError) {
            SslError.SSL_UNTRUSTED -> str(R.string.the_certificate_is_untrusted)
            SslError.SSL_EXPIRED -> str(R.string.the_certificate_has_expired)
            SslError.SSL_IDMISMATCH -> str(R.string.the_certificate_belongs_to_a_different_s)
            SslError.SSL_NOTYETVALID -> str(R.string.the_certificate_is_not_valid_yet)
            SslError.SSL_DATE_INVALID -> str(R.string.the_certificate_date_is_invalid)
            else -> str(R.string.the_certificate_is_invalid)
        }
        (view as? EddyWebView)?.let(factory::applyUnpaintedBackground)
        tab.markError(PageError(ErrorKind.SSL, url, reason, handler), failedUrl = url)
        tab.security = Security.ERROR
    }

    override fun onReceivedHttpAuthRequest(view: WebView, handler: HttpAuthHandler, host: String, realm: String) {
        if (tab.webView !== view) { handler.cancel(); return }
        this.host.requestHttpAuth(tab, handler, host, realm)
    }

    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
        if (request.isForMainFrame || (!tab.blockingActive && !tab.trackerBlockingActive)) return null
        val reqHost = request.url.host?.lowercase() ?: return null
        val pageHost = tab.pageHost
        val url = request.url.toString()
        val type = NetworkRule.typeOf(url, request.requestHeaders["Accept"].orEmpty())
        if (!host.blocker.isRequestBlocked(url, reqHost, pageHost, tab.blockingActive, tab.trackerBlockingActive, type)) return null
        tab.blockedRaw++
        host.blocker.blockedTotal.incrementAndGet()
        if (!tab.incognito) Log.d("ContentBlocker", "Blocked $reqHost on $pageHost")
        return blocked(request)
    }

    override fun onRenderProcessGone(view: WebView, detail: RenderProcessGoneDetail): Boolean {
        if (tab.webView !== view) return true
        host.onRenderGone(tab)
        return true
    }

    private fun isIgnoredBlankDocument(url: String): Boolean {
        if (!url.equals("about:blank", ignoreCase = true)) return false
        val target = tab.pendingUrl.ifEmpty { tab.url }
        return target.isNotEmpty() && !target.equals("about:blank", ignoreCase = true)
    }

    override fun onFormResubmission(view: WebView, dontResend: Message, resend: Message) = dontResend.sendToTarget()

    private fun syncNav(view: WebView) {
        tab.canGoBack = view.canGoBack()
        tab.canGoForward = view.canGoForward()
    }

    private fun securityFor(url: String) = when {
        UrlUtils.isHttps(url) && factory.hasCertificateException(url) -> Security.ERROR
        UrlUtils.isHttps(url) -> Security.SECURE
        url.startsWith("http://", true) -> Security.INSECURE
        else -> Security.NONE
    }

    private companion object {
        const val ERROR_SCHEME = "chrome-error://"
        /** A body that fails to read makes WebView fail the request, so the page sees a blocked request, not an empty file. */
        private object FailingStream : java.io.InputStream() {
            override fun available(): Int = throw java.io.IOException("blocked")
            override fun read(): Int = throw java.io.IOException("blocked")
        }
        val IMAGE_SUFFIXES = listOf(".png", ".jpg", ".jpeg", ".gif", ".webp", ".svg", ".avif", ".ico", ".bmp")
        /** 1x1 fully transparent GIF. */
        val TRANSPARENT_GIF: ByteArray = android.util.Base64.decode(
            "R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAIBRAA7", android.util.Base64.DEFAULT,
        )
    }
}
