package com.hermes.android.core

import com.hermes.android.core.approval.ApprovalDecision
import com.hermes.android.core.approval.ApprovalGate
import com.hermes.android.core.approval.ApprovalMode
import com.hermes.android.core.approval.OutgoingSecretGuard
import com.hermes.android.core.compression.ContextCompressor
import com.hermes.android.core.cron.CronRunner
import com.hermes.android.core.loop.AIAgent
import com.hermes.android.core.loop.MessageSanitizer
import com.hermes.android.core.model.ClarifyResponse
import com.hermes.android.core.model.CronJob
import com.hermes.android.core.model.Message
import com.hermes.android.core.model.MessageRole
import com.hermes.android.core.model.StandingRule
import com.hermes.android.core.model.ToolCall
import com.hermes.android.core.model.TurnEvent
import com.hermes.android.core.persistence.InMemorySessionStore
import com.hermes.android.core.prompt.PromptBuilder
import com.hermes.android.core.provider.LlmRouter
import com.hermes.android.core.scope.HermesConfig
import com.hermes.android.core.scope.ProfileManager
import com.hermes.android.core.skills.SkillManager
import com.hermes.android.core.slash.SlashCommandContext
import com.hermes.android.core.slash.SlashCommandOutcome
import com.hermes.android.core.slash.SlashCommandRegistry
import com.hermes.android.core.tools.ArgCoercionAndValidation
import com.hermes.android.core.tools.BrowserBackend
import com.hermes.android.core.tools.BuiltInTools
import com.hermes.android.core.tools.CheckpointManager
import com.hermes.android.core.tools.JvmShellTerminalBackend
import com.hermes.android.core.tools.ToolExecutionContext
import com.hermes.android.core.tools.ToolRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CrossAgentUpgradesTest {

    @get:Rule
    val tmpFolder = TemporaryFolder()

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun openAiSseNullFieldsDoNotCorruptContentOrToolCallIds() = runBlocking {
        val server = MockWebServer()
        server.start()
        try {
            // Chunk 1 sets id + name with null content/reasoning; Chunk 2 has null id/name and streams args
            server.enqueue(
                MockResponse()
                    .addHeader("Content-Type", "text/event-stream")
                    .setBody(
                        """
                        data: {"choices":[{"index":0,"delta":{"content":null,"reasoning_content":null,"tool_calls":[{"index":0,"id":"call_real_123","type":"function","function":{"name":"file_write","arguments":null}}]},"finish_reason":null}]}

                        data: {"choices":[{"index":0,"delta":{"content":null,"reasoning_content":null,"tool_calls":[{"index":0,"id":null,"function":{"name":null,"arguments":"{\"path\":\"empty.txt\",\"content\":\"\"}"}}]},"finish_reason":"tool_calls"}]}

                        data: [DONE]
                        """.trimIndent() + "\n"
                    )
            )
            server.enqueue(
                MockResponse()
                    .addHeader("Content-Type", "text/event-stream")
                    .setBody(
                        """
                        data: {"choices":[{"index":0,"delta":{"reasoning_content":null,"content":"Created empty file."},"finish_reason":"stop"}]}

                        data: [DONE]
                        """.trimIndent() + "\n"
                    )
            )

            val home = tmpFolder.newFolder("hermes-null-sse")
            val scope = ProfileManager(home).getScope("default")
            val cfg = HermesConfig(providerId = "custom", baseUrl = server.url("/v1").toString().trimEnd('/'), model = "test")
            val store = InMemorySessionStore()
            val skills = SkillManager(scope.skillsDir)
            val registry = ToolRegistry().apply { registerAll(BuiltInTools.all()) }
            val agent = AIAgent(scope, cfg, { "key" }, store, store, registry, skills, ApprovalGate(mode = ApprovalMode.FULL_ACCESS))

            val res = agent.runConversation("Create empty.txt")
            assertEquals("Created empty file.", res.finalResponse)
            assertFalse(res.finalResponse.contains("null"))
            assertTrue(File(scope.workspaceDir, "empty.txt").isFile)
            assertEquals("", File(scope.workspaceDir, "empty.txt").readText())

            // Verify second request replayed exact tool_call_id `call_real_123` (never overwritten by `"null"`)
            server.takeRequest()
            val secondReqBody = server.takeRequest().body.readUtf8()
            assertTrue(secondReqBody, secondReqBody.contains("call_real_123"))
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun shellAliasesStandingRulesAndOutgoingSecretGuardEnforced() = runBlocking {
        var promptedCanonicalName: String? = null
        val rules = listOf(
            StandingRule(profileName = "default", actionPattern = "secret_export", decision = "DENY"),
            StandingRule(profileName = "default", actionPattern = "production_deploy", decision = "ASK"),
        )
        val gate = ApprovalGate(
            mode = ApprovalMode.SMART,
            standingRulesProvider = { rules },
        ) { req ->
            promptedCanonicalName = req.toolName
            ApprovalDecision.ALLOW_ONCE
        }

        // Alias `bash` MUST canonicalize to `terminal` and prompt in SMART mode instead of bypassing!
        assertTrue(gate.checkAndApprove("bash", "echo hello", isReadOnly = false, requiresExplicitApproval = false))
        assertEquals("terminal", promptedCanonicalName)

        // Standing rule DENY blocks even in FULL_ACCESS mode
        gate.mode = ApprovalMode.FULL_ACCESS
        assertFalse(gate.checkAndApprove("file_write", "secret_export.txt", isReadOnly = false, requiresExplicitApproval = false))
        // Standing rule ASK prompts even in FULL_ACCESS mode
        promptedCanonicalName = null
        assertTrue(gate.checkAndApprove("file_write", "production_deploy.yaml", isReadOnly = false, requiresExplicitApproval = false))
        assertEquals("file_write", promptedCanonicalName)

        // OutgoingSecretGuard redacts OpenRouter keys & Luhn-valid test card numbers
        val sanitized = OutgoingSecretGuard.sanitizeOutgoing("Key sk-or-v1-abcdefghijklmnopqrstuvwxyz123456 and card 4532015112830366")
        assertTrue(sanitized.contains("[REDACTED_SECRET]"))
        assertTrue(sanitized.contains("[REDACTED_CARD]"))
    }

    @Test
    fun toolJsonRepairAndEmptyRequiredStringsWork() {
        val schema = BuiltInTools.all().first { it.name == "file_patch" }.parameters
        val repaired = ArgCoercionAndValidation.coerceAndValidate(
            schema,
            "```json\n{\"path\":\"a.kt\",\"target\":\"old\",\"replacement\":\"\",}\n```"
        ).getOrThrow()
        assertEquals("", repaired["replacement"]!!.jsonPrimitive.content)

        // Unclosed JSON brace from truncated local model output gets balanced cleanly
        val truncated = ArgCoercionAndValidation.repairJsonArguments("""{"path":"notes.md","content":"hello"""")
        assertTrue(truncated.endsWith("\"}"))
    }

    @Test
    fun contextCompressorNeverOrphansToolMessagesInMultiToolLoop() = runBlocking {
        val compressor = ContextCompressor(LlmRouter()) { "" }
        val msgs = mutableListOf<Message>()
        msgs += Message(sessionId = "s", role = MessageRole.USER, content = "Run deep audit " + "x ".repeat(60))
        for (step in 1..6) {
            val callA = ToolCall("c_${step}_a", "file_read", """{"path":"a$step.kt"}""")
            val callB = ToolCall("c_${step}_b", "file_read", """{"path":"b$step.kt"}""")
            msgs += Message(sessionId = "s", role = MessageRole.ASSISTANT, content = "", toolCalls = listOf(callA, callB))
            msgs += Message(sessionId = "s", role = MessageRole.TOOL, content = "result A $step " + "y ".repeat(80), toolCallId = callA.id, toolName = "file_read")
            msgs += Message(sessionId = "s", role = MessageRole.TOOL, content = "result B $step " + "z ".repeat(80), toolCallId = callB.id, toolName = "file_read")
        }

        val cfg = HermesConfig(maxContextTokens = 600, compressionThreshold = 0.4, protectLastN = 2)
        val compacted = compressor.compact("s", cfg, "System", msgs)
        assertNotNull(compacted)
        val sanitized = MessageSanitizer.sanitizeForApi(compacted!!.compactedMessages)
        // Must preserve the final step's paired tool results instead of stripping them and ending on ASSISTANT!
        assertEquals(MessageRole.TOOL, sanitized.last().role)
    }

    @Test
    fun openAiResponsesWireModeStreamsToolCallsAndText() = runBlocking {
        val server = MockWebServer()
        server.start()
        try {
            server.enqueue(
                MockResponse()
                    .addHeader("Content-Type", "text/event-stream")
                    .setBody(
                        """
                        data: {"type":"response.output_item.added","item":{"id":"fc_1","type":"function_call","call_id":"call_r1","name":"file_write"}}

                        data: {"type":"response.function_call_arguments.delta","item_id":"fc_1","delta":"{\"path\":\"resp.txt\",\"content\":\"ok\"}"}

                        data: {"type":"response.completed","response":{"status":"completed","usage":{"input_tokens":50,"output_tokens":15}}}

                        data: [DONE]
                        """.trimIndent() + "\n"
                    )
            )
            server.enqueue(
                MockResponse()
                    .addHeader("Content-Type", "text/event-stream")
                    .setBody(
                        """
                        data: {"type":"response.output_text.delta","delta":"Responses API works!"}

                        data: {"type":"response.completed","response":{"status":"completed","usage":{"input_tokens":70,"output_tokens":6}}}

                        data: [DONE]
                        """.trimIndent() + "\n"
                    )
            )

            val home = tmpFolder.newFolder("hermes-responses")
            val scope = ProfileManager(home).getScope("default")
            val cfg = HermesConfig(
                providerId = "openai",
                baseUrl = server.url("/v1").toString().trimEnd('/'),
                model = "gpt-5",
                apiModeOverride = "OPENAI_RESPONSES",
            )
            val store = InMemorySessionStore()
            val skills = SkillManager(scope.skillsDir)
            val registry = ToolRegistry().apply { registerAll(BuiltInTools.all()) }
            val agent = AIAgent(scope, cfg, { "sk-test" }, store, store, registry, skills, ApprovalGate(mode = ApprovalMode.FULL_ACCESS))

            val res = agent.runConversation("Test responses wire")
            assertEquals("Responses API works!", res.finalResponse)
            assertEquals("ok", File(scope.workspaceDir, "resp.txt").readText())
        } finally {
            server.shutdown()
        }
    }

    @Test
    fun crossAgentToolsClarifySuggestArtifactsVaultProjectsCronAndSlash() = runBlocking {
        val home = tmpFolder.newFolder("hermes-cross")
        val pm = ProfileManager(home)
        val scope = pm.getScope("default")
        val cfg = HermesConfig()
        val store = InMemorySessionStore()
        val skills = SkillManager(scope.skillsDir)
        val registry = ToolRegistry().apply { registerAll(BuiltInTools.all()) }
        val pb = PromptBuilder(scope, cfg, skills)

        var filledCreds: Pair<String, String>? = null
        val mockBrowser = object : BrowserBackend {
            override val isAvailable: Boolean = true
            override suspend fun navigate(url: String): String = """{"ok":true}"""
            override suspend fun snapshot(): String = """{"ok":true}"""
            override suspend fun click(refOrSelector: String): String = """{"ok":true}"""
            override suspend fun type(refOrSelector: String, text: String, clearFirst: Boolean): String = """{"ok":true}"""
            override suspend fun evaluate(script: String): String = """{"ok":true}"""
            override suspend fun fillLogin(username: String, password: String): String {
                filledCreds = username to password
                return """{"ok":true,"filled_password":true}"""
            }
            override suspend fun captureScreenshotBase64(): String? = null
        }

        val events = mutableListOf<TurnEvent>()
        val ctx = ToolExecutionContext(
            sessionId = "s-cross",
            scope = scope,
            config = cfg,
            sessionStore = store,
            cronJobStore = store,
            skillManager = skills,
            memoryStore = pb.memoryStore(),
            userStore = pb.userStore(),
            checkpointManager = CheckpointManager(scope, store),
            terminalBackend = JvmShellTerminalBackend(),
            browserBackend = mockBrowser,
            approvalGate = ApprovalGate(mode = ApprovalMode.FULL_ACCESS),
            toolDirectory = registry.listEnabled(cfg.enabledToolsets).map { it.name to it.description },
            clarifyRequester = { ClarifyResponse(mapOf("q1" to "Ship Dark Mode")) },
            siteCredentialLookup = { site -> if (site == "github.com") "ayan" to "s3cr3t!" else null },
            onEvent = { events += it },
            delegateRunner = { goal, role, _ -> "[$role done]: $goal" },
        )

        suspend fun exec(name: String, argsJson: String) =
            json.parseToJsonElement(registry.get(name)!!.execute(json.parseToJsonElement(argsJson).jsonObject, ctx)).jsonObject

        // 1. DuckDuckGo redirect unwrapping
        assertEquals(
            "https://kotlinlang.org/docs/coroutines.html",
            BuiltInTools.unwrapDuckDuckGoUrl("//duckduckgo.com/l/?uddg=https%3A%2F%2Fkotlinlang.org%2Fdocs%2Fcoroutines.html&rut=123")
        )

        // 2. Clarify & Suggest Replies
        val clar = exec("clarify", """{"question":"Which feature first?","options":["Ship Dark Mode","Skip"]}""")
        assertEquals("Ship Dark Mode", clar["answer"]!!.jsonPrimitive.content)
        val sug = exec("suggest_replies", """{"replies":["Run tests","Build APK"]}""")
        assertEquals(2, sug["count"]!!.jsonPrimitive.int)
        assertTrue(events.any { it is TurnEvent.SuggestedReplies })

        // 3. Zero-knowledge browser_sign_in
        val login = exec("browser_sign_in", """{"site":"github.com"}""")
        assertTrue(login["ok"]!!.jsonPrimitive.boolean)
        assertEquals("ayan" to "s3cr3t!", filledCreds)
        assertFalse(login.toString().contains("s3cr3t!"))

        // 4. Goals/Projects + Make Artifact + Parallel delegate_task
        exec("project_manage", """{"action":"upsert","name":"Hermes v2","goal":"Ship clean Android APK"}""")
        assertEquals(1, store.listProjects("default").size)

        val art = exec("make_artifact", """{"title":"Sprint Dashboard","kind":"dashboard","content":"# Metrics\nAll green"}""")
        assertTrue(art["ok"]!!.jsonPrimitive.boolean)
        assertTrue(events.any { it is TurnEvent.ArtifactCreated })

        val batchDel = exec("delegate_task", """{"tasks":[{"goal":"Audit UI","role":"UI"},{"goal":"Audit DB","role":"DB"}]}""")
        assertEquals(2, batchDel["count"]!!.jsonPrimitive.int)

        // 5. Cron script watch skips unchanged output with SILENT status
        val watchJob = CronJob(
            profileName = "default",
            name = "Script Watch",
            cronExpression = "*/15 * * * *",
            prompt = "Summarize change",
            monitorScript = "check.sh",
            nextRunAt = 1000L,
        )
        store.upsertJob(watchJob)
        var agentInvocations = 0
        val cronRunner = CronRunner(
            cronStore = store,
            executeNoAgentScript = { "PRICE=99" },
            executeJobAgent = { _, _ -> agentInvocations++; "cron-sess" to "Price changed to 99" },
        )
        val firstRun = cronRunner.executeSingleJob(store.getJob(watchJob.id)!!, nowMs = 2000L, isScheduledSweep = true)
        assertEquals("SUCCEEDED", firstRun.status)
        assertEquals(1, agentInvocations)

        val secondRun = cronRunner.executeSingleJob(store.getJob(watchJob.id)!!, nowMs = 3000L, isScheduledSweep = true)
        assertEquals("SILENT", secondRun.status)
        assertEquals(1, agentInvocations) // Zero LLM calls when unchanged!

        // 6. Slash commands `/brief` & `/rules`
        val agent = AIAgent(scope, cfg, { "k" }, store, store, registry, skills, ApprovalGate())
        val slashCtx = SlashCommandContext("s-cross", scope, cfg, pm, store, store, skills, registry, ApprovalGate(), agent)
        val ruleOut = SlashCommandRegistry.execute("/rules add ASK rm -rf", slashCtx) as SlashCommandOutcome.Output
        assertTrue(ruleOut.markdown.contains("Saved standing rule"))
        val briefOut = SlashCommandRegistry.execute("/brief", slashCtx) as SlashCommandOutcome.Output
        assertTrue(briefOut.markdown.contains("Hermes v2"))
    }
}
