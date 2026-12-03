package com.vedic.app.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.database.corpus.ContentLicenseEntity
import com.vedic.app.core.database.corpus.ContentSourceEntity
import com.vedic.app.core.database.corpus.EditionEntity
import com.vedic.app.core.database.corpus.ScriptureEntity
import com.vedic.app.core.database.corpus.SectionEntity
import com.vedic.app.core.database.corpus.VerseEntity
import com.vedic.app.core.database.user.AnnotationAnchorEntity
import com.vedic.app.core.database.user.NoteAnchorCrossRef
import com.vedic.app.core.database.user.NoteEntity
import com.vedic.app.core.database.user.NoteLinkEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class VedicDatabasesTest {

    private lateinit var corpusDb: VedicCorpusDatabase
    private lateinit var userDb: VedicUserDatabase

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        corpusDb = Room.inMemoryDatabaseBuilder(context, VedicCorpusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        userDb = Room.inMemoryDatabaseBuilder(context, VedicUserDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        corpusDb.close()
        userDb.close()
    }

    @Test
    fun corpusFtsIndexesSanskritAndEnglishAndUserDatabaseStoresBacklinksIndependently() = runTest {
        val corpusDao = corpusDb.corpusDao()
        corpusDao.upsertLicenses(
            listOf(
                ContentLicenseEntity(
                    licenseId = "pd",
                    spdxId = "CC0-1.0",
                    name = "Public Domain",
                    url = "https://creativecommons.org/publicdomain/zero/1.0/",
                    isPublicDomain = true,
                    allowsCommercial = true,
                    requiresAttribution = false,
                    requiresShareAlike = false,
                ),
            ),
        )
        corpusDao.upsertSources(
            listOf(
                ContentSourceEntity(
                    sourceId = "gita-gita",
                    name = "gita/gita",
                    repositoryUrl = "https://github.com/gita/gita",
                    commitHash = "c6fce39595445768876ddbb8d1268a9c935e1d2b",
                    retrievedAt = "2026-12-03",
                    editor = null,
                    notes = null,
                ),
            ),
        )
        corpusDao.upsertScriptures(
            listOf(
                ScriptureEntity(
                    id = "bhagavad-gita",
                    category = "ITIHASA_EPICS",
                    originalTitle = "श्रीमद्भगवद्गीता",
                    romanTitle = "Srimad Bhagavad Gita",
                    subtitle = "Song of the Divine",
                    primaryLanguageCode = "sa",
                    primaryScriptCode = "Deva",
                    hierarchyTemplate = "CHAPTER_VERSE",
                    totalVerses = 701,
                    availabilityStatus = "BUNDLED",
                    recensionNote = "Includes 13.1 Arjuna variant",
                ),
            ),
        )
        corpusDao.upsertEditions(
            listOf(
                EditionEntity(
                    id = "bg-core",
                    scriptureId = "bhagavad-gita",
                    slug = "core",
                    title = "Core Critical/Standard",
                    recension = "701-verse",
                    tradition = "Universal",
                    publicationYear = null,
                    sourceId = "gita-gita",
                    licenseId = "pd",
                    contentVersion = "1.0.0",
                ),
            ),
        )
        corpusDao.upsertSections(
            listOf(
                SectionEntity(
                    id = "bg-ch-2",
                    editionId = "bg-core",
                    parentSectionId = null,
                    levelName = "Chapter",
                    sectionNumber = 2,
                    code = "2",
                    titleOriginal = "साङ्ख्ययोग",
                    titleEn = "Sankhya Yoga",
                    titleHi = "सांख्ययोग",
                    titleOr = "ସାଂଖ୍ୟଯୋଗ",
                    summary = null,
                    verseCount = 72,
                    displayOrder = 2,
                ),
            ),
        )
        corpusDao.upsertVerses(
            listOf(
                VerseEntity(
                    passageUrn = "vedic:bg:2.47",
                    scriptureId = "bhagavad-gita",
                    editionId = "bg-core",
                    sectionId = "bg-ch-2",
                    canonicalRef = "2.47",
                    verseOrder = 47,
                    speaker = "Sri Bhagavan",
                    meter = "Anushtup",
                    originalText = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।",
                    normalizedSearchText = "karmany evadhikaras te ma phalesu kadacana",
                    transliterationIast = "karmaṇy evādhikāras te mā phaleṣu kadācana",
                    wordMeaningsRaw = null,
                    searchTranslationsBlob = "right to action never to the fruits",
                    contentChecksum = "abc123",
                ),
            ),
        )

        val hits = corpusDao.searchVersesFts("karmany*")
        assertThat(hits).hasSize(1)
        assertThat(hits.first().passageUrn).isEqualTo("vedic:bg:2.47")

        val userDao = userDb.userKnowledgeDao()
        userDao.insertAnchor(
            AnnotationAnchorEntity(
                id = "anc-1",
                targetKind = "VERSE",
                scriptureId = "bhagavad-gita",
                editionId = "bg-core",
                sectionId = "bg-ch-2",
                passageUrn = "vedic:bg:2.47",
                endPassageUrn = null,
                lineNumber = null,
                languageCode = "sa",
                scriptCode = "Deva",
                translationId = null,
                translatorId = null,
                commentaryId = null,
                targetField = "original_text",
                startOffset = 0,
                endOffset = 18,
                exactQuote = "कर्मण्येवाधिकारस्ते",
                prefixContext = "",
                suffixContext = " मा फलेषु",
                contentVersion = "1.0.0",
                contentChecksum = "abc123",
                anchorStatus = "VALID",
                createdAtEpochMs = 1_000L,
            ),
        )
        userDao.upsertNote(
            NoteEntity(
                id = "note-1",
                notebookId = null,
                title = "Karma Yoga Reflection",
                markdownBody = "Action without attachment to results.",
                createdAtEpochMs = 1_000L,
                updatedAtEpochMs = 1_000L,
            ),
        )
        userDao.upsertNote(
            NoteEntity(
                id = "note-2",
                notebookId = null,
                title = "Gita & Exam Stress",
                markdownBody = "Linked to Karma Yoga Reflection.",
                createdAtEpochMs = 2_000L,
                updatedAtEpochMs = 2_000L,
            ),
        )
        userDao.linkNoteToAnchor(NoteAnchorCrossRef("note-1", "anc-1"))
        userDao.linkNotes(NoteLinkEntity("note-2", "note-1"))

        assertThat(userDao.getBacklinksForNote("note-1").map { it.id }).containsExactly("note-2")
        assertThat(userDao.searchNotesFts("attachment")).hasSize(1)
    }
}
