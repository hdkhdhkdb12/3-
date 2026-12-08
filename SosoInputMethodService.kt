package com.sosokeyboard.app

import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Vibrator
import android.os.Build
import android.os.VibrationEffect
import android.media.AudioManager
import android.text.InputType

class SosoInputMethodService : InputMethodService() {
    private var keyboard: SosoKeyboardView? = null
    override fun onCreateInputView(): View {
        keyboard = SosoKeyboardView(this, this)
        return keyboard!!
    }
    fun commit(value: String) {
        val ic = currentInputConnection
        if (value == " " && ic != null && !isPasswordField()) {
            val before = ic.getTextBeforeCursor(80, 0)?.toString().orEmpty()
            val token = before.substringAfterLast(' ').substringAfterLast('\n')
            val replacement = KeyboardTextUtils.shortcutReplacement(before, KeyboardPreferences.shortcuts(this))
            if (!replacement.isNullOrBlank()) {
                ic.deleteSurroundingText(token.length, 0)
                ic.commitText(replacement + " ", 1)
                feedback()
                return
            }
        }
        ic?.commitText(value, 1)
        feedback()
    }
    fun deleteOne() {
        val ic = currentInputConnection ?: return
        if (isPasswordField()) {
            ic.deleteSurroundingText(1, 0)
            feedback()
            return
        }
        val before = ic.getTextBeforeCursor(32, 0)?.toString().orEmpty()
        if (before.isEmpty()) return
        // Delete a complete user-perceived character where possible (including surrogate pairs
        // and combining marks), rather than blindly removing one UTF-16 code unit.
        ic.deleteSurroundingText(KeyboardTextUtils.previousCharacterUtf16Length(before), 0)
        feedback()
    }
    fun enter() {
        val ic = currentInputConnection ?: return
        val info = currentInputEditorInfo
        val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) ic.performEditorAction(action)
        else ic.commitText("\n", 1)
    }
    fun pasteClipboard() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        try {
            if (cm.hasPrimaryClip()) {
                val item = cm.primaryClip?.getItemAt(0)
                item?.coerceToText(this)?.toString()?.let { commit(it) }
            }
        } catch (_: SecurityException) {
            // Android may restrict clipboard reads depending on OS version and focus state.
        }
    }
    fun openAppSettings() {
        val intent = Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(intent)
    }
    fun copyToClipboard(text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("SOSO KEYBOARD", text))
    }
    fun getClipboardText(): String {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        return try {
            if (cm.hasPrimaryClip()) cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString().orEmpty() else ""
        } catch (_: SecurityException) {
            ""
        }
    }
    private fun isPasswordField(): Boolean {
        val inputType = currentInputEditorInfo?.inputType ?: return false
        val inputClass = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return (inputClass == InputType.TYPE_CLASS_TEXT && variation in setOf(
            InputType.TYPE_TEXT_VARIATION_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
        )) || (inputClass == InputType.TYPE_CLASS_NUMBER && variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
    }
    private fun feedback() {
        if (KeyboardPreferences.sound(this)) (getSystemService(Context.AUDIO_SERVICE) as AudioManager).playSoundEffect(AudioManager.FX_KEYPRESS_STANDARD)
        if (KeyboardPreferences.vibration(this)) {
            val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE)) else v.vibrate(18)
        }
    }
    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) { super.onStartInputView(info, restarting); keyboard?.refresh() }
}
