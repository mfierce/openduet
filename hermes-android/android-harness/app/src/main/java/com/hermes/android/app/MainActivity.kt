package com.hermes.android.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.hermes.android.app.ui.components.HermesDrawerContent
import com.hermes.android.app.ui.components.McpSheet
import com.hermes.android.app.ui.components.MoreSheet
import com.hermes.android.app.ui.screens.AutomationsScreen
import com.hermes.android.app.ui.screens.ChatScreen
import com.hermes.android.app.ui.screens.KnowledgeScreen
import com.hermes.android.app.ui.screens.SettingsScreen
import com.hermes.android.app.ui.theme.HermesColors
import com.hermes.android.app.ui.theme.HermesTheme
import kotlinx.coroutines.launch

/** The four primary surfaces. Chat history lives in the drawer, not in a tab. */
private const val SURFACE_CHAT = "chat"
private const val SURFACE_KNOWLEDGE = "knowledge"
private const val SURFACE_AUTOMATIONS = "automations"
private const val SURFACE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val runtime = (application as HermesApplication).runtime

        setContent {
            val state by runtime.uiState.collectAsState()
            val browserPreview by runtime.browserPreview.collectAsState()
            var surface by rememberSaveable { mutableStateOf(SURFACE_CHAT) }
            var knowledgeTab by rememberSaveable { mutableIntStateOf(0) }
            var showMore by remember { mutableStateOf(false) }
            var showMcp by remember { mutableStateOf(false) }
            val snackbarHostState = remember { SnackbarHostState() }
            val drawerState = rememberDrawerState(DrawerValue.Closed)
            val scope = rememberCoroutineScope()
            val context = LocalContext.current

            LaunchedEffect(state.bannerMessage) {
                val msg = state.bannerMessage
                if (!msg.isNullOrBlank()) {
                    snackbarHostState.showSnackbar(
                        message = msg,
                        withDismissAction = msg.length > 60,
                        duration = if (msg.length > 60) SnackbarDuration.Long else SnackbarDuration.Short,
                    )
                    runtime.dismissBanner()
                }
            }

            // Android 13+ requires an explicit grant before any notification (including the
            // foreground-service activity card) can be shown.
            val notificationPermission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { }
            LaunchedEffect(state.isRunning) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.POST_NOTIFICATIONS
                    ) == PackageManager.PERMISSION_GRANTED
                    if (state.isRunning && !granted) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            HermesTheme(themeMode = state.config.darkThemeMode) {
                val p = HermesColors
                val config = LocalConfiguration.current
                val drawerWidth = ((config.screenWidthDp * 0.82f).dp).coerceAtMost(330.dp)
                val openDrawer: () -> Unit = { scope.launch { drawerState.open() }; Unit }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    scrimColor = Color.Black.copy(alpha = 0.55f),
                    drawerContent = {
                        ModalDrawerSheet(
                            drawerContainerColor = p.background,
                            drawerShape = RoundedCornerShape(0.dp),
                            windowInsets = WindowInsets(0, 0, 0, 0),
                            modifier = Modifier.width(drawerWidth),
                        ) {
                            HermesDrawerContent(
                                state = state,
                                runtime = runtime,
                                currentSurface = surface,
                                onNavigate = { target ->
                                    if (target == "more") showMore = true else surface = target
                                },
                                onOpenMcp = { showMcp = true },
                                onCloseDrawer = { scope.launch { drawerState.close() } },
                            )
                        }
                    },
                ) {
                    Scaffold(
                        containerColor = p.background,
                        snackbarHost = {
                            SnackbarHost(snackbarHostState) { data ->
                                Snackbar(
                                    snackbarData = data,
                                    containerColor = p.cardBg,
                                    contentColor = p.primaryText,
                                    actionColor = p.accent,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                                )
                            }
                        },
                    ) { innerPadding ->
                        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            when (surface) {
                                SURFACE_KNOWLEDGE -> KnowledgeScreen(
                                    state = state,
                                    runtime = runtime,
                                    initialTab = knowledgeTab,
                                    onOpenDrawer = openDrawer,
                                )
                                SURFACE_AUTOMATIONS -> AutomationsScreen(
                                    state = state,
                                    runtime = runtime,
                                    onOpenDrawer = openDrawer,
                                )
                                SURFACE_SETTINGS -> SettingsScreen(
                                    state = state,
                                    runtime = runtime,
                                    onOpenDrawer = openDrawer,
                                    onOpenSkills = { knowledgeTab = 0; surface = SURFACE_KNOWLEDGE },
                                    onOpenMcp = { showMcp = true },
                                )
                                else -> ChatScreen(
                                    state = state,
                                    browserPreview = browserPreview,
                                    runtime = runtime,
                                    onOpenDrawer = openDrawer,
                                    onOpenSettings = { surface = SURFACE_SETTINGS },
                                    onOpenKnowledge = { knowledgeTab = 0; surface = SURFACE_KNOWLEDGE },
                                )
                            }
                        }
                    }
                }

                if (showMore) {
                    MoreSheet(
                        onDismiss = { showMore = false },
                        onSettings = {
                            surface = SURFACE_SETTINGS
                            scope.launch { drawerState.close() }
                        },
                        onSkills = {
                            knowledgeTab = 0
                            surface = SURFACE_KNOWLEDGE
                            scope.launch { drawerState.close() }
                        },
                        onMcp = { showMcp = true },
                    )
                }
                if (showMcp) {
                    McpSheet(state = state, runtime = runtime, onDismiss = { showMcp = false })
                }
            }
        }
    }
}
