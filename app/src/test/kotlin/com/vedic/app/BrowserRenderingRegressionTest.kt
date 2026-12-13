package com.vedic.app

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.eddy.browser.browser.BrowserLoadingStage
import app.eddy.browser.browser.BrowserViewModel
import app.eddy.browser.browser.Prompt
import app.eddy.browser.data.database.Bookmark
import app.eddy.browser.data.models.ToolbarPosition
import app.eddy.browser.settings.EddySettingsViewModel
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.designsystem.VedicTheme
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserThemeConfig
import com.vedic.app.feature.researchbrowser.integration.EddyRuntimeHost
import com.vedic.app.feature.researchbrowser.integration.VedicBrowserSettingsScreen
import com.vedic.app.feature.researchbrowser.integration.VedicResearchBrowserScreen
import com.vedic.app.ui.bottomNavigationOverlapPadding
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class BrowserRenderingRegressionTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun assertZeroPureWhiteEdgeBleed(label: String) {
        val bitmap = composeRule.onNodeWithTag("vedic_research_browser_root")
            .captureToImage()
            .asAndroidBitmap()

        // Sample top chrome band and bottom host-inset band behind Vedic's floating pill.
        val sampleXs = listOf(bitmap.width / 8, bitmap.width / 2, (bitmap.width * 7) / 8)
        val topBandYs = listOf(4, 12, 24)
        val bottomBandYs = listOf(bitmap.height - 60, bitmap.height - 32, bitmap.height - 10)

        var pureWhiteCount = 0
        (topBandYs + bottomBandYs).forEach { y ->
            val clampedY = y.coerceIn(0, bitmap.height - 1)
            sampleXs.forEach { x ->
                val pixel = bitmap.getPixel(x.coerceIn(0, bitmap.width - 1), clampedY)
                if (pixel == Color.WHITE) pureWhiteCount++
            }
        }
        Truth.assertWithMessage("pure-white bleed pixels in $label")
            .that(pureWhiteCount)
            .isEqualTo(0)
    }

    @Test
    fun bottomNavigationOverlapPaddingHandlesExtremeSpringAndInvalidValues() {
        assertThat(bottomNavigationOverlapPadding(92.dp, 0f)).isEqualTo(92.dp)
        assertThat(bottomNavigationOverlapPadding(92.dp, 1f)).isEqualTo(0.dp)
        assertThat(bottomNavigationOverlapPadding(92.dp, 1.35f)).isEqualTo(0.dp)
        assertThat(bottomNavigationOverlapPadding(92.dp, -0.4f)).isEqualTo(92.dp)
        assertThat(bottomNavigationOverlapPadding(92.dp, Float.NaN)).isEqualTo(92.dp)
        assertThat(bottomNavigationOverlapPadding(92.dp, Float.POSITIVE_INFINITY)).isEqualTo(92.dp)
        assertThat(bottomNavigationOverlapPadding(92.dp, Float.NEGATIVE_INFINITY)).isEqualTo(92.dp)
        assertThat(bottomNavigationOverlapPadding((-24).dp, 0.25f)).isEqualTo(0.dp)

        // Rapid scroll reversals must stay non-negative and bounded within [0, basePadding].
        val rapidFractions = listOf(0f, 0.6f, 1.08f, 0.2f, -0.15f, 0.95f, 1.2f, 0f)
        rapidFractions.forEach { f ->
            val padded = bottomNavigationOverlapPadding(92.dp, f)
            assertThat(padded.value).isAtLeast(0f)
            assertThat(padded.value).isAtMost(92f)
        }
    }

    @Test
    fun browserChromeAndHostBottomInsetRenderWithoutWhiteBleedAcrossThemes() {
        var activeConfig by mutableStateOf(
            UserThemeConfig(
                themePreset = ThemePreset.MINIMAL_VEDIC,
                appearanceMode = AppearanceMode.DARK,
                amoledDarkEnabled = true,
            ),
        )

        composeRule.setContent {
            VedicTheme(themeConfig = activeConfig) {
                VedicResearchBrowserScreen(
                    onOpenBrowserSettings = {},
                    onExitBrowser = {},
                    hostBottomPadding = 92.dp,
                    hostNavBarDocked = false,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        val configs = listOf(
            "AMOLED_DARK" to UserThemeConfig(
                themePreset = ThemePreset.MINIMAL_VEDIC,
                appearanceMode = AppearanceMode.DARK,
                amoledDarkEnabled = true,
            ),
            "STANDARD_DARK" to UserThemeConfig(
                themePreset = ThemePreset.MINIMAL_VEDIC,
                appearanceMode = AppearanceMode.DARK,
                amoledDarkEnabled = false,
            ),
            "WARM_LIGHT" to UserThemeConfig(
                themePreset = ThemePreset.MINIMAL_VEDIC,
                appearanceMode = AppearanceMode.LIGHT,
                amoledDarkEnabled = false,
            ),
        )

        configs.forEach { (label, config) ->
            composeRule.runOnIdle { activeConfig = config }
            composeRule.waitForIdle()

            // Top toolbar & clipped page container must always stay visible across live theme switches.
            composeRule.onNodeWithTag("browser_top_chrome").assertIsDisplayed()
            composeRule.onNodeWithTag("browser_page_container").assertIsDisplayed()

            assertZeroPureWhiteEdgeBleed(label)

            // Verify idle Home screen does not leave an orphan loading cover.
            assertThat(
                composeRule.onAllNodesWithTag("browser_loading_surface").fetchSemanticsNodes(),
            ).isEmpty()
        }
    }

    @Test
    fun browserSlowNetworkLoadingAndBottomInsetScrollTransitionsNeverBleedWhite() {
        var activeConfig by mutableStateOf(
            UserThemeConfig(
                themePreset = ThemePreset.MINIMAL_VEDIC,
                appearanceMode = AppearanceMode.DARK,
                amoledDarkEnabled = true,
            ),
        )
        var hostBottomPadding by mutableStateOf(92.dp)
        var hostNavBarDocked by mutableStateOf(false)
        var capturedVm: BrowserViewModel? = null

        composeRule.setContent {
            val activity = LocalContext.current as ComponentActivity
            capturedVm = ViewModelProvider(activity)[BrowserViewModel::class.java]
            VedicTheme(themeConfig = activeConfig) {
                VedicResearchBrowserScreen(
                    onOpenBrowserSettings = {},
                    onExitBrowser = {},
                    hostBottomPadding = hostBottomPadding,
                    hostNavBarDocked = hostNavBarDocked,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) { capturedVm?.tabs?.selected != null }
        val vm = requireNotNull(capturedVm)

        // Start a slow-network navigation before any first visual commit arrives.
        composeRule.runOnIdle {
            val tab = requireNotNull(vm.tabs.selected)
            tab.beginNavigation("https://slow.vedic.example/page", fromHome = true)
            tab.markPageStarted("https://slow.vedic.example/page")
            tab.progress = 25
        }
        composeRule.waitForIdle()

        // Sweep host bottom padding (simulating fast fling hide/show & docked/floating nav bar) across themes.
        val insetSteps = listOf(
            Triple("AMOLED_SLOW_FLOATING", 92.dp, false),
            Triple("AMOLED_SLOW_MID_HIDE", 46.dp, false),
            Triple("AMOLED_SLOW_HIDDEN", 0.dp, false),
            Triple("AMOLED_SLOW_DOCKED", 80.dp, true),
        )
        insetSteps.forEach { (label, pad, docked) ->
            composeRule.runOnIdle {
                hostBottomPadding = pad
                hostNavBarDocked = docked
            }
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("browser_top_chrome").assertIsDisplayed()
            composeRule.onNodeWithTag("browser_page_container").assertIsDisplayed()
            assertZeroPureWhiteEdgeBleed(label)
        }

        // Switch live to Standard Dark and Warm Light while still awaiting first visual commit.
        composeRule.runOnIdle {
            hostBottomPadding = 92.dp
            hostNavBarDocked = false
            activeConfig = UserThemeConfig(
                themePreset = ThemePreset.MINIMAL_VEDIC,
                appearanceMode = AppearanceMode.DARK,
                amoledDarkEnabled = false,
            )
        }
        composeRule.waitForIdle()
        assertZeroPureWhiteEdgeBleed("DARK_SLOW_LOADING")

        composeRule.runOnIdle {
            activeConfig = UserThemeConfig(
                themePreset = ThemePreset.MINIMAL_VEDIC,
                appearanceMode = AppearanceMode.LIGHT,
                amoledDarkEnabled = false,
            )
        }
        composeRule.waitForIdle()
        assertZeroPureWhiteEdgeBleed("WARM_LIGHT_SLOW_LOADING")

        // Stopping before first paint cleanly restores Home instead of leaving a white page.
        composeRule.runOnIdle { vm.reloadOrStop() }
        composeRule.waitForIdle()
        assertThat(vm.tabs.selected?.loadingStage).isEqualTo(BrowserLoadingStage.IDLE_HOME)
        assertThat(vm.tabs.selected?.isHome).isTrue()
    }

    @Test
    fun browserBottomToolbarModeAndMultiCopyBookmarkPromptRenderCleanly() {
        var capturedVm: BrowserViewModel? = null
        var capturedActivity: ComponentActivity? = null

        composeRule.setContent {
            val activity = LocalContext.current as ComponentActivity
            capturedActivity = activity
            capturedVm = ViewModelProvider(activity)[BrowserViewModel::class.java]
            VedicTheme(
                themeConfig = UserThemeConfig(
                    themePreset = ThemePreset.MINIMAL_VEDIC,
                    appearanceMode = AppearanceMode.DARK,
                    amoledDarkEnabled = true,
                ),
            ) {
                VedicResearchBrowserScreen(
                    onOpenBrowserSettings = {},
                    onExitBrowser = {},
                    hostBottomPadding = 92.dp,
                    hostNavBarDocked = false,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        val vm = composeRule.runOnIdle {
            requireNotNull(capturedVm).also {
                // Exercise the toolbar and dialog with a home tab independent of session restoration.
                it.tabs.newTab(url = "", incognito = false)
            }
        }
        val store = EddyRuntimeHost.container(requireNotNull(capturedActivity)).settingsStore

        try {
            runBlocking { store.update { it.copy(toolbarPosition = ToolbarPosition.BOTTOM) } }
            composeRule.waitUntil(timeoutMillis = 5_000) {
                vm.settings.toolbarPosition == ToolbarPosition.BOTTOM
            }
            composeRule.waitForIdle()

            composeRule.onNodeWithTag("browser_bottom_chrome").assertIsDisplayed()
            composeRule.onNodeWithTag("browser_page_container").assertIsDisplayed()
            assertZeroPureWhiteEdgeBleed("AMOLED_BOTTOM_TOOLBAR")

            // Exercise upstream 0.6.45-beta multi-copy bookmark removal chooser in Compose PromptHost.
            val copyA = Bookmark(id = 101L, title = "Gita Commentary", url = "https://example.org/gita", folderId = 1L)
            val copyB = Bookmark(id = 102L, title = "Gita Study Copy", url = "https://example.org/gita", folderId = 2L)
            val prompt = Prompt.RemoveBookmark(
                copies = listOf(copyA to "Bookmarks / Study", copyB to "Bookmarks / Archive"),
            )
            composeRule.runOnIdle { vm.prompts.add(prompt) }
            composeRule.waitForIdle()

            composeRule.onNodeWithText("Choose a bookmark to remove").assertIsDisplayed()
            composeRule.onNodeWithText("Gita Commentary").assertIsDisplayed()
            composeRule.onNodeWithText("Gita Study Copy").assertIsDisplayed()
            composeRule.onNodeWithText("Bookmarks / Archive").assertIsDisplayed()

            composeRule.onNodeWithText("Gita Study Copy").performClick()
            composeRule.waitForIdle()
            assertThat(vm.prompts).doesNotContain(prompt)
        } finally {
            runBlocking { store.update { it.copy(toolbarPosition = ToolbarPosition.TOP) } }
        }
    }

    @Test
    fun startPageRendersWallpaperChangesFromSeparateBrowserSettings() {
        lateinit var browser: BrowserViewModel
        lateinit var settings: EddySettingsViewModel
        lateinit var photo: File
        val wallpaper = composeRule.onAllNodesWithTag("browser_home_wallpaper")

        composeRule.setContent {
            val activity = LocalContext.current as ComponentActivity
            browser = ViewModelProvider(activity)[BrowserViewModel::class.java]
            settings = ViewModelProvider(activity)[EddySettingsViewModel::class.java]
            VedicTheme {
                VedicResearchBrowserScreen(onOpenBrowserSettings = {}, onExitBrowser = {})
            }
        }
        composeRule.runOnIdle {
            browser.tabs.newTab(url = "", incognito = false)
            photo = File.createTempFile("wallpaper", ".png", settings.getApplication<android.app.Application>().cacheDir)
        }

        fun choosePhoto(color: Int) {
            val bitmap = Bitmap.createBitmap(32, 32, Bitmap.Config.ARGB_8888)
            bitmap.eraseColor(color)
            photo.outputStream().use { check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)) }
            bitmap.recycle()
            composeRule.runOnIdle { settings.setWallpaper(Uri.fromFile(photo)) }
        }

        try {
            assertThat(wallpaper.fetchSemanticsNodes()).isEmpty()
            choosePhoto(Color.RED)
            composeRule.waitUntil(timeoutMillis = 10_000) { wallpaper.fetchSemanticsNodes().isNotEmpty() }
            val firstVersion = browser.wallpaperVersion.value
            assertThat(firstVersion).isGreaterThan(0L)

            choosePhoto(Color.BLUE)
            composeRule.waitUntil(timeoutMillis = 10_000) { browser.wallpaperVersion.value > firstVersion }
            assertThat(settings.wallpaperVersion.value).isEqualTo(browser.wallpaperVersion.value)
            composeRule.onNodeWithTag("browser_home_wallpaper").assertIsDisplayed()

            composeRule.runOnIdle { settings.removeWallpaper() }
            composeRule.waitUntil(timeoutMillis = 10_000) { wallpaper.fetchSemanticsNodes().isEmpty() }
            assertThat(browser.wallpaperVersion.value).isEqualTo(0L)
        } finally {
            composeRule.runOnIdle { settings.removeWallpaper() }
            photo.delete()
        }
    }

    @Test
    fun browserSettingsUnderAmoledKeepsDarkenPagesIndependentAndRendersCleanly() {
        var capturedActivity: ComponentActivity? = null

        composeRule.setContent {
            capturedActivity = LocalContext.current as ComponentActivity
            VedicTheme(
                themeConfig = UserThemeConfig(
                    themePreset = ThemePreset.MINIMAL_VEDIC,
                    appearanceMode = AppearanceMode.DARK,
                    amoledDarkEnabled = true,
                ),
            ) {
                VedicBrowserSettingsScreen(
                    onBack = {},
                    onOpenVedicAppearance = {},
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("vedic_browser_settings_root").assertIsDisplayed()

        val settings = EddyRuntimeHost.container(requireNotNull(capturedActivity)).settings.value
        assertThat(settings.darkenPages).isFalse()
        assertThat(settings.toolbarPosition).isEqualTo(ToolbarPosition.TOP)
    }
}

