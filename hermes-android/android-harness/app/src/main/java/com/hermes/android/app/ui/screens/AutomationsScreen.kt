package com.hermes.android.app.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.hermes.android.app.runtime.HermesAppRuntime
import com.hermes.android.app.runtime.HermesUiState
import com.hermes.android.app.ui.components.EditorialMarkdownText
import com.hermes.android.app.ui.components.GroupedSection
import com.hermes.android.app.ui.components.SectionHeader
import com.hermes.android.app.ui.components.SectionRowDivider
import com.hermes.android.app.ui.components.SurfaceTopBar
import com.hermes.android.app.ui.components.StatusDot
import com.hermes.android.app.ui.theme.HermesColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AutomationsScreen(
    state: HermesUiState,
    runtime: HermesAppRuntime,
    onOpenDrawer: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val p = HermesColors
    var showCreate by remember { mutableStateOf(false) }
    val fmt = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    Column(modifier = modifier.fillMaxSize().background(p.background)) {
        SurfaceTopBar(onOpenDrawer = onOpenDrawer, title = "Automations")

        // A nested Scaffold drew its FAB ~150px left of its real touch target, so the button is
        // placed directly in a Box instead: what you see is exactly what you can tap.
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, top = 4.dp, end = 16.dp, bottom = 132.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                item {
                    Text(
                        "Scheduled agent runs that execute on this device, even when the app is closed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = p.secondaryText,
                    )
                }

            if (state.automationSuggestions.isNotEmpty()) {
                item {
                    SectionHeader("Suggested Routines & Watches (${state.automationSuggestions.size})")
                    GroupedSection {
                        state.automationSuggestions.forEachIndexed { idx, sug ->
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(sug.title, style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                                Text(
                                    sug.cronExpression + if (sug.monitorUrl.isNotBlank()) " · watch: ${sug.monitorUrl}" else "",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = p.accent,
                                )
                                Text(sug.description, style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { runtime.acceptAutomationSuggestion(sug) },
                                        colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    ) {
                                        Text("Accept", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                    }
                                    TextButton(onClick = { runtime.dismissAutomationSuggestion(sug.id) }) {
                                        Text("Dismiss", color = p.secondaryText, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            if (idx < state.automationSuggestions.lastIndex) SectionRowDivider()
                        }
                    }
                }
            }

            item {
                SectionHeader("Scheduled Jobs (${state.cronJobs.size})")
                GroupedSection {
                    if (state.cronJobs.isEmpty()) {
                        Text(
                            "No cron jobs yet. Tap + to schedule a daily brief, workspace audit, or web monitor.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.secondaryText,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        state.cronJobs.forEachIndexed { idx, job ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(job.name, style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                                    Text(
                                        "${job.cronExpression} • next: ${if (job.nextRunAt > 0) fmt.format(Date(job.nextRunAt)) else "—"}" +
                                            if (job.monitorUrl.isNotBlank()) " • watching URL" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = p.accent,
                                    )
                                    Text(
                                        job.prompt,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = p.secondaryText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(onClick = { runtime.runCronJobNow(job.id) }) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Run now", tint = p.accent)
                                }
                                Switch(
                                    checked = job.enabled,
                                    onCheckedChange = { runtime.toggleCronJob(job.id, it) },
                                )
                                IconButton(onClick = { runtime.deleteCronJob(job.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = p.danger, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (idx < state.cronJobs.lastIndex) SectionRowDivider()
                        }
                    }
                }
            }

            item {
                SectionHeader("Execution Inbox & Run History (${state.cronRuns.size})")
                GroupedSection {
                    if (state.cronRuns.isEmpty()) {
                        Text(
                            "No completed runs recorded yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = p.secondaryText,
                            modifier = Modifier.padding(16.dp),
                        )
                    } else {
                        state.cronRuns.forEachIndexed { idx, run ->
                            val dot = when (run.status) {
                                "SUCCEEDED" -> p.success
                                "BLOCKED", "FAILED" -> p.danger
                                else -> p.warning
                            }
                            Row(
                                verticalAlignment = Alignment.Top,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Box(modifier = Modifier.padding(top = 5.dp)) { StatusDot(dot, 8) }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${run.jobName} • ${run.status}", style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                                    Text(fmt.format(Date(run.startedAt)), style = MaterialTheme.typography.labelSmall, color = p.tertiaryText)
                                    Spacer(Modifier.height(4.dp))
                                    EditorialMarkdownText(
                                        markdown = run.summary,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                            if (idx < state.cronRuns.lastIndex) SectionRowDivider()
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showCreate = true },
            containerColor = p.fabAccent,
            contentColor = p.fabText,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "New Scheduled Job")
        }
    }
    }

    if (showCreate) {
        var name by remember { mutableStateOf("Morning Brief") }
        var cronExpr by remember { mutableStateOf("0 9 * * *") }
        var monitorUrl by remember { mutableStateOf("") }
        var prompt by remember { mutableStateOf("Check my workspace tasks and summarize key priorities for today.") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCreate = false },
            containerColor = p.cardBg,
            title = { Text("New Scheduled Automation", color = p.primaryText) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Job Name") }, singleLine = true)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("*/15 * * * *" to "Every 15m", "0 * * * *" to "Hourly", "0 9 * * *" to "Daily 9am", "0 9 * * 1-5" to "Weekdays 9am").forEach { (expr, label) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(p.secondaryBg)
                                    .clickable { cronExpr = expr }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = p.accent)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = cronExpr,
                        onValueChange = { cronExpr = it },
                        label = { Text("5-field Cron Expression") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    )
                    OutlinedTextField(
                        value = monitorUrl,
                        onValueChange = { monitorUrl = it },
                        label = { Text("Watch URL for changes (optional)") },
                        placeholder = { Text("https://example.com/pricing") },
                        singleLine = true,
                    )
                    OutlinedTextField(value = prompt, onValueChange = { prompt = it }, label = { Text("Agent Prompt") }, minLines = 3, maxLines = 6)
                    if (error != null) {
                        Text(error!!, style = MaterialTheme.typography.bodySmall, color = p.danger)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val res = runtime.createCronJob(name, cronExpr, prompt, monitorUrl)
                        if (res.isSuccess) showCreate = false
                        else error = res.exceptionOrNull()?.message ?: "Invalid cron job"
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                ) {
                    Text("Create Job", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreate = false }) { Text("Cancel") }
            }
        )
    }
}
