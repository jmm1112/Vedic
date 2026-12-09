package com.vedic.app.core.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.URLUtil
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material.icons.outlined.VideoFile
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

enum class BrowserDownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED,
    CANCELLED,
}

enum class BrowserViewerKind {
    PHOTO,
    VIDEO,
    PDF,
    WORD_DOCX,
    EXCEL_XLSX,
    CSV_TABLE,
    SLIDES_PPTX,
    TEXT_DOCUMENT,
    UNSUPPORTED,
}

@Immutable
data class BrowserDownloadItem(
    val id: String = UUID.randomUUID().toString(),
    val url: String,
    val fileName: String,
    val mimeType: String,
    val localPath: String,
    val totalBytes: Long = -1L,
    val downloadedBytes: Long = 0L,
    val speedBytesPerSec: Long = 0L,
    val etaSeconds: Long? = null,
    val status: BrowserDownloadStatus = BrowserDownloadStatus.QUEUED,
    val errorMessage: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
) {
    val progressFraction: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progressFraction * 100f).toInt().coerceIn(0, 100)
}

fun detectBrowserViewerKind(fileName: String, mimeType: String): BrowserViewerKind {
    val ext = fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
    val mime = mimeType.lowercase(Locale.ROOT)
    return when {
        ext in setOf("png", "jpg", "jpeg", "webp", "gif", "bmp", "heic") || mime.startsWith("image/") -> BrowserViewerKind.PHOTO
        ext in setOf("mp4", "mkv", "webm", "mov", "m4v", "3gp", "avi") || mime.startsWith("video/") -> BrowserViewerKind.VIDEO
        ext == "pdf" || mime == "application/pdf" -> BrowserViewerKind.PDF
        ext == "docx" || mime.contains("wordprocessingml") -> BrowserViewerKind.WORD_DOCX
        ext == "xlsx" || mime.contains("spreadsheetml") -> BrowserViewerKind.EXCEL_XLSX
        ext in setOf("csv", "tsv") || mime in setOf("text/csv", "text/tab-separated-values") -> BrowserViewerKind.CSV_TABLE
        ext == "pptx" || mime.contains("presentationml") -> BrowserViewerKind.SLIDES_PPTX
        ext in setOf("txt", "md", "json", "xml", "html", "htm", "log", "kt", "py", "js", "css", "yaml", "yml", "ini") ||
            mime.startsWith("text/") -> BrowserViewerKind.TEXT_DOCUMENT
        else -> BrowserViewerKind.UNSUPPORTED
    }
}

fun formatFileSize(bytes: Long): String {
    if (bytes < 0L) return "Unknown size"
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.US, "%.2f MB", mb)
    return String.format(Locale.US, "%.2f GB", mb / 1024.0)
}

fun formatTransferSpeed(bytesPerSec: Long): String = "${formatFileSize(bytesPerSec.coerceAtLeast(0L))}/s"

fun formatEtaDuration(seconds: Long?): String {
    if (seconds == null || seconds < 0L) return ""
    return when {
        seconds < 60L -> "${seconds}s left"
        seconds < 3600L -> "${seconds / 60L}m ${seconds % 60L}s left"
        else -> "${seconds / 3600L}h ${(seconds % 3600L) / 60L}m left"
    }
}

