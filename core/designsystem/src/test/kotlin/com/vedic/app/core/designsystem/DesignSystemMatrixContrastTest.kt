package com.vedic.app.core.designsystem

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.NavigationBarStyle
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserThemeConfig
import org.junit.Test

class DesignSystemMatrixContrastTest {

    @Test
    fun all432ThemeCombinationsSatisfyContrastAndAmoledPureBlackRules() {
        var testedCombinations = 0

        DesignStyle.entries.forEach { engine ->
            NavigationBarStyle.entries.forEach { navStyle ->
                AppearanceMode.entries.forEach { mode ->
                    listOf(false, true).forEach { amoledEnabled ->
                        ThemePreset.entries.forEach { preset ->
                            val systemDarkOptions = if (mode == AppearanceMode.FOLLOW_SYSTEM) {
                                listOf(false, true)
                            } else {
                                listOf(false)
                            }
                            systemDarkOptions.forEach { sysDark ->
                                val config = UserThemeConfig(
                                    designStyle = engine,
                                    navigationBarStyle = navStyle,
                                    appearanceMode = mode,
                                    amoledDarkEnabled = amoledEnabled,
                                    themePreset = preset,
                                )
                                val isDark = config.isDarkEffective(sysDark)
                                val isAmoled = config.isAmoledEffective(sysDark)
                                val scheme = VedicPalettes.schemeForPreset(
                                    preset = preset,
                                    isDark = isDark,
                                    customSeedArgb = config.customSeedArgb,
                                    isAmoled = isAmoled,
                                )
                                val glass = VedicPalettes.resolveGlassPalette(
                                    effectiveStyle = engine,
                                    colorScheme = scheme,
                                    isDark = isDark,
                                    isAmoled = isAmoled,
                                )

                                val effectiveBg = if (isAmoled) {
                                    androidx.compose.ui.graphics.Color.Black
                                } else {
                                    scheme.background
                                }
                                if (isAmoled) {
                                    assertThat(scheme.background).isEqualTo(androidx.compose.ui.graphics.Color.Black)
                                    assertThat(scheme.surface).isEqualTo(androidx.compose.ui.graphics.Color.Black)
                                    assertThat(scheme.surfaceContainerLowest).isEqualTo(androidx.compose.ui.graphics.Color.Black)
                                }

                                val compositedCardBg = VedicPalettes.compositeOver(glass.cardContainer, effectiveBg)
                                val cardTextContrast = VedicPalettes.contrastRatio(glass.cardContent, compositedCardBg)
                                val cardSubContrast = VedicPalettes.contrastRatio(glass.cardSecondaryContent, compositedCardBg)
                                assertThat(cardTextContrast).isAtLeast(4.5)
                                assertThat(cardSubContrast).isAtLeast(4.5)

                                val compositedNavBg = VedicPalettes.compositeOver(glass.navContainer, effectiveBg)
                                val navContrast = VedicPalettes.contrastRatio(glass.navContent, compositedNavBg)
                                val compositedIndicator = VedicPalettes.compositeOver(glass.navIndicator, compositedNavBg)
                                val navSelectedContrast = VedicPalettes.contrastRatio(glass.navSelectedContent, compositedIndicator)
                                assertThat(navContrast).isAtLeast(4.5)
                                assertThat(navSelectedContrast).isAtLeast(4.5)
                            }
                            testedCombinations += 1
                        }
                    }
                }
            }
        }

        // 3 engines * 2 nav styles * 3 appearance modes * 2 AMOLED states * 12 palettes = 432 base combinations
        assertThat(testedCombinations).isEqualTo(432)
    }

    @Test
    fun hardwareAndLowRamCapabilitiesDriveHonestDesignEngineFallbacks() {
        val noHwAccel = VedicRenderCapabilities(
            sdkInt = 35,
            isHardwareAccelerated = false,
            isLowRamDevice = false,
            supportsRuntimeShader = false,
            supportsRenderEffect = false,
        )
        assertThat(resolveEffectiveDesignStyle(DesignStyle.LIQUID_GLASS, false, noHwAccel))
            .isEqualTo(DesignStyle.MATERIAL_EXPRESSIVE)
        assertThat(resolveEffectiveDesignStyle(DesignStyle.FROSTED_GLASS, false, noHwAccel))
            .isEqualTo(DesignStyle.MATERIAL_EXPRESSIVE)

        val lowRamApi35 = VedicRenderCapabilities(
            sdkInt = 35,
            isHardwareAccelerated = true,
            isLowRamDevice = true,
            supportsRuntimeShader = true,
            supportsRenderEffect = true,
        )
        assertThat(resolveEffectiveDesignStyle(DesignStyle.LIQUID_GLASS, false, lowRamApi35))
            .isEqualTo(DesignStyle.FROSTED_GLASS)

        val capableApi35 = VedicRenderCapabilities(sdkInt = 35)
        assertThat(resolveEffectiveDesignStyle(DesignStyle.LIQUID_GLASS, reduceTransparency = true, capabilities = capableApi35))
            .isEqualTo(DesignStyle.MATERIAL_EXPRESSIVE)
        assertThat(resolveEffectiveDesignStyle(DesignStyle.LIQUID_GLASS, reduceTransparency = false, capabilities = capableApi35))
            .isEqualTo(DesignStyle.LIQUID_GLASS)
    }
}
