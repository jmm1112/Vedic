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
            "bphs", "brihat-parashara-hora-shastra" -> "brihat-parashara-hora-shastra"
            "bj", "brihat-jataka" -> "brihat-jataka"
            "vj", "vedanga-jyotisha" -> "vedanga-jyotisha"
            "rudra", "rudrashtadhyayi" -> "rudrashtadhyayi"
            "sukta", "vedic-suktas-mantras" -> "vedic-suktas-mantras"
            "svet", "shvetashvatara-upanishad" -> "shvetashvatara-upanishad"
            "chandogya", "chandogya-upanishad" -> "chandogya-upanishad"
            "aditya", "aditya-hridayam" -> "aditya-hridayam"
            "lalita", "lalita-sahasranama" -> "lalita-sahasranama"
            "shivatandava", "shiva-tandava-stotram" -> "shiva-tandava-stotram"
            "shankara", "adi-shankara-stotras" -> "adi-shankara-stotras"
            "gg", "gita-govinda" -> "gita-govinda"
            "avadhuta", "avadhuta-gita" -> "avadhuta-gita"
            "sankhya", "sankhya-karika" -> "sankhya-karika"
            "nyaya", "nyaya-sutras" -> "nyaya-sutras"
            "chanakya", "chanakya-niti" -> "chanakya-niti"
            "yajnavalkya", "yajnavalkya-smriti" -> "yajnavalkya-smriti"
            "vp", "vishnu-purana" -> "vishnu-purana"
            "sushruta", "sushruta-samhita" -> "sushruta-samhita"
            "hc", "hanuman-chalisa" -> "hanuman-chalisa"
            else -> prefix.ifBlank { fallbackScriptureId }
        }
    }
}
