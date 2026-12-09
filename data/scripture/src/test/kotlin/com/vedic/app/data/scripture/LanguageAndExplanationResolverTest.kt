package com.vedic.app.data.scripture

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.database.corpus.ExplanationEntity
import com.vedic.app.core.model.AvailabilityStatus
import com.vedic.app.core.model.ExplanationClassification
import com.vedic.app.core.model.HierarchyTemplate
import com.vedic.app.core.model.LanguageCoverageStatus
import com.vedic.app.core.model.LanguagePreferences
import com.vedic.app.core.model.ScriptOption
import com.vedic.app.core.model.ScriptureCategory
import org.junit.Test

class LanguageAndExplanationResolverTest {

    private val sampleScripture = ScriptureDetailModel(
        id = "bhagavad-gita",
        category = ScriptureCategory.ITIHASA_EPICS,
        originalTitle = "श्रीमद्भगवद्गीता",
        romanTitle = "Bhagavad Gita",
        subtitle = "Dialogue on Dharma, Karma, Bhakti, and Jnana",
        primaryLanguageCode = "sa",
        primaryScriptCode = "Deva",
        hierarchyTemplate = HierarchyTemplate.CHAPTER_VERSE,
        totalVerses = 701,
        availability = AvailabilityStatus.BUNDLED,
        recensionNote = "Standard vulgate recension",
        isFavorite = false,
        editionId = "bg-ed-1",
        editionTitle = "Standard Critical Edition",
        editionRecension = "Vulgate",
        sourceName = "Wikisource / Public Domain",
        sourceRepositoryUrl = null,
        sourceCommitHash = null,
        licenseName = "Public Domain",
        licenseSpdxId = "CC0-1.0",
        availableTranslationLanguages = listOf("en", "hi"),
    )

    private val sampleSection = SectionSummaryModel(
        id = "bg-ch-2",
        editionId = "bg-ed-1",
        sectionNumber = 2,
        code = "2",
        levelName = "chapter",
        titleOriginal = "सांख्ययोगः",
        titleEn = "Sankhya Yoga",
        titleHi = "सांख्ययोग",
        titleOr = null,
        summary = "Krishna teaches the immortality of Atman and Karma Yoga.",
        verseCount = 72,
        displayOrder = 2,
    )

    private val samplePassage = PassageStudyModel(
        passageUrn = "vedic:bg:2.47",
        scriptureId = "bhagavad-gita",
        editionId = "bg-ed-1",
        sectionId = "bg-ch-2",
        canonicalRef = "2.47",
        verseOrder = 47,
        speaker = "Sri Krishna",
        originalText = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।",
        displayScriptText = "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन।",
        displayScriptCode = "Deva",
        displayScriptIsTransliterated = false,
        transliterationIast = "karmaṇy evādhikāras te mā phaleṣu kadācana",
        wordTokens = listOf(
            WordMeaningToken(0, "कर्मणि", "in action"),
            WordMeaningToken(1, "अधिकारः", "right / responsibility"),
        ),
        contentChecksum = "abc123",
        isVariantRecension = false,
        translations = listOf(
            TranslationModel(
                id = "tr-en",
                languageCode = "en",
                translatorId = "edwin",
                translatorName = "Swami Sivananda (PD)",
                sourceId = "src-1",
                licenseId = "pd",
                classification = ExplanationClassification.VERIFIED_PUBLISHED_COMMENTARY,
                text = "Thy right is to work only, but never with its fruits.",
            ),
        ),
        commentaries = emptyList(),
        crossReferences = emptyList(),
        isCompleted = false,
        isBookmarked = false,
    )

    @Test
    fun allElevenScriptsPassTransliterationHealthCheck() {
        ScriptOption.entries.forEach { script ->
            assertThat(LanguageCoverageResolver.validateScriptTransliterationHealth(script)).isTrue()
        }
    }

