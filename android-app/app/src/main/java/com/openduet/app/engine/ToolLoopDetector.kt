package com.openduet.app.engine

import java.security.MessageDigest

/**
 * Ported from OpenMinis `ToolLoopDetector.kt`:
 * Detects stuck/repetitive tool-call loops (`generic_repeat`, `known_poll_no_progress`, `ping_pong`)
 * per thread so runaway agent turns receive a warning or get circuit-broken automatically.
 */
class ToolLoopDetector(
    private val historySize: Int = 30,
    private val warningThreshold: Int = 5,
    private val criticalThreshold: Int = 10,
) {
    enum class Level { NONE, WARNING, CRITICAL }

    data class Result(val level: Level, val message: String? = null)

    private data class CallRecord(
        val toolName: String,
        val argsHash: String,
        val resultHash: String?,
    )

    private val history = ArrayDeque<CallRecord>()
    private val lock = Any()

    fun check(toolName: String, argsJson: String): Result = synchronized(lock) {
        val argsHash = sha("$toolName:$argsJson")
        val noProgressStreak = trailingNoProgressCount(toolName, argsHash)
        if (noProgressStreak >= criticalThreshold) {
            return Result(
                Level.CRITICAL,
                "[LOOP BLOCKED] $toolName called $noProgressStreak times with identical arguments and no progress.",
            )
        }
        if (noProgressStreak >= warningThreshold) {
            return Result(
                Level.WARNING,
                "[LOOP WARNING] Repeated $toolName $noProgressStreak times without changing outcome. Try a different approach or summarize.",
            )
        }

        // Ping-pong A <-> B detection
        val pingPong = detectPingPong(toolName, argsHash)
        if (pingPong >= criticalThreshold) {
            return Result(
                Level.CRITICAL,
                "[LOOP BLOCKED] Alternating ping-pong tool call pattern detected ($pingPong turns).",
            )
        }

        val totalRepeats = history.count { it.toolName == toolName && it.argsHash == argsHash }
        if (totalRepeats >= criticalThreshold) {
            return Result(
                Level.CRITICAL,
                "[LOOP BLOCKED] Exceeded identical invocation threshold for $toolName.",
            )
        }

        Result(Level.NONE)
    }

    fun record(toolName: String, argsJson: String, outcome: String) = synchronized(lock) {
        history.addLast(
            CallRecord(
                toolName = toolName,
                argsHash = sha("$toolName:$argsJson"),
                resultHash = sha(outcome),
            )
        )
        while (history.size > historySize) history.removeFirst()
    }

    fun reset() = synchronized(lock) {
        history.clear()
    }

    private fun trailingNoProgressCount(toolName: String, argsHash: String): Int {
        var streak = 0
        var lastResult: String? = null
        for (item in history.reversed()) {
            if (item.toolName != toolName || item.argsHash != argsHash) break
            if (lastResult == null) {
                lastResult = item.resultHash
                streak++
            } else if (item.resultHash == lastResult) {
                streak++
            } else {
                break
            }
        }
        return streak
    }

    private fun detectPingPong(currentTool: String, currentArgsHash: String): Int {
        val items = history.toList()
        if (items.size < 4) return 0
        val prev = items.last()
        if (prev.argsHash == currentArgsHash && prev.toolName == currentTool) return 0
        var alternating = 0
        var expectA = true
        for (item in items.reversed()) {
            val matches = if (expectA) item.argsHash == currentArgsHash else item.argsHash == prev.argsHash
            if (!matches) break
            alternating++
            expectA = !expectA
        }
        return alternating
    }

    private fun sha(s: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(s.toByteArray())
        return digest.take(8).joinToString("") { "%02x".format(it) }
    }
}
