package com.vedic.app.core.model

/**
 * Authoritative catalog of languages supported across Vedic's reading, translation,
 * explanation, audio, and strict AI response roles.
 */
data class VedicLanguageSpec(
    val code: String,
    val englishName: String,
    val nativeLabel: String,
    val scriptHint: String,
    val isUiLocalized: Boolean = false,
) {
    val promptDisplayName: String
        get() = if (code.equals("en", ignoreCase = true)) {
            "English"
        } else {
            "$englishName ($nativeLabel)"
        }

    val chipLabel: String
        get() = if (code.equals("en", ignoreCase = true)) {
            "English"
        } else {
            "$englishName · $nativeLabel"
        }
}

object VedicLanguageCatalog {

    val all: List<VedicLanguageSpec> = listOf(
        VedicLanguageSpec("en", "English", "English", "Latin script", isUiLocalized = true),
        VedicLanguageSpec("hi", "Hindi", "हिन्दी", "Devanagari script", isUiLocalized = true),
        VedicLanguageSpec("or", "Odia", "ଓଡ଼ିଆ", "Odia script", isUiLocalized = true),
        VedicLanguageSpec("sa", "Sanskrit", "संस्कृतम्", "Devanagari script"),
        VedicLanguageSpec("bn", "Bengali", "বাংলা", "Bengali script"),
        VedicLanguageSpec("gu", "Gujarati", "ગુજરાતી", "Gujarati script"),
        VedicLanguageSpec("mr", "Marathi", "मराठी", "Devanagari script"),
        VedicLanguageSpec("ta", "Tamil", "தமிழ்", "Tamil script"),
        VedicLanguageSpec("te", "Telugu", "తెలుగు", "Telugu script"),
        VedicLanguageSpec("kn", "Kannada", "ಕನ್ನಡ", "Kannada script"),
        VedicLanguageSpec("ml", "Malayalam", "മലയാളം", "Malayalam script"),
        VedicLanguageSpec("pa", "Punjabi", "ਪੰਜਾਬੀ", "Gurmukhi script"),
    )

    val uiSupported: List<VedicLanguageSpec> = all.filter { it.isUiLocalized }

    val audioSupported: List<VedicLanguageSpec> = all.filter {
        it.code in setOf("sa", "en", "hi", "or", "bn", "gu", "mr", "ta", "te", "kn", "ml", "pa")
    }

    fun findByCode(code: String?): VedicLanguageSpec {
        val normalized = code.orEmpty().trim().lowercase()
        return all.firstOrNull { it.code == normalized } ?: all.first()
    }

    fun promptNameForCode(code: String?): String = findByCode(code).promptDisplayName

    /**
     * Generates an unambiguous, strict output-language rule for LLM system and user prompts
     * so non-English selections (e.g. Odia, Hindi, Bengali, Tamil, Sanskrit) are strictly obeyed
     * even when the user types their question in English or Hinglish.
     */
    fun buildStrictAiLanguageDirective(languageCodeOrName: String): String {
        val trimmed = languageCodeOrName.trim()
        val matched = all.firstOrNull {
            it.code.equals(trimmed, ignoreCase = true) ||
                it.englishName.equals(trimmed, ignoreCase = true) ||
                trimmed.startsWith(it.englishName, ignoreCase = true)
        }
        if (matched != null && matched.code == "en") {
            return "MANDATORY OUTPUT LANGUAGE: Write your entire response in clear, natural English (preserving authentic Sanskrit verse quotes/terms where relevant)."
        }
        val targetLabel = matched?.promptDisplayName ?: trimmed.ifBlank { "English" }
        val scriptNote = matched?.let { " using authentic ${it.scriptHint}" } ?: ""
        return "MANDATORY OUTPUT LANGUAGE (STRICT): You MUST write your ENTIRE response strictly in $targetLabel$scriptNote — including all headings, explanations, bullet points, summaries, and practical examples — even if the user wrote their question in English or another language. Do NOT reply in English. Keep only original Sanskrit scripture quotes, verse citations (e.g. Bhagavad Gita 2.47), and technical Sanskrit terms intact alongside your $targetLabel explanation."
    }
}
