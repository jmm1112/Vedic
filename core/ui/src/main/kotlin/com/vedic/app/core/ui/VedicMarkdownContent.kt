package com.vedic.app.core.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import java.net.URI
import kotlinx.coroutines.delay

data class MarkdownWebLink(
    val title: String,
    val url: String,
    val domain: String,
)

private val MARKDOWN_LINK_EXTRACT_REGEX = Regex("""\[([^\]]+)]\((https?://[^)\s]+)\)""")
private val BARE_URL_EXTRACT_REGEX = Regex("""(?<!\()https?://[^\s<>)\]]+""")

fun extractMarkdownWebLinks(markdown: String): List<MarkdownWebLink> {
    val found = LinkedHashMap<String, MarkdownWebLink>()
    MARKDOWN_LINK_EXTRACT_REGEX.findAll(markdown).forEach { match ->
        val rawTitle = match.groupValues[1].trim()
        val rawUrl = match.groupValues[2].trim().trimEnd('.', ',', ';')
        if (rawUrl !in found) {
            val domain = runCatching { URI(rawUrl).host?.removePrefix("www.").orEmpty() }
                .getOrDefault("")
                .ifBlank { "web" }
            found[rawUrl] = MarkdownWebLink(
                title = rawTitle.ifBlank { domain },
                url = rawUrl,
                domain = domain,
            )
        }
    }
    BARE_URL_EXTRACT_REGEX.findAll(markdown).forEach { match ->
        val rawUrl = match.value.trim().trimEnd('.', ',', ';')
        if (rawUrl !in found) {
            val domain = runCatching { URI(rawUrl).host?.removePrefix("www.").orEmpty() }
                .getOrDefault("")
                .ifBlank { "web" }
            found[rawUrl] = MarkdownWebLink(
                title = domain,
                url = rawUrl,
                domain = domain,
            )
        }
    }
    return found.values.toList()
}

/**
 * Clean, editorial native Jetpack Compose Markdown renderer for Vedic AI chat and Vedic Notes.
 *
 * Designed for ChatGPT / Gemini-grade readability:
 * - Zero ugly background highlight boxes behind inline bold, italic, code, or URN spans.
 * - Clean recursive inline parsing (`***bold italic***`, `**bold**`, `__bold__`, `*italic*`,
 *   `_italic_`, `~~strike~~`, `<u>underline</u>`, `` `code` ``, `[label](url)`, `[[WikiLinks]]`,
 *   `#tags`, and `vedic:` URNs).
 * - Proper fenced code blocks (`` ```lang ... ``` ``) with language badge and one-tap Copy.
 * - Grouped blockquotes, clean bordered Markdown tables with header shading, nested bullet and
 *   numbered lists, task checklists, horizontal rules, and streaming-safe dangling marker cleanup.
 */
