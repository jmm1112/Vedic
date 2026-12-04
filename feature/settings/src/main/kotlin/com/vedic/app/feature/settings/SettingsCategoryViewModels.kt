package com.vedic.app.feature.settings

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vedic.app.core.ai.AiProviderProfile
import com.vedic.app.core.ai.AiRepository
import com.vedic.app.core.ai.DeviceAiCapability
import com.vedic.app.core.ai.LocalAiModelInfo
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.data.notes.NotesBackupSerializer
import com.vedic.app.data.notes.NotesRepository
import com.vedic.app.data.scripture.ContentPackInstaller
import com.vedic.app.data.scripture.PackCatalogEntry
import com.vedic.app.data.scripture.PackInstallState
import com.vedic.app.data.scripture.ScriptureDetailModel
import com.vedic.app.data.scripture.ScriptureRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class SettingsStorageUiState(
    val bundledScriptures: List<ScriptureDetailModel> = emptyList(),
    val packCatalog: List<PackCatalogEntry> = emptyList(),
    val installStates: Map<String, PackInstallState> = emptyMap(),
    val cacheSizeBytes: Long = 0L,
    val statusBanner: String? = null,
)

@HiltViewModel
class SettingsStorageViewModel @Inject constructor(
    scriptureRepository: ScriptureRepository,
    private val packInstaller: ContentPackInstaller,
    @param:ApplicationContext private val context: Context,
) : ViewModel() {

    private val catalogFlow = flow { emit(packInstaller.loadCatalog()) }
    private val cacheRefreshTrigger = MutableStateFlow(0)
    private val statusBanner = MutableStateFlow<String?>(null)

    private val cacheBytesFlow = combine(cacheRefreshTrigger, packInstaller.installStates) { _, _ ->
        withContext(Dispatchers.IO) { computeDirectorySize(context.cacheDir) }
    }

    val uiState: StateFlow<SettingsStorageUiState> = combine(
        scriptureRepository.observeBundledScriptures(),
        catalogFlow,
        packInstaller.installStates,
        cacheBytesFlow,
        statusBanner,
    ) { scriptures, catalog, states, cacheBytes, banner ->
        SettingsStorageUiState(
            bundledScriptures = scriptures,
            packCatalog = catalog,
            installStates = states,
            cacheSizeBytes = cacheBytes,
            statusBanner = banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsStorageUiState(),
    )

    fun installBundledPack(packId: String) {
        viewModelScope.launch {
            val result = packInstaller.installBundledAssetPack(packId)
            statusBanner.value = result.fold(
                onSuccess = { "Installed ${it.scriptureId} (${it.verseCount} passages)" },
                onFailure = { it.message ?: "Pack installation failed" },
            )
            cacheRefreshTrigger.value += 1
        }
    }

    fun importPackFromUri(uri: Uri) {
        viewModelScope.launch {
            val result = packInstaller.installFromSafUri(uri)
            statusBanner.value = result.fold(
                onSuccess = { "Imported ${it.scriptureId} (${it.verseCount} passages)" },
                onFailure = { it.message ?: "Pack import failed" },
            )
            cacheRefreshTrigger.value += 1
        }
    }

    fun clearTemporaryCache() {
        viewModelScope.launch {
            val deletedBytes = withContext(Dispatchers.IO) {
                val before = computeDirectorySize(context.cacheDir)
                context.cacheDir.listFiles().orEmpty().forEach { child ->
                    if (child.isDirectory) child.deleteRecursively() else child.delete()
                }
                val after = computeDirectorySize(context.cacheDir)
                (before - after).coerceAtLeast(0L)
            }
            cacheRefreshTrigger.value += 1
            statusBanner.value = "Cleared ${formatBytes(deletedBytes)} of temporary cache"
        }
    }

    fun dismissBanner() {
        statusBanner.value = null
    }
}

data class SettingsBackupUiState(
    val activeNotesCount: Int = 0,
    val notebooksCount: Int = 0,
    val bookmarksCount: Int = 0,
    val highlightsCount: Int = 0,
    val statusBanner: String? = null,
)

@HiltViewModel
class SettingsBackupViewModel @Inject constructor(
    private val notesRepository: NotesRepository,
) : ViewModel() {

    private val statusBanner = MutableStateFlow<String?>(null)

    val uiState: StateFlow<SettingsBackupUiState> = combine(
        notesRepository.observeActiveNotes(),
        notesRepository.observeNotebooks(),
        notesRepository.observeBookmarks(),
        notesRepository.observeHighlights(),
        statusBanner,
    ) { notes, notebooks, bookmarks, highlights, banner ->
        SettingsBackupUiState(
            activeNotesCount = notes.size,
            notebooksCount = notebooks.size,
            bookmarksCount = bookmarks.size,
            highlightsCount = highlights.size,
            statusBanner = banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsBackupUiState(),
    )

    suspend fun buildPlainJsonBackup(): String =
        NotesBackupSerializer.encodeJson(notesRepository.exportPayload())

    suspend fun buildMarkdownZipBackup(): ByteArray =
        NotesBackupSerializer.encodeMarkdownZip(notesRepository.exportPayload())

    suspend fun buildHtmlBackup(): String =
        NotesBackupSerializer.encodeHtml(notesRepository.exportPayload())

    suspend fun buildEncryptedVaultBackup(passphrase: CharArray): ByteArray =
        notesRepository.exportEncryptedBackup(passphrase)

    fun importBackupBytes(
        bytes: ByteArray,
        passphrase: CharArray?,
        sandboxDir: File,
    ) {
        viewModelScope.launch {
            runCatching {
                if (passphrase != null) {
                    notesRepository.importEncryptedBackup(bytes, passphrase, sandboxDir)
                } else {
                    val payload = NotesBackupSerializer.decodeJson(bytes.decodeToString())
                    notesRepository.importPayload(payload)
                }
            }.onSuccess {
                statusBanner.value = "Backup restored cleanly"
            }.onFailure { err ->
                statusBanner.value = "Restore failed: ${err.message ?: "invalid backup"}"
            }
        }
    }

    fun reportStatus(message: String) {
        statusBanner.value = message
    }

    fun dismissBanner() {
        statusBanner.value = null
    }
}

data class SettingsAiUiState(
    val localOnlyAiMode: Boolean = false,
    val providers: List<AiProviderProfile> = emptyList(),
    val localModels: List<LocalAiModelInfo> = emptyList(),
    val deviceCapability: DeviceAiCapability = DeviceAiCapability(0.0, 0L, ""),
    val statusBanner: String? = null,
) {
    val activeProvider: AiProviderProfile?
        get() = providers.firstOrNull { it.isActive } ?: providers.firstOrNull()
}

@HiltViewModel
class SettingsAiViewModel @Inject constructor(
    private val aiRepository: AiRepository,
    private val settingsStore: VedicSettingsStore,
) : ViewModel() {

    private val statusBanner = MutableStateFlow<String?>(null)
    private val capabilityFlow = flow {
        aiRepository.ensureDefaultProvidersSeeded()
        emit(aiRepository.getDeviceAiCapability())
    }

    val uiState: StateFlow<SettingsAiUiState> = combine(
        settingsStore.localOnlyAiMode,
        aiRepository.observeProviders(),
        aiRepository.observeLocalModels(),
        capabilityFlow,
        statusBanner,
    ) { localOnly, providers, models, capability, banner ->
        SettingsAiUiState(
            localOnlyAiMode = localOnly,
            providers = providers,
            localModels = models,
            deviceCapability = capability,
            statusBanner = banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsAiUiState(),
    )

    fun setLocalOnlyAiMode(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setLocalOnlyAiMode(enabled)
        }
    }

    fun selectActiveProvider(providerId: String) {
        viewModelScope.launch {
            aiRepository.setActiveProvider(providerId)
            statusBanner.value = "Active AI provider updated"
        }
    }

    fun testProviderConnection(provider: AiProviderProfile) {
        viewModelScope.launch {
            val result = aiRepository.testProviderConnection(provider)
            statusBanner.value = result.message
        }
    }

    fun dismissBanner() {
        statusBanner.value = null
    }
}

data class SettingsInfoUiState(
    val bundledScriptures: List<ScriptureDetailModel> = emptyList(),
    val totalVersesLoaded: Int = 0,
)

@HiltViewModel
class SettingsInfoViewModel @Inject constructor(
    scriptureRepository: ScriptureRepository,
) : ViewModel() {
    val uiState: StateFlow<SettingsInfoUiState> = combine(
        scriptureRepository.observeBundledScriptures(),
        scriptureRepository.observePlannedCatalog(),
    ) { scriptures, _ ->
        SettingsInfoUiState(
            bundledScriptures = scriptures,
            totalVersesLoaded = scriptures.sumOf { it.totalVerses },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsInfoUiState(),
    )
}

private fun computeDirectorySize(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    var total = 0L
    dir.listFiles().orEmpty().forEach { child ->
        total += if (child.isDirectory) computeDirectorySize(child) else child.length()
    }
    return total
}

internal fun formatBytes(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return "%.1f KB".format(kb)
    val mb = kb / 1024.0
    return "%.1f MB".format(mb)
}
