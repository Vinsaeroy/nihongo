package com.example.util

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

enum class JapaneseInputMode(val label: String, val badge: String) {
    HIRAGANA("Hiragana", "あ"),
    KATAKANA("Katakana", "ア"),
    DIRECT("Biasa", "ABC")
}

/**
 * Konverter Romaji -> Hiragana / Katakana secara real-time (gaya IME Jepang)
 * agar pengguna bisa langsung mengetik huruf Jepang memakai keyboard Latin biasa.
 */
object JapaneseImeConverter {

    private val ROMAJI_TO_HIRAGANA: Map<String, String> = mapOf(
        // 3-char & yoon / extended combos
        "kya" to "きゃ", "kyu" to "きゅ", "kyo" to "きょ",
        "gya" to "ぎゃ", "gyu" to "ぎゅ", "gyo" to "ぎょ",
        "sha" to "しゃ", "shi" to "し", "shu" to "しゅ", "she" to "しぇ", "sho" to "しょ",
        "sya" to "しゃ", "syu" to "しゅ", "syo" to "しょ",
        "ja" to "じゃ", "ji" to "じ", "ju" to "じゅ", "je" to "じぇ", "jo" to "じょ",
        "jya" to "じゃ", "jyu" to "じゅ", "jyo" to "じょ",
        "zya" to "じゃ", "zyu" to "じゅ", "zyo" to "じょ",
        "cha" to "ちゃ", "chi" to "ち", "chu" to "ちゅ", "che" to "ちぇ", "cho" to "ちょ",
        "tya" to "ちゃ", "tyu" to "ちゅ", "tyo" to "ちょ",
        "cya" to "ちゃ", "cyu" to "ちゅ", "cyo" to "ちょ",
        "tsu" to "つ", "tsa" to "つぁ", "tsi" to "つぃ", "tse" to "つぇ", "tso" to "つぉ",
        "nya" to "にゃ", "nyu" to "にゅ", "nyo" to "にょ",
        "hya" to "ひゃ", "hyu" to "ひゅ", "hyo" to "ひょ",
        "bya" to "びゃ", "byu" to "びゅ", "byo" to "びょ",
        "pya" to "ぴゃ", "pyu" to "ぴゅ", "pyo" to "ぴょ",
        "mya" to "みゃ", "myu" to "みゅ", "myo" to "みょ",
        "rya" to "りゃ", "ryu" to "りゅ", "ryo" to "りょ",
        "dya" to "ぢゃ", "dyu" to "ぢゅ", "dyo" to "ぢょ",
        "tha" to "てゃ", "thi" to "てぃ", "thu" to "てゅ", "the" to "てぇ", "tho" to "てょ",
        "dha" to "でゃ", "dhi" to "でぃ", "dhu" to "でゅ", "dhe" to "でぇ", "dho" to "でょ",
        "xtu" to "っ", "ltu" to "っ", "xtsu" to "っ", "ltsu" to "っ",
        "xya" to "ゃ", "xyu" to "ゅ", "xyo" to "ょ",
        "lya" to "ゃ", "lyu" to "ゅ", "lyo" to "ょ",
        "xa" to "ぁ", "xi" to "ぃ", "xu" to "ぅ", "xe" to "ぇ", "xo" to "ぉ",
        "la" to "ぁ", "li" to "ぃ", "lu" to "ぅ", "le" to "ぇ", "lo" to "ぉ",

        // 2-char standard gojuon + dakuten + handakuten + foreign
        "ka" to "か", "ki" to "き", "ku" to "く", "ke" to "け", "ko" to "こ",
        "sa" to "さ", "si" to "し", "su" to "す", "se" to "せ", "so" to "そ",
        "ta" to "た", "ti" to "ち", "tu" to "つ", "te" to "て", "to" to "と",
        "na" to "な", "ni" to "に", "nu" to "ぬ", "ne" to "ね", "no" to "の",
        "ha" to "は", "hi" to "ひ", "fu" to "ふ", "hu" to "ふ", "he" to "へ", "ho" to "ほ",
        "ma" to "ま", "mi" to "み", "mu" to "む", "me" to "め", "mo" to "も",
        "ya" to "や", "yu" to "ゆ", "yo" to "よ",
        "ra" to "ら", "ri" to "り", "ru" to "る", "re" to "れ", "ro" to "ろ",
        "wa" to "わ", "wi" to "うぃ", "we" to "うぇ", "wo" to "を",
        "ga" to "が", "gi" to "ぎ", "gu" to "ぐ", "ge" to "げ", "go" to "ご",
        "za" to "ざ", "zi" to "じ", "zu" to "ず", "ze" to "ぜ", "zo" to "ぞ",
        "da" to "だ", "di" to "ぢ", "du" to "づ", "de" to "で", "do" to "ど",
        "ba" to "ば", "bi" to "び", "bu" to "ぶ", "be" to "べ", "bo" to "ぼ",
        "pa" to "ぱ", "pi" to "ぴ", "pu" to "ぷ", "pe" to "ぺ", "po" to "ぽ",
        "fa" to "ふぁ", "fi" to "ふぃ", "fe" to "ふぇ", "fo" to "ふぉ",
        "va" to "ゔぁ", "vi" to "ゔぃ", "vu" to "ゔ", "ve" to "ゔぇ", "vo" to "ゔぉ",
        "nn" to "ん", "n'" to "ん",

        // 1-char vowels & Japanese punctuation
        "a" to "あ", "i" to "い", "u" to "う", "e" to "え", "o" to "お",
        "-" to "ー"
    )

