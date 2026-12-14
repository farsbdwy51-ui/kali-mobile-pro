package com.example.ui.apps

import android.annotation.SuppressLint
import android.webkit.DownloadListener
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.L10n
import com.example.kali.AppLanguage
import com.example.kali.BrowserDownloadItem
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KaliBorder
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliEmerald
import com.example.ui.theme.KaliObsidian
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceElevated
import com.example.ui.theme.KaliTextPrimary
import com.example.ui.theme.KaliTextSecondary

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FirefoxWindowContent(
    language: AppLanguage,
    downloads: List<BrowserDownloadItem>,
    onStartDownload: (String, String?) -> Unit
) {
    var addressInput by remember { mutableStateOf("https://www.kali.org") }
    var loadProgress by remember { mutableIntStateOf(100) }
    var showDownloads by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val navigateTo: (String) -> Unit = { raw ->
        val trimmed = raw.trim()
        val url = when {
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") -> "https://$trimmed"
            else -> "https://duckduckgo.com/?q=${trimmed.replace(" ", "+")}"
        }
        addressInput = url
        webViewRef?.loadUrl(url)
        showDownloads = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliObsidian)
    ) {
        // Firefox ESR Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurface)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { webViewRef?.goBack() }, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = KaliTextPrimary)
            }
            IconButton(onClick = { webViewRef?.goForward() }, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward", tint = KaliTextPrimary)
            }
            IconButton(onClick = { webViewRef?.reload() }, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = "Reload", tint = KaliTextPrimary)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(KaliObsidian, RoundedCornerShape(6.dp))
                    .border(1.dp, KaliBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                BasicTextField(
                    value = addressInput,
                    onValueChange = { addressInput = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = KaliTextPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp
                    ),
                    cursorBrush = SolidColor(KaliCyan),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { navigateTo(addressInput) }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("firefox_url_input")
                )
            }

            IconButton(
                onClick = { showDownloads = !showDownloads },
                modifier = Modifier
                    .size(44.dp)
                    .testTag("firefox_downloads_toggle")
            ) {
                Icon(
                    Icons.Default.Download,
                    contentDescription = "Downloads",
                    tint = if (showDownloads || downloads.isNotEmpty()) KaliCyan else KaliTextSecondary
                )
            }
        }

        // Bookmarks bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurfaceElevated)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Kali Home" to "https://www.kali.org",
                "Kali Tools" to "https://www.kali.org/tools/",
                "NetHunter Rootfs" to "https://kali.download/nethunter-images/current/rootfs/",
                "Kali Docs" to "https://www.kali.org/docs/",
                "GitHub" to "https://github.com"
            ).forEach { (label, url) ->
                Surface(
                    color = KaliSurface,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.clickable { navigateTo(url) }
                ) {
                    Text(
                        text = label,
                        color = KaliTextPrimary,
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        if (loadProgress in 1..99) {
            LinearProgressIndicator(
                progress = { loadProgress / 100f },
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = KaliCyan
            )
        }

        if (showDownloads) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp)
            ) {
                Text(
                    text = L10n.pick(language, "مدير التنزيلات (/home/kali/Downloads)", "Download Manager (/home/kali/Downloads)"),
                    color = KaliCyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (downloads.isEmpty()) {
                    Text(
                        text = L10n.pick(language, "لا توجد تنزيلات حالية.", "No active or completed downloads yet."),
                        color = KaliTextSecondary,
                        fontSize = 13.sp
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(downloads, key = { it.id }) { dl ->
                            Surface(
                                color = KaliSurface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(dl.fileName, color = KaliTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("${dl.status} — ${dl.localPath}", color = KaliEmerald, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.builtInZoomControls = true
                        settings.displayZoomControls = false
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val next = request?.url?.toString().orEmpty()
                                if (next.startsWith("http")) addressInput = next
                                return false
                            }
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                loadProgress = newProgress
                            }
                        }
                        setDownloadListener(DownloadListener { url, _, contentDisposition, mimeType, _ ->
                            val guessed = URLUtil.guessFileName(url, contentDisposition, mimeType)
                            onStartDownload(url, guessed)
                            showDownloads = true
                        })
                        loadUrl(addressInput)
                        webViewRef = this
                    }
                }
            )
        }
    }
}
