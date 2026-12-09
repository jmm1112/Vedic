package com.vedic.app.core.localisation

import com.vedic.app.core.model.ScriptOption
import java.text.Normalizer

/**
 * Pure-Kotlin deterministic Devanagari transliterator supporting Roman (IAST / ISO-15919)
 * and 8 Indic scripts including first-class Odia script conversion.
 *
 * Output from this class is strictly labeled as **Transliteration (Script Conversion)**
 * rather than human translation.
 */
object IndicTransliterator {

    private const val VIRAMA = '\u094D'
    private const val NUKTA = '\u093C'

    private val vedicMarkSet = setOf(
        '\u0951', '\u0952', '\u0953', '\u0954',
    )

    private fun isVedicMark(ch: Char): Boolean =
        ch in vedicMarkSet || ch.code in 0x1CD0..0x1CFF

    private val independentVowelsIast = mapOf(
        'अ' to "a", 'आ' to "ā", 'इ' to "i", 'ई' to "ī", 'उ' to "u", 'ऊ' to "ū",
        'ऋ' to "ṛ", 'ॠ' to "ṝ", 'ऌ' to "ḷ", 'ॡ' to "ḹ",
        'ए' to "e", 'ऐ' to "ai", 'ओ' to "o", 'औ' to "au",
        'ऍ' to "ê", 'ऑ' to "ô",
    )

    private val independentVowelsIso = independentVowelsIast + mapOf(
        'ऋ' to "r̥", 'ॠ' to "r̥̄", 'ऌ' to "l̥", 'ॡ' to "l̥̄",
        'ए' to "ē", 'ओ' to "ō",
    )

    private val matrasIast = mapOf(
        'ा' to "ā", 'ि' to "i", 'ी' to "ī", 'ु' to "u", 'ू' to "ū",
        'ृ' to "ṛ", 'ॄ' to "ṝ", 'ॢ' to "ḷ", 'ॣ' to "ḹ",
        'े' to "e", 'ै' to "ai", 'ो' to "o", 'ौ' to "au",
        'ॅ' to "ê", 'ॉ' to "ô",
    )

    private val matrasIso = matrasIast + mapOf(
        'ृ' to "r̥", 'ॄ' to "r̥̄", 'ॢ' to "l̥", 'ॣ' to "l̥̄",
        'े' to "ē", 'ो' to "ō",
    )

    private val consonantsRoman = mapOf(
        'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'ङ' to "ṅ",
        'च' to "c", 'छ' to "ch", 'ज' to "j", 'झ' to "jh", 'ञ' to "ñ",
        'ट' to "ṭ", 'ठ' to "ṭh", 'ड' to "ḍ", 'ढ' to "ḍh", 'ण' to "ṇ",
        'त' to "t", 'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n",
        'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh", 'म' to "m",
        'य' to "y", 'र' to "r", 'ल' to "l", 'व' to "v", 'श' to "ś",
        'ष' to "ṣ", 'स' to "s", 'ह' to "h",
        'ळ' to "ḷ", 'क़' to "q", 'ख़' to "khh", 'ग़' to "ghh", 'ज़' to "z",
        'ड़' to "ṛ", 'ढ़' to "ṛh", 'फ़' to "f", 'य़' to "ẏ",
    )

    private val miscRoman = mapOf(
        'ं' to "ṁ",
        'ँ' to "m̐",
        'ः' to "ḥ",
        'ऽ' to "'",
        'ॐ' to "oṁ",
        '।' to " /",
        '॥' to " //",
        '०' to "0", '१' to "1", '२' to "2", '३' to "3", '४' to "4",
        '५' to "5", '६' to "6", '७' to "7", '८' to "8", '९' to "9",
    )

    private val baseOffsets = mapOf(
        ScriptOption.BENGALI to 0x0980 - 0x0900,
        ScriptOption.GURMUKHI to 0x0A00 - 0x0900,
        ScriptOption.GUJARATI to 0x0A80 - 0x0900,
        ScriptOption.ODIA to 0x0B00 - 0x0900,
        ScriptOption.TAMIL to 0x0B80 - 0x0900,
        ScriptOption.TELUGU to 0x0C00 - 0x0900,
        ScriptOption.KANNADA to 0x0C80 - 0x0900,
        ScriptOption.MALAYALAM to 0x0D00 - 0x0900,
    )

    private fun canonicalNfc(raw: String): String =
        Normalizer.normalize(raw.removePrefix("\uFEFF"), Normalizer.Form.NFC).trim()

    fun transliterateFromDevanagari(raw: String, target: ScriptOption): String {
        val text = canonicalNfc(raw)
        if (text.isEmpty() || target == ScriptOption.DEVANAGARI) return text
        return when (target) {
            ScriptOption.IAST -> toRoman(text, isoMode = false)
            ScriptOption.ISO_15919 -> toRoman(text, isoMode = true)
            else -> toBrahmicScript(text, target)
        }
    }

    /**
     * Converts Odia script (`U+0B00..U+0B7F`, e.g. Odia Bhagabata) cleanly to Devanagari
     * or any of the 11 supported target scripts. Preserves native text when [target] is [ScriptOption.ODIA].
     */
    fun transliterateFromOdia(raw: String, target: ScriptOption): String {
        val text = canonicalNfc(raw)
        if (text.isEmpty() || target == ScriptOption.ODIA) return text
        val deva = odiaToDevanagari(text)
        return if (target == ScriptOption.DEVANAGARI) {
            deva
        } else {
            transliterateFromDevanagari(deva, target)
        }
    }

