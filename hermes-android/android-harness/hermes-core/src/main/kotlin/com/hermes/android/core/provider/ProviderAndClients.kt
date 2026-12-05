package com.hermes.android.core.provider

import com.hermes.android.core.model.MediaAttachment
import com.hermes.android.core.model.Message
import com.hermes.android.core.model.MessageRole
import com.hermes.android.core.model.TokenUsage
import com.hermes.android.core.model.ToolCall
import com.hermes.android.core.model.TurnEvent
import com.hermes.android.core.scope.FallbackTarget
import com.hermes.android.core.scope.HermesConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.job
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

enum class ApiMode {
    CHAT_COMPLETIONS,
    OPENAI_RESPONSES,
    ANTHROPIC_MESSAGES,
}

internal fun JsonElement?.stringOrNull(): String? =
    (this as? JsonPrimitive)?.takeIf { it.isString }?.content

data class ProviderProfile(
    val id: String,
    val displayName: String,
    val defaultBaseUrl: String,
    val apiMode: ApiMode,
    val defaultModel: String,
    val suggestedModels: List<String>,
    val supportsLocalNoKey: Boolean = false,
)

/**
 * Port of `providers/base.py` + `hermes_cli/providers.py` + `hermes_cli/runtime_provider.py`.
 */
object ProviderRegistry {
    val profiles: List<ProviderProfile> = listOf(
        ProviderProfile(
            id = "openrouter",
            displayName = "OpenRouter",
            defaultBaseUrl = "https://openrouter.ai/api/v1",
            apiMode = ApiMode.CHAT_COMPLETIONS,
            defaultModel = "anthropic/claude-sonnet-4",
            suggestedModels = listOf(
                "anthropic/claude-sonnet-4",
                "anthropic/claude-opus-4",
                "openai/gpt-4.1",
                "google/gemini-2.5-pro",
                "deepseek/deepseek-r1",
                "qwen/qwen3-235b-a22b"
            ),
        ),
        ProviderProfile(
            id = "openai",
            displayName = "OpenAI",
            defaultBaseUrl = "https://api.openai.com/v1",
            apiMode = ApiMode.CHAT_COMPLETIONS,
            defaultModel = "gpt-4.1",
            suggestedModels = listOf("gpt-4.1", "gpt-4.1-mini", "o3-mini", "gpt-4o"),
        ),
        ProviderProfile(
            id = "anthropic",
            displayName = "Anthropic (Direct + Prompt Cache)",
            defaultBaseUrl = "https://api.anthropic.com/v1",
            apiMode = ApiMode.ANTHROPIC_MESSAGES,
            defaultModel = "claude-sonnet-4-20250514",
            suggestedModels = listOf("claude-sonnet-4-20250514", "claude-opus-4-20250514", "claude-3-5-haiku-20241022"),
        ),
        ProviderProfile(
            id = "gemini",
            displayName = "Google Gemini",
            defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta/openai",
            apiMode = ApiMode.CHAT_COMPLETIONS,
            defaultModel = "gemini-2.5-flash",
            suggestedModels = listOf("gemini-2.5-pro", "gemini-2.5-flash", "gemini-2.0-flash"),
        ),
        ProviderProfile(
            id = "nous",
            displayName = "Nous Research",
            defaultBaseUrl = "https://inference-api.nousresearch.com/v1",
            apiMode = ApiMode.CHAT_COMPLETIONS,
            defaultModel = "Hermes-4-70B",
            suggestedModels = listOf("Hermes-4-70B", "Hermes-4-405B", "DeepHermes-3-Mistral-24B"),
        ),
        ProviderProfile(
            id = "local_ollama",
            displayName = "Local On-Device / Ollama",
            defaultBaseUrl = "http://127.0.0.1:11434/v1",
            apiMode = ApiMode.CHAT_COMPLETIONS,
            defaultModel = "qwen3:8b",
            suggestedModels = listOf("qwen3:8b", "llama3.2:3b", "gemma3:4b", "deepseek-r1:7b"),
            supportsLocalNoKey = true,
        ),
        ProviderProfile(
            id = "custom",
            displayName = "Custom OpenAI-Compatible",
            defaultBaseUrl = "https://api.openai.com/v1",
            apiMode = ApiMode.CHAT_COMPLETIONS,
            defaultModel = "gpt-4o-mini",
            suggestedModels = emptyList(),
            supportsLocalNoKey = true,
        ),
    )

    fun byId(id: String): ProviderProfile =
        profiles.firstOrNull { it.id.equals(id.trim(), ignoreCase = true) } ?: profiles.first()

    fun resolveApiMode(providerId: String, baseUrl: String): ApiMode {
        if (providerId.equals("anthropic", ignoreCase = true) || baseUrl.contains("api.anthropic.com", ignoreCase = true)) {
            return ApiMode.ANTHROPIC_MESSAGES
        }
        return ApiMode.CHAT_COMPLETIONS
    }

    /** Honors `config.apiModeOverride` so a custom endpoint speaking Anthropic or OpenAI Responses wire can be forced. */
    fun resolveApiMode(override: String, providerId: String, baseUrl: String): ApiMode =
        when (override.trim().uppercase()) {
            "ANTHROPIC_MESSAGES" -> ApiMode.ANTHROPIC_MESSAGES
            "OPENAI_RESPONSES" -> ApiMode.OPENAI_RESPONSES
            "CHAT_COMPLETIONS" -> ApiMode.CHAT_COMPLETIONS
            else -> resolveApiMode(providerId, baseUrl)
        }
}

data class ToolSchemaSpec(
    val name: String,
    val description: String,
    val parameters: JsonObject,
)

data class LlmRequest(
    val providerId: String,
    val baseUrl: String,
    val apiKey: String,
    val model: String,
    val systemPrompt: String,
    val messages: List<Message>,
    val tools: List<ToolSchemaSpec>,
    val maxOutputTokens: Int = 8192,
    val temperature: Double = 0.2,
    val stream: Boolean = true,
)

data class LlmResponse(
    val content: String,
    val reasoning: String? = null,
    val reasoningSignature: String? = null,
    val toolCalls: List<ToolCall> = emptyList(),
    val usage: TokenUsage = TokenUsage(),
    val finishReason: String = "stop",
)

class LlmException(
    message: String,
    val statusCode: Int? = null,
    val retryable: Boolean = false,
    val isContextOverflow: Boolean = false,
    val isAuthFailure: Boolean = false,
    cause: Throwable? = null,
) : RuntimeException(message, cause)

interface LlmClient {
    suspend fun complete(request: LlmRequest, onEvent: suspend (TurnEvent) -> Unit = {}): LlmResponse
}

/**
 * Shared OkHttp pool configured for direct serverless HTTPS streaming calls on Android.
 */
object HermesHttp {
    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    val mediaTypeJson = "application/json; charset=utf-8".toMediaType()

