package com.hermes.android.core.tools

import com.hermes.android.core.approval.OutgoingSecretGuard
import com.hermes.android.core.memory.MemoryMerge
import com.hermes.android.core.model.ClarifyQuestion
import com.hermes.android.core.model.ClarifyRequest
import com.hermes.android.core.model.KanbanCard
import com.hermes.android.core.model.ProjectRecord
import com.hermes.android.core.model.SharedArtifact
import com.hermes.android.core.model.TodoItem
import com.hermes.android.core.model.TurnEvent
import com.hermes.android.core.scope.HermesConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.diff.DiffFormatter
import org.eclipse.jgit.util.io.DisabledOutputStream
import org.mozilla.javascript.BaseFunction
import org.mozilla.javascript.ClassShutter
import org.mozilla.javascript.Context
import org.mozilla.javascript.ContextFactory
import org.mozilla.javascript.EvaluatorException
import org.mozilla.javascript.Scriptable
import org.mozilla.javascript.ScriptableObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID

/**
 * Toolsets that the Android harness advertised but did not ship (`code_execution`, `git`,
 * `vision`, `kanban`, `catalog`). Each one is a real implementation, not a stub:
 * - code_execution: sandboxed Rhino JS with workspace file helpers and an instruction budget.
 * - git: JGit status / diff / log / commit / init against the profile workspace.
 * - vision: header-level image inspection (PNG/JPEG/GIF/WEBP) for attachments and screenshots.
 * - kanban: a durable JSON board (backlog/todo/doing/done) scoped to the profile.
 * - catalog: keyword search across enabled tools, installed skills and workspace docs.
 */
object ExtraTools {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    fun all(): List<ToolDefinition> = listOf(
        codeExec(),
        gitStatus(),
        gitDiff(),
        gitLog(),
        gitCommit(),
        gitInit(),
        visionAnalyze(),
        kanbanManage(),
        projectManage(),
        catalogSearch(),
        clarifyTool(),
        suggestRepliesTool(),
        requestApprovalTool(),
        makeArtifactTool(),
        shareFileTool(),
        messageProfileTool(),
        startBackgroundTaskTool(),
        memoryCurateTool(),
    )

    private fun schema(props: Map<String, JsonObject>, required: List<String> = emptyList()): JsonObject =
        buildJsonObject {
            put("type", "object")
            put("properties", buildJsonObject { for ((k, v) in props) put(k, v) })
            if (required.isNotEmpty()) {
                put("required", buildJsonArray { required.forEach { add(JsonPrimitive(it)) } })
            }
        }

    private fun strProp(desc: String) = buildJsonObject { put("type", "string"); put("description", desc) }
    private fun intProp(desc: String) = buildJsonObject { put("type", "integer"); put("description", desc) }
    private fun boolProp(desc: String) = buildJsonObject { put("type", "boolean"); put("description", desc) }

    // ---------------------------------------------------------------- code_execution

    private val jsFactory by lazy {
        object : ContextFactory() {
            override fun makeContext(): Context {
                val cx = super.makeContext()
                cx.optimizationLevel = -1
                cx.setClassShutter(ClassShutter { false })
                cx.setGenerateObserverCount(true)
                cx.setInstructionObserverThreshold(4_000_000)
                cx.languageVersion = Context.VERSION_ES6
                return cx
            }

            override fun observeInstructionCount(cx: Context, instructionCount: Int) {
                throw EvaluatorException("Script exceeded its instruction budget - looks like an infinite loop.")
            }
        }
    }

