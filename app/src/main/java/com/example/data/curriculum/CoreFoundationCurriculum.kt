package com.example.data.curriculum

import com.example.data.model.GrammarEntry
import com.example.data.model.VocabEntry

/**
 * Materi fondasi wajib pemula hingga kerja Jepang (Minna no Nihongo I–II, Irodori A1–A2, JFT-Basic & SSW):
 * Partikel inti, keberadaan (あります/います), Kata Sifat い・な, perubahan kata kerja (て・可能・受身・使役),
 * Keigo dasar (Sonkeigo & Kenjougo), serta kosakata dasar hari/arah/kata hitung/kesehatan/sapaan kerja.
 */
internal object CoreFoundationCurriculum {

    private fun g(
        id: String, pat: String, read: String, lvl: String, mean: String,
        form: String, exp: String, exJp: String, exId: String
    ) = GrammarEntry(id, pat, read, lvl, mean, form, exp, exJp, exId)

    private fun v(
        id: String, jp: String, read: String, rom: String, mean: String,
        lvl: String, cat: String, exJp: String, exId: String
    ) = VocabEntry(id, jp, read, rom, mean, lvl, cat, exJp, exId)

    val foundationGrammar: List<GrammarEntry> = listOf(
        // ==================== N5 Fondasi Wajib ====================
        g(
            "gr_n5_16", "Partikel を・に・で・へ・の", "wo / ni / de / e / no", "N5",
            "Partikel inti pembentuk kalimat dasar",
            "Objek + を | Waktu/Tujuan/Keberadaan + に | Tempat Aksi/Alat + で | Arah + へ | Kepemilikan + の",
            "Kunci kalimat Jepang: で untuk lokasi kegiatan (restoran, pabrik) & alat transportasi; に untuk jam/hari tepat, titik keberadaan, dan arah masuk.",
            "毎日7時に電車で会社へ行きます。",
            "Setiap hari jam 7 saya pergi ke perusahaan naik kereta."
        ),
        g(
            "gr_n5_17", "〜があります / 〜がいます", "ga arimasu / ga imasu", "N5",
            "Ada ~ (benda mati vs makhluk hidup)",
            "Tempat + に + Benda + が あります | Orang/Hewan + が います",
            "あります khusus benda mati, tanaman, dan acara; います khusus manusia dan hewan.",
            "机の上に本があります。部屋に猫がいます。",
            "Di atas meja ada buku. Di kamar ada kucing."
        ),
        g(
            "gr_n5_18", "Kata Sifat い & Kata Sifat な", "i-keiyoushi / na-keiyoushi", "N5",
            "Perubahan positif, negatif & lampau kata sifat",
            "KS-い: 〜い / 〜くない / 〜かった | KS-な: 〜だ / 〜じゃない / 〜だった (+ な + KB)",
            "Saat menerangkan Kata Benda, KS-い langsung menempel (大きい部屋), sedangkan KS-な wajib ditambah な (静かな部屋). Pengecualian: きれい dan ゆうめい adalah KS-な!",
            "この部屋は静かでとてもきれいです。",
            "Kamar ini tenang dan sangat bersih."
        ),
        g(
            "gr_n5_19", "Grup Kata Kerja & Bentuk て", "te-kei (Grup 1, 2, 3)", "N5",
            "Aturan perubahan bentuk て untuk instruksi & sambung kalimat",
            "G1: うつる→って, むぶぬ→んで, く→いて(行く→行って), ぐ→いで, す→して | G2: buang る+て | G3: する→して, 来る→きて",
            "Bentuk て adalah fondasi 20+ tata bahasa lain (〜てください, 〜ています, 〜てもいい, 〜てから).",
            "朝起きて、顔を洗って、朝ご飯を食べます。",
            "Bangun pagi, cuci muka, lalu makan sarapan."
        ),
        g(
            "gr_n5_20", "〜てはいけません", "te wa ikemasen", "N5",
            "Dilarang keras / Tidak boleh ~",
            "KK bentuk て + はいけません",
            "Menyatakan larangan aturan resmi (berbeda dengan 〜ないでください yang bernuansa permohonan sopan).",
            "機械が動いているときに触ってはいけません。",
            "Tidak boleh menyentuh mesin saat sedang beroperasi."
        ),

        // ==================== N4 Wajib Minna II / JFT / SSW ====================
        g(
            "gr_n4_15", "〜なくてもいいです", "nakutemo ii desu", "N4",
            "Tidak perlu / Tidak harus ~",
            "KK bentuk ない (buang い) + くてもいいです",
            "Pasangan lawan kata dari 〜なければなりません. Sangat sering dipakai saat menjelaskan prosedur atau izin.",
            "明日は休みですから、早く起きなくてもいいです。",
            "Karena besok libur, tidak perlu bangun pagi-pagi."
        ),
        g(
            "gr_n4_16", "Bentuk Potensial (可能形)", "kanoukei (bisa ~)", "N4",
            "Bisa / Mampu melakukan ~ (bentuk ringkas)",
            "G1: ubah vokal u→e + る (書く→書ける) | G2: buang る+られる (食べる→食べられる) | G3: する→できる, 来る→こられる",
            "Partikel objek を umumnya berubah menjadi が saat memakai bentuk potensial.",
            "漢字が少し読めるようになりました。",
            "Saya sudah menjadi bisa membaca sedikit Kanji."
        ),
        g(
            "gr_n4_17", "Bentuk Pasif (受身形 〜られる)", "ukemikei (di~)", "N4",
            "Di~ / Mengalami suatu tindakan (pasif)",
            "G1: ubah u→a + れる (叱る→叱られる) | G2: buang る+られる | G3: する→される, 来る→こられる",
            "Pelaku aksi ditandai partikel に. Sering dipakai juga untuk pasif merugikan (terkena hujan, terinjak kaki).",
            "遅刻して上司に注意されました。",
            "Karena terlambat, saya ditegur oleh atasan."
        ),
        g(
            "gr_n4_18", "Bentuk Kausatif (使役形 〜させる)", "shiekikei (menyuruh/mengizinkan ~)", "N4",
            "Menyuruh / Meminta / Mengizinkan seseorang ~",
            "G1: ubah u→a + せる (行く→行かせる) | G2: buang る+させる | G3: する→させる, 来る→こさせる",
            "Bentuk 〜させてください berarti 'Izinkan saya ~' — sangat sopan untuk meminta izin cuti atau berbicara.",
            "体調が悪いので、今日は早退させてください。",
            "Karena kondisi badan kurang sehat, izinkan saya pulang lebih awal hari ini."
        ),
        g(
            "gr_n4_19", "Bentuk Maksud (意向形 〜ようと思う)", "ikoukei / you to omou", "N4",
            "Berencana / Berniat akan ~",
            "G1: u→ou (行く→行こう) | G2: buang る+よう (食べる→食べよう) | G3: する→しよう, 来る→こよう + と思っています",
            "〜ようと思います untuk keputusan spontan; 〜ようと思っています untuk niat/rencana jangka panjang.",
            "来年、JLPT N3に合格しようと思っています。",
            "Tahun depan saya berniat untuk lulus JLPT N3."
        ),
        g(
            "gr_n4_20", "〜かもしれません", "kamoshiremasen", "N4",
            "Mungkin / Barangkali ~ (kemungkinan ~50%)",
            "Bentuk Biasa (KS-な/KB tanpa だ) + かもしれません",
            "Menyatakan perkiraan yang belum pasti (lebih ragu dibanding 〜と思います atau 〜はずです).",
            "午後から雨が降るかもしれません。",
            "Mungkin mulai siang nanti akan turun hujan."
        ),
        g(
            "gr_n4_21", "〜てあります", "te arimasu", "N4",
            "Sudah dalam keadaan di~ (hasil persiapan sengaja)",
            "KK Transitif bentuk て + あります (objek memakai が)",
            "Berbeda dengan 〜ています (keadaan alami), 〜てあります menekankan bahwa seseorang sengaja menyiapkannya.",
            "会議室の机に資料が並べてあります。",
            "Dokumen sudah ditata rapi di meja ruang rapat."
        ),
        g(
            "gr_n4_22", "〜のに (Kontras / Kekecewaan)", "noni", "N4",
            "Padahal ~ (hasil berlawanan dengan harapan)",
            "Bentuk Biasa (KS-な/KB + な) + のに",
            "Mengandung nuansa terkejut, kecewa, atau menyayangkan situasi yang terjadi.",
            "たくさん練習したのに、試験で緊張してしまった。",
            "Padahal sudah banyak berlatih, saat ujian malah jadi gugup."
        ),
        g(
            "gr_n4_23", "Sonkeigo (尊敬語 • Bahasa Hormat)", "sonkeigo", "N4",
            "Meninggikan tindakan atasan, tamu, atau pelanggan",
            "お + KKます + になる | Bentuk khusus: いらっしゃる (ada/datang/pergi), おっしゃる (berkata), 召し上がる (makan/minum)",
            "WAJIB untuk SSW, Mensetsu, dan tempat kerja Jepang. Jangan pernah memakai Sonkeigo untuk diri sendiri!",
            "社長はもう会社にいらっしゃいますか。",
            "Apakah Pak Direktur sudah berada di perusahaan?"
        ),
        g(
            "gr_n4_24", "Kenjougo (謙譲語 • Merendah)", "kenjougo", "N4",
            "Merendahkan tindakan diri sendiri demi menghormati lawan bicara",
            "お + KKます + する | Khusus: 参る (pergi/datang), 申す (bernama/berkata), いただく (menerima), 伺う (bertanya/berkunjung)",
            "Digunakan saat memperkenalkan diri di wawancara SSW (〜と申します) atau melapor kepada atasan/tamu.",
            "インドネシアから参りましたアリと申します。",
            "Saya Ari yang datang dari Indonesia."
        )
    )

