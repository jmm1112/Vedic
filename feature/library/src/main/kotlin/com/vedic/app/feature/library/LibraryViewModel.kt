package com.vedic.app.feature.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.model.ScriptureCategory
import com.vedic.app.data.scripture.BundledCorpusBootstrapper
import com.vedic.app.data.scripture.ContentPackInstaller
import com.vedic.app.data.scripture.CorpusBootstrapState
import com.vedic.app.data.scripture.LibraryRoadmapCatalogItem
import com.vedic.app.data.scripture.PackCatalogEntry
import com.vedic.app.data.scripture.PackInstallState
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.ScriptureRepository
import com.vedic.app.data.scripture.SectionSummaryModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LibrarySortOrder(val label: String) {
    RECENT("Recently Read"),
    TITLE("Title A–Z"),
    VERSES("Most Passages"),
}

data class LibraryUiState(
    val isLoading: Boolean = true,
    val searchQuery: String = "",
    val selectedCategory: ScriptureCategory? = null,
    val favoritesOnly: Boolean = false,
    val sortOrder: LibrarySortOrder = LibrarySortOrder.RECENT,
    val categoryCounts: Map<ScriptureCategory, Int> = emptyMap(),
    val bootstrapState: CorpusBootstrapState = CorpusBootstrapState.Idle,
    val bundledScriptures: List<ScriptureDetailModel> = emptyList(),
    val roadmapItems: List<LibraryRoadmapCatalogItem> = emptyList(),
    val packCatalogById: Map<String, PackCatalogEntry> = emptyMap(),
    val packInstallStates: Map<String, PackInstallState> = emptyMap(),
    val statusBanner: String? = null,
) {
    val activeFilterCount: Int
        get() = (if (favoritesOnly) 1 else 0) +
            (if (selectedCategory != null) 1 else 0) +
            (if (sortOrder != LibrarySortOrder.RECENT) 1 else 0)
}

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: ScriptureRepository,
    private val packInstaller: ContentPackInstaller,
    corpusBootstrapper: BundledCorpusBootstrapper,
) : ViewModel() {

    private val searchFlow = MutableStateFlow("")
    private val categoryFlow = MutableStateFlow<ScriptureCategory?>(null)
    private val favoritesFlow = MutableStateFlow(false)
    private val sortOrderFlow = MutableStateFlow(LibrarySortOrder.RECENT)
    private val statusBannerFlow = MutableStateFlow<String?>(null)
    private val catalogFlow = flow {
        emit(packInstaller.loadCatalog().associateBy { it.scriptureId })
    }

    private data class FilterTuple(
        val query: String,
        val category: ScriptureCategory?,
        val favOnly: Boolean,
        val sortOrder: LibrarySortOrder,
    )

    private val filtersFlow = combine(searchFlow, categoryFlow, favoritesFlow, sortOrderFlow) { q, cat, fav, sort ->
        FilterTuple(q, cat, fav, sort)
    }

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.observeBundledScriptures(),
        repository.observePlannedCatalog(),
        filtersFlow,
        catalogFlow,
        packInstaller.installStates,
        statusBannerFlow,
        corpusBootstrapper.state,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val bundled = values[0] as List<ScriptureDetailModel>
        @Suppress("UNCHECKED_CAST")
        val roadmap = values[1] as List<LibraryRoadmapCatalogItem>
        val filters = values[2] as FilterTuple
        @Suppress("UNCHECKED_CAST")
        val catalogMap = values[3] as Map<String, PackCatalogEntry>
        @Suppress("UNCHECKED_CAST")
        val installStates = values[4] as Map<String, PackInstallState>
        val banner = values[5] as String?
        val bootstrap = values[6] as CorpusBootstrapState

        val countsByCategory = bundled.groupingBy { it.category }.eachCount()

        val q = filters.query.trim()
        val filteredBundled = bundled
            .filter { item ->
                (filters.category == null || item.category == filters.category) &&
                    (!filters.favOnly || item.isFavorite) &&
                    (
                        q.isEmpty() ||
                            item.romanTitle.contains(q, ignoreCase = true) ||
                            item.originalTitle.contains(q, ignoreCase = true) ||
                            item.subtitle.contains(q, ignoreCase = true)
                        )
            }
            .let { list ->
                when (filters.sortOrder) {
                    LibrarySortOrder.RECENT -> list.sortedWith(
                        compareByDescending<ScriptureDetailModel> { it.lastReadAtEpochMs ?: 0L }
                            .thenByDescending { it.isFavorite }
                            .thenBy { it.romanTitle.lowercase() },
                    )
                    LibrarySortOrder.TITLE -> list.sortedBy { it.romanTitle.lowercase() }
                    LibrarySortOrder.VERSES -> list.sortedByDescending { it.totalVerses }
                }
            }

        val filteredRoadmap = if (filters.favOnly) {
            emptyList()
        } else {
            roadmap.filter { item ->
                (filters.category == null || item.category == filters.category) &&
                    (
                        q.isEmpty() ||
                            item.romanTitle.contains(q, ignoreCase = true) ||
                            item.originalTitle.contains(q, ignoreCase = true) ||
                            item.subtitle.contains(q, ignoreCase = true)
                        )
            }
        }

        LibraryUiState(
            isLoading = false,
            searchQuery = filters.query,
            selectedCategory = filters.category,
            favoritesOnly = filters.favOnly,
            sortOrder = filters.sortOrder,
            categoryCounts = countsByCategory,
            bootstrapState = bootstrap,
            bundledScriptures = filteredBundled,
            roadmapItems = filteredRoadmap,
            packCatalogById = catalogMap,
            packInstallStates = installStates,
            statusBanner = banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState(),
    )

    fun setSearchQuery(query: String) {
        searchFlow.value = query
    }

    fun selectCategory(category: ScriptureCategory?) {
        categoryFlow.value = category
    }

    fun toggleFavoritesOnly() {
        favoritesFlow.value = !favoritesFlow.value
    }

    fun setFavoritesOnly(enabled: Boolean) {
        favoritesFlow.value = enabled
    }

    fun selectSortOrder(order: LibrarySortOrder) {
        sortOrderFlow.value = order
    }

    fun resetFilters() {
        categoryFlow.value = null
        favoritesFlow.value = false
        sortOrderFlow.value = LibrarySortOrder.RECENT
    }

    fun toggleFavorite(scriptureId: String) {
        viewModelScope.launch {
            repository.toggleScriptureFavorite(scriptureId)
        }
    }

    fun installPack(packId: String) {
        viewModelScope.launch {
            val result = packInstaller.installBundledAssetPack(packId, markAsBundled = true)
            statusBannerFlow.value = result.fold(
                onSuccess = { "Installed ${it.scriptureId} (${it.verseCount} passages) offline." },
                onFailure = { "Pack install failed: ${it.message ?: "unknown error"}" },
            )
        }
    }

    fun importPackFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = packInstaller.installFromSafUri(uri)
            statusBannerFlow.value = result.fold(
                onSuccess = { "Imported ${it.scriptureId} (${it.verseCount} passages · ${it.reconciledAnchors} anchors reconciled)." },
                onFailure = { "Pack import rejected: ${it.message ?: "invalid archive"}" },
            )
        }
    }

    fun uninstallPack(scriptureId: String) {
        viewModelScope.launch {
            runCatching { packInstaller.uninstallPack(scriptureId) }
                .onSuccess { statusBannerFlow.value = "Removed expansion pack '$scriptureId' (your notes remain safely preserved)." }
                .onFailure { statusBannerFlow.value = it.message ?: "Unable to uninstall pack" }
        }
    }

    fun dismissBanner() {
        statusBannerFlow.value = null
    }
}

