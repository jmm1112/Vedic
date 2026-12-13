package com.vedic.app.feature.researchbrowser.integration

import app.eddy.browser.R
import app.eddy.browser.TestStrings
import app.eddy.browser.data.models.Settings
import app.eddy.browser.settings.SettingsPage
import app.eddy.browser.settings.settingsIndex
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EddyIntegrationSmokeTest {

    init {
        TestStrings.install()
    }

    @Test
    fun standalonePagesAreRemovedFromSettingsPageEnum() {
        val names = SettingsPage.entries.map { it.name }.toSet()
        assertFalse("ABOUT must be removed", "ABOUT" in names)
        assertFalse("SUPPORT must be removed", "SUPPORT" in names)
        assertFalse("PRIVACY_POLICY must be removed", "PRIVACY_POLICY" in names)
        assertFalse("TERMS must be removed", "TERMS" in names)

        assertTrue(SettingsPage.GENERAL in SettingsPage.entries)
        assertTrue(SettingsPage.APPEARANCE in SettingsPage.entries)
        assertTrue(SettingsPage.PRIVACY in SettingsPage.entries)
        assertTrue(SettingsPage.TABS in SettingsPage.entries)
        assertTrue(SettingsPage.ADVANCED in SettingsPage.entries)
        assertTrue(SettingsPage.START_PAGE in SettingsPage.entries)
        assertTrue(SettingsPage.SEARCH_ENGINES in SettingsPage.entries)
        assertTrue(SettingsPage.SITE_PERMISSIONS in SettingsPage.entries)
        assertTrue(SettingsPage.FILTER_LISTS in SettingsPage.entries)
        assertTrue(SettingsPage.PRIVACY_REPORT in SettingsPage.entries)
    }

    @Test
    fun duplicateAppearanceAndStandaloneEntriesExcludedFromSettingsIndex() {
        val titles = settingsIndex.map { it.titleRes }.toSet()
        assertFalse(R.string.theme in titles)
        assertFalse(R.string.amoled_black in titles)
        assertFalse(R.string.dynamic_colors in titles)
        assertFalse(R.string.app_icon in titles)
        assertFalse(R.string.check_for_updates in titles)
        assertFalse(R.string.default_browser in titles)
        assertFalse(R.string.privacy_policy in titles)
        assertFalse(R.string.terms_of_service in titles)
        assertTrue(R.string.darken_websites in titles)
        assertTrue(R.string.ad_blocking in titles)
        assertTrue(R.string.filter_lists in titles)
        assertTrue(R.string.saved_passwords in titles)
    }

    @Test
    fun integratedDefaultsSuppressStandaloneOnboardingDiscordAndChangelog() {
        val defaults = Settings()
        assertTrue(defaults.onboardingCompleted)
        assertTrue(defaults.discordAnnounced)
        assertTrue(defaults.changelogSeen == Int.MAX_VALUE)
    }

    @Test
    fun runtimeHostIsLazyAndNotStartedOnColdJvmLoad() {
        assertFalse(EddyRuntimeHost.isBrowserSessionStarted())
    }

    @Test
    fun vedicBrowserBrandingAndAiPageContextAreConfigured() {
        assertTrue(R.string.vedic_browser_name != 0)
        assertTrue(R.string.vedic_ai_summarize != 0)
        assertTrue(R.string.save_to_vedic_notes != 0)
        val ctx = BrowserAiPageContext(
            url = "https://vedic.example/gita",
            title = "Bhagavad Gita Overview",
            extractedText = "Karma yoga commentary",
            isIncognito = false,
        )
        assertTrue(ctx.url.startsWith("https://"))
        assertFalse(ctx.isIncognito)
    }
}
