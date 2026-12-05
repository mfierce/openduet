package com.hermes.android.app.runtime

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.hermes.android.app.data.AndroidBrowserAgent
import com.hermes.android.app.data.AndroidDeviceTools
import com.hermes.android.app.data.AndroidProfileVault
import com.hermes.android.app.data.AndroidSqliteSessionStore
import com.hermes.android.app.data.AndroidTerminalBackend
import com.hermes.android.app.data.BrowserPreviewState
import com.hermes.android.app.service.HermesForegroundService
import com.hermes.android.core.approval.ApprovalDecision
import com.hermes.android.core.approval.ApprovalGate
import com.hermes.android.core.approval.ApprovalMode
import com.hermes.android.core.approval.ApprovalRequest
import com.hermes.android.core.approval.ApprovalRule
import com.hermes.android.core.cron.CronExpression
import com.hermes.android.core.cron.CronRunner
import com.hermes.android.core.loop.AIAgent
import com.hermes.android.core.memory.BackgroundReview
import com.hermes.android.core.model.AutomationSuggestion
import com.hermes.android.core.model.CheckpointRecord
import com.hermes.android.core.model.ClarifyRequest
import com.hermes.android.core.model.ClarifyResponse
import com.hermes.android.core.model.CronJob
import com.hermes.android.core.model.CronRunRecord
import com.hermes.android.core.model.KanbanCard
import com.hermes.android.core.model.MediaAttachment
import com.hermes.android.core.model.Message
import com.hermes.android.core.model.MessageRole
import com.hermes.android.core.model.ProjectRecord
import com.hermes.android.core.model.SavedSiteCredentialMeta
import com.hermes.android.core.model.SessionRecord
import com.hermes.android.core.model.SessionSearchHit
import com.hermes.android.core.model.SharedArtifact
import com.hermes.android.core.model.StandingRule
import com.hermes.android.core.model.TodoItem
import com.hermes.android.core.model.TurnEvent
import com.hermes.android.core.persistence.StoreStats
import com.hermes.android.core.persistence.TrajectoryExporter
import com.hermes.android.core.plugin.HookBus
import com.hermes.android.core.provider.AnthropicLlmClient
import com.hermes.android.core.provider.ApiMode
import com.hermes.android.core.provider.LlmRequest
import com.hermes.android.core.provider.ModelCatalog
import com.hermes.android.core.provider.ModelListResult
import com.hermes.android.core.provider.OpenAiCompatLlmClient
import com.hermes.android.core.provider.OpenAiResponsesLlmClient
import com.hermes.android.core.provider.ProviderRegistry
import com.hermes.android.core.plugin.McpHttpClient
import com.hermes.android.core.plugin.PluginRegistry
import com.hermes.android.core.prompt.BoundedMarkdownStore
import com.hermes.android.core.prompt.PromptBuilder
import com.hermes.android.core.scope.HermesConfig
import com.hermes.android.core.scope.McpServerConfig
import com.hermes.android.core.scope.ProfileManager
import com.hermes.android.core.scope.ProfileScope
import com.hermes.android.core.skills.SkillEntry
import com.hermes.android.core.skills.SkillManager
import com.hermes.android.core.slash.SlashCommandContext
import com.hermes.android.core.slash.SlashCommandOutcome
import com.hermes.android.core.slash.SlashCommandRegistry
import com.hermes.android.core.tools.BuiltInTools
import com.hermes.android.core.tools.CheckpointManager
import com.hermes.android.core.tools.ToolDefinition
import com.hermes.android.core.tools.ToolRegistry
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

/** Abort a turn when the provider sends nothing (not even a keep-alive event) for this long. */
private const val STALL_TIMEOUT_MS = 45_000L

data class LiveToolExecution(
    val toolCallId: String,
    val toolName: String,
    val argsJson: String,
    val output: String? = null,
    val isError: Boolean = false,
    val durationMs: Long = 0L,
    val finished: Boolean = false,
)

data class PendingApprovalUi(
    val request: ApprovalRequest,
    val decision: CompletableDeferred<ApprovalDecision>,
)

data class PendingClarifyUi(
    val request: ClarifyRequest,
    val response: CompletableDeferred<ClarifyResponse>,
)

data class TerminalCommandExecution(
    val id: String,
    val command: String,
    val output: String,
    val exitCode: Int,
    val timedOut: Boolean = false,
    val denied: Boolean = false,
)

data class HermesUiState(
    val profileName: String = "default",
    val profiles: List<String> = listOf("default"),
    val config: HermesConfig = HermesConfig(),
    val apiKeyConfigured: Boolean = false,
    val currentSession: SessionRecord? = null,
    val messages: List<Message> = emptyList(),
    val streamingText: String = "",
    val streamingReasoning: String = "",
    val liveTools: List<LiveToolExecution> = emptyList(),
    val isRunning: Boolean = false,
    val terminalRunning: Boolean = false,
    val terminalCommand: String = "",
    val terminalHistory: List<TerminalCommandExecution> = emptyList(),
    val statusLine: String = "",
    val todos: List<TodoItem> = emptyList(),
    val pendingApproval: PendingApprovalUi? = null,
    val pendingClarify: PendingClarifyUi? = null,
    val suggestedReplies: List<String> = emptyList(),
    val queuedSteers: List<String> = emptyList(),
    val sessionArtifacts: List<SharedArtifact> = emptyList(),
    val kanbanCards: List<KanbanCard> = emptyList(),
    val projects: List<ProjectRecord> = emptyList(),
    val standingRules: List<StandingRule> = emptyList(),
    val automationSuggestions: List<AutomationSuggestion> = emptyList(),
    val siteCredentials: List<SavedSiteCredentialMeta> = emptyList(),
    val sessions: List<SessionRecord> = emptyList(),
    val searchHits: List<SessionSearchHit> = emptyList(),
    val skills: List<SkillEntry> = emptyList(),
    val soulText: String = "",
    val memoryText: String = "",
    val userText: String = "",
    val workspaceFiles: List<WorkspaceFileItem> = emptyList(),
    val checkpoints: List<CheckpointRecord> = emptyList(),
    val cronJobs: List<CronJob> = emptyList(),
    val cronRuns: List<CronRunRecord> = emptyList(),
    val alwaysAllowedRules: List<ApprovalRule> = emptyList(),
    val enabledTools: List<ToolDefinition> = emptyList(),
    val mcpStatusByServerId: Map<String, String> = emptyMap(),
    val storeStats: StoreStats = StoreStats(0, 0, 0, 0),
    val bannerMessage: String? = null,
    /** Last turn failure, kept on screen until the user dismisses it or sends again. */
    val turnError: String? = null,
)

data class WorkspaceFileItem(
    val relativePath: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
)

/**
 * Central Android runtime orchestrator binding explicit [ProfileScope], SQLite, encrypted vault,
 * on-device Toybox/V8 terminal, headless VirtualDisplay WebView browser, native device tools,
 * MCP Streamable HTTP client, cron runner, and Jetpack Compose UI StateFlows.
 */
class HermesAppRuntime(context: Context) {
    private val appContext = context.applicationContext
    private val scopeIo = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val homeDir = File(appContext.filesDir, "hermes")
    val profileManager = ProfileManager(homeDir)
    val vault = AndroidProfileVault(appContext)
    val terminalBackend = AndroidTerminalBackend(appContext)
    val browserAgent = AndroidBrowserAgent(appContext)
    val deviceTools = AndroidDeviceTools(appContext)
    val mcpClient = McpHttpClient()

    val browserPreview: StateFlow<BrowserPreviewState> = browserAgent.preview

