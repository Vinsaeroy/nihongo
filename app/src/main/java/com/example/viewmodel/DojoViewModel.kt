package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.DojoRepository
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
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class DojoViewModel(
    private val repository: DojoRepository,
    val currentUserId: String,
    initialDisplayName: String
) : ViewModel() {

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    val isBootstrappedOwner: Boolean = repository.isBootstrappedSuperAdmin()

    val isSuperAdminState: StateFlow<Boolean> = repository.observeIsSuperAdmin(currentUserId)
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing superadmin status", error)
            emit(false)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = isBootstrappedOwner
        )

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing profile", rootError)
            emit(UiState.Error(rootError.message ?: "Gagal memuat profil belajar"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val examAttemptsState: StateFlow<UiState<List<ExamAttempt>>> = repository.observeExamAttempts(currentUserId)
        .map<List<ExamAttempt>, UiState<List<ExamAttempt>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing exam attempts", rootError)
            emit(UiState.Error(rootError.message ?: "Gagal memuat riwayat ujian"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val studyCardsState: StateFlow<UiState<List<StudyCard>>> = repository.observeStudyCards(currentUserId)
        .map<List<StudyCard>, UiState<List<StudyCard>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing study cards", rootError)
            emit(UiState.Error(rootError.message ?: "Gagal memuat flashcard"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val gameScoresState: StateFlow<UiState<List<GameScore>>> = repository.observeGameScores(currentUserId)
        .map<List<GameScore>, UiState<List<GameScore>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing game scores", rootError)
            emit(UiState.Error(rootError.message ?: "Gagal memuat skor game"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository.observeLeaderboard(currentUserId)
        .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing leaderboard", rootError)
            emit(UiState.Error(rootError.message ?: "Gagal memuat papan peringkat"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val communityMessagesState: StateFlow<UiState<List<CommunityMessage>>> = repository.observeCommunityMessages(currentUserId)
        .map<List<CommunityMessage>, UiState<List<CommunityMessage>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing community messages", rootError)
            emit(UiState.Error(rootError.message ?: "Gagal memuat chat komunitas"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    val announcementsState: StateFlow<UiState<List<CommunityAnnouncement>>> = repository.observeAnnouncements(currentUserId)
        .map<List<CommunityAnnouncement>, UiState<List<CommunityAnnouncement>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing announcements", rootError)
            emit(UiState.Error(rootError.message ?: "Gagal memuat pengumuman"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                userId = currentUserId,
                rawDisplayName = initialDisplayName,
                isSuperAdmin = repository.isBootstrappedSuperAdmin()
            )
        }
    }

    private val inFlightLessonIds = mutableSetOf<String>()
    private val inFlightModerationUserIds = mutableSetOf<String>()
    private var isSavingExam = false
    private var isSavingGame = false
    private var isReconcilingXp = false

    private fun currentProfileOrNull(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    fun updateDisplayName(newName: String) {
        viewModelScope.launch {
            val res = repository.updateDisplayName(
                userId = currentUserId,
                newDisplayName = newName,
                currentProfile = currentProfileOrNull(),
                isSuperAdmin = isSuperAdminState.value
            )
            _toastEvents.tryEmit(
                if (res.isSuccess) "Nama profil diperbarui" else "Gagal memperbarui nama profil"
            )
        }
    }

    fun setTargetTrack(track: StudyTrack) {
        viewModelScope.launch {
            val res = repository.updateTargetTrack(
                userId = currentUserId,
                track = track,
                currentProfile = currentProfileOrNull(),
                isSuperAdmin = isSuperAdminState.value
            )
            if (res.isSuccess) {
                _toastEvents.tryEmit("Target belajar diubah ke ${track.label}")
            } else {
                _toastEvents.tryEmit("Gagal menyimpan target belajar")
            }
        }
    }

    fun toggleLessonCompleted(lessonId: String) {
        val cleanId = lessonId.trim()
        if (cleanId.isEmpty() || !inFlightLessonIds.add(cleanId)) return
        viewModelScope.launch {
            try {
                val profile = currentProfileOrNull()
                val res = repository.toggleLessonCompleted(
                    userId = currentUserId,
                    lessonId = cleanId,
                    currentProfile = profile,
                    isSuperAdmin = isSuperAdminState.value
                )
                if (res.isSuccess) {
                    val added = res.getOrDefault(false)
                    _toastEvents.tryEmit(
                        if (added) "+30 XP! Materi ditandai selesai" else "Status selesai dibatalkan (-30 XP)"
                    )
                } else {
                    _toastEvents.tryEmit("Gagal memperbarui progres materi")
                }
            } finally {
                inFlightLessonIds.remove(cleanId)
            }
        }
    }

    fun saveExamAttempt(
        examType: String,
        examTitle: String,
        score: Int,
        maxScore: Int,
        correctCount: Int,
        totalQuestions: Int,
        passed: Boolean,
        durationSeconds: Int
    ) {
        if (isSavingExam) return
        isSavingExam = true
        viewModelScope.launch {
            try {
                val res = repository.recordExamAttempt(
                    userId = currentUserId,
                    examType = examType,
                    examTitle = examTitle,
                    score = score,
                    maxScore = maxScore,
                    correctCount = correctCount,
                    totalQuestions = totalQuestions,
                    passed = passed,
                    durationSeconds = durationSeconds,
                    currentProfile = currentProfileOrNull(),
                    isSuperAdmin = isSuperAdminState.value
                )
                if (res.isSuccess) {
                    val awardedXp = res.getOrDefault(0L)
                    _toastEvents.tryEmit(
                        when {
                            passed && awardedXp > 0L -> "Lulus! Hasil ujian tersimpan (+$awardedXp XP)"
                            awardedXp > 0L -> "Hasil ujian tersimpan (+$awardedXp XP)"
                            else -> "Hasil ujian tersimpan (Jawab benar minimal 1 soal untuk XP)"
                        }
                    )
                } else {
                    _toastEvents.tryEmit("Gagal menyimpan hasil simulasi ujian")
                }
            } finally {
                isSavingExam = false
            }
        }
    }

    fun bookmarkToFlashcard(
        japanese: String,
        reading: String,
        meaning: String,
        category: String,
        level: String,
        note: String = ""
    ) {
        viewModelScope.launch {
            val cleanJp = japanese.trim()
            val existingCards = (studyCardsState.value as? UiState.Success)?.data.orEmpty()
            val existing = existingCards.firstOrNull { it.japanese == cleanJp }
            if (existing != null && existing.id.isNotBlank()) {
                val res = repository.deleteStudyCard(currentUserId, existing.id)
                if (res.isSuccess) {
                    _toastEvents.tryEmit("Batal simpan • Dihapus dari Flashcard")
                } else {
                    _toastEvents.tryEmit("Gagal membatalkan flashcard")
                }
                return@launch
            }
            val res = repository.addStudyCard(
                userId = currentUserId,
                japanese = cleanJp,
                reading = reading,
                meaning = meaning,
                category = category,
                level = level,
                note = note
            )
            if (res.isSuccess) {
                _toastEvents.tryEmit("Disimpan ke Flashcard Saya")
            } else {
                _toastEvents.tryEmit("Gagal menyimpan flashcard")
            }
        }
    }

    fun markFlashcardReview(card: StudyCard, mastered: Boolean) {
        viewModelScope.launch {
            val res = repository.reviewStudyCard(
                userId = currentUserId,
                cardId = card.id,
                mastered = mastered,
                newReviewCount = card.reviewCount + 1L
            )
            if (res.isSuccess) {
                _toastEvents.tryEmit(if (mastered) "Ditandai Hafal!" else "Ditandai Perlu Diulang")
            } else {
                _toastEvents.tryEmit("Gagal memperbarui flashcard")
            }
        }
    }

    fun deleteFlashcard(cardId: String) {
        viewModelScope.launch {
            val res = repository.deleteStudyCard(currentUserId, cardId)
            if (res.isSuccess) {
                _toastEvents.tryEmit("Flashcard dihapus")
            } else {
                _toastEvents.tryEmit("Gagal menghapus flashcard")
            }
        }
    }

    fun saveGameScore(
        gameMode: String,
        score: Int,
        accuracyPercent: Int,
        maxCombo: Int,
        xpEarned: Int
    ) {
        if (isSavingGame) return
        isSavingGame = true
        viewModelScope.launch {
            try {
                val res = repository.recordGameScore(
                    userId = currentUserId,
                    gameMode = gameMode,
                    score = score,
                    accuracyPercent = accuracyPercent,
                    maxCombo = maxCombo,
                    xpEarned = xpEarned,
                    currentProfile = currentProfileOrNull(),
                    isSuperAdmin = isSuperAdminState.value
                )
                if (res.isSuccess) {
                    val awardedXp = res.getOrDefault(0)
                    if (awardedXp > 0) {
                        _toastEvents.tryEmit("Skor game tersimpan! +$awardedXp XP")
                    } else {
                        _toastEvents.tryEmit("Skor game tersimpan (Jawab benar untuk mendapat XP)")
                    }
                }
            } finally {
                isSavingGame = false
            }
        }
    }

    fun reconcileMyXp() {
        if (isReconcilingXp) return
        isReconcilingXp = true
        viewModelScope.launch {
            try {
                val attempts = (examAttemptsState.value as? UiState.Success)?.data.orEmpty()
                val scores = (gameScoresState.value as? UiState.Success)?.data.orEmpty()
                val res = repository.reconcileUserXp(
                    userId = currentUserId,
                    currentProfile = currentProfileOrNull(),
                    examAttempts = attempts,
                    gameScores = scores,
                    isSuperAdmin = isSuperAdminState.value
                )
                if (res.isSuccess) {
                    val pureXp = res.getOrDefault(0L)
                    _toastEvents.tryEmit("XP berhasil disinkronkan sesuai progres murni ($pureXp XP)")
                } else {
                    _toastEvents.tryEmit("Gagal menyinkronkan ulang XP")
                }
            } finally {
                isReconcilingXp = false
            }
        }
    }

    // --- Community Chat Actions ---

    fun sendCommunityMessage(
        channel: CommunityChannel,
        text: String,
        attachment: PendingAttachment? = null
    ) {
        viewModelScope.launch {
            val profile = currentProfileOrNull()
            if (profile?.muted == true) {
                _toastEvents.tryEmit("Akun Anda sedang dibisukan di chat komunitas oleh Superadmin.")
                return@launch
            }
            val xp = profile?.totalXp ?: 0L
            val res = repository.postCommunityMessage(
                userId = currentUserId,
                authorName = profile?.displayName ?: "Pelajar Nihongo",
                authorLevel = DojoRankSystem.levelForXp(xp),
                isSuperAdmin = isSuperAdminState.value,
                channel = channel,
                text = text,
                attachment = attachment
            )
            if (res.isSuccess && attachment != null) {
                _toastEvents.tryEmit("Lampiran ${attachment.name} berhasil dibagikan!")
            } else if (res.isFailure) {
                _toastEvents.tryEmit("Gagal mengirim pesan ke komunitas")
            }
        }
    }

    fun deleteCommunityMessage(messageId: String) {
        viewModelScope.launch {
            val res = repository.deleteCommunityMessage(currentUserId, messageId)
            _toastEvents.tryEmit(if (res.isSuccess) "Pesan dihapus" else "Gagal menghapus pesan")
        }
    }

    // --- Superadmin Actions ---

    fun createAnnouncement(title: String, body: String) {
        if (!isSuperAdminState.value) {
            _toastEvents.tryEmit("Akses ditolak: hanya Superadmin yang dapat membuat pengumuman")
            return
        }
        viewModelScope.launch {
            val profile = currentProfileOrNull()
            val res = repository.createAnnouncement(
                userId = currentUserId,
                authorName = profile?.displayName ?: "Superadmin Dojo",
                title = title,
                body = body
            )
            _toastEvents.tryEmit(if (res.isSuccess) "Pengumuman diterbitkan ke Komunitas!" else "Gagal menerbitkan pengumuman")
        }
    }

    fun toggleAnnouncementActive(announcementId: String, active: Boolean) {
        if (!isSuperAdminState.value) {
            _toastEvents.tryEmit("Akses ditolak: hanya Superadmin yang dapat mengubah pengumuman")
            return
        }
        viewModelScope.launch {
            val res = repository.toggleAnnouncementActive(currentUserId, announcementId, active)
            _toastEvents.tryEmit(
                if (res.isSuccess) {
                    if (active) "Pengumuman diaktifkan" else "Pengumuman dinonaktifkan"
                } else "Gagal memperbarui pengumuman"
            )
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        if (!isSuperAdminState.value) {
            _toastEvents.tryEmit("Akses ditolak: hanya Superadmin yang dapat menghapus pengumuman")
            return
        }
        viewModelScope.launch {
            val res = repository.deleteAnnouncement(currentUserId, announcementId)
            _toastEvents.tryEmit(if (res.isSuccess) "Pengumuman dihapus" else "Gagal menghapus pengumuman")
        }
    }

    fun moderateUser(
        target: LeaderboardEntry,
        muted: Boolean,
        bonusXpDelta: Long,
        resetXp: Boolean = false
    ) {
        if (!isSuperAdminState.value) {
            _toastEvents.tryEmit("Akses ditolak: hanya Superadmin yang dapat memoderasi pengguna")
            return
        }
        val targetUid = target.userId.ifBlank { target.id }
        if (targetUid.isBlank()) return
        if (targetUid == currentUserId && bonusXpDelta > 0L) {
            _toastEvents.tryEmit("Tidak dapat menambah bonus XP ke akun sendiri")
            return
        }
        if (!isBootstrappedOwner && target.role == "SUPERADMIN") {
            _toastEvents.tryEmit("Hanya pemilik utama yang dapat memoderasi akun Superadmin")
            return
        }
        if (!inFlightModerationUserIds.add(targetUid)) return
        viewModelScope.launch {
            try {
                val res = repository.moderateLeaderboardUser(
                    adminUserId = currentUserId,
                    targetEntry = target,
                    newMuted = muted,
                    bonusXpDelta = bonusXpDelta,
                    resetXp = resetXp
                )
                _toastEvents.tryEmit(
                    if (res.isSuccess) {
                        when {
                            resetXp -> "XP ${target.displayName} berhasil direset ke 0"
                            bonusXpDelta > 0L -> "Bonus +$bonusXpDelta XP diberikan ke ${target.displayName}"
                            bonusXpDelta < 0L -> "XP ${target.displayName} dikurangi ${-bonusXpDelta} XP"
                            muted -> "${target.displayName} dibisukan dari chat"
                            else -> "Status bisu ${target.displayName} dicabut"
                        }
                    } else {
                        res.exceptionOrNull()?.message ?: "Gagal memoderasi pengguna"
                    }
                )
            } finally {
                inFlightModerationUserIds.remove(targetUid)
            }
        }
    }

    fun setUserAdminRole(target: LeaderboardEntry, promote: Boolean) {
        if (!isBootstrappedOwner) {
            _toastEvents.tryEmit("Hanya pemilik utama yang bisa mengatur role Superadmin")
            return
        }
        val targetUid = target.userId.ifBlank { target.id }
        if (targetUid.isBlank() || targetUid == currentUserId) {
            _toastEvents.tryEmit("Tidak dapat mengubah hak Superadmin akun sendiri")
            return
        }
        if (!inFlightModerationUserIds.add(targetUid)) return
        viewModelScope.launch {
            try {
                val res = repository.setUserAdminRole(currentUserId, target, promote)
                _toastEvents.tryEmit(
                    if (res.isSuccess) {
                        if (promote) "${target.displayName} dipromosikan jadi Superadmin"
                        else "Hak Superadmin ${target.displayName} dicabut"
                    } else {
                        res.exceptionOrNull()?.message ?: "Gagal mengubah hak Superadmin"
                    }
                )
            } finally {
                inFlightModerationUserIds.remove(targetUid)
            }
        }
    }

    private companion object {
        const val TAG = "DojoViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
