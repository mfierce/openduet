package com.hermes.android.core

import com.hermes.android.core.memory.BackgroundReview
import com.hermes.android.core.memory.MemoryMerge
import com.hermes.android.core.model.Message
import com.hermes.android.core.model.MessageRole
import com.hermes.android.core.prompt.BoundedMarkdownStore
import com.hermes.android.core.scope.HermesConfig
import com.hermes.android.core.scope.ProfileScope
import com.hermes.android.core.skills.SkillManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class BackgroundReviewTest {
    private fun scope(): ProfileScope {
        val root = Files.createTempDirectory("hermes-review").toFile()
        return ProfileScope("default", root).also { it.ensureDirectories() }
    }

    private fun review(
        scope: ProfileScope,
        reply: String,
        config: HermesConfig = HermesConfig(memoryCharLimit = 400, userCharLimit = 400, skillReviewInterval = 5),
    ): BackgroundReview = BackgroundReview(
        scope = scope,
        config = config,
        memory = BoundedMarkdownStore(scope.memoryFile, "MEMORY.md", config.memoryCharLimit),
        user = BoundedMarkdownStore(scope.userFile, "USER.md", config.userCharLimit),
        skills = SkillManager(scope.skillsDir),
        llm = { _, _ -> reply },
    )

    private fun turn(text: String): Message =
        Message(sessionId = "s1", role = MessageRole.USER, content = text)

    @Test
    fun mergeSkipsDuplicatesAndKeepsNewestWithinCap() {
        val existing = "- project uses Compose\n- builds with Gradle"
        val (body, accepted) = MemoryMerge.merge(
            existing,
            listOf("project uses Compose", "the emulator is OpenStore", "release uses R8 minification"),
            70,
        )
        assertEquals(2, accepted.size)
        assertTrue(body.contains("OpenStore"))
        assertTrue(body.contains("R8"))
        assertFalse(body.contains("Compose"))
    }

    @Test
    fun parseReadsMemoryUserAndSkillBullets() {
        val parsed = review(scope(), "NONE").parse(
            listOf(
                "- MEMORY: workspace lives in files/hermes/profiles/default/workspace",
                "* USER: prefers Banglish replies",
                "SKILL: csv-cleanup :: strip trailing commas :: ## Steps 1. run it",
            ).joinToString("\n"),
        )
        assertEquals(1, parsed.memory.size)
        assertEquals("prefers Banglish replies", parsed.user.single())
        assertNotNull(parsed.skill)
        assertEquals("csv-cleanup", parsed.skill!!.first)
    }

    @Test
    fun reviewWritesMemoryAndCreatesSkillOnInterval() = runBlocking {
        val scope = scope()
        val reply = listOf(
            "MEMORY: release builds use R8 minification",
            "USER: works on Windows with Android Studio JBR",
            "SKILL: release-smoke :: verify the release APK boots :: ## Steps 1. install 2. launch",
        ).joinToString("\n")
        val outcome = review(scope, reply).review(listOf(turn("build release")), userTurns = 5)
        assertEquals(1, outcome.memoryAdded.size)
        assertEquals(1, outcome.userAdded.size)
        assertEquals("release-smoke", outcome.skillCreated)
        assertTrue(scope.memoryFile.readText().contains("R8"))
        assertTrue(scope.userFile.readText().contains("JBR"))
        assertNotNull(SkillManager(scope.skillsDir).viewSkill("release-smoke"))
    }

    @Test
    fun reviewIsIdempotentForTheSameFacts() = runBlocking {
        val scope = scope()
        val reply = "MEMORY: emulator AVD is OpenStore"
        review(scope, reply).review(listOf(turn("hi")), userTurns = 4)
        val second = review(scope, reply).review(listOf(turn("hi")), userTurns = 4)
        assertTrue(second.memoryAdded.isEmpty())
        assertEquals(1, scope.memoryFile.readText().lines().count { it.contains("OpenStore") })
    }

    @Test
    fun noneReplyLeavesStoresUntouched() = runBlocking {
        val scope = scope()
        val outcome = review(scope, "NONE").review(listOf(turn("what time is it")), userTurns = 4)
        assertFalse(outcome.changed)
        assertEquals("", scope.memoryFile.readText().trim())
    }
}