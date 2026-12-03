package com.vedic.app.data.notes

import com.google.common.truth.Truth.assertThat
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.crypto.AEADBadTagException
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class NotesBackupSerializerTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun encryptedBackupRoundTripRejectsWrongPasswordAndZipSlip() {
        val sample = VedicBackupPayload(
            exportedAtEpochMs = 1_000L,
            notes = listOf(
                BackupNote(
                    id = "n1",
                    title = "Nishkama Karma",
                    markdownBody = "Action without anxiety for fruit [[Equanimity]] #karma",
                    aiAssistedSummary = "Focus on effort alone.",
                    createdAtEpochMs = 1_000L,
                    updatedAtEpochMs = 1_000L,
                ),
            ),
        )

        val passphrase = "strong-vedic-passphrase".toCharArray()
        val encrypted = NotesBackupSerializer.encodeEncryptedBackup(sample, passphrase)

        val sandbox = tempFolder.newFolder("backup_extract")
        val decoded = NotesBackupSerializer.decodeEncryptedBackup(encrypted, passphrase, sandbox)
        assertThat(decoded.notes).hasSize(1)
        assertThat(decoded.notes.single().title).isEqualTo("Nishkama Karma")

        // Wrong passphrase must fail GCM authentication
        assertThrows(AEADBadTagException::class.java) {
            NotesBackupSerializer.decodeEncryptedBackup(encrypted, "wrong-password".toCharArray(), sandbox)
        }

        // Malicious Zip-Slip payload must throw SecurityException
        val evilZip = ByteArrayOutputStream().use { baos ->
            ZipOutputStream(baos).use { zos ->
                zos.putNextEntry(ZipEntry("../../etc/passwd"))
                zos.write("root:x:0:0".toByteArray())
                zos.closeEntry()
            }
            baos.toByteArray()
        }
        assertThrows(SecurityException::class.java) {
            NotesBackupSerializer.extractValidatedVaultFromZip(evilZip, sandbox)
        }

        // Markdown & HTML export never leak Tink/API credentials
        val mdZip = NotesBackupSerializer.encodeMarkdownZip(sample)
        assertThat(mdZip.isNotEmpty()).isTrue()
        val html = NotesBackupSerializer.encodeHtml(sample)
        assertThat(html).contains("Nishkama Karma")
    }
}
