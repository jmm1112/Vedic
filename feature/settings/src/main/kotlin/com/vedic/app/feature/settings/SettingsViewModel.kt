package com.vedic.app.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DecorativeMandalaStyle
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.LanguageCoverageEntry
import com.vedic.app.core.model.LanguagePreferences
import com.vedic.app.core.model.NavigationBarStyle
import com.vedic.app.core.model.ReaderMode
import com.vedic.app.core.model.ReaderPreferences
import com.vedic.app.core.model.ReadingSurfaceTheme
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserSecurityConfig
import com.vedic.app.core.model.UserThemeConfig
import com.vedic.app.core.model.VedicAppIcon
import com.vedic.app.data.scripture.LanguageCoverageResolver
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.ScriptureRepository
import com.vedic.app.feature.widgets.WidgetAndReminderCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val themeConfig: UserThemeConfig = UserThemeConfig(),
    val securityConfig: UserSecurityConfig = UserSecurityConfig(),
    val languagePreferences: LanguagePreferences = LanguagePreferences(),
    val readerPreferences: ReaderPreferences = ReaderPreferences(),
    val localOnlyAiMode: Boolean = false,
    val dailyVerseReminderEnabled: Boolean = false,
    val languageCoverageMatrix: List<LanguageCoverageEntry> = emptyList(),
    val statusBanner: String? = null,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsStore: VedicSettingsStore,
    private val appIconManager: AppIconManager,
    private val widgetCoordinator: WidgetAndReminderCoordinator,
    scriptureRepository: ScriptureRepository,
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<SettingsUiState> = combine(
        settingsStore.themeConfig,
        settingsStore.securityConfig,
        settingsStore.languagePreferences,
        settingsStore.readerPreferences,
        settingsStore.localOnlyAiMode,
        settingsStore.dailyVerseReminderEnabled,
        scriptureRepository.observeBundledScriptures(),
        statusMessage,
    ) { values ->
        val langPrefs = values[2] as LanguagePreferences
        val scriptures = values[6] as List<ScriptureDetailModel>
        val installedTranslationLangs = setOf("en", "sa")
        SettingsUiState(
            themeConfig = values[0] as UserThemeConfig,
            securityConfig = values[1] as UserSecurityConfig,
            languagePreferences = langPrefs,
            readerPreferences = values[3] as ReaderPreferences,
            localOnlyAiMode = values[4] as Boolean,
            dailyVerseReminderEnabled = values[5] as Boolean,
            languageCoverageMatrix = LanguageCoverageResolver.resolveGlobalLanguageMatrix(
                prefs = langPrefs,
                installedScriptures = scriptures,
                installedTranslationLangs = installedTranslationLangs,
            ),
            statusBanner = values[7] as String?,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun selectDesignStyle(style: DesignStyle) {
        viewModelScope.launch {
            settingsStore.setDesignStyle(style)
        }
    }

    fun selectNavigationBarStyle(style: NavigationBarStyle) {
        viewModelScope.launch {
            settingsStore.setNavigationBarStyle(style)
        }
    }

    fun setNavBarHideOnScroll(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setNavBarHideOnScroll(enabled)
        }
    }

    fun setNavBarSelectedLabelBesideIcon(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setNavBarSelectedLabelBesideIcon(enabled)
        }
    }

    fun setAmoledDarkEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setAmoledDarkEnabled(enabled)
        }
    }

    fun setDecorativeMandalaEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setDecorativeMandalaEnabled(enabled)
        }
    }

    fun setDecorativeMandalaStyle(style: DecorativeMandalaStyle) {
        viewModelScope.launch {
            settingsStore.setDecorativeMandalaStyle(style)
        }
    }

    fun selectReaderMode(mode: ReaderMode) {
        viewModelScope.launch {
            settingsStore.updateReaderPreferences { it.copy(readerMode = mode) }
        }
    }

    fun setReaderSanskritFontSize(sp: Float) {
        viewModelScope.launch {
            settingsStore.updateReaderPreferences { it.copy(sanskritFontSizeSp = sp.coerceIn(16f, 40f)) }
        }
    }

    fun setReaderTranslationFontSize(sp: Float) {
        viewModelScope.launch {
            settingsStore.updateReaderPreferences { it.copy(translationFontSizeSp = sp.coerceIn(12f, 28f)) }
        }
    }

    fun setReaderLineHeight(multiplier: Float) {
        viewModelScope.launch {
            settingsStore.updateReaderPreferences { it.copy(lineHeightMultiplier = multiplier.coerceIn(1.2f, 2.2f)) }
        }
    }

    fun setReaderSerifSanskrit(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.updateReaderPreferences { it.copy(useSerifForSanskrit = enabled) }
        }
    }

    fun setReaderSerifTranslation(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.updateReaderPreferences { it.copy(useSerifForTranslation = enabled) }
        }
    }

    fun refreshWidgetsNow() {
        viewModelScope.launch {
            widgetCoordinator.refreshWidgets()
            statusMessage.value = "Home screen widgets refreshed"
        }
    }

    fun selectThemePreset(preset: ThemePreset) {
        viewModelScope.launch {
            settingsStore.setThemePreset(preset)
        }
    }

    fun selectAppearanceMode(mode: AppearanceMode) {
        viewModelScope.launch {
            settingsStore.setAppearanceMode(mode)
        }
    }

    fun selectReadingSurfaceTheme(surface: ReadingSurfaceTheme) {
        viewModelScope.launch {
            settingsStore.setReadingSurfaceTheme(surface)
            settingsStore.updateReaderPreferences { it.copy(readingSurfaceTheme = surface) }
        }
    }

    fun setCustomSeedArgb(argb: Long) {
        viewModelScope.launch {
            settingsStore.updateThemeConfig {
                it.copy(
                    themePreset = ThemePreset.CUSTOM,
                    customSeedArgb = argb,
                )
            }
        }
    }

    fun setCustomSeedHex(rawHex: String): Boolean {
        val cleaned = rawHex.trim().removePrefix("#").removePrefix("0x").removePrefix("0X")
        if (cleaned.length != 6 && cleaned.length != 8) return false
        val parsed = cleaned.toLongOrNull(16) ?: return false
        val fullArgb = if (cleaned.length == 6) (0xFF000000L or parsed) else parsed
        setCustomSeedArgb(fullArgb)
        return true
    }

    fun setAnimationIntensity(intensity: AnimationIntensity) {
        viewModelScope.launch {
            settingsStore.updateThemeConfig { it.copy(animationIntensity = intensity) }
        }
    }

    fun setReduceTransparency(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.updateThemeConfig { it.copy(reduceTransparency = enabled) }
        }
    }

    fun selectAppIcon(icon: VedicAppIcon) {
        viewModelScope.launch {
            settingsStore.setAppIcon(icon)
            runCatching { appIconManager.applyAppIcon(icon) }
                .onSuccess {
                    statusMessage.value = "App icon updated to ${icon.displayName}. Your launcher may take a few seconds to refresh."
                }
                .onFailure {
                    statusMessage.value = "Saved ${icon.displayName}, but launcher alias update failed."
                }
        }
    }

    fun setLocalOnlyAiMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setLocalOnlyAiMode(enabled)
        }
    }

    fun setDailyVerseReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setDailyVerseReminderEnabled(enabled)
            widgetCoordinator.setDailyVerseReminderEnabled(enabled)
            widgetCoordinator.refreshWidgets()
            statusMessage.value = if (enabled) {
                "Daily Verse reminder scheduled via WorkManager."
            } else {
                "Daily Verse reminder disabled."
            }
        }
    }

    fun setBiometricLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.updateSecurityConfig { it.copy(biometricLockEnabled = enabled) }
        }
    }

    fun setScreenCaptureLockEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.updateSecurityConfig { it.copy(screenCaptureLockEnabled = enabled) }
        }
    }

    fun dismissBanner() {
        statusMessage.value = null
    }

    fun setUiLanguage(code: String) {
        viewModelScope.launch {
            settingsStore.updateLanguagePreferences { it.copy(uiLanguageCode = code) }
        }
    }

    fun setOriginalScript(script: ScriptOption) {
        viewModelScope.launch {
            settingsStore.updateLanguagePreferences { it.copy(originalDisplayScriptCode = script.code) }
        }
    }

    fun setPrimaryTranslationLanguage(code: String) {
        viewModelScope.launch {
            settingsStore.updateLanguagePreferences { it.copy(primaryTranslationLanguageCode = code) }
        }
    }

    fun toggleSecondaryTranslationLanguage(code: String) {
        viewModelScope.launch {
            settingsStore.updateLanguagePreferences { prefs ->
                val updated = prefs.secondaryTranslationLanguageCodes.toMutableList()
                if (code in updated) updated.remove(code) else updated.add(code)
                prefs.copy(secondaryTranslationLanguageCodes = updated)
            }
        }
    }

    fun setExplanationLanguage(code: String) {
        viewModelScope.launch {
            settingsStore.updateLanguagePreferences { it.copy(explanationLanguageCode = code) }
        }
    }

    fun setAiResponseLanguage(code: String) {
        viewModelScope.launch {
            settingsStore.updateLanguagePreferences { it.copy(aiResponseLanguageCode = code) }
        }
    }

    fun setAudioLanguage(code: String) {
        viewModelScope.launch {
            settingsStore.updateLanguagePreferences { it.copy(audioLanguageCode = code) }
        }
    }
}
