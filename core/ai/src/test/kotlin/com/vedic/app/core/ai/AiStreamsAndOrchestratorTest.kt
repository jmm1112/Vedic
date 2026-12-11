package com.vedic.app.core.ai

import com.google.common.truth.Truth.assertThat
import com.vedic.app.core.database.user.AiProviderEntity
import com.vedic.app.core.database.user.UserKnowledgeDao
import com.vedic.app.core.datastore.EncryptedCredentialStore
import com.vedic.app.core.datastore.VedicSettingsStore
import com.vedic.app.core.network.AiClientException
import com.vedic.app.core.network.AiNetworkErrors
import com.vedic.app.core.rag.CitationValidator
import com.vedic.app.core.rag.ScriptureRagRetriever
import io.mockk.coEvery
import io.mockk.coVerify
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

    @Test
    fun keylessCloudAndAiHordeProvidersNormalizeExposeModelWithoutKeyAndParseStreamsCleanly() {
        assertThat(AiProviderKind.KEYLESS_CLOUD.requiresApiKey).isFalse()
        assertThat(AiProviderKind.AI_HORDE.requiresApiKey).isFalse()
        assertThat(AiProviderKind.KEYLESS_CLOUD.isLocal).isFalse()
        assertThat(AiProviderKind.AI_HORDE.isLocal).isFalse()

        assertThat(normalizeProviderBaseUrl(AiProviderKind.KEYLESS_CLOUD, "https://text.pollinations.ai"))
            .isEqualTo("https://text.pollinations.ai/openai")
        assertThat(normalizeProviderBaseUrl(AiProviderKind.KEYLESS_CLOUD, "https://api.llm7.io/"))
            .isEqualTo("https://api.llm7.io/v1")
        assertThat(normalizeProviderBaseUrl(AiProviderKind.AI_HORDE, "https://stablehorde.net/api/v2"))
            .isEqualTo("https://aihorde.net/api")

        val pollinations = AiProviderProfile(
            id = "pollinations-free",
            kind = AiProviderKind.KEYLESS_CLOUD,
            displayName = "Pollinations AI (Free · No Key)",
            baseUrl = "https://text.pollinations.ai/openai",
            defaultModel = "openai-fast",
            isLocal = false,
            isActive = true,
        )
        assertThat(pollinations.requiresAuthKey).isFalse()
        assertThat(pollinations.isFreeKeylessCloud).isTrue()
        assertThat(pollinations.visibleActiveModelOrNull()).isEqualTo("openai-fast")
        assertThat(pollinations.headerStatusLabel()).contains("openai-fast (Free)")

        val hordeModels = SseAndNdjsonStreams.parseAiHordeModelsResponse(
            """[{"name":"model-small","count":1},{"name":"model-popular","count":6}]""",
        )
        assertThat(hordeModels).containsExactly("auto", "model-popular", "model-small").inOrder()
        assertThat(SseAndNdjsonStreams.cleanAiHordeGenerationText("  Om Shanti.\nUser: tell more  "))
            .isEqualTo("Om Shanti.")

        val cooldown = AiNetworkErrors.mapHttpFailure(
            statusCode = 402,
            providerName = "Pollinations AI (Free · No Key)",
            safeUrl = "https://text.pollinations.ai/openai/chat/completions",
            responseExcerpt = """{"error":{"message":"Free limit reached. Retry after 12s"}}""",
        )
        assertThat(cooldown).isInstanceOf(AiClientException.RateLimited::class.java)
        assertThat((cooldown as AiClientException.RateLimited).retryAfterSeconds).isEqualTo(12)
    }

    @Test
    fun seedingDefaultsToPollinationsFreeOnFreshInstallAndUpgradesUnconfiguredNvidia() = runTest {
        val dao = mockk<UserKnowledgeDao>(relaxed = true)
        coEvery { dao.getAllAiProviders() } returns emptyList()
        val credStore = mockk<EncryptedCredentialStore>(relaxed = true)
        every { credStore.observeConfiguredProviderIds() } returns flowOf(emptySet())
        every { credStore.observeVerifiedBaseUrlsByProviderId() } returns flowOf(emptyMap())

        val repo = OfflineAiRepository(
            userKnowledgeDao = dao,
            credentialStore = credStore,
            remoteClient = mockk(relaxed = true),
            liteRtEngine = mockk(relaxed = true),
        )
        repo.ensureDefaultProvidersSeeded()
        coVerify(exactly = 1) {
            dao.upsertAiProvider(match { it.id == "pollinations-free" && it.isActive })
        }
        coVerify(exactly = 1) {
            dao.upsertAiProvider(match { it.id == "nvidia-cloud" && !it.isActive })
        }

        // Upgrade existing unconfigured nvidia-cloud install -> promotes pollinations-free once
        val oldNvidia = AiProviderEntity(
            id = "nvidia-cloud",
            kind = AiProviderKind.NVIDIA.name,
            displayName = "NVIDIA AI (NIM)",
            baseUrl = "https://integrate.api.nvidia.com/v1",
            defaultModel = "nvidia/nemotron-3-ultra-550b-a55b",
            isLocal = false,
            isActive = true,
        )
        coEvery { dao.getAllAiProviders() } returns listOf(oldNvidia)
        repo.ensureDefaultProvidersSeeded()
        coVerify(exactly = 1) { dao.setActiveAiProvider("pollinations-free") }

        // If user already entered an NVIDIA key, preserve active nvidia-cloud untouched
        every { credStore.observeConfiguredProviderIds() } returns flowOf(setOf("nvidia-cloud"))
        val daoConfigured = mockk<UserKnowledgeDao>(relaxed = true)
        coEvery { daoConfigured.getAllAiProviders() } returns listOf(oldNvidia)
        val configuredRepo = OfflineAiRepository(
            userKnowledgeDao = daoConfigured,
            credentialStore = credStore,
            remoteClient = mockk(relaxed = true),
            liteRtEngine = mockk(relaxed = true),
        )
        configuredRepo.ensureDefaultProvidersSeeded()
        coVerify(exactly = 0) { daoConfigured.setActiveAiProvider("pollinations-free") }
    }
}
