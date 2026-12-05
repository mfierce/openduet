package com.hermes.android.core.memory

import com.hermes.android.core.model.Message
import com.hermes.android.core.model.MessageRole
import com.hermes.android.core.prompt.BoundedMarkdownStore
import com.hermes.android.core.scope.HermesConfig
import com.hermes.android.core.scope.ProfileScope
import com.hermes.android.core.skills.SkillManager

/**
 * Port of `agent/background_review.py` scaled to one auxiliary call: after a turn, ask a cheap
 * side model whether anything in the conversation belongs in MEMORY.md / USER.md / a new skill,
 * then merge the accepted lines with dedupe and oldest-first eviction so the stores stay bounded.
 *
 * The main conversation is never touched: writes land in the markdown stores and are picked up by
 * the next prompt build, which is what keeps the frozen system prompt (and its KV cache) intact.
 */
object MemoryMerge {
    fun normalize(line: String): String =
        line.lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun tokens(line: String): Set<String> =
        normalize(line).split(" ").filter { it.length > 2 }.toSet()

    fun isDuplicate(candidate: String, existingLines: List<String>): Boolean {
        val normalized = normalize(candidate)
        if (normalized.isBlank()) return true
        val candidateTokens = tokens(candidate)
        if (candidateTokens.isEmpty()) return true
        return existingLines.any { line ->
            val known = normalize(line)
            if (known.isBlank()) return@any false
            if (known.contains(normalized) || normalized.contains(known)) return@any true
            val knownTokens = tokens(line)
            if (knownTokens.isEmpty()) return@any false
            val overlap = candidateTokens.intersect(knownTokens).size.toDouble() /
                candidateTokens.union(knownTokens).size.toDouble()
            overlap >= 0.75
        }
    }

    fun splitLines(content: String): List<String> =
        content.lines().map { it.trim() }.filter { it.isNotEmpty() }

    /**
     * Merge accepted entries into the store body, newest last. When the cap is exceeded the oldest
     * lines are dropped first so the freshest knowledge survives (reference curator behaviour).
     */
    fun merge(existing: String, incoming: List<String>, charLimit: Int): Pair<String, List<String>> {
        val lines = splitLines(existing).toMutableList()
        val accepted = mutableListOf<String>()
        for (raw in incoming) {
            val entry = raw.trim().let { if (it.startsWith("- ")) it else "- $it" }
            if (isDuplicate(entry, lines)) continue
            lines += entry
            accepted += entry
            while (renderBlock(lines).length > charLimit && lines.isNotEmpty()) lines.removeAt(0)
        }
        return renderBlock(lines) to accepted
    }

    private fun renderBlock(lines: List<String>): String = lines.joinToString("\n").trim()
}

