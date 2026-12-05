package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

object DojoRankSystem {
    const val XP_PER_LEVEL = 150L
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