    val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    /**
     * Providers behind Cloudflare or a misconfigured gateway answer with an HTML page. Showing that
     * markup in the transcript helps nobody, so collapse it to a one-line explanation.
     */
    private fun summarizeErrorBody(body: String): String {
        val raw = body.trim()
        if (raw.isEmpty()) return "the provider closed the request without a message"
        val looksLikeHtml = raw.startsWith("<") || raw.contains("<html", ignoreCase = true) ||
            raw.contains("<body", ignoreCase = true)
        if (looksLikeHtml) {
            val title = Regex("<title[^>]*>(.*?)</title>", RegexOption.IGNORE_CASE)
                .find(raw)?.groupValues?.getOrNull(1)?.trim()?.takeIf { it.isNotEmpty() }
            return "the provider is unavailable right now" +
                (title?.let { " ($it)" } ?: " (gateway returned an HTML error page)")
        }
        val cleaned = raw.replace(Regex("\\s+"), " ").trim()
        return if (cleaned.length <= 240) cleaned else cleaned.take(240) + "…"
    }

    internal fun classifyHttpError(code: Int, body: String): LlmException {
        val lower = body.lowercase()
        val overflow = (code == 400 || code == 413) && (
            lower.contains("context_length") ||
                lower.contains("maximum context") ||
                lower.contains("too many tokens") ||
                lower.contains("prompt is too long") ||
                lower.contains("max_seq_len") ||
                lower.contains("exceeds the model's maximum")
            )
        val auth = code == 401 || code == 403
        val retryable = code == 429 || code in 500..599
        val snippet = summarizeErrorBody(body)
        return LlmException(
            message = "HTTP $code from provider: $snippet",
            statusCode = code,
            retryable = retryable,
            isContextOverflow = overflow,
            isAuthFailure = auth,
        )
    }
}

/**
 * Direct OpenAI-compatible `/chat/completions` client supporting:
 * - Full SSE streaming (`data: {...}`) with incremental `delta.content`, `delta.reasoning_content` / `delta.reasoning`,
 *   and indexed `delta.tool_calls` accumulation
 * - Non-streaming JSON fallback
 * - Exponential backoff retry on 429/5xx/transient I/O
 */
/**
 * Encodes user attachments for provider payloads. Android stores images either inline (base64) or as
 * a workspace file path, so both shapes are resolved here. Oversized or unreadable attachments are
 * skipped rather than failing the whole request.
 */
internal object MediaPayload {
    private const val MAX_INLINE_BYTES = 6 * 1024 * 1024

    fun imageMime(att: MediaAttachment): String? = when {
        att.mimeType.startsWith("image/") -> att.mimeType.substringBefore(';').trim()
        att.fileName.lowercase().endsWith(".png") -> "image/png"
        att.fileName.lowercase().endsWith(".webp") -> "image/webp"
        att.fileName.lowercase().endsWith(".gif") -> "image/gif"
        att.fileName.lowercase().endsWith(".jpg") || att.fileName.lowercase().endsWith(".jpeg") -> "image/jpeg"
        else -> null
    }

    fun base64(att: MediaAttachment): Pair<String, String>? {
        val mime = imageMime(att) ?: return null
        if (att.base64Data.isNotBlank()) {
            return mime to att.base64Data.substringAfter(',', att.base64Data).trim()
        }
        val path = att.localPath
        if (path.isBlank()) return null
        val file = java.io.File(path)
        if (!file.isFile || file.length() <= 0L || file.length() > MAX_INLINE_BYTES) return null
        return runCatching { mime to java.util.Base64.getEncoder().encodeToString(file.readBytes()) }.getOrNull()
    }
}

