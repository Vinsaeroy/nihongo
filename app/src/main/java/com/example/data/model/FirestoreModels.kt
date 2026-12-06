package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object DojoRankSystem {
    const val XP_PER_LEVEL = 150L
    const val LESSON_XP = 30L
    const val EXAM_PASSED_XP = 120L
    const val EXAM_MAX_EFFORT_XP = 45L
    const val MAX_TOTAL_XP = 10_000_000L

    val BOOTSTRAPPED_SUPERADMIN_EMAILS: Set<String> = setOf(
        "burndnerui@gmail.com",
        "rifalos.id@gmail.com"
    )

    fun levelForXp(totalXp: Long): Int =
        ((totalXp.coerceAtLeast(0L) / XP_PER_LEVEL).toInt() + 1).coerceIn(1, 200)

    fun xpIntoLevel(totalXp: Long): Long =
        totalXp.coerceAtLeast(0L) % XP_PER_LEVEL

    fun levelProgress(totalXp: Long): Float =
        (xpIntoLevel(totalXp).toFloat() / XP_PER_LEVEL.toFloat()).coerceIn(0f, 1f)

    fun xpToNextLevel(totalXp: Long): Long =
        XP_PER_LEVEL - xpIntoLevel(totalXp)

    /**
     * Menghitung XP setelah toggle status selesai materi.
     * Menandai selesai menambah +30 XP; membatalkan selesai mengurangi -30 XP (minimal 0)
     * sehingga pengguna tidak bisa farming XP dengan menekan tombol selesai berulang-ulang.
     */
    fun computeLessonToggleXp(currentXp: Long, added: Boolean): Long {
        val base = currentXp.coerceAtLeast(0L)
        return if (added) {
            (base + LESSON_XP).coerceIn(0L, MAX_TOTAL_XP)
        } else {
            (base - LESSON_XP).coerceIn(0L, MAX_TOTAL_XP)
        }
    }

    /**
     * Menghitung bonus XP simulasi ujian berdasarkan jawaban benar aktual.
     * Jika 0 jawaban benar (submit kosong), XP = 0.
     * Jika lulus, XP = 120. Jika belum lulus tetapi ada usaha (> 0 benar), XP proporsional 5..45.
     */
    fun calculateExamXp(correctCount: Int, totalQuestions: Int, passed: Boolean): Long {
        val safeTotal = totalQuestions.coerceAtLeast(1)
        val safeCorrect = correctCount.coerceIn(0, safeTotal)
        if (safeCorrect <= 0) return 0L
        if (passed) return EXAM_PASSED_XP
        return ((safeCorrect.toLong() * EXAM_MAX_EFFORT_XP) / safeTotal.toLong()).coerceIn(5L, EXAM_MAX_EFFORT_XP)
    }

    /**
     * Menghitung bonus XP dari mini-game kuis berdasarkan skor dan jumlah jawaban benar.
     * Jika skor <= 0 atau jawaban benar <= 0, XP = 0 (mencegah farming saat nyawa habis tanpa menjawab benar).
     */
    fun calculateGameXp(score: Int, correctCount: Int): Int {
        if (correctCount <= 0 || score <= 0) return 0
        return (score / 10).coerceIn(10, 150)
    }

    /**
     * Menghitung ulang total XP murni berdasarkan riwayat belajar yang sah (modul selesai + ujian + game).
     */
    fun calculatePureEarnedXp(
        completedLessonCount: Int,
        examAttempts: List<ExamAttempt>,
        gameScores: List<GameScore>
    ): Long {
        val lessonXp = completedLessonCount.coerceAtLeast(0).toLong() * LESSON_XP
        val examXp = examAttempts.sumOf { attempt ->
            calculateExamXp(
                correctCount = attempt.correctCount.toInt(),
                totalQuestions = attempt.totalQuestions.toInt().coerceAtLeast(1),
                passed = attempt.passed
            )
        }
        val gameXp = gameScores.sumOf { gs ->
            if (gs.score <= 0L || gs.accuracyPercent <= 0L) 0L
            else gs.xpEarned.coerceIn(0L, (gs.score / 10L).coerceIn(10L, 150L))
        }
        return (lessonXp + examXp + gameXp).coerceIn(0L, MAX_TOTAL_XP)
    }

    fun rankTitle(level: Int): String = when {
        level >= 20 -> "Sensei (Grandmaster)"
        level >= 15 -> "Tatsujin (Master)"
        level >= 10 -> "Jukurensha (Mahir)"
        level >= 6 -> "Senpai (Menengah)"
        level >= 3 -> "Gakusei (Pelajar Aktif)"
        else -> "Shoshinsha (Pemula)"
    }
}

enum class CommunityChannel(val code: String, val label: String) {
    UMUM("UMUM", "Umum"),
    JFT_SSW("JFT_SSW", "JFT & SSW"),
    JLPT("JLPT", "JLPT N5–N1"),
    TANYA_SENSEI("TANYA_SENSEI", "Tanya Sensei");

    companion object {
        fun fromCode(code: String): CommunityChannel =
            entries.firstOrNull { it.code == code } ?: UMUM
    }
}

@Immutable
@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Pelajar Nihongo",
    val targetTrack: String = StudyTrack.JFT_BASIC.code,
    val totalXp: Long = 0L,
    val streakDays: Long = 1L,
    val completedLessonIds: List<String> = emptyList(),
    val bestQuizScore: Long = 0L,
    val lastStudyDate: String = "",
    val role: String = "MEMBER",
    val muted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class ExamAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val examType: String = "JFT_BASIC",
    val examTitle: String = "",
    val score: Long = 0L,
    val maxScore: Long = 250L,
    val correctCount: Long = 0L,
    val totalQuestions: Long = 0L,
    val passed: Boolean = false,
    val durationSeconds: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class StudyCard(
    @DocumentId val id: String = "",
    val userId: String = "",
    val japanese: String = "",
    val reading: String = "",
    val meaning: String = "",
    val category: String = "KOTOBA",
    val level: String = "N5",
    val note: String = "",
    val mastered: Boolean = false,
    val reviewCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class GameScore(
    @DocumentId val id: String = "",
    val userId: String = "",
    val gameMode: String = QuizGameMode.KANA_SPRINT.code,
    val score: Long = 0L,
    val accuracyPercent: Long = 0L,
    val maxCombo: Long = 0L,
    val xpEarned: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Pelajar Nihongo",
    val targetTrack: String = StudyTrack.JFT_BASIC.code,
    val totalXp: Long = 0L,
    val level: Long = 1L,
    val bestQuizScore: Long = 0L,
    val streakDays: Long = 1L,
    val completedCount: Long = 0L,
    val role: String = "MEMBER",
    val muted: Boolean = false,
    val visibility: String = "PUBLIC",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class CommunityMessage(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "Pelajar Nihongo",
    val authorLevel: Long = 1L,
    val authorRole: String = "MEMBER",
    val channel: String = CommunityChannel.UMUM.code,
    val text: String = "",
    val attachmentType: String = "",
    val attachmentName: String = "",
    val attachmentMime: String = "",
    val attachmentSizeBytes: Long = 0L,
    val attachmentData: String = "",
    val status: String = "ACTIVE",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Immutable
@Keep
@IgnoreExtraProperties
data class CommunityAnnouncement(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "Superadmin Dojo",
    val title: String = "",
    val body: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
