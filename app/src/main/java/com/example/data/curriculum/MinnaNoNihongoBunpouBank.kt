package com.example.data.curriculum

import com.example.data.model.GrammarEntry

/**
 * 25 pola tata bahasa Minna no Nihongo II (Bab 26–50) yang melengkapi seluruh 50 Bab Minna no Nihongo I & II
 * (dari Bunpou Minna 1 & 2, Honsatsu & Honyaku). Total Bunpou di aplikasi menjadi 120 pola lengkap.
 */
internal object MinnaNoNihongoBunpouBank {

    private fun g(
        id: String, pat: String, read: String, lvl: String, mean: String,
        form: String, exp: String, exJp: String, exId: String
    ) = GrammarEntry(id, pat, read, lvl, mean, form, exp, exJp, exId)

    val extraGrammar: List<GrammarEntry> = listOf(
        // Bab 26
        g(
            "gr_mn2_1", "〜んです / 〜のです (Bab 26)", "n desu / no desu", "N4",
            "Menjelaskan alasan, keadaan, atau bertanya dengan nuansa penasaran",
            "Bentuk Biasa (KS-な / KB + な) + んです",
            "Sangat sering dipakai dalam percakapan sehari-hari untuk menjelaskan situasi/alasan (karena...) atau meminta klarifikasi dengan lembut.",
            "頭が痛いんです。少し休んでもいいですか。",
            "Kepala saya sedang sakit nih. Bolehkah saya istirahat sebentar?"
        ),
        g(
            "gr_mn2_2", "〜たらいいですか (Bab 26)", "tara ii desu ka", "N4",
            "Sebaiknya saya melakukan apa / bagaimana? (meminta saran)",
            "Kata Tanya (どこ・どう・何) + KK bentuk た + らいいですか",
            "Digunakan saat bingung dan ingin meminta petunjuk atau saran praktis dari lawan bicara.",
            "在留カードをなくしたとき、どうしたらいいですか。",
            "Ketika kehilangan kartu Zairyu, sebaiknya saya harus bagaimana?"
        ),
        // Bab 27
        g(
            "gr_mn2_3", "見えます / 聞こえます (Bab 27)", "miemasu / kikoemasu", "N4",
            "Terlihat / Terdengar secara alami (tanpa usaha sengaja)",
            "Objek + が + 見えます (terlihat) / 聞こえます (terdengar)",
            "Bedakan dengan bentuk potensial 見られます (bisa nonton karena kondisi/tiket) dan 聞けます (bisa mendengarkan). 見えます/聞こえます bersifat otomatis masuk ke mata/telinga.",
            "この部屋の窓から富士山が見えます。",
            "Dari jendela kamar ini Gunung Fuji terlihat."
        ),
        // Bab 28
        g(
            "gr_mn2_4", "〜し、〜し (Bab 28)", "shi ... shi", "N4",
            "Selain ~, juga ~ (menyebut beberapa alasan/sifat sekaligus)",
            "Bentuk Biasa + し、Bentuk Biasa + し、(それに〜)",
            "Dipakai untuk merangkai dua atau lebih kelebihan, kekurangan, atau alasan dari satu keputusan.",
            "この寮は駅に近いし、家賃も安いし、とても便利です。",
            "Asrama ini dekat stasiun, sewanya juga murah, jadi sangat nyaman."
        ),
        // Bab 29
        g(
            "gr_mn2_5", "KK Intransitif + 〜ています (Bab 29)", "jidoushi + te imasu", "N4",
            "Dalam keadaan ter~ (kondisi hasil peristiwa)",
            "Kata Benda + が + KK Intransitif (自動詞) bentuk て + います",
            "Menyatakan kondisi benda yang sedang terlihat sekarang (pintu terbuka, lampu menyala, mesin rusak, baju kotor).",
            "あ、ドアが開いていますよ。それに電気がついています。",
            "Eh, pintunya terbuka lho. Selain itu lampunya juga menyala."
        ),
        // Bab 31
        g(
            "gr_mn2_6", "〜つもりです / 〜予定です (Bab 31)", "tsumori desu / yotei desu", "N4",
            "Berencana pribadi (つもり) vs Dijadwalkan resmi (予定)",
            "KK Kamus / KK ない + つもりです | KK Kamus / KBの + 予定です",
            "つもり menyatakan niat kuat pembicara sendiri; 予定 menyatakan jadwal resmi yang sudah ditetapkan (penerbangan, rapat, proyek).",
            "来年、介護の資格を取るつもりです。",
            "Tahun depan saya berencana mengambil sertifikasi Kaigo."
        ),
        // Bab 32
        g(
            "gr_mn2_7", "〜でしょう (Bab 32)", "deshou", "N4",
            "Kemungkinan besar / Sepertinya ~ (perkiraan sopan)",
            "Bentuk Biasa (KS-な / KB tanpa だ) + でしょう",
            "Sering dipakai dalam prakiraan cuaca atau menyampaikan perkiraan sopan dengan tingkat keyakinan cukup tinggi.",
            "明日は全国的に晴れるでしょう。",
            "Besok kemungkinan besar akan cerah di seluruh negeri."
        ),
        // Bab 33
        g(
            "gr_mn2_8", "Bentuk Perintah (命令形) & Larangan (禁止形 〜な)", "meireikei / kinshikei", "N4",
            "Perintah tegas & larangan keras (rambu darurat/olahraga)",
            "Perintah G1: u→e (止まれ), G2: buang る+ろ (逃げろ), G3: しろ/こい | Larangan: KK Kamus + な (入るな)",
            "Jangan dipakai untuk berbicara sopan ke orang lain! WAJIB dipahami untuk membaca rambu lalu lintas, bahaya pabrik (立入禁止・触るな), dan seruan evakuasi.",
            "危ない！すぐに止まれ！機械に触るな！",
            "Bahaya! Segera berhenti! Jangan sentuh mesin!"
        ),
        g(
            "gr_mn2_9", "〜と書いてあります / 〜という意味です (Bab 33)", "to kaite arimasu / to iu imi desu", "N4",
            "Tertulis bahwa ~ / Artinya adalah ~",
            "Tulisan/Tanda + と書いてあります | Istilah + は「〜」という意味です",
            "Sangat berguna untuk menanyakan dan menjelaskan arti papan petunjuk, Kanji, atau label kemasan di Jepang.",
            "あそこに「非常口」と書いてあります。緊急の出口という意味です。",
            "Di sana tertulis 'Hijouguchi'. Artinya pintu keluar darurat."
        ),
        // Bab 34
        g(
            "gr_mn2_10", "〜とおりに (Bab 34)", "toori ni", "N4",
            "Persis sesuai dengan ~ (instruksi/contoh/SOP)",
            "KK Kamus / KK た / KBの + とおりに",
            "Pola wajib di tempat kerja SSW saat mengikuti manual SOP atau arahan senior tanpa menyimpang.",
            "私がやったとおりにやってみてください。",
            "Cobalah lakukan persis seperti yang saya lakukan."
        ),
        g(
            "gr_mn2_11", "〜ないで (Bab 34)", "naide", "N4",
            "Melakukan aksi 2 TANPA melakukan aksi 1",
            "KK bentuk ない + で、Kalimat 2",
            "Berbeda dengan 〜なくて (karena tidak ~), pola 〜ないで menekankan cara melakukan sesuatu tanpa menyertakan aksi 1.",
            "コーヒーに砂糖を入れないで飲みます。",
            "Saya minum kopi tanpa memasukkan gula."
        ),
        // Bab 35
        g(
            "gr_mn2_12", "Bentuk Syarat 〜ば & 〜ば〜ほど (Bab 35)", "ba / ba ... hodo", "N4",
            "Kalau ~ (syarat logis) / Makin ~ makin ~",
            "G1: u→e+ば (行けば), G2: buang る+れば, G3: すれば/くれば, KS-い→ければ | Aば Aほど B",
            "〜ば menyatakan syarat logis umum ('kalau tekan tombol ini, pintu buka'). Pola 〜ば〜ほど berarti 'semakin ~ semakin ~'.",
            "日本語は練習すればするほど上手になります。",
            "Bahasa Jepang semakin dilatih akan semakin mahir."
        ),
        // Bab 36
        g(
            "gr_mn2_13", "〜ようになる (Bab 36)", "you ni naru", "N4",
            "Menjadi bisa / Berubah keadaan atau kebiasaan menjadi ~",
            "KK Kamus (sering Potensial) / KK ない + ようになる",
            "Menunjukkan perubahan dari sebelumnya tidak bisa/tidak melakukan menjadi bisa/rutin dilakukan.",
            "毎日聞いていたら、日本語のニュースが分かるようになりました。",
            "Karena mendengarkan tiap hari, saya jadi bisa memahami berita bahasa Jepang."
        ),
        // Bab 38
        g(
            "gr_mn2_14", "〜のは / 〜のが / 〜のを (Bab 38)", "no wa / no ga / no wo", "N4",
            "Nominalisasi kata kerja ('hal melakukan ~')",
            "KK Bentuk Biasa + の (は KSです / が 好き・上手です / を 忘れました・知っています)",
            "Mengubah kata kerja menjadi kata benda agar bisa menjadi subjek atau objek kalimat.",
            "料理を作るのは楽しいですが、片付けるのを忘れやすいです。",
            "Memasak itu menyenangkan, tapi mudah lupa membereskannya."
        ),
        // Bab 39
        g(
            "gr_mn2_15", "〜ので & 〜て / 〜で (Alasan Sopan) (Bab 39)", "node / te-de (alasan)", "N4",
            "Karena ~ (objektif & sopan) / Merasa ~ karena ~",
            "Bentuk Biasa (KS-な / KB + な) + ので | KKて / KSくて / KBで + Perasaan/Kejadian",
            "ので lebih lembut, sopan, dan objektif dibanding から — ideal saat meminta izin atau menyampaikan alasan ke atasan.",
            "風邪をひいたので、今日は病院へ行きます。",
            "Karena terkena flu, hari ini saya pergi ke klinik."
        ),
        // Bab 40
        g(
            "gr_mn2_16", "〜かどうか & Kalimat Tanya + か (Bab 40)", "ka dou ka / ... ka", "N4",
            "Apakah ~ atau tidak / Menyisipkan pertanyaan dalam kalimat",
            "Bentuk Biasa (KS-な / KB tanpa だ) + かどうか | Kata Tanya + Bentuk Biasa + か",
            "Dipakai bersama 分かります, 知っています, 調べます, 聞いてみます untuk mengecek kepastian sesuatu.",
            "荷物が無事に届いたかどうか確認してください。",
            "Tolong pastikan apakah paketnya sudah sampai dengan selamat atau belum."
        ),
        // Bab 41
        g(
            "gr_mn2_17", "いただきます / くださいます / やります (Bab 41)", "itadakimasu / kudasaimasu / yarimasu", "N4",
            "Tingkat kesopanan memberi & menerima (Keigo)",
            "いただきます (menerima dari atasan) | くださいます (atasan memberi ke saya) | やります (ke adik/hewan/tanaman)",
            "Bentuk sopan dari もらいます dan くれます. Sangat sering dipakai saat berterima kasih atas bimbingan guru atau atasan.",
            "部長が丁寧なアドバイスをくださいました。",
            "Pak Kepala Bagian telah berkenan memberi saya nasihat yang teliti."
        ),
        // Bab 42
        g(
            "gr_mn2_18", "〜ために (Tujuan / Demi) (Bab 42)", "tame ni", "N4",
            "Demi / Untuk tujuan melakukan ~",
            "KK Kamus (volisional) / KB + の + ために",
            "Bedakan dengan ように: ために dipakai bila subjek depan & belakang sama serta kata kerjanya berupa tindakan sengaja/berkehendak.",
            "日本で働くために、毎日日本語を勉強しています。",
            "Demi bekerja di Jepang, setiap hari saya belajar bahasa Jepang."
        ),
        // Bab 43
        g(
            "gr_mn2_19", "〜てきます (Pergi sebentar lalu kembali) (Bab 43)", "te kimasu", "N4",
            "Pergi melakukan ~ sebentar lalu kembali ke tempat semula",
            "KK bentuk て + きます",
            "Sangat alami dipakai di kantor, rumah, atau kelas saat pamit sebentar membeli sesuatu atau menelepon.",
            "ちょっとコンビニでお茶を買ってきます。",
            "Saya pergi sebentar beli teh di konbini ya (lalu balik lagi)."
        ),
        // Bab 44
        g(
            "gr_mn2_20", "〜すぎます (Terlalu ~) (Bab 44)", "sugimasu", "N4",
            "Terlalu berlebihan melakukan / bersifat ~",
            "KK bentuk ます (buang ます) / KS-い (buang い) / KS-な (buang な) + すぎます",
            "Umumnya bernuansa negatif (terlalu banyak, terlalu mahal, terlalu rumit).",
            "昨夜はおいしい料理を食べすぎてしまいました。",
            "Semalam saya tidak sengaja makan makanan enak terlalu banyak."
        ),
        g(
            "gr_mn2_21", "〜やすい / 〜にくい (Bab 44)", "yasui / nikui", "N4",
            "Mudah di~ / Sulit di~ (sifat kemudahan)",
            "KK bentuk ます (buang ます) + やすい (mudah) / にくい (sulit)",
            "Hasil gabungannya berubah menjadi Kata Sifat-い sehingga bisa menjadi やすくて, にくいです, dll.",
            "この安全靴は軽くてとても歩きやすいです。",
            "Sepatu safety ini ringan dan sangat nyaman/mudah dipakai berjalan."
        ),
        // Bab 45
        g(
            "gr_mn2_22", "〜場合は (Bab 45)", "baai wa", "N4",
            "Apabila terjadi / Dalam kasus ~ (prosedur darurat/SOP)",
            "KK Kamus / た / ない / KS-い / KS-な+な / KBの + 場合は",
            "Pola wajib di papan darurat, buku panduan, dan soal ujian JFT-Basic & SSW untuk menjelaskan langkah antisipasi.",
            "地震の場合は、慌てずに机の下に入ってください。",
            "Apabila terjadi gempa, jangan panik dan masuklah ke bawah meja."
        ),
        // Bab 46
        g(
            "gr_mn2_23", "〜ところです (Bab 46)", "tokoro desu", "N4",
            "Persis saat akan / sedang pas / baru saja selesai ~",
            "KK Kamus + ところです (baru mau) | KK ている + ところです (sedang pas) | KK た + ところです (baru saja selesai)",
            "Menekankan titik waktu yang sangat presisi dari berlangsungnya suatu tindakan.",
            "ちょうど今、資料を印刷し終わったところです。",
            "Persis barusan saja saya selesai mencetak dokumennya."
        ),
        // Bab 47
        g(
            "gr_mn2_24", "〜ようです (Tampaknya / Sepertinya) (Bab 47)", "you desu", "N4",
            "Sepertinya / Tampaknya ~ (berdasar pengamatan pancaindra)",
            "Bentuk Biasa (KS-な + な / KB + の) + ようです",
            "Dipakai saat menyimpulkan sesuatu berdasarkan suara, bau, suasana, atau petunjuk yang langsung kita rasakan.",
            "廊下が濡れているので、外は雨が降っているようです。",
            "Karena koridor basah, sepertinya di luar sedang turun hujan."
        ),
        // Bab 48–50
        g(
            "gr_mn2_25", "Kausatif Pasif (〜させられる) & Keigo お〜ください / いたします (Bab 48–50)", "saserareru / o-... kudasai / itashimasu", "N4",
            "Terpaksa/disuruh melakukan ~ & rumus praktis Keigo pelayanan",
            "Kausatif Pasif: G1 u→a+される/せられる, G2 させられる | Hormat: お+KKます+ください | Merendah: お+KKます+いたします",
            "Kombinasi penutup Minna no Nihongo II: memahami bentuk terpaksa/disuruh serta mampu menyapa pelanggan dengan sopan (お掛けください・お持ちいたします).",
            "こちらでお待ちください。すぐにご案内いたします。",
            "Silakan menunggu di sini. Akan segera saya antar."
        )
    )
}
