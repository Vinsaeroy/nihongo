package com.example.data.curriculum

import kotlin.math.abs
import kotlin.random.Random

/**
 * Blok teks Mensetsu lengkap (Jepang, Furigana, Romaji, Arti Indonesia).
 */
data class MensetsuTextBlock(
    val jp: String,
    val reading: String,
    val romaji: String,
    val meaningId: String
)

/**
 * Hasil generate naskah Mensetsu unik untuk 1 sesi/pengguna.
 */
data class GeneratedMensetsuScript(
    val variationCode: String,
    val intro: MensetsuTextBlock,
    val qaAnswers: Map<String, MensetsuTextBlock>,
    val reverseQuestion1: MensetsuTextBlock,
    val reverseQuestion2: MensetsuTextBlock,
    val closing: MensetsuTextBlock
)

/**
 * Mesin generator naskah Mensetsu SSW yang:
 * 1. Ringkas & tidak bertele-tele (30–45 detik untuk Jikoshoukai, 2 kalimat padat untuk Q&A & Penutup).
 * 2. Sopan (Keigo alami) dan berkesan bagi user Jepang.
 * 3. Unik di setiap generate dan berbeda antar pengguna melalui kombinasi ratusan variasi kalimat alami.
 */
object MensetsuScriptGenerator {

    private data class PhraseVariant(
        val jp: String,
        val reading: String,
        val romaji: String,
        val id: String
    )

    // 6 variasi pembuka Jikoshoukai yang sopan, singkat & hangat
    private val openingVariants = listOf(
        PhraseVariant(
            jp = "はじめまして。インドネシアの{CITY}から参りました、{NAME}と申します。「{NICKNAME}」と呼んでください。",
            reading = "はじめまして。いんどねしあの　{CITY}から　まいりました、{NAME}と　もうします。「{NICKNAME}」と　よんでください。",
            romaji = "Hajimemashite. Indoneshia no {CITY} kara mairimashita, {NAME} to moushimasu. '{NICKNAME}' to yonde kudasai.",
            id = "Salam kenal. Saya {NAME} dari {CITY}, Indonesia. Tolong panggil saya '{NICKNAME}'."
        ),
        PhraseVariant(
            jp = "本日は貴重なお時間をいただきありがとうございます。{CITY}出身の{NAME}と申します。{AGE}歳です。",
            reading = "ほんじつは　きちょうな　おじかんを　いただき　ありがとう　ございます。{CITY}しゅっしんの　{NAME}と　もうします。{AGE}さいです。",
            romaji = "Honjitsu wa kichou na ojikan wo itadaki arigatou gozaimasu. {CITY} shusshin no {NAME} to moushimasu. {AGE}-sai desu.",
            id = "Terima kasih atas waktu berharga hari ini. Saya {NAME} dari {CITY}, usia {AGE} tahun."
        ),
        PhraseVariant(
            jp = "はじめまして。{NAME}と申します。インドネシアの{CITY}から参りました、{AGE}歳です。",
            reading = "はじめまして。{NAME}と　もうします。いんどねしあの　{CITY}から　まいりました、{AGE}さいです。",
            romaji = "Hajimemashite. {NAME} to moushimasu. Indoneshia no {CITY} kara mairimashita, {AGE}-sai desu.",
            id = "Salam kenal. Nama saya {NAME}, berasal dari {CITY}, Indonesia, berusia {AGE} tahun."
        ),
        PhraseVariant(
            jp = "はじめまして、{CITY}出身の{NAME}と申します。気軽に「{NICKNAME}」と呼んでいただけると嬉しいです。",
            reading = "はじめまして、{CITY}しゅっしんの　{NAME}と　もうします。きがるに　「{NICKNAME}」と　よんで　いただけると　うれしいです。",
            romaji = "Hajimemashite, {CITY} shusshin no {NAME} to moushimasu. Kigaru ni '{NICKNAME}' to yonde itadakeru to ureshii desu.",
            id = "Salam kenal, saya {NAME} dari {CITY}. Saya senang jika dipanggil '{NICKNAME}'."
        ),
        PhraseVariant(
            jp = "お忙しい中、面接の機会をいただきありがとうございます。インドネシアから参りました{NAME}、{AGE}歳です。",
            reading = "おいそがしいなか、めんせつの　きかいを　いただき　ありがとう　ございます。いんどねしあから　まいりました　{NAME}、{AGE}さいです。",
            romaji = "Oisogashii naka, mensetsu no kikai wo itadaki arigatou gozaimasu. Indoneshia kara mairimashita {NAME}, {AGE}-sai desu.",
            id = "Terima kasih atas kesempatan wawancara di tengah kesibukan Anda. Saya {NAME} dari Indonesia, {AGE} tahun."
        ),
        PhraseVariant(
            jp = "はじめまして。インドネシアの{CITY}より参りました、{NAME}と申します。年齢は{AGE}歳、「{NICKNAME}」と呼ばれています。",
            reading = "はじめまして。いんどねしあの　{CITY}より　まいりました、{NAME}と　もうします。ねんれいは　{AGE}さい、「{NICKNAME}」と　よばれています。",
            romaji = "Hajimemashite. Indoneshia no {CITY} yori mairimashita, {NAME} to moushimasu. Nenrei wa {AGE}-sai, '{NICKNAME}' to yobarete imasu.",
            id = "Salam kenal. Saya {NAME} dari {CITY}, Indonesia. Usia saya {AGE} tahun, biasa dipanggil '{NICKNAME}'."
        )
    )

    // 5 variasi sentuhan personal singkat yang natural, hangat & langsung memberi kesan (tanpa klise SMK/JFT)
    private val concisePersonalHooks = listOf(
        PhraseVariant(
            jp = "{BG_JP}。",
            reading = "{BG_READ}。",
            romaji = "{BG_ROM}.",
            id = "{BG_ID}."
        ),
        PhraseVariant(
            jp = "趣味は{HOBBY_JP}で、{BG_JP}。",
            reading = "しゅみは　{HOBBY_READ}で、{BG_READ}。",
            romaji = "Shumi wa {HOBBY_ROM} de, {BG_ROM}.",
            id = "Hobi saya {HOBBY_ID}. {BG_ID}."
        ),
        PhraseVariant(
            jp = "「{NICKNAME}」と呼んでいただけると嬉しいです。{BG_JP}。",
            reading = "「{NICKNAME}」と　よんで　いただけると　うれしいです。{BG_READ}。",
            romaji = "'{NICKNAME}' to yonde itadakeru to ureshii desu. {BG_ROM}.",
            id = "Saya senang jika dipanggil '{NICKNAME}'. {BG_ID}."
        ),
        PhraseVariant(
            jp = "普段は{HOBBY_JP}を楽しみながら、心と体のコンディションを整えています。",
            reading = "ふだんは　{HOBBY_READ}を　たのしみながら、こころと　からだの　こんでぃしょんを　ととのえています。",
            romaji = "Fudan wa {HOBBY_ROM} wo tanoshiminagara, kokoro to karada no kondishon wo totonoete imasu.",
            id = "Sehari-hari saya menikmati {HOBBY_ID} sambil menjaga kondisi fisik dan pikiran tetap prima."
        ),
        PhraseVariant(
            jp = "年齢は{AGE}歳です。{BG_JP}。",
            reading = "ねんれいは　{AGE}さいです。{BG_READ}。",
            romaji = "Nenrei wa {AGE}-sai desu. {BG_ROM}.",
            id = "Usia saya {AGE} tahun. {BG_ID}."
        )
    )