class OpenAiCompatLlmClient(
    private val httpClient: OkHttpClient = HermesHttp.client,
) : LlmClient {
    private val json = HermesHttp.json

    override suspend fun complete(request: LlmRequest, onEvent: suspend (TurnEvent) -> Unit): LlmResponse {
        val base = request.baseUrl.trimEnd('/')
        val url = "$base/chat/completions"
        val payload = buildPayload(request)
        val bodyStr = payload.toString()

        var lastError: Throwable? = null
        var streamedAnything = false
        val guardedOnEvent: suspend (TurnEvent) -> Unit = { event ->
            if (event is TurnEvent.TextDelta || event is TurnEvent.ReasoningDelta) streamedAnything = true
            onEvent(event)
        }
        val maxAttempts = 3
        for (attempt in 1..maxAttempts) {
            coroutineContext.ensureActive()
            try {
                return executeSingle(url, request, bodyStr, guardedOnEvent)
            } catch (e: LlmException) {
                lastError = e
                // Never replay a request that already streamed text to the user: retrying would
                // duplicate the partial answer in the transcript.
                if (streamedAnything || !e.retryable || attempt == maxAttempts) throw e
            } catch (e: IOException) {
                coroutineContext.ensureActive()
                lastError = LlmException("Network error: ${e.message}", retryable = true, cause = e)
                if (streamedAnything || attempt == maxAttempts) throw lastError
            }
            delay(500L * (1 shl (attempt - 1)))
        }
        throw lastError ?: LlmException("Unknown OpenAI-compatible provider failure")
    }

    private suspend fun executeSingle(
        url: String,
        request: LlmRequest,
        payloadJson: String,
        onEvent: suspend (TurnEvent) -> Unit,
    ): LlmResponse = withContext(Dispatchers.IO) {
        val reqBuilder = Request.Builder()
            .url(url)
            .post(payloadJson.toRequestBody(HermesHttp.mediaTypeJson))
            .header("Accept", if (request.stream) "text/event-stream" else "application/json")
        if (request.apiKey.isNotBlank()) {
            reqBuilder.header("Authorization", "Bearer ${request.apiKey.trim()}")
        }
        if (request.baseUrl.contains("openrouter.ai", ignoreCase = true)) {
            reqBuilder.header("HTTP-Referer", "https://hermes-agent.nousresearch.com")
            reqBuilder.header("X-Title", "Hermes Android")
        }

        val call = httpClient.newCall(reqBuilder.build())
        val cancelHandle = coroutineContext.job.invokeOnCompletion { cause ->
            if (cause is kotlinx.coroutines.CancellationException) call.cancel()
        }
        try {
        call.execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                throw HermesHttp.classifyHttpError(resp.code, errBody)
            }
            val respBody = resp.body ?: throw LlmException("Empty HTTP response body", statusCode = resp.code)
            val contentType = resp.header("Content-Type").orEmpty().lowercase()
            if (request.stream && (contentType.contains("event-stream") || contentType.isEmpty())) {
                parseSseStream(BufferedReader(InputStreamReader(respBody.byteStream(), Charsets.UTF_8)), onEvent)
            } else {
                parseNonStreamJson(respBody.string(), onEvent)
            }
        }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } finally {
            cancelHandle.dispose()
        }
    }

    private suspend fun parseSseStream(
        reader: BufferedReader,
        onEvent: suspend (TurnEvent) -> Unit,
    ): LlmResponse {
        val contentBuf = StringBuilder()
        val reasoningBuf = StringBuilder()
        val toolAccumulators = linkedMapOf<Int, MutableToolCallBuilder>()
        var finishReason = "stop"
        var usage = TokenUsage()

        var line: String? = reader.readLine()
        while (line != null) {
            coroutineContext.ensureActive()
            val trimmed = line.trim()
            if (trimmed.startsWith("data:")) {
                val data = trimmed.removePrefix("data:").trim()
                if (data == "[DONE]") break
                if (data.isNotEmpty()) {
                    val obj = runCatching { json.parseToJsonElement(data).jsonObject }.getOrNull()
                    if (obj != null) {
                        obj["error"]?.let { errEl ->
                            val msg = (errEl as? JsonObject)?.get("message").stringOrNull() ?: errEl.toString()
                            throw LlmException("Stream error: $msg", retryable = false)
                        }
                        extractOpenAiUsage(obj["usage"] as? JsonObject)?.let { usage = it }
                        val choices = obj["choices"] as? JsonArray
                        val choice0 = choices?.firstOrNull() as? JsonObject
                        if (choice0 != null) {
                            choice0["finish_reason"].stringOrNull()?.takeIf { it.isNotBlank() && it != "null" }?.let {
                                finishReason = it
                            }
                            val delta = (choice0["delta"] ?: choice0["message"]) as? JsonObject
                            if (delta != null) {
                                val rChunk = delta["reasoning_content"].stringOrNull()
                                    ?: delta["reasoning"].stringOrNull()
                                if (!rChunk.isNullOrEmpty()) {
                                    reasoningBuf.append(rChunk)
                                    onEvent(TurnEvent.ReasoningDelta(rChunk))
                                }
                                val cChunk = delta["content"].stringOrNull()
                                if (!cChunk.isNullOrEmpty()) {
                                    contentBuf.append(cChunk)
                                    onEvent(TurnEvent.TextDelta(cChunk))
                                }
                                val tcs = delta["tool_calls"] as? JsonArray
                                tcs?.forEachIndexed { fallbackIdx, el ->
                                    val tcObj = el as? JsonObject ?: return@forEachIndexed
                                    val idx = tcObj["index"]?.jsonPrimitive?.intOrNull ?: fallbackIdx
                                    val acc = toolAccumulators.getOrPut(idx) { MutableToolCallBuilder(idx) }
                                    tcObj["id"].stringOrNull()?.takeIf { it.isNotBlank() }?.let { acc.id = it }
                                    val fn = tcObj["function"] as? JsonObject
                                    fn?.get("name").stringOrNull()?.let { acc.name.append(it) }
                                    fn?.get("arguments").stringOrNull()?.let { acc.args.append(it) }
                                }
                            }
                        }
                    }
                }
            }
            line = reader.readLine()
        }

        val toolCalls = toolAccumulators.entries.sortedBy { it.key }.mapNotNull { (_, b) -> b.buildOrNull() }
        if (contentBuf.isBlank() && reasoningBuf.isBlank() && toolCalls.isEmpty()) {
            throw LlmException(
                "Provider returned an empty completion (finish_reason=$finishReason, " +
                    "${usage.inputTokens} in / ${usage.outputTokens} out). " +
                    "The model may not support this request, or the stream was cut off.",
                retryable = false,
            )
        }
        return LlmResponse(
            content = contentBuf.toString(),
            reasoning = reasoningBuf.toString().takeIf { it.isNotEmpty() },
            toolCalls = toolCalls,
            usage = usage,
            finishReason = finishReason,
        )
    }

    private suspend fun parseNonStreamJson(raw: String, onEvent: suspend (TurnEvent) -> Unit): LlmResponse {
        val obj = json.parseToJsonElement(raw).jsonObject
        val usage = extractOpenAiUsage(obj["usage"] as? JsonObject) ?: TokenUsage()
        val choice0 = obj["choices"]?.jsonArray?.firstOrNull()?.jsonObject
            ?: throw LlmException("No choices returned by provider")
        val finishReason = choice0["finish_reason"].stringOrNull() ?: "stop"
        val msg = choice0["message"]?.jsonObject ?: JsonObject(emptyMap())
        val content = msg["content"].stringOrNull().orEmpty()
        val reasoning = msg["reasoning_content"].stringOrNull()
            ?: msg["reasoning"].stringOrNull()
        if (!reasoning.isNullOrEmpty()) onEvent(TurnEvent.ReasoningDelta(reasoning))
        if (content.isNotEmpty()) onEvent(TurnEvent.TextDelta(content))

        val toolCalls = (msg["tool_calls"] as? JsonArray)?.mapIndexedNotNull { idx, el ->
            val tc = el as? JsonObject ?: return@mapIndexedNotNull null
            val id = tc["id"].stringOrNull()?.takeIf { it.isNotBlank() } ?: "call_$idx"
            val fn = tc["function"] as? JsonObject ?: return@mapIndexedNotNull null
            val name = fn["name"].stringOrNull()?.takeIf { it.isNotBlank() } ?: return@mapIndexedNotNull null
            val args = fn["arguments"].stringOrNull() ?: "{}"
            ToolCall(id = id, name = name, argumentsJson = args)
        } ?: emptyList()

        return LlmResponse(
            content = content,
            reasoning = reasoning,
            toolCalls = toolCalls,
            usage = usage,
            finishReason = finishReason,
        )
    }

    private fun extractOpenAiUsage(u: JsonObject?): TokenUsage? {
        if (u == null) return null
        val details = u["prompt_tokens_details"] as? JsonObject
        val outDetails = u["completion_tokens_details"] as? JsonObject
        return TokenUsage(
            inputTokens = u["prompt_tokens"]?.jsonPrimitive?.intOrNull ?: 0,
            outputTokens = u["completion_tokens"]?.jsonPrimitive?.intOrNull ?: 0,
            cacheReadTokens = details?.get("cached_tokens")?.jsonPrimitive?.intOrNull ?: 0,
            reasoningTokens = outDetails?.get("reasoning_tokens")?.jsonPrimitive?.intOrNull ?: 0,
        )
    }

    private fun buildPayload(req: LlmRequest): JsonObject = buildJsonObject {
        put("model", req.model)
        put("stream", req.stream)
        if (req.stream && !req.baseUrl.contains("mistral", ignoreCase = true)) {
            put("stream_options", buildJsonObject { put("include_usage", true) })
        }
        put("temperature", req.temperature)
        put("max_tokens", req.maxOutputTokens)
        put("messages", buildJsonArray {
            if (req.systemPrompt.isNotBlank()) {
                add(buildJsonObject {
                    put("role", "system")
                    put("content", req.systemPrompt)
                })
            }
            for (m in req.messages) {
                when (m.role) {
                    MessageRole.SYSTEM -> {} // Frozen prompt already emitted at index 0
                    MessageRole.USER -> add(buildJsonObject {
                        put("role", "user")
                        val images = m.attachments.mapNotNull { MediaPayload.base64(it) }
                        if (images.isEmpty()) {
                            put("content", m.content)
                        } else {
                            put("content", buildJsonArray {
                                if (m.content.isNotBlank()) {
                                    add(buildJsonObject {
                                        put("type", "text")
                                        put("text", m.content)
                                    })
                                }
                                for ((mime, data) in images) {
                                    add(buildJsonObject {
                                        put("type", "image_url")
                                        put("image_url", buildJsonObject { put("url", "data:$mime;base64,$data") })
                                    })
                                }
                            })
                        }
                    })
                    MessageRole.ASSISTANT -> add(buildJsonObject {
                        put("role", "assistant")
                        if (m.content.isNotEmpty() || m.toolCalls.isEmpty()) {
                            put("content", m.content)
                        } else {
                            put("content", JsonPrimitive(""))
                        }
                        if (!m.reasoning.isNullOrEmpty() && (
                                req.model.contains("deepseek", ignoreCase = true) ||
                                    req.model.contains("kimi", ignoreCase = true) ||
                                    req.baseUrl.contains("deepseek", ignoreCase = true) ||
                                    req.baseUrl.contains("moonshot", ignoreCase = true)
                                )
                        ) {
                            put("reasoning_content", m.reasoning)
                        }
                        if (m.toolCalls.isNotEmpty()) {
                            put("tool_calls", buildJsonArray {
                                for (tc in m.toolCalls) {
                                    add(buildJsonObject {
                                        put("id", tc.id)
                                        put("type", "function")
                                        put("function", buildJsonObject {
                                            put("name", tc.name)
                                            put("arguments", tc.argumentsJson)
                                        })
                                    })
                                }
                            })
                        }
                    })
                    MessageRole.TOOL -> add(buildJsonObject {
                        put("role", "tool")
                        put("tool_call_id", m.toolCallId ?: "call_unknown")
                        m.toolName?.let { put("name", it) }
                        put("content", m.content)
                    })
                }
            }
        })
        if (req.tools.isNotEmpty()) {
            put("tools", buildJsonArray {
                for (t in req.tools) {
                    add(buildJsonObject {
                        put("type", "function")
                        put("function", buildJsonObject {
                            put("name", t.name)
                            put("description", t.description)
                            put("parameters", t.parameters)
                        })
                    })
                }
            })
        }
    }

    private class MutableToolCallBuilder(val index: Int) {
        var id: String = "call_stream_$index"
        val name = StringBuilder()
        val args = StringBuilder()
        fun buildOrNull(): ToolCall? {
            val n = name.toString().trim()
            if (n.isEmpty()) return null
            val a = args.toString().trim().ifEmpty { "{}" }
            return ToolCall(id = id, name = n, argumentsJson = a)
        }
    }
}

