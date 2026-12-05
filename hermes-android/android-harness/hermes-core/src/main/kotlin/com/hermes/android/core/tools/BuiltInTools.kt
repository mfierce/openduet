package com.hermes.android.core.tools

import com.hermes.android.core.cron.CronExpression
import com.hermes.android.core.model.CronJob
import com.hermes.android.core.model.TodoItem
import com.hermes.android.core.model.TurnEvent
import com.hermes.android.core.provider.HermesHttp
import com.hermes.android.core.provider.stringOrNull
import com.hermes.android.core.scope.HermesConstants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.net.InetAddress
import java.net.URI
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Port of Hermes Agent's built-in tool suite (`tools/file_tools.py`, `terminal_tool.py`,
 * `web_tools.py`, `memory_tool.py`, `skill_manager_tool.py`, `skills_tool.py`,
 * `session_search_tool.py`, `todo_tool.py`, `delegate_task_tool.py`, `cronjob_tools.py`,
 * and `browser_url_policy.py`).
 */
object BuiltInTools {
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    fun all(): List<ToolDefinition> = listOf(
        fileRead(),
        fileWrite(),
        fileDelete(),
        filePatch(),
        fileList(),
        fileSearch(),
        terminalTool(),
        webFetch(),
        webSearch(),
        browserNavigate(),
        browserSnapshot(),
        browserClick(),
        browserType(),
        browserEval(),
        browserScroll(),
        browserPress(),
        browserBack(),
        browserSignIn(),
        memoryRead(),
        memoryWrite(),
        memoryReplace(),
        skillList(),
        skillView(),
        skillManage(),
        sessionSearch(),
        todoManage(),
        cronManage(),
        delegateTask(),
    ) + ExtraTools.all()

    private fun schema(
        props: Map<String, JsonObject>,
        required: List<String> = emptyList(),
    ): JsonObject = buildJsonObject {
        put("type", "object")
        put("properties", buildJsonObject {
            for ((k, v) in props) put(k, v)
        })
        if (required.isNotEmpty()) {
            put("required", buildJsonArray { required.forEach { add(JsonPrimitive(it)) } })
        }
    }

    private fun strProp(desc: String) = buildJsonObject {
        put("type", "string")
        put("description", desc)
    }

    private fun intProp(desc: String) = buildJsonObject {
        put("type", "integer")
        put("description", desc)
    }

    private fun boolProp(desc: String) = buildJsonObject {
        put("type", "boolean")
        put("description", desc)
    }

    private fun fileRead() = ToolDefinition(
        name = "file_read",
        description = "Read UTF-8 text from a workspace file with optional 1-based start_line and end_line window.",
        toolset = "files",
        isReadOnly = true,
        parameters = schema(
            mapOf(
                "path" to strProp("Relative path inside workspace"),
                "start_line" to intProp("Optional 1-based start line"),
                "end_line" to intProp("Optional 1-based end line (inclusive)"),
            ),
            required = listOf("path"),
        ),
        execute = { args, ctx ->
            val rel = args["path"]!!.jsonPrimitive.content
            val target = ctx.checkpointManager.resolveWorkspacePath(rel)
                ?: return@ToolDefinition """{"ok":false,"error":"Path escapes sandboxed workspace."}"""
            if (!target.exists() || !target.isFile) {
                return@ToolDefinition """{"ok":false,"error":"File not found: $rel"}"""
            }
            val bytes = target.readBytes()
            val sampleLen = minOf(bytes.size, 2048)
            val isBinary = (0 until sampleLen).any { bytes[it] == 0.toByte() }
            if (isBinary) {
                return@ToolDefinition """{"ok":false,"error":"Binary file cannot be read as UTF-8 text ($rel, ${bytes.size} bytes)."}"""
            }
            val lines = bytes.toString(Charsets.UTF_8).lines()
            val start = (args["start_line"]?.jsonPrimitive?.intOrNull ?: 1).coerceAtLeast(1)
            val end = (args["end_line"]?.jsonPrimitive?.intOrNull ?: minOf(lines.size, start + 299)).coerceAtMost(lines.size)
            val slice = if (start <= end && lines.isNotEmpty()) {
                (start..end).joinToString("\n") { ln -> "$ln: ${lines[ln - 1]}" }
            } else ""
            buildJsonObject {
                put("ok", true)
                put("path", rel)
                put("total_lines", lines.size)
                put("showing", "$start-$end")
                put("content", slice.take(HermesConstants.MAX_TOOL_OUTPUT_CHARS))
            }.toString()
        }
    )

    private fun fileWrite() = ToolDefinition(
        name = "file_write",
        description = "Write or overwrite a file in workspace (creates an automatic rollback checkpoint first).",
        toolset = "files",
        isReadOnly = false,
        targetPathExtractor = { it["path"]?.jsonPrimitive?.content },
        parameters = schema(
            mapOf(
                "path" to strProp("Relative path inside workspace"),
                "content" to strProp("Full file text to write"),
                "append" to boolProp("Append instead of overwriting (default false)"),
            ),
            required = listOf("path", "content"),
        ),
        execute = { args, ctx ->
            val rel = args["path"]!!.jsonPrimitive.content
            val content = args["content"]!!.jsonPrimitive.content
            val append = args["append"]?.jsonPrimitive?.booleanOrNull ?: false
            val target = ctx.checkpointManager.resolveWorkspacePath(rel)
                ?: return@ToolDefinition """{"ok":false,"error":"Path escapes sandboxed workspace."}"""
            val cp = ctx.checkpointManager.snapshotBeforeWrite(ctx.sessionId, rel, "file_write")
            target.parentFile?.mkdirs()
            if (append && target.exists()) target.appendText(content, Charsets.UTF_8)
            else target.writeText(content, Charsets.UTF_8)
            buildJsonObject {
                put("ok", true)
                put("path", rel)
                put("bytes", target.length())
                cp?.let { put("checkpoint_id", it.id) }
            }.toString()
        }
    )