    @Test
    fun distinguishesOdiaTransliterationFromMissingVerifiedTranslation() {
        val prefs = LanguagePreferences(
            originalDisplayScriptCode = ScriptOption.ODIA.code,
            primaryTranslationLanguageCode = "en",
            secondaryTranslationLanguageCodes = listOf("or", "te"),
            explanationLanguageCode = "en",
            audioLanguageCode = "sa",
        )
        val entries = LanguageCoverageResolver.resolveForPassage(sampleScripture, samplePassage, prefs)

        val scriptEntry = entries.first { it.roleLabel == "Original Script" }
        assertThat(scriptEntry.status).isEqualTo(LanguageCoverageStatus.AVAILABLE_OFFLINE)
        assertThat(scriptEntry.isTransliterationOnly).isTrue()

        val englishEntry = entries.first { it.languageCode == "en" && it.roleLabel == "Primary Translation" }
        assertThat(englishEntry.status).isEqualTo(LanguageCoverageStatus.AVAILABLE_OFFLINE)
        assertThat(englishEntry.isTransliterationOnly).isFalse()

        val odiaEntry = entries.first { it.languageCode == "or" }
        assertThat(odiaEntry.status).isEqualTo(LanguageCoverageStatus.TRANSLATION_NOT_VERIFIED)
        assertThat(odiaEntry.isTransliterationOnly).isTrue()

        val teluguEntry = entries.first { it.languageCode == "te" }
        assertThat(teluguEntry.status).isEqualTo(LanguageCoverageStatus.TRANSLATION_NOT_VERIFIED)
        assertThat(teluguEntry.isTransliterationOnly).isTrue()
    }

    @Test
    fun resolvesGroundedExplanationsAndReportsHonestUnavailableState() {
        val resolver = ScriptureExplanationResolver(corpusDao = createStubCorpusDao())

        val simple = resolver.resolveSection(
            kind = ExplanationSectionKind.SIMPLE_EXPLANATION,
            scripture = sampleScripture,
            section = sampleSection,
            passage = samplePassage,
            preferredLanguageCode = "en",
            dbExplanations = emptyList(),
        )
        assertThat(simple.isAvailable).isTrue()
        assertThat(simple.body).contains("Thy right is to work only")
        assertThat(simple.body).contains("कर्मणि")

        val themes = resolver.resolveSection(
            kind = ExplanationSectionKind.KEY_PHILOSOPHICAL_THEMES,
            scripture = sampleScripture,
            section = sampleSection,
            passage = samplePassage,
            preferredLanguageCode = "en",
            dbExplanations = emptyList(),
        )
        assertThat(themes.isAvailable).isTrue()
        assertThat(themes.body).contains("Karma")

        val realLifeWithoutDb = resolver.resolveSection(
            kind = ExplanationSectionKind.REAL_LIFE_APPLICATION,
            scripture = sampleScripture,
            section = sampleSection,
            passage = samplePassage,
            preferredLanguageCode = "en",
            dbExplanations = emptyList(),
        )
        assertThat(realLifeWithoutDb.isAvailable).isFalse()
        assertThat(realLifeWithoutDb.unavailableReason).isNotEmpty()
        assertThat(realLifeWithoutDb.aiPromptSuggestion).contains("2.47")

        val cachedAiRealLife = resolver.resolveSection(
            kind = ExplanationSectionKind.REAL_LIFE_APPLICATION,
            scripture = sampleScripture,
            section = sampleSection,
            passage = samplePassage,
            preferredLanguageCode = "en",
            dbExplanations = listOf(
                ExplanationEntity(
                    id = "exp-ai-1",
                    passageUrn = "vedic:bg:2.47",
                    languageCode = "en",
                    sectionType = ExplanationSectionKind.REAL_LIFE_APPLICATION.dbKey,
                    classification = ExplanationClassification.AI_GENERATED.name,
                    body = "Focus on steady craftsmanship rather than anxiety over results.",
                    modelId = "gemma-3-1b",
                    generatedAtEpochMs = 1_700_000_000_000L,
                ),
            ),
        )
        assertThat(cachedAiRealLife.isAvailable).isTrue()
        assertThat(cachedAiRealLife.classification).isEqualTo(ExplanationClassification.AI_GENERATED)
        assertThat(cachedAiRealLife.sourceDetail).contains("gemma-3-1b")
    }

