package com.sosokeyboard.app

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.*
import android.graphics.Color
import android.graphics.Typeface
import android.view.View

class MainActivity : Activity() {
    private val pink = Color.rgb(190, 65, 139)
    private val purple = Color.rgb(105, 57, 133)
    private lateinit var root: LinearLayout
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); render() }

    private fun render() {
        root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(22, 24, 22, 24); setBackgroundColor(Color.rgb(255, 242, 249)) }
        val scroll = ScrollView(this); scroll.addView(root)
        setContentView(scroll)
        root.addView(TextView(this).apply { text = "💎 SOSO KEYBOARD\nسوسو الجولانية"; textSize = 27f; gravity = Gravity.CENTER; setTextColor(purple); typeface = Typeface.DEFAULT_BOLD; setPadding(8, 24, 8, 24) })
        root.addView(TextView(this).apply { text = "لوحة مفاتيح عربية وإنجليزية بهويتك الخاصة"; textSize = 16f; gravity = Gravity.CENTER; setTextColor(pink); setPadding(8, 4, 8, 20) })
        button("① تفعيل لوحة المفاتيح") { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        button("② اختيار سوسو الجولانية للكتابة") {
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showInputMethodPicker()
        }
        button("معاينة واختبار الكتابة") {
            val edit = EditText(this).apply { hint = "اكتبي هنا لتجربة لوحة المفاتيح..."; minLines = 3; textSize = 18f }
            android.app.AlertDialog.Builder(this).setTitle("اختبار SOSO KEYBOARD").setView(edit).setPositiveButton("إغلاق", null).show()
        }
        section("اللغة")
        root.addView(TextView(this).apply { text = "اللغة الحالية: ${if (KeyboardPreferences.language(this@MainActivity) == "ar") "العربية" else "English"}"; setTextColor(purple); setPadding(6, 4, 6, 4) })
        button("تبديل لغة البداية") {
            val next = if (KeyboardPreferences.language(this@MainActivity) == "ar") "en" else "ar"
            KeyboardPreferences.setLanguage(this@MainActivity, next)
            Toast.makeText(this@MainActivity, "تم حفظ لغة البداية", Toast.LENGTH_SHORT).show()
            render()
        }
        section("إعدادات التصميم")
        addSeek("ارتفاع لوحة المفاتيح (يُطبّق عند فتحها مجدداً)", 240, 380, KeyboardPreferences.height(this)) { KeyboardPreferences.setHeight(this, it) }
        addSeek("حجم الحروف", 14, 24, KeyboardPreferences.keySize(this)) { KeyboardPreferences.setKeySize(this, it) }
        addSwitch("صوت ضغط الأزرار", KeyboardPreferences.sound(this)) { KeyboardPreferences.setSound(this, it) }
        addSwitch("اهتزاز ضغط الأزرار", KeyboardPreferences.vibration(this)) { KeyboardPreferences.setVibration(this, it) }
        section("اختصارات الكتابة")
        renderShortcuts()
        button("إضافة اختصار") { showShortcutDialog() }
        section("الخصوصية")
        root.addView(TextView(this).apply { text = "تعمل لوحة المفاتيح محلياً. لا تطلب إذن الإنترنت ولا ترسل النصوص المكتوبة إلى خوادم خارجية. حفظ سجل الحافظة اختياري ويدوي، وقد يقيّد Android الوصول إلى حافظة النظام بحسب إصدار النظام والتطبيق المستهدف."; textSize = 14f; setTextColor(Color.DKGRAY); setPadding(8, 8, 8, 18) })
        root.addView(TextView(this).apply { text = "الإصدار 1.0.0 • SOSO KEYBOARD\nYOUR STYLE, YOUR WORDS, YOUR IDENTITY"; gravity = Gravity.CENTER; setTextColor(purple); setPadding(8, 20, 8, 8) })
    }
    private fun renderShortcuts() {
        KeyboardPreferences.shortcuts(this).forEach { (key, value) ->
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
            row.addView(TextView(this).apply { text = "$key  ←  $value"; textSize = 13f; setTextColor(purple); setPadding(8, 5, 8, 5) }, LinearLayout.LayoutParams(0, -2, 1f))
            row.addView(Button(this).apply { text = "تعديل"; isAllCaps = false; setOnClickListener { showShortcutDialog(key, value) } })
            row.addView(Button(this).apply { text = "حذف"; isAllCaps = false; setOnClickListener {
                android.app.AlertDialog.Builder(this@MainActivity).setMessage("حذف الاختصار «$key»؟")
                    .setPositiveButton("حذف") { _, _ -> KeyboardPreferences.deleteShortcut(this@MainActivity, key); render() }
                    .setNegativeButton("إلغاء", null).show()
            } })
            root.addView(row)
        }
    }
    private fun showShortcutDialog(existingKey: String = "", existingValue: String = "") {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(12, 4, 12, 4) }
        val key = EditText(this).apply { hint = "الاختصار"; setText(existingKey) }
        val value = EditText(this).apply { hint = "النص الكامل"; setText(existingValue); minLines = 2 }
        box.addView(key); box.addView(value)
        android.app.AlertDialog.Builder(this).setTitle(if (existingKey.isBlank()) "اختصار جديد" else "تعديل الاختصار")
            .setView(box).setPositiveButton("حفظ") { _, _ ->
                val newKey = key.text.toString().trim(); val newValue = value.text.toString().trim()
                if (newKey.isNotBlank() && newValue.isNotBlank()) {
                    if (existingKey.isNotBlank() && existingKey != newKey) KeyboardPreferences.deleteShortcut(this, existingKey)
                    KeyboardPreferences.saveShortcut(this, newKey, newValue); render()
                } else Toast.makeText(this, "أدخلي الاختصار والنص الكامل", Toast.LENGTH_SHORT).show()
            }.setNegativeButton("إلغاء", null).show()
    }
    private fun section(title: String) { root.addView(TextView(this).apply { text = title; textSize = 19f; typeface = Typeface.DEFAULT_BOLD; setTextColor(purple); setPadding(4, 20, 4, 8) }) }
    private fun button(label: String, action: () -> Unit) { root.addView(Button(this).apply { text = label; isAllCaps = false; setTextColor(Color.WHITE); backgroundTintList = android.content.res.ColorStateList.valueOf(pink); setOnClickListener { action() } }, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = 9 }) }
    private fun addSeek(label: String, min: Int, max: Int, current: Int, save: (Int) -> Unit) {
        val valueLabel = TextView(this).apply { text = "$label: $current"; setTextColor(purple) }
        root.addView(valueLabel)
        val seek = SeekBar(this).apply { this.max = max - min; progress = current - min; setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, p: Int, user: Boolean) { save(p + min); valueLabel.text = "$label: ${p + min}" }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        }) }; root.addView(seek)
    }
    private fun addSwitch(label: String, checked: Boolean, save: (Boolean) -> Unit) { root.addView(Switch(this).apply { text = label; isChecked = checked; setTextColor(purple); setOnCheckedChangeListener { _, value -> save(value) } }) }
}
