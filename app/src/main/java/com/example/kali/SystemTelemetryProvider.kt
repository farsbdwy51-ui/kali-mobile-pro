package com.example.kali

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.StatFs
import android.system.Os
import java.io.File
import java.net.Inet4Address
import java.net.NetworkInterface

class SystemTelemetryProvider(private val context: Context) {

    fun collect(
        sessionState: SessionState,
        vncConnected: Boolean,
        setupStage: KaliSetupStage,
        openWindowsCount: Int
    ): SystemTelemetry {
        val cores = Runtime.getRuntime().availableProcessors().coerceAtLeast(1)
        val primaryAbi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"
        val isArm64 = Build.SUPPORTED_ABIS.any { it.contains("arm64", ignoreCase = true) }

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)
        val (totalRamMb, usedRamMb) = if (memInfo.totalMem > 0L) {
            val total = memInfo.totalMem / (1024L * 1024L)
            val avail = memInfo.availMem / (1024L * 1024L)
            total to (total - avail).coerceAtLeast(0L)
        } else {
            readProcMemInfoMb()
        }

        val stat = StatFs(context.filesDir.absolutePath)
        val totalBytes = stat.blockCountLong * stat.blockSizeLong
        val freeBytes = stat.availableBlocksLong * stat.blockSizeLong
        val totalGb = totalBytes / (1024f * 1024f * 1024f)
        val freeGb = freeBytes / (1024f * 1024f * 1024f)

        val (netType, isConnected) = readNetworkStatus()
        val ipAddress = readLocalIpAddress()
        val cpuLoad = readCpuUsagePercent(cores)

        val uname = try {
            Os.uname()
        } catch (_: Exception) {
            null
        }
        val kernelRelease = uname?.let { "${it.sysname} ${it.release} (${it.machine})" }
            ?: "Linux ARM64 (${System.getProperty("os.version") ?: "5.x"})"

        val prootStatus = when (setupStage) {
            is KaliSetupStage.FullRootfsReady -> "PRoot ARM64 Userspace Ready"
            is KaliSetupStage.BootstrapReady -> "PRoot Workspace Initialized"
            is KaliSetupStage.Downloading -> "Downloading Rootfs..."
            is KaliSetupStage.Extracting -> "Extracting Rootfs..."
            else -> "Pending Rootfs Setup"
        }

        val xfceStatus = when (sessionState) {
            SessionState.RUNNING -> "Active (xfce4-session)"
            SessionState.STARTING -> "Starting..."
            SessionState.PAUSED -> "Suspended"
            SessionState.STOPPED -> "Stopped"
        }

        val vncStatus = if (vncConnected) {
            "RFB 3.8 Connected (127.0.0.1:5901)"
        } else if (sessionState == SessionState.RUNNING) {
            "In-App XFCE Compositor (:1)"
        } else {
            "Standby (:1 / 5901)"
        }

