package com.example.data.curriculum

data class MensetsuQaItem(
    val id: String,
    val tag: String,
    val questionJp: String,
    val questionReading: String,
    val questionRomaji: String,
    val questionId: String,
    val answerJp: String,
    val answerReading: String,
    val answerRomaji: String,
    val answerId: String,
    val impressionTipId: String
)

data class SswMensetsuTemplate(
    val sectorCode: String,
    val sectorLabel: String,
    val sectorJp: String,
    val passRateFormulaId: String,
    val introJp: String,
    val introReading: String,
    val introRomaji: String,
    val introId: String,
    val qaList: List<MensetsuQaItem>,
    val reverseQuestionJp: String,
    val reverseQuestionReading: String,
    val reverseQuestionRomaji: String,
    val reverseQuestionId: String,
    val closingJp: String,
    val closingReading: String,
    val closingRomaji: String,
    val closingId: String,
    val keyScoringPoints: List<String>,
    val avoidNgPoints: List<String>
)

/**
 * Template Mensetsu (Wawancara User Jepang) lengkap untuk seluruh 5 bidang SSW / Tokutei Ginou.
 * Menggunakan placeholder {NAME}, {AGE}, dan {CITY} yang otomatis terisi nama & data pengguna secara real-time.
 */
object SswMensetsuBank {

    fun formatPersonal(text: String, name: String, age: String, city: String): String {
        val safeName = name.trim().ifEmpty { "リファ" }
        val safeAge = age.trim().ifEmpty { "23" }
        val safeCity = city.trim().ifEmpty { "ジャワ" }
        return text
            .replace("{NAME}", safeName)
            .replace("{AGE}", safeAge)
            .replace("{CITY}", safeCity)
    }