class BackgroundReview(
    private val scope: ProfileScope,
    private val config: HermesConfig,
    private val memory: BoundedMarkdownStore,
    private val user: BoundedMarkdownStore,
    private val skills: SkillManager,
    private val llm: suspend (system: String, user: String) -> String?,
) {
    data class Outcome(
        val memoryAdded: List<String> = emptyList(),
        val userAdded: List<String> = emptyList(),
        val skillCreated: String? = null,
        val error: String? = null,
    ) {
        val changed: Boolean get() = memoryAdded.isNotEmpty() || userAdded.isNotEmpty() || skillCreated != null

        fun summary(): String = buildString {
            val parts = mutableListOf<String>()
            if (memoryAdded.isNotEmpty()) parts += "${memoryAdded.size} memory entr${if (memoryAdded.size == 1) "y" else "ies"}"
            if (userAdded.isNotEmpty()) parts += "${userAdded.size} user fact${if (userAdded.size == 1) "" else "s"}"
            if (skillCreated != null) parts += "skill `$skillCreated`"
            append(if (parts.isEmpty()) "Nothing new worth remembering." else "Learned " + parts.joinToString(", ") + ".")
        }
    }

    private val transcriptCap = 14_000

    suspend fun review(messages: List<Message>, userTurns: Int): Outcome {
        val wantSkill = config.skillReviewInterval > 0 && userTurns % config.skillReviewInterval == 0
        val raw = llm(SYSTEM_PROMPT, buildPrompt(messages))
            ?: return Outcome(error = "Background review skipped: no auxiliary model response.")
        val parsed = parse(raw)

        val (memoryBody, memoryAccepted) = MemoryMerge.merge(memory.read(), parsed.memory, config.memoryCharLimit)
        val memoryResult = if (memoryAccepted.isEmpty()) null else memory.write(memoryBody)
        val (userBody, userAccepted) = MemoryMerge.merge(user.read(), parsed.user, config.userCharLimit)
        val userResult = if (userAccepted.isEmpty()) null else user.write(userBody)

        var createdSkill: String? = null
        if (wantSkill) {
            val draft = parsed.skill
            if (draft != null && skills.viewSkill(draft.first) == null) {
                val body = draft.third
                if (skills.createSkill(draft.first, draft.second, body, category = "learned").isSuccess) {
                    createdSkill = draft.first
                }
            }
        }

        val failure = memoryResult?.exceptionOrNull()?.message ?: userResult?.exceptionOrNull()?.message
        return Outcome(
            memoryAdded = if (memoryResult?.isSuccess == true) memoryAccepted else emptyList(),
            userAdded = if (userResult?.isSuccess == true) userAccepted else emptyList(),
            skillCreated = createdSkill,
            error = failure,
        )
    }

    data class Parsed(
        val memory: List<String> = emptyList(),
        val user: List<String> = emptyList(),
        val skill: Triple<String, String, String>? = null,
    )

    private fun buildPrompt(messages: List<Message>): String {
        val transcript = buildString {
            for (m in messages.filter { it.role == MessageRole.USER || it.role == MessageRole.ASSISTANT }) {
                val text = m.content.trim()
                if (text.isEmpty()) continue
                append(if (m.role == MessageRole.USER) "USER: " else "ASSISTANT: ")
                append(text.take(1_400))
                append("\n\n")
                if (length > transcriptCap) break
            }
        }.takeLast(transcriptCap)

        return buildString {
            appendLine("Existing MEMORY.md:")
            appendLine(memory.read().ifBlank { "(empty)" }.take(2_000))
            appendLine()
            appendLine("Existing USER.md:")
            appendLine(user.read().ifBlank { "(empty)" }.take(1_200))
            appendLine()
            appendLine("Conversation excerpt:")
            appendLine(transcript)
        }
    }

    fun parse(raw: String): Parsed {
        val memoryLines = mutableListOf<String>()
        val userLines = mutableListOf<String>()
        var skill: Triple<String, String, String>? = null
        for (line in raw.lines()) {
            val trimmed = line.trim().trimStart('-', '*', '+', ' ').trim()
            if (trimmed.isEmpty()) continue
            val upper = trimmed.uppercase()
            when {
                upper.startsWith("MEMORY:") -> memoryLines += clean(trimmed.substringAfter(":"))
                upper.startsWith("USER:") -> userLines += clean(trimmed.substringAfter(":"))
                upper.startsWith("SKILL:") -> skill = parseSkill(trimmed.substringAfter(":")) ?: skill
            }
        }
        return Parsed(memoryLines.filter { it.isNotBlank() }, userLines.filter { it.isNotBlank() }, skill)
    }

    private fun clean(text: String): String =
        text.trim().trimStart('-', '*', '+', ' ').trim().take(300)

    private fun parseSkill(text: String): Triple<String, String, String>? {
        val parts = text.split("::").map { it.trim() }
        if (parts.size < 2) return null
        val slug = parts[0].lowercase().replace(Regex("[^a-z0-9_-]"), "-").trim('-')
        if (slug.length < 2) return null
        val description = parts[1].take(200)
        val body = parts.getOrNull(2)?.takeIf { it.isNotBlank() }
            ?: "## When to use\n\nSave this once a repeatable procedure shows up again.\n\n## Steps\n\n1. Fill in the steps the transcript used.\n"
        return Triple(slug, description, body)
    }

    companion object {
        val SYSTEM_PROMPT: String = """
You are Hermes's background memory reviewer. A turn just finished; decide what is worth keeping.

Reply with at most 4 bullet lines, each starting with one of these prefixes:
- `MEMORY:` a durable project/environment fact (paths, stack choices, conventions, gotchas).
- `USER:` a durable fact about the person (name, role, language, preferences, working hours).
- `SKILL:` only when the transcript shows a repeatable multi-step procedure, formatted as
  `SKILL: slug :: one-line description :: short markdown body with When to use and Steps`.

Rules: never repeat what the existing files already say; skip transient task chatter,
one-off file contents, secrets, API keys and anything the user asked to forget.
If nothing qualifies, reply exactly `NONE`. Never explain, never add prose outside the bullets.
""".trimIndent()
    }
}