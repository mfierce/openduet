package com.hermes.android.app.service

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.hermes.android.app.data.AndroidDeviceTools
import com.hermes.android.app.data.AndroidProfileVault
import com.hermes.android.app.data.AndroidSqliteSessionStore
import com.hermes.android.app.data.AndroidTerminalBackend
import com.hermes.android.core.approval.ApprovalGate
import com.hermes.android.core.approval.ApprovalMode
import com.hermes.android.core.cron.CronRunner
import com.hermes.android.core.loop.AIAgent
import com.hermes.android.core.scope.ProfileManager
import com.hermes.android.core.skills.SkillManager
import com.hermes.android.core.tools.BuiltInTools
import com.hermes.android.core.tools.ToolRegistry
import java.io.File
import java.util.concurrent.TimeUnit

/**
 * WorkManager background cron scheduler (`cron/scheduler.py` Android port).
 * Iterates across EVERY profile explicitly binding `ProfileScope` (never global singleton state),
 * executes due jobs with `skipMemory = true` per Hermes invariant, and posts Android notifications.
 */
class HermesCronWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val homeDir = File(applicationContext.filesDir, "hermes")
        val profileMgr = ProfileManager(homeDir)
        val vault = AndroidProfileVault(applicationContext)
        val deviceTools = AndroidDeviceTools(applicationContext)
        val terminal = AndroidTerminalBackend(applicationContext)

        for (profileName in profileMgr.listProfiles()) {
            val scope = profileMgr.getScope(profileName)
            val cfg = profileMgr.loadConfig(scope)
            val db = AndroidSqliteSessionStore(applicationContext, scope)
            try {
                val skills = SkillManager(scope.skillsDir)
                val registry = ToolRegistry().apply {
                    registerAll(BuiltInTools.all())
                    registerAll(deviceTools.buildTools())
                }
                val gate = ApprovalGate(
                    store = db,
                    mode = runCatching { ApprovalMode.valueOf(cfg.approvalMode) }.getOrDefault(ApprovalMode.FULL_ACCESS),
                    standingRulesProvider = { db.listStandingRules(scope.profileName) },
                    requester = null, // headless background cron never blocks waiting on UI prompt
                )
                val runner = CronRunner(
                    cronStore = db,
                    executeNoAgentScript = { job ->
                        val rel = job.scriptPath.trim()
                        val cmd = if (rel.endsWith(".js")) "node $rel" else "sh $rel"
                        val out = terminal.run(cmd, scope.workspaceDir, mapOf("HERMES_PROFILE" to scope.profileName), 45)
                        out.output
                    },
                ) { job, effectivePrompt ->
                    val agent = AIAgent(
                        scope = scope,
                        config = cfg,
                        apiKeyResolver = { pid -> vault.getApiKey(scope.profileName, pid) },
                        sessionStore = db,
                        cronJobStore = db,
                        toolRegistry = registry,
                        skillManager = skills,
                        approvalGate = gate,
                        terminalBackend = terminal,
                        skipMemory = true, // Hermes invariant: cron jobs never pollute MEMORY.md auto-extraction
                        defaultSourceTag = if (job.deliverToInbox) "cron_inbox" else "cron",
                    )
                    val res = agent.runConversation(effectivePrompt)
                    if (job.deliverToInbox) {
                        db.getSession(res.sessionId)?.let { s ->
                            db.updateSession(s.copy(title = "Cron: ${job.name}", unreadInbox = true))
                        }
                    }
                    res.sessionId to res.finalResponse
                }

                val records = runner.runDueJobs(profileName)
                for (r in records) {
                    if (r.status == "SILENT") continue
                    deviceTools.postNotification(
                        applicationContext,
                        "Cron: ${r.jobName} (${r.status})",
                        r.summary.ifBlank { "Completed." }.take(280)
                    )
                }
            } finally {
                db.close()
            }
        }
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "hermes_periodic_cron_sweep"

        fun schedulePeriodicSweep(context: Context) {
            val req = PeriodicWorkRequestBuilder<HermesCronWorker>(15, TimeUnit.MINUTES)
                .build()
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }
}
