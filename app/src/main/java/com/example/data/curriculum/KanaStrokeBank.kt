package com.example.data.curriculum

data class StrokeGuide(
    val points: List<Pair<Float, Float>>,
    val tipId: String,
    val endingStyle: String = "Tome (berhenti mantap)"
)

data class KanaStrokeSpec(
    val character: String,
    val strokes: List<StrokeGuide>,
    val overallTipId: String
)

data class WritingGoldenRule(
    val number: Int,
    val title: String,
    val detail: String
)

object KanaStrokeBank {

    val goldenRules: List<WritingGoldenRule> = listOf(
        WritingGoldenRule(
            number = 1,
            title = "Atas ke Bawah (Ue → Shita)",
            detail = "Goresan bagian atas selalu ditulis lebih dulu daripada bagian bawah."
        ),
        WritingGoldenRule(
            number = 2,
            title = "Kiri ke Kanan (Hidari → Migi)",
            detail = "Goresan di sisi kiri atau mendatar selalu ditarik dari kiri ke kanan."
        ),
        WritingGoldenRule(
            number = 3,
            title = "Mendatar Dulu, Baru Tegak",
            detail = "Saat garis saling bersilangan (seperti あ, お, な, オ), tarik garis mendatar dulu sebelum garis tegak."
        ),
        WritingGoldenRule(
            number = 4,
            title = "Tome • Hane • Harai",
            detail = "Tome = berhenti tegas, Hane = beri kait kecil ke atas di ujung, Harai = lepaskan sapuan hingga meruncing halus."
        )
    )

    private val dakutenBaseMap = mapOf(
        // Hiragana dakuten
        'が' to ('か' to false), 'ぎ' to ('き' to false), 'ぐ' to ('く' to false), 'げ' to ('け' to false), 'ご' to ('こ' to false),
        'ざ' to ('さ' to false), 'じ' to ('し' to false), 'ず' to ('す' to false), 'ぜ' to ('せ' to false), 'ぞ' to ('そ' to false),
        'だ' to ('た' to false), 'ぢ' to ('ち' to false), 'づ' to ('つ' to false), 'で' to ('て' to false), 'ど' to ('と' to false),
        'ば' to ('は' to false), 'び' to ('ひ' to false), 'ぶ' to ('ふ' to false), 'べ' to ('へ' to false), 'ぼ' to ('ほ' to false),
        // Hiragana handakuten
        'ぱ' to ('は' to true), 'ぴ' to ('ひ' to true), 'ぷ' to ('ふ' to true), 'ぺ' to ('へ' to true), 'ぽ' to ('ほ' to true),
        // Katakana dakuten
        'ガ' to ('カ' to false), 'ギ' to ('キ' to false), 'グ' to ('ク' to false), 'ゲ' to ('ケ' to false), 'ゴ' to ('コ' to false),
        'ザ' to ('サ' to false), 'ジ' to ('シ' to false), 'ズ' to ('ス' to false), 'ゼ' to ('セ' to false), 'ゾ' to ('ソ' to false),
        'ダ' to ('タ' to false), 'ヂ' to ('チ' to false), 'ヅ' to ('ツ' to false), 'デ' to ('テ' to false), 'ド' to ('ト' to false),
        'バ' to ('ハ' to false), 'ビ' to ('ヒ' to false), 'ブ' to ('フ' to false), 'ベ' to ('ヘ' to false), 'ボ' to ('ホ' to false),
        // Katakana handakuten
        'パ' to ('ハ' to true), 'ピ' to ('ヒ' to true), 'プ' to ('フ' to true), 'ペ' to ('ヘ' to true), 'ポ' to ('ホ' to true)
    )

    private val smallYoonMap = mapOf(
        'ゃ' to 'や', 'ゅ' to 'ゆ', 'ょ' to 'よ',
        'ャ' to 'ヤ', 'ュ' to 'ユ', 'ョ' to 'ヨ'
    )

