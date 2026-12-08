package com.vedic.app.core.model

/**
 * Shared utility for resolving a canonical `vedic:<prefix>:<ref>` Passage URN back to its
 * authoritative scripture ID across Reader, Study, Notes, Search, and AI workflows.
 */
object PassageUrnResolver {

    private val PREFIX_TO_SCRIPTURE_ID: Map<String, String> = buildMap {
        fun register(scriptureId: String, vararg prefixes: String) {
            prefixes.forEach { put(it, scriptureId) }
        }
        register("bhagavad-gita", "bg", "bhagavad-gita")
        register("ramcharitmanas", "rcm", "ramcharitmanas")
        register("odia-bhagabata", "ob", "odia-bhagabata")
        register("ashtavakra-gita", "ag", "ashtavakra-gita")
        register("vivekachudamani", "vc", "vivekachudamani")
        register("principal-upanishads", "up", "principal-upanishads")
        register("samaveda-griffith", "sv", "samaveda-griffith")
        register("mahabharata-bhishma", "mbh", "mahabharata-bhishma")
        register("valmiki-ramayana", "ram", "vr", "valmiki-ramayana")
        register("ramopakhyana", "ro", "ramopakhyana")
        register("rigveda", "rv", "rigveda")
        register("yajurveda", "yv", "yajurveda")
        register("atharvaveda", "av", "atharvaveda")
        register("patanjali-yoga-sutras", "ys", "pys", "yoga-sutras", "patanjali-yoga-sutras")
        register("manu-smriti-contextual", "ms", "manu-smriti-contextual")
        register("parashara-smriti", "ps", "parashara-smriti")
        register("devi-mahatmyam", "dm", "devi-mahatmyam")
        register("markandeya-purana", "mp", "markandeya-purana")
        register("bhagavata-purana", "bp", "bhagavata-purana")
        register("charaka-samhita", "cs", "charaka-samhita")
        register("yoga-vasishtha", "yvas", "yoga-vasishtha")
        register("brihat-parashara-hora-shastra", "bphs", "brihat-parashara-hora-shastra")
        register("brihat-jataka", "bj", "brihat-jataka")
        register("vedanga-jyotisha", "vj", "vedanga-jyotisha")
        register("rudrashtadhyayi", "rudra", "rudrashtadhyayi")
        register("vedic-suktas-mantras", "sukta", "vedic-suktas-mantras")
        register("shvetashvatara-upanishad", "svet", "shvetashvatara-upanishad")
        register("chandogya-upanishad", "chandogya", "chandogya-upanishad")
        register("aditya-hridayam", "aditya", "aditya-hridayam")
        register("lalita-sahasranama", "lalita", "lalita-sahasranama")
        register("shiva-tandava-stotram", "shivatandava", "shiva-tandava-stotram")
        register("adi-shankara-stotras", "shankara", "adi-shankara-stotras")
        register("gita-govinda", "gg", "gita-govinda")
        register("avadhuta-gita", "avadhuta", "avadhuta-gita")
        register("sankhya-karika", "sankhya", "sankhya-karika")
        register("nyaya-sutras", "nyaya", "nyaya-sutras")
        register("chanakya-niti", "chanakya", "chanakya-niti")
        register("yajnavalkya-smriti", "yajnavalkya", "yajnavalkya-smriti")
        register("vishnu-purana", "vp", "vishnu-purana")
        register("sushruta-samhita", "sushruta", "sushruta-samhita")
        register("hanuman-chalisa", "hc", "hanuman-chalisa")
    }

    fun scriptureIdFromUrn(urn: String, fallbackScriptureId: String = "bhagavad-gita"): String {
        val trimmed = urn.trim()
        if (!trimmed.startsWith("vedic:", ignoreCase = true)) {
            return fallbackScriptureId
        }
        val prefix = trimmed.substringAfter(':').substringBefore(':').lowercase()
        return PREFIX_TO_SCRIPTURE_ID[prefix] ?: prefix.ifBlank { fallbackScriptureId }
    }
}
