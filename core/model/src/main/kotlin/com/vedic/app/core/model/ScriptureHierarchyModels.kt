package com.vedic.app.core.model

import kotlinx.serialization.Serializable

/**
 * Universal Sanatan Dharma structural node types across Shruti, Smriti, Itihasa, Purana,
 * Upanishad, Darshana, Devotional/Regional, Ayurveda, and Jyotisha corpora.
 */
@Serializable
enum class ScriptureNodeType(
    val singularLabel: String,
    val pluralLabel: String,
) {
    SCRIPTURE("Scripture", "Scriptures"),
    DIVISION("Division", "Divisions"),
    KANDA("Kanda", "Kandas"),
    PARVA("Parva", "Parvas"),
    SUB_PARVA("Sub-parva", "Sub-parvas"),
    MANDALA("Mandala", "Mandalas"),
    ASHTAKA("Ashtaka", "Ashtakas"),
    SKANDHA("Skandha", "Skandhas"),
    PRAPATHAKA("Prapathaka", "Prapathakas"),
    SUKTA("Sukta", "Suktas"),
    SARGA("Sarga", "Sargas"),
    ADHYAYA("Adhyaya", "Adhyayas"),
    CHAPTER("Chapter", "Chapters"),
    KHANDA("Khanda", "Khandas"),
    PADA("Pada", "Padas"),
    STHANA("Sthana", "Sthanas"),
    VALLI("Valli", "Vallis"),
    BRAHMANA("Brahmana", "Brahmanas"),
    VERSE("Verse", "Verses"),
    SHLOKA("Shloka", "Shlokas"),
    MANTRA("Mantra", "Mantras"),
    SUTRA("Sutra", "Sutras"),
    DOHA("Doha", "Dohas"),
    CHAUPAI("Chaupai", "Chaupais"),
    SORATHA("Soratha", "Sorathas"),
    CHHANDA("Chhanda", "Chhandas"),
}

@Serializable
data class ScriptureNode(
    val id: String,
    val parentId: String? = null,
    val type: ScriptureNodeType,
    val number: Int,
    val code: String,
    val titleOriginal: String,
    val titleRoman: String,
    val titleTranslated: String? = null,
    val summary: String? = null,
    val childCount: Int = 0,
)

@Serializable
data class ScriptureHierarchyProfile(
    val template: HierarchyTemplate,
    val primaryDivisionType: ScriptureNodeType,
    val secondaryDivisionType: ScriptureNodeType? = null,
    val leafUnitType: ScriptureNodeType,
    val hierarchyDescription: String,
) {
    fun formatDivisionCount(count: Int): String =
        if (count == 1) "1 ${primaryDivisionType.singularLabel}" else "$count ${primaryDivisionType.pluralLabel}"

    fun formatLeafCount(count: Int): String =
        if (count == 1) "1 ${leafUnitType.singularLabel}" else "$count ${leafUnitType.pluralLabel}"

    fun formatSectionHeading(sectionNumber: Int, levelName: String? = null): String {
        val label = resolveLevelLabel(levelName)
        return "$label $sectionNumber"
    }

    fun formatShortSectionChip(sectionNumber: Int, levelName: String? = null): String {
        val label = resolveLevelLabel(levelName)
        val short = when {
            label.equals("Chapter", ignoreCase = true) -> "Ch"
            label.equals("Adhyaya", ignoreCase = true) -> "Adh"
            label.equals("Kanda", ignoreCase = true) -> "Kanda"
            label.equals("Parva", ignoreCase = true) -> "Parva"
            label.equals("Mandala", ignoreCase = true) -> "Mandala"
            label.equals("Skandha", ignoreCase = true) -> "Skandha"
            label.equals("Pada", ignoreCase = true) -> "Pada"
            label.equals("Sthana", ignoreCase = true) -> "Sthana"
            label.equals("Upanishad", ignoreCase = true) -> "Up"
            label.equals("Book", ignoreCase = true) -> "Bk"
            else -> label.take(6)
        }
        return "$short $sectionNumber"
    }

    fun resolveLevelLabel(levelName: String?): String {
        val cleaned = levelName?.trim().orEmpty()
        if (cleaned.isEmpty()) return primaryDivisionType.singularLabel
        return when (cleaned.lowercase()) {
            "chapter", "chapters", "ch" -> "Chapter"
            "adhyaya", "adhyayas" -> "Adhyaya"
            "kanda", "kandas" -> "Kanda"
            "parva", "parvas" -> "Parva"
            "sub_parva", "sub-parva", "subparva" -> "Sub-parva"
            "mandala", "mandalas" -> "Mandala"
            "sukta", "suktas" -> "Sukta"
            "sarga", "sargas" -> "Sarga"
            "skandha", "skandhas" -> "Skandha"
            "khanda", "khandas" -> "Khanda"
            "pada", "padas" -> "Pada"
            "sthana", "sthanas" -> "Sthana"
            "valli", "vallis" -> "Valli"
            "prapathaka", "prapathakas" -> "Prapathaka"
            "brahmana", "brahmanas" -> "Brahmana"
            "upanishad", "upanishads" -> "Upanishad"
            "book", "books" -> "Book"
            "part", "parts" -> "Part"
            else -> cleaned.replaceFirstChar { it.uppercaseChar() }
        }
    }
}

