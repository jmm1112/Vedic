package com.vedic.app.core.ai

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.datastore.EncryptedCredentialStore
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.network.AiClientException
import com.vedic.app.core.rag.CitationAuditResult
import com.vedic.app.core.rag.CitationValidator
import com.vedic.app.core.rag.RagContextBundle
import com.vedic.app.core.rag.ScriptureRagRetriever
import io.mockk.coEvery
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
        )

        val cloudProfile = AiProviderProfile(
            id = "openai",
            kind = AiProviderKind.OPENAI_COMPATIBLE,
            displayName = "OpenAI",
            baseUrl = "https://api.openai.com/v1",
            defaultModel = "gpt-4o-mini",
            isLocal = false,
            isActive = true,
        )

        val blocked = orchestrator.askStream(
            AiAskRequest(
                query = "Explain BG 2.47",
                mode = VedicAiMode.GENERAL_ASK,
                provider = cloudProfile,
                modelId = "gpt-4o-mini",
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
                modelId = "gpt-4o-mini",
                cloudConsentGranted = false,
            ),
        ).first()
        assertThat(unconsented).isInstanceOf(AiStreamEvent.Failed::class.java)
        assertThat((unconsented as AiStreamEvent.Failed).error.userMessage).contains("consent")
    }
}
