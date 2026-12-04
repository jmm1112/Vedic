package com.vedic.app.feature.settings

import androidx.compose.runtime.Immutable
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.model.ThemePreset

enum class SettingsGroupSection(val title: String) {
    PERSONALISATION("Personalisation"),
    READING_LANGUAGE("Reading & Language"),
    INTELLIGENCE_REMINDERS("Intelligence & Reminders"),
    DATA_SECURITY("Data, Backup & Security"),
    SYSTEM_INFO("System & Provenance"),
}

enum class SettingsCategory(
    val title: String,
    val description: String,
    val group: SettingsGroupSection,
    val keywords: List<String>,
) {
    APPEARANCE(
        title = "Appearance",
        description = "Theme mode, AMOLED Dark & colour palettes",
        group = SettingsGroupSection.PERSONALISATION,
        keywords = listOf("theme", "dark", "light", "system", "amoled", "black", "palette", "color", "colour", "material you", "accent", "hex"),
    ),
    DESIGN_NAVIGATION(
        title = "Design & Navigation",
        description = "Design engine, modern pill bar & physics",
        group = SettingsGroupSection.PERSONALISATION,
        keywords = listOf("material 3 expressive", "liquid glass", "frosted glass", "navigation bar", "classic", "modern", "pill", "floating", "scroll", "label", "scrub"),
    ),
    READING_PREFERENCES(
        title = "Reading Preferences",
        description = "Paper tone, typography & spacing",
        group = SettingsGroupSection.READING_LANGUAGE,
        keywords = listOf("paper", "parchment", "sepia", "slate", "font size", "serif", "line spacing", "reader mode"),
    ),
    LANGUAGE_SCRIPT(
        title = "Language & Script",
        description = "7-way app, script, translation & audio controls",
        group = SettingsGroupSection.READING_LANGUAGE,
        keywords = listOf("language", "odia", "hindi", "english", "devanagari", "iast", "script", "transliteration", "translation", "audio"),
    ),
    VEDIC_AI(
        title = "Vedic AI",
        description = "Local-only offline mode, models & providers",
        group = SettingsGroupSection.INTELLIGENCE_REMINDERS,
        keywords = listOf("ai", "local", "offline", "ollama", "gemini", "litert", "model", "provider", "api key"),
    ),
    APP_ICON(
        title = "App Icon",
        description = "Adaptive launcher emblem & finish",
        group = SettingsGroupSection.PERSONALISATION,
        keywords = listOf("launcher", "icon", "emblem", "saffron", "gold", "lotus", "om", "manuscript"),
    ),
    NOTIFICATIONS_WIDGETS(
        title = "Notifications & Widgets",
        description = "Daily verse reminders & home screen widgets",
        group = SettingsGroupSection.INTELLIGENCE_REMINDERS,
        keywords = listOf("notification", "reminder", "daily verse", "widget", "streak", "glance"),
    ),
    DOWNLOADS_STORAGE(
        title = "Downloads & Storage",
        description = "Offline scripture packs & cache management",
        group = SettingsGroupSection.DATA_SECURITY,
        keywords = listOf("download", "pack", "vpack", "offline", "storage", "cache", "corpus"),
    ),
    PRIVACY_SECURITY(
        title = "Privacy & Security",
        description = "Biometric lock, screen capture protection & privacy",
        group = SettingsGroupSection.DATA_SECURITY,
        keywords = listOf("privacy", "biometric", "fingerprint", "pin", "lock", "screenshot", "flag_secure", "security"),
    ),
    BACKUP_RESTORE(
        title = "Backup & Restore",
        description = "Export encrypted vaults, JSON & Markdown archives",
        group = SettingsGroupSection.DATA_SECURITY,
        keywords = listOf("backup", "restore", "export", "import", "vault", "vedicbackup", "json", "markdown", "notes"),
    ),
    ACCESSIBILITY(
        title = "Accessibility",
        description = "Motion intensity, reduce transparency & legibility",
        group = SettingsGroupSection.SYSTEM_INFO,
        keywords = listOf("accessibility", "animation", "reduced motion", "transparency", "contrast", "font scale"),
    ),
    ABOUT_VEDIC(
        title = "About Vedic",
        description = "Version, corpus editions & offline architecture",
        group = SettingsGroupSection.SYSTEM_INFO,
        keywords = listOf("about", "version", "build", "edition", "telemetry"),
    ),
    LICENCES_PROVENANCE(
        title = "Licences & Provenance",
        description = "Scripture source provenance & open-source notices",
        group = SettingsGroupSection.SYSTEM_INFO,
        keywords = listOf("license", "licence", "provenance", "oss", "open source", "bori", "gretil", "public domain"),
    ),
}