    private lateinit var activeScope: ProfileScope
    private lateinit var db: AndroidSqliteSessionStore
    private lateinit var skillManager: SkillManager
    private lateinit var toolRegistry: ToolRegistry
    private lateinit var hookBus: HookBus
    private lateinit var pluginRegistry: PluginRegistry
    private lateinit var approvalGate: ApprovalGate
    private lateinit var agent: AIAgent

    /** Last reviewed user-turn count per session, so a review runs once per interval, not per event. */
    private val reviewedTurns = mutableMapOf<String, Int>()

    private var activeTurnJob: Job? = null
    private var terminalJob: Job? = null
    private var searchJob: Job? = null
    @Volatile private var userRequestedStop: Boolean = false
    @Volatile private var lastSearchQuery: String = ""
    private val _uiState = MutableStateFlow(HermesUiState())
    val uiState: StateFlow<HermesUiState> = _uiState.asStateFlow()

    init {
        HermesForegroundService.onStopRequested = { stopActiveRun() }
        bindProfile(vault.getActiveProfileName())
    }

    @Synchronized
    fun bindProfile(profileName: String) {
        activeTurnJob?.cancel()
        activeTurnJob = null
        terminalJob?.cancel()
        terminalJob = null
        searchJob?.cancel()
        searchJob = null
        lastSearchQuery = ""
        _uiState.update {
            it.copy(
                terminalRunning = false,
                terminalCommand = "",
                terminalHistory = emptyList(),
                isRunning = false,
                currentSession = null,
                messages = emptyList(),
                sessions = emptyList(),
                todos = emptyList(),
                turnError = null,
                streamingText = "",
                streamingReasoning = "",
                liveTools = emptyList(),
                statusLine = "",
                pendingApproval = null,
                pendingClarify = null,
                suggestedReplies = emptyList(),
                queuedSteers = emptyList(),
                sessionArtifacts = emptyList(),
                searchHits = emptyList(),
            )
        }
        if (::db.isInitialized) {
            runCatching { db.close() }
        }
        val cleanName = profileManager.sanitizeName(profileName)
        vault.setActiveProfileName(cleanName)
        activeScope = profileManager.getScope(cleanName)
        val cfg = profileManager.loadConfig(activeScope)
        db = AndroidSqliteSessionStore(appContext, activeScope)
        skillManager = SkillManager(activeScope.skillsDir)
        hookBus = HookBus()
        toolRegistry = ToolRegistry().apply {
            registerAll(BuiltInTools.all())
            registerAll(deviceTools.buildTools())
        }
        pluginRegistry = PluginRegistry(toolRegistry, hookBus)

        approvalGate = ApprovalGate(
            store = db,
            mode = runCatching { ApprovalMode.valueOf(cfg.approvalMode) }.getOrDefault(ApprovalMode.FULL_ACCESS),
            standingRulesProvider = { db.listStandingRules(activeScope.profileName) },
            requester = { req ->
                val deferred = CompletableDeferred<ApprovalDecision>()
                _uiState.update { it.copy(pendingApproval = PendingApprovalUi(req, deferred)) }
                try {
                    deferred.await()
                } finally {
                    _uiState.update { it.copy(pendingApproval = null) }
                }
            }
        )

        seedDefaultAutomationSuggestionsIfEmpty(db, activeScope.profileName)
        agent = buildAgent(cfg)

        val boundProfile = activeScope.profileName
        val store = db
        val boundAgent = agent
        scopeIo.launch {
            val sessions = store.listSessions(boundProfile)
            val initialSession = sessions.firstOrNull { it.sourceTag == "chat" }
                ?: sessions.firstOrNull()
                ?: boundAgent.getOrCreateSession(null)
            if (activeScope.profileName != boundProfile || agent !== boundAgent) return@launch
            refreshAllState(initialSession.id, cfg)
        }
        reconnectMcpServers(cfg)
    }

    private fun seedDefaultAutomationSuggestionsIfEmpty(store: AndroidSqliteSessionStore, profileName: String) {
        if (store.listAutomationSuggestions(profileName).isNotEmpty()) return
        listOf(
            AutomationSuggestion(
                profileName = profileName,
                blueprintId = "morning-brief",
                title = "Weekday Morning Brief",
                description = "Summarize open projects, kanban tasks, workspace changes, and today's priorities at 8:30 AM.",
                cronExpression = "30 8 * * 1-5",
                prompt = "Review my active projects, kanban board, and workspace files, then write a crisp 5-bullet morning brief.",
            ),
            AutomationSuggestion(
                profileName = profileName,
                blueprintId = "hn-watch",
                title = "Page Change & Digest Watch",
                description = "Check Hacker News front page every 6 hours; only run LLM when headlines change.",
                cronExpression = "0 */6 * * *",
                prompt = "Summarize the top 5 new engineering stories from the updated page snapshot with links.",
                monitorUrl = "https://news.ycombinator.com",
            ),
            AutomationSuggestion(
                profileName = profileName,
                blueprintId = "workspace-audit",
                title = "Daily Workspace Git Check",
                description = "Inspect uncommitted workspace edits and suggest cleanups each evening.",
                cronExpression = "0 20 * * *",
                prompt = "Check git_status and file_list in my workspace; report uncommitted changes or large temporary files.",
            ),
        ).forEach { store.upsertAutomationSuggestion(it) }
    }

    private fun buildAgent(cfg: HermesConfig): AIAgent = AIAgent(
        scope = activeScope,
        config = cfg,
        apiKeyResolver = { pid -> vault.getApiKey(activeScope.profileName, pid) },
        sessionStore = db,
        cronJobStore = db,
        toolRegistry = toolRegistry,
        skillManager = skillManager,
        approvalGate = approvalGate,
        hookBus = hookBus,
        terminalBackend = terminalBackend,
        browserBackend = browserAgent,
        clarifyRequester = { req ->
            val deferred = CompletableDeferred<ClarifyResponse>()
            _uiState.update { it.copy(pendingClarify = PendingClarifyUi(req, deferred)) }
            try {
                deferred.await()
            } finally {
                _uiState.update { it.copy(pendingClarify = null) }
            }
        },
        siteCredentialLookup = { site -> vault.resolveSiteSecretForWebViewOnly(activeScope.profileName, site) },
        crossProfileRunner = { targetProfile, message ->
            runCrossProfileConsultation(targetProfile, message)
        },
        backgroundTaskLauncher = { title, instruction ->
            launchBackgroundTask(title, instruction)
        },
    )

    private suspend fun runCrossProfileConsultation(rawTarget: String, message: String): String {
        val safeTarget = profileManager.sanitizeName(rawTarget)
        val available = profileManager.listProfiles()
        if (safeTarget !in available) {
            return "Profile '$safeTarget' does not exist. Available profiles: ${available.joinToString(", ")}"
        }
        val targetScope = profileManager.getScope(safeTarget)
        val targetCfg = profileManager.loadConfig(targetScope)
        val targetDb = AndroidSqliteSessionStore(appContext, targetScope)
        return try {
            val targetSkills = SkillManager(targetScope.skillsDir)
            val targetRegistry = ToolRegistry().apply {
                registerAll(BuiltInTools.all())
                registerAll(deviceTools.buildTools())
            }
            val targetGate = ApprovalGate(
                store = targetDb,
                mode = runCatching { ApprovalMode.valueOf(targetCfg.approvalMode) }.getOrDefault(ApprovalMode.FULL_ACCESS),
                standingRulesProvider = { targetDb.listStandingRules(safeTarget) },
                requester = null,
            )
            val peerAgent = AIAgent(
                scope = targetScope,
                config = targetCfg,
                apiKeyResolver = { pid -> vault.getApiKey(safeTarget, pid).ifBlank { vault.getApiKey(activeScope.profileName, pid) } },
                sessionStore = targetDb,
                cronJobStore = targetDb,
                toolRegistry = targetRegistry,
                skillManager = targetSkills,
                approvalGate = targetGate,
                terminalBackend = terminalBackend,
                browserBackend = browserAgent,
                delegateDepth = 1,
                skipMemory = true,
                defaultSourceTag = "subagent",
            )
            val res = peerAgent.runConversation(
                userMessage = "[Consulted by profile '${activeScope.profileName}']\n$message",
                maxIterationsOverride = 15,
            )
            res.finalResponse.ifBlank { "(Profile '$safeTarget' finished with empty reply)" }
        } finally {
            runCatching { targetDb.close() }
        }
    }

