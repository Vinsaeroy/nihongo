package com.example.data.curriculum

import com.example.data.model.QuizGameMode
import com.example.data.model.QuizPrompt

object QuizGameBank {

    fun buildSession(mode: QuizGameMode, count: Int = 10): List<QuizPrompt> {
        return when (mode) {
            QuizGameMode.KANA_SPRINT -> buildKanaSprint(count)
            QuizGameMode.KANJI_MATCH -> buildKanjiMatch(count)
            QuizGameMode.PARTICLE_BUILDER -> particleQuestions.shuffled().take(count)
            QuizGameMode.CHOUKAI_EAR -> choukaiQuestions.shuffled().take(count)
            QuizGameMode.VOCAB_BLITZ -> buildVocabBlitz(count)
        }
    }

    private fun buildKanaSprint(count: Int): List<QuizPrompt> {
        val pool = KanaCurriculum.seionList + KanaCurriculum.dakutenList
        return pool.shuffled().take(count).mapIndexed { idx, target ->
            val useKatakana = idx % 2 == 1
            val symbol = if (useKatakana) target.katakana else target.hiragana
            val scriptLabel = if (useKatakana) "Katakana" else "Hiragana"
            val distractors = pool
                .filter { it.romaji != target.romaji }
                .shuffled()
                .take(3)
                .map { it.romaji }
            val allOptions = (distractors + target.romaji).shuffled()
            QuizPrompt(
                id = "ks_${target.id}_$idx",
                headlineJp = symbol,
                subPromptId = "Pilih bacaan Romaji $scriptLabel yang tepat:",
                speakTextJp = target.hiragana,
                options = allOptions,
                correctIndex = allOptions.indexOf(target.romaji),
                hintId = target.mnemonic
            )
        }
    }

    private fun buildKanjiMatch(count: Int): List<QuizPrompt> {
        val pool = JlptCurriculum.kanjiList
        return pool.shuffled().take(count).mapIndexed { idx, target ->
            val correctText = "${target.meaningId} (${target.exampleReading})"
            val distractors = pool
                .filter { it.id != target.id }
                .shuffled()
                .take(3)
                .map { "${it.meaningId} (${it.exampleReading})" }
            val allOptions = (distractors + correctText).shuffled()
            QuizPrompt(
                id = "km_${target.id}_$idx",
                headlineJp = "${target.character}  •  ${target.exampleJp}",
                subPromptId = "JLPT ${target.level} — Pilih arti Kanji & contoh bacaannya:",
                speakTextJp = target.exampleJp,
                options = allOptions,
                correctIndex = allOptions.indexOf(correctText),
                hintId = "On: ${target.onyomi} | Kun: ${target.kunyomi} (${target.exampleMeaning})"
            )
        }
    }

    private fun buildVocabBlitz(count: Int): List<QuizPrompt> {
        val allVocab = JlptCurriculum.vocabList +
            JftSswCurriculum.jftModules.flatMap { it.keyExpressions } +
            JftSswCurriculum.sswSectors.flatMap { it.vocabList }
        return allVocab.shuffled().take(count).mapIndexed { idx, target ->
            val distractors = allVocab
                .filter { it.id != target.id }
                .shuffled()
                .take(3)
                .map { it.meaningId }
            val allOptions = (distractors + target.meaningId).shuffled()
            QuizPrompt(
                id = "vb_${target.id}_$idx",
                headlineJp = "${target.japanese}\n(${target.reading})",
                subPromptId = "[${target.level}] Pilih arti bahasa Indonesia yang tepat:",
                speakTextJp = target.japanese,
                options = allOptions,
                correctIndex = allOptions.indexOf(target.meaningId),
                hintId = target.exampleSentenceJp
            )
        }
    }

    private val particleQuestions: List<QuizPrompt> = listOf(
        QuizPrompt(
            "pb_1", "毎日 電車（　）会社へ行きます。",
            "Pilih partikel sarana/transportasi yang tepat:", "毎日電車で会社へ行きます。",
            listOf("で", "を", "が", "の"), 0, "Partikel で menunjukkan alat/sarana transportasi."
        ),
        QuizPrompt(
            "pb_2", "図書館（　）日本語を勉強します。",
            "Pilih partikel tempat berlangsungnya aktivitas:", "図書館で日本語を勉強します。",
            listOf("に", "で", "へ", "を"), 1, "Partikel で digunakan untuk lokasi berlangsungnya aksi (belajar)."
        ),
        QuizPrompt(
            "pb_3", "朝 7時（　）起きます。",
            "Pilih partikel penanda waktu spesifik:", "朝7時に起きます。",
            listOf("に", "で", "は", "を"), 0, "Partikel に menandai titik waktu yang spesifik (jam 7)."
        ),
        QuizPrompt(
            "pb_4", "コーヒー（　）飲みます。",
            "Pilih partikel objek langsung kata kerja:", "コーヒーを飲みます。",
            listOf("が", "を", "に", "で"), 1, "Partikel を (o) menandai objek langsung dari kata kerja transitif."
        ),
        QuizPrompt(
            "pb_5", "あした 友達（　）東京へ行きます。",
            "Pilih partikel yang berarti 'bersama dengan':", "あした友達と東京へ行きます。",
            listOf("と", "も", "から", "まで"), 0, "Partikel と menghubungkan partner kegiatan (bersama teman)."
        ),
        QuizPrompt(
            "pb_6", "わたしは 寿司（　）好きです。",
            "Pilih partikel pasangan kata sifat 好き (suka):", "わたしは寿司が好きです。",
            listOf("を", "が", "で", "へ"), 1, "Kata sifat 好き・嫌い・上手・下手 menggunakan partikel が."
        ),
        QuizPrompt(
            "pb_7", "9時（　）5時まで働きます。",
            "Pilih partikel yang berarti 'mulai dari':", "9時から5時まで働きます。",
            listOf("まで", "から", "より", "ほど"), 1, "から = dari, まで = sampai."
        ),
        QuizPrompt(
            "pb_8", "部屋に 机（　）あります。",
            "Pilih partikel penanda keberadaan benda mati:", "部屋に机があります。",
            listOf("を", "が", "で", "へ"), 1, "Subjek keberadaan dengan あります/います memakai partikel が."
        ),
        QuizPrompt(
            "pb_9", "これは わたし（　）教科書です。",
            "Pilih partikel kepemilikan:", "これはわたしの教科書です。",
            listOf("の", "と", "に", "を"), 0, "Partikel の menyatakan kepemilikan (buku milik saya)."
        ),
        QuizPrompt(
            "pb_10", "母（　）手紙を書きました。",
            "Pilih partikel tujuan/penerima (kepada):", "母に手紙を書きました。",
            listOf("に", "で", "を", "が"), 0, "Partikel に menandai penerima surat (kepada Ibu)."
        )
    )

