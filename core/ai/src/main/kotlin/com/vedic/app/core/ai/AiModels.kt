package com.vedic.app.core.ai

import com.vedic.app.core.model.ExplanationClassification
import com.vedic.app.core.network.AiClientException
import com.vedic.app.core.rag.RagContextBundle
import com.vedic.app.core.rag.ValidatedCitation
import kotlinx.serialization.Serializable

/**
 * Sixteen specialized scripture-study, language-learning, PKM, and comparative philosophy AI modes.
 */
@Serializable
enum class VedicAiMode(
    val displayName: String,
    val shortLabel: String,
    val systemDirective: String,
) {
    GENERAL_ASK(
        displayName = "Ask Vedic AI",
        shortLabel = "General",
        systemDirective = "Answer clearly and thoughtfully using only the verified retrieved passages. Distinguish literal translation from interpretation.",
    ),
    SIMPLE_EXPLANATION(
        displayName = "Simple Explanation",
        shortLabel = "Simple",
        systemDirective = "Explain the passage in plain, accessible language suitable for teenagers and beginners while keeping Sanskrit terminology accurate.",
    ),
    PHILOSOPHY_DEEP_DIVE(
        displayName = "Deep Philosophy (Vedanta & Darshanas)",
        shortLabel = "Deep Dive",
        systemDirective = "Analyze ontological, ethical, and soteriological themes carefully across classical Vedantic frameworks without anachronism.",
    ),
    WORD_BY_WORD_GRAMMAR(
        displayName = "Word & Sandhi Tutor",
        shortLabel = "Grammar",
        systemDirective = "Break down key Sanskrit compounds (samasa), sandhi splits, grammatical cases, and verb roots faithfully.",
    ),
    VERSE_COMPARISON(
        displayName = "Cross-Scripture Comparison",
        shortLabel = "Compare",
        systemDirective = "Compare the retrieved verse with other grounded verses in the context bundle, highlighting shared terms and nuanced contrasts.",
    ),
    COMMENTARY_SYNTHESIS(
        displayName = "Classical Commentary Synthesis",
        shortLabel = "Commentaries",
        systemDirective = "Summarize how traditional commentators approach this passage while noting distinct philosophical emphases.",
    ),
    PRACTICAL_LIFE_GUIDANCE(
        displayName = "Practical Life Application",
        shortLabel = "Practical",
        systemDirective = "Connect the verse's ethical insight to concrete modern daily situations without inventing dogmatic prescriptions.",
    ),
    TEEN_BEGINNER_FRIENDLY(
        displayName = "Teen & Student Guide",
        shortLabel = "Beginner",
        systemDirective = "Use encouraging analogies, zero jargon without immediate definition, and relatable study examples.",
    ),
    ODIA_EXPLANATION(
        displayName = "Odia Cultural Explanation (ଓଡ଼ିଆ)",
        shortLabel = "Odia",
        systemDirective = "Respond primarily in clear, respectful Odia (ଓଡ଼ିଆ) alongside accurate Sanskrit references, noting this is AI-assisted study commentary.",
    ),
    HINDI_EXPLANATION(
        displayName = "Hindi Cultural Explanation (हिन्दी)",
        shortLabel = "Hindi",
        systemDirective = "Respond primarily in clear standard Hindi (हिन्दी) keeping Sanskrit terms intact.",
    ),
    CHALLENGE_REFLECTION(
        displayName = "Socratic Self-Reflection",
        shortLabel = "Reflect",
        systemDirective = "Offer brief grounded insights followed by 3 thoughtful reflective journaling questions for Vedic Notes.",
    ),
    DEBATE_MULTI_SCHOOL(
        displayName = "Multi-Tradition Dialogue",
        shortLabel = "Traditions",
        systemDirective = "Present fair, balanced perspectives from Advaita, Vishishtadvaita, Dvaita, and Karma-Yoga viewpoints where relevant.",
    ),
    STUDY_PLAN_CREATOR(
        displayName = "Custom Study Plan Builder",
        shortLabel = "Plan",
        systemDirective = "Construct a structured step-by-step multi-day reading and review sequence grounded strictly in available verses.",
    ),
    FLASHCARD_QUIZ_MAKER(
        displayName = "Sanskrit Vocabulary & Quiz",
        shortLabel = "Quiz",
        systemDirective = "Generate active-recall questions and Sanskrit word-meaning pairs strictly from the retrieved passages.",
    ),
    NOTE_SUMMARIZER(
        displayName = "Note TL;DR Summarizer (Preview)",
        shortLabel = "Summarize",
        systemDirective = "Distill personal study notes into a concise 1-2 sentence TL;DR summary plus bullet takeaways for user review before saving.",
    ),
    HISTORICAL_CONTEXT_GUIDE(
        displayName = "Historical & Cultural Context",
        shortLabel = "History",
        systemDirective = "Clarify historical, epic, and literary setting of the passage clearly separating historical description from devotional symbolism.",
    ),
}