    private fun launchBackgroundTask(title: String, instruction: String): String {
        val runScope = activeScope
        val runDb = db
        val runCfg = agent.config
        val runSkills = skillManager
        val taskSid = UUID.randomUUID().toString()
        scopeIo.launch {
            val bgGate = ApprovalGate(
                store = runDb,
                mode = runCatching { ApprovalMode.valueOf(runCfg.approvalMode) }.getOrDefault(ApprovalMode.FULL_ACCESS),
                standingRulesProvider = { runDb.listStandingRules(runScope.profileName) },
                requester = null,
            )
            val bgAgent = AIAgent(
                scope = runScope,
                config = runCfg,
                apiKeyResolver = { pid -> vault.getApiKey(runScope.profileName, pid) },
                sessionStore = runDb,
                cronJobStore = runDb,
                toolRegistry = toolRegistry,
                skillManager = runSkills,
                approvalGate = bgGate,
                terminalBackend = terminalBackend,
                browserBackend = browserAgent,
                skipMemory = true,
                defaultSourceTag = "task",
            )
            val created = bgAgent.getOrCreateSession(taskSid).copy(
                title = "Task: $title",
                sourceTag = "task",
                unreadInbox = true,
            )
            runDb.updateSession(created)
            runCatching {
                bgAgent.runConversation(
                    userMessage = "[Autonomous Background Task: $title]\n$instruction",
                    sessionId = taskSid,
                    maxIterationsOverride = 25,
                )
            }.fold(
                onSuccess = { res ->
                    runDb.getSession(taskSid)?.let { s -> runDb.updateSession(s.copy(unreadInbox = true, updatedAt = System.currentTimeMillis())) }
                    deviceTools.postNotification(appContext, "Task ready: $title", res.finalResponse.take(240))
                    if (activeScope.profileName == runScope.profileName) {
                        refreshAllState(_uiState.value.currentSession?.id, agent.config)
                        _uiState.update { it.copy(bannerMessage = "Background task '$title' finished.") }
                    }
                },
                onFailure = { err ->
                    deviceTools.postNotification(appContext, "Task failed: $title", err.message ?: "Error")
                }
            )
        }
        return taskSid
    }

    private fun reconnectMcpServers(cfg: HermesConfig) {
        scopeIo.launch {
            toolRegistry.unregisterByToolset("mcp")
            val statuses = mutableMapOf<String, String>()
            for (srv in cfg.mcpServers) {
                if (!srv.enabled) {
                    statuses[srv.id] = "Disabled"
                    continue
                }
                val res = mcpClient.connectAndRegister(srv, toolRegistry)
                statuses[srv.id] = if (res.isSuccess) {
                    val tools = res.getOrThrow()
                    "Connected (${tools.size} tools)"
                } else {
                    "Error: ${res.exceptionOrNull()?.message?.take(60) ?: "failed"}"
                }
            }
            _uiState.update {
                it.copy(
                    mcpStatusByServerId = statuses,
                    enabledTools = toolRegistry.listEnabled(cfg.enabledToolsets)
                )
            }
        }
    }

    fun resolvePendingApproval(decision: ApprovalDecision) {
        _uiState.value.pendingApproval?.decision?.complete(decision)
    }

    fun resolvePendingClarify(response: ClarifyResponse) {
        _uiState.value.pendingClarify?.response?.complete(response)
    }

    fun dismissBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    fun dismissTurnError() {
        _uiState.update { it.copy(turnError = null) }
    }

    fun sendUserInput(rawText: String, attachments: List<MediaAttachment> = emptyList()) {
        val text = rawText.trim()
        if (text.isEmpty() && attachments.isEmpty()) return

        if (text.startsWith("/") && attachments.isEmpty()) {
            if (_uiState.value.isRunning) {
                _uiState.update { it.copy(bannerMessage = "Stop the current response before running a slash command.") }
                return
            }
            scopeIo.launch { handleSlashInput(text) }
            return
        }

        if (_uiState.value.isRunning) {
            if (attachments.isNotEmpty()) {
                _uiState.update { it.copy(bannerMessage = "Wait for the current response to finish before sending attachments.") }
                return
            }
            if (text.isNotEmpty()) {
                agent.steer(text)
                _uiState.update {
                    it.copy(
                        queuedSteers = it.queuedSteers + text,
                        bannerMessage = "Queued mid-turn follow-up instruction.",
                    )
                }
            }
            return
        }

        val cfg = agent.config
        val provider = ProviderRegistry.byId(cfg.providerId)
        val hasKey = vault.hasAnyConfiguredKey(activeScope.profileName, cfg.providerId)
        if (!hasKey && !provider.supportsLocalNoKey) {
            _uiState.update {
                it.copy(bannerMessage = "Add an API key for ${provider.displayName} in Settings before chatting.")
            }
            return
        }

        val currentSid = _uiState.value.currentSession?.id ?: agent.getOrCreateSession(null).id
        startTurn(currentSid, text, attachments, appendUserMessage = true)
    }

    /**
     * Regenerates the newest assistant reply: everything after the last user turn is truncated and
     * the loop re-runs against the existing history (no duplicate user message is appended).
     */
    fun regenerateLastReply() {
        if (_uiState.value.isRunning) {
            _uiState.update { it.copy(bannerMessage = "Wait for the current turn to finish, then regenerate.") }
            return
        }
        val sid = _uiState.value.currentSession?.id ?: return
        val stored = runCatching { db.listMessages(sid) }.getOrDefault(emptyList())
        val lastUserIdx = stored.indexOfLast { it.role == com.hermes.android.core.model.MessageRole.USER }
        if (lastUserIdx < 0) {
            _uiState.update { it.copy(bannerMessage = "No user turn to regenerate from.") }
            return
        }
        val keep = stored.subList(0, lastUserIdx + 1).toList()
        runCatching { db.replaceSessionMessages(sid, keep) }
        _uiState.update { it.copy(messages = keep, turnError = null) }
        startTurn(sid, keep.last().content, emptyList(), appendUserMessage = false)
    }

    /** Drops [messageId] and everything after it so an edited user turn can be sent fresh. */
    fun truncateFromMessage(messageId: String) {
        if (_uiState.value.isRunning) {
            _uiState.update { it.copy(bannerMessage = "Stop the running turn before editing history.") }
            return
        }
        val sid = _uiState.value.currentSession?.id ?: return
        val stored = runCatching { db.listMessages(sid) }.getOrDefault(emptyList())
        val idx = stored.indexOfFirst { it.id == messageId }
        if (idx < 0) return
        val keep = stored.subList(0, idx).toList()
        runCatching { db.replaceSessionMessages(sid, keep) }
        _uiState.update { it.copy(messages = keep, turnError = null, streamingText = "", streamingReasoning = "", liveTools = emptyList()) }
    }