/**
 * Port of `agent/anthropic_adapter.py` + `agent/prompt_caching.py`:
 * Native Anthropic `/v1/messages` SSE streaming client with:
 * - `anthropic-version: 2023-06-01`
 * - `cache_control: {"type": "ephemeral"}` breakpoints on frozen system prompt & final tool definition
 * - Consecutive `tool` results automatically merged into a single `user` message with `tool_result` blocks
 * - Thinking block + signature preservation across assistant turns
 */
class AnthropicLlmClient(
    private val httpClient: OkHttpClient = HermesHttp.client,
) : LlmClient {
    private val json = HermesHttp.json

    override suspend fun complete(request: LlmRequest, onEvent: suspend (TurnEvent) -> Unit): LlmResponse {
        val base = request.baseUrl.trimEnd('/')
        val url = if (base.endsWith("/messages")) base else "$base/messages"
        val payload = buildPayload(request).toString()

        var lastError: Throwable? = null
        var streamedAnything = false
        val guardedOnEvent: suspend (TurnEvent) -> Unit = { event ->
            if (event is TurnEvent.TextDelta || event is TurnEvent.ReasoningDelta) streamedAnything = true
            onEvent(event)
        }
        for (attempt in 1..3) {
            coroutineContext.ensureActive()
            try {
                return executeSingle(url, request, payload, guardedOnEvent)
            } catch (e: LlmException) {
                lastError = e
                if (streamedAnything || !e.retryable || attempt == 3) throw e
            } catch (e: IOException) {
                coroutineContext.ensureActive()
                lastError = LlmException("Network error: ${e.message}", retryable = true, cause = e)
                if (streamedAnything || attempt == 3) throw lastError
            }
            delay(500L * (1 shl (attempt - 1)))
        }
        throw lastError ?: LlmException("Anthropic request failed")
    }

    private suspend fun executeSingle(
        url: String,
        request: LlmRequest,
        payloadJson: String,
        onEvent: suspend (TurnEvent) -> Unit,
    ): LlmResponse = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .post(payloadJson.toRequestBody(HermesHttp.mediaTypeJson))
            .header("x-api-key", request.apiKey.trim())
            .header("anthropic-version", "2023-06-01")
            .header("Accept", if (request.stream) "text/event-stream" else "application/json")
            .build()

        val call = httpClient.newCall(req)
        val cancelHandle = coroutineContext.job.invokeOnCompletion { cause ->
            if (cause is kotlinx.coroutines.CancellationException) call.cancel()
        }
        try {
            call.execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw HermesHttp.classifyHttpError(resp.code, resp.body?.string().orEmpty())
                }
                val body = resp.body ?: throw LlmException("Empty response body", statusCode = resp.code)
                val ct = resp.header("Content-Type").orEmpty().lowercase()
                if (request.stream && (ct.contains("event-stream") || ct.isEmpty())) {
                    parseSse(BufferedReader(InputStreamReader(body.byteStream(), Charsets.UTF_8)), onEvent)
                } else {
                    parseJson(body.string(), onEvent)
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } finally {
            cancelHandle.dispose()
        }
    }

    private suspend fun parseSse(
        reader: BufferedReader,
        onEvent: suspend (TurnEvent) -> Unit,
    ): LlmResponse {
        val textBuf = StringBuilder()
        val thinkingBuf = StringBuilder()
        val signatureBuf = StringBuilder()
        var stopReason = "end_turn"
        var inTokens = 0
        var outTokens = 0
        var cacheRead = 0
        var cacheWrite = 0

        data class BlockState(val type: String, val id: String = "", val name: String = "", val jsonBuf: StringBuilder = StringBuilder())
        val blocks = linkedMapOf<Int, BlockState>()

        var line: String? = reader.readLine()
        while (line != null) {
            coroutineContext.ensureActive()
            val trimmed = line.trim()
            if (trimmed.startsWith("data:")) {
                val data = trimmed.removePrefix("data:").trim()
                if (data.isNotEmpty()) {
                    val obj = runCatching { json.parseToJsonElement(data).jsonObject }.getOrNull()
                    if (obj != null) {
                        when (obj["type"].stringOrNull()) {
                            "error" -> {
                                val msg = (obj["error"] as? JsonObject)?.get("message").stringOrNull() ?: data
                                throw LlmException("Anthropic stream error: $msg")
                            }
                            "message_start" -> {
                                val u = (obj["message"] as? JsonObject)?.get("usage") as? JsonObject
                                if (u != null) {
                                    inTokens = u["input_tokens"]?.jsonPrimitive?.intOrNull ?: inTokens
                                    cacheRead = u["cache_read_input_tokens"]?.jsonPrimitive?.intOrNull ?: cacheRead
                                    cacheWrite = u["cache_creation_input_tokens"]?.jsonPrimitive?.intOrNull ?: cacheWrite
                                }
                            }
                            "content_block_start" -> {
                                val idx = obj["index"]?.jsonPrimitive?.intOrNull ?: 0
                                val cb = obj["content_block"] as? JsonObject
                                val bType = cb?.get("type").stringOrNull() ?: "text"
                                blocks[idx] = BlockState(
                                    type = bType,
                                    id = cb?.get("id").stringOrNull().orEmpty(),
                                    name = cb?.get("name").stringOrNull().orEmpty(),
                                )
                            }
                            "content_block_delta" -> {
                                val idx = obj["index"]?.jsonPrimitive?.intOrNull ?: 0
                                val delta = obj["delta"] as? JsonObject
                                val dType = delta?.get("type").stringOrNull()
                                when (dType) {
                                    "text_delta" -> {
                                        val txt = delta?.get("text").stringOrNull().orEmpty()
                                        if (txt.isNotEmpty()) {
                                            textBuf.append(txt)
                                            onEvent(TurnEvent.TextDelta(txt))
                                        }
                                    }
                                    "thinking_delta" -> {
                                        val th = delta?.get("thinking").stringOrNull().orEmpty()
                                        if (th.isNotEmpty()) {
                                            thinkingBuf.append(th)
                                            onEvent(TurnEvent.ReasoningDelta(th))
                                        }
                                    }
                                    "signature_delta" -> {
                                        signatureBuf.append(delta?.get("signature").stringOrNull().orEmpty())
                                    }
                                    "input_json_delta" -> {
                                        blocks[idx]?.jsonBuf?.append(delta?.get("partial_json").stringOrNull().orEmpty())
                                    }
                                }
                            }
                            "message_delta" -> {
                                val delta = obj["delta"] as? JsonObject
                                delta?.get("stop_reason").stringOrNull()?.let { stopReason = it }
                                val u = obj["usage"] as? JsonObject
                                outTokens = u?.get("output_tokens")?.jsonPrimitive?.intOrNull ?: outTokens
                            }
                        }
                    }
                }
            }
            line = reader.readLine()
        }

        val toolCalls = blocks.entries
            .sortedBy { it.key }
            .mapNotNull { (_, b) ->
                if (b.type == "tool_use" && b.name.isNotEmpty()) {
                    ToolCall(
                        id = b.id.ifEmpty { "toolu_${b.name}" },
                        name = b.name,
                        argumentsJson = b.jsonBuf.toString().trim().ifEmpty { "{}" }
                    )
                } else null
            }

        return LlmResponse(
            content = textBuf.toString(),
            reasoning = thinkingBuf.toString().takeIf { it.isNotEmpty() },
            reasoningSignature = signatureBuf.toString().takeIf { it.isNotEmpty() },
            toolCalls = toolCalls,
            usage = TokenUsage(
                inputTokens = inTokens,
                outputTokens = outTokens,
                cacheReadTokens = cacheRead,
                cacheWriteTokens = cacheWrite,
            ),
            finishReason = stopReason,
        ).also(::requireNonEmpty)
    }

    private suspend fun parseJson(raw: String, onEvent: suspend (TurnEvent) -> Unit): LlmResponse {
        val obj = json.parseToJsonElement(raw).jsonObject
        val textBuf = StringBuilder()
        val thinkingBuf = StringBuilder()
        var sig: String? = null
        val toolCalls = mutableListOf<ToolCall>()

        (obj["content"] as? JsonArray)?.forEach { el ->
            val b = el as? JsonObject ?: return@forEach
            when (b["type"].stringOrNull()) {
                "text" -> {
                    val t = b["text"].stringOrNull().orEmpty()
                    textBuf.append(t)
                    if (t.isNotEmpty()) onEvent(TurnEvent.TextDelta(t))
                }
                "thinking" -> {
                    val t = b["thinking"].stringOrNull().orEmpty()
                    thinkingBuf.append(t)
                    sig = b["signature"].stringOrNull()
                    if (t.isNotEmpty()) onEvent(TurnEvent.ReasoningDelta(t))
                }
                "tool_use" -> {
                    val id = b["id"].stringOrNull() ?: "toolu_${toolCalls.size}"
                    val name = b["name"].stringOrNull() ?: return@forEach
                    val inputStr = (b["input"] as? JsonElement)?.toString() ?: "{}"
                    toolCalls += ToolCall(id = id, name = name, argumentsJson = inputStr)
                }
            }
        }
        val u = obj["usage"] as? JsonObject
        return LlmResponse(
            content = textBuf.toString(),
            reasoning = thinkingBuf.toString().takeIf { it.isNotEmpty() },
            reasoningSignature = sig,
            toolCalls = toolCalls,
            usage = TokenUsage(
                inputTokens = u?.get("input_tokens")?.jsonPrimitive?.intOrNull ?: 0,
                outputTokens = u?.get("output_tokens")?.jsonPrimitive?.intOrNull ?: 0,
                cacheReadTokens = u?.get("cache_read_input_tokens")?.jsonPrimitive?.intOrNull ?: 0,
                cacheWriteTokens = u?.get("cache_creation_input_tokens")?.jsonPrimitive?.intOrNull ?: 0,
            ),
            finishReason = obj["stop_reason"].stringOrNull() ?: "end_turn",
        ).also(::requireNonEmpty)
    }

    private fun requireNonEmpty(resp: LlmResponse): LlmResponse {
        if (resp.content.isBlank() && resp.reasoning.isNullOrBlank() && resp.toolCalls.isEmpty()) {
            throw LlmException(
                "Provider returned an empty completion (finish_reason=${resp.finishReason}, " +
                    "${resp.usage.inputTokens} in / ${resp.usage.outputTokens} out). " +
                    "The model may not support this request, or the stream was cut off.",
                retryable = false,
            )
        }
        return resp
    }

    private fun buildPayload(req: LlmRequest): JsonObject = buildJsonObject {
        put("model", req.model)
        put("max_tokens", req.maxOutputTokens)
        put("stream", req.stream)
        if (req.systemPrompt.isNotBlank()) {
            put("system", buildJsonArray {
                add(buildJsonObject {
                    put("type", "text")
                    put("text", req.systemPrompt)
                    put("cache_control", buildJsonObject { put("type", "ephemeral") })
                })
            })
        }

        // Convert OpenAI-style history to Anthropic role-alternating messages,
        // merging consecutive TOOL messages into a single user message with tool_result blocks.
        val converted = mutableListOf<JsonObject>()
        var i = 0
        while (i < req.messages.size) {
            val m = req.messages[i]
            when (m.role) {
                MessageRole.SYSTEM -> i++
                MessageRole.USER -> {
                    val images = m.attachments.mapNotNull { MediaPayload.base64(it) }
                    converted += buildJsonObject {
                        put("role", "user")
                        put("content", buildJsonArray {
                            if (m.content.isNotBlank()) {
                                add(buildJsonObject {
                                    put("type", "text")
                                    put("text", m.content)
                                })
                            } else if (images.isEmpty()) {
                                add(buildJsonObject {
                                    put("type", "text")
                                    put("text", "(empty message)")
                                })
                            }
                            for ((mime, data) in images) {
                                add(buildJsonObject {
                                    put("type", "image")
                                    put("source", buildJsonObject {
                                        put("type", "base64")
                                        put("media_type", mime)
                                        put("data", data)
                                    })
                                })
                            }
                        })
                    }
                    i++
                }
                MessageRole.ASSISTANT -> {
                    val blocks = buildJsonArray {
                        if (!m.reasoning.isNullOrBlank() && !m.reasoningSignature.isNullOrBlank()) {
                            add(buildJsonObject {
                                put("type", "thinking")
                                put("thinking", m.reasoning)
                                put("signature", m.reasoningSignature)
                            })
                        }
                        if (m.content.isNotBlank()) {
                            add(buildJsonObject {
                                put("type", "text")
                                put("text", m.content)
                            })
                        }
                        for (tc in m.toolCalls) {
                            val parsedInput = runCatching { json.parseToJsonElement(tc.argumentsJson) }
                                .getOrElse { JsonObject(emptyMap()) }
                            add(buildJsonObject {
                                put("type", "tool_use")
                                put("id", tc.id)
                                put("name", tc.name)
                                put("input", parsedInput)
                            })
                        }
                    }
                    if (blocks.isNotEmpty()) {
                        converted += buildJsonObject {
                            put("role", "assistant")
                            put("content", blocks)
                        }
                    }
                    i++
                }
                MessageRole.TOOL -> {
                    val toolBlocks = buildJsonArray {
                        while (i < req.messages.size && req.messages[i].role == MessageRole.TOOL) {
                            val tm = req.messages[i]
                            add(buildJsonObject {
                                put("type", "tool_result")
                                put("tool_use_id", tm.toolCallId ?: "toolu_unknown")
                                put("content", tm.content)
                            })
                            i++
                        }
                    }
                    converted += buildJsonObject {
                        put("role", "user")
                        put("content", toolBlocks)
                    }
                }
            }
        }
        // Coalesce adjacent same-role entries (e.g. tool_result followed by /steer user note)
        // so Anthropic's strict role alternation contract never fails with HTTP 400.
        val coalesced = mutableListOf<JsonObject>()
        for (item in converted) {
            val prev = coalesced.lastOrNull()
            val prevRole = prev?.get("role").stringOrNull()
            val curRole = item["role"].stringOrNull()
            if (prev != null && prevRole != null && prevRole == curRole) {
                val prevArr = prev["content"] as? JsonArray ?: JsonArray(emptyList())
                val curArr = item["content"] as? JsonArray ?: JsonArray(emptyList())
                coalesced[coalesced.lastIndex] = buildJsonObject {
                    put("role", curRole)
                    put("content", JsonArray(prevArr + curArr))
                }
            } else {
                coalesced += item
            }
        }
        put("messages", JsonArray(coalesced))

        if (req.tools.isNotEmpty()) {
            put("tools", buildJsonArray {
                req.tools.forEachIndexed { idx, t ->
                    add(buildJsonObject {
                        put("name", t.name)
                        put("description", t.description)
                        put("input_schema", t.parameters)
                        if (idx == req.tools.lastIndex) {
                            put("cache_control", buildJsonObject { put("type", "ephemeral") })
                        }
                    })
                }
            })
        }
    }
}