enum class AiProviderKind(
    val displayName: String,
    val isLocal: Boolean,
    val defaultBaseUrl: String,
    val defaultModel: String,
    val requiresApiKey: Boolean,
) {
    NVIDIA(
        displayName = "NVIDIA AI (NIM)",
        isLocal = false,
        defaultBaseUrl = "https://integrate.api.nvidia.com/v1",
        defaultModel = "nvidia/nemotron-3-ultra-550b-a55b",
        requiresApiKey = true,
    ),
    GEMINI(
        displayName = "Google Gemini",
        isLocal = false,
        defaultBaseUrl = "https://generativelanguage.googleapis.com",
        defaultModel = "gemini-2.5-flash",
        requiresApiKey = true,
    ),
    OPENAI_COMPATIBLE(
        displayName = "OpenAI / Compatible API",
        isLocal = false,
        defaultBaseUrl = "https://api.openai.com/v1",
        defaultModel = "gpt-4o-mini",
        requiresApiKey = true,
    ),
    KEYLESS_CLOUD(
        displayName = "Free Keyless AI / Gateway",
        isLocal = false,
        defaultBaseUrl = "https://text.pollinations.ai/openai",
        defaultModel = "openai-fast",
        requiresApiKey = false,
    ),
    AI_HORDE(
        displayName = "AI Horde (Volunteer Grid)",
        isLocal = false,
        defaultBaseUrl = "https://aihorde.net/api",
        defaultModel = "auto",
        requiresApiKey = false,
    ),
    ANTHROPIC(
        displayName = "Anthropic Claude",
        isLocal = false,
        defaultBaseUrl = "https://api.anthropic.com",
        defaultModel = "claude-sonnet-4-20250514",
        requiresApiKey = true,
    ),
    OLLAMA(
        displayName = "Ollama (Local / LAN)",
        isLocal = true,
        defaultBaseUrl = "http://127.0.0.1:11434",
        defaultModel = "gemma3:4b",
        requiresApiKey = false,
    ),
    LITERT_LM(
        displayName = "On-Device LiteRT-LM",
        isLocal = true,
        defaultBaseUrl = "local://litert-lm",
        defaultModel = "unconfigured",
        requiresApiKey = false,
    ),
}

data class StructuredVerseInsight(
    val simpleExplanation: String,
    val realLifeApplication: String,
    val keyPhilosophicalThemes: String,
    val sectionNarrativeContext: String,
    val historicalTextualContext: String,
    val translatedText: String? = null,
    val wordMeanings: String? = null,
)

enum class LiteRtBackendPreference {
    CPU,
    GPU,
}

