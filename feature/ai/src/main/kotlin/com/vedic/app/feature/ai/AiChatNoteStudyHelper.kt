package com.vedic.app.feature.ai

import com.vedic.app.core.ai.AiAttachmentPayload
import com.vedic.app.core.ai.AiConversationModel
import com.vedic.app.core.ai.AiMessageModel
import com.vedic.app.core.ai.AiProviderProfile
import com.vedic.app.core.ai.DeviceAiCapability
import com.vedic.app.core.ai.LocalAiModelInfo
import com.vedic.app.core.ai.ProviderConnectionCheckResult
import com.vedic.app.core.ai.VedicAiMode
import com.vedic.app.data.learning.LearningRepository
import com.vedic.app.data.notes.NoteModel
import com.vedic.app.data.notes.NotesRepository

internal data class AiCoreBundle(
    val providers: List<AiProviderProfile>,
    val localModels: List<LocalAiModelInfo>,
    val conversations: List<AiConversationModel>,
    val messages: List<AiMessageModel>,
    val localOnly: Boolean,
    val permanentCloudConsent: Boolean,
    val notes: List<NoteModel>,
    val aiResponseLanguageCode: String,
)

internal object AiChatNoteStudyHelper {

    suspend fun saveAssistantReplyAsNote(
        notesRepository: NotesRepository,
        focusPassageUrn: String?,
        message: AiMessageModel,
    ) {
        val title = focusPassageUrn?.let { "AI Study Note · ${it.removePrefix("vedic:")}" }
            ?: "Vedic AI Study Note"
        val citationsBlock = if (message.verifiedCitations.isNotEmpty()) {
            "\n\n### Verified References\n" + message.verifiedCitations.joinToString("\n") {
                "- ${it.displayLabel} (${it.canonicalUrn})"
            }
        } else {
            ""
        }
        val body = "> Generated with AI assistance — verify against primary Sanskrit commentary.\n\n" +
            message.content + citationsBlock
        notesRepository.saveNote(
            noteId = null,
            title = title,
            markdownBody = body,
            aiAssistedSummary = "AI-assisted study export (${message.verifiedCitations.size} verified citations)",
            tags = listOf("vedic-ai", "ai-assisted"),
            saveVersionSnapshot = true,
            changeOrigin = "AI_EXPORT",
        )
    }

    suspend fun appendAssistantReplyToNote(
        notesRepository: NotesRepository,
        noteId: String,
        message: AiMessageModel,
    ): String? {
        val note = notesRepository.getNoteById(noteId) ?: return null
        val block = buildString {
            appendLine("### Vedic AI Study Insight (AI-Assisted)")
            appendLine(message.content.trim())
            if (message.verifiedCitations.isNotEmpty()) {
                appendLine()
                appendLine("References: " + message.verifiedCitations.joinToString(", ") { it.canonicalUrn })
            }
        }
        notesRepository.appendToNote(
            noteId = noteId,
            markdownToAppend = block,
            changeOrigin = "AI_ASSISTED",
        )
        return note.title
    }

    suspend fun createFlashcardsFromReply(
        learningRepository: LearningRepository,
        focusPassageUrn: String?,
        message: AiMessageModel,
    ): Int {
        val lines = message.content.lines().map { it.trim() }.filter { it.isNotBlank() }
        val pairs = mutableListOf<Pair<String, String>>()
        val separatorRegex = Regex("^[-*•\\d.)\\s]*([^:\\-—]{2,36})\\s*[:\\-—]\\s*(.{4,160})$")
        for (line in lines) {
            val match = separatorRegex.find(line)
            if (match != null) {
                val term = match.groupValues[1].replace("**", "").trim()
                val meaning = match.groupValues[2].replace("**", "").trim()
                if (term.isNotBlank() && meaning.isNotBlank()) {
                    pairs += term to meaning
                }
            }
            if (pairs.size >= 5) break
        }
        val urn = message.verifiedCitations.firstOrNull()?.canonicalUrn ?: focusPassageUrn
        if (pairs.isEmpty()) {
            learningRepository.saveVocabularyTerm(
                termDevaOrIast = focusPassageUrn?.removePrefix("vedic:") ?: "Vedic Insight",
                meaningEn = message.content.take(160),
                passageUrn = urn,
            )
            return 1
        }
        pairs.forEach { (term, meaning) ->
            learningRepository.saveVocabularyTerm(
                termDevaOrIast = term,
                meaningEn = meaning,
                passageUrn = urn,
            )
        }
        return pairs.size
    }

