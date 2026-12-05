package com.example.data.curriculum

import com.example.data.model.GrammarEntry
import com.example.data.model.KanjiEntry
import com.example.data.model.VocabEntry

object JlptCurriculum {
    val levels = listOf("N5", "N4", "N3", "N2", "N1")

    val kanjiList: List<KanjiEntry> = listOf(
        // N5
        KanjiEntry("kj_n5_1", "日", "N5", "ニチ・ジツ", "ひ・か", "Matahari / Hari", "日本", "にほん", "Jepang", 4),
        KanjiEntry("kj_n5_2", "本", "N5", "ホン", "もと", "Buku / Asal", "日本語", "にほんご", "Bahasa Jepang", 5),
        KanjiEntry("kj_n5_3", "人", "N5", "ジン・ニン", "ひと", "Orang", "日本人", "にほんじん", "Orang Jepang", 2),
        KanjiEntry("kj_n5_4", "学", "N5", "ガク", "まな(ぶ)", "Belajar / Ilmu", "学生", "がくせい", "Pelajar / Mahasiswa", 8),
        KanjiEntry("kj_n5_5", "生", "N5", "セイ・ショウ", "い(きる)・う(まれる)", "Hidup / Lahir", "先生", "せんせい", "Guru / Sensei", 5),
        KanjiEntry("kj_n5_6", "時", "N5", "ジ", "とき", "Waktu / Jam", "時間", "じかん", "Waktu / Durasi", 10),
        KanjiEntry("kj_n5_7", "行", "N5", "コウ・ギョウ", "い(く)・おこな(う)", "Pergi / Melakukan", "銀行", "ぎんこう", "Bank", 6),
        KanjiEntry("kj_n5_8", "食", "N5", "ショク", "た(べる)", "Makan", "食堂", "しょくどう", "Kantin / Ruang makan", 9),
        KanjiEntry("kj_n5_9", "電", "N5", "デン", "—", "Listrik", "電車", "でんしゃ", "Kereta listrik", 13),
        KanjiEntry("kj_n5_10", "駅", "N5", "エキ", "—", "Stasiun", "駅前", "えきまえ", "Depan stasiun", 14),
        KanjiEntry("kj_n5_11", "水", "N5", "スイ", "みず", "Air", "水曜日", "すいようび", "Hari Rabu", 4),
        KanjiEntry("kj_n5_12", "火", "N5", "カ", "ひ", "Api", "火曜日", "かようび", "Hari Selasa", 4),
        KanjiEntry("kj_n5_13", "山", "N5", "サン", "やま", "Gunung", "富士山", "ふじさん", "Gunung Fuji", 3),
        KanjiEntry("kj_n5_14", "川", "N5", "セン", "かわ", "Sungai", "川口", "かわぐち", "Muara sungai", 3),
        KanjiEntry("kj_n5_15", "大", "N5", "ダイ・タイ", "おお(きい)", "Besar", "大学", "だいがく", "Universitas", 3),
        KanjiEntry("kj_n5_16", "小", "N5", "ショウ", "ちい(さい)", "Kecil", "小学校", "しょうがっこう", "Sekolah Dasar", 3),
        KanjiEntry("kj_n5_17", "中", "N5", "チュウ", "なか", "Tengah / Dalam", "中学校", "ちゅうがっこう", "SMP", 4),
        KanjiEntry("kj_n5_18", "上", "N5", "ジョウ", "うえ・あ(がる)", "Atas / Naik", "上手", "じょうず", "Pandai / Mahir", 3),
        KanjiEntry("kj_n5_19", "下", "N5", "カ・ゲ", "した・さ(がる)", "Bawah / Turun", "地下鉄", "ちかてつ", "Kereta bawah tanah", 3),
        KanjiEntry("kj_n5_20", "休", "N5", "キュウ", "やす(む)", "Istirahat / Libur", "休日", "きゅうじつ", "Hari libur", 6),
        // N4
        KanjiEntry("kj_n4_1", "働", "N4", "ドウ", "はたら(く)", "Bekerja", "労働", "ろうどう", "Tenaga kerja", 13),
        KanjiEntry("kj_n4_2", "仕", "N4", "シ・ジ", "つか(える)", "Melayani / Tugas", "仕事", "しごと", "Pekerjaan", 5),
        KanjiEntry("kj_n4_3", "事", "N4", "ジ", "こと", "Hal / Urusan", "食事", "しょくじ", "Makan (formal)", 8),
        KanjiEntry("kj_n4_4", "病", "N4", "ビョウ", "や(む)", "Sakit / Penyakit", "病院", "びょういん", "Rumah sakit", 10),
        KanjiEntry("kj_n4_5", "薬", "N4", "ヤク", "くすり", "Obat", "薬局", "やっきょく", "Apotek", 16),
        KanjiEntry("kj_n4_6", "安", "N4", "アン", "やす(い)", "Aman / Murah", "安全", "あんぜん", "Keselamatan / Aman", 6),
        KanjiEntry("kj_n4_7", "意", "N4", "イ", "—", "Makna / Pikiran", "注意", "ちゅうい", "Perhatian / Waspada", 13),
        KanjiEntry("kj_n4_8", "験", "N4", "ケン", "—", "Ujian / Tes", "試験", "しけん", "Ujian", 18),
        KanjiEntry("kj_n4_9", "会", "N4", "カイ", "あ(う)", "Bertemu / Perkumpulan", "会社", "かいしゃ", "Perusahaan", 6),
        KanjiEntry("kj_n4_10", "社", "N4", "シャ", "やしろ", "Perusahaan / Kuil", "社員", "しゃいん", "Karyawan", 7),
        KanjiEntry("kj_n4_11", "買", "N4", "バイ", "か(う)", "Membeli", "買い物", "かいもの", "Belanja", 12),
        KanjiEntry("kj_n4_12", "始", "N4", "シ", "はじ(める)", "Mulai", "開始", "かいし", "Permulaan", 8),
        // N3
        KanjiEntry("kj_n3_1", "確", "N3", "カク", "たし(か)", "Pasti / Konfirmasi", "確認", "かくにん", "Konfirmasi / Pengecekan", 15),
        KanjiEntry("kj_n3_2", "責", "N3", "セキ", "せ(める)", "Tanggung jawab", "責任", "せきにん", "Tanggung jawab", 11),
        KanjiEntry("kj_n3_3", "連", "N3", "レン", "つ(れる)", "Menghubungkan", "連絡", "れんらく", "Kontak / Menghubungi", 10),
        KanjiEntry("kj_n3_4", "経", "N3", "ケイ・キョウ", "へ(る)", "Pengalaman / Lintas", "経験", "けいけん", "Pengalaman", 11),
        KanjiEntry("kj_n3_5", "予", "N3", "ヨ", "あらかじ(め)", "Sebelumnya / Rencana", "予約", "よやく", "Reservasi / Booking", 4),
        KanjiEntry("kj_n3_6", "危", "N3", "キ", "あぶ(ない)", "Bahaya", "危険", "きけん", "Berbahaya", 6),
        KanjiEntry("kj_n3_7", "守", "N3", "シュ", "まも(る)", "Menjaga / Mematuhi", "厳守", "げんしゅ", "Mematuhi ketat", 6),
        KanjiEntry("kj_n3_8", "報", "N3", "ホウ", "むく(いる)", "Laporan / Berita", "報告", "ほうこく", "Laporan kerja", 12),
        // N2
        KanjiEntry("kj_n2_1", "改", "N2", "カイ", "あらた(める)", "Memperbaiki / Ubah", "改善", "かいぜん", "Perbaikan berkelanjutan (Kaizen)", 7),
        KanjiEntry("kj_n2_2", "処", "N2", "ショ", "—", "Menangani / Mengolah", "処理", "しょり", "Pemrosesan / Penanganan", 5),
        KanjiEntry("kj_n2_3", "効", "N2", "コウ", "き(く)", "Efek / Khasiat", "効率", "こうりつ", "Efisiensi", 8),
        KanjiEntry("kj_n2_4", "承", "N2", "ショウ", "うけたまわ(る)", "Menerima / Menyetujui", "承知", "しょうち", "Mengerti / Siap (keigo)", 8),
        KanjiEntry("kj_n2_5", "査", "N2", "サ", "—", "Inspeksi / Periksa", "検査", "けんさ", "Inspeksi / Pemeriksaan", 9),
        // N1
        KanjiEntry("kj_n1_1", "徹", "N1", "テツ", "—", "Menyeluruh / Tuntas", "徹底", "てってい", "Pelaksanaan menyeluruh", 15),
        KanjiEntry("kj_n1_2", "慎", "N1", "シン", "つつし(む)", "Hati-hati / Bijaksana", "慎重", "しんちょう", "Sangat berhati-hati", 13),
        KanjiEntry("kj_n1_3", "遂", "N1", "スイ", "と(げる)", "Mencapai / Menyelesaikan", "遂行", "すいこう", "Pelaksanaan tugas", 12),
        KanjiEntry("kj_n1_4", "曖", "N1", "アイ", "—", "Samar / Tidak jelas", "曖昧", "あいまい", "Ambigu / Tidak pasti", 17),
        KanjiEntry("kj_n1_5", "網", "N1", "モウ", "あみ", "Jaring / Cakupan", "網羅", "もうら", "Mencakup keseluruhan", 14)
    ) + ExpandedKanjiBank.extraKanji + DriveKanjiN5N4Bank.extraKanji

