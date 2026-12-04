package com.vedic.app.data.scripture

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface ScripturePackEntryPoint {
    fun contentPackInstaller(): ContentPackInstaller
}

class PackDownloadWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val packId = inputData.getString(KEY_PACK_ID) ?: return Result.failure()
        val remoteUrl = inputData.getString(KEY_DOWNLOAD_URL)
        val expectedSha = inputData.getString(KEY_SHA256)

        val entryPoint = runCatching {
            EntryPointAccessors.fromApplication(applicationContext, ScripturePackEntryPoint::class.java)
        }.getOrNull() ?: return Result.retry()

        val installer = entryPoint.contentPackInstaller()
        setProgress(workDataOf(KEY_PACK_ID to packId, KEY_PROGRESS to 10))

        val outcome = if (!remoteUrl.isNullOrBlank() && !expectedSha.isNullOrBlank()) {
            installer.downloadAndInstallRemote(
                packId = packId,
                downloadUrl = remoteUrl,
                expectedSha256 = expectedSha,
            )
        } else {
            installer.installBundledAssetPack(packId)
        }

        return outcome.fold(
            onSuccess = { info ->
                Result.success(
                    workDataOf(
                        KEY_PACK_ID to packId,
                        KEY_PROGRESS to 100,
                        KEY_VERSES_INSTALLED to info.verseCount,
                    ),
                )
            },
            onFailure = { err ->
                if (err is SecurityException) {
                    Result.failure(workDataOf(KEY_ERROR to (err.message ?: "Blocked pack")))
                } else {
                    Result.failure(workDataOf(KEY_ERROR to (err.message ?: "Installation failed")))
                }
            },
        )
    }

    companion object {
        const val KEY_PACK_ID = "pack_id"
        const val KEY_DOWNLOAD_URL = "download_url"
        const val KEY_SHA256 = "sha256"
        const val KEY_PROGRESS = "progress"
        const val KEY_VERSES_INSTALLED = "verses_installed"
        const val KEY_ERROR = "error"

        fun enqueueInstall(
            context: Context,
            packId: String,
            downloadUrl: String? = null,
            sha256: String? = null,
        ) {
            val request = OneTimeWorkRequestBuilder<PackDownloadWorker>()
                .setInputData(
                    workDataOf(
                        KEY_PACK_ID to packId,
                        KEY_DOWNLOAD_URL to downloadUrl,
                        KEY_SHA256 to sha256,
                    ),
                )
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork(
                "vedic_pack_install_$packId",
                ExistingWorkPolicy.KEEP,
                request,
            )
        }
    }
}