fun HierarchyTemplate.hierarchyProfile(): ScriptureHierarchyProfile = when (this) {
    HierarchyTemplate.CHAPTER_VERSE -> ScriptureHierarchyProfile(
        template = this,
        primaryDivisionType = ScriptureNodeType.CHAPTER,
        leafUnitType = ScriptureNodeType.VERSE,
        hierarchyDescription = "Chapter -> Verse",
    )
    HierarchyTemplate.KANDA_SARGA_SHLOKA -> ScriptureHierarchyProfile(
        template = this,
        primaryDivisionType = ScriptureNodeType.KANDA,
        secondaryDivisionType = ScriptureNodeType.SARGA,
        leafUnitType = ScriptureNodeType.SHLOKA,
        hierarchyDescription = "Kanda -> Sarga -> Shloka",
    )
    HierarchyTemplate.PARVA_ADHYAYA_SHLOKA -> ScriptureHierarchyProfile(
        template = this,
        primaryDivisionType = ScriptureNodeType.ADHYAYA,
        secondaryDivisionType = ScriptureNodeType.PARVA,
        leafUnitType = ScriptureNodeType.SHLOKA,
        hierarchyDescription = "Parva -> Adhyaya -> Shloka",
    )
    HierarchyTemplate.MANDALA_SUKTA_MANTRA -> ScriptureHierarchyProfile(
        template = this,
        primaryDivisionType = ScriptureNodeType.MANDALA,
        secondaryDivisionType = ScriptureNodeType.SUKTA,
        leafUnitType = ScriptureNodeType.MANTRA,
        hierarchyDescription = "Mandala -> Sukta -> Mantra",
    )
    HierarchyTemplate.KANDA_DOHA_CHAUPAI -> ScriptureHierarchyProfile(
        template = this,
        primaryDivisionType = ScriptureNodeType.KANDA,
        leafUnitType = ScriptureNodeType.DOHA,
        hierarchyDescription = "Kanda -> Doha / Chaupai / Soratha",
    )
    HierarchyTemplate.ADHYAYA_KHANDA_MANTRA -> ScriptureHierarchyProfile(
        template = this,
        primaryDivisionType = ScriptureNodeType.ADHYAYA,
        secondaryDivisionType = ScriptureNodeType.KHANDA,
        leafUnitType = ScriptureNodeType.MANTRA,
        hierarchyDescription = "Adhyaya / Valli -> Mantra",
    )
    HierarchyTemplate.SKANDHA_ADHYAYA_SHLOKA -> ScriptureHierarchyProfile(
        template = this,
        primaryDivisionType = ScriptureNodeType.SKANDHA,
        secondaryDivisionType = ScriptureNodeType.ADHYAYA,
        leafUnitType = ScriptureNodeType.SHLOKA,
        hierarchyDescription = "Skandha -> Adhyaya -> Shloka",
    )
    HierarchyTemplate.PADA_SUTRA -> ScriptureHierarchyProfile(
        template = this,
        primaryDivisionType = ScriptureNodeType.PADA,
        leafUnitType = ScriptureNodeType.SUTRA,
        hierarchyDescription = "Pada -> Sutra",
    )
    HierarchyTemplate.STHANA_ADHYAYA_SHLOKA -> ScriptureHierarchyProfile(
        template = this,
        primaryDivisionType = ScriptureNodeType.STHANA,
        secondaryDivisionType = ScriptureNodeType.ADHYAYA,
        leafUnitType = ScriptureNodeType.SHLOKA,
        hierarchyDescription = "Sthana -> Adhyaya -> Shloka",
    )
    HierarchyTemplate.STOTRA_VERSE -> ScriptureHierarchyProfile(
        template = this,
        primaryDivisionType = ScriptureNodeType.DIVISION,
        leafUnitType = ScriptureNodeType.SHLOKA,
        hierarchyDescription = "Division -> Shloka",
    )
}

@Serializable
enum class LanguageCoverageStatus(val label: String) {
    AVAILABLE_OFFLINE("Available Offline"),
    AVAILABLE_ONLINE("Available Online"),
    PARTIALLY_AVAILABLE("Partially Available"),
    NOT_YET_AVAILABLE("Not Yet Available"),
    TRANSLATION_NOT_VERIFIED("Translation Not Verified"),
    FONT_OR_RENDERING_ISSUE("Font or Rendering Issue"),
}

@Serializable
data class LanguageCoverageEntry(
    val roleLabel: String,
    val languageCode: String,
    val languageName: String,
    val scriptCode: String? = null,
    val status: LanguageCoverageStatus,
    val isTransliterationOnly: Boolean = false,
    val detail: String,
)

@Serializable
enum class DecorativeMandalaStyle(
    val displayName: String,
    val description: String,
) {
    ODIA_JHOTI("Odia Jhoti", "Delicate Odishan rice-paste inspired lotus & vine rings"),
    LOTUS_MANDALA("Lotus Mandala", "Layered eight- and sixteen-petal sacred padma geometry"),
    MINIMAL_SACRED_GEOMETRY("Minimal Sacred Geometry", "Subtle concentric bindu and compass arcs"),
    TEMPLE_GEOMETRY("Temple Geometry", "Kalinga rekha-deula inspired stepped shrine symmetry"),
    MANUSCRIPT_BORDER("Manuscript Border", "Palm-leaf pothi corner ornaments and filigree rules"),
    OM_HALO("Om Halo", "Soft radiant aura framing the sacred pranava"),
}

@Serializable
data class AiInferencePreferences(
    val contextLength: Int = 2048,
    val temperature: Float = 0.35f,
    val topP: Float = 0.92f,
    val topK: Int = 20,
    val maxTokens: Int = 768,
    val ragTopK: Int = 5,
    val strictCitationVerification: Boolean = true,
    val conciseResponses: Boolean = false,
    val includePersonalNotesByDefault: Boolean = false,
    val browserAiCrossCheckScriptures: Boolean = true,
)
