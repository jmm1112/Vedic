package com.vedic.app.data.notes

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.database.VedicCorpusDatabase
import com.vedic.app.core.database.VedicUserDatabase
import com.vedic.app.core.model.AnchorStatus
import com.vedic.app.core.model.HighlightStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OfflineNotesRepositoryTest {

    private lateinit var corpusDb: VedicCorpusDatabase
    private lateinit var userDb: VedicUserDatabase
    private lateinit var repo: OfflineNotesRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        corpusDb = Room.inMemoryDatabaseBuilder(context, VedicCorpusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        userDb = Room.inMemoryDatabaseBuilder(context, VedicUserDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = OfflineNotesRepository(
            userDao = userDb.userKnowledgeDao(),
            corpusDao = corpusDb.corpusDao(),
            ioDispatcher = Dispatchers.Unconfined,
        )
    }

    @After
    fun tearDown() {
        corpusDb.close()
        userDb.close()
    }

    @Test
    fun notesBacklinksVersionsHighlightsAndPackUpdateAnchorSurvivalWorkEndToEnd() = runTest {
        val nbId = repo.createNotebook("Gita Reflections")
        val targetId = repo.saveNote(
            noteId = null,
            title = "Equanimity",
            markdownBody = "Samatvam yoga uchyate #bhagavad-gita",
            notebookId = nbId,
        )
        val sourceId = repo.saveNote(
            noteId = null,
            title = "Karma Yoga Practice",
            markdownBody = "Linked to [[Equanimity]] and vedic:bg:2.47 #karma",
            notebookId = nbId,
            saveVersionSnapshot = true,
        )

        val equanimityLoaded = repo.getNoteById(targetId)!!
        assertThat(equanimityLoaded.incomingBacklinkNoteIds).containsExactly(sourceId)

        // Update & verify version snapshot restoration
        repo.saveNote(
            noteId = sourceId,
            title = "Karma Yoga Practice v2",
            markdownBody = "Edited markdown #karma",
            notebookId = nbId,
            saveVersionSnapshot = true,
        )
        val versions = repo.observeNoteVersions(sourceId).first()
        assertThat(versions.size).isAtLeast(2)
        val originalVer = versions.last()
        repo.restoreNoteVersion(sourceId, originalVer)
        assertThat(repo.getNoteById(sourceId)!!.markdownBody).contains("[[Equanimity]]")

        // Create highlight and survive simulated corpus update
        repo.createHighlight(
            scriptureId = "bhagavad-gita",
            editionId = "bg-701",
            sectionId = "bg-701:ch:2",
            passageUrn = "vedic:bg:2.47",
            targetField = "original_text",
            fullText = "Karmanyeva adhikaraste",
            startOffset = 11,
            endOffset = 22,
            contentChecksum = "hash-old",
            colorToken = "gold",
            style = HighlightStyle.BACKGROUND,
        )

        val reconciledCount = repo.reconcileAnchorsForUpdatedPassage(
            editionId = "bg-701",
            passageUrn = "vedic:bg:2.47",
            updatedText = "Sri Bhagavan: Karmanyeva adhikaraste",
            updatedVersion = "1.1.0",
            updatedChecksum = "hash-new",
        )
        assertThat(reconciledCount).isAtLeast(1)
        val highlights = repo.observeHighlights().first()
        assertThat(highlights.single().anchor.status).isEqualTo(AnchorStatus.RELOCATED)
        assertThat(highlights.single().anchor.exactQuote).isEqualTo("adhikaraste")

        // Knowledge Graph includes notes, verse, notebook, and tags
        val graph = repo.observeKnowledgeGraph().first()
        assertThat(graph.nodes.map { it.kind }).contains(KnowledgeGraphNodeKind.NOTE)
        assertThat(graph.nodes.map { it.kind }).contains(KnowledgeGraphNodeKind.VERSE)
        assertThat(graph.edges).isNotEmpty()
    }
}