    private fun startTurn(
        currentSid: String,
        text: String,
        attachments: List<MediaAttachment>,
        appendUserMessage: Boolean,
    ) {
        // Flip the running flag synchronously so a fast double-tap cannot start two turns.
        userRequestedStop = false
        val runAgent = agent
        val runConfig = runAgent.config
        val runProfile = activeScope.profileName
        _uiState.update {
            it.copy(
                isRunning = true,
                streamingText = "",
                streamingReasoning = "",
                liveTools = emptyList(),
                suggestedReplies = emptyList(),
                queuedSteers = emptyList(),
                statusLine = "Thinking...",
                bannerMessage = null,
                turnError = null,
            )
        }
        val assistantBaseline = _uiState.value.messages.count { m ->
            m.role == com.hermes.android.core.model.MessageRole.ASSISTANT && m.content.isNotBlank()
        }
        activeTurnJob = scopeIo.launch {
            runCatching { HermesForegroundService.start(appContext, "Running ${runConfig.model}...") }
            var sawOutput = false
            var stalled = false
            var cancelled = false
            var lastEventAt = System.currentTimeMillis()
            val self = kotlinx.coroutines.currentCoroutineContext()[kotlinx.coroutines.Job]
            // SSE keep-alives can reset OkHttp's read timeout forever; watch for real progress instead,
            // while pausing the stall timer whenever waiting on user approval/clarify or local tool execution!
            val watchdog = launch {
                while (true) {
                    delay(5_000)
                    val cur = _uiState.value
                    val waitingOnHumanOrTool = cur.pendingApproval != null ||
                        cur.pendingClarify != null ||
                        cur.liveTools.any { !it.finished }
                    if (waitingOnHumanOrTool) {
                        lastEventAt = System.currentTimeMillis()
                        continue
                    }
                    if (System.currentTimeMillis() - lastEventAt > STALL_TIMEOUT_MS) {
                        stalled = true
                        self?.cancel()
                        break
                    }
                }
            }

            try {
                runAgent.runConversation(
                    userMessage = text,
                    sessionId = currentSid,
                    attachments = attachments,
                    appendUserMessage = appendUserMessage,
                    onEvent = { ev ->
                        lastEventAt = System.currentTimeMillis()
                        if (ev is TurnEvent.TextDelta || ev is TurnEvent.ReasoningDelta || ev is TurnEvent.ToolStarted) {
                            sawOutput = true
                        }
                        if (activeScope.profileName == runProfile && agent === runAgent) handleTurnEvent(currentSid, ev)
                    }
                )
            } catch (ce: kotlinx.coroutines.CancellationException) {
                cancelled = true
                throw ce
            } catch (t: Throwable) {
                val detail = t.message?.takeIf { it.isNotBlank() } ?: t.javaClass.simpleName
                if (activeScope.profileName == runProfile && agent === runAgent) {
                    _uiState.update { it.copy(bannerMessage = detail, turnError = detail) }
                }
            } finally {
                watchdog.cancel()
                runCatching { HermesForegroundService.stop(appContext) }
                if (activeScope.profileName == runProfile && agent === runAgent) refreshAllState(currentSid, runConfig)
                val answered = _uiState.value.messages.count { m ->
                    m.role == com.hermes.android.core.model.MessageRole.ASSISTANT && m.content.isNotBlank()
                } > assistantBaseline
                val wasUserStopped = userRequestedStop || (cancelled && !stalled)
                val fallbackError = when {
                    wasUserStopped -> null
                    stalled -> "No data from the provider for ${STALL_TIMEOUT_MS / 1000}s. The turn was stopped — check the model or connection."
                    !sawOutput && !answered ->
                        "The model returned an empty response. Check the provider supports this input, then try again."
                    else -> null
                }
                if (activeScope.profileName == runProfile && agent === runAgent) {
                    _uiState.update {
                        it.copy(
                            bannerMessage = _uiState.value.bannerMessage ?: fallbackError,
                            turnError = if (wasUserStopped) null else (it.turnError ?: fallbackError),
                            isRunning = false,
                            streamingText = "",
                            streamingReasoning = "",
                            liveTools = emptyList(),
                            queuedSteers = emptyList(),
                            statusLine = "",
                        )
                    }
                    if (fallbackError == null && !stalled && !wasUserStopped) maybeBackgroundReview(currentSid)
                }
            }
        }
    }

    /** Runs the post-turn learning pass off the turn coroutine so streaming is never delayed. */
    private fun maybeBackgroundReview(sessionId: String) {
        val runProfile = activeScope.profileName
        val runAgent = agent
        val runConfig = runAgent.config
        scopeIo.launch {
            val outcome = runCatching { runBackgroundReview(sessionId, force = false) }.getOrNull() ?: return@launch
            if (activeScope.profileName != runProfile || agent !== runAgent) return@launch
            if (!outcome.changed && outcome.error == null) return@launch
            refreshAllState(sessionId, runConfig)
            handleTurnEvent(sessionId, TurnEvent.BackgroundReviewCompleted(outcome.summary()))
        }
    }

    private fun handleTurnEvent(sessionId: String, ev: TurnEvent) {
        when (ev) {
            is TurnEvent.IterationStarted -> _uiState.update {
                it.copy(streamingText = "", streamingReasoning = "", statusLine = if (ev.iteration > 1) "Step ${ev.iteration}..." else "Thinking...")
            }
            is TurnEvent.TextDelta -> _uiState.update {
                it.copy(streamingText = it.streamingText + ev.delta, statusLine = "Streaming response...")
            }
            is TurnEvent.ReasoningDelta -> _uiState.update {
                it.copy(streamingReasoning = it.streamingReasoning + ev.delta, statusLine = "Reasoning...")
            }
            is TurnEvent.ToolStarted -> {
                HermesForegroundService.update(appContext, "Running ${ev.toolName}...")
                _uiState.update { st ->
                    st.copy(
                        statusLine = "Running ${ev.toolName}...",
                        liveTools = st.liveTools + LiveToolExecution(ev.toolCallId, ev.toolName, ev.argsJson),
                    )
                }
            }
            is TurnEvent.ToolCompleted -> {
                val res = ev.result
                val stored = runCatching { db.listMessages(sessionId) }.getOrDefault(_uiState.value.messages)
                _uiState.update { st ->
                    val updated = st.liveTools.map { lt ->
                        if (lt.toolCallId == res.toolCallId) {
                            lt.copy(
                                output = res.output,
                                isError = res.isError,
                                durationMs = res.durationMs,
                                finished = true,
                            )
                        } else lt
                    }
                    st.copy(liveTools = updated, messages = stored)
                }
            }
            is TurnEvent.ApprovalPrompted -> _uiState.update {
                it.copy(statusLine = "Waiting for approval: ${ev.toolName}")
            }
            is TurnEvent.CompressionOccurred -> _uiState.update {
                it.copy(
                    bannerMessage = "Context compacted: ${ev.summarizedCount} older messages summarized (~${ev.beforeTokens} → ~${ev.afterTokens} tokens)"
                )
            }
            is TurnEvent.FallbackSwitched -> _uiState.update {
                it.copy(bannerMessage = "Failover: ${ev.fromModel} -> ${ev.toProvider}/${ev.toModel}")
            }
            is TurnEvent.LoopGuardTriggered -> _uiState.update {
                it.copy(bannerMessage = ev.detail)
            }
            is TurnEvent.TodoUpdated -> _uiState.update {
                it.copy(todos = ev.items)
            }
            is TurnEvent.StatusNote -> _uiState.update {
                it.copy(statusLine = ev.text)
            }
            is TurnEvent.TurnCompleted -> {
                val stored = runCatching { db.listMessages(sessionId) }.getOrDefault(_uiState.value.messages)
                val session = runCatching { db.getSession(sessionId) }.getOrNull()
                _uiState.update { it.copy(messages = stored, currentSession = session ?: it.currentSession) }
            }
            is TurnEvent.TurnError -> _uiState.update {
                it.copy(bannerMessage = ev.message)
            }
            is TurnEvent.ClarifyPrompted -> _uiState.update {
                it.copy(statusLine = "Waiting for your answer")
            }
            is TurnEvent.SuggestedReplies -> _uiState.update {
                it.copy(suggestedReplies = ev.replies)
            }
            is TurnEvent.ArtifactCreated -> _uiState.update {
                it.copy(sessionArtifacts = (it.sessionArtifacts + ev.artifact).distinctBy { a -> a.relativePath })
            }
            is TurnEvent.SteerDelivered -> _uiState.update {
                it.copy(queuedSteers = emptyList())
            }
            is TurnEvent.BackgroundReviewCompleted -> _uiState.update {
                it.copy(statusLine = "Background review complete", bannerMessage = ev.summary)
            }
        }
    }

