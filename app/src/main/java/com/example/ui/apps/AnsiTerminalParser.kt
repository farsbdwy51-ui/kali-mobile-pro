package com.example.ui.apps

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.example.ui.theme.KaliAmber
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliCrimson
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliEmerald
import com.example.ui.theme.KaliTextPrimary
import com.example.ui.theme.KaliViolet

private val ANSI_SGR_REGEX = Regex("\u001B\\[([0-9;]*)m")

fun parseAnsiLine(raw: String, defaultColor: Color): AnnotatedString {
    if (!raw.contains('\u001B')) {
        return AnnotatedString(raw, spanStyle = SpanStyle(color = defaultColor))
    }
    return buildAnnotatedString {
        var currentColor = defaultColor
        var isBold = false
        var lastIndex = 0

        for (match in ANSI_SGR_REGEX.findAll(raw)) {
            if (match.range.first > lastIndex) {
                val segment = raw.substring(lastIndex, match.range.first)
                pushStyle(
                    SpanStyle(
                        color = currentColor,
                        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
                    )
                )
                append(segment)
                pop()
            }
            val codes = match.groupValues[1].split(";").mapNotNull { it.toIntOrNull() }
            if (codes.isEmpty() || codes.contains(0)) {
                currentColor = defaultColor
                isBold = false
            } else {
                for (code in codes) {
                    when (code) {
                        1 -> isBold = true
                        22 -> isBold = false
                        30 -> currentColor = Color(0xFF4B5563)
                        31, 91 -> currentColor = KaliCrimson
                        32, 92 -> currentColor = KaliEmerald
                        33, 93 -> currentColor = KaliAmber
                        34, 94 -> currentColor = KaliBlue
                        35, 95 -> currentColor = KaliViolet
                        36, 96 -> currentColor = KaliCyan
                        37, 97 -> currentColor = KaliTextPrimary
                    }
                }
            }
            lastIndex = match.range.last + 1
        }
        if (lastIndex < raw.length) {
            pushStyle(
                SpanStyle(
                    color = currentColor,
                    fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
                )
            )
            append(raw.substring(lastIndex))
            pop()
        }
    }
}
