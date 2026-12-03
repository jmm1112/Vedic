package com.vedic.app.core.database.corpus

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Fts4
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "content_licenses")
data class ContentLicenseEntity(
    @PrimaryKey @ColumnInfo(name = "license_id") val licenseId: String,
    @ColumnInfo(name = "spdx_id") val spdxId: String,
    val name: String,
    val url: String,
    @ColumnInfo(name = "is_public_domain") val isPublicDomain: Boolean,
    @ColumnInfo(name = "allows_commercial") val allowsCommercial: Boolean,
    @ColumnInfo(name = "requires_attribution") val requiresAttribution: Boolean,
    @ColumnInfo(name = "requires_share_alike") val requiresShareAlike: Boolean,
)

@Entity(tableName = "content_sources")
data class ContentSourceEntity(
    @PrimaryKey @ColumnInfo(name = "source_id") val sourceId: String,
    val name: String,
    @ColumnInfo(name = "repository_url") val repositoryUrl: String,
    @ColumnInfo(name = "commit_hash") val commitHash: String?,
    @ColumnInfo(name = "retrieved_at") val retrievedAt: String,
    val editor: String?,
    val notes: String?,
)

@Entity(tableName = "scriptures")
data class ScriptureEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "category") val category: String,
    @ColumnInfo(name = "original_title") val originalTitle: String,
    @ColumnInfo(name = "roman_title") val romanTitle: String,
    val subtitle: String,
    @ColumnInfo(name = "primary_language_code") val primaryLanguageCode: String,
    @ColumnInfo(name = "primary_script_code") val primaryScriptCode: String,
    @ColumnInfo(name = "hierarchy_template") val hierarchyTemplate: String,
    @ColumnInfo(name = "total_verses") val totalVerses: Int,
    @ColumnInfo(name = "availability_status") val availabilityStatus: String,
    @ColumnInfo(name = "recension_note") val recensionNote: String?,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
)

@Entity(
    tableName = "editions",
    foreignKeys = [
        ForeignKey(
            entity = ScriptureEntity::class,
            parentColumns = ["id"],
            childColumns = ["scripture_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = ContentSourceEntity::class,
            parentColumns = ["source_id"],
            childColumns = ["source_id"],
        ),
        ForeignKey(
            entity = ContentLicenseEntity::class,
            parentColumns = ["license_id"],
            childColumns = ["license_id"],
        ),
    ],
    indices = [
        Index("scripture_id"),
        Index("source_id"),
        Index("license_id"),
    ],
)
data class EditionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "scripture_id") val scriptureId: String,
    val slug: String,
    val title: String,
    val recension: String,
    val tradition: String?,
    @ColumnInfo(name = "publication_year") val publicationYear: Int?,
    @ColumnInfo(name = "source_id") val sourceId: String,
    @ColumnInfo(name = "license_id") val licenseId: String,
    @ColumnInfo(name = "content_version") val contentVersion: String,
)

@Entity(
    tableName = "sections",
    foreignKeys = [
        ForeignKey(
            entity = EditionEntity::class,
            parentColumns = ["id"],
            childColumns = ["edition_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("edition_id"),
        Index("parent_section_id"),
        Index("display_order"),
    ],
)
data class SectionEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "edition_id") val editionId: String,
    @ColumnInfo(name = "parent_section_id") val parentSectionId: String?,
    @ColumnInfo(name = "level_name") val levelName: String,
    @ColumnInfo(name = "section_number") val sectionNumber: Int,
    val code: String,
    @ColumnInfo(name = "title_original") val titleOriginal: String,
    @ColumnInfo(name = "title_en") val titleEn: String,
    @ColumnInfo(name = "title_hi") val titleHi: String?,
    @ColumnInfo(name = "title_or") val titleOr: String?,
    val summary: String?,
    @ColumnInfo(name = "verse_count") val verseCount: Int,
    @ColumnInfo(name = "display_order") val displayOrder: Int,
)

