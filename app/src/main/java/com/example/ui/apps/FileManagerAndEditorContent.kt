package com.example.ui.apps

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.L10n
import com.example.kali.AppLanguage
import com.example.kali.FileClipboardItem
import com.example.kali.LinuxFileEntry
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
import com.example.ui.theme.KaliTerminalBg
import com.example.ui.theme.KaliTextPrimary
import com.example.ui.theme.KaliTextSecondary

@Composable
fun FileManagerWindowContent(
    language: AppLanguage,
    currentPath: String,
    entries: List<LinuxFileEntry>,
    clipboardItem: FileClipboardItem?,
    onNavigate: (String) -> Unit,
    onCreateItem: (String, Boolean) -> Unit,
    onOpenInEditor: (String) -> Unit,
    onCopyItem: (LinuxFileEntry) -> Unit,
    onCutItem: (LinuxFileEntry) -> Unit,
    onPasteHere: () -> Unit,
    onRenameItem: (LinuxFileEntry, String) -> Unit,
    onDeleteItem: (LinuxFileEntry) -> Unit,
    onShareWithAndroid: (LinuxFileEntry) -> Unit,
    onImportFromAndroid: (Uri) -> Unit
) {
    var createDialogIsDir by remember { mutableStateOf<Boolean?>(null) }
    var newName by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<LinuxFileEntry?>(null) }
    var renameText by remember { mutableStateOf("") }
    var showPlacesOnNarrow by remember { mutableStateOf(false) }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportFromAndroid(uri)
    }

    val places = remember(language) {
        listOf(
            Triple(L10n.pick(language, "kali", "kali (Home)"), "/home/kali", Icons.Default.Home),
            Triple(L10n.pick(language, "سطح المكتب", "Desktop"), "/home/kali/Desktop", Icons.Default.DesktopWindows),
            Triple(L10n.pick(language, "المستندات", "Documents"), "/home/kali/Documents", Icons.Default.Folder),
            Triple(L10n.pick(language, "التنزيلات", "Downloads"), "/home/kali/Downloads", Icons.Default.Download),
            Triple(L10n.pick(language, "المشاريع", "Projects"), "/home/kali/Projects", Icons.Default.Folder),
            Triple(L10n.pick(language, "النظام /", "File System /"), "/", Icons.Default.Storage)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliObsidian)
    ) {
        // Thunar Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    val parent = currentPath.substringBeforeLast('/').ifBlank { "/" }
                    onNavigate(parent)
                },
                modifier = Modifier.size(38.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Up", tint = KaliTextPrimary)
            }
            IconButton(onClick = { onNavigate("/home/kali") }, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.Home, contentDescription = "Home", tint = KaliCyan)
            }
            Surface(
                color = KaliSurfaceElevated,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .clickable { createDialogIsDir = true }
                    .testTag("fm_new_folder_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = null, tint = KaliAmber, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(L10n.pick(language, "مجلد جديد", "New Folder"), color = KaliTextPrimary, fontSize = 11.sp)
                }
            }
            Surface(
                color = KaliSurfaceElevated,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .clickable { createDialogIsDir = false }
                    .testTag("fm_new_file_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.NoteAdd, contentDescription = null, tint = KaliEmerald, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(L10n.pick(language, "ملف جديد", "New File"), color = KaliTextPrimary, fontSize = 11.sp)
                }
            }
            if (clipboardItem != null) {
                Surface(
                    color = KaliEmerald.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .border(1.dp, KaliEmerald, RoundedCornerShape(6.dp))
                        .clickable(onClick = onPasteHere)
                        .testTag("fm_paste_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ContentPaste, contentDescription = "Paste", tint = KaliEmerald, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            L10n.pick(language, "لصق (${clipboardItem.name})", "Paste (${clipboardItem.name})"),
                            color = KaliEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Surface(
                color = KaliBlue,
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .clickable { importLauncher.launch(arrayOf("*/*")) }
                    .testTag("fm_import_android_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = KaliTextPrimary, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(L10n.pick(language, "استيراد", "Import"), color = KaliTextPrimary, fontSize = 11.sp)
                }
            }
        }

        // Location Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurfaceElevated)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = L10n.pick(language, "الأماكن", "Places"),
                color = KaliAmber,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable { showPlacesOnNarrow = !showPlacesOnNarrow }
                    .padding(end = 10.dp)
                    .testTag("fm_places_toggle")
            )
            Text(
                text = "Location: $currentPath",
                color = KaliCyan,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }

        // Thunar Two-Pane: Left Places Sidebar + Main File List
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val showSidebar = maxWidth >= 520.dp || showPlacesOnNarrow
            Row(modifier = Modifier.fillMaxSize()) {
                if (showSidebar) {
                    Column(
                        modifier = Modifier
                            .width(142.dp)
                            .fillMaxHeight()
                            .background(KaliPanelBg)
                            .border(0.5.dp, KaliBorder)
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = L10n.pick(language, "الأماكن", "PLACES"),
                            color = KaliTextSecondary,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        places.forEach { (label, path, icon) ->
                            val active = currentPath == path
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (active) KaliBlue.copy(alpha = 0.25f) else KaliPanelBg,
                                        RoundedCornerShape(6.dp)
                                    )
                                    .clickable {
                                        onNavigate(path)
                                        showPlacesOnNarrow = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 7.dp)
                                    .testTag("fm_place_${path.substringAfterLast('/').ifEmpty { "root" }}")
                            ) {
                                Icon(icon, contentDescription = label, tint = if (active) KaliCyan else KaliAmber, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(label, color = KaliTextPrimary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (entries.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = L10n.pick(language, "المجلد فارغ", "Directory is empty"),
                                    color = KaliTextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    } else {
                        items(entries, key = { it.path }) { entry ->
                            Surface(
                                color = KaliSurface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, KaliBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (entry.isDirectory) onNavigate(entry.path) else onOpenInEditor(entry.path)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (entry.isDirectory) Icons.Default.Folder else Icons.Default.Description,
                                        contentDescription = null,
                                        tint = if (entry.isDirectory) KaliAmber else KaliCyan,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.name, color = KaliTextPrimary, fontWeight = FontWeight.Medium, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${entry.permissions} • ${if (entry.isDirectory) "DIR" else "${entry.sizeBytes} B"}",
                                            color = KaliTextSecondary,
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp
                                        )
                                    }
                                    IconButton(
                                        onClick = { onCopyItem(entry) },
                                        modifier = Modifier.size(32.dp).testTag("fm_copy_${entry.name}")
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", tint = KaliCyan, modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = { onCutItem(entry) },
                                        modifier = Modifier.size(32.dp).testTag("fm_cut_${entry.name}")
                                    ) {
                                        Icon(Icons.Default.ContentCut, contentDescription = "Cut", tint = KaliAmber, modifier = Modifier.size(16.dp))
                                    }
                                    IconButton(
                                        onClick = {
                                            renameTarget = entry
                                            renameText = entry.name
                                        },
                                        modifier = Modifier.size(32.dp).testTag("fm_rename_${entry.name}")
                                    ) {
                                        Icon(Icons.Default.DriveFileRenameOutline, contentDescription = "Rename", tint = KaliTextPrimary, modifier = Modifier.size(16.dp))
                                    }
                                    if (!entry.isDirectory) {
                                        IconButton(onClick = { onOpenInEditor(entry.path) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit", tint = KaliEmerald, modifier = Modifier.size(16.dp))
                                        }
                                        IconButton(onClick = { onShareWithAndroid(entry) }, modifier = Modifier.size(32.dp)) {
                                            Icon(Icons.Default.Share, contentDescription = "Share", tint = KaliCyan, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                    IconButton(
                                        onClick = { onDeleteItem(entry) },
                                        modifier = Modifier.size(32.dp).testTag("fm_delete_${entry.name}")
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = KaliCrimson, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (createDialogIsDir != null) {
        val isDir = createDialogIsDir == true
        AlertDialog(
            onDismissRequest = { createDialogIsDir = null },
            containerColor = KaliSurface,
            title = {
                Text(
                    if (isDir) L10n.pick(language, "إنشاء مجلد جديد", "Create New Folder")
                    else L10n.pick(language, "إنشاء ملف جديد", "Create New File"),
                    color = KaliTextPrimary
                )
            },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    label = { Text(L10n.pick(language, "الاسم", "Name")) }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onCreateItem(newName, isDir)
                    newName = ""
                    createDialogIsDir = null
                }) {
                    Text(L10n.confirm(language))
                }
            },
            dismissButton = {
                TextButton(onClick = { createDialogIsDir = null }) {
                    Text(L10n.cancel(language))
                }
            }
        )
    }

    if (renameTarget != null) {
        val target = renameTarget!!
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = KaliSurface,
            title = { Text(L10n.pick(language, "إعادة تسمية ${target.name}", "Rename ${target.name}"), color = KaliTextPrimary) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    singleLine = true,
                    label = { Text(L10n.pick(language, "الاسم الجديد", "New Name")) }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRenameItem(target, renameText)
                    renameTarget = null
                }) {
                    Text(L10n.confirm(language))
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text(L10n.cancel(language))
                }
            }
        )
    }
}

@Composable
fun TextEditorWindowContent(
    language: AppLanguage,
    filePath: String,
    content: String,
    onContentChange: (String) -> Unit,
    onSave: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliTerminalBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurface)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Mousepad — Kali Editor", color = KaliTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(filePath, color = KaliCyan, fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
            }
            Button(
                onClick = onSave,
                colors = ButtonDefaults.buttonColors(containerColor = KaliEmerald, contentColor = KaliObsidian),
                modifier = Modifier.testTag("editor_save_button")
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(L10n.pick(language, "حفظ", "Save"), fontWeight = FontWeight.Bold)
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(12.dp)
                .background(KaliObsidian, RoundedCornerShape(8.dp))
                .border(1.dp, KaliBorder, RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            BasicTextField(
                value = content,
                onValueChange = onContentChange,
                textStyle = TextStyle(
                    color = KaliTextPrimary,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                ),
                cursorBrush = SolidColor(KaliCyan),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("editor_text_area")
            )
        }
    }
}
