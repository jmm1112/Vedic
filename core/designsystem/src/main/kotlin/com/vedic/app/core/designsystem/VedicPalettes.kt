package com.vedic.app.core.designsystem

import android.content.Context
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.ThemePreset
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

object VedicPalettes {

    private data class PaletteProfile(
        val primarySeed: Color,
        val secondarySeed: Color,
        val tertiarySeed: Color,
        val neutralTint: Color,
        val chromaScale: Float = 1f,
    )

    private val profiles: Map<ThemePreset, PaletteProfile> = mapOf(
        ThemePreset.SAFFRON to PaletteProfile(
            primarySeed = Color(0xFFC85A17),
            secondarySeed = Color(0xFF7B573C),
            tertiarySeed = Color(0xFF286958),
            neutralTint = Color(0xFF9C7A5B),
        ),
        ThemePreset.SACRED_GOLD to PaletteProfile(
            primarySeed = Color(0xFF9E6B08),
            secondarySeed = Color(0xFF6F5C39),
            tertiarySeed = Color(0xFF3E6856),
            neutralTint = Color(0xFF9C895D),
        ),
        ThemePreset.MAROON to PaletteProfile(
            primarySeed = Color(0xFF7B1E2B),
            secondarySeed = Color(0xFF78565A),
            tertiarySeed = Color(0xFF7A592F),
            neutralTint = Color(0xFF8C666B),
        ),
        ThemePreset.LOTUS_PINK to PaletteProfile(
            primarySeed = Color(0xFFAD3168),
            secondarySeed = Color(0xFF765665),
            tertiarySeed = Color(0xFF6B5C3E),
            neutralTint = Color(0xFF936D7E),
        ),
        ThemePreset.EMERALD_GREEN to PaletteProfile(
            primarySeed = Color(0xFF1B6B4F),
            secondarySeed = Color(0xFF4B665A),
            tertiarySeed = Color(0xFF3A627A),
            neutralTint = Color(0xFF5D7F70),
        ),
        ThemePreset.KRISHNA_BLUE to PaletteProfile(
            primarySeed = Color(0xFF1D5C96),
            secondarySeed = Color(0xFF4F6074),
            tertiarySeed = Color(0xFF6B577B),
            neutralTint = Color(0xFF60748B),
        ),
        ThemePreset.HIMALAYAN_WHITE to PaletteProfile(
            primarySeed = Color(0xFF475569),
            secondarySeed = Color(0xFF5A6577),
            tertiarySeed = Color(0xFF3F6575),
            neutralTint = Color(0xFF78869B),
            chromaScale = 0.55f,
        ),
        ThemePreset.SANDALWOOD to PaletteProfile(
            primarySeed = Color(0xFF8A5A36),
            secondarySeed = Color(0xFF735A46),
            tertiarySeed = Color(0xFF4A6852),
            neutralTint = Color(0xFF94775E),
        ),
        ThemePreset.ROYAL_INDIGO to PaletteProfile(
            primarySeed = Color(0xFF3F3D8F),
            secondarySeed = Color(0xFF5A5878),
            tertiarySeed = Color(0xFF784E70),
            neutralTint = Color(0xFF66648D),
        ),
        ThemePreset.MONOCHROME to PaletteProfile(
            primarySeed = Color(0xFF262626),
            secondarySeed = Color(0xFF525252),
            tertiarySeed = Color(0xFF404040),
            neutralTint = Color(0xFF737373),
            chromaScale = 0f,
        ),
    )