        val appHeapMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024f * 1024f)
        val processes = buildList {
            add(ProcessInfo(1, "kali", "proot-init", 0.4f, 6.2f, if (sessionState == SessionState.RUNNING) "S" else "I"))
            if (sessionState == SessionState.RUNNING) {
                add(ProcessInfo(104, "kali", "dbus-daemon", 0.3f, 8.4f, "S"))
                add(ProcessInfo(118, "kali", "xfce4-session", 1.8f, 42.5f, "S"))
                add(ProcessInfo(125, "kali", "xfwm4", 2.1f, 34.0f, "R"))
                add(ProcessInfo(131, "kali", "xfce4-panel", 1.2f, 28.6f, "S"))
                add(ProcessInfo(142, "kali", "Xtigervnc :1", if (vncConnected) 3.4f else 0.6f, 24.0f, "S"))
            }
            add(ProcessInfo(android.os.Process.myPid(), "u0_a", "kali.mobile.pro", cpuLoad.coerceAtLeast(2) * 0.4f, appHeapMb, "R"))
            if (openWindowsCount > 0) {
                add(ProcessInfo(210 + openWindowsCount, "kali", "xfce-windows ($openWindowsCount)", openWindowsCount * 1.1f, openWindowsCount * 14.5f, "S"))
            }
        }

        val (batteryPct, isCharging) = readBatteryStatus()
        val volumePct = readMediaVolumePercent()

        return SystemTelemetry(
            cpuCores = cores,
            cpuUsagePercent = cpuLoad,
            primaryAbi = primaryAbi,
            isArm64 = isArm64,
            ramTotalMb = totalRamMb,
            ramUsedMb = usedRamMb,
            storageTotalGb = totalGb,
            storageFreeGb = freeGb,
            networkType = netType,
            isConnected = isConnected,
            ipAddress = ipAddress,
            batteryPercent = batteryPct,
            isCharging = isCharging,
            volumePercent = volumePct,
            androidVersion = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
            sdkInt = Build.VERSION.SDK_INT,
            kernelRelease = kernelRelease,
            linuxDistro = "Kali GNU/Linux Rolling (aarch64)",
            prootStatus = prootStatus,
            xfceStatus = xfceStatus,
            vncStatus = vncStatus,
            processes = processes
        )
    }

    fun setMediaVolumePercent(percent: Int) {
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = ((percent.coerceIn(0, 100) / 100f) * max).toInt().coerceIn(0, max)
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        } catch (_: Exception) { }
    }

    private fun readMediaVolumePercent(): Int {
        return try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val current = am.getStreamVolume(AudioManager.STREAM_MUSIC)
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            ((current * 100f) / max).toInt().coerceIn(0, 100)
        } catch (_: Exception) {
            70
        }
    }

    private fun readBatteryStatus(): Pair<Int, Boolean> {
        return try {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
            val pct = if (level >= 0 && scale > 0) {
                ((level * 100f) / scale).toInt().coerceIn(0, 100)
            } else {
                val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
                bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).takeIf { it in 0..100 } ?: 100
            }
            pct to charging
        } catch (_: Exception) {
            100 to false
        }
    }

    private fun readNetworkStatus(): Pair<String, Boolean> {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return "Offline" to false
        val caps = cm.getNetworkCapabilities(network) ?: return "Offline" to false
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val type = when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> "VPN"
            else -> "Connected"
        }
        return type to hasInternet
    }

    private fun readLocalIpAddress(): String {
        return try {
            val interfaces = NetworkInterface.getNetworkInterfaces() ?: return "127.0.0.1"
            for (intf in interfaces) {
                if (!intf.isUp || intf.isLoopback) continue
                for (addr in intf.inetAddresses) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        return addr.hostAddress ?: "127.0.0.1"
                    }
                }
            }
            "127.0.0.1"
        } catch (_: Exception) {
            "127.0.0.1"
        }
    }

    private fun readCpuUsagePercent(cores: Int): Int {
        return try {
            val loadAvg = File("/proc/loadavg")
            if (loadAvg.canRead()) {
                val first = loadAvg.readText().trim().split(" ").firstOrNull()?.toFloatOrNull()
                if (first != null) {
                    return ((first / cores) * 100f).toInt().coerceIn(4, 98)
                }
            }
            val usedHeap = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()
            val maxHeap = Runtime.getRuntime().maxMemory().coerceAtLeast(1L)
            ((usedHeap * 100L) / maxHeap).toInt().coerceIn(5, 65)
        } catch (_: Exception) {
            14
        }
    }

    private fun readProcMemInfoMb(): Pair<Long, Long> {
        return try {
            val memFile = File("/proc/meminfo")
            if (memFile.canRead()) {
                var totalKb = 0L
                var availKb = 0L
                memFile.forEachLine { line ->
                    when {
                        line.startsWith("MemTotal:") ->
                            totalKb = line.filter { it.isDigit() }.toLongOrNull() ?: 0L
                        line.startsWith("MemAvailable:") ->
                            availKb = line.filter { it.isDigit() }.toLongOrNull() ?: 0L
                    }
                }
                if (totalKb > 0L) {
                    val totalMb = totalKb / 1024L
                    val availMb = availKb / 1024L
                    return totalMb to (totalMb - availMb).coerceAtLeast(0L)
                }
            }
            val maxMb = (Runtime.getRuntime().maxMemory() / (1024L * 1024L)).coerceAtLeast(256L)
            val usedMb = ((Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) / (1024L * 1024L)).coerceAtLeast(32L)
            maxMb to usedMb
        } catch (_: Exception) {
            512L to 128L
        }
    }
}
