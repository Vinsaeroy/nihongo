package com.example.data.curriculum

import com.example.data.model.JftModule
import com.example.data.model.SswSector
import com.example.data.model.VocabEntry

/**
 * Kurikulum lengkap JFT-Basic A2 (8 modul tematik Irodori A2) & SSW / Tokutei Ginou (6 sektor kerja lengkap).
 */
object JftSswCurriculum {
    private fun v(
        id: String, jp: String, read: String, rom: String, mean: String,
        lvl: String, cat: String, exJp: String, exId: String
    ) = VocabEntry(id, jp, read, rom, mean, lvl, cat, exJp, exId)

    val jftModules: List<JftModule> = listOf(
        JftModule(
            id = "jft_mod_1",
            title = "Perkenalan & Kehidupan Apartemen",
            sectionTag = "Moji & Goi • Irodori A2",
            topicJp = "自己紹介・アパートの生活",
            descriptionId = "Kuasai kosakata dasar tempat tinggal di Jepang, pemilahan sampah (燃える・燃えない・資源), aturan asrama, dan interaksi tetangga.",
            keyExpressions = listOf(
                v("jft_v1", "燃えるゴミ", "もえるごみ", "moeru gomi", "Sampah mudah terbakar", "JFT_A2", "JFT", "燃えるゴミは火曜日と金曜日です。", "Sampah mudah terbakar hari Selasa dan Jumat."),
                v("jft_v1b", "資源ゴミ", "しげんごみ", "shigen gomi", "Sampah daur ulang (botol/kaleng/kertas)", "JFT_A2", "JFT", "ペットボトルは洗って資源ゴミに出します。", "Botol plastik dicuci lalu dibuang ke sampah daur ulang."),
                v("jft_v1c", "分別する", "ぶんべつする", "bunbetsu suru", "Memilah sampah sesuai kategori", "JFT_A2", "JFT", "ゴミはルール通りに分別してください。", "Tolong pilah sampah sesuai aturan."),
                v("jft_v1d", "家賃", "やちん", "yachin", "Biaya sewa rumah/apartemen", "JFT_A2", "JFT", "家賃は毎月25日に振り込みます。", "Uang sewa ditransfer setiap tanggal 25."),
                v("jft_v1e", "近所", "きんじょ", "kinjo", "Tetangga / Lingkungan sekitar", "JFT_A2", "JFT", "引っ越したら近所の人に挨拶します。", "Setelah pindah, menyapa tetangga sekitar."),
                v("jft_v1f", "回覧板", "かいらんばん", "kairanban", "Papan pengumuman keliling RT/warga", "JFT_A2", "JFT", "回覧板を読んだら隣の家へ回します。", "Setelah membaca pengumuman warga, teruskan ke rumah sebelah.")
            ),
            tipsId = "Di JFT-Basic bagian Moji & Goi, hafalkan Kanji papan petunjuk: 入口 (iriguchi), 出口 (deguchi), 禁煙 (kin'en), 立入禁止 (tachiiri kinshi), dan 営業中 (eigyouchuu)."
        ),
        JftModule(
            id = "jft_mod_2",
            title = "Belanja, Konbini & Pembayaran",
            sectionTag = "Moji & Goi • Transaksi Harian",
            topicJp = "買い物・コンビニ・会計",
            descriptionId = "Kosakata praktis di supermarket, konbini, diskon sore (半額), ukuran barang, serta cara membayar tunai maupun kartu IC.",
            keyExpressions = listOf(
                v("jft_v2", "温める", "あたためる", "atatameru", "Menghangatkan (bento/makanan)", "JFT_A2", "JFT", "お弁当を温めますか。", "Apakah bentonya mau dihangatkan?"),
                v("jft_v2b", "レジ袋", "れじぶくろ", "rejibukuro", "Kantong belanja plastik kasir", "JFT_A2", "JFT", "レジ袋はいりません。マイバッグがあります。", "Tidak perlu kantong plastik, saya bawa tas sendiri."),
                v("jft_v2c", "半額", "はんがく", "hangaku", "Setengah harga (diskon 50%)", "JFT_A2", "JFT", "夜8時になるとお弁当が半額になります。", "Jam 8 malam bento menjadi setengah harga."),
                v("jft_v2d", "割り勘", "わりかん", "warikan", "Patungan / Bayar masing-masing", "JFT_A2", "JFT", "食事代は割り勘にしましょう。", "Mari kita patungan untuk biaya makan."),
                v("jft_v2e", "レシート", "れしーと", "reshiito", "Struk belanja", "JFT_A2", "JFT", "交換するときはレシートが必要です。", "Struk diperlukan saat menukar barang."),
                v("jft_v2f", "試着する", "しちゃくする", "shichaku suru", "Mencoba pakaian/sepatu di toko", "JFT_A2", "JFT", "すみません、これを試着してもいいですか。", "Permisi, bolehkah saya mencoba ini?")
            ),
            tipsId = "Latih angka harga yen ratusan hingga puluhan ribu (三百円, 八百五十円, 千二百円) karena sangat sering keluar di soal Choukai kasir."
        ),
        JftModule(
            id = "jft_mod_3",
            title = "Klinik, Gejala Sakit & Apotek",
            sectionTag = "Kaiwa & Hyougen • Kesehatan",
            topicJp = "病院・症状の説明・薬局",
            descriptionId = "Ekspresi praktis menjelaskan gejala sakit kepada dokter, menyerahkan kartu asuransi (保険証), dan memahami aturan minum obat.",
            keyExpressions = listOf(
                v("jft_v5", "保険証", "ほけんしょう", "hokenshou", "Kartu asuransi kesehatan", "JFT_A2", "JFT", "受付に保険証を出してください。", "Tolong serahkan kartu asuransi di resepsionis."),
                v("jft_v6", "吐き気", "はきけ", "hakike", "Rasa mual", "JFT_A2", "JFT", "昨日から熱と吐き気があります。", "Sejak kemarin saya demam dan mual."),
                v("jft_v6b", "診察券", "しんさつけん", "shinsatsuken", "Kartu berobat pasien klinik", "JFT_A2", "JFT", "二回目からは診察券を持って行きます。", "Mulai kunjungan kedua, bawa kartu berobat."),
                v("jft_v6c", "処方箋", "しょほうせん", "shohousen", "Resep obat dari dokter", "JFT_A2", "JFT", "処方箋を薬局に出して薬をもらいます。", "Serahkan resep ke apotek untuk mengambil obat."),
                v("jft_v6d", "食後", "しょくご", "shokugo", "Setelah makan (aturan obat)", "JFT_A2", "JFT", "この薬は毎食後30分以内に飲んでください。", "Minum obat ini dalam 30 menit setelah makan."),
                v("jft_v6e", "休診日", "きゅうしんび", "kyuushinbi", "Hari tutup klinik/rumah sakit", "JFT_A2", "JFT", "水曜日の午後と日曜日は休診日です。", "Rabu siang dan hari Minggu klinik tutup.")
            ),
            tipsId = "Hafalkan pasangan gejala: 熱がある (demam), 咳が出る (batuk), 頭が痛い (sakit kepala), お腹が痛い (sakit perut), めまいがする (pusing berputar)."
        ),
        JftModule(
            id = "jft_mod_4",
            title = "Transportasi, Kereta & Menanya Jalan",
            sectionTag = "Choukai • Mobilitas",
            topicJp = "電車・乗り換え・道案内",
            descriptionId = "Memahami pengumuman kereta, transit jalur, kartu IC (Suica/ICOCA), keterlambatan, dan petunjuk arah jalan.",
            keyExpressions = listOf(
                v("jft_v9", "乗り換える", "のりかえる", "norikaeru", "Transit / Pindah jalur kereta", "JFT_A2", "JFT", "次の駅で地下鉄に乗り換えてください。", "Silakan transit ke subway di stasiun berikutnya."),
                v("jft_v9b", "改札口", "かいさつぐち", "kaisatsuguchi", "Gerbang tiket stasiun", "JFT_A2", "JFT", "南口の改札で待ち合わせしましょう。", "Mari bertemu di gerbang tiket Pintu Selatan."),
                v("jft_v9c", "遅延証明書", "ちえんしょうめいしょ", "chien shoumeisho", "Surat keterangan kereta terlambat", "JFT_A2", "JFT", "電車が遅れたので遅延証明書をもらいました。", "Karena kereta telat, saya ambil surat keterangan telat."),
                v("jft_v9d", "各駅停車", "かくえきていしゃ", "kakueki teisha", "Kereta lokal (berhenti tiap stasiun)", "JFT_A2", "JFT", "急行は止まらないので各駅停車に乗ります。", "Karena ekspres tidak berhenti, naik kereta lokal."),
                v("jft_v9e", "チャージする", "ちゃーじする", "chaaji suru", "Isi saldo kartu transportasi IC", "JFT_A2", "JFT", "券売機でSuicaに千円チャージしました。", "Isi saldo Suica 1.000 yen di mesin tiket."),
                v("jft_v9f", "横断歩道", "おうだんほどう", "oudanhodou", "Zebra cross / Penyeberangan jalan", "JFT_A2", "JFT", "横断歩道を渡って左に曲がってください。", "Seberangi zebra cross lalu belok kiri.")
            ),
            tipsId = "Pada Choukai pengumuman stasiun, fokus dengarkan: 番線 (nomor peron), 左側/右側 (sisi pintu buka), dan 遅れ (menit keterlambatan)."
        ),
        JftModule(
            id = "jft_mod_5",
            title = "Dunia Kerja, Shift & Izin Atasan",
            sectionTag = "Kaiwa & Hyougen • Tempat Kerja",
            topicJp = "職場の会話・シフト・連絡",
            descriptionId = "Kosakata dan frasa kerja wajib untuk pekerja asing: jadwal shift, lapor keterlambatan, tukar shift, istirahat, dan minta diulang.",
            keyExpressions = listOf(
                v("jft_v3", "シフト", "しふと", "shifuto", "Jadwal shift kerja", "JFT_A2", "JFT", "来週のシフトを確認しました。", "Saya sudah mengecek jadwal shift minggu depan."),
                v("jft_v8", "遅刻する", "ちこくする", "chikoku suru", "Terlambat masuk kerja", "JFT_A2", "JFT", "電車が遅れて、少し遅刻しそうです。", "Kereta telat, sepertinya saya sedikit terlambat."),
                v("jft_v8b", "欠勤する", "けっきんする", "kekkin suru", "Absen / Tidak masuk kerja", "JFT_A2", "JFT", "高熱のため今日は欠勤させてください。", "Karena demam tinggi, izinkan saya absen hari ini."),
                v("jft_v8c", "残業", "ざんぎょう", "zangyou", "Kerja lembur", "JFT_A2", "JFT", "繁忙期なので1時間ほど残業があります。", "Karena musim sibuk ada lembur sekitar 1 jam."),
                v("jft_v8d", "休憩室", "きゅうけいしつ", "kyuukeishitsu", "Ruang istirahat pekerja", "JFT_A2", "JFT", "昼休みは休憩室でお弁当を食べます。", "Saat istirahat siang makan bento di ruang istirahat."),
                v("jft_v10", "持ち物", "もちもの", "mochimono", "Barang bawaan wajib", "JFT_A2", "JFT", "明日の持ち物は筆記用具とタオルです。", "Barang bawaan besok adalah alat tulis dan handuk.")
            ),
            tipsId = "Di soal Kaiwa tempat kerja, pilih selalu respon paling sopan kepada atasan (〜ていただけますか, 申し訳ありません, お先に失礼します)."
        ),
        JftModule(
            id = "jft_mod_6",
            title = "Kantor Kota (Shiyakusho), Bank & Pos",
            sectionTag = "Dokkai & Kaiwa • Administrasi",
            topicJp = "市役所・銀行・郵便局",
            descriptionId = "Mengurus kartu Zairyu, lapor pindah alamat (転入届), transfer bank (振込), dan menerima paket/slip不在連絡票.",
            keyExpressions = listOf(
                v("jft_v7", "在留カード", "ざいりゅうかーど", "zairyuu kaado", "Kartu izin tinggal (Residence Card)", "JFT_A2", "JFT", "在留カードはいつも持ち歩きます。", "Kartu Zairyu selalu wajib dibawa."),
                v("jft_v7b", "住民票", "じゅうみんひょう", "juuminhyou", "Surat keterangan domisili", "JFT_A2", "JFT", "市役所で住民票を発行してもらいました。", "Saya mencetak surat domisili di balai kota."),
                v("jft_v7c", "振り込む", "ふりこむ", "furikomu", "Mentransfer uang lewat bank/ATM", "JFT_A2", "JFT", "ATMから授業料を振り込みました。", "Saya mentransfer biaya kelas lewat ATM."),
                v("jft_v7d", "不在連絡票", "ふざいれんらくひょう", "fuzai renrakuhyou", "Slip pemberitahuan kurir saat rumah kosong", "JFT_A2", "JFT", "ポストに不在連絡票が入っていました。", "Ada slip kurir di kotak pos."),
                v("jft_v7e", "再配達", "さいはいたつ", "saihaitatsu", "Permintaan kirim ulang paket", "JFT_A2", "JFT", "QRコードから明日の夕方に再配達を頼みました。", "Meminta kirim ulang besok sore lewat QR code."),
                v("jft_v7f", "窓口", "まどぐち", "madoguchi", "Loket pelayanan kantor/bank", "JFT_A2", "JFT", "3番の窓口へ書類を出してください。", "Serahkan dokumen ke loket nomor 3.")
            ),
            tipsId = "Pahami bedanya 航空便 (jalur udara), 船便 (kapal laut), dan EMS (pos kilat) — topik favorit Choukai & Dokkai JFT-Basic!"
        ),
        JftModule(
            id = "jft_mod_7",
            title = "Kuliner, Cuaca, Festival & Hobi",
            sectionTag = "Choukai & Kaiwa • Sosial",
            topicJp = "食事・天気・イベント・趣味",
            descriptionId = "Mengajak rekan makan, menanyakan rasa/bahan makanan (alergi/halal), membicarakan cuaca, dan rencana acara akhir pekan.",
            keyExpressions = listOf(
                v("jft_v11", "中止", "ちゅうし", "chuushi", "Dibatalkan (karena hujan/cuaca)", "JFT_A2", "JFT", "雨のため、バーベキューは中止になりました。", "Karena hujan, barbekyu dibatalkan."),
                v("jft_v11b", "延期", "えんき", "enki", "Ditunda ke hari lain", "JFT_A2", "JFT", "大雨の場合は来週の日曜日に延期します。", "Jika hujan deras, ditunda ke hari Minggu depan."),
                v("jft_v11c", "歓迎会", "かんげいかい", "kangeikai", "Pesta penyambutan anggota baru", "JFT_A2", "JFT", "金曜日の夜に新人の歓迎会があります。", "Jumat malam ada pesta penyambutan staf baru."),
                v("jft_v11d", "予約不要", "よやくふよう", "yoyaku fuyou", "Tidak perlu reservasi sebelumnya", "JFT_A2", "JFT", "この無料クラスは予約不要で参加できます。", "Kelas gratis ini bisa diikuti tanpa daftar dulu."),
                v("jft_v11e", "天気予報", "てんきよほう", "tenki yohou", "Prakiraan cuaca", "JFT_A2", "JFT", "天気予報によると午後から雪が降るそうです。", "Menurut prakiraan cuaca, sore akan turun salju."),
                v("jft_v11f", "豚肉抜き", "ぶたにくぬき", "butaniku nuki", "Tanpa daging babi (permintaan menu)", "JFT_A2", "JFT", "すみません、豚肉抜きで作っていただけますか。", "Permisi, bisakah dibuat tanpa daging babi?")
            ),
            tipsId = "Pada Choukai percakapan rencana acara, dengarkan sampai akhir kalimat karena jadwal/lokasi sering berubah di bagian tengah dialog!"
        ),
        JftModule(
            id = "jft_mod_8",
            title = "Pengumuman, Label & Kesiapsiagaan Bencana",
            sectionTag = "Dokkai • Papan & Darurat",
            topicJp = "お知らせ・期限表示・防災",
            descriptionId = "Membaca papan informasi gedung, label batas konsumsi makanan, pemadaman air/listrik, serta istilah penting saat gempa atau topan.",
            keyExpressions = listOf(
                v("jft_v12", "断水", "だんすい", "dansui", "Air mati / Penghentian aliran air", "JFT_A2", "JFT", "点検のため午後二時まで断水します。", "Karena inspeksi, air mati hingga jam 2 siang."),
                v("jft_v12b", "停電", "ていでん", "teiden", "Listrik padam", "JFT_A2", "JFT", "台風で地域全体が一時的に停電しました。", "Karena topan, seluruh area sempat padam listrik."),
                v("jft_v13", "賞味期限", "しょうみきげん", "shoumi kigen", "Baik digunakan sebelum (Best Before)", "JFT_A2", "JFT", "賞味期限を確認してから使います。", "Gunakan setelah mengecek tanggal baik sebelum."),
                v("jft_v13b", "消費期限", "しょうひきげん", "shouhi kigen", "Batas aman dikonsumsi (Use By)", "JFT_A2", "JFT", "消費期限を過ぎたお弁当は食べないでください。", "Jangan makan bento yang lewat batas aman."),
                v("jft_v14", "申し込み", "もうしこみ", "moushikomi", "Pendaftaran / Pengajuan", "JFT_A2", "JFT", "参加の申し込みは金曜日までです。", "Pendaftaran keikutsertaan sampai hari Jumat."),
                v("jft_v14b", "避難場所", "ひなんばしょ", "hinan basho", "Tempat evakuasi bencana", "JFT_A2", "JFT", "近くの小学校が地震の避難場所です。", "SD terdekat adalah tempat evakuasi saat gempa.")
            ),
            tipsId = "Tips Dokkai JFT-Basic: baca pertanyaannya terlebih dulu, lalu langsung cari kata kunci angka (jam, tanggal, biaya, syarat ※) di dalam kotak pengumuman!"
        )
    )

