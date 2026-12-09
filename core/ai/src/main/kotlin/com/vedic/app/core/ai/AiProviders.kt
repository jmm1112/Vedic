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
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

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
                AiProviderKind.NVIDIA, AiProviderKind.OPENAI_COMPATIBLE -> {
                    val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/models")
                    Request.Builder().url(url).get().apply {
                        if (!apiKey.isNullOrBlank()) header("Authorization", "Bearer $apiKey")
                    }
                }
                AiProviderKind.GEMINI -> {
                    val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/v1beta/models")
                    Request.Builder().url(url).get().apply {
                        if (!apiKey.isNullOrBlank()) header("x-goog-api-key", apiKey)
                    }
                }
                AiProviderKind.ANTHROPIC -> {
                    val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/v1/models")
                    Request.Builder().url(url).get().apply {
                        if (!apiKey.isNullOrBlank()) header("x-api-key", apiKey)
                        header("anthropic-version", "2023-06-01")
                    }
                }
                AiProviderKind.OLLAMA -> {
                    val url = NetworkSecurityPolicy.validateAiEndpointUrl("$base/api/tags")
                    Request.Builder().url(url).get()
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
                    AiProviderKind.NVIDIA, AiProviderKind.OPENAI_COMPATIBLE -> SseAndNdjsonStreams.parseOpenAiModelsResponse(body)
                    AiProviderKind.GEMINI -> SseAndNdjsonStreams.parseGeminiModelsResponse(body)
                    AiProviderKind.OLLAMA -> SseAndNdjsonStreams.parseOllamaTagsResponse(body)
                    AiProviderKind.ANTHROPIC -> SseAndNdjsonStreams.parseOpenAiModelsResponse(body)
                    AiProviderKind.LITERT_LM -> emptyList()
                }
                ProviderConnectionCheckResult(
                    success = true,
                    discoveredModels = models.take(200),
                    message = if (models.isNotEmpty()) {
                        "Verified key · ${models.size} active model(s) loaded into selector."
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
                while (currentCoroutineContext().isActive) {
                    val line = reader.readLine() ?: break
                    val delta = when (profile.kind) {
                        AiProviderKind.NVIDIA, AiProviderKind.OPENAI_COMPATIBLE -> {
                            if (line.startsWith("data:")) SseAndNdjsonStreams.extractOpenAiDelta(line) else null
                        }
                        AiProviderKind.GEMINI -> {
                            if (line.startsWith("data:")) SseAndNdjsonStreams.extractGeminiDelta(line) else null
                        }
                        AiProviderKind.ANTHROPIC -> {
                            if (line.startsWith("data:")) SseAndNdjsonStreams.extractAnthropicDelta(line) else null
                        }
                        AiProviderKind.OLLAMA -> SseAndNdjsonStreams.extractOllamaDelta(line)
                        AiProviderKind.LITERT_LM -> null
                    }
                    if (!delta.isNullOrEmpty()) {
                        emit(delta)
                    }
                }
            }
        }
    }.flowOn(Dispatchers.IO)

    private fun buildCompletionRequest(
        profile: AiProviderProfile,
        modelId: String,
        apiKey: String?,
        payload: AiPromptPayload,
    ): Request {
        val base = normalizeProviderBaseUrl(profile.kind, profile.baseUrl)
        return when (profile.kind) {
            AiProviderKind.NVIDIA, AiProviderKind.OPENAI_COMPATIBLE -> {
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

            AiProviderKind.LITERT_LM -> throw AiClientException.ConnectivityError(
                "This provider does not use direct OkHttp REST requests.",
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
                else -> cleaned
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
