package com.hermes.android.core.compression

import com.hermes.android.core.model.Message
import com.hermes.android.core.model.MessageRole
import com.hermes.android.core.provider.LlmRouter
import com.hermes.android.core.scope.HermesConfig
import kotlin.math.max

/**
 * Deterministic token estimator (`agent/model_metadata.py` char/token heuristic).
 */
object TokenEstimator {
    fun estimateTextTokens(text: String?): Int {
        if (text.isNullOrEmpty()) return 0
        return max(1, (text.length + 3) / 4)
    }

    fun estimateMessageTokens(msg: Message): Int {
        var total = 6 + estimateTextTokens(msg.content) + estimateTextTokens(msg.reasoning)
        for (tc in msg.toolCalls) {
            total += 8 + estimateTextTokens(tc.name) + estimateTextTokens(tc.argumentsJson)
        }
        return total
    }

    fun estimateConversationTokens(systemPrompt: String, messages: List<Message>, toolSchemaCharCount: Int = 0): Int =
        estimateTextTokens(systemPrompt) +
            max(0, toolSchemaCharCount / 4) +
            messages.sumOf { estimateMessageTokens(it) }
}

/**
 * Port of Hermes's micro-compaction + `ContextCompressor` (`agent/context_compressor.py`,
 * `trajectory_compressor.py`):
 * 1. Prunes oversized old tool outputs first (no LLM call required).
 * 2. Preserves head anchor (first user turn if available) + last `protectLastN` messages without
 *    splitting `assistant(tool_calls)` from their paired `tool` results.
 * 3. Summarizes middle turns via `LlmRouter.runAuxiliaryTask`, falling back cleanly to a
 *    deterministic extractive summary if offline / aux fails.
 */
