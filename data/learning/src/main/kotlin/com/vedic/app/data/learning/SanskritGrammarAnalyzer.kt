package com.vedic.app.data.learning

import com.vedic.app.core.localisation.IndicTransliterator
import com.vedic.app.core.model.ScriptOption

enum class GrammarProvenance(val badgeLabel: String) {
    CURATED_LEXICON("Verified Lexicon"),
    HEURISTIC_MORPHOLOGY("Heuristic Study Aid"),
}

data class SanskritWordAnalysis(
    val inputTerm: String,
    val normalizedDeva: String,
    val iast: String,
    val odiaScript: String,
    val partOfSpeech: String,
    val rootOrStem: String,
    val morphologicalNotes: String,
    val meaningEn: String,
    val meaningOr: String?,
    val meaningHi: String?,
    val provenance: GrammarProvenance,
)

/**
 * Provides curated lexicon entries for essential Gita/Sanskrit philosophy words alongside
 * explicitly tagged heuristic sandhi/case-ending hints for compound words.
 */
object SanskritGrammarAnalyzer {

    private data class LexiconEntry(
        val deva: String,
        val iast: String,
        val pos: String,
        val stem: String,
        val meaningEn: String,
        val meaningOr: String,
        val meaningHi: String,
        val grammarNotes: String,
    )

