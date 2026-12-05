package com.example.data.curriculum

import com.example.data.model.ExamBlueprint
import com.example.data.model.ExamQuestion
import kotlin.math.abs
import kotlin.random.Random

/**
 * Mengembangkan seluruh 12 blueprint ujian (JFT-Basic A2, 6 SSW, JLPT N5–N1) menjadi
 * simulasi penuh berjumlah 45–70 soal sesuai kisi-kisi, komposisi seksi, dan durasi resmi.
 * Menggunakan pemilihan distraktor deterministik O(1) agar instant (<5ms) tanpa lag UI.
 */
internal object FullExamExpander {

    private data class SectionTarget(
        val scoringGroup: String,
        val displaySection: String,
        val targetCount: Int
    )

    private data class OfficialProfile(
        val durationMinutes: Int,
        val officialNote: String,
        val sections: List<SectionTarget>
    )

    private val officialProfiles: Map<String, OfficialProfile> = mapOf(
        "JFT_BASIC" to OfficialProfile(
            durationMinutes = 60,
            officialNote = "50 Soal Penuh • 60 Menit • 4 Sesi CBT Resmi (Moji-Goi 12, Kaiwa 12, Choukai 13, Dokkai 13) • Lulus ≥ 200/250",
            sections = listOf(
                SectionTarget("MOJI_GOI", "Moji & Goi", 12),
                SectionTarget("KAIWA", "Kaiwa & Hyougen", 12),
                SectionTarget("CHOUKAI", "Choukai (Audio)", 13),
                SectionTarget("DOKKAI", "Dokkai (Bacaan)", 13)
            )
        ),
        "SSW_KAIGO" to OfficialProfile(
            durationMinutes = 60,
            officialNote = "60 Soal Penuh • 60 Menit • Resmi Prometric (45 Kaigo Skills + 15 Bahasa Jepang Kaigo) • Ambang ganda ≥ 60%",
            sections = listOf(
                SectionTarget("KAIGO_SKILLS", "Kaigo Skills", 45),
                SectionTarget("KAIGO_JP", "Kaigo Japanese", 15)
            )
        ),
        "SSW_FOOD_PROC" to OfficialProfile(
            durationMinutes = 80,
            officialNote = "45 Soal Penuh • 80 Menit • Resmi OTAFF Pabrik Pangan (15 Sanitasi HACCP + 15 Produksi & K3 + 15 Mutu & Benda Asing) • Lulus ≥ 65/100",
            sections = listOf(
                SectionTarget("FP_HYGIENE", "Sanitasi & HACCP", 15),
                SectionTarget("FP_PROCESS", "Produksi & K3", 15),
                SectionTarget("FP_QUALITY", "Mutu & Benda Asing", 15)
            )
        ),
        "SSW_FOOD" to OfficialProfile(
            durationMinutes = 80,
            officialNote = "45 Soal Penuh • 80 Menit • Resmi OTAFF (15 Sanitasi HACCP + 15 Preparasi + 15 Pelayanan) • Lulus ≥ 65/100",
            sections = listOf(
                SectionTarget("FOOD_HYGIENE", "Sanitasi & HACCP", 15),
                SectionTarget("FOOD_PREP", "Preparasi Masakan", 15),
                SectionTarget("FOOD_SERVICE", "Pelayanan Pelanggan", 15)
            )
        ),
        "SSW_AGRI" to OfficialProfile(
            durationMinutes = 60,
            officialNote = "70 Soal Penuh • 60 Menit • Resmi ASAT Pertanian (35 Budidaya & Tanah + 35 Pestisida & K3) • Lulus ≥ 60/100",
            sections = listOf(
                SectionTarget("AGRI_CROP", "Budidaya & Tanah", 35),
                SectionTarget("AGRI_SAFE", "Pestisida & K3", 35)
            )
        ),
        "SSW_TECH" to OfficialProfile(
            durationMinutes = 60,
            officialNote = "45 Soal Penuh • 60 Menit • Resmi SSW Manufaktur (23 Keselamatan K3 + 22 5S, QC & Ho-Ren-So) • Lulus ≥ 65/100",
            sections = listOf(
                SectionTarget("TECH_SAFETY", "Keselamatan K3", 23),
                SectionTarget("TECH_QC", "5S & QC", 22)
            )
        ),
        "SSW_HOTEL" to OfficialProfile(
            durationMinutes = 60,
            officialNote = "45 Soal Penuh • 60 Menit • Resmi SSW Perhotelan (23 Front Desk & Keigo + 22 Housekeeping & K3) • Lulus ≥ 65/100",
            sections = listOf(
                SectionTarget("HOTEL_FRONT", "Front Desk", 23),
                SectionTarget("HOTEL_HOUSE", "Housekeeping", 22)
            )
        ),
        "JLPT_N5" to OfficialProfile(
            durationMinutes = 90,
            officialNote = "55 Soal Penuh • 90 Menit • Pengetahuan Bahasa & Dokkai (40) + Choukai (15) • Lulus ≥ 80/180 (Min. 38/120 & 19/60)",
            sections = listOf(
                SectionTarget("LANG_READ", "Moji-Goi • Bunpou • Dokkai", 40),
                SectionTarget("LISTENING", "Choukai (Audio)", 15)
            )
        ),
        "JLPT_N4" to OfficialProfile(
            durationMinutes = 115,
            officialNote = "55 Soal Penuh • 115 Menit • Pengetahuan Bahasa & Dokkai (40) + Choukai (15) • Lulus ≥ 90/180 (Min. 38/120 & 19/60)",
            sections = listOf(
                SectionTarget("LANG_READ", "Moji-Goi • Bunpou • Dokkai", 40),
                SectionTarget("LISTENING", "Choukai (Audio)", 15)
            )
        ),
        "JLPT_N3" to OfficialProfile(
            durationMinutes = 140,
            officialNote = "60 Soal Penuh • 140 Menit • Goi-Bunpou (25) + Dokkai (17) + Choukai (18) • Lulus ≥ 95/180 (Min. 19/60 tiap seksi)",
            sections = listOf(
                SectionTarget("LANG", "Moji-Goi & Bunpou", 25),
                SectionTarget("READ", "Dokkai (Membaca)", 17),
                SectionTarget("LISTENING", "Choukai (Audio)", 18)
            )
        ),
        "JLPT_N2" to OfficialProfile(
            durationMinutes = 155,
            officialNote = "60 Soal Penuh • 155 Menit • Goi-Bunpou (25) + Dokkai (18) + Choukai (17) • Lulus ≥ 90/180 (Min. 19/60 tiap seksi)",
            sections = listOf(
                SectionTarget("LANG", "Moji-Goi & Bunpou", 25),
                SectionTarget("READ", "Dokkai (Membaca)", 18),
                SectionTarget("LISTENING", "Choukai (Audio)", 17)
            )
        ),
        "JLPT_N1" to OfficialProfile(
            durationMinutes = 170,
            officialNote = "60 Soal Penuh • 170 Menit • Goi-Bunpou (25) + Dokkai (18) + Choukai (17) • Lulus ≥ 100/180 (Min. 19/60 tiap seksi)",
            sections = listOf(
                SectionTarget("LANG", "Moji-Goi & Bunpou", 25),
                SectionTarget("READ", "Dokkai (Membaca)", 18),
                SectionTarget("LISTENING", "Choukai (Audio)", 17)
            )
        )
    )

