package com.hermes.android.core.persistence

import com.hermes.android.core.model.AutomationSuggestion
import com.hermes.android.core.model.CheckpointRecord
import com.hermes.android.core.model.CronJob
import com.hermes.android.core.model.CronRunRecord
import com.hermes.android.core.model.KanbanCard
import com.hermes.android.core.model.Message
import com.hermes.android.core.model.MessageRole
import com.hermes.android.core.model.ProjectRecord
import com.hermes.android.core.model.SessionRecord
import com.hermes.android.core.model.SessionSearchHit
import com.hermes.android.core.model.StandingRule
import com.hermes.android.core.model.TodoItem
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * Port of `persistence/` contracts + `hermes_state.py` + `tools/checkpoint_manager.py`:
 * Unified storage interface backed by `AndroidSqliteSessionStore` on Android and
 * `InMemorySessionStore` in JVM unit tests.
 */
interface SessionStore {
    fun createSession(session: SessionRecord)
    fun getSession(sessionId: String): SessionRecord?
    fun updateSession(session: SessionRecord)
    fun listSessions(profileName: String, limit: Int = 100): List<SessionRecord>
    fun deleteSession(sessionId: String)

    fun appendMessage(message: Message)
    fun replaceSessionMessages(sessionId: String, messages: List<Message>)
    fun listMessages(sessionId: String): List<Message>
    fun searchMessages(profileName: String, query: String, limit: Int = 20): List<SessionSearchHit>

    fun getTodos(sessionId: String): List<TodoItem>
    fun saveTodos(sessionId: String, items: List<TodoItem>)

    fun saveCheckpoint(record: CheckpointRecord)
    fun listCheckpoints(sessionId: String? = null, limit: Int = 50): List<CheckpointRecord>
    fun getCheckpoint(id: String): CheckpointRecord?
    fun deleteCheckpoint(id: String) {}

    fun listKanbanCards(profileName: String, board: String = "default"): List<KanbanCard> = emptyList()
    fun upsertKanbanCard(card: KanbanCard) {}
    fun deleteKanbanCard(id: String): Boolean = false

    fun listProjects(profileName: String): List<ProjectRecord> = emptyList()
    fun upsertProject(project: ProjectRecord) {}
    fun deleteProject(id: String): Boolean = false

    fun listStandingRules(profileName: String): List<StandingRule> = emptyList()
    fun upsertStandingRule(rule: StandingRule) {}
    fun deleteStandingRule(id: String): Boolean = false

    fun listAutomationSuggestions(profileName: String): List<AutomationSuggestion> = emptyList()
    fun upsertAutomationSuggestion(suggestion: AutomationSuggestion) {}
    fun updateAutomationSuggestionStatus(id: String, status: String) {}

    fun countStats(profileName: String): StoreStats
}

data class StoreStats(
    val sessionCount: Int,
    val messageCount: Int,
    val cronJobCount: Int,
    val checkpointCount: Int,
)

interface CronJobStore {
    fun upsertJob(job: CronJob)
    fun getJob(jobId: String): CronJob?
    fun listJobs(profileName: String): List<CronJob>
    fun deleteJob(jobId: String)
    fun recordRun(run: CronRunRecord)
    fun listRuns(profileName: String, limit: Int = 40): List<CronRunRecord>
}

class InMemorySessionStore : SessionStore, CronJobStore {
    private val sessions = ConcurrentHashMap<String, SessionRecord>()
    private val messages = ConcurrentHashMap<String, MutableList<Message>>()
    private val todos = ConcurrentHashMap<String, List<TodoItem>>()
    private val checkpoints = ConcurrentHashMap<String, CheckpointRecord>()
    private val kanbanCards = ConcurrentHashMap<String, KanbanCard>()
    private val projects = ConcurrentHashMap<String, ProjectRecord>()
    private val standingRules = ConcurrentHashMap<String, StandingRule>()
    private val suggestions = ConcurrentHashMap<String, AutomationSuggestion>()
    private val jobs = ConcurrentHashMap<String, CronJob>()
    private val runs = mutableListOf<CronRunRecord>()

    override fun createSession(session: SessionRecord) {
        sessions[session.id] = session
        messages.putIfAbsent(session.id, mutableListOf())
    }

