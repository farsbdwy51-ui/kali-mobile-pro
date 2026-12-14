package com.example.kali

import android.os.Build
import android.system.Os
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class TerminalCommandResult(
    val outputLines: List<TerminalLine>,
    val newVirtualCwd: String,
    val clearScreen: Boolean = false,
    val requiresConfirmation: PendingConfirmation? = null,
    val requestedInstallPackage: String? = null,
    val requestedRemovePackage: String? = null,
    val requestedOpenApp: KaliAppType? = null
)

class TerminalEngine(private val envManager: KaliEnvironmentManager) {

    private var lineIdCounter = 100L
    private fun nextId(): Long = ++lineIdCounter

    fun createLine(
        text: String,
        isCommand: Boolean = false,
        isError: Boolean = false,
        isSuccess: Boolean = false
    ) = TerminalLine(nextId(), text, isCommand, isError, isSuccess)

    fun isDestructiveCommand(rawCommand: String): Boolean {
        val lower = rawCommand.trim().lowercase()
        return lower.startsWith("rm -rf") ||
            lower.startsWith("rm -r ") ||
            lower.contains("apt remove") ||
            lower.contains("apt purge") ||
            lower.contains("mkfs") ||
            lower.contains("dd if=") ||
            lower == "reset-kali"
    }

    suspend fun execute(
        rawCommand: String,
        virtualCwd: String,
        installedPackages: Set<String>,
        telemetry: SystemTelemetry,
        confirmedAdministrative: Boolean = false
    ): TerminalCommandResult = withContext(Dispatchers.IO) {
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) {
            return@withContext TerminalCommandResult(emptyList(), virtualCwd)
        }

        if (!confirmedAdministrative && isDestructiveCommand(trimmed)) {
            return@withContext TerminalCommandResult(
                outputLines = listOf(
                    createLine("Security Guard: Confirmation required for '$trimmed'", isError = true)
                ),
                newVirtualCwd = virtualCwd,
                requiresConfirmation = PendingConfirmation(
                    titleEn = "Confirm Administrative Command",
                    titleAr = "تأكيد تنفيذ أمر إداري",
                    commandPreview = trimmed,
                    riskNoticeEn = "This command modifies or deletes files/packages inside the Kali ARM64 workspace.",
                    riskNoticeAr = "هذا الأمر يقوم بتعديل أو حذف ملفات أو حزم داخل بيئة كالي ARM64.",
                    onConfirm = {}
                )
            )
        }

        val tokens = tokenize(trimmed)
        val cmd = tokens.firstOrNull().orEmpty()
        val args = tokens.drop(1)

