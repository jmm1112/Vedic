package com.vedic.app.data.scripture

import com.vedic.app.core.localisation.IndicTransliterator
import com.vedic.app.core.model.ScriptOption

enum class WordMeaningSource {
    BUNDLED,
    AI_CACHED,
    OFFLINE_LEXICON,
    NONE,
}

/**
 * Deterministic, zero-fabrication offline word-by-word glossary extractor for scriptures
 * that do not ship bundled `wordMeaningsRaw` entries.
 *
 * Strategy:
 * 1. Cleans verse punctuation, dandas, verse numerals, Vedic svara marks, and wiki markup.
 * 2. Maps Odia script (`U+0B00..U+0B7F`) to Devanagari when needed so Odia scriptures
 *    (such as Odia Bhagabata) share the verified classical Sanskrit/Indic lexicon.
 * 3. Resolves exact dictionary matches, Sanskrit/Awadhi/Odia inflectional stems, and
 *    multi-stem Sanskrit compounds (samasas / sandhi joins) strictly from a curated lexicon
 *    of authentic classical meanings—never fabricating definitions.
 * 4. For English-only texts (e.g. Griffith Samaveda), extracts key Vedic/Sanskrit terms.
 */
object OfflineWordMeaningResolver {

    private const val MAX_TOKENS_PER_PASSAGE = 18

    private val VEDIC_ACCENTS_REGEX = Regex("[\u0951\u0952\u1CD0-\u1CFF\u200C\u200D]")
    private val PUNCTUATION_SPLIT_REGEX = Regex("[\\s।॥|/,;:()\\[\\]{}\"“”'‘’—–\\-!?।.]+")
    private val LEADING_TRAILING_NOISE = Regex("^[०-९୦-୯0-9।॥.,;:()\\[\\]{}\"'`~^*#<>]+|[०-९୦-୯0-9।॥.,;:()\\[\\]{}\"'`~^*#<>]+$")
    private val PURE_DIGITS_REGEX = Regex("^[०-९୦-୯0-9\\-.:/]+$")

    fun extractForPassage(
        passage: PassageStudyModel,
        scripture: ScriptureDetailModel? = null,
        targetLanguageCode: String = "en",
    ): List<WordMeaningToken> {
        val isHindi = targetLanguageCode.equals("hi", ignoreCase = true)
        if (!isHindi && passage.wordTokens.isNotEmpty()) return passage.wordTokens
        if (isHindi) {
            val hindiTokens = extractFromText(
                originalText = passage.originalText,
                scriptCode = scripture?.primaryScriptCode ?: passage.displayScriptCode,
                targetLanguageCode = "hi",
            )
            if (hindiTokens.isNotEmpty()) return hindiTokens
            if (passage.wordTokens.isNotEmpty()) return passage.wordTokens
        }
        return extractFromText(
            originalText = passage.originalText,
            scriptCode = scripture?.primaryScriptCode ?: passage.displayScriptCode,
            targetLanguageCode = targetLanguageCode,
        )
    }

    fun extractFromText(
        originalText: String,
        scriptCode: String = "Deva",
        targetLanguageCode: String = "en",
    ): List<WordMeaningToken> {
        if (originalText.isBlank()) return emptyList()
        val isHindi = targetLanguageCode.equals("hi", ignoreCase = true)

        val cleanedLines = originalText
            .lineSequence()
            .map { it.trim() }
            .filter { line ->
                line.isNotBlank() &&
                    !line.startsWith("thumb|", ignoreCase = true) &&
                    !line.startsWith("File:", ignoreCase = true) &&
                    !line.startsWith("Image:", ignoreCase = true) &&
                    !line.startsWith("Heading", ignoreCase = true)
            }
            .joinToString(" ")

        if (cleanedLines.isBlank()) return emptyList()

        val hasOdia = cleanedLines.any { it in '\u0B05'..'\u0B39' }
        val hasDevanagari = cleanedLines.any { it in '\u0904'..'\u0950' }

        return when {
            hasOdia && !hasDevanagari -> extractIndicTokens(cleanedLines, isOdia = true, isHindi = isHindi)
            hasDevanagari -> extractIndicTokens(cleanedLines, isOdia = false, isHindi = isHindi)
            scriptCode.equals("Orya", ignoreCase = true) -> extractIndicTokens(cleanedLines, isOdia = true, isHindi = isHindi)
            else -> extractEnglishVedicTokens(cleanedLines, isHindi = isHindi)
        }
    }

