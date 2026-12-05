package com.openduet.app.engine

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.time.Instant
import java.util.UUID

/**
 * Durable on-device SQLite persistence for OpenDuet's serverless mobile runtime.
 * Stores conversations, AG-UI transcripts, AI providers, memories, parallel tasks,
 * Make pages/decks, skills, connectors, routines, approval rules/requests, and audit events.
 */
class OpenDuetDatabase(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "openduet_local.db"
        private const val DB_VERSION = 1

        const val DEFAULT_USER_ID = "local-user"
        const val DEFAULT_BOT_ID = "openduet"
        const val MAIN_CHANNEL_ID = "ch-main"
        const val MAIN_THREAD_ID = "thread-main"

        fun nowIso(): String = Instant.now().toString()
        fun newId(prefix: String = "id"): String = "$prefix-${UUID.randomUUID().toString().take(12)}"

        fun maskSecret(secret: String): String {
            val s = secret.trim()
            if (s.isEmpty()) return ""
            if (s == "anonymous") return "anonymous"
            return if (s.length <= 10) "••••" else "${s.take(6)}••••${s.takeLast(4)}"
        }

        fun sha256(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }

    private val lock = Any()

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.enableWriteAheadLogging()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS channels (
                id TEXT PRIMARY KEY,
                name TEXT NOT NULL,
                purpose TEXT,
                icon TEXT NOT NULL DEFAULT 'message',
                colour TEXT NOT NULL DEFAULT 'violet',
                dressed INTEGER NOT NULL DEFAULT 0,
                archived_at TEXT,
                thread_id TEXT NOT NULL,
                agent_ids_json TEXT NOT NULL,
                summary TEXT,
                last_message TEXT,
                last_message_at TEXT,
                pinned INTEGER NOT NULL DEFAULT 0,
                last_read_at TEXT,
                busy INTEGER NOT NULL DEFAULT 0,
                created_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS messages (
                id TEXT PRIMARY KEY,
                thread_id TEXT NOT NULL,
                seq INTEGER NOT NULL,
                role TEXT NOT NULL,
                content TEXT,
                tool_calls_json TEXT,
                tool_call_id TEXT,
                name TEXT,
                metadata_json TEXT,
                created_at TEXT NOT NULL
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_messages_thread_seq ON messages(thread_id, seq)")

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS memories (
                id TEXT PRIMARY KEY,
                bot_id TEXT,
                content TEXT NOT NULL,
                source TEXT NOT NULL DEFAULT 'user',
                category TEXT NOT NULL DEFAULT 'fact',
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS tasks (
                id TEXT PRIMARY KEY,
                bot_id TEXT NOT NULL,
                channel_id TEXT NOT NULL,
                thread_id TEXT NOT NULL,
                title TEXT NOT NULL,
                instruction TEXT NOT NULL,
                status TEXT NOT NULL,
                summary TEXT,
                failure TEXT,
                thumbnail TEXT,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS pages (
                id TEXT PRIMARY KEY,
                bot_id TEXT NOT NULL,
                kind TEXT NOT NULL,
                theme TEXT NOT NULL,
                title TEXT NOT NULL,
                summary TEXT,
                thumbnail TEXT,
                content_json TEXT NOT NULL,
                checklist_revision TEXT NOT NULL,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS skills (
                slug TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                summary TEXT NOT NULL,
                instructions TEXT NOT NULL,
                owner_user_id TEXT,
                tools_json TEXT NOT NULL DEFAULT '[]',
                granted INTEGER NOT NULL DEFAULT 1,
                created_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS connectors (
                id TEXT PRIMARY KEY,
                kind TEXT NOT NULL,
                name TEXT NOT NULL,
                endpoint TEXT NOT NULL,
                token TEXT NOT NULL DEFAULT '',
                tools_json TEXT NOT NULL DEFAULT '[]',
                status TEXT NOT NULL DEFAULT 'connected',
                last_tested_at TEXT,
                created_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS routines (
                id TEXT PRIMARY KEY,
                agent_id TEXT NOT NULL,
                channel_id TEXT NOT NULL,
                schedule TEXT NOT NULL,
                cron TEXT NOT NULL,
                instruction TEXT NOT NULL,
                enabled INTEGER NOT NULL DEFAULT 1,
                next_run_at TEXT NOT NULL,
                last_run_at TEXT,
                last_status TEXT,
                created_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS routine_runs (
                id TEXT PRIMARY KEY,
                routine_id TEXT NOT NULL,
                status TEXT NOT NULL,
                summary TEXT,
                started_at TEXT NOT NULL,
                finished_at TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS approval_rules (
                id TEXT PRIMARY KEY,
                scope TEXT NOT NULL,
                tool_ref TEXT NOT NULL,
                effect TEXT NOT NULL,
                pattern TEXT NOT NULL,
                behaviour TEXT NOT NULL,
                created_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS approval_requests (
                id TEXT PRIMARY KEY,
                thread_id TEXT NOT NULL,
                channel_id TEXT,
                tool_call_id TEXT NOT NULL,
                tool_ref TEXT NOT NULL,
                effect TEXT NOT NULL,
                scope TEXT NOT NULL,
                args_json TEXT NOT NULL,
                target_json TEXT,
                status TEXT NOT NULL,
                decision TEXT,
                created_at TEXT NOT NULL,
                decided_at TEXT
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS saved_passwords (
                id TEXT PRIMARY KEY,
                origin TEXT NOT NULL,
                username TEXT NOT NULL,
                secret_value TEXT NOT NULL,
                last_used_at TEXT,
                created_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS proactive_suggestions (
                id TEXT PRIMARY KEY,
                agent_id TEXT NOT NULL,
                run_id TEXT,
                title TEXT NOT NULL,
                detail TEXT NOT NULL,
                source_app TEXT,
                source_link TEXT,
                from_channel_id TEXT,
                status TEXT NOT NULL DEFAULT 'open',
                created_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS providers (
                id TEXT PRIMARY KEY,
                label TEXT NOT NULL,
                base_url TEXT NOT NULL,
                api_key TEXT NOT NULL,
                model TEXT NOT NULL,
                wire_format TEXT NOT NULL DEFAULT 'openai',
                priority INTEGER NOT NULL DEFAULT 10,
                enabled INTEGER NOT NULL DEFAULT 1,
                is_active INTEGER NOT NULL DEFAULT 0
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS audit_events (
                id TEXT PRIMARY KEY,
                surface TEXT NOT NULL,
                bot_id TEXT NOT NULL,
                tool_name TEXT NOT NULL,
                command TEXT NOT NULL,
                outcome TEXT NOT NULL,
                created_at TEXT NOT NULL
            )
        """)

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS kv_settings (
                key TEXT PRIMARY KEY,
                value TEXT NOT NULL
            )
        """)

        seedDefaults(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onCreate(db)
    }

    private fun seedDefaults(db: SQLiteDatabase) {
        val now = nowIso()

        // Primary Main Chat channel ("everything" equivalent)
        val ch = ContentValues().apply {
            put("id", MAIN_CHANNEL_ID)
            put("name", "OpenDuet")
            put("purpose", "Main assistant conversation")
            put("icon", "message")
            put("colour", "violet")
            put("dressed", 0)
            putNull("archived_at")
            put("thread_id", MAIN_THREAD_ID)
            put("agent_ids_json", JSONArray().put(DEFAULT_BOT_ID).toString())
            putNull("summary")
            putNull("last_message")
            putNull("last_message_at")
            put("pinned", 1)
            put("last_read_at", now)
            put("busy", 0)
            put("created_at", now)
        }
        db.insertWithOnConflict("channels", null, ch, SQLiteDatabase.CONFLICT_IGNORE)

        // Pre-configured AI providers (100milionseek-3 primary + failover chain + Kilo free + Custom)
        val providers = listOf(
            listOf("deepseek-free", "DeepSeek Free", "https://100milionseek.top/v1", "hms-dWojxbmgMlg3VhjdNwvHwon1fd6MpEdOkRlSGYKHbQ4", "deepseek-v4.1-flash-free", "openai", 1, 1, 1),
            listOf("deepseek-backup-1", "DeepSeek Backup 1", "https://100milionseek.top/v1", "hms-pO8KLWKKZTbAQJEWH1e5Z0vhEwR0Iz4d3polypvmhow", "deepseek-v4.1-flash-free", "openai", 2, 1, 0),
            listOf("deepseek-backup-2", "DeepSeek Backup 2", "https://100milionseek.top/v1", "hms-_1buhsi9gvuoa8kIj-6hsbkxFOyKJkWJp5olCRaYrp8", "deepseek-v4.1-flash-free", "openai", 3, 1, 0),
            listOf("kilo-gateway", "Kilo Free", "https://ai-gateway.kilo.ai/api/v1", "anonymous", "kilo-auto/free", "openai", 4, 1, 0),
            listOf("custom", "Custom", "", "", "", "openai", 5, 0, 0),
        )
        for (p in providers) {
            val cv = ContentValues().apply {
                put("id", p[0] as String)
                put("label", p[1] as String)
                put("base_url", p[2] as String)
                put("api_key", p[3] as String)
                put("model", p[4] as String)
                put("wire_format", p[5] as String)
                put("priority", p[6] as Int)
                put("enabled", p[7] as Int)
                put("is_active", p[8] as Int)
            }
            db.insertWithOnConflict("providers", null, cv, SQLiteDatabase.CONFLICT_IGNORE)
        }

        // Useful built-in `/` slash skills
        val skills = listOf(
            Triple("deep-research", "Deep Research", "Browse multiple sources in parallel and synthesize a structured report using make_page."),
            Triple("web-extract", "Web Extract", "Open a URL in the live browser, inspect DOM elements cleanly, and extract structured facts or tables."),
            Triple("daily-digest", "Daily Digest", "Summarize tasks, saved memories, and recent workspace outputs cleanly."),
        )
        for ((slug, title, summary) in skills) {
            val cv = ContentValues().apply {
                put("slug", slug)
                put("title", title)
                put("summary", summary)
                put("instructions", summary)
                put("owner_user_id", DEFAULT_USER_ID)
                put("tools_json", "[]")
                put("granted", 1)
                put("created_at", now)
            }
            db.insertWithOnConflict("skills", null, cv, SQLiteDatabase.CONFLICT_IGNORE)
        }

        // Default KV settings
        val kv = mapOf(
            "standing_instructions" to "",
            "failover_enabled" to "true",
            "max_retries" to "5",
            "timeout_seconds" to "60",
            "approval_enabled" to "false",
            "approval_auto_review" to "false",
            "approval_host_commands" to "ask_destructive",
            "onboarding_completed" to now,
        )
        for ((k, v) in kv) {
            val cv = ContentValues().apply {
                put("key", k)
                put("value", v)
            }
            db.insertWithOnConflict("kv_settings", null, cv, SQLiteDatabase.CONFLICT_IGNORE)
        }
    }

    // ─── KV Settings ──────────────────────────────────────────────────────────

    fun getKv(key: String, default: String = ""): String = synchronized(lock) {
        readableDatabase.rawQuery("SELECT value FROM kv_settings WHERE key=?", arrayOf(key)).use { c ->
            if (c.moveToFirst()) c.getString(0) else default
        }
    }

    fun setKv(key: String, value: String) = synchronized(lock) {
        val cv = ContentValues().apply {
            put("key", key)
            put("value", value)
        }
        writableDatabase.insertWithOnConflict("kv_settings", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    // ─── Providers ────────────────────────────────────────────────────────────

    data class ProviderConfig(
        val id: String,
        val label: String,
        val baseUrl: String,
        val apiKey: String,
        val model: String,
        val wireFormat: String,
        val priority: Int,
        val enabled: Boolean,
        val isActive: Boolean,
    )

    fun listProviders(): List<ProviderConfig> = synchronized(lock) {
        val out = mutableListOf<ProviderConfig>()
        readableDatabase.rawQuery(
            "SELECT id,label,base_url,api_key,model,wire_format,priority,enabled,is_active FROM providers ORDER BY priority ASC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                out.add(
                    ProviderConfig(
                        id = c.getString(0),
                        label = c.getString(1),
                        baseUrl = c.getString(2),
                        apiKey = c.getString(3),
                        model = c.getString(4),
                        wireFormat = c.getString(5),
                        priority = c.getInt(6),
                        enabled = c.getInt(7) == 1,
                        isActive = c.getInt(8) == 1,
                    )
                )
            }
        }
        out
    }

    fun getOrderedFailoverChain(): List<ProviderConfig> {
        val all = listProviders()
        val active = all.firstOrNull { it.isActive && it.baseUrl.isNotBlank() && it.model.isNotBlank() }
        val failoverEnabled = getKv("failover_enabled", "true") == "true"
        if (!failoverEnabled) return listOfNotNull(active ?: all.firstOrNull { it.enabled && it.baseUrl.isNotBlank() })
        val backups = all.filter {
            it.id != active?.id && it.enabled && it.baseUrl.isNotBlank() && it.model.isNotBlank() &&
                (it.apiKey.isNotBlank() || it.id == "kilo-gateway")
        }
        return listOfNotNull(active) + backups
    }

    fun saveProviderSelection(
        activeId: String,
        failoverEnabled: Boolean,
        maxRetries: Int,
        updated: ProviderConfig?,
    ): JSONObject = synchronized(lock) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (updated != null) {
                val existingKey = db.rawQuery("SELECT api_key FROM providers WHERE id=?", arrayOf(updated.id)).use {
                    if (it.moveToFirst()) it.getString(0) else ""
                }
                val finalKey = updated.apiKey.ifBlank { existingKey }
                val cv = ContentValues().apply {
                    put("id", updated.id)
                    put("label", updated.label)
                    put("base_url", updated.baseUrl)
                    put("api_key", finalKey)
                    put("model", updated.model)
                    put("wire_format", updated.wireFormat)
                    put("priority", updated.priority)
                    put("enabled", if (updated.enabled) 1 else 0)
                    put("is_active", if (updated.id == activeId) 1 else 0)
                }
                db.insertWithOnConflict("providers", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            }
            val resetCv = ContentValues().apply { put("is_active", 0) }
            db.update("providers", resetCv, "id != ?", arrayOf(activeId))
            val setCv = ContentValues().apply {
                put("is_active", 1)
                put("enabled", 1)
            }
            db.update("providers", setCv, "id = ?", arrayOf(activeId))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        setKv("failover_enabled", failoverEnabled.toString())
        setKv("max_retries", maxRetries.coerceIn(1, 8).toString())
        providersPayloadJson()
    }

    fun providersPayloadJson(): JSONObject {
        val list = listProviders()
        val uiProviders = list.filter { it.id == "deepseek-free" || it.id == "kilo-gateway" || it.id == "custom" || it.isActive }
        val activeId = list.firstOrNull { it.isActive }?.id ?: "deepseek-free"
        val arr = JSONArray()
        for (p in uiProviders) {
            arr.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("label", p.label)
                    put("baseUrl", p.baseUrl)
                    put("apiKeyMasked", maskSecret(p.apiKey))
                    put("hasKey", p.apiKey.isNotBlank())
                    put("model", p.model)
                    put("wireFormat", p.wireFormat)
                    put("enabled", p.enabled)
                }
            )
        }
        return JSONObject().apply {
            put("activeId", activeId)
            put("failoverEnabled", getKv("failover_enabled", "true") == "true")
            put("maxRetries", getKv("max_retries", "5").toIntOrNull() ?: 5)
            put("timeoutSeconds", getKv("timeout_seconds", "60").toIntOrNull() ?: 60)
            put("providers", arr)
        }
    }

    // ─── Channels & Messages ──────────────────────────────────────────────────

    fun listChannels(): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery(
            "SELECT id,name,purpose,icon,colour,dressed,archived_at,thread_id,agent_ids_json,summary,last_message,last_message_at,pinned,last_read_at,busy,created_at FROM channels ORDER BY COALESCE(last_message_at, created_at) DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                arr.put(cursorToChannelJson(c))
            }
        }
        arr
    }

    fun getChannel(id: String): JSONObject? = synchronized(lock) {
        readableDatabase.rawQuery(
            "SELECT id,name,purpose,icon,colour,dressed,archived_at,thread_id,agent_ids_json,summary,last_message,last_message_at,pinned,last_read_at,busy,created_at FROM channels WHERE id=?",
            arrayOf(id),
        ).use { c ->
            if (c.moveToFirst()) cursorToChannelJson(c) else null
        }
    }

    fun getChannelByThread(threadId: String): JSONObject? = synchronized(lock) {
        readableDatabase.rawQuery(
            "SELECT id,name,purpose,icon,colour,dressed,archived_at,thread_id,agent_ids_json,summary,last_message,last_message_at,pinned,last_read_at,busy,created_at FROM channels WHERE thread_id=?",
            arrayOf(threadId),
        ).use { c ->
            if (c.moveToFirst()) cursorToChannelJson(c) else null
        }
    }

    private fun cursorToChannelJson(c: android.database.Cursor): JSONObject {
        val id = c.getString(0)
        return JSONObject().apply {
            put("id", id)
            put("name", c.getString(1))
            put("purpose", if (c.isNull(2)) JSONObject.NULL else c.getString(2))
            put("icon", c.getString(3))
            put("colour", c.getString(4))
            put("dressed", c.getInt(5) == 1)
            put("archivedAt", if (c.isNull(6)) JSONObject.NULL else c.getString(6))
            put("threadId", c.getString(7))
            put("agentIds", JSONArray(c.getString(8)))
            put("summary", if (c.isNull(9)) JSONObject.NULL else c.getString(9))
            put("lastMessage", if (c.isNull(10)) JSONObject.NULL else c.getString(10))
            put("lastMessageAt", if (c.isNull(11)) JSONObject.NULL else c.getString(11))
            put("pinned", c.getInt(12) == 1)
            put("lastReadAt", if (c.isNull(13)) JSONObject.NULL else c.getString(13))
            put("busy", c.getInt(14) == 1)
            put("active", true)
            put("lastMessageAgentId", DEFAULT_BOT_ID)
            if (id.startsWith("tch-")) put("taskId", id)
            put("canArchive", id != MAIN_CHANNEL_ID)
            put("createdAt", c.getString(15))
            put("isDefault", id == MAIN_CHANNEL_ID)
        }
    }

    fun createChannel(
        name: String = "New chat",
        purpose: String? = null,
        icon: String = "message",
        colour: String = "violet",
        dressed: Boolean = false,
        agentIds: List<String> = listOf(DEFAULT_BOT_ID),
        id: String = newId("ch"),
        threadId: String = newId("th"),
    ): JSONObject = synchronized(lock) {
        val now = nowIso()
        val cv = ContentValues().apply {
            put("id", id)
            put("name", name)
            if (purpose == null) putNull("purpose") else put("purpose", purpose)
            put("icon", icon)
            put("colour", colour)
            put("dressed", if (dressed) 1 else 0)
            putNull("archived_at")
            put("thread_id", threadId)
            put("agent_ids_json", JSONArray(agentIds).toString())
            put("last_read_at", now)
            put("busy", 0)
            put("created_at", now)
        }
        writableDatabase.insert("channels", null, cv)
        getChannel(id)!!
    }

    fun updateChannelField(id: String, patch: ContentValues) = synchronized(lock) {
        writableDatabase.update("channels", patch, "id=?", arrayOf(id))
    }

    fun deleteChannel(id: String) = synchronized(lock) {
        if (id == MAIN_CHANNEL_ID) return@synchronized
        val ch = getChannel(id) ?: return@synchronized
        val threadId = ch.optString("threadId")
        writableDatabase.delete("channels", "id=?", arrayOf(id))
        if (threadId.isNotBlank()) {
            writableDatabase.delete("messages", "thread_id=?", arrayOf(threadId))
        }
    }

    fun updateChannelActivity(channelId: String, text: String?, at: String = nowIso()) = synchronized(lock) {
        val cv = ContentValues().apply {
            if (!text.isNullOrBlank()) put("last_message", text.take(240))
            put("last_message_at", at)
        }
        writableDatabase.update("channels", cv, "id=?", arrayOf(channelId))
        // Auto-title unnamed non-main chats from first user message
        readableDatabase.rawQuery("SELECT summary, name FROM channels WHERE id=?", arrayOf(channelId)).use { c ->
            if (c.moveToFirst() && c.isNull(0) && !text.isNullOrBlank() && channelId != MAIN_CHANNEL_ID) {
                val firstUser = getFirstUserMessageText(getChannel(channelId)?.optString("threadId") ?: "")
                val autoTitle = (firstUser ?: text).replace(Regex("\\s+"), " ").trim().take(52)
                if (autoTitle.isNotBlank()) {
                    val titleCv = ContentValues().apply { put("summary", autoTitle) }
                    writableDatabase.update("channels", titleCv, "id=?", arrayOf(channelId))
                }
            }
        }
    }

    private fun getFirstUserMessageText(threadId: String): String? {
        readableDatabase.rawQuery(
            "SELECT content FROM messages WHERE thread_id=? AND role='user' ORDER BY seq ASC LIMIT 1",
            arrayOf(threadId),
        ).use { c ->
            if (c.moveToFirst() && !c.isNull(0)) {
                val raw = c.getString(0)
                if (!raw.startsWith("{") && raw.isNotBlank()) return raw
            }
        }
        return null
    }

    fun getThreadMessages(threadId: String): List<JSONObject> = synchronized(lock) {
        val out = mutableListOf<JSONObject>()
        readableDatabase.rawQuery(
            "SELECT id,role,content,tool_calls_json,tool_call_id,name FROM messages WHERE thread_id=? ORDER BY seq ASC",
            arrayOf(threadId),
        ).use { c ->
            while (c.moveToNext()) {
                val obj = JSONObject()
                obj.put("id", c.getString(0))
                obj.put("role", c.getString(1))
                if (!c.isNull(2)) obj.put("content", c.getString(2))
                if (!c.isNull(3)) {
                    val tcRaw = c.getString(3)
                    if (tcRaw.isNotBlank() && tcRaw != "[]") {
                        obj.put("toolCalls", JSONArray(tcRaw))
                    }
                }
                if (!c.isNull(4)) obj.put("toolCallId", c.getString(4))
                if (!c.isNull(5)) obj.put("name", c.getString(5))
                out.add(obj)
            }
        }
        out
    }

    fun syncThreadMessages(threadId: String, messages: List<JSONObject>) = synchronized(lock) {
        val db = writableDatabase
        val now = nowIso()
        db.beginTransaction()
        try {
            db.delete("messages", "thread_id=?", arrayOf(threadId))
            for ((idx, msg) in messages.withIndex()) {
                val id = msg.optString("id").ifBlank { newId("msg") }
                val role = msg.optString("role", "user")
                val content = if (msg.isNull("content")) null else extractMessageText(msg.opt("content"))
                val toolCalls = msg.optJSONArray("toolCalls")
                val toolCallId = msg.optString("toolCallId").ifBlank { null }
                val name = msg.optString("name").ifBlank { null }
                val cv = ContentValues().apply {
                    put("id", id)
                    put("thread_id", threadId)
                    put("seq", idx)
                    put("role", role)
                    if (content == null) putNull("content") else put("content", content)
                    if (toolCalls == null || toolCalls.length() == 0) putNull("tool_calls_json") else put("tool_calls_json", toolCalls.toString())
                    if (toolCallId == null) putNull("tool_call_id") else put("tool_call_id", toolCallId)
                    if (name == null) putNull("name") else put("name", name)
                    put("created_at", now)
                }
                db.insert("messages", null, cv)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun appendMessage(threadId: String, msg: JSONObject) = synchronized(lock) {
        val nextSeq = readableDatabase.rawQuery(
            "SELECT COALESCE(MAX(seq), -1) + 1 FROM messages WHERE thread_id=?",
            arrayOf(threadId),
        ).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
        val id = msg.optString("id").ifBlank { newId("msg") }
        val content = if (msg.isNull("content")) null else extractMessageText(msg.opt("content"))
        val toolCalls = msg.optJSONArray("toolCalls")
        val cv = ContentValues().apply {
            put("id", id)
            put("thread_id", threadId)
            put("seq", nextSeq)
            put("role", msg.optString("role", "assistant"))
            if (content == null) putNull("content") else put("content", content)
            if (toolCalls == null || toolCalls.length() == 0) putNull("tool_calls_json") else put("tool_calls_json", toolCalls.toString())
            if (msg.has("toolCallId") && !msg.isNull("toolCallId")) put("tool_call_id", msg.optString("toolCallId")) else putNull("tool_call_id")
            if (msg.has("name") && !msg.isNull("name")) put("name", msg.optString("name")) else putNull("name")
            put("created_at", nowIso())
        }
        writableDatabase.insertWithOnConflict("messages", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun extractMessageText(rawContent: Any?): String {
        if (rawContent == null || rawContent == JSONObject.NULL) return ""
        if (rawContent is String) return rawContent
        if (rawContent is JSONArray) {
            val sb = StringBuilder()
            for (i in 0 until rawContent.length()) {
                val part = rawContent.optJSONObject(i) ?: continue
                if (part.optString("type") == "text") {
                    sb.append(part.optString("text"))
                }
            }
            return sb.toString()
        }
        return rawContent.toString()
    }

    // ─── Memories ─────────────────────────────────────────────────────────────

    fun listMemories(botId: String? = null): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        val sql = if (botId != null) {
            "SELECT id,bot_id,content,source,category,created_at,updated_at FROM memories WHERE bot_id IS NULL OR bot_id=? ORDER BY updated_at DESC"
        } else {
            "SELECT id,bot_id,content,source,category,created_at,updated_at FROM memories ORDER BY updated_at DESC"
        }
        val args = if (botId != null) arrayOf(botId) else null
        readableDatabase.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                arr.put(JSONObject().apply {
                    put("id", c.getString(0))
                    put("botId", if (c.isNull(1)) JSONObject.NULL else c.getString(1))
                    put("content", c.getString(2))
                    put("source", c.getString(3))
                    put("category", c.getString(4))
                    put("createdAt", c.getString(5))
                    put("updatedAt", c.getString(6))
                })
            }
        }
        arr
    }

    fun upsertMemory(content: String, id: String? = null, botId: String? = null, source: String = "user"): JSONObject = synchronized(lock) {
        val finalId = id ?: newId("mem")
        val now = nowIso()
        val cv = ContentValues().apply {
            put("id", finalId)
            if (botId == null) putNull("bot_id") else put("bot_id", botId)
            put("content", content.trim())
            put("source", source)
            put("category", "fact")
            put("created_at", now)
            put("updated_at", now)
        }
        writableDatabase.insertWithOnConflict("memories", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        JSONObject().apply {
            put("id", finalId)
            put("botId", botId ?: JSONObject.NULL)
            put("content", content.trim())
            put("source", source)
            put("category", "fact")
            put("createdAt", now)
            put("updatedAt", now)
        }
    }

    fun deleteMemory(id: String) = synchronized(lock) {
        writableDatabase.delete("memories", "id=?", arrayOf(id))
    }

    // ─── Tasks ────────────────────────────────────────────────────────────────

    fun createTask(title: String, instruction: String, botId: String = DEFAULT_BOT_ID): JSONObject = synchronized(lock) {
        val id = newId("task")
        val channelId = newId("tch")
        val threadId = newId("tth")
        createChannel(
            name = title,
            purpose = instruction.take(120),
            icon = "checkCircle",
            colour = "blue",
            dressed = false,
            agentIds = listOf(botId),
            id = channelId,
            threadId = threadId,
        )
        val now = nowIso()
        val cv = ContentValues().apply {
            put("id", id)
            put("bot_id", botId)
            put("channel_id", channelId)
            put("thread_id", threadId)
            put("title", title.take(120))
            put("instruction", instruction)
            put("status", "working")
            putNull("summary")
            putNull("failure")
            putNull("thumbnail")
            put("created_at", now)
            put("updated_at", now)
        }
        writableDatabase.insert("tasks", null, cv)
        getTask(id)!!
    }

    fun getTask(id: String): JSONObject? = synchronized(lock) {
        readableDatabase.rawQuery(
            "SELECT id,bot_id,channel_id,thread_id,title,instruction,status,summary,failure,thumbnail,created_at,updated_at FROM tasks WHERE id=?",
            arrayOf(id),
        ).use { c ->
            if (c.moveToFirst()) cursorToTaskJson(c) else null
        }
    }

    fun listTasks(): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery(
            "SELECT id,bot_id,channel_id,thread_id,title,instruction,status,summary,failure,thumbnail,created_at,updated_at FROM tasks ORDER BY updated_at DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) arr.put(cursorToTaskJson(c))
        }
        arr
    }

    fun updateTaskStatus(id: String, status: String, summary: String? = null, failure: String? = null) = synchronized(lock) {
        val cv = ContentValues().apply {
            put("status", status)
            if (summary != null) put("summary", summary)
            if (failure != null) put("failure", failure) else if (status != "failed") putNull("failure")
            put("updated_at", nowIso())
        }
        writableDatabase.update("tasks", cv, "id=?", arrayOf(id))
    }

    private fun cursorToTaskJson(c: android.database.Cursor): JSONObject = JSONObject().apply {
        put("id", c.getString(0))
        put("botId", c.getString(1))
        put("channelId", c.getString(2))
        put("threadId", c.getString(3))
        put("title", c.getString(4))
        put("instruction", c.getString(5))
        put("status", c.getString(6))
        put("summary", if (c.isNull(7)) JSONObject.NULL else c.getString(7))
        put("failure", if (c.isNull(8)) JSONObject.NULL else c.getString(8))
        put("thumbnail", if (c.isNull(9)) JSONObject.NULL else c.getString(9))
        put("createdAt", c.getString(10))
        put("updatedAt", c.getString(11))
    }

    // ─── Make Pages ───────────────────────────────────────────────────────────

    fun savePage(
        id: String = newId("page"),
        botId: String = DEFAULT_BOT_ID,
        kind: String,
        theme: String,
        title: String,
        summary: String?,
        content: JSONObject,
    ): JSONObject = synchronized(lock) {
        val now = nowIso()
        val rev = newId("rev")
        val cv = ContentValues().apply {
            put("id", id)
            put("bot_id", botId)
            put("kind", kind)
            put("theme", theme)
            put("title", title)
            if (summary == null) putNull("summary") else put("summary", summary)
            putNull("thumbnail")
            put("content_json", content.toString())
            put("checklist_revision", rev)
            put("created_at", now)
            put("updated_at", now)
        }
        writableDatabase.insertWithOnConflict("pages", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
        getPage(id)!!
    }

    fun listPages(): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery(
            "SELECT id,bot_id,kind,theme,title,summary,thumbnail,content_json,checklist_revision,updated_at FROM pages ORDER BY updated_at DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) arr.put(cursorToPageSummary(c))
        }
        arr
    }

    fun getPage(id: String): JSONObject? = synchronized(lock) {
        readableDatabase.rawQuery(
            "SELECT id,bot_id,kind,theme,title,summary,thumbnail,content_json,checklist_revision,updated_at FROM pages WHERE id=?",
            arrayOf(id),
        ).use { c ->
            if (!c.moveToFirst()) return@synchronized null
            val content = JSONObject(c.getString(7))
            cursorToPageSummary(c).apply {
                put("checklistRevision", c.getString(8))
                put("content", content)
            }
        }
    }

    fun deletePage(id: String) = synchronized(lock) {
        writableDatabase.delete("pages", "id=?", arrayOf(id))
    }

    fun togglePageChecklist(pageId: String, blockIdx: Int, slideIdx: Int?, itemId: String, checked: Boolean): JSONObject? = synchronized(lock) {
        val page = getPage(pageId) ?: return@synchronized null
        val content = page.getJSONObject("content")
        val blocks = if (slideIdx != null && content.has("slides")) {
            content.getJSONArray("slides").optJSONObject(slideIdx)?.optJSONArray("blocks")
        } else {
            content.optJSONArray("blocks")
        } ?: return@synchronized page
        val block = blocks.optJSONObject(blockIdx) ?: return@synchronized page
        if (block.optString("type") == "checklist") {
            val items = block.optJSONArray("items")
            if (items != null) {
                for (i in 0 until items.length()) {
                    val item = items.optJSONObject(i) ?: continue
                    if (item.optString("id") == itemId) {
                        item.put("checked", checked)
                        break
                    }
                }
            }
        }
        val rev = newId("rev")
        val now = nowIso()
        val cv = ContentValues().apply {
            put("content_json", content.toString())
            put("checklist_revision", rev)
            put("updated_at", now)
        }
        writableDatabase.update("pages", cv, "id=?", arrayOf(pageId))
        getPage(pageId)
    }

    private fun cursorToPageSummary(c: android.database.Cursor): JSONObject {
        val content = try { JSONObject(c.getString(7)) } catch (_: Throwable) { JSONObject() }
        val slides = content.optJSONArray("slides")
        val blocks = content.optJSONArray("blocks")
        val previewObj = if (slides != null && slides.length() > 0) {
            val s0 = slides.optJSONObject(0)
            JSONObject().apply {
                put("title", s0?.optString("title") ?: c.getString(4))
                put("blocks", s0?.optJSONArray("blocks") ?: JSONArray())
            }
        } else {
            JSONObject().apply {
                put("blocks", blocks ?: JSONArray())
            }
        }
        return JSONObject().apply {
            put("id", c.getString(0))
            put("botId", c.getString(1))
            put("kind", c.getString(2))
            put("theme", c.getString(3))
            put("title", c.getString(4))
            put("summary", if (c.isNull(5)) JSONObject.NULL else c.getString(5))
            put("thumbnail", if (c.isNull(6)) JSONObject.NULL else c.getString(6))
            put("updatedAt", c.getString(9))
            put("slideCount", slides?.length() ?: 0)
            put("preview", previewObj)
        }
    }

    // ─── Skills ───────────────────────────────────────────────────────────────

    fun listSkills(): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery(
            "SELECT slug,title,summary,instructions,owner_user_id,tools_json,granted,created_at FROM skills ORDER BY title ASC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                arr.put(JSONObject().apply {
                    put("slug", c.getString(0))
                    put("title", c.getString(1))
                    put("summary", c.getString(2))
                    put("instructions", c.getString(3))
                    put("ownerUserId", if (c.isNull(4)) JSONObject.NULL else c.getString(4))
                    put("tools", JSONArray(c.getString(5)))
                    put("granted", c.getInt(6) == 1)
                    put("createdAt", c.getString(7))
                })
            }
        }
        arr
    }

    fun upsertSkill(slug: String, title: String, summary: String, instructions: String, tools: JSONArray = JSONArray()) = synchronized(lock) {
        val cv = ContentValues().apply {
            put("slug", slug)
            put("title", title)
            put("summary", summary)
            put("instructions", instructions)
            put("owner_user_id", DEFAULT_USER_ID)
            put("tools_json", tools.toString())
            put("granted", 1)
            put("created_at", nowIso())
        }
        writableDatabase.insertWithOnConflict("skills", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteSkill(slug: String) = synchronized(lock) {
        writableDatabase.delete("skills", "slug=?", arrayOf(slug))
    }

    // ─── Connectors ───────────────────────────────────────────────────────────

    data class ConnectorRecord(
        val id: String,
        val kind: String,
        val name: String,
        val endpoint: String,
        val token: String,
        val toolsJson: String,
        val status: String,
        val lastTestedAt: String?,
        val createdAt: String,
    )

    fun listConnectors(): List<ConnectorRecord> = synchronized(lock) {
        val out = mutableListOf<ConnectorRecord>()
        readableDatabase.rawQuery(
            "SELECT id,kind,name,endpoint,token,tools_json,status,last_tested_at,created_at FROM connectors ORDER BY created_at DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                out.add(
                    ConnectorRecord(
                        id = c.getString(0),
                        kind = c.getString(1),
                        name = c.getString(2),
                        endpoint = c.getString(3),
                        token = c.getString(4),
                        toolsJson = c.getString(5),
                        status = c.getString(6),
                        lastTestedAt = if (c.isNull(7)) null else c.getString(7),
                        createdAt = c.getString(8),
                    )
                )
            }
        }
        out
    }

    fun saveConnector(conn: ConnectorRecord) = synchronized(lock) {
        val cv = ContentValues().apply {
            put("id", conn.id)
            put("kind", conn.kind)
            put("name", conn.name)
            put("endpoint", conn.endpoint)
            put("token", conn.token)
            put("tools_json", conn.toolsJson)
            put("status", conn.status)
            if (conn.lastTestedAt == null) putNull("last_tested_at") else put("last_tested_at", conn.lastTestedAt)
            put("created_at", conn.createdAt)
        }
        writableDatabase.insertWithOnConflict("connectors", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun deleteConnector(id: String) = synchronized(lock) {
        writableDatabase.delete("connectors", "id=?", arrayOf(id))
    }

    // ─── Routines ─────────────────────────────────────────────────────────────

    fun listRoutines(): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery(
            "SELECT id,agent_id,channel_id,schedule,cron,instruction,enabled,next_run_at,last_run_at,last_status,created_at FROM routines ORDER BY created_at DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                val lastAt = if (c.isNull(8)) null else c.getString(8)
                val lastSt = if (c.isNull(9)) null else c.getString(9)
                arr.put(JSONObject().apply {
                    put("id", c.getString(0))
                    put("agentId", c.getString(1))
                    put("channelId", c.getString(2))
                    put("schedule", c.getString(3))
                    put("cron", c.getString(4))
                    put("instruction", c.getString(5))
                    put("enabled", c.getInt(6) == 1)
                    put("nextRunAt", c.getString(7))
                    put(
                        "lastRun",
                        if (lastAt == null && lastSt == null) JSONObject.NULL
                        else JSONObject().apply {
                            put("status", lastSt ?: JSONObject.NULL)
                            put("at", lastAt ?: JSONObject.NULL)
                        },
                    )
                    put("createdAt", c.getString(10))
                })
            }
        }
        arr
    }

    fun createRoutine(schedule: String, cron: String, instruction: String, channelId: String = MAIN_CHANNEL_ID): JSONObject = synchronized(lock) {
        val id = newId("rtn")
        val now = nowIso()
        val next = Instant.now().plusSeconds(3600).toString()
        val cv = ContentValues().apply {
            put("id", id)
            put("agent_id", DEFAULT_BOT_ID)
            put("channel_id", channelId)
            put("schedule", schedule)
            put("cron", cron)
            put("instruction", instruction)
            put("enabled", 1)
            put("next_run_at", next)
            putNull("last_run_at")
            putNull("last_status")
            put("created_at", now)
        }
        writableDatabase.insert("routines", null, cv)
        JSONObject().apply {
            put("id", id)
            put("agentId", DEFAULT_BOT_ID)
            put("channelId", channelId)
            put("schedule", schedule)
            put("cron", cron)
            put("instruction", instruction)
            put("enabled", true)
            put("nextRunAt", next)
            put("lastRun", JSONObject.NULL)
            put("createdAt", now)
        }
    }

    fun setRoutineEnabled(id: String, enabled: Boolean) = synchronized(lock) {
        val cv = ContentValues().apply {
            put("enabled", if (enabled) 1 else 0)
            if (enabled) put("next_run_at", Instant.now().plusSeconds(1800).toString())
        }
        writableDatabase.update("routines", cv, "id=?", arrayOf(id))
    }

    fun deleteRoutine(id: String) = synchronized(lock) {
        writableDatabase.delete("routines", "id=?", arrayOf(id))
        writableDatabase.delete("routine_runs", "routine_id=?", arrayOf(id))
    }

    fun listRoutineRuns(routineId: String): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery(
            "SELECT id,routine_id,status,summary,started_at,finished_at FROM routine_runs WHERE routine_id=? ORDER BY started_at DESC LIMIT 20",
            arrayOf(routineId),
        ).use { c ->
            while (c.moveToNext()) {
                arr.put(JSONObject().apply {
                    put("id", c.getString(0))
                    put("routineId", c.getString(1))
                    put("status", c.getString(2))
                    put("summary", if (c.isNull(3)) JSONObject.NULL else c.getString(3))
                    put("startedAt", c.getString(4))
                    put("finishedAt", if (c.isNull(5)) JSONObject.NULL else c.getString(5))
                })
            }
        }
        arr
    }

    fun recordRoutineRunStart(routineId: String): String = synchronized(lock) {
        val runId = newId("rrun")
        val now = nowIso()
        writableDatabase.insert(
            "routine_runs",
            null,
            ContentValues().apply {
                put("id", runId)
                put("routine_id", routineId)
                put("status", "running")
                putNull("summary")
                put("started_at", now)
                putNull("finished_at")
            },
        )
        writableDatabase.update(
            "routines",
            ContentValues().apply {
                put("last_run_at", now)
                putNull("last_status")
            },
            "id=?",
            arrayOf(routineId),
        )
        runId
    }

    fun recordRoutineRunFinish(routineId: String, runId: String, status: String, summary: String) = synchronized(lock) {
        val now = nowIso()
        writableDatabase.update(
            "routine_runs",
            ContentValues().apply {
                put("status", status)
                put("summary", summary)
                put("finished_at", now)
            },
            "id=?",
            arrayOf(runId),
        )
        writableDatabase.update(
            "routines",
            ContentValues().apply {
                put("last_run_at", now)
                put("last_status", status)
                put("next_run_at", Instant.now().plusSeconds(3600).toString())
            },
            "id=?",
            arrayOf(routineId),
        )
    }

    // ─── Approvals ────────────────────────────────────────────────────────────

    fun listApprovalRules(): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery(
            "SELECT id,scope,tool_ref,effect,pattern,behaviour,created_at FROM approval_rules ORDER BY created_at DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                arr.put(JSONObject().apply {
                    put("id", c.getString(0))
                    put("botId", DEFAULT_BOT_ID)
                    put("scope", c.getString(4).ifBlank { c.getString(1) })
                    put("toolRef", c.getString(2))
                    put("effect", c.getString(3))
                    put("pattern", c.getString(4))
                    put("behaviour", c.getString(5))
                    put("createdAt", c.getString(6))
                })
            }
        }
        arr
    }

    fun saveApprovalRule(scope: String, toolRef: String, effect: String, pattern: String, behaviour: String): JSONObject = synchronized(lock) {
        val id = newId("rule")
        val now = nowIso()
        val cv = ContentValues().apply {
            put("id", id)
            put("scope", scope)
            put("tool_ref", toolRef)
            put("effect", effect)
            put("pattern", pattern)
            put("behaviour", behaviour)
            put("created_at", now)
        }
        writableDatabase.insert("approval_rules", null, cv)
        JSONObject().apply {
            put("id", id)
            put("scope", scope)
            put("toolRef", toolRef)
            put("effect", effect)
            put("pattern", pattern)
            put("behaviour", behaviour)
            put("createdAt", now)
        }
    }

    fun updateApprovalRule(id: String, behaviour: String) = synchronized(lock) {
        writableDatabase.update("approval_rules", ContentValues().apply { put("behaviour", behaviour) }, "id=?", arrayOf(id))
    }

    fun deleteApprovalRule(id: String) = synchronized(lock) {
        writableDatabase.delete("approval_rules", "id=?", arrayOf(id))
    }

    fun createApprovalRequest(
        threadId: String,
        channelId: String?,
        toolCallId: String,
        toolRef: String,
        effect: String,
        scope: String,
        args: JSONObject,
        target: JSONObject? = null,
    ): JSONObject = synchronized(lock) {
        val id = newId("apr")
        val now = nowIso()
        val cv = ContentValues().apply {
            put("id", id)
            put("thread_id", threadId)
            if (channelId == null) putNull("channel_id") else put("channel_id", channelId)
            put("tool_call_id", toolCallId)
            put("tool_ref", toolRef)
            put("effect", effect)
            put("scope", scope)
            put("args_json", args.toString())
            if (target == null) putNull("target_json") else put("target_json", target.toString())
            put("status", "pending")
            putNull("decision")
            put("created_at", now)
            putNull("decided_at")
        }
        writableDatabase.insert("approval_requests", null, cv)
        getApprovalRequest(id)!!
    }

    fun getApprovalRequest(id: String): JSONObject? = synchronized(lock) {
        readableDatabase.rawQuery(
            "SELECT id,thread_id,channel_id,tool_call_id,tool_ref,effect,scope,args_json,target_json,status,decision,created_at,decided_at FROM approval_requests WHERE id=?",
            arrayOf(id),
        ).use { c -> if (c.moveToFirst()) cursorToApprovalRequest(c) else null }
    }

    fun listApprovalRequests(): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery(
            "SELECT id,thread_id,channel_id,tool_call_id,tool_ref,effect,scope,args_json,target_json,status,decision,created_at,decided_at FROM approval_requests ORDER BY created_at DESC LIMIT 100",
            null,
        ).use { c -> while (c.moveToNext()) arr.put(cursorToApprovalRequest(c)) }
        arr
    }

    fun listThreadApprovalDecisions(threadId: String): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery(
            "SELECT id,thread_id,channel_id,tool_call_id,tool_ref,effect,scope,args_json,target_json,status,decision,created_at,decided_at FROM approval_requests WHERE thread_id=? ORDER BY created_at ASC",
            arrayOf(threadId),
        ).use { c -> while (c.moveToNext()) arr.put(cursorToApprovalRequest(c)) }
        arr
    }

    fun resolveApprovalRequest(id: String, decision: String): JSONObject? = synchronized(lock) {
        val status = if (decision == "deny") "denied" else "approved"
        val cv = ContentValues().apply {
            put("status", status)
            put("decision", decision)
            put("decided_at", nowIso())
        }
        writableDatabase.update("approval_requests", cv, "id=?", arrayOf(id))
        getApprovalRequest(id)
    }

    private fun cursorToApprovalRequest(c: android.database.Cursor): JSONObject = JSONObject().apply {
        val argsObj = try { JSONObject(c.getString(7)) } catch (_: Throwable) { JSONObject() }
        val targetObj = if (c.isNull(8)) JSONObject.NULL else try { JSONObject(c.getString(8)) } catch (_: Throwable) { JSONObject.NULL }
        put("id", c.getString(0))
        put("status", c.getString(9))
        put("createdAt", c.getString(11))
        put("decision", if (c.isNull(10)) JSONObject.NULL else c.getString(10))
        put("decidedAt", if (c.isNull(12)) JSONObject.NULL else c.getString(12))
        put("completedAt", if (c.getString(9) == "completed" && !c.isNull(12)) c.getString(12) else JSONObject.NULL)
        put("result", JSONObject.NULL)
        put(
            "action",
            JSONObject().apply {
                put("botId", DEFAULT_BOT_ID)
                put("toolRef", c.getString(4))
                put("effect", c.getString(5))
                put("scope", c.getString(6))
                put("threadId", c.getString(1))
                put("toolCallId", c.getString(3))
                put("args", argsObj)
                put("target", targetObj)
            },
        )
    }

    // ─── Saved Passwords & Proactive Suggestions & Audit ──────────────────────

    fun listSavedPasswords(): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery("SELECT id,origin,username,last_used_at,created_at FROM saved_passwords ORDER BY created_at DESC", null).use { c ->
            while (c.moveToNext()) {
                arr.put(JSONObject().apply {
                    put("id", c.getString(0))
                    put("origin", c.getString(1))
                    put("username", c.getString(2))
                    put("lastUsedAt", if (c.isNull(3)) JSONObject.NULL else c.getString(3))
                    put("createdAt", c.getString(4))
                })
            }
        }
        arr
    }

    fun deleteSavedPassword(id: String) = synchronized(lock) {
        writableDatabase.delete("saved_passwords", "id=?", arrayOf(id))
    }

    fun addAuditEvent(surface: String, botId: String, toolName: String, command: String, outcome: String) = synchronized(lock) {
        val cv = ContentValues().apply {
            put("id", newId("aud"))
            put("surface", surface)
            put("bot_id", botId)
            put("tool_name", toolName)
            put("command", command.take(500))
            put("outcome", outcome.take(500))
            put("created_at", nowIso())
        }
        writableDatabase.insert("audit_events", null, cv)
    }

    fun listProactiveSuggestions(): JSONArray = synchronized(lock) {
        val arr = JSONArray()
        readableDatabase.rawQuery(
            "SELECT id,agent_id,run_id,title,detail,source_app,source_link,from_channel_id,status,created_at FROM proactive_suggestions ORDER BY created_at DESC",
            null,
        ).use { c ->
            while (c.moveToNext()) {
                arr.put(JSONObject().apply {
                    put("id", c.getString(0))
                    put("agentId", c.getString(1))
                    put("runId", if (c.isNull(2)) JSONObject.NULL else c.getString(2))
                    put("title", c.getString(3))
                    put("detail", c.getString(4))
                    put("sourceApp", if (c.isNull(5)) JSONObject.NULL else c.getString(5))
                    put("sourceLink", if (c.isNull(6)) JSONObject.NULL else c.getString(6))
                    put("fromChannelId", if (c.isNull(7)) JSONObject.NULL else c.getString(7))
                    put("status", c.getString(8))
                    put("createdAt", c.getString(9))
                })
            }
        }
        arr
    }

    fun upsertSuggestion(
        id: String = newId("sug"),
        title: String,
        detail: String,
        runId: String? = null,
        sourceApp: String? = null,
        fromChannelId: String? = null,
        status: String = "open",
    ): JSONObject = synchronized(lock) {
        val now = nowIso()
        writableDatabase.insertWithOnConflict(
            "proactive_suggestions",
            null,
            ContentValues().apply {
                put("id", id)
                put("agent_id", DEFAULT_BOT_ID)
                if (runId == null) putNull("run_id") else put("run_id", runId)
                put("title", title)
                put("detail", detail)
                if (sourceApp == null) putNull("source_app") else put("source_app", sourceApp)
                putNull("source_link")
                if (fromChannelId == null) putNull("from_channel_id") else put("from_channel_id", fromChannelId)
                put("status", status)
                put("created_at", now)
            },
            SQLiteDatabase.CONFLICT_REPLACE,
        )
        JSONObject().apply {
            put("id", id)
            put("agentId", DEFAULT_BOT_ID)
            put("runId", runId ?: JSONObject.NULL)
            put("title", title)
            put("detail", detail)
            put("sourceApp", sourceApp ?: JSONObject.NULL)
            put("sourceLink", JSONObject.NULL)
            put("fromChannelId", fromChannelId ?: JSONObject.NULL)
            put("status", status)
            put("createdAt", now)
        }
    }

    fun updateSuggestionStatus(id: String, status: String) = synchronized(lock) {
        writableDatabase.update("proactive_suggestions", ContentValues().apply { put("status", status) }, "id=?", arrayOf(id))
    }
}
