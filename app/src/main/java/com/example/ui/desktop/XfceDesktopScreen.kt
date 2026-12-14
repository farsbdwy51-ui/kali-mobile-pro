package com.example.ui.desktop

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.L10n
import com.example.kali.AppLanguage
import com.example.kali.DesktopWindow
import com.example.kali.KaliAppType
import com.example.kali.KaliDesktopViewModel
import com.example.kali.SessionState
import com.example.ui.apps.AiAssistantWindowContent
import com.example.ui.apps.ArabicUserGuideContent
import com.example.ui.apps.FileManagerWindowContent
import com.example.ui.apps.FirefoxWindowContent
import com.example.ui.apps.GamesHubWindowContent
import com.example.ui.apps.SettingsAndBackupContent
import com.example.ui.apps.SoftwareCenterWindowContent
import com.example.ui.apps.SshSftpWindowContent
import com.example.ui.apps.SystemMonitorWindowContent
import com.example.ui.apps.TerminalWindowContent
import com.example.ui.apps.TextEditorWindowContent
import com.example.ui.apps.VncDisplayAndRootfsContent
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KaliAmber
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliBorder
import com.example.ui.theme.KaliCrimson
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliEmerald
import com.example.ui.theme.KaliObsidian
import com.example.ui.theme.KaliPanelBg
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceElevated
import com.example.ui.theme.KaliTextPrimary
import com.example.ui.theme.KaliTextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun XfceDesktopScreen(viewModel: KaliDesktopViewModel) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val setupStage by viewModel.setupStage.collectAsStateWithLifecycle()
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val currentWorkspace by viewModel.currentWorkspace.collectAsStateWithLifecycle()
    val windows by viewModel.windows.collectAsStateWithLifecycle()
    val activeWindowId by viewModel.activeWindowId.collectAsStateWithLifecycle()
    val startMenuOpen by viewModel.startMenuOpen.collectAsStateWithLifecycle()
    val telemetry by viewModel.telemetry.collectAsStateWithLifecycle()
    val installedPackages by viewModel.installedPackages.collectAsStateWithLifecycle()
    val installingPackage by viewModel.installingPackage.collectAsStateWithLifecycle()
    val packageStatusMessage by viewModel.packageStatusMessage.collectAsStateWithLifecycle()
    val repoHealthMessage by viewModel.repoHealthMessage.collectAsStateWithLifecycle()
    val terminalLines by viewModel.terminalLines.collectAsStateWithLifecycle()
    val terminalCwd by viewModel.terminalCwd.collectAsStateWithLifecycle()
    val terminalHistory by viewModel.terminalHistory.collectAsStateWithLifecycle()
    val fileBrowserPath by viewModel.fileBrowserPath.collectAsStateWithLifecycle()
    val fileEntries by viewModel.fileEntries.collectAsStateWithLifecycle()
    val editorFilePath by viewModel.editorFilePath.collectAsStateWithLifecycle()
    val editorContent by viewModel.editorContent.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val vncState by viewModel.vncState.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiUiState by viewModel.aiUiState.collectAsStateWithLifecycle()
    val hasCustomApiKey by viewModel.hasCustomApiKey.collectAsStateWithLifecycle()
    val androidGames by viewModel.androidGames.collectAsStateWithLifecycle()
    val inputDevices by viewModel.inputDevices.collectAsStateWithLifecycle()
    val pendingConfirmation by viewModel.pendingConfirmation.collectAsStateWithLifecycle()
    val toastBanner by viewModel.toastBanner.collectAsStateWithLifecycle()

    var currentTime by remember { mutableStateOf("00:00") }
    LaunchedEffect(Unit) {
        val fmt = SimpleDateFormat("HH:mm", Locale.US)
        while (true) {
            currentTime = fmt.format(Date())
            delay(15_000L)
        }
    }

    LaunchedEffect(toastBanner) {
        if (toastBanner != null) {
            delay(3500L)
            viewModel.dismissToast()
        }
    }

    // BackHandler for secondary overlays / active windows
    val hasVisibleWindow = windows.any { !it.isMinimized && it.workspace == currentWorkspace }
    BackHandler(enabled = startMenuOpen || hasVisibleWindow) {
        if (startMenuOpen) {
            viewModel.closeStartMenu()
        } else {
            activeWindowId?.let { viewModel.minimizeWindow(it) }
        }
    }

    val layoutDir = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(KaliObsidian)
                .onPreviewKeyEvent { keyEvent ->
                    if (keyEvent.type == KeyEventType.KeyDown) {
                        when {
                            keyEvent.isCtrlPressed && keyEvent.isAltPressed && keyEvent.key == Key.T -> {
                                viewModel.openApp(KaliAppType.TERMINAL)
                                true
                            }
                            keyEvent.isAltPressed && keyEvent.key == Key.F4 -> {
                                activeWindowId?.let { viewModel.closeWindow(it) }
                                true
                            }
                            else -> false
                        }
                    } else false
                }
        ) {
            // Kali Dragon Wallpaper Layer
            Image(
                painter = painterResource(id = R.drawable.img_kali_dragon_wallpaper),
                contentDescription = "Kali Dragon Desktop Wallpaper",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                KaliObsidian.copy(alpha = 0.55f),
                                KaliObsidian.copy(alpha = 0.25f),
                                KaliObsidian.copy(alpha = 0.65f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                // XFCE Top Taskbar Panel
                XfceTaskbarPanel(
                    language = language,
                    sessionState = sessionState,
                    currentWorkspace = currentWorkspace,
                    windows = windows,
                    activeWindowId = activeWindowId,
                    isConnected = telemetry.isConnected,
                    cpuPercent = telemetry.cpuUsagePercent,
                    clockText = currentTime,
                    onToggleStartMenu = { viewModel.toggleStartMenu() },
                    onSelectWorkspace = { viewModel.switchWorkspace(it) },
                    onFocusOrToggleWindow = { win ->
                        if (win.id == activeWindowId && !win.isMinimized) {
                            viewModel.minimizeWindow(win.id)
                        } else {
                            viewModel.focusWindow(win.id)
                        }
                    },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onSessionPower = {
                        if (sessionState == SessionState.RUNNING) viewModel.stopXfceSession()
                        else viewModel.startOrRestartXfceSession()
                    }
                )

                // Main Desktop Canvas
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val canvasWidthDp = maxWidth
                    val canvasHeightDp = maxHeight
                    val isCompact = canvasWidthDp < 600.dp

                    if (sessionState == SessionState.STOPPED) {
                        // Suspended XFCE Lock/Session Screen
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = KaliSurface.copy(alpha = 0.94f),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .widthIn(max = 420.dp)
                                    .padding(20.dp)
                                    .border(1.dp, KaliBlue, RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = L10n.pick(language, "جلسة Kali XFCE متوقفة", "Kali XFCE Session Stopped"),
                                        color = KaliCyan,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                    Text(
                                        text = L10n.pick(
                                            language,
                                            "جميع ملفاتك في /home/kali محفوظة بأمان. اضغط لتشغيل سطح المكتب.",
                                            "All user files in /home/kali remain saved. Resume the XFCE session below."
                                        ),
                                        color = KaliTextSecondary,
                                        textAlign = TextAlign.Center,
                                        fontSize = 13.sp
                                    )
                                    Button(
                                        onClick = { viewModel.startOrRestartXfceSession() },
                                        colors = ButtonDefaults.buttonColors(containerColor = KaliEmerald, contentColor = KaliObsidian),
                                        modifier = Modifier.testTag("resume_xfce_button")
                                    ) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(L10n.pick(language, "تشغيل جلسة XFCE", "Start XFCE Session"), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        // Desktop Icons Grid
                        val gridColumns = if (isCompact) 3 else 5
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(gridColumns),
                            contentPadding = PaddingValues(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(KaliAppType.entries, key = { it.name }) { app ->
                                DesktopAppShortcut(
                                    app = app,
                                    language = language,
                                    onClick = { viewModel.openApp(app) }
                                )
                            }
                        }

                        // Multi-Window XFCE Compositor
                        val visibleWindows = windows
                            .filter { !it.isMinimized && it.workspace == currentWorkspace }
                            .sortedBy { it.zIndex }

                        visibleWindows.forEach { win ->
                            val density = LocalDensity.current
                            val winModifier = if (win.isMaximized || isCompact) {
                                Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .zIndex(win.zIndex.toFloat())
                            } else {
                                val xPx = with(density) { win.xDp.dp.toPx().roundToInt() }
                                val yPx = with(density) { win.yDp.dp.toPx().roundToInt() }
                                Modifier
                                    .offset { IntOffset(xPx, yPx) }
                                    .width(win.widthDp.dp.coerceAtMost(canvasWidthDp - 16.dp))
                                    .height(win.heightDp.dp.coerceAtMost(canvasHeightDp - 16.dp))
                                    .zIndex(win.zIndex.toFloat())
                            }

                            XfceWindowFrame(
                                window = win,
                                language = language,
                                isFocused = win.id == activeWindowId,
                                modifier = winModifier,
                                onFocus = { viewModel.focusWindow(win.id) },
                                onMinimize = { viewModel.minimizeWindow(win.id) },
                                onMaximizeToggle = { viewModel.toggleMaximizeWindow(win.id) },
                                onClose = { viewModel.closeWindow(win.id) },
                                onDragDelta = { dxDp, dyDp -> viewModel.moveWindow(win.id, dxDp, dyDp) }
                            ) {
                                when (win.appType) {
                                    KaliAppType.TERMINAL -> TerminalWindowContent(
                                        lines = terminalLines,
                                        cwd = terminalCwd,
                                        history = terminalHistory,
                                        language = language,
                                        onExecuteCommand = { viewModel.runTerminalCommand(it) }
                                    )
                                    KaliAppType.FIREFOX -> FirefoxWindowContent(
                                        language = language,
                                        downloads = downloads,
                                        onStartDownload = { url, name -> viewModel.startBrowserDownload(url, name) }
                                    )
                                    KaliAppType.FILE_MANAGER -> FileManagerWindowContent(
                                        language = language,
                                        currentPath = fileBrowserPath,
                                        entries = fileEntries,
                                        onNavigate = { viewModel.refreshFileBrowser(it) },
                                        onCreateItem = { name, isDir -> viewModel.createNewFileOrFolder(name, isDir) },
                                        onOpenInEditor = { path ->
                                            viewModel.openFileInEditor(path)
                                            viewModel.openApp(KaliAppType.TEXT_EDITOR)
                                        },
                                        onDeleteItem = { viewModel.deleteFileEntry(it) },
                                        onShareWithAndroid = { viewModel.shareKaliFileWithAndroid(it) },
                                        onImportFromAndroid = { viewModel.importAndroidFileIntoKali(it) }
                                    )
                                    KaliAppType.TEXT_EDITOR -> TextEditorWindowContent(
                                        language = language,
                                        filePath = editorFilePath,
                                        content = editorContent,
                                        onContentChange = { viewModel.updateEditorContent(it) },
                                        onSave = { viewModel.saveEditorFile() }
                                    )
                                    KaliAppType.SOFTWARE_CENTER -> SoftwareCenterWindowContent(
                                        language = language,
                                        installedPackages = installedPackages,
                                        installingPackage = installingPackage,
                                        statusMessage = packageStatusMessage,
                                        repoHealthMessage = repoHealthMessage,
                                        freeStorageGb = telemetry.storageFreeGb,
                                        isArm64Host = telemetry.isArm64,
                                        onCheckRepo = { viewModel.checkOfficialRepoHealth() },
                                        onInstall = { viewModel.installPackage(it) },
                                        onRemove = { viewModel.removePackage(it) }
                                    )
                                    KaliAppType.SYSTEM_MONITOR -> SystemMonitorWindowContent(
                                        language = language,
                                        telemetry = telemetry,
                                        onRefresh = { viewModel.refreshTelemetry() }
                                    )
                                    KaliAppType.VNC_DISPLAY -> VncDisplayAndRootfsContent(
                                        language = language,
                                        setupStage = setupStage,
                                        sessionState = sessionState,
                                        vncState = vncState,
                                        onInstallRootfs = { viewModel.installOfficialRootfs(it) },
                                        onStartOrRestartSession = { viewModel.startOrRestartXfceSession() },
                                        onStopSession = { viewModel.stopXfceSession() },
                                        onConnectVnc = { h, p -> viewModel.connectVnc(h, p) },
                                        onDisconnectVnc = { viewModel.disconnectVnc() }
                                    )
                                    KaliAppType.AI_ASSISTANT -> AiAssistantWindowContent(
                                        language = language,
                                        messages = aiMessages,
                                        uiState = aiUiState,
                                        hasCustomApiKey = hasCustomApiKey,
                                        onSendPrompt = { viewModel.sendAiPrompt(it) },
                                        onSaveOptionalApiKey = { k, e -> viewModel.saveOptionalCustomApiKey(k, e) }
                                    )
                                    KaliAppType.GAMES_HUB -> GamesHubWindowContent(
                                        language = language,
                                        androidGames = androidGames,
                                        inputDevices = inputDevices,
                                        installedLinuxPackages = installedPackages,
                                        onRefresh = { viewModel.refreshGamesAndControllers() },
                                        onLaunchAndroidGame = { viewModel.launchAndroidGame(it) },
                                        onInstallLinuxGame = { viewModel.installPackage(it) }
                                    )
                                    KaliAppType.SSH_SFTP -> SshSftpWindowContent(
                                        language = language,
                                        onRunTerminalCommand = {
                                            viewModel.runTerminalCommand(it)
                                            viewModel.openApp(KaliAppType.TERMINAL)
                                        }
                                    )
                                    KaliAppType.SETTINGS -> SettingsAndBackupContent(
                                        language = language,
                                        onToggleLanguage = { viewModel.toggleLanguage() },
                                        onExportBackup = { viewModel.exportBackup(it) },
                                        onRestoreBackup = { viewModel.restoreBackup(it) }
                                    )
                                    KaliAppType.USER_GUIDE -> ArabicUserGuideContent(language = language)
                                }
                            }
                        }
                    }

                    // Whisker Start Menu Overlay
                    androidx.compose.animation.AnimatedVisibility(
                        visible = startMenuOpen,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.zIndex(999f)
                    ) {
                        WhiskerStartMenuOverlay(
                            language = language,
                            onDismiss = { viewModel.closeStartMenu() },
                            onLaunchApp = { viewModel.openApp(it) },
                            onRestartSession = {
                                viewModel.closeStartMenu()
                                viewModel.startOrRestartXfceSession()
                            },
                            onStopSession = {
                                viewModel.closeStartMenu()
                                viewModel.stopXfceSession()
                            }
                        )
                    }

                    // Toast Notification Banner
                    if (toastBanner != null) {
                        Surface(
                            color = KaliSurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(14.dp)
                                .border(1.dp, KaliCyan, RoundedCornerShape(10.dp))
                                .zIndex(1000f)
                        ) {
                            Text(
                                text = toastBanner.orEmpty(),
                                color = KaliTextPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }

            // Administrative Confirmation Dialog (Security Rule)
            if (pendingConfirmation != null) {
                val conf = pendingConfirmation!!
                AlertDialog(
                    onDismissRequest = { viewModel.dismissConfirmation() },
                    containerColor = KaliSurface,
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Shield, contentDescription = null, tint = KaliAmber)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (language == AppLanguage.AR) conf.titleAr else conf.titleEn,
                                color = KaliTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (language == AppLanguage.AR) conf.riskNoticeAr else conf.riskNoticeEn,
                                color = KaliTextSecondary,
                                fontSize = 13.sp
                            )
                            Surface(color = KaliObsidian, shape = RoundedCornerShape(6.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = conf.commandPreview,
                                    color = KaliCyan,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = { viewModel.executeConfirmedAction() },
                            colors = ButtonDefaults.buttonColors(containerColor = KaliBlue),
                            modifier = Modifier.testTag("confirm_admin_action_button")
                        ) {
                            Text(L10n.confirm(language))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissConfirmation() }) {
                            Text(L10n.cancel(language))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun XfceTaskbarPanel(
    language: AppLanguage,
    sessionState: SessionState,
    currentWorkspace: Int,
    windows: List<DesktopWindow>,
    activeWindowId: String?,
    isConnected: Boolean,
    cpuPercent: Int,
    clockText: String,
    onToggleStartMenu: () -> Unit,
    onSelectWorkspace: (Int) -> Unit,
    onFocusOrToggleWindow: (DesktopWindow) -> Unit,
    onToggleLanguage: () -> Unit,
    onSessionPower: () -> Unit
) {
    Surface(
        color = KaliPanelBg.copy(alpha = 0.96f),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .border(0.5.dp, KaliBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Whisker / Start Menu Button
            Surface(
                color = KaliBlue.copy(alpha = 0.22f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .height(38.dp)
                    .border(1.dp, KaliBlue, RoundedCornerShape(6.dp))
                    .clickable { onToggleStartMenu() }
                    .testTag("xfce_start_menu_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_art),
                        contentDescription = "Kali Menu",
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = L10n.startMenuLabel(language),
                        color = KaliTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Workspaces 1..4
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                (1..4).forEach { ws ->
                    Surface(
                        color = if (ws == currentWorkspace) KaliCyan.copy(alpha = 0.28f) else KaliSurface,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .size(width = 26.dp, height = 32.dp)
                            .clickable { onSelectWorkspace(ws) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$ws",
                                color = if (ws == currentWorkspace) KaliCyan else KaliTextSecondary,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Active Window Task Pills
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                windows.filter { it.workspace == currentWorkspace }.forEach { win ->
                    val isActive = win.id == activeWindowId && !win.isMinimized
                    Surface(
                        color = if (isActive) KaliSurfaceElevated else KaliSurface,
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier
                            .height(34.dp)
                            .border(
                                1.dp,
                                if (isActive) KaliCyan else KaliBorder,
                                RoundedCornerShape(5.dp)
                            )
                            .clickable { onFocusOrToggleWindow(win) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = win.appType.icon(),
                                contentDescription = null,
                                tint = win.appType.accentColor(),
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (language == AppLanguage.AR) win.appType.titleAr else win.appType.titleEn,
                                color = KaliTextPrimary,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // System Tray
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
                    contentDescription = "Network status",
                    tint = if (isConnected) KaliEmerald else KaliCrimson,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${cpuPercent}%",
                    color = KaliCyan,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp
                )
                Surface(
                    color = KaliSurfaceElevated,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .clickable { onToggleLanguage() }
                        .testTag("taskbar_language_button")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
                        Text(
                            text = if (language == AppLanguage.AR) "EN" else "AR",
                            color = KaliAmber,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
                Text(
                    text = clockText,
                    color = KaliTextPrimary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp
                )
                IconButton(
                    onClick = onSessionPower,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("taskbar_power_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Session power",
                        tint = if (sessionState == SessionState.RUNNING) KaliEmerald else KaliCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DesktopAppShortcut(
    app: KaliAppType,
    language: AppLanguage,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag("desktop_icon_${app.name.lowercase()}")
    ) {
        Surface(
            color = KaliSurface.copy(alpha = 0.85f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .size(54.dp)
                .border(1.dp, app.accentColor().copy(alpha = 0.55f), RoundedCornerShape(14.dp))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = app.icon(),
                    contentDescription = app.titleEn,
                    tint = app.accentColor(),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (language == AppLanguage.AR) app.titleAr else app.titleEn,
            color = KaliTextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 14.sp
        )
    }
}

@Composable
private fun XfceWindowFrame(
    window: DesktopWindow,
    language: AppLanguage,
    isFocused: Boolean,
    modifier: Modifier,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onMaximizeToggle: () -> Unit,
    onClose: () -> Unit,
    onDragDelta: (Float, Float) -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    Surface(
        color = KaliObsidian,
        shape = RoundedCornerShape(10.dp),
        tonalElevation = 8.dp,
        modifier = modifier
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = if (isFocused) KaliBlue else KaliBorder,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable { onFocus() }
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // xfwm4 Titlebar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .background(if (isFocused) KaliSurfaceElevated else KaliPanelBg)
                    .pointerInput(window.id, window.isMaximized) {
                        if (!window.isMaximized) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val dxDp = with(density) { dragAmount.x.toDp().value }
                                val dyDp = with(density) { dragAmount.y.toDp().value }
                                onDragDelta(dxDp, dyDp)
                            }
                        }
                    }
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = window.appType.icon(),
                    contentDescription = null,
                    tint = window.appType.accentColor(),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (language == AppLanguage.AR) window.appType.titleAr else window.appType.titleEn,
                    color = KaliTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onMinimize, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.Minimize, contentDescription = "Minimize", tint = KaliTextSecondary, modifier = Modifier.size(16.dp))
                }
                IconButton(onClick = onMaximizeToggle, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Default.CropSquare, contentDescription = "Maximize", tint = KaliTextSecondary, modifier = Modifier.size(15.dp))
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("close_window_${window.appType.name.lowercase()}")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = KaliCrimson, modifier = Modifier.size(16.dp))
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                content()
            }
        }
    }
}

@Composable
private fun WhiskerStartMenuOverlay(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onLaunchApp: (KaliAppType) -> Unit,
    onRestartSession: () -> Unit,
    onStopSession: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filteredApps = remember(query) {
        val q = query.trim().lowercase()
        KaliAppType.entries.filter {
            q.isEmpty() || it.titleEn.lowercase().contains(q) || it.titleAr.contains(q)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable { onDismiss() }
    ) {
        Surface(
            color = KaliPanelBg.copy(alpha = 0.97f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .widthIn(max = 390.dp)
                .fillMaxHeight(0.84f)
                .padding(10.dp)
                .border(1.dp, KaliBlue, RoundedCornerShape(12.dp))
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = L10n.pick(language, "قائمة تطبيقات Kali XFCE", "Kali XFCE Applications"),
                    color = KaliCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = L10n.prootNotice(language),
                    color = KaliAmber,
                    fontSize = 11.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    label = { Text(L10n.searchPlaceholder(language)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_menu_search_input")
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(filteredApps, key = { it.name }) { app ->
                        Surface(
                            color = KaliSurface,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onLaunchApp(app) }
                                .testTag("start_menu_app_${app.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = app.icon(),
                                    contentDescription = null,
                                    tint = app.accentColor(),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == AppLanguage.AR) app.titleAr else app.titleEn,
                                        color = KaliTextPrimary,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = if (language == AppLanguage.AR) app.category.labelAr else app.category.labelEn,
                                        color = KaliTextSecondary,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onRestartSession,
                        colors = ButtonDefaults.buttonColors(containerColor = KaliSurfaceElevated),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(L10n.pick(language, "إعادة تشغيل", "Restart"), fontSize = 12.sp)
                    }
                    Button(
                        onClick = onStopSession,
                        colors = ButtonDefaults.buttonColors(containerColor = KaliCrimson),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(L10n.pick(language, "إيقاف", "Stop"), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
