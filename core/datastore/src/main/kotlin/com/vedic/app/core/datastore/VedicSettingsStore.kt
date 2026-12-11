package com.vedic.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vedic.app.core.model.AppUpdatePreferences
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.LanguagePreferences
import com.vedic.app.core.model.NavigationBarStyle
import com.vedic.app.core.model.ReaderPreferences
import com.vedic.app.core.model.ReaderSectionType
import com.vedic.app.core.model.ReadingSurfaceTheme
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserSecurityConfig
import com.vedic.app.core.model.UserThemeConfig
import com.vedic.app.core.model.VedicAppIcon
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

private val Context.vedicSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vedic_user_settings",
)

private val legacyMigrationJson = Json {
    ignoreUnknownKeys = true
    encodeDefaults = true
}

/**
 * Migrates stored legacy `UserThemeConfig` JSON safely without losing user preferences:
 * - Maps deprecated `AppearanceMode.AMOLED_BLACK` -> `AppearanceMode.DARK` + `amoledDarkEnabled = true`.
 * - Preserves `NavigationBarStyle.MODERN` when upgrading pre-decoupling Glass configurations.
 */
fun migrateLegacyThemeConfigJson(
    raw: String?,
    json: Json = legacyMigrationJson,
): UserThemeConfig {
    if (raw.isNullOrBlank()) return UserThemeConfig()
    val obj = runCatching { json.parseToJsonElement(raw) as? JsonObject }.getOrNull()
        ?: return runCatching { json.decodeFromString<UserThemeConfig>(raw) }.getOrDefault(UserThemeConfig())

    val mutable = obj.toMutableMap()
    val storedMode = mutable["appearanceMode"]?.jsonPrimitive?.contentOrNull
    if (storedMode == "AMOLED_BLACK") {
        mutable["appearanceMode"] = JsonPrimitive(AppearanceMode.DARK.name)
        mutable["amoledDarkEnabled"] = JsonPrimitive(true)
    }
    if (!mutable.containsKey("navigationBarStyle")) {
        val storedStyle = mutable["designStyle"]?.jsonPrimitive?.contentOrNull
        if (storedStyle == DesignStyle.MATERIAL_EXPRESSIVE.name) {
            mutable["navigationBarStyle"] = JsonPrimitive(NavigationBarStyle.CLASSIC.name)
        } else if (storedStyle == DesignStyle.LIQUID_GLASS.name || storedStyle == DesignStyle.FROSTED_GLASS.name) {
            mutable["navigationBarStyle"] = JsonPrimitive(NavigationBarStyle.MODERN.name)
        }
    }
    return runCatching {
        json.decodeFromJsonElement<UserThemeConfig>(JsonObject(mutable))
    }.getOrDefault(UserThemeConfig())
}

private val LEGACY_DEFAULT_READER_SECTION_ORDER: List<ReaderSectionType> = listOf(
    ReaderSectionType.VERSE_HEADER,
    ReaderSectionType.CONTEXTUAL_ARTWORK,
    ReaderSectionType.ORIGINAL_TEXT,
    ReaderSectionType.TRANSLITERATION,
    ReaderSectionType.WORD_BY_WORD,
    ReaderSectionType.PRIMARY_TRANSLATION,
    ReaderSectionType.SECONDARY_TRANSLATIONS,
    ReaderSectionType.SIMPLE_MEANING,
    ReaderSectionType.PRACTICAL_EXAMPLES,
    ReaderSectionType.DETAILED_EXPLANATION,
    ReaderSectionType.CHAPTER_CONTEXT,
    ReaderSectionType.HISTORICAL_CONTEXT,
    ReaderSectionType.TRADITIONAL_COMMENTARIES,
    ReaderSectionType.CROSS_REFERENCES,
    ReaderSectionType.PERSONAL_NOTES,
    ReaderSectionType.AUDIO_AI_ACTIONS,
)

/**
 * Upgrades unmodified legacy default Reader preferences cleanly to the updated section order
 * (placing Language & Script Support directly after Transliteration) and balanced line-height,
 * while preserving any custom user-reordered section list untouched.
 */
