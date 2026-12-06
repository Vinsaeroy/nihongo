package com.example.data.firebase

import android.content.Context
import com.example.R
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
import com.example.util.PendingAttachment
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

    fun isBootstrappedSuperAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        val email = user.email ?: return false
        return user.isEmailVerified &&
            DojoRankSystem.BOOTSTRAPPED_SUPERADMIN_EMAILS.any { it.equals(email, ignoreCase = true) }
    }

    private suspend fun isCallerAuthorizedSuperAdmin(uid: String): Boolean {
        if (isBootstrappedSuperAdmin()) return true
        return runCatching {
            db.collection("admins").document(uid).get().await().exists()
        }.getOrDefault(false)
    }

    private suspend fun resolveEffectiveSuperAdmin(uid: String, hintIsSuperAdmin: Boolean): Boolean {
        if (isBootstrappedSuperAdmin()) return true
        return runCatching {
            db.collection("admins").document(uid).get().await().exists()
        }.getOrDefault(hintIsSuperAdmin)
    }

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // --- Real-time Streams (Query.snapshots / DocumentReference.snapshots) ---

    fun observeIsSuperAdmin(userId: String): Flow<Boolean> = flow {
        val uid = auth.currentUser?.uid
        if (uid == null || uid != userId) {
            emit(false)
            return@flow
        }
        if (isBootstrappedSuperAdmin()) {
            emit(true)
            return@flow
        }
        val path = "admins/$uid"
        emitAll(
            db.collection("admins").document(uid)
                .snapshots()
                .map { snapshot -> snapshot.exists() }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    emit(false)
                }
        )
    }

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

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId(userId)
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(
                        compareByDescending<LeaderboardEntry> { it.totalXp }
                            .thenByDescending { it.bestQuizScore }
                            .thenByDescending { it.completedCount }
                            .thenBy { it.userId }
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

    fun observeCommunityMessages(userId: String): Flow<List<CommunityMessage>> = flow {
        val uid = requireUserId(userId)
        val path = "community_messages"
        emitAll(
            db.collection("community_messages")
                .whereEqualTo("status", "ACTIVE")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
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

    fun observeAnnouncements(userId: String): Flow<List<CommunityAnnouncement>> = flow {
        val uid = requireUserId(userId)
        val path = "announcements"
        val query = if (isBootstrappedSuperAdmin()) {
            db.collection("announcements")
        } else {
            db.collection("announcements").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CommunityAnnouncement::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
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

    // --- Public Leaderboard Sync Helper ---

    private suspend fun syncLeaderboardInternal(
        uid: String,
        displayName: String,
        targetTrack: String,
        totalXp: Long,
        bestQuizScore: Long,
        streakDays: Long,
        completedCount: Int,
        isSuperAdmin: Boolean
    ) {
        val docRef = db.collection("leaderboard").document(uid)
        val safeName = displayName.trim().take(80).ifEmpty { "Pelajar Nihongo" }
        val safeXp = totalXp.coerceIn(0L, DojoRankSystem.MAX_TOTAL_XP)
        val safeLevel = DojoRankSystem.levelForXp(safeXp).toLong()
        val safeBest = bestQuizScore.coerceIn(0L, 100_000L)
        val safeStreak = streakDays.coerceIn(0L, 10_000L)
        val safeCompleted = completedCount.coerceIn(0, 500).toLong()
        val effectiveSuperAdmin = resolveEffectiveSuperAdmin(uid, isSuperAdmin)
        val authoritativeRole = if (effectiveSuperAdmin) "SUPERADMIN" else "MEMBER"

        val existing = docRef.get().await()
        if (!existing.exists()) {
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "targetTrack" to targetTrack,
                "totalXp" to safeXp,
                "level" to safeLevel,
                "bestQuizScore" to safeBest,
                "streakDays" to safeStreak,
                "completedCount" to safeCompleted,
                "role" to authoritativeRole,
                "muted" to false,
                "visibility" to "PUBLIC",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
        } else {
            docRef.update(
                mapOf(
                    "displayName" to safeName,
                    "targetTrack" to targetTrack,
                    "totalXp" to safeXp,
                    "level" to safeLevel,
                    "bestQuizScore" to safeBest,
                    "streakDays" to safeStreak,
                    "completedCount" to safeCompleted,
                    "role" to authoritativeRole,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    // --- Authenticated Crash-Safe Mutations returning Result<Unit> ---

    suspend fun ensureUserProfile(userId: String, rawDisplayName: String, isSuperAdmin: Boolean): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val safeName = rawDisplayName.trim().take(80).ifEmpty { "Pelajar Nihongo" }
            if (!existing.exists()) {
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
                syncLeaderboardInternal(uid, safeName, StudyTrack.JFT_BASIC.code, 0L, 0L, 1L, 0, isSuperAdmin)
            } else {
                val prof = existing.toObject(UserProfile::class.java)
                if (prof != null) {
                    syncLeaderboardInternal(
                        uid = uid,
                        displayName = prof.displayName,
                        targetTrack = prof.targetTrack,
                        totalXp = prof.totalXp,
                        bestQuizScore = prof.bestQuizScore,
                        streakDays = prof.streakDays,
                        completedCount = prof.completedLessonIds.size,
                        isSuperAdmin = isSuperAdmin
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDisplayName(
        userId: String,
        newDisplayName: String,
        currentProfile: UserProfile?,
        isSuperAdmin: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val safeName = newDisplayName.trim().take(80)
            require(safeName.isNotEmpty()) { "Nama tampilan tidak boleh kosong." }
            val userDocRef = db.collection("users").document(uid)
            userDocRef.update(
                mapOf(
                    "displayName" to safeName,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val snap = userDocRef.get().await()
            val freshProfile = if (snap.exists()) {
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                currentProfile
            }
            syncLeaderboardInternal(
                uid = uid,
                displayName = safeName,
                targetTrack = freshProfile?.targetTrack ?: currentProfile?.targetTrack ?: StudyTrack.JFT_BASIC.code,
                totalXp = freshProfile?.totalXp ?: currentProfile?.totalXp ?: 0L,
                bestQuizScore = freshProfile?.bestQuizScore ?: currentProfile?.bestQuizScore ?: 0L,
                streakDays = freshProfile?.streakDays ?: currentProfile?.streakDays ?: 1L,
                completedCount = freshProfile?.completedLessonIds?.size ?: currentProfile?.completedLessonIds?.size ?: 0,
                isSuperAdmin = isSuperAdmin
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTargetTrack(
        userId: String,
        track: StudyTrack,
        currentProfile: UserProfile?,
        isSuperAdmin: Boolean
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val userDocRef = db.collection("users").document(uid)
            userDocRef.update(
                mapOf(
                    "targetTrack" to track.code,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val snap = userDocRef.get().await()
            val freshProfile = if (snap.exists()) {
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                currentProfile
            }
            syncLeaderboardInternal(
                uid = uid,
                displayName = freshProfile?.displayName ?: currentProfile?.displayName ?: "Pelajar Nihongo",
                targetTrack = track.code,
                totalXp = freshProfile?.totalXp ?: currentProfile?.totalXp ?: 0L,
                bestQuizScore = freshProfile?.bestQuizScore ?: currentProfile?.bestQuizScore ?: 0L,
                streakDays = freshProfile?.streakDays ?: currentProfile?.streakDays ?: 1L,
                completedCount = freshProfile?.completedLessonIds?.size ?: currentProfile?.completedLessonIds?.size ?: 0,
                isSuperAdmin = isSuperAdmin
            )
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
        currentProfile: UserProfile?,
        isSuperAdmin: Boolean
    ): Result<Boolean> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val cleanId = lessonId.trim().take(64)
            require(cleanId.isNotEmpty()) { "ID materi tidak valid." }

            val userDocRef = db.collection("users").document(uid)
            val snap = userDocRef.get().await()
            val freshProfile = if (snap.exists()) {
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                currentProfile
            }

            val existingIds = freshProfile?.completedLessonIds.orEmpty().distinct().toMutableList()
            val added = if (existingIds.contains(cleanId)) {
                existingIds.remove(cleanId)
                false
            } else {
                if (existingIds.size < 500) {
                    existingIds.add(cleanId)
                }
                true
            }
            val currentXp = freshProfile?.totalXp ?: currentProfile?.totalXp ?: 0L
            val nextXp = DojoRankSystem.computeLessonToggleXp(currentXp, added)
            val today = todayDateString()
            val currentStreak = freshProfile?.streakDays ?: currentProfile?.streakDays ?: 1L
            val lastDate = freshProfile?.lastStudyDate ?: currentProfile?.lastStudyDate.orEmpty()
            val nextStreak = if (added && lastDate != today && lastDate.isNotEmpty()) {
                (currentStreak + 1L).coerceAtMost(10_000L)
            } else {
                currentStreak.coerceAtLeast(1L)
            }

            userDocRef.update(
                mapOf(
                    "completedLessonIds" to existingIds,
                    "totalXp" to nextXp,
                    "streakDays" to nextStreak,
                    "lastStudyDate" to today,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncLeaderboardInternal(
                uid = uid,
                displayName = freshProfile?.displayName ?: currentProfile?.displayName ?: "Pelajar Nihongo",
                targetTrack = freshProfile?.targetTrack ?: currentProfile?.targetTrack ?: StudyTrack.JFT_BASIC.code,
                totalXp = nextXp,
                bestQuizScore = freshProfile?.bestQuizScore ?: currentProfile?.bestQuizScore ?: 0L,
                streakDays = nextStreak,
                completedCount = existingIds.size,
                isSuperAdmin = isSuperAdmin
            )
            Result.success(added)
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
        currentProfile: UserProfile?,
        isSuperAdmin: Boolean
    ): Result<Long> {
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

            val userDocRef = db.collection("users").document(uid)
            val snap = userDocRef.get().await()
            val freshProfile = if (snap.exists()) {
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                currentProfile
            }

            val xpBonus = DojoRankSystem.calculateExamXp(
                correctCount = safeCorrect,
                totalQuestions = safeTotal,
                passed = passed
            )
            val currentXp = freshProfile?.totalXp ?: currentProfile?.totalXp ?: 0L
            val nextXp = (currentXp + xpBonus).coerceIn(0L, DojoRankSystem.MAX_TOTAL_XP)
            userDocRef.update(
                mapOf(
                    "totalXp" to nextXp,
                    "lastStudyDate" to todayDateString(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncLeaderboardInternal(
                uid = uid,
                displayName = freshProfile?.displayName ?: currentProfile?.displayName ?: "Pelajar Nihongo",
                targetTrack = freshProfile?.targetTrack ?: currentProfile?.targetTrack ?: StudyTrack.JFT_BASIC.code,
                totalXp = nextXp,
                bestQuizScore = freshProfile?.bestQuizScore ?: currentProfile?.bestQuizScore ?: 0L,
                streakDays = freshProfile?.streakDays ?: currentProfile?.streakDays ?: 1L,
                completedCount = freshProfile?.completedLessonIds?.size ?: currentProfile?.completedLessonIds?.size ?: 0,
                isSuperAdmin = isSuperAdmin
            )

            Result.success(xpBonus)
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
        currentProfile: UserProfile?,
        isSuperAdmin: Boolean
    ): Result<Int> {
        var path = "users/$userId/game_scores"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("game_scores").document()
            path = docRef.path

            val safeScore = score.coerceIn(0, 100_000)
            val safeAcc = accuracyPercent.coerceIn(0, 100)
            val safeCombo = maxCombo.coerceIn(0, 500)
            val maxAllowedXpForScore = if (safeScore <= 0 || safeAcc <= 0) 0 else (safeScore / 10).coerceIn(10, 150)
            val safeXp = xpEarned.coerceIn(0, maxAllowedXpForScore)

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

            val userDocRef = db.collection("users").document(uid)
            val snap = userDocRef.get().await()
            val freshProfile = if (snap.exists()) {
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                currentProfile
            }

            val currentXp = freshProfile?.totalXp ?: currentProfile?.totalXp ?: 0L
            val nextXp = (currentXp + safeXp).coerceIn(0L, DojoRankSystem.MAX_TOTAL_XP)
            val bestScore = maxOf(
                freshProfile?.bestQuizScore ?: currentProfile?.bestQuizScore ?: 0L,
                safeScore.toLong()
            )
            userDocRef.update(
                mapOf(
                    "totalXp" to nextXp,
                    "bestQuizScore" to bestScore,
                    "lastStudyDate" to todayDateString(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncLeaderboardInternal(
                uid = uid,
                displayName = freshProfile?.displayName ?: currentProfile?.displayName ?: "Pelajar Nihongo",
                targetTrack = freshProfile?.targetTrack ?: currentProfile?.targetTrack ?: StudyTrack.JFT_BASIC.code,
                totalXp = nextXp,
                bestQuizScore = bestScore,
                streakDays = freshProfile?.streakDays ?: currentProfile?.streakDays ?: 1L,
                completedCount = freshProfile?.completedLessonIds?.size ?: currentProfile?.completedLessonIds?.size ?: 0,
                isSuperAdmin = isSuperAdmin
            )

            Result.success(safeXp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun reconcileUserXp(
        userId: String,
        currentProfile: UserProfile?,
        examAttempts: List<ExamAttempt>,
        gameScores: List<GameScore>,
        isSuperAdmin: Boolean
    ): Result<Long> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val userDocRef = db.collection("users").document(uid)
            val snap = userDocRef.get().await()
            val freshProfile = if (snap.exists()) {
                snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            } else {
                currentProfile
            }
            val completedIds = freshProfile?.completedLessonIds.orEmpty().distinct()
            val pureXp = DojoRankSystem.calculatePureEarnedXp(
                completedLessonCount = completedIds.size,
                examAttempts = examAttempts,
                gameScores = gameScores
            )
            userDocRef.update(
                mapOf(
                    "completedLessonIds" to completedIds,
                    "totalXp" to pureXp,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            syncLeaderboardInternal(
                uid = uid,
                displayName = freshProfile?.displayName ?: currentProfile?.displayName ?: "Pelajar Nihongo",
                targetTrack = freshProfile?.targetTrack ?: currentProfile?.targetTrack ?: StudyTrack.JFT_BASIC.code,
                totalXp = pureXp,
                bestQuizScore = freshProfile?.bestQuizScore ?: currentProfile?.bestQuizScore ?: 0L,
                streakDays = freshProfile?.streakDays ?: currentProfile?.streakDays ?: 1L,
                completedCount = completedIds.size,
                isSuperAdmin = isSuperAdmin
            )
            Result.success(pureXp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Community Chat Mutations ---

    suspend fun postCommunityMessage(
        userId: String,
        authorName: String,
        authorLevel: Int,
        isSuperAdmin: Boolean,
        channel: CommunityChannel,
        text: String,
        attachment: PendingAttachment? = null
    ): Result<Unit> {
        var path = "community_messages"
        return try {
            val uid = requireUserId(userId)
            val safeText = text.trim().take(500)
            require(safeText.isNotEmpty() || attachment != null) { "Pesan atau lampiran tidak boleh kosong." }
            val safeAuthor = authorName.trim().take(80).ifEmpty { "Pelajar Nihongo" }

            val docRef = db.collection("community_messages").document()
            path = docRef.path
            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to safeAuthor,
                "authorLevel" to authorLevel.coerceIn(1, 200).toLong(),
                "authorRole" to if (isSuperAdmin) "SUPERADMIN" else "MEMBER",
                "channel" to channel.code,
                "text" to safeText,
                "status" to "ACTIVE",
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (attachment != null) {
                require(attachment.sizeBytes in 1L..524_288L && attachment.base64Data.length <= 720_000) {
                    "Ukuran file lampiran melebihi batas."
                }
                payload["attachmentType"] = attachment.type
                payload["attachmentName"] = attachment.name.trim().take(140).ifEmpty { "lampiran" }
                payload["attachmentMime"] = attachment.mimeType.trim().take(100)
                payload["attachmentSizeBytes"] = attachment.sizeBytes
                payload["attachmentData"] = attachment.base64Data
            }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityMessage(userId: String, messageId: String): Result<Unit> {
        val path = "community_messages/$messageId"
        return try {
            requireUserId(userId)
            require(messageId.isNotBlank()) { "ID pesan kosong." }
            db.collection("community_messages").document(messageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Superadmin Dashboard Mutations ---

    suspend fun createAnnouncement(
        userId: String,
        authorName: String,
        title: String,
        body: String
    ): Result<Unit> {
        var path = "announcements"
        return try {
            val uid = requireUserId(userId)
            val safeTitle = title.trim().take(100)
            val safeBody = body.trim().take(400)
            require(safeTitle.isNotEmpty() && safeBody.isNotEmpty()) {
                "Judul dan isi pengumuman wajib diisi."
            }
            val safeAuthor = authorName.trim().take(80).ifEmpty { "Superadmin Dojo" }
            val docRef = db.collection("announcements").document()
            path = docRef.path
            val payload = mapOf(
                "authorId" to uid,
                "authorName" to safeAuthor,
                "title" to safeTitle,
                "body" to safeBody,
                "active" to true,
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

    suspend fun toggleAnnouncementActive(userId: String, announcementId: String, active: Boolean): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId(userId)
            db.collection("announcements").document(announcementId).update(
                mapOf(
                    "active" to active,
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

    suspend fun deleteAnnouncement(userId: String, announcementId: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId(userId)
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun moderateLeaderboardUser(
        adminUserId: String,
        targetEntry: LeaderboardEntry,
        newMuted: Boolean,
        bonusXpDelta: Long,
        resetXp: Boolean = false
    ): Result<Unit> {
        val targetUid = targetEntry.userId.ifBlank { targetEntry.id }
        val path = "leaderboard/$targetUid"
        return try {
            val uid = requireUserId(adminUserId)
            require(targetUid.isNotBlank()) { "Target pengguna tidak valid." }
            require(isCallerAuthorizedSuperAdmin(uid)) {
                "Akses ditolak: hanya Superadmin yang dapat memoderasi pengguna."
            }
            if (!resetXp) {
                require(bonusXpDelta in -10_000L..10_000L) {
                    "Perubahan XP moderasi dibatasi antara -10.000 hingga +10.000 XP per aksi."
                }
            }
            require(!(uid == targetUid && bonusXpDelta > 0L)) {
                "Superadmin tidak dapat menambah bonus XP ke akun sendiri."
            }

            val callerIsOwner = isBootstrappedSuperAdmin()
            val lbDocRef = db.collection("leaderboard").document(targetUid)
            val lbSnap = lbDocRef.get().await()
            val freshRole = lbSnap.getString("role") ?: targetEntry.role
            val freshXp = (lbSnap.getLong("totalXp") ?: targetEntry.totalXp).coerceIn(0L, DojoRankSystem.MAX_TOTAL_XP)

            if (!callerIsOwner) {
                val targetIsAdmin = freshRole == "SUPERADMIN"
                require(!targetIsAdmin) {
                    "Hanya pemilik utama yang dapat memoderasi akun Superadmin."
                }
            }

            val nextXp = if (resetXp) {
                0L
            } else {
                (freshXp + bonusXpDelta).coerceIn(0L, DojoRankSystem.MAX_TOTAL_XP)
            }
            val nextLevel = DojoRankSystem.levelForXp(nextXp).toLong()

            lbDocRef.update(
                mapOf(
                    "totalXp" to nextXp,
                    "level" to nextLevel,
                    "muted" to newMuted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            // Mirror moderation to user profile if present
            val userDoc = db.collection("users").document(targetUid)
            val userSnap = userDoc.get().await()
            if (userSnap.exists()) {
                userDoc.update(
                    mapOf(
                        "totalXp" to nextXp,
                        "muted" to newMuted,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setUserAdminRole(
        adminUserId: String,
        targetEntry: LeaderboardEntry,
        promoteToAdmin: Boolean
    ): Result<Unit> {
        val targetUid = targetEntry.userId.ifBlank { targetEntry.id }
        val path = "admins/$targetUid"
        return try {
            val uid = requireUserId(adminUserId)
            require(targetUid.isNotBlank()) { "Target UID tidak valid." }
            require(isBootstrappedSuperAdmin()) {
                "Hanya pemilik utama yang dapat mengatur hak Superadmin."
            }
            require(uid != targetUid) {
                "Tidak dapat mengubah hak Superadmin akun sendiri."
            }

            if (promoteToAdmin) {
                db.collection("admins").document(targetUid).set(
                    mapOf(
                        "userId" to targetUid,
                        "grantedBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                db.collection("admins").document(targetUid).delete().await()
            }

            val roleStr = if (promoteToAdmin) "SUPERADMIN" else "MEMBER"
            db.collection("leaderboard").document(targetUid).update(
                mapOf(
                    "role" to roleStr,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            val userDoc = db.collection("users").document(targetUid)
            if (userDoc.get().await().exists()) {
                userDoc.update(
                    mapOf(
                        "role" to roleStr,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
