package com.vedic.app.data.scripture

import com.vedic.app.core.localisation.IndicTransliterator
import com.vedic.app.core.model.LanguageCoverageEntry
import com.vedic.app.core.model.LanguageCoverageStatus
import com.vedic.app.core.model.LanguagePreferences
import com.vedic.app.core.model.ScriptOption

/**
 * Dynamically resolves real offline language, translation, transliteration, explanation, AI, and
 * audio coverage for any scripture/passage based on the user's 7-way [LanguagePreferences].
 *
 * Strictly distinguishes verified translations from script transliterations so users are never
 * misled into treating transliterated Sanskrit as a human translation.
 */
object LanguageCoverageResolver {

    private val supportedUiLocales = setOf("en", "hi", "or")

    fun languageDisplayName(code: String): String = when (code.lowercase()) {
        "en" -> "English"
        "sa" -> "Sanskrit (संस्कृतम्)"
        "or" -> "Odia (ଓଡ଼ିଆ)"
        "hi" -> "Hindi (हिन्दी)"
        "bn" -> "Bengali (বাংলা)"
        "gu" -> "Gujarati (ગુજરાતી)"
        "te" -> "Telugu (తెలుగు)"
        "kn" -> "Kannada (ಕನ್ನಡ)"
        "ml" -> "Malayalam (മലയാളം)"
        "ta" -> "Tamil (தமிழ்)"
        "mr" -> "Marathi (मराठी)"
        "pa" -> "Punjabi (ਪੰਜਾਬੀ)"
        "awa" -> "Awadhi (अवधी)"
        else -> code.uppercase()
    }

    fun scriptForLanguageCode(code: String): ScriptOption? = when (code.lowercase()) {
        "sa", "hi", "mr", "awa" -> ScriptOption.DEVANAGARI
        "or" -> ScriptOption.ODIA
        "bn" -> ScriptOption.BENGALI
        "gu" -> ScriptOption.GUJARATI
        "te" -> ScriptOption.TELUGU
        "kn" -> ScriptOption.KANNADA
        "ml" -> ScriptOption.MALAYALAM
        "ta" -> ScriptOption.TAMIL
        "pa" -> ScriptOption.GURMUKHI
        else -> null
    }

    /**
     * Validates that the Indic transliterator cleanly transforms a canonical Sanskrit probe
     * without producing replacement glyphs (`\uFFFD`).
     */
    fun validateScriptTransliterationHealth(script: ScriptOption): Boolean {
        if (script == ScriptOption.DEVANAGARI) return true
        val probe = "धर्मक्षेत्रे कुरुक्षेत्रे समवेता युयुत्सवः"
        val converted = IndicTransliterator.transliterateFromDevanagari(probe, script)
        return converted.isNotBlank() && !converted.contains('\uFFFD')
    }