    val foundationVocab: List<VocabEntry> = listOf(
        // Sapaan & Etika Kerja Harian (Aisatsu)
        v("fv_1", "お疲れ様です", "おつかれさまです", "otsukaresama desu", "Terima kasih atas kerja kerasnya (sapaan kerja)", "N5", "KOTOBA", "本日もお疲れ様でした。お先に失礼します。", "Terima kasih atas kerja keras hari ini. Saya permisi pulang duluan."),
        v("fv_2", "よろしくお願いします", "よろしくおねがいします", "yoroshiku onegaishimasu", "Mohon bimbingannya / kerja samanya", "N5", "KOTOBA", "今日からこちらで働きます。よろしくお願いします。", "Mulai hari ini saya bekerja di sini. Mohon kerja samanya."),
        v("fv_3", "失礼します", "しつれいします", "shitsurei shimasu", "Permisi (masuk ruangan / mengakhiri telepon)", "N5", "KOTOBA", "失礼します。書類をお持ちしました。", "Permisi. Saya membawakan dokumennya."),
        v("fv_4", "すみません", "すみません", "sumimasen", "Permisi / Maaf / Terima kasih ringan", "N5", "KOTOBA", "すみません、もう一度お願いできますか。", "Permisi, bolehkah tolong diulangi sekali lagi?"),

        // Waktu, Hari & Tanggal Khusus
        v("fv_5", "月曜日・日曜日", "げつようび・にちようび", "getsuyoubi / nichiyoubi", "Hari Senin / Hari Minggu (月火水木金土日)", "N5", "KOTOBA", "月曜日から金曜日まで働きます。", "Saya bekerja dari hari Senin sampai Jumat."),
        v("fv_6", "一日・二日・三日", "ついたち・ふつか・みっか", "tsuitachi / futsuka / mikka", "Tanggal 1, 2, 3 (bacaan khusus kalender)", "N5", "KOTOBA", "来月の一日から新しいシフトになります。", "Mulai tanggal 1 bulan depan berlaku jadwal shift baru."),
        v("fv_7", "今朝・今晩", "けさ・こんばん", "kesa / konban", "Tadi pagi / Nanti malam", "N5", "KOTOBA", "今朝は少し寒かったので上着を着ました。", "Karena tadi pagi agak dingin, saya memakai jaket."),
        v("fv_8", "先週・来週", "せんしゅう・らいしゅう", "senshuu / raishuu", "Minggu lalu / Minggu depan", "N5", "KOTOBA", "来週の水曜日に健康診断があります。", "Hari Rabu minggu depan ada pemeriksaan kesehatan."),

        // Kata Hitung Wajib (Josuushi)
        v("fv_9", "一つ・二つ・三つ", "ひとつ・ふたつ・みっつ", "hitotsu / futatsu / mittsu", "1 buah, 2 buah, 3 buah (benda umum 1–10)", "N5", "KOTOBA", "りんごとみかんを二つずつください。", "Tolong apel dan jeruk masing-masing dua buah."),
        v("fv_10", "一人・二人・三人", "ひとり・ふたり・さんにん", "hitori / futari / sannin", "1 orang, 2 orang, 3 orang (hitung orang)", "N5", "KOTOBA", "日本のアパートで一人暮らしをしています。", "Saya tinggal sendiri di apartemen di Jepang."),
        v("fv_11", "一本・二本・三本", "いっぽん・にほん・さんぼん", "ippon / nihon / sanbon", "1, 2, 3 batang (botol, payung, pulpen, pohon)", "N5", "KOTOBA", "コンビニでお茶を一本買いました。", "Saya membeli satu botol teh di konbini."),
        v("fv_12", "一枚・二枚", "いちまい・にまい", "ichimai / nimai", "1 lembar, 2 lembar (kertas, baju, piring)", "N5", "KOTOBA", "コピーを三枚お願いできますか。", "Bisakah tolong fotokopi tiga lembar?"),

        // Posisi & Arah
        v("fv_13", "右・左", "みぎ・ひだり", "migi / hidari", "Kanan / Kiri", "N5", "KOTOBA", "次の角を左に曲がると駅が見えます。", "Kalau belok kiri di sudut berikutnya, stasiun akan terlihat."),
        v("fv_14", "前・後ろ", "まえ・うしろ", "mae / ushiro", "Depan / Belakang", "N5", "KOTOBA", "スーパーの前にバス停があります。", "Di depan supermarket ada halte bus."),
        v("fv_15", "隣・近く", "となり・ちかく", "tonari / chikaku", "Sebelah / Dekat sekitar", "N5", "KOTOBA", "寮の近くに大きい公園があります。", "Di dekat asrama ada taman yang besar."),
        v("fv_16", "東・西・南・北", "ひがし・にし・みなみ・きた", "higashi / nishi / minami / kita", "Timur, Barat, Selatan, Utara (arah mata angin)", "N5", "KOTOBA", "駅の東口で待ち合わせしましょう。", "Mari kita bertemu di pintu timur stasiun."),

        // Keluarga & Relasi
        v("fv_17", "家族・両親", "かぞく・りょうしん", "kazoku / ryoushin", "Keluarga / Kedua orang tua", "N5", "KOTOBA", "毎週末、インドネシアの両親に電話します。", "Setiap akhir pekan saya menelepon orang tua di Indonesia."),
        v("fv_18", "兄弟・姉妹", "きょうだい・しまい", "kyoudai / shimai", "Saudara kandung / Saudari perempuan", "N5", "KOTOBA", "私は三人兄弟の長男です。", "Saya anak sulung dari tiga bersaudara."),

        // Bagian Tubuh & Kesehatan (Wajib JFT / Klinik)
        v("fv_19", "頭・お腹", "あたま・おなか", "atama / onaka", "Kepala / Perut", "N5", "KOTOBA", "朝から頭とお腹が少し痛いです。", "Sejak pagi kepala dan perut saya agak sakit."),
        v("fv_20", "喉・咳", "のど・せき", "nodo / seki", "Tenggorokan / Batuk", "N4", "KOTOBA", "喉が痛くて咳が止まりません。", "Tenggorokan sakit dan batuk tidak berhenti."),
        v("fv_21", "怪我・傷", "けが・きず", "kega / kizu", "Cedera / Luka gores", "N4", "KOTOBA", "作業中に指に軽い怪我をしました。", "Saat bekerja, jari saya mengalami cedera ringan."),

        // Kata Sifat & Kata Kerja Harian Wajib
        v("fv_22", "忙しい", "いそがしい", "isogashii", "Sibuk", "N5", "KOTOBA", "今月は仕事がとても忙しいです。", "Bulan ini pekerjaan sangat sibuk."),
        v("fv_23", "静か", "しずか", "shizuka", "Tenang / Sepi (KS-な)", "N5", "KOTOBA", "夜の寮はとても静かです。", "Asrama di malam hari sangat tenang."),
        v("fv_24", "親切", "しんせつ", "shinsetsu", "Ramah / Baik hati (KS-な)", "N4", "KOTOBA", "職場の先輩はとても親切に教えてくれます。", "Senior di tempat kerja mengajari dengan sangat ramah."),
        v("fv_25", "丁寧", "ていねい", "teinei", "Sopan / Teliti / Rapi (KS-な)", "N4", "KOTOBA", "一つひとつ丁寧に作業を行います。", "Mengerjakan pekerjaan satu per satu dengan teliti."),
        v("fv_26", "危ない", "あぶない", "abunai", "Berbahaya", "N5", "KOTOBA", "床が濡れていて危ないので気をつけてください。", "Hati-hati karena lantai basah dan berbahaya."),
        v("fv_27", "間違える", "まちがえる", "machigaeru", "Keliru / Salah (langkah/angka)", "N4", "KOTOBA", "電話番号を間違えてしまいました。", "Saya keliru mencatat nomor telepon."),
        v("fv_28", "届く", "とどく", "todoku", "Sampai / Terkirim (paket/pesan)", "N4", "KOTOBA", "実家から荷物が届きました。", "Paket dari rumah orang tua sudah sampai."),
        v("fv_29", "覚える・忘れる", "おぼえる・わすれる", "oboeru / wasureru", "Mengingat / Melupakan", "N5", "KOTOBA", "新しい言葉は声に出して覚えます。", "Kosakata baru saya hafalkan dengan diucapkan lantang."),
        v("fv_30", "手伝う", "てつだう", "tetsudau", "Membantu", "N5", "KOTOBA", "何かお手伝いできることはありますか。", "Apakah ada sesuatu yang bisa saya bantu?")
    )
}
