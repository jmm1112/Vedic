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
    val fdroidApk: VedicUpdateApk? = null,
)

data class VedicUpdateApk(
    val releaseTag: String,
    val url: String,
    val sizeBytes: Long,
    val sha256: String?,
) {
    companion object {
        const val FILE_NAME = "vedic-fdroid-release.apk"
    }
}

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
    val currentItems = mutableListOf<NoteText>()

    fun flushSection() {
        if (currentItems.isEmpty()) return
        val category = classifySectionTitle(currentTitle)
        currentItems.forEach { item ->
            classifyReleaseNoteBullet(item, category, newItems, improvedItems, fixedItems)
        }
        currentItems.clear()
    }

    markdown.replace("\r\n", "\n").lineSequence().map { it.trim() }.forEach { line ->
        val heading = HEADING_PATTERN.find(line)
        when {
            line.isEmpty() || RULE_PATTERN.matches(line) || line.lowercase().startsWith("release date:") -> Unit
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

private val FIXED_SECTION_KEYWORDS = listOf("fix", "bug", "repair", "issue")
private val IMPROVED_SECTION_KEYWORDS = listOf(
    "modify", "modified", "improve", "changed", "change",
    "refine", "ui", "design", "update", "perf", "optimi",
)
private val PERF_KEYWORDS = listOf("optimi", "perf", "speed", "memory")
private val BUG_KEYWORDS = listOf("fix", "bug", "crash", "resolved")
private val FIXED_BULLET_PREFIXES = listOf("[fix", "fix:", "fixed:", "bug:")
private val IMPROVED_BULLET_PREFIXES = listOf(
    "[modify", "modify:", "modified:", "[improve", "improve:", "improved:",
)
private val NEW_BULLET_PREFIXES = listOf("[new", "new:", "feature:", "add:", "added:")

private fun classifySectionTitle(title: String?): String {
    val lower = title?.lowercase().orEmpty()
    return when {
        FIXED_SECTION_KEYWORDS.any { lower.contains(it) } -> "Fixed"
        IMPROVED_SECTION_KEYWORDS.any { lower.contains(it) } -> "Improved"
        else -> "New"
    }
}

private fun classifyReleaseNoteBullet(
    item: NoteText,
    sectionCategory: String,
    newItems: MutableList<NoteText>,
    improvedItems: MutableList<NoteText>,
    fixedItems: MutableList<NoteText>,
) {
    val plain = item.plainText().trim().lowercase()
    when {
        FIXED_BULLET_PREFIXES.any { plain.startsWith(it) } -> fixedItems += item
        IMPROVED_BULLET_PREFIXES.any { plain.startsWith(it) } -> improvedItems += item
        NEW_BULLET_PREFIXES.any { plain.startsWith(it) } -> newItems += item
        sectionCategory == "Fixed" -> {
            if (PERF_KEYWORDS.any { plain.contains(it) }) improvedItems += item else fixedItems += item
        }
        sectionCategory == "Improved" -> {
            if (BUG_KEYWORDS.any { plain.contains(it) }) fixedItems += item else improvedItems += item
        }
        else -> newItems += item
    }
}

internal fun parseInlineNoteText(text: String): NoteText {
    val spans = mutableListOf<NoteSpan>()
    var cursor = 0
    INLINE_PATTERN.findAll(text).forEach { match ->
        if (match.range.first > cursor) {
            spans += NoteSpan.Plain(text.substring(cursor, match.range.first))
        }
        val bold = match.groupValues[1]
        val label = match.groupValues[2]
        val url = match.groupValues[3]
        val issue = match.groupValues[4]
        val user = match.groupValues[5]
        val bare = match.groupValues[6]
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
