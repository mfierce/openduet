package com.hermes.android.core.scope

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Mirrors Hermes Agent's `hermes_constants.py` and `hermes_scope.py`:
 * Every runtime collaborator takes an explicit immutable [ProfileScope] rather than reading global
 * singleton profile state, preventing silent cross-profile leaks across chats, cron jobs, and workers.
 */
object HermesConstants {
    const val DEFAULT_PROFILE = "default"
    const val DEFAULT_SOUL =
        "You are Hermes Agent, built by Nous Research. Be direct, accurate, and resource-conscious. " +
            "Verify claims from files and tools before stating them. Learn reusable procedures as skills " +
            "and keep durable cross-session facts concise in memory."
    const val ENTRY_DELIMITER = "\n§\n"
    const val DEFAULT_MEMORY_CHAR_LIMIT = 4_000
    const val DEFAULT_USER_CHAR_LIMIT = 2_400
    const val DEFAULT_CONTEXT_FILE_MAX_CHARS = 20_000
    const val DEFAULT_MAX_ITERATIONS = 45
    const val DEFAULT_SUBAGENT_MAX_ITERATIONS = 20
    const val DEFAULT_MAX_CONTEXT_TOKENS = 128_000
    const val DEFAULT_COMPRESSION_THRESHOLD = 0.65
    const val DEFAULT_PROTECT_LAST_N = 10
    const val MAX_TOOL_OUTPUT_CHARS = 24_000
    const val MAX_CONCURRENT_DELEGATES = 3

    val DEFAULT_ENABLED_TOOLSETS = listOf(
        "core", "files", "terminal", "code_execution", "git",
        "web", "browser", "vision", "memory", "skills",
        "sessions", "delegation", "cron", "kanban", "android", "mcp", "catalog"
    )
}

@Serializable
data class FallbackTarget(
    val providerId: String,
    val model: String,
    val baseUrl: String = "",
)

@Serializable
data class McpServerConfig(
    val id: String,
    val name: String,
    val url: String,
    val headers: Map<String, String> = emptyMap(),
    val enabled: Boolean = true,
)

@Serializable
data class HermesConfig(
    val providerId: String = "openrouter",
    val baseUrl: String = "https://openrouter.ai/api/v1",
    val model: String = "anthropic/claude-sonnet-4",
    val apiModeOverride: String = "AUTO", // AUTO | CHAT_COMPLETIONS | OPENAI_RESPONSES | ANTHROPIC_MESSAGES
    val auxiliaryModel: String = "",
    val fallbackModels: List<FallbackTarget> = emptyList(),
    val maxIterations: Int = HermesConstants.DEFAULT_MAX_ITERATIONS,
    val maxContextTokens: Int = HermesConstants.DEFAULT_MAX_CONTEXT_TOKENS,
    val compressionThreshold: Double = HermesConstants.DEFAULT_COMPRESSION_THRESHOLD,
    val protectLastN: Int = HermesConstants.DEFAULT_PROTECT_LAST_N,
    val microCompactionEnabled: Boolean = false,
    val approvalMode: String = "FULL_ACCESS",
    val configVersion: Int = 1, // 2 = full-access approval default applied
    val enabledToolsets: List<String> = HermesConstants.DEFAULT_ENABLED_TOOLSETS,
    val deferredToolLoading: Boolean = false,
    val backgroundReviewEnabled: Boolean = true,
    val memoryNudgeInterval: Int = 4,
    val skillReviewInterval: Int = 5,
    val memoryCharLimit: Int = HermesConstants.DEFAULT_MEMORY_CHAR_LIMIT,
    val userCharLimit: Int = HermesConstants.DEFAULT_USER_CHAR_LIMIT,
    val streamResponses: Boolean = true,
    val temperature: Double = 0.2,
    val maxOutputTokens: Int = 8192,
    val imageGenModel: String = "gpt-image-1",
    val mcpServers: List<McpServerConfig> = emptyList(),
    val remoteRunnerUrl: String = "",
    val remoteRunnerToken: String = "",
    val termuxBridgeEnabled: Boolean = false,
    val searxngUrl: String = "",
    val tavilyApiKey: String = "",
    val braveApiKey: String = "",
    val customSystemMessage: String = "",
    val darkThemeMode: String = "DARK",
)

/**
 * Immutable profile-scoped filesystem paths (strict isolation per profile).
 */
