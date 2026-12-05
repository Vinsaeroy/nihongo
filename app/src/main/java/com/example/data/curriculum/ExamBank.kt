package com.example.data.curriculum

import com.example.data.model.ExamBlueprint
import com.example.data.model.ExamQuestion

object ExamBank {
    val allExams: List<ExamBlueprint> = listOf(
        // 1. JFT-Basic A2
        ExamBlueprint(
            examType = "JFT_BASIC",
            title = "Simulasi Resmi JFT-Basic A2",
            shortBadge = "JFT A2",
            description = "Format 4 bagian CBT resmi (Moji-Goi, Kaiwa, Choukai Audio TTS, Dokkai). Target lulus >= 200/250 poin.",
            durationMinutes = 25,
            maxScore = 250,
            passingScore = 200,
            categoryGroup = "JFT",
            questions = listOf(
                ExamQuestion(
                    id = "jft_q1",
                    section = "Moji & Goi",
                    promptId = "Bagaimana cara membaca Kanji yang bertanda kurung?",
                    japanesePrompt = "この店は午前9時から【営業】しています。",
                    options = listOf("えいぎょう (eigyou)", "べんきょう (benkyou)", "しゅっきん (shukkin)", "やすみ (yasumi)"),
                    correctIndex = 0,
                    explanationId = "営業 dibaca えいぎょう (eigyou) yang berarti beroperasi/buka usaha."
                ),
                ExamQuestion(
                    id = "jft_q2",
                    section = "Moji & Goi",
                    promptId = "Pilih kata yang paling tepat untuk mengisi bagian kosong:",
                    japanesePrompt = "ゴミを出すときは、燃えるゴミと燃えないゴミを（　　　）ください。",
                    options = listOf("わけて", "すてて", "あらって", "はらって"),
                    correctIndex = 0,
                    explanationId = "分ける (wakeru) = memisahkan. Sampah di Jepang wajib dipisahkan (わけてください)."
                ),
                ExamQuestion(
                    id = "jft_q3",
                    section = "Moji & Goi",
                    promptId = "Apa arti papan pengumuman berikut?",
                    japanesePrompt = "【立入禁止】",
                    options = listOf("Dilarang merokok", "Dilarang masuk", "Sedang diperbaiki", "Pintu keluar darurat"),
                    correctIndex = 1,
                    explanationId = "立入禁止 (tachiiri kinshi) berarti Dilarang Masuk. 禁煙 = dilarang merokok."
                ),
                ExamQuestion(
                    id = "jft_q4",
                    section = "Kaiwa & Hyougen",
                    promptId = "Pilih jawaban yang paling natural di konbini:",
                    japanesePrompt = "店員：「お弁当、温めますか。」\n客：「はい、（　　　　）。」",
                    options = listOf("お願いします", "いただきます", "ごちそうさまでした", "おかえりなさい"),
                    correctIndex = 0,
                    explanationId = "Ketika kasir menawarkan menghangatkan bento dan Anda mau, jawab はい、お願いします (Ya, tolong)."
                ),
                ExamQuestion(
                    id = "jft_q5",
                    section = "Kaiwa & Hyougen",
                    promptId = "Rekan kerja menyapa saat Anda hendak pulang lebih dulu. Respon terbaik:",
                    japanesePrompt = "あなた：「お先に失礼します。」\n同僚：「（　　　　）。」",
                    options = listOf("お疲れ様でした", "はじめまして", "いってらっしゃい", "おめでとうございます"),
                    correctIndex = 0,
                    explanationId = "Balasan standar di tempat kerja Jepang untuk お先に失礼します adalah お疲れ様でした (Terima kasih atas kerja kerasnya)."
                ),
                ExamQuestion(
                    id = "jft_q6",
                    section = "Choukai (Audio)",
                    promptId = "Putar audio pengumuman klinik berikut! Hari apa klinik TUTUP?",
                    japanesePrompt = "音声を聞いて、病院の休みの日を選んでください。",
                    audioScriptJp = "こちらはさくらクリニックです。月曜日から金曜日までは午前九時から午後六時まで開いています。土曜日は午前中だけです。日曜日と祝日は休みです。",
                    options = listOf("Senin dan Jumat", "Sabtu pagi", "Minggu dan hari libur nasional", "Rabu dan Minggu"),
                    correctIndex = 2,
                    explanationId = "Audio menyebut: 日曜日と祝日は休みです (Hari Minggu dan hari libur nasional tutup)."
                ),
                ExamQuestion(
                    id = "jft_q7",
                    section = "Choukai (Audio)",
                    promptId = "Putar audio instruksi atasan berikut! Apa yang harus dibawa besok?",
                    japanesePrompt = "明日の研修に何を持って行きますか。",
                    audioScriptJp = "あしたの朝九時に工場の前で集まります。ノートとペンを忘れないでください。ヘルメットはこちらで準備します。",
                    options = listOf("Helm dan sepatu boot", "Buku catatan dan pulpen", "Bekal makan siang", "Kartu asuransi"),
                    correctIndex = 1,
                    explanationId = "Audio menyebut ノートとペンを忘れないでください (Jangan lupa buku catatan dan pulpen). Helm disediakan pabrik."
                ),
                ExamQuestion(
                    id = "jft_q8",
                    section = "Dokkai (Bacaan)",
                    promptId = "Baca memo apartemen ini. Pukul berapa air TIDAK BISA digunakan?",
                    japanesePrompt = "【お知らせ】\n12月10日（木）水道工事のため、午前10時から午後1時まで断水します。洗濯やお風呂はその前に済ませてください。",
                    options = listOf("09:00 – 12:00", "10:00 – 13:00", "13:00 – 16:00", "Sepanjang hari"),
                    correctIndex = 1,
                    explanationId = "午前10時から午後1時まで断水します = Air mati (dansui) dari jam 10 pagi hingga 1 siang (13:00)."
                ),
                ExamQuestion(
                    id = "jft_q9",
                    section = "Dokkai (Bacaan)",
                    promptId = "Baca pesan chat rekan kerja berikut. Apa permintaan Tanaka-san?",
                    japanesePrompt = "田中：「お疲れ様です。明日、少し熱があるので病院に行きたいです。シフトを代わってもらえませんか。」",
                    options = listOf("Mengajak makan bersama besok", "Meminta bertukar shift kerja besok", "Menanyakan alamat rumah sakit", "Meminta dijemput di stasiun"),
                    correctIndex = 1,
                    explanationId = "シフトを代わってもらえませんか = Bisakah Anda menggantikan/bertukar shift dengan saya?"
                ),
                ExamQuestion(
                    id = "jft_q10",
                    section = "Kaiwa & Hyougen",
                    promptId = "Anda tidak mengerti instruksi supervisor yang terlalu cepat. Ucapkan:",
                    japanesePrompt = "上司の説明が早くて分かりませんでした。何と言いますか。",
                    options = listOf(
                        "すみません、もう一度ゆっくり言っていただけますか。",
                        "もういいです、大丈夫です。",
                        "速すぎますよ、やめてください。",
                        "分かりました、気にしないでください。"
                    ),
                    correctIndex = 0,
                    explanationId = "Ungkapan sopan meminta diulang perlahan: すみません、もう一度ゆっくり言っていただけますか。"
                )
            )
        ),

        // 2. SSW Kaigo
        ExamBlueprint(
            examType = "SSW_KAIGO",
            title = "Simulasi SSW Kaigo (介護)",
            shortBadge = "SSW KAIGO",
            description = "Ujian keterampilan & bahasa keperawatan lansia Tokutei Ginou: komunikasi, mobilitas, keselamatan, dan pencegahan infeksi.",
            durationMinutes = 20,
            maxScore = 100,
            passingScore = 70,
            categoryGroup = "SSW",
            questions = listOf(
                ExamQuestion(
                    id = "sk_1",
                    section = "Kaigo Skills",
                    promptId = "Saat memindahkan lansia dari tempat tidur ke kursi roda (移乗), hal pertama yang WAJIB dicek pada kursi roda adalah:",
                    japanesePrompt = "ベッドから車椅子へ移乗するとき、最初に確認すべきことはどれですか。",
                    options = listOf(
                        "Memastikan rem kursi roda terkunci (ブレーキ確認)",
                        "Langsung mengangkat tubuh lansia dari belakang",
                        "Menaruh bantal di atas pijakan kaki",
                        "Memutar kursi roda menjauhi tempat tidur"
                    ),
                    correctIndex = 0,
                    explanationId = "Kunci keselamatan dasar Kaigo: selalu kunci rem (ブレーキ) dan naikkan footrest sebelum perpindahan agar kursi roda tidak tergelincir."
                ),
                ExamQuestion(
                    id = "sk_2",
                    section = "Kaigo Skills",
                    promptId = "Posisi yang tepat untuk mencegah tersedak (誤嚥) saat membantu lansia makan adalah:",
                    japanesePrompt = "食事介助で誤嚥（ごえん）を防ぐために正しい姿勢はどれですか。",
                    options = listOf(
                        "Berbaring telentang rata",
                        "Duduk sedikit condong ke depan dengan dagu agak menunduk",
                        "Kepala mendongak ke atas",
                        "Makan sambil berbicara cepat"
                    ),
                    correctIndex = 1,
                    explanationId = "Dagu sedikit menunduk (あごを引く) menutup saluran trakea dan mempermudah makanan masuk ke kerongkongan dengan aman."
                ),
                ExamQuestion(
                    id = "sk_3",
                    section = "Kaigo Japanese",
                    promptId = "Apa arti istilah medis Kaigo 「褥瘡」(じょくそう)?",
                    japanesePrompt = "介護の言葉「褥瘡（じょくそう）」の意味はどれですか。",
                    options = listOf("Tekanan darah tinggi", "Luka baring / Dekubitus", "Demensia ringan", "Keseleo pergelangan kaki"),
                    correctIndex = 1,
                    explanationId = "褥瘡 (jokusou) adalah luka dekubitus akibat tekanan lama di posisi tidur yang sama."
                ),
                ExamQuestion(
                    id = "sk_4",
                    section = "Kaigo Japanese",
                    promptId = "Saat memakaikan baju pada lansia yang sisi kanannya lumpuh (右片麻痺), prinsip 'Dakkan-Kenchaku' (脱健着患) berarti:",
                    japanesePrompt = "右側に麻痺がある利用者の着替えで、正しい順番はどれですか。",
                    options = listOf(
                        "Melepas dari sisi kiri (sehat), memakai dari sisi kanan (sakit)",
                        "Melepas dari sisi kanan (sakit), memakai dari sisi kiri (sehat)",
                        "Keduanya dari sisi kanan",
                        "Bebas tergantung arah pintu"
                    ),
                    correctIndex = 0,
                    explanationId = "脱健着患 (Dakkan-Kenchaku): Lepas dari sisi sehat (kiri), pakai mulai dari sisi lumpuh/sakit (kanan) agar sendi tidak nyeri."
                ),
                ExamQuestion(
                    id = "sk_5",
                    section = "Choukai Kaigo",
                    promptId = "Putar audio perawat berikut! Apa yang diminta kepada lansia?",
                    japanesePrompt = "介護職員は何と言っていますか。",
                    audioScriptJp = "山田さん、お湯の温度はちょうどいいですか。熱かったらすぐ教えてくださいね。",
                    options = listOf(
                        "Menanyakan apakah suhu air mandi sudah pas",
                        "Meminta makan obat sebelum tidur",
                        "Mengajak berjalan di taman",
                        "Menanyakan jadwal kunjungan keluarga"
                    ),
                    correctIndex = 0,
                    explanationId = "お湯の温度はちょうどいいですか = Apakah suhu air panasnya sudah pas?"
                ),
                ExamQuestion(
                    id = "sk_6",
                    section = "Kaigo Skills",
                    promptId = "Apa tujuan utama dari prinsip 'Jiritsu Shien' (自立支援) dalam keperawatan Jepang?",
                    japanesePrompt = "介護の基本「自立支援（じりつしえん）」の意味として正しいものはどれですか。",
                    options = listOf(
                        "Melakukan semua hal untuk lansia meski mereka masih bisa melakukannya",
                        "Mendukung kemandirian dengan memanfaatkan kemampuan yang masih dimiliki lansia",
                        "Membiarkan lansia sendirian tanpa pengawasan",
                        "Mengutamakan kecepatan kerja di atas kenyamanan"
                    ),
                    correctIndex = 1,
                    explanationId = "自立支援 (Jiritsu Shien) berfokus mendukung lansia tetap mandiri menggunakan fungsi tubuh yang tersisa."
                )
            )
        ),

        // 3. SSW Food Service / Gaishoku
        ExamBlueprint(
            examType = "SSW_FOOD",
            title = "Simulasi SSW Restoran (外食業)",
            shortBadge = "SSW FOOD",
            description = "Ujian SSW Gaishoku: sanitasi HACCP, pencegahan keracunan makanan, suhu pemasakan, dan etika pelayanan pelanggan.",
            durationMinutes = 15,
            maxScore = 100,
            passingScore = 70,
            categoryGroup = "SSW",
            questions = listOf(
                ExamQuestion(
                    id = "sf_1",
                    section = "Hygiene Control",
                    promptId = "Untuk membunuh bakteri berbahaya seperti Campylobacter & Salmonella, suhu inti daging wajib dipanaskan minimal:",
                    japanesePrompt = "食中毒を防ぐため、肉の中心温度と加熱時間の基準はどれですか。",
                    options = listOf("50°C selama 30 detik", "75°C atau lebih selama minimal 1 menit", "60°C selama 10 detik", "40°C selama 5 menit"),
                    correctIndex = 1,
                    explanationId = "Standar resmi HACCP Jepang: suhu inti minimal 75°C selama >= 1 menit (untuk Norovirus pada kerang: 85–90°C selama >= 90 detik)."
                ),
                ExamQuestion(
                    id = "sf_2",
                    section = "Hygiene Control",
                    promptId = "Apa kisaran suhu zona bahaya (危険温度帯) di mana bakteri berkembang biak paling cepat?",
                    japanesePrompt = "細菌が最も増えやすい「危険温度帯」はどれですか。",
                    options = listOf("-18°C sampai 0°C", "10°C sampai 60°C", "75°C sampai 100°C", "0°C sampai 4°C"),
                    correctIndex = 1,
                    explanationId = "Zona bahaya pertumbuhan bakteri adalah 10°C–60°C (tercepat sekitar 30°C–40°C). Makanan dingin harus <=10°C, panas >=65°C."
                ),
                ExamQuestion(
                    id = "sf_3",
                    section = "Customer Service",
                    promptId = "Pelanggan bertanya apakah menu mengandung udang karena alergi. Tindakan staf yang benar:",
                    japanesePrompt = "お客様から「この料理にエビは入っていますか」と聞かれました。正しい対応は？",
                    options = listOf(
                        "Menjawab 'mungkin tidak ada' berdasarkan perkiraan",
                        "Memastikan dengan akurat ke dapur/daftar alergen sebelum menjawab",
                        "Menyuruh pelanggan mencicipi sedikit dulu",
                        "Mengatakan semua menu aman"
                    ),
                    correctIndex = 1,
                    explanationId = "Alergi bisa berakibat fatal (anafilaksis). Jangan pernah menebak — wajib cek daftar bahan/dapur secara akurat."
                ),
                ExamQuestion(
                    id = "sf_4",
                    section = "Choukai Restoran",
                    promptId = "Putar audio pesanan pelanggan berikut! Apa yang diminta pelanggan?",
                    japanesePrompt = "お客様の注文を聞いて答えてください。",
                    audioScriptJp = "すみません、ランチセットを二つお願いします。一つはご飯少なめで、飲み物は両方ともアイスコーヒーにしてください。",
                    options = listOf(
                        "2 set makan siang, satu porsi nasi sedikit, 2 es kopi",
                        "1 set makan siang dan 2 teh hangat",
                        "2 set makan siang, nasi porsi besar semua",
                        "Membatalkan pesanan es kopi"
                    ),
                    correctIndex = 0,
                    explanationId = "ランチセットを二つ (2 lunch set), 一つはご飯少なめ (1 nasi sedikit), 両方ともアイスコーヒー (keduanya es kopi)."
                ),
                ExamQuestion(
                    id = "sf_5",
                    section = "Food Prep",
                    promptId = "Mengapa prinsip FIFO (先入れ先出し / Saki-ire Saki-dashi) diterapkan di gudang dapur?",
                    japanesePrompt = "食材保管の「先入れ先出し」の意味はどれですか。",
                    options = listOf(
                        "Memasak bahan termahal terlebih dahulu",
                        "Menggunakan bahan yang lebih dulu masuk agar tidak kedaluwarsa",
                        "Membuang semua bahan setiap malam",
                        "Menyimpan bahan mentah di atas makanan matang"
                    ),
                    correctIndex = 1,
                    explanationId = "先入れ先出し (First In First Out) memastikan bahan yang datang lebih awal digunakan terlebih dahulu."
                )
            )
        ),

        // 4. SSW Agriculture & Manufacturing
        ExamBlueprint(
            examType = "SSW_TECH",
            title = "Simulasi SSW Pabrik & K3 (製造)",
            shortBadge = "SSW PABRIK",
            description = "Ujian Tokutei Ginou Manufaktur & Industri: keselamatan kerja K3, 5S, QC produk, Ho-Ren-So, dan tanda bahaya pabrik.",
            durationMinutes = 15,
            maxScore = 100,
            passingScore = 70,
            categoryGroup = "SSW",
            questions = listOf(
                ExamQuestion(
                    id = "st_1",
                    section = "Keselamatan K3",
                    promptId = "Apa yang harus dilakukan PERTAMA KALI jika mesin produksi mengalami macet/abnormalitas?",
                    japanesePrompt = "機械に異常が起きたとき、最初にすべきことはどれですか。",
                    options = listOf(
                        "Memasukkan tangan untuk menarik bahan saat mesin masih menyala",
                        "Menekan tombol stop/matikan mesin lalu lapor ke atasan (報連相)",
                        "Membiarkannya dan pindah ke lini lain",
                        "Memperbaiki sendiri tanpa izin supervisor"
                    ),
                    correctIndex = 1,
                    explanationId = "Prinsip emas K3 pabrik Jepang: 止める・呼ぶ・待つ (Matikan mesin, Panggil atasan, Tunggu instruksi)."
                ),
                ExamQuestion(
                    id = "st_2",
                    section = "5S & QC",
                    promptId = "Dalam budaya kerja 5S Jepang, apa arti 「整理」(せいり / Seiri)?",
                    japanesePrompt = "5S活動の「整理（せいり）」の意味はどれですか。",
                    options = listOf(
                        "Memisahkan barang yang perlu dan tidak perlu, lalu membuang yang tidak perlu",
                        "Menyapu lantai pabrik setiap pagi",
                        "Memakai helm pengaman",
                        "Mencatat jam lembur karyawan"
                    ),
                    correctIndex = 0,
                    explanationId = "整理 (Seiri) = Ringkas (memilah barang perlu vs tidak perlu). 整頓 (Seiton) = Rapi (menata pada tempatnya)."
                ),
                ExamQuestion(
                    id = "st_3",
                    section = "K3 & APD",
                    promptId = "Mengapa sarung tangan kain (軍手 / gunte) DILARANG saat mengoperasikan mesin bor berputar (ボール盤)?",
                    japanesePrompt = "回転する機械（ボール盤など）を使うとき、軍手を使ってはいけない理由は？",
                    options = listOf(
                        "Karena cepat kotor oleh oli",
                        "Karena berisiko terlilit masuk ke putaran mesin (巻き込まれ事故)",
                        "Karena harganya mahal",
                        "Karena terlalu licin saat mengetik"
                    ),
                    correctIndex = 1,
                    explanationId = "巻き込まれ (makikomare / terlilit) adalah salah satu kecelakaan paling fatal di pabrik manufaktur."
                ),
                ExamQuestion(
                    id = "st_4",
                    section = "Choukai Pabrik",
                    promptId = "Putar audio instruksi mandor berikut! Barang cacat harus diletakkan di mana?",
                    japanesePrompt = "不良品はどこに入れますか。",
                    audioScriptJp = "検品が終わったら、良品は青いケースに入れてください。キズがある不良品は必ず赤いケースに分けて入れてください。",
                    options = listOf("Kotak biru", "Kotak merah", "Kotak kuning", "Langsung dibuang ke tempat sampah"),
                    correctIndex = 1,
                    explanationId = "良品 (produk bagus) -> 青いケース (kotak biru). 不良品 (produk cacat) -> 赤いケース (kotak merah)."
                ),
                ExamQuestion(
                    id = "st_5",
                    section = "Ho-Ren-So",
                    promptId = "Kepanjangan dari 「報連相」(ほうれんそう) dalam etos kerja Jepang adalah:",
                    japanesePrompt = "「報連相」の正しい組み合わせはどれですか。",
                    options = listOf(
                        "報告 (Lapor) ・ 連絡 (Hubungi) ・ 相談 (Konsultasi)",
                        "放送 ・ 練習 ・ 掃除",
                        "方法 ・ 連続 ・ 倉庫",
                        "保険 ・ 連絡 ・ 相場"
                    ),
                    correctIndex = 0,
                    explanationId = "報連相 = 報告 (Houkoku), 連絡 (Renraku), 相談 (Soudan) — fondasi komunikasi kerja di Jepang."
                )
            )
        ),

        // 5. JLPT N5
        ExamBlueprint(
            examType = "JLPT_N5",
            title = "Simulasi JLPT N5 Lengkap",
            shortBadge = "JLPT N5",
            description = "Latihan standar JLPT N5: Moji-Goi, Bunpou, Dokkai, dan Choukai TTS. Skala 180 poin (lulus >= 80).",
            durationMinutes = 20,
            maxScore = 180,
            passingScore = 80,
            categoryGroup = "JLPT",
            questions = listOf(
                ExamQuestion(
                    id = "n5_1", section = "Moji-Goi",
                    promptId = "Pilih cara baca yang benar untuk Kanji bertanda kurung:",
                    japanesePrompt = "あしたの【天気】はどうですか。",
                    options = listOf("てんき", "でんき", "げんき", "えんき"),
                    correctIndex = 0,
                    explanationId = "天気 dibaca てんき (tenki) = cuaca. 電気 (denki) = listrik, 元気 (genki) = sehat."
                ),
                ExamQuestion(
                    id = "n5_2", section = "Bunpou",
                    promptId = "Pilih partikel yang tepat untuk melengkapi kalimat:",
                    japanesePrompt = "きのう、ともだち（　　）えいがをみました。",
                    options = listOf("を", "に", "と", "へ"),
                    correctIndex = 2,
                    explanationId = "Partikel と berarti 'bersama dengan' (menonton film bersama teman)."
                ),
                ExamQuestion(
                    id = "n5_3", section = "Bunpou",
                    promptId = "Pilih bentuk kata kerja yang tepat:",
                    japanesePrompt = "すみません、ここでたばこを（　　　）もいいですか。",
                    options = listOf("すって", "すう", "すいます", "すった"),
                    correctIndex = 0,
                    explanationId = "Pola meminta izin adalah bentuk て + もいいですか. 吸う -> 吸って (sutte)."
                ),
                ExamQuestion(
                    id = "n5_4", section = "Dokkai",
                    promptId = "Baca teks pendek berikut. Pukul berapa Maria pergi ke sekolah?",
                    japanesePrompt = "マリアさんは毎朝6時に起きます。7時に朝ごはんを食べて、7時半にうちを出ます。学校は8時半からです。",
                    options = listOf("06:00", "07:00", "07:30", "08:30"),
                    correctIndex = 2,
                    explanationId = "7時半にうちを出ます = Keluar rumah (berangkat) pukul 07:30."
                ),
                ExamQuestion(
                    id = "n5_5", section = "Choukai (Audio)",
                    promptId = "Putar audio! Di mana buku itu berada?",
                    japanesePrompt = "本はどこにありますか。",
                    audioScriptJp = "あ、わたしの日本語の本がない！かばんの中にもありません。あっ、つくえの上にありました。",
                    options = listOf("Di dalam tas", "Di atas meja", "Di bawah kursi", "Di sekolah"),
                    correctIndex = 1,
                    explanationId = "つくえの上にありました = Ada di atas meja (tsukue no ue)."
                ),
                ExamQuestion(
                    id = "n5_6", section = "Moji-Goi",
                    promptId = "Lawan kata dari 「新しい」(あたらしい / baru) adalah:",
                    japanesePrompt = "「新しい」の反対の意味の言葉はどれですか。",
                    options = listOf("古い (ふるい)", "高い (たかい)", "広い (ひろい)", "重い (おもい)"),
                    correctIndex = 0,
                    explanationId = "新しい (baru) >< 古い (lama/tua)."
                )
            )
        ),

        // 6. JLPT N4
        ExamBlueprint(
            examType = "JLPT_N4",
            title = "Simulasi JLPT N4 Lengkap",
            shortBadge = "JLPT N4",
            description = "Latihan standar JLPT N4: Kanji sehari-hari, pola kalimat dasar lanjut, bacaan, dan Choukai TTS. Skala 180 (lulus >= 90).",
            durationMinutes = 20,
            maxScore = 180,
            passingScore = 90,
            categoryGroup = "JLPT",
            questions = listOf(
                ExamQuestion(
                    id = "n4_1", section = "Moji-Goi",
                    promptId = "Bagaimana cara membaca Kanji bertanda kurung?",
                    japanesePrompt = "来月、国へ帰る【予定】です。",
                    options = listOf("よてい", "よやく", "じゅんび", "けいかく"),
                    correctIndex = 0,
                    explanationId = "予定 dibaca よてい (yotei) = rencana/jadwal yang sudah ditetapkan."
                ),
                ExamQuestion(
                    id = "n4_2", section = "Bunpou",
                    promptId = "Pilih pola kalimat yang tepat:",
                    japanesePrompt = "日本語が上手になる（　　　）、毎日ニュースを聞いています。",
                    options = listOf("ように", "ために", "そうに", "みたいに"),
                    correctIndex = 0,
                    explanationId = "ように digunakan dengan kata kerja non-volisional/potensial seperti 上手になる (menjadi mahir)."
                ),
                ExamQuestion(
                    id = "n4_3", section = "Bunpou",
                    promptId = "Pilih bentuk pasif/keharusan yang tepat:",
                    japanesePrompt = "あしたはテストがありますから、早く（　　　　）。",
                    options = listOf("ねなければなりません", "ねてもいいです", "ねないでください", "ねたことがあります"),
                    correctIndex = 0,
                    explanationId = "Karena besok ada tes, harus (なければなりません) tidur lebih awal."
                ),
                ExamQuestion(
                    id = "n4_4", section = "Dokkai",
                    promptId = "Baca pengumuman berikut. Mengapa kelas hari Rabu dipindahkan?",
                    japanesePrompt = "学生のみなさんへ：水曜日の授業は、教室のエアコンが故障したため、3階の会議室で行います。",
                    options = listOf(
                        "Karena guru sedang sakit",
                        "Karena AC ruang kelas rusak",
                        "Karena ada ujian besar",
                        "Karena jumlah siswa terlalu sedikit"
                    ),
                    correctIndex = 1,
                    explanationId = "エアコンが故障したため = Karena AC rusak (koshou shita tame)."
                ),
                ExamQuestion(
                    id = "n4_5", section = "Choukai (Audio)",
                    promptId = "Putar audio! Apa yang akan dilakukan pria itu setelah ini?",
                    japanesePrompt = "男の人はこれから何をしますか。",
                    audioScriptJp = "女：田中さん、資料のコピーは終わりましたか。男：あ、すみません、紙がなくなってしまったので、今すぐ新しい紙を取ってきます。",
                    options = listOf(
                        "Langsung pulang ke rumah",
                        "Mengambil kertas baru untuk fotokopi",
                        "Menghubungi klien lewat telepon",
                        "Membeli makan siang"
                    ),
                    correctIndex = 1,
                    explanationId = "今すぐ新しい紙を取ってきます = Segera mengambil kertas baru."
                )
            )
        ),

        // 7. JLPT N3
        ExamBlueprint(
            examType = "JLPT_N3",
            title = "Simulasi JLPT N3 Lengkap",
            shortBadge = "JLPT N3",
            description = "Latihan tingkat menengah JLPT N3: kosakata abstrak, tata bahasa penghubung, bacaan artikel, dan Choukai. Skala 180 (lulus >= 95).",
            durationMinutes = 25,
            maxScore = 180,
            passingScore = 95,
            categoryGroup = "JLPT",
            questions = listOf(
                ExamQuestion(
                    id = "n3_1", section = "Moji-Goi",
                    promptId = "Pilih cara baca Kanji yang tepat:",
                    japanesePrompt = "この仕事には大きな【責任】があります。",
                    options = listOf("せきにん", "けいけん", "かくにん", "かんしん"),
                    correctIndex = 0,
                    explanationId = "責任 dibaca せきにん (sekinin) = tanggung jawab."
                ),
                ExamQuestion(
                    id = "n3_2", section = "Bunpou",
                    promptId = "Lengkapi kalimat sebab-akibat bernuansa positif berikut:",
                    japanesePrompt = "先輩がていねいに教えてくれた（　　　）、仕事に早く慣れました。",
                    options = listOf("おかげで", "せいで", "くせに", "わりに"),
                    correctIndex = 0,
                    explanationId = "おかげで digunakan untuk hasil positif/rasa syukur (berkat senior mengajari dengan teliti)."
                ),
                ExamQuestion(
                    id = "n3_3", section = "Bunpou",
                    promptId = "Pilih tata bahasa yang sesuai konteks:",
                    japanesePrompt = "日本に来た（　　　）のころは、敬語が全然分かりませんでした。",
                    options = listOf("ばかり", "ほど", "しか", "ながら"),
                    correctIndex = 0,
                    explanationId = "KK bentuk た + ばかり = baru saja. 来たばかりのころ = saat baru saja datang ke Jepang."
                ),
                ExamQuestion(
                    id = "n3_4", section = "Dokkai",
                    promptId = "Apa inti pesan dari paragraf berikut?",
                    japanesePrompt = "語学の勉強で大切なのは、一日だけ長時間勉強することではなく、たとえ十分でも毎日続けることだ。",
                    options = listOf(
                        "Belajar 10 jam dalam sehari paling efektif",
                        "Konsistensi belajar setiap hari meski singkat jauh lebih penting",
                        "Belajar bahasa hanya perlu di akhir pekan",
                        "Menghafal kamus adalah satu-satunya cara"
                    ),
                    correctIndex = 1,
                    explanationId = "たとえ十分でも毎日続けることだ = Yang terpenting adalah meneruskan setiap hari meski hanya 10 menit."
                ),
                ExamQuestion(
                    id = "n3_5", section = "Choukai (Audio)",
                    promptId = "Putar audio rapat kantor! Apa keputusan akhir tentang rapat?",
                    japanesePrompt = "会議はどうなりましたか。",
                    audioScriptJp = "部長が急な出張になったため、明日の午後二時からの会議は、来週の月曜日の同じ時間に延期することになりました。",
                    options = listOf(
                        "Dibatalkan selamanya",
                        "Ditunda ke Senin minggu depan jam 2 siang",
                        "Dimajukan ke pagi ini",
                        "Tetap berjalan sesuai jadwal besok"
                    ),
                    correctIndex = 1,
                    explanationId = "来週の月曜日の同じ時間に延期 = Ditunda (enki) ke hari Senin minggu depan di jam yang sama (14:00)."
                )
            )
        ),

        // 8. JLPT N2
        ExamBlueprint(
            examType = "JLPT_N2",
            title = "Simulasi JLPT N2 Bisnis",
            shortBadge = "JLPT N2",
            description = "Level standar bekerja di perusahaan Jepang: kosakata bisnis, bunpou formal, bacaan analitis, dan Choukai. Skala 180 (lulus >= 90).",
            durationMinutes = 25,
            maxScore = 180,
            passingScore = 90,
            categoryGroup = "JLPT",
            questions = listOf(
                ExamQuestion(
                    id = "n2_1", section = "Moji-Goi",
                    promptId = "Pilih kata yang paling sesuai untuk konteks bisnis:",
                    japanesePrompt = "作業のムダを減らし、生産の（　　　）を上げる。",
                    options = listOf("効率 (こうりつ)", "確率 (かくりつ)", "規律 (きりつ)", "独立 (どくりつ)"),
                    correctIndex = 0,
                    explanationId = "効率を上げる = meningkatkan efisiensi produksi."
                ),
                ExamQuestion(
                    id = "n2_2", section = "Bunpou",
                    promptId = "Pilih pola kalimat N2 yang tepat:",
                    japanesePrompt = "人口の減少（　　　）、地方の過疎化が進んでいる。",
                    options = listOf("に伴って", "に限って", "に反して", "にもかかわらず"),
                    correctIndex = 0,
                    explanationId = "〜に伴って (seiring dengan) menyatakan dua perubahan yang berjalan beriringan."
                ),
                ExamQuestion(
                    id = "n2_3", section = "Bunpou",
                    promptId = "Lengkapi kalimat berikut:",
                    japanesePrompt = "今回のミスはチェック不足が原因である（　　　　）。",
                    options = listOf("に違いない", "わけがない", "ことはない", "どころではない"),
                    correctIndex = 0,
                    explanationId = "〜に違いない = pasti / tidak salah lagi disebabkan kurang pengecekan."
                ),
                ExamQuestion(
                    id = "n2_4", section = "Dokkai",
                    promptId = "Berdasarkan bacaan bisnis berikut, apa sikap penulis terhadap teknologi AI di kantor?",
                    japanesePrompt = "新技術の導入によって業務は効率化されるが、最終的に判断を下すのは人間であり、ツールを使いこなす側の倫理観が問われている。",
                    options = listOf(
                        "Teknologi harus dilarang total",
                        "Efisiensi meningkat, namun keputusan akhir dan etika pengguna tetap kunci",
                        "Manusia tidak lagi dibutuhkan dalam pengambilan keputusan",
                        "Biaya teknologi terlalu mahal untuk perusahaan kecil"
                    ),
                    correctIndex = 1,
                    explanationId = "最終的に判断を下すのは人間 = Yang mengambil keputusan akhir adalah manusia, sehingga etika pengguna yang diuji."
                ),
                ExamQuestion(
                    id = "n2_5", section = "Choukai (Audio)",
                    promptId = "Putar audio percakapan kantor! Apa yang disarankan atasan?",
                    japanesePrompt = "上司は何を提案していますか。",
                    audioScriptJp = "この提案書、データは充実していますが、結論が少し見えにくいですね。最初に要点を三つにまとめてから詳細を書いたほうが説得力が増しますよ。",
                    options = listOf(
                        "Menghapus semua data statistik",
                        "Merangkum 3 poin utama di awal agar lebih persuasif",
                        "Mengganti topik proposal seluruhnya",
                        "Mengirimkan proposal hari ini juga tanpa revisi"
                    ),
                    correctIndex = 1,
                    explanationId = "最初に要点を三つにまとめてから = Merangkum 3 poin inti di awal agar daya persuasi meningkat."
                )
            )
        ),

        // 9. JLPT N1
        ExamBlueprint(
            examType = "JLPT_N1",
            title = "Simulasi JLPT N1 Mahir",
            shortBadge = "JLPT N1",
            description = "Level tertinggi JLPT: Kanji tingkat lanjut, tata bahasa sastra/akademik, kritik esai, dan pemahaman audio cepat. Skala 180 (lulus >= 100).",
            durationMinutes = 30,
            maxScore = 180,
            passingScore = 100,
            categoryGroup = "JLPT",
            questions = listOf(
                ExamQuestion(
                    id = "n1_1", section = "Moji-Goi",
                    promptId = "Pilih cara baca yang benar untuk Kanji tingkat N1 berikut:",
                    japanesePrompt = "関係者の証言は【曖昧】な点が多かった。",
                    options = listOf("あいまい", "めいかく", "しんちょう", "けんちょ"),
                    correctIndex = 0,
                    explanationId = "曖昧 dibaca あいまい (aimai) = samar-samar / ambigu / tidak jelas."
                ),
                ExamQuestion(
                    id = "n1_2", section = "Bunpou",
                    promptId = "Pilih tata bahasa N1 yang tepat:",
                    japanesePrompt = "度重なる天候不良により、研究チームは計画の縮小（　　　　）。",
                    options = listOf("を余儀なくされた", "をものともせず", "に至ったものの", "にとどまらず"),
                    correctIndex = 0,
                    explanationId = "〜を余儀なくされる = terpaksa harus melakukan sesuatu (pengecilan skala proyek) akibat faktor eksternal."
                ),
                ExamQuestion(
                    id = "n1_3", section = "Bunpou",
                    promptId = "Pilih ungkapan N1 yang paling pas untuk kalimat tegas ini:",
                    japanesePrompt = "いかなる事情が（　　　）、個人情報の無断持ち出しは厳禁である。",
                    options = listOf("あろうとも", "あるまいに", "ありつつも", "あるかぎり"),
                    correctIndex = 0,
                    explanationId = "いかなる〜があろうとも = bagaimanapun keadaannya / apapun alasannya, tetap dilarang keras."
                ),
                ExamQuestion(
                    id = "n1_4", section = "Dokkai",
                    promptId = "Apa kritik utama penulis dalam kutipan esai berikut?",
                    japanesePrompt = "情報へのアクセスが瞬時に可能となった現代において、私たちは「知ること」と「理解すること」を混同しがちである。検索で得た断片を積み重ねても、思索を経なければ真の知恵には昇華しない。",
                    options = listOf(
                        "Akses informasi saat ini masih terlalu lambat",
                        "Orang modern sering menyamakan sekadar tahu informasi instan dengan pemahaman mendalam",
                        "Mesin pencari internet tidak berguna untuk riset",
                        "Buku cetak sudah tidak relevan lagi"
                    ),
                    correctIndex = 1,
                    explanationId = "「知ること」と「理解すること」を混同しがち = Cenderung mencampuradukkan 'mengetahui' dengan 'memahami' tanpa perenungan mendalam (思索)."
                ),
                ExamQuestion(
                    id = "n1_5", section = "Choukai (Audio)",
                    promptId = "Putar audio wawancara ekonomi berikut! Faktor apa yang paling ditekankan pembicara?",
                    japanesePrompt = "専門家が最も強調している点はどれですか。",
                    audioScriptJp = "短期的な利益を追求するあまり、人材育成への投資を怠る企業が少なくありません。しかし、変化の激しい時代だからこそ、社員の学び直しを支援する組織こそが持続的な競争力を維持できるのです。",
                    options = listOf(
                        "Memangkas anggaran pelatihan demi profit jangka pendek",
                        "Investasi pelatihan ulang (reskilling) karyawan untuk daya saing jangka panjang",
                        "Mengurangi jumlah karyawan tetap secara drastis",
                        "Fokus hanya pada pasar domestik tradisional"
                    ),
                    correctIndex = 1,
                    explanationId = "社員の学び直しを支援する組織こそが持続的な競争力を維持できる = Organisasi yang mendukung reskilling karyawan yang mampu menjaga daya saing berkelanjutan."
                )
            )
        )
    )

    fun findByType(examType: String): ExamBlueprint =
        allExams.firstOrNull { it.examType == examType } ?: allExams.first()
}
