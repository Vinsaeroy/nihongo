package com.example.data.local

import android.content.Context
import com.example.data.model.CommunityAnnouncement
import com.example.data.model.CommunityChannel
import com.example.data.model.CommunityMessage
import com.example.data.model.DojoRankSystem
import com.example.data.model.ExamAttempt
import com.example.data.model.GameScore
import com.example.data.model.LeaderboardEntry
import com.example.data.model.StudyCard
import com.example.data.model.StudyTrack
import com.example.data.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight local fallback persistence (SharedPreferences + org.json) used ONLY when
 * an APK is built outside AI Studio without `google-services.json` (so Firebase cannot initialize).
 * When Firebase IS configured, DojoRepository (Firestore) is used instead.
 */
class OfflineDojoStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("nihongo_dojo_offline", Context.MODE_PRIVATE)

    fun loadProfile(): UserProfile {
        val displayName = prefs.getString("display_name", "Pelajar Nihongo") ?: "Pelajar Nihongo"
        val track = prefs.getString("target_track", StudyTrack.JFT_BASIC.code) ?: StudyTrack.JFT_BASIC.code
        val xp = prefs.getLong("total_xp", 0L)
        val streak = prefs.getLong("streak_days", 1L)
        val bestScore = prefs.getLong("best_quiz_score", 0L)
        val muted = prefs.getBoolean("muted", false)
        val completedJson = prefs.getString("completed_lessons", "[]") ?: "[]"
        val completed = mutableListOf<String>()
        try {
            val arr = JSONArray(completedJson)
            for (i in 0 until arr.length()) {
                completed.add(arr.getString(i))
            }
        } catch (_: Exception) {
        }
        return UserProfile(
            userId = "local_user",
            displayName = displayName,
            targetTrack = track,
            totalXp = xp,
            streakDays = streak,
            completedLessonIds = completed,
            bestQuizScore = bestScore,
            role = "SUPERADMIN",
            muted = muted
        )
    }

    fun saveProfile(profile: UserProfile) {
        val arr = JSONArray()
        profile.completedLessonIds.forEach { arr.put(it) }
        prefs.edit()
            .putString("display_name", profile.displayName)
            .putString("target_track", profile.targetTrack)
            .putLong("total_xp", profile.totalXp)
            .putLong("streak_days", profile.streakDays)
            .putLong("best_quiz_score", profile.bestQuizScore)
            .putBoolean("muted", profile.muted)
            .putString("completed_lessons", arr.toString())
            .apply()
    }

    fun toLocalLeaderboard(profile: UserProfile): List<LeaderboardEntry> = listOf(
        LeaderboardEntry(
            id = profile.userId,
            userId = profile.userId,
            displayName = profile.displayName,
            targetTrack = profile.targetTrack,
            totalXp = profile.totalXp,
            level = DojoRankSystem.levelForXp(profile.totalXp).toLong(),
            bestQuizScore = profile.bestQuizScore,
            streakDays = profile.streakDays,
            completedCount = profile.completedLessonIds.size.toLong(),
            role = profile.role,
            muted = profile.muted,
            visibility = "PUBLIC"
        )
    )

    fun loadStudyCards(): List<StudyCard> {
        val raw = prefs.getString("study_cards", "[]") ?: "[]"
        val result = mutableListOf<StudyCard>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                result.add(
                    StudyCard(
                        id = obj.optString("id"),
                        userId = "local_user",
                        japanese = obj.optString("japanese"),
                        reading = obj.optString("reading"),
                        meaning = obj.optString("meaning"),
                        category = obj.optString("category", "CUSTOM"),
                        level = obj.optString("level", "JFT_A2"),
                        note = obj.optString("note"),
                        mastered = obj.optBoolean("mastered", false),
                        reviewCount = obj.optLong("reviewCount", 0L)
                    )
                )
            }
        } catch (_: Exception) {
        }
        return result
    }

    fun saveStudyCards(cards: List<StudyCard>) {
        val arr = JSONArray()
        cards.forEach { c ->
            arr.put(
                JSONObject().apply {
                    put("id", c.id)
                    put("japanese", c.japanese)
                    put("reading", c.reading)
                    put("meaning", c.meaning)
                    put("category", c.category)
                    put("level", c.level)
                    put("note", c.note)
                    put("mastered", c.mastered)
                    put("reviewCount", c.reviewCount)
                }
            )
        }
        prefs.edit().putString("study_cards", arr.toString()).apply()
    }

    fun loadExamAttempts(): List<ExamAttempt> {
        val raw = prefs.getString("exam_attempts", "[]") ?: "[]"
        val result = mutableListOf<ExamAttempt>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                result.add(
                    ExamAttempt(
                        id = obj.optString("id"),
                        userId = "local_user",
                        examType = obj.optString("examType"),
                        examTitle = obj.optString("examTitle"),
                        score = obj.optLong("score", 0L),
                        maxScore = obj.optLong("maxScore", 100L),
                        correctCount = obj.optLong("correctCount", 0L),
                        totalQuestions = obj.optLong("totalQuestions", 1L),
                        passed = obj.optBoolean("passed", false),
                        durationSeconds = obj.optLong("durationSeconds", 0L)
                    )
                )
            }
        } catch (_: Exception) {
        }
        return result
    }

    fun saveExamAttempts(attempts: List<ExamAttempt>) {
        val arr = JSONArray()
        attempts.take(30).forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("examType", a.examType)
                    put("examTitle", a.examTitle)
                    put("score", a.score)
                    put("maxScore", a.maxScore)
                    put("correctCount", a.correctCount)
                    put("totalQuestions", a.totalQuestions)
                    put("passed", a.passed)
                    put("durationSeconds", a.durationSeconds)
                }
            )
        }
        prefs.edit().putString("exam_attempts", arr.toString()).apply()
    }

    fun loadGameScores(): List<GameScore> {
        val raw = prefs.getString("game_scores", "[]") ?: "[]"
        val result = mutableListOf<GameScore>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                result.add(
                    GameScore(
                        id = obj.optString("id"),
                        userId = "local_user",
                        gameMode = obj.optString("gameMode"),
                        score = obj.optLong("score", 0L),
                        accuracyPercent = obj.optLong("accuracyPercent", 0L),
                        maxCombo = obj.optLong("maxCombo", 0L),
                        xpEarned = obj.optLong("xpEarned", 0L)
                    )
                )
            }
        } catch (_: Exception) {
        }
        return result
    }

    fun saveGameScores(scores: List<GameScore>) {
        val arr = JSONArray()
        scores.take(40).forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("gameMode", s.gameMode)
                    put("score", s.score)
                    put("accuracyPercent", s.accuracyPercent)
                    put("maxCombo", s.maxCombo)
                    put("xpEarned", s.xpEarned)
                }
            )
        }
        prefs.edit().putString("game_scores", arr.toString()).apply()
    }

    fun loadCommunityMessages(): List<CommunityMessage> {
        val raw = prefs.getString("community_messages", "[]") ?: "[]"
        val result = mutableListOf<CommunityMessage>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                result.add(
                    CommunityMessage(
                        id = obj.optString("id"),
                        authorId = obj.optString("authorId", "local_user"),
                        authorName = obj.optString("authorName", "Pelajar Nihongo"),
                        authorLevel = obj.optLong("authorLevel", 1L),
                        authorRole = obj.optString("authorRole", "MEMBER"),
                        channel = obj.optString("channel", CommunityChannel.UMUM.code),
                        text = obj.optString("text"),
                        status = "ACTIVE"
                    )
                )
            }
        } catch (_: Exception) {
        }
        return result
    }

    fun saveCommunityMessages(messages: List<CommunityMessage>) {
        val arr = JSONArray()
        messages.take(100).forEach { m ->
            arr.put(
                JSONObject().apply {
                    put("id", m.id)
                    put("authorId", m.authorId)
                    put("authorName", m.authorName)
                    put("authorLevel", m.authorLevel)
                    put("authorRole", m.authorRole)
                    put("channel", m.channel)
                    put("text", m.text)
                }
            )
        }
        prefs.edit().putString("community_messages", arr.toString()).apply()
    }

    fun loadAnnouncements(): List<CommunityAnnouncement> {
        val raw = prefs.getString("announcements", "[]") ?: "[]"
        val result = mutableListOf<CommunityAnnouncement>()
        try {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                result.add(
                    CommunityAnnouncement(
                        id = obj.optString("id"),
                        authorId = obj.optString("authorId", "local_user"),
                        authorName = obj.optString("authorName", "Superadmin Dojo"),
                        title = obj.optString("title"),
                        body = obj.optString("body"),
                        active = obj.optBoolean("active", true)
                    )
                )
            }
        } catch (_: Exception) {
        }
        return result
    }

    fun saveAnnouncements(items: List<CommunityAnnouncement>) {
        val arr = JSONArray()
        items.take(30).forEach { a ->
            arr.put(
                JSONObject().apply {
                    put("id", a.id)
                    put("authorId", a.authorId)
                    put("authorName", a.authorName)
                    put("title", a.title)
                    put("body", a.body)
                    put("active", a.active)
                }
            )
        }
        prefs.edit().putString("announcements", arr.toString()).apply()
    }
}
