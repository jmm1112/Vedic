package com.vedic.app.data.scripture

import com.vedic.app.core.common.IndicUnicodeNormalizer

/**
 * Normalizes user search queries into safe SQLite FTS4 MATCH expressions
 * and recognizes canonical verse references (`2.47`, `BG 2:47`, `vedic:bg:2.47`).
 */
object FtsQueryBuilder {

    private val verseRefRegex = Regex("^(?:vedic:bg:|bg\\s*)?(\\d{1,2})[.:](\\d{1,2})$", RegexOption.IGNORE_CASE)
    private val chapterRefRegex = Regex("^(?:ch(?:apter)?\\s*)?(\\d{1,2})$", RegexOption.IGNORE_CASE)
    private val safeTokenSplitRegex = Regex("\\s+")

    fun extractCanonicalVerseRef(rawQuery: String): String? {
        val match = verseRefRegex.matchEntire(rawQuery.trim()) ?: return null
        val ch = match.groupValues[1].toIntOrNull() ?: return null
        val verse = match.groupValues[2].toIntOrNull() ?: return null
        if (ch !in 1..18 || verse !in 1..78) return null
        return "$ch.$verse"
    }

    fun extractChapterNumber(rawQuery: String): Int? {
        val match = chapterRefRegex.matchEntire(rawQuery.trim()) ?: return null
        val ch = match.groupValues[1].toIntOrNull() ?: return null
        return ch.takeIf { it in 1..18 }
    }

    /**
     * Produces a safe FTS4 prefix query (e.g. `karmany* phalesu*`) free of FTS syntax operators
     * that could otherwise throw SQLiteException on stray punctuation.
     */
    fun toSafeFtsPrefixQuery(rawQuery: String): String? {
        val normalized = IndicUnicodeNormalizer.normalizeForSearch(rawQuery)
        if (normalized.isEmpty()) return null
        val tokens = normalized
            .split(safeTokenSplitRegex)
            .map { token -> token.replace("\"", "").replace("*", "").trim() }
            .filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return null
        return tokens.joinToString(separator = " ") { token ->
            if (token.length >= 2) "$token*" else token
        }
    }
}
