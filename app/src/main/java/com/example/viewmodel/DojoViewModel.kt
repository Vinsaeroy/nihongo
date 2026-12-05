package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.DojoRepository
import com.example.data.model.ExamAttempt
import com.example.data.model.GameScore
import com.example.data.model.StudyCard
import com.example.data.model.StudyTrack
import com.example.data.model.UserProfile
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

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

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

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, initialDisplayName)
        }
    }

    private fun currentProfileOrNull(): UserProfile? =
        (profileState.value as? UiState.Success)?.data

    fun setTargetTrack(track: StudyTrack) {
        viewModelScope.launch {
            val res = repository.updateTargetTrack(currentUserId, track)
            if (res.isSuccess) {
                _toastEvents.tryEmit("Target belajar diubah ke ${track.label}")
            } else {
                _toastEvents.tryEmit("Gagal menyimpan target belajar")
            }
        }
    }

    fun toggleLessonCompleted(lessonId: String) {
        viewModelScope.launch {
            val profile = currentProfileOrNull()
            val alreadyDone = profile?.completedLessonIds?.contains(lessonId) == true
            val res = repository.toggleLessonCompleted(currentUserId, lessonId, profile)
            if (res.isSuccess) {
                _toastEvents.tryEmit(
                    if (alreadyDone) "Status selesai dibatalkan" else "+30 XP! Materi ditandai selesai"
                )
            } else {
                _toastEvents.tryEmit("Gagal memperbarui progres materi")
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
        viewModelScope.launch {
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
                currentProfile = currentProfileOrNull()
            )
            if (res.isSuccess) {
                _toastEvents.tryEmit(
                    if (passed) "Lulus! Hasil ujian tersimpan (+120 XP)" else "Hasil ujian tersimpan (+50 XP)"
                )
            } else {
                _toastEvents.tryEmit("Gagal menyimpan hasil simulasi ujian")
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
            val existingCards = (studyCardsState.value as? UiState.Success)?.data.orEmpty()
            if (existingCards.any { it.japanese == japanese.trim() }) {
                _toastEvents.tryEmit("Sudah ada di Flashcard Anda")
                return@launch
            }
            val res = repository.addStudyCard(
                userId = currentUserId,
                japanese = japanese,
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
        viewModelScope.launch {
            val res = repository.recordGameScore(
                userId = currentUserId,
                gameMode = gameMode,
                score = score,
                accuracyPercent = accuracyPercent,
                maxCombo = maxCombo,
                xpEarned = xpEarned,
                currentProfile = currentProfileOrNull()
            )
            if (res.isSuccess) {
                _toastEvents.tryEmit("Skor game tersimpan! +$xpEarned XP")
            }
        }
    }

    private companion object {
        const val TAG = "DojoViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }
}
