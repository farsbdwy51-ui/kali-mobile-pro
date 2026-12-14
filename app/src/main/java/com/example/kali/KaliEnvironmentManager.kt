package com.example.kali

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.apache.commons.compress.archivers.tar.TarArchiveEntry
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.tukaani.xz.XZInputStream
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

private val Context.kaliDataStore by preferencesDataStore(name = "kali_mobile_pro_prefs")

data class SavedSessionSnapshot(
    val language: AppLanguage = AppLanguage.AR,
    val sessionRunning: Boolean = true,
    val currentWorkspace: Int = 1,
    val installedPackages: Set<String> = KaliSoftwareCatalog.defaultCorePackages,
    val openApps: List<KaliAppType> = listOf(KaliAppType.TERMINAL),
    val rootfsVariant: String = "",
    val rootfsSha256: String = "",
    val rootfsExtractedFiles: Int = 0,
    val displaySettings: DisplaySettings = DisplaySettings()
)

class KaliEnvironmentManager(private val context: Context) {

    companion object {
        private const val TAG = "KaliEnvManager"
        private val KEY_LANGUAGE = stringPreferencesKey("language")
        private val KEY_SESSION_RUNNING = booleanPreferencesKey("session_running")
        private val KEY_WORKSPACE = intPreferencesKey("workspace")
        private val KEY_INSTALLED_PKGS = stringPreferencesKey("installed_packages")
        private val KEY_OPEN_APPS = stringPreferencesKey("open_apps")
        private val KEY_ROOTFS_VARIANT = stringPreferencesKey("rootfs_variant")
        private val KEY_ROOTFS_SHA256 = stringPreferencesKey("rootfs_sha256")
        private val KEY_ROOTFS_FILES = intPreferencesKey("rootfs_files")
        private val KEY_IMMERSIVE = booleanPreferencesKey("display_immersive")
        private val KEY_TOUCH_MODE = booleanPreferencesKey("display_touch_mode")
        private val KEY_TERM_FONT_SP = floatPreferencesKey("display_term_font_sp")
        private val KEY_DESKTOP_SCALE = floatPreferencesKey("display_desktop_scale")
        private val KEY_DESKTOP_DPI = intPreferencesKey("display_desktop_dpi")
        private val KEY_ORIENTATION = stringPreferencesKey("display_orientation")
    }

    val kaliBaseDir: File = File(context.filesDir, "kali-arm64")
    val rootfsDir: File = File(kaliBaseDir, "rootfs")
    val homeDir: File = File(rootfsDir, "home/kali")
    val scriptsDir: File = File(kaliBaseDir, "scripts")
    val downloadsDir: File = File(homeDir, "Downloads")
    val projectsDir: File = File(homeDir, "Projects")

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    val savedSessionFlow: Flow<SavedSessionSnapshot> = context.kaliDataStore.data.map { prefs ->
        val lang = if (prefs[KEY_LANGUAGE] == "EN") AppLanguage.EN else AppLanguage.AR
        val running = prefs[KEY_SESSION_RUNNING] ?: true
        val ws = (prefs[KEY_WORKSPACE] ?: 1).coerceIn(1, 4)
        val pkgsRaw = prefs[KEY_INSTALLED_PKGS].orEmpty()
        val pkgs = if (pkgsRaw.isBlank()) {
            KaliSoftwareCatalog.defaultCorePackages
        } else {
            pkgsRaw.split(",").filter { it.isNotBlank() }.toSet()
        }
        val appsRaw = prefs[KEY_OPEN_APPS].orEmpty()
        val apps = if (appsRaw.isBlank()) {
            listOf(KaliAppType.TERMINAL)
        } else {
            appsRaw.split(",").mapNotNull { name ->
                KaliAppType.entries.firstOrNull { it.name == name }
            }
        }
        val orient = OrientationMode.entries.firstOrNull {
            it.name == prefs[KEY_ORIENTATION]
        } ?: OrientationMode.AUTO
        val display = DisplaySettings(
            isImmersiveFullscreen = prefs[KEY_IMMERSIVE] ?: true,
            isTouchMode = prefs[KEY_TOUCH_MODE] ?: true,
            terminalFontSizeSp = (prefs[KEY_TERM_FONT_SP] ?: 13f).coerceIn(10f, 22f),
            desktopScale = (prefs[KEY_DESKTOP_SCALE] ?: 1.0f).coerceIn(0.75f, 1.5f),
            desktopDpi = (prefs[KEY_DESKTOP_DPI] ?: 160).coerceIn(120, 280),
            orientationMode = orient
        )
        SavedSessionSnapshot(
            language = lang,
            sessionRunning = running,
            currentWorkspace = ws,
            installedPackages = pkgs,
            openApps = apps,
            rootfsVariant = prefs[KEY_ROOTFS_VARIANT].orEmpty(),
            rootfsSha256 = prefs[KEY_ROOTFS_SHA256].orEmpty(),
            rootfsExtractedFiles = prefs[KEY_ROOTFS_FILES] ?: 0,
            displaySettings = display
        )
    }

