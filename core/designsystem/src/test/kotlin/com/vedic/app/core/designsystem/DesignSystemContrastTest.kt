package com.vedic.app.core.designsystem

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import com.google.common.truth.Truth.assertWithMessage
import com.vedic.app.core.model.ThemePreset
import org.junit.Test

class DesignSystemContrastTest {

    @Test
    fun allThemePresetsMeetWcagAaContrastInLightDarkAndAmoled() {
        val nonDynamicPresets = ThemePreset.entries.filter {
            it != ThemePreset.MATERIAL_YOU && it != ThemePreset.CUSTOM
        }

        nonDynamicPresets.forEach { preset ->
            listOf(
                Triple("Light", false, false),
                Triple("Dark", true, false),
                Triple("AMOLED", true, true),
            ).forEach { (modeName, isDark, isAmoled) ->
                val scheme = VedicPalettes.schemeForPreset(
                    preset = preset,
                    isDark = isDark,
                    isAmoled = isAmoled,
                )
                assertSchemeContrast(label = "${preset.name}-$modeName", scheme = scheme)
            }
        }
    }

    @Test
    fun customExtremeSeedsAlsoEnforceWcagAaContrast() {
        val extremeSeeds = listOf(
            0xFFFFEB3BL, // luminous yellow
            0xFF00E5FFL, // neon cyan
            0xFF050505L, // near black
            0xFFFFFFFFL, // pure white
            0xFFD946EFL, // bright magenta
        )

        extremeSeeds.forEach { seed ->
            listOf(
                Triple("Light", false, false),
                Triple("Dark", true, false),
                Triple("AMOLED", true, true),
            ).forEach { (modeName, isDark, isAmoled) ->
                val scheme = VedicPalettes.schemeForPreset(
                    preset = ThemePreset.CUSTOM,
                    isDark = isDark,
                    customSeedArgb = seed,
                    isAmoled = isAmoled,
                )
                assertSchemeContrast(
                    label = "CUSTOM-0x${seed.toString(16)}-$modeName",
                    scheme = scheme,
                )
            }
        }
    }

    private fun assertSchemeContrast(label: String, scheme: ColorScheme) {
        val criticalPairs = listOf(
            "onPrimary on primary" to (scheme.onPrimary to scheme.primary),
            "onSecondary on secondary" to (scheme.onSecondary to scheme.secondary),
            "onTertiary on tertiary" to (scheme.onTertiary to scheme.tertiary),
            "onPrimaryContainer on primaryContainer" to (scheme.onPrimaryContainer to scheme.primaryContainer),
            "onSecondaryContainer on secondaryContainer" to (scheme.onSecondaryContainer to scheme.secondaryContainer),
            "onTertiaryContainer on tertiaryContainer" to (scheme.onTertiaryContainer to scheme.tertiaryContainer),
            "onBackground on background" to (scheme.onBackground to scheme.background),
            "onSurface on surface" to (scheme.onSurface to scheme.surface),
            "onSurface on surfaceContainerHigh" to (scheme.onSurface to scheme.surfaceContainerHigh),
            "onSurfaceVariant on surfaceContainerHigh" to (scheme.onSurfaceVariant to scheme.surfaceContainerHigh),
            "onError on error" to (scheme.onError to scheme.error),
            "onErrorContainer on errorContainer" to (scheme.onErrorContainer to scheme.errorContainer),
        )

        criticalPairs.forEach { (pairName, colors) ->
            val (fg, bg) = colors
            val ratio = VedicPalettes.contrastRatio(fg, bg)
            assertWithMessage("$label [$pairName] contrast ratio=$ratio")
                .that(ratio)
                .isAtLeast(4.5)
        }
    }

    @Test
    fun amoledUsesPureBlackPrimarySurface() {
        val scheme = VedicPalettes.schemeForPreset(
            preset = ThemePreset.SAFFRON,
            isDark = true,
            isAmoled = true,
        )
        assertWithMessage("AMOLED background must be #000000")
            .that(scheme.background)
            .isEqualTo(Color.Black)
        assertWithMessage("AMOLED surface must be #000000")
            .that(scheme.surface)
            .isEqualTo(Color.Black)
        assertWithMessage("AMOLED surfaceContainerLowest must be #000000")
            .that(scheme.surfaceContainerLowest)
            .isEqualTo(Color.Black)
    }
}
