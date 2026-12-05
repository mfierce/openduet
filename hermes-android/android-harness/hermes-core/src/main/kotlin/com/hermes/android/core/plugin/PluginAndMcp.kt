package com.hermes.android.core.plugin

import com.hermes.android.core.model.ToolResult
import com.hermes.android.core.provider.HermesHttp
import com.hermes.android.core.provider.stringOrNull
import com.hermes.android.core.scope.McpServerConfig
import com.hermes.android.core.tools.ToolDefinition
import com.hermes.android.core.tools.ToolRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger

interface HermesHookListener {
    suspend fun onBeforeModelCall(sessionId: String, iteration: Int) {}
    suspend fun onAfterToolCall(sessionId: String, result: ToolResult) {}
    suspend fun onTurnCompleted(sessionId: String, finalResponse: String) {}
}

/**
 * Port of `hermes_cli/plugins.py` + `gateway/hooks.py` observer/lifecycle hooks without touching core.
 */
class HookBus {
    private val listeners = CopyOnWriteArrayList<HermesHookListener>()

    fun register(listener: HermesHookListener) {
        listeners += listener
    }

    suspend fun emitBeforeModelCall(sessionId: String, iteration: Int) {
        for (l in listeners) runCatching { l.onBeforeModelCall(sessionId, iteration) }
    }

    suspend fun emitAfterToolCall(sessionId: String, result: ToolResult) {
        for (l in listeners) runCatching { l.onAfterToolCall(sessionId, result) }
    }

    suspend fun emitTurnCompleted(sessionId: String, finalResponse: String) {
        for (l in listeners) runCatching { l.onTurnCompleted(sessionId, finalResponse) }
    }
}

interface HermesPlugin {
    val id: String
    val name: String
    fun register(registry: ToolRegistry, hooks: HookBus)
}

class PluginRegistry(
    private val toolRegistry: ToolRegistry,
    private val hookBus: HookBus,
) {
    private val loaded = CopyOnWriteArrayList<HermesPlugin>()

    fun install(plugin: HermesPlugin) {
        if (loaded.any { it.id == plugin.id }) return
        plugin.register(toolRegistry, hookBus)
        loaded += plugin
    }

    fun listPlugins(): List<HermesPlugin> = loaded.toList()
}

/**
 * Port of `tools/mcp/client.py`:
 * Serverless JSON-RPC 2.0 Streamable HTTP MCP client supporting `initialize`, `tools/list`,
 * and `tools/call`, registering discovered MCP tools cleanly into `ToolRegistry` under toolset `mcp`.
 */
class McpHttpClient {
    private val json = Json { ignoreUnknownKeys = true }
    private val rpcId = AtomicInteger(1)

    suspend fun connectAndRegister(
        server: McpServerConfig,
        registry: ToolRegistry,
    ): Result<List<String>> = withContext(Dispatchers.IO) {
        if (!server.enabled) return@withContext Result.success(emptyList())
        runCatching {
            val initParams = buildJsonObject {
                put("protocolVersion", "2024-11-05")
                put("capabilities", buildJsonObject {})
                put("clientInfo", buildJsonObject {
                    put("name", "hermes-android")
                    put("version", "1.0.0")
                })
            }
            val sessionHeader = postRpc(server, "initialize", initParams).second
            runCatching { postNotification(server, "notifications/initialized", sessionHeader) }

            val listResp = postRpc(server, "tools/list", buildJsonObject {}, sessionHeader).first
            val toolsArr = listResp["result"]?.jsonObject?.get("tools")?.jsonArray ?: JsonArray(emptyList())
            val registeredNames = mutableListOf<String>()

            val safePrefix = server.name.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').ifBlank { "mcp" }
            for (el in toolsArr) {
                val tObj = el as? JsonObject ?: continue
                val remoteName = tObj["name"].stringOrNull()?.takeIf { it.isNotBlank() } ?: continue
                val desc = tObj["description"].stringOrNull() ?: "MCP tool from ${server.name}"
                val inputSchema = tObj["inputSchema"] as? JsonObject
                    ?: buildJsonObject { put("type", "object"); put("properties", buildJsonObject {}) }
                val localName = "mcp_${safePrefix}_$remoteName"
                registry.register(
                    ToolDefinition(
                        name = localName,
                        description = "[MCP:${server.name}] $desc",
                        parameters = inputSchema,
                        toolset = "mcp",
                        isReadOnly = false,
                        execute = { args, _ ->
                            val callParams = buildJsonObject {
                                put("name", remoteName)
                                put("arguments", args)
                            }
                            val res = runCatching { postRpc(server, "tools/call", callParams, sessionHeader).first }
                            if (res.isSuccess) {
                                val respObj = res.getOrThrow()
                                val rpcErr = respObj["error"]
                                val resultObj = respObj["result"] as? JsonObject
                                val isToolErr = resultObj?.get("isError")?.jsonPrimitive?.content == "true"
                                if (rpcErr != null || isToolErr) {
                                    buildJsonObject {
                                        put("ok", false)
                                        put("error", (rpcErr ?: resultObj ?: respObj).toString())
                                    }.toString()
                                } else {
                                    buildJsonObject {
                                        put("ok", true)
                                        put("result", resultObj ?: respObj)
                                    }.toString()
                                }
                            } else {
                                """{"ok":false,"error":${Json.encodeToString(res.exceptionOrNull()?.message ?: "MCP call failed")}}"""
                            }
                        }
                    )
                )
                registeredNames += localName
            }
            registeredNames
        }
    }

    private fun postNotification(server: McpServerConfig, method: String, mcpSessionId: String?) {
        val body = buildJsonObject {
            put("jsonrpc", "2.0")
            put("method", method)
            put("params", buildJsonObject {})
        }.toString()
        val reqBuilder = Request.Builder()
            .url(server.url.trim())
            .post(body.toRequestBody(HermesHttp.mediaTypeJson))
            .header("Accept", "application/json, text/event-stream")
        server.headers.forEach { (k, v) -> reqBuilder.header(k, v) }
        if (!mcpSessionId.isNullOrBlank()) reqBuilder.header("Mcp-Session-Id", mcpSessionId)
        HermesHttp.client.newCall(reqBuilder.build()).execute().close()
    }

    private fun postRpc(
        server: McpServerConfig,
        method: String,
        params: JsonObject,
        mcpSessionId: String? = null,
    ): Pair<JsonObject, String?> {
        val id = rpcId.getAndIncrement()
        val body = buildJsonObject {
            put("jsonrpc", "2.0")
            put("id", id)
            put("method", method)
            put("params", params)
        }.toString()

        val reqBuilder = Request.Builder()
            .url(server.url.trim())
            .post(body.toRequestBody(HermesHttp.mediaTypeJson))
            .header("Accept", "application/json, text/event-stream")
        server.headers.forEach { (k, v) -> reqBuilder.header(k, v) }
        if (!mcpSessionId.isNullOrBlank()) {
            reqBuilder.header("Mcp-Session-Id", mcpSessionId)
        }

        HermesHttp.client.newCall(reqBuilder.build()).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("MCP server HTTP ${resp.code}: ${raw.take(240)}")
            }
            val newSessionId = resp.header("Mcp-Session-Id") ?: mcpSessionId
            val jsonPayload = if (raw.trimStart().startsWith("data:")) {
                raw.lines()
                    .filter { it.trimStart().startsWith("data:") }
                    .map { it.trimStart().removePrefix("data:").trim() }
                    .lastOrNull { it.startsWith("{") } ?: raw
            } else raw
            return json.parseToJsonElement(jsonPayload).jsonObject to newSessionId
        }
    }
}
