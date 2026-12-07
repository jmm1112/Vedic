package com.vedic.app.data.notes

import com.google.common.truth.Truth.assertThat
import java.io.File
import kotlin.io.path.createTempDirectory
import org.junit.Test

class NotesBackupVerificationTest {

    private fun samplePayload(): VedicBackupPayload = VedicBackupPayload(
        exportedAtEpochMs = 1_750_000_000_000L,
        notebooks = listOf(
            BackupNotebook(
                id = "nb-1",
                title = "Gita Reflections",
                colorToken = "saffron",
                createdAtEpochMs = 100L,
                updatedAtEpochMs = 100L,
            ),
        ),
        notes = listOf(
            BackupNote(
                id = "note-1",
                notebookId = "nb-1",
                title = "Karma Yoga Study",
                markdownBody = "Reflection on [[Bhagavad Gita 2.47]]",
                createdAtEpochMs = 100L,
                updatedAtEpochMs = 200L,
            ),
        ),
        tags = listOf(BackupTag("tag-1", "karma-yoga", "gold")),
        anchors = listOf(
            BackupAnchor(
                id = "anc-bm",
                targetKind = "PASSAGE",
                scriptureId = "bhagavad-gita",
                editionId = "bg-ed",
                sectionId = "bg-ch-2",
                passageUrn = "vedic:bg:2.47",
                languageCode = "sa",
                scriptCode = "Deva",
                targetField = "original_text",
                startOffset = 0,
                endOffset = 10,
                exactQuote = "कर्मण्येवाधिकारस्ते",
                prefixContext = "",
                suffixContext = "",
                contentVersion = "1",
                contentChecksum = "chk",
                anchorStatus = "EXACT",
                createdAtEpochMs = 100L,
            ),
            BackupAnchor(
                id = "anc-hl",
                targetKind = "PASSAGE",
                scriptureId = "bhagavad-gita",
                editionId = "bg-ed",
                sectionId = "bg-ch-2",
                passageUrn = "vedic:bg:2.48",
                languageCode = "sa",
                scriptCode = "Deva",
                targetField = "original_text",
                startOffset = 0,
                endOffset = 10,
                exactQuote = "योगस्थः कुरु कर्माणि",
                prefixContext = "",
                suffixContext = "",
                contentVersion = "1",
                contentChecksum = "chk2",
                anchorStatus = "EXACT",
                createdAtEpochMs = 100L,
            ),
        ),
        bookmarks = listOf(
            BackupBookmark(
                id = "bm-1",
                anchorId = "anc-bm",
                title = "BG 2.47",
                category = "Study",
                createdAtEpochMs = 100L,
            ),
        ),
        highlights = listOf(
            BackupHighlight(
                id = "hl-1",
                anchorId = "anc-hl",
                colorToken = "gold",
                style = "BACKGROUND",
                createdAtEpochMs = 100L,
                updatedAtEpochMs = 100L,
            ),
        ),
        collections = listOf(
            BackupCollection(
                id = "col-1",
                title = "Dharma Passages",
                createdAtEpochMs = 100L,
            ),
        ),
    )

    @Test
    fun granularExportsScopeAnchorsAndVerifyEncryptedRoundTrip() {
        val payload = samplePayload()

        val bookmarksJson = NotesBackupSerializer.encodeBookmarksJson(payload)
        val decodedBookmarks = NotesBackupSerializer.decodeJson(bookmarksJson)
        assertThat(decodedBookmarks.bookmarks).hasSize(1)
        assertThat(decodedBookmarks.highlights).isEmpty()
        assertThat(decodedBookmarks.notes).isEmpty()
        assertThat(decodedBookmarks.anchors.map { it.id }).containsExactly("anc-bm")

        val highlightsJson = NotesBackupSerializer.encodeHighlightsJson(payload)
        val decodedHighlights = NotesBackupSerializer.decodeJson(highlightsJson)
        assertThat(decodedHighlights.highlights).hasSize(1)
        assertThat(decodedHighlights.bookmarks).isEmpty()
        assertThat(decodedHighlights.anchors.map { it.id }).containsExactly("anc-hl")

        val encryptedBytes = NotesBackupSerializer.encodeEncryptedBackup(payload, "vedic-secret-pass".toCharArray())
        assertThat(NotesBackupSerializer.isEncryptedBackupBytes(encryptedBytes)).isTrue()
        assertThat(NotesBackupSerializer.isEncryptedBackupBytes(bookmarksJson.toByteArray())).isFalse()

        val sandbox: File = createTempDirectory("vedic-backup-verify").toFile()
        try {
            val decrypted = NotesBackupSerializer.decodeEncryptedBackup(
                encryptedBytes = encryptedBytes,
                passphrase = "vedic-secret-pass".toCharArray(),
                sandboxRoot = sandbox,
            )
            val summary = NotesBackupSerializer.summarize(decrypted, isEncrypted = true)
            assertThat(summary.isEncrypted).isTrue()
            assertThat(summary.noteCount).isEqualTo(1)
            assertThat(summary.notebookCount).isEqualTo(1)
            assertThat(summary.bookmarkCount).isEqualTo(1)
            assertThat(summary.highlightCount).isEqualTo(1)
            assertThat(summary.tagCount).isEqualTo(1)
            assertThat(summary.collectionCount).isEqualTo(1)
        } finally {
            sandbox.deleteRecursively()
        }
    }
}
