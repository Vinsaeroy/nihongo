package com.example.util

/**
 * Helper untuk menampilkan cara baca (romaji & panduan pengucapan bahasa Indonesia)
 * di bawah huruf Kana, Kanji, Kosakata, Tata Bahasa, dan Contoh Kalimat Jepang.
 */
object JapaneseReadingHelper {

    private val DIGRAPH_MAP = mapOf(
        // Hiragana Yoon
        "きゃ" to "kya", "きゅ" to "kyu", "きょ" to "kyo",
        "しゃ" to "sha", "しゅ" to "shu", "しょ" to "sho",
        "ちゃ" to "cha", "ちゅ" to "chu", "ちょ" to "cho",
        "にゃ" to "nya", "にゅ" to "nyu", "にょ" to "nyo",
        "ひゃ" to "hya", "ひゅ" to "hyu", "ひょ" to "hyo",
        "みゃ" to "mya", "みゅ" to "myu", "みょ" to "myo",
        "りゃ" to "rya", "りゅ" to "ryu", "りょ" to "ryo",
        "ぎゃ" to "gya", "ぎゅ" to "gyu", "ぎょ" to "gyo",
        "じゃ" to "ja", "じゅ" to "ju", "じょ" to "jo",
        "ぢゃ" to "ja", "ぢゅ" to "ju", "ぢょ" to "jo",
        "びゃ" to "bya", "びゅ" to "byu", "びょ" to "byo",
        "ぴゃ" to "pya", "ぴゅ" to "pyu", "ぴょ" to "pyo",
        // Katakana Yoon & Foreign combos
        "キャ" to "kya", "キュ" to "kyu", "キョ" to "kyo",
        "シャ" to "sha", "シュ" to "shu", "ショ" to "sho",
        "チャ" to "cha", "チュ" to "chu", "チョ" to "cho",
        "ニャ" to "nya", "ニュ" to "nyu", "ニョ" to "nyo",
        "ヒャ" to "hya", "ヒュ" to "hyu", "ヒョ" to "hyo",
        "ミャ" to "mya", "ミュ" to "myu", "ミョ" to "myo",
        "リャ" to "rya", "リュ" to "ryu", "リョ" to "ryo",
        "ギャ" to "gya", "ギュ" to "gyu", "ギョ" to "gyo",
        "ジャ" to "ja", "ジュ" to "ju", "ジョ" to "jo",
        "ヂャ" to "ja", "ヂュ" to "ju", "ヂョ" to "jo",
        "ビャ" to "bya", "ビュ" to "byu", "ビョ" to "byo",
        "ピャ" to "pya", "ピュ" to "pyu", "ピョ" to "pyo",
        "ティ" to "ti", "ディ" to "di", "トゥ" to "tu", "ドゥ" to "du",
        "ファ" to "fa", "フィ" to "fi", "フェ" to "fe", "フォ" to "fo",
        "ウィ" to "wi", "ウェ" to "we", "ウォ" to "wo",
        "ヴァ" to "va", "ヴィ" to "vi", "ヴェ" to "ve", "ヴォ" to "vo",
        "チェ" to "che", "シェ" to "she", "ジェ" to "je"
    )

