package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.L10n
import com.example.kali.AiChatMessage
import com.example.kali.AiUiState
import com.example.kali.AppLanguage
import com.example.kali.InputControllerInfo
import com.example.kali.InstalledAndroidGame
import com.example.kali.KaliSoftwareCatalog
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
import com.example.ui.theme.KaliViolet

@Composable
fun AiAssistantWindowContent(
    language: AppLanguage,
    messages: List<AiChatMessage>,
    uiState: AiUiState,
    hasCustomApiKey: Boolean,
    onSendPrompt: (String) -> Unit,
    onSaveOptionalApiKey: (String, String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var showKeyConfig by remember { mutableStateOf(false) }
    var apiKeyInput by remember { mutableStateOf("") }
    var endpointInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, uiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliObsidian)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = L10n.pick(language, "مساعد Kali الذكي (ثنائي اللغة)", "Kali Bilingual AI Assistant"),
                    color = KaliViolet,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Text(
                    text = if (hasCustomApiKey) {
                        L10n.pick(language, "الوضع: مفتاح API مخصص مشفر (Android Keystore)", "Mode: Encrypted Custom API Key")
                    } else {
                        L10n.pick(language, "الوضع: Firebase AI Logic (لا يتطلب مفتاح API)", "Mode: Firebase AI Logic (No API Key Required)")
                    },
                    color = KaliEmerald,
                    fontSize = 11.sp
                )
            }
            IconButton(
                onClick = { showKeyConfig = !showKeyConfig },
                modifier = Modifier.testTag("ai_key_config_toggle")
            ) {
                Icon(Icons.Default.Key, contentDescription = "Optional API Key", tint = KaliAmber)
            }
        }

        if (showKeyConfig) {
            Surface(
                color = KaliSurface,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .border(0.5.dp, KaliBorder, RoundedCornerShape(8.dp))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = L10n.pick(
                            language,
                            "إعداد مفتاح API اختياري (يُحفظ مشفرًا عبر Android Keystore AES-256 ولا يُخزن كنص مكشوف)",
                            "Optional Custom API Key (Encrypted via Android Keystore AES-256, never plaintext)"
                        ),
                        color = KaliAmber,
                        fontSize = 11.sp
                    )
                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = { apiKeyInput = it },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text(L10n.pick(language, "مفتاح API (اتركه فارغًا للافتراضي)", "Optional API Key (blank = Firebase AI)")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = endpointInput,
                        onValueChange = { endpointInput = it },
                        singleLine = true,
                        label = { Text(L10n.pick(language, "رابط Endpoint اختياري", "Optional Endpoint URL")) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            onSaveOptionalApiKey(apiKeyInput, endpointInput)
                            apiKeyInput = ""
                            showKeyConfig = false
                        }) {
                            Text(L10n.pick(language, "حفظ مشفرًا", "Save Encrypted"))
                        }
                        OutlinedButton(onClick = {
                            onSaveOptionalApiKey("", "")
                            apiKeyInput = ""
                            endpointInput = ""
                            showKeyConfig = false
                        }) {
                            Text(L10n.pick(language, "مسح المفتاح", "Clear Key"))
                        }
                    }
                }
            }
        }

        // Quick Kali AI action chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val quickPrompts = if (language == AppLanguage.AR) {
                listOf(
                    "اشرح أمر tar -xJf وكيفية التحقق من SHA256SUMS",
                    "أنشئ سكربت Bash لمراقبة استخدام الذاكرة والمعالج",
                    "اشرح استخدام أداة nmap في وضع TCP غير الجذري داخل PRoot",
                    "حلل خطأ permission denied في Linux PRoot",
                    "اكتب سكربت Python لفحص منافذ محلية آمن"
                )
            } else {
                listOf(
                    "Explain tar -xJf and SHA256 verification",
                    "Generate a Bash script to monitor RAM & CPU",
                    "Explain nmap unprivileged TCP scan in PRoot",
                    "Troubleshoot permission denied in ARM64 PRoot",
                    "Write a clean Python TCP port checker"
                )
            }
            quickPrompts.forEach { qp ->
                Surface(
                    color = KaliSurfaceElevated,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.clickable { onSendPrompt(qp) }
                ) {
                    Text(
                        text = qp,
                        color = KaliCyan,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Surface(
                        color = KaliSurface,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = L10n.pick(
                                language,
                                "مرحبًا! اسألني بالعربية أو الإنجليزية عن أوامر Linux، كتابة سكربتات Bash/Python، تحليل الأخطاء، أو أدوات Kali.",
                                "Hello! Ask in Arabic or English about Linux commands, Bash/Python scripts, error logs, or Kali tools."
                            ),
                            color = KaliTextSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
            items(messages, key = { it.id }) { msg ->
                Surface(
                    color = if (msg.isUser) KaliBlue.copy(alpha = 0.25f) else KaliSurface,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.5.dp, if (msg.isUser) KaliBlue else KaliBorder, RoundedCornerShape(10.dp))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (msg.isUser) "You" else "Kali AI",
                            color = if (msg.isUser) KaliCyan else KaliViolet,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = msg.text, color = KaliTextPrimary, fontSize = 13.sp, lineHeight = 19.sp)
                    }
                }
            }

            when (uiState) {
                AiUiState.Loading -> item {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = KaliViolet, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(L10n.pick(language, "جارٍ التفكير...", "Thinking..."), color = KaliTextSecondary, fontSize = 12.sp)
                    }
                }
                is AiUiState.Streaming -> item {
                    Surface(color = KaliSurface, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(uiState.partialText, color = KaliTextPrimary, fontSize = 13.sp, modifier = Modifier.padding(10.dp))
                    }
                }
                is AiUiState.Error -> item {
                    Surface(color = KaliCrimson.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(uiState.message, color = KaliCrimson, fontSize = 12.sp, modifier = Modifier.padding(10.dp))
                    }
                }
                AiUiState.Idle -> Unit
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text(L10n.pick(language, "اسأل المساعد الذكي...", "Ask Kali AI...")) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_prompt_input")
            )
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = {
                    val q = input
                    input = ""
                    onSendPrompt(q)
                },
                modifier = Modifier.testTag("ai_send_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send AI prompt", tint = KaliViolet)
            }
        }
    }
}

