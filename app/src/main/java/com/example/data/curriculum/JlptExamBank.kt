package com.example.data.curriculum

import com.example.data.model.ExamBlueprint
import com.example.data.model.ExamQuestion
import com.example.data.model.ExamSectionRule

/**
 * Bank soal simulasi JLPT N5–N1 yang disusun persis mengikuti kisi-kisi resmi terbaru
 * Japan Foundation & JEES:
 * - Format Mondai resmi (漢字読み, 表記, 文脈規定, 言い換え類義, 用法, 文法形式, 文の組み立て ★,
 *   文章の文法, 読解 短文/中文/情報検索/主張理解, 聴解 課題理解/ポイント理解/概要理解/発話表現/即時応答).
 * - Sistem penilaian ganda (dual-hurdle): skor total + nilai minimum tiap seksi (38/120 & 19/60 untuk N5–N4,
 *   serta 19/60 pada ketiga seksi untuk N3–N1).
 * - Pemetaan referensi CEFR resmi JLPT terbaru (mulai Desember 2025).
 */
object JlptExamBank {

    private val n5n4SectionRules = listOf(
        ExamSectionRule(
            code = "LANG_READ",
            label = "Pengetahuan Bahasa & Dokkai",
            maxScore = 120,
            passingScore = 38
        ),
        ExamSectionRule(
            code = "LISTENING",
            label = "Choukai (Mendengarkan)",
            maxScore = 60,
            passingScore = 19
        )
    )

    private val n3n1SectionRules = listOf(
        ExamSectionRule(
            code = "LANG",
            label = "Pengetahuan Bahasa (Goi & Bunpou)",
            maxScore = 60,
            passingScore = 19
        ),
        ExamSectionRule(
            code = "READ",
            label = "Dokkai (Membaca)",
            maxScore = 60,
            passingScore = 19
        ),
        ExamSectionRule(
            code = "LISTENING",
            label = "Choukai (Mendengarkan)",
            maxScore = 60,
            passingScore = 19
        )
    )