    fun resolveForPassage(
        scripture: ScriptureDetailModel?,
        passage: PassageStudyModel,
        prefs: LanguagePreferences,
    ): List<LanguageCoverageEntry> {
        val availableLangs = passage.translations.map { it.languageCode.lowercase() }.toSet()
        val sourceLang = scripture?.primaryLanguageCode?.lowercase() ?: "sa"
        val sourceScript = scripture?.primaryScriptCode ?: "Deva"
        val isDevanagariSource = sourceScript.equals("Deva", ignoreCase = true)
        val isOdiaSource = sourceScript.equals("Orya", ignoreCase = true)

        val entries = mutableListOf<LanguageCoverageEntry>()

        // 1. Original Display Script
        val displayScript = ScriptOption.fromCode(prefs.originalDisplayScriptCode)
        val scriptHealthy = validateScriptTransliterationHealth(displayScript)
        entries += LanguageCoverageEntry(
            roleLabel = "Original Script",
            languageCode = sourceLang,
            languageName = "${displayScript.displayName} (${displayScript.nativeLabel})",
            scriptCode = displayScript.code,
            status = when {
                !scriptHealthy -> LanguageCoverageStatus.FONT_OR_RENDERING_ISSUE
                !isDevanagariSource && displayScript != ScriptOption.DEVANAGARI -> LanguageCoverageStatus.PARTIALLY_AVAILABLE
                else -> LanguageCoverageStatus.AVAILABLE_OFFLINE
            },
            isTransliterationOnly = isDevanagariSource && displayScript.isTransliteratedFromDevanagari,
            detail = when {
                !scriptHealthy -> "Script shaping check flagged an issue for ${displayScript.displayName}."
                !isDevanagariSource -> "Displayed in source script ($sourceScript · ${languageDisplayName(sourceLang)})."
                displayScript == ScriptOption.DEVANAGARI -> "Original Devanagari source text preserved offline."
                else -> "Offline script transliteration from Devanagari (script conversion, not a translation)."
            },
        )

        // 2. Primary Translation Language
        val primaryCode = prefs.primaryTranslationLanguageCode.lowercase()
        entries += resolveTranslationLanguageEntry(
            roleLabel = "Primary Translation",
            languageCode = primaryCode,
            sourceLang = sourceLang,
            isDevanagariSource = isDevanagariSource,
            isOdiaSource = isOdiaSource,
            availableTranslationLangs = availableLangs,
        )

        // 3. Secondary Translation Languages (dynamically covers ALL user-selected secondary languages)
        prefs.secondaryTranslationLanguageCodes
            .map { it.lowercase() }
            .distinct()
            .filter { it != primaryCode }
            .forEach { secCode ->
                entries += resolveTranslationLanguageEntry(
                    roleLabel = "Secondary Language",
                    languageCode = secCode,
                    sourceLang = sourceLang,
                    isDevanagariSource = isDevanagariSource,
                    isOdiaSource = isOdiaSource,
                    availableTranslationLangs = availableLangs,
                )
            }

        // 4. Explanation Language
        val expCode = prefs.explanationLanguageCode.lowercase()
        val hasHindiGlossaryOffline = expCode == "hi" && (isDevanagariSource || isOdiaSource)
        entries += LanguageCoverageEntry(
            roleLabel = "Explanation Language",
            languageCode = expCode,
            languageName = languageDisplayName(expCode),
            status = when {
                expCode in availableLangs || expCode == sourceLang -> LanguageCoverageStatus.AVAILABLE_OFFLINE
                else -> LanguageCoverageStatus.PARTIALLY_AVAILABLE
            },
            detail = when {
                expCode in availableLangs || expCode == sourceLang ->
                    "Grounded offline study notes available using verified ${languageDisplayName(expCode)} text."
                hasHindiGlossaryOffline ->
                    "Offline Hindi word-by-word glossary (शब्दार्थ) & Hindi study summary available across all 41 scriptures; optional AI insight available when configured."
                else ->
                    "No verified offline commentary in ${languageDisplayName(expCode)} yet; clearly labeled AI study assistance available when configured."
            },
        )

        // 5. Audio / Chanting Language
        val audioCode = prefs.audioLanguageCode.lowercase()
        entries += LanguageCoverageEntry(
            roleLabel = "Audio / Chanting",
            languageCode = audioCode,
            languageName = languageDisplayName(audioCode),
            status = if (audioCode == sourceLang || audioCode in availableLangs) {
                LanguageCoverageStatus.AVAILABLE_OFFLINE
            } else {
                LanguageCoverageStatus.PARTIALLY_AVAILABLE
            },
            detail = if (audioCode == sourceLang) {
                "On-device TTS recitation reads original ${languageDisplayName(sourceLang)} text."
            } else if (audioCode in availableLangs) {
                "On-device TTS reads verified ${languageDisplayName(audioCode)} translation."
            } else {
                "Falls back to original ${languageDisplayName(sourceLang)} text because no ${languageDisplayName(audioCode)} translation is installed for this passage."
            },
        )

        return entries
    }