@Composable
fun VedicMarkdownContent(
    markdown: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    mutedColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    codeBgColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    isStreaming: Boolean = false,
    onOpenUrl: ((String) -> Unit)? = null,
) {
    val blocks = remember(markdown, isStreaming) {
        parseMarkdownBlocks(
            rawMarkdown = if (isStreaming) sanitizeStreamingTail(markdown) else markdown,
        )
    }

    val bodyStyle = MaterialTheme.typography.bodyLarge.copy(
        lineHeight = 25.sp,
        letterSpacing = 0.1.sp,
    )

    SelectionContainer {
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            blocks.forEach { block ->
                when (block) {
                    is MarkdownBlock.Heading -> {
                        val (style, topPad, headingColor) = when (block.level) {
                            1 -> Triple(
                                MaterialTheme.typography.titleLarge.copy(lineHeight = 28.sp),
                                8.dp,
                                textColor,
                            )
                            2 -> Triple(
                                MaterialTheme.typography.titleMedium.copy(lineHeight = 24.sp),
                                6.dp,
                                textColor,
                            )
                            3 -> Triple(
                                MaterialTheme.typography.titleSmall.copy(lineHeight = 22.sp),
                                4.dp,
                                accentColor,
                            )
                            else -> Triple(
                                MaterialTheme.typography.labelLarge.copy(lineHeight = 20.sp),
                                2.dp,
                                mutedColor,
                            )
                        }
                        Text(
                            text = parseInlineMarkdown(
                                input = block.text,
                                accentColor = accentColor,
                                mutedColor = mutedColor,
                                onOpenUrl = onOpenUrl,
                            ),
                            style = style,
                            fontWeight = FontWeight.Bold,
                            color = headingColor,
                            modifier = Modifier.padding(top = topPad),
                        )
                    }

                    is MarkdownBlock.Paragraph -> {
                        Text(
                            text = parseInlineMarkdown(
                                input = block.text,
                                accentColor = accentColor,
                                mutedColor = mutedColor,
                                onOpenUrl = onOpenUrl,
                            ),
                            style = bodyStyle,
                            color = textColor,
                        )
                    }

                    is MarkdownBlock.HorizontalRule -> {
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                        )
                    }

                    is MarkdownBlock.Blockquote -> {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min)
                                .padding(vertical = 2.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(accentColor.copy(alpha = 0.72f)),
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(vertical = 2.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                block.lines.forEach { quoteLine ->
                                    Text(
                                        text = parseInlineMarkdown(
                                            input = quoteLine,
                                            accentColor = accentColor,
                                            mutedColor = mutedColor,
                                            onOpenUrl = onOpenUrl,
                                        ),
                                        style = bodyStyle.copy(fontStyle = FontStyle.Italic),
                                        color = textColor.copy(alpha = 0.88f),
                                    )
                                }
                            }
                        }
                    }

                    is MarkdownBlock.CodeBlock -> {
                        MarkdownCodeBlockCard(
                            language = block.language,
                            code = block.code,
                            codeBgColor = codeBgColor,
                            textColor = textColor,
                            mutedColor = mutedColor,
                        )
                    }

                    is MarkdownBlock.BulletList -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            block.items.forEach { item ->
                                val indentDp = (item.indentLevel.coerceAtMost(3) * 16).dp
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = indentDp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Text(
                                        text = if (item.indentLevel > 0) "◦" else "•",
                                        style = bodyStyle,
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        modifier = Modifier.padding(start = 4.dp),
                                    )
                                    Text(
                                        text = parseInlineMarkdown(
                                            input = item.text,
                                            accentColor = accentColor,
                                            mutedColor = mutedColor,
                                            onOpenUrl = onOpenUrl,
                                        ),
                                        style = bodyStyle,
                                        color = textColor,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    is MarkdownBlock.OrderedList -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            block.items.forEach { item ->
                                val indentDp = (item.indentLevel.coerceAtMost(3) * 16).dp
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = indentDp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Text(
                                        text = item.marker,
                                        style = bodyStyle,
                                        fontWeight = FontWeight.SemiBold,
                                        color = accentColor,
                                        modifier = Modifier.widthIn(min = 22.dp),
                                    )
                                    Text(
                                        text = parseInlineMarkdown(
                                            input = item.text,
                                            accentColor = accentColor,
                                            mutedColor = mutedColor,
                                            onOpenUrl = onOpenUrl,
                                        ),
                                        style = bodyStyle,
                                        color = textColor,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    is MarkdownBlock.Checklist -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            block.items.forEach { item ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(
                                        imageVector = if (item.checked) {
                                            Icons.Filled.CheckBox
                                        } else {
                                            Icons.Outlined.CheckBoxOutlineBlank
                                        },
                                        contentDescription = if (item.checked) "Completed item" else "Open checklist item",
                                        tint = if (item.checked) accentColor else mutedColor,
                                        modifier = Modifier
                                            .padding(top = 3.dp)
                                            .size(18.dp),
                                    )
                                    Text(
                                        text = parseInlineMarkdown(
                                            input = item.text,
                                            accentColor = accentColor,
                                            mutedColor = mutedColor,
                                            onOpenUrl = onOpenUrl,
                                        ),
                                        style = bodyStyle.copy(
                                            textDecoration = if (item.checked) {
                                                TextDecoration.LineThrough
                                            } else {
                                                TextDecoration.None
                                            },
                                        ),
                                        color = if (item.checked) mutedColor else textColor,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    is MarkdownBlock.Table -> {
                        MarkdownTableCard(
                            headers = block.headers,
                            rows = block.rows,
                            textColor = textColor,
                            accentColor = accentColor,
                            mutedColor = mutedColor,
                            headerBg = codeBgColor.copy(alpha = 0.55f),
                            onOpenUrl = onOpenUrl,
                        )
                    }

                    is MarkdownBlock.Image -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = codeBgColor.copy(alpha = 0.4f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            AsyncImage(
                                model = block.uri,
                                contentDescription = block.alt.ifBlank { "Attached image" },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 120.dp, max = 280.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarkdownCodeBlockCard(
    language: String?,
    code: String,
    codeBgColor: Color,
    textColor: Color,
    mutedColor: Color,
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember(code) { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800)
            copied = false
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = codeBgColor.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(codeBgColor.copy(alpha = 0.9f))
                    .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = language?.takeIf { it.isNotBlank() }?.lowercase() ?: "text",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = mutedColor,
                )
                IconButton(
                    onClick = {
                        clipboard.setText(AnnotatedString(code))
                        copied = true
                    },
                    modifier = Modifier.size(34.dp),
                ) {
                    AnimatedVisibility(visible = copied, enter = fadeIn(), exit = fadeOut()) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Copied code",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    AnimatedVisibility(visible = !copied, enter = fadeIn(), exit = fadeOut()) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = "Copy code",
                            tint = mutedColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(
                    text = code,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    ),
                    color = textColor,
                )
            }
        }
    }
}

@Composable
private fun MarkdownTableCard(
    headers: List<String>,
    rows: List<List<String>>,
    textColor: Color,
    accentColor: Color,
    mutedColor: Color,
    headerBg: Color,
    onOpenUrl: ((String) -> Unit)? = null,
) {
    val columnCount = maxOf(headers.size, rows.maxOfOrNull { it.size } ?: 0).coerceAtLeast(1)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            if (headers.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBg)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (c in 0 until columnCount) {
                        val cell = headers.getOrElse(c) { "" }
                        Text(
                            text = parseInlineMarkdown(cell, accentColor, mutedColor, onOpenUrl),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            rows.forEachIndexed { rowIdx, row ->
                if (rowIdx > 0 || headers.isNotEmpty()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    for (c in 0 until columnCount) {
                        val cell = row.getOrElse(c) { "" }
                        Text(
                            text = parseInlineMarkdown(cell, accentColor, mutedColor, onOpenUrl),
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = textColor,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/** A bounded text preview for note cards that preserves emphasis and omits Markdown delimiters. */
fun compactMarkdownPreview(markdown: String): AnnotatedString = buildAnnotatedString {
    fun inline(text: String) = parseInlineMarkdown(text, Color.Unspecified, Color.Unspecified)

    val lines = parseMarkdownBlocks(markdown.take(2_048)).asSequence().flatMap { block ->
        when (block) {
            is MarkdownBlock.Heading -> sequenceOf(buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(inline(block.text)) }
            })
            is MarkdownBlock.Paragraph -> sequenceOf(inline(block.text))
            is MarkdownBlock.Blockquote -> block.lines.asSequence().map(::inline)
            is MarkdownBlock.CodeBlock -> sequenceOf(AnnotatedString(block.code))
            is MarkdownBlock.BulletList -> block.items.asSequence().map { inline("• ${it.text}") }
            is MarkdownBlock.OrderedList -> block.items.asSequence().map { inline("${it.marker} ${it.text}") }
            is MarkdownBlock.Checklist -> block.items.asSequence().map { inline("${if (it.checked) "☑" else "☐"} ${it.text}") }
            is MarkdownBlock.Table -> (sequenceOf(block.headers) + block.rows.asSequence()).map { inline(it.joinToString(" · ")) }
            is MarkdownBlock.Image, MarkdownBlock.HorizontalRule -> emptySequence()
        }
    }
    lines.take(12).forEachIndexed { index, line ->
        if (index > 0) append('\n')
        append(line)
    }
}

private sealed interface MarkdownBlock {
    data class Heading(val level: Int, val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data object HorizontalRule : MarkdownBlock
    data class Blockquote(val lines: List<String>) : MarkdownBlock
    data class CodeBlock(val language: String?, val code: String) : MarkdownBlock
    data class BulletItem(val indentLevel: Int, val text: String)
    data class BulletList(val items: List<BulletItem>) : MarkdownBlock
    data class OrderedItem(val indentLevel: Int, val marker: String, val text: String)
    data class OrderedList(val items: List<OrderedItem>) : MarkdownBlock
    data class ChecklistItem(val checked: Boolean, val text: String)
    data class Checklist(val items: List<ChecklistItem>) : MarkdownBlock
    data class Table(val headers: List<String>, val rows: List<List<String>>) : MarkdownBlock
    data class Image(val alt: String, val uri: String) : MarkdownBlock
}

private val NUMBERED_LIST_REGEX = Regex("^(\\d+\\.)\\s+(.*)$")
private val HEADING_REGEX = Regex("^(#{1,6})\\s+(.*)$")
private val HR_REGEX = Regex("^(-{3,}|\\*{3,}|_{3,})$")
private val CHECKLIST_REGEX = Regex("^[-*]\\s+\\[([ xX])]\\s+(.*)$")
private val BULLET_REGEX = Regex("^[-*•+]\\s+(.*)$")
private val TABLE_SEPARATOR_CELL_REGEX = Regex("^:?-{2,}:?$")
private val IMAGE_BLOCK_REGEX = Regex("""^!\[([^\]]*)]\(([^)\s]+)\)$""")

private fun isBlockBoundary(line: String): Boolean {
    val cur = line.trim()
    return cur.isEmpty() ||
        cur.startsWith("```") ||
        HR_REGEX.matches(cur) ||
        IMAGE_BLOCK_REGEX.matches(cur) ||
        HEADING_REGEX.matches(cur) ||
        cur.startsWith(">") ||
        isPipeTableRow(cur) ||
        CHECKLIST_REGEX.matches(cur) ||
        BULLET_REGEX.matches(cur) ||
        NUMBERED_LIST_REGEX.matches(cur)
}

private fun parseCodeFence(lines: List<String>, startIdx: Int): Pair<MarkdownBlock.CodeBlock, Int> {
    val lang = lines[startIdx].trim().removePrefix("```").trim().takeIf { it.isNotBlank() }
    val codeLines = mutableListOf<String>()
    var i = startIdx + 1
    while (i < lines.size && !lines[i].trim().startsWith("```")) {
        codeLines.add(lines[i])
        i++
    }
    if (i < lines.size && lines[i].trim().startsWith("```")) i++
    return MarkdownBlock.CodeBlock(language = lang, code = codeLines.joinToString("\n")) to i
}

private fun parsePipeTable(lines: List<String>, startIdx: Int): Pair<MarkdownBlock.Table?, Int> {
    val rawRows = mutableListOf<List<String>>()
    var headerRow: List<String>? = null
    var seenSeparator = false
    var i = startIdx
    while (i < lines.size && isPipeTableRow(lines[i].trim())) {
        val cells = splitPipeRow(lines[i].trim())
        val isSep = cells.isNotEmpty() && cells.all { TABLE_SEPARATOR_CELL_REGEX.matches(it) }
        if (isSep) {
            if (headerRow == null && rawRows.size == 1) headerRow = rawRows.removeAt(0)
            seenSeparator = true
        } else {
            rawRows.add(cells)
        }
        i++
    }
    val headers = headerRow ?: if (seenSeparator) emptyList() else rawRows.firstOrNull().orEmpty()
    val bodyRows = if (headerRow != null || seenSeparator) rawRows else rawRows.drop(1)
    val table = if (headers.isNotEmpty() || bodyRows.isNotEmpty()) MarkdownBlock.Table(headers, bodyRows) else null
    return table to i
}

private fun parseBlockAtIndex(lines: List<String>, startIdx: Int): Pair<MarkdownBlock?, Int> {
    val trimmed = lines[startIdx].trim()
    if (trimmed.isEmpty()) return null to (startIdx + 1)
    if (trimmed.startsWith("```")) return parseCodeFence(lines, startIdx)
    if (HR_REGEX.matches(trimmed)) return MarkdownBlock.HorizontalRule to (startIdx + 1)
    IMAGE_BLOCK_REGEX.matchEntire(trimmed)?.let { m ->
        return MarkdownBlock.Image(alt = m.groupValues[1].trim(), uri = m.groupValues[2].trim()) to (startIdx + 1)
    }
    HEADING_REGEX.matchEntire(trimmed)?.let { m ->
        return MarkdownBlock.Heading(level = m.groupValues[1].length, text = m.groupValues[2].trim()) to (startIdx + 1)
    }
    return when {
        trimmed.startsWith(">") -> parseBlockquote(lines, startIdx)
        isPipeTableRow(trimmed) -> parsePipeTable(lines, startIdx)
        CHECKLIST_REGEX.matches(trimmed) -> parseChecklistBlock(lines, startIdx)
        BULLET_REGEX.matches(trimmed) -> parseBulletBlock(lines, startIdx)
        NUMBERED_LIST_REGEX.matches(trimmed) -> parseOrderedBlock(lines, startIdx)
        else -> parseParagraphBlock(lines, startIdx)
    }
}

private fun parseBlockquote(lines: List<String>, startIdx: Int): Pair<MarkdownBlock.Blockquote?, Int> {
    val quoteLines = mutableListOf<String>()
    var i = startIdx
    while (i < lines.size && lines[i].trim().startsWith(">")) {
        val content = lines[i].trim().removePrefix(">").trim()
        if (content.isNotEmpty()) quoteLines.add(content)
        i++
    }
    return (if (quoteLines.isNotEmpty()) MarkdownBlock.Blockquote(quoteLines) else null) to i
}

private fun parseChecklistBlock(lines: List<String>, startIdx: Int): Pair<MarkdownBlock.Checklist, Int> {
    val items = mutableListOf<MarkdownBlock.ChecklistItem>()
    var i = startIdx
    while (i < lines.size) {
        val m = CHECKLIST_REGEX.matchEntire(lines[i].trim()) ?: break
        items.add(MarkdownBlock.ChecklistItem(m.groupValues[1].equals("x", ignoreCase = true), m.groupValues[2].trim()))
        i++
    }
    return MarkdownBlock.Checklist(items) to i
}

private fun leadingIndentLevel(line: String): Int =
    line.takeWhile { it == ' ' || it == '\t' }.sumOf { if (it == '\t') 2 else 1 } / 2

private fun parseBulletBlock(lines: List<String>, startIdx: Int): Pair<MarkdownBlock.BulletList, Int> {
    val items = mutableListOf<MarkdownBlock.BulletItem>()
    var i = startIdx
    while (i < lines.size) {
        val line = lines[i]
        val m = BULLET_REGEX.matchEntire(line.trim()) ?: break
        items.add(MarkdownBlock.BulletItem(leadingIndentLevel(line), m.groupValues[1].trim()))
        i++
    }
    return MarkdownBlock.BulletList(items) to i
}

private fun parseOrderedBlock(lines: List<String>, startIdx: Int): Pair<MarkdownBlock.OrderedList, Int> {
    val items = mutableListOf<MarkdownBlock.OrderedItem>()
    var i = startIdx
    while (i < lines.size) {
        val line = lines[i]
        val m = NUMBERED_LIST_REGEX.matchEntire(line.trim()) ?: break
        items.add(MarkdownBlock.OrderedItem(leadingIndentLevel(line), m.groupValues[1], m.groupValues[2].trim()))
        i++
    }
    return MarkdownBlock.OrderedList(items) to i
}

private fun parseParagraphBlock(lines: List<String>, startIdx: Int): Pair<MarkdownBlock.Paragraph?, Int> {
    val paragraphLines = mutableListOf<String>()
    var i = startIdx
    while (i < lines.size && !isBlockBoundary(lines[i])) {
        paragraphLines.add(lines[i].trim())
        i++
    }
    return (if (paragraphLines.isNotEmpty()) MarkdownBlock.Paragraph(paragraphLines.joinToString(" ")) else null) to i
}

private fun parseMarkdownBlocks(rawMarkdown: String): List<MarkdownBlock> {
    val lines = rawMarkdown.replace("\r\n", "\n").split('\n')
    val blocks = mutableListOf<MarkdownBlock>()
    var i = 0
    while (i < lines.size) {
        val (block, nextIdx) = parseBlockAtIndex(lines, i)
        if (block != null) blocks.add(block)
        i = if (nextIdx > i) nextIdx else i + 1
    }
    return blocks
}

private fun isPipeTableRow(trimmed: String): Boolean =
    trimmed.startsWith("|") && trimmed.endsWith("|") && trimmed.count { it == '|' } >= 2

private fun splitPipeRow(trimmed: String): List<String> =
    trimmed.trim('|').split('|').map { it.trim() }

/**
 * Prevents dangling unclosed `**`, `*`, `` ` ``, or `~~` markers from flickering as raw syntax
 * while tokens are actively streaming in.
 */
private fun sanitizeStreamingTail(text: String): String {
    var out = text
    // Strip trailing partial markdown delimiters at the very end of the live buffer
    while (out.endsWith("**") || out.endsWith("~~") || out.endsWith("__")) {
        out = out.dropLast(2)
    }
    if (out.endsWith("*") && !out.endsWith("\\*")) {
        // Only strip if the last line has an odd number of single asterisks
        val lastLine = out.substringAfterLast('\n')
        if (lastLine.count { it == '*' } % 2 == 1) {
            out = out.dropLast(1)
        }
    }
    if (out.endsWith("`") && !out.endsWith("```")) {
        val lastLine = out.substringAfterLast('\n')
        if (lastLine.count { it == '`' } % 2 == 1) {
            out = out.dropLast(1)
        }
    }
    return out
}

internal fun parseInlineMarkdown(
    input: String,
    accentColor: Color,
    mutedColor: Color,
    onOpenUrl: ((String) -> Unit)? = null,
): AnnotatedString = buildAnnotatedString {
    appendInlineMarkdown(
        builder = this,
        input = input,
        accentColor = accentColor,
        mutedColor = mutedColor,
        onOpenUrl = onOpenUrl,
    )
}

private fun appendInlineMarkdown(
    builder: AnnotatedString.Builder,
    input: String,
    accentColor: Color,
    mutedColor: Color,
    onOpenUrl: ((String) -> Unit)? = null,
) {
    var i = 0
    while (i < input.length) {
        val next = consumeDelimitedSpan(builder, input, i, accentColor, mutedColor)
            ?: consumeReferenceToken(builder, input, i, accentColor, onOpenUrl)
            ?: consumeEmphasisOrCode(builder, input, i, accentColor, mutedColor)
        if (next != null) {
            i = next
        } else {
            builder.append(input[i])
            i++
        }
    }
}

private fun consumeDelimitedSpan(
    builder: AnnotatedString.Builder,
    input: String,
    i: Int,
    accentColor: Color,
    mutedColor: Color,
): Int? {
    val n = input.length
    if (input[i] == '\\' && i + 1 < n && input[i + 1] in charArrayOf('*', '_', '`', '~', '[', ']', '\\')) {
        builder.append(input[i + 1])
        return i + 2
    }
    return when {
        input.startsWith("***", i) -> consumeWrapped(builder, input, i, "***", "***", SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic), accentColor, mutedColor)
        input.startsWith("**", i) -> consumeWrapped(builder, input, i, "**", "**", SpanStyle(fontWeight = FontWeight.Bold), accentColor, mutedColor)
        input.startsWith("__", i) && (i == 0 || !input[i - 1].isLetterOrDigit()) ->
            consumeWrappedOrLiteral(builder, input, i, "__", SpanStyle(fontWeight = FontWeight.Bold), accentColor, mutedColor)
        input.startsWith("~~", i) ->
            consumeWrapped(builder, input, i, "~~", "~~", SpanStyle(textDecoration = TextDecoration.LineThrough, color = mutedColor), accentColor, mutedColor)
        input.startsWith("<u>", i, ignoreCase = true) ->
            consumeWrapped(builder, input, i, "<u>", "</u>", SpanStyle(textDecoration = TextDecoration.Underline), accentColor, mutedColor, ignoreCase = true)
        input.startsWith("[[", i) -> consumeWikiLink(builder, input, i, accentColor)
        else -> null
    }
}

private fun consumeWrapped(
    builder: AnnotatedString.Builder,
    input: String,
    i: Int,
    open: String,
    close: String,
    style: SpanStyle,
    accentColor: Color,
    mutedColor: Color,
    ignoreCase: Boolean = false,
): Int {
    val end = input.indexOf(close, i + open.length, ignoreCase = ignoreCase)
    if (end <= i + open.length) return i + open.length
    builder.withStyle(style) {
        appendInlineMarkdown(this, input.substring(i + open.length, end), accentColor, mutedColor)
    }
    return end + close.length
}

private fun consumeWrappedOrLiteral(
    builder: AnnotatedString.Builder,
    input: String,
    i: Int,
    marker: String,
    style: SpanStyle,
    accentColor: Color,
    mutedColor: Color,
): Int {
    val end = input.indexOf(marker, i + marker.length)
    if (end <= i + marker.length) {
        builder.append(marker)
        return i + marker.length
    }
    builder.withStyle(style) {
        appendInlineMarkdown(this, input.substring(i + marker.length, end), accentColor, mutedColor)
    }
    return end + marker.length
}

private fun consumeWikiLink(builder: AnnotatedString.Builder, input: String, i: Int, accentColor: Color): Int? {
    val end = input.indexOf("]]", i + 2)
    if (end <= i + 2) return null
    builder.withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.SemiBold, textDecoration = TextDecoration.Underline)) {
        append(input.substring(i + 2, end))
    }
    return end + 2
}

private fun consumeReferenceToken(
    builder: AnnotatedString.Builder,
    input: String,
    i: Int,
    accentColor: Color,
    onOpenUrl: ((String) -> Unit)?,
): Int? {
    val n = input.length
    return when {
        input[i] == '[' -> consumeMarkdownLink(builder, input, i, accentColor, onOpenUrl)
        input.startsWith("https://", i) || input.startsWith("http://", i) -> consumeBareUrl(builder, input, i, accentColor, onOpenUrl)
        input.startsWith("vedic:", i) -> consumeVedicUrn(builder, input, i, accentColor)
        input[i] == '#' && (i == 0 || input[i - 1].isWhitespace()) && i + 1 < n && input[i + 1].isLetterOrDigit() ->
            consumeHashtag(builder, input, i, accentColor)
        else -> null
    }
}

private fun consumeMarkdownLink(
    builder: AnnotatedString.Builder,
    input: String,
    i: Int,
    accentColor: Color,
    onOpenUrl: ((String) -> Unit)?,
): Int? {
    val closeBracket = input.indexOf(']', i + 1)
    if (closeBracket <= i + 1 || closeBracket + 1 >= input.length || input[closeBracket + 1] != '(') return null
    val closeParen = input.indexOf(')', closeBracket + 2)
    if (closeParen <= closeBracket + 2) return null
    val label = input.substring(i + 1, closeBracket)
    val url = input.substring(closeBracket + 2, closeParen).trim()
    appendLinkText(builder, label, url, accentColor, onOpenUrl, allowHttp = url.startsWith("https://", true) || url.startsWith("http://", true))
    return closeParen + 1
}

private fun consumeBareUrl(
    builder: AnnotatedString.Builder,
    input: String,
    i: Int,
    accentColor: Color,
    onOpenUrl: ((String) -> Unit)?,
): Int {
    var end = i + 7
    while (end < input.length && !input[end].isWhitespace() && input[end] !in charArrayOf(')', ']', '>', '"', '\'')) {
        end++
    }
    val url = input.substring(i, end).trimEnd('.', ',', ';')
    appendLinkText(builder, url, url, accentColor, onOpenUrl, allowHttp = true)
    return i + url.length
}

private fun appendLinkText(
    builder: AnnotatedString.Builder,
    label: String,
    url: String,
    accentColor: Color,
    onOpenUrl: ((String) -> Unit)?,
    allowHttp: Boolean,
) {
    val linkStyle = SpanStyle(color = accentColor, fontWeight = FontWeight.Medium, textDecoration = TextDecoration.Underline)
    if (onOpenUrl != null && allowHttp) {
        builder.withLink(
            LinkAnnotation.Clickable(
                tag = url,
                styles = TextLinkStyles(style = linkStyle),
                linkInteractionListener = { onOpenUrl(url) },
            ),
        ) { append(label) }
    } else {
        builder.withStyle(linkStyle) { append(label) }
    }
}

private fun consumeVedicUrn(builder: AnnotatedString.Builder, input: String, i: Int, accentColor: Color): Int {
    var end = i + 6
    while (end < input.length && !input[end].isWhitespace() && input[end] !in charArrayOf(',', ')', ']', ';', '"', '\'')) {
        end++
    }
    val rawUrn = input.substring(i, end).trimEnd('.')
    builder.withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.SemiBold)) {
        append(formatCompactUrnLabel(rawUrn))
    }
    return i + rawUrn.length
}

private fun consumeHashtag(builder: AnnotatedString.Builder, input: String, i: Int, accentColor: Color): Int {
    var end = i + 1
    while (end < input.length && (input[end].isLetterOrDigit() || input[end] == '_' || input[end] == '-')) {
        end++
    }
    builder.withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Medium)) {
        append(input.substring(i, end))
    }
    return end
}

private fun consumeEmphasisOrCode(
    builder: AnnotatedString.Builder,
    input: String,
    i: Int,
    accentColor: Color,
    mutedColor: Color,
): Int? {
    val n = input.length
    if (input[i] == '`') {
        val end = input.indexOf('`', i + 1)
        if (end <= i + 1) return i + 1
        builder.withStyle(SpanStyle(fontFamily = FontFamily.Monospace, fontSize = 0.92.em, color = accentColor, fontWeight = FontWeight.Medium)) {
            append(input.substring(i + 1, end))
        }
        return end + 1
    }
    if (input[i] == '*' && i + 1 < n && !input[i + 1].isWhitespace()) {
        val end = findClosingSingleMarker(input, i + 1, '*')
        if (end > i + 1) {
            builder.withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                appendInlineMarkdown(this, input.substring(i + 1, end), accentColor, mutedColor)
            }
            return end + 1
        }
    }
    if (canStartUnderscoreItalic(input, i)) {
        val end = findClosingSingleMarker(input, i + 1, '_')
        if (end > i + 1 && (end + 1 >= n || !input[end + 1].isLetterOrDigit())) {
            builder.withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                appendInlineMarkdown(this, input.substring(i + 1, end), accentColor, mutedColor)
            }
            return end + 1
        }
    }
    return null
}

private fun canStartUnderscoreItalic(input: String, index: Int): Boolean {
    if (input[index] != '_' || index + 1 >= input.length) return false
    val validLeft = index == 0 || !input[index - 1].isLetterOrDigit()
    return validLeft && !input[index + 1].isWhitespace()
}

private fun findClosingSingleMarker(input: String, start: Int, marker: Char): Int {
    var idx = start
    while (idx < input.length) {
        if (input[idx] == marker) {
            val prevIsSpace = idx > start && input[idx - 1].isWhitespace()
            val isDouble = idx + 1 < input.length && input[idx + 1] == marker
            if (!prevIsSpace && !isDouble) {
                return idx
            }
        }
        idx++
    }
    return -1
}

private fun formatCompactUrnLabel(urn: String): String {
    val parts = urn.split(':')
    if (parts.size < 3) return urn
    val prefix = when (parts[1].lowercase()) {
        "bg" -> "BG"
        "ram" -> "Ramayana"
        "mbh" -> "Mahabharata"
        "rcm" -> "Ramcharitmanas"
        "ys" -> "Yoga Sutras"
        "av" -> "Ashtavakra Gita"
        "vc" -> "Vivekachudamani"
        "up" -> "Upanishads"
        "rv" -> "Rigveda"
        "yv" -> "Yajurveda"
        "avd" -> "Atharvaveda"
        "dm" -> "Devi Mahatmyam"
        "bp" -> "Bhagavata Purana"
        "mp" -> "Markandeya Purana"
        "ms" -> "Manu Smriti"
        "ps" -> "Parashara Smriti"
        "yvsh" -> "Yoga Vasishtha"
        "cs" -> "Charaka Samhita"
        "ob" -> "Odia Bhagabata"
        "rmk" -> "Ramopakhyana"
        else -> parts[1].uppercase()
    }
    val ref = parts.drop(2).joinToString(":")
    return "$prefix $ref"
}