    private val tenTenStrokes = listOf(
        StrokeGuide(
            points = listOf(0.76f to 0.16f, 0.81f to 0.25f),
            tipId = "Tambahkan tanda ten-ten (\") pertama di kanan atas",
            endingStyle = "Tome (titik tegas)"
        ),
        StrokeGuide(
            points = listOf(0.86f to 0.14f, 0.91f to 0.23f),
            tipId = "Tambahkan tanda ten-ten (\") kedua sejajar di kanannya",
            endingStyle = "Tome (titik tegas)"
        )
    )

    private val maruStroke = listOf(
        StrokeGuide(
            points = listOf(
                0.84f to 0.13f, 0.90f to 0.16f, 0.91f to 0.22f,
                0.86f to 0.26f, 0.79f to 0.24f, 0.78f to 0.17f, 0.84f to 0.13f
            ),
            tipId = "Buat lingkaran kecil maru (°) di pojok kanan atas",
            endingStyle = "Tome (lingkaran tertutup)"
        )
    )

    fun getSpecFor(text: String): KanaStrokeSpec {
        if (text.isEmpty()) {
            return KanaStrokeSpec(text, emptyList(), "Pilih huruf Kana untuk melihat panduan goresannya.")
        }
        if (text.length == 1) {
            return getSingleCharSpec(text[0])
        }
        // Yoon compound (e.g., きゃ, シャ): compose left main char + right small yoon char
        val firstSpec = getSingleCharSpec(text[0])
        val secondChar = smallYoonMap[text[1]] ?: text[1]
        val secondSpec = getSingleCharSpec(secondChar)

        val shiftedFirst = firstSpec.strokes.map { s ->
            s.copy(
                points = s.points.map { (x, y) -> (0.04f + x * 0.56f) to (0.08f + y * 0.82f) },
                tipId = "[Huruf 1: ${text[0]}] ${s.tipId}"
            )
        }
        val shiftedSecond = secondSpec.strokes.map { s ->
            s.copy(
                points = s.points.map { (x, y) -> (0.56f + x * 0.40f) to (0.36f + y * 0.56f) },
                tipId = "[Huruf kecil: ${text[1]}] ${s.tipId}"
            )
        }
        return KanaStrokeSpec(
            character = text,
            strokes = shiftedFirst + shiftedSecond,
            overallTipId = "Tulis huruf utama '${text[0]}' lebih dulu, lalu tulis huruf kecil '${text[1]}' di kanan bawah dengan ukuran sekitar 60%."
        )
    }

    private fun getSingleCharSpec(ch: Char): KanaStrokeSpec {
        HiraganaStrokeData.specs[ch]?.let { return it }
        KatakanaStrokeData.specs[ch]?.let { return it }

        dakutenBaseMap[ch]?.let { (baseChar, isMaru) ->
            val baseSpec = HiraganaStrokeData.specs[baseChar] ?: KatakanaStrokeData.specs[baseChar]
            if (baseSpec != null) {
                val shiftedBase = baseSpec.strokes.map { s ->
                    s.copy(points = s.points.map { (x, y) -> (x * 0.84f) to (0.04f + y * 0.92f) })
                }
                val diacritic = if (isMaru) maruStroke else tenTenStrokes
                val label = if (isMaru) "lingkaran maru (°)" else "dua titik ten-ten (\")"
                return KanaStrokeSpec(
                    character = ch.toString(),
                    strokes = shiftedBase + diacritic,
                    overallTipId = "Tulis huruf dasar '$baseChar' dengan urutan yang sama, lalu tambahkan $label di kanan atas."
                )
            }
        }

        // Fallback safe guide
        return KanaStrokeSpec(
            character = ch.toString(),
            strokes = listOf(
                StrokeGuide(
                    points = listOf(0.25f to 0.30f, 0.75f to 0.30f),
                    tipId = "Ikuti pola bayangan huruf dari atas-kiri ke bawah-kanan"
                )
            ),
            overallTipId = "Ikuti arah goresan dari atas ke bawah dan kiri ke kanan."
        )
    }
}
