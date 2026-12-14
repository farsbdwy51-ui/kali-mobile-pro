package com.example.ui.desktop

import androidx.activity.compose.BackHandler
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropSquare
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Minimize
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import com.example.kali.AppCategory
import com.example.kali.AppLanguage
import com.example.kali.DesktopWindow
import com.example.kali.KaliAppType
import com.example.kali.KaliDesktopViewModel
import com.example.kali.OrientationMode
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
    val fileClipboard by viewModel.fileClipboard.collectAsStateWithLifecycle()
    val editorFilePath by viewModel.editorFilePath.collectAsStateWithLifecycle()
    val editorContent by viewModel.editorContent.collectAsStateWithLifecycle()
    val browserTabs by viewModel.browserTabs.collectAsStateWithLifecycle()
    val activeBrowserTabId by viewModel.activeBrowserTabId.collectAsStateWithLifecycle()
    val downloads by viewModel.downloads.collectAsStateWithLifecycle()
    val vncState by viewModel.vncState.collectAsStateWithLifecycle()
    val aiMessages by viewModel.aiMessages.collectAsStateWithLifecycle()
    val aiUiState by viewModel.aiUiState.collectAsStateWithLifecycle()
    val hasCustomApiKey by viewModel.hasCustomApiKey.collectAsStateWithLifecycle()
    val androidGames by viewModel.androidGames.collectAsStateWithLifecycle()
    val inputDevices by viewModel.inputDevices.collectAsStateWithLifecycle()
    val pendingConfirmation by viewModel.pendingConfirmation.collectAsStateWithLifecycle()
    val toastBanner by viewModel.toastBanner.collectAsStateWithLifecycle()
    val displaySettings by viewModel.displaySettings.collectAsStateWithLifecycle()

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
            delay(3200L)
            viewModel.dismissToast()
        }
    }

    val hasVisibleWindow = windows.any { !it.isMinimized && it.workspace == currentWorkspace }
    BackHandler(enabled = startMenuOpen || hasVisibleWindow) {
        if (startMenuOpen) {
            viewModel.closeStartMenu()
        } else {
            activeWindowId?.let { viewModel.minimizeWindow(it) }
        }
    }

    val layoutDir = if (language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr
    val insetsModifier = if (displaySettings.isImmersiveFullscreen) {
        Modifier.fillMaxSize()
    } else {
        Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    }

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
            // Fullscreen Kali Dragon Wallpaper Layer (zero black margins)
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
                                KaliObsidian.copy(alpha = 0.30f),
                                KaliObsidian.copy(alpha = 0.14f),
                                KaliObsidian.copy(alpha = 0.38f)
                            )
                        )
                    )
            )

            Column(modifier = insetsModifier) {
                // XFCE Top Panel (Applications | Workspaces | Quick Tray | Volume | Battery | Fullscreen | Rotation | Language | Clock | Power)
                XfceTopPanel(
                    language = language,
                    sessionState = sessionState,
                    currentWorkspace = currentWorkspace,
                    isConnected = telemetry.isConnected,
                    batteryPercent = telemetry.batteryPercent,
                    isCharging = telemetry.isCharging,
                    volumePercent = telemetry.volumePercent,
                    isImmersive = displaySettings.isImmersiveFullscreen,
                    orientationMode = displaySettings.orientationMode,
                    prootReady = setupStage is com.example.kali.KaliSetupStage.FullRootfsReady ||
                        setupStage is com.example.kali.KaliSetupStage.BootstrapReady,
                    clockText = currentTime,
                    onToggleStartMenu = { viewModel.toggleStartMenu() },
                    onSelectWorkspace = { viewModel.switchWorkspace(it) },
                    onLaunchApp = { viewModel.openApp(it) },
                    onSetVolume = { viewModel.setMediaVolumePercent(it) },
                    onToggleFullscreen = { viewModel.toggleImmersiveFullscreen() },
                    onCycleOrientation = {
                        val next = when (displaySettings.orientationMode) {
                            OrientationMode.AUTO -> OrientationMode.LANDSCAPE
                            OrientationMode.LANDSCAPE -> OrientationMode.PORTRAIT
                            OrientationMode.PORTRAIT -> OrientationMode.AUTO
                        }
                        viewModel.setOrientationMode(next)
                    },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onSessionPower = {
                        if (sessionState == SessionState.RUNNING) viewModel.stopXfceSession()
                        else viewModel.startOrRestartXfceSession()
                    }
                )

                // Fullscreen Interactive Desktop Workspace
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .pointerInput(displaySettings.desktopScale) {
                            detectTransformGestures { _, _, zoom, _ ->
                                if (zoom != 1f) {
                                    viewModel.setDesktopScale(displaySettings.desktopScale * zoom)
                                }
                            }
                        }
                ) {
                    val canvasWidthDp = maxWidth
                    val canvasHeightDp = maxHeight
                    val isWideOrDesktopMode = canvasWidthDp >= 600.dp || !displaySettings.isTouchMode

                    if (sessionState == SessionState.STOPPED) {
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
                        // Responsive Desktop App Shortcuts Grid
                        val gridColumns = when {
                            canvasWidthDp >= 840.dp -> 6
                            canvasWidthDp >= 560.dp -> 5
                            else -> 3
                        }
                        val scaledPadding = (12f * displaySettings.desktopScale).dp.coerceIn(6.dp, 20.dp)
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(gridColumns),
                            contentPadding = PaddingValues(scaledPadding),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(KaliAppType.entries, key = { it.name }) { app ->
                                DesktopAppShortcut(
                                    app = app,
                                    language = language,
                                    scale = displaySettings.desktopScale,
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
                            val forceFullWindow = win.isMaximized || !isWideOrDesktopMode
                            val winModifier = if (forceFullWindow) {
                                Modifier
                                    .fillMaxSize()
                                    .zIndex(win.zIndex.toFloat())
                            } else {
                                val xPx = with(density) { win.xDp.dp.toPx().roundToInt() }
                                val yPx = with(density) { win.yDp.dp.toPx().roundToInt() }
                                Modifier
                                    .offset { IntOffset(xPx, yPx) }
                                    .width((win.widthDp * displaySettings.desktopScale).dp.coerceAtMost(canvasWidthDp - 8.dp))
                                    .height((win.heightDp * displaySettings.desktopScale).dp.coerceAtMost(canvasHeightDp - 8.dp))
                                    .zIndex(win.zIndex.toFloat())
                            }

                            XfceWindowFrame(
                                window = win,
                                language = language,
                                isFocused = win.id == activeWindowId,
                                isMaximizedLayout = forceFullWindow,
                                isTouchMode = displaySettings.isTouchMode,
                                modifier = winModifier,
                                onFocus = { viewModel.focusWindow(win.id) },
                                onMinimize = { viewModel.minimizeWindow(win.id) },
                                onMaximizeToggle = { viewModel.toggleMaximizeWindow(win.id) },
                                onClose = { viewModel.closeWindow(win.id) },
                                onDragDelta = { dxDp, dyDp -> viewModel.moveWindow(win.id, dxDp, dyDp) },
                                onResizeDelta = { dwDp, dhDp -> viewModel.resizeWindow(win.id, dwDp, dhDp) }
                            ) {
                                when (win.appType) {
                                    KaliAppType.TERMINAL -> TerminalWindowContent(
                                        lines = terminalLines,
                                        cwd = terminalCwd,
                                        history = terminalHistory,
                                        language = language,
                                        fontSizeSp = displaySettings.terminalFontSizeSp,
                                        isTouchMode = displaySettings.isTouchMode,
                                        onAdjustFontSize = { viewModel.setTerminalFontSize(it) },
                                        onNotify = { viewModel.showToast(it) },
                                        onExecuteCommand = { viewModel.runTerminalCommand(it) }
                                    )
                                    KaliAppType.FIREFOX -> FirefoxWindowContent(
                                        language = language,
                                        tabs = browserTabs,
                                        activeTabId = activeBrowserTabId,
                                        downloads = downloads,
                                        onAddTab = { u, t -> viewModel.addBrowserTab(u, t) },
                                        onSelectTab = { viewModel.selectBrowserTab(it) },
                                        onCloseTab = { viewModel.closeBrowserTab(it) },
                                        onUpdateTab = { id, t, u -> viewModel.updateBrowserTab(id, t, u) },
                                        onStartDownload = { url, name -> viewModel.startBrowserDownload(url, name) },
                                        onToggleWindowFullscreen = { viewModel.toggleMaximizeWindow(win.id) },
                                        onNotify = { viewModel.showToast(it) }
                                    )
                                    KaliAppType.FILE_MANAGER -> FileManagerWindowContent(
                                        language = language,
                                        currentPath = fileBrowserPath,
                                        entries = fileEntries,
                                        clipboardItem = fileClipboard,
                                        onNavigate = { viewModel.refreshFileBrowser(it) },
                                        onCreateItem = { name, isDir -> viewModel.createNewFileOrFolder(name, isDir) },
                                        onOpenInEditor = { path ->
                                            viewModel.openFileInEditor(path)
                                            viewModel.openApp(KaliAppType.TEXT_EDITOR)
                                        },
                                        onCopyItem = { viewModel.copyFileToClipboard(it) },
                                        onCutItem = { viewModel.cutFileToClipboard(it) },
                                        onPasteHere = { viewModel.pasteClipboardToCurrentDir() },
                                        onRenameItem = { entry, newName -> viewModel.renameFileEntry(entry, newName) },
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
                                        displaySettings = displaySettings,
                                        onToggleImmersiveFullscreen = { viewModel.toggleImmersiveFullscreen() },
                                        onToggleTouchMode = { viewModel.toggleTouchMode() },
                                        onTerminalFontSizeChange = { viewModel.setTerminalFontSize(it) },
                                        onDesktopScaleChange = { viewModel.setDesktopScale(it) },
                                        onDesktopDpiChange = { viewModel.setDesktopDpi(it) },
                                        onOrientationModeChange = { viewModel.setOrientationMode(it) },
                                        onToggleLanguage = { viewModel.toggleLanguage() },
                                        onExportBackup = { viewModel.exportBackup(it) },
                                        onRestoreBackup = { viewModel.restoreBackup(it) }
                                    )
                                    KaliAppType.USER_GUIDE -> ArabicUserGuideContent(language = language)
                                }
                            }
                        }
                    }

                    // Two-Pane Whisker Applications Menu Overlay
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
                                .padding(12.dp)
                                .border(1.dp, KaliCyan, RoundedCornerShape(10.dp))
                                .zIndex(1000f)
                        ) {
                            Text(
                                text = toastBanner.orEmpty(),
                                color = KaliTextPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                // Bottom XFCE Dock & Window Taskbar (Show Desktop + Pinned Launchers + Open Window Tabs)
                XfceBottomDock(
                    language = language,
                    currentWorkspace = currentWorkspace,
                    windows = windows,
                    activeWindowId = activeWindowId,
                    onShowDesktop = { viewModel.showDesktop() },
                    onLaunchApp = { viewModel.openApp(it) },
                    onFocusOrToggleWindow = { win ->
                        if (win.id == activeWindowId && !win.isMinimized) {
                            viewModel.minimizeWindow(win.id)
                        } else {
                            viewModel.focusWindow(win.id)
                        }
                    }
                )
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
private fun XfceTopPanel(
    language: AppLanguage,
    sessionState: SessionState,
    currentWorkspace: Int,
    isConnected: Boolean,
    batteryPercent: Int,
    isCharging: Boolean,
    volumePercent: Int,
    isImmersive: Boolean,
    orientationMode: OrientationMode,
    prootReady: Boolean,
    clockText: String,
    onToggleStartMenu: () -> Unit,
    onSelectWorkspace: (Int) -> Unit,
    onLaunchApp: (KaliAppType) -> Unit,
    onSetVolume: (Int) -> Unit,
    onToggleFullscreen: () -> Unit,
    onCycleOrientation: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSessionPower: () -> Unit
) {
    var showVolumePopup by remember { mutableStateOf(false) }

    Surface(
        color = KaliPanelBg.copy(alpha = 0.96f),
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .border(0.5.dp, KaliBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Kali Dragon Applications Button
            Surface(
                color = KaliBlue.copy(alpha = 0.24f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .height(32.dp)
                    .border(1.dp, KaliBlue, RoundedCornerShape(6.dp))
                    .clickable { onToggleStartMenu() }
                    .testTag("xfce_start_menu_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_art),
                        contentDescription = "Kali Menu",
                        modifier = Modifier.size(18.dp).clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = L10n.startMenuLabel(language),
                        color = KaliTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            // Workspaces 1..4
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                (1..4).forEach { ws ->
                    Surface(
                        color = if (ws == currentWorkspace) KaliCyan.copy(alpha = 0.28f) else KaliSurface,
                        shape = RoundedCornerShape(4.dp),
                        modifier = Modifier
                            .size(width = 24.dp, height = 28.dp)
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

            // Quick Panel Launchers
            listOf(KaliAppType.TERMINAL, KaliAppType.FIREFOX, KaliAppType.FILE_MANAGER).forEach { app ->
                IconButton(onClick = { onLaunchApp(app) }, modifier = Modifier.size(28.dp)) {
                    Icon(app.icon(), contentDescription = app.titleEn, tint = app.accentColor(), modifier = Modifier.size(16.dp))
                }
            }

            // Kali PRoot Status Badge
            Surface(
                color = KaliSurface,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier.border(0.5.dp, KaliBorder, RoundedCornerShape(4.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(if (prootReady) KaliEmerald else KaliAmber, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PRoot", color = KaliCyan, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                }
            }

            // Network Indicator
            Icon(
                imageVector = if (isConnected) Icons.Default.Wifi else Icons.Default.WifiOff,
                contentDescription = "Network status",
                tint = if (isConnected) KaliEmerald else KaliCrimson,
                modifier = Modifier.size(16.dp)
            )

            // Interactive Volume Control
            Box {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .clickable { showVolumePopup = !showVolumePopup }
                        .padding(horizontal = 4.dp, vertical = 3.dp)
                        .testTag("taskbar_volume_button")
                ) {
                    Icon(
                        imageVector = if (volumePercent == 0) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "Volume",
                        tint = KaliCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "${volumePercent}%",
                        color = KaliTextSecondary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp
                    )
                }
                DropdownMenu(
                    expanded = showVolumePopup,
                    onDismissRequest = { showVolumePopup = false },
                    containerColor = KaliSurfaceElevated
                ) {
                    Column(modifier = Modifier.width(200.dp).padding(12.dp)) {
                        Text(
                            text = L10n.pick(language, "مستوى الصوت: ${volumePercent}%", "Volume: ${volumePercent}%"),
                            color = KaliCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = volumePercent.toFloat(),
                            onValueChange = { onSetVolume(it.toInt()) },
                            valueRange = 0f..100f,
                            colors = SliderDefaults.colors(thumbColor = KaliCyan, activeTrackColor = KaliBlue)
                        )
                    }
                }
            }

            // Battery Indicator
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.testTag("taskbar_battery_indicator")
            ) {
                Icon(
                    imageVector = if (isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                    contentDescription = "Battery",
                    tint = if (batteryPercent > 20) KaliEmerald else KaliCrimson,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${batteryPercent}%",
                    color = KaliTextPrimary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp
                )
            }

            // Fullscreen Immersive Quick Toggle
            IconButton(
                onClick = onToggleFullscreen,
                modifier = Modifier.size(28.dp).testTag("taskbar_fullscreen_button")
            ) {
                Icon(
                    imageVector = if (isImmersive) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    contentDescription = "Fullscreen Toggle",
                    tint = KaliCyan,
                    modifier = Modifier.size(17.dp)
                )
            }

            // Orientation Quick Cycle
            Surface(
                color = KaliSurfaceElevated,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .height(26.dp)
                    .clickable(onClick = onCycleOrientation)
                    .testTag("taskbar_orientation_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ScreenRotation, contentDescription = "Rotate", tint = KaliAmber, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = when (orientationMode) {
                            OrientationMode.AUTO -> "AUTO"
                            OrientationMode.LANDSCAPE -> "LAND"
                            OrientationMode.PORTRAIT -> "PORT"
                        },
                        color = KaliTextPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 9.sp
                    )
                }
            }

            // Language Toggle (AR / EN)
            Surface(
                color = KaliSurfaceElevated,
                shape = RoundedCornerShape(4.dp),
                modifier = Modifier
                    .height(26.dp)
                    .clickable { onToggleLanguage() }
                    .testTag("taskbar_language_button")
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 7.dp)) {
                    Text(
                        text = if (language == AppLanguage.AR) "EN" else "AR",
                        color = KaliAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }

            // Clock
            Text(
                text = clockText,
                color = KaliTextPrimary,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp
            )

            // Session Power
            IconButton(
                onClick = onSessionPower,
                modifier = Modifier.size(28.dp).testTag("taskbar_power_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PowerSettingsNew,
                    contentDescription = "Session power",
                    tint = if (sessionState == SessionState.RUNNING) KaliEmerald else KaliCrimson,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun XfceBottomDock(
    language: AppLanguage,
    currentWorkspace: Int,
    windows: List<DesktopWindow>,
    activeWindowId: String?,
    onShowDesktop: () -> Unit,
    onLaunchApp: (KaliAppType) -> Unit,
    onFocusOrToggleWindow: (DesktopWindow) -> Unit
) {
    val pinnedApps = remember {
        listOf(
            KaliAppType.TERMINAL,
            KaliAppType.FIREFOX,
            KaliAppType.FILE_MANAGER,
            KaliAppType.SOFTWARE_CENTER,
            KaliAppType.AI_ASSISTANT,
            KaliAppType.SETTINGS
        )
    }

    Surface(
        color = KaliPanelBg.copy(alpha = 0.96f),
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .border(0.5.dp, KaliBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Show Desktop Button
            Surface(
                color = KaliSurfaceElevated,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .height(32.dp)
                    .border(0.8.dp, KaliBorder, RoundedCornerShape(6.dp))
                    .clickable(onClick = onShowDesktop)
                    .testTag("bottom_dock_show_desktop")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.DesktopWindows, contentDescription = "Show Desktop", tint = KaliCyan, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = L10n.pick(language, "سطح المكتب", "Desktop"),
                        color = KaliTextPrimary,
                        fontSize = 10.sp
                    )
                }
            }

            // Pinned Kali Dock Launchers
            pinnedApps.forEach { app ->
                val isOpen = windows.any { it.appType == app && it.workspace == currentWorkspace }
                Surface(
                    color = if (isOpen) KaliBlue.copy(alpha = 0.22f) else KaliSurface,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .size(34.dp)
                        .border(
                            0.8.dp,
                            if (isOpen) app.accentColor() else KaliBorder,
                            RoundedCornerShape(6.dp)
                        )
                        .clickable { onLaunchApp(app) }
                        .testTag("dock_app_${app.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(app.icon(), contentDescription = app.titleEn, tint = app.accentColor(), modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Active Window Taskbar Tabs
            windows.filter { it.workspace == currentWorkspace }.forEach { win ->
                val isActive = win.id == activeWindowId && !win.isMinimized
                Surface(
                    color = if (isActive) KaliSurfaceElevated else KaliSurface,
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .height(32.dp)
                        .border(1.dp, if (isActive) KaliCyan else KaliBorder, RoundedCornerShape(6.dp))
                        .clickable { onFocusOrToggleWindow(win) }
                        .testTag("taskbar_win_${win.appType.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(win.appType.icon(), contentDescription = null, tint = win.appType.accentColor(), modifier = Modifier.size(14.dp))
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
    }
}

@Composable
private fun DesktopAppShortcut(
    app: KaliAppType,
    language: AppLanguage,
    scale: Float,
    onClick: () -> Unit
) {
    val boxSize = (54f * scale).dp.coerceIn(44.dp, 74.dp)
    val iconSize = (28f * scale).dp.coerceIn(22.dp, 38.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp)
            .testTag("desktop_icon_${app.name.lowercase()}")
    ) {
        Surface(
            color = KaliSurface.copy(alpha = 0.85f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .size(boxSize)
                .border(1.dp, app.accentColor().copy(alpha = 0.6f), RoundedCornerShape(14.dp))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = app.icon(),
                    contentDescription = app.titleEn,
                    tint = app.accentColor(),
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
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
    isMaximizedLayout: Boolean,
    isTouchMode: Boolean,
    modifier: Modifier,
    onFocus: () -> Unit,
    onMinimize: () -> Unit,
    onMaximizeToggle: () -> Unit,
    onClose: () -> Unit,
    onDragDelta: (Float, Float) -> Unit,
    onResizeDelta: (Float, Float) -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val shape = if (isMaximizedLayout) RoundedCornerShape(0.dp) else RoundedCornerShape(10.dp)
    Surface(
        color = KaliObsidian,
        shape = shape,
        tonalElevation = 8.dp,
        modifier = modifier
            .border(
                width = if (isFocused) 1.dp else 0.5.dp,
                color = if (isFocused) KaliBlue else KaliBorder,
                shape = shape
            )
            .clickable { onFocus() }
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // xfwm4 Titlebar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isTouchMode) 38.dp else 32.dp)
                        .background(if (isFocused) KaliSurfaceElevated else KaliPanelBg)
                        .pointerInput(window.id, isMaximizedLayout) {
                            if (!isMaximizedLayout) {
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
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.AR) window.appType.titleAr else window.appType.titleEn,
                        color = KaliTextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onMinimize, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Minimize, contentDescription = "Minimize", tint = KaliTextSecondary, modifier = Modifier.size(15.dp))
                    }
                    IconButton(onClick = onMaximizeToggle, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.CropSquare, contentDescription = "Maximize", tint = KaliTextSecondary, modifier = Modifier.size(14.dp))
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("close_window_${window.appType.name.lowercase()}")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = KaliCrimson, modifier = Modifier.size(15.dp))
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

            // Corner Resize Handle for Floating Desktop Windows
            if (!isMaximizedLayout) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(26.dp)
                        .background(KaliSurfaceElevated.copy(alpha = 0.85f), RoundedCornerShape(topStart = 6.dp))
                        .pointerInput(window.id) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val dwDp = with(density) { dragAmount.x.toDp().value }
                                val dhDp = with(density) { dragAmount.y.toDp().value }
                                onResizeDelta(dwDp, dhDp)
                            }
                        }
                        .testTag("resize_window_${window.appType.name.lowercase()}")
                ) {
                    Icon(Icons.Default.DragHandle, contentDescription = "Resize", tint = KaliCyan, modifier = Modifier.size(14.dp))
                }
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
    var selectedCategory by remember { mutableStateOf<AppCategory?>(null) }

    val filteredApps = remember(query, selectedCategory) {
        val q = query.trim().lowercase()
        KaliAppType.entries.filter { app ->
            val matchesQuery = q.isEmpty() || app.titleEn.lowercase().contains(q) || app.titleAr.contains(q)
            val matchesCat = q.isNotEmpty() || selectedCategory == null || app.category == selectedCategory
            matchesQuery && matchesCat
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.45f))
            .clickable { onDismiss() }
    ) {
        Surface(
            color = KaliPanelBg.copy(alpha = 0.98f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .widthIn(max = 460.dp)
                .fillMaxHeight(0.86f)
                .padding(8.dp)
                .border(1.dp, KaliBlue, RoundedCornerShape(12.dp))
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = L10n.pick(language, "قائمة تطبيقات Kali XFCE", "Kali XFCE Applications"),
                    color = KaliCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = L10n.prootNotice(language),
                    color = KaliAmber,
                    fontSize = 10.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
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

                // Authentic Two-Pane Whisker Menu (Left: Categories | Right: Apps)
                Row(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .width(136.dp)
                            .fillMaxHeight()
                            .background(KaliObsidian.copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        item {
                            val allSelected = selectedCategory == null
                            Surface(
                                color = if (allSelected) KaliBlue.copy(alpha = 0.3f) else Color.Transparent,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedCategory = null }
                            ) {
                                Text(
                                    text = L10n.pick(language, "كل التطبيقات", "All Apps"),
                                    color = if (allSelected) KaliCyan else KaliTextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                                )
                            }
                        }
                        items(AppCategory.entries, key = { it.name }) { cat ->
                            val isSelected = selectedCategory == cat
                            Surface(
                                color = if (isSelected) KaliBlue.copy(alpha = 0.3f) else Color.Transparent,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedCategory = cat }
                            ) {
                                Text(
                                    text = if (language == AppLanguage.AR) cat.labelAr else cat.labelEn,
                                    color = if (isSelected) KaliCyan else KaliTextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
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
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = app.icon(),
                                        contentDescription = null,
                                        tint = app.accentColor(),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (language == AppLanguage.AR) app.titleAr else app.titleEn,
                                            color = KaliTextPrimary,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "kali@mobile-pro",
                        color = KaliCyan,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onRestartSession,
                        colors = ButtonDefaults.buttonColors(containerColor = KaliSurfaceElevated)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(L10n.pick(language, "إعادة تشغيل", "Restart"), fontSize = 11.sp)
                    }
                    Button(
                        onClick = onStopSession,
                        colors = ButtonDefaults.buttonColors(containerColor = KaliCrimson)
                    ) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(L10n.pick(language, "إيقاف", "Stop"), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
