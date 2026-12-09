package com.vedic.app.data.scripture

import com.vedic.app.core.common.Dispatcher
import com.vedic.app.core.common.VedicDispatchers
import com.vedic.app.core.database.corpus.CorpusDao
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.model.AvailabilityStatus
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface CorpusBootstrapState {
    data object Idle : CorpusBootstrapState
    data class Bootstrapping(
        val completedPacks: Int,
        val totalPacks: Int,
        val currentTitle: String,
    ) : CorpusBootstrapState

    data class Ready(
        val installedScripturesCount: Int,
        val newlyBootstrappedCount: Int,
    ) : CorpusBootstrapState

    data class PartialError(
        val installedScripturesCount: Int,
        val message: String,
    ) : CorpusBootstrapState
}

/**
 * One-time, idempotent offline bootstrapper that automatically loads verified bundled `.vpack`
 * scriptures from `assets/packs/` into [VedicCorpusDatabase] on first launch.
 *
 * - Never blocks the UI thread (runs on [VedicDispatchers.IO]).
 * - Installs lighter scriptures first so Home and Library populate almost immediately, then
 *   completes larger corpora (e.g., 52,900-verse Odia Bhagabata) seamlessly offline.
 * - Preserves existing user reading progress, favorites, notes, and anchors.
 * - Never marks blocked or external-only works as preloaded.
 */
@Singleton
class BundledCorpusBootstrapper @Inject constructor(
    private val packInstaller: ContentPackInstaller,
    private val corpusDao: CorpusDao,
    private val settingsStore: VedicSettingsStore,
    @param:Dispatcher(VedicDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {
    private val mutex = Mutex()
    private val _state = MutableStateFlow<CorpusBootstrapState>(CorpusBootstrapState.Idle)
    val state: StateFlow<CorpusBootstrapState> = _state.asStateFlow()

    suspend fun ensureBundledScripturesReady(): CorpusBootstrapState = withContext(ioDispatcher) {
        mutex.withLock {
            val existingScriptures = corpusDao.getAllScripturesOnce()
            val installedIds = existingScriptures.map { it.id }.toSet()
            val catalog = packInstaller.loadCatalog()
            val missingPacks = catalog
                .filter { it.scriptureId !in installedIds }
                .sortedWith(
                    compareBy<PackCatalogEntry> { it.scriptureId != "bhagavad-gita" }
                        .thenBy { it.sizeBytes },
                )

            val storedVersion = settingsStore.bundledCorpusBootstrapVersion.first()
            if (storedVersion == BOOTSTRAP_VERSION && existingScriptures.isNotEmpty()) {
                val ready = CorpusBootstrapState.Ready(
                    installedScripturesCount = existingScriptures.size,
                    newlyBootstrappedCount = 0,
                )
                _state.value = ready
                return@withLock ready
            }

            val refreshTargetIds = buildSet {
                if (storedVersion != null && storedVersion < "5.0.0") addAll(V5_CLEANED_PACK_IDS)
                if (storedVersion != null && storedVersion < "7.0.0") addAll(V7_REINDEXED_PACK_IDS)
                if (storedVersion != null && storedVersion < "8.0.0") addAll(V8_HINDI_UPDATED_PACK_IDS)
            }
            val packsToRefresh = if (refreshTargetIds.isNotEmpty()) {
                catalog
                    .filter { it.scriptureId in installedIds && it.scriptureId in refreshTargetIds }
                    .sortedBy { it.sizeBytes }
            } else {
                emptyList()
            }

            val packsForThisUpgrade = when {
                storedVersion == null || storedVersion < "4.0.0" -> missingPacks
                else -> catalog.filter { it.scriptureId in V6_NEW_PACK_IDS && it.scriptureId !in installedIds }
            }

            val packsToInstall = (packsForThisUpgrade + packsToRefresh).distinctBy { it.packId }

            if (packsToInstall.isEmpty()) {
                settingsStore.setBundledCorpusBootstrapVersion(BOOTSTRAP_VERSION)
                val ready = CorpusBootstrapState.Ready(
                    installedScripturesCount = existingScriptures.size,
                    newlyBootstrappedCount = 0,
                )
                _state.value = ready
                return@withLock ready
            }

            var newlyInstalled = 0
            val failures = mutableListOf<String>()
            val total = packsToInstall.size

            packsToInstall.forEachIndexed { idx, entry ->
                _state.value = CorpusBootstrapState.Bootstrapping(
                    completedPacks = idx,
                    totalPacks = total,
                    currentTitle = entry.romanTitle,
                )
                val result = packInstaller.installBundledAssetPack(
                    packId = entry.packId,
                    markAsBundled = true,
                )
                result.onSuccess {
                    newlyInstalled += 1
                }.onFailure { err ->
                    failures.add("${entry.romanTitle}: ${err.message ?: "install error"}")
                }
            }

            val finalCount = corpusDao.getAllScripturesOnce().size
            val finalState = if (failures.isEmpty()) {
                settingsStore.setBundledCorpusBootstrapVersion(BOOTSTRAP_VERSION)
                CorpusBootstrapState.Ready(
                    installedScripturesCount = finalCount,
                    newlyBootstrappedCount = newlyInstalled,
                )
            } else {
                CorpusBootstrapState.PartialError(
                    installedScripturesCount = finalCount,
                    message = "Loaded $newlyInstalled/$total bundled scriptures (${failures.first()})",
                )
            }
            _state.value = finalState
            finalState
        }
    }

    companion object {
        const val BOOTSTRAP_VERSION = "8.0.0"

        private val V6_NEW_PACK_IDS = setOf(
            "hanuman-chalisa",
        )

        private val V8_HINDI_UPDATED_PACK_IDS = setOf(
            "bhagavad-gita",
            "chanakya-niti",
            "odia-bhagabata",
            "samaveda-griffith",
            "vivekachudamani",
        )

        private val V7_REINDEXED_PACK_IDS = setOf(
            "odia-bhagabata",
            "rigveda",
            "atharvaveda",
            "brihat-jataka",
            "vedic-suktas-mantras",
            "shvetashvatara-upanishad",
            "lalita-sahasranama",
            "adi-shankara-stotras",
            "gita-govinda",
            "avadhuta-gita",
            "nyaya-sutras",
            "vishnu-purana",
            "sushruta-samhita",
            "brihat-parashara-hora-shastra",
            "chandogya-upanishad",
            "chanakya-niti",
            "yajnavalkya-smriti",
        )

        private val V5_CLEANED_PACK_IDS = setOf(
            "chanakya-niti",
            "avadhuta-gita",
            "adi-shankara-stotras",
            "atharvaveda",
            "chandogya-upanishad",
            "lalita-sahasranama",
            "nyaya-sutras",
            "odia-bhagabata",
            "principal-upanishads",
            "rigveda",
            "sankhya-karika",
            "sushruta-samhita",
            "vedanga-jyotisha",
            "vedic-suktas-mantras",
            "vishnu-purana",
            "yajnavalkya-smriti",
        )
    }
}