    @Test
    fun resolvesHindiCoverageWordMeaningsAndExplanationsAcrossScriptures() {
        val sanskritTextWithoutHi = sampleScripture.copy(
            id = "patanjali-yoga-sutras",
            romanTitle = "Patanjali Yoga Sutras",
            originalTitle = "पातञ्जलयोगसूत्राणि",
            availableTranslationLanguages = emptyList(),
        )
        val yogaPassage = samplePassage.copy(
            passageUrn = "vedic:pys:1.1",
            scriptureId = "patanjali-yoga-sutras",
            canonicalRef = "1.1",
            speaker = null,
            originalText = "अथ योगानुशासनम् ॥ १.१ ॥",
            displayScriptText = "अथ योगानुशासनम् ॥ १.१ ॥",
            wordTokens = emptyList(),
            translations = emptyList(),
        )
        val prefs = LanguagePreferences(
            originalDisplayScriptCode = ScriptOption.DEVANAGARI.code,
            primaryTranslationLanguageCode = "hi",
            explanationLanguageCode = "hi",
            audioLanguageCode = "sa",
        )
        val entries = LanguageCoverageResolver.resolveForPassage(sanskritTextWithoutHi, yogaPassage, prefs)
        val primaryHi = entries.first { it.languageCode == "hi" && it.roleLabel == "Primary Translation" }
        assertThat(primaryHi.status).isEqualTo(LanguageCoverageStatus.TRANSLATION_NOT_VERIFIED)
        assertThat(primaryHi.detail).contains("शब्दार्थ")

        val resolver = ScriptureExplanationResolver(corpusDao = createStubCorpusDao())
        val simpleHi = resolver.resolveSection(
            kind = ExplanationSectionKind.SIMPLE_EXPLANATION,
            scripture = sanskritTextWithoutHi,
            section = sampleSection.copy(titleHi = "समाधिपादः"),
            passage = yogaPassage,
            preferredLanguageCode = "hi",
            dbExplanations = emptyList(),
        )
        assertThat(simpleHi.isAvailable).isTrue()
        assertThat(simpleHi.body).contains("मङ्गल आरम्भ")
        assertThat(simpleHi.body).contains("योग")

        val themesHi = resolver.resolveSection(
            kind = ExplanationSectionKind.KEY_PHILOSOPHICAL_THEMES,
            scripture = sanskritTextWithoutHi,
            section = sampleSection,
            passage = yogaPassage,
            preferredLanguageCode = "hi",
            dbExplanations = emptyList(),
        )
        assertThat(themesHi.isAvailable).isTrue()
        assertThat(themesHi.body).contains("योग")

        val matrixEntries = LanguageCoverageResolver.resolveGlobalLanguageMatrix(
            prefs = prefs.copy(
                primaryTranslationLanguageCode = "en",
                secondaryTranslationLanguageCodes = listOf("hi"),
            ),
            installedScriptures = listOf(sampleScripture, sanskritTextWithoutHi),
            installedTranslationLangs = setOf("en", "sa", "hi"),
        )
        val matrixHindi = matrixEntries.first { it.languageCode == "hi" && it.roleLabel == "Secondary Language" }
        assertThat(matrixHindi.status).isEqualTo(LanguageCoverageStatus.AVAILABLE_OFFLINE)
        assertThat(matrixHindi.detail).contains("Hindi")
    }

    private fun createStubCorpusDao(): com.vedic.app.core.database.corpus.CorpusDao =
        java.lang.reflect.Proxy.newProxyInstance(
            com.vedic.app.core.database.corpus.CorpusDao::class.java.classLoader,
            arrayOf(com.vedic.app.core.database.corpus.CorpusDao::class.java),
            java.lang.reflect.InvocationHandler { _, _, _ -> error("Not used by unit test") },
        ) as com.vedic.app.core.database.corpus.CorpusDao
}
