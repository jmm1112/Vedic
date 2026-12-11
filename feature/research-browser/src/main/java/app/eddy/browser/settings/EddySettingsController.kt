package app.eddy.browser.settings

import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.net.Uri
import android.os.PersistableBundle
import android.webkit.CookieManager
import android.webkit.WebStorage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.webkit.WebViewFeature
import app.eddy.browser.R
import app.eddy.browser.browser.DataType
import app.eddy.browser.browser.OpenSource
import app.eddy.browser.browser.Screen
import app.eddy.browser.browser.SnackbarMessage
import app.eddy.browser.data.models.Settings
import app.eddy.browser.data.preferences.SettingsStore
import app.eddy.browser.home.Wallpaper
import app.eddy.browser.passwords.ClipboardClearReceiver
import app.eddy.browser.passwords.PasswordManager
import app.eddy.browser.privacy.ContentBlocker
import app.eddy.browser.privacy.SitePermissions
import app.eddy.browser.util.str
import com.vedic.app.feature.researchbrowser.integration.EddyRuntimeHost
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Shared settings contract consumed by Eddy's [SettingsScreen] and all settings subpages.
 * Implemented by both [app.eddy.browser.browser.BrowserViewModel] and [EddySettingsViewModel]
 * so opening Vedic -> Settings -> Browser Settings never creates WebViews or starts tabs.
 */
interface EddySettingsController {
    val settingsState: StateFlow<Settings>
    val settingsStack: SnapshotStateList<SettingsPage>
    val store: SettingsStore
    val blocker: ContentBlocker
    val blockerRules: StateFlow<Int>
    val blockerUpdating: StateFlow<Boolean>
    val sites: SitePermissions
    val passwords: PasswordManager
    val wallpaperVersion: Long
    val incognitoIsolated: Boolean
    val pageBridgeSupported: Boolean

    fun launchSettings(block: (Settings) -> Settings)
    fun snackbar(text: String, action: String? = null, block: (() -> Unit)? = null)
    fun setWallpaper(uri: Uri)
    fun removeWallpaper()
    fun clearBrowsingData(types: Set<DataType>, historyRangeMillis: Long?)
    fun openPasswordsFromSettings()
    fun viewAppLogs()
    fun popSettingsPage(): Boolean
}

/**
 * Lightweight ViewModel used exclusively by `Vedic -> Settings -> Browser Settings`.
 *
 * Uses [EddyRuntimeHost.container] lazily and NEVER instantiates WebViewFactory,
 * TabManager, or any WebView instance.
 */
class EddySettingsViewModel(private val app: Application) : AndroidViewModel(app), EddySettingsController {
    private val container = EddyRuntimeHost.container(app)

    override val settingsState: StateFlow<Settings> = container.settings
    override val settingsStack = mutableStateListOf<SettingsPage>()
    override val store: SettingsStore = container.settingsStore
    override val blocker: ContentBlocker = container.blocker
    override val blockerRules: StateFlow<Int> = container.blocker.ruleCount
    override val blockerUpdating: StateFlow<Boolean> = container.blocker.updating
    override val sites: SitePermissions = container.sites
    override val passwords: PasswordManager = container.passwords

    override var wallpaperVersion by mutableLongStateOf(Wallpaper.file(app).lastModified())
        private set

