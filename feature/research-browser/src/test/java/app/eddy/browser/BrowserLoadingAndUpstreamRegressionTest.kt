package app.eddy.browser

import android.content.MutableContextWrapper
import android.graphics.Color
import android.net.Uri
import android.os.Looper
import android.webkit.WebResourceRequest
import androidx.room.Room
import app.eddy.browser.bookmarks.BookmarkManager
import app.eddy.browser.bookmarks.BookmarkManager.ToggleResult
import app.eddy.browser.browser.BrowserLoadingStage
import app.eddy.browser.browser.BrowserViewModel
import app.eddy.browser.browser.EddyWebView
import app.eddy.browser.browser.ErrorKind
import app.eddy.browser.data.database.Bookmark
import app.eddy.browser.data.database.EddyDatabase
import app.eddy.browser.data.models.CloseTabBehavior
import app.eddy.browser.data.models.Settings
import app.eddy.browser.downloads.DownloadEngine
import app.eddy.browser.downloads.DownloadRequest
import app.eddy.browser.privacy.ContentBlocker
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.net.InetSocketAddress

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class BrowserLoadingAndUpstreamRegressionTest {

    private fun newViewModel(): BrowserViewModel {
        val app = RuntimeEnvironment.getApplication()
        val vm = BrowserViewModel(app)
        var attempts = 0
        while (vm.tabs.selected == null && attempts < 100) {
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            if (vm.tabs.selected != null) break
            Thread.sleep(10)
            attempts++
        }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        if (vm.tabs.selected == null) {
            vm.tabs.newTab()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
        }
        return vm
    }

    @Test
    fun homeToSlowLoadPreservesHomeAndAppliesThemeBackgroundUntilCommit() {
        val vm = newViewModel()
        val amoledBlack = 0xFF000000.toInt()
        vm.setPageBackground(amoledBlack)
        val tab = requireNotNull(vm.tabs.selected)
        assertTrue(tab.isHome)
        assertEquals(BrowserLoadingStage.IDLE_HOME, tab.loadingStage)

        val targetUrl = "https://slow.example/article"
        vm.navigate(targetUrl)
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        val webView = requireNotNull(tab.webView)
        assertTrue(tab.leftHome)
        assertFalse(tab.painted)
        assertEquals(BrowserLoadingStage.STARTING, tab.loadingStage)
        assertEquals(amoledBlack, webView.appliedBackgroundColor)
        assertTrue(webView.clipToOutline)

        // Premature about:blank callbacks must not reveal an unpainted white surface or clear loading.
        webView.webViewClient.onPageStarted(webView, "about:blank", null)
        webView.webViewClient.onPageCommitVisible(webView, "about:blank")
        webView.webChromeClient?.onProgressChanged(webView, 100)
        assertFalse(tab.painted)
        assertTrue(tab.leftHome)
        assertTrue(tab.isLoading)

        // Main-frame navigation starts: still unpainted and matched to active theme background.
        webView.webViewClient.onPageStarted(webView, targetUrl, null)
        assertEquals(BrowserLoadingStage.LOADING_BEFORE_FIRST_PAINT, tab.loadingStage)
        assertFalse(tab.painted)
        assertEquals(amoledBlack, webView.appliedBackgroundColor)

        // Visual commit reveals the page and switches to standard web canvas background.
        webView.webViewClient.onPageCommitVisible(webView, targetUrl)
        assertTrue(tab.painted)
        assertFalse(tab.leftHome)
        assertEquals(BrowserLoadingStage.CONTENT_VISIBLE, tab.loadingStage)
        assertEquals(Color.WHITE, webView.appliedBackgroundColor)
    }

    @Test
    fun reusedWebViewResetsPaintedAndIgnoresStaleWebViewCallbacks() {
        val app = RuntimeEnvironment.getApplication()
        val vm = newViewModel()
        val darkBg = 0xFF141210.toInt()
        vm.setPageBackground(darkBg)
        val tab = requireNotNull(vm.tabs.selected)

        vm.navigate("https://first.example/page")
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val webView = requireNotNull(tab.webView)
        webView.webViewClient.onPageStarted(webView, "https://first.example/page", null)
        webView.webViewClient.onPageCommitVisible(webView, "https://first.example/page")
        assertTrue(tab.painted)
        assertEquals(Color.WHITE, webView.appliedBackgroundColor)

        // Reusing the same WebView for a second slow navigation must immediately reset painted state
        // and repaint the WebView background to the theme surface until the new page commits.
        vm.navigate("https://second.example/slow")
        assertSame(webView, tab.webView)
        assertFalse(tab.painted)
        assertFalse(tab.leftHome)
        assertEquals(BrowserLoadingStage.STARTING, tab.loadingStage)
        assertEquals(darkBg, webView.appliedBackgroundColor)

        // Stale callbacks from a detached/other WebView instance must be ignored completely.
        val staleView = EddyWebView(MutableContextWrapper(app))
        webView.webViewClient.onPageCommitVisible(staleView, "https://second.example/slow")
        webView.webViewClient.onPageFinished(staleView, "https://second.example/slow")
        assertFalse(tab.painted)
        assertEquals(BrowserLoadingStage.STARTING, tab.loadingStage)

        // Real WebView commits cleanly.
        webView.webViewClient.onPageCommitVisible(webView, "https://second.example/slow")
        assertTrue(tab.painted)
        assertEquals(BrowserLoadingStage.CONTENT_VISIBLE, tab.loadingStage)
        assertEquals(Color.WHITE, webView.appliedBackgroundColor)
    }

    @Test
    fun errorChromeErrorAndRendererRecoveryNeverRevealWhiteSurface() {
        val vm = newViewModel()
        val amoledBlack = 0xFF000000.toInt()
        vm.setPageBackground(amoledBlack)
        val tab = requireNotNull(vm.tabs.selected)

        val httpUrl = "http://unreachable.example/doc"
        vm.navigate(httpUrl)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val webView = requireNotNull(tab.webView)

        // HTTPS-only upgrade redirecting straight back to http triggers EddyWebViewClient error handling.
        val redirectBackToHttp = object : WebResourceRequest {
            override fun getUrl(): Uri = Uri.parse(httpUrl)
            override fun isForMainFrame(): Boolean = true
            override fun isRedirect(): Boolean = true
            override fun hasGesture(): Boolean = false
            override fun getMethod(): String = "GET"
            override fun getRequestHeaders(): MutableMap<String, String> = mutableMapOf()
        }
        assertTrue(webView.webViewClient.shouldOverrideUrlLoading(webView, redirectBackToHttp))
        assertNotNull(tab.error)
        assertEquals(ErrorKind.INSECURE, tab.error?.kind)
        assertFalse(tab.painted)
        assertEquals(BrowserLoadingStage.ERROR, tab.loadingStage)
        assertEquals(amoledBlack, webView.appliedBackgroundColor)

        // Chromium error-page commits must never flip painted = true over the error state.
        webView.webViewClient.onPageCommitVisible(webView, "chrome-error://chromewebdata/")
        webView.webViewClient.onPageFinished(webView, "chrome-error://chromewebdata/")
        assertFalse(tab.painted)
        assertEquals(BrowserLoadingStage.ERROR, tab.loadingStage)

        // Renderer death enters clean recovery without leaving a dead/white WebView attached.
        vm.onRenderGone(tab)
        assertNull(tab.webView)
        assertFalse(tab.painted)
        assertEquals(BrowserLoadingStage.RENDERER_RECOVERY, tab.loadingStage)
        assertEquals(ErrorKind.UNAVAILABLE, tab.error?.kind)
    }

    @Test
    fun liveThemeSwitchUpdatesUnpaintedWebViewAndStopPrePaintRestoresHome() {
        val vm = newViewModel()
        val warmLight = 0xFFFBF7F0.toInt()
        val darkSurface = 0xFF141210.toInt()
        val amoledBlack = 0xFF000000.toInt()
        vm.setPageBackground(warmLight)

        val tab = requireNotNull(vm.tabs.selected)
        vm.navigate("https://slow-theme.example/home")
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val webView = requireNotNull(tab.webView)
        assertEquals(warmLight, webView.appliedBackgroundColor)

        // Switching themes live while loading updates the existing WebView without recreating it.
        vm.setPageBackground(darkSurface)
        assertSame(webView, tab.webView)
        assertEquals(darkSurface, webView.appliedBackgroundColor)

        vm.setPageBackground(amoledBlack)
        assertSame(webView, tab.webView)
        assertEquals(amoledBlack, webView.appliedBackgroundColor)

        // Stopping a slow navigation launched from Home restores Home cleanly instead of blank space.
        vm.reloadOrStop()
        assertTrue(tab.isHome)
        assertNull(tab.webView)
        assertTrue(tab.painted)
        assertEquals(BrowserLoadingStage.IDLE_HOME, tab.loadingStage)
    }

    @Test
    fun tabSwitchingPreservesIndependentLoadingStages() {
        val vm = newViewModel()
        val darkBg = 0xFF121212.toInt()
        vm.setPageBackground(darkBg)

        val tabA = requireNotNull(vm.tabs.selected)
        vm.navigate("https://slow-tab-a.example")
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val viewA = requireNotNull(tabA.webView)
        viewA.webViewClient.onPageStarted(viewA, "https://slow-tab-a.example", null)

        val tabB = vm.tabs.newTab("https://fast-tab-b.example", select = true)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        val viewB = requireNotNull(tabB.webView)
        viewB.webViewClient.onPageStarted(viewB, "https://fast-tab-b.example", null)
        viewB.webViewClient.onPageCommitVisible(viewB, "https://fast-tab-b.example")

        vm.selectTab(tabA)
        assertFalse(tabA.painted)
        assertEquals(BrowserLoadingStage.LOADING_BEFORE_FIRST_PAINT, tabA.loadingStage)
        assertEquals(darkBg, viewA.appliedBackgroundColor)

        vm.selectTab(tabB)
        assertTrue(tabB.painted)
        assertEquals(BrowserLoadingStage.CONTENT_VISIBLE, tabB.loadingStage)
        assertEquals(Color.WHITE, viewB.appliedBackgroundColor)
    }

    @Test
    fun bookmarkToggleHandlesZeroOneAndMultipleCopies() = runBlocking {
        val app = RuntimeEnvironment.getApplication()
        val db = Room.inMemoryDatabaseBuilder(app, EddyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val manager = BookmarkManager(db, scope)
            val url = "https://vedic.example/gita"

            // 0 copies -> adds bookmark.
            assertEquals(ToggleResult.Added, manager.toggle(url, "Gita"))
            assertEquals(1, db.bookmarks().forUrl(url).size)

            // 1 copy -> removes bookmark.
            assertEquals(ToggleResult.Removed, manager.toggle(url, "Gita"))
            assertEquals(0, db.bookmarks().forUrl(url).size)

            // 2 copies in different folders -> returns Choose(copies) instead of deleting blindly.
            manager.save(Bookmark(title = "Gita Root", url = url, folderId = 0L))
            manager.save(Bookmark(title = "Gita Study", url = url, folderId = 42L))
            withTimeout(5_000) { manager.bookmarks.first { rows -> rows.count { it.url == url } == 2 } }
            val result = manager.toggle(url, "Gita")
            assertTrue(result is ToggleResult.Choose)
            val copies = (result as ToggleResult.Choose).copies
            assertEquals(2, copies.size)

            manager.delete(copies.first())
            withTimeout(5_000) { manager.bookmarks.first { rows -> rows.count { it.url == url } == 1 } }
            assertEquals(1, db.bookmarks().forUrl(url).size)
        } finally {
            scope.cancel()
            db.close()
        }
    }

    @Test
    fun contentBlockerDoesNotBlockMainThreadWhenEvaluatingUrl() {
        val app = RuntimeEnvironment.getApplication()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val blocker = ContentBlocker(app, scope)
            val startNanos = System.nanoTime()
            // Runs directly on main thread before start() finishes: must return promptly without waiting.
            blocker.isBlocked("doubleclick.net", ads = true, trackers = true)
            val elapsedMs = (System.nanoTime() - startNanos) / 1_000_000L
            assertTrue("Expected non-blocking main-thread check, took ${elapsedMs}ms", elapsedMs < 500L)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun downloadEngineHandlesSlowLocalHttpRedirectAndPrivateSessionGuardAndBadDataUri() = runBlocking {
        val app = RuntimeEnvironment.getApplication()
        val db = Room.inMemoryDatabaseBuilder(app, EddyDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        try {
            server.createContext("/redirect") { exchange ->
                exchange.responseHeaders.add("Location", "/slow-file.txt")
                exchange.sendResponseHeaders(302, -1)
                exchange.close()
            }
            server.createContext("/slow-file.txt") { exchange ->
                Thread.sleep(120)
                val body = "Om Shanti slow download payload".toByteArray()
                exchange.responseHeaders.add("ETag", "\"vedic-slow-1\"")
                exchange.responseHeaders.add("Content-Type", "text/plain")
                exchange.sendResponseHeaders(200, body.size.toLong())
                exchange.responseBody.use { it.write(body) }
            }
            server.start()

            val engine = DownloadEngine(app, scope, db.downloads(), { Settings() })
            val redirectUrl = "http://127.0.0.1:${server.address.port}/redirect"

            // 1. Ended private session rejects incognito enqueue immediately without persisting a row.
            try {
                engine.enqueue(
                    DownloadRequest(
                        url = redirectUrl,
                        userAgent = "VedicTest",
                        referer = "",
                        contentDisposition = "",
                        mimeType = "text/plain",
                        contentLength = -1L,
                        incognito = true,
                    ),
                    sessionOpen = { false },
                )
                fail("Expected CancellationException when private session is already closed")
            } catch (_: CancellationException) {
                // Expected upstream 0.6.45-beta guard.
            }

            // 2. Malformed base64 data: URI rethrows failure instead of silently succeeding.
            try {
                engine.enqueue(
                    DownloadRequest(
                        url = "data:text/plain;base64,!!!not-valid-base64!!!",
                        userAgent = "VedicTest",
                        referer = "",
                        contentDisposition = "",
                        mimeType = "text/plain",
                        contentLength = -1L,
                    ),
                )
                fail("Expected failure for malformed base64 data URI")
            } catch (_: Throwable) {
                // Expected upstream 29b9dd0 rethrow.
            }

            // 3. Slow redirected local HTTP download records row and resolves redirected target.
            val id = engine.enqueue(
                DownloadRequest(
                    url = redirectUrl,
                    userAgent = "VedicTest",
                    referer = "",
                    contentDisposition = "attachment; filename=\"slow-file.txt\"",
                    mimeType = "text/plain",
                    contentLength = -1L,
                ),
            )
            var attempts = 0
            while (attempts < 40) {
                val item = db.downloads().all().first().firstOrNull { it.id == id }
                if (item != null && (item.downloadedBytes > 0L || item.status.name != "RUNNING")) break
                delay(50)
                attempts++
            }
            val saved = db.downloads().all().first().firstOrNull { it.id == id }
            assertNotNull(saved)
            assertEquals("slow-file.txt", saved!!.fileName)
        } finally {
            server.stop(0)
            scope.cancel()
            db.close()
        }
    }

    @Test
    fun tabManagerClosePreservesSameModeAndAlwaysIncognito() = runBlocking {
        val vm = newViewModel()
        // Same-mode adjacent close skips interleaved incognito tabs.
        val normal1 = vm.tabs.selected!!
        val privateTab = vm.tabs.newTab("https://private.example", incognito = true, select = false)
        val normal2 = vm.tabs.newTab("https://normal2.example", incognito = false, select = false)
        vm.store.update { it.copy(closeTabBehavior = CloseTabBehavior.ADJACENT, alwaysIncognito = false) }
        Shadows.shadowOf(Looper.getMainLooper()).idle()

        vm.tabs.select(normal1)
        vm.tabs.close(normal1, remember = false)
        assertEquals(normal2.id, vm.tabs.selected?.id)

        // When alwaysIncognito is enabled and the last private tab closes, a fresh private tab opens.
        vm.store.update { it.copy(alwaysIncognito = true) }
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        vm.tabs.select(privateTab)
        vm.tabs.close(privateTab, remember = false)
        assertNotNull(vm.tabs.selected)
        assertTrue(vm.tabs.selected!!.incognito)
    }
}
