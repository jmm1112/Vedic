package com.vedic.app.data.scripture

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.common.IndicUnicodeNormalizer
import com.vedic.app.core.database.VedicCorpusDatabase
import com.vedic.app.core.database.VedicUserDatabase
import com.vedic.app.core.database.corpus.ContentLicenseEntity
import com.vedic.app.core.database.corpus.ContentSourceEntity
import com.vedic.app.core.database.corpus.EditionEntity
import com.vedic.app.core.database.corpus.ScriptureEntity
import com.vedic.app.core.database.corpus.SectionEntity
import com.vedic.app.core.database.corpus.TranslationEntity
import com.vedic.app.core.database.corpus.VerseEntity
import com.vedic.app.core.model.ScriptOption
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OfflineScriptureRepositoryTest {

    private lateinit var corpusDb: VedicCorpusDatabase
    private lateinit var userDb: VedicUserDatabase
    private lateinit var repository: OfflineScriptureRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        corpusDb = Room.inMemoryDatabaseBuilder(context, VedicCorpusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        userDb = Room.inMemoryDatabaseBuilder(context, VedicUserDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = OfflineScriptureRepository(
            corpusDao = corpusDb.corpusDao(),
            userDao = userDb.userKnowledgeDao(),
            ioDispatcher = Dispatchers.Unconfined,
        )
    }

    @After
    fun tearDown() {
        corpusDb.close()
        userDb.close()
    }

    @Test
    fun repositoryTracksGenuineDwellCompletionBookmarksTransliterationAndFtsSearch() = runTest {
        seedSingleVerse()

        val passagesOdia = repository.observePassagesForScripture(
            scriptureId = "bhagavad-gita",
            editionId = "bg-701",
            displayScript = ScriptOption.ODIA,
        ).first()
        assertThat(passagesOdia).hasSize(1)
        val passage = passagesOdia.single()
        assertThat(passage.displayScriptIsTransliterated).isTrue()
        assertThat(passage.displayScriptText).contains("କର୍ମ")
        assertThat(passage.isCompleted).isFalse()

        // Short dwell (<2500ms) must NOT fabricate verse completion
        repository.recordVerifiedVerseRead(
            scriptureId = "bhagavad-gita",
            editionId = "bg-701",
            passageUrn = passage.passageUrn,
            sectionId = passage.sectionId,
            dwellMs = 900L,
        )
        assertThat(
            repository.observePassagesForScripture("bhagavad-gita", "bg-701", ScriptOption.DEVANAGARI)
                .first().single().isCompleted,
        ).isFalse()

        // Sustained dwell (>=2500ms) marks verse complete and increments reading stats
        repository.recordVerifiedVerseRead(
            scriptureId = "bhagavad-gita",
            editionId = "bg-701",
            passageUrn = passage.passageUrn,
            sectionId = passage.sectionId,
            dwellMs = 2_000L,
        )
        assertThat(
            repository.observePassagesForScripture("bhagavad-gita", "bg-701", ScriptOption.DEVANAGARI)
                .first().single().isCompleted,
        ).isTrue()

        // Bookmark toggle works cleanly
        repository.toggleVerseBookmark(passage)
        assertThat(repository.observeReadingStats().first().bookmarksCount).isEqualTo(1)
        repository.toggleVerseBookmark(passage)
        assertThat(repository.observeReadingStats().first().bookmarksCount).isEqualTo(0)

        // Direct ref + transliteration search
        val refHits = repository.searchCorpus("BG 2:47")
        assertThat(refHits.first().matchKind).isEqualTo(SearchMatchKind.EXACT_REFERENCE)

        val ftsHits = repository.searchCorpus("karmany")
        assertThat(ftsHits.map { it.passageUrn }).contains("vedic:bg:2.47")
    }

    @Test
    fun streakComputationCountsConsecutiveDaysAccurately() {
        val today = LocalDate.of(2026, 12, 3)
        val days = setOf(today, today.minusDays(1), today.minusDays(2), today.minusDays(5))
        assertThat(OfflineScriptureRepository.computeStreakDays(days, today)).isEqualTo(3)
        assertThat(OfflineScriptureRepository.computeStreakDays(emptySet(), today)).isEqualTo(0)
    }

    private suspend fun seedSingleVerse() {
        val dao = corpusDb.corpusDao()
        dao.upsertLicenses(
            listOf(
                ContentLicenseEntity("pd", "CC0-1.0", "PD", "https://example.org", true, true, false, false),
            ),
        )
        dao.upsertSources(
            listOf(
                ContentSourceEntity("src", "gita", "https://github.com/gita/gita", "c6fce3", "2026-12-03", null, null),
            ),
        )
        dao.upsertScriptures(
            listOf(
                ScriptureEntity("bhagavad-gita", "ITIHASA_EPICS", "गीता", "Bhagavad Gita", "Song", "sa", "Deva", "CHAPTER_VERSE", 1, "BUNDLED", null),
            ),
        )
        dao.upsertEditions(
            listOf(
                EditionEntity("bg-701", "bhagavad-gita", "gita", "701", "701", null, 1935, "src", "pd", "1.0.0"),
            ),
        )
        dao.upsertSections(
            listOf(
                SectionEntity("bg-701:ch:2", "bg-701", null, "Chapter", 2, "2", "सांख्ययोग", "Sankhya Yoga", null, null, null, 1, 2),
            ),
        )
        val sanskrit = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।"
        dao.upsertVerses(
            listOf(
                VerseEntity(
                    passageUrn = "vedic:bg:2.47",
                    scriptureId = "bhagavad-gita",
                    editionId = "bg-701",
                    sectionId = "bg-701:ch:2",
                    canonicalRef = "2.47",
                    verseOrder = 1,
                    speaker = null,
                    meter = null,
                    originalText = sanskrit,
                    normalizedSearchText = IndicUnicodeNormalizer.normalizeForSearch("$sanskrit karmanyevadhikaraste"),
                    transliterationIast = "karmaṇyevādhikāraste mā phaleṣu kadācana",
                    wordMeaningsRaw = "karmaṇi—action alone; adhikāraḥ—right",
                    searchTranslationsBlob = "but you have only the right to work",
                    contentChecksum = "abc",
                    isVariantRecension = false,
                ),
            ),
        )
        dao.upsertTranslations(
            listOf(
                TranslationEntity(
                    id = "tr1",
                    passageUrn = "vedic:bg:2.47",
                    languageCode = "en",
                    translatorId = "purohit-swami",
                    translatorName = "Shri Purohit Swami",
                    sourceId = "src",
                    licenseId = "pd",
                    classification = "VERIFIED_PUBLISHED_COMMENTARY",
                    text = "But you have only the right to work.",
                    contentChecksum = "def",
                ),
            ),
        )
    }
}