    override val incognitoIsolated: Boolean
        get() = runCatching { WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE) }.getOrDefault(false)

    override val pageBridgeSupported: Boolean
        get() = runCatching { WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER) }.getOrDefault(false)

    var showPasswordsOverlay by mutableStateOf(false)
    var passwordsUnlocked by mutableStateOf(false)
    var openLogs by mutableStateOf<OpenSource?>(null)
        private set

    private val snackbarChannel = Channel<SnackbarMessage>(Channel.BUFFERED)
    val snackbars = snackbarChannel.receiveAsFlow()

    override fun launchSettings(block: (Settings) -> Settings) {
        viewModelScope.launch { store.update(block) }
    }

    override fun snackbar(text: String, action: String?, block: (() -> Unit)?) {
        snackbarChannel.trySend(SnackbarMessage(text, action, block))
    }

    override fun setWallpaper(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val saved = Wallpaper.save(app, uri)
            withContext(Dispatchers.Main) {
                if (saved) wallpaperVersion = System.currentTimeMillis()
                else snackbar(str(R.string.could_not_use_that_image))
            }
        }
    }

    override fun removeWallpaper() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { Wallpaper.file(app).delete() }
            wallpaperVersion = 0L
        }
    }

    fun applyInitialPage(pageName: String?) {
        if (pageName.isNullOrBlank()) return
        val target = runCatching { SettingsPage.valueOf(pageName) }.getOrNull() ?: return
        settingsStack.clear()
        when (target) {
            SettingsPage.START_PAGE -> {
                settingsStack.add(SettingsPage.APPEARANCE)
                settingsStack.add(SettingsPage.START_PAGE)
            }
            SettingsPage.SEARCH_ENGINES -> {
                settingsStack.add(SettingsPage.GENERAL)
                settingsStack.add(SettingsPage.SEARCH_ENGINES)
            }
            SettingsPage.SITE_PERMISSIONS,
            SettingsPage.FILTER_LISTS,
            SettingsPage.PRIVACY_REPORT,
            -> {
                settingsStack.add(SettingsPage.PRIVACY)
                settingsStack.add(target)
            }
            else -> settingsStack.add(target)
        }
    }

    fun copySecret(label: String, secret: String) {
        val clip = ClipData.newPlainText(label, secret).apply {
            description.extras = PersistableBundle().apply {
                putBoolean("android.content.extra.IS_SENSITIVE", true)
                putBoolean(ClipboardClearReceiver.MARK, true)
            }
        }
        app.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
        ClipboardClearReceiver.schedule(app, 60_000L)
        snackbar(str(R.string.label_copied, label))
    }

    override fun clearBrowsingData(types: Set<DataType>, historyRangeMillis: Long?) {
        viewModelScope.launch {
            if (DataType.HISTORY in types) {
                if (historyRangeMillis == null) container.history.clear()
                else container.history.deleteSince(historyRangeMillis)
            }
            if (DataType.COOKIES in types) {
                runCatching {
                    val cm = CookieManager.getInstance()
                    cm.removeAllCookies(null)
                    cm.flush()
                    WebStorage.getInstance().deleteAllData()
                }
            }
            if (DataType.CACHE in types) {
                container.favicons.clear()
                container.thumbnails.clear()
            }
            if (DataType.DOWNLOADS in types) container.downloads.clearFinished()
            if (DataType.SITE_SETTINGS in types) sites.resetAll()
            if (DataType.PASSWORDS in types) passwords.deleteAll()
            snackbar(str(R.string.browsing_data_cleared))
        }
    }

    override fun openPasswordsFromSettings() {
        showPasswordsOverlay = true
    }

    override fun viewAppLogs() {
        viewModelScope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching {
                    ProcessBuilder("logcat", "-d", "-v", "time", "--pid=${android.os.Process.myPid()}")
                        .redirectErrorStream(true).start().inputStream.bufferedReader().use { it.readText() }
                }.getOrNull()
            }
            if (text.isNullOrBlank()) return@launch snackbar(str(R.string.no_logs_to_show))
            openLogs = OpenSource(str(R.string.app_logs), text, Screen.SETTINGS, isLog = true)
        }
    }

    fun closeLogs() {
        openLogs = null
    }

    fun copyLogs() {
        val source = openLogs ?: return
        runCatching {
            app.getSystemService(ClipboardManager::class.java)
                .setPrimaryClip(ClipData.newPlainText(source.name, source.text))
        }.onSuccess { snackbar(str(R.string.source_copied)) }
            .onFailure { snackbar(str(R.string.too_large_to_copy)) }
    }

    override fun popSettingsPage(): Boolean {
        if (openLogs != null) {
            openLogs = null
            return true
        }
        if (showPasswordsOverlay) {
            showPasswordsOverlay = false
            passwordsUnlocked = false
            return true
        }
        if (settingsStack.isNotEmpty()) {
            settingsStack.removeAt(settingsStack.lastIndex)
            return true
        }
        return false
    }
}
