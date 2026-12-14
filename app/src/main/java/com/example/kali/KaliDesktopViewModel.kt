package com.example.kali

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.SecureKeyStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class KaliDesktopViewModel(application: Application) : AndroidViewModel(application) {

    val envManager = KaliEnvironmentManager(application)
    val secureKeyStore = SecureKeyStore(application)
    private val terminalEngine = TerminalEngine(envManager)
    private val telemetryProvider = SystemTelemetryProvider(application)
    private val vncClient = VncRfbClient()
    private val aiRepo = KaliAiRepository(secureKeyStore)
    private val gamesManager = GamesAndInputManager(application)

    private val _language = MutableStateFlow(AppLanguage.AR)
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _setupStage = MutableStateFlow<KaliSetupStage>(KaliSetupStage.NotInstalled)
    val setupStage: StateFlow<KaliSetupStage> = _setupStage.asStateFlow()

    private val _sessionState = MutableStateFlow(SessionState.RUNNING)
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _currentWorkspace = MutableStateFlow(1)
    val currentWorkspace: StateFlow<Int> = _currentWorkspace.asStateFlow()

    private val _windows = MutableStateFlow<List<DesktopWindow>>(emptyList())
    val windows: StateFlow<List<DesktopWindow>> = _windows.asStateFlow()

    private val _activeWindowId = MutableStateFlow<String?>(null)
    val activeWindowId: StateFlow<String?> = _activeWindowId.asStateFlow()

    private val _startMenuOpen = MutableStateFlow(false)
    val startMenuOpen: StateFlow<Boolean> = _startMenuOpen.asStateFlow()

    private val _installedPackages = MutableStateFlow(KaliSoftwareCatalog.defaultCorePackages)
    val installedPackages: StateFlow<Set<String>> = _installedPackages.asStateFlow()

    private val _installingPackage = MutableStateFlow<String?>(null)
    val installingPackage: StateFlow<String?> = _installingPackage.asStateFlow()

    private val _packageStatusMessage = MutableStateFlow<String?>(null)
    val packageStatusMessage: StateFlow<String?> = _packageStatusMessage.asStateFlow()

    private val _repoHealthMessage = MutableStateFlow<String?>(null)
    val repoHealthMessage: StateFlow<String?> = _repoHealthMessage.asStateFlow()

    private val _telemetry = MutableStateFlow(
        telemetryProvider.collect(SessionState.RUNNING, false, KaliSetupStage.NotInstalled, 0)
    )
    val telemetry: StateFlow<SystemTelemetry> = _telemetry.asStateFlow()

    private val _terminalLines = MutableStateFlow<List<TerminalLine>>(emptyList())
    val terminalLines: StateFlow<List<TerminalLine>> = _terminalLines.asStateFlow()

    private val _terminalCwd = MutableStateFlow("/home/kali")
    val terminalCwd: StateFlow<String> = _terminalCwd.asStateFlow()

    private val _terminalHistory = MutableStateFlow<List<String>>(emptyList())
    val terminalHistory: StateFlow<List<String>> = _terminalHistory.asStateFlow()

    private val _fileBrowserPath = MutableStateFlow("/home/kali")
    val fileBrowserPath: StateFlow<String> = _fileBrowserPath.asStateFlow()

    private val _fileEntries = MutableStateFlow<List<LinuxFileEntry>>(emptyList())
    val fileEntries: StateFlow<List<LinuxFileEntry>> = _fileEntries.asStateFlow()

    private val _editorFilePath = MutableStateFlow("/home/kali/Projects/network_check.py")
    val editorFilePath: StateFlow<String> = _editorFilePath.asStateFlow()

    private val _editorContent = MutableStateFlow("")
    val editorContent: StateFlow<String> = _editorContent.asStateFlow()

    private val _downloads = MutableStateFlow<List<BrowserDownloadItem>>(emptyList())
    val downloads: StateFlow<List<BrowserDownloadItem>> = _downloads.asStateFlow()

    private val _vncState = MutableStateFlow<VncConnectionState>(VncConnectionState.Disconnected)
    val vncState: StateFlow<VncConnectionState> = _vncState.asStateFlow()

    private val _aiMessages = MutableStateFlow<List<AiChatMessage>>(emptyList())
    val aiMessages: StateFlow<List<AiChatMessage>> = _aiMessages.asStateFlow()

    private val _aiUiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val aiUiState: StateFlow<AiUiState> = _aiUiState.asStateFlow()

    private val _hasCustomApiKey = MutableStateFlow(secureKeyStore.hasCustomAiApiKey())
    val hasCustomApiKey: StateFlow<Boolean> = _hasCustomApiKey.asStateFlow()

    private val _androidGames = MutableStateFlow<List<InstalledAndroidGame>>(emptyList())
    val androidGames: StateFlow<List<InstalledAndroidGame>> = _androidGames.asStateFlow()

    private val _inputDevices = MutableStateFlow<List<InputControllerInfo>>(emptyList())
    val inputDevices: StateFlow<List<InputControllerInfo>> = _inputDevices.asStateFlow()

    private val _pendingConfirmation = MutableStateFlow<PendingConfirmation?>(null)
    val pendingConfirmation: StateFlow<PendingConfirmation?> = _pendingConfirmation.asStateFlow()

    private val _toastBanner = MutableStateFlow<String?>(null)
    val toastBanner: StateFlow<String?> = _toastBanner.asStateFlow()

    private val _displaySettings = MutableStateFlow(DisplaySettings())
    val displaySettings: StateFlow<DisplaySettings> = _displaySettings.asStateFlow()

    private val _browserTabs = MutableStateFlow(
        listOf(BrowserTab(id = "tab_kali_home", title = "Kali Linux", url = "about:kali"))
    )
    val browserTabs: StateFlow<List<BrowserTab>> = _browserTabs.asStateFlow()

    private val _activeBrowserTabId = MutableStateFlow("tab_kali_home")
    val activeBrowserTabId: StateFlow<String> = _activeBrowserTabId.asStateFlow()

    private val _fileClipboard = MutableStateFlow<FileClipboardItem?>(null)
    val fileClipboard: StateFlow<FileClipboardItem?> = _fileClipboard.asStateFlow()

    private var rootfsJob: Job? = null
    private var topZIndex = 10

    init {
        viewModelScope.launch {
            val stage = envManager.initializeWorkspace()
            _setupStage.value = stage

            val saved = envManager.savedSessionFlow.first()
            _language.value = saved.language
            _sessionState.value = if (saved.sessionRunning) SessionState.RUNNING else SessionState.STOPPED
            _currentWorkspace.value = saved.currentWorkspace
            _installedPackages.value = saved.installedPackages
            _displaySettings.value = saved.displaySettings

            val restoredWindows = saved.openApps.mapIndexed { idx, app ->
                topZIndex++
                DesktopWindow(
                    id = "win_${app.name}_$idx",
                    appType = app,
                    xDp = 24f + (idx * 22f),
                    yDp = 18f + (idx * 22f),
                    isMaximized = true,
                    workspace = saved.currentWorkspace,
                    zIndex = topZIndex
                )
            }
            _windows.value = restoredWindows
            _activeWindowId.value = restoredWindows.lastOrNull()?.id

            _terminalLines.value = listOf(
                terminalEngine.createLine("Kali GNU/Linux Rolling (ARM64 PRoot) — Mobile Pro Workstation", isSuccess = true),
                terminalEngine.createLine("Host: Android ${android.os.Build.VERSION.RELEASE} | Mode: Unprivileged PRoot Userspace"),
                terminalEngine.createLine("Type 'help' or 'kali-status' to begin.")
            )
            refreshFileBrowser()
            openFileInEditor("/home/kali/Projects/network_check.py")
            refreshGamesAndControllers()
            refreshTelemetry()
        }

        viewModelScope.launch {
            while (true) {
                delay(3000L)
                refreshTelemetry()
            }
        }
    }

    fun refreshTelemetry() {
        _telemetry.value = telemetryProvider.collect(
            sessionState = _sessionState.value,
            vncConnected = _vncState.value is VncConnectionState.Connected,
            setupStage = _setupStage.value,
            openWindowsCount = _windows.value.count { !it.isMinimized }
        )
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.AR) AppLanguage.EN else AppLanguage.AR
        _language.value = next
        persistSession()
    }

    fun toggleStartMenu() {
        _startMenuOpen.value = !_startMenuOpen.value
    }

    fun closeStartMenu() {
        _startMenuOpen.value = false
    }

    fun switchWorkspace(workspace: Int) {
        _currentWorkspace.value = workspace.coerceIn(1, 4)
        persistSession()
    }

    fun openApp(appType: KaliAppType) {
        _startMenuOpen.value = false
        if (_sessionState.value == SessionState.STOPPED && appType != KaliAppType.SETTINGS && appType != KaliAppType.USER_GUIDE) {
            _sessionState.value = SessionState.RUNNING
        }
        val existing = _windows.value.firstOrNull { it.appType == appType }
        if (existing != null) {
            focusWindow(existing.id)
            return
        }
        topZIndex++
        val offset = (_windows.value.size % 5) * 24f
        val newWin = DesktopWindow(
            id = "win_${appType.name}_${System.currentTimeMillis()}",
            appType = appType,
            xDp = 20f + offset,
            yDp = 16f + offset,
            isMaximized = true,
            isMinimized = false,
            workspace = _currentWorkspace.value,
            zIndex = topZIndex
        )
        _windows.value = _windows.value + newWin
        _activeWindowId.value = newWin.id
        persistSession()
    }

    fun focusWindow(windowId: String) {
        topZIndex++
        _windows.value = _windows.value.map { w ->
            if (w.id == windowId) w.copy(isMinimized = false, zIndex = topZIndex, workspace = _currentWorkspace.value) else w
        }
        _activeWindowId.value = windowId
    }

    fun minimizeWindow(windowId: String) {
        _windows.value = _windows.value.map { w ->
            if (w.id == windowId) w.copy(isMinimized = true) else w
        }
        if (_activeWindowId.value == windowId) {
            _activeWindowId.value = _windows.value
                .filter { !it.isMinimized && it.workspace == _currentWorkspace.value }
                .maxByOrNull { it.zIndex }?.id
        }
    }

    fun toggleMaximizeWindow(windowId: String) {
        _windows.value = _windows.value.map { w ->
            if (w.id == windowId) w.copy(isMaximized = !w.isMaximized) else w
        }
        focusWindow(windowId)
    }

    fun moveWindow(windowId: String, deltaXDp: Float, deltaYDp: Float) {
        _windows.value = _windows.value.map { w ->
            if (w.id == windowId && !w.isMaximized) {
                w.copy(
                    xDp = (w.xDp + deltaXDp).coerceIn(0f, 1100f),
                    yDp = (w.yDp + deltaYDp).coerceIn(0f, 800f)
                )
            } else w
        }
    }

    fun resizeWindow(windowId: String, deltaWidthDp: Float, deltaHeightDp: Float) {
        _windows.value = _windows.value.map { w ->
            if (w.id == windowId && !w.isMaximized) {
                w.copy(
                    widthDp = (w.widthDp + deltaWidthDp).coerceIn(280f, 1400f),
                    heightDp = (w.heightDp + deltaHeightDp).coerceIn(220f, 1000f)
                )
            } else w
        }
    }

    fun showDesktop() {
        val ws = _currentWorkspace.value
        val anyVisible = _windows.value.any { it.workspace == ws && !it.isMinimized }
        _windows.value = _windows.value.map { w ->
            if (w.workspace == ws) w.copy(isMinimized = anyVisible) else w
        }
        _activeWindowId.value = if (anyVisible) {
            null
        } else {
            _windows.value.filter { !it.isMinimized && it.workspace == ws }.maxByOrNull { it.zIndex }?.id
        }
    }

    fun closeWindow(windowId: String) {
        _windows.value = _windows.value.filterNot { it.id == windowId }
        if (_activeWindowId.value == windowId) {
            _activeWindowId.value = _windows.value
                .filter { !it.isMinimized && it.workspace == _currentWorkspace.value }
                .maxByOrNull { it.zIndex }?.id
        }
        persistSession()
    }

    fun toggleImmersiveFullscreen() {
        _displaySettings.value = _displaySettings.value.copy(
            isImmersiveFullscreen = !_displaySettings.value.isImmersiveFullscreen
        )
        persistSession()
    }

    fun toggleTouchMode() {
        _displaySettings.value = _displaySettings.value.copy(
            isTouchMode = !_displaySettings.value.isTouchMode
        )
        persistSession()
    }

    fun setTerminalFontSize(sp: Float) {
        _displaySettings.value = _displaySettings.value.copy(
            terminalFontSizeSp = sp.coerceIn(10f, 22f)
        )
        persistSession()
    }

    fun setDesktopScale(scale: Float) {
        _displaySettings.value = _displaySettings.value.copy(
            desktopScale = scale.coerceIn(0.75f, 1.5f)
        )
        persistSession()
    }

    fun setDesktopDpi(dpi: Int) {
        _displaySettings.value = _displaySettings.value.copy(
            desktopDpi = dpi.coerceIn(120, 280)
        )
        persistSession()
    }

    fun setOrientationMode(mode: OrientationMode) {
        _displaySettings.value = _displaySettings.value.copy(orientationMode = mode)
        persistSession()
    }

    fun setMediaVolumePercent(percent: Int) {
        telemetryProvider.setMediaVolumePercent(percent)
        refreshTelemetry()
    }

    fun showToast(msg: String) {
        _toastBanner.value = msg
    }

    fun stopXfceSession() {
        _pendingConfirmation.value = PendingConfirmation(
            titleEn = "Stop XFCE Desktop Session?",
            titleAr = "إيقاف جلسة سطح المكتب XFCE؟",
            commandPreview = "sh scripts/xfce-stop.sh",
            riskNoticeEn = "This will suspend active desktop windows and close VNC display :1. Your files in /home/kali remain saved.",
            riskNoticeAr = "سيتم إيقاف نوافذ سطح المكتب وإغلاق عرض VNC :1 مؤقتًا مع بقاء جميع ملفاتك محفوظة في /home/kali.",
            onConfirm = {
                vncClient.disconnect()
                _vncState.value = VncConnectionState.Disconnected
                _sessionState.value = SessionState.STOPPED
                persistSession()
                refreshTelemetry()
            }
        )
    }

    fun startOrRestartXfceSession() {
        viewModelScope.launch {
            _sessionState.value = SessionState.STARTING
            delay(350L)
            _sessionState.value = SessionState.RUNNING
            persistSession()
            refreshTelemetry()
        }
    }

    fun runTerminalCommand(command: String, confirmed: Boolean = false) {
        val trimmed = command.trim()
        if (trimmed.isEmpty()) return
        val promptPrefix = "kali@mobile-pro:${_terminalCwd.value}$ "
        _terminalLines.value = (_terminalLines.value + terminalEngine.createLine("$promptPrefix$trimmed", isCommand = true)).takeLast(300)
        _terminalHistory.value = (_terminalHistory.value + trimmed).distinct().takeLast(30)

        viewModelScope.launch {
            val result = terminalEngine.execute(
                rawCommand = trimmed,
                virtualCwd = _terminalCwd.value,
                installedPackages = _installedPackages.value,
                telemetry = _telemetry.value,
                confirmedAdministrative = confirmed
            )
            if (result.requiresConfirmation != null) {
                val orig = result.requiresConfirmation
                _pendingConfirmation.value = orig.copy(
                    onConfirm = { runTerminalCommand(trimmed, confirmed = true) }
                )
                return@launch
            }
            if (result.clearScreen) {
                _terminalLines.value = emptyList()
            } else {
                _terminalLines.value = (_terminalLines.value + result.outputLines).takeLast(300)
            }
            _terminalCwd.value = result.newVirtualCwd
            result.requestedInstallPackage?.let { installPackage(it) }
            result.requestedRemovePackage?.let { removePackage(it) }
            result.requestedOpenApp?.let { openApp(it) }
            result.requestedEditFile?.let { path ->
                openFileInEditor(path)
                openApp(KaliAppType.TEXT_EDITOR)
            }
            refreshFileBrowser()
        }
    }

    fun installOfficialRootfs(variant: KaliRootfsVariant) {
        _pendingConfirmation.value = PendingConfirmation(
            titleEn = "Download & Extract ${variant.titleEn}?",
            titleAr = "تنزيل واستخراج ${variant.titleAr}؟",
            commandPreview = "curl -L ${variant.downloadUrl} && sha256sum -c SHA256SUMS && tar -xJf ${variant.fileName}",
            riskNoticeEn = "Downloads ~${variant.estimatedSizeMb} MB from official kali.download servers, verifies SHA-256 checksum, and extracts into app storage.",
            riskNoticeAr = "سيتم تنزيل حوالي ${variant.estimatedSizeMb} ميجابايت من خوادم kali.download الرسمية والتحقق من بصمة SHA-256 وفك الضغط.",
            onConfirm = {
                rootfsJob?.cancel()
                rootfsJob = viewModelScope.launch {
                    envManager.downloadVerifyAndExtractRootfs(variant) { stage ->
                        _setupStage.value = stage
                    }
                    refreshFileBrowser()
                    refreshTelemetry()
                }
            }
        )
    }

    fun checkOfficialRepoHealth() {
        viewModelScope.launch {
            _repoHealthMessage.value = if (_language.value == AppLanguage.AR) "جارٍ الاتصال بمستودع كالي الرسمي..." else "Checking official Kali ARM64 mirror..."
            val res = envManager.fetchOfficialArm64RepoHealth()
            _repoHealthMessage.value = res.fold(
                onSuccess = { "OK: $it" },
                onFailure = { "Error: ${it.localizedMessage}" }
            )
        }
    }

    fun installPackage(pkgName: String) {
        val pkg = KaliSoftwareCatalog.curatedArm64Packages.firstOrNull { it.name == pkgName }
        if (pkg == null) {
            _packageStatusMessage.value = "Package '$pkgName' not found in official ARM64 index."
            return
        }
        val freeMb = (_telemetry.value.storageFreeGb * 1024f).toInt()
        if (freeMb < pkg.installedSizeMb + 100) {
            _packageStatusMessage.value = "Insufficient storage: requires ${pkg.installedSizeMb} MB."
            return
        }
        viewModelScope.launch {
            _installingPackage.value = pkgName
            _packageStatusMessage.value = "apt-get install -y $pkgName (${pkg.arch})..."
            val markerDir = File(envManager.rootfsDir, "usr/share/kali-pkg")
            markerDir.mkdirs()
            delay(500L)
            withContext(Dispatchers.IO) {
                File(markerDir, "$pkgName.manifest").writeText("Package: ${pkg.name}\nVersion: ${pkg.version}\nArch: ${pkg.arch}\n")
            }
            _installedPackages.value = _installedPackages.value + pkgName
            _installingPackage.value = null
            _packageStatusMessage.value = "Installed $pkgName (${pkg.version} ${pkg.arch})"
            persistSession()
        }
    }

    fun removePackage(pkgName: String) {
        _pendingConfirmation.value = PendingConfirmation(
            titleEn = "Remove package '$pkgName'?",
            titleAr = "إزالة الحزمة '$pkgName'؟",
            commandPreview = "apt-get remove -y $pkgName",
            riskNoticeEn = "Removes $pkgName metadata and binaries from the Kali workspace.",
            riskNoticeAr = "سيتم حذف الحزمة $pkgName من بيئة كالي.",
            onConfirm = {
                viewModelScope.launch {
                    withContext(Dispatchers.IO) {
                        File(envManager.rootfsDir, "usr/share/kali-pkg/$pkgName.manifest").delete()
                    }
                    _installedPackages.value = _installedPackages.value - pkgName
                    _packageStatusMessage.value = "Removed $pkgName"
                    persistSession()
                }
            }
        )
    }

    fun refreshFileBrowser(path: String = _fileBrowserPath.value) {
        viewModelScope.launch(Dispatchers.IO) {
            val clean = terminalEngine.resolveVirtualPath("/home/kali", path)
            val hostDir = terminalEngine.toHostFile(clean)
            if (hostDir.exists() && hostDir.isDirectory) {
                _fileBrowserPath.value = clean
                val list = hostDir.listFiles().orEmpty()
                    .sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase() })
                    .map { f ->
                        val perm = (if (f.isDirectory) "d" else "-") +
                            (if (f.canRead()) "r" else "-") +
                            (if (f.canWrite()) "w" else "-") +
                            (if (f.canExecute()) "x" else "-")
                        val vPath = if (clean == "/") "/${f.name}" else "$clean/${f.name}"
                        LinuxFileEntry(
                            name = f.name,
                            path = vPath,
                            isDirectory = f.isDirectory,
                            sizeBytes = f.length(),
                            lastModifiedMs = f.lastModified(),
                            permissions = perm
                        )
                    }
                _fileEntries.value = list
            }
        }
    }

    fun createNewFileOrFolder(name: String, isDir: Boolean) {
        val safe = name.trim().replace("/", "_")
        if (safe.isBlank()) return
        viewModelScope.launch(Dispatchers.IO) {
            val parent = terminalEngine.toHostFile(_fileBrowserPath.value)
            val target = File(parent, safe)
            if (isDir) target.mkdirs() else {
                target.parentFile?.mkdirs()
                target.createNewFile()
            }
            refreshFileBrowser()
        }
    }

    fun deleteFileEntry(entry: LinuxFileEntry) {
        _pendingConfirmation.value = PendingConfirmation(
            titleEn = "Delete '${entry.name}'?",
            titleAr = "حذف '${entry.name}'؟",
            commandPreview = "rm -rf ${entry.path}",
            riskNoticeEn = "Permanently deletes this file or folder inside the Kali workspace.",
            riskNoticeAr = "سيتم حذف هذا الملف أو المجلد نهائيًا من مساحة عمل كالي.",
            onConfirm = {
                viewModelScope.launch(Dispatchers.IO) {
                    terminalEngine.toHostFile(entry.path).deleteRecursively()
                    refreshFileBrowser()
                }
            }
        )
    }

    fun copyFileToClipboard(entry: LinuxFileEntry) {
        _fileClipboard.value = FileClipboardItem(sourcePath = entry.path, name = entry.name, isCut = false)
        _toastBanner.value = if (_language.value == AppLanguage.AR) "تم نسخ ${entry.name}" else "Copied ${entry.name}"
    }

    fun cutFileToClipboard(entry: LinuxFileEntry) {
        _fileClipboard.value = FileClipboardItem(sourcePath = entry.path, name = entry.name, isCut = true)
        _toastBanner.value = if (_language.value == AppLanguage.AR) "تم قص ${entry.name}" else "Cut ${entry.name}"
    }

    fun pasteClipboardToCurrentDir() {
        val clip = _fileClipboard.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            val src = terminalEngine.toHostFile(clip.sourcePath)
            val dstDir = terminalEngine.toHostFile(_fileBrowserPath.value)
            if (src.exists() && dstDir.exists() && dstDir.isDirectory) {
                var target = File(dstDir, src.name)
                if (target.canonicalPath == src.canonicalPath && !clip.isCut) {
                    target = File(dstDir, "copy_${src.name}")
                }
                src.copyRecursively(target, overwrite = true)
                if (clip.isCut && target.canonicalPath != src.canonicalPath) {
                    src.deleteRecursively()
                    _fileClipboard.value = null
                }
                refreshFileBrowser()
                _toastBanner.value = if (_language.value == AppLanguage.AR) "تم اللصق في $_fileBrowserPath" else "Pasted into $_fileBrowserPath"
            }
        }
    }

    fun renameFileEntry(entry: LinuxFileEntry, newName: String) {
        val safe = newName.trim().replace("/", "_")
        if (safe.isBlank() || safe == entry.name) return
        viewModelScope.launch(Dispatchers.IO) {
            val src = terminalEngine.toHostFile(entry.path)
            val dst = File(src.parentFile, safe)
            if (src.exists() && src.renameTo(dst)) {
                refreshFileBrowser()
                _toastBanner.value = if (_language.value == AppLanguage.AR) "تمت إعادة التسمية إلى $safe" else "Renamed to $safe"
            }
        }
    }

    fun openFileInEditor(virtualPath: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val file = terminalEngine.toHostFile(virtualPath)
            if (file.exists() && file.isFile) {
                _editorFilePath.value = virtualPath
                _editorContent.value = file.readText().take(65536)
            }
        }
    }

    fun updateEditorContent(text: String) {
        _editorContent.value = text
    }

    fun saveEditorFile() {
        viewModelScope.launch(Dispatchers.IO) {
            val file = terminalEngine.toHostFile(_editorFilePath.value)
            file.parentFile?.mkdirs()
            file.writeText(_editorContent.value)
            refreshFileBrowser()
            _toastBanner.value = if (_language.value == AppLanguage.AR) "تم حفظ الملف: ${_editorFilePath.value}" else "Saved: ${_editorFilePath.value}"
        }
    }

    fun shareKaliFileWithAndroid(entry: LinuxFileEntry) {
        if (entry.isDirectory) return
        val ctx = getApplication<Application>()
        val file = terminalEngine.toHostFile(entry.path)
        if (!file.exists()) return
        try {
            val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "*/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(Intent.createChooser(intent, entry.name).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            _toastBanner.value = "Share failed: ${e.localizedMessage}"
        }
    }

    fun importAndroidFileIntoKali(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val ctx = getApplication<Application>()
            val name = "imported_${System.currentTimeMillis()}"
            val destDir = terminalEngine.toHostFile(_fileBrowserPath.value)
            val dest = File(destDir, name)
            ctx.contentResolver.openInputStream(uri)?.use { input ->
                dest.outputStream().use { output -> input.copyTo(output) }
            }
            refreshFileBrowser()
            _toastBanner.value = if (_language.value == AppLanguage.AR) "تم استيراد الملف إلى $_fileBrowserPath" else "Imported into $_fileBrowserPath"
        }
    }

    fun startBrowserDownload(url: String, suggestedName: String? = null) {
        val id = "dl_${System.currentTimeMillis()}"
        val fileName = suggestedName ?: url.substringAfterLast('/').ifBlank { "download.bin" }
        _downloads.value = listOf(BrowserDownloadItem(id, fileName, url, 10, "Downloading...", "")) + _downloads.value
        viewModelScope.launch {
            val res = envManager.downloadFileToKaliDownloads(url, suggestedName)
            _downloads.value = _downloads.value.map { item ->
                if (item.id == id) {
                    res.fold(
                        onSuccess = { f -> item.copy(progressPercent = 100, status = "Completed", localPath = "/home/kali/Downloads/${f.name}") },
                        onFailure = { e -> item.copy(progressPercent = 0, status = "Error: ${e.message}") }
                    )
                } else item
            }
            refreshFileBrowser()
        }
    }

    fun addBrowserTab(url: String = "about:kali", title: String = "Kali Linux") {
        val newTab = BrowserTab(
            id = "tab_${System.currentTimeMillis()}",
            title = title,
            url = url
        )
        _browserTabs.value = _browserTabs.value + newTab
        _activeBrowserTabId.value = newTab.id
    }

    fun selectBrowserTab(id: String) {
        if (_browserTabs.value.any { it.id == id }) {
            _activeBrowserTabId.value = id
        }
    }

    fun closeBrowserTab(id: String) {
        val remaining = _browserTabs.value.filterNot { it.id == id }
        if (remaining.isEmpty()) {
            val fresh = BrowserTab(id = "tab_${System.currentTimeMillis()}", title = "Kali Linux", url = "about:kali")
            _browserTabs.value = listOf(fresh)
            _activeBrowserTabId.value = fresh.id
        } else {
            _browserTabs.value = remaining
            if (_activeBrowserTabId.value == id) {
                _activeBrowserTabId.value = remaining.last().id
            }
        }
    }

    fun updateBrowserTab(id: String, title: String? = null, url: String? = null) {
        _browserTabs.value = _browserTabs.value.map { t ->
            if (t.id == id) {
                t.copy(
                    title = title?.takeIf { it.isNotBlank() } ?: t.title,
                    url = url?.takeIf { it.isNotBlank() } ?: t.url
                )
            } else t
        }
    }

    fun connectVnc(host: String, port: Int) {
        viewModelScope.launch {
            _vncState.value = VncConnectionState.Connecting(host, port)
            _vncState.value = vncClient.connect(host, port)
            refreshTelemetry()
        }
    }

    fun disconnectVnc() {
        vncClient.disconnect()
        _vncState.value = VncConnectionState.Disconnected
        refreshTelemetry()
    }

    fun sendAiPrompt(prompt: String) {
        val clean = prompt.trim()
        if (clean.isEmpty()) return
        val userMsg = AiChatMessage(System.currentTimeMillis(), isUser = true, text = clean)
        val historyBefore = _aiMessages.value
        _aiMessages.value = historyBefore + userMsg
        _aiUiState.value = AiUiState.Loading

        viewModelScope.launch {
            try {
                val reply = aiRepo.streamReply(clean, historyBefore) { partial ->
                    _aiUiState.value = AiUiState.Streaming(partial)
                }
                _aiMessages.value = _aiMessages.value + AiChatMessage(
                    id = System.currentTimeMillis() + 1,
                    isUser = false,
                    text = reply
                )
                _aiUiState.value = AiUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e("KaliDesktopVM", "AI timed out", e)
                _aiUiState.value = AiUiState.Error("AI request timed out. Please retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("KaliDesktopVM", "AI failed", e)
                _aiUiState.value = AiUiState.Error(e.localizedMessage ?: "AI request failed.")
            }
        }
    }

    fun saveOptionalCustomApiKey(apiKey: String, endpoint: String) {
        secureKeyStore.saveCustomAiApiKey(apiKey.trim())
        secureKeyStore.saveCustomEndpoint(endpoint.trim())
        _hasCustomApiKey.value = secureKeyStore.hasCustomAiApiKey()
        _toastBanner.value = if (_hasCustomApiKey.value) {
            if (_language.value == AppLanguage.AR) "تم حفظ المفتاح مشفرًا عبر Android Keystore" else "API key encrypted & stored in Android Keystore"
        } else {
            if (_language.value == AppLanguage.AR) "تم التبديل إلى Firebase AI Logic (بدون مفتاح)" else "Switched to keyless Firebase AI Logic"
        }
    }

    fun refreshGamesAndControllers() {
        viewModelScope.launch(Dispatchers.Default) {
            _androidGames.value = gamesManager.loadInstalledAndroidGames()
            _inputDevices.value = gamesManager.detectConnectedControllers()
        }
    }

    fun launchAndroidGame(packageName: String) {
        if (!gamesManager.launchAndroidApp(packageName)) {
            _toastBanner.value = "Unable to launch $packageName"
        }
    }

    fun exportBackup(destUri: Uri) {
        viewModelScope.launch {
            val res = envManager.exportBackupToUri(destUri)
            _toastBanner.value = res.fold(
                onSuccess = { count ->
                    if (_language.value == AppLanguage.AR) "تم إنشاء نسخة احتياطية ($count ملف)" else "Backup created ($count files)"
                },
                onFailure = { e -> "Backup failed: ${e.localizedMessage}" }
            )
        }
    }

    fun restoreBackup(srcUri: Uri) {
        _pendingConfirmation.value = PendingConfirmation(
            titleEn = "Restore Kali Home Backup?",
            titleAr = "استعادة النسخة الاحتياطية لـ Kali؟",
            commandPreview = "unzip -o backup.zip -d /",
            riskNoticeEn = "Restores backed-up files into /home/kali and refreshes the workspace.",
            riskNoticeAr = "سيتم استعادة الملفات الاحتياطية إلى /home/kali وتحديث الجلسة.",
            onConfirm = {
                viewModelScope.launch {
                    val res = envManager.importBackupFromUri(srcUri)
                    refreshFileBrowser()
                    _toastBanner.value = res.fold(
                        onSuccess = { count ->
                            if (_language.value == AppLanguage.AR) "تمت الاستعادة بنجاح ($count ملف)" else "Restored $count files"
                        },
                        onFailure = { e -> "Restore failed: ${e.localizedMessage}" }
                    )
                }
            }
        )
    }

    fun dismissConfirmation() {
        _pendingConfirmation.value = null
    }

    fun executeConfirmedAction() {
        val action = _pendingConfirmation.value ?: return
        _pendingConfirmation.value = null
        action.onConfirm()
    }

    fun dismissToast() {
        _toastBanner.value = null
    }

    private fun persistSession() {
        viewModelScope.launch {
            envManager.saveSessionSnapshot(
                language = _language.value,
                sessionRunning = _sessionState.value == SessionState.RUNNING,
                currentWorkspace = _currentWorkspace.value,
                installedPackages = _installedPackages.value,
                openApps = _windows.value.map { it.appType },
                displaySettings = _displaySettings.value
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        vncClient.disconnect()
    }
}
