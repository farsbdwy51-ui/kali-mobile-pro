package com.example.core

import com.example.kali.AppLanguage

object L10n {
    fun pick(lang: AppLanguage, ar: String, en: String): String =
        if (lang == AppLanguage.AR) ar else en

    fun startMenuLabel(lang: AppLanguage) = pick(lang, "قائمة كالي", "Applications")
    fun xfceRunning(lang: AppLanguage) = pick(lang, "جلسة XFCE نشطة", "XFCE Active")
    fun xfceStopped(lang: AppLanguage) = pick(lang, "الجلسة متوقفة", "Session Stopped")
    fun prootNotice(lang: AppLanguage) = pick(
        lang,
        "بيئة PRoot في مساحة المستخدم (بدون صلاحيات Root حقيقية للنظام)",
        "PRoot Userspace Isolation (Non-Root Host)"
    )
    fun confirmActionTitle(lang: AppLanguage) = pick(lang, "تأكيد إجراء إداري", "Confirm Administrative Action")
    fun cancel(lang: AppLanguage) = pick(lang, "إلغاء", "Cancel")
    fun confirm(lang: AppLanguage) = pick(lang, "تأكيد التنفيذ", "Confirm")
    fun searchPlaceholder(lang: AppLanguage) = pick(lang, "ابحث في التطبيقات والحزم...", "Search apps & packages...")
}
