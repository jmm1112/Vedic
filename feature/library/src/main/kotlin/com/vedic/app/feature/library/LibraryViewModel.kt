package com.vedic.app.feature.library

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.model.ScriptureCategory
import com.vedic.app.data.scripture.ContentPackInstaller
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class LibraryAvailabilityFilter(val label: String) {
    ALL("All"),
    BUNDLED("Bundled Offline"),
    FAVORITES("Favorites"),
}

data class LibraryUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val selectedCategory: ScriptureCategory? = null,
    val availabilityFilter: LibraryAvailabilityFilter = LibraryAvailabilityFilter.ALL,
    val isGridMode: Boolean = false,
    val bundledScriptures: List<ScriptureDetailModel> = emptyList(),
    val roadmapItems: List<LibraryRoadmapCatalogItem> = emptyList(),
    val availablePacksById: Map<String, PackCatalogEntry> = emptyMap(),
    val installStates: Map<String, PackInstallState> = emptyMap(),
    val statusBanner: String? = null,
)

data class ScriptureDetailsUiState(
    val isLoading: Boolean = true,
    val detail: ScriptureDetailModel? = null,
    val sections: List<SectionSummaryModel> = emptyList(),
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: ScriptureRepository,
    private val packInstaller: ContentPackInstaller,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val categoryFlow = MutableStateFlow<ScriptureCategory?>(null)
    private val filterFlow = MutableStateFlow(LibraryAvailabilityFilter.ALL)
    private val gridFlow = MutableStateFlow(false)
    private val statusBannerFlow = MutableStateFlow<String?>(null)
    private val catalogFlow = flow {
        emit(packInstaller.loadCatalog().associateBy { it.scriptureId })
    }

    val uiState: StateFlow<LibraryUiState> = combine(
        repository.observeBundledScriptures(),
        repository.observePlannedCatalog(),
        catalogFlow,
        packInstaller.installStates,
        statusBannerFlow,
        queryFlow,
        categoryFlow,
        filterFlow,
        gridFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val bundled = values[0] as List<ScriptureDetailModel>
        @Suppress("UNCHECKED_CAST")
        val planned = values[1] as List<LibraryRoadmapCatalogItem>
        @Suppress("UNCHECKED_CAST")
        val packMap = values[2] as Map<String, PackCatalogEntry>
        @Suppress("UNCHECKED_CAST")
        val installs = values[3] as Map<String, PackInstallState>
        val banner = values[4] as String?
        val query = (values[5] as String).trim()
        val category = values[6] as ScriptureCategory?
        val filter = values[7] as LibraryAvailabilityFilter
        val isGrid = values[8] as Boolean

        val filteredBundled = bundled.filter { item ->
            (category == null || item.category == category) &&
                (filter != LibraryAvailabilityFilter.FAVORITES || item.isFavorite) &&
                (
                    query.isEmpty() ||
                        item.romanTitle.contains(query, ignoreCase = true) ||
                        item.originalTitle.contains(query, ignoreCase = true) ||
                        item.subtitle.contains(query, ignoreCase = true)
                    )
        }

        val filteredPlanned = if (filter == LibraryAvailabilityFilter.ALL) {
            planned.filter { item ->
                (category == null || item.category == category) &&
                    (
                        query.isEmpty() ||
                            item.romanTitle.contains(query, ignoreCase = true) ||
                            item.originalTitle.contains(query, ignoreCase = true) ||
                            item.subtitle.contains(query, ignoreCase = true)
                        )
            }
        } else {
            emptyList()
        }

        LibraryUiState(
            isLoading = false,
            query = query,
            selectedCategory = category,
            availabilityFilter = filter,
            isGridMode = isGrid,
            bundledScriptures = filteredBundled,
            roadmapItems = filteredPlanned,
            availablePacksById = packMap,
            installStates = installs,
            statusBanner = banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LibraryUiState(),
    )

    fun setQuery(query: String) {
        queryFlow.value = query
    }

    fun selectCategory(category: ScriptureCategory?) {
        categoryFlow.value = if (categoryFlow.value == category) null else category
    }

    fun selectFilter(filter: LibraryAvailabilityFilter) {
        filterFlow.value = filter
    }

    fun toggleGridMode() {
        gridFlow.value = !gridFlow.value
    }

    fun toggleFavorite(scriptureId: String) {
        viewModelScope.launch {
            repository.toggleScriptureFavorite(scriptureId)
        }
    }

    fun installPack(packId: String) {
        viewModelScope.launch {
            packInstaller.installBundledAssetPack(packId)
                .onSuccess { res ->
                    statusBannerFlow.value =
                        "Installed ${res.scriptureId} (${res.verseCount} passages · SHA-256 ${res.sha256.take(8)}… verified)."
                }
                .onFailure { err ->
                    statusBannerFlow.value = err.message ?: "Unable to install pack '$packId'."
                }
        }
    }

    fun importPackFromUri(uri: Uri) {
        viewModelScope.launch {
            packInstaller.installFromSafUri(uri)
                .onSuccess { res ->
                    statusBannerFlow.value =
                        "Imported ${res.scriptureId} (${res.verseCount} passages · SHA-256 ${res.sha256.take(8)}…)."
                }
                .onFailure { err ->
                    statusBannerFlow.value = err.message ?: "Selected file is not a valid Vedic .vpack archive."
                }
        }
    }

    fun uninstallPack(scriptureId: String) {
        viewModelScope.launch {
            runCatching { packInstaller.uninstallPack(scriptureId) }
                .onSuccess {
                    statusBannerFlow.value = "Removed expansion pack '$scriptureId'. Your notes and highlights remain safe."
                }
                .onFailure { err ->
                    statusBannerFlow.value = err.message ?: "Unable to remove pack."
                }
        }
    }

    fun dismissBanner() {
        statusBannerFlow.value = null
    }
}

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class ScriptureDetailsViewModel @Inject constructor(
    private val repository: ScriptureRepository,
) : ViewModel() {

    private val scriptureIdFlow = MutableStateFlow("bhagavad-gita")

    val uiState: StateFlow<ScriptureDetailsUiState> = scriptureIdFlow
        .flatMapLatest { id ->
            flow { emit(repository.getPrimaryEditionId(id)) }.flatMapLatest { editionId ->
                combine(
                    repository.observeScriptureDetails(id),
                    repository.observeSections(editionId),
                ) { detail, sections ->
                    ScriptureDetailsUiState(
                        isLoading = false,
                        detail = detail,
                        sections = sections,
                    )
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ScriptureDetailsUiState(),
        )

    fun loadScripture(scriptureId: String) {
        scriptureIdFlow.value = scriptureId
    }

    fun toggleFavorite(scriptureId: String) {
        viewModelScope.launch {
            repository.toggleScriptureFavorite(scriptureId)
        }
    }
}
