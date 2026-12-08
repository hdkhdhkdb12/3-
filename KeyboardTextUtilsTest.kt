package com.sosokeyboard.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class KeyboardTextUtilsTest {
    @Test fun expandsArabicShortcutAtWordBoundary() {
        assertEquals("السلام عليكم", KeyboardTextUtils.shortcutReplacement("مرحبا سلام", mapOf("سلام" to "السلام عليكم")))
    }

    @Test fun expandsEnglishShortcutAtWordBoundary() {
        assertEquals("be right back", KeyboardTextUtils.shortcutReplacement("I will brb", mapOf("brb" to "be right back")))
    }

    @Test fun doesNotExpandUnknownOrPartialWord() {
        assertNull(KeyboardTextUtils.shortcutReplacement("سلامة", mapOf("سلام" to "السلام عليكم")))
    }

    @Test fun emptyCursorHasNoCharacterToDelete() {
        assertEquals(0, KeyboardTextUtils.previousCharacterUtf16Length(""))
    }

    @Test fun deletesOneAsciiCharacter() {
        assertEquals(1, KeyboardTextUtils.previousCharacterUtf16Length("abc"))
    }

    @Test fun deletesSurrogatePairAsTwoUtf16Units() {
        assertEquals(2, KeyboardTextUtils.previousCharacterUtf16Length("A😀"))
    }
}
