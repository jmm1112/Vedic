package com.vedic.app.core.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.util.Xml
import android.view.SurfaceView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.FastForward
import androidx.compose.material.icons.outlined.FastRewind
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.io.InputStream
import java.util.Locale
import java.util.zip.ZipInputStream

internal sealed interface ParsedSpreadsheetContent {
    data class Sheets(val sheets: List<SpreadsheetTab>) : ParsedSpreadsheetContent
}

internal data class SpreadsheetTab(
    val title: String,
    val rows: List<List<String>>,
)

@Composable
internal fun BrowserFileViewerDialog(
    item: BrowserDownloadItem,
    onSaveExcerptToNote: (title: String, excerpt: String) -> Unit,
    onShareFile: (BrowserDownloadItem) -> Unit,
    onOpenExternal: (BrowserDownloadItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val viewerKind = detectBrowserViewerKind(item.fileName, item.mimeType)
    val file = remember(item.localPath) { File(item.localPath) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("browser_builtin_file_viewer"),
            containerColor = if (viewerKind == BrowserViewerKind.PHOTO || viewerKind == BrowserViewerKind.VIDEO) {
                Color.Black
            } else {
                cs.background
            },
            topBar = {
                Surface(color = cs.surfaceContainerLow.copy(alpha = 0.96f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Outlined.Close, contentDescription = "Close viewer")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.fileName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${viewerKind.name.replace('_', ' ')} · ${formatFileSize(file.length())}",
                                style = MaterialTheme.typography.labelSmall,
                                color = cs.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onShareFile(item) }) {
                            Icon(Icons.Outlined.Share, contentDescription = "Share")
                        }
                        IconButton(onClick = { onOpenExternal(item) }) {
                            Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "Open external")
                        }
                    }
                }
            },
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                if (!file.exists()) {
                    UnsupportedOrMissingViewer(
                        message = "File is missing or moved from local downloads storage.",
                        onOpenExternal = { onOpenExternal(item) },
                    )
                } else {
                    when (viewerKind) {
                        BrowserViewerKind.PHOTO -> ZoomablePhotoViewer(file = file)
                        BrowserViewerKind.VIDEO -> BuiltInMedia3VideoPlayer(file = file)
                        BrowserViewerKind.PDF -> BuiltInPdfViewer(file = file)
                        BrowserViewerKind.EXCEL_XLSX, BrowserViewerKind.CSV_TABLE ->
                            SpreadsheetViewer(file = file, isCsv = viewerKind == BrowserViewerKind.CSV_TABLE)
                        BrowserViewerKind.WORD_DOCX,
                        BrowserViewerKind.SLIDES_PPTX,
                        BrowserViewerKind.TEXT_DOCUMENT -> BuiltInOfficeAndTextViewer(
                            file = file,
                            kind = viewerKind,
                            onSaveToNote = { text -> onSaveExcerptToNote(item.fileName, text.take(2500)) },
                        )
                        BrowserViewerKind.UNSUPPORTED -> UnsupportedOrMissingViewer(
                            message = "This binary format cannot be previewed natively inside Vedic.",
                            onOpenExternal = { onOpenExternal(item) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZoomablePhotoViewer(file: File) {
    val bitmap by produceState<Bitmap?>(initialValue = null, key1 = file.absolutePath) {
        value = withContext(Dispatchers.IO) { decodeSampledBitmap(file, maxDimension = 2048) }
    }
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        if (scale > 1.2f) {
                            scale = 1f
                            offset = Offset.Zero
                        } else {
                            scale = 2.5f
                        }
                    },
                )
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, zoom, _ ->
                    val nextScale = (scale * zoom).coerceIn(1f, 5f)
                    scale = nextScale
                    offset = if (nextScale > 1.02f) offset + pan else Offset.Zero
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        val loaded = bitmap
        if (loaded == null) {
            CircularProgressIndicator(color = Color.White)
        } else {
            Image(
                bitmap = loaded.asImageBitmap(),
                contentDescription = file.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BuiltInMedia3VideoPlayer(file: File) {
    val context = LocalContext.current
    val player = remember(file.absolutePath) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(file)))
            prepare()
            playWhenReady = true
        }
    }
    var isPlaying by remember { mutableStateOf(true) }
    var isMuted by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(1L) }
    val seekSliderState = rememberSliderState(
        value = 0f,
        trackRange = 0f..1f,
    )

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    LaunchedEffect(player) {
        while (true) {
            positionMs = player.currentPosition.coerceAtLeast(0L)
            durationMs = player.duration.coerceAtLeast(1L)
            if (!seekSliderState.isDragging) {
                seekSliderState.value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
            }
            delay(250L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                SurfaceView(ctx).also { sv ->
                    player.setVideoSurfaceView(sv)
                }
            },
        )

        Surface(
            color = Color.Black.copy(alpha = 0.78f),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Slider(
                    state = seekSliderState,
                    onValueChange = { frac ->
                        seekSliderState.value = frac
                        player.seekTo((frac * durationMs).toLong())
                    },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${formatDurationMillis(positionMs)} / ${formatDurationMillis(durationMs)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { player.seekTo((player.currentPosition - 10_000L).coerceAtLeast(0L)) }) {
                            Icon(Icons.Outlined.FastRewind, contentDescription = "Rewind 10s", tint = Color.White)
                        }
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            onClick = {
                                if (player.isPlaying) player.pause() else player.play()
                            },
                        ) {
                            Box(modifier = Modifier.padding(10.dp)) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                        IconButton(onClick = { player.seekTo(player.currentPosition + 10_000L) }) {
                            Icon(Icons.Outlined.FastForward, contentDescription = "Forward 10s", tint = Color.White)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                isMuted = !isMuted
                                player.volume = if (isMuted) 0f else 1f
                            },
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Outlined.VolumeOff else Icons.AutoMirrored.Outlined.VolumeUp,
                                contentDescription = "Mute",
                                tint = Color.White,
                            )
                        }
                        TextButton(
                            onClick = {
                                speed = when (speed) {
                                    1f -> 1.25f
                                    1.25f -> 1.5f
                                    1.5f -> 2f
                                    else -> 1f
                                }
                                player.setPlaybackSpeed(speed)
                            },
                        ) {
                            Text("${speed}x", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BuiltInPdfViewer(file: File) {
    val cs = MaterialTheme.colorScheme
    var nightPaperInvert by remember { mutableStateOf(false) }
    val pdfState by produceState<List<Bitmap>?>(initialValue = null, key1 = file.absolutePath) {
        value = withContext(Dispatchers.IO) { renderPdfPages(file) }
    }
    val invertFilter = remember(nightPaperInvert) {
        if (!nightPaperInvert) {
            null
        } else {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -1f, 0f, 0f, 0f, 255f,
                        0f, -1f, 0f, 0f, 255f,
                        0f, 0f, -1f, 0f, 255f,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                ),
            )
        }
    }

    val pages = pdfState
    if (pages == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${pages.size} PDF page(s)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
            )
            FilterChip(
                selected = nightPaperInvert,
                onClick = { nightPaperInvert = !nightPaperInvert },
                leadingIcon = { Icon(Icons.Outlined.DarkMode, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text("Night Paper") },
            )
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(pages) { index, bmp ->
                val aspect = (bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()).coerceIn(0.4f, 2.2f)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, cs.outlineVariant.copy(alpha = 0.45f)),
                ) {
                    Column {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "PDF Page ${index + 1}",
                            contentScale = ContentScale.FillWidth,
                            colorFilter = invertFilter,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(aspect),
                        )
                        Text(
                            text = "Page ${index + 1} / ${pages.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = cs.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SpreadsheetViewer(file: File, isCsv: Boolean) {
    val cs = MaterialTheme.colorScheme
    val parsed by produceState<ParsedSpreadsheetContent?>(initialValue = null, key1 = file.absolutePath) {
        value = withContext(Dispatchers.IO) {
            if (isCsv) parseCsvOrTsv(file) else parseXlsxWorkbook(file)
        }
    }
    var selectedSheetIdx by remember { mutableIntStateOf(0) }
    val workbook = parsed as? ParsedSpreadsheetContent.Sheets

    if (workbook == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    val sheets = workbook.sheets
    if (sheets.isEmpty()) {
        UnsupportedOrMissingViewer(message = "Spreadsheet contains no readable rows.", onOpenExternal = {})
        return
    }
    val currentSheet = sheets.getOrElse(selectedSheetIdx) { sheets.first() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        if (sheets.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                sheets.forEachIndexed { idx, tab ->
                    FilterChip(
                        selected = idx == selectedSheetIdx,
                        onClick = { selectedSheetIdx = idx },
                        label = { Text(tab.title) },
                    )
                }
            }
        }

        val hScroll = rememberScrollState()
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .horizontalScroll(hScroll),
            contentPadding = PaddingValues(12.dp),
        ) {
            itemsIndexed(currentSheet.rows) { rowIdx, row ->
                Row(
                    modifier = Modifier
                        .background(
                            if (rowIdx == 0) cs.primaryContainer.copy(alpha = 0.35f)
                            else if (rowIdx % 2 == 1) cs.surfaceContainerLow
                            else cs.background,
                        ),
                ) {
                    row.forEach { cell ->
                        Text(
                            text = cell,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (rowIdx == 0) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .width(136.dp)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                        )
                    }
                }
                HorizontalDivider(color = cs.outlineVariant.copy(alpha = 0.3f))
            }
        }
    }
}

@Composable
private fun BuiltInOfficeAndTextViewer(
    file: File,
    kind: BrowserViewerKind,
    onSaveToNote: (String) -> Unit,
) {
    val cs = MaterialTheme.colorScheme
    val context = LocalContext.current
    var saved by remember { mutableStateOf(false) }
    var copied by remember { mutableStateOf(false) }
    val extractedText by produceState<String?>(initialValue = null, key1 = file.absolutePath) {
        value = withContext(Dispatchers.IO) {
            when (kind) {
                BrowserViewerKind.WORD_DOCX -> extractDocxPlainText(file)
                BrowserViewerKind.SLIDES_PPTX -> extractPptxPlainText(file)
                else -> runCatching { file.readText().take(200_000) }.getOrDefault("")
            }
        }
    }

    val text = extractedText
    if (text == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText(file.name, text))
                    copied = true
                },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(6.dp))
                Text(if (copied) "Copied" else "Copy Text")
            }
            OutlinedButton(
                onClick = {
                    onSaveToNote(text)
                    saved = true
                },
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Outlined.BookmarkAdd, contentDescription = null, modifier = Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(6.dp))
                Text(if (saved) "Saved Note" else "Save Note")
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text(
                text = text.ifBlank { "Document appears empty." },
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = if (kind == BrowserViewerKind.TEXT_DOCUMENT &&
                    file.extension.lowercase(Locale.ROOT) in setOf("json", "xml", "kt", "py", "js", "css", "yaml")
                ) {
                    FontFamily.Monospace
                } else {
                    FontFamily.Default
                },
                color = cs.onBackground,
            )
        }
    }
}