    private suspend fun handleSlashInput(raw: String) {
        if (raw.trim().lowercase() == "/learn") {
            runLearnNow()
            return
        }
        val currentSid = _uiState.value.currentSession?.id
        val ctx = SlashCommandContext(
            currentSessionId = currentSid,
            scope = activeScope,
            config = agent.config,
            profileManager = profileManager,
            sessionStore = db,
            cronJobStore = db,
            skillManager = skillManager,
            toolRegistry = toolRegistry,
            approvalGate = approvalGate,
            agent = agent,
        )
        when (val out = SlashCommandRegistry.execute(raw, ctx)) {
            is SlashCommandOutcome.Output -> {
                if (currentSid != null) {
                    db.appendMessage(
                        Message(sessionId = currentSid, role = MessageRole.ASSISTANT, content = out.markdown)
                    )
                }
                refreshAllState(currentSid, agent.config)
            }
            is SlashCommandOutcome.NewSessionCreated -> {
                refreshAllState(out.sessionId, agent.config)
                _uiState.update { it.copy(bannerMessage = out.message) }
            }
            is SlashCommandOutcome.ProfileSwitched -> {
                bindProfile(out.profileName)
                _uiState.update { it.copy(bannerMessage = out.message) }
            }
            is SlashCommandOutcome.ConfigUpdated -> {
                agent.config = out.updatedConfig
                refreshAllState(currentSid, out.updatedConfig)
                _uiState.update { it.copy(bannerMessage = out.message) }
            }
            is SlashCommandOutcome.ExportedFile -> {
                _uiState.update { it.copy(bannerMessage = out.message) }
            }
            is SlashCommandOutcome.SteerQueued -> {
                _uiState.update { it.copy(bannerMessage = out.message) }
            }
            SlashCommandOutcome.StopRequested -> stopActiveRun()
            null -> {}
        }
    }

    /** Slash /learn: force one background review now and report what it stored. */
    private suspend fun runLearnNow() {
        val sid = _uiState.value.currentSession?.id ?: run {
            _uiState.update { it.copy(bannerMessage = "Open or start a chat before running /learn.") }
            return
        }
        _uiState.update { it.copy(bannerMessage = "Reviewing this chat for durable memories...", statusLine = "Background review") }
        val outcome = runCatching { runBackgroundReview(sid, force = true) }.getOrNull()
        _uiState.update { it.copy(statusLine = "") }
        val summary = outcome?.summary() ?: "Background review could not reach the model. Try again."
        val details = buildList {
            outcome?.memoryAdded?.forEach { add("MEMORY.md: $it") }
            outcome?.userAdded?.forEach { add("USER.md: $it") }
            outcome?.skillCreated?.let { add("New skill: `$it`") }
        }
        db.appendMessage(
            Message(
                sessionId = sid,
                role = MessageRole.ASSISTANT,
                content = buildString {
                    append("**Background review** — ")
                    append(summary)
                    if (details.isNotEmpty()) {
                        append("\n\n")
                        append(details.joinToString("\n") { "- $it" })
                    }
                },
            )
        )
        refreshAllState(sid, agent.config)
        handleTurnEvent(sid, TurnEvent.BackgroundReviewCompleted(summary))
    }

    /**
     * Post-turn learning: the auxiliary model decides whether anything belongs in MEMORY.md,
     * USER.md or a new skill. Writes go to the stores only; the live prompt stays frozen.
     * Gated by HermesConfig.backgroundReviewEnabled and HermesConfig.memoryNudgeInterval.
     */
    private suspend fun runBackgroundReview(sessionId: String, force: Boolean): BackgroundReview.Outcome? {
        val cfg = agent.config
        if (!force && !cfg.backgroundReviewEnabled) return null
        val messages = db.listMessages(sessionId)
        val userTurns = messages.count { it.role == MessageRole.USER }
        if (userTurns == 0) return null
        if (!force) {
            val interval = cfg.memoryNudgeInterval
            if (interval <= 0 || userTurns % interval != 0) return null
            val lastReviewed = synchronized(reviewedTurns) { reviewedTurns[sessionId] }
            if (lastReviewed == userTurns) return null
        }
        val reviewer = BackgroundReview(
            scope = activeScope,
            config = cfg,
            memory = BoundedMarkdownStore(activeScope.memoryFile, "MEMORY.md", cfg.memoryCharLimit),
            user = BoundedMarkdownStore(activeScope.userFile, "USER.md", cfg.userCharLimit),
            skills = skillManager,
            llm = { system, prompt -> agent.runAuxiliaryTask(system, prompt) },
        )
        val outcome = reviewer.review(messages, userTurns)
        synchronized(reviewedTurns) { reviewedTurns[sessionId] = userTurns }
        return outcome
    }

    fun stopActiveRun() {
        userRequestedStop = true
        _uiState.value.pendingApproval?.decision?.complete(ApprovalDecision.DENY)
        _uiState.value.pendingClarify?.response?.complete(ClarifyResponse(emptyMap(), cancelled = true))
        activeTurnJob?.cancel()
        activeTurnJob = null
        HermesForegroundService.stop(appContext)
        _uiState.update {
            it.copy(
                isRunning = false,
                pendingApproval = null,
                pendingClarify = null,
                queuedSteers = emptyList(),
                statusLine = "",
                turnError = null,
                bannerMessage = "Generation stopped.",
            )
        }
    }

    fun runTerminalCommand(rawCommand: String) {
        val command = rawCommand.trim()
        if (command.isEmpty()) return
        if (_uiState.value.terminalRunning || _uiState.value.isRunning) {
            _uiState.update { it.copy(bannerMessage = "Wait for the active agent or command to finish.") }
            return
        }
        val runProfile = activeScope.profileName
        val runScope = activeScope
        val runGate = approvalGate
        val runBackend = terminalBackend
        val runId = UUID.randomUUID().toString().take(8)
        terminalJob = scopeIo.launch {
            _uiState.update { it.copy(terminalRunning = true, terminalCommand = command, bannerMessage = null) }
            try {
                val approved = runGate.checkAndApprove(
                    toolName = "terminal",
                    argsSummary = command,
                    isReadOnly = false,
                    requiresExplicitApproval = false,
                )
                val execution = if (!approved) {
                    TerminalCommandExecution(
                        id = runId,
                        command = command,
                        output = "Execution denied by user or security policy.",
                        exitCode = 126,
                        denied = true,
                    )
                } else {
                    val env = mapOf(
                        "HOME" to runScope.workspaceDir.absolutePath,
                        "WORKSPACE" to runScope.workspaceDir.absolutePath,
                        "HERMES_PROFILE" to runProfile,
                    )
                    val out = runBackend.run(command, runScope.workspaceDir, env, timeoutSeconds = 60)
                    TerminalCommandExecution(
                        id = runId,
                        command = command,
                        output = out.output,
                        exitCode = out.exitCode,
                        timedOut = out.timedOut,
                    )
                }
                if (activeScope.profileName == runProfile) {
                    _uiState.update {
                        it.copy(terminalHistory = (listOf(execution) + it.terminalHistory).take(20))
                    }
                }
            } catch (ce: kotlinx.coroutines.CancellationException) {
                if (activeScope.profileName == runProfile) {
                    val execution = TerminalCommandExecution(
                        id = runId,
                        command = command,
                        output = "Command cancelled by user.",
                        exitCode = 130,
                    )
                    _uiState.update {
                        it.copy(terminalHistory = (listOf(execution) + it.terminalHistory).take(20))
                    }
                }
                throw ce
            } catch (t: Throwable) {
                if (activeScope.profileName == runProfile) {
                    val execution = TerminalCommandExecution(
                        id = runId,
                        command = command,
                        output = "Command error: ${t.message ?: t.javaClass.simpleName}",
                        exitCode = 1,
                    )
                    _uiState.update {
                        it.copy(terminalHistory = (listOf(execution) + it.terminalHistory).take(20))
                    }
                }
            } finally {
                if (activeScope.profileName == runProfile) {
                    refreshAllState(_uiState.value.currentSession?.id, agent.config)
                    _uiState.update { it.copy(terminalRunning = false, terminalCommand = "") }
                }
            }
        }
    }

