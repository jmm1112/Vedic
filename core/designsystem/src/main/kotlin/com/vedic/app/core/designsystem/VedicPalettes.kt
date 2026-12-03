package com.vedic.app.core.designsystem

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.expressiveLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.ThemePreset

object VedicPalettes {

    fun resolveColorScheme(
        context: Context,
        preset: ThemePreset,
        appearanceMode: AppearanceMode,
        systemDark: Boolean,
        customSeedArgb: Long,
    ): ColorScheme {
        val isDark = when (appearanceMode) {
            AppearanceMode.FOLLOW_SYSTEM -> systemDark
            AppearanceMode.LIGHT -> false
            AppearanceMode.DARK, AppearanceMode.AMOLED_BLACK -> true
        }
        val isAmoled = appearanceMode == AppearanceMode.AMOLED_BLACK

        val baseScheme = when (preset) {
            ThemePreset.MATERIAL_YOU -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                } else {
                    schemeFromSeed(Color(ThemePreset.SAFFRON.seedHex), isDark)
                }
            }
            ThemePreset.SAFFRON -> if (isDark) SaffronDark else SaffronLight
            ThemePreset.MONOCHROME -> if (isDark) MonochromeDark else MonochromeLight
            ThemePreset.CUSTOM -> schemeFromSeed(Color(customSeedArgb), isDark)
            else -> schemeFromSeed(Color(preset.seedHex), isDark)
        }

        return if (isAmoled) {
            baseScheme.copy(
                background = Color.Black,
                surface = Color.Black,
                surfaceDim = Color.Black,
                surfaceContainerLowest = Color.Black,
                surfaceContainerLow = Color(0xFF0A0A0D),
                surfaceContainer = Color(0xFF121216),
                surfaceContainerHigh = Color(0xFF1A1A20),
                surfaceContainerHighest = Color(0xFF22222A),
                surfaceBright = Color(0xFF282830),
                outlineVariant = Color(0xFF2C2C34),
            )
        } else {
            baseScheme
        }
    }

    private fun schemeFromSeed(seed: Color, isDark: Boolean): ColorScheme {
        val secondarySeed = lerp(seed, Color(0xFF6B5B45), 0.45f)
        val tertiarySeed = lerp(seed, Color(0xFF2E6F5E), 0.55f)
        return if (isDark) {
            val primary = lerp(seed, Color.White, 0.45f)
            val onPrimary = lerp(seed, Color.Black, 0.72f)
            val primaryContainer = lerp(seed, Color.Black, 0.42f)
            val onPrimaryContainer = lerp(seed, Color.White, 0.85f)
            darkColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = lerp(secondarySeed, Color.White, 0.45f),
                onSecondary = lerp(secondarySeed, Color.Black, 0.72f),
                secondaryContainer = lerp(secondarySeed, Color.Black, 0.45f),
                onSecondaryContainer = lerp(secondarySeed, Color.White, 0.85f),
                tertiary = lerp(tertiarySeed, Color.White, 0.45f),
                onTertiary = lerp(tertiarySeed, Color.Black, 0.72f),
                tertiaryContainer = lerp(tertiarySeed, Color.Black, 0.45f),
                onTertiaryContainer = lerp(tertiarySeed, Color.White, 0.85f),
                background = Color(0xFF151311),
                onBackground = Color(0xFFEDE8E1),
                surface = Color(0xFF151311),
                onSurface = Color(0xFFEDE8E1),
                surfaceContainerLowest = Color(0xFF0F0E0C),
                surfaceContainerLow = Color(0xFF1D1A17),
                surfaceContainer = Color(0xFF231F1C),
                surfaceContainerHigh = Color(0xFF2D2824),
                surfaceContainerHighest = Color(0xFF38322D),
                outline = Color(0xFF9C8F84),
                outlineVariant = Color(0xFF4C433B),
            )
        } else {
            expressiveLightColorScheme().copy(
                primary = seed,
                onPrimary = Color.White,
                primaryContainer = lerp(seed, Color.White, 0.82f),
                onPrimaryContainer = lerp(seed, Color.Black, 0.65f),
                secondary = secondarySeed,
                onSecondary = Color.White,
                secondaryContainer = lerp(secondarySeed, Color.White, 0.84f),
                onSecondaryContainer = lerp(secondarySeed, Color.Black, 0.65f),
                tertiary = tertiarySeed,
                onTertiary = Color.White,
                tertiaryContainer = lerp(tertiarySeed, Color.White, 0.84f),
                onTertiaryContainer = lerp(tertiarySeed, Color.Black, 0.65f),
                background = Color(0xFFFBF7F0),
                onBackground = Color(0xFF1D1A16),
                surface = Color(0xFFFBF7F0),
                onSurface = Color(0xFF1D1A16),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF6EFE4),
                surfaceContainer = Color(0xFFF0E7D9),
                surfaceContainerHigh = Color(0xFFE9DECE),
                surfaceContainerHighest = Color(0xFFE1D5C3),
                outline = Color(0xFF847566),
                outlineVariant = Color(0xFFD5C6B5),
            )
        }
    }

    private val SaffronLight: ColorScheme = lightColorScheme(
        primary = Color(0xFFAC4A12),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFFBE1D1),
        onPrimaryContainer = Color(0xFF341200),
        secondary = Color(0xFF745845),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFF2E2D7),
        onSecondaryContainer = Color(0xFF2A180D),
        tertiary = Color(0xFF2A6957),
        onTertiary = Color(0xFFFFFFFF),
        tertiaryContainer = Color(0xFFD4EFE5),
        onTertiaryContainer = Color(0xFF0A2A20),
        background = Color(0xFFFBF7F0),
        onBackground = Color(0xFF1F1B16),
        surface = Color(0xFFFBF7F0),
        onSurface = Color(0xFF1F1B16),
        surfaceVariant = Color(0xFFEBE0D3),
        onSurfaceVariant = Color(0xFF4F453B),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF6EFE4),
        surfaceContainer = Color(0xFFF0E7D9),
        surfaceContainerHigh = Color(0xFFEAE0D0),
        surfaceContainerHighest = Color(0xFFE3D7C5),
        outline = Color(0xFF817467),
        outlineVariant = Color(0xFFD2C4B4),
        error = Color(0xFFB3261E),
        onError = Color(0xFFFFFFFF),
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
    )

    private val SaffronDark: ColorScheme = darkColorScheme(
        primary = Color(0xFFFFB58B),
        onPrimary = Color(0xFF562000),
        primaryContainer = Color(0xFF7A3106),
        onPrimaryContainer = Color(0xFFFFDCC8),
        secondary = Color(0xFFE2C0AA),
        onSecondary = Color(0xFF412B1D),
        secondaryContainer = Color(0xFF5A4131),
        onSecondaryContainer = Color(0xFFFFEDE1),
        tertiary = Color(0xFF9CD3BE),
        onTertiary = Color(0xFF05382B),
        tertiaryContainer = Color(0xFF1A5142),
        onTertiaryContainer = Color(0xFFBDF0DC),
        background = Color(0xFF16130F),
        onBackground = Color(0xFFECE2D8),
        surface = Color(0xFF16130F),
        onSurface = Color(0xFFECE2D8),
        surfaceVariant = Color(0xFF4D443B),
        onSurfaceVariant = Color(0xFFD0C3B7),
        surfaceContainerLowest = Color(0xFF100E0B),
        surfaceContainerLow = Color(0xFF1E1A15),
        surfaceContainer = Color(0xFF231F19),
        surfaceContainerHigh = Color(0xFF2E2923),
        surfaceContainerHighest = Color(0xFF39332C),
        outline = Color(0xFF998C80),
        outlineVariant = Color(0xFF4D443B),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFF9DEDC),
    )

    private val MonochromeLight: ColorScheme = lightColorScheme(
        primary = Color(0xFF1F1F1F),
        onPrimary = Color(0xFFFFFFFF),
        primaryContainer = Color(0xFFE4E4E4),
        onPrimaryContainer = Color(0xFF141414),
        secondary = Color(0xFF525252),
        onSecondary = Color(0xFFFFFFFF),
        secondaryContainer = Color(0xFFEAEAEA),
        onSecondaryContainer = Color(0xFF1A1A1A),
        background = Color(0xFFFAFAFA),
        onBackground = Color(0xFF141414),
        surface = Color(0xFFFAFAFA),
        onSurface = Color(0xFF141414),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF4F4F4),
        surfaceContainer = Color(0xFFEEEEEE),
        surfaceContainerHigh = Color(0xFFE6E6E6),
        surfaceContainerHighest = Color(0xFFDFDFDF),
    )

    private val MonochromeDark: ColorScheme = darkColorScheme(
        primary = Color(0xFFE5E5E5),
        onPrimary = Color(0xFF171717),
        primaryContainer = Color(0xFF333333),
        onPrimaryContainer = Color(0xFFF5F5F5),
        secondary = Color(0xFFBDBDBD),
        onSecondary = Color(0xFF1F1F1F),
        secondaryContainer = Color(0xFF2B2B2B),
        onSecondaryContainer = Color(0xFFE0E0E0),
        background = Color(0xFF121212),
        onBackground = Color(0xFFEDEDED),
        surface = Color(0xFF121212),
        onSurface = Color(0xFFEDEDED),
        surfaceContainerLowest = Color(0xFF0A0A0A),
        surfaceContainerLow = Color(0xFF1A1A1A),
        surfaceContainer = Color(0xFF202020),
        surfaceContainerHigh = Color(0xFF2A2A2A),
        surfaceContainerHighest = Color(0xFF343434),
    )
}
