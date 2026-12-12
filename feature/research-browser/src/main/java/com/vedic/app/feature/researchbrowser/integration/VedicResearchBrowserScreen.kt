package com.vedic.app.feature.researchbrowser.integration

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.provider.MediaStore
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.MimeTypeMap
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.eddy.browser.R
import app.eddy.browser.VideoGestureLayout
import app.eddy.browser.browser.BrowserRoot
import app.eddy.browser.browser.BrowserViewModel
import app.eddy.browser.browser.MediaService
import app.eddy.browser.browser.UiEffect
import app.eddy.browser.privacy.ExitCleanupService
import app.eddy.browser.ui.theme.LocalEddyBrandLogo
import app.eddy.browser.ui.theme.LocalEddyHostBottomPadding
import app.eddy.browser.ui.theme.LocalEddyHostNavBarDocked
import app.eddy.browser.ui.theme.LocalEddySecureScreenCallback
import app.eddy.browser.util.str
import kotlinx.coroutines.CompletableDeferred
import java.io.File

/** Snapshot of the currently active webpage handed off to Vedic AI or Vedic Notes. */
data class BrowserAiPageContext(
    val url: String,
    val title: String,
    val extractedText: String,
    val isIncognito: Boolean,
)

/**
 * Native Vedic host screen for the integrated Eddy Browser ("Vedic Browser").
 *
 * Preserves Eddy Browser's full WebView engine, floating toolbar, tab switcher, gestures,
 * reader mode, ad/tracker blocker, password manager, downloads, PDF viewer, and Material 3
 * Expressive interface while inheriting Vedic's centralized Appearance settings, dynamic
 * Vedic app icon, visible Vedic navigation bar, inline Vedic AI Summarize, and Vedic Notes clipping.
 */