    // Pre-computed distinct pools (computed once lazily in O(N) instead of O(N^2) per question)
    private val kanjiReadPool by lazy { JlptCurriculum.kanjiList.map { it.exampleReading }.distinct() }
    private val kanjiMeanPool by lazy { JlptCurriculum.kanjiList.map { it.meaningId }.distinct() }
    private val vocabMeanPool by lazy { KotobaBank.allVocab.map { it.meaningId }.distinct() }
    private val vocabReadPool by lazy { KotobaBank.allVocab.map { "${it.reading} (${it.romaji})" }.distinct() }
    private val vocabSentencePool by lazy { KotobaBank.allVocab.map { it.exampleSentenceId }.distinct() }
    private val grammarMeanPool by lazy { JlptCurriculum.grammarList.map { it.meaningId }.distinct() }
    private val grammarPatternPool by lazy { JlptCurriculum.grammarList.map { it.pattern }.distinct() }
    private val allConvLines by lazy { ConversationBank.scenarios.flatMap { sc -> sc.lines.map { sc to it } } }
    private val convMeanPool by lazy { allConvLines.map { it.second.meaningId }.distinct() }
    private val allSswVocab by lazy { JftSswCurriculum.sswSectors.flatMap { it.vocabList } + KotobaBank.allVocab }
    private val sswMeanPool by lazy { allSswVocab.map { it.meaningId }.distinct() }
    private val sswReadPool by lazy { allSswVocab.map { "${it.reading} (${it.romaji})" }.distinct() }
    private val allSafetyPhrases by lazy { JftSswCurriculum.sswSectors.flatMap { s -> s.safetyPhrases.map { s.code to it } } }
    private val safetyMeanPool by lazy { allSafetyPhrases.map { it.second.second }.distinct() }

