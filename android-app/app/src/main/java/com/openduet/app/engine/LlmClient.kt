package com.openduet.app.engine

import android.util.Log
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.coroutines.coroutineContext

/**
 * Multi-provider streaming LLM client for OpenAI-compatible (`/chat/completions`), Anthropic
 * (`/messages`), and Google Gemini (`:streamGenerateContent?alt=sse`) endpoints.
 * Integrates `LlmRetryPolicy` (OpenCode retry/backoff + Retry-After) and fast cooldown failover.
 */
class LlmClient(private val db: OpenDuetDatabase) {
    companion object {
        private const val TAG = "LlmClient"
        private const val PROVIDER_COOLDOWN_MS = 120_000L
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    }

    private val cooldownUntilMs = ConcurrentHashMap<String, Long>()

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    data class StreamToolCall(
        val id: String,
        val name: String,
        val argumentsJson: String,
    )

    data class TurnResponse(
        val text: String,
        val reasoning: String,
        val toolCalls: List<StreamToolCall>,
        val finishReason: String,
        val providerLabel: String,
        val model: String,
    )

    data class StreamCallbacks(
        val onTextDelta: suspend (String) -> Unit = {},
        val onRetryStatus: suspend (String) -> Unit = {},
    )

    suspend fun streamCompletion(
        systemPrompt: String,
        messages: List<JSONObject>,
        tools: JSONArray,
        callbacks: StreamCallbacks = StreamCallbacks(),
    ): TurnResponse {
        val rawChain = db.getOrderedFailoverChain()
        if (rawChain.isEmpty()) {
            throw IllegalStateException("No AI model provider is configured. Open Settings -> AI model & providers to configure one.")
        }
        val now = System.currentTimeMillis()
        val healthy = rawChain.filter { (cooldownUntilMs[it.id] ?: 0L) <= now }
        val cooling = rawChain.filter { (cooldownUntilMs[it.id] ?: 0L) > now }
        val chain = healthy + cooling

        val maxRetries = db.getKv("max_retries", "5").toIntOrNull()?.coerceIn(1, 8) ?: 5
        var lastError: Throwable? = null

        for ((chainIdx, provider) in chain.withIndex()) {
            var attempt = 0
            while (coroutineContext.isActive) {
                try {
                    val result = executeSingleProviderStream(provider, systemPrompt, messages, tools, callbacks)
                    cooldownUntilMs.remove(provider.id)
                    return result
                } catch (e: ProviderHttpException) {
                    lastError = e
                    val kind = LlmRetryPolicy.classifyHttp(e.statusCode, e.body, e.headers)
                    val maxForKind = LlmRetryPolicy.maxAttemptsFor(kind, maxRetries)
                    val hasBackup = chainIdx + 1 < chain.size && LlmRetryPolicy.shouldFailover(kind)
                    if (hasBackup) {
                        cooldownUntilMs[provider.id] = System.currentTimeMillis() + PROVIDER_COOLDOWN_MS
                        Log.w(TAG, "Fast failover from ${provider.id} (120s cooldown) to ${chain[chainIdx + 1].id}: ${e.message}")
                        callbacks.onRetryStatus("Switching to ${chain[chainIdx + 1].label}…")
                        break
                    }
                    val delayMs = LlmRetryPolicy.computeDelayMs(attempt, kind)
                    if (attempt < maxForKind) {
                        Log.w(TAG, "Retry provider=${provider.id} attempt=${attempt + 1}/$maxForKind in ${delayMs}ms: ${e.message}")
                        callbacks.onRetryStatus("Retrying ${provider.label} (${attempt + 1}/$maxForKind)…")
                        delay(delayMs)
                        attempt++
                        continue
                    }
                    throw e
                } catch (e: Throwable) {
                    if (!coroutineContext.isActive) throw e
                    lastError = e
                    val kind = LlmRetryPolicy.classifyException(e)
                    val maxForKind = LlmRetryPolicy.maxAttemptsFor(kind, maxRetries)
                    val hasBackup = chainIdx + 1 < chain.size && LlmRetryPolicy.shouldFailover(kind)
                    if (hasBackup) {
                        cooldownUntilMs[provider.id] = System.currentTimeMillis() + PROVIDER_COOLDOWN_MS
                        Log.w(TAG, "Fast failover after exception from ${provider.id} (120s cooldown) to ${chain[chainIdx + 1].id}: ${e.message}")
                        callbacks.onRetryStatus("Switching to ${chain[chainIdx + 1].label}…")
                        break
                    }
                    val delayMs = LlmRetryPolicy.computeDelayMs(attempt, kind)
                    if (attempt < maxForKind) {
                        Log.w(TAG, "Retry network error provider=${provider.id} attempt=${attempt + 1}/$maxForKind in ${delayMs}ms: ${e.message}")
                        callbacks.onRetryStatus("Connection issue — retrying (${attempt + 1}/$maxForKind)…")
                        delay(delayMs)
                        attempt++
                        continue
                    }
                    throw e
                }
            }
        }
        throw lastError ?: IllegalStateException("All AI providers failed.")
    }

