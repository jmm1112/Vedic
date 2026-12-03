package com.vedic.app.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class AnnotationTargetKind {
    SCRIPTURE,
    CHAPTER,
    VERSE,
    VERSE_SPAN,
    WORD,
    TEXT_RANGE,
    TRANSLATION,
    COMMENTARY,
    EXPLANATION,
    AI_MESSAGE,
}

@Serializable
enum class AnchorStatus {
    VALID,
    RELOCATED,
    ORPHANED_PRESERVED,
}

@Serializable
enum class HighlightStyle {
    BACKGROUND,
    UNDERLINE,
}

@Serializable
data class AnnotationAnchor(
    val id: String,
    val targetKind: AnnotationTargetKind,
    val scriptureId: String,
    val editionId: String,
    val sectionId: String,
    val passageUrn: PassageUrn,
    val endPassageUrn: PassageUrn? = null,
    val lineNumber: Int? = null,
    val languageCode: String,
    val scriptCode: String,
    val translationId: String? = null,
    val translatorId: String? = null,
    val commentaryId: String? = null,
    val targetField: String,
    val startOffset: Int,
    val endOffset: Int,
    val exactQuote: String,
    val prefixContext: String,
    val suffixContext: String,
    val contentVersion: String,
    val contentChecksum: String,
    val status: AnchorStatus = AnchorStatus.VALID,
)