    private fun fileDelete() = ToolDefinition(
        name = "file_delete",
        description = "Delete a workspace file or empty directory with explicit approval. Files get a rollback checkpoint first.",
        toolset = "files",
        isReadOnly = false,
        requiresExplicitApproval = true,
        targetPathExtractor = { it["path"]?.jsonPrimitive?.content },
        parameters = schema(
            mapOf("path" to strProp("Relative file or empty-directory path inside workspace")),
            required = listOf("path"),
        ),
        execute = { args, ctx ->
            val rel = args["path"]!!.jsonPrimitive.content
            runCatching { ctx.checkpointManager.deleteWorkspaceEntry(ctx.sessionId, rel) }.fold(
                onSuccess = { cp ->
                    buildJsonObject {
                        put("ok", true)
                        put("path", rel)
                        put("deleted", true)
                        cp?.let { put("checkpoint_id", it.id) }
                    }.toString()
                },
                onFailure = {
                    """{"ok":false,"error":${Json.encodeToString(it.message ?: "Delete failed")}}"""
                },
            )
        }
    )

    private fun filePatch() = ToolDefinition(
        name = "file_patch",
        description = "Replace an exact target snippet inside an existing workspace file (creates automatic checkpoint).",
        toolset = "files",
        isReadOnly = false,
        targetPathExtractor = { it["path"]?.jsonPrimitive?.content },
        parameters = schema(
            mapOf(
                "path" to strProp("Relative path inside workspace"),
                "target" to strProp("Exact substring to replace"),
                "replacement" to strProp("Replacement text"),
                "replace_all" to boolProp("Replace all occurrences (default false)"),
            ),
            required = listOf("path", "target", "replacement"),
        ),
        execute = { args, ctx ->
            val rel = args["path"]!!.jsonPrimitive.content
            val targetText = args["target"]!!.jsonPrimitive.content
            val replacement = args["replacement"]!!.jsonPrimitive.content
            val replaceAll = args["replace_all"]?.jsonPrimitive?.booleanOrNull ?: false
            val file = ctx.checkpointManager.resolveWorkspacePath(rel)
                ?: return@ToolDefinition """{"ok":false,"error":"Path escapes sandboxed workspace."}"""
            if (!file.exists() || !file.isFile) {
                return@ToolDefinition """{"ok":false,"error":"File not found: $rel"}"""
            }
            val raw = file.readText(Charsets.UTF_8)
            if (!raw.contains(targetText)) {
                return@ToolDefinition """{"ok":false,"error":"Target snippet not found in $rel"}"""
            }
            val cp = ctx.checkpointManager.snapshotBeforeWrite(ctx.sessionId, rel, "file_patch")
            val updated = if (replaceAll) raw.replace(targetText, replacement) else raw.replaceFirst(targetText, replacement)
            file.writeText(updated, Charsets.UTF_8)
            buildJsonObject {
                put("ok", true)
                put("path", rel)
                put("bytes", file.length())
                cp?.let { put("checkpoint_id", it.id) }
            }.toString()
        }
    )

    private fun fileList() = ToolDefinition(
        name = "file_list",
        description = "List files and directories inside workspace (up to 200 entries).",
        toolset = "files",
        isReadOnly = true,
        parameters = schema(
            mapOf(
                "path" to strProp("Optional relative subdirectory inside workspace"),
                "recursive" to boolProp("List recursively (default false)"),
            )
        ),
        execute = { args, ctx ->
            val rel = args["path"]?.jsonPrimitive?.content.orEmpty()
            val recursive = args["recursive"]?.jsonPrimitive?.booleanOrNull ?: false
            val dir = ctx.checkpointManager.resolveWorkspacePath(rel)
                ?: return@ToolDefinition """{"ok":false,"error":"Path escapes workspace."}"""
            if (!dir.exists() || !dir.isDirectory) {
                return@ToolDefinition """{"ok":false,"error":"Directory not found: $rel"}"""
            }
            val items = if (recursive) {
                dir.walkTopDown().filter { it != dir }.take(200).toList()
            } else {
                dir.listFiles()?.sortedWith(compareBy({ !it.isDirectory }, { it.name }))?.take(200) ?: emptyList()
            }
            buildJsonObject {
                put("ok", true)
                put("entries", buildJsonArray {
                    for (f in items) {
                        add(buildJsonObject {
                            put("path", f.relativeTo(ctx.scope.workspaceDir).path.replace('\\', '/'))
                            put("kind", if (f.isDirectory) "dir" else "file")
                            put("bytes", if (f.isDirectory) 0L else f.length())
                        })
                    }
                })
            }.toString()
        }
    )

    private fun fileSearch() = ToolDefinition(
        name = "file_search",
        description = "Regex grep across workspace text files (returns up to 80 matching lines).",
        toolset = "files",
        isReadOnly = true,
        parameters = schema(
            mapOf(
                "pattern" to strProp("Regex or plain text search pattern"),
                "path" to strProp("Optional relative subdirectory"),
            ),
            required = listOf("pattern"),
        ),
        execute = { args, ctx ->
            val pattern = args["pattern"]!!.jsonPrimitive.content
            val rel = args["path"]?.jsonPrimitive?.content.orEmpty()
            val root = ctx.checkpointManager.resolveWorkspacePath(rel)
                ?: return@ToolDefinition """{"ok":false,"error":"Path escapes workspace."}"""
            val regex = runCatching { Regex(pattern, RegexOption.IGNORE_CASE) }
                .getOrElse { Regex(Regex.escape(pattern), RegexOption.IGNORE_CASE) }
            val matches = buildJsonArray {
                var count = 0
                for (f in root.walkTopDown()) {
                    if (count >= 80) break
                    if (!f.isFile || f.length() > 512_000) continue
                    val lines = runCatching { f.readLines(Charsets.UTF_8) }.getOrNull() ?: continue
                    val relPath = f.relativeTo(ctx.scope.workspaceDir).path.replace('\\', '/')
                    for ((idx, line) in lines.withIndex()) {
                        if (regex.containsMatchIn(line)) {
                            add(buildJsonObject {
                                put("path", relPath)
                                put("line", idx + 1)
                                put("text", line.take(240))
                            })
                            count++
                            if (count >= 80) break
                        }
                    }
                }
            }
            buildJsonObject {
                put("ok", true)
                put("count", matches.size)
                put("matches", matches)
            }.toString()
        }
    )

