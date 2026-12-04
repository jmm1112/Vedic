package com.vedic.app.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.LanguagePreferences
import com.vedic.app.core.model.ReaderPreferences
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserSecurityConfig
import com.vedic.app.core.model.UserThemeConfig
import com.vedic.app.core.model.VedicAppIcon
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.vedicSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vedic_user_settings",
)

@Singleton
class VedicSettingsStore @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val themeConfig: Flow<UserThemeConfig> = context.vedicSettingsDataStore.data.map { prefs ->
        val raw = prefs[KEY_THEME_CONFIG]
        if (raw.isNullOrBlank()) {
            UserThemeConfig()
        } else {
            runCatching { json.decodeFromString<UserThemeConfig>(raw) }
                .getOrDefault(UserThemeConfig())
        }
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
                .getOrDefault(ReaderPreferences())
        }
    }

    val localOnlyAiMode: Flow<Boolean> = context.vedicSettingsDataStore.data.map { prefs ->
        prefs[KEY_LOCAL_ONLY_AI] ?: false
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
            val current = prefs[KEY_THEME_CONFIG]
                ?.let { runCatching { json.decodeFromString<UserThemeConfig>(it) }.getOrNull() }
                ?: UserThemeConfig()
            prefs[KEY_THEME_CONFIG] = json.encodeToString(transform(current))
        }
    }

    suspend fun setDesignStyle(style: DesignStyle) =
        updateThemeConfig { it.copy(designStyle = style) }

    suspend fun setThemePreset(preset: ThemePreset) =
        updateThemeConfig { it.copy(themePreset = preset) }

    suspend fun setAppearanceMode(mode: AppearanceMode) =
        updateThemeConfig { it.copy(appearanceMode = mode) }

    suspend fun setAppIcon(icon: VedicAppIcon) =
        updateThemeConfig { it.copy(selectedAppIcon = icon) }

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
                ?.let { runCatching { json.decodeFromString<ReaderPreferences>(it) }.getOrNull() }
                ?: ReaderPreferences()
            prefs[KEY_READER_PREFS] = json.encodeToString(transform(current))
        }
    }

    fun observeReaderPreferencesFor(scriptureId: String): Flow<Pair<ReaderPreferences, Boolean>> =
        context.vedicSettingsDataStore.data.map { prefs ->
            val globalPrefs = prefs[KEY_READER_PREFS]
                ?.let { runCatching { json.decodeFromString<ReaderPreferences>(it) }.getOrNull() }
                ?: ReaderPreferences()
            val overrides = prefs[KEY_SCRIPTURE_READER_OVERRIDES]
                ?.let { runCatching { json.decodeFromString<Map<String, ReaderPreferences>>(it) }.getOrNull() }
                .orEmpty()
            val specific = overrides[scriptureId]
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
        val KEY_DAILY_VERSE_REMINDER = booleanPreferencesKey("daily_verse_reminder_enabled")
        val KEY_SECURITY_CONFIG = stringPreferencesKey("security_config_json")
    }
}
