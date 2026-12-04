package com.vedic.app.core.rag

import kotlinx.serialization.Serializable

@Serializable
data class ValidatedCitation(
    val rawMention: String,
    val canonicalUrn: String,
    val scriptureId: String,
    val canonicalRef: String,
    val displayLabel: String,
    val previewText: String,
    val isVerified: Boolean,
)

data class RetrievedPassageChunk(
    val passageUrn: String,
    val scriptureId: String,
    val canonicalRef: String,
    val speaker: String?,
    val originalText: String,
    val transliterationIast: String?,
    val translationText: String?,
    val translatorName: String?,
    val provenanceLabel: String,
    val score: Double,
)

data class RetrievedNoteSnippet(
    val noteId: String,
    val title: String,
    val excerpt: String,
    val score: Double,
)

data class RagContextBundle(
    val passages: List<RetrievedPassageChunk>,
    val notes: List<RetrievedNoteSnippet>,
    val promptBlock: String,
    val retrievedUrns: List<String>,
)

data class CitationAuditResult(
    val verifiedCitations: List<ValidatedCitation>,
    val rejectedMentions: List<String>,
    val annotatedContent: String,
)
