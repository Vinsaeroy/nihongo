package com.example.data.curriculum

data class MensetsuPresetOption(
    val id: String,
    val labelId: String,
    val jp: String,
    val reading: String,
    val romaji: String,
    val meaningId: String
)

data class MensetsuProfileInput(
    val fullName: String = "",
    val nickname: String = "",
    val age: String = "23",
    val city: String = "",
    val hobbyJp: String = "料理を作ること",
    val hobbyReading: String = "りょうりを　つくること",
    val hobbyRomaji: String = "ryouri wo tsukuru koto",
    val hobbyId: String = "memasak",
    val familyJp: String = "家族は両親と兄弟の5人家族で、日本へ行くことを応援してくれています",
    val familyReading: String = "かぞくは　りょうしんと　きょうだいの　ごにんかぞくで、にほんへ　いくことを　おうえんして　くれています",
    val familyRomaji: String = "kazoku wa ryoushin to kyoudai no gonin kazoku de, Nihon e iku koto wo ouen shite kurete imasu",
    val familyId: String = "Keluarga saya terdiri dari 5 orang bersama orang tua dan saudara, dan mereka semua mendukung saya bekerja ke Jepang",
    val backgroundJp: String = "教わったことは必ずメモを取り、同じミスを繰り返さないよう心がけています",
    val backgroundReading: String = "おそわったことは　かならず　めもをとり、おなじ　みすを　くりかえさないよう　こころがけています",
    val backgroundRomaji: String = "osowatta koto wa kanarazu memo wo tori, onaji misu wo kurikaesanai you kokorogakete imasu",
    val backgroundId: String = "Saya selalu mencatat setiap hal yang diajarkan dan menjaga agar tidak mengulangi kesalahan yang sama"
)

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
    val extraReverseQuestionJp: String,
    val extraReverseQuestionReading: String,
    val extraReverseQuestionRomaji: String,
    val extraReverseQuestionId: String,
    val closingJp: String,
    val closingReading: String,
    val closingRomaji: String,
    val closingId: String,
    val keyScoringPoints: List<String>,
    val avoidNgPoints: List<String>
)

/**
 * Bank Template Mensetsu SSW Lengkap untuk 6 Bidang Terpopuler:
 * 1. Kaigo (Perawat Lansia)
 * 2. Pengolahan Makanan & Minuman (飲食料品製造業)
 * 3. Gaishoku (Restoran & F&B)
 * 4. Nougyou (Pertanian ASAT)
 * 5. Seizou (Manufaktur Pabrik)
 * 6. Shukuhaku (Perhotelan)
 */
object SswMensetsuBank {

    val hobbyPresets: List<MensetsuPresetOption> = listOf(
        MensetsuPresetOption(
            id = "h_cook",
            labelId = "Memasak",
            jp = "料理を作ること",
            reading = "りょうりを　つくること",
            romaji = "ryouri wo tsukuru koto",
            meaningId = "memasak"
        ),
        MensetsuPresetOption(
            id = "h_jog",
            labelId = "Jogging / Olahraga",
            jp = "ジョギングと運動をすること",
            reading = "じょぎんぐと　うんどうを　すること",
            romaji = "jogingu to undou wo suru koto",
            meaningId = "jogging dan berolahraga"
        ),
        MensetsuPresetOption(
            id = "h_football",
            labelId = "Sepak Bola / Futsal",
            jp = "サッカーをすること",
            reading = "さっかーを　すること",
            romaji = "sakkaa wo suru koto",
            meaningId = "bermain sepak bola"
        ),
        MensetsuPresetOption(
            id = "h_music",
            labelId = "Dengar Musik",
            jp = "音楽を聴くこと",
            reading = "おんがくを　きくこと",
            romaji = "ongaku wo kiku koto",
            meaningId = "mendengarkan musik"
        ),
        MensetsuPresetOption(
            id = "h_anime",
            labelId = "Anime / Bahasa JP",
            jp = "日本のアニメを観て日本語を学ぶこと",
            reading = "にほんの　あにめを　みて　にほんごを　まなぶこと",
            romaji = "Nihon no anime wo mite Nihongo wo manabu koto",
            meaningId = "menonton anime sambil belajar bahasa Jepang"
        ),
        MensetsuPresetOption(
            id = "h_read",
            labelId = "Membaca Buku",
            jp = "読書をすること",
            reading = "どくしょを　すること",
            romaji = "dokusho wo suru koto",
            meaningId = "membaca buku"
        ),
        MensetsuPresetOption(
            id = "h_badminton",
            labelId = "Bulu Tangkis",
            jp = "バドミントンをすること",
            reading = "ばどみんとんを　すること",
            romaji = "badominton wo suru koto",
            meaningId = "bermain bulu tangkis"
        ),
        MensetsuPresetOption(
            id = "h_photo",
            labelId = "Fotografi / Jalan-jalan",
            jp = "写真を撮ることと散歩",
            reading = "しゃしんを　とることと　さんぽ",
            romaji = "shashin wo toru koto to sanpo",
            meaningId = "fotografi dan jalan santai"
        )
    )

    val familyPresets: List<MensetsuPresetOption> = listOf(
        MensetsuPresetOption(
            id = "f_5",
            labelId = "5 Orang + Restu",
            jp = "家族は両親と兄弟の5人家族で、日本へ行くことを応援してくれています",
            reading = "かぞくは　りょうしんと　きょうだいの　ごにんかぞくで、にほんへ　いくことを　おうえんして　くれています",
            romaji = "kazoku wa ryoushin to kyoudai no gonin kazoku de, Nihon e iku koto wo ouen shite kurete imasu",
            meaningId = "Keluarga saya 5 orang bersama orang tua & saudara, dan semuanya mendukung saya ke Jepang"
        ),
        MensetsuPresetOption(
            id = "f_4",
            labelId = "4 Orang + Restu",
            jp = "家族は両親と弟の4人家族で、私の挑戦を心から応援しています",
            reading = "かぞくは　りょうしんと　おとうとの　よにんかぞくで、わたしの　ちょうせんを　こころから　おうえんしています",
            romaji = "kazoku wa ryoushin to otouto no yonin kazoku de, watashi no chousen wo kokoro kara ouen shite imasu",
            meaningId = "Keluarga saya 4 orang dan mendukung penuh tantangan saya bekerja di Jepang"
        ),
        MensetsuPresetOption(
            id = "f_3",
            labelId = "3 Orang (Anak Tunggal)",
            jp = "家族は両親と私の3人家族で、日本での就職に賛成してくれています",
            reading = "かぞくは　りょうしんと　わたしの　さんにんかぞくで、にほんでの　しゅうしょくに　さんせいして　くれています",
            romaji = "kazoku wa ryoushin to watashi no sannin kazoku de, Nihon de no shuushoku ni sansei shite kurete imasu",
            meaningId = "Keluarga saya 3 orang bersama kedua orang tua dan menyetujui saya bekerja di Jepang"
        ),
        MensetsuPresetOption(
            id = "f_eldest",
            labelId = "Anak Pertama",
            jp = "私は長男（長女）で、家族を支えるために日本で一生懸命働きたいです",
            reading = "わたしは　ちょうなん（ちょうじょ）で、かぞくを　ささえるために　にほんで　いっしょうけんめい　はたらきたいです",
            romaji = "watashi wa chounan (choujo) de, kazoku wo sasaeru tame ni Nihon de isshoukenmei hatarakitai desu",
            meaningId = "Saya anak pertama dan ingin bekerja sungguh-sungguh di Jepang untuk membantu keluarga"
        )
    )