    private fun extractIndicTokens(
        text: String,
        isOdia: Boolean,
        isHindi: Boolean,
    ): List<WordMeaningToken> {
        val rawWords = text
            .split(PUNCTUATION_SPLIT_REGEX)
            .asSequence()
            .map { it.replace(LEADING_TRAILING_NOISE, "").trim() }
            .filter { it.isNotEmpty() && !PURE_DIGITS_REGEX.matches(it) }

        val seenKeys = LinkedHashSet<String>()
        val results = mutableListOf<WordMeaningToken>()

        for (rawWord in rawWords) {
            if (results.size >= MAX_TOKENS_PER_PASSAGE) break

            val cleanDisplayOriginal = rawWord.replace(VEDIC_ACCENTS_REGEX, "")
            val devaWord = if (isOdia) {
                odiaToDevanagari(cleanDisplayOriginal)
            } else {
                cleanDisplayOriginal
            }
            val normalizedKey = normalizeDeva(devaWord)
            if (normalizedKey.isEmpty() || !seenKeys.add(normalizedKey)) continue

            val meaning = lookupDevanagariWord(
                word = devaWord,
                allowBaVaFallback = isOdia,
                isHindi = isHindi,
            ) ?: continue
            val iast = IndicTransliterator.transliterateFromDevanagari(devaWord, ScriptOption.IAST)
                .trim()
                .ifBlank { cleanDisplayOriginal }

            val termLabel = if (isOdia || isHindi) {
                "$cleanDisplayOriginal ($iast)"
            } else {
                iast
            }

            results += WordMeaningToken(
                index = results.size,
                sanskritTerm = termLabel,
                meaning = meaning,
            )
        }
        return results
    }

    private fun extractEnglishVedicTokens(
        text: String,
        isHindi: Boolean,
    ): List<WordMeaningToken> {
        val words = text
            .split(Regex("[^A-Za-zĀāĪīŪūṚṛṜṝḶḷṂṃḤḥṄṅÑñṬṭḌḍṆṇŚśṢṣ'-]+"))
            .asSequence()
            .map { it.trim('\'', '-') }
            .filter { it.length >= 3 }

        val seen = LinkedHashSet<String>()
        val results = mutableListOf<WordMeaningToken>()
        val lex = if (isHindi) ENGLISH_VEDIC_LEXICON_HI else ENGLISH_VEDIC_LEXICON

        for (word in words) {
            if (results.size >= MAX_TOKENS_PER_PASSAGE) break
            val lower = word.lowercase()
            val base = lower.removeSuffix("'s").removeSuffix("s")
            val meaning = lex[lower] ?: lex[base] ?: continue
            val dedupKey = lex[lower]?.let { lower } ?: base
            if (!seen.add(dedupKey)) continue
            results += WordMeaningToken(
                index = results.size,
                sanskritTerm = word,
                meaning = meaning,
            )
        }
        return results
    }

    internal fun lookupDevanagariWord(
        word: String,
        allowBaVaFallback: Boolean = false,
        isHindi: Boolean = false,
    ): String? {
        val normalized = normalizeDeva(word)
        if (normalized.isEmpty()) return null

        lookupNormalizedDeva(normalized, isHindi)?.let { return it }

        // In Odia (and eastern Indic scripts), Sanskrit 'व' (va) is written as 'ब' (ba).
        if (allowBaVaFallback && 'ब' in normalized) {
            val vaVariant = normalized.replace('ब', 'व')
            lookupNormalizedDeva(vaVariant, isHindi)?.let { return it }
        }
        return null
    }

