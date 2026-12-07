package com.vedic.app.core.model

/**
 * Shared utility for resolving a canonical `vedic:<prefix>:<ref>` Passage URN back to its
 * authoritative scripture ID across Reader, Study, Notes, Search, and AI workflows.
 */
object PassageUrnResolver {

    fun scriptureIdFromUrn(urn: String, fallbackScriptureId: String = "bhagavad-gita"): String {
        val trimmed = urn.trim()
        if (!trimmed.startsWith("vedic:", ignoreCase = true)) {
            return fallbackScriptureId
        }
        val prefix = trimmed.substringAfter(':').substringBefore(':').lowercase()
        return when (prefix) {
            "bg", "bhagavad-gita" -> "bhagavad-gita"
            "rcm", "ramcharitmanas" -> "ramcharitmanas"
            "ob", "odia-bhagabata" -> "odia-bhagabata"
            "ag", "ashtavakra-gita" -> "ashtavakra-gita"
            "vc", "vivekachudamani" -> "vivekachudamani"
            "up", "principal-upanishads" -> "principal-upanishads"
            "sv", "samaveda-griffith" -> "samaveda-griffith"
            "mbh", "mahabharata-bhishma" -> "mahabharata-bhishma"
            "ram", "vr", "valmiki-ramayana" -> "valmiki-ramayana"
            "ro", "ramopakhyana" -> "ramopakhyana"
            "rv", "rigveda" -> "rigveda"
            "yv", "yajurveda" -> "yajurveda"
            "av", "atharvaveda" -> "atharvaveda"
            "ys", "pys", "yoga-sutras", "patanjali-yoga-sutras" -> "patanjali-yoga-sutras"
            "ms", "manu-smriti-contextual" -> "manu-smriti-contextual"
            "ps", "parashara-smriti" -> "parashara-smriti"
            "dm", "devi-mahatmyam" -> "devi-mahatmyam"
            "mp", "markandeya-purana" -> "markandeya-purana"
            "bp", "bhagavata-purana" -> "bhagavata-purana"
            "cs", "charaka-samhita" -> "charaka-samhita"
            "yvas", "yoga-vasishtha" -> "yoga-vasishtha"
            else -> prefix.ifBlank { fallbackScriptureId }
        }
    }
}
