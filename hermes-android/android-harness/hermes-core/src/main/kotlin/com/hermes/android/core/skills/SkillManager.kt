package com.hermes.android.core.skills

import com.hermes.android.core.approval.PromptScanner
import java.io.File
import java.security.MessageDigest

data class SkillMeta(
    val name: String,
    val description: String,
    val category: String = "general",
    val tags: List<String> = emptyList(),
    val version: String = "1.0",
)

data class SkillEntry(
    val meta: SkillMeta,
    val body: String,
    val file: File,
    val updatedAt: Long,
)

/**
 * Port of `skills/AGENTS.md` + `tools/skills_tool.py` + `tools/skill_manager_tool.py`:
 * Progressive disclosure (compact index in frozen prompt, full SKILL.md on `skill_view`)
 * plus safe create/patch/delete with slug validation and `PromptScanner` security guard.
 */
object SkillFrontmatterParser {
    private val SLUG_REGEX = Regex("^[a-z0-9][a-z0-9_-]{1,62}$")

    fun isValidSlug(name: String): Boolean = SLUG_REGEX.matches(name)

    fun parse(raw: String, fallbackName: String): Pair<SkillMeta, String> {
        val normalized = raw.replace("\r\n", "\n")
        if (!normalized.startsWith("---\n")) {
            val firstLine = normalized.lineSequence().firstOrNull { it.isNotBlank() }?.trim('#', ' ') ?: "Custom skill"
            return SkillMeta(name = fallbackName, description = firstLine.take(160)) to normalized.trim()
        }
        val endIdx = normalized.indexOf("\n---\n", startIndex = 4)
        if (endIdx < 0) {
            return SkillMeta(name = fallbackName, description = "Custom skill") to normalized.trim()
        }
        val fmBlock = normalized.substring(4, endIdx)
        val body = normalized.substring(endIdx + 5).trim()
        var name = fallbackName
        var description = ""
        var category = "general"
        var version = "1.0"
        val tags = mutableListOf<String>()

        for (line in fmBlock.lines()) {
            val trimmed = line.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#")) continue
            val colon = trimmed.indexOf(':')
            if (colon <= 0) continue
            val key = trimmed.substring(0, colon).trim().lowercase()
            val value = trimmed.substring(colon + 1).trim().trim('"', '\'')
            when (key) {
                "name" -> if (value.isNotEmpty()) name = value
                "description" -> description = value
                "category" -> if (value.isNotEmpty()) category = value
                "version" -> if (value.isNotEmpty()) version = value
                "tags" -> {
                    value.trim('[', ']').split(',')
                        .map { it.trim().trim('"', '\'') }
                        .filter { it.isNotEmpty() }
                        .forEach { tags += it }
                }
            }
        }
        if (description.isBlank()) {
            description = body.lineSequence().firstOrNull { it.isNotBlank() }?.trim('#', ' ')?.take(140)
                ?: "Reusable Hermes skill"
        }
        return SkillMeta(name = name, description = description, category = category, tags = tags, version = version) to body
    }

    fun render(meta: SkillMeta, body: String): String {
        val tagsYaml = if (meta.tags.isEmpty()) "[]" else "[${meta.tags.joinToString(", ")}]"
        val safeDesc = meta.description.replace("\"", "'").replace("\n", " ").trim()
        return buildString {
            appendLine("---")
            appendLine("name: ${meta.name}")
            appendLine("description: \"$safeDesc\"")
            appendLine("category: ${meta.category}")
            appendLine("tags: $tagsYaml")
            appendLine("version: \"${meta.version}\"")
            appendLine("---")
            appendLine()
            appendLine(body.trim())
        }
    }
}

class SkillManager(private val skillsDir: File) {
    init {
        if (!skillsDir.exists()) skillsDir.mkdirs()
        seedDefaultsIfEmpty()
    }

    private fun seedDefaultsIfEmpty() {
        val existing = skillsDir.listFiles()?.any { it.isDirectory && File(it, "SKILL.md").exists() } == true
        if (existing) return

        createSkill(
            name = "android-workspace",
            description = "Conventions for reading, editing, testing, and verifying files in the on-device workspace",
            category = "development",
            tags = listOf("files", "checkpoints", "shell"),
            body = """
                # Android Workspace Skill
                1. Inspect existing directory contents with `file_list` before creating new files.
                2. Prefer `file_patch` over full rewrites when making targeted edits (`file_write`/`file_patch` create automatic checkpoints).
                3. After writing scripts or configs, verify contents with `file_read` or `terminal`.
                4. Never store secrets in workspace files.
            """.trimIndent()
        )
        createSkill(
            name = "skill-creator",
            description = "How and when to crystallize solved multi-step workflows into reusable SKILL.md procedures",
            category = "meta",
            tags = listOf("learning", "skills", "memory"),
            body = """
                # Creating Reusable Skills
                Create a skill with `skill_manage(action="create")` whenever you finish a non-trivial workflow (3+ steps)
                or discover a user preference for repeatable tasks:
                - Keep `name` as lowercase hyphen-case (e.g. `morning-brief-format`).
                - Write concise numbered steps, edge-case checks, and verification criteria.
                - Use `MEMORY.md` only for enduring personal/environment facts; put repeatable procedures here.
            """.trimIndent()
        )
        createSkill(
            name = "deep-research-brief",
            description = "Synthesize multi-source web research into structured, source-cited executive briefs",
            category = "research",
            tags = listOf("web_search", "web_fetch", "synthesis"),
            body = """
                # Deep Research Brief
                1. Run targeted `web_search` queries across distinct angles.
                2. Fetch primary pages via `web_fetch` rather than relying on snippets alone.
                3. Cross-check dates, numbers, and claims; explicitly cite URLs for every factual assertion.
                4. Present findings with Key Takeaways, Evidence Table, and Open Questions.
            """.trimIndent()
        )
    }