    suspend fun testConnection(
        id: String,
        baseUrl: String,
        apiKeyDraft: String?,
        model: String,
        wireFormat: String,
    ): JSONObject {
        val storedKey = db.listProviders().firstOrNull { it.id == id }?.apiKey ?: ""
        val key = apiKeyDraft?.takeIf { it.isNotBlank() } ?: storedKey
        val config = OpenDuetDatabase.ProviderConfig(
            id = id,
            label = id,
            baseUrl = baseUrl,
            apiKey = key,
            model = model,
            wireFormat = wireFormat,
            priority = 1,
            enabled = true,
            isActive = true,
        )
        val t0 = System.currentTimeMillis()
        return try {
            val res = executeSingleProviderStream(
                provider = config,
                systemPrompt = "You are a connectivity probe. Reply with exactly: OK",
                messages = listOf(JSONObject().put("role", "user").put("content", "Reply with OK")),
                tools = JSONArray(),
            )
            JSONObject().apply {
                put("ok", true)
                put("latencyMs", System.currentTimeMillis() - t0)
                put("reply", res.text.trim().ifBlank { "Connected" }.take(120))
            }
        } catch (t: Throwable) {
            JSONObject().apply {
                put("ok", false)
                put("latencyMs", System.currentTimeMillis() - t0)
                put("error", t.message ?: t.javaClass.simpleName)
            }
        }
    }

    private suspend fun executeSingleProviderStream(
        provider: OpenDuetDatabase.ProviderConfig,
        systemPrompt: String,
        messages: List<JSONObject>,
        tools: JSONArray,
        callbacks: StreamCallbacks = StreamCallbacks(),
    ): TurnResponse {
        return when (provider.wireFormat.lowercase()) {
            "anthropic" -> streamAnthropic(provider, systemPrompt, messages, tools, callbacks)
            "gemini" -> streamGemini(provider, systemPrompt, messages, tools, callbacks)
            else -> streamOpenAi(provider, systemPrompt, messages, tools, callbacks)
        }
    }

    private suspend fun streamOpenAi(
        provider: OpenDuetDatabase.ProviderConfig,
        systemPrompt: String,
        messages: List<JSONObject>,
        tools: JSONArray,
        callbacks: StreamCallbacks,
    ): TurnResponse {
        val cleanBase = provider.baseUrl.trimEnd('/')
        val endpoint = if (cleanBase.endsWith("/chat/completions")) cleanBase else "$cleanBase/chat/completions"

        val apiMessages = JSONArray()
        if (systemPrompt.isNotBlank()) {
            apiMessages.put(JSONObject().put("role", "system").put("content", systemPrompt))
        }
        val knownToolCallIds = HashSet<String>()
        for (m in messages) {
            when (m.optString("role")) {
                "user" -> {
                    val text = db.extractMessageText(m.opt("content"))
                    if (text.isNotBlank()) {
                        apiMessages.put(JSONObject().put("role", "user").put("content", text))
                    }
                }
                "assistant" -> {
                    val out = JSONObject().put("role", "assistant")
                    val text = db.extractMessageText(m.opt("content"))
                    val tcs = m.optJSONArray("toolCalls")
                    if (tcs != null && tcs.length() > 0) {
                        val openAiTcs = JSONArray()
                        for (i in 0 until tcs.length()) {
                            val tc = tcs.optJSONObject(i) ?: continue
                            val fn = tc.optJSONObject("function")
                            val tcId = tc.optString("id").ifBlank { OpenDuetDatabase.newId("call") }
                            val tcName = fn?.optString("name") ?: tc.optString("name")
                            val tcArgs = fn?.optString("arguments") ?: tc.opt("args")?.toString() ?: "{}"
                            if (tcName.isBlank()) continue
                            knownToolCallIds.add(tcId)
                            openAiTcs.put(
                                JSONObject()
                                    .put("id", tcId)
                                    .put("type", "function")
                                    .put(
                                        "function",
                                        JSONObject().put("name", tcName).put("arguments", tcArgs),
                                    )
                            )
                        }
                        if (openAiTcs.length() > 0) out.put("tool_calls", openAiTcs)
                    }
                    if (text.isNotBlank()) out.put("content", text)
                    else if (!out.has("tool_calls")) out.put("content", "")
                    else out.put("content", JSONObject.NULL)
                    apiMessages.put(out)
                }
                "tool" -> {
                    val tcId = m.optString("toolCallId")
                    if (tcId.isNotBlank() && knownToolCallIds.contains(tcId)) {
                        val raw = db.extractMessageText(m.opt("content"))
                        apiMessages.put(
                            JSONObject()
                                .put("role", "tool")
                                .put("tool_call_id", tcId)
                                .put("content", raw.ifBlank { "{}" })
                        )
                    }
                }
            }
        }

        val payload = JSONObject().apply {
            put("model", provider.model)
            put("messages", apiMessages)
            put("stream", true)
            if (tools.length() > 0) {
                put("tools", tools)
                put("tool_choice", "auto")
            }
        }

        val reqBuilder = Request.Builder()
            .url(endpoint)
            .header("Accept", "text/event-stream")
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(JSON_MEDIA))
        if (provider.apiKey.isNotBlank() && provider.apiKey != "anonymous") {
            reqBuilder.header("Authorization", "Bearer ${provider.apiKey}")
        }

