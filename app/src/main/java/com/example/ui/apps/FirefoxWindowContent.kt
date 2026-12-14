package com.example.ui.apps

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.core.L10n
import com.example.kali.AppLanguage
import com.example.kali.BrowserDownloadItem
import com.example.kali.BrowserTab
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.KaliBlue
import com.example.ui.theme.KaliBorder
import com.example.ui.theme.KaliCrimson
import com.example.ui.theme.KaliCyan
import com.example.ui.theme.KaliEmerald
import com.example.ui.theme.KaliObsidian
import com.example.ui.theme.KaliPanelBg
import com.example.ui.theme.KaliSurface
import com.example.ui.theme.KaliSurfaceElevated
import com.example.ui.theme.KaliTextPrimary
import com.example.ui.theme.KaliTextSecondary

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FirefoxWindowContent(
    language: AppLanguage,
    tabs: List<BrowserTab>,
    activeTabId: String,
    downloads: List<BrowserDownloadItem>,
    onAddTab: (String, String) -> Unit,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onUpdateTab: (String, String?, String?) -> Unit,
    onStartDownload: (String, String?) -> Unit,
    onToggleWindowFullscreen: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val clipboard = remember(context) {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }

    val activeTab = tabs.firstOrNull { it.id == activeTabId } ?: tabs.firstOrNull()
        ?: BrowserTab("tab_kali_home", "Kali Linux", "about:kali")

    var addressInput by remember(activeTab.id) { mutableStateOf(activeTab.url) }
    var loadProgress by remember { mutableIntStateOf(100) }
    var showDownloads by remember { mutableStateOf(false) }
    var textZoomPercent by remember { mutableIntStateOf(100) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val loadTargetInWebView: (WebView, String) -> Unit = { wv, targetUrl ->
        if (targetUrl == "about:kali") {
            wv.loadDataWithBaseURL(
                "https://www.kali.org/",
                kaliHomepageHtml(),
                "text/html",
                "UTF-8",
                null
            )
        } else {
            wv.loadUrl(targetUrl)
        }
    }

    val navigateTo: (String) -> Unit = { raw ->
        val trimmed = raw.trim()
        val url = when {
            trimmed == "about:kali" || trimmed.isEmpty() -> "about:kali"
            trimmed.startsWith("http://") || trimmed.startsWith("https://") -> trimmed
            trimmed.contains(".") -> "https://$trimmed"
            else -> "https://duckduckgo.com/?q=${trimmed.replace(" ", "+")}"
        }
        addressInput = url
        onUpdateTab(activeTab.id, null, url)
        webViewRef?.let { loadTargetInWebView(it, url) }
        showDownloads = false
    }

    LaunchedEffect(activeTab.id, activeTab.url) {
        addressInput = activeTab.url
        webViewRef?.let { wv ->
            loadTargetInWebView(wv, activeTab.url)
        }
    }

    LaunchedEffect(textZoomPercent) {
        webViewRef?.settings?.textZoom = textZoomPercent
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(KaliObsidian)
    ) {
        // Tab Strip (Firefox ESR Dark Multi-Tab Bar)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliPanelBg)
                .border(0.5.dp, KaliBorder)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { tab ->
                val selected = tab.id == activeTab.id
                Surface(
                    color = if (selected) KaliSurfaceElevated else KaliSurface,
                    shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 4.dp, bottomEnd = 4.dp),
                    modifier = Modifier
                        .border(
                            width = if (selected) 1.dp else 0.5.dp,
                            color = if (selected) KaliCyan else KaliBorder,
                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
                        )
                        .clickable { onSelectTab(tab.id) }
                        .testTag("firefox_tab_${tab.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tab.title.take(18),
                            color = if (selected) KaliCyan else KaliTextSecondary,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close tab",
                            tint = KaliTextSecondary,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable { onCloseTab(tab.id) }
                        )
                    }
                }
            }

            IconButton(
                onClick = { onAddTab("about:kali", "Kali Linux") },
                modifier = Modifier
                    .size(28.dp)
                    .testTag("firefox_new_tab_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Tab", tint = KaliCyan, modifier = Modifier.size(16.dp))
            }
        }

        // Firefox ESR Navigation & Address Toolbar (spacious URL bar even on compact 320dp portrait screens)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurface)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { webViewRef?.goBack() }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = KaliTextPrimary, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = { webViewRef?.goForward() }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Forward", tint = KaliTextPrimary, modifier = Modifier.size(16.dp))
            }
            IconButton(onClick = { webViewRef?.reload() }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Refresh, contentDescription = "Reload", tint = KaliTextPrimary, modifier = Modifier.size(16.dp))
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(KaliObsidian, RoundedCornerShape(6.dp))
                    .border(1.dp, KaliBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                BasicTextField(
                    value = addressInput,
                    onValueChange = { addressInput = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = KaliTextPrimary,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp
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
                    .size(34.dp)
                    .testTag("firefox_downloads_toggle")
            ) {
                Icon(
                    Icons.Default.Download,
                    contentDescription = "Downloads",
                    tint = if (showDownloads || downloads.isNotEmpty()) KaliCyan else KaliTextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Bookmarks & Browser Utilities Bar (Home, Copy/Paste URL, Zoom, Fullscreen + Kali Bookmarks)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(KaliSurfaceElevated)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            IconButton(onClick = { navigateTo("about:kali") }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Default.Home, contentDescription = "Kali Home", tint = KaliCyan, modifier = Modifier.size(15.dp))
            }
            IconButton(
                onClick = {
                    clipboard.setPrimaryClip(ClipData.newPlainText("URL", addressInput))
                    onNotify(L10n.pick(language, "تم نسخ الرابط", "Copied URL"))
                },
                modifier = Modifier.size(28.dp).testTag("firefox_copy_url_button")
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy URL", tint = KaliCyan, modifier = Modifier.size(14.dp))
            }
            IconButton(
                onClick = {
                    val clip = clipboard.primaryClip
                    val pasted = clip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                    if (pasted.isNotBlank()) navigateTo(pasted)
                },
                modifier = Modifier.size(28.dp).testTag("firefox_paste_url_button")
            ) {
                Icon(Icons.Default.ContentPaste, contentDescription = "Paste & Go", tint = KaliEmerald, modifier = Modifier.size(14.dp))
            }
            IconButton(
                onClick = { textZoomPercent = (textZoomPercent - 10).coerceAtLeast(60) },
                modifier = Modifier.size(28.dp).testTag("firefox_zoom_out_button")
            ) {
                Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = KaliTextSecondary, modifier = Modifier.size(14.dp))
            }
            IconButton(
                onClick = { textZoomPercent = (textZoomPercent + 10).coerceAtMost(200) },
                modifier = Modifier.size(28.dp).testTag("firefox_zoom_in_button")
            ) {
                Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = KaliTextSecondary, modifier = Modifier.size(14.dp))
            }
            IconButton(
                onClick = onToggleWindowFullscreen,
                modifier = Modifier.size(28.dp).testTag("firefox_fullscreen_button")
            ) {
                Icon(Icons.Default.Fullscreen, contentDescription = "Fullscreen", tint = KaliTextPrimary, modifier = Modifier.size(15.dp))
            }

            listOf(
                "Kali Linux" to "https://www.kali.org",
                "Kali Tools" to "https://www.kali.org/tools/",
                "Kali Docs" to "https://www.kali.org/docs/",
                "Kali NetHunter" to "https://www.kali.org/get-kali/#kali-mobile",
                "Exploit DB" to "https://www.exploit-db.com/",
                "OffSec" to "https://www.offsec.com/",
                "GitHub" to "https://github.com"
            ).forEach { (label, url) ->
                Surface(
                    color = KaliSurface,
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier
                        .border(0.5.dp, KaliBorder, RoundedCornerShape(4.dp))
                        .clickable { navigateTo(url) }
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
                        settings.textZoom = textZoomPercent
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                val next = request?.url?.toString().orEmpty()
                                if (next.startsWith("http")) {
                                    addressInput = next
                                    onUpdateTab(activeTab.id, null, next)
                                }
                                return false
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                val pageTitle = view?.title?.takeIf { it.isNotBlank() }
                                if (pageTitle != null) {
                                    onUpdateTab(activeTab.id, pageTitle, null)
                                }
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
                        loadTargetInWebView(this, activeTab.url)
                        webViewRef = this
                    }
                }
            )
        }
    }
}

