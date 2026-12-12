package com.vedic.app.feature.settings

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.vedic.app.core.network.update.VedicUpdateApk
import com.vedic.app.core.network.update.VedicUpdateDownloader
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

class VedicUpdateDownloadWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val tag = inputData.getString(KEY_TAG) ?: return@withContext Result.failure()
        val url = inputData.getString(KEY_URL) ?: return@withContext Result.failure()
        val apk = VedicUpdateApk(tag, url, inputData.getLong(KEY_TOTAL, 0), inputData.getString(KEY_DIGEST))
        val directory = VedicUpdateInstaller.directory(applicationContext)
        directory.mkdirs()
        val temp = File(directory, "$id.part.apk")
        val complete = VedicUpdateInstaller.apkFile(applicationContext, id)
        try {
            setForeground(foregroundInfo())
            val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(7)
            directory.listFiles()?.filter { it.isFile && it.lastModified() < cutoff }?.forEach { it.delete() }
            val downloader = EntryPointAccessors.fromApplication(applicationContext, Dependencies::class.java).downloader()
            downloader.download(apk, temp) { received, total ->
                setProgress(workDataOf(KEY_RECEIVED to received, KEY_TOTAL to total))
            }
            setProgress(workDataOf(KEY_VERIFYING to true))
            VedicUpdateInstaller.verify(applicationContext, temp, tag)
            ensureActive()
            if (!temp.renameTo(complete)) throw IOException("Could not save the verified update.")
            Result.success()
        } catch (failure: IOException) {
            ensureActive()
            Result.failure(workDataOf(KEY_ERROR to (failure.message ?: "The update download failed.")))
        } catch (_: IllegalStateException) {
            ensureActive()
            Result.failure(workDataOf(KEY_ERROR to "The update download could not start. Try again with Vedic open."))
        } finally {
            temp.delete()
        }
    }

    private fun foregroundInfo(): ForegroundInfo {
        val manager = applicationContext.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "App update downloads", NotificationManager.IMPORTANCE_LOW))
        val notification = NotificationCompat.Builder(applicationContext, CHANNEL)
            .setContentTitle("Downloading Vedic update")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .setProgress(0, 0, true)
            .addAction(0, "Cancel", WorkManager.getInstance(applicationContext).createCancelPendingIntent(id))
            .build()
        return if (Build.VERSION.SDK_INT >= 29) {
            ForegroundInfo(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun downloader(): VedicUpdateDownloader
    }

    internal companion object {
        const val WORK_NAME = "vedic-app-update-download"
        const val RELEASE_TAG_PREFIX = "vedic-update-release:"
        const val KEY_TAG = "tag"
        const val KEY_URL = "url"
        const val KEY_RECEIVED = "received"
        const val KEY_TOTAL = "total"
        const val KEY_DIGEST = "digest"
        const val KEY_VERIFYING = "verifying"
        const val KEY_ERROR = "error"
        private const val CHANNEL = "vedic_app_update_downloads"
        private const val NOTIFICATION_ID = 4092
    }
}
