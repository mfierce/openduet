package com.openduet.app

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.openduet.app.engine.AgentEngine
import com.openduet.app.engine.ApprovalEngine
import com.openduet.app.engine.BrowserAgent
import com.openduet.app.engine.ConnectorManager
import com.openduet.app.engine.LlmClient
import com.openduet.app.engine.LocalOpenDuetServer
import com.openduet.app.engine.OpenDuetDatabase
import com.openduet.app.engine.RoutineWorker
import com.openduet.app.engine.SandboxExecutor
import com.openduet.app.engine.ToolExecutor
import java.util.concurrent.TimeUnit

/**
 * Serverless Application singleton hosting OpenDuet's local database, LLM client, browser agent,
 * sandbox workspace, approval engine, agent runtime, and localhost HTTP/SSE/WebSocket bridge.
 */
class OpenDuetApp : Application() {
    lateinit var db: OpenDuetDatabase
        private set
    lateinit var browserAgent: BrowserAgent
        private set
    lateinit var sandboxExecutor: SandboxExecutor
        private set
    lateinit var approvalEngine: ApprovalEngine
        private set
    lateinit var connectorManager: ConnectorManager
        private set
    lateinit var llmClient: LlmClient
        private set
    lateinit var toolExecutor: ToolExecutor
        private set
    lateinit var agentEngine: AgentEngine
        private set
    lateinit var localServer: LocalOpenDuetServer
        private set

    override fun onCreate() {
        super.onCreate()
        db = OpenDuetDatabase(this)
        browserAgent = BrowserAgent(this)
        sandboxExecutor = SandboxExecutor(this, db)
        approvalEngine = ApprovalEngine(db, browserAgent, sandboxExecutor)
        connectorManager = ConnectorManager(db)
        llmClient = LlmClient(db)
        toolExecutor = ToolExecutor(db, browserAgent, sandboxExecutor, connectorManager, approvalEngine)
        agentEngine = AgentEngine(db, llmClient, toolExecutor, browserAgent, approvalEngine)
        localServer = LocalOpenDuetServer(
            context = this,
            db = db,
            llmClient = llmClient,
            browserAgent = browserAgent,
            sandboxExecutor = sandboxExecutor,
            approvalEngine = approvalEngine,
            connectorManager = connectorManager,
            agentEngine = agentEngine,
        )
        localServer.start()

        val routineWork = PeriodicWorkRequestBuilder<RoutineWorker>(15, TimeUnit.MINUTES).build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "openduet_routines",
            ExistingPeriodicWorkPolicy.KEEP,
            routineWork,
        )
    }
}
