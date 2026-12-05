package com.example.data.curriculum

/**
 * 3 Sektor SSW Mensetsu lanjutan: Pertanian ASAT, Manufaktur Pabrik, dan Perhotelan
 * lengkap dengan personalisasi Nama Panggilan, Usia, Kota, Hobi, Keluarga & Pendidikan serta 6 Q&A mendalam.
 */
internal object SswMensetsuExtraSectors {

    val extraThreeTemplates: List<SswMensetsuTemplate> = listOf(
        // ==================== 4. SSW AGRI / NOUGYOU ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_AGRI",
            sectorLabel = "Nougyou (Pertanian ASAT)",
            sectorJp = "農業・特定技能 面接",
            passRateFormulaId = "Pemilik kebun/peternakan Jepang mencari pekerja yang: jujur & tekun (素直), fisik kuat menghadapi panas/dingin & bangun pagi, sabar merawat tanaman/ternak, serta betah tinggal di pedesaan tenang.",
            introJp = "はじめまして。インドネシアの{CITY}から参りました、{NAME}と申します。「{NICKNAME}」と呼んでください。年齢は{AGE}歳です。{FAMILY_JP}。{BG_JP}。趣味は{HOBBY_JP}です。農業技能測定試験とJFT-Basicに合格しております。私は早起きが得意で体力に自信があり、自然の中でコツコツ働くことが大好きです。日本の高度な農業技術を学び、農場の皆様と一緒に美味しい作物を育てたいです。よろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}から　まいりました、{NAME}と　もうします。「{NICKNAME}」と　よんでください。ねんれいは　{AGE}さいです。{FAMILY_READ}。{BG_READ}。しゅみは　{HOBBY_READ}です。のうぎょうぎのうそくていしけんと　JFTべーしっくに　ごうかくして　おります。わたしは　はやおきが　とくいで　たいりょくに　じしんが　あり、しぜんの　なかで　こつこつ　はたらくことが　だいすきです。にほんの　こうどな　のうぎょうぎじゅつを　まなび、のうじょうの　みなさまと　いっしょに　おいしい　さくもつを　そだてたいです。よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} kara mairimashita, {NAME} to moushimasu. '{NICKNAME}' to yonde kudasai. Nenrei wa {AGE}-sai desu. {FAMILY_ROM}. {BG_ROM}. Shumi wa {HOBBY_ROM} desu. Nougyou ginou sokutei shiken to JFT-Basic ni goukaku shite orimasu. Watashi wa hayaoki ga tokui de tairyoku ni jishin ga ari, shizen no naka de kotsukotsu hataraku koto ga daisuki desu. Nihon no koudo na nougyou gijutsu wo manabi, noujou no minasama to issho ni oishii sakumotsu wo sodatetai desu. Yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME} dari {CITY}, Indonesia. Tolong panggil saya '{NICKNAME}'. Usia saya {AGE} tahun. {FAMILY_ID}. {BG_ID}. Hobi saya adalah {HOBBY_ID}. Saya lulus ujian ASAT Pertanian dan JFT-Basic. Saya terbiasa bangun pagi, memiliki fisik kuat, dan senang bekerja tekun di alam. Saya ingin mempelajari teknologi pertanian maju Jepang dan menanam hasil panen berkualitas bersama tim kebun Anda. Mohon bimbingannya.",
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
                    answerId = "Ya, tidak masalah. Saya memang menyukai lingkungan alami yang asri, jadi kehidupan pedesaan yang tenang sangat cocok untuk saya. Saya akan menjaga kesehatan dengan minum teratur dan pakaian hangat agar bugar sepanjang tahun.",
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
                    tag = "共同生活 • Asrama & Kerja Tim",
                    questionJp = "他のスタッフと寮で共同生活することになりますが、大丈夫ですか。",
                    questionReading = "ほかの　すたっふと　りょうで　きょうどうせいかつ　することに　なりますが、だいじょうぶですか。",
                    questionRomaji = "Hoka no sutaffu to ryou de kyoudou seikatsu suru koto ni narimasu ga, daijoubu desu ka.",
                    questionId = "Anda akan tinggal bersama staf lain di asrama, apakah bisa beradaptasi?",
                    answerJp = "はい、私は協調性があり、掃除やゴミ分別などのルールを守ることが好きです。お互いを尊重し、仲良く気持ちよく生活できるよう心がけます。",
                    answerReading = "はい、わたしは　きょうちょうせいが　あり、そうじや　ごみぶんべつなどの　るーるを　まもることが　すきです。おたがいを　そんちょうし、なかよく　きもちよく　せいかつできるよう　こころがけます。",
                    answerRomaji = "Hai, watashi wa kyouchousei ga ari, souji ya gomi bunbetsu nado no ruuru wo mamoru koto ga suki desu. Otagai wo sonchou shi, nakayoku kimochiyoku seikatsu dekiru you kokorogakemasu.",
                    answerId = "Ya, saya kooperatif dan disiplin menjaga aturan kebersihan serta pemilahan sampah. Saya akan saling menghargai agar hidup di asrama nyaman dan rukun.",
                    impressionTipId = "Kebersihan asrama & pemilahan sampah (ゴミ分別) adalah masalah paling sering di sektor pertanian. Menjawab ini langsung mencuri hati user."
                ),
                MensetsuQaItem(
                    id = "ma_4",
                    tag = "農薬・機械 • Penanganan Masalah Lahan",
                    questionJp = "作業中に作物の病気や害虫、機械の異常に気づいたらどうしますか。",
                    questionReading = "さぎょうちゅうに　さくもつの　びょうきや　がいちゅう、きかいの　いじょうに　きづいたら　どうしますか。",
                    questionRomaji = "Sagyouchuu ni sakumotsu no byouki ya gaichuu, kikai no ijou ni kidzuitara dou shimasu ka.",
                    questionId = "Jika saat bekerja Anda melihat penyakit tanaman, hama, atau mesin bermasalah, apa tindakan Anda?",
                    answerJp = "自分で勝手に判断せず、すぐに社長や責任者へ報告・相談して指示を仰ぎます。早めの報連相で被害を最小限に防ぎます。",
                    answerReading = "じぶんで　かってに　はんだんせず、すぐに　しゃちょうや　せきにんしゃへ　ほうこく・そうだんして　しじを　あおぎます。はやめの　ほうれんそうで　ひがいを　さいしょうげんに　ふせぎます。",
                    answerRomaji = "Jibun de katte ni handan sezu, sugu ni shachou ya sekininsha e houkoku・soudan shite shiji wo aogimasu. Hayame no hourensou de higai wo saishougen ni fusegimasu.",
                    answerId = "Saya tidak bertindak sendiri; saya segera melapor dan berkonsultasi kepada pemilik kebun/penanggung jawab untuk mengikuti instruksi agar kerugian bisa dicegah sejak dini.",
                    impressionTipId = "Ho-Ren-So cepat menyelamatkan satu musim panen — pemilik lahan sangat menghargai pekerja yang tanggap melapor."
                ),
                SswMensetsuBank.sharedHobbyQa("ma"),
                SswMensetsuBank.sharedFiveYearGoalQa(
                    prefix = "ma",
                    sectorGoalJp = "品質管理と栽培技術を極め、将来的には母国でも日本の高品質な農業を活かしたいです。",
                    sectorGoalRead = "ひんしつかんりと　さいばいぎじゅつを　きわめ、しょうらいてきには　ぼこくでも　にほんの　こうひんしつな　のうぎょうを　いかしたいです。",
                    sectorGoalRom = "hinshitsu kanri to saibai gijutsu wo kiwame, shouraiteki ni wa bokoku demo Nihon no kouhinshitsu na nougyou wo ikashitai desu.",
                    sectorGoalId = "menguasai teknik budidaya dan kontrol mutu pertanian berkualitas tinggi ala Jepang."
                )
            ),
            reverseQuestionJp = "農場で主に育てている作物の特徴や、入国前に覚えておくと役立つ作業言葉はありますか。",
            reverseQuestionReading = "のうじょうで　おもに　そだてている　さくもつの　とくちょうや、にゅうこくまえに　おぼえておくと　やくだつ　さぎょうことばは　ありますか。",
            reverseQuestionRomaji = "Noujou de omo ni sodatete iru sakumotsu no tokuchou ya, nyuukoku mae ni oboete oku to yakudatsu sagyou kotoba wa arimasu ka.",
            reverseQuestionId = "Bolehkah saya tahu ciri tanaman utama di kebun ini dan istilah kerja apa yang paling berguna dihafal sebelum berangkat?",
            extraReverseQuestionJp = "一日の主な作業スケジュールと、特に忙しい収穫時期はいつ頃でしょうか。",
            extraReverseQuestionReading = "いちにちの　おもな　さぎょうすけじゅーると、とくに　いそがしい　しゅうかくじきは　いつごろでしょうか。",
            extraReverseQuestionRomaji = "Ichinichi no omo na sagyou sukejuuru to, toku ni isogashii shuukaku jiki wa itsu goro deshou ka.",
            extraReverseQuestionId = "Seperti apa jadwal kerja harian di kebun ini, dan bulan apa musim panen yang paling sibuk?",
            closingJp = "本日は貴重なお時間をありがとうございました。素直な気持ちで早く仕事を覚え、農場のお役に立てるよう頑張ります。失礼いたします。",
            closingReading = "ほんじつは　きちょうな　おじかんを　ありがとう　ございました。すなおな　きもちで　はやく　しごとを　おぼえ、のうじょうの　おやくに　たてるよう　がんばります。しつれい　いたします。",
            closingRomaji = "Honjitsu wa kichou na ojikan wo arigatou gozaimashita. Sunao na kimochi de hayaku shigoto wo oboe, noujou no oyaku ni tateru you ganbarimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih banyak atas waktu berharga hari ini. Dengan hati rendah hati dan tekun, saya akan cepat mempelajari pekerjaan dan berkontribusi untuk kebun Anda. Permisi.",
            keyScoringPoints = listOf(
                "Tunjukkan karakter 「素直 (sunao = jujur, penurut, mau belajar)」 dan terbiasa bangun pagi.",
                "Jika punya SIM (SIM A/C) atau pengalaman berkebun keluarga, sebutkan sebagai nilai plus!",
                "Ekspresikan kesiapan hidup tenang di pedesaan bersama rekan asrama."
            ),
            avoidNgPoints = listOf(
                "Mengeluh soal kotoran tanah, serangga, atau cuaca dingin/panas saat wawancara.",
                "Postur membungkuk lesu atau kurang bersemangat di depan kamera."
            )
        ),

        // ==================== 5. SSW TECH / SEIZOU ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_TECH",
            sectorLabel = "Seizou (Manufaktur Pabrik)",
            sectorJp = "製造業・特定技能 面接",
            passRateFormulaId = "Perusahaan manufaktur Jepang menilai ketat: disiplin waktu, kepatuhan penuh pada SOP/K3/5S, kejujuran Ho-Ren-So (berani langsung lapor jika ada produk NG), serta ketelitian kerja berulang.",
            introJp = "はじめまして。インドネシアの{CITY}から参りました、{NAME}と申します。「{NICKNAME}」と呼んでください。{AGE}歳です。{FAMILY_JP}。{BG_JP}。趣味は{HOBBY_JP}です。製造分野の特定技能試験とJFT-Basicに合格しました。私の強みは、細かい作業を集中して正確に行えることと、約束やルールを必ず守ることです。安全第一と5S・報連相を徹底し、高品質なものづくりに貢献したいです。本日はよろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}から　まいりました、{NAME}と　もうします。「{NICKNAME}」と　よんでください。{AGE}さいです。{FAMILY_READ}。{BG_READ}。しゅみは　{HOBBY_READ}です。せいぞうぶんやの　とくていぎのうしけんと　JFTべーしっくに　ごうかくしました。わたしの　つよみは、こまかい　さぎょうを　しゅうちゅうして　せいかくに　おこなえることと、やくそくや　るーるを　かならず　まもることです。あんぜんだいいちと　5S・ほうれんそうを　てっていし、こうひんしつな　ものづくりに　こうけんしたいです。ほんじつは　よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} kara mairimashita, {NAME} to moushimasu. '{NICKNAME}' to yonde kudasai. {AGE}-sai desu. {FAMILY_ROM}. {BG_ROM}. Shumi wa {HOBBY_ROM} desu. Seizou bunya no tokutei ginou shiken to JFT-Basic ni goukaku shimashita. Watashi no tsuyomi wa, komakai sagyou wo shuuchuu shite seikaku ni okonaeru koto to, yakusoku ya ruuru wo kanarazu mamoru koto desu. Anzen daiichi to 5S・hourensou wo tettei shi, kouhinshitsu na monodzukuri ni kouken shitai desu. Honjitsu wa yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME} dari {CITY}, Indonesia. Tolong panggil saya '{NICKNAME}'. Usia saya {AGE} tahun. {FAMILY_ID}. {BG_ID}. Hobi saya adalah {HOBBY_ID}. Saya lulus ujian SSW Manufaktur dan JFT-Basic. Kelebihan saya adalah mampu fokus tinggi pada pekerjaan detail secara akurat dan selalu mematuhi aturan. Dengan mengutamakan Keselamatan Pertama, 5S, dan Ho-Ren-So, saya ingin berkontribusi menghasilkan produk bermutu tinggi. Mohon bimbingannya hari ini.",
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
                    impressionTipId = "Frasa emas pabrik Jepang: 「自分で勝手に判断せず (tidak bertindak sendiri)」 + 「すぐ報告 (segera melapor)」 = AUTO NILAI TINGGI!"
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
                    answerId = "Ya, yaitu Seiri, Seiton, Seisou, Seiketsu, dan Shitsuke. Saya memahami itu kebiasaan penting untuk mencegah kecelakaan dan produk cacat serta meningkatkan efisiensi kerja.",
                    impressionTipId = "Hafalkan kelima kata 5S lancar di luar kepala — hampir 80% wawancara pabrik menanyakannya!"
                ),
                MensetsuQaItem(
                    id = "mt_4",
                    tag = "残業・交代勤務 • Lembur & Shift",
                    questionJp = "繁忙期の残業や夜勤を含む交代勤務があっても大丈夫ですか。",
                    questionReading = "はんぼうきの　ざんぎょうや　やきんを　ふくむ　こうたいきんむが　あっても　だいじょうぶですか。",
                    questionRomaji = "Hanbouki no zangyou ya yakin wo fukumu koutai kinmu ga atte mo daijoubu desu ka.",
                    questionId = "Apakah Anda bersedia lembur di masa sibuk atau bekerja dengan sistem shift malam?",
                    answerJp = "はい、健康で体力に自信がありますので、残業も交代勤務も問題ありません。睡眠と食事をしっかり管理して、常に安全第一で作業します。",
                    answerReading = "はい、けんこうで　たいりょくに　じしんが　ありますので、ざんぎょうも　こうたいきんむも　もんだい　ありません。すいみんと　しょくじを　しっかり　かんりして、つねに　あんぜんだいいちで　さぎょうします。",
                    answerRomaji = "Hai, kenkou de tairyoku ni jishin ga arimasu node, zangyou mo koutai kinmu mo mondai arimasen. Suimin to shokuji wo shikkari kanri shite, tsune ni anzen daiichi de sagyou shimasu.",
                    answerId = "Ya, saya sehat dan percaya diri dengan stamina saya sehingga lembur maupun shift tidak masalah. Saya akan menjaga tidur dan makan dengan baik agar selalu bekerja dengan keselamatan pertama.",
                    impressionTipId = "Pabrik Jepang menyukai kandidat yang siap fleksibel saat produksi meningkat tanpa mengorbankan K3."
                ),
                SswMensetsuBank.sharedHobbyQa("mt"),
                SswMensetsuBank.sharedFiveYearGoalQa(
                    prefix = "mt",
                    sectorGoalJp = "精密なものづくり技術と日本語N3以上を習得し、長く会社に貢献したいです。",
                    sectorGoalRead = "せいみつな　ものづくりぎじゅつと　にほんごN3いじょうを　しゅうとくし、ながく　かいしゃに　こうけんしたいです。",
                    sectorGoalRom = "seimitsu na monodzukuri gijutsu to Nihongo N3 ijou wo shuutoku shi, nagaku kaisha ni kouken shitai desu.",
                    sectorGoalId = "menguasai teknik manufaktur presisi Jepang serta JLPT N3+ agar berkontribusi jangka panjang."
                )
            ),
            reverseQuestionJp = "配属されるラインでよく使う測定器具や専門用語があれば、入社前に勉強したいので教えていただけますか。",
            reverseQuestionReading = "はいぞくされる　らいんで　よくつかう　そくていきぐや　せんもんようごが　あれば、にゅうしゃまえに　べんきょうしたいので　おしえて　いただけますか。",
            reverseQuestionRomaji = "Haizoku sareru rain de yoku tsukau sokutei kigu ya senmon yougo ga areba, nyuusha mae ni benkyou shitai node oshiete itadakemasu ka.",
            reverseQuestionId = "Jika ada alat ukur atau istilah teknis yang sering dipakai di lini penempatan nanti, bolehkah saya tahu agar bisa mempelajarinya sebelum masuk kerja?",
            extraReverseQuestionJp = "職場の安全ルールや朝礼などで、新人が最初に気をつけるべきことは何でしょうか。",
            extraReverseQuestionReading = "しょくばの　あんぜんるーるや　ちょうれいなどで、しんじんが　さいしょに　きをつけるべき　ことは　なんでしょうか。",
            extraReverseQuestionRomaji = "Shokuba no anzen ruuru ya chourei nado de, shinjin ga saisho ni ki wo tsukerubeki koto wa nan deshou ka.",
            extraReverseQuestionId = "Dalam aturan keselamatan kerja dan apel pagi di pabrik, hal apa yang paling perlu diperhatikan pekerja baru?",
            closingJp = "本日は貴重なお時間をいただきありがとうございました。安全と品質を第一に、一日も早く戦力になれるよう精一杯頑張ります。失礼いたします。",
            closingReading = "ほんじつは　きちょうな　おじかんを　いただき　ありがとう　ございました。あんぜんと　ひんしつを　だいいちに、いちにちも　はやく　せんりょくに　なれるよう　せいいっぱい　がんばります。しつれい　いたします。",
            closingRomaji = "Honjitsu wa kichou na ojikan wo itadaki arigatou gozaimashita. Anzen to hinshitsu wo daiichi ni, ichinichi mo hayaku senryoku ni nareru you seiippai ganbarimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih banyak atas waktu berharga hari ini. Dengan mengutamakan keselamatan dan kualitas, saya akan berusaha maksimal agar secepatnya menjadi anggota tim yang andal. Permisi.",
            keyScoringPoints = listOf(
                "Duduk tegap, tatap lensa kamera dengan tegas, dan jawab terstruktur (Kesimpulan dulu lalu alasan).",
                "Hadir minimal 10 menit sebelum jadwal Zoom/wawancara dimulai untuk menunjukkan disiplin waktu.",
                "Hafal 5S dan prinsip Ho-Ren-So + Yubisashi Koshou."
            ),
            avoidNgPoints = listOf(
                "Menjawab 'saya perbaiki sendiri diam-diam' bila mesin bermasalah (sangat berbahaya bagi K3 Jepang!).",
                "Tidak tahu arti 5S atau Ho-Ren-So."
            )
        ),

        // ==================== 6. SSW SHUKUHAKU / HOTEL ====================
        SswMensetsuTemplate(
            sectorCode = "SSW_HOTEL",
            sectorLabel = "Shukuhaku (Perhotelan)",
            sectorJp = "宿泊業・特定技能 面接",
            passRateFormulaId = "Hotel & Ryokan Jepang menilai sangat tinggi: bahasa sopan (Keigo), penampilan elegan & bersih, senyum ramah Omotenashi, kesiapan merangkap Front Desk & Housekeeping, serta kemampuan bahasa Inggris/Jepang.",
            introJp = "はじめまして。インドネシアの{CITY}から参りました、{NAME}と申します。「{NICKNAME}」と呼んでください。年齢は{AGE}歳です。{FAMILY_JP}。{BG_JP}。趣味は{HOBBY_JP}です。宿泊業の特定技能試験とJFT-Basicに合格しております。私は丁寧な言葉遣いと温かい笑顔でお客様をお迎えすることが得意です。日本の素晴らしい「おもてなし」を実践し、お客様に最高の思い出を作っていただけるよう努力いたします。本日はよろしくお願いいたします。",
            introReading = "はじめまして。いんどねしあの　{CITY}から　まいりました、{NAME}と　もうします。「{NICKNAME}」と　よんでください。ねんれいは　{AGE}さいです。{FAMILY_READ}。{BG_READ}。しゅみは　{HOBBY_READ}です。しゅくはくぎょうの　とくていぎのうしけんと　JFTべーしっくに　ごうかくして　おります。わたしは　ていねいな　ことばづかいと　あたたかい　えがおで　おきゃくさまを　おむかえすることが　とくいです。にほんの　すばらしい　「おもてなし」を　じっせんし、おきゃくさまに　さいこうの　おもいでを　つくって　いただけるよう　どりょくいたします。ほんじつは　よろしく　おねがいいたします。",
            introRomaji = "Hajimemashite. Indoneshia no {CITY} kara mairimashita, {NAME} to moushimasu. '{NICKNAME}' to yonde kudasai. Nenrei wa {AGE}-sai desu. {FAMILY_ROM}. {BG_ROM}. Shumi wa {HOBBY_ROM} desu. Shukuhakugyou no tokutei ginou shiken to JFT-Basic ni goukaku shite orimasu. Watashi wa teinei na kotobadzukai to atatakai egao de okyakusama wo omukae suru koto ga tokui desu. Nihon no subarashii 'omotenashi' wo jissen shi, okyakusama ni saikou no omoide wo tsukutte itadakeru you doryoku itashimasu. Honjitsu wa yoroshiku onegai itashimasu.",
            introId = "Salam kenal. Saya {NAME} dari {CITY}, Indonesia. Tolong panggil saya '{NICKNAME}'. Usia saya {AGE} tahun. {FAMILY_ID}. {BG_ID}. Hobi saya adalah {HOBBY_ID}. Saya lulus ujian SSW Perhotelan dan JFT-Basic. Keunggulan saya adalah tutur kata sopan dan senyum hangat saat menyambut tamu. Saya ingin mempraktikkan Omotenashi Jepang dan berusaha memberikan kenangan terbaik bagi para tamu hotel. Mohon bimbingannya hari ini.",
            qaList = listOf(
                MensetsuQaItem(
                    id = "mh_1",
                    tag = "おもてなし • Makna Omotenashi",
                    questionJp = "あなたにとって「おもてなし」とは何だと思いますか。",
                    questionReading = "あなたにとって　「おもてなし」とは　なんだと　おもいますか。",
                    questionRomaji = "Anata ni totte 'omotenashi' to wa nan da to omoimasu ka.",
                    questionId = "Menurut Anda, apa arti 'Omotenashi' dalam pelayanan hotel?",
                    answerJp = "お客様が言葉にする前に気持ちを察し、見返りを求めず心を込めて行動することだと思います。常に周囲へ目配り・気配りをし、清潔で心地よい空間を提供したいです。",
                    answerReading = "おきゃくさまが　ことばにする　まえに　きもちを　さっし、みかえりを　もとめず　こころをこめて　こうどうすることだと　おもいます。つねに　しゅういへ　めくばり・きくばりをし、せいけつで　ここちよい　くうかんを　ていきょうしたいです。",
                    answerRomaji = "Okyakusama ga kotoba ni suru mae ni kimochi wo sasshi, mikaeri wo motomezu kokoro wo komete koudou suru koto da to omoimasu. Tsune ni shuui e mekubari・kikubari wo shi, seiketsu de kokochiyoi kuukan wo teikyou shitai desu.",
                    answerId = "Memahami kebutuhan tamu bahkan sebelum diucapkan dan melayani dengan tulus tanpa pamrih. Saya ingin selalu peka memperhatikan sekitar (Mekubari & Kikubari) demi menghadirkan ruang bersih dan nyaman.",
                    impressionTipId = "Kata 「目配り・気配り (kepekaan mata & perhatian tulus)」 adalah standar emas manajer hotel Jepang!"
                ),
                MensetsuQaItem(
                    id = "mh_2",
                    tag = "マルチ業務 • Front Desk & Housekeeping",
                    questionJp = "フロントだけでなく、客室清掃やレストラン配膳などの業務もありますが大丈夫ですか。",
                    questionReading = "ふろんと　だけでなく、きゃくしつせいそうや　れすとらんはいぜんなどの　ぎょうむも　ありますが　だいじょうぶですか。",
                    questionRomaji = "Furonto dake de naku, kyakushitsu seisou ya resutoran haizen nado no gyoumu mo arimasu ga daijoubu desu ka.",
                    questionId = "Bukan hanya Front Desk, ada juga tugas pembersihan kamar & pelayanan restoran. Apakah bersedia?",
                    answerJp = "はい、もちろんです。ホテルの全ての仕事がお客様の満足につながっていますので、客室清掃も配膳も一つひとつ心を込めて丁寧に取り組みます。",
                    answerReading = "はい、もちろんです。ほてるの　すべての　しごとが　おきゃくさまの　まんぞくに　つながっていますので、きゃくしつせいそうも　はいぜんも　ひとつひとつ　こころをこめて　ていねいに　とりくみます。",
                    answerRomaji = "Hai, mochiron desu. Hoteru no subete no shigoto ga okyakusama no manzoku ni tsunagatte imasu node, kyakushitsu seisou mo haizen mo hitotsu hitotsu kokoro wo komete teinei ni torikumimasu.",
                    answerId = "Ya, tentu saja. Semua tugas di hotel saling terhubung demi kepuasan tamu, sehingga baik pembersihan kamar maupun penyajian restoran akan saya kerjakan dengan teliti dan sepenuh hati.",
                    impressionTipId = "Di SSW Perhotelan, hampir 95% hotel menerapkan sistem 'multi-tasking'. Menolak housekeeping = langsung gagal!"
                ),
                MensetsuQaItem(
                    id = "mh_3",
                    tag = "語学・強み • Bahasa & Tamu Internasional",
                    questionJp = "外国人のお客様も多いですが、どのように対応しますか。",
                    questionReading = "がいこくじんの　おきゃくさまも　おおいですが、どのように　たいおうしますか。",
                    questionRomaji = "Gaikokujin no okyakusama mo ooi desu ga, dono you ni taiou shimasu ka.",
                    questionId = "Banyak tamu mancanegara juga menginap di sini, bagaimana Anda melayani mereka?",
                    answerJp = "日本語とインドネシア語、さらに基礎的な英語も活かして、分かりやすく笑顔でご案内いたします。日本のマナーも丁寧にお伝えし、橋渡し役になりたいです。",
                    answerReading = "にほんごと　いんどねしあご、さらに　きそてきな　えいごも　いかして、わかりやすく　えがおで　ごあんない　いたします。にほんの　まなーも　ていねいに　おつたえし、はしわたしやくに　なりたいです。",
                    answerRomaji = "Nihongo to Indoneshiago, sara ni kisoteki na Eigo mo ikashite, wakariyasuku egao de goannai itashimasu. Nihon no manaa mo teinei ni otsutae shi, hashiwatashiyaku ni naritai desu.",
                    answerId = "Saya akan memanfaatkan bahasa Jepang, Indonesia, serta bahasa Inggris dasar untuk memandu tamu dengan jelas dan ramah, sekaligus menjadi jembatan budaya yang baik.",
                    impressionTipId = "Kata 「橋渡し役 (jembatan penghubung antar budaya)」 sangat disukai hotel wisata Jepang!"
                ),
                MensetsuQaItem(
                    id = "mh_4",
                    tag = "敬語・対応 • Tamu Komplain Kamar",
                    questionJp = "お客様から部屋の設備についてご不満を言われたらどう対応しますか。",
                    questionReading = "おきゃくさまから　へやの　せつびについて　ごふまんを　いわれたら　どう　たいおうしますか。",
                    questionRomaji = "Okyakusama kara heya no setsubi ni tsuite gofuman wo iwaretara dou taiou shimasu ka.",
                    questionId = "Jika tamu menyampaikan keluhan tentang fasilitas kamar, bagaimana Anda menanggapinya?",
                    answerJp = "まず深くお詫びし、最後まで丁寧にお話を伺います。その場ですぐに上司やフロントへ報告し、お部屋の変更や迅速な点検など最善の対応を行います。",
                    answerReading = "まず　ふかく　おわびし、さいごまで　ていねいに　おはなしを　うかがいます。そのばで　すぐに　じょうしや　ふろんとへ　ほうこくし、おへやの　へんこうや　じんそくな　てんけんなど　さいぜんの　たいおうを　おこないます。",
                    answerRomaji = "Mazu fukaku owabi shi, saigo made teinei ni ohanashi wo ukagaimasu. Sono ba de sugu ni joushi ya furonto e houkoku shi, oheya no henkou ya jinsoku na tenken nado saizen no taiou wo okonaimasu.",
                    answerId = "Pertama saya meminta maaf dengan tulus dan mendengarkan keluhan tamu sampai selesai. Saya segera melapor ke atasan/front desk untuk memberikan solusi terbaik seperti pengecekan cepat atau pindah kamar.",
                    impressionTipId = "Menggunakan Keigo 「伺います (ukagaimasu = mendengarkan)」 di wawancara hotel langsung menaikkan kesan elegan Anda."
                ),
                SswMensetsuBank.sharedHobbyQa("mh"),
                SswMensetsuBank.sharedFiveYearGoalQa(
                    prefix = "mh",
                    sectorGoalJp = "一流の接客と敬語を極め、将来はフロントのリーダーや特定技能2号を目指したいです。",
                    sectorGoalRead = "いちりゅうの　せっきゃくと　けいごを　きわめ、しょうらいは　ふろんとの　りーだーや　とくていぎのうにごうを　めざしたいです。",
                    sectorGoalRom = "ichiryuu no sekkyaku to keigo wo kiwame, shourai wa furonto no riidaa ya tokutei ginou nigou wo mezashitai desu.",
                    sectorGoalId = "menguasai pelayanan & Keigo kelas atas serta menargetkan posisi leader front desk / SSW 2."
                )
            ),
            reverseQuestionJp = "こちらのホテルへお越しになるお客様に特に喜ばれているサービスや、入社前に磨いておくべき敬語はありますか。",
            reverseQuestionReading = "こちらの　ほてるへ　おこしになる　おきゃくさまに　とくに　よろこばれている　さーびすや、にゅうしゃまえに　みがいておくべき　けいごは　ありますか。",
            reverseQuestionRomaji = "Kochira no hoteru e okoshi ni naru okyakusama ni toku ni yorokobarete iru saabisu ya, nyuusha mae ni migaite okubeki keigo wa arimasu ka.",
            reverseQuestionId = "Layanan apa yang paling disukai tamu di hotel Anda, dan ungkapan Keigo apa yang sebaiknya saya latih sebelum mulai bekerja?",
            extraReverseQuestionJp = "ホテル周辺で、お客様からよく質問される観光スポットなどはありますか。",
            extraReverseQuestionReading = "ほてるしゅうへんで、おきゃくさまから　よく　しつもんされる　かんこうすぽっとなどは　ありますか。",
            extraReverseQuestionRomaji = "Hoteru shuuhen de, okyakusama kara yoku shitsumon sareru kankou supotto nado wa arimasu ka.",
            extraReverseQuestionId = "Apakah ada tempat wisata sekitar hotel yang paling sering ditanyakan tamu agar saya bisa mempelajarinya?",
            closingJp = "本日は貴重なお時間をいただき、誠にありがとうございました。温かい笑顔とおもてなしの心で貢献できるよう全力で努力いたします。失礼いたします。",
            closingReading = "ほんじつは　きちょうな　おじかんを　いただき、まことに　ありがとう　ございました。あたたかい　えがおと　おもてなしの　こころで　こうけんできるよう　ぜんりょくで　どりょくいたします。しつれい　いたします。",
            closingRomaji = "Honjitsu wa kichou na ojikan wo itadaki, makoto ni arigatou gozaimashita. Atatakai egao to omotenashi no kokoro de kouken dekiru you zenryoku de doryoku itashimasu. Shitsurei itashimasu.",
            closingId = "Terima kasih banyak atas waktu berharga hari ini. Dengan senyum hangat dan hati Omotenashi, saya akan berusaha maksimal berkontribusi bagi hotel Anda. Permisi.",
            keyScoringPoints = listOf(
                "Pakai jas/blazer formal rapi, pencahayaan wajah terang, dan jaga senyum elegan sepanjang sesi.",
                "Latih 3 Keigo wajib hotel: いらっしゃいませ、かしこまりました、大変申し訳ございません.",
                "Tunjukkan fleksibilitas siap bekerja di Front Desk, Housekeeping, maupun Banquet/Restoran."
            ),
            avoidNgPoints = listOf(
                "Memakai bahasa kasual (だ/だよ/うん) alih-alih Desu/Masu atau Keigo.",
                "Menolak tugas membersihkan kamar atau shift akhir pekan/hari libur."
            )
        )
    )
}