    fun stopTerminalCommand() {
        terminalJob?.cancel()
        terminalJob = null
        _uiState.update { it.copy(terminalRunning = false, terminalCommand = "") }
    }

    fun deleteWorkspaceFile(relativePath: String) {
        val runProfile = activeScope.profileName
        scopeIo.launch {
            val result = runCatching {
                CheckpointManager(activeScope, db).deleteWorkspaceEntry(
                    _uiState.value.currentSession?.id ?: "workspace-ui",
                    relativePath,
                )
            }
            if (activeScope.profileName != runProfile) return@launch
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
            _uiState.update {
                val message = result.fold(
                    onSuccess = { cp ->
                        "Deleted '$relativePath'." + (cp?.let { c -> " Rollback checkpoint: ${c.id}." } ?: "")
                    },
                    onFailure = { e -> "Delete failed: ${e.message}" },
                )
                it.copy(bannerMessage = message)
            }
        }
    }

    fun createNewSession() {
        if (_uiState.value.isRunning) {
            _uiState.update { it.copy(bannerMessage = "Stop the running turn before starting a new session.") }
            return
        }
        _uiState.update { it.copy(turnError = null) }
        scopeIo.launch {
            val runAgent = agent
            val runProfile = activeScope.profileName
            val created = runAgent.getOrCreateSession(UUID.randomUUID().toString())
            if (activeScope.profileName == runProfile && agent === runAgent) refreshAllState(created.id, runAgent.config)
        }
    }

    fun selectSession(sessionId: String) {
        if (_uiState.value.isRunning) {
            _uiState.update { it.copy(bannerMessage = "Stop the running turn before switching sessions.") }
            return
        }
        if (sessionId == _uiState.value.currentSession?.id) return
        _uiState.update { it.copy(turnError = null) }
        scopeIo.launch {
            val runAgent = agent
            val runProfile = activeScope.profileName
            val session = db.getSession(sessionId)
            if (activeScope.profileName == runProfile && agent === runAgent && session?.profileName == runProfile) {
                if (session.unreadInbox) {
                    db.updateSession(session.copy(unreadInbox = false))
                }
                _uiState.update { it.copy(suggestedReplies = emptyList(), sessionArtifacts = emptyList()) }
                refreshAllState(sessionId, runAgent.config)
            }
        }
    }

    fun deleteSession(sessionId: String) {
        if (_uiState.value.isRunning && sessionId == _uiState.value.currentSession?.id) {
            _uiState.update { it.copy(bannerMessage = "Stop the running turn before deleting this session.") }
            return
        }
        if (db.getSession(sessionId)?.profileName != activeScope.profileName) return
        scopeIo.launch {
            val runAgent = agent
            val runScope = activeScope
            val runDb = db
            if (runDb.getSession(sessionId)?.profileName != runScope.profileName) return@launch
            runDb.deleteSession(sessionId)
            if (activeScope.profileName != runScope.profileName || agent !== runAgent) return@launch
            val remaining = runDb.listSessions(runScope.profileName)
            val nextId = if (_uiState.value.currentSession?.id == sessionId) {
                remaining.firstOrNull()?.id ?: runAgent.getOrCreateSession(null).id
            } else {
                _uiState.value.currentSession?.id
            }
            if (activeScope.profileName == runScope.profileName && agent === runAgent) refreshAllState(nextId, runAgent.config)
        }
    }

    fun searchSessions(query: String) {
        searchJob?.cancel()
        lastSearchQuery = query
        if (query.isBlank()) {
            _uiState.update { it.copy(searchHits = emptyList()) }
            return
        }
        val runDb = db
        val runProfile = activeScope.profileName
        searchJob = scopeIo.launch {
            delay(180) // coalesce keystrokes instead of one FTS query per character
            val hits = runDb.searchMessages(runProfile, query, 30)
            if (lastSearchQuery != query || activeScope.profileName != runProfile || db !== runDb) return@launch
            _uiState.update { it.copy(searchHits = hits) }
        }
    }

