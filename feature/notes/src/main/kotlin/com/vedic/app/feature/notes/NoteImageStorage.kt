package com.vedic.app.feature.notes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class NoteEmbeddedImage(
    val alt: String,
    val uri: String,
    val rawMarkdown: String,
)

/**
 * Local app-private image storage and Markdown codec for Google Keep-style note photo attachments.
 * Uses Android's zero-permission Photo Picker & FileProvider camera capture.
 */
object NoteImageStorage {

    private const val MAX_DIMENSION_PX = 1600
    private val MARKDOWN_IMAGE_REGEX = Regex("""!\[([^\]]*)]\(([^)\s]+)\)""")

    fun createCameraPhotoFile(context: Context): Pair<Uri, File> {
        val dir = File(context.filesDir, "note_images").apply { mkdirs() }
        val file = File(dir, "note_cam_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return uri to file
    }

    suspend fun importImageToNoteStorage(
        context: Context,
        sourceUri: Uri,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val rawBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: error("Could not read selected image.")
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, opts)
            var sampleSize = 1
            while (opts.outWidth / sampleSize > MAX_DIMENSION_PX * 2 || opts.outHeight / sampleSize > MAX_DIMENSION_PX * 2) {
                sampleSize *= 2
            }
            val decoded = BitmapFactory.decodeByteArray(
                rawBytes,
                0,
                rawBytes.size,
                BitmapFactory.Options().apply { inSampleSize = sampleSize },
            ) ?: error("Unsupported image format.")

            val longest = maxOf(decoded.width, decoded.height)
            val scaled = if (longest > MAX_DIMENSION_PX) {
                val ratio = MAX_DIMENSION_PX.toFloat() / longest.toFloat()
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * ratio).toInt().coerceAtLeast(1),
                    (decoded.height * ratio).toInt().coerceAtLeast(1),
                    true,
                )
            } else {
                decoded
            }

            val dir = File(context.filesDir, "note_images").apply { mkdirs() }
            val outFile = File(dir, "note_img_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 86, fos)
            }
            if (scaled !== decoded) decoded.recycle()
            scaled.recycle()
            Uri.fromFile(outFile).toString()
        }
    }

    fun extractImages(markdownBody: String): List<NoteEmbeddedImage> =
        MARKDOWN_IMAGE_REGEX.findAll(markdownBody).map { match ->
            NoteEmbeddedImage(
                alt = match.groupValues[1].ifBlank { "Note photo" },
                uri = match.groupValues[2].trim(),
                rawMarkdown = match.value,
            )
        }.toList()

    fun hasImages(markdownBody: String): Boolean =
        MARKDOWN_IMAGE_REGEX.containsMatchIn(markdownBody)

    fun stripImageMarkdownForPreview(markdownBody: String): String =
        MARKDOWN_IMAGE_REGEX.replace(markdownBody, "")
            .lines()
            .filter { it.isNotBlank() }
            .joinToString("\n")
            .trim()

    fun appendImageMarkdown(markdownBody: String, imageUri: String, caption: String = "Note photo"): String {
        val tag = "![$caption]($imageUri)"
        return if (markdownBody.isBlank()) {
            tag
        } else {
            "${markdownBody.trimEnd()}\n\n$tag"
        }
    }

    fun removeImageMarkdown(markdownBody: String, image: NoteEmbeddedImage): String {
        val updated = markdownBody.replace(image.rawMarkdown, "")
            .replace(Regex("\n{3,}"), "\n\n")
            .trim()
        return updated
    }
}
