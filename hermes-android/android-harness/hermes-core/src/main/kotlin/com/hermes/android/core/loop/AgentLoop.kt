package com.hermes.android.core.loop

import com.hermes.android.core.approval.ApprovalGate
import com.hermes.android.core.approval.ThreatPatterns
import com.hermes.android.core.compression.ContextCompressor
import com.hermes.android.core.compression.TokenEstimator
import com.hermes.android.core.model.ClarifyRequest
import com.hermes.android.core.model.ClarifyResponse
import com.hermes.android.core.model.Message
import com.hermes.android.core.model.MessageRole
import com.hermes.android.core.model.SessionRecord
import com.hermes.android.core.model.TokenUsage
import com.hermes.android.core.model.ToolCall
import com.hermes.android.core.model.ToolResult
import com.hermes.android.core.model.TurnEvent
import com.hermes.android.core.persistence.CronJobStore
import com.hermes.android.core.persistence.SessionStore
import com.hermes.android.core.plugin.HookBus
import com.hermes.android.core.prompt.PromptBuilder
import com.hermes.android.core.provider.LlmException
import com.hermes.android.core.provider.LlmRouter
import com.hermes.android.core.scope.HermesConfig
import com.hermes.android.core.scope.HermesConstants
import com.hermes.android.core.scope.ProfileScope
import com.hermes.android.core.skills.SkillManager
import com.hermes.android.core.tools.ArgCoercionAndValidation
import com.hermes.android.core.tools.BrowserBackend
import com.hermes.android.core.tools.CheckpointManager
import com.hermes.android.core.tools.DispatchSegment
import com.hermes.android.core.tools.JvmShellTerminalBackend
import com.hermes.android.core.tools.NoOpBrowserBackend
import com.hermes.android.core.tools.TerminalBackend
import com.hermes.android.core.tools.ToolBatchPlanner
import com.hermes.android.core.tools.ToolExecutionContext
import com.hermes.android.core.tools.ToolRegistry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.atomic.AtomicInteger

/**
 * Common names models reach for instead of the canonical tool ids advertised in the schema.
 * Resolving them keeps turns productive instead of burning a round trip on "Unknown tool".
 */
private val TOOL_ALIASES: Map<String, String> = mapOf(
    "read" to "file_read",
    "cat" to "file_read",
    "open" to "file_read",
    "view" to "file_read",
    "read_file" to "file_read",
    "write" to "file_write",
    "create" to "file_write",
    "save" to "file_write",
    "write_file" to "file_write",
    "edit" to "file_patch",
    "patch" to "file_patch",
    "replace" to "file_patch",
    "ls" to "file_list",
    "list" to "file_list",
    "dir" to "file_list",
    "grep" to "file_search",
    "search" to "file_search",
    "find" to "file_search",
    "bash" to "terminal",
    "shell" to "terminal",
    "sh" to "terminal",
    "exec" to "terminal",
    "run" to "terminal",
    "rm" to "file_delete",
    "delete" to "file_delete",
    "ask_user" to "clarify",
    "ask" to "clarify",
    "sign_in" to "browser_sign_in",
    "start_task" to "start_background_task",
    "make_page" to "make_artifact",
    "message_dot" to "message_profile",
)

class IterationBudget(val maxTotal: Int) {
    private val usedCount = AtomicInteger(0)
    val used: Int get() = usedCount.get()
    val remaining: Int get() = (maxTotal - usedCount.get()).coerceAtLeast(0)
    fun consume(): Boolean {
        while (true) {
            val cur = usedCount.get()
            if (cur >= maxTotal) return false
            if (usedCount.compareAndSet(cur, cur + 1)) return true
        }
    }
}

sealed interface GuardrailOutcome {
    data object Ok : GuardrailOutcome
    data class Warn(val toolName: String, val count: Int, val note: String) : GuardrailOutcome
    data class Halt(val toolName: String, val count: Int, val reason: String) : GuardrailOutcome
}

/**
 * Port of `agent/tool_guardrails.py` + `hermes_state_loop_guard.py`:
 * Detects repeated identical tool calls (same name + canonicalized args) and oscillating
 * 2-call cycles, warning first and cleanly halting infinite loops at threshold.
 */
