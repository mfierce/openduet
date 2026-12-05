package com.hermes.android.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.CircularProgressIndicator
import kotlinx.coroutines.launch
import com.hermes.android.core.provider.ModelListResult
import com.hermes.android.app.runtime.HermesAppRuntime
import com.hermes.android.app.runtime.HermesUiState
import com.hermes.android.app.ui.components.GroupedSection
import com.hermes.android.app.ui.components.SectionHeader
import com.hermes.android.app.ui.components.SectionRowDivider
import com.hermes.android.app.ui.components.SurfaceTopBar
import com.hermes.android.app.ui.theme.HermesColors
import com.hermes.android.core.approval.ApprovalMode
import com.hermes.android.core.provider.ProviderRegistry
import com.hermes.android.core.scope.FallbackTarget
import com.hermes.android.core.scope.HermesConstants

private fun providerShortName(id: String, displayName: String): String = when (id) {
    "local_ollama" -> "Local"
    else -> displayName.substringBefore(" (")
        .removeSuffix(" OpenAI-Compatible")
        .ifBlank { displayName }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: HermesUiState,
    runtime: HermesAppRuntime,
    onOpenDrawer: () -> Unit = {},
    onOpenSkills: () -> Unit = {},
    onOpenMcp: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = HermesColors

    var providerId by remember(state.profileName, state.config.providerId) { mutableStateOf(state.config.providerId) }
    var baseUrl by remember(state.profileName, state.config.baseUrl) { mutableStateOf(state.config.baseUrl) }
    var model by remember(state.profileName, state.config.model) { mutableStateOf(state.config.model) }
    var auxModel by remember(state.profileName, state.config.auxiliaryModel) { mutableStateOf(state.config.auxiliaryModel) }
    var fallbackModelStr by remember(state.profileName, state.config.fallbackModels) {
        mutableStateOf(state.config.fallbackModels.firstOrNull()?.let { "${it.providerId}:${it.model}" }.orEmpty())
    }
    var apiKey by remember(state.profileName, providerId) { mutableStateOf(runtime.getApiKeyFor(providerId)) }
    var showKey by remember { mutableStateOf(false) }
    var fetchedModels by remember(providerId) { mutableStateOf<List<String>>(emptyList()) }
    var fetchStatus by remember(providerId) { mutableStateOf("") }
    var fetching by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    var testOutcome by remember { mutableStateOf<String?>(null) }
    var showTerminal by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showNewProfileDialog by remember { mutableStateOf(false) }
    var showAddMcpDialog by remember { mutableStateOf(false) }
    var showAddRuleDialog by remember { mutableStateOf(false) }
    var showAddSiteCredDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize().background(p.background)) {
        SurfaceTopBar(onOpenDrawer = onOpenDrawer, title = "Settings")

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.weight(1f).fillMaxWidth(),
    ) {

        // Profiles Section
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SectionHeader("Profiles")
                TextButton(onClick = { showNewProfileDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("New Profile")
                }
            }
            GroupedSection {
                state.profiles.forEachIndexed { idx, prof ->
                    val active = prof == state.profileName
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { if (!active) runtime.bindProfile(prof) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                    ) {
                        Text(prof, style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                        if (active) Icon(Icons.Rounded.CheckCircle, contentDescription = "Active", tint = p.accent, modifier = Modifier.size(18.dp))
                    }
                    if (idx < state.profiles.lastIndex) SectionRowDivider()
                }
            }
        }

        // Provider & Models
        item {
            SectionHeader("Provider, API Key & Models")
            GroupedSection {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (prof in ProviderRegistry.profiles) {
                            val selected = prof.id == providerId
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) p.accent.copy(alpha = 0.2f) else p.secondaryBg)
                                    .border(1.dp, if (selected) p.accent else p.border.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .clickable {
                                        providerId = prof.id
                                        baseUrl = prof.defaultBaseUrl
                                        model = prof.defaultModel
                                        apiKey = runtime.getApiKeyFor(prof.id)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = providerShortName(prof.id, prof.displayName),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) p.accent else p.primaryText,
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = baseUrl,
                        onValueChange = { baseUrl = it },
                        label = { Text("Base URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text("API Key (Encrypted Keystore Vault)") },
                        singleLine = true,
                        visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            TextButton(onClick = { showKey = !showKey }) {
                                Text(if (showKey) "Hide" else "Show", style = MaterialTheme.typography.labelSmall)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = {
                            fetching = true
                            fetchStatus = "Fetching models..."
                            scope.launch {
                                when (val r = runtime.fetchModelsFor(baseUrl.trim(), apiKey)) {
                                    is ModelListResult.Success -> {
                                        fetchedModels = r.models
                                        fetchStatus = "Found ${r.models.size} models from ${r.endpoint}"
                                    }
                                    is ModelListResult.Failure -> {
                                        fetchedModels = emptyList()
                                        fetchStatus = "Fetch failed: ${r.message}"
                                    }
                                }
                                fetching = false
                            }
                        },
                        enabled = !fetching && baseUrl.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        if (fetching) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text("Fetch Models from Provider", color = Color.White)
                    }
                    if (fetchStatus.isNotBlank()) {
                        Text(fetchStatus, style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
                    }
                    if (fetchedModels.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            fetchedModels.take(60).forEach { m ->
                                val selected = m == model
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) p.accent.copy(alpha = 0.2f) else p.secondaryBg)
                                        .border(1.dp, if (selected) p.accent else p.border.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                        .clickable { model = m }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(m, style = MaterialTheme.typography.labelSmall, color = if (selected) p.accent else p.primaryText)
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Primary Model ID") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = auxModel,
                        onValueChange = { auxModel = it },
                        label = { Text("Auxiliary Model (compression, optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = fallbackModelStr,
                        onValueChange = { fallbackModelStr = it },
                        label = { Text("Fallback (provider:model, optional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("API Wire Protocol", style = MaterialTheme.typography.labelMedium, color = p.secondaryText)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            "AUTO" to "Auto",
                            "CHAT_COMPLETIONS" to "Chat Completions",
                            "OPENAI_RESPONSES" to "OpenAI Responses",
                            "ANTHROPIC_MESSAGES" to "Anthropic Messages",
                        ).forEach { (wireId, wireLabel) ->
                            val activeWire = state.config.apiModeOverride.equals(wireId, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (activeWire) p.accent.copy(alpha = 0.2f) else p.secondaryBg)
                                    .border(1.dp, if (activeWire) p.accent else p.border.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .clickable { runtime.updateProviderAndConfig(state.config.copy(apiModeOverride = wireId)) }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(wireLabel, style = MaterialTheme.typography.labelSmall, color = if (activeWire) p.accent else p.primaryText)
                            }
                        }
                    }
                    if (testOutcome != null) {
                        Text(testOutcome!!, style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                if (testing) return@OutlinedButton
                                testing = true
                                testOutcome = null
                                scope.launch {
                                    val result = runtime.testConnection(
                                        baseUrl = baseUrl.trim(),
                                        apiKey = apiKey,
                                        model = model.trim(),
                                        providerId = providerId,
                                    )
                                    testOutcome = result.fold(
                                        onSuccess = { it.removePrefix("Connected in ").replaceFirstChar { c -> c.uppercase() } },
                                        onFailure = { "Test failed: " + (it.message ?: "unknown error") },
                                    )
                                    testing = false
                                }
                            },
                            enabled = !testing && baseUrl.isNotBlank() && model.isNotBlank(),
                            modifier = Modifier.weight(1f),
                        ) {
                            if (testing) {
                                CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = p.accent)
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(if (testing) "Testing" else "Test", color = p.primaryText)
                        }
                        Button(
                            onClick = {
                                val fbList = fallbackModelStr.trim().takeIf { ':' in it }?.let { raw ->
                                    val parts = raw.split(':', limit = 2)
                                    listOf(FallbackTarget(parts[0].trim(), parts[1].trim()))
                                } ?: emptyList()
                                runtime.updateProviderAndConfig(
                                    state.config.copy(
                                        providerId = providerId,
                                        baseUrl = baseUrl.trim(),
                                        model = model.trim(),
                                        auxiliaryModel = auxModel.trim(),
                                        fallbackModels = fbList,
                                    ),
                                    apiKeyForProvider = apiKey,
                                )
                                testOutcome = "Saved. This profile now uses " + model.trim() + "."
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                            modifier = Modifier.weight(1.4f),
                        ) {
                            Text("Save provider", color = Color.White)
                        }
                    }
                }
            }
        }

        // Approval Mode & Theme
        item {
            SectionHeader("Security & Appearance")
            GroupedSection {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Command & Tool Approval Mode", style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        ApprovalMode.entries.forEach { mode ->
                            val selected = state.config.approvalMode.equals(mode.name, ignoreCase = true)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) p.accent.copy(alpha = 0.2f) else p.secondaryBg)
                                    .border(1.dp, if (selected) p.accent else p.border.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .clickable { runtime.updateProviderAndConfig(state.config.copy(approvalMode = mode.name)) }
                                    .padding(vertical = 8.dp),
                            ) {
                                Text(
                                    if (mode == ApprovalMode.FULL_ACCESS) "FULL" else mode.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (selected) p.accent else p.primaryText,
                                )
                            }
                        }
                    }
                    val approvalHint: String = when (state.config.approvalMode.uppercase()) {
                        "FULL_ACCESS" -> "No prompts at all: every tool, command and path runs immediately."
                        "YOLO" -> "Auto-allows everything except catastrophic shell patterns, which still ask."
                        "SMART" -> "Auto-allows safe workspace edits; shell and risky actions still ask."
                        else -> "Asks before every mutating or side-effecting action."
                    }
                    Text(
                        approvalHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = p.secondaryText,
                    )

                    Text("Appearance Theme", style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        listOf("DARK", "LIGHT", "SYSTEM").forEach { mode ->
                            val selected = state.config.darkThemeMode.equals(mode, ignoreCase = true)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) p.accent.copy(alpha = 0.2f) else p.secondaryBg)
                                    .border(1.dp, if (selected) p.accent else p.border.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                    .clickable { runtime.updateProviderAndConfig(state.config.copy(darkThemeMode = mode)) }
                                    .padding(vertical = 8.dp),
                            ) {
                                Text(mode, style = MaterialTheme.typography.labelMedium, color = if (selected) p.accent else p.primaryText)
                            }
                        }
                    }
                }
            }
        }

        // Background learning (memory + skill review after turns)
        item {
            SectionHeader("Background Learning")
            GroupedSection {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Learn from chat", style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                        Text(
                            "Every ${state.config.memoryNudgeInterval} user turns a side model saves durable facts to MEMORY.md / USER.md. /learn forces a review now.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.secondaryText,
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Switch(
                        checked = state.config.backgroundReviewEnabled,
                        onCheckedChange = { on ->
                            runtime.updateProviderAndConfig(state.config.copy(backgroundReviewEnabled = on))
                        }
                    )
                }
                SectionRowDivider()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Proactive micro-compaction", style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                        Text("Trim oversized older tool outputs automatically before full compaction.", style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
                    }
                    Spacer(Modifier.size(12.dp))
                    Switch(
                        checked = state.config.microCompactionEnabled,
                        onCheckedChange = { on ->
                            runtime.updateProviderAndConfig(state.config.copy(microCompactionEnabled = on))
                        }
                    )
                }
                SectionRowDivider()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Deferred tool loading", style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                        Text("Keep initial prompt compact; load specialized toolsets on demand via catalog_search.", style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
                    }
                    Spacer(Modifier.size(12.dp))
                    Switch(
                        checked = state.config.deferredToolLoading,
                        onCheckedChange = { on ->
                            runtime.updateProviderAndConfig(state.config.copy(deferredToolLoading = on))
                        }
                    )
                }
            }
        }

        // Standing Approval Rules (Open Dot pattern)
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SectionHeader("Standing Approval Rules (${state.standingRules.size})")
                TextButton(onClick = { showAddRuleDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Add Rule")
                }
            }
            GroupedSection {
                if (state.standingRules.isEmpty()) {
                    Text(
                        "No custom standing rules. Add rules like 'ASK on delete' or 'DENY on curl' that override the default approval mode.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.secondaryText,
                        modifier = Modifier.padding(16.dp),
                    )
                } else {
                    state.standingRules.forEachIndexed { idx, rule ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("[${rule.decision}] ${rule.actionPattern}", style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                            }
                            IconButton(onClick = { runtime.deleteStandingRule(rule.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete rule", tint = p.danger, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (idx < state.standingRules.lastIndex) SectionRowDivider()
                    }
                }
            }
        }

        // Encrypted Zero-Knowledge Site Password Vault (Open Dot sign_in)
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SectionHeader("Site Password Vault (${state.siteCredentials.size})")
                TextButton(onClick = { showAddSiteCredDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Save Login")
                }
            }
            GroupedSection {
                if (state.siteCredentials.isEmpty()) {
                    Text(
                        "Encrypted via Android Keystore AES-256-GCM. `browser_sign_in` fills logins directly in WebView so the LLM never sees your password.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.secondaryText,
                        modifier = Modifier.padding(16.dp),
                    )
                } else {
                    state.siteCredentials.forEachIndexed { idx, cred ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(cred.site, style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                                Text("${cred.username} • •••••••• (sealed)", style = MaterialTheme.typography.labelSmall, color = p.secondaryText)
                            }
                            IconButton(onClick = { runtime.deleteSiteCredential(cred.site) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove site login", tint = p.danger, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (idx < state.siteCredentials.lastIndex) SectionRowDivider()
                    }
                }
            }
        }

        // Toolsets toggle table
        item {
            SectionHeader("Enabled Toolsets (${state.enabledTools.size} active tools)")
            GroupedSection {
                HermesConstants.DEFAULT_ENABLED_TOOLSETS.forEachIndexed { idx, ts ->
                    val enabled = ts in state.config.enabledToolsets
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    ) {
                        Text(ts, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace), color = p.primaryText)
                        Switch(
                            checked = enabled,
                            onCheckedChange = { on ->
                                val next = if (on) (state.config.enabledToolsets + ts).distinct()
                                else state.config.enabledToolsets.filterNot { it == ts }
                                runtime.updateProviderAndConfig(state.config.copy(enabledToolsets = next))
                            }
                        )
                    }
                    if (idx < HermesConstants.DEFAULT_ENABLED_TOOLSETS.lastIndex) SectionRowDivider()
                }
            }
        }

        // MCP Streamable HTTP Endpoints
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SectionHeader("MCP Servers (Streamable HTTP)")
                TextButton(onClick = { showAddMcpDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text("Add Server")
                }
            }
            GroupedSection {
                if (state.config.mcpServers.isEmpty()) {
                    Text(
                        "No MCP endpoints configured.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.secondaryText,
                        modifier = Modifier.padding(16.dp),
                    )
                } else {
                    state.config.mcpServers.forEachIndexed { idx, srv ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(srv.name, style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                                Text(srv.url, style = MaterialTheme.typography.labelSmall, color = p.secondaryText)
                                Text(state.mcpStatusByServerId[srv.id] ?: "Connecting...", style = MaterialTheme.typography.labelSmall, color = p.accent)
                            }
                            IconButton(onClick = { runtime.removeMcpServer(srv.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove MCP", tint = p.danger, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (idx < state.config.mcpServers.lastIndex) SectionRowDivider()
                    }
                }
            }
        }

        // Device & app facts
        item {
            SectionHeader("Device & App")
            GroupedSection {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showTerminal = true }
                            .padding(vertical = 4.dp),
                    ) {
                        Icon(Icons.Rounded.Terminal, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Command cell", style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                            Text(
                                "Run /system/bin/sh in this profile's workspace",
                                style = MaterialTheme.typography.labelSmall,
                                color = p.secondaryText,
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = p.tertiaryText, modifier = Modifier.size(18.dp))
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = p.border.copy(alpha = 0.4f))
                    val versionName = remember {
                        runCatching {
                            context.packageManager.getPackageInfo(context.packageName, 0).versionName
                        }.getOrNull().orEmpty()
                    }
                    DiagnosticsLine("App version", versionName.ifBlank { "unknown" })
                    DiagnosticsLine("Active profile", state.profileName)
                    DiagnosticsLine("Provider", ProviderRegistry.byId(state.config.providerId).displayName)
                    DiagnosticsLine("Model", state.config.model)
                    DiagnosticsLine("Backups", "disabled (Android backup opt-out)")
                    DiagnosticsLine("Key storage", "Android Keystore AES-GCM")
                }
            }
        }

        // Always-allowed approval rules & Diagnostics
        item {
            SectionHeader("Harness Diagnostics")
            GroupedSection {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "SQLite: ${state.storeStats.sessionCount} sessions, ${state.storeStats.messageCount} messages, ${state.storeStats.cronJobCount} cron jobs, ${state.storeStats.checkpointCount} checkpoints",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.secondaryText,
                    )
                    Text(
                        "Always-Allow Rules: ${state.alwaysAllowedRules.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.secondaryText,
                    )
                    for (rule in state.alwaysAllowedRules) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(rule.key, style = MaterialTheme.typography.labelSmall, color = p.primaryText, modifier = Modifier.weight(1f))
                            TextButton(onClick = { runtime.removeAlwaysAllowedRule(rule.key) }) { Text("Revoke", color = p.danger) }
                        }
                    }
                }
            }
        }
    }
    }

    if (showNewProfileDialog) {
        var name by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewProfileDialog = false },
            containerColor = p.cardBg,
            title = { Text("Create Isolated Profile", color = p.primaryText) },
            text = {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Profile name (e.g. work)") }, singleLine = true)
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank()) {
                            runtime.createProfile(name)
                            showNewProfileDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                ) { Text("Create", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showNewProfileDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddMcpDialog) {
        var name by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("http://127.0.0.1:8080/mcp") }
        AlertDialog(
            onDismissRequest = { showAddMcpDialog = false },
            containerColor = p.cardBg,
            title = { Text("Add Streamable HTTP MCP Server", color = p.primaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Server Name") }, singleLine = true)
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("MCP Endpoint URL") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (url.isNotBlank()) {
                            runtime.addMcpServer(name, url)
                            showAddMcpDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                ) { Text("Connect", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showAddMcpDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddRuleDialog) {
        var decision by remember { mutableStateOf("ASK") }
        var pattern by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddRuleDialog = false },
            containerColor = p.cardBg,
            title = { Text("Add Standing Approval Rule", color = p.primaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("ASK", "DENY", "ALLOW").forEach { d ->
                            val sel = decision == d
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (sel) p.accent.copy(alpha = 0.2f) else p.secondaryBg)
                                    .border(1.dp, if (sel) p.accent else p.border, RoundedCornerShape(8.dp))
                                    .clickable { decision = d }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(d, style = MaterialTheme.typography.labelMedium, color = if (sel) p.accent else p.primaryText)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = pattern,
                        onValueChange = { pattern = it },
                        label = { Text("When action matches (e.g. file_delete or rm)") },
                        singleLine = true,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (pattern.isNotBlank()) {
                            runtime.addStandingRule(decision, pattern)
                            showAddRuleDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                ) { Text("Save Rule", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showAddRuleDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAddSiteCredDialog) {
        var site by remember { mutableStateOf("") }
        var username by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddSiteCredDialog = false },
            containerColor = p.cardBg,
            title = { Text("Save Encrypted Site Login", color = p.primaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Write-only: encrypted in Android Keystore and typed directly into login forms without entering the model prompt.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.secondaryText,
                    )
                    OutlinedTextField(value = site, onValueChange = { site = it }, label = { Text("Site domain (e.g. github.com)") }, singleLine = true)
                    OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username or Email") }, singleLine = true)
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (site.isNotBlank() && username.isNotBlank() && password.isNotEmpty()) {
                            runtime.saveSiteCredential(site, username, password)
                            showAddSiteCredDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                ) { Text("Encrypt & Save", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showAddSiteCredDialog = false }) { Text("Cancel") } }
        )
    }

    if (showTerminal) {
        TerminalCommandSheet(state = state, runtime = runtime, onDismiss = { showTerminal = false })
    }
}

@Composable
private fun DiagnosticsLine(label: String, value: String) {
    val p = HermesColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
        Text(
            value,
            style = MaterialTheme.typography.labelSmall,
            color = p.primaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 210.dp),
        )
    }
}