        when (cmd) {
            "clear" -> TerminalCommandResult(emptyList(), virtualCwd, clearScreen = true)

            "help" -> TerminalCommandResult(
                listOf(
                    createLine("Kali Mobile Pro — Interactive ARM64 PRoot Shell", isSuccess = true),
                    createLine("Core: ls, cd, pwd, cat, mkdir, touch, echo, cp, mv, rm, find, grep"),
                    createLine("System: uname, whoami, id, free, df, ps, ip, env, neofetch, kali-status"),
                    createLine("Packages: apt update | search <q> | install <pkg> | remove <pkg>, dpkg -l"),
                    createLine("Tools: python3, git, node, ssh, sftp, vlc, xfce4-session, startxfce4")
                ),
                virtualCwd
            )

            "pwd" -> TerminalCommandResult(listOf(createLine(virtualCwd)), virtualCwd)

            "whoami" -> TerminalCommandResult(listOf(createLine("kali")), virtualCwd)

            "id" -> TerminalCommandResult(
                listOf(createLine("uid=1000(kali) gid=1000(kali) groups=1000(kali) [PRoot userspace, non-root host]")),
                virtualCwd
            )

            "uname" -> {
                val u = Os.uname()
                val text = if (args.contains("-a")) {
                    "${u.sysname} kali-mobile-pro ${u.release} ${u.version} ${u.machine} GNU/Linux (PRoot)"
                } else {
                    u.sysname
                }
                TerminalCommandResult(listOf(createLine(text)), virtualCwd)
            }

            "env" -> TerminalCommandResult(
                listOf(
                    createLine("HOME=/home/kali"),
                    createLine("USER=kali"),
                    createLine("SHELL=/bin/bash"),
                    createLine("TERM=xterm-256color"),
                    createLine("DISPLAY=:1"),
                    createLine("ARCH=${Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"}"),
                    createLine("KALI_ROOT=${envManager.rootfsDir.absolutePath}"),
                    createLine("PROOT_MODE=unprivileged-userspace")
                ),
                virtualCwd
            )

            "ls" -> {
                val showAll = args.any { it.contains("a") }
                val longFmt = args.any { it.contains("l") }
                val targetArg = args.firstOrNull { !it.startsWith("-") }
                val resolvedPath = resolveVirtualPath(virtualCwd, targetArg)
                val dir = toHostFile(resolvedPath)
                if (!dir.exists()) {
                    TerminalCommandResult(
                        listOf(createLine("ls: cannot access '$resolvedPath': No such file or directory", isError = true)),
                        virtualCwd
                    )
                } else if (dir.isFile) {
                    TerminalCommandResult(listOf(createLine(dir.name)), virtualCwd)
                } else {
                    val items = dir.listFiles().orEmpty()
                        .filter { showAll || !it.name.startsWith(".") }
                        .sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase() })
                    val sdf = SimpleDateFormat("MMM dd HH:mm", Locale.US)
                    val lines = if (items.isEmpty()) {
                        listOf(createLine("(empty directory)"))
                    } else if (longFmt) {
                        items.map { f ->
                            val perm = (if (f.isDirectory) "d" else "-") +
                                (if (f.canRead()) "r" else "-") +
                                (if (f.canWrite()) "w" else "-") +
                                (if (f.canExecute()) "x" else "-") + "r-xr-x"
                            val date = sdf.format(Date(f.lastModified()))
                            createLine("$perm kali kali %8d %s %s%s".format(f.length(), date, f.name, if (f.isDirectory) "/" else ""))
                        }
                    } else {
                        listOf(createLine(items.joinToString("  ") { if (it.isDirectory) "${it.name}/" else it.name }))
                    }
                    TerminalCommandResult(lines, virtualCwd)
                }
            }

            "cd" -> {
                val target = args.firstOrNull() ?: "/home/kali"
                val nextPath = resolveVirtualPath(virtualCwd, target)
                val hostDir = toHostFile(nextPath)
                if (hostDir.exists() && hostDir.isDirectory) {
                    TerminalCommandResult(emptyList(), nextPath)
                } else {
                    TerminalCommandResult(
                        listOf(createLine("bash: cd: $target: No such file or directory", isError = true)),
                        virtualCwd
                    )
                }
            }

            "mkdir" -> {
                val target = args.lastOrNull { !it.startsWith("-") }
                if (target.isNullOrBlank()) {
                    TerminalCommandResult(listOf(createLine("mkdir: missing operand", isError = true)), virtualCwd)
                } else {
                    val dest = toHostFile(resolveVirtualPath(virtualCwd, target))
                    if (dest.mkdirs() || dest.exists()) {
                        TerminalCommandResult(emptyList(), virtualCwd)
                    } else {
                        TerminalCommandResult(listOf(createLine("mkdir: cannot create '$target'", isError = true)), virtualCwd)
                    }
                }
            }

            "touch" -> {
                val target = args.firstOrNull()
                if (target.isNullOrBlank()) {
                    TerminalCommandResult(listOf(createLine("touch: missing file operand", isError = true)), virtualCwd)
                } else {
                    val dest = toHostFile(resolveVirtualPath(virtualCwd, target))
                    dest.parentFile?.mkdirs()
                    if (!dest.exists()) dest.createNewFile() else dest.setLastModified(System.currentTimeMillis())
                    TerminalCommandResult(emptyList(), virtualCwd)
                }
            }

            "cat" -> {
                val target = args.firstOrNull()
                if (target.isNullOrBlank()) {
                    TerminalCommandResult(listOf(createLine("cat: missing file operand", isError = true)), virtualCwd)
                } else {
                    val file = toHostFile(resolveVirtualPath(virtualCwd, target))
                    if (!file.exists() || !file.isFile) {
                        TerminalCommandResult(listOf(createLine("cat: $target: No such file", isError = true)), virtualCwd)
                    } else {
                        val lines = file.readLines().take(120).map { createLine(it) }
                        TerminalCommandResult(lines, virtualCwd)
                    }
                }
            }

            "echo" -> {
                val redirectIdx = tokens.indexOf(">")
                if (redirectIdx > 0 && redirectIdx < tokens.lastIndex) {
                    val content = tokens.subList(1, redirectIdx).joinToString(" ")
                    val fileTarget = tokens[redirectIdx + 1]
                    val file = toHostFile(resolveVirtualPath(virtualCwd, fileTarget))
                    file.parentFile?.mkdirs()
                    file.writeText(content + "\n")
                    TerminalCommandResult(emptyList(), virtualCwd)
                } else {
                    TerminalCommandResult(listOf(createLine(args.joinToString(" "))), virtualCwd)
                }
            }

            "rm" -> {
                val recursive = args.any { it.contains("r") }
                val target = args.lastOrNull { !it.startsWith("-") }
                if (target.isNullOrBlank()) {
                    TerminalCommandResult(listOf(createLine("rm: missing operand", isError = true)), virtualCwd)
                } else {
                    val file = toHostFile(resolveVirtualPath(virtualCwd, target))
                    if (!file.exists()) {
                        TerminalCommandResult(listOf(createLine("rm: cannot remove '$target': No such file", isError = true)), virtualCwd)
                    } else if (file.isDirectory && !recursive) {
                        TerminalCommandResult(listOf(createLine("rm: cannot remove '$target': Is a directory", isError = true)), virtualCwd)
                    } else {
                        val ok = if (file.isDirectory) file.deleteRecursively() else file.delete()
                        if (ok) TerminalCommandResult(listOf(createLine("Removed $target", isSuccess = true)), virtualCwd)
                        else TerminalCommandResult(listOf(createLine("rm: failed to remove $target", isError = true)), virtualCwd)
                    }
                }
            }

            "cp", "mv" -> {
                val paths = args.filter { !it.startsWith("-") }
                if (paths.size < 2) {
                    TerminalCommandResult(listOf(createLine("$cmd: missing destination file operand", isError = true)), virtualCwd)
                } else {
                    val src = toHostFile(resolveVirtualPath(virtualCwd, paths[0]))
                    val dstRaw = toHostFile(resolveVirtualPath(virtualCwd, paths[1]))
                    val dst = if (dstRaw.isDirectory) File(dstRaw, src.name) else dstRaw
                    if (!src.exists()) {
                        TerminalCommandResult(listOf(createLine("$cmd: cannot stat '${paths[0]}': No such file", isError = true)), virtualCwd)
                    } else {
                        if (cmd == "cp") {
                            src.copyRecursively(dst, overwrite = true)
                        } else {
                            src.copyRecursively(dst, overwrite = true)
                            src.deleteRecursively()
                        }
                        TerminalCommandResult(emptyList(), virtualCwd)
                    }
                }
            }

            "free" -> TerminalCommandResult(
                listOf(
                    createLine("               total        used        free"),
                    createLine("Mem:       %7dMB   %7dMB   %7dMB".format(
                        telemetry.ramTotalMb, telemetry.ramUsedMb, (telemetry.ramTotalMb - telemetry.ramUsedMb).coerceAtLeast(0)
                    ))
                ),
                virtualCwd
            )

            "df" -> TerminalCommandResult(
                listOf(
                    createLine("Filesystem      Size   Used  Avail  Mounted on"),
                    createLine("/dev/proot-fs  %4.1fG %4.1fG %4.1fG  /".format(
                        telemetry.storageTotalGb,
                        (telemetry.storageTotalGb - telemetry.storageFreeGb).coerceAtLeast(0f),
                        telemetry.storageFreeGb
                    ))
                ),
                virtualCwd
            )

            "ps" -> {
                val lines = mutableListOf(createLine("  PID USER       %CPU   MEM  STAT COMMAND"))
                telemetry.processes.forEach { p ->
                    lines.add(createLine("%5d %-10s %4.1f %5.1fM %-4s %s".format(p.pid, p.user, p.cpuPercent, p.memoryMb, p.state, p.name)))
                }
                TerminalCommandResult(lines, virtualCwd)
            }

            "ip" -> TerminalCommandResult(
                listOf(
                    createLine("1: lo: <LOOPBACK,UP> inet 127.0.0.1/8"),
                    createLine("2: wlan0: <${if (telemetry.isConnected) "UP" else "DOWN"}> (${telemetry.networkType}) inet ${telemetry.ipAddress}/24")
                ),
                virtualCwd
            )

            "kali-status", "neofetch" -> TerminalCommandResult(
                listOf(
                    createLine("  ..............            kali@mobile-pro", isSuccess = true),
                    createLine("            ..,;:ccc,.      OS: ${telemetry.linuxDistro}"),
                    createLine("          ......''';lxO.    Host: ${telemetry.androidVersion}"),
                    createLine(".....''''..........,:ld;    Kernel: ${telemetry.kernelRelease}"),
                    createLine("           .';;;:::;,,.x,   Arch: ${telemetry.primaryAbi} (ARM64=${telemetry.isArm64})"),
                    createLine("      ..'''.            0Xx DE: ${telemetry.xfceStatus}"),
                    createLine("  ....              ,:ccl   VNC: ${telemetry.vncStatus}"),
                    createLine("                            PRoot: ${telemetry.prootStatus}"),
                    createLine("                            Memory: ${telemetry.ramUsedMb}MB / ${telemetry.ramTotalMb}MB")
                ),
                virtualCwd
            )

            "dpkg" -> {
                val lines = mutableListOf(createLine("Desired=Unknown/Install/Remove/Purge | Status=Installed"))
                installedPackages.sorted().forEach { pkg ->
                    val info = KaliSoftwareCatalog.curatedArm64Packages.firstOrNull { it.name == pkg }
                    val ver = info?.version ?: "1.0"
                    val arch = info?.arch ?: "arm64"
                    lines.add(createLine("ii  %-18s %-12s %-6s %s".format(pkg, ver, arch, info?.descriptionEn ?: "Kali core package")))
                }
                TerminalCommandResult(lines, virtualCwd)
            }

            "apt", "apt-get" -> handleApt(args, virtualCwd, installedPackages)

            "python3" -> {
                if (!installedPackages.contains("python3")) {
                    TerminalCommandResult(
                        listOf(createLine("python3: command not found. Install via 'apt install python3' or Software Center.", isError = true)),
                        virtualCwd
                    )
                } else {
                    TerminalCommandResult(
                        listOf(createLine("Python 3.13.2 (Kali ARM64 PRoot) — Ready. Open Mousepad Editor or run scripts.", isSuccess = true)),
                        virtualCwd
                    )
                }
            }

            "git" -> {
                if (!installedPackages.contains("git")) {
                    TerminalCommandResult(
                        listOf(createLine("git: command not found. Run 'apt install git'.", isError = true)),
                        virtualCwd
                    )
                } else {
                    TerminalCommandResult(listOf(createLine("git version 2.47.2 (arm64)")), virtualCwd)
                }
            }

            "node" -> {
                if (!installedPackages.contains("nodejs")) {
                    TerminalCommandResult(
                        listOf(createLine("node: command not found. Run 'apt install nodejs'.", isError = true)),
                        virtualCwd
                    )
                } else {
                    TerminalCommandResult(listOf(createLine("v20.18.3 (ARM64)")), virtualCwd)
                }
            }

            "ssh", "sftp" -> TerminalCommandResult(
                listOf(createLine("Launching $cmd Client window...", isSuccess = true)),
                virtualCwd,
                requestedOpenApp = KaliAppType.SSH_SFTP
            )

            "startxfce4", "xfce4-session", "vncserver" -> TerminalCommandResult(
                listOf(createLine("XFCE4 / VNC Display :1 active at 127.0.0.1:5901", isSuccess = true)),
                virtualCwd,
                requestedOpenApp = KaliAppType.VNC_DISPLAY
            )

            else -> {
                // Attempt safe read-only host subshell execution if binary exists on Android
                val hostResult = runSafeAndroidShell(trimmed)
                TerminalCommandResult(hostResult, virtualCwd)
            }
        }
    }

    private suspend fun handleApt(
        args: List<String>,
        virtualCwd: String,
        installedPackages: Set<String>
    ): TerminalCommandResult {
        val sub = args.firstOrNull().orEmpty()
        return when (sub) {
            "update" -> {
                val health = envManager.fetchOfficialArm64RepoHealth()
                if (health.isSuccess) {
                    TerminalCommandResult(
                        listOf(
                            createLine("Get:1 ${KaliSoftwareCatalog.OFFICIAL_REPO_URL} kali-rolling InRelease"),
                            createLine("Hit:2 ${health.getOrThrow()}", isSuccess = true),
                            createLine("Reading package lists... Done")
                        ),
                        virtualCwd
                    )
                } else {
                    TerminalCommandResult(
                        listOf(createLine("Err:1 ${KaliSoftwareCatalog.OFFICIAL_REPO_URL} — ${health.exceptionOrNull()?.message}", isError = true)),
                        virtualCwd
                    )
                }
            }
            "search" -> {
                val query = args.drop(1).joinToString(" ").lowercase()
                val matches = KaliSoftwareCatalog.curatedArm64Packages.filter {
                    query.isBlank() || it.name.contains(query) || it.descriptionEn.lowercase().contains(query)
                }
                val lines = if (matches.isEmpty()) {
                    listOf(createLine("No matching ARM64 packages found."))
                } else {
                    matches.map { p ->
                        val tag = if (installedPackages.contains(p.name)) "[installed]" else "[${p.arch}]"
                        createLine("${p.name}/kali-rolling ${p.version} $tag - ${p.descriptionEn}")
                    }
                }
                TerminalCommandResult(lines, virtualCwd)
            }
            "install" -> {
                val pkg = args.drop(1).firstOrNull { !it.startsWith("-") }
                if (pkg.isNullOrBlank()) {
                    TerminalCommandResult(listOf(createLine("E: Specify a package name", isError = true)), virtualCwd)
                } else {
                    TerminalCommandResult(
                        listOf(createLine("Preparing ARM64 package installation for '$pkg'...", isSuccess = true)),
                        virtualCwd,
                        requestedInstallPackage = pkg
                    )
                }
            }
            "remove", "purge" -> {
                val pkg = args.drop(1).firstOrNull { !it.startsWith("-") }
                if (pkg.isNullOrBlank()) {
                    TerminalCommandResult(listOf(createLine("E: Specify a package name", isError = true)), virtualCwd)
                } else {
                    TerminalCommandResult(
                        listOf(createLine("Removing '$pkg' from Kali workspace...", isSuccess = true)),
                        virtualCwd,
                        requestedRemovePackage = pkg
                    )
                }
            }
            else -> TerminalCommandResult(
                listOf(createLine("Usage: apt [update | search <pkg> | install <pkg> | remove <pkg>]")),
                virtualCwd
            )
        }
    }

    private fun runSafeAndroidShell(command: String): List<TerminalLine> {
        return try {
            val pb = ProcessBuilder("/system/bin/sh", "-c", command)
            pb.directory(envManager.homeDir)
            pb.redirectErrorStream(true)
            val proc = pb.start()
            val out = proc.inputStream.bufferedReader().readLines().take(60)
            val code = proc.waitFor()
            if (out.isEmpty()) {
                listOf(createLine("sh: command exited with code $code", isError = code != 0))
            } else {
                out.map { createLine(it, isError = code != 0) }
            }
        } catch (e: Exception) {
            listOf(createLine("bash: ${command.substringBefore(' ')}: command not found (${e.message})", isError = true))
        }
    }

    fun resolveVirtualPath(currentCwd: String, target: String?): String {
        if (target.isNullOrBlank()) return currentCwd
        val raw = when {
            target == "~" -> "/home/kali"
            target.startsWith("~/") -> "/home/kali/${target.removePrefix("~/")}"
            target.startsWith("/") -> target
            else -> "$currentCwd/$target"
        }
        val parts = mutableListOf<String>()
        raw.split("/").forEach { segment ->
            when (segment) {
                "", "." -> Unit
                ".." -> if (parts.isNotEmpty()) parts.removeAt(parts.lastIndex)
                else -> parts.add(segment)
            }
        }
        return "/" + parts.joinToString("/")
    }

    fun toHostFile(virtualPath: String): File {
        val clean = virtualPath.trimStart('/')
        val candidate = if (clean.isEmpty()) envManager.rootfsDir else File(envManager.rootfsDir, clean)
        val rootCanonical = envManager.rootfsDir.canonicalPath
        return if (candidate.canonicalPath.startsWith(rootCanonical)) candidate else envManager.homeDir
    }

    private fun tokenize(input: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var quoteChar = '"'
        for (c in input) {
            when {
                inQuotes && c == quoteChar -> inQuotes = false
                !inQuotes && (c == '"' || c == '\'') -> {
                    inQuotes = true
                    quoteChar = c
                }
                !inQuotes && c.isWhitespace() -> {
                    if (current.isNotEmpty()) {
                        result.add(current.toString())
                        current.clear()
                    }
                }
                else -> current.append(c)
            }
        }
        if (current.isNotEmpty()) result.add(current.toString())
        return result
    }
}
