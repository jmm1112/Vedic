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

    suspend fun setLocalOnlyAiMode(enabled: Boolean) {
        context.vedicSettingsDataStore.edit { prefs ->
            prefs[KEY_LOCAL_ONLY_AI] = enabled
        }
    }

    private companion object {
        val KEY_THEME_CONFIG = stringPreferencesKey("theme_config_json")
        val KEY_LANGUAGE_PREFS = stringPreferencesKey("language_prefs_json")
        val KEY_READER_PREFS = stringPreferencesKey("reader_prefs_json")
        val KEY_LOCAL_ONLY_AI = booleanPreferencesKey("local_only_ai_mode")
    }
}