/**
 * Native OpenAI `/v1/responses` streaming & JSON client (adapted from Hermes `codex_responses_adapter.py`
 * and Open Dot `src/server/agent/runtime.ts`), supporting `instructions`, `function_call`,
 * `function_call_output`, reasoning summary deltas, and image inputs.
 */
class OpenAiResponsesLlmClient(
    private val httpClient: OkHttpClient = HermesHttp.client,
) : LlmClient {
    private val json = HermesHttp.json

    override suspend fun complete(request: LlmRequest, onEvent: suspend (TurnEvent) -> Unit): LlmResponse {
        val base = request.baseUrl.trimEnd('/')
        val url = if (base.endsWith("/responses")) base else "$base/responses"
        val payloadStr = buildPayload(request).toString()

        var lastError: Throwable? = null
        var streamedAnything = false
        val guardedOnEvent: suspend (TurnEvent) -> Unit = { event ->
            if (event is TurnEvent.TextDelta || event is TurnEvent.ReasoningDelta) streamedAnything = true
            onEvent(event)
        }
        for (attempt in 1..3) {
            coroutineContext.ensureActive()
            try {
                return executeSingle(url, request, payloadStr, guardedOnEvent)
            } catch (e: LlmException) {
                lastError = e
                if (streamedAnything || !e.retryable || attempt == 3) throw e
            } catch (e: IOException) {
                coroutineContext.ensureActive()
                lastError = LlmException("Network error: ${e.message}", retryable = true, cause = e)
                if (streamedAnything || attempt == 3) throw lastError
            }
            delay(500L * (1 shl (attempt - 1)))
        }
        throw lastError ?: LlmException("OpenAI Responses request failed")
    }

    private suspend fun executeSingle(
        url: String,
        request: LlmRequest,
        payloadJson: String,
        onEvent: suspend (TurnEvent) -> Unit,
    ): LlmResponse = withContext(Dispatchers.IO) {
        val reqBuilder = Request.Builder()
            .url(url)
            .post(payloadJson.toRequestBody(HermesHttp.mediaTypeJson))
            .header("Accept", if (request.stream) "text/event-stream" else "application/json")
        if (request.apiKey.isNotBlank()) {
            reqBuilder.header("Authorization", "Bearer ${request.apiKey.trim()}")
        }
        val call = httpClient.newCall(reqBuilder.build())
        val cancelHandle = coroutineContext.job.invokeOnCompletion { cause ->
            if (cause is kotlinx.coroutines.CancellationException) call.cancel()
        }
        try {
            call.execute().use { resp ->
                if (!resp.isSuccessful) {
                    throw HermesHttp.classifyHttpError(resp.code, resp.body?.string().orEmpty())
                }
                val body = resp.body ?: throw LlmException("Empty HTTP response body", statusCode = resp.code)
                val ct = resp.header("Content-Type").orEmpty().lowercase()
                if (request.stream && (ct.contains("event-stream") || ct.isEmpty())) {
                    parseSse(BufferedReader(InputStreamReader(body.byteStream(), Charsets.UTF_8)), onEvent)
                } else {
                    parseJson(body.string(), onEvent)
                }
            }
        } finally {
            cancelHandle.dispose()
        }
    }

    private suspend fun parseSse(reader: BufferedReader, onEvent: suspend (TurnEvent) -> Unit): LlmResponse {
        val textBuf = StringBuilder()
        val reasoningBuf = StringBuilder()
        data class FnAcc(var callId: String = "", var name: String = "", val args: StringBuilder = StringBuilder())
        val fnCalls = linkedMapOf<String, FnAcc>()
        var usage = TokenUsage()
        var finishReason = "stop"

        var line: String? = reader.readLine()
        while (line != null) {
            coroutineContext.ensureActive()
            val trimmed = line.trim()
            if (trimmed.startsWith("data:")) {
                val data = trimmed.removePrefix("data:").trim()
                if (data == "[DONE]") break
                if (data.isNotEmpty()) {
                    val obj = runCatching { json.parseToJsonElement(data).jsonObject }.getOrNull()
                    if (obj != null) {
                        when (obj["type"].stringOrNull()) {
                            "error", "response.failed" -> {
                                val msg = (obj["error"] as? JsonObject)?.get("message").stringOrNull()
                                    ?: ((obj["response"] as? JsonObject)?.get("error") as? JsonObject)?.get("message").stringOrNull()
                                    ?: data
                                throw LlmException("Responses stream error: $msg")
                            }
                            "response.output_text.delta" -> {
                                val d = obj["delta"].stringOrNull().orEmpty()
                                if (d.isNotEmpty()) {
                                    textBuf.append(d)
                                    onEvent(TurnEvent.TextDelta(d))
                                }
                            }
                            "response.reasoning_summary_text.delta", "response.reasoning_text.delta" -> {
                                val d = obj["delta"].stringOrNull().orEmpty()
                                if (d.isNotEmpty()) {
                                    reasoningBuf.append(d)
                                    onEvent(TurnEvent.ReasoningDelta(d))
                                }
                            }
                            "response.output_item.added", "response.output_item.done" -> {
                                val item = obj["item"] as? JsonObject
                                if (item != null && item["type"].stringOrNull() == "function_call") {
                                    val key = item["id"].stringOrNull() ?: item["call_id"].stringOrNull() ?: "fc_${fnCalls.size}"
                                    val acc = fnCalls.getOrPut(key) { FnAcc() }
                                    item["call_id"].stringOrNull()?.takeIf { it.isNotBlank() }?.let { acc.callId = it }
                                    item["name"].stringOrNull()?.takeIf { it.isNotBlank() }?.let { acc.name = it }
                                    if (obj["type"].stringOrNull() == "response.output_item.done") {
                                        val fullArgs = item["arguments"].stringOrNull()
                                        if (!fullArgs.isNullOrBlank() && acc.args.isEmpty()) acc.args.append(fullArgs)
                                    }
                                }
                            }
                            "response.function_call_arguments.delta" -> {
                                val itemId = obj["item_id"].stringOrNull() ?: "fc_0"
                                val acc = fnCalls.getOrPut(itemId) { FnAcc() }
                                obj["delta"].stringOrNull()?.let { acc.args.append(it) }
                            }
                            "response.completed" -> {
                                val respObj = obj["response"] as? JsonObject
                                usage = parseResponsesUsage(respObj?.get("usage") as? JsonObject) ?: usage
                                respObj?.get("status").stringOrNull()?.let { finishReason = it }
                            }
                        }
                    }
                }
            }
            line = reader.readLine()
        }

        val calls = fnCalls.values.mapIndexedNotNull { idx, acc ->
            if (acc.name.isBlank()) null
            else ToolCall(
                id = acc.callId.ifBlank { "call_resp_$idx" },
                name = acc.name,
                argumentsJson = acc.args.toString().trim().ifEmpty { "{}" },
            )
        }
        return LlmResponse(
            content = textBuf.toString(),
            reasoning = reasoningBuf.toString().takeIf { it.isNotEmpty() },
            toolCalls = calls,
            usage = usage,
            finishReason = finishReason,
        )
    }

    private suspend fun parseJson(raw: String, onEvent: suspend (TurnEvent) -> Unit): LlmResponse {
        val obj = json.parseToJsonElement(raw).jsonObject
        val textBuf = StringBuilder()
        val reasoningBuf = StringBuilder()
        val calls = mutableListOf<ToolCall>()

        (obj["output"] as? JsonArray)?.forEachIndexed { idx, el ->
            val item = el as? JsonObject ?: return@forEachIndexed
            when (item["type"].stringOrNull()) {
                "message" -> {
                    (item["content"] as? JsonArray)?.forEach { cEl ->
                        val cObj = cEl as? JsonObject ?: return@forEach
                        val txt = cObj["text"].stringOrNull().orEmpty()
                        if (txt.isNotEmpty()) {
                            textBuf.append(txt)
                            onEvent(TurnEvent.TextDelta(txt))
                        }
                    }
                }
                "reasoning" -> {
                    (item["summary"] as? JsonArray)?.forEach { sEl ->
                        val txt = (sEl as? JsonObject)?.get("text").stringOrNull().orEmpty()
                        if (txt.isNotEmpty()) {
                            reasoningBuf.append(txt)
                            onEvent(TurnEvent.ReasoningDelta(txt))
                        }
                    }
                }
                "function_call" -> {
                    val name = item["name"].stringOrNull().orEmpty()
                    if (name.isNotBlank()) {
                        calls += ToolCall(
                            id = item["call_id"].stringOrNull() ?: "call_resp_$idx",
                            name = name,
                            argumentsJson = item["arguments"].stringOrNull() ?: "{}",
                        )
                    }
                }
            }
        }
        return LlmResponse(
            content = textBuf.toString(),
            reasoning = reasoningBuf.toString().takeIf { it.isNotEmpty() },
            toolCalls = calls,
            usage = parseResponsesUsage(obj["usage"] as? JsonObject) ?: TokenUsage(),
            finishReason = obj["status"].stringOrNull() ?: "completed",
        )
    }

    private fun parseResponsesUsage(u: JsonObject?): TokenUsage? {
        if (u == null) return null
        val inDetails = u["input_tokens_details"] as? JsonObject
        val outDetails = u["output_tokens_details"] as? JsonObject
        return TokenUsage(
            inputTokens = u["input_tokens"]?.jsonPrimitive?.intOrNull ?: 0,
            outputTokens = u["output_tokens"]?.jsonPrimitive?.intOrNull ?: 0,
            cacheReadTokens = inDetails?.get("cached_tokens")?.jsonPrimitive?.intOrNull ?: 0,
            reasoningTokens = outDetails?.get("reasoning_tokens")?.jsonPrimitive?.intOrNull ?: 0,
        )
    }

    private fun buildPayload(req: LlmRequest): JsonObject = buildJsonObject {
        put("model", req.model)
        put("stream", req.stream)
        put("max_output_tokens", req.maxOutputTokens)
        if (req.systemPrompt.isNotBlank()) {
            put("instructions", req.systemPrompt)
        }
        put("input", buildJsonArray {
            for (m in req.messages) {
                when (m.role) {
                    MessageRole.SYSTEM -> {}
                    MessageRole.USER -> add(buildJsonObject {
                        put("role", "user")
                        val images = m.attachments.mapNotNull { MediaPayload.base64(it) }
                        if (images.isEmpty()) {
                            put("content", m.content)
                        } else {
                            put("content", buildJsonArray {
                                if (m.content.isNotBlank()) {
                                    add(buildJsonObject { put("type", "input_text"); put("text", m.content) })
                                }
                                for ((mime, data) in images) {
                                    add(buildJsonObject { put("type", "input_image"); put("image_url", "data:$mime;base64,$data") })
                                }
                            })
                        }
                    })
                    MessageRole.ASSISTANT -> {
                        if (m.content.isNotBlank()) {
                            add(buildJsonObject {
                                put("role", "assistant")
                                put("content", buildJsonArray {
                                    add(buildJsonObject { put("type", "output_text"); put("text", m.content) })
                                })
                            })
                        }
                        for (tc in m.toolCalls) {
                            add(buildJsonObject {
                                put("type", "function_call")
                                put("call_id", tc.id)
                                put("name", tc.name)
                                put("arguments", tc.argumentsJson)
                            })
                        }
                    }
                    MessageRole.TOOL -> add(buildJsonObject {
                        put("type", "function_call_output")
                        put("call_id", m.toolCallId ?: "call_unknown")
                        put("output", m.content)
                    })
                }
            }
        })
        if (req.tools.isNotEmpty()) {
            put("tools", buildJsonArray {
                for (t in req.tools) {
                    add(buildJsonObject {
                        put("type", "function")
                        put("name", t.name)
                        put("description", t.description)
                        put("parameters", t.parameters)
                    })
                }
            })
        }
    }
}