    private val SOKUON_CONSONANTS = setOf(
        'b', 'c', 'd', 'f', 'g', 'h', 'j', 'k', 'm', 'p', 'r', 's', 't', 'v', 'w', 'z'
    )

    /**
     * Mengonversi huruf Hiragana menjadi Katakana (karakter lain tetap utuh).
     */
    fun hiraganaToKatakana(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '\u3041'..'\u3096') {
                sb.append((ch.code + 0x60).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Mengonversi huruf Katakana menjadi Hiragana (karakter lain tetap utuh).
     */
    fun katakanaToHiragana(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            if (ch in '\u30A1'..'\u30F6') {
                sb.append((ch.code - 0x60).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    /**
     * Mengonversi string Romaji menjadi Hiragana atau Katakana.
     * Jika [flushTrailingN] bernilai false (saat mengetik aktif), huruf 'n' di paling akhir
     * dibiarkan sementara agar pengguna masih bisa melanjutkan ke 'na/ni/nu/ne/no/nya'.
     */
    fun convertRomaji(
        input: String,
        mode: JapaneseInputMode,
        flushTrailingN: Boolean = false
    ): String {
        if (mode == JapaneseInputMode.DIRECT || input.isEmpty()) return input
        return convertSegment(input, mode, flushTrailingN)
    }

    private fun convertRomajiToHiragana(input: String, flushTrailingN: Boolean): String {
        val sb = StringBuilder(input.length)
        val lower = input.lowercase()
        var i = 0
        val len = input.length

        while (i < len) {
            val ch = lower[i]

            // Leave existing non-ASCII (Hiragana, Katakana, Kanji) untouched
            if (ch.code >= 128) {
                sb.append(input[i])
                i++
                continue
            }

            // Handle 4-char sequences (xtsu / ltsu)
            if (i + 4 <= len) {
                val four = lower.substring(i, i + 4)
                ROMAJI_TO_HIRAGANA[four]?.let {
                    sb.append(it)
                    i += 4
                    continue
                }
            }

            // Handle 3-char sequences (sha, chi, tsu, kya, etc.)
            if (i + 3 <= len) {
                val three = lower.substring(i, i + 3)
                ROMAJI_TO_HIRAGANA[three]?.let {
                    sb.append(it)
                    i += 3
                    continue
                }
            }

            // Handle sokuon (double consonant like kk, tt, ss, pp, or tc in match/maccha)
            if (i + 1 < len) {
                val next = lower[i + 1]
                if ((ch in SOKUON_CONSONANTS && ch == next) || (ch == 't' && next == 'c')) {
                    sb.append('っ')
                    i++
                    continue
                }
            }

            // Handle 2-char sequences (ka, shi->3, nn, n', etc.)
            if (i + 2 <= len) {
                val two = lower.substring(i, i + 2)
                ROMAJI_TO_HIRAGANA[two]?.let {
                    sb.append(it)
                    i += 2
                    continue
                }
            }

            // Handle syllabic 'n' before non-vowel/non-y characters
            if (ch == 'n') {
                if (i + 1 < len) {
                    val next = lower[i + 1]
                    val canFormNaRow = next in "aiueoy'"
                    if (!canFormNaRow) {
                        sb.append('ん')
                        i++
                        continue
                    }
                } else if (flushTrailingN) {
                    sb.append('ん')
                    i++
                    continue
                }
            }

            // Handle 1-char vowels and '-'
            val one = lower.substring(i, i + 1)
            val mappedOne = ROMAJI_TO_HIRAGANA[one]
            if (mappedOne != null) {
                sb.append(mappedOne)
                i++
                continue
            }

            // Pending incomplete romaji letter or spaces/symbols — preserve original
            sb.append(input[i])
            i++
        }
        return sb.toString()
    }

    /**
     * Mengonversi [TextFieldValue] secara aman sambil menjaga posisi kursor tepat
     * di akhir suku kata yang baru berubah menjadi Kana.
     */
    fun convertTextFieldValue(
        value: TextFieldValue,
        mode: JapaneseInputMode,
        maxLength: Int = 120
    ): TextFieldValue {
        val rawText = value.text.take(maxLength)
        if (mode == JapaneseInputMode.DIRECT) {
            return if (rawText.length == value.text.length) value
            else value.copy(text = rawText, selection = TextRange(rawText.length))
        }

        val selStart = value.selection.start.coerceIn(0, rawText.length)
        val selEnd = value.selection.end.coerceIn(0, rawText.length)

        // When typing normally (collapsed cursor), convert prefix up to cursor so cursor tracks accurately
        if (selStart == selEnd) {
            val beforeCursor = rawText.substring(0, selStart)
            val afterCursor = rawText.substring(selStart)
            val convertedBefore = convertSegment(beforeCursor, mode, flushTrailingN = false)
            val combined = (convertedBefore + afterCursor).take(maxLength)
            val newCursor = convertedBefore.length.coerceIn(0, combined.length)
            return TextFieldValue(text = combined, selection = TextRange(newCursor))
        }

        val convertedAll = convertSegment(rawText, mode, flushTrailingN = false).take(maxLength)
        return TextFieldValue(
            text = convertedAll,
            selection = TextRange(convertedAll.length)
        )
    }

    private fun convertSegment(segment: String, mode: JapaneseInputMode, flushTrailingN: Boolean): String {
        if (segment.isEmpty()) return segment
        // Split into contiguous ASCII-letter/hyphen/apostrophe runs vs already-Japanese/other runs
        // so Katakana mode NEVER mutates existing Hiragana or Kanji the user already entered!
        val out = StringBuilder(segment.length)
        val asciiRun = StringBuilder()

        fun flushRun(isAtEnd: Boolean) {
            if (asciiRun.isEmpty()) return
            val convertedHira = convertRomajiToHiragana(
                asciiRun.toString(),
                flushTrailingN = flushTrailingN || !isAtEnd
            )
            if (mode == JapaneseInputMode.KATAKANA) {
                out.append(hiraganaToKatakana(convertedHira))
            } else {
                out.append(convertedHira)
            }
            asciiRun.clear()
        }

        for (idx in segment.indices) {
            val c = segment[idx]
            val isRomajiToken = c.code < 128 && (c.isLetter() || c == '\'' || c == '-')
            if (isRomajiToken) {
                asciiRun.append(c)
            } else {
                flushRun(isAtEnd = false)
                out.append(c)
            }
        }
        flushRun(isAtEnd = true)
        return out.toString()
    }

    /**
     * Finalisasi teks sebelum disimpan: mengonversi huruf 'n' terakhir yang masih menggantung
     * menjadi 'ん' (Hiragana) atau 'ン' (Katakana).
     */
    fun finalizeInput(text: String, mode: JapaneseInputMode): String {
        if (mode == JapaneseInputMode.DIRECT || text.isBlank()) return text.trim()
        return convertSegment(text.trim(), mode, flushTrailingN = true)
    }
}
