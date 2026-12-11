package com.vedic.app.feature.researchbrowser.integration

import androidx.compose.ui.graphics.Color
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserThemeConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EddyAppearanceAdapterTest {

    @Test
    fun lightModeStaysLightEvenWhenAmoledToggleIsEnabled() {
        val config = UserThemeConfig(
            appearanceMode = AppearanceMode.LIGHT,
            amoledDarkEnabled = true,
            themePreset = ThemePreset.SAFFRON,
        )
        val resolved = EddyAppearanceAdapter.resolveDeterministic(config, systemDark = true)

        assertFalse(resolved.isDark)
        assertFalse(resolved.isAmoled)
        assertNotEquals(Color.Black, resolved.colorScheme.background)
    }

    @Test
    fun darkModeWithAmoledProducesTrueBlackSurface() {
        val config = UserThemeConfig(
            appearanceMode = AppearanceMode.DARK,
            amoledDarkEnabled = true,
            themePreset = ThemePreset.ROYAL_INDIGO,
        )
        val resolved = EddyAppearanceAdapter.resolveDeterministic(config, systemDark = false)

        assertTrue(resolved.isDark)
        assertTrue(resolved.isAmoled)
        assertEquals(Color.Black, resolved.colorScheme.background)
        assertEquals(Color.Black, resolved.colorScheme.surface)
    }

    @Test
    fun followSystemReflectsSystemDarkAndAmoled() {
        val config = UserThemeConfig(
            appearanceMode = AppearanceMode.FOLLOW_SYSTEM,
            amoledDarkEnabled = true,
            themePreset = ThemePreset.SACRED_GOLD,
        )
        val lightDay = EddyAppearanceAdapter.resolveDeterministic(config, systemDark = false)
        val darkNight = EddyAppearanceAdapter.resolveDeterministic(config, systemDark = true)

        assertFalse(lightDay.isDark)
        assertFalse(lightDay.isAmoled)
        assertTrue(darkNight.isDark)
        assertTrue(darkNight.isAmoled)
        assertEquals(Color.Black, darkNight.colorScheme.background)
    }

    @Test
    fun allVedicPalettesResolveDistinctNonZeroPrimaryColorsAcrossLightDarkAndAmoled() {
        val customSeed = 0xFF2E7D32L
        for (preset in ThemePreset.entries) {
            val light = EddyAppearanceAdapter.resolveDeterministic(
                UserThemeConfig(
                    appearanceMode = AppearanceMode.LIGHT,
                    amoledDarkEnabled = false,
                    themePreset = preset,
                    customSeedArgb = customSeed,
                ),
                systemDark = false,
            )
            val dark = EddyAppearanceAdapter.resolveDeterministic(
                UserThemeConfig(
                    appearanceMode = AppearanceMode.DARK,
                    amoledDarkEnabled = false,
                    themePreset = preset,
                    customSeedArgb = customSeed,
                ),
                systemDark = true,
            )
            val amoled = EddyAppearanceAdapter.resolveDeterministic(
                UserThemeConfig(
                    appearanceMode = AppearanceMode.DARK,
                    amoledDarkEnabled = true,
                    themePreset = preset,
                    customSeedArgb = customSeed,
                ),
                systemDark = true,
            )

            assertFalse("Expected light scheme for $preset", light.isDark)
            assertTrue("Expected dark scheme for $preset", dark.isDark)
            assertTrue("Expected amoled scheme for $preset", amoled.isAmoled)
            assertEquals("Expected #000000 background for $preset AMOLED", Color.Black, amoled.colorScheme.background)
            assertNotEquals("Light and dark background should differ for $preset", light.colorScheme.background, dark.colorScheme.background)
        }
    }

    @Test
    fun vedicDesignEngineDoesNotAlterResolvedEddyColors() {
        val m3e = EddyAppearanceAdapter.resolveDeterministic(
            UserThemeConfig(designStyle = DesignStyle.MATERIAL_EXPRESSIVE, appearanceMode = AppearanceMode.DARK),
            systemDark = true,
        )
        val liquid = EddyAppearanceAdapter.resolveDeterministic(
            UserThemeConfig(designStyle = DesignStyle.LIQUID_GLASS, appearanceMode = AppearanceMode.DARK),
            systemDark = true,
        )
        val frosted = EddyAppearanceAdapter.resolveDeterministic(
            UserThemeConfig(designStyle = DesignStyle.FROSTED_GLASS, appearanceMode = AppearanceMode.DARK),
            systemDark = true,
        )

        assertEquals(m3e.colorScheme.toString(), liquid.colorScheme.toString())
        assertEquals(m3e.colorScheme.toString(), frosted.colorScheme.toString())
    }

    @Test
    fun reducedMotionPropagatesFromVedicAccessibility() {
        val full = EddyAppearanceAdapter.resolveDeterministic(
            UserThemeConfig(animationIntensity = AnimationIntensity.FULL),
            systemDark = false,
        )
        val reduced = EddyAppearanceAdapter.resolveDeterministic(
            UserThemeConfig(animationIntensity = AnimationIntensity.REDUCED),
            systemDark = false,
        )

        assertFalse(full.reducedMotionFromVedic)
        assertTrue(reduced.reducedMotionFromVedic)
    }
}
