package com.vedic.app.core.network.update

/**
 * Immutable metadata for an available Vedic release published on GitHub Releases.
 */
data class VedicAppRelease(
    val versionName: String,
    val tagName: String,
    val releaseTitle: String,
    val releasePageUrl: String,
    val downloadUrl: String,
    val apkFileName: String?,
    val apkSizeBytes: Long,
    val publishedAt: String,
    val releaseNotesMarkdown: String,
    val isPreRelease: Boolean,
)

/**
 * Result of checking GitHub Releases against the currently installed version.
 */
sealed interface VedicUpdateCheckResult {
    data class UpdateAvailable(
        val release: VedicAppRelease,
        val checkedAtEpochMs: Long,
    ) : VedicUpdateCheckResult

    data class UpToDate(
        val currentVersion: String,
        val latestKnownVersion: String? = null,
        val checkedAtEpochMs: Long,
    ) : VedicUpdateCheckResult

    data class Error(
        val message: String,
        val checkedAtEpochMs: Long,
    ) : VedicUpdateCheckResult
}

data class ReleaseNotes(
    val intro: List<NoteText>,
    val sections: List<NoteSection>,
)

data class NoteSection(
    val title: String,
    val items: List<NoteText>,
)

data class NoteText(
    val spans: List<NoteSpan>,
)

sealed interface NoteSpan {
    data class Plain(val text: String) : NoteSpan
    data class Strong(val text: String) : NoteSpan
    data class Link(val text: String, val url: String) : NoteSpan
}

private val HEADING_PATTERN = Regex("^(#{1,6})\\s+")
private val BULLET_PATTERN = Regex("^([-*•]|\\d+\\.)\\s+")
private val RULE_PATTERN = Regex("^([-*_])\\1{2,}$")
private val INLINE_PATTERN = Regex(
    """\*\*([^*]+)\*\*|\[([^]]+)]\((https://[^)\s]+)\)|(?<![A-Za-z0-9_])#(\d+)|(?<![A-Za-z0-9_])@([A-Za-z0-9](?:[A-Za-z0-9-]{0,38}))|(https://[^\s)<>]+)""",
)
private const val GITHUB_ROOT_URL = "https://github.com"

/**
 * Parses GitHub Release Markdown into categorized JM-Tube-style sections (`New`, `Improved`, `Fixed`)
 * with rich inline spans (`**bold**`, `[label](https://...)`, `#issue`, `@user`, and bare HTTPS links).
 * All links are filtered through [VedicUpdateUrlPolicy.isSafeReleaseNoteLink].
 */