@Composable
private fun UnsupportedOrMissingViewer(
    message: String,
    onOpenExternal: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(14.dp))
        OutlinedButton(onClick = onOpenExternal) {
            Text("Open with Another App")
        }
    }
}

internal fun extractDocxPlainText(file: File): String = runCatching {
    ZipInputStream(file.inputStream().buffered()).use { zis ->
        var entry = zis.nextEntry
        while (entry != null) {
            if (entry.name == "word/document.xml") {
                return@runCatching parseWordDocumentXml(zis)
            }
            entry = zis.nextEntry
        }
        "Could not locate word/document.xml inside DOCX archive."
    }
}.getOrElse { "Unable to read Word document: ${it.message}" }

internal fun parseWordDocumentXml(stream: InputStream): String {
    val parser = Xml.newPullParser().apply {
        setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        setInput(stream, "UTF-8")
    }
    val out = StringBuilder()
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        if (event == XmlPullParser.START_TAG) {
            when (parser.name.substringAfterLast(':')) {
                "t", "delText" -> out.append(parser.nextText())
                "tab" -> out.append('\t')
                "br" -> out.append('\n')
            }
        } else if (event == XmlPullParser.END_TAG) {
            when (parser.name.substringAfterLast(':')) {
                "p" -> out.append("\n\n")
                "tr" -> out.append('\n')
                "tc" -> out.append(" | ")
            }
        }
        event = parser.next()
    }
    return out.toString().trim()
}

