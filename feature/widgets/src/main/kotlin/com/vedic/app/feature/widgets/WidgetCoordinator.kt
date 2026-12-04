package com.vedic.app.feature.widgets

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.work.ExistingPeriodicWorkPolicy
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

    suspend fun refreshWidgets() {
        runCatching {
            VedicDailyVerseWidget().updateAll(context)
            VedicReadingStreakWidget().updateAll(context)
        }
    }
}
