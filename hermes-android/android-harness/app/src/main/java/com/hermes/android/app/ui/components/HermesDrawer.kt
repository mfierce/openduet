package com.hermes.android.app.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hermes.android.app.runtime.HermesAppRuntime
import com.hermes.android.app.runtime.HermesUiState
import com.hermes.android.app.ui.theme.HermesColors
import com.hermes.android.core.model.SessionRecord
import kotlinx.coroutines.launch

/**
 * The app's primary navigation surface: a flat, monochrome drawer in the style of a
 * chat-assistant sidebar. Hierarchy comes from surfaces, not colour —
 * only the "New Chat" pill and the floating "New" pill are filled.
 */
@Composable
fun HermesDrawerContent(
    state: HermesUiState,
    runtime: HermesAppRuntime,
    currentSurface: String,
    onNavigate: (String) -> Unit,
    onOpenMcp: () -> Unit,
    onCloseDrawer: () -> Unit,
) {
    val p = HermesColors
    val scope = rememberCoroutineScope()
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var showProfiles by remember { mutableStateOf(false) }
    var rowActions by remember { mutableStateOf<SessionRecord?>(null) }

    val groups = remember(state.sessions) { groupSessionsByRecency(state.sessions) }
    val initials = remember(state.profileName) {
        state.profileName.trim().take(2).uppercase().ifBlank { "H" }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {

            // ---- Identity header: avatar + organisation / workspace switcher ----
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showProfiles = true }
                    .padding(start = 16.dp, end = 14.dp, top = 10.dp, bottom = 16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.secondaryBg),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        initials,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = p.primaryText,
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${state.profileName.replaceFirstChar { it.uppercase() }}'s Organisation",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = p.primaryText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(Modifier.width(5.dp))
                        Icon(
                            Icons.Rounded.ExpandMore,
                            contentDescription = "Switch workspace",
                            tint = p.secondaryText,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Text(
                        "${state.profileName.replaceFirstChar { it.uppercase() }}'s Workspace",
                        fontSize = 13.sp,
                        color = p.secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 1.dp),
                    )
                }
            }

            // ---- Primary action ----
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(p.secondaryBg)
                    .clickable {
                        runtime.createNewSession()
                        onNavigate("chat")
                        onCloseDrawer()
                    }
                    .padding(start = 14.dp, end = 14.dp, top = 11.dp, bottom = 11.dp),
            ) {
                Icon(
                    Icons.Rounded.AddCircleOutline,
                    contentDescription = null,
                    tint = p.primaryText.copy(alpha = 0.9f),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    "New Chat",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.primaryText,
                )
            }

            Spacer(Modifier.height(10.dp))

            // ---- Destination rows ----
            DrawerNavRow(
                icon = Icons.Rounded.AutoStories,
                label = "Knowledge",
                selected = currentSurface == "knowledge",
                onClick = { onNavigate("knowledge"); onCloseDrawer() },
            )
            DrawerNavRow(
                icon = Icons.Rounded.Schedule,
                label = "Automations",
                selected = currentSurface == "automations",
                onClick = { onNavigate("automations"); onCloseDrawer() },
            )
            DrawerNavRow(
                icon = Icons.Rounded.MoreHoriz,
                label = "More",
                selected = currentSurface in setOf("settings", "mcp"),
                onClick = { onNavigate("more") },
            )

            Spacer(Modifier.height(6.dp))
            HorizontalDivider(
                thickness = 0.75.dp,
                color = p.border.copy(alpha = 0.45f),
                modifier = Modifier.padding(horizontal = 16.dp),
            )

            // ---- Searchable history ----
            if (searchOpen) {
                TextField(
                    value = query,
                    onValueChange = {
                        query = it
                        runtime.searchSessions(it)
                    },
                    placeholder = { Text("Search chats", fontSize = 15.sp, color = p.tertiaryText) },
                    singleLine = true,
                    colors = drawerFieldColors(),
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = p.secondaryText, modifier = Modifier.size(18.dp))
                    },
                    trailingIcon = {
                        IconButton(onClick = { searchOpen = false; query = ""; runtime.searchSessions("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close search", tint = p.secondaryText, modifier = Modifier.size(16.dp))
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 112.dp),
            ) {
                if (query.isNotBlank()) {
                    item(key = "hits-header") {
                        DrawerSectionLabel("Matches (${state.searchHits.size})")
                    }
                    itemsIndexed(state.searchHits, key = { _, h -> "hit-${h.sessionId}-${h.snippet.hashCode()}" }) { _, hit ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    runtime.selectSession(hit.sessionId)
                                    onNavigate("chat")
                                    onCloseDrawer()
                                }
                                .padding(start = 58.dp, end = 16.dp, top = 9.dp, bottom = 9.dp),
                        ) {
                            Text(
                                hit.title,
                                fontSize = 15.sp,
                                color = p.primaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                hit.snippet,
                                fontSize = 12.sp,
                                color = p.secondaryText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                } else {
                    groups.forEachIndexed { groupIndex, group ->
                        item(key = "sec-${group.label}") {
                            DrawerSectionLabel(group.label, topPadding = if (groupIndex == 0) 12 else 18)
                        }
                        itemsIndexed(group.sessions, key = { _, s -> s.id }) { index, session ->
                            DrawerSessionRow(
                                session = session,
                                active = session.id == state.currentSession?.id,
                                onClick = {
                                    runtime.selectSession(session.id)
                                    onNavigate("chat")
                                    onCloseDrawer()
                                },
                                onLongClick = { rowActions = session },
                            )
                            if (index < group.sessions.lastIndex) Spacer(Modifier.height(2.dp))
                        }
                        if (groupIndex < groups.lastIndex) {
                            item(key = "rule-$groupIndex") {
                                HorizontalDivider(
                                    thickness = 0.75.dp,
                                    color = p.border.copy(alpha = 0.35f),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                    if (groups.isEmpty()) {
                        item(key = "empty") {
                            Text(
                                "No conversations yet.",
                                fontSize = 14.sp,
                                color = p.secondaryText,
                                modifier = Modifier.padding(start = 58.dp, top = 10.dp, bottom = 10.dp),
                            )
                        }
                    }
                }
            }
        }

        // ---- Fade so the list dissolves under the floating bar ----
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(96.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, p.background))),
        )

        // ---- Floating cluster: gear + search capsule, then the New pill ----
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 12.dp, end = 12.dp, bottom = 18.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(p.secondaryBg)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { onNavigate("settings"); onCloseDrawer() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Settings,
                        contentDescription = "Settings",
                        tint = p.primaryText.copy(alpha = 0.88f),
                        modifier = Modifier.size(19.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable { searchOpen = !searchOpen },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = p.primaryText.copy(alpha = 0.88f),
                        modifier = Modifier.size(19.dp),
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(p.primaryText)
                    .clickable {
                        runtime.createNewSession()
                        onNavigate("chat")
                        onCloseDrawer()
                    }
                    .padding(start = 16.dp, end = 18.dp, top = 9.dp, bottom = 9.dp),
            ) {
                Icon(
                    Icons.Rounded.Edit,
                    contentDescription = null,
                    tint = p.background,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "New",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = p.background,
                )
            }
        }
    }

    if (showProfiles) {
        ProfileSwitcherSheet(
            state = state,
            onDismiss = { showProfiles = false },
            onPick = { name ->
                runtime.bindProfile(name)
                showProfiles = false
                onCloseDrawer()
            },
            onCreate = { name ->
                runtime.createProfile(name)
                showProfiles = false
                onCloseDrawer()
            },
        )
    }

    rowActions?.let { session ->
        SessionActionsSheet(
            session = session,
            onDismiss = { rowActions = null },
            onOpen = {
                runtime.selectSession(session.id)
                rowActions = null
                onNavigate("chat")
                onCloseDrawer()
            },
            onExport = {
                scope.launch { runtime.exportSessionIntent(session.id) }
                rowActions = null
            },
            onDelete = {
                runtime.deleteSession(session.id)
                rowActions = null
            },
        )
    }

    if (currentSurface == "mcp") Unit
}

