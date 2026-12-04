package com.vedic.app.core.rag

import com.vedic.app.core.database.corpus.CorpusDao
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Extracts every verse reference or canonical URN mentioned in an AI response and verifies
 * it against the local `VedicCorpusDatabase` before allowing clickable citations in UI.
 */
@Singleton
class CitationValidator @Inject constructor(
    private val corpusDao: CorpusDao,
) {
    private val urnRegex = Regex("\\bvedic:([a-z0-9_-]+):(\\d{1,3}(?:\\.\\d{1,3})*)\\b", RegexOption.IGNORE_CASE)
    private val textualRefRegex = Regex(
        "\\b(?:(?:Srimad\\s+)?Bhagavad\\s+Gita|Gita|BG)\\s+(?:Ch(?:apter)?\\.?\\s*)?(\\d{1,2})\\s*(?:[:.]|\\s+Verse\\s+)(\\d{1,3})\\b",
        RegexOption.IGNORE_CASE,
    )
    private val bracketShortRefRegex = Regex("\\[(?:BG\\s*)?(\\d{1,2})[.:](\\d{1,3})]", RegexOption.IGNORE_CASE)

    suspend fun auditAndVerify(
        rawContent: String,
        defaultScriptureId: String = "bhagavad-gita",
    ): CitationAuditResult {
        data class Candidate(
            val rawMention: String,
            val explicitUrn: String?,
            val scriptureId: String,
            val canonicalRef: String,
        )

        val candidates = linkedMapOf<String, Candidate>()

        urnRegex.findAll(rawContent).forEach { m ->
            val urn = m.value.lowercase()
            val code = m.groupValues[1].lowercase()
            val canonicalRef = m.groupValues[2]
            val scriptureId = when (code) {
                "bg", "bhagavad-gita" -> "bhagavad-gita"
                else -> code
            }
            candidates.putIfAbsent(urn, Candidate(m.value, urn, scriptureId, canonicalRef))
        }

        textualRefRegex.findAll(rawContent).forEach { m ->
            val ref = "${m.groupValues[1].toInt()}.${m.groupValues[2].toInt()}"
            val key = "$defaultScriptureId:$ref"
            candidates.putIfAbsent(key, Candidate(m.value, null, defaultScriptureId, ref))
        }

        bracketShortRefRegex.findAll(rawContent).forEach { m ->
            val ref = "${m.groupValues[1].toInt()}.${m.groupValues[2].toInt()}"
            val key = "$defaultScriptureId:$ref"
            candidates.putIfAbsent(key, Candidate(m.value, null, defaultScriptureId, ref))
        }

        val verified = mutableListOf<ValidatedCitation>()
        val rejected = mutableListOf<String>()
        var updatedText = rawContent

        candidates.values.forEach { candidate ->
            val verse = if (candidate.explicitUrn != null) {
                corpusDao.getVerseByUrn(candidate.explicitUrn)
                    ?: corpusDao.getVerseByCanonicalRef(candidate.scriptureId, candidate.canonicalRef)
            } else {
                corpusDao.getVerseByCanonicalRef(candidate.scriptureId, candidate.canonicalRef)
            }

            if (verse != null) {
                val translations = corpusDao.getTranslationsForVerse(verse.passageUrn)
                val preview = translations.firstOrNull()?.text?.take(120)
                    ?: verse.originalText.lineSequence().firstOrNull()?.take(80).orEmpty()
                val labelPrefix = when (verse.scriptureId) {
                    "bhagavad-gita" -> "Bhagavad Gita"
                    else -> verse.scriptureId.replace('-', ' ').replaceFirstChar { it.uppercase() }
                }
                if (verified.none { it.canonicalUrn == verse.passageUrn }) {
                    verified += ValidatedCitation(
                        rawMention = candidate.rawMention,
                        canonicalUrn = verse.passageUrn,
                        scriptureId = verse.scriptureId,
                        canonicalRef = verse.canonicalRef,
                        displayLabel = "$labelPrefix ${verse.canonicalRef}",
                        previewText = preview,
                        isVerified = true,
                    )
                }
            } else {
                rejected += candidate.rawMention
                updatedText = updatedText.replace(
                    candidate.rawMention,
                    "${candidate.rawMention} [unverified reference]",
                )
            }
        }

        return CitationAuditResult(
            verifiedCitations = verified,
            rejectedMentions = rejected.distinct(),
            annotatedContent = updatedText,
        )
    }
}
