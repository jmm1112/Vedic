package com.vedic.app.feature.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.data.notes.NoteModel
import com.vedic.app.data.notes.NotesRepository
import com.vedic.app.data.scripture.CorpusSearchHit
import com.vedic.app.data.scripture.ScriptureDetailModel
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

enum class SearchScopeFilter(val label: String) {
    ALL("All"),
    SCRIPTURES("Scriptures"),
    NOTES("Notes"),
}

data class SearchUiState(
    val query: String = "",
    val isSearching: Boolean = false,
    val scope: SearchScopeFilter = SearchScopeFilter.ALL,
    val selectedMatchKind: SearchMatchKind? = null,
    val selectedScriptureId: String? = null,
    val installedScriptures: List<ScriptureDetailModel> = emptyList(),
    val results: List<CorpusSearchHit> = emptyList(),
    val noteResults: List<NoteModel> = emptyList(),
    val recentQueries: List<String> = emptyList(),
)

@HiltViewModel
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchViewModel @Inject constructor(
    private val repository: ScriptureRepository,
    private val notesRepository: NotesRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val scopeFlow = MutableStateFlow(SearchScopeFilter.ALL)
    private val matchKindFilterFlow = MutableStateFlow<SearchMatchKind?>(null)
    private val scriptureFilterFlow = MutableStateFlow<String?>(null)
    private val recentQueriesFlow = MutableStateFlow<List<String>>(emptyList())

    private val rawHitsFlow = combine(queryFlow.debounce(150L), scriptureFilterFlow) { q, scFilter ->
        q.trim() to scFilter
    }.flatMapLatest { (trimmed, scFilter) ->
        flow {
            if (trimmed.isEmpty()) {
                emit(Triple(false, emptyList<CorpusSearchHit>(), emptyList<NoteModel>()))
            } else {
                emit(Triple(true, emptyList<CorpusSearchHit>(), emptyList<NoteModel>()))
                val hits = repository.searchCorpus(trimmed, scriptureFilter = scFilter)
                val notes = runCatching { notesRepository.searchNotes(trimmed) }.getOrDefault(emptyList())
                emit(Triple(false, hits, notes))
            }
        }
    }

    val uiState: StateFlow<SearchUiState> = combine(
        queryFlow,
        scopeFlow,
        matchKindFilterFlow,
        scriptureFilterFlow,
        repository.observeBundledScriptures(),
        rawHitsFlow,
        recentQueriesFlow,
    ) { values ->
        val query = values[0] as String
        val scope = values[1] as SearchScopeFilter
        val filterKind = values[2] as SearchMatchKind?
        val scriptureId = values[3] as String?
        @Suppress("UNCHECKED_CAST")
        val scriptures = values[4] as List<ScriptureDetailModel>
        @Suppress("UNCHECKED_CAST")
        val resultTriple = values[5] as Triple<Boolean, List<CorpusSearchHit>, List<NoteModel>>
        @Suppress("UNCHECKED_CAST")
        val recent = values[6] as List<String>

        val (loading, hits, notes) = resultTriple
        val filteredHits = if (filterKind == null) hits else hits.filter { it.matchKind == filterKind }

        SearchUiState(
            query = query,
            isSearching = loading,
            scope = scope,
            selectedMatchKind = filterKind,
            selectedScriptureId = scriptureId,
            installedScriptures = scriptures,
            results = if (scope == SearchScopeFilter.NOTES) emptyList() else filteredHits,
            noteResults = if (scope == SearchScopeFilter.SCRIPTURES) emptyList() else notes,
            recentQueries = recent,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun applyInitialParams(initialQuery: String?, initialScriptureId: String?) {
        if (!initialScriptureId.isNullOrBlank()) {
            scriptureFilterFlow.value = initialScriptureId
        }
        if (!initialQuery.isNullOrBlank() && queryFlow.value.isBlank()) {
            onQueryChanged(initialQuery)
        }
    }

    fun onQueryChanged(query: String) {
        queryFlow.value = query
    }

    fun commitSearchToHistory(query: String) {
        val cleaned = query.trim()
        if (cleaned.length < 2) return
        recentQueriesFlow.value = (listOf(cleaned) + recentQueriesFlow.value.filterNot { it.equals(cleaned, ignoreCase = true) }).take(8)
    }

    fun selectScope(scope: SearchScopeFilter) {
        scopeFlow.value = scope
    }

    fun selectMatchKind(kind: SearchMatchKind?) {
        matchKindFilterFlow.value = if (matchKindFilterFlow.value == kind) null else kind
    }

    fun selectScriptureFilter(scriptureId: String?) {
        scriptureFilterFlow.value = if (scriptureFilterFlow.value == scriptureId) null else scriptureId
    }

    companion object {
        val suggestedQueries = listOf("2.47", "dharma", "atman", "ram", "धर्म", "yoga", "shanti")
    }
}
