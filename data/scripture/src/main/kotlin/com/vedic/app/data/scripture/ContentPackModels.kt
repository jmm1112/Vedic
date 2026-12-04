package com.vedic.app.data.scripture

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PackCatalogDocument(
    val schemaVersion: String = "1.0.0",
    val packs: List<PackCatalogEntry> = emptyList(),
)

@Serializable
data class PackCatalogEntry(
    val packId: String,
    val scriptureId: String,
    val editionId: String,
    val romanTitle: String,
    val originalTitle: String,
    val category: String,
    val primaryLanguageCode: String,
    val licenseId: String,
    val verseCount: Int,
    val assetPath: String,
    val sha256: String,
    val sizeBytes: Long,
    val downloadUrl: String? = null,
)

@Serializable
internal data class PackedMetaDocument(
    val scripture: PackedScriptureDto,
    val edition: PackedEditionDto,
    val sources: List<PackedSourceDto>,
    val licenses: List<PackedLicenseDto>,
    val sections: List<PackedSectionDto>,
)

@Serializable
internal data class PackedScriptureDto(
    val id: String,
    val category: String,
    val originalTitle: String,
    val romanTitle: String,
    val subtitle: String,
    val primaryLanguageCode: String,
    val primaryScriptCode: String,
    val hierarchyTemplate: String,
    val totalVerses: Int,
    val availabilityStatus: String,
    val recensionNote: String? = null,
)

@Serializable
internal data class PackedEditionDto(
    val id: String,
    val scriptureId: String,
    val slug: String,
    val title: String,
    val recension: String,
    val tradition: String? = null,
    val publicationYear: Int? = null,
    val sourceId: String,
    val licenseId: String,
    val contentVersion: String,
)

@Serializable
internal data class PackedSourceDto(
    val sourceId: String,
    val name: String,
    val repositoryUrl: String,
    val commitHash: String? = null,
    val retrievedAt: String,
    val editor: String? = null,
    val notes: String? = null,
)

@Serializable
internal data class PackedLicenseDto(
    @SerialName("license_id") val licenseId: String,
    @SerialName("spdx_id") val spdxId: String,
    val name: String,
    val url: String,
    @SerialName("is_public_domain") val isPublicDomain: Boolean,
    @SerialName("allows_commercial") val allowsCommercial: Boolean,
    @SerialName("requires_attribution") val requiresAttribution: Boolean,
    @SerialName("requires_share_alike") val requiresShareAlike: Boolean,
)

@Serializable
internal data class PackedSectionDto(
    val id: String,
    val editionId: String,
    val parentSectionId: String? = null,
    val levelName: String,
    val sectionNumber: Int,
    val code: String,
    val titleOriginal: String,
    val titleEn: String,
    val titleHi: String? = null,
    val titleOr: String? = null,
    val summary: String? = null,
    val verseCount: Int,
    val displayOrder: Int,
)

@Serializable
internal data class PackedTranslationDto(
    val language: String,
    val translatorId: String,
    val translatorName: String,
    val text: String,
    val sourceId: String,
    val licenseId: String,
    val classification: String,
)

@Serializable
internal data class PackedCommentaryDto(
    val language: String,
    val authorId: String,
    val authorName: String,
    val tradition: String? = null,
    val text: String,
    val sourceId: String,
    val licenseId: String,
    val classification: String,
)

@Serializable
internal data class PackedCrossRefDto(
    val targetUrn: String,
    val relationType: String,
    val note: String? = null,
)

@Serializable
internal data class PackedPassageDto(
    val passageUrn: String,
    val scriptureId: String,
    val editionId: String,
    val sectionNumber: Int,
    val canonicalRef: String,
    val verseOrder: Int,
    val speaker: String? = null,
    val meter: String? = null,
    val primaryLanguage: String,
    val primaryScript: String,
    val originalText: String,
    val normalizedSearchText: String,
    val transliterationIast: String? = null,
    val wordMeaningsRaw: String? = null,
    val contentChecksum: String,
    val isVariantRecension: Boolean = false,
    val translations: List<PackedTranslationDto> = emptyList(),
    val commentaries: List<PackedCommentaryDto> = emptyList(),
    val crossReferences: List<PackedCrossRefDto> = emptyList(),
)

sealed interface PackInstallState {
    data object Idle : PackInstallState
    data class Installing(val progressPercent: Int, val stage: String) : PackInstallState
    data class Failed(val reason: String) : PackInstallState
}

data class PackInstallResult(
    val scriptureId: String,
    val verseCount: Int,
    val reconciledAnchors: Int,
    val sha256: String,
)