internal fun extractPptxPlainText(file: File): String = runCatching {
    val slides = mutableListOf<Pair<Int, String>>()
    ZipInputStream(file.inputStream().buffered()).use { zis ->
        var entry = zis.nextEntry
        while (entry != null) {
            val match = Regex("ppt/slides/slide(\\d+)\\.xml").matchEntire(entry.name)
            if (match != null) {
                val num = match.groupValues[1].toIntOrNull() ?: 0
                slides.add(num to parsePresentationSlideXml(zis))
            }
            entry = zis.nextEntry
        }
    }
    slides.sortedBy { it.first }
        .joinToString("\n\n---\n\n") { (num, text) -> "Slide $num\n$text" }
        .ifBlank { "No text content found in presentation slides." }
}.getOrElse { "Unable to read PowerPoint deck: ${it.message}" }

private fun parsePresentationSlideXml(stream: InputStream): String {
    val parser = Xml.newPullParser().apply {
        setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        setInput(stream, "UTF-8")
    }
    val out = StringBuilder()
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        if (event == XmlPullParser.START_TAG && parser.name.substringAfterLast(':') == "t") {
            out.append(parser.nextText()).append(' ')
        } else if (event == XmlPullParser.END_TAG && parser.name.substringAfterLast(':') == "p") {
            out.append('\n')
        }
        event = parser.next()
    }
    return out.toString().trim()
}

