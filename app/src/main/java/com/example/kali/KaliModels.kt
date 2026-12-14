package com.example.kali

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class AppLanguage { AR, EN }

enum class KaliAppType(
    val titleEn: String,
    val titleAr: String,
    val category: AppCategory
) {
    TERMINAL("Terminal", "الطرفية", AppCategory.SYSTEM),
    FIREFOX("Firefox ESR", "متصفح فايرفوكس", AppCategory.INTERNET),
    FILE_MANAGER("File Manager", "مدير الملفات", AppCategory.SYSTEM),
    TEXT_EDITOR("Mousepad Editor", "محرر النصوص", AppCategory.DEVELOPMENT),
    SOFTWARE_CENTER("Software Center", "متجر البرامج", AppCategory.SYSTEM),
    SYSTEM_MONITOR("System Monitor", "مراقب النظام", AppCategory.SYSTEM),
    AI_ASSISTANT("Kali AI Assistant", "المساعد الذكي", AppCategory.AI),
    GAMES_HUB("Games & Input Hub", "مركز الألعاب", AppCategory.GAMES),
    SSH_SFTP("SSH / SFTP Client", "عميل SSH / SFTP", AppCategory.INTERNET),
    VNC_DISPLAY("VNC / Display", "شاشة VNC والرسوميات", AppCategory.SYSTEM),
    SETTINGS("Kali Settings", "إعدادات كالي", AppCategory.SETTINGS),
    USER_GUIDE("Manual & Tests", "الدليل والاختبارات", AppCategory.SETTINGS)
}

enum class AppCategory(val labelEn: String, val labelAr: String) {
    SYSTEM("System & Shell", "النظام والطرفية"),
    INTERNET("Internet & Remote", "الإنترنت والاتصال"),
    DEVELOPMENT("Development", "التطوير والبرمجة"),
    AI("AI Assistant", "المساعد الذكي"),
    GAMES("Games & Controllers", "الألعاب ووحدات التحكم"),
    SETTINGS("Settings & Docs", "الإعدادات والدليل")
}

data class DesktopWindow(
    val id: String,
    val appType: KaliAppType,
    val xDp: Float = 24f,
    val yDp: Float = 20f,
    val widthDp: Float = 680f,
    val heightDp: Float = 480f,
    val isMaximized: Boolean = true,
    val isMinimized: Boolean = false,
    val workspace: Int = 1,
    val zIndex: Int = 1
)

enum class KaliRootfsVariant(
    val id: String,
    val titleEn: String,
    val titleAr: String,
    val fileName: String,
    val downloadUrl: String,
    val sha256SumsUrl: String,
    val estimatedSizeMb: Int
) {
    NANO(
        id = "nano",
        titleEn = "Kali NetHunter ARM64 Nano (Official)",
        titleAr = "كالي نت هنتر ARM64 نانو (رسمي)",
        fileName = "kali-nethunter-rootfs-nano-arm64.tar.xz",
        downloadUrl = "https://kali.download/nethunter-images/current/rootfs/kali-nethunter-rootfs-nano-arm64.tar.xz",
        sha256SumsUrl = "https://kali.download/nethunter-images/current/rootfs/SHA256SUMS",
        estimatedSizeMb = 210
    ),
    MINIMAL(
        id = "minimal",
        titleEn = "Kali NetHunter ARM64 Minimal (Official)",
        titleAr = "كالي نت هنتر ARM64 الأساسي (رسمي)",
        fileName = "kali-nethunter-rootfs-minimal-arm64.tar.xz",
        downloadUrl = "https://kali.download/nethunter-images/current/rootfs/kali-nethunter-rootfs-minimal-arm64.tar.xz",
        sha256SumsUrl = "https://kali.download/nethunter-images/current/rootfs/SHA256SUMS",
        estimatedSizeMb = 560
    ),
    FULL(
        id = "full",
        titleEn = "Kali NetHunter ARM64 Full + XFCE (Official)",
        titleAr = "كالي نت هنتر ARM64 الكامل مع XFCE (رسمي)",
        fileName = "kali-nethunter-rootfs-full-arm64.tar.xz",
        downloadUrl = "https://kali.download/nethunter-images/current/rootfs/kali-nethunter-rootfs-full-arm64.tar.xz",
        sha256SumsUrl = "https://kali.download/nethunter-images/current/rootfs/SHA256SUMS",
        estimatedSizeMb = 1650
    )
}

