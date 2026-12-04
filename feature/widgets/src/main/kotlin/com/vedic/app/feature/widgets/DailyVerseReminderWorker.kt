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
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first

class DailyVerseReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val entryPoint = runCatching {
            EntryPointAccessors.fromApplication(applicationContext, VedicWidgetsEntryPoint::class.java)
        }.getOrNull() ?: return Result.retry()

        val daily = entryPoint.scriptureRepository().observeDailyVerse().first()
            ?: return Result.success()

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
            putExtra(WidgetNavigationExtras.EXTRA_SCRIPTURE_ID, daily.scriptureId)
            putExtra(WidgetNavigationExtras.EXTRA_PASSAGE_URN, daily.passageUrn)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            daily.passageUrn.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val bodyText = daily.primaryTranslation?.take(160)
            ?: daily.originalText.take(120)

        val notification = NotificationCompat.Builder(
            applicationContext,
            WidgetNavigationExtras.CHANNEL_DAILY_WISDOM,
        )
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentTitle("Today's Verse · Bhagavad Gita ${daily.canonicalRef}")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${daily.originalText}\n\n$bodyText"))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(applicationContext).notify(1008, notification)
        }
        return Result.success()
    }

    companion object {
        fun ensureChannel(context: Context) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            val existing = nm.getNotificationChannel(WidgetNavigationExtras.CHANNEL_DAILY_WISDOM)
            if (existing == null) {
                nm.createNotificationChannel(
                    NotificationChannel(
                        WidgetNavigationExtras.CHANNEL_DAILY_WISDOM,
                        "Daily Verse Wisdom",
                        NotificationManager.IMPORTANCE_DEFAULT,
                    ).apply {
                        description = "Optional daily Bhagavad Gita verse reflection reminder"
                    },
                )
            }
        }
    }
}
