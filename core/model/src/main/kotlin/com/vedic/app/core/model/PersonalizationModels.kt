package com.vedic.app.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class DesignStyle(val displayName: String, val subtitle: String) {
    MATERIAL_EXPRESSIVE(
        displayName = "Vedic Silk",
        subtitle = "Tactile tonal depth, spring physics & sculpted cards",
    ),
    LIQUID_GLASS(
        displayName = "Aether Prism",
        subtitle = "Refractive lens optics, live vibrancy & fluid capsules",
    ),
    FROSTED_GLASS(
        displayName = "Himalayan Mist",
        subtitle = "Soft atmospheric blur & luminous frosted layers",
    ),
}

@Serializable
enum class ThemePreset(
    val displayName: String,
    val seedHex: Long,
) {
    MINIMAL_VEDIC("Minimal Vedic", 0xFFAC4A12),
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
enum class NavigationBarStyle(val displayName: String, val description: String) {
    CLASSIC("Classic", "Docked standard navigation bar"),
    MODERN("Modern", "Use a floating pill-shaped navigation bar with fluid animations."),
}

@Serializable
enum class AppearanceMode(val displayName: String) {
    FOLLOW_SYSTEM("Follow System"),
    LIGHT("Light"),
    DARK("Dark"),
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

/**
 * Returns the companion launcher icon whose colour family matches this [ThemePreset].
 */
fun ThemePreset.matchingAppIcon(amoledDarkEnabled: Boolean = false): VedicAppIcon {
    if (amoledDarkEnabled && this == ThemePreset.MONOCHROME) return VedicAppIcon.AMOLED
    return when (this) {
        ThemePreset.MINIMAL_VEDIC -> VedicAppIcon.MINIMAL_VEDIC
        ThemePreset.SAFFRON -> VedicAppIcon.SAFFRON
        ThemePreset.SACRED_GOLD -> VedicAppIcon.PREMIUM_GOLD
        ThemePreset.MAROON -> VedicAppIcon.MAROON
        ThemePreset.LOTUS_PINK -> VedicAppIcon.LOTUS_GEOMETRY
        ThemePreset.EMERALD_GREEN -> VedicAppIcon.MINIMAL_VEDIC
        ThemePreset.KRISHNA_BLUE -> VedicAppIcon.OM_MOTIF
        ThemePreset.HIMALAYAN_WHITE -> VedicAppIcon.MINIMAL_VEDIC
        ThemePreset.SANDALWOOD -> VedicAppIcon.SACRED_MANUSCRIPT
        ThemePreset.ROYAL_INDIGO -> VedicAppIcon.OM_MOTIF
        ThemePreset.MONOCHROME -> VedicAppIcon.MONOCHROME
        ThemePreset.MATERIAL_YOU -> VedicAppIcon.MATERIAL_YOU
        ThemePreset.CUSTOM -> VedicAppIcon.MINIMAL_VEDIC
    }
}

/**
 * Returns the companion [ThemePreset] whose colour palette matches this [VedicAppIcon].
 */
fun VedicAppIcon.matchingThemePreset(): ThemePreset = when (this) {
    VedicAppIcon.MINIMAL_VEDIC -> ThemePreset.MINIMAL_VEDIC
    VedicAppIcon.SACRED_MANUSCRIPT -> ThemePreset.SANDALWOOD
    VedicAppIcon.LOTUS_GEOMETRY -> ThemePreset.LOTUS_PINK
    VedicAppIcon.OM_MOTIF -> ThemePreset.ROYAL_INDIGO
    VedicAppIcon.PREMIUM_GOLD -> ThemePreset.SACRED_GOLD
    VedicAppIcon.SAFFRON -> ThemePreset.SAFFRON
    VedicAppIcon.MAROON -> ThemePreset.MAROON
    VedicAppIcon.AMOLED -> ThemePreset.MONOCHROME
    VedicAppIcon.MONOCHROME -> ThemePreset.MONOCHROME
    VedicAppIcon.MATERIAL_YOU -> ThemePreset.MATERIAL_YOU
}

@Serializable
enum class ScriptOption(
    val code: String,
    val displayName: String,
    val nativeLabel: String,
    val isTransliteratedFromDevanagari: Boolean = true,
) {
    DEVANAGARI("Deva", "Devanagari", "देवनागरी", isTransliteratedFromDevanagari = false),
    IAST("latn_iast", "IAST Roman", "IAST"),
    ISO_15919("latn_iso15919", "ISO-15919", "ISO-15919"),
    ODIA("Orya", "Odia", "ଓଡ଼ିଆ"),
    BENGALI("Beng", "Bengali", "বাংলা"),
    GUJARATI("Gujr", "Gujarati", "ગુજરાતી"),
    TELUGU("Telu", "Telugu", "తెలుగు"),
    KANNADA("Knda", "Kannada", "ಕನ್ನಡ"),
    MALAYALAM("Mlym", "Malayalam", "മലയാളം"),
    TAMIL("Taml", "Tamil", "தமிழ்"),
    GURMUKHI("Guru", "Gurmukhi", "ਪੰਜਾਬੀ"),
    ;

    companion object {
        fun fromCode(code: String): ScriptOption =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: DEVANAGARI
    }
}

@Serializable
data class UserThemeConfig(
    val designStyle: DesignStyle = DesignStyle.LIQUID_GLASS,
    val navigationBarStyle: NavigationBarStyle = NavigationBarStyle.MODERN,
    val themePreset: ThemePreset = ThemePreset.MINIMAL_VEDIC,
    val appearanceMode: AppearanceMode = AppearanceMode.FOLLOW_SYSTEM,
    val amoledDarkEnabled: Boolean = false,
    val readingSurfaceTheme: ReadingSurfaceTheme = ReadingSurfaceTheme.MATCH_APP,
    val customSeedArgb: Long = 0xFFAC4A12,
    val animationIntensity: AnimationIntensity = AnimationIntensity.FULL,
    val reduceTransparency: Boolean = false,
    val decorativeMandalaEnabled: Boolean = true,
    val decorativeMandalaStyle: DecorativeMandalaStyle = DecorativeMandalaStyle.ODIA_JHOTI,
    val selectedAppIcon: VedicAppIcon = VedicAppIcon.MINIMAL_VEDIC,
    val syncThemeAndAppIcon: Boolean = false,
    val navBarHideOnScroll: Boolean = true,
    val navBarSelectedLabelBesideIcon: Boolean = true,
    val showResearchBrowserInNavBar: Boolean = false,
) {
    fun isDarkEffective(isSystemDark: Boolean): Boolean = when (appearanceMode) {
        AppearanceMode.FOLLOW_SYSTEM -> isSystemDark
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
    }

    fun isAmoledEffective(isSystemDark: Boolean): Boolean =
        amoledDarkEnabled && isDarkEffective(isSystemDark)
}

@Serializable
data class UserSecurityConfig(
    val biometricLockEnabled: Boolean = false,
    val screenCaptureLockEnabled: Boolean = false,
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

/**
 * Thirteen reader modes supported across single-verse, continuous, paged, focus,
 * bilingual, commentary comparison, and Sanskrit study workflows.
 */
@Serializable
enum class ReaderMode(val displayName: String, val shortLabel: String) {
    SINGLE_VERSE("Single Verse", "Single"),
    CONTINUOUS_SCROLL("Continuous Scroll", "Continuous"),
    CHAPTER_FLOW("Chapter Reading", "Chapter"),
    PAGED_EBOOK("Paged E-Book", "Paged"),
    FOCUS_CALM("Focus Mode", "Focus"),
    FULLSCREEN_IMMERSIVE("Fullscreen Immersive", "Fullscreen"),
    ORIGINAL_ONLY("Original Sanskrit Only", "Original"),
    TRANSLATION_ONLY("Translation Only", "Translation"),
    PARALLEL_COMPARISON("Parallel Comparison", "Parallel"),
    COMMENTARY_COMPARISON("Commentary Comparison", "Commentary"),
    SANSKRIT_STUDY("Sanskrit Learning Mode", "Study"),
    AUDIO_ASSISTED("Audio-Assisted Chanting", "Audio"),
    COMPACT_REFERENCE("Compact Reference", "Compact"),
}

/**
 * Sixteen independently reorderable and toggleable sections inside the Verse Reader.
 */
@Serializable
enum class ReaderSectionType(val displayName: String) {
    VERSE_HEADER("Verse Header"),
    CONTEXTUAL_ARTWORK("Contextual Artwork"),
    ORIGINAL_TEXT("Original Sanskrit / Text"),
    TRANSLITERATION("Transliteration (IAST / Indic)"),
    SECONDARY_TRANSLATIONS("Language & Script Support"),
    WORD_BY_WORD("Word Meaning"),
    PRIMARY_TRANSLATION("Primary Translation"),
    SIMPLE_MEANING("Simple Meaning"),
    PRACTICAL_EXAMPLES("Practical Real-Life Examples"),
    DETAILED_EXPLANATION("Detailed Philosophical Meaning"),
    CHAPTER_CONTEXT("Chapter Context & Flow"),
    HISTORICAL_CONTEXT("Historical & Cultural Context"),
    TRADITIONAL_COMMENTARIES("Traditional Commentaries"),
    CROSS_REFERENCES("Cross-References & Recensions"),
    PERSONAL_NOTES("Personal Bookmarks, Highlights & Notes"),
    AUDIO_AI_ACTIONS("Listen & Ask Vedic AI"),
}

@Serializable
data class ReaderPreferences(
    val readerMode: ReaderMode = ReaderMode.SINGLE_VERSE,
    val readingSurfaceTheme: ReadingSurfaceTheme? = null,
    val displayScriptCode: String? = null,
    val primaryTranslatorId: String? = null,
    val selectedCommentaryTradition: String? = null,
    val sanskritFontSizeSp: Float = 24f,
    val translationFontSizeSp: Float = 17f,
    val lineHeightMultiplier: Float = 1.42f,
    val useSerifForSanskrit: Boolean = true,
    val useSerifForTranslation: Boolean = true,
    val showArtwork: Boolean = true,
    val keepScreenAwake: Boolean = false,
    val sectionOrder: List<ReaderSectionType> = ReaderSectionType.entries,
    val hiddenSections: Set<ReaderSectionType> = emptySet(),
    val collapsedSections: Set<ReaderSectionType> = setOf(
        ReaderSectionType.HISTORICAL_CONTEXT,
        ReaderSectionType.TRADITIONAL_COMMENTARIES,
    ),
)

@Serializable
data class AppUpdatePreferences(
    val autoCheckEnabled: Boolean = true,
    val includePreReleases: Boolean = true,
    val lastCheckedEpochMs: Long = 0L,
    val skippedVersionTag: String? = null,
)

