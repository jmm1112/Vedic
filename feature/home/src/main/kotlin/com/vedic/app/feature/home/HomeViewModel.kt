package com.vedic.app.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.DesignStyle
import com.vedic.app.data.scripture.DailyVerseSnapshot
import com.vedic.app.data.scripture.ReadingStatsSummary
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.ScriptureRepository
import com.vedic.app.data.scripture.SectionSummaryModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val isLoading: Boolean = true,
    val primaryScripture: ScriptureDetailModel? = null,
    val sections: List<SectionSummaryModel> = emptyList(),
    val dailyVerse: DailyVerseSnapshot? = null,
    val stats: ReadingStatsSummary = ReadingStatsSummary(0, 0, 0, 0),
    val currentDesignStyle: DesignStyle = DesignStyle.MATERIAL_EXPRESSIVE,
    val plannedCount: Int = 0,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    scriptureRepository: ScriptureRepository,
    settingsStore: VedicSettingsStore,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        scriptureRepository.observeBundledScriptures(),
        scriptureRepository.observeSections("bg-701"),
        scriptureRepository.observeDailyVerse(),
        scriptureRepository.observeReadingStats(),
        settingsStore.themeConfig,
    ) { scriptures, sections, dailyVerse, stats, themeConfig ->
        HomeUiState(
            isLoading = false,
            primaryScripture = scriptures.firstOrNull(),
            sections = sections,
            dailyVerse = dailyVerse,
            stats = stats,
            currentDesignStyle = themeConfig.designStyle,
            plannedCount = 10,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )
}
