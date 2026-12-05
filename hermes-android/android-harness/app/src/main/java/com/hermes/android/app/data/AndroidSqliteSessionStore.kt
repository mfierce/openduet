package com.hermes.android.app.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.hermes.android.core.approval.ApprovalRule
import com.hermes.android.core.approval.ApprovalStore
import com.hermes.android.core.model.AutomationSuggestion
import com.hermes.android.core.model.CheckpointRecord
import com.hermes.android.core.model.CronJob
import com.hermes.android.core.model.CronRunRecord
import com.hermes.android.core.model.KanbanCard
import com.hermes.android.core.model.Message
import com.hermes.android.core.model.MessageRole
import com.hermes.android.core.model.ProjectRecord
import com.hermes.android.core.model.SessionRecord
import com.hermes.android.core.model.SessionSearchHit
import com.hermes.android.core.model.StandingRule
import com.hermes.android.core.model.TodoItem
import com.hermes.android.core.model.ToolCall
import com.hermes.android.core.persistence.CronJobStore
import com.hermes.android.core.persistence.SessionStore
import com.hermes.android.core.persistence.StoreStats
import com.hermes.android.core.scope.ProfileScope
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Per-profile on-device SQLite persistence (`hermes_state.py` + `persistence/sqlite/` port).
 * Uses WAL mode, `PRAGMA foreign_keys = ON`, `busy_timeout = 5000`, and `FTS4` full-text search
 * with a graceful `LIKE` fallback so it works cleanly across all Android 8+ devices.
 */