    // 5 variasi kesan mendalam & konkret per sektor SSW (6 bidang) — tanpa kalimat kaku "lulusan SMK / lulus JFT"
    private val sectorImpressionHooks: Map<String, List<PhraseVariant>> = mapOf(
        "SSW_KAIGO" to listOf(
            PhraseVariant(
                jp = "祖父母と過ごす中で、相手のペースに合わせて話を聞く大切さを学びました。利用者様が「今日も会えてよかった」と思える温かな介護を届けたいです。",
                reading = "そふぼと　すごすなかで、あいての　ぺーすに　あわせて　はなしを　きく　たいせつさを　まなびました。りようしゃさまが　「きょうも　あえてよかった」と　おもえる　あたたかな　かいごを　とどけたいです。",
                romaji = "Sofubo to sugosu naka de, aite no peesu ni awasete hanashi wo kiku taisetsusa wo manabimashita. Riyousha-sama ga 'kyou mo aete yokatta' to omoeru atataka na kaigo wo todoketai desu.",
                id = "Dari kebersamaan dengan kakek-nenek, saya belajar pentingnya mendengarkan sesuai ritme lawan bicara. Saya ingin menghadirkan perawatan hangat yang membuat lansia merasa senang bertemu saya setiap hari."
            ),
            PhraseVariant(
                jp = "私は相手の小さな表情の変化に気づくことが得意です。ご家族のように安心して頼っていただける存在を目指し、丁寧に寄り添います。",
                reading = "わたしは　あいての　ちいさな　ひょうじょうの　へんかに　きづくことが　とくいです。ごかぞくのように　あんしんして　たよって　いただける　そんざいを　めざし、ていねいに　よりそいます。",
                romaji = "Watashi wa aite no chiisana hyoujou no henka ni kidzuku koto ga tokui desu. Gokazoku no you ni anshin shite tayotte itadakeru sonzai wo mezashi, teinei ni yorisoimasu.",
                id = "Saya peka menangkap perubahan kecil pada ekspresi seseorang. Saya ingin mendampingi dengan tulus agar dipercaya layaknya keluarga sendiri."
            ),
            PhraseVariant(
                jp = "どんなに忙しい場面でも、優しい声かけと笑顔を絶やさないことが私の信念です。御施設で心を通わせるケアを実践し、長く貢献したいです。",
                reading = "どんなに　いそがしい　ばめんでも、やさしい　こえかけと　えがおを　たやさないことが　わたしの　しんねんです。ごしせつで　こころを　かよわせる　けあを　じっせんし、ながく　こうけんしたいです。",
                romaji = "Donna ni isogashii bamen demo, yasashii koekake to egao wo tayasanai koto ga watashi no shinnen desu. Goshisetsu de kokoro wo kayowaseru kea wo jissen shi, nagaku kouken shitai desu.",
                id = "Prinsip saya adalah tidak pernah kehilangan sapaan lembut dan senyum sesibuk apa pun keadaannya. Saya ingin mempraktikkan perawatan sepenuh hati dan mengabdi lama di fasilitas Anda."
            ),
            PhraseVariant(
                jp = "お年寄りの「ありがとう」の一言が、私の何よりの原動力です。日本の自立支援を先輩方から素直に学び、信頼されるスタッフになります。",
                reading = "おとしよりの　「ありがとう」の　ひとことが、わたしの　なによりの　げんどうりょくです。にほんの　じりつしえんを　せんぱいがたから　すなおに　まなび、しんらいされる　すたっふに　なります。",
                romaji = "Otoshiyori no 'arigatou' no hitokoto ga, watashi no nani yori no gendouryoku desu. Nihon no jiritsu shien wo senpaigata kara sunao ni manabi, shinrai sareru sutaffu ni narimasu.",
                id = "Ucapan 'terima kasih' dari para lansia adalah penyemangat terbesar bagi saya. Saya siap belajar teknik kemandirian Jepang dari para senior agar menjadi staf yang dipercaya."
            ),
            PhraseVariant(
                jp = "急かさず落ち着いて寄り添う姿勢を大切にしています。利用者様の尊厳と笑顔を守りながら、チームの輪を広げる存在になりたいです。",
                reading = "せかさず　おちついて　よりそう　しせいを　たいせつに　しています。りようしゃさまの　そんげんと　えがおを　まもりながら、ちーむの　わを　ひろげる　そんざいに　なりたいです。",
                romaji = "Sekasazu ochitsuite yorisou shisei wo taisetsu ni shite imasu. Riyousha-sama no songen to egao wo mamorinagara, chiimu no wa wo hirogeru sonzai ni naritai desu.",
                id = "Saya selalu mendampingi dengan tenang tanpa tergesa-gesa. Sambil menjaga martabat dan senyum para lansia, saya ingin menjadi penguat kekompakan tim."
            )
        ),
        "SSW_FOOD_PROC" to listOf(
            PhraseVariant(
                jp = "「自分の家族に食べさせたい品質」を意識して作業することが私のこだわりです。衛生と確認を徹底し、御社の信頼を守ります。",
                reading = "「じぶんの　かぞくに　たべさせたい　ひんしつ」を　いしきして　さぎょうすることが　わたしの　こだわりです。えいせいと　かくにんを　てっていし、おんしゃの　しんらいを　まもります。",
                romaji = "'Jibun no kazoku ni tabesasetai hinshitsu' wo ishiki shite sagyou suru koto ga watashi no kodawari desu. Eisei to kakunin wo tettei shi, onsha no shinrai wo mamorimasu.",
                id = "Standar pribadi saya adalah mengolah setiap produk seolah untuk keluarga sendiri. Dengan menjaga sanitasi dan pengecekan ketat, saya ingin melindungi kepercayaan pelanggan pada perusahaan Anda."
            ),
            PhraseVariant(
                jp = "私は手先の丁寧さと、小さな違和感を見逃さない観察力に自信があります。異物混入ゼロを目指して、毎日誠実にラインを支えます。",
                reading = "わたしは　てさきの　ていねいさと、ちいさな　いわかんを　みのがさない　かんさつりょくに　じしんが　あります。いぶつこんにゅう　ぜろを　めざして、まいにち　せいじつに　らいんを　ささえます。",
                romaji = "Watashi wa tesaki no teineisa to, chiisana iwakan wo minogasanai kansatsuryoku ni jishin ga arimasu. Ibutsu konnyuu zero wo mezashite, mainichi seijitsu ni rain wo sasaemasu.",
                id = "Saya percaya diri pada kerapian kerja tangan dan kejelian menangkap detail kecil. Demi target nol kontaminasi benda asing, saya siap menopang lini produksi Anda dengan tulus."
            ),
            PhraseVariant(
                jp = "整理整頓された清潔な環境で、テンポよく正確に動くことが大好きです。日本の食の安全を支える一員として、一日も早く戦力になります。",
                reading = "せいりせいとんされた　せいけつな　かんきょうで、てんぽよく　せいかくに　うごくことが　だいすきです。にほんの　しょくの　あんぜんを　ささえる　いちいんとして、いちにちも　はやく　せんりょくに　なります。",
                romaji = "Seiri seiton sareta seiketsu na kankyou de, tenpo yoku seikaku ni ugoku koto ga daisuki desu. Nihon no shoku no anzen wo sasaeru ichiin to shite, ichinichi mo hayaku senryoku ni narimasu.",
                id = "Saya sangat menikmati bekerja ritmis dan akurat di lingkungan bersih yang tertata rapi. Sebagai bagian dari penjaga keamanan pangan Jepang, saya siap cepat menjadi tenaga andalan."
            ),
            PhraseVariant(
                jp = "見えない工程ほど手を抜かない姿勢を心がけています。手洗いと5Sを当たり前に続け、安心して笑顔で食べてもらえる食品を届けたいです。",
                reading = "みえない　こうていほど　てをぬかない　しせいを　こころがけています。てあらいと　5Sを　あたりまえに　つづけ、あんしんして　えがおで　たべて　もらえる　しょくひんを　とどけたいです。",
                romaji = "Mienai koutei hodo te wo nukanai shisei wo kokorogakete imasu. Tearai to 5S wo atarimae ni tsudzuke, anshin shite egao de tabete moraeru shokuhin wo todoketai desu.",
                id = "Justru pada proses yang tak terlihat pelanggan, saya menjaga integritas tanpa mengambil jalan pintas. Dengan konsisten menjaga cuci tangan dan 5S, saya ingin menghadirkan makanan yang dinikmati dengan tenang."
            ),
            PhraseVariant(
                jp = "繰り返しの作業でも集中力を切らさず、スピードと正確さを両立できます。仲間と声を掛け合いながら、安全で美しい工場づくりに貢献します。",
                reading = "くりかえしの　さぎょうでも　しゅうちゅうりょくを　きらさず、すぴーどと　せいかくさを　りょうりつできます。なかまと　こえを　かけあいながら、あんぜんで　うつくしい　こうじょうづくりに　こうけんします。",
                romaji = "Kurikaeshi no sagyou demo shuuchuuryoku wo kirasazu, supiido to seikakusa wo ryouritsu dekimasu. Nakama to koe wo kakeainagara, anzen de utsukushii koujoudzukuri ni kouken shimasu.",
                id = "Bahkan pada pekerjaan berulang, saya mampu menjaga fokus tinggi serta menyeimbangkan kecepatan dan ketelitian. Sambil saling mengingatkan dengan rekan, saya ingin ikut membangun pabrik yang aman dan rapi."
            )
        ),
        "SSW_FOOD" to listOf(
            PhraseVariant(
                jp = "「お客様の笑顔を見ると自分まで嬉しくなる」ことが私の原動力です。温かい挨拶と丁寧な一皿で、また来たいと思えるお店づくりに貢献します。",
                reading = "「おきゃくさまの　えがおを　みると　じぶんまで　うれしくなる」ことが　わたしの　げんどうりょくです。あたたかい　あいさつと　ていねいな　ひとさらで、またきたいと　おもえる　おみせづくりに　こうけんします。",
                romaji = "'Okyakusama no egao wo miru to jibun made ureshiku naru' koto ga watashi no gendouryoku desu. Atatakai aisatsu to teinei na hitosara de, mata kitai to omoeru omisedzukuri ni kouken shimasu.",
                id = "Melihat tamu tersenyum selalu membuat saya ikut bahagia. Melalui sapaan hangat dan sajian teliti, saya ingin membuat tamu ingin datang kembali."
            ),
            PhraseVariant(
                jp = "ピークタイムの忙しさの中でも慌てず、今チームに必要な動きを先読みできます。清潔な厨房と元気な声で、お店の活気を支えたいです。",
                reading = "ぴーくたいむの　いそがしさの　なかでも　あわてず、いま　ちーむに　ひつような　うごきを　さきよみできます。せいけつな　ちゅうぼうと　げんきな　こえで、おみせの　かっきを　ささえたいです。",
                romaji = "Piikutaimu no isogashisa no naka demo awatezu, ima chiimu ni hitsuyou na ugoki wo sakiyomi dekimasu. Seiketsu na chuubou to genki na koe de, omise no kakki wo sasaetai desu.",
                id = "Di tengah jam sibuk sekalipun, saya tetap tenang dan peka membaca bantuan apa yang dibutuhkan tim. Dengan dapur bersih dan suara penuh semangat, saya ingin menghidupkan suasana restoran Anda."
            ),
            PhraseVariant(
                jp = "料理の仕込みも接客も、一手間を惜しまないのが私の強みです。日本の心のこもったおもてなしを学び、お客様に心地よい時間を届けます。",
                reading = "りょうりの　しこみも　せっきゃくも、ひとてまを　おしまないのが　わたしの　つよみです。にほんの　こころの　こもった　おもてなしを　まなび、おきゃくさまに　ここちよい　じかんを　とどけます。",
                romaji = "Ryouri no shikomi mo sekkyaku mo, hitotema wo oshimanai no ga watashi no tsuyomi desu. Nihon no kokoro no komotta omotenashi wo manabi, okyakusama ni kokochiyoi jikan wo todokemasu.",
                id = "Baik saat persiapan dapur maupun melayani tamu, saya tidak pernah mengabaikan detail kecil. Saya ingin mempelajari Omotenashi Jepang dan menghadirkan waktu makan yang menyenangkan."
            ),
            PhraseVariant(
                jp = "相手の目を見て明るく挨拶することを大切にしています。衛生管理とスピードを両立させ、お客様にも仲間にも頼られるスタッフになります。",
                reading = "あいての　めをみて　あかるく　あいさつすることを　たいせつに　しています。えいせいかんりと　すぴーどを　りょうりつさせ、おきゃくさまにも　なかまにも　たよられる　すたっふに　なります。",
                romaji = "Aite no me wo mite akaruku aisatsu suru koto wo taisetsu ni shite imasu. Eisei kanri to supiido wo ryouritsu sase, okyakusama ni mo nakama ni mo tayorareru sutaffu ni narimasu.",
                id = "Saya selalu menyapa dengan ceria sambil menatap mata lawan bicara. Dengan memadukan sanitasi dan kecepatan, saya ingin menjadi staf yang diandalkan tamu maupun rekan kerja."
            ),
            PhraseVariant(
                jp = "「小さな気配りが大きな満足を生む」と信じています。笑顔を絶やさず、日本の飲食店のプロ意識を吸収して長く活躍したいです。",
                reading = "「ちいさな　きくばりが　おおきな　まんぞくを　うむ」と　しんじています。えがおを　たやさず、にほんの　いんしょくてんの　ぷろいしきを　きゅうしゅうして　ながく　かつやくしたいです。",
                romaji = "'Chiisana kikubari ga ookina manzoku wo umu' to shinjite imasu. Egao wo tayasazu, Nihon no inshokuten no puro ishiki wo kyuushuu shite nagaku katsuyaku shitai desu.",
                id = "Saya percaya perhatian kecil melahirkan kepuasan besar. Dengan senyum yang tak pernah pudar, saya ingin menyerap profesionalisme kuliner Jepang dan berkarier jangka panjang."
            )
        ),
        "SSW_AGRI" to listOf(
            PhraseVariant(
                jp = "朝の澄んだ空気の中で体を動かし、作物が少しずつ育つ姿を見るのが大好きです。愛情と責任を持って、御社の美味しい農作物を育てたいです。",
                reading = "あさの　すんだ　くうきの　なかで　からだを　うごかし、さくもつが　すこしずつ　そだつ　すがたを　みるのが　だいすきです。あいじょうと　せきにんを　もって、おんしゃの　おいしい　のうさくもつを　そだてたいです。",
                romaji = "Asa no sunda kuuki no naka de karada wo ugokashi, sakumotsu ga sukoshi zutsu sodatsu sugata wo miru no ga daisuki desu. Aijou to sekinin wo motte, onsha no oishii nousakumotsu wo sodatetai desu.",
                id = "Saya senang bergerak di udara pagi yang segar dan melihat tanaman tumbuh sedikit demi sedikit. Dengan kepedulian dan tanggung jawab, saya ingin ikut menumbuhkan hasil panen terbaik Anda."
            ),
            PhraseVariant(
                jp = "地道な作業を毎日コツコツ続けられる忍耐強さが私の強みです。日本の丁寧な栽培技術を現場で吸収し、収穫の喜びを皆様と分かち合いたいです。",
                reading = "じみちな　さぎょうを　まいにち　こつこつ　つづけられる　にんたいづよさが　わたしの　つよみです。にほんの　ていねいな　さいばいぎじゅつを　げんばで　きゅうしゅうし、しゅうかくの　よろこびを　みなさまと　わかちあいたいです。",
                romaji = "Jimichi na sagyou wo mainichi kotsukotsu tsudzukerareru nintaizuyosa ga watashi no tsuyomi desu. Nihon no teinei na saibai gijutsu wo genba de kyuushuu shi, shuukaku no yorokobi wo minasama to wakachiaitai desu.",
                id = "Ketekunan menjalani pekerjaan lapangan setiap hari adalah kekuatan saya. Saya ingin menyerap teknik budidaya presisi Jepang dan berbagi kebahagiaan panen bersama Anda."
            ),
            PhraseVariant(
                jp = "早起きと健康な体には自信があり、自然豊かな環境で落ち着いて働くことが理想です。作物を傷つけない丁寧な手作業で、農場の力になります。",
                reading = "はやおきと　けんこうな　からだには　じしんが　あり、しぜんゆたかな　かんきょうで　おちついて　はたらくことが　りそうです。さくもつを　きずつけない　ていねいな　てさぎょうで、のうじょうの　ちからに　なります。",
                romaji = "Hayaoki to kenkou na karada ni wa jishin ga ari, shizen yutaka na kankyou de ochitsuite hataraku koto ga risou desu. Sakumotsu wo kizutsukenai teinei na tesagyou de, noujou no chikara ni narimasu.",
                id = "Saya terbiasa bangun pagi dengan tubuh bugar dan menyukai ketenangan bekerja dekat alam. Dengan penanganan panen yang halus tanpa merusak tanaman, saya siap menjadi kekuatan kebun Anda."
            ),
            PhraseVariant(
                jp = "「良い作物は毎日の小さな気づきから生まれる」と考えています。葉や土の変化に気づいたらすぐ共有し、誠実に現場を支えます。",
                reading = "「よい　さくもつは　まいにちの　ちいさな　きづきから　うまれる」と　かんがえています。はや　つちの　へんかに　きづいたら　すぐ　きょうゆうし、せいじつに　げんばを　ささえます。",
                romaji = "'Yoi sakumotsu wa mainichi no chiisana kidzuki kara umareru' to kangaete imasu. Ha ya tsuchi no henka ni kidzuitara sugu kyouyuu shi, seijitsu ni genba wo sasaemasu.",
                id = "Saya percaya panen unggul lahir dari kepekaan kecil setiap hari. Jika melihat perubahan pada daun atau tanah, saya segera melapor dan merawat lahan dengan tulus."
            ),
            PhraseVariant(
                jp = "暑さや寒さにも負けず、笑顔で最後までやり抜く粘り強さがあります。地域の皆様とも温かい関係を築きながら、長く農場に貢献したいです。",
                reading = "あつさや　さむさにも　まけず、えがおで　さいごまで　やりぬく　ねばりづよさが　あります。ちいきの　みなさまとも　あたたかい　かんけいを　きずきながら、ながく　のうじょうに　こうけんしたいです。",
                romaji = "Atsusa ya samusa ni mo makezu, egao de saigo made yarinuku nebarizuyosa ga arimasu. Chiiki no minasama to mo atatakai kankei wo kidzukinagara, nagaku noujou ni kouken shitai desu.",
                id = "Saya ulet menghadapi panas maupun dingin serta menuntaskan pekerjaan dengan senyum. Sambil menjalin hubungan hangat dengan lingkungan sekitar, saya ingin berkontribusi lama di kebun Anda."
            )
        ),
        "SSW_TECH" to listOf(
            PhraseVariant(
                jp = "「一ミリのズレも見逃さない丁寧さ」を大切にしています。安全確認と指差し呼称を徹底し、日本の誇りあるものづくりに力を尽くします。",
                reading = "「いちみりの　ずれも　みのがさない　ていねいさ」を　たいせつに　しています。あんぜんかくにんと　ゆびさしこしょうを　てっていし、にほんの　ほこりある　ものづくりに　ちからを　つくします。",
                romaji = "'Ichi miri no zure mo minogasanai teineisa' wo taisetsu ni shite imasu. Anzen kakunin to yubisashi koshou wo tettei shi, Nihon no hokori aru monodzukuri ni chikara wo tsukushimasu.",
                id = "Saya menjunjung ketelitian yang tidak melewatkan selisih sekecil apa pun. Dengan keselamatan dan pengecekan tunjuk-sebut, saya siap mengerahkan kemampuan terbaik pada manufaktur Jepang."
            ),
            PhraseVariant(
                jp = "道具を定位置に戻し、作業前後に必ず確認する習慣が身についています。小さな異常もすぐ報告し、ミスゼロの現場づくりに貢献します。",
                reading = "どうぐを　ていいちに　もどし、さぎょうぜんごに　かならず　かくにんする　しゅうかんが　みについています。ちいさな　いじょうも　すぐ　ほうこくし、みすぜろの　げんばづくりに　こうけんします。",
                romaji = "Dougu wo teiichi ni modoshi, sagyou zengo ni kanarazu kakunin suru shuukan ga mi ni tsuite imasu. Chiisana ijou mo sugu houkoku shi, misu zero no genbadzukuri ni kouken shimasu.",
                id = "Saya terbiasa mengembalikan alat ke tempatnya dan mengecek sebelum serta sesudah kerja. Sekecil apa pun kejanggalan langsung saya laporkan demi target nol kesalahan."
            ),
            PhraseVariant(
                jp = "細かい手作業に没頭する時間が好きで、高い集中力を保てます。「もっと良くするには」と改善を意識しながら、長く御社で成長したいです。",
                reading = "こまかい　てさぎょうに　ぼっとうする　じかんが　すきで、たかい　しゅうちゅうりょくを　たもてます。「もっと　よくするには」と　かいぜんを　いしきしながら、ながく　おんしゃで　せいちょうしたいです。",
                romaji = "Komakai tesagyou ni bottou suru jikan ga suki de, takai shuuchuuryoku wo tamotemasu. 'Motto yoku suru ni wa' to kaizen wo ishiki shinagara, nagaku onsha de seichou shitai desu.",
                id = "Saya menikmati fokus tinggi dalam pekerjaan presisi. Sambil membawa semangat perbaikan (Kaizen), saya ingin berkembang jangka panjang bersama perusahaan Anda."
            ),
            PhraseVariant(
                jp = "ルールを守る誠実さと、仲間の安全まで気にかけるチームワークが強みです。日本の確かな技術を吸収し、信頼される作り手を目指します。",
                reading = "るーるを　まもる　せいじつさと、なかまの　あんぜんまで　きにかける　ちーむわーくが　つよみです。にほんの　たしかな　ぎじゅつを　きゅうしゅうし、しんらいされる　つくりてを　めざします。",
                romaji = "Ruuru wo mamoru seijitsusa to, nakama no anzen made ki ni kakeru chiimuwaaku ga tsuyomi desu. Nihon no tashika na gijutsu wo kyuushuu shi, shinrai sareru tsukurite wo mezashimasu.",
                id = "Kejujuran mematuhi SOP dan kepedulian pada keselamatan rekan kerja adalah kekuatan saya. Saya ingin menyerap teknologi manufaktur Jepang dan menjadi operator yang dipercaya."
            ),
            PhraseVariant(
                jp = "「品質は自分の手から生まれる」という誇りを持って仕事に向き合います。5Sと報連相を徹底し、安定した生産ラインを支えたいです。",
                reading = "「ひんしつは　じぶんの　てから　うまれる」という　ほこりを　もって　しごとに　むきあいます。5Sと　ほうれんそうを　てっていし、あんていした　せいさんらいんを　ささえたいです。",
                romaji = "'Hinshitsu wa jibun no te kara umareru' to iu hokori wo motte shigoto ni mukiaimasu. 5S to hourensou wo tettei shi, antei shita seisan rain wo sasaetai desu.",
                id = "Saya bekerja dengan rasa bangga bahwa mutu produk lahir dari tangan saya sendiri. Dengan 5S dan Ho-Ren-So yang konsisten, saya ingin menopang stabilitas lini produksi Anda."
            )
        ),
        "SSW_HOTEL" to listOf(
            PhraseVariant(
                jp = "旅の疲れをふっと和らげるような、穏やかな笑顔と丁寧な言葉遣いが私の強みです。お客様に「また泊まりたい」と思っていただける滞在を届けたいです。",
                reading = "たびの　つかれを　ふっと　やわらげるような、おだやかな　えがおと　ていねいな　ことばづかいが　わたしの　つよみです。おきゃくさまに　「また　とまりたい」と　おもって　いただける　たいざいを　とどけたいです。",
                romaji = "Tabi no tsukare wo futto yawarageru you na, odayaka na egao to teinei na kotobadzukai ga watashi no tsuyomi desu. Okyakusama ni 'mata tomaritai' to omotte itadakeru taizai wo todoketai desu.",
                id = "Senyum tenang dan tutur kata halus yang mampu meredakan lelah perjalanan adalah kelebihan saya. Saya ingin menciptakan pengalaman menginap yang membuat tamu ingin kembali lagi."
            ),
            PhraseVariant(
                jp = "言われる前に相手の気持ちに気づき、さりげなく手を差し伸べることが好きです。フロントでも客室でも、日本の心あるおもてなしを体現したいです。",
                reading = "いわれるまえに　あいての　きもちに　きづき、さりげなく　てを　さしのべることが　すきです。ふろんとでも　きゃくしつでも、にほんの　こころある　おもてなしを　たいげんしたいです。",
                romaji = "Iwareru mae ni aite no kimochi ni kidzuki, sarigenaku te wo sashinoberu koto ga suki desu. Furonto demo kyakushitsu demo, Nihon no kokoro aru omotenashi wo taigen shitai desu.",
                id = "Saya senang membaca kebutuhan orang lain sebelum diminta dan membantu secara halus. Baik di front desk maupun housekeeping, saya ingin mewujudkan Omotenashi Jepang sepenuh hati."
            ),
            PhraseVariant(
                jp = "清潔で心地よい空間を整えることに大きなやりがいを感じます。細かな所作や確認を大切にし、ホテルの品格と信頼を高める存在になりたいです。",
                reading = "せいけつで　ここちよい　くうかんを　ととのえることに　おおきな　やりがいを　かんじます。こまかな　しょさや　かくにんを　たいせつにし、ほてるの　ひんかくと　しんらいを　たかめる　そんざいに　なりたいです。",
                romaji = "Seiketsu de kokochiyoi kuukan wo totonoeru koto ni ookina yarigai wo kanjimasu. Komaka na shosa ya kakunin wo taisetsu ni shi, hoteru no hinkaku to shinrai wo takameru sonzai ni naritai desu.",
                id = "Saya merasakan kepuasan mendalam saat menyiapkan ruangan yang bersih dan nyaman. Dengan menjaga sikap rapi dan ketelitian, saya ingin meningkatkan wibawa dan kepercayaan hotel Anda."
            ),
            PhraseVariant(
                jp = "国内外のお客様と心を通わせる接客に魅力を感じています。語学と礼儀を日々磨き、笑顔で「いらっしゃいませ」とお迎えできるスタッフを目指します。",
                reading = "こくないがいの　おきゃくさまと　こころを　かよわせる　せっきゃくに　みりょくを　かんじています。ごがくと　れいぎを　ひびみがき、えがおで　「いらっしゃいませ」と　おむかえできる　すたっふを　めざします。",
                romaji = "Kokunaigai no okyakusama to kokoro wo kayowaseru sekkyaku ni miryoku wo kanjite imasu. Gogaku to reigi wo hibi migaki, egao de 'irasshaimase' to omukae dekiru sutaffu wo mezashimasu.",
                id = "Saya mencintai pelayanan yang hangat kepada tamu lokal maupun mancanegara. Dengan terus mengasah bahasa dan etiket, saya ingin menyambut setiap tamu dengan senyum terbaik."
            ),
            PhraseVariant(
                jp = "「一度きりの滞在を最高の思い出にする」気持ちでお客様に向き合います。チームの皆様と連携し、温かく美しいサービスを届けます。",
                reading = "「いちどきりの　たいざいを　さいこうの　おもいでにする」きもちで　おきゃくさまに　むきあいます。ちーむの　みなさまと　れんけいし、あたたかく　うつくしい　さーびすを　とどけます。",
                romaji = "'Ichidokiri no taizai wo saikou no omoide ni suru' kimochi de okyakusama ni mukiaimasu. Chiimu no minasama to renkei shi, atatakaku utsukushii saabisu wo todokemasu.",
                id = "Saya melayani dengan semangat menjadikan setiap kunjungan sebagai kenangan terbaik. Bersama tim hotel, saya siap menghadirkan pelayanan yang hangat dan berkelas."
            )
        )
    )

    // 6 variasi penutup Jikoshoukai yang sopan & meyakinkan
    private val introClosings = listOf(
        PhraseVariant(
            jp = "本日はよろしくお願いいたします。",
            reading = "ほんじつは　よろしく　おねがいいたします。",
            romaji = "Honjitsu wa yoroshiku onegai itashimasu.",
            id = "Mohon bimbingannya hari ini."
        ),
        PhraseVariant(
            jp = "精一杯頑張りますので、よろしくお願いいたします。",
            reading = "せいいっぱい　がんばりますので、よろしく　おねがいいたします。",
            romaji = "Seiippai ganbarimasu node, yoroshiku onegai itashimasu.",
            id = "Saya akan berusaha semaksimal mungkin, mohon bimbingannya."
        ),
        PhraseVariant(
            jp = "御社のお役に立てるよう全力で努力いたします。よろしくお願いいたします。",
            reading = "おんしゃの　おやくに　たてるよう　ぜんりょくで　どりょくいたします。よろしく　おねがいいたします。",
            romaji = "Onsha no oyaku ni tateru you zenryoku de doryoku itashimasu. Yoroshiku onegai itashimasu.",
            id = "Saya akan berupaya penuh agar bermanfaat bagi perusahaan Anda. Mohon bimbingannya."
        ),
        PhraseVariant(
            jp = "ぜひ御社で活躍したいと思っております。本日はよろしくお願いいたします。",
            reading = "ぜひ　おんしゃで　かつやくしたいと　おもっております。ほんじつは　よろしく　おねがいいたします。",
            romaji = "Zehi onsha de katsuyaku shitai to omotte orimasu. Honjitsu wa yoroshiku onegai itashimasu.",
            id = "Saya sangat berharap dapat berkontribusi di perusahaan Anda. Mohon bimbingannya hari ini."
        ),
        PhraseVariant(
            jp = "一生懸命学び、成長してまいります。どうぞよろしくお願いいたします。",
            reading = "いっしょうけんめい　まなび、せいちょうして　まいります。どうぞ　よろしく　おねがいいたします。",
            romaji = "Isshoukenmei manabi, seichou shite mairimasu. Douzo yoroshiku onegai itashimasu.",
            id = "Saya akan belajar sungguh-sungguh dan terus berkembang. Mohon bimbingannya."
        ),
        PhraseVariant(
            jp = "素直な気持ちで誠実に取り組みます。よろしくお願いいたします。",
            reading = "すなおな　きもちで　せいじつに　とりくみます。よろしく　おねがいいたします。",
            romaji = "Sunao na kimochi de seijitsu ni torikumimasu. Yoroshiku onegai itashimasu.",
            id = "Saya akan bekerja dengan hati terbuka dan tulus. Mohon bimbingannya."
        )
    )

    // 5 variasi jawaban Hobi yang ringkas & berkesan (2 kalimat)
    private val hobbyAnswerVariants = listOf(
        PhraseVariant(
            jp = "趣味は{HOBBY_JP}です。休日は{HOBBY_JP}でリフレッシュしながら、次の仕事に向けて体調を整えています。",
            reading = "しゅみは　{HOBBY_READ}です。きゅうじつは　{HOBBY_READ}で　りふれっしゅ　しながら、つぎの　しごとに　むけて　たいちょうを　ととのえています。",
            romaji = "Shumi wa {HOBBY_ROM} desu. Kyuujitsu wa {HOBBY_ROM} de rifuresshu shinagara, tsugi no shigoto ni mukete taichou wo totonoete imasu.",
            id = "Hobi saya {HOBBY_ID}. Di hari libur saya menyegarkan pikiran sambil menjaga kebugaran untuk kerja berikutnya."
        ),
        PhraseVariant(
            jp = "私は{HOBBY_JP}が好きです。休みの日はゆっくり気分転換をして、日本語の復習も少しずつ続けています。",
            reading = "わたしは　{HOBBY_READ}が　すきです。やすみのひは　ゆっくり　きぶんてんかんをして、にほんごの　ふくしゅうも　すこしずつ　つづけています。",
            romaji = "Watashi wa {HOBBY_ROM} ga suki desu. Yasumi no hi wa yukkuri kibun tenkan wo shite, Nihongo no fukushuu mo sukoshi zutsu tsudzukete imasu.",
            id = "Saya senang {HOBBY_ID}. Saat libur saya melepas penat sekaligus mengulang sedikit demi sedikit bahasa Jepang."
        ),
        PhraseVariant(
            jp = "休日はよく{HOBBY_JP}を楽しんでいます。ストレスをためず、いつも元気に仕事へ臨めるよう心がけています。",
            reading = "きゅうじつは　よく　{HOBBY_READ}を　たのしんでいます。すとれすを　ためず、いつも　げんきに　しごとへ　のぞめるよう　こころがけています。",
            romaji = "Kyuujitsu wa yoku {HOBBY_ROM} wo tanoshinde imasu. Sutoresu wo tamezu, itsumo genki ni shigoto e nozomeru you kokorogakete imasu.",
            id = "Saat libur saya sering menikmati {HOBBY_ID}. Saya menjaga agar tidak stres sehingga selalu bugar saat bekerja."
        ),
        PhraseVariant(
            jp = "趣味は{HOBBY_JP}です。部屋の掃除や自炊を済ませたあと、自分の時間を楽しんでメリハリをつけています。",
            reading = "しゅみは　{HOBBY_READ}です。へやの　そうじや　じすいを　すませたあと、じぶんの　じかんを　たのしんで　めりはりを　つけています。",
            romaji = "Shumi wa {HOBBY_ROM} desu. Heya no souji ya jisui wo sumaseta ato, jibun no jikan wo tanoshinde merihari wo tsukete imasu.",
            id = "Hobi saya {HOBBY_ID}. Setelah beres-beres kamar dan memasak sendiri, saya menikmati waktu luang agar hidup seimbang."
        ),
        PhraseVariant(
            jp = "一番の楽しみは{HOBBY_JP}です。心と体をリセットして、毎日笑顔で出勤できるようにしています。",
            reading = "いちばんの　たのしみは　{HOBBY_READ}です。こころと　からだを　りせっとして、まいにち　えがおで　しゅっきん　できるように　しています。",
            romaji = "Ichiban no tanoshimi wa {HOBBY_ROM} desu. Kokoro to karada wo risetto shite, mainichi egao de shukkin dekiru you ni shite imasu.",
            id = "Kegemaran utama saya adalah {HOBBY_ID}. Saya menyegarkan pikiran dan fisik agar bisa masuk kerja dengan senyum setiap hari."
        )
    )

    // 5 variasi jawaban Target 5 Tahun & Gaji yang ringkas, jujur & meyakinkan
    private val goalAnswerVariants = listOf(
        PhraseVariant(
            jp = "まず御社で5年間しっかり働き、専門スキルと日本語力を伸ばしたいです。給料は大切に貯金し、家族への仕送りに使います。",
            reading = "まず　おんしゃで　ごねんかん　しっかり　はたらき、せんもんすきる　と　にほんごりょくを　のばしたいです。きゅうりょうは　たいせつに　ちょきんし、かぞくへの　しおくりに　つかいます。",
            romaji = "Mazu onsha de gonenkan shikkari hataraki, senmon sukiru to Nihongoryoku wo nobashitai desu. Kyuuryou wa taisetsu ni chokin shi, kazoku e no shiokuri ni tsukaimasu.",
            id = "Pertama saya ingin bekerja tekun 5 tahun di perusahaan Anda untuk meningkatkan keahlian dan bahasa Jepang. Gaji akan saya tabung dan kirimkan untuk membantu keluarga."
        ),
        PhraseVariant(
            jp = "少なくとも5年間、長く安定して貢献したいと考えております。いただいた給料は両親を支えるためと将来の貯蓄に充てたいです。",
            reading = "すくなくとも　ごねんかん、ながく　あんていして　こうけんしたいと　かんがえて　おります。いただいた　きゅうりょうは　りょうしんを　ささえるためと　しょうらいの　ちょちくに　あてたいです。",
            romaji = "Sukunakutomo gonenkan, nagaku antei shite kouken shitai to kangaete orimasu. Itadaita kyuuryou wa ryoushin wo sasaeru tame to shourai no chochiku ni atetai desu.",
            id = "Saya berencana berkontribusi stabil minimal 5 tahun. Gaji yang saya terima akan saya gunakan untuk mendukung orang tua dan tabungan masa depan."
        ),
        PhraseVariant(
            jp = "特定技能の5年間を全力でやり切り、現場で頼られる存在になりたいです。給料は生活費を除き、計画的に貯金して家族を助けたいです。",
            reading = "とくていぎのうの　ごねんかんを　ぜんりょくで　やりきり、げんばで　たよられる　そんざいに　なりたいです。きゅうりょうは　せいかつひを　のぞき、けいかくてきに　ちょきんして　かぞくを　たすけたいです。",
            romaji = "Tokutei ginou no gonenkan wo zenryoku de yarikiri, genba de tayorareru sonzai ni naritai desu. Kyuuryou wa seikatsuhi wo nozoki, keikakuteki ni chokin shite kazoku wo tasuketai desu.",
            id = "Saya ingin menuntaskan 5 tahun SSW dengan sepenuh hati dan menjadi pekerja yang diandalkan. Sisa gaji setelah biaya hidup akan saya tabung terencana untuk keluarga."
        ),
        PhraseVariant(
            jp = "御社で5年間じっくり技術を学び、可能であればその先も活躍したいです。給料は親孝行と自分の将来設計のために大切に使います。",
            reading = "おんしゃで　ごねんかん　じっくり　ぎじゅつを　まなび、かのうであれば　そのさきも　かつやくしたいです。きゅうりょうは　おやこうこうと　じぶんの　しょうらいせっけいの　ために　たいせつに　つかいます。",
            romaji = "Onsha de gonenkan jikkuri gijutsu wo manabi, kanou de areba sono saki mo katsuyaku shitai desu. Kyuuryou wa oyakoukou to jibun no shourai sekkei no tame ni taisetsu ni tsukaimasu.",
            id = "Saya ingin mendalami keterampilan selama 5 tahun di perusahaan Anda dan bila memungkinkan lebih lama. Gaji akan saya pakai berbakti ke orang tua dan rencana masa depan."
        ),
        PhraseVariant(
            jp = "5年間しっかり勤め上げ、JLPT N2や上位スキルにも挑戦したいです。給料は無駄遣いせず貯金し、家族の暮らしを豊かにしたいです。",
            reading = "ごねんかん　しっかり　つとめあげ、JLPT N2や　じょういすきるにも　ちょうせんしたいです。きゅうりょうは　むだづかいせず　ちょきんし、かぞくの　くらしを　ゆたかに　したいです。",
            romaji = "Gonenkan shikkari tsutomeage, JLPT N2 ya joui sukiru ni mo chousen shitai desu. Kyuuryou wa mudadzukai sezu chokin shi, kazoku no kurashi wo yutaka ni shitai desu.",
            id = "Saya berkomitmen bekerja penuh 5 tahun sekaligus menargetkan JLPT N2 dan keahlian lebih tinggi. Gaji akan saya tabung hemat untuk kesejahteraan keluarga."
        )
    )

    // Pool Gyaku-Shitsumon universal bernilai kesan tinggi (digabung dengan pertanyaan khusus sektor)
    private val universalReverseQuestions = listOf(
        PhraseVariant(
            jp = "入社までに、現場でよく使う言葉や準備しておくべきことはありますか。",
            reading = "にゅうしゃまでに、げんばで　よくつかう　ことばや　じゅんびして　おくべき　ことは　ありますか。",
            romaji = "Nyuusha made ni, genba de yoku tsukau kotoba ya junbi shite okubeki koto wa arimasu ka.",
            id = "Sebelum masuk kerja, apakah ada istilah lapangan yang sering dipakai atau hal yang sebaiknya saya siapkan?"
        ),
        PhraseVariant(
            jp = "職場で活躍している先輩スタッフの方に共通する特徴を教えていただけますか。",
            reading = "しょくばで　かつやくしている　せんぱいすたっふの　かたに　きょうつうする　とくちょうを　おしえて　いただけますか。",
            romaji = "Shokuba de katsuyaku shite iru senpai sutaffu no kata ni kyoutsuu suru tokuchou wo oshiete itadakemasu ka.",
            id = "Bolehkah saya tahu ciri atau kebiasaan staf senior yang sukses dan diandalkan di tempat kerja Anda?"
        ),
        PhraseVariant(
            jp = "新人が一日も早く仕事を覚えるために、特に意識すべきポイントは何でしょうか。",
            reading = "しんじんが　いちにちも　はやく　しごとを　おぼえるために、とくに　いしきすべき　ぽいんとは　なんでしょうか。",
            romaji = "Shinjin ga ichinichi mo hayaku shigoto wo oboeru tame ni, toku ni ishiki subeki pointo wa nan deshou ka.",
            id = "Agar pekerja baru cepat menguasai pekerjaan, poin apa yang paling penting untuk diperhatikan?"
        ),
        PhraseVariant(
            jp = "実際に働き始めたあとの一日の流れを簡単に教えていただけますでしょうか。",
            reading = "じっさいに　はたらきはじめた　あとの　いちにちの　ながれを　かんたんに　おしえて　いただけますでしょうか。",
            romaji = "Jissai ni hataraki hajimeta ato no ichinichi no nagare wo kantan ni oshiete itadakemasu deshou ka.",
            id = "Bolehkah saya mengetahui gambaran singkat alur kerja satu hari setelah mulai bekerja?"
        )
    )

    // 6 variasi Salam Penutup + Ojigi 45° yang singkat, sopan & berkesan
    private val closingVariants = listOf(
        PhraseVariant(
            jp = "本日は貴重なお時間をいただき、誠にありがとうございました。御社のお役に立てるよう全力で頑張ります。失礼いたします。",
            reading = "ほんじつは　きちょうな　おじかんを　いただき、まことに　ありがとう　ございました。おんしゃの　おやくに　たてるよう　ぜんりょくで　がんばります。しつれい　いたします。",
            romaji = "Honjitsu wa kichou na ojikan wo itadaki, makoto ni arigatou gozaimashita. Onsha no oyaku ni tateru you zenryoku de ganbarimasu. Shitsurei itashimasu.",
            id = "Terima kasih banyak atas waktu berharga hari ini. Saya akan berusaha sepenuh hati demi berkontribusi di perusahaan Anda. Permisi."
        ),
        PhraseVariant(
            jp = "本日は面接の機会をいただき、本当にありがとうございました。良いご縁をいただけましたら精一杯努力いたします。失礼いたします。",
            reading = "ほんじつは　めんせつの　きかいを　いただき、ほんとうに　ありがとう　ございました。よい　ごえんを　いただけましたら　せいいっぱい　どりょくいたします。しつれい　いたします。",
            romaji = "Honjitsu wa mensetsu no kikai wo itadaki, hontou ni arigatou gozaimashita. Yoi goen wo itadakemashitara seiippai doryoku itashimasu. Shitsurei itashimasu.",
            id = "Terima kasih banyak atas kesempatan wawancara hari ini. Bila berjodoh diterima, saya akan bekerja sekuat tenaga. Permisi."
        ),
        PhraseVariant(
            jp = "お忙しい中、お話を聞いていただきありがとうございました。皆様と一緒に働ける日を心から楽しみにしております。失礼いたします。",
            reading = "おいそがしいなか、おはなしを　きいて　いただき　ありがとう　ございました。みなさまと　いっしょに　はたらけるひを　こころから　たのしみに　しております。しつれい　いたします。",
            romaji = "Oisogashii naka, ohanashi wo kiite itadaki arigatou gozaimashita. Minasama to issho ni hatarakeru hi wo kokoro kara tanoshimi ni shite orimasu. Shitsurei itashimasu.",
            id = "Terima kasih telah meluangkan waktu mendengarkan saya. Saya sangat menantikan hari dapat bekerja bersama Anda semua. Permisi."
        ),
        PhraseVariant(
            jp = "本日は誠にありがとうございました。一日も早く戦力になれるよう、入国まで日本語と準備を続けます。失礼いたします。",
            reading = "ほんじつは　まことに　ありがとう　ございました。いちにちも　はやく　せんりょくに　なれるよう、にゅうこくまで　にほんごと　じゅんびを　つづけます。しつれい　いたします。",
            romaji = "Honjitsu wa makoto ni arigatou gozaimashita. Ichinichi mo hayaku senryoku ni nareru you, nyuukoku made Nihongo to junbi wo tsudzukemasu. Shitsurei itashimasu.",
            id = "Terima kasih banyak hari ini. Hingga hari keberangkatan, saya akan terus mengasah bahasa Jepang dan persiapan agar cepat berkontribusi. Permisi."
        ),
        PhraseVariant(
            jp = "本日は温かいご対応をありがとうございました。感謝の気持ちを忘れず、誠実に仕事へ向き合います。失礼いたします。",
            reading = "ほんじつは　あたたかい　ごたいおうを　ありがとう　ございました。かんしゃの　きもちを　わすれず、せいじつに　しごとへ　むきあいます。しつれい　いたします。",
            romaji = "Honjitsu wa atatakai gotaiou wo arigatou gozaimashita. Kansha no kimochi wo wasurezu, seijitsu ni shigoto e mukiaimasu. Shitsurei itashimasu.",
            id = "Terima kasih atas sambutan hangat hari ini. Saya akan selalu mengingat rasa syukur dan bekerja dengan tulus. Permisi."
        ),
        PhraseVariant(
            jp = "貴重なお時間をいただき感謝申し上げます。ご指導を素直に受け止め、全力で貢献いたします。本日はありがとうございました。",
            reading = "きちょうな　おじかんを　いただき　かんしゃ　もうしあげます。ごしどうを　すなおに　うけとめ、ぜんりょくで　こうけんいたします。ほんじつは　ありがとう　ございました。",
            romaji = "Kichou na ojikan wo itadaki kansha moushiagemasu. Goshidou wo sunao ni uketome, zenryoku de kouken itashimasu. Honjitsu wa arigatou gozaimashita.",
            id = "Saya sangat berterima kasih atas waktu berharga Anda. Saya siap menerima bimbingan dengan rendah hati dan berkontribusi maksimal. Terima kasih."
        )
    )

    // Variasi pembuka sopan singkat untuk jawaban Q&A sektor agar tidak terdengar hafalan identik
    private val qaLeadIns = listOf(
        PhraseVariant("", "", "", ""),
        PhraseVariant("はい。", "はい。", "Hai. ", "Ya. "),
        PhraseVariant("ご質問ありがとうございます。", "ごしつもん　ありがとう　ございます。", "Goshitsumon arigatou gozaimasu. ", "Terima kasih atas pertanyaannya. "),
        PhraseVariant("はい、承知いたしました。", "はい、しょうち　いたしました。", "Hai, shouchi itashimashita. ", "Baik, saya mengerti. ")
    )

    /**
     * Membuat seed awal yang unik untuk setiap pengguna & setiap kali tombol Generate ditekan.
     */
    fun createFreshSeed(): Long =
        System.nanoTime() xor (Random.nextLong() shl 1)

    /**
     * Menghasilkan 1 set naskah Mensetsu lengkap yang ringkas, sopan, berkesan, dan unik.
     */
    fun generate(
        template: SswMensetsuTemplate,
        profile: MensetsuProfileInput,
        seed: Long,
        conciseMode: Boolean = true
    ): GeneratedMensetsuScript {
        // Campurkan seed acak + identitas profil agar tiap user & tiap klik menghasilkan kombinasi berbeda
        val mixSeed = seed xor
            (template.sectorCode.hashCode().toLong() * 31L) xor
            (profile.fullName.hashCode().toLong() * 131L) xor
            (profile.city.hashCode().toLong() * 977L)
        val rng = Random(mixSeed)

        val opening = openingVariants[rng.nextInt(openingVariants.size)]
        val hook = concisePersonalHooks[rng.nextInt(concisePersonalHooks.size)]
        val sectorPool = sectorImpressionHooks[template.sectorCode] ?: sectorImpressionHooks.getValue("SSW_KAIGO")
        val impression = sectorPool[rng.nextInt(sectorPool.size)]
        val introClose = introClosings[rng.nextInt(introClosings.size)]

        // Hindari pengulangan nama panggilan/umur ganda antara opening dan hook
        val adjustedHook = if (opening.jp.contains("{AGE}") && hook.jp.contains("{AGE}")) {
            concisePersonalHooks[1]
        } else if (opening.jp.contains("{NICKNAME}") && hook.jp.contains("{NICKNAME}")) {
            concisePersonalHooks[3]
        } else {
            hook
        }

        val introBlock = if (conciseMode) {
            // Mode Ringkas & Berkesan: 4 kalimat padat (~30–40 detik), mudah dihafal & sangat sopan
            MensetsuTextBlock(
                jp = SswMensetsuBank.formatPersonal(
                    "${opening.jp}${adjustedHook.jp}${impression.jp}${introClose.jp}",
                    profile
                ),
                reading = SswMensetsuBank.formatPersonal(
                    "${opening.reading}　${adjustedHook.reading}　${impression.reading}　${introClose.reading}",
                    profile
                ),
                romaji = SswMensetsuBank.formatPersonal(
                    "${opening.romaji} ${adjustedHook.romaji} ${impression.romaji} ${introClose.romaji}",
                    profile
                ),
                meaningId = SswMensetsuBank.formatPersonal(
                    "${opening.id} ${adjustedHook.id} ${impression.id} ${introClose.id}",
                    profile
                )
            )
        } else {
            // Mode Detail: menyertakan latar belakang & dukungan keluarga lengkap + tetap unik
            val extraDetailJp = "{FAMILY_JP}。{BG_JP}。"
            val extraDetailRead = "{FAMILY_READ}。{BG_READ}。"
            val extraDetailRom = "{FAMILY_ROM}. {BG_ROM}."
            val extraDetailId = "{FAMILY_ID}. {BG_ID}."
            MensetsuTextBlock(
                jp = SswMensetsuBank.formatPersonal(
                    "${opening.jp}${extraDetailJp}趣味は{HOBBY_JP}です。${impression.jp}${introClose.jp}",
                    profile
                ),
                reading = SswMensetsuBank.formatPersonal(
                    "${opening.reading}　${extraDetailRead}　しゅみは　{HOBBY_READ}です。　${impression.reading}　${introClose.reading}",
                    profile
                ),
                romaji = SswMensetsuBank.formatPersonal(
                    "${opening.romaji} $extraDetailRom Shumi wa {HOBBY_ROM} desu. ${impression.romaji} ${introClose.romaji}",
                    profile
                ),
                meaningId = SswMensetsuBank.formatPersonal(
                    "${opening.id} $extraDetailId Hobi saya {HOBBY_ID}. ${impression.id} ${introClose.id}",
                    profile
                )
            )
        }

        // Bangun variasi jawaban Q&A yang ringkas & unik
        val qaAnswers = buildMap<String, MensetsuTextBlock> {
            template.qaList.forEach { qa ->
                val block = when {
                    qa.id.endsWith("_hobby") -> {
                        val v = hobbyAnswerVariants[rng.nextInt(hobbyAnswerVariants.size)]
                        MensetsuTextBlock(
                            jp = SswMensetsuBank.formatPersonal(v.jp, profile),
                            reading = SswMensetsuBank.formatPersonal(v.reading, profile),
                            romaji = SswMensetsuBank.formatPersonal(v.romaji, profile),
                            meaningId = SswMensetsuBank.formatPersonal(v.id, profile)
                        )
                    }
                    qa.id.endsWith("_goal") -> {
                        val v = goalAnswerVariants[rng.nextInt(goalAnswerVariants.size)]
                        MensetsuTextBlock(
                            jp = SswMensetsuBank.formatPersonal(v.jp, profile),
                            reading = SswMensetsuBank.formatPersonal(v.reading, profile),
                            romaji = SswMensetsuBank.formatPersonal(v.romaji, profile),
                            meaningId = SswMensetsuBank.formatPersonal(v.id, profile)
                        )
                    }
                    else -> {
                        val baseJp = SswMensetsuBank.formatPersonal(qa.answerJp, profile)
                        val baseRead = SswMensetsuBank.formatPersonal(qa.answerReading, profile)
                        val baseRom = SswMensetsuBank.formatPersonal(qa.answerRomaji, profile)
                        val baseId = SswMensetsuBank.formatPersonal(qa.answerId, profile)
                        val startsWithHai = baseJp.startsWith("はい")
                        val lead = if (startsWithHai) {
                            qaLeadIns[0]
                        } else {
                            qaLeadIns[rng.nextInt(3)] // "", "はい。", or "ご質問ありがとうございます。"
                        }
                        MensetsuTextBlock(
                            jp = if (lead.jp.isEmpty()) baseJp else "${lead.jp}$baseJp",
                            reading = if (lead.reading.isEmpty()) baseRead else "${lead.reading}　$baseRead",
                            romaji = if (lead.romaji.isEmpty()) baseRom else "${lead.romaji}$baseRom",
                            meaningId = if (lead.id.isEmpty()) baseId else "${lead.id}$baseId"
                        )
                    }
                }
                put(qa.id, block)
            }
        }

        // Pool Gyaku-Shitsumon: gabungkan 2 milik sektor + 4 universal, lalu pilih 2 yang berbeda secara acak
        val reversePool = listOf(
            PhraseVariant(
                template.reverseQuestionJp,
                template.reverseQuestionReading,
                template.reverseQuestionRomaji,
                template.reverseQuestionId
            ),
            PhraseVariant(
                template.extraReverseQuestionJp,
                template.extraReverseQuestionReading,
                template.extraReverseQuestionRomaji,
                template.extraReverseQuestionId
            )
        ) + universalReverseQuestions
        val shuffledReverse = reversePool.shuffled(rng)
        val rev1 = shuffledReverse[0]
        val rev2 = shuffledReverse[1]

        // Pilih penutup sopan dari 6 variasi + penutup asli sektor
        val closingPool = closingVariants + PhraseVariant(
            template.closingJp,
            template.closingReading,
            template.closingRomaji,
            template.closingId
        )
        val pickedClosing = closingPool[rng.nextInt(closingPool.size)]

        val codeNum = (abs(mixSeed) % 9000L) + 1000L

        return GeneratedMensetsuScript(
            variationCode = "V-$codeNum",
            intro = introBlock,
            qaAnswers = qaAnswers,
            reverseQuestion1 = MensetsuTextBlock(rev1.jp, rev1.reading, rev1.romaji, rev1.id),
            reverseQuestion2 = MensetsuTextBlock(rev2.jp, rev2.reading, rev2.romaji, rev2.id),
            closing = MensetsuTextBlock(
                pickedClosing.jp,
                pickedClosing.reading,
                pickedClosing.romaji,
                pickedClosing.id
            )
        )
    }
}
