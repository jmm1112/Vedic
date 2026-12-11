package com.vedic.app.core.ai

import com.vedic.app.core.network.AiClientException
import com.vedic.app.core.network.AiNetworkErrors
import com.vedic.app.core.network.NetworkSecurityPolicy
import java.io.BufferedReader
import java.io.InputStreamReader
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

private const val VEDIC_HTTP_USER_AGENT = "VedicAndroid/0.0.2 (https://github.com/jmm1112/Vedic)"
private const val AI_HORDE_CLIENT_AGENT = "VedicAndroid:0.0.2:github.com/jmm1112/Vedic"
private const val AI_HORDE_ANONYMOUS_KEY = "0000000000"

data class AiPromptPayload(
    val systemPrompt: String,
    val userPrompt: String,
    val history: List<Pair<String, String>> = emptyList(),
    val temperature: Double = 0.35,
    val attachments: List<AiAttachmentPayload> = emptyList(),
)

@Singleton
class RemoteAndOllamaProviderClient @Inject constructor(
    private val okHttpClient: OkHttpClient,
) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun checkConnection(
        profile: AiProviderProfile,
        apiKey: String?,
    ): ProviderConnectionCheckResult = withContext(Dispatchers.IO) {
        runCatching {
            val base = normalizeProviderBaseUrl(profile.kind, profile.baseUrl)
            if (profile.requiresAuthKey && apiKey.isNullOrBlank()) {
                return@withContext ProviderConnectionCheckResult(
                    success = false,
                    discoveredModels = emptyList(),
                    message = "Enter an API key for ${profile.displayName} to verify and load active models.",
                )
            }
            val requestBuilder = when (profile.kind) {
                AiProviderKind.NVIDIA,
                AiProviderKind.OPENAI_COMPATIBLE,
                AiProviderKind.KEYLESS_CLOUD, -> {
                    val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/models")
                    Request.Builder().url(url).get()
                        .header("User-Agent", VEDIC_HTTP_USER_AGENT)
                        .apply {
                            if (!apiKey.isNullOrBlank()) header("Authorization", "Bearer $apiKey")
                        }
                }
                AiProviderKind.AI_HORDE -> {
                    val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/v2/status/models?type=text")
                    Request.Builder().url(url).get()
                        .header("User-Agent", VEDIC_HTTP_USER_AGENT)
                        .header("Client-Agent", AI_HORDE_CLIENT_AGENT)
                }
                AiProviderKind.GEMINI -> {
                    val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/v1beta/models")
                    Request.Builder().url(url).get()
                        .header("User-Agent", VEDIC_HTTP_USER_AGENT)
                        .apply {
                            if (!apiKey.isNullOrBlank()) header("x-goog-api-key", apiKey)
                        }
                }
                AiProviderKind.ANTHROPIC -> {
                    val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/v1/models")
                    Request.Builder().url(url).get()
                        .header("User-Agent", VEDIC_HTTP_USER_AGENT)
                        .apply {
                            if (!apiKey.isNullOrBlank()) header("x-api-key", apiKey)
                            header("anthropic-version", "2023-06-01")
                        }
                }
                AiProviderKind.OLLAMA -> {
                    val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/api/tags")
                    Request.Builder().url(url).get()
                        .header("User-Agent", VEDIC_HTTP_USER_AGENT)
                }
                AiProviderKind.LITERT_LM -> return@withContext ProviderConnectionCheckResult(
                    success = true,
                    discoveredModels = emptyList(),
                    message = "Manage .litertlm files below in On-Device Models.",
                )
            }

            okHttpClient.newCall(requestBuilder.build()).execute().use { response ->
                val body = response.body.string()
                if (!response.isSuccessful) {
                    throw AiNetworkErrors.mapHttpFailure(
                        statusCode = response.code,
                        providerName = profile.displayName,
                        safeUrl = requestBuilder.build().url.toString(),
                        retryAfterHeader = response.header("Retry-After"),
                        responseExcerpt = body,
                    )
                }
                val models = when (profile.kind) {
                    AiProviderKind.NVIDIA,
                    AiProviderKind.OPENAI_COMPATIBLE,
                    AiProviderKind.KEYLESS_CLOUD, -> SseAndNdjsonStreams.parseOpenAiModelsResponse(body)
                    AiProviderKind.AI_HORDE -> SseAndNdjsonStreams.parseAiHordeModelsResponse(body)
                    AiProviderKind.GEMINI -> SseAndNdjsonStreams.parseGeminiModelsResponse(body)
                    AiProviderKind.OLLAMA -> SseAndNdjsonStreams.parseOllamaTagsResponse(body)
                    AiProviderKind.ANTHROPIC -> SseAndNdjsonStreams.parseOpenAiModelsResponse(body)
                    AiProviderKind.LITERT_LM -> emptyList()
                }
                ProviderConnectionCheckResult(
                    success = true,
                    discoveredModels = models.take(200),
                    message = if (models.isNotEmpty()) {
                        if (profile.isFreeKeylessCloud) {
                            "Free keyless gateway online · ${models.size} active model(s) loaded."
                        } else {
                            "Verified key · ${models.size} active model(s) loaded into selector."
                        }
                    } else {
                        "Connected cleanly (no model list returned by endpoint; you can enter a model ID manually)."
                    },
                )
            }
        }.getOrElse { throwable ->
            val mapped = AiNetworkErrors.mapThrowable(throwable)
            ProviderConnectionCheckResult(
                success = false,
                discoveredModels = emptyList(),
                message = mapped.userMessage,
            )
        }
    }

    fun streamCompletion(
        profile: AiProviderProfile,
        modelId: String,
        apiKey: String?,
        payload: AiPromptPayload,
    ): Flow<String> = flow {
        if (profile.kind == AiProviderKind.AI_HORDE) {
            val generated = executeAiHordeCompletion(profile, modelId, apiKey, payload)
            if (generated.isNotEmpty()) emit(generated)
            return@flow
        }
        val request = buildCompletionRequest(profile, modelId, apiKey, payload)
        okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val excerpt = runCatching { response.body.string() }.getOrNull()
                throw AiNetworkErrors.mapHttpFailure(
                    statusCode = response.code,
                    providerName = profile.displayName,
                    safeUrl = request.url.toString(),
                    retryAfterHeader = response.header("Retry-After"),
                    responseExcerpt = excerpt,
                )
            }
            val bodyStream = response.body.byteStream()
            BufferedReader(InputStreamReader(bodyStream, Charsets.UTF_8)).use { reader ->
                val nonSseBuffer = StringBuilder()
                var sawSseLine = false
                while (currentCoroutineContext().isActive) {
                    val line = reader.readLine() ?: break
                    val delta = when (profile.kind) {
                        AiProviderKind.NVIDIA,
                        AiProviderKind.OPENAI_COMPATIBLE,
                        AiProviderKind.KEYLESS_CLOUD, -> {
                            if (line.startsWith("data:")) {
                                sawSseLine = true
                                SseAndNdjsonStreams.extractOpenAiDelta(line)
                            } else {
                                if (!sawSseLine && line.isNotBlank()) nonSseBuffer.appendLine(line)
                                null
                            }
                        }
                        AiProviderKind.GEMINI -> {
                            if (line.startsWith("data:")) SseAndNdjsonStreams.extractGeminiDelta(line) else null
                        }
                        AiProviderKind.ANTHROPIC -> {
                            if (line.startsWith("data:")) SseAndNdjsonStreams.extractAnthropicDelta(line) else null
                        }
                        AiProviderKind.OLLAMA -> SseAndNdjsonStreams.extractOllamaDelta(line)
                        AiProviderKind.AI_HORDE, AiProviderKind.LITERT_LM -> null
                    }
                    if (!delta.isNullOrEmpty()) {
                        emit(delta)
                    }
                }
                if (!sawSseLine && nonSseBuffer.isNotEmpty()) {
                    val fallbackText = SseAndNdjsonStreams.extractOpenAiDelta(nonSseBuffer.toString())
                    if (!fallbackText.isNullOrEmpty()) {
                        emit(fallbackText)
                    }
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private suspend fun executeAiHordeCompletion(
        profile: AiProviderProfile,
        modelId: String,
        apiKey: String?,
        payload: AiPromptPayload,
    ): String {
        val base = normalizeProviderBaseUrl(profile.kind, profile.baseUrl)
        val jobId = submitAiHordeJob(base, profile, modelId, apiKey, payload)
        return pollAiHordeJob(base, profile, jobId)
    }

    private fun submitAiHordeJob(
        base: String,
        profile: AiProviderProfile,
        modelId: String,
        apiKey: String?,
        payload: AiPromptPayload,
    ): String {
        val submitUrl = NetworkSecurityPolicy.validateAiEndpointUrl("$base/v2/generate/text/async")
        val hordeKey = apiKey?.trim()?.takeIf { it.isNotEmpty() } ?: AI_HORDE_ANONYMOUS_KEY
        val formattedPrompt = buildString {
            appendLine(payload.systemPrompt.trim())
            appendLine()
            payload.history.takeLast(4).forEach { (role, text) ->
                val prefix = if (role.equals("USER", ignoreCase = true)) "User" else "Assistant"
                appendLine("$prefix: ${text.take(800)}")
            }
            appendLine("User: ${payload.userPrompt}")
            append("Assistant:")
        }
        val cleanModel = modelId.trim()
        val submitBody = buildJsonObject {
            put("prompt", formattedPrompt)
            put(
                "params",
                buildJsonObject {
                    put("max_context_length", 4096)
                    put("max_length", 512)
                    put("temperature", payload.temperature)
                    put(
                        "stop_sequence",
                        buildJsonArray {
                            listOf("\nUser:", "\nHuman:", "<|im_end|>", "<|eot_id|>", "</s>").forEach {
                                add(kotlinx.serialization.json.JsonPrimitive(it))
                            }
                        },
                    )
                },
            )
            if (cleanModel.isNotEmpty() && !cleanModel.equals("auto", ignoreCase = true)) {
                put(
                    "models",
                    buildJsonArray {
                        add(kotlinx.serialization.json.JsonPrimitive(cleanModel))
                    },
                )
            }
        }.toString()

        val submitRequest = Request.Builder()
            .url(submitUrl)
            .post(submitBody.toRequestBody(jsonMediaType))
            .header("User-Agent", VEDIC_HTTP_USER_AGENT)
            .header("Client-Agent", AI_HORDE_CLIENT_AGENT)
            .header("apikey", hordeKey)
            .build()

        return okHttpClient.newCall(submitRequest).execute().use { response ->
            val body = response.body.string()
            if (!response.isSuccessful) {
                throw AiNetworkErrors.mapHttpFailure(
                    statusCode = response.code,
                    providerName = profile.displayName,
                    safeUrl = submitRequest.url.toString(),
                    retryAfterHeader = response.header("Retry-After"),
                    responseExcerpt = body,
                )
            }
            runCatching {
                json.parseToJsonElement(body).jsonObject["id"]?.jsonPrimitive?.contentOrNull
            }.getOrNull()?.takeIf { it.isNotBlank() }
                ?: throw AiClientException.ServerError(502, "AI Horde did not return a request ID.")
        }
    }

    private suspend fun pollAiHordeJob(
        base: String,
        profile: AiProviderProfile,
        jobId: String,
    ): String {
        val statusUrl = NetworkSecurityPolicy.validateAiEndpointUrl("$base/v2/generate/text/status/$jobId")
        for (attempt in 0 until 45) {
            if (!currentCoroutineContext().isActive) break
            delay(if (attempt == 0) 1_200L else 1_800L)
            val statusRequest = Request.Builder()
                .url(statusUrl)
                .get()
                .header("User-Agent", VEDIC_HTTP_USER_AGENT)
                .header("Client-Agent", AI_HORDE_CLIENT_AGENT)
                .build()
            okHttpClient.newCall(statusRequest).execute().use { response ->
                val body = response.body.string()
                if (!response.isSuccessful) {
                    throw AiNetworkErrors.mapHttpFailure(
                        statusCode = response.code,
                        providerName = profile.displayName,
                        safeUrl = statusRequest.url.toString(),
                        retryAfterHeader = response.header("Retry-After"),
                        responseExcerpt = body,
                    )
                }
                val root = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull()
                    ?: return@use
                if (root["faulted"]?.jsonPrimitive?.contentOrNull == "true") {
                    throw AiClientException.ServerError(502, "AI Horde volunteer worker failed to complete this prompt. Try again or switch provider.")
                }
                if (root["done"]?.jsonPrimitive?.contentOrNull == "true") {
                    val generations = root["generations"] as? JsonArray
                    val firstText = (generations?.firstOrNull() as? JsonObject)
                        ?.get("text")?.jsonPrimitive?.contentOrNull
                        .orEmpty()
                    return SseAndNdjsonStreams.cleanAiHordeGenerationText(firstText)
                }
            }
        }
        throw AiClientException.ConnectivityError("AI Horde volunteer queue timed out. Try Pollinations AI or retry shortly.")
    }

    private fun buildCompletionRequest(
        profile: AiProviderProfile,
        modelId: String,
        apiKey: String?,
        payload: AiPromptPayload,
    ): Request {
        val base = normalizeProviderBaseUrl(profile.kind, profile.baseUrl)
        return when (profile.kind) {
            AiProviderKind.NVIDIA,
            AiProviderKind.OPENAI_COMPATIBLE,
            AiProviderKind.KEYLESS_CLOUD, -> {
                val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/chat/completions")
                val omitTemperature = profile.kind == AiProviderKind.OPENAI_COMPATIBLE &&
                    (modelId.startsWith("o1") || modelId.startsWith("o3") || modelId.startsWith("o4"))
                val jsonBody = buildJsonObject {
                    put("model", modelId)
                    put("stream", true)
                    if (!omitTemperature) {
                        put("temperature", payload.temperature)
                    }
                    put(
                        "messages",
                        buildJsonArray {
                            add(
                                buildJsonObject {
                                    put("role", "system")
                                    put("content", payload.systemPrompt)
                                },
                            )
                            payload.history.takeLast(6).forEach { (role, text) ->
                                add(
                                    buildJsonObject {
                                        put("role", role.lowercase())
                                        put("content", text)
                                    },
                                )
                            }
                            val imageAttachments = payload.attachments.filter { !it.base64ImageData.isNullOrBlank() }
                            add(
                                buildJsonObject {
                                    put("role", "user")
                                    if (imageAttachments.isEmpty()) {
                                        put("content", payload.userPrompt)
                                    } else {
                                        put(
                                            "content",
                                            buildJsonArray {
                                                add(
                                                    buildJsonObject {
                                                        put("type", "text")
                                                        put("text", payload.userPrompt)
                                                    },
                                                )
                                                imageAttachments.forEach { img ->
                                                    add(
                                                        buildJsonObject {
                                                            put("type", "image_url")
                                                            put(
                                                                "image_url",
                                                                buildJsonObject {
                                                                    put(
                                                                        "url",
                                                                        "data:${img.imageMimeType};base64,${img.base64ImageData}",
                                                                    )
                                                                },
                                                            )
                                                        },
                                                    )
                                                }
                                            },
                                        )
                                    }
                                },
                            )
                        },
                    )
                }.toString()
                Request.Builder()
                    .url(url)
                    .header("User-Agent", VEDIC_HTTP_USER_AGENT)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .apply {
                        if (!apiKey.isNullOrBlank()) header("Authorization", "Bearer $apiKey")
                    }
                    .build()
            }

            AiProviderKind.GEMINI -> {
                val cleanModel = modelId.removePrefix("models/")
                val url = NetworkSecurityPolicy.validateAiEndpointUrl(
                    "$base/v1beta/models/$cleanModel:streamGenerateContent?alt=sse",
                )
                val jsonBody = buildJsonObject {
                    put(
                        "systemInstruction",
                        buildJsonObject {
                            put(
                                "parts",
                                buildJsonArray {
                                    add(buildJsonObject { put("text", payload.systemPrompt) })
                                },
                            )
                        },
                    )
                    put(
                        "contents",
                        buildJsonArray {
                            payload.history.takeLast(6).forEach { (role, text) ->
                                val geminiRole = if (role.equals("USER", ignoreCase = true)) "user" else "model"
                                add(
                                    buildJsonObject {
                                        put("role", geminiRole)
                                        put(
                                            "parts",
                                            buildJsonArray {
                                                add(buildJsonObject { put("text", text) })
                                            },
                                        )
                                    },
                                )
                            }
                            val imageAttachments = payload.attachments.filter { !it.base64ImageData.isNullOrBlank() }
                            add(
                                buildJsonObject {
                                    put("role", "user")
                                    put(
                                        "parts",
                                        buildJsonArray {
                                            add(buildJsonObject { put("text", payload.userPrompt) })
                                            imageAttachments.forEach { img ->
                                                add(
                                                    buildJsonObject {
                                                        put(
                                                            "inlineData",
                                                            buildJsonObject {
                                                                put("mimeType", img.imageMimeType)
                                                                put("data", img.base64ImageData.orEmpty())
                                                            },
                                                        )
                                                    },
                                                )
                                            }
                                        },
                                    )
                                },
                            )
                        },
                    )
                    put(
                        "generationConfig",
                        buildJsonObject {
                            put("temperature", payload.temperature)
                        },
                    )
                }.toString()
                Request.Builder()
                    .url(url)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .apply {
                        if (!apiKey.isNullOrBlank()) header("x-goog-api-key", apiKey)
                    }
                    .build()
            }

            AiProviderKind.ANTHROPIC -> {
                val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/v1/messages")
                val jsonBody = buildJsonObject {
                    put("model", modelId)
                    put("max_tokens", 4096)
                    put("stream", true)
                    put("temperature", payload.temperature)
                    put("system", payload.systemPrompt)
                    put(
                        "messages",
                        buildJsonArray {
                            payload.history.takeLast(6).forEach { (role, text) ->
                                val anthropicRole = if (role.equals("USER", ignoreCase = true)) "user" else "assistant"
                                add(
                                    buildJsonObject {
                                        put("role", anthropicRole)
                                        put("content", text)
                                    },
                                )
                            }
                            val imageAttachments = payload.attachments.filter { !it.base64ImageData.isNullOrBlank() }
                            add(
                                buildJsonObject {
                                    put("role", "user")
                                    if (imageAttachments.isEmpty()) {
                                        put("content", payload.userPrompt)
                                    } else {
                                        put(
                                            "content",
                                            buildJsonArray {
                                                imageAttachments.forEach { img ->
                                                    add(
                                                        buildJsonObject {
                                                            put("type", "image")
                                                            put(
                                                                "source",
                                                                buildJsonObject {
                                                                    put("type", "base64")
                                                                    put("media_type", img.imageMimeType)
                                                                    put("data", img.base64ImageData.orEmpty())
                                                                },
                                                            )
                                                        },
                                                    )
                                                }
                                                add(
                                                    buildJsonObject {
                                                        put("type", "text")
                                                        put("text", payload.userPrompt)
                                                    },
                                                )
                                            },
                                        )
                                    }
                                },
                            )
                        },
                    )
                }.toString()
                Request.Builder()
                    .url(url)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .header("anthropic-version", "2023-06-01")
                    .apply {
                        if (!apiKey.isNullOrBlank()) header("x-api-key", apiKey)
                    }
                    .build()
            }

            AiProviderKind.OLLAMA -> {
                val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/api/chat")
                val jsonBody = buildJsonObject {
                    put("model", modelId)
                    put("stream", true)
                    put(
                        "messages",
                        buildJsonArray {
                            add(
                                buildJsonObject {
                                    put("role", "system")
                                    put("content", payload.systemPrompt)
                                },
                            )
                            payload.history.takeLast(6).forEach { (role, text) ->
                                add(
                                    buildJsonObject {
                                        put("role", role.lowercase())
                                        put("content", text)
                                    },
                                )
                            }
                            val imageAttachments = payload.attachments.filter { !it.base64ImageData.isNullOrBlank() }
                            add(
                                buildJsonObject {
                                    put("role", "user")
                                    put("content", payload.userPrompt)
                                    if (imageAttachments.isNotEmpty()) {
                                        put(
                                            "images",
                                            buildJsonArray {
                                                imageAttachments.forEach { img ->
                                                    add(kotlinx.serialization.json.JsonPrimitive(img.base64ImageData.orEmpty()))
                                                }
                                            },
                                        )
                                    }
                                },
                            )
                        },
                    )
                }.toString()
                Request.Builder()
                    .url(url)
                    .post(jsonBody.toRequestBody(jsonMediaType))
                    .build()
            }

            AiProviderKind.AI_HORDE,
            AiProviderKind.LITERT_LM, -> throw AiClientException.ConnectivityError(
                "This provider does not use direct single-shot SSE requests.",
            )
        }
    }
}

/**
 * Normalizes user-entered or preset base URLs so endpoint suffixes like `/v1`, `/v1beta`,
 * `/models`, `/chat/completions`, or legacy NVIDIA hosts never produce malformed double paths.
 */
fun normalizeProviderBaseUrl(kind: AiProviderKind, rawBaseUrl: String): String {
    val trimmed = rawBaseUrl.trim().trimEnd('/')
    if (trimmed.isEmpty()) return kind.defaultBaseUrl.trimEnd('/')
    return when (kind) {
        AiProviderKind.NVIDIA -> {
            var updated = trimmed
            if (updated.contains("integrate.nvidia.com", ignoreCase = true)) {
                updated = updated.replace("integrate.nvidia.com", "integrate.api.nvidia.com", ignoreCase = true)
            }
            updated = updated
                .removeSuffix("/chat/completions")
                .removeSuffix("/models")
                .trimEnd('/')
            if (updated.equals("https://integrate.api.nvidia.com", ignoreCase = true)) {
                "$updated/v1"
            } else {
                updated
            }
        }
        AiProviderKind.GEMINI -> {
            trimmed
                .replace(Regex("/v1beta/models/?$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("/v1/models/?$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("/v1beta/?$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("/v1/?$", RegexOption.IGNORE_CASE), "")
                .trimEnd('/')
                .ifBlank { AiProviderKind.GEMINI.defaultBaseUrl }
        }
        AiProviderKind.ANTHROPIC -> {
            trimmed
                .replace(Regex("/v1/messages/?$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("/v1/models/?$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("/v1/?$", RegexOption.IGNORE_CASE), "")
                .trimEnd('/')
                .ifBlank { AiProviderKind.ANTHROPIC.defaultBaseUrl }
        }
        AiProviderKind.OPENAI_COMPATIBLE -> {
            val cleaned = trimmed
                .removeSuffix("/chat/completions")
                .removeSuffix("/models")
                .trimEnd('/')
            when {
                cleaned.equals("https://api.openai.com", ignoreCase = true) -> "$cleaned/v1"
                cleaned.equals("https://api.groq.com/openai", ignoreCase = true) -> "$cleaned/v1"
                cleaned.equals("https://openrouter.ai/api", ignoreCase = true) -> "$cleaned/v1"
                cleaned.equals("https://api.deepseek.com", ignoreCase = true) -> "$cleaned/v1"
                cleaned.equals("https://api.mistral.ai", ignoreCase = true) -> "$cleaned/v1"
                cleaned.equals("https://api.x.ai", ignoreCase = true) -> "$cleaned/v1"
                cleaned.equals("https://api.llm7.io", ignoreCase = true) -> "$cleaned/v1"
                else -> cleaned
            }
        }
        AiProviderKind.KEYLESS_CLOUD -> {
            val cleaned = trimmed
                .removeSuffix("/chat/completions")
                .removeSuffix("/models")
                .trimEnd('/')
            when {
                cleaned.equals("https://text.pollinations.ai", ignoreCase = true) -> "$cleaned/openai"
                cleaned.equals("https://api.llm7.io", ignoreCase = true) -> "$cleaned/v1"
                else -> cleaned
            }
        }
        AiProviderKind.AI_HORDE -> {
            val cleaned = trimmed
                .replace("stablehorde.net", "aihorde.net", ignoreCase = true)
                .replace(Regex("/v2/status/models/?$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("/v2/generate/text/.*$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("/v2/?$", RegexOption.IGNORE_CASE), "")
                .trimEnd('/')
            if (cleaned.equals("https://aihorde.net", ignoreCase = true)) {
                "$cleaned/api"
            } else {
                cleaned
            }
        }
        AiProviderKind.OLLAMA -> {
            trimmed
                .replace(Regex("/api/tags/?$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("/api/chat/?$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("/api/?$", RegexOption.IGNORE_CASE), "")
                .replace(Regex("/v1/?$", RegexOption.IGNORE_CASE), "")
                .trimEnd('/')
                .ifBlank { AiProviderKind.OLLAMA.defaultBaseUrl }
        }
        AiProviderKind.LITERT_LM -> AiProviderKind.LITERT_LM.defaultBaseUrl
    }
}
