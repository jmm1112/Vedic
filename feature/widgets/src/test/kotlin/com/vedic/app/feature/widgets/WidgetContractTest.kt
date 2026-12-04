package com.vedic.app.feature.widgets

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.google.common.truth.Truth.assertThat
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WidgetCoordinatorTest {

    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        val config = Configuration.Builder().build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    @Test
    fun togglingDailyReminderEnqueuesAndCancelsPeriodicWork() {
        val coordinator = WidgetAndReminderCoordinator(context)
        val wm = WorkManager.getInstance(context)

        coordinator.setDailyVerseReminderEnabled(true)
        val enqueued = wm.getWorkInfosForUniqueWork(WidgetNavigationExtras.UNIQUE_DAILY_REMINDER_WORK).get()
        assertThat(enqueued).hasSize(1)
        assertThat(enqueued.single().state).isEqualTo(WorkInfo.State.ENQUEUED)

        coordinator.setDailyVerseReminderEnabled(false)
        val cancelled = wm.getWorkInfosForUniqueWork(WidgetNavigationExtras.UNIQUE_DAILY_REMINDER_WORK).get()
        assertThat(cancelled.single().state).isEqualTo(WorkInfo.State.CANCELLED)
    }
}