    val backgroundPresets: List<MensetsuPresetOption> = listOf(
        MensetsuPresetOption(
            id = "b_memo",
            labelId = "Suka Mencatat & Cepat Paham",
            jp = "教わったことは必ずメモを取り、同じミスを繰り返さないよう心がけています",
            reading = "おそわったことは　かならず　めもをとり、おなじ　みすを　くりかえさないよう　こころがけています",
            romaji = "osowatta koto wa kanarazu memo wo tori, onaji misu wo kurikaesanai you kokorogakete imasu",
            meaningId = "Saya selalu mencatat setiap hal yang diajarkan agar cepat paham dan tidak mengulangi kesalahan"
        ),
        MensetsuPresetOption(
            id = "b_punctual",
            labelId = "Datang 10 Menit Lebih Awal",
            jp = "普段から10分前行動を大切にし、任された仕事は最後まで丁寧にやり抜きます",
            reading = "ふだんから　じゅっぷんまえ　こうどうを　たいせつにし、まかされた　しごとは　さいごまで　ていねいに　やりぬきます",
            romaji = "fudan kara juppun-mae koudou wo taisetsu ni shi, makasareta shigoto wa saigo made teinei ni yarinukimasu",
            meaningId = "Saya terbiasa hadir 10 menit lebih awal dan menyelesaikan setiap tugas dengan teliti sampai tuntas"
        ),
        MensetsuPresetOption(
            id = "b_caring",
            labelId = "Peka & Cepat Tanggap",
            jp = "家族を手伝ってきた習慣から、周りの小さな変化に気づいてすぐ動くのが得意です",
            reading = "かぞくを　てつだってきた　しゅうかんから、まわりの　ちいさな　へんかに　きづいて　すぐうごくのが　とくいです",
            romaji = "kazoku wo tetsudatte kita shuukan kara, mawari no chiisana henka ni kidzuite sugu ugoku no ga tokui desu",
            meaningId = "Karena terbiasa membantu keluarga, saya peka melihat hal kecil di sekitar dan cepat tanggap bertindak"
        ),
        MensetsuPresetOption(
            id = "b_warm",
            labelId = "Ramah & Bikin Nyaman",
            jp = "誰とでも笑顔で会話でき、職場の雰囲気を明るく前向きにすることが得意です",
            reading = "だれとでも　えがおで　かいわでき、しょくばの　ふんいきを　あかるく　まえむきに　することが　とくいです",
            romaji = "dare to demo egao de kaiwa deki, shokuba no fun'iki wo akaruku maemuki ni suru koto ga tokui desu",
            meaningId = "Saya mudah akrab dengan senyum dan senang membawa suasana kerja yang hangat serta positif"
        ),
        MensetsuPresetOption(
            id = "b_stamina",
            labelId = "Stamina Kuat & Tenang",
            jp = "体力と健康管理に自信があり、忙しい時ほど落ち着いて正確に動くことができます",
            reading = "たいりょくと　けんこうかんりに　じしんが　あり、いそがしいときほど　おちついて　せいかくに　うごくことが　できます",
            romaji = "tairyoku to kenkou kanri ni jishin ga ari, isogashii toki hodo ochitsuite seikaku ni ugoku koto ga dekimasu",
            meaningId = "Saya percaya diri pada stamina dan kesehatan, serta justru makin tenang dan akurat saat jam sibuk"
        ),
        MensetsuPresetOption(
            id = "b_team",
            labelId = "Kompak Tim & Jujur Lapor",
            jp = "チームワークを何より大切にし、小さな疑問も早めに相談する姿勢を身につけています",
            reading = "ちーむわーくを　なにより　たいせつにし、ちいさな　ぎもんも　はやめに　そうだんする　しせいを　みにつけています",
            romaji = "chiimuwaaku wo nani yori taisetsu ni shi, chiisana gimon mo hayame ni soudan suru shisei wo mi ni tsukete imasu",
            meaningId = "Saya sangat mengutamakan kerja tim dan terbiasa segera berkonsultasi meski untuk keraguan kecil"
        )
    )

    fun formatPersonal(text: String, input: MensetsuProfileInput): String {
        val safeName = input.fullName.trim().ifEmpty { "リファ・プラタマ" }
        val safeNick = input.nickname.trim().ifEmpty {
            safeName.substringBefore(" ").substringBefore("・").ifEmpty { "リファ" }
        }
        val safeAge = input.age.trim().ifEmpty { "23" }
        val safeCity = input.city.trim().ifEmpty { "ジャワ" }
        return text
            .replace("{NAME}", safeName)
            .replace("{NICKNAME}", safeNick)
            .replace("{AGE}", safeAge)
            .replace("{CITY}", safeCity)
            .replace("{HOBBY_JP}", input.hobbyJp.ifBlank { "料理を作ること" })
            .replace("{HOBBY_READ}", input.hobbyReading.ifBlank { input.hobbyJp })
            .replace("{HOBBY_ROM}", input.hobbyRomaji.ifBlank { input.hobbyId })
            .replace("{HOBBY_ID}", input.hobbyId.ifBlank { "memasak" })
            .replace("{FAMILY_JP}", input.familyJp)
            .replace("{FAMILY_READ}", input.familyReading)
            .replace("{FAMILY_ROM}", input.familyRomaji)
            .replace("{FAMILY_ID}", input.familyId)
            .replace("{BG_JP}", input.backgroundJp)
            .replace("{BG_READ}", input.backgroundReading)
            .replace("{BG_ROM}", input.backgroundRomaji)
            .replace("{BG_ID}", input.backgroundId)
    }

