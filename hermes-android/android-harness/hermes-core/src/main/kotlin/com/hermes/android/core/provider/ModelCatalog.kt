package com.hermes.android.core.provider

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request

/** Result of asking a provider which models it serves. */
sealed class ModelListResult {
    data class Success(val models: List<String>, val endpoint: String) : ModelListResult()
    data class Failure(val message: String, val statusCode: Int? = null) : ModelListResult()
}

/**
 * Fetches the list of available model IDs from a provider using only the URL and API key the user supplied.
 *
 * Supported wire formats:
 * - Gemini native: `GET {base}/models?key=...` returns `{"models":[{"name":"models/gemini-..."}]}`
 * - OpenAI-compatible: `GET {base}/models` returns `{"data":[{"id":"..."}]}`
 * - Ollama tags: `GET {root}/api/tags` returns `{"models":[{"name":"qwen3:8b"}]}`
 *
 * The format is auto-detected from the response shape, so one function works for OpenAI, OpenRouter,
 * Gemini's OpenAI-compatible endpoint, DeepSeek, Groq, LM Studio, vLLM, Ollama and any custom gateway.
 */
object ModelCatalog {
    private val json = HermesHttp.json

    suspend fun fetchModels(
        baseUrl: String,
        apiKey: String,
        httpClient: OkHttpClient = HermesHttp.client,
    ): ModelListResult = withContext(Dispatchers.IO) {
        val base = baseUrl.trim().trimEnd('/')
        if (base.isBlank()) return@withContext ModelListResult.Failure("Base URL is empty.")
        val key = apiKey.trim()

        val isGemini = base.contains("generativelanguage.googleapis.com", ignoreCase = true)
        val isAnthropic = base.contains("api.anthropic.com", ignoreCase = true)
        val isOllama = base.contains(":11434", ignoreCase = true) && !base.endsWith("/v1", ignoreCase = true)

        val candidates = buildList {
            when {
                isGemini -> {
                    // Native Gemini list endpoint; the OpenAI-compat /openai suffix is stripped to reach /v1beta/models.
                    val root = base.removeSuffix("/openai").removeSuffix("/")
                    add(Triple("$root/models", "gemini", if (key.isNotBlank()) "x-goog-api-key" else null))
                    add(Triple("$base/models", "openai", if (key.isNotBlank()) "Bearer" else null))
                }
                isAnthropic -> {
                    add(Triple("$base/models", "openai", if (key.isNotBlank()) "anthropic" else null))
                }
                isOllama -> add(Triple("$base/api/tags", "ollama", null))
                else -> {
                    add(Triple("$base/models", "openai", if (key.isNotBlank()) "Bearer" else null))
                    // Some local servers only expose the Ollama tags endpoint at the root.
                    add(Triple(base.removeSuffix("/v1") + "/api/tags", "ollama", null))
                }
            }
        }

        var lastError = "No response from provider."
        var lastCode: Int? = null
        for ((url, format, authMode) in candidates) {
            val reqBuilder = Request.Builder().url(url).get().header("Accept", "application/json")
            when (authMode) {
                "Bearer" -> reqBuilder.header("Authorization", "Bearer $key")
                "x-goog-api-key" -> reqBuilder.header("x-goog-api-key", key)
                "anthropic" -> {
                    reqBuilder.header("x-api-key", key)
                    reqBuilder.header("anthropic-version", "2023-06-01")
                }
            }
            if (base.contains("openrouter.ai", ignoreCase = true)) {
                reqBuilder.header("HTTP-Referer", "https://hermes-agent.nousresearch.com")
                reqBuilder.header("X-Title", "Hermes Android")
            }
            try {
                httpClient.newCall(reqBuilder.build()).execute().use { resp ->
                    val body = resp.body?.string().orEmpty()
                    if (!resp.isSuccessful) {
                        lastCode = resp.code
                        lastError = HermesHttp.classifyHttpError(resp.code, body).message ?: "HTTP ${resp.code}"
                        // 404 means "wrong endpoint for this provider" -> try the next candidate.
                        if (resp.code == 404) return@use
                        return@withContext ModelListResult.Failure(lastError, resp.code)
                    }
                    val models = parseModels(body, format)
                    if (models.isNotEmpty()) {
                        return@withContext ModelListResult.Success(models.distinct().sorted(), url)
                    }
                    lastError = "Endpoint $url returned no models."
                }
            } catch (e: java.io.IOException) {
                lastError = "Network error: ${e.message ?: e.javaClass.simpleName}"
            }
        }
        ModelListResult.Failure(lastError, lastCode)
    }

    internal fun parseModels(body: String, format: String): List<String> {
        if (body.isBlank()) return emptyList()
        val root = runCatching { json.parseToJsonElement(body).jsonObject }.getOrNull() ?: return emptyList()
        return when (format) {
            "gemini" -> root["models"]?.jsonArray.orEmpty().mapNotNull { el ->
                val obj = el.jsonObject
                // Only keep models that can generate text (skip embedding-only / AQA models).
                val methods = obj["supportedGenerationMethods"]?.jsonArray?.mapNotNull { it.stringOrNull() }.orEmpty()
                if (methods.isNotEmpty() && "generateContent" !in methods) return@mapNotNull null
                obj["name"].stringOrNull()?.removePrefix("models/")
            }
            "ollama" -> root["models"]?.jsonArray.orEmpty().mapNotNull { it.jsonObject["name"].stringOrNull() }
            else -> {
                val data = root["data"]?.jsonArray
                if (data != null) {
                    data.mapNotNull { it.jsonObject["id"].stringOrNull() }
                } else {
                    // Some gateways return {"models":[...]} in OpenAI style.
                    root["models"]?.jsonArray.orEmpty().mapNotNull { el ->
                        val obj = el.jsonObject
                        obj["id"].stringOrNull() ?: obj["name"].stringOrNull()
                    }
                }
            }
        }
    }
}
