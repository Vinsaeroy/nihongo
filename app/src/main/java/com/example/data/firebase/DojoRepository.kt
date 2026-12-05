package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.ExamAttempt
import com.example.data.model.GameScore
import com.example.data.model.StudyCard
import com.example.data.model.StudyTrack
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DojoRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
        if (expectedUserId != null) {
            check(uid == expectedUserId) { "Sesi pengguna berubah; operasi lintas pengguna ditolak." }
        }
        return uid
    }

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // --- Real-time Streams (Query.snapshots / DocumentReference.snapshots) ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeExamAttempts(userId: String): Flow<List<ExamAttempt>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/exam_attempts"
        emitAll(
            db.collection("users").document(uid).collection("exam_attempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ExamAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeStudyCards(userId: String): Flow<List<StudyCard>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/study_cards"
        emitAll(
            db.collection("users").document(uid).collection("study_cards")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StudyCard::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeGameScores(userId: String): Flow<List<GameScore>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/game_scores"
        emitAll(
            db.collection("users").document(uid).collection("game_scores")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GameScore::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    // --- Authenticated Crash-Safe Mutations returning Result<Unit> ---

    suspend fun ensureUserProfile(userId: String, rawDisplayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = rawDisplayName.trim().take(80).ifEmpty { "Pelajar Nihongo" }
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "targetTrack" to StudyTrack.JFT_BASIC.code,
                    "totalXp" to 0L,
                    "streakDays" to 1L,
                    "completedLessonIds" to emptyList<String>(),
                    "bestQuizScore" to 0L,
                    "lastStudyDate" to todayDateString(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTargetTrack(userId: String, track: StudyTrack): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "targetTrack" to track.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleLessonCompleted(
        userId: String,
        lessonId: String,
        currentProfile: UserProfile?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanId = lessonId.trim().take(64)
            require(cleanId.isNotEmpty()) { "ID materi tidak valid." }

            val existingIds = currentProfile?.completedLessonIds.orEmpty().toMutableList()
            val added = if (existingIds.contains(cleanId)) {
                existingIds.remove(cleanId)
                false
            } else {
                if (existingIds.size < 500) {
                    existingIds.add(cleanId)
                }
                true
            }
            val currentXp = currentProfile?.totalXp ?: 0L
            val nextXp = (currentXp + if (added) 30L else 0L).coerceIn(0L, 10_000_000L)
            val today = todayDateString()
            val currentStreak = currentProfile?.streakDays ?: 1L
            val nextStreak = if (currentProfile?.lastStudyDate != today && currentProfile?.lastStudyDate?.isNotEmpty() == true) {
                (currentStreak + 1L).coerceAtMost(10_000L)
            } else {
                currentStreak.coerceAtLeast(1L)
            }

            db.collection("users").document(uid).update(
                mapOf(
                    "completedLessonIds" to existingIds,
                    "totalXp" to nextXp,
                    "streakDays" to nextStreak,
                    "lastStudyDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordExamAttempt(
        userId: String,
        examType: String,
        examTitle: String,
        score: Int,
        maxScore: Int,
        correctCount: Int,
        totalQuestions: Int,
        passed: Boolean,
        durationSeconds: Int,
        currentProfile: UserProfile?
    ): Result<Unit> {
        var path = "users/$userId/exam_attempts"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("exam_attempts").document()
            path = docRef.path

            val safeMax = maxScore.coerceIn(1, 250)
            val safeScore = score.coerceIn(0, safeMax)
            val safeTotal = totalQuestions.coerceIn(1, 200)
            val safeCorrect = correctCount.coerceIn(0, safeTotal)
            val safeDuration = durationSeconds.coerceIn(0, 14400)
            val safeTitle = examTitle.trim().take(120).ifEmpty { "Simulasi Ujian" }

            val payload = mapOf(
                "userId" to uid,
                "examType" to examType,
                "examTitle" to safeTitle,
                "score" to safeScore.toLong(),
                "maxScore" to safeMax.toLong(),
                "correctCount" to safeCorrect.toLong(),
                "totalQuestions" to safeTotal.toLong(),
                "passed" to passed,
                "durationSeconds" to safeDuration.toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            // Award XP to profile
            val xpBonus = if (passed) 120L else 50L
            val nextXp = ((currentProfile?.totalXp ?: 0L) + xpBonus).coerceIn(0L, 10_000_000L)
            db.collection("users").document(uid).update(
                mapOf(
                    "totalXp" to nextXp,
                    "lastStudyDate" to todayDateString(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addStudyCard(
        userId: String,
        japanese: String,
        reading: String,
        meaning: String,
        category: String,
        level: String,
        note: String = ""
    ): Result<Unit> {
        var path = "users/$userId/study_cards"
        return try {
            val uid = requireUserId(userId)
            val safeJp = japanese.trim().take(120)
            val safeMeaning = meaning.trim().take(200)
            require(safeJp.isNotEmpty() && safeMeaning.isNotEmpty()) {
                "Teks Jepang dan arti wajib diisi."
            }
            val allowedCategories = setOf("KANA", "KANJI", "KOTOBA", "BUNPOU", "JFT", "SSW", "CUSTOM")
            val allowedLevels = setOf("BASIC", "N5", "N4", "N3", "N2", "N1", "JFT_A2", "SSW")
            val safeCategory = if (category in allowedCategories) category else "CUSTOM"
            val safeLevel = if (level in allowedLevels) level else "BASIC"

            val docRef = db.collection("users").document(uid).collection("study_cards").document()
            path = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "japanese" to safeJp,
                "reading" to reading.trim().take(120),
                "meaning" to safeMeaning,
                "category" to safeCategory,
                "level" to safeLevel,
                "note" to note.trim().take(400),
                "mastered" to false,
                "reviewCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reviewStudyCard(
        userId: String,
        cardId: String,
        mastered: Boolean,
        newReviewCount: Long
    ): Result<Unit> {
        val path = "users/$userId/study_cards/$cardId"
        return try {
            val uid = requireUserId(userId)
            require(cardId.isNotBlank()) { "Card ID kosong." }
            db.collection("users").document(uid).collection("study_cards").document(cardId)
                .update(
                    mapOf(
                        "mastered" to mastered,
                        "reviewCount" to newReviewCount.coerceIn(0L, 100_000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudyCard(userId: String, cardId: String): Result<Unit> {
        val path = "users/$userId/study_cards/$cardId"
        return try {
            val uid = requireUserId(userId)
            require(cardId.isNotBlank()) { "Card ID kosong." }
            db.collection("users").document(uid).collection("study_cards").document(cardId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun recordGameScore(
        userId: String,
        gameMode: String,
        score: Int,
        accuracyPercent: Int,
        maxCombo: Int,
        xpEarned: Int,
        currentProfile: UserProfile?
    ): Result<Unit> {
        var path = "users/$userId/game_scores"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("game_scores").document()
            path = docRef.path

            val safeScore = score.coerceIn(0, 100_000)
            val safeAcc = accuracyPercent.coerceIn(0, 100)
            val safeCombo = maxCombo.coerceIn(0, 500)
            val safeXp = xpEarned.coerceIn(0, 50_000)

            val payload = mapOf(
                "userId" to uid,
                "gameMode" to gameMode,
                "score" to safeScore.toLong(),
                "accuracyPercent" to safeAcc.toLong(),
                "maxCombo" to safeCombo.toLong(),
                "xpEarned" to safeXp.toLong(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()

            val nextXp = ((currentProfile?.totalXp ?: 0L) + safeXp).coerceIn(0L, 10_000_000L)
            val bestScore = maxOf(currentProfile?.bestQuizScore ?: 0L, safeScore.toLong())
            db.collection("users").document(uid).update(
                mapOf(
                    "totalXp" to nextXp,
                    "bestQuizScore" to bestScore,
                    "lastStudyDate" to todayDateString(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
