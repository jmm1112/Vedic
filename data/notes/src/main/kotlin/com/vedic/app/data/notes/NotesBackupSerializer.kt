package com.vedic.app.data.notes

import com.vedic.app.core.security.SafeZipValidator
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.security.SecureRandom
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import kotlinx.serialization.json.Json

data class BackupVerificationSummary(
    val isEncrypted: Boolean,
    val exportedAtEpochMs: Long,
    val noteCount: Int,
    val notebookCount: Int,
    val bookmarkCount: Int,
    val highlightCount: Int,
    val tagCount: Int,
    val collectionCount: Int,
)

/**
 * Multi-format serializer for Vedic personal notes, highlights, bookmarks, notebooks, and tags:
 * - Plain JSON (`vedic-notes-v1.json`)
 * - Markdown ZIP archive (`notes` folder with `.md` files + `manifest.json`)
 * - Standalone printable HTML document
 * - Password-encrypted AES-256-GCM `.vedicbackup` archive with PBKDF2-HMAC-SHA256 key derivation
 *   and strict SafeZipValidator traversal guards.
 */
object NotesBackupSerializer {

    private val MAGIC = byteArrayOf('V'.code.toByte(), 'E'.code.toByte(), 'D'.code.toByte(), 'I'.code.toByte(), 'C'.code.toByte(), 'B'.code.toByte(), 1)
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val GCM_TAG_BITS = 128
    private const val PBKDF2_ITERATIONS = 210_000
    private const val KEY_LENGTH_BITS = 256
    private const val VAULT_ENTRY_NAME = "vedic_vault.json"

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val random = SecureRandom()

    fun encodeJson(payload: VedicBackupPayload): String =
        json.encodeToString(payload)

    fun decodeJson(rawJson: String): VedicBackupPayload =
        json.decodeFromString(rawJson)

    fun encodeBookmarksJson(payload: VedicBackupPayload): String {
        val anchorIds = payload.bookmarks.map { it.anchorId }.toSet()
        val scoped = VedicBackupPayload(
            exportedAtEpochMs = payload.exportedAtEpochMs,
            anchors = payload.anchors.filter { it.id in anchorIds },
            bookmarks = payload.bookmarks,
        )
        return json.encodeToString(scoped)
    }

    fun encodeHighlightsJson(payload: VedicBackupPayload): String {
        val anchorIds = payload.highlights.map { it.anchorId }.toSet()
        val scoped = VedicBackupPayload(
            exportedAtEpochMs = payload.exportedAtEpochMs,
            anchors = payload.anchors.filter { it.id in anchorIds },
            highlights = payload.highlights,
        )
        return json.encodeToString(scoped)
    }

    fun summarize(payload: VedicBackupPayload, isEncrypted: Boolean): BackupVerificationSummary =
        BackupVerificationSummary(
            isEncrypted = isEncrypted,
            exportedAtEpochMs = payload.exportedAtEpochMs,
            noteCount = payload.notes.size,
            notebookCount = payload.notebooks.size,
            bookmarkCount = payload.bookmarks.size,
            highlightCount = payload.highlights.size,
            tagCount = payload.tags.size,
            collectionCount = payload.collections.size,
        )

    fun isEncryptedBackupBytes(bytes: ByteArray): Boolean =
        bytes.size > MAGIC.size && bytes.copyOfRange(0, MAGIC.size).contentEquals(MAGIC)