@Composable
private fun DrawerNavRow(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val p = HermesColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(if (selected) p.secondaryBg.copy(alpha = 0.5f) else Color.Transparent)
            .padding(start = 18.dp, end = 16.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (selected) p.primaryText else p.secondaryText,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(20.dp))
        Text(
            label,
            fontSize = 15.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = p.primaryText,
        )
    }
}

@Composable
private fun DrawerSectionLabel(label: String, topPadding: Int = 18) {
    val p = HermesColors
    Text(
        label,
        fontSize = 13.sp,
        color = p.secondaryText,
        modifier = Modifier.padding(start = 58.dp, top = topPadding.dp, bottom = 6.dp),
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerSessionRow(
    session: SessionRecord,
    active: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val p = HermesColors
    val runPrefix = if (session.sourceTag == "chat") "" else "${session.sourceTag} · "
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(start = 58.dp, end = 16.dp, top = 11.dp, bottom = 11.dp),
    ) {
        Text(
            runPrefix + session.title,
            fontSize = 15.sp,
            color = if (active) p.primaryText else p.primaryText.copy(alpha = 0.9f),
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (session.unreadInbox) {
            Spacer(Modifier.width(8.dp))
            StatusDot(p.warning, 7)
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ProfileSwitcherSheet(
    state: HermesUiState,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit,
    onCreate: (String) -> Unit,
) {
    val p = HermesColors
    var newName by remember { mutableStateOf("") }
    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.cardBg) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Workspaces", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
            Text(
                "Each workspace keeps its own chats, memory, skills and keys.",
                fontSize = 13.sp,
                color = p.secondaryText,
            )
            state.profiles.forEach { profile ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onPick(profile) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                ) {
                    Text(profile, fontSize = 15.sp, color = p.primaryText, modifier = Modifier.weight(1f))
                    if (profile == state.profileName) {
                        Icon(Icons.Rounded.Check, contentDescription = "Active", tint = p.accent, modifier = Modifier.size(18.dp))
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = newName,
                    onValueChange = { newName = it },
                    placeholder = { Text("New workspace name", fontSize = 14.sp, color = p.tertiaryText) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = p.secondaryBg,
                        unfocusedContainerColor = p.secondaryBg,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = p.primaryText,
                        unfocusedTextColor = p.primaryText,
                        cursorColor = p.accent,
                    ),
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { if (newName.isNotBlank()) onCreate(newName.trim()) },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(p.accent),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Create workspace", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun SessionActionsSheet(
    session: SessionRecord,
    onDismiss: () -> Unit,
    onOpen: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit,
) {
    val p = HermesColors
    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.cardBg) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                session.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = p.primaryText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            DrawerActionRow(Icons.Rounded.Edit, "Open chat", onClick = onOpen)
            DrawerActionRow(Icons.Rounded.IosShare, "Export transcript (JSONL)", onClick = onExport)
            DrawerActionRow(Icons.Rounded.DeleteOutline, "Delete chat", tint = p.danger, onClick = onDelete)
        }
    }
}

@Composable
private fun DrawerActionRow(
    icon: ImageVector,
    label: String,
    tint: Color? = null,
    onClick: () -> Unit,
) {
    val p = HermesColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 14.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint ?: p.secondaryText, modifier = Modifier.size(19.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, color = tint ?: p.primaryText)
    }
}

/**
 * "More" destination sheet — the three secondary surfaces, kept out of the primary rows.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun MoreSheet(
    onDismiss: () -> Unit,
    onSettings: () -> Unit,
    onSkills: () -> Unit,
    onMcp: () -> Unit,
) {
    val p = HermesColors
    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.cardBg) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text("More", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
            Spacer(Modifier.height(6.dp))
            DrawerActionRow(Icons.Rounded.Settings, "Settings") { onDismiss(); onSettings() }
            DrawerActionRow(Icons.Rounded.Extension, "Skills") { onDismiss(); onSkills() }
            DrawerActionRow(Icons.Rounded.Tune, "MCP servers") { onDismiss(); onMcp() }
        }
    }
}

/**
 * MCP server management, reachable straight from the drawer's More menu.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun McpSheet(
    state: HermesUiState,
    runtime: HermesAppRuntime,
    onDismiss: () -> Unit,
) {
    val p = HermesColors
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.cardBg) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("MCP Servers", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
            Text(
                "Streamable HTTP endpoints. Tools appear in the agent's toolset once connected.",
                fontSize = 13.sp,
                color = p.secondaryText,
            )

            if (state.config.mcpServers.isEmpty()) {
                Text("No servers configured.", fontSize = 13.sp, color = p.secondaryText)
            } else {
                state.config.mcpServers.forEach { srv ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(srv.name, fontSize = 15.sp, color = p.primaryText)
                            Text(
                                state.mcpStatusByServerId[srv.id] ?: srv.url,
                                fontSize = 12.sp,
                                color = if (state.mcpStatusByServerId[srv.id] != null) p.accent else p.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(onClick = { runtime.removeMcpServer(srv.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = p.danger, modifier = Modifier.size(18.dp))
                        }
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = p.border.copy(alpha = 0.35f))
                }
            }

            TextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("Server name", fontSize = 14.sp, color = p.tertiaryText) },
                singleLine = true,
                colors = drawerFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            TextField(
                value = url,
                onValueChange = { url = it },
                placeholder = { Text("https://host/mcp", fontSize = 14.sp, color = p.tertiaryText) },
                singleLine = true,
                colors = drawerFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (url.isBlank()) p.secondaryBg else p.accent)
                    .clickable(enabled = url.isNotBlank()) {
                        runtime.addMcpServer(name.ifBlank { "MCP" }, url)
                        name = ""
                        url = ""
                    }
                    .padding(vertical = 13.dp),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    "Add server",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (url.isBlank()) p.tertiaryText else Color.White,
                )
            }
        }
    }
}

@Composable
private fun drawerFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = HermesColors.secondaryBg,
    unfocusedContainerColor = HermesColors.secondaryBg,
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
    focusedTextColor = HermesColors.primaryText,
    unfocusedTextColor = HermesColors.primaryText,
    cursorColor = HermesColors.accent,
)
