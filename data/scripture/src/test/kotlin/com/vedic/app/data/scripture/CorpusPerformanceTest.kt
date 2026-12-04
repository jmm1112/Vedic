package com.vedic.app.data.scripture

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.database.VedicCorpusDatabase
import com.vedic.app.core.database.corpus.ContentLicenseEntity
import com.vedic.app.core.database.corpus.ContentSourceEntity
import com.vedic.app.core.database.corpus.EditionEntity
import com.vedic.app.core.database.corpus.ScriptureEntity
import com.vedic.app.core.database.corpus.SectionEntity
import com.vedic.app.core.database.corpus.VerseEntity
import kotlin.system.measureNanoTime
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CorpusPerformanceTest {

    private lateinit var db: VedicCorpusDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, VedicCorpusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun offlineFtsVerseQueryCompletesWithinFiftyMillisBudget() = runBlocking {
        val dao = db.corpusDao()
        dao.upsertLicenses(
            listOf(
                ContentLicenseEntity(
                    licenseId = "pd",
                    spdxId = "Unlicense",
                    name = "PD",
                    url = "https://unlicense.org",
                    isPublicDomain = true,
                    allowsCommercial = true,
                    requiresAttribution = false,
                    requiresShareAlike = false,
                ),
            ),
        )
        dao.upsertSources(
            listOf(
                ContentSourceEntity(
                    sourceId = "src",
                    name = "Bench Source",
                    repositoryUrl = "https://github.com/vedic",
                    commitHash = null,
                    retrievedAt = "2026-12-04T00:00:00Z",
                    editor = null,
                    notes = null,
                ),
            ),
        )
        dao.upsertScriptures(
            listOf(
                ScriptureEntity(
                    id = "bench",
                    category = "ITIHASA_EPICS",
                    originalTitle = "परीक्षा",
                    romanTitle = "Bench",
                    subtitle = "Perf",
                    primaryLanguageCode = "sa",
                    primaryScriptCode = "Deva",
                    hierarchyTemplate = "CHAPTER_VERSE",
                    totalVerses = 700,
                    availabilityStatus = "BUNDLED",
                    recensionNote = null,
                    isFavorite = false,
                ),
            ),
        )
        dao.upsertEditions(
            listOf(
                EditionEntity(
                    id = "bench-core",
                    scriptureId = "bench",
                    slug = "bench",
                    title = "Bench",
                    recension = "Standard",
                    tradition = null,
                    publicationYear = null,
                    sourceId = "src",
                    licenseId = "pd",
                    contentVersion = "1.0.0",
                ),
            ),
        )
        dao.upsertSections(
            listOf(
                SectionEntity(
                    id = "bench-core:ch:1",
                    editionId = "bench-core",
                    parentSectionId = null,
                    levelName = "Chapter",
                    sectionNumber = 1,
                    code = "1",
                    titleOriginal = "अध्यायः",
                    titleEn = "Chapter 1",
                    titleHi = null,
                    titleOr = null,
                    summary = null,
                    verseCount = 700,
                    displayOrder = 1,
                ),
            ),
        )
        val verses = (1..700).map { i ->
            VerseEntity(
                passageUrn = "vedic:bench:1.$i",
                scriptureId = "bench",
                editionId = "bench-core",
                sectionId = "bench-core:ch:1",
                canonicalRef = "1.$i",
                verseOrder = i,
                speaker = null,
                meter = null,
                originalText = "धर्मक्षेत्रे कुरुक्षेत्रे श्लोक $i",
                normalizedSearchText = if (i == 47) "dharmakshetre karmanyeva adhikaraste" else "dharmakshetre shloka $i",
                transliterationIast = "dharmakṣetre śloka $i",
                wordMeaningsRaw = null,
                searchTranslationsBlob = if (i == 47) "action duty outcome detachment" else "righteousness path verse $i",
                contentChecksum = "0".repeat(64),
                isVariantRecension = false,
            )
        }
        dao.upsertVerses(verses)

        // Warm once then time realistic user query
        dao.searchVersesFts("dharmakshetre*", 50)
        val elapsedNs = measureNanoTime {
            val hits = dao.searchVersesFts("karmanyeva*", 50)
            assertThat(hits.map { it.passageUrn }).contains("vedic:bench:1.47")
        }
        val elapsedMs = elapsedNs / 1_000_000.0
        assertThat(elapsedMs).isLessThan(50.0)
    }
}
