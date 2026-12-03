package com.vedic.app.data.scripture

/**
 * Parses semicolon-delimited word-by-word gloss strings (preserving hyphenated Sanskrit
 * compounds like `dharma-kṣhetre—the land of dharma`) into structured study chips.
 */
object WordMeaningParser {

    fun parse(rawWordMeanings: String?): List<WordMeaningToken> {
        if (rawWordMeanings.isNullOrBlank()) return emptyList()
        return rawWordMeanings
            .split(';')
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .mapIndexedNotNull { idx, segment ->
                val separatorIndex = when {
                    segment.indexOf('\u2014') >= 0 -> segment.indexOf('\u2014') to 1
                    segment.indexOf('\u2013') >= 0 -> segment.indexOf('\u2013') to 1
                    segment.indexOf(" - ") >= 0 -> segment.indexOf(" - ") to 3
                    segment.indexOf(':') >= 0 -> segment.indexOf(':') to 1
                    else -> null
                } ?: return@mapIndexedNotNull null

                val (idxPos, sepLen) = separatorIndex
                val term = segment.substring(0, idxPos).trim()
                val meaning = segment.substring(idxPos + sepLen).trim()
                if (term.isEmpty() || meaning.isEmpty()) {
                    null
                } else {
                    WordMeaningToken(
                        index = idx,
                        sanskritTerm = term,
                        meaning = meaning,
                    )
                }
            }
            .toList()
    }
}
