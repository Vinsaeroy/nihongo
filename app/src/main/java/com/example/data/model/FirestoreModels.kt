package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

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