    internal fun sharedHobbyQa(prefix: String): MensetsuQaItem = MensetsuQaItem(
        id = "${prefix}_hobby",
        tag = "趣味・休日 • Hobi & Hari Libur",
        questionJp = "趣味は何ですか。休みの日はどのように過ごしていますか。",
        questionReading = "しゅみは　なんですか。やすみのひは　どのように　すごして　いますか。",
        questionRomaji = "Shumi wa nan desu ka. Yasumi no hi wa dono you ni sugoshite imasu ka.",
        questionId = "Apa hobi Anda? Bagaimana cara Anda menghabiskan hari libur dan menghilangkan stres?",
        answerJp = "私の趣味は{HOBBY_JP}です。休みの日は{HOBBY_JP}をしてリフレッシュしたり、日本語の勉強や部屋の掃除をしたりしています。ストレスをためずに、次の仕事に元気に向き合えるよう心がけています。",
        answerReading = "わたしの　しゅみは　{HOBBY_READ}です。やすみのひは　{HOBBY_READ}をして　りふれっしゅしたり、にほんごの　べんきょうや　へやの　そうじを　したりしています。すとれすを　ためずに、つぎの　しごとに　げんきに　むきあえるよう　こころがけています。",
        answerRomaji = "Watashi no shumi wa {HOBBY_ROM} desu. Yasumi no hi wa {HOBBY_ROM} wo shite rifuresshu shitari, Nihongo no benkyou ya heya no souji wo shitari shite imasu. Sutoresu wo tamezu ni, tsugi no shigoto ni genki ni mukiaeru you kokorogakete imasu.",
        answerId = "Hobi saya adalah {HOBBY_ID}. Di hari libur saya menyegarkan pikiran dengan {HOBBY_ID}, belajar bahasa Jepang, dan membersihkan kamar agar tidak menumpuk stres dan selalu bugar untuk bekerja kembali.",
        impressionTipId = "Pewawancara menanyakan hobi untuk mengecek kesehatan mental & kestabilan hidup Anda di Jepang. Hubungkan hobi Anda dengan 'refreshing + siap kerja bugar'!"
    )

    internal fun sharedFiveYearGoalQa(prefix: String, sectorGoalJp: String, sectorGoalRead: String, sectorGoalRom: String, sectorGoalId: String): MensetsuQaItem = MensetsuQaItem(
        id = "${prefix}_goal",
        tag = "将来・期間 • Target 3–5 Tahun & Keluarga",
        questionJp = "日本で何年間働きたいですか。給料は何に使いたいですか。",
        questionReading = "にほんで　なんねんかん　はたらきたいですか。きゅうりょうは　なにに　つかいたいですか。",
        questionRomaji = "Nihon de nannenkan hatarakitai desu ka. Kyuuryou wa nani ni tsukaitai desu ka.",
        questionId = "Berapa tahun Anda ingin bekerja di Jepang, dan gaji nanti ingin digunakan untuk apa?",
        answerJp = "まずは御社で5年間しっかり働き、$sectorGoalJp 給料は生活費を除いて大切に貯金し、両親への仕送りと将来の目標のために使いたいです。",
        answerReading = "まずは　おんしゃで　ごねんかん　しっかり　はたらき、$sectorGoalRead きゅうりょうは　せいかつひを　のぞいて　たいせつに　ちょきんし、りょうしんへの　しおくりと　しょうらいの　もくひょうのために　つかいたいです。",
        answerRomaji = "Mazu wa onsha de gonenkan shikkari hataraki, $sectorGoalRom Kyuuryou wa seikatsuhi wo nozoite taisetsu ni chokin shi, ryoushin e no shiokuri to shourai no mokuhyou no tame ni tsukaitai desu.",
        answerId = "Pertama saya ingin bekerja tekun selama 5 tahun di perusahaan Anda untuk $sectorGoalId Gaji setelah biaya hidup akan saya tabung dengan bijak, dikirim ke orang tua, dan untuk masa depan saya.",
        impressionTipId = "Menyebut target tegas '5 tahun bekerja tekun' + 'menabung & membantu orang tua (両親への仕送り)' memberi kesan jujur, stabil, dan tidak akan kabur/pindah kerja!"
    )

    val templates: List<SswMensetsuTemplate> by lazy {
        coreThreeTemplates + SswMensetsuExtraSectors.extraThreeTemplates
    }

