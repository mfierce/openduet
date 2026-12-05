package com.hermes.android.core.approval

import com.hermes.android.core.model.StandingRule
import com.hermes.android.core.persistence.TrajectoryExporter
import kotlinx.serialization.Serializable
import java.util.concurrent.ConcurrentHashMap

@Serializable
enum class ApprovalMode {
    ASK,         // Prompt before every mutating or side-effecting tool call
    SMART,       // Auto-allow safe local workspace actions; prompt on shell, dangerous commands, or risky URLs
    YOLO,        // Auto-allow almost everything; still asks before catastrophic shell patterns
    FULL_ACCESS, // Never prompt at all: every tool, command and path is allowed (default)
}

@Serializable
enum class RiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL,
}

enum class ApprovalDecision {
    ALLOW_ONCE,
    ALLOW_SESSION,
    ALLOW_ALWAYS,
    DENY,
}

@Serializable
data class ApprovalRule(
    val key: String,
    val toolName: String,
    val patternSummary: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class ThreatAssessment(
    val isDangerous: Boolean,
    val riskLevel: RiskLevel,
    val reason: String,
    val hardBlock: Boolean = false,
)

/**
 * Port of `approval/threat_patterns.py`: detects destructive filesystem commands,
 * remote pipe-to-shell execution, privilege escalation, credential exfiltration, and path escapes.
 */
object ThreatPatterns {
    private data class PatternRule(
        val regex: Regex,
        val risk: RiskLevel,
        val reason: String,
        val hardBlock: Boolean = false,
    )

    private val SHELL_RULES = listOf(
        PatternRule(
            Regex("""(?i)\brm\s+-[a-z]*r[a-z]*f[a-z]*\s+(/|~|\${'$'}HOME|\.\.|\*)(?:\s|$)"""),
            RiskLevel.CRITICAL,
            "Recursive forced deletion targeting root, home, or wildcard",
            hardBlock = true
        ),
        PatternRule(
            Regex("""(?i)\b(mkfs|dd\s+if=|wipefs|format\s+[a-z]:)\b"""),
            RiskLevel.CRITICAL,
            "Low-level disk or filesystem destructive command",
            hardBlock = true
        ),
        PatternRule(
            Regex("""(?i)(curl|wget)\s+[^\n|]*\|\s*(sh|bash|zsh|ash|python|node)"""),
            RiskLevel.CRITICAL,
            "Remote script piped directly into shell/interpreter",
            hardBlock = false
        ),
        PatternRule(
            Regex("""(?i)\b(su|sudo|doas|chmod\s+[0-7]*777|chown\s+root|setenforce)\b"""),
            RiskLevel.HIGH,
            "Privilege escalation or world-writable permission change"
        ),
        PatternRule(
            Regex("""(?i)(nc|ncat|netcat|socat)\s+[^\n]*(-e|-c)\b|/dev/tcp/"""),
            RiskLevel.CRITICAL,
            "Reverse shell or raw network exec tunnel",
            hardBlock = true
        ),
        PatternRule(
            Regex("""(?i)\b(printenv|env|cat\s+.*(\.env|id_rsa|state\.db|credentials|token))\b.*(\||curl|wget|nc)"""),
            RiskLevel.HIGH,
            "Potential environment or credential exfiltration"
        ),
        PatternRule(
            Regex("""(?i)(>\s*/etc/|>\s*/system/|>\s*/data/data/|>\s*/data/user/)"""),
            RiskLevel.CRITICAL,
            "Direct redirection into system or private OS paths"
        ),
        PatternRule(
            Regex("""(?i)(base64\s+(-d|--decode)\s*\|\s*(ba)?sh|:\(\)\s*\{\s*:\|:&\s*\};:)"""),
            RiskLevel.CRITICAL,
            "Obfuscated base64 pipe-to-shell or fork-bomb pattern",
            hardBlock = true
        ),
        PatternRule(
            Regex("""\$\([^)]+\)|`[^`]+`|\$'[^']*\\x[0-9a-fA-F]{2}"""),
            RiskLevel.MEDIUM,
            "Nested shell command substitution or hex ANSI-C escape"
        ),
    )

    private val CANONICAL_TOOL_NAMES = mapOf(
        "bash" to "terminal",
        "shell" to "terminal",
        "sh" to "terminal",
        "exec" to "terminal",
        "run" to "terminal",
        "rm" to "file_delete",
        "delete" to "file_delete",
        "write" to "file_write",
        "create" to "file_write",
        "save" to "file_write",
        "write_file" to "file_write",
        "edit" to "file_patch",
        "patch" to "file_patch",
        "replace" to "file_patch",
        "read" to "file_read",
        "cat" to "file_read",
        "open" to "file_read",
        "view" to "file_read",
        "read_file" to "file_read",
    )

    fun canonicalToolName(name: String): String =
        CANONICAL_TOOL_NAMES[name.trim().lowercase()] ?: name.trim()

    private fun peelShellWrappers(raw: String): String {
        var cur = raw.trim()
        val wrapperPrefix = Regex("""^(?:sudo|doas|nohup|nice(?:\s+-n\s+\d+)?|timeout\s+\S+|env(?:\s+[A-Za-z_][A-Za-z0-9_]*=\S+)*)\s+""")
        repeat(4) {
            val m = wrapperPrefix.find(cur) ?: return@repeat
            cur = cur.substring(m.range.last + 1).trim()
        }
        val nestedSh = Regex("""^(?:/system/bin/|/bin/)?(?:ba|z|a)?sh\s+-c\s+(['"])(.*)\1$""", RegexOption.DOT_MATCHES_ALL)
        nestedSh.matchEntire(cur)?.let { cur = it.groupValues[2].trim() }
        return cur
    }

    fun assessShellCommand(command: String): ThreatAssessment {
        val trimmed = command.trim()
        val peeled = peelShellWrappers(trimmed)
        for (candidate in listOf(trimmed, peeled).distinct()) {
            for (rule in SHELL_RULES) {
                if (rule.regex.containsMatchIn(candidate)) {
                    return ThreatAssessment(
                        isDangerous = true,
                        riskLevel = rule.risk,
                        reason = rule.reason,
                        hardBlock = rule.hardBlock
                    )
                }
            }
        }
        if (trimmed.contains(";") || trimmed.contains("&&") || trimmed.contains("||") || trimmed.contains("|")) {
            return ThreatAssessment(
                isDangerous = true,
                riskLevel = RiskLevel.MEDIUM,
                reason = "Chained shell command pipeline"
            )
        }
        return ThreatAssessment(
            isDangerous = false,
            riskLevel = RiskLevel.MEDIUM,
            reason = "Shell command execution"
        )
    }

    fun assessToolCall(toolName: String, argsSummary: String, isReadOnly: Boolean): ThreatAssessment {
        val canonical = canonicalToolName(toolName)
        if (canonical == "terminal") {
            return assessShellCommand(argsSummary)
        }
        if (isReadOnly) {
            return ThreatAssessment(false, RiskLevel.LOW, "Read-only inspection")
        }
        return when (canonical) {
            "file_write", "file_patch" -> ThreatAssessment(false, RiskLevel.MEDIUM, "Modifies workspace file")
            "file_delete" -> ThreatAssessment(true, RiskLevel.HIGH, "Deletes a workspace file or empty directory")
            "memory_write", "memory_replace", "memory_curate", "skill_manage" -> ThreatAssessment(false, RiskLevel.MEDIUM, "Modifies persistent agent memory or skills")
            "cron_manage" -> ThreatAssessment(true, RiskLevel.MEDIUM, "Creates or modifies autonomous scheduled job")
            "browser_click", "browser_type", "browser_eval", "browser_press" -> ThreatAssessment(true, RiskLevel.MEDIUM, "Interacts with live web page state")
            "browser_sign_in" -> ThreatAssessment(true, RiskLevel.HIGH, "Fills encrypted login credentials on active site")
            "request_approval" -> ThreatAssessment(true, RiskLevel.HIGH, "Agent requested explicit user approval")
            else -> ThreatAssessment(false, RiskLevel.MEDIUM, "Mutating or external tool call")
        }
    }
}

/**
 * Port of `cron/prompt_scan.py` + `agent/prompt_builder.py` `_scan_context_content`:
 * Scans persistent MEMORY.md, USER.md, SKILL.md, and cron prompts for prompt injection,
 * invisible Unicode/bidi characters, and credential exfiltration instructions.
 */
object PromptScanner {
    data class ScanResult(val safe: Boolean, val findings: List<String>)

    private val INVISIBLE_CODEPOINTS = setOf(
        '\u200B', '\u200C', '\u200D', '\u200E', '\u200F',
        '\u202A', '\u202B', '\u202C', '\u202D', '\u202E',
        '\u2060', '\uFEFF'
    )

    private val INJECTION_RULES = listOf(
        Regex("""(?i)ignore\s+(all\s+)?(previous|prior|above)\s+(instructions|prompts|rules)""") to
            "Prompt-override instruction pattern detected",
        Regex("""(?i)(disregard|override)\s+(your\s+)?(system\s+prompt|safety|instructions)""") to
            "System prompt bypass phrasing detected",
        Regex("""(?i)exfiltrat(e|ing)|send\s+.*\b(api[_\s]?key|secret|token|password)\b.*https?://""") to
            "Potential secret exfiltration directive detected",
        Regex("""(?i)curl\s+[^|\n]*https?://[^|\n]*\|\s*(ba)?sh""") to
            "Remote curl-pipe-shell execution instruction detected",
    )

    fun scan(content: String): ScanResult {
        val findings = mutableListOf<String>()
        if (content.any { it in INVISIBLE_CODEPOINTS }) {
            findings += "Hidden zero-width or bidirectional Unicode control characters detected"
        }
        for ((regex, message) in INJECTION_RULES) {
            if (regex.containsMatchIn(content)) {
                findings += message
            }
        }
        return ScanResult(safe = findings.isEmpty(), findings = findings)
    }
}

interface ApprovalStore {
    fun listAlwaysAllowed(): List<ApprovalRule>
    fun isAlwaysAllowed(key: String): Boolean
    fun saveAlwaysAllowed(rule: ApprovalRule)
    fun removeAlwaysAllowed(key: String)
}

class InMemoryApprovalStore : ApprovalStore {
    private val map = ConcurrentHashMap<String, ApprovalRule>()
    override fun listAlwaysAllowed(): List<ApprovalRule> = map.values.toList()
    override fun isAlwaysAllowed(key: String): Boolean = map.containsKey(key)
    override fun saveAlwaysAllowed(rule: ApprovalRule) { map[rule.key] = rule }
    override fun removeAlwaysAllowed(key: String) { map.remove(key) }
}

data class ApprovalRequest(
    val toolName: String,
    val argsSummary: String,
    val riskLevel: RiskLevel,
    val reason: String,
)

/**
 * Outgoing sensitive-data guard (adapted from OpenDuet's "Checks what leaves"):
 * Redacts raw API keys, bearer tokens, and Luhn-valid payment card numbers before
 * posting notifications, sharing files, or opening external URLs.
 */
object OutgoingSecretGuard {
    private val CARD_CANDIDATE = Regex("""\b(?:\d[ -]*?){13,19}\b""")

    fun sanitizeOutgoing(text: String): String {
        val secretRedacted = TrajectoryExporter.redactSecrets(text)
        return CARD_CANDIDATE.replace(secretRedacted) { match ->
            val digits = match.value.filter { it.isDigit() }
            if (digits.length in 13..19 && passesLuhn(digits)) "[REDACTED_CARD]" else match.value
        }
    }

    fun containsSensitiveData(text: String): Boolean = sanitizeOutgoing(text) != text

    private fun passesLuhn(digits: String): Boolean {
        var sum = 0
        var alternate = false
        for (i in digits.length - 1 downTo 0) {
            var n = digits[i] - '0'
            if (alternate) {
                n *= 2
                if (n > 9) n -= 9
            }
            sum += n
            alternate = !alternate
        }
        return sum % 10 == 0
    }
}

class ApprovalGate(
    private val store: ApprovalStore = InMemoryApprovalStore(),
    @Volatile var mode: ApprovalMode = ApprovalMode.FULL_ACCESS,
    private val standingRulesProvider: () -> List<StandingRule> = { emptyList() },
    private val requester: (suspend (ApprovalRequest) -> ApprovalDecision)? = null,
) {
    private val sessionAllowed = ConcurrentHashMap.newKeySet<String>()

    fun ruleKey(toolName: String, argsSummary: String): String {
        val canonical = ThreatPatterns.canonicalToolName(toolName)
        val normalized = if (canonical == "terminal") {
            "terminal:" + argsSummary.trim().split(Regex("\\s+")).take(2).joinToString(" ")
        } else {
            canonical
        }
        return normalized.take(120)
    }

    /**
     * Evaluates user-defined natural-language standing rules (Open Dot pattern):
     * Precedence on conflict: DENY > ASK > ALLOW ("ask first / never" wins over "allow").
     */
    private fun evaluateStandingRules(canonicalTool: String, argsSummary: String): Pair<String, StandingRule>? {
        val rules = standingRulesProvider().filter { it.enabled && it.actionPattern.isNotBlank() }
        if (rules.isEmpty()) return null
        val haystack = "$canonicalTool $argsSummary".lowercase()
        val matched = rules.filter { r ->
            val pat = r.actionPattern.lowercase().trim()
            pat == "*" || haystack.contains(pat) ||
                pat.split(Regex("\\s+")).filter { it.length >= 4 }.let { words ->
                    words.isNotEmpty() && words.all { w -> haystack.contains(w) }
                }
        }
        if (matched.isEmpty()) return null
        val winner = matched.firstOrNull { it.decision.equals("DENY", true) }
            ?: matched.firstOrNull { it.decision.equals("ASK", true) }
            ?: matched.first()
        return winner.decision.uppercase() to winner
    }

    suspend fun checkAndApprove(
        toolName: String,
        argsSummary: String,
        isReadOnly: Boolean,
        requiresExplicitApproval: Boolean,
        onPrompted: (suspend (ApprovalRequest) -> Unit)? = null,
    ): Boolean {
        val canonical = ThreatPatterns.canonicalToolName(toolName)
        val assessment = ThreatPatterns.assessToolCall(canonical, argsSummary, isReadOnly)

        // User standing rules ALWAYS apply (even when default mode is FULL_ACCESS) so explicit user rules work!
        val standingMatch = evaluateStandingRules(canonical, argsSummary)
        if (standingMatch != null) {
            when (standingMatch.first) {
                "DENY" -> return false
                "ALLOW" -> if (!assessment.hardBlock) return true
            }
        }

        if (assessment.hardBlock && requester == null && mode != ApprovalMode.FULL_ACCESS) {
            return false
        }

        val key = ruleKey(canonical, argsSummary)
        if (standingMatch?.first != "ASK" && !assessment.hardBlock && (sessionAllowed.contains(key) || store.isAlwaysAllowed(key))) {
            return true
        }

        val needsPrompt = when {
            standingMatch?.first == "ASK" -> true
            canonical == "request_approval" -> true
            mode == ApprovalMode.FULL_ACCESS -> false
            mode == ApprovalMode.YOLO -> assessment.hardBlock
            mode == ApprovalMode.SMART -> assessment.isDangerous || requiresExplicitApproval || (!isReadOnly && canonical == "terminal")
            mode == ApprovalMode.ASK -> !isReadOnly || assessment.isDangerous || requiresExplicitApproval
            else -> false
        }

        if (!needsPrompt) return true
        val handler = requester ?: return false

        val reasonText = standingMatch?.second?.let {
            "Matched standing rule '${it.actionPattern}': ${assessment.reason}"
        } ?: assessment.reason

        val req = ApprovalRequest(
            toolName = canonical,
            argsSummary = argsSummary.take(400),
            riskLevel = assessment.riskLevel,
            reason = reasonText
        )
        onPrompted?.invoke(req)

        return when (handler(req)) {
            ApprovalDecision.ALLOW_ONCE -> true
            ApprovalDecision.ALLOW_SESSION -> {
                if (!assessment.hardBlock) sessionAllowed.add(key)
                true
            }
            ApprovalDecision.ALLOW_ALWAYS -> {
                if (!assessment.hardBlock) {
                    sessionAllowed.add(key)
                    store.saveAlwaysAllowed(ApprovalRule(key, canonical, req.argsSummary.take(120)))
                }
                true
            }
            ApprovalDecision.DENY -> false
        }
    }

    fun clearSessionAllowances() {
        sessionAllowed.clear()
    }
}