    private val lexicon: List<LexiconEntry> = listOf(
        LexiconEntry(
            deva = "कर्म",
            iast = "karma",
            pos = "Neuter Noun (करोति / √कृ)",
            stem = "karman (√kṛ — to act / perform)",
            meaningEn = "prescribed action, sacred duty, work",
            meaningOr = "କର୍ମ, କର୍ତ୍ତବ୍ୟ, କାର୍ଯ୍ୟ",
            meaningHi = "कर्म, कर्तव्य, कार्य",
            grammarNotes = "From √कृ (kṛ, to do). Nom./Acc. singular 'karma'; stem 'karman-'.",
        ),
        LexiconEntry(
            deva = "कर्मण्येवाधिकारस्ते",
            iast = "karmaṇy evādhikāras te",
            pos = "Sandhi Phrase",
            stem = "karmaṇi + eva + adhikāraḥ + te",
            meaningEn = "in action alone is your rightful responsibility",
            meaningOr = "କର୍ମରେ ହିଁ ତୁମର ଅଧିକାର",
            meaningHi = "कर्म में ही तुम्हारा अधिकार है",
            grammarNotes = "Sandhi split: कर्मणि (loc. sg., 'i' -> 'y' before 'eva' via yaṇ-sandhi) + एव (indeclinable 'only') + अधिकारः ('right') + ते ('your').",
        ),
        LexiconEntry(
            deva = "फलेषु",
            iast = "phaleṣu",
            pos = "Neuter Noun (Locative Plural)",
            stem = "phala (fruit, result, outcome)",
            meaningEn = "in the fruits or outcomes",
            meaningOr = "ଫଳଗୁଡ଼ିକରେ",
            meaningHi = "फलों में",
            grammarNotes = "Locative plural '-eṣu' of अ-ending neuter stem 'phala'. 's' retroflexes to 'ṣ' after 'e'.",
        ),
        LexiconEntry(
            deva = "योगः",
            iast = "yogaḥ",
            pos = "Masculine Noun (Nominative Sg.)",
            stem = "yoga (√yuj — to unite / yoke)",
            meaningEn = "balanced union, equanimity, disciplined path",
            meaningOr = "ଯୋଗ, ସମତ୍ୱ, ସଂଯୋଗ",
            meaningHi = "योग, समत्व, साधना",
            grammarNotes = "From √युज् (yuj, to join). Nominative singular masc. '-aḥ'.",
        ),
        LexiconEntry(
            deva = "धर्मः",
            iast = "dharmaḥ",
            pos = "Masculine Noun (Nominative Sg.)",
            stem = "dharma (√dhṛ — to uphold / sustain)",
            meaningEn = "righteous duty, upholding cosmic & moral order",
            meaningOr = "ଧର୍ମ, କର୍ତ୍ତବ୍ୟ, ନୀତି",
            meaningHi = "धर्म, कर्तव्य, न्याय",
            grammarNotes = "From √धृ (dhṛ, to hold/sustain). Nominative singular '-aḥ'.",
        ),
        LexiconEntry(
            deva = "समत्वम्",
            iast = "samatvam",
            pos = "Abstract Neuter Noun",
            stem = "sama + -tva suffix",
            meaningEn = "evenness of mind, equanimity",
            meaningOr = "ସମତ୍ୱ, ମନର ସ୍ଥିରତା",
            meaningHi = "समत्व, समभाव",
            grammarNotes = "Derived with '-tva' abstract noun suffix ('-ness'): sama-tva ('equanimity').",
        ),
        LexiconEntry(
            deva = "आत्मा",
            iast = "ātmā",
            pos = "Masculine Noun (Nominative Sg.)",
            stem = "ātman",
            meaningEn = "the inner Self, consciousness, soul",
            meaningOr = "ଆତ୍ମା, ପରମ ସତ୍ତା",
            meaningHi = "आत्मा, स्व-स्वरूप",
            grammarNotes = "अन-stem masculine noun 'ātman'; nominative singular drops '-n' with lengthening -> 'ātmā'.",
        ),
        LexiconEntry(
            deva = "बुद्धिः",
            iast = "buddhiḥ",
            pos = "Feminine Noun (Nominative Sg.)",
            stem = "buddhi (√budh — to awaken / discern)",
            meaningEn = "discriminating intellect, clarity of wisdom",
            meaningOr = "ବୁଦ୍ଧି, ବିବେକ, ଜ୍ଞାନ",
            meaningHi = "बुद्धि, विवेक",
            grammarNotes = "From √बुध् (budh) + -ti suffix ('b' assimilates with 't' -> 'ddh' via jhaṣ-tva sandhi).",
        ),
        LexiconEntry(
            deva = "स्थितप्रज्ञः",
            iast = "sthitaprajñaḥ",
            pos = "Bahuvrīhi Compound (Adj./Noun)",
            stem = "sthita (steady) + prajñā (wisdom)",
            meaningEn = "one whose wisdom is steady and unshaken",
            meaningOr = "ସ୍ଥିରବୁଦ୍ଧି ସମ୍ପନ୍ନ ବ୍ୟକ୍ତି",
            meaningHi = "स्थिर बुद्धि वाला साधक",
            grammarNotes = "Bahuvrīhi (possessive) samāsa: 'sthitā prajñā yasya saḥ' — person possessed of steady wisdom.",
        ),
        LexiconEntry(
            deva = "शान्तिः",
            iast = "śāntiḥ",
            pos = "Feminine Noun",
            stem = "śam (√śam — to calm / pacify)",
            meaningEn = "deep inner peace, tranquility",
            meaningOr = "ଶାନ୍ତି, ପ୍ରଶାନ୍ତି",
            meaningHi = "शांति, मन की स्थिरता",
            grammarNotes = "From √शम् (śam) + -ti suffix -> 'śāntiḥ'.",
        ),
        LexiconEntry(
            deva = "भक्तिः",
            iast = "bhaktiḥ",
            pos = "Feminine Noun",
            stem = "bhaj (√bhaj — to share / revere)",
            meaningEn = "loving devotion, heartfelt participation",
            meaningOr = "ଭକ୍ତି, ଶ୍ରଦ୍ଧା",
            meaningHi = "भक्ति, अनुराग",
            grammarNotes = "From √भज् (bhaj) + -ti suffix -> 'bhaktiḥ'.",
        ),
        LexiconEntry(
            deva = "ज्ञानम्",
            iast = "jñānam",
            pos = "Neuter Noun (Nominative Sg.)",
            stem = "jñā (√jñā — to know / realize)",
            meaningEn = "direct spiritual knowledge, wisdom",
            meaningOr = "ଜ୍ଞାନ, ଅନୁଭୂତି",
            meaningHi = "ज्ञान, बोध",
            grammarNotes = "From √ज्ञा (jñā) + -ana suffix -> 'jñānam'.",
        ),
    )

