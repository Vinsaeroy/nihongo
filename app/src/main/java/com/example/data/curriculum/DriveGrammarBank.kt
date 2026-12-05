package com.example.data.curriculum

import com.example.data.model.GrammarEntry

/**
 * 20 pola tata bahasa & panduan struktur kalimat dari Modul 1 (Bab 1–25), Modul 2 (Partikel, Ko-So-A-Do & Kata Sambung),
 * Modul 3 (Pola Membentuk & Menggabungkan Kalimat), Modul 4 (Golongan KK 1-2-3 & Pengecualian), dan Modul 8 (Bentuk Waktu).
 */
internal object DriveGrammarBank {

    private fun g(
        id: String, pat: String, read: String, lvl: String, mean: String,
        form: String, exp: String, exJp: String, exId: String
    ) = GrammarEntry(id, pat, read, lvl, mean, form, exp, exJp, exId)

    val extraGrammar: List<GrammarEntry> = listOf(
        // ==================== N5 (17 pola inti dari Modul 1, 2, 3 & 8) ====================
        g(
            "gr_drv_1", "Urutan Emas Kalimat (SOV)", "Topik + Waktu + Tempat + Objek + KK", "N5",
            "Struktur dasar membentuk kalimat bahasa Jepang yang alami",
            "[Topik は] + [Waktu に] + [Tempat で] + [Objek を] + [Kata Kerja di AKHIR]",
            "Aturan emas kalimat Jepang: predikat/kata kerja SELALU di paling akhir. Bagian depan boleh ditukar urutannya asalkan partikelnya tetap menempel pada kata yang tepat.",
            "私は毎朝7時に台所でパンを食べます。",
            "Setiap pagi jam 7 saya makan roti di dapur."
        ),
        g(
            "gr_drv_2", "Partikel は vs が", "wa vs ga", "N5",
            "Membedakan penanda topik umum (は) dan subjek fokus/info baru (が)",
            "Topik yang sudah dikenal + は | Subjek fokus / jawaban kata tanya / fenomena alam + が",
            "Pakai は untuk membahas topik umum ('Kalau soal X...'); pakai が untuk menjawab pertanyaan siapa/apa, keberadaan (あります/います), atau hal yang baru terlihat (雨が降っています).",
            "誰が来ましたか。田中さんが来ました。",
            "Siapa yang datang? Tuan Tanaka yang datang."
        ),
        g(
            "gr_drv_3", "Kata Tunjuk こ・そ・あ・ど", "ko / so / a / do", "N5",
            "Ini (dekat pembicara), itu (dekat lawan), itu jauh, mana?",
            "これ/それ/あれ/どれ (benda) | この/その/あの/どの + KB | ここ/そこ/あそこ/どこ (tempat) | こちら/そちら/あちら/どちら (arah/sopan)",
            "こ = dekat saya; そ = dekat lawan bicara; あ = jauh dari keduanya; ど = kata tanya. Bentuk こちら dipakai untuk menunjuk arah/orang secara sopan.",
            "このかばんは私のです。あそこが受付です。",
            "Tas ini milik saya. Di sebelah sana adalah resepsionis."
        ),
        g(
            "gr_drv_4", "Bentuk Waktu: Sekarang, Lampau & Akan", "Non-lampau vs Lampau", "N5",
            "Bahasa Jepang hanya punya 2 bentuk waktu: non-lampau & lampau",
            "KK: ます/ません → ました/ませんでした | KS-い: い/くない → かった/くなかった | KS-な/KB: です → でした / じゃありませんでした",
            "Tidak ada kata khusus 'will' (akan); masa depan cukup ditunjukkan keterangan waktu (明日, 来週) dengan bentuk non-lampau. Lampau selalu berubah di akhir kalimat.",
            "昨日は雨でしたが、明日は晴れます。",
            "Kemarin hujan, tetapi besok akan cerah."
        ),
        g(
            "gr_drv_5", "Kapan Memakai Partikel に untuk Waktu?", "Aturan waktu + に", "N5",
            "Membedakan keterangan waktu yang wajib に dan yang dilarang pakai に",
            "PAKAI に: jam (7時に), hari (月曜日に), tanggal/bulan (5月に) | TANPA に: 今日, 明日, 昨日, 毎日, 来週, 今年, いつ",
            "Kesalahan paling sering pemula adalah menulis '明日に' atau '毎日に'. Keterangan waktu relatif yang bergeser tiap hari TIDAK memakai partikel に.",
            "来週の月曜日に面接があります。",
            "Hari Senin minggu depan ada wawancara."
        ),
        g(
            "gr_drv_6", "Partikel や・とか (Contoh Sebagian)", "ya ... nado / toka", "N5",
            "Dan lain-lain (menyebut beberapa contoh benda/kegiatan)",
            "KB 1 + や + KB 2 (+ など) | Kasual: A とか B とか",
            "Berbeda dengan と yang menyebutkan daftar lengkap, や dan とか menandakan masih ada contoh lain selain yang disebutkan.",
            "スーパーでりんごやバナナなどを買いました。",
            "Di supermarket saya membeli apel, pisang, dan lain-lain."
        ),
        g(
            "gr_drv_7", "Partikel まで vs までに", "made vs made ni", "N5",
            "Sampai terus-menerus (まで) vs Paling lambat / tenggat (までに)",
            "Waktu + まで (durasi berlangsung terus) | Waktu + までに (batas akhir selesai sekali)",
            "Sangat sering jadi jebakan ujian JLPT & JFT! '5時まで働きます' = bekerja sampai jam 5; '5時までに提出します' = dikumpulkan paling lambat jam 5.",
            "書類は金曜日の五時までに提出してください。",
            "Tolong kumpulkan dokumen paling lambat hari Jumat jam 5."
        ),
        g(
            "gr_drv_8", "Partikel ぐらい vs ごろ", "gurai vs goro", "N5",
            "Kira-kira durasi/jumlah (ぐらい) vs Sekitar titik waktu (ごろ)",
            "Durasi / Jumlah + ぐらい (1時間ぐらい, 10人ぐらい) | Titik waktu + ごろ (7時ごろ, 来月ごろ)",
            "Jangan tertukar: ごろ hanya untuk titik waktu jam/tanggal/bulan; ぐらい untuk lama waktu, jarak, atau jumlah benda/uang.",
            "毎朝六時ごろ起きて、三十分ぐらい走ります。",
            "Setiap pagi bangun sekitar jam 6, lalu berlari kira-kira 30 menit."
        ),
        g(
            "gr_drv_9", "Partikel Akhir ね・よ・よね", "ne / yo / yone", "N5",
            "Nuansa ramah akhir kalimat percakapan sehari-hari",
            "Kalimat + ね (ya kan / konfirmasi) | + よ (lho / info baru) | + よね (iya kan / minta setuju)",
            "Menambahkan ね membuat percakapan jauh lebih hangat dan alami; よ menegaskan informasi yang belum diketahui lawan bicara.",
            "今日は本当に暑いですね。水を飲んだほうがいいですよ。",
            "Hari ini benar-benar panas ya. Sebaiknya minum air lho."
        ),
        g(
            "gr_drv_10", "Partikel だけ vs しか (+ Negatif)", "dake vs shika ... nai", "N5",
            "Hanya ~ (netral) vs Cuma ~ (bernuansa sedikit/kurang)",
            "KB + だけ (+ positif/negatif) | KB + しか + WAJIB Predikat Negatif (〜ない / 〜ません)",
            "しか selalu berpasangan dengan bentuk negatif namun maknanya 'hanya/cuma' dengan rasa kurang dari harapan.",
            "財布に千円しかありません。",
            "Di dompet cuma ada 1.000 yen."
        ),
        g(
            "gr_drv_11", "Menyambung Kata Sifat & Benda (〜くて / 〜で)", "kute / de", "N5",
            "Menggabungkan 2 kata sifat atau kata benda dalam satu kalimat",
            "KS-い (buang い) + くて | KS-な / KB + で",
            "Gunakan pola ini untuk mendeskripsikan dua sifat sekaligus secara ringkas tanpa mengulang kalimat baru.",
            "この店は安くておいしいです。駅も近くて便利です。",
            "Toko ini murah dan enak. Stasiun juga dekat dan praktis."
        ),
        g(
            "gr_drv_12", "〜に 行きます / 来ます (Tujuan Pergi)", "ni ikimasu / kimasu", "N5",
            "Pergi / datang dengan tujuan melakukan ~",
            "KK bentuk ます (buang ます) / KB aktivitas + に + 行きます・来ます・帰ります",
            "Menunjukkan maksud perjalanan secara singkat (Bab 13 Minna no Nihongo).",
            "週末に友達と映画を見に行きます。",
            "Akhir pekan saya pergi menonton film bersama teman."
        ),
        g(
            "gr_drv_13", "あげます / もらいます / くれます", "agemasu / moraimasu / kuremasu", "N5",
            "Memberi & menerima benda/hadiah sesuai sudut pandang",
            "A は B に + あげます (memberi ke orang lain) | くれます (orang memberi ke saya) | もらいます (menerima dari B に/から)",
            "Pengecualian penting: jangan pakai あげます bila penerimanya 'saya/keluarga saya' — wajib pakai くれます!",
            "誕生日に友達からきれいな時計をもらいました。",
            "Saat ulang tahun saya menerima jam yang bagus dari teman."
        ),
        g(
            "gr_drv_14", "Bentuk Biasa / Kasual (普通形)", "futsuukei", "N5",
            "Gaya bahasa santai untuk teman akrab & pembentuk pola tata bahasa",
            "ます→Kamus | ません→ない | ました→た | ませんでした→なかった | です→だ (KS-い buang です saja)",
            "Selain untuk bicara akrab dengan teman/keluarga, Bentuk Biasa WAJIB dikuasai karena dipakai di depan 〜と思います, 〜から, 〜とき, 〜んです, dan anak kalimat.",
            "明日、時間ある？一緒にご飯食べない？",
            "Besok ada waktu? Mau makan bareng nggak?"
        ),
        g(
            "gr_drv_15", "Anak Kalimat Penerang Kata Benda", "Bentuk Biasa + Kata Benda", "N5",
            "Menerangkan Kata Benda dengan kalimat ('yang ~')",
            "[Kalimat Bentuk Biasa (subjek pakai が/の)] + Kata Benda",
            "Dalam bahasa Jepang, keterangan 'yang ~' diletakkan SEBELUM kata bendanya, bukan sesudahnya seperti di bahasa Indonesia!",
            "これは昨日スーパーで買ったケーキです。",
            "Ini adalah kue yang kemarin saya beli di supermarket."
        ),
        g(
            "gr_drv_16", "〜とき (Ketika / Saat ~)", "toki", "N5",
            "Menyatakan momen waktu terjadinya suatu peristiwa",
            "KK Kamus/た/ない / KS-い / KS-な+な / KB+の + とき",
            "Perhatikan bedanya: KK Kamus + とき (sebelum/saat akan melakukan) vs KK た + とき (setelah selesai melakukan).",
            "道が分からないとき、駅の人に聞きます。",
            "Ketika tidak tahu jalan, saya bertanya kepada petugas stasiun."
        ),
        g(
            "gr_drv_17", "〜ても / 〜でも (Meskipun ~)", "temo / demo", "N5",
            "Meskipun / Biarpun ~ (syarat kontras)",
            "KK bentuk て + も | KS-い → 〜くても | KS-な / KB + でも",
            "Menunjukkan bahwa hasil pada kalimat belakang tetap terjadi meskipun ada hambatan di kalimat depan.",
            "雨が降っても、明日の試合は行います。",
            "Meskipun turun hujan, pertandingan besok tetap dilaksanakan."
        ),

        // ==================== N4 (3 pola kunci dari Modul 2, 3 & 4) ====================
        g(
            "gr_drv_18", "Pengecualian KK Golongan 1 (-iru / -eru)", "Reigai Godan (-iru/-eru)", "N4",
            "Kata kerja berakhiran -iru/-eru yang ternyata Golongan 1 (bukan G2!)",
            "Wajib hafal: 帰る(かえる→かえります), 切る(きる→きります), 走る(はしる→はしります), 知る(しる), 入る(はいる), 要る(いる), 減る(へる), 滑る(すべる)",
            "Meski bunyinya -iru/-eru seperti Golongan 2, kata-kata ini berubah mengikuti Golongan 1: 帰る→帰って/帰らない (BUKAN 帰て/帰ない)!",
            "家に帰ってから、野菜を切って料理を作ります。",
            "Setelah pulang ke rumah, saya memotong sayur lalu membuat masakan."
        ),
        g(
            "gr_drv_19", "Mengubah Jenis Kata (〜くなる / 〜になる / 〜さ)", "ku naru / ni naru / sa", "N4",
            "Menyatakan perubahan keadaan ('menjadi ~') & membentuk kata benda",
            "KS-い→〜くなる (menjadi) / 〜くする (membuat jadi) / 〜さ (tingkat: 高さ) | KS-な/KB + になる / にする",
            "Sangat berguna untuk menceritakan kemajuan belajar, perubahan cuaca, atau ukuran benda.",
            "毎日練習して、日本語が前より上手になりました。",
            "Dengan berlatih tiap hari, bahasa Jepang saya menjadi lebih mahir dari sebelumnya."
        ),
        g(
            "gr_drv_20", "Kata Sambung Penting (接続詞)", "Setsuzokushi (Soshite, Demo, Dakara...)", "N4",
            "Penghubung antarkalimat agar percakapan & esai mengalir alami",
            "そして(lalu) • それから(setelah itu) • でも/しかし(tetapi) • だから/それで(oleh karena itu) • それに(selain itu) • または(atau)",
            "Menguasai kata sambung sangat penting untuk lulus bagian Dokkai (membaca) dan wawancara Mensetsu SSW.",
            "仕事は大変です。しかし、毎日新しいことを学べて楽しいです。",
            "Pekerjaannya berat. Akan tetapi, setiap hari bisa belajar hal baru sehingga menyenangkan."
        )
    )
}
