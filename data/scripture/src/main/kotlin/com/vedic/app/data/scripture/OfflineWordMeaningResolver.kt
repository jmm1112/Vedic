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
    ): List<WordMeaningToken> {
        if (passage.wordTokens.isNotEmpty()) return passage.wordTokens
        return extractFromText(
            originalText = passage.originalText,
            scriptCode = scripture?.primaryScriptCode ?: passage.displayScriptCode,
        )
    }

    fun extractFromText(
        originalText: String,
        scriptCode: String = "Deva",
    ): List<WordMeaningToken> {
        if (originalText.isBlank()) return emptyList()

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
            hasOdia && !hasDevanagari -> extractIndicTokens(cleanedLines, isOdia = true)
            hasDevanagari -> extractIndicTokens(cleanedLines, isOdia = false)
            scriptCode.equals("Orya", ignoreCase = true) -> extractIndicTokens(cleanedLines, isOdia = true)
            else -> extractEnglishVedicTokens(cleanedLines)
        }
    }

    private fun extractIndicTokens(
        text: String,
        isOdia: Boolean,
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

            val meaning = lookupDevanagariWord(devaWord, allowBaVaFallback = isOdia) ?: continue
            val iast = IndicTransliterator.transliterateFromDevanagari(devaWord, ScriptOption.IAST)
                .trim()
                .ifBlank { cleanDisplayOriginal }

            val termLabel = if (isOdia) {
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

    private fun extractEnglishVedicTokens(text: String): List<WordMeaningToken> {
        val words = text
            .split(Regex("[^A-Za-zĀāĪīŪūṚṛṜṝḶḷṂṃḤḥṄṅÑñṬṭḌḍṆṇŚśṢṣ'-]+"))
            .asSequence()
            .map { it.trim('\'', '-') }
            .filter { it.length >= 3 }

        val seen = LinkedHashSet<String>()
        val results = mutableListOf<WordMeaningToken>()

        for (word in words) {
            if (results.size >= MAX_TOKENS_PER_PASSAGE) break
            val lower = word.lowercase()
            val base = lower.removeSuffix("'s").removeSuffix("s")
            val meaning = ENGLISH_VEDIC_LEXICON[lower] ?: ENGLISH_VEDIC_LEXICON[base] ?: continue
            val dedupKey = ENGLISH_VEDIC_LEXICON[lower]?.let { lower } ?: base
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
    ): String? {
        val normalized = normalizeDeva(word)
        if (normalized.isEmpty()) return null

        lookupNormalizedDeva(normalized)?.let { return it }

        // In Odia (and eastern Indic scripts), Sanskrit 'व' (va) is written as 'ब' (ba).
        if (allowBaVaFallback && 'ब' in normalized) {
            val vaVariant = normalized.replace('ब', 'व')
            lookupNormalizedDeva(vaVariant)?.let { return it }
        }
        return null
    }

    private fun lookupNormalizedDeva(normalized: String): String? {
        // 1. Direct exact dictionary lookup
        EXACT_LEXICON[normalized]?.let { return it }

        // 2. Avagraha split (e.g. प्रणतोऽस्म्यहम् -> प्रणतः + अस्मि + अहम्, कथ्यतेऽष्टमः -> कथ्यते + अष्टमः)
        if ('ऽ' in normalized) {
            val parts = normalized.split('ऽ').filter { it.isNotBlank() }
            if (parts.size >= 2) {
                val resolved = parts.mapIndexedNotNull { idx, part ->
                    val candidate = if (idx > 0) "अ$part" else part
                    lookupSingleStem(candidate) ?: lookupSingleStem(part) ?: decomposeCompound(candidate)
                }
                if (resolved.isNotEmpty()) {
                    return resolved.distinct().joinToString(" + ")
                }
            }
        }

        // 3. Inflected stem lookup
        lookupSingleStem(normalized)?.let { return it }

        // 4. Compound (samasa / sandhi) decomposition
        if (normalized.length >= 4) {
            decomposeCompound(normalized)?.let { return it }
        }

        return null
    }

    private fun lookupSingleStem(word: String): String? {
        EXACT_LEXICON[word]?.let { return it }

        // Handle anusvara / final nasal / visarga normalization
        val strippedEnding = word
            .removeSuffix("ः")
            .removeSuffix("ं")
            .removeSuffix("म्")
            .removeSuffix("न्")
            .removeSuffix("त्")
            .removeSuffix("द्")
        if (strippedEnding.length >= 2) {
            EXACT_LEXICON[strippedEnding]?.let { return it }
            STEM_LEXICON[strippedEnding]?.let { return it }
        }
        STEM_LEXICON[word]?.let { return it }

        // Common Sanskrit, Awadhi, and Odia inflectional suffixes
        for (suffix in INFLECTION_SUFFIXES) {
            if (word.length > suffix.length + 1 && word.endsWith(suffix)) {
                val stem = word.dropLast(suffix.length)
                EXACT_LEXICON[stem]?.let { return it }
                STEM_LEXICON[stem]?.let { return it }
                // Try restoring final vowel 'आ' or 'इ' or 'ई' for feminine/i-stem nouns
                if (stem.length >= 2) {
                    STEM_LEXICON["${stem}ा"]?.let { return it }
                    STEM_LEXICON["${stem}ि"]?.let { return it }
                    STEM_LEXICON["${stem}ी"]?.let { return it }
                    STEM_LEXICON["${stem}ु"]?.let { return it }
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
    private fun decomposeCompound(word: String): String? {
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
                    val hit = matchCompoundSegment(candidate)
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
                val stemIast = IndicTransliterator.transliterateFromDevanagari(stem, ScriptOption.IAST)
                "$shortMeaning ($stemIast)"
            }
        }
    }

    private fun matchCompoundSegment(sub: String): Pair<String, String>? {
        STEM_LEXICON[sub]?.let { return sub to it }
        EXACT_LEXICON[sub]?.let { return sub to it }

        if (sub.length >= 3) {
            val last = sub.last()
            val base = sub.dropLast(1)
            when (last) {
                'ा', 'ो', 'े', 'ी' -> {
                    STEM_LEXICON[base]?.let { return base to it }
                    EXACT_LEXICON[base]?.let { return base to it }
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

    private val CONSONANT_SANDHI_CONNECTORS = setOf('्', 'ं', 'ः')

    private val INFLECTION_SUFFIXES = listOf(
        "ेभ्यः", "ाभ्याम्", "ाभ्यां", "ाणाम्", "ाणां", "ानाम्", "ानां",
        "ायाम्", "ायां", "ायाः", "ायै", "स्य", "ेषु", "ासु", "िषु", "ुषु",
        "ानि", "ेभिः", "ैः", "ेन", "ेण", "ाय", "ात्", "ाद्", "तः", "तः",
        "भिः", "भ्यः", "स्य", "ौ", "ाः", "ाम्", "ां", "ीम्", "ीं", "ुम्", "ुं",
        "े", "ो", "ा", "ि", "ी", "ु", "ः", "ं", "म्", "न्", "त्", "द्", "स्",
    )

    /**
     * Exact inflected words, particles, indeclinables, pronouns, and common verb forms.
     */
    private val EXACT_LEXICON: Map<String, String> = mapOf(
        // Sacred syllables & invocations
        "ॐ" to "Om, the primordial sacred syllable",
        "ओम्" to "Om, the primordial sacred syllable",
        "अथ" to "now, here begins (auspicious opening)",
        "इति" to "thus, so ends",
        "नमः" to "salutations, reverent obeisance",
        "नमो" to "salutations, reverent obeisance",
        "नमामि" to "I bow in reverence",
        "वन्दे" to "I offer reverent salutation",
        "प्रणम्य" to "having bowed in reverence",
        "प्रणतो" to "bowed down in reverence",
        "भजे" to "I worship, I adore",
        "स्मरामि" to "I remember with devotion",
        "स्वाहा" to "sacred offering exclamation (to the gods)",
        "स्वधा" to "sacred offering exclamation (to the ancestors)",
        "वषट्" to "Vedic sacrificial invocation",

        // Indeclinables, particles & conjunctions
        "च" to "and, also",
        "तु" to "but, indeed, however",
        "हि" to "indeed, for, surely",
        "एव" to "indeed, only, certainly",
        "चैव" to "and indeed, and also",
        "वा" to "or, alternatively",
        "अपि" to "also, even, too",
        "न" to "not, no",
        "नहि" to "certainly not",
        "नहिं" to "not (Awadhi)",
        "नाहिं" to "not (Awadhi)",
        "नाहि" to "is not",
        "मा" to "do not (prohibitive)",
        "अतः" to "therefore, hence",
        "ततः" to "then, thereafter, from that",
        "यतः" to "from which, since, because",
        "तथा" to "thus, so, likewise",
        "यथा" to "as, just as, in what manner",
        "तदा" to "then, at that time",
        "यदा" to "when, whenever",
        "कदा" to "when",
        "सदा" to "always, ever",
        "सर्वदा" to "at all times, always",
        "पुनः" to "again, once more",
        "पुनर्" to "again",
        "पुनि" to "again (Awadhi)",
        "विना" to "without, apart from",
        "बिनु" to "without (Awadhi)",
        "सह" to "with, together with",
        "सार्धम्" to "together with",
        "प्रति" to "towards, regarding",
        "इव" to "like, as if",
        "खलु" to "indeed, surely",
        "अहो" to "oh!, behold!",
        "हे" to "O! (vocative)",
        "भोः" to "O!, revered one",
        "अत्र" to "here, in this place",
        "तत्र" to "there, in that place",
        "यत्र" to "where, wherever",
        "कुत्र" to "where?",
        "सर्वत्र" to "everywhere, in all places",
        "अन्यत्र" to "elsewhere",
        "कथम्" to "how, in what manner",
        "कथं" to "how, in what manner",
        "किम्" to "what, why",
        "किं" to "what, why",
        "कुतः" to "whence, from where, why",
        "यदि" to "if",
        "चेत्" to "if",
        "तर्हि" to "then",
        "अथवा" to "or else, alternatively",
        "किन्तु" to "but, however",
        "परन्तु" to "however, yet",
        "तस्मात्" to "therefore, for that reason",
        "यस्मात्" to "because, since",
        "यावत्" to "as long as, as much as",
        "तावत्" to "so long, to that extent",
        "अधुना" to "now, at present",
        "सम्प्रति" to "at present, now",
        "अद्य" to "today",
        "श्वः" to "tomorrow",
        "प्रातः" to "at dawn, in the morning",
        "सायं" to "in the evening",
        "नाना" to "various, manifold, many",
        "अति" to "exceedingly, very",
        "अतीव" to "exceedingly, greatly",
        "सम्यक्" to "completely, rightly, properly",
        "ध्रुवम्" to "certainly, surely, steadfast",
        "नूनम्" to "surely, indeed",
        "एवम्" to "thus, in this way",
        "एवं" to "thus, in this way",
        "इत्थम्" to "in this manner",
        "ऊर्ध्वम्" to "upwards, above",
        "अधः" to "below, downwards",
        "अन्तः" to "within, inside",
        "बहिः" to "outside, outward",
        "अग्रे" to "in front, ahead",
        "पश्चात्" to "afterwards, behind",
        "पुरः" to "before, in front",
        "समीपे" to "near, close by",
        "दूरे" to "far away",
        "अरु" to "and (Awadhi)",
        "अउर" to "and, more (Awadhi)",

        // Pronouns
        "अहम्" to "I",
        "अहं" to "I",
        "माम्" to "me",
        "मां" to "me",
        "मया" to "by me",
        "मह्यम्" to "to me, for me",
        "मम" to "my, of mine",
        "मे" to "my, to me",
        "मयि" to "in me",
        "वयम्" to "we",
        "वयं" to "we",
        "अस्माकम्" to "our, of us",
        "नः" to "our, to us",
        "त्वम्" to "you (singular)",
        "त्वं" to "you (singular)",
        "त्वाम्" to "you (accusative)",
        "त्वां" to "you (accusative)",
        "त्वया" to "by you",
        "तुभ्यम्" to "to you, for you",
        "तव" to "your, of you",
        "ते" to "your, to you; they",
        "त्वयि" to "in you",
        "यूयम्" to "you (plural)",
        "सः" to "he, that one",
        "सो" to "he, that one",
        "सा" to "she, that (feminine)",
        "तत्" to "that, it (Supreme Reality)",
        "तद्" to "that, it",
        "तम्" to "him, that",
        "तं" to "him, that",
        "ताम्" to "her, that",
        "तेन" to "by him, by that",
        "तस्य" to "his, of that",
        "तस्याः" to "her, of that",
        "तस्मिन्" to "in him, in that",
        "तेषाम्" to "their, of them",
        "तान्" to "them",
        "यः" to "who, he who",
        "यो" to "who, he who",
        "या" to "who (feminine)",
        "यत्" to "which, that which",
        "यद्" to "which, that which",
        "यम्" to "whom, which",
        "येन" to "by whom, by which",
        "यस्य" to "whose, of whom",
        "यस्याः" to "whose (feminine)",
        "यस्मिन्" to "in whom, in which",
        "ये" to "those who",
        "याभ्याम्" to "by which two",
        "याभ्यां" to "by which two",
        "एषः" to "this one (masculine)",
        "एषा" to "this one (feminine)",
        "एतत्" to "this",
        "एतद्" to "this",
        "इदम्" to "this, all this",
        "इदं" to "this",
        "अयम्" to "this one",
        "अयं" to "this one",
        "इयम्" to "this (feminine)",
        "अस्य" to "of this, his",
        "अस्मिन्" to "in this",
        "कः" to "who?",
        "को" to "who?",
        "का" to "who? (feminine)",
        "केन" to "by whom, by what?",
        "कस्य" to "whose?",
        "स्वयम्" to "oneself, by oneself",
        "स्वयं" to "oneself, by oneself",
        "आत्मना" to "by the Self, by oneself",

        // Common Sanskrit & Vedic verbs
        "उवाच" to "said, spoke",
        "ऊचुः" to "they spoke",
        "अब्रवीत्" to "spoke, declared",
        "ब्रूहि" to "tell, please explain",
        "वद" to "speak, tell",
        "वदति" to "speaks, says",
        "वक्ष्ये" to "I shall declare, I will expound",
        "वक्ष्यामि" to "I shall explain, I will teach",
        "प्रवक्ष्यामि" to "I shall fully expound",
        "गदतः" to "speaking, narrating",
        "गदतो" to "speaking, narrating",
        "उच्यते" to "is called, is said to be",
        "कथ्यते" to "is spoken of, is declared",
        "प्रोच्यते" to "is declared, is proclaimed",
        "स्मृतः" to "is remembered, is regarded in tradition",
        "स्मृता" to "is remembered (feminine)",
        "स्मृतम्" to "is remembered in tradition",
        "शृणु" to "listen, hear attentively",
        "शृणोति" to "hears, listens",
        "निशामय" to "listen attentively, hear",
        "अस्ति" to "is, exists",
        "नास्ति" to "is not, does not exist",
        "अस्मि" to "I am",
        "असि" to "you are",
        "सन्ति" to "they are, exist",
        "आसीत्" to "was, existed",
        "भवति" to "becomes, comes to be, is",
        "भवन्ति" to "they become, are",
        "भव" to "be, become",
        "भवेत्" to "may be, should become",
        "भविष्यति" to "will be, shall come to be",
        "भूत्वा" to "having become",
        "करोति" to "does, performs, makes",
        "कुर्वन्ति" to "they perform, do",
        "कुरु" to "do, perform",
        "कुर्यात्" to "should do, ought to perform",
        "कृत्वा" to "having done",
        "गच्छति" to "goes, attains",
        "गच्छन्ति" to "they go, reach",
        "आगच्छति" to "comes, approaches",
        "याति" to "goes, attains",
        "एति" to "goes, comes, reaches",
        "पश्यति" to "sees, perceives, beholds",
        "पश्यन्ति" to "they see, behold",
        "पश्य" to "behold, see",
        "दृष्ट्वा" to "having seen",
        "जानाति" to "knows, understands",
        "जानन्ति" to "they know",
        "वेत्ति" to "knows, realizes",
        "विद्धि" to "know for certain",
        "ज्ञात्वा" to "having known, realizing",
        "ददाति" to "gives, bestows",
        "दद्यात्" to "should give",
        "देहि" to "grant, bestow",
        "लभते" to "obtains, attains",
        "प्राप्नोति" to "attains, reaches",
        "अवाप्नोति" to "attains, achieves",
        "प्राप्तम्" to "attained, obtained",
        "प्राप्तं" to "attained, obtained",
        "तिष्ठति" to "stands, abides, remains",
        "तिष्ठन्ति" to "they abide, remain",
        "जीवति" to "lives",
        "म्रियते" to "dies",
        "नश्यति" to "perishes, is destroyed",
        "विनश्यति" to "is completely destroyed",
        "रक्षति" to "protects, guards",
        "पालयति" to "nourishes, protects",
        "धारयति" to "upholds, sustains",
        "त्यजति" to "renounces, gives up",
        "त्यक्त्वा" to "having renounced",
        "ध्यायेत्" to "should meditate upon",
        "पूजयेत्" to "should worship",
        "ईळे" to "I praise, I invoke (Vedic)",
        "ईडे" to "I praise, I invoke",
        "स्तुमः" to "we praise",
        "जपेत" to "should chant",
        "तपते" to "shines, radiates heat",
        "वर्धते" to "grows, increases",
        "वर्तते" to "exists, abides, acts",
        "आस्ते" to "sits, abides",
        "शिरसा" to "with the head (bowed)",
        "मनसा" to "with the mind",
        "वाचा" to "with speech",
        "कर्मणा" to "through action",
        "भक्त्या" to "with devotion",
        "श्रद्धया" to "with faith",
        "ध्यानेन" to "through meditation",
        "ज्ञानेन" to "through wisdom",
        "योगेन" to "through yoga",
        "तपसा" to "through austerity",
        "प्रसादात्" to "by the grace of",
        "कृपया" to "out of compassion, by grace",
        "विस्तरात्" to "in detail, extensively",
        "विस्तराद्" to "in detail, extensively",
        "संक्षेपात्" to "in brief, concisely",
    )

    /**
     * Classical Sanskrit, Vedic, Upanishadic, Epic, Puranic, Yoga, Nyaya, Sankhya,
     * Smriti, Jyotisha, Ayurveda, Awadhi, and Odia stem lexicon (450+ entries).
     */
    private val STEM_LEXICON: Map<String, String> = mapOf(
        // Deities, Rishis & Sacred Figures
        "श्री" to "auspicious, radiant, Goddess Lakshmi",
        "अग्नि" to "Agni, sacred fire, divine messenger",
        "इन्द्र" to "Indra, king of the devas",
        "सोम" to "Soma, sacred nectar; the Moon",
        "वायु" to "Vayu, wind, vital cosmic breath",
        "पवन" to "wind, purifier",
        "सूर्य" to "Surya, the Sun",
        "रवि" to "the Sun",
        "आदित्य" to "Aditya, solar deity, Sun",
        "सवितृ" to "Savitar, the vivifying Sun",
        "सविता" to "Savitar, the vivifying Sun",
        "मित्र" to "Mitra, friend, solar deity of harmony",
        "वरुण" to "Varuna, lord of cosmic order and waters",
        "विष्णु" to "Lord Vishnu, the all-pervading preserver",
        "नारायण" to "Lord Narayana, refuge of all beings",
        "हरि" to "Lord Hari, remover of sorrow and sin",
        "गोविन्द" to "Govinda, protector of the Vedas and beings",
        "माधव" to "Madhava, Lord of grace and spring",
        "केशव" to "Keshava, Lord Krishna/Vishnu",
        "वासुदेव" to "Vasudeva, the indwelling Supreme Lord",
        "अच्युत" to "Achyuta, the infallible, imperishable Lord",
        "मुकुन्द" to "Mukunda, giver of liberation",
        "नृसिंह" to "Lord Narasimha, the man-lion incarnation",
        "नरसिंह" to "Lord Narasimha",
        "जगन्नाथ" to "Lord Jagannatha, Lord of the Universe",
        "शिव" to "Lord Shiva, the auspicious one",
        "रुद्र" to "Rudra, fierce auspicious aspect of Shiva",
        "शङ्कर" to "Shankara, bestower of peace and bliss",
        "शंकर" to "Shankara, bestower of peace and bliss",
        "शम्भु" to "Shambhu, abode of bliss, Shiva",
        "महेश" to "Mahesha, the Great Lord Shiva",
        "महेश्वर" to "Maheshvara, Supreme Lord",
        "महादेव" to "Mahadeva, Great God Shiva",
        "ईशान" to "Ishana, sovereign aspect of Shiva",
        "ब्रह्मा" to "Brahma, the creator",
        "प्रजापति" to "Prajapati, Lord of creatures",
        "बृहस्पति" to "Brihaspati, preceptor of the gods, Jupiter",
        "अश्विन्" to "Ashvins, twin divine physicians",
        "मरुत्" to "Maruts, storm deities; wind",
        "उषस्" to "Ushas, goddess of dawn",
        "गणेश" to "Lord Ganesha, remover of obstacles",
        "गणपति" to "Ganapati, lord of hosts, Ganesha",
        "विनायक" to "Vinayaka, Lord Ganesha",
        "कार्तिकेय" to "Kartikeya, Skanda, commander of devas",
        "स्कन्द" to "Skanda, Lord Kartikeya",
        "राम" to "Lord Rama, embodiment of dharma",
        "रघुनाथ" to "Raghunatha, Lord Rama of Raghu's lineage",
        "रघुपति" to "Raghupati, Lord Rama",
        "रघुवीर" to "Raghuveer, heroic Lord Rama",
        "राघव" to "Raghava, descendant of Raghu, Lord Rama",
        "कृष्ण" to "Lord Krishna, the all-attractive Supreme",
        "राधा" to "Radha, embodiment of supreme devotion",
        "सीता" to "Goddess Sita, consort of Lord Rama",
        "जानकी" to "Janaki, daughter of Janaka, Sita",
        "लक्ष्मण" to "Lakshmana, devoted brother of Rama",
        "हनुमत्" to "Lord Hanuman, mighty devotee of Rama",
        "हनुमान" to "Lord Hanuman",
        "भरत" to "Bharata, brother of Rama; ancient emperor",
        "अर्जुन" to "Arjuna, Pandava prince and disciple",
        "पार्थ" to "Partha, son of Pritha (Arjuna)",
        "भीष्म" to "Bhishma, grandsire of the Kurus",
        "युधिष्ठिर" to "Yudhishthira, eldest Pandava, Dharma-raja",
        "देवी" to "Devi, the Divine Mother, Goddess",
        "दुर्गा" to "Goddess Durga, invincible protector",
        "चण्डी" to "Goddess Chandi, fierce protective Mother",
        "काली" to "Goddess Kali, power of time and transformation",
        "भवानी" to "Bhavani, Goddess Parvati, giver of life",
        "पार्वती" to "Goddess Parvati, daughter of the mountain",
        "उमा" to "Goddess Uma, radiant Mother",
        "गौरी" to "Goddess Gauri, luminous Parvati",
        "शक्ति" to "Shakti, divine creative power, energy",
        "लक्ष्मी" to "Goddess Lakshmi, prosperity and grace",
        "पद्मा" to "Padma, lotus-born Lakshmi",
        "सरस्वती" to "Goddess Sarasvati, wisdom and arts",
        "वाणी" to "Vani, speech, Goddess Sarasvati",
        "वागीश" to "lord of speech, eloquence",
        "भारती" to "Bharati, Goddess of learning",
        "गायत्री" to "Gayatri, sacred Vedic meter and goddess",
        "गङ्गा" to "sacred river Ganga",
        "गंगा" to "sacred river Ganga",
        "यमुना" to "sacred river Yamuna",
        "मनु" to "Manu, progenitor of humanity and lawgiver",
        "सावर्णि" to "Savarni (eighth Manu)",
        "व्यास" to "Sage Vyasa, compiler of the Vedas and Puranas",
        "वाल्मीकि" to "Sage Valmiki, first poet of the Ramayana",
        "वसिष्ठ" to "Sage Vasishtha, great Vedic seer",
        "विश्वामित्र" to "Sage Vishvamitra, seer of the Gayatri",
        "नारद" to "Sage Narada, celestial devotee and musician",
        "मार्कण्डेय" to "Sage Markandeya, immortal seer",
        "जनक" to "King Janaka, philosopher-king; father",
        "अष्टावक्र" to "Sage Ashtavakra, Advaita master",
        "पतञ्जलि" to "Sage Patanjali, author of Yoga Sutras",
        "कपिल" to "Sage Kapila, founder of Sankhya",
        "शङ्कराचार्य" to "Adi Shankaracharya, Advaita preceptor",
        "शंकाराचार्य" to "Adi Shankaracharya, Advaita preceptor",
        "देव" to "deva, shining divine being, god",
        "देवता" to "deity, divine power",
        "असुर" to "asura, demonic or Titanic being",
        "राक्षस" to "rakshasa, nocturnal demon",
        "यक्ष" to "yaksha, nature spirit",
        "गन्धर्व" to "gandharva, celestial musician",
        "पितृ" to "ancestor, father",

        // Vedas, Ritual & Sacred Literature
        "वेद" to "Veda, sacred revealed knowledge",
        "वेदान्त" to "Vedanta, culmination of the Vedas",
        "उपनिषद्" to "Upanishad, esoteric philosophical teaching",
        "शास्त्र" to "shastra, authoritative scripture or treatise",
        "पुराण" to "Purana, ancient sacred chronicle",
        "इतिहास" to "Itihasa, sacred epic history",
        "स्मृति" to "Smriti, remembered sacred tradition; memory",
        "श्रुति" to "Shruti, heard Vedic revelation",
        "सूत्र" to "sutra, concise aphorism, thread",
        "मन्त्र" to "mantra, sacred chant or contemplation",
        "सूक्त" to "sukta, well-spoken Vedic hymn",
        "स्तोत्र" to "stotra, hymn of praise",
        "श्लोक" to "shloka, poetic verse",
        "छन्दस्" to "chandas, Vedic meter, prosody",
        "छन्द" to "meter, rhythm",
        "गाथा" to "song, verse narrative",
        "कथा" to "sacred story, narrative",
        "अध्याय" to "chapter, lesson",
        "सर्ग" to "canto, creation",
        "काण्ड" to "book, section",
        "पर्व" to "book, division, auspicious juncture",
        "मण्डल" to "mandala, book, sacred circle",
        "स्कन्ध" to "book, branch, shoulder",
        "पाद" to "quarter, section, foot",
        "यज्ञ" to "yajna, sacred offering, sacrifice",
        "हविस्" to "oblation, sacrificial offering",
        "हवि" to "sacrificial offering",
        "होम" to "fire offering",
        "पुरोहित" to "Vedic priest placed in front",
        "होतृ" to "hotar, invoking priest",
        "ऋत्विज्" to "officiating Vedic priest",
        "अध्वर्यु" to "Adhvaryu priest",
        "बर्हिस्" to "sacred kusha grass seat",
        "ऋत" to "Rta, cosmic truth and order",
        "अमृत" to "immortal, nectar of immortality",
        "तीर्थ" to "sacred ford, pilgrimage site",
        "पूजा" to "worship, reverent offering",
        "अर्चना" to "ritual veneration",
        "जप" to "repetitive mantra recitation",
        "कीर्तन" to "devotional singing of divine names",
        "व्रत" to "sacred vow, disciplined observance",
        "माहात्म्य" to "glory, greatness, spiritual majesty",
        "अनुशासन" to "systematic exposition, discipline, instruction",
        "समुच्चय" to "compendium, structured collection",
        "विरचित" to "composed by, authored by",
        "उद्धृत" to "extracted from, drawn from, uplifted",
        "उत्पत्ति" to "origin, arising, birth",
        "विस्तार" to "elaboration, expanse, detail",

        // Core Philosophy, Vedanta, Yoga, Sankhya & Nyaya
        "ब्रह्म" to "Brahman, infinite Supreme Reality",
        "ब्रह्मन्" to "Brahman, absolute Reality",
        "आत्म" to "Atman, the true Self, soul",
        "आत्मन्" to "Atman, the enduring Self",
        "परमात्म" to "Paramatman, the Supreme Self",
        "जीवात्म" to "Jivatman, the embodied individual self",
        "जीव" to "jiva, living soul, embodied being",
        "ईश्वर" to "Ishvara, the Supreme Lord",
        "भगवत्" to "Bhagavan, the Blessed Lord",
        "भगवान" to "Bhagavan, the Blessed Lord",
        "प्रभु" to "Lord, Master, Sovereign",
        "प्रभो" to "O Lord!",
        "स्वामी" to "Master, Lord, spiritual sovereign",
        "स्वामि" to "Master, Lord",
        "नाथ" to "Protector, Lord, Refuge",
        "अधिपति" to "supreme lord, sovereign ruler",
        "अध्यक्ष" to "overseer, presiding lord",
        "गुरु" to "Guru, spiritual teacher, dispeller of darkness",
        "सद्गुरु" to "Sadguru, true enlightened teacher",
        "आचार्य" to "Acharya, preceptor who teaches by example",
        "शिष्य" to "disciple, earnest student",
        "ऋषि" to "Rishi, Vedic seer of truth",
        "मुनि" to "Muni, contemplative sage",
        "योगी" to "Yogi, practitioner of union",
        "योगिन्" to "Yogi, steadfast practitioner",
        "सिद्ध" to "Siddha, perfected sage, accomplished",
        "साधु" to "saintly, virtuous person",
        "सन्त" to "saint, wise devotee",
        "भक्त" to "devotee, loving worshipper",
        "पण्डित" to "learned scholar, wise one",
        "विद्वत्" to "learned, wise",
        "धीर" to "steadfast, wise, courageous",
        "ज्ञानी" to "knower of truth, sage",
        "मूर्ख" to "foolish, unreflective person",
        "धर्म" to "dharma, righteousness, cosmic order, duty",
        "अधर्म" to "adharma, unrighteousness, disorder",
        "कर्म" to "karma, action, sacred duty, consequence",
        "कर्मन्" to "karma, action",
        "अकर्म" to "inaction, non-binding action",
        "योग" to "yoga, spiritual union, equanimity, discipline",
        "ध्यान" to "meditation, sustained contemplation",
        "समाधि" to "samadhi, deep meditative absorption",
        "धारणा" to "focused concentration",
        "प्रत्याहार" to "withdrawal of senses inward",
        "प्राणायाम" to "regulation of vital breath",
        "आसन" to "posture, steady seat",
        "यम" to "ethical restraint; Lord Yama",
        "नियम" to "personal observance, rule",
        "अहिंसा" to "non-violence, non-harming",
        "सत्य" to "truth, truthfulness, reality",
        "ब्रह्मचर्य" to "celibacy, walking in Brahman, self-restraint",
        "शौच" to "purity, cleanliness",
        "सन्तोष" to "contentment, inner satisfaction",
        "तपस्" to "tapas, spiritual austerity, disciplined heat",
        "तप" to "austerity, disciplined practice",
        "स्वाध्याय" to "self-study, scripture recitation",
        "चित्त" to "mind-stuff, consciousness, heart",
        "वृत्ति" to "mental modification, wave, livelihood",
        "निरोध" to "cessation, stillness, restraint",
        "क्लेश" to "affliction, root of suffering",
        "अविद्या" to "ignorance of true reality",
        "विद्या" to "sacred knowledge, learning",
        "ज्ञान" to "jnana, direct wisdom, knowledge",
        "विज्ञान" to "realized knowledge, discernment, science",
        "विवेक" to "discrimination between real and unreal",
        "वैराग्य" to "detachment, dispassion",
        "मोक्ष" to "moksha, spiritual liberation",
        "मुक्ति" to "mukti, freedom from bondage",
        "कैवल्य" to "kaivalya, absolute spiritual freedom",
        "निर्वाण" to "nirvana, tranquil liberation",
        "शान्ति" to "shanti, deep peace, stillness",
        "शांति" to "shanti, deep peace",
        "आनन्द" to "spiritual bliss (ananda), joy",
        "आनंद" to "spiritual bliss (ananda), joy",
        "चैतन्य" to "pure consciousness",
        "संवित्" to "awareness, pure consciousness",
        "सम्बित्" to "awareness, pure consciousness",
        "प्रज्ञा" to "higher wisdom, intuitive insight",
        "मेधा" to "retentive intelligence, brilliance",
        "बुद्धि" to "intellect, discriminative faculty",
        "मनस्" to "mind, thinking and feeling faculty",
        "मन" to "mind, heart",
        "अहङ्कार" to "ego-sense, I-maker",
        "अहंकार" to "ego-sense",
        "इन्द्रिय" to "sense organ, faculty",
        "प्राण" to "prana, vital life force, breath",
        "प्रकृति" to "Prakriti, primordial nature, matter",
        "पुरुष" to "Purusha, witnessing Spirit, cosmic person",
        "तत्त्व" to "principle, essential truth, element",
        "गुण" to "guna, quality, strand of nature, virtue",
        "सत्त्व" to "sattva, clarity, harmony, purity",
        "रजस्" to "rajas, activity, passion",
        "तमस्" to "tamas, inertia, darkness",
        "माया" to "maya, creative power, cosmic illusion",
        "मिथ्या" to "illusory, transient, false",
        "सत्" to "real, existent, good, true",
        "सद्" to "true, noble, real",
        "असत्" to "unreal, non-existent",
        "नित्य" to "eternal, constant, enduring",
        "अनित्य" to "impermanent, transient",
        "शुद्ध" to "pure, stainless",
        "मुक्त" to "liberated, free",
        "बन्ध" to "bondage, attachment",
        "संसार" to "samsara, cycle of worldly existence",
        "जन्म" to "birth, incarnation",
        "मृत्यु" to "death",
        "जरा" to "old age, decay",
        "व्याधि" to "disease, ailment",
        "दुःख" to "suffering, sorrow, distress",
        "दुख" to "sorrow, suffering",
        "सुख" to "happiness, ease, joy",
        "पाप" to "sin, demerit, harmful deed",
        "पुण्य" to "merit, virtue, auspiciousness",
        "स्वर्ग" to "heaven, celestial realm",
        "नरक" to "hell, realm of torment",
        "लोक" to "world, realm, humanity",
        "त्रैलोक्य" to "the three worlds (earth, atmosphere, heaven)",
        "त्रिलोक" to "the three worlds",
        "ब्रह्माण्ड" to "cosmos, cosmic egg, universe",
        "विश्व" to "universe, all, entire",
        "जगत्" to "the moving world, universe",
        "जग" to "the world",
        "भुवन" to "world, realm of existence",
        "काल" to "time, destiny, cosmic era",
        "देश" to "place, region, country",
        "आकाश" to "space, ether, sky",
        "व्योम" to "sky, expanse of space",
        "पृथ्वी" to "the Earth",
        "भूमि" to "earth, ground, land",
        "धरा" to "the Earth, supporter",
        "जल" to "water",
        "अम्बु" to "water",
        "वारि" to "water",
        "नीर" to "water",
        "तेजस्" to "radiance, brilliance, fire",
        "तेज" to "radiance, spiritual vigor",
        "अनल" to "fire",
        "ज्योति" to "light, divine radiance",
        "प्रकाश" to "illumination, light, manifestation",
        "अन्धकार" to "darkness",
        "प्रमाण" to "valid means of knowledge, authority",
        "प्रमेय" to "object of valid knowledge",
        "संशय" to "doubt, uncertainty",
        "प्रयोजन" to "purpose, aim",
        "दृष्टान्त" to "illustrative example",
        "सिद्धान्त" to "established doctrine, conclusion",
        "तर्क" to "reasoning, logical inquiry",
        "निर्णय" to "ascertainment, decisive conclusion",
        "हेतु" to "cause, logical reason",
        "कार्य" to "effect, duty, work",
        "कारण" to "cause, source, instrument",
        "द्रव्य" to "substance, wealth, material",
        "सामान्य" to "universality, commonness",
        "विशेष" to "particularity, distinction",
        "अभाव" to "absence, non-existence",
        "गोचर" to "within range of perception, sphere",
        "अगोचर" to "beyond sensory perception, transcendent",
        "अव्यक्त" to "unmanifest, subtle",
        "व्यक्त" to "manifest, clear",
        "अक्षर" to "imperishable, sacred syllable",
        "अव्यय" to "immutable, inexhaustible",
        "अनन्त" to "infinite, endless",

        // Ethics, Statecraft, Epic & Human Society
        "राज" to "king, royal, sovereign",
        "राजा" to "king, ruler",
        "नृप" to "king, protector of people",
        "भूप" to "king, lord of the earth",
        "राज्य" to "kingdom, governance",
        "नीति" to "ethics, wise conduct, statecraft",
        "राजनीति" to "statecraft, royal ethics",
        "दण्ड" to "staff, justice, disciplined governance",
        "न्याय" to "justice, logic, right method",
        "मन्त्रि" to "minister, counselor",
        "सेना" to "army, host",
        "युद्ध" to "battle, conflict",
        "रण" to "battlefield, combat",
        "शस्त्र" to "hand weapon",
        "अस्त्र" to "missile weapon",
        "रथ" to "chariot",
        "धनु" to "bow",
        "बाण" to "arrow",
        "विजय" to "victory, triumph",
        "जय" to "victory, hail",
        "शत्रु" to "enemy, adversary",
        "रिपु" to "foe, enemy",
        "अरि" to "enemy, inner adversary",
        "सखा" to "companion, close friend",
        "बन्धु" to "kinsman, friend, supporter",
        "कुल" to "family, noble lineage",
        "वंश" to "dynasty, lineage",
        "वर्ण" to "letter, syllable, color, social order",
        "आश्रम" to "hermitage, stage of life",
        "ब्राह्मण" to "Brahmin, scholar-priest",
        "द्विज" to "twice-born, sage, bird",
        "क्षत्रिय" to "Kshatriya, protector-warrior",
        "वैश्य" to "Vaishya, merchant-householder",
        "शूद्र" to "Shudra, artisan-server",
        "गृहस्थ" to "householder",
        "संन्यास" to "renunciation",
        "माता" to "mother",
        "मातृ" to "mother",
        "जननी" to "mother, giver of birth",
        "पिता" to "father",
        "पुत्र" to "son, child",
        "सुत" to "son",
        "तनय" to "son, offspring",
        "कन्या" to "daughter, maiden; Virgo",
        "भार्या" to "wife, partner in dharma",
        "पत्नी" to "wife, consort",
        "पति" to "lord, husband, protector",
        "भ्राता" to "brother",
        "भ्रातृ" to "brother",
        "नर" to "human being, man",
        "मानव" to "human being",
        "मनुष्य" to "human being, mortal",
        "जन" to "people, person, folk",
        "स्त्री" to "woman",
        "नारी" to "woman",
        "बाल" to "child, young",
        "वृद्ध" to "elder, wise with age",
        "गौ" to "cow, earth, ray of light",
        "धेनु" to "milch cow",
        "पशु" to "animal, bound creature",
        "अश्व" to "horse, swift steed",
        "गज" to "elephant",
        "सिंह" to "lion; Leo",
        "नाग" to "serpent, noble elephant",
        "सर्प" to "serpent",
        "पक्षी" to "bird",
        "वृक्ष" to "tree",
        "तरु" to "tree",
        "वन" to "forest, grove",
        "अरण्य" to "wilderness, forest",
        "पर्वत" to "mountain",
        "गिरि" to "mountain, hill",
        "शैल" to "mountain, rock",
        "नदी" to "river",
        "सागर" to "ocean, sea",
        "समुद्र" to "ocean",
        "सिन्धु" to "ocean, great river",
        "ग्राम" to "village",
        "नगर" to "city, town",
        "पुर" to "city, fortress, body",
        "गृह" to "home, house",
        "धाम" to "abode, luminous realm",
        "मन्दिर" to "temple, sanctuary",
        "धन" to "wealth, treasure",
        "अर्थ" to "meaning, purpose, prosperity",
        "रत्न" to "jewel, gem, excellence",
        "सुवर्ण" to "gold, bright",
        "काञ्चन" to "gold",
        "हेम" to "gold",
        "कला" to "art, subtle digit, skill",
        "काव्य" to "poetry, inspired composition",
        "रस" to "essence, aesthetic flavor, taste, sap",
        "अर्थसंघ" to "collection of meanings",
        "संघ" to "assembly, group, collection",
        "समूह" to "multitude, collection",
        "पद" to "word, step, state, sacred abode",
        "वाक्य" to "sentence, utterance",
        "शब्द" to "sound, word, verbal testimony",
        "दान" to "charity, generous giving",
        "दया" to "compassion, mercy",
        "करुणा" to "compassion, tender empathy",
        "कृपा" to "grace, kindness",
        "क्षमा" to "forgiveness, forbearance",
        "धैर्य" to "patience, fortitude",
        "श्रद्धा" to "reverent faith, trust",
        "विश्वास" to "deep trust, confidence",
        "भक्ति" to "devotion, loving surrender",
        "प्रेम" to "pure love",
        "स्नेह" to "affection; oil/unctuousness",
        "मैत्री" to "friendliness, goodwill",
        "कीर्ति" to "fame, noble renown",
        "यश" to "glory, honor",
        "बल" to "strength, power",
        "वीर्य" to "vigor, heroic energy",
        "पराक्रम" to "valor, prowess",
        "उत्साह" to "enthusiasm, perseverance",
        "काम" to "desire, longing, rightful enjoyment",
        "क्रोध" to "anger, wrath",
        "लोभ" to "greed, covetousness",
        "मोह" to "delusion, infatuation",
        "मद" to "pride, intoxication",
        "भय" to "fear",
        "शोक" to "grief, lamentation",
        "हर्ष" to "joy, delight",
        "चिन्ता" to "anxiety, thought",
        "तृष्णा" to "craving, thirst",
        "आशा" to "hope, direction",
        "शील" to "virtuous character, conduct",
        "आचार" to "ethical conduct, practice",
        "मङ्गल" to "auspiciousness, blessing; Mars",
        "मंगल" to "auspiciousness, blessing",
        "कल्याण" to "welfare, spiritual good",
        "शुभ" to "auspicious, good, bright",
        "अशुभ" to "inauspicious",
        "हित" to "beneficial, welfare",
        "श्रेष्ठ" to "foremost, most excellent",
        "उत्तम" to "highest, supreme, best",
        "मध्यम" to "middle, moderate",
        "अधम" to "lowest, base",
        "महा" to "great, vast",
        "महान्" to "great, noble",
        "परम" to "supreme, highest, ultimate",
        "पर" to "higher, beyond, other",
        "सर्व" to "all, every, whole",
        "सकल" to "entire, all",
        "अखिल" to "complete, entire",
        "दिव्य" to "divine, celestial, radiant",
        "पावन" to "purifying, sacred",
        "पवित्र" to "pure, holy",
        "सुन्दर" to "beautiful, graceful",
        "मधुर" to "sweet, melodious",
        "शीतल" to "cool, soothing",
        "उष्ण" to "warm, hot",
        "सूक्ष्म" to "subtle, fine",
        "स्थूल" to "gross, tangible",
        "भूत" to "living being, element, past",
        "प्राणी" to "living creature",

        // Body, Nature, Time & Cosmos
        "शरीर" to "body",
        "देह" to "physical body",
        "तनु" to "body, form",
        "अङ्ग" to "limb, part, auxiliary",
        "अंग" to "limb, part",
        "शिर" to "head, crest",
        "मस्तक" to "forehead, head",
        "मुख" to "face, mouth, entrance",
        "वदन" to "face, countenance",
        "नयन" to "eye",
        "नेत्र" to "eye",
        "लोचन" to "eye",
        "चक्षु" to "eye, sight",
        "कर्ण" to "ear",
        "श्रोत्र" to "ear, hearing",
        "जिह्वा" to "tongue",
        "कण्ठ" to "throat",
        "हृदय" to "heart, inner core",
        "वक्ष" to "chest, bosom",
        "बाहु" to "arm",
        "कर" to "hand, ray; maker",
        "हस्त" to "hand",
        "पाणि" to "hand",
        "चरण" to "foot, verse quarter",
        "चरन" to "foot (Awadhi)",
        "अङ्घ्रि" to "foot",
        "रक्त" to "blood, red",
        "अन्न" to "food, grain",
        "भोजन" to "meal, nourishment",
        "फल" to "fruit, outcome, result",
        "पुष्प" to "flower, blossom",
        "पद्म" to "lotus",
        "कमल" to "lotus",
        "सरोज" to "lotus",
        "पत्र" to "leaf, petal",
        "बीज" to "seed, origin",
        "मूल" to "root, foundation",
        "शाखा" to "branch, Vedic recension",
        "दिन" to "day",
        "दिवस" to "day",
        "रात्रि" to "night",
        "निशा" to "night",
        "मास" to "month",
        "वर्ष" to "year, rain",
        "युग" to "cosmic age, era",
        "कल्प" to "cosmic aeon, ritual manual",
        "मार्ग" to "path, way",
        "पथ" to "path, course",
        "गति" to "course, movement, ultimate destination",
        "स्थिति" to "steadiness, preservation, state",
        "लय" to "dissolution, absorption",
        "सृष्टि" to "creation, emanation",
        "प्रलय" to "cosmic dissolution",
        "रूप" to "form, nature, beauty",
        "रूपिण" to "having the form or nature of",
        "नाम" to "name, indeed",
        "भाव" to "state of being, emotion, astrological house",
        "स्वभाव" to "innate nature",
        "लक्षण" to "defining mark, attribute",
        "भेद" to "distinction, division",
        "आदि" to "beginning, primal, and so forth",
        "आद्य" to "primal, foremost, first",
        "मध्य" to "middle, center",
        "अन्त" to "end, limit, inner essence",
        "कर्तार" to "creator, maker",
        "कर्ता" to "doer, creator",
        "भोक्ता" to "experiencer, enjoyer",
        "साक्षी" to "witness",
        "द्रष्टा" to "seer, witness",
        "दाता" to "giver, benefactor",
        "रक्षक" to "protector",
        "चक्र" to "wheel, discus, energy center",
        "शङ्ख" to "conch",
        "गदा" to "mace",
        "खड्ग" to "sword",
        "त्रिशूल" to "trident",
        "वीणा" to "lute, veena",

        // Numbers & Ordinals
        "एक" to "one, single, non-dual",
        "प्रथम" to "first",
        "द्वि" to "two",
        "द्वितीय" to "second",
        "त्रि" to "three",
        "तृतीय" to "third",
        "चतुर्" to "four",
        "चतुर्थ" to "fourth",
        "पञ्च" to "five",
        "पञ्चम" to "fifth",
        "षट्" to "six",
        "सप्त" to "seven",
        "अष्ट" to "eight",
        "अष्टम" to "eighth",
        "नव" to "nine; new",
        "दश" to "ten",
        "शत" to "hundred",
        "सहस्र" to "thousand",
        "कोटि" to "ten million, supreme peak",

        // Jyotisha (Astrology) & Ayurveda
        "ग्रह" to "planet, celestial grasper",
        "राशि" to "zodiac sign, heap",
        "लग्न" to "ascendant, rising sign",
        "नक्षत्र" to "lunar mansion, star",
        "दशा" to "planetary period, condition",
        "तिथि" to "lunar day",
        "वार" to "weekday",
        "मुहूर्त" to "auspicious moment",
        "होरा" to "hour, astrological division",
        "केन्द्र" to "angular house, center",
        "त्रिकोण" to "trine house, triangle",
        "उच्च" to "exalted, high",
        "नीच" to "debilitated, low",
        "चन्द्र" to "the Moon",
        "बुध" to "Mercury; wise person",
        "शुक्र" to "Venus; vital essence",
        "शनि" to "Saturn",
        "राहु" to "Rahu, ascending lunar node",
        "केतु" to "Ketu, descending lunar node",
        "मेष" to "Aries, ram",
        "वृषभ" to "Taurus, bull",
        "मिथुन" to "Gemini, pair",
        "कर्क" to "Cancer, crab",
        "तुला" to "Libra, balance",
        "वृश्चिक" to "Scorpio",
        "मकर" to "Capricorn",
        "कुम्भ" to "Aquarius, pitcher",
        "मीन" to "Pisces, fish",
        "आयु" to "lifespan, vitality",
        "आयुर्वेद" to "Ayurveda, science of life",
        "दोष" to "dosha (humour), blemish, fault",
        "वात" to "Vata (air-space humour), wind",
        "पित्त" to "Pitta (fire-water humour), bile",
        "कफ" to "Kapha (earth-water humour), phlegm",
        "श्लेष्म" to "Kapha, phlegm",
        "धातु" to "bodily tissue, verbal root, mineral",
        "मल" to "impurity, waste product",
        "मर्म" to "vital point, inner secret",
        "नाडी" to "subtle channel, pulse",
        "ओज" to "vital radiance, immunity",
        "औषध" to "medicine, healing herb",
        "भेषज" to "remedy, medicine",
        "चिकित्सा" to "medical treatment, healing",
        "निदान" to "diagnosis, primary cause",
        "रोग" to "disease, illness",
        "ज्वर" to "fever",
        "व्रण" to "wound, ulcer",
        "शल्य" to "surgery, dart",
        "रसायन" to "rejuvenative tonic",
        "पथ्य" to "wholesome regimen",
        "घृत" to "clarified butter, ghee",
        "तैल" to "oil",
        "मधु" to "honey, sweet",
        "क्षीर" to "milk",
        "दुग्ध" to "milk",
        "दधि" to "curd, yogurt",
        "लवण" to "salt, salty",
        "कटु" to "pungent, sharp",
        "तिक्त" to "bitter",
        "अम्ल" to "sour",
        "स्वस्थ" to "healthy, established in oneself",
        "वैद्य" to "physician, learned healer",
        "भिषज्" to "physician, healer",

        // Awadhi / Odia Bhakti Vocabulary
        "सिय" to "Goddess Sita",
        "सिया" to "Goddess Sita",
        "अवध" to "Ayodhya, sacred city of Rama",
        "अयोध्या" to "Ayodhya, unconquerable city",
        "लङ्का" to "Lanka",
        "कपि" to "monkey, vanara",
        "वानर" to "vanara, forest-dwelling hero",
        "कृपालु" to "compassionate, merciful",
        "दयालु" to "merciful, kind",
        "दीन" to "humble, afflicted",
        "शरण" to "refuge, shelter",
        "सरन" to "refuge, shelter",
        "उर" to "heart, bosom",
        "लीला" to "divine play, sacred pastime",
        "चरित" to "sacred deeds, biography",
        "चरित्र" to "character, sacred life",
        "महिमा" to "glory, greatness",
        "प्रताप" to "radiant majesty, valor",
        "सुमिरन" to "loving remembrance of God",
        "भजन" to "devotional worship, hymn",
        "सङ्कट" to "crisis, distress",
        "विपति" to "calamity, hardship",
        "दास" to "humble servant, devotee",
        "सेवक" to "servant, attendant",
        "गोसाइँ" to "Lord, Master of the senses",
        "गोसाञि" to "Lord, Master (Odia)",
        "भागवत" to "Bhagavata, sacred scripture of the Lord",
        "शुक" to "Sage Shuka, narrator of Bhagavata",
        "परीक्षित" to "King Parikshit",
    )

    /**
     * Curated Vedic / Sanskrit glossary for English-only corpus texts (e.g. Griffith Samaveda).
     */
    private val ENGLISH_VEDIC_LEXICON: Map<String, String> = mapOf(
        "agni" to "Agni, sacred Vedic fire and divine messenger to the gods",
        "indra" to "Indra, sovereign of the devas and wielder of the Vajra",
        "soma" to "Soma, sacred pressed nectar of immortality and illumination",
        "pavamana" to "Pavamana, the self-purifying flowing Soma",
        "savitar" to "Savitar, the golden vivifying solar deity",
        "mitra" to "Mitra, solar guardian of sacred covenant and friendship",
        "varuna" to "Varuna, upholder of cosmic moral order (Rta) and waters",
        "ashvins" to "Ashvins, twin radiant celestial physicians of dawn",
        "asvins" to "Ashvins, twin radiant celestial physicians of dawn",
        "maruts" to "Maruts, luminous storm deities and companions of Indra",
        "brihaspati" to "Brihaspati, lord of sacred prayer and preceptor of the gods",
        "brahmanaspati" to "Brahmanaspati, lord of the sacred mantra",
        "prajapati" to "Prajapati, Lord of creation and all beings",
        "vishnu" to "Vishnu, the wide-striding all-pervading solar preserver",
        "visnu" to "Vishnu, the wide-striding all-pervading solar preserver",
        "rudra" to "Rudra, fierce healer and auspicious lord of storms",
        "sarasvati" to "Sarasvati, sacred river and goddess of inspired speech",
        "ushas" to "Ushas, radiant Vedic goddess of the dawn",
        "usas" to "Ushas, radiant Vedic goddess of the dawn",
        "vayu" to "Vayu, vital wind and cosmic breath",
        "surya" to "Surya, the all-seeing Sun",
        "pushan" to "Pushan, nourishing guardian of paths and herds",
        "aditya" to "Aditya, radiant son of Aditi (boundless infinity)",
        "vasu" to "Vasu, shining elemental deity of wealth and light",
        "hotar" to "Hotar, chief invoking Vedic priest of the fire ritual",
        "brahman" to "Brahman, sacred creative word and Ultimate Reality",
        "yajna" to "Yajna, sacred Vedic offering sustaining cosmic harmony",
        "sacrifice" to "Yajna, sacred ritual offering",
        "sacrificial" to "pertaining to Yajna (sacred ritual offering)",
        "oblation" to "Havis, consecrated offering poured into the sacred fire",
        "libation" to "sacred poured offering of Soma or clarified butter",
        "hymn" to "Sukta / Saman, sacred Vedic chant of praise",
        "song" to "Saman, melodic Vedic chant",
        "priest" to "Rtvij / Purohita, officiant of the Vedic rite",
        "altar" to "Vedi, consecrated sacred earth altar",
        "grass" to "Barhis, sacred kusha grass strewn as seat for the devas",
        "barhis" to "Barhis, sacred kusha grass strewn as seat for the devas",
        "chariot" to "Ratha, swift luminous vehicle of the deities",
        "steeds" to "Haris / Ashvas, radiant horses drawing a deity's chariot",
        "thunderbolt" to "Vajra, Indra's invincible weapon of lightning",
        "vajra" to "Vajra, Indra's diamond thunderbolt",
        "vritra" to "Vritra, dragon of drought and obstruction overcome by Indra",
        "vrtra" to "Vritra, dragon of obstruction overcome by Indra",
        "heaven" to "Dyaus / Svarga, luminous celestial realm",
        "earth" to "Prithivi, broad nurturing Earth",
        "waters" to "Apas, life-giving primordial cosmic waters",
        "dawn" to "Ushas, first light awakening cosmic order",
        "truth" to "Satya / Rta, eternal truth and cosmic harmony",
        "rta" to "Rta, dynamic cosmic order and moral truth",
        "law" to "Dharma / Rta, sustaining cosmic order",
        "immortal" to "Amrta, deathless, enduring divine nature",
        "kine" to "Go, sacred cows symbolizing abundance and rays of light",
        "sage" to "Rishi / Kavi, inspired seer of Vedic mantras",
        "seer" to "Rishi, visionary hearer of sacred hymns",
        "rishi" to "Rishi, Vedic seer",
        "deva" to "Deva, shining celestial being",
        "gods" to "Devas, radiant divine powers",
        "flames" to "tongues of Agni carrying offerings heavenward",
        "fire" to "Agni, sacred purifying fire",
        "juice" to "Soma-rasa, pressed sacred nectar",
        "filter" to "Pavitra, woolen strainer purifying the flowing Soma",
        "feast" to "sacred banquet shared with the invoked deities",
        "offering" to "Havis, devoted gift placed into Agni",
        "holy" to "Pavitra, purified and consecrated",
        "sacred" to "consecrated to divine truth and ritual",
    )
}