        val textBuf = StringBuilder()
        val reasonBuf = StringBuilder()
        val toolBuilders = LinkedHashMap<Int, Triple<StringBuilder, StringBuilder, StringBuilder>>()
        var finishReason = "stop"

        httpClient.newCall(reqBuilder.build()).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                val headerMap = resp.headers.names().associateWith { resp.header(it).orEmpty() }
                throw ProviderHttpException(resp.code, errBody, headerMap)
            }
            val source = resp.body?.source() ?: throw IOException("Empty response stream")
            while (!source.exhausted() && coroutineContext.isActive) {
                val line = source.readUtf8Line() ?: break
                if (!line.startsWith("data:")) continue
                val data = line.removePrefix("data:").trim()
                if (data == "[DONE]" || data.isEmpty()) continue

                val chunk = try {
                    JSONObject(data)
                } catch (_: Throwable) {
                    continue
                }
                chunk.optJSONObject("error")?.let { errObj ->
                    val code = errObj.optInt("code", 500)
                    throw ProviderHttpException(code, data, emptyMap())
                }
                val choice = chunk.optJSONArray("choices")?.optJSONObject(0) ?: continue
                choice.optString("finish_reason").takeIf { it.isNotBlank() && it != "null" }?.let {
                    finishReason = it
                }
                val delta = choice.optJSONObject("delta") ?: continue

                if (!delta.isNull("content")) {
                    val piece = delta.optString("content")
                    if (piece.isNotEmpty()) {
                        textBuf.append(piece)
                        callbacks.onTextDelta(piece)
                    }
                }
                if (!delta.isNull("reasoning_content")) {
                    reasonBuf.append(delta.optString("reasoning_content"))
                }
                val tcDeltas = delta.optJSONArray("tool_calls")
                if (tcDeltas != null) {
                    for (i in 0 until tcDeltas.length()) {
                        val tcd = tcDeltas.optJSONObject(i) ?: continue
                        val idx = tcd.optInt("index", i)
                        val entry = toolBuilders.getOrPut(idx) {
                            Triple(StringBuilder(), StringBuilder(), StringBuilder())
                        }
                        tcd.optString("id").takeIf { it.isNotEmpty() }?.let { entry.first.append(it) }
                        val fn = tcd.optJSONObject("function")
                        if (fn != null) {
                            fn.optString("name").takeIf { it.isNotEmpty() }?.let { entry.second.append(it) }
                            if (!fn.isNull("arguments")) {
                                entry.third.append(fn.optString("arguments"))
                            }
                        }
                    }
                }
            }
        }

        val parsedTools = toolBuilders.entries.sortedBy { it.key }.mapNotNull { (_, triple) ->
            val name = triple.second.toString().trim()
            if (name.isEmpty()) return@mapNotNull null
            val id = triple.first.toString().ifBlank { OpenDuetDatabase.newId("call") }
            val repaired = ToolJsonRepair.repairArgumentsJson(triple.third.toString()).toString()
            StreamToolCall(id = id, name = name, argumentsJson = repaired)
        }

        return TurnResponse(
            text = textBuf.toString(),
            reasoning = reasonBuf.toString(),
            toolCalls = parsedTools,
            finishReason = finishReason,
            providerLabel = provider.label,
            model = provider.model,
        )
    }

    private suspend fun streamAnthropic(
        provider: OpenDuetDatabase.ProviderConfig,
        systemPrompt: String,
        messages: List<JSONObject>,
        tools: JSONArray,
        callbacks: StreamCallbacks,
    ): TurnResponse {
        val cleanBase = provider.baseUrl.ifBlank { "https://api.anthropic.com/v1" }.trimEnd('/')
        val endpoint = if (cleanBase.endsWith("/messages")) cleanBase else "$cleanBase/messages"

        val anthMsgs = JSONArray()
        for (m in messages) {
            val role = m.optString("role")
            val text = db.extractMessageText(m.opt("content"))
            when (role) {
                "user" -> if (text.isNotBlank()) anthMsgs.put(JSONObject().put("role", "user").put("content", text))
                "assistant" -> {
                    val blocks = JSONArray()
                    if (text.isNotBlank()) blocks.put(JSONObject().put("type", "text").put("text", text))
                    val tcs = m.optJSONArray("toolCalls")
                    if (tcs != null) {
                        for (i in 0 until tcs.length()) {
                            val tc = tcs.optJSONObject(i) ?: continue
                            val fn = tc.optJSONObject("function") ?: continue
                            blocks.put(
                                JSONObject()
                                    .put("type", "tool_use")
                                    .put("id", tc.optString("id"))
                                    .put("name", fn.optString("name"))
                                    .put("input", ToolJsonRepair.repairArgumentsJson(fn.optString("arguments")))
                            )
                        }
                    }
                    if (blocks.length() > 0) anthMsgs.put(JSONObject().put("role", "assistant").put("content", blocks))
                }
                "tool" -> {
                    val tcId = m.optString("toolCallId")
                    if (tcId.isNotBlank()) {
                        anthMsgs.put(
                            JSONObject().put("role", "user").put(
                                "content",
                                JSONArray().put(
                                    JSONObject()
                                        .put("type", "tool_result")
                                        .put("tool_use_id", tcId)
                                        .put("content", text.ifBlank { "{}" })
                                )
                            )
                        )
                    }
                }
            }
        }

        val anthTools = JSONArray()
        for (i in 0 until tools.length()) {
            val t = tools.optJSONObject(i)?.optJSONObject("function") ?: continue
            anthTools.put(
                JSONObject()
                    .put("name", t.optString("name"))
                    .put("description", t.optString("description"))
                    .put("input_schema", t.optJSONObject("parameters") ?: JSONObject().put("type", "object"))
            )
        }

        val body = JSONObject().apply {
            put("model", provider.model)
            put("max_tokens", 8192)
            put("stream", true)
            if (systemPrompt.isNotBlank()) put("system", systemPrompt)
            put("messages", anthMsgs)
            if (anthTools.length() > 0) put("tools", anthTools)
        }

        val req = Request.Builder()
            .url(endpoint)
            .header("x-api-key", provider.apiKey)
            .header("anthropic-version", "2023-06-01")
            .header("content-type", "application/json")
            .post(body.toString().toRequestBody(JSON_MEDIA))
            .build()

        val textBuf = StringBuilder()
        val blocks = LinkedHashMap<Int, Triple<String, String, StringBuilder>>() // type, id|name, json
        var stopReason = "end_turn"

        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                val headerMap = resp.headers.names().associateWith { resp.header(it).orEmpty() }
                throw ProviderHttpException(resp.code, errBody, headerMap)
            }
            val src = resp.body?.source() ?: throw IOException("Empty stream")
            while (!src.exhausted() && coroutineContext.isActive) {
                val line = src.readUtf8Line() ?: break
                if (!line.startsWith("data:")) continue
                val data = line.removePrefix("data:").trim()
                if (data.isEmpty()) continue
                val ev = try { JSONObject(data) } catch (_: Throwable) { continue }
                when (ev.optString("type")) {
                    "content_block_start" -> {
                        val idx = ev.optInt("index", 0)
                        val cb = ev.optJSONObject("content_block") ?: continue
                        if (cb.optString("type") == "tool_use") {
                            blocks[idx] = Triple("tool_use", "${cb.optString("id")}|${cb.optString("name")}", StringBuilder())
                        }
                    }
                    "content_block_delta" -> {
                        val idx = ev.optInt("index", 0)
                        val delta = ev.optJSONObject("delta") ?: continue
                        when (delta.optString("type")) {
                            "text_delta" -> {
                                val t = delta.optString("text")
                                textBuf.append(t)
                                callbacks.onTextDelta(t)
                            }
                            "input_json_delta" -> {
                                blocks[idx]?.third?.append(delta.optString("partial_json"))
                            }
                        }
                    }
                    "message_delta" -> {
                        ev.optJSONObject("delta")?.optString("stop_reason")?.takeIf { it.isNotBlank() }?.let {
                            stopReason = it
                        }
                    }
                }
            }
        }

        val parsedTools = blocks.values.filter { it.first == "tool_use" }.map { (_, meta, raw) ->
            val parts = meta.split("|", limit = 2)
            StreamToolCall(
                id = parts.getOrElse(0) { OpenDuetDatabase.newId("call") },
                name = parts.getOrElse(1) { "" },
                argumentsJson = ToolJsonRepair.repairArgumentsJson(raw.toString()).toString(),
            )
        }
        return TurnResponse(textBuf.toString(), "", parsedTools, stopReason, provider.label, provider.model)
    }

    private suspend fun streamGemini(
        provider: OpenDuetDatabase.ProviderConfig,
        systemPrompt: String,
        messages: List<JSONObject>,
        tools: JSONArray,
        callbacks: StreamCallbacks,
    ): TurnResponse {
        val base = provider.baseUrl.ifBlank { "https://generativelanguage.googleapis.com/v1beta" }.trimEnd('/')
        val url = "$base/models/${provider.model}:streamGenerateContent?alt=sse&key=${provider.apiKey}"

        val contents = JSONArray()
        for (m in messages) {
            val role = m.optString("role")
            val text = db.extractMessageText(m.opt("content"))
            val gemRole = if (role == "assistant") "model" else "user"
            val parts = JSONArray()
            if (text.isNotBlank()) parts.put(JSONObject().put("text", text))
            if (role == "assistant") {
                val tcs = m.optJSONArray("toolCalls")
                if (tcs != null) {
                    for (i in 0 until tcs.length()) {
                        val fn = tcs.optJSONObject(i)?.optJSONObject("function") ?: continue
                        parts.put(
                            JSONObject().put(
                                "functionCall",
                                JSONObject()
                                    .put("name", fn.optString("name"))
                                    .put("args", ToolJsonRepair.repairArgumentsJson(fn.optString("arguments"))),
                            )
                        )
                    }
                }
            }
            if (parts.length() > 0) contents.put(JSONObject().put("role", gemRole).put("parts", parts))
        }

        val body = JSONObject().put("contents", contents)
        if (systemPrompt.isNotBlank()) {
            body.put("systemInstruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
        }
        if (tools.length() > 0) {
            val decls = JSONArray()
            for (i in 0 until tools.length()) {
                val fn = tools.optJSONObject(i)?.optJSONObject("function") ?: continue
                decls.put(
                    JSONObject()
                        .put("name", fn.optString("name"))
                        .put("description", fn.optString("description"))
                        .put("parameters", fn.optJSONObject("parameters") ?: JSONObject().put("type", "object"))
                )
            }
            body.put("tools", JSONArray().put(JSONObject().put("functionDeclarations", decls)))
        }

        val req = Request.Builder().url(url).post(body.toString().toRequestBody(JSON_MEDIA)).build()
        val textBuf = StringBuilder()
        val parsedTools = mutableListOf<StreamToolCall>()

        httpClient.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                val errBody = resp.body?.string().orEmpty()
                val headerMap = resp.headers.names().associateWith { resp.header(it).orEmpty() }
                throw ProviderHttpException(resp.code, errBody, headerMap)
            }
            val src = resp.body?.source() ?: throw IOException("Empty stream")
            while (!src.exhausted() && coroutineContext.isActive) {
                val line = src.readUtf8Line() ?: break
                if (!line.startsWith("data:")) continue
                val data = line.removePrefix("data:").trim()
                if (data.isEmpty()) continue
                val ev = try { JSONObject(data) } catch (_: Throwable) { continue }
                val cand = ev.optJSONArray("candidates")?.optJSONObject(0) ?: continue
                val parts = cand.optJSONObject("content")?.optJSONArray("parts") ?: continue
                for (i in 0 until parts.length()) {
                    val part = parts.optJSONObject(i) ?: continue
                    if (part.has("text")) {
                        val t = part.optString("text")
                        textBuf.append(t)
                        callbacks.onTextDelta(t)
                    }
                    part.optJSONObject("functionCall")?.let { fc ->
                        parsedTools.add(
                            StreamToolCall(
                                id = OpenDuetDatabase.newId("call"),
                                name = fc.optString("name"),
                                argumentsJson = fc.optJSONObject("args")?.toString() ?: "{}",
                            )
                        )
                    }
                }
            }
        }
        return TurnResponse(textBuf.toString(), "", parsedTools, "stop", provider.label, provider.model)
    }

    class ProviderHttpException(
        val statusCode: Int,
        val body: String,
        val headers: Map<String, String>,
    ) : RuntimeException("HTTP $statusCode: ${body.take(200)}")
}