    private val choukaiQuestions: List<QuizPrompt> = listOf(
        QuizPrompt(
            "ch_1", "🔊 Tekan Putar Audio",
            "Dengarkan kalimat Jepang ini lalu pilih arti yang tepat:",
            "お先に失礼します。",
            listOf("Permisi, saya pulang duluan", "Selamat pagi semuanya", "Tolong tunggu sebentar", "Terima kasih atas makanannya"),
            0, "お先に失礼します (osaki ni shitsurei shimasu) = pamit pulang lebih dulu di tempat kerja."
        ),
        QuizPrompt(
            "ch_2", "🔊 Tekan Putar Audio",
            "Dengarkan ungkapan di rumah sakit/klinik:",
            "昨日から熱とのどの痛みがあります。",
            listOf("Sejak kemarin demam dan sakit tenggorokan", "Saya ingin membeli obat sakit kepala", "Besok saya libur bekerja", "Rumah sakitnya tutup hari ini"),
            0, "熱 (netsu) = demam, のどの痛み (nodo no itami) = sakit tenggorokan."
        ),
        QuizPrompt(
            "ch_3", "🔊 Tekan Putar Audio",
            "Dengarkan instruksi keselamatan kerja SSW:",
            "作業の前に、必ずヘルメットをかぶってください。",
            listOf("Sebelum bekerja, wajib memakai helm pengaman", "Setelah bekerja, rapikan meja", "Dilarang makan di dalam pabrik", "Besok ada pemeriksaan mesin"),
            0, "必ずヘルメットをかぶってください = Wajib kenakan helm sebelum bekerja."
        ),
        QuizPrompt(
            "ch_4", "🔊 Tekan Putar Audio",
            "Dengarkan pengumuman kereta:",
            "次は新宿です。お出口は左側です。",
            listOf("Stasiun berikutnya Shinjuku, pintu keluar sebelah kiri", "Kereta menuju Shinjuku dibatalkan", "Pintu keluar di sebelah kanan", "Silakan beli tiket di lantai dua"),
            0, "左側 (hidarigawa) = sisi kiri."
        ),
        QuizPrompt(
            "ch_5", "🔊 Tekan Putar Audio",
            "Dengarkan percakapan konbini:",
            "レジ袋はご利用になりますか。",
            listOf("Apakah Anda memerlukan kantong plastik?", "Apakah mau bayar dengan kartu?", "Apakah bentonya mau dipanaskan?", "Total belanjaannya 500 yen"),
            0, "レジ袋 (rejibukuro) = kantong belanja plastik."
        ),
        QuizPrompt(
            "ch_6", "🔊 Tekan Putar Audio",
            "Dengarkan kalimat Kaigo:",
            "ゆっくり深呼吸してくださいね。",
            listOf("Silakan tarik napas dalam-dalam perlahan ya", "Silakan berdiri dengan cepat", "Waktunya minum obat malam", "Air mandinya sudah siap"),
            0, "深呼吸 (shinkokyuu) = tarik napas dalam-dalam."
        ),
        QuizPrompt(
            "ch_7", "🔊 Tekan Putar Audio",
            "Dengarkan kalimat restoran:",
            "お待たせいたしました。ご注文のラーメンです。",
            listOf("Maaf menunggu lama, ini ramen pesanan Anda", "Apakah Anda mau tambah nasi?", "Restoran tutup jam sembilan", "Silakan bayar di kasir depan"),
            0, "お待たせいたしました = Mohon maaf telah membuat Anda menunggu."
        ),
        QuizPrompt(
            "ch_8", "🔊 Tekan Putar Audio",
            "Dengarkan pengumuman cuaca:",
            "午後は雨が降りますから、傘を持って行ったほうがいいですよ。",
            listOf("Sore akan hujan, sebaiknya bawa payung", "Hari ini sangat panas dan cerah", "Besok pagi akan turun salju", "Angin topan akan datang malam ini"),
            0, "傘を持って行ったほうがいい = Sebaiknya membawa payung."
        )
    )
}
