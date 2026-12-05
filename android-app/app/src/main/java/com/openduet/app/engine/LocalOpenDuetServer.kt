package com.openduet.app.engine

import android.content.ContentValues
import android.content.Context
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.BufferedWriter
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.URLDecoder
import java.security.MessageDigest
import java.util.concurrent.CopyOnWriteArraySet
import java.util.concurrent.Executors

/**
 * Embedded HTTP/1.1 + AG-UI SSE + RFC-6455 WebSocket server running locally inside the APK
 * on `127.0.0.1:3010`. Serves the bundled OpenDuet React frontend (`assets/www`) and all
 * `/api/...` REST, streaming SSE, and live WebSocket endpoints completely offline from any PC server.
 */
class LocalOpenDuetServer(
    private val context: Context,
    private val db: OpenDuetDatabase,
    private val llmClient: LlmClient,
    private val browserAgent: BrowserAgent,
    private val sandboxExecutor: SandboxExecutor,
    private val approvalEngine: ApprovalEngine,
    private val connectorManager: ConnectorManager,
    private val agentEngine: AgentEngine,
) {
    companion object {
        private const val TAG = "LocalOpenDuetServer"
        const val PORT = 3010
        private const val WS_MAGIC = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11"
    }

    private val executor = Executors.newCachedThreadPool()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var serverSocket: ServerSocket? = null
    @Volatile private var running = false

    private val channelEventSockets = CopyOnWriteArraySet<WsSession>()

    init {
        agentEngine.onChannelEvent = { ev ->
            val msg = ev.toString()
            for (ws in channelEventSockets) {
                ws.sendText(msg)
            }
        }
    }

    fun start() {
        if (running) return
        running = true
        executor.execute {
            try {
                val ss = ServerSocket(PORT, 64, InetAddress.getByName("127.0.0.1"))
                ss.reuseAddress = true
                serverSocket = ss
                Log.i(TAG, "LocalOpenDuetServer listening cleanly on http://127.0.0.1:$PORT")
                while (running) {
                    val client = try { ss.accept() } catch (_: Throwable) { break }
                    executor.execute { handleClient(client) }
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Server socket error", t)
            }
        }
    }

    fun stop() {
        running = false
        try { serverSocket?.close() } catch (_: Throwable) {}
    }

    private data class HttpReq(
        val method: String,
        val path: String,
        val query: Map<String, String>,
        val headers: Map<String, String>,
        val body: ByteArray,
    )

    private fun handleClient(socket: Socket) {
        try {
            socket.soTimeout = 0
            val input = BufferedInputStream(socket.getInputStream())
            val output = BufferedOutputStream(socket.getOutputStream())
            val req = readHttpRequest(input) ?: run {
                socket.close()
                return
            }

            // RFC-6455 WebSocket upgrade handling
            if (req.headers["upgrade"].equals("websocket", ignoreCase = true)) {
                handleWebSocketUpgrade(socket, input, output, req)
                return
            }

            // CopilotKit SSE Streaming Endpoints
            if (req.method == "POST" && (req.path == "/api/copilotkit/agent/openduet/run" || Regex("^/api/copilotkit/agent/[^/]+/run$").matches(req.path))) {
                handleSseRun(output, req)
                socket.close()
                return
            }
            if (req.method == "POST" && Regex("^/api/copilotkit/agent/[^/]+/connect$").matches(req.path)) {
                handleSseConnect(output, req)
                socket.close()
                return
            }

            // API REST Routing vs Static Assets
            if (req.path.startsWith("/api/")) {
                val (code, json) = runBlocking { dispatchApi(req) }
                writeJsonResponse(output, code, json)
            } else {
                serveStaticAsset(output, req.path)
            }
            socket.close()
        } catch (t: Throwable) {
            Log.d(TAG, "Client connection closed: ${t.message}")
            try { socket.close() } catch (_: Throwable) {}
        }
    }

    private fun readHttpRequest(input: InputStream): HttpReq? {
        val headerBuf = ByteArrayOutputStream()
        var prev = -1
        var cur: Int
        var lineEndings = 0
        while (true) {
            cur = input.read()
            if (cur == -1) return null
            headerBuf.write(cur)
            if (prev == '\r'.code && cur == '\n'.code) {
                lineEndings++
                if (lineEndings == 2) break
            } else if (cur != '\r'.code) {
                lineEndings = 0
            }
            prev = cur
            if (headerBuf.size() > 65536) return null
        }

        val lines = headerBuf.toString("UTF-8").split("\r\n")
        val requestLine = lines.firstOrNull()?.trim().orEmpty()
        val parts = requestLine.split(" ")
        if (parts.size < 2) return null

        val method = parts[0].uppercase()
        val fullTarget = parts[1]
        val qIdx = fullTarget.indexOf('?')
        val rawPath = if (qIdx >= 0) fullTarget.substring(0, qIdx) else fullTarget
        val path = "/" + rawPath.trimStart('/')
        val query = HashMap<String, String>()
        if (qIdx >= 0 && qIdx + 1 < fullTarget.length) {
            for (pair in fullTarget.substring(qIdx + 1).split("&")) {
                val eq = pair.indexOf('=')
                if (eq > 0) {
                    val k = URLDecoder.decode(pair.substring(0, eq), "UTF-8")
                    val v = URLDecoder.decode(pair.substring(eq + 1), "UTF-8")
                    query[k] = v
                }
            }
        }

        val headers = HashMap<String, String>()
        for (i in 1 until lines.size) {
            val line = lines[i]
            val col = line.indexOf(':')
            if (col > 0) {
                headers[line.substring(0, col).trim().lowercase()] = line.substring(col + 1).trim()
            }
        }

        val contentLength = headers["content-length"]?.toIntOrNull() ?: 0
        val body = if (contentLength > 0) {
            val arr = ByteArray(contentLength.coerceAtMost(20 * 1024 * 1024))
            var read = 0
            while (read < arr.size) {
                val n = input.read(arr, read, arr.size - read)
                if (n <= 0) break
                read += n
            }
            arr
        } else ByteArray(0)

        return HttpReq(method, path, query, headers, body)
    }

    // ─── Streaming AG-UI SSE Handlers ─────────────────────────────────────────

    private fun handleSseRun(output: OutputStream, req: HttpReq) {
        val headers = "HTTP/1.1 200 OK\r\n" +
            "Content-Type: text/event-stream; charset=utf-8\r\n" +
            "Cache-Control: no-cache, no-transform\r\n" +
            "Connection: close\r\n" +
            "Access-Control-Allow-Origin: *\r\n\r\n"
        output.write(headers.toByteArray(Charsets.UTF_8))
        output.flush()

        val writer = BufferedWriter(OutputStreamWriter(output, Charsets.UTF_8))
        val inputJson = try { JSONObject(String(req.body, Charsets.UTF_8)) } catch (_: Throwable) { JSONObject() }
        runBlocking {
            agentEngine.streamInteractiveRun(inputJson, writer)
        }
    }

    private fun handleSseConnect(output: OutputStream, req: HttpReq) {
        val headers = "HTTP/1.1 200 OK\r\n" +
            "Content-Type: text/event-stream; charset=utf-8\r\n" +
            "Cache-Control: no-cache, no-transform\r\n" +
            "Connection: close\r\n" +
            "Access-Control-Allow-Origin: *\r\n\r\n"
        output.write(headers.toByteArray(Charsets.UTF_8))
        output.flush()

        val bodyJson = try { JSONObject(String(req.body, Charsets.UTF_8)) } catch (_: Throwable) { JSONObject() }
        val threadId = bodyJson.optString("threadId").ifBlank { OpenDuetDatabase.MAIN_THREAD_ID }
        val stored = db.getThreadMessages(threadId)
        val arr = JSONArray()
        for (m in stored) arr.put(m)

        val ev1 = JSONObject().put("type", "MESSAGES_SNAPSHOT").put("messages", arr)
        val ev2 = JSONObject().put("type", "STATE_SNAPSHOT").put("snapshot", JSONObject())
        val writer = BufferedWriter(OutputStreamWriter(output, Charsets.UTF_8))
        writer.write("data: $ev1\n\n")
        writer.write("data: $ev2\n\n")
        writer.flush()
    }

    // ─── API Dispatch Router ──────────────────────────────────────────────────

    private suspend fun dispatchApi(req: HttpReq): Pair<Int, String> {
        val path = req.path
        val method = req.method
        val bodyObj = if (req.body.isNotEmpty()) {
            try { JSONObject(String(req.body, Charsets.UTF_8)) } catch (_: Throwable) { JSONObject() }
        } else JSONObject()

        // 1. Capabilities, Auth & Onboarding
        if (method == "GET" && path == "/api/capabilities") {
            return 200 to JSONObject().apply {
                put("generativeUi", true)
                put("selfHostBanner", false)
                put("localEvaluation", true)
                put("transcription", false)
                put("voice", false)
                put("authProviders", JSONArray())
                put("ssoConfigured", false)
                put("ssoRequired", false)
            }.toString()
        }
        if (method == "GET" && path == "/api/me") {
            return 200 to JSONObject().put(
                "user",
                JSONObject().apply {
                    put("id", OpenDuetDatabase.DEFAULT_USER_ID)
                    put("email", "local@openduet.app")
                    put("name", "You")
                    put("image", JSONObject.NULL)
                    put("role", "user")
                    put(
                        "onboarding",
                        JSONObject().apply {
                            put("step", 3)
                            put("completedAt", db.getKv("onboarding_completed", OpenDuetDatabase.nowIso()))
                        },
                    )
                },
            ).toString()
        }
        if (path == "/api/me/onboarding") return 200 to """{"ok":true}"""
        if (path == "/api/admin/enterprise/me") {
            return 200 to JSONObject().apply {
                put(
                    "capabilities",
                    JSONObject().apply {
                        put("useBots", true)
                        put("cloudBrowser", true)
                        put("cloudNetwork", true)
                        put("cloudComputer", true)
                        put("localComputer", true)
                        put("customRules", true)
                        put("passwordManager", true)
                        put("slackTeams", false)
                        put("teamBots", false)
                    },
                )
                put("enforced", false)
            }.toString()
        }

        // 2. CopilotKit /info, /stop, and thread messages
        if (method == "GET" && path == "/api/copilotkit/info") {
            return 200 to JSONObject().apply {
                put("version", "1.77.0")
                put("mode", "sse")
                put(
                    "agents",
                    JSONObject().put(
                        OpenDuetDatabase.DEFAULT_BOT_ID,
                        JSONObject().apply {
                            put("name", OpenDuetDatabase.DEFAULT_BOT_ID)
                            put("description", "OpenDuet Serverless Personal AI")
                            put("className", "RunBuiltAgent")
                            put(
                                "capabilities",
                                JSONObject()
                                    .put("tools", JSONObject().put("supported", true).put("clientProvided", true))
                                    .put("transport", JSONObject().put("streaming", true))
                                    .put("humanInTheLoop", JSONObject().put("interrupts", true)),
                            )
                        },
                    ),
                )
                put(
                    "threadEndpoints",
                    JSONObject()
                        .put("list", false)
                        .put("inspect", false)
                        .put("mutations", false)
                        .put("realtimeMetadata", false),
                )
                put("suggestions", true)
                put("a2uiEnabled", true)
                put("a2ui", JSONObject().put("enabled", true))
                put("openGenerativeUIEnabled", true)
                put("audioFileTranscriptionEnabled", false)
                put("telemetryDisabled", true)
            }.toString()
        }
        Regex("^/api/copilotkit/agent/[^/]+/stop/([^/]+)$").matchEntire(path)?.let { m ->
            agentEngine.stopThread(URLDecoder.decode(m.groupValues[1], "UTF-8"))
            return 200 to """{"stopped":true}"""
        }
        Regex("^/api/copilotkit/threads/([^/]+)/messages$").matchEntire(path)?.let { m ->
            val threadId = URLDecoder.decode(m.groupValues[1], "UTF-8")
            val arr = JSONArray()
            for (msg in db.getThreadMessages(threadId)) arr.put(msg)
            return 200 to JSONObject().put("messages", arr).toString()
        }

        // 3. Agents & Bot Lifecycle
        if (path == "/api/agents/capabilities") return 200 to """{"builtInAvailable":true}"""
        if (method == "GET" && path == "/api/agents") {
            return 200 to JSONObject().put("agents", JSONArray().put(defaultAgentProfileJson())).toString()
        }
        if (method == "GET" && Regex("^/api/agents/[^/]+$").matches(path)) {
            return 200 to JSONObject().put("agent", defaultAgentProfileJson()).toString()
        }
        if (path.endsWith("/declined") || path.startsWith("/api/bots/")) {
            if (path == "/api/bots/attention") {
                val item = JSONObject()
                    .put("agentId", OpenDuetDatabase.DEFAULT_BOT_ID)
                    .put("name", "OpenDuet")
                    .put("questions", 0)
                    .put("approvals", 0)
                    .put("handoffs", 0)
                    .put("unread", 0)
                    .put("paused", false)
                    .put("notify", "all")
                return 200 to JSONObject().put("bots", JSONArray().put(item)).toString()
            }
            if (path == "/api/bots/routing") return 200 to """{"routing":{"progress":[],"decision":[],"question":[]}}"""
            if (path.endsWith("/lifecycle")) {
                return 200 to """{"lifecycle":{"agentId":"openduet","paused":false,"pausedAt":null,"notify":"all"}}"""
            }
            if (path.endsWith("/activity")) {
                return 200 to """{"activity":{"inProgress":[],"scheduled":[],"completed":[]}}"""
            }
            return 200 to """{"ok":true}"""
        }

        // 4. Providers & Settings
        if (method == "GET" && path == "/api/openduet/providers") {
            return 200 to db.providersPayloadJson().toString()
        }
        if (method == "PUT" && path == "/api/openduet/providers") {
            val activeId = bodyObj.optString("activeId", "deepseek-free")
            val failover = bodyObj.optBoolean("failoverEnabled", true)
            val retries = bodyObj.optInt("maxRetries", 5)
            val pObj = bodyObj.optJSONObject("provider")
            val cfg = pObj?.let {
                OpenDuetDatabase.ProviderConfig(
                    id = it.optString("id", activeId),
                    label = it.optString("label", activeId),
                    baseUrl = it.optString("baseUrl"),
                    apiKey = it.optString("apiKey"),
                    model = it.optString("model"),
                    wireFormat = it.optString("wireFormat", "openai"),
                    priority = if (it.optString("id") == "custom") 5 else 1,
                    enabled = it.optBoolean("enabled", true),
                    isActive = true,
                )
            }
            return 200 to db.saveProviderSelection(activeId, failover, retries, cfg).toString()
        }
        if (method == "POST" && path == "/api/openduet/providers/test") {
            val res = llmClient.testConnection(
                id = bodyObj.optString("id", "deepseek-free"),
                baseUrl = bodyObj.optString("baseUrl"),
                apiKeyDraft = bodyObj.optString("apiKey").takeIf { it.isNotBlank() },
                model = bodyObj.optString("model"),
                wireFormat = bodyObj.optString("wireFormat", "openai"),
            )
            return 200 to res.toString()
        }
        if (method == "GET" && path == "/api/settings/instructions") {
            return 200 to JSONObject().put("instructions", db.getKv("standing_instructions")).toString()
        }
        if (method == "PUT" && path == "/api/settings/instructions") {
            val trimmed = bodyObj.optString("instructions").trim().take(4000)
            db.setKv("standing_instructions", trimmed)
            return 200 to JSONObject().put("instructions", trimmed).toString()
        }
        if (path == "/api/settings/preferences") {
            return 200 to """{"preferences":{"messageListEmphasis":"thread","selfHostBannerDismissed":true}}"""
        }

        // 5. Setup Checklist
        if (path == "/api/openduet/setup" || path == "/api/openduet/setup/check") {
            return 200 to JSONObject().put("checklist", buildSetupChecklistJson()).toString()
        }

        // 6. OpenDuet Channels & Standard Channels
        if (method == "GET" && path == "/api/openduet/channels") {
            val all = db.listChannels()
            val chats = JSONArray()
            for (i in 0 until all.length()) {
                val item = all.getJSONObject(i)
                if (!item.optString("id").startsWith("tch-")) chats.put(item)
            }
            return 200 to JSONObject()
                .put("everythingId", OpenDuetDatabase.MAIN_CHANNEL_ID)
                .put("channels", chats)
                .toString()
        }
        if (method == "POST" && path == "/api/openduet/channels") {
            val ch = db.createChannel(
                name = bodyObj.optString("name").ifBlank { "New chat" },
                purpose = bodyObj.optString("purpose").takeIf { it.isNotBlank() },
                icon = bodyObj.optString("icon", "message"),
                colour = bodyObj.optString("colour", "violet"),
                dressed = true,
            )
            return 200 to JSONObject().put("channel", ch).toString()
        }
        Regex("^/api/openduet/channels/([^/]+)(?:/([^/]+))?$").matchEntire(path)?.let { m ->
            val id = URLDecoder.decode(m.groupValues[1], "UTF-8")
            val action = m.groupValues[2]
            when {
                method == "PATCH" && action.isEmpty() -> {
                    val cv = ContentValues()
                    if (bodyObj.has("name")) cv.put("name", bodyObj.optString("name"))
                    if (bodyObj.has("purpose")) cv.put("purpose", bodyObj.optString("purpose"))
                    if (bodyObj.has("icon")) cv.put("icon", bodyObj.optString("icon"))
                    if (bodyObj.has("colour")) cv.put("colour", bodyObj.optString("colour"))
                    db.updateChannelField(id, cv)
                }
                action == "archive" -> db.updateChannelField(id, ContentValues().apply { put("archived_at", OpenDuetDatabase.nowIso()) })
                action == "unarchive" -> db.updateChannelField(id, ContentValues().apply { putNull("archived_at") })
                action == "keep" -> db.updateChannelField(id, ContentValues().apply { put("dressed", 1) })
            }
            return 200 to JSONObject().put("channel", db.getChannel(id) ?: JSONObject.NULL).toString()
        }

        if (method == "GET" && path == "/api/channels") {
            return 200 to JSONObject().put("channels", db.listChannels()).put("nextCursor", JSONObject.NULL).toString()
        }
        if (method == "POST" && path == "/api/channels") {
            val agentsArr = bodyObj.optJSONArray("agentIds")
            val agents = if (agentsArr != null && agentsArr.length() > 0) {
                (0 until agentsArr.length()).map { agentsArr.getString(it) }
            } else listOf(OpenDuetDatabase.DEFAULT_BOT_ID)
            val ch = db.createChannel(name = "OpenDuet", dressed = false, agentIds = agents)
            return 200 to JSONObject().put("channel", ch).toString()
        }
        if (path == "/api/route") {
            return 200 to JSONObject()
                .put("agentId", OpenDuetDatabase.DEFAULT_BOT_ID)
                .put("name", "OpenDuet")
                .put("reason", "On-device assistant")
                .put("fallback", true)
                .put("viaMention", true)
                .toString()
        }
        if (method == "POST" && path == "/api/channels/first-day") {
            val ch = db.getChannel(OpenDuetDatabase.MAIN_CHANNEL_ID) ?: db.createChannel(id = OpenDuetDatabase.MAIN_CHANNEL_ID)
            val already = db.getKv("first_day_claimed").isNotBlank()
            if (!already) db.setKv("first_day_claimed", OpenDuetDatabase.nowIso())
            return 200 to JSONObject().put("start", JSONObject().put("channel", ch).put("claimed", !already)).toString()
        }
        if (method == "POST" && path == "/api/channels/morning-brief") {
            val date = bodyObj.optString("date")
            val lastDate = db.getKv("morning_brief_last_date")
            val claim = date.isNotBlank() && date != lastDate
            if (claim) db.setKv("morning_brief_last_date", date)
            return 200 to JSONObject().put("brief", JSONObject().put("claimed", false)).toString()
        }
        Regex("^/api/channels/([^/]+)(?:/([^/]+))?$").matchEntire(path)?.let { m ->
            val id = URLDecoder.decode(m.groupValues[1], "UTF-8")
            val sub = m.groupValues[2]
            when {
                method == "GET" && sub.isEmpty() -> {
                    val ch = db.getChannel(id) ?: return 404 to """{"error":"Not found"}"""
                    return 200 to JSONObject().put("channel", ch).toString()
                }
                method == "DELETE" && sub.isEmpty() -> {
                    db.deleteChannel(id)
                    return 200 to """{"ok":true}"""
                }
                sub == "pin" -> {
                    db.updateChannelField(id, ContentValues().apply { put("pinned", if (bodyObj.optBoolean("pinned", false)) 1 else 0) })
                    return 200 to """{"ok":true}"""
                }
                sub == "read" -> {
                    db.updateChannelField(id, ContentValues().apply { put("last_read_at", OpenDuetDatabase.nowIso()) })
                    return 200 to """{"ok":true}"""
                }
                sub == "activity" -> {
                    db.updateChannelActivity(id, bodyObj.optString("text"), bodyObj.optString("at").ifBlank { OpenDuetDatabase.nowIso() })
                    return 200 to """{"ok":true}"""
                }
                sub == "busy" -> {
                    db.updateChannelField(id, ContentValues().apply { put("busy", if (bodyObj.optBoolean("busy", false)) 1 else 0) })
                    return 200 to """{"ok":true}"""
                }
                sub == "live" -> {
                    val ch = db.getChannel(id)
                    val threadId = ch?.optString("threadId") ?: ""
                    val active = agentEngine.isThreadRunning(threadId)
                    return 200 to JSONObject().put("runId", if (active) "live" else JSONObject.NULL).toString()
                }
            }
        }

        // 7. Computer / Live Browser Endpoints (`/api/computers/:botId/*`)
        if (path == "/api/computers/fleet") {
            return 200 to JSONObject()
                .put("isolation", "shared")
                .put("computers", JSONArray().put(JSONObject().put("botId", OpenDuetDatabase.DEFAULT_BOT_ID).put("running", true).put("startedAt", OpenDuetDatabase.nowIso())))
                .toString()
        }
        if (path == "/api/computers/policy") {
            return 200 to """{"policy":{"mode":"enforce","deny":[],"allow":[]}}"""
        }
        Regex("^/api/computers/[^/]+/(.+)$").matchEntire(path)?.let { m ->
            val sub = m.groupValues[1]
            return when {
                sub == "screenshot" -> 200 to browserAgent.getScreenshotJson().toString()
                sub.startsWith("page-frame/") -> {
                    val tcId = URLDecoder.decode(sub.removePrefix("page-frame/"), "UTF-8")
                    200 to browserAgent.getPageFrameJson(tcId).toString()
                }
                sub == "control" -> 200 to browserAgent.getControlStateJson().toString()
                sub == "control/take" -> 200 to browserAgent.takeControl(bodyObj.optString("requestId").takeIf { it.isNotBlank() }).toString()
                sub == "control/release" -> 200 to browserAgent.releaseControl(bodyObj.optString("requestId").takeIf { it.isNotBlank() }).toString()
                sub == "control/cancel" -> 200 to browserAgent.cancelControl(bodyObj.optString("requestId").takeIf { it.isNotBlank() }).toString()
                sub == "control/request" -> 200 to browserAgent.requestHelp(bodyObj.optString("reason", "Assistance needed")).toString()
                sub == "control/secret" -> 200 to browserAgent.requestSecret(bodyObj.optString("label", "secret"), bodyObj.optString("ref")).toString()
                sub == "human/secret" -> {
                    val secretVal = bodyObj.optString("text").ifBlank { bodyObj.optString("value").ifBlank { bodyObj.optString("secret") } }
                    200 to browserAgent.supplyHumanSecret(secretVal).toString()
                }
                sub == "human/navigate" -> 200 to browserAgent.humanNavigate(bodyObj.optString("url")).toString()
                sub == "human/type" -> 200 to browserAgent.humanTypeText(bodyObj.optString("text")).toString()
                sub == "human/key" -> 200 to browserAgent.humanPressKey(bodyObj.optString("key")).toString()
                sub == "navigate" -> 200 to approvalEngine.executeComputerTool("computer_navigate", bodyObj).toString()
                sub == "read" -> 200 to approvalEngine.executeComputerTool("computer_read", bodyObj).toString()
                sub == "snapshot" -> 200 to approvalEngine.executeComputerTool("computer_snapshot", bodyObj).toString()
                sub == "click" -> 200 to approvalEngine.executeComputerTool("computer_click", bodyObj).toString()
                sub == "click-at" -> 200 to approvalEngine.executeComputerTool("computer_click_at", bodyObj).toString()
                sub == "hover" -> 200 to approvalEngine.executeComputerTool("computer_hover", bodyObj).toString()
                sub == "type" -> 200 to approvalEngine.executeComputerTool("computer_type", bodyObj).toString()
                sub == "select" -> 200 to approvalEngine.executeComputerTool("computer_select_option", bodyObj).toString()
                sub == "upload" -> 200 to approvalEngine.executeComputerTool("computer_upload_file", bodyObj).toString()
                sub == "file-chooser-intercept" -> 200 to browserAgent.setFileChooserIntercept(bodyObj.optBoolean("enabled", true)).toString()
                sub == "tabs" -> 200 to browserAgent.listTabs().toString()
                sub == "tabs/open" -> 200 to browserAgent.openTab(bodyObj.optString("url").takeIf { it.isNotBlank() }).toString()
                sub == "tabs/switch" -> 200 to browserAgent.switchTab(bodyObj.optString("tabId")).toString()
                sub == "tabs/close" -> 200 to browserAgent.closeTab(bodyObj.optString("tabId")).toString()
                sub == "key" -> 200 to approvalEngine.executeComputerTool("computer_key", bodyObj).toString()
                sub == "scroll" -> 200 to approvalEngine.executeComputerTool("computer_scroll", bodyObj).toString()
                sub == "exec" -> 200 to approvalEngine.executeComputerTool("computer_run_command", bodyObj).toString()
                sub == "files/list" -> 200 to approvalEngine.executeComputerTool("computer_list_files", bodyObj).toString()
                sub == "files/read" -> 200 to approvalEngine.executeComputerTool("computer_read_file", bodyObj).toString()
                sub == "files/write" -> 200 to approvalEngine.executeComputerTool("computer_write_file", bodyObj).toString()
                else -> 200 to """{"ok":true}"""
            }
        }

        // 8. Approvals Gate & Inbox
        if (method == "POST" && Regex("^/api/approvals/computer/[^/]+$").matches(path)) {
            val toolName = bodyObj.optString("toolName")
            val args = bodyObj.optJSONObject("args") ?: JSONObject()
            val decision = approvalEngine.evaluate(toolName, args)
            return when (decision) {
                is ApprovalEngine.Decision.Allow -> {
                    val res = approvalEngine.executeComputerTool(toolName, args)
                    200 to JSONObject().put("result", res).toString()
                }
                is ApprovalEngine.Decision.Deny -> {
                    200 to JSONObject().put("result", JSONObject().put("refused", true).put("reason", decision.reason)).toString()
                }
                is ApprovalEngine.Decision.Ask -> {
                    val threadId = bodyObj.optString("threadId")
                    val channelId = db.getChannelByThread(threadId)?.optString("id")
                    val reqObj = db.createApprovalRequest(
                        threadId = threadId,
                        channelId = channelId,
                        toolCallId = bodyObj.optString("toolCallId"),
                        toolRef = toolName,
                        effect = decision.effect,
                        scope = decision.scope,
                        args = args,
                    )
                    202 to JSONObject().put("waiting", true).put("approval", reqObj).toString()
                }
            }
        }
        if (method == "GET" && path == "/api/approvals") {
            return 200 to approvalEngine.inboxJson().toString()
        }
        if (path == "/api/approvals/shared-use") {
            return 200 to """{"requests":[]}"""
        }
        if (method == "PATCH" && path == "/api/approvals/preferences") {
            if (bodyObj.has("enabled")) db.setKv("approval_enabled", bodyObj.optBoolean("enabled").toString())
            if (bodyObj.has("autoReview")) db.setKv("approval_auto_review", bodyObj.optBoolean("autoReview").toString())
            if (bodyObj.has("hostCommands")) db.setKv("approval_host_commands", bodyObj.optString("hostCommands"))
            return 200 to approvalEngine.inboxJson().toString()
        }
        if (method == "POST" && path == "/api/approvals/rules") {
            val rule = db.saveApprovalRule(
                scope = bodyObj.optString("scope", "user"),
                toolRef = bodyObj.optString("toolRef", "*"),
                effect = bodyObj.optString("effect", "write"),
                pattern = bodyObj.optString("pattern", "*"),
                behaviour = bodyObj.optString("behaviour", "ask"),
            )
            return 200 to JSONObject().put("rule", rule).toString()
        }
        Regex("^/api/approvals/rules/([^/]+)$").matchEntire(path)?.let { m ->
            val id = URLDecoder.decode(m.groupValues[1], "UTF-8")
            if (method == "DELETE") db.deleteApprovalRule(id)
            else if (method == "PATCH" && bodyObj.has("behaviour")) db.updateApprovalRule(id, bodyObj.optString("behaviour"))
            return 200 to """{"ok":true}"""
        }
        Regex("^/api/approvals/([^/]+)/decision$").matchEntire(path)?.let { m ->
            val id = URLDecoder.decode(m.groupValues[1], "UTF-8")
            val dec = bodyObj.optString("decision", "allow_once")
            val updated = db.resolveApprovalRequest(id, dec) ?: return 404 to """{"error":"Approval not found"}"""
            if (dec == "allow_always") {
                val action = updated.optJSONObject("action") ?: updated
                db.saveApprovalRule("user", action.optString("toolRef"), action.optString("effect"), action.optString("scope"), "allow")
            }
            agentEngine.resumeThreadAfterApproval(updated, dec)
            return 200 to JSONObject().put("request", updated).toString()
        }

        // 9. Parallel Tasks (`/api/openduet/tasks*`) & Proactive Suggestions
        if (method == "GET" && path == "/api/openduet/tasks") {
            return 200 to JSONObject().put("tasks", db.listTasks()).toString()
        }
        if (method == "POST" && path == "/api/openduet/tasks") {
            val instruction = bodyObj.optString("instruction").trim()
            val title = instruction.replace(Regex("\\s+"), " ").take(48).ifBlank { "Task" }
            val task = db.createTask(title, instruction, bodyObj.optString("botId", OpenDuetDatabase.DEFAULT_BOT_ID))
            agentEngine.launchTaskCoroutine(task)
            return 200 to JSONObject().put("task", task).toString()
        }
        if (method == "POST" && path == "/api/openduet/tasks/up-next") {
            val inst = bodyObj.optString("instruction")
            val title = inst.take(48).ifBlank { "Saved task" }
            val s = db.upsertSuggestion(title = title, detail = inst, runId = "asked:${OpenDuetDatabase.newId("up")}")
            return 200 to JSONObject().put("suggestion", s).toString()
        }
        Regex("^/api/openduet/tasks/([^/]+)(?:/([^/]+))?$").matchEntire(path)?.let { m ->
            val id = URLDecoder.decode(m.groupValues[1], "UTF-8")
            val sub = m.groupValues[2]
            val task = db.getTask(id) ?: return 404 to """{"error":"Task not found"}"""
            return when (sub) {
                "" -> 200 to JSONObject().put("task", task).toString()
                "resolve" -> {
                    db.updateTaskStatus(id, "resolved")
                    200 to JSONObject().put("task", db.getTask(id)).toString()
                }
                "reopen" -> {
                    db.updateTaskStatus(id, "ready_for_review")
                    200 to JSONObject().put("task", db.getTask(id)).toString()
                }
                "again" -> {
                    val reply = bodyObj.optString("reply").takeIf { it.isNotBlank() }
                    agentEngine.launchTaskCoroutine(task, followUpReply = reply)
                    200 to JSONObject().put("task", db.getTask(id)).toString()
                }
                "report" -> {
                    val threadId = task.optString("threadId")
                    val entries = JSONArray()
                    for (dec in db.listThreadApprovalDecisions(threadId).let { a -> (0 until a.length()).map { a.getJSONObject(it) } }) {
                        if (dec.optString("status") == "pending") continue
                        entries.put(
                            JSONObject().apply {
                                put("kind", "decision")
                                put("id", dec.optString("id"))
                                put("decision", dec.optString("decision", "handled"))
                                put("by", "you")
                                put("at", dec.opt("decidedAt"))
                                put(
                                    "action",
                                    JSONObject().apply {
                                        put("toolRef", dec.optString("toolRef"))
                                        put("effect", dec.optString("effect"))
                                        put("scope", dec.optString("scope"))
                                        put("args", dec.opt("args"))
                                    },
                                )
                            },
                        )
                    }
                    for (msg in db.getThreadMessages(threadId)) {
                        val r = msg.optString("role")
                        val txt = db.extractMessageText(msg.opt("content"))
                        if (txt.isBlank()) continue
                        if (r == "user" || r == "assistant") {
                            entries.put(
                                JSONObject().apply {
                                    put("kind", if (r == "user") "reply" else "update")
                                    put("id", msg.optString("id"))
                                    put("text", txt)
                                    put("at", JSONObject.NULL)
                                },
                            )
                        }
                    }
                    200 to JSONObject().put("report", JSONObject().put("taskId", id).put("entries", entries).put("resources", JSONArray())).toString()
                }
                else -> 200 to JSONObject().put("task", task).toString()
            }
        }

        // 10. Make Pages (`/api/openduet/pages*`)
        if (method == "GET" && path == "/api/openduet/pages") {
            return 200 to JSONObject().put("pages", db.listPages()).toString()
        }
        Regex("^/api/openduet/pages/([^/]+)(?:/([^/]+))?$").matchEntire(path)?.let { m ->
            val id = URLDecoder.decode(m.groupValues[1], "UTF-8")
            val sub = m.groupValues[2]
            if (method == "DELETE" && sub.isEmpty()) {
                db.deletePage(id)
                return 200 to """{"ok":true}"""
            }
            if (method == "PATCH" && sub == "checklist") {
                val updated = db.togglePageChecklist(
                    pageId = id,
                    blockIdx = bodyObj.optInt("block"),
                    slideIdx = if (bodyObj.has("slide") && !bodyObj.isNull("slide")) bodyObj.optInt("slide") else null,
                    itemId = bodyObj.optString("item"),
                    checked = bodyObj.optBoolean("checked"),
                ) ?: return 404 to """{"error":"Page not found"}"""
                return 200 to JSONObject().put("page", updated).toString()
            }
            val p = db.getPage(id) ?: return 404 to """{"error":"Page not found"}"""
            return 200 to JSONObject().put("page", p).toString()
        }

        // 11. Memory (`/api/memory*`)
        if (method == "GET" && path == "/api/memory") {
            val raw = db.listMemories()
            val mapped = JSONArray()
            for (i in 0 until raw.length()) {
                val r = raw.getJSONObject(i)
                val src = r.optString("source", "user")
                mapped.put(
                    JSONObject().apply {
                        put("id", r.optString("id"))
                        put("content", r.optString("content"))
                        put("provenance", if (src == "user") "Added by you" else "Learned by OpenDuet")
                        put("sourceId", JSONObject.NULL)
                        put("enabled", true)
                        put("reviewState", "confirmed")
                        put("formedBy", if (src == "user") "person" else "bot")
                        put("formedByAgentId", OpenDuetDatabase.DEFAULT_BOT_ID)
                        put("sourceApp", JSONObject.NULL)
                        put("sourceLink", JSONObject.NULL)
                        put("observedAt", r.optString("createdAt"))
                        put("updatedAt", r.optString("updatedAt"))
                    },
                )
            }
            return 200 to JSONObject().put("memories", mapped).toString()
        }
        if (method == "POST" && path == "/api/memory") {
            val content = bodyObj.optString("content").trim()
            val rec = db.upsertMemory(content)
            return 200 to JSONObject().put("memory", rec).toString()
        }
        Regex("^/api/memory/([^/]+)$").matchEntire(path)?.let { m ->
            val id = URLDecoder.decode(m.groupValues[1], "UTF-8")
            if (method == "DELETE") db.deleteMemory(id)
            else if (method == "PATCH" && bodyObj.has("content")) db.upsertMemory(bodyObj.optString("content"), id = id)
            return 200 to """{"ok":true}"""
        }
        if (path == "/api/memory/sources") return 200 to """{"sources":[]}"""
        if (path.startsWith("/api/memory/sources/available")) return 200 to """{"tools":[]}"""

        // 12. Plugins, Skills & Custom Connectors
        if (method == "GET" && path == "/api/openduet/connectors") {
            return 200 to JSONObject().put("connectors", connectorManager.listConnectorsJson()).toString()
        }
        if (method == "POST" && path == "/api/openduet/connectors") {
            val res = connectorManager.addAndDiscoverConnector(
                kind = bodyObj.optString("kind", "mcp"),
                name = bodyObj.optString("name", "Connector"),
                endpoint = bodyObj.optString("endpoint"),
                token = bodyObj.optString("token"),
            )
            return 200 to res.toString()
        }
        Regex("^/api/openduet/connectors/([^/]+)/test$").matchEntire(path)?.let { m ->
            val id = URLDecoder.decode(m.groupValues[1], "UTF-8")
            return 200 to connectorManager.testConnector(id).toString()
        }
        Regex("^/api/openduet/connectors/([^/]+)$").matchEntire(path)?.let { m ->
            if (method == "DELETE") db.deleteConnector(URLDecoder.decode(m.groupValues[1], "UTF-8"))
            return 200 to """{"ok":true}"""
        }

        if (method == "GET" && path == "/api/plugins") {
            return 200 to JSONObject().apply {
                put("catalogue", JSONArray())
                put("servers", JSONArray())
                put("skills", db.listSkills())
                put("botsMayCallBack", true)
                put("redirectUri", JSONObject.NULL)
                put("composioConfigured", false)
                put("authorizesPerAction", false)
            }.toString()
        }
        if (path == "/api/plugins/connections") return 200 to """{"connections":[],"redirectUri":null}"""
        if (Regex("^/api/plugins/for/[^/]+/apps/([^/]+)$").matches(path)) {
            val appKey = URLDecoder.decode(path.substringAfterLast("/"), "UTF-8")
            val appObj = JSONObject()
                .put("key", appKey)
                .put("displayName", appKey.replace("-", " ").replaceFirstChar { it.uppercase() })
                .put("logo", JSONObject.NULL)
                .put("provider", "custom")
                .put("account", "personal")
                .put("connect", JSONObject.NULL)
                .put("authScheme", JSONObject.NULL)
                .put("accountMode", JSONObject.NULL)
                .put("state", "not_granted")
                .put("unavailable", "absent")
                .put("accountHolder", "you")
                .put("asksFirst", false)
                .put("granted", false)
                .put("connectedAt", JSONObject.NULL)
                .put("requestKind", JSONObject.NULL)
                .put("request", JSONObject.NULL)
            return 200 to JSONObject().put("app", appObj).toString()
        }
        if (Regex("^/api/plugins/for/[^/]+/apps$").matches(path)) {
            return 200 to """{"apps":[]}"""
        }
        if (Regex("^/api/plugins/for/[^/]+$").matches(path) || Regex("^/api/plugins/agents/[^/]+$").matches(path)) {
            return 200 to JSONObject().put("tools", JSONArray()).put("skills", db.listSkills()).toString()
        }
        if (path == "/api/plugins/access-requests") {
            return 200 to """{"requests":[],"counts":{"total":0,"byApp":{}}}"""
        }
        if (method == "POST" && path == "/api/plugins/skills") {
            db.upsertSkill(
                slug = bodyObj.optString("slug"),
                title = bodyObj.optString("title"),
                summary = bodyObj.optString("summary"),
                instructions = bodyObj.optString("instructions"),
                tools = bodyObj.optJSONArray("tools") ?: JSONArray(),
            )
            return 200 to """{"ok":true}"""
        }
        Regex("^/api/plugins/skills/([^/]+)$").matchEntire(path)?.let { m ->
            if (method == "DELETE") db.deleteSkill(URLDecoder.decode(m.groupValues[1], "UTF-8"))
            return 200 to """{"ok":true}"""
        }
        if (path.startsWith("/api/plugins/")) return 200 to """{"ok":true}"""

        // 13. Routines
        if (method == "GET" && path == "/api/routines") {
            return 200 to JSONObject().put("routines", db.listRoutines()).put("sweeps", JSONArray()).toString()
        }
        if (method == "POST" && path == "/api/routines") {
            val r = db.createRoutine(
                schedule = bodyObj.optString("schedule", "Daily at 9:00 AM"),
                cron = bodyObj.optString("cron", "0 9 * * *"),
                instruction = bodyObj.optString("instruction"),
                channelId = bodyObj.optString("channelId", OpenDuetDatabase.MAIN_CHANNEL_ID),
            )
            return 200 to JSONObject().put("routine", r).toString()
        }
        Regex("^/api/routines/([^/]+)(?:/([^/]+))?$").matchEntire(path)?.let { m ->
            val id = URLDecoder.decode(m.groupValues[1], "UTF-8")
            val sub = m.groupValues[2]
            when {
                sub == "enabled" -> db.setRoutineEnabled(id, bodyObj.optBoolean("enabled", true))
                sub == "run" -> {
                    val routines = db.listRoutines()
                    val target = (0 until routines.length()).map { routines.getJSONObject(it) }.firstOrNull { it.optString("id") == id }
                        ?: return 404 to """{"error":"Routine not found"}"""
                    agentEngine.runRoutineAsync(target)
                }
                sub == "runs" -> return 200 to JSONObject().put("runs", db.listRoutineRuns(id)).toString()
                method == "DELETE" && sub.isEmpty() -> db.deleteRoutine(id)
            }
            return 200 to """{"ok":true}"""
        }

        // 14. Proactive Suggestions, Identity, Passwords, Components
        if (path == "/api/proactive/settings") return 200 to """{"settings":[]}"""
        if (method == "GET" && path == "/api/proactive/suggestions") {
            return 200 to JSONObject().put("suggestions", db.listProactiveSuggestions()).toString()
        }
        Regex("^/api/proactive/suggestions/([^/]+)(?:/([^/]+))?$").matchEntire(path)?.let { m ->
            val id = URLDecoder.decode(m.groupValues[1], "UTF-8")
            val sub = m.groupValues[2]
            val suggestions = db.listProactiveSuggestions()
            val sug = (0 until suggestions.length()).map { suggestions.getJSONObject(it) }.firstOrNull { it.optString("id") == id }
                ?: return 404 to """{"error":"Suggestion not found"}"""
            if (sub == "start") {
                db.updateSuggestionStatus(id, "started")
                val task = db.createTask(sug.optString("title"), sug.optString("detail"))
                agentEngine.launchTaskCoroutine(task)
                return 200 to JSONObject().put("task", task).toString()
            }
            if (sub == "dismiss") {
                db.updateSuggestionStatus(id, "dismissed")
                return 200 to """{"ok":true}"""
            }
            return 200 to JSONObject().put("suggestion", sug).toString()
        }
        if (path == "/api/identity/links") return 200 to """{"links":[]}"""
        if (path == "/api/identity/providers") return 200 to """{"providers":{"slack":false,"github":false}}"""
        if (method == "GET" && path == "/api/passwords") {
            return 200 to JSONObject().put("passwordManager", true).put("logins", db.listSavedPasswords()).toString()
        }
        Regex("^/api/passwords/([^/]+)$").matchEntire(path)?.let { m ->
            if (method == "DELETE") db.deleteSavedPassword(URLDecoder.decode(m.groupValues[1], "UTF-8"))
            return 200 to """{"ok":true}"""
        }
        if (path == "/api/voice/sessions") return 200 to """{"sessions":[],"nextCursor":null}"""
        if (path == "/api/sign-in-requests") return 200 to """{"requests":[]}"""
        if (path == "/api/delivery") {
            return 200 to """{"bindings":[],"devices":[],"deliveries":[],"available":{"slack":false,"teams":false,"sms":false,"push":false}}"""
        }
        if (path == "/api/demonstrations") return 200 to """{"demonstrations":[]}"""
        if (path == "/api/responsibilities") return 200 to """{"responsibilities":[]}"""
        if (path == "/api/responsibilities/sources/github") return 200 to """{"bindings":[]}"""
        if (path == "/api/components/catalogue") return 200 to """{"catalogue":[]}"""
        if (path == "/api/components/functions") return 200 to """{"functions":[]}"""
        if (path.startsWith("/api/components") || path.startsWith("/api/sandboxed")) {
            return 200 to """{"components":[]}"""
        }

        // Catch-all benign JSON response so no secondary endpoint unexpectedly breaks UI state
        return 200 to """{"ok":true}"""
    }

    private fun defaultAgentProfileJson(): JSONObject = JSONObject().apply {
        put("id", OpenDuetDatabase.DEFAULT_BOT_ID)
        put("name", "OpenDuet")
        put("title", "Personal Assistant")
        put("roleDescription", "On-device assistant capable of parallel background tasks, live browsing, workspace execution, and Make docs.")
        put("avatarSeed", "openduet")
        put("visibility", "private")
        put("endpoint", JSONObject.NULL)
        put("builtIn", true)
        put("hasAuth", true)
        put("hasCallbackToken", true)
        put("hidden", false)
        put("pinned", true)
        put("assignedToMe", false)
        put("systemOwned", true)
        put("canManage", true)
        put("mine", true)
    }

    private fun buildSetupChecklistJson(): JSONObject {
        val active = db.listProviders().firstOrNull { it.isActive }
        val hasModel = active != null && active.baseUrl.isNotBlank() && active.model.isNotBlank()
        val rows = JSONArray().apply {
            put(
                JSONObject()
                    .put("id", "model")
                    .put("scope", "person")
                    .put("title", "AI model (${active?.model ?: "unconfigured"})")
                    .put("required", true)
                    .put("status", if (hasModel) "ready" else "needs_setup")
                    .put("ready", hasModel)
                    .put("detail", if (hasModel) "Connected directly to ${active?.label}" else "Add your API key and model in Settings")
                    .put("fix", JSONObject.NULL),
            )
            put(
                JSONObject()
                    .put("id", "computer")
                    .put("scope", "person")
                    .put("title", "On-device browser & workspace")
                    .put("required", false)
                    .put("status", "ready")
                    .put("ready", true)
                    .put("detail", "Headless WebView browser and isolated workspace sandbox ready")
                    .put("fix", JSONObject.NULL),
            )
        }
        return JSONObject().put("audience", "member").put("rows", rows)
    }

    // ─── WebSocket Support (RFC-6455) ─────────────────────────────────────────

    private fun handleWebSocketUpgrade(socket: Socket, input: InputStream, output: OutputStream, req: HttpReq) {
        val key = req.headers["sec-websocket-key"] ?: run {
            socket.close()
            return
        }
        val acceptBytes = MessageDigest.getInstance("SHA-1").digest((key + WS_MAGIC).toByteArray(Charsets.UTF_8))
        val accept = Base64.encodeToString(acceptBytes, Base64.NO_WRAP)

        val handshake = "HTTP/1.1 101 Switching Protocols\r\n" +
            "Upgrade: websocket\r\n" +
            "Connection: Upgrade\r\n" +
            "Sec-WebSocket-Accept: $accept\r\n\r\n"
        output.write(handshake.toByteArray(Charsets.UTF_8))
        output.flush()

        val ws = WsSession(socket, output)
        var unregister: (() -> Unit)? = null
        if (Regex("^/api/computers/[^/]+/stream$").matches(req.path)) {
            unregister = browserAgent.registerStreamListener { frameJson ->
                ws.sendText(frameJson)
            }
        } else if (req.path == "/api/channels/events") {
            channelEventSockets.add(ws)
        }

        try {
            while (running && !socket.isClosed) {
                val frameText = readWebSocketTextFrame(input) ?: break
                if (Regex("^/api/computers/[^/]+/stream$").matches(req.path)) {
                    scope.launch { browserAgent.handleHumanWsMessage(frameText) }
                }
            }
        } catch (_: Throwable) {
        } finally {
            unregister?.invoke()
            channelEventSockets.remove(ws)
            try { socket.close() } catch (_: Throwable) {}
        }
    }

    private class WsSession(private val socket: Socket, private val out: OutputStream) {
        private val writeLock = Any()

        fun sendText(text: String) {
            synchronized(writeLock) {
                if (socket.isClosed) return
                try {
                    val data = text.toByteArray(Charsets.UTF_8)
                    val len = data.size
                    val header = when {
                        len <= 125 -> byteArrayOf(0x81.toByte(), len.toByte())
                        len <= 65535 -> byteArrayOf(0x81.toByte(), 126.toByte(), ((len ushr 8) and 0xFF).toByte(), (len and 0xFF).toByte())
                        else -> byteArrayOf(
                            0x81.toByte(), 127.toByte(),
                            0, 0, 0, 0,
                            ((len ushr 24) and 0xFF).toByte(),
                            ((len ushr 16) and 0xFF).toByte(),
                            ((len ushr 8) and 0xFF).toByte(),
                            (len and 0xFF).toByte(),
                        )
                    }
                    out.write(header)
                    out.write(data)
                    out.flush()
                } catch (_: Throwable) {}
            }
        }
    }

    private fun readWebSocketTextFrame(input: InputStream): String? {
        while (true) {
            val b1 = input.read()
            if (b1 == -1) return null
            val b2 = input.read()
            if (b2 == -1) return null
            val opcode = b1 and 0x0F
            val masked = (b2 and 0x80) != 0
            var payloadLen = (b2 and 0x7F).toLong()
            if (payloadLen == 126L) {
                payloadLen = ((input.read() shl 8) or input.read()).toLong()
            } else if (payloadLen == 127L) {
                var len = 0L
                for (i in 0 until 8) len = (len shl 8) or input.read().toLong()
                payloadLen = len
            }
            val maskKey = if (masked) ByteArray(4).also { keyBuf ->
                var mr = 0
                while (mr < 4) {
                    val n = input.read(keyBuf, mr, 4 - mr)
                    if (n <= 0) return null
                    mr += n
                }
            } else null
            val payload = ByteArray(payloadLen.toInt().coerceAtMost(4 * 1024 * 1024))
            var read = 0
            while (read < payload.size) {
                val n = input.read(payload, read, payload.size - read)
                if (n <= 0) return null
                read += n
            }
            if (maskKey != null) {
                for (i in payload.indices) {
                    payload[i] = (payload[i].toInt() xor maskKey[i % 4].toInt()).toByte()
                }
            }
            when (opcode) {
                0x8 -> return null // Close
                0x9, 0xA -> continue // Ping/Pong -> read next frame
                0x1, 0x2 -> return String(payload, Charsets.UTF_8)
            }
        }
    }

    // ─── Static Assets & Responses ────────────────────────────────────────────

    private fun serveStaticAsset(output: OutputStream, rawPath: String) {
        val clean = rawPath.trimStart('/')
        val candidate = if (clean.isEmpty()) "index.html" else clean
        val bytes = tryOpenAsset("www/$candidate")
            ?: tryOpenAsset("www/index.html")
        if (bytes == null) {
            val body = "Asset missing: www/$candidate".toByteArray()
            writeRaw(output, 404, "text/plain; charset=utf-8", body)
            return
        }
        val actualPath = if (tryOpenAsset("www/$candidate") != null) candidate else "index.html"
        writeRaw(output, 200, mimeTypeFor(actualPath), bytes)
    }

    private fun tryOpenAsset(assetPath: String): ByteArray? = try {
        context.assets.open(assetPath).use { it.readBytes() }
    } catch (_: Throwable) {
        null
    }

    private fun writeJsonResponse(output: OutputStream, status: Int, json: String) {
        writeRaw(output, status, "application/json; charset=utf-8", json.toByteArray(Charsets.UTF_8))
    }

    private fun writeRaw(output: OutputStream, status: Int, contentType: String, body: ByteArray) {
        val statusText = when (status) {
            200 -> "OK"
            202 -> "Accepted"
            404 -> "Not Found"
            else -> "Error"
        }
        val header = "HTTP/1.1 $status $statusText\r\n" +
            "Content-Type: $contentType\r\n" +
            "Content-Length: ${body.size}\r\n" +
            "Cache-Control: no-cache\r\n" +
            "Access-Control-Allow-Origin: *\r\n" +
            "Connection: close\r\n\r\n"
        output.write(header.toByteArray(Charsets.UTF_8))
        output.write(body)
        output.flush()
    }

    private fun mimeTypeFor(path: String): String = when {
        path.endsWith(".html") -> "text/html; charset=utf-8"
        path.endsWith(".js") || path.endsWith(".mjs") -> "application/javascript; charset=utf-8"
        path.endsWith(".css") -> "text/css; charset=utf-8"
        path.endsWith(".svg") -> "image/svg+xml"
        path.endsWith(".png") -> "image/png"
        path.endsWith(".jpg") || path.endsWith(".jpeg") -> "image/jpeg"
        path.endsWith(".webp") -> "image/webp"
        path.endsWith(".woff2") -> "font/woff2"
        path.endsWith(".woff") -> "font/woff"
        path.endsWith(".ttf") -> "font/ttf"
        path.endsWith(".json") -> "application/json; charset=utf-8"
        else -> "application/octet-stream"
    }
}