    fun resolveColorScheme(
        context: Context,
        preset: ThemePreset,
        appearanceMode: AppearanceMode,
        systemDark: Boolean,
        customSeedArgb: Long,
        amoledDarkEnabled: Boolean = false,
        sdkInt: Int = Build.VERSION.SDK_INT,
    ): ColorScheme {
        val isDark = when (appearanceMode) {
            AppearanceMode.FOLLOW_SYSTEM -> systemDark
            AppearanceMode.LIGHT -> false
            AppearanceMode.DARK -> true
        }
        val isAmoled = isDark && amoledDarkEnabled

        val baseScheme = when (preset) {
            ThemePreset.MATERIAL_YOU -> {
                if (sdkInt >= Build.VERSION_CODES.S) {
                    if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
                } else {
                    schemeForPreset(ThemePreset.SAFFRON, isDark, customSeedArgb)
                }
            }
            else -> schemeForPreset(preset, isDark, customSeedArgb)
        }

        return if (isAmoled) {
            applyAmoledOverlay(baseScheme)
        } else {
            baseScheme
        }
    }

    /**
     * Pure-Kotlin theme resolution suitable for deterministic screenshot rendering
     * and JVM contrast audits across all presets, dark/light, and AMOLED modes.
     */
    fun schemeForPreset(
        preset: ThemePreset,
        isDark: Boolean,
        customSeedArgb: Long = preset.seedHex,
        isAmoled: Boolean = false,
    ): ColorScheme {
        val profile = when (preset) {
            ThemePreset.CUSTOM -> deriveCustomProfile(Color(customSeedArgb.toInt()))
            ThemePreset.MATERIAL_YOU -> profiles.getValue(ThemePreset.SAFFRON)
            else -> profiles[preset] ?: profiles.getValue(ThemePreset.SAFFRON)
        }
        val scheme = buildAccessibleScheme(profile = profile, isDark = isDark)
        return if (isAmoled) applyAmoledOverlay(scheme) else scheme
    }

    private fun deriveCustomProfile(seed: Color): PaletteProfile {
        val (h, s, _) = rgbToHsl(seed)
        val dampedSat = s.coerceIn(0.18f, 0.85f)
        return PaletteProfile(
            primarySeed = hslToColor(h, max(s, 0.25f), 0.44f),
            secondarySeed = hslToColor((h + 28f) % 360f, dampedSat * 0.65f, 0.44f),
            tertiarySeed = hslToColor((h + 150f) % 360f, dampedSat * 0.7f, 0.42f),
            neutralTint = hslToColor(h, min(dampedSat, 0.28f), 0.55f),
            chromaScale = if (s < 0.08f) 0f else 1f,
        )
    }

    private fun applyAmoledOverlay(base: ColorScheme): ColorScheme {
        val pureBlack = Color.Black
        val onSurface = ensureContrastOn(pureBlack, base.onSurface, preferDark = false, minRatio = 10.0)
        val onVariant = ensureContrastOn(
            Color(0xFF1A1A20),
            base.onSurfaceVariant,
            preferDark = false,
            minRatio = 5.0,
        )
        return base.copy(
            background = pureBlack,
            onBackground = onSurface,
            surface = pureBlack,
            onSurface = onSurface,
            onSurfaceVariant = onVariant,
            surfaceDim = pureBlack,
            surfaceContainerLowest = pureBlack,
            surfaceContainerLow = Color(0xFF0A0A0D),
            surfaceContainer = Color(0xFF121216),
            surfaceContainerHigh = Color(0xFF1A1A20),
            surfaceContainerHighest = Color(0xFF23232B),
            surfaceBright = Color(0xFF292932),
            outlineVariant = Color(0xFF2E2E37),
        )
    }