class AndroidSqliteSessionStore(
    context: Context,
    private val scope: ProfileScope,
) : SQLiteOpenHelper(context.applicationContext, scope.dbFile.absolutePath, null, DB_VERSION),
    SessionStore, CronJobStore, ApprovalStore {

    companion object {
        private const val DB_VERSION = 3
    }

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    @Volatile private var ftsAvailable: Boolean = true

    init {
        // WAL must be requested on the helper, not inside onConfigure (which can throw on some devices).
        runCatching { setWriteAheadLoggingEnabled(true) }
    }

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
        db.rawQuery("PRAGMA busy_timeout = 5000", null).close()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS sessions (
                id TEXT PRIMARY KEY,
                profile_name TEXT NOT NULL,
                title TEXT NOT NULL,
                model TEXT NOT NULL,
                provider_id TEXT NOT NULL,
                system_prompt_snapshot TEXT NOT NULL,
                system_prompt_hash TEXT NOT NULL,
                skills_fingerprint TEXT NOT NULL,
                last_sent_skills_fingerprint TEXT NOT NULL DEFAULT '',
                tool_schema_hash TEXT NOT NULL,
                parent_session_id TEXT,
                source_tag TEXT NOT NULL DEFAULT 'chat',
                unread_inbox INTEGER NOT NULL DEFAULT 0,
                user_turn_count INTEGER NOT NULL DEFAULT 0,
                compaction_count INTEGER NOT NULL DEFAULT 0,
                total_input_tokens INTEGER NOT NULL DEFAULT 0,
                total_output_tokens INTEGER NOT NULL DEFAULT 0,
                cache_read_tokens INTEGER NOT NULL DEFAULT 0,
                cache_write_tokens INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_sessions_profile ON sessions(profile_name, updated_at DESC)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS messages (
                id TEXT PRIMARY KEY,
                session_id TEXT NOT NULL,
                seq INTEGER NOT NULL,
                role TEXT NOT NULL,
                content TEXT NOT NULL,
                api_content TEXT,
                attachments_json TEXT NOT NULL DEFAULT '[]',
                reasoning TEXT,
                reasoning_signature TEXT,
                tool_calls_json TEXT NOT NULL,
                tool_call_id TEXT,
                tool_name TEXT,
                token_estimate INTEGER NOT NULL DEFAULT 0,
                is_compaction_summary INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL,
                FOREIGN KEY(session_id) REFERENCES sessions(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_messages_session_seq ON messages(session_id, seq ASC)")

        try {
            db.execSQL(
                "CREATE VIRTUAL TABLE IF NOT EXISTS messages_fts USING fts4(message_id, session_id, profile_name, role, content)"
            )
        } catch (_: Throwable) {
            ftsAvailable = false
        }

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS todos (
                session_id TEXT PRIMARY KEY,
                items_json TEXT NOT NULL,
                updated_at INTEGER NOT NULL,
                FOREIGN KEY(session_id) REFERENCES sessions(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS checkpoints (
                id TEXT PRIMARY KEY,
                session_id TEXT NOT NULL,
                relative_path TEXT NOT NULL,
                existed_before INTEGER NOT NULL,
                backup_file_path TEXT NOT NULL,
                tool_name TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS approvals (
                rule_key TEXT PRIMARY KEY,
                tool_name TEXT NOT NULL,
                pattern_summary TEXT NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cron_jobs (
                id TEXT PRIMARY KEY,
                profile_name TEXT NOT NULL,
                name TEXT NOT NULL,
                cron_expression TEXT NOT NULL,
                prompt TEXT NOT NULL,
                enabled INTEGER NOT NULL,
                missed_run_policy TEXT NOT NULL,
                attached_skills_json TEXT NOT NULL,
                no_agent INTEGER NOT NULL DEFAULT 0,
                script_path TEXT NOT NULL DEFAULT '',
                monitor_url TEXT NOT NULL DEFAULT '',
                monitor_script TEXT NOT NULL DEFAULT '',
                last_monitor_hash TEXT NOT NULL DEFAULT '',
                deliver_to_inbox INTEGER NOT NULL DEFAULT 1,
                timezone TEXT NOT NULL DEFAULT '',
                last_run_at INTEGER,
                next_run_at INTEGER NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cron_runs (
                id TEXT PRIMARY KEY,
                job_id TEXT NOT NULL,
                job_name TEXT NOT NULL,
                session_id TEXT NOT NULL,
                status TEXT NOT NULL,
                summary TEXT NOT NULL,
                started_at INTEGER NOT NULL,
                finished_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        createAuxTables(db)
    }

    private fun createAuxTables(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS kanban_cards (
                id TEXT PRIMARY KEY,
                profile_name TEXT NOT NULL,
                board TEXT NOT NULL DEFAULT 'default',
                col_name TEXT NOT NULL DEFAULT 'todo',
                title TEXT NOT NULL,
                description TEXT NOT NULL DEFAULT '',
                priority TEXT NOT NULL DEFAULT 'medium',
                tags_json TEXT NOT NULL DEFAULT '[]',
                created_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS projects (
                id TEXT PRIMARY KEY,
                profile_name TEXT NOT NULL,
                name TEXT NOT NULL,
                goal TEXT NOT NULL,
                status TEXT NOT NULL DEFAULT 'active',
                notes TEXT NOT NULL DEFAULT '',
                updated_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS standing_rules (
                id TEXT PRIMARY KEY,
                profile_name TEXT NOT NULL,
                action_pattern TEXT NOT NULL,
                decision TEXT NOT NULL DEFAULT 'ASK',
                enabled INTEGER NOT NULL DEFAULT 1,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS automation_suggestions (
                id TEXT PRIMARY KEY,
                profile_name TEXT NOT NULL,
                blueprint_id TEXT NOT NULL,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                cron_expression TEXT NOT NULL,
                prompt TEXT NOT NULL,
                attached_skills_json TEXT NOT NULL DEFAULT '[]',
                monitor_url TEXT NOT NULL DEFAULT '',
                status TEXT NOT NULL DEFAULT 'PENDING',
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Every migration step is additive and idempotent so upgrading from any v1/v2 install keeps history.
        ensureColumn(db, "sessions", "source_tag", "source_tag TEXT NOT NULL DEFAULT 'chat'")
        ensureColumn(db, "sessions", "unread_inbox", "unread_inbox INTEGER NOT NULL DEFAULT 0")
        ensureColumn(db, "sessions", "user_turn_count", "user_turn_count INTEGER NOT NULL DEFAULT 0")
        ensureColumn(db, "sessions", "last_sent_skills_fingerprint", "last_sent_skills_fingerprint TEXT NOT NULL DEFAULT ''")
        ensureColumn(db, "messages", "api_content", "api_content TEXT")
        ensureColumn(db, "messages", "attachments_json", "attachments_json TEXT NOT NULL DEFAULT '[]'")
        ensureColumn(db, "cron_jobs", "no_agent", "no_agent INTEGER NOT NULL DEFAULT 0")
        ensureColumn(db, "cron_jobs", "script_path", "script_path TEXT NOT NULL DEFAULT ''")
        ensureColumn(db, "cron_jobs", "monitor_url", "monitor_url TEXT NOT NULL DEFAULT ''")
        ensureColumn(db, "cron_jobs", "monitor_script", "monitor_script TEXT NOT NULL DEFAULT ''")
        ensureColumn(db, "cron_jobs", "last_monitor_hash", "last_monitor_hash TEXT NOT NULL DEFAULT ''")
        ensureColumn(db, "cron_jobs", "deliver_to_inbox", "deliver_to_inbox INTEGER NOT NULL DEFAULT 1")
        ensureColumn(db, "cron_jobs", "timezone", "timezone TEXT NOT NULL DEFAULT ''")
        createAuxTables(db)
        runCatching {
            db.execSQL("CREATE VIRTUAL TABLE IF NOT EXISTS messages_fts USING fts4(message_id, session_id, profile_name, role, content)")
        }
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onUpgrade(db, oldVersion, newVersion)
    }

    private fun ensureColumn(db: SQLiteDatabase, table: String, column: String, ddl: String) {
        val present = runCatching {
            db.rawQuery("PRAGMA table_info($table)", null).use { c ->
                val nameIdx = c.getColumnIndexOrThrow("name")
                var found = false
                while (c.moveToNext()) {
                    if (c.getString(nameIdx).equals(column, ignoreCase = true)) {
                        found = true
                        break
                    }
                }
                found
            }
        }.getOrDefault(false)
        if (!present) runCatching { db.execSQL("ALTER TABLE $table ADD COLUMN $ddl") }
    }

    override fun createSession(session: SessionRecord) {
        val db = writableDatabase
        db.insertWithOnConflict("sessions", null, sessionValues(session), SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun getSession(sessionId: String): SessionRecord? {
        val db = readableDatabase
        db.rawQuery("SELECT * FROM sessions WHERE id = ? LIMIT 1", arrayOf(sessionId)).use { c ->
            return if (c.moveToFirst()) readSessionRow(c) else null
        }
    }

    override fun updateSession(session: SessionRecord) {
        val db = writableDatabase
        db.update("sessions", sessionValues(session), "id = ?", arrayOf(session.id))
    }

    override fun listSessions(profileName: String, limit: Int): List<SessionRecord> {
        val db = readableDatabase
        val out = mutableListOf<SessionRecord>()
        db.rawQuery(
            "SELECT * FROM sessions WHERE profile_name = ? ORDER BY updated_at DESC LIMIT ?",
            arrayOf(profileName, limit.toString())
        ).use { c ->
            while (c.moveToNext()) out += readSessionRow(c)
        }
        return out
    }

    override fun deleteSession(sessionId: String) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            if (ftsAvailable) {
                runCatching { db.delete("messages_fts", "session_id = ?", arrayOf(sessionId)) }
            }
            db.delete("sessions", "id = ?", arrayOf(sessionId))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun appendMessage(message: Message) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            val nextSeq = db.rawQuery(
                "SELECT COALESCE(MAX(seq), 0) + 1 FROM messages WHERE session_id = ?",
                arrayOf(message.sessionId)
            ).use { c -> if (c.moveToFirst()) c.getLong(0) else 1L }

            if (ftsAvailable) runCatching { db.delete("messages_fts", "message_id = ?", arrayOf(message.id)) }
            db.insertWithOnConflict("messages", null, messageValues(message, nextSeq), SQLiteDatabase.CONFLICT_REPLACE)
            insertFtsRow(db, message)
            db.execSQL(
                "UPDATE sessions SET updated_at = MAX(updated_at, ?) WHERE id = ?",
                arrayOf<Any>(message.createdAt, message.sessionId)
            )
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun replaceSessionMessages(sessionId: String, messages: List<Message>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("messages", "session_id = ?", arrayOf(sessionId))
            if (ftsAvailable) {
                runCatching { db.delete("messages_fts", "session_id = ?", arrayOf(sessionId)) }
            }
            messages.forEachIndexed { idx, m ->
                if (ftsAvailable) runCatching { db.delete("messages_fts", "message_id = ?", arrayOf(m.id)) }
                db.insertWithOnConflict("messages", null, messageValues(m, (idx + 1).toLong()), SQLiteDatabase.CONFLICT_REPLACE)
                insertFtsRow(db, m)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    override fun listMessages(sessionId: String): List<Message> {
        val db = readableDatabase
        val out = mutableListOf<Message>()
        db.rawQuery(
            "SELECT * FROM messages WHERE session_id = ? ORDER BY seq ASC",
            arrayOf(sessionId)
        ).use { c ->
            while (c.moveToNext()) out += readMessageRow(c)
        }
        return out
    }

    override fun searchMessages(profileName: String, query: String, limit: Int): List<SessionSearchHit> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val db = readableDatabase
        val out = mutableListOf<SessionSearchHit>()

        if (ftsAvailable) {
            val safeTokens = trimmed.split(Regex("\\s+"))
                .map { it.replace(Regex("[^a-zA-Z0-9_-]"), "") }
                .filter { it.isNotEmpty() }
            if (safeTokens.isNotEmpty()) {
                val ftsQuery = safeTokens.joinToString(" ") { "$it*" }
                val ok = runCatching {
                    db.rawQuery(
                        """
                        SELECT f.session_id, s.title, f.role, f.content, s.updated_at
                        FROM messages_fts f
                        JOIN sessions s ON s.id = f.session_id
                        WHERE messages_fts MATCH ? AND f.profile_name = ?
                        ORDER BY s.updated_at DESC
                        LIMIT ?
                        """.trimIndent(),
                        arrayOf(ftsQuery, profileName, limit.toString())
                    ).use { c ->
                        while (c.moveToNext()) {
                            out += SessionSearchHit(
                                sessionId = c.getString(0),
                                title = c.getString(1),
                                role = c.getString(2),
                                snippet = c.getString(3).take(260),
                                createdAt = c.getLong(4),
                            )
                        }
                    }
                }.isSuccess
                if (ok && out.isNotEmpty()) return out
            }
        }

        // Graceful LIKE fallback
        out.clear()
        val like = "%$trimmed%"
        db.rawQuery(
            """
            SELECT m.session_id, s.title, m.role, m.content, m.created_at
            FROM messages m
            JOIN sessions s ON s.id = m.session_id
            WHERE s.profile_name = ? AND m.content LIKE ?
            ORDER BY m.created_at DESC
            LIMIT ?
            """.trimIndent(),
            arrayOf(profileName, like, limit.toString())
        ).use { c ->
            while (c.moveToNext()) {
                out += SessionSearchHit(
                    sessionId = c.getString(0),
                    title = c.getString(1),
                    role = c.getString(2).lowercase(),
                    snippet = c.getString(3).take(260),
                    createdAt = c.getLong(4),
                )
            }
        }
        return out
    }

    override fun getTodos(sessionId: String): List<TodoItem> {
        val db = readableDatabase
        db.rawQuery("SELECT items_json FROM todos WHERE session_id = ? LIMIT 1", arrayOf(sessionId)).use { c ->
            if (!c.moveToFirst()) return emptyList()
            return runCatching { json.decodeFromString<List<TodoItem>>(c.getString(0)) }.getOrElse { emptyList() }
        }
    }

    override fun saveTodos(sessionId: String, items: List<TodoItem>) {
        val cv = ContentValues().apply {
            put("session_id", sessionId)
            put("items_json", json.encodeToString(items))
            put("updated_at", System.currentTimeMillis())
        }
        writableDatabase.insertWithOnConflict("todos", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun saveCheckpoint(record: CheckpointRecord) {
        val cv = ContentValues().apply {
            put("id", record.id)
            put("session_id", record.sessionId)
            put("relative_path", record.relativePath)
            put("existed_before", if (record.existedBefore) 1 else 0)
            put("backup_file_path", record.backupFilePath)
            put("tool_name", record.toolName)
            put("created_at", record.createdAt)
        }
        writableDatabase.insertWithOnConflict("checkpoints", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun listCheckpoints(sessionId: String?, limit: Int): List<CheckpointRecord> {
        val out = mutableListOf<CheckpointRecord>()
        val sql = if (sessionId == null) {
            "SELECT * FROM checkpoints ORDER BY created_at DESC LIMIT ?"
        } else {
            "SELECT * FROM checkpoints WHERE session_id = ? ORDER BY created_at DESC LIMIT ?"
        }
        val args = if (sessionId == null) arrayOf(limit.toString()) else arrayOf(sessionId, limit.toString())
        readableDatabase.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                out += CheckpointRecord(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    sessionId = c.getString(c.getColumnIndexOrThrow("session_id")),
                    relativePath = c.getString(c.getColumnIndexOrThrow("relative_path")),
                    existedBefore = c.getInt(c.getColumnIndexOrThrow("existed_before")) == 1,
                    backupFilePath = c.getString(c.getColumnIndexOrThrow("backup_file_path")),
                    toolName = c.getString(c.getColumnIndexOrThrow("tool_name")),
                    createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
                )
            }
        }
        return out
    }

    override fun getCheckpoint(id: String): CheckpointRecord? {
        readableDatabase.rawQuery("SELECT * FROM checkpoints WHERE id = ? LIMIT 1", arrayOf(id)).use { c ->
            if (!c.moveToFirst()) return null
            return CheckpointRecord(
                id = c.getString(c.getColumnIndexOrThrow("id")),
                sessionId = c.getString(c.getColumnIndexOrThrow("session_id")),
                relativePath = c.getString(c.getColumnIndexOrThrow("relative_path")),
                existedBefore = c.getInt(c.getColumnIndexOrThrow("existed_before")) == 1,
                backupFilePath = c.getString(c.getColumnIndexOrThrow("backup_file_path")),
                toolName = c.getString(c.getColumnIndexOrThrow("tool_name")),
                createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
            )
        }
    }

    override fun deleteCheckpoint(id: String) {
        writableDatabase.delete("checkpoints", "id = ?", arrayOf(id))
    }

    override fun listKanbanCards(profileName: String, board: String): List<KanbanCard> {
        val out = mutableListOf<KanbanCard>()
        val sql = if (board.isBlank()) {
            "SELECT * FROM kanban_cards WHERE profile_name = ? ORDER BY created_at ASC"
        } else {
            "SELECT * FROM kanban_cards WHERE profile_name = ? AND board = ? ORDER BY created_at ASC"
        }
        val args = if (board.isBlank()) arrayOf(profileName) else arrayOf(profileName, board)
        readableDatabase.rawQuery(sql, args).use { c ->
            while (c.moveToNext()) {
                val tags = runCatching {
                    json.decodeFromString<List<String>>(c.getString(c.getColumnIndexOrThrow("tags_json")) ?: "[]")
                }.getOrDefault(emptyList())
                out += KanbanCard(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    profileName = c.getString(c.getColumnIndexOrThrow("profile_name")),
                    board = c.getString(c.getColumnIndexOrThrow("board")),
                    column = c.getString(c.getColumnIndexOrThrow("col_name")),
                    title = c.getString(c.getColumnIndexOrThrow("title")),
                    description = c.getString(c.getColumnIndexOrThrow("description")),
                    priority = c.getString(c.getColumnIndexOrThrow("priority")),
                    tags = tags,
                    createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
                    updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
                )
            }
        }
        return out
    }

    override fun upsertKanbanCard(card: KanbanCard) {
        val cv = ContentValues().apply {
            put("id", card.id)
            put("profile_name", card.profileName)
            put("board", card.board)
            put("col_name", card.column)
            put("title", card.title)
            put("description", card.description)
            put("priority", card.priority)
            put("tags_json", json.encodeToString(card.tags))
            put("created_at", card.createdAt)
            put("updated_at", card.updatedAt)
        }
        writableDatabase.insertWithOnConflict("kanban_cards", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun deleteKanbanCard(id: String): Boolean =
        writableDatabase.delete("kanban_cards", "id = ?", arrayOf(id)) > 0

    override fun listProjects(profileName: String): List<ProjectRecord> {
        val out = mutableListOf<ProjectRecord>()
        readableDatabase.rawQuery(
            "SELECT * FROM projects WHERE profile_name = ? ORDER BY updated_at DESC",
            arrayOf(profileName)
        ).use { c ->
            while (c.moveToNext()) {
                out += ProjectRecord(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    profileName = c.getString(c.getColumnIndexOrThrow("profile_name")),
                    name = c.getString(c.getColumnIndexOrThrow("name")),
                    goal = c.getString(c.getColumnIndexOrThrow("goal")),
                    status = c.getString(c.getColumnIndexOrThrow("status")),
                    notes = c.getString(c.getColumnIndexOrThrow("notes")),
                    updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
                )
            }
        }
        return out
    }

    override fun upsertProject(project: ProjectRecord) {
        val cv = ContentValues().apply {
            put("id", project.id)
            put("profile_name", project.profileName)
            put("name", project.name)
            put("goal", project.goal)
            put("status", project.status)
            put("notes", project.notes)
            put("updated_at", project.updatedAt)
        }
        writableDatabase.insertWithOnConflict("projects", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun deleteProject(id: String): Boolean =
        writableDatabase.delete("projects", "id = ?", arrayOf(id)) > 0

    override fun listStandingRules(profileName: String): List<StandingRule> {
        val out = mutableListOf<StandingRule>()
        readableDatabase.rawQuery(
            "SELECT * FROM standing_rules WHERE profile_name = ? ORDER BY created_at ASC",
            arrayOf(profileName)
        ).use { c ->
            while (c.moveToNext()) {
                out += StandingRule(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    profileName = c.getString(c.getColumnIndexOrThrow("profile_name")),
                    actionPattern = c.getString(c.getColumnIndexOrThrow("action_pattern")),
                    decision = c.getString(c.getColumnIndexOrThrow("decision")),
                    enabled = c.getInt(c.getColumnIndexOrThrow("enabled")) == 1,
                    createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
                )
            }
        }
        return out
    }

    override fun upsertStandingRule(rule: StandingRule) {
        val cv = ContentValues().apply {
            put("id", rule.id)
            put("profile_name", rule.profileName)
            put("action_pattern", rule.actionPattern)
            put("decision", rule.decision.uppercase())
            put("enabled", if (rule.enabled) 1 else 0)
            put("created_at", rule.createdAt)
        }
        writableDatabase.insertWithOnConflict("standing_rules", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun deleteStandingRule(id: String): Boolean =
        writableDatabase.delete("standing_rules", "id = ?", arrayOf(id)) > 0

    override fun listAutomationSuggestions(profileName: String): List<AutomationSuggestion> {
        val out = mutableListOf<AutomationSuggestion>()
        readableDatabase.rawQuery(
            "SELECT * FROM automation_suggestions WHERE profile_name = ? ORDER BY created_at DESC",
            arrayOf(profileName)
        ).use { c ->
            while (c.moveToNext()) {
                val skills = runCatching {
                    json.decodeFromString<List<String>>(c.getString(c.getColumnIndexOrThrow("attached_skills_json")) ?: "[]")
                }.getOrDefault(emptyList())
                out += AutomationSuggestion(
                    id = c.getString(c.getColumnIndexOrThrow("id")),
                    profileName = c.getString(c.getColumnIndexOrThrow("profile_name")),
                    blueprintId = c.getString(c.getColumnIndexOrThrow("blueprint_id")),
                    title = c.getString(c.getColumnIndexOrThrow("title")),
                    description = c.getString(c.getColumnIndexOrThrow("description")),
                    cronExpression = c.getString(c.getColumnIndexOrThrow("cron_expression")),
                    prompt = c.getString(c.getColumnIndexOrThrow("prompt")),
                    attachedSkills = skills,
                    monitorUrl = c.getString(c.getColumnIndexOrThrow("monitor_url")) ?: "",
                    status = c.getString(c.getColumnIndexOrThrow("status")) ?: "PENDING",
                    createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
                )
            }
        }
        return out
    }

    override fun upsertAutomationSuggestion(suggestion: AutomationSuggestion) {
        val cv = ContentValues().apply {
            put("id", suggestion.id)
            put("profile_name", suggestion.profileName)
            put("blueprint_id", suggestion.blueprintId)
            put("title", suggestion.title)
            put("description", suggestion.description)
            put("cron_expression", suggestion.cronExpression)
            put("prompt", suggestion.prompt)
            put("attached_skills_json", json.encodeToString(suggestion.attachedSkills))
            put("monitor_url", suggestion.monitorUrl)
            put("status", suggestion.status)
            put("created_at", suggestion.createdAt)
        }
        writableDatabase.insertWithOnConflict("automation_suggestions", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun updateAutomationSuggestionStatus(id: String, status: String) {
        val cv = ContentValues().apply { put("status", status) }
        writableDatabase.update("automation_suggestions", cv, "id = ?", arrayOf(id))
    }

    override fun countStats(profileName: String): StoreStats {
        val db = readableDatabase
        val sessCount = db.rawQuery("SELECT COUNT(*) FROM sessions WHERE profile_name = ?", arrayOf(profileName))
            .use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val msgCount = db.rawQuery(
            "SELECT COUNT(*) FROM messages m JOIN sessions s ON s.id = m.session_id WHERE s.profile_name = ?",
            arrayOf(profileName)
        ).use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val cronCount = db.rawQuery("SELECT COUNT(*) FROM cron_jobs WHERE profile_name = ?", arrayOf(profileName))
            .use { if (it.moveToFirst()) it.getInt(0) else 0 }
        val cpCount = db.rawQuery("SELECT COUNT(*) FROM checkpoints", null)
            .use { if (it.moveToFirst()) it.getInt(0) else 0 }
        return StoreStats(sessCount, msgCount, cronCount, cpCount)
    }

    override fun listAlwaysAllowed(): List<ApprovalRule> {
        val out = mutableListOf<ApprovalRule>()
        readableDatabase.rawQuery("SELECT * FROM approvals ORDER BY created_at DESC", null).use { c ->
            while (c.moveToNext()) {
                out += ApprovalRule(
                    key = c.getString(0),
                    toolName = c.getString(1),
                    patternSummary = c.getString(2),
                    createdAt = c.getLong(3),
                )
            }
        }
        return out
    }

    override fun isAlwaysAllowed(key: String): Boolean =
        readableDatabase.rawQuery("SELECT 1 FROM approvals WHERE rule_key = ? LIMIT 1", arrayOf(key))
            .use { it.moveToFirst() }

    override fun saveAlwaysAllowed(rule: ApprovalRule) {
        val cv = ContentValues().apply {
            put("rule_key", rule.key)
            put("tool_name", rule.toolName)
            put("pattern_summary", rule.patternSummary)
            put("created_at", rule.createdAt)
        }
        writableDatabase.insertWithOnConflict("approvals", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun removeAlwaysAllowed(key: String) {
        writableDatabase.delete("approvals", "rule_key = ?", arrayOf(key))
    }

    override fun upsertJob(job: CronJob) {
        val cv = ContentValues().apply {
            put("id", job.id)
            put("profile_name", job.profileName)
            put("name", job.name)
            put("cron_expression", job.cronExpression)
            put("prompt", job.prompt)
            put("enabled", if (job.enabled) 1 else 0)
            put("missed_run_policy", job.missedRunPolicy)
            put("attached_skills_json", json.encodeToString(job.attachedSkills))
            put("no_agent", if (job.noAgent) 1 else 0)
            put("script_path", job.scriptPath)
            put("monitor_url", job.monitorUrl)
            put("monitor_script", job.monitorScript)
            put("last_monitor_hash", job.lastMonitorHash)
            put("deliver_to_inbox", if (job.deliverToInbox) 1 else 0)
            put("timezone", job.timezone)
            if (job.lastRunAt != null) put("last_run_at", job.lastRunAt) else putNull("last_run_at")
            put("next_run_at", job.nextRunAt)
            put("created_at", job.createdAt)
        }
        writableDatabase.insertWithOnConflict("cron_jobs", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun getJob(jobId: String): CronJob? {
        readableDatabase.rawQuery("SELECT * FROM cron_jobs WHERE id = ? LIMIT 1", arrayOf(jobId)).use { c ->
            return if (c.moveToFirst()) readCronJobRow(c) else null
        }
    }

    override fun listJobs(profileName: String): List<CronJob> {
        val out = mutableListOf<CronJob>()
        readableDatabase.rawQuery(
            "SELECT * FROM cron_jobs WHERE profile_name = ? ORDER BY created_at ASC",
            arrayOf(profileName)
        ).use { c ->
            while (c.moveToNext()) out += readCronJobRow(c)
        }
        return out
    }

    override fun deleteJob(jobId: String) {
        writableDatabase.delete("cron_jobs", "id = ?", arrayOf(jobId))
    }

    override fun recordRun(run: CronRunRecord) {
        val cv = ContentValues().apply {
            put("id", run.id)
            put("job_id", run.jobId)
            put("job_name", run.jobName)
            put("session_id", run.sessionId)
            put("status", run.status)
            put("summary", run.summary)
            put("started_at", run.startedAt)
            put("finished_at", run.finishedAt)
        }
        writableDatabase.insertWithOnConflict("cron_runs", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    override fun listRuns(profileName: String, limit: Int): List<CronRunRecord> {
        val out = mutableListOf<CronRunRecord>()
        readableDatabase.rawQuery(
            """
            SELECT r.* FROM cron_runs r
            JOIN cron_jobs j ON j.id = r.job_id
            WHERE j.profile_name = ?
            ORDER BY r.started_at DESC
            LIMIT ?
            """.trimIndent(),
            arrayOf(profileName, limit.toString())
        ).use { c ->
            while (c.moveToNext()) {
                out += CronRunRecord(
                    id = c.getString(0),
                    jobId = c.getString(1),
                    jobName = c.getString(2),
                    sessionId = c.getString(3),
                    status = c.getString(4),
                    summary = c.getString(5),
                    startedAt = c.getLong(6),
                    finishedAt = c.getLong(7),
                )
            }
        }
        return out
    }

    private fun insertFtsRow(db: SQLiteDatabase, msg: Message) {
        if (!ftsAvailable || msg.role == MessageRole.SYSTEM || msg.content.isBlank()) return
        runCatching {
            val cv = ContentValues().apply {
                put("message_id", msg.id)
                put("session_id", msg.sessionId)
                put("profile_name", scope.profileName)
                put("role", msg.role.name.lowercase())
                put("content", msg.content)
            }
            db.insert("messages_fts", null, cv)
        }
    }

    private fun sessionValues(s: SessionRecord): ContentValues = ContentValues().apply {
        put("id", s.id)
        put("profile_name", s.profileName)
        put("title", s.title)
        put("model", s.model)
        put("provider_id", s.providerId)
        put("system_prompt_snapshot", s.systemPromptSnapshot)
        put("system_prompt_hash", s.systemPromptHash)
        put("skills_fingerprint", s.skillsFingerprint)
        put("last_sent_skills_fingerprint", s.lastSentSkillsFingerprint)
        put("tool_schema_hash", s.toolSchemaHash)
        put("parent_session_id", s.parentSessionId)
        put("source_tag", s.sourceTag)
        put("unread_inbox", if (s.unreadInbox) 1 else 0)
        put("user_turn_count", s.userTurnCount)
        put("compaction_count", s.compactionCount)
        put("total_input_tokens", s.totalInputTokens)
        put("total_output_tokens", s.totalOutputTokens)
        put("cache_read_tokens", s.cacheReadTokens)
        put("cache_write_tokens", s.cacheWriteTokens)
        put("created_at", s.createdAt)
        put("updated_at", s.updatedAt)
    }

    private fun readSessionRow(c: android.database.Cursor): SessionRecord = SessionRecord(
        id = c.getString(c.getColumnIndexOrThrow("id")),
        profileName = c.getString(c.getColumnIndexOrThrow("profile_name")),
        title = c.getString(c.getColumnIndexOrThrow("title")),
        model = c.getString(c.getColumnIndexOrThrow("model")),
        providerId = c.getString(c.getColumnIndexOrThrow("provider_id")),
        systemPromptSnapshot = c.getString(c.getColumnIndexOrThrow("system_prompt_snapshot")),
        systemPromptHash = c.getString(c.getColumnIndexOrThrow("system_prompt_hash")),
        skillsFingerprint = c.getString(c.getColumnIndexOrThrow("skills_fingerprint")),
        lastSentSkillsFingerprint = runCatching {
            c.getString(c.getColumnIndexOrThrow("last_sent_skills_fingerprint")) ?: ""
        }.getOrDefault(""),
        toolSchemaHash = c.getString(c.getColumnIndexOrThrow("tool_schema_hash")),
        parentSessionId = c.getString(c.getColumnIndexOrThrow("parent_session_id")),
        sourceTag = c.getString(c.getColumnIndexOrThrow("source_tag")) ?: "chat",
        unreadInbox = c.getInt(c.getColumnIndexOrThrow("unread_inbox")) == 1,
        userTurnCount = c.getInt(c.getColumnIndexOrThrow("user_turn_count")),
        compactionCount = c.getInt(c.getColumnIndexOrThrow("compaction_count")),
        totalInputTokens = c.getInt(c.getColumnIndexOrThrow("total_input_tokens")),
        totalOutputTokens = c.getInt(c.getColumnIndexOrThrow("total_output_tokens")),
        cacheReadTokens = c.getInt(c.getColumnIndexOrThrow("cache_read_tokens")),
        cacheWriteTokens = c.getInt(c.getColumnIndexOrThrow("cache_write_tokens")),
        createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
        updatedAt = c.getLong(c.getColumnIndexOrThrow("updated_at")),
    )

    private fun messageValues(m: Message, seq: Long): ContentValues = ContentValues().apply {
        put("id", m.id)
        put("session_id", m.sessionId)
        put("seq", seq)
        put("role", m.role.name)
        put("content", m.content)
        put("api_content", m.apiContent)
        put("attachments_json", json.encodeToString(m.attachments))
        put("reasoning", m.reasoning)
        put("reasoning_signature", m.reasoningSignature)
        put("tool_calls_json", json.encodeToString(m.toolCalls))
        put("tool_call_id", m.toolCallId)
        put("tool_name", m.toolName)
        put("token_estimate", m.tokenEstimate)
        put("is_compaction_summary", if (m.isCompactionSummary) 1 else 0)
        put("created_at", m.createdAt)
    }

    private fun readMessageRow(c: android.database.Cursor): Message {
        val tcRaw = c.getString(c.getColumnIndexOrThrow("tool_calls_json"))
        val tcs = runCatching { json.decodeFromString<List<ToolCall>>(tcRaw) }.getOrElse { emptyList() }
        return Message(
            id = c.getString(c.getColumnIndexOrThrow("id")),
            sessionId = c.getString(c.getColumnIndexOrThrow("session_id")),
            role = MessageRole.valueOf(c.getString(c.getColumnIndexOrThrow("role"))),
            content = c.getString(c.getColumnIndexOrThrow("content")),
            apiContent = c.getString(c.getColumnIndexOrThrow("api_content")),
            attachments = runCatching {
                json.decodeFromString<List<com.hermes.android.core.model.MediaAttachment>>(
                    c.getString(c.getColumnIndexOrThrow("attachments_json")) ?: "[]"
                )
            }.getOrElse { emptyList() },
            reasoning = c.getString(c.getColumnIndexOrThrow("reasoning")),
            reasoningSignature = c.getString(c.getColumnIndexOrThrow("reasoning_signature")),
            toolCalls = tcs,
            toolCallId = c.getString(c.getColumnIndexOrThrow("tool_call_id")),
            toolName = c.getString(c.getColumnIndexOrThrow("tool_name")),
            tokenEstimate = c.getInt(c.getColumnIndexOrThrow("token_estimate")),
            isCompactionSummary = c.getInt(c.getColumnIndexOrThrow("is_compaction_summary")) == 1,
            createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
        )
    }

    private fun readCronJobRow(c: android.database.Cursor): CronJob {
        val skillsRaw = c.getString(c.getColumnIndexOrThrow("attached_skills_json"))
        val skills = runCatching { json.decodeFromString<List<String>>(skillsRaw) }.getOrElse { emptyList() }
        val lastIdx = c.getColumnIndexOrThrow("last_run_at")
        return CronJob(
            id = c.getString(c.getColumnIndexOrThrow("id")),
            profileName = c.getString(c.getColumnIndexOrThrow("profile_name")),
            name = c.getString(c.getColumnIndexOrThrow("name")),
            cronExpression = c.getString(c.getColumnIndexOrThrow("cron_expression")),
            prompt = c.getString(c.getColumnIndexOrThrow("prompt")),
            enabled = c.getInt(c.getColumnIndexOrThrow("enabled")) == 1,
            missedRunPolicy = c.getString(c.getColumnIndexOrThrow("missed_run_policy")),
            attachedSkills = skills,
            noAgent = c.getInt(c.getColumnIndexOrThrow("no_agent")) == 1,
            scriptPath = c.getString(c.getColumnIndexOrThrow("script_path")) ?: "",
            monitorUrl = c.getString(c.getColumnIndexOrThrow("monitor_url")) ?: "",
            monitorScript = c.getString(c.getColumnIndexOrThrow("monitor_script")) ?: "",
            lastMonitorHash = c.getString(c.getColumnIndexOrThrow("last_monitor_hash")) ?: "",
            deliverToInbox = c.getInt(c.getColumnIndexOrThrow("deliver_to_inbox")) == 1,
            timezone = c.getString(c.getColumnIndexOrThrow("timezone")) ?: "",
            lastRunAt = if (c.isNull(lastIdx)) null else c.getLong(lastIdx),
            nextRunAt = c.getLong(c.getColumnIndexOrThrow("next_run_at")),
            createdAt = c.getLong(c.getColumnIndexOrThrow("created_at")),
        )
    }
}
