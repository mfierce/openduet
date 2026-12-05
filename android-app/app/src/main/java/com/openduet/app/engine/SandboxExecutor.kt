package com.openduet.app.engine

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

/**
 * Isolated on-device workspace & sandbox execution engine (`/files/...` and `/exec`).
 * Guarantees path containment inside `filesDir/workspace`, bounded head+tail command output,
 * timeout enforcement, Android shell/toybox command execution, plus built-in V8/WebView `node`/`js`
 * evaluation fallback when running JS scripts without native Termux/Node installed.
 */
class SandboxExecutor(
    private val context: Context,
    private val db: OpenDuetDatabase,
) {
    val workspaceDir: File = File(context.applicationContext.filesDir, "workspace").apply {
        if (!exists()) mkdirs()
    }
    private val binDir: File = File(context.applicationContext.filesDir, "sandbox_bin").apply {
        if (!exists()) mkdirs()
    }

    init {
        ensureDefaultWorkspaceFiles()
    }

    private fun ensureDefaultWorkspaceFiles() {
        val readme = File(workspaceDir, "README.md")
        if (!readme.exists()) {
            readme.writeText(
                "# OpenDuet On-Device Workspace\n" +
                    "Files created by OpenDuet or shell commands live securely in this isolated folder.\n"
            )
        }
    }

    private fun resolveSafePath(relativePath: String?): File? {
        val rel = relativePath?.trim()?.removePrefix("/") ?: ""
        val target = if (rel.isEmpty()) workspaceDir else File(workspaceDir, rel)
        val canonRoot = workspaceDir.canonicalFile
        val canonTarget = target.canonicalFile
        return if (canonTarget == canonRoot || canonTarget.path.startsWith(canonRoot.path + File.separator)) {
            canonTarget
        } else {
            null
        }
    }

    fun listFiles(relativePath: String? = null): JSONObject {
        val dir = resolveSafePath(relativePath)
            ?: return JSONObject().put("refused", true).put("reason", "Path escapes workspace directory.")
        if (!dir.exists() || !dir.isDirectory) {
            return JSONObject().put("entries", JSONArray()).put("path", relativePath ?: "")
        }
        val entries = JSONArray()
        val files = dir.listFiles()?.sortedWith(compareBy({ !it.isDirectory }, { it.name })) ?: emptyList()
        for (f in files) {
            val rel = f.relativeTo(workspaceDir).path.replace('\\', '/')
            val sz = if (f.isDirectory) 0L else f.length()
            entries.put(
                JSONObject().apply {
                    put("name", f.name)
                    put("path", rel)
                    put("kind", if (f.isDirectory) "folder" else "file")
                    put("size", sz)
                    put("bytes", sz)
                }
            )
        }
        db.addAuditEvent("local", OpenDuetDatabase.DEFAULT_BOT_ID, "computer_list_files", relativePath ?: ".", "listed ${entries.length()} items")
        return JSONObject().put("ok", true).put("entries", entries)
    }

    fun readFile(relativePath: String): JSONObject {
        val file = resolveSafePath(relativePath)
            ?: return JSONObject().put("refused", true).put("reason", "Path escapes workspace directory.")
        if (!file.exists() || !file.isFile) {
            return JSONObject().put("ok", false).put("error", "File not found: $relativePath")
        }
        val maxBytes = 128 * 1024
        val text = file.readText(Charsets.UTF_8)
        val truncated = text.length > maxBytes
        val out = if (truncated) text.take(maxBytes) else text
        db.addAuditEvent("local", OpenDuetDatabase.DEFAULT_BOT_ID, "computer_read_file", relativePath, "read ${file.length()} bytes")
        return JSONObject().apply {
            put("ok", true)
            put("path", relativePath)
            put("contents", out)
            put("text", out)
            put("truncated", truncated)
            put("bytes", file.length())
        }
    }

    fun writeFile(relativePath: String, contents: String, append: Boolean = false): JSONObject {
        val file = resolveSafePath(relativePath)
            ?: return JSONObject().put("refused", true).put("reason", "Path escapes workspace directory.")
        file.parentFile?.mkdirs()
        if (append && file.exists()) {
            file.appendText(contents, Charsets.UTF_8)
        } else {
            file.writeText(contents, Charsets.UTF_8)
        }
        val bytes = file.length()
        db.addAuditEvent("local", OpenDuetDatabase.DEFAULT_BOT_ID, "computer_write_file", relativePath, "wrote $bytes bytes")
        return JSONObject().apply {
            put("ok", true)
            put("path", relativePath)
            put("bytes", bytes)
            put("append", append)
        }
    }

    suspend fun runCommand(command: String): JSONObject {
        val trimmed = command.trim()
        if (trimmed.isEmpty()) {
            return JSONObject().put("ok", false).put("exitCode", 1).put("output", "Empty command")
        }

        // Intercept inline `node -e "..."` or `node <script.js>` cleanly via Android WebView V8 engine
        if (trimmed.startsWith("node ") || trimmed.startsWith("js ")) {
            return runEmbeddedJsCommand(trimmed)
        }

        return withContext(Dispatchers.IO) {
            var timedOut = false
            var exitCode = -1
            val rawOut = try {
                val env = System.getenv().toMutableMap().apply {
                    put("HOME", workspaceDir.absolutePath)
                    put("TMPDIR", context.cacheDir.absolutePath)
                    put("WORKSPACE", workspaceDir.absolutePath)
                    put("PATH", "${binDir.absolutePath}:/system/bin:/system/xbin:/vendor/bin")
                }
                val pb = ProcessBuilder("/system/bin/sh", "-c", trimmed)
                    .directory(workspaceDir)
                    .redirectErrorStream(true)
                pb.environment().putAll(env)
                val process = pb.start()
                val reader = process.inputStream.bufferedReader()
                val sb = StringBuilder()
                val finished = process.waitFor(20, TimeUnit.SECONDS)
                if (!finished) {
                    timedOut = true
                    process.destroyForcibly()
                } else {
                    exitCode = process.exitValue()
                }
                var line = reader.readLine()
                while (line != null && sb.length < 48_000) {
                    sb.append(line).append('\n')
                    line = reader.readLine()
                }
                sb.toString().trimEnd()
            } catch (t: Throwable) {
                exitCode = 1
                "Execution error: ${t.message ?: t.javaClass.simpleName}"
            }

            val maxOut = 16_000
            val truncated = rawOut.length > maxOut
            val output = if (truncated) {
                "…[truncated earlier output]\n" + rawOut.takeLast(maxOut)
            } else {
                rawOut
            }
            db.addAuditEvent("local", OpenDuetDatabase.DEFAULT_BOT_ID, "computer_run_command", trimmed, "exit=$exitCode")

            JSONObject().apply {
                put("ok", !timedOut)
                put("exitCode", if (timedOut) 124 else exitCode)
                put("stdout", output)
                put("stderr", "")
                put("output", output)
                put("truncated", truncated)
                put("timedOut", timedOut)
            }
        }
    }

    private suspend fun runEmbeddedJsCommand(cmd: String): JSONObject {
        val code = when {
            cmd.startsWith("node -e ") -> cmd.removePrefix("node -e ").trim().removeSurrounding("\"").removeSurrounding("'")
            cmd.startsWith("js ") -> cmd.removePrefix("js ").trim()
            else -> {
                val fileArg = cmd.removePrefix("node ").trim().split(Regex("\\s+")).firstOrNull().orEmpty()
                val f = resolveSafePath(fileArg)
                if (f != null && f.exists() && f.isFile) f.readText()
                else return JSONObject().put("ok", false).put("exitCode", 1).put("output", "Script file not found: $fileArg")
            }
        }
        val result = withTimeoutOrNull(8_000L) {
            suspendCancellableCoroutine<String> { cont ->
                Handler(Looper.getMainLooper()).post {
                    try {
                        val evalWv = WebView(context.applicationContext)
                        evalWv.settings.javaScriptEnabled = true
                        val wrapped = """
                            (function() {
                                var __logs = [];
                                var console = { log: function() { __logs.push(Array.prototype.slice.call(arguments).map(String).join(' ')); }, error: function() { __logs.push(Array.prototype.slice.call(arguments).map(String).join(' ')); } };
                                try {
                                    var __res = eval(${JSONObject.quote(code)});
                                    if (__logs.length > 0) return __logs.join('\n') + (__res !== undefined ? '\n' + String(__res) : '');
                                    return __res === undefined ? '' : (typeof __res === 'object' ? JSON.stringify(__res, null, 2) : String(__res));
                                } catch (e) {
                                    return 'ERROR: ' + (e && e.message ? e.message : String(e));
                                }
                            })()
                        """.trimIndent()
                        evalWv.evaluateJavascript(wrapped) { v ->
                            evalWv.destroy()
                            if (!cont.isActive) return@evaluateJavascript
                            val decoded = if (v != null && v.startsWith("\"") && v.endsWith("\"")) {
                                try { JSONObject("{\"v\":$v}").optString("v") } catch (_: Throwable) { v }
                            } else v.orEmpty()
                            cont.resume(decoded)
                        }
                    } catch (t: Throwable) {
                        if (cont.isActive) cont.resume("ERROR: ${t.message}")
                    }
                }
            }
        } ?: "ERROR: JS execution timed out"

        val isErr = result.startsWith("ERROR:")
        db.addAuditEvent("local", OpenDuetDatabase.DEFAULT_BOT_ID, "computer_run_command", cmd, if (isErr) "js_error" else "exit=0")
        return JSONObject().apply {
            put("ok", true)
            put("exitCode", if (isErr) 1 else 0)
            put("stdout", if (isErr) "" else result)
            put("stderr", if (isErr) result else "")
            put("output", result)
            put("truncated", false)
            put("timedOut", false)
        }
    }
}