    val starterVocabularySeeds: List<SanskritWordAnalysis>
        get() = lexicon.map { analyze(it.deva) }

    fun analyze(
        rawTerm: String,
        fallbackMeaningEn: String = "Study term saved from scripture reader",
    ): SanskritWordAnalysis {
        val cleanInput = rawTerm.trim()
        val match = lexicon.firstOrNull { entry ->
            entry.deva.equals(cleanInput, ignoreCase = true) ||
                entry.iast.equals(cleanInput, ignoreCase = true)
        } ?: lexicon.firstOrNull { entry ->
            entry.stem.startsWith(cleanInput, ignoreCase = true) ||
                cleanInput.contains(entry.deva) ||
                cleanInput.contains(entry.iast, ignoreCase = true)
        }
        if (match != null) {
            return SanskritWordAnalysis(
                inputTerm = cleanInput,
                normalizedDeva = match.deva,
                iast = match.iast,
                odiaScript = IndicTransliterator.transliterateFromDevanagari(match.deva, ScriptOption.ODIA),
                partOfSpeech = match.pos,
                rootOrStem = match.stem,
                morphologicalNotes = match.grammarNotes,
                meaningEn = match.meaningEn,
                meaningOr = match.meaningOr,
                meaningHi = match.meaningHi,
                provenance = GrammarProvenance.CURATED_LEXICON,
            )
        }

        // Heuristic fallback for arbitrary Sanskrit or IAST tokens
        val isDeva = cleanInput.any { it.code in 0x0900..0x097F }
        val devaApprox = if (isDeva) cleanInput else cleanInput
        val iastApprox = if (isDeva) IndicTransliterator.transliterateFromDevanagari(cleanInput, ScriptOption.IAST) else cleanInput
        val odiaApprox = if (isDeva) IndicTransliterator.transliterateFromDevanagari(cleanInput, ScriptOption.ODIA) else cleanInput

        val compoundParts = cleanInput.split('-', '\u2014', ' ').filter { it.isNotBlank() }
        val hint = buildString {
            if (compoundParts.size > 1) {
                append("Compound / multi-part form detected (${compoundParts.joinToString(" + ")}). ")
            }
            val lower = iastApprox.lowercase()
            when {
                lower.endsWith("eṣu") || lower.endsWith("eṣhu") ->
                    append("Suffix '-eṣu' commonly indicates Locative Plural ('in/among ...').")
                lower.endsWith("asya") ->
                    append("Suffix '-asya' commonly indicates Genitive Singular ('of ...').")
                lower.endsWith("āya") ->
                    append("Suffix '-āya' commonly indicates Dative Singular ('for/to ...').")
                lower.endsWith("ena") ->
                    append("Suffix '-ena' commonly indicates Instrumental Singular ('by/with ...').")
                lower.endsWith("ḥ") || lower.endsWith("aḥ") ->
                    append("Ending visarga '-aḥ' commonly marks Nominative Masculine Singular.")
                lower.endsWith("am") ->
                    append("Ending '-am' commonly indicates Neuter Nominative or Accusative Singular.")
                else ->
                    append("Verify exact sandhi split and dhatu stem in a classical Sanskrit lexicon.")
            }
        }

        return SanskritWordAnalysis(
            inputTerm = cleanInput,
            normalizedDeva = devaApprox,
            iast = iastApprox,
            odiaScript = odiaApprox,
            partOfSpeech = if (compoundParts.size > 1) "Compound / Phrase (Heuristic)" else "Sanskrit Token (Heuristic)",
            rootOrStem = compoundParts.firstOrNull() ?: cleanInput,
            morphologicalNotes = hint,
            meaningEn = fallbackMeaningEn,
            meaningOr = null,
            meaningHi = null,
            provenance = GrammarProvenance.HEURISTIC_MORPHOLOGY,
        )
    }
}
