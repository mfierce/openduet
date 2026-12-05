package com.hermes.android.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hermes.android.app.runtime.HermesAppRuntime
import com.hermes.android.app.runtime.HermesUiState
import com.hermes.android.app.ui.components.GroupedSection
import com.hermes.android.app.ui.components.SectionHeader
import com.hermes.android.app.ui.components.SectionRowDivider
import com.hermes.android.app.ui.components.SurfaceTopBar
import com.hermes.android.app.ui.theme.HermesColors
import com.hermes.android.core.skills.SkillEntry
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KnowledgeScreen(
    state: HermesUiState,
    runtime: HermesAppRuntime,
    initialTab: Int = 0,
    onOpenDrawer: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = HermesColors
    val scope = rememberCoroutineScope()
    var tabIndex by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 5)) }
    val tabs = listOf("Skills", "Goals & Kanban", "MEMORY.md", "USER.md", "SOUL.md", "Workspace")

    var showCreateSkill by remember { mutableStateOf(false) }
    var showCreateGoal by remember { mutableStateOf(false) }
    var showCreateCard by remember { mutableStateOf(false) }
    var viewingSkill by remember { mutableStateOf<SkillEntry?>(null) }
    var previewFile by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(modifier = modifier.fillMaxSize().background(p.background)) {
        SurfaceTopBar(onOpenDrawer = onOpenDrawer, title = "Knowledge")

        // Pill segmented strip: nothing is ever clipped mid-label, and the active tab
        // carries its weight by fill rather than by an underline that floats off-screen.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 12.dp),
        ) {
            tabs.forEachIndexed { idx, label ->
                val selected = tabIndex == idx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) p.primaryText else p.secondaryBg)
                        .clickable { tabIndex = idx }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                ) {
                    Text(
                        label,
                        fontSize = 13.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) p.background else p.secondaryText,
                        maxLines = 1,
                    )
                }
            }
        }

        when (tabIndex) {
            0 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SectionHeader("Installed Skills (${state.skills.size})")
                            Button(
                                onClick = { showCreateSkill = true },
                                colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("New Skill", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    item {
                        GroupedSection {
                            if (state.skills.isEmpty()) {
                                Text(
                                    "No skills installed. Skills are reusable instruction packs the agent loads on demand.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.secondaryText,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                            state.skills.forEachIndexed { idx, skill ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewingSkill = skill }
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                skill.meta.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                                color = p.primaryText,
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                skill.meta.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = p.accent,
                                            )
                                        }
                                        Text(
                                            skill.meta.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = p.secondaryText,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    IconButton(onClick = { scope.launch { runtime.deleteSkill(skill.meta.name) } }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete skill", tint = p.danger, modifier = Modifier.size(18.dp))
                                    }
                                }
                                if (idx < state.skills.lastIndex) SectionRowDivider()
                            }
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SectionHeader("Goals & Projects (${state.projects.size})")
                            Button(
                                onClick = { showCreateGoal = true },
                                colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("New Goal", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        GroupedSection {
                            if (state.projects.isEmpty()) {
                                Text(
                                    "No goals tracked yet. Create one here or ask Hermes to manage a project.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.secondaryText,
                                    modifier = Modifier.padding(16.dp),
                                )
                            } else {
                                state.projects.forEachIndexed { idx, proj ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${proj.name} • ${proj.status.uppercase()}", style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                                            Text(proj.goal, style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
                                        }
                                        if (proj.status != "completed") {
                                            TextButton(onClick = { runtime.upsertProject(proj.name, proj.goal, "completed", proj.id) }) {
                                                Text("Done", color = p.success)
                                            }
                                        }
                                        IconButton(onClick = { runtime.deleteProject(proj.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete goal", tint = p.danger, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    if (idx < state.projects.lastIndex) SectionRowDivider()
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SectionHeader("Kanban Board (${state.kanbanCards.size})")
                            Button(
                                onClick = { showCreateCard = true },
                                colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add Card", color = Color.White, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        GroupedSection {
                            if (state.kanbanCards.isEmpty()) {
                                Text(
                                    "Kanban board is empty. Cards added via `kanban_manage` or here stay synced in SQLite.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = p.secondaryText,
                                    modifier = Modifier.padding(16.dp),
                                )
                            } else {
                                val order = listOf("backlog", "todo", "doing", "done")
                                state.kanbanCards.forEachIndexed { idx, card ->
                                    val nextCol = order.getOrNull((order.indexOf(card.column) + 1).coerceAtMost(order.lastIndex)) ?: "done"
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(card.title, style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                                            Text(
                                                "[${card.column}] • ${card.priority}" + if (card.description.isNotBlank()) " — ${card.description}" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = p.accent,
                                            )
                                        }
                                        if (card.column != "done") {
                                            TextButton(onClick = { runtime.moveKanbanCard(card, nextCol) }) {
                                                Text("→ $nextCol", color = p.accent, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        IconButton(onClick = { runtime.deleteKanbanCard(card.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete card", tint = p.danger, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    if (idx < state.kanbanCards.lastIndex) SectionRowDivider()
                                }
                            }
                        }
                    }
                }
            }

            2 -> MarkdownEditorPane(
                title = "MEMORY.md (Frozen at Session Start)",
                initialText = state.memoryText,
                charLimit = state.config.memoryCharLimit,
                onSave = { runtime.saveMarkdownFile("MEMORY", it) },
            )

            3 -> MarkdownEditorPane(
                title = "USER.md (User Profile)",
                initialText = state.userText,
                charLimit = state.config.userCharLimit,
                onSave = { runtime.saveMarkdownFile("USER", it) },
            )

            4 -> MarkdownEditorPane(
                title = "SOUL.md (Agent Identity)",
                initialText = state.soulText,
                charLimit = 20_000,
                onSave = { runtime.saveMarkdownFile("SOUL", it) },
            )

            5 -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    item {
                        SectionHeader("On-Device Workspace Files (${state.workspaceFiles.size})")
                        GroupedSection {
                            if (state.workspaceFiles.isEmpty()) {
                                Text("Workspace is empty.", style = MaterialTheme.typography.bodySmall, color = p.secondaryText, modifier = Modifier.padding(16.dp))
                            } else {
                                state.workspaceFiles.forEachIndexed { idx, wf ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable(enabled = !wf.isDirectory) {
                                                scope.launch {
                                                    previewFile = wf.relativePath to runtime.readWorkspaceFile(wf.relativePath)
                                                }
                                            }
                                            .padding(horizontal = 16.dp, vertical = 11.dp),
                                    ) {
                                        Icon(
                                            if (wf.isDirectory) Icons.Rounded.Folder else Icons.Rounded.Description,
                                            contentDescription = null,
                                            tint = if (wf.isDirectory) p.accent else p.secondaryText,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            wf.relativePath,
                                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                            color = p.primaryText,
                                            modifier = Modifier.weight(1f),
                                        )
                                        if (!wf.isDirectory) {
                                            Text("${wf.sizeBytes} B", style = MaterialTheme.typography.labelSmall, color = p.tertiaryText)
                                            IconButton(
                                                onClick = { runtime.deleteWorkspaceFile(wf.relativePath) },
                                                modifier = Modifier.size(30.dp),
                                            ) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete file", tint = p.danger, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                    if (idx < state.workspaceFiles.lastIndex) SectionRowDivider()
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader("Recent File Checkpoints (${state.checkpoints.size})")
                        GroupedSection {
                            if (state.checkpoints.isEmpty()) {
                                Text("No checkpoints yet — created automatically before edits.", style = MaterialTheme.typography.bodySmall, color = p.secondaryText, modifier = Modifier.padding(16.dp))
                            } else {
                                state.checkpoints.forEachIndexed { idx, cp ->
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(cp.relativePath, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), color = p.primaryText)
                                            Text("id=${cp.id} • ${cp.toolName}", style = MaterialTheme.typography.labelSmall, color = p.secondaryText)
                                        }
                                        TextButton(onClick = { runtime.rollbackCheckpoint(cp.id) }) {
                                            Icon(Icons.Rounded.Restore, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Rollback")
                                        }
                                    }
                                    if (idx < state.checkpoints.lastIndex) SectionRowDivider()
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateGoal) {
        var name by remember { mutableStateOf("") }
        var goal by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateGoal = false },
            containerColor = p.cardBg,
            title = { Text("New Goal / Project", color = p.primaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Project Name") }, singleLine = true)
                    OutlinedTextField(value = goal, onValueChange = { goal = it }, label = { Text("Outcome / Milestone") }, minLines = 2, maxLines = 4)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (name.isNotBlank() && goal.isNotBlank()) {
                            runtime.upsertProject(name, goal)
                            showCreateGoal = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                ) { Text("Save Goal", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showCreateGoal = false }) { Text("Cancel") } }
        )
    }

    if (showCreateCard) {
        var title by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateCard = false },
            containerColor = p.cardBg,
            title = { Text("Add Kanban Card", color = p.primaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") }, singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Optional Note") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            runtime.addKanbanCard(title = title, column = "todo", note = note)
                            showCreateCard = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                ) { Text("Add Card", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showCreateCard = false }) { Text("Cancel") } }
        )
    }

    if (showCreateSkill) {
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("general") }
        var desc by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        var errorMsg by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCreateSkill = false },
            containerColor = p.cardBg,
            title = { Text("Create Reusable Skill", color = p.primaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Slug (e.g. daily-triage)") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Short description") }, singleLine = true)
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("SKILL.md Markdown body") }, minLines = 4, maxLines = 8)
                    if (errorMsg != null) {
                        Text(errorMsg!!, style = MaterialTheme.typography.bodySmall, color = p.danger)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            val res = runtime.createOrUpdateSkill(name, desc, category, body)
                            if (res.isSuccess) showCreateSkill = false
                            else errorMsg = res.exceptionOrNull()?.message ?: "Failed to create skill"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                ) {
                    Text("Save Skill", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateSkill = false }) { Text("Cancel") }
            }
        )
    }

    viewingSkill?.let { sk ->
        ModalBottomSheet(onDismissRequest = { viewingSkill = null }, containerColor = p.cardBg) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(sk.meta.name, style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace), color = p.primaryText)
                Text("${sk.meta.category} • v${sk.meta.version}", style = MaterialTheme.typography.labelSmall, color = p.accent)
                Text(sk.meta.description, style = MaterialTheme.typography.bodyMedium, color = p.secondaryText)
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.toolBg).padding(14.dp)
                ) {
                    Text(sk.body, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), color = p.primaryText)
                }
            }
        }
    }

    previewFile?.let { (path, content) ->
        ModalBottomSheet(onDismissRequest = { previewFile = null }, containerColor = p.cardBg) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(path, style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace), color = p.primaryText)
                Box(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(p.codeBlockBg).padding(14.dp)
                ) {
                    Text(content, style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace), color = p.codeBlockText)
                }
            }
        }
    }
}