    /**
     * Picks [count] distinct distractors from [pool] in O(1) deterministic steps without copying or shuffling [pool].
     */
    private fun pickDistractors(
        pool: List<String>,
        exclude: String,
        seed: Int,
        count: Int = 3
    ): List<String> {
        val n = pool.size
        if (n <= count) return emptyList()
        val picked = ArrayList<String>(count)
        val start = abs(seed) % n
        val step = 1 + (abs(seed / 7) % (n - 1).coerceAtLeast(1))
        var cursor = start
        var attempts = 0
        while (picked.size < count && attempts < n) {
            val cand = pool[cursor]
            if (cand != exclude && cand !in picked) {
                picked.add(cand)
            }
            cursor = (cursor + step) % n
            attempts++
        }
        // Fallback linear scan if stride hit a cycle
        if (picked.size < count) {
            for (i in 0 until n) {
                val cand = pool[(start + i) % n]
                if (cand != exclude && cand !in picked) {
                    picked.add(cand)
                    if (picked.size == count) break
                }
            }
        }
        return picked
    }

    fun expand(base: ExamBlueprint): ExamBlueprint {
        val profile = officialProfiles[base.examType] ?: return base
        val usedPrompts = HashSet<String>(128)
        val usedIds = HashSet<String>(128)
        val curatedAll = (ExtraExamQuestionPool.forExam(base.examType) + ExtraSswQuestionPool.forSector(base.examType))
            .mapIndexed { idx, seed -> seed.toExamQuestion("${base.examType.lowercase()}_cur_${idx + 1}") }

        val finalQuestions = ArrayList<ExamQuestion>(72)
        profile.sections.forEach { secTarget ->
            val sectionList = ArrayList<ExamQuestion>(secTarget.targetCount)

            fun tryAdd(q: ExamQuestion): Boolean {
                if (sectionList.size >= secTarget.targetCount) return false
                val normKey = "${q.scoringGroup}|${q.japanesePrompt.trim()}|${q.promptId.trim()}"
                if (!usedPrompts.add(normKey)) return false
                var uniqueId = q.id
                var bump = 1
                while (!usedIds.add(uniqueId)) {
                    uniqueId = "${q.id}_$bump"
                    bump++
                }
                sectionList.add(if (uniqueId == q.id) q else q.copy(id = uniqueId))
                return true
            }

            base.questions.forEach { if (it.scoringGroup == secTarget.scoringGroup) tryAdd(it) }
            curatedAll.forEach { if (it.scoringGroup == secTarget.scoringGroup) tryAdd(it) }

            if (sectionList.size < secTarget.targetCount) {
                val needed = secTarget.targetCount - sectionList.size + 10
                val synthesized = synthesizeForSection(
                    examType = base.examType,
                    secTarget = secTarget,
                    needed = needed
                )
                for (q in synthesized) {
                    tryAdd(q)
                    if (sectionList.size >= secTarget.targetCount) break
                }
            }

            finalQuestions.addAll(sectionList)
        }

        return base.copy(
            durationMinutes = profile.durationMinutes,
            officialBlueprintNote = profile.officialNote,
            questions = finalQuestions
        )
    }