@Composable
fun VedicResearchBrowserScreen(
    initialUrl: String? = null,
    openDownloadsOnLaunch: Boolean = false,
    onOpenBrowserSettings: (initialPageName: String?) -> Unit,
    onExitBrowser: () -> Unit,
    onIncognitoSecurityChanged: (Boolean) -> Unit = {},
    onFullscreenVideoActiveChanged: (Boolean) -> Unit = {},
    onBrowserFullscreenChanged: (Boolean) -> Unit = {},
    brandLogo: (@Composable () -> Unit)? = null,
    hostBottomPadding: Dp = 0.dp,
    hostNavBarDocked: Boolean = false,
    onOpenVedicAi: ((BrowserAiPageContext) -> Unit)? = null,
    onSavePageToNotes: ((BrowserAiPageContext) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findComponentActivity() }
    val vm: BrowserViewModel = remember(activity) {
        if (activity != null) {
            ViewModelProvider(activity)[BrowserViewModel::class.java]
        } else {
            BrowserViewModel(context.applicationContext as android.app.Application)
        }
    }

    val latestOpenSettings by rememberUpdatedState(onOpenBrowserSettings)
    val latestExitBrowser by rememberUpdatedState(onExitBrowser)
    val latestSecureCallback by rememberUpdatedState(onIncognitoSecurityChanged)
    val latestFullscreenCallback by rememberUpdatedState(onFullscreenVideoActiveChanged)
    val latestBrowserFullscreenCallback by rememberUpdatedState(onBrowserFullscreenChanged)
    val latestOpenVedicAi by rememberUpdatedState(onOpenVedicAi)
    val latestSavePageToNotes by rememberUpdatedState(onSavePageToNotes)

    val settings by vm.settingsState.collectAsStateWithLifecycle()

    // One-time non-destructive migration of legacy Vedic browser data on first browser launch.
    LaunchedEffect(Unit) {
        VedicBrowserDataMigrator.migrateOnceAsync(
            context.applicationContext,
            EddyRuntimeHost.container(context),
        )
    }

    // Wire host settings, Vedic AI, Vedic Notes, and memory-trim hooks.
    DisposableEffect(vm) {
        val trimHook: (Int) -> Unit = { level -> vm.tabs.onTrimMemory(level) }
        vm.onOpenHostSettingsCallback = { page -> latestOpenSettings(page?.name) }
        vm.onOpenVedicAiCallback = { url, title, extractedText, isIncognito ->
            latestOpenVedicAi?.invoke(
                BrowserAiPageContext(
                    url = url,
                    title = title,
                    extractedText = extractedText,
                    isIncognito = isIncognito,
                ),
            )
        }
        vm.onSavePageToNotesCallback = { url, title, extractedText ->
            latestSavePageToNotes?.invoke(
                BrowserAiPageContext(
                    url = url,
                    title = title,
                    extractedText = extractedText,
                    isIncognito = false,
                ),
            )
        }
        EddyRuntimeHost.registerActiveSessionTrimHook(trimHook)
        onDispose {
            if (vm.onOpenHostSettingsCallback != null) {
                vm.onOpenHostSettingsCallback = null
            }
            vm.onOpenVedicAiCallback = null
            vm.onSavePageToNotesCallback = null
            EddyRuntimeHost.registerActiveSessionTrimHook(null)
        }
    }

    // Open requested URL or downloads when launched from Notes, Vedic AI, or a download notification.
    var lastHandledUrl by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(initialUrl) {
        val url = initialUrl?.trim().orEmpty()
        if (url.isNotEmpty() && url != lastHandledUrl) {
            lastHandledUrl = url
            vm.openUrlFromHost(url)
        }
    }
    LaunchedEffect(openDownloadsOnLaunch) {
        if (openDownloadsOnLaunch) {
            vm.openDownloadsFromHost()
        }
    }

    // Arm ExitCleanupService whenever clearOnExit is enabled.
    LaunchedEffect(settings.clearOnExit) {
        if (settings.clearOnExit) ExitCleanupService.arm(context.applicationContext)
    }

    // Coordinate fullscreen system bar hiding with Eddy's fullscreen mode and restore on exit.
    LaunchedEffect(vm.fullscreen, activity) {
        activity?.let { act ->
            applyBrowserSystemBars(act, hide = vm.fullscreen)
        }
    }
    DisposableEffect(vm, activity) {
        activity?.let { act -> vm.tabs.onActivityCreated(act) }
        onDispose {
            activity?.let { act ->
                applyBrowserSystemBars(act, hide = false)
                if (act.isFinishing || act.isChangingConfigurations) {
                    vm.tabs.onActivityDestroyed()
                }
            }
        }
    }

    // Lifecycle mirroring Eddy's MainActivity for background audio, tab persistence, and WebView pause/resume.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        MediaService.stop(context.applicationContext)
        vm.tabs.selected?.webView?.onResume()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        if (MediaService.isPlaying(context.applicationContext)) {
            MediaService.start(context.applicationContext)
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        vm.onStop()
        if (!MediaService.isPlaying(context.applicationContext)) {
            vm.tabs.selected?.webView?.onPause()
        }
    }

    // Activity result launchers & fullscreen video custom view state for UiEffect handling.
    var permissionWaiter by remember { mutableStateOf<CompletableDeferred<Map<String, Boolean>>?>(null) }
    var fileCallback by remember { mutableStateOf<ValueCallback<Array<Uri>>?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var customView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    LaunchedEffect(vm.fullscreen, customView != null, vm.screen) {
        val hideHostNavBar = vm.fullscreen ||
            customView != null ||
            (vm.screen != app.eddy.browser.browser.Screen.BROWSER && vm.screen != app.eddy.browser.browser.Screen.TABS)
        latestBrowserFullscreenCallback(hideHostNavBar)
    }
    DisposableEffect(Unit) {
        onDispose { latestBrowserFullscreenCallback(false) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        permissionWaiter?.complete(grants)
        permissionWaiter = null
    }

    val fileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val uris = extractChosenFiles(result.resultCode, result.data, cameraUri)
        cameraUri = null
        fileCallback?.onReceiveValue(uris)
        fileCallback = null
    }

    fun hideCustomView() {
        val view = customView ?: return
        val act = activity
        if (act != null) {
            (act.window.decorView as? FrameLayout)?.removeView(view)
            act.window.attributes = act.window.attributes.apply {
                screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            }
            act.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            applyBrowserSystemBars(act, hide = vm.fullscreen)
        }
        (view as? ViewGroup)?.removeAllViews()
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        latestFullscreenCallback(false)
        vm.onCustomViewClosed()
    }

    fun showCustomView(view: View, callback: WebChromeClient.CustomViewCallback) {
        val act = activity
        if (act == null || customView != null) {
            callback.onCustomViewHidden()
            return
        }
        val layout = VideoGestureLayout(act, act.window, vm::seekVideo)
        layout.addView(
            view,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            ),
        )
        customView = layout
        customViewCallback = callback
        (act.window.decorView as? FrameLayout)?.addView(
            layout,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            ),
        )
        act.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        applyBrowserSystemBars(act, hide = true)
        latestFullscreenCallback(true)
    }

    DisposableEffect(Unit) {
        onDispose {
            hideCustomView()
            permissionWaiter?.complete(emptyMap())
            permissionWaiter = null
            fileCallback?.onReceiveValue(null)
            fileCallback = null
        }
    }

    LaunchedEffect(vm, activity) {
        vm.effectFlow.collect { effect ->
            when (effect) {
                is UiEffect.ChooseFile -> {
                    fileCallback?.onReceiveValue(null)
                    fileCallback = effect.callback
                    val params = effect.params
                    val accepts = params.acceptTypes.joinToString(",")
                    val wantsPhoto = accepts.isBlank() || "image" in accepts || "*/*" in accepts
                    val wantsVideo = "video" in accepts
                    var cameraAllowed = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (!cameraAllowed && params.isCaptureEnabled && (wantsPhoto || wantsVideo)) {
                        val waiter = CompletableDeferred<Map<String, Boolean>>()
                        permissionWaiter = waiter
                        permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                        cameraAllowed = waiter.await()[Manifest.permission.CAMERA] == true
                    }
                    val extra = mutableListOf<Intent>()
                    if (cameraAllowed && wantsPhoto && !wantsVideo) {
                        val dir = File(context.cacheDir, "capture").apply { mkdirs() }
                        dir.listFiles()
                            ?.filter { System.currentTimeMillis() - it.lastModified() > 86_400_000L }
                            ?.forEach { it.delete() }
                        val file = File(dir, "IMG_${System.currentTimeMillis()}.jpg")
                        runCatching {
                            FileProvider.getUriForFile(
                                context,
                                EddyRuntimeHost.fileProviderAuthority(context),
                                file,
                            )
                        }.onSuccess { uri ->
                            cameraUri = uri
                            extra += Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                                .putExtra(MediaStore.EXTRA_OUTPUT, uri)
                                .addFlags(
                                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                                )
                        }
                    }
                    if (cameraAllowed && wantsVideo) {
                        extra += Intent(MediaStore.ACTION_VIDEO_CAPTURE)
                    }
                    val intent = if (params.isCaptureEnabled && extra.isNotEmpty()) {
                        extra.first()
                    } else {
                        Intent.createChooser(
                            documentPickerIntent(params),
                            params.title ?: str(R.string.choose_file),
                        ).putExtra(Intent.EXTRA_INITIAL_INTENTS, extra.toTypedArray())
                    }
                    try {
                        fileLauncher.launch(intent)
                    } catch (_: ActivityNotFoundException) {
                        fileCallback?.onReceiveValue(null)
                        fileCallback = null
                    }
                }

                is UiEffect.RequestPermissions -> {
                    val waiter = CompletableDeferred<Map<String, Boolean>>()
                    permissionWaiter = waiter
                    permissionLauncher.launch(effect.permissions.toTypedArray())
                    effect.result.complete(waiter.await())
                }

                is UiEffect.ShowCustomView -> showCustomView(effect.view, effect.callback)
                UiEffect.HideCustomView -> hideCustomView()

                is UiEffect.Launch -> try {
                    val launchIntent = effect.intent.apply {
                        if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    (activity ?: context).startActivity(launchIntent)
                    effect.onSuccess?.invoke()
                } catch (_: ActivityNotFoundException) {
                    effect.onFailure?.invoke() ?: vm.snackbar(str(R.string.no_app_can_open_this))
                } catch (_: SecurityException) {
                    effect.onFailure?.invoke() ?: vm.snackbar(str(R.string.could_not_open_this))
                }

                is UiEffect.Print -> try {
                    val printHost = activity ?: context
                    printHost.getSystemService(PrintManager::class.java)
                        ?.print(effect.jobName, effect.adapter, PrintAttributes.Builder().build())
                } catch (_: Exception) {
                    vm.snackbar(str(R.string.could_not_print_this_page))
                }

                is UiEffect.OpenFile -> try {
                    val viewIntent = Intent(Intent.ACTION_VIEW)
                        .setDataAndTypeAndNormalize(
                            Uri.parse(effect.uri),
                            effect.mime.ifBlank { "*/*" },
                        )
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        .apply { if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                    (activity ?: context).startActivity(viewIntent)
                } catch (_: Exception) {
                    vm.snackbar(str(R.string.no_app_can_open_this_file_or_it_was_move))
                }
            }
        }
    }

    // When Eddy has no internal back stack left, return cleanly to Vedic.
    BackHandler(enabled = !vm.canHandleBack) {
        latestExitBrowser()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clipToBounds()
            .testTag("vedic_research_browser_root"),
    ) {
        ProvideVedicEddyAppearance {
            CompositionLocalProvider(
                LocalEddySecureScreenCallback provides { secure -> latestSecureCallback(secure) },
                LocalEddyBrandLogo provides brandLogo,
                LocalEddyHostBottomPadding provides hostBottomPadding,
                LocalEddyHostNavBarDocked provides hostNavBarDocked,
            ) {
                BrowserRoot(vm)
            }
        }
    }
}

private fun extractChosenFiles(resultCode: Int, data: Intent?, cameraUri: Uri?): Array<Uri>? {
    if (resultCode != Activity.RESULT_OK) return null
    val clip = data?.clipData
    if (clip != null && clip.itemCount > 0) {
        return Array(clip.itemCount) { i -> clip.getItemAt(i).uri }
    }
    data?.data?.let { return arrayOf(it) }
    cameraUri?.let { return arrayOf(it) }
    return null
}

private fun documentPickerIntent(params: WebChromeClient.FileChooserParams): Intent {
    val types = params.acceptTypes
        .flatMap { it.split(',') }
        .map { it.trim().lowercase() }
        .mapNotNull { t ->
            when {
                t.isEmpty() -> null
                t.contains('/') -> t
                t.startsWith('.') -> MimeTypeMap.getSingleton().getMimeTypeFromExtension(t.removePrefix("."))
                else -> null
            }
        }
        .distinct()
    return Intent(Intent.ACTION_OPEN_DOCUMENT)
        .addCategory(Intent.CATEGORY_OPENABLE)
        .apply {
            type = types.singleOrNull() ?: "*/*"
            if (types.size > 1) putExtra(Intent.EXTRA_MIME_TYPES, types.toTypedArray())
            putExtra(
                Intent.EXTRA_ALLOW_MULTIPLE,
                params.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE,
            )
        }
}

private fun applyBrowserSystemBars(activity: Activity, hide: Boolean) {
    WindowCompat.getInsetsController(activity.window, activity.window.decorView).run {
        systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (hide) hide(WindowInsetsCompat.Type.systemBars())
        else show(WindowInsetsCompat.Type.systemBars())
    }
}

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}
