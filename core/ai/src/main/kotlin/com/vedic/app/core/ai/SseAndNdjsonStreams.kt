package com.vedic.app.core.ai

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

object SseAndNdjsonStreams {

    private val json = Json { ignoreUnknownKeys = true }

    fun extractOpenAiDelta(dataLine: String): String? {
        val payload = dataLine.removePrefix("data:").trim()
        if (payload.isEmpty() || payload == "[DONE]") return null
        val root = runCatching { json.parseToJsonElement(payload).jsonObject }.getOrNull() ?: return null
        val choices = root["choices"] as? JsonArray ?: return null
        val first = choices.firstOrNull() as? JsonObject ?: return null
        val delta = first["delta"] as? JsonObject
        val deltaText = delta?.get("content")?.jsonPrimitive?.contentOrNull
        if (!deltaText.isNullOrEmpty()) return deltaText
        val msg = first["message"] as? JsonObject
        return msg?.get("content")?.jsonPrimitive?.contentOrNull
    }

    fun extractGeminiDelta(dataLine: String): String? {
        val payload = dataLine.removePrefix("data:").trim()
        if (payload.isEmpty() || payload == "[DONE]") return null
        val root = runCatching { json.parseToJsonElement(payload).jsonObject }.getOrNull() ?: return null
        val candidates = root["candidates"] as? JsonArray ?: return null
        val first = candidates.firstOrNull() as? JsonObject ?: return null
        val content = first["content"] as? JsonObject ?: return null
        val parts = content["parts"] as? JsonArray ?: return null
        return buildString {
            parts.forEach { el ->
                val text = (el as? JsonObject)?.get("text")?.jsonPrimitive?.contentOrNull
                if (!text.isNullOrEmpty()) append(text)
            }
        }.ifEmpty { null }
    }

    fun extractAnthropicDelta(dataLine: String): String? {
        val payload = dataLine.removePrefix("data:").trim()
        if (payload.isEmpty() || payload == "[DONE]") return null
        val root = runCatching { json.parseToJsonElement(payload).jsonObject }.getOrNull() ?: return null
        val type = root["type"]?.jsonPrimitive?.contentOrNull
        if (type == "content_block_delta") {
            val delta = root["delta"] as? JsonObject ?: return null
            return delta["text"]?.jsonPrimitive?.contentOrNull
        }
        return null
    }

    fun extractOllamaDelta(ndjsonLine: String): String? {
        val trimmed = ndjsonLine.trim()
        if (trimmed.isEmpty()) return null
        val root = runCatching { json.parseToJsonElement(trimmed).jsonObject }.getOrNull() ?: return null
        val msg = root["message"] as? JsonObject
        return msg?.get("content")?.jsonPrimitive?.contentOrNull?.ifEmpty { null }
    }

    fun parseOpenAiModelsResponse(rawJson: String): List<String> =
        runCatching {
            val root = json.parseToJsonElement(rawJson).jsonObject
            root["data"]?.jsonArray?.mapNotNull { el ->
                (el as? JsonObject)?.get("id")?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
            }.orEmpty().distinct().sorted()
        }.getOrDefault(emptyList())

    fun parseGeminiModelsResponse(rawJson: String): List<String> =
        runCatching {
            val root = json.parseToJsonElement(rawJson).jsonObject
            root["models"]?.jsonArray?.mapNotNull { el ->
                val obj = el as? JsonObject ?: return@mapNotNull null
                val methods = obj["supportedGenerationMethods"]?.jsonArray
                    ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                    .orEmpty()
                if (methods.isNotEmpty() && "generateContent" !in methods) return@mapNotNull null
                obj["name"]?.jsonPrimitive?.contentOrNull
                    ?.removePrefix("models/")
                    ?.trim()
                    ?.takeIf { it.isNotEmpty() }
            }.orEmpty().distinct().sorted()
        }.getOrDefault(emptyList())

    fun parseOllamaTagsResponse(rawJson: String): List<String> =
        runCatching {
            val root = json.parseToJsonElement(rawJson).jsonObject
            root["models"]?.jsonArray?.mapNotNull { el ->
                (el as? JsonObject)?.get("name")?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
            }.orEmpty().distinct().sorted()
        }.getOrDefault(emptyList())

    fun parseAiHordeModelsResponse(rawJson: String): List<String> {
        val workerModels = runCatching {
            val arr = json.parseToJsonElement(rawJson).jsonArray
            arr.mapNotNull { el ->
                val obj = el as? JsonObject ?: return@mapNotNull null
                val name = obj["name"]?.jsonPrimitive?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }
                    ?: return@mapNotNull null
                val count = obj["count"]?.jsonPrimitive?.contentOrNull?.toDoubleOrNull() ?: 0.0
                name to count
            }
                .sortedByDescending { it.second }
                .map { it.first }
                .distinct()
        }.getOrDefault(emptyList())
        return (listOf("auto") + workerModels).distinct()
    }

    fun cleanAiHordeGenerationText(raw: String): String {
        var cleaned = raw.trim()
        val stopMarkers = listOf("\nUser:", "\nHuman:", "<|im_end|>", "<|eot_id|>", "</s>")
        for (marker in stopMarkers) {
            val idx = cleaned.indexOf(marker)
            if (idx >= 0) {
                cleaned = cleaned.substring(0, idx).trimEnd()
            }
        }
        return cleaned.trim()
    }
}