data class ScriptureDetailsUiState(
    val isLoading: Boolean = true,
    val scripture: ScriptureDetailModel? = null,
    val sections: List<SectionSummaryModel> = emptyList(),
    val selectedSectionForOverview: SectionSummaryModel? = null,
)

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class ScriptureDetailsViewModel @Inject constructor(
    private val repository: ScriptureRepository,
) : ViewModel() {

    private val scriptureIdFlow = MutableStateFlow("bhagavad-gita")
    private val selectedSectionIdFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ScriptureDetailsUiState> = combine(
        scriptureIdFlow.flatMapLatest { id ->
            repository.observeScriptureDetails(id).flatMapLatest { detail ->
                if (detail == null) {
                    flowOf(null to emptyList<SectionSummaryModel>())
                } else {
                    repository.observeSections(detail.editionId).combine(flowOf(detail)) { sections, sc ->
                        sc to sections
                    }
                }
            }
        },
        selectedSectionIdFlow,
    ) { (detail, sections), selectedSecId ->
        val selectedSection = selectedSecId?.let { id -> sections.firstOrNull { it.id == id } }
        ScriptureDetailsUiState(
            isLoading = false,
            scripture = detail,
            sections = sections,
            selectedSectionForOverview = selectedSection,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ScriptureDetailsUiState(),
    )

    fun loadScripture(scriptureId: String, initialSectionId: String? = null) {
        if (scriptureIdFlow.value != scriptureId) {
            scriptureIdFlow.value = scriptureId
        }
        if (initialSectionId != null) {
            selectedSectionIdFlow.value = initialSectionId
        }
    }

    fun openSectionOverview(sectionId: String?) {
        selectedSectionIdFlow.value = sectionId
    }

    fun toggleFavorite() {
        val id = scriptureIdFlow.value
        viewModelScope.launch { repository.toggleScriptureFavorite(id) }
    }
}
