package com.vedic.app.feature.widgets

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vedic.app.core.network.update.VedicUpdateCheckResult
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first

/**
 * Periodic 24-hour background update check worker (modeled on JM-Tube's UpdateCheckWorker).
 * Queries GitHub Releases (`jmm1112/Vedic`) and posts an optional notification when a newer,
 * non-skipped release is published. Tapping the notification opens Vedic's App Update screen.
 */
class VedicUpdateCheckWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val entryPoint = runCatching {
            EntryPointAccessors.fromApplication(applicationContext, VedicWidgetsEntryPoint::class.java)
        }.getOrNull() ?: return Result.retry()

        val prefs = entryPoint.vedicSettingsStore().appUpdatePreferences.first()
        if (!prefs.autoCheckEnabled) return Result.success()

        val currentVersion = runCatching {
            applicationContext.packageManager
                .getPackageInfo(applicationContext.packageName, 0)
                .versionName
                .orEmpty()
        }.getOrDefault("")
        if (currentVersion.isBlank()) return Result.success()

        val result = entryPoint.vedicUpdateRepository().checkForUpdates(
            currentVersionName = currentVersion,
            includePreReleasesOverride = prefs.includePreReleases,
        )

        if (result !is VedicUpdateCheckResult.UpdateAvailable) {
            return Result.success()
        }

        val release = result.release
        if (
            !prefs.skippedVersionTag.isNullOrBlank() &&
            (prefs.skippedVersionTag.equals(release.tagName, ignoreCase = true) ||
                prefs.skippedVersionTag.equals(release.versionName, ignoreCase = true))
        ) {
            return Result.success()
        }

        ensureChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        val launchIntent = Intent().apply {
            component = ComponentName(applicationContext.packageName, "com.vedic.app.MainActivity")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(WidgetNavigationExtras.EXTRA_OPEN_UPDATE_SCREEN, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            NOTIFICATION_ID,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(
            applicationContext,
            WidgetNavigationExtras.CHANNEL_APP_UPDATES,
        )
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle("Vedic v${release.versionName} is available")
            .setContentText("Tap to view release notes and download from GitHub")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
        }
        return Result.success()
    }

    companion object {
        private const val NOTIFICATION_ID = 1009

        fun ensureChannel(context: Context) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = nm.getNotificationChannel(WidgetNavigationExtras.CHANNEL_APP_UPDATES)
            if (existing == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        WidgetNavigationExtras.CHANNEL_APP_UPDATES,
                        "App Updates",
                        NotificationManager.IMPORTANCE_DEFAULT,
                    ).apply {
                        description = "Notifies when a new Vedic release is published on GitHub"
                    },
                )
            }
        }
    }
}
