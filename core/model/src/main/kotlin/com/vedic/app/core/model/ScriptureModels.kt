package com.vedic.app.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class HierarchyTemplate {
    CHAPTER_VERSE,
    KANDA_SARGA_SHLOKA,
    PARVA_ADHYAYA_SHLOKA,
    MANDALA_SUKTA_MANTRA,
    KANDA_DOHA_CHAUPAI,
    ADHYAYA_KHANDA_MANTRA,
    SKANDHA_ADHYAYA_SHLOKA,
    PADA_SUTRA,
    STHANA_ADHYAYA_SHLOKA,
    STOTRA_VERSE,
}

@Serializable
enum class AvailabilityStatus {
    BUNDLED,
    DOWNLOADABLE,
    PARTIAL,
    UNAVAILABLE,
}

@Serializable
enum class ExplanationClassification {
    VERIFIED_PUBLISHED_COMMENTARY,
    SCHOLAR_REVIEWED,
    EDITORIAL,
    AI_GENERATED,
    USER_CREATED,
}

@Serializable
enum class AudioSourceClassification(val displayLabel: String) {
    AUTHENTIC_CHANT("Authentic Chant"),
    SYNTHETIC_TTS("Synthetic TTS"),
}

@Serializable
enum class ScriptureCategory {
    SHRUTI_VEDAS,
    UPANISHADS,
    ITIHASA_EPICS,
    PURANAS,
    DEVOTIONAL_REGIONAL,
    DHARMA_SMRITI,
    PHILOSOPHY_YOGA,
    AYURVEDA,
    JYOTISHA_ASTRONOMY,
}

@Serializable
data class LicenseMetadata(
    val licenseId: String,
    val spdxId: String,
    val name: String,
    val url: String,
    val isPublicDomain: Boolean,
    val allowsCommercial: Boolean,
    val requiresAttribution: Boolean,
    val requiresShareAlike: Boolean,
)

@Serializable
data class SourceProvenance(
    val sourceId: String,
    val name: String,
    val repositoryUrl: String,
    val commitHash: String?,
    val editor: String?,
)

@Serializable
data class ScriptureSummary(
    val id: String,
    val category: ScriptureCategory,
    val originalTitle: String,
    val romanTitle: String,
    val subtitle: String,
    val primaryLanguageCode: String,
    val primaryScriptCode: String,
    val hierarchyTemplate: HierarchyTemplate,
    val totalVerses: Int,
    val availability: AvailabilityStatus,
    val isFavorite: Boolean = false,
)
