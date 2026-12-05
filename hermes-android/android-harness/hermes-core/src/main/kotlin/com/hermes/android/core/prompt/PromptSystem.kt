package com.hermes.android.core.prompt

import com.hermes.android.core.approval.PromptScanner
import com.hermes.android.core.scope.HermesConfig
import com.hermes.android.core.scope.HermesConstants
import com.hermes.android.core.scope.ProfileScope
import com.hermes.android.core.skills.SkillManager
import java.io.File
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Bounded persistent markdown store for `MEMORY.md` and `USER.md` (`tools/memory_tool.py`).
 * Enforces character limits, runs `PromptScanner` on writes, and leaves live sessions' frozen
 * prompt untouched until a new session or explicit `--now` / compaction rebuild.
 */
class BoundedMarkdownStore(
    val file: File,
    val label: String,
    val charLimit: Int,
) {
    fun read(): String {
        if (!file.exists()) return ""
        return file.readText(Charsets.UTF_8).trim()
    }

    fun write(content: String): Result<String> {
        val cleaned = content.trim()
        if (cleaned.length > charLimit) {
            return Result.failure(
                IllegalArgumentException("$label exceeds character cap (${cleaned.length}/$charLimit chars). Trim older entries first.")
            )
        }
        val scan = PromptScanner.scan(cleaned)
        if (!scan.safe) {
            return Result.failure(
                SecurityException("$label write blocked by PromptScanner: ${scan.findings.joinToString("; ")}")
            )
        }
        file.parentFile?.mkdirs()
        file.writeText(if (cleaned.isEmpty()) "" else cleaned + "\n", Charsets.UTF_8)
        return Result.success(cleaned)
    }

    fun appendEntry(entry: String): Result<String> {
        val line = entry.trim().let { if (it.startsWith("- ")) it else "- $it" }
        val existing = read()
        val combined = if (existing.isEmpty()) line else "$existing\n$line"
        return write(combined)
    }

    fun replaceEntry(target: String, replacement: String): Result<String> {
        val existing = read()
        if (!existing.contains(target)) {
            return Result.failure(IllegalArgumentException("Target text not found in $label."))
        }
        val updated = existing.replaceFirst(target, replacement).trim()
        return write(updated)
    }

    fun usage(): Pair<Int, Int> = read().length to charLimit
}

