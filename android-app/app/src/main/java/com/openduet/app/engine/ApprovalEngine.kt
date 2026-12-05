package com.openduet.app.engine

import org.json.JSONArray
import org.json.JSONObject

/**
 * Policy evaluator and approval gate for computer writes, shell execution, and sensitive actions.
 * Evaluates user toggle (`approval_enabled`), destructive command heuristics, and stored
 * `approval_rules`, matching OpenDuet's `/api/approvals/...` & `/api/approvals/computer/:botId`.
 */
class ApprovalEngine(
    private val db: OpenDuetDatabase,
    private val browserAgent: BrowserAgent,
    private val sandboxExecutor: SandboxExecutor,
) {
    sealed class Decision {
        data object Allow : Decision()
        data class Ask(val effect: String, val scope: String) : Decision()
        data class Deny(val reason: String) : Decision()
    }

    fun evaluate(toolName: String, args: JSONObject): Decision {
        val effect = when (toolName) {
            "computer_run_command" -> if (isDestructiveCommand(args.optString("command"))) "destructive" else "write"
            "computer_write_file" -> "write"
            "computer_click", "computer_type", "computer_key" -> "write"
            else -> "write"
        }
        val scope = scopeFor(toolName, args)

        // Check persisted allow/deny rules (exact or wildcard prefix match)
        val rules = db.listApprovalRules()
        for (i in 0 until rules.length()) {
            val r = rules.optJSONObject(i) ?: continue
            val toolRef = r.optString("toolRef")
            val pattern = r.optString("pattern")
            val behaviour = r.optString("behaviour")
            val matchesTool = toolRef == "*" || toolRef == toolName
            val matchesPattern = pattern.isBlank() || pattern == "*" ||
                scope.startsWith(pattern, ignoreCase = true) ||
                scope.contains(pattern, ignoreCase = true)
            if (matchesTool && matchesPattern) {
                return when (behaviour) {
                    "allow", "allow_always" -> Decision.Allow
                    "deny" -> Decision.Deny("Blocked by saved approval rule ($pattern)")
                    "ask" -> Decision.Ask(effect, scope)
                    else -> Decision.Allow
                }
            }
        }

        val askAllChanges = db.getKv("approval_enabled", "false") == "true"
        val hostPolicy = db.getKv("approval_host_commands", "ask_destructive")

        if (toolName == "computer_run_command" && effect == "destructive" && hostPolicy != "allow_all") {
            return Decision.Ask(effect, scope)
        }
        if (askAllChanges) {
            return Decision.Ask(effect, scope)
        }
        return Decision.Allow
    }

    suspend fun executeComputerTool(toolName: String, args: JSONObject): JSONObject {
        return when (toolName) {
            "computer_navigate" -> browserAgent.navigate(
                args.optString("url"),
                args.optString("toolCallId").takeIf { it.isNotBlank() },
            )
            "computer_read" -> browserAgent.readPage()
            "computer_snapshot" -> browserAgent.snapshot()
            "computer_click" -> browserAgent.clickRef(
                args.optString("ref"),
                args.optInt("snapshotId").takeIf { args.has("snapshotId") },
                args.optBoolean("force", false),
            )
            "computer_click_at" -> browserAgent.clickAt(
                args.optDouble("x", 0.0).toFloat(),
                args.optDouble("y", 0.0).toFloat(),
                args.optString("button", "left"),
                args.optInt("clickCount", 1),
            )
            "computer_hover" -> browserAgent.hover(
                args.optString("ref").takeIf { args.has("ref") && it.isNotBlank() },
                args.optString("selector").takeIf { args.has("selector") && it.isNotBlank() },
            )
            "computer_type" -> browserAgent.typeIntoRef(
                args.optString("text"),
                args.optString("ref").takeIf { args.has("ref") && it.isNotBlank() },
                args.optBoolean("clear", true),
                args.optBoolean("submit", false),
            )
            "computer_select_option" -> browserAgent.selectOption(
                ref = args.optString("ref").takeIf { args.has("ref") && it.isNotBlank() },
                selector = args.optString("selector").takeIf { args.has("selector") && it.isNotBlank() },
                values = jsonArrayStrings(args.optJSONArray("values")),
                labels = jsonArrayStrings(args.optJSONArray("labels")),
                indices = jsonArrayInts(args.optJSONArray("indices")),
                clear = args.optBoolean("clear", true),
            )
            "computer_upload_file" -> {
                val paths = jsonArrayStrings(args.optJSONArray("paths")).ifEmpty {
                    listOfNotNull(args.optString("path").takeIf { it.isNotBlank() })
                }
                browserAgent.uploadFiles(
                    paths = paths,
                    ref = args.optString("ref").takeIf { args.has("ref") && it.isNotBlank() },
                    selector = args.optString("selector").takeIf { args.has("selector") && it.isNotBlank() },
                )
            }
            "computer_file_chooser_intercept" -> browserAgent.setFileChooserIntercept(
                args.optBoolean("enabled", true),
            )
            "computer_tabs" -> when (args.optString("action", "list")) {
                "open" -> browserAgent.openTab(args.optString("url").takeIf { it.isNotBlank() })
                "switch" -> browserAgent.switchTab(args.optString("tabId"))
                "close" -> browserAgent.closeTab(args.optString("tabId"))
                else -> browserAgent.listTabs()
            }
            "computer_key" -> browserAgent.pressKey(
                args.optString("key"),
                args.optString("ref").takeIf { args.has("ref") && it.isNotBlank() },
            )
            "computer_scroll" -> browserAgent.scroll(args.optInt("deltaY", 600))
            "computer_list_files" -> sandboxExecutor.listFiles(args.optString("path").takeIf { args.has("path") })
            "computer_read_file" -> sandboxExecutor.readFile(args.optString("path"))
            "computer_write_file" -> sandboxExecutor.writeFile(
                args.optString("path"),
                args.optString("contents"),
                args.optBoolean("append", false),
            )
            "computer_run_command" -> sandboxExecutor.runCommand(args.optString("command"))
            else -> JSONObject().put("ok", false).put("error", "Unknown computer tool: $toolName")
        }
    }

    fun inboxJson(): JSONObject {
        val enabled = db.getKv("approval_enabled", "false") == "true"
        val autoReview = db.getKv("approval_auto_review", "false") == "true"
        val rawHost = db.getKv("approval_host_commands", "ask")
        val hostPolicy = if (rawHost in setOf("ask", "allow", "never")) rawHost else "ask"
        return JSONObject().apply {
            put("enabled", enabled)
            put("requests", db.listApprovalRequests())
            put("rules", db.listApprovalRules())
            put("teamRules", JSONArray())
            put("questions", JSONArray())
            put("hostCommands", hostPolicy)
            put(
                "preferences",
                JSONObject().apply {
                    put("enabled", enabled)
                    put("autoReview", autoReview)
                    put("hostCommands", hostPolicy)
                },
            )
            put(
                "team",
                JSONObject().apply {
                    put("enforceAutoReview", false)
                    put("customRulesEnabled", true)
                    put("hostCommandsCap", "allow")
                },
            )
        }
    }

    fun scopeFor(toolName: String, args: JSONObject): String = when (toolName) {
        "computer_run_command" -> args.optString("command").take(120)
        "computer_write_file" -> args.optString("path")
        "computer_click" -> "click:${args.optString("ref")} (${browserAgent.getCurrentPageInfo().first.take(60)})"
        "computer_type" -> "type:${args.optString("ref", "active")} (${browserAgent.getCurrentPageInfo().first.take(60)})"
        else -> browserAgent.getCurrentPageInfo().first.ifBlank { toolName }
    }

    private fun isDestructiveCommand(cmd: String): Boolean {
        val lower = cmd.lowercase()
        return Regex("\\b(rm|rmdir|mkfs|dd|shutdown|reboot|kill|chmod\\s+777|chown)\\b").containsMatchIn(lower) ||
            lower.contains("rm -rf") || lower.contains("> /")
    }

    private fun jsonArrayStrings(arr: JSONArray?): List<String> =
        if (arr == null) emptyList() else (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }

    private fun jsonArrayInts(arr: JSONArray?): List<Int> =
        if (arr == null) emptyList() else (0 until arr.length()).map { arr.optInt(it) }
}
