package com.example.data.curriculum

import com.example.data.model.QuizGameMode
import com.example.data.model.QuizPrompt

object QuizGameBank {

    // Tracks recently seen question IDs per game mode so consecutive rounds never repeat the same set
    private val seenIdsByMode: MutableMap<QuizGameMode, MutableSet<String>> = mutableMapOf()

    fun buildSession(mode: QuizGameMode, count: Int = 8): List<QuizPrompt> {
        val fullPool = when (mode) {
            QuizGameMode.KANA_SPRINT -> buildKanaSprintPool()
            QuizGameMode.KANJI_MATCH -> buildKanjiMatchPool()
            QuizGameMode.PARTICLE_BUILDER -> buildParticleAndGrammarPool()
            QuizGameMode.CHOUKAI_EAR -> buildChoukaiPool()
            QuizGameMode.VOCAB_BLITZ -> buildVocabBlitzPool()
        }
        return pickFreshQuestions(mode, fullPool, count)
    }

    private fun pickFreshQuestions(
        mode: QuizGameMode,
        pool: List<QuizPrompt>,
        count: Int
    ): List<QuizPrompt> {
        if (pool.isEmpty()) return emptyList()
        val seen = seenIdsByMode.getOrPut(mode) { mutableSetOf() }

        val unseen = pool.filter { it.id !in seen }.shuffled()
        val picked = if (unseen.size >= count) {
            unseen.take(count)
        } else {
            // Exhausted unseen pool: take remaining unseen first, reset history, then fill from remaining
            val firstBatch = unseen.toMutableList()
            val firstIds = firstBatch.map { it.id }.toSet()
            seen.clear()
            val remainder = pool.filter { it.id !in firstIds }.shuffled().take((count - firstBatch.size).coerceAtLeast(0))
            firstBatch + remainder
        }

        picked.forEach { seen.add(it.id) }
        return picked
    }

    // ------------------------------------------------------------------------
    // 1. KANA SPRINT: 4 varied formats across Seion (46) + Dakuten (23) + Yoon (14) = 300+ prompts
    // ------------------------------------------------------------------------
    private fun buildKanaSprintPool(): List<QuizPrompt> {
        val pool = KanaCurriculum.seionList + KanaCurriculum.dakutenList + KanaCurriculum.yoonList
        val prompts = mutableListOf<QuizPrompt>()

        pool.forEach { target ->
            // Format A: Hiragana -> Romaji
            val romajiDistractors = pool.filter { it.romaji != target.romaji }.shuffled().take(3).map { it.romaji }
            val optsA = (romajiDistractors + target.romaji).shuffled()
            prompts += QuizPrompt(
                id = "ks_h2r_${target.id}",
                headlineJp = target.hiragana,
                subPromptId = "Pilih bacaan Romaji Hiragana ini:",
                speakTextJp = target.hiragana,
                options = optsA,
                correctIndex = optsA.indexOf(target.romaji),
                hintId = "${target.hiragana} (${target.romaji}) — ${target.mnemonic}",
                questionTypeBadge = "HIRAGANA → ROMAJI"
            )

            // Format B: Katakana -> Romaji
            val romajiDistractorsB = pool.filter { it.romaji != target.romaji }.shuffled().take(3).map { it.romaji }
            val optsB = (romajiDistractorsB + target.romaji).shuffled()
            prompts += QuizPrompt(
                id = "ks_k2r_${target.id}",
                headlineJp = target.katakana,
                subPromptId = "Pilih bacaan Romaji Katakana ini:",
                speakTextJp = target.hiragana,
                options = optsB,
                correctIndex = optsB.indexOf(target.romaji),
                hintId = "${target.katakana} (${target.romaji}) — ${target.mnemonic}",
                questionTypeBadge = "KATAKANA → ROMAJI"
            )

            // Format C: Romaji -> Hiragana / Katakana
            val askKatakana = target.id.hashCode() % 2 == 0
            val correctSymbol = if (askKatakana) target.katakana else target.hiragana
            val symbolDistractors = pool
                .filter { it.romaji != target.romaji }
                .shuffled()
                .take(3)
                .map { if (askKatakana) it.katakana else it.hiragana }
            val optsC = (symbolDistractors + correctSymbol).shuffled()
            prompts += QuizPrompt(
                id = "ks_r2k_${target.id}",
                headlineJp = target.romaji.uppercase(),
                subPromptId = if (askKatakana) "Pilih huruf Katakana untuk bunyi ini:" else "Pilih huruf Hiragana untuk bunyi ini:",
                speakTextJp = target.hiragana,
                options = optsC,
                correctIndex = optsC.indexOf(correctSymbol),
                hintId = "${target.romaji.uppercase()} ditulis ${target.hiragana} / ${target.katakana}",
                questionTypeBadge = if (askKatakana) "ROMAJI → KATAKANA" else "ROMAJI → HIRAGANA"
            )

            // Format D: Pasangan Hiragana <-> Katakana
            val hiraToKata = target.romaji.length % 2 == 1
            val promptSym = if (hiraToKata) target.hiragana else target.katakana
            val answerSym = if (hiraToKata) target.katakana else target.hiragana
            val pairDistractors = pool
                .filter { it.romaji != target.romaji }
                .shuffled()
                .take(3)
                .map { if (hiraToKata) it.katakana else it.hiragana }
            val optsD = (pairDistractors + answerSym).shuffled()
            prompts += QuizPrompt(
                id = "ks_pair_${target.id}",
                headlineJp = promptSym,
                subPromptId = if (hiraToKata) "Pilih pasangan Katakana yang sama bunyinya:" else "Pilih pasangan Hiragana yang sama bunyinya:",
                speakTextJp = target.hiragana,
                options = optsD,
                correctIndex = optsD.indexOf(answerSym),
                hintId = "Pasangan ${target.hiragana} = ${target.katakana} (${target.romaji})",
                questionTypeBadge = "PASANGAN KANA"
            )
        }
        return prompts
    }