private fun kaliHomepageHtml(): String = """
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8"/>
<meta name="viewport" content="width=device-width, initial-scale=1"/>
<title>Kali Linux</title>
<style>
  body {
    margin: 0;
    min-height: 100vh;
    background: radial-gradient(circle at 50% 35%, #123c52 0%, #09131c 62%, #05080d 100%);
    color: #e6f1f8;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif;
    display: flex;
    flex-direction: column;
    align-items: center;
  }
  header {
    width: 100%;
    padding: 14px 20px;
    box-sizing: border-box;
    display: flex;
    justify-content: space-between;
    align-items: center;
    background: rgba(11, 15, 23, 0.72);
    border-bottom: 1px solid #1d2d44;
  }
  .brand { font-weight: 800; letter-spacing: 2px; border: 2px solid #38bdf8; padding: 3px 10px; font-size: 13px; color: #ffffff; }
  nav a { color: #cbd5e1; text-decoration: none; margin-left: 14px; font-size: 12px; font-weight: 600; }
  main {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    text-align: center;
    padding: 28px 16px;
  }
  .emblem {
    width: 96px; height: 96px; border-radius: 50%;
    background: linear-gradient(135deg, #2563eb, #38bdf8);
    display: flex; align-items: center; justify-content: center;
    font-size: 38px; font-weight: 900; color: #fff;
    box-shadow: 0 0 36px rgba(56, 189, 248, 0.45);
    margin-bottom: 18px;
  }
  form { display: flex; width: 100%; max-width: 440px; gap: 8px; }
  input {
    flex: 1; padding: 11px 16px; border-radius: 999px; border: 1px solid #38bdf8;
    background: #ffffff; color: #0f172a; font-size: 13px; outline: none;
  }
  button {
    padding: 11px 18px; border-radius: 999px; border: none;
    background: #2563eb; color: #fff; font-weight: 700; cursor: pointer;
  }
  .links { display: flex; gap: 12px; margin-top: 18px; flex-wrap: wrap; justify-content: center; }
  .pill {
    background: #f8fafc; color: #0f172a; padding: 9px 18px; border-radius: 6px;
    text-decoration: none; font-weight: 700; font-size: 13px;
  }
</style>
</head>
<body>
<header>
  <span class="brand">KALI</span>
  <nav>
    <a href="https://www.kali.org/get-kali/">GET KALI</a>
    <a href="https://www.kali.org/docs/">DOCS</a>
    <a href="https://www.kali.org/tools/">TOOLS</a>
    <a href="https://www.kali.org/community/">COMMUNITY</a>
  </nav>
</header>
<main>
  <div class="emblem">K</div>
  <h2 style="margin: 0 0 14px; font-weight: 600;">Kali Linux Mobile Pro Browser</h2>
  <form action="https://duckduckgo.com/" method="get">
    <input type="text" name="q" placeholder="Want to know more about Kali? Search the web..." />
    <button type="submit">Go</button>
  </form>
  <div class="links">
    <a class="pill" href="https://www.kali.org/docs/">Documentation</a>
    <a class="pill" href="https://www.kali.org/tools/">Kali Tools</a>
    <a class="pill" href="https://www.exploit-db.com/">Exploit DB</a>
  </div>
</main>
</body>
</html>
""".trimIndent()
