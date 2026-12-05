package com.openduet.app.engine

import org.json.JSONObject
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random

/**
 * OpenCode-style LLM error classification + retry/backoff policy (inspired by
 * `anomalyco/opencode` `model-retry.ts` & `session/runner/retry.ts` + OpenMinis `LLMError.kt`).
 *
 * Separates transient rate-limits / server overloads, network unreachable errors, and fatal/auth
 * errors that should fail over immediately to a backup endpoint.
 */
object LlmRetryPolicy {
    private const val INITIAL_DELAY_MS = 2_000L
    private const val BACKOFF_FACTOR = 2.0
    private const val MAX_BACKOFF_MS = 30_000L
    private const val MAX_RETRY_AFTER_MS = 60_000L
    private const val INITIAL_UNREACHABLE_MS = 1_500L

    sealed class ErrorKind {
        data class RateLimit(val message: String, val retryAfterMs: Long? = null) : ErrorKind()
        data class TransientServer(val statusCode: Int, val message: String, val retryAfterMs: Long? = null) : ErrorKind()
        data class NetworkUnreachable(val message: String) : ErrorKind()
        data class FailoverCandidate(val statusCode: Int, val message: String) : ErrorKind()
        data class NonRetryable(val message: String) : ErrorKind()
    }

    fun classifyHttp(statusCode: Int, body: String, headers: Map<String, String>): ErrorKind {
        val parsedMsg = extractErrorMessage(body)
        val retryAfter = parseRetryAfterMs(headers, body)
        val lower = "$parsedMsg $body".lowercase()

        return when {
            statusCode == 429 || lower.contains("rate_limit") || lower.contains("too many requests") || lower.contains("quota") -> {
                ErrorKind.RateLimit(parsedMsg.ifBlank { "Rate limit exceeded (429)" }, retryAfter)
            }
            statusCode in listOf(408, 425, 500, 502, 503, 504, 520, 522, 524, 529) ||
                lower.contains("upstream_busy") || lower.contains("overloaded") -> {
                ErrorKind.TransientServer(statusCode, parsedMsg.ifBlank { "Upstream busy (HTTP $statusCode)" }, retryAfter)
            }
            statusCode in listOf(401, 403, 404, 422) -> {
                ErrorKind.FailoverCandidate(statusCode, parsedMsg.ifBlank { "HTTP $statusCode" })
            }
            else -> ErrorKind.NonRetryable(parsedMsg.ifBlank { "HTTP $statusCode" })
        }
    }

    fun classifyException(t: Throwable): ErrorKind {
        val msg = t.message ?: t.javaClass.simpleName
        return when (t) {
            is UnknownHostException,
            is ConnectException,
            is SocketTimeoutException,
            is InterruptedIOException,
            -> ErrorKind.NetworkUnreachable(msg)
            else -> if (msg.contains("timeout", ignoreCase = true) ||
                msg.contains("connection reset", ignoreCase = true) ||
                msg.contains("broken pipe", ignoreCase = true) ||
                msg.contains("eof", ignoreCase = true)
            ) {
                ErrorKind.NetworkUnreachable(msg)
            } else {
                ErrorKind.NonRetryable(msg)
            }
        }
    }

    fun parseRetryAfterMs(headers: Map<String, String>, body: String): Long? {
        val lowerHeaders = headers.entries.associate { it.key.lowercase() to it.value }
        lowerHeaders["retry-after-ms"]?.trim()?.toDoubleOrNull()?.let { ms ->
            if (ms > 0) return min(ms.toLong(), MAX_RETRY_AFTER_MS)
        }
        lowerHeaders["retry-after"]?.trim()?.let { raw ->
            raw.toDoubleOrNull()?.let { sec ->
                if (sec > 0) return min((sec * 1000.0).toLong(), MAX_RETRY_AFTER_MS)
            }
            try {
                val parsed = ZonedDateTime.parse(raw, DateTimeFormatter.RFC_1123_DATE_TIME)
                val diff = parsed.toInstant().toEpochMilli() - System.currentTimeMillis()
                if (diff > 0) return min(diff, MAX_RETRY_AFTER_MS)
            } catch (_: Throwable) {}
        }
        Regex("\"retry_after\"\\s*:\\s*(\\d+(?:\\.\\d+)?)").find(body)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.let {
            if (it > 0) return min((it * 1000.0).toLong(), MAX_RETRY_AFTER_MS)
        }
        return null
    }

