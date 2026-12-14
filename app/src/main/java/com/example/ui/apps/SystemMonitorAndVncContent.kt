package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.L10n
import com.example.kali.AppLanguage
import com.example.kali.KaliRootfsVariant
import com.example.kali.KaliSetupStage
import com.example.kali.SessionState
import com.example.kali.SystemTelemetry
import com.example.kali.VncConnectionState
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KaliAmber
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliBorder
import com.example.ui.theme.KaliCrimson
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliEmerald
import com.example.ui.theme.KaliObsidian
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceElevated
import com.example.ui.theme.KaliTextPrimary
import com.example.ui.theme.KaliTextSecondary

@Composable
fun SystemMonitorWindowContent(
    language: AppLanguage,
    telemetry: SystemTelemetry,
    onRefresh: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliObsidian)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = L10n.pick(language, "لوحة مراقبة النظام الحقيقية", "Real-Time System Monitor"),
                    color = KaliCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                OutlinedButton(onClick = onRefresh) {
                    Text(L10n.pick(language, "تحديث", "Refresh"))
                }
            }
        }

        item {
            MetricBarCard(
                title = L10n.pick(language, "المعالج (CPU)", "CPU (${telemetry.cpuCores} Cores • ${telemetry.primaryAbi})"),
                valueText = "${telemetry.cpuUsagePercent}%",
                progress = telemetry.cpuUsagePercent / 100f,
                accent = KaliCyan
            )
        }

        item {
            val ramFrac = if (telemetry.ramTotalMb > 0) telemetry.ramUsedMb.toFloat() / telemetry.ramTotalMb.toFloat() else 0f
            MetricBarCard(
                title = L10n.pick(language, "الذاكرة (RAM)", "Memory (RAM)"),
                valueText = "${telemetry.ramUsedMb} MB / ${telemetry.ramTotalMb} MB",
                progress = ramFrac,
                accent = KaliEmerald
            )
        }

        item {
            val usedGb = (telemetry.storageTotalGb - telemetry.storageFreeGb).coerceAtLeast(0f)
            val storFrac = if (telemetry.storageTotalGb > 0f) usedGb / telemetry.storageTotalGb else 0f
            MetricBarCard(
                title = L10n.pick(language, "التخزين (Storage)", "Internal Storage"),
                valueText = "%.1f GB free / %.1f GB total".format(telemetry.storageFreeGb, telemetry.storageTotalGb),
                progress = storFrac,
                accent = KaliAmber
            )
        }

        item {
            Surface(
                color = KaliSurface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, KaliBorder, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = L10n.pick(language, "بيانات البيئة والخدمات", "Environment & Kali Services"),
                        color = KaliBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    InfoLine("Linux Version", telemetry.linuxDistro)
                    InfoLine("Kernel", telemetry.kernelRelease)
                    InfoLine("Android Host", telemetry.androidVersion)
                    InfoLine("ARM64 Compatible", if (telemetry.isArm64) "Yes (${telemetry.primaryAbi})" else "No (${telemetry.primaryAbi})")
                    InfoLine("Network", "${telemetry.networkType} • ${telemetry.ipAddress}")
                    InfoLine("PRoot Mode", telemetry.prootStatus)
                    InfoLine("XFCE Service", telemetry.xfceStatus)
                    InfoLine("VNC Display", telemetry.vncStatus)
                }
            }
        }

        item {
            Text(
                text = L10n.pick(language, "العمليات الجارية (Running Processes)", "Running Processes"),
                color = KaliTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        items(telemetry.processes) { proc ->
            Surface(
                color = KaliSurfaceElevated,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${proc.pid}", color = KaliCyan, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp, modifier = Modifier.width(54.dp))
                    Text(proc.name, color = KaliTextPrimary, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Text("${proc.cpuPercent}% CPU", color = KaliEmerald, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("%.1f MB".format(proc.memoryMb), color = KaliAmber, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun MetricBarCard(title: String, valueText: String, progress: Float, accent: Color) {
    Surface(
        color = KaliSurface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(0.5.dp, KaliBorder, RoundedCornerShape(10.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(title, color = KaliTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Text(valueText, color = accent, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = accent,
                trackColor = KaliSurfaceElevated
            )
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = KaliTextSecondary, fontSize = 12.sp)
        Text(value, color = KaliTextPrimary, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
    }
}

@Composable
fun VncDisplayAndRootfsContent(
    language: AppLanguage,
    setupStage: KaliSetupStage,
    sessionState: SessionState,
    vncState: VncConnectionState,
    onInstallRootfs: (KaliRootfsVariant) -> Unit,
    onStartOrRestartSession: () -> Unit,
    onStopSession: () -> Unit,
    onConnectVnc: (String, Int) -> Unit,
    onDisconnectVnc: () -> Unit
) {
    var vncHost by remember { mutableStateOf("127.0.0.1") }
    var vncPort by remember { mutableStateOf("5901") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliObsidian)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                color = KaliSurface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, KaliBorder, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = L10n.pick(language, "إدارة جلسة XFCE والـ PRoot", "XFCE Desktop & PRoot Session Control"),
                        color = KaliCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = L10n.prootNotice(language),
                        color = KaliAmber,
                        fontSize = 12.sp
                    )
                    Text(
                        text = when (setupStage) {
                            is KaliSetupStage.FullRootfsReady ->
                                "Full ARM64 Rootfs (${setupStage.variantId}) • SHA256: ${setupStage.sha256.take(16)}... • ${setupStage.extractedFiles} files (${setupStage.diskUsageMb} MB)"
                            is KaliSetupStage.BootstrapReady ->
                                L10n.pick(language, "مساحة عمل PRoot مفعلة وجاهزة للتشغيل الفوري", "PRoot workspace bootstrapped & active")
                            is KaliSetupStage.Downloading ->
                                "Downloading ${setupStage.fileName}: ${setupStage.bytesRead / (1024 * 1024)} MB"
                            is KaliSetupStage.VerifyingSha256 -> "Verifying SHA-256: ${setupStage.fileName}"
                            is KaliSetupStage.Extracting -> "Extracting (${setupStage.entriesCount}): ${setupStage.currentEntry}"
                            is KaliSetupStage.Configuring -> setupStage.stepLabel
                            is KaliSetupStage.Error -> "Error: ${setupStage.message}"
                            KaliSetupStage.NotInstalled -> "Initializing..."
                        },
                        color = KaliEmerald,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onStartOrRestartSession,
                            colors = ButtonDefaults.buttonColors(containerColor = KaliEmerald, contentColor = KaliObsidian),
                            modifier = Modifier.testTag("session_start_restart_button")
                        ) {
                            Text(
                                if (sessionState == SessionState.RUNNING)
                                    L10n.pick(language, "إعادة تشغيل XFCE", "Restart XFCE")
                                else L10n.pick(language, "تشغيل XFCE", "Start XFCE")
                            )
                        }
                        Button(
                            onClick = onStopSession,
                            colors = ButtonDefaults.buttonColors(containerColor = KaliCrimson),
                            modifier = Modifier.testTag("session_stop_button")
                        ) {
                            Text(L10n.pick(language, "إيقاف الجلسة", "Stop Session"))
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = KaliSurface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, KaliBorder, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = L10n.pick(language, "تنزيل Kali ARM64 Rootfs الرسمي (kali.download)", "Official Kali ARM64 Rootfs Installer"),
                        color = KaliBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = L10n.pick(
                            language,
                            "يتم التنزيل مباشرة من خوادم kali.download الرسمية مع التحقق من بصمة SHA256SUMS وفك ضغط tar.xz.",
                            "Downloads directly from official kali.download servers, verifies SHA256SUMS, and extracts .tar.xz."
                        ),
                        color = KaliTextSecondary,
                        fontSize = 12.sp
                    )
                    KaliRootfsVariant.entries.forEach { variant ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(KaliSurfaceElevated, RoundedCornerShape(8.dp))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    if (language == AppLanguage.AR) variant.titleAr else variant.titleEn,
                                    color = KaliTextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                                Text(
                                    "${variant.fileName} (~${variant.estimatedSizeMb} MB)",
                                    color = KaliTextSecondary,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp
                                )
                            }
                            Button(
                                onClick = { onInstallRootfs(variant) },
                                modifier = Modifier.testTag("install_rootfs_${variant.id}")
                            ) {
                                Text(L10n.pick(language, "تنزيل", "Install"))
                            }
                        }
                    }
                }
            }
        }

        item {
            Surface(
                color = KaliSurface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, KaliBorder, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = L10n.pick(language, "اتصال عميل VNC RFB 3.8", "External / Loopback VNC RFB 3.8 Client"),
                        color = KaliCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = vncHost,
                            onValueChange = { vncHost = it },
                            label = { Text("Host") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = vncPort,
                            onValueChange = { vncPort = it },
                            label = { Text("Port") },
                            singleLine = true,
                            modifier = Modifier.width(100.dp)
                        )
                    }
                    Text(
                        text = when (vncState) {
                            VncConnectionState.Disconnected -> "Status: Using built-in In-App XFCE Compositor (External VNC disconnected)"
                            is VncConnectionState.Connecting -> "Connecting RFB to ${vncState.host}:${vncState.port}..."
                            is VncConnectionState.Connected -> "Connected: ${vncState.serverName} (${vncState.width}x${vncState.height}, ${vncState.rfbVersion})"
                            is VncConnectionState.Error -> "RFB Notice: ${vncState.message}"
                        },
                        color = if (vncState is VncConnectionState.Connected) KaliEmerald else KaliTextSecondary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onConnectVnc(vncHost.trim(), vncPort.toIntOrNull() ?: 5901) }) {
                            Text(L10n.pick(language, "اتصال VNC", "Connect RFB"))
                        }
                        if (vncState is VncConnectionState.Connected) {
                            OutlinedButton(onClick = onDisconnectVnc) {
                                Text(L10n.pick(language, "قطع الاتصال", "Disconnect"))
                            }
                        }
                    }
                }
            }
        }
    }
}
