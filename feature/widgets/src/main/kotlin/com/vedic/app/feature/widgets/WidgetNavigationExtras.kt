package com.vedic.app.feature.widgets

import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.network.update.VedicUpdateRepository
import com.vedic.app.data.scripture.ScriptureRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

object WidgetNavigationExtras {
    const val EXTRA_SCRIPTURE_ID = "vedic_extra_scripture_id"
    const val EXTRA_PASSAGE_URN = "vedic_extra_passage_urn"
    const val EXTRA_OPEN_UPDATE_SCREEN = "vedic_extra_open_update_screen"
    const val CHANNEL_DAILY_WISDOM = "vedic_daily_wisdom"
    const val CHANNEL_APP_UPDATES = "vedic_app_updates"
    const val UNIQUE_DAILY_REMINDER_WORK = "vedic_daily_wisdom_reminder"
    const val UNIQUE_APP_UPDATE_CHECK_WORK = "vedic_app_update_check"
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface VedicWidgetsEntryPoint {
    fun scriptureRepository(): ScriptureRepository
    fun vedicUpdateRepository(): VedicUpdateRepository
    fun vedicSettingsStore(): VedicSettingsStore
}