fun migrateLegacyReaderPreferences(prefs: ReaderPreferences): ReaderPreferences {
    val upgradedOrder = if (prefs.sectionOrder == LEGACY_DEFAULT_READER_SECTION_ORDER) {
        ReaderSectionType.entries
    } else {
        prefs.sectionOrder
    }
    return prefs.copy(sectionOrder = upgradedOrder)
}

@Singleton
class VedicSettingsStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val json = legacyMigrationJson

    val themeConfig: Flow<UserThemeConfig> = context.vedicSettingsDataStore.data.map { prefs ->
        migrateLegacyThemeConfigJson(prefs[KEY_THEME_CONFIG], json)
    }

    val languagePreferences: Flow<LanguagePreferences> = context.vedicSettingsDataStore.data.map { prefs ->
        val raw = prefs[KEY_LANGUAGE_PREFS]
        if (raw.isNullOrBlank()) {
            LanguagePreferences()
        } else {
            runCatching { json.decodeFromString<LanguagePreferences>(raw) }
                .getOrDefault(LanguagePreferences())
        }
    }

    val readerPreferences: Flow<ReaderPreferences> = context.vedicSettingsDataStore.data.map { prefs ->
        val raw = prefs[KEY_READER_PREFS]
        if (raw.isNullOrBlank()) {
            ReaderPreferences()
        } else {
            runCatching { json.decodeFromString<ReaderPreferences>(raw) }
                .map(::migrateLegacyReaderPreferences)
                .getOrDefault(ReaderPreferences())
        }
    }

    val localOnlyAiMode: Flow<Boolean> = context.vedicSettingsDataStore.data.map { prefs ->
        prefs[KEY_LOCAL_ONLY_AI] ?: false
    }

    val cloudAiPrivacyConsentAccepted: Flow<Boolean> = context.vedicSettingsDataStore.data.map { prefs ->
        prefs[KEY_CLOUD_AI_CONSENT_ACCEPTED] ?: false
    }

    val dailyVerseReminderEnabled: Flow<Boolean> = context.vedicSettingsDataStore.data.map { prefs ->
        prefs[KEY_DAILY_VERSE_REMINDER] ?: false
    }

    val securityConfig: Flow<UserSecurityConfig> = context.vedicSettingsDataStore.data.map { prefs ->
        val raw = prefs[KEY_SECURITY_CONFIG]
        if (raw.isNullOrBlank()) {
            UserSecurityConfig()
        } else {
            runCatching { json.decodeFromString<UserSecurityConfig>(raw) }
                .getOrDefault(UserSecurityConfig())
        }
    }

    val aiInferencePreferences: Flow<com.vedic.app.core.model.AiInferencePreferences> =
        context.vedicSettingsDataStore.data.map { prefs ->
            val raw = prefs[KEY_AI_INFERENCE_PREFS]
            if (raw.isNullOrBlank()) {
                com.vedic.app.core.model.AiInferencePreferences()
            } else {
                runCatching { json.decodeFromString<com.vedic.app.core.model.AiInferencePreferences>(raw) }
                    .getOrDefault(com.vedic.app.core.model.AiInferencePreferences())
            }
        }

    val bundledCorpusBootstrapVersion: Flow<String?> = context.vedicSettingsDataStore.data.map { prefs ->
        prefs[KEY_CORPUS_BOOTSTRAP_VERSION]
    }

    val appUpdatePreferences: Flow<AppUpdatePreferences> = context.vedicSettingsDataStore.data.map { prefs ->
        val raw = prefs[KEY_APP_UPDATE_PREFS]
        if (raw.isNullOrBlank()) {
            AppUpdatePreferences()
        } else {
            runCatching { json.decodeFromString<AppUpdatePreferences>(raw) }
                .getOrDefault(AppUpdatePreferences())
        }
    }

    suspend fun updateAppUpdatePreferences(
        transform: (AppUpdatePreferences) -> AppUpdatePreferences,
    ) {
        context.vedicSettingsDataStore.edit { prefs ->
            val current = prefs[KEY_APP_UPDATE_PREFS]
                ?.let { runCatching { json.decodeFromString<AppUpdatePreferences>(it) }.getOrNull() }
                ?: AppUpdatePreferences()
            prefs[KEY_APP_UPDATE_PREFS] = json.encodeToString(transform(current))
        }
    }

    suspend fun setBundledCorpusBootstrapVersion(version: String) {
        context.vedicSettingsDataStore.edit { prefs ->
            prefs[KEY_CORPUS_BOOTSTRAP_VERSION] = version
        }
    }

    suspend fun updateAiInferencePreferences(
        transform: (com.vedic.app.core.model.AiInferencePreferences) -> com.vedic.app.core.model.AiInferencePreferences,
    ) {
        context.vedicSettingsDataStore.edit { prefs ->
            val current = prefs[KEY_AI_INFERENCE_PREFS]
                ?.let { runCatching { json.decodeFromString<com.vedic.app.core.model.AiInferencePreferences>(it) }.getOrNull() }
                ?: com.vedic.app.core.model.AiInferencePreferences()
            prefs[KEY_AI_INFERENCE_PREFS] = json.encodeToString(transform(current))
        }
    }

    suspend fun updateSecurityConfig(transform: (UserSecurityConfig) -> UserSecurityConfig) {
        context.vedicSettingsDataStore.edit { prefs ->
            val current = prefs[KEY_SECURITY_CONFIG]
                ?.let { runCatching { json.decodeFromString<UserSecurityConfig>(it) }.getOrNull() }
                ?: UserSecurityConfig()
            prefs[KEY_SECURITY_CONFIG] = json.encodeToString(transform(current))
        }
    }

    suspend fun updateThemeConfig(transform: (UserThemeConfig) -> UserThemeConfig) {
        context.vedicSettingsDataStore.edit { prefs ->
            val current = migrateLegacyThemeConfigJson(prefs[KEY_THEME_CONFIG], json)
            prefs[KEY_THEME_CONFIG] = json.encodeToString(transform(current))
        }
    }

    /**
     * One-time upgrade for existing installations still sitting on the previous default pair
     * (Vedic Silk + Classic) so they receive the new Aether Prism + Modern Navigation Bar default,
     * while permanently honoring any subsequent user choice (including switching back).
     */
    suspend fun migrateDefaultsToAetherPrismAndModernNavOnce() {
        context.vedicSettingsDataStore.edit { prefs ->
            if (prefs[KEY_AETHER_MODERN_DEFAULT_MIGRATED] == true) return@edit
            val raw = prefs[KEY_THEME_CONFIG]
            if (!raw.isNullOrBlank()) {
                val current = migrateLegacyThemeConfigJson(raw, json)
                if (
                    current.designStyle == DesignStyle.MATERIAL_EXPRESSIVE &&
                    current.navigationBarStyle == NavigationBarStyle.CLASSIC
                ) {
                    prefs[KEY_THEME_CONFIG] = json.encodeToString(
                        current.copy(
                            designStyle = DesignStyle.LIQUID_GLASS,
                            navigationBarStyle = NavigationBarStyle.MODERN,
                        ),
                    )
                }
            }
            prefs[KEY_AETHER_MODERN_DEFAULT_MIGRATED] = true
        }
    }

    /**
     * One-time v0.0.2 upgrade enabling the Vedic Browser navigation bar tab by default
     * while permanently preserving any subsequent user toggle in Design & Navigation.
     */
    suspend fun migrateDefaultsForBrowserTabOnV002Once() {
        context.vedicSettingsDataStore.edit { prefs ->
            if (prefs[KEY_BROWSER_TAB_DEFAULT_V002_MIGRATED] == true) return@edit
            val raw = prefs[KEY_THEME_CONFIG]
            if (!raw.isNullOrBlank()) {
                val current = migrateLegacyThemeConfigJson(raw, json)
                if (!current.showResearchBrowserInNavBar) {
                    prefs[KEY_THEME_CONFIG] = json.encodeToString(
                        current.copy(showResearchBrowserInNavBar = true),
                    )
                }
            }
            prefs[KEY_BROWSER_TAB_DEFAULT_V002_MIGRATED] = true
        }
    }

    suspend fun setDesignStyle(style: DesignStyle) =
        updateThemeConfig { it.copy(designStyle = style) }

    suspend fun setNavigationBarStyle(style: NavigationBarStyle) =
        updateThemeConfig { it.copy(navigationBarStyle = style) }

    suspend fun setNavBarHideOnScroll(enabled: Boolean) =
        updateThemeConfig { it.copy(navBarHideOnScroll = enabled) }

    suspend fun setNavBarSelectedLabelBesideIcon(enabled: Boolean) =
        updateThemeConfig { it.copy(navBarSelectedLabelBesideIcon = enabled) }

    suspend fun setShowResearchBrowserInNavBar(enabled: Boolean) =
        updateThemeConfig { it.copy(showResearchBrowserInNavBar = enabled) }

    suspend fun setThemePreset(preset: ThemePreset) =
        updateThemeConfig { it.copy(themePreset = preset) }

    suspend fun setAppearanceMode(mode: AppearanceMode) =
        updateThemeConfig { it.copy(appearanceMode = mode) }

    suspend fun setAmoledDarkEnabled(enabled: Boolean) =
        updateThemeConfig { it.copy(amoledDarkEnabled = enabled) }

    suspend fun setReadingSurfaceTheme(theme: ReadingSurfaceTheme) =
        updateThemeConfig { it.copy(readingSurfaceTheme = theme) }

    suspend fun setDecorativeMandalaEnabled(enabled: Boolean) =
        updateThemeConfig { it.copy(decorativeMandalaEnabled = enabled) }

    suspend fun setDecorativeMandalaStyle(style: com.vedic.app.core.model.DecorativeMandalaStyle) =
        updateThemeConfig { it.copy(decorativeMandalaStyle = style) }

    suspend fun setAppIcon(icon: VedicAppIcon) =
        updateThemeConfig { it.copy(selectedAppIcon = icon) }

    suspend fun setSyncThemeAndAppIcon(enabled: Boolean) =
        updateThemeConfig { it.copy(syncThemeAndAppIcon = enabled) }

    suspend fun updateLanguagePreferences(transform: (LanguagePreferences) -> LanguagePreferences) {
        context.vedicSettingsDataStore.edit { prefs ->
            val current = prefs[KEY_LANGUAGE_PREFS]
                ?.let { runCatching { json.decodeFromString<LanguagePreferences>(it) }.getOrNull() }
                ?: LanguagePreferences()
            prefs[KEY_LANGUAGE_PREFS] = json.encodeToString(transform(current))
        }
    }

    suspend fun updateReaderPreferences(transform: (ReaderPreferences) -> ReaderPreferences) {
        context.vedicSettingsDataStore.edit { prefs ->
            val current = prefs[KEY_READER_PREFS]
                ?.let { runCatching { json.decodeFromString<ReaderPreferences>(it) }.map(::migrateLegacyReaderPreferences).getOrNull() }
                ?: ReaderPreferences()
            prefs[KEY_READER_PREFS] = json.encodeToString(transform(current))
        }
    }

    fun observeReaderPreferencesFor(scriptureId: String): Flow<Pair<ReaderPreferences, Boolean>> =
        context.vedicSettingsDataStore.data.map { prefs ->
            val globalPrefs = prefs[KEY_READER_PREFS]
                ?.let { runCatching { json.decodeFromString<ReaderPreferences>(it) }.map(::migrateLegacyReaderPreferences).getOrNull() }
                ?: ReaderPreferences()
            val overrides = prefs[KEY_SCRIPTURE_READER_OVERRIDES]
                ?.let { runCatching { json.decodeFromString<Map<String, ReaderPreferences>>(it) }.getOrNull() }
                .orEmpty()
            val specific = overrides[scriptureId]?.let(::migrateLegacyReaderPreferences)
            if (specific != null) specific to true else globalPrefs to false
        }

    suspend fun updateReaderPreferencesFor(
        scriptureId: String,
        useScriptureOverride: Boolean,
        transform: (ReaderPreferences) -> ReaderPreferences,
    ) {
        if (!useScriptureOverride) {
            updateReaderPreferences(transform)
            return
        }
        context.vedicSettingsDataStore.edit { prefs ->
            val globalPrefs = prefs[KEY_READER_PREFS]
                ?.let { runCatching { json.decodeFromString<ReaderPreferences>(it) }.getOrNull() }
                ?: ReaderPreferences()
            val overrides = prefs[KEY_SCRIPTURE_READER_OVERRIDES]
                ?.let { runCatching { json.decodeFromString<Map<String, ReaderPreferences>>(it) }.getOrNull() }
                ?.toMutableMap()
                ?: mutableMapOf()
            val base = overrides[scriptureId] ?: globalPrefs
            overrides[scriptureId] = transform(base)
            prefs[KEY_SCRIPTURE_READER_OVERRIDES] = json.encodeToString(overrides)
        }
    }

    suspend fun clearScriptureOverride(scriptureId: String) {
        context.vedicSettingsDataStore.edit { prefs ->
            val overrides = prefs[KEY_SCRIPTURE_READER_OVERRIDES]
                ?.let { runCatching { json.decodeFromString<Map<String, ReaderPreferences>>(it) }.getOrNull() }
                ?.toMutableMap()
                ?: return@edit
            overrides.remove(scriptureId)
            prefs[KEY_SCRIPTURE_READER_OVERRIDES] = json.encodeToString(overrides)
        }
    }

    suspend fun setLocalOnlyAiMode(enabled: Boolean) {
        context.vedicSettingsDataStore.edit { prefs ->
            prefs[KEY_LOCAL_ONLY_AI] = enabled
        }
    }

    suspend fun setCloudAiPrivacyConsentAccepted(accepted: Boolean) {
        context.vedicSettingsDataStore.edit { prefs ->
            prefs[KEY_CLOUD_AI_CONSENT_ACCEPTED] = accepted
        }
    }

    suspend fun setDailyVerseReminderEnabled(enabled: Boolean) {
        context.vedicSettingsDataStore.edit { prefs ->
            prefs[KEY_DAILY_VERSE_REMINDER] = enabled
        }
    }

    private companion object {
        val KEY_THEME_CONFIG = stringPreferencesKey("theme_config_json")
        val KEY_LANGUAGE_PREFS = stringPreferencesKey("language_prefs_json")
        val KEY_READER_PREFS = stringPreferencesKey("reader_prefs_json")
        val KEY_SCRIPTURE_READER_OVERRIDES = stringPreferencesKey("scripture_reader_overrides_json")
        val KEY_LOCAL_ONLY_AI = booleanPreferencesKey("local_only_ai_mode")
        val KEY_CLOUD_AI_CONSENT_ACCEPTED = booleanPreferencesKey("cloud_ai_privacy_consent_accepted")
        val KEY_DAILY_VERSE_REMINDER = booleanPreferencesKey("daily_verse_reminder_enabled")
        val KEY_SECURITY_CONFIG = stringPreferencesKey("security_config_json")
        val KEY_AI_INFERENCE_PREFS = stringPreferencesKey("ai_inference_prefs_json")
        val KEY_CORPUS_BOOTSTRAP_VERSION = stringPreferencesKey("corpus_bootstrap_version")
        val KEY_AETHER_MODERN_DEFAULT_MIGRATED = booleanPreferencesKey("aether_modern_default_migrated_v1")
        val KEY_BROWSER_TAB_DEFAULT_V002_MIGRATED = booleanPreferencesKey("browser_tab_default_v002_migrated")
        val KEY_APP_UPDATE_PREFS = stringPreferencesKey("app_update_prefs_json")
    }
}
