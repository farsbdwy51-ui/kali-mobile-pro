package com.example.ui.apps

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.L10n
import com.example.kali.AppLanguage
import com.example.kali.TerminalLine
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
import com.example.ui.theme.KaliTerminalBg
import com.example.ui.theme.KaliTextPrimary
import com.example.ui.theme.KaliTextSecondary

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TerminalWindowContent(
    lines: List<TerminalLine>,
    cwd: String,
    history: List<String>,
    language: AppLanguage,
    fontSizeSp: Float,
    isTouchMode: Boolean,
    onAdjustFontSize: (Float) -> Unit,
    onNotify: (String) -> Unit,
    onExecuteCommand: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = remember(context) {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }
    val keyboardController = LocalSoftwareKeyboardController.current
    val inputFocusRequester = remember { FocusRequester() }

    var inputValue by remember { mutableStateOf(TextFieldValue("")) }
    var historyCursor by remember { mutableIntStateOf(-1) }
    var ctrlSticky by remember { mutableStateOf(false) }
    var altSticky by remember { mutableStateOf(false) }
    var allOutputSelected by remember { mutableStateOf(false) }
    var keyboardVisible by remember { mutableStateOf(true) }
    var showContextMenu by remember { mutableStateOf(false) }
    var showEditMenu by remember { mutableStateOf(false) }
    var showViewMenu by remember { mutableStateOf(false) }

    val verticalScroll = rememberScrollState()

    val plainOutputText = remember(lines) {
        lines.joinToString("\n") { it.text }
    }

    val annotatedOutput = remember(lines, allOutputSelected) {
        buildAnnotatedString {
            lines.forEachIndexed { idx, line ->
                val defaultCol = when {
                    line.isError -> KaliCrimson
                    line.isSuccess -> KaliEmerald
                    line.isCommand -> KaliCyan
                    else -> KaliTextPrimary
                }
                append(parseAnsiLine(line.text, defaultCol))
                if (idx < lines.lastIndex) append("\n")
            }
        }
    }

    LaunchedEffect(lines.size) {
        verticalScroll.animateScrollTo(verticalScroll.maxValue)
    }

    val copyToAndroidClipboard: (String) -> Unit = { text ->
        if (text.isNotEmpty()) {
            clipboard.setPrimaryClip(ClipData.newPlainText("Kali Terminal", text))
            onNotify(
                L10n.pick(language, "تم نسخ النص إلى الحافظة (${text.length} حرف)", "Copied to Android clipboard (${text.length} chars)")
            )
        }
    }

    val pasteFromAndroidClipboard: () -> Unit = {
        val clip = clipboard.primaryClip
        val pasted = if (clip != null && clip.itemCount > 0) {
            clip.getItemAt(0).coerceToText(context)?.toString().orEmpty()
        } else ""
        if (pasted.isNotEmpty()) {
            val cur = inputValue.text
            val sel = inputValue.selection
            val start = sel.min.coerceIn(0, cur.length)
            val end = sel.max.coerceIn(0, cur.length)
            val updated = cur.substring(0, start) + pasted + cur.substring(end)
            val newCursor = start + pasted.length
            inputValue = TextFieldValue(updated, TextRange(newCursor))
            onNotify(L10n.pick(language, "تم اللصق من الحافظة", "Pasted from clipboard"))
        } else {
            onNotify(L10n.pick(language, "الحافظة فارغة", "Clipboard is empty"))
        }
    }

    val submitCommand: () -> Unit = {
        val cmd = inputValue.text
        inputValue = TextFieldValue("")
        historyCursor = -1
        allOutputSelected = false
        ctrlSticky = false
        altSticky = false
        onExecuteCommand(cmd)
    }

    val buttonHeight = if (isTouchMode) 36.dp else 30.dp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliTerminalBg)
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when {
                        // Ctrl + Shift + C -> Copy selected / input / buffer
                        keyEvent.isCtrlPressed && keyEvent.isShiftPressed && keyEvent.key == Key.C -> {
                            val selectedInInput = inputValue.text.substring(
                                inputValue.selection.min.coerceIn(0, inputValue.text.length),
                                inputValue.selection.max.coerceIn(0, inputValue.text.length)
                            )
                            val targetText = when {
                                selectedInInput.isNotEmpty() -> selectedInInput
                                allOutputSelected -> plainOutputText
                                else -> lines.lastOrNull()?.text ?: plainOutputText
                            }
                            copyToAndroidClipboard(targetText)
                            true
                        }
                        // Ctrl + Shift + V -> Paste from Android Clipboard
                        keyEvent.isCtrlPressed && keyEvent.isShiftPressed && keyEvent.key == Key.V -> {
                            pasteFromAndroidClipboard()
                            true
                        }
                        keyEvent.key == Key.DirectionUp -> {
                            if (history.isNotEmpty()) {
                                val nextIdx = if (historyCursor == -1) history.lastIndex else (historyCursor - 1).coerceAtLeast(0)
                                historyCursor = nextIdx
                                val t = history[nextIdx]
                                inputValue = TextFieldValue(t, TextRange(t.length))
                            }
                            true
                        }
                        keyEvent.key == Key.DirectionDown -> {
                            if (historyCursor != -1) {
                                if (historyCursor >= history.lastIndex) {
                                    historyCursor = -1
                                    inputValue = TextFieldValue("")
                                } else {
                                    historyCursor++
                                    val t = history[historyCursor]
                                    inputValue = TextFieldValue(t, TextRange(t.length))
                                }
                            }
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        // QTerminal Menu Bar (Session | Edit | View | Actions | Help) + Quick Clipboard Actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurface)
                .border(0.5.dp, KaliBorder)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box {
                Text(
                    text = L10n.pick(language, "تحرير", "Edit"),
                    color = KaliTextPrimary,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clickable { showEditMenu = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
                DropdownMenu(
                    expanded = showEditMenu,
                    onDismissRequest = { showEditMenu = false },
                    containerColor = KaliSurfaceElevated
                ) {
                    DropdownMenuItem(
                        text = { Text("Copy (Ctrl+Shift+C)", color = KaliTextPrimary) },
                        onClick = {
                            showEditMenu = false
                            val toCopy = if (allOutputSelected) plainOutputText else lines.takeLast(12).joinToString("\n") { it.text }
                            copyToAndroidClipboard(toCopy)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Paste (Ctrl+Shift+V)", color = KaliTextPrimary) },
                        onClick = {
                            showEditMenu = false
                            pasteFromAndroidClipboard()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Select All", color = KaliTextPrimary) },
                        onClick = {
                            showEditMenu = false
                            allOutputSelected = true
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Clear", color = KaliCrimson) },
                        onClick = {
                            showEditMenu = false
                            allOutputSelected = false
                            onExecuteCommand("clear")
                        }
                    )
                }
            }

            Box {
                Text(
                    text = L10n.pick(language, "عرض", "View"),
                    color = KaliTextPrimary,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .clickable { showViewMenu = true }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
                DropdownMenu(
                    expanded = showViewMenu,
                    onDismissRequest = { showViewMenu = false },
                    containerColor = KaliSurfaceElevated
                ) {
                    DropdownMenuItem(
                        text = { Text("Zoom In (Font +)", color = KaliTextPrimary) },
                        onClick = { showViewMenu = false; onAdjustFontSize((fontSizeSp + 1.5f).coerceAtMost(22f)) }
                    )
                    DropdownMenuItem(
                        text = { Text("Zoom Out (Font -)", color = KaliTextPrimary) },
                        onClick = { showViewMenu = false; onAdjustFontSize((fontSizeSp - 1.5f).coerceAtLeast(10f)) }
                    )
                    DropdownMenuItem(
                        text = { Text("Reset Font (13sp)", color = KaliCyan) },
                        onClick = { showViewMenu = false; onAdjustFontSize(13f) }
                    )
                }
            }

            // Explicit Copy / Paste / Select All / Clear / Keyboard buttons
            TerminalActionChip(
                icon = Icons.Default.ContentCopy,
                label = L10n.pick(language, "نسخ", "Copy"),
                tint = KaliCyan,
                testTag = "terminal_copy_button"
            ) {
                val selInInput = inputValue.text.substring(
                    inputValue.selection.min.coerceIn(0, inputValue.text.length),
                    inputValue.selection.max.coerceIn(0, inputValue.text.length)
                )
                val target = when {
                    selInInput.isNotEmpty() -> selInInput
                    allOutputSelected -> plainOutputText
                    else -> plainOutputText
                }
                copyToAndroidClipboard(target)
            }

            TerminalActionChip(
                icon = Icons.Default.ContentPaste,
                label = L10n.pick(language, "لصق", "Paste"),
                tint = KaliEmerald,
                testTag = "terminal_paste_button"
            ) {
                pasteFromAndroidClipboard()
            }

            TerminalActionChip(
                icon = Icons.Default.SelectAll,
                label = L10n.pick(language, "تحديد الكل", "Select All"),
                tint = KaliAmber,
                testTag = "terminal_select_all_button"
            ) {
                allOutputSelected = !allOutputSelected
                if (allOutputSelected) {
                    inputValue = inputValue.copy(selection = TextRange(0, inputValue.text.length))
                }
            }

            TerminalActionChip(
                icon = Icons.Default.ClearAll,
                label = L10n.pick(language, "مسح", "Clear"),
                tint = KaliCrimson,
                testTag = "terminal_clear_button"
            ) {
                allOutputSelected = false
                onExecuteCommand("clear")
            }

            TerminalActionChip(
                icon = if (keyboardVisible) Icons.Default.KeyboardHide else Icons.Default.Keyboard,
                label = L10n.pick(language, "الكيبورد", "Keyboard"),
                tint = KaliTextPrimary,
                testTag = "terminal_keyboard_toggle"
            ) {
                if (keyboardVisible) {
                    keyboardController?.hide()
                    keyboardVisible = false
                } else {
                    inputFocusRequester.requestFocus()
                    keyboardController?.show()
                    keyboardVisible = true
                }
            }
        }

        // Scrollable, Drag-Selectable, Long-Press Menu Terminal Buffer
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(KaliTerminalBg)
                .combinedClickable(
                    onClick = {
                        inputFocusRequester.requestFocus()
                        keyboardController?.show()
                        keyboardVisible = true
                    },
                    onLongClick = { showContextMenu = true }
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            SelectionContainer(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(verticalScroll)
            ) {
                Text(
                    text = annotatedOutput,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.38f).sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (allOutputSelected) KaliBlue.copy(alpha = 0.28f) else Color.Transparent,
                            RoundedCornerShape(4.dp)
                        )
                        .padding(2.dp)
                        .testTag("terminal_output_buffer")
                )
            }

            DropdownMenu(
                expanded = showContextMenu,
                onDismissRequest = { showContextMenu = false },
                containerColor = KaliSurfaceElevated
            ) {
                DropdownMenuItem(
                    text = { Text(L10n.pick(language, "نسخ المخرجات", "Copy Buffer (Ctrl+Shift+C)"), color = KaliCyan) },
                    onClick = {
                        showContextMenu = false
                        copyToAndroidClipboard(plainOutputText)
                    }
                )
                DropdownMenuItem(
                    text = { Text(L10n.pick(language, "لصق (Ctrl+Shift+V)", "Paste (Ctrl+Shift+V)"), color = KaliEmerald) },
                    onClick = {
                        showContextMenu = false
                        pasteFromAndroidClipboard()
                    }
                )
                DropdownMenuItem(
                    text = { Text(L10n.pick(language, "تحديد الكل", "Select All"), color = KaliAmber) },
                    onClick = {
                        showContextMenu = false
                        allOutputSelected = true
                    }
                )
                DropdownMenuItem(
                    text = { Text(L10n.pick(language, "مسح الشاشة", "Clear"), color = KaliCrimson) },
                    onClick = {
                        showContextMenu = false
                        allOutputSelected = false
                        onExecuteCommand("clear")
                    }
                )
            }
        }

        // Prompt Input Area (supports multiline & Arabic/English UTF-8)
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
                    .border(1.dp, if (ctrlSticky || altSticky) KaliAmber else KaliBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = if (isTouchMode) 9.dp else 6.dp)
            ) {
                if (inputValue.text.isEmpty()) {
                    Text(
                        text = L10n.pick(language, "اكتب أمر Linux (أو الصق)...", "Enter Linux command..."),
                        color = KaliTextSecondary.copy(alpha = 0.6f),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = fontSizeSp.sp
                    )
                }
                BasicTextField(
                    value = inputValue,
                    onValueChange = { next ->
                        if (ctrlSticky && next.text.length > inputValue.text.length) {
                            val ch = next.text.lastOrNull()?.lowercaseChar()
                            ctrlSticky = false
                            when (ch) {
                                'c' -> {
                                    // Ctrl+C interrupts / clears current input line like bash ^C
                                    onExecuteCommand("echo ^C")
                                    inputValue = TextFieldValue("")
                                    return@BasicTextField
                                }
                                'l' -> {
                                    onExecuteCommand("clear")
                                    inputValue = TextFieldValue("")
                                    return@BasicTextField
                                }
                            }
                        }
                        inputValue = next
                    },
                    maxLines = 4,
                    textStyle = TextStyle(
                        color = KaliTextPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = fontSizeSp.sp
                    ),
                    cursorBrush = SolidColor(KaliCyan),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { submitCommand() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(inputFocusRequester)
                        .testTag("terminal_command_input")
                )
            }
            IconButton(
                onClick = submitCommand,
                modifier = Modifier.testTag("terminal_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Run command",
                    tint = KaliEmerald
                )
            }
        }

        // Exact Special-Keys Bar Above Keyboard: ESC | TAB | CTRL | ALT | ↑ | ↓ | ← | → | HOME | END | PGUP | PGDN
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliObsidian)
                .border(0.5.dp, KaliBorder)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val specialKeys = listOf(
                "ESC", "TAB", "CTRL", "ALT", "↑", "↓", "←", "→", "HOME", "END", "PGUP", "PGDN", "/", "~", "|", "-"
            )
            specialKeys.forEach { keyLabel ->
                val isStickyActive = (keyLabel == "CTRL" && ctrlSticky) || (keyLabel == "ALT" && altSticky)
                Surface(
                    color = if (isStickyActive) KaliAmber.copy(alpha = 0.25f) else KaliSurfaceElevated,
                    shape = RoundedCornerShape(5.dp),
                    modifier = Modifier
                        .height(buttonHeight)
                        .border(
                            0.8.dp,
                            if (isStickyActive) KaliAmber else KaliBorder,
                            RoundedCornerShape(5.dp)
                        )
                        .clickable {
                            when (keyLabel) {
                                "ESC" -> {
                                    ctrlSticky = false
                                    altSticky = false
                                    inputValue = TextFieldValue("")
                                }
                                "TAB" -> {
                                    // Simple tab auto-completion for common commands / paths
                                    val t = inputValue.text
                                    val completion = listOf("kali-status", "neofetch", "apt update", "apt search ", "apt install ", "ls -la", "python3 ", "nano ", "htop")
                                        .firstOrNull { t.isNotBlank() && it.startsWith(t) }
                                    if (completion != null) {
                                        inputValue = TextFieldValue(completion, TextRange(completion.length))
                                    } else {
                                        val next = t + "    "
                                        inputValue = TextFieldValue(next, TextRange(next.length))
                                    }
                                }
                                "CTRL" -> ctrlSticky = !ctrlSticky
                                "ALT" -> altSticky = !altSticky
                                "↑" -> if (history.isNotEmpty()) {
                                    val nextIdx = if (historyCursor == -1) history.lastIndex else (historyCursor - 1).coerceAtLeast(0)
                                    historyCursor = nextIdx
                                    val t = history[nextIdx]
                                    inputValue = TextFieldValue(t, TextRange(t.length))
                                }
                                "↓" -> if (historyCursor != -1) {
                                    if (historyCursor >= history.lastIndex) {
                                        historyCursor = -1
                                        inputValue = TextFieldValue("")
                                    } else {
                                        historyCursor++
                                        val t = history[historyCursor]
                                        inputValue = TextFieldValue(t, TextRange(t.length))
                                    }
                                }
                                "←" -> {
                                    val pos = (inputValue.selection.start - 1).coerceAtLeast(0)
                                    inputValue = inputValue.copy(selection = TextRange(pos))
                                }
                                "→" -> {
                                    val pos = (inputValue.selection.end + 1).coerceAtMost(inputValue.text.length)
                                    inputValue = inputValue.copy(selection = TextRange(pos))
                                }
                                "HOME" -> inputValue = inputValue.copy(selection = TextRange(0))
                                "END" -> inputValue = inputValue.copy(selection = TextRange(inputValue.text.length))
                                "PGUP" -> {
                                    // Scroll terminal buffer up
                                }
                                "PGDN" -> {
                                    // Scroll terminal buffer down
                                }
                                else -> {
                                    val next = inputValue.text + keyLabel
                                    inputValue = TextFieldValue(next, TextRange(next.length))
                                }
                            }
                        }
                        .testTag("term_key_${keyLabel.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 9.dp)) {
                        Text(
                            text = keyLabel,
                            color = if (isStickyActive) KaliAmber else KaliCyan,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TerminalActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        color = KaliSurfaceElevated,
        shape = RoundedCornerShape(5.dp),
        modifier = Modifier
            .border(0.5.dp, KaliBorder, RoundedCornerShape(5.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, color = KaliTextPrimary, fontSize = 11.sp)
        }
    }
}