    fun listSkills(): List<SkillEntry> {
        if (!skillsDir.exists()) return emptyList()
        return skillsDir.listFiles()
            ?.filter { it.isDirectory && !it.name.startsWith(".") }
            ?.sortedBy { it.name }
            ?.mapNotNull { dir ->
                val md = File(dir, "SKILL.md")
                if (!md.exists()) return@mapNotNull null
                val raw = md.readText(Charsets.UTF_8)
                val (meta, body) = SkillFrontmatterParser.parse(raw, dir.name)
                SkillEntry(meta = meta.copy(name = dir.name), body = body, file = md, updatedAt = md.lastModified())
            }
            ?: emptyList()
    }

    fun viewSkill(name: String): SkillEntry? {
        if (!SkillFrontmatterParser.isValidSlug(name)) return null
        val file = File(File(skillsDir, name), "SKILL.md")
        if (!file.exists()) return null
        val (meta, body) = SkillFrontmatterParser.parse(file.readText(Charsets.UTF_8), name)
        return SkillEntry(meta = meta.copy(name = name), body = body, file = file, updatedAt = file.lastModified())
    }

    fun createSkill(
        name: String,
        description: String,
        body: String,
        category: String = "general",
        tags: List<String> = emptyList(),
    ): Result<SkillEntry> {
        val slug = name.trim().lowercase()
        if (!SkillFrontmatterParser.isValidSlug(slug)) {
            return Result.failure(IllegalArgumentException("Invalid skill slug '$name'. Use lowercase a-z, 0-9, '-' or '_' (2-63 chars)."))
        }
        val rendered = SkillFrontmatterParser.render(
            SkillMeta(name = slug, description = description, category = category, tags = tags),
            body
        )
        val scan = PromptScanner.scan(rendered)
        if (!scan.safe) {
            return Result.failure(SecurityException("Skill rejected by PromptScanner: ${scan.findings.joinToString("; ")}"))
        }
        val dir = File(skillsDir, slug).apply { mkdirs() }
        val file = File(dir, "SKILL.md")
        file.writeText(rendered, Charsets.UTF_8)
        return Result.success(SkillEntry(SkillFrontmatterParser.parse(rendered, slug).first, body.trim(), file, file.lastModified()))
    }

    fun patchSkill(name: String, target: String, replacement: String): Result<SkillEntry> {
        val existing = viewSkill(name)
            ?: return Result.failure(IllegalArgumentException("Skill '$name' not found."))
        val raw = existing.file.readText(Charsets.UTF_8)
        if (!raw.contains(target)) {
            return Result.failure(IllegalArgumentException("Target snippet not found in skill '$name'."))
        }
        val updated = raw.replaceFirst(target, replacement)
        val scan = PromptScanner.scan(updated)
        if (!scan.safe) {
            return Result.failure(SecurityException("Patched skill rejected by PromptScanner: ${scan.findings.joinToString("; ")}"))
        }
        existing.file.writeText(updated, Charsets.UTF_8)
        val (meta, body) = SkillFrontmatterParser.parse(updated, name)
        return Result.success(SkillEntry(meta, body, existing.file, existing.file.lastModified()))
    }

    fun deleteSkill(name: String): Boolean {
        if (!SkillFrontmatterParser.isValidSlug(name)) return false
        val dir = File(skillsDir, name)
        if (!dir.exists()) return false
        // Archive before deletion into `.archive/<slug>-<ts>` so accidental deletes are recoverable
        runCatching {
            val archiveRoot = File(skillsDir, ".archive").apply { mkdirs() }
            dir.copyRecursively(File(archiveRoot, "${name}-${System.currentTimeMillis()}"), overwrite = true)
        }
        return dir.deleteRecursively()
    }

    fun recordUsage(name: String, usageFile: File = File(skillsDir, ".usage.json")) {
        runCatching {
            val existing = readUsageCounts(usageFile).toMutableMap()
            existing[name] = (existing[name] ?: 0) + 1
            val jsonLines = existing.entries.joinToString(",\n") { (k, v) -> "  \"$k\": $v" }
            usageFile.parentFile?.mkdirs()
            usageFile.writeText("{\n$jsonLines\n}\n", Charsets.UTF_8)
        }
    }

    fun readUsageCounts(usageFile: File = File(skillsDir, ".usage.json")): Map<String, Int> {
        if (!usageFile.isFile) return emptyMap()
        return runCatching {
            Regex("\"([a-z0-9_-]+)\"\\s*:\\s*(\\d+)")
                .findAll(usageFile.readText(Charsets.UTF_8))
                .associate { it.groupValues[1] to (it.groupValues[2].toIntOrNull() ?: 0) }
        }.getOrDefault(emptyMap())
    }

    /**
     * Compact XML-like `<available_skills>` index for system prompt stable/volatile layout.
     */
    fun renderCompactIndex(): Pair<String, String> {
        val skills = listSkills()
        val body = if (skills.isEmpty()) {
            "<available_skills>\n  (none installed)\n</available_skills>"
        } else {
            buildString {
                appendLine("<available_skills>")
                for ((cat, items) in skills.groupBy { it.meta.category }.toSortedMap()) {
                    appendLine("  $cat:")
                    for (s in items) {
                        appendLine("    - ${s.meta.name}: ${s.meta.description}")
                    }
                }
                append("</available_skills>")
            }
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(body.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(16)
        return body to digest
    }
}
