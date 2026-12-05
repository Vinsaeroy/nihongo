package com.example.data.model

import androidx.compose.runtime.Immutable

enum class StudyTrack(
    val code: String,
    val label: String,
    val subtitle: String
) {
    JFT_BASIC("JFT_BASIC", "JFT-Basic A2", "Syarat Bahasa Visa Tokutei Ginou"),
    SSW("SSW", "SSW / Tokutei Ginou", "Keahlian Kerja Kaigo, Restoran, Pabrik"),
    JLPT_N5("JLPT_N5", "JLPT N5", "Dasar Pemula (800 Kotoba, 100 Kanji)"),
    JLPT_N4("JLPT_N4", "JLPT N4", "Dasar Lanjut (1.500 Kotoba, 300 Kanji)"),
    JLPT_N3("JLPT_N3", "JLPT N3", "Menengah (3.700 Kotoba, 650 Kanji)"),
    JLPT_N2("JLPT_N2", "JLPT N2", "Bisnis & Kerja (6.000 Kotoba, 1.000 Kanji)"),
    JLPT_N1("JLPT_N1", "JLPT N1", "Mahir & Akademik (10.000+ Kotoba)");

    companion object {
        fun fromCode(code: String): StudyTrack =
            entries.firstOrNull { it.code == code } ?: JFT_BASIC
    }
}

@Immutable
data class KanaChar(
    val id: String,
    val hiragana: String,
    val katakana: String,
    val romaji: String,
    val rowGroup: String,
    val mnemonic: String
)

@Immutable
data class KanjiEntry(
    val id: String,
    val character: String,
    val level: String,
    val onyomi: String,
    val kunyomi: String,
    val meaningId: String,
    val exampleJp: String,
    val exampleReading: String,
    val exampleMeaning: String,
    val strokes: Int
)

@Immutable
data class VocabEntry(
    val id: String,
    val japanese: String,
    val reading: String,
    val romaji: String,
    val meaningId: String,
    val level: String,
    val category: String,
    val exampleSentenceJp: String,
    val exampleSentenceId: String
)

@Immutable
data class GrammarEntry(
    val id: String,
    val pattern: String,
    val reading: String,
    val level: String,
    val meaningId: String,
    val formula: String,
    val explanationId: String,
    val exampleJp: String,
    val exampleId: String
)

@Immutable
data class JftModule(
    val id: String,
    val title: String,
    val sectionTag: String,
    val topicJp: String,
    val descriptionId: String,
    val keyExpressions: List<VocabEntry>,
    val tipsId: String
)

@Immutable
data class SswSector(
    val id: String,
    val code: String,
    val titleId: String,
    val titleJp: String,
    val descriptionId: String,
    val examInfo: String,
    val vocabList: List<VocabEntry>,
    val safetyPhrases: List<Pair<String, String>>
)

@Immutable
data class ExamSectionRule(
    val code: String,
    val label: String,
    val maxScore: Int,
    val passingScore: Int
)

@Immutable
data class ExamQuestion(
    val id: String,
    val section: String,
    val promptId: String,
    val japanesePrompt: String,
    val audioScriptJp: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanationId: String,
    val scoringGroup: String = "",
    val subTypeLabel: String = ""
)

@Immutable
data class ExamBlueprint(
    val examType: String,
    val title: String,
    val shortBadge: String,
    val description: String,
    val durationMinutes: Int,
    val maxScore: Int,
    val passingScore: Int,
    val categoryGroup: String, // "JFT", "SSW", "JLPT"
    val questions: List<ExamQuestion>,
    val officialBlueprintNote: String = "",
    val minScaleScore: Int = 0,
    val sectionRules: List<ExamSectionRule> = emptyList(),
    val officialAudioPlayLimit: Int? = null
)

enum class QuizGameMode(
    val code: String,
    val title: String,
    val subtitle: String,
    val badge: String
) {
    KANA_SPRINT("KANA_SPRINT", "Kana Sprint", "Tebak cepat Hiragana & Katakana dengan kombo!", "DASAR"),
    KANJI_MATCH("KANJI_MATCH", "Kanji Sensei", "Cocokkan Kanji N5–N1 dengan bacaan & artinya", "KANJI"),
    PARTICLE_BUILDER("PARTICLE_BUILDER", "Susun Partikel", "Pilih partikel は・が・を・に・で paling tepat", "BUNPOU"),
    CHOUKAI_EAR("CHOUKAI_EAR", "Tebak Dengar", "Dengarkan audio Jepang TTS dan pilih artinya", "CHOUKAI"),
    VOCAB_BLITZ("VOCAB_BLITZ", "Kotoba Blitz", "Adu cepat kosakata harian JFT-Basic & SSW kerja", "JFT/SSW");

    companion object {
        fun fromCode(code: String): QuizGameMode =
            entries.firstOrNull { it.code == code } ?: KANA_SPRINT
    }
}

@Immutable
data class QuizPrompt(
    val id: String,
    val headlineJp: String,
    val subPromptId: String,
    val speakTextJp: String?,
    val options: List<String>,
    val correctIndex: Int,
    val hintId: String,
    val questionTypeBadge: String = ""
)