sealed interface KaliSetupStage {
    data object NotInstalled : KaliSetupStage
    data object BootstrapReady : KaliSetupStage
    data class Downloading(val bytesRead: Long, val totalBytes: Long, val fileName: String) : KaliSetupStage
    data class VerifyingSha256(val fileName: String) : KaliSetupStage
    data class Extracting(val entriesCount: Int, val currentEntry: String) : KaliSetupStage
    data class Configuring(val stepLabel: String) : KaliSetupStage
    data class FullRootfsReady(
        val variantId: String,
        val sha256: String,
        val extractedFiles: Int,
        val diskUsageMb: Long
    ) : KaliSetupStage
    data class Error(val message: String) : KaliSetupStage
}

enum class SessionState { STOPPED, STARTING, RUNNING, PAUSED }

data class KaliPackage(
    val name: String,
    val version: String,
    val arch: String = "arm64",
    val downloadSizeMb: Int,
    val installedSizeMb: Int,
    val categoryEn: String,
    val categoryAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val dependencies: List<String> = emptyList(),
    val arm64Compatible: Boolean = true,
    val compatibilityNote: String = ""
)

data class ProcessInfo(
    val pid: Int,
    val user: String,
    val name: String,
    val cpuPercent: Float,
    val memoryMb: Float,
    val state: String
)

enum class OrientationMode { AUTO, LANDSCAPE, PORTRAIT }

data class DisplaySettings(
    val isImmersiveFullscreen: Boolean = true,
    val isTouchMode: Boolean = true,
    val terminalFontSizeSp: Float = 13f,
    val desktopScale: Float = 1.0f,
    val desktopDpi: Int = 160,
    val orientationMode: OrientationMode = OrientationMode.AUTO
)

data class BrowserTab(
    val id: String,
    val title: String,
    val url: String
)

data class FileClipboardItem(
    val sourcePath: String,
    val name: String,
    val isCut: Boolean
)

data class SystemTelemetry(
    val cpuCores: Int,
    val cpuUsagePercent: Int,
    val primaryAbi: String,
    val isArm64: Boolean,
    val ramTotalMb: Long,
    val ramUsedMb: Long,
    val storageTotalGb: Float,
    val storageFreeGb: Float,
    val networkType: String,
    val isConnected: Boolean,
    val ipAddress: String,
    val batteryPercent: Int,
    val isCharging: Boolean,
    val volumePercent: Int,
    val androidVersion: String,
    val sdkInt: Int,
    val kernelRelease: String,
    val linuxDistro: String,
    val prootStatus: String,
    val xfceStatus: String,
    val vncStatus: String,
    val processes: List<ProcessInfo>
)

data class TerminalLine(
    val id: Long,
    val text: String,
    val isCommand: Boolean = false,
    val isError: Boolean = false,
    val isSuccess: Boolean = false
)

data class LinuxFileEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
    val lastModifiedMs: Long,
    val permissions: String
)

data class BrowserDownloadItem(
    val id: String,
    val fileName: String,
    val url: String,
    val progressPercent: Int,
    val status: String,
    val localPath: String
)

data class InstalledAndroidGame(
    val packageName: String,
    val label: String,
    val isDeclaredGame: Boolean
)

data class LinuxGameEntry(
    val packageName: String,
    val title: String,
    val genreEn: String,
    val genreAr: String,
    val descriptionEn: String,
    val descriptionAr: String,
    val arm64Native: Boolean,
    val compatibilityLayer: String,
    val sizeMb: Int
)

data class InputControllerInfo(
    val deviceId: Int,
    val name: String,
    val isGamepad: Boolean,
    val isKeyboard: Boolean,
    val isMouse: Boolean
)

data class PendingConfirmation(
    val titleEn: String,
    val titleAr: String,
    val commandPreview: String,
    val riskNoticeEn: String,
    val riskNoticeAr: String,
    val onConfirm: () -> Unit
)
