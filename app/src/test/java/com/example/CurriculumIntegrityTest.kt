package com.example

import com.example.data.curriculum.ConversationBank
import com.example.data.curriculum.ExamBank
import com.example.data.curriculum.JftSswCurriculum
import com.example.data.curriculum.JlptCurriculum
import com.example.data.curriculum.KanaCurriculum
import com.example.data.curriculum.KotobaBank
import com.example.data.curriculum.QuizGameBank
import com.example.data.curriculum.SswMensetsuBank
import com.example.util.JapaneseReadingHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CurriculumIntegrityTest {

    @Test
    fun allCurriculumSentencesHaveRomajiReadings() {
        val missing = mutableListOf<String>()

        JlptCurriculum.grammarList.forEach { g ->
            if (JapaneseReadingHelper.readingForJapanese(g.exampleJp) == null) {
                missing += "Grammar(${g.id}): ${g.exampleJp}"
            }
        }
        KotobaBank.allVocab.forEach { v ->
            if (JapaneseReadingHelper.readingForJapanese(v.exampleSentenceJp) == null) {
                missing += "Vocab(${v.id}): ${v.exampleSentenceJp}"
            }
        }
        JftSswCurriculum.jftModules.forEach { m ->
            if (JapaneseReadingHelper.readingForJapanese(m.topicJp) == null) {
                missing += "JftTopic(${m.id}): ${m.topicJp}"
            }
        }
        JftSswCurriculum.sswSectors.forEach { s ->
            if (JapaneseReadingHelper.readingForJapanese(s.titleJp) == null) {
                missing += "SswTitle(${s.id}): ${s.titleJp}"
            }
            s.safetyPhrases.forEach { (jp, _) ->
                if (JapaneseReadingHelper.readingForJapanese(jp) == null) {
                    missing += "SswPhrase(${s.id}): $jp"
                }
            }
        }

        assertTrue("Missing Romaji readings:\n${missing.joinToString("\n")}", missing.isEmpty())
    }

    @Test
    fun allTwelveExamsAndQuizPoolsHaveValidQuestions() {
        assertEquals(12, ExamBank.TOTAL_EXAMS)
        assertEquals(12, ExamBank.allExams.size)
        assertEquals(6, JftSswCurriculum.sswSectors.size)
        assertEquals(6, SswMensetsuBank.templates.size)

        ExamBank.allExams.forEach { exam ->
            assertTrue("Exam ${exam.examType} has too few questions: ${exam.questions.size}", exam.questions.size >= 45)
            exam.questions.forEach { q ->
                assertTrue("Question ${q.id} options < 2", q.options.size >= 2)
                assertTrue("Question ${q.id} invalid correctIndex ${q.correctIndex}", q.correctIndex in q.options.indices)
                assertFalse("Question ${q.id} blank prompt", q.promptId.isBlank())
                assertFalse("Question ${q.id} blank explanation", q.explanationId.isBlank())
            }
        }

        val choukai = QuizGameBank.buildSession(com.example.data.model.QuizGameMode.CHOUKAI_EAR, 16)
        assertTrue("Choukai pool should have varied correct indices", choukai.map { it.correctIndex }.toSet().size > 1)
    }

    @Test
    fun kanjiKanaAndConversationsHaveNoDuplicatesOrCorruptedText() {
        assertEquals(46, KanaCurriculum.seionList.size)
        assertEquals(378, JlptCurriculum.kanjiList.size)
        assertEquals(120, JlptCurriculum.grammarList.size)
        assertTrue("Expected >= 900 vocab/expressions, got ${KotobaBank.allVocab.size}", KotobaBank.allVocab.size >= 900)
        assertEquals(JlptCurriculum.kanjiList.size, JlptCurriculum.kanjiList.map { it.id }.toSet().size)
        assertEquals(JlptCurriculum.kanjiList.size, JlptCurriculum.kanjiList.map { it.character }.toSet().size)
        assertEquals(JlptCurriculum.grammarList.size, JlptCurriculum.grammarList.map { it.id }.toSet().size)

        val categories = ConversationBank.scenarios.map { it.category }.toSet()
        assertFalse("Stale category 'Kerja SSW' should be unified to 'Kerja & SSW'", "Kerja SSW" in categories)

        JlptCurriculum.kanjiList.forEach { k ->
            assertNotNull(k.character)
            assertFalse("Cyrillic found in ${k.id}", k.exampleReading.any { it in '\u0400'..'\u04FF' })
        }
    }
}