@Composable
private fun MarkdownEditorPane(
    title: String,
    initialText: String,
    charLimit: Int,
    onSave: suspend (String) -> Result<Unit>,
) {
    val p = HermesColors
    val scope = rememberCoroutineScope()
    var text by remember(initialText) { mutableStateOf(initialText) }
    var status by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = p.secondaryText)
            Text(
                "${text.length}/$charLimit chars",
                style = MaterialTheme.typography.labelSmall,
                color = if (text.length > charLimit) p.danger else p.tertiaryText,
            )
        }
        OutlinedTextField(
            value = text,
            onValueChange = { text = it; status = null },
            modifier = Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(14.dp),
            textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
        )
        if (status != null) {
            Text(status!!, style = MaterialTheme.typography.bodySmall, color = p.accent)
        }
        Button(
            onClick = {
                if (saving) return@Button
                saving = true
                scope.launch {
                    val res = onSave(text)
                    status = if (res.isSuccess) "Saved & security-verified."
                    else "Blocked: ${res.exceptionOrNull()?.message}"
                    saving = false
                }
            },
            enabled = !saving && text.length <= charLimit,
            colors = ButtonDefaults.buttonColors(containerColor = p.accent),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (saving) "Saving…" else "Save Changes", color = Color.White)
        }
    }
}
