package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.kali.KaliAppType
import com.example.ui.theme.KaliAmber
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCrimson
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliEmerald
import com.example.ui.theme.KaliViolet

fun KaliAppType.icon(): ImageVector = when (this) {
    KaliAppType.TERMINAL -> Icons.Default.Terminal
    KaliAppType.FIREFOX -> Icons.Default.Public
    KaliAppType.FILE_MANAGER -> Icons.Default.Folder
    KaliAppType.TEXT_EDITOR -> Icons.Default.EditNote
    KaliAppType.SOFTWARE_CENTER -> Icons.Default.ShoppingBag
    KaliAppType.SYSTEM_MONITOR -> Icons.Default.Speed
    KaliAppType.AI_ASSISTANT -> Icons.Default.AutoAwesome
    KaliAppType.GAMES_HUB -> Icons.Default.SportsEsports
    KaliAppType.SSH_SFTP -> Icons.Default.Lan
    KaliAppType.VNC_DISPLAY -> Icons.Default.Computer
    KaliAppType.SETTINGS -> Icons.Default.Settings
    KaliAppType.USER_GUIDE -> Icons.AutoMirrored.Filled.MenuBook
}

fun KaliAppType.accentColor(): Color = when (this) {
    KaliAppType.TERMINAL -> KaliCyan
    KaliAppType.FIREFOX -> Color(0xFFFF7139)
    KaliAppType.FILE_MANAGER -> KaliAmber
    KaliAppType.TEXT_EDITOR -> KaliEmerald
    KaliAppType.SOFTWARE_CENTER -> KaliBlue
    KaliAppType.SYSTEM_MONITOR -> KaliEmerald
    KaliAppType.AI_ASSISTANT -> KaliViolet
    KaliAppType.GAMES_HUB -> KaliCrimson
    KaliAppType.SSH_SFTP -> KaliCyan
    KaliAppType.VNC_DISPLAY -> KaliBlue
    KaliAppType.SETTINGS -> Color(0xFF9BA8BD)
    KaliAppType.USER_GUIDE -> KaliAmber
}
