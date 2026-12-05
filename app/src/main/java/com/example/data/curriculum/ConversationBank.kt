package com.example.data.curriculum

data class DialogueLine(
    val speaker: String,
    val japanese: String,
    val reading: String,
    val romaji: String,
    val meaningId: String
)

data class ConversationScenario(
    val id: String,
    val category: String,
    val level: String,
    val titleId: String,
    val titleJp: String,
    val titleRomaji: String,
    val situationId: String,
    val culturalTipId: String,
    val lines: List<DialogueLine>
)

object ConversationBank {
    val scenarios: List<ConversationScenario> = listOf(
        ConversationScenario(
            id = "kaiwa_intro",
            category = "Harian",
            level = "N5 / JFT A2",
            titleId = "Perkenalan Diri & Salam Pertama",
            titleJp = "はじめての自己紹介",
            titleRomaji = "Hajimete no Jikoshoukai",
            situationId = "Perkenalan sopan saat hari pertama masuk kelas, asrama, atau tempat kerja di Jepang.",
            culturalTipId = "Di Jepang, ucapkan 'Hajimemashite' di awal dan tutup dengan 'Yoroshiku onegaishimasu' sambil membungkuk ringan (Ojigi ~15–30°).",
            lines = listOf(
                DialogueLine(
                    speaker = "Anda",
                    japanese = "はじめまして。私はリファと申します。",
                    reading = "はじめまして。わたしは　りふぁと　もうします。",
                    romaji = "Hajimemashite. Watashi wa Rifa to moushimasu.",
                    meaningId = "Salam kenal. Nama saya Rifa (bentuk sopan)."
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "インドネシアから来ました。どうぞよろしくお願いします。",
                    reading = "いんどねしあから　きました。どうぞ　よろしく　おねがいします。",
                    romaji = "Indoneshia kara kimashita. Douzo yoroshiku onegaishimasu.",
                    meaningId = "Saya datang dari Indonesia. Mohon bimbingan dan kerja samanya."
                ),
                DialogueLine(
                    speaker = "Senpai",
                    japanese = "こちらこそ、よろしくお願いします。日本の生活には慣れましたか。",
                    reading = "こちらこそ、よろしく　おねがいします。にほんの　せいかつには　なれましたか。",
                    romaji = "Kochira koso, yoroshiku onegaishimasu. Nihon no seikatsu ni wa naremashita ka.",
                    meaningId = "Sama-sama, senang berkenalan. Apakah sudah terbiasa dengan kehidupan di Jepang?"
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "少しずつ慣れてきました。分からないことがあったら教えてください。",
                    reading = "すこしずつ　なれてきました。わからないことが　あったら　おしえてください。",
                    romaji = "Sukoshi zutsu narete kimashita. Wakaranai koto ga attara oshiete kudasai.",
                    meaningId = "Sedikit demi sedikit mulai terbiasa. Jika ada yang belum saya pahami, mohon ajari saya."
                )
            )
        ),
        ConversationScenario(
            id = "kaiwa_konbini",
            category = "Harian",
            level = "N5 / JFT A2",
            titleId = "Belanja di Konbini & Kasir",
            titleJp = "コンビニでの会計",
            titleRomaji = "Konbini de no Kaikei",
            situationId = "Transaksi harian di minimarket Jepang (menghangatkan bento, kantong plastik, dan cara bayar).",
            culturalTipId = "Kasir konbini hampir selalu menanyakan 3 hal: pemanasan bento (atatamemasu ka), kantong plastik (rejibukuro), dan kartu poin.",
            lines = listOf(
                DialogueLine(
                    speaker = "Kasir",
                    japanese = "いらっしゃいませ！お弁当、温めますか。",
                    reading = "いらっしゃいませ！おべんとう、あたためますか。",
                    romaji = "Irasshaimase! Obentou, atatamemasu ka.",
                    meaningId = "Selamat datang! Apakah bentonya mau dihangatkan?"
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "はい、お願いします。",
                    reading = "はい、おねがいします。",
                    romaji = "Hai, onegaishimasu.",
                    meaningId = "Ya, tolong hangatkan."
                ),
                DialogueLine(
                    speaker = "Kasir",
                    japanese = "レジ袋はご利用ですか。",
                    reading = "れじぶくろは　ごりようですか。",
                    romaji = "Rejibukuro wa goriyou desu ka.",
                    meaningId = "Apakah perlu kantong plastik?"
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "いいえ、大丈夫です。エコバッグがあります。",
                    reading = "いいえ、だいじょうぶです。えこばっぐが　あります。",
                    romaji = "Iie, daijoubu desu. Ekobaggu ga arimasu.",
                    meaningId = "Tidak perlu, saya bawa tas belanja sendiri."
                ),
                DialogueLine(
                    speaker = "Kasir",
                    japanese = "お会計は680円になります。お支払い方法はいかがなさいますか。",
                    reading = "おかいけいは　ろっぴゃくはちじゅうえんに　なります。おしはらいほうほうは　いかがなさいますか。",
                    romaji = "Okaikei wa roppyaku hachijuu-en ni narimasu. Oshiharai houhou wa ikaga nasaimasu ka.",
                    meaningId = "Totalnya 680 yen. Anda ingin membayar dengan metode apa?"
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "スイカでお願いします。",
                    reading = "すいかで　おねがいします。",
                    romaji = "Suika de onegaishimasu.",
                    meaningId = "Pakai kartu Suica, tolong."
                )
            )
        ),
        ConversationScenario(
            id = "kaiwa_station",
            category = "Transportasi",
            level = "N5–N4 / JFT A2",
            titleId = "Menanyakan Arah & Transit Kereta",
            titleJp = "駅での乗り換え",
            titleRomaji = "Eki de no Norikae",
            situationId = "Menanyakan peron dan stasiun transit kepada petugas stasiun (Ekiin).",
            culturalTipId = "Awali pertanyaan ke orang asing atau petugas dengan 'Sumimasen' agar terdengar sopan.",
            lines = listOf(
                DialogueLine(
                    speaker = "Anda",
                    japanese = "すみません、東京駅へ行く電車は何番線ですか。",
                    reading = "すみません、とうきょうえきへ　いく　でんしゃは　なんばんせんですか。",
                    romaji = "Sumimasen, Toukyou-eki e iku densha wa nanbansen desu ka.",
                    meaningId = "Permisi, kereta menuju Stasiun Tokyo ada di peron nomor berapa?"
                ),
                DialogueLine(
                    speaker = "Petugas",
                    japanese = "3番線ですよ。次の快速電車に乗ってください。",
                    reading = "さんばんせんですよ。つぎの　かいそくでんしゃに　のってください。",
                    romaji = "Sanbansen desu yo. Tsugi no kaisoku densha ni notte kudasai.",
                    meaningId = "Di peron nomor 3. Silakan naik kereta cepat (kaisoku) berikutnya."
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "途中で乗り換える必要がありますか。",
                    reading = "とちゅうで　のりかえる　ひつようが　ありますか。",
                    romaji = "Tochuu de norikaeru hitsuyou ga arimasu ka.",
                    meaningId = "Apakah perlu transit/ganti kereta di tengah jalan?"
                ),
                DialogueLine(
                    speaker = "Petugas",
                    japanese = "いいえ、乗り換えなしで20分ぐらいで着きます。",
                    reading = "いいえ、のりかえなしで　にじゅっぷんぐらいで　つきます。",
                    romaji = "Iie, norikae nashi de nijuppun gurai de tsukimasu.",
                    meaningId = "Tidak, langsung tanpa transit, sekitar 20 menit sampai."
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "分かりました。ありがとうございます！",
                    reading = "わかりました。ありがとうございます！",
                    romaji = "Wakarimashita. Arigatou gozaimasu!",
                    meaningId = "Saya mengerti. Terima kasih banyak!"
                )
            )
        ),
        ConversationScenario(
            id = "kaiwa_clinic",
            category = "Kesehatan",
            level = "N4 / JFT A2",
            titleId = "Berobat di Klinik & Menjelaskan Gejala",
            titleJp = "病院での診察",
            titleRomaji = "Byouin de no Shinsatsu",
            situationId = "Mendaftar dengan Kartu Asuransi (Hokenshou) dan menjelaskan gejala demam/sakit ke dokter.",
            culturalTipId = "Selalu bawa Kartu Asuransi (保険証) dan Zairyu Card saat berobat di klinik Jepang agar hanya membayar 30% biaya.",
            lines = listOf(
                DialogueLine(
                    speaker = "Resepsionis",
                    japanese = "こんにちは。保険証をお持ちですか。",
                    reading = "こんにちは。ほけんしょうを　おもちですか。",
                    romaji = "Konnichiwa. Hokenshou wo omochi desu ka.",
                    meaningId = "Halo. Apakah Anda membawa kartu asuransi kesehatan?"
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "はい、これです。お願いします。",
                    reading = "はい、これです。おねがいします。",
                    romaji = "Hai, kore desu. Onegaishimasu.",
                    meaningId = "Ya, ini dia. Mohon dibantu."
                ),
                DialogueLine(
                    speaker = "Dokter",
                    japanese = "今日はどうなさいましたか。",
                    reading = "きょうは　どうなさいましたか。",
                    romaji = "Kyou wa dou nasaimashita ka.",
                    meaningId = "Hari ini keluhannya apa?"
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "昨日の夜から熱があって、のども痛いです。",
                    reading = "きのうの　よるから　ねつが　あって、のども　いたいです。",
                    romaji = "Kinou no yoru kara netsu ga atte, nodo mo itai desu.",
                    meaningId = "Sejak tadi malam saya demam, dan tenggorokan juga sakit."
                ),
                DialogueLine(
                    speaker = "Dokter",
                    japanese = "分かりました。お薬を出しますので、食後に飲んでゆっくり休んでください。",
                    reading = "わかりました。おくすりを　だしますので、しょくごに　のんで　ゆっくり　やすんでください。",
                    romaji = "Wakarimashita. Okusuri wo dashimasu node, shokugo ni nonde yukkuri yasunde kudasai.",
                    meaningId = "Baik. Saya berikan obat, silakan diminum setelah makan dan istirahatlah yang cukup."
                )
            )
        ),
        ConversationScenario(
            id = "kaiwa_workplace",
            category = "Kerja & SSW",
            level = "N4–N3 / SSW",
            titleId = "Ho-Ren-So, Izin Terlambat & Konfirmasi Kerja",
            titleJp = "職場での報連相",
            titleRomaji = "Shokuba de no Hourensou",
            situationId = "Menghubungi atasan saat kereta telat serta melaporkan pekerjaan selesai di tempat kerja Jepang.",
            culturalTipId = "Di tempat kerja Jepang, ucapkan 'Otsukaresama desu' saat menyapa rekan/atasan, dan laporkan keterlambatan SEBELUM jam masuk kerja.",
            lines = listOf(
                DialogueLine(
                    speaker = "Anda",
                    japanese = "お疲れ様です。リファです。今、電車が事故で止まってしまいました。",
                    reading = "おつかれさまです。りふぁです。いま、でんしゃが　じこで　とまってしまいました。",
                    romaji = "Otsukaresama desu. Rifa desu. Ima, densha ga jiko de tomatte shimaimashita.",
                    meaningId = "Terima kasih atas kerja kerasnya. Saya Rifa. Sekarang kereta berhenti karena kecelakaan."
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "15分ほど遅れそうです。申し訳ございません。",
                    reading = "じゅうごふんほど　おくれそうです。もうしわけございません。",
                    romaji = "Juugofun hodo okuresou desu. Moushiwake gozaimasen.",
                    meaningId = "Sepertinya saya akan terlambat sekitar 15 menit. Mohon maaf yang sebesar-besarnya."
                ),
                DialogueLine(
                    speaker = "Atasan",
                    japanese = "連絡ありがとう。分かりました。気をつけて来てくださいね。",
                    reading = "れんらく　ありがとう。わかりました。きをつけて　きてくださいね。",
                    romaji = "Renraku arigatou. Wakarimashita. Ki wo tsukete kite kudasai ne.",
                    meaningId = "Terima kasih sudah menghubungi. Baik, hati-hati di jalan ya."
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "ありがとうございます。着いたらすぐ報告します。",
                    reading = "ありがとうございます。ついたら　すぐ　ほうこくします。",
                    romaji = "Arigatou gozaimasu. Tsuitara sugu houkoku shimasu.",
                    meaningId = "Terima kasih. Begitu tiba saya akan segera melapor."
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "すみません、もう一度手順を確認してもよろしいでしょうか。",
                    reading = "すみません、もういちど　てじゅんを　かくにんしても　よろしいでしょうか。",
                    romaji = "Sumimasen, mou ichido tejun wo kakunin shitemo yoroshii deshou ka.",
                    meaningId = "Permisi, bolehkah saya mengonfirmasi prosedur kerjanya sekali lagi?"
                )
            )
        ),
        ConversationScenario(
            id = "kaiwa_kaigo_hospitality",
            category = "Kerja & SSW",
            level = "SSW Kaigo / Hotel",
            titleId = "Komunikasi Ramah Kaigo & Pelayanan Tamu",
            titleJp = "介護・接客のていねいな会話",
            titleRomaji = "Kaigo • Sekkyaku no Teinei na Kaiwa",
            situationId = "Kalimat lembut pendampingan lansia (Koe-kake) dan sambutan sopan (Keigo) untuk pekerjaan SSW.",
            culturalTipId = "Di bidang Kaigo, selalu beri tahu lansia sebelum menyentuh atau memindahkan tubuhnya (Koe-kake) agar mereka merasa aman dan dihormati.",
            lines = listOf(
                DialogueLine(
                    speaker = "Perawat",
                    japanese = "田中さん、おはようございます。よく眠れましたか。",
                    reading = "たなかさん、おはようございます。よく　ねむれましたか。",
                    romaji = "Tanaka-san, ohayou gozaimasu. Yoku nemuremashita ka.",
                    meaningId = "Selamat pagi Bapak/Ibu Tanaka. Apakah tidurnya nyenyak?"
                ),
                DialogueLine(
                    speaker = "Perawat",
                    japanese = "これから車椅子へ移りますね。ブレーキを確認します。",
                    reading = "これから　くるまいすへ　うつりますね。ぶれーきを　かくにんします。",
                    romaji = "Kore kara kurumaisu e utsurimasu ne. Bureeki wo kakunin shimasu.",
                    meaningId = "Sekarang kita pindah ke kursi roda ya. Saya cek remnya dulu."
                ),
                DialogueLine(
                    speaker = "Perawat",
                    japanese = "無理をしないで、ゆっくり立ち上がりましょう。",
                    reading = "むりを　しないで、ゆっくり　たちあがりましょう。",
                    romaji = "Muri wo shinaide, yukkuri tachiagarimashou.",
                    meaningId = "Jangan dipaksakan, mari berdiri pelan-pelan."
                ),
                DialogueLine(
                    speaker = "Staf Hotel",
                    japanese = "いらっしゃいませ。ご予約のお名前をお伺いできますか。",
                    reading = "いらっしゃいませ。ごよやくの　おなまえを　おうかがいできますか。",
                    romaji = "Irasshaimase. Go-yoyaku no onamae wo oukagai dekimasu ka.",
                    meaningId = "Selamat datang. Bolehkah saya mengetahui nama reservasi Anda?"
                ),
                DialogueLine(
                    speaker = "Staf Hotel",
                    japanese = "かしこまりました。少々お待ちくださいませ。",
                    reading = "かしこまりました。しょうしょう　おまちくださいませ。",
                    romaji = "Kashikomarimashita. Shoushou omachi kudasaimase.",
                    meaningId = "Baik, dimengerti. Mohon tunggu sebentar."
                )
            )
        ),
        ConversationScenario(
            id = "kaiwa_shiyakusho",
            category = "Harian",
            level = "N4 / JFT A2",
            titleId = "Urus Alamat & Zairyu di Balai Kota",
            titleJp = "市役所での転入届",
            titleRomaji = "Shiyakusho de no Tennyuu Todoke",
            situationId = "Melaporkan alamat tempat tinggal baru dan meminta surat domisili (Juuminhyou) di Shiyakusho.",
            culturalTipId = "Setelah pindah rumah di Jepang, Anda wajib melapor ke Shiyakusho dalam waktu 14 hari dengan membawa Paspor dan Kartu Zairyu.",
            lines = listOf(
                DialogueLine(
                    speaker = "Anda",
                    japanese = "すみません、引っ越しをして住所の登録をしたいのですが。",
                    reading = "すみません、ひっこしをして　じゅうしょの　とうろくを　したいのですが。",
                    romaji = "Sumimasen, hikkoshi wo shite juusho no touroku wo shitai no desu ga.",
                    meaningId = "Permisi, saya baru pindah dan ingin mendaftarkan alamat tinggal."
                ),
                DialogueLine(
                    speaker = "Petugas",
                    japanese = "かしこまりました。在留カードとパスポートをお預かりできますか。",
                    reading = "かしこまりました。ざいりゅうかーどと　ぱすぽーとを　おあずかりできますか。",
                    romaji = "Kashikomarimashita. Zairyuu kaado to pasupooto wo oazukari dekimasu ka.",
                    meaningId = "Baik. Bolehkah saya meminjam Kartu Zairyu dan paspor Anda?"
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "はい、こちらです。住民票も一枚いただけますか。",
                    reading = "はい、こちらです。じゅうみんひょうも　いちまい　いただけますか。",
                    romaji = "Hai, kochira desu. Juuminhyou mo ichimai itadakemasu ka.",
                    meaningId = "Ya, ini dia. Bolehkah saya sekalian meminta satu lembar surat domisili?"
                ),
                DialogueLine(
                    speaker = "Petugas",
                    japanese = "はい、こちらの用紙に新しい住所を書いて三番窓口へお出しください。",
                    reading = "はい、こちらの　ようしに　あたらしい　じゅうしょを　かいて　さんばんまどぐちへ　おだしください。",
                    romaji = "Hai, kochira no youshi ni atarashii juusho wo kaite sanban madoguchi e odashi kudasai.",
                    meaningId = "Baik, silakan tulis alamat baru di formulir ini lalu serahkan ke loket nomor 3."
                )
            )
        ),
        ConversationScenario(
            id = "kaiwa_post",
            category = "Harian",
            level = "N4 / JFT A2",
            titleId = "Kirim Paket & Re-Delivery Kantor Pos",
            titleJp = "郵便局で荷物を送る",
            titleRomaji = "Yuubinkyoku de Nimotsu wo Okuru",
            situationId = "Mengirim paket ke Indonesia di kantor pos Jepang dan memilih metode pengiriman (EMS / Udara / Laut).",
            culturalTipId = "Di kantor pos Jepang, selalu ditanyakan isi paket (nakami) untuk aturan bea cukai dan baterai lithium.",
            lines = listOf(
                DialogueLine(
                    speaker = "Anda",
                    japanese = "すみません、この荷物をインドネシアまで送りたいです。",
                    reading = "すみません、このにもつを　いんどねしあまで　おくりたいです。",
                    romaji = "Sumimasen, kono nimotsu wo Indoneshia made okuritai desu.",
                    meaningId = "Permisi, saya ingin mengirim paket ini ke Indonesia."
                ),
                DialogueLine(
                    speaker = "Petugas Pos",
                    japanese = "中身は何が入っていますか。電池やスプレーは入っていますか。",
                    reading = "なかみは　なにが　はいっていますか。でんちや　すぷれーは　はいっていますか。",
                    romaji = "Nakami wa nani ga haitte imasu ka. Denchi ya supuree wa haitte imasu ka.",
                    meaningId = "Isinya apa saja? Apakah ada baterai atau kaleng semprot di dalamnya?"
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "いいえ、お菓子と服だけです。一番安い方法でお願いします。",
                    reading = "いいえ、おかしと　ふくだけです。いちばん　やすい　ほうほうで　おねがいします。",
                    romaji = "Iie, okashi to fuku dake desu. Ichiban yasui houhou de onegaishimasu.",
                    meaningId = "Tidak ada, hanya camilan dan pakaian. Tolong dengan cara paling hemat."
                ),
                DialogueLine(
                    speaker = "Petugas Pos",
                    japanese = "船便なら一番お安いですが、一か月から二か月ほどかかります。",
                    reading = "ふなびんなら　いちばん　おやすいですが、いっかげつから　にかげつほど　かかります。",
                    romaji = "Funabin nara ichiban oyasui desu ga, ikkagetsu kara nikagetsu hodo kakarimasu.",
                    meaningId = "Jalur laut paling murah, namun memakan waktu sekitar satu hingga dua bulan."
                )
            )
        ),
        ConversationScenario(
            id = "kaiwa_factory",
            category = "Kerja & SSW",
            level = "SSW / N4",
            titleId = "Ho-Ren-So Lapor Masalah Mesin Pabrik",
            titleJp = "工場での報連相（異常報告）",
            titleRomaji = "Koujou de no Hou-Ren-Sou (Ijou Houkoku)",
            situationId = "Melaporkan temuan produk cacat (NG) dan bunyi aneh pada mesin pabrik kepada pemimpin lini.",
            culturalTipId = "Di pabrik Jepang, JANGAN pernah memperbaiki atau menyembunyikan masalah sendiri. Hentikan mesin lalu segera lapor (報連相)!",
            lines = listOf(
                DialogueLine(
                    speaker = "Anda",
                    japanese = "リーダー、今よろしいでしょうか。報告があります。",
                    reading = "りーだー、いま　よろしいでしょうか。ほうこくが　あります。",
                    romaji = "Riidaa, ima yoroshii deshou ka. Houkoku ga arimasu.",
                    meaningId = "Leader, apakah boleh meminta waktunya sebentar? Ada laporan."
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "三番ラインの機械から変な音がして、不良品が二個出ました。",
                    reading = "さんばんらいんの　きかいから　へんなおとがして、ふりょうひんが　にこ　でました。",
                    romaji = "Sanban rain no kikai kara hen na oto ga shite, furyouhin ga niko demashita.",
                    meaningId = "Mesin di lini 3 mengeluarkan bunyi aneh dan muncul 2 produk cacat (NG)."
                ),
                DialogueLine(
                    speaker = "Leader",
                    japanese = "よく気づいてすぐ報告してくれたね！機械は止めてある？",
                    reading = "よく　きづいて　すぐ　ほうこくしてくれたね！きかいは　とめてある？",
                    romaji = "Yoku kidzuite sugu houkoku shite kureta ne! Kikai wa tomete aru?",
                    meaningId = "Bagus sekali kamu peka dan langsung melapor! Mesinnya sudah dimatikan?"
                ),
                DialogueLine(
                    speaker = "Anda",
                    japanese = "はい、非常停止で止めて、不良品は赤い箱に分けました。",
                    reading = "はい、ひじょうていしで　とめて、ふりょうひんは　あかいはこに　わけました。",
                    romaji = "Hai, hijou teishi de tomete, furyouhin wa akai hako ni wakemashita.",
                    meaningId = "Ya, sudah saya hentikan dengan tombol darurat dan produk NG dipisah ke kotak merah."
                )
            )
        ),
        ConversationScenario(
            id = "kaiwa_restaurant_ssw",
            category = "Kerja & SSW",
            level = "SSW / JFT A2",
            titleId = "Melayani Pesanan & Alergi di Restoran",
            titleJp = "飲食店での接客とアレルギー確認",
            titleRomaji = "Inshokuten de no Sekkyaku to Arerugii Kakunin",
            situationId = "Mencatat pesanan tamu, mengonfirmasi alergi makanan, dan mengulang pesanan (Fukushou) secara sopan.",
            culturalTipId = "Selalu ulangi pesanan tamu (復唱 / fukushou) dan cek daftar alergen dapur jika ragu — jangan pernah menebak!",
            lines = listOf(
                DialogueLine(
                    speaker = "Anda (Staf)",
                    japanese = "いらっしゃいませ！ご注文はお決まりでしょうか。",
                    reading = "いらっしゃいませ！ごちゅうもんは　おきまりでしょうか。",
                    romaji = "Irasshaimase! Go-chuumon wa okimari deshou ka.",
                    meaningId = "Selamat datang! Apakah sudah siap memesan?"
                ),
                DialogueLine(
                    speaker = "Tamu",
                    japanese = "唐揚げ定食を一つください。あのう、卵アレルギーがあるのですが大丈夫ですか。",
                    reading = "からあげていしょくを　ひとつ　ください。あのう、たまごあれるぎーが　あるのですが　だいじょうぶですか。",
                    romaji = "Karaage teishoku wo hitotsu kudasai. Anou, tamago arerugii ga aru no desu ga daijoubu desu ka.",
                    meaningId = "Saya pesan satu set ayam goreng Karaage. Permisi, saya alergi telur, apakah aman?"
                ),
                DialogueLine(
                    speaker = "Anda (Staf)",
                    japanese = "かしこまりました。念のためキッチンに確認して参りますので、少々お待ちくださいませ。",
                    reading = "かしこまりました。ねんのため　きっちんに　かくにんして　まいりますので、しょうしょう　おまちくださいませ。",
                    romaji = "Kashikomarimashita. Nen no tame kicchin ni kakunin shite mairimasu node, shoushou omachi kudasaimase.",
                    meaningId = "Baik, dimengerti. Untuk memastikan 100%, saya akan cek ke dapur terlebih dahulu, mohon tunggu sebentar."
                ),
                DialogueLine(
                    speaker = "Anda (Staf)",
                    japanese = "お待たせいたしました。唐揚げには卵不使用ですが、ドレッシングは別添えにいたしましょうか。",
                    reading = "おまたせいたしました。からあげには　たまごふしようですが、どれっしんぐは　べつぞえに　いたしましょうか。",
                    romaji = "Omatase itashimashita. Karaage ni wa tamago fushiyou desu ga, doresshingu wa betsuzoe ni itashimashou ka.",
                    meaningId = "Terima kasih sudah menunggu. Ayam Karaage bebas telur, apakah saus saladnya mau kami pisahkan?"
                )
            )
        )
    )
}