    val sswSectors: List<SswSector> = listOf(
        SswSector(
            id = "ssw_kaigo",
            code = "SSW_KAIGO",
            titleId = "Kaigo (Perawat Lansia)",
            titleJp = "介護・特定技能",
            descriptionId = "Kuasai istilah keperawatan lansia, komunikasi lembut (Koe-kake), prosedur mandi/makan/mobilitas, demensia, serta anatomi dasar untuk ujian Nursing Care Skills & Japanese.",
            examInfo = "Ujian Resmi: 60 Soal (45 Skills + 15 Bahasa Jepang Kaigo) • 60 Menit • Lulus ≥60% masing-masing",
            vocabList = listOf(
                v("ssw_k1", "利用者", "りようしゃ", "riyousha", "Pengguna layanan / Lansia penghuni panti", "SSW", "SSW", "利用者様の体調を確認します。", "Memeriksa kondisi fisik lansia."),
                v("ssw_k2", "移乗", "いじょう", "ijou", "Memindahkan tubuh (ranjang ke kursi roda)", "SSW", "SSW", "ベッドから車椅子へ移乗します。", "Memindahkan dari tempat tidur ke kursi roda."),
                v("ssw_k3", "誤嚥", "ごえん", "goen", "Aspirasi / Tersedak masuk saluran napas", "SSW", "SSW", "誤嚥を防ぐため、ゆっくり食べてもらいます。", "Agar tidak tersedak, bantu makan secara perlahan."),
                v("ssw_k4", "褥瘡", "じょくそう", "jokusou", "Luka dekubitus / Luka tekan baring", "SSW", "SSW", "褥瘡予防のため体位変換を行います。", "Melakukan ubah posisi tubuh untuk mencegah luka baring."),
                v("ssw_k5", "入浴介助", "にゅうよくかいじょ", "nyuuyoku kaijo", "Pendampingan mandi", "SSW", "SSW", "入浴介助の前に湯温を測ります。", "Mengukur suhu air sebelum pendampingan mandi."),
                v("ssw_k6", "自立支援", "じりつしえん", "jiritsu shien", "Dukungan kemandirian lansia", "SSW", "SSW", "できることはご自身で行えるよう自立支援します。", "Mendukung kemandirian agar hal yang bisa dilakukan tetap dikerjakan sendiri."),
                v("ssw_k7", "認知症", "にんちしょう", "ninchishou", "Demensia / Penurunan daya ingat", "SSW", "SSW", "認知症の方には否定せず寄り添います。", "Pada pengguna demensia, dampingi tanpa membantah."),
                v("ssw_k8", "片麻痺", "かたまひ", "katamahi", "Kelumpuhan satu sisi tubuh (kanan/kiri)", "SSW", "SSW", "片麻痺の方の着替えは脱健着患が基本です。", "Ganti baju kelumpuhan satu sisi memakai prinsip Dakken-Chakkan."),
                v("ssw_k9", "口腔ケア", "こうくうけあ", "koukuu kea", "Perawatan kebersihan mulut & gigi", "SSW", "SSW", "毎食後の口腔ケアで肺炎を予防します。", "Cegah pneumonia dengan perawatan mulut setiap selesai makan."),
                v("ssw_k10", "申し送り", "もうしおくり", "moushiokuri", "Serah terima laporan antar shift", "SSW", "SSW", "夜勤スタッフへ今日の様子を申し送りします。", "Menyampaikan kondisi hari ini ke staf shift malam.")
            ),
            safetyPhrases = listOf(
                "お体の向きを変えますね。" to "Saya akan mengubah posisi tubuh Bapak/Ibu ya.",
                "ブレーキがかかっているか確認します。" to "Memastikan rem kursi roda sudah terkunci.",
                "無理をしないで、ゆっくり立ちましょう。" to "Jangan dipaksakan, mari berdiri perlahan.",
                "お湯の温度はちょうどいいですか。" to "Apakah suhu air mandinya sudah pas?",
                "水分を少し飲みましょうか。" to "Mari minum sedikit air ya agar tidak dehidrasi."
            )
        ),
        SswSector(
            id = "ssw_food_proc",
            code = "SSW_FOOD_PROC",
            titleId = "Pengolahan Makanan (Pabrik Pangan)",
            titleJp = "飲食料品製造業",
            descriptionId = "Kuasai sanitasi ketat pabrik makanan & minuman (bento, roti, daging, ikan), HACCP, pencegahan benda asing (異物混入防止), kontrol suhu ruang dingin, serta K3 mesin lini produksi.",
            examInfo = "Ujian Resmi OTAFF: 45 Soal (Sanitasi HACCP, Proses Produksi & K3 Pabrik Pangan) • 80 Menit • Lulus ≥65%",
            vocabList = listOf(
                v("ssw_fp1", "粘着ローラー", "ねんちゃくろーらー", "nenchaku rooraa", "Roller perekat pembersih rambut/debu seragam", "SSW", "SSW", "入室前に粘着ローラーで服の毛髪を取ります。", "Sebelum masuk ruangan, bersihkan rambut di seragam dengan roller perekat."),
                v("ssw_fp2", "エアシャワー", "えあしゃわー", "ea shawaa", "Ruang semburan udara pembersih debu pabrik", "SSW", "SSW", "エアシャワーを浴びてから製造室に入ります。", "Masuk ruang produksi setelah melewati air shower."),
                v("ssw_fp3", "金属探知機", "きんぞくたんちき", "kinzoku tanchiki", "Mesin detektor logam inspeksi produk", "SSW", "SSW", "包装後の商品はすべて金属探知機に通します。", "Semua produk setelah dikemas dilewatkan ke detektor logam."),
                v("ssw_fp4", "衛生服", "えいせいふく", "eiseifuku", "Seragam higienis ruang produksi pangan", "SSW", "SSW", "髪の毛が出ないよう衛生服と帽子を正しく着ます。", "Kenakan seragam higienis dan topi dengan benar agar rambut tidak keluar."),
                v("ssw_fp5", "殺菌", "さっきん", "sakkin", "Sterilisasi / Pembasmian bakteri", "SSW", "SSW", "加熱殺菌の温度と時間を記録表に書きます。", "Catat suhu dan waktu sterilisasi pemanasan di lembar catatan."),
                v("ssw_fp6", "包装・梱包", "ほうそう・こんぽう", "housou / konpou", "Pengemasan produk & pengepakan kardus", "SSW", "SSW", "包装のシール漏れがないか目視で確認します。", "Periksa secara visual apakah ada kebocoran segel kemasan."),
                v("ssw_fp7", "異物検査", "いぶつけんさ", "ibutsu kensa", "Inspeksi pemeriksaan benda asing", "SSW", "SSW", "X線検査機と目視で異物検査を徹底します。", "Lakukan pemeriksaan benda asing ketat dengan mesin X-ray dan visual."),
                v("ssw_fp8", "賞味期限印字", "しょうみきげんいんじ", "shoumi kigen inji", "Pencetakan tanggal kedaluwarsa pada kemasan", "SSW", "SSW", "賞味期限印字がかすれていないか必ず確認します。", "Pastikan cetakan tanggal kedaluwarsa tidak buram atau terpotong."),
                v("ssw_fp9", "アレルゲン管理", "あれるげんかんり", "arerugen kanri", "Pengendalian bahan alergen antar lini", "SSW", "SSW", "アレルゲン管理のため製造ラインを十分に洗浄します。", "Cuci lini produksi secara menyeluruh untuk pengendalian alergen."),
                v("ssw_fp10", "冷蔵・冷凍管理", "れいぞう・れいとうかんり", "reizou / reitou kanri", "Kontrol suhu ruang dingin & beku", "SSW", "SSW", "毎日始業前に冷蔵・冷凍管理の温度を確認します。", "Cek suhu ruang dingin dan beku setiap hari sebelum mulai kerja.")
            ),
            safetyPhrases = listOf(
                "手洗いとアルコール消毒を徹底します。" to "Lakukan cuci tangan dan disinfeksi alkohol secara ketat.",
                "床に落ちた食材は絶対に商品に戻しません。" to "Bahan yang jatuh ke lantai tidak boleh dimasukkan kembali ke produk.",
                "機械の清掃前に必ず電源を切ります。" to "Wajib matikan sumber listrik sebelum membersihkan mesin.",
                "手に傷や下痢があるときは出勤前に報告します。" to "Jika ada luka di tangan atau diare, wajib lapor sebelum masuk kerja.",
                "異物を見つけたらラインを止めてすぐ報告します。" to "Jika menemukan benda asing, hentikan lini dan segera lapor."
            )
        ),
        SswSector(
            id = "ssw_food",
            code = "SSW_FOOD",
            titleId = "Gaishoku (Restoran & F&B)",
            titleJp = "外食業・レストラン",
            descriptionId = "Pelajari hygiene HACCP, 3 prinsip keracunan makanan, manajemen suhu & alergen, teknik dapur, serta pelayanan pelanggan (Sekkyaku Keigo).",
            examInfo = "Ujian Resmi: 45 Soal (15 Sanitasi + 15 Preparasi + 15 Pelayanan) • 80 Menit • Lulus ≥65%",
            vocabList = listOf(
                v("ssw_f1", "食中毒", "しょくちゅうどく", "shokuchuudoku", "Keracunan makanan", "SSW", "SSW", "食中毒予防の三原則は「つけない・増やさない・やっつける」。", "3 prinsip cegah keracunan: jangan tempelkan, jangan biakkan, musnahkan."),
                v("ssw_f2", "中心温度", "ちゅうしんおんど", "chuushin ondo", "Suhu inti makanan (wajib ≥75°C 1 mnt)", "SSW", "SSW", "鶏肉の中心温度が75度以上か測ります。", "Ukur apakah suhu inti ayam minimal 75°C."),
                v("ssw_f3", "アレルギー", "あれるぎー", "arerugii", "Alergi makanan (8 alergen wajib Jepang)", "SSW", "SSW", "アレルギーの有無をお客様に確認します。", "Konfirmasi ada tidaknya alergi kepada pelanggan."),
                v("ssw_f4", "交差汚染", "こうさおせん", "kousa osen", "Kontaminasi silang (mentah vs matang)", "SSW", "SSW", "肉と野菜でまな板を分けて交差汚染を防ぎます。", "Pisahkan talenan daging & sayur untuk cegah kontaminasi silang."),
                v("ssw_f5", "先入れ先出し", "さきいれさきだし", "sakiire sakidashi", "Prinsip FIFO (masuk duluan dipakai duluan)", "SSW", "SSW", "食材は先入れ先出しを徹底します。", "Terapkan FIFO secara ketat pada stok bahan."),
                v("ssw_f6", "異物混入", "いぶつこんにゅう", "ibutsu konnyuu", "Kontaminasi benda asing (rambut/plastik)", "SSW", "SSW", "帽子とローラーで異物混入を防ぎます。", "Cegah kontaminasi benda asing dengan topi dan roller."),
                v("ssw_f7", "解凍", "かいとう", "kaitou", "Pencairan bahan makanan beku", "SSW", "SSW", "冷凍肉は冷蔵庫の中で衛生的に解凍します。", "Cairkan daging beku secara higienis di dalam kulkas."),
                v("ssw_f8", "復唱", "ふくしょう", "fukushou", "Mengulang kembali pesanan pelanggan", "SSW", "SSW", "ご注文を復唱させていただきます。", "Izinkan saya mengulang kembali pesanan Anda."),
                v("ssw_f9", "衛生管理", "えいせいかんり", "eisei kanri", "Manajemen kebersihan & sanitasi HACCP", "SSW", "SSW", "毎日の温度記録は衛生管理の基本です。", "Pencatatan suhu harian adalah dasar sanitasi HACCP."),
                v("ssw_f10", "クレーム対応", "くれーむたいおう", "kureemu taiou", "Penanganan keluhan pelanggan", "SSW", "SSW", "クレーム対応ではまず誠実にお詫びします。", "Saat menangani keluhan, minta maaf dengan tulus dulu.")
            ),
            safetyPhrases = listOf(
                "いらっしゃいませ！何名様でしょうか。" to "Selamat datang! Untuk berapa orang?",
                "少々お待ちくださいませ。" to "Mohon tunggu sebentar.",
                "お熱いのでお気をつけください。" to "Hati-hati karena piring/makanan ini panas.",
                "お待たせいたしました。ご注文の品でございます。" to "Terima kasih sudah menunggu. Ini pesanan Anda.",
                "アレルギーのある食材はございますか。" to "Apakah ada bahan makanan yang menyebabkan alergi?"
            )
        ),
        SswSector(
            id = "ssw_agri",
            code = "SSW_AGRI",
            titleId = "Nougyou (Pertanian & Peternakan)",
            titleJp = "農業・耕種・畜産",
            descriptionId = "Kosakata lengkap budidaya tanaman rumah kaca, tanah/pH, pemupukan, panen/sortir, pestisida aman, dan K3 alat berat pertanian untuk ASAT.",
            examInfo = "Ujian Resmi ASAT: 70 Soal (35 Budidaya & Tanah + 35 Pestisida & K3) • 60 Menit • Lulus ≥60%",
            vocabList = listOf(
                v("ssw_a1", "収穫", "しゅうかく", "shuukaku", "Panen hasil pertanian", "SSW", "SSW", "朝早くからトマトを収穫します。", "Memanen tomat sejak pagi hari."),
                v("ssw_a2", "農薬", "のうやく", "nouyaku", "Pestisida pertanian", "SSW", "SSW", "農薬をまくときはマスクと手袋をつけます。", "Pakai masker dan sarung tangan saat menyemprot pestisida."),
                v("ssw_a3", "肥料", "ひりょう", "hiryou", "Pupuk tanaman (N-P-K)", "SSW", "SSW", "決められた量の肥料を与えます。", "Memberikan pupuk sesuai takaran yang ditentukan."),
                v("ssw_a4", "ビニールハウス", "びにーるはうす", "biniiru hausu", "Rumah kaca (Greenhouse)", "SSW", "SSW", "ビニールハウスの中の温度を管理します。", "Mengatur suhu di dalam rumah kaca."),
                v("ssw_a5", "連作障害", "れんさくしょうがい", "rensaku shougai", "Gangguan tanam monokultur berulang", "SSW", "SSW", "輪作を行って連作障害を防ぎます。", "Lakukan rotasi tanaman untuk mencegah gangguan tanam berulang."),
                v("ssw_a6", "選別・出荷", "せんべつ・しゅっか", "senbetsu / shukka", "Sortir mutu & pengiriman panen", "SSW", "SSW", "サイズごとに選別してから出荷します。", "Sortir per ukuran sebelum dikirim ke pasar."),
                v("ssw_a7", "堆肥", "たいひ", "taihi", "Pupuk kompos organik", "SSW", "SSW", "完熟した堆肥を土に混ぜ込みます。", "Campurkan kompos yang sudah matang sempurna ke tanah."),
                v("ssw_a8", "灌水", "かんすい", "kansui", "Penyiraman / Irigasi tanaman", "SSW", "SSW", "夏は朝涼しいうちに灌水を行います。", "Musim panas menyiram saat udara pagi masih sejuk."),
                v("ssw_a9", "除草", "じょそう", "josou", "Penyiangan gulma/rumput liar", "SSW", "SSW", "こまめに除草して害虫の発生を抑えます。", "Rutin menyiangi gulma untuk menekan hama."),
                v("ssw_a10", "希釈倍数", "きしゃくばいすう", "kishaku baisuu", "Rasio pengenceran pestisida pada label", "SSW", "SSW", "ラベルの希釈倍数を正確に守って薄めます。", "Encerkan pestisida tepat sesuai rasio pada label.")
            ),
            safetyPhrases = listOf(
                "熱中症に気をつけて水を飲みましょう。" to "Waspada heatstroke, mari minum air secara rutin.",
                "機械を止めてから掃除してください。" to "Matikan mesin terlebih dahulu sebelum membersihkan.",
                "農薬散布は風上から行います。" to "Penyemprotan pestisida dilakukan dari arah datangnya angin.",
                "ハウスが暑いので換気を開けましょう。" to "Rumah kaca panas, ayo buka ventilasinya.",
                "脚立の天板には乗らないでください。" to "Jangan berdiri di anak tangga paling atas."
            )
        ),
        SswSector(
            id = "ssw_tech",
            code = "SSW_TECH",
            titleId = "Seizou (Manufaktur & K3 Pabrik)",
            titleJp = "素形材・産業機械・製造",
            descriptionId = "Istilah 5S (Seiri-Seiton-Seisou-Seiketsu-Shitsuke), KYT, Lockout-Tagout, Hiyari-Hatto, Ho-Ren-So, alat ukur presisi, dan inspeksi QC.",
            examInfo = "Ujian Resmi: 45 Soal (23 Keselamatan K3 + 22 5S, QC & Komunikasi) • 60 Menit • Lulus ≥65%",
            vocabList = listOf(
                v("ssw_t1", "報連相", "ほうれんそう", "hourensou", "Lapor (Houkoku), Hubungi (Renraku), Konsultasi (Soudan)", "SSW", "SSW", "異常があったらすぐ報連相を徹底します。", "Jika ada kejanggalan segera lakukan Ho-Ren-So."),
                v("ssw_t2", "不良品", "ふりょうひん", "furyouhin", "Produk cacat / NG", "SSW", "SSW", "不良品を見つけたら赤い箱に入れます。", "Jika menemukan produk cacat masukkan ke kotak merah."),
                v("ssw_t3", "保護具", "ほごぐ", "hogogu", "APD (helm, kacamata, earplug, safety shoes)", "SSW", "SSW", "工場内では必ず保護具を着用します。", "Wajib mengenakan APD di dalam area pabrik."),
                v("ssw_t4", "ヒヤリハット", "ひやりはっと", "hiyari hatto", "Insiden nyaris celaka (Near-miss)", "SSW", "SSW", "ヒヤリハットを共有して事故を防ぎます。", "Berbagi laporan nyaris celaka untuk mencegah kecelakaan."),
                v("ssw_t5", "整理・整頓", "せいり・せいとん", "seiri / seiton", "Pilah buang tak perlu & tata rapi (5S)", "SSW", "SSW", "工具は整理整頓して定位置に戻します。", "Pilah dan kembalikan perkakas ke posisi tetap."),
                v("ssw_t6", "作業手順書", "さぎょうてじゅんしょ", "sagyou tejunsho", "Lembar standar prosedur kerja (SOP)", "SSW", "SSW", "必ず作業手順書通りに機械を操作します。", "Operasikan mesin persis sesuai lembar SOP."),
                v("ssw_t7", "指差し呼称", "ゆびさしこしょう", "yubisashi koshou", "Tunjuk dan sebut konfirmasi keselamatan", "SSW", "SSW", "スイッチを入れる前に指差し呼称をします。", "Lakukan tunjuk-sebut sebelum menyalakan sakelar."),
                v("ssw_t8", "巻き込まれ", "まきこまれ", "makikomare", "Kecelakaan terlilit mesin berputar", "SSW", "SSW", "回転機械では軍手を外し巻き込まれを防ぎます。", "Lepas sarung tangan kain di mesin berputar agar tidak terlilit."),
                v("ssw_t9", "ノギス", "のぎす", "nogisu", "Jangka sorong (Vernier caliper)", "SSW", "SSW", "ノギスを使って部品の寸法を測ります。", "Mengukur dimensi komponen memakai jangka sorong."),
                v("ssw_t10", "検品・納期", "けんぴん・のうき", "kenpin / nouki", "Inspeksi mutu & tenggat pengiriman", "SSW", "SSW", "納期を守るため正確に検品を進めます。", "Lakukan inspeksi akurat demi menjaga tenggat kirim.")
            ),
            safetyPhrases = listOf(
                "指差し確認、よし！" to "Tunjuk dan sebut konfirmasi, AMAN!",
                "非常停止ボタンを押してください！" to "Tekan tombol berhenti darurat!",
                "電源を切ってロックアウトを確認します。" to "Matikan daya dan pastikan lockout terpasang.",
                "不良品が出たのでリーダーに報告します。" to "Ada produk cacat, saya segera lapor pemimpin lini.",
                "安全通路を歩いてフォークリフトに注意します。" to "Jalan di jalur hijau dan waspada forklift."
            )
        ),
        SswSector(
            id = "ssw_hotel",
            code = "SSW_HOTEL",
            titleId = "Shukuhaku (Perhotelan)",
            titleJp = "宿泊業・フロント",
            descriptionId = "Bahasa sopan resepsionis (Keigo), check-in/out & UU paspor tamu asing, housekeeping bed-making, lost & found, serta evakuasi darurat hotel.",
            examInfo = "Ujian Resmi: 45 Soal (23 Front Desk & Hospitality + 22 Housekeeping & K3) • 60 Menit • Lulus ≥65%",
            vocabList = listOf(
                v("ssw_h1", "予約確認", "よやくかくにん", "yoyaku kakunin", "Konfirmasi reservasi tamu", "SSW", "SSW", "ご予約のお名前をお伺いできますか。", "Bolehkah saya mengetahui nama reservasi Anda?"),
                v("ssw_h2", "客室清掃", "きゃくしつせいそう", "kyakushitsu seisou", "Pembersihan kamar tamu", "SSW", "SSW", "チェックアウト後に客室清掃を行います。", "Melakukan pembersihan kamar setelah check-out."),
                v("ssw_h3", "忘れ物", "わすれもの", "wasuremono", "Barang tertinggal (Lost & Found)", "SSW", "SSW", "お部屋に忘れ物がないか確認します。", "Memeriksa apakah ada barang tertinggal di kamar."),
                v("ssw_h4", "荷物預かり", "にもつあずかり", "nimotsu azukari", "Layanan penitipan koper/bagasi", "SSW", "SSW", "チェックイン前でもお荷物をお預かりいたします。", "Kami melayani penitipan koper meski sebelum check-in."),
                v("ssw_h5", "領収書", "りょうしゅうしょ", "ryoushuusho", "Kuitansi resmi pembayaran hotel", "SSW", "SSW", "領収書の宛名はいかがいたしましょうか。", "Atas nama siapa kuitansi ini ditulis?"),
                v("ssw_h6", "禁煙ルーム", "きんえんるーむ", "kin'en ruumu", "Kamar bebas rokok", "SSW", "SSW", "禁煙ルームをご用意しております。", "Kami telah menyiapkan kamar bebas rokok."),
                v("ssw_h7", "ベッドメイク", "べっどめいく", "beddo meiku", "Merapikan tempat tidur standar hotel", "SSW", "SSW", "しわが出ないよう丁寧にベッドメイクします。", "Merapikan tempat tidur rapi tanpa kerutan."),
                v("ssw_h8", "アメニティ", "あめにてぃ", "ameniti", "Perlengkapan kamar (sikat gigi, handuk, sabun)", "SSW", "SSW", "不足しているアメニティを補充します。", "Mengisi ulang amenitas kamar yang kurang."),
                v("ssw_h9", "非常階段", "ひじょうかいだん", "hijou kaidan", "Tangga darurat kebakaran", "SSW", "SSW", "火災時はエレベーターを使わず非常階段へ案内します。", "Saat kebakaran arahkan ke tangga darurat, bukan lift."),
                v("ssw_h10", "個人情報保護", "こじんじょうほうほご", "kojin jouhou hogo", "Perlindungan privasi & data tamu", "SSW", "SSW", "個人情報保護のため部屋番号は口頭で大きく言いません。", "Demi privasi, jangan menyebut nomor kamar dengan suara keras.")
            ),
            safetyPhrases = listOf(
                "かしこまりました。すぐにお持ちいたします。" to "Baik, dimengerti. Akan segera saya bawakan.",
                "大変申し訳ございません。" to "Kami mohon maaf yang sebesar-besarnya.",
                "恐れ入りますが、パスポートをご提示いただけますでしょうか。" to "Mohon maaf, bolehkah menunjukkan paspor Anda?",
                "清掃でございます。失礼いたします。" to "Permisi, dari petugas kebersihan kamar.",
                "お気をつけていってらっしゃいませ。" to "Hati-hati di jalan, semoga hari Anda menyenangkan."
            )
        )
    )
}
