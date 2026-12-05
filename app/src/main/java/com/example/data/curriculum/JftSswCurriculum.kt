package com.example.data.curriculum

import com.example.data.model.JftModule
import com.example.data.model.SswSector
import com.example.data.model.VocabEntry

object JftSswCurriculum {
    val jftModules: List<JftModule> = listOf(
        JftModule(
            id = "jft_mod_1",
            title = "Perkenalan & Kehidupan Harian",
            sectionTag = "Moji & Goi (Huruf & Kosakata)",
            topicJp = "自己紹介・毎日の生活",
            descriptionId = "Kuasai kosakata Irodori A2 tentang tempat tinggal, belanja di konbini, jadwal shift, dan membuang sampah sesuai aturan Jepang.",
            keyExpressions = listOf(
                VocabEntry("jft_v1", "燃えるゴミ", "もえるごみ", "moeru gomi", "Sampah mudah terbakar", "JFT_A2", "JFT", "燃えるゴミは火曜日と金曜日です。", "Sampah mudah terbakar hari Selasa dan Jumat."),
                VocabEntry("jft_v2", "温める", "あたためる", "atatameru", "Menghangatkan (bento/makanan)", "JFT_A2", "JFT", "お弁当を温めますか。", "Apakah bentonya mau dihangatkan?"),
                VocabEntry("jft_v3", "シフト", "しふと", "shifuto", "Jadwal shift kerja", "JFT_A2", "JFT", "来週のシフトを確認しました。", "Saya sudah mengecek jadwal shift minggu depan."),
                VocabEntry("jft_v4", "割り勘", "わりかん", "warikan", "Patungan / Bayar masing-masing", "JFT_A2", "JFT", "食事代は割り勘にしましょう。", "Mari kita patungan untuk biaya makan.")
            ),
            tipsId = "Di JFT-Basic bagian Moji & Goi, perhatikan cara baca Kanji papan petunjuk seperti 入口 (iriguchi), 出口 (deguchi), 禁煙 (kin'en), dan 営業中 (eigyouchuu)."
        ),
        JftModule(
            id = "jft_mod_2",
            title = "Percakapan Klinik, Bank & Kantor Kota",
            sectionTag = "Kaiwa & Hyougen (Percakapan)",
            topicJp = "病院・市役所での会話",
            descriptionId = "Ekspresi praktis saat menjelaskan gejala sakit ke dokter, mengurus kartu Zairyu di Shiyakusho, atau meminta izin cuti ke atasan.",
            keyExpressions = listOf(
                VocabEntry("jft_v5", "保険証", "ほけんしょう", "hokenshou", "Kartu asuransi kesehatan", "JFT_A2", "JFT", "受付に保険証を出してください。", "Tolong serahkan kartu asuransi di resepsionis."),
                VocabEntry("jft_v6", "吐き気", "はきけ", "hakike", "Rasa mual", "JFT_A2", "JFT", "昨日から熱と吐き気があります。", "Sejak kemarin saya demam dan mual."),
                VocabEntry("jft_v7", "在留カード", "ざいりゅうかーど", "zairyuu kaado", "Kartu izin tinggal (Residence Card)", "JFT_A2", "JFT", "在留カードはいつも持ち歩きます。", "Kartu Zairyu selalu dibawa ke mana-mana."),
                VocabEntry("jft_v8", "遅刻する", "ちこくする", "chikoku suru", "Terlambat", "JFT_A2", "JFT", "電車が遅れて、少し遅刻しそうです。", "Kereta telat, sepertinya saya akan sedikit terlambat.")
            ),
            tipsId = "Pada soal Kaiwa JFT-Basic, pilih respon yang sopan dan natural sesuai hubungan pembicara (atasan vs teman dekat)."
        ),
        JftModule(
            id = "jft_mod_3",
            title = "Pengumuman Stasiun & Instruksi Atasan",
            sectionTag = "Choukai (Mendengarkan)",
            topicJp = "アナウンス・職場の指示",
            descriptionId = "Latih menangkap informasi kunci: jam buka, nomor peron, barang yang harus dibawa, dan perubahan jadwal secara cepat.",
            keyExpressions = listOf(
                VocabEntry("jft_v9", "乗り換える", "のりかえる", "norikaeru", "Transit / Ganti kereta", "JFT_A2", "JFT", "次の駅で地下鉄に乗り換えてください。", "Silakan pindah ke kereta bawah tanah di stasiun berikutnya."),
                VocabEntry("jft_v10", "持ち物", "もちもの", "mochimono", "Barang bawaan wajib", "JFT_A2", "JFT", "明日の持ち物は筆記用具とタオルです。", "Barang bawaan besok adalah alat tulis dan handuk."),
                VocabEntry("jft_v11", "中止", "ちゅうし", "chuushi", "Dibatalkan", "JFT_A2", "JFT", "雨のため、バーベキューは中止になりました。", "Karena hujan, barbekyu dibatalkan.")
            ),
            tipsId = "Tips Choukai JFT: Jangan terpaku pada 1 kata yang tidak dimengerti. Fokus pada 5W1H: いつ (kapan), どこ (di mana), だれ (siapa), なに (apa)."
        ),
        JftModule(
            id = "jft_mod_4",
            title = "Membaca Poster, Memo & Chat Kerja",
            sectionTag = "Dokkai (Pemahaman Bacaan)",
            topicJp = "お知らせ・メール・メモ",
            descriptionId = "Memahami pengumuman apartemen (pemadaman air/listrik), memo pekerjaan, label kemasan, dan pesan LINE dari rekan kerja.",
            keyExpressions = listOf(
                VocabEntry("jft_v12", "断水", "だんすい", "dansui", "Air mati / Penghentian aliran air", "JFT_A2", "JFT", "点検のため午後二時まで断水します。", "Karena inspeksi, air mati hingga jam 2 siang."),
                VocabEntry("jft_v13", "賞味期限", "しょうみきげん", "shoumi kigen", "Tanggal baik sebelum (Best Before)", "JFT_A2", "JFT", "賞味期限を確認してから使います。", "Gunakan setelah mengecek tanggal kedaluwarsa."),
                VocabEntry("jft_v14", "申し込み", "もうしこみ", "moushikomi", "Pendaftaran / Pengajuan", "JFT_A2", "JFT", "参加の申し込みは金曜日までです。", "Pendaftaran keikutsertaan sampai hari Jumat.")
            ),
            tipsId = "Untuk lulus JFT-Basic A2, Anda membutuhkan skor total minimal 200 dari 250 poin (tidak ada nilai mati per bagian)."
        )
    )

