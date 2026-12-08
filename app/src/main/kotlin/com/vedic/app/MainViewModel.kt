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
import com.vedic.app.data.notes.NotesRepository
import com.vedic.app.data.scripture.BundledCorpusBootstrapper
import com.vedic.app.data.scripture.CorpusBootstrapState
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
    val bootstrapState: CorpusBootstrapState = CorpusBootstrapState.Idle,
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val settingsStore: VedicSettingsStore,
    private val corpusBootstrapper: BundledCorpusBootstrapper,
    private val notesRepository: NotesRepository,
) : ViewModel() {

    init {
        viewModelScope.launch {
            settingsStore.migrateDefaultsToAetherPrismAndModernNavOnce()
            corpusBootstrapper.ensureBundledScripturesReady()
        }
    }

    val uiState: StateFlow<AppShellUiState> = combine(
        settingsStore.themeConfig,
        settingsStore.languagePreferences,
        settingsStore.localOnlyAiMode,
        settingsStore.securityConfig,
        corpusBootstrapper.state,
    ) { themeConfig, langPrefs, localOnlyAi, securityConfig, bootstrap ->
        AppShellUiState(
            themeConfig = themeConfig,
            languagePreferences = langPrefs,
            localOnlyAiMode = localOnlyAi,
            securityConfig = securityConfig,
            bootstrapState = bootstrap,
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

    fun saveWebPageToNote(
        title: String,
        url: String,
        excerpt: String,
        onSaved: (noteId: String) -> Unit,
    ) {
        viewModelScope.launch {
            val cleanTitle = title.trim().ifBlank { "Web Reference" }.take(120)
            val body = buildString {
                appendLine("**Source:** [$cleanTitle]($url)")
                appendLine()
                if (excerpt.isNotBlank()) {
                    appendLine("### Saved Excerpt")
                    excerpt.trim().lines().filter { it.isNotBlank() }.forEach { line ->
                        appendLine("> $line")
                    }
                    appendLine()
                }
                appendLine("---")
                appendLine("Saved from Vedic In-App Browser.")
            }.trim()
            val id = notesRepository.saveNote(
                noteId = null,
                title = cleanTitle,
                markdownBody = body,
                aiAssistedSummary = "Web reference: $url",
                notebookId = null,
                tags = listOf("web-clip", "research"),
                isPinned = false,
                saveVersionSnapshot = true,
            )
            onSaved(id)
        }
    }
}
