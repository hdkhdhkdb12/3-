package com.sosokeyboard.app

import java.text.BreakIterator
import java.util.Locale

/** Pure text helpers kept independent of Android so they can be unit-tested on the JVM. */
object KeyboardTextUtils {
    fun shortcutReplacement(textBeforeCursor: String, shortcuts: Map<String, String>): String? {
        val token = textBeforeCursor.substringAfterLast(' ').substringAfterLast('\n')
        return shortcuts[token]?.takeIf { it.isNotBlank() }
    }

    fun previousCharacterUtf16Length(textBeforeCursor: String): Int {
        if (textBeforeCursor.isEmpty()) return 0
        val iterator = BreakIterator.getCharacterInstance(Locale.ROOT)
        iterator.setText(textBeforeCursor)
        val start = iterator.preceding(textBeforeCursor.length)
        return if (start == BreakIterator.DONE) 1 else (textBeforeCursor.length - start).coerceAtLeast(1)
    }
}