    val sswSectors: List<SswSector> = listOf(
        SswSector(
            id = "ssw_kaigo",
            code = "SSW_KAIGO",
            titleId = "Kaigo (Perawat Lansia)",
            titleJp = "介護・特定技能",
            descriptionId = "Kuasai istilah keperawatan lansia, komunikasi lembut (Koe-kake), prosedur mandi/makan/mobilitas, serta anatomi dasar untuk ujian Nursing Care Skills & Japanese.",
            examInfo = "Ujian: Skills Evaluation Test (45 soal, lulus >=60%) + Nursing Care Japanese (15 soal, lulus >=60%)",
            vocabList = listOf(
                VocabEntry("ssw_k1", "利用者", "りようしゃ", "riyousha", "Pengguna layanan / Lansia penghuni panti", "SSW", "SSW", "利用者様の体調を確認します。", "Memeriksa kondisi fisik lansia."),
                VocabEntry("ssw_k2", "移乗", "いじょう", "ijou", "Memindahkan tubuh (mis. tempat tidur ke kursi roda)", "SSW", "SSW", "ベッドから車椅子へ移乗します。", "Memindahkan dari tempat tidur ke kursi roda."),
                VocabEntry("ssw_k3", "誤嚥", "ごえん", "goen", "Tersedak masuk ke saluran napas", "SSW", "SSW", "誤嚥を防ぐため、ゆっくり食べてもらいます。", "Agar tidak tersedak, bantu makan secara perlahan."),
                VocabEntry("ssw_k4", "褥瘡", "じょくそう", "jokusou", "Luka dekubitus / luka baring", "SSW", "SSW", "褥瘡予防のため体位変換を行います。", "Melakukan ubah posisi tubuh untuk mencegah luka baring."),
                VocabEntry("ssw_k5", "入浴介助", "にゅうよくかいじょ", "nyuuyoku kaijo", "Pendampingan mandi", "SSW", "SSW", "入浴介助の前に湯温を測ります。", "Mengukur suhu air sebelum pendampingan mandi.")
            ),
            safetyPhrases = listOf(
                "お体の向きを変えますね。" to "Saya akan mengubah posisi tubuh Bapak/Ibu ya.",
                "ブレーキがかかっているか確認します。" to "Memastikan rem kursi roda sudah terkunci.",
                "無理をしないで、ゆっくり立ちましょう。" to "Jangan dipaksakan, mari berdiri perlahan."
            )
        ),
        SswSector(
            id = "ssw_food",
            code = "SSW_FOOD",
            titleId = "Gaishoku (Restoran & F&B)",
            titleJp = "外食業・飲食料品",
            descriptionId = "Pelajari hygiene HACCP, manajemen suhu makanan, pelayanan pelanggan (Sekkyaku Keigo), dan pencegahan keracunan makanan.",
            examInfo = "Ujian: Hygiene Control, Food Preparation, Customer Service (45 soal, lulus >=65%)",
            vocabList = listOf(
                VocabEntry("ssw_f1", "食中毒", "しょくちゅうどく", "shokuchuudoku", "Keracunan makanan", "SSW", "SSW", "食中毒予防の三原則は「つけない・増やさない・やっつける」。", "3 prinsip cegah keracunan: jangan tempelkan, jangan biakkan, musnahkan."),
                VocabEntry("ssw_f2", "中心温度", "ちゅうしんおんど", "chuushin ondo", "Suhu inti makanan (wajib >=75°C selama 1 menit)", "SSW", "SSW", "鶏肉の中心温度が75度以上か測ります。", "Ukur apakah suhu inti ayam minimal 75°C."),
                VocabEntry("ssw_f3", "アレルギー", "あれるぎー", "arerugii", "Alergi makanan (8 alergen wajib)", "SSW", "SSW", "アレルギーの有無をお客様に確認します。", "Konfirmasi ada tidaknya alergi kepada pelanggan."),
                VocabEntry("ssw_f4", "交差汚染", "こうさおせん", "kousa osen", "Kontaminasi silang (talenan mentah vs matang)", "SSW", "SSW", "肉と野菜でまな板を分けて交差汚染を防ぎます。", "Pisahkan talenan daging & sayur untuk cegah kontaminasi silang.")
            ),
            safetyPhrases = listOf(
                "いらっしゃいませ！何名様でしょうか。" to "Selamat datang! Untuk berapa orang?",
                "少々お待ちくださいませ。" to "Mohon tunggu sebentar.",
                "お熱いのでお気をつけください。" to "Hati-hati karena piring/makanan ini panas."
            )
        ),
        SswSector(
            id = "ssw_agri",
            code = "SSW_AGRI",
            titleId = "Nougyou (Pertanian & Peternakan)",
            titleJp = "農業・耕種・畜産",
            descriptionId = "Kosakata budidaya tanaman rumah kaca, pemupukan, panen, pestisida aman, dan keselamatan mesin pertanian.",
            examInfo = "Ujian: General Agriculture / Livestock (ASAT — 70 soal, lulus >=60%)",
            vocabList = listOf(
                VocabEntry("ssw_a1", "収穫", "しゅうかく", "shuukaku", "Panen", "SSW", "SSW", "朝早くからトマトを収穫します。", "Memanen tomat sejak pagi hari."),
                VocabEntry("ssw_a2", "農薬", "のうやく", "nouyaku", "Pestisida", "SSW", "SSW", "農薬をまくときはマスクと手袋をつけます。", "Pakai masker dan sarung tangan saat menyemprot pestisida."),
                VocabEntry("ssw_a3", "肥料", "ひりょう", "hiryou", "Pupuk", "SSW", "SSW", "決められた量の肥料を与えます。", "Memberikan pupuk sesuai takaran yang ditentukan."),
                VocabEntry("ssw_a4", "ビニールハウス", "びにーるはうす", "biniiru hausu", "Rumah kaca (Greenhouse)", "SSW", "SSW", "ビニールハウスの中の温度を管理します。", "Mengatur suhu di dalam rumah kaca.")
            ),
            safetyPhrases = listOf(
                "熱中症に気をつけて水を飲みましょう。" to "Waspada heatstroke, mari minum air secara rutin.",
                "機械を止めてから掃除してください。" to "Matikan mesin terlebih dahulu sebelum membersihkan."
            )
        ),
        SswSector(
            id = "ssw_tech",
            code = "SSW_TECH",
            titleId = "Seizou (Manufaktur & K3 Pabrik)",
            titleJp = "素形材・産業機械・製造",
            descriptionId = "Istilah 5S (Seiri, Seiton, Seisou, Seiketsu, Shitsuke), Hiyari Hatto, Ho-Ren-So, alat pelindung diri, dan inspeksi kualitas produk.",
            examInfo = "Ujian: Manufacturing Skills Evaluation (Teori + Praktik, K3 & QC)",
            vocabList = listOf(
                VocabEntry("ssw_t1", "報連相", "ほうれんそう", "hourensou", "Lapor (Hokoku), Hubungi (Renraku), Konsultasi (Soudan)", "SSW", "SSW", "異常があったらすぐ報連相を徹底します。", "Jika ada kejanggalan segera lakukan Ho-Ren-So."),
                VocabEntry("ssw_t2", "不良品", "ふりょうひん", "furyouhin", "Produk cacat / NG", "SSW", "SSW", "不良品を見つけたら赤い箱に入れます。", "Jika menemukan produk cacat masukkan ke kotak merah."),
                VocabEntry("ssw_t3", "保護具", "ほごぐ", "hogogu", "APD (Alat Pelindung Diri: helm, kacamata, earplug)", "SSW", "SSW", "工場内では必ず保護具を着用します。", "Wajib mengenakan APD di dalam area pabrik."),
                VocabEntry("ssw_t4", "ヒヤリハット", "ひやりはっと", "hiyari hatto", "Insiden nyaris celaka (Near-miss)", "SSW", "SSW", "ヒヤリハットを共有して事故を防ぎます。", "Berbagi laporan nyaris celaka untuk mencegah kecelakaan.")
            ),
            safetyPhrases = listOf(
                "指差し確認、よし！" to "Tunjuk dan sebut konfirmasi, AMAN!",
                "非常停止ボタンを押してください！" to "Tekan tombol berhenti darurat!"
            )
        ),
        SswSector(
            id = "ssw_hotel",
            code = "SSW_HOTEL",
            titleId = "Shukuhaku (Perhotelan)",
            titleJp = "宿泊業・フロント",
            descriptionId = "Bahasa sopan resepsionis (Keigo), check-in/check-out, pembersihan kamar (Bed-making), dan penanganan keluhan tamu.",
            examInfo = "Ujian: Accommodation Skills Test (Front, Public Relations, Hospitality, Restaurant)",
            vocabList = listOf(
                VocabEntry("ssw_h1", "予約確認", "よやくかくにん", "yoyaku kakunin", "Konfirmasi reservasi", "SSW", "SSW", "ご予約のお名前をお伺いできますか。", "Bolehkah saya mengetahui nama reservasi Anda?"),
                VocabEntry("ssw_h2", "客室清掃", "きゃくしつせいそう", "kyakushitsu seisou", "Pembersihan kamar tamu", "SSW", "SSW", "チェックアウト後に客室清掃を行います。", "Melakukan pembersihan kamar setelah check-out."),
                VocabEntry("ssw_h3", "忘れ物", "わすれもの", "wasuremono", "Barang tertinggal", "SSW", "SSW", "お部屋に忘れ物がないか確認します。", "Memeriksa apakah ada barang tertinggal di kamar.")
            ),
            safetyPhrases = listOf(
                "かしこまりました。すぐにお持ちいたします。" to "Baik, dimengerti. Akan segera saya bawakan.",
                "大変申し訳ございません。" to "Kami mohon maaf yang sebesar-besarnya."
            )
        )
    )
}
