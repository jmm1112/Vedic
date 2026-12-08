package com.vedic.app.core.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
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
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.UserThemeConfig
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState

val LocalVedicThemeConfig = staticCompositionLocalOf { UserThemeConfig() }

val LocalVedicEffectiveDesignStyle = staticCompositionLocalOf { DesignStyle.LIQUID_GLASS }

/** Backdrop recording ONLY the ambient background layer (safe for cards in content layer). */
val LocalVedicAmbientBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/** Backdrop recording scrollable screen content ONLY for sibling overlay navigation bars/chrome. */
val LocalVedicLayerBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

/** Haze source for ambient background canvas ONLY (safe for cards in content layer). */
val LocalVedicAmbientHazeState = staticCompositionLocalOf<HazeState?> { null }

/** Haze source for scrollable screen content ONLY for sibling overlay navigation bars/chrome. */
val LocalVedicHazeState = staticCompositionLocalOf<HazeState?> { null }

val LocalVedicFloatingNavBottomPadding = staticCompositionLocalOf { 0.dp }

/** True only when a non-scrolling docked Classic navigation bar already consumes the bottom system inset. */
val LocalVedicNavBarIsDocked = staticCompositionLocalOf { false }

/**
 * Resolves the effective rendering mode after applying device hardware capabilities
 * and user accessibility preferences (`reduceTransparency`).
 */
fun resolveEffectiveDesignStyle(
    requested: DesignStyle,
    reduceTransparency: Boolean,
    sdkInt: Int = Build.VERSION.SDK_INT,
): DesignStyle = resolveEffectiveDesignStyle(
    requested = requested,
    reduceTransparency = reduceTransparency,
    capabilities = VedicRenderCapabilities(sdkInt = sdkInt),
)

fun resolveEffectiveDesignStyle(
    requested: DesignStyle,
    reduceTransparency: Boolean,
    capabilities: VedicRenderCapabilities,
): DesignStyle {
    if (reduceTransparency) return DesignStyle.MATERIAL_EXPRESSIVE
    return when (requested) {
        DesignStyle.MATERIAL_EXPRESSIVE -> DesignStyle.MATERIAL_EXPRESSIVE
        DesignStyle.LIQUID_GLASS -> when {
            capabilities.supportsLiquidGlass -> DesignStyle.LIQUID_GLASS
            capabilities.supportsFrostedGlass -> DesignStyle.FROSTED_GLASS
            else -> DesignStyle.MATERIAL_EXPRESSIVE
        }
        DesignStyle.FROSTED_GLASS -> when {
            capabilities.supportsFrostedGlass -> DesignStyle.FROSTED_GLASS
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
    val capabilities = rememberVedicRenderCapabilities()
    val isDark = themeConfig.isDarkEffective(systemDark)
    val isAmoled = themeConfig.isAmoledEffective(systemDark)
    val colorScheme = VedicPalettes.resolveColorScheme(
        context = context,
        preset = themeConfig.themePreset,
        appearanceMode = themeConfig.appearanceMode,
        systemDark = systemDark,
        customSeedArgb = themeConfig.customSeedArgb,
        amoledDarkEnabled = themeConfig.amoledDarkEnabled,
    )
    val motionScheme = when (themeConfig.animationIntensity) {
        AnimationIntensity.FULL -> MotionScheme.expressive()
        AnimationIntensity.SUBTLE, AnimationIntensity.REDUCED -> MotionScheme.standard()
    }
    val effectiveStyle = resolveEffectiveDesignStyle(
        requested = themeConfig.designStyle,
        reduceTransparency = themeConfig.reduceTransparency,
        capabilities = capabilities,
    )
    val glassPalette = VedicPalettes.resolveGlassPalette(
        effectiveStyle = effectiveStyle,
        colorScheme = colorScheme,
        isDark = isDark,
        isAmoled = isAmoled,
    )
    val ambientBackdrop = rememberLayerBackdrop()
    val chromeBackdrop = rememberLayerBackdrop()
    val ambientHazeState = rememberHazeState()
    val chromeHazeState = rememberHazeState()

    CompositionLocalProvider(
        LocalVedicThemeConfig provides themeConfig,
        LocalVedicEffectiveDesignStyle provides effectiveStyle,
        LocalVedicRenderCapabilities provides capabilities,
        LocalVedicGlassPalette provides glassPalette,
        LocalVedicAmbientBackdrop provides ambientBackdrop,
        LocalVedicLayerBackdrop provides chromeBackdrop,
        LocalVedicAmbientHazeState provides ambientHazeState,
        LocalVedicHazeState provides chromeHazeState,
    ) {
        MaterialExpressiveTheme(
            colorScheme = colorScheme,
            motionScheme = motionScheme,
            shapes = VedicShapes,
            typography = VedicTypography,
        ) {
            CompositionLocalProvider(LocalContentColor provides colorScheme.onBackground) {
                content()
            }
        }
    }
}
