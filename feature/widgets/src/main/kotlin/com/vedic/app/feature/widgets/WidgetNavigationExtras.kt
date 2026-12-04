package com.vedic.app.feature.widgets

import com.vedic.app.data.scripture.ScriptureRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

object WidgetNavigationExtras {
    const val EXTRA_SCRIPTURE_ID = "vedic_extra_scripture_id"
    const val EXTRA_PASSAGE_URN = "vedic_extra_passage_urn"
    const val CHANNEL_DAILY_WISDOM = "vedic_daily_wisdom"
    const val UNIQUE_DAILY_REMINDER_WORK = "vedic_daily_wisdom_reminder"
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface VedicWidgetsEntryPoint {
    fun scriptureRepository(): ScriptureRepository
}