class LoopGuard(
    private val warnThreshold: Int = 3,
    private val haltThreshold: Int = 5,
) {
    private val historySignatures = mutableListOf<String>()
    private val streakByKey = mutableMapOf<String, Int>()
    private val lastResultByKey = mutableMapOf<String, String>()

    private fun canonicalArgs(argsJson: String): String = runCatching {
        val el = Json.parseToJsonElement(argsJson)
        if (el is JsonObject) {
            el.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
        } else el.toString()
    }.getOrElse { argsJson.trim() }

    private fun signature(call: ToolCall): String {
        val canonical = TOOL_ALIASES[call.name.lowercase()] ?: ThreatPatterns.canonicalToolName(call.name)
        return "$canonical|${canonicalArgs(call.argumentsJson)}"
    }

    fun observe(call: ToolCall, resultOutput: String, failed: Boolean, isMutating: Boolean = false): Pair<GuardrailOutcome, String?> {
        val sig = signature(call)
        val prevSig = historySignatures.lastOrNull()
        historySignatures += sig

        // If a mutating tool ran on a different target/command, earlier read-only inspection streaks are
        // no longer "stuck without progress" (e.g. file_read -> file_patch -> file_read).
        if (isMutating && !failed && prevSig != null && prevSig != sig) {
            streakByKey.keys.removeIf { it != sig }
        }

        val resultDigest = MessageDigest.getInstance("SHA-256")
            .digest(resultOutput.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        val prevDigest = lastResultByKey.put(sig, resultDigest)

        val count = if (prevDigest != null && prevDigest != resultDigest && !failed) {
            // Output genuinely changed (e.g. re-reading a modified file or polling a status), reset streak
            1
        } else {
            (streakByKey[sig] ?: 0) + 1
        }
        streakByKey[sig] = count
        val stubbedOutput = if (prevDigest == resultDigest && count >= 2 && resultOutput.length > 260) {
            "[hermes-guardrail: identical result as earlier call to ${call.name}; omitted ${resultOutput.length} repeated chars to preserve context.]"
        } else null

        if (count >= haltThreshold) {
            return GuardrailOutcome.Halt(
                toolName = call.name,
                count = count,
                reason = "Called '${call.name}' $count times with identical arguments without progress."
            ) to stubbedOutput
        }

        // Detect 2-step ABAB oscillation across last 6 calls
        if (historySignatures.size >= 6) {
            val n = historySignatures.size
            if (historySignatures[n - 1] == historySignatures[n - 3] &&
                historySignatures[n - 3] == historySignatures[n - 5] &&
                historySignatures[n - 2] == historySignatures[n - 4] &&
                historySignatures[n - 4] == historySignatures[n - 6] &&
                historySignatures[n - 1] != historySignatures[n - 2]
            ) {
                return GuardrailOutcome.Halt(
                    toolName = call.name,
                    count = 3,
                    reason = "Detected oscillating tool-call cycle (${historySignatures[n - 2].substringBefore('|')} <-> ${call.name})."
                ) to stubbedOutput
            }
        }

        if (count >= warnThreshold) {
            val statusWord = if (failed) "failing" else "repeating"
            return GuardrailOutcome.Warn(
                toolName = call.name,
                count = count,
                note = "\n[Hermes LoopGuard notice: '${call.name}' has been $statusWord $count times with identical inputs. Change approach or summarize results.]"
            ) to stubbedOutput
        }
        return GuardrailOutcome.Ok to stubbedOutput
    }
}

/**
 * Port of `agent/message_sanitization.py` + `run_agent.py` role/tool-call invariants:
 * - Deduplicates identical `(name, canonical_args)` tool calls in a single assistant turn
 * - Deterministic `_d<n>` suffixing for colliding tool call IDs (never random UUIDs -> prompt-cache safe)
 * - Strips orphaned `tool` messages and thinking-only assistant turns
 */
object MessageSanitizer {
    fun deduplicateToolCalls(calls: List<ToolCall>): List<ToolCall> {
        if (calls.size <= 1) return calls
        val seen = hashSetOf<String>()
        val out = mutableListOf<ToolCall>()
        for (tc in calls) {
            val canonical = runCatching {
                val el = Json.parseToJsonElement(tc.argumentsJson)
                if (el is JsonObject) el.entries.sortedBy { it.key }.joinToString(",") { "${it.key}:${it.value}" }
                else el.toString()
            }.getOrElse { tc.argumentsJson.trim() }
            val key = "${tc.name}::$canonical"
            if (seen.add(key)) out += tc
        }
        return out
    }

    fun uniquifyToolCallIds(calls: List<ToolCall>): List<ToolCall> {
        val counts = mutableMapOf<String, Int>()
        return calls.mapIndexed { idx, tc ->
            val base = tc.id.ifBlank { "call_${tc.name}_$idx" }
            val c = (counts[base] ?: 0) + 1
            counts[base] = c
            if (c == 1) tc.copy(id = base) else tc.copy(id = "${base}_d$c")
        }
    }

    fun sanitizeForApi(messages: List<Message>): List<Message> {
        // Providers reject unpaired tool results ("tool_call_id not found") and assistant tool_calls
        // that never received a result. Both happen routinely after compaction, cancellation, or
        // process death mid-batch, so normalize the transcript before every request.
        val answeredIds = messages.asSequence()
            .filter { it.role == MessageRole.TOOL }
            .mapNotNull { it.toolCallId }
            .toHashSet()

        val normalized = mutableListOf<Message>()
        var pendingToolIds: Set<String> = emptySet()

        for (m in messages) {
            when (m.role) {
                MessageRole.SYSTEM -> Unit
                MessageRole.USER -> {
                    pendingToolIds = emptySet()
                    normalized += m
                }
                MessageRole.ASSISTANT -> {
                    val keptCalls = m.toolCalls.filter { it.id in answeredIds }
                    if (m.content.isBlank() && keptCalls.isEmpty()) {
                        pendingToolIds = emptySet()
                        continue
                    }
                    normalized += if (keptCalls.size == m.toolCalls.size) m else m.copy(toolCalls = keptCalls)
                    pendingToolIds = keptCalls.map { it.id }.toSet()
                }
                MessageRole.TOOL -> {
                    val callId = m.toolCallId
                    if (callId == null || callId !in pendingToolIds) {
                        continue // orphaned tool result with no matching assistant tool_call
                    }
                    pendingToolIds = pendingToolIds - callId
                    normalized += m
                }
            }
        }

        // Merge accidental consecutive USER messages so every provider sees valid alternation.
        val merged = mutableListOf<Message>()
        for (m in normalized) {
            val prev = merged.lastOrNull()
            if (prev != null && prev.role == MessageRole.USER && m.role == MessageRole.USER) {
                val joined = listOf(prev.content, m.content).filter { it.isNotBlank() }.joinToString("\n\n")
                merged[merged.lastIndex] = prev.copy(
                    content = joined,
                    attachments = prev.attachments + m.attachments,
                )
            } else {
                merged += m
            }
        }
        return merged
    }
}

data class ConversationResult(
    val sessionId: String,
    val finalResponse: String,
    val messages: List<Message>,
    val usage: TokenUsage,
    val iterationsUsed: Int,
    val interrupted: Boolean = false,
)

/**
 * Port of `run_agent.py` (`AIAgent`) + `agent/conversation_loop.py` + `agent/turn_*.py`:
 * Full synchronous-style coroutine ReAct harness running 100% locally on Android/JVM.
 */
class AIAgent(
    val scope: ProfileScope,
    var config: HermesConfig,
    private val apiKeyResolver: (providerId: String) -> String,
    private val sessionStore: SessionStore,
    private val cronJobStore: CronJobStore,
    private val toolRegistry: ToolRegistry,
    private val skillManager: SkillManager,
    private val approvalGate: ApprovalGate,
    private val hookBus: HookBus = HookBus(),
    private val llmRouter: LlmRouter = LlmRouter(),
    private val terminalBackend: TerminalBackend = JvmShellTerminalBackend(),
    private val browserBackend: BrowserBackend = NoOpBrowserBackend,
    private val delegateDepth: Int = 0,
    private val skipContextFiles: Boolean = false,
    private val skipMemory: Boolean = false,
    private val defaultSourceTag: String = "chat",
    private val defaultParentSessionId: String? = null,
    private val clarifyRequester: (suspend (ClarifyRequest) -> ClarifyResponse)? = null,
    private val siteCredentialLookup: ((site: String) -> Pair<String, String>?)? = null,
    private val crossProfileRunner: (suspend (targetProfile: String, message: String) -> String)? = null,
    private val backgroundTaskLauncher: ((title: String, instruction: String) -> String)? = null,
) {
    private val promptBuilder = PromptBuilder(scope, config, skillManager)
    private val checkpointManager = CheckpointManager(scope, sessionStore)
    private val compressor = ContextCompressor(llmRouter, apiKeyResolver)
    private val pendingSteers = mutableListOf<String>()
    private val activatedDeferredToolsets = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    /** One-shot side call (background review, titles): never touches the conversation or its cache. */
    suspend fun runAuxiliaryTask(systemPrompt: String, userPrompt: String): String? =
        llmRouter.runAuxiliaryTask(config, apiKeyResolver, systemPrompt, userPrompt)

    fun steer(instruction: String) {
        val clean = instruction.trim()
        if (clean.isNotEmpty()) {
            synchronized(pendingSteers) { pendingSteers += clean }
        }
    }

    fun getOrCreateSession(existingSessionId: String? = null, forceRebuildPrompt: Boolean = false): SessionRecord {
        if (existingSessionId != null) {
            val existing = sessionStore.getSession(existingSessionId)
            if (existing != null && !forceRebuildPrompt) {
                return existing
            }
            if (existing != null && forceRebuildPrompt) {
                val excluded = if (delegateDepth > 0) setOf("delegate_task", "cron_manage") else emptySet()
                val schemaHash = toolRegistry.computeSchemaHash(config.enabledToolsets, excluded)
                val snap = promptBuilder.buildSnapshot(
                    sessionId = existing.id,
                    toolSchemaHash = schemaHash,
                    skipContextFiles = skipContextFiles,
                    skipMemory = skipMemory,
                )
                val updated = existing.copy(
                    systemPromptSnapshot = snap.systemPrompt,
                    systemPromptHash = snap.sha256PrefixHash,
                    skillsFingerprint = snap.skillsFingerprint,
                    lastSentSkillsFingerprint = snap.skillsFingerprint,
                    toolSchemaHash = snap.toolSchemaHash,
                    updatedAt = System.currentTimeMillis(),
                )
                sessionStore.updateSession(updated)
                return updated
            }
        }

        val sid = existingSessionId ?: UUID.randomUUID().toString()
        val excluded = if (delegateDepth > 0) setOf("delegate_task", "cron_manage") else emptySet()
        val schemaHash = toolRegistry.computeSchemaHash(config.enabledToolsets, excluded)
        val snap = promptBuilder.buildSnapshot(
            sessionId = sid,
            toolSchemaHash = schemaHash,
            skipContextFiles = skipContextFiles,
            skipMemory = skipMemory,
        )
        val rec = SessionRecord(
            id = sid,
            profileName = scope.profileName,
            model = config.model,
            providerId = config.providerId,
            systemPromptSnapshot = snap.systemPrompt,
            systemPromptHash = snap.sha256PrefixHash,
            skillsFingerprint = snap.skillsFingerprint,
            lastSentSkillsFingerprint = snap.skillsFingerprint,
            toolSchemaHash = snap.toolSchemaHash,
            parentSessionId = defaultParentSessionId,
            sourceTag = if (delegateDepth > 0 && defaultSourceTag == "chat") "subagent" else defaultSourceTag,
        )
        sessionStore.createSession(rec)
        return rec
    }

    suspend fun runConversation(
        userMessage: String,
        sessionId: String? = null,
        maxIterationsOverride: Int? = null,
        attachments: List<com.hermes.android.core.model.MediaAttachment> = emptyList(),
        appendUserMessage: Boolean = true,
        onEvent: suspend (TurnEvent) -> Unit = {},
    ): ConversationResult {
        var session = getOrCreateSession(sessionId)
        var lastSentSkillsFp = session.lastSentSkillsFingerprint.ifBlank { session.skillsFingerprint }
        val history = sessionStore.listMessages(session.id).toMutableList()

        if (appendUserMessage) {
            // Derive clean title from first user prompt
            if (history.none { it.role == MessageRole.USER } && session.title == "New Conversation") {
                val derived = userMessage.trim().lineSequence().firstOrNull().orEmpty().take(52).ifBlank { "Conversation" }
                session = session.copy(title = derived)
                sessionStore.updateSession(session)
            }

            // Check mid-session skill deltas via one-shot user-channel note (never mutating frozen system prompt)
            val delta = promptBuilder.computeSkillsDeltaNote(session.skillsFingerprint, lastSentSkillsFp)
            val effectiveUserText = if (delta != null) {
                lastSentSkillsFp = delta.second
                "${delta.first}\n\n$userMessage"
            } else {
                userMessage
            }

            val userMsg = Message(
                sessionId = session.id,
                role = MessageRole.USER,
                content = effectiveUserText,
                attachments = attachments,
                tokenEstimate = TokenEstimator.estimateTextTokens(effectiveUserText),
            )
            history += userMsg
            sessionStore.appendMessage(userMsg)

            // Track durable per-session counters AND persist lastSentSkillsFingerprint so delta is strictly one-shot.
            session = session.copy(
                userTurnCount = session.userTurnCount + 1,
                lastSentSkillsFingerprint = lastSentSkillsFp,
                providerId = config.providerId,
                updatedAt = System.currentTimeMillis(),
            )
            sessionStore.updateSession(session)
        }

        val maxIter = maxIterationsOverride ?: if (delegateDepth > 0) HermesConstants.DEFAULT_SUBAGENT_MAX_ITERATIONS else config.maxIterations
        val budget = IterationBudget(maxIter.coerceAtLeast(1))
        val loopGuard = LoopGuard()
        val excludedTools = if (delegateDepth > 0) setOf("delegate_task", "cron_manage", "start_background_task") else emptySet()
        val eagerCoreSets = setOf("core", "files", "terminal", "web", "memory", "skills", "catalog")

        var totalUsage = TokenUsage()
        var finalReply = ""
        val partialTextBuf = StringBuilder()
        val partialReasoningBuf = StringBuilder()
        var interrupted = false
        var emptyRecoveryAttempted = false
        var budgetWarned = false
        var pendingUnansweredAssistant: Message? = null

        try {
            while (budget.consume()) {
                onEvent(TurnEvent.IterationStarted(budget.used))
                hookBus.emitBeforeModelCall(session.id, budget.used)

                // Dynamic toolset resolution supporting deferredToolLoading + mid-turn MCP / catalog activation
                val activeToolsets = if (config.deferredToolLoading) {
                    config.enabledToolsets.filter { it.lowercase() in eagerCoreSets || it.lowercase() in activatedDeferredToolsets }
                } else {
                    config.enabledToolsets
                }
                val toolSchemas = toolRegistry.buildSchemas(activeToolsets, excludedTools)
                val toolSchemaChars = toolSchemas.sumOf { it.name.length + it.description.length + it.parameters.toString().length }

                // Optional proactive micro-compaction of stale oversized tool results
                if (config.microCompactionEnabled && history.size > config.protectLastN) {
                    val microPruned = compressor.pruneOldToolResults(history, config.protectLastN)
                    if (microPruned != history) {
                        history.clear()
                        history.addAll(microPruned)
                        sessionStore.replaceSessionMessages(session.id, history)
                    }
                }

                // 80% iteration-budget wrap-up nudge (Hermes `turn_iteration_prep.py`)
                if (!budgetWarned && maxIter >= 8 && budget.remaining <= (maxIter / 5).coerceAtLeast(1) &&
                    history.lastOrNull()?.role == MessageRole.TOOL
                ) {
                    budgetWarned = true
                    history += Message(
                        sessionId = session.id,
                        role = MessageRole.USER,
                        content = "[System budget notice: ${budget.remaining} tool iterations remaining in this turn. Wrap up verification and synthesize your response soon.]",
                    )
                }

                // Preflight Context Compression if conversation approaches context budget
                if (compressor.shouldCompact(config, session.systemPromptSnapshot, history, toolSchemaChars)) {
                    val comp = compressor.compact(session.id, config, session.systemPromptSnapshot, history)
                    if (comp != null) {
                        history.clear()
                        history.addAll(comp.compactedMessages)
                        sessionStore.replaceSessionMessages(session.id, history)
                        session = session.copy(
                            compactionCount = session.compactionCount + 1,
                            updatedAt = System.currentTimeMillis(),
                        )
                        sessionStore.updateSession(session)
                        onEvent(
                            TurnEvent.CompressionOccurred(
                                beforeTokens = comp.beforeTokens,
                                afterTokens = comp.afterTokens,
                                summarizedCount = comp.summarizedCount,
                                usedExtractiveFallback = comp.usedExtractiveFallback,
                            )
                        )
                    }
                }

                partialTextBuf.setLength(0)
                partialReasoningBuf.setLength(0)

                val apiMessages = MessageSanitizer.sanitizeForApi(history)
                val (resp, usedModelName) = try {
                    llmRouter.completeWithFallback(
                        config = config,
                        apiKeyResolver = apiKeyResolver,
                        systemPrompt = session.systemPromptSnapshot,
                        messages = apiMessages,
                        tools = toolSchemas,
                        onEvent = { ev ->
                            when (ev) {
                                is TurnEvent.TextDelta -> partialTextBuf.append(ev.delta)
                                is TurnEvent.ReasoningDelta -> partialReasoningBuf.append(ev.delta)
                                else -> {}
                            }
                            onEvent(ev)
                        }
                    )
                } catch (e: LlmException) {
                    if (e.isContextOverflow) {
                        val emergency = compressor.compact(session.id, config, session.systemPromptSnapshot, history)
                        if (emergency != null) {
                            history.clear()
                            history.addAll(emergency.compactedMessages)
                            sessionStore.replaceSessionMessages(session.id, history)
                            session = session.copy(compactionCount = session.compactionCount + 1)
                            sessionStore.updateSession(session)
                            onEvent(
                                TurnEvent.CompressionOccurred(
                                    emergency.beforeTokens, emergency.afterTokens,
                                    emergency.summarizedCount, emergency.usedExtractiveFallback
                                )
                            )
                            continue
                        }
                    }
                    throw e
                }

                // Recover gracefully from thinking-only or length-truncated empty text replies (`turn_empty_response.py`)
                if (resp.content.isBlank() && resp.toolCalls.isEmpty()) {
                    if (!resp.reasoning.isNullOrBlank() && !emptyRecoveryAttempted && budget.remaining > 0) {
                        emptyRecoveryAttempted = true
                        history += Message(
                            sessionId = session.id,
                            role = MessageRole.USER,
                            content = "[System notice: Your previous turn produced internal reasoning without a visible answer or tool call. Provide your concise final response now.]",
                        )
                        continue
                    }
                    throw LlmException(
                        "The provider returned an empty reply (finish_reason=${resp.finishReason}, " +
                            "${resp.usage.inputTokens} in / ${resp.usage.outputTokens} out). " +
                            "Try a different model — some free endpoints return no text for tool-enabled requests.",
                        retryable = false,
                    )
                }

                totalUsage += resp.usage
                session = session.copy(
                    model = usedModelName.substringAfter('/'),
                    totalInputTokens = session.totalInputTokens + resp.usage.inputTokens,
                    totalOutputTokens = session.totalOutputTokens + resp.usage.outputTokens,
                    cacheReadTokens = session.cacheReadTokens + resp.usage.cacheReadTokens,
                    cacheWriteTokens = session.cacheWriteTokens + resp.usage.cacheWriteTokens,
                    updatedAt = System.currentTimeMillis(),
                )
                sessionStore.updateSession(session)

                val cleanCalls = MessageSanitizer.uniquifyToolCallIds(
                    MessageSanitizer.deduplicateToolCalls(resp.toolCalls)
                )

                val assistantMsg = Message(
                    sessionId = session.id,
                    role = MessageRole.ASSISTANT,
                    content = resp.content,
                    reasoning = resp.reasoning,
                    reasoningSignature = resp.reasoningSignature,
                    toolCalls = cleanCalls,
                    tokenEstimate = TokenEstimator.estimateTextTokens(resp.content),
                )
                history += assistantMsg
                sessionStore.appendMessage(assistantMsg)
                // Clear streaming buffers immediately once assistantMsg is persisted so cancelling during
                // subsequent tool execution NEVER creates a duplicate partial assistant message!
                partialTextBuf.setLength(0)
                partialReasoningBuf.setLength(0)

                if (cleanCalls.isEmpty()) {
                    finalReply = resp.content
                    break
                }

                pendingUnansweredAssistant = assistantMsg

                // Execute tool calls in planned parallel/sequential segments preserving emission order
                val toolExecCtx = buildToolContext(session.id, onEvent)
                val segments = ToolBatchPlanner.plan(cleanCalls, toolRegistry)
                val resultsById = linkedMapOf<String, Pair<ToolResult, String>>() // id -> (result, effectiveContent)
                var guardHaltReason: String? = null

                for (seg in segments) {
                    when (seg) {
                        is DispatchSegment.Parallel -> {
                            val batchResults = coroutineScope {
                                seg.calls.map { tc ->
                                    async { executeSingleToolCall(tc, toolExecCtx, onEvent) }
                                }.awaitAll()
                            }
                            for ((tc, res) in seg.calls.zip(batchResults)) {
                                val def = resolveToolDef(tc.name)
                                val (guardOutcome, stub) = loopGuard.observe(tc, res.output, res.isError, isMutating = def?.isReadOnly == false)
                                val finalOut = applyGuardOutcome(tc, res, guardOutcome, stub, onEvent)
                                resultsById[tc.id] = res to finalOut
                                if (guardOutcome is GuardrailOutcome.Halt && guardHaltReason == null) {
                                    guardHaltReason = guardOutcome.reason
                                }
                            }
                        }
                        is DispatchSegment.Sequential -> {
                            for (tc in seg.calls) {
                                val res = executeSingleToolCall(tc, toolExecCtx, onEvent)
                                val def = resolveToolDef(tc.name)
                                val (guardOutcome, stub) = loopGuard.observe(tc, res.output, res.isError, isMutating = def?.isReadOnly == false)
                                val finalOut = applyGuardOutcome(tc, res, guardOutcome, stub, onEvent)
                                resultsById[tc.id] = res to finalOut
                                if (guardOutcome is GuardrailOutcome.Halt && guardHaltReason == null) {
                                    guardHaltReason = guardOutcome.reason
                                }
                            }
                        }
                    }
                }

                // Append tool messages strictly in assistant emission order
                for (tc in cleanCalls) {
                    val (_, effectiveOut) = resultsById[tc.id] ?: continue
                    val toolMsg = Message(
                        sessionId = session.id,
                        role = MessageRole.TOOL,
                        content = effectiveOut,
                        toolCallId = tc.id,
                        toolName = tc.name,
                        tokenEstimate = TokenEstimator.estimateTextTokens(effectiveOut),
                    )
                    history += toolMsg
                    sessionStore.appendMessage(toolMsg)
                }
                pendingUnansweredAssistant = null

                // Deliver any queued /steer message as a legal standalone USER message after tool results
                val steerText = synchronized(pendingSteers) {
                    if (pendingSteers.isEmpty()) null else {
                        val joined = pendingSteers.joinToString("\n")
                        pendingSteers.clear()
                        joined
                    }
                }
                if (steerText != null) {
                    val steerMsg = Message(
                        sessionId = session.id,
                        role = MessageRole.USER,
                        content = "[User steering mid-turn]: $steerText",
                        tokenEstimate = TokenEstimator.estimateTextTokens(steerText),
                    )
                    history += steerMsg
                    sessionStore.appendMessage(steerMsg)
                    onEvent(TurnEvent.SteerDelivered(steerText))
                }

                if (guardHaltReason != null) {
                    finalReply = "Stopped retrying automatically because the loop guard intervened: $guardHaltReason\n\n" +
                        "The last tool output is shown above. Reply to continue with adjusted instructions."
                    val haltMsg = Message(
                        sessionId = session.id,
                        role = MessageRole.ASSISTANT,
                        content = finalReply,
                        tokenEstimate = TokenEstimator.estimateTextTokens(finalReply),
                    )
                    history += haltMsg
                    sessionStore.appendMessage(haltMsg)
                    break
                }

                if (budget.remaining == 0) {
                    finalReply = "Reached the iteration budget ($maxIter steps) for this turn. Summary of progress is persisted above; send 'continue' to proceed."
                    val capMsg = Message(
                        sessionId = session.id,
                        role = MessageRole.ASSISTANT,
                        content = finalReply,
                    )
                    history += capMsg
                    sessionStore.appendMessage(capMsg)
                }
            }
        } catch (ce: CancellationException) {
            interrupted = true
            // Close any in-flight tool_calls cleanly so resumed sessions never contain dangling tool_calls
            pendingUnansweredAssistant?.let { pendingAsst ->
                val answered = history.filter { it.role == MessageRole.TOOL }.mapNotNull { it.toolCallId }.toSet()
                for (tc in pendingAsst.toolCalls) {
                    if (tc.id !in answered) {
                        val cancelledTool = Message(
                            sessionId = session.id,
                            role = MessageRole.TOOL,
                            content = """{"ok":false,"cancelled":true,"error":"Cancelled by user."}""",
                            toolCallId = tc.id,
                            toolName = tc.name,
                        )
                        history += cancelledTool
                        sessionStore.appendMessage(cancelledTool)
                    }
                }
            }
            val partial = partialTextBuf.toString().trim()
            if (partial.isNotEmpty()) {
                val partialMsg = Message(
                    sessionId = session.id,
                    role = MessageRole.ASSISTANT,
                    content = "$partial\n\n*[Interrupted by user]*",
                    reasoning = partialReasoningBuf.toString().takeIf { it.isNotBlank() },
                )
                history += partialMsg
                sessionStore.appendMessage(partialMsg)
                finalReply = partialMsg.content
            }
            onEvent(TurnEvent.TurnCompleted(session.id, finalReply, totalUsage, budget.used, interrupted = true))
            throw ce
        } catch (t: Throwable) {
            onEvent(TurnEvent.TurnError(t.message ?: t.javaClass.simpleName))
            throw t
        }

        hookBus.emitTurnCompleted(session.id, finalReply)
        onEvent(TurnEvent.TurnCompleted(session.id, finalReply, totalUsage, budget.used, interrupted = interrupted))
        return ConversationResult(
            sessionId = session.id,
            finalResponse = finalReply,
            messages = history.toList(),
            usage = totalUsage,
            iterationsUsed = budget.used,
            interrupted = interrupted,
        )
    }

    private suspend fun applyGuardOutcome(
        tc: ToolCall,
        res: ToolResult,
        outcome: GuardrailOutcome,
        stub: String?,
        onEvent: suspend (TurnEvent) -> Unit,
    ): String {
        var text = stub ?: res.output
        when (outcome) {
            is GuardrailOutcome.Warn -> {
                text += outcome.note
                onEvent(TurnEvent.LoopGuardTriggered(tc.name, outcome.count, halted = false, detail = outcome.note))
            }
            is GuardrailOutcome.Halt -> {
                onEvent(TurnEvent.LoopGuardTriggered(tc.name, outcome.count, halted = true, detail = outcome.reason))
            }
            GuardrailOutcome.Ok -> {}
        }
        return text
    }

    private fun resolveToolDef(rawName: String) =
        toolRegistry.get(rawName)
            ?: TOOL_ALIASES[rawName.lowercase()]?.let { toolRegistry.get(it) }
            ?: toolRegistry.get(ThreatPatterns.canonicalToolName(rawName))

    private suspend fun executeSingleToolCall(
        tc: ToolCall,
        ctx: ToolExecutionContext,
        onEvent: suspend (TurnEvent) -> Unit,
    ): ToolResult {
        val startedAt = System.currentTimeMillis()
        onEvent(TurnEvent.ToolStarted(tc.id, tc.name, tc.argumentsJson))

        val def = resolveToolDef(tc.name)
        if (def == null) {
            val res = ToolResult(tc.id, tc.name, """{"ok":false,"error":"Unknown tool '${tc.name}'"}""", isError = true)
            onEvent(TurnEvent.ToolCompleted(res))
            return res
        }

        val coerced = ArgCoercionAndValidation.coerceAndValidate(def.parameters, tc.argumentsJson)
        if (coerced.isFailure) {
            val res = ToolResult(
                tc.id,
                tc.name,
                """{"ok":false,"error":${Json.encodeToString(kotlinx.serialization.serializer<String>(), coerced.exceptionOrNull()?.message ?: "Invalid arguments")}}""",
                isError = true,
                durationMs = System.currentTimeMillis() - startedAt,
            )
            onEvent(TurnEvent.ToolCompleted(res))
            return res
        }

        val argsObj = coerced.getOrThrow()
        val argsSummary = when (def.name) {
            "terminal" -> (argsObj["command"] as? kotlinx.serialization.json.JsonPrimitive)?.content ?: tc.argumentsJson
            "request_approval" -> {
                val act = (argsObj["action"] as? kotlinx.serialization.json.JsonPrimitive)?.content.orEmpty()
                val det = (argsObj["details"] as? kotlinx.serialization.json.JsonPrimitive)?.content.orEmpty()
                "$act — $det".trim(' ', '—')
            }
            else -> tc.argumentsJson
        }

        // CRITICAL: pass canonical `def.name` (NEVER raw alias like `bash`/`sh`) so shell threat assessment,
        // hardBlock, SMART mode prompts, and rule keys cannot be bypassed via tool aliases!
        val approved = approvalGate.checkAndApprove(
            toolName = def.name,
            argsSummary = argsSummary,
            isReadOnly = def.isReadOnly,
            requiresExplicitApproval = def.requiresExplicitApproval,
            onPrompted = { req ->
                onEvent(TurnEvent.ApprovalPrompted(req.toolName, req.reason, req.riskLevel.name))
            }
        )

        if (!approved) {
            val res = ToolResult(
                tc.id,
                tc.name,
                """{"ok":false,"denied":true,"error":"Execution denied by user or security policy."}""",
                isError = true,
                durationMs = System.currentTimeMillis() - startedAt,
            )
            onEvent(TurnEvent.ToolCompleted(res))
            return res
        }

        val output = try {
            def.execute(argsObj, ctx)
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            """{"ok":false,"error":${Json.encodeToString(kotlinx.serialization.serializer<String>(), t.message ?: t.javaClass.simpleName)}}"""
        }

        val cappedOutput = if (output.length > HermesConstants.MAX_TOOL_OUTPUT_CHARS) {
            output.take(HermesConstants.MAX_TOOL_OUTPUT_CHARS) + "\n...[truncated ${output.length - HermesConstants.MAX_TOOL_OUTPUT_CHARS} chars]"
        } else output

        val isErr = cappedOutput.contains("\"ok\":false") || cappedOutput.contains("\"ok\": false")
        val result = ToolResult(
            toolCallId = tc.id,
            toolName = tc.name,
            output = cappedOutput,
            isError = isErr,
            durationMs = System.currentTimeMillis() - startedAt,
        )
        hookBus.emitAfterToolCall(ctx.sessionId, result)
        onEvent(TurnEvent.ToolCompleted(result))
        return result
    }

    private fun buildToolContext(
        sessionId: String,
        onEvent: suspend (TurnEvent) -> Unit,
    ): ToolExecutionContext = ToolExecutionContext(
        sessionId = sessionId,
        scope = scope,
        config = config,
        sessionStore = sessionStore,
        cronJobStore = cronJobStore,
        skillManager = skillManager,
        memoryStore = promptBuilder.memoryStore(),
        userStore = promptBuilder.userStore(),
        checkpointManager = checkpointManager,
        terminalBackend = terminalBackend,
        browserBackend = browserBackend,
        approvalGate = approvalGate,
        delegateDepth = delegateDepth,
        toolDirectory = toolRegistry.listEnabled(config.enabledToolsets).map { it.name to it.description },
        activateDeferredToolset = { ts -> activatedDeferredToolsets += ts.lowercase() },
        clarifyRequester = clarifyRequester,
        siteCredentialLookup = siteCredentialLookup,
        crossProfileRunner = crossProfileRunner,
        backgroundTaskLauncher = backgroundTaskLauncher,
        onEvent = onEvent,
        delegateRunner = { goal, role, maxIter ->
            val subAgent = AIAgent(
                scope = scope,
                config = config,
                apiKeyResolver = apiKeyResolver,
                sessionStore = sessionStore,
                cronJobStore = cronJobStore,
                toolRegistry = toolRegistry,
                skillManager = skillManager,
                approvalGate = approvalGate,
                hookBus = hookBus,
                llmRouter = llmRouter,
                terminalBackend = terminalBackend,
                browserBackend = browserBackend,
                delegateDepth = delegateDepth + 1,
                skipContextFiles = true,
                skipMemory = true,
                defaultSourceTag = "subagent",
                defaultParentSessionId = sessionId,
            )
            onEvent(TurnEvent.StatusNote("Delegated subtask [$role]: ${goal.take(90)}"))
            val res = subAgent.runConversation(
                userMessage = "Role: $role\nGoal: $goal\nComplete this subtask concisely and report exact verified results.",
                maxIterationsOverride = maxIter ?: HermesConstants.DEFAULT_SUBAGENT_MAX_ITERATIONS,
            )
            res.finalResponse.ifBlank { "(Subagent finished with empty text)" }
        }
    )

    suspend fun forceCompressSession(sessionId: String): ContextCompressor.CompressionResult? {
        val session = sessionStore.getSession(sessionId) ?: return null
        val msgs = sessionStore.listMessages(sessionId)
        val res = compressor.compact(sessionId, config, session.systemPromptSnapshot, msgs) ?: return null
        sessionStore.replaceSessionMessages(sessionId, res.compactedMessages)
        sessionStore.updateSession(session.copy(compactionCount = session.compactionCount + 1, updatedAt = System.currentTimeMillis()))
        return res
    }
}
