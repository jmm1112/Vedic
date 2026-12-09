package com.vedic.app.core.ai

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.datastore.EncryptedCredentialStore
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.network.AiClientException
import com.vedic.app.core.rag.CitationValidator
import com.vedic.app.core.rag.ScriptureRagRetriever
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AiStreamsAndOrchestratorTest {

    @Test
    fun sixteenAiModesAreDistinctAndDocumented() {
        assertThat(VedicAiMode.entries).hasSize(16)
        assertThat(VedicAiMode.entries.map { it.shortLabel }.toSet()).hasSize(16)
    }

    @Test
    fun nvidiaProviderIsRegisteredWithNemotronDefaultAndEndpointsNormalizeCleanly() {
        assertThat(AiProviderKind.NVIDIA.defaultBaseUrl).isEqualTo("https://integrate.api.nvidia.com/v1")
        assertThat(AiProviderKind.NVIDIA.defaultModel).isEqualTo("nvidia/nemotron-3-ultra-550b-a55b")
        assertThat(AiProviderKind.NVIDIA.requiresApiKey).isTrue()

        // Cross-verify URL normalization across all providers so suffixes never double up
        assertThat(normalizeProviderBaseUrl(AiProviderKind.NVIDIA, "https://integrate.nvidia.com"))
            .isEqualTo("https://integrate.api.nvidia.com/v1")
        assertThat(normalizeProviderBaseUrl(AiProviderKind.NVIDIA, "https://integrate.api.nvidia.com/v1/chat/completions"))
            .isEqualTo("https://integrate.api.nvidia.com/v1")
        assertThat(normalizeProviderBaseUrl(AiProviderKind.GEMINI, "https://generativelanguage.googleapis.com/v1beta"))
            .isEqualTo("https://generativelanguage.googleapis.com")
        assertThat(normalizeProviderBaseUrl(AiProviderKind.ANTHROPIC, "https://api.anthropic.com/v1/messages"))
            .isEqualTo("https://api.anthropic.com")
        assertThat(normalizeProviderBaseUrl(AiProviderKind.OPENAI_COMPATIBLE, "https://api.groq.com/openai"))
            .isEqualTo("https://api.groq.com/openai/v1")
        assertThat(normalizeProviderBaseUrl(AiProviderKind.OLLAMA, "http://127.0.0.1:11434/api/tags"))
            .isEqualTo("http://127.0.0.1:11434")

        // Model display stays gated until cloud key is both configured and verified
        val unverifiedNvidia = AiProviderProfile(
            id = "nvidia-cloud",
            kind = AiProviderKind.NVIDIA,
            displayName = "NVIDIA AI (NIM)",
            baseUrl = AiProviderKind.NVIDIA.defaultBaseUrl,
            defaultModel = AiProviderKind.NVIDIA.defaultModel,
            isLocal = false,
            isActive = true,
            hasApiKeyConfigured = false,
            isApiKeyVerified = false,
        )
        assertThat(unverifiedNvidia.visibleActiveModelOrNull()).isNull()
        assertThat(unverifiedNvidia.headerStatusLabel()).contains("Enter & verify API key")

        val verifiedNvidia = unverifiedNvidia.copy(
            hasApiKeyConfigured = true,
            isApiKeyVerified = true,
        )
        assertThat(verifiedNvidia.visibleActiveModelOrNull()).isEqualTo("nvidia/nemotron-3-ultra-550b-a55b")
        assertThat(verifiedNvidia.headerStatusLabel()).isEqualTo("NVIDIA AI (NIM) · nvidia/nemotron-3-ultra-550b-a55b")

        val nvidiaModelsJson = """
            {"data":[{"id":"nvidia/nemotron-3-ultra-550b-a55b"},{"id":"meta/llama-3.3-70b-instruct"},{"id":"meta/llama-3.3-70b-instruct"}]}
        """.trimIndent()
        val parsed = SseAndNdjsonStreams.parseOpenAiModelsResponse(nvidiaModelsJson)
        assertThat(parsed).containsExactly(
            "meta/llama-3.3-70b-instruct",
            "nvidia/nemotron-3-ultra-550b-a55b",
        ).inOrder()
    }

    @Test
    fun openAiGeminiAnthropicAndOllamaStreamExtractorsParseTokens() {
        val openAiLine = """data: {"choices":[{"delta":{"content":"Karma "}}]}"""
        val geminiLine = """data: {"candidates":[{"content":{"parts":[{"text":"Yoga "}]}}]}"""
        val anthropicLine = """data: {"type":"content_block_delta","delta":{"text":"Shanti"}}"""
        val ollamaLine = """{"model":"gemma3","message":{"role":"assistant","content":"Om"},"done":false}"""

        assertThat(SseAndNdjsonStreams.extractOpenAiDelta(openAiLine)).isEqualTo("Karma ")
        assertThat(SseAndNdjsonStreams.extractOpenAiDelta("data: [DONE]")).isNull()
        assertThat(SseAndNdjsonStreams.extractGeminiDelta(geminiLine)).isEqualTo("Yoga ")
        assertThat(SseAndNdjsonStreams.extractAnthropicDelta(anthropicLine)).isEqualTo("Shanti")
        assertThat(SseAndNdjsonStreams.extractOllamaDelta(ollamaLine)).isEqualTo("Om")
    }

    @Test
    fun orchestratorBlocksCloudProviderWithoutConsentOrInLocalOnlyMode() = runTest {
        val settingsStore = mockk<VedicSettingsStore>()
        every { settingsStore.localOnlyAiMode } returns flowOf(true)

        val orchestrator = VedicAiOrchestrator(
            settingsStore = settingsStore,
            credentialStore = mockk<EncryptedCredentialStore>(),
            ragRetriever = mockk<ScriptureRagRetriever>(),
            citationValidator = mockk<CitationValidator>(),
            remoteClient = mockk<RemoteAndOllamaProviderClient>(),
            liteRtEngine = mockk<LiteRtLmLocalEngine>(),
            webSearchService = mockk<VedicWebSearchService>(relaxed = true),
        )

        val cloudProfile = AiProviderProfile(
            id = "nvidia-cloud",
            kind = AiProviderKind.NVIDIA,
            displayName = "NVIDIA AI (NIM)",
            baseUrl = "https://integrate.api.nvidia.com/v1",
            defaultModel = "nvidia/nemotron-3-ultra-550b-a55b",
            isLocal = false,
            isActive = true,
            hasApiKeyConfigured = true,
            isApiKeyVerified = true,
        )

        val blocked = orchestrator.askStream(
            AiAskRequest(
                query = "Explain BG 2.47",
                mode = VedicAiMode.GENERAL_ASK,
                provider = cloudProfile,
                modelId = "nvidia/nemotron-3-ultra-550b-a55b",
                cloudConsentGranted = true,
            ),
        ).first()

        assertThat(blocked).isInstanceOf(AiStreamEvent.Failed::class.java)
        val err = (blocked as AiStreamEvent.Failed).error
        assertThat(err).isInstanceOf(AiClientException.LocalOnlyPrivacyBlocked::class.java)

        // When Local-Only is OFF, missing consent must STILL fail before calling retriever/network
        every { settingsStore.localOnlyAiMode } returns flowOf(false)
        val unconsented = orchestrator.askStream(
            AiAskRequest(
                query = "Explain BG 2.47",
                mode = VedicAiMode.GENERAL_ASK,
                provider = cloudProfile,
                modelId = "nvidia/nemotron-3-ultra-550b-a55b",
                cloudConsentGranted = false,
            ),
        ).first()
        assertThat(unconsented).isInstanceOf(AiStreamEvent.Failed::class.java)
        assertThat((unconsented as AiStreamEvent.Failed).error.userMessage).contains("consent")
    }
}
