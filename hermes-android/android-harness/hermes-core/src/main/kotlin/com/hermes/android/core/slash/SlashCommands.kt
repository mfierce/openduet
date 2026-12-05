package com.hermes.android.core.slash

import com.hermes.android.core.approval.ApprovalGate
import com.hermes.android.core.approval.ApprovalMode
import com.hermes.android.core.compression.TokenEstimator
import com.hermes.android.core.loop.AIAgent
import com.hermes.android.core.memory.MemoryMerge
import com.hermes.android.core.model.StandingRule
import com.hermes.android.core.persistence.CronJobStore
import com.hermes.android.core.persistence.SessionStore
import com.hermes.android.core.persistence.TrajectoryExporter
import com.hermes.android.core.prompt.PromptBuilder
import com.hermes.android.core.scope.HermesConfig
import com.hermes.android.core.scope.ProfileManager
import com.hermes.android.core.scope.ProfileScope
import com.hermes.android.core.skills.SkillManager
import com.hermes.android.core.tools.CheckpointManager
import com.hermes.android.core.tools.ToolRegistry

data class SlashCommandSpec(
    val command: String,
    val summary: String,
    val usage: String,
)

sealed interface SlashCommandOutcome {
    data class Output(val markdown: String) : SlashCommandOutcome
    data class NewSessionCreated(val sessionId: String, val message: String) : SlashCommandOutcome
    data class ProfileSwitched(val profileName: String, val message: String) : SlashCommandOutcome
    data class ConfigUpdated(val updatedConfig: HermesConfig, val message: String) : SlashCommandOutcome
    data class ExportedFile(val path: String, val message: String) : SlashCommandOutcome
    data object StopRequested : SlashCommandOutcome
    data class SteerQueued(val text: String, val message: String) : SlashCommandOutcome
}

data class SlashCommandContext(
    val currentSessionId: String?,
    val scope: ProfileScope,
    val config: HermesConfig,
    val profileManager: ProfileManager,
    val sessionStore: SessionStore,
    val cronJobStore: CronJobStore,
    val skillManager: SkillManager,
    val toolRegistry: ToolRegistry,
    val approvalGate: ApprovalGate,
    val agent: AIAgent,
)

/**
 * Port of `hermes_cli/commands.py`: unified slash command registry shared across Android UI & headless harness.
 */
object SlashCommandRegistry {
    val specs: List<SlashCommandSpec> = listOf(
        SlashCommandSpec("/help", "List all slash commands and usage", "/help"),
        SlashCommandSpec("/new", "Start a fresh conversation with clean frozen prompt cache", "/new"),
        SlashCommandSpec("/status", "Inspect active profile, model, prompt cache hash, tokens, and store stats", "/status"),
        SlashCommandSpec("/model", "Switch active model (defers prompt rebuild until /new unless --now)", "/model <model-id>"),
        SlashCommandSpec("/profile", "Show or switch isolated profile", "/profile [name]"),
        SlashCommandSpec("/skills", "List installed skills or rebuild cache immediately with --now", "/skills [--now]"),
        SlashCommandSpec("/memory", "Inspect MEMORY.md and USER.md character usage and entries", "/memory"),
        SlashCommandSpec("/curate", "Deduplicate and compact MEMORY.md & USER.md with backup", "/curate"),
        SlashCommandSpec("/learn", "Review this chat and save durable facts to MEMORY.md / USER.md", "/learn"),
        SlashCommandSpec("/brief", "Generate an instant daily brief of projects, tasks, todos, and schedules", "/brief"),
        SlashCommandSpec("/projects", "List active Goals & Projects in this profile", "/projects"),
        SlashCommandSpec("/rules", "Manage standing approval rules (list | add <ALLOW|ASK|DENY> <pattern> | del <id>)", "/rules [list|add|del]"),
        SlashCommandSpec("/compress", "Run context compression on the current session now", "/compress"),
        SlashCommandSpec("/tools", "List active toolsets and loaded tools", "/tools"),
        SlashCommandSpec("/approval", "Get or set approval mode (FULL_ACCESS | YOLO | SMART | ASK)", "/approval [FULL_ACCESS|YOLO|SMART|ASK]"),
        SlashCommandSpec("/checkpoints", "List recent workspace file checkpoints or rollback by id", "/checkpoints [rollback <id>]"),
        SlashCommandSpec("/cron", "List scheduled autonomous jobs", "/cron"),
        SlashCommandSpec("/export", "Export current session as redacted ShareGPT JSONL", "/export"),
        SlashCommandSpec("/steer", "Queue a mid-turn steering instruction for the running agent", "/steer <instruction>"),
        SlashCommandSpec("/stop", "Cancel the active generation and save partial progress", "/stop"),
    )

