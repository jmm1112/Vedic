package com.vedic.app.core.common

import java.security.MessageDigest
import java.text.Normalizer

object Sha256Hasher {
    fun hashUtf8(text: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(text.toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { byte -> "%02x".format(byte) }
    }
}

/**
 * Unicode handling for Sanskrit, Vedic accented verses, Odia, Hindi, and Latin transliterations.
 * Canonical NFC preserves Vedic svaras (U+0951, U+0952, U+1CD0..U+1CFF) and dandas.
 * Search normalization folds Vedic accents, IAST diacritics, and punctuation for forgiving FTS queries.
 */
object IndicUnicodeNormalizer {

    private val vedicSvaraAndCantillationRegex = Regex("[\\u0951-\\u0954\\u1CD0-\\u1CFF]")
    private val dandasAndPunctuationRegex = Regex("[।॥|/!?,.;:\"'()\\[\\]{}\\-–—]+")
    private val latinCombiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val multiWhitespaceRegex = Regex("\\s+")

    fun canonicalNfc(raw: String): String =
        Normalizer.normalize(raw.removePrefix("\uFEFF"), Normalizer.Form.NFC).trim()

    fun normalizeForSearch(raw: String): String {
        val nfc = canonicalNfc(raw)
        val withoutVedicMarks = vedicSvaraAndCantillationRegex.replace(nfc, "")
        // Fold Latin/IAST diacritics while preserving Indic vowel signs (Matras/Virama).
        val foldedLatin = buildString(withoutVedicMarks.length) {
            for (ch in withoutVedicMarks) {
                if (ch.code in 0x0080..0x024F || ch.code in 0x1E00..0x1EFF) {
                    val nfd = Normalizer.normalize(ch.toString(), Normalizer.Form.NFD)
                    append(latinCombiningMarksRegex.replace(nfd, ""))
                } else {
                    append(ch)
                }
            }
        }
        val withoutPunct = dandasAndPunctuationRegex.replace(foldedLatin, " ")
        return multiWhitespaceRegex.replace(withoutPunct, " ").trim().lowercase()
    }
}