    suspend fun exportSessionIntent(sessionId: String): Intent? = withContext(Dispatchers.IO) {
        val s = db.getSession(sessionId) ?: return@withContext null
        val msgs = db.listMessages(sessionId)
        val file = TrajectoryExporter.exportToFile(activeScope.exportsDir, s, msgs)
        val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
        Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    suspend fun saveMarkdownFile(kind: String, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        val runScope = activeScope
        val runAgent = agent
        val runSkills = skillManager
        val runProfile = runScope.profileName
        val pb = PromptBuilder(runScope, runAgent.config, runSkills)
        val result = when (kind.uppercase()) {
            "SOUL" -> runCatching {
                runScope.soulFile.parentFile?.mkdirs()
                runScope.soulFile.writeText(content.trim() + "\n", Charsets.UTF_8)
            }
            "MEMORY" -> pb.memoryStore().write(content).map { }
            "USER" -> pb.userStore().write(content).map { }
            else -> Result.failure(IllegalArgumentException("Unknown markdown kind $kind"))
        }
        if (result.isSuccess && activeScope.profileName == runProfile && agent === runAgent) {
            refreshAllState(_uiState.value.currentSession?.id, runAgent.config)
        }
        result
    }

    suspend fun createOrUpdateSkill(name: String, description: String, category: String, body: String): Result<SkillEntry> =
        withContext(Dispatchers.IO) {
            val runSkills = skillManager
            val runAgent = agent
            val runProfile = activeScope.profileName
            val res = runSkills.createSkill(name, description, body, category = category)
            if (res.isSuccess && activeScope.profileName == runProfile && agent === runAgent) {
                refreshAllState(_uiState.value.currentSession?.id, runAgent.config)
            }
            res
        }

    suspend fun deleteSkill(name: String) = withContext(Dispatchers.IO) {
        val runSkills = skillManager
        val runAgent = agent
        val runProfile = activeScope.profileName
        val deleted = runSkills.deleteSkill(name)
        if (activeScope.profileName == runProfile && agent === runAgent) {
            refreshAllState(_uiState.value.currentSession?.id, runAgent.config)
            if (!deleted) _uiState.update { it.copy(bannerMessage = "Skill could not be deleted.") }
        }
    }

    suspend fun readWorkspaceFile(relativePath: String): String = withContext(Dispatchers.IO) {
        val runScope = activeScope
        val runDb = db
        val runProfile = runScope.profileName
        val f = CheckpointManager(runScope, runDb).resolveWorkspacePath(relativePath)
            ?: return@withContext "Invalid path."
        if (!f.exists() || !f.isFile) return@withContext "File not found."
        val result = runCatching { f.readText(Charsets.UTF_8) }.getOrElse { "Read error: ${it.message}" }
        if (activeScope.profileName == runProfile) result else "Profile changed before file read completed."
    }

    fun rollbackCheckpoint(id: String) {
        scopeIo.launch {
            val res = CheckpointManager(activeScope, db).rollback(id)
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
            _uiState.update { it.copy(bannerMessage = res.getOrElse { e -> "Rollback failed: ${e.message}" }) }
        }
    }

    fun createCronJob(name: String, cronExpr: String, prompt: String, monitorUrl: String = ""): Result<CronJob> {
        val parsed = CronExpression.parse(cronExpr)
            ?: return Result.failure(IllegalArgumentException("Invalid 5-field cron expression (e.g. '0 9 * * *')."))
        val scan = com.hermes.android.core.approval.PromptScanner.scan(prompt)
        if (!scan.safe) {
            return Result.failure(SecurityException(scan.findings.joinToString("; ")))
        }
        val cleanUrl = monitorUrl.trim()
        if (cleanUrl.isNotEmpty()) {
            val urlCheck = BuiltInTools.validatePublicHttpUrl(cleanUrl)
            if (urlCheck.isFailure) {
                return Result.failure(urlCheck.exceptionOrNull() ?: IllegalArgumentException("Invalid watched URL."))
            }
        }
        val job = CronJob(
            profileName = activeScope.profileName,
            name = name.trim().ifBlank { "Scheduled Brief" },
            cronExpression = cronExpr.trim(),
            prompt = prompt.trim(),
            enabled = true,
            monitorUrl = cleanUrl,
            nextRunAt = parsed.nextFireTime(System.currentTimeMillis()),
        )
        val runProfile = activeScope.profileName
        scopeIo.launch {
            db.upsertJob(job)
            if (activeScope.profileName != runProfile) return@launch
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
            _uiState.update { it.copy(bannerMessage = "Scheduled '${job.name}' (${job.cronExpression}).") }
        }
        return Result.success(job)
    }

    fun acceptAutomationSuggestion(suggestion: AutomationSuggestion) {
        val res = createCronJob(suggestion.title, suggestion.cronExpression, suggestion.prompt, suggestion.monitorUrl)
        if (res.isSuccess) {
            scopeIo.launch {
                db.updateAutomationSuggestionStatus(suggestion.id, "ACCEPTED")
                refreshAllState(_uiState.value.currentSession?.id, agent.config)
            }
        } else {
            _uiState.update { it.copy(bannerMessage = res.exceptionOrNull()?.message ?: "Could not schedule suggestion.") }
        }
    }

    fun dismissAutomationSuggestion(id: String) {
        scopeIo.launch {
            db.updateAutomationSuggestionStatus(id, "DISMISSED")
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
        }
    }

    fun toggleCronJob(jobId: String, enabled: Boolean) {
        scopeIo.launch {
            val j = db.getJob(jobId) ?: return@launch
            db.upsertJob(j.copy(enabled = enabled))
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
        }
    }

    fun deleteCronJob(jobId: String) {
        scopeIo.launch {
            db.deleteJob(jobId)
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
        }
    }

    fun runCronJobNow(jobId: String) {
        val job = db.getJob(jobId) ?: return
        scopeIo.launch {
            _uiState.update { it.copy(bannerMessage = "Running cron job '${job.name}'...") }
            val runner = CronRunner(
                cronStore = db,
                executeNoAgentScript = { j ->
                    val rel = j.scriptPath.trim()
                    val cmd = if (rel.endsWith(".js")) "node $rel" else "sh $rel"
                    terminalBackend.run(cmd, activeScope.workspaceDir, mapOf("HERMES_PROFILE" to activeScope.profileName), 45).output
                }
            ) { j, effectivePrompt ->
                val cronAgent = AIAgent(
                    scope = activeScope,
                    config = agent.config,
                    apiKeyResolver = { pid -> vault.getApiKey(activeScope.profileName, pid) },
                    sessionStore = db,
                    cronJobStore = db,
                    toolRegistry = toolRegistry,
                    skillManager = skillManager,
                    approvalGate = approvalGate,
                    terminalBackend = terminalBackend,
                    browserBackend = browserAgent,
                    skipMemory = true,
                    defaultSourceTag = if (j.deliverToInbox) "cron_inbox" else "cron",
                )
                val res = cronAgent.runConversation(effectivePrompt)
                if (j.deliverToInbox) {
                    db.getSession(res.sessionId)?.let { s ->
                        db.updateSession(s.copy(title = "Cron: ${j.name}", unreadInbox = true))
                    }
                }
                res.sessionId to res.finalResponse
            }
            val rec = runner.executeSingleJob(job)
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
            _uiState.update { it.copy(bannerMessage = "Cron '${rec.jobName}': ${rec.status}") }
        }
    }

    fun updateProviderAndConfig(
        newConfig: HermesConfig,
        apiKeyForProvider: String? = null,
    ) {
        val runProfile = activeScope.profileName
        val runScope = activeScope
        scopeIo.launch {
            if (apiKeyForProvider != null) {
                val savedKey = runCatching { vault.setApiKey(runProfile, newConfig.providerId, apiKeyForProvider) }
                if (savedKey.isFailure) {
                    if (activeScope.profileName == runProfile) {
                        _uiState.update { it.copy(bannerMessage = savedKey.exceptionOrNull()?.message ?: "Could not securely save API key.") }
                    }
                    return@launch
                }
            }
            val savedConfig = runCatching { profileManager.saveConfig(runScope, newConfig) }
            if (savedConfig.isFailure) {
                if (activeScope.profileName == runProfile) {
                    _uiState.update { it.copy(bannerMessage = savedConfig.exceptionOrNull()?.message ?: "Could not save settings.") }
                }
                return@launch
            }
            if (activeScope.profileName != runProfile) return@launch
            approvalGate.mode = runCatching { ApprovalMode.valueOf(newConfig.approvalMode) }
                .getOrDefault(ApprovalMode.FULL_ACCESS)
            agent = buildAgent(newConfig)
            refreshAllState(_uiState.value.currentSession?.id, newConfig)
            reconnectMcpServers(newConfig)
            _uiState.update {
                it.copy(bannerMessage = "Saved ${newConfig.providerId} · ${newConfig.model}")
            }
        }
    }

    fun getApiKeyFor(providerId: String): String = vault.getApiKey(activeScope.profileName, providerId)

    /**
     * End-to-end smoke check for credentials currently typed in Settings (saved or not):
     * performs a real one-shot completion and reports latency plus token usage.
     */
    suspend fun testConnection(
        baseUrl: String,
        apiKey: String,
        model: String,
        providerId: String = "",
    ): Result<String> = withContext(Dispatchers.IO) {
        val runAgent = agent
        val started = System.currentTimeMillis()
        val resolvedProvider = providerId.ifBlank { runAgent.config.providerId }
        val request = LlmRequest(
            providerId = resolvedProvider,
            baseUrl = baseUrl.trim(),
            apiKey = apiKey.trim(),
            model = model.trim(),
            systemPrompt = "You are a connectivity probe. Follow the instruction exactly.",
            messages = listOf(
                Message(sessionId = "probe", role = MessageRole.USER, content = "Reply with exactly: OK")
            ),
            tools = emptyList(),
            maxOutputTokens = 24,
            temperature = 0.0,
            stream = false,
        )
        runCatching {
            val client = when (ProviderRegistry.resolveApiMode(runAgent.config.apiModeOverride, resolvedProvider, baseUrl)) {
                ApiMode.ANTHROPIC_MESSAGES -> AnthropicLlmClient()
                ApiMode.OPENAI_RESPONSES -> OpenAiResponsesLlmClient()
                ApiMode.CHAT_COMPLETIONS -> OpenAiCompatLlmClient()
            }
            val resp = client.complete(request) { }
            val elapsed = System.currentTimeMillis() - started
            val reply = resp.content.trim().ifBlank { "(empty reply)" }.take(80)
            "Connected in ${elapsed} ms · reply: $reply · ${resp.usage.inputTokens} in / ${resp.usage.outputTokens} out"
        }
    }

    /** Asks the provider for its model list using the URL/key currently typed in Settings (not yet saved). */
    suspend fun fetchModelsFor(baseUrl: String, apiKey: String): ModelListResult =
        ModelCatalog.fetchModels(baseUrl, apiKey)

    fun createProfile(name: String) {
        val safe = profileManager.sanitizeName(name)
        profileManager.getScope(safe)
        bindProfile(safe)
    }

    fun addMcpServer(name: String, url: String) {
        val cfg = agent.config
        val next = cfg.copy(
            mcpServers = cfg.mcpServers + McpServerConfig(
                id = UUID.randomUUID().toString().take(8),
                name = name.trim().ifBlank { "MCP" },
                url = url.trim(),
                enabled = true,
            )
        )
        updateProviderAndConfig(next)
    }

    fun removeMcpServer(id: String) {
        val cfg = agent.config
        updateProviderAndConfig(cfg.copy(mcpServers = cfg.mcpServers.filterNot { it.id == id }))
    }

    fun removeAlwaysAllowedRule(key: String) {
        scopeIo.launch {
            db.removeAlwaysAllowed(key)
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
            _uiState.update { it.copy(bannerMessage = "Removed saved approval.") }
        }
    }

    fun addStandingRule(decision: String, actionPattern: String) {
        if (actionPattern.isBlank()) return
        scopeIo.launch {
            db.upsertStandingRule(
                StandingRule(
                    profileName = activeScope.profileName,
                    actionPattern = actionPattern.trim(),
                    decision = decision.uppercase(),
                )
            )
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
            _uiState.update { it.copy(bannerMessage = "Added standing rule [$decision]: ${actionPattern.trim()}") }
        }
    }

    fun deleteStandingRule(id: String) {
        scopeIo.launch {
            db.deleteStandingRule(id)
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
        }
    }

    fun saveSiteCredential(site: String, username: String, password: String) {
        scopeIo.launch {
            runCatching { vault.saveSiteCredential(activeScope.profileName, site, username, password) }.fold(
                onSuccess = {
                    refreshAllState(_uiState.value.currentSession?.id, agent.config)
                    _uiState.update { it.copy(bannerMessage = "Saved encrypted site login for ${site.trim()}.") }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(bannerMessage = err.message ?: "Could not save site password.") }
                }
            )
        }
    }

