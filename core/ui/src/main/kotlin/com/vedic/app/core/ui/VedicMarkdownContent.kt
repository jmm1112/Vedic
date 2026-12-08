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

private fun parseMarkdownBlocks(rawMarkdown: String): List<MarkdownBlock> {
    val lines = rawMarkdown.replace("\r\n", "\n").split('\n')
    val blocks = mutableListOf<MarkdownBlock>()
    var i = 0

    while (i < lines.size) {
        val raw = lines[i]
        val trimmed = raw.trim()

        if (trimmed.isEmpty()) {
            i++
            continue
        }

        // Fenced code block: ```lang ... ```
        if (trimmed.startsWith("```")) {
            val lang = trimmed.removePrefix("```").trim().takeIf { it.isNotBlank() }
            val codeLines = mutableListOf<String>()
            i++
            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                codeLines.add(lines[i])
                i++
            }
            if (i < lines.size && lines[i].trim().startsWith("```")) {
                i++
            }
            blocks.add(MarkdownBlock.CodeBlock(language = lang, code = codeLines.joinToString("\n")))
            continue
        }

        // Horizontal rule
        if (HR_REGEX.matches(trimmed)) {
            blocks.add(MarkdownBlock.HorizontalRule)
            i++
            continue
        }

        // Standalone image ![alt](uri)
        val imageMatch = IMAGE_BLOCK_REGEX.matchEntire(trimmed)
        if (imageMatch != null) {
            blocks.add(
                MarkdownBlock.Image(
                    alt = imageMatch.groupValues[1].trim(),
                    uri = imageMatch.groupValues[2].trim(),
                ),
            )
            i++
            continue
        }

        // Heading (# .. ######)
        val headingMatch = HEADING_REGEX.matchEntire(trimmed)
        if (headingMatch != null) {
            blocks.add(
                MarkdownBlock.Heading(
                    level = headingMatch.groupValues[1].length,
                    text = headingMatch.groupValues[2].trim(),
                ),
            )
            i++
            continue
        }

        // Blockquote (group consecutive lines starting with >)
        if (trimmed.startsWith(">")) {
            val quoteLines = mutableListOf<String>()
            while (i < lines.size && lines[i].trim().startsWith(">")) {
                val content = lines[i].trim().removePrefix(">").trim()
                if (content.isNotEmpty()) quoteLines.add(content)
                i++
            }
            if (quoteLines.isNotEmpty()) {
                blocks.add(MarkdownBlock.Blockquote(quoteLines))
            }
            continue
        }

        // Markdown Table (group consecutive | ... | lines)
        if (isPipeTableRow(trimmed)) {
            val rawRows = mutableListOf<List<String>>()
            var headerRow: List<String>? = null
            var seenSeparator = false
            while (i < lines.size && isPipeTableRow(lines[i].trim())) {
                val cells = splitPipeRow(lines[i].trim())
                val isSep = cells.isNotEmpty() && cells.all { TABLE_SEPARATOR_CELL_REGEX.matches(it) }
                if (isSep) {
                    if (headerRow == null && rawRows.size == 1) {
                        headerRow = rawRows.removeAt(0)
                    }
                    seenSeparator = true
                } else {
                    rawRows.add(cells)
                }
                i++
            }
            val headers = headerRow ?: if (seenSeparator) emptyList() else rawRows.firstOrNull().orEmpty()
            val bodyRows = if (headerRow != null || seenSeparator) rawRows else rawRows.drop(1)
            if (headers.isNotEmpty() || bodyRows.isNotEmpty()) {
                blocks.add(MarkdownBlock.Table(headers = headers, rows = bodyRows))
            }
            continue
        }

        // Checklist
        if (CHECKLIST_REGEX.matches(trimmed)) {
            val items = mutableListOf<MarkdownBlock.ChecklistItem>()
            while (i < lines.size) {
                val m = CHECKLIST_REGEX.matchEntire(lines[i].trim()) ?: break
                items.add(
                    MarkdownBlock.ChecklistItem(
                        checked = m.groupValues[1].equals("x", ignoreCase = true),
                        text = m.groupValues[2].trim(),
                    ),
                )
                i++
            }
            blocks.add(MarkdownBlock.Checklist(items))
            continue
        }

        // Bullet list (supports indentation)
        if (BULLET_REGEX.matches(trimmed)) {
            val items = mutableListOf<MarkdownBlock.BulletItem>()
            while (i < lines.size) {
                val line = lines[i]
                val lineTrimmed = line.trim()
                val m = BULLET_REGEX.matchEntire(lineTrimmed) ?: break
                val leadingSpaces = line.takeWhile { it == ' ' || it == '\t' }
                    .sumOf { if (it == '\t') 2 else 1 }
                items.add(
                    MarkdownBlock.BulletItem(
                        indentLevel = leadingSpaces / 2,
                        text = m.groupValues[1].trim(),
                    ),
                )
                i++
            }
            blocks.add(MarkdownBlock.BulletList(items))
            continue
        }

        // Ordered list
        if (NUMBERED_LIST_REGEX.matches(trimmed)) {
            val items = mutableListOf<MarkdownBlock.OrderedItem>()
            while (i < lines.size) {
                val line = lines[i]
                val lineTrimmed = line.trim()
                val m = NUMBERED_LIST_REGEX.matchEntire(lineTrimmed) ?: break
                val leadingSpaces = line.takeWhile { it == ' ' || it == '\t' }
                    .sumOf { if (it == '\t') 2 else 1 }
                items.add(
                    MarkdownBlock.OrderedItem(
                        indentLevel = leadingSpaces / 2,
                        marker = m.groupValues[1],
                        text = m.groupValues[2].trim(),
                    ),
                )
                i++
            }
            blocks.add(MarkdownBlock.OrderedList(items))
            continue
        }

        // Paragraph: coalesce consecutive plain text lines until blank line or block boundary
        val paragraphLines = mutableListOf<String>()
        while (i < lines.size) {
            val cur = lines[i].trim()
            if (cur.isEmpty() ||
                cur.startsWith("```") ||
                HR_REGEX.matches(cur) ||
                IMAGE_BLOCK_REGEX.matches(cur) ||
                HEADING_REGEX.matches(cur) ||
                cur.startsWith(">") ||
                isPipeTableRow(cur) ||
                CHECKLIST_REGEX.matches(cur) ||
                BULLET_REGEX.matches(cur) ||
                NUMBERED_LIST_REGEX.matches(cur)
            ) {
                break
            }
            paragraphLines.add(cur)
            i++
        }
        if (paragraphLines.isNotEmpty()) {
            blocks.add(MarkdownBlock.Paragraph(paragraphLines.joinToString(" ")))
        }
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
    val n = input.length

    while (i < n) {
        when {
            // Escaped character \* \_ \`
            input[i] == '\\' && i + 1 < n && input[i + 1] in charArrayOf('*', '_', '`', '~', '[', ']', '\\') -> {
                builder.append(input[i + 1])
                i += 2
            }

            // ***bold italic***
            input.startsWith("***", i) -> {
                val end = input.indexOf("***", i + 3)
                if (end > i + 3) {
                    builder.withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)) {
                        appendInlineMarkdown(this, input.substring(i + 3, end), accentColor, mutedColor)
                    }
                    i = end + 3
                } else {
                    i += 3
                }
            }

            // **bold**
            input.startsWith("**", i) -> {
                val end = input.indexOf("**", i + 2)
                if (end > i + 2) {
                    builder.withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        appendInlineMarkdown(this, input.substring(i + 2, end), accentColor, mutedColor)
                    }
                    i = end + 2
                } else {
                    // Drop unclosed ** silently so raw formatting syntax never appears ugly in chat
                    i += 2
                }
            }

            // __bold__ (only on word boundaries)
            input.startsWith("__", i) && (i == 0 || !input[i - 1].isLetterOrDigit()) -> {
                val end = input.indexOf("__", i + 2)
                if (end > i + 2) {
                    builder.withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        appendInlineMarkdown(this, input.substring(i + 2, end), accentColor, mutedColor)
                    }
                    i = end + 2
                } else {
                    builder.append("__")
                    i += 2
                }
            }

            // ~~strikethrough~~
            input.startsWith("~~", i) -> {
                val end = input.indexOf("~~", i + 2)
                if (end > i + 2) {
                    builder.withStyle(
                        SpanStyle(
                            textDecoration = TextDecoration.LineThrough,
                            color = mutedColor,
                        ),
                    ) {
                        appendInlineMarkdown(this, input.substring(i + 2, end), accentColor, mutedColor)
                    }
                    i = end + 2
                } else {
                    i += 2
                }
            }

            // <u>underline</u>
            input.startsWith("<u>", i, ignoreCase = true) -> {
                val end = input.indexOf("</u>", i + 3, ignoreCase = true)
                if (end > i + 3) {
                    builder.withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                        appendInlineMarkdown(this, input.substring(i + 3, end), accentColor, mutedColor)
                    }
                    i = end + 4
                } else {
                    i += 3
                }
            }

            // [[WikiLink]] — clean accent link style, zero ugly rectangular background box
            input.startsWith("[[", i) -> {
                val end = input.indexOf("]]", i + 2)
                if (end > i + 2) {
                    builder.withStyle(
                        SpanStyle(
                            color = accentColor,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline,
                        ),
                    ) {
                        append(input.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    builder.append(input[i])
                    i++
                }
            }

            // Markdown link [label](url) -> render clickable styled link opening in-app browser
            input[i] == '[' -> {
                val closeBracket = input.indexOf(']', i + 1)
                if (closeBracket > i + 1 && closeBracket + 1 < n && input[closeBracket + 1] == '(') {
                    val closeParen = input.indexOf(')', closeBracket + 2)
                    if (closeParen > closeBracket + 2) {
                        val label = input.substring(i + 1, closeBracket)
                        val url = input.substring(closeBracket + 2, closeParen).trim()
                        val linkStyle = SpanStyle(
                            color = accentColor,
                            fontWeight = FontWeight.Medium,
                            textDecoration = TextDecoration.Underline,
                        )
                        if (onOpenUrl != null && (url.startsWith("https://", true) || url.startsWith("http://", true))) {
                            builder.withLink(
                                LinkAnnotation.Clickable(
                                    tag = url,
                                    styles = TextLinkStyles(style = linkStyle),
                                    linkInteractionListener = { onOpenUrl(url) },
                                ),
                            ) {
                                append(label)
                            }
                        } else {
                            builder.withStyle(linkStyle) {
                                append(label)
                            }
                        }
                        i = closeParen + 1
                    } else {
                        builder.append(input[i])
                        i++
                    }
                } else {
                    builder.append(input[i])
                    i++
                }
            }

            // Bare http:// or https:// URL -> clickable in-app browser link
            input.startsWith("https://", i) || input.startsWith("http://", i) -> {
                var end = i + 7
                while (end < n && !input[end].isWhitespace() && input[end] !in charArrayOf(')', ']', '>', '"', '\'')) {
                    end++
                }
                val url = input.substring(i, end).trimEnd('.', ',', ';')
                val linkStyle = SpanStyle(
                    color = accentColor,
                    fontWeight = FontWeight.Medium,
                    textDecoration = TextDecoration.Underline,
                )
                if (onOpenUrl != null) {
                    builder.withLink(
                        LinkAnnotation.Clickable(
                            tag = url,
                            styles = TextLinkStyles(style = linkStyle),
                            linkInteractionListener = { onOpenUrl(url) },
                        ),
                    ) {
                        append(url)
                    }
                } else {
                    builder.withStyle(linkStyle) {
                        append(url)
                    }
                }
                i += url.length
            }

            // `inline code` — clean monospace accent style with NO ugly background highlight box
            input[i] == '`' -> {
                val end = input.indexOf('`', i + 1)
                if (end > i + 1) {
                    val codeContent = input.substring(i + 1, end)
                    builder.withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 0.92.em,
                            color = accentColor,
                            fontWeight = FontWeight.Medium,
                        ),
                    ) {
                        append(codeContent)
                    }
                    i = end + 1
                } else {
                    i++
                }
            }

            // *italic*
            input[i] == '*' && i + 1 < n && !input[i + 1].isWhitespace() -> {
                val end = findClosingSingleMarker(input, i + 1, '*')
                if (end > i + 1) {
                    builder.withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        appendInlineMarkdown(this, input.substring(i + 1, end), accentColor, mutedColor)
                    }
                    i = end + 1
                } else {
                    builder.append(input[i])
                    i++
                }
            }

            // _italic_ (only on word boundaries so snake_case terms are untouched)
            input[i] == '_' &&
                (i == 0 || !input[i - 1].isLetterOrDigit()) &&
                i + 1 < n &&
                !input[i + 1].isWhitespace() -> {
                val end = findClosingSingleMarker(input, i + 1, '_')
                if (end > i + 1 && (end + 1 >= n || !input[end + 1].isLetterOrDigit())) {
                    builder.withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        appendInlineMarkdown(this, input.substring(i + 1, end), accentColor, mutedColor)
                    }
                    i = end + 1
                } else {
                    builder.append(input[i])
                    i++
                }
            }

            // vedic:scripture:ref URN — clean inline accent reference, NO blocky background box
            input.startsWith("vedic:", i) -> {
                var end = i + 6
                while (end < n && !input[end].isWhitespace() && input[end] !in charArrayOf(',', ')', ']', ';', '"', '\'')) {
                    end++
                }
                val rawUrn = input.substring(i, end).trimEnd('.')
                builder.withStyle(
                    SpanStyle(
                        color = accentColor,
                        fontWeight = FontWeight.SemiBold,
                    ),
                ) {
                    append(formatCompactUrnLabel(rawUrn))
                }
                i = i + rawUrn.length
            }

            // #tag highlight (when at start or preceded by whitespace)
            input[i] == '#' && (i == 0 || input[i - 1].isWhitespace()) && i + 1 < n && input[i + 1].isLetterOrDigit() -> {
                var end = i + 1
                while (end < n && (input[end].isLetterOrDigit() || input[end] == '_' || input[end] == '-')) {
                    end++
                }
                builder.withStyle(
                    SpanStyle(
                        color = accentColor,
                        fontWeight = FontWeight.Medium,
                    ),
                ) {
                    append(input.substring(i, end))
                }
                i = end
            }

            else -> {
                builder.append(input[i])
                i++
            }
        }
    }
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
