package com.vedic.app.core.rag

import com.vedic.app.core.database.corpus.CorpusDao
import com.vedic.app.core.database.corpus.VerseEntity
import com.vedic.app.core.database.user.UserKnowledgeDao
import com.vedic.app.data.scripture.FtsQueryBuilder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScriptureRagRetriever @Inject constructor(
    private val corpusDao: CorpusDao,
    private val userKnowledgeDao: UserKnowledgeDao,
) {
    private val inlineRefRegex = Regex("(?:vedic:bg:|bg\\s*|gita\\s*)?(\\d{1,2})[.:](\\d{1,3})", RegexOption.IGNORE_CASE)
    private val stopwords = setOf(
        "what", "does", "the", "bhagavad", "gita", "say", "about", "explain", "meaning", "of",
        "verse", "chapter", "how", "why", "when", "where", "which", "who", "and", "or", "in",
        "to", "for", "with", "on", "is", "are", "was", "were", "can", "you", "me", "my", "please",
    )

    suspend fun retrieveContext(
        query: String,
        focusPassageUrn: String? = null,
        includeUserNotes: Boolean = false,
        maxPassages: Int = 5,
        maxNotes: Int = 3,
    ): RagContextBundle {
        val candidateVerses = linkedMapOf<String, Pair<VerseEntity, Double>>()

        if (!focusPassageUrn.isNullOrBlank()) {
            corpusDao.getVerseByUrn(focusPassageUrn)?.let { verse ->
                candidateVerses[verse.passageUrn] = verse to 1.0
            }
        }

        inlineRefRegex.findAll(query).forEach { match ->
            val ref = "${match.groupValues[1].toInt()}.${match.groupValues[2].toInt()}"
            corpusDao.getVerseByCanonicalRef("bhagavad-gita", ref)?.let { verse ->
                candidateVerses.putIfAbsent(verse.passageUrn, verse to 0.96)
            }
        }

        val keywords = query
            .lowercase()
            .replace(Regex("[^\\p{L}\\p{N}\\s]"), " ")
            .split(Regex("\\s+"))
            .filter { it.length >= 3 && it !in stopwords }
            .distinct()
            .take(5)

        val keywordQuery = FtsQueryBuilder.toSafeFtsPrefixQuery(
            if (keywords.isNotEmpty()) keywords.joinToString(" OR ") else query,
        )

        if (!keywordQuery.isNullOrBlank()) {
            // Execute safe prefix AND query first, then broader per-keyword queries for recall
            val andSafeQuery = FtsQueryBuilder.toSafeFtsPrefixQuery(keywords.joinToString(" "))
            if (!andSafeQuery.isNullOrBlank()) {
                runCatching { corpusDao.searchVersesFts(andSafeQuery, limit = maxPassages) }
                    .getOrDefault(emptyList())
                    .forEachIndexed { idx, v ->
                        candidateVerses.putIfAbsent(v.passageUrn, v to (0.90 - idx * 0.04))
                    }
            }
            keywords.forEach { kw ->
                if (candidateVerses.size >= maxPassages * 2) return@forEach
                FtsQueryBuilder.toSafeFtsPrefixQuery(kw)?.let { safeSingle ->
                    runCatching { corpusDao.searchVersesFts(safeSingle, limit = maxPassages) }
                        .getOrDefault(emptyList())
                        .forEachIndexed { idx, v ->
                            candidateVerses.putIfAbsent(v.passageUrn, v to (0.75 - idx * 0.05))
                        }
                }
            }
        }

        val orderedVerses = candidateVerses.values
            .sortedByDescending { it.second }
            .take(maxPassages)

        val translationsByUrn = if (orderedVerses.isNotEmpty()) {
            corpusDao.getTranslationsForVerses(orderedVerses.map { it.first.passageUrn })
                .groupBy { it.passageUrn }
        } else {
            emptyMap()
        }

        val passageChunks = orderedVerses.map { (verse, score) ->
            val translations = translationsByUrn[verse.passageUrn].orEmpty()
            val bestTranslation = translations.firstOrNull { it.languageCode == "en" }
                ?: translations.firstOrNull()
            RetrievedPassageChunk(
                passageUrn = verse.passageUrn,
                scriptureId = verse.scriptureId,
                canonicalRef = verse.canonicalRef,
                speaker = verse.speaker,
                originalText = verse.originalText,
                transliterationIast = verse.transliterationIast,
                translationText = bestTranslation?.text,
                translatorName = bestTranslation?.translatorName,
                provenanceLabel = bestTranslation?.classification ?: "VERIFIED_SOURCE",
                score = score,
            )
        }

        val noteSnippets = if (includeUserNotes) {
            val queryTokens = keywords.ifEmpty { listOf(query) }
            val matchedNotes = linkedMapOf<String, Pair<com.vedic.app.core.database.user.NoteEntity, Double>>()
            queryTokens.forEach { kw ->
                FtsQueryBuilder.toSafeFtsPrefixQuery(kw)?.let { safeQuery ->
                    runCatching { userKnowledgeDao.searchNotesFts(safeQuery) }
                        .getOrDefault(emptyList())
                        .forEach { note ->
                            val existingScore = matchedNotes[note.id]?.second ?: 0.0
                            matchedNotes[note.id] = note to (existingScore + 1.0)
                        }
                }
            }
            matchedNotes.values
                .sortedByDescending { it.second }
                .take(maxNotes)
                .map { (note, score) ->
                    RetrievedNoteSnippet(
                        noteId = note.id,
                        title = note.title,
                        excerpt = note.markdownBody.take(500),
                        score = score,
                    )
                }
        } else {
            emptyList()
        }

        return RagContextBundle(
            passages = passageChunks,
            notes = noteSnippets,
            promptBlock = PromptInjectionGuard.formatUntrustedReferenceBlock(passageChunks, noteSnippets),
            retrievedUrns = passageChunks.map { it.passageUrn },
        )
    }
}