    private fun terminalTool() = ToolDefinition(
        name = "terminal",
        description = "Execute an on-device shell command (Toybox POSIX or `node -e` / `js` via embedded V8 on Android), starting in the workspace. Android app permissions apply; working directory alone is not confinement.",
        toolset = "terminal",
        isReadOnly = false,
        requiresExplicitApproval = false,
        parameters = schema(
            mapOf(
                "command" to strProp("Shell command to execute inside workspace"),
                "timeout_seconds" to intProp("Timeout in seconds (default 20, max 60)"),
            ),
            required = listOf("command"),
        ),
        execute = { args, ctx ->
            val cmd = args["command"]!!.jsonPrimitive.content
            val timeout = (args["timeout_seconds"]?.jsonPrimitive?.intOrNull ?: 20).coerceIn(1, 60)
            val env = mapOf(
                "HOME" to ctx.scope.workspaceDir.absolutePath,
                "WORKSPACE" to ctx.scope.workspaceDir.absolutePath,
                "HERMES_PROFILE" to ctx.scope.profileName,
            )
            val out = ctx.terminalBackend.run(cmd, ctx.scope.workspaceDir, env, timeout)
            buildJsonObject {
                put("ok", out.exitCode == 0 && !out.timedOut)
                put("exit_code", out.exitCode)
                put("timed_out", out.timedOut)
                put("output", out.output)
            }.toString()
        }
    )

    /**
     * Port of `tools/browser_url_policy.py`: blocks private/loopback/link-local SSRF targets.
     */
    private val noRedirectHttpClient by lazy {
        HermesHttp.client.newBuilder().followRedirects(false).followSslRedirects(false).build()
    }

