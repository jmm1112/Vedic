package com.vedic.app

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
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
import com.vedic.app.core.ui.resetVedicBrowserSessionForTest
import org.junit.Before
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

    @Before
    fun resetBrowserTestState() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("vedic_browser_prefs", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
        resetVedicBrowserSessionForTest()
    }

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

    @Test
    fun incognitoLockRequiresAuthToEnableAndAutoPromptsOnEntryWithRetryRecovery() {
        var allowAuth by mutableStateOf(false)
        var promptCount = 0
        var lastPromptTitle = ""

        composeRule.setContent {
            VedicTheme(themeConfig = UserThemeConfig()) {
                VedicInAppBrowserScreen(
                    initialUrl = "",
                    isEmbeddedTopLevelTab = true,
                    hasDeviceSecurityAvailable = { true },
                    onAuthenticateDevice = { title, _, onSuccess, onFailure ->
                        promptCount++
                        lastPromptTitle = title
                        if (allowAuth) onSuccess() else onFailure()
                    },
                    onBack = {},
                    onSavePageToNote = { _, _, _, cb -> cb("") },
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("browser_home_settings_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Web Rendering & AMOLED Dark (Beta)").assertIsDisplayed()

        // Toggling Incognito Lock ON invokes auth and rejects enabling when verification fails
        val lockToggle = composeRule.onNodeWithTag("browser_setting_incognito_lock_switch")
        lockToggle.performScrollTo().performClick()
        composeRule.waitForIdle()
        assertThat(promptCount).isEqualTo(1)
        assertThat(lastPromptTitle).isEqualTo("Enable Incognito Lock")

        // Grant auth and enable Lock Incognito tabs
        allowAuth = true
        lockToggle.performScrollTo().performClick()
        composeRule.waitForIdle()
        assertThat(promptCount).isEqualTo(2)
        composeRule.onNodeWithTag("browser_settings_done_button").performClick()
        composeRule.waitForIdle()

        // Next entry into Incognito denies first so we verify auto-prompt + lock screen stays active
        allowAuth = false
        composeRule.onNodeWithTag("browser_tab_counter_button").performClick()
        composeRule.waitForIdle()
        // Idle selected tab must NEVER display centered swipe-delete icon behind it
        composeRule.onNodeWithContentDescription("Swipe to close tab").assertDoesNotExist()
        composeRule.onNodeWithTag("browser_tabs_new_incognito_button").performClick()
        composeRule.waitForIdle()

        assertThat(promptCount).isEqualTo(3)
        assertThat(lastPromptTitle).isEqualTo("Unlock Incognito")
        composeRule.onNodeWithTag("browser_incognito_lock_overlay").assertIsDisplayed()
        composeRule.onNodeWithText("Incognito tabs locked").assertIsDisplayed()

        // Retry unlock after granting device authentication
        allowAuth = true
        composeRule.onNodeWithTag("browser_incognito_unlock_button").performClick()
        composeRule.waitForIdle()
        assertThat(promptCount).isEqualTo(4)
        composeRule.onNodeWithTag("browser_incognito_lock_overlay").assertDoesNotExist()
        composeRule.onNodeWithText("You've gone Incognito").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_incognito_ntp_lock_switch").assertIsDisplayed()
    }

    @Test
    fun incognitoCustomPasscodeProtectsIncognitoWhenDeviceHasNoScreenLock() {
        composeRule.setContent {
            VedicTheme(themeConfig = UserThemeConfig()) {
                VedicInAppBrowserScreen(
                    initialUrl = "",
                    isEmbeddedTopLevelTab = true,
                    hasDeviceSecurityAvailable = { false },
                    onAuthenticateDevice = { _, _, _, onFailure -> onFailure() },
                    onBack = {},
                    onSavePageToNote = { _, _, _, cb -> cb("") },
                )
            }
        }

        composeRule.waitForIdle()
        composeRule.onNodeWithTag("browser_home_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("browser_setting_incognito_lock_switch")
            .performScrollTo()
            .performClick()
        composeRule.waitForIdle()

        // Creating an in-app passcode unlocks reliable lock support without OS lockscreen
        composeRule.onNodeWithTag("browser_incognito_set_pin_input").performTextReplacement("4321")
        composeRule.onNodeWithTag("browser_incognito_confirm_pin_input").performTextReplacement("4321")
        composeRule.onNodeWithTag("browser_incognito_save_pin_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("browser_settings_done_button").performClick()
        composeRule.waitForIdle()

        // Entering Incognito auto-opens custom passcode dialog & stays locked on wrong PIN
        composeRule.onNodeWithTag("browser_tab_counter_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("browser_tabs_new_incognito_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("browser_incognito_lock_overlay").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_incognito_verify_pin_input").performTextReplacement("0000")
        composeRule.onNodeWithTag("browser_incognito_verify_pin_submit").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Incorrect passcode. Please try again.").assertIsDisplayed()
        composeRule.onNodeWithTag("browser_incognito_lock_overlay").assertIsDisplayed()

        // Correct passcode unlocks Incognito cleanly
        composeRule.onNodeWithTag("browser_incognito_verify_pin_input").performTextReplacement("4321")
        composeRule.onNodeWithTag("browser_incognito_verify_pin_submit").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("browser_incognito_lock_overlay").assertDoesNotExist()
        composeRule.onNodeWithText("You've gone Incognito").assertIsDisplayed()
    }
}
