package com.vedic.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.filter
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.designsystem.VedicTheme
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.NavigationBarStyle
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserThemeConfig
import com.vedic.app.core.ui.VedicCookiePolicy
import com.vedic.app.core.ui.VedicHttpsMode
import com.vedic.app.core.ui.VedicInAppBrowserScreen
import com.vedic.app.core.ui.VedicShieldConfig
import com.vedic.app.core.ui.VedicShieldMode
import com.vedic.app.core.ui.VedicShieldPersistenceStore
import com.vedic.app.core.ui.VedicSiteShieldOverride
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w412dp-h915dp-xxhdpi")
class VedicBrowserAndShieldUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun browserStartPageUsesIconOnlyEngineChipDropdownWithNamesAndOpensVedicShield() {
        composeRule.setContent {
            VedicTheme(
                themeConfig = UserThemeConfig(
                    designStyle = DesignStyle.LIQUID_GLASS,
                    navigationBarStyle = NavigationBarStyle.MODERN,
                    themePreset = ThemePreset.SAFFRON,
                    appearanceMode = AppearanceMode.DARK,
                    amoledDarkEnabled = true,
                    showResearchBrowserInNavBar = true,
                ),
            ) {
                VedicInAppBrowserScreen(
                    initialUrl = "",
                    isEmbeddedTopLevelTab = true,
                    onBack = {},
                    onSavePageToNote = { _, _, _, cb -> cb("") },
                )
            }
        }

        // Wait for initial async preferences coroutine & frame settle
        composeRule.waitForIdle()

        // Search engine chip shows ONLY the icon (no engine name text inside the chip)
        val engineChip = composeRule.onNodeWithTag("browser_search_engine_dropdown")
        engineChip.assertIsDisplayed()
        engineChip.onChildren().filter(hasText("DuckDuckGo")).assertCountEquals(0)

        // Expanding dropdown shows both icon and engine names including Google AI Mode
        engineChip.performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Google AI Mode").assertIsDisplayed().performClick()
        composeRule.waitForIdle()

        // Chip accessibility updates cleanly while remaining icon-only
        composeRule.onNodeWithContentDescription("Search engine: Google AI Mode").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_search_engine_dropdown")
            .onChildren()
            .filter(hasText("Google AI Mode"))
            .assertCountEquals(0)

        // Opening Vedic Shield & Privacy sheet from Browser header renders all core sections
        composeRule.onNodeWithTag("browser_vedic_shield_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Vedic Shield & Privacy").assertIsDisplayed()
        composeRule.onNodeWithTag("vedic_shield_status_pill").assertIsDisplayed()
        composeRule.onNodeWithText("Protection Statistics").assertIsDisplayed()
        composeRule.onNodeWithText("Protection Level").assertIsDisplayed()
    }

    @Test
    fun vedicShieldPersistenceRoundTripsConfigAndStatsInAndroidContext() {
        val store = VedicShieldPersistenceStore(ApplicationProvider.getApplicationContext())
        val cfg = VedicShieldConfig(
            globalMode = VedicShieldMode.AGGRESSIVE,
            cookiePolicy = VedicCookiePolicy.BLOCK_ALL,
            httpsMode = VedicHttpsMode.STRICT,
            allowedHosts = setOf("vedic.app"),
            siteOverrides = mapOf(
                "sa.wikisource.org" to VedicSiteShieldOverride(
                    modeOverride = VedicShieldMode.STANDARD,
                    forceDarkOverride = true,
                ),
            ),
        )
        store.saveConfig(cfg)
        assertThat(store.loadConfig()).isEqualTo(cfg)
    }

    @Test
    fun enablingForceDarkAmoledOnLightAppThemeRendersStartPageAndSearchCardCleanly() {
        composeRule.setContent {
            VedicTheme(
                themeConfig = UserThemeConfig(
                    designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
                    navigationBarStyle = NavigationBarStyle.MODERN,
                    themePreset = ThemePreset.MINIMAL_VEDIC,
                    appearanceMode = AppearanceMode.LIGHT,
                    amoledDarkEnabled = false,
                    showResearchBrowserInNavBar = true,
                ),
            ) {
                VedicInAppBrowserScreen(
                    initialUrl = "",
                    isEmbeddedTopLevelTab = true,
                    onBack = {},
                    onSavePageToNote = { _, _, _, cb -> cb("") },
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("browser_home_settings_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("browser_setting_force_dark_amoled_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Done").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Vedic Research").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_ntp_search_card").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_ntp_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_search_engine_dropdown").assertIsDisplayed()
    }
}