    private fun odiaToDevanagari(text: String): String {
        val normalizedOm = text.replace("ଓଁ", "ॐ")
        val sb = StringBuilder(normalizedOm.length)
        for (ch in normalizedOm) {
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
                in '\u0B66'..'\u0B6F',
                -> sb.append((ch.code - 0x0200).toChar())
                '\u0B5F' -> sb.append('य')
                '\u0B5C' -> sb.append('\u095C')
                '\u0B5D' -> sb.append('\u095D')
                '\u0B71' -> sb.append('व')
                '\u0B56', '\u0B57' -> Unit
                else -> sb.append(ch)
            }
        }
        return canonicalNfc(sb.toString())
    }

    private fun toRoman(text: String, isoMode: Boolean): String {
        val vowels = if (isoMode) independentVowelsIso else independentVowelsIast
        val matras = if (isoMode) matrasIso else matrasIast
        val sb = StringBuilder(text.length * 2)
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            if (isVedicMark(ch)) {
                i++
                continue
            }
            val consonantBase = consonantsRoman[ch]
            if (consonantBase != null) {
                var effectiveBase = consonantBase
                var nextIdx = i + 1
                // Consume optional nukta
                if (nextIdx < text.length && text[nextIdx] == NUKTA) {
                    effectiveBase = when (ch) {
                        'क' -> "q"
                        'ख' -> "khh"
                        'ग' -> "ghh"
                        'ज' -> "z"
                        'ड' -> "ṛ"
                        'ढ' -> "ṛh"
                        'फ' -> "f"
                        else -> effectiveBase
                    }
                    nextIdx++
                }
                while (nextIdx < text.length && isVedicMark(text[nextIdx])) {
                    nextIdx++
                }
                sb.append(effectiveBase)
                if (nextIdx < text.length) {
                    val follower = text[nextIdx]
                    when {
                        follower == VIRAMA -> {
                            i = nextIdx + 1
                            continue
                        }
                        matras.containsKey(follower) -> {
                            sb.append(matras.getValue(follower))
                            i = nextIdx + 1
                            continue
                        }
                    }
                }
                sb.append('a')
                i = nextIdx
                continue
            }

            when {
                vowels.containsKey(ch) -> sb.append(vowels.getValue(ch))
                matras.containsKey(ch) -> sb.append(matras.getValue(ch))
                ch == 'ं' -> sb.append(if (isoMode) "ṁ" else "ṁ")
                miscRoman.containsKey(ch) -> sb.append(miscRoman.getValue(ch))
                ch == VIRAMA || ch == NUKTA -> Unit
                else -> sb.append(ch)
            }
            i++
        }
        return sb.toString()
            .replace("  ", " ")
            .trim()
    }

    private fun toBrahmicScript(text: String, target: ScriptOption): String {
        val offset = baseOffsets[target] ?: return text
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (isVedicMark(ch)) continue
            when {
                ch == '।' || ch == '॥' -> sb.append(ch)
                ch == 'ॐ' -> sb.append(
                    when (target) {
                        ScriptOption.ODIA -> "ଓଁ"
                        ScriptOption.BENGALI -> "ওঁ"
                        ScriptOption.GUJARATI -> "ૐ"
                        ScriptOption.TELUGU -> "ఓం"
                        ScriptOption.KANNADA -> "ಓಂ"
                        ScriptOption.MALAYALAM -> "ഓം"
                        ScriptOption.TAMIL -> "ஓம்"
                        ScriptOption.GURMUKHI -> "ੴ"
                        else -> "ॐ"
                    },
                )
                target == ScriptOption.BENGALI -> sb.append(mapDevanagariToBengali(ch, offset))
                target == ScriptOption.GURMUKHI -> sb.append(mapDevanagariToGurmukhi(ch, offset))
                target == ScriptOption.TAMIL -> sb.append(mapDevanagariToTamil(ch, offset))
                target == ScriptOption.ODIA -> sb.append(mapDevanagariToOdia(ch, offset))
                else -> sb.append(mapWithFallback(ch, offset))
            }
        }
        return canonicalNfc(sb.toString())
    }

    private fun mapWithFallback(ch: Char, offset: Int): Char {
        val candidate = (ch.code + offset).toChar()
        return if (ch.code in 0x0901..0x0963 || ch.code in 0x0966..0x096F) {
            if (Character.isDefined(candidate)) candidate else ch
        } else {
            ch
        }
    }

    private fun mapDevanagariToOdia(ch: Char, offset: Int): String = when (ch) {
        'व' -> "\u0B35" // Odia VA (distinguishes va from ba 'ବ')
        'ल' -> "\u0B32"
        'ळ' -> "\u0B33"
        else -> mapWithFallback(ch, offset).toString()
    }

    private fun mapDevanagariToBengali(ch: Char, offset: Int): String = when (ch) {
        'व' -> "\u09AC" // Bengali maps va -> ba ('ব') as Unicode Bengali block has no separate U+09B5
        'ळ' -> "\u09B2"
        else -> mapWithFallback(ch, offset).toString()
    }

    private fun mapDevanagariToGurmukhi(ch: Char, offset: Int): String = when (ch) {
        'ऋ' -> "ਰਿ"
        'ॠ' -> "ਰੀ"
        'ऌ' -> "ਲਿ"
        'ष' -> "ਸ਼"
        'श' -> "ਸ਼"
        'ऽ' -> "'"
        'ृ' -> "੍ਰਿ"
        'ॄ' -> "੍ਰੀ"
        else -> mapWithFallback(ch, offset).toString()
    }

    /** Tamil lacks aspirated/voiced consonant distinctions & vocalic R in core block. */
    private fun mapDevanagariToTamil(ch: Char, offset: Int): String = when (ch) {
        'ँ' -> "ம்"
        'ऋ' -> "ரி"
        'ॠ' -> "ரீ"
        'ऌ' -> "லி"
        'ख', 'ग', 'घ' -> "க"
        'छ', 'झ' -> "ச"
        'ज' -> "ஜ"
        'ठ', 'ड', 'ढ' -> "ட"
        'थ', 'द', 'ध' -> "த"
        'फ', 'ब', 'भ' -> "ப"
        'श' -> "ஶ"
        'ऽ' -> "'"
        'ृ' -> "்ரு"
        'ॄ' -> "்ரூ"
        else -> mapWithFallback(ch, offset).toString()
    }
}
