package com.vedic.app.feature.researchbrowser.integration

import android.content.Context
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import app.eddy.browser.ui.theme.LocalVedicEddyThemeOverride
import app.eddy.browser.ui.theme.VedicEddyThemeOverride
import com.vedic.app.core.designsystem.LocalVedicThemeConfig
import com.vedic.app.core.designsystem.VedicPalettes
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.model.UserThemeConfig

/**
 * Pure-Kotlin snapshot of how Vedic's centralized Appearance settings map into Eddy Browser.
 *
 * Design Engine (`Vedic Silk`, `Aether Prism`, `Himalayan Mist`) is intentionally ignored here:
 * Eddy always renders in its original Material 3 Expressive visual system.
 */
@Immutable
data class ResolvedEddyAppearance(
    val colorScheme: ColorScheme,
    val isDark: Boolean,
    val isAmoled: Boolean,
    val reducedMotionFromVedic: Boolean,
)

object EddyAppearanceAdapter {

    /**
     * Resolves Vedic's centralized [UserThemeConfig] into an [EddyTheme]-compatible color scheme.
     * Supports all Vedic palettes (11 curated presets, Material You Dynamic Color on Android 12+,
     * and Custom Accent seed), Light / Dark / Follow System, and independent AMOLED Dark.
     */
    fun resolve(
        context: Context,
        themeConfig: UserThemeConfig,
        systemDark: Boolean,
        sdkInt: Int = Build.VERSION.SDK_INT,
    ): ResolvedEddyAppearance {
        val isDark = themeConfig.isDarkEffective(systemDark)
        val isAmoled = themeConfig.isAmoledEffective(systemDark)
        val scheme = VedicPalettes.resolveColorScheme(
            context = context,
            preset = themeConfig.themePreset,
            appearanceMode = themeConfig.appearanceMode,
            systemDark = systemDark,
            customSeedArgb = themeConfig.customSeedArgb,
            amoledDarkEnabled = themeConfig.amoledDarkEnabled,
            sdkInt = sdkInt,
        )
        return ResolvedEddyAppearance(
            colorScheme = scheme,
            isDark = isDark,
            isAmoled = isAmoled,
            reducedMotionFromVedic = themeConfig.animationIntensity == AnimationIntensity.REDUCED,
        )
    }

    /**
     * Pure-Kotlin resolution without requiring an Android [Context] (used for deterministic JVM tests).
     * Note: for [com.vedic.app.core.model.ThemePreset.MATERIAL_YOU], falls back to Vedic's deterministic
     * fallback preset when no runtime Context is available.
     */
    fun resolveDeterministic(
        themeConfig: UserThemeConfig,
        systemDark: Boolean,
    ): ResolvedEddyAppearance {
        val isDark = themeConfig.isDarkEffective(systemDark)
        val isAmoled = themeConfig.isAmoledEffective(systemDark)
        val scheme = VedicPalettes.schemeForPreset(
            preset = themeConfig.themePreset,
            isDark = isDark,
            customSeedArgb = themeConfig.customSeedArgb,
            isAmoled = isAmoled,
        )
        return ResolvedEddyAppearance(
            colorScheme = scheme,
            isDark = isDark,
            isAmoled = isAmoled,
            reducedMotionFromVedic = themeConfig.animationIntensity == AnimationIntensity.REDUCED,
        )
    }
}

/**
 * Provides Vedic's live centralized Appearance settings to all nested Eddy composables
 * without altering Eddy's Material 3 Expressive typography, shapes, motion, or WebView state.
 */
@Composable
fun ProvideVedicEddyAppearance(
    themeConfig: UserThemeConfig = LocalVedicThemeConfig.current,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val resolved = remember(
        context,
        themeConfig.appearanceMode,
        themeConfig.amoledDarkEnabled,
        themeConfig.themePreset,
        themeConfig.customSeedArgb,
        themeConfig.animationIntensity,
        systemDark,
    ) {
        EddyAppearanceAdapter.resolve(
            context = context,
            themeConfig = themeConfig,
            systemDark = systemDark,
        )
    }
    val override = remember(resolved) {
        VedicEddyThemeOverride(
            colorScheme = resolved.colorScheme,
            isDark = resolved.isDark,
            isAmoled = resolved.isAmoled,
            reducedMotionFromHost = resolved.reducedMotionFromVedic,
        )
    }
    CompositionLocalProvider(
        LocalVedicEddyThemeOverride provides override,
        content = content,
    )
}