    private fun synthesizeForSection(
        examType: String,
        secTarget: SectionTarget,
        needed: Int
    ): List<ExamQuestion> {
        val limit = needed.coerceAtLeast(16)
        val out = ArrayList<ExamQuestion>(limit)
        val grp = secTarget.scoringGroup
        val sec = secTarget.displaySection
        val levelTag = when (examType) {
            "JLPT_N5" -> "N5"
            "JLPT_N4" -> "N4"
            "JLPT_N3" -> "N3"
            "JLPT_N2" -> "N2"
            "JLPT_N1" -> "N1"
            "JFT_BASIC" -> "JFT_A2"
            else -> "SSW"
        }

        when {
            grp == "CHOUKAI" || grp == "LISTENING" -> {
                out += buildAudioDialogueQuestions(examType, sec, grp, levelTag, limit)
                if (out.size < limit) out += buildAudioSentenceQuestions(examType, sec, grp, levelTag, limit - out.size)
            }
            grp == "DOKKAI" || grp == "READ" -> {
                out += buildReadingComprehensionQuestions(examType, sec, grp, levelTag, limit)
                if (out.size < limit) out += buildGrammarContextQuestions(examType, sec, grp, levelTag, limit - out.size)
                if (out.size < limit) out += buildVocabContextQuestions(examType, sec, grp, levelTag, limit - out.size)
            }
            grp == "KAIWA" -> {
                out += buildConversationResponseQuestions(examType, sec, grp, limit)
                if (out.size < limit) out += buildGrammarContextQuestions(examType, sec, grp, "N4", limit - out.size)
                if (out.size < limit) out += buildSafetyAndWorkPhraseQuestions(examType, sec, grp, null, limit - out.size)
            }
            examType.startsWith("SSW_") -> {
                out += buildSswSectorQuestions(examType, sec, grp, limit)
                if (out.size < limit) out += buildSafetyAndWorkPhraseQuestions(examType, sec, grp, examType, limit - out.size)
                if (out.size < limit) out += buildAudioDialogueQuestions(examType, sec, grp, "SSW", limit - out.size)
                if (out.size < limit) out += buildVocabContextQuestions(examType, sec, grp, "SSW", limit - out.size)
                if (out.size < limit) out += buildKanjiQuestions(examType, sec, grp, "N4", limit - out.size)
                if (out.size < limit) out += buildGrammarContextQuestions(examType, sec, grp, "N4", limit - out.size)
            }
            else -> {
                val slice = (limit / 3).coerceAtLeast(8)
                out += buildKanjiQuestions(examType, sec, grp, levelTag, slice)
                out += buildVocabContextQuestions(examType, sec, grp, levelTag, slice)
                out += buildGrammarContextQuestions(examType, sec, grp, levelTag, slice)
                if (grp == "LANG_READ" && out.size < limit) {
                    out += buildReadingComprehensionQuestions(examType, sec, grp, levelTag, limit - out.size)
                }
            }
        }
        return out
    }