@Entity(
    tableName = "verses",
    foreignKeys = [
        ForeignKey(
            entity = EditionEntity::class,
            parentColumns = ["id"],
            childColumns = ["edition_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = SectionEntity::class,
            parentColumns = ["id"],
            childColumns = ["section_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["edition_id", "section_id", "verse_order"]),
        Index(value = ["section_id", "verse_order"]),
        Index(value = ["scripture_id", "canonical_ref"]),
    ],
)
data class VerseEntity(
    @PrimaryKey @ColumnInfo(name = "passage_urn") val passageUrn: String,
    @ColumnInfo(name = "scripture_id") val scriptureId: String,
    @ColumnInfo(name = "edition_id") val editionId: String,
    @ColumnInfo(name = "section_id") val sectionId: String,
    @ColumnInfo(name = "canonical_ref") val canonicalRef: String,
    @ColumnInfo(name = "verse_order") val verseOrder: Int,
    val speaker: String?,
    val meter: String?,
    @ColumnInfo(name = "original_text") val originalText: String,
    @ColumnInfo(name = "normalized_search_text") val normalizedSearchText: String,
    @ColumnInfo(name = "transliteration_iast") val transliterationIast: String?,
    @ColumnInfo(name = "word_meanings_raw") val wordMeaningsRaw: String?,
    @ColumnInfo(name = "search_translations_blob") val searchTranslationsBlob: String,
    @ColumnInfo(name = "content_checksum") val contentChecksum: String,
    @ColumnInfo(name = "is_variant_recension") val isVariantRecension: Boolean = false,
)

@Fts4(contentEntity = VerseEntity::class)
@Entity(tableName = "verses_fts")
data class VerseFtsEntity(
    @ColumnInfo(name = "passage_urn") val passageUrn: String,
    @ColumnInfo(name = "scripture_id") val scriptureId: String,
    @ColumnInfo(name = "canonical_ref") val canonicalRef: String,
    @ColumnInfo(name = "original_text") val originalText: String,
    @ColumnInfo(name = "normalized_search_text") val normalizedSearchText: String,
    @ColumnInfo(name = "transliteration_iast") val transliterationIast: String?,
    @ColumnInfo(name = "search_translations_blob") val searchTranslationsBlob: String,
)

@Entity(
    tableName = "translations",
    foreignKeys = [
        ForeignKey(
            entity = VerseEntity::class,
            parentColumns = ["passage_urn"],
            childColumns = ["passage_urn"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["passage_urn", "language_code"]),
    ],
)
data class TranslationEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "passage_urn") val passageUrn: String,
    @ColumnInfo(name = "language_code") val languageCode: String,
    @ColumnInfo(name = "translator_id") val translatorId: String,
    @ColumnInfo(name = "translator_name") val translatorName: String,
    @ColumnInfo(name = "source_id") val sourceId: String,
    @ColumnInfo(name = "license_id") val licenseId: String,
    val classification: String,
    val text: String,
    @ColumnInfo(name = "content_checksum") val contentChecksum: String,
)

@Entity(
    tableName = "commentaries",
    foreignKeys = [
        ForeignKey(
            entity = VerseEntity::class,
            parentColumns = ["passage_urn"],
            childColumns = ["passage_urn"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["passage_urn", "language_code"]),
    ],
)
data class CommentaryEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "passage_urn") val passageUrn: String,
    @ColumnInfo(name = "language_code") val languageCode: String,
    @ColumnInfo(name = "author_id") val authorId: String,
    @ColumnInfo(name = "author_name") val authorName: String,
    val tradition: String?,
    @ColumnInfo(name = "source_id") val sourceId: String,
    @ColumnInfo(name = "license_id") val licenseId: String,
    val classification: String,
    val text: String,
)

@Entity(
    tableName = "explanations",
    foreignKeys = [
        ForeignKey(
            entity = VerseEntity::class,
            parentColumns = ["passage_urn"],
            childColumns = ["passage_urn"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["passage_urn", "language_code", "section_type"]),
    ],
)
data class ExplanationEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "passage_urn") val passageUrn: String,
    @ColumnInfo(name = "language_code") val languageCode: String,
    @ColumnInfo(name = "section_type") val sectionType: String,
    val classification: String,
    val body: String,
    @ColumnInfo(name = "model_id") val modelId: String?,
    @ColumnInfo(name = "generated_at_epoch_ms") val generatedAtEpochMs: Long?,
)

@Entity(
    tableName = "cross_references",
    indices = [
        Index("source_urn"),
        Index("target_urn"),
    ],
)
data class CrossReferenceEntity(
    @PrimaryKey val id: String,
    @ColumnInfo(name = "source_urn") val sourceUrn: String,
    @ColumnInfo(name = "target_urn") val targetUrn: String,
    @ColumnInfo(name = "relation_type") val relationType: String,
    val note: String?,
)
