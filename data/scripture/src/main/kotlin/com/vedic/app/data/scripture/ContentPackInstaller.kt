package com.vedic.app.data.scripture

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.vedic.app.core.common.Dispatcher
import com.vedic.app.core.common.VedicDispatchers
import com.vedic.app.core.database.VedicCorpusDatabase
import com.vedic.app.core.database.corpus.CommentaryEntity
import com.vedic.app.core.database.corpus.ContentLicenseEntity
import com.vedic.app.core.database.corpus.ContentSourceEntity
import com.vedic.app.core.database.corpus.CorpusDao
import com.vedic.app.core.database.corpus.CrossReferenceEntity
import com.vedic.app.core.database.corpus.EditionEntity
import com.vedic.app.core.database.corpus.ScriptureEntity
import com.vedic.app.core.database.corpus.SectionEntity
import com.vedic.app.core.database.corpus.TranslationEntity
import com.vedic.app.core.database.corpus.VerseEntity
import com.vedic.app.core.database.user.UserKnowledgeDao
import com.vedic.app.core.model.AnchorStatus
import com.vedic.app.core.security.SafeZipValidator
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request

@Singleton
class ContentPackInstaller @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val corpusDb: VedicCorpusDatabase,
    private val corpusDao: CorpusDao,
    private val userDao: UserKnowledgeDao,
    @param:Dispatcher(VedicDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {
    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val _installStates = MutableStateFlow<Map<String, PackInstallState>>(emptyMap())
    val installStates: StateFlow<Map<String, PackInstallState>> = _installStates.asStateFlow()

    suspend fun loadCatalog(): List<PackCatalogEntry> = withContext(ioDispatcher) {
        runCatching {
            val raw = context.assets.open("packs/pack_catalog.json").bufferedReader().use { it.readText() }
            json.decodeFromString<PackCatalogDocument>(raw).packs
        }.getOrDefault(emptyList())
    }

    suspend fun installBundledAssetPack(
        packId: String,
        markAsBundled: Boolean = false,
    ): Result<PackInstallResult> = withContext(ioDispatcher) {
        runCatching {
            val catalog = loadCatalog()
            val entry = catalog.firstOrNull { it.packId == packId }
                ?: error("Unknown content pack '$packId'")
            setState(packId, PackInstallState.Installing(10, "Extracting verified archive…"))

            val stagingDir = File(context.cacheDir, "vpack_staging").apply { mkdirs() }
            val tempArchive = File(stagingDir, "$packId.vpack")
            try {
                context.assets.open(entry.assetPath).use { input ->
                    FileOutputStream(tempArchive).use { output ->
                        input.copyTo(output)
                    }
                }
                setState(packId, PackInstallState.Installing(35, "Verifying SHA-256 integrity…"))
                installVpackFile(
                    archiveFile = tempArchive,
                    expectedSha256 = entry.sha256,
                    trackKey = packId,
                    markAsBundled = markAsBundled,
                )
            } finally {
                tempArchive.delete()
            }
        }.also { result ->
            result.onSuccess { clearState(packId) }
            result.onFailure { err -> setState(packId, PackInstallState.Failed(err.message ?: "Install failed")) }
        }
    }

    suspend fun installFromSafUri(uri: Uri): Result<PackInstallResult> = withContext(ioDispatcher) {
        val tempKey = "custom-import"
        runCatching {
            setState(tempKey, PackInstallState.Installing(15, "Reading selected .vpack archive…"))
            val stagingDir = File(context.cacheDir, "vpack_staging").apply { mkdirs() }
            val tempArchive = File(stagingDir, "saf_import_${System.currentTimeMillis()}.vpack")
            try {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(tempArchive).use { output -> input.copyTo(output) }
                } ?: throw IOException("Unable to open selected document.")
                installVpackFile(tempArchive, expectedSha256 = null, trackKey = tempKey)
            } finally {
                tempArchive.delete()
            }
        }.also { res ->
            res.onSuccess { clearState(tempKey) }
            res.onFailure { err -> setState(tempKey, PackInstallState.Failed(err.message ?: "Import failed")) }
        }
    }

    suspend fun downloadAndInstallRemote(
        packId: String,
        downloadUrl: String,
        expectedSha256: String,
        client: OkHttpClient = OkHttpClient(),
        onProgress: (Int) -> Unit = {},
    ): Result<PackInstallResult> = withContext(ioDispatcher) {
        runCatching {
            val isHttpsOrLocalTest = downloadUrl.startsWith("https://", ignoreCase = true) ||
                downloadUrl.startsWith("http://127.0.0.1") ||
                downloadUrl.startsWith("http://localhost")
            if (!isHttpsOrLocalTest) {
                throw SecurityException("Plaintext HTTP pack downloads are blocked outside localhost tests.")
            }

            val downloadsDir = File(context.filesDir, "pack_downloads").apply { mkdirs() }
            val partFile = File(downloadsDir, "$packId.vpack.part")
            val finalFile = File(downloadsDir, "$packId.vpack")
            val existingBytes = if (partFile.exists()) partFile.length() else 0L

            val requestBuilder = Request.Builder().url(downloadUrl)
            if (existingBytes > 0L) {
                requestBuilder.header("Range", "bytes=$existingBytes-")
            }

            setState(packId, PackInstallState.Installing(5, "Downloading pack…"))
            client.newCall(requestBuilder.build()).execute().use { response ->
                if (!response.isSuccessful && response.code != 206) {
                    throw IOException("HTTP ${response.code} downloading $packId")
                }
                val appendMode = response.code == 206 && existingBytes > 0L
                val body = response.body
                val remainingLen = body.contentLength()
                val totalExpected = if (appendMode && remainingLen > 0) existingBytes + remainingLen else remainingLen

                var copied = if (appendMode) existingBytes else 0L
                body.byteStream().use { input ->
                    FileOutputStream(partFile, appendMode).use { output ->
                        val buf = ByteArray(16_384)
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            output.write(buf, 0, read)
                            copied += read
                            if (totalExpected > 0) {
                                val pct = ((copied * 60) / totalExpected).toInt().coerceIn(5, 65)
                                setState(packId, PackInstallState.Installing(pct, "Downloading (${copied / 1024} KB)…"))
                                onProgress(pct)
                            }
                        }
                    }
                }
            }

            if (finalFile.exists()) finalFile.delete()
            if (!partFile.renameTo(finalFile)) {
                partFile.copyTo(finalFile, overwrite = true)
                partFile.delete()
            }

            try {
                installVpackFile(finalFile, expectedSha256 = expectedSha256, trackKey = packId)
            } finally {
                finalFile.delete()
            }
        }.also { res ->
            res.onSuccess { clearState(packId) }
            res.onFailure { err -> setState(packId, PackInstallState.Failed(err.message ?: "Download failed")) }
        }
    }

    suspend fun installVpackFile(
        archiveFile: File,
        expectedSha256: String?,
        trackKey: String = archiveFile.nameWithoutExtension,
        markAsBundled: Boolean = false,
    ): PackInstallResult = withContext(ioDispatcher) {
        val actualSha = computeSha256(archiveFile)
        if (!expectedSha256.isNullOrBlank() && !actualSha.equals(expectedSha256, ignoreCase = true)) {
            throw SecurityException("SHA-256 verification failed for ${archiveFile.name}: expected $expectedSha256, got $actualSha")
        }

        val extractDir = File(context.cacheDir, "vpack_extract_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            var metaFile: File? = null
            var passagesFile: File? = null
            var entryCount = 0
            var totalBytes = 0L

            ZipInputStream(FileInputStream(archiveFile)).use { zis ->
                while (true) {
                    val entry = zis.nextEntry ?: break
                    if (entry.isDirectory) {
                        zis.closeEntry()
                        continue
                    }
                    entryCount += 1
                    SafeZipValidator.validateLimits(
                        entryCount = entryCount,
                        totalUncompressedBytes = totalBytes,
                        maxEntries = 16,
                        maxBytes = 128L * 1024L * 1024L,
                    )
                    val target = SafeZipValidator.resolveSafeTarget(extractDir, entry.name)
                    target.parentFile?.mkdirs()
                    FileOutputStream(target).use { out ->
                        val buffer = ByteArray(16_384)
                        while (true) {
                            val read = zis.read(buffer)
                            if (read <= 0) break
                            totalBytes += read
                            SafeZipValidator.validateLimits(
                                entryCount = entryCount,
                                totalUncompressedBytes = totalBytes,
                                maxEntries = 16,
                                maxBytes = 128L * 1024L * 1024L,
                            )
                            out.write(buffer, 0, read)
                        }
                    }
                    when (target.name) {
                        "meta.json" -> metaFile = target
                        "passages.json" -> passagesFile = target
                    }
                    zis.closeEntry()
                }
            }

            val resolvedMeta = metaFile ?: throw IOException("Missing meta.json inside pack archive")
            val resolvedPassages = passagesFile ?: throw IOException("Missing passages.json inside pack archive")

            val meta = json.decodeFromString<PackedMetaDocument>(resolvedMeta.readText(Charsets.UTF_8))
            validatePackLicenseAndSources(meta)

            setState(trackKey, PackInstallState.Installing(55, "Parsing ${meta.scripture.romanTitle}…"))
            val passages = json.decodeFromString<List<PackedPassageDto>>(resolvedPassages.readText(Charsets.UTF_8))

            setState(trackKey, PackInstallState.Installing(75, "Indexing ${passages.size} passages into offline database…"))
            insertIntoCorpusTransaction(meta, passages, markAsBundled = markAsBundled)

            setState(trackKey, PackInstallState.Installing(92, "Reconciling personal notes & anchors…"))
            val reconciled = reconcileUserAnchorsForEdition(
                editionId = meta.edition.id,
                contentVersion = meta.edition.contentVersion,
                passages = passages,
            )

            PackInstallResult(
                scriptureId = meta.scripture.id,
                verseCount = passages.size,
                reconciledAnchors = reconciled,
                sha256 = actualSha,
            )
        } finally {
            extractDir.deleteRecursively()
        }
    }

    suspend fun uninstallPack(scriptureId: String) = withContext(ioDispatcher) {
        require(scriptureId != "bhagavad-gita") {
            "Pre-bundled Bhagavad Gita cannot be uninstalled."
        }
        corpusDao.deleteScriptureById(scriptureId)
    }

    private fun validatePackLicenseAndSources(meta: PackedMetaDocument) {
        if (meta.scripture.id in BLOCKED_SCRIPTURE_IDS) {
            throw SecurityException("Blocked/unverified scripture '${meta.scripture.id}' cannot be installed.")
        }
        if (meta.edition.licenseId in BLOCKED_LICENSE_IDS) {
            throw SecurityException("License '${meta.edition.licenseId}' is held out and blocked from installation.")
        }
        val forbiddenSource = meta.sources.firstOrNull { src ->
            src.repositoryUrl.contains("vedicheritage.gov.in", ignoreCase = true)
        }
        if (forbiddenSource != null) {
            throw SecurityException("Source '${forbiddenSource.repositoryUrl}' requires written IGNCA permission.")
        }
    }

    private suspend fun insertIntoCorpusTransaction(
        meta: PackedMetaDocument,
        passages: List<PackedPassageDto>,
        markAsBundled: Boolean = false,
    ) {
        val sc = meta.scripture
        val ed = meta.edition

        val licenseEntities = meta.licenses.map { lic ->
            ContentLicenseEntity(
                licenseId = lic.licenseId,
                spdxId = lic.spdxId,
                name = lic.name,
                url = lic.url,
                isPublicDomain = lic.isPublicDomain,
                allowsCommercial = lic.allowsCommercial,
                requiresAttribution = lic.requiresAttribution,
                requiresShareAlike = lic.requiresShareAlike,
            )
        }
        val sourceEntities = meta.sources.map { src ->
            ContentSourceEntity(
                sourceId = src.sourceId,
                name = src.name,
                repositoryUrl = src.repositoryUrl,
                commitHash = src.commitHash,
                retrievedAt = src.retrievedAt,
                editor = src.editor,
                notes = src.notes,
            )
        }
        val existingFavorite = corpusDao.observeScriptureById(sc.id).first()?.isFavorite ?: false
        val scriptureEntity = ScriptureEntity(
            id = sc.id,
            category = sc.category,
            originalTitle = sc.originalTitle,
            romanTitle = sc.romanTitle,
            subtitle = sc.subtitle,
            primaryLanguageCode = sc.primaryLanguageCode,
            primaryScriptCode = sc.primaryScriptCode,
            hierarchyTemplate = sc.hierarchyTemplate,
            totalVerses = passages.size,
            availabilityStatus = if (markAsBundled) com.vedic.app.core.model.AvailabilityStatus.BUNDLED.name else sc.availabilityStatus,
            recensionNote = sc.recensionNote,
            isFavorite = existingFavorite,
        )
        val editionEntity = EditionEntity(
            id = ed.id,
            scriptureId = ed.scriptureId,
            slug = ed.slug,
            title = ed.title,
            recension = ed.recension,
            tradition = ed.tradition,
            publicationYear = ed.publicationYear,
            sourceId = ed.sourceId,
            licenseId = ed.licenseId,
            contentVersion = ed.contentVersion,
        )
        val sectionEntities = meta.sections.map { sec ->
            SectionEntity(
                id = sec.id,
                editionId = sec.editionId,
                parentSectionId = sec.parentSectionId,
                levelName = sec.levelName,
                sectionNumber = sec.sectionNumber,
                code = sec.code,
                titleOriginal = sec.titleOriginal,
                titleEn = sec.titleEn,
                titleHi = sec.titleHi,
                titleOr = sec.titleOr,
                summary = sec.summary,
                verseCount = sec.verseCount,
                displayOrder = sec.displayOrder,
            )
        }

        val verseEntities = ArrayList<VerseEntity>(passages.size)
        val translationEntities = ArrayList<TranslationEntity>()
        val commentaryEntities = ArrayList<CommentaryEntity>()
        val crossRefEntities = ArrayList<CrossReferenceEntity>()

        for (p in passages) {
            val sectionId = "${p.editionId}:ch:${p.sectionNumber}"
            val searchTrBlob = p.translations.joinToString(" ") { it.text }.take(2_000)
            verseEntities.add(
                VerseEntity(
                    passageUrn = p.passageUrn,
                    scriptureId = p.scriptureId,
                    editionId = p.editionId,
                    sectionId = sectionId,
                    canonicalRef = p.canonicalRef,
                    verseOrder = p.verseOrder,
                    speaker = p.speaker,
                    meter = p.meter,
                    originalText = p.originalText,
                    normalizedSearchText = p.normalizedSearchText,
                    transliterationIast = p.transliterationIast,
                    wordMeaningsRaw = p.wordMeaningsRaw,
                    searchTranslationsBlob = searchTrBlob,
                    contentChecksum = p.contentChecksum,
                    isVariantRecension = p.isVariantRecension,
                ),
            )
            p.translations.forEachIndexed { i, tr ->
                translationEntities.add(
                    TranslationEntity(
                        id = "${p.passageUrn}:tr:${tr.language}:${tr.translatorId}:${i + 1}",
                        passageUrn = p.passageUrn,
                        languageCode = tr.language,
                        translatorId = tr.translatorId,
                        translatorName = tr.translatorName,
                        sourceId = tr.sourceId,
                        licenseId = tr.licenseId,
                        classification = tr.classification,
                        text = tr.text,
                        contentChecksum = sha256String(tr.text),
                    ),
                )
            }
            p.commentaries.forEachIndexed { i, cm ->
                commentaryEntities.add(
                    CommentaryEntity(
                        id = "${p.passageUrn}:cm:${cm.language}:${cm.authorId}:${i + 1}",
                        passageUrn = p.passageUrn,
                        languageCode = cm.language,
                        authorId = cm.authorId,
                        authorName = cm.authorName,
                        tradition = cm.tradition,
                        sourceId = cm.sourceId,
                        licenseId = cm.licenseId,
                        classification = cm.classification,
                        text = cm.text,
                    ),
                )
            }
            p.crossReferences.forEachIndexed { i, cr ->
                crossRefEntities.add(
                    CrossReferenceEntity(
                        id = "${p.passageUrn}:xref:${cr.relationType}:${i + 1}",
                        sourceUrn = p.passageUrn,
                        targetUrn = cr.targetUrn,
                        relationType = cr.relationType,
                        note = cr.note,
                    ),
                )
            }
        }

        corpusDb.withTransaction {
            corpusDao.upsertLicenses(licenseEntities)
            corpusDao.upsertSources(sourceEntities)
            corpusDao.upsertScriptures(listOf(scriptureEntity))
            corpusDao.upsertEditions(listOf(editionEntity))
            sectionEntities.chunked(400).forEach { corpusDao.upsertSections(it) }
            verseEntities.chunked(400).forEach { corpusDao.upsertVerses(it) }
            translationEntities.chunked(400).forEach { corpusDao.upsertTranslations(it) }
            commentaryEntities.chunked(400).forEach { corpusDao.upsertCommentaries(it) }
            crossRefEntities.chunked(400).forEach { corpusDao.upsertCrossReferences(it) }
        }
    }

    private suspend fun reconcileUserAnchorsForEdition(
        editionId: String,
        contentVersion: String,
        passages: List<PackedPassageDto>,
    ): Int {
        val anchors = userDao.getAnchorsForEdition(editionId)
        if (anchors.isEmpty()) return 0
        val passagesByUrn = passages.associateBy { it.passageUrn }
        var reconciledCount = 0
        for (anchor in anchors) {
            val updated = passagesByUrn[anchor.passageUrn]
            if (updated == null) {
                userDao.updateAnchorReconciliation(
                    anchorId = anchor.id,
                    startOffset = anchor.startOffset,
                    endOffset = anchor.endOffset,
                    contentVersion = contentVersion,
                    contentChecksum = anchor.contentChecksum,
                    status = AnchorStatus.ORPHANED_PRESERVED.name,
                )
                reconciledCount++
                continue
            }
            if (updated.contentChecksum == anchor.contentChecksum) continue

            val newIdx = if (anchor.exactQuote.isNotEmpty()) {
                updated.originalText.indexOf(anchor.exactQuote)
            } else {
                -1
            }
            if (newIdx >= 0) {
                userDao.updateAnchorReconciliation(
                    anchorId = anchor.id,
                    startOffset = newIdx,
                    endOffset = newIdx + anchor.exactQuote.length,
                    contentVersion = contentVersion,
                    contentChecksum = updated.contentChecksum,
                    status = AnchorStatus.RELOCATED.name,
                )
            } else {
                userDao.updateAnchorReconciliation(
                    anchorId = anchor.id,
                    startOffset = anchor.startOffset,
                    endOffset = anchor.endOffset,
                    contentVersion = contentVersion,
                    contentChecksum = updated.contentChecksum,
                    status = AnchorStatus.ORPHANED_PRESERVED.name,
                )
            }
            reconciledCount++
        }
        return reconciledCount
    }

    private fun setState(packId: String, state: PackInstallState) {
        _installStates.update { it + (packId to state) }
    }

    private fun clearState(packId: String) {
        _installStates.update { it - packId }
    }

    private fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        FileInputStream(file).use { input ->
            val buf = ByteArray(32_768)
            while (true) {
                val read = input.read(buf)
                if (read <= 0) break
                digest.update(buf, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun sha256String(raw: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(raw.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    companion object {
        val BLOCKED_LICENSE_IDS = setOf("held-out-restricted")
        val BLOCKED_SCRIPTURE_IDS = setOf("narasaraopet-hora-sastra")
    }
}
