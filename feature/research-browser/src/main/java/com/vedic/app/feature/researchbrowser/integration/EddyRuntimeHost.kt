package com.vedic.app.feature.researchbrowser.integration

import android.app.Application
import android.content.Context
import android.content.Intent
import app.eddy.browser.AppContainer
import app.eddy.browser.util.Strings
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Lazy host bridge for Eddy Browser's [AppContainer] inside Vedic.
 *
 * Guarantees zero startup work during normal Vedic scripture launches: neither Room,
 * DataStore, filter lists, nor WebView startup are touched until the user opens the
 * Research Browser or Vedic -> Settings -> Browser Settings.
 */
object EddyRuntimeHost {
    const val ACTION_OPEN_BROWSER_DOWNLOADS = "com.vedic.app.action.OPEN_BROWSER_DOWNLOADS"
    const val EXTRA_OPEN_BROWSER_URL = "com.vedic.app.extra.OPEN_BROWSER_URL"

    @Volatile
    private var appContainer: AppContainer? = null

    private val browserSessionStarted = AtomicBoolean(false)

    @Volatile
    var hostActivityClassName: String? = null

    /**
     * Returns the shared [AppContainer], creating it lazily on first access.
     * Safe to call from Browser Settings without starting WebViews or tab sessions.
     */
    fun container(context: Context): AppContainer {
        appContainer?.let { return it }
        synchronized(this) {
            appContainer?.let { return it }
            val app = context.applicationContext as Application
            Strings.install(app.resources)
            return AppContainer(app).also { appContainer = it }
        }
    }

    /**
     * Starts full browser session services (async WebView warmup, notification channels,
     * filter list loading/refresh, download notification collector, and one-time legacy
     * Vedic Research Browser data migration). Idempotent and called only when the
     * Research Browser UI itself is opened.
     */
    fun ensureBrowserSessionStarted(context: Context): AppContainer {
        val c = container(context)
        if (browserSessionStarted.compareAndSet(false, true)) {
            val app = context.applicationContext as Application
            c.start()
            VedicBrowserDataMigrator.migrateOnceAsync(app, c)
        }
        return c
    }

    /** True once a browser session has been started in this process. */
    fun isBrowserSessionStarted(): Boolean = browserSessionStarted.get()

    /** Builds an explicit Intent back to Vedic's host Activity for notifications/shortcuts. */
    fun hostLaunchIntent(context: Context, action: String? = null): Intent {
        val launch = hostActivityClassName?.let { className ->
            Intent().setClassName(context.packageName, className)
        } ?: context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: Intent(Intent.ACTION_MAIN).setPackage(context.packageName)
        if (!action.isNullOrBlank()) {
            launch.action = action
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return launch
    }

    @Volatile
    private var activeTrimHook: ((Int) -> Unit)? = null

    fun registerActiveSessionTrimHook(hook: ((Int) -> Unit)?) {
        activeTrimHook = hook
    }

    /** Forwards host Activity memory-trim signals to active browser tabs without starting a session. */
    fun onTrimMemory(level: Int) {
        if (!browserSessionStarted.get()) return
        activeTrimHook?.invoke(level)
    }

    /** Authority of Vedic's single shared FileProvider (`${applicationId}.fileprovider`). */
    fun fileProviderAuthority(context: Context): String = "${context.packageName}.fileprovider"
}