fun parseReleaseNotes(markdown: String): ReleaseNotes {
    if (markdown.isBlank()) return ReleaseNotes(intro = emptyList(), sections = emptyList())

    val intro = mutableListOf<NoteText>()
    val newItems = mutableListOf<NoteText>()
    val improvedItems = mutableListOf<NoteText>()
    val fixedItems = mutableListOf<NoteText>()

    var currentTitle: String? = null
    var currentItems = mutableListOf<NoteText>()

    fun flushSection() {
        if (currentItems.isEmpty()) return
        val lowerTitle = currentTitle?.lowercase().orEmpty()
        val sectionCategory = when {
            lowerTitle.contains("fix") ||
                lowerTitle.contains("bug") ||
                lowerTitle.contains("repair") ||
                lowerTitle.contains("issue") -> "Fixed"
            lowerTitle.contains("modify") ||
                lowerTitle.contains("modified") ||
                lowerTitle.contains("improve") ||
                lowerTitle.contains("changed") ||
                lowerTitle.contains("change") ||
                lowerTitle.contains("refine") ||
                lowerTitle.contains("ui") ||
                lowerTitle.contains("design") ||
                lowerTitle.contains("update") ||
                lowerTitle.contains("perf") ||
                lowerTitle.contains("optimi") -> "Improved"
            else -> "New"
        }

        currentItems.forEach { item ->
            val plain = item.plainText().trim().lowercase()
            when {
                plain.startsWith("[fix") || plain.startsWith("fix:") || plain.startsWith("fixed:") || plain.startsWith("bug:") ->
                    fixedItems += item
                plain.startsWith("[modify") || plain.startsWith("modify:") || plain.startsWith("modified:") ||
                    plain.startsWith("[improve") || plain.startsWith("improve:") || plain.startsWith("improved:") ->
                    improvedItems += item
                plain.startsWith("[new") || plain.startsWith("new:") || plain.startsWith("feature:") ||
                    plain.startsWith("add:") || plain.startsWith("added:") ->
                    newItems += item
                sectionCategory == "Fixed" -> {
                    if (plain.contains("optimi") || plain.contains("perf") || plain.contains("speed") || plain.contains("memory")) {
                        improvedItems += item
                    } else {
                        fixedItems += item
                    }
                }
                sectionCategory == "Improved" -> {
                    if (plain.contains("fix") || plain.contains("bug") || plain.contains("crash") || plain.contains("resolved")) {
                        fixedItems += item
                    } else {
                        improvedItems += item
                    }
                }
                else -> newItems += item
            }
        }
        currentItems = mutableListOf()
    }

    markdown.replace("\r\n", "\n").lineSequence().map { it.trim() }.forEach { line ->
        val heading = HEADING_PATTERN.find(line)
        when {
            line.isEmpty() || RULE_PATTERN.matches(line) -> Unit
            line.lowercase().startsWith("release date:") -> Unit
            heading != null && heading.groupValues[1].length == 1 -> Unit
            heading != null -> {
                flushSection()
                currentTitle = parseInlineNoteText(line.removeRange(heading.range)).plainText().trim()
            }
            BULLET_PATTERN.containsMatchIn(line) -> {
                val itemText = line.replaceFirst(BULLET_PATTERN, "").trim()
                if (itemText.isNotBlank()) {
                    currentItems += parseInlineNoteText(itemText)
                }
            }
            currentTitle == null && intro.size < 3 -> {
                intro += parseInlineNoteText(line)
            }
        }
    }
    flushSection()

    val sections = buildList {
        if (newItems.isNotEmpty()) add(NoteSection("New", newItems))
        if (improvedItems.isNotEmpty()) add(NoteSection("Improved", improvedItems))
        if (fixedItems.isNotEmpty()) add(NoteSection("Fixed", fixedItems))
    }

    return ReleaseNotes(intro = intro, sections = sections)
}

internal fun parseInlineNoteText(text: String): NoteText {
    val spans = mutableListOf<NoteSpan>()
    var cursor = 0
    INLINE_PATTERN.findAll(text).forEach { match ->
        if (match.range.first > cursor) {
            spans += NoteSpan.Plain(text.substring(cursor, match.range.first))
        }
        val (bold, label, url, issue, user, bare) = match.destructured
        spans += when {
            bold.isNotEmpty() -> NoteSpan.Strong(bold)
            label.isNotEmpty() -> {
                if (VedicUpdateUrlPolicy.isSafeReleaseNoteLink(url)) {
                    NoteSpan.Link(label, url)
                } else {
                    NoteSpan.Plain(label)
                }
            }
            issue.isNotEmpty() -> NoteSpan.Link("#$issue", "${VedicUpdateUrlPolicy.REPO_URL}/issues/$issue")
            user.isNotEmpty() -> NoteSpan.Link("@$user", "$GITHUB_ROOT_URL/$user")
            bare.isNotEmpty() -> {
                val trimmed = bare.trimEnd('.', ',', ';', ':')
                if (VedicUpdateUrlPolicy.isSafeReleaseNoteLink(trimmed)) {
                    NoteSpan.Link(trimmed, trimmed)
                } else {
                    NoteSpan.Plain(bare)
                }
            }
            else -> NoteSpan.Plain(match.value)
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) {
        spans += NoteSpan.Plain(text.substring(cursor))
    }
    return NoteText(spans)
}

fun NoteText.plainText(): String = spans.joinToString("") { span ->
    when (span) {
        is NoteSpan.Plain -> span.text
        is NoteSpan.Strong -> span.text
        is NoteSpan.Link -> span.text
    }
}