class ContextCompressor(
    private val router: LlmRouter,
    private val apiKeyResolver: (String) -> String,
) {
    data class CompressionResult(
        val compactedMessages: List<Message>,
        val beforeTokens: Int,
        val afterTokens: Int,
        val summarizedCount: Int,
        val usedExtractiveFallback: Boolean,
    )

    fun pruneOldToolResults(
        messages: List<Message>,
        protectLastN: Int,
        maxOldToolChars: Int = 1200,
    ): List<Message> {
        if (messages.size <= protectLastN) return messages
        val cutoff = messages.size - protectLastN
        return messages.mapIndexed { idx, msg ->
            if (idx < cutoff && msg.role == MessageRole.TOOL && msg.content.length > maxOldToolChars) {
                val head = msg.content.take(500)
                val tail = msg.content.takeLast(300)
                msg.copy(
                    content = "$head\n...[pruned ${msg.content.length - 800} chars during micro-compaction]...\n$tail"
                )
            } else {
                msg
            }
        }
    }

    fun shouldCompact(
        config: HermesConfig,
        systemPrompt: String,
        messages: List<Message>,
        toolSchemaChars: Int = 0,
    ): Boolean {
        if (messages.size <= config.protectLastN + 2) return false
        val est = TokenEstimator.estimateConversationTokens(systemPrompt, messages, toolSchemaChars)
        val threshold = (config.maxContextTokens * config.compressionThreshold).toInt()
        return est >= threshold
    }

    suspend fun compact(
        sessionId: String,
        config: HermesConfig,
        systemPrompt: String,
        messages: List<Message>,
    ): CompressionResult? {
        val nonSystem = messages.filter { it.role != MessageRole.SYSTEM }
        val beforeTokens = TokenEstimator.estimateConversationTokens(systemPrompt, nonSystem)
        if (nonSystem.size <= config.protectLastN + 2) return null

        val pruned = pruneOldToolResults(nonSystem, config.protectLastN)

        // Keep head anchor (first user prompt) if safe, and compute a tail boundary that NEVER splits
        // an assistant(tool_calls) message from its paired tool responses.
        val head = if (pruned.firstOrNull()?.role == MessageRole.USER) listOf(pruned.first()) else emptyList()
        val middleStart = head.size

        var tailStart = max(middleStart + 1, pruned.size - config.protectLastN)
        // Prefer starting the tail at a clean USER boundary if one exists inside the tail window.
        var userBoundary = tailStart
        while (userBoundary > middleStart + 1 && pruned[userBoundary].role != MessageRole.USER) {
            userBoundary--
        }
        if (userBoundary > middleStart + 1 && pruned[userBoundary].role == MessageRole.USER) {
            tailStart = userBoundary
        } else {
            // Long multi-step tool turns have no intermediate USER message: rewind over TOOL rows so
            // their owning ASSISTANT(tool_calls) stays paired in the tail rather than leaving orphan TOOLs.
            while (tailStart > middleStart + 1 && pruned[tailStart].role == MessageRole.TOOL) {
                tailStart--
            }
        }
        // Final safety check: if tailStart still points at a TOOL row, rewind to its owning ASSISTANT.
        while (tailStart > middleStart && pruned[tailStart].role == MessageRole.TOOL) {
            tailStart--
        }
        if (tailStart <= middleStart) return null

        val middle = pruned.subList(middleStart, tailStart)
        val tail = pruned.subList(tailStart, pruned.size)

        val transcript = middle.joinToString("\n\n") { m ->
            val roleTag = m.role.name
            val tcSummary = if (m.toolCalls.isEmpty()) "" else " [tools: ${m.toolCalls.joinToString { it.name }}]"
            "[$roleTag$tcSummary]: ${m.content.take(1600)}"
        }.take(24_000)

        val auxPrompt = """
            Summarize these earlier conversation turns concisely so the assistant can continue seamlessly.
            Preserve: user goals, key decisions, exact file paths, tool outcomes, errors encountered, and pending next steps.
            Output a crisp structured Markdown summary under 600 words.

            CONVERSATION SLICE:
            $transcript
        """.trimIndent()

        val llmSummary = router.runAuxiliaryTask(
            config = config,
            apiKeyResolver = apiKeyResolver,
            systemPrompt = "You are a precise context compaction summarizer. Never invent facts.",
            userPrompt = auxPrompt,
        )

        val usedFallback = llmSummary == null
        val summaryText = llmSummary ?: buildDeterministicExtractiveSummary(middle)

        val summaryMessage = Message(
            sessionId = sessionId,
            role = MessageRole.ASSISTANT,
            content = "## Context Compaction Summary (${middle.size} earlier messages compressed)\n\n$summaryText",
            isCompactionSummary = true,
            tokenEstimate = TokenEstimator.estimateTextTokens(summaryText),
        )

        val compacted = buildList {
            addAll(head)
            add(summaryMessage)
            // Enforce strict alternation: if tail starts with ASSISTANT after ASSISTANT summary, insert bridge
            if (tail.firstOrNull()?.role == MessageRole.ASSISTANT) {
                add(
                    Message(
                        sessionId = sessionId,
                        role = MessageRole.USER,
                        content = "[Continue based on the compaction summary above.]",
                    )
                )
            }
            addAll(tail)
        }

        val afterTokens = TokenEstimator.estimateConversationTokens(systemPrompt, compacted)
        return CompressionResult(
            compactedMessages = compacted,
            beforeTokens = beforeTokens,
            afterTokens = afterTokens,
            summarizedCount = middle.size,
            usedExtractiveFallback = usedFallback,
        )
    }

    private fun buildDeterministicExtractiveSummary(middle: List<Message>): String = buildString {
        appendLine("- Compressed ${middle.size} turns (offline extractive fallback):")
        for (m in middle.take(12)) {
            val preview = m.content.replace('\n', ' ').trim().take(160)
            if (preview.isNotEmpty()) {
                appendLine("  - **${m.role.name}**: $preview")
            }
        }
        if (middle.size > 12) {
            val tailPreview = middle.last().content.replace('\n', ' ').trim().take(180)
            appendLine("  - *(... ${middle.size - 12} more messages; last: $tailPreview)*")
        }
    }
}