    /** Compute delay in ms following OpenCode jittered exponential backoff or Retry-After header. */
    fun computeDelayMs(attempt: Int, kind: ErrorKind): Long {
        val explicit = when (kind) {
            is ErrorKind.RateLimit -> kind.retryAfterMs
            is ErrorKind.TransientServer -> kind.retryAfterMs
            else -> null
        }
        if (explicit != null && explicit > 0) return explicit.coerceIn(500L, MAX_RETRY_AFTER_MS)

        val base = when (kind) {
            is ErrorKind.NetworkUnreachable -> (INITIAL_UNREACHABLE_MS * BACKOFF_FACTOR.pow(attempt)).toLong()
            else -> (INITIAL_DELAY_MS * BACKOFF_FACTOR.pow(attempt)).toLong()
        }.coerceAtMost(MAX_BACKOFF_MS)

        // +/- 20% jitter to avoid synchronized retry thundering herds
        val jitterFactor = 0.8 + Random.nextDouble() * 0.4
        return (base * jitterFactor).toLong().coerceAtLeast(400L)
    }

    fun maxAttemptsFor(kind: ErrorKind, configuredMaxRetries: Int): Int = when (kind) {
        is ErrorKind.NetworkUnreachable -> min(configuredMaxRetries, 3)
        is ErrorKind.RateLimit, is ErrorKind.TransientServer -> configuredMaxRetries.coerceIn(1, 8)
        else -> 0
    }

    fun shouldFailover(kind: ErrorKind): Boolean = when (kind) {
        is ErrorKind.RateLimit,
        is ErrorKind.TransientServer,
        is ErrorKind.NetworkUnreachable,
        is ErrorKind.FailoverCandidate,
        -> true
        is ErrorKind.NonRetryable -> false
    }

    private fun extractErrorMessage(body: String): String {
        val trimmed = body.trim()
        if (trimmed.isEmpty()) return ""
        return try {
            val json = JSONObject(trimmed)
            val errObj = json.optJSONObject("error")
            errObj?.optString("message")?.ifBlank { null }
                ?: json.optString("message").ifBlank { null }
                ?: json.optString("error").ifBlank { null }
                ?: trimmed.take(300)
        } catch (_: Throwable) {
            trimmed.take(300)
        }
    }
}

/**
 * Ported & streamlined from OpenMinis `ToolJsonRepair.kt`:
 * Repairs malformed LLM tool-call argument strings (markdown fences, trailing commas, unclosed braces)
 * so strict JSON parsing never drops valid tool invocations.
 */
object ToolJsonRepair {
    fun repairArgumentsJson(raw: String?): JSONObject {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty() || text == "null") return JSONObject()

        tryParseObject(text)?.let { return it }

        // Strip markdown ```json ... ``` wrapper
        var s = text
        if (s.startsWith("```")) {
            s = s.replace(Regex("^```(?:json)?\\s*"), "")
                .replace(Regex("\\s*```$"), "")
                .trim()
        }
        tryParseObject(s)?.let { return it }

        // Remove trailing commas before } or ]
        s = s.replace(Regex(",\\s*([}\\]])"), "$1")
        tryParseObject(s)?.let { return it }

        // Close unclosed quotes / braces / brackets deterministically
        val balanced = closeOpenJsonStructures(s)
        tryParseObject(balanced)?.let { return it }

        // Fallback: preserve raw text if nothing parses as JSON object
        return JSONObject().put("_raw", text)
    }

    private fun closeOpenJsonStructures(input: String): String {
        val stack = ArrayDeque<Char>()
        var inString = false
        var escaped = false
        for (ch in input) {
            if (escaped) {
                escaped = false
                continue
            }
            if (ch == '\\' && inString) {
                escaped = true
                continue
            }
            if (ch == '"') {
                inString = !inString
                continue
            }
            if (inString) continue
            when (ch) {
                '{' -> stack.addLast('}')
                '[' -> stack.addLast(']')
                '}', ']' -> if (stack.isNotEmpty() && stack.last() == ch) stack.removeLast()
            }
        }
        val sb = StringBuilder(input.trimEnd())
        if (inString) sb.append('"')
        while (stack.isNotEmpty()) sb.append(stack.removeLast())
        return sb.toString()
    }

    private fun tryParseObject(s: String): JSONObject? = try {
        JSONObject(s)
    } catch (_: Throwable) {
        null
    }
}
