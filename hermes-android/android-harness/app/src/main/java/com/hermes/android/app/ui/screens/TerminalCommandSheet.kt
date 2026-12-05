package com.hermes.android.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.hermes.android.app.runtime.HermesAppRuntime
import com.hermes.android.app.runtime.HermesUiState
import com.hermes.android.app.ui.theme.HermesColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TerminalCommandSheet(
    state: HermesUiState,
    runtime: HermesAppRuntime,
    onDismiss: () -> Unit,
) {
    val p = HermesColors
    var command by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.cardBg) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Command Cell", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close command cell", tint = p.secondaryText)
                }
            }
            Text(
                "Real /system/bin/sh (Toybox), starting in the ${state.profileName} workspace. " +
                    "Android app permissions apply; paths outside workspace are not blocked. " +
                    "Embedded js / node -e is JavaScript evaluation, not full Node.js.",
                style = MaterialTheme.typography.bodySmall,
                color = p.secondaryText,
            )
            OutlinedTextField(
                value = command,
                onValueChange = { command = it },
                label = { Text("Shell command") },
                placeholder = { Text("pwd && ls -la") },
                minLines = 2,
                maxLines = 5,
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                modifier = Modifier.fillMaxWidth(),
            )
            if (state.terminalRunning) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(strokeWidth = 2.dp, color = p.accent, modifier = Modifier.size(20.dp))
                    Text(
                        state.terminalCommand,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = p.secondaryText,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedButton(
                    onClick = { runtime.stopTerminalCommand() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = p.danger),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Stop Command")
                }
            } else {
                Button(
                    onClick = {
                        val next = command.trim()
                        if (next.isNotEmpty()) {
                            runtime.runTerminalCommand(next)
                            command = ""
                        }
                    },
                    enabled = command.isNotBlank() && !state.isRunning,
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        if (state.isRunning) "Wait for active agent" else "Run with Approval",
                        color = Color.White,
                    )
                }
            }
            Text(
                "Recent output (${state.terminalHistory.size})",
                style = MaterialTheme.typography.labelMedium,
                color = p.secondaryText,
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth().heightIn(max = 480.dp),
            ) {
                if (state.terminalHistory.isEmpty() && !state.terminalRunning) {
                    item {
                        Text("No commands run yet.", style = MaterialTheme.typography.bodySmall, color = p.tertiaryText)
                    }
                }
                items(state.terminalHistory, key = { it.id }) { execution ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(p.codeBlockBg, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            "$ ${execution.command}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = p.accent,
                        )
                        Text(
                            when {
                                execution.denied -> "DENIED"
                                execution.timedOut -> "TIMEOUT • exit ${execution.exitCode}"
                                else -> "exit ${execution.exitCode}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (execution.exitCode == 0) p.success else p.danger,
                        )
                        SelectionContainer {
                            Text(
                                execution.output.ifBlank { "(no output)" },
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                color = p.codeBlockText,
                            )
                        }
                    }
                }
            }
        }
    }
}
