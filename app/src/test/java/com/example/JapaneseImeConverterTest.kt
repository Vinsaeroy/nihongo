package com.example

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.example.util.JapaneseImeConverter
import com.example.util.JapaneseInputMode
import org.junit.Assert.assertEquals
import org.junit.Test

class JapaneseImeConverterTest {

    @Test
    fun convertsCommonWordsToHiragana() {
        assertEquals("ありがとう", JapaneseImeConverter.finalizeInput("arigatou", JapaneseInputMode.HIRAGANA))
        assertEquals("たべます", JapaneseImeConverter.finalizeInput("tabemasu", JapaneseInputMode.HIRAGANA))
        assertEquals("がっこう", JapaneseImeConverter.finalizeInput("gakkou", JapaneseInputMode.HIRAGANA))
        assertEquals("しんかんせん", JapaneseImeConverter.finalizeInput("shinkansen", JapaneseInputMode.HIRAGANA))
        assertEquals("にほん", JapaneseImeConverter.finalizeInput("nihon", JapaneseInputMode.HIRAGANA))
        assertEquals("まっちゃ", JapaneseImeConverter.finalizeInput("matcha", JapaneseInputMode.HIRAGANA))
        assertEquals("べんきょう", JapaneseImeConverter.finalizeInput("benkyou", JapaneseInputMode.HIRAGANA))
        assertEquals("せんぱい", JapaneseImeConverter.finalizeInput("senpai", JapaneseInputMode.HIRAGANA))
    }

    @Test
    fun convertsCommonWordsToKatakana() {
        assertEquals("コーヒー", JapaneseImeConverter.finalizeInput("ko-hi-", JapaneseInputMode.KATAKANA))
        assertEquals("テレビ", JapaneseImeConverter.finalizeInput("terebi", JapaneseInputMode.KATAKANA))
        assertEquals("パソコン", JapaneseImeConverter.finalizeInput("pasokon", JapaneseInputMode.KATAKANA))
        assertEquals("チェック", JapaneseImeConverter.finalizeInput("chekku", JapaneseInputMode.KATAKANA))
    }

    @Test
    fun preservesTrailingNWhileTypingAndFlushesOnFinalize() {
        val typing = JapaneseImeConverter.convertTextFieldValue(
            TextFieldValue("niho", TextRange(4)),
            JapaneseInputMode.HIRAGANA
        )
        assertEquals("にほ", typing.text)

        val withPendingN = JapaneseImeConverter.convertTextFieldValue(
            TextFieldValue("にほn", TextRange(3)),
            JapaneseInputMode.HIRAGANA
        )
        assertEquals("にほn", withPendingN.text)
        assertEquals(TextRange(3), withPendingN.selection)

        val typedA = JapaneseImeConverter.convertTextFieldValue(
            TextFieldValue("にほna", TextRange(4)),
            JapaneseInputMode.HIRAGANA
        )
        assertEquals("にほな", typedA.text)
        assertEquals(TextRange(3), typedA.selection)

        val finalized = JapaneseImeConverter.finalizeInput("にほn", JapaneseInputMode.HIRAGANA)
        assertEquals("にほん", finalized)
    }

    @Test
    fun katakanaModeDoesNotOverwriteExistingKanjiOrHiragana() {
        val mixed = JapaneseImeConverter.convertTextFieldValue(
            TextFieldValue("私はko-hi-", TextRange(8)),
            JapaneseInputMode.KATAKANA
        )
        assertEquals("私はコーヒー", mixed.text)
    }

    @Test
    fun directModeLeavesTextUntouched() {
        val direct = JapaneseImeConverter.convertTextFieldValue(
            TextFieldValue("arigatou", TextRange(8)),
            JapaneseInputMode.DIRECT
        )
        assertEquals("arigatou", direct.text)
    }
}
