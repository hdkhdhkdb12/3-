package com.sosokeyboard.app

import android.content.Context

object KeyboardPreferences {
    private const val FILE = "soso_keyboard_preferences"
    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    fun height(context: Context): Int = prefs(context).getInt("height", 300)
    fun setHeight(context: Context, value: Int) = prefs(context).edit().putInt("height", value.coerceIn(240, 380)).apply()
    fun keySize(context: Context): Int = prefs(context).getInt("key_size", 18)
    fun setKeySize(context: Context, value: Int) = prefs(context).edit().putInt("key_size", value.coerceIn(14, 24)).apply()
    fun sound(context: Context): Boolean = prefs(context).getBoolean("sound", false)
    fun setSound(context: Context, value: Boolean) = prefs(context).edit().putBoolean("sound", value).apply()
    fun vibration(context: Context): Boolean = prefs(context).getBoolean("vibration", false)
    fun setVibration(context: Context, value: Boolean) = prefs(context).edit().putBoolean("vibration", value).apply()
    fun language(context: Context): String = prefs(context).getString("language", "ar") ?: "ar"
    fun setLanguage(context: Context, value: String) = prefs(context).edit().putString("language", value).apply()
    fun shortcuts(context: Context): Map<String, String> = prefs(context).getStringSet("shortcuts", defaultShortcuts().map { "${it.key}\t${it.value}" }.toSet())!!.mapNotNull {
        val p = it.split('\t', limit = 2); if (p.size == 2) p[0] to p[1] else null
    }.toMap()
    fun saveShortcut(context: Context, key: String, value: String) {
        val map = shortcuts(context).toMutableMap(); map[key] = value
        prefs(context).edit().putStringSet("shortcuts", map.map { "${it.key}\t${it.value}" }.toSet()).apply()
    }
    fun deleteShortcut(context: Context, key: String) {
        val map = shortcuts(context).toMutableMap()
        map.remove(key)
        prefs(context).edit().putStringSet("shortcuts", map.map { "${it.key}\t${it.value}" }.toSet()).apply()
    }
    fun clipboardItems(context: Context): List<String> = prefs(context).getStringSet("clipboard_items", emptySet())
        ?.toList()?.sortedByDescending { it.substringBefore('\u001f').toLongOrNull() ?: 0L }
        ?.map { it.substringAfter('\u001f', "") }?.filter { it.isNotBlank() }.orEmpty()
    fun saveClipboardItem(context: Context, value: String) {
        if (value.isBlank()) return
        val old = prefs(context).getStringSet("clipboard_items", emptySet()).orEmpty()
        val now = System.currentTimeMillis()
        val entry = "$now\u001f$value"
        val updated = (listOf(entry) + old.filterNot { it.substringAfter('\u001f', "") == value })
            .take(30).toSet()
        prefs(context).edit().putStringSet("clipboard_items", updated).apply()
    }
    fun deleteClipboardItem(context: Context, value: String) {
        val updated = prefs(context).getStringSet("clipboard_items", emptySet()).orEmpty()
            .filterNot { it.substringAfter('\u001f', "") == value }.toSet()
        prefs(context).edit().putStringSet("clipboard_items", updated).apply()
    }
    fun clearClipboard(context: Context) = prefs(context).edit().remove("clipboard_items").apply()

    private fun defaultShortcuts() = linkedMapOf(
        "سلام" to "السلام عليكم ورحمة الله وبركاته", "شكرا" to "شكراً جزيلاً لك",
        "صباح" to "صباح الخير والسعادة", "مساء" to "مساء الخير",
        "احبك" to "أحبك من كل قلبي", "دعاء" to "اللهم ارزقنا راحة البال",
        "مبروك" to "ألف مبارك، ومنها للأعلى", "بالتوفيق" to "أتمنى لك كل التوفيق والنجاح",
        "ان شاء الله" to "إن شاء الله", "صلى" to "اللهم صل وسلم على نبينا محمد"
    )
}