/**
 * Port of `agent/chat_completion_helpers.py` (`try_activate_fallback`) + `agent/auxiliary_client.py`:
 * Executes the primary provider/model and automatically fails over across `config.fallbackModels`
 * on rate-limit, auth, server, or stream failures.
 */
class LlmRouter(
    private val openAiClient: LlmClient = OpenAiCompatLlmClient(),
    private val anthropicClient: LlmClient = AnthropicLlmClient(),
    private val responsesClient: LlmClient = OpenAiResponsesLlmClient(),
) {
    suspend fun completeWithFallback(
        config: HermesConfig,
        apiKeyResolver: (providerId: String) -> String,
        systemPrompt: String,
        messages: List<Message>,
        tools: List<ToolSchemaSpec>,
        onEvent: suspend (TurnEvent) -> Unit = {},
    ): Pair<LlmResponse, String> {
        val candidates = buildList {
            add(FallbackTarget(config.providerId, config.model, config.baseUrl))
            addAll(config.fallbackModels)
        }

        var lastException: LlmException? = null
        for ((idx, target) in candidates.withIndex()) {
            val resolvedUrl = target.baseUrl.ifBlank { ProviderRegistry.byId(target.providerId).defaultBaseUrl }
            val resolvedKey = apiKeyResolver(target.providerId)
            val profile = ProviderRegistry.byId(target.providerId)
            if (resolvedKey.isBlank() && !profile.supportsLocalNoKey) {
                val err = LlmException("Missing API key for provider '${target.providerId}'.", statusCode = 401, isAuthFailure = true)
                lastException = err
                if (idx == candidates.lastIndex) throw err
                continue
            }

            if (idx > 0) {
                val prev = candidates[idx - 1]
                onEvent(
                    TurnEvent.FallbackSwitched(
                        fromModel = "${prev.providerId}/${prev.model}",
                        toProvider = target.providerId,
                        toModel = target.model,
                        reason = lastException?.message ?: "Primary provider failed"
                    )
                )
            }

            val req = LlmRequest(
                providerId = target.providerId,
                baseUrl = resolvedUrl,
                apiKey = resolvedKey,
                model = target.model,
                systemPrompt = systemPrompt,
                messages = messages,
                tools = tools,
                maxOutputTokens = config.maxOutputTokens,
                temperature = config.temperature,
                stream = config.streamResponses,
            )

            val client = when (ProviderRegistry.resolveApiMode(config.apiModeOverride, target.providerId, resolvedUrl)) {
                ApiMode.ANTHROPIC_MESSAGES -> anthropicClient
                ApiMode.OPENAI_RESPONSES -> responsesClient
                ApiMode.CHAT_COMPLETIONS -> openAiClient
            }

            try {
                val response = client.complete(req, onEvent)
                return response to "${target.providerId}/${target.model}"
            } catch (e: LlmException) {
                lastException = e
                if (e.isContextOverflow || idx == candidates.lastIndex) {
                    throw e
                }
            }
        }
        throw lastException ?: LlmException("No provider candidates available")
    }

    suspend fun runAuxiliaryTask(
        config: HermesConfig,
        apiKeyResolver: (providerId: String) -> String,
        systemPrompt: String,
        userPrompt: String,
    ): String? {
        val auxModel = config.auxiliaryModel.ifBlank { config.model }
        val auxConfig = config.copy(model = auxModel, streamResponses = false, maxOutputTokens = 1500, temperature = 0.1)
        return runCatching {
            val (resp, _) = completeWithFallback(
                config = auxConfig,
                apiKeyResolver = apiKeyResolver,
                systemPrompt = systemPrompt,
                messages = listOf(
                    Message(
                        sessionId = "aux",
                        role = MessageRole.USER,
                        content = userPrompt
                    )
                ),
                tools = emptyList(),
            )
            resp.content.trim().takeIf { it.isNotEmpty() }
        }.getOrNull()
    }
}