    val jlptExams: List<ExamBlueprint> = listOf(
        // ============================================================
        // JLPT N5 (Lulus >= 80/180 | Min: Lang+Read 38/120, Choukai 19/60 | CEFR A1)
        // ============================================================
        ExamBlueprint(
            examType = "JLPT_N5",
            title = "Simulasi Resmi JLPT N5",
            shortBadge = "JLPT N5",
            description = "Kisi-kisi resmi JLPT N5: Moji-Goi, Bunpou (termasuk soal ★), Dokkai (Tanbun & Info), dan Choukai (Kadai, Pointo, Hatsuwa, Sokuji).",
            durationMinutes = 25,
            maxScore = 180,
            passingScore = 80,
            categoryGroup = "JLPT",
            officialBlueprintNote = "Skor 0–180 • Lulus ≥ 80 (Min. Bahasa+Baca 38/120, Choukai 19/60) • CEFR A1",
            sectionRules = n5n4SectionRules,
            officialAudioPlayLimit = 1,
            questions = listOf(
                ExamQuestion(
                    id = "n5_1",
                    section = "Moji-Goi",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題1 漢字読み • Cara Baca Kanji",
                    promptId = "Pilih cara baca Hiragana yang benar untuk Kanji di dalam kurung:",
                    japanesePrompt = "あしたの【天気】はどうですか。",
                    options = listOf("てんき", "でんき", "げんき", "えんき"),
                    correctIndex = 0,
                    explanationId = "天気 dibaca てんき (tenki = cuaca). 電気 (denki) = listrik, 元気 (genki) = sehat."
                ),
                ExamQuestion(
                    id = "n5_2",
                    section = "Moji-Goi",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題2 表記 • Penulisan Kanji/Katakana",
                    promptId = "Pilih penulisan Kanji yang tepat untuk kata bertanda kurung:",
                    japanesePrompt = "まいあさ、【でんしゃ】で　かいしゃへ　いきます。",
                    options = listOf("電車", "電社", "天車", "田車"),
                    correctIndex = 0,
                    explanationId = "でんしゃ (kereta listrik) ditulis 電車 (電 listrik + 車 kendaraan)."
                ),
                ExamQuestion(
                    id = "n5_3",
                    section = "Moji-Goi",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題3 文脈規定 • Kosakata Konteks",
                    promptId = "Pilih kata yang paling tepat untuk mengisi bagian kosong:",
                    japanesePrompt = "へやが　あついですから、まどを（　　　）ください。",
                    options = listOf("あけて", "しめて", "けして", "ぬいで"),
                    correctIndex = 0,
                    explanationId = "Karena ruangan panas (あつい), buka jendela -> まどをあけてください."
                ),
                ExamQuestion(
                    id = "n5_4",
                    section = "Moji-Goi",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題4 言い換え類義 • Persamaan Makna",
                    promptId = "Pilih kalimat yang memiliki arti paling dekat dengan kalimat berikut:",
                    japanesePrompt = "この　かばんは　【じょうぶ】です。",
                    options = listOf(
                        "この　かばんは　なかなか　こわれません。",
                        "この　かばんは　とても　おもいです。",
                        "この　かばんは　すごく　やすいです。",
                        "この　かばんは　すこし　ちいさいです。"
                    ),
                    correctIndex = 0,
                    explanationId = "じょうぶ (kuat/awet) sepadan dengan なかなかこわれません (tidak mudah rusak)."
                ),
                ExamQuestion(
                    id = "n5_5",
                    section = "Bunpou",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題1 文法形式 • Pola Tata Bahasa",
                    promptId = "Pilih bentuk tata bahasa yang paling tepat:",
                    japanesePrompt = "すみません、ここで　しゃしんを（　　　）も　いいですか。",
                    options = listOf("とって", "とる", "とります", "とった"),
                    correctIndex = 0,
                    explanationId = "Pola meminta izin adalah KK bentuk て + もいいですか. 撮る (toru) -> とって."
                ),
                ExamQuestion(
                    id = "n5_6",
                    section = "Bunpou",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題2 文の組み立て ★ • Susun Kalimat",
                    promptId = "Urutkan keempat potongan kalimat agar benar, lalu pilih kata yang masuk ke posisi ★:",
                    japanesePrompt = "あした　＿＿＿　＿＿＿　★　＿＿＿　いきます。",
                    options = listOf("デパートへ", "かいに", "くつを", "ともだちと"),
                    correctIndex = 2,
                    explanationId = "Urutan benar: あした [ともだちと] [デパートへ] [★ くつを] [かいに] いきます (Besok pergi ke departemen store bersama teman untuk membeli sepatu)."
                ),
                ExamQuestion(
                    id = "n5_7",
                    section = "Dokkai",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題4 内容理解（短文）• Bacaan Pendek",
                    promptId = "Baca teks pendek berikut. Pukul berapa Maria berangkat dari rumah?",
                    japanesePrompt = "マリアさんは　まいあさ　6じに　おきます。7じに　あさごはんを　たべて、7じはんに　うちを　でます。がっこうは　8じはんからです。",
                    options = listOf("6じ (06:00)", "7じ (07:00)", "7じはん (07:30)", "8じはん (08:30)"),
                    correctIndex = 2,
                    explanationId = "7じはんに　うちを　でます = keluar/berangkat dari rumah pukul 07:30."
                ),
                ExamQuestion(
                    id = "n5_8",
                    section = "Dokkai",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題6 情報検索 • Pencarian Informasi",
                    promptId = "Lihat jadwal perpustakaan berikut. Jika Andi datang hari Senin pukul 10:00, apakah perpustakaan buka?",
                    japanesePrompt = "【としょかんの　じかん】\n火ようび〜土ようび：9:00〜19:00\n日ようび：10:00〜17:00\nやすみ：月ようび・しゅくじつ",
                    options = listOf(
                        "Tutup, karena hari Senin libur",
                        "Buka sampai jam 19:00",
                        "Buka mulai jam 10:00",
                        "Hanya buka setengah hari"
                    ),
                    correctIndex = 0,
                    explanationId = "やすみ：月ようび・しゅくじつ = Perpustakaan tutup setiap hari Senin dan hari libur nasional."
                ),
                ExamQuestion(
                    id = "n5_9",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題1 課題理解 • Pemahaman Tugas",
                    promptId = "Putar audio! Apa yang akan dilakukan murid laki-laki itu SEKARANG?",
                    japanesePrompt = "おとこの　がくせいは　まず　なにを　しますか。",
                    audioScriptJp = "先生：あしたのテストのまえに、きょうは教科書の二十ページを読んでください。そのあとで、ノートに漢字を十回書きましょう。",
                    options = listOf(
                        "Membaca buku teks halaman 20",
                        "Menulis Kanji 10 kali terlebih dulu",
                        "Mengerjakan tes hari ini",
                        "Pulang ke rumah"
                    ),
                    correctIndex = 0,
                    explanationId = "Guru berkata: 教科書の二十ページを読んでください (Baca halaman 20 dulu), そのあとで (baru setelah itu) menulis Kanji."
                ),
                ExamQuestion(
                    id = "n5_10",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題2 ポイント理解 • Pemahaman Poin",
                    promptId = "Putar audio! Di mana buku bahasa Jepang itu ditemukan?",
                    japanesePrompt = "にほんごの　ほんは　どこに　ありましたか。",
                    audioScriptJp = "あ、わたしの日本語の本がない！かばんの中にもありません。あっ、つくえの上にありました。",
                    options = listOf("Di dalam tas", "Di atas meja", "Di bawah kursi", "Di sekolah"),
                    correctIndex = 1,
                    explanationId = "つくえの上にありました = Ada di atas meja (tsukue no ue)."
                ),
                ExamQuestion(
                    id = "n5_11",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題3 発話表現 • Ungkapan Situasi",
                    promptId = "Putar audio situasi berikut! Apa yang tepat Anda ucapkan?",
                    japanesePrompt = "レストランで　みずが　ほしいです。てんいんに　なんと　いいますか。",
                    audioScriptJp = "レストランで水を飲みたいです。店の人に何と言いますか。",
                    options = listOf(
                        "すみません、おみずを　ください。",
                        "すみません、おみずを　あげます。",
                        "すみません、おみずを　どうぞ。",
                        "すみません、おみずは　いりません。"
                    ),
                    correctIndex = 0,
                    explanationId = "Untuk meminta air kepada pelayan restoran, ucapkan すみません、おみずをください (Permisi, minta air)."
                ),
                ExamQuestion(
                    id = "n5_12",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題4 即時応答 • Respon Cepat",
                    promptId = "Putar audio sapaan berikut dan pilih balasan yang paling natural!",
                    japanesePrompt = "ぶんを　きいて、いちばん　いい　へんじを　えらんでください。",
                    audioScriptJp = "あ、雨がふってきましたね。かさを持っていますか。",
                    options = listOf(
                        "いいえ、持っていません。",
                        "はい、雨がすきです。",
                        "ええ、きのう買いましたよ。いい天気ですね。",
                        "いいえ、あした行きます。"
                    ),
                    correctIndex = 0,
                    explanationId = "Pertanyaannya かさを持っていますか (Apakah membawa payung?). Jawaban paling tepat: いいえ、持っていません (Tidak, tidak membawa)."
                )
            )
        ),

        // ============================================================
        // JLPT N4 (Lulus >= 90/180 | Min: Lang+Read 38/120, Choukai 19/60 | CEFR A2)
        // ============================================================
        ExamBlueprint(
            examType = "JLPT_N4",
            title = "Simulasi Resmi JLPT N4",
            shortBadge = "JLPT N4",
            description = "Kisi-kisi resmi JLPT N4: Kanji, Hyoki, Konteks, Sinonim, Pemakaian Kata, Bunpou (termasuk ★ & Teks), Dokkai, dan 4 Mondai Choukai.",
            durationMinutes = 25,
            maxScore = 180,
            passingScore = 90,
            categoryGroup = "JLPT",
            officialBlueprintNote = "Skor 0–180 • Lulus ≥ 90 (Min. Bahasa+Baca 38/120, Choukai 19/60) • CEFR A2",
            sectionRules = n5n4SectionRules,
            officialAudioPlayLimit = 1,
            questions = listOf(
                ExamQuestion(
                    id = "n4_1",
                    section = "Moji-Goi",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題1 漢字読み • Cara Baca Kanji",
                    promptId = "Pilih cara baca yang benar untuk Kanji bertanda kurung:",
                    japanesePrompt = "来月、国へ帰る【予定】です。",
                    options = listOf("よてい", "よやく", "じゅんび", "けいかく"),
                    correctIndex = 0,
                    explanationId = "予定 dibaca よてい (yotei = rencana/jadwal yang sudah ditetapkan)."
                ),
                ExamQuestion(
                    id = "n4_2",
                    section = "Moji-Goi",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題2 表記 • Penulisan Kanji",
                    promptId = "Pilih penulisan Kanji yang tepat untuk kata bertanda kurung:",
                    japanesePrompt = "この　もんだいの　【こたえ】を　おしえて　ください。",
                    options = listOf("答え", "問え", "題え", "合え"),
                    correctIndex = 0,
                    explanationId = "こたえ (jawaban) ditulis 答え (dari kata kerja 答える)."
                ),
                ExamQuestion(
                    id = "n4_3",
                    section = "Moji-Goi",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題4 言い換え類義 • Persamaan Makna",
                    promptId = "Pilih kalimat yang artinya paling dekat dengan kata bertanda kurung:",
                    japanesePrompt = "パーティーの　【したく】を　しています。",
                    options = listOf("じゅんび", "へんじ", "しょうかい", "あんない"),
                    correctIndex = 0,
                    explanationId = "支度 (したく / persiapan) bersinonim erat dengan 準備 (じゅんび)."
                ),
                ExamQuestion(
                    id = "n4_4",
                    section = "Moji-Goi",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題5 用法 • Pemakaian Kata",
                    promptId = "Pilih kalimat yang menggunakan kata 「きびしい」 secara TEPAT:",
                    japanesePrompt = "「きびしい」の　つかい方として　いちばん　いいものは　どれですか。",
                    options = listOf(
                        "うちの会社のルールはとてもきびしいです。",
                        "このラーメンはあじがきびしいです。",
                        "きょうはみちがきびしいです。",
                        "あたらしいくつがきびしいです。"
                    ),
                    correctIndex = 0,
                    explanationId = "厳しい (きびしい) dipakai untuk aturan ketat, guru tegas, atau cuaca ekstrem. Untuk rasa pedas dipakai からい, jalan macet こんでいる."
                ),
                ExamQuestion(
                    id = "n4_5",
                    section = "Bunpou",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題1 文法形式 • Pola Tata Bahasa",
                    promptId = "Pilih pola kalimat tujuan yang paling tepat:",
                    japanesePrompt = "日本語が　上手になる（　　　）、毎日ニュースを聞いています。",
                    options = listOf("ように", "ために", "そうに", "みたいに"),
                    correctIndex = 0,
                    explanationId = "ように dipakai dengan kata kerja potensial/perubahan keadaan seperti 上手になる (agar menjadi mahir)."
                ),
                ExamQuestion(
                    id = "n4_6",
                    section = "Bunpou",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題2 文の組み立て ★ • Susun Kalimat",
                    promptId = "Susun keempat potongan kalimat agar benar, lalu pilih kata di posisi ★:",
                    japanesePrompt = "日本語の　＿＿＿　＿＿＿　★　＿＿＿　なりました。",
                    options = listOf("ように", "読める", "新聞が", "少しずつ"),
                    correctIndex = 1,
                    explanationId = "Urutan benar: 日本語の [新聞が] [少しずつ] [★ 読める] [ように] なりました (Sedikit demi sedikit mulai bisa membaca koran Jepang)."
                ),
                ExamQuestion(
                    id = "n4_7",
                    section = "Dokkai",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題4 内容理解（短文）• Bacaan Pendek",
                    promptId = "Baca pengumuman sekolah berikut. Mengapa kelas hari Rabu dipindahkan?",
                    japanesePrompt = "学生のみなさんへ\n水曜日の授業は、201教室のエアコンが故障したため、3階の会議室で行います。時間は変わりません。",
                    options = listOf(
                        "Karena guru sedang sakit",
                        "Karena AC ruang 201 rusak",
                        "Karena ada rapat mendadak",
                        "Karena jadwal jam pelajaran berubah"
                    ),
                    correctIndex = 1,
                    explanationId = "エアコンが故障したため = Karena AC rusak (koshou shita tame). Waktu pelajaran tetap (時間は変わりません)."
                ),
                ExamQuestion(
                    id = "n4_8",
                    section = "Dokkai",
                    scoringGroup = "LANG_READ",
                    subTypeLabel = "問題6 情報検索 • Pencarian Informasi",
                    promptId = "Baca info kursus bahasa berikut. Jika Rina hanya bisa datang di akhir pekan dan ingin biaya di bawah 3.000 yen, kelas mana yang cocok?",
                    japanesePrompt = "【にほんごクラス案内】\nAクラス：火・木 19:00〜20:30（月2,000円）\nBクラス：土 10:00〜12:00（月2,500円）\nCクラス：日 14:00〜16:00（月4,000円）",
                    options = listOf("Aクラス", "Bクラス", "Cクラス", "Tidak ada yang cocok"),
                    correctIndex = 1,
                    explanationId = "Bクラス dilaksanakan hari Sabtu (土) dengan biaya 2.500 yen (di bawah 3.000 yen)."
                ),
                ExamQuestion(
                    id = "n4_9",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題1 課題理解 • Pemahaman Tugas",
                    promptId = "Putar audio! Apa yang akan dilakukan pria itu segera setelah percakapan ini?",
                    japanesePrompt = "男の人は　これから　まず　何をしますか。",
                    audioScriptJp = "女：田中さん、資料のコピーは終わりましたか。男：あ、すみません、紙がなくなってしまったので、今すぐ新しい紙を取ってきます。コピーはそれからします。",
                    options = listOf(
                        "Langsung pulang ke rumah",
                        "Mengambil kertas baru terlebih dahulu",
                        "Menghubungi klien lewat telepon",
                        "Menyerahkan dokumen sekarang juga"
                    ),
                    correctIndex = 1,
                    explanationId = "今すぐ新しい紙を取ってきます (Segera mengambil kertas baru) lalu baru memfotokopi."
                ),
                ExamQuestion(
                    id = "n4_10",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題2 ポイント理解 • Pemahaman Poin",
                    promptId = "Putar audio! Mengapa wanita itu tidak ikut makan malam bersama?",
                    japanesePrompt = "女の人は　どうして　ばんごはんに　行けませんか。",
                    audioScriptJp = "男：今晩、みんなで駅前のお店へ食べに行くんですが、一緒にどうですか。女：いいですね、行きたいんですが、今日は夜七時から歯医者の予約があるんです。",
                    options = listOf(
                        "Karena sedang lembur di kantor",
                        "Karena ada janji dokter gigi jam 7 malam",
                        "Karena tidak enak badan",
                        "Karena sudah makan sebelumnya"
                    ),
                    correctIndex = 1,
                    explanationId = "夜七時から歯医者の予約があるんです = Ada janji ke dokter gigi (haisha) pukul 19:00."
                ),
                ExamQuestion(
                    id = "n4_11",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題3 発話表現 • Ungkapan Situasi",
                    promptId = "Putar audio situasi! Apa ungkapan sopan yang tepat?",
                    japanesePrompt = "電車のせきを　おとしよりに　ゆずりたいです。何と言いますか。",
                    audioScriptJp = "電車の中で、お年寄りが立っています。席をゆずりたいとき、何と言いますか。",
                    options = listOf(
                        "よろしければ、こちらにどうぞ。",
                        "すわらないでください。",
                        "そこに立っていてください。",
                        "わたしはおりません。"
                    ),
                    correctIndex = 0,
                    explanationId = "よろしければ、こちらにどうぞ = Jika berkenan, silakan duduk di sini."
                ),
                ExamQuestion(
                    id = "n4_12",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題4 即時応答 • Respon Cepat",
                    promptId = "Putar audio! Pilih balasan yang paling alami untuk ucapan rekan berikut:",
                    japanesePrompt = "文を聞いて、いちばんいい返事を選んでください。",
                    audioScriptJp = "重そうな荷物ですね。持ちましょうか。",
                    options = listOf(
                        "すみません、ありがとうございます。助かります。",
                        "はい、どうぞ持ってくださいませんか。",
                        "いいえ、とても重いですよ。",
                        "こちらこそ、おめでとうございます。"
                    ),
                    correctIndex = 0,
                    explanationId = "Saat seseorang menawarkan bantuan (持ちましょうか), balas dengan ucapan terima kasih: すみません、ありがとうございます。助かります (Terima kasih banyak, sangat terbantu)."
                )
            )
        ),

        // ============================================================
        // JLPT N3 (Lulus >= 95/180 | Min: 19/60 tiap seksi | CEFR A2: 95-103, B1: 104-180)
        // ============================================================
        ExamBlueprint(
            examType = "JLPT_N3",
            title = "Simulasi Resmi JLPT N3",
            shortBadge = "JLPT N3",
            description = "Kisi-kisi resmi JLPT N3 (3 seksi 60/60/60): Moji-Goi, Bunpou (★ & Teks), Dokkai, dan Choukai (Kadai, Pointo, Gaiyou, Sokuji).",
            durationMinutes = 30,
            maxScore = 180,
            passingScore = 95,
            categoryGroup = "JLPT",
            officialBlueprintNote = "Skor 0–180 • Lulus ≥ 95 (Min. 19/60 di 3 seksi) • CEFR A2 (95–103) / B1 (≥104)",
            sectionRules = n3n1SectionRules,
            officialAudioPlayLimit = 1,
            questions = listOf(
                ExamQuestion(
                    id = "n3_1",
                    section = "Moji-Goi",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題1 漢字読み • Cara Baca Kanji",
                    promptId = "Pilih cara baca yang benar untuk Kanji bertanda kurung:",
                    japanesePrompt = "この仕事には大きな【責任】があります。",
                    options = listOf("せきにん", "けいけん", "かくにん", "かんしん"),
                    correctIndex = 0,
                    explanationId = "責任 dibaca せきにん (sekinin = tanggung jawab)."
                ),
                ExamQuestion(
                    id = "n3_2",
                    section = "Moji-Goi",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題3 文脈規定 • Kosakata Konteks",
                    promptId = "Pilih kata yang paling tepat untuk mengisi bagian kosong:",
                    japanesePrompt = "電車が遅れたので、約束の時間に（　　　）しまった。",
                    options = listOf("おくれて", "まにあって", "つづいて", "あわてて"),
                    correctIndex = 0,
                    explanationId = "Karena kereta terlambat, jadi terlambat pada waktu janji -> 約束の時間に遅れてしまった."
                ),
                ExamQuestion(
                    id = "n3_3",
                    section = "Moji-Goi",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題5 用法 • Pemakaian Kata",
                    promptId = "Pilih kalimat yang memakai kata 「めったに」 secara benar:",
                    japanesePrompt = "「めったに」の使い方として最もよいものはどれですか。",
                    options = listOf(
                        "この辺りは冬でもめったに雪が降らない。",
                        "彼はめったに毎日ジョギングをしている。",
                        "めったに雨が降ってきたので傘を買った。",
                        "あしたはめったに晴れるでしょう。"
                    ),
                    correctIndex = 0,
                    explanationId = "めったに (jarang sekali) WAJIB diikuti bentuk negatif (〜ない)."
                ),
                ExamQuestion(
                    id = "n3_4",
                    section = "Bunpou",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題1 文法形式 • Pola Tata Bahasa",
                    promptId = "Lengkapi kalimat sebab-akibat bernuansa syukur berikut:",
                    japanesePrompt = "先輩がていねいに教えてくれた（　　　）、仕事に早く慣れました。",
                    options = listOf("おかげで", "せいで", "くせに", "わりに"),
                    correctIndex = 0,
                    explanationId = "〜おかげで digunakan untuk hasil positif/rasa terima kasih (berkat bimbingan senior). せいで untuk hasil negatif."
                ),
                ExamQuestion(
                    id = "n3_5",
                    section = "Bunpou",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題2 文の組み立て ★ • Susun Kalimat",
                    promptId = "Urutkan keempat potongan kalimat agar benar, lalu pilih bagian untuk posisi ★:",
                    japanesePrompt = "この　＿＿＿　＿＿＿　★　＿＿＿　います。",
                    options = listOf("知られて", "レストランは", "ことで", "安くておいしい"),
                    correctIndex = 2,
                    explanationId = "Urutan benar: この [レストランは] [安くておいしい] [★ ことで] [知られて] います (Restoran ini dikenal murah dan lezat)."
                ),
                ExamQuestion(
                    id = "n3_6",
                    section = "Bunpou",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題3 文章の文法 • Tata Bahasa Teks",
                    promptId = "Pilih kata penghubung yang paling sesuai dengan alur paragraf:",
                    japanesePrompt = "日本に来たばかりのころは、敬語が全然分かりませんでした。（　　　）、職場の人の話し方をまねしているうちに、少しずつ使えるようになりました。",
                    options = listOf("しかし", "つまり", "たとえば", "なぜなら"),
                    correctIndex = 0,
                    explanationId = "Kalimat pertama menyatakan dulu tidak paham sama sekali, kalimat kedua kontras menjadi bisa -> しかし (namun)."
                ),
                ExamQuestion(
                    id = "n3_7",
                    section = "Dokkai",
                    scoringGroup = "READ",
                    subTypeLabel = "問題4 内容理解（短文）• Bacaan Pendek",
                    promptId = "Apa inti pesan yang paling ditekankan penulis dalam paragraf berikut?",
                    japanesePrompt = "語学の勉強で大切なのは、一日だけ長時間勉強することではなく、たとえ十分でも毎日続けることだ。少しずつでも習慣にすれば、必ず力がついていく。",
                    options = listOf(
                        "Belajar 10 jam sekali duduk jauh lebih efektif",
                        "Konsistensi belajar setiap hari meski singkat jauh lebih penting",
                        "Belajar bahasa hanya perlu di akhir pekan",
                        "Menghafal kamus adalah satu-satunya cara"
                    ),
                    correctIndex = 1,
                    explanationId = "たとえ十分でも毎日続けることだ = Yang terpenting adalah meneruskan setiap hari meski hanya 10 menit."
                ),
                ExamQuestion(
                    id = "n3_8",
                    section = "Dokkai",
                    scoringGroup = "READ",
                    subTypeLabel = "問題7 情報検索 • Pencarian Informasi",
                    promptId = "Baca pemberitahuan layanan pengiriman paket berikut. Jika ingin paket tiba hari ini juga, batas terakhir permohonan adalah:",
                    japanesePrompt = "【当日配達サービスのご案内】\n・午前11時までのご依頼：当日中にお届け\n・午前11時以降のご依頼：翌日のお届け\n※日曜・祝日は当日配達をお休みします。",
                    options = listOf(
                        "Sebelum pukul 11:00 pagi (kecuali Minggu & hari libur)",
                        "Setelah pukul 11:00 siang setiap hari",
                        "Kapan saja termasuk hari Minggu",
                        "Sehari sebelumnya pukul 17:00"
                    ),
                    correctIndex = 0,
                    explanationId = "午前11時までのご依頼 = Permohonan hingga pukul 11:00 pagi (dengan catatan Minggu & hari libur tidak tersedia)."
                ),
                ExamQuestion(
                    id = "n3_9",
                    section = "Dokkai",
                    scoringGroup = "READ",
                    subTypeLabel = "問題5 内容理解（中文）• Bacaan Menengah",
                    promptId = "Mengapa penulis mulai membawa botol minum sendiri ke kantor?",
                    japanesePrompt = "以前は毎日コンビニでペットボトルのお茶を買っていたが、先月からマイボトルを持っていくことにした。最初は洗うのが面倒だと思っていたが、月に三千円以上節約できるし、ゴミも減らせるので続けてよかったと感じている。",
                    options = listOf(
                        "Karena konbini di dekat kantornya tutup",
                        "Untuk menghemat pengeluaran sekaligus mengurangi sampah botol plastik",
                        "Karena dilarang minum teh oleh atasannya",
                        "Karena lupa membawa dompet setiap hari"
                    ),
                    correctIndex = 1,
                    explanationId = "月に三千円以上節約できるし、ゴミも減らせる = Bisa berhemat lebih dari 3.000 yen/bulan dan mengurangi sampah."
                ),
                ExamQuestion(
                    id = "n3_10",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題1 課題理解 • Pemahaman Tugas",
                    promptId = "Putar audio rapat kantor! Kapan rapat akhirnya akan dilaksanakan?",
                    japanesePrompt = "会議はいつ行われることになりましたか。",
                    audioScriptJp = "部長が急な出張になったため、明日の午後二時からの会議は、来週の月曜日の同じ時間に延期することになりました。資料は金曜日までにメールで送ってください。",
                    options = listOf(
                        "Dibatalkan selamanya",
                        "Senin minggu depan pukul 14:00",
                        "Besok pukul 14:00 tanpa perubahan",
                        "Jumat sore pukul 14:00"
                    ),
                    correctIndex = 1,
                    explanationId = "来週の月曜日の同じ時間に延期 = Ditunda ke hari Senin minggu depan pada jam yang sama (14:00)."
                ),
                ExamQuestion(
                    id = "n3_11",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題3 概要理解 • Pemahaman Garis Besar",
                    promptId = "Putar audio pengumuman toko! Apa topik utama pengumuman ini?",
                    japanesePrompt = "お店の人は何について話していますか。",
                    audioScriptJp = "本日もご来店ありがとうございます。当スーパーでは環境保護のため、来月からレジ袋を有料化いたします。お買い物の際は、ぜひエコバッグをご持参ください。",
                    options = listOf(
                        "Diskon besar-besaran akhir pekan",
                        "Kebijakan kantong plastik berbayar mulai bulan depan",
                        "Perubahan jam buka supermarket",
                        "Penutupan area parkir pelanggan"
                    ),
                    correctIndex = 1,
                    explanationId = "来月からレジ袋を有料化いたします = Mulai bulan depan kantong plastik kasir menjadi berbayar."
                ),
                ExamQuestion(
                    id = "n3_12",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題5 即時応答 • Respon Cepat",
                    promptId = "Putar audio dan pilih respon paling tepat!",
                    japanesePrompt = "文を聞いて、最も適当な返事を選んでください。",
                    audioScriptJp = "あれ、佐藤さん、今日はやけに元気がないね。何かあったの？",
                    options = listOf(
                        "ううん、きのうちょっと寝不足でね。",
                        "はい、とても元気ですよ。昨日はありがとうございました。",
                        "いいえ、何もありませんでしたから、行きます。",
                        "そうですね、また明日会いましょう。"
                    ),
                    correctIndex = 0,
                    explanationId = "Ditanya 'Kenapa tampak lesu, ada apa?', balasan paling natural adalah ううん、きのうちょっと寝不足でね (Nggak kok, cuma kurang tidur semalam)."
                )
            )
        ),

        // ============================================================
        // JLPT N2 (Lulus >= 90/180 | Min: 19/60 tiap seksi | CEFR B1: 90-111, B2: 112-180)
        // ============================================================
        ExamBlueprint(
            examType = "JLPT_N2",
            title = "Simulasi Resmi JLPT N2",
            shortBadge = "JLPT N2",
            description = "Kisi-kisi resmi JLPT N2 (3 seksi 60/60/60): Kanji, Gokeisei, Konteks, Sinonim, Pemakaian, Bunpou (★ & Teks), Dokkai, dan Choukai Bisnis.",
            durationMinutes = 30,
            maxScore = 180,
            passingScore = 90,
            categoryGroup = "JLPT",
            officialBlueprintNote = "Skor 0–180 • Lulus ≥ 90 (Min. 19/60 di 3 seksi) • CEFR B1 (90–111) / B2 (≥112)",
            sectionRules = n3n1SectionRules,
            officialAudioPlayLimit = 1,
            questions = listOf(
                ExamQuestion(
                    id = "n2_1",
                    section = "Moji-Goi",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題1 漢字読み • Cara Baca Kanji",
                    promptId = "Pilih cara baca yang benar untuk kata berkanji berikut:",
                    japanesePrompt = "新しい企画の【概要】を説明する。",
                    options = listOf("がいよう", "けいよう", "かいよう", "たいよう"),
                    correctIndex = 0,
                    explanationId = "概要 dibaca がいよう (gaiyou = ringkasan/garis besar)."
                ),
                ExamQuestion(
                    id = "n2_2",
                    section = "Moji-Goi",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題3 語形成 • Pembentukan Kata",
                    promptId = "Pilih imbuhan (setsuji) yang paling tepat untuk melengkapi kata majemuk bisnis ini:",
                    japanesePrompt = "今年の売上目標は、ほぼ達成（　　　）見込みだ。",
                    options = listOf("できそうな", "しがちな", "っぽい", "げな"),
                    correctIndex = 0,
                    explanationId = "達成できそうな見込みだ = prospeknya hampir pasti bisa tercapai."
                ),
                ExamQuestion(
                    id = "n2_3",
                    section = "Moji-Goi",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題4 文脈規定 • Kosakata Konteks",
                    promptId = "Pilih kosakata bisnis yang paling sesuai:",
                    japanesePrompt = "作業のムダを減らし、生産の（　　　）を上げる。",
                    options = listOf("効率 (こうりつ)", "確率 (かくりつ)", "規律 (きりつ)", "独立 (どくりつ)"),
                    correctIndex = 0,
                    explanationId = "効率を上げる (kouritsu o ageru) = meningkatkan efisiensi kerja/produksi."
                ),
                ExamQuestion(
                    id = "n2_4",
                    section = "Bunpou",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題7 文法形式 • Pola Tata Bahasa",
                    promptId = "Pilih pola kalimat N2 yang tepat:",
                    japanesePrompt = "人口の減少（　　　）、地方の過疎化が進んでいる。",
                    options = listOf("に伴って", "に限って", "に反して", "にもかかわらず"),
                    correctIndex = 0,
                    explanationId = "〜に伴って (seiring dengan) menyatakan dua perubahan yang berjalan beriringan."
                ),
                ExamQuestion(
                    id = "n2_5",
                    section = "Bunpou",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題8 文の組み立て ★ • Susun Kalimat",
                    promptId = "Urutkan keempat potongan kalimat agar benar, lalu pilih bagian di posisi ★:",
                    japanesePrompt = "今回の企画は　＿＿＿　＿＿＿　★　＿＿＿　ことになった。",
                    options = listOf("話し合った", "延期する", "末に", "メンバー全員で"),
                    correctIndex = 2,
                    explanationId = "Urutan benar: 今回の企画は [メンバー全員で] [話し合った] [★ 末に] [延期する] ことになった (Setelah seluruh anggota berdiskusi panjang, diputuskan untuk menunda proyek ini)."
                ),
                ExamQuestion(
                    id = "n2_6",
                    section = "Bunpou",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題9 文章の文法 • Tata Bahasa Teks",
                    promptId = "Pilih bentuk akhir kalimat yang paling tepat secara kontekstual:",
                    japanesePrompt = "今回の発送ミスは、二重チェックを省いたことが原因である（　　　）。再発防止のため手順を見直す必要がある。",
                    options = listOf("に違いない", "わけがない", "ことはない", "どころではない"),
                    correctIndex = 0,
                    explanationId = "〜に違いない = pasti / tidak salah lagi disebabkan penghapusan pengecekan ganda."
                ),
                ExamQuestion(
                    id = "n2_7",
                    section = "Dokkai",
                    scoringGroup = "READ",
                    subTypeLabel = "問題10 内容理解（短文）• Bacaan Pendek",
                    promptId = "Apa pandangan utama penulis mengenai penerapan teknologi AI di kantor?",
                    japanesePrompt = "新技術の導入によって業務は大幅に効率化されるが、最終的に判断を下すのは人間であり、ツールを使いこなす側の倫理観と判断力がこれまで以上に問われている。",
                    options = listOf(
                        "Teknologi harus dilarang demi menjaga pekerjaan",
                        "Efisiensi meningkat, namun keputusan akhir dan etika manusia justru makin krusial",
                        "Manusia tidak lagi dibutuhkan untuk mengambil keputusan",
                        "Biaya implementasi selalu lebih besar daripada manfaatnya"
                    ),
                    correctIndex = 1,
                    explanationId = "最終的に判断を下すのは人間 = Pengambil keputusan akhir tetap manusia, sehingga etika & daya nilai manusia semakin diuji."
                ),
                ExamQuestion(
                    id = "n2_8",
                    section = "Dokkai",
                    scoringGroup = "READ",
                    subTypeLabel = "問題12 統合理解 • Pemahaman Terpadu",
                    promptId = "Bandingkan pendapat A dan B tentang kerja jarak jauh (テレワーク). Di poin mana keduanya SEPAKAT?",
                    japanesePrompt = "【Aの意見】テレワークは通勤時間を削減できる点が大きな利点だが、雑談が減り新人の育成が難しくなる。\n【Bの意見】満員電車のストレスがなくなり集中できる一方、部署を超えた連携が弱まりやすいのが課題だ。",
                    options = listOf(
                        "Keduanya sepakat telework mengurangi beban perjalanan, tetapi menyulitkan komunikasi/kolaborasi",
                        "Keduanya menolak telework secara total",
                        "Keduanya sepakat telework mempermudah pelatihan pegawai baru",
                        "Keduanya menilai telework memperpanjang waktu tempuh"
                    ),
                    correctIndex = 0,
                    explanationId = "A & B sama-sama mengakui manfaat tidak perlu komuter (通勤時間削減 / 満員電車ストレス減), namun sama-sama menyoroti tantangan komunikasi (雑談減 / 連携弱まり)."
                ),
                ExamQuestion(
                    id = "n2_9",
                    section = "Dokkai",
                    scoringGroup = "READ",
                    subTypeLabel = "問題14 情報検索 • Pencarian Informasi",
                    promptId = "Lihat syarat pengajuan subsidi pelatihan berikut. Siapa yang BERHAK mendaftar?",
                    japanesePrompt = "【資格取得支援制度】\n対象：勤続1年以上の正社員・契約社員（アルバイト除く）\n条件：合格後30日以内に領収書と合格証の写しを人事部へ提出すること。",
                    options = listOf(
                        "Karyawan kontrak yang sudah bekerja 1,5 tahun dan lulus ujian minggu lalu",
                        "Karyawan paruh waktu (arubaito) dengan masa kerja 3 tahun",
                        "Karyawan tetap baru yang baru bekerja 4 bulan",
                        "Karyawan yang menyerahkan bukti kelulusan 60 hari setelah lulus"
                    ),
                    correctIndex = 0,
                    explanationId = "Syaratnya: karyawan tetap/kontrak (bukan arubaito) masa kerja ≥ 1 tahun, dan melapor dalam 30 hari setelah lulus."
                ),
                ExamQuestion(
                    id = "n2_10",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題1 課題理解 • Pemahaman Tugas",
                    promptId = "Putar audio percakapan kantor! Revisi apa yang diminta atasan pada proposal?",
                    japanesePrompt = "部下は提案書をどのように直しますか。",
                    audioScriptJp = "上司：この提案書、データは充実していますが、結論が少し見えにくいですね。最初に要点を三つにまとめてから詳細を書いたほうが説得力が増しますよ。グラフはそのままで大丈夫です。",
                    options = listOf(
                        "Menghapus seluruh data dan grafik",
                        "Merangkum 3 poin utama di bagian awal sebelum detail",
                        "Mengganti topik proposal seluruhnya",
                        "Langsung mengirim tanpa revisi"
                    ),
                    correctIndex = 1,
                    explanationId = "最初に要点を三つにまとめてから詳細を書いたほうが = Merangkum 3 poin utama di awal, sedangkan grafik dibiarkan (そのまま)."
                ),
                ExamQuestion(
                    id = "n2_11",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題3 概要理解 • Pemahaman Garis Besar",
                    promptId = "Putar audio wawancara! Apa alasan utama narasumber sukses mengembangkan produk lokalnya?",
                    japanesePrompt = "社長が最も重要だと述べている成功の理由は何ですか。",
                    audioScriptJp = "最初は値段を下げて売ろうとしましたが、うまくいきませんでした。そこで、地域の農家と直接協力し、素材の新鮮さと生産者の思いを伝える戦略に切り替えたところ、ファンが急増したのです。",
                    options = listOf(
                        "Menurunkan harga jual serendah mungkin",
                        "Bekerja sama langsung dengan petani lokal & menonjolkan kesegaran bahan",
                        "Menghentikan penjualan di dalam negeri",
                        "Mengurangi jumlah variasi produk secara drastis"
                    ),
                    correctIndex = 1,
                    explanationId = "Strategi banting harga gagal; kunci suksesnya adalah kerja sama langsung dengan petani lokal & cerita kesegaran bahan."
                ),
                ExamQuestion(
                    id = "n2_12",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題4 即時応答 • Respon Cepat",
                    promptId = "Putar audio percakapan kerja! Pilih respon paling tepat dan sopan:",
                    japanesePrompt = "文を聞いて、最も適当な返事を選んでください。",
                    audioScriptJp = "あ、木村さん、急で悪いんだけど、今日の午後の打ち合わせ、代わりに出てもらえないかな。",
                    options = listOf(
                        "承知いたしました。資料を共有していただけますか。",
                        "いいえ、こちらこそありがとうございました。",
                        "申し訳ありません、もう終わってしまいました。",
                        "それはよかったですね。お疲れ様でした。"
                    ),
                    correctIndex = 0,
                    explanationId = "Saat atasan/senior meminta menggantikan rapat mendadak, respon profesional: 承知いたしました。資料を共有していただけますか (Baik, saya siap. Boleh dibagikan materinya?)."
                )
            )
        ),

        // ============================================================
        // JLPT N1 (Lulus >= 100/180 | Min: 19/60 tiap seksi | CEFR B2: 100-141, C1: 142-180)
        // ============================================================
        ExamBlueprint(
            examType = "JLPT_N1",
            title = "Simulasi Resmi JLPT N1",
            shortBadge = "JLPT N1",
            description = "Kisi-kisi resmi JLPT N1 (3 seksi 60/60/60): Kanji lanjut, Konteks, Sinonim, Pemakaian, Bunpou sastra/formal (★ & Teks), Esai Kritis, dan Choukai Cepat.",
            durationMinutes = 35,
            maxScore = 180,
            passingScore = 100,
            categoryGroup = "JLPT",
            officialBlueprintNote = "Skor 0–180 • Lulus ≥ 100 (Min. 19/60 di 3 seksi) • CEFR B2 (100–141) / C1 (≥142)",
            sectionRules = n3n1SectionRules,
            officialAudioPlayLimit = 1,
            questions = listOf(
                ExamQuestion(
                    id = "n1_1",
                    section = "Moji-Goi",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題1 漢字読み • Cara Baca Kanji",
                    promptId = "Pilih cara baca yang benar untuk Kanji tingkat N1 berikut:",
                    japanesePrompt = "関係者の証言は【曖昧】な点が多かった。",
                    options = listOf("あいまい", "めいかく", "しんちょう", "けんちょ"),
                    correctIndex = 0,
                    explanationId = "曖昧 dibaca あいまい (aimai = samar-samar / ambigu)."
                ),
                ExamQuestion(
                    id = "n1_2",
                    section = "Moji-Goi",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題3 言い換え類義 • Persamaan Makna",
                    promptId = "Pilih kata yang paling dekat maknanya dengan kata bertanda kurung:",
                    japanesePrompt = "その計画は資金不足のため【頓挫】した。",
                    options = listOf("行き詰まった", "加速した", "承認された", "延長された"),
                    correctIndex = 0,
                    explanationId = "頓挫する (とんざする = kandas/macet di tengah jalan) bersinonim dengan 行き詰まる (buntu/terhenti)."
                ),
                ExamQuestion(
                    id = "n1_3",
                    section = "Moji-Goi",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題4 用法 • Pemakaian Kata",
                    promptId = "Pilih kalimat yang menggunakan kata 「顕著（けんちょ）」 secara TEPAT:",
                    japanesePrompt = "「顕著」の使い方として最もよいものはどれですか。",
                    options = listOf(
                        "近年、地方から都市部への人口流出が顕著になっている。",
                        "彼はとても顕著な性格で誰とでもすぐ仲良くなる。",
                        "この料理は塩味が顕著でおいしい。",
                        "荷物が顕著に重いので二人で運んだ。"
                    ),
                    correctIndex = 0,
                    explanationId = "顕著 (mencolok/nyata) dipakai untuk fenomena, tren statistik, perbedaan, atau dampak yang tampak jelas."
                ),
                ExamQuestion(
                    id = "n1_4",
                    section = "Bunpou",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題5 文法形式 • Pola Tata Bahasa",
                    promptId = "Pilih pola tata bahasa N1 yang tepat:",
                    japanesePrompt = "度重なる天候不良により、研究チームは計画の縮小（　　　　）。",
                    options = listOf("を余儀なくされた", "をものともせず", "に至ったものの", "にとどまらず"),
                    correctIndex = 0,
                    explanationId = "〜を余儀なくされる = terpaksa harus melakukan sesuatu (pengecilan proyek) karena keadaan di luar kendali."
                ),
                ExamQuestion(
                    id = "n1_5",
                    section = "Bunpou",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題6 文の組み立て ★ • Susun Kalimat",
                    promptId = "Urutkan keempat potongan kalimat agar benar, lalu pilih bagian di posisi ★:",
                    japanesePrompt = "彼女は　＿＿＿　＿＿＿　★　＿＿＿　成し遂げた。",
                    options = listOf("反対を", "研究を", "周囲の", "ものともせず"),
                    correctIndex = 3,
                    explanationId = "Urutan benar: 彼女は [周囲の] [反対を] [★ ものともせず] [研究を] 成し遂げた (Tanpa gentar menghadapi penolakan sekitar, ia berhasil menuntaskan risetnya)."
                ),
                ExamQuestion(
                    id = "n1_6",
                    section = "Bunpou",
                    scoringGroup = "LANG",
                    subTypeLabel = "問題7 文章の文法 • Tata Bahasa Teks",
                    promptId = "Pilih ungkapan N1 yang paling pas untuk aturan tegas berikut:",
                    japanesePrompt = "いかなる事情が（　　　）、顧客の個人情報を社外へ無断で持ち出す行為は厳禁である。",
                    options = listOf("あろうとも", "あるまいに", "ありつつも", "あるかぎり"),
                    correctIndex = 0,
                    explanationId = "いかなる〜があろうとも = bagaimanapun keadaannya / apapun alasannya, tetap dilarang keras."
                ),
                ExamQuestion(
                    id = "n1_7",
                    section = "Dokkai",
                    scoringGroup = "READ",
                    subTypeLabel = "問題8 内容理解（短文）• Esai Pendek",
                    promptId = "Apa kritik utama penulis dalam kutipan esai berikut?",
                    japanesePrompt = "情報へのアクセスが瞬時に可能となった現代において、私たちは「知ること」と「理解すること」を混同しがちである。検索で得た断片をいくら積み重ねても、自らの頭で問い直す思索を経なければ真の知恵には昇華しない。",
                    options = listOf(
                        "Akses informasi modern masih terlalu lambat",
                        "Orang modern sering menyamakan sekadar mengetahui informasi instan dengan pemahaman mendalam",
                        "Mesin pencari internet sama sekali tidak berguna",
                        "Membaca buku cetak sudah tidak relevan lagi"
                    ),
                    correctIndex = 1,
                    explanationId = "「知ること」と「理解すること」を混同しがち = Cenderung mencampuradukkan sekadar tahu dengan benar-benar paham tanpa refleksi (思索)."
                ),
                ExamQuestion(
                    id = "n1_8",
                    section = "Dokkai",
                    scoringGroup = "READ",
                    subTypeLabel = "問題11 主張理解 • Pemahaman Argumen",
                    promptId = "Apa argumen inti penulis mengenai inovasi organisasi?",
                    japanesePrompt = "過去の成功体験は組織に安心感をもたらすが、環境が激変する局面ではそれが最大の足かせとなり得る。真の革新とは、既存の常識を否定する勇気と、失敗を学びの資源として許容する文化から生まれるのだ。",
                    options = listOf(
                        "Pengalaman sukses masa lalu harus selalu dipertahankan tanpa perubahan",
                        "Inovasi lahir dari keberanian menantang kebiasaan lama dan budaya yang memandang kegagalan sebagai pembelajaran",
                        "Kegagalan harus dihukum tegas agar standar mutu terjaga",
                        "Organisasi besar tidak mungkin berinovasi"
                    ),
                    correctIndex = 1,
                    explanationId = "既存の常識を否定する勇気 + 失敗を学びの資源として許容する文化 = Keberanian menantang kebiasaan lama & budaya belajar dari kegagalan."
                ),
                ExamQuestion(
                    id = "n1_9",
                    section = "Dokkai",
                    scoringGroup = "READ",
                    subTypeLabel = "問題13 情報検索 • Analisis Regulasi",
                    promptId = "Berdasarkan ketentuan hibah riset berikut, pengajuan mana yang MEMENUHI SYARAT?",
                    japanesePrompt = "【学術研究助成 応募要項】\n・応募資格：国内の研究機関に所属する40歳未満の研究者（共同研究の場合、代表者が条件を満たすこと）\n・助成上限：年間300万円（最長2年間）\n※他機関から同一テーマで助成を受けている場合は対象外。",
                    options = listOf(
                        "Peneliti usia 35 tahun di universitas Jepang dengan tema baru, anggaran 2,5 juta yen/tahun selama 2 tahun",
                        "Peneliti usia 45 tahun sebagai ketua tim riset bersama",
                        "Peneliti usia 32 tahun yang sudah menerima hibah lembaga lain untuk tema identik",
                        "Peneliti usia 38 tahun dengan pengajuan durasi 4 tahun berturut-turut"
                    ),
                    correctIndex = 0,
                    explanationId = "Memenuhi seluruh syarat: usia < 40 tahun, institusi dalam negeri, anggaran ≤ 3 juta yen/tahun, durasi ≤ 2 tahun, dan bukan tema ganda."
                ),
                ExamQuestion(
                    id = "n1_10",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題3 概要理解 • Wawancara Ahli",
                    promptId = "Putar audio wawancara ekonomi berikut! Faktor apa yang paling ditekankan pakar?",
                    japanesePrompt = "専門家が最も強調している点はどれですか。",
                    audioScriptJp = "短期的な利益を追求するあまり、人材育成への投資を怠る企業が少なくありません。しかし、変化の激しい時代だからこそ、社員の学び直しを支援する組織こそが持続的な競争力を維持できるのです。",
                    options = listOf(
                        "Memangkas anggaran pelatihan demi profit jangka pendek",
                        "Investasi reskilling (学び直し) karyawan sebagai kunci daya saing berkelanjutan",
                        "Mengurangi jumlah karyawan tetap secara drastis",
                        "Fokus hanya pada pasar tradisional tanpa perubahan"
                    ),
                    correctIndex = 1,
                    explanationId = "社員の学び直しを支援する組織こそが持続的な競争力を維持できる = Organisasi yang mendukung pembelajaran ulang karyawan menjaga daya saing jangka panjang."
                ),
                ExamQuestion(
                    id = "n1_11",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題2 ポイント理解 • Pemahaman Poin",
                    promptId = "Putar audio! Mengapa proyek kerja sama antar-perusahaan itu sempat tertunda?",
                    japanesePrompt = "共同プロジェクトが遅れた直接の原因は何ですか。",
                    audioScriptJp = "女：先月の共同プロジェクト、技術的な問題はすぐ解決できたのに、どうして開始が一か月も遅れたんですか。男：実は、両社の法務部間でデータの権利帰属に関する契約条項の調整が長引いてしまってね。",
                    options = listOf(
                        "Karena kendala teknis yang sulit diselesaikan",
                        "Karena negosiasi klausul kontrak hak kepemilikan data antar tim hukum berlarut",
                        "Karena kekurangan anggaran mendadak",
                        "Karena pimpinan proyek mengundurkan diri"
                    ),
                    correctIndex = 1,
                    explanationId = "法務部間でデータの権利帰属に関する契約条項の調整が長引いた = Negosiasi klausul kontrak hak kepemilikan data antar departemen legal memakan waktu lama."
                ),
                ExamQuestion(
                    id = "n1_12",
                    section = "Choukai",
                    scoringGroup = "LISTENING",
                    subTypeLabel = "問題4 即時応答 • Respon Cepat Formal",
                    promptId = "Putar audio! Pilih respon paling tepat secara nuansa bahasa Jepang N1:",
                    japanesePrompt = "文を聞いて、最も適当な返事を選んでください。",
                    audioScriptJp = "今回の展示会、準備期間が短かった割には、なかなかの盛況ぶりだったね。",
                    options = listOf(
                        "ええ、予想を上回る来場者数でほっとしました。",
                        "いいえ、準備期間が長すぎて大変でした。",
                        "そうですね、ほとんど誰も来ませんでしたね。",
                        "申し訳ありません、次はもっと短くします。"
                    ),
                    correctIndex = 0,
                    explanationId = "盛況ぶり (ramai/sukses besar) -> balasan yang tepat: ええ、予想を上回る来場者数でほっとしました (Ya, jumlah pengunjung melebihi ekspektasi, sungguh melegakan)."
                )
            )
        )
    )

    /**
     * Pemetaan referensi CEFR resmi JLPT terbaru (berlaku mulai Desember 2025).
     * Hanya diberikan jika peserta LULUS total & seluruh batas minimum seksi.
     */
    fun evaluateCefrBadge(examType: String, totalScore: Int, passed: Boolean): String? {
        if (!passed) return null
        return when (examType) {
            "JFT_BASIC" -> "CEFR A2 (Standar Visa SSW)"
            "JLPT_N5" -> "CEFR A1"
            "JLPT_N4" -> "CEFR A2"
            "JLPT_N3" -> if (totalScore >= 104) "CEFR B1" else "CEFR A2"
            "JLPT_N2" -> if (totalScore >= 112) "CEFR B2" else "CEFR B1"
            "JLPT_N1" -> if (totalScore >= 142) "CEFR C1" else "CEFR B2"
            else -> null
        }
    }
}