    suspend fun applyPreviewSummaryToTargetNote(
        notesRepository: NotesRepository,
        noteId: String,
        summaryText: String,
    ): String? {
        val note = notesRepository.getNoteById(noteId) ?: return null
        notesRepository.saveNote(
            noteId = note.id,
            title = note.title,
            markdownBody = note.markdownBody,
            aiAssistedSummary = summaryText.take(320),
            notebookId = note.notebookId,
            tags = note.tags.map { it.name },
            isPinned = note.isPinned,
            saveVersionSnapshot = true,
            changeOrigin = "AI_ASSISTED",
        )
        return note.title
    }

    fun resolveAiModeFromName(raw: String): VedicAiMode {
        runCatching { VedicAiMode.valueOf(raw) }.getOrNull()?.let { return it }
        return MODE_ALIASES[raw.uppercase()] ?: VedicAiMode.GENERAL_ASK
    }

    @Suppress("UNCHECKED_CAST")
    fun buildUiState(
        values: Array<Any?>,
        targetNoteId: String?,
        targetNoteTitle: String?,
        streamingRefs: List<String>,
        deviceCapability: DeviceAiCapability?,
    ): AiChatUiState {
        val core = values[0] as AiCoreBundle
        val convId = values[1] as String?
        val mode = values[2] as VedicAiMode
        val focusAndPrefill = values[3] as Pair<String?, String?>
        val flags = values[4] as List<Any?>
        val extras = values[5] as List<Any?>
        val extraTriple = extras[4] as Triple<Boolean, List<AiAttachmentPayload>, Boolean>
        val activeProvider = core.providers.firstOrNull { it.isActive } ?: core.providers.firstOrNull()
        return AiChatUiState(
            providers = core.providers,
            activeProvider = activeProvider,
            localModels = core.localModels,
            deviceCapability = deviceCapability,
            conversations = core.conversations,
            activeConversationId = convId,
            messages = core.messages,
            availableNotes = core.notes,
            selectedMode = mode,
            focusPassageUrn = focusAndPrefill.first,
            targetNoteIdForSummaryPreview = targetNoteId,
            targetNoteTitleForSummaryPreview = targetNoteTitle,
            prefillPrompt = focusAndPrefill.second,
            includePersonalNotesInRag = flags[0] as Boolean,
            webSearchEnabled = extraTriple.first && !core.localOnly,
            localOnlyAiMode = core.localOnly,
            aiResponseLanguageCode = core.aiResponseLanguageCode,
            hasPermanentCloudConsent = core.permanentCloudConsent,
            sessionConsentedProviderIds = flags[1] as Set<String>,
            pendingCloudConsent = flags[2] as PendingCloudConsent?,
            pendingAttachments = extraTriple.second,
            isProcessingAttachment = extraTriple.third,
            isStreaming = flags[3] as Boolean,
            streamingBuffer = flags[4] as String,
            streamingRetrievedRefs = streamingRefs,
            connectionCheckResult = extras[0] as ProviderConnectionCheckResult?,
            discoveredModels = extras[1] as List<String>,
            isFetchingModels = extras[2] as Boolean,
            statusBanner = extras[3] as String?,
        )
    }

    private val MODE_ALIASES: Map<String, VedicAiMode> = mapOf(
        "EXPLAIN_VERSE" to VedicAiMode.SIMPLE_EXPLANATION,
        "BEGINNER_EXPLANATION" to VedicAiMode.TEEN_BEGINNER_FRIENDLY,
        "PRACTICAL_APPLICATION" to VedicAiMode.PRACTICAL_LIFE_GUIDANCE,
        "COMPARE_COMMENTARIES" to VedicAiMode.COMMENTARY_SYNTHESIS,
        "WORD_GRAMMAR" to VedicAiMode.WORD_BY_WORD_GRAMMAR,
        "FIND_RELATED" to VedicAiMode.VERSE_COMPARISON,
        "STUDY_SUMMARY" to VedicAiMode.NOTE_SUMMARIZER,
        "NOTE_ASSISTANT" to VedicAiMode.NOTE_SUMMARIZER,
        "FLASHCARD_GEN" to VedicAiMode.FLASHCARD_QUIZ_MAKER,
        "STUDY_PLAN" to VedicAiMode.STUDY_PLAN_CREATOR,
        "CHAPTER_SUMMARY" to VedicAiMode.PHILOSOPHY_DEEP_DIVE,
        "PHILOSOPHICAL_QUERY" to VedicAiMode.PHILOSOPHY_DEEP_DIVE,
        "TRANSLATION_ASSIST" to VedicAiMode.GENERAL_ASK,
    )
}
