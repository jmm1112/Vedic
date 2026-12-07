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
            if (missingPacks.isEmpty() && storedVersion == BOOTSTRAP_VERSION) {
                val ready = CorpusBootstrapState.Ready(
                    installedScripturesCount = existingScriptures.size,
                    newlyBootstrappedCount = 0,
                )
                _state.value = ready
                return@withLock ready
            }

            if (missingPacks.isEmpty()) {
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
            val total = missingPacks.size

            missingPacks.forEachIndexed { idx, entry ->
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
        const val BOOTSTRAP_VERSION = "3.0.0"
    }
}