    fun validatePublicHttpUrl(rawUrl: String): Result<URI> {
        val uri = runCatching { URI(rawUrl.trim()) }.getOrElse {
            return Result.failure(IllegalArgumentException("Invalid URL: $rawUrl"))
        }
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") {
            return Result.failure(SecurityException("Only http/https URLs are permitted (got '$scheme')."))
        }
        val host = uri.host?.lowercase() ?: return Result.failure(IllegalArgumentException("URL missing host."))
        if (host == "localhost" || host.endsWith(".local") || host.endsWith(".internal")) {
            return Result.failure(SecurityException("Blocked loopback/local host '$host'."))
        }
        val resolved = runCatching { InetAddress.getAllByName(host) }.getOrNull().orEmpty()
        for (addr in resolved) {
            if (addr.isLoopbackAddress || addr.isSiteLocalAddress || addr.isLinkLocalAddress || addr.isAnyLocalAddress) {
                return Result.failure(SecurityException("Blocked private/internal IP address for '$host'."))
            }
        }
        return Result.success(uri)
    }

    private fun webFetch() = ToolDefinition(
        name = "web_fetch",
        description = "Fetch a public web page via HTTPS and return clean extracted Markdown/text (SSRF-guarded).",
        toolset = "web",
        isReadOnly = true,
        parameters = schema(
            mapOf(
                "url" to strProp("Public HTTP or HTTPS URL"),
                "max_chars" to intProp("Maximum returned characters (default 14000)"),
            ),
            required = listOf("url"),
        ),
        execute = { args, _ ->
            val rawUrl = args["url"]!!.jsonPrimitive.content
            val maxChars = (args["max_chars"]?.jsonPrimitive?.intOrNull ?: 14_000).coerceIn(500, 24_000)
            val valid = validatePublicHttpUrl(rawUrl)
            if (valid.isFailure) {
                return@ToolDefinition """{"ok":false,"error":${Json.encodeToString(valid.exceptionOrNull()?.message ?: "Blocked URL")}}"""
            }
            withContext(Dispatchers.IO) {
                runCatching {
                    // Follow redirects manually so every hop is re-validated (SSRF guard).
                    var current = rawUrl
                    var result: String? = null
                    for (hop in 0..5) {
                        val req = Request.Builder()
                            .url(current)
                            .header("User-Agent", "Mozilla/5.0 (compatible; HermesAndroid/1.0)")
                            .get()
                            .build()
                        val resp = noRedirectHttpClient.newCall(req).execute()
                        if (!resp.isRedirect) {
                            result = resp.use {
                                val body = it.body?.string().orEmpty()
                                val cleaned = stripHtmlToText(body).take(maxChars)
                                buildJsonObject {
                                    put("ok", it.isSuccessful)
                                    put("status", it.code)
                                    put("url", current)
                                    put("content", cleaned)
                                }.toString()
                            }
                            break
                        }
                        val location = resp.header("Location")
                        resp.close()
                        if (location.isNullOrBlank()) {
                            result = """{"ok":false,"error":"Redirect without Location header"}"""
                            break
                        }
                        val next = URI(current).resolve(location).toString()
                        val check = validatePublicHttpUrl(next)
                        if (check.isFailure) {
                            result = """{"ok":false,"error":${Json.encodeToString(check.exceptionOrNull()?.message ?: "Blocked redirect")}}"""
                            break
                        }
                        current = next
                    }
                    result ?: """{"ok":false,"error":"Too many redirects"}"""
                }.getOrElse {
                    """{"ok":false,"error":${Json.encodeToString(it.message ?: "Fetch failed")}}"""
                }
            }
        }
    )

    private fun webSearch() = ToolDefinition(
        name = "web_search",
        description = "Search the public web directly from device (Tavily/Brave/SearXNG if configured, else DuckDuckGo HTML).",
        toolset = "web",
        isReadOnly = true,
        parameters = schema(
            mapOf(
                "query" to strProp("Search query"),
                "limit" to intProp("Max results (default 6)"),
            ),
            required = listOf("query"),
        ),
        execute = { args, ctx ->
            val query = args["query"]!!.jsonPrimitive.content.trim()
            val limit = (args["limit"]?.jsonPrimitive?.intOrNull ?: 6).coerceIn(1, 12)
            withContext(Dispatchers.IO) {
                when {
                    ctx.config.tavilyApiKey.isNotBlank() -> searchTavily(query, limit, ctx.config.tavilyApiKey)
                    ctx.config.braveApiKey.isNotBlank() -> searchBrave(query, limit, ctx.config.braveApiKey)
                    ctx.config.searxngUrl.isNotBlank() -> searchSearxng(query, limit, ctx.config.searxngUrl)
                    else -> searchDuckDuckGoHtml(query, limit)
                }
            }
        }
    )

    private fun searchTavily(query: String, limit: Int, apiKey: String): String = runCatching {
        val payload = buildJsonObject {
            put("api_key", apiKey)
            put("query", query)
            put("max_results", limit)
        }.toString()
        val req = Request.Builder()
            .url("https://api.tavily.com/search")
            .post(payload.toRequestBody(HermesHttp.mediaTypeJson))
            .build()
        HermesHttp.client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            val obj = json.parseToJsonElement(raw).jsonObject
            val results = obj["results"]?.jsonArray ?: buildJsonArray {}
            buildJsonObject {
                put("ok", resp.isSuccessful)
                put("provider", "tavily")
                put("results", results)
            }.toString()
        }
    }.getOrElse { """{"ok":false,"error":${Json.encodeToString(it.message ?: "Tavily error")}}""" }

    private fun searchBrave(query: String, limit: Int, apiKey: String): String = runCatching {
        val url = "https://api.search.brave.com/res/v1/web/search?q=${URLEncoder.encode(query, "UTF-8")}&count=$limit"
        val req = Request.Builder()
            .url(url)
            .header("X-Subscription-Token", apiKey)
            .header("Accept", "application/json")
            .get().build()
        HermesHttp.client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            val obj = json.parseToJsonElement(raw).jsonObject
            val webResults = obj["web"]?.jsonObject?.get("results")?.jsonArray ?: buildJsonArray {}
            buildJsonObject {
                put("ok", resp.isSuccessful)
                put("provider", "brave")
                put("results", buildJsonArray {
                    webResults.take(limit).forEach { el ->
                        val r = el.jsonObject
                        add(buildJsonObject {
                            put("title", r["title"]?.jsonPrimitive?.content.orEmpty())
                            put("url", r["url"]?.jsonPrimitive?.content.orEmpty())
                            put("snippet", r["description"]?.jsonPrimitive?.content.orEmpty())
                        })
                    }
                })
            }.toString()
        }
    }.getOrElse { """{"ok":false,"error":${Json.encodeToString(it.message ?: "Brave error")}}""" }

    private fun searchSearxng(query: String, limit: Int, baseUrl: String): String = runCatching {
        val url = "${baseUrl.trimEnd('/')}/search?q=${URLEncoder.encode(query, "UTF-8")}&format=json"
        val req = Request.Builder().url(url).get().build()
        HermesHttp.client.newCall(req).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            val obj = json.parseToJsonElement(raw).jsonObject
            val arr = obj["results"]?.jsonArray ?: buildJsonArray {}
            buildJsonObject {
                put("ok", resp.isSuccessful)
                put("provider", "searxng")
                put("results", buildJsonArray {
                    arr.take(limit).forEach { el ->
                        val r = el.jsonObject
                        add(buildJsonObject {
                            put("title", r["title"]?.jsonPrimitive?.content.orEmpty())
                            put("url", r["url"]?.jsonPrimitive?.content.orEmpty())
                            put("snippet", r["content"]?.jsonPrimitive?.content.orEmpty())
                        })
                    }
                })
            }.toString()
        }
    }.getOrElse { """{"ok":false,"error":${Json.encodeToString(it.message ?: "SearXNG error")}}""" }

    private fun searchDuckDuckGoHtml(query: String, limit: Int): String = runCatching {
        val url = "https://html.duckduckgo.com/html/?q=${URLEncoder.encode(query, "UTF-8")}"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Linux; Android 15) AppleWebKit/537.36 Chrome/126.0 Mobile Safari/537.36")
            .get().build()
        HermesHttp.client.newCall(req).execute().use { resp ->
            val html = resp.body?.string().orEmpty()
            val linkRegex = Regex("""<a[^>]+class="result__a"[^>]+href="([^"]+)"[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
            val snipRegex = Regex("""<a[^>]+class="result__snippet"[^>]*>(.*?)</a>""", RegexOption.DOT_MATCHES_ALL)
            val links = linkRegex.findAll(html).toList()
            val snips = snipRegex.findAll(html).toList()
            buildJsonObject {
                put("ok", resp.isSuccessful)
                put("provider", "duckduckgo")
                put("results", buildJsonArray {
                    for (i in 0 until minOf(limit, links.size)) {
                        val m = links[i]
                        val href = unwrapDuckDuckGoUrl(m.groupValues[1].replace("&amp;", "&"))
                        val title = stripHtmlToText(m.groupValues[2])
                        val snippet = if (i < snips.size) stripHtmlToText(snips[i].groupValues[1]) else ""
                        add(buildJsonObject {
                            put("title", title)
                            put("url", href)
                            put("snippet", snippet)
                        })
                    }
                })
            }.toString()
        }
    }.getOrElse { """{"ok":false,"error":${Json.encodeToString(it.message ?: "Search failed")}}""" }

    internal fun unwrapDuckDuckGoUrl(rawHref: String): String {
        val trimmed = rawHref.trim()
        val uddgMatch = Regex("""[?&]uddg=([^&]+)""").find(trimmed)
        if (uddgMatch != null) {
            val decoded = runCatching { URLDecoder.decode(uddgMatch.groupValues[1], "UTF-8") }.getOrNull()
            if (!decoded.isNullOrBlank() && (decoded.startsWith("http://") || decoded.startsWith("https://"))) {
                return decoded
            }
        }
        return when {
            trimmed.startsWith("//") -> "https:$trimmed"
            trimmed.startsWith("/") -> "https://duckduckgo.com$trimmed"
            else -> trimmed
        }
    }

    internal fun stripHtmlToText(html: String): String {
        var text = html
            .replace(Regex("""(?is)<script[^>]*>.*?</script>"""), " ")
            .replace(Regex("""(?is)<style[^>]*>.*?</style>"""), " ")
            .replace(Regex("""(?i)<br\s*/?>|</p>|</div>|</li>|</h[1-6]>"""), "\n")
            .replace(Regex("""<[^>]+>"""), " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&nbsp;", " ")
        text = text.replace(Regex("""[ \t]+"""), " ")
        text = text.replace(Regex("""\n{3,}"""), "\n\n")
        return text.trim()
    }

    private fun browserNavigate() = ToolDefinition(
        name = "browser_navigate",
        description = "Navigate the on-device headless WebView browser to a public URL and return page snapshot refs.",
        toolset = "browser",
        isReadOnly = false,
        parameters = schema(mapOf("url" to strProp("Public HTTP/HTTPS URL")), required = listOf("url")),
        execute = { args, ctx ->
            val url = args["url"]!!.jsonPrimitive.content
            val valid = validatePublicHttpUrl(url)
            if (valid.isFailure) {
                """{"ok":false,"error":${Json.encodeToString(valid.exceptionOrNull()?.message ?: "Blocked URL")}}"""
            } else {
                ctx.browserBackend.navigate(url)
            }
        }
    )

    private fun browserSnapshot() = ToolDefinition(
        name = "browser_snapshot",
        description = "Capture interactive DOM element refs (@e1, @e2...) and visible text from the active headless browser tab.",
        toolset = "browser",
        isReadOnly = true,
        parameters = schema(emptyMap()),
        execute = { _, ctx -> ctx.browserBackend.snapshot() }
    )

    private fun browserClick() = ToolDefinition(
        name = "browser_click",
        description = "Click an element in the active headless browser tab by @ref or CSS selector.",
        toolset = "browser",
        isReadOnly = false,
        parameters = schema(mapOf("target" to strProp("@e1 ref or CSS selector")), required = listOf("target")),
        execute = { args, ctx -> ctx.browserBackend.click(args["target"]!!.jsonPrimitive.content) }
    )

    private fun browserType() = ToolDefinition(
        name = "browser_type",
        description = "Type text into an input element in the active headless browser tab by @ref or CSS selector.",
        toolset = "browser",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "target" to strProp("@e1 ref or CSS selector"),
                "text" to strProp("Text to fill"),
                "clear_first" to boolProp("Clear existing text first (default true)"),
            ),
            required = listOf("target", "text"),
        ),
        execute = { args, ctx ->
            ctx.browserBackend.type(
                args["target"]!!.jsonPrimitive.content,
                args["text"]!!.jsonPrimitive.content,
                args["clear_first"]?.jsonPrimitive?.booleanOrNull ?: true
            )
        }
    )

    private fun browserEval() = ToolDefinition(
        name = "browser_eval",
        description = "Evaluate JavaScript inside the active headless browser tab and return the result.",
        toolset = "browser",
        isReadOnly = false,
        parameters = schema(mapOf("script" to strProp("JavaScript expression or IIFE")), required = listOf("script")),
        execute = { args, ctx -> ctx.browserBackend.evaluate(args["script"]!!.jsonPrimitive.content) }
    )

    private fun browserScroll() = ToolDefinition(
        name = "browser_scroll",
        description = "Scroll the active headless browser page vertically (positive delta_y scrolls down, negative scrolls up).",
        toolset = "browser",
        isReadOnly = false,
        parameters = schema(mapOf("delta_y" to intProp("Vertical pixels to scroll (default 550)")), required = emptyList()),
        execute = { args, ctx ->
            val dy = args["delta_y"]?.jsonPrimitive?.intOrNull ?: 550
            ctx.browserBackend.scroll(dy)
        }
    )

    private fun browserPress() = ToolDefinition(
        name = "browser_press",
        description = "Press a keyboard key (such as 'Enter', 'Escape', 'Tab', 'ArrowDown') in the active browser tab.",
        toolset = "browser",
        isReadOnly = false,
        parameters = schema(mapOf("key" to strProp("Key name e.g. 'Enter'")), required = listOf("key")),
        execute = { args, ctx -> ctx.browserBackend.pressKey(args["key"]!!.jsonPrimitive.content) }
    )

    private fun browserBack() = ToolDefinition(
        name = "browser_back",
        description = "Navigate back to the previous page in the headless browser's history and return its snapshot.",
        toolset = "browser",
        isReadOnly = false,
        parameters = schema(emptyMap()),
        execute = { _, ctx -> ctx.browserBackend.goBack() }
    )

    private fun browserSignIn() = ToolDefinition(
        name = "browser_sign_in",
        description = "Fill login credentials on the current browser page using the user's encrypted password vault for a site domain. Zero-knowledge: you never see the password.",
        toolset = "browser",
        isReadOnly = false,
        requiresExplicitApproval = true,
        parameters = schema(mapOf("site" to strProp("Site domain e.g. 'github.com'")), required = listOf("site")),
        execute = { args, ctx ->
            val site = args["site"]!!.jsonPrimitive.content.trim()
            val cred = ctx.siteCredentialLookup?.invoke(site)
                ?: return@ToolDefinition buildJsonObject {
                    put("ok", false)
                    put("error", "No saved login in encrypted vault for '$site'. Ask the user to save it under Settings -> Site Password Vault (never ask them to paste passwords in chat), or use Browser Take Control.")
                }.toString()
            ctx.browserBackend.fillLogin(cred.first, cred.second)
        }
    )

    private fun memoryRead() = ToolDefinition(
        name = "memory_read",
        description = "Read persisted MEMORY.md and USER.md contents plus character limits.",
        toolset = "memory",
        isReadOnly = true,
        parameters = schema(
            mapOf("target" to strProp("'memory' (default), 'user', or 'both'"))
        ),
        execute = { args, ctx ->
            val target = args["target"]?.jsonPrimitive?.content?.lowercase() ?: "both"
            val (mLen, mCap) = ctx.memoryStore.usage()
            val (uLen, uCap) = ctx.userStore.usage()
            buildJsonObject {
                put("ok", true)
                if (target == "memory" || target == "both") {
                    put("memory", ctx.memoryStore.read())
                    put("memory_usage", "$mLen/$mCap")
                }
                if (target == "user" || target == "both") {
                    put("user", ctx.userStore.read())
                    put("user_usage", "$uLen/$uCap")
                }
            }.toString()
        }
    )

    private fun memoryWrite() = ToolDefinition(
        name = "memory_write",
        description = "Add an enduring personal or environment fact to MEMORY.md or USER.md (persisted for future sessions; current prompt cache stays frozen).",
        toolset = "memory",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "target" to strProp("'memory' (default) or 'user'"),
                "entry" to strProp("Concise single fact or preference to remember"),
            ),
            required = listOf("entry"),
        ),
        execute = { args, ctx ->
            val target = args["target"]?.jsonPrimitive?.content?.lowercase() ?: "memory"
            val entry = args["entry"]!!.jsonPrimitive.content
            val store = if (target == "user") ctx.userStore else ctx.memoryStore
            val res = store.appendEntry(entry)
            if (res.isSuccess) {
                val (used, cap) = store.usage()
                buildJsonObject {
                    put("ok", true)
                    put("target", store.label)
                    put("usage", "$used/$cap")
                    put("cache_note", "Saved to disk; frozen current-session prompt remains unchanged until next session.")
                }.toString()
            } else {
                """{"ok":false,"error":${Json.encodeToString(res.exceptionOrNull()?.message ?: "Write failed")}}"""
            }
        }
    )

    private fun memoryReplace() = ToolDefinition(
        name = "memory_replace",
        description = "Update or delete an existing line in MEMORY.md or USER.md.",
        toolset = "memory",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "target" to strProp("'memory' or 'user'"),
                "old_text" to strProp("Exact substring to replace"),
                "new_text" to strProp("Replacement text (empty to remove)"),
            ),
            required = listOf("old_text", "new_text"),
        ),
        execute = { args, ctx ->
            val target = args["target"]?.jsonPrimitive?.content?.lowercase() ?: "memory"
            val store = if (target == "user") ctx.userStore else ctx.memoryStore
            val res = store.replaceEntry(
                args["old_text"]!!.jsonPrimitive.content,
                args["new_text"]!!.jsonPrimitive.content
            )
            if (res.isSuccess) """{"ok":true,"target":${Json.encodeToString(store.label)}}"""
            else """{"ok":false,"error":${Json.encodeToString(res.exceptionOrNull()?.message ?: "Replace failed")}}"""
        }
    )

    private fun skillList() = ToolDefinition(
        name = "skill_list",
        description = "List all available skills in this profile with name, category, and summary.",
        toolset = "skills",
        isReadOnly = true,
        parameters = schema(emptyMap()),
        execute = { _, ctx ->
            val skills = ctx.skillManager.listSkills()
            val usage = ctx.skillManager.readUsageCounts(ctx.scope.skillUsageFile)
            buildJsonObject {
                put("ok", true)
                put("skills", buildJsonArray {
                    for (s in skills) {
                        add(buildJsonObject {
                            put("name", s.meta.name)
                            put("category", s.meta.category)
                            put("description", s.meta.description)
                            put("version", s.meta.version)
                            put("uses", usage[s.meta.name] ?: 0)
                        })
                    }
                })
            }.toString()
        }
    )

    private fun skillView() = ToolDefinition(
        name = "skill_view",
        description = "Load the full Markdown instructions of a skill by name (progressive disclosure).",
        toolset = "skills",
        isReadOnly = true,
        parameters = schema(mapOf("name" to strProp("Skill slug name")), required = listOf("name")),
        execute = { args, ctx ->
            val name = args["name"]!!.jsonPrimitive.content
            val s = ctx.skillManager.viewSkill(name)
                ?: return@ToolDefinition """{"ok":false,"error":"Skill '$name' not found."}"""
            ctx.skillManager.recordUsage(s.meta.name, ctx.scope.skillUsageFile)
            buildJsonObject {
                put("ok", true)
                put("name", s.meta.name)
                put("category", s.meta.category)
                put("description", s.meta.description)
                put("body", s.body)
            }.toString()
        }
    )

    private fun skillManage() = ToolDefinition(
        name = "skill_manage",
        description = "Create, patch, or delete a reusable SKILL.md procedure in this profile's self-improving library.",
        toolset = "skills",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "action" to strProp("'create', 'patch', or 'delete'"),
                "name" to strProp("Lowercase hyphen-case skill name"),
                "description" to strProp("Short one-line description (for create)"),
                "category" to strProp("Category such as general, development, research, automation"),
                "body" to strProp("Full Markdown skill instructions (for create)"),
                "target" to strProp("Exact snippet to replace (for patch)"),
                "replacement" to strProp("Replacement snippet (for patch)"),
            ),
            required = listOf("action", "name"),
        ),
        execute = { args, ctx ->
            val action = args["action"]!!.jsonPrimitive.content.lowercase()
            val name = args["name"]!!.jsonPrimitive.content
            when (action) {
                "create" -> {
                    val desc = args["description"]?.jsonPrimitive?.content ?: "Reusable skill"
                    val cat = args["category"]?.jsonPrimitive?.content ?: "general"
                    val body = args["body"]?.jsonPrimitive?.content ?: ""
                    val res = ctx.skillManager.createSkill(name, desc, body, category = cat)
                    if (res.isSuccess) """{"ok":true,"action":"created","name":${Json.encodeToString(res.getOrThrow().meta.name)}}"""
                    else """{"ok":false,"error":${Json.encodeToString(res.exceptionOrNull()?.message ?: "Create failed")}}"""
                }
                "patch" -> {
                    val t = args["target"]?.jsonPrimitive?.content.orEmpty()
                    val r = args["replacement"]?.jsonPrimitive?.content.orEmpty()
                    val res = ctx.skillManager.patchSkill(name, t, r)
                    if (res.isSuccess) """{"ok":true,"action":"patched","name":${Json.encodeToString(name)}}"""
                    else """{"ok":false,"error":${Json.encodeToString(res.exceptionOrNull()?.message ?: "Patch failed")}}"""
                }
                "delete" -> {
                    val ok = ctx.skillManager.deleteSkill(name)
                    """{"ok":$ok,"action":"deleted","name":${Json.encodeToString(name)}}"""
                }
                else -> """{"ok":false,"error":"Unsupported action '$action'. Use create, patch, or delete."}"""
            }
        }
    )

    private fun sessionSearch() = ToolDefinition(
        name = "session_search",
        description = "Search past conversations in this profile's SQLite/FTS session database.",
        toolset = "sessions",
        isReadOnly = true,
        parameters = schema(
            mapOf(
                "query" to strProp("Keywords to match across previous session messages"),
                "limit" to intProp("Max results (default 10)"),
            ),
            required = listOf("query"),
        ),
        execute = { args, ctx ->
            val q = args["query"]!!.jsonPrimitive.content
            val limit = (args["limit"]?.jsonPrimitive?.intOrNull ?: 10).coerceIn(1, 30)
            val hits = ctx.sessionStore.searchMessages(ctx.scope.profileName, q, limit)
            buildJsonObject {
                put("ok", true)
                put("count", hits.size)
                put("hits", buildJsonArray {
                    for (h in hits) {
                        add(buildJsonObject {
                            put("session_id", h.sessionId)
                            put("title", h.title)
                            put("role", h.role)
                            put("snippet", h.snippet)
                        })
                    }
                })
            }.toString()
        }
    )

    private fun todoManage() = ToolDefinition(
        name = "todo_manage",
        description = "Read or update the structured task checklist for the current conversation.",
        toolset = "core",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "action" to strProp("'list' or 'set'"),
                "items" to buildJsonObject {
                    put("type", "array")
                    put("description", "Checklist items [{id, title, status: pending|in_progress|done, notes}]")
                    put("items", buildJsonObject { put("type", "object") })
                },
            ),
            required = listOf("action"),
        ),
        execute = { args, ctx ->
            val action = args["action"]!!.jsonPrimitive.content.lowercase()
            if (action == "set") {
                val arr = args["items"]?.jsonArray
                val list = arr?.mapIndexedNotNull { idx, el ->
                    val o = el as? JsonObject ?: return@mapIndexedNotNull null
                    TodoItem(
                        id = o["id"]?.jsonPrimitive?.content ?: "${idx + 1}",
                        title = o["title"]?.jsonPrimitive?.content ?: return@mapIndexedNotNull null,
                        status = o["status"]?.jsonPrimitive?.content ?: "pending",
                        notes = o["notes"]?.jsonPrimitive?.content.orEmpty(),
                    )
                } ?: emptyList()
                ctx.sessionStore.saveTodos(ctx.sessionId, list)
                ctx.onEvent(TurnEvent.TodoUpdated(list))
            }
            val current = ctx.sessionStore.getTodos(ctx.sessionId)
            buildJsonObject {
                put("ok", true)
                put("todos", buildJsonArray {
                    for (t in current) {
                        add(buildJsonObject {
                            put("id", t.id)
                            put("title", t.title)
                            put("status", t.status)
                            put("notes", t.notes)
                        })
                    }
                })
            }.toString()
        }
    )

    private fun cronManage() = ToolDefinition(
        name = "cron_manage",
        description = "Create, list, toggle, or delete autonomous scheduled background jobs (`min hour dom month dow`).",
        toolset = "cron",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "action" to strProp("'list', 'create', 'toggle', or 'delete'"),
                "job_id" to strProp("Job ID (for toggle/delete)"),
                "name" to strProp("Short job name (for create)"),
                "cron_expression" to strProp("Standard 5-field cron e.g. '0 9 * * *' (for create)"),
                "prompt" to strProp("Autonomous instruction executed when job fires (for create)"),
                "monitor_url" to strProp("Optional public URL to watch for content/price/availability changes before waking LLM"),
                "timezone" to strProp("Optional IANA timezone e.g. 'Asia/Kolkata'"),
                "missed_run_policy" to strProp("'RUN_ONCE' (default) or 'SKIP'"),
                "enabled" to boolProp("Enable or disable job (for toggle)"),
            ),
            required = listOf("action"),
        ),
        execute = { args, ctx ->
            when (val action = args["action"]!!.jsonPrimitive.content.lowercase()) {
                "list" -> {
                    val jobs = ctx.cronJobStore.listJobs(ctx.scope.profileName)
                    buildJsonObject {
                        put("ok", true)
                        put("jobs", buildJsonArray {
                            for (j in jobs) {
                                add(buildJsonObject {
                                    put("id", j.id)
                                    put("name", j.name)
                                    put("cron", j.cronExpression)
                                    put("enabled", j.enabled)
                                    if (j.monitorUrl.isNotBlank()) put("monitor_url", j.monitorUrl)
                                    put("next_run_at", j.nextRunAt)
                                })
                            }
                        })
                    }.toString()
                }
                "create" -> {
                    val name = args["name"].stringOrNull().orEmpty().ifBlank { "Scheduled Task" }
                    val expr = args["cron_expression"].stringOrNull().orEmpty().ifBlank { "0 9 * * *" }
                    val prompt = args["prompt"].stringOrNull().orEmpty()
                    val monitorUrl = args["monitor_url"].stringOrNull().orEmpty().trim()
                    val timezone = args["timezone"].stringOrNull().orEmpty().trim()
                    val policy = args["missed_run_policy"].stringOrNull()?.uppercase()?.takeIf { it in setOf("SKIP", "RUN_ONCE") } ?: "RUN_ONCE"
                    if (prompt.isBlank()) return@ToolDefinition """{"ok":false,"error":"prompt is required."}"""
                    if (monitorUrl.isNotBlank()) {
                        val validUrl = validatePublicHttpUrl(monitorUrl)
                        if (validUrl.isFailure) {
                            return@ToolDefinition """{"ok":false,"error":${Json.encodeToString(validUrl.exceptionOrNull()?.message ?: "Invalid monitor_url")}}"""
                        }
                    }
                    val parsed = CronExpression.parse(expr)
                        ?: return@ToolDefinition """{"ok":false,"error":"Invalid 5-field cron expression: $expr"}"""
                    val scan = com.hermes.android.core.approval.PromptScanner.scan(prompt)
                    if (!scan.safe) {
                        return@ToolDefinition """{"ok":false,"error":"Cron prompt rejected by PromptScanner: ${scan.findings.joinToString("; ")}"}"""
                    }
                    val zone = if (timezone.isBlank()) java.time.ZoneId.systemDefault()
                    else runCatching { java.time.ZoneId.of(timezone) }.getOrElse { java.time.ZoneId.systemDefault() }
                    val nextFire = parsed.nextFireTime(System.currentTimeMillis(), zone)
                    val job = CronJob(
                        profileName = ctx.scope.profileName,
                        name = name,
                        cronExpression = expr,
                        prompt = prompt,
                        enabled = true,
                        missedRunPolicy = policy,
                        monitorUrl = monitorUrl,
                        timezone = timezone,
                        nextRunAt = nextFire,
                    )
                    ctx.cronJobStore.upsertJob(job)
                    buildJsonObject {
                        put("ok", true)
                        put("job_id", job.id)
                        put("next_run_at", job.nextRunAt)
                    }.toString()
                }
                "toggle" -> {
                    val id = args["job_id"]?.jsonPrimitive?.content.orEmpty()
                    val existing = ctx.cronJobStore.getJob(id)
                        ?: return@ToolDefinition """{"ok":false,"error":"Job '$id' not found."}"""
                    val nextEnabled = args["enabled"]?.jsonPrimitive?.booleanOrNull ?: !existing.enabled
                    ctx.cronJobStore.upsertJob(existing.copy(enabled = nextEnabled))
                    """{"ok":true,"job_id":${Json.encodeToString(id)},"enabled":$nextEnabled}"""
                }
                "delete" -> {
                    val id = args["job_id"]?.jsonPrimitive?.content.orEmpty()
                    ctx.cronJobStore.deleteJob(id)
                    """{"ok":true,"deleted":${Json.encodeToString(id)}}"""
                }
                else -> """{"ok":false,"error":"Unknown cron action '$action'."}"""
            }
        }
    )

    private fun delegateTask() = ToolDefinition(
        name = "delegate_task",
        description = "Spawn one or up to 3 parallel isolated Hermes subagents with bounded iterations (no recursive delegation) to complete focused subtasks and return verified summaries.",
        toolset = "delegation",
        isReadOnly = false,
        parameters = schema(
            mapOf(
                "goal" to strProp("Single subtask goal (or omit when passing 'tasks')"),
                "role" to strProp("Short role label e.g. 'Researcher' or 'Code Editor'"),
                "tasks" to buildJsonObject {
                    put("type", "array")
                    put("description", "Optional batch of up to 3 parallel subtasks [{goal, role}]")
                    put("items", buildJsonObject { put("type", "object") })
                },
                "max_iterations" to intProp("Optional step cap (default 20)"),
            ),
            required = emptyList(),
        ),
        execute = { args, ctx ->
            if (ctx.delegateDepth > 0) {
                return@ToolDefinition """{"ok":false,"error":"Nested recursive delegation is disabled inside subagents."}"""
            }
            val runner = ctx.delegateRunner
                ?: return@ToolDefinition """{"ok":false,"error":"Delegate runner unavailable."}"""
            val maxIter = args["max_iterations"]?.jsonPrimitive?.intOrNull
            val batchArr = args["tasks"] as? kotlinx.serialization.json.JsonArray
            if (batchArr != null && batchArr.isNotEmpty()) {
                val specs = batchArr.take(HermesConstants.MAX_CONCURRENT_DELEGATES).mapNotNull { el ->
                    val o = el as? JsonObject ?: return@mapNotNull null
                    val g = o["goal"].stringOrNull()?.trim().orEmpty()
                    if (g.isEmpty()) null else g to (o["role"].stringOrNull()?.ifBlank { "Subagent" } ?: "Subagent")
                }
                if (specs.isEmpty()) return@ToolDefinition """{"ok":false,"error":"No valid {goal, role} items in tasks."}"""
                val results = coroutineScope {
                    specs.map { (g, r) -> async { r to runner(g, r, maxIter) } }.awaitAll()
                }
                buildJsonObject {
                    put("ok", true)
                    put("count", results.size)
                    put("results", buildJsonArray {
                        for ((role, summary) in results) {
                            add(buildJsonObject { put("role", role); put("summary", summary) })
                        }
                    })
                }.toString()
            } else {
                val goal = args["goal"].stringOrNull()?.trim().orEmpty()
                if (goal.isEmpty()) return@ToolDefinition """{"ok":false,"error":"Provide either 'goal' or 'tasks'."}"""
                val role = args["role"].stringOrNull()?.ifBlank { "Subagent" } ?: "Subagent"
                runner(goal, role, maxIter)
            }
        }
    )
}