    private val SINGLE_KANA_MAP = mapOf(
        // Hiragana
        'あ' to "a", 'い' to "i", 'う' to "u", 'え' to "e", 'お' to "o",
        'か' to "ka", 'き' to "ki", 'く' to "ku", 'け' to "ke", 'こ' to "ko",
        'さ' to "sa", 'し' to "shi", 'す' to "su", 'せ' to "se", 'そ' to "so",
        'た' to "ta", 'ち' to "chi", 'つ' to "tsu", 'て' to "te", 'と' to "to",
        'な' to "na", 'に' to "ni", 'ぬ' to "nu", 'ね' to "ne", 'の' to "no",
        'は' to "ha", 'ひ' to "hi", 'ふ' to "fu", 'へ' to "he", 'ほ' to "ho",
        'ま' to "ma", 'み' to "mi", 'む' to "mu", 'め' to "me", 'も' to "mo",
        'や' to "ya", 'ゆ' to "yu", 'よ' to "yo",
        'ら' to "ra", 'り' to "ri", 'る' to "ru", 'れ' to "re", 'ろ' to "ro",
        'わ' to "wa", 'を' to "wo", 'ん' to "n",
        'が' to "ga", 'ぎ' to "gi", 'ぐ' to "gu", 'げ' to "ge", 'ご' to "go",
        'ざ' to "za", 'じ' to "ji", 'ず' to "zu", 'ぜ' to "ze", 'ぞ' to "zo",
        'だ' to "da", 'ぢ' to "ji", 'づ' to "zu", 'で' to "de", 'ど' to "do",
        'ば' to "ba", 'び' to "bi", 'ぶ' to "bu", 'べ' to "be", 'ぼ' to "bo",
        'ぱ' to "pa", 'ぴ' to "pi", 'ぷ' to "pu", 'ぺ' to "pe", 'ぽ' to "po",
        'ぁ' to "a", 'ぃ' to "i", 'ぅ' to "u", 'ぇ' to "e", 'ぉ' to "o",
        'ゃ' to "ya", 'ゅ' to "yu", 'ょ' to "yo",
        // Katakana
        'ア' to "a", 'イ' to "i", 'ウ' to "u", 'エ' to "e", 'オ' to "o",
        'カ' to "ka", 'キ' to "ki", 'ク' to "ku", 'ケ' to "ke", 'コ' to "ko",
        'サ' to "sa", 'シ' to "shi", 'ス' to "su", 'セ' to "se", 'ソ' to "so",
        'タ' to "ta", 'チ' to "chi", 'ツ' to "tsu", 'テ' to "te", 'ト' to "to",
        'ナ' to "na", 'ニ' to "ni", 'ヌ' to "nu", 'ネ' to "ne", 'ノ' to "no",
        'ハ' to "ha", 'ヒ' to "hi", 'フ' to "fu", 'ヘ' to "he", 'ホ' to "ho",
        'マ' to "ma", 'ミ' to "mi", 'ム' to "mu", 'メ' to "me", 'モ' to "mo",
        'ヤ' to "ya", 'ユ' to "yu", 'ヨ' to "yo",
        'ラ' to "ra", 'リ' to "ri", 'ル' to "ru", 'レ' to "re", 'ロ' to "ro",
        'ワ' to "wa", 'ヲ' to "wo", 'ン' to "n",
        'ガ' to "ga", 'ギ' to "gi", 'グ' to "gu", 'ゲ' to "ge", 'ゴ' to "go",
        'ザ' to "za", 'ジ' to "ji", 'ズ' to "zu", 'ゼ' to "ze", 'ゾ' to "zo",
        'ダ' to "da", 'ヂ' to "ji", 'ヅ' to "zu", 'デ' to "de", 'ド' to "do",
        'バ' to "ba", 'ビ' to "bi", 'ブ' to "bu", 'ベ' to "be", 'ボ' to "bo",
        'パ' to "pa", 'ピ' to "pi", 'プ' to "pu", 'ペ' to "pe", 'ポ' to "po",
        'ヴ' to "vu",
        'ァ' to "a", 'ィ' to "i", 'ゥ' to "u", 'ェ' to "e", 'ォ' to "o",
        'ャ' to "ya", 'ュ' to "yu", 'ョ' to "yo",
        '・' to " / "
    )

    private val KANJI_REGEX = Regex("[\\u4E00-\\u9FFF]")

    /**
     * Mengonversi string Hiragana / Katakana menjadi Romaji Hepburn yang mudah dibaca.
     */
    fun kanaToRomaji(input: String): String {
        if (input.isBlank() || input == "—") return input
        val sb = StringBuilder()
        var i = 0
        while (i < input.length) {
            val ch = input[i]
            // Sokuon (small tsu) doubles the next consonant
            if (ch == 'っ' || ch == 'ッ') {
                val nextRomaji = peekRomaji(input, i + 1)
                if (!nextRomaji.isNullOrEmpty()) {
                    val c = nextRomaji[0]
                    if (c.isLetter() && c !in "aeiou") {
                        sb.append(if (nextRomaji.startsWith("ch")) 't' else c)
                    }
                }
                i++
                continue
            }
            // Choonpu (katakana long vowel dash)
            if (ch == 'ー') {
                val lastVowel = sb.lastOrNull { it in "aeiou" }
                if (lastVowel != null) sb.append(lastVowel)
                i++
                continue
            }
            if (i + 1 < input.length) {
                val pair = input.substring(i, i + 2)
                val mappedPair = DIGRAPH_MAP[pair]
                if (mappedPair != null) {
                    sb.append(mappedPair)
                    i += 2
                    continue
                }
            }
            val single = SINGLE_KANA_MAP[ch]
            if (single != null) {
                sb.append(single)
            } else {
                sb.append(ch)
            }
            i++
        }
        return sb.toString().replace("  ", " ").trim()
    }