@Immutable
data class SettingsAppMetadata(
    val versionName: String = "1.0.0",
    val versionCode: Long = 1L,
    val applicationId: String = "com.vedic.app",
)

@Immutable
data class SettingsSearchEntry(
    val title: String,
    val subtitle: String,
    val category: SettingsCategory,
    val keywords: List<String>,
)

object SettingsSearchIndex {
    val entries: List<SettingsSearchEntry> = listOf(
        SettingsSearchEntry("Theme Mode", "Follow System, Light, Dark", SettingsCategory.APPEARANCE, listOf("system", "light", "dark")),
        SettingsSearchEntry("AMOLED Dark", "Pure #000000 black surfaces in Dark mode", SettingsCategory.APPEARANCE, listOf("amoled", "black", "oled")),
        SettingsSearchEntry("Colour Palettes", "12 curated presets, Dynamic Color & Custom Seed", SettingsCategory.APPEARANCE, ThemePreset.entries.map { it.displayName }),
        SettingsSearchEntry("Design Engine", "Material 3 Expressive, Liquid Glass & Frosted Glass", SettingsCategory.DESIGN_NAVIGATION, listOf("m3e", "liquid", "frosted", "glass", "blur")),
        SettingsSearchEntry("Modern Navigation Bar", "Use a floating pill-shaped navigation bar with fluid animations.", SettingsCategory.DESIGN_NAVIGATION, listOf("classic", "modern", "pill", "floating", "navigation")),
        SettingsSearchEntry("Hide Navigation Bar on Scroll", "Glides floating pill away while scrolling down", SettingsCategory.DESIGN_NAVIGATION, listOf("hide", "scroll", "floating")),
        SettingsSearchEntry("Selected Tab Label Beside Icon", "Expand selected pill tab to display icon and label side-by-side", SettingsCategory.DESIGN_NAVIGATION, listOf("label", "beside", "pill")),
        SettingsSearchEntry("Reading Paper Theme", "Paper White, Warm Parchment, Sepia, Slate, AMOLED Ink", SettingsCategory.READING_PREFERENCES, listOf("paper", "parchment", "sepia", "slate")),
        SettingsSearchEntry("Sanskrit & Translation Font Size", "Global reader text scale & line spacing", SettingsCategory.READING_PREFERENCES, listOf("font", "size", "typography", "spacing", "serif")),
        SettingsSearchEntry("7-Way Language & Script Controls", "App UI language, Devanagari/Odia/IAST scripts & audio", SettingsCategory.LANGUAGE_SCRIPT, ScriptOption.entries.map { it.displayName } + listOf("odia", "hindi", "english")),
        SettingsSearchEntry("Local-Only Offline AI Mode", "Block remote AI calls and run exclusively offline", SettingsCategory.VEDIC_AI, listOf("offline", "local", "privacy")),
        SettingsSearchEntry("AI Providers & LiteRT Models", "Manage Ollama, OpenAI-compatible, Gemini & on-device models", SettingsCategory.VEDIC_AI, listOf("ollama", "gemini", "model", "provider")),
        SettingsSearchEntry("Launcher App Icon", "Switch between 10 adaptive launcher icons", SettingsCategory.APP_ICON, listOf("icon", "launcher", "adaptive")),
        SettingsSearchEntry("Daily Verse Reminder", "Schedule daily Bhagavad Gita study notifications", SettingsCategory.NOTIFICATIONS_WIDGETS, listOf("notification", "reminder", "daily")),
        SettingsSearchEntry("Home Screen Widgets", "Refresh Daily Verse and Reading Streak widgets", SettingsCategory.NOTIFICATIONS_WIDGETS, listOf("widget", "glance", "streak")),
        SettingsSearchEntry("Offline Content Packs & Cache", "Install verified .vpack editions and clear temporary cache", SettingsCategory.DOWNLOADS_STORAGE, listOf("pack", "download", "cache", "storage")),
        SettingsSearchEntry("Biometric App Lock", "Require fingerprint or device PIN on launch", SettingsCategory.PRIVACY_SECURITY, listOf("biometric", "lock", "fingerprint", "pin")),
        SettingsSearchEntry("Screen Capture Protection", "Enable FLAG_SECURE screenshot & recents privacy shield", SettingsCategory.PRIVACY_SECURITY, listOf("screenshot", "capture", "flag_secure")),
        SettingsSearchEntry("Notes Vault Backup & Restore", "Export AES-256-GCM .vedicbackup, JSON, Markdown ZIP or HTML", SettingsCategory.BACKUP_RESTORE, listOf("backup", "export", "import", "vault", "notes")),
        SettingsSearchEntry("Animation Intensity", "Full, Subtle or Reduced motion", SettingsCategory.ACCESSIBILITY, AnimationIntensity.entries.map { it.name }),
        SettingsSearchEntry("Reduce Transparency", "Force opaque high-contrast Material 3 Expressive surfaces", SettingsCategory.ACCESSIBILITY, listOf("transparency", "contrast", "glass")),
        SettingsSearchEntry("Open-Source Licences & Provenance", "View verified text editions & software notices", SettingsCategory.LICENCES_PROVENANCE, listOf("license", "licence", "oss", "provenance")),
    )

