package com.hermes.android.core

import com.hermes.android.core.approval.ApprovalGate
import com.hermes.android.core.approval.ApprovalMode
import com.hermes.android.core.persistence.InMemorySessionStore
import com.hermes.android.core.prompt.PromptBuilder
import com.hermes.android.core.scope.HermesConfig
import com.hermes.android.core.scope.ProfileManager
import com.hermes.android.core.skills.SkillManager
import com.hermes.android.core.tools.BuiltInTools
import com.hermes.android.core.tools.CheckpointManager
import com.hermes.android.core.tools.JvmShellTerminalBackend
import com.hermes.android.core.tools.NoOpBrowserBackend
import com.hermes.android.core.tools.ToolExecutionContext
import com.hermes.android.core.tools.ToolRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ExtraToolsTest {

    @get:Rule
    val tmpFolder = TemporaryFolder()

    private val json = Json { ignoreUnknownKeys = true }

    private class Fixture(
        val scope: com.hermes.android.core.scope.ProfileScope,
        val ctx: ToolExecutionContext,
        val registry: ToolRegistry,
    )

    private fun fixture(): Fixture {
        val home = tmpFolder.newFolder("home-" + System.nanoTime())
        val scope = ProfileManager(home).getScope("default")
        val cfg = HermesConfig(providerId = "custom", baseUrl = "http://127.0.0.1:9/v1", model = "test", streamResponses = true)
        val store = InMemorySessionStore()
        val skills = SkillManager(scope.skillsDir)
        val registry = ToolRegistry().apply { registerAll(BuiltInTools.all()) }
        val promptBuilder = PromptBuilder(scope, cfg, skills)
        val ctx = ToolExecutionContext(
            sessionId = "test-session",
            scope = scope,
            config = cfg,
            sessionStore = store,
            cronJobStore = store,
            skillManager = skills,
            memoryStore = promptBuilder.memoryStore(),
            userStore = promptBuilder.userStore(),
            checkpointManager = CheckpointManager(scope, store),
            terminalBackend = JvmShellTerminalBackend(),
            browserBackend = NoOpBrowserBackend,
            approvalGate = ApprovalGate(mode = ApprovalMode.SMART),
            toolDirectory = registry.listEnabled(cfg.enabledToolsets).map { it.name to it.description },
        )
        return Fixture(scope, ctx, registry)
    }

    private fun run(f: Fixture, name: String, args: String): JsonObject {
        val tool = f.registry.get(name) ?: error("tool $name is not registered")
        return runBlocking { json.parseToJsonElement(tool.execute(json.parseToJsonElement(args).jsonObject, f.ctx)).jsonObject }
    }

    @Test
    fun everyAdvertisedToolsetHasBackingTools() {
        val f = fixture()
        val expected = listOf(
            "core", "files", "terminal", "code_execution", "git", "web", "browser", "vision",
            "memory", "skills", "sessions", "delegation", "cron", "kanban", "catalog",
            // "android" is registered by the :app module (device tools), so it is intentionally absent here.
        )
        for (set in expected) {
            val count = f.registry.listAll().count { it.toolset == set }
            assertTrue("toolset '$set' has no tools", count > 0)
        }
    }

    @Test
    fun codeExecRunsJavascriptWithWorkspaceHelpers() {
        val f = fixture()
        File(f.scope.workspaceDir, "note.txt").writeText("hello from disk", Charsets.UTF_8)
        val out = run(f, "code_exec", """{"code":"var t = readFile('note.txt'); writeFile('out.txt', t + '!'); print(t); print(6*7); t.length"}""")
        assertTrue(out.toString(), out["ok"]!!.jsonPrimitive.boolean)
        assertEquals("15", out["result"]!!.jsonPrimitive.content)
        assertTrue(out["stdout"]!!.jsonPrimitive.content.contains("42"))
        assertEquals("hello from disk!", File(f.scope.workspaceDir, "out.txt").readText(Charsets.UTF_8))

        val escaped = run(f, "code_exec", """{"code":"readFile('../../etc/passwd')"}""")
        assertFalse(escaped["ok"]!!.jsonPrimitive.boolean)

        val iife = run(f, "code_exec", """{"code":"(() => { console.log('inside'); return [1,2,3].map(n => n*n).join('-') })()"}""")
        assertEquals("1-4-9", iife["result"]!!.jsonPrimitive.content)
        assertTrue(iife["stdout"]!!.jsonPrimitive.content.contains("inside"))

        val implicitIife = run(f, "code_exec", """{"code":"() => { return 7 * 6 }"}""")
        assertEquals("42", implicitIife["result"]!!.jsonPrimitive.content)

        val loop = run(f, "code_exec", """{"code":"while(true){}","timeout_seconds":2}""")
        assertFalse(loop["ok"]!!.jsonPrimitive.boolean)
    }

    @Test
    fun gitToolsetInitialisesCommitsAndDiffs() {
        val f = fixture()
        File(f.scope.workspaceDir, "app.py").writeText("print(1)\n", Charsets.UTF_8)

        val init = run(f, "git_init", "{}")
        assertTrue(init.toString(), init["ok"]!!.jsonPrimitive.boolean)

        val commit = run(f, "git_commit", """{"message":"first commit"}""")
        assertTrue(commit.toString(), commit["ok"]!!.jsonPrimitive.boolean)

        val clean = run(f, "git_status", "{}")
        assertTrue(clean.toString(), clean["clean"]!!.jsonPrimitive.boolean)

        File(f.scope.workspaceDir, "app.py").writeText("print(2)\n", Charsets.UTF_8)
        val dirty = run(f, "git_status", "{}")
        assertEquals(1, dirty["modified"]!!.jsonArray.size)

        val diff = run(f, "git_diff", "{}")
        assertTrue(diff.toString(), diff["patch"]?.jsonPrimitive?.content?.contains("+print(2)") == true)

        val log = run(f, "git_log", """{"max_count":5}""")
        assertEquals(1, log["commits"]!!.jsonArray.size)
    }

    @Test
    fun kanbanBoardPersistsAcrossCalls() {
        val f = fixture()
        val added = run(f, "kanban_manage", """{"action":"add","title":"Ship v2","column":"doing"}""")
        val card = added["columns"]!!.jsonObject["doing"]!!.jsonArray[0].jsonObject
        val id = card["id"]!!.jsonPrimitive.content

        val moved = run(f, "kanban_manage", """{"action":"move","id":"$id","column":"done"}""")
        assertEquals(1, moved["columns"]!!.jsonObject["done"]!!.jsonArray.size)

        val listed = run(f, "kanban_manage", """{"action":"list"}""")
        assertEquals(1, listed["total"]!!.jsonPrimitive.int)

        val deleted = run(f, "kanban_manage", """{"action":"delete","id":"$id"}""")
        assertEquals(0, deleted["total"]!!.jsonPrimitive.int)
    }

    @Test
    fun visionAnalyzeReadsRealPngDimensions() {
        val f = fixture()
        val png = ByteArray(64)
        val sig = intArrayOf(0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
        sig.forEachIndexed { i, v -> png[i] = v.toByte() }
        // 640 x 480 big-endian in the IHDR chunk
        png[16] = 0; png[17] = 0; png[18] = 0x02; png[19] = 0x80.toByte()
        png[20] = 0; png[21] = 0; png[22] = 0x01; png[23] = 0xE0.toByte()
        File(f.scope.workspaceDir, "shot.png").writeBytes(png)

        val out = run(f, "vision_analyze", """{"path":"shot.png"}""")
        assertTrue(out.toString(), out["ok"]!!.jsonPrimitive.boolean)
        assertEquals(640, out["width"]!!.jsonPrimitive.int)
        assertEquals(480, out["height"]!!.jsonPrimitive.int)
        assertEquals("PNG", out["format"]!!.jsonPrimitive.content)
    }

    @Test
    fun catalogSearchFindsToolsAndSkills() {
        val f = fixture()
        f.ctx.skillManager.createSkill(
            name = "release-checklist",
            description = "Steps to publish the APK",
            body = "# Release\nBump version then build.",
        ).getOrThrow()

        val gitHit = run(f, "catalog_search", """{"query":"git"}""")
        val names = gitHit["results"]!!.jsonArray.map { it.jsonObject["name"]!!.jsonPrimitive.content }
        assertTrue(names.toString(), names.contains("git_commit"))

        val skillHit = run(f, "catalog_search", """{"query":"release"}""")
        val kinds = skillHit["results"]!!.jsonArray.map { it.jsonObject["kind"]!!.jsonPrimitive.content }
        assertTrue(kinds.toString(), kinds.contains("skill"))
    }
}