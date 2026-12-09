package com.vedic.app.data.scripture

import com.vedic.app.core.database.corpus.CorpusDao
import com.vedic.app.core.database.corpus.ExplanationEntity
import com.vedic.app.core.model.ExplanationClassification
import com.vedic.app.core.model.hierarchyProfile
import javax.inject.Inject
import javax.inject.Singleton

enum class ExplanationSectionKind(
    val dbKey: String,
    val displayTitle: String,
) {
    SIMPLE_EXPLANATION("SIMPLE_MEANING", "Simple Explanation"),
    REAL_LIFE_APPLICATION("PRACTICAL_EXAMPLES", "Real-Life Application"),
    KEY_PHILOSOPHICAL_THEMES("DETAILED_EXPLANATION", "Key Philosophical Themes"),
    CHAPTER_CONTEXT("CHAPTER_CONTEXT", "Section & Narrative Context"),
    HISTORICAL_TEXTUAL_CONTEXT("HISTORICAL_CONTEXT", "Historical & Textual Context"),
}

data class ResolvedExplanationSection(
    val kind: ExplanationSectionKind,
    val isAvailable: Boolean,
    val body: String? = null,
    val classification: ExplanationClassification? = null,
    val provenanceLabel: String,
    val sourceDetail: String? = null,
    val unavailableReason: String? = null,
    val aiPromptSuggestion: String? = null,
)

/**
 * Multi-layered, zero-fabrication scripture explanation resolver:
 * 1. Offline database `explanations` table (curated editorial/scholarly records first, then
 *    clearly labeled locally cached AI explanations with model provenance).
 * 2. Deterministic passage-grounded synthesis strictly derived from verified passage translations,
 *    word meanings, commentaries, section metadata, and edition provenance.
 * 3. Honest unavailable state with actionable next steps (Ask Vedic AI or write personal note).
 */
