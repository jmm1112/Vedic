package com.vedic.app.core.datastore

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.NavigationBarStyle
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserThemeConfig
import kotlinx.serialization.json.Json
import org.junit.Test

class ThemeConfigMigrationTest {

    @Test
    fun legacyAmoledBlackMigratesToDarkPlusAmoledDarkEnabled() {
        val legacyJson = """
            {
              "designStyle": "MATERIAL_EXPRESSIVE",
              "themePreset": "SAFFRON",
              "appearanceMode": "AMOLED_BLACK",
              "readingSurfaceTheme": "AMOLED_INK",
              "customSeedArgb": 4291319831,
              "animationIntensity": "FULL",
              "reduceTransparency": false,
              "selectedAppIcon": "AMOLED"
            }
        """.trimIndent()

        val migrated = migrateLegacyThemeConfigJson(legacyJson)

        assertThat(migrated.appearanceMode).isEqualTo(AppearanceMode.DARK)
        assertThat(migrated.amoledDarkEnabled).isTrue()
        assertThat(migrated.themePreset).isEqualTo(ThemePreset.SAFFRON)
        assertThat(migrated.designStyle).isEqualTo(DesignStyle.MATERIAL_EXPRESSIVE)
        assertThat(migrated.navigationBarStyle).isEqualTo(NavigationBarStyle.CLASSIC)
    }

    @Test
    fun legacyGlassConfigWithoutNavigationStylePreservesModernFloatingBar() {
        val legacyJson = """
            {
              "designStyle": "FROSTED_GLASS",
              "themePreset": "LOTUS_PINK",
              "appearanceMode": "DARK"
            }
        """.trimIndent()

        val migrated = migrateLegacyThemeConfigJson(legacyJson)

        assertThat(migrated.designStyle).isEqualTo(DesignStyle.FROSTED_GLASS)
        assertThat(migrated.navigationBarStyle).isEqualTo(NavigationBarStyle.MODERN)
        assertThat(migrated.amoledDarkEnabled).isFalse()
    }

    @Test
    fun roundTripPreservesDecoupledDesignEngineAndNavigationBarStyle() {
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val original = UserThemeConfig(
            designStyle = DesignStyle.MATERIAL_EXPRESSIVE,
            navigationBarStyle = NavigationBarStyle.MODERN,
            appearanceMode = AppearanceMode.DARK,
            amoledDarkEnabled = true,
            navBarHideOnScroll = false,
            navBarSelectedLabelBesideIcon = true,
            showResearchBrowserInNavBar = false,
        )

        val encoded = json.encodeToString(original)
        val decoded = migrateLegacyThemeConfigJson(encoded, json)

        assertThat(decoded).isEqualTo(original)
    }

    @Test
    fun freshInstallDefaultsToAetherPrismAndModernNavigationBar() {
        val fresh = migrateLegacyThemeConfigJson(null)
        assertThat(fresh.designStyle).isEqualTo(DesignStyle.LIQUID_GLASS)
        assertThat(fresh.navigationBarStyle).isEqualTo(NavigationBarStyle.MODERN)
        assertThat(fresh.themePreset).isEqualTo(ThemePreset.MINIMAL_VEDIC)
        assertThat(fresh.customSeedArgb).isEqualTo(0xFFAC4A12)
        assertThat(fresh.showResearchBrowserInNavBar).isTrue()
    }
}
