package com.vedic.app.feature.widgets

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WidgetAndReminderCoordinator @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    fun setDailyVerseReminderEnabled(enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(WidgetNavigationExtras.UNIQUE_DAILY_REMINDER_WORK)
            return
        }
        DailyVerseReminderWorker.ensureChannel(context)
        val request = PeriodicWorkRequestBuilder<DailyVerseReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(12, TimeUnit.HOURS)
            .build()
        wm.enqueueUniquePeriodicWork(
            WidgetNavigationExtras.UNIQUE_DAILY_REMINDER_WORK,
            ExistingPeriodicWorkPolicy.UPDATE,
            request,
        )
    }

    fun syncAppUpdateCheckSchedule(enabled: Boolean) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(WidgetNavigationExtras.UNIQUE_APP_UPDATE_CHECK_WORK)
            return
        }
        VedicUpdateCheckWorker.ensureChannel(context)
        val request = PeriodicWorkRequestBuilder<VedicUpdateCheckWorker>(24, TimeUnit.HOURS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build(),
            )
            .build()
        wm.enqueueUniquePeriodicWork(
            WidgetNavigationExtras.UNIQUE_APP_UPDATE_CHECK_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            request,
        )
    }

    suspend fun refreshWidgets() {
        runCatching {
            VedicDailyVerseWidget().updateAll(context)
            VedicReadingStreakWidget().updateAll(context)
        }
    }
}