internal fun parseCsvOrTsv(file: File): ParsedSpreadsheetContent {
    val sep = if (file.extension.equals("tsv", ignoreCase = true)) '\t' else ','
    val lines = runCatching { file.readLines().take(600) }.getOrDefault(emptyList())
    val rows = lines.map { line -> splitCsvRow(line, sep) }
    return ParsedSpreadsheetContent.Sheets(listOf(SpreadsheetTab(file.name, rows)))
}

internal fun splitCsvRow(line: String, separator: Char): List<String> {
    val cells = mutableListOf<String>()
    val current = StringBuilder()
    var inQuotes = false
    for (ch in line) {
        when {
            ch == '"' -> inQuotes = !inQuotes
            ch == separator && !inQuotes -> {
                cells.add(current.toString().trim())
                current.clear()
            }
            else -> current.append(ch)
        }
    }
    cells.add(current.toString().trim())
    return cells
}

internal fun parseXlsxWorkbook(file: File): ParsedSpreadsheetContent = runCatching {
    val sharedStrings = mutableListOf<String>()
    val rawSheets = mutableMapOf<String, ByteArray>()
    ZipInputStream(file.inputStream().buffered()).use { zis ->
        var entry = zis.nextEntry
        while (entry != null) {
            when {
                entry.name == "xl/sharedStrings.xml" -> sharedStrings.addAll(parseSharedStringsXml(zis))
                entry.name.startsWith("xl/worksheets/sheet") && entry.name.endsWith(".xml") -> {
                    rawSheets[entry.name] = zis.readBytes()
                }
            }
            entry = zis.nextEntry
        }
    }
    val tabs = rawSheets.entries.sortedBy { it.key }.mapIndexed { index, (_, bytes) ->
        SpreadsheetTab(
            title = "Sheet ${index + 1}",
            rows = parseWorksheetXml(bytes.inputStream(), sharedStrings),
        )
    }
    ParsedSpreadsheetContent.Sheets(tabs)
}.getOrDefault(ParsedSpreadsheetContent.Sheets(emptyList()))

