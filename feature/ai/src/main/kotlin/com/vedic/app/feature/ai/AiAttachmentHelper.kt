package com.vedic.app.feature.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.core.content.FileProvider
import com.vedic.app.core.ai.AiAttachmentKind
import com.vedic.app.core.ai.AiAttachmentPayload
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Play-Policy-compliant multimodal attachment processor for Vedic AI.
 *
 * Uses zero storage permissions: works exclusively with Android Photo Picker URIs,
 * Storage Access Framework (SAF) document URIs, and app-private FileProvider URIs for
 * live camera photo & video capture.
 */
object AiAttachmentHelper {

    private const val MAX_IMAGE_DIM = 1280
    private const val MAX_TEXT_CHARS = 24_000

    fun createCapturePhotoUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "ai_captures").apply { mkdirs() }
        val file = File(dir, "photo_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return uri to file
    }

    fun createCaptureVideoUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "ai_captures").apply { mkdirs() }
        val file = File(dir, "video_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.mp4")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return uri to file
    }

    suspend fun processUri(
        context: Context,
        uri: Uri,
        forcedKind: AiAttachmentKind? = null,
        fallbackName: String? = null,
    ): Result<AiAttachmentPayload> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            val (queriedName, queriedSize) = queryDisplayNameAndSize(context, uri)
            val displayName = queriedName.ifBlank { fallbackName ?: "attachment_${System.currentTimeMillis()}" }
            val mimeType = resolver.getType(uri)
                ?: inferMimeFromName(displayName)
            val ext = displayName.substringAfterLast('.', "").lowercase()

            val kind = forcedKind ?: when {
                mimeType.startsWith("image/") || ext in setOf("jpg", "jpeg", "png", "webp", "bmp", "heic", "gif") ->
                    AiAttachmentKind.IMAGE
                mimeType.startsWith("video/") || ext in setOf("mp4", "mkv", "mov", "webm", "3gp") ->
                    AiAttachmentKind.VIDEO
                mimeType.contains("json") || ext == "json" || ext == "jsonl" ->
                    AiAttachmentKind.JSON
                mimeType.startsWith("text/") || ext in setOf("txt", "md", "csv", "tsv", "xml", "html", "htm", "yaml", "yml", "kt", "java", "py", "js", "ts", "sql", "log") ->
                    AiAttachmentKind.TEXT
                else -> AiAttachmentKind.DOCUMENT
            }

            when (kind) {
                AiAttachmentKind.IMAGE -> buildImageAttachment(context, uri, displayName, mimeType, queriedSize)
                AiAttachmentKind.VIDEO -> buildVideoAttachment(context, uri, displayName, mimeType, queriedSize)
                AiAttachmentKind.JSON, AiAttachmentKind.TEXT -> buildTextAttachment(context, uri, displayName, mimeType, kind, queriedSize)
                AiAttachmentKind.DOCUMENT -> {
                    if (mimeType == "application/pdf" || ext == "pdf") {
                        buildPdfAttachment(context, uri, displayName, queriedSize)
                    } else {
                        buildGenericDocumentAttachment(context, uri, displayName, mimeType, queriedSize)
                    }
                }
            }
        }
    }

    private fun buildImageAttachment(
        context: Context,
        uri: Uri,
        displayName: String,
        mimeType: String,
        sizeBytes: Long,
    ): AiAttachmentPayload {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Unable to read selected image.")
        val decoded = decodeSampledBitmap(rawBytes, MAX_IMAGE_DIM)
            ?: error("Unsupported image format.")
        val scaled = scaleBitmapIfNeeded(decoded, MAX_IMAGE_DIM)
        val jpegBytes = compressBitmapToJpeg(scaled, quality = 82)
        val previewFile = savePreviewThumbnail(context, jpegBytes, "img")
        val base64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
        val dims = "${scaled.width}×${scaled.height}px"
        if (scaled !== decoded) decoded.recycle()
        scaled.recycle()

        return AiAttachmentPayload(
            id = UUID.randomUUID().toString(),
            displayName = displayName,
            mimeType = mimeType,
            kind = AiAttachmentKind.IMAGE,
            sizeBytes = if (sizeBytes > 0L) sizeBytes else rawBytes.size.toLong(),
            base64ImageData = base64,
            imageMimeType = "image/jpeg",
            previewUri = Uri.fromFile(previewFile).toString(),
            summaryNote = "Image ($dims, ${formatFileSize(jpegBytes.size.toLong())} compressed for vision)",
        )
    }

    private fun buildVideoAttachment(
        context: Context,
        uri: Uri,
        displayName: String,
        mimeType: String,
        sizeBytes: Long,
    ): AiAttachmentPayload {
        val retriever = MediaMetadataRetriever()
        var base64: String? = null
        var previewUri: String? = null
        var durationLabel = "video"
        var dimensionsLabel = ""
        try {
            retriever.setDataSource(context, uri)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH).orEmpty()
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT).orEmpty()
            if (durationMs > 0L) {
                val secs = (durationMs / 1000L).coerceAtLeast(1L)
                durationLabel = "${secs / 60}m ${secs % 60}s"
            }
            if (width.isNotBlank() && height.isNotBlank()) {
                dimensionsLabel = ", ${width}×${height}"
            }
            val captureTimeUs = if (durationMs > 1200L) 500_000L else 0L
            val frame = retriever.getFrameAtTime(captureTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L)
            if (frame != null) {
                val scaled = scaleBitmapIfNeeded(frame, MAX_IMAGE_DIM)
                val jpegBytes = compressBitmapToJpeg(scaled, quality = 80)
                base64 = Base64.encodeToString(jpegBytes, Base64.NO_WRAP)
                previewUri = Uri.fromFile(savePreviewThumbnail(context, jpegBytes, "vid")).toString()
                if (scaled !== frame) frame.recycle()
                scaled.recycle()
            }
        } finally {
            runCatching { retriever.release() }
        }

        return AiAttachmentPayload(
            id = UUID.randomUUID().toString(),
            displayName = displayName,
            mimeType = mimeType,
            kind = AiAttachmentKind.VIDEO,
            sizeBytes = sizeBytes,
            base64ImageData = base64,
            imageMimeType = "image/jpeg",
            previewUri = previewUri,
            summaryNote = "Video ($durationLabel$dimensionsLabel). Keyframe extracted for visual analysis.",
            extractedText = "Video file '$displayName' (duration: $durationLabel$dimensionsLabel, size: ${formatFileSize(sizeBytes)}).",
        )
    }

    private fun buildTextAttachment(
        context: Context,
        uri: Uri,
        displayName: String,
        mimeType: String,
        kind: AiAttachmentKind,
        sizeBytes: Long,
    ): AiAttachmentPayload {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { stream ->
            val buf = ByteArrayOutputStream()
            val chunk = ByteArray(8192)
            var total = 0
            while (total < 256 * 1024) {
                val read = stream.read(chunk)
                if (read <= 0) break
                buf.write(chunk, 0, read)
                total += read
            }
            buf.toByteArray()
        } ?: error("Unable to read file content.")
        val fullText = String(rawBytes, StandardCharsets.UTF_8)
        val truncated = if (fullText.length > MAX_TEXT_CHARS) {
            fullText.take(MAX_TEXT_CHARS) + "\n\n[Truncated after $MAX_TEXT_CHARS characters]"
        } else {
            fullText
        }
        return AiAttachmentPayload(
            id = UUID.randomUUID().toString(),
            displayName = displayName,
            mimeType = mimeType,
            kind = kind,
            sizeBytes = if (sizeBytes > 0L) sizeBytes else rawBytes.size.toLong(),
            extractedText = truncated,
            summaryNote = "${kind.label} file (${fullText.length} chars, ${formatFileSize(rawBytes.size.toLong())})",
        )
    }

    private fun buildPdfAttachment(
        context: Context,
        uri: Uri,
        displayName: String,
        sizeBytes: Long,
    ): AiAttachmentPayload {
        var pageCount = 0
        var base64: String? = null
        var previewUri: String? = null
        runCatching {
            context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    pageCount = renderer.pageCount
                    if (pageCount > 0) {
                        renderer.openPage(0).use { page ->
                            val scale = (1080f / page.width.coerceAtLeast(1)).coerceIn(1f, 2f)
                            val bmpW = (page.width * scale).toInt().coerceAtMost(MAX_IMAGE_DIM)
                            val bmpH = (page.height * scale).toInt().coerceAtMost(1600)
                            val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
                            Canvas(bitmap).drawColor(Color.WHITE)
                            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            val jpeg = compressBitmapToJpeg(bitmap, quality = 82)
                            base64 = Base64.encodeToString(jpeg, Base64.NO_WRAP)
                            previewUri = Uri.fromFile(savePreviewThumbnail(context, jpeg, "pdf")).toString()
                            bitmap.recycle()
                        }
                    }
                }
            }
        }
        return AiAttachmentPayload(
            id = UUID.randomUUID().toString(),
            displayName = displayName,
            mimeType = "application/pdf",
            kind = AiAttachmentKind.DOCUMENT,
            sizeBytes = sizeBytes,
            base64ImageData = base64,
            imageMimeType = "image/jpeg",
            previewUri = previewUri,
            extractedText = "PDF document '$displayName' ($pageCount page${if (pageCount == 1) "" else "s"}, ${formatFileSize(sizeBytes)}). Page 1 rendered visually for inspection.",
            summaryNote = "PDF · $pageCount page${if (pageCount == 1) "" else "s"}",
        )
    }

    private fun buildGenericDocumentAttachment(
        context: Context,
        uri: Uri,
        displayName: String,
        mimeType: String,
        sizeBytes: Long,
    ): AiAttachmentPayload {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { stream ->
            val buf = ByteArrayOutputStream()
            val chunk = ByteArray(8192)
            var total = 0
            while (total < 128 * 1024) {
                val read = stream.read(chunk)
                if (read <= 0) break
                buf.write(chunk, 0, read)
                total += read
            }
            buf.toByteArray()
        } ?: ByteArray(0)

        // Attempt readable UTF-8 extraction if mostly printable characters
        val decoded = String(rawBytes, StandardCharsets.UTF_8)
        val printableRatio = if (decoded.isEmpty()) 0f else {
            decoded.count { it == '\n' || it == '\r' || it == '\t' || it.code >= 32 }.toFloat() / decoded.length
        }
        val extracted = if (printableRatio > 0.78f && decoded.isNotBlank()) {
            decoded.take(MAX_TEXT_CHARS)
        } else {
            "Binary document '$displayName' (MIME: $mimeType, size: ${formatFileSize(if (sizeBytes > 0L) sizeBytes else rawBytes.size.toLong())})."
        }

        return AiAttachmentPayload(
            id = UUID.randomUUID().toString(),
            displayName = displayName,
            mimeType = mimeType,
            kind = AiAttachmentKind.DOCUMENT,
            sizeBytes = if (sizeBytes > 0L) sizeBytes else rawBytes.size.toLong(),
            extractedText = extracted,
            summaryNote = "Document (${formatFileSize(if (sizeBytes > 0L) sizeBytes else rawBytes.size.toLong())})",
        )
    }

    private fun queryDisplayNameAndSize(context: Context, uri: Uri): Pair<String, Long> {
        var name = ""
        var size = 0L
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) name = cursor.getString(nameIdx).orEmpty()
                    if (sizeIdx >= 0) size = cursor.getLong(sizeIdx)
                }
            }
        }
        if (name.isBlank()) {
            name = uri.lastPathSegment?.substringAfterLast('/')?.substringAfterLast(':').orEmpty()
        }
        return name to size
    }

    private fun inferMimeFromName(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
        "jpg", "jpeg" -> "image/jpeg"
        "png" -> "image/png"
        "webp" -> "image/webp"
        "mp4" -> "video/mp4"
        "json", "jsonl" -> "application/json"
        "pdf" -> "application/pdf"
        "txt", "md", "log" -> "text/plain"
        "csv" -> "text/csv"
        "xml" -> "application/xml"
        else -> "application/octet-stream"
    }

    private fun decodeSampledBitmap(bytes: ByteArray, maxDim: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        var sampleSize = 1
        while (opts.outWidth / sampleSize > maxDim * 2 || opts.outHeight / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
    }

    private fun scaleBitmapIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = maxOf(w, h)
        if (longest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / longest.toFloat()
        return Bitmap.createScaledBitmap(
            bitmap,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true,
        )
    }

    private fun compressBitmapToJpeg(bitmap: Bitmap, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        return out.toByteArray()
    }

    private fun savePreviewThumbnail(context: Context, jpegBytes: ByteArray, prefix: String): File {
        val dir = File(context.cacheDir, "ai_captures").apply { mkdirs() }
        val file = File(dir, "${prefix}_thumb_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}.jpg")
        FileOutputStream(file).use { it.write(jpegBytes) }
        return file
    }

    fun formatFileSize(bytes: Long): String = when {
        bytes <= 0L -> "0 B"
        bytes < 1024L -> "$bytes B"
        bytes < 1024L * 1024L -> "${bytes / 1024L} KB"
        else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    }
}