data class AiProviderProfile(
    val id: String,
    val kind: AiProviderKind,
    val displayName: String,
    val baseUrl: String,
    val defaultModel: String,
    val isLocal: Boolean,
    val isActive: Boolean,
    val hasApiKeyConfigured: Boolean = false,
    val isApiKeyVerified: Boolean = false,
) {
    /**
     * Local/LAN self-hosted servers (such as Ollama or localhost llama.cpp) do not require
     * a verified cloud API key gate even if they use the OpenAI-compatible protocol.
     */
    val requiresAuthKey: Boolean
        get() = kind.requiresApiKey && !isLocal

    /** True for zero-key community cloud gateways (e.g., Pollinations AI, LLM7.io, AI Horde). */
    val isFreeKeylessCloud: Boolean
        get() = !isLocal && !requiresAuthKey

    /**
     * Active model IDs for key-authenticated cloud providers remain hidden until a valid
     * API key is entered and verified against the provider endpoint.
     */
    val isModelReadyForDisplay: Boolean
        get() = !requiresAuthKey || (hasApiKeyConfigured && isApiKeyVerified)

    fun visibleActiveModelOrNull(): String? =
        if (isModelReadyForDisplay) defaultModel.takeIf { it.isNotBlank() } else null

    fun headerStatusLabel(localReadyModelName: String? = null): String = when {
        kind == AiProviderKind.LITERT_LM ->
            if (!localReadyModelName.isNullOrBlank()) "$displayName · $localReadyModelName"
            else "$displayName · No .litertlm model"
        isFreeKeylessCloud -> "$displayName · $defaultModel (Free)"
        !requiresAuthKey -> "$displayName · $defaultModel"
        !hasApiKeyConfigured -> "$displayName · Enter & verify API key"
        !isApiKeyVerified -> "$displayName · Verify API key"
        else -> "$displayName · $defaultModel"
    }
}

data class LocalAiModelInfo(
    val id: String,
    val displayName: String,
    val filePath: String,
    val sha256: String,
    val sizeBytes: Long,
    val preferredBackend: LiteRtBackendPreference,
    val minRamGb: Int,
    val isReady: Boolean,
)

data class RecommendedLiteRtModel(
    val id: String,
    val displayName: String,
    val minRamGb: Int,
    val approxSizeLabel: String,
    val sourceHint: String,
)

data class DeviceAiCapability(
    val totalRamGb: Double,
    val availableStorageMb: Long,
    val summary: String,
)

data class AiConversationModel(
    val id: String,
    val title: String,
    val folderName: String?,
    val parentConversationId: String?,
    val branchedFromMessageId: String?,
    val aiMode: VedicAiMode,
    val providerId: String,
    val modelId: String,
    val updatedAtEpochMs: Long,
)

data class AiMessageModel(
    val id: String,
    val conversationId: String,
    val role: String,
    val content: String,
    val verifiedCitations: List<ValidatedCitation>,
    val retrievedUrns: List<String>,
    val isAiGenerated: Boolean,
    val createdAtEpochMs: Long,
)

sealed interface AiStreamEvent {
    data class ContextReady(val bundle: RagContextBundle) : AiStreamEvent
    data class Delta(val textChunk: String) : AiStreamEvent
    data class Completed(
        val fullContent: String,
        val verifiedCitations: List<ValidatedCitation>,
        val rejectedMentions: List<String>,
        val retrievedUrns: List<String>,
        val classification: ExplanationClassification = ExplanationClassification.AI_GENERATED,
    ) : AiStreamEvent

    data class Failed(val error: AiClientException) : AiStreamEvent
}

data class ProviderConnectionCheckResult(
    val success: Boolean,
    val discoveredModels: List<String>,
    val message: String,
)

enum class AiAttachmentKind(val label: String) {
    IMAGE("Image"),
    VIDEO("Video"),
    JSON("JSON"),
    TEXT("Text"),
    DOCUMENT("Document"),
}

data class AiAttachmentPayload(
    val id: String,
    val displayName: String,
    val mimeType: String,
    val kind: AiAttachmentKind,
    val sizeBytes: Long,
    val extractedText: String? = null,
    val base64ImageData: String? = null,
    val imageMimeType: String = "image/jpeg",
    val previewUri: String? = null,
    val summaryNote: String? = null,
)

