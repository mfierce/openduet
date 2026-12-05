package com.hermes.android.core.tools

import com.hermes.android.core.approval.ApprovalGate
import com.hermes.android.core.approval.ThreatPatterns
import com.hermes.android.core.model.ClarifyRequest
import com.hermes.android.core.model.ClarifyResponse
import com.hermes.android.core.model.CheckpointRecord
import com.hermes.android.core.model.TodoItem
import com.hermes.android.core.model.ToolCall
import com.hermes.android.core.model.TurnEvent
import com.hermes.android.core.persistence.CronJobStore
import com.hermes.android.core.persistence.SessionStore
import com.hermes.android.core.prompt.BoundedMarkdownStore
import com.hermes.android.core.provider.ToolSchemaSpec
import com.hermes.android.core.scope.HermesConfig
import com.hermes.android.core.scope.HermesConstants
import com.hermes.android.core.scope.ProfileScope
import com.hermes.android.core.skills.SkillManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

interface TerminalBackend {
    suspend fun run(command: String, cwd: File, env: Map<String, String>, timeoutSeconds: Int = 20): ShellOutput
}

data class ShellOutput(
    val exitCode: Int,
    val output: String,
    val timedOut: Boolean = false,
)

class JvmShellTerminalBackend : TerminalBackend {
    override suspend fun run(
        command: String,
        cwd: File,
        env: Map<String, String>,
        timeoutSeconds: Int,
    ): ShellOutput {
        val isWindows = System.getProperty("os.name").orEmpty().lowercase().contains("win")
        val cmdList = if (isWindows) {
            listOf("cmd.exe", "/c", command)
        } else {
            val sh = if (File("/system/bin/sh").exists()) "/system/bin/sh" else "/bin/sh"
            listOf(sh, "-c", command)
        }
        return ShellProcessExecutor.run(cmdList, cwd, env, timeoutSeconds)
    }
}

/** Drains stdout/stderr while waiting so verbose commands cannot deadlock on a full OS pipe. */
object ShellProcessExecutor {
    private val ansiRegex = Regex("""\u001B\[[0-9;]*[A-Za-z]""")

    suspend fun run(
        command: List<String>,
        cwd: File,
        env: Map<String, String>,
        timeoutSeconds: Int,
    ): ShellOutput = withContext(Dispatchers.IO) {
        var proc: Process? = null
        try {
            val pb = ProcessBuilder(command).directory(cwd).redirectErrorStream(true)
            pb.environment().putAll(env)
            val process = pb.start()
            proc = process
            val raw = StringBuilder()
            val reader = thread(name = "hermes-shell-output", isDaemon = true) {
                process.inputStream.bufferedReader(Charsets.UTF_8).use { input ->
                    val buffer = CharArray(8192)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        synchronized(raw) {
                            raw.append(buffer, 0, count)
                            if (raw.length > 64_000) raw.delete(0, raw.length - 48_000)
                        }
                    }
                }
            }
            val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds.coerceIn(1, 60).toLong())
            var timedOut = false
            while (!process.waitFor(100, TimeUnit.MILLISECONDS)) {
                ensureActive()
                if (System.nanoTime() >= deadline) {
                    timedOut = true
                    process.destroyForcibly()
                    process.waitFor(1, TimeUnit.SECONDS)
                    break
                }
            }
            reader.join(1_000)
            val output = synchronized(raw) { ansiRegex.replace(raw.toString(), "").trimEnd() }
            val capped = if (output.length > 16_000) "...[truncated]...\n" + output.takeLast(16_000) else output
            ShellOutput(exitCode = if (timedOut) 124 else process.exitValue(), output = capped, timedOut = timedOut)
        } catch (ce: CancellationException) {
            proc?.destroyForcibly()
            throw ce
        } catch (e: Exception) {
            ShellOutput(exitCode = 1, output = "Shell error: ${e.message ?: e.javaClass.simpleName}")
        } finally {
            if (proc?.isAlive == true) proc.destroyForcibly()
        }
    }
}

