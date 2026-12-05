package com.example.data.curriculum

import com.example.data.model.ExamBlueprint
import com.example.data.model.ExamQuestion
import com.example.data.model.GrammarEntry
import com.example.data.model.KanjiEntry
import com.example.data.model.VocabEntry
import kotlin.random.Random

/**
 * Mengembangkan seluruh 11 blueprint ujian (JFT-Basic A2, 5 SSW, JLPT N5–N1) menjadi
 * simulasi penuh berjumlah 45–70 soal sesuai kisi-kisi, komposisi seksi, dan durasi resmi:
 * - JFT-Basic A2: 50 soal • 60 menit (Moji-Goi 12, Kaiwa 12, Choukai 13, Dokkai 13)
 * - SSW Kaigo: 60 soal • 60 menit (Skills 45, Kaigo JP 15)
 * - SSW Gaishoku/Restoran: 45 soal • 80 menit (Sanitasi 15, Preparasi 15, Pelayanan 15)
 * - SSW Nougyou/Pertanian ASAT: 70 soal • 60 menit (Budidaya 35, Pestisida & K3 35)
 * - SSW Seizou/Manufaktur: 45 soal • 60 menit (K3 23, 5S & QC 22)
 * - SSW Shukuhaku/Perhotelan: 45 soal • 60 menit (Front Desk 23, Housekeeping 22)
 * - JLPT N5: 55 soal • 90 menit (Pengetahuan Bahasa & Dokkai 40, Choukai 15)
 * - JLPT N4: 55 soal • 115 menit (Pengetahuan Bahasa & Dokkai 40, Choukai 15)
 * - JLPT N3: 60 soal • 140 menit (Goi & Bunpou 25, Dokkai 17, Choukai 18)
 * - JLPT N2: 60 soal • 155 menit (Goi & Bunpou 25, Dokkai 18, Choukai 17)
 * - JLPT N1: 60 soal • 170 menit (Goi & Bunpou 25, Dokkai 18, Choukai 17)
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

    fun expand(base: ExamBlueprint): ExamBlueprint {
        val profile = officialProfiles[base.examType] ?: return base
        val usedPrompts = HashSet<String>()
        val usedIds = HashSet<String>()
        val curatedAll = (ExtraExamQuestionPool.forExam(base.examType) + ExtraSswQuestionPool.forSector(base.examType))
            .mapIndexed { idx, seed -> seed.toExamQuestion("${base.examType.lowercase()}_cur_${idx + 1}") }

        val finalQuestions = mutableListOf<ExamQuestion>()
        profile.sections.forEach { secTarget ->
            val sectionList = mutableListOf<ExamQuestion>()

            fun tryAdd(q: ExamQuestion): Boolean {
                if (sectionList.size >= secTarget.targetCount) return false
                val normKey = "${q.scoringGroup}|${q.japanesePrompt.trim()}|${q.promptId.trim()}"
                if (normKey in usedPrompts) return false
                var uniqueId = q.id
                var bump = 1
                while (uniqueId in usedIds) {
                    uniqueId = "${q.id}_$bump"
                    bump++
                }
                usedPrompts.add(normKey)
                usedIds.add(uniqueId)
                sectionList.add(if (uniqueId == q.id) q else q.copy(id = uniqueId))
                return true
            }

            // 1. Masukkan semua soal bawaan blueprint untuk seksi ini terlebih dulu
            base.questions.filter { it.scoringGroup == secTarget.scoringGroup }.forEach { tryAdd(it) }

            // 2. Masukkan soal tambahan terkurasi (domain SSW / Dokkai / Choukai / Kaiwa)
            curatedAll.filter { it.scoringGroup == secTarget.scoringGroup }.forEach { tryAdd(it) }

            // 3. Lengkapi sisa kuota seksi dari bank kurikulum lengkap (225 Kanji, 170+ Kotoba, 60 Bunpou, 10 Kaiwa, 5 SSW)
            if (sectionList.size < secTarget.targetCount) {
                val synthesized = synthesizeForSection(
                    examType = base.examType,
                    secTarget = secTarget,
                    needed = secTarget.targetCount - sectionList.size + 12
                )
                synthesized.forEach { tryAdd(it) }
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
        val out = mutableListOf<ExamQuestion>()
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
            // Audio Choukai & Listening sections -> gunakan percakapan riil + kalimat contoh bertema sebagai audio TTS
            grp == "CHOUKAI" || grp == "LISTENING" -> {
                out += buildAudioDialogueQuestions(examType, sec, grp, levelTag)
                out += buildAudioSentenceQuestions(examType, sec, grp, levelTag)
            }

            // Sesi Dokkai / Membaca (JFT & JLPT N3–N1) -> bacaan pendek kontekstual berbasis kalimat/memo/tata bahasa
            grp == "DOKKAI" || grp == "READ" -> {
                out += buildReadingComprehensionQuestions(examType, sec, grp, levelTag)
                out += buildGrammarContextQuestions(examType, sec, grp, levelTag)
                out += buildVocabContextQuestions(examType, sec, grp, levelTag)
            }

            // Sesi Kaiwa & Hyougen (JFT) -> dialog situasional & frasa komunikasi kerja/harian
            grp == "KAIWA" -> {
                out += buildConversationResponseQuestions(examType, sec, grp)
                out += buildGrammarContextQuestions(examType, sec, grp, "N4")
                out += buildSafetyAndWorkPhraseQuestions(examType, sec, grp, null)
            }

            // Seksi SSW -> prioritaskan kosakata & frasa SOP sektor terkait, lalu Kanji & konteks kerja Jepang
            examType.startsWith("SSW_") -> {
                out += buildSswSectorQuestions(examType, sec, grp)
                out += buildSafetyAndWorkPhraseQuestions(examType, sec, grp, examType)
                out += buildAudioDialogueQuestions(examType, sec, grp, "SSW")
                out += buildVocabContextQuestions(examType, sec, grp, "SSW")
                out += buildKanjiQuestions(examType, sec, grp, "N4")
                out += buildGrammarContextQuestions(examType, sec, grp, "N4")
            }

            // Moji-Goi / Pengetahuan Bahasa (JFT & JLPT N5–N1) -> campuran seimbang Kanji, Vocab Konteks, dan Bunpou
            else -> {
                out += buildKanjiQuestions(examType, sec, grp, levelTag)
                out += buildVocabContextQuestions(examType, sec, grp, levelTag)
                out += buildGrammarContextQuestions(examType, sec, grp, levelTag)
                if (grp == "LANG_READ") {
                    out += buildReadingComprehensionQuestions(examType, sec, grp, levelTag)
                }
            }
        }
        return out.take(needed.coerceAtLeast(16))
    }

    private fun buildKanjiQuestions(
        examType: String,
        sec: String,
        grp: String,
        levelTag: String
    ): List<ExamQuestion> {
        val allKanji = JlptCurriculum.kanjiList
        val prioritized = (allKanji.filter { it.level == levelTag } +
            allKanji.filter { it.level != levelTag }).distinctBy { it.character }
        val result = mutableListOf<ExamQuestion>()
        prioritized.forEachIndexed { idx, kj ->
            val distractorsRead = allKanji.filter { it.character != kj.character && it.exampleReading != kj.exampleReading }
                .shuffled(Random(kj.id.hashCode() + idx))
                .map { it.exampleReading }
                .distinct()
                .take(3)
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

            val distractorsMean = allKanji.filter { it.character != kj.character && it.meaningId != kj.meaningId }
                .shuffled(Random(kj.id.hashCode() * 7 + idx))
                .map { it.meaningId }
                .distinct()
                .take(3)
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
        levelTag: String
    ): List<ExamQuestion> {
        val allVocab = KotobaBank.allVocab
        val prioritized = (allVocab.filter { it.level == levelTag } +
            allVocab.filter { it.level != levelTag }).distinctBy { it.japanese }
        val result = mutableListOf<ExamQuestion>()
        prioritized.forEachIndexed { idx, vc ->
            val distractorsMeaning = allVocab.filter { it.japanese != vc.japanese && it.meaningId != vc.meaningId }
                .shuffled(Random(vc.id.hashCode() + idx * 13))
                .map { it.meaningId }
                .distinct()
                .take(3)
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
            if (vc.japanese != vc.reading) {
                val distractorsRead = allVocab.filter { it.japanese != vc.japanese && it.reading != vc.reading }
                    .shuffled(Random(vc.id.hashCode() * 19 + idx))
                    .map { "${it.reading} (${it.romaji})" }
                    .distinct()
                    .take(3)
                if (distractorsRead.size == 3) {
                    result += makeShuffled(
                        id = "${examType.lowercase()}_vc_r_${vc.id}",
                        section = sec,
                        scoringGroup = grp,
                        subTypeLabel = "Moji-Goi • Cara Baca Kosakata (読み)",
                        promptId = "Pilih cara baca paling tepat untuk kata dalam kalimat ini:",
                        japanesePrompt = "${vc.exampleSentenceJp}\nKata yang ditanyakan: 【${vc.japanese}】",
                        correct = "${vc.reading} (${vc.romaji})",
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
        levelTag: String
    ): List<ExamQuestion> {
        val allGrammar = JlptCurriculum.grammarList
        val prioritized = (allGrammar.filter { it.level == levelTag } +
            allGrammar.filter { it.level != levelTag }).distinctBy { it.pattern }
        val result = mutableListOf<ExamQuestion>()
        prioritized.forEachIndexed { idx, gr ->
            val distractors = allGrammar.filter { it.id != gr.id && it.meaningId != gr.meaningId }
                .shuffled(Random(gr.id.hashCode() + idx * 17))
                .map { it.meaningId }
                .distinct()
                .take(3)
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

            val patternDistractors = allGrammar.filter { it.id != gr.id }
                .shuffled(Random(gr.id.hashCode() * 23 + idx))
                .map { it.pattern }
                .distinct()
                .take(3)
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
        levelTag: String
    ): List<ExamQuestion> {
        val allVocab = KotobaBank.allVocab
        val prioritized = (allVocab.filter { it.level == levelTag } +
            allVocab.filter { it.level != levelTag }).distinctBy { it.exampleSentenceJp }
        val result = mutableListOf<ExamQuestion>()
        prioritized.forEachIndexed { idx, vc ->
            val distractors = allVocab.filter { it.exampleSentenceId != vc.exampleSentenceId }
                .shuffled(Random(vc.id.hashCode() * 29 + idx))
                .map { it.exampleSentenceId }
                .distinct()
                .take(3)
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
        grp: String
    ): List<ExamQuestion> {
        val allLines = ConversationBank.scenarios.flatMap { sc ->
            sc.lines.map { sc to it }
        }
        val result = mutableListOf<ExamQuestion>()
        allLines.forEachIndexed { idx, (sc, line) ->
            val distractors = allLines.filter { it.second.meaningId != line.meaningId }
                .shuffled(Random(line.japanese.hashCode() + idx * 11))
                .map { it.second.meaningId }
                .distinct()
                .take(3)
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
        levelTag: String
    ): List<ExamQuestion> {
        val allLines = ConversationBank.scenarios.flatMap { sc -> sc.lines.map { sc to it } }
        val prioritized = if (levelTag == "SSW") {
            allLines.sortedByDescending { it.first.category.contains("SSW") }
        } else allLines
        val result = mutableListOf<ExamQuestion>()
        prioritized.forEachIndexed { idx, (sc, line) ->
            val distractors = allLines.filter { it.second.meaningId != line.meaningId }
                .shuffled(Random(line.japanese.hashCode() * 31 + idx))
                .map { it.second.meaningId }
                .distinct()
                .take(3)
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
        levelTag: String
    ): List<ExamQuestion> {
        val allVocab = KotobaBank.allVocab
        val prioritized = (allVocab.filter { it.level == levelTag } + allVocab).distinctBy { it.exampleSentenceJp }
        val result = mutableListOf<ExamQuestion>()
        prioritized.forEachIndexed { idx, vc ->
            val distractors = allVocab.filter { it.exampleSentenceId != vc.exampleSentenceId }
                .shuffled(Random(vc.id.hashCode() * 37 + idx))
                .map { it.exampleSentenceId }
                .distinct()
                .take(3)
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
        grp: String
    ): List<ExamQuestion> {
        val sector = JftSswCurriculum.sswSectors.firstOrNull { it.code == examType } ?: return emptyList()
        val allSswVocab = JftSswCurriculum.sswSectors.flatMap { it.vocabList } + KotobaBank.allVocab
        val result = mutableListOf<ExamQuestion>()
        sector.vocabList.forEachIndexed { idx, vc ->
            val distractorsMeaning = allSswVocab.filter { it.japanese != vc.japanese && it.meaningId != vc.meaningId }
                .shuffled(Random(vc.id.hashCode() + idx * 7))
                .map { it.meaningId }
                .distinct()
                .take(3)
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
            val distractorsRead = allSswVocab.filter { it.japanese != vc.japanese && it.reading != vc.reading }
                .shuffled(Random(vc.id.hashCode() * 13 + idx))
                .map { "${it.reading} (${it.romaji})" }
                .distinct()
                .take(3)
            if (distractorsRead.size == 3 && vc.japanese != vc.reading) {
                result += makeShuffled(
                    id = "${examType.lowercase()}_ssw_r_${vc.id}",
                    section = sec,
                    scoringGroup = grp,
                    subTypeLabel = "Cara Baca Istilah SSW (専門用語読み)",
                    promptId = "Bagaimana cara membaca istilah lapangan SSW berikut?",
                    japanesePrompt = "【${vc.japanese}】\nArti: ${vc.meaningId}",
                    correct = "${vc.reading} (${vc.romaji})",
                    distractors = distractorsRead,
                    explanationId = "${vc.japanese} dibaca ${vc.reading} (${vc.romaji}) = ${vc.meaningId}."
                )
            }
        }
        return result
    }

    private fun buildSafetyAndWorkPhraseQuestions(
        examType: String,
        sec: String,
        grp: String,
        sectorCode: String?
    ): List<ExamQuestion> {
        val allPhrases = JftSswCurriculum.sswSectors.flatMap { s -> s.safetyPhrases.map { s.code to it } }
        val prioritized = if (sectorCode != null) {
            allPhrases.sortedByDescending { it.first == sectorCode }
        } else allPhrases
        val result = mutableListOf<ExamQuestion>()
        prioritized.forEachIndexed { idx, (code, pair) ->
            val (jp, mean) = pair
            val distractors = allPhrases.filter { it.second.second != mean }
                .shuffled(Random(jp.hashCode() + idx * 5))
                .map { it.second.second }
                .distinct()
                .take(3)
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