    val templates: List<SswMensetsuTemplate> = listOf(
        // ==================== 1. SSW KAIGO ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_KAIGO",
            sectorLabel = "Kaigo (Perawat Lansia)",
            sectorJp = "介護・特定技能 面接",
            passRateFormulaId = "User panti lansia Jepang paling menilai: senyum hangat, kesabaran tinggi, suara jelas dan lembut, kesiapan shift malam, serta niat tulus merawat lansia minimal 3–5 tahun.",
            introJp = "はじめまして。インドネシアの{CITY}から参りました、{NAME}と申します。年齢は{AGE}歳です。JFT-Basicと介護の特定技能試験に合格しております。私の強みは、いつも笑顔で丁寧に人と接することができる点です。日本の介護現場で、利用者様に安心して笑顔で過ごしていただけるよう、一生懸命頑張ります。本日はよろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}から　まいりました、{NAME}と　もうします。ねんれいは　{AGE}さいです。JFTべーしっくと　かいごの　とくていぎのうしけんに　ごうかくして　おります。わたしの　つよみは、いつも　えがおで　ていねいに　ひとと　せっすることが　できる　てんです。にほんの　かいごげんばで、りようしゃさまに　あんしんして　えがおで　すごして　いただけるよう、いっしょうけんめい　がんばります。ほんじつは　よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} kara mairimashita, {NAME} to moushimasu. Nenrei wa {AGE}-sai desu. JFT-Basic to kaigo no tokutei ginou shiken ni goukaku shite orimasu. Watashi no tsuyomi wa, itsumo egao de teinei ni hito to sessuru koto ga dekiru ten desu. Nihon no kaigo genba de, riyousha-sama ni anshin shite egao de sugoshite itadakeru you, isshoukenmei ganbarimasu. Honjitsu wa yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME}, datang dari {CITY}, Indonesia. Usia saya {AGE} tahun. Saya telah lulus JFT-Basic dan ujian SSW Kaigo. Kelebihan saya adalah selalu berinteraksi dengan ramah, sabar, dan tersenyum. Di fasilitas keperawatan Jepang, saya akan berusaha sungguh-sungguh agar para lansia merasa aman dan bahagia. Mohon bimbingannya hari ini.",
            qaList = listOf(
                MensetsuQaItem(
                    id = "mk_1",
                    tag = "志望動機 • Motivasi",
                    questionJp = "なぜ日本で介護の仕事をしたいですか。",
                    questionReading = "なぜ　にほんで　かいごの　しごとを　したいですか。",
                    questionRomaji = "Naze Nihon de kaigo no shigoto wo shitai desu ka.",
                    questionId = "Mengapa Anda ingin bekerja di bidang Kaigo di Jepang?",
                    answerJp = "私はお年寄りと話すことが大好きで、家族の世話をした経験から介護にやりがいを感じました。日本の高い介護技術と自立支援の考え方を学び、将来は介護福祉士の資格も目指したいです。",
                    answerReading = "わたしは　おとしよりと　はなすことが　だいすきで、かぞくの　せわを　した　けいけんから　かいごに　やりがいを　かんじました。にほんの　たかい　かいごぎじゅつと　じりつしえんの　かんがえかたを　まなび、しょうらいは　かいごふくししの　しかくも　めざしたいです。",
                    answerRomaji = "Watashi wa otoshiyori to hanasu koto ga daisuki de, kazoku no sewa wo shita keiken kara kaigo ni yarigai wo kanjimashita. Nihon no takai kaigo gijutsu to jiritsu shien no kangaekata wo manabi, shourai wa kaigo fukushishi no shikaku mo mezashitai desu.",
                    answerId = "Saya sangat senang berbicara dengan lansia, dan dari pengalaman merawat keluarga saya merasakan makna mendalam dalam pekerjaan Kaigo. Saya ingin mempelajari teknik keperawatan dan prinsip kemandirian Jepang serta bercita-cita meraih sertifikasi Kaigo Fukushishi.",
                    impressionTipId = "Menyebut kata kunci 「自立支援 (dukungan kemandirian)」 dan 「介護福祉士 (target sertifikasi nasional)」 langsung memberi kesan serius dan jangka panjang!"
                ),
                MensetsuQaItem(
                    id = "mk_2",
                    tag = "夜勤・体力 • Shift Malam & Fisik",
                    questionJp = "夜勤や排泄介助など大変な仕事もありますが、大丈夫ですか。",
                    questionReading = "やきんや　はいせつかいじょなど　たいへんな　しごとも　ありますが、だいじょうぶですか。",
                    questionRomaji = "Yakin ya haisetsu kaijo nado taihen na shigoto mo arimasu ga, daijoubu desu ka.",
                    questionId = "Ada pekerjaan berat seperti shift malam dan bantuan toilet/popok, apakah tidak masalah?",
                    answerJp = "はい、全く問題ありません。体力には自信があり、毎日運動して健康管理をしています。排泄介助も利用者様の大切な生活支援ですので、プライバシーを守りながら心を込めて行います。",
                    answerReading = "はい、まったく　もんだい　ありません。たいりょくには　じしんが　あり、まいにち　うんどうして　けんこうかんりを　しています。はいせつかいじょも　りようしゃさまの　たいせつな　せいかつしえんですので、ぷらいばしーを　まもりながら　こころを　こめて　おこないます。",
                    answerRomaji = "Hai, mattaku mondai arimasen. Tairyoku ni wa jishin ga ari, mainichi undou shite kenkou kanri wo shite imasu. Haisetsu kaijo mo riyousha-sama no taisetsu na seikatsu shien desu node, puraibashii wo mamorinagara kokoro wo komete okonaimasu.",
                    answerId = "Ya, sama sekali tidak masalah. Saya percaya diri dengan stamina saya dan rutin berolahraga menjaga kesehatan. Bantuan eliminasi juga bagian penting dalam mendukung kehidupan lansia, jadi saya akan melakukannya dengan sepenuh hati sambil menjaga privasi mereka.",
                    impressionTipId = "Jawab tegas 「全く問題ありません」 dengan raut wajah yakin — jangan ragu-ragu karena ini pertanyaan penyaring nomor 1 di Kaigo."
                ),
                MensetsuQaItem(
                    id = "mk_3",
                    tag = "長所・短所 • Kelebihan & Kekurangan",
                    questionJp = "あなたの長所と短所を教えてください。",
                    questionReading = "あなたの　ちょうしょと　たんしょを　おしえて　ください。",
                    questionRomaji = "Anata no chousho to tansho wo oshiete kudasai.",
                    questionId = "Tolong sebutkan kelebihan dan kekurangan Anda.",
                    answerJp = "長所は忍耐強く、誰とでも明るく協力できることです。短所は少し慎重すぎるところですが、その分、確認作業や報連相を徹底し、ミスを防ぐように活かしています。",
                    answerReading = "ちょうしょは　にんたいづよく、だれとでも　あかるく　きょうりょく　できることです。たんしょは　すこし　しんちょうすぎる　ところですが、そのぶん、かくにんさぎょうや　ほうれんそうを　てっていし、みすを　ふせぐように　いかしています。",
                    answerRomaji = "Chousho wa nintaizuyoku, dare to demo akaruku kyouryoku dekiru koto desu. Tansho wa sukoshi shinchou sugiru tokoro desu ga, sono bun, kakunin sagyou ya hourensou wo tettei shi, misu wo fusegu you ni ikashite imasu.",
                    answerId = "Kelebihan saya adalah sabar, tekun, dan mampu bekerja sama dengan ceria bersama siapa saja. Kekurangan saya sedikit terlalu berhati-hati, namun saya memanfaatkannya untuk selalu mengecek ulang dan menerapkan Ho-Ren-So agar terhindar dari kesalahan.",
                    impressionTipId = "Jangan pernah menyebut kekurangan fatal (seperti 'malas' atau 'mudah marah'). Gunakan kekurangan yang bisa diubah menjadi nilai positif kerja."
                ),
                MensetsuQaItem(
                    id = "mk_4",
                    tag = "困難対応 • Situasi Sulit",
                    questionJp = "利用者様に強く怒られたり拒否されたりしたら、どう対応しますか。",
                    questionReading = "りようしゃさまに　つよく　おこられたり　きょひされたりしたら、どう　たいおうしますか。",
                    questionRomaji = "Riyousha-sama ni tsuyoku okoraretari kyohi saretari shitara, dou taiou shimasu ka.",
                    questionId = "Jika lansia marah keras atau menolak dibantu, bagaimana Anda menanganinya?",
                    answerJp = "まず否定せず、落ち着いた優しい声でお話をよく聞きます。時間を置いてもう一度声をかけ、難しい場合はすぐに先輩やリーダーに相談してチームで対応します。",
                    answerReading = "まず　ひていせず、おちついた　やさしい　こえで　おはなしを　よく　ききます。じかんを　おいて　もういちど　こえを　かけ、むずかしい　ばあいは　すぐに　せんぱいや　りーだーに　そうだんして　ちーむで　たいおうします。",
                    answerRomaji = "Mazu hitei sezu, ochitsuita yasashii koe de ohanashi wo yoku kikimasu. Jikan wo oite mou ichido koe wo kake, muzukashii baai wa sugu ni senpai ya riidaa ni soudan shite chiimu de taiou shimasu.",
                    answerId = "Pertama saya tidak membantah, melainkan mendengarkan dengan suara tenang dan lembut. Saya beri jeda sejenak lalu menyapa kembali, dan bila sulit segera berkonsultasi ke senior atau leader untuk ditangani bersama tim.",
                    impressionTipId = "Menunjukkan pemahaman 'tidak membantah' + 'kerja tim (チームケア)' membuat pewawancara yakin Anda siap langsung terjun di panti."
                )
            ),
            reverseQuestionJp = "入社までに、職場で特に使われる介護用語や準備しておくべきことはありますか。",
            reverseQuestionReading = "にゅうしゃまでに、しょくばで　とくに　つかわれる　かいごようごや　じゅんびして　おくべき　ことは　ありますか。",
            reverseQuestionRomaji = "Nyuusha made ni, shokuba de toku ni tsukawareru kaigo yougo ya junbi shite okubeki koto wa arimasu ka.",
            reverseQuestionId = "Sebelum mulai bekerja, apakah ada istilah Kaigo khusus di fasilitas ini atau hal yang sebaiknya saya persiapkan dari sekarang?",
            closingJp = "本日は貴重なお時間をいただき、誠にありがとうございました。御施設の一員として貢献できるよう全力で努力いたします。失礼いたします。",
            closingReading = "ほんじつは　きちょうな　おじかんを　いただき、まことに　ありがとう　ございました。ごしせつの　いちいんとして　こうけんできるよう　ぜんりょくで　どりょく　いたします。しつれい　いたします。",
            closingRomaji = "Honjitsu wa kichou na ojikan wo itadaki, makoto ni arigatou gozaimashita. Goshisetsu no ichiin to shite kouken dekiru you zenryoku de doryoku itashimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih banyak atas waktu berharga hari ini. Saya akan berusaha semaksimal mungkin untuk berkontribusi sebagai bagian dari fasilitas Anda. Permisi.",
            keyScoringPoints = listOf(
                "Jaga senyum alami sepanjang wawancara — wajah ramah bernilai 50% kelulusan Kaigo.",
                "Bicaralah dengan suara jelas dan ritme tenang (mudah didengar lansia).",
                "Tekankan siap bekerja jangka panjang (minimal 3–5 tahun) & belajar JLPT N3/N2."
            ),
            avoidNgPoints = listOf(
                "Menjawab alasan kerja hanya karena 'gaji besar' tanpa menyinggung ketulusan merawat lansia.",
                "Terlihat kaku, cemberut, atau menjawab dengan satu kata singkat ('Hai' saja tanpa penjelasan)."
            )
        ),

