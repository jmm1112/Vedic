package app.eddy.browser.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import app.eddy.browser.data.models.MotionPref
import app.eddy.browser.data.models.Settings
import app.eddy.browser.data.models.ThemeMode
import app.eddy.browser.ui.animation.rememberSystemReducedMotion

val EddyShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

/** True when animations should snap instead of spring (system setting or in-app preference). */
val LocalReducedMotion = staticCompositionLocalOf { false }
val LocalHapticsEnabled = staticCompositionLocalOf { true }

/**
 * Live appearance override injected by Vedic's centralized Appearance settings
 * (`EddyAppearanceAdapter`). Keeps Eddy's original M3E shapes, typography, and motion
 * intact while following Vedic's Light/Dark/System, AMOLED Dark, and 13 colour palettes.
 */
@Immutable
data class VedicEddyThemeOverride(
    val colorScheme: ColorScheme,
    val isDark: Boolean,
    val isAmoled: Boolean,
    val reducedMotionFromHost: Boolean = false,
)

val LocalVedicEddyThemeOverride = staticCompositionLocalOf<VedicEddyThemeOverride?> { null }

/**
 * Optional host callback for FLAG_SECURE coordination (incognito / passwords) so Eddy
 * never accidentally clears Vedic's global screen-capture protection.
 */
val LocalEddySecureScreenCallback = staticCompositionLocalOf<((Boolean) -> Unit)?> { null }

/**
 * Optional dynamic brand logo composable supplied by Vedic (e.g., VedicDynamicAppLogo)
 * rendered above the "Vedic Browser" wordmark on the Start Page and updated live whenever
 * the user changes their App Icon in Vedic Settings.
 */
val LocalEddyBrandLogo = staticCompositionLocalOf<(@Composable () -> Unit)?> { null }

/**
 * Extra bottom clearance requested by Vedic's floating navigation bar when visible inside
 * the Browser tab, so Eddy's bottom toolbar, snackbars, and tab switcher sit cleanly above it.
 */
val LocalEddyHostBottomPadding = staticCompositionLocalOf { 0.dp }

/**
 * True when Vedic's docked Classic navigation bar sits directly below the browser root
 * and already consumes system navigation bar insets.
 */
val LocalEddyHostNavBarDocked = staticCompositionLocalOf { false }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun EddyTheme(settings: Settings, incognito: Boolean = false, content: @Composable () -> Unit) {
    val hostOverride = LocalVedicEddyThemeOverride.current
    val dark = when {
        incognito -> true
        hostOverride != null -> hostOverride.isDark
        else -> when (settings.themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }
    }
    val context = LocalContext.current
    val amoled = if (hostOverride != null) hostOverride.isAmoled else (settings.amoled && dark)
    val scheme = when {
        incognito -> paletteScheme(Palette.SLATE, dark = true, amoled = hostOverride?.isAmoled ?: settings.amoled)
        hostOverride != null -> hostOverride.colorScheme
        settings.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val s = if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            if (amoled) s.toAmoled() else s
        }
        else -> paletteScheme(Palette.of(settings.palette), dark, amoled)
    }
    val reduced = settings.motion == MotionPref.REDUCED ||
        hostOverride?.reducedMotionFromHost == true ||
        rememberSystemReducedMotion()
    CompositionLocalProvider(
        LocalReducedMotion provides reduced,
        LocalHapticsEnabled provides settings.hapticsEnabled,
    ) {
        MaterialExpressiveTheme(
            colorScheme = scheme,
            motionScheme = MotionScheme.expressive(),
            shapes = EddyShapes,
            typography = EddyTypography,
            content = content,
        )
    }
}
