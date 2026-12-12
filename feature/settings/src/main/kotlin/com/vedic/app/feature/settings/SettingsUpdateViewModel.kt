package com.vedic.app.feature.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.AppUpdatePreferences
import com.vedic.app.core.network.update.ReleaseNotes
import com.vedic.app.core.network.update.VedicUpdateCheckResult
import com.vedic.app.core.network.update.VedicUpdateApk
import com.vedic.app.core.network.update.VedicUpdateRepository
import com.vedic.app.core.network.update.parseReleaseNotes
import com.vedic.app.feature.widgets.WidgetAndReminderCoordinator
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Immutable
data class AppUpdateUiState(
    val isChecking: Boolean = false,
    val result: VedicUpdateCheckResult? = null,
    val parsedNotes: ReleaseNotes? = null,
    val preferences: AppUpdatePreferences = AppUpdatePreferences(),
    val statusMessage: String? = null,
    val download: AppUpdateDownload? = null,
)

enum class AppUpdateDownloadStage { WAITING, DOWNLOADING, VERIFYING, READY, FAILED }

@Immutable
data class AppUpdateDownload(
    val id: UUID,
    val releaseTag: String,
    val stage: AppUpdateDownloadStage,
    val receivedBytes: Long = 0,
    val totalBytes: Long = -1,
    val error: String? = null,
) {
    val isActive: Boolean
        get() = stage == AppUpdateDownloadStage.WAITING || stage == AppUpdateDownloadStage.DOWNLOADING ||
            stage == AppUpdateDownloadStage.VERIFYING
}

@HiltViewModel
class SettingsUpdateViewModel @Inject constructor(
    private val updateRepository: VedicUpdateRepository,
    private val settingsStore: VedicSettingsStore,
    private val widgetCoordinator: WidgetAndReminderCoordinator,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)
    private val workManager = WorkManager.getInstance(context)
    private val releaseWithNotes = updateRepository.latestResult.map { result ->
        val notes = (result as? VedicUpdateCheckResult.UpdateAvailable)
            ?.release?.releaseNotesMarkdown?.takeIf { it.isNotBlank() }?.let(::parseReleaseNotes)
        result to notes
    }
    private val updateDownload = workManager.getWorkInfosForUniqueWorkFlow(VedicUpdateDownloadWorker.WORK_NAME)
        .map { workInfos -> withContext(Dispatchers.IO) { updateDownloadState(workInfos) } }

    val uiState: StateFlow<AppUpdateUiState> = combine(
        updateRepository.isChecking,
        releaseWithNotes,
        settingsStore.appUpdatePreferences,
        statusMessage,
        updateDownload,
    ) { checking, release, prefs, message, download ->
        val (result, notes) = release
        AppUpdateUiState(
            isChecking = checking,
            result = result,
            parsedNotes = notes,
            preferences = prefs,
            statusMessage = message,
            download = download,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AppUpdateUiState(),
    )

    fun downloadUpdate(apk: VedicUpdateApk) {
        statusMessage.value = null
        val request = OneTimeWorkRequestBuilder<VedicUpdateDownloadWorker>()
            .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
            .setInputData(
                workDataOf(
                    VedicUpdateDownloadWorker.KEY_TAG to apk.releaseTag,
                    VedicUpdateDownloadWorker.KEY_URL to apk.url,
                    VedicUpdateDownloadWorker.KEY_DIGEST to apk.sha256,
                    VedicUpdateDownloadWorker.KEY_TOTAL to apk.sizeBytes,
                ),
            )
            .addTag(VedicUpdateDownloadWorker.RELEASE_TAG_PREFIX + apk.releaseTag)
            .build()
        workManager.enqueueUniqueWork(VedicUpdateDownloadWorker.WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }

    fun cancelDownload() {
        workManager.cancelUniqueWork(VedicUpdateDownloadWorker.WORK_NAME)
    }

    fun installUpdate(download: AppUpdateDownload, launch: (Intent) -> Unit) {
        if (download.stage != AppUpdateDownloadStage.READY) return
        statusMessage.value = null
        viewModelScope.launch {
            try {
                val intent = withContext(Dispatchers.IO) {
                    val apk = VedicUpdateInstaller.apkFile(context, download.id)
                    VedicUpdateInstaller.verify(context, apk, download.releaseTag)
                    if (context.packageManager.canRequestPackageInstalls()) {
                        VedicUpdateInstaller.installIntent(context, apk)
                    } else {
                        VedicUpdateInstaller.permissionIntent(context)
                    }
                }
                launch(intent)
            } catch (failure: IOException) {
                statusMessage.value = failure.message
            } catch (_: ActivityNotFoundException) {
                statusMessage.value = "Android could not open the update installer."
            } catch (_: SecurityException) {
                statusMessage.value = "This device does not allow Vedic to request app installs."
            }
        }
    }

    private fun updateDownloadState(workInfos: List<WorkInfo>): AppUpdateDownload? {
        val work = workInfos.firstOrNull { !it.state.isFinished } ?: workInfos.singleOrNull() ?: return null
        val tag = work.tags.firstOrNull { it.startsWith(VedicUpdateDownloadWorker.RELEASE_TAG_PREFIX) }
            ?.removePrefix(VedicUpdateDownloadWorker.RELEASE_TAG_PREFIX) ?: return null
        val stage = when (work.state) {
            WorkInfo.State.ENQUEUED, WorkInfo.State.BLOCKED -> AppUpdateDownloadStage.WAITING
            WorkInfo.State.RUNNING -> if (work.progress.getBoolean(VedicUpdateDownloadWorker.KEY_VERIFYING, false)) {
                AppUpdateDownloadStage.VERIFYING
            } else {
                AppUpdateDownloadStage.DOWNLOADING
            }
            WorkInfo.State.SUCCEEDED -> if (VedicUpdateInstaller.apkFile(context, work.id).isFile) {
                AppUpdateDownloadStage.READY
            } else {
                AppUpdateDownloadStage.FAILED
            }
            WorkInfo.State.FAILED -> AppUpdateDownloadStage.FAILED
            WorkInfo.State.CANCELLED -> return null
        }
        return AppUpdateDownload(
            id = work.id,
            releaseTag = tag,
            stage = stage,
            receivedBytes = work.progress.getLong(VedicUpdateDownloadWorker.KEY_RECEIVED, 0),
            totalBytes = work.progress.getLong(VedicUpdateDownloadWorker.KEY_TOTAL, -1),
            error = work.outputData.getString(VedicUpdateDownloadWorker.KEY_ERROR),
        )
    }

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