        // ==================== 2. SSW FOOD / GAISHOKU ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_FOOD",
            sectorLabel = "Gaishoku (Restoran & F&B)",
            sectorJp = "外食業・特定技能 面接",
            passRateFormulaId = "Manajer restoran Jepang paling mencari kandidat yang: berenergi ceria (元気), bersih/rapi (清潔感), patuh higienitas HACCP, cepat tanggap di jam sibuk, serta sopan melayani pelanggan.",
            introJp = "はじめまして。インドネシアの{CITY}出身の{NAME}と申します。{AGE}歳です。外食業の特定技能試験とJFT-Basicに合格しました。私は明るく元気な挨拶と、清潔を意識した丁寧な作業が得意です。日本の飲食店で美味しい料理と心のこもった接客をお客様に届けたいです。本日はよろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}しゅっしんの　{NAME}と　もうします。{AGE}さいです。がいしょくぎょうの　とくていぎのうしけんと　JFTべーしっくに　ごうかくしました。わたしは　あかるく　げんきな　あいさつと、せいけつを　いしきした　ていねいな　さぎょうが　とくいです。にほんの　いんしょくてんで　おいしい　りょうりと　こころのこもった　せっきゃくを　おきゃくさまに　とどけたいです。ほんじつは　よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} shusshin no {NAME} to moushimasu. {AGE}-sai desu. Gaishokugyou no tokutei ginou shiken to JFT-Basic ni goukaku shimashita. Watashi wa akaruku genki na aisatsu to, seiketsu wo ishiki shita teinei na sagyou ga tokui desu. Nihon no inshokuten de oishii ryouri to kokoro no komotta sekkyaku wo okyakusama ni todoketai desu. Honjitsu wa yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME} berasal dari {CITY}, Indonesia, usia {AGE} tahun. Saya telah lulus ujian SSW Restoran dan JFT-Basic. Keunggulan saya adalah salam yang ceria penuh semangat serta kerja rapi yang mengutamakan kebersihan. Saya ingin menyajikan hidangan lezat dan pelayanan sepenuh hati di restoran Jepang. Mohon bimbingannya hari ini.",
            qaList = listOf(
                MensetsuQaItem(
                    id = "mf_1",
                    tag = "志望動機 • Motivasi Restoran",
                    questionJp = "なぜ外食業を選んだのですか。",
                    questionReading = "なぜ　がいしょくぎょうを　えらんだのですか。",
                    questionRomaji = "Naze gaishokugyou wo eranda no desu ka.",
                    questionId = "Mengapa Anda memilih bidang restoran/F&B?",
                    answerJp = "料理をすることと人の笑顔を見ることが大好きだからです。日本の飲食店は衛生管理とおもてなしが世界一だと学びました。現場でプロの調理と接客を身につけ、長く活躍したいです。",
                    answerReading = "りょうりを　することと　ひとの　えがおを　みることが　だいすきだからです。にほんの　いんしょくてんは　えいせいかんりと　おもてなしが　せかいいちだと　まなびました。げんばで　ぷろの　ちょうりと　せっきゃくを　みにつけ、ながく　かつやくしたいです。",
                    answerRomaji = "Ryouri wo suru koto to hito no egao wo miru koto ga daisuki dakara desu. Nihon no inshokuten wa eisei kanri to omotenashi ga sekai-ichi da to manabimashita. Genba de puro no chouri to sekkyaku wo mi ni tsuke, nagaku katsuyaku shitai desu.",
                    answerId = "Karena saya sangat menyukai memasak dan melihat senyum orang lain. Saya belajar bahwa sanitasi dan omotenashi restoran Jepang terbaik di dunia. Saya ingin menguasai teknik masak dan pelayanan profesional serta berkarier jangka panjang.",
                    impressionTipId = "Menggabungkan 「衛生管理 (manajemen sanitasi)」 dan 「おもてなし (pelayanan tulus)」 membuktikan Anda mengerti DNA restoran Jepang."
                ),
                MensetsuQaItem(
                    id = "mf_2",
                    tag = "衛生・ルール • Higienitas & Alergi",
                    questionJp = "飲食店で働く上で、一番大切だと思うことは何ですか。",
                    questionReading = "いんしょくてんで　はたらくうえで、いちばん　たいせつだと　おもうことは　なんですか。",
                    questionRomaji = "Inshokuten de hataraku ue de, ichiban taisetsu da to omou koto wa nan desu ka.",
                    questionId = "Menurut Anda, apa hal terpenting saat bekerja di restoran?",
                    answerJp = "食中毒を防ぐ衛生管理と、お客様への元気な挨拶・笑顔です。手洗いや温度管理、アレルギー確認などのマニュアルを毎回徹底して守ります。",
                    answerReading = "しょくちゅうどくを　ふせぐ　えいせいかんりと、おきゃくさまへの　げんきな　あいさつ・えがおです。てあらいや　おんどかんり、あれるぎーかくにんなどの　まにゅあるを　まいかい　てっていして　まもります。",
                    answerRomaji = "Shokuchuudoku wo fusegu eisei kanri to, okyakusama e no genki na aisatsu・egao desu. Tearai ya ondo kanri, arerugii kakunin nado no manyuaru wo maikai tettei shite mamorimasu.",
                    answerId = "Manajemen kebersihan untuk mencegah keracunan makanan, serta sapaan ceria dan senyum kepada tamu. Saya akan selalu mematuhi manual cuci tangan, kontrol suhu, dan pengecekan alergen secara ketat.",
                    impressionTipId = "Jawaban ini langsung menyentuh 3 pilar ujian SSW Gaishoku sekaligus — pewawancara pasti terkesan!"
                ),
                MensetsuQaItem(
                    id = "mf_3",
                    tag = "繁忙期・立ち仕事 • Jam Sibuk & Agama",
                    questionJp = "忙しい時間帯や立ち仕事、シフト勤務でも頑張れますか。",
                    questionReading = "いそがしい　じかんたいや　たちしごと、しふときんむでも　がんばれますか。",
                    questionRomaji = "Isogashii jikantai ya tachishigoto, shifuto kinmu demo ganbaremasu ka.",
                    questionId = "Apakah Anda sanggup bekerja berdiri lama di jam ramai dan sistem shift?",
                    answerJp = "はい、体力がありチームで協力して動くことが好きなので大丈夫です。忙しいときほど周りをよく見て、報連相を大切にしながらスピーディーかつ正確に動きます。",
                    answerReading = "はい、たいりょくが　あり　ちーむで　きょうりょくして　うごくことが　すきなので　だいじょうぶです。いそがしいときほど　まわりを　よくみて、ほうれんそうを　たいせつに　しながら　すぴーでぃーかつ　せいかくに　うごきます。",
                    answerRomaji = "Hai, tairyoku ga ari chiimu de kyouryoku shite ugoku koto ga suki nanode daijoubu desu. Isogashii toki hodo mawari wo yoku mite, hourensou wo taisetsu ni shinagara supiidii katsu seikaku ni ugokimasu.",
                    answerId = "Ya, saya memiliki stamina baik dan senang bergerak kompak bersama tim sehingga tidak masalah. Justru saat jam sibuk, saya akan peka melihat sekitar dan bekerja cepat sekaligus teliti dengan menjaga Ho-Ren-So.",
                    impressionTipId = "Catatan penting: jika Anda Muslim dan pewawancara menanyakan soal menyentuh daging babi/alkohol dengan sarung tangan, jawab jujur & jelas dari awal agar cocok di kedua pihak."
                )
            ),
            reverseQuestionJp = "お店で特に人気のあるメニューや、新人が最初に覚えるべき仕事内容を教えていただけますか。",
            reverseQuestionReading = "おみせで　とくに　にんきの　ある　めにゅーや、しんじんが　さいしょに　おぼえるべき　しごとないようを　おしえて　いただけますか。",
            reverseQuestionRomaji = "Omise de toku ni ninki no aru menyuu ya, shinjin ga saisho ni oboerubeki shigoto naiyou wo oshiete itadakemasu ka.",
            reverseQuestionId = "Bolehkah saya tahu menu paling populer di restoran ini dan tugas pertama apa yang sebaiknya dipelajari staf baru?",
            closingJp = "本日はお時間をいただきありがとうございました。笑顔と元気を忘れず、お店の発展に貢献できるよう頑張ります。失礼いたします。",
            closingReading = "ほんじつは　おじかんを　いただき　ありがとう　ございました。えがおと　げんきを　わすれず、おみせの　はってんに　こうけんできるよう　がんばります。しつれい　いたします。",
            closingRomaji = "Honjitsu wa ojikan wo itadaki arigatou gozaimashita. Egao to genki wo wasurezu, omise no hatten ni kouken dekiru you ganbarimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih atas waktu Anda hari ini. Dengan selalu menjaga senyum dan semangat, saya akan bekerja keras demi kemajuan restoran Anda. Permisi.",
            keyScoringPoints = listOf(
                "Penampilan super rapi (rambut tidak menutupi wajah, kuku pendek bersih, kemeja/jas rapi).",
                "Volume suara lantang & ceria seperti saat menyapa 'Irasshaimase!' di restoran.",
                "Tunjukkan antusiasme belajar menu & SOP dapur maupun hall."
            ),
            avoidNgPoints = listOf(
                "Suara pelan/bergumam — di restoran Jepang, suara kecil langsung mengurangi nilai.",
                "Menyembunyikan batasan makanan/ibadah hingga baru bilang setelah tiba di Jepang."
            )
        ),

        // ==================== 3. SSW AGRI / NOUGYOU ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_AGRI",
            sectorLabel = "Nougyou (Pertanian ASAT)",
            sectorJp = "農業・特定技能 面接",
            passRateFormulaId = "Pemilik kebun/peternakan Jepang mencari pekerja yang: jujur & tekun, fisik kuat menghadapi panas/dingin & bangun pagi, sabar merawat tanaman/ternak, serta betah tinggal di pedesaan tenang.",
            introJp = "はじめまして。インドネシアの{CITY}から参りました、{NAME}と申します。年齢は{AGE}歳です。農業技能測定試験とJFT-Basicに合格しております。私は早起きが得意で体力に自信があり、自然の中でコツコツ働くことが大好きです。日本の高度な農業技術を学び、農場の皆様と一緒に美味しい作物を育てたいです。よろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}から　まいりました、{NAME}と　もうします。ねんれいは　{AGE}さいです。のうぎょうぎのうそくていしけんと　JFTべーしっくに　ごうかくして　おります。わたしは　はやおきが　とくいで　たいりょくに　じしんが　あり、しぜんの　なかで　こつこつ　はたらくことが　だいすきです。にほんの　こうどな　のうぎょうぎじゅつを　まなび、のうじょうの　みなさまと　いっしょに　おいしい　さくもつを　そだてたいです。よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} kara mairimashita, {NAME} to moushimasu. Nenrei wa {AGE}-sai desu. Nougyou ginou sokutei shiken to JFT-Basic ni goukaku shite orimasu. Watashi wa hayaoki ga tokui de tairyoku ni jishin ga ari, shizen no naka de kotsukotsu hataraku koto ga daisuki desu. Nihon no koudo na nougyou gijutsu wo manabi, noujou no minasama to issho ni oishii sakumotsu wo sodatetai desu. Yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME} dari {CITY}, Indonesia, usia {AGE} tahun. Saya lulus ujian ASAT Pertanian dan JFT-Basic. Saya terbiasa bangun pagi, memiliki fisik kuat, dan senang bekerja tekun di alam. Saya ingin mempelajari teknologi pertanian maju Jepang dan menanam hasil panen berkualitas bersama tim kebun Anda. Mohon bimbingannya.",
            qaList = listOf(
                MensetsuQaItem(
                    id = "ma_1",
                    tag = "環境適応 • Cuaca & Pedesaan",
                    questionJp = "夏は暑く冬は寒く、田舎での生活になりますが大丈夫ですか。",
                    questionReading = "なつは　あつく　ふゆは　さむく、いなかでの　せいかつに　なりますが　だいじょうぶですか。",
                    questionRomaji = "Natsu wa atsuku fuyu wa samuku, inaka de no seikatsu ni narimasu ga daijoubu desu ka.",
                    questionId = "Musim panas terik, musim dingin menggigil, dan lokasinya di pedesaan. Apakah Anda sanggup?",
                    answerJp = "はい、大丈夫です。もともと自然豊かな場所が好きなので、静かな田舎の生活が合っています。水分補給や防寒着で体調管理をしっかり行い、一年中元気に働きます。",
                    answerReading = "はい、だいじょうぶです。もともと　しぜんゆたかな　ばしょが　すきなので、しずかな　いなかの　せいかつが　あっています。すいぶんほきゅうや　ぼうかんぎで　たいちょうかんりを　しっかり　おこない、いちねんじゅう　げんきに　はたらきます。",
                    answerRomaji = "Hai, daijoubu desu. Motomoto shizen yutaka na basho ga suki nanode, shizuka na inaka no seikatsu ga atte imasu. Suibun hokyuu ya boukangi de taichou kanri wo shikkari okonai, ichinenjuu genki ni hatarakimasu.",
                    answerId = "Ya, tidak masalah. Saya memang menyukai lingkungan alami yang asri, jadi kehidupan pedesaan yang tenang sangat cocok untuk saya. Saya akan menjaga kesehatan dengan minum teratur dan pakaian hangat agar tetap bugar sepanjang tahun.",
                    impressionTipId = "Petani Jepang sangat khawatir pekerja baru kesepian di desa lalu pindah kota — yakinkan mereka bahwa Anda menyukai suasana desa!"
                ),
                MensetsuQaItem(
                    id = "ma_2",
                    tag = "体力・安全 • Angkat Beban & K3",
                    questionJp = "重いコンテナを運んだり早朝に収穫したりしますが、体力はありますか。",
                    questionReading = "おもい　こんてなを　はこんだり　そうちょうに　しゅうかくしたり　しますが、たいりょくは　ありますか。",
                    questionRomaji = "Omoi kontena wo hakondari souchou ni shuukaku shitari shimasu ga, tairyoku wa arimasu ka.",
                    questionId = "Ada pekerjaan mengangkat peti berat dan panen subuh, apakah stamina Anda kuat?",
                    answerJp = "はい、健康で腰痛や持病もなく、体力には自信があります。重い荷物を持つときは膝を使って腰を痛めないようにし、農薬や機械の安全ルールも厳守します。",
                    answerReading = "はい、けんこうで　ようつうや　じびょうもなく、たいりょくには　じしんが　あります。おもい　にもつを　もつときは　ひざを　つかって　こしを　いためないようにし、のうやくや　きかいの　あんぜんるーるも　げんしゅします。",
                    answerRomaji = "Hai, kenkou de youtsuu ya jibyou mo naku, tairyoku ni wa jishin ga arimasu. Omoi nimotsu wo motsu toki wa hiza wo tsukatte koshi wo itamenai you ni shi, nouyaku ya kikai no anzen ruuru mo genshu shimasu.",
                    answerId = "Ya, saya sehat tanpa riwayat sakit pinggang atau penyakit bawaan dan percaya diri dengan stamina saya. Saat mengangkat peti berat saya menekuk lutut agar aman, serta mematuhi penuh aturan pestisida dan mesin.",
                    impressionTipId = "Menyebut tidak punya sakit pinggang (腰痛なし) + tahu teknik angkat beban & K3 mesin sangat menenangkan hati pemilik kebun."
                ),
                MensetsuQaItem(
                    id = "ma_3",
                    tag = "将来の夢 • Tujuan Pertanian",
                    questionJp = "日本で農業を経験して、将来どうなりたいですか。",
                    questionReading = "にほんで　のうぎょうを　けいけんして、しょうらい　どうなりたいですか。",
                    questionRomaji = "Nihon de nougyou wo keiken shite, shourai dou naritai desu ka.",
                    questionId = "Setelah menimba pengalaman pertanian di Jepang, apa impian masa depan Anda?",
                    answerJp = "まずは御農場で5年間しっかり働き、品質管理や栽培の技術を極めたいです。将来的には母国でも日本の高品質な農業を活かせる人材になりたいです。",
                    answerReading = "まずは　ごのうじょうで　ごねんかん　しっかり　はたらき、ひんしつかんりや　さいばいの　ぎじゅつを　きわめたいです。しょうらいてきには　ぼこくでも　にほんの　こうひんしつな　のうぎょうを　いかせる　じんざいに　なりたいです。",
                    answerRomaji = "Mazu wa gonoujou de gonenkan shikkari hataraki, hinshitsu kanri ya saibai no gijutsu wo kiwametai desu. Shouraiteki ni wa bokoku demo Nihon no kouhinshitsu na nougyou wo ikaseru jinzai ni naritai desu.",
                    answerId = "Pertama-tama saya ingin bekerja sungguh-sungguh selama 5 tahun di kebun Anda untuk menguasai teknik budidaya dan kontrol mutu. Di masa depan saya ingin menjadi ahli yang menerapkan pertanian berkualitas tinggi ala Jepang.",
                    impressionTipId = "Komitmen eksplisit 「5年間しっかり働き (bekerja tekun 5 tahun)」 sangat menaikkan kepercayaan pemilik lahan."
                )
            ),
            reverseQuestionJp = "農場で主に育てている作物の特徴や、入国前に覚えておくと役立つ作業言葉はありますか。",
            reverseQuestionReading = "のうじょうで　おもに　そだてている　さくもつの　とくちょうや、にゅうこくまえに　おぼえておくと　やくだつ　さぎょうことばは　ありますか。",
            reverseQuestionRomaji = "Noujou de omo ni sodatete iru sakumotsu no tokuchou ya, nyuukoku mae ni oboete oku to yakudatsu sagyou kotoba wa arimasu ka.",
            reverseQuestionId = "Bolehkah saya tahu ciri tanaman utama di kebun ini dan istilah kerja apa yang paling berguna dihafal sebelum berangkat?",
            closingJp = "本日は貴重なお時間をありがとうございました。素直な気持ちで早く仕事を覚え、農場のお役に立てるよう頑張ります。失礼いたします。",
            closingReading = "ほんじつは　きちょうな　おじかんを　ありがとう　ございました。すなおな　きもちで　はやく　しごとを　おぼえ、のうじょうの　おやくに　たてるよう　がんばります。しつれい　いたします。",
            closingRomaji = "Honjitsu wa kichou na ojikan wo arigatou gozaimashita. Sunao na kimochi de hayaku shigoto wo oboe, noujou no oyaku ni tateru you ganbarimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih banyak atas waktu berharga hari ini. Dengan hati yang rendah hati dan tekun, saya akan cepat mempelajari pekerjaan dan berkontribusi untuk kebun Anda. Permisi.",
            keyScoringPoints = listOf(
                "Tunjukkan karakter 「素直 (sunao = penurut, jujur, mau belajar)」 dan rajin bangun pagi.",
                "Jika punya SIM (SIM A/C) atau pengalaman berkebun keluarga, sebutkan sebagai nilai plus!",
                "Ekspresikan kesiapan hidup tenang di pedesaan bersama rekan asrama."
            ),
            avoidNgPoints = listOf(
                "Mengeluh soal kotoran tanah, serangga, atau cuaca dingin/panas saat wawancara.",
                "Terlihat kurang sehat atau postur membungkuk lesu di depan kamera."
            )
        ),

        // ==================== 4. SSW TECH / SEIZOU ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_TECH",
            sectorLabel = "Seizou (Manufaktur Pabrik)",
            sectorJp = "製造業・特定技能 面接",
            passRateFormulaId = "Perusahaan manufaktur Jepang menilai ketat: disiplin waktu, kepatuhan penuh pada SOP/K3/5S, kejujuran Ho-Ren-So (berani langsung lapor jika ada produk NG), serta ketelitian kerja berulang.",
            introJp = "はじめまして。インドネシアの{CITY}から参りました、{NAME}と申します。{AGE}歳です。製造分野の特定技能試験とJFT-Basicに合格しました。私の強みは、細かい作業を集中して正確に行えることと、約束やルールを必ず守ることです。安全第一と5S・報連相を徹底し、高品質なものづくりに貢献したいです。本日はよろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}から　まいりました、{NAME}と　もうします。{AGE}さいです。せいぞうぶんやの　とくていぎのうしけんと　JFTべーしっくに　ごうかくしました。わたしの　つよみは、こまかい　さぎょうを　しゅうちゅうして　せいかくに　おこなえることと、やくそくや　るーるを　かならず　まもることです。あんぜんだいいちと　5S・ほうれんそうを　てっていし、こうひんしつな　ものづくりに　こうけんしたいです。ほんじつは　よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} kara mairimashita, {NAME} to moushimasu. {AGE}-sai desu. Seizou bunya no tokutei ginou shiken to JFT-Basic ni goukaku shimashita. Watashi no tsuyomi wa, komakai sagyou wo shuuchuu shite seikaku ni okonaeru koto to, yakusoku ya ruuru wo kanarazu mamoru koto desu. Anzen daiichi to 5S・hourensou wo tettei shi, kouhinshitsu na monodzukuri ni kouken shitai desu. Honjitsu wa yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME} dari {CITY}, Indonesia, usia {AGE} tahun. Saya lulus ujian SSW Manufaktur dan JFT-Basic. Kelebihan saya adalah mampu fokus tinggi pada pekerjaan detail secara akurat dan selalu mematuhi aturan. Dengan mengutamakan Keselamatan Pertama, 5S, dan Ho-Ren-So, saya ingin berkontribusi menghasilkan produk bermutu tinggi. Mohon bimbingannya hari ini.",
            qaList = listOf(
                MensetsuQaItem(
                    id = "mt_1",
                    tag = "品質・ミス対応 • Saat Produk NG",
                    questionJp = "作業中に不良品を出したり、機械の異常に気づいたらどうしますか。",
                    questionReading = "さぎょうちゅうに　ふりょうひんを　だしたり、きかいの　いじょうに　きづいたら　どうしますか。",
                    questionRomaji = "Sagyouchuu ni furyouhin wo dashitari, kikai no ijou ni kidzuitara dou shimasu ka.",
                    questionId = "Jika saat bekerja Anda mendapati produk cacat (NG) atau kejanggalan mesin, apa tindakan Anda?",
                    answerJp = "自分で勝手に判断せず、すぐに機械を止めてリーダーや上司に報告・相談します。不良品は決まった場所へ分け、二度と同じミスを起こさないよう原因を確認します。",
                    answerReading = "じぶんで　かってに　はんだんせず、すぐに　きかいを　とめて　りーだーや　じょうしに　ほうこく・そうだんします。ふりょうひんは　きまった　ばしょへ　わけ、にどと　おなじ　みすを　おこさないよう　げんいんを　かくにんします。",
                    answerRomaji = "Jibun de katte ni handan sezu, sugu ni kikai wo tomete riidaa ya joushi ni houkoku・soudan shimasu. Furyouhin wa kimatta basho e wake, nidoto onaji misu wo okosanai you gen'in wo kakunin shimasu.",
                    answerId = "Saya tidak memutuskan sendiri; saya segera menghentikan mesin dan melapor serta berkonsultasi kepada leader/atasan. Produk NG saya pisahkan di tempat yang ditentukan dan saya pelajari penyebabnya agar tidak terulang.",
                    impressionTipId = "Frasa emas pabrik Jepang: 「自分で勝手に判断せず (tidak bertindak sembarangan sendiri)」 + 「すぐ報告 (segera melapor)」 = AUTO NILAI TINGGI!"
                ),
                MensetsuQaItem(
                    id = "mt_2",
                    tag = "単純作業・集中力 • Kerja Berulang",
                    questionJp = "工場では毎日同じ作業の繰り返しが多いですが、飽きずに続けられますか。",
                    questionReading = "こうじょうでは　まいにち　おなじ　さぎょうの　くりかえしが　おおいですが、あきずに　つづけられますか。",
                    questionRomaji = "Koujou de wa mainichi onaji sagyou no kurikaeshi ga ooi desu ga, akizu ni tsudzukeraremasu ka.",
                    questionId = "Di pabrik banyak pekerjaan sama yang berulang setiap hari, apakah Anda bisa bertahan tanpa bosan?",
                    answerJp = "はい、コツコツ続けることが得意です。同じ作業でも「もっと安全に、もっと正確に」と改善を意識し、毎回指差し呼称をしながら集中して取り組みます。",
                    answerReading = "はい、こつこつ　つづけることが　とくいです。おなじ　さぎょうでも　「もっと　あんぜんに、もっと　せいかくに」と　かいぜんを　いしきし、まいかい　ゆびさしこしょうを　しながら　しゅうちゅうして　とりくみます。",
                    answerRomaji = "Hai, kotsukotsu tsudzukeru koto ga tokui desu. Onaji sagyou demo 'motto anzen ni, motto seikaku ni' to kaizen wo ishiki shi, maikai yubisashi koshou wo shinagara shuuchuu shite torikumimasu.",
                    answerId = "Ya, saya terbiasa tekun bekerja konsisten. Meski pekerjaannya berulang, saya selalu berpikir Kaizen ('lebih aman, lebih akurat') dan menjaga fokus dengan tunjuk-sebut (Yubisashi Koshou).",
                    impressionTipId = "Menyebut 「改善 (Kaizen)」 dan 「指差し呼称 (tunjuk & sebut)」 menunjukkan Anda paham budaya pabrik Jepang sejati."
                ),
                MensetsuQaItem(
                    id = "mt_3",
                    tag = "5S・安全 • Pemahaman 5S",
                    questionJp = "工場で大切な「5S」について知っていますか。",
                    questionReading = "こうじょうで　たいせつな　「5S」について　しっていますか。",
                    questionRomaji = "Koujou de taisetsu na '5S' ni tsuite shitte imasu ka.",
                    questionId = "Apakah Anda tahu tentang prinsip 5S yang penting di pabrik?",
                    answerJp = "はい、整理・整頓・清掃・清潔・躾のことです。身の回りをきれいに保つことで、事故や不良品を防ぎ、仕事の効率を高める大切な習慣だと理解しています。",
                    answerReading = "はい、せいり・せいとん・せいそう・せいけつ・しつけの　ことです。みのまわりを　きれいに　たもつことで、じこや　ふりょうひんを　ふせぎ、しごとの　こうりつを　たかめる　たいせつな　しゅうかんだと　りかいしています。",
                    answerRomaji = "Hai, seiri, seiton, seisou, seiketsu, shitsuke no koto desu. Mi no mawari wo kirei ni tamotsu koto de, jiko ya furyouhin wo fusegi, shigoto no kouritsu wo takameru taisetsu na shuukan da to rikai shite imasu.",
                    answerId = "Ya, yaitu Seiri, Seiton, Seisou, Seiketsu, dan Shitsuke. Saya memahami itu adalah kebiasaan penting untuk mencegah kecelakaan dan cacat produk serta meningkatkan efisiensi kerja.",
                    impressionTipId = "Hafalkan kelima kata 5S lancar di luar kepala — hampir 80% wawancara pabrik menanyakannya!"
                )
            ),
            reverseQuestionJp = "配属されるラインでよく使う測定器具や専門用語があれば、入社前に勉強したいので教えていただけますか。",
            reverseQuestionReading = "はいぞくされる　らいんで　よくつかう　そくていきぐや　せんもんようごが　あれば、にゅうしゃまえに　べんきょうしたいので　おしえて　いただけますか。",
            reverseQuestionRomaji = "Haizoku sareru rain de yoku tsukau sokutei kigu ya senmon yougo ga areba, nyuusha mae ni benkyou shitai node oshiete itadakemasu ka.",
            reverseQuestionId = "Jika ada alat ukur atau istilah teknis yang sering dipakai di lini penempatan nanti, bolehkah saya tahu agar bisa mempelajarinya sebelum masuk kerja?",
            closingJp = "本日は貴重なお時間をいただきありがとうございました。安全と品質を第一に、一日も早く戦力になれるよう精一杯頑張ります。失礼いたします。",
            closingReading = "ほんじつは　きちょうな　おじかんを　いただき　ありがとう　ございました。あんぜんと　ひんしつを　だいいちに、いちにちも　はやく　せんりょくに　なれるよう　せいいっぱい　がんばります。しつれい　いたします。",
            closingRomaji = "Honjitsu wa kichou na ojikan wo itadaki arigatou gozaimashita. Anzen to hinshitsu wo daiichi ni, ichinichi mo hayaku senryoku ni nareru you seiippai ganbarimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih banyak atas waktu berharga hari ini. Dengan mengutamakan keselamatan dan kualitas, saya akan berusaha maksimal agar secepatnya menjadi anggota tim yang andal. Permisi.",
            keyScoringPoints = listOf(
                "Duduk tegap, tatap lensa kamera dengan tegas, dan jawab terstruktur (Kesimpulan dulu lalu alasan).",
                "Tunjukkan disiplin: hadir minimal 10 menit sebelum jadwal Zoom/wawancara dimulai.",
                "Tekankan siap lembur (残業) atau shift malam (夜勤) bila pabrik menerapkan sistem shift."
            ),
            avoidNgPoints = listOf(
                "Menjawab 'saya perbaiki sendiri diam-diam' bila mesin bermasalah (sangat berbahaya bagi K3 Jepang!).",
                "Tidak tahu arti 5S atau Ho-Ren-So."
            )
        ),

        // ==================== 5. SSW HOTEL / SHUKUHAKU ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_HOTEL",
            sectorLabel = "Shukuhaku (Perhotelan)",
            sectorJp = "宿泊業・特定技能 面接",
            passRateFormulaId = "Hotel & Ryokan Jepang menilai sangat tinggi: kerapian penampilan (身だしなみ), kehalusan Keigo, ekspresi senyum elegan, kemampuan multi-tasking (front + restoran + housekeeping), serta jiwa Omotenashi.",
            introJp = "はじめまして。インドネシアの{CITY}から参りました、{NAME}と申します。年齢は{AGE}歳です。宿泊業の特定技能試験とJFT-Basicに合格しております。私は人と接することが大好きで、相手の立場に立って丁寧に行動することを心がけています。日本ならではのおもてなしを学び、世界中のお客様に最高の思い出を作っていただけるよう貢献したいです。本日はよろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}から　まいりました、{NAME}と　もうします。ねんれいは　{AGE}さいです。しゅくはくぎょうの　とくていぎのうしけんと　JFTべーしっくに　ごうかくして　おります。わたしは　ひとと　せっすることが　だいすきで、あいての　たちばに　たって　ていねいに　こうどうすることを　こころがけています。にほんならではの　おもてなしを　まなび、せかいじゅうの　おきゃくさまに　さいこうの　おもいでを　つくって　いただけるよう　こうけんしたいです。ほんじつは　よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} kara mairimashita, {NAME} to moushimasu. Nenrei wa {AGE}-sai desu. Shukuhakugyou no tokutei ginou shiken to JFT-Basic ni goukaku shite orimasu. Watashi wa hito to sessuru koto ga daisuki de, aite no tachiba ni tatte teinei ni koudou suru koto wo kokorogakete imasu. Nihon naradewa no omotenashi wo manabi, sekaijuu no okyakusama ni saikou no omoide wo tsukutte itadakeru you kouken shitai desu. Honjitsu wa yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME} dari {CITY}, Indonesia, usia {AGE} tahun. Saya lulus ujian SSW Perhotelan dan JFT-Basic. Saya sangat menyukai berinteraksi dengan orang lain dan selalu berusaha bertindak sopan dari sudut pandang tamu. Saya ingin mempelajari seni Omotenashi khas Jepang dan membantu menciptakan kenangan terbaik bagi tamu dari seluruh dunia. Mohon bimbingannya hari ini.",
            qaList = listOf(
                MensetsuQaItem(
                    id = "mh_1",
                    tag = "マルチ業務 • Front & Housekeeping",
                    questionJp = "フロントだけでなく、客室清掃やレストラン配膳も担当しますが大丈夫ですか。",
                    questionReading = "ふろんとだけでなく、きゃくしつせいそうや　れすとらんはいぜんも　たんとうしますが　だいじょうぶですか。",
                    questionRomaji = "Furonto dake de naku, kyakushitsu seisou ya resutoran haizen mo tantou shimasu ga daijoubu desu ka.",
                    questionId = "Selain front desk, Anda juga akan bertugas membersihkan kamar dan menyajikan makanan restoran. Apakah bersedia?",
                    answerJp = "はい、ぜひ幅広く経験したいです。客室清掃もお客様が快適に休むための大切なおもてなしだと思いますので、どの部署でも細部まで心を込めて取り組みます。",
                    answerReading = "はい、ぜひ　はばひろく　けいけんしたいです。きゃくしつせいそうも　おきゃくさまが　かいてきに　やすむための　たいせつな　おもてなしだと　おもいますので、どのぶしょでも　さいぶまで　こころをこめて　とりくみます。",
                    answerRomaji = "Hai, zehi habahiroku keiken shitai desu. Kyakushitsu seisou mo okyakusama ga kaiteki ni yasumu tame no taisetsu na omotenashi da to omoimasu node, dono busho demo saibu made kokoro wo komete torikumimasu.",
                    answerId = "Ya, saya justru ingin menimba pengalaman luas di semua bagian. Membersihkan kamar juga merupakan bagian penting dari Omotenashi agar tamu beristirahat nyaman, jadi di divisi mana pun saya akan bekerja penuh perhatian sampai ke detail terkecil.",
                    impressionTipId = "Di hotel Jepang (terutama onsen ryokan), semua staf SSW hampir pasti membantu multi-tasking! Jawaban positif ini langsung menaikkan peluang lulus."
                ),
                MensetsuQaItem(
                    id = "mh_2",
                    tag = "クレーム対応 • Penanganan Komplain",
                    questionJp = "お客様からお部屋の不備や苦情を言われたら、どう対応しますか。",
                    questionReading = "おきゃくさまから　おへやの　ふびや　くじょうを　いわれたら、どう　たいおうしますか。",
                    questionRomaji = "Okyakusama kara oheya no fubi ya kujou wo iwaretara, dou taiou shimasu ka.",
                    questionId = "Jika tamu menyampaikan komplain mengenai kekurangan kamar, bagaimana Anda menanggapinya?",
                    answerJp = "まず「大変申し訳ございません」と誠実にお詫びし、お客様のお話を最後まで丁寧に伺います。その上で速やかに上司へ報告し、最善の解決策をご案内いたします。",
                    answerReading = "まず　「たいへん　もうしわけ　ございません」と　せいじつに　おわびし、おきゃくさまの　おはなしを　さいごまで　ていねいに　うかがいます。そのうえで　すみやかに　じょうしへ　ほうこくし、さいぜんの　かいけつさくを　ごあんない　いたします。",
                    answerRomaji = "Mazu 'Taihen moushiwake gozaimasen' to seijitsu ni owabi shi, okyakusama no ohanashi wo saigo made teinei ni ukagaimasu. Sono ue de sumiyaka ni joushi e houkoku shi, saizen no kaiketsusaku wo goannai itashimasu.",
                    answerId = "Pertama saya meminta maaf dengan tulus ('Taihen moushiwake gozaimasen') dan mendengarkan keluhan tamu hingga selesai dengan sopan. Setelah itu saya segera melapor ke atasan dan memberikan solusi terbaik kepada tamu.",
                    impressionTipId = "Memakai kata kerja merendah 「伺います (ukagaimasu)」 dan 「ご案内いたします」 langsung membuktikan kualitas Keigo perhotelan Anda!"
                ),
                MensetsuQaItem(
                    id = "mh_3",
                    tag = "語学・強み • Keunggulan Bahasa",
                    questionJp = "あなたの強みをホテルでどのように活かせますか。",
                    questionReading = "あなたの　つよみを　ほてるで　どのように　いかせますか。",
                    questionRomaji = "Anata no tsuyomi wo hoteru de dono you ni ikasemasu ka.",
                    questionId = "Bagaimana Anda dapat memanfaatkan kelebihan Anda di hotel kami?",
                    answerJp = "私の強みは笑顔の接客と語学への意欲です。日本語の敬語をさらに磨きながら、インドネシア語や英語も活かして海外のお客様にも安心していただける対応を目指します。",
                    answerReading = "わたしの　つよみは　えがおの　せっきゃくと　ごがくへの　いよくです。にほんごの　けいごを　さらに　みがきながら、いんどねしあごや　えいごも　いかして　かいがいの　おきゃくさまにも　あんしんして　いただける　たいおうを　めざします。",
                    answerRomaji = "Watashi no tsuyomi wa egao no sekkyaku to gogaku e no iyoku desu. Nihongo no keigo wo sara ni migakinagara, Indoneshiago ya Eigo mo ikashite kaigai no okyakusama ni mo anshin shite itadakeru taiou wo mezashimasu.",
                    answerId = "Kelebihan saya adalah pelayanan ramah penuh senyum dan semangat bahasa. Sambil terus mengasah Keigo bahasa Jepang, saya juga siap memanfaatkan bahasa Indonesia/Inggris agar wisatawan mancanegara merasa nyaman.",
                    impressionTipId = "Wisatawan inbound (termasuk dari Asia Tenggara) sedang melonjak di Jepang — kemampuan multibahasa adalah kartu truf besar di SSW Perhotelan!"
                )
            ),
            reverseQuestionJp = "御ホテルにいらっしゃる海外のお客様の特徴や、入社までに特に磨いておくべき敬語・スキルはございますか。",
            reverseQuestionReading = "ごほてるに　いらっしゃる　かいがいの　おきゃくさまの　とくちょうや、にゅうしゃまでに　とくに　みがいておくべき　けいご・すきるは　ございますか。",
            reverseQuestionRomaji = "Gohoteru ni irassharu kaigai no okyakusama no tokuchou ya, nyuusha made ni toku ni migaite okubeki keigo・sukiru wa gozaimasu ka.",
            reverseQuestionId = "Apakah ada karakteristik tamu mancanegara yang sering berkunjung ke hotel Anda, serta Keigo atau keterampilan khusus yang sebaiknya saya latih sebelum bergabung?",
            closingJp = "本日は貴重なお時間を頂戴し、誠にありがとうございました。御ホテルの顔としてふさわしいおもてなしができるよう精進いたします。失礼いたします。",
            closingReading = "ほんじつは　きちょうな　おじかんを　ちょうだいし、まことに　ありがとう　ございました。ごほてるの　かおとして　ふさわしい　おもてなしが　できるよう　しょうじん　いたします。しつれい　いたします。",
            closingRomaji = "Honjitsu wa kichou na ojikan wo choudai shi, makoto ni arigatou gozaimashita. Gohoteru no kao to shite fusawashii omotenashi ga dekiru you shoujin itashimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih sebesar-besarnya atas waktu berharga hari ini. Saya akan terus menempa diri agar mampu memberikan pelayanan Omotenashi yang pantas menjadi wajah hotel Anda. Permisi.",
            keyScoringPoints = listOf(
                "Tampil ekstra elegan: jas gelap rapi, rambut terikat/tersisir rapi, latar belakang bersih & pencahayaan terang.",
                "Latih Ojigi (membungkuk sopan) saat salam pembuka dan penutup dengan sudut mantap.",
                "Gunakan bahasa hormat (敬語): 〜と申します, ございます, いたします, 伺います."
            ),
            avoidNgPoints = listOf(
                "Memakai bahasa kasual ('~dayo', 'un', 'wakatta') kepada pewawancara hotel.",
                "Menolak tugas housekeeping atau shift pagi/malam saat ditanya."
            )
        )
    )
}
