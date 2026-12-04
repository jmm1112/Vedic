package com.vedic.app.core.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.UserThemeConfig
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState

val LocalVedicThemeConfig = staticCompositionLocalOf { UserThemeConfig() }

val LocalVedicEffectiveDesignStyle = staticCompositionLocalOf { DesignStyle.MATERIAL_EXPRESSIVE }

val LocalVedicLayerBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

val LocalVedicHazeState = staticCompositionLocalOf<HazeState?> { null }

val LocalVedicFloatingNavBottomPadding = staticCompositionLocalOf { 0.dp }

/**
 * Resolves the effective rendering mode after applying device hardware capabilities
 * and user accessibility preferences (`reduceTransparency`).
 */
fun resolveEffectiveDesignStyle(
    requested: DesignStyle,
    reduceTransparency: Boolean,
    sdkInt: Int = Build.VERSION.SDK_INT,
): DesignStyle {
    if (reduceTransparency) return DesignStyle.MATERIAL_EXPRESSIVE
    return when (requested) {
        DesignStyle.MATERIAL_EXPRESSIVE -> DesignStyle.MATERIAL_EXPRESSIVE
        DesignStyle.LIQUID_GLASS -> when {
            sdkInt >= Build.VERSION_CODES.TIRAMISU -> DesignStyle.LIQUID_GLASS
            sdkInt >= Build.VERSION_CODES.S -> DesignStyle.FROSTED_GLASS
            else -> DesignStyle.MATERIAL_EXPRESSIVE
        }
        DesignStyle.FROSTED_GLASS -> when {
            sdkInt >= Build.VERSION_CODES.S -> DesignStyle.FROSTED_GLASS
            else -> DesignStyle.MATERIAL_EXPRESSIVE
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VedicTheme(
    themeConfig: UserThemeConfig = UserThemeConfig(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val systemDark = isSystemInDarkTheme()
    val colorScheme = VedicPalettes.resolveColorScheme(
        context = context,
        preset = themeConfig.themePreset,
        appearanceMode = themeConfig.appearanceMode,
        systemDark = systemDark,
        customSeedArgb = themeConfig.customSeedArgb,
    )
    val motionScheme = when (themeConfig.animationIntensity) {
        AnimationIntensity.FULL -> MotionScheme.expressive()
        AnimationIntensity.SUBTLE, AnimationIntensity.REDUCED -> MotionScheme.standard()
    }
    val effectiveStyle = resolveEffectiveDesignStyle(
        requested = themeConfig.designStyle,
        reduceTransparency = themeConfig.reduceTransparency,
    )
    val layerBackdrop = rememberLayerBackdrop()
    val hazeState = rememberHazeState()

    CompositionLocalProvider(
        LocalVedicThemeConfig provides themeConfig,
        LocalVedicEffectiveDesignStyle provides effectiveStyle,
        LocalVedicLayerBackdrop provides layerBackdrop,
        LocalVedicHazeState provides hazeState,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionScheme,
            shapes = VedicShapes,
            typography = VedicTypography,
            content = content,
        )
    }
}

fun UserThemeConfig.isDarkEffective(systemDark: Boolean): Boolean = when (appearanceMode) {
    AppearanceMode.FOLLOW_SYSTEM -> systemDark
    AppearanceMode.LIGHT -> false
    AppearanceMode.DARK, AppearanceMode.AMOLED_BLACK -> true
}