    suspend fun execute(rawInput: String, ctx: SlashCommandContext): SlashCommandOutcome? {
        val trimmed = rawInput.trim()
        if (!trimmed.startsWith("/")) return null
        val parts = trimmed.split(Regex("\\s+"), limit = 2)
        val cmd = parts[0].lowercase()
        val arg = parts.getOrNull(1)?.trim().orEmpty()

        return when (cmd) {
            "/help" -> SlashCommandOutcome.Output(
                buildString {
                    appendLine("## Hermes Slash Commands")
                    for (s in specs) {
                        appendLine("- `${s.usage}` — ${s.summary}")
                    }
                }
            )

            "/new", "/clear" -> {
                val created = ctx.agent.getOrCreateSession(existingSessionId = null)
                SlashCommandOutcome.NewSessionCreated(
                    created.id,
                    "Started new session `${created.id.take(8)}` with frozen prompt cache `${created.systemPromptHash}`."
                )
            }

            "/status" -> {
                val s = ctx.currentSessionId?.let { ctx.sessionStore.getSession(it) }
                val msgs = if (s != null) ctx.sessionStore.listMessages(s.id) else emptyList()
                val estTokens = if (s != null) TokenEstimator.estimateConversationTokens(s.systemPromptSnapshot, msgs) else 0
                val stats = ctx.sessionStore.countStats(ctx.scope.profileName)
                val enabledTools = ctx.toolRegistry.listEnabled(ctx.config.enabledToolsets)
                SlashCommandOutcome.Output(
                    buildString {
                        appendLine("## Hermes Harness Status")
                        appendLine("- **Profile:** `${ctx.scope.profileName}` (`${ctx.scope.rootDir.absolutePath}`)")
                        appendLine("- **Provider / Model:** `${ctx.config.providerId}` / `${ctx.config.model}`")
                        appendLine("- **Approval Mode:** `${ctx.approvalGate.mode.name}`")
                        appendLine("- **Loaded Tools:** `${enabledTools.size}` across `${ctx.config.enabledToolsets.size}` toolsets")
                        if (s != null) {
                            appendLine("- **Session ID:** `${s.id}` (${msgs.size} messages, ~${estTokens} est. tokens)")
                            appendLine("- **Prompt Cache Hash:** `${s.systemPromptHash}` (compactions: ${s.compactionCount})")
                            appendLine("- **Usage:** in=${s.totalInputTokens}, out=${s.totalOutputTokens}, cacheRead=${s.cacheReadTokens}")
                        }
                        appendLine("- **SQLite Totals:** ${stats.sessionCount} sessions, ${stats.messageCount} messages, ${stats.cronJobCount} cron jobs, ${stats.checkpointCount} checkpoints")
                    }
                )
            }

            "/model" -> {
                if (arg.isBlank()) {
                    SlashCommandOutcome.Output("Current model: `${ctx.config.providerId}/${ctx.config.model}`. Usage: `/model <model-id>`")
                } else {
                    val updated = ctx.config.copy(model = arg)
                    ctx.profileManager.saveConfig(ctx.scope, updated)
                    ctx.agent.config = updated
                    SlashCommandOutcome.ConfigUpdated(updated, "Switched model to `${updated.providerId}/${updated.model}`.")
                }
            }

            "/profile" -> {
                if (arg.isBlank()) {
                    val profiles = ctx.profileManager.listProfiles().joinToString(", ") { "`$it`" }
                    SlashCommandOutcome.Output("Active profile: `${ctx.scope.profileName}`\nAvailable profiles: $profiles")
                } else {
                    SlashCommandOutcome.ProfileSwitched(ctx.profileManager.sanitizeName(arg), "Switching to profile `$arg`.")
                }
            }

            "/skills" -> {
                val now = arg.contains("--now")
                if (now && ctx.currentSessionId != null) {
                    val rebuilt = ctx.agent.getOrCreateSession(ctx.currentSessionId, forceRebuildPrompt = true)
                    SlashCommandOutcome.Output("Rebuilt frozen system prompt `--now` (`${rebuilt.systemPromptHash}`). Skills synced.")
                } else {
                    val skills = ctx.skillManager.listSkills()
                    SlashCommandOutcome.Output(
                        buildString {
                            appendLine("## Installed Skills (${skills.size})")
                            for (sk in skills) {
                                appendLine("- **${sk.meta.name}** (`${sk.meta.category}`) — ${sk.meta.description}")
                            }
                            appendLine("\nRun `/skills --now` to intentionally rebuild the active session's frozen prompt cache.")
                        }
                    )
                }
            }

            "/memory" -> {
                val pb = PromptBuilder(ctx.scope, ctx.config, ctx.skillManager)
                val (mLen, mCap) = pb.memoryStore().usage()
                val (uLen, uCap) = pb.userStore().usage()
                SlashCommandOutcome.Output(
                    buildString {
                        appendLine("## Persistent Memory (`MEMORY.md` $mLen/$mCap chars)")
                        appendLine(pb.memoryStore().read().ifBlank { "_(empty)_" })
                        appendLine()
                        appendLine("## User Profile (`USER.md` $uLen/$uCap chars)")
                        appendLine(pb.userStore().read().ifBlank { "_(empty)_" })
                    }
                )
            }

            "/compress" -> {
                val sid = ctx.currentSessionId
                    ?: return SlashCommandOutcome.Output("No active session to compress.")
                val res = ctx.agent.forceCompressSession(sid)
                if (res == null) {
                    SlashCommandOutcome.Output("Conversation does not have enough older turns to compress yet.")
                } else {
                    SlashCommandOutcome.Output(
                        "Compressed **${res.summarizedCount}** messages: ~${res.beforeTokens} -> ~${res.afterTokens} tokens" +
                            if (res.usedExtractiveFallback) " (offline extractive fallback)." else " (auxiliary summary)."
                    )
                }
            }

            "/tools" -> {
                val tools = ctx.toolRegistry.listEnabled(ctx.config.enabledToolsets)
                SlashCommandOutcome.Output(
                    buildString {
                        appendLine("## Enabled Tools (${tools.size})")
                        for (t in tools) {
                            appendLine("- `${t.name}` [${t.toolset}] — ${t.description.take(90)}")
                        }
                    }
                )
            }

            "/approval" -> {
                if (arg.isBlank()) {
                    SlashCommandOutcome.Output("Current approval mode: `${ctx.approvalGate.mode.name}`. Options: `FULL_ACCESS` (no prompts), `YOLO`, `SMART`, `ASK`.")
                } else {
                    val mode = runCatching { ApprovalMode.valueOf(arg.uppercase()) }.getOrNull()
                        ?: return SlashCommandOutcome.Output("Invalid mode `$arg`. Choose `FULL_ACCESS`, `YOLO`, `SMART`, or `ASK`.")
                    ctx.approvalGate.mode = mode
                    val updated = ctx.config.copy(approvalMode = mode.name)
                    ctx.profileManager.saveConfig(ctx.scope, updated)
                    SlashCommandOutcome.ConfigUpdated(updated, "Approval mode set to `${mode.name}`.")
                }
            }

            "/checkpoints" -> {
                if (arg.startsWith("rollback ")) {
                    val id = arg.removePrefix("rollback ").trim()
                    val res = CheckpointManager(ctx.scope, ctx.sessionStore).rollback(id)
                    SlashCommandOutcome.Output(res.getOrElse { "Rollback error: ${it.message}" })
                } else {
                    val cps = ctx.sessionStore.listCheckpoints(ctx.currentSessionId, 15)
                    if (cps.isEmpty()) {
                        SlashCommandOutcome.Output("No file checkpoints recorded yet.")
                    } else {
                        SlashCommandOutcome.Output(
                            buildString {
                                appendLine("## Recent Workspace Checkpoints")
                                for (c in cps) {
                                    appendLine("- `${c.id}` — `${c.relativePath}` (${c.toolName}, existed=${c.existedBefore})")
                                }
                                appendLine("\nRun `/checkpoints rollback <id>` to restore a file.")
                            }
                        )
                    }
                }
            }

            "/cron" -> {
                val jobs = ctx.cronJobStore.listJobs(ctx.scope.profileName)
                if (jobs.isEmpty()) {
                    SlashCommandOutcome.Output("No scheduled cron jobs in profile `${ctx.scope.profileName}`.")
                } else {
                    SlashCommandOutcome.Output(
                        buildString {
                            appendLine("## Scheduled Cron Jobs (${jobs.size})")
                            for (j in jobs) {
                                appendLine("- `${j.id}` **${j.name}** (`${j.cronExpression}`, enabled=${j.enabled})")
                            }
                        }
                    )
                }
            }

            "/export" -> {
                val sid = ctx.currentSessionId
                    ?: return SlashCommandOutcome.Output("No active session to export.")
                val s = ctx.sessionStore.getSession(sid)
                    ?: return SlashCommandOutcome.Output("Session `$sid` not found.")
                val msgs = ctx.sessionStore.listMessages(sid)
                val file = TrajectoryExporter.exportToFile(ctx.scope.exportsDir, s, msgs)
                SlashCommandOutcome.ExportedFile(file.absolutePath, "Exported redacted trajectory to `${file.name}`.")
            }

            "/steer" -> {
                if (arg.isBlank()) SlashCommandOutcome.Output("Usage: `/steer <instruction>`")
                else {
                    ctx.agent.steer(arg)
                    SlashCommandOutcome.SteerQueued(arg, "Queued mid-turn steer instruction.")
                }
            }

            "/stop" -> SlashCommandOutcome.StopRequested

            "/curate" -> {
                val pb = PromptBuilder(ctx.scope, ctx.config, ctx.skillManager)
                val ts = System.currentTimeMillis()
                ctx.scope.curatorBackupDir.mkdirs()
                val mBefore = pb.memoryStore().read()
                val uBefore = pb.userStore().read()
                if (mBefore.isNotEmpty()) java.io.File(ctx.scope.curatorBackupDir, "MEMORY-$ts.md").writeText(mBefore, Charsets.UTF_8)
                if (uBefore.isNotEmpty()) java.io.File(ctx.scope.curatorBackupDir, "USER-$ts.md").writeText(uBefore, Charsets.UTF_8)
                val (mAfter, _) = MemoryMerge.merge("", MemoryMerge.splitLines(mBefore), ctx.config.memoryCharLimit)
                val (uAfter, _) = MemoryMerge.merge("", MemoryMerge.splitLines(uBefore), ctx.config.userCharLimit)
                pb.memoryStore().write(mAfter)
                pb.userStore().write(uAfter)
                SlashCommandOutcome.Output(
                    "Curated persistent memory (backup saved): `MEMORY.md` ${mBefore.length}->${mAfter.length} chars, `USER.md` ${uBefore.length}->${uAfter.length} chars."
                )
            }

            "/projects" -> {
                val projects = ctx.sessionStore.listProjects(ctx.scope.profileName)
                val cards = ctx.sessionStore.listKanbanCards(ctx.scope.profileName)
                SlashCommandOutcome.Output(
                    buildString {
                        appendLine("## Goals & Projects (${projects.size})")
                        if (projects.isEmpty()) appendLine("_(none yet — ask Hermes to track a project or goal)_")
                        for (p in projects) {
                            appendLine("- **[${p.status.uppercase()}] ${p.name}** (`${p.id}`) — ${p.goal}")
                        }
                        appendLine("\n## Kanban Summary (${cards.size} cards)")
                        for (col in listOf("backlog", "todo", "doing", "done")) {
                            val n = cards.count { it.column == col }
                            appendLine("- `$col`: $n")
                        }
                    }
                )
            }

            "/rules" -> {
                val rules = ctx.sessionStore.listStandingRules(ctx.scope.profileName)
                when {
                    arg.isBlank() || arg.equals("list", true) -> SlashCommandOutcome.Output(
                        buildString {
                            appendLine("## Standing Approval Rules (${rules.size})")
                            if (rules.isEmpty()) appendLine("_(none — add with `/rules add ASK delete files`)_")
                            for (r in rules) {
                                appendLine("- `${r.id}` **[${r.decision}]** when action matches: _${r.actionPattern}_")
                            }
                        }
                    )
                    arg.lowercase().startsWith("add ") -> {
                        val rest = arg.substring(4).trim().split(Regex("\\s+"), limit = 2)
                        val dec = rest.getOrNull(0)?.uppercase()
                        val pat = rest.getOrNull(1)?.trim().orEmpty()
                        if (dec !in setOf("ALLOW", "ASK", "DENY") || pat.isBlank()) {
                            SlashCommandOutcome.Output("Usage: `/rules add <ALLOW|ASK|DENY> <action pattern>`")
                        } else {
                            val rule = StandingRule(profileName = ctx.scope.profileName, actionPattern = pat, decision = dec!!)
                            ctx.sessionStore.upsertStandingRule(rule)
                            SlashCommandOutcome.Output("Saved standing rule `${rule.id}`: **[$dec]** on `$pat`.")
                        }
                    }
                    arg.lowercase().startsWith("del ") || arg.lowercase().startsWith("delete ") -> {
                        val id = arg.substringAfter(' ').trim()
                        val ok = ctx.sessionStore.deleteStandingRule(id)
                        SlashCommandOutcome.Output(if (ok) "Deleted standing rule `$id`." else "Rule `$id` not found.")
                    }
                    else -> SlashCommandOutcome.Output("Usage: `/rules`, `/rules add <ALLOW|ASK|DENY> <pattern>`, or `/rules del <id>`.")
                }
            }

            "/brief" -> {
                val projects = ctx.sessionStore.listProjects(ctx.scope.profileName).filter { it.status == "active" }
                val cards = ctx.sessionStore.listKanbanCards(ctx.scope.profileName).filter { it.column != "done" }
                val todos = ctx.currentSessionId?.let { ctx.sessionStore.getTodos(it) }.orEmpty().filter { it.status != "done" }
                val jobs = ctx.cronJobStore.listJobs(ctx.scope.profileName).filter { it.enabled }
                val runs = ctx.cronJobStore.listRuns(ctx.scope.profileName, 5)
                SlashCommandOutcome.Output(
                    buildString {
                        appendLine("## Daily Brief — `${ctx.scope.profileName}`")
                        appendLine("### What Needs Focus")
                        if (todos.isEmpty() && cards.isEmpty() && projects.isEmpty()) {
                            appendLine("- All clear — no open checklist items, kanban cards, or active goals.")
                        } else {
                            projects.forEach { appendLine("- **Goal:** ${it.name} — ${it.goal}") }
                            cards.take(6).forEach { appendLine("- **Kanban [${it.column}]:** ${it.title}") }
                            todos.take(6).forEach { appendLine("- **Todo [${it.status}]:** ${it.title}") }
                        }
                        appendLine("\n### Scheduled Routines & Watches (${jobs.size} active)")
                        if (jobs.isEmpty()) appendLine("- No scheduled routines configured.")
                        else jobs.take(5).forEach {
                            val watchTag = if (it.monitorUrl.isNotBlank()) " · watching `${it.monitorUrl}`" else ""
                            appendLine("- **${it.name}** (`${it.cronExpression}`)$watchTag")
                        }
                        if (runs.isNotEmpty()) {
                            appendLine("\n### Recent Background Runs")
                            runs.forEach { appendLine("- **${it.jobName}** [${it.status}]: ${it.summary.lineSequence().firstOrNull().orEmpty().take(110)}") }
                        }
                    }
                )
            }

            else -> SlashCommandOutcome.Output("Unknown slash command `$cmd`. Try `/help`.")
        }
    }
}
