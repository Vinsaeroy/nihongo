package com.example.data.curriculum

import com.example.data.model.KanaChar

object KanaCurriculum {
    val seionList: List<KanaChar> = listOf(
        // A-row
        KanaChar("k_a", "あ", "ア", "a", "A", "Seperti apel/huruf 'a' melingkar"),
        KanaChar("k_i", "い", "イ", "i", "A", "Dua garis sejajar seperti dua ikan"),
        KanaChar("k_u", "う", "ウ", "u", "A", "Seperti telinga menghadap kanan"),
        KanaChar("k_e", "え", "エ", "e", "A", "Seperti orang berlari eksotik"),
        KanaChar("k_o", "お", "オ", "o", "A", "Ada lingkaran 'o' dan titik di atas"),
        // KA-row
        KanaChar("k_ka", "か", "カ", "ka", "KA", "Seperti pisau memotong kayu"),
        KanaChar("k_ki", "き", "キ", "ki", "KA", "Mirip kunci (key) bergigi dua"),
        KanaChar("k_ku", "く", "ク", "ku", "KA", "Paruh burung 'ku-ku' menghadap kiri"),
        KanaChar("k_ke", "け", "ケ", "ke", "KA", "Seperti tong kayu (keg) tegak"),
        KanaChar("k_ko", "こ", "コ", "ko", "KA", "Dua garis sejajar seperti koin jatuh"),
        // SA-row
        KanaChar("k_sa", "さ", "サ", "sa", "SA", "Mirip き tapi hanya satu garis atas"),
        KanaChar("k_shi", "し", "シ", "shi", "SA", "Seperti kail pancing panjang"),
        KanaChar("k_su", "す", "ス", "su", "SA", "Lingkaran seperti ayunan (swing)"),
        KanaChar("k_se", "せ", "セ", "se", "SA", "Seperti mulut berkata 'se!'"),
        KanaChar("k_so", "そ", "ソ", "so", "SA", "Zig-zag jahitan (sew) satu tarikan"),
        // TA-row
        KanaChar("k_ta", "た", "タ", "ta", "TA", "Huruf 't' + 'a' (こ) di sampingnya"),
        KanaChar("k_chi", "ち", "チ", "chi", "TA", "Mirip angka 5 (cheerleader)"),
        KanaChar("k_tsu", "つ", "ツ", "tsu", "TA", "Gelombang ombak tsunami melengkung"),
        KanaChar("k_te", "て", "テ", "te", "TA", "Seperti ekor anjing atau huruf T miring"),
        KanaChar("k_to", "と", "ト", "to", "TA", "Seperti duri menancap di jari kaki (toe)"),
        // NA-row
        KanaChar("k_na", "な", "ナ", "na", "NA", "Simpul pita 'na' di bawah tanda plus"),
        KanaChar("k_ni", "に", "ニ", "ni", "NA", "Garis tegak + dua garis (lutut / knee)"),
        KanaChar("k_nu", "ぬ", "ヌ", "nu", "NA", "Sumpit melilit mie (noodles) bersimpul"),
        KanaChar("k_ne", "ね", "ネ", "ne", "NA", "Kucing (neko) berekor melingkar"),
        KanaChar("k_no", "の", "ノ", "no", "NA", "Tanda larangan melingkar 'No!'"),
        // HA-row
        KanaChar("k_ha", "は", "ハ", "ha", "HA", "Seperti huruf H dengan simpul di kanan"),
        KanaChar("k_hi", "ひ", "ヒ", "hi", "HA", "Senyum lebar 'hi-hi'"),
        KanaChar("k_fu", "ふ", "フ", "fu", "HA", "Siluet Gunung Fuji dengan puncak"),
        KanaChar("k_he", "へ", "ヘ", "he", "HA", "Bentuk puncak bukit/gunung (Hiragana & Katakana sama)"),
        KanaChar("k_ho", "ほ", "ホ", "ho", "HA", "Mirip は tapi bertopi dua garis"),
        // MA-row
        KanaChar("k_ma", "ま", "マ", "ma", "MA", "Tiang layar kapal dengan simpul"),
        KanaChar("k_mi", "み", "ミ", "mi", "MA", "Mirip angka 21 bergaya kursif"),
        KanaChar("k_mu", "む", "ム", "mu", "MA", "Wajah sapi berbunyi 'muu'"),
        KanaChar("k_me", "め", "メ", "me", "MA", "Mirip ぬ tanpa simpul akhir (mata / me)"),
        KanaChar("k_mo", "も", "モ", "mo", "MA", "Kail pancing dengan dua umpan (more)"),
        // YA-row
        KanaChar("k_ya", "や", "ヤ", "ya", "YA", "Kepala yak bertanduk di atas"),
        KanaChar("k_yu", "ゆ", "ユ", "yu", "YA", "Ikan berenang melingkar (unik)"),
        KanaChar("k_yo", "よ", "ヨ", "yo", "YA", "Tangan memegang yo-yo"),
        // RA-row
        KanaChar("k_ra", "ら", "ラ", "ra", "RA", "Mirip angka 5 dengan telinga kelinci (rabbit)"),
        KanaChar("k_ri", "り", "リ", "ri", "RA", "Dua batang rumput/sungai (river)"),
        KanaChar("k_ru", "る", "ル", "ru", "RA", "Angka 3 dengan batu rubi melingkar di ujung"),
        KanaChar("k_re", "れ", "レ", "re", "RA", "Seperti orang beristirahat (rest)"),
        KanaChar("k_ro", "ろ", "ロ", "ro", "RA", "Mirip る tanpa lingkaran di ujung"),
        // WA-row + N
        KanaChar("k_wa", "わ", "ワ", "wa", "WA", "Angsa putih di atas air (water)"),
        KanaChar("k_wo", "を", "ヲ", "wo", "WA", "Partikel objek 'o/wo', seperti orang melompat"),
        KanaChar("k_n", "ん", "ン", "n", "WA", "Mirip huruf 'n' miring")
    )

