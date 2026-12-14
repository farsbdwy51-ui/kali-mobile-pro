package com.example.ui.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.L10n
import com.example.kali.AppLanguage
import com.example.kali.TerminalLine
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KaliBorder
import com.example.ui.theme.KaliCrimson
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliEmerald
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceElevated
import com.example.ui.theme.KaliTerminalBg
import com.example.ui.theme.KaliTextPrimary
import com.example.ui.theme.KaliTextSecondary

@Composable
fun TerminalWindowContent(
    lines: List<TerminalLine>,
    cwd: String,
    history: List<String>,
    language: AppLanguage,
    onExecuteCommand: (String) -> Unit
) {
    var input by remember { mutableStateOf("") }
    var historyCursor by remember { mutableIntStateOf(-1) }
    val listState = rememberLazyListState()

    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) {
            listState.animateScrollToItem(lines.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliTerminalBg)
    ) {
        // Quick special keys & commands bar (touch + keyboard friendly)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurface)
                .border(0.5.dp, KaliBorder)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val quickTokens = listOf(
                "kali-status", "ls -la", "pwd", "free", "df", "ps", "ip", "apt update", "dpkg -l", "clear"
            )
            quickTokens.forEach { cmd ->
                Surface(
                    color = KaliSurfaceElevated,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.clickable {
                        if (cmd == "clear" || !cmd.contains(" ")) {
                            onExecuteCommand(cmd)
                        } else {
                            onExecuteCommand(cmd)
                        }
                    }
                ) {
                    Text(
                        text = cmd,
                        color = KaliCyan,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
            listOf("↑", "↓", "/", "~", "-la").forEach { key ->
                Surface(
                    color = KaliSurfaceElevated,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.clickable {
                        when (key) {
                            "↑" -> if (history.isNotEmpty()) {
                                val nextIdx = if (historyCursor == -1) history.lastIndex else (historyCursor - 1).coerceAtLeast(0)
                                historyCursor = nextIdx
                                input = history[nextIdx]
                            }
                            "↓" -> if (historyCursor != -1) {
                                if (historyCursor >= history.lastIndex) {
                                    historyCursor = -1
                                    input = ""
                                } else {
                                    historyCursor++
                                    input = history[historyCursor]
                                }
                            }
                            else -> input += key
                        }
                    }
                ) {
                    Text(
                        text = key,
                        color = KaliTextPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Terminal output buffer
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            items(lines, key = { it.id }) { line ->
                val color = when {
                    line.isError -> KaliCrimson
                    line.isSuccess -> KaliEmerald
                    line.isCommand -> KaliCyan
                    else -> KaliTextPrimary
                }
                Text(
                    text = line.text,
                    color = color,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }

        // Kali Prompt Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurface)
                .border(0.5.dp, KaliBorder)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "┌──(kali㉿mobile)-[$cwd]\n└─$ ",
                color = KaliCyan,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(KaliTerminalBg, RoundedCornerShape(6.dp))
                    .border(1.dp, KaliBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                if (input.isEmpty()) {
                    Text(
                        text = L10n.pick(language, "اكتب أمر Linux هنا...", "Enter Linux command..."),
                        color = KaliTextSecondary.copy(alpha = 0.6f),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp
                    )
                }
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = KaliTextPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp
                    ),
                    cursorBrush = SolidColor(KaliCyan),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            val cmd = input
                            input = ""
                            historyCursor = -1
                            onExecuteCommand(cmd)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("terminal_command_input")
                )
            }
            IconButton(
                onClick = {
                    val cmd = input
                    input = ""
                    historyCursor = -1
                    onExecuteCommand(cmd)
                },
                modifier = Modifier.testTag("terminal_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Run command",
                    tint = KaliEmerald
                )
            }
        }
    }
}