    private fun peekRomaji(input: String, idx: Int): String? {
        if (idx >= input.length) return null
        if (idx + 1 < input.length) {
            DIGRAPH_MAP[input.substring(idx, idx + 2)]?.let { return it }
        }
        return SINGLE_KANA_MAP[input[idx]]
    }

    /**
     * Panduan cara pengucapan alami dalam bahasa Indonesia untuk huruf Kana tertentu.
     */
    fun kanaPronunciationGuideId(romaji: String): String = when (romaji.lowercase()) {
        "u" -> "Dibaca 'u' dengan bibir rileks (tidak terlalu monyong)."
        "shi" -> "Dibaca 'syi' lembut."
        "chi" -> "Dibaca 'ci' seperti kata 'cinta'."
        "tsu" -> "Dibaca 'tsu' (gabungan t + s singkat di ujung lidah)."
        "fu" -> "Dibaca antara 'fu' dan 'hu' (hembusan lembut kedua bibir)."
        "wo" -> "Sebagai partikel objek umumnya dibaca 'o'."
        "n" -> "Dibaca 'n' / 'ng' lembut sesuai huruf berikutnya."
        "ra", "ri", "ru", "re", "ro" -> "Bunyi 'r' Jepang ringan antara 'r' dan 'l' (satu ketukan lidah)."
        "ji" -> "Dibaca 'ji' seperti kata 'jika'."
        "zu" -> "Dibaca 'zu' / 'dzu' lembut."
        "sha", "shu", "sho" -> "Dibaca 'sya / syu / syo' dalam satu ketukan."
        "cha", "chu", "cho" -> "Dibaca 'ca / cu / co' dalam satu ketukan."
        "ja", "ju", "jo" -> "Dibaca 'ja / ju / jo' dalam satu ketukan."
        else -> "Dibaca jelas sesuai suku kata '$romaji' (pendek & tegas)."
    }

