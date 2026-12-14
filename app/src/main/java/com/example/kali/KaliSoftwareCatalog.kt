package com.example.kali

object KaliSoftwareCatalog {
    const val OFFICIAL_REPO_URL = "https://http.kali.org/kali"
    const val OFFICIAL_PACKAGES_GZ_URL =
        "https://http.kali.org/kali/dists/kali-rolling/main/binary-arm64/Packages.gz"

    val defaultCorePackages = setOf("bash", "coreutils", "apt", "dpkg")

    val curatedArm64Packages: List<KaliPackage> = listOf(
        KaliPackage(
            name = "xfce4",
            version = "4.20",
            arch = "arm64",
            downloadSizeMb = 92,
            installedSizeMb = 285,
            categoryEn = "Desktop",
            categoryAr = "سطح المكتب",
            descriptionEn = "Official XFCE4 Desktop Environment with xfwm4, panel, and Thunar.",
            descriptionAr = "بيئة سطح المكتب XFCE4 الرسمية مع مدير النوافذ والشريط العلوي.",
            dependencies = listOf("xfwm4", "xfce4-panel", "thunar", "dbus-x11")
        ),
        KaliPackage(
            name = "tightvncserver",
            version = "1.3.10",
            arch = "arm64",
            downloadSizeMb = 6,
            installedSizeMb = 18,
            categoryEn = "Display",
            categoryAr = "العرض الرسومي",
            descriptionEn = "Lightweight VNC RFB server for headless XFCE desktop streaming.",
            descriptionAr = "خادم VNC خفيف لبث واجهة XFCE الرسومية داخل التطبيق.",
            dependencies = listOf("x11-common", "perl")
        ),
        KaliPackage(
            name = "firefox-esr",
            version = "128.8.0esr",
            arch = "arm64",
            downloadSizeMb = 74,
            installedSizeMb = 245,
            categoryEn = "Internet",
            categoryAr = "الإنترنت",
            descriptionEn = "Mozilla Firefox ESR browser compiled for Linux ARM64.",
            descriptionAr = "متصفح فايرفوكس ESR الرسمي المتوافق مع معمارية ARM64.",
            dependencies = listOf("libgtk-3-0", "libdbus-glib-1-2")
        ),
        KaliPackage(
            name = "python3",
            version = "3.13.2",
            arch = "arm64",
            downloadSizeMb = 28,
            installedSizeMb = 96,
            categoryEn = "Development",
            categoryAr = "التطوير",
            descriptionEn = "Python 3 interpreter, pip, and standard library for automation & security scripts.",
            descriptionAr = "مفسّر لغة بايثون 3 وأدوات البرمجة والسكربتات.",
            dependencies = listOf("libpython3-stdlib", "python3-pip")
        ),
        KaliPackage(
            name = "git",
            version = "2.47.2",
            arch = "arm64",
            downloadSizeMb = 14,
            installedSizeMb = 48,
            categoryEn = "Development",
            categoryAr = "التطوير",
            descriptionEn = "Fast distributed version control system.",
            descriptionAr = "نظام التحكم بالإصدارات Git لإدارة المستودعات البرمجية.",
            dependencies = listOf("libcurl4", "perl")
        ),
        KaliPackage(
            name = "nodejs",
            version = "20.18.3",
            arch = "arm64",
            downloadSizeMb = 34,
            installedSizeMb = 118,
            categoryEn = "Development",
            categoryAr = "التطوير",
            descriptionEn = "Node.js JavaScript runtime & npm package manager for ARM64.",
            descriptionAr = "بيئة تشغيل Node.js ومدير الحزم npm لمعمارية ARM64.",
            dependencies = listOf("libc-ares2", "libuv1")
        ),
        KaliPackage(
            name = "vlc",
            version = "3.0.21",
            arch = "arm64",
            downloadSizeMb = 46,
            installedSizeMb = 152,
            categoryEn = "Multimedia",
            categoryAr = "الوسائط",
            descriptionEn = "VLC media player with hardware-friendly ARM64 codecs.",
            descriptionAr = "مشغل الوسائط المتعددة VLC الداعم لمعظم الصيغ.",
            dependencies = listOf("ffmpeg", "libqt5widgets5")
        ),
        KaliPackage(
            name = "libreoffice",
            version = "24.8.4",
            arch = "arm64",
            downloadSizeMb = 185,
            installedSizeMb = 620,
            categoryEn = "Office",
            categoryAr = "المكتب",
            descriptionEn = "Full office suite (Writer, Calc, Impress) compatible with ARM64 Linux.",
            descriptionAr = "حزمة المكتب الكاملة LibreOffice المتوافقة مع معمارية ARM64.",
            dependencies = listOf("libreoffice-writer", "libreoffice-calc"),
            compatibilityNote = "Requires >= 700 MB free space in Kali rootfs."
        ),
        KaliPackage(
            name = "openssh-client",
            version = "9.9p1",
            arch = "arm64",
            downloadSizeMb = 4,
            installedSizeMb = 12,
            categoryEn = "Networking",
            categoryAr = "الشبكات",
            descriptionEn = "OpenSSH client suite including ssh, scp, and sftp.",
            descriptionAr = "أدوات الاتصال الآمن SSH وSFTP وSCP.",
            dependencies = listOf("libssl3", "zlib1g")
        ),
        KaliPackage(
            name = "nmap",
            version = "7.95",
            arch = "arm64",
            downloadSizeMb = 8,
            installedSizeMb = 29,
            categoryEn = "Security",
            categoryAr = "الأمن السيبراني",
            descriptionEn = "Network discovery and security auditing utility (unprivileged TCP connect mode in PRoot).",
            descriptionAr = "أداة فحص الشبكات والمنافذ (تعمل بوضع TCP في بيئة PRoot دون Root).",
            dependencies = listOf("libpcap0.8", "lua5.4")
        ),
        KaliPackage(
            name = "htop",
            version = "3.3.0",
            arch = "arm64",
            downloadSizeMb = 1,
            installedSizeMb = 3,
            categoryEn = "System",
            categoryAr = "النظام",
            descriptionEn = "Interactive process viewer and system resource monitor.",
            descriptionAr = "عارض العمليات التفاعلي ومراقب المعالج والذاكرة.",
            dependencies = listOf("libncursesw6")
        ),
        KaliPackage(
            name = "neofetch",
            version = "7.1.0",
            arch = "all",
            downloadSizeMb = 1,
            installedSizeMb = 2,
            categoryEn = "System",
            categoryAr = "النظام",
            descriptionEn = "Command-line system information script with Kali ASCII logo.",
            descriptionAr = "أداة عرض مواصفات النظام في الطرفية مع شعار كالي.",
            dependencies = listOf("bash")
        ),
        KaliPackage(
            name = "curl",
            version = "8.11.1",
            arch = "arm64",
            downloadSizeMb = 2,
            installedSizeMb = 5,
            categoryEn = "Networking",
            categoryAr = "الشبكات",
            descriptionEn = "Command line tool for transferring data with URLs.",
            descriptionAr = "أداة سطر الأوامر لنقل البيانات عبر HTTP/HTTPS/SFTP.",
            dependencies = listOf("libcurl4", "ca-certificates")
        ),
        KaliPackage(
            name = "vim",
            version = "9.1",
            arch = "arm64",
            downloadSizeMb = 5,
            installedSizeMb = 16,
            categoryEn = "Development",
            categoryAr = "التطوير",
            descriptionEn = "Vi IMproved programmer's text editor.",
            descriptionAr = "محرر النصوص البرمجي المتقدم Vim.",
            dependencies = listOf("vim-common")
        )
    )

