package com.hermes.android.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.util.Base64
import android.view.ViewGroup
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.automirrored.rounded.PlaylistAddCheck
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.hermes.android.app.data.BrowserPreviewState
import com.hermes.android.app.runtime.HermesAppRuntime
import com.hermes.android.app.runtime.HermesUiState
import com.hermes.android.app.runtime.LiveToolExecution
import com.hermes.android.app.runtime.PendingApprovalUi
import com.hermes.android.app.runtime.PendingClarifyUi
import com.hermes.android.app.ui.components.EditorialMarkdownText
import com.hermes.android.app.ui.components.GroupedSection
import com.hermes.android.app.ui.components.SectionRowDivider
import com.hermes.android.app.ui.components.StatusDot
import com.hermes.android.app.ui.components.SurfaceTopBar
import com.hermes.android.app.ui.components.TopBarAction
import com.hermes.android.app.ui.theme.HermesColors
import com.hermes.android.core.approval.ApprovalDecision
import com.hermes.android.core.model.ClarifyResponse
import com.hermes.android.core.model.MediaAttachment
import com.hermes.android.core.model.Message
import com.hermes.android.core.model.MessageRole
import com.hermes.android.core.model.SharedArtifact
import com.hermes.android.core.model.TodoItem
import com.hermes.android.core.provider.ModelListResult
import com.hermes.android.core.provider.ProviderRegistry
import com.hermes.android.core.slash.SlashCommandRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class, ExperimentalFoundationApi::class)
@Composable
fun ChatScreen(
    state: HermesUiState,
    browserPreview: BrowserPreviewState,
    runtime: HermesAppRuntime,
    onOpenDrawer: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenKnowledge: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val p = HermesColors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // A new session starts with an empty composer instead of carrying the previous draft over.
    var composerText by remember(state.currentSession?.id) { mutableStateOf("") }
    var pendingAttachments by remember(state.currentSession?.id) { mutableStateOf<List<MediaAttachment>>(emptyList()) }
    var attachError by remember { mutableStateOf<String?>(null) }
    var showModelSheet by remember { mutableStateOf(false) }
    var showSlashSheet by remember { mutableStateOf(false) }
    var showCacheSheet by remember { mutableStateOf(false) }
    var showBrowserSheet by remember { mutableStateOf(false) }
    var showTodosSheet by remember { mutableStateOf(false) }
    var inspectedTool by remember { mutableStateOf<Pair<String, String>?>(null) } // title to body
    var actionMessage by remember { mutableStateOf<Message?>(null) }
    val clipboard = LocalClipboardManager.current
    val haptics = LocalHapticFeedback.current

    val listState = rememberLazyListState()
    val visibleMessages = remember(state.messages) {
        state.messages.filter { it.role == MessageRole.USER || it.role == MessageRole.ASSISTANT }
    }

    // Group tool results by toolCallId so assistant tool call rows show their verified outputs cleanly
    val toolResultsByCallId = remember(state.messages) {
        state.messages.filter { it.role == MessageRole.TOOL && !it.toolCallId.isNullOrBlank() }
            .associateBy { it.toolCallId!! }
    }

    // Only follow new tokens when the reader is already pinned to the bottom, so scrolling up
    // through history is never yanked back by the streaming reply.
    val atBottom by remember {
        derivedStateOf {
            val info = listState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull() ?: return@derivedStateOf true
            lastVisible.index >= info.totalItemsCount - 2
        }
    }
    var showScrollToLatest by remember { mutableStateOf(false) }
    LaunchedEffect(atBottom) { showScrollToLatest = !atBottom }
    // Opening a session must land on the newest message, not the top of the transcript.
    var initialScrollDone by remember { mutableStateOf(false) }
    LaunchedEffect(state.currentSession?.id) { initialScrollDone = false }
    LaunchedEffect(visibleMessages.size, state.streamingText.length, state.liveTools.size, state.isRunning) {
        val total = visibleMessages.size + if (state.isRunning) 1 else 0
        if (total <= 0) return@LaunchedEffect
        // A message the user just sent always wins the scroll: they should see their own bubble and
        // the reply that follows it, even if the transcript was scrolled somewhere else.
        val sentByUser = visibleMessages.lastOrNull()?.role == MessageRole.USER
        if (!sentByUser && initialScrollDone && !atBottom) return@LaunchedEffect
        listState.scrollToItem(total - 1)
        listState.scrollBy(100_000f)
        if (visibleMessages.isNotEmpty()) initialScrollDone = true
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    runCatching {
                        val mime = context.contentResolver.getType(uri) ?: "image/jpeg"
                        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
                            val output = java.io.ByteArrayOutputStream()
                            val buffer = ByteArray(8192)
                            var total = 0
                            while (true) {
                                val count = input.read(buffer)
                                if (count < 0) break
                                total += count
                                if (total > 6 * 1024 * 1024) throw IllegalArgumentException("Image is larger than 6 MB")
                                output.write(buffer, 0, count)
                            }
                            output.toByteArray()
                        }
                        if (bytes == null || bytes.isEmpty()) {
                            throw IllegalArgumentException("Image is empty or could not be read")
                        }
                        val ext = when {
                            mime.contains("png") -> "png"
                            mime.contains("webp") -> "webp"
                            mime.contains("gif") -> "gif"
                            else -> "jpg"
                        }
                        MediaAttachment(
                            mimeType = mime,
                            fileName = "photo-" + System.currentTimeMillis() + "." + ext,
                            base64Data = Base64.encodeToString(bytes, Base64.NO_WRAP),
                        )
                    }
                }
                decoded.fold(
                    onSuccess = { pendingAttachments = pendingAttachments + it },
                    onFailure = { attachError = it.message ?: "Could not attach that image" },
                )
            }
        }
    }

    val voiceLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()?.trim()
            if (!spoken.isNullOrEmpty()) {
                composerText = if (composerText.isBlank()) spoken else "$composerText $spoken"
            }
        }
    }

    fun submitComposer() {
        val message = composerText.trim()
        if (message.isEmpty() && pendingAttachments.isEmpty()) return
        if (state.isRunning) {
            if (message.isNotEmpty()) {
                runtime.sendUserInput(message)
                composerText = ""
            }
            return
        }
        runtime.sendUserInput(message, pendingAttachments)
        composerText = ""
        pendingAttachments = emptyList()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(p.background)
            .imePadding()
    ) {
        // Bare header row: hamburger + compose + overflow, matching the drawer idiom.
        SurfaceTopBar(
            onOpenDrawer = onOpenDrawer,
            trailing = {
                if (state.todos.isNotEmpty()) {
                    TopBarAction(
                        icon = Icons.AutoMirrored.Rounded.PlaylistAddCheck,
                        contentDescription = "Checklist",
                        tint = p.accent,
                        onClick = { showTodosSheet = true },
                    )
                }
                if (browserPreview.url != "about:blank") {
                    TopBarAction(
                        icon = Icons.Rounded.Language,
                        contentDescription = "Browser preview",
                        tint = p.accent,
                        onClick = { showBrowserSheet = true },
                    )
                }
                TopBarAction(
                    icon = Icons.Rounded.Edit,
                    contentDescription = "New chat",
                    tint = if (state.isRunning) p.tertiaryText else p.primaryText,
                    onClick = { if (!state.isRunning) runtime.createNewSession() },
                )
                TopBarAction(
                    icon = Icons.Rounded.MoreHoriz,
                    contentDescription = "Session info",
                    onClick = { showCacheSheet = true },
                )
            },
        )

        // Main conversation canvas
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 10.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
            if (visibleMessages.isEmpty() && !state.isRunning) {
                item(key = "empty-welcome") {
                    EmptyAssistantStart(
                        state = state,
                        onPickPrompt = { prompt ->
                            if (state.apiKeyConfigured) runtime.sendUserInput(prompt)
                            else composerText = prompt
                        }
                    )
                }
            }

            if (!state.apiKeyConfigured) {
                item(key = "quick-setup") {
                    QuickSetupCard(state = state, runtime = runtime)
                }
            }

            items(visibleMessages, key = { it.id }) { msg ->
                val openActions = {
                    actionMessage = msg
                    runCatching { haptics.performHapticFeedback(HapticFeedbackType.LongPress) }
                    Unit
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .combinedClickable(onClick = {}, onLongClick = openActions),
                ) {
                    when (msg.role) {
                        MessageRole.USER -> UserTurnBubble(msg)
                        MessageRole.ASSISTANT -> AssistantTurnBlock(
                            msg = msg,
                            toolResultsByCallId = toolResultsByCallId,
                            onInspectTool = { title, detail -> inspectedTool = title to detail },
                        )
                        MessageRole.TOOL -> { /* Rendered inline beneath its originating assistant tool call */ }
                        MessageRole.SYSTEM -> {}
                    }
                }
            }

            state.turnError?.let { err ->
                item(key = "turn-error") {
                    TurnErrorCard(message = err, onDismiss = { runtime.dismissTurnError() })
                }
            }

            if (state.sessionArtifacts.isNotEmpty()) {
                items(state.sessionArtifacts, key = { "art-${it.id}" }) { art ->
                    ArtifactInlineCard(
                        artifact = art,
                        onPreview = {
                            scope.launch {
                                inspectedTool = art.title to runtime.readWorkspaceFile(art.relativePath)
                            }
                        },
                        onShare = {
                            scope.launch {
                                runtime.shareWorkspaceFileIntent(art.relativePath)?.let { intent ->
                                    runCatching { context.startActivity(intent) }
                                }
                            }
                        },
                    )
                }
            }

            if (state.isRunning) {
                item(key = "live-streaming-turn") {
                    LiveStreamingBlock(
                        statusLine = state.statusLine,
                        reasoning = state.streamingReasoning,
                        text = state.streamingText,
                        liveTools = state.liveTools,
                        onInspectTool = { title, detail -> inspectedTool = title to detail },
                    )
                }
            }
        }

            if (showScrollToLatest && visibleMessages.isNotEmpty()) {
                androidx.compose.material3.FloatingActionButton(
                    onClick = { scope.launch { listState.animateScrollToItem((listState.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)) } },
                    containerColor = p.cardBg,
                    contentColor = p.accent,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 18.dp, bottom = 12.dp).size(44.dp),
                ) {
                    Icon(Icons.Rounded.ArrowDownward, contentDescription = "Scroll to latest", modifier = Modifier.size(20.dp))
                }
            }
        }

        // Queued mid-turn follow-ups indicator (OpenMuse)
        if (state.isRunning && state.queuedSteers.isNotEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.cardBg)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    "Queued (${state.queuedSteers.size}): ${state.queuedSteers.last()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = p.accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // One-tap Quick Reply Chips (OpenDuet suggest_replies)
        if (!state.isRunning && state.suggestedReplies.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                state.suggestedReplies.forEach { replyChip ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(p.cardBg)
                            .border(1.dp, p.accent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                            .clickable { runtime.sendUserInput(replyChip) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(replyChip, style = MaterialTheme.typography.labelMedium, color = p.accent)
                    }
                }
            }
        }

        // Inline slash-command suggestions when user types '/'
        AnimatedVisibility(visible = composerText.startsWith("/") && !composerText.contains(' ')) {
            val query = composerText.lowercase()
            val matches = SlashCommandRegistry.specs.filter { it.command.startsWith(query) }.take(6)
            if (matches.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(p.cardBg)
                        .border(0.75.dp, p.border.copy(alpha = 0.5f))
                ) {
                    for (spec in matches) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (spec.usage.contains('<') || spec.usage.contains('[')) {
                                        composerText = spec.command + " "
                                    } else {
                                        composerText = ""
                                        runtime.sendUserInput(spec.command)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = spec.command,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = p.accent,
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = spec.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = p.secondaryText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = p.border.copy(alpha = 0.35f))
                    }
                }
            }
        }

        // Composer: floating outlined card that the transcript scrolls behind.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 8.dp),
        ) {
            ChatComposer(
                composerText = composerText,
                onComposerTextChange = { composerText = it },
                pendingAttachments = pendingAttachments,
                onRemoveAttachment = { pendingAttachments = pendingAttachments - it },
                isRunning = state.isRunning,
                modelLabel = state.config.model.substringAfterLast('/'),
                profileLabel = state.profileName,
                onSubmit = { submitComposer() },
                onStop = { runtime.stopActiveRun() },
                onOpenSlash = { showSlashSheet = true },
                onPickImage = { imagePicker.launch("image/*") },
                onOpenModel = { showModelSheet = true },
                onVoice = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Hermes")
                    }
                    runCatching { voiceLauncher.launch(intent) }
                        .onFailure { attachError = "Speech recognition is not installed on this device." }
                },
            )
        }
    }

    attachError?.let { message ->
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { attachError = null },
            containerColor = p.cardBg,
            title = { Text("Attachment not added", color = p.primaryText) },
            text = { Text(message, color = p.secondaryText) },
            confirmButton = {
                TextButton(onClick = { attachError = null }) { Text("OK", color = p.accent) }
            }
        )
    }

    // Approval Gate Modal BottomSheet
    state.pendingApproval?.let { pending ->
        ApprovalModalSheet(pending = pending, onDecide = { runtime.resolvePendingApproval(it) })
    }

    // Interactive Clarification Modal BottomSheet (Hermes / OpenDuet / Open Dot)
    state.pendingClarify?.let { pending ->
        ClarifyModalSheet(pending = pending, onRespond = { runtime.resolvePendingClarify(it) })
    }

    // Model Quick-Picker Modal
    if (showModelSheet) {
        ModelPickerSheet(
            state = state,
            runtime = runtime,
            onDismiss = { showModelSheet = false },
            onSelect = { providerId, baseUrl, modelId ->
                val updated = state.config.copy(providerId = providerId, baseUrl = baseUrl, model = modelId)
                runtime.updateProviderAndConfig(updated)
                showModelSheet = false
            }
        )
    }

    // Slash Command Palette Modal
    if (showSlashSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSlashSheet = false },
            containerColor = p.cardBg,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Slash Commands", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
                Spacer(Modifier.height(4.dp))
                GroupedSection {
                    SlashCommandRegistry.specs.forEachIndexed { idx, spec ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showSlashSheet = false
                                    if (spec.usage.contains('<') || spec.usage.contains('[')) {
                                        composerText = spec.command + " "
                                    } else {
                                        runtime.sendUserInput(spec.command)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Text(
                                spec.command,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = p.accent,
                                modifier = Modifier.width(120.dp),
                            )
                            Text(spec.summary, style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
                        }
                        if (idx < SlashCommandRegistry.specs.lastIndex) SectionRowDivider()
                    }
                }
            }
        }
    }

    // Prompt Cache & Session Diagnostics Sheet
    if (showCacheSheet) {
        ModalBottomSheet(onDismissRequest = { showCacheSheet = false }, containerColor = p.cardBg) {
            val s = state.currentSession
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Session & Prompt Cache", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
                GroupedSection {
                    DiagnosticRow("Profile", state.profileName)
                    SectionRowDivider()
                    DiagnosticRow("Frozen Cache SHA", s?.systemPromptHash ?: "none")
                    SectionRowDivider()
                    DiagnosticRow("Tool Schema Hash", s?.toolSchemaHash ?: "none")
                    SectionRowDivider()
                    DiagnosticRow("Tokens (In / Out)", "${s?.totalInputTokens ?: 0} / ${s?.totalOutputTokens ?: 0}")
                    SectionRowDivider()
                    DiagnosticRow("Cache Read / Write", "${s?.cacheReadTokens ?: 0} / ${s?.cacheWriteTokens ?: 0}")
                    SectionRowDivider()
                    DiagnosticRow("Compactions", "${s?.compactionCount ?: 0}")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = {
                            runtime.sendUserInput("/compress")
                            showCacheSheet = false
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Rounded.Compress, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Compress Now")
                    }
                    Button(
                        onClick = {
                            runtime.rebuildSessionPromptNow()
                            showCacheSheet = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Sync Prompt --now", color = Color.White)
                    }
                }
            }
        }
    }

    // Live Headless Browser Preview & Interactive Takeover Sheet (OpenMuse / Open Dot)
    if (showBrowserSheet) {
        var takeoverActive by remember { mutableStateOf(false) }
        DisposableEffect(takeoverActive) {
            onDispose {
                if (takeoverActive) {
                    runtime.browserAgent.detachWebViewAfterTakeover()
                    scope.launch { runtime.browserAgent.refreshSnapshotAndPreview() }
                }
            }
        }
        ModalBottomSheet(onDismissRequest = { showBrowserSheet = false }, containerColor = p.cardBg) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("On-Device Browser", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
                    Button(
                        onClick = {
                            if (takeoverActive) {
                                runtime.browserAgent.detachWebViewAfterTakeover()
                                scope.launch { runtime.browserAgent.refreshSnapshotAndPreview() }
                                takeoverActive = false
                            } else {
                                takeoverActive = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = if (takeoverActive) p.success else p.accent),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text(if (takeoverActive) "Hand Back to Agent" else "Take Control", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Text(browserPreview.url, style = MaterialTheme.typography.labelSmall, color = p.accent, maxLines = 2)
                if (takeoverActive) {
                    AndroidView(
                        factory = {
                            runtime.browserAgent.obtainWebViewForTakeover().apply {
                                (parent as? ViewGroup)?.removeView(this)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(380.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, p.accent, RoundedCornerShape(12.dp)),
                    )
                } else if (browserPreview.lastScreenshotBitmap != null) {
                    Image(
                        bitmap = browserPreview.lastScreenshotBitmap.asImageBitmap(),
                        contentDescription = "Headless WebView screenshot",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .border(1.dp, p.border, RoundedCornerShape(12.dp)),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { scope.launch { runtime.browserAgent.goBack() } },
                        modifier = Modifier.weight(1f),
                    ) { Text("Back") }
                    OutlinedButton(
                        onClick = { scope.launch { runtime.browserAgent.scroll(500) } },
                        modifier = Modifier.weight(1f),
                    ) { Text("Scroll Down") }
                }
            }
        }
    }

    // Active Todo Checklist Sheet
    if (showTodosSheet) {
        ModalBottomSheet(onDismissRequest = { showTodosSheet = false }, containerColor = p.cardBg) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Session Task Checklist", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
                GroupedSection {
                    state.todos.forEachIndexed { idx, item ->
                        TodoItemRow(item)
                        if (idx < state.todos.lastIndex) SectionRowDivider()
                    }
                }
            }
        }
    }

    // Tool Details Inspector Sheet
    inspectedTool?.let { (title, body) ->
        ModalBottomSheet(onDismissRequest = { inspectedTool = null }, containerColor = p.cardBg) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace), color = p.primaryText)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(p.codeBlockBg)
                        .padding(14.dp)
                ) {
                    Text(
                        body,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                        color = p.codeBlockText,
                    )
                }
            }
        }
    }

    // Long-press actions on a transcript row (copy / regenerate / edit & resend).
    actionMessage?.let { msg ->
        val isAssistant = msg.role == MessageRole.ASSISTANT
        ModalBottomSheet(onDismissRequest = { actionMessage = null }, containerColor = p.cardBg) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    if (isAssistant) "Assistant message" else "Your message",
                    style = MaterialTheme.typography.labelMedium,
                    color = p.secondaryText,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
                MessageActionRow(
                    icon = Icons.Rounded.ContentCopy,
                    label = "Copy text",
                ) {
                    clipboard.setText(AnnotatedString(msg.content))
                    actionMessage = null
                }
                if (isAssistant && !msg.reasoning.isNullOrBlank()) {
                    MessageActionRow(
                        icon = Icons.Rounded.Psychology,
                        label = "Copy reasoning",
                    ) {
                        clipboard.setText(AnnotatedString(msg.reasoning.orEmpty()))
                        actionMessage = null
                    }
                }
                if (isAssistant) {
                    MessageActionRow(
                        icon = Icons.Rounded.Refresh,
                        label = "Regenerate reply",
                    ) {
                        actionMessage = null
                        runtime.regenerateLastReply()
                    }
                } else {
                    MessageActionRow(
                        icon = Icons.Rounded.Refresh,
                        label = "Edit & resend",
                    ) {
                        val text = msg.content
                        actionMessage = null
                        runtime.truncateFromMessage(msg.id)
                        composerText = text
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickSetupCard(state: HermesUiState, runtime: HermesAppRuntime) {
    val p = HermesColors
    var selectedProvider by remember(state.config.providerId) { mutableStateOf(state.config.providerId) }
    val profile = ProviderRegistry.byId(selectedProvider)
    var baseUrl by remember(selectedProvider) { mutableStateOf(profile.defaultBaseUrl) }
    var model by remember(selectedProvider) { mutableStateOf(profile.defaultModel) }
    var apiKey by remember(selectedProvider) { mutableStateOf(runtime.getApiKeyFor(selectedProvider)) }
    var revealKey by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var testing by remember { mutableStateOf(false) }
    var testOutcome by remember { mutableStateOf<String?>(null) }

    GroupedSection(modifier = Modifier.padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Key, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                Text("Connect Model Provider", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
            }
            Text(
                "The agent loop, tools and storage run on this device. Model calls go straight to the provider, and keys stay in the encrypted Android keystore.",
                style = MaterialTheme.typography.bodySmall,
                color = p.secondaryText,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ProviderRegistry.profiles.forEach { prov ->
                    val active = selectedProvider == prov.id
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) p.accent.copy(alpha = 0.2f) else p.secondaryBg)
                            .border(1.dp, if (active) p.accent else p.border.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                            .clickable {
                                selectedProvider = prov.id
                                baseUrl = prov.defaultBaseUrl
                                model = prov.defaultModel
                                apiKey = runtime.getApiKeyFor(prov.id)
                                testOutcome = null
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            if (prov.id == "local_ollama") prov.displayName.substringBefore(" (") + " · no key"
                            else prov.displayName.substringBefore(" ("),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) p.accent else p.secondaryText,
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
                label = { Text(if (profile.supportsLocalNoKey) "API Key (optional)" else "API Key") },
                singleLine = true,
                visualTransformation = if (revealKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    TextButton(onClick = { revealKey = !revealKey }) {
                        Text(if (revealKey) "Hide" else "Show", style = MaterialTheme.typography.labelSmall)
                    }
                },
                supportingText = {
                    Text(
                        "Stored in the encrypted keystore, never in plain SQLite.",
                        style = MaterialTheme.typography.labelSmall,
                        color = p.tertiaryText,
                    )
                },
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = model,
                onValueChange = { model = it },
                label = { Text("Model ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            if (testOutcome != null) {
                Text(
                    testOutcome!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = p.secondaryText,
                )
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
                                providerId = selectedProvider,
                            )
                            testOutcome = result.fold(
                                onSuccess = { "Connected: $it" },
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
                        val updated = state.config.copy(
                            providerId = selectedProvider,
                            baseUrl = baseUrl.trim(),
                            model = model.trim(),
                        )
                        runtime.updateProviderAndConfig(updated, apiKeyForProvider = apiKey)
                    },
                    enabled = (profile.supportsLocalNoKey || apiKey.isNotBlank()) &&
                        baseUrl.isNotBlank() && model.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                    modifier = Modifier.weight(1.4f),
                ) {
                    Text("Save & activate", color = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmptyAssistantStart(
    state: HermesUiState,
    onPickPrompt: (String) -> Unit,
) {
    val p = HermesColors
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            "Hermes",
            style = MaterialTheme.typography.titleLarge,
            color = p.primaryText,
        )
        Text(
            "The agent loop, workspace files, memory, skills and schedules live on this device. Model requests go directly to the provider you configure.",
            style = MaterialTheme.typography.bodyMedium,
            color = p.secondaryText,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            val suggestions = listOf(
                "Show device info and my workspace files",
                "Write a morning-brief skill",
                "List memory and installed skills",
                "Run a JavaScript snippet in the workspace",
            )
            for (s in suggestions) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(p.cardBg)
                        .border(1.dp, p.border.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .clickable { onPickPrompt(s) }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    Text(s, style = MaterialTheme.typography.bodySmall, color = p.primaryText)
                }
            }
        }
        Text(
            "${state.enabledTools.size} tools • ${state.skills.size} skills • approvals: ${state.approvalGateModeLabel()}",
            style = MaterialTheme.typography.labelSmall,
            color = p.tertiaryText,
        )
    }
}

private fun HermesUiState.approvalGateModeLabel(): String = config.approvalMode

@Composable
private fun UserTurnBubble(msg: Message) {
    val p = HermesColors
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Box(
            modifier = Modifier
                .widthIn(max = 320.dp)
                .clip(RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                .background(p.userBubble)
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (msg.attachments.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = p.userBubbleText.copy(alpha = 0.75f),
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = when (msg.attachments.size) {
                                1 -> msg.attachments.first().fileName.ifBlank { "image" }
                                else -> "${msg.attachments.size} images"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = p.userBubbleText.copy(alpha = 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (msg.content.isNotBlank()) {
                    Text(
                        text = msg.content,
                        style = MaterialTheme.typography.bodyLarge,
                        color = p.userBubbleText,
                    )
                }
            }
        }
    }
}

@Composable
private fun AssistantTurnBlock(
    msg: Message,
    toolResultsByCallId: Map<String, Message>,
    onInspectTool: (title: String, detail: String) -> Unit,
) {
    val p = HermesColors
    var showReasoning by remember(msg.id) { mutableStateOf(false) }
    var showToolSteps by remember(msg.id) { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (msg.isCompactionSummary) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(p.accent.copy(alpha = 0.14f))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Icon(Icons.Rounded.Compress, contentDescription = null, tint = p.accent, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Compacted Context Checkpoint", style = MaterialTheme.typography.labelSmall, color = p.accent)
            }
        }

        if (!msg.reasoning.isNullOrBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.toolBg)
                    .border(0.75.dp, p.border.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .clickable { showReasoning = !showReasoning }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Psychology, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Reasoning", style = MaterialTheme.typography.labelMedium, color = p.secondaryText)
                    }
                    Icon(
                        if (showReasoning) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = p.secondaryText,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (showReasoning) {
                    Spacer(Modifier.height(6.dp))
                    Text(msg.reasoning.orEmpty(), style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
                }
            }
        }

        if (msg.toolCalls.isNotEmpty()) {
            val allToolsFinished = msg.toolCalls.all { toolResultsByCallId.containsKey(it.id) }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.toolBg)
                    .border(0.75.dp, p.border.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .clickable { showToolSteps = !showToolSteps }
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Build, contentDescription = null, tint = p.accent, modifier = Modifier.size(15.dp))
                    Text(
                        text = if (allToolsFinished) "${msg.toolCalls.size} actions completed" else "${msg.toolCalls.size} actions in progress",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = p.primaryText,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (showToolSteps) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (showToolSteps) "Hide actions" else "Show actions",
                        tint = p.secondaryText,
                        modifier = Modifier.size(18.dp),
                    )
                }
                if (showToolSteps) for (tc in msg.toolCalls) {
                    val resultMsg = toolResultsByCallId[tc.id]
                    val outText = resultMsg?.content.orEmpty()
                    val isErr = outText.contains("\"ok\":false") || outText.contains("\"ok\": false")
                    ToolCapsuleRow(
                        toolName = tc.name,
                        argsPreview = tc.argumentsJson,
                        finished = resultMsg != null,
                        isError = isErr,
                        durationLabel = "",
                        onClick = {
                            val detail = "ARGS:\n${tc.argumentsJson}\n\nOUTPUT:\n${outText.ifBlank { "(pending)" }}"
                            onInspectTool(tc.name, detail)
                        }
                    )
                }
            }
        }

        if (msg.content.isNotBlank()) {
            EditorialMarkdownText(markdown = msg.content, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun LiveStreamingBlock(
    statusLine: String,
    reasoning: String,
    text: String,
    liveTools: List<LiveToolExecution>,
    onInspectTool: (String, String) -> Unit,
) {
    val p = HermesColors
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CircularProgressIndicator(strokeWidth = 2.dp, color = p.accent, modifier = Modifier.size(14.dp))
            Text(statusLine.ifBlank { "Thinking..." }, style = MaterialTheme.typography.labelMedium, color = p.secondaryText)
        }
        if (reasoning.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.toolBg)
                    .padding(10.dp)
            ) {
                Text(reasoning.takeLast(800), style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
            }
        }
        for (lt in liveTools) {
            ToolCapsuleRow(
                toolName = lt.toolName,
                argsPreview = lt.argsJson,
                finished = lt.finished,
                isError = lt.isError,
                durationLabel = if (lt.finished) "${lt.durationMs}ms" else "running",
                onClick = {
                    val detail = "ARGS:\n${lt.argsJson}\n\nOUTPUT:\n${lt.output ?: "(running)"}"
                    onInspectTool(lt.toolName, detail)
                }
            )
        }
        if (text.isNotBlank()) {
            EditorialMarkdownText(markdown = text, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun ToolCapsuleRow(
    toolName: String,
    argsPreview: String,
    finished: Boolean,
    isError: Boolean,
    durationLabel: String,
    onClick: () -> Unit,
) {
    val p = HermesColors
    val dotColor = when {
        !finished -> p.warning
        isError -> p.danger
        else -> p.success
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(p.toolCapsuleBg)
            .border(0.75.dp, p.border.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        StatusDot(dotColor, 7)
        Spacer(Modifier.width(8.dp))
        Icon(
            imageVector = if (toolName == "terminal") Icons.Rounded.Terminal else Icons.Rounded.Build,
            contentDescription = null,
            tint = p.secondaryText,
            modifier = Modifier.size(15.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = toolName,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = p.primaryText,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = argsPreview.replace('\n', ' '),
            style = MaterialTheme.typography.bodySmall,
            color = p.secondaryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (durationLabel.isNotBlank()) {
            Spacer(Modifier.width(6.dp))
            Text(durationLabel, style = MaterialTheme.typography.labelSmall, color = p.tertiaryText)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = p.tertiaryText, modifier = Modifier.size(16.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ApprovalModalSheet(
    pending: PendingApprovalUi,
    onDecide: (ApprovalDecision) -> Unit,
) {
    val p = HermesColors
    val req = pending.request
    ModalBottomSheet(
        onDismissRequest = { onDecide(ApprovalDecision.DENY) },
        containerColor = p.cardBg,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Security, contentDescription = null, tint = p.warning)
                Text("Approval Required (${req.riskLevel.name})", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
            }
            Text(req.reason, style = MaterialTheme.typography.bodyMedium, color = p.secondaryText)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(p.codeBlockBg)
                    .padding(12.dp)
            ) {
                Text(
                    "${req.toolName}: ${req.argsSummary}",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = p.codeBlockText,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onDecide(ApprovalDecision.DENY) },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = p.danger, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Deny", color = p.danger)
                }
                Button(
                    onClick = { onDecide(ApprovalDecision.ALLOW_ONCE) },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Allow Once", color = Color.White)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onDecide(ApprovalDecision.ALLOW_SESSION) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Allow Session")
                }
                OutlinedButton(
                    onClick = { onDecide(ApprovalDecision.ALLOW_ALWAYS) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Always Allow")
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ModelPickerSheet(
    state: HermesUiState,
    runtime: HermesAppRuntime,
    onDismiss: () -> Unit,
    onSelect: (providerId: String, baseUrl: String, modelId: String) -> Unit,
) {
    val p = HermesColors
    val scope = rememberCoroutineScope()
    var providerId by remember(state.config.providerId) { mutableStateOf(state.config.providerId) }
    var baseUrl by remember(state.config.baseUrl) { mutableStateOf(state.config.baseUrl) }
    var customModel by remember(state.config.model) { mutableStateOf(state.config.model) }
    var models by remember(providerId) {
        mutableStateOf(ProviderRegistry.byId(providerId).suggestedModels)
    }
    var fetchStatus by remember { mutableStateOf<String?>(null) }
    var fetching by remember { mutableStateOf(false) }

    fun fetchRemoteModels() {
        if (fetching || baseUrl.isBlank()) return
        fetching = true
        fetchStatus = null
        scope.launch {
            when (val result = runtime.fetchModelsFor(baseUrl.trim(), runtime.getApiKeyFor(providerId))) {
                is ModelListResult.Success -> {
                    models = result.models
                    fetchStatus = result.models.size.toString() + " models live from provider"
                }
                is ModelListResult.Failure -> fetchStatus = "Could not list models: " + result.message
            }
            fetching = false
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = p.cardBg) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Provider & Model", style = MaterialTheme.typography.titleMedium, color = p.primaryText)
            Text(
                "Switching provider also switches the endpoint and the key stored for that provider.",
                style = MaterialTheme.typography.bodySmall,
                color = p.secondaryText,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                ProviderRegistry.profiles.forEach { profile ->
                    val active = profile.id == providerId
                    val hasKey = profile.supportsLocalNoKey || runtime.getApiKeyFor(profile.id).isNotBlank()
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) p.accent.copy(alpha = 0.18f) else p.secondaryBg)
                            .border(
                                width = 1.dp,
                                color = if (active) p.accent else p.border.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(10.dp),
                            )
                            .clickable {
                                providerId = profile.id
                                baseUrl = profile.defaultBaseUrl
                                customModel = profile.defaultModel
                                models = profile.suggestedModels
                                fetchStatus = if (hasKey) null else "No key stored for this provider yet"
                            }
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (!hasKey) {
                                StatusDot(p.warning, 5)
                                Spacer(Modifier.width(5.dp))
                            }
                            Text(
                                profile.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) p.accent else p.secondaryText,
                            )
                        }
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = customModel,
                    onValueChange = { customModel = it },
                    label = { Text("Model ID") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        val model = customModel.trim()
                        if (model.isNotEmpty() && baseUrl.isNotBlank()) {
                            onSelect(providerId, baseUrl.trim(), model)
                        }
                    },
                    enabled = customModel.isNotBlank() && baseUrl.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                    modifier = Modifier.align(Alignment.CenterVertically),
                ) {
                    Text("Use", color = Color.White)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (fetchStatus != null) {
                    Text(
                        fetchStatus!!,
                        style = MaterialTheme.typography.labelSmall,
                        color = p.secondaryText,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                TextButton(onClick = { fetchRemoteModels() }, enabled = !fetching) {
                    if (fetching) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = p.accent)
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(if (fetching) "Loading" else "Fetch list", color = p.accent, style = MaterialTheme.typography.labelSmall)
                }
            }

            if (models.isEmpty()) {
                Text(
                    "No suggested models for this provider. Enter a model ID above and press Use.",
                    style = MaterialTheme.typography.bodySmall,
                    color = p.secondaryText,
                )
            } else {
                GroupedSection {
                    models.forEachIndexed { idx, m ->
                        val selected = m == state.config.model && providerId == state.config.providerId
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    customModel = m
                                    onSelect(providerId, baseUrl.trim(), m)
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                        ) {
                            Text(m, style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = p.accent, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (idx < models.lastIndex) SectionRowDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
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
        Icon(icon, contentDescription = null, tint = p.secondaryText, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    val p = HermesColors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 11.dp),
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
        Text(value, style = MaterialTheme.typography.labelSmall, color = p.primaryText)
    }
}

@Composable
private fun TodoItemRow(item: TodoItem) {
    val p = HermesColors
    val dot = when (item.status.lowercase()) {
        "done" -> p.success
        "in_progress" -> p.accent
        else -> p.tertiaryText
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        StatusDot(dot, 8)
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
            if (item.notes.isNotBlank()) {
                Text(item.notes, style = MaterialTheme.typography.bodySmall, color = p.secondaryText)
            }
        }
        Text(item.status, style = MaterialTheme.typography.labelSmall, color = p.secondaryText)
    }
}

@Composable
private fun TurnErrorCard(message: String, onDismiss: () -> Unit) {
    val p = HermesColors
    Surface(
        color = p.cardBg,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(0.75.dp, p.danger.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Icon(
                Icons.Rounded.Warning,
                contentDescription = null,
                tint = p.danger,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Turn failed", style = MaterialTheme.typography.labelLarge, color = p.danger)
                Text(message, style = MaterialTheme.typography.bodySmall, color = p.primaryText)
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(26.dp)) {
                Icon(
                    Icons.Rounded.Close,
                    contentDescription = "Dismiss error",
                    tint = p.tertiaryText,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ClarifyModalSheet(
    pending: PendingClarifyUi,
    onRespond: (ClarifyResponse) -> Unit,
) {
    val p = HermesColors
    val q = pending.request.questions.firstOrNull()
    var customAnswer by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = { onRespond(ClarifyResponse(emptyMap(), cancelled = true)) },
        containerColor = p.cardBg,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(pending.request.title, style = MaterialTheme.typography.titleMedium, color = p.primaryText)
            if (q != null) {
                Text(q.question, style = MaterialTheme.typography.bodyMedium, color = p.secondaryText)
                if (q.options.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        q.options.forEach { opt ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(p.secondaryBg)
                                    .border(1.dp, p.accent.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .clickable { onRespond(ClarifyResponse(mapOf(q.id to opt))) }
                                    .padding(horizontal = 14.dp, vertical = 9.dp)
                            ) {
                                Text(opt, style = MaterialTheme.typography.bodySmall, color = p.primaryText)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = customAnswer,
                    onValueChange = { customAnswer = it },
                    label = { Text("Or type a custom answer") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { onRespond(ClarifyResponse(emptyMap(), cancelled = true)) },
                        modifier = Modifier.weight(1f),
                    ) { Text("Skip") }
                    Button(
                        onClick = { onRespond(ClarifyResponse(mapOf(q.id to customAnswer.trim()))) },
                        enabled = customAnswer.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = p.accent),
                        modifier = Modifier.weight(1f),
                    ) { Text("Submit", color = Color.White) }
                }
            }
        }
    }
}

@Composable
private fun ArtifactInlineCard(
    artifact: SharedArtifact,
    onPreview: () -> Unit,
    onShare: () -> Unit,
) {
    val p = HermesColors
    GroupedSection {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Icon(Icons.Rounded.Description, contentDescription = null, tint = p.accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("${artifact.title} (${artifact.kind})", style = MaterialTheme.typography.bodyMedium, color = p.primaryText)
                Text(
                    artifact.note.ifBlank { artifact.relativePath },
                    style = MaterialTheme.typography.labelSmall,
                    color = p.secondaryText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            TextButton(onClick = onPreview) { Text("Preview", color = p.accent) }
            IconButton(onClick = onShare, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.IosShare, contentDescription = "Share artifact", tint = p.secondaryText, modifier = Modifier.size(18.dp))
            }
        }
    }
}