    private fun codeExec() = ToolDefinition(
        name = "code_exec",
        description = "Run a JavaScript snippet on-device (Rhino, no DOM/Node). Sandboxed to the workspace with print(), readFile(path), writeFile(path, text), listFiles(path) and exists(path) helpers. Returns printed output plus the value of the last expression.",
        toolset = "code_execution",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "code" to strProp("JavaScript source to evaluate"),
                "timeout_seconds" to intProp("Wall-clock budget in seconds (default 20, max 60)"),
            ),
            required = listOf("code"),
        ),
        execute = { args, ctx ->
            val code = args["code"]?.jsonPrimitive?.contentOrNull.orEmpty()
            if (code.isBlank()) return@ToolDefinition """{"ok":false,"error":"code is required."}"""
            val budget = (args["timeout_seconds"]?.jsonPrimitive?.intOrNull ?: 20).coerceIn(1, 60)
            val workspace = ctx.scope.workspaceDir
            val dir = Dispatchers.Default
            val result = withContext(dir) { runJs(code, workspace, ctx, budget) }
            result.toString()
        },
    )

    private fun runJs(code: String, workspace: File, ctx: ToolExecutionContext, budgetSeconds: Int): JsonObject {
        val printed = StringBuilder()
        var outcome: JsonObject? = null
        val worker = Thread {
            val cx = jsFactory.enterContext()
            try {
                val scope = cx.initStandardObjects()
                val resolve = { raw: String -> ctx.checkpointManager.resolveWorkspacePath(raw) }
                fun argText(args: Array<Any?>?, index: Int): String =
                    if (args != null && args.size > index) Context.toString(args[index]) else ""

                ScriptableObject.putProperty(scope, "print", object : BaseFunction() {
                    override fun call(cx: Context, s: Scriptable, thisObj: Scriptable?, a: Array<Any?>?): Any? {
                        printed.append(a?.joinToString(" ") { Context.toString(it) }.orEmpty()).append('\n')
                        return Context.getUndefinedValue()
                    }
                })
                ScriptableObject.putProperty(scope, "readFile", object : BaseFunction() {
                    override fun call(cx: Context, s: Scriptable, thisObj: Scriptable?, a: Array<Any?>?): Any? {
                        val target = resolve(argText(a, 0)) ?: throw EvaluatorException("Path escapes workspace: ${argText(a, 0)}")
                        if (!target.isFile) throw EvaluatorException("Not a file: ${argText(a, 0)}")
                        return target.readText(Charsets.UTF_8)
                    }
                })
                ScriptableObject.putProperty(scope, "writeFile", object : BaseFunction() {
                    override fun call(cx: Context, s: Scriptable, thisObj: Scriptable?, a: Array<Any?>?): Any? {
                        val raw = argText(a, 0)
                        val target = resolve(raw) ?: throw EvaluatorException("Path escapes workspace: $raw")
                        ctx.checkpointManager.snapshotBeforeWrite(ctx.sessionId, raw, "code_exec")
                        target.parentFile?.mkdirs()
                        target.writeText(argText(a, 1), Charsets.UTF_8)
                        return target.length()
                    }
                })
                ScriptableObject.putProperty(scope, "listFiles", object : BaseFunction() {
                    override fun call(cx: Context, s: Scriptable, thisObj: Scriptable?, a: Array<Any?>?): Any? {
                        val raw = if (a == null || a.isEmpty()) "." else argText(a, 0)
                        val dir = resolve(raw) ?: throw EvaluatorException("Path escapes workspace: $raw")
                        val names = dir.listFiles()?.sortedBy { it.name }?.map { if (it.isDirectory) it.name + "/" else it.name }
                            ?: emptyList()
                        return cx.newArray(scope, names.toTypedArray())
                    }
                })
                val consoleLog = object : BaseFunction() {
                    override fun call(cx: Context, s: Scriptable, thisObj: Scriptable?, a: Array<Any?>?): Any? {
                        printed.append(a?.joinToString(" ") { Context.toString(it) }.orEmpty()).append('\n')
                        return Context.getUndefinedValue()
                    }
                }
                val console = cx.newObject(scope).also { obj ->
                    ScriptableObject.putProperty(obj, "log", consoleLog)
                    ScriptableObject.putProperty(obj, "info", consoleLog)
                    ScriptableObject.putProperty(obj, "warn", consoleLog)
                    ScriptableObject.putProperty(obj, "error", consoleLog)
                    ScriptableObject.putProperty(obj, "debug", consoleLog)
                }
                ScriptableObject.putProperty(scope, "console", console)
                ScriptableObject.putProperty(scope, "exists", object : BaseFunction() {
                    override fun call(cx: Context, s: Scriptable, thisObj: Scriptable?, a: Array<Any?>?): Any? {
                        return resolve(argText(a, 0))?.exists() == true
                    }
                })

                val evaluated = cx.evaluateString(scope, code, "hermes-snippet.js", 1, null)
                // Models often submit an IIFE-shaped arrow function; run it instead of echoing its source.
                val value = if (evaluated is org.mozilla.javascript.Function) {
                    evaluated.call(cx, scope, scope, emptyArray())
                } else {
                    evaluated
                }
                outcome = buildJsonObject {
                    put("ok", true)
                    put("result", Context.toString(value))
                    put("stdout", printed.toString().take(HermesConstants.MAX_TOOL_OUTPUT_CHARS))
                }
            } catch (t: Throwable) {
                outcome = buildJsonObject {
                    put("ok", false)
                    put("error", (t.message ?: t.javaClass.simpleName).take(600))
                    put("stdout", printed.toString().take(HermesConstants.MAX_TOOL_OUTPUT_CHARS))
                }
            } finally {
                Context.exit()
            }
        }
        worker.isDaemon = true
        worker.start()
        worker.join(budgetSeconds * 1000L)
        if (worker.isAlive) {
            return buildJsonObject {
                put("ok", false)
                put("error", "Script exceeded the ${budgetSeconds}s wall-clock budget and was abandoned.")
                put("stdout", printed.toString().take(HermesConstants.MAX_TOOL_OUTPUT_CHARS))
            }
        }
        return outcome ?: buildJsonObject { put("ok", false); put("error", "Script produced no result.") }
    }

    // ---------------------------------------------------------------- git

    private fun gitResult(workspace: File, block: (Git) -> JsonObject): String = try {
        Git.open(workspace).use { git -> block(git).toString() }
    } catch (t: Throwable) {
        buildJsonObject {
            put("ok", false)
            put("error", (t.message ?: t.javaClass.simpleName).take(400))
            put("hint", "If this workspace has no repository yet, call git_init first.")
        }.toString()
    }

    private fun gitStatus() = ToolDefinition(
        name = "git_status",
        description = "Show git branch and working-tree status (staged, modified, untracked, deleted) for the profile workspace.",
        toolset = "git",
        isReadOnly = true,
        parameters = schema(emptyMap()),
        execute = { _, ctx ->
            gitResult(ctx.scope.workspaceDir) { git ->
                val st = git.status().call()
                buildJsonObject {
                    put("ok", true)
                    put("branch", runCatching { git.repository.branch }.getOrDefault("(detached)"))
                    put("staged", JsonArray(st.added.sorted().map { JsonPrimitive(it) }))
                    put("modified", JsonArray(st.modified.sorted().map { JsonPrimitive(it) }))
                    put("untracked", JsonArray(st.untracked.sorted().map { JsonPrimitive(it) }))
                    put("deleted", JsonArray(st.missing.sorted().map { JsonPrimitive(it) }))
                    put("conflicting", JsonArray(st.conflicting.sorted().map { JsonPrimitive(it) }))
                    put("clean", st.isClean)
                }
            }
        },
    )

    private fun gitDiff() = ToolDefinition(
        name = "git_diff",
        description = "Render a unified diff of unstaged changes (or staged when staged=true), capped for readability.",
        toolset = "git",
        isReadOnly = true,
        parameters = schema(
            mapOf(
                "staged" to boolProp("Show the index diff instead of the working tree"),
                "path" to strProp("Optional single path filter"),
            ),
        ),
        execute = { args, ctx ->
            val staged = args["staged"]?.jsonPrimitive?.contentOrNull?.toBoolean() ?: false
            val path = args["path"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
            gitResult(ctx.scope.workspaceDir) { git ->
                val buffer = ByteArrayOutputStream()
                val cmd = git.diff().setCached(staged).setOutputStream(buffer)
                if (path != null) cmd.setPathFilter(org.eclipse.jgit.treewalk.filter.PathFilter.create(path))
                val entries = cmd.call()
                buildJsonObject {
                    put("ok", true)
                    put("files_changed", entries.size)
                    put("patch", buffer.toString("UTF-8").take(HermesConstants.MAX_TOOL_OUTPUT_CHARS))
                }
            }
        },
    )

    private fun gitLog() = ToolDefinition(
        name = "git_log",
        description = "List recent commits (hash, author, timestamp, subject).",
        toolset = "git",
        isReadOnly = true,
        parameters = schema(mapOf("max_count" to intProp("How many commits to return (default 15, max 100)"))),
        execute = { args, ctx ->
            val max = (args["max_count"]?.jsonPrimitive?.intOrNull ?: 15).coerceIn(1, 100)
            gitResult(ctx.scope.workspaceDir) { git ->
                val commits = git.log().setMaxCount(max).call().toList()
                buildJsonObject {
                    put("ok", true)
                    put("commits", buildJsonArray {
                        commits.forEach { c ->
                            add(buildJsonObject {
                                put("hash", c.name.take(10))
                                put("subject", c.shortMessage ?: "")
                                put("author", c.authorIdent.name)
                                put("committed_at", c.commitTime.toLong() * 1000L)
                            })
                        }
                    })
                }
            }
        },
    )

    private fun gitCommit() = ToolDefinition(
        name = "git_commit",
        description = "Stage every change in the workspace and create a commit with the given message.",
        toolset = "git",
        isReadOnly = false,
        parameters = schema(mapOf("message" to strProp("Commit message")), required = listOf("message")),
        execute = { args, ctx ->
            val message = args["message"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()
            if (message.isBlank()) {
                """{"ok":false,"error":"message is required."}"""
            } else {
                gitResult(ctx.scope.workspaceDir) { git ->
                    git.add().addFilepattern(".").call()
                    git.add().addFilepattern(".").setUpdate(true).call()
                    val ident = org.eclipse.jgit.lib.PersonIdent("Hermes Android", "hermes@android.local")
                    val commit = git.commit().setMessage(message).setAuthor(ident).setCommitter(ident).call()
                    buildJsonObject {
                        put("ok", true)
                        put("hash", commit.name.take(10))
                        put("message", commit.shortMessage ?: message)
                    }
                }
            }
        },
    )

    private fun gitInit() = ToolDefinition(
        name = "git_init",
        description = "Initialise a git repository in the profile workspace (no-op when one already exists).",
        toolset = "git",
        isReadOnly = false,
        parameters = schema(emptyMap()),
        execute = { _, ctx ->
            val workspace = ctx.scope.workspaceDir
            val existing = runCatching { Git.open(workspace).use { true } }.getOrDefault(false)
            if (existing) {
                """{"ok":true,"already_initialised":true}"""
            } else {
                runCatching {
                    Git.init().setDirectory(workspace).call().use { }
                    val ignore = File(workspace, ".gitignore")
                    if (!ignore.exists()) ignore.writeText("*.log\n.hermes/\n", Charsets.UTF_8)
                    """{"ok":true,"initialised":true}"""
                }.getOrElse { """{"ok":false,"error":"Failed to init git: ${it.javaClass.simpleName}"}""" }
            }
        },
    )

    // ---------------------------------------------------------------- vision

    private fun visionAnalyze() = ToolDefinition(
        name = "vision_analyze",
        description = "Inspect an image in the workspace: real pixel dimensions, format, byte size and aspect ratio. Returns metadata only - the model never receives pixels from this tool.",
        toolset = "vision",
        isReadOnly = true,
        parameters = schema(
            mapOf("path" to strProp("Relative path of the image inside the workspace")),
            required = listOf("path"),
        ),
        execute = { args, ctx ->
            val rel = args["path"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val target = ctx.checkpointManager.resolveWorkspacePath(rel)
            when {
                target == null -> """{"ok":false,"error":"Path escapes sandboxed workspace."}"""
                !target.isFile -> """{"ok":false,"error":"Image not found: $rel"}"""
                else -> {
                    val bytes = target.readBytes()
                    val info = ImageHeader.describe(bytes)
                    buildJsonObject {
                        put("ok", info != null)
                        if (info == null) {
                            put("error", "Unrecognised image format (expected PNG, JPEG, GIF or WEBP).")
                        } else {
                            put("path", rel)
                            put("format", info.first)
                            put("width", info.second)
                            put("height", info.third)
                            put("bytes", bytes.size)
                            put("megapixels", String.format(java.util.Locale.US, "%.2f", info.second * info.third / 1_000_000.0))
                            put("hint", "Metadata only: attach the image in the composer when the model needs the pixels.")
                        }
                    }.toString()
                }
            }
        },
    )

    internal object ImageHeader {
        fun describe(b: ByteArray): Triple<String, Int, Int>? {
            if (b.size > 24 && b[0] == 0x89.toByte() && b[1] == 0x50.toByte() && b[2] == 0x4E.toByte() && b[3] == 0x47.toByte()) {
                return Triple("PNG", beInt(b, 16), beInt(b, 20))
            }
            if (b.size > 10 && b[0] == 0xFF.toByte() && b[1] == 0xD8.toByte()) {
                var i = 2
                while (i + 9 < b.size) {
                    if (b[i] != 0xFF.toByte()) { i++; continue }
                    val marker = b[i + 1].toInt() and 0xFF
                    if (marker == 0xD8 || marker == 0xD9 || marker in 0xD0..0xD7) { i += 2; continue }
                    val len = ((b[i + 2].toInt() and 0xFF) shl 8) or (b[i + 3].toInt() and 0xFF)
                    if (marker in 0xC0..0xCF && marker != 0xC4 && marker != 0xC8 && marker != 0xCC) {
                        val h = ((b[i + 5].toInt() and 0xFF) shl 8) or (b[i + 6].toInt() and 0xFF)
                        val w = ((b[i + 7].toInt() and 0xFF) shl 8) or (b[i + 8].toInt() and 0xFF)
                        return Triple("JPEG", w, h)
                    }
                    i += 2 + len
                }
                return null
            }
            if (b.size > 10 && b[0] == 0x47.toByte() && b[1] == 0x49.toByte() && b[2] == 0x46.toByte()) {
                val w = (b[6].toInt() and 0xFF) or ((b[7].toInt() and 0xFF) shl 8)
                val h = (b[8].toInt() and 0xFF) or ((b[9].toInt() and 0xFF) shl 8)
                return Triple("GIF", w, h)
            }
            if (b.size > 30 && b[0] == 0x52.toByte() && b[8] == 0x57.toByte() && b[9] == 0x45.toByte() && b[10] == 0x42.toByte() && b[11] == 0x50.toByte()) {
                if (b[12] == 0x56.toByte() && b[13] == 0x50.toByte() && b[14] == 0x38.toByte() && b[15] == 0x58.toByte()) {
                    val w = 1 + ((b[24].toInt() and 0xFF) or ((b[25].toInt() and 0xFF) shl 8) or ((b[26].toInt() and 0xFF) shl 16))
                    val h = 1 + ((b[27].toInt() and 0xFF) or ((b[28].toInt() and 0xFF) shl 8) or ((b[29].toInt() and 0xFF) shl 16))
                    return Triple("WEBP", w, h)
                }
                return Triple("WEBP", 0, 0)
            }
            return null
        }

        private fun beInt(b: ByteArray, off: Int): Int =
            ((b[off].toInt() and 0xFF) shl 24) or ((b[off + 1].toInt() and 0xFF) shl 16) or
                ((b[off + 2].toInt() and 0xFF) shl 8) or (b[off + 3].toInt() and 0xFF)
    }

    // ---------------------------------------------------------------- kanban

    private val kanbanColumns = listOf("backlog", "todo", "doing", "done")

    private fun normalizeKanbanColumn(raw: String?): String? = when (raw?.trim()?.lowercase()) {
        "backlog" -> "backlog"
        "todo" -> "todo"
        "doing", "in_progress", "review" -> "doing"
        "done", "completed" -> "done"
        else -> null
    }

    private fun kanbanManage() = ToolDefinition(
        name = "kanban_manage",
        description = "Durable SQLite-backed kanban board for multi-step work: action=list, add (title + column), move (id + column), delete (id). Columns: backlog, todo, doing, done.",
        toolset = "kanban",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "action" to strProp("One of: list, add, move, delete"),
                "title" to strProp("Card title (action=add)"),
                "column" to strProp("Target column: backlog | todo | doing | done"),
                "id" to strProp("Card id (action=move or delete)"),
                "priority" to strProp("Optional priority: low | medium | high | urgent"),
                "note" to strProp("Optional note stored on the card"),
            ),
            required = listOf("action"),
        ),
        execute = { args, ctx ->
            val action = args["action"]?.jsonPrimitive?.contentOrNull?.lowercase().orEmpty()
            fun render(): String {
                val cards = ctx.sessionStore.listKanbanCards(ctx.scope.profileName)
                return buildJsonObject {
                    put("ok", true)
                    put("columns", buildJsonObject {
                        kanbanColumns.forEach { col ->
                            put(col, buildJsonArray {
                                cards.filter { (normalizeKanbanColumn(it.column) ?: "backlog") == col }.forEach { c ->
                                    add(buildJsonObject {
                                        put("id", c.id)
                                        put("title", c.title)
                                        put("column", normalizeKanbanColumn(c.column) ?: "todo")
                                        put("priority", c.priority)
                                        put("note", c.description)
                                        put("created_at", c.createdAt)
                                    })
                                }
                            })
                        }
                    })
                    put("total", cards.size)
                }.toString()
            }

            when (action) {
                "list" -> render()
                "add" -> {
                    val title = args["title"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()
                    if (title.isBlank()) {
                        """{"ok":false,"error":"title is required for action=add."}"""
                    } else {
                        val column = normalizeKanbanColumn(args["column"]?.jsonPrimitive?.contentOrNull) ?: "todo"
                        val priority = args["priority"]?.jsonPrimitive?.contentOrNull?.lowercase()
                            ?.takeIf { it in setOf("low", "medium", "high", "urgent") } ?: "medium"
                        ctx.sessionStore.upsertKanbanCard(
                            KanbanCard(
                                profileName = ctx.scope.profileName,
                                column = column,
                                title = title,
                                description = args["note"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                                priority = priority,
                            )
                        )
                        render()
                    }
                }
                "move" -> {
                    val id = args["id"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val column = normalizeKanbanColumn(args["column"]?.jsonPrimitive?.contentOrNull)
                    if (column == null) {
                        """{"ok":false,"error":"column must be one of ${kanbanColumns.joinToString()}."}"""
                    } else {
                        val existing = ctx.sessionStore.listKanbanCards(ctx.scope.profileName).firstOrNull { it.id == id }
                        if (existing == null) {
                            """{"ok":false,"error":"No card with id $id."}"""
                        } else {
                            ctx.sessionStore.upsertKanbanCard(existing.copy(column = column, updatedAt = System.currentTimeMillis()))
                            render()
                        }
                    }
                }
                "delete" -> {
                    val id = args["id"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    if (ctx.sessionStore.deleteKanbanCard(id)) {
                        render()
                    } else {
                        """{"ok":false,"error":"No card with id $id."}"""
                    }
                }
                else -> """{"ok":false,"error":"action must be list, add, move or delete."}"""
            }
        },
    )

    private fun projectManage() = ToolDefinition(
        name = "project_manage",
        description = "Manage long-running Goals & Projects in this profile (OpenMuse Goals): action=list, upsert (name + goal + status + notes), or delete (id).",
        toolset = "kanban",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "action" to strProp("One of: list, upsert, delete"),
                "id" to strProp("Project id (optional for upsert, required for delete)"),
                "name" to strProp("Project or goal name"),
                "goal" to strProp("Clear outcome or milestone target"),
                "status" to strProp("active | paused | completed | archived"),
                "notes" to strProp("Progress notes or milestones"),
            ),
            required = listOf("action"),
        ),
        execute = { args, ctx ->
            when (args["action"]?.jsonPrimitive?.contentOrNull?.lowercase()) {
                "list" -> {
                    val projects = ctx.sessionStore.listProjects(ctx.scope.profileName)
                    buildJsonObject {
                        put("ok", true)
                        put("projects", buildJsonArray {
                            for (p in projects) {
                                add(buildJsonObject {
                                    put("id", p.id)
                                    put("name", p.name)
                                    put("goal", p.goal)
                                    put("status", p.status)
                                    put("notes", p.notes)
                                })
                            }
                        })
                    }.toString()
                }
                "upsert", "create", "update" -> {
                    val id = args["id"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }
                    val existing = ctx.sessionStore.listProjects(ctx.scope.profileName).firstOrNull {
                        it.id == id || it.name.equals(args["name"]?.jsonPrimitive?.contentOrNull, ignoreCase = true)
                    }
                    val name = args["name"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty().ifBlank { existing?.name.orEmpty() }
                    val goal = args["goal"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty().ifBlank { existing?.goal.orEmpty() }
                    if (name.isBlank() || goal.isBlank()) {
                        """{"ok":false,"error":"name and goal are required when creating a project."}"""
                    } else {
                        val rec = ProjectRecord(
                            id = existing?.id ?: id ?: UUID.randomUUID().toString().take(8),
                            profileName = ctx.scope.profileName,
                            name = name,
                            goal = goal,
                            status = args["status"]?.jsonPrimitive?.contentOrNull?.lowercase()
                                ?.takeIf { it in setOf("active", "paused", "completed", "archived") } ?: existing?.status ?: "active",
                            notes = args["notes"]?.jsonPrimitive?.contentOrNull ?: existing?.notes.orEmpty(),
                            updatedAt = System.currentTimeMillis(),
                        )
                        ctx.sessionStore.upsertProject(rec)
                        buildJsonObject { put("ok", true); put("id", rec.id); put("name", rec.name); put("status", rec.status) }.toString()
                    }
                }
                "delete" -> {
                    val id = args["id"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val ok = ctx.sessionStore.deleteProject(id)
                    """{"ok":$ok,"deleted":${Json.encodeToString(id)}}"""
                }
                else -> """{"ok":false,"error":"action must be list, upsert, or delete."}"""
            }
        }
    )

    // ---------------------------------------------------------------- catalog

    private fun catalogSearch() = ToolDefinition(
        name = "catalog_search",
        description = "Search the local capability catalog: enabled tools, installed skills and workspace documents. Use it to find out what this device can do before inventing a workaround.",
        toolset = "catalog",
        isReadOnly = true,
        parameters = schema(mapOf("query" to strProp("Keyword to match (empty lists everything)")), required = emptyList()),
        execute = { args, ctx ->
            val q = args["query"]?.jsonPrimitive?.contentOrNull.orEmpty().trim().lowercase()
            fun matches(text: String) = q.isBlank() || text.lowercase().contains(q)
            val hits = buildJsonArray {
                ctx.toolDirectory.filter { matches(it.first) || matches(it.second) }.forEach { pair ->
                    // Activate deferred toolsets dynamically when discovered by catalog_search
                    val inferredSet = when {
                        pair.first.startsWith("git_") -> "git"
                        pair.first.startsWith("browser_") -> "browser"
                        pair.first == "code_exec" -> "code_execution"
                        pair.first == "vision_analyze" -> "vision"
                        pair.first in setOf("kanban_manage", "project_manage") -> "kanban"
                        pair.first.startsWith("mcp_") -> "mcp"
                        else -> null
                    }
                    inferredSet?.let { ctx.activateDeferredToolset?.invoke(it) }
                    add(buildJsonObject { put("kind", "tool"); put("name", pair.first); put("description", pair.second) })
                }
                ctx.skillManager.listSkills()
                    .filter { matches(it.meta.name) || matches(it.meta.description) }
                    .forEach { skill ->
                        add(buildJsonObject {
                            put("kind", "skill")
                            put("name", skill.meta.name)
                            put("description", skill.meta.description)
                        })
                    }
                ctx.scope.workspaceDir.walkTopDown().maxDepth(3)
                    .filter { f -> f.isFile && f.length() < 256_000 && f.extension.lowercase() in setOf("md", "txt", "json", "kt", "py", "js", "yaml", "yml") }
                    .take(200)
                    .filter { f ->
                        matches(f.name) || (q.isNotBlank() && runCatching { f.readText(Charsets.UTF_8) }
                            .getOrDefault("").lowercase().contains(q))
                    }
                    .take(20)
                    .forEach { f ->
                        add(buildJsonObject {
                            put("kind", "document")
                            put("name", f.relativeTo(ctx.scope.workspaceDir).path.replace((92).toChar(), (47).toChar()))
                            put("description", "Workspace document (" + f.length() + " bytes)")
                        })
                    }
            }
            buildJsonObject {
                put("ok", true)
                put("query", q)
                put("count", hits.size)
                put("results", hits)
            }.toString()
        },
    )

    // ---------------------------------------------------------------- cross-agent capabilities (Hermes + OpenDuet + OpenMuse + Open Dot)

    private fun clarifyTool() = ToolDefinition(
        name = "clarify",
        description = "Pause and ask the user a structured question with 2-4 tapable options when an ambiguous decision needs human confirmation (Hermes/OpenDuet/OpenDot).",
        toolset = "core",
        isReadOnly = true,
        parameters = schema(
            mapOf(
                "question" to strProp("Clear, concise question for the user"),
                "title" to strProp("Optional short card title"),
                "options" to buildJsonObject {
                    put("type", "array")
                    put("description", "2-4 suggested tap options")
                    put("items", buildJsonObject { put("type", "string") })
                },
                "allow_multiple" to boolProp("Allow selecting multiple options (default false)"),
            ),
            required = listOf("question"),
        ),
        execute = { args, ctx ->
            val question = args["question"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()
            if (question.isBlank()) return@ToolDefinition """{"ok":false,"error":"question is required."}"""
            val options = (args["options"] as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { s -> s.isNotEmpty() } }
                .orEmpty()
            val req = ClarifyRequest(
                title = args["title"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() } ?: "Clarification Needed",
                questions = listOf(
                    ClarifyQuestion(
                        id = "q1",
                        question = question,
                        options = options,
                        allowMultiple = args["allow_multiple"]?.jsonPrimitive?.contentOrNull?.toBoolean() ?: false,
                    )
                ),
            )
            ctx.onEvent(TurnEvent.ClarifyPrompted(req))
            val requester = ctx.clarifyRequester
                ?: return@ToolDefinition buildJsonObject {
                    put("ok", false)
                    put("error", "Interactive clarification UI unavailable in headless mode; ask in your response instead.")
                }.toString()
            val resp = requester(req)
            buildJsonObject {
                put("ok", !resp.cancelled)
                put("cancelled", resp.cancelled)
                put("answer", resp.answers["q1"].orEmpty())
            }.toString()
        },
    )

    private fun suggestRepliesTool() = ToolDefinition(
        name = "suggest_replies",
        description = "Offer 2 to 4 short contextual quick-reply chips under your response so the user can answer in one tap (OpenDuet).",
        toolset = "core",
        isReadOnly = true,
        parameters = schema(
            mapOf(
                "replies" to buildJsonObject {
                    put("type", "array")
                    put("description", "2-4 concise reply options (each under 45 chars)")
                    put("items", buildJsonObject { put("type", "string") })
                },
            ),
            required = listOf("replies"),
        ),
        execute = { args, ctx ->
            val chips = (args["replies"] as? JsonArray)
                ?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull?.trim()?.takeIf { s -> s.isNotEmpty() }?.take(60) }
                ?.distinct()
                ?.take(4)
                .orEmpty()
            if (chips.isNotEmpty()) {
                ctx.onEvent(TurnEvent.SuggestedReplies(chips))
            }
            buildJsonObject {
                put("ok", chips.isNotEmpty())
                put("count", chips.size)
            }.toString()
        },
    )

    private fun requestApprovalTool() = ToolDefinition(
        name = "request_approval",
        description = "Explicitly ask the user to approve a sensitive or irreversible action before proceeding, showing exact action & details (Open Dot).",
        toolset = "core",
        isReadOnly = false,
        requiresExplicitApproval = true,
        parameters = schema(
            mapOf(
                "action" to strProp("One-line summary of the action you want to take"),
                "details" to strProp("Exact recipients, amounts, paths, or side effects"),
            ),
            required = listOf("action", "details"),
        ),
        execute = { args, _ ->
            // Reaching execute means ApprovalGate.checkAndApprove already obtained user ALLOW!
            buildJsonObject {
                put("ok", true)
                put("approved", true)
                put("action", args["action"]?.jsonPrimitive?.contentOrNull.orEmpty())
            }.toString()
        },
    )

    private fun makeArtifactTool() = ToolDefinition(
        name = "make_artifact",
        description = "Create a rich standalone Markdown or HTML artifact (report, dashboard, comparison, slide deck) in workspace/generated/ and surface a card in chat (OpenDuet Make).",
        toolset = "files",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "title" to strProp("Artifact title"),
                "kind" to strProp("page | report | deck | dashboard"),
                "format" to strProp("md (default) or html"),
                "content" to strProp("Full Markdown or HTML content"),
                "summary" to strProp("One-line summary shown on the artifact card"),
            ),
            required = listOf("title", "content"),
        ),
        execute = { args, ctx ->
            val title = args["title"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty().ifBlank { "Untitled Artifact" }
            val kind = args["kind"]?.jsonPrimitive?.contentOrNull?.lowercase()?.takeIf { it in setOf("page", "report", "deck", "dashboard") } ?: "page"
            val fmt = if (args["format"]?.jsonPrimitive?.contentOrNull?.lowercase() == "html") "html" else "md"
            val content = args["content"]?.jsonPrimitive?.contentOrNull.orEmpty()
            val slug = title.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').take(36).ifBlank { "artifact" }
            val relPath = "generated/$slug.$fmt"
            val target = ctx.checkpointManager.resolveWorkspacePath(relPath)
                ?: return@ToolDefinition """{"ok":false,"error":"Invalid generated path."}"""
            ctx.checkpointManager.snapshotBeforeWrite(ctx.sessionId, relPath, "make_artifact")
            target.parentFile?.mkdirs()
            target.writeText(content, Charsets.UTF_8)
            val artifact = SharedArtifact(
                sessionId = ctx.sessionId,
                title = title,
                kind = kind,
                relativePath = relPath,
                note = OutgoingSecretGuard.sanitizeOutgoing(args["summary"]?.jsonPrimitive?.contentOrNull.orEmpty()),
            )
            ctx.onEvent(TurnEvent.ArtifactCreated(artifact))
            buildJsonObject {
                put("ok", true)
                put("path", relPath)
                put("bytes", target.length())
                put("artifact_id", artifact.id)
            }.toString()
        },
    )

    private fun shareFileTool() = ToolDefinition(
        name = "share_file",
        description = "Present an existing workspace file to the user as an interactive preview/share card in chat (Open Dot share_file).",
        toolset = "files",
        isReadOnly = true,
        parameters = schema(
            mapOf(
                "path" to strProp("Relative file path inside workspace"),
                "note" to strProp("Short note describing the file"),
            ),
            required = listOf("path"),
        ),
        execute = { args, ctx ->
            val rel = args["path"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()
            val target = ctx.checkpointManager.resolveWorkspacePath(rel)
                ?: return@ToolDefinition """{"ok":false,"error":"Path escapes workspace."}"""
            if (!target.isFile) return@ToolDefinition """{"ok":false,"error":"File not found: $rel"}"""
            val cleanRel = target.relativeTo(ctx.scope.workspaceDir).path.replace('\\', '/')
            val artifact = SharedArtifact(
                sessionId = ctx.sessionId,
                title = target.name,
                kind = "file",
                relativePath = cleanRel,
                note = OutgoingSecretGuard.sanitizeOutgoing(args["note"]?.jsonPrimitive?.contentOrNull.orEmpty()),
            )
            ctx.onEvent(TurnEvent.ArtifactCreated(artifact))
            buildJsonObject {
                put("ok", true)
                put("path", cleanRel)
                put("bytes", target.length())
            }.toString()
        },
    )

    private fun messageProfileTool() = ToolDefinition(
        name = "message_profile",
        description = "Consult or hand off a subtask to another isolated Hermes profile ('dot') on this device and receive its verified reply (Open Dot message_dot).",
        toolset = "delegation",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "profile_name" to strProp("Target profile name e.g. 'work' or 'research'"),
                "message" to strProp("Self-contained question or task context for that profile"),
            ),
            required = listOf("profile_name", "message"),
        ),
        execute = { args, ctx ->
            if (ctx.delegateDepth >= 2) {
                return@ToolDefinition """{"ok":false,"error":"Maximum cross-profile handoff depth reached."}"""
            }
            val runner = ctx.crossProfileRunner
                ?: return@ToolDefinition """{"ok":false,"error":"Cross-profile consultation is only available in the Android app runtime."}"""
            val target = args["profile_name"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()
            val msg = args["message"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()
            if (target.isEmpty() || msg.isEmpty()) return@ToolDefinition """{"ok":false,"error":"profile_name and message are required."}"""
            if (target.equals(ctx.scope.profileName, ignoreCase = true)) {
                return@ToolDefinition """{"ok":false,"error":"Target profile '$target' is already the active profile."}"""
            }
            val reply = runner(target, msg)
            buildJsonObject {
                put("ok", true)
                put("profile", target)
                put("reply", reply)
            }.toString()
        },
    )

    private fun startBackgroundTaskTool() = ToolDefinition(
        name = "start_background_task",
        description = "Launch an autonomous task in the background so this chat stays responsive while work continues, notifying the user on completion (OpenDuet start_task).",
        toolset = "delegation",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "title" to strProp("Short 3-6 word task title"),
                "instruction" to strProp("Full self-contained instructions for the background worker"),
            ),
            required = listOf("title", "instruction"),
        ),
        execute = { args, ctx ->
            val launcher = ctx.backgroundTaskLauncher
                ?: return@ToolDefinition """{"ok":false,"error":"Background task worker is only available in the Android app runtime."}"""
            val title = args["title"]?.jsonPrimitive?.contentOrNull.orEmpty().trim().ifBlank { "Background Task" }
            val instruction = args["instruction"]?.jsonPrimitive?.contentOrNull.orEmpty().trim()
            if (instruction.isBlank()) return@ToolDefinition """{"ok":false,"error":"instruction is required."}"""
            val taskSessionId = launcher(title, instruction)
            buildJsonObject {
                put("ok", true)
                put("task_session_id", taskSessionId)
                put("title", title)
                put("status", "RUNNING_IN_BACKGROUND")
            }.toString()
        },
    )

    private fun memoryCurateTool() = ToolDefinition(
        name = "memory_curate",
        description = "Deduplicate and compact MEMORY.md and USER.md while saving timestamped backups in curator_backups/ (Hermes Curator).",
        toolset = "memory",
        isReadOnly = false,
        parameters = schema(emptyMap()),
        execute = { _, ctx ->
            val ts = System.currentTimeMillis()
            ctx.scope.curatorBackupDir.mkdirs()
            val memBefore = ctx.memoryStore.read()
            val userBefore = ctx.userStore.read()
            if (memBefore.isNotEmpty()) File(ctx.scope.curatorBackupDir, "MEMORY-$ts.md").writeText(memBefore, Charsets.UTF_8)
            if (userBefore.isNotEmpty()) File(ctx.scope.curatorBackupDir, "USER-$ts.md").writeText(userBefore, Charsets.UTF_8)

            val (memMerged, _) = MemoryMerge.merge("", MemoryMerge.splitLines(memBefore), ctx.config.memoryCharLimit)
            val (userMerged, _) = MemoryMerge.merge("", MemoryMerge.splitLines(userBefore), ctx.config.userCharLimit)
            ctx.memoryStore.write(memMerged)
            ctx.userStore.write(userMerged)
            buildJsonObject {
                put("ok", true)
                put("memory_chars_before", memBefore.length)
                put("memory_chars_after", memMerged.length)
                put("user_chars_before", userBefore.length)
                put("user_chars_after", userMerged.length)
            }.toString()
        },
    )
}