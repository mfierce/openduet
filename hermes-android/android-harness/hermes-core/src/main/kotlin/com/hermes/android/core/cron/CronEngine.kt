package com.hermes.android.core.cron

import com.hermes.android.core.approval.PromptScanner
import com.hermes.android.core.model.CronJob
import com.hermes.android.core.model.CronRunRecord
import com.hermes.android.core.persistence.CronJobStore
import com.hermes.android.core.provider.HermesHttp
import com.hermes.android.core.tools.BuiltInTools
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.security.MessageDigest
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

// Standard 5-field cron expression parser (`minute hour dayOfMonth month dayOfWeek`),
// supporting `*`, `*/step`, `a-b`, `a-b/step`, and comma lists `a,b,c`.
class CronExpression private constructor(
    val raw: String,
    private val minutes: Set<Int>,
    private val hours: Set<Int>,
    private val daysOfMonth: Set<Int>,
    private val months: Set<Int>,
    private val daysOfWeek: Set<Int>,
    private val domWildcard: Boolean,
    private val dowWildcard: Boolean,
) {
    fun matches(dt: ZonedDateTime): Boolean {
        val m = dt.minute
        val h = dt.hour
        val dom = dt.dayOfMonth
        val mon = dt.monthValue
        val dow = dt.dayOfWeek.value % 7 // Sunday = 0, Monday = 1 ... Saturday = 6
        if (m !in minutes || h !in hours || mon !in months) return false
        return if (!domWildcard && !dowWildcard) {
            dom in daysOfMonth || dow in daysOfWeek
        } else {
            dom in daysOfMonth && dow in daysOfWeek
        }
    }

    fun nextFireTime(fromEpochMs: Long, zone: ZoneId = ZoneId.systemDefault()): Long {
        var cursor = ZonedDateTime.ofInstant(Instant.ofEpochMilli(fromEpochMs), zone)
            .withSecond(0)
            .withNano(0)
            .plusMinutes(1)
        // Search up to 366 days ahead
        val maxIterations = 366 * 24 * 60
        for (i in 0 until maxIterations) {
            if (matches(cursor)) {
                return cursor.toInstant().toEpochMilli()
            }
            cursor = cursor.plusMinutes(1)
        }
        return fromEpochMs + 24 * 3600_000L
    }

    companion object {
        fun parse(expression: String): CronExpression? {
            val parts = expression.trim().split(Regex("\\s+"))
            if (parts.size != 5) return null
            val min = parseField(parts[0], 0, 59) ?: return null
            val hr = parseField(parts[1], 0, 23) ?: return null
            val dom = parseField(parts[2], 1, 31) ?: return null
            val mon = parseField(parts[3], 1, 12) ?: return null
            val dow = parseField(parts[4], 0, 7)?.map { if (it == 7) 0 else it }?.toSet() ?: return null
            return CronExpression(
                raw = expression.trim(),
                minutes = min,
                hours = hr,
                daysOfMonth = dom,
                months = mon,
                daysOfWeek = dow,
                domWildcard = parts[2] == "*",
                dowWildcard = parts[4] == "*",
            )
        }

        private fun parseField(field: String, min: Int, max: Int): Set<Int>? {
            val out = sortedSetOf<Int>()
            for (token in field.split(',')) {
                val t = token.trim()
                if (t.isEmpty()) return null
                val slashParts = t.split('/')
                if (slashParts.size > 2) return null
                val step = if (slashParts.size == 2) slashParts[1].toIntOrNull()?.takeIf { it > 0 } ?: return null else 1
                val rangePart = slashParts[0]
                val (start, end) = when {
                    rangePart == "*" -> min to max
                    '-' in rangePart -> {
                        val b = rangePart.split('-')
                        if (b.size != 2) return null
                        val s = b[0].toIntOrNull() ?: return null
                        val e = b[1].toIntOrNull() ?: return null
                        if (s < min || e > max || s > e) return null
                        s to e
                    }
                    else -> {
                        val single = rangePart.toIntOrNull() ?: return null
                        if (single < min || single > max) return null
                        if (slashParts.size == 2) single to max else single to single
                    }
                }
                var cur = start
                while (cur <= end) {
                    out += cur
                    cur += step
                }
            }
            return if (out.isEmpty()) null else out
        }
    }
}

/**
 * Port of `cron/scheduler.py` + `cron/prompt_scan.py` + OpenMuse Goals/Tracking page watch:
 * - Honors per-job IANA `timezone` and `missedRunPolicy` (`SKIP` vs `RUN_ONCE`)
 * - Supports zero-LLM `noAgent` script jobs AND `monitorUrl`/`monitorScript` SHA-256 change-hash gating
 *   (returning `SILENT` with zero LLM token burn when watched page/price/output has not changed)
 * - Reloads latest job before updating `lastRunAt`/`nextRunAt` so mutated `lastMonitorHash` is preserved.
 */
class CronRunner(
    private val cronStore: CronJobStore,
    private val executeNoAgentScript: (suspend (CronJob) -> String)? = null,
    private val executeJobAgent: suspend (CronJob, effectivePrompt: String) -> Pair<String, String>, // sessionId to response
) {
    suspend fun runDueJobs(profileName: String, nowMs: Long = System.currentTimeMillis()): List<CronRunRecord> {
        val jobs = cronStore.listJobs(profileName).filter { it.enabled && it.nextRunAt in 1..nowMs }
        return jobs.map { executeSingleJob(it, nowMs, isScheduledSweep = true) }
    }

    private fun resolveZone(tz: String): ZoneId =
        if (tz.isBlank()) ZoneId.systemDefault()
        else runCatching { ZoneId.of(tz.trim()) }.getOrElse { ZoneId.systemDefault() }

    private fun sha256Hex(text: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(text.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
            .take(32)

    private suspend fun fetchMonitorObservation(url: String): Result<String> = withContext(Dispatchers.IO) {
        val valid = BuiltInTools.validatePublicHttpUrl(url)
        if (valid.isFailure) return@withContext Result.failure(valid.exceptionOrNull() ?: IllegalArgumentException("Blocked URL"))
        runCatching {
            val req = Request.Builder()
                .url(url.trim())
                .header("User-Agent", "Mozilla/5.0 (compatible; HermesAndroidWatch/2.0)")
                .get()
                .build()
            HermesHttp.client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code} fetching watched URL")
                BuiltInTools.stripHtmlToText(resp.body?.string().orEmpty()).take(6_000)
            }
        }
    }

    suspend fun executeSingleJob(
        job: CronJob,
        nowMs: Long = System.currentTimeMillis(),
        isScheduledSweep: Boolean = false,
    ): CronRunRecord {
        val scan = PromptScanner.scan(job.prompt)
        val zone = resolveZone(job.timezone)
        val parsed = CronExpression.parse(job.cronExpression)
        val nextAt = parsed?.nextFireTime(nowMs, zone) ?: (nowMs + 3600_000L)

        // Honor missedRunPolicy = SKIP when device was asleep past the grace window (>30m overdue)
        if (isScheduledSweep && job.missedRunPolicy.equals("SKIP", ignoreCase = true) &&
            job.nextRunAt > 0L && (nowMs - job.nextRunAt) > 30 * 60_000L
        ) {
            val skipped = CronRunRecord(
                jobId = job.id,
                jobName = job.name,
                sessionId = "",
                status = "SILENT",
                summary = "Skipped overdue run per SKIP policy; scheduled next window.",
                startedAt = nowMs,
                finishedAt = System.currentTimeMillis(),
            )
            cronStore.recordRun(skipped)
            val fresh = cronStore.getJob(job.id) ?: job
            cronStore.upsertJob(fresh.copy(nextRunAt = nextAt))
            return skipped
        }

        if (!scan.safe) {
            val blocked = CronRunRecord(
                jobId = job.id,
                jobName = job.name,
                sessionId = "",
                status = "BLOCKED",
                summary = "Blocked by PromptScanner: ${scan.findings.joinToString("; ")}",
                startedAt = nowMs,
                finishedAt = System.currentTimeMillis(),
            )
            cronStore.recordRun(blocked)
            val fresh = cronStore.getJob(job.id) ?: job
            cronStore.upsertJob(fresh.copy(lastRunAt = nowMs, nextRunAt = nextAt))
            return blocked
        }

        return try {
            // 1. Deterministic no-agent script mode (`noAgent = true`)
            if (job.noAgent && executeNoAgentScript != null) {
                val scriptOut = executeNoAgentScript.invoke(job)
                val rec = CronRunRecord(
                    jobId = job.id,
                    jobName = job.name,
                    sessionId = "",
                    status = "SUCCEEDED",
                    summary = scriptOut.take(1200).ifBlank { "(Script completed with no stdout)" },
                    startedAt = nowMs,
                    finishedAt = System.currentTimeMillis(),
                )
                cronStore.recordRun(rec)
                val fresh = cronStore.getJob(job.id) ?: job
                cronStore.upsertJob(fresh.copy(lastRunAt = nowMs, nextRunAt = nextAt))
                return rec
            }

            // 2. OpenMuse-style URL / Script change monitor (`monitorUrl` or `monitorScript`)
            var monitorExcerpt: String? = null
            var updatedMonitorHash = job.lastMonitorHash
            if (job.monitorUrl.isNotBlank()) {
                val obs = fetchMonitorObservation(job.monitorUrl).getOrThrow()
                val normalized = obs.replace(Regex("\\s+"), " ").trim()
                val newHash = sha256Hex(normalized)
                if (isScheduledSweep && job.lastMonitorHash.isNotBlank() && newHash == job.lastMonitorHash) {
                    val silent = CronRunRecord(
                        jobId = job.id,
                        jobName = job.name,
                        sessionId = "",
                        status = "SILENT",
                        summary = "Watched page unchanged (${job.monitorUrl}); skipped LLM call.",
                        startedAt = nowMs,
                        finishedAt = System.currentTimeMillis(),
                    )
                    cronStore.recordRun(silent)
                    val fresh = cronStore.getJob(job.id) ?: job
                    cronStore.upsertJob(fresh.copy(lastRunAt = nowMs, nextRunAt = nextAt))
                    return silent
                }
                updatedMonitorHash = newHash
                monitorExcerpt = obs
            } else if (job.monitorScript.isNotBlank() && executeNoAgentScript != null) {
                val obs = executeNoAgentScript.invoke(job.copy(scriptPath = job.monitorScript))
                val newHash = sha256Hex(obs.trim())
                if (isScheduledSweep && job.lastMonitorHash.isNotBlank() && newHash == job.lastMonitorHash) {
                    val silent = CronRunRecord(
                        jobId = job.id,
                        jobName = job.name,
                        sessionId = "",
                        status = "SILENT",
                        summary = "Watched script output unchanged; skipped LLM call.",
                        startedAt = nowMs,
                        finishedAt = System.currentTimeMillis(),
                    )
                    cronStore.recordRun(silent)
                    val fresh = cronStore.getJob(job.id) ?: job
                    cronStore.upsertJob(fresh.copy(lastRunAt = nowMs, nextRunAt = nextAt))
                    return silent
                }
                updatedMonitorHash = newHash
                monitorExcerpt = obs.take(4_000)
            }

            val fullPrompt = buildString {
                appendLine("[Scheduled Cron Job: ${job.name}]")
                if (job.attachedSkills.isNotEmpty()) {
                    appendLine("Attached skills to consider: ${job.attachedSkills.joinToString(", ")}")
                }
                if (monitorExcerpt != null) {
                    appendLine("Watched target changed (${job.monitorUrl.ifBlank { job.monitorScript }}). Latest content snapshot:")
                    appendLine(monitorExcerpt)
                    appendLine()
                }
                appendLine(job.prompt)
            }
            val (sessionId, reply) = executeJobAgent(job, fullPrompt)
            val rec = CronRunRecord(
                jobId = job.id,
                jobName = job.name,
                sessionId = sessionId,
                status = "SUCCEEDED",
                summary = reply.take(1200),
                startedAt = nowMs,
                finishedAt = System.currentTimeMillis(),
            )
            cronStore.recordRun(rec)
            val fresh = cronStore.getJob(job.id) ?: job
            cronStore.upsertJob(
                fresh.copy(
                    lastMonitorHash = updatedMonitorHash,
                    lastRunAt = nowMs,
                    nextRunAt = nextAt,
                )
            )
            rec
        } catch (t: Throwable) {
            val rec = CronRunRecord(
                jobId = job.id,
                jobName = job.name,
                sessionId = "",
                status = "FAILED",
                summary = t.message ?: t.javaClass.simpleName,
                startedAt = nowMs,
                finishedAt = System.currentTimeMillis(),
            )
            cronStore.recordRun(rec)
            val fresh = cronStore.getJob(job.id) ?: job
            cronStore.upsertJob(fresh.copy(lastRunAt = nowMs, nextRunAt = nextAt))
            rec
        }
    }
}