data class PromptCacheSnapshot(
    val systemPrompt: String,
    val sha256PrefixHash: String,
    val skillsFingerprint: String,
    val toolSchemaHash: String,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * Port of `agent/system_prompt.py` + `agent/prompt_builder.py` + `agent/skills_index_delta.py`.
 *
 * Enforces Hermes's #1 sacred invariant:
 *   The system prompt is assembled in 3 deterministic tiers (`stable -> context -> volatile`)
 *   at session creation and FROZEN for the conversation's lifetime so provider KV prefix caches stay warm.
 *   Mid-session skill updates ride a one-shot note on the user-message channel instead of mutating
 *   the frozen system prompt.
 */
class PromptBuilder(
    private val scope: ProfileScope,
    private val config: HermesConfig,
    private val skillManager: SkillManager,
) {
    fun loadSoul(): String {
        val raw = if (scope.soulFile.exists()) scope.soulFile.readText(Charsets.UTF_8).trim() else ""
        return raw.ifBlank { HermesConstants.DEFAULT_SOUL }.take(HermesConstants.DEFAULT_CONTEXT_FILE_MAX_CHARS)
    }

    fun memoryStore(): BoundedMarkdownStore =
        BoundedMarkdownStore(scope.memoryFile, "MEMORY.md", config.memoryCharLimit)

    fun userStore(): BoundedMarkdownStore =
        BoundedMarkdownStore(scope.userFile, "USER.md", config.userCharLimit)

    fun buildSnapshot(
        sessionId: String,
        toolSchemaHash: String,
        skipContextFiles: Boolean = false,
        skipMemory: Boolean = false,
        customSystemOverride: String? = null,
    ): PromptCacheSnapshot {
        // Tier 1: STABLE (identity, tool behavior guidance, skills contract)
        val stable = buildString {
            appendLine(if (skipContextFiles) HermesConstants.DEFAULT_SOUL else loadSoul())
            appendLine()
            appendLine("## Core Operating Guidance")
            appendLine("- Execute tasks directly using available tools rather than speculating or describing hypothetical steps.")
            appendLine("- Verify file paths, command results, and extracted data before citing them.")
            appendLine("- Task-learned multi-step procedures belong in reusable skills (`skill_manage`); `MEMORY.md` is reserved for enduring cross-session facts and preferences.")
            appendLine("- Use `session_search` when the user references prior conversations before asking them to repeat context.")
            appendLine("- Never modify workspace files carelessly; rely on `file_patch` where localized edits suffice.")
        }.trim()

        // Tier 2: CONTEXT (custom system message + project context files in workspaceDir)
        val context = buildString {
            val sysMsg = (customSystemOverride ?: config.customSystemMessage).trim()
            if (sysMsg.isNotEmpty()) {
                appendLine("## Operator Instructions")
                appendLine(sysMsg)
                appendLine()
            }
            if (!skipContextFiles) {
                val contextCandidates = listOf("AGENTS.md", ".hermes.md", "CLAUDE.md")
                for (fname in contextCandidates) {
                    val f = File(scope.workspaceDir, fname)
                    if (f.exists() && f.isFile) {
                        val content = f.readText(Charsets.UTF_8).trim()
                            .take(HermesConstants.DEFAULT_CONTEXT_FILE_MAX_CHARS)
                        if (content.isNotEmpty()) {
                            appendLine("## Project Context: $fname")
                            appendLine(content)
                            appendLine()
                        }
                    }
                }
            }
        }.trim()

        // Tier 3: VOLATILE (skills index, MEMORY.md, USER.md, runtime environment block)
        val (skillsIndex, skillsFingerprint) = skillManager.renderCompactIndex()
        val memText = if (skipMemory) "" else memoryStore().read()
        val userText = if (skipMemory) "" else userStore().read()
        val timestamp = DateTimeFormatter.ISO_OFFSET_DATE_TIME
            .withZone(ZoneId.systemDefault())
            .format(Instant.now())

        val volatileBlock = buildString {
            appendLine("## Skills (mandatory)")
            appendLine("Before replying, scan `<available_skills>`. If one matches your task, call `skill_view(name)` to load its full instructions.")
            appendLine(skillsIndex)
            if (memText.isNotEmpty()) {
                appendLine()
                appendLine("## Persistent Memory (frozen at session start)")
                appendLine(memText)
            }
            if (userText.isNotEmpty()) {
                appendLine()
                appendLine("## User Profile (frozen at session start)")
                appendLine(userText)
            }
            appendLine()
            appendLine("# Hermes runtime environment")
            appendLine("Runtime: Serverless On-Device Android Harness")
            appendLine("Profile: ${scope.profileName}")
            appendLine("Session: $sessionId")
            appendLine("Session Start: $timestamp")
            appendLine("Model: ${config.providerId}/${config.model}")
            appendLine("Workspace: ${scope.workspaceDir.absolutePath}")
            append("<!-- hermes-runtime-end -->")
        }.trim()

        val fullPrompt = listOf(stable, context, volatileBlock)
            .filter { it.isNotEmpty() }
            .joinToString("\n\n")

        val hash = MessageDigest.getInstance("SHA-256")
            .digest(fullPrompt.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(16)

        return PromptCacheSnapshot(
            systemPrompt = fullPrompt,
            sha256PrefixHash = hash,
            skillsFingerprint = skillsFingerprint,
            toolSchemaHash = toolSchemaHash,
        )
    }

    /**
     * Port of `agent/skills_index_delta.py`:
     * If skills changed on disk mid-session, return a one-shot user-channel note instead of invalidating
     * the frozen system prompt cache prefix. Returns null when unchanged.
     */
    fun computeSkillsDeltaNote(frozenFingerprint: String, lastSentFingerprint: String): Pair<String, String>? {
        val (index, currentFp) = skillManager.renderCompactIndex()
        if (currentFp == frozenFingerprint || currentFp == lastSentFingerprint) {
            return null
        }
        val note = "[System notice — skills updated on disk since session start; keeping frozen prompt cache intact]\n$index"
        return note to currentFp
    }
}