interface BrowserBackend {
    val isAvailable: Boolean
    suspend fun navigate(url: String): String
    suspend fun snapshot(): String
    suspend fun click(refOrSelector: String): String
    suspend fun type(refOrSelector: String, text: String, clearFirst: Boolean = true): String
    suspend fun evaluate(script: String): String
    suspend fun scroll(deltaY: Int = 550): String = """{"ok":false,"error":"Headless browser backend unavailable."}"""
    suspend fun pressKey(key: String): String = """{"ok":false,"error":"Headless browser backend unavailable."}"""
    suspend fun goBack(): String = """{"ok":false,"error":"Headless browser backend unavailable."}"""
    suspend fun fillLogin(username: String, password: String): String = """{"ok":false,"error":"Headless browser backend unavailable."}"""
    suspend fun captureScreenshotBase64(): String?
}

object NoOpBrowserBackend : BrowserBackend {
    override val isAvailable: Boolean = false
    override suspend fun navigate(url: String): String = """{"ok":false,"error":"Headless browser backend unavailable in JVM-only mode."}"""
    override suspend fun snapshot(): String = """{"ok":false,"error":"Headless browser backend unavailable."}"""
    override suspend fun click(refOrSelector: String): String = """{"ok":false,"error":"Headless browser backend unavailable."}"""
    override suspend fun type(refOrSelector: String, text: String, clearFirst: Boolean): String = """{"ok":false,"error":"Headless browser backend unavailable."}"""
    override suspend fun evaluate(script: String): String = """{"ok":false,"error":"Headless browser backend unavailable."}"""
    override suspend fun captureScreenshotBase64(): String? = null
}

/**
 * Port of `tools/checkpoint_manager.py`: creates pre-edit snapshots in `scope.checkpointsDir`
 * and supports deterministic file rollback.
 */
class CheckpointManager(
    private val scope: ProfileScope,
    private val sessionStore: SessionStore,
    private val maxSnapshotsPerProfile: Int = 60,
) {
    fun resolveWorkspacePath(relativePath: String): File? {
        val clean = relativePath.trim().removePrefix("/").removePrefix("./")
        val target = if (clean.isEmpty()) scope.workspaceDir else File(scope.workspaceDir, clean)
        val canonRoot = scope.workspaceDir.canonicalFile
        val canonTarget = target.canonicalFile
        return if (canonTarget == canonRoot || canonTarget.path.startsWith(canonRoot.path + File.separator)) {
            canonTarget
        } else {
            null
        }
    }

    fun snapshotBeforeWrite(sessionId: String, relativePath: String, toolName: String): CheckpointRecord? {
        val target = resolveWorkspacePath(relativePath) ?: return null
        val existed = target.exists() && target.isFile
        val id = UUID.randomUUID().toString().take(8)
        val backupDir = File(scope.checkpointsDir, id).apply { mkdirs() }
        val backupFile = File(backupDir, "snapshot.bak")
        if (existed) {
            target.copyTo(backupFile, overwrite = true)
        } else {
            backupFile.writeText("", Charsets.UTF_8)
        }
        val rec = CheckpointRecord(
            id = id,
            sessionId = sessionId,
            relativePath = relativePath.trim().removePrefix("/"),
            existedBefore = existed,
            backupFilePath = backupFile.absolutePath,
            toolName = toolName,
        )
        sessionStore.saveCheckpoint(rec)
        pruneExcessCheckpoints()
        return rec
    }

    fun deleteWorkspaceEntry(sessionId: String, relativePath: String): CheckpointRecord? {
        require(relativePath.isNotBlank()) { "Cannot delete the workspace root." }
        val target = resolveWorkspacePath(relativePath)
            ?: throw SecurityException("Path escapes sandboxed workspace.")
        require(target.canonicalFile != scope.workspaceDir.canonicalFile) { "Cannot delete the workspace root." }
        require(target.exists()) { "File not found: $relativePath" }
        if (target.isDirectory) {
            require(target.listFiles()?.isEmpty() == true) { "Directory is not empty: $relativePath" }
            check(target.delete()) { "Could not delete directory: $relativePath" }
            return null
        }
        val checkpoint = snapshotBeforeWrite(sessionId, relativePath, "file_delete")
        check(target.delete()) { "Could not delete file: $relativePath" }
        return checkpoint
    }

    fun rollback(checkpointId: String): Result<String> {
        val rec = sessionStore.getCheckpoint(checkpointId)
            ?: return Result.failure(IllegalArgumentException("Checkpoint '$checkpointId' not found."))
        val target = resolveWorkspacePath(rec.relativePath)
            ?: return Result.failure(SecurityException("Checkpoint path escapes workspace."))
        return if (rec.existedBefore) {
            val bak = File(rec.backupFilePath)
            if (!bak.exists()) {
                return Result.failure(IllegalStateException("Backup file missing for checkpoint '$checkpointId'."))
            }
            target.parentFile?.mkdirs()
            bak.copyTo(target, overwrite = true)
            Result.success("Restored '${rec.relativePath}' from checkpoint $checkpointId.")
        } else {
            if (target.exists()) target.delete()
            Result.success("Removed newly created '${rec.relativePath}' per checkpoint $checkpointId.")
        }
    }

    private fun pruneExcessCheckpoints() {
        val dirs = scope.checkpointsDir.listFiles()?.filter { it.isDirectory }
            ?.sortedByDescending { it.lastModified() } ?: return
        if (dirs.size > maxSnapshotsPerProfile) {
            dirs.drop(maxSnapshotsPerProfile).forEach { victim ->
                sessionStore.deleteCheckpoint(victim.name)
                victim.deleteRecursively()
            }
        }
    }
}