    private val coreThreeTemplates: List<SswMensetsuTemplate> = listOf(
        // ==================== 1. SSW KAIGO ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_KAIGO",
            sectorLabel = "Kaigo (Perawat Lansia)",
            sectorJp = "介護・特定技能 面接",
            passRateFormulaId = "User panti lansia Jepang paling menilai: senyum hangat, kesabaran tinggi, suara jelas & lembut, kesiapan shift malam, serta komitmen merawat lansia 3–5 tahun.",
            introJp = "はじめまして。インドネシアの{CITY}から参りました、{NAME}と申します。「{NICKNAME}」と呼んでください。年齢は{AGE}歳です。{FAMILY_JP}。{BG_JP}。趣味は{HOBBY_JP}です。JFT-Basicと介護の特定技能試験に合格しております。私の強みは、いつも笑顔で丁寧に人と接することができる点です。日本の介護現場で、利用者様に安心して笑顔で過ごしていただけるよう一生懸命頑張ります。本日はよろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}から　まいりました、{NAME}と　もうします。「{NICKNAME}」と　よんでください。ねんれいは　{AGE}さいです。{FAMILY_READ}。{BG_READ}。しゅみは　{HOBBY_READ}です。JFTべーしっくと　かいごの　とくていぎのうしけんに　ごうかくして　おります。わたしの　つよみは、いつも　えがおで　ていねいに　ひとと　せっすることが　できる　てんです。にほんの　かいごげんばで、りようしゃさまに　あんしんして　えがおで　すごして　いただけるよう　いっしょうけんめい　がんばります。ほんじつは　よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} kara mairimashita, {NAME} to moushimasu. '{NICKNAME}' to yonde kudasai. Nenrei wa {AGE}-sai desu. {FAMILY_ROM}. {BG_ROM}. Shumi wa {HOBBY_ROM} desu. JFT-Basic to kaigo no tokutei ginou shiken ni goukaku shite orimasu. Watashi no tsuyomi wa, itsumo egao de teinei ni hito to sessuru koto ga dekiru ten desu. Nihon no kaigo genba de, riyousha-sama ni anshin shite egao de sugoshite itadakeru you isshoukenmei ganbarimasu. Honjitsu wa yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME}, datang dari {CITY}, Indonesia. Tolong panggil saya '{NICKNAME}'. Usia saya {AGE} tahun. {FAMILY_ID}. {BG_ID}. Hobi saya adalah {HOBBY_ID}. Saya telah lulus JFT-Basic dan ujian SSW Kaigo. Kelebihan saya adalah selalu berinteraksi dengan ramah, sabar, dan tersenyum. Di fasilitas keperawatan Jepang, saya akan berusaha sungguh-sungguh agar para lansia merasa aman dan bahagia. Mohon bimbingannya hari ini.",
            qaList = listOf(
                MensetsuQaItem(
                    id = "mk_1",
                    tag = "志望動機 • Motivasi Kaigo",
                    questionJp = "なぜ日本で介護の仕事をしたいですか。",
                    questionReading = "なぜ　にほんで　かいごの　しごとを　したいですか。",
                    questionRomaji = "Naze Nihon de kaigo no shigoto wo shitai desu ka.",
                    questionId = "Mengapa Anda ingin bekerja di bidang Kaigo di Jepang?",
                    answerJp = "私はお年寄りと話すことが大好きで、家族の世話をした経験から介護にやりがいを感じました。日本の高い介護技術と自立支援の考え方を学び、将来は介護福祉士の資格も目指したいです。",
                    answerReading = "わたしは　おとしよりと　はなすことが　だいすきで、かぞくの　せわを　した　けいけんから　かいごに　やりがいを　かんじました。にほんの　たかい　かいごぎじゅつと　じりつしえんの　かんがえかたを　まなび、しょうらいは　かいごふくししの　しかくも　めざしたいです。",
                    answerRomaji = "Watashi wa otoshiyori to hanasu koto ga daisuki de, kazoku no sewa wo shita keiken kara kaigo ni yarigai wo kanjimashita. Nihon no takai kaigo gijutsu to jiritsu shien no kangaekata wo manabi, shourai wa kaigo fukushishi no shikaku mo mezashitai desu.",
                    answerId = "Saya sangat senang berbicara dengan lansia, dan dari pengalaman merawat keluarga saya merasakan makna mendalam dalam pekerjaan Kaigo. Saya ingin mempelajari teknik keperawatan dan prinsip kemandirian Jepang serta bercita-cita meraih sertifikasi Kaigo Fukushishi.",
                    impressionTipId = "Menyebut 「自立支援 (dukungan kemandirian)」 dan 「介護福祉士 (sertifikasi nasional Kaigo)」 langsung memberi kesan serius dan jangka panjang!"
                ),
                MensetsuQaItem(
                    id = "mk_2",
                    tag = "夜勤・体力 • Shift Malam & Eliminasi",
                    questionJp = "夜勤や排泄介助など大変な仕事もありますが、大丈夫ですか。",
                    questionReading = "やきんや　はいせつかいじょなど　たいへんな　しごとも　ありますが、だいじょうぶですか。",
                    questionRomaji = "Yakin ya haisetsu kaijo nado taihen na shigoto mo arimasu ga, daijoubu desu ka.",
                    questionId = "Ada pekerjaan berat seperti shift malam dan bantuan toilet/popok, apakah tidak masalah?",
                    answerJp = "はい、全く問題ありません。体力には自信があり、毎日運動して健康管理をしています。排泄介助も利用者様の大切な生活支援ですので、プライバシーを守りながら心を込めて行います。",
                    answerReading = "はい、まったく　もんだい　ありません。たいりょくには　じしんが　あり、まいにち　うんどうして　けんこうかんりを　しています。はいせつかいじょも　りようしゃさまの　たいせつな　せいかつしえんですので、ぷらいばしーを　まもりながら　こころを　こめて　おこないます。",
                    answerRomaji = "Hai, mattaku mondai arimasen. Tairyoku ni wa jishin ga ari, mainichi undou shite kenkou kanri wo shite imasu. Haisetsu kaijo mo riyousha-sama no taisetsu na seikatsu shien desu node, puraibashii wo mamorinagara kokoro wo komete okonaimasu.",
                    answerId = "Ya, sama sekali tidak masalah. Saya percaya diri dengan stamina saya dan rutin berolahraga. Bantuan eliminasi juga bagian penting dukungan hidup lansia, jadi saya akan melakukannya sepenuh hati sambil menjaga privasi mereka.",
                    impressionTipId = "Jawab tegas 「全く問題ありません」 dengan ekspresi yakin — ini pertanyaan penyaring nomor 1 di wawancara Kaigo."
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
                    answerId = "Kelebihan saya adalah sabar, tekun, dan ceria bekerja sama. Kekurangan saya sedikit terlalu hati-hati, namun saya manfaatkan untuk mengecek ulang dan menerapkan Ho-Ren-So agar bebas kesalahan.",
                    impressionTipId = "Jangan pernah sebut kekurangan fatal ('malas'/'mudah marah'). Gunakan kekurangan yang bisa diputar menjadi nilai positif."
                ),
                MensetsuQaItem(
                    id = "mk_4",
                    tag = "困難対応 • Lansia Marah/Menolak",
                    questionJp = "利用者様に強く怒られたり拒否されたりしたら、どう対応しますか。",
                    questionReading = "りようしゃさまに　つよく　おこられたり　きょひされたりしたら、どう　たいおうしますか。",
                    questionRomaji = "Riyousha-sama ni tsuyoku okoraretari kyohi saretari shitara, dou taiou shimasu ka.",
                    questionId = "Jika lansia marah keras atau menolak dibantu, bagaimana Anda menanganinya?",
                    answerJp = "まず否定せず、落ち着いた優しい声でお話をよく聞きます。時間を置いてもう一度声をかけ、難しい場合はすぐに先輩やリーダーに相談してチームで対応します。",
                    answerReading = "まず　ひていせず、おちついた　やさしい　こえで　おはなしを　よく　ききます。じかんを　おいて　もういちど　こえを　かけ、むずかしい　ばあいは　すぐに　せんぱいや　りーだーに　そうだんして　ちーむで　たいおうします。",
                    answerRomaji = "Mazu hitei sezu, ochitsuita yasashii koe de ohanashi wo yoku kikimasu. Jikan wo oite mou ichido koe wo kake, muzukashii baai wa sugu ni senpai ya riidaa ni soudan shite chiimu de taiou shimasu.",
                    answerId = "Pertama saya tidak membantah, melainkan mendengarkan dengan suara tenang lembut. Saya beri jeda sejenak lalu menyapa lagi, dan bila sulit segera konsultasi ke senior/leader untuk ditangani bersama tim.",
                    impressionTipId = "Prinsip 'tidak membantah' + 'team care' membuat user yakin Anda siap langsung bekerja di fasilitas lansia."
                ),
                sharedHobbyQa("mk"),
                sharedFiveYearGoalQa(
                    prefix = "mk",
                    sectorGoalJp = "介護福祉士の資格取得とJLPT N2合格を目指したいです。",
                    sectorGoalRead = "かいごふくししの　しかくしゅとくと　JLPT N2 ごうかくを　めざしたいです。",
                    sectorGoalRom = "kaigo fukushishi no shikaku shutoku to JLPT N2 goukaku wo mezashitai desu.",
                    sectorGoalId = "meraih sertifikasi Kaigo Fukushishi dan lulus JLPT N2."
                )
            ),
            reverseQuestionJp = "入社までに、職場で特に使われる介護用語や準備しておくべきことはありますか。",
            reverseQuestionReading = "にゅうしゃまでに、しょくばで　とくに　つかわれる　かいごようごや　じゅんびして　おくべき　ことは　ありますか。",
            reverseQuestionRomaji = "Nyuusha made ni, shokuba de toku ni tsukawareru kaigo yougo ya junbi shite okubeki koto wa arimasu ka.",
            reverseQuestionId = "Sebelum mulai bekerja, apakah ada istilah Kaigo khusus di fasilitas ini atau hal yang sebaiknya saya persiapkan?",
            extraReverseQuestionJp = "先輩の外国人スタッフの方々は、普段どのような工夫をして仕事を覚えていますか。",
            extraReverseQuestionReading = "せんぱいの　がいこくじんすたっふの　かたがたは、ふだん　どのような　くふうをして　しごとを　おぼえて　いますか。",
            extraReverseQuestionRomaji = "Senpai no gaikokujin sutaffu no katagata wa, fudan dono you na kufuu wo shite shigoto wo oboete imasu ka.",
            extraReverseQuestionId = "Bagaimana cara staf senior luar negeri di fasilitas ini belajar dan beradaptasi dengan cepat?",
            closingJp = "本日は貴重なお時間をいただき、誠にありがとうございました。御施設の一員として貢献できるよう全力で努力いたします。失礼いたします。",
            closingReading = "ほんじつは　きちょうな　おじかんを　いただき、まことに　ありがとう　ございました。ごしせつの　いちいんとして　こうけんできるよう　ぜんりょくで　どりょく　いたします。しつれい　いたします。",
            closingRomaji = "Honjitsu wa kichou na ojikan wo itadaki, makoto ni arigatou gozaimashita. Goshisetsu no ichiin to shite kouken dekiru you zenryoku de doryoku itashimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih banyak atas waktu berharga hari ini. Saya akan berusaha semaksimal mungkin untuk berkontribusi sebagai bagian dari fasilitas Anda. Permisi.",
            keyScoringPoints = listOf(
                "Jaga senyum alami sepanjang wawancara — wajah ramah bernilai 50% kelulusan Kaigo.",
                "Sebutkan nama panggilan 「〇〇と呼んでください」 agar pewawancara langsung merasa akrab & ingat Anda.",
                "Bicaralah dengan ritme tenang dan artikulasi jelas seperti saat berbicara dengan lansia."
            ),
            avoidNgPoints = listOf(
                "Menjawab alasan kerja hanya karena 'gaji besar' tanpa menyinggung ketulusan merawat lansia.",
                "Terlihat kaku, cemberut, atau menjawab terlalu singkat ('Hai' saja tanpa alasan)."
            )
        ),

