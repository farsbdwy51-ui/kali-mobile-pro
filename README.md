# Kali Mobile Pro — Android ARM64 XFCE Workstation

تطبيق **Kali Mobile Pro** لنظام Android 13+ ARM64 بواجهة **Kali Linux XFCE** الكاملة، مع إدارة مساحة عمل PRoot، الطرفية التفاعلية، المتصفح، مدير الملفات، محرر النصوص، متجر الحزم الرسمي، مراقب النظام الحقيقي، مركز الألعاب، ومساعد AI ثنائي اللغة (العربية والإنجليزية).

---

## 1. دليل التشغيل السريع (بالعربية)

1. **التشغيل الأول:** عند فتح التطبيق تظهر شاشة سطح مكتب **Kali XFCE** بملء الشاشة مع خلفية **Kali Dragon**، شريط المهام العلوي (Taskbar)، وقائمة التطبيقات (**Applications / قائمة كالي**).
2. **استخدام النوافذ المتعددة:**
   - افتح أي تطبيق من سطح المكتب أو من قائمة Start.
   - يمكنك **تصغير (`_`)، تكبير (`□`)، إغلاق (`×`)، وسحب النوافذ** باللمس أو الماوس، والتنقل بين **مساحات العمل (Workspaces 1–4)**.
   - يدعم التطبيق اختصارات لوحة المفاتيح الفعلية: `Ctrl+Alt+T` لفتح الطرفية، و`Alt+F4` لإغلاق النافذة النشطة.
3. **إعداد بيئة Kali ARM64 الرسمية (PRoot):**
   - افتح **VNC / Display** ثم اختر أحد إصدارات Rootfs الرسمية (`Nano` أو `Minimal` أو `Full + XFCE`) من خوادم `kali.download` الرسمية.
   - يتحقق التطبيق تلقائيًا من بصمة `SHA256SUMS` قبل فك ضغط الأرشيف `.tar.xz` في مساحة التطبيق المعزولة (`filesDir/kali-arm64/rootfs/`).
   - **ملاحظة أمنية:** يعمل PRoot في مساحة المستخدم (Unprivileged Userspace) ولا يدّعي منح صلاحيات Root حقيقية لنظام Android.
4. **إيقاف الجلسة واستعادتها:**
   - من زر الطاقة في شريط المهام أو من نافذة `VNC / Display` يمكنك إيقاف جلسة XFCE مؤقتًا أو إعادة تشغيلها مع بقاء جميع ملفاتك في `/home/kali` والنوافذ المفتوحة محفوظة تلقائيًا.

---

## 2. تعليمات تحديث النظام والحزم

1. افتح **Software Center** (متجر البرامج) واضغط **apt update** للتحقق من توفر فهرس `kali-rolling/main/binary-arm64` الرسمي (`https://http.kali.org/kali`).
2. ابحث عن الحزم المتوافقة مع معمارية **ARM64** (مثل `python3`, `git`, `nodejs`, `vlc`, `libreoffice`, `openssh-client`, `nmap`, `xfce4`, `tightvncserver`) وتحقق من المساحة المتاحة قبل التثبيت.
3. من الطرفية (**Terminal**) يمكنك أيضًا تنفيذ:
   - `apt update`
   - `apt search <name>`
   - `apt install <package>`
   - `apt remove <package>` (يتطلب تأكيدًا أمنيًا قبل الإزالة)

---

## 3. تعليمات النسخ الاحتياطي والاستعادة

1. افتح **Kali Settings** (إعدادات كالي).
2. اضغط **تصدير نسخة احتياطية (Export Backup)** لاختيار مكان حفظ ملف `.zip` عبر **Android Storage Access Framework (SAF)** دون طلب أذونات تخزين شاملة.
3. لاستعادة بياناتك وإعداداتك في `/home/kali`، اضغط **استعادة نسخة (Restore Backup)** واختر ملف `.zip` ثم وافق في نافذة التأكيد الأمنية.

---

## 4. تعليمات البناء والتطوير (Android SDK / Gradle / ARM64)

- **المتطلبات:** JDK 17/21، Android SDK (`compileSdk = 36`, `minSdk = 24`, `targetSdk = 36`)، Gradle Wrapper (`./gradlew`).
- **بناء ملف APK (Debug):**
  ```bash
  ./gradlew assembleDebug
  ```
  المخرج: `app/build/outputs/apk/debug/app-debug.apk`
- **تشغيل الاختبارات المحلية (Unit + Robolectric):**
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```
- **البناء على هاتف ARM64 (Termux / On-Device):** تأكد من تثبيت `openjdk-17` وتوجيه `ANDROID_HOME` إلى Android SDK ARM64 (أو أداة `aapt2` المتوافقة مع `aarch64`) ثم نفذ `./gradlew assembleDebug`.
