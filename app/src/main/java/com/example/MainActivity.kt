package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.DojoRepository
import com.example.data.firebase.signOutUser
import com.example.data.local.OfflineDojoStore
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
import com.example.ui.auth.AuthScreen
import com.example.ui.components.SketchDivider
import com.example.ui.components.sketchDotGridBackground
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SuperadminScreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NihongoDojoTheme
import com.example.util.DojoSoundManager
import com.example.util.JapaneseTtsManager
import com.example.util.PendingAttachment
import com.example.viewmodel.DojoViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NihongoDojoTheme {
                AppContent()
            }
        }
    }
}

private enum class DojoDestination(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    LEARN("Materi", Icons.Filled.AutoStories, Icons.Outlined.AutoStories),
    EXAM("Simulasi", Icons.Filled.Assignment, Icons.Outlined.Assignment),
    GAMES("Game", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports),
    COMMUNITY("Komunitas", Icons.Filled.Forum, Icons.Outlined.Forum)
}

private enum class OverlayScreen {
    NONE,
    PROFILE,
    SUPERADMIN
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val isFirebaseReady = remember(context) {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            FirebaseApp.getApps(context).isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    // Even if APK was built without google-services.json, always show the Login/Welcome screen first before entering Offline Mode
    if (!isFirebaseReady) {
        val offlineStore = remember(context) { OfflineDojoStore(context) }
        var offlineLoggedIn by rememberSaveable { mutableStateOf(false) }
        if (!offlineLoggedIn) {
            val savedProfile = remember(offlineStore) { offlineStore.loadProfile() }
            AuthScreen(
                onAuthSuccess = {},
                isOfflineBuild = true,
                initialOfflineName = savedProfile.displayName.takeIf { it != "Pelajar Nihongo" }.orEmpty(),
                onContinueOffline = { enteredName ->
                    if (enteredName.isNotBlank()) {
                        val updated = savedProfile.copy(displayName = enteredName.take(60))
                        offlineStore.saveProfile(updated)
                    }
                    offlineLoggedIn = true
                }
            )
        } else {
            OfflineDojoShell(onSignOutToLogin = { offlineLoggedIn = false })
        }
        return
    }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose {
            Firebase.auth.removeAuthStateListener(listener)
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
    } else {
        key(user.uid) {
            AuthenticatedDojoShell(
                currentUserId = user.uid,
                userDisplayName = user.displayName ?: "Pelajar Nihongo",
                userEmail = user.email ?: ""
            )
        }
    }
}

@Composable
private fun AuthenticatedDojoShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: DojoViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                DojoViewModel(
                    repository = DojoRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = userDisplayName
                )
            }
        }
    )

    val isSuperAdmin by viewModel.isSuperAdminState.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val examAttemptsState by viewModel.examAttemptsState.collectAsStateWithLifecycle()
    val studyCardsState by viewModel.studyCardsState.collectAsStateWithLifecycle()
    val gameScoresState by viewModel.gameScoresState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val communityMessagesState by viewModel.communityMessagesState.collectAsStateWithLifecycle()
    val announcementsState by viewModel.announcementsState.collectAsStateWithLifecycle()

    val profile: UserProfile? = (profileState as? UiState.Success)?.data
    val examAttempts: List<ExamAttempt> = (examAttemptsState as? UiState.Success)?.data.orEmpty()
    val studyCards: List<StudyCard> = (studyCardsState as? UiState.Success)?.data.orEmpty()
    val gameScores: List<GameScore> = (gameScoresState as? UiState.Success)?.data.orEmpty()
    val leaderboard: List<LeaderboardEntry> = (leaderboardState as? UiState.Success)?.data.orEmpty()
    val communityMessages: List<CommunityMessage> = (communityMessagesState as? UiState.Success)?.data.orEmpty()
    val announcements: List<CommunityAnnouncement> = (announcementsState as? UiState.Success)?.data.orEmpty()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val errorBanner = (profileState as? UiState.Error)?.message
        ?: (examAttemptsState as? UiState.Error)?.message
        ?: (studyCardsState as? UiState.Error)?.message

    DojoShellUi(
        currentUserId = currentUserId,
        profile = profile,
        userDisplayName = userDisplayName,
        userEmail = userEmail,
        isOfflineMode = false,
        isSuperAdmin = isSuperAdmin,
        isBootstrappedOwner = viewModel.isBootstrappedOwner,
        examAttempts = examAttempts,
        studyCards = studyCards,
        gameScores = gameScores,
        leaderboard = leaderboard,
        communityMessages = communityMessages,
        announcements = announcements,
        snackbarHostState = snackbarHostState,
        errorBanner = errorBanner,
        onUpdateDisplayName = viewModel::updateDisplayName,
        onSelectTrack = viewModel::setTargetTrack,
        onToggleLessonCompleted = viewModel::toggleLessonCompleted,
        onBookmarkItem = viewModel::bookmarkToFlashcard,
        onSaveExamAttempt = viewModel::saveExamAttempt,
        onSaveGameScore = viewModel::saveGameScore,
        onReviewCard = viewModel::markFlashcardReview,
        onDeleteCard = viewModel::deleteFlashcard,
        onSendCommunityMessage = viewModel::sendCommunityMessage,
        onDeleteCommunityMessage = viewModel::deleteCommunityMessage,
        onCreateAnnouncement = viewModel::createAnnouncement,
        onToggleAnnouncementActive = viewModel::toggleAnnouncementActive,
        onDeleteAnnouncement = viewModel::deleteAnnouncement,
        onModerateUser = viewModel::moderateUser,
        onSetUserAdminRole = viewModel::setUserAdminRole,
        onSignOut = { signOutUser(credentialManager, scope) }
    )
}

