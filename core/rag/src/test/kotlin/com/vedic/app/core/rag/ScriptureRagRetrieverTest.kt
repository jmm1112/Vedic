package com.vedic.app.core.rag

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.database.VedicCorpusDatabase
import com.vedic.app.core.database.VedicUserDatabase
import com.vedic.app.core.database.corpus.ContentLicenseEntity
import com.vedic.app.core.database.corpus.ContentSourceEntity
import com.vedic.app.core.database.corpus.EditionEntity
import com.vedic.app.core.database.corpus.ScriptureEntity
import com.vedic.app.core.database.corpus.SectionEntity
import com.vedic.app.core.database.corpus.VerseEntity
import com.vedic.app.core.database.user.NoteEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ScriptureRagRetrieverTest {

    private lateinit var corpusDb: VedicCorpusDatabase
    private lateinit var userDb: VedicUserDatabase

    @Before
    fun setup() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        corpusDb = Room.inMemoryDatabaseBuilder(context, VedicCorpusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        userDb = Room.inMemoryDatabaseBuilder(context, VedicUserDatabase::class.java)
            .allowMainThreadQueries()
            .build()

        val cDao = corpusDb.corpusDao()
        cDao.upsertLicenses(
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
        cDao.upsertSources(
            listOf(
                ContentSourceEntity(
                    sourceId = "src",
                    name = "Test",
                    repositoryUrl = "https://example.org",
                    commitHash = "abc",
                    retrievedAt = "2026-12-03",
                    editor = null,
                    notes = null,
                ),
            ),
        )
        cDao.upsertScriptures(
            listOf(
                ScriptureEntity(
                    id = "bhagavad-gita",
                    category = "ITIHASA",
                    originalTitle = "श्रीमद्भगवद्गीता",
                    romanTitle = "Bhagavad Gita",
                    subtitle = "Song of God",
                    primaryLanguageCode = "sa",
                    primaryScriptCode = "Deva",
                    hierarchyTemplate = "Chapter -> Verse",
                    totalVerses = 701,
                    availabilityStatus = "BUNDLED_OFFLINE",
                    recensionNote = null,
                    isFavorite = false,
                ),
            ),
        )
        cDao.upsertEditions(listOf(EditionEntity("ed-1", "bhagavad-gita", "ed-1", "Ed", "701", null, null, "src", "pd", "1.0")))
        cDao.upsertSections(listOf(SectionEntity("sec-2", "ed-1", null, "Chapter", 2, "2", "सांख्ययोगः", "Sankhya", null, null, null, 72, 2)))
        cDao.upsertVerses(
            listOf(
                VerseEntity(
                    passageUrn = "vedic:bg:2.47",
                    scriptureId = "bhagavad-gita",
                    editionId = "ed-1",
                    sectionId = "sec-2",
                    canonicalRef = "2.47",
                    verseOrder = 1,
                    speaker = "Krishna",
                    meter = "Anushtup",
                    originalText = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन ।",
                    normalizedSearchText = "karmany evadhikaras te ma phalesu kadacana",
                    transliterationIast = null,
                    wordMeaningsRaw = null,
                    searchTranslationsBlob = "equanimity selfless duty action",
                    contentChecksum = "chk-1",
                ),
            ),
        )

        userDb.userKnowledgeDao().upsertNote(
            NoteEntity(
                id = "n-private",
                notebookId = null,
                title = "Personal Equanimity Journal",
                markdownBody = "Practicing equanimity and selfless duty at work today.",
                aiAssistedSummary = null,
                isPinned = false,
                isArchived = false,
                deletedAtEpochMs = null,
                createdAtEpochMs = 100L,
                updatedAtEpochMs = 100L,
            ),
        )
    }

    @After
    fun tearDown() {
        corpusDb.close()
        userDb.close()
    }

    @Test
    fun respectsIncludeUserNotesOptInAndFocusPassageUrn() = runTest {
        val retriever = ScriptureRagRetriever(corpusDb.corpusDao(), userDb.userKnowledgeDao())

        val withoutNotes = retriever.retrieveContext(
            query = "How does equanimity apply to duty?",
            focusPassageUrn = "vedic:bg:2.47",
            includeUserNotes = false,
        )
        assertThat(withoutNotes.passages.map { it.passageUrn }).contains("vedic:bg:2.47")
        assertThat(withoutNotes.notes).isEmpty()

        val withNotes = retriever.retrieveContext(
            query = "How does equanimity apply to duty?",
            focusPassageUrn = "vedic:bg:2.47",
            includeUserNotes = true,
        )
        assertThat(withNotes.passages.map { it.passageUrn }).contains("vedic:bg:2.47")
        assertThat(withNotes.notes.map { it.noteId }).containsExactly("n-private")
    }
}
