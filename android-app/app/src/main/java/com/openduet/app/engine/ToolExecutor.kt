package com.openduet.app.engine

import org.json.JSONArray
import org.json.JSONObject

/**
 * Defines OpenDuet's server-executed tools (`start_task`, `make_page`, `suggest_replies`,
 * `morning_brief`, `offer_task`, `remember_fact`, `recall_memory`, `create_routine`,
 * plus dynamic connector tools) and handles headless execution of computer/browser tools
 * when running in background tasks or scheduled routines.
 */
class ToolExecutor(
    private val db: OpenDuetDatabase,
    private val browserAgent: BrowserAgent,
    private val sandboxExecutor: SandboxExecutor,
    private val connectorManager: ConnectorManager,
    private val approvalEngine: ApprovalEngine,
) {
    /** Called by AgentEngine when `start_task` spawns an asynchronous background worker. */
    var onLaunchBackgroundTask: ((JSONObject) -> Unit)? = null

    fun buildToolSchemas(clientProvidedTools: JSONArray?): Pair<JSONArray, Set<String>> {
        val merged = JSONArray()
        val clientToolNames = HashSet<String>()

        if (clientProvidedTools != null) {
            for (i in 0 until clientProvidedTools.length()) {
                val t = clientProvidedTools.optJSONObject(i) ?: continue
                val name = t.optString("name").ifBlank {
                    t.optJSONObject("function")?.optString("name").orEmpty()
                }
                if (name.isBlank()) continue
                clientToolNames.add(name)
                val desc = t.optString("description").ifBlank {
                    t.optJSONObject("function")?.optString("description").orEmpty()
                }
                val params = t.optJSONObject("parameters")
                    ?: t.optJSONObject("function")?.optJSONObject("parameters")
                    ?: JSONObject().put("type", "object").put("properties", JSONObject())
                merged.put(functionSchema(name, desc, params))
            }
        } else {
            // Headless background run: supply native computer/browser schemas directly
            addHeadlessComputerSchemas(merged)
        }

        // Core OpenDuet Assistant Server Tools
        addIfMissing(merged, clientToolNames, functionSchema(
            "start_task",
            "Start an autonomous background task that runs in parallel while chat stays free. Use for longer research, multi-page browsing, or background automation.",
            JSONObject().put("type", "object")
                .put("properties", JSONObject()
                    .put("title", JSONObject().put("type", "string").put("description", "Short 3-6 word task title"))
                    .put("instruction", JSONObject().put("type", "string").put("description", "Detailed instructions for the parallel worker")))
                .put("required", JSONArray().put("title").put("instruction")),
        ))

        addIfMissing(merged, clientToolNames, functionSchema(
            "make_page",
            "Create a rich structured Make document or slide deck card saved in the user's Make gallery.",
            JSONObject().put("type", "object")
                .put("properties", JSONObject()
                    .put("kind", JSONObject().put("type", "string").put("enum", JSONArray().put("page").put("deck")))
                    .put("theme", JSONObject().put("type", "string").put("enum", JSONArray().put("editorial").put("minimal").put("midnight").put("warm")))
                    .put("title", JSONObject().put("type", "string"))
                    .put("summary", JSONObject().put("type", "string"))
                    .put("blocks", JSONObject().put("type", "array").put("description", "Array of content blocks: {type:'heading'|'text'|'bullets'|'metrics'|'bars'|'table'|'checklist'|'timeline'|'decision'|'comparison', ...}").put("items", JSONObject().put("type", "object")))
                    .put("slides", JSONObject().put("type", "array").put("description", "Slides if kind=='deck': [{title, blocks}]").put("items", JSONObject().put("type", "object"))))
                .put("required", JSONArray().put("title")),
        ))

        addIfMissing(merged, clientToolNames, functionSchema(
            "suggest_replies",
            "Offer 2 or 3 short suggested quick-reply chips under your answer.",
            JSONObject().put("type", "object")
                .put("properties", JSONObject().put("replies", JSONArrayOrStringArraySchema()))
                .put("required", JSONArray().put("replies")),
        ))

        addIfMissing(merged, clientToolNames, functionSchema(
            "remember_fact",
            "Save a durable preference or personal fact about the user to on-device memory.",
            JSONObject().put("type", "object")
                .put("properties", JSONObject().put("fact", JSONObject().put("type", "string")))
                .put("required", JSONArray().put("fact")),
        ))

        addIfMissing(merged, clientToolNames, functionSchema(
            "recall_memory",
            "Read saved facts and context from on-device memory.",
            JSONObject().put("type", "object").put("properties", JSONObject()),
        ))

        addIfMissing(merged, clientToolNames, functionSchema(
            "create_routine",
            "Create a recurring scheduled routine on this device.",
            JSONObject().put("type", "object")
                .put("properties", JSONObject()
                    .put("schedule", JSONObject().put("type", "string").put("description", "Human readable schedule e.g. Daily at 9:00 AM"))
                    .put("cron", JSONObject().put("type", "string").put("description", "5-field cron expression e.g. 0 9 * * *"))
                    .put("instruction", JSONObject().put("type", "string")))
                .put("required", JSONArray().put("schedule").put("instruction")),
        ))

        addIfMissing(merged, clientToolNames, functionSchema(
            "offer_task",
            "Offer a suggested task card the user can tap Start or Hide on.",
            JSONObject().put("type", "object")
                .put("properties", JSONObject()
                    .put("title", JSONObject().put("type", "string"))
                    .put("detail", JSONObject().put("type", "string"))
                    .put("source", JSONObject().put("type", "string")))
                .put("required", JSONArray().put("title").put("detail")),
        ))

        // WebBridge-enhanced Browser Automation Server Tools (available in interactive + headless runs)
        addIfMissing(merged, clientToolNames, functionSchema(
            "computer_click_at",
            "Click at viewport CSS coordinates (x, y) using trusted mouse/touch simulation. Use as fallback for canvas controls or custom dropdowns.",
            JSONObject().put("type", "object")
                .put("properties", JSONObject()
                    .put("x", JSONObject().put("type", "number"))
                    .put("y", JSONObject().put("type", "number"))
                    .put("button", JSONObject().put("type", "string").put("enum", JSONArray().put("left").put("middle").put("right")))
                    .put("clickCount", JSONObject().put("type", "integer")))
                .put("required", JSONArray().put("x").put("y")),
        ))

        addIfMissing(merged, clientToolNames, functionSchema(
            "computer_hover",
            "Hover the mouse over a ref or CSS selector to reveal dropdown menus or tooltips.",
            JSONObject().put("type", "object")
                .put("properties", JSONObject()
                    .put("ref", JSONObject().put("type", "string"))
                    .put("selector", JSONObject().put("type", "string"))),
        ))

        addIfMissing(merged, clientToolNames, functionSchema(
            "computer_select_option",
            "Select option(s) inside a <select> dropdown by values, labels, or zero-based indices.",
            JSONObject().put("type", "object")
                .put("properties", JSONObject()
                    .put("ref", JSONObject().put("type", "string"))
                    .put("selector", JSONObject().put("type", "string"))
                    .put("values", JSONArrayOrStringArraySchema())
                    .put("labels", JSONArrayOrStringArraySchema())
                    .put("indices", JSONObject().put("type", "array").put("items", JSONObject().put("type", "integer")))),
        ))

        addIfMissing(merged, clientToolNames, functionSchema(
            "computer_upload_file",
            "Upload one or more workspace files into a page <input type=\"file\"> (supports Shadow DOM & chooser interception).",
            JSONObject().put("type", "object")
                .put("properties", JSONObject()
                    .put("paths", JSONArrayOrStringArraySchema().put("description", "Relative paths inside your workspace"))
                    .put("ref", JSONObject().put("type", "string"))
                    .put("selector", JSONObject().put("type", "string")))
                .put("required", JSONArray().put("paths")),
        ))

        addIfMissing(merged, clientToolNames, functionSchema(
            "computer_tabs",
            "Manage multiple browser tabs: list tabs, open a new tab, switch active tab, or close a tab.",
            JSONObject().put("type", "object")
                .put("properties", JSONObject()
                    .put("action", JSONObject().put("type", "string").put("enum", JSONArray().put("list").put("open").put("switch").put("close")))
                    .put("tabId", JSONObject().put("type", "string"))
                    .put("url", JSONObject().put("type", "string")))
                .put("required", JSONArray().put("action")),
        ))

        // Dynamically attached MCP / GitHub / Notion / REST Connector Tools
        val dynamic = connectorManager.getDynamicToolDefinitions()
        for (i in 0 until dynamic.length()) {
            merged.put(dynamic.getJSONObject(i))
        }

        return merged to clientToolNames
    }

    suspend fun executeServerTool(
        name: String,
        args: JSONObject,
        channelId: String?,
        headlessMode: Boolean,
    ): String {
        connectorManager.executeDynamicTool(name, args)?.let { return it }

        if (name in setOf(
                "computer_click_at",
                "computer_hover",
                "computer_select_option",
                "computer_upload_file",
                "computer_file_chooser_intercept",
                "computer_tabs",
            ) || (headlessMode && name.startsWith("computer_"))
        ) {
            return approvalEngine.executeComputerTool(name, args).toString()
        }

        return when (name) {
            "start_task" -> {
                val title = args.optString("title").ifBlank { "Background task" }
                val instruction = args.optString("instruction").ifBlank { title }
                val task = db.createTask(title = title, instruction = instruction)
                onLaunchBackgroundTask?.invoke(task)
                JSONObject().apply {
                    put("taskId", task.optString("id"))
                    put("thumbnail", JSONObject.NULL)
                    put("channelId", task.optString("channelId"))
                    put("title", task.optString("title"))
                }.toString()
            }

            "make_page" -> {
                val rawKind = args.optString("kind").ifBlank { if (args.has("slides")) "deck" else "page" }
                val kind = if (rawKind == "deck") "deck" else "page"
                val theme = args.optString("theme").takeIf { it in setOf("editorial", "minimal", "midnight", "warm") } ?: "editorial"
                val title = args.optString("title").ifBlank { "Untitled Page" }
                val summary = args.optString("summary").takeIf { it.isNotBlank() }
                val content = JSONObject()
                if (kind == "deck") {
                    content.put("slides", normalizeSlides(args.optJSONArray("slides"), title, args.optJSONArray("blocks")))
                    content.put("layoutVersion", 2)
                } else {
                    content.put("blocks", normalizeBlocks(args.optJSONArray("blocks"), title, summary))
                }
                val saved = db.savePage(
                    kind = kind,
                    theme = theme,
                    title = title,
                    summary = summary,
                    content = content,
                )
                // Return PageSummary shape matching `pageSummarySchema` in pages/queries.ts
                JSONObject().apply {
                    put("id", saved.optString("id"))
                    put("kind", saved.optString("kind"))
                    put("botId", saved.optString("botId"))
                    put("thumbnail", JSONObject.NULL)
                    put("theme", saved.optString("theme"))
                    put("title", saved.optString("title"))
                    put("summary", saved.opt("summary") ?: JSONObject.NULL)
                    put("updatedAt", saved.optString("updatedAt"))
                    put("slideCount", saved.optInt("slideCount", 0))
                    put("preview", saved.optJSONObject("preview"))
                }.toString()
            }

            "suggest_replies" -> {
                val arr = args.optJSONArray("replies") ?: JSONArray()
                val cleaned = JSONArray()
                for (i in 0 until minOf(3, arr.length())) {
                    val s = arr.optString(i).trim()
                    if (s.isNotEmpty()) cleaned.put(s)
                }
                JSONObject().put("shown", true).put("replies", cleaned).toString()
            }

            "remember_fact" -> {
                val fact = args.optString("fact").trim()
                if (fact.isBlank()) return JSONObject().put("ok", false).toString()
                val rec = db.upsertMemory(fact, source = "assistant")
                JSONObject().put("ok", true).put("memory", rec).toString()
            }

            "recall_memory" -> {
                JSONObject().put("ok", true).put("memories", db.listMemories()).toString()
            }

            "create_routine" -> {
                val schedule = args.optString("schedule").ifBlank { "Daily at 9:00 AM" }
                val cron = args.optString("cron").ifBlank { "0 9 * * *" }
                val instruction = args.optString("instruction").ifBlank { schedule }
                val r = db.createRoutine(schedule, cron, instruction, channelId ?: OpenDuetDatabase.MAIN_CHANNEL_ID)
                JSONObject().put("ok", true).put("routine", r).toString()
            }

            "offer_task" -> {
                val sug = db.upsertSuggestion(
                    title = args.optString("title").ifBlank { "Suggested task" },
                    detail = args.optString("detail"),
                    sourceApp = args.optString("source").takeIf { it.isNotBlank() },
                    fromChannelId = channelId,
                )
                JSONObject().apply {
                    put("id", sug.optString("id"))
                    put("title", sug.optString("title"))
                    put("detail", sug.optString("detail"))
                    put("source", sug.opt("sourceApp") ?: JSONObject.NULL)
                    put("status", "open")
                }.toString()
            }

            "morning_brief" -> {
                val mems = db.listMemories()
                val tasks = db.listTasks()
                JSONObject().apply {
                    put("at", OpenDuetDatabase.nowIso())
                    put("name", JSONObject.NULL)
                    put("needsYou", JSONArray())
                    put("canWait", JSONArray())
                    put("calendar", JSONArray())
                    put("couldNotCheck", JSONArray())
                    put("activeTasksCount", tasks.length())
                    put("memoriesCount", mems.length())
                }.toString()
            }

            else -> JSONObject().put("error", "Unknown tool: $name").toString()
        }
    }

    private fun normalizeBlocks(raw: JSONArray?, title: String, summary: String?): JSONArray {
        val out = JSONArray()
        if (raw != null) {
            for (i in 0 until raw.length()) {
                val b = raw.optJSONObject(i) ?: continue
                val type = b.optString("type")
                if (type in setOf("heading", "text", "bullets", "metrics", "bars", "list", "timeline", "checklist", "table", "decision", "comparison")) {
                    out.put(b)
                }
            }
        }
        if (out.length() == 0) {
            out.put(JSONObject().put("type", "heading").put("text", title))
            if (!summary.isNullOrBlank()) {
                out.put(JSONObject().put("type", "text").put("text", summary))
            }
        }
        return out
    }

    private fun normalizeSlides(rawSlides: JSONArray?, title: String, fallbackBlocks: JSONArray?): JSONArray {
        val out = JSONArray()
        if (rawSlides != null && rawSlides.length() > 0) {
            for (i in 0 until rawSlides.length()) {
                val s = rawSlides.optJSONObject(i) ?: continue
                val sTitle = s.optString("title").ifBlank { title }
                val sBlocks = normalizeBlocks(s.optJSONArray("blocks"), sTitle, null)
                out.put(JSONObject().put("title", sTitle).put("blocks", sBlocks))
            }
        } else {
            out.put(JSONObject().put("title", title).put("blocks", normalizeBlocks(fallbackBlocks, title, null)))
        }
        return out
    }

    private fun addHeadlessComputerSchemas(out: JSONArray) {
        val list = listOf(
            Triple("computer_navigate", "Open a website URL in the browser.", JSONObject().put("type", "object").put("properties", JSONObject().put("url", JSONObject().put("type", "string"))).put("required", JSONArray().put("url"))),
            Triple("computer_snapshot", "Inspect interactive DOM elements with refs and excerpt.", JSONObject().put("type", "object").put("properties", JSONObject())),
            Triple("computer_read", "Read full text and links from the open browser page.", JSONObject().put("type", "object").put("properties", JSONObject())),
            Triple("computer_click", "Click a DOM element by ref from snapshot.", JSONObject().put("type", "object").put("properties", JSONObject().put("ref", JSONObject().put("type", "string")).put("snapshotId", JSONObject().put("type", "integer"))).put("required", JSONArray().put("ref"))),
            Triple("computer_type", "Type text into an input ref.", JSONObject().put("type", "object").put("properties", JSONObject().put("text", JSONObject().put("type", "string")).put("ref", JSONObject().put("type", "string"))).put("required", JSONArray().put("text"))),
            Triple("computer_key", "Press a keyboard key such as Enter or BrowserBack.", JSONObject().put("type", "object").put("properties", JSONObject().put("key", JSONObject().put("type", "string"))).put("required", JSONArray().put("key"))),
            Triple("computer_scroll", "Scroll page vertically.", JSONObject().put("type", "object").put("properties", JSONObject().put("deltaY", JSONObject().put("type", "integer")))),
            Triple("computer_list_files", "List workspace files.", JSONObject().put("type", "object").put("properties", JSONObject().put("path", JSONObject().put("type", "string")))),
            Triple("computer_read_file", "Read a file from workspace.", JSONObject().put("type", "object").put("properties", JSONObject().put("path", JSONObject().put("type", "string"))).put("required", JSONArray().put("path"))),
            Triple("computer_write_file", "Write text to a workspace file.", JSONObject().put("type", "object").put("properties", JSONObject().put("path", JSONObject().put("type", "string")).put("contents", JSONObject().put("type", "string")).put("append", JSONObject().put("type", "boolean"))).put("required", JSONArray().put("path").put("contents"))),
            Triple("computer_run_command", "Run a shell or node JS command inside the workspace.", JSONObject().put("type", "object").put("properties", JSONObject().put("command", JSONObject().put("type", "string"))).put("required", JSONArray().put("command"))),
        )
        for ((n, d, p) in list) out.put(functionSchema(n, d, p))
    }

    private fun addIfMissing(out: JSONArray, existing: Set<String>, schema: JSONObject) {
        val name = schema.optJSONObject("function")?.optString("name").orEmpty()
        if (name !in existing) out.put(schema)
    }

    private fun functionSchema(name: String, desc: String, params: JSONObject): JSONObject = JSONObject()
        .put("type", "function")
        .put(
            "function",
            JSONObject()
                .put("name", name)
                .put("description", desc)
                .put("parameters", params),
        )

    private fun JSONArrayOrStringArraySchema(): JSONObject = JSONObject()
        .put("type", "array")
        .put("items", JSONObject().put("type", "string"))
}
