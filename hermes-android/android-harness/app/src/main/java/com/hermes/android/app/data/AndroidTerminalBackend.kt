package com.hermes.android.app.data

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.WebView
import com.hermes.android.core.tools.ShellOutput
import com.hermes.android.core.tools.ShellProcessExecutor
import com.hermes.android.core.tools.TerminalBackend
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.io.File
import kotlin.coroutines.resume

/**
 * On-device Android terminal backend:
 * 1. Executes POSIX/Toybox shell commands via `/system/bin/sh -c` starting in `workspaceDir`.
 *    Android's app sandbox applies; working-directory selection is not filesystem confinement.
 * 2. Adapted from OpenDuet `SandboxExecutor`: intercepts `node -e`, `node <script.js>`, and `js ...`
 *    and evaluates them inside Android's built-in Chromium V8 engine (`WebView.evaluateJavascript`),
 *    capturing `console.log` and return values with zero external Node binary needed!
 */
class AndroidTerminalBackend(private val context: Context) : TerminalBackend {
    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())

    override suspend fun run(
        command: String,
        cwd: File,
        env: Map<String, String>,
        timeoutSeconds: Int,
    ): ShellOutput {
        val trimmed = command.trim()
        if (trimmed.isEmpty()) {
            return ShellOutput(exitCode = 1, output = "Empty shell command")
        }
        if (trimmed == "node" || trimmed.startsWith("node ") || trimmed == "js" || trimmed.startsWith("js ")) {
            return runEmbeddedJs(trimmed, cwd)
        }

        val shellEnv = env + mapOf(
            "HOME" to cwd.absolutePath,
            "TMPDIR" to appContext.cacheDir.absolutePath,
            "PATH" to "/system/bin:/system/xbin:/vendor/bin",
        )
        return ShellProcessExecutor.run(
            command = listOf("/system/bin/sh", "-c", trimmed),
            cwd = cwd,
            env = shellEnv,
            timeoutSeconds = timeoutSeconds,
        )
    }

    @SuppressLint("SetJavaScriptEnabled")
    private suspend fun runEmbeddedJs(cmd: String, cwd: File): ShellOutput {
        val code = when {
            cmd == "node" || cmd == "js" -> return ShellOutput(exitCode = 1, output = "Usage: node -e <code>, node <script.js>, or js <code>")
            cmd.startsWith("node -e ") -> cmd.removePrefix("node -e ").trim().removeSurrounding("\"").removeSurrounding("'")
            cmd.startsWith("js ") -> cmd.removePrefix("js ").trim()
            else -> {
                val rel = cmd.removePrefix("node ").trim().removeSurrounding("\"").removeSurrounding("'")
                val target = File(cwd, rel).canonicalFile
                val root = cwd.canonicalFile
                if (target == root || !target.path.startsWith(root.path + File.separator) || !target.exists() || !target.isFile) {
                    return ShellOutput(exitCode = 1, output = "JS script not found in workspace: $rel")
                }
                runCatching { target.readText(Charsets.UTF_8) }.getOrElse {
                    return ShellOutput(exitCode = 1, output = "Could not read JS script: ${it.message ?: "unknown error"}")
                }
            }
        }

        var timedOut = false
        val out = withTimeoutOrNull(8_000L) {
            suspendCancellableCoroutine<String> { cont ->
                var createdWebView: WebView? = null
                cont.invokeOnCancellation {
                    mainHandler.post {
                        createdWebView?.let { wv ->
                            runCatching {
                                wv.loadUrl("about:blank")
                                wv.stopLoading()
                                wv.destroy()
                            }
                        }
                        createdWebView = null
                    }
                }
                mainHandler.post {
                    if (!cont.isActive) return@post
                    try {
                        val wv = WebView(appContext)
                        createdWebView = wv
                        wv.settings.javaScriptEnabled = true
                        wv.settings.allowFileAccess = false
                        wv.settings.allowContentAccess = false
                        val wrapper = """
                            (function() {
                              var __logs = [];
                              var __fmt = function(args) { return Array.prototype.slice.call(args).map(function(x) { return typeof x === 'object' ? JSON.stringify(x) : String(x); }).join(' '); };
                              var console = {
                                log: function() { __logs.push(__fmt(arguments)); },
                                info: function() { __logs.push(__fmt(arguments)); },
                                warn: function() { __logs.push(__fmt(arguments)); },
                                error: function() { __logs.push(__fmt(arguments)); }
                              };
                              try {
                                var __r = eval(${JSONObject.quote(code)});
                                if (__logs.length > 0) return __logs.join('\n') + (__r !== undefined ? '\n' + String(__r) : '');
                                return __r === undefined ? '' : (typeof __r === 'object' ? JSON.stringify(__r, null, 2) : String(__r));
                              } catch (e) {
                                return 'ERROR: ' + (e && e.message ? e.message : String(e));
                              }
                            })()
                        """.trimIndent()
                        wv.evaluateJavascript(wrapper) { raw ->
                            createdWebView = null
                            runCatching { wv.destroy() }
                            if (!cont.isActive) return@evaluateJavascript
                            val decoded = if (raw != null && raw.startsWith("\"") && raw.endsWith("\"")) {
                                runCatching { JSONObject("{\"v\":$raw}").optString("v") }.getOrDefault(raw)
                            } else raw.orEmpty()
                            cont.resume(decoded)
                        }
                    } catch (t: Throwable) {
                        createdWebView?.let { runCatching { it.destroy() } }
                        createdWebView = null
                        if (cont.isActive) cont.resume("ERROR: ${t.message}")
                    }
                }
            }
        } ?: run {
            timedOut = true
            "ERROR: Embedded V8 JS execution timed out"
        }

        val isErr = out.startsWith("ERROR:")
        return ShellOutput(exitCode = if (timedOut) 124 else if (isErr) 1 else 0, output = out, timedOut = timedOut)
    }
}