data class ToolExecutionContext(
    val sessionId: String,
    val scope: ProfileScope,
    val config: HermesConfig,
    val sessionStore: SessionStore,
    val cronJobStore: CronJobStore,
    val skillManager: SkillManager,
    val memoryStore: BoundedMarkdownStore,
    val userStore: BoundedMarkdownStore,
    val checkpointManager: CheckpointManager,
    val terminalBackend: TerminalBackend,
    val browserBackend: BrowserBackend,
    val approvalGate: ApprovalGate,
    val delegateDepth: Int = 0,
    /** name to description of the tools the model can actually call (feeds catalog_search). */
    val toolDirectory: List<Pair<String, String>> = emptyList(),
    val activateDeferredToolset: ((String) -> Unit)? = null,
    val clarifyRequester: (suspend (ClarifyRequest) -> ClarifyResponse)? = null,
    val siteCredentialLookup: ((site: String) -> Pair<String, String>?)? = null,
    val crossProfileRunner: (suspend (targetProfile: String, message: String) -> String)? = null,
    val backgroundTaskLauncher: ((title: String, instruction: String) -> String)? = null,
    val onEvent: suspend (TurnEvent) -> Unit = {},
    val delegateRunner: (suspend (goal: String, role: String, maxIterations: Int?) -> String)? = null,
)

data class ToolDefinition(
    val name: String,
    val description: String,
    val parameters: JsonObject,
    val toolset: String,
    val isReadOnly: Boolean = false,
    val requiresExplicitApproval: Boolean = false,
    val targetPathExtractor: ((JsonObject) -> String?)? = null,
    val execute: suspend (args: JsonObject, ctx: ToolExecutionContext) -> String,
)

/**
 * Port of `tools/arg_coercion.py` + `tools/arg_validation.py`:
 * Safely coerces stringified integers/booleans/arrays/objects from weak tool-calling models
 * and validates required fields against the JSON schema before executing a tool.
 */
object ArgCoercionAndValidation {
    private val json = Json { ignoreUnknownKeys = true }

