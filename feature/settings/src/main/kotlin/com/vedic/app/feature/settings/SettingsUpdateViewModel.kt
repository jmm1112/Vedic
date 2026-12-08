package com.vedic.app.feature.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.AppUpdatePreferences
import com.vedic.app.core.network.update.ReleaseNotes
import com.vedic.app.core.network.update.VedicUpdateCheckResult
import com.vedic.app.core.network.update.VedicUpdateRepository
import com.vedic.app.core.network.update.parseReleaseNotes
import com.vedic.app.feature.widgets.WidgetAndReminderCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Immutable
data class AppUpdateUiState(
    val isChecking: Boolean = false,
    val result: VedicUpdateCheckResult? = null,
    val parsedNotes: ReleaseNotes? = null,
    val preferences: AppUpdatePreferences = AppUpdatePreferences(),
    val statusMessage: String? = null,
)

@HiltViewModel
class SettingsUpdateViewModel @Inject constructor(
    private val updateRepository: VedicUpdateRepository,
    private val settingsStore: VedicSettingsStore,
    private val widgetCoordinator: WidgetAndReminderCoordinator,
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AppUpdateUiState> = combine(
        updateRepository.isChecking,
        updateRepository.latestResult,
        settingsStore.appUpdatePreferences,
        statusMessage,
    ) { checking, result, prefs, message ->
        val notes = (result as? VedicUpdateCheckResult.UpdateAvailable)
            ?.release
            ?.releaseNotesMarkdown
            ?.takeIf { it.isNotBlank() }
            ?.let(::parseReleaseNotes)
        AppUpdateUiState(
            isChecking = checking,
            result = result,
            parsedNotes = notes,
            preferences = prefs,
            statusMessage = message,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUpdateUiState(),
    )

    fun checkIfNeeded(currentVersionName: String) {
        if (updateRepository.isChecking.value || updateRepository.latestResult.value != null) return
        checkNow(currentVersionName)
    }

    fun checkNow(currentVersionName: String) {
        if (updateRepository.isChecking.value) return
        viewModelScope.launch {
            updateRepository.checkForUpdates(currentVersionName = currentVersionName)
        }
    }

    fun setAutoCheckEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.updateAppUpdatePreferences { it.copy(autoCheckEnabled = enabled) }
            widgetCoordinator.syncAppUpdateCheckSchedule(enabled)
            statusMessage.value = if (enabled) {
                "Automatic update checks enabled (daily on Wi-Fi/mobile data)."
            } else {
                "Automatic update checks paused. You can still check manually anytime."
            }
        }
    }

    fun setIncludePreReleases(enabled: Boolean, currentVersionName: String) {
        viewModelScope.launch {
            settingsStore.updateAppUpdatePreferences { it.copy(includePreReleases = enabled) }
            updateRepository.checkForUpdates(
                currentVersionName = currentVersionName,
                includePreReleasesOverride = enabled,
            )
        }
    }

    fun skipCurrentRelease() {
        val available = updateRepository.latestResult.value as? VedicUpdateCheckResult.UpdateAvailable ?: return
        viewModelScope.launch {
            updateRepository.skipVersion(available.release.tagName)
            statusMessage.value = "Skipped v${available.release.versionName}. You won't be reminded for this release."
        }
    }

    fun clearSkippedVersion() {
        viewModelScope.launch {
            updateRepository.clearSkippedVersion()
            statusMessage.value = "Skipped version cleared."
        }
    }

    fun dismissStatusMessage() {
        statusMessage.value = null
    }
}