    fun deleteSiteCredential(site: String) {
        scopeIo.launch {
            vault.deleteSiteCredential(activeScope.profileName, site)
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
            _uiState.update { it.copy(bannerMessage = "Removed saved login for $site.") }
        }
    }

    fun upsertProject(name: String, goal: String, status: String = "active", id: String? = null) {
        if (name.isBlank() || goal.isBlank()) return
        scopeIo.launch {
            db.upsertProject(
                ProjectRecord(
                    id = id ?: UUID.randomUUID().toString().take(8),
                    profileName = activeScope.profileName,
                    name = name.trim(),
                    goal = goal.trim(),
                    status = status,
                )
            )
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
        }
    }

    fun deleteProject(id: String) {
        scopeIo.launch {
            db.deleteProject(id)
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
        }
    }

    fun addKanbanCard(title: String, column: String = "todo", priority: String = "medium", note: String = "") {
        if (title.isBlank()) return
        scopeIo.launch {
            db.upsertKanbanCard(
                KanbanCard(
                    profileName = activeScope.profileName,
                    column = column,
                    title = title.trim(),
                    description = note.trim(),
                    priority = priority,
                )
            )
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
        }
    }

    fun moveKanbanCard(card: KanbanCard, nextColumn: String) {
        scopeIo.launch {
            db.upsertKanbanCard(card.copy(column = nextColumn, updatedAt = System.currentTimeMillis()))
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
        }
    }

    fun deleteKanbanCard(id: String) {
        scopeIo.launch {
            db.deleteKanbanCard(id)
            refreshAllState(_uiState.value.currentSession?.id, agent.config)
        }
    }

    suspend fun shareWorkspaceFileIntent(relativePath: String): Intent? = withContext(Dispatchers.IO) {
        val f = CheckpointManager(activeScope, db).resolveWorkspacePath(relativePath) ?: return@withContext null
        if (!f.isFile) return@withContext null
        val uri = FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", f)
        Intent(Intent.ACTION_SEND).apply {
            type = if (f.extension.equals("html", true)) "text/html" else "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun rebuildSessionPromptNow() {
        val sid = _uiState.value.currentSession?.id ?: return
        scopeIo.launch {
            val rebuilt = agent.getOrCreateSession(sid, forceRebuildPrompt = true)
            refreshAllState(rebuilt.id, agent.config)
            _uiState.update { it.copy(bannerMessage = "Prompt cache rebuilt (${rebuilt.systemPromptHash}).") }
        }
    }

    private fun refreshAllState(sessionId: String?, cfg: HermesConfig) {
        val currentSess = sessionId?.let { db.getSession(it) }
        val msgs = if (currentSess != null) db.listMessages(currentSess.id) else emptyList()
        val pb = PromptBuilder(activeScope, cfg, skillManager)
        val wsFiles = activeScope.workspaceDir.walkTopDown()
            .filter { it != activeScope.workspaceDir }
            .take(150)
            .map { f ->
                WorkspaceFileItem(
                    relativePath = f.relativeTo(activeScope.workspaceDir).path.replace('\\', '/'),
                    isDirectory = f.isDirectory,
                    sizeBytes = if (f.isDirectory) 0L else f.length(),
                )
            }.toList()

        _uiState.update {
            it.copy(
                profileName = activeScope.profileName,
                profiles = profileManager.listProfiles(),
                config = cfg,
                apiKeyConfigured = vault.hasAnyConfiguredKey(activeScope.profileName, cfg.providerId),
                currentSession = currentSess,
                messages = msgs,
                todos = if (currentSess != null) db.getTodos(currentSess.id) else emptyList(),
                sessions = db.listSessions(activeScope.profileName),
                skills = skillManager.listSkills(),
                soulText = pb.loadSoul(),
                memoryText = pb.memoryStore().read(),
                userText = pb.userStore().read(),
                workspaceFiles = wsFiles,
                checkpoints = db.listCheckpoints(null, 30),
                cronJobs = db.listJobs(activeScope.profileName),
                cronRuns = db.listRuns(activeScope.profileName, 30),
                kanbanCards = db.listKanbanCards(activeScope.profileName),
                projects = db.listProjects(activeScope.profileName),
                standingRules = db.listStandingRules(activeScope.profileName),
                automationSuggestions = db.listAutomationSuggestions(activeScope.profileName).filter { s -> s.status == "PENDING" },
                siteCredentials = vault.listSiteCredentials(activeScope.profileName),
                alwaysAllowedRules = db.listAlwaysAllowed(),
                enabledTools = toolRegistry.listEnabled(cfg.enabledToolsets),
                storeStats = db.countStats(activeScope.profileName),
            )
        }
    }

    fun close() {
        activeTurnJob?.cancel()
        terminalJob?.cancel()
        searchJob?.cancel()
        browserAgent.close()
        scopeIo.coroutineContext[kotlinx.coroutines.Job]?.cancel()
        if (::db.isInitialized) runCatching { db.close() }
    }
}
