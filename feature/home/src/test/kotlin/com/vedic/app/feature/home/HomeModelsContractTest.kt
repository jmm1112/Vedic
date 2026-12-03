package com.vedic.app.feature.home

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.data.scripture.CorpusSearchHit
import com.vedic.app.data.scripture.DailyVerseSnapshot
import com.vedic.app.data.scripture.LibraryRoadmapCatalogItem
import com.vedic.app.data.scripture.PassageStudyModel
import com.vedic.app.data.scripture.ReadingStatsSummary
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.ScriptureRepository
import com.vedic.app.data.scripture.SectionSummaryModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

class HomeModelsContractTest {

    @Test
    fun homeUiStateDefaultsRepresentHonestOfflineMetrics() {
        val state = HomeUiState()
        assertThat(state.isLoading).isTrue()
        assertThat(state.stats.totalVersesCompleted).isEqualTo(0)
        assertThat(state.stats.currentStreakDays).isEqualTo(0)
    }
}