    fun coerceAndValidate(schema: JsonObject, rawArgsJson: String): Result<JsonObject> {
        val repairedJson = repairJsonArguments(rawArgsJson)
        val parsedObj = runCatching {
            if (repairedJson.isEmpty()) JsonObject(emptyMap())
            else json.parseToJsonElement(repairedJson).jsonObject
        }.getOrElse {
            return Result.failure(IllegalArgumentException("Malformed JSON tool arguments: ${it.message}"))
        }

        val props = schema["properties"] as? JsonObject ?: JsonObject(emptyMap())
        val coercedMap = linkedMapOf<String, JsonElement>()
        for ((k, v) in parsedObj) {
            val propSchema = props[k] as? JsonObject
            val targetType = (propSchema?.get("type") as? JsonPrimitive)?.takeIf { it.isString }?.content
            coercedMap[k] = coerceElement(v, targetType)
        }
        val finalObj = JsonObject(coercedMap)

        val required = (schema["required"] as? JsonArray)
            ?.mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content }
            ?: emptyList()
        // JSON Schema `required` checks property presence (and non-null), NEVER rejecting legitimate "" strings
        // such as `file_write(content="")`, `file_patch(replacement="")`, `memory_replace(new_text="")`, or `catalog_search(query="")`.
        val missing = required.filter { reqKey ->
            val v = finalObj[reqKey]
            v == null || v is JsonNull
        }
        if (missing.isNotEmpty()) {
            return Result.failure(
                IllegalArgumentException("Missing required tool argument(s): ${missing.joinToString(", ")}")
            )
        }
        return Result.success(finalObj)
    }

    /**
     * Port of OpenDuet's `ToolJsonRepair`: cleans markdown code fences, trailing commas, and
     * unbalanced closing braces/quotes emitted by smaller/quantized local or open models.
     */
    fun repairJsonArguments(raw: String): String {
        var s = raw.trim()
        if (s.isEmpty()) return ""
        if (s.startsWith("```")) {
            s = s.removePrefix("```json").removePrefix("```JSON").removePrefix("```").trim()
            if (s.endsWith("```")) s = s.removeSuffix("```").trim()
        }
        // Remove trailing commas before `}` or `]`
        s = s.replace(Regex(",\\s*([}\\]])"), "$1")
        // Balance truncated braces/brackets if valid JSON parse fails initially
        if (runCatching { json.parseToJsonElement(s) }.isFailure && s.startsWith("{")) {
            var inStr = false
            var esc = false
            val stack = ArrayDeque<Char>()
            for (ch in s) {
                if (esc) { esc = false; continue }
                if (ch == '\\' && inStr) { esc = true; continue }
                if (ch == '"') { inStr = !inStr; continue }
                if (!inStr) {
                    when (ch) {
                        '{', '[' -> stack.addLast(ch)
                        '}' -> if (stack.lastOrNull() == '{') stack.removeLast()
                        ']' -> if (stack.lastOrNull() == '[') stack.removeLast()
                    }
                }
            }
            val sb = StringBuilder(s)
            if (inStr) sb.append('"')
            while (stack.isNotEmpty()) {
                sb.append(if (stack.removeLast() == '{') '}' else ']')
            }
            val candidate = sb.toString().replace(Regex(",\\s*([}\\]])"), "$1")
            if (runCatching { json.parseToJsonElement(candidate) }.isSuccess) return candidate
        }
        return s
    }

    private fun coerceElement(el: JsonElement, targetType: String?): JsonElement {
        if (el !is JsonPrimitive || !el.isString || targetType == null) return el
        val s = el.content.trim()
        return when (targetType) {
            "integer" -> s.toIntOrNull()?.let { JsonPrimitive(it) } ?: el
            "number" -> s.toDoubleOrNull()?.let { JsonPrimitive(it) } ?: el
            "boolean" -> when (s.lowercase()) {
                "true", "1", "yes" -> JsonPrimitive(true)
                "false", "0", "no" -> JsonPrimitive(false)
                else -> el
            }
            "array", "object" -> runCatching { json.parseToJsonElement(s) }.getOrElse { el }
            else -> el
        }
    }
}

