package com.vedic.app.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class DesignStyle(val displayName: String, val subtitle: String) {
    MATERIAL_EXPRESSIVE(
        displayName = "Material 3 Expressive",
        subtitle = "Tonal depth, spring physics & expressive shapes",
    ),
    LIQUID_GLASS(
        displayName = "Liquid Glass",
        subtitle = "Refractive lens optics, vibrancy & fluid capsules",
    ),
    FROSTED_GLASS(
        displayName = "Frosted Glass",
        subtitle = "Soft background blur & layered translucent borders",
    ),
}

@Serializable
enum class ThemePreset(
    val displayName: String,
    val seedHex: Long,
) {
    SAFFRON("Saffron", 0xFFC85A17),
    SACRED_GOLD("Sacred Gold", 0xFFB07D19),
    MAROON("Maroon", 0xFF7B1E2B),
    LOTUS_PINK("Lotus Pink", 0xFFB23A6F),
    EMERALD_GREEN("Emerald Green", 0xFF1B6B4F),
    KRISHNA_BLUE("Krishna Blue", 0xFF1D5C96),
    HIMALAYAN_WHITE("Himalayan White", 0xFF475569),
    SANDALWOOD("Sandalwood", 0xFF8A5A36),
    ROYAL_INDIGO("Royal Indigo", 0xFF3F3D8F),
    MONOCHROME("Monochrome", 0xFF262626),
    MATERIAL_YOU("Material You Dynamic", 0xFFC85A17),
    CUSTOM("Custom Accent", 0xFFC85A17),
}

@Serializable
enum class AppearanceMode(val displayName: String) {
    FOLLOW_SYSTEM("Follow System"),
    LIGHT("Light"),
    DARK("Dark"),
    AMOLED_BLACK("AMOLED True Black"),
}

@Serializable
enum class ReadingSurfaceTheme(val displayName: String) {
    MATCH_APP("Match App Theme"),
    PAPER_WHITE("Paper White"),
    WARM_PARCHMENT("Warm Parchment"),
    SEPIA_MANUSCRIPT("Sepia Manuscript"),
    SOFT_SLATE("Soft Slate Dark"),
    AMOLED_INK("AMOLED Ink"),
}

@Serializable
enum class AnimationIntensity {
    FULL,
    SUBTLE,
    REDUCED,
}

@Serializable
enum class VedicAppIcon(val aliasClassName: String, val displayName: String) {
    MINIMAL_VEDIC("com.vedic.app.LauncherMinimalVedic", "Minimal Vedic Symbol"),
    SACRED_MANUSCRIPT("com.vedic.app.LauncherManuscript", "Sacred Manuscript"),
    LOTUS_GEOMETRY("com.vedic.app.LauncherLotus", "Lotus Geometry"),
    OM_MOTIF("com.vedic.app.LauncherOm", "Om Motif"),
    PREMIUM_GOLD("com.vedic.app.LauncherGold", "Premium Gold"),
    SAFFRON("com.vedic.app.LauncherSaffron", "Saffron"),
    MAROON("com.vedic.app.LauncherMaroon", "Maroon"),
    AMOLED("com.vedic.app.LauncherAmoled", "AMOLED"),
    MONOCHROME("com.vedic.app.LauncherMonochrome", "Monochrome"),
    MATERIAL_YOU("com.vedic.app.LauncherMaterialYou", "Material You"),
}

@Serializable
data class UserThemeConfig(
    val designStyle: DesignStyle = DesignStyle.MATERIAL_EXPRESSIVE,
    val themePreset: ThemePreset = ThemePreset.SAFFRON,
    val appearanceMode: AppearanceMode = AppearanceMode.FOLLOW_SYSTEM,
    val readingSurfaceTheme: ReadingSurfaceTheme = ReadingSurfaceTheme.WARM_PARCHMENT,
    val customSeedArgb: Long = 0xFFC85A17,
    val animationIntensity: AnimationIntensity = AnimationIntensity.FULL,
    val reduceTransparency: Boolean = false,
    val selectedAppIcon: VedicAppIcon = VedicAppIcon.MINIMAL_VEDIC,
)

@Serializable
data class LanguagePreferences(
    val uiLanguageCode: String = "en",
    val originalDisplayScriptCode: String = "Deva",
    val primaryTranslationLanguageCode: String = "en",
    val secondaryTranslationLanguageCodes: List<String> = listOf("or", "hi"),
    val explanationLanguageCode: String = "en",
    val aiResponseLanguageCode: String = "en",
    val audioLanguageCode: String = "sa",
)

@Serializable
enum class ReaderSectionType {
    VERSE_HEADER,
    CONTEXTUAL_ARTWORK,
    ORIGINAL_TEXT,
    TRANSLITERATION,
    WORD_BY_WORD,
    PRIMARY_TRANSLATION,
    SECONDARY_TRANSLATIONS,
    BEGINNER_EXPLANATION,
    PRACTICAL_EXAMPLES,
    HISTORICAL_CONTEXT,
    TRADITIONAL_COMMENTARIES,
    CROSS_REFERENCES,
    PERSONAL_NOTES,
    AUDIO_AI_ACTIONS,
}

@Serializable
data class ReaderPreferences(
    val sanskritFontSizeSp: Float = 24f,
    val translationFontSizeSp: Float = 17f,
    val lineHeightMultiplier: Float = 1.6f,
    val useSerifForSanskrit: Boolean = true,
    val useSerifForTranslation: Boolean = true,
    val showArtwork: Boolean = true,
    val keepScreenAwake: Boolean = false,
    val sectionOrder: List<ReaderSectionType> = ReaderSectionType.entries,
    val hiddenSections: Set<ReaderSectionType> = emptySet(),
)