    val vocabList: List<VocabEntry> = listOf(
        // N5
        VocabEntry("vc_n5_1", "毎日", "まいにち", "mainichi", "Setiap hari", "N5", "KOTOBA", "毎日日本語を勉強します。", "Setiap hari saya belajar bahasa Jepang."),
        VocabEntry("vc_n5_2", "図書館", "としょかん", "toshokan", "Perpustakaan", "N5", "KOTOBA", "図書館で本を借ります。", "Saya meminjam buku di perpustakaan."),
        VocabEntry("vc_n5_3", "切符", "きっぷ", "kippu", "Tiket (kereta/bus)", "N5", "KOTOBA", "駅で切符を買いました。", "Saya membeli tiket di stasiun."),
        VocabEntry("vc_n5_4", "大丈夫", "だいじょうぶ", "daijoubu", "Tidak apa-apa / Baik-baik saja", "N5", "KOTOBA", "熱がありますが、大丈夫です。", "Ada demam, tapi tidak apa-apa."),
        VocabEntry("vc_n5_5", "便利", "べんり", "benri", "Praktis / Nyaman", "N5", "KOTOBA", "このアプリはとても便利です。", "Aplikasi ini sangat praktis."),
        // N4
        VocabEntry("vc_n4_1", "準備", "じゅんび", "junbi", "Persiapan", "N4", "KOTOBA", "試験の準備をしています。", "Sedang mempersiapkan ujian."),
        VocabEntry("vc_n4_2", "相談", "そうだん", "soudan", "Konsultasi / Berdiskusi", "N4", "KOTOBA", "困ったら先輩に相談してください。", "Jika kesulitan, konsultasikan ke senior."),
        VocabEntry("vc_n4_3", "間に合う", "まにあう", "maniau", "Tepat waktu / Sempat", "N4", "KOTOBA", "走れば電車に間に合います。", "Kalau berlari, sempat naik kereta."),
        VocabEntry("vc_n4_4", "習慣", "しゅうかん", "shuukan", "Kebiasaan / Adat", "N4", "KOTOBA", "日本の生活習慣に慣れました。", "Saya sudah terbiasa dengan kebiasaan hidup Jepang."),
        // N3
        VocabEntry("vc_n3_1", "確認する", "かくにんする", "kakunin suru", "Memastikan / Mengecek ulang", "N3", "KOTOBA", "提出する前に内容を確認してください。", "Pastikan isi dokumen sebelum dikumpulkan."),
        VocabEntry("vc_n3_2", "影響", "えいきょう", "eikyou", "Pengaruh / Dampak", "N3", "KOTOBA", "台風の影響で電車が止まりました。", "Kereta berhenti akibat dampak topan."),
        VocabEntry("vc_n3_3", "解決", "かいけつ", "kaiketsu", "Penyelesaian / Solusi", "N3", "KOTOBA", "みんなで問題を解決しました。", "Kita menyelesaikan masalah bersama."),
        VocabEntry("vc_n3_4", "具体的", "ぐたいてき", "gutaiteki", "Konkret / Spesifik", "N3", "KOTOBA", "具体的な例を挙げてください。", "Tolong berikan contoh yang konkret."),
        // N2
        VocabEntry("vc_n2_1", "把握する", "はあくする", "haaku suru", "Memahami sepenuhnya / Menguasai situasi", "N2", "KOTOBA", "現場の状況を正確に把握する。", "Memahami kondisi lapangan secara akurat."),
        VocabEntry("vc_n2_2", "改善", "かいぜん", "kaizen", "Perbaikan mutu berkelanjutan", "N2", "KOTOBA", "作業手順の改善を提案しました。", "Saya mengusulkan perbaikan prosedur kerja."),
        VocabEntry("vc_n2_3", "傾向", "けいこう", "keikou", "Kecenderungan / Tren", "N2", "KOTOBA", "近年、外国人労働者が増える傾向にある。", "Belakangan ini ada tren peningkatan pekerja asing."),
        // N1
        VocabEntry("vc_n1_1", "徹底する", "てっていする", "tettei suru", "Menerapkan secara menyeluruh & ketat", "N1", "KOTOBA", "衛生管理を徹底することが求められる。", "Dituntut untuk menerapkan manajemen kebersihan secara ketat."),
        VocabEntry("vc_n1_2", "懸念", "けねん", "kenen", "Kekhawatiran mendalam", "N1", "KOTOBA", "人手不足の深刻化が懸念されている。", "Dikhawatirkan krisis tenaga kerja semakin parah."),
        VocabEntry("vc_n1_3", "妥当", "だとう", "datou", "Layak / Tepat / Masuk akal", "N1", "KOTOBA", "その判断は極めて妥当だと言える。", "Keputusan tersebut dapat dikatakan sangat tepat.")
    ) + ExpandedGrammarVocabBank.extraVocab + CoreFoundationCurriculum.foundationVocab + DriveVocabExpressionsBank.extraEntries

