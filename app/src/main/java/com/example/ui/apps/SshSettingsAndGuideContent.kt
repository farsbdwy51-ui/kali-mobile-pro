package com.example.ui.apps

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.example.kali.DisplaySettings
import com.example.kali.OrientationMode
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KaliAmber
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliBorder
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliEmerald
import com.example.ui.theme.KaliObsidian
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceElevated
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
    displaySettings: DisplaySettings,
    onToggleImmersiveFullscreen: () -> Unit,
    onToggleTouchMode: () -> Unit,
    onTerminalFontSizeChange: (Float) -> Unit,
    onDesktopScaleChange: (Float) -> Unit,
    onDesktopDpiChange: (Int) -> Unit,
    onOrientationModeChange: (OrientationMode) -> Unit,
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
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = L10n.pick(language, "تحسين عرض سطح المكتب للهاتف (V3)", "Mobile Desktop Optimization (V3)"),
                        color = KaliCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(L10n.pick(language, "وضع ملء الشاشة (Immersive)", "Immersive Fullscreen Mode"), color = KaliTextPrimary, fontSize = 13.sp)
                            Text(L10n.pick(language, "إخفاء شريط الحالة والتنقل لاستغلال 100% من الشاشة", "Hide Android system bars to fill 100% of display"), color = KaliTextSecondary, fontSize = 11.sp)
                        }
                        Switch(
                            checked = displaySettings.isImmersiveFullscreen,
                            onCheckedChange = { onToggleImmersiveFullscreen() },
                            colors = SwitchDefaults.colors(checkedThumbColor = KaliCyan),
                            modifier = Modifier.testTag("settings_immersive_toggle")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (displaySettings.isTouchMode) {
                                    L10n.pick(language, "الوضع الحالي: وضع اللمس (Touch Mode)", "Active Mode: Touch Mode")
                                } else {
                                    L10n.pick(language, "الوضع الحالي: وضع الكمبيوتر (Desktop Mode)", "Active Mode: Desktop Mode")
                                },
                                color = KaliTextPrimary,
                                fontSize = 13.sp
                            )
                            Text(
                                text = L10n.pick(language, "تكبير أزرار اللمس أو تقليصها للماوس والنوافذ العائمة", "Enlarge touch targets or compact desktop windows for mouse/keyboard"),
                                color = KaliTextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Switch(
                            checked = displaySettings.isTouchMode,
                            onCheckedChange = { onToggleTouchMode() },
                            colors = SwitchDefaults.colors(checkedThumbColor = KaliEmerald),
                            modifier = Modifier.testTag("settings_touch_mode_toggle")
                        )
                    }

                    // Orientation Mode
                    Text(L10n.pick(language, "اتجاه الشاشة", "Screen Orientation"), color = KaliAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            Triple(OrientationMode.AUTO, L10n.pick(language, "تلقائي", "Auto"), "orientation_auto_button"),
                            Triple(OrientationMode.LANDSCAPE, L10n.pick(language, "أفقي", "Landscape"), "orientation_landscape_button"),
                            Triple(OrientationMode.PORTRAIT, L10n.pick(language, "عمودي", "Portrait"), "orientation_portrait_button")
                        ).forEach { (mode, label, tag) ->
                            val selected = displaySettings.orientationMode == mode
                            Surface(
                                color = if (selected) KaliBlue else KaliSurfaceElevated,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .border(1.dp, if (selected) KaliCyan else KaliBorder, RoundedCornerShape(6.dp))
                                    .clickable { onOrientationModeChange(mode) }
                                    .testTag(tag)
                            ) {
                                Text(label, color = KaliTextPrimary, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                            }
                        }
                    }

                    // Terminal Font Size
                    Text(
                        text = L10n.pick(language, "حجم خط الطرفية: ${displaySettings.terminalFontSizeSp.toInt()}sp", "Terminal Font Size: ${displaySettings.terminalFontSizeSp.toInt()}sp"),
                        color = KaliTextPrimary,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = displaySettings.terminalFontSizeSp,
                        onValueChange = onTerminalFontSizeChange,
                        valueRange = 10f..22f,
                        colors = SliderDefaults.colors(thumbColor = KaliCyan, activeTrackColor = KaliBlue)
                    )

                    // Desktop Scale
                    Text(
                        text = L10n.pick(language, "مقياس سطح المكتب: ${"%.2f".format(displaySettings.desktopScale)}x", "Desktop Scale: ${"%.2f".format(displaySettings.desktopScale)}x"),
                        color = KaliTextPrimary,
                        fontSize = 12.sp
                    )
                    Slider(
                        value = displaySettings.desktopScale,
                        onValueChange = onDesktopScaleChange,
                        valueRange = 0.75f..1.50f,
                        colors = SliderDefaults.colors(thumbColor = KaliEmerald, activeTrackColor = KaliEmerald)
                    )

                    // DPI selector
                    Text(L10n.pick(language, "كثافة العرض (DPI): ${displaySettings.desktopDpi}", "Display DPI: ${displaySettings.desktopDpi}"), color = KaliAmber, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(120, 160, 200, 240).forEach { dpi ->
                            val selected = displaySettings.desktopDpi == dpi
                            Surface(
                                color = if (selected) KaliBlue else KaliSurfaceElevated,
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .border(1.dp, if (selected) KaliCyan else KaliBorder, RoundedCornerShape(6.dp))
                                    .clickable { onDesktopDpiChange(dpi) }
                            ) {
                                Text("${dpi} DPI", color = KaliTextPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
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
        "1. سطح المكتب الكامل والوضع المتجاوب (V3)" to """
            • يعمل التطبيق الآن بوضع Immersive Fullscreen لملء 100% من شاشة الهاتف دون هوامش سوداء.
            • يدعم التدوير التلقائي والأفقي (Landscape) والعمودي (Portrait)، بالإضافة إلى التبديل السريع بين Touch Mode وDesktop Mode.
            • يمكنك التحكم بمقياس العرض (Desktop Scale) وكثافة الشاشة (DPI) من (Kali Settings) أو شريط المهام العلوي.
        """.trimIndent(),
        "2. الطرفية الاحترافية والنسخ واللصق (QTerminal Pro)" to """
            • تدعم الطرفية تحديد النص بالسحب، الضغط المطول لفتح قائمة Copy / Paste / Select All / Clear، واختصارات Ctrl+Shift+C وCtrl+Shift+V عبر حافظة Android الحقيقية.
            • شريط المفاتيح أعلى لوحة المفاتيح يوفر: ESC, TAB, CTRL, ALT, الأسهم، HOME, END, PGUP, PGDN وزر إظهار/إخفاء الكيبورد.
            • أوامر nano وvi تفتح الملف مباشرة في محرر Mousepad، وأمر htop يعرض استهلاك المعالج والعمليات بالألوان.
        """.trimIndent(),
        "3. مدير الملفات Thunar ومتصفح Firefox ESR" to """
            • يوفر Thunar قائمة الأماكن الجانبية وعمليات النسخ والقص واللصق وإعادة التسمية والمشاركة مع Android.
            • يدعم Firefox ESR تعدد التبويبات، صفحة بداية كالي الداكنة، شريط المفضلة، تكبير الصفحة، والنسخ واللصق، والتنزيل إلى /home/kali/Downloads.
        """.trimIndent(),
        "4. تثبيت Rootfs الرسمي والنسخ الاحتياطي" to """
            • افتح (VNC / Display) لتنزيل حزمة Kali ARM64 الرسمية والتحقق من SHA-256.
            • استخدم (تصدير نسخة احتياطية) في الإعدادات لحفظ /home/kali في ملف .zip.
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