    fun resolveGlobalLanguageMatrix(
        prefs: LanguagePreferences,
        installedScriptures: List<ScriptureDetailModel>,
        installedTranslationLangs: Set<String>,
    ): List<LanguageCoverageEntry> {
        val entries = mutableListOf<LanguageCoverageEntry>()

        val uiCode = prefs.uiLanguageCode.lowercase()
        entries += LanguageCoverageEntry(
            roleLabel = "App Interface",
            languageCode = uiCode,
            languageName = languageDisplayName(uiCode),
            status = if (uiCode in supportedUiLocales) {
                LanguageCoverageStatus.AVAILABLE_OFFLINE
            } else {
                LanguageCoverageStatus.PARTIALLY_AVAILABLE
            },
            detail = if (uiCode in supportedUiLocales) {
                "Full localized navigation & labels bundled offline."
            } else {
                "Falls back to English UI strings where translations are not yet bundled."
            },
        )

        val script = ScriptOption.fromCode(prefs.originalDisplayScriptCode)
        val healthy = validateScriptTransliterationHealth(script)
        entries += LanguageCoverageEntry(
            roleLabel = "Script Rendering",
            languageCode = "sa",
            languageName = "${script.displayName} (${script.nativeLabel})",
            scriptCode = script.code,
            status = if (healthy) LanguageCoverageStatus.AVAILABLE_OFFLINE else LanguageCoverageStatus.FONT_OR_RENDERING_ISSUE,
            isTransliterationOnly = script.isTransliteratedFromDevanagari,
            detail = if (healthy) {
                "11-script offline Indic transliteration active for Devanagari scriptures."
            } else {
                "Unicode rendering check encountered unexpected characters."
            },
        )

        val allLangs = buildList {
            add("Primary Translation" to prefs.primaryTranslationLanguageCode.lowercase())
            prefs.secondaryTranslationLanguageCodes.map { it.lowercase() }.distinct()
                .filter { it != prefs.primaryTranslationLanguageCode.lowercase() }
                .forEach { add("Secondary Language" to it) }
        }
        val primaryScriptureLangs = installedScriptures.map { it.primaryLanguageCode.lowercase() }.toSet()
        allLangs.forEach { (role, code) ->
            val translatedScripturesCount = installedScriptures.count { sc ->
                sc.availableTranslationLanguages.any { it.equals(code, ignoreCase = true) } ||
                    sc.primaryLanguageCode.equals(code, ignoreCase = true)
            }
            val hasDirect = code in installedTranslationLangs || code in primaryScriptureLangs
            val hasOfflineHindiSupport = code == "hi" && !hasDirect &&
                installedScriptures.any { it.primaryScriptCode.equals("Deva", ignoreCase = true) || it.primaryScriptCode.equals("Orya", ignoreCase = true) }
            val translitScript = scriptForLanguageCode(code)
            val totalInstalled = installedScriptures.size
            entries += LanguageCoverageEntry(
                roleLabel = role,
                languageCode = code,
                languageName = languageDisplayName(code),
                scriptCode = translitScript?.code,
                status = when {
                    hasDirect -> LanguageCoverageStatus.AVAILABLE_OFFLINE
                    hasOfflineHindiSupport -> LanguageCoverageStatus.PARTIALLY_AVAILABLE
                    translitScript != null && translitScript != ScriptOption.DEVANAGARI -> LanguageCoverageStatus.TRANSLATION_NOT_VERIFIED
                    else -> LanguageCoverageStatus.NOT_YET_AVAILABLE
                },
                isTransliterationOnly = !hasDirect && !hasOfflineHindiSupport && translitScript != null && translitScript != ScriptOption.DEVANAGARI,
                detail = when {
                    code == "hi" && hasDirect ->
                        "Verified Hindi translations in $translatedScripturesCount scripture(s) (${totalInstalled} total with Devanagari script & offline Hindi word-by-word meanings)."
                    hasOfflineHindiSupport ->
                        "Devanagari scripture text and offline Hindi word-by-word meanings (शब्दार्थ) are installed offline across $totalInstalled scripture(s); full verse Hindi translations syncing."
                    hasDirect ->
                        "Verified offline text installed in $translatedScripturesCount of $totalInstalled bundled scripture(s)."
                    translitScript != null && translitScript != ScriptOption.DEVANAGARI ->
                        "Script transliteration in ${translitScript.displayName} is available offline; verified PD human translation is not yet bundled."
                    else -> "No verified offline translation pack installed yet."
                },
            )
        }

        val aiCode = prefs.aiResponseLanguageCode.lowercase()
        entries += LanguageCoverageEntry(
            roleLabel = "AI Response Language",
            languageCode = aiCode,
            languageName = languageDisplayName(aiCode),
            status = LanguageCoverageStatus.AVAILABLE_ONLINE,
            detail = "Vedic AI instructs your configured local or cloud model to respond in ${languageDisplayName(aiCode)}.",
        )

        return entries
    }