    suspend fun saveSessionSnapshot(
        language: AppLanguage,
        sessionRunning: Boolean,
        currentWorkspace: Int,
        installedPackages: Set<String>,
        openApps: List<KaliAppType>,
        displaySettings: DisplaySettings? = null
    ) {
        context.kaliDataStore.edit { prefs ->
            prefs[KEY_LANGUAGE] = language.name
            prefs[KEY_SESSION_RUNNING] = sessionRunning
            prefs[KEY_WORKSPACE] = currentWorkspace
            prefs[KEY_INSTALLED_PKGS] = installedPackages.joinToString(",")
            prefs[KEY_OPEN_APPS] = openApps.distinct().joinToString(",") { it.name }
            displaySettings?.let { ds ->
                prefs[KEY_IMMERSIVE] = ds.isImmersiveFullscreen
                prefs[KEY_TOUCH_MODE] = ds.isTouchMode
                prefs[KEY_TERM_FONT_SP] = ds.terminalFontSizeSp
                prefs[KEY_DESKTOP_SCALE] = ds.desktopScale
                prefs[KEY_DESKTOP_DPI] = ds.desktopDpi
                prefs[KEY_ORIENTATION] = ds.orientationMode.name
            }
        }
    }

    suspend fun initializeWorkspace(): KaliSetupStage = withContext(Dispatchers.IO) {
        val dirs = listOf(
            "bin", "etc", "etc/apt", "home/kali", "home/kali/.vnc",
            "home/kali/Desktop", "home/kali/Documents", "home/kali/Downloads",
            "home/kali/Projects", "opt", "root", "tmp", "usr/bin", "var/log"
        )
        dirs.forEach { File(rootfsDir, it).mkdirs() }
        scriptsDir.mkdirs()

        copyAssetScript("scripts/kali-setup.sh", File(scriptsDir, "kali-setup.sh"))
        copyAssetScript("scripts/proot-launch.sh", File(scriptsDir, "proot-launch.sh"))
        copyAssetScript("scripts/xfce-session.sh", File(scriptsDir, "xfce-session.sh"))
        copyAssetScript("scripts/xfce-stop.sh", File(scriptsDir, "xfce-stop.sh"))

        writeIfMissing(
            File(rootfsDir, "etc/os-release"),
            """
            PRETTY_NAME="Kali GNU/Linux Rolling (ARM64 PRoot)"
            NAME="Kali GNU/Linux"
            ID=kali
            ID_LIKE=debian
            VERSION_ID="2026.4"
            HOME_URL="https://www.kali.org/"
            """.trimIndent() + "\n"
        )
        writeIfMissing(
            File(rootfsDir, "etc/resolv.conf"),
            "nameserver 1.1.1.1\nnameserver 8.8.8.8\n"
        )
        writeIfMissing(
            File(rootfsDir, "etc/apt/sources.list"),
            "deb https://http.kali.org/kali kali-rolling main contrib non-free non-free-firmware\n"
        )
        writeIfMissing(
            File(homeDir, ".bashrc"),
            """
            export HOME=/home/kali
            export USER=kali
            export DISPLAY=:1
            export LANG=en_US.UTF-8
            PS1='┌──(kali㉿mobile-pro)-[\w]\n└─$ '
            alias ll='ls -la'
            """.trimIndent() + "\n"
        )
        writeIfMissing(
            File(homeDir, ".vnc/xstartup"),
            """
            #!/bin/sh
            unset SESSION_MANAGER
            unset DBUS_SESSION_BUS_ADDRESS
            export XDG_CURRENT_DESKTOP=XFCE
            exec dbus-launch --exit-with-session startxfce4
            """.trimIndent() + "\n"
        )
        writeIfMissing(
            File(homeDir, "README_KALI.txt"),
            """
            Kali Linux Mobile Pro — ARM64 PRoot Workspace
            ==============================================
            Mode: PRoot Unprivileged Userspace (Non-Root Android Host)
            Home: /home/kali
            Official Repo: https://http.kali.org/kali (kali-rolling arm64)
            Display: XFCE4 / RFB VNC :1 (127.0.0.1:5901)
            """.trimIndent() + "\n"
        )
        writeIfMissing(
            File(projectsDir, "network_check.py"),
            """
            #!/usr/bin/env python3
            import platform, socket

            print("Architecture:", platform.machine())
            print("Host:", socket.gethostname())
            """.trimIndent() + "\n"
        )

        val snapshot = savedSessionFlow.first()
        if (snapshot.rootfsVariant.isNotBlank() && snapshot.rootfsSha256.isNotBlank()) {
            val diskMb = calculateFolderSizeBytes(rootfsDir) / (1024L * 1024L)
            KaliSetupStage.FullRootfsReady(
                variantId = snapshot.rootfsVariant,
                sha256 = snapshot.rootfsSha256,
                extractedFiles = snapshot.rootfsExtractedFiles,
                diskUsageMb = diskMb
            )
        } else {
            KaliSetupStage.BootstrapReady
        }
    }

