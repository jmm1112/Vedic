package com.vedic.app.data.scripture

import com.vedic.app.core.common.Dispatcher
import com.vedic.app.core.common.IndicUnicodeNormalizer
import com.vedic.app.core.common.VedicDispatchers
import com.vedic.app.core.database.corpus.CorpusDao
import com.vedic.app.core.database.corpus.ScriptureEntity
import com.vedic.app.core.database.corpus.VerseEntity
import com.vedic.app.core.database.user.AnnotationAnchorEntity
import com.vedic.app.core.database.user.BookmarkEntity
import com.vedic.app.core.database.user.ReadingProgressEntity
import com.vedic.app.core.database.user.UserKnowledgeDao
import com.vedic.app.core.database.user.VerseReadEventEntity
import com.vedic.app.core.localisation.IndicTransliterator
import com.vedic.app.core.model.AnchorStatus
import com.vedic.app.core.model.AnnotationTargetKind
import com.vedic.app.core.model.AvailabilityStatus
import com.vedic.app.core.model.ExplanationClassification
import com.vedic.app.core.model.HierarchyTemplate
import com.vedic.app.core.model.hierarchyProfile
import com.vedic.app.core.model.PassageUrn
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.model.ScriptureCategory
import com.vedic.app.core.model.hierarchyProfile
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class OfflineScriptureRepository @Inject constructor(
    private val corpusDao: CorpusDao,
    private val userDao: UserKnowledgeDao,
    @param:Dispatcher(VedicDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) : ScriptureRepository {

    override fun observeBundledScriptures(): Flow<List<ScriptureDetailModel>> =
        combine(
            corpusDao.observeAllScriptures(),
            userDao.observeAllReadingProgress(),
        ) { scriptures, progressList ->
            val progressByScripture = progressList.associateBy { it.scriptureId }
            scriptures.map { entity ->
                val progress = progressByScripture[entity.id]
                val editionId = progress?.editionId ?: corpusDao.getPrimaryEditionId(entity.id) ?: defaultEditionIdFor(entity.id)
                val langs = corpusDao.getAvailableTranslationLanguagesForScripture(entity.id)
                entity.toSummaryDetail(
                    editionId = editionId,
                    completedCount = progress?.completedVersesCount ?: 0,
                    lastPassageUrn = progress?.lastPassageUrn,
                    lastReadAtEpochMs = progress?.updatedAtEpochMs,
                    availableTranslationLanguages = langs,
                )
            }
        }.flowOn(ioDispatcher)

    override fun observePlannedCatalog(): Flow<List<LibraryRoadmapCatalogItem>> =
        corpusDao.observeAllScriptures().map { installed ->
            val installedIds = installed.map { it.id }.toSet()
            PlannedCatalogRegistry.roadmapItems.filterNot { it.id in installedIds }
        }.flowOn(ioDispatcher)

    override fun observeScriptureDetails(scriptureId: String): Flow<ScriptureDetailModel?> =
        combine(
            corpusDao.observeScriptureById(scriptureId),
            corpusDao.observeEditionsForScripture(scriptureId),
            userDao.observeReadingProgress(scriptureId),
            userDao.observeCompletedVerseUrns(scriptureId),
        ) { scripture, editions, progress, completedUrns ->
            scripture ?: return@combine null
            val primaryEdition = editions.firstOrNull()
            val source = primaryEdition?.let { corpusDao.getSourceById(it.sourceId) }
            val license = primaryEdition?.let { corpusDao.getLicenseById(it.licenseId) }
            val langs = corpusDao.getAvailableTranslationLanguagesForScripture(scripture.id)
            scripture.toSummaryDetail(
                editionId = primaryEdition?.id ?: defaultEditionIdFor(scripture.id),
                editionTitle = primaryEdition?.title ?: scripture.romanTitle,
                editionRecension = primaryEdition?.recension ?: "",
                sourceName = source?.name,
                sourceRepositoryUrl = source?.repositoryUrl,
                sourceCommitHash = source?.commitHash,
                licenseName = license?.name,
                licenseSpdxId = license?.spdxId,
                completedCount = completedUrns.size,
                lastPassageUrn = progress?.lastPassageUrn,
                lastReadAtEpochMs = progress?.updatedAtEpochMs,
                availableTranslationLanguages = langs,
            )
        }.flowOn(ioDispatcher)

    override fun observeSections(editionId: String): Flow<List<SectionSummaryModel>> =
        corpusDao.observeSections(editionId).map { list ->
            list.map { s ->
                SectionSummaryModel(
                    id = s.id,
                    editionId = s.editionId,
                    sectionNumber = s.sectionNumber,
                    code = s.code,
                    levelName = s.levelName,
                    titleOriginal = s.titleOriginal,
                    titleEn = s.titleEn,
                    titleHi = s.titleHi,
                    titleOr = s.titleOr,
                    summary = s.summary,
                    verseCount = s.verseCount,
                    displayOrder = s.displayOrder,
                    firstPassageUrn = corpusDao.getFirstPassageUrnInSection(s.id),
                )
            }
        }.flowOn(ioDispatcher)

    override fun observeReadingStats(): Flow<ReadingStatsSummary> =
        combine(
            userDao.observeAllVerseReadEvents(),
            userDao.observeBookmarkCount(),
        ) { events, bookmarks ->
            val completed = events.filter { it.markedComplete }
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            val days = completed.map {
                Instant.ofEpochMilli(it.firstReadEpochMs).atZone(zone).toLocalDate()
            }.toSet()
            val todayCount = completed.count {
                Instant.ofEpochMilli(it.firstReadEpochMs).atZone(zone).toLocalDate() == today
            }
            ReadingStatsSummary(
                totalVersesCompleted = completed.size,
                versesCompletedToday = todayCount,
                currentStreakDays = computeStreakDays(days, today),
                bookmarksCount = bookmarks,
            )
        }.flowOn(ioDispatcher)

    override fun observeDailyVerse(): Flow<DailyVerseSnapshot?> =
        combine(
            corpusDao.observeAllScriptures(),
            userDao.observeBookmarkedPassageUrns(),
        ) { scriptures, bookmarkedUrns ->
            val primaryScripture = scriptures.firstOrNull { it.id == "bhagavad-gita" }
                ?: scriptures.firstOrNull { it.totalVerses in 50..2000 }
                ?: scriptures.firstOrNull()
                ?: return@combine null
            val daySeed = LocalDate.now().toEpochDay().toInt()
            val total = primaryScripture.totalVerses.coerceAtLeast(1)
            val order = ((daySeed % total) + total) % total + 1
            val editionId = corpusDao.getPrimaryEditionId(primaryScripture.id) ?: defaultEditionIdFor(primaryScripture.id)
            val verse = corpusDao.getVerseByOrder(editionId, order)
                ?: corpusDao.getVerseByOrder(editionId, 1)
                ?: return@combine null
            val translations = corpusDao.getTranslationsForVerse(verse.passageUrn)
            val primary = translations.firstOrNull { it.translatorId == "purohit-swami" }
                ?: translations.firstOrNull { it.languageCode == "en" }
                ?: translations.firstOrNull()
            val hierarchy = runCatching { HierarchyTemplate.valueOf(primaryScripture.hierarchyTemplate) }
                .getOrDefault(HierarchyTemplate.CHAPTER_VERSE)
            val profile = hierarchy.hierarchyProfile()
            val refParts = verse.canonicalRef.split('.')
            val sectionLabel = if (refParts.size == 2) {
                "${profile.primaryDivisionType.singularLabel} ${refParts[0]} · ${profile.leafUnitType.singularLabel} ${refParts[1]}"
            } else {
                verse.canonicalRef
            }
            DailyVerseSnapshot(
                scriptureId = primaryScripture.id,
                scriptureTitle = primaryScripture.romanTitle,
                sectionTitle = sectionLabel,
                passageUrn = verse.passageUrn,
                canonicalRef = verse.canonicalRef,
                originalText = verse.originalText,
                transliterationIast = verse.transliterationIast,
                primaryTranslation = primary?.text,
                translatorName = primary?.translatorName,
                isBookmarked = verse.passageUrn in bookmarkedUrns,
            )
        }.flowOn(ioDispatcher)

    override fun observePassagesForScripture(
        scriptureId: String,
        editionId: String,
        displayScript: ScriptOption,
    ): Flow<List<PassageStudyModel>> =
        buildPassagesFlow(
            scriptureId = scriptureId,
            versesFlow = corpusDao.observeVersesForEdition(editionId),
            displayScript = displayScript,
        )

    override fun observePassagesInSection(
        scriptureId: String,
        sectionId: String,
        displayScript: ScriptOption,
    ): Flow<List<PassageStudyModel>> =
        buildPassagesFlow(
            scriptureId = scriptureId,
            versesFlow = corpusDao.observeVersesInSection(sectionId),
            displayScript = displayScript,
        )

    override suspend fun getPrimaryEditionId(scriptureId: String): String = withContext(ioDispatcher) {
        corpusDao.getPrimaryEditionId(scriptureId) ?: defaultEditionIdFor(scriptureId)
    }

    private fun buildPassagesFlow(
        scriptureId: String,
        versesFlow: Flow<List<VerseEntity>>,
        displayScript: ScriptOption,
    ): Flow<List<PassageStudyModel>> =
        combine(
            corpusDao.observeScriptureById(scriptureId),
            versesFlow,
            userDao.observeCompletedVerseUrns(scriptureId),
            userDao.observeBookmarkedPassageUrns(),
            combine(userDao.observeAllAnchors(), userDao.observeAllNoteAnchors()) { anchors, noteAnchors ->
                val urnByAnchor = anchors.associate { it.id to it.passageUrn }
                noteAnchors.mapNotNull { urnByAnchor[it.anchorId] }.groupingBy { it }.eachCount()
            },
        ) { scripture, verses, completedUrns, bookmarkedUrns, noteCountsByUrn ->
            if (verses.isEmpty()) return@combine emptyList()
            val isDevanagariSource = scripture?.primaryScriptCode?.equals("Deva", ignoreCase = true) ?: true
            val resolvedScriptCode = if (isDevanagariSource) {
                displayScript.code
            } else {
                scripture.primaryScriptCode
            }
            val isTranslitDisplay = isDevanagariSource && displayScript.isTransliteratedFromDevanagari
            val completedSet = completedUrns.toSet()
            val bookmarkedSet = bookmarkedUrns.toSet()
            val allTranslations = verses.chunked(250).flatMap { chunk ->
                corpusDao.getTranslationsForVerses(chunk.map { it.passageUrn })
            }.groupBy { it.passageUrn }
            val allCommentaries = verses.chunked(250).flatMap { chunk ->
                corpusDao.getCommentariesForVerses(chunk.map { it.passageUrn })
            }.groupBy { it.passageUrn }
            val allCrossRefs = verses.chunked(250).flatMap { chunk ->
                corpusDao.getCrossReferencesForVerses(chunk.map { it.passageUrn })
            }.groupBy { it.sourceUrn }

            verses.map { v ->
                val convertedText = if (!isDevanagariSource || displayScript == ScriptOption.DEVANAGARI) {
                    v.originalText
                } else {
                    IndicTransliterator.transliterateFromDevanagari(v.originalText, displayScript)
                }
                PassageStudyModel(
                    passageUrn = v.passageUrn,
                    scriptureId = v.scriptureId,
                    editionId = v.editionId,
                    sectionId = v.sectionId,
                    canonicalRef = v.canonicalRef,
                    verseOrder = v.verseOrder,
                    speaker = v.speaker,
                    originalText = v.originalText,
                    displayScriptText = convertedText,
                    displayScriptCode = resolvedScriptCode,
                    displayScriptIsTransliterated = isTranslitDisplay,
                    transliterationIast = v.transliterationIast,
                    wordTokens = WordMeaningParser.parse(v.wordMeaningsRaw),
                    contentChecksum = v.contentChecksum,
                    isVariantRecension = v.isVariantRecension,
                    translations = allTranslations[v.passageUrn].orEmpty().map { tr ->
                        TranslationModel(
                            id = tr.id,
                            languageCode = tr.languageCode,
                            translatorId = tr.translatorId,
                            translatorName = tr.translatorName,
                            sourceId = tr.sourceId,
                            licenseId = tr.licenseId,
                            classification = runCatching {
                                ExplanationClassification.valueOf(tr.classification)
                            }.getOrDefault(ExplanationClassification.VERIFIED_PUBLISHED_COMMENTARY),
                            text = tr.text,
                        )
                    },
                    commentaries = allCommentaries[v.passageUrn].orEmpty().map { cm ->
                        CommentaryModel(
                            id = cm.id,
                            languageCode = cm.languageCode,
                            authorId = cm.authorId,
                            authorName = cm.authorName,
                            tradition = cm.tradition,
                            sourceId = cm.sourceId,
                            licenseId = cm.licenseId,
                            classification = runCatching {
                                ExplanationClassification.valueOf(cm.classification)
                            }.getOrDefault(ExplanationClassification.VERIFIED_PUBLISHED_COMMENTARY),
                            text = cm.text,
                        )
                    },
                    crossReferences = allCrossRefs[v.passageUrn].orEmpty().map { cr ->
                        CrossReferenceModel(
                            id = cr.id,
                            sourceUrn = cr.sourceUrn,
                            targetUrn = cr.targetUrn,
                            relationType = cr.relationType,
                            note = cr.note,
                        )
                    },
                    isCompleted = v.passageUrn in completedSet,
                    isBookmarked = v.passageUrn in bookmarkedSet,
                    linkedNoteCount = noteCountsByUrn[v.passageUrn] ?: 0,
                )
            }
        }.flowOn(ioDispatcher)

    override suspend fun toggleScriptureFavorite(scriptureId: String) = withContext(ioDispatcher) {
        val current = corpusDao.observeScriptureById(scriptureId).first() ?: return@withContext
        corpusDao.updateScriptureFavorite(scriptureId, !current.isFavorite)
    }

    override suspend fun updateCurrentPosition(
        scriptureId: String,
        editionId: String,
        passageUrn: String,
        sectionId: String,
    ) = withContext(ioDispatcher) {
        val completedCount = userDao.observeCompletedVerseUrns(scriptureId).first().size
        userDao.upsertReadingProgress(
            ReadingProgressEntity(
                scriptureId = scriptureId,
                editionId = editionId,
                lastPassageUrn = passageUrn,
                lastSectionId = sectionId,
                completedVersesCount = completedCount,
                updatedAtEpochMs = System.currentTimeMillis(),
            ),
        )
    }

    override suspend fun recordVerifiedVerseRead(
        scriptureId: String,
        editionId: String,
        passageUrn: String,
        sectionId: String,
        dwellMs: Long,
        explicitComplete: Boolean?,
    ) = withContext(ioDispatcher) {
        val now = System.currentTimeMillis()
        val prev = userDao.getVerseReadEvent(passageUrn)
        val totalDwell = (prev?.dwellMs ?: 0L) + dwellMs.coerceAtLeast(0L)
        val shouldComplete = explicitComplete ?: (prev?.markedComplete == true || totalDwell >= MIN_VERIFIED_DWELL_MS)

        userDao.upsertVerseReadEvent(
            VerseReadEventEntity(
                passageUrn = passageUrn,
                scriptureId = scriptureId,
                firstReadEpochMs = prev?.firstReadEpochMs ?: now,
                dwellMs = totalDwell,
                markedComplete = shouldComplete,
            ),
        )
        val completedCount = userDao.observeCompletedVerseUrns(scriptureId).first().size
        userDao.upsertReadingProgress(
            ReadingProgressEntity(
                scriptureId = scriptureId,
                editionId = editionId,
                lastPassageUrn = passageUrn,
                lastSectionId = sectionId,
                completedVersesCount = completedCount,
                updatedAtEpochMs = now,
            ),
        )
    }

    override suspend fun toggleVerseBookmark(passage: PassageStudyModel) = withContext(ioDispatcher) {
        val existingBookmarks = userDao.observeBookmarksForPassage(passage.passageUrn).first()
        if (existingBookmarks.isNotEmpty()) {
            existingBookmarks.forEach { bookmark ->
                userDao.deleteBookmarkById(bookmark.id)
            }
            return@withContext
        }

        val now = System.currentTimeMillis()
        val anchorId = "anchor-${UUID.randomUUID()}"
        val urn = PassageUrn.parseOrNull(passage.passageUrn) ?: PassageUrn(passage.passageUrn)
        val scriptureMeta = corpusDao.observeScriptureById(passage.scriptureId).first()
        userDao.insertAnchor(
            AnnotationAnchorEntity(
                id = anchorId,
                targetKind = AnnotationTargetKind.VERSE.name,
                scriptureId = passage.scriptureId,
                editionId = passage.editionId,
                sectionId = passage.sectionId,
                passageUrn = urn.value,
                endPassageUrn = null,
                lineNumber = null,
                languageCode = scriptureMeta?.primaryLanguageCode ?: "sa",
                scriptCode = scriptureMeta?.primaryScriptCode ?: "Deva",
                translationId = null,
                translatorId = null,
                commentaryId = null,
                targetField = "original_text",
                startOffset = 0,
                endOffset = passage.originalText.length,
                exactQuote = passage.originalText.take(240),
                prefixContext = "",
                suffixContext = "",
                contentVersion = "1.0.0",
                contentChecksum = passage.contentChecksum,
                anchorStatus = AnchorStatus.VALID.name,
                createdAtEpochMs = now,
            ),
        )
        userDao.insertBookmark(
            BookmarkEntity(
                id = "bm-${UUID.randomUUID()}",
                anchorId = anchorId,
                title = "${scriptureMeta?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef}",
                category = "Verse",
                createdAtEpochMs = now,
            ),
        )
    }

    override suspend fun searchCorpus(
        rawQuery: String,
        scriptureFilter: String?,
        limit: Int,
    ): List<CorpusSearchHit> = withContext(ioDispatcher) {
        val trimmed = rawQuery.trim()
        if (trimmed.isEmpty()) return@withContext emptyList()

        val hits = LinkedHashMap<String, CorpusSearchHit>()

        val scriptureTitles = corpusDao.getAllScripturesOnce().associate { it.id to it.romanTitle }
        val ref = FtsQueryBuilder.extractCanonicalVerseRef(trimmed)
        if (ref != null) {
            val matchedDirect = if (scriptureFilter != null) {
                listOfNotNull(corpusDao.getVerseByCanonicalRef(scriptureFilter, ref))
            } else {
                corpusDao.getVersesByCanonicalRefAnyScripture(ref)
            }
            matchedDirect.forEach { directVerse ->
                val primaryTr = corpusDao.getTranslationsForVerse(directVerse.passageUrn).firstOrNull()
                hits[directVerse.passageUrn] = directVerse.toSearchHit(
                    scriptureTitle = scriptureTitles[directVerse.scriptureId] ?: directVerse.scriptureId,
                    translationSnippet = primaryTr?.text,
                    matchKind = SearchMatchKind.EXACT_REFERENCE,
                )
            }
        }

        val ftsQuery = FtsQueryBuilder.toSafeFtsPrefixQuery(trimmed)
        if (ftsQuery != null) {
            val verses = if (scriptureFilter != null) {
                corpusDao.searchVersesFtsInScripture(ftsQuery, scriptureFilter, limit)
            } else {
                corpusDao.searchVersesFts(ftsQuery, limit)
            }
            val normalizedQuery = IndicUnicodeNormalizer.normalizeForSearch(trimmed)
            val translationsByUrn = verses.chunked(200).flatMap { chunk ->
                corpusDao.getTranslationsForVerses(chunk.map { it.passageUrn })
            }.groupBy { it.passageUrn }

            for (v in verses) {
                if (hits.containsKey(v.passageUrn)) continue
                val primaryTr = translationsByUrn[v.passageUrn].orEmpty().firstOrNull()
                val matchKind = classifyMatchKind(v, primaryTr?.text, normalizedQuery)
                hits[v.passageUrn] = v.toSearchHit(
                    scriptureTitle = scriptureTitles[v.scriptureId] ?: v.scriptureId,
                    translationSnippet = primaryTr?.text,
                    matchKind = matchKind,
                )
            }
        }

        hits.values.toList()
    }

    private fun classifyMatchKind(
        verse: VerseEntity,
        translationText: String?,
        normalizedQuery: String,
    ): SearchMatchKind {
        if (verse.originalText.contains(normalizedQuery, ignoreCase = true)) {
            return SearchMatchKind.ORIGINAL_SCRIPT
        }
        val iastFolded = IndicUnicodeNormalizer.normalizeForSearch(verse.transliterationIast.orEmpty())
        if (iastFolded.contains(normalizedQuery)) {
            return SearchMatchKind.TRANSLITERATION
        }
        if (translationText != null && IndicUnicodeNormalizer.normalizeForSearch(translationText).contains(normalizedQuery)) {
            return SearchMatchKind.TRANSLATION
        }
        return SearchMatchKind.ORIGINAL_SCRIPT
    }

    private fun VerseEntity.toSearchHit(
        scriptureTitle: String,
        translationSnippet: String?,
        matchKind: SearchMatchKind,
    ): CorpusSearchHit = CorpusSearchHit(
        passageUrn = passageUrn,
        scriptureId = scriptureId,
        scriptureTitle = scriptureTitle,
        sectionId = sectionId,
        canonicalRef = canonicalRef,
        verseOrder = verseOrder,
        originalSnippet = originalText,
        transliterationSnippet = transliterationIast,
        translationSnippet = translationSnippet,
        matchKind = matchKind,
    )

    private fun ScriptureEntity.toSummaryDetail(
        editionId: String,
        editionTitle: String = romanTitle,
        editionRecension: String = "",
        sourceName: String? = null,
        sourceRepositoryUrl: String? = null,
        sourceCommitHash: String? = null,
        licenseName: String? = null,
        licenseSpdxId: String? = null,
        completedCount: Int = 0,
        lastPassageUrn: String? = null,
        lastReadAtEpochMs: Long? = null,
        availableTranslationLanguages: List<String> = emptyList(),
    ): ScriptureDetailModel = ScriptureDetailModel(
        id = id,
        category = runCatching { ScriptureCategory.valueOf(category) }.getOrDefault(ScriptureCategory.ITIHASA_EPICS),
        originalTitle = originalTitle,
        romanTitle = romanTitle,
        subtitle = subtitle,
        primaryLanguageCode = primaryLanguageCode,
        primaryScriptCode = primaryScriptCode,
        hierarchyTemplate = runCatching { HierarchyTemplate.valueOf(hierarchyTemplate) }.getOrDefault(HierarchyTemplate.CHAPTER_VERSE),
        totalVerses = totalVerses,
        availability = runCatching { AvailabilityStatus.valueOf(availabilityStatus) }.getOrDefault(AvailabilityStatus.BUNDLED),
        recensionNote = recensionNote,
        isFavorite = isFavorite,
        editionId = editionId,
        editionTitle = editionTitle,
        editionRecension = editionRecension,
        sourceName = sourceName,
        sourceRepositoryUrl = sourceRepositoryUrl,
        sourceCommitHash = sourceCommitHash,
        licenseName = licenseName,
        licenseSpdxId = licenseSpdxId,
        completedVersesCount = completedCount,
        lastPassageUrn = lastPassageUrn,
        lastReadAtEpochMs = lastReadAtEpochMs,
        availableTranslationLanguages = availableTranslationLanguages,
    )

    private fun defaultEditionIdFor(scriptureId: String): String = when (scriptureId) {
        "bhagavad-gita" -> "bg-701"
        else -> "$scriptureId-core"
    }

    companion object {
        const val MIN_VERIFIED_DWELL_MS = 2_500L

        fun computeStreakDays(days: Set<LocalDate>, today: LocalDate): Int {
            if (days.isEmpty()) return 0
            var cursor = if (today in days) today else if (today.minusDays(1) in days) today.minusDays(1) else return 0
            var streak = 0
            while (cursor in days) {
                streak++
                cursor = cursor.minusDays(1)
            }
            return streak
        }
    }
}
