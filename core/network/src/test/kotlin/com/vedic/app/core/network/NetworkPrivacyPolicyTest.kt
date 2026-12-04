package com.vedic.app.core.network

import com.google.common.truth.Truth.assertThat
import java.util.concurrent.atomic.AtomicBoolean
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.fail
import org.junit.Test

class NetworkPrivacyPolicyTest {

    @Test
    fun localOnlyModeBlocksCloudCallsBeforeSocketAndAllowsLocalhostOllama() {
        val localOnly = AtomicBoolean(true)
        var reachedNetworkLayer = 0

        val client = OkHttpClient.Builder()
            .addInterceptor(LocalOnlyAiInterceptor { localOnly.get() })
            .addInterceptor { chain ->
                reachedNetworkLayer += 1
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("{\"ok\":true}".toResponseBody())
                    .build()
            }
            .build()

        // 1. External HTTPS call must fail BEFORE reaching mock network layer
        val cloudReq = Request.Builder().url("https://api.openai.com/v1/models").build()
        try {
            client.newCall(cloudReq).execute().close()
            fail("Expected LocalOnlyModeBlockedException")
        } catch (expected: LocalOnlyModeBlockedException) {
            assertThat(expected.host).isEqualTo("api.openai.com")
        }
        assertThat(reachedNetworkLayer).isEqualTo(0)

        // 2. Localhost HTTP (e.g. Ollama) must pass even in Local-Only AI Mode
        val ollamaReq = Request.Builder().url("http://127.0.0.1:11434/api/tags").build()
        client.newCall(ollamaReq).execute().use { resp ->
            assertThat(resp.code).isEqualTo(200)
        }
        assertThat(reachedNetworkLayer).isEqualTo(1)

        // 3. External cleartext HTTP is ALWAYS blocked even when Local-Only Mode is off
        localOnly.set(false)
        val insecureReq = Request.Builder().url("http://api.openai.com/v1/models").build()
        try {
            client.newCall(insecureReq).execute().close()
            fail("Expected InsecureAiTransportException")
        } catch (_: InsecureAiTransportException) {
            // Expected
        }
        assertThat(reachedNetworkLayer).isEqualTo(1)
    }

    @Test
    fun diagnosticInterceptorScrubsQueryKeys() {
        val logged = mutableListOf<String>()
        val client = OkHttpClient.Builder()
            .addInterceptor(RedactingHttpDiagnosticInterceptor { logged += it })
            .addInterceptor { chain ->
                Response.Builder()
                    .request(chain.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(200)
                    .message("OK")
                    .body("{}".toResponseBody())
                    .build()
            }
            .build()

        val req = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models?key=AIzaSySecretKey9876543210")
            .header("Authorization", "Bearer sk-super-secret-value-123456")
            .build()

        client.newCall(req).execute().close()
        assertThat(logged.single()).doesNotContain("AIzaSySecretKey")
        assertThat(logged.single()).contains("key=[REDACTED]")
    }

    @Test
    fun httpErrorMappingSeparatesAuthRateLimitAndServerErrors() {
        val auth = AiNetworkErrors.mapHttpFailure(401, "OpenAI", "https://api.openai.com/v1/chat")
        val limit = AiNetworkErrors.mapHttpFailure(429, "Gemini", "https://generativelanguage.googleapis.com", "30")
        val server = AiNetworkErrors.mapHttpFailure(503, "Anthropic", "https://api.anthropic.com", null, "overloaded")

        assertThat(auth).isInstanceOf(AiClientException.AuthenticationFailed::class.java)
        assertThat(auth.isRetryable).isFalse()
        assertThat(limit).isInstanceOf(AiClientException.RateLimited::class.java)
        assertThat((limit as AiClientException.RateLimited).retryAfterSeconds).isEqualTo(30)
        assertThat(limit.isRetryable).isTrue()
        assertThat(server).isInstanceOf(AiClientException.ServerError::class.java)
        assertThat(server.isRetryable).isTrue()
    }
}
