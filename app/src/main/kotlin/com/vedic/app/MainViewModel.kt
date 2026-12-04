package com.vedic.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.AnimationIntensity
import com.vedic.app.core.model.AppearanceMode
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.core.model.LanguagePreferences
import com.vedic.app.core.model.ThemePreset
import com.vedic.app.core.model.UserSecurityConfig
import com.vedic.app.core.model.UserThemeConfig
import com.vedic.app.core.model.VedicAppIcon
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppShellUiState(
    val themeConfig: UserThemeConfig = UserThemeConfig(),
    val languagePreferences: LanguagePreferences = LanguagePreferences(),
    val localOnlyAiMode: Boolean = false,
    val securityConfig: UserSecurityConfig = UserSecurityConfig(),
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsStore: VedicSettingsStore,
) : ViewModel() {

    val uiState: StateFlow<AppShellUiState> = combine(
        settingsStore.themeConfig,
        settingsStore.languagePreferences,
        settingsStore.localOnlyAiMode,
        settingsStore.securityConfig,
    ) { themeConfig, langPrefs, localOnlyAi, securityConfig ->
        AppShellUiState(
            themeConfig = themeConfig,
            languagePreferences = langPrefs,
            localOnlyAiMode = localOnlyAi,
            securityConfig = securityConfig,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppShellUiState(),
    )

    fun selectDesignStyle(style: DesignStyle) {
        viewModelScope.launch {
            settingsStore.setDesignStyle(style)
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

    fun setAnimationIntensity(intensity: AnimationIntensity) {
        viewModelScope.launch {
            settingsStore.updateThemeConfig { it.copy(animationIntensity = intensity) }
        }
    }

    fun setSelectedAppIcon(icon: VedicAppIcon) {
        viewModelScope.launch {
            settingsStore.setAppIcon(icon)
        }
    }

    fun setReduceTransparency(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.updateThemeConfig { it.copy(reduceTransparency = enabled) }
        }
    }

    fun setLocalOnlyAiMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setLocalOnlyAiMode(enabled)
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
}
