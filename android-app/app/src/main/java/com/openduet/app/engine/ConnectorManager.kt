package com.openduet.app.engine

import android.util.Log
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Manages live on-device external connectors:
 * - Custom MCP JSON-RPC HTTP servers (`initialize`, `tools/list`, `tools/call`)
 * - GitHub REST API via Personal Access Token
 * - Notion API via Integration Secret
 * - Custom REST API / Webhooks
 */
class ConnectorManager(private val db: OpenDuetDatabase) {
    companion object {
        private const val TAG = "ConnectorManager"
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    }

    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(35, TimeUnit.SECONDS)
        .build()

    fun listConnectorsJson(): JSONArray {
        val arr = JSONArray()
        for (c in db.listConnectors()) {
            val tools = try { JSONArray(c.toolsJson) } catch (_: Throwable) { JSONArray() }
            val toolNames = JSONArray()
            for (i in 0 until tools.length()) {
                toolNames.put(tools.optJSONObject(i)?.optString("name").orEmpty())
            }
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("kind", c.kind)
                    put("name", c.name)
                    put("endpoint", c.endpoint)
                    put("hasToken", c.token.isNotBlank())
                    put("toolCount", tools.length())
                    put("tools", toolNames)
                    put("status", c.status)
                    put("lastTestedAt", c.lastTestedAt ?: JSONObject.NULL)
                },
            )
        }
        return arr
    }

    fun addAndDiscoverConnector(kind: String, name: String, endpoint: String, token: String): JSONObject {
        val id = OpenDuetDatabase.newId("conn")
        val now = OpenDuetDatabase.nowIso()
        val (status, toolsArr, infoMsg) = when (kind.lowercase()) {
            "mcp" -> discoverMcpTools(endpoint, token)
            "github" -> testAndBuildGitHubTools(token)
            "notion" -> testAndBuildNotionTools(token)
            else -> Triple("connected", buildRestTool(id, name, endpoint), "REST endpoint ready")
        }
        val rec = OpenDuetDatabase.ConnectorRecord(
            id = id,
            kind = kind.lowercase(),
            name = name,
            endpoint = endpoint,
            token = token,
            toolsJson = toolsArr.toString(),
            status = status,
            lastTestedAt = now,
            createdAt = now,
        )
        db.saveConnector(rec)
        return JSONObject().apply {
            put("ok", status == "connected")
            put("message", infoMsg)
            put("connector", listConnectorsJson().let { list ->
                (0 until list.length()).map { list.getJSONObject(it) }.firstOrNull { it.optString("id") == id }
            })
        }
    }

    fun testConnector(id: String): JSONObject {
        val conn = db.listConnectors().firstOrNull { it.id == id }
            ?: return JSONObject().put("ok", false).put("message", "Connector not found")
        val (status, toolsArr, msg) = when (conn.kind) {
            "mcp" -> discoverMcpTools(conn.endpoint, conn.token)
            "github" -> testAndBuildGitHubTools(conn.token)
            "notion" -> testAndBuildNotionTools(conn.token)
            else -> testRestEndpoint(conn.endpoint, conn.token, conn.toolsJson)
        }
        db.saveConnector(
            conn.copy(
                toolsJson = toolsArr.toString(),
                status = status,
                lastTestedAt = OpenDuetDatabase.nowIso(),
            )
        )
        return JSONObject().put("ok", status == "connected").put("message", msg)
    }

    fun getDynamicToolDefinitions(): JSONArray {
        val out = JSONArray()
        for (c in db.listConnectors()) {
            if (c.status != "connected") continue
            val tools = try { JSONArray(c.toolsJson) } catch (_: Throwable) { continue }
            for (i in 0 until tools.length()) {
                val t = tools.optJSONObject(i) ?: continue
                val toolName = "conn_${sanitizeId(c.id)}__${sanitizeId(t.optString("name"))}"
                val desc = "[${c.name}] ${t.optString("description")}"
                val schema = t.optJSONObject("inputSchema")
                    ?: JSONObject().put("type", "object").put("properties", JSONObject())
                out.put(
                    JSONObject()
                        .put("type", "function")
                        .put(
                            "function",
                            JSONObject()
                                .put("name", toolName)
                                .put("description", desc)
                                .put("parameters", schema),
                        )
                )
            }
        }
        return out
    }

    fun executeDynamicTool(fullName: String, args: JSONObject): String? {
        if (!fullName.startsWith("conn_")) return null
        val rest = fullName.removePrefix("conn_")
        val sep = rest.indexOf("__")
        if (sep <= 0) return null
        val prefixId = rest.substring(0, sep)
        val rawToolName = rest.substring(sep + 2)

        val conn = db.listConnectors().firstOrNull { sanitizeId(it.id) == prefixId }
            ?: return JSONObject().put("error", "Connector no longer exists").toString()

        val tools = try { JSONArray(conn.toolsJson) } catch (_: Throwable) { JSONArray() }
        val matched = (0 until tools.length()).mapNotNull { tools.optJSONObject(it) }
            .firstOrNull { sanitizeId(it.optString("name")) == rawToolName }
        val origName = matched?.optString("name") ?: rawToolName

        return when (conn.kind) {
            "mcp" -> callMcpTool(conn.endpoint, conn.token, origName, args)
            "github" -> callGitHubTool(conn.token, origName, args)
            "notion" -> callNotionTool(conn.token, origName, args)
            else -> callRestTool(conn.endpoint, conn.token, args)
        }
    }

    private fun discoverMcpTools(endpoint: String, token: String): Triple<String, JSONArray, String> {
        return try {
            val initBody = JSONObject()
                .put("jsonrpc", "2.0")
                .put("id", 1)
                .put("method", "initialize")
                .put("params", JSONObject()
                    .put("protocolVersion", "2024-11-05")
                    .put("capabilities", JSONObject())
                    .put("clientInfo", JSONObject().put("name", "openduet-android").put("version", "1.0")))
            postJson(endpoint, token, initBody)

            val listBody = JSONObject()
                .put("jsonrpc", "2.0")
                .put("id", 2)
                .put("method", "tools/list")
                .put("params", JSONObject())
            val respStr = postJson(endpoint, token, listBody)
            val resp = JSONObject(respStr)
            val rawTools = resp.optJSONObject("result")?.optJSONArray("tools") ?: JSONArray()
            val out = JSONArray()
            for (i in 0 until rawTools.length()) {
                val t = rawTools.optJSONObject(i) ?: continue
                out.put(
                    JSONObject()
                        .put("name", t.optString("name"))
                        .put("description", t.optString("description"))
                        .put("inputSchema", t.optJSONObject("inputSchema") ?: JSONObject().put("type", "object").put("properties", JSONObject()))
                )
            }
            Triple("connected", out, "Discovered ${out.length()} MCP tools")
        } catch (t: Throwable) {
            Log.w(TAG, "MCP discovery error: ${t.message}")
            Triple("error", JSONArray(), "MCP error: ${t.message}")
        }
    }

    private fun callMcpTool(endpoint: String, token: String, toolName: String, args: JSONObject): String {
        return try {
            val body = JSONObject()
                .put("jsonrpc", "2.0")
                .put("id", System.currentTimeMillis())
                .put("method", "tools/call")
                .put("params", JSONObject().put("name", toolName).put("arguments", args))
            postJson(endpoint, token, body)
        } catch (t: Throwable) {
            JSONObject().put("error", t.message ?: "MCP call failed").toString()
        }
    }

    private fun testAndBuildGitHubTools(token: String): Triple<String, JSONArray, String> {
        val tools = JSONArray().apply {
            put(
                JSONObject()
                    .put("name", "search_repositories")
                    .put("description", "Search GitHub repositories")
                    .put("inputSchema", JSONObject().put("type", "object").put("properties", JSONObject().put("query", JSONObject().put("type", "string"))).put("required", JSONArray().put("query")))
            )
            put(
                JSONObject()
                    .put("name", "list_my_repos")
                    .put("description", "List repositories for the authenticated GitHub user")
                    .put("inputSchema", JSONObject().put("type", "object").put("properties", JSONObject()))
            )
            put(
                JSONObject()
                    .put("name", "get_issue")
                    .put("description", "Fetch details of a GitHub issue")
                    .put("inputSchema", JSONObject().put("type", "object").put("properties", JSONObject().put("owner", JSONObject().put("type", "string")).put("repo", JSONObject().put("type", "string")).put("number", JSONObject().put("type", "integer"))).put("required", JSONArray().put("owner").put("repo").put("number")))
            )
        }
        return try {
            val req = Request.Builder()
                .url("https://api.github.com/user")
                .header("Accept", "application/vnd.github+json")
                .header("Authorization", "Bearer $token")
                .build()
            http.newCall(req).execute().use { r ->
                if (!r.isSuccessful) Triple("error", tools, "GitHub auth failed (HTTP ${r.code})")
                else {
                    val login = JSONObject(r.body?.string().orEmpty()).optString("login", "user")
                    Triple("connected", tools, "Signed in as @$login")
                }
            }
        } catch (t: Throwable) {
            Triple("error", tools, "GitHub network error: ${t.message}")
        }
    }

    private fun callGitHubTool(token: String, name: String, args: JSONObject): String {
        val url = when (name) {
            "list_my_repos" -> "https://api.github.com/user/repos?sort=updated&per_page=15"
            "get_issue" -> "https://api.github.com/repos/${args.optString("owner")}/${args.optString("repo")}/issues/${args.optInt("number")}"
            else -> "https://api.github.com/search/repositories?q=${java.net.URLEncoder.encode(args.optString("query"), "UTF-8")}&per_page=10"
        }
        return getJson(url, token, mapOf("Accept" to "application/vnd.github+json"))
    }

    private fun testAndBuildNotionTools(token: String): Triple<String, JSONArray, String> {
        val tools = JSONArray().apply {
            put(
                JSONObject()
                    .put("name", "search")
                    .put("description", "Search Notion pages and databases")
                    .put("inputSchema", JSONObject().put("type", "object").put("properties", JSONObject().put("query", JSONObject().put("type", "string"))))
            )
        }
        return try {
            val req = Request.Builder()
                .url("https://api.notion.com/v1/users/me")
                .header("Authorization", "Bearer $token")
                .header("Notion-Version", "2022-06-28")
                .build()
            http.newCall(req).execute().use { r ->
                if (r.isSuccessful) Triple("connected", tools, "Notion workspace connected")
                else Triple("error", tools, "Notion auth failed (HTTP ${r.code})")
            }
        } catch (t: Throwable) {
            Triple("error", tools, "Notion error: ${t.message}")
        }
    }

    private fun callNotionTool(token: String, name: String, args: JSONObject): String {
        return try {
            val req = Request.Builder()
                .url("https://api.notion.com/v1/search")
                .header("Authorization", "Bearer $token")
                .header("Notion-Version", "2022-06-28")
                .post(JSONObject().put("query", args.optString("query")).toString().toRequestBody(JSON_MEDIA))
                .build()
            http.newCall(req).execute().use { r -> r.body?.string().orEmpty().take(12_000) }
        } catch (t: Throwable) {
            JSONObject().put("error", t.message).toString()
        }
    }

    private fun buildRestTool(id: String, name: String, endpoint: String): JSONArray = JSONArray().put(
        JSONObject()
            .put("name", "call_webhook")
            .put("description", "Send a GET or POST JSON request to $name ($endpoint)")
            .put("inputSchema", JSONObject().put("type", "object").put("properties", JSONObject()
                .put("method", JSONObject().put("type", "string"))
                .put("path", JSONObject().put("type", "string"))
                .put("body", JSONObject().put("type", "object"))))
    )

    private fun testRestEndpoint(endpoint: String, token: String, existingTools: String): Triple<String, JSONArray, String> {
        val arr = try { JSONArray(existingTools) } catch (_: Throwable) { JSONArray() }
        return try {
            val b = Request.Builder().url(endpoint)
            if (token.isNotBlank()) b.header("Authorization", "Bearer $token")
            http.newCall(b.build()).execute().use { r ->
                Triple(if (r.code < 500) "connected" else "error", arr, "HTTP ${r.code}")
            }
        } catch (t: Throwable) {
            Triple("error", arr, "Reachability failed: ${t.message}")
        }
    }

    private fun callRestTool(baseUrl: String, token: String, args: JSONObject): String {
        return try {
            val path = args.optString("path").trim()
            val fullUrl = if (path.startsWith("http")) path else baseUrl.trimEnd('/') + (if (path.isBlank()) "" else "/${path.trimStart('/')}")
            val method = args.optString("method", "POST").uppercase()
            val b = Request.Builder().url(fullUrl)
            if (token.isNotBlank()) b.header("Authorization", "Bearer $token")
            if (method == "GET") b.get()
            else b.method(method, (args.optJSONObject("body") ?: JSONObject()).toString().toRequestBody(JSON_MEDIA))
            http.newCall(b.build()).execute().use { r -> r.body?.string().orEmpty().take(12_000) }
        } catch (t: Throwable) {
            JSONObject().put("error", t.message).toString()
        }
    }

    private fun postJson(url: String, token: String, body: JSONObject): String {
        val b = Request.Builder().url(url).header("Content-Type", "application/json").header("Accept", "application/json, text/event-stream")
        if (token.isNotBlank()) b.header("Authorization", "Bearer $token")
        b.post(body.toString().toRequestBody(JSON_MEDIA))
        http.newCall(b.build()).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) throw RuntimeException("HTTP ${resp.code}: ${raw.take(200)}")
            // Unwrap SSE data lines if streamable HTTP returned event-stream
            if (raw.contains("data:")) {
                val dataLines = raw.lines().filter { it.startsWith("data:") }.map { it.removePrefix("data:").trim() }
                if (dataLines.isNotEmpty()) return dataLines.last()
            }
            return raw
        }
    }

    private fun getJson(url: String, token: String, extraHeaders: Map<String, String> = emptyMap()): String {
        return try {
            val b = Request.Builder().url(url)
            if (token.isNotBlank()) b.header("Authorization", "Bearer $token")
            extraHeaders.forEach { (k, v) -> b.header(k, v) }
            http.newCall(b.build()).execute().use { r -> r.body?.string().orEmpty().take(12_000) }
        } catch (t: Throwable) {
            JSONObject().put("error", t.message).toString()
        }
    }

    private fun sanitizeId(s: String): String = s.replace(Regex("[^A-Za-z0-9_]"), "_").take(32)
}
