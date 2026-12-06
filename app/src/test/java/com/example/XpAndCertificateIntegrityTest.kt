package com.example

import com.example.data.curriculum.ExamBank
import com.example.data.model.DojoRankSystem
import com.example.data.model.ExamAttempt
import com.example.data.model.GameScore
import com.example.ui.components.ExamCertificateBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XpAndCertificateIntegrityTest {

    @Test
    fun lessonToggleOnAndOffDoesNotInflateXp() {
        var xp = 60L
        repeat(10) {
            xp = DojoRankSystem.computeLessonToggleXp(xp, added = true)
            assertEquals(90L, xp)
            xp = DojoRankSystem.computeLessonToggleXp(xp, added = false)
            assertEquals(60L, xp)
        }
        // Unchecking from 0 XP never goes negative
        assertEquals(0L, DojoRankSystem.computeLessonToggleXp(0L, added = false))
    }

    @Test
    fun examZeroCorrectAnswersAwardsZeroXp() {
        assertEquals(0L, DojoRankSystem.calculateExamXp(correctCount = 0, totalQuestions = 20, passed = false))
        assertEquals(0L, DojoRankSystem.calculateExamXp(correctCount = 0, totalQuestions = 20, passed = true))
        assertEquals(120L, DojoRankSystem.calculateExamXp(correctCount = 16, totalQuestions = 20, passed = true))
        val partialXp = DojoRankSystem.calculateExamXp(correctCount = 8, totalQuestions = 20, passed = false)
        assertTrue(partialXp in 5L..45L)
    }

    @Test
    fun gameZeroScoreOrZeroCorrectAwardsZeroXp() {
        assertEquals(0, DojoRankSystem.calculateGameXp(score = 0, correctCount = 0))
        assertEquals(0, DojoRankSystem.calculateGameXp(score = 300, correctCount = 0))
        assertEquals(0, DojoRankSystem.calculateGameXp(score = 0, correctCount = 2))
        assertEquals(42, DojoRankSystem.calculateGameXp(score = 420, correctCount = 4))
    }

    @Test
    fun pureEarnedXpIgnoresZeroEffortAttemptsAndCalculatesTrueTotal() {
        val exams = listOf(
            ExamAttempt(examType = "JFT_BASIC", score = 10, maxScore = 250, correctCount = 0, totalQuestions = 16, passed = false),
            ExamAttempt(examType = "JFT_BASIC", score = 220, maxScore = 250, correctCount = 14, totalQuestions = 16, passed = true)
        )
        val games = listOf(
            GameScore(gameMode = "KANA_SPRINT", score = 0, accuracyPercent = 0, xpEarned = 25),
            GameScore(gameMode = "KANA_SPRINT", score = 500, accuracyPercent = 88, xpEarned = 50)
        )
        val pureXp = DojoRankSystem.calculatePureEarnedXp(
            completedLessonCount = 3, // 3 * 30 = 90 XP
            examAttempts = exams,     // 0 + 120 = 120 XP
            gameScores = games        // 0 + 50 = 50 XP
        )
        assertEquals(260L, pureXp)
    }

    @Test
    fun certificateBuilderGeneratesOfficialJftJlptAndSswSpecs() {
        val jftBlueprint = ExamBank.allExams.first { it.examType == "JFT_BASIC" }
        val allCorrectAnswers = jftBlueprint.questions.indices.associateWith { idx ->
            jftBlueprint.questions[idx].correctIndex
        }
        val evalPass = ExamBank.evaluateAttempt(jftBlueprint, allCorrectAnswers)
        val jftCert = ExamCertificateBuilder.fromLiveResult(jftBlueprint, evalPass, durationSeconds = 600)

        assertTrue(jftCert.passed)
        assertEquals("基準達成", jftCert.verdictJp)
        assertTrue(jftCert.registrationNumber.startsWith("JFT-ID-"))
        assertEquals(4, jftCert.sectionBreakdowns.size)

        val shareText = ExamCertificateBuilder.formatShareableText(jftCert, "Rifal")
        assertTrue(shareText.contains("国際交流基金日本語基礎テスト"))
        assertTrue(shareText.contains("Rifal"))

        val historyAttempt = ExamAttempt(
            id = "att_jlpt_n4",
            examType = "JLPT_N4",
            examTitle = "Simulasi JLPT N4",
            score = 80,
            maxScore = 180,
            correctCount = 6,
            totalQuestions = 15,
            passed = false,
            durationSeconds = 420
        )
        val jlptCert = ExamCertificateBuilder.fromHistoricalAttempt(historyAttempt)
        assertFalse(jlptCert.passed)
        assertEquals("不合格", jlptCert.verdictJp)
        assertTrue(jlptCert.registrationNumber.startsWith("JLPT-N4-"))
        assertTrue(jlptCert.sectionBreakdowns.isNotEmpty())
    }
}