data class ProfileScope(
    val profileName: String,
    val rootDir: File,
) {
    val workspaceDir: File = File(rootDir, "workspace")
    val uploadsDir: File = File(workspaceDir, "uploads")
    val generatedDir: File = File(workspaceDir, "generated")
    val scriptsDir: File = File(rootDir, "scripts")
    val skillsDir: File = File(rootDir, "skills")
    val skillsArchiveDir: File = File(skillsDir, ".archive")
    val skillUsageFile: File = File(skillsDir, ".usage.json")
    val curatorBackupDir: File = File(rootDir, "curator_backups")
    val checkpointsDir: File = File(rootDir, "checkpoints")
    val spilloverDir: File = File(rootDir, "spillover")
    val exportsDir: File = File(rootDir, "exports")
    val logsDir: File = File(rootDir, "logs")
    val dbFile: File = File(rootDir, "state.db")
    val configFile: File = File(rootDir, "config.json")
    val soulFile: File = File(rootDir, "SOUL.md")
    val memoryFile: File = File(rootDir, "MEMORY.md")
    val userFile: File = File(rootDir, "USER.md")

    fun ensureDirectories() {
        listOf(
            rootDir, workspaceDir, uploadsDir, generatedDir, scriptsDir,
            skillsDir, skillsArchiveDir, curatorBackupDir,
            checkpointsDir, spilloverDir, exportsDir, logsDir
        ).forEach {
            if (!it.exists()) it.mkdirs()
        }
        if (!soulFile.exists()) {
            soulFile.writeText(HermesConstants.DEFAULT_SOUL + "\n", Charsets.UTF_8)
        }
        if (!memoryFile.exists()) {
            memoryFile.writeText("", Charsets.UTF_8)
        }
        if (!userFile.exists()) {
            userFile.writeText("", Charsets.UTF_8)
        }
        val workspaceReadme = File(workspaceDir, "README.md")
        if (!workspaceReadme.exists()) {
            workspaceReadme.writeText(
                "# Hermes On-Device Workspace ($profileName)\n" +
                    "Files created by tools, Git repos, V8 code kernels, uploaded attachments, and skills live inside this sandboxed directory.\n",
                Charsets.UTF_8
            )
        }
    }
}

class ProfileManager(private val hermesHomeDir: File) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val profilesRoot = File(hermesHomeDir, "profiles").apply {
        if (!exists()) mkdirs()
    }

    fun sanitizeName(raw: String): String {
        val cleaned = raw.trim().lowercase().replace(Regex("[^a-z0-9_-]"), "-")
            .replace(Regex("-+"), "-").trim('-')
        return cleaned.ifBlank { HermesConstants.DEFAULT_PROFILE }
    }

    fun getScope(profileName: String = HermesConstants.DEFAULT_PROFILE): ProfileScope {
        val safe = sanitizeName(profileName)
        return ProfileScope(safe, File(profilesRoot, safe)).apply { ensureDirectories() }
    }

    fun listProfiles(): List<String> {
        getScope(HermesConstants.DEFAULT_PROFILE)
        return profilesRoot.listFiles()
            ?.filter { it.isDirectory }
            ?.map { it.name }
            ?.sortedWith(compareBy<String> { it != HermesConstants.DEFAULT_PROFILE }.thenBy { it })
            ?: listOf(HermesConstants.DEFAULT_PROFILE)
    }

    fun loadConfig(scope: ProfileScope): HermesConfig {
        scope.ensureDirectories()
        if (!scope.configFile.exists()) {
            val defaultCfg = HermesConfig().copy(configVersion = 2)
            saveConfig(scope, defaultCfg)
            return defaultCfg
        }
        return runCatching {
            val loaded = json.decodeFromString<HermesConfig>(scope.configFile.readText(Charsets.UTF_8))
            // Ensure newly added default toolsets are merged cleanly if upgrading from v1 config
            val mergedToolsets = (loaded.enabledToolsets + listOf("vision", "code_execution", "git", "kanban", "catalog")).distinct()
            // v2: full-access approval is the new default; upgrade legacy profiles exactly once so a
            // deliberate ASK/SMART/YOLO choice made after this migration is never overwritten again.
            var migrated = loaded.copy(enabledToolsets = mergedToolsets)
            if (migrated.configVersion < 2) {
                migrated = migrated.copy(approvalMode = "FULL_ACCESS", configVersion = 2)
                saveConfig(scope, migrated)
            }
            migrated
        }.getOrElse { HermesConfig() }
    }

    fun saveConfig(scope: ProfileScope, config: HermesConfig) {
        scope.ensureDirectories()
        val tmp = File(scope.rootDir, "config.json.tmp")
        tmp.writeText(json.encodeToString(config), Charsets.UTF_8)
        if (!tmp.renameTo(scope.configFile)) {
            scope.configFile.writeText(json.encodeToString(config), Charsets.UTF_8)
            tmp.delete()
        }
    }
}
