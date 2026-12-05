package com.example.data.curriculum

import com.example.data.model.ExamBlueprint
import com.example.data.model.ExamQuestion
import com.example.data.model.ExamSectionRule
import kotlin.math.roundToInt

data class SectionScoreBreakdown(
    val code: String,
    val label: String,
    val correctCount: Int,
    val totalCount: Int,
    val scaledScore: Int,
    val maxScore: Int,
    val passingScore: Int,
    val passedSection: Boolean
)

data class ExamEvaluation(
    val totalScore: Int,
    val maxScore: Int,
    val correctCount: Int,
    val totalQuestions: Int,
    val passed: Boolean,
    val failedBySectionalMinimum: Boolean,
    val cefrBadge: String?,
    val sectionBreakdowns: List<SectionScoreBreakdown>
)

object ExamBank {

    /** Total jumlah paket simulasi penuh (JFT-Basic + 6 SSW + JLPT N5–N1) tanpa memicu inisialisasi berat di Beranda. */
    const val TOTAL_EXAMS = 12

    private val jftSectionRules = listOf(
        ExamSectionRule(code = "MOJI_GOI", label = "Sesi 1: Moji & Goi (文字・語彙)", maxScore = 60, passingScore = 0),
        ExamSectionRule(code = "KAIWA", label = "Sesi 2: Kaiwa & Hyougen (会話・表現)", maxScore = 60, passingScore = 0),
        ExamSectionRule(code = "CHOUKAI", label = "Sesi 3: Choukai (聴解)", maxScore = 60, passingScore = 0),
        ExamSectionRule(code = "DOKKAI", label = "Sesi 4: Dokkai (読解)", maxScore = 60, passingScore = 0)
    )

    private val jftBasicExam: ExamBlueprint = ExamBlueprint(
        examType = "JFT_BASIC",
        title = "Simulasi Resmi JFT-Basic A2",
        shortBadge = "JFT A2",
        description = "Persis kisi-kisi CBT Japan Foundation terbaru: 4 sesi resmi (Moji-Goi, Kaiwa-Hyougen, Choukai maks. 2x putar, Dokkai). Skala 10–250 (Lulus ≥ 200).",
        durationMinutes = 30,
        maxScore = 250,
        passingScore = 200,
        minScaleScore = 10,
        categoryGroup = "JFT",
        officialBlueprintNote = "4 Sesi Resmi CBT • Skala 10–250 (Lulus ≥ 200 / A2) • Audio Choukai maks. 2x putar",
        sectionRules = jftSectionRules,
        officialAudioPlayLimit = 2,
        questions = listOf(
            // --- SESI 1: MOJI & GOI (4 soal: Word Meaning, Word Usage, Kanji Reading, Kanji Meaning & Usage) ---
            ExamQuestion(
                id = "jft_q1",
                section = "Moji & Goi",
                scoringGroup = "MOJI_GOI",
                subTypeLabel = "Sesi 1: Moji & Goi • Makna Kata (意味)",
                promptId = "Pilih kata bahasa Jepang yang paling tepat menggambarkan situasi ini:",
                japanesePrompt = "スーパーで　やすくて　しんせんな　やさいを　えらぶとき、いつも　ねだんを　（　　　）。",
                options = listOf("くらべます", "わすれます", "すてます", "かします"),
                correctIndex = 0,
                explanationId = "比べる (くらべる / kuraberu) berarti membandingkan (harga sayur di supermarket)."
            ),
            ExamQuestion(
                id = "jft_q2",
                section = "Moji & Goi",
                scoringGroup = "MOJI_GOI",
                subTypeLabel = "Sesi 1: Moji & Goi • Pemakaian Kata (用法)",
                promptId = "Pilih kata kerja yang paling tepat untuk aturan sampah di Jepang:",
                japanesePrompt = "ゴミを出すときは、燃えるゴミと燃えないゴミを（　　　）ください。",
                options = listOf("わけて", "すてて", "あらって", "はらって"),
                correctIndex = 0,
                explanationId = "分ける (wakeru) = memisahkan/memilah. Sampah wajib dipilah (わけてください) sesuai jadwal kota."
            ),
            ExamQuestion(
                id = "jft_q3",
                section = "Moji & Goi",
                scoringGroup = "MOJI_GOI",
                subTypeLabel = "Sesi 1: Moji & Goi • Cara Baca Kanji (漢字読み)",
                promptId = "Bagaimana cara membaca Kanji bertanda kurung pada papan toko berikut?",
                japanesePrompt = "この店は午前9時から【営業】しています。",
                options = listOf("えいぎょう (eigyou)", "べんきょう (benkyou)", "しゅっきん (shukkin)", "やすみ (yasumi)"),
                correctIndex = 0,
                explanationId = "営業 dibaca えいぎょう (eigyou) = jam operasional / buka usaha."
            ),
            ExamQuestion(
                id = "jft_q4",
                section = "Moji & Goi",
                scoringGroup = "MOJI_GOI",
                subTypeLabel = "Sesi 1: Moji & Goi • Makna Kanji Papan (漢字の意味)",
                promptId = "Anda melihat tanda berikut di area proyek/pabrik. Apa artinya?",
                japanesePrompt = "【立入禁止】",
                options = listOf("Dilarang merokok", "Dilarang masuk", "Sedang diperbaiki", "Pintu keluar darurat"),
                correctIndex = 1,
                explanationId = "立入禁止 (tachiiri kinshi) = Dilarang Masuk. 禁煙 = dilarang merokok, 非常口 = pintu darurat."
            ),

            // --- SESI 2: KAIWA & HYOUGEN (4 soal: 2 Grammar + 2 Situational Expression) ---
            ExamQuestion(
                id = "jft_q5",
                section = "Kaiwa & Hyougen",
                scoringGroup = "KAIWA",
                subTypeLabel = "Sesi 2: Kaiwa & Hyougen • Tata Bahasa (文法)",
                promptId = "Lengkapi percakapan saat memberi saran kepada rekan yang kelelahan:",
                japanesePrompt = "同僚：「きのうから　すこし　ねつが　あるんです。」\nあなた：「そうですか。むりを　しないで、はやく　びょういんへ（　　　）。」",
                options = listOf(
                    "行ったほうがいいですよ",
                    "行かないでください",
                    "行くことができます",
                    "行ったことがあります"
                ),
                correctIndex = 0,
                explanationId = "KK bentuk た + ほうがいいですよ digunakan untuk memberi saran lembut ('sebaiknya segera ke rumah sakit')."
            ),
            ExamQuestion(
                id = "jft_q6",
                section = "Kaiwa & Hyougen",
                scoringGroup = "KAIWA",
                subTypeLabel = "Sesi 2: Kaiwa & Hyougen • Tata Bahasa (文法)",
                promptId = "Lengkapi kalimat izin saat ingin membuka jendela di ruang istirahat:",
                japanesePrompt = "ちょっと　あついですね。まどを（　　　）いいですか。",
                options = listOf("あけても", "あけたら", "あけるから", "あけながら"),
                correctIndex = 0,
                explanationId = "Pola meminta izin di kehidupan sehari-hari JFT-Basic A2: KK bentuk て + もいいですか."
            ),
            ExamQuestion(
                id = "jft_q7",
                section = "Kaiwa & Hyougen",
                scoringGroup = "KAIWA",
                subTypeLabel = "Sesi 2: Kaiwa & Hyougen • Ungkapan Harian (表現)",
                promptId = "Pilih respon paling natural saat kasir konbini bertanya:",
                japanesePrompt = "店員：「お弁当、温めますか。」\n客：「はい、（　　　　）。」",
                options = listOf("お願いします", "いただきます", "ごちそうさまでした", "おかえりなさい"),
                correctIndex = 0,
                explanationId = "Ketika kasir menawarkan menghangatkan bento dan Anda setuju, ucapkan はい、お願いします (Ya, tolong)."
            ),
            ExamQuestion(
                id = "jft_q8",
                section = "Kaiwa & Hyougen",
                scoringGroup = "KAIWA",
                subTypeLabel = "Sesi 2: Kaiwa & Hyougen • Ungkapan Kerja (表現)",
                promptId = "Anda tidak menangkap instruksi atasan yang berbicara terlalu cepat. Ucapkan:",
                japanesePrompt = "上司の説明が早くて分かりませんでした。何と言いますか。",
                options = listOf(
                    "すみません、もう一度ゆっくり言っていただけますか。",
                    "もういいです、大丈夫です。",
                    "速すぎますよ、やめてください。",
                    "分かりました、気にしないでください。"
                ),
                correctIndex = 0,
                explanationId = "Ungkapan sopan meminta diulang perlahan (modul Irodori A2): すみません、もう一度ゆっくり言っていただけますか。"
            ),

            // --- SESI 3: CHOUKAI (4 soal: 2 Daily Conversation + 2 Shop/Service/Workplace Announcement) ---
            ExamQuestion(
                id = "jft_q9",
                section = "Choukai (Audio)",
                scoringGroup = "CHOUKAI",
                subTypeLabel = "Sesi 3: Choukai • Layanan & Klinik (施設)",
                promptId = "Putar audio (maks. 2x pada CBT resmi)! Hari apa klinik TUTUP?",
                japanesePrompt = "音声を聞いて、病院の休みの日を選んでください。",
                audioScriptJp = "こちらはさくらクリニックです。月曜日から金曜日までは午前九時から午後六時まで開いています。土曜日は午前中だけです。日曜日と祝日は休みです。",
                options = listOf("Senin dan Jumat", "Sabtu pagi", "Minggu dan hari libur nasional", "Rabu dan Minggu"),
                correctIndex = 2,
                explanationId = "Audio menyebut: 日曜日と祝日は休みです (Hari Minggu dan hari libur nasional tutup)."
            ),
            ExamQuestion(
                id = "jft_q10",
                section = "Choukai (Audio)",
                scoringGroup = "CHOUKAI",
                subTypeLabel = "Sesi 3: Choukai • Instruksi Kerja (職場)",
                promptId = "Putar audio instruksi atasan berikut! Barang apa yang WAJIB dibawa sendiri besok?",
                japanesePrompt = "明日の研修に自分で何を持って行きますか。",
                audioScriptJp = "あしたの朝九時に工場の前で集まります。ノートとペンを忘れないでください。ヘルメットと手袋はこちらで準備します。",
                options = listOf("Helm dan sarung tangan", "Buku catatan dan pulpen", "Bekal makan siang", "Kartu asuransi"),
                correctIndex = 1,
                explanationId = "ノートとペンを忘れないでください (Jangan lupa buku catatan dan pulpen). Helm & sarung tangan disediakan pabrik."
            ),
            ExamQuestion(
                id = "jft_q11",
                section = "Choukai (Audio)",
                scoringGroup = "CHOUKAI",
                subTypeLabel = "Sesi 3: Choukai • Percakapan Harian (会話)",
                promptId = "Putar audio percakapan dua rekan kerja! Di mana mereka akan bertemu?",
                japanesePrompt = "二人はどこで会いますか。",
                audioScriptJp = "女：あしたの歓迎会、六時からですよね。駅の改札の前で待ち合わせしませんか。男：改札の前は混むから、南口の本屋の前にしましょう。女：分かりました、五時四十五分ですね。",
                options = listOf(
                    "Di depan gerbang tiket stasiun",
                    "Di depan toko buku Pintu Selatan (南口)",
                    "Langsung di dalam restoran",
                    "Di depan lobi perusahaan"
                ),
                correctIndex = 1,
                explanationId = "Mereka sepakat pindah dari depan gerbang tiket ke 南口の本屋の前 (depan toko buku Pintu Selatan)."
            ),
            ExamQuestion(
                id = "jft_q12",
                section = "Choukai (Audio)",
                scoringGroup = "CHOUKAI",
                subTypeLabel = "Sesi 3: Choukai • Transaksi Toko (店)",
                promptId = "Putar audio di kasir supermarket! Berapa total yang harus dibayar pelanggan?",
                japanesePrompt = "お客さんは全部でいくら払いますか。",
                audioScriptJp = "店員：お会計は八百五十円になります。レジ袋はご利用ですか。客：はい、一枚お願いします。店員：袋が五円ですので、全部で八百五十五円になります。",
                options = listOf("850 yen", "855 yen", "860 yen", "900 yen"),
                correctIndex = 1,
                explanationId = "Belanjaan 850 yen + kantong plastik 5 yen = 全部で八百五十五円 (855 yen)."
            ),

            // --- SESI 4: DOKKAI (4 soal: Specific Info, Main Idea, Notice/Sign, Inference) ---
            ExamQuestion(
                id = "jft_q13",
                section = "Dokkai (Bacaan)",
                scoringGroup = "DOKKAI",
                subTypeLabel = "Sesi 4: Dokkai • Informasi Spesifik (情報)",
                promptId = "Baca memo apartemen ini. Pukul berapa air TIDAK BISA digunakan?",
                japanesePrompt = "【お知らせ】\n12月10日（木）水道工事のため、午前10時から午後1時まで断水します。洗濯やお風呂はその前に済ませてください。",
                options = listOf("09:00 – 12:00", "10:00 – 13:00", "13:00 – 16:00", "Sepanjang hari"),
                correctIndex = 1,
                explanationId = "午前10時から午後1時まで断水します = Air mati (dansui) dari jam 10 pagi hingga jam 1 siang (13:00)."
            ),
            ExamQuestion(
                id = "jft_q14",
                section = "Dokkai (Bacaan)",
                scoringGroup = "DOKKAI",
                subTypeLabel = "Sesi 4: Dokkai • Ide Pokok Pesan (主旨)",
                promptId = "Baca pesan chat rekan kerja berikut. Apa tujuan utama Tanaka mengirim pesan ini?",
                japanesePrompt = "田中：「お疲れ様です。明日、少し熱があるので病院に行きたいです。シフトを代わってもらえませんか。来週の木曜日に私が代わります。」",
                options = listOf(
                    "Mengajak makan bersama besok",
                    "Meminta bertukar shift kerja besok karena ingin ke rumah sakit",
                    "Menanyakan alamat rumah sakit terdekat",
                    "Memberi tahu bahwa ia sudah sembuh"
                ),
                correctIndex = 1,
                explanationId = "シフトを代わってもらえませんか = Meminta tolong bertukar/menggantikan shift kerja besok."
            ),
            ExamQuestion(
                id = "jft_q15",
                section = "Dokkai (Bacaan)",
                scoringGroup = "DOKKAI",
                subTypeLabel = "Sesi 4: Dokkai • Pengumuman & Aturan (掲示)",
                promptId = "Baca papan informasi ruang istirahat pabrik berikut. Hal apa yang DILARANG?",
                japanesePrompt = "【休憩室のルール】\n・食べ終わったゴミは分別して捨ててください。\n・電子レンジを使ったあと、汚れたら拭いてください。\n・室内は禁煙です。たばこは外の喫煙所でお願いします。",
                options = listOf(
                    "Menghangatkan bekal dengan microwave",
                    "Merokok di dalam ruang istirahat",
                    "Memilah sampah setelah makan",
                    "Minum teh di meja istirahat"
                ),
                correctIndex = 1,
                explanationId = "室内は禁煙です (Di dalam ruangan dilarang merokok; merokok hanya di area luar 喫煙所)."
            ),
            ExamQuestion(
                id = "jft_q16",
                section = "Dokkai (Bacaan)",
                scoringGroup = "DOKKAI",
                subTypeLabel = "Sesi 4: Dokkai • Inferensi / Kesimpulan (推論)",
                promptId = "Baca email balai kota berikut. Jika Anda ingin mendaftar kelas bahasa Jepang gratis, apa yang harus dilakukan?",
                japanesePrompt = "【市役所・無料にほんご教室】\n毎週日曜日 10:00〜11:30\n場所：市民センター2階\n※事前の申し込みは不要です。直接会場へお越しください。筆記用具を持ってきてください。",
                options = listOf(
                    "Harus mendaftar lewat telepon minimal 1 minggu sebelumnya",
                    "Langsung datang ke lokasi hari Minggu sambil membawa alat tulis",
                    "Membayar uang pendaftaran di lantai 1",
                    "Mengirim fotokopi paspor lewat pos terlebih dulu"
                ),
                correctIndex = 1,
                explanationId = "事前の申し込みは不要です (Tidak perlu pendaftaran awal), 直接会場へ (langsung datang) dengan alat tulis (筆記用具)."
            )
        )
    )

    val allExams: List<ExamBlueprint> by lazy {
        (listOf(jftBasicExam) + SswExamBank.sswExams + JlptExamBank.jlptExams)
            .map { FullExamExpander.expand(it) }
    }

    fun findByType(examType: String): ExamBlueprint =
        allExams.firstOrNull { it.examType == examType } ?: allExams.first()

    /**
     * Evaluasi hasil ujian sesuai sistem penilaian resmi:
     * - JLPT N5–N1: penilaian ganda (total skor >= passingScore DAN setiap seksi >= nilai minimum seksi) + CEFR terbaru.
     * - JFT-Basic A2: skala resmi 10–250, lulus >= 200/250, dengan rincian diagnostik 4 sesi resmi.
     * - SSW (6 Bidang Lengkap: Kaigo, Pengolahan Makanan, Restoran, Pertanian ASAT, Pabrik, Perhotelan): skala 0–100, Kaigo dengan ambang ganda Skills & Japanese >= 60%.
     */
    fun evaluateAttempt(blueprint: ExamBlueprint, answers: Map<Int, Int>): ExamEvaluation {
        val totalQuestions = blueprint.questions.size.coerceAtLeast(1)
        val correctCount = blueprint.questions.indices.count { idx ->
            answers[idx] == blueprint.questions[idx].correctIndex
        }

        if (blueprint.sectionRules.isEmpty()) {
            val scaled = (blueprint.minScaleScore +
                ((correctCount.toDouble() / totalQuestions) * (blueprint.maxScore - blueprint.minScaleScore)))
                .roundToInt()
                .coerceIn(blueprint.minScaleScore, blueprint.maxScore)
            val passed = scaled >= blueprint.passingScore
            return ExamEvaluation(
                totalScore = scaled,
                maxScore = blueprint.maxScore,
                correctCount = correctCount,
                totalQuestions = totalQuestions,
                passed = passed,
                failedBySectionalMinimum = false,
                cefrBadge = JlptExamBank.evaluateCefrBadge(blueprint.examType, scaled, passed),
                sectionBreakdowns = emptyList()
            )
        }

        val breakdowns = blueprint.sectionRules.map { rule ->
            val sectionIndices = blueprint.questions.indices.filter { idx ->
                blueprint.questions[idx].scoringGroup == rule.code
            }
            val secTotal = sectionIndices.size.coerceAtLeast(1)
            val secCorrect = sectionIndices.count { idx ->
                answers[idx] == blueprint.questions[idx].correctIndex
            }
            val secScaled = ((secCorrect.toDouble() / secTotal) * rule.maxScore)
                .roundToInt()
                .coerceIn(0, rule.maxScore)
            val secPassed = rule.passingScore <= 0 || secScaled >= rule.passingScore
            SectionScoreBreakdown(
                code = rule.code,
                label = rule.label,
                correctCount = secCorrect,
                totalCount = sectionIndices.size,
                scaledScore = secScaled,
                maxScore = rule.maxScore,
                passingScore = rule.passingScore,
                passedSection = secPassed
            )
        }

        val hasSectionalHurdles = blueprint.sectionRules.any { it.passingScore > 0 }
        val totalScore = if (hasSectionalHurdles) {
            // JLPT: total skor adalah penjumlahan skor tiap seksi (0–180)
            breakdowns.sumOf { it.scaledScore }.coerceIn(0, blueprint.maxScore)
        } else {
            // JFT-Basic: skala 10–250 berdasarkan total benar (menyamai skala resmi Japan Foundation)
            (blueprint.minScaleScore +
                ((correctCount.toDouble() / totalQuestions) * (blueprint.maxScore - blueprint.minScaleScore)))
                .roundToInt()
                .coerceIn(blueprint.minScaleScore, blueprint.maxScore)
        }

        val allSectionsPassed = breakdowns.all { it.passedSection }
        val passedTotal = totalScore >= blueprint.passingScore
        val passed = passedTotal && allSectionsPassed
        val failedBySectionalMinimum = passedTotal && !allSectionsPassed

        return ExamEvaluation(
            totalScore = totalScore,
            maxScore = blueprint.maxScore,
            correctCount = correctCount,
            totalQuestions = totalQuestions,
            passed = passed,
            failedBySectionalMinimum = failedBySectionalMinimum,
            cefrBadge = JlptExamBank.evaluateCefrBadge(blueprint.examType, totalScore, passed),
            sectionBreakdowns = breakdowns
        )
    }
}