@Composable
private fun OfflineDojoShell(
    onSignOutToLogin: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val store = remember(context) { OfflineDojoStore(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    var profile by remember { mutableStateOf(store.loadProfile()) }
    var studyCards by remember { mutableStateOf(store.loadStudyCards()) }
    var examAttempts by remember { mutableStateOf(store.loadExamAttempts()) }
    var gameScores by remember { mutableStateOf(store.loadGameScores()) }
    var communityMessages by remember { mutableStateOf(store.loadCommunityMessages()) }
    var announcements by remember { mutableStateOf(store.loadAnnouncements()) }

    val localLeaderboard = remember(profile) { store.toLocalLeaderboard(profile) }

    fun showToast(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    DojoShellUi(
        currentUserId = profile.userId,
        profile = profile,
        userDisplayName = profile.displayName,
        userEmail = "Mode Offline (Belum Login)",
        isOfflineMode = true,
        isSuperAdmin = false,
        isBootstrappedOwner = false,
        examAttempts = examAttempts,
        studyCards = studyCards,
        gameScores = gameScores,
        leaderboard = localLeaderboard,
        communityMessages = communityMessages,
        announcements = announcements,
        snackbarHostState = snackbarHostState,
        errorBanner = null,
        onUpdateDisplayName = { newName ->
            val cleaned = newName.trim().take(60)
            if (cleaned.isNotEmpty()) {
                val updated = profile.copy(displayName = cleaned)
                profile = updated
                store.saveProfile(updated)
                showToast("Nama profil diperbarui")
            }
        },
        onSelectTrack = { track ->
            val updated = profile.copy(targetTrack = track.code)
            profile = updated
            store.saveProfile(updated)
            showToast("Target belajar diubah ke ${track.label}")
        },
        onToggleLessonCompleted = { lessonId ->
            val current = profile.completedLessonIds.toMutableList()
            val added = if (lessonId in current) {
                current.remove(lessonId)
                false
            } else {
                current.add(lessonId)
                true
            }
            val updated = profile.copy(
                completedLessonIds = current,
                totalXp = profile.totalXp + if (added) 30L else 0L
            )
            profile = updated
            store.saveProfile(updated)
            if (added) showToast("Materi selesai! +30 XP")
        },
        onBookmarkItem = { jp, reading, meaning, category, level, note ->
            val cleanJp = jp.trim()
            val existing = studyCards.firstOrNull { it.japanese == cleanJp }
            if (existing != null) {
                val updatedCards = studyCards.filterNot { it.id == existing.id }
                studyCards = updatedCards
                store.saveStudyCards(updatedCards)
                showToast("Batal simpan • Dihapus dari Flashcard")
            } else {
                val newCard = StudyCard(
                    id = "card_${System.currentTimeMillis()}",
                    userId = "local_user",
                    japanese = cleanJp,
                    reading = reading,
                    meaning = meaning,
                    category = category,
                    level = level,
                    note = note
                )
                val updatedCards = listOf(newCard) + studyCards
                studyCards = updatedCards
                store.saveStudyCards(updatedCards)
                showToast("Tersimpan ke Flashcard!")
            }
        },
        onSaveExamAttempt = { examType, examTitle, score, maxScore, correctCount, totalQuestions, passed, durationSeconds ->
            val attempt = ExamAttempt(
                id = "exam_${System.currentTimeMillis()}",
                userId = "local_user",
                examType = examType,
                examTitle = examTitle,
                score = score.toLong(),
                maxScore = maxScore.toLong(),
                correctCount = correctCount.toLong(),
                totalQuestions = totalQuestions.toLong(),
                passed = passed,
                durationSeconds = durationSeconds.toLong()
            )
            val updatedAttempts = listOf(attempt) + examAttempts
            examAttempts = updatedAttempts
            store.saveExamAttempts(updatedAttempts)

            val earnedXp = if (passed) 120L else 50L
            val updatedProfile = profile.copy(totalXp = profile.totalXp + earnedXp)
            profile = updatedProfile
            store.saveProfile(updatedProfile)
            showToast(if (passed) "Lulus simulasi! +$earnedXp XP" else "Hasil tersimpan! +$earnedXp XP")
        },
        onSaveGameScore = { gameMode, score, accuracyPercent, maxCombo, xpEarned ->
            val gs = GameScore(
                id = "game_${System.currentTimeMillis()}",
                userId = "local_user",
                gameMode = gameMode,
                score = score.toLong(),
                accuracyPercent = accuracyPercent.toLong(),
                maxCombo = maxCombo.toLong(),
                xpEarned = xpEarned.toLong()
            )
            val updatedScores = listOf(gs) + gameScores
            gameScores = updatedScores
            store.saveGameScores(updatedScores)

            val updatedProfile = profile.copy(
                totalXp = profile.totalXp + xpEarned.toLong(),
                bestQuizScore = maxOf(profile.bestQuizScore, score.toLong())
            )
            profile = updatedProfile
            store.saveProfile(updatedProfile)
            showToast("Skor kuis tersimpan! +$xpEarned XP")
        },
        onReviewCard = { card, mastered ->
            val updatedCards = studyCards.map {
                if (it.id == card.id) it.copy(mastered = mastered, reviewCount = it.reviewCount + 1L) else it
            }
            studyCards = updatedCards
            store.saveStudyCards(updatedCards)
            val updatedProfile = profile.copy(totalXp = profile.totalXp + if (mastered) 15L else 5L)
            profile = updatedProfile
            store.saveProfile(updatedProfile)
        },
        onDeleteCard = { cardId ->
            val updatedCards = studyCards.filterNot { it.id == cardId }
            studyCards = updatedCards
            store.saveStudyCards(updatedCards)
            showToast("Flashcard dihapus.")
        },
        onSendCommunityMessage = { _, _, _ ->
            showToast("Login dengan akun Google diperlukan untuk mengirim pesan atau file di Komunitas.")
        },
        onDeleteCommunityMessage = { messageId ->
            val target = communityMessages.firstOrNull { it.id == messageId }
            if (target != null && target.authorId == profile.userId) {
                val updated = communityMessages.filterNot { it.id == messageId }
                communityMessages = updated
                store.saveCommunityMessages(updated)
                showToast("Pesan dihapus")
            } else {
                showToast("Login akun Superadmin diperlukan untuk moderasi pesan.")
            }
        },
        onCreateAnnouncement = { _, _ ->
            showToast("Login dengan akun Google Superadmin diperlukan untuk membuat pengumuman.")
        },
        onToggleAnnouncementActive = { _, _ ->
            showToast("Login dengan akun Google Superadmin diperlukan untuk mengatur pengumuman.")
        },
        onDeleteAnnouncement = { _ ->
            showToast("Login dengan akun Google Superadmin diperlukan untuk menghapus pengumuman.")
        },
        onModerateUser = { _, _, _ ->
            showToast("Login dengan akun Google Superadmin diperlukan untuk moderasi pengguna.")
        },
        onSetUserAdminRole = { _, _ ->
            showToast("Login dengan akun Google Superadmin diperlukan untuk mengatur hak admin.")
        },
        onSignOut = onSignOutToLogin
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DojoShellUi(
    currentUserId: String,
    profile: UserProfile?,
    userDisplayName: String,
    userEmail: String,
    isOfflineMode: Boolean,
    isSuperAdmin: Boolean,
    isBootstrappedOwner: Boolean,
    examAttempts: List<ExamAttempt>,
    studyCards: List<StudyCard>,
    gameScores: List<GameScore>,
    leaderboard: List<LeaderboardEntry>,
    communityMessages: List<CommunityMessage>,
    announcements: List<CommunityAnnouncement>,
    snackbarHostState: SnackbarHostState,
    errorBanner: String?,
    onUpdateDisplayName: (String) -> Unit,
    onSelectTrack: (StudyTrack) -> Unit,
    onToggleLessonCompleted: (String) -> Unit,
    onBookmarkItem: (String, String, String, String, String, String) -> Unit,
    onSaveExamAttempt: (String, String, Int, Int, Int, Int, Boolean, Int) -> Unit,
    onSaveGameScore: (String, Int, Int, Int, Int) -> Unit,
    onReviewCard: (StudyCard, Boolean) -> Unit,
    onDeleteCard: (String) -> Unit,
    onSendCommunityMessage: (CommunityChannel, String, PendingAttachment?) -> Unit,
    onDeleteCommunityMessage: (String) -> Unit,
    onCreateAnnouncement: (String, String) -> Unit,
    onToggleAnnouncementActive: (String, Boolean) -> Unit,
    onDeleteAnnouncement: (String) -> Unit,
    onModerateUser: (LeaderboardEntry, Boolean, Long) -> Unit,
    onSetUserAdminRole: (LeaderboardEntry, Boolean) -> Unit,
    onSignOut: (() -> Unit)?
) {
    val context = LocalContext.current
    val ttsManager = remember(context) { JapaneseTtsManager(context) }
    val soundManager = remember { DojoSoundManager() }
    var soundFxEnabled by rememberSaveable { mutableStateOf(true) }
    DisposableEffect(ttsManager, soundManager) {
        onDispose {
            ttsManager.shutdown()
            soundManager.release()
        }
    }
    LaunchedEffect(soundFxEnabled) {
        soundManager.setEnabled(soundFxEnabled)
    }

    var currentTabIdx by rememberSaveable { mutableIntStateOf(0) }
    var learnTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var communityTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var overlayScreenName by rememberSaveable { mutableStateOf(OverlayScreen.NONE.name) }
    val overlayScreen = remember(overlayScreenName) {
        runCatching { OverlayScreen.valueOf(overlayScreenName) }.getOrDefault(OverlayScreen.NONE)
    }

    val totalXp = profile?.totalXp ?: 0L
    val currentLevel = DojoRankSystem.levelForXp(totalXp)

    BackHandler(enabled = overlayScreen != OverlayScreen.NONE || currentTabIdx != 0) {
        if (overlayScreen != OverlayScreen.NONE) {
            overlayScreenName = OverlayScreen.NONE.name
        } else {
            currentTabIdx = 0
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 680.dp
        val activeDestination = DojoDestination.entries[currentTabIdx.coerceIn(0, DojoDestination.entries.lastIndex)]

        Scaffold(
            topBar = {
                Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Otodidak Kuasai Bahasa Jepang",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = {
                                    soundFxEnabled = !soundFxEnabled
                                    if (soundFxEnabled) {
                                        soundManager.setEnabled(true)
                                        soundManager.playStrokeChime()
                                    }
                                },
                                modifier = Modifier.testTag("topbar_sound_toggle")
                            ) {
                                Icon(
                                    imageVector = if (soundFxEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                    contentDescription = if (soundFxEnabled) "Matikan efek suara" else "Aktifkan efek suara",
                                    tint = if (soundFxEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (isSuperAdmin) {
                                IconButton(
                                    onClick = { overlayScreenName = OverlayScreen.SUPERADMIN.name },
                                    modifier = Modifier.testTag("topbar_superadmin_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AdminPanelSettings,
                                        contentDescription = "Buka Dashboard Superadmin",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .padding(end = 10.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { overlayScreenName = OverlayScreen.PROFILE.name }
                                    .testTag("account_profile_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Lv.$currentLevel • $totalXp XP",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.AccountCircle,
                                        contentDescription = "Buka Profil Pengguna",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    SketchDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    )
                }
            },
            bottomBar = {
                if (!useNavRail && overlayScreen == OverlayScreen.NONE) {
                    Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                        SketchDivider(
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        )
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp
                        ) {
                            val navColors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            DojoDestination.entries.forEachIndexed { idx, dest ->
                                val selected = currentTabIdx == idx
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTabIdx = idx },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = navColors,
                                    modifier = Modifier.testTag("nav_item_${dest.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .sketchDotGridBackground()
            ) {
                if (useNavRail && overlayScreen == OverlayScreen.NONE) {
                    val railColors = NavigationRailItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        DojoDestination.entries.forEachIndexed { idx, dest ->
                            val selected = currentTabIdx == idx
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTabIdx = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = dest.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = railColors
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        if (errorBanner != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Sinkronisasi Cloud: $errorBanner",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }

                        when (overlayScreen) {
                            OverlayScreen.PROFILE -> ProfileScreen(
                                profile = profile,
                                currentUserId = currentUserId,
                                userDisplayName = userDisplayName,
                                userEmail = userEmail,
                                isOfflineMode = isOfflineMode,
                                isSuperAdmin = isSuperAdmin,
                                leaderboard = leaderboard,
                                examAttempts = examAttempts,
                                studyCards = studyCards,
                                gameScores = gameScores,
                                onUpdateDisplayName = onUpdateDisplayName,
                                onSelectTrack = onSelectTrack,
                                onOpenSuperadmin = { overlayScreenName = OverlayScreen.SUPERADMIN.name },
                                onOpenLeaderboard = {
                                    overlayScreenName = OverlayScreen.NONE.name
                                    communityTabIndex = 1
                                    currentTabIdx = DojoDestination.COMMUNITY.ordinal
                                },
                                onSignOut = onSignOut?.let { signOutAction ->
                                    {
                                        overlayScreenName = OverlayScreen.NONE.name
                                        ttsManager.stop()
                                        signOutAction()
                                    }
                                },
                                onBack = { overlayScreenName = OverlayScreen.NONE.name }
                            )

                            OverlayScreen.SUPERADMIN -> SuperadminScreen(
                                currentUserId = currentUserId,
                                isSuperAdmin = isSuperAdmin,
                                isBootstrappedOwner = isBootstrappedOwner,
                                isOfflineMode = isOfflineMode,
                                leaderboard = leaderboard,
                                messages = communityMessages,
                                announcements = announcements,
                                onCreateAnnouncement = onCreateAnnouncement,
                                onToggleAnnouncementActive = onToggleAnnouncementActive,
                                onDeleteAnnouncement = onDeleteAnnouncement,
                                onDeleteMessage = onDeleteCommunityMessage,
                                onModerateUser = onModerateUser,
                                onSetUserAdminRole = onSetUserAdminRole,
                                onBack = { overlayScreenName = OverlayScreen.NONE.name }
                            )

                            OverlayScreen.NONE -> when (activeDestination) {
                                DojoDestination.HOME -> HomeScreen(
                                    profile = profile,
                                    examAttempts = examAttempts,
                                    studyCards = studyCards,
                                    onSelectTrack = onSelectTrack,
                                    onSpeakJapanese = { jp, slow -> ttsManager.speak(jp, slow) },
                                    onBookmarkVocab = onBookmarkItem,
                                    onOpenLearnTab = { tabIdx ->
                                        learnTabIndex = tabIdx
                                        currentTabIdx = DojoDestination.LEARN.ordinal
                                    },
                                    onOpenExamTab = { currentTabIdx = DojoDestination.EXAM.ordinal },
                                    onOpenGamesTab = { currentTabIdx = DojoDestination.GAMES.ordinal },
                                    onOpenCommunityTab = { tabIdx ->
                                        communityTabIndex = tabIdx
                                        currentTabIdx = DojoDestination.COMMUNITY.ordinal
                                    },
                                    onOpenProfile = { overlayScreenName = OverlayScreen.PROFILE.name }
                                )

                                DojoDestination.LEARN -> LearnScreen(
                                    selectedTabIndex = learnTabIndex,
                                    onSelectTab = { learnTabIndex = it },
                                    completedLessonIds = profile?.completedLessonIds.orEmpty(),
                                    savedCards = studyCards,
                                    onToggleLessonCompleted = onToggleLessonCompleted,
                                    onSpeakJapanese = { jp, slow -> ttsManager.speak(jp, slow) },
                                    onSpeakWithRate = { jp, rate -> ttsManager.speakWithRate(jp, rate) },
                                    onSpeakDialogue = { lines, rate -> ttsManager.speakDialogueLines(lines, rate) },
                                    onBookmarkItem = onBookmarkItem,
                                    onPlayCorrect = { combo -> soundManager.playCorrect(combo) },
                                    onPlayWrong = { soundManager.playWrong() },
                                    onPlayStrokeChime = { soundManager.playStrokeChime() }
                                )

                                DojoDestination.EXAM -> ExamScreen(
                                    examAttempts = examAttempts,
                                    onSpeakJapanese = { jp, slow -> ttsManager.speak(jp, slow) },
                                    onStopAudio = { ttsManager.stop() },
                                    onSaveExamAttempt = onSaveExamAttempt,
                                    onPlayCorrect = { combo -> soundManager.playCorrect(combo) },
                                    onPlayWrong = { soundManager.playWrong() },
                                    onPlayVictory = { soundManager.playVictory() }
                                )

                                DojoDestination.GAMES -> GamesScreen(
                                    studyCards = studyCards,
                                    gameScores = gameScores,
                                    onSpeakJapanese = { jp, slow -> ttsManager.speak(jp, slow) },
                                    onSaveGameScore = onSaveGameScore,
                                    onAddCustomCard = onBookmarkItem,
                                    onReviewCard = onReviewCard,
                                    onDeleteCard = onDeleteCard,
                                    onPlayCorrect = { combo -> soundManager.playCorrect(combo) },
                                    onPlayWrong = { soundManager.playWrong() },
                                    onPlayVictory = { soundManager.playVictory() },
                                    onPlayStrokeChime = { soundManager.playStrokeChime() }
                                )

                                DojoDestination.COMMUNITY -> CommunityScreen(
                                    selectedTabIndex = communityTabIndex,
                                    onSelectTab = { communityTabIndex = it },
                                    currentUserId = currentUserId,
                                    userDisplayName = profile?.displayName ?: userDisplayName,
                                    userEmail = userEmail,
                                    isSuperAdmin = isSuperAdmin,
                                    isMuted = profile?.muted == true,
                                    isOfflineMode = isOfflineMode,
                                    messages = communityMessages,
                                    announcements = announcements,
                                    leaderboard = leaderboard,
                                    onSendMessage = onSendCommunityMessage,
                                    onDeleteMessage = onDeleteCommunityMessage,
                                    onSpeakJapanese = { jp, slow -> ttsManager.speak(jp, slow) },
                                    onOpenSuperadmin = { overlayScreenName = OverlayScreen.SUPERADMIN.name },
                                    onRequireLogin = {
                                        ttsManager.stop()
                                        onSignOut?.invoke()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