    override fun getSession(sessionId: String): SessionRecord? = sessions[sessionId]

    override fun updateSession(session: SessionRecord) {
        sessions[session.id] = session
    }

    override fun listSessions(profileName: String, limit: Int): List<SessionRecord> =
        sessions.values
            .filter { it.profileName == profileName }
            .sortedByDescending { it.updatedAt }
            .take(limit)

    override fun deleteSession(sessionId: String) {
        sessions.remove(sessionId)
        messages.remove(sessionId)
        todos.remove(sessionId)
    }

    override fun appendMessage(message: Message) {
        val list = messages.getOrPut(message.sessionId) { mutableListOf() }
        synchronized(list) {
            list.add(message)
        }
        sessions[message.sessionId]?.let { s ->
            sessions[message.sessionId] = s.copy(updatedAt = maxOf(s.updatedAt, message.createdAt))
        }
    }

    override fun replaceSessionMessages(sessionId: String, messages: List<Message>) {
        this.messages[sessionId] = messages.toMutableList()
    }

    override fun listMessages(sessionId: String): List<Message> =
        messages[sessionId]?.let { synchronized(it) { it.toList() } } ?: emptyList()

    override fun searchMessages(profileName: String, query: String, limit: Int): List<SessionSearchHit> {
        val terms = query.trim().lowercase().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (terms.isEmpty()) return emptyList()
        val hits = mutableListOf<SessionSearchHit>()
        for (session in listSessions(profileName, 200)) {
            for (msg in listMessages(session.id)) {
                if (msg.role == MessageRole.SYSTEM) continue
                val hay = msg.content.lowercase()
                if (terms.all { hay.contains(it) }) {
                    hits += SessionSearchHit(
                        sessionId = session.id,
                        title = session.title,
                        role = msg.role.name.lowercase(),
                        snippet = msg.content.take(260),
                        createdAt = msg.createdAt,
                    )
                    if (hits.size >= limit) return hits
                }
            }
        }
        return hits
    }

    override fun getTodos(sessionId: String): List<TodoItem> = todos[sessionId] ?: emptyList()

    override fun saveTodos(sessionId: String, items: List<TodoItem>) {
        todos[sessionId] = items
    }

    override fun saveCheckpoint(record: CheckpointRecord) {
        checkpoints[record.id] = record
    }

    override fun listCheckpoints(sessionId: String?, limit: Int): List<CheckpointRecord> =
        checkpoints.values
            .filter { sessionId == null || it.sessionId == sessionId }
            .sortedByDescending { it.createdAt }
            .take(limit)

    override fun getCheckpoint(id: String): CheckpointRecord? = checkpoints[id]

    override fun deleteCheckpoint(id: String) {
        checkpoints.remove(id)
    }

    override fun listKanbanCards(profileName: String, board: String): List<KanbanCard> =
        kanbanCards.values
            .filter { it.profileName == profileName && (board.isBlank() || it.board == board) }
            .sortedBy { it.createdAt }

    override fun upsertKanbanCard(card: KanbanCard) {
        kanbanCards[card.id] = card
    }

    override fun deleteKanbanCard(id: String): Boolean = kanbanCards.remove(id) != null

    override fun listProjects(profileName: String): List<ProjectRecord> =
        projects.values.filter { it.profileName == profileName }.sortedByDescending { it.updatedAt }

    override fun upsertProject(project: ProjectRecord) {
        projects[project.id] = project
    }

    override fun deleteProject(id: String): Boolean = projects.remove(id) != null

    override fun listStandingRules(profileName: String): List<StandingRule> =
        standingRules.values.filter { it.profileName == profileName }.sortedBy { it.createdAt }

    override fun upsertStandingRule(rule: StandingRule) {
        standingRules[rule.id] = rule
    }

    override fun deleteStandingRule(id: String): Boolean = standingRules.remove(id) != null

    override fun listAutomationSuggestions(profileName: String): List<AutomationSuggestion> =
        suggestions.values.filter { it.profileName == profileName }.sortedByDescending { it.createdAt }

