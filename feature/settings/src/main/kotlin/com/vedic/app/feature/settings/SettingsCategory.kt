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
    SYSTEM_INFO("System & About"),
}

enum class SettingsCategory(
    val title: String,
    val description: String,
    val group: SettingsGroupSection,
    val keywords: List<String>,
) {
    APPEARANCE(
        title = "Appearance",
        description = "Theme mode, AMOLED Dark, palettes & Odia motifs",
        group = SettingsGroupSection.PERSONALISATION,
        keywords = listOf("theme", "dark", "light", "system", "amoled", "black", "palette", "color", "colour", "material you", "accent", "hex", "mandala", "odia", "jhoti", "lotus"),
    ),
    DESIGN_NAVIGATION(
        title = "Design & Navigation",
        description = "Design engine, modern pill bar & physics",
        group = SettingsGroupSection.PERSONALISATION,
        keywords = listOf("vedic silk", "aether prism", "himalayan mist", "material 3 expressive", "liquid glass", "frosted glass", "navigation bar", "classic", "modern", "pill", "floating", "scroll", "label", "scrub", "browser", "research", "incognito"),
    ),
    BROWSER_SETTINGS(
        title = "Browser Settings",
        description = "Search engine, start page, toolbar, privacy, tabs & advanced",
        group = SettingsGroupSection.PERSONALISATION,
        keywords = listOf("browser", "vedic browser", "research browser", "eddy", "search engine", "start page", "wallpaper", "toolbar", "ad block", "tracker", "filter list", "cookies", "https", "incognito", "passwords", "site permissions", "tabs", "downloads", "user agent", "darken websites", "clear browsing data"),
    ),
    READING_PREFERENCES(
        title = "Reading Preferences",
        description = "Paper tone, typography & spacing",
        group = SettingsGroupSection.READING_LANGUAGE,
        keywords = listOf("paper", "parchment", "sepia", "slate", "font size", "serif", "line spacing", "reader mode"),
    ),
    LANGUAGE_SCRIPT(
        title = "Language & Script",
        description = "7-way language controls & offline script coverage",
        group = SettingsGroupSection.READING_LANGUAGE,
        keywords = listOf("language", "odia", "hindi", "english", "devanagari", "iast", "script", "transliteration", "translation", "audio", "coverage", "support"),
    ),
    VEDIC_AI(
        title = "Vedic AI",
        description = "Free keyless AI, BYOK providers, LiteRT-LM, local servers & RAG",
        group = SettingsGroupSection.INTELLIGENCE_REMINDERS,
        keywords = listOf("ai", "free", "keyless", "pollinations", "llm7", "ai horde", "gateway", "local", "offline", "ollama", "llama.cpp", "gemini", "openai", "claude", "anthropic", "litert", "model", "provider", "api key", "temperature", "rag", "inference"),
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
        title = "Backup & Data Management",
        description = "Export notes, bookmarks, study data, encrypted vault & storage",
        group = SettingsGroupSection.DATA_SECURITY,
        keywords = listOf("backup", "restore", "export", "import", "vault", "vedicbackup", "json", "markdown", "notes", "bookmarks", "highlights", "study", "vocabulary", "verify", "storage", "conversations"),
    ),
    ACCESSIBILITY(
        title = "Accessibility",
        description = "Motion intensity, reduce transparency & legibility",
        group = SettingsGroupSection.SYSTEM_INFO,
        keywords = listOf("accessibility", "animation", "reduced motion", "transparency", "contrast", "font scale"),
    ),
    ABOUT_VEDIC(
        title = "About Vedic",
        description = "Version, updates, creator, changelog, contact & licences",
        group = SettingsGroupSection.SYSTEM_INFO,
        keywords = listOf("about", "version", "build", "edition", "update", "updater", "check for updates", "creator", "developer", "changelog", "website", "github", "contact", "license", "licence", "provenance", "oss", "open source", "bori", "gretil", "public domain"),
    ),
}