        // ==================== 2. SSW PENGOLAHAN MAKANAN (飲食料品製造業) ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_FOOD_PROC",
            sectorLabel = "Pengolahan Makanan (食品製造)",
            sectorJp = "飲食料品製造業・特定技能 面接",
            passRateFormulaId = "Pabrik pengolahan makanan/minuman (bento, roti, daging, ikan, minuman) paling ketat menilai: KEBERSIHAN EKSTREM (tangan, kuku, rambut, baju kerja), kepatuhan penuh HACCP & pencegahan benda asing (異物混入防止), tahan berdiri di ruang dingin/hangat, serta cepat & teliti di lini produksi.",
            introJp = "はじめまして。インドネシアの{CITY}から参りました、{NAME}と申します。「{NICKNAME}」と呼んでください。年齢は{AGE}歳です。{FAMILY_JP}。{BG_JP}。趣味は{HOBBY_JP}です。JFT-Basicと飲食料品製造業の特定技能試験に合格しております。私の強みは、清潔を意識した丁寧な作業と、細かいルールを最後まで正確に守れることです。日本の食品工場で、安全で安心な食品づくりに貢献できるよう一生懸命頑張ります。本日はよろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}から　まいりました、{NAME}と　もうします。「{NICKNAME}」と　よんでください。ねんれいは　{AGE}さいです。{FAMILY_READ}。{BG_READ}。しゅみは　{HOBBY_READ}です。JFTべーしっくと　いんしょくりょうひん　せいぞうぎょうの　とくていぎのうしけんに　ごうかくして　おります。わたしの　つよみは、せいけつを　いしきした　ていねいな　さぎょうと、こまかい　るーるを　さいごまで　せいかくに　まもれることです。にほんの　しょくひんこうじょうで、あんぜんで　あんしんな　しょくひんづくりに　こうけんできるよう　いっしょうけんめい　がんばります。ほんじつは　よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} kara mairimashita, {NAME} to moushimasu. '{NICKNAME}' to yonde kudasai. Nenrei wa {AGE}-sai desu. {FAMILY_ROM}. {BG_ROM}. Shumi wa {HOBBY_ROM} desu. JFT-Basic to inshokuryouhin seizougyou no tokutei ginou shiken ni goukaku shite orimasu. Watashi no tsuyomi wa, seiketsu wo ishiki shita teinei na sagyou to, komakai ruuru wo saigo made seikaku ni mamoreru koto desu. Nihon no shokuhin koujou de, anzen de anshin na shokuhindzukuri ni kouken dekiru you isshoukenmei ganbarimasu. Honjitsu wa yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME}, datang dari {CITY}, Indonesia. Tolong panggil saya '{NICKNAME}'. Usia saya {AGE} tahun. {FAMILY_ID}. {BG_ID}. Hobi saya adalah {HOBBY_ID}. Saya telah lulus JFT-Basic dan ujian SSW Pengolahan Makanan & Minuman. Kelebihan saya adalah kerja rapi yang mengutamakan kebersihan serta disiplin mematuhi aturan detail sampai tuntas. Di pabrik makanan Jepang, saya akan bekerja sungguh-sungguh untuk menghasilkan produk pangan yang aman dan terpercaya. Mohon bimbingannya hari ini.",
            qaList = listOf(
                MensetsuQaItem(
                    id = "mfp_1",
                    tag = "衛生管理・HACCP • Kebersihan & Benda Asing",
                    questionJp = "食品工場で働く上で、一番大切なことは何だと思いますか。",
                    questionReading = "しょくひんこうじょうで　はたらくうえで、いちばん　たいせつなことは　なんだと　おもいますか。",
                    questionRomaji = "Shokuhin koujou de hataraku ue de, ichiban taisetsu na koto wa nan da to omoimasu ka.",
                    questionId = "Menurut Anda, apa hal terpenting saat bekerja di pabrik pengolahan makanan?",
                    answerJp = "食中毒と異物混入を防ぐ徹底した衛生管理です。正しい手洗いや粘着ローラーでの毛髪除去、作業着の着用ルール、そして5SとHACCPの手順を毎回確実に守ることが一番大切だと思います。",
                    answerReading = "しょくちゅうどくと　いぶつこんにゅうを　ふせぐ　てっていした　えいせいかんりです。ただしい　てあらいや　ねんちゃくろーらーでの　もうはつじょきょ、さぎょうぎの　ちゃくようるーる、そして　5Sと　はさっぷの　てじゅんを　まいかい　かくじつに　まもることが　いちばん　たいせつだと　おもいます。",
                    answerRomaji = "Shokuchuudoku to ibutsu konnyuu wo fusegu tettei shita eisei kanri desu. Tadashii tearai ya nenchaku rooraa de no mouhatsu jokyo, sagyougi no chakuyou ruuru, soshite 5S to HACCP no tejun wo maikai kakujitsu ni mamoru koto ga ichiban taisetsu da to omoimasu.",
                    answerId = "Manajemen higienitas ketat untuk mencegah keracunan makanan dan kontaminasi benda asing (rambut/plastik). Mencuci tangan sesuai standar, memakai roller pembersih rambut, memakai seragam kerja dengan benar, serta mematuhi 5S dan HACCP setiap saat adalah hal terpenting.",
                    impressionTipId = "Kata sakti pabrik makanan Jepang: 「異物混入防止 (pencegahan benda asing)」 + 「粘着ローラー (roller pembersih rambut)」 — user pabrik langsung tahu Anda paham lapangan!"
                ),
                MensetsuQaItem(
                    id = "mfp_2",
                    tag = "作業環境 • Ruang Dingin, Berdiri & Shift",
                    questionJp = "工場は冷蔵庫のように寒かったり、立ち仕事や夜勤・単純作業が続いたりしますが大丈夫ですか。",
                    questionReading = "こうじょうは　れいぞうこのように　さむかったり、たちしごとや　やきん・たんじゅんさぎょうが　つづいたりしますが　だいじょうぶですか。",
                    questionRomaji = "Koujou wa reizouko no you ni samukattari, tachishigoto ya yakin・tanjun sagyou ga tsudzuitari shimasu ga daijoubu desu ka.",
                    questionId = "Pabrik makanan sering dingin seperti kulkas, berdiri terus, ada shift malam & kerja lini berulang. Apakah sanggup?",
                    answerJp = "はい、全く問題ありません。体力に自信があり、集中してコツコツ作業することが得意です。防寒対策と体調管理をしっかり行い、スピードと正確さを両立させて働きます。",
                    answerReading = "はい、まったく　もんだい　ありません。たいりょくに　じしんが　あり、しゅうちゅうして　こつこつ　さぎょうすることが　とくいです。ぼうかんたいさくと　たいちょうかんりを　しっかり　おこない、すぴーどと　せいかくさを　りょうりつさせて　はたらきます。",
                    answerRomaji = "Hai, mattaku mondai arimasen. Tairyoku ni jishin ga ari, shuuchuu shite kotsukotsu sagyou suru koto ga tokui desu. Boukan taisaku to taichou kanri wo shikkari okonai, supiido to seikakusa wo ryouritsu sasete hatarakimasu.",
                    answerId = "Ya, sama sekali tidak masalah. Saya memiliki stamina baik dan terbiasa fokus pada pekerjaan teliti yang berulang. Saya akan menjaga kesehatan serta memakai perlengkapan hangat agar bisa bekerja cepat dan akurat.",
                    impressionTipId = "Banyak pabrik bento/daging bersuhu 5–10°C. Menjawab tegas siap bekerja di ruang dingin & cepat di lini konveyor langsung menaikkan skor lolos!"
                ),
                MensetsuQaItem(
                    id = "mfp_3",
                    tag = "異常・体調対応 • Luka Tangan / Barang Jatuh",
                    questionJp = "作業中に食材を床に落としたり、手に小さな傷や下痢などの体調不良があったらどうしますか。",
                    questionReading = "さぎょうちゅうに　しょくざいを　ゆかに　おとしたり、てに　ちいさな　きずや　げりなどの　たいちょうふりょうが　あったら　どうしますか。",
                    questionRomaji = "Sagyouchuu ni shokuzai wo yuka ni otoshitari, te ni chiisana kizu ya geri nado no taichou furyou ga attara dou shimasu ka.",
                    questionId = "Jika bahan makanan jatuh ke lantai, atau Anda luka kecil di jari / diare sebelum kerja, apa yang Anda lakukan?",
                    answerJp = "床に落ちた食材は絶対に商品に戻さず、すぐにリーダーへ報告してルール通り廃棄します。手の傷や腹痛・下痢があるときも隠さず出勤前に必ず報告し、指示に従います。",
                    answerReading = "ゆかに　おちた　しょくざいは　ぜったいに　しょうひんに　もどさず、すぐに　りーだーへ　ほうこくして　るーるどおり　はいきします。ての　きずや　ふくつう・げりが　あるときも　かくさず　しゅっきんまえに　かならず　ほうこくし、しじに　したがいます。",
                    answerRomaji = "Yuka ni ochita shokuzai wa zettai ni shouhin ni modosazu, sugu ni riidaa e houkoku shite ruuru doori haiki shimasu. Te no kizu ya fukutsuu・geri ga aru toki mo kakusazu shukkin mae ni kanarazu houkoku shi, shiji ni shitagaimasu.",
                    answerId = "Bahan yang jatuh ke lantai TIDAK PERNAH saya masukkan kembali ke produk; saya langsung lapor leader dan buang sesuai SOP. Jika jari terluka atau sakit perut/diare, saya tidak menyembunyikannya dan wajib melapor sebelum masuk kerja.",
                    impressionTipId = "Di pabrik makanan Jepang, luka jari (bakteri Staphylococcus) dan diare (Norovirus) sangat fatal bila disembunyikan. Jawaban jujur ini menunjukkan integritas tinggi!"
                ),
                MensetsuQaItem(
                    id = "mfp_4",
                    tag = "宗教・食材確認 • Halal & Sarung Tangan",
                    questionJp = "工場では豚肉やアルコールを含む調味料を扱うことがありますが、大丈夫ですか。",
                    questionReading = "こうじょうでは　ぶたにくや　あるこーるを　ふくむ　ちょうみりょうを　あつかうことが　ありますが、だいじょうぶですか。",
                    questionRomaji = "Koujou de wa butaniku ya arukooru wo fukumu choumiryou wo atsukau koto ga arimasu ga, daijoubu desu ka.",
                    questionId = "Di pabrik terkadang menangani daging babi atau bumbu beralkohol, apakah tidak masalah bagi Anda?",
                    answerJp = "私は食べたり飲んだりすることはできませんが、仕事として手袋を着用して調理・加工・梱包を行うことは問題ありません。（※もし不可の場合は、事前に正直に「豚肉に触れる作業は難しいです」とお伝えください）",
                    answerReading = "わたしは　たべたり　のんだり　することは　できませんが、しごととして　てぶくろを　ちゃくようして　ちょうり・かこう・こんぽうを　おこなうことは　もんだい　ありません。",
                    answerRomaji = "Watashi wa tabetari nondari suru koto wa dekimasen ga, shigoto to shite tebukuro wo chakuyou shite chouri・kakou・konpou wo okonau koto wa mondai arimasen.",
                    answerId = "Saya tidak mengonsumsinya, namun sebagai pekerjaan dengan memakai sarung tangan untuk mengolah/mengemas tidak masalah. (Catatan: jika menurut keyakinan Anda tidak boleh menyentuh babi sama sekali, sampaikan jujur sejak awal agar ditempatkan di pabrik roti/ikan/sayur/minuman!)",
                    impressionTipId = "Pertanyaan ini HAMPIR SELALU ditanyakan kepada kandidat Indonesia di bidang Pengolahan Makanan. Kejujuran di awal menghindarkan masalah besar setelah masuk Jepang."
                ),
                sharedHobbyQa("mfp"),
                sharedFiveYearGoalQa(
                    prefix = "mfp",
                    sectorGoalJp = "日本の高度な食品衛生管理と製造ラインの技術を極め、リーダーを支える人材になりたいです。",
                    sectorGoalRead = "にほんの　こうどな　しょくひんえいせいかんりと　せいぞうらいんの　ぎじゅつを　きわめ、りーだーを　ささえる　じんざいに　なりたいです。",
                    sectorGoalRom = "Nihon no koudo na shokuhin eisei kanri to seizou rain no gijutsu wo kiwame, riidaa wo sasaeru jinzai ni naritai desu.",
                    sectorGoalId = "menguasai standar higienitas pangan dan teknik lini produksi Jepang agar bisa menjadi tenaga andalan."
                )
            ),
            reverseQuestionJp = "御社の工場で製造している主な食品と、入社前に覚えておくと役立つ専門用語を教えていただけますか。",
            reverseQuestionReading = "おんしゃの　こうじょうで　せいぞうしている　おもな　しょくひんと、にゅうしゃまえに　おぼえておくと　やくだつ　せんもんようごを　おしえて　いただけますか。",
            reverseQuestionRomaji = "Onsha no koujou de seizou shite iru omo na shokuhin to, nyuusha mae ni oboete oku to yakudatsu senmon yougo wo oshiete itadakemasu ka.",
            reverseQuestionId = "Bolehkah saya tahu produk makanan utama yang diproduksi pabrik Anda dan istilah kerja apa yang berguna dipelajari sebelum masuk?",
            extraReverseQuestionJp = "作業スピードと正確さを早く身につけるために、新人が意識すべきポイントはありますか。",
            extraReverseQuestionReading = "さぎょうすぴーどと　せいかくさを　はやく　みにつけるために、しんじんが　いしきすべき　ぽいんとは　ありますか。",
            extraReverseQuestionRomaji = "Sagyou supiido to seikakusa wo hayaku mi ni tsukeru tame ni, shinjin ga ishiki subeki pointo wa arimasu ka.",
            extraReverseQuestionId = "Agar cepat menguasai kecepatan dan ketelitian di lini produksi, poin apa yang sebaiknya diperhatikan pekerja baru?",
            closingJp = "本日は貴重なお時間をいただき、誠にありがとうございました。衛生と安全を第一に、一日も早く戦力になれるよう精一杯頑張ります。失礼いたします。",
            closingReading = "ほんじつは　きちょうな　おじかんを　いただき、まことに　ありがとう　ございました。えいせいと　あんぜんを　だいいちに、いちにちも　はやく　せんりょくに　なれるよう　せいいっぱい　がんばります。しつれい　いたします。",
            closingRomaji = "Honjitsu wa kichou na ojikan wo itadaki, makoto ni arigatou gozaimashita. Eisei to anzen wo daiichi ni, ichinichi mo hayaku senryoku ni nareru you seiippai ganbarimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih banyak atas waktu berharga hari ini. Dengan mengutamakan higienitas dan keselamatan, saya akan berusaha maksimal agar secepatnya berkontribusi di pabrik Anda. Permisi.",
            keyScoringPoints = listOf(
                "Tampilan super bersih (清潔感): rambut rapi/diikat, kuku pendek bersih, tidak memakai perhiasan/jam tangan/cat kuku.",
                "Hafal istilah kunci: 衛生管理 (sanitasi), 異物混入防止 (cegah benda asing), 5S, HACCP, dan 報連相.",
                "Tunjukkan fisik bugar dan siap kerja tim yang cepat di lini produksi."
            ),
            avoidNgPoints = listOf(
                "Kuku panjang, kumis/rambut berantakan, atau memakai cincin/aksesoris saat wawancara pabrik makanan.",
                "Menjawab 'saya bersihkan sendiri lalu masukkan lagi' bila bahan jatuh ke lantai (LANGSUNG GUGUR!)."
            )
        ),

        // ==================== 3. SSW FOOD / GAISHOKU ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_FOOD",
            sectorLabel = "Gaishoku (Restoran & F&B)",
            sectorJp = "外食業・特定技能 面接",
            passRateFormulaId = "Manajer restoran Jepang mencari kandidat yang: berenergi ceria (元気), bersih/rapi (清潔感), patuh higienitas HACCP, cepat tanggap di jam sibuk, serta ramah melayani pelanggan.",
            introJp = "はじめまして。インドネシアの{CITY}出身の{NAME}と申します。「{NICKNAME}」と呼んでください。{AGE}歳です。{FAMILY_JP}。{BG_JP}。趣味は{HOBBY_JP}です。外食業の特定技能試験とJFT-Basicに合格しました。私は明るく元気な挨拶と、清潔を意識した丁寧な作業が得意です。日本の飲食店で美味しい料理と心のこもった接客をお客様に届けたいです。本日はよろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}しゅっしんの　{NAME}と　もうします。「{NICKNAME}」と　よんでください。{AGE}さいです。{FAMILY_READ}。{BG_READ}。しゅみは　{HOBBY_READ}です。がいしょくぎょうの　とくていぎのうしけんと　JFTべーしっくに　ごうかくしました。わたしは　あかるく　げんきな　あいさつと、せいけつを　いしきした　ていねいな　さぎょうが　とくいです。にほんの　いんしょくてんで　おいしい　りょうりと　こころのこもった　せっきゃくを　おきゃくさまに　とどけたいです。ほんじつは　よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} shusshin no {NAME} to moushimasu. '{NICKNAME}' to yonde kudasai. {AGE}-sai desu. {FAMILY_ROM}. {BG_ROM}. Shumi wa {HOBBY_ROM} desu. Gaishokugyou no tokutei ginou shiken to JFT-Basic ni goukaku shimashita. Watashi wa akaruku genki na aisatsu to, seiketsu wo ishiki shita teinei na sagyou ga tokui desu. Nihon no inshokuten de oishii ryouri to kokoro no komotta sekkyaku wo okyakusama ni todoketai desu. Honjitsu wa yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME} berasal dari {CITY}, Indonesia. Tolong panggil saya '{NICKNAME}'. Usia saya {AGE} tahun. {FAMILY_ID}. {BG_ID}. Hobi saya adalah {HOBBY_ID}. Saya telah lulus ujian SSW Restoran dan JFT-Basic. Keunggulan saya adalah salam ceria penuh semangat serta kerja rapi mengutamakan kebersihan. Saya ingin menyajikan hidangan lezat dan pelayanan sepenuh hati di restoran Jepang. Mohon bimbingannya hari ini.",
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
                    answerId = "Karena saya sangat menyukai memasak dan melihat senyum orang lain. Saya belajar sanitasi dan omotenashi restoran Jepang terbaik di dunia. Saya ingin menguasai teknik masak dan pelayanan profesional serta berkarier jangka panjang.",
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
                    impressionTipId = "Jawaban ini menyentuh 3 pilar ujian SSW Gaishoku sekaligus — pewawancara pasti terkesan!"
                ),
                MensetsuQaItem(
                    id = "mf_3",
                    tag = "繁忙期・立ち仕事 • Jam Sibuk & Shift",
                    questionJp = "忙しい時間帯や立ち仕事、シフト勤務でも頑張れますか。",
                    questionReading = "いそがしい　じかんたいや　たちしごと、しふときんむでも　がんばれますか。",
                    questionRomaji = "Isogashii jikantai ya tachishigoto, shifuto kinmu demo ganbaremasu ka.",
                    questionId = "Apakah Anda sanggup bekerja berdiri lama di jam ramai dan sistem shift?",
                    answerJp = "はい、体力がありチームで協力して動くことが好きなので大丈夫です。忙しいときほど周りをよく見て、報連相を大切にしながらスピーディーかつ正確に動きます。",
                    answerReading = "はい、たいりょくが　あり　ちーむで　きょうりょくして　うごくことが　すきなので　だいじょうぶです。いそがしいときほど　まわりを　よくみて、ほうれんそうを　たいせつに　しながら　すぴーでぃーかつ　せいかくに　うごきます。",
                    answerRomaji = "Hai, tairyoku ga ari chiimu de kyouryoku shite ugoku koto ga suki nanode daijoubu desu. Isogashii toki hodo mawari wo yoku mite, hourensou wo taisetsu ni shinagara supiidii katsu seikaku ni ugokimasu.",
                    answerId = "Ya, saya memiliki stamina baik dan senang bergerak kompak bersama tim. Justru saat jam sibuk saya peka melihat sekitar dan bekerja cepat sekaligus teliti dengan Ho-Ren-So.",
                    impressionTipId = "Bila ditanya soal penyajian daging babi/alkohol dengan sarung tangan/nampan, jawab jujur & jelas sejak awal."
                ),
                MensetsuQaItem(
                    id = "mf_4",
                    tag = "接客クレーム • Keluhan Pelanggan",
                    questionJp = "お客様から注文が違うと注意されたら、どう対応しますか。",
                    questionReading = "おきゃくさまから　ちゅうもんが　ちがうと　ちゅういされたら、どう　たいおうしますか。",
                    questionRomaji = "Okyakusama kara chuumon ga chigau to chuui saretara, dou taiou shimasu ka.",
                    questionId = "Jika pelanggan menegur karena pesanan salah, bagaimana tindakan Anda?",
                    answerJp = "まず「大変申し訳ございません」とすぐにお詫びし、正しい注文内容を確認します。同時に店長やキッチンへすぐ報告して、最優先で新しいお料理をお持ちします。",
                    answerReading = "まず　「たいへん　もうしわけ　ございません」と　すぐに　おわびし、ただしい　ちゅうもんないようを　かくにんします。どうじに　てんちょうや　きっちんへ　すぐ　ほうこくして、さいゆうせんで　あたらしい　おりょうりを　おもちします。",
                    answerRomaji = "Mazu 'Taihen moushiwake gozaimasen' to sugu ni owabi shi, tadashii chuumon naiyou wo kakunin shimasu. Douji ni tenchou ya kicchin e sugu houkoku shite, saiyuusen de atarashii oryouri wo omochi shimasu.",
                    answerId = "Pertama saya segera meminta maaf 'Taihen moushiwake gozaimasen', lalu memastikan pesanan yang benar. Saya segera lapor manajer/dapur dan memprioritaskan penyajian hidangan pengganti.",
                    impressionTipId = "Urutan emas restoran Jepang: Minta maaf dulu → Konfirmasi → Lapor manajer → Ganti segera tanpa membela diri."
                ),
                sharedHobbyQa("mf"),
                sharedFiveYearGoalQa(
                    prefix = "mf",
                    sectorGoalJp = "調理から店舗運営まで学び、将来的には特定技能2号や店長補佐を目指したいです。",
                    sectorGoalRead = "ちょうりから　てんぽうんえいまで　まなび、しょうらいてきには　とくていぎのうにごうや　てんちょうほさを　めざしたいです。",
                    sectorGoalRom = "chouri kara tenpo un'ei made manabi, shouraiteki ni wa tokutei ginou nigou ya tenchou hosa wo mezashitai desu.",
                    sectorGoalId = "belajar dari dapur hingga manajemen toko serta menargetkan SSW 2 / asisten manajer."
                )
            ),
            reverseQuestionJp = "お店で特に人気のあるメニューや、新人が最初に覚えるべき仕事内容を教えていただけますか。",
            reverseQuestionReading = "おみせで　とくに　にんきの　ある　めにゅーや、しんじんが　さいしょに　おぼえるべき　しごとないようを　おしえて　いただけますか。",
            reverseQuestionRomaji = "Omise de toku ni ninki no aru menyuu ya, shinjin ga saisho ni oboerubeki shigoto naiyou wo oshiete itadakemasu ka.",
            reverseQuestionId = "Bolehkah saya tahu menu paling populer di restoran ini dan tugas pertama apa yang sebaiknya dipelajari staf baru?",
            extraReverseQuestionJp = "キッチンとホールのどちらの業務も経験できるでしょうか。どちらも積極的に学びたいです。",
            extraReverseQuestionReading = "きっちんと　ほーるの　どちらの　ぎょうむも　けいけん　できるでしょうか。どちらも　せっきょくてきに　まなびたいです。",
            extraReverseQuestionRomaji = "Kicchin to hooru no dochira no gyoumu mo keiken dekiru deshou ka. Dochira mo sekkyokuteki ni manabitai desu.",
            extraReverseQuestionId = "Apakah saya bisa mendapat kesempatan belajar tugas dapur maupun hall? Saya ingin aktif mempelajari keduanya.",
            closingJp = "本日はお時間をいただきありがとうございました。笑顔と元気を忘れず、お店の発展に貢献できるよう頑張ります。失礼いたします。",
            closingReading = "ほんじつは　おじかんを　いただき　ありがとう　ございました。えがおと　げんきを　わすれず、おみせの　はってんに　こうけんできるよう　がんばります。しつれい　いたします。",
            closingRomaji = "Honjitsu wa ojikan wo itadaki arigatou gozaimashita. Egao to genki wo wasurezu, omise no hatten ni kouken dekiru you ganbarimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih atas waktu Anda hari ini. Dengan selalu menjaga senyum dan semangat, saya akan bekerja keras demi kemajuan restoran Anda. Permisi.",
            keyScoringPoints = listOf(
                "Penampilan super rapi (rambut tidak menutupi wajah, kuku pendek bersih, pakaian formal rapi).",
                "Volume suara lantang & ceria seperti saat menyapa 'Irasshaimase!' di restoran.",
                "Tunjukkan antusiasme belajar menu & SOP dapur maupun hall."
            ),
            avoidNgPoints = listOf(
                "Suara pelan/bergumam — di restoran Jepang, suara kecil langsung mengurangi nilai.",
                "Menyembunyikan batasan makanan/ibadah hingga baru bilang setelah tiba di Jepang."
            )
        )
    )
}