@Singleton
class ScriptureExplanationResolver @Inject constructor(
    private val corpusDao: CorpusDao,
) {
    suspend fun resolveAllForPassage(
        scripture: ScriptureDetailModel?,
        section: SectionSummaryModel?,
        passage: PassageStudyModel,
        preferredLanguageCode: String,
    ): Map<ExplanationSectionKind, ResolvedExplanationSection> {
        val dbExplanations = corpusDao.getExplanationsForVerse(passage.passageUrn)
        return ExplanationSectionKind.entries.associateWith { kind ->
            resolveSection(
                kind = kind,
                scripture = scripture,
                section = section,
                passage = passage,
                preferredLanguageCode = preferredLanguageCode.lowercase(),
                dbExplanations = dbExplanations,
            )
        }
    }

    suspend fun cacheAiExplanation(
        passageUrn: String,
        languageCode: String,
        kind: ExplanationSectionKind,
        body: String,
        modelId: String,
    ) {
        val entity = ExplanationEntity(
            id = "$passageUrn:exp:${languageCode.lowercase()}:${kind.dbKey}:ai",
            passageUrn = passageUrn,
            languageCode = languageCode.lowercase(),
            sectionType = kind.dbKey,
            classification = ExplanationClassification.AI_GENERATED.name,
            body = body.trim(),
            modelId = modelId,
            generatedAtEpochMs = System.currentTimeMillis(),
        )
        corpusDao.upsertExplanations(listOf(entity))
    }

    suspend fun getCachedAiTranslation(
        passageUrn: String,
        languageCode: String,
    ): String? {
        val targetSection = "TRANSLATION_${languageCode.lowercase()}"
        return corpusDao.getExplanationsForVerse(passageUrn)
            .firstOrNull { it.sectionType.equals(targetSection, ignoreCase = true) && it.body.isNotBlank() }
            ?.body
    }

    suspend fun cacheAiTranslation(
        passageUrn: String,
        languageCode: String,
        translatedText: String,
        modelId: String,
    ) {
        val lang = languageCode.lowercase()
        val sectionKey = "TRANSLATION_$lang"
        corpusDao.upsertExplanations(
            listOf(
                ExplanationEntity(
                    id = "$passageUrn:tr:$lang:ai",
                    passageUrn = passageUrn,
                    languageCode = lang,
                    sectionType = sectionKey,
                    classification = ExplanationClassification.AI_GENERATED.name,
                    body = translatedText.trim(),
                    modelId = modelId,
                    generatedAtEpochMs = System.currentTimeMillis(),
                ),
            ),
        )
    }

    suspend fun getCachedAiWordMeanings(
        passageUrn: String,
        languageCode: String,
    ): List<WordMeaningToken> {
        val preferredSection = "WORD_MEANING_${languageCode.lowercase()}"
        val all = corpusDao.getExplanationsForVerse(passageUrn)
        val raw = all.firstOrNull {
            it.sectionType.equals(preferredSection, ignoreCase = true) && it.body.isNotBlank()
        }?.body ?: all.firstOrNull {
            it.sectionType.startsWith("WORD_MEANING_", ignoreCase = true) && it.body.isNotBlank()
        }?.body
        return WordMeaningParser.parse(raw)
    }

    suspend fun cacheStructuredInsights(
        passageUrn: String,
        languageCode: String,
        sections: Map<ExplanationSectionKind, String>,
        translationLanguageCode: String?,
        translatedText: String?,
        modelId: String,
        wordMeaningsRaw: String? = null,
    ) {
        val now = System.currentTimeMillis()
        val lang = languageCode.lowercase()
        val entities = mutableListOf<ExplanationEntity>()
        sections.forEach { (kind, text) ->
            val clean = text.trim()
            if (clean.isNotBlank()) {
                entities += ExplanationEntity(
                    id = "$passageUrn:exp:$lang:${kind.dbKey}:ai",
                    passageUrn = passageUrn,
                    languageCode = lang,
                    sectionType = kind.dbKey,
                    classification = ExplanationClassification.AI_GENERATED.name,
                    body = clean,
                    modelId = modelId,
                    generatedAtEpochMs = now,
                )
            }
        }
        if (!translationLanguageCode.isNullOrBlank() && !translatedText.isNullOrBlank()) {
            val trLang = translationLanguageCode.lowercase()
            entities += ExplanationEntity(
                id = "$passageUrn:tr:$trLang:ai",
                passageUrn = passageUrn,
                languageCode = trLang,
                sectionType = "TRANSLATION_$trLang",
                classification = ExplanationClassification.AI_GENERATED.name,
                body = translatedText.trim(),
                modelId = modelId,
                generatedAtEpochMs = now,
            )
        }
        if (!wordMeaningsRaw.isNullOrBlank() && WordMeaningParser.parse(wordMeaningsRaw).isNotEmpty()) {
            entities += ExplanationEntity(
                id = "$passageUrn:wm:$lang:ai",
                passageUrn = passageUrn,
                languageCode = lang,
                sectionType = "WORD_MEANING_$lang",
                classification = ExplanationClassification.AI_GENERATED.name,
                body = wordMeaningsRaw.trim(),
                modelId = modelId,
                generatedAtEpochMs = now,
            )
        }
        if (entities.isNotEmpty()) {
            corpusDao.upsertExplanations(entities)
        }
    }

    internal fun resolveSection(
        kind: ExplanationSectionKind,
        scripture: ScriptureDetailModel?,
        section: SectionSummaryModel?,
        passage: PassageStudyModel,
        preferredLanguageCode: String,
        dbExplanations: List<ExplanationEntity>,
    ): ResolvedExplanationSection {
        val matchingDb = dbExplanations.filter { it.sectionType.equals(kind.dbKey, ignoreCase = true) }

        // Layer 1A: Curated / Verified offline record in preferred language or English
        val curated = matchingDb
            .filter { !it.classification.equals(ExplanationClassification.AI_GENERATED.name, ignoreCase = true) }
            .let { list ->
                list.firstOrNull { it.languageCode.equals(preferredLanguageCode, ignoreCase = true) }
                    ?: list.firstOrNull { it.languageCode.equals("en", ignoreCase = true) }
                    ?: list.firstOrNull()
            }
        if (curated != null && curated.body.isNotBlank()) {
            val cls = runCatching { ExplanationClassification.valueOf(curated.classification) }
                .getOrDefault(ExplanationClassification.EDITORIAL)
            return ResolvedExplanationSection(
                kind = kind,
                isAvailable = true,
                body = curated.body,
                classification = cls,
                provenanceLabel = provenanceTitleFor(cls),
                sourceDetail = "Offline corpus record (${LanguageCoverageResolver.languageDisplayName(curated.languageCode)})",
            )
        }

        // Layer 1B: Locally cached AI-generated explanation (clearly labeled!)
        val cachedAi = matchingDb
            .filter { it.classification.equals(ExplanationClassification.AI_GENERATED.name, ignoreCase = true) }
            .let { list ->
                list.firstOrNull { it.languageCode.equals(preferredLanguageCode, ignoreCase = true) }
                    ?: list.firstOrNull()
            }
        if (cachedAi != null && cachedAi.body.isNotBlank()) {
            return ResolvedExplanationSection(
                kind = kind,
                isAvailable = true,
                body = cachedAi.body,
                classification = ExplanationClassification.AI_GENERATED,
                provenanceLabel = "AI-Generated Explanation (Cached Locally)",
                sourceDetail = cachedAi.modelId?.let { "Model: $it" } ?: "Generated via Vedic AI",
            )
        }

        // Layer 2: Passage-grounded derivation from verified corpus fields (no fabricated content)
        return when (kind) {
            ExplanationSectionKind.SIMPLE_EXPLANATION -> buildSimpleExplanation(scripture, passage, preferredLanguageCode)
            ExplanationSectionKind.KEY_PHILOSOPHICAL_THEMES -> buildPhilosophicalThemes(scripture, passage, preferredLanguageCode)
            ExplanationSectionKind.CHAPTER_CONTEXT -> buildChapterContext(scripture, section, passage, preferredLanguageCode)
            ExplanationSectionKind.HISTORICAL_TEXTUAL_CONTEXT -> buildHistoricalTextualContext(scripture, passage, preferredLanguageCode)
            ExplanationSectionKind.REAL_LIFE_APPLICATION -> buildRealLifeApplicationUnavailable(scripture, passage, preferredLanguageCode)
        }
    }

    private fun buildSimpleExplanation(
        scripture: ScriptureDetailModel?,
        passage: PassageStudyModel,
        preferredLang: String,
    ): ResolvedExplanationSection {
        val isHindi = preferredLang.equals("hi", ignoreCase = true)
        val matchedTranslation = passage.translations.firstOrNull {
            it.languageCode.equals(preferredLang, ignoreCase = true)
        } ?: passage.translations.firstOrNull { it.languageCode.equals("en", ignoreCase = true) }
            ?: passage.translations.firstOrNull()
        val glossTokens = if (isHindi) {
            OfflineWordMeaningResolver.extractForPassage(
                passage = passage,
                scripture = scripture,
                targetLanguageCode = "hi",
            )
        } else {
            passage.wordTokens
        }

        if (matchedTranslation == null && glossTokens.isEmpty()) {
            val langName = LanguageCoverageResolver.languageDisplayName(preferredLang)
            return ResolvedExplanationSection(
                kind = ExplanationSectionKind.SIMPLE_EXPLANATION,
                isAvailable = false,
                provenanceLabel = if (isHindi) "ऑफ़लाइन व्याख्या अभी उपलब्ध नहीं" else "Explanation Not Yet Available Offline",
                unavailableReason = if (isHindi) {
                    "${scripture?.originalTitle ?: scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} के लिए सत्यापित हिन्दी अनुवाद या शब्दार्थ अभी ऑफ़लाइन संकलित नहीं है।"
                } else {
                    "No verified $langName translation or word-by-word gloss is bundled for ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} yet."
                },
                aiPromptSuggestion = if (isHindi) {
                    "${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} (${passage.passageUrn}) का सरल एवं प्रामाणिक हिन्दी भावार्थ बताइए।"
                } else {
                    "Provide a clear, beginner-friendly simple explanation of ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} (${passage.passageUrn}) grounded strictly in the original text."
                },
            )
        }

        val text = buildString {
            if (isHindi) {
                if (!passage.speaker.isNullOrBlank()) {
                    append("वक्ता: ${passage.speaker}। ")
                }
                if (matchedTranslation != null) {
                    if (!matchedTranslation.languageCode.equals("hi", ignoreCase = true)) {
                        append("[अंग्रेज़ी सन्दर्भ अनुवाद · ${matchedTranslation.translatorName}]: ")
                    }
                    append(matchedTranslation.text.trim())
                }
                if (glossTokens.isNotEmpty()) {
                    val glossaryPreview = glossTokens.take(5).joinToString("; ") {
                        "${it.sanskritTerm} — ${it.meaning}"
                    }
                    if (isNotEmpty()) append("\n\n")
                    append("मुख्य संस्कृत/मूल शब्दार्थ: $glossaryPreview।")
                }
            } else {
                if (!passage.speaker.isNullOrBlank()) {
                    append("Spoken by ${passage.speaker}. ")
                }
                if (matchedTranslation != null) {
                    append(matchedTranslation.text.trim())
                }
                if (glossTokens.isNotEmpty()) {
                    val glossaryPreview = glossTokens.take(5).joinToString("; ") {
                        "${it.sanskritTerm} (${it.meaning})"
                    }
                    if (isNotEmpty()) append("\n\n")
                    append("Key terms in this passage: $glossaryPreview.")
                }
            }
        }

        return ResolvedExplanationSection(
            kind = ExplanationSectionKind.SIMPLE_EXPLANATION,
            isAvailable = true,
            body = text,
            classification = matchedTranslation?.classification ?: ExplanationClassification.EDITORIAL,
            provenanceLabel = when {
                isHindi && matchedTranslation?.languageCode.equals("hi", ignoreCase = true) -> "सत्यापित हिन्दी अनुवाद अध्ययन सारांश"
                isHindi -> "ऑफ़लाइन शब्दार्थ एवं सन्दर्भ सारांश"
                matchedTranslation != null -> "Verified Translation Study Summary"
                else -> "Word Meaning Summary"
            },
            sourceDetail = matchedTranslation?.let {
                if (isHindi) "स्रोत: ${it.translatorName}" else "Based on ${it.translatorName}"
            } ?: if (isHindi) "ऑफ़लाइन संस्कृत-हिन्दी शब्दकोश पर आधारित" else "Based on bundled word glossary",
            aiPromptSuggestion = if (isHindi) {
                "${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} को सरल दैनिक हिन्दी में उदाहरण सहित समझाइए।"
            } else {
                "Explain ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} in simple everyday language."
            },
        )
    }

    private fun buildPhilosophicalThemes(
        scripture: ScriptureDetailModel?,
        passage: PassageStudyModel,
        preferredLang: String,
    ): ResolvedExplanationSection {
        val isHindi = preferredLang.equals("hi", ignoreCase = true)
        val detectedThemes = detectGroundedThemes(passage, isHindi)
        val leadCommentary = passage.commentaries.firstOrNull()

        if (detectedThemes.isEmpty() && leadCommentary == null) {
            return ResolvedExplanationSection(
                kind = ExplanationSectionKind.KEY_PHILOSOPHICAL_THEMES,
                isAvailable = false,
                provenanceLabel = if (isHindi) "ऑफ़लाइन उपलब्ध नहीं" else "Not Yet Available Offline",
                unavailableReason = if (isHindi) {
                    "${passage.canonicalRef} के लिए सत्यापित दार्शनिक टिप्पणी या मुख्य भाव अभी ऑफ़लाइन उपलब्ध नहीं है।"
                } else {
                    "No verified philosophical theme annotations or classical commentaries are bundled for ${passage.canonicalRef} yet."
                },
                aiPromptSuggestion = if (isHindi) {
                    "${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} (${passage.passageUrn}) के मुख्य दार्शनिक सिद्धान्त हिन्दी में बताइए।"
                } else {
                    "Identify the key philosophical themes in ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} (${passage.passageUrn}) without inventing ungrounded claims."
                },
            )
        }

        val body = buildString {
            if (detectedThemes.isNotEmpty()) {
                appendLine(
                    if (isHindi) "इस श्लोक में निहित प्रमुख दार्शनिक तत्त्व:" else "Grounded concepts present in this passage:",
                )
                detectedThemes.forEach { (term, explanation) ->
                    appendLine("• $term — $explanation")
                }
            }
            if (leadCommentary != null) {
                if (isNotEmpty()) appendLine()
                val tradition = leadCommentary.tradition?.let { " ($it)" }.orEmpty()
                append(
                    if (isHindi) "${leadCommentary.authorName}$tradition का भाष्य मत: " else "${leadCommentary.authorName}$tradition remarks: ",
                )
                append(leadCommentary.text.trim().take(280))
                if (leadCommentary.text.length > 280) append("…")
            }
        }.trim()

        val classification = if (leadCommentary != null) {
            leadCommentary.classification
        } else {
            ExplanationClassification.EDITORIAL
        }
        return ResolvedExplanationSection(
            kind = ExplanationSectionKind.KEY_PHILOSOPHICAL_THEMES,
            isAvailable = true,
            body = body,
            classification = classification,
            provenanceLabel = when {
                isHindi && leadCommentary != null -> "शास्त्रीय भाष्य एवं मूल शब्दों पर आधारित"
                isHindi -> "प्रामाणिक दार्शनिक शब्द-सन्दर्भ सूची"
                leadCommentary != null -> "Grounded in Verified Commentary & Key Terms"
                else -> "Editorial Concept Index (Corpus Terms)"
            },
            sourceDetail = leadCommentary?.authorName ?: if (isHindi) "${detectedThemes.size} मूल दार्शनिक तत्त्व" else "${detectedThemes.size} corpus concept(s) matched",
            aiPromptSuggestion = if (isHindi) {
                "${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} के दार्शनिक गूढ़ार्थ का वेदान्त परम्परा के अनुसार हिन्दी में विश्लेषण कीजिए।"
            } else {
                "Analyze the philosophical themes of ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} across classical Vedantic traditions."
            },
        )
    }

    private fun buildChapterContext(
        scripture: ScriptureDetailModel?,
        section: SectionSummaryModel?,
        passage: PassageStudyModel,
        preferredLang: String,
    ): ResolvedExplanationSection {
        val isHindi = preferredLang.equals("hi", ignoreCase = true)
        if (scripture == null && section == null) {
            return ResolvedExplanationSection(
                kind = ExplanationSectionKind.CHAPTER_CONTEXT,
                isAvailable = false,
                provenanceLabel = if (isHindi) "ऑफ़लाइन उपलब्ध नहीं" else "Not Yet Available Offline",
                unavailableReason = if (isHindi) "इस पाठ के लिए खण्ड विवरण लोड नहीं हुआ है।" else "Section metadata is not loaded for this passage.",
            )
        }
        val profile = scripture?.hierarchyTemplate?.hierarchyProfile()
        val sectionHeading = if (section != null && profile != null) {
            profile.formatSectionHeading(section.sectionNumber, section.levelName)
        } else if (section != null) {
            "${section.levelName.replaceFirstChar { it.uppercaseChar() }} ${section.sectionNumber}"
        } else {
            passage.canonicalRef
        }

        val body = buildString {
            if (isHindi) {
                val scTitle = scripture?.originalTitle?.takeIf { it.isNotBlank() } ?: scripture?.romanTitle ?: passage.scriptureId
                val secTitle = section?.titleHi?.takeIf { it.isNotBlank() }
                    ?: section?.titleOriginal?.takeIf { it.isNotBlank() }
                    ?: section?.titleEn?.takeIf { it.isNotBlank() }
                append("$scTitle · ")
                append(secTitle ?: sectionHeading)
                append("।")
                if (section != null && section.verseCount > 0) {
                    append(" इस विभाग में कुल ${section.verseCount} पाठ/श्लोक हैं (वर्तमान सन्दर्भ: ${passage.canonicalRef})।")
                }
                if (!section?.summary.isNullOrBlank()) {
                    append("\n\nप्रकरण सारांश: ${section.summary}")
                }
                if (!passage.speaker.isNullOrBlank()) {
                    append("\nवक्ता: ${passage.speaker}।")
                }
                if (passage.crossReferences.isNotEmpty()) {
                    val refs = passage.crossReferences.take(3).joinToString(", ") { it.targetUrn.removePrefix("vedic:") }
                    append("\nसम्बन्धित शास्त्र-सन्दर्भ: $refs।")
                }
            } else {
                append("${scripture?.romanTitle ?: passage.scriptureId} · $sectionHeading")
                if (section != null && section.titleEn.isNotBlank()) {
                    append(": ${section.titleEn}")
                }
                if (section != null && section.titleOriginal.isNotBlank() && section.titleOriginal != section.titleEn) {
                    append(" (${section.titleOriginal})")
                }
                append(".")
                if (section != null && section.verseCount > 0) {
                    val unitLabel = profile?.formatLeafCount(section.verseCount) ?: "${section.verseCount} passages"
                    append(" This division contains $unitLabel (current reference: ${passage.canonicalRef}).")
                }
                if (!section?.summary.isNullOrBlank()) {
                    append("\n\n${section.summary}")
                }
                if (!passage.speaker.isNullOrBlank()) {
                    append("\nSpeaker in this passage: ${passage.speaker}.")
                }
                if (passage.crossReferences.isNotEmpty()) {
                    val refs = passage.crossReferences.take(3).joinToString(", ") { it.targetUrn.removePrefix("vedic:") }
                    append("\nCross-referenced passages in corpus: $refs.")
                }
            }
        }

        return ResolvedExplanationSection(
            kind = ExplanationSectionKind.CHAPTER_CONTEXT,
            isAvailable = true,
            body = body,
            classification = ExplanationClassification.EDITORIAL,
            provenanceLabel = if (isHindi) "प्रमाणित ग्रन्थ संरचना विवरण" else "Verified Structural Metadata",
            sourceDetail = profile?.hierarchyDescription ?: if (isHindi) "ग्रन्थ अनुक्रम" else "Corpus Hierarchy",
            aiPromptSuggestion = if (isHindi) {
                "${scripture?.romanTitle ?: passage.scriptureId} के ${section?.titleHi ?: sectionHeading} में ${passage.canonicalRef} का पूर्वापर प्रसंग हिन्दी में स्पष्ट कीजिए।"
            } else {
                "Summarize the narrative and structural context of $sectionHeading in ${scripture?.romanTitle ?: passage.scriptureId} around ${passage.canonicalRef}."
            },
        )
    }

    private fun buildHistoricalTextualContext(
        scripture: ScriptureDetailModel?,
        passage: PassageStudyModel,
        preferredLang: String,
    ): ResolvedExplanationSection {
        val isHindi = preferredLang.equals("hi", ignoreCase = true)
        if (scripture == null) {
            return ResolvedExplanationSection(
                kind = ExplanationSectionKind.HISTORICAL_TEXTUAL_CONTEXT,
                isAvailable = false,
                provenanceLabel = if (isHindi) "ऑफ़लाइन उपलब्ध नहीं" else "Not Yet Available Offline",
                unavailableReason = if (isHindi) "इस पाठ का संस्करण एवं प्रामाणिक विवरण लोड नहीं हुआ है।" else "Edition and provenance metadata are not loaded for this passage.",
            )
        }
        val profile = scripture.hierarchyTemplate.hierarchyProfile()
        val langName = LanguageCoverageResolver.languageDisplayName(scripture.primaryLanguageCode)
        val body = buildString {
            if (isHindi) {
                append("${scripture.originalTitle} (${scripture.romanTitle}) का मूल पाठ $langName (${scripture.primaryScriptCode} लिपि) में है, जिसकी संरचना ${profile.hierarchyDescription} रूप में व्यवस्थित है।")
                if (scripture.editionTitle.isNotBlank()) {
                    append("\n\nसंस्करण: ${scripture.editionTitle}")
                    if (scripture.editionRecension.isNotBlank()) {
                        append(" · पाठ-परम्परा: ${scripture.editionRecension}")
                    }
                    append("।")
                }
                if (!scripture.recensionNote.isNullOrBlank()) {
                    append("\nपाठ-टिप्पणी: ${scripture.recensionNote}")
                }
                if (passage.isVariantRecension) {
                    append("\nपाठ-भेद संकेत: यह श्लोक मूल आलोचनात्मक संस्करण में पाठ-भेद के रूप में चिह्नित है।")
                }
                val provParts = listOfNotNull(
                    scripture.sourceName?.let { "स्रोत: $it" },
                    scripture.licenseName?.let { "अनुज्ञा-पत्र: $it" },
                )
                if (provParts.isNotEmpty()) {
                    append("\n${provParts.joinToString(" · ")}।")
                }
            } else {
                append("${scripture.romanTitle} (${scripture.originalTitle}) is catalogued under ${scripture.category.name.replace('_', ' ').lowercase().replaceFirstChar { it.uppercaseChar() }} ")
                append("with primary text in $langName (${scripture.primaryScriptCode} script) structured as ${profile.hierarchyDescription}.")
                if (scripture.editionTitle.isNotBlank()) {
                    append("\n\nEdition: ${scripture.editionTitle}")
                    if (scripture.editionRecension.isNotBlank()) {
                        append(" · Recension: ${scripture.editionRecension}")
                    }
                    append(".")
                }
                if (!scripture.recensionNote.isNullOrBlank()) {
                    append("\nTextual note: ${scripture.recensionNote}")
                }
                if (passage.isVariantRecension) {
                    append("\nVariant marker: This passage carries a variant recension flag in the critical edition.")
                }
                val provParts = listOfNotNull(
                    scripture.sourceName?.let { "Source: $it" },
                    scripture.licenseName?.let { "License: $it" },
                )
                if (provParts.isNotEmpty()) {
                    append("\n${provParts.joinToString(" · ")}.")
                }
            }
        }

        return ResolvedExplanationSection(
            kind = ExplanationSectionKind.HISTORICAL_TEXTUAL_CONTEXT,
            isAvailable = true,
            body = body,
            classification = ExplanationClassification.EDITORIAL,
            provenanceLabel = if (isHindi) "प्रमाणित संस्करण एवं मूल स्रोत विवरण" else "Verified Edition & Textual Provenance",
            sourceDetail = scripture.sourceName ?: scripture.editionId,
            aiPromptSuggestion = if (isHindi) {
                "${scripture.romanTitle} ${passage.canonicalRef} की ऐतिहासिक एवं शास्त्रीय पृष्ठभूमि हिन्दी में बताइए।"
            } else {
                "Provide scholarly historical and textual background for ${scripture.romanTitle} ${passage.canonicalRef}."
            },
        )
    }

    private fun buildRealLifeApplicationUnavailable(
        scripture: ScriptureDetailModel?,
        passage: PassageStudyModel,
        preferredLang: String,
    ): ResolvedExplanationSection {
        val isHindi = preferredLang.equals("hi", ignoreCase = true)
        return ResolvedExplanationSection(
            kind = ExplanationSectionKind.REAL_LIFE_APPLICATION,
            isAvailable = false,
            provenanceLabel = if (isHindi) "ऑफ़लाइन उपलब्ध नहीं" else "Not Yet Available Offline",
            unavailableReason = if (isHindi) {
                "${scripture?.originalTitle ?: scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} के लिए व्यावहारिक जीवन-उपयोग टिप्पणी अभी ऑफ़लाइन संकलित नहीं है। आप वैदिक AI से मार्गदर्शन ले सकते हैं या अपनी निजी टिप्पणी जोड़ सकते हैं।"
            } else {
                "No curated real-life application notes are bundled for ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} yet. You can request a clearly labeled AI study reflection or record your own practical takeaway in Vedic Notes."
            },
            aiPromptSuggestion = if (isHindi) {
                "${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} (${passage.passageUrn}) पर आधारित व्यावहारिक जीवन-उपयोग एवं आत्मचिन्तन हिन्दी में बताइए।"
            } else {
                "Give respectful, practical modern real-life applications and reflection points grounded strictly in ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} (${passage.passageUrn})."
            },
        )
    }

    private fun detectGroundedThemes(passage: PassageStudyModel, isHindi: Boolean): List<Pair<String, String>> {
        val corpusText = buildString {
            append(passage.originalText)
            append(' ')
            append(passage.transliterationIast.orEmpty())
            append(' ')
            append(passage.translations.joinToString(" ") { it.text })
            append(' ')
            append(passage.wordTokens.joinToString(" ") { "${it.sanskritTerm} ${it.meaning}" })
        }.lowercase()

        val table = if (isHindi) GROUNDED_THEME_LEXICON_HI else GROUNDED_THEME_LEXICON
        return table.filter { (patterns, _) ->
            patterns.any { pattern -> corpusText.contains(pattern) }
        }.map { (_, pair) -> pair }.take(4)
    }

    private fun provenanceTitleFor(cls: ExplanationClassification): String = when (cls) {
        ExplanationClassification.VERIFIED_PUBLISHED_COMMENTARY -> "Licensed / Published Commentary"
        ExplanationClassification.SCHOLAR_REVIEWED -> "Scholar-Reviewed Interpretation"
        ExplanationClassification.EDITORIAL -> "Verified Editorial Explanation"
        ExplanationClassification.AI_GENERATED -> "AI-Generated Explanation"
        ExplanationClassification.USER_CREATED -> "User-Created Study Note"
    }

    companion object {
        private val GROUNDED_THEME_LEXICON: List<Pair<List<String>, Pair<String, String>>> = listOf(
            listOf("धर्म", "dharma") to ("Dharma" to "Righteous order, ethical responsibility, and harmonious duty."),
            listOf("कर्म", "karma") to ("Karma" to "Intentional action, responsibility, and detachment from anxious outcomes."),
            listOf("योग", "yoga") to ("Yoga" to "Disciplined union, equanimity of mind, and integrated spiritual practice."),
            listOf("आत्म", "ātma", "atman", "self") to ("Atman" to "The enduring witnessing Self beyond transient physical and mental states."),
            listOf("ब्रह्म", "brahman") to ("Brahman" to "Ultimate non-dual reality permeating and sustaining all existence."),
            listOf("भक्ति", "bhakti", "devotion") to ("Bhakti" to "Wholehearted devotion, surrender, and loving remembrance of the Divine."),
            listOf("ज्ञान", "jñāna", "jnana", "wisdom") to ("Jnana" to "Discriminative knowledge and direct insight into truth."),
            listOf("शान्ति", "śānti", "shanti", "peace") to ("Shanti" to "Inner stillness and freedom from restless agitation."),
            listOf("वैराग्य", "vairāgya", "detachment") to ("Vairagya" to "Balanced non-attachment and clarity amidst worldly change."),
            listOf("मोक्ष", "mokṣa", "moksha", "liberation") to ("Moksha" to "Spiritual freedom from bondage, ignorance, and suffering."),
            listOf("सत्य", "satya", "truth") to ("Satya" to "Truthfulness in speech, inquiry, and alignment with reality."),
            listOf("प्रणव", "ॐ", "aum", "om") to ("Pranava (Om)" to "Sacred syllable symbolizing cosmic vibration and contemplation."),
        )

        private val GROUNDED_THEME_LEXICON_HI: List<Pair<List<String>, Pair<String, String>>> = listOf(
            listOf("धर्म", "dharma") to ("धर्म" to "सन्मार्ग, नैतिक कर्तव्य एवं सनातन ब्रह्माण्डीय व्यवस्था।"),
            listOf("कर्म", "karma") to ("कर्म" to "सचेत कर्तव्य, उत्तरदायित्व एवं फल-आसक्ति से मुक्ति।"),
            listOf("योग", "yoga") to ("योग" to "समत्व, अनुशासित अभ्यास एवं परमात्मा से एकाकार।"),
            listOf("आत्म", "ātma", "atman", "self") to ("आत्मा" to "देह व मन के परिवर्तन से परे नित्य साक्षी चैतन्य।"),
            listOf("ब्रह्म", "brahman") to ("ब्रह्म" to "समस्त चराचर में व्याप्त अद्वैत परम सत्य।"),
            listOf("भक्ति", "bhakti", "devotion") to ("भक्ति" to "अनन्य प्रेम, शरणागति एवं प्रभु का निरन्तर स्मरण।"),
            listOf("ज्ञान", "jñāna", "jnana", "wisdom") to ("ज्ञान" to "विवेकबुद्धि एवं परम सत्य का साक्षात्कार।"),
            listOf("शान्ति", "śānti", "shanti", "peace") to ("शान्ति" to "आन्तरिक प्रशान्ति एवं उद्वेग से मुक्ति।"),
            listOf("वैराग्य", "vairāgya", "detachment") to ("वैराग्य" to "संसार के मध्य रहते हुए सन्तुलित अनासक्ति।"),
            listOf("मोक्ष", "mokṣa", "moksha", "liberation") to ("मोक्ष" to "अविद्या और बन्धन से आध्यात्मिक मुक्ति।"),
            listOf("सत्य", "satya", "truth") to ("सत्य" to "वाणी, चिन्तन और आचरण में यथार्थता।"),
            listOf("प्रणव", "ॐ", "aum", "om") to ("प्रणव (ॐ)" to "ब्रह्माण्डीय नाद एवं ध्यान का आदिम पावन प्रतीक।"),
        )
    }
}