    private fun resolveTranslationLanguageEntry(
        roleLabel: String,
        languageCode: String,
        sourceLang: String,
        isDevanagariSource: Boolean,
        isOdiaSource: Boolean,
        availableTranslationLangs: Set<String>,
    ): LanguageCoverageEntry {
        val displayName = languageDisplayName(languageCode)
        val hasVerifiedTranslation = languageCode in availableTranslationLangs
        val isNativeSourceLanguage = languageCode == sourceLang
        val scriptOption = scriptForLanguageCode(languageCode)
        val canTransliterate = (isDevanagariSource && scriptOption != null && scriptOption != ScriptOption.DEVANAGARI) ||
            (isOdiaSource && scriptOption != null && scriptOption != ScriptOption.ODIA)
        val isHindiAwadhiDirectDeva = languageCode == "hi" && sourceLang == "awa" && isDevanagariSource
        val isHindiSanskritWithGlossary = languageCode == "hi" && isDevanagariSource && !hasVerifiedTranslation

        return when {
            hasVerifiedTranslation -> LanguageCoverageEntry(
                roleLabel = roleLabel,
                languageCode = languageCode,
                languageName = displayName,
                scriptCode = scriptOption?.code,
                status = LanguageCoverageStatus.AVAILABLE_OFFLINE,
                isTransliterationOnly = false,
                detail = "Verified offline translation available for this passage.",
            )
            isNativeSourceLanguage -> LanguageCoverageEntry(
                roleLabel = roleLabel,
                languageCode = languageCode,
                languageName = displayName,
                scriptCode = scriptOption?.code,
                status = LanguageCoverageStatus.AVAILABLE_OFFLINE,
                isTransliterationOnly = false,
                detail = "Passage is natively authored in $displayName.",
            )
            isHindiAwadhiDirectDeva -> LanguageCoverageEntry(
                roleLabel = roleLabel,
                languageCode = languageCode,
                languageName = displayName,
                scriptCode = ScriptOption.DEVANAGARI.code,
                status = LanguageCoverageStatus.PARTIALLY_AVAILABLE,
                isTransliterationOnly = false,
                detail = "Original Awadhi Devanagari text & offline Hindi word-by-word glossary are available offline; a separate Khari-Boli Hindi bhavarth is not bundled.",
            )
            isHindiSanskritWithGlossary -> LanguageCoverageEntry(
                roleLabel = roleLabel,
                languageCode = languageCode,
                languageName = displayName,
                scriptCode = ScriptOption.DEVANAGARI.code,
                status = LanguageCoverageStatus.TRANSLATION_NOT_VERIFIED,
                isTransliterationOnly = false,
                detail = "No verified offline Hindi prose translation is bundled for this passage yet. Original Devanagari text and offline Hindi word-by-word meanings (शब्दार्थ) are available.",
            )
            canTransliterate -> LanguageCoverageEntry(
                roleLabel = roleLabel,
                languageCode = languageCode,
                languageName = displayName,
                scriptCode = scriptOption.code,
                status = LanguageCoverageStatus.TRANSLATION_NOT_VERIFIED,
                isTransliterationOnly = true,
                detail = "No verified offline $displayName translation is bundled for this passage yet. Original script transliteration in ${scriptOption.displayName} is shown separately (not a translation).",
            )
            else -> LanguageCoverageEntry(
                roleLabel = roleLabel,
                languageCode = languageCode,
                languageName = displayName,
                scriptCode = scriptOption?.code,
                status = LanguageCoverageStatus.NOT_YET_AVAILABLE,
                isTransliterationOnly = false,
                detail = "No verified offline $displayName translation is installed for this passage yet.",
            )
        }
    }
}