    private fun lookupNormalizedDeva(normalized: String, isHindi: Boolean): String? {
        // 1. Direct exact dictionary lookup
        exactMeaning(normalized, isHindi)?.let { return it }

        // 2. Avagraha split (e.g. प्रणतोऽस्म्यहम् -> प्रणतः + अस्मि + अहम्, कथ्यतेऽष्टमः -> कथ्यते + अष्टमः)
        if ('ऽ' in normalized) {
            val parts = normalized.split('ऽ').filter { it.isNotBlank() }
            if (parts.size >= 2) {
                val resolved = parts.mapIndexedNotNull { idx, part ->
                    val candidate = if (idx > 0) "अ$part" else part
                    lookupSingleStem(candidate, isHindi) ?: lookupSingleStem(part, isHindi) ?: decomposeCompound(candidate, isHindi)
                }
                if (resolved.isNotEmpty()) {
                    return resolved.distinct().joinToString(" + ")
                }
            }
        }

        // 3. Inflected stem lookup
        lookupSingleStem(normalized, isHindi)?.let { return it }

        // 4. Compound (samasa / sandhi) decomposition
        if (normalized.length >= 4) {
            decomposeCompound(normalized, isHindi)?.let { return it }
        }

        return null
    }

    private fun exactMeaning(key: String, isHindi: Boolean): String? =
        if (isHindi) DEVA_LEXICON_HI[key] ?: EXACT_LEXICON[key] else EXACT_LEXICON[key]

    private fun stemMeaning(key: String, isHindi: Boolean): String? =
        if (isHindi) DEVA_LEXICON_HI[key] ?: STEM_LEXICON[key] else STEM_LEXICON[key]

    private fun lookupSingleStem(word: String, isHindi: Boolean): String? {
        exactMeaning(word, isHindi)?.let { return it }

        // Handle anusvara / final nasal / visarga normalization
        val strippedEnding = word
            .removeSuffix("ः")
            .removeSuffix("ं")
            .removeSuffix("म्")
            .removeSuffix("न्")
            .removeSuffix("त्")
            .removeSuffix("द्")
        if (strippedEnding.length >= 2) {
            exactMeaning(strippedEnding, isHindi)?.let { return it }
            stemMeaning(strippedEnding, isHindi)?.let { return it }
        }
        stemMeaning(word, isHindi)?.let { return it }

        // Common Sanskrit, Awadhi, and Odia inflectional suffixes
        for (suffix in INFLECTION_SUFFIXES) {
            if (word.length > suffix.length + 1 && word.endsWith(suffix)) {
                val stem = word.dropLast(suffix.length)
                exactMeaning(stem, isHindi)?.let { return it }
                stemMeaning(stem, isHindi)?.let { return it }
                // Try restoring final vowel 'आ' or 'इ' or 'ई' for feminine/i-stem nouns
                if (stem.length >= 2) {
                    stemMeaning("${stem}ा", isHindi)?.let { return it }
                    stemMeaning("${stem}ि", isHindi)?.let { return it }
                    stemMeaning("${stem}ी", isHindi)?.let { return it }
                    stemMeaning("${stem}ु", isHindi)?.let { return it }
                }
            }
        }
        return null
    }

