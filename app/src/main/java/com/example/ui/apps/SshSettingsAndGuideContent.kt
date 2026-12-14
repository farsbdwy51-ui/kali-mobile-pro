package com.example.ui.apps

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.L10n
import com.example.kali.AppLanguage
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KaliAmber
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliBorder
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliEmerald
import com.example.ui.theme.KaliObsidian
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliTextPrimary
import com.example.ui.theme.KaliTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

@Composable
fun SshSftpWindowContent(
    language: AppLanguage,
    onRunTerminalCommand: (String) -> Unit
) {
    var host by remember { mutableStateOf("127.0.0.1") }
    var port by remember { mutableStateOf("22") }
    var username by remember { mutableStateOf("kali") }
    var probeResult by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliObsidian)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = L10n.pick(language, "عميل SSH و SFTP الآمن", "SSH & SFTP Connection Manager"),
                color = KaliCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            Text(
                text = L10n.pick(
                    language,
                    "تحقق من قابلية الوصول لمنفذ SSH (TCP) أو أطلق جلسة openssh-client.",
                    "Test TCP SSH port reachability or configure openssh-client session parameters."
                ),
                color = KaliTextSecondary,
                fontSize = 12.sp
            )
        }
        item {
            OutlinedTextField(value = host, onValueChange = { host = it }, label = { Text("Host / IP") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = port, onValueChange = { port = it }, label = { Text("Port") }, singleLine = true, modifier = Modifier.width(100.dp))
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.weight(1f))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val h = host.trim()
                    val p = port.toIntOrNull() ?: 22
                    probeResult = "Testing TCP $h:$p..."
                    scope.launch {
                        val msg = withContext(Dispatchers.IO) {
                            try {
                                Socket().use { s ->
                                    s.connect(InetSocketAddress(h, p), 3500)
                                    val banner = s.getInputStream().bufferedReader().readLine().orEmpty()
                                    "REACHABLE ($h:$p) Banner: ${banner.ifBlank { "TCP Open" }}"
                                }
                            } catch (e: Exception) {
                                "UNREACHABLE ($h:$p): ${e.localizedMessage}"
                            }
                        }
                        probeResult = msg
                    }
                }) {
                    Text(L10n.pick(language, "فحص اتصال SSH", "Test SSH Port"))
                }
                OutlinedButton(onClick = {
                    onRunTerminalCommand("apt install openssh-client")
                }) {
                    Text("Install openssh-client")
                }
            }
        }
        if (probeResult.isNotBlank()) {
            item {
                Surface(color = KaliSurface, shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = probeResult,
                        color = if (probeResult.startsWith("REACHABLE")) KaliEmerald else KaliAmber,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsAndBackupContent(
    language: AppLanguage,
    onToggleLanguage: () -> Unit,
    onExportBackup: (Uri) -> Unit,
    onRestoreBackup: (Uri) -> Unit
) {
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onRestoreBackup(uri)
    }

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
                        text = L10n.pick(language, "اللغة والهوية", "Language & Localization"),
                        color = KaliCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Button(
                        onClick = onToggleLanguage,
                        modifier = Modifier.testTag("settings_language_toggle")
                    ) {
                        Text(
                            if (language == AppLanguage.AR) "تبديل إلى English (EN)" else "Switch to العربية (AR)"
                        )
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
                        text = L10n.pick(language, "النسخ الاحتياطي والاستعادة (/home/kali)", "Backup & Restore (/home/kali)"),
                        color = KaliEmerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = L10n.pick(
                            language,
                            "احفظ نسخة احتياطية مضغوطة (.zip) من مجلد المستخدم والإعدادات عبر Storage Access Framework دون الحاجة لأذونات تخزين شاملة.",
                            "Export and restore /home/kali as a .zip archive via Android SAF without broad storage permissions."
                        ),
                        color = KaliTextSecondary,
                        fontSize = 12.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { exportLauncher.launch("kali-mobile-pro-backup.zip") },
                            colors = ButtonDefaults.buttonColors(containerColor = KaliBlue),
                            modifier = Modifier.testTag("backup_export_button")
                        ) {
                            Text(L10n.pick(language, "تصدير نسخة احتياطية", "Export Backup"))
                        }
                        OutlinedButton(
                            onClick = { restoreLauncher.launch(arrayOf("application/zip", "application/octet-stream")) },
                            modifier = Modifier.testTag("backup_restore_button")
                        ) {
                            Text(L10n.pick(language, "استعادة نسخة", "Restore Backup"))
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
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = L10n.pick(language, "تدقيق الأمان والصلاحيات", "Security & Permissions Audit"),
                        color = KaliAmber,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text("• INTERNET & ACCESS_NETWORK_STATE: Official Kali mirrors, Firefox, SSH & AI", color = KaliTextPrimary, fontSize = 12.sp)
                    Text("• BLUETOOTH_CONNECT (Optional): External Bluetooth gamepads & keyboards", color = KaliTextPrimary, fontSize = 12.sp)
                    Text("• Zero Broad Storage Permissions: Uses Android SAF (OpenDocument / CreateDocument)", color = KaliEmerald, fontSize = 12.sp)
                    Text("• Non-Root Isolation: PRoot userspace inside app sandbox; no false root claims", color = KaliEmerald, fontSize = 12.sp)
                    Text("• Encrypted Secrets: Optional API keys encrypted with Android Keystore AES-256-GCM", color = KaliEmerald, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun ArabicUserGuideContent(language: AppLanguage) {
    val sections = listOf(
        "1. دليل التشغيل السريع (Quick Start)" to """
            • يعمل تطبيق Kali Mobile Pro بواجهة XFCE الأصلية فوق Android 13+ ARM64 باستخدام عزل PRoot في مساحة المستخدم (دون الحاجة لصلاحيات Root).
            • افتح قائمة التطبيقات (Applications) من الزاوية العلوية للوصول إلى الطرفية، المتصفح، مدير الملفات، متجر البرامج، المساعد الذكي، ومركز الألعاب.
            • يمكنك سحب النوافذ وتصغيرها وتكبيرها والتنقل بين مساحات العمل (Workspaces 1-4) باللمس أو الماوس والكيبورد.
        """.trimIndent(),
        "2. تثبيت وتحديث بيئة Kali ARM64" to """
            • افتح نافذة (VNC / Display) واختر حزمة Rootfs الرسمية (Nano / Minimal / Full) من خوادم kali.download الرسمية.
            • يتحقق التطبيق تلقائيًا من بصمة SHA256SUMS قبل فك ضغط أرشيف .tar.xz في مساحة التطبيق المعزولة.
            • لتحديث قائمة الحزم، افتح (Software Center) واضغط على (apt update) أو نفذ الأمر في الطرفية.
        """.trimIndent(),
        "3. تعليمات النسخ الاحتياطي والاستعادة" to """
            • من نافذة (Kali Settings) اضغط (تصدير نسخة احتياطية) لحفظ مجلد /home/kali في ملف .zip آمن على هاتفك.
            • عند الانتقال لهاتف آخر أو إعادة التثبيت، اختر (استعادة نسخة) وحدد ملف النسخة الاحتياطية بعد تأكيد الإجراء.
        """.trimIndent(),
        "4. البناء على الهاتف (ARM64 Build)" to """
            • المشروع مبني بالكامل بـ Kotlin وJetpack Compose وGradle Kotlin DSL.
            • للبناء في بيئة ARM64 متوافقة: ./gradlew assembleDebug
            • لتشغيل الاختبارات المحلية: ./gradlew :app:testDebugUnitTest
        """.trimIndent()
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliObsidian)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = L10n.pick(language, "الدليل التشغيلي العربي ومواصفات النظام", "Kali Mobile Pro — Arabic Manual & Docs"),
                color = KaliCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
        items(sections.size) { idx ->
            val (title, body) = sections[idx]
            Surface(
                color = KaliSurface,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(0.5.dp, KaliBorder, RoundedCornerShape(10.dp))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(title, color = KaliAmber, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(body, color = KaliTextPrimary, fontSize = 12.sp, lineHeight = 18.sp)
                }
            }
        }
    }
}
