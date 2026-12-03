package com.vedic.app.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.data.scripture.CorpusSearchHit
import com.vedic.app.data.scripture.ScriptureRepository
import com.vedic.app.data.scripture.SearchMatchKind
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

data class SearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val selectedMatchKind: SearchMatchKind? = null,
    val results: List<CorpusSearchHit> = emptyList(),
)

@HiltViewModel
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel @Inject constructor(
    private val repository: ScriptureRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val matchKindFilterFlow = MutableStateFlow<SearchMatchKind?>(null)

    private val rawHitsFlow = queryFlow
        .debounce(150L)
        .flatMapLatest { q ->
            flow {
                val trimmed = q.trim()
                if (trimmed.isEmpty()) {
                    emit(false to emptyList<CorpusSearchHit>())
                } else {
                    emit(true to emptyList<CorpusSearchHit>())
                    val hits = repository.searchCorpus(trimmed)
                    emit(false to hits)
                }
            }
        }

    val uiState: StateFlow<SearchUiState> = combine(
        queryFlow,
        matchKindFilterFlow,
        rawHitsFlow,
    ) { query, filterKind, loadingAndHits ->
        val (loading, hits) = loadingAndHits
        val filtered = if (filterKind == null) {
            hits
        } else {
            hits.filter { it.matchKind == filterKind }
        }
        SearchUiState(
            query = query,
            isSearching = loading,
            selectedMatchKind = filterKind,
            results = filtered,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun onQueryChanged(query: String) {
        queryFlow.value = query
    }

    fun selectMatchKind(kind: SearchMatchKind?) {
        matchKindFilterFlow.value = if (matchKindFilterFlow.value == kind) null else kind
    }

    companion object {
        val suggestedQueries = listOf("2.47", "karmany", "धर्मक्षेत्रे", "inaction", "yoga", "samadhi")
    }
}