    val compatibleLinuxGames: List<LinuxGameEntry> = listOf(
        LinuxGameEntry(
            packageName = "supertux",
            title = "SuperTux",
            genreEn = "2D Platformer",
            genreAr = "منصات ثنائية الأبعاد",
            descriptionEn = "Classic open-source jump-and-run game built natively for Linux ARM64.",
            descriptionAr = "لعبة منصات مفتوحة المصدر تعمل بشكل أصلي على معمارية ARM64.",
            arm64Native = true,
            compatibilityLayer = "Native ARM64 SDL2 / OpenGL ES",
            sizeMb = 145
        ),
        LinuxGameEntry(
            packageName = "wesnoth",
            title = "Battle for Wesnoth",
            genreEn = "Turn-Based Strategy",
            genreAr = "استراتيجية تبادل أدوار",
            descriptionEn = "Rich tactical fantasy strategy campaign with native ARM64 builds.",
            descriptionAr = "لعبة استراتيجية تكتيكية تدعم معمارية ARM64 بالكامل.",
            arm64Native = true,
            compatibilityLayer = "Native ARM64 SDL2",
            sizeMb = 430
        ),
        LinuxGameEntry(
            packageName = "freeciv",
            title = "Freeciv",
            genreEn = "Empire Strategy",
            genreAr = "استراتيجية وبناء حضارات",
            descriptionEn = "Open-source civilization strategy game supporting keyboard, mouse & touch.",
            descriptionAr = "لعبة بناء الحضارات الداعمة للوحة المفاتيح والماوس واللمس.",
            arm64Native = true,
            compatibilityLayer = "Native ARM64 GTK3 / SDL2",
            sizeMb = 95
        ),
        LinuxGameEntry(
            packageName = "gnuchess",
            title = "GNU Chess + XBoard",
            genreEn = "Board / Chess",
            genreAr = "شطرنج وذكاء",
            descriptionEn = "Lightweight chess engine and XFCE board interface.",
            descriptionAr = "محرك شطرنج خفيف وسريع متوافق مع بيئة XFCE.",
            arm64Native = true,
            compatibilityLayer = "Native ARM64",
            sizeMb = 12
        ),
        LinuxGameEntry(
            packageName = "bastet",
            title = "Bastet Terminal Tetris",
            genreEn = "Terminal Puzzle",
            genreAr = "ألغاز داخل الطرفية",
            descriptionEn = "Fast ncurses block puzzle playable directly in Kali Terminal.",
            descriptionAr = "لعبة ألغاز سريعة تعمل مباشرة داخل طرفية كالي.",
            arm64Native = true,
            compatibilityLayer = "Native ARM64 ncurses",
            sizeMb = 2
        ),
        LinuxGameEntry(
            packageName = "wine-box64-x86",
            title = "Windows / x86_64 DRM Games",
            genreEn = "Unsupported Notice",
            genreAr = "تنبيه عدم التوافق",
            descriptionEn = "Heavy DirectX 12 / kernel anti-cheat x86_64 PC games are NOT supported inside PRoot ARM64 without root/Vulkan driver layers.",
            descriptionAr = "ألعاب الكمبيوتر x86_64 الثقيلة أو المعتمدة على DirectX 12 أو مكافحة الغش على مستوى النواة غير مدعومة داخل PRoot ARM64.",
            arm64Native = false,
            compatibilityLayer = "Incompatible (x86_64 Kernel/DX12)",
            sizeMb = 0
        )
    )
}