    private fun buildKanjiQuestions(
        examType: String,
        sec: String,
        grp: String,
        levelTag: String,
        maxCount: Int
    ): List<ExamQuestion> {
        val allKanji = JlptCurriculum.kanjiList
        val prioritized = (allKanji.filter { it.level == levelTag } +
            allKanji.filter { it.level != levelTag }).distinctBy { it.character }
        val result = ArrayList<ExamQuestion>(maxCount)
        for ((idx, kj) in prioritized.withIndex()) {
            if (result.size >= maxCount) break
            val distractorsRead = pickDistractors(kanjiReadPool, kj.exampleReading, kj.id.hashCode() + idx * 17)
            if (distractorsRead.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_kj_r_${kj.id}",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Moji-Goi • Cara Baca Kanji (漢字読み)",
                    promptId = "Bagaimana cara membaca kata ber-Kanji berikut dalam Hiragana?",
                    japanesePrompt = "【${kj.exampleJp}】（Kanji inti: ${kj.character}）",
                    correct = kj.exampleReading,
                    distractors = distractorsRead,
                    explanationId = "${kj.exampleJp} dibaca ${kj.exampleReading} = ${kj.exampleMeaning}. Kanji ${kj.character} (${kj.level}): On '${kj.onyomi}', Kun '${kj.kunyomi}' (${kj.meaningId})."
                )
            }
            if (result.size >= maxCount) break
            val distractorsMean = pickDistractors(kanjiMeanPool, kj.meaningId, kj.id.hashCode() * 7 + idx * 23)
            if (distractorsMean.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_kj_m_${kj.id}",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Moji-Goi • Makna Kanji (漢字の意味)",
                    promptId = "Apa arti utama dari Kanji berikut?",
                    japanesePrompt = "【${kj.character}】　Contoh kata: ${kj.exampleJp}（${kj.exampleReading}）",
                    correct = kj.meaningId,
                    distractors = distractorsMean,
                    explanationId = "Kanji ${kj.character} berarti '${kj.meaningId}' (On: ${kj.onyomi} / Kun: ${kj.kunyomi}). Contoh: ${kj.exampleJp} = ${kj.exampleMeaning}."
                )
            }
        }
        return result
    }

    private fun buildVocabContextQuestions(
        examType: String,
        sec: String,
        grp: String,
        levelTag: String,
        maxCount: Int
    ): List<ExamQuestion> {
        val allVocab = KotobaBank.allVocab
        val prioritized = (allVocab.filter { it.level == levelTag } +
            allVocab.filter { it.level != levelTag }).distinctBy { it.japanese }
        val result = ArrayList<ExamQuestion>(maxCount)
        for ((idx, vc) in prioritized.withIndex()) {
            if (result.size >= maxCount) break
            val distractorsMeaning = pickDistractors(vocabMeanPool, vc.meaningId, vc.id.hashCode() + idx * 13)
            if (distractorsMeaning.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_vc_m_${vc.id}",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Moji-Goi • Makna Kosakata (語彙の意味)",
                    promptId = "Apa arti kata bertanda 【　】 pada kalimat berikut?",
                    japanesePrompt = "【${vc.japanese}】\nContoh: ${vc.exampleSentenceJp}",
                    correct = vc.meaningId,
                    distractors = distractorsMeaning,
                    explanationId = "${vc.japanese} (${vc.reading} / ${vc.romaji}) = ${vc.meaningId}. Terjemahan: ${vc.exampleSentenceId}"
                )
            }
            if (result.size >= maxCount) break
            if (vc.japanese != vc.reading) {
                val correctRead = "${vc.reading} (${vc.romaji})"
                val distractorsRead = pickDistractors(vocabReadPool, correctRead, vc.id.hashCode() * 19 + idx * 11)
                if (distractorsRead.size == 3) {
                    result += makeShuffled(
                        id = "${examType.lowercase()}_vc_r_${vc.id}",
                        section = sec,
                        scoringGroup = grp,
                        subTypeLabel = "Moji-Goi • Cara Baca Kosakata (読み)",
                        promptId = "Pilih cara baca paling tepat untuk kata dalam kalimat ini:",
                        japanesePrompt = "${vc.exampleSentenceJp}\nKata yang ditanyakan: 【${vc.japanese}】",
                        correct = correctRead,
                        distractors = distractorsRead,
                        explanationId = "${vc.japanese} dibaca ${vc.reading} (${vc.romaji}) yang berarti '${vc.meaningId}'."
                    )
                }
            }
        }
        return result
    }

    private fun buildGrammarContextQuestions(
        examType: String,
        sec: String,
        grp: String,
        levelTag: String,
        maxCount: Int
    ): List<ExamQuestion> {
        val allGrammar = JlptCurriculum.grammarList
        val prioritized = (allGrammar.filter { it.level == levelTag } +
            allGrammar.filter { it.level != levelTag }).distinctBy { it.pattern }
        val result = ArrayList<ExamQuestion>(maxCount)
        for ((idx, gr) in prioritized.withIndex()) {
            if (result.size >= maxCount) break
            val distractors = pickDistractors(grammarMeanPool, gr.meaningId, gr.id.hashCode() + idx * 17)
            if (distractors.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_gr_m_${gr.id}",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Bunpou • Fungsi Pola Kalimat (文法形式)",
                    promptId = "Apa makna dan fungsi pola tata bahasa 【${gr.pattern}】 pada contoh kalimat ini?",
                    japanesePrompt = "${gr.exampleJp}\nPola: ${gr.pattern} (${gr.reading})",
                    correct = gr.meaningId,
                    distractors = distractors,
                    explanationId = "${gr.pattern} (${gr.level}) = ${gr.meaningId}. Rumus: ${gr.formula}. Arti contoh: ${gr.exampleId}"
                )
            }
            if (result.size >= maxCount) break
            val patternDistractors = pickDistractors(grammarPatternPool, gr.pattern, gr.id.hashCode() * 23 + idx * 7)
            if (patternDistractors.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_gr_p_${gr.id}",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Bunpou • Pemilihan Pola (文法選択)",
                    promptId = "Pola tata bahasa Jepang mana yang tepat untuk menyatakan: “${gr.meaningId}”?",
                    japanesePrompt = "Terjemahan target: 「${gr.exampleId}」",
                    correct = gr.pattern,
                    distractors = patternDistractors,
                    explanationId = "${gr.pattern} (${gr.reading}) digunakan untuk '${gr.meaningId}'. Contoh: ${gr.exampleJp}"
                )
            }
        }
        return result
    }

    private fun buildReadingComprehensionQuestions(
        examType: String,
        sec: String,
        grp: String,
        levelTag: String,
        maxCount: Int
    ): List<ExamQuestion> {
        val allVocab = KotobaBank.allVocab
        val prioritized = (allVocab.filter { it.level == levelTag } +
            allVocab.filter { it.level != levelTag }).distinctBy { it.exampleSentenceJp }
        val result = ArrayList<ExamQuestion>(maxCount)
        for ((idx, vc) in prioritized.withIndex()) {
            if (result.size >= maxCount) break
            val distractors = pickDistractors(vocabSentencePool, vc.exampleSentenceId, vc.id.hashCode() * 29 + idx * 13)
            if (distractors.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_rd_${vc.id}",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Dokkai • Pemahaman Kalimat (内容理解)",
                    promptId = "Baca kutipan kalimat/memo Jepang berikut. Pernyataan mana yang paling sesuai isinya?",
                    japanesePrompt = "【文章】\n${vc.exampleSentenceJp}",
                    correct = vc.exampleSentenceId,
                    distractors = distractors,
                    explanationId = "Kalimat '${vc.exampleSentenceJp}' berarti: ${vc.exampleSentenceId}. Kata kunci: ${vc.japanese} (${vc.reading}) = ${vc.meaningId}."
                )
            }
        }
        return result
    }

    private fun buildConversationResponseQuestions(
        examType: String,
        sec: String,
        grp: String,
        maxCount: Int
    ): List<ExamQuestion> {
        val result = ArrayList<ExamQuestion>(maxCount)
        for ((idx, pair) in allConvLines.withIndex()) {
            if (result.size >= maxCount) break
            val (sc, line) = pair
            val distractors = pickDistractors(convMeanPool, line.meaningId, line.japanese.hashCode() + idx * 11)
            if (distractors.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_kw_${sc.id}_$idx",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Kaiwa • Ungkapan Situasional (${sc.category})",
                    promptId = "Dalam situasi '${sc.titleId}', apa maksud ucapan ${line.speaker} berikut?",
                    japanesePrompt = "${line.speaker}：「${line.japanese}」",
                    correct = line.meaningId,
                    distractors = distractors,
                    explanationId = "「${line.japanese}」(${line.romaji}) berarti: ${line.meaningId}. Tips: ${sc.culturalTipId}"
                )
            }
        }
        return result
    }

    private fun buildAudioDialogueQuestions(
        examType: String,
        sec: String,
        grp: String,
        levelTag: String,
        maxCount: Int
    ): List<ExamQuestion> {
        val prioritized = if (levelTag == "SSW") {
            allConvLines.sortedByDescending { it.first.category.contains("SSW") }
        } else allConvLines
        val result = ArrayList<ExamQuestion>(maxCount)
        for ((idx, pair) in prioritized.withIndex()) {
            if (result.size >= maxCount) break
            val (sc, line) = pair
            val distractors = pickDistractors(convMeanPool, line.meaningId, line.japanese.hashCode() * 31 + idx * 17)
            if (distractors.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_aud_d_${sc.id}_$idx",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Choukai • Pemahaman Audio (${sc.titleId})",
                    promptId = "Putar audio percakapan bahasa Jepang berikut! Apa maksud pembicara?",
                    japanesePrompt = "音声を聞いて、話し手の言っている内容として正しいものを選んでください。",
                    audioScriptJp = line.japanese,
                    correct = line.meaningId,
                    distractors = distractors,
                    explanationId = "Transkrip: 「${line.japanese}」 (${line.romaji}) = ${line.meaningId}."
                )
            }
        }
        return result
    }

    private fun buildAudioSentenceQuestions(
        examType: String,
        sec: String,
        grp: String,
        levelTag: String,
        maxCount: Int
    ): List<ExamQuestion> {
        val allVocab = KotobaBank.allVocab
        val prioritized = (allVocab.filter { it.level == levelTag } + allVocab).distinctBy { it.exampleSentenceJp }
        val result = ArrayList<ExamQuestion>(maxCount)
        for ((idx, vc) in prioritized.withIndex()) {
            if (result.size >= maxCount) break
            val distractors = pickDistractors(vocabSentencePool, vc.exampleSentenceId, vc.id.hashCode() * 37 + idx * 11)
            if (distractors.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_aud_s_${vc.id}",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Choukai • Informasi Kunci Audio (ポイント理解)",
                    promptId = "Putar audio kalimat bahasa Jepang berikut dan pilih informasi yang tepat!",
                    japanesePrompt = "音声を聞いて、正しい内容を選んでください。",
                    audioScriptJp = vc.exampleSentenceJp,
                    correct = vc.exampleSentenceId,
                    distractors = distractors,
                    explanationId = "Audio: 「${vc.exampleSentenceJp}」 = ${vc.exampleSentenceId} (Kata kunci: ${vc.japanese} / ${vc.reading})."
                )
            }
        }
        return result
    }

    private fun buildSswSectorQuestions(
        examType: String,
        sec: String,
        grp: String,
        maxCount: Int
    ): List<ExamQuestion> {
        val sector = JftSswCurriculum.sswSectors.firstOrNull { it.code == examType } ?: return emptyList()
        val result = ArrayList<ExamQuestion>(maxCount)
        for ((idx, vc) in sector.vocabList.withIndex()) {
            if (result.size >= maxCount) break
            val distractorsMeaning = pickDistractors(sswMeanPool, vc.meaningId, vc.id.hashCode() + idx * 7)
            if (distractorsMeaning.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_ssw_m_${vc.id}",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Istilah Kerja ${sector.titleId.substringBefore(" (")}",
                    promptId = "Dalam standar kerja ${sector.titleId}, apa arti istilah 【${vc.japanese}】?",
                    japanesePrompt = "【${vc.japanese}】（${vc.reading}）\nContoh SOP: ${vc.exampleSentenceJp}",
                    correct = vc.meaningId,
                    distractors = distractorsMeaning,
                    explanationId = "${vc.japanese} (${vc.romaji}) = ${vc.meaningId}. Contoh: ${vc.exampleSentenceId}"
                )
            }
            if (result.size >= maxCount) break
            if (vc.japanese != vc.reading) {
                val correctRead = "${vc.reading} (${vc.romaji})"
                val distractorsRead = pickDistractors(sswReadPool, correctRead, vc.id.hashCode() * 13 + idx * 19)
                if (distractorsRead.size == 3) {
                    result += makeShuffled(
                        id = "${examType.lowercase()}_ssw_r_${vc.id}",
                        section = sec,
                        scoringGroup = grp,
                        subTypeLabel = "Cara Baca Istilah SSW (専門用語読み)",
                        promptId = "Bagaimana cara membaca istilah lapangan SSW berikut?",
                        japanesePrompt = "【${vc.japanese}】\nArti: ${vc.meaningId}",
                        correct = correctRead,
                        distractors = distractorsRead,
                        explanationId = "${vc.japanese} dibaca ${vc.reading} (${vc.romaji}) = ${vc.meaningId}."
                    )
                }
            }
        }
        return result
    }

    private fun buildSafetyAndWorkPhraseQuestions(
        examType: String,
        sec: String,
        grp: String,
        sectorCode: String?,
        maxCount: Int
    ): List<ExamQuestion> {
        val prioritized = if (sectorCode != null) {
            allSafetyPhrases.sortedByDescending { it.first == sectorCode }
        } else allSafetyPhrases
        val result = ArrayList<ExamQuestion>(maxCount)
        for ((idx, item) in prioritized.withIndex()) {
            if (result.size >= maxCount) break
            val (code, pair) = item
            val (jp, mean) = pair
            val distractors = pickDistractors(safetyMeanPool, mean, jp.hashCode() + idx * 5)
            if (distractors.size == 3) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_sop_${code.lowercase()}_$idx",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Frasa SOP & Komunikasi Kerja",
                    promptId = "Apa arti ungkapan SOP/keselamatan kerja Jepang berikut?",
                    japanesePrompt = "「$jp」",
                    audioScriptJp = jp,
                    correct = mean,
                    distractors = distractors,
                    explanationId = "「$jp」 berarti: $mean"
                )
            }
        }
        return result
    }

    private fun makeShuffled(
        id: String,
        section: String,
        scoringGroup: String,
        subTypeLabel: String,
        promptId: String,
        japanesePrompt: String,
        correct: String,
        distractors: List<String>,
        explanationId: String,
        audioScriptJp: String? = null
    ): ExamQuestion {
        val opts = (listOf(correct) + distractors).distinct().take(4)
        val rng = Random(id.hashCode() * 31 + japanesePrompt.hashCode())
        val indexed = opts.mapIndexed { i, text -> i to text }.shuffled(rng)
        val correctIdx = indexed.indexOfFirst { it.first == 0 }.coerceAtLeast(0)
        return ExamQuestion(
            id = id,
            section = section,
            scoringGroup = scoringGroup,
            subTypeLabel = subTypeLabel,
            promptId = promptId,
            japanesePrompt = japanesePrompt,
            audioScriptJp = audioScriptJp,
            options = indexed.map { it.second },
            correctIndex = correctIdx,
            explanationId = explanationId
        )
    }
}