    suspend fun downloadVerifyAndExtractRootfs(
        variant: KaliRootfsVariant,
        onStage: (KaliSetupStage) -> Unit
    ): KaliSetupStage = withContext(Dispatchers.IO) {
        val archiveFile = File(kaliBaseDir, variant.fileName)
        try {
            kaliBaseDir.mkdirs()

            // 1. Fetch official SHA256SUMS first
            onStage(KaliSetupStage.Downloading(0L, 1L, "SHA256SUMS"))
            val expectedSha256 = fetchExpectedSha256(variant.sha256SumsUrl, variant.fileName)

            // 2. Stream download official ARM64 rootfs tarball
            val req = Request.Builder().url(variant.downloadUrl).build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val err = KaliSetupStage.Error("HTTP ${resp.code}: ${resp.message}")
                    onStage(err)
                    return@withContext err
                }
                val body = resp.body ?: run {
                    val err = KaliSetupStage.Error("Empty response body from ${variant.downloadUrl}")
                    onStage(err)
                    return@withContext err
                }
                val totalBytes = body.contentLength()
                var bytesRead = 0L
                val buffer = ByteArray(64 * 1024)
                body.byteStream().use { input ->
                    FileOutputStream(archiveFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            bytesRead += read
                            onStage(KaliSetupStage.Downloading(bytesRead, totalBytes, variant.fileName))
                        }
                    }
                }
            }

            // 3. Verify SHA-256 integrity
            onStage(KaliSetupStage.VerifyingSha256(variant.fileName))
            val actualSha256 = computeSha256(archiveFile)
            if (!expectedSha256.isNullOrBlank() && !actualSha256.equals(expectedSha256, ignoreCase = true)) {
                archiveFile.delete()
                val err = KaliSetupStage.Error(
                    "SHA-256 mismatch! Expected $expectedSha256 but got $actualSha256"
                )
                onStage(err)
                return@withContext err
            }

            // 4. Extract .tar.xz securely into rootfsDir
            var extractedCount = 0
            val canonicalRoot = rootfsDir.canonicalFile
            BufferedInputStream(FileInputStream(archiveFile)).use { bufferedIn ->
                XZInputStream(bufferedIn).use { xzIn ->
                    TarArchiveInputStream(xzIn).use { tarIn ->
                        var entry: TarArchiveEntry? = tarIn.nextEntry
                        while (entry != null) {
                            val cleanName = entry.name.removePrefix("./").removePrefix("/")
                            if (cleanName.isNotBlank() && !cleanName.startsWith("dev/")) {
                                val outFile = File(canonicalRoot, cleanName)
                                val canonicalOut = outFile.canonicalPath
                                if (canonicalOut.startsWith(canonicalRoot.canonicalPath)) {
                                    if (entry.isDirectory) {
                                        outFile.mkdirs()
                                    } else if (!entry.isSymbolicLink && !entry.isLink) {
                                        outFile.parentFile?.mkdirs()
                                        FileOutputStream(outFile).use { out ->
                                            tarIn.copyTo(out, bufferSize = 32 * 1024)
                                        }
                                        if ((entry.mode and 0b001_000_000) != 0) {
                                            outFile.setExecutable(true, false)
                                        }
                                    }
                                    extractedCount++
                                    if (extractedCount % 150 == 0) {
                                        onStage(KaliSetupStage.Extracting(extractedCount, cleanName))
                                    }
                                }
                            }
                            entry = tarIn.nextEntry
                        }
                    }
                }
            }

            // 5. Configure DNS, apt sources, and XFCE xstartup
            onStage(KaliSetupStage.Configuring("Configuring PRoot & XFCE4"))
            initializeWorkspace()
            archiveFile.delete()

            val diskMb = calculateFolderSizeBytes(rootfsDir) / (1024L * 1024L)
            context.kaliDataStore.edit { prefs ->
                prefs[KEY_ROOTFS_VARIANT] = variant.id
                prefs[KEY_ROOTFS_SHA256] = actualSha256
                prefs[KEY_ROOTFS_FILES] = extractedCount
            }

            val ready = KaliSetupStage.FullRootfsReady(
                variantId = variant.id,
                sha256 = actualSha256,
                extractedFiles = extractedCount,
                diskUsageMb = diskMb
            )
            onStage(ready)
            ready
        } catch (e: Exception) {
            Log.e(TAG, "Rootfs setup failed", e)
            archiveFile.delete()
            val err = KaliSetupStage.Error(e.localizedMessage ?: "Rootfs setup failed")
            onStage(err)
            err
        }
    }

    suspend fun fetchOfficialArm64RepoHealth(): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(KaliSoftwareCatalog.OFFICIAL_PACKAGES_GZ_URL)
                .head()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    error("HTTP ${resp.code} from official Kali repo")
                }
                val bytes = resp.header("Content-Length")?.toLongOrNull() ?: 0L
                val mb = String.format("%.1f MB", bytes / (1024.0 * 1024.0))
                "kali-rolling/main/binary-arm64 online ($mb index)"
            }
        }
    }

    suspend fun downloadFileToKaliDownloads(url: String, fileNameHint: String? = null): Result<File> =
        withContext(Dispatchers.IO) {
            runCatching {
                downloadsDir.mkdirs()
                val safeName = (fileNameHint ?: url.substringAfterLast('/').substringBefore('?'))
                    .ifBlank { "download_${System.currentTimeMillis()}.bin" }
                    .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                val target = File(downloadsDir, safeName)
                val req = Request.Builder().url(url).build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    val body = resp.body ?: error("Empty download body")
                    body.byteStream().use { input ->
                        FileOutputStream(target).use { output ->
                            input.copyTo(output)
                        }
                    }
                }
                target
            }
        }

    suspend fun exportBackupToUri(destUri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            context.contentResolver.openOutputStream(destUri)?.use { os ->
                ZipOutputStream(os).use { zip ->
                    val rootLen = homeDir.canonicalPath.length
                    homeDir.walkTopDown().forEach { file ->
                        if (file.isFile) {
                            val rel = file.canonicalPath.substring(rootLen).trimStart(File.separatorChar)
                            zip.putNextEntry(ZipEntry("home/kali/$rel"))
                            FileInputStream(file).use { it.copyTo(zip) }
                            zip.closeEntry()
                            count++
                        }
                    }
                }
            } ?: error("Cannot open destination URI for backup")
            count
        }
    }

    suspend fun importBackupFromUri(srcUri: Uri): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            var count = 0
            val canonicalRoot = rootfsDir.canonicalFile
            context.contentResolver.openInputStream(srcUri)?.use { input ->
                ZipInputStream(BufferedInputStream(input)).use { zip ->
                    var entry = zip.nextEntry
                    while (entry != null) {
                        val name = entry.name.trimStart('/')
                        if (name.isNotBlank() && !entry.isDirectory) {
                            val dest = File(canonicalRoot, name)
                            if (dest.canonicalPath.startsWith(canonicalRoot.canonicalPath)) {
                                dest.parentFile?.mkdirs()
                                FileOutputStream(dest).use { out -> zip.copyTo(out) }
                                count++
                            }
                        }
                        zip.closeEntry()
                        entry = zip.nextEntry
                    }
                }
            } ?: error("Cannot read backup archive URI")
            count
        }
    }

    private fun fetchExpectedSha256(url: String, targetFileName: String): String? {
        return try {
            val req = Request.Builder().url(url).build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val body = resp.body?.string().orEmpty()
                body.lineSequence()
                    .firstOrNull { it.contains(targetFileName) }
                    ?.trim()
                    ?.split(Regex("\\s+"))
                    ?.firstOrNull()
                    ?.takeIf { it.length == 64 }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Unable to fetch SHA256SUMS, proceeding with computed digest log", e)
            null
        }
    }

    private fun computeSha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(32 * 1024)
        FileInputStream(file).use { fis ->
            while (true) {
                val read = fis.read(buffer)
                if (read == -1) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun copyAssetScript(assetPath: String, dest: File) {
        try {
            context.assets.open(assetPath).use { input ->
                FileOutputStream(dest).use { output -> input.copyTo(output) }
            }
            dest.setExecutable(true, false)
        } catch (e: Exception) {
            Log.w(TAG, "Could not copy asset $assetPath", e)
        }
    }

    private fun writeIfMissing(file: File, content: String) {
        if (!file.exists()) {
            file.parentFile?.mkdirs()
            file.writeText(content)
        }
    }

    private fun calculateFolderSizeBytes(dir: File): Long {
        if (!dir.exists()) return 0L
        return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }
}