    fun filterEntries(query: String): List<SettingsSearchEntry> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return entries.filter { entry ->
            entry.title.lowercase().contains(q) ||
                entry.subtitle.lowercase().contains(q) ||
                entry.category.title.lowercase().contains(q) ||
                entry.keywords.any { it.lowercase().contains(q) }
        }
    }
}

fun SettingsCategory.summaryFor(uiState: SettingsUiState, appMetadata: SettingsAppMetadata): String = when (this) {
    SettingsCategory.APPEARANCE -> buildString {
        append(uiState.themeConfig.appearanceMode.displayName)
        if (uiState.themeConfig.amoledDarkEnabled) append(" · AMOLED Dark")
        append(" · ")
        append(uiState.themeConfig.themePreset.displayName)
    }
    SettingsCategory.DESIGN_NAVIGATION ->
        "${uiState.themeConfig.designStyle.displayName} · ${uiState.themeConfig.navigationBarStyle.displayName} bar"
    SettingsCategory.READING_PREFERENCES ->
        "${uiState.themeConfig.readingSurfaceTheme.displayName} · ${uiState.readerPreferences.sanskritFontSizeSp.toInt()}sp"
    SettingsCategory.LANGUAGE_SCRIPT -> {
        val script = ScriptOption.fromCode(uiState.languagePreferences.originalDisplayScriptCode)
        val uiLang = when (uiState.languagePreferences.uiLanguageCode) {
            "hi" -> "हिन्दी"
            "or" -> "ଓଡ଼ିଆ"
            else -> "English"
        }
        "$uiLang · ${script.displayName}"
    }
    SettingsCategory.VEDIC_AI ->
        if (uiState.localOnlyAiMode) "Local-Only offline mode" else "Offline + configured providers"
    SettingsCategory.APP_ICON -> uiState.themeConfig.selectedAppIcon.displayName
    SettingsCategory.NOTIFICATIONS_WIDGETS ->
        if (uiState.dailyVerseReminderEnabled) "Daily reminder active · 2 Glance widgets" else "Reminder off · 2 Glance widgets"
    SettingsCategory.DOWNLOADS_STORAGE -> "Offline corpus packs & temporary cache"
    SettingsCategory.PRIVACY_SECURITY -> when {
        uiState.securityConfig.biometricLockEnabled && uiState.securityConfig.screenCaptureLockEnabled ->
            "Biometric lock & screen shield on"
        uiState.securityConfig.biometricLockEnabled -> "Biometric lock active"
        uiState.securityConfig.screenCaptureLockEnabled -> "Screen capture protected"
        else -> "Biometric & screen protection off"
    }
    SettingsCategory.BACKUP_RESTORE -> "JSON, Markdown ZIP, HTML & encrypted vault"
    SettingsCategory.ACCESSIBILITY -> buildString {
        append("Motion: ${uiState.themeConfig.animationIntensity.name.lowercase().replaceFirstChar { it.uppercase() }}")
        if (uiState.themeConfig.reduceTransparency) append(" · Opaque mode")
    }
    SettingsCategory.ABOUT_VEDIC -> "v${appMetadata.versionName} (${appMetadata.versionCode})"
    SettingsCategory.LICENCES_PROVENANCE -> "Public domain corpus & OSS licences"
}