    /**
     * Kamus cara baca Romaji untuk seluruh contoh kalimat, topik modul JFT,
     * judul bidang SSW, dan frasa SOP keselamatan kerja.
     */
    private val SENTENCE_ROMANIZATION_MAP: Map<String, String> = mapOf(
        // KotobaBank N5
        "おはよう、今日もがんばろう！" to "Ohayou, kyou mo ganbarou!",
        "手伝ってくれて、ありがとうございます。" to "Tetsudatte kurete, arigatou gozaimasu.",
        "毎朝7時にパンを食べます。" to "Maiasa shichi-ji ni pan wo tabemasu.",
        "冷たいお茶を飲みませんか。" to "Tsumetai ocha wo nomimasen ka.",
        "週末に友達と京都へ行きます。" to "Shuumatsu ni tomodachi to Kyouto e ikimasu.",
        "来月、母が日本へ来ます。" to "Raigetsu, haha ga Nihon e kimasu.",
        "スーパーで野菜と肉を買いました。" to "Suupaa de yasai to niku wo kaimashita.",
        "毎日日本語のニュースを読みます。" to "Mainichi Nihongo no nyuusu wo yomimasu.",
        "ここに名前と住所を書いてください。" to "Koko ni namae to juusho wo kaite kudasai.",
        "分からないことは先生に聞きます。" to "Wakaranai koto wa sensei ni kikimasu.",
        "約束の時間に遅れないでください。" to "Yakusoku no jikan ni okurenaide kudasai.",
        "今日はとてもいい天気ですね。" to "Kyou wa totemo ii tenki desu ne.",
        "家から駅まで歩いて十分です。" to "Ie kara eki made aruite juppun desu.",
        "熱があるので病院へ行きました。" to "Netsu ga aru node byouin e ikimashita.",
        "将来のために少しずつお金を貯めています。" to "Shourai no tame ni sukoshi zutsu okane wo tamete imasu.",

        // KotobaBank N4
        "来週の予定をメールで送ってください。" to "Raishuu no yotei wo meeru de okutte kudasai.",
        "出発の準備はもう終わりましたか。" to "Shuppatsu no junbi wa mou owarimashita ka.",
        "大事な約束を忘れないようにメモします。" to "Daiji na yakusoku wo wasurenai you ni memo shimasu.",
        "エレベーターが故障しています。" to "Erebeetaa ga koshou shite imasu.",
        "遅れるときは必ず連絡してください。" to "Okureru toki wa kanarazu renraku shite kudasai.",
        "日本の生活習慣に少しずつ慣れました。" to "Nihon no seikatsu shuukan ni sukoshi zutsu naremashita.",
        "日本で働く経験はとても貴重です。" to "Nihon de hataraku keiken wa totemo kichou desu.",
        "安全第一で作業を進めましょう。" to "Anzen daiichi de sagyou wo susumemashou.",

        // KotobaBank N3
        "提出する前に内容を確認してください。" to "Teishutsu suru mae ni naiyou wo kakunin shite kudasai.",
        "最後まで責任を持ってやり遂げます。" to "Saigo made sekinin wo motte yaritogemasu.",
        "台風の影響で電車が止まりました。" to "Taifuu no eikyou de densha ga tomarimashita.",
        "台風のためイベントは来週に延期されました。" to "Taifuu no tame ibento wa raishuu ni enki saremashita.",
        "自炊を始めて食費を節約しています。" to "Jisui wo hajimete shokuhi wo setsuyaku shite imasu.",
        "困ったことがあればいつでも相談してください。" to "Komatta koto ga areba itsudemo soudan shite kudasai.",
        "毎日15分の音読を習慣化しました。" to "Mainichi juugo-fun no ondoku wo shuukanka shimashita.",

        // KotobaBank N2
        "手順を改善して作業効率を高めました。" to "Tejun wo kaizen shite sagyou kouritsu wo takamemashita.",
        "まずはプロジェクトの概要をご説明します。" to "Mazu wa purojekuto no gaiyou wo go-setsumei shimasu.",
        "現場の小さな改善が大きな成果につながる。" to "Genba no chiisana kaizen ga ookina seika ni tsunagaru.",
        "会議で新しい販売戦略を提案しました。" to "Kaigi de atarashii hanbai senryaku wo teian shimashita.",
        "正確な在庫状況を把握する必要があります。" to "Seikaku na zaiko joukyou wo haaku suru hitsuyou ga arimasu.",

        // KotobaBank N1
        "曖昧な表現を避け、明確に伝えてください。" to "Aimai na hyougen wo sake, meikaku ni tsutaete kudasai.",
        "都市部への人口集中が顕著になっている。" to "Toshibu e no jinkou shuuchuu ga kencho ni natte iru.",
        "予算削減により開発計画が頓挫した。" to "Yosan sakugen ni yori kaihatsu keikaku ga tonza shita.",
        "失敗の経験を次なる革新へと昇華させる。" to "Shippai no keiken wo tsuginaru kakushin e to shouka saseru.",

        // JlptCurriculum Vocab
        "毎日日本語を勉強します。" to "Mainichi Nihongo wo benkyou shimasu.",
        "図書館で本を借ります。" to "Toshokan de hon wo karimasu.",
        "駅で切符を買いました。" to "Eki de kippu wo kaimashita.",
        "熱がありますが、大丈夫です。" to "Netsu ga arimasu ga, daijoubu desu.",
        "このアプリはとても便利です。" to "Kono apuri wa totemo benri desu.",
        "試験の準備をしています。" to "Shiken no junbi wo shite imasu.",
        "困ったら先輩に相談してください。" to "Komattara senpai ni soudan shite kudasai.",
        "走れば電車に間に合います。" to "Hashireba densha ni maniaimasu.",
        "日本の生活習慣に慣れました。" to "Nihon no seikatsu shuukan ni naremashita.",
        "みんなで問題を解決しました。" to "Minna de mondai wo kaiketsu shimashita.",
        "具体的な例を挙げてください。" to "Gutaiteki na rei wo agete kudasai.",
        "現場の状況を正確に把握する。" to "Genba no joukyou wo seikaku ni haaku suru.",
        "作業手順の改善を提案しました。" to "Sagyou tejun no kaizen wo teian shimashita.",
        "近年、外国人労働者が増える傾向にある。" to "Kinnen, gaikokujin roudousha ga fueru keikou ni aru.",
        "衛生管理を徹底することが求められる。" to "Eisei kanri wo tettei suru koto ga motomerareru.",
        "人手不足の深刻化が懸念されている。" to "Hitode busoku no shinkokuka ga kenen sarete iru.",
        "その判断は極めて妥当だと言える。" to "Sono handan wa kiwamete datou da to ieru.",

        // JlptCurriculum Grammar
        "私はインドネシア人です。" to "Watashi wa Indoneshia-jin desu.",
        "ここに名前を書いてください。" to "Koko ni namae wo kaite kudasai.",
        "ここで写真を撮ってもいいですか。" to "Koko de shashin wo tottemo ii desu ka.",
        "作業前に手を洗わなければなりません。" to "Sagyou-mae ni te wo arawanakereba narimasen.",
        "漢字を少し読むことができます。" to "Kanji wo sukoshi yomu koto ga dekimasu.",
        "音楽を聞きながら日本語を勉強します。" to "Ongaku wo kikinagara Nihongo wo benkyou shimasu.",
        "毎日三十分はリスニングを練習するようにしています。" to "Mainichi sanjuppun wa risuningu wo renshuu suru you ni shite imasu.",
        "毎日復習したおかげで、JFTに合格しました。" to "Mainichi fukushuu shita okage de, JFT ni goukaku shimashita.",
        "高齢化に伴って、介護の需要が高まっている。" to "Koureika ni tomonatte, kaigo no juyou ga takamatte iru.",
        "安全のため、計画を変更せざるを得ない。" to "Anzen no tame, keikaku wo henkou sezaru wo enai.",
        "大雪の影響で、イベントの中止を余儀なくされた。" to "Ooyuki no eikyou de, ibento no chuushi wo yoginaku sareta.",
        "理由のいかんによらず、無断欠勤は認められない。" to "Riyuu no ikan ni yorazu, mudan kekkin wa mitomerarenai.",

        // JftSswCurriculum JFT Topics & Sentences
        "自己紹介・毎日の生活" to "Jikoshoukai • Mainichi no Seikatsu",
        "病院・市役所での会話" to "Byouin • Shiyakusho de no Kaiwa",
        "アナウンス・職場の指示" to "Anaunsu • Shokuba no Shiji",
        "お知らせ・メール・メモ" to "Oshirase • Meeru • Memo",
        "燃えるゴミは火曜日と金曜日です。" to "Moeru gomi wa kayoubi to kinyoubi desu.",
        "お弁当を温めますか。" to "Obentou wo atatamemasu ka.",
        "来週のシフトを確認しました。" to "Raishuu no shifuto wo kakunin shimashita.",
        "食事代は割り勘にしましょう。" to "Shokujidai wa warikan ni shimashou.",
        "受付に保険証を出してください。" to "Uketsuke ni hokenshou wo dashite kudasai.",
        "昨日から熱と吐き気があります。" to "Kinou kara netsu to hakike ga arimasu.",
        "在留カードはいつも持ち歩きます。" to "Zairyuu kaado wa itsumo mochiarukimasu.",
        "電車が遅れて、少し遅刻しそうです。" to "Densha ga okurete, sukoshi chikoku shisou desu.",
        "次の駅で地下鉄に乗り換えてください。" to "Tsugi no eki de chikatetsu ni norikaete kudasai.",
        "明日の持ち物は筆記用具とタオルです。" to "Ashita no mochimono wa hikkiyougu to taoru desu.",
        "雨のため、バーベキューは中止になりました。" to "Ame no tame, baabekyuu wa chuushi ni narimashita.",
        "点検のため午後二時まで断水します。" to "Tenken no tame gogo niji made dansui shimasu.",
        "賞味期限を確認してから使います。" to "Shoumi kigen wo kakunin shite kara tsukaimasu.",
        "参加の申し込みは金曜日までです。" to "Sanka no moushikomi wa kinyoubi made desu.",

        // JftSswCurriculum SSW Titles, Sentences & Safety Phrases
        "介護・特定技能" to "Kaigo • Tokutei Ginou",
        "外食業・飲食料品" to "Gaishokugyou • Inshokuryouhin",
        "農業・耕種・畜産" to "Nougyou • Koushu • Chikusan",
        "素形材・産業機械・製造" to "Sokeizai • Sangyou Kikai • Seizou",
        "宿泊業・フロント" to "Shukuhakugyou • Furonto",
        "利用者様の体調を確認します。" to "Riyousha-sama no taichou wo kakunin shimasu.",
        "ベッドから車椅子へ移乗します。" to "Beddo kara kurumaisu e ijou shimasu.",
        "誤嚥を防ぐため、ゆっくり食べてもらいます。" to "Goen wo fusegu tame, yukkuri tabete moraimasu.",
        "褥瘡予防のため体位変換を行います。" to "Jokusou yobou no tame taii henkan wo okonaimasu.",
        "入浴介助の前に湯温を測ります。" to "Nyuuyoku kaijo no mae ni yuon wo hakarimasu.",
        "お体の向きを変えますね。" to "Okarada no muki wo kaemasu ne.",
        "ブレーキがかかっているか確認します。" to "Bureeki ga kakatte iru ka kakunin shimasu.",
        "無理をしないで、ゆっくり立ちましょう。" to "Muri wo shinaide, yukkuri tachimashou.",
        "食中毒予防の三原則は「つけない・増やさない・やっつける」。" to "Shokuchuudoku yobou no sangensoku wa 'tsukenai • fuyasanai • yattsukeru'.",
        "鶏肉の中心温度が75度以上か測ります。" to "Toriniku no chuushin ondo ga nanajuugo-do ijou ka hakarimasu.",
        "アレルギーの有無をお客様に確認します。" to "Arerugii no umu wo okyakusama ni kakunin shimasu.",
        "肉と野菜でまな板を分けて交差汚染を防ぎます。" to "Niku to yasai de manaita wo wakete kousa osen wo fusegimasu.",
        "いらっしゃいませ！何名様でしょうか。" to "Irasshaimase! Nanmei-sama deshou ka.",
        "少々お待ちくださいませ。" to "Shoushou omachi kudasaimase.",
        "お熱いのでお気をつけください。" to "Oatsui node oki wo tsuke kudasai.",
        "朝早くからトマトを収穫します。" to "Asa hayaku kara tomato wo shuukaku shimasu.",
        "農薬をまくときはマスクと手袋をつけます。" to "Nouyaku wo maku toki wa masuku to tebukuro wo tsukemasu.",
        "決められた量の肥料を与えます。" to "Kimerareta ryou no hiryou wo ataemasu.",
        "ビニールハウスの中の温度を管理します。" to "Biniiru hausu no naka no ondo wo kanri shimasu.",
        "熱中症に気をつけて水を飲みましょう。" to "Necchuushou ni ki wo tsukete mizu wo nomimashou.",
        "機械を止めてから掃除してください。" to "Kikai wo tomete kara souji shite kudasai.",
        "異常があったらすぐ報連相を徹底します。" to "Ijou ga attara sugu hourensou wo tettei shimasu.",
        "不良品を見つけたら赤い箱に入れます。" to "Furyouhin wo mitsuketara akai hako ni iremasu.",
        "工場内では必ず保護具を着用します。" to "Koujounai de wa kanarazu hogogu wo chakuyou shimasu.",
        "ヒヤリハットを共有して事故を防ぎます。" to "Hiyari hatto wo kyouyuu shite jiko wo fusegimasu.",
        "指差し確認、よし！" to "Yubisashi kakunin, yoshi!",
        "非常停止ボタンを押してください！" to "Hijou teishi botan wo oshite kudasai!",
        "ご予約のお名前をお伺いできますか。" to "Go-yoyaku no onamae wo oukagai dekimasu ka.",
        "チェックアウト後に客室清掃を行います。" to "Chekkuauto-go ni kyakushitsu seisou wo okonaimasu.",
        "お部屋に忘れ物がないか確認します。" to "Oheya ni wasuremono ga nai ka kakunin shimasu.",
        "かしこまりました。すぐにお持ちいたします。" to "Kashikomarimashita. Sugu ni omochi itashimasu.",
        "大変申し訳ございません。" to "Taihen moushiwake gozaimasen."
    )

    /**
     * Mengembalikan cara baca Romaji untuk kalimat/frasa Jepang.
     * Jika tidak ada di kamus kalimat dan hanya mengandung Kana (tanpa Kanji),
     * otomatis dikonversi via [kanaToRomaji].
     */
    fun readingForJapanese(jp: String): String? {
        val trimmed = jp.trim()
        if (trimmed.isEmpty()) return null
        SENTENCE_ROMANIZATION_MAP[trimmed]?.let { return it }
        ExtendedRomanizationMap.entries[trimmed]?.let { return it }
        DriveRomanizationMap.entries[trimmed]?.let { return it }
        if (!KANJI_REGEX.containsMatchIn(trimmed)) {
            return kanaToRomaji(trimmed)
        }
        return null
    }
}
