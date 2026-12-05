package com.hermes.android.core.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class MessageRole {
    SYSTEM,
    USER,
    ASSISTANT,
    TOOL,
}

@Serializable
data class ToolCall(
    val id: String,
    val name: String,
    val argumentsJson: String,
)

@Serializable
data class ToolResult(
    val toolCallId: String,
    val toolName: String,
    val output: String,
    val isError: Boolean = false,
    val durationMs: Long = 0L,
    val checkpointIds: List<String> = emptyList(),
)

@Serializable
data class ThinkingBlock(
    val text: String,
    val signature: String? = null,
)

@Serializable
data class MediaAttachment(
    val id: String = UUID.randomUUID().toString().take(8),
    val mimeType: String,
    val fileName: String,
    val base64Data: String = "",
    val localPath: String = "",
)

@Serializable
data class Message(
    val id: String = UUID.randomUUID().toString(),
    val sessionId: String,
    val role: MessageRole,
    val content: String,
    val apiContent: String? = null,
    val attachments: List<MediaAttachment> = emptyList(),
    val reasoning: String? = null,
    val reasoningSignature: String? = null,
    val toolCalls: List<ToolCall> = emptyList(),
    val toolCallId: String? = null,
    val toolName: String? = null,
    val tokenEstimate: Int = 0,
    val isCompactionSummary: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class TokenUsage(
    val inputTokens: Int = 0,
    val outputTokens: Int = 0,
    val cacheReadTokens: Int = 0,
    val cacheWriteTokens: Int = 0,
    val reasoningTokens: Int = 0,
) {
    val totalTokens: Int get() = inputTokens + outputTokens

    operator fun plus(other: TokenUsage): TokenUsage = TokenUsage(
        inputTokens = inputTokens + other.inputTokens,
        outputTokens = outputTokens + other.outputTokens,
        cacheReadTokens = cacheReadTokens + other.cacheReadTokens,
        cacheWriteTokens = cacheWriteTokens + other.cacheWriteTokens,
        reasoningTokens = reasoningTokens + other.reasoningTokens,
    )
}

@Serializable
data class SessionRecord(
    val id: String = UUID.randomUUID().toString(),
    val profileName: String,
    val title: String = "New Conversation",
    val model: String,
    val providerId: String,
    val systemPromptSnapshot: String,
    val systemPromptHash: String,
    val skillsFingerprint: String = "",
    val lastSentSkillsFingerprint: String = "",
    val toolSchemaHash: String = "",
    val parentSessionId: String? = null,
    val sourceTag: String = "chat", // chat | cron | cron_inbox | subagent
    val unreadInbox: Boolean = false,
    val compactionCount: Int = 0,
    val userTurnCount: Int = 0,
    val totalInputTokens: Int = 0,
    val totalOutputTokens: Int = 0,
    val cacheReadTokens: Int = 0,
    val cacheWriteTokens: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class SessionSearchHit(
    val sessionId: String,
    val title: String,
    val role: String,
    val snippet: String,
    val createdAt: Long,
)

@Serializable
data class TodoItem(
    val id: String,
    val title: String,
    val status: String = "pending", // pending | in_progress | done
    val notes: String = "",
)

@Serializable
data class ClarifyQuestion(
    val id: String,
    val question: String,
    val options: List<String> = emptyList(),
    val allowMultiple: Boolean = false,
)

@Serializable
data class ClarifyRequest(
    val id: String = UUID.randomUUID().toString().take(8),
    val title: String = "Clarification Needed",
    val questions: List<ClarifyQuestion>,
)

@Serializable
data class ClarifyResponse(
    val answers: Map<String, String>,
    val cancelled: Boolean = false,
)

@Serializable
data class KanbanCard(
    val id: String = UUID.randomUUID().toString().take(8),
    val profileName: String,
    val board: String = "default",
    val column: String = "todo", // backlog | todo | in_progress | review | done
    val title: String,
    val description: String = "",
    val priority: String = "medium", // low | medium | high | urgent
    val tags: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class ProjectRecord(
    val id: String = UUID.randomUUID().toString().take(8),
    val profileName: String,
    val name: String,
    val goal: String,
    val status: String = "active", // active | paused | completed | archived
    val notes: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class CheckpointRecord(
    val id: String = UUID.randomUUID().toString().take(8),
    val sessionId: String,
    val relativePath: String,
    val existedBefore: Boolean,
    val backupFilePath: String,
    val toolName: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class CronJob(
    val id: String = UUID.randomUUID().toString().take(8),
    val profileName: String,
    val name: String,
    val cronExpression: String,
    val prompt: String,
    val enabled: Boolean = true,
    val missedRunPolicy: String = "RUN_ONCE", // SKIP | RUN_ONCE
    val attachedSkills: List<String> = emptyList(),
    val noAgent: Boolean = false,
    val scriptPath: String = "",
    val monitorUrl: String = "",
    val monitorScript: String = "",
    val lastMonitorHash: String = "",
    val deliverToInbox: Boolean = true,
    val timezone: String = "",
    val lastRunAt: Long? = null,
    val nextRunAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class CronRunRecord(
    val id: String = UUID.randomUUID().toString().take(10),
    val jobId: String,
    val jobName: String,
    val sessionId: String,
    val status: String, // RUNNING | SUCCEEDED | FAILED | BLOCKED | SILENT
    val summary: String,
    val startedAt: Long,
    val finishedAt: Long = 0L,
)

@Serializable
data class AutomationSuggestion(
    val id: String = UUID.randomUUID().toString().take(8),
    val profileName: String,
    val blueprintId: String,
    val title: String,
    val description: String,
    val cronExpression: String,
    val prompt: String,
    val attachedSkills: List<String> = emptyList(),
    val monitorUrl: String = "",
    val status: String = "PENDING", // PENDING | ACCEPTED | DISMISSED
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class StandingRule(
    val id: String = UUID.randomUUID().toString().take(8),
    val profileName: String,
    val actionPattern: String,
    val decision: String = "ASK", // ALLOW | ASK | DENY
    val enabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class SavedSiteCredentialMeta(
    val site: String,
    val username: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class SharedArtifact(
    val id: String = UUID.randomUUID().toString().take(8),
    val sessionId: String,
    val title: String,
    val kind: String = "file", // file | page | deck | report
    val relativePath: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

sealed interface TurnEvent {
    data class IterationStarted(val iteration: Int) : TurnEvent
    data class TextDelta(val delta: String) : TurnEvent
    data class ReasoningDelta(val delta: String) : TurnEvent
    data class ToolStarted(val toolCallId: String, val toolName: String, val argsJson: String) : TurnEvent
    data class ToolCompleted(val result: ToolResult) : TurnEvent
    data class ApprovalPrompted(val toolName: String, val reason: String, val riskLevel: String) : TurnEvent
    data class ClarifyPrompted(val request: ClarifyRequest) : TurnEvent
    data class SuggestedReplies(val replies: List<String>) : TurnEvent
    data class ArtifactCreated(val artifact: SharedArtifact) : TurnEvent
    data class SteerDelivered(val text: String) : TurnEvent
    data class CompressionOccurred(
        val beforeTokens: Int,
        val afterTokens: Int,
        val summarizedCount: Int,
        val usedExtractiveFallback: Boolean,
    ) : TurnEvent
    data class FallbackSwitched(val fromModel: String, val toProvider: String, val toModel: String, val reason: String) : TurnEvent
    data class LoopGuardTriggered(val toolName: String, val count: Int, val halted: Boolean, val detail: String) : TurnEvent
    data class TodoUpdated(val items: List<TodoItem>) : TurnEvent
    data class BackgroundReviewCompleted(val summary: String) : TurnEvent
    data class StatusNote(val text: String) : TurnEvent
    data class TurnCompleted(
        val sessionId: String,
        val finalResponse: String,
        val usage: TokenUsage,
        val iterationsUsed: Int,
        val interrupted: Boolean = false,
    ) : TurnEvent
    data class TurnError(val message: String, val recoverable: Boolean = false) : TurnEvent
}
