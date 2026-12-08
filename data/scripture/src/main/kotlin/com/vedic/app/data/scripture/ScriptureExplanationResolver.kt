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
            ExplanationSectionKind.KEY_PHILOSOPHICAL_THEMES -> buildPhilosophicalThemes(scripture, passage)
            ExplanationSectionKind.CHAPTER_CONTEXT -> buildChapterContext(scripture, section, passage)
            ExplanationSectionKind.HISTORICAL_TEXTUAL_CONTEXT -> buildHistoricalTextualContext(scripture, passage)
            ExplanationSectionKind.REAL_LIFE_APPLICATION -> buildRealLifeApplicationUnavailable(scripture, passage)
        }
    }

    private fun buildSimpleExplanation(
        scripture: ScriptureDetailModel?,
        passage: PassageStudyModel,
        preferredLang: String,
    ): ResolvedExplanationSection {
        val matchedTranslation = passage.translations.firstOrNull {
            it.languageCode.equals(preferredLang, ignoreCase = true)
        } ?: passage.translations.firstOrNull { it.languageCode.equals("en", ignoreCase = true) }
            ?: passage.translations.firstOrNull()

        if (matchedTranslation == null && passage.wordTokens.isEmpty()) {
            val langName = LanguageCoverageResolver.languageDisplayName(preferredLang)
            return ResolvedExplanationSection(
                kind = ExplanationSectionKind.SIMPLE_EXPLANATION,
                isAvailable = false,
                provenanceLabel = "Explanation Not Yet Available Offline",
                unavailableReason = "No verified $langName translation or word-by-word gloss is bundled for ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} yet.",
                aiPromptSuggestion = "Provide a clear, beginner-friendly simple explanation of ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} (${passage.passageUrn}) grounded strictly in the original text.",
            )
        }

        val text = buildString {
            if (!passage.speaker.isNullOrBlank()) {
                append("Spoken by ${passage.speaker}. ")
            }
            if (matchedTranslation != null) {
                append(matchedTranslation.text.trim())
            }
            if (passage.wordTokens.isNotEmpty()) {
                val glossaryPreview = passage.wordTokens.take(5).joinToString("; ") {
                    "${it.sanskritTerm} (${it.meaning})"
                }
                if (isNotEmpty()) append("\n\n")
                append("Key terms in this passage: $glossaryPreview.")
            }
        }

        return ResolvedExplanationSection(
            kind = ExplanationSectionKind.SIMPLE_EXPLANATION,
            isAvailable = true,
            body = text,
            classification = matchedTranslation?.classification ?: ExplanationClassification.EDITORIAL,
            provenanceLabel = if (matchedTranslation != null) {
                "Verified Translation Study Summary"
            } else {
                "Word Meaning Summary"
            },
            sourceDetail = matchedTranslation?.let { "Based on ${it.translatorName}" } ?: "Based on bundled word glossary",
            aiPromptSuggestion = "Explain ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} in simple everyday language.",
        )
    }

    private fun buildPhilosophicalThemes(
        scripture: ScriptureDetailModel?,
        passage: PassageStudyModel,
    ): ResolvedExplanationSection {
        val detectedThemes = detectGroundedThemes(passage)
        val leadCommentary = passage.commentaries.firstOrNull()

        if (detectedThemes.isEmpty() && leadCommentary == null) {
            return ResolvedExplanationSection(
                kind = ExplanationSectionKind.KEY_PHILOSOPHICAL_THEMES,
                isAvailable = false,
                provenanceLabel = "Not Yet Available Offline",
                unavailableReason = "No verified philosophical theme annotations or classical commentaries are bundled for ${passage.canonicalRef} yet.",
                aiPromptSuggestion = "Identify the key philosophical themes in ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} (${passage.passageUrn}) without inventing ungrounded claims.",
            )
        }

        val body = buildString {
            if (detectedThemes.isNotEmpty()) {
                appendLine("Grounded concepts present in this passage:")
                detectedThemes.forEach { (term, explanation) ->
                    appendLine("• $term — $explanation")
                }
            }
            if (leadCommentary != null) {
                if (isNotEmpty()) appendLine()
                val tradition = leadCommentary.tradition?.let { " ($it)" }.orEmpty()
                append("${leadCommentary.authorName}$tradition remarks: ")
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
            provenanceLabel = if (leadCommentary != null) {
                "Grounded in Verified Commentary & Key Terms"
            } else {
                "Editorial Concept Index (Corpus Terms)"
            },
            sourceDetail = leadCommentary?.authorName ?: "${detectedThemes.size} corpus concept(s) matched",
            aiPromptSuggestion = "Analyze the philosophical themes of ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} across classical Vedantic traditions.",
        )
    }

    private fun buildChapterContext(
        scripture: ScriptureDetailModel?,
        section: SectionSummaryModel?,
        passage: PassageStudyModel,
    ): ResolvedExplanationSection {
        if (scripture == null && section == null) {
            return ResolvedExplanationSection(
                kind = ExplanationSectionKind.CHAPTER_CONTEXT,
                isAvailable = false,
                provenanceLabel = "Not Yet Available Offline",
                unavailableReason = "Section metadata is not loaded for this passage.",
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
                append("\n\n${section?.summary}")
            }
            if (!passage.speaker.isNullOrBlank()) {
                append("\nSpeaker in this passage: ${passage.speaker}.")
            }
            if (passage.crossReferences.isNotEmpty()) {
                val refs = passage.crossReferences.take(3).joinToString(", ") { it.targetUrn.removePrefix("vedic:") }
                append("\nCross-referenced passages in corpus: $refs.")
            }
        }

        return ResolvedExplanationSection(
            kind = ExplanationSectionKind.CHAPTER_CONTEXT,
            isAvailable = true,
            body = body,
            classification = ExplanationClassification.EDITORIAL,
            provenanceLabel = "Verified Structural Metadata",
            sourceDetail = profile?.hierarchyDescription ?: "Corpus Hierarchy",
            aiPromptSuggestion = "Summarize the narrative and structural context of $sectionHeading in ${scripture?.romanTitle ?: passage.scriptureId} around ${passage.canonicalRef}.",
        )
    }

    private fun buildHistoricalTextualContext(
        scripture: ScriptureDetailModel?,
        passage: PassageStudyModel,
    ): ResolvedExplanationSection {
        if (scripture == null) {
            return ResolvedExplanationSection(
                kind = ExplanationSectionKind.HISTORICAL_TEXTUAL_CONTEXT,
                isAvailable = false,
                provenanceLabel = "Not Yet Available Offline",
                unavailableReason = "Edition and provenance metadata are not loaded for this passage.",
            )
        }
        val profile = scripture.hierarchyTemplate.hierarchyProfile()
        val langName = LanguageCoverageResolver.languageDisplayName(scripture.primaryLanguageCode)
        val body = buildString {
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

        return ResolvedExplanationSection(
            kind = ExplanationSectionKind.HISTORICAL_TEXTUAL_CONTEXT,
            isAvailable = true,
            body = body,
            classification = ExplanationClassification.EDITORIAL,
            provenanceLabel = "Verified Edition & Textual Provenance",
            sourceDetail = scripture.sourceName ?: scripture.editionId,
            aiPromptSuggestion = "Provide scholarly historical and textual background for ${scripture.romanTitle} ${passage.canonicalRef}.",
        )
    }

    private fun buildRealLifeApplicationUnavailable(
        scripture: ScriptureDetailModel?,
        passage: PassageStudyModel,
    ): ResolvedExplanationSection = ResolvedExplanationSection(
        kind = ExplanationSectionKind.REAL_LIFE_APPLICATION,
        isAvailable = false,
        provenanceLabel = "Not Yet Available Offline",
        unavailableReason = "No curated real-life application notes are bundled for ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} yet. You can request a clearly labeled AI study reflection or record your own practical takeaway in Vedic Notes.",
        aiPromptSuggestion = "Give respectful, practical modern real-life applications and reflection points grounded strictly in ${scripture?.romanTitle ?: passage.scriptureId} ${passage.canonicalRef} (${passage.passageUrn}).",
    )

    private fun detectGroundedThemes(passage: PassageStudyModel): List<Pair<String, String>> {
        val corpusText = buildString {
            append(passage.originalText)
            append(' ')
            append(passage.transliterationIast.orEmpty())
            append(' ')
            append(passage.translations.joinToString(" ") { it.text })
            append(' ')
            append(passage.wordTokens.joinToString(" ") { "${it.sanskritTerm} ${it.meaning}" })
        }.lowercase()

        return GROUNDED_THEME_LEXICON.filter { (patterns, _) ->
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
    }
}
