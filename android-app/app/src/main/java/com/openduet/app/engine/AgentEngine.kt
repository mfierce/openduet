package com.openduet.app.engine

import android.content.ContentValues
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedWriter
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.coroutineContext

/**
 * Full streaming AG-UI SSE & parallel background agent harness for OpenDuet.
 *
 * Handles:
 * - Interactive SSE runs (`/api/copilotkit/agent/:id/run`) with real-time token streaming
 * - Frontend tool handoff (leaving client tools open so `@copilotkit/core` renders `ComputerView` /
 *   `InlineApproval` and calls back into `/api/computers/openduet/...` before automatically continuing)
 * - Immediate server-side tool execution (`start_task`, `make_page`, `suggest_replies`, memory,
 *   routines, and MCP/GitHub/Notion/REST connectors) inside the same stream
 * - Concurrent background `start_task` worker coroutines (`SupervisorJob + Dispatchers.IO`)
 * - Thread resume after user approves a gated action (`allow_once` / `allow_always`)
 * - Loop detection (`ToolLoopDetector`) + JSON repair (`ToolJsonRepair`) + durable SQLite persistence
 */
class AgentEngine(
    private val db: OpenDuetDatabase,
    private val llmClient: LlmClient,
    private val toolExecutor: ToolExecutor,
    private val browserAgent: BrowserAgent,
    private val approvalEngine: ApprovalEngine,
) {
    companion object {
        private const val TAG = "AgentEngine"
        private const val MAX_INTERACTIVE_STEPS = 12
        private const val MAX_BACKGROUND_STEPS = 20
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeRuns = ConcurrentHashMap<String, Job>()
    private val loopDetectors = ConcurrentHashMap<String, ToolLoopDetector>()
    var onChannelEvent: ((JSONObject) -> Unit)? = null

    init {
        toolExecutor.onLaunchBackgroundTask = { taskJson ->
            launchTaskCoroutine(taskJson)
        }
    }

    fun isThreadRunning(threadId: String): Boolean = activeRuns[threadId]?.isActive == true

    fun stopThread(threadId: String) {
        activeRuns[threadId]?.cancel()
        activeRuns.remove(threadId)
    }

    /**
     * Streams a complete AG-UI SSE turn directly to the caller's HTTP writer.
     */
    suspend fun streamInteractiveRun(
        input: JSONObject,
        writer: BufferedWriter,
    ) {
        val threadId = input.optString("threadId").ifBlank { OpenDuetDatabase.MAIN_THREAD_ID }
        val runId = input.optString("runId").ifBlank { OpenDuetDatabase.newId("run") }
        val rawMessages = input.optJSONArray("messages")
        val clientTools = input.optJSONArray("tools")

        val job = coroutineContext[Job]
        if (job != null) activeRuns[threadId] = job

        val channel = db.getChannelByThread(threadId)
        val channelId = channel?.optString("id")

        // Synchronize persisted message store with frontend state cleanly
        val messages = mutableListOf<JSONObject>()
        if (rawMessages != null) {
            for (i in 0 until rawMessages.length()) {
                rawMessages.optJSONObject(i)?.let { messages.add(it) }
            }
            db.syncThreadMessages(threadId, messages)
        } else {
            messages.addAll(db.getThreadMessages(threadId))
        }

        val loopDetector = loopDetectors.getOrPut(threadId) { ToolLoopDetector() }
        val (toolSchemas, clientToolNames) = toolExecutor.buildToolSchemas(clientTools)
        val systemPrompt = buildSystemPrompt(channel, headless = false)

        if (channelId != null) {
            setChannelBusy(channelId, true)
            val lastUser = messages.lastOrNull { it.optString("role") == "user" }
            if (lastUser != null) {
                db.updateChannelActivity(channelId, db.extractMessageText(lastUser.opt("content")))
            }
        }

        fun emit(ev: JSONObject) {
            synchronized(writer) {
                writer.write("data: ${ev}\n\n")
                writer.flush()
            }
        }

        try {
            emit(JSONObject().put("type", "RUN_STARTED").put("threadId", threadId).put("runId", runId))

            var step = 0
            while (coroutineContext.isActive && step < MAX_INTERACTIVE_STEPS) {
                step++
                val assistantMsgId = OpenDuetDatabase.newId("msg")
                var textStarted = false

                val turn = llmClient.streamCompletion(
                    systemPrompt = systemPrompt,
                    messages = messages,
                    tools = toolSchemas,
                    callbacks = LlmClient.StreamCallbacks(
                        onTextDelta = { delta ->
                            if (!textStarted) {
                                textStarted = true
                                emit(JSONObject().put("type", "TEXT_MESSAGE_START").put("messageId", assistantMsgId).put("role", "assistant"))
                            }
                            emit(JSONObject().put("type", "TEXT_MESSAGE_CONTENT").put("messageId", assistantMsgId).put("delta", delta))
                        },
                        onRetryStatus = { status ->
                            if (channelId != null) {
                                onChannelEvent?.invoke(
                                    JSONObject()
                                        .put("type", "channel_step")
                                        .put("channelId", channelId)
                                        .put("label", status),
                                )
                            }
                        },
                    ),
                )

                if (textStarted) {
                    emit(JSONObject().put("type", "TEXT_MESSAGE_END").put("messageId", assistantMsgId))
                }

                // Emit all tool call chunks
                val agUiToolCalls = JSONArray()
                for (tc in turn.toolCalls) {
                    emit(
                        JSONObject()
                            .put("type", "TOOL_CALL_START")
                            .put("toolCallId", tc.id)
                            .put("toolCallName", tc.name)
                            .put("parentMessageId", assistantMsgId),
                    )
                    emit(
                        JSONObject()
                            .put("type", "TOOL_CALL_ARGS")
                            .put("toolCallId", tc.id)
                            .put("delta", tc.argumentsJson),
                    )
                    emit(JSONObject().put("type", "TOOL_CALL_END").put("toolCallId", tc.id))
                    agUiToolCalls.put(
                        JSONObject()
                            .put("id", tc.id)
                            .put("type", "function")
                            .put("function", JSONObject().put("name", tc.name).put("arguments", tc.argumentsJson)),
                    )
                }

                val assistantMsg = JSONObject().apply {
                    put("id", assistantMsgId)
                    put("role", "assistant")
                    if (turn.text.isNotEmpty()) put("content", turn.text)
                    if (agUiToolCalls.length() > 0) put("toolCalls", agUiToolCalls)
                }
                messages.add(assistantMsg)
                db.appendMessage(threadId, assistantMsg)

                if (channelId != null && turn.text.isNotBlank()) {
                    db.updateChannelActivity(channelId, turn.text)
                }

                if (turn.toolCalls.isEmpty()) {
                    loopDetector.reset()
                    break
                }

                // Check whether ANY tool call belongs to client-side frontend tools (`useFrontendTool`)
                val hasClientTool = turn.toolCalls.any { it.name in clientToolNames }
                val serverOnlyCalls = turn.toolCalls.filter { it.name !in clientToolNames }

                for (tc in serverOnlyCalls) {
                    val loopCheck = loopDetector.check(tc.name, tc.argumentsJson)
                    val resultText = if (loopCheck.level == ToolLoopDetector.Level.CRITICAL) {
                        loopCheck.message ?: "Blocked repeated loop."
                    } else {
                        val parsedArgs = ToolJsonRepair.repairArgumentsJson(tc.argumentsJson)
                        val rawRes = toolExecutor.executeServerTool(tc.name, parsedArgs, channelId, headlessMode = false)
                        loopDetector.record(tc.name, tc.argumentsJson, rawRes)
                        if (loopCheck.level == ToolLoopDetector.Level.WARNING && loopCheck.message != null) {
                            "$rawRes\n\n${loopCheck.message}"
                        } else rawRes
                    }

                    val resultMsgId = OpenDuetDatabase.newId("tmsg")
                    emit(
                        JSONObject()
                            .put("type", "TOOL_CALL_RESULT")
                            .put("messageId", resultMsgId)
                            .put("toolCallId", tc.id)
                            .put("content", resultText)
                            .put("role", "tool"),
                    )
                    val toolMsg = JSONObject()
                        .put("id", resultMsgId)
                        .put("role", "tool")
                        .put("toolCallId", tc.id)
                        .put("name", tc.name)
                        .put("content", resultText)
                    messages.add(toolMsg)
                    db.appendMessage(threadId, toolMsg)
                }

                // If any tool is a client-provided frontend tool, finish THIS SSE stream so
                // `@copilotkit/core` executes it, draws ComputerView/ActionLine, and triggers the follow-up `/run`.
                if (hasClientTool) {
                    break
                }
            }

            emit(JSONObject().put("type", "RUN_FINISHED").put("threadId", threadId).put("runId", runId))
        } catch (t: Throwable) {
            Log.e(TAG, "Interactive run failed thread=$threadId", t)
            if (coroutineContext.isActive) {
                try {
                    emit(
                        JSONObject()
                            .put("type", "RUN_ERROR")
                            .put("message", t.message ?: "Request failed")
                            .put("code", "MODEL_RUN_ERROR"),
                    )
                } catch (_: Throwable) {}
            }
        } finally {
            activeRuns.remove(threadId)
            if (channelId != null) {
                setChannelBusy(channelId, false)
            }
        }
    }

    /**
     * Launches a parallel autonomous worker coroutine for a created `tasks` row.
     */
    fun launchTaskCoroutine(task: JSONObject, followUpReply: String? = null) {
        val taskId = task.optString("id")
        val channelId = task.optString("channelId")
        val threadId = task.optString("threadId")
        val instruction = task.optString("instruction")
        if (taskId.isBlank() || threadId.isBlank()) return

        activeRuns[threadId]?.cancel()
        val job = scope.launch {
            try {
                db.updateTaskStatus(taskId, "working")
                setChannelBusy(channelId, true)

                val messages = db.getThreadMessages(threadId).toMutableList()
                val promptMsg = when {
                    !followUpReply.isNullOrBlank() -> followUpReply
                    messages.isEmpty() -> instruction
                    else -> null
                }
                if (!promptMsg.isNullOrBlank()) {
                    val u = JSONObject().put("id", OpenDuetDatabase.newId("msg")).put("role", "user").put("content", promptMsg)
                    messages.add(u)
                    db.appendMessage(threadId, u)
                    db.updateChannelActivity(channelId, promptMsg)
                }

                val loopDetector = ToolLoopDetector()
                val (toolSchemas, _) = toolExecutor.buildToolSchemas(null) // headless tools enabled
                val channel = db.getChannel(channelId)
                val sys = buildSystemPrompt(channel, headless = true) +
                    "\nYou are executing a background parallel Task titled \"${task.optString("title")}\". Work step by step using tools and finish cleanly with a clear, concise summary."

                var finalSummary = ""
                var step = 0
                while (isActive && step < MAX_BACKGROUND_STEPS) {
                    step++
                    val turn = llmClient.streamCompletion(sys, messages, toolSchemas)
                    val aMsg = JSONObject().put("id", OpenDuetDatabase.newId("msg")).put("role", "assistant")
                    if (turn.text.isNotEmpty()) {
                        aMsg.put("content", turn.text)
                        finalSummary = turn.text
                    }
                    if (turn.toolCalls.isNotEmpty()) {
                        val tcs = JSONArray()
                        for (tc in turn.toolCalls) {
                            tcs.put(
                                JSONObject()
                                    .put("id", tc.id)
                                    .put("type", "function")
                                    .put("function", JSONObject().put("name", tc.name).put("arguments", tc.argumentsJson)),
                            )
                        }
                        aMsg.put("toolCalls", tcs)
                    }
                    messages.add(aMsg)
                    db.appendMessage(threadId, aMsg)

                    if (turn.toolCalls.isEmpty()) break

                    for (tc in turn.toolCalls) {
                        val loopCheck = loopDetector.check(tc.name, tc.argumentsJson)
                        val res = if (loopCheck.level == ToolLoopDetector.Level.CRITICAL) {
                            loopCheck.message ?: "Loop blocked"
                        } else {
                            val args = ToolJsonRepair.repairArgumentsJson(tc.argumentsJson)
                            val r = toolExecutor.executeServerTool(tc.name, args, channelId, headlessMode = true)
                            loopDetector.record(tc.name, tc.argumentsJson, r)
                            r
                        }
                        val tMsg = JSONObject()
                            .put("id", OpenDuetDatabase.newId("tmsg"))
                            .put("role", "tool")
                            .put("toolCallId", tc.id)
                            .put("name", tc.name)
                            .put("content", res)
                        messages.add(tMsg)
                        db.appendMessage(threadId, tMsg)
                    }
                }

                val summaryLine = finalSummary.replace(Regex("\\s+"), " ").trim().take(240).ifBlank { "Task completed." }
                db.updateTaskStatus(taskId, "ready_for_review", summary = summaryLine)
                db.updateChannelActivity(channelId, finalSummary.ifBlank { summaryLine })
            } catch (t: Throwable) {
                Log.e(TAG, "Background task failed id=$taskId", t)
                val err = t.message ?: "Task failed"
                db.updateTaskStatus(taskId, "failed", failure = err)
                val failMsg = JSONObject().put("id", OpenDuetDatabase.newId("msg")).put("role", "assistant").put("content", "I couldn't finish this: $err.")
                db.appendMessage(threadId, failMsg)
            } finally {
                activeRuns.remove(threadId)
                setChannelBusy(channelId, false)
            }
        }
        activeRuns[threadId] = job
    }

    /**
     * Continues a paused interactive thread right after the user clicks Allow once / Allow always / Deny.
     */
    fun resumeThreadAfterApproval(request: JSONObject, decision: String) {
        val action = request.optJSONObject("action") ?: request
        val threadId = action.optString("threadId")
        val channelId = db.getChannelByThread(threadId)?.optString("id")
        val toolCallId = action.optString("toolCallId")
        val toolName = action.optString("toolRef")
        val args = action.optJSONObject("args") ?: JSONObject()

        scope.launch {
            try {
                if (channelId != null) setChannelBusy(channelId, true)
                val resultJson = if (decision == "deny") {
                    JSONObject().put("refused", true).put("reason", "The user declined this action.").toString()
                } else {
                    approvalEngine.executeComputerTool(toolName, args).toString()
                }

                val toolMsg = JSONObject()
                    .put("id", OpenDuetDatabase.newId("tmsg"))
                    .put("role", "tool")
                    .put("toolCallId", toolCallId)
                    .put("name", toolName)
                    .put("content", resultJson)
                db.appendMessage(threadId, toolMsg)

                val messages = db.getThreadMessages(threadId).toMutableList()
                val (toolSchemas, _) = toolExecutor.buildToolSchemas(null)
                val channel = channelId?.let { db.getChannel(it) }
                val turn = llmClient.streamCompletion(buildSystemPrompt(channel, headless = true), messages, toolSchemas)
                if (turn.text.isNotBlank()) {
                    val reply = JSONObject().put("id", OpenDuetDatabase.newId("msg")).put("role", "assistant").put("content", turn.text)
                    db.appendMessage(threadId, reply)
                    if (channelId != null) db.updateChannelActivity(channelId, turn.text)
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Resume after approval failed", t)
            } finally {
                if (channelId != null) setChannelBusy(channelId, false)
            }
        }
    }

    /**
     * Executes a scheduled or "Run now" routine in its target channel and records the run log.
     */
    fun runRoutineAsync(routine: JSONObject) {
        val id = routine.optString("id")
        val channelId = routine.optString("channelId").ifBlank { OpenDuetDatabase.MAIN_CHANNEL_ID }
        val instruction = routine.optString("instruction")
        val ch = db.getChannel(channelId)
        val threadId = ch?.optString("threadId") ?: OpenDuetDatabase.MAIN_THREAD_ID

        scope.launch {
            val runId = db.recordRoutineRunStart(id)
            try {
                setChannelBusy(channelId, true)
                val u = JSONObject().put("id", OpenDuetDatabase.newId("msg")).put("role", "user").put("content", "[Routine] $instruction")
                db.appendMessage(threadId, u)
                val messages = db.getThreadMessages(threadId).toMutableList()
                val (schemas, _) = toolExecutor.buildToolSchemas(null)
                val sys = buildSystemPrompt(ch, headless = true) + "\nCarry out this scheduled routine cleanly and concisely."
                var summary = ""
                var step = 0
                while (isActive && step < 8) {
                    step++
                    val turn = llmClient.streamCompletion(sys, messages, schemas)
                    val a = JSONObject().put("id", OpenDuetDatabase.newId("msg")).put("role", "assistant").put("content", turn.text)
                    if (turn.text.isNotBlank()) summary = turn.text
                    messages.add(a)
                    db.appendMessage(threadId, a)
                    if (turn.toolCalls.isEmpty()) break
                    for (tc in turn.toolCalls) {
                        val res = toolExecutor.executeServerTool(tc.name, ToolJsonRepair.repairArgumentsJson(tc.argumentsJson), channelId, headlessMode = true)
                        val tMsg = JSONObject().put("id", OpenDuetDatabase.newId("tmsg")).put("role", "tool").put("toolCallId", tc.id).put("name", tc.name).put("content", res)
                        messages.add(tMsg)
                        db.appendMessage(threadId, tMsg)
                    }
                }
                db.recordRoutineRunFinish(id, runId, "succeeded", summary.take(300))
                if (summary.isNotBlank()) db.updateChannelActivity(channelId, summary)
            } catch (t: Throwable) {
                db.recordRoutineRunFinish(id, runId, "failed", t.message ?: "Failed")
            } finally {
                setChannelBusy(channelId, false)
            }
        }
    }

    private fun buildSystemPrompt(channel: JSONObject?, headless: Boolean): String {
        val standing = db.getKv("standing_instructions")
        val memories = db.listMemories()
        val memLines = (0 until minOf(25, memories.length())).mapNotNull {
            memories.optJSONObject(it)?.optString("content")?.takeIf { c -> c.isNotBlank() }?.let { c -> "- $c" }
        }.joinToString("\n")
        val purpose = channel?.optString("purpose")?.takeIf { it.isNotBlank() && it != "null" }
        val (url, title) = browserAgent.getCurrentPageInfo()

        return buildString {
            appendLine("You are OpenDuet, a capable personal AI assistant running 100% locally on the user's Android device with a live browser, persistent workspace, parallel tasks, Make page builder, routines, and on-device memory.")
            appendLine("Current UTC time: ${OpenDuetDatabase.nowIso()}")
            if (standing.isNotBlank()) {
                appendLine("\nStanding user instructions:\n$standing")
            }
            if (memLines.isNotBlank()) {
                appendLine("\nSaved user facts & memory:\n$memLines")
            }
            if (purpose != null) {
                appendLine("\nChannel context: $purpose")
            }
            if (url.isNotBlank() && url != "about:blank") {
                appendLine("\nLive browser currently open on: $title ($url)")
            }
            appendLine(
                "\nGuidelines:\n" +
                    "- Invoke tools directly without writing narration preambles like 'I will open...' or 'Let me check...' before tool calls; the UI status pill under the header already displays your live actions.\n" +
                    "- To search or browse live websites, call computer_navigate then computer_snapshot or computer_read; inspect refs cleanly before calling computer_click, computer_type, computer_select_option, computer_hover, or computer_click_at. Batch independent snapshot/click discovery efficiently and keep browsing steps snappy.\n" +
                    "- Use computer_upload_file to upload workspace files into file inputs, and computer_tabs to manage multiple tabs.\n" +
                    "- If a page requires login/OTP/CAPTCHA, call computer_request_help (or computer_request_secret for a password field) instead of asking in plain chat.\n" +
                    "- For structured reports, comparisons, checklists, or decks, call make_page.\n" +
                    "- For long or parallel multi-step research, call start_task so chat stays immediately responsive.\n" +
                    "- Write your final answer concisely (short 1-line summary + crisp scannable bullets or tight table with exact verified prices/times/numbers + optional 1-line next step), grounded strictly in tool results."
            )
            if (headless) {
                appendLine("Mode: headless background execution.")
            }
        }
    }

    private fun setChannelBusy(channelId: String, busy: Boolean) {
        db.updateChannelField(channelId, ContentValues().apply { put("busy", if (busy) 1 else 0) })
        onChannelEvent?.invoke(
            JSONObject()
                .put("type", "channel_busy")
                .put("channelId", channelId)
                .put("busy", busy),
        )
    }
}