    val grammarList: List<GrammarEntry> = listOf(
        // N5
        GrammarEntry(
            "gr_n5_1", "〜は〜です", "wa ... desu", "N5",
            "Menyatakan topik dan predikat sopan",
            "Kata Benda 1 + は + Kata Benda 2 / Sifat + です",
            "Partikel は (dibaca 'wa') menandai topik kalimat, sedangkan です mengakhiri kalimat secara sopan.",
            "私はインドネシア人です。", "Saya adalah orang Indonesia."
        ),
        GrammarEntry(
            "gr_n5_2", "〜てください", "te kudasai", "N5",
            "Tolong lakukan ~ (permintaan sopan)",
            "Kata Kerja bentuk て + ください",
            "Digunakan untuk meminta atau menginstruksikan seseorang dengan sopan dalam situasi harian maupun kerja.",
            "ここに名前を書いてください。", "Tolong tulis nama Anda di sini."
        ),
        GrammarEntry(
            "gr_n5_3", "〜てもいいですか", "te mo ii desu ka", "N5",
            "Bolehkah saya ~ ? (meminta izin)",
            "Kata Kerja bentuk て + もいいですか",
            "Sangat penting di tempat kerja Jepang untuk meminta izin sebelum melakukan sesuatu.",
            "ここで写真を撮ってもいいですか。", "Bolehkah saya mengambil foto di sini?"
        ),
        // N4
        GrammarEntry(
            "gr_n4_1", "〜なければなりません", "nakereba narimasen", "N4",
            "Harus melakukan ~ (kewajiban)",
            "Kata Kerja bentuk ない (buang い) + ければなりません",
            "Menyatakan kewajiban aturan atau standar operasional yang tidak boleh dilanggar.",
            "作業前に手を洗わなければなりません。", "Harus mencuci tangan sebelum bekerja."
        ),
        GrammarEntry(
            "gr_n4_2", "〜ことができます", "koto ga dekimasu", "N4",
            "Bisa / Mampu melakukan ~",
            "Kata Kerja bentuk Kamus + ことができます",
            "Menyatakan kemampuan atau hal yang dimungkinkan oleh aturan/kondisi.",
            "漢字を少し読むことができます。", "Saya bisa membaca sedikit Kanji."
        ),
        GrammarEntry(
            "gr_n4_3", "〜ながら", "nagara", "N4",
            "Sambil melakukan ~ (2 aksi bersamaan)",
            "Kata Kerja bentuk ます (buang ます) + ながら + KK 2",
            "Aksi utama berada di kata kerja kedua (belakang).",
            "音楽を聞きながら日本語を勉強します。", "Belajar bahasa Jepang sambil mendengarkan musik."
        ),
        // N3
        GrammarEntry(
            "gr_n3_1", "〜ようにする", "you ni suru", "N3",
            "Berusaha untuk membiasakan ~",
            "KK Kamus / KK ない + ようにする",
            "Menunjukkan usaha sadar secara berkelanjutan untuk membentuk kebiasaan baik.",
            "毎日三十分はリスニングを練習するようにしています。", "Saya berusaha membiasakan latihan listening 30 menit tiap hari."
        ),
        GrammarEntry(
            "gr_n3_2", "〜おかげで / 〜せいで", "okage de / sei de", "N3",
            "Berkat ~ (positif) / Gara-gara ~ (negatif)",
            "KK biasa / KB + の + おかげで (atau せいで)",
            "おかげで digunakan untuk hasil baik (bersyukur); せいで untuk menyalahkan penyebab hasil buruk.",
            "毎日復習したおかげで、JFTに合格しました。", "Berkat mengulang materi tiap hari, saya lulus JFT."
        ),
        // N2
        GrammarEntry(
            "gr_n2_1", "〜に伴って (にともなって)", "ni tomonatte", "N2",
            "Seiring dengan / Bersamaan dengan perubahan ~",
            "KB / KK Kamus + に伴って",
            "Digunakan dalam bahasa formal/bisnis untuk perubahan yang terjadi beriringan.",
            "高齢化に伴って、介護の需要が高まっている。", "Seiring penuaan populasi, kebutuhan perawatan lansia meningkat."
        ),
        GrammarEntry(
            "gr_n2_2", "〜ざるを得ない", "zaru wo enai", "N2",
            "Terpaksa harus ~ (tidak ada pilihan lain)",
            "KK bentuk ない (buang ない) + ざるを得ない (する -> せざるを得ない)",
            "Menunjukkan kondisi terpaksa mengambil keputusan meski tidak diinginkan.",
            "安全のため、計画を変更せざるを得ない。", "Demi keselamatan, rencana terpaksa harus diubah."
        ),
        // N1
        GrammarEntry(
            "gr_n1_1", "〜を余儀なくされる", "wo yoginaku sareru", "N1",
            "Terpaksa harus mengalami/melakukan ~ (formal tinggi)",
            "Kata Benda + を余儀なくされる",
            "Sering muncul di berita, laporan resmi, dan bacaan JLPT N1 ketika keadaan luar memaksa suatu tindakan.",
            "大雪の影響で、イベントの中止を余儀なくされた。", "Akibat salju lebat, acara terpaksa dibatalkan."
        ),
        GrammarEntry(
            "gr_n1_2", "〜いかんによらず", "ikan ni yorazu", "N1",
            "Terlepas dari bagaimanapun ~ / Tanpa memandang ~",
            "KB (+ の) + いかんによらず / いかんにかかわらず",
            "Menegaskan bahwa suatu aturan berlaku mutlak tanpa pengecualian situasi.",
            "理由のいかんによらず、無断欠勤は認められない。", "Terlepas dari apapun alasannya, absen tanpa izin tidak dapat diterima."
        )
    ) + ExpandedGrammarVocabBank.extraGrammar + CoreFoundationCurriculum.foundationGrammar + DriveGrammarBank.extraGrammar + MinnaNoNihongoBunpouBank.extraGrammar
}
