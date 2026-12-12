package app.eddy.browser.browser

import android.graphics.Bitmap
import android.os.Message
import android.view.View
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.net.Uri
import app.eddy.browser.util.UrlUtils

class EddyChromeClient(private val tab: BrowserTab, private val host: BrowserHost) : WebChromeClient() {
    private var geolocationOrigin: String? = null

    override fun onProgressChanged(view: WebView, newProgress: Int) {
        if (tab.webView !== view || tab.error != null) return
        val currentUrl = view.url.orEmpty()
        val awaitingRealPage = !tab.painted &&
            tab.pendingUrl.isNotEmpty() && !tab.pendingUrl.equals("about:blank", ignoreCase = true) &&
            (
                tab.loadingStage == BrowserLoadingStage.STARTING ||
                    (tab.loadingStage == BrowserLoadingStage.LOADING_BEFORE_FIRST_PAINT &&
                        (currentUrl.isEmpty() || currentUrl.equals("about:blank", ignoreCase = true)))
                )
        if (awaitingRealPage && newProgress >= 100) return
        tab.progress = newProgress
        tab.isLoading = newProgress < 100
        tab.publishBlocked()
    }

    override fun onReceivedTitle(view: WebView, title: String?) {
        if (tab.webView !== view) return
        val incoming = title.orEmpty()
        if (incoming.equals("about:blank", ignoreCase = true) && tab.pendingUrl.isNotEmpty() &&
            !tab.pendingUrl.equals("about:blank", ignoreCase = true)
        ) {
            return
        }
        tab.title = incoming
        host.onTitleChanged(tab)
    }

    override fun onReceivedIcon(view: WebView, icon: Bitmap?) {
        if (tab.webView !== view || icon == null) return
        tab.favicon = icon
        host.favicons.put(UrlUtils.displayHost(tab.url), icon, persist = !tab.incognito)
    }

    override fun onShowCustomView(view: View, callback: CustomViewCallback) = host.showCustomView(view, callback)
    override fun onHideCustomView() = host.hideCustomView()

    /** Avoids the grey placeholder box some sites show before a video starts. */
    override fun getDefaultVideoPoster(): Bitmap = poster

    private companion object {
        val poster: Bitmap by lazy { Bitmap.createBitmap(1, 1, Bitmap.Config.ARGB_8888) }
    }

    override fun onPermissionRequest(request: PermissionRequest) = host.requestWebPermission(tab, request)
    override fun onPermissionRequestCanceled(request: PermissionRequest) = host.cancelWebPermission(request)
    override fun onGeolocationPermissionsHidePrompt() {
        geolocationOrigin?.let(host::cancelGeolocation)
        geolocationOrigin = null
    }

    override fun onGeolocationPermissionsShowPrompt(origin: String, callback: GeolocationPermissions.Callback) {
        onGeolocationPermissionsHidePrompt()
        geolocationOrigin = origin
        host.requestGeolocation(tab, origin, callback)
    }

    override fun onShowFileChooser(
        webView: WebView,
        filePathCallback: ValueCallback<Array<Uri>>,
        fileChooserParams: FileChooserParams,
    ): Boolean = host.requestFileChooser(filePathCallback, fileChooserParams)

    override fun onCreateWindow(view: WebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message): Boolean =
        host.createPopup(tab, resultMsg, isUserGesture)

    override fun onCloseWindow(window: WebView) {
        (window as? EddyWebView)?.let(host::closeWindow)
    }
}