    override fun upsertAutomationSuggestion(suggestion: AutomationSuggestion) {
        suggestions[suggestion.id] = suggestion
    }

    override fun updateAutomationSuggestionStatus(id: String, status: String) {
        suggestions[id]?.let { suggestions[id] = it.copy(status = status) }
    }

    override fun countStats(profileName: String): StoreStats {
        val sList = listSessions(profileName, 5000)
        val msgCount = sList.sumOf { listMessages(it.id).size }
        return StoreStats(
            sessionCount = sList.size,
            messageCount = msgCount,
            cronJobCount = listJobs(profileName).size,
            checkpointCount = checkpoints.size,
        )
    }

    override fun upsertJob(job: CronJob) {
        jobs[job.id] = job
    }

    override fun getJob(jobId: String): CronJob? = jobs[jobId]

    override fun listJobs(profileName: String): List<CronJob> =
        jobs.values.filter { it.profileName == profileName }.sortedBy { it.createdAt }

    override fun deleteJob(jobId: String) {
        jobs.remove(jobId)
    }

    override fun recordRun(run: CronRunRecord) {
        synchronized(runs) {
            runs.removeAll { it.id == run.id }
            runs.add(0, run)
        }
    }

    override fun listRuns(profileName: String, limit: Int): List<CronRunRecord> {
        val jobIds = listJobs(profileName).map { it.id }.toSet()
        return synchronized(runs) {
            runs.filter { it.jobId in jobIds }.take(limit)
        }
    }
}

/**
 * Port of `agent/trajectory.py` (`redact_trajectory_value` + ShareGPT JSONL export).
 */
object TrajectoryExporter {
    private val SECRET_REGEX = Regex(
        """(?i)\b(sk-or-v1-[a-z0-9_-]{20,}|sk-ant-[a-z0-9_-]{16,}|sk-[a-z0-9_-]{16,}|gsk_[0-9A-Za-z_-]{20,}|AIza[0-9A-Za-z_-]{20,}|ghp_[0-9A-Za-z]{20,}|xox[baprs]-[0-9A-Za-z-]{16,}|AKIA[0-9A-Z]{16}|Bearer\s+[A-Za-z0-9._-]{16,})\b"""
    )

    fun redactSecrets(text: String): String =
        SECRET_REGEX.replace(text) { "[REDACTED_SECRET]" }

    fun toShareGptJsonl(session: SessionRecord, messages: List<Message>): String {
        val conversations: JsonArray = buildJsonArray {
            add(buildJsonObject {
                put("from", "system")
                put("value", redactSecrets(session.systemPromptSnapshot))
            })
            for (m in messages) {
                when (m.role) {
                    MessageRole.USER -> add(buildJsonObject {
                        put("from", "human")
                        put("value", redactSecrets(m.content))
                    })
                    MessageRole.ASSISTANT -> {
                        val toolSuffix = if (m.toolCalls.isEmpty()) "" else {
                            "\n" + m.toolCalls.joinToString("\n") {
                                "<tool_call>{\"name\":${Json.encodeToString(it.name)},\"arguments\":${it.argumentsJson}}</tool_call>"
                            }
                        }
                        add(buildJsonObject {
                            put("from", "gpt")
                            put("value", redactSecrets(m.content + toolSuffix))
                        })
                    }
                    MessageRole.TOOL -> add(buildJsonObject {
                        put("from", "tool")
                        put("name", m.toolName ?: "tool")
                        put("value", redactSecrets(m.content))
                    })
                    MessageRole.SYSTEM -> {}
                }
            }
        }
        val lineObj: JsonObject = buildJsonObject {
            put("session_id", session.id)
            put("profile", session.profileName)
            put("model", "${session.providerId}/${session.model}")
            put("compaction_count", session.compactionCount)
            put("conversations", conversations)
        }
        return Json.encodeToString(lineObj)
    }

    fun exportToFile(exportsDir: File, session: SessionRecord, messages: List<Message>): File {
        if (!exportsDir.exists()) exportsDir.mkdirs()
        val out = File(exportsDir, "hermes-${session.id.take(8)}.jsonl")
        out.writeText(toShareGptJsonl(session, messages) + "\n", Charsets.UTF_8)
        return out
    }
}