    fun encodeMarkdownZip(payload: VedicBackupPayload): ByteArray {
        val baos = ByteArrayOutputStream()
        ZipOutputStream(baos).use { zos ->
            zos.putNextEntry(ZipEntry("manifest.json"))
            zos.write(encodeJson(payload).toByteArray(Charsets.UTF_8))
            zos.closeEntry()

            val notebooksById = payload.notebooks.associateBy { it.id }
            val anchorsById = payload.anchors.associateBy { it.id }
            val anchorIdsByNote = payload.noteAnchors.groupBy({ it.noteId }, { it.anchorId })
            val tagNamesById = payload.tags.associate { it.id to it.name }
            val tagIdsByNote = payload.noteTags.groupBy({ it.noteId }, { it.tagId })

            payload.notes.filter { it.deletedAtEpochMs == null }.forEachIndexed { idx, note ->
                val safeSlug = note.title
                    .lowercase()
                    .replace(Regex("[^a-z0-9]+"), "-")
                    .trim('-')
                    .ifBlank { "note-${idx + 1}" }
                zos.putNextEntry(ZipEntry("notes/$safeSlug-${note.id.take(6)}.md"))
                val md = buildString {
                    appendLine("# ${note.title}")
                    note.notebookId?.let { nbId ->
                        notebooksById[nbId]?.let { appendLine("Notebook: ${it.title}") }
                    }
                    val tags = tagIdsByNote[note.id].orEmpty().mapNotNull { tagNamesById[it] }
                    if (tags.isNotEmpty()) {
                        appendLine("Tags: ${tags.joinToString(", ") { "#$it" }}")
                    }
                    note.aiAssistedSummary?.takeIf { it.isNotBlank() }?.let {
                        appendLine()
                        appendLine("> **TL;DR:** $it")
                    }
                    val linkedAnchors = anchorIdsByNote[note.id].orEmpty().mapNotNull { anchorsById[it] }
                    if (linkedAnchors.isNotEmpty()) {
                        appendLine()
                        appendLine("## Linked Scripture Passages")
                        linkedAnchors.forEach { a ->
                            appendLine("- `${a.passageUrn}`: ${a.exactQuote}")
                        }
                    }
                    appendLine()
                    appendLine(note.markdownBody)
                }
                zos.write(md.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }
        return baos.toByteArray()
    }

    fun encodeHtml(payload: VedicBackupPayload): String = buildString {
        appendLine("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"utf-8\">")
        appendLine("<title>Vedic Notes Export</title>")
        appendLine("<style>body{font-family:Georgia,serif;max-width:780px;margin:2rem auto;padding:0 1rem;color:#231b12;background:#fbf7ef}article{background:#fff;border:1px solid #e4dcc9;border-radius:12px;padding:1.25rem;margin-bottom:1.25rem}pre{white-space:pre-wrap;font-family:inherit}</style>")
        appendLine("</head><body><h1>Vedic Personal Knowledge Export</h1>")
        payload.notes.filter { it.deletedAtEpochMs == null }.forEach { note ->
            append("<article><h2>").append(escapeHtml(note.title)).appendLine("</h2>")
            note.aiAssistedSummary?.let {
                append("<p><em>TL;DR: ").append(escapeHtml(it)).appendLine("</em></p>")
            }
            append("<pre>").append(escapeHtml(note.markdownBody)).appendLine("</pre></article>")
        }
        appendLine("</body></html>")
    }

    fun encodeEncryptedBackup(
        payload: VedicBackupPayload,
        passphrase: CharArray,
    ): ByteArray {
        require(passphrase.size >= 6) { "Backup passphrase must be at least 6 characters." }
        val innerZip = ByteArrayOutputStream().use { baos ->
            ZipOutputStream(baos).use { zos ->
                zos.putNextEntry(ZipEntry(VAULT_ENTRY_NAME))
                zos.write(encodeJson(payload).toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
            baos.toByteArray()
        }

        val salt = ByteArray(SALT_BYTES).also(random::nextBytes)
        val iv = ByteArray(IV_BYTES).also(random::nextBytes)
        val key = deriveAesKey(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        cipher.updateAAD(MAGIC)
        val ciphertext = cipher.doFinal(innerZip)

        return ByteArrayOutputStream(MAGIC.size + SALT_BYTES + IV_BYTES + ciphertext.size).use { out ->
            out.write(MAGIC)
            out.write(salt)
            out.write(iv)
            out.write(ciphertext)
            out.toByteArray()
        }
    }

    fun decodeEncryptedBackup(
        encryptedBytes: ByteArray,
        passphrase: CharArray,
        sandboxRoot: File,
    ): VedicBackupPayload {
        val headerSize = MAGIC.size + SALT_BYTES + IV_BYTES
        if (encryptedBytes.size <= headerSize) {
            throw IOException("Corrupt or truncated .vedicbackup file.")
        }
        val magicSlice = encryptedBytes.copyOfRange(0, MAGIC.size)
        if (!magicSlice.contentEquals(MAGIC)) {
            throw IOException("Unsupported backup file header.")
        }
        val salt = encryptedBytes.copyOfRange(MAGIC.size, MAGIC.size + SALT_BYTES)
        val iv = encryptedBytes.copyOfRange(MAGIC.size + SALT_BYTES, headerSize)
        val ciphertext = encryptedBytes.copyOfRange(headerSize, encryptedBytes.size)

        val key = deriveAesKey(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        cipher.updateAAD(MAGIC)
        val zipBytes = cipher.doFinal(ciphertext)

        return extractValidatedVaultFromZip(zipBytes, sandboxRoot)
    }

    fun extractValidatedVaultFromZip(
        zipBytes: ByteArray,
        sandboxRoot: File,
    ): VedicBackupPayload {
        var entryCount = 0
        var totalBytes = 0L
        var vaultJson: String? = null

        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                entryCount++
                SafeZipValidator.validateLimits(entryCount, totalBytes)
                val safeTarget = SafeZipValidator.resolveSafeTarget(sandboxRoot, entry.name)
                if (!entry.isDirectory) {
                    val (entryText, updatedTotal) = readValidatedEntryText(
                        zis = zis,
                        entryCount = entryCount,
                        runningBytes = totalBytes,
                    )
                    totalBytes = updatedTotal
                    if (safeTarget.name == VAULT_ENTRY_NAME || safeTarget.name == "manifest.json") {
                        vaultJson = entryText
                    }
                }
                zis.closeEntry()
            }
        }
        val raw = vaultJson ?: throw IOException("Backup archive contains no vedic_vault.json or manifest.json.")
        return decodeJson(raw)
    }

    private fun readValidatedEntryText(
        zis: ZipInputStream,
        entryCount: Int,
        runningBytes: Long,
    ): Pair<String, Long> {
        var totalBytes = runningBytes
        val contentBaos = ByteArrayOutputStream()
        val buf = ByteArray(8192)
        while (true) {
            val read = zis.read(buf)
            if (read <= 0) break
            totalBytes += read
            SafeZipValidator.validateLimits(entryCount, totalBytes)
            contentBaos.write(buf, 0, read)
        }
        return contentBaos.toString(Charsets.UTF_8.name()) to totalBytes
    }

    private fun deriveAesKey(passphrase: CharArray, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(passphrase, salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val derived = factory.generateSecret(spec).encoded
        return SecretKeySpec(derived, "AES")
    }

    private fun escapeHtml(raw: String): String = raw
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
}