/**
 * Port of `agent/tool_dispatch_helpers.py` (`_plan_tool_batch_segments`):
 * Groups a turn's tool calls into `Parallel` segments (read-only calls or non-overlapping workspace edits)
 * separated by `Sequential` barriers (shell, memory, skills, cron, delegation, overlapping files).
 */
sealed interface DispatchSegment {
    data class Parallel(val calls: List<ToolCall>) : DispatchSegment
    data class Sequential(val calls: List<ToolCall>) : DispatchSegment
}

object ToolBatchPlanner {
    fun plan(calls: List<ToolCall>, registry: ToolRegistry): List<DispatchSegment> {
        if (calls.size <= 1) return listOf(DispatchSegment.Sequential(calls))

        val segments = mutableListOf<DispatchSegment>()
        val currentParallel = mutableListOf<ToolCall>()
        val json = Json { ignoreUnknownKeys = true }

        fun flushParallel() {
            if (currentParallel.size == 1) {
                segments += DispatchSegment.Sequential(currentParallel.toList())
            } else if (currentParallel.size > 1) {
                segments += DispatchSegment.Parallel(currentParallel.toList())
            }
            currentParallel.clear()
        }

        val seenWriteTargets = hashSetOf<String>()
        for (tc in calls) {
            val def = registry.get(tc.name) ?: registry.get(ThreatPatterns.canonicalToolName(tc.name))
            val isParallelSafe = if (def == null) {
                false
            } else if (def.isReadOnly) {
                true
            } else if (def.name in setOf("file_write", "file_patch")) {
                val args = runCatching { json.parseToJsonElement(tc.argumentsJson).jsonObject }.getOrNull()
                val target = args?.let { def.targetPathExtractor?.invoke(it) }?.lowercase()
                if (target != null && seenWriteTargets.add(target)) true else false
            } else {
                false
            }

            if (isParallelSafe) {
                currentParallel += tc
            } else {
                flushParallel()
                segments += DispatchSegment.Sequential(listOf(tc))
            }
        }
        flushParallel()
        return segments
    }
}

/**
 * Central deterministic ToolRegistry (`tools/registry.py` + `tools/schemas.py` + `tools/toolsets.py`).
 * Tools are ALWAYS sorted canonically by name so the frozen system/tool schema prefix never shifts.
 */
class ToolRegistry {
    private val tools = ConcurrentHashMap<String, ToolDefinition>()

    fun register(tool: ToolDefinition) {
        tools[tool.name] = tool
    }

    fun registerAll(list: Iterable<ToolDefinition>) {
        list.forEach { register(it) }
    }

    fun unregisterByToolset(toolset: String) {
        tools.entries.removeIf { it.value.toolset == toolset }
    }

    fun get(name: String): ToolDefinition? = tools[name]

    fun listAll(): List<ToolDefinition> = tools.values.sortedBy { it.name }

    fun listEnabled(enabledToolsets: Collection<String>, excludeNames: Set<String> = emptySet()): List<ToolDefinition> {
        val allowed = enabledToolsets.map { it.lowercase() }.toSet()
        return tools.values
            .filter { it.toolset.lowercase() in allowed && it.name !in excludeNames }
            .sortedBy { it.name }
    }

    fun buildSchemas(enabledToolsets: Collection<String>, excludeNames: Set<String> = emptySet()): List<ToolSchemaSpec> =
        listEnabled(enabledToolsets, excludeNames).map {
            ToolSchemaSpec(name = it.name, description = it.description, parameters = it.parameters)
        }

    fun computeSchemaHash(enabledToolsets: Collection<String>, excludeNames: Set<String> = emptySet()): String {
        val raw = buildSchemas(enabledToolsets, excludeNames)
            .joinToString("|") { "${it.name}:${it.parameters}" }
        return MessageDigest.getInstance("SHA-256")
            .digest(raw.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(16)
    }
}