    // ------------------------------------------------------------------------
    // 2. KANJI SENSEI: 3 dynamic formats across all JLPT N5–N1 Kanji = 100+ prompts
    // ------------------------------------------------------------------------
    private fun buildKanjiMatchPool(): List<QuizPrompt> {
        val pool = JlptCurriculum.kanjiList
        val prompts = mutableListOf<QuizPrompt>()

        pool.forEach { target ->
            // Format A: Kanji -> Arti Indonesia
            val dA = pool.filter { it.id != target.id }.shuffled().take(3).map { it.meaningId }
            val optsA = (dA + target.meaningId).shuffled()
            prompts += QuizPrompt(
                id = "km_meaning_${target.id}",
                headlineJp = target.character,
                subPromptId = "JLPT ${target.level} — Pilih arti Kanji ini:",
                speakTextJp = target.exampleJp,
                options = optsA,
                correctIndex = optsA.indexOf(target.meaningId),
                hintId = "${target.character} = ${target.meaningId} | On: ${target.onyomi} | Kun: ${target.kunyomi}",
                questionTypeBadge = "TEBAK ARTI • ${target.level}"
            )

            // Format B: Kata Kanji (Jukugo) -> Cara Baca Hiragana
            val dB = pool.filter { it.id != target.id }.shuffled().take(3).map { it.exampleReading }
            val optsB = (dB + target.exampleReading).shuffled()
            prompts += QuizPrompt(
                id = "km_read_${target.id}",
                headlineJp = target.exampleJp,
                subPromptId = "JLPT ${target.level} — Bagaimana cara baca kata ini?",
                speakTextJp = target.exampleJp,
                options = optsB,
                correctIndex = optsB.indexOf(target.exampleReading),
                hintId = "${target.exampleJp} dibaca ${target.exampleReading} (${target.exampleMeaning})",
                questionTypeBadge = "BACA KANJI • ${target.level}"
            )

            // Format C: Arti Indonesia -> Pilih Kanji yang tepat
            val dC = pool.filter { it.id != target.id }.shuffled().take(3).map { "${it.character}  (${it.exampleJp})" }
            val answerC = "${target.character}  (${target.exampleJp})"
            val optsC = (dC + answerC).shuffled()
            prompts += QuizPrompt(
                id = "km_rev_${target.id}",
                headlineJp = target.meaningId,
                subPromptId = "JLPT ${target.level} — Pilih Kanji yang memiliki arti ini:",
                speakTextJp = target.exampleJp,
                options = optsC,
                correctIndex = optsC.indexOf(answerC),
                hintId = "${target.character} (${target.exampleJp} / ${target.exampleReading}) = ${target.exampleMeaning}",
                questionTypeBadge = "PILIH KANJI • ${target.level}"
            )
        }
        return prompts
    }

    // ------------------------------------------------------------------------
    // 3. KOTOBA BLITZ: 3 dynamic formats across JLPT + JFT-Basic + 5 SSW Sectors = 140+ prompts
    // ------------------------------------------------------------------------
    private fun buildVocabBlitzPool(): List<QuizPrompt> {
        val allVocab = JlptCurriculum.vocabList +
            JftSswCurriculum.jftModules.flatMap { it.keyExpressions } +
            JftSswCurriculum.sswSectors.flatMap { it.vocabList }
        val prompts = mutableListOf<QuizPrompt>()

        allVocab.forEach { target ->
            // Format A: Jepang -> Arti Indonesia
            val dA = allVocab.filter { it.id != target.id && it.meaningId != target.meaningId }.shuffled().take(3).map { it.meaningId }
            val optsA = (dA + target.meaningId).shuffled()
            prompts += QuizPrompt(
                id = "vb_jp2id_${target.id}",
                headlineJp = target.japanese,
                subPromptId = "Pilih arti bahasa Indonesia yang tepat:",
                speakTextJp = target.japanese,
                options = optsA,
                correctIndex = optsA.indexOf(target.meaningId),
                hintId = "${target.japanese} (${target.reading}) — ${target.exampleSentenceJp}",
                questionTypeBadge = "JP → ID • ${target.level}"
            )

            // Format B: Arti Indonesia -> Kata Jepang
            val dB = allVocab.filter { it.id != target.id && it.japanese != target.japanese }.shuffled().take(3).map { "${it.japanese} (${it.reading})" }
            val answerB = "${target.japanese} (${target.reading})"
            val optsB = (dB + answerB).shuffled()
            prompts += QuizPrompt(
                id = "vb_id2jp_${target.id}",
                headlineJp = target.meaningId,
                subPromptId = "Pilih kosakata Jepang untuk arti di atas:",
                speakTextJp = target.japanese,
                options = optsB,
                correctIndex = optsB.indexOf(answerB),
                hintId = "${target.japanese} (${target.romaji}) = ${target.meaningId}",
                questionTypeBadge = "ID → JP • ${target.level}"
            )

            // Format C: Cara Baca Furigana / Romaji
            val answerC = "${target.reading} (${target.romaji})"
            val dC = allVocab.filter { it.id != target.id && it.reading != target.reading }.shuffled().take(3).map { "${it.reading} (${it.romaji})" }
            val optsC = (dC + answerC).shuffled()
            prompts += QuizPrompt(
                id = "vb_read_${target.id}",
                headlineJp = target.japanese,
                subPromptId = "Pilih cara baca (Furigana & Romaji) yang benar:",
                speakTextJp = target.japanese,
                options = optsC,
                correctIndex = optsC.indexOf(answerC),
                hintId = "Arti: ${target.meaningId}. Contoh: ${target.exampleSentenceJp}",
                questionTypeBadge = "CARA BACA • ${target.level}"
            )
        }
        return prompts
    }

    // ------------------------------------------------------------------------
    // 4. SUSUN PARTIKEL & BUNPOU: 22 particle drills + dynamic JLPT Grammar questions = 45+ prompts
    // ------------------------------------------------------------------------
    private fun buildParticleAndGrammarPool(): List<QuizPrompt> {
        val prompts = mutableListOf<QuizPrompt>()
        prompts += particleQuestions

        val grammarPool = JlptCurriculum.grammarList
        grammarPool.forEach { g ->
            val dMeaning = grammarPool.filter { it.id != g.id }.shuffled().take(3).map { it.meaningId }
            val optsMeaning = (dMeaning + g.meaningId).shuffled()
            prompts += QuizPrompt(
                id = "gr_q_m_${g.id}",
                headlineJp = g.pattern,
                subPromptId = "JLPT ${g.level} — Pilih makna pola kalimat (Bunpou) ini:",
                speakTextJp = g.exampleJp,
                options = optsMeaning,
                correctIndex = optsMeaning.indexOf(g.meaningId),
                hintId = "Rumus: ${g.formula}. Contoh: ${g.exampleJp} (${g.exampleId})",
                questionTypeBadge = "BUNPOU • ${g.level}"
            )

            val dPattern = grammarPool.filter { it.id != g.id }.shuffled().take(3).map { it.pattern }
            val optsPattern = (dPattern + g.pattern).shuffled()
            prompts += QuizPrompt(
                id = "gr_q_p_${g.id}",
                headlineJp = g.meaningId,
                subPromptId = "JLPT ${g.level} — Pilih pola Bunpou yang sesuai arti ini:",
                speakTextJp = g.exampleJp,
                options = optsPattern,
                correctIndex = optsPattern.indexOf(g.pattern),
                hintId = "${g.pattern} (${g.reading}) — ${g.explanationId}",
                questionTypeBadge = "POLA KALIMAT • ${g.level}"
            )
        }
        return prompts
    }

    // ------------------------------------------------------------------------
    // 5. TEBAK DENGAR / CHOUKAI: 16 situational scenarios + dynamic JFT/SSW/JLPT sentence audio = 65+ prompts
    // ------------------------------------------------------------------------
    private fun buildChoukaiPool(): List<QuizPrompt> {
        val prompts = mutableListOf<QuizPrompt>()
        prompts += choukaiScenarioQuestions.map { q ->
            val indexed = q.options.mapIndexed { idx, opt -> idx to opt }.shuffled()
            val newCorrect = indexed.indexOfFirst { it.first == q.correctIndex }.coerceAtLeast(0)
            q.copy(options = indexed.map { it.second }, correctIndex = newCorrect)
        }

        // Dynamic audio comprehension from SSW SOP & safety phrases
        val allSafety = JftSswCurriculum.sswSectors.flatMap { sector ->
            sector.safetyPhrases.mapIndexed { idx, pair ->
                Triple("ch_sop_${sector.id}_$idx", pair.first, pair.second)
            }
        }
        allSafety.forEach { (id, jp, meaningId) ->
            val distractors = allSafety.filter { it.first != id }.shuffled().take(3).map { it.third }
            val opts = (distractors + meaningId).shuffled()
            prompts += QuizPrompt(
                id = id,
                headlineJp = "🔊 Dengarkan Audio SOP",
                subPromptId = "Dengarkan instruksi kerja SSW lalu pilih arti yang benar:",
                speakTextJp = jp,
                options = opts,
                correctIndex = opts.indexOf(meaningId),
                hintId = "Transkrip: $jp ($meaningId)",
                questionTypeBadge = "CHOUKAI SSW"
            )
        }

        // Dynamic audio comprehension from JLPT & JFT example sentences
        val allSentences = (JlptCurriculum.vocabList + JftSswCurriculum.jftModules.flatMap { it.keyExpressions })
            .distinctBy { it.exampleSentenceJp }
        allSentences.forEach { v ->
            val distractors = allSentences
                .filter { it.id != v.id && it.exampleSentenceId != v.exampleSentenceId }
                .shuffled()
                .take(3)
                .map { it.exampleSentenceId }
            if (distractors.size == 3) {
                val opts = (distractors + v.exampleSentenceId).shuffled()
                prompts += QuizPrompt(
                    id = "ch_sent_${v.id}",
                    headlineJp = "🔊 Dengarkan Kalimat",
                    subPromptId = "Putar audio dan pilih terjemahan kalimat yang tepat:",
                    speakTextJp = v.exampleSentenceJp,
                    options = opts,
                    correctIndex = opts.indexOf(v.exampleSentenceId),
                    hintId = "Kalimat: ${v.exampleSentenceJp} — Kata kunci: ${v.japanese} (${v.meaningId})",
                    questionTypeBadge = "CHOUKAI • ${v.level}"
                )
            }
        }
        return prompts
    }

    private val particleQuestions: List<QuizPrompt> = listOf(
        QuizPrompt(
            "pb_1", "毎日 電車（　）会社へ行きます。",
            "Pilih partikel sarana/transportasi yang tepat:", "毎日電車で会社へ行きます。",
            listOf("で", "を", "が", "の"), 0, "Partikel で menunjukkan alat/sarana transportasi.", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_2", "図書館（　）日本語を勉強します。",
            "Pilih partikel tempat berlangsungnya aktivitas:", "図書館で日本語を勉強します。",
            listOf("に", "で", "へ", "を"), 1, "Partikel で digunakan untuk lokasi berlangsungnya aksi (belajar).", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_3", "朝 7時（　）起きます。",
            "Pilih partikel penanda waktu spesifik:", "朝7時に起きます。",
            listOf("に", "で", "は", "を"), 0, "Partikel に menandai titik waktu yang spesifik (jam 7).", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_4", "コーヒー（　）飲みます。",
            "Pilih partikel objek langsung kata kerja:", "コーヒーを飲みます。",
            listOf("が", "を", "に", "で"), 1, "Partikel を (o) menandai objek langsung dari kata kerja transitif.", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_5", "あした 友達（　）東京へ行きます。",
            "Pilih partikel yang berarti 'bersama dengan':", "あした友達と東京へ行きます。",
            listOf("と", "も", "から", "まで"), 0, "Partikel と menghubungkan partner kegiatan (bersama teman).", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_6", "わたしは 寿司（　）好きです。",
            "Pilih partikel pasangan kata sifat 好き (suka):", "わたしは寿司が好きです。",
            listOf("を", "が", "で", "へ"), 1, "Kata sifat 好き・嫌い・上手・下手 menggunakan partikel が.", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_7", "9時（　）5時まで働きます。",
            "Pilih partikel yang berarti 'mulai dari':", "9時から5時まで働きます。",
            listOf("まで", "から", "より", "ほど"), 1, "から = dari, まで = sampai.", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_8", "部屋に 机（　）あります。",
            "Pilih partikel penanda keberadaan benda mati:", "部屋に机があります。",
            listOf("を", "が", "で", "へ"), 1, "Subjek keberadaan dengan あります/います memakai partikel が.", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_9", "これは わたし（　）教科書です。",
            "Pilih partikel kepemilikan:", "これはわたしの教科書です。",
            listOf("の", "と", "に", "を"), 0, "Partikel の menyatakan kepemilikan (buku milik saya).", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_10", "母（　）手紙を書きました。",
            "Pilih partikel tujuan/penerima (kepada):", "母に手紙を書きました。",
            listOf("に", "で", "を", "が"), 0, "Partikel に menandai penerima surat (kepada Ibu).", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_11", "バス（　）降ります。",
            "Pilih partikel saat turun dari kendaraan:", "バスを降ります。",
            listOf("に", "を", "へ", "と"), 1, "Kata kerja 降ります (turun) memakai partikel を, sedangkan 乗ります (naik) memakai に.", "PARTIKEL N4"
        ),
        QuizPrompt(
            "pb_12", "電車（　）乗って会社へ行きます。",
            "Pilih partikel saat naik kendaraan:", "電車に乗って会社へ行きます。",
            listOf("を", "で", "に", "が"), 2, "乗ります (naik kendaraan) berpasangan dengan partikel に.", "PARTIKEL N4"
        ),
        QuizPrompt(
            "pb_13", "机の上に リンゴ（　）バナナがあります。",
            "Pilih partikel 'dan lain-lain' (menyebut sebagian contoh):", "机の上にリンゴやバナナがあります。",
            listOf("や", "に", "で", "へ"), 0, "Partikel や menyebutkan beberapa contoh benda secara tidak menyeluruh.", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_14", "東京は 大阪（　）大きいです。",
            "Pilih partikel perbandingan 'daripada':", "東京は大阪より大きいです。",
            listOf("より", "から", "まで", "ほど"), 0, "A は B より [Sifat] = A lebih [Sifat] daripada B.", "PARTIKEL N4"
        ),
        QuizPrompt(
            "pb_15", "財布に 500円（　）ありません。",
            "Pilih partikel 'hanya' yang berpasangan dengan bentuk negatif:", "財布に500円しかありません。",
            listOf("だけ", "しか", "も", "まで"), 1, "しか selalu diikuti kata kerja negatif (〜しかありません = hanya ada...).", "PARTIKEL N4"
        ),
        QuizPrompt(
            "pb_16", "日本語は 少し（　）話せます。",
            "Pilih partikel 'hanya/sedikit saja' untuk kalimat positif:", "日本語は少しだけ話せます。",
            listOf("しか", "だけ", "より", "ほど"), 1, "だけ dipakai pada kalimat positif (sedikit saja).", "PARTIKEL N4"
        ),
        QuizPrompt(
            "pb_17", "雨が 降っている（　）、外で遊んでいます。",
            "Pilih partikel penghubung 'padahal / meskipun':", "雨が降っているのに、外で遊んでいます。",
            listOf("ので", "のに", "から", "ため"), 1, "のに menyatakan kontras/kekecewaan ('padahal hujan, malah bermain di luar').", "PARTIKEL N3"
        ),
        QuizPrompt(
            "pb_18", "熱がある（　）、今日は仕事を休みます。",
            "Pilih penghubung sebab-akibat sopan 'karena':", "熱があるので、今日は仕事を休みます。",
            listOf("のに", "ので", "ても", "なら"), 1, "ので menyatakan alasan objektif dan terdengar lebih sopan dibanding から.", "PARTIKEL N4"
        ),
        QuizPrompt(
            "pb_19", "この橋（　）渡ると駅が見えます。",
            "Pilih partikel untuk melewati/menyeberangi ruang:", "この橋を渡ると駅が見えます。",
            listOf("に", "で", "を", "へ"), 2, "Kata kerja gerak melewati ruang (渡る・歩く・通る) menggunakan partikel を.", "PARTIKEL N4"
        ),
        QuizPrompt(
            "pb_20", "来週の金曜日（　）レポートを出してください。",
            "Pilih penanda batas akhir/deadline 'paling lambat':", "来週の金曜日までにレポートを出してください。",
            listOf("まで", "までに", "から", "より"), 1, "までに berarti batas akhir waktu (deadline), sedangkan まで berarti terus berlangsung sampai.", "PARTIKEL N4"
        ),
        QuizPrompt(
            "pb_21", "私も インドネシア人です。彼（　）インドネシア人です。",
            "Pilih partikel yang berarti 'juga':", "彼もインドネシア人です。",
            listOf("は", "が", "も", "を"), 2, "Partikel も menggantikan は/が untuk menyatakan 'juga'.", "PARTIKEL N5"
        ),
        QuizPrompt(
            "pb_22", "仕事の後（　）、スーパーで買い物します。",
            "Pilih partikel penanda urutan 'setelah':", "仕事の後で、スーパーで買い物します。",
            listOf("で", "を", "へ", "と"), 0, "〜の後で (no ato de) = setelah ~.", "PARTIKEL N4"
        )
    )

    private val choukaiScenarioQuestions: List<QuizPrompt> = listOf(
        QuizPrompt(
            "ch_1", "🔊 Tekan Putar Audio",
            "Dengarkan ungkapan kerja ini lalu pilih arti yang tepat:",
            "お先に失礼します。",
            listOf("Permisi, saya pulang duluan", "Selamat pagi semuanya", "Tolong tunggu sebentar", "Terima kasih atas makanannya"),
            0, "お先に失礼します (osaki ni shitsurei shimasu) = pamit pulang lebih dulu di tempat kerja.", "CHOUKAI KERJA"
        ),
        QuizPrompt(
            "ch_2", "🔊 Tekan Putar Audio",
            "Dengarkan ungkapan di rumah sakit/klinik:",
            "昨日から熱とのどの痛みがあります。",
            listOf("Sejak kemarin demam dan sakit tenggorokan", "Saya ingin membeli obat sakit kepala", "Besok saya libur bekerja", "Rumah sakitnya tutup hari ini"),
            0, "熱 (netsu) = demam, のどの痛み (nodo no itami) = sakit tenggorokan.", "CHOUKAI KLINIK"
        ),
        QuizPrompt(
            "ch_3", "🔊 Tekan Putar Audio",
            "Dengarkan instruksi keselamatan kerja SSW:",
            "作業の前に、必ずヘルメットをかぶってください。",
            listOf("Sebelum bekerja, wajib memakai helm pengaman", "Setelah bekerja, rapikan meja", "Dilarang makan di dalam pabrik", "Besok ada pemeriksaan mesin"),
            0, "必ずヘルメットをかぶってください = Wajib kenakan helm sebelum bekerja.", "CHOUKAI SSW"
        ),
        QuizPrompt(
            "ch_4", "🔊 Tekan Putar Audio",
            "Dengarkan pengumuman kereta:",
            "次は新宿です。お出口は左側です。",
            listOf("Stasiun berikutnya Shinjuku, pintu keluar sebelah kiri", "Kereta menuju Shinjuku dibatalkan", "Pintu keluar di sebelah kanan", "Silakan beli tiket di lantai dua"),
            0, "左側 (hidarigawa) = sisi kiri.", "CHOUKAI STASIUN"
        ),
        QuizPrompt(
            "ch_5", "🔊 Tekan Putar Audio",
            "Dengarkan percakapan konbini:",
            "レジ袋はご利用になりますか。",
            listOf("Apakah Anda memerlukan kantong plastik?", "Apakah mau bayar dengan kartu?", "Apakah bentonya mau dipanaskan?", "Total belanjaannya 500 yen"),
            0, "レジ袋 (rejibukuro) = kantong belanja plastik.", "CHOUKAI KONBINI"
        ),
        QuizPrompt(
            "ch_6", "🔊 Tekan Putar Audio",
            "Dengarkan kalimat perawat Kaigo:",
            "ゆっくり深呼吸してくださいね。",
            listOf("Silakan tarik napas dalam-dalam perlahan ya", "Silakan berdiri dengan cepat", "Waktunya minum obat malam", "Air mandinya sudah siap"),
            0, "深呼吸 (shinkokyuu) = tarik napas dalam-dalam.", "CHOUKAI KAIGO"
        ),
        QuizPrompt(
            "ch_7", "🔊 Tekan Putar Audio",
            "Dengarkan kalimat pelayanan restoran:",
            "お待たせいたしました。ご注文のラーメンです。",
            listOf("Maaf menunggu lama, ini ramen pesanan Anda", "Apakah Anda mau tambah nasi?", "Restoran tutup jam sembilan", "Silakan bayar di kasir depan"),
            0, "お待たせいたしました = Mohon maaf telah membuat Anda menunggu.", "CHOUKAI RESTORAN"
        ),
        QuizPrompt(
            "ch_8", "🔊 Tekan Putar Audio",
            "Dengarkan pengumuman cuaca:",
            "午後は雨が降りますから、傘を持って行ったほうがいいですよ。",
            listOf("Sore akan hujan, sebaiknya bawa payung", "Hari ini sangat panas dan cerah", "Besok pagi akan turun salju", "Angin topan akan datang malam ini"),
            0, "傘を持って行ったほうがいい = Sebaiknya membawa payung.", "CHOUKAI HARIAN"
        ),
        QuizPrompt(
            "ch_9", "🔊 Tekan Putar Audio",
            "Dengarkan percakapan di konbini saat beli bento:",
            "お弁当、温めますか。",
            listOf("Apakah bentonya mau dihangatkan?", "Apakah butuh sumpit?", "Apakah ingin bayar tunai?", "Bentonya sudah habis"),
            0, "温めますか (atatamemasu ka) = Apakah mau dipanaskan/dihangatkan?", "CHOUKAI KONBINI"
        ),
        QuizPrompt(
            "ch_10", "🔊 Tekan Putar Audio",
            "Dengarkan informasi di bank / kantor pos:",
            "こちらにお名前とご住所をご記入ください。",
            listOf("Silakan tulis nama dan alamat Anda di sini", "Silakan tanda tangan di halaman belakang", "Kartu ATM Anda tertinggal", "Loket tutup pukul tiga sore"),
            0, "ご記入ください (go-kinyuu kudasai) = mohon diisi/dituliskan.", "CHOUKAI JFT"
        ),
        QuizPrompt(
            "ch_11", "🔊 Tekan Putar Audio",
            "Dengarkan peringatan bencana di Jepang:",
            "地震です。机の下に隠れて、頭を守ってください。",
            listOf("Gempa! Berlindung di bawah meja dan lindungi kepala", "Kebakaran! Segera gunakan lift", "Hujan deras akan turun malam ini", "Latihan evakuasi dimulai besok"),
            0, "頭を守ってください = Tolong lindungi kepala Anda.", "CHOUKAI DARURAT"
        ),
        QuizPrompt(
            "ch_12", "🔊 Tekan Putar Audio",
            "Dengarkan jadwal shift kerja:",
            "明日のシフトは朝八時から夕方五時までです。",
            listOf("Shift besok mulai jam 8 pagi sampai jam 5 sore", "Besok giliran shift malam", "Shift besok diliburkan", "Lembur hari ini dua jam"),
            0, "シフト (shifuto) = jadwal giliran kerja.", "CHOUKAI KERJA"
        ),
        QuizPrompt(
            "ch_13", "🔊 Tekan Putar Audio",
            "Dengarkan percakapan di resepsionis hotel:",
            "チェックアウトは午前十時まででございます。",
            listOf("Check-out paling lambat pukul 10 pagi", "Sarapan dimulai pukul 6 pagi", "Kamar Anda berada di lantai 10", "Kunci kamar harus dititipkan"),
            0, "午前十時まで = sampai pukul 10 pagi.", "CHOUKAI HOTEL"
        ),
        QuizPrompt(
            "ch_14", "🔊 Tekan Putar Audio",
            "Dengarkan instruksi di pabrik makanan:",
            "作業場に入る前に、粘着ローラーでほこりを取ってください。",
            listOf("Sebelum masuk ruang kerja, bersihkan debu dengan roller perekat", "Cuci sepatu di luar gudang", "Matikan lampu sebelum pulang", "Simpan bahan baku di freezer"),
            0, "粘着ローラー (nenchaku rooraa) = roller perekat pembersih debu seragam.", "CHOUKAI SSW"
        ),
        QuizPrompt(
            "ch_15", "🔊 Tekan Putar Audio",
            "Dengarkan cara meminta tolong di tempat kerja:",
            "すみません、もう一度ゆっくり言っていただけますか。",
            listOf("Maaf, bisakah diucapkan sekali lagi dengan pelan?", "Maaf, saya tidak bisa datang hari ini", "Tolong tuliskan di papan tulis", "Terima kasih, saya sudah paham"),
            0, "もう一度ゆっくり = sekali lagi dengan perlahan.", "CHOUKAI JFT"
        ),
        QuizPrompt(
            "ch_16", "🔊 Tekan Putar Audio",
            "Dengarkan aturan pemilahan sampah Jepang:",
            "燃えるゴミは火曜日と金曜日の朝に出してください。",
            listOf("Sampah mudah terbakar dibuang Selasa dan Jumat pagi", "Botol plastik dibuang setiap hari Senin", "Dilarang membuang sampah di pagi hari", "Sampah kardus dikumpulkan hari Minggu"),
            0, "燃えるゴミ (moeru gomi) = sampah yang bisa dibakar.", "CHOUKAI HARIAN"
        )
    )
}