@Composable
fun GamesHubWindowContent(
    language: AppLanguage,
    androidGames: List<InstalledAndroidGame>,
    inputDevices: List<InputControllerInfo>,
    installedLinuxPackages: Set<String>,
    onRefresh: () -> Unit,
    onLaunchAndroidGame: (String) -> Unit,
    onInstallLinuxGame: (String) -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliObsidian)
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = L10n.pick(language, "مركز ألعاب Android و Linux ARM64", "Android & Linux ARM64 Games Hub"),
                color = KaliCrimson,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
            IconButton(onClick = onRefresh) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh games & controllers", tint = KaliCyan)
            }
        }

        // Connected Bluetooth Controllers / Keyboard / Mouse Banner
        Surface(
            color = KaliSurface,
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .border(0.5.dp, KaliBorder, RoundedCornerShape(8.dp))
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = L10n.pick(language, "أجهزة التحكم المتصلة (Bluetooth / USB / HID)", "Connected Input & Bluetooth Controllers"),
                    color = KaliCyan,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp
                )
                if (inputDevices.isEmpty()) {
                    Text(
                        text = L10n.pick(
                            language,
                            "لم يتم رصد ذراع ألعاب أو لوحة مفاتيح خارجية حاليًا (اللمس مفعّل).",
                            "No external Bluetooth gamepad/keyboard/mouse detected (Touch active)."
                        ),
                        color = KaliTextSecondary,
                        fontSize = 11.sp
                    )
                } else {
                    inputDevices.forEach { dev ->
                        val tags = buildList {
                            if (dev.isGamepad) add("Gamepad")
                            if (dev.isKeyboard) add("Keyboard")
                            if (dev.isMouse) add("Mouse")
                        }.joinToString(", ")
                        Text("• ${dev.name} [$tags]", color = KaliEmerald, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                    }
                }
            }
        }

        TabRow(selectedTabIndex = tabIndex, containerColor = KaliSurface) {
            Tab(
                selected = tabIndex == 0,
                onClick = { tabIndex = 0 },
                text = { Text(L10n.pick(language, "ألعاب Android", "Android Games")) }
            )
            Tab(
                selected = tabIndex == 1,
                onClick = { tabIndex = 1 },
                text = { Text(L10n.pick(language, "ألعاب Linux ARM64", "Linux ARM64 Games")) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (tabIndex == 0) {
                if (androidGames.isEmpty()) {
                    item {
                        Text(
                            text = L10n.pick(
                                language,
                                "لا توجد ألعاب Android مثبتة مصنفة كألعاب حاليًا على الجهاز.",
                                "No installed Android games detected via Launcher Game category."
                            ),
                            color = KaliTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                } else {
                    items(androidGames, key = { it.packageName }) { game ->
                        Surface(
                            color = KaliSurface,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.SportsEsports, contentDescription = null, tint = KaliCrimson)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(game.label, color = KaliTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text(game.packageName, color = KaliTextSecondary, fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp)
                                }
                                Button(onClick = { onLaunchAndroidGame(game.packageName) }) {
                                    Text(L10n.pick(language, "تشغيل", "Play"))
                                }
                            }
                        }
                    }
                }
            } else {
                items(KaliSoftwareCatalog.compatibleLinuxGames, key = { it.packageName }) { game ->
                    val installed = installedLinuxPackages.contains(game.packageName)
                    Surface(
                        color = KaliSurface,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(0.5.dp, if (game.arm64Native) KaliBorder else KaliCrimson, RoundedCornerShape(8.dp))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(game.title, color = KaliTextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        "${if (language == AppLanguage.AR) game.genreAr else game.genreEn} • ${game.compatibilityLayer}",
                                        color = if (game.arm64Native) KaliEmerald else KaliCrimson,
                                        fontSize = 11.sp
                                    )
                                }
                                if (game.arm64Native) {
                                    Button(
                                        onClick = { onInstallLinuxGame(game.packageName) },
                                        enabled = !installed,
                                        colors = ButtonDefaults.buttonColors(containerColor = KaliBlue)
                                    ) {
                                        Text(
                                            if (installed) L10n.pick(language, "مثبتة", "Installed")
                                            else L10n.pick(language, "تثبيت (${game.sizeMb}MB)", "Install (${game.sizeMb}MB)")
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (language == AppLanguage.AR) game.descriptionAr else game.descriptionEn,
                                color = KaliTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