internal class BrowserDownloadController(
    context: Context,
    private val scope: CoroutineScope,
) {
    private val appContext = context.applicationContext
    private val prefs by lazy {
        appContext.getSharedPreferences("vedic_browser_downloads", Context.MODE_PRIVATE)
    }
    private val downloadsDir by lazy {
        File(appContext.filesDir, "browser_downloads").apply { mkdirs() }
    }
    private val activeJobs = mutableMapOf<String, Job>()
    private val client by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    val items = mutableStateListOf<BrowserDownloadItem>()

    suspend fun initializeFromDisk() {
        if (items.isNotEmpty()) return
        val loaded = withContext(Dispatchers.IO) { loadPersistedItems() }
        if (items.isEmpty() && loaded.isNotEmpty()) {
            items.addAll(loaded)
        }
    }

    fun startDownload(
        url: String,
        userAgent: String = "",
        contentDisposition: String = "",
        mimeType: String = "",
        contentLengthHint: Long = -1L,
    ): BrowserDownloadItem? {
        if (!isAllowedWebScheme(url)) return null
        val resolvedName = sanitizeFileName(
            URLUtil.guessFileName(url, contentDisposition.ifBlank { null }, mimeType.ifBlank { null }),
        )
        val uniqueFile = ensureUniqueTargetFile(resolvedName)
        val item = BrowserDownloadItem(
            url = url,
            fileName = uniqueFile.name,
            mimeType = mimeType.ifBlank { guessMimeFromExtension(uniqueFile.name) },
            localPath = uniqueFile.absolutePath,
            totalBytes = contentLengthHint.takeIf { it > 0L } ?: -1L,
            status = BrowserDownloadStatus.DOWNLOADING,
        )
        items.add(0, item)
        persistItems()
        launchTransferJob(item = item, userAgent = userAgent, resumeFromBytes = 0L)
        return item
    }

    fun pauseDownload(id: String) {
        activeJobs.remove(id)?.cancel()
        updateItem(id) {
            it.copy(
                status = BrowserDownloadStatus.PAUSED,
                speedBytesPerSec = 0L,
                etaSeconds = null,
            )
        }
        persistItems()
    }

    fun resumeDownload(id: String) {
        val target = items.firstOrNull { it.id == id } ?: return
        val partialFile = File("${target.localPath}.part")
        val existingBytes = if (partialFile.exists()) partialFile.length().coerceAtLeast(0L) else 0L
        updateItem(id) {
            it.copy(
                status = BrowserDownloadStatus.DOWNLOADING,
                errorMessage = null,
                downloadedBytes = existingBytes,
            )
        }
        persistItems()
        launchTransferJob(item = target, userAgent = "", resumeFromBytes = existingBytes)
    }

    fun cancelDownload(id: String) {
        activeJobs.remove(id)?.cancel()
        val item = items.firstOrNull { it.id == id }
        if (item != null) {
            runCatching { File("${item.localPath}.part").delete() }
        }
        updateItem(id) {
            it.copy(
                status = BrowserDownloadStatus.CANCELLED,
                speedBytesPerSec = 0L,
                etaSeconds = null,
            )
        }
        persistItems()
    }

    fun deleteDownload(id: String) {
        activeJobs.remove(id)?.cancel()
        val item = items.firstOrNull { it.id == id }
        if (item != null) {
            runCatching { File(item.localPath).delete() }
            runCatching { File("${item.localPath}.part").delete() }
            items.removeAll { it.id == id }
            persistItems()
        }
    }

    fun shareDownloadedFile(context: Context, item: BrowserDownloadItem) {
        val file = File(item.localPath)
        if (!file.exists()) return
        runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = item.mimeType.ifBlank { "*/*" }
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share ${item.fileName}"))
        }
    }

    fun openExternalDownloadedFile(context: Context, item: BrowserDownloadItem): Boolean {
        val file = File(item.localPath)
        if (!file.exists()) return false
        return runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, item.mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun dispose() {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
    }

    private fun launchTransferJob(
        item: BrowserDownloadItem,
        userAgent: String,
        resumeFromBytes: Long,
    ) {
        activeJobs.remove(item.id)?.cancel()
        val job = scope.launch {
            runCatching {
                executeOkHttpDownload(
                    itemId = item.id,
                    url = item.url,
                    targetPath = item.localPath,
                    initialMimeType = item.mimeType,
                    userAgent = userAgent,
                    resumeFromBytes = resumeFromBytes,
                )
            }.onFailure { err ->
                if (err is CancellationException) return@onFailure
                updateItem(item.id) {
                    it.copy(
                        status = BrowserDownloadStatus.FAILED,
                        speedBytesPerSec = 0L,
                        etaSeconds = null,
                        errorMessage = err.message ?: "Download failed",
                    )
                }
                persistItems()
            }
            activeJobs.remove(item.id)
        }
        activeJobs[item.id] = job
    }

    private suspend fun executeOkHttpDownload(
        itemId: String,
        url: String,
        targetPath: String,
        initialMimeType: String,
        userAgent: String,
        resumeFromBytes: Long,
    ) = withContext(Dispatchers.IO) {
        val reqBuilder = Request.Builder().url(url)
        if (userAgent.isNotBlank()) {
            reqBuilder.header("User-Agent", userAgent)
        }
        if (resumeFromBytes > 0L) {
            reqBuilder.header("Range", "bytes=$resumeFromBytes-")
        }
        val response = client.newCall(reqBuilder.build()).execute()
        response.use { resp ->
            if (!resp.isSuccessful) {
                error("Server returned HTTP ${resp.code}")
            }
            val body = resp.body
            val supportsRange = resp.code == 206 && resumeFromBytes > 0L
            val partFile = File("$targetPath.part")
            val finalFile = File(targetPath)
            val startingOffset = if (supportsRange) resumeFromBytes else 0L
            val contentLen = body.contentLength()
            val resolvedTotal = if (contentLen > 0L) startingOffset + contentLen else -1L
            val resolvedMime = resp.header("Content-Type")?.substringBefore(';')?.trim()?.takeIf { it.isNotBlank() }
                ?: initialMimeType

            withContext(Dispatchers.Main) {
                updateItem(itemId) {
                    it.copy(
                        totalBytes = resolvedTotal,
                        mimeType = resolvedMime,
                        status = BrowserDownloadStatus.DOWNLOADING,
                    )
                }
            }

            body.byteStream().use { input ->
                FileOutputStream(partFile, supportsRange).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var totalWritten = startingOffset
                    var windowBytes = 0L
                    var lastSampleTime = System.nanoTime()

                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        totalWritten += read
                        windowBytes += read

                        val nowNs = System.nanoTime()
                        val elapsedNs = nowNs - lastSampleTime
                        if (elapsedNs >= 320_000_000L) {
                            val bytesPerSec = ((windowBytes * 1_000_000_000L) / elapsedNs).coerceAtLeast(0L)
                            val etaSec = if (resolvedTotal > 0L && bytesPerSec > 0L) {
                                ((resolvedTotal - totalWritten).coerceAtLeast(0L)) / bytesPerSec
                            } else {
                                null
                            }
                            val progressBytes = totalWritten
                            withContext(Dispatchers.Main) {
                                updateItem(itemId) {
                                    it.copy(
                                        downloadedBytes = progressBytes,
                                        totalBytes = resolvedTotal,
                                        speedBytesPerSec = bytesPerSec,
                                        etaSeconds = etaSec,
                                    )
                                }
                            }
                            windowBytes = 0L
                            lastSampleTime = nowNs
                        }
                    }
                    output.flush()
                    if (finalFile.exists()) {
                        finalFile.delete()
                    }
                    if (!partFile.renameTo(finalFile)) {
                        partFile.copyTo(finalFile, overwrite = true)
                        partFile.delete()
                    }
                    val finalBytes = finalFile.length()
                    withContext(Dispatchers.Main) {
                        updateItem(itemId) {
                            it.copy(
                                downloadedBytes = finalBytes,
                                totalBytes = if (resolvedTotal > 0L) resolvedTotal else finalBytes,
                                speedBytesPerSec = 0L,
                                etaSeconds = null,
                                status = BrowserDownloadStatus.COMPLETED,
                            )
                        }
                        persistItems()
                    }
                }
            }
        }
    }

    private fun updateItem(id: String, transform: (BrowserDownloadItem) -> BrowserDownloadItem) {
        val index = items.indexOfFirst { it.id == id }
        if (index >= 0) {
            items[index] = transform(items[index])
        }
    }

    private fun ensureUniqueTargetFile(fileName: String): File {
        val candidate = File(downloadsDir, fileName)
        if (!candidate.exists() && !File("${candidate.absolutePath}.part").exists()) {
            return candidate
        }
        val base = fileName.substringBeforeLast('.', fileName)
        val ext = fileName.substringAfterLast('.', "")
        var counter = 1
        while (counter < 1000) {
            val nextName = if (ext.isNotEmpty()) "${base}_$counter.$ext" else "${base}_$counter"
            val nextFile = File(downloadsDir, nextName)
            if (!nextFile.exists() && !File("${nextFile.absolutePath}.part").exists()) {
                return nextFile
            }
            counter++
        }
        return File(downloadsDir, "${System.currentTimeMillis()}_$fileName")
    }

    private fun sanitizeFileName(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9._-]"), "_").take(96)
        return cleaned.ifBlank { "vedic_download_${System.currentTimeMillis()}" }
    }

    private fun guessMimeFromExtension(fileName: String): String =
        when (fileName.substringAfterLast('.', "").lowercase(Locale.ROOT)) {
            "pdf" -> "application/pdf"
            "png" -> "image/png"
            "jpg", "jpeg" -> "image/jpeg"
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "mp4" -> "video/mp4"
            "webm" -> "video/webm"
            "mkv" -> "video/x-matroska"
            "docx" -> "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            "xlsx" -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            "pptx" -> "application/vnd.openxmlformats-officedocument.presentationml.presentation"
            "csv" -> "text/csv"
            "txt", "md", "log" -> "text/plain"
            "json" -> "application/json"
            else -> "application/octet-stream"
        }

    private fun loadPersistedItems(): List<BrowserDownloadItem> {
        val raw = prefs.getString("downloads_v1", null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    val rawStatus = runCatching {
                        BrowserDownloadStatus.valueOf(o.optString("status"))
                    }.getOrDefault(BrowserDownloadStatus.FAILED)
                    // Any active transfer interrupted by process death becomes paused/resumable
                    val safeStatus = if (rawStatus == BrowserDownloadStatus.DOWNLOADING || rawStatus == BrowserDownloadStatus.QUEUED) {
                        BrowserDownloadStatus.PAUSED
                    } else {
                        rawStatus
                    }
                    add(
                        BrowserDownloadItem(
                            id = o.optString("id"),
                            url = o.optString("url"),
                            fileName = o.optString("fileName"),
                            mimeType = o.optString("mimeType"),
                            localPath = o.optString("localPath"),
                            totalBytes = o.optLong("totalBytes", -1L),
                            downloadedBytes = o.optLong("downloadedBytes", 0L),
                            status = safeStatus,
                            errorMessage = o.optString("errorMessage").takeIf { it.isNotBlank() },
                            createdAtMillis = o.optLong("createdAtMillis", 0L),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun persistItems() {
        val arr = JSONArray()
        items.take(120).forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("url", item.url)
                    put("fileName", item.fileName)
                    put("mimeType", item.mimeType)
                    put("localPath", item.localPath)
                    put("totalBytes", item.totalBytes)
                    put("downloadedBytes", item.downloadedBytes)
                    put("status", item.status.name)
                    put("errorMessage", item.errorMessage.orEmpty())
                    put("createdAtMillis", item.createdAtMillis)
                },
            )
        }
        prefs.edit().putString("downloads_v1", arr.toString()).apply()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BrowserDownloadsSheet(
    downloads: List<BrowserDownloadItem>,
    onPause: (String) -> Unit,
    onResume: (String) -> Unit,
    onCancel: (String) -> Unit,
    onDelete: (String) -> Unit,
    onOpenViewer: (BrowserDownloadItem) -> Unit,
    onShareFile: (BrowserDownloadItem) -> Unit,
    onExportToDeviceDownloads: (BrowserDownloadItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, tint = cs.primary)
                    Column {
                        Text(
                            text = "Download Manager",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "${downloads.size} file(s) · Built-in Photo, Video, PDF & Docs Viewer",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                }
            }

            if (downloads.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "No downloads yet. Files, PDFs, images, and videos saved from the web appear here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = cs.onSurfaceVariant,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp)
                        .testTag("browser_downloads_list"),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(downloads, key = { it.id }) { item ->
                        BrowserDownloadCard(
                            item = item,
                            onPause = { onPause(item.id) },
                            onResume = { onResume(item.id) },
                            onCancel = { onCancel(item.id) },
                            onDelete = { onDelete(item.id) },
                            onOpenViewer = {
                                onDismiss()
                                onOpenViewer(item)
                            },
                            onShare = { onShareFile(item) },
                            onExport = { onExportToDeviceDownloads(item) },
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
            ) {
                Text("Done")
            }
        }
    }
}

@Composable
private fun BrowserDownloadCard(
    item: BrowserDownloadItem,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
    onOpenViewer: () -> Unit,
    onShare: () -> Unit,
    onExport: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val viewerKind = detectBrowserViewerKind(item.fileName, item.mimeType)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = cs.surfaceContainerLow,
        border = BorderStroke(0.8.dp, cs.outlineVariant.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = viewerIconForKind(viewerKind),
                    contentDescription = null,
                    tint = cs.primary,
                    modifier = Modifier.size(24.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.fileName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildDownloadStatusLine(item),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (item.status == BrowserDownloadStatus.FAILED) cs.error else cs.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                ) {
                    Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete download", modifier = Modifier.size(18.dp))
                }
            }

            if (item.status == BrowserDownloadStatus.DOWNLOADING || item.status == BrowserDownloadStatus.PAUSED) {
                if (item.totalBytes > 0L) {
                    LinearProgressIndicator(
                        progress = { item.progressFraction },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else if (item.status == BrowserDownloadStatus.DOWNLOADING) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                when (item.status) {
                    BrowserDownloadStatus.DOWNLOADING, BrowserDownloadStatus.QUEUED -> {
                        OutlinedButton(onClick = onPause, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Outlined.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pause")
                        }
                        TextButton(onClick = onCancel) {
                            Icon(Icons.Outlined.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Cancel")
                        }
                    }
                    BrowserDownloadStatus.PAUSED -> {
                        FilledTonalButton(onClick = onResume, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Resume")
                        }
                        TextButton(onClick = onCancel) {
                            Text("Cancel")
                        }
                    }
                    BrowserDownloadStatus.FAILED, BrowserDownloadStatus.CANCELLED -> {
                        FilledTonalButton(onClick = onResume, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Retry")
                        }
                    }
                    BrowserDownloadStatus.COMPLETED -> {
                        FilledTonalButton(
                            onClick = onOpenViewer,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Icon(Icons.Outlined.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Open")
                        }
                        OutlinedButton(
                            onClick = onExport,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text("Save")
                        }
                        IconButton(
                            onClick = onShare,
                            modifier = Modifier.sizeIn(minWidth = 40.dp, minHeight = 40.dp),
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = "Share file", modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun viewerIconForKind(kind: BrowserViewerKind): ImageVector = when (kind) {
    BrowserViewerKind.PHOTO -> Icons.Outlined.Image
    BrowserViewerKind.VIDEO -> Icons.Outlined.VideoFile
    BrowserViewerKind.PDF -> Icons.Outlined.PictureAsPdf
    BrowserViewerKind.EXCEL_XLSX, BrowserViewerKind.CSV_TABLE -> Icons.Outlined.TableChart
    BrowserViewerKind.WORD_DOCX, BrowserViewerKind.SLIDES_PPTX, BrowserViewerKind.TEXT_DOCUMENT -> Icons.Outlined.Description
    BrowserViewerKind.UNSUPPORTED -> Icons.Outlined.CheckCircle
}

private fun buildDownloadStatusLine(item: BrowserDownloadItem): String = when (item.status) {
    BrowserDownloadStatus.QUEUED -> "Queued · ${extractBrowserHost(item.url)}"
    BrowserDownloadStatus.DOWNLOADING -> {
        val sizePart = if (item.totalBytes > 0L) {
            "${formatFileSize(item.downloadedBytes)} / ${formatFileSize(item.totalBytes)} (${item.progressPercent}%)"
        } else {
            formatFileSize(item.downloadedBytes)
        }
        val speedPart = formatTransferSpeed(item.speedBytesPerSec)
        val eta = formatEtaDuration(item.etaSeconds)
        listOf(sizePart, speedPart, eta).filter { it.isNotBlank() }.joinToString(" · ")
    }
    BrowserDownloadStatus.PAUSED -> "Paused · ${formatFileSize(item.downloadedBytes)}"
    BrowserDownloadStatus.COMPLETED -> "Completed · ${formatFileSize(item.totalBytes.coerceAtLeast(item.downloadedBytes))} · ${extractBrowserHost(item.url)}"
    BrowserDownloadStatus.FAILED -> item.errorMessage ?: "Download failed"
    BrowserDownloadStatus.CANCELLED -> "Cancelled"
}