    val dakutenList: List<KanaChar> = listOf(
        KanaChar("d_ga", "が", "ガ", "ga", "GA", "か + ten-ten (\") = ga"),
        KanaChar("d_gi", "ぎ", "ギ", "gi", "GA", "き + ten-ten = gi"),
        KanaChar("d_gu", "ぐ", "グ", "gu", "GA", "く + ten-ten = gu"),
        KanaChar("d_ge", "げ", "ゲ", "ge", "GA", "け + ten-ten = ge"),
        KanaChar("d_go", "ご", "ゴ", "go", "GA", "こ + ten-ten = go"),
        KanaChar("d_za", "ざ", "ザ", "za", "ZA", "さ + ten-ten = za"),
        KanaChar("d_ji", "じ", "ジ", "ji", "ZA", "し + ten-ten = ji"),
        KanaChar("d_zu", "ず", "ズ", "zu", "ZA", "す + ten-ten = zu"),
        KanaChar("d_ze", "ぜ", "ゼ", "ze", "ZA", "せ + ten-ten = ze"),
        KanaChar("d_zo", "ぞ", "ゾ", "zo", "ZA", "そ + ten-ten = zo"),
        KanaChar("d_da", "だ", "ダ", "da", "DA", "た + ten-ten = da"),
        KanaChar("d_de", "で", "デ", "de", "DA", "て + ten-ten = de"),
        KanaChar("d_do", "ど", "ド", "do", "DA", "と + ten-ten = do"),
        KanaChar("d_ba", "ば", "バ", "ba", "BA", "は + ten-ten = ba"),
        KanaChar("d_bi", "び", "ビ", "bi", "BA", "ひ + ten-ten = bi"),
        KanaChar("d_bu", "ぶ", "ブ", "bu", "BA", "ふ + ten-ten = bu"),
        KanaChar("d_be", "べ", "ベ", "be", "BA", "へ + ten-ten = be"),
        KanaChar("d_bo", "ぼ", "ボ", "bo", "BA", "ほ + ten-ten = bo"),
        KanaChar("d_pa", "ぱ", "パ", "pa", "PA", "は + maru (°) = pa"),
        KanaChar("d_pi", "ぴ", "ピ", "pi", "PA", "ひ + maru = pi"),
        KanaChar("d_pu", "ぷ", "プ", "pu", "PA", "ふ + maru = pu"),
        KanaChar("d_pe", "ぺ", "ペ", "pe", "PA", "へ + maru = pe"),
        KanaChar("d_po", "ぽ", "ポ", "po", "PA", "ほ + maru = po")
    )

    val yoonList: List<KanaChar> = listOf(
        KanaChar("y_kya", "きゃ", "キャ", "kya", "YOON", "き + ゃ kecil = kya"),
        KanaChar("y_kyu", "きゅ", "キュ", "kyu", "YOON", "き + ゅ kecil = kyu"),
        KanaChar("y_kyo", "きょ", "キョ", "kyo", "YOON", "き + ょ kecil = kyo"),
        KanaChar("y_sha", "しゃ", "シャ", "sha", "YOON", "し + ゃ kecil = sha"),
        KanaChar("y_shu", "しゅ", "シュ", "shu", "YOON", "し + ゅ kecil = shu"),
        KanaChar("y_sho", "しょ", "ショ", "sho", "YOON", "し + ょ kecil = sho"),
        KanaChar("y_cha", "ちゃ", "チャ", "cha", "YOON", "ち + ゃ kecil = cha"),
        KanaChar("y_chu", "ちゅ", "チュ", "chu", "YOON", "ち + ゅ kecil = chu"),
        KanaChar("y_cho", "ちょ", "チョ", "cho", "YOON", "ち + ょ kecil = cho"),
        KanaChar("y_nya", "にゃ", "ニャ", "nya", "YOON", "に + ゃ kecil = nya"),
        KanaChar("y_ryo", "りょ", "リョ", "ryo", "YOON", "り + ょ kecil = ryo"),
        KanaChar("y_ja", "じゃ", "ジャ", "ja", "YOON", "じ + ゃ kecil = ja"),
        KanaChar("y_ju", "じゅ", "ジュ", "ju", "YOON", "じ + ゅ kecil = ju"),
        KanaChar("y_jo", "じょ", "ジョ", "jo", "YOON", "じ + ょ kecil = jo")
    )

    val allKana: List<KanaChar> = seionList + dakutenList + yoonList
}
