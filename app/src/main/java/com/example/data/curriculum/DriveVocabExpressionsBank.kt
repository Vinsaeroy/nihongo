package com.example.data.curriculum

import com.example.data.model.VocabEntry

/**
 * Kosakata hafalan lengkap dari Modul 6 (24 Kata Keterangan/Fukushi + Kata Sifat & Kata Kerja harian inti)
 * serta Ungkapan Singkat, Aizuchi, Bahasa Santai Anak Muda & Peribahasa Jepang (ことわざ) dari Modul 5.
 */
internal object DriveVocabExpressionsBank {

    private fun v(
        id: String, jp: String, read: String, rom: String, mean: String,
        lvl: String, cat: String, exJp: String, exId: String
    ) = VocabEntry(id, jp, read, rom, mean, lvl, cat, exJp, exId)

    val extraEntries: List<VocabEntry> = listOf(
        // ==================== 24 Kata Keterangan Wajib / Fukushi (Modul 6) ====================
        v("dv_fk_1", "とても", "とても", "totemo", "Sangat", "N5", "KOTOBA", "日本の電車はとても時間通りです。", "Kereta di Jepang sangat tepat waktu."),
        v("dv_fk_2", "少し・ちょっと", "すこし・ちょっと", "sukoshi / chotto", "Sedikit / Sebentar", "N5", "KOTOBA", "少し休んでから続けましょう。", "Mari istirahat sebentar lalu lanjutkan."),
        v("dv_fk_3", "たくさん", "たくさん", "takusan", "Banyak", "N5", "KOTOBA", "今日は新しい言葉をたくさん覚えました。", "Hari ini saya menghafal banyak kosakata baru."),
        v("dv_fk_4", "よく", "よく", "yoku", "Sering / Dengan baik", "N5", "KOTOBA", "休みの日はよく公園を散歩します。", "Di hari libur saya sering jalan santai di taman."),
        v("dv_fk_5", "いつも", "いつも", "itsumo", "Selalu", "N5", "KOTOBA", "いつも親切にしてくれてありがとうございます。", "Terima kasih karena selalu bersikap ramah."),
        v("dv_fk_6", "時々", "ときどき", "tokidoki", "Kadang-kadang", "N5", "KOTOBA", "時々インドネシア料理を作ります。", "Kadang-kadang saya memasak masakan Indonesia."),
        v("dv_fk_7", "たまに", "たまに", "tamani", "Sesekali (jarang)", "N4", "KOTOBA", "たまに友達と外食を楽しみます。", "Sesekali saya menikmati makan di luar bersama teman."),
        v("dv_fk_8", "全然", "ぜんぜん", "zenzen", "Sama sekali tidak (+ negatif)", "N5", "KOTOBA", "最初は全然分かりませんでした。", "Awalnya saya sama sekali tidak mengerti."),
        v("dv_fk_9", "あまり", "あまり", "amari", "Tidak begitu / Kurang (+ negatif)", "N5", "KOTOBA", "辛い食べ物はあまり得意ではありません。", "Saya kurang kuat dengan makanan pedas."),
        v("dv_fk_10", "もう", "もう", "mou", "Sudah / Lagi", "N5", "KOTOBA", "昼ご飯はもう食べましたか。", "Apakah sudah makan siang?"),
        v("dv_fk_11", "まだ", "まだ", "mada", "Belum / Masih", "N5", "KOTOBA", "まだ終わっていませんが、すぐ終わります。", "Belum selesai, tapi sebentar lagi selesai."),
        v("dv_fk_12", "すぐ", "すぐ", "sugu", "Segera / Langsung", "N5", "KOTOBA", "呼ばれたらすぐ返事をします。", "Jika dipanggil, saya langsung menjawab."),
        v("dv_fk_13", "ゆっくり", "ゆっくり", "yukkuri", "Pelan-pelan / Santai", "N5", "KOTOBA", "もう少しゆっくり話してください。", "Tolong bicara sedikit lebih pelan."),
        v("dv_fk_14", "早く", "はやく", "hayaku", "Cepat-cepat / Lebih awal", "N5", "KOTOBA", "明日は早いので今夜は早く寝ます。", "Karena besok pagi sekali, malam ini tidur lebih awal."),
        v("dv_fk_15", "一緒に", "いっしょに", "issho ni", "Bersama-sama", "N5", "KOTOBA", "今度一緒に食事に行きましょう。", "Lain kali ayo pergi makan bersama."),
        v("dv_fk_16", "一人で", "ひとりで", "hitori de", "Sendirian / Mandiri", "N5", "KOTOBA", "一人で市役所の手続きを済ませました。", "Saya menyelesaikan urusan balai kota sendirian."),
        v("dv_fk_17", "たぶん", "たぶん", "tabun", "Mungkin / Barangkali", "N4", "KOTOBA", "たぶん夕方には雨がやむでしょう。", "Mungkin sore nanti hujannya akan reda."),
        v("dv_fk_18", "きっと", "きっと", "kitto", "Pasti / Yakin sekali", "N4", "KOTOBA", "毎日続ければきっと合格できます。", "Kalau rutin tiap hari, pasti bisa lulus."),
        v("dv_fk_19", "本当に", "ほんとうに", "hontou ni", "Sungguh / Benar-benar", "N5", "KOTOBA", "本当にありがとうございました。", "Sungguh terima kasih banyak."),
        v("dv_fk_20", "もっと", "もっと", "motto", "Lebih ~ lagi", "N5", "KOTOBA", "もっと上手に話せるようになりたいです。", "Saya ingin bisa berbicara lebih mahir lagi."),
        v("dv_fk_21", "一番", "いちばん", "ichiban", "Paling / Nomor satu", "N5", "KOTOBA", "季節の中で秋が一番好きです。", "Di antara musim-musim, saya paling suka musim gugur."),
        v("dv_fk_22", "だいたい", "だいたい", "daitai", "Kira-kira / Sebagian besar", "N4", "KOTOBA", "説明の内容はだいたい理解できました。", "Isi penjelasannya sebagian besar sudah bisa saya pahami."),
        v("dv_fk_23", "ぜひ", "ぜひ", "zehi", "Pasti / Sangat ingin / Silakan sekali", "N4", "KOTOBA", "ぜひ一度日本へ遊びに来てください。", "Silakan sekali main ke Jepang kapan-kapan."),
        v("dv_fk_24", "また", "また", "mata", "Lagi / Sampai jumpa lagi", "N5", "KOTOBA", "また明日よろしくお願いします。", "Sampai jumpa lagi besok, mohon kerja samanya."),

        // ==================== Kata Sifat & Kata Kerja Inti Harian (Modul 6) ====================
        v("dv_adj_1", "高い・安い", "たかい・やすい", "takai / yasui", "Mahal atau tinggi / Murah", "N5", "KOTOBA", "この野菜は新鮮で安いです。", "Sayuran ini segar dan murah."),
        v("dv_adj_2", "新しい・古い", "あたらしい・ふるい", "atarashii / furui", "Baru / Lama (benda)", "N5", "KOTOBA", "新しい作業靴を買いました。", "Saya membeli sepatu kerja yang baru."),
        v("dv_adj_3", "広い・狭い", "ひろい・せまい", "hiroi / semai", "Luas / Sempit", "N5", "KOTOBA", "新しい寮は部屋が広くて快適です。", "Asrama baru kamarnya luas dan nyaman."),
        v("dv_adj_4", "明るい・暗い", "あかるい・くらい", "akarui / kurai", "Terang atau ceria / Gelap", "N5", "KOTOBA", "冬は午後五時でもう暗くなります。", "Saat musim dingin, jam 5 sore sudah gelap."),
        v("dv_adj_5", "暑い・寒い", "あつい・さむい", "atsui / samui", "Panas (cuaca) / Dingin (cuaca)", "N5", "KOTOBA", "日本の冬は寒いのでコートが必要です。", "Musim dingin Jepang dingin jadi butuh mantel."),
        v("dv_adj_6", "甘い・辛い", "あまい・からい", "amai / karai", "Manis / Pedas", "N5", "KOTOBA", "甘いお菓子より辛い料理が好きです。", "Saya lebih suka masakan pedas daripada camilan manis."),
        v("dv_adj_7", "強い・弱い", "つよい・よわい", "tsuyoi / yowai", "Kuat / Lemah", "N5", "KOTOBA", "今日は風が強いので気をつけてください。", "Hari ini anginnya kencang, jadi berhati-hatilah."),
        v("dv_adj_8", "近い・遠い", "ちかい・とおい", "chikai / tooi", "Dekat / Jauh", "N5", "KOTOBA", "職場は家から自転車で近くにあります。", "Tempat kerja dekat dari rumah naik sepeda."),
        v("dv_adj_9", "楽しい・嬉しい", "たのしい・うれしい", "tanoshii / ureshii", "Menyenangkan / Senang bahagia", "N5", "KOTOBA", "合格できて本当に嬉しいです。", "Saya sungguh bahagia bisa lulus."),
        v("dv_adj_10", "きれい", "きれい", "kirei", "Bersih / Cantik / Indah (KS-な)", "N5", "KOTOBA", "使った後はいつもきれいに掃除します。", "Setelah dipakai, selalu dibersihkan sampai bersih."),
        v("dv_adj_11", "有名", "ゆうめい", "yuumei", "Terkenal (KS-な)", "N5", "KOTOBA", "京都はお寺でとても有名な街です。", "Kyoto adalah kota yang sangat terkenal dengan kuilnya."),
        v("dv_adj_12", "元気", "げんき", "genki", "Sehat / Bersemangat (KS-な)", "N5", "KOTOBA", "ご家族の皆さんはお元気ですか。", "Apakah keluarga Anda semua sehat?"),
        v("dv_adj_13", "簡単・複雑", "かんたん・ふくざつ", "kantan / fukuzatsu", "Mudah / Rumit (KS-な)", "N4", "KOTOBA", "ルールは簡単なので誰でも守れます。", "Aturannya mudah sehingga siapa pun bisa mematuhinya."),
        v("dv_adj_14", "心配", "しんぱい", "shinpai", "Khawatir (KS-な / KB)", "N4", "KOTOBA", "大丈夫ですから心配しないでください。", "Tidak apa-apa, jadi jangan khawatir."),

        v("dv_vb_1", "起きる・寝る", "おきる・ねる", "okiru / neru", "Bangun tidur / Tidur (G2)", "N5", "KOTOBA", "毎日六時に起きて十一時に寝ます。", "Setiap hari bangun jam 6 dan tidur jam 11."),
        v("dv_vb_2", "乗る・降りる", "のる・おりる", "noru / oriru", "Naik kendaraan (G1) / Turun (G2)", "N5", "KOTOBA", "次の駅で電車を降ります。", "Saya turun dari kereta di stasiun berikutnya."),
        v("dv_vb_3", "開ける・閉める", "あける・しめる", "akeru / shimeru", "Membuka / Menutup (G2)", "N5", "KOTOBA", "換気のため窓を開けてください。", "Tolong buka jendela untuk ventilasi."),
        v("dv_vb_4", "つける・消す", "つける・けす", "tsukeru / kesu", "Menyalakan (G2) / Mematikan (G1)", "N5", "KOTOBA", "部屋を出るとき電気を消します。", "Saat keluar ruangan saya mematikan lampu."),
        v("dv_vb_5", "借りる・貸す", "かりる・かす", "kariru / kasu", "Meminjam (G2) / Meminjamkan (G1)", "N5", "KOTOBA", "ペンを忘れてしまったので貸してください。", "Karena lupa bawa pulpen, tolong pinjamkan."),
        v("dv_vb_6", "返す", "かえす", "kaesu", "Mengembalikan barang (G1)", "N5", "KOTOBA", "借りた本は期限までに返します。", "Buku yang dipinjam dikembalikan sebelum batas waktu."),
        v("dv_vb_7", "洗う", "あらう", "arau", "Mencuci (G1)", "N5", "KOTOBA", "石けんで指の間まで丁寧に洗います。", "Cuci tangan dengan sabun hingga sela-sela jari."),
        v("dv_vb_8", "切る", "きる", "kiru", "Memotong (Pengecualian G1!)", "N5", "KOTOBA", "包丁で人参を小さく切ります。", "Memotong wortel kecil-kecil dengan pisau dapur."),
        v("dv_vb_9", "走る", "はしる", "hashiru", "Berlari (Pengecualian G1!)", "N5", "KOTOBA", "廊下は危ないので走らないでください。", "Koridor berbahaya, jadi jangan berlari."),
        v("dv_vb_10", "待つ", "まつ", "matsu", "Menunggu (G1)", "N5", "KOTOBA", "少しここで待っていてもいいですか。", "Bolehkah saya menunggu sebentar di sini?"),
        v("dv_vb_11", "持つ", "もつ", "motsu", "Memegang / Membawa (G1)", "N5", "KOTOBA", "重い箱は二人で一緒に持ちます。", "Kotak berat diangkat berdua bersama-sama."),
        v("dv_vb_12", "作る", "つくる", "tsukuru", "Membuat / Memasak (G1)", "N5", "KOTOBA", "毎朝自分でお弁当を作っています。", "Setiap pagi saya membuat bento sendiri."),
        v("dv_vb_13", "使う", "つかう", "tsukau", "Menggunakan / Memakai (G1)", "N5", "KOTOBA", "この機械の使い方を教えてください。", "Tolong ajari cara menggunakan mesin ini."),
        v("dv_vb_14", "住む", "すむ", "sumu", "Tinggal / Berdomisili (G1)", "N5", "KOTOBA", "今、大阪の近くに住んでいます。", "Sekarang saya tinggal di dekat Osaka."),
        v("dv_vb_15", "知る・分かる", "しる・わかる", "shiru / wakaru", "Tahu info (G1!) / Mengerti (G1)", "N5", "KOTOBA", "はい、よく分かりました。", "Ya, saya sudah mengerti dengan baik."),
        v("dv_vb_16", "調べる", "しらべる", "shiraberu", "Mencari tahu / Memeriksa (G2)", "N4", "KOTOBA", "分からない漢字は辞書で調べます。", "Kanji yang tidak tahu saya cari di kamus."),
        v("dv_vb_17", "運ぶ", "はこぶ", "hakobu", "Mengangkut / Membawa barang (G1)", "N4", "KOTOBA", "台車で荷物を倉庫へ運びます。", "Mengangkut barang ke gudang dengan troli."),
        v("dv_vb_18", "選ぶ", "えらぶ", "erabu", "Memilih (G1)", "N4", "KOTOBA", "正しい答えを一つ選んでください。", "Silakan pilih satu jawaban yang benar."),
        v("dv_vb_19", "決める", "きめる", "kimeru", "Memutuskan (G2)", "N4", "KOTOBA", "来年の目標を決めました。", "Saya sudah menentukan target tahun depan."),
        v("dv_vb_20", "続ける", "つづける", "tsuzukeru", "Melanjutkan / Terus-menerus (G2)", "N4", "KOTOBA", "毎日少しずつ勉強を続けます。", "Saya terus melanjutkan belajar sedikit demi sedikit tiap hari."),

        // ==================== Ungkapan Rumah & Harian (Modul 5) ====================
        v("dv_exp_1", "いってきます / いってらっしゃい", "いってきます / いってらっしゃい", "ittekimasu / itterasshai", "Saya berangkat / Hati-hati di jalan", "N5", "UNGKAPAN", "いってきます！気をつけていってらっしゃい。", "Saya berangkat! Hati-hati di jalan ya."),
        v("dv_exp_2", "ただいま / おかえりなさい", "ただいま / おかえりなさい", "tadaima / okaerinasai", "Saya pulang / Selamat datang kembali", "N5", "UNGKAPAN", "ただいま帰りました。おかえりなさい。", "Saya sudah pulang. Selamat datang kembali."),
        v("dv_exp_3", "いただきます / ごちそうさまでした", "いただきます / ごちそうさまでした", "itadakimasu / gochisousama deshita", "Selamat makan (sebelum) / Terima kasih atas makanannya (sesudah)", "N5", "UNGKAPAN", "いただきます！とてもおいしかったです。ごちそうさまでした。", "Selamat makan! Sangat enak. Terima kasih atas makanannya."),
        v("dv_exp_4", "お邪魔します", "おじゃまします", "ojama shimasu", "Permisi masuk (saat bertamu ke rumah/kamar orang)", "N5", "UNGKAPAN", "こんにちは、お邪魔します。", "Halo, permisi saya masuk."),
        v("dv_exp_5", "おやすみなさい", "おやすみなさい", "oyasuminasai", "Selamat tidur / Selamat beristirahat malam", "N5", "UNGKAPAN", "今日も疲れましたね。おやすみなさい。", "Hari ini lelah juga ya. Selamat tidur."),
        v("dv_exp_6", "お先に失礼します", "おさきにしつれいします", "osaki ni shitsurei shimasu", "Saya permisi pulang duluan (etika kantor Jepang)", "N4", "UNGKAPAN", "作業が終わりましたので、お先に失礼します。", "Karena tugas sudah selesai, saya permisi pulang duluan."),
        v("dv_exp_7", "お世話になっております", "おせわになっております", "osewa ni natte orimasu", "Terima kasih atas kerja sama/bantuannya (pembuka bisnis)", "N3", "UNGKAPAN", "いつも大変お世話になっております。", "Terima kasih banyak atas kerja sama dan bantuannya selama ini."),

        // ==================== Aizuchi / Respon Singkat Alami (Modul 5) ====================
        v("dv_aiz_1", "なるほど", "なるほど", "naruhodo", "Oh begitu / Masuk akal (Aizuchi paham)", "N4", "UNGKAPAN", "なるほど、そういう意味だったんですね。", "Oh begitu, ternyata itu maksudnya ya."),
        v("dv_aiz_2", "そうですね", "そうですね", "sou desu ne", "Benar juga ya / Mari kita lihat (setuju / berpikir)", "N5", "UNGKAPAN", "そうですね、その方法が一番安全です。", "Benar juga ya, cara itu yang paling aman."),
        v("dv_aiz_3", "すごい！", "すごい", "sugoi", "Hebat! / Keren! / Luar biasa!", "N5", "UNGKAPAN", "半年でN4に合格したんですか。すごいですね！", "Lulus N4 dalam setengah tahun? Hebat sekali!"),
        v("dv_aiz_4", "まさか！", "まさか", "masaka", "Masa sih! / Tidak mungkin!", "N4", "UNGKAPAN", "まさか今日雪が降るとは思いませんでした。", "Tidak menyangka hari ini akan turun salju!"),
        v("dv_aiz_5", "やっぱり", "やっぱり", "yappari", "Sudah kuduga / Ternyata memang benar", "N4", "UNGKAPAN", "やっぱり事前の確認が大切ですね。", "Ternyata memang pengecekan sebelumnya sangat penting ya."),
        v("dv_aiz_6", "もちろんです", "もちろんです", "mochiron desu", "Tentu saja!", "N4", "UNGKAPAN", "手伝ってもらえますか。はい、もちろんです！", "Bisa bantu saya? Ya, tentu saja!"),
        v("dv_aiz_7", "残念ですね", "ざんねんですね", "zannen desu ne", "Sayang sekali ya (empati kecewa)", "N4", "UNGKAPAN", "雨で旅行が中止になって残念ですね。", "Sayang sekali ya perjalanannya batal karena hujan."),
        v("dv_aiz_8", "よかったですね", "よかったですね", "yokatta desu ne", "Syukurlah ya / Baguslah! (ikut lega)", "N5", "UNGKAPAN", "無事に見つかって本当によかったですね。", "Syukurlah benar-benar ketemu dengan selamat ya."),

        // ==================== Bahasa Santai Anak Muda & Kata Seru (Modul 5) ====================
        v("dv_slg_1", "やばい！", "やばい", "yabai", "Gawat! / Keren banget! (bahasa gaul serbaguna)", "N4", "UNGKAPAN", "やばい、電車に遅れそう！", "Gawat, kayaknya bakal telat kereta nih!"),
        v("dv_slg_2", "マジで？", "まじで", "maji de", "Seriusan? / Beneran? (bahasa santai ke teman)", "N4", "UNGKAPAN", "マジで？それは本当にすごいね！", "Seriusan? Itu beneran keren banget!"),
        v("dv_slg_3", "ドンマイ", "どんまい", "donmai", "Nggak apa-apa, jangan dipikirkan! (Don't mind)", "N4", "UNGKAPAN", "ドンマイ！次また頑張ろう。", "Nggak apa-apa! Ayo semangat lagi lain kali."),
        v("dv_slg_4", "めんどくさい", "めんどくさい", "mendokusai", "Ribet / Malas ah (santai)", "N4", "UNGKAPAN", "掃除はめんどくさいけれど毎日やります。", "Bersih-bersih memang agak ribet tapi tetap saya kerjakan tiap hari."),
        v("dv_slg_5", "しまった！", "しまった", "shimatta", "Waduh! / Celaka! (baru sadar keliru)", "N4", "UNGKAPAN", "しまった、家の鍵を机に忘れた！", "Waduh, kunci rumah kelupaan di meja!"),
        v("dv_slg_6", "びっくりした！", "びっくりした", "bikkuri shita", "Kaget banget! / Terkejut!", "N5", "UNGKAPAN", "急に大きな音がしてびっくりしました。", "Tiba-tiba ada suara keras jadi saya kaget sekali."),

        // ==================== 7 Peribahasa Populer Jepang / ことわざ (Modul 5) ====================
        v("dv_prv_1", "七転び八起き", "ななころびやおき", "nanakorobi yaoki", "Jatuh 7 kali, bangkit 8 kali (jangan pernah menyerah)", "N3", "UNGKAPAN", "失敗しても七転び八起きの気持ちで挑戦します。", "Meski gagal, saya terus mencoba dengan semangat pantang menyerah."),
        v("dv_prv_2", "猿も木から落ちる", "さるもきからおちる", "saru mo ki kara ochiru", "Monyet pun bisa jatuh dari pohon (ahli pun bisa salah)", "N3", "UNGKAPAN", "猿も木から落ちるので、ベテランでも確認が大切です。", "Ahli pun bisa salah, jadi veteran sekalipun tetap penting mengecek."),
        v("dv_prv_3", "急がば回れ", "いそがばまわれ", "isogaba maware", "Kalau terburu-buru, pilih jalan memutar yang aman", "N3", "UNGKAPAN", "急がば回れで、手順を守ったほうが早く終わります。", "Prinsip aman lebih cepat: mengikuti prosedur justru selesai lebih cepat."),
        v("dv_prv_4", "塵も積もれば山となる", "ちりもつもればやまとなる", "chiri mo tsumoreba yama to naru", "Debu menumpuk jadi gunung (sedikit demi sedikit jadi bukit)", "N3", "UNGKAPAN", "塵も積もれば山となる。毎日十分の勉強が力になります。", "Sedikit demi sedikit jadi bukit. Belajar 10 menit tiap hari jadi kekuatan."),
        v("dv_prv_5", "一期一会", "いちごいちえ", "ichigo ichie", "Satu kali seumur hidup (hargai setiap pertemuan)", "N3", "UNGKAPAN", "一期一会の心でお客様を大切に迎えます。", "Menyambut pelanggan dengan sepenuh hati layaknya pertemuan sekali seumur hidup."),
        v("dv_prv_6", "花より団子", "はなよりだんご", "hana yori dango", "Kue dango daripada bunga (utamakan fungsi daripada penampilan)", "N3", "UNGKAPAN", "花より団子で、見た目より使いやすさを選びます。", "Lebih memilih kegunaan praktis daripada sekadar tampilan."),
        v("dv_prv_7", "猫に小判", "ねこにこばん", "neko ni koban", "Koin emas untuk kucing (memberi hal berharga ke yang tak paham nilainya)", "N3", "UNGKAPAN", "使い方が分からなければ高級な道具も猫に小判です。", "Jika tak tahu cara pakainya, alat mahal pun jadi sia-sia.")
    )
}