    /**
     * Greedily decomposes Sanskrit compounds (samasas / sandhi forms) into verified
     * dictionary stems in left-to-right order, restoring savarna-dirgha and guna
     * sandhi vowels (`ा` -> `अ/आ`, `ो` -> `उ/ऊ`, `े`/`ी` -> `इ/ई`).
     */
    private fun decomposeCompound(word: String, isHindi: Boolean): String? {
        val parts = mutableListOf<Pair<String, String>>()
        var pos = 0
        var matchedChars = 0
        var pendingPrefixes: List<String> = listOf("")
        val n = word.length

        while (pos < n && parts.size < 4) {
            var bestMatchLen = 0
            var bestStem = ""
            var bestMeaning = ""
            var matchedTrailingVowel: Char? = null

            val maxLen = minOf(n - pos, 14)
            outer@ for (prefix in pendingPrefixes) {
                for (len in maxLen downTo 2) {
                    val rawSub = word.substring(pos, pos + len)
                    val candidate = if (prefix.isEmpty()) rawSub else prefix + rawSub
                    val hit = matchCompoundSegment(candidate, isHindi)
                    if (hit != null) {
                        bestMatchLen = len
                        bestStem = hit.first
                        bestMeaning = hit.second
                        matchedTrailingVowel = rawSub.lastOrNull()
                        break@outer
                    }
                }
            }

            if (bestMatchLen > 0) {
                if (parts.none { it.second == bestMeaning }) {
                    parts += bestStem to bestMeaning
                }
                matchedChars += bestMatchLen
                pos += bestMatchLen
                val boundaryChar = if (matchedTrailingVowel in setOf('ा', 'ो', 'े', 'ी')) {
                    matchedTrailingVowel
                } else if (pos < n && word[pos] in setOf('ा', 'ो', 'े', 'ी')) {
                    val ch = word[pos]
                    pos++
                    matchedChars++
                    ch
                } else {
                    null
                }
                pendingPrefixes = when (boundaryChar) {
                    'ा' -> listOf("", "अ", "आ")
                    'ो' -> listOf("", "उ", "ऊ")
                    'े', 'ी' -> listOf("", "इ", "ई")
                    else -> listOf("")
                }
                while (pos < n && word[pos] in CONSONANT_SANDHI_CONNECTORS) {
                    pos++
                }
            } else {
                pendingPrefixes = listOf("")
                pos++
            }
        }

        if (parts.isEmpty()) return null
        val coverage = matchedChars.toFloat() / n.toFloat()
        if (parts.size == 1 && coverage < 0.50f) return null
        if (parts.size >= 2 && coverage < 0.42f) return null

        return if (parts.size == 1) {
            parts.first().second
        } else {
            parts.joinToString(" + ") { (stem, meaning) ->
                val shortMeaning = meaning.substringBefore(';').substringBefore(',').trim()
                if (isHindi) {
                    if (shortMeaning.startsWith(stem)) shortMeaning else "$shortMeaning ($stem)"
                } else {
                    val stemIast = IndicTransliterator.transliterateFromDevanagari(stem, ScriptOption.IAST)
                    "$shortMeaning ($stemIast)"
                }
            }
        }
    }

    private fun matchCompoundSegment(sub: String, isHindi: Boolean): Pair<String, String>? {
        stemMeaning(sub, isHindi)?.let { return sub to it }
        exactMeaning(sub, isHindi)?.let { return sub to it }

        if (sub.length >= 3) {
            val last = sub.last()
            val base = sub.dropLast(1)
            when (last) {
                'ा', 'ो', 'े', 'ी' -> {
                    stemMeaning(base, isHindi)?.let { return base to it }
                    exactMeaning(base, isHindi)?.let { return base to it }
                }
            }
        }
        return null
    }

    private fun normalizeDeva(input: String): String = input
        .replace(VEDIC_ACCENTS_REGEX, "")
        .replace("ळ", "ल")
        .replace("ँ", "ं")
        .trim()

    /**
     * Converts Odia Unicode block (`U+0B00..U+0B7F`) characters to their Devanagari
     * equivalents (`U+0900..U+097F`) for shared classical Sanskrit/Indic lexicon lookup.
     */
    internal fun odiaToDevanagari(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when (ch) {
                in '\u0B01'..'\u0B03',
                in '\u0B05'..'\u0B0C',
                in '\u0B0F'..'\u0B10',
                in '\u0B13'..'\u0B28',
                in '\u0B2A'..'\u0B30',
                in '\u0B32'..'\u0B33',
                in '\u0B35'..'\u0B39',
                in '\u0B3C'..'\u0B44',
                in '\u0B47'..'\u0B48',
                in '\u0B4B'..'\u0B4D',
                -> sb.append((ch.code - 0x0200).toChar())
                '\u0B5F' -> sb.append('य') // Odia YYA -> Devanagari YA
                '\u0B5C' -> sb.append('ड') // Odia RRA
                '\u0B5D' -> sb.append('ढ') // Odia RHA
                '\u0B71' -> sb.append('व') // Odia WA -> Devanagari VA
                '\u0B57' -> Unit // Odia AU length mark (handled via O/AU)
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

}