    private fun buildAccessibleScheme(profile: PaletteProfile, isDark: Boolean): ColorScheme {
        val neutralWeight = 0.08f * profile.chromaScale
        val (neutralH, neutralS, _) = rgbToHsl(profile.neutralTint)

        if (!isDark) {
            val background = lerp(Color(0xFFFCFAF7), hslToColor(neutralH, neutralS, 0.96f), neutralWeight * 2.2f)
            val surface = background
            val surfaceLowest = Color.White
            val surfaceLow = lerp(Color(0xFFF6F2EC), hslToColor(neutralH, neutralS, 0.93f), neutralWeight * 2.4f)
            val surfaceContainer = lerp(Color(0xFFEFE9E0), hslToColor(neutralH, neutralS, 0.89f), neutralWeight * 2.6f)
            val surfaceHigh = lerp(Color(0xFFE8E0D4), hslToColor(neutralH, neutralS, 0.85f), neutralWeight * 2.8f)
            val surfaceHighest = lerp(Color(0xFFE0D7C8), hslToColor(neutralH, neutralS, 0.81f), neutralWeight * 3.0f)
            val surfaceVariant = lerp(Color(0xFFE5DDD2), hslToColor(neutralH, neutralS, 0.84f), neutralWeight * 2.8f)

            val onSurface = ensureContrastOn(surfaceHighest, Color(0xFF1B1917), preferDark = true, minRatio = 7.0)
            val onSurfaceVariant = ensureContrastOn(surfaceHighest, Color(0xFF47423B), preferDark = true, minRatio = 4.8)

            val primary = tuneLightAccent(profile.primarySeed, surfaceContainer, minBgRatio = 3.2)
            val onPrimary = bestOnColor(primary, minRatio = 4.8)
            val primaryContainer = hslTint(profile.primarySeed, lightness = 0.90f, maxSat = if (profile.chromaScale == 0f) 0f else 0.55f)
            val onPrimaryContainer = ensureContrastOn(primaryContainer, hslTint(profile.primarySeed, lightness = 0.16f), preferDark = true, minRatio = 6.0)

            val secondary = tuneLightAccent(profile.secondarySeed, surfaceContainer, minBgRatio = 3.0)
            val onSecondary = bestOnColor(secondary, minRatio = 4.8)
            val secondaryContainer = hslTint(profile.secondarySeed, lightness = 0.91f, maxSat = if (profile.chromaScale == 0f) 0f else 0.40f)
            val onSecondaryContainer = ensureContrastOn(secondaryContainer, hslTint(profile.secondarySeed, lightness = 0.17f), preferDark = true, minRatio = 6.0)

            val tertiary = tuneLightAccent(profile.tertiarySeed, surfaceContainer, minBgRatio = 3.0)
            val onTertiary = bestOnColor(tertiary, minRatio = 4.8)
            val tertiaryContainer = hslTint(profile.tertiarySeed, lightness = 0.90f, maxSat = if (profile.chromaScale == 0f) 0f else 0.45f)
            val onTertiaryContainer = ensureContrastOn(tertiaryContainer, hslTint(profile.tertiarySeed, lightness = 0.16f), preferDark = true, minRatio = 6.0)

            val error = Color(0xFFB3261E)
            val onError = Color.White
            val errorContainer = Color(0xFFF9DEDC)
            val onErrorContainer = Color(0xFF410E0B)

            return lightColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = onSecondary,
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = onSecondaryContainer,
                tertiary = tertiary,
                onTertiary = onTertiary,
                tertiaryContainer = tertiaryContainer,
                onTertiaryContainer = onTertiaryContainer,
                background = background,
                onBackground = onSurface,
                surface = surface,
                onSurface = onSurface,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = onSurfaceVariant,
                surfaceContainerLowest = surfaceLowest,
                surfaceContainerLow = surfaceLow,
                surfaceContainer = surfaceContainer,
                surfaceContainerHigh = surfaceHigh,
                surfaceContainerHighest = surfaceHighest,
                outline = ensureContrastOn(surfaceContainer, Color(0xFF776F66), preferDark = true, minRatio = 3.2),
                outlineVariant = lerp(Color(0xFFD0C7BC), hslToColor(neutralH, neutralS, 0.78f), neutralWeight * 2f),
                error = error,
                onError = onError,
                errorContainer = errorContainer,
                onErrorContainer = onErrorContainer,
            )
        } else {
            val background = lerp(Color(0xFF131210), hslToColor(neutralH, neutralS, 0.08f), neutralWeight * 2.5f)
            val surface = background
            val surfaceLowest = lerp(Color(0xFF0C0B0A), hslToColor(neutralH, neutralS, 0.05f), neutralWeight * 2.2f)
            val surfaceLow = lerp(Color(0xFF1A1815), hslToColor(neutralH, neutralS, 0.11f), neutralWeight * 2.6f)
            val surfaceContainer = lerp(Color(0xFF211E1A), hslToColor(neutralH, neutralS, 0.14f), neutralWeight * 2.8f)
            val surfaceHigh = lerp(Color(0xFF2B2722), hslToColor(neutralH, neutralS, 0.18f), neutralWeight * 3.0f)
            val surfaceHighest = lerp(Color(0xFF35302B), hslToColor(neutralH, neutralS, 0.22f), neutralWeight * 3.0f)
            val surfaceVariant = surfaceHigh

            val onSurface = ensureContrastOn(surfaceHighest, Color(0xFFEFECE8), preferDark = false, minRatio = 7.0)
            val onSurfaceVariant = ensureContrastOn(surfaceHighest, Color(0xFFCFC7BE), preferDark = false, minRatio = 4.8)

            val primary = tuneDarkAccent(profile.primarySeed, surfaceContainer, minBgRatio = 4.8)
            val onPrimary = bestOnColor(primary, minRatio = 4.8)
            val primaryContainer = hslTint(profile.primarySeed, lightness = 0.25f, maxSat = if (profile.chromaScale == 0f) 0f else 0.58f)
            val onPrimaryContainer = ensureContrastOn(primaryContainer, hslTint(profile.primarySeed, lightness = 0.92f), preferDark = false, minRatio = 6.0)

            val secondary = tuneDarkAccent(profile.secondarySeed, surfaceContainer, minBgRatio = 4.6)
            val onSecondary = bestOnColor(secondary, minRatio = 4.8)
            val secondaryContainer = hslTint(profile.secondarySeed, lightness = 0.24f, maxSat = if (profile.chromaScale == 0f) 0f else 0.42f)
            val onSecondaryContainer = ensureContrastOn(secondaryContainer, hslTint(profile.secondarySeed, lightness = 0.91f), preferDark = false, minRatio = 6.0)

            val tertiary = tuneDarkAccent(profile.tertiarySeed, surfaceContainer, minBgRatio = 4.6)
            val onTertiary = bestOnColor(tertiary, minRatio = 4.8)
            val tertiaryContainer = hslTint(profile.tertiarySeed, lightness = 0.25f, maxSat = if (profile.chromaScale == 0f) 0f else 0.45f)
            val onTertiaryContainer = ensureContrastOn(tertiaryContainer, hslTint(profile.tertiarySeed, lightness = 0.91f), preferDark = false, minRatio = 6.0)

            val error = Color(0xFFF2B8B5)
            val onError = Color(0xFF601410)
            val errorContainer = Color(0xFF8C1D18)
            val onErrorContainer = Color(0xFFF9DEDC)

            return darkColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = primaryContainer,
                onPrimaryContainer = onPrimaryContainer,
                secondary = secondary,
                onSecondary = onSecondary,
                secondaryContainer = secondaryContainer,
                onSecondaryContainer = onSecondaryContainer,
                tertiary = tertiary,
                onTertiary = onTertiary,
                tertiaryContainer = tertiaryContainer,
                onTertiaryContainer = onTertiaryContainer,
                background = background,
                onBackground = onSurface,
                surface = surface,
                onSurface = onSurface,
                surfaceVariant = surfaceVariant,
                onSurfaceVariant = onSurfaceVariant,
                surfaceContainerLowest = surfaceLowest,
                surfaceContainerLow = surfaceLow,
                surfaceContainer = surfaceContainer,
                surfaceContainerHigh = surfaceHigh,
                surfaceContainerHighest = surfaceHighest,
                outline = ensureContrastOn(surfaceContainer, Color(0xFF9E948A), preferDark = false, minRatio = 3.2),
                outlineVariant = surfaceHigh,
                error = error,
                onError = onError,
                errorContainer = errorContainer,
                onErrorContainer = onErrorContainer,
            )
        }
    }

    private fun tuneLightAccent(seed: Color, containerBg: Color, minBgRatio: Double): Color {
        val (h, s, l) = rgbToHsl(seed)
        var candidateL = l.coerceIn(0.14f, 0.44f)
        var candidate = hslToColor(h, s, candidateL)
        repeat(24) {
            val bgOk = contrastRatio(candidate, containerBg) >= minBgRatio
            val textOk = max(contrastRatio(Color.White, candidate), contrastRatio(Color(0xFF14110F), candidate)) >= 4.8
            if (bgOk && textOk) return candidate
            candidateL = (candidateL - 0.025f).coerceAtLeast(0.08f)
            candidate = hslToColor(h, s, candidateL)
        }
        return candidate
    }

    private fun tuneDarkAccent(seed: Color, containerBg: Color, minBgRatio: Double): Color {
        val (h, s, _) = rgbToHsl(seed)
        var candidateL = 0.74f
        var candidate = hslToColor(h, min(s, 0.85f), candidateL)
        repeat(20) {
            val bgOk = contrastRatio(candidate, containerBg) >= minBgRatio
            val textOk = max(contrastRatio(Color.White, candidate), contrastRatio(Color(0xFF11100E), candidate)) >= 4.8
            if (bgOk && textOk) return candidate
            candidateL = (candidateL + 0.02f).coerceAtMost(0.92f)
            candidate = hslToColor(h, min(s, 0.85f), candidateL)
        }
        return candidate
    }

    private fun bestOnColor(bg: Color, minRatio: Double): Color {
        val (h, s, _) = rgbToHsl(bg)
        val darkInk = hslToColor(h, min(s, 0.45f), 0.10f)
        val white = Color.White
        val darkContrast = contrastRatio(darkInk, bg)
        val lightContrast = contrastRatio(white, bg)
        return when {
            lightContrast >= minRatio && lightContrast >= darkContrast -> white
            darkContrast >= minRatio -> darkInk
            lightContrast >= darkContrast -> white
            else -> Color(0xFF0A0A0A)
        }
    }

    fun ensureContrastOn(
        bg: Color,
        candidate: Color,
        preferDark: Boolean,
        minRatio: Double,
    ): Color {
        if (contrastRatio(candidate, bg) >= minRatio) return candidate
        val (h, s, l) = rgbToHsl(candidate)
        var stepL = l
        repeat(40) {
            stepL = if (preferDark) (stepL - 0.03f).coerceAtLeast(0f) else (stepL + 0.03f).coerceAtMost(1f)
            val trial = hslToColor(h, s * 0.75f, stepL)
            if (contrastRatio(trial, bg) >= minRatio) return trial
        }
        return if (preferDark) Color(0xFF090909) else Color.White
    }

    private fun hslTint(seed: Color, lightness: Float, maxSat: Float = 0.75f): Color {
        val (h, s, _) = rgbToHsl(seed)
        return hslToColor(h, min(s, maxSat), lightness.coerceIn(0f, 1f))
    }

    /**
     * Blends a translucent [foreground] over an opaque [background] in sRGB space
     * so contrast checks reflect the actual effective background luminance.
     */
    fun compositeOver(foreground: Color, background: Color): Color {
        val alpha = foreground.alpha.coerceIn(0f, 1f)
        val invAlpha = 1f - alpha
        return Color(
            red = foreground.red * alpha + background.red * invAlpha,
            green = foreground.green * alpha + background.green * invAlpha,
            blue = foreground.blue * alpha + background.blue * invAlpha,
            alpha = 1f,
        )
    }

    /**
     * Resolves engine-aware surface and navigation chrome tokens with guaranteed WCAG contrast
     * against the composited effective glass background in Light, Dark, and AMOLED Dark modes.
     */
    fun resolveGlassPalette(
        effectiveStyle: DesignStyle,
        colorScheme: ColorScheme,
        isDark: Boolean,
        isAmoled: Boolean,
    ): VedicGlassSurfacePalette {
        val preferDarkInk = !isDark
        val backdrop = if (isAmoled) Color.Black else colorScheme.background
        return when (effectiveStyle) {
            DesignStyle.MATERIAL_EXPRESSIVE -> {
                val cardBg = if (isAmoled) Color(0xFF0A0A0D) else colorScheme.surfaceContainerLow
                val cardFg = ensureContrastOn(cardBg, colorScheme.onSurface, preferDark = preferDarkInk, minRatio = 7.0)
                val cardSub = ensureContrastOn(cardBg, colorScheme.onSurfaceVariant, preferDark = preferDarkInk, minRatio = 4.6)
                val navBg = if (isAmoled) Color(0xFF0D0D11) else colorScheme.surfaceContainerHigh
                val navFg = ensureContrastOn(navBg, colorScheme.onSurface, preferDark = preferDarkInk, minRatio = 7.0)
                val navUnselected = ensureContrastOn(navBg, colorScheme.onSurfaceVariant, preferDark = preferDarkInk, minRatio = 4.6)
                val indicator = colorScheme.secondaryContainer
                val selectedFg = ensureContrastOn(indicator, colorScheme.onSecondaryContainer, preferDark = !isDark && relativeLuminance(indicator) > 0.35, minRatio = 4.8)
                VedicGlassSurfacePalette(
                    cardContainer = cardBg,
                    cardContent = cardFg,
                    cardSecondaryContent = cardSub,
                    cardTopRim = colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.85f else 0.45f),
                    cardBottomRim = colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.70f else 0.30f),
                    navContainer = navBg,
                    navScrimOverlay = navBg,
                    navContent = navFg,
                    navUnselectedContent = navUnselected,
                    navIndicator = indicator,
                    navSelectedContent = selectedFg,
                    navBorderTop = colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.85f else 0.40f),
                    navBorderBottom = colorScheme.outlineVariant.copy(alpha = if (isAmoled) 0.75f else 0.25f),
                    navGlow = colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.14f),
                )
            }
            DesignStyle.FROSTED_GLASS -> {
                val cardBase = when {
                    isAmoled -> Color(0xFF0D0D11).copy(alpha = 0.88f)
                    isDark -> colorScheme.surfaceContainer.copy(alpha = 0.86f)
                    else -> colorScheme.surfaceContainerLowest.copy(alpha = 0.88f)
                }
                val effCard = compositeOver(cardBase, backdrop)
                val cardFg = ensureContrastOn(effCard, if (isDark) Color(0xFFF6F5F3) else Color(0xFF14110F), preferDark = preferDarkInk, minRatio = 7.0)
                val cardSub = ensureContrastOn(effCard, if (isDark) Color(0xFFD0CBC4) else Color(0xFF4B443E), preferDark = preferDarkInk, minRatio = 4.8)
                val navBase = when {
                    isAmoled -> Color(0xFF0E0E13).copy(alpha = 0.88f)
                    isDark -> colorScheme.surfaceContainerHigh.copy(alpha = 0.84f)
                    else -> colorScheme.surfaceContainerLowest.copy(alpha = 0.88f)
                }
                val effNav = compositeOver(navBase, backdrop)
                val navFg = ensureContrastOn(effNav, if (isDark) Color(0xFFF6F5F3) else Color(0xFF14110F), preferDark = preferDarkInk, minRatio = 7.0)
                val navUnselected = ensureContrastOn(effNav, if (isDark) Color(0xFFD0CBC4) else Color(0xFF4B443E), preferDark = preferDarkInk, minRatio = 4.8)
                val indicator = colorScheme.primaryContainer.copy(alpha = if (isDark) 0.90f else 0.94f)
                val effIndicator = compositeOver(indicator, effNav)
                val selectedFg = ensureContrastOn(effIndicator, colorScheme.onPrimaryContainer, preferDark = relativeLuminance(effIndicator) > 0.35, minRatio = 4.8)
                VedicGlassSurfacePalette(
                    cardContainer = cardBase,
                    cardContent = cardFg,
                    cardSecondaryContent = cardSub,
                    cardTopRim = if (isDark) Color.White.copy(alpha = if (isAmoled) 0.18f else 0.15f) else Color.White.copy(alpha = 0.78f),
                    cardBottomRim = if (isDark) Color.White.copy(alpha = 0.08f) else colorScheme.outlineVariant.copy(alpha = 0.35f),
                    navContainer = navBase,
                    navScrimOverlay = when {
                        isAmoled -> Color(0xFF0A0A0E).copy(alpha = 0.76f)
                        isDark -> colorScheme.surfaceContainerHigh.copy(alpha = 0.68f)
                        else -> colorScheme.surfaceContainerLowest.copy(alpha = 0.72f)
                    },
                    navContent = navFg,
                    navUnselectedContent = navUnselected,
                    navIndicator = indicator,
                    navSelectedContent = selectedFg,
                    navBorderTop = if (isDark) Color.White.copy(alpha = if (isAmoled) 0.24f else 0.20f) else Color.White.copy(alpha = 0.84f),
                    navBorderBottom = if (isDark) Color.White.copy(alpha = 0.08f) else colorScheme.outlineVariant.copy(alpha = 0.40f),
                    navGlow = colorScheme.primary.copy(alpha = if (isDark) 0.24f else 0.16f),
                )
            }
            DesignStyle.LIQUID_GLASS -> {
                val cardBase = when {
                    isAmoled -> Color(0xFF0A0A0E).copy(alpha = 0.86f)
                    isDark -> colorScheme.surfaceContainerLow.copy(alpha = 0.84f)
                    else -> Color(0xFFFFFDFA).copy(alpha = 0.85f)
                }
                val effCard = compositeOver(cardBase, backdrop)
                val cardFg = ensureContrastOn(effCard, if (isDark) Color(0xFFF8F6F2) else Color(0xFF14110F), preferDark = preferDarkInk, minRatio = 7.0)
                val cardSub = ensureContrastOn(effCard, if (isDark) Color(0xFFD5CFC7) else Color(0xFF47403A), preferDark = preferDarkInk, minRatio = 4.8)
                val navBase = when {
                    isAmoled -> Color(0xFF0C0C12).copy(alpha = 0.84f)
                    isDark -> colorScheme.surfaceContainer.copy(alpha = 0.82f)
                    else -> Color(0xFFFFFFFF).copy(alpha = 0.80f)
                }
                val effNav = compositeOver(navBase, backdrop)
                val navFg = ensureContrastOn(effNav, if (isDark) Color(0xFFF8F6F2) else Color(0xFF14110F), preferDark = preferDarkInk, minRatio = 7.0)
                val navUnselected = ensureContrastOn(effNav, if (isDark) Color(0xFFD2CCC4) else Color(0xFF49413A), preferDark = preferDarkInk, minRatio = 4.8)
                val indicator = if (isDark) {
                    lerp(colorScheme.primaryContainer, colorScheme.primary, 0.22f).copy(alpha = 0.90f)
                } else {
                    lerp(colorScheme.primaryContainer, Color.White, 0.18f).copy(alpha = 0.92f)
                }
                val effIndicator = compositeOver(indicator, effNav)
                val selectedFg = ensureContrastOn(effIndicator, colorScheme.onPrimaryContainer, preferDark = relativeLuminance(effIndicator) > 0.35, minRatio = 4.8)
                VedicGlassSurfacePalette(
                    cardContainer = cardBase,
                    cardContent = cardFg,
                    cardSecondaryContent = cardSub,
                    cardTopRim = if (isDark) Color.White.copy(alpha = if (isAmoled) 0.26f else 0.22f) else Color.White.copy(alpha = 0.92f),
                    cardBottomRim = if (isDark) Color.White.copy(alpha = 0.08f) else colorScheme.outlineVariant.copy(alpha = 0.34f),
                    navContainer = navBase,
                    navScrimOverlay = when {
                        isAmoled -> Color(0xFF0A0A10).copy(alpha = 0.82f)
                        isDark -> colorScheme.surfaceContainer.copy(alpha = 0.78f)
                        else -> Color.White.copy(alpha = 0.78f)
                    },
                    navContent = navFg,
                    navUnselectedContent = navUnselected,
                    navIndicator = indicator,
                    navSelectedContent = selectedFg,
                    navBorderTop = if (isDark) Color.White.copy(alpha = if (isAmoled) 0.28f else 0.24f) else Color.White.copy(alpha = 0.92f),
                    navBorderBottom = if (isDark) Color.White.copy(alpha = 0.09f) else colorScheme.outlineVariant.copy(alpha = 0.30f),
                    navGlow = colorScheme.primary.copy(alpha = if (isDark) 0.34f else 0.22f),
                )
            }
        }
    }

    fun contrastRatio(foreground: Color, background: Color): Double {
        val l1 = relativeLuminance(foreground)
        val l2 = relativeLuminance(background)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    fun relativeLuminance(color: Color): Double {
        fun linearize(channel: Float): Double {
            val c = channel.toDouble().coerceIn(0.0, 1.0)
            return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * linearize(color.red) +
            0.7152 * linearize(color.green) +
            0.0722 * linearize(color.blue)
    }

    private fun rgbToHsl(color: Color): Triple<Float, Float, Float> {
        val r = color.red.coerceIn(0f, 1f)
        val g = color.green.coerceIn(0f, 1f)
        val b = color.blue.coerceIn(0f, 1f)
        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val l = (maxC + minC) / 2f
        if (maxC == minC) return Triple(0f, 0f, l)
        val d = maxC - minC
        val s = if (l > 0.5f) d / (2f - maxC - minC) else d / (maxC + minC)
        val h = when (maxC) {
            r -> ((g - b) / d + (if (g < b) 6f else 0f)) * 60f
            g -> ((b - r) / d + 2f) * 60f
            else -> ((r - g) / d + 4f) * 60f
        }
        return Triple((h + 360f) % 360f, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
    }

    private fun hslToColor(hue: Float, saturation: Float, lightness: Float): Color {
        val h = ((hue % 360f) + 360f) % 360f
        val s = saturation.coerceIn(0f, 1f)
        val l = lightness.coerceIn(0f, 1f)
        val c = (1f - abs(2f * l - 1f)) * s
        val x = c * (1f - abs((h / 60f) % 2f - 1f))
        val m = l - c / 2f
        val (r1, g1, b1) = when {
            h < 60f -> Triple(c, x, 0f)
            h < 120f -> Triple(x, c, 0f)
            h < 180f -> Triple(0f, c, x)
            h < 240f -> Triple(0f, x, c)
            h < 300f -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return Color(
            red = (r1 + m).coerceIn(0f, 1f),
            green = (g1 + m).coerceIn(0f, 1f),
            blue = (b1 + m).coerceIn(0f, 1f),
        )
    }
}

@Immutable
data class VedicGlassSurfacePalette(
    val cardContainer: Color,
    val cardContent: Color,
    val cardSecondaryContent: Color,
    val cardTopRim: Color,
    val cardBottomRim: Color,
    val navContainer: Color,
    val navScrimOverlay: Color,
    val navContent: Color,
    val navUnselectedContent: Color,
    val navIndicator: Color,
    val navSelectedContent: Color,
    val navBorderTop: Color,
    val navBorderBottom: Color,
    val navGlow: Color,
)

val LocalVedicGlassPalette = staticCompositionLocalOf<VedicGlassSurfacePalette?> { null }