private fun parseSharedStringsXml(stream: InputStream): List<String> {
    val parser = Xml.newPullParser().apply {
        setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        setInput(stream, "UTF-8")
    }
    val result = mutableListOf<String>()
    val buf = StringBuilder()
    var inItem = false
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
        val local = parser.name?.substringAfterLast(':').orEmpty()
        when (event) {
            XmlPullParser.START_TAG -> {
                if (local == "si") {
                    inItem = true
                    buf.clear()
                } else if (inItem && local == "t") {
                    buf.append(parser.nextText())
                }
            }
            XmlPullParser.END_TAG -> {
                if (local == "si") {
                    result.add(buf.toString())
                    inItem = false
                }
            }
        }
        event = parser.next()
    }
    return result
}

private fun parseWorksheetXml(stream: InputStream, sharedStrings: List<String>): List<List<String>> {
    val parser = Xml.newPullParser().apply {
        setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        setInput(stream, "UTF-8")
    }
    val rows = mutableListOf<List<String>>()
    var currentRow = mutableListOf<String>()
    var cellType = ""
    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT && rows.size < 400) {
        val local = parser.name?.substringAfterLast(':').orEmpty()
        if (event == XmlPullParser.START_TAG) {
            when (local) {
                "row" -> currentRow = mutableListOf()
                "c" -> cellType = parser.getAttributeValue(null, "t").orEmpty()
                "v", "t" -> appendWorksheetCell(parser.nextText(), cellType, sharedStrings, currentRow)
            }
        } else if (event == XmlPullParser.END_TAG && local == "row" && currentRow.isNotEmpty()) {
            rows.add(currentRow)
        }
        event = parser.next()
    }
    return rows
}

private fun appendWorksheetCell(
    rawVal: String,
    cellType: String,
    sharedStrings: List<String>,
    currentRow: MutableList<String>,
) {
    val resolved = if (cellType == "s") {
        rawVal.toIntOrNull()?.let { sharedStrings.getOrNull(it) } ?: rawVal
    } else {
        rawVal
    }
    currentRow.add(resolved)
}

private fun renderPdfPages(file: File): List<Bitmap> = runCatching {
    val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    pfd.use { descriptor ->
        PdfRenderer(descriptor).use { renderer ->
            val maxPages = renderer.pageCount.coerceAtMost(40)
            buildList(maxPages) {
                for (i in 0 until maxPages) {
                    renderer.openPage(i).use { page ->
                        val targetWidth = 1080
                        val scale = targetWidth.toFloat() / page.width.coerceAtLeast(1)
                        val targetHeight = (page.height * scale).toInt().coerceAtLeast(1)
                        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(android.graphics.Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        add(bitmap)
                    }
                }
            }
        }
    }
}.getOrDefault(emptyList())

private fun decodeSampledBitmap(file: File, maxDimension: Int): Bitmap? = runCatching {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.absolutePath, bounds)
    var sample = 1
    while ((bounds.outWidth / sample) > maxDimension || (bounds.outHeight / sample) > maxDimension) {
        sample *= 2
    }
    BitmapFactory.decodeFile(
        file.absolutePath,
        BitmapFactory.Options().apply { inSampleSize = sample },
    )
}.getOrNull()

private fun formatDurationMillis(millis: Long): String {
    val totalSeconds = (millis / 1000L).coerceAtLeast(0L)
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}