@Immutable
data class SettingsAppMetadata(
    val versionName: String = "1.0.0",
    val versionCode: Long = 1L,
    val applicationId: String = "com.vedic.app",
    val canInstallGitHubUpdates: Boolean = false,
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
        SettingsSearchEntry("Odia Mandala & Sacred Geometry", "Toggle decorative Jhoti, Lotus, Temple & Manuscript motifs", SettingsCategory.APPEARANCE, listOf("mandala", "odia", "jhoti", "lotus", "background", "motif")),
        SettingsSearchEntry("Design Engine", "Vedic Silk, Aether Prism & Himalayan Mist", SettingsCategory.DESIGN_NAVIGATION, listOf("vedic silk", "aether prism", "himalayan mist", "m3e", "liquid", "frosted", "glass", "blur")),
        SettingsSearchEntry("Modern Navigation Bar", "Use a floating pill-shaped navigation bar with fluid animations.", SettingsCategory.DESIGN_NAVIGATION, listOf("classic", "modern", "pill", "floating", "navigation")),
        SettingsSearchEntry("Hide Navigation Bar on Scroll", "Glides the bottom navigation bar away while scrolling down", SettingsCategory.DESIGN_NAVIGATION, listOf("hide", "scroll", "floating", "classic", "modern")),
        SettingsSearchEntry("Selected Tab Label Beside Icon", "Expand selected pill tab to display icon and label side-by-side", SettingsCategory.DESIGN_NAVIGATION, listOf("label", "beside", "pill")),
        SettingsSearchEntry("Vedic Browser Tab", "Show or hide the Vedic Browser tab in the bottom navigation bar", SettingsCategory.DESIGN_NAVIGATION, listOf("browser", "vedic browser", "research", "web", "incognito", "tab", "navbar")),
        SettingsSearchEntry("Browser Settings", "Search engine, start page, toolbar, privacy, tabs & advanced", SettingsCategory.BROWSER_SETTINGS, listOf("browser", "vedic browser", "research browser", "eddy", "search engine", "homepage", "downloads")),
        SettingsSearchEntry("Browser Interface & Start Page", "Toolbar position, shortcuts, wallpaper, page text size & darken websites", SettingsCategory.BROWSER_SETTINGS, listOf("toolbar", "start page", "wallpaper", "shortcuts", "darken websites", "text size", "browser interface")),
        SettingsSearchEntry("Browser Privacy, Ad Blocking & Passwords", "Ad & tracker blocking, filter lists, cookies, HTTPS-only, site permissions & saved passwords", SettingsCategory.BROWSER_SETTINGS, listOf("ad block", "tracker", "filter list", "cookies", "https", "passwords", "site permissions", "incognito", "clear browsing data")),
        SettingsSearchEntry("Browser Tabs & Advanced", "Tab restore, switcher layout, custom user agent, settings backup & web debugging", SettingsCategory.BROWSER_SETTINGS, listOf("tabs", "restore tabs", "user agent", "web debugging", "browser backup")),
        SettingsSearchEntry("Reading Paper Theme", "Paper White, Warm Parchment, Sepia, Slate, AMOLED Ink", SettingsCategory.READING_PREFERENCES, listOf("paper", "parchment", "sepia", "slate")),
        SettingsSearchEntry("Sanskrit & Translation Font Size", "Global reader text scale & line spacing", SettingsCategory.READING_PREFERENCES, listOf("font", "size", "typography", "spacing", "serif")),
        SettingsSearchEntry("Language & Script Support", "7-way language controls, 11-script preview & offline coverage status", SettingsCategory.LANGUAGE_SCRIPT, ScriptOption.entries.map { it.displayName } + listOf("odia", "hindi", "english", "coverage")),
        SettingsSearchEntry("Local-Only Offline AI Mode", "Block remote AI calls and run exclusively offline", SettingsCategory.VEDIC_AI, listOf("offline", "local", "privacy")),
        SettingsSearchEntry("Free Keyless Cloud AI", "Pollinations AI, LLM7.io Gateway & AI Horde with zero API key setup", SettingsCategory.VEDIC_AI, listOf("free", "keyless", "pollinations", "llm7", "ai horde", "gateway", "no key")),
        SettingsSearchEntry("AI Providers & API Keys", "Configure Gemini, OpenAI-compatible, Claude & Tink-encrypted keys", SettingsCategory.VEDIC_AI, listOf("gemini", "openai", "claude", "api key", "provider")),
        SettingsSearchEntry("Local Servers (Ollama / llama.cpp)", "Connect to localhost or LAN inference servers", SettingsCategory.VEDIC_AI, listOf("ollama", "llama.cpp", "lan", "server", "local")),
        SettingsSearchEntry("On-Device LiteRT-LM Models", "Import, load/unload, switch CPU/GPU & inspect device RAM", SettingsCategory.VEDIC_AI, listOf("litert", "model", "on-device", "gpu", "cpu", "ram")),
        SettingsSearchEntry("AI Inference & RAG Settings", "Temperature, Top-P, context length, citation verification & chat history", SettingsCategory.VEDIC_AI, listOf("temperature", "top-p", "context", "rag", "citations", "clear chat")),
        SettingsSearchEntry("Launcher App Icon", "Switch between 10 adaptive launcher icons", SettingsCategory.APP_ICON, listOf("icon", "launcher", "adaptive")),
        SettingsSearchEntry("Daily Verse Reminder", "Schedule daily scripture study notifications", SettingsCategory.NOTIFICATIONS_WIDGETS, listOf("notification", "reminder", "daily")),
        SettingsSearchEntry("Home Screen Widgets", "Refresh Daily Verse and Reading Streak widgets", SettingsCategory.NOTIFICATIONS_WIDGETS, listOf("widget", "glance", "streak")),
        SettingsSearchEntry("Offline Content Packs & Cache", "Install verified .vpack editions and clear temporary cache", SettingsCategory.DOWNLOADS_STORAGE, listOf("pack", "download", "cache", "storage")),
        SettingsSearchEntry("Biometric App Lock", "Require fingerprint or device PIN on launch", SettingsCategory.PRIVACY_SECURITY, listOf("biometric", "lock", "fingerprint", "pin")),
        SettingsSearchEntry("Screen Capture Protection", "Enable FLAG_SECURE screenshot & recents privacy shield", SettingsCategory.PRIVACY_SECURITY, listOf("screenshot", "capture", "flag_secure")),
        SettingsSearchEntry("Encrypted Vault Backup & Restore", "Create, verify & restore AES-256-GCM .vedicbackup archives", SettingsCategory.BACKUP_RESTORE, listOf("backup", "restore", "vault", "vedicbackup", "verify", "encrypted")),
        SettingsSearchEntry("Export Notes, Bookmarks & Study Data", "Export Notes, Bookmarks, Highlights, Vocabulary & AI chats", SettingsCategory.BACKUP_RESTORE, listOf("export", "notes", "bookmarks", "highlights", "study", "vocabulary", "json", "markdown", "html")),
        SettingsSearchEntry("Storage Usage Overview", "Inspect corpus DB, user vault, local models & cache footprint", SettingsCategory.BACKUP_RESTORE, listOf("storage", "usage", "size", "database", "disk")),
        SettingsSearchEntry("Animation Intensity", "Full, Subtle or Reduced motion", SettingsCategory.ACCESSIBILITY, AnimationIntensity.entries.map { it.name }),
        SettingsSearchEntry("Reduce Transparency", "Force opaque high-contrast Vedic Silk surfaces", SettingsCategory.ACCESSIBILITY, listOf("transparency", "contrast", "glass", "vedic silk")),
        SettingsSearchEntry("Check for Updates", "Check GitHub Releases, release notes & auto-update checks", SettingsCategory.ABOUT_VEDIC, listOf("update", "updater", "check for updates", "github", "release", "new version", "apk", "download")),
        SettingsSearchEntry("Changelog & Release Notes", "View Vedic version history and recent updates", SettingsCategory.ABOUT_VEDIC, listOf("changelog", "releases", "updates", "version", "history")),
        SettingsSearchEntry("Licences & Provenance", "View app licence, verified text editions & open-source notices", SettingsCategory.ABOUT_VEDIC, listOf("license", "licence", "oss", "open source", "provenance", "legal")),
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
    SettingsCategory.BROWSER_SETTINGS ->
        "Search, start page, toolbar, privacy, tabs & advanced"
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
        if (uiState.localOnlyAiMode) "Local-Only offline mode" else "Providers, API keys, LiteRT-LM & RAG"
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
    SettingsCategory.BACKUP_RESTORE -> "Encrypted vault, granular exports, verification & storage"
    SettingsCategory.ACCESSIBILITY -> buildString {
        append("Motion: ${uiState.themeConfig.animationIntensity.name.lowercase().replaceFirstChar { it.uppercase() }}")
        if (uiState.themeConfig.reduceTransparency) append(" · Opaque mode")
    }
    SettingsCategory.ABOUT_VEDIC -> "v${appMetadata.versionName} (${appMetadata.versionCode})"
}
