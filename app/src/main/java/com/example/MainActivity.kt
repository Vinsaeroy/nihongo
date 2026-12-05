package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.DojoRepository
import com.example.data.firebase.signOutUser
import com.example.data.model.ExamAttempt
import com.example.data.model.GameScore
import com.example.data.model.StudyCard
import com.example.data.model.UserProfile
import com.example.ui.auth.AuthScreen
import com.example.ui.components.SketchDivider
import com.example.ui.components.sketchDotGridBackground
import com.example.ui.screens.ExamScreen
import com.example.ui.screens.GamesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.theme.NihongoDojoTheme
import com.example.ui.theme.ToriiVermilion
import com.example.util.JapaneseTtsManager
import com.example.viewmodel.DojoViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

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
    GAMES("Game", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports)
}

@Composable
fun AppContent() {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedDojoShell(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val ttsManager = remember(context) { JapaneseTtsManager(context) }
    DisposableEffect(ttsManager) {
        onDispose { ttsManager.shutdown() }
    }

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

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val examAttemptsState by viewModel.examAttemptsState.collectAsStateWithLifecycle()
    val studyCardsState by viewModel.studyCardsState.collectAsStateWithLifecycle()
    val gameScoresState by viewModel.gameScoresState.collectAsStateWithLifecycle()

    val profile: UserProfile? = (profileState as? UiState.Success)?.data
    val examAttempts: List<ExamAttempt> = (examAttemptsState as? UiState.Success)?.data.orEmpty()
    val studyCards: List<StudyCard> = (studyCardsState as? UiState.Success)?.data.orEmpty()
    val gameScores: List<GameScore> = (gameScoresState as? UiState.Success)?.data.orEmpty()

    var currentTabIdx by rememberSaveable { mutableIntStateOf(0) }
    var learnTabIndex by rememberSaveable { mutableIntStateOf(0) }
    var showAccountDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = currentTabIdx != 0) {
        currentTabIdx = 0
    }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Surface Firestore stream errors gracefully without crashing
    val errorBanner = (profileState as? UiState.Error)?.message
        ?: (examAttemptsState as? UiState.Error)?.message
        ?: (studyCardsState as? UiState.Error)?.message

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = { Text("Akun Nihongo Dojo") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = profile?.displayName ?: userDisplayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (userEmail.isNotBlank()) {
                        Text(
                            text = userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Total XP: ${profile?.totalXp ?: 0}  •  Materi Selesai: ${profile?.completedLessonIds?.size ?: 0}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Simulasi Ujian: ${examAttempts.size}x  •  Flashcard: ${studyCards.size} kartu",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAccountDialog = false
                        ttsManager.stop()
                        signOutUser(credentialManager, scope)
                    },
                    modifier = Modifier.testTag("confirm_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = ToriiVermilion, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Keluar", color = ToriiVermilion)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) { Text("Tutup") }
            }
        )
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
                                    text = "Nihongo Dojo",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "スケッチ • 日本語",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { showAccountDialog = true },
                                modifier = Modifier.testTag("account_profile_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccountCircle,
                                    contentDescription = "Profil akun dan keluar",
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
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
                if (!useNavRail) {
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
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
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
                if (useNavRail) {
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

                        when (activeDestination) {
                            DojoDestination.HOME -> HomeScreen(
                                profile = profile,
                                examAttempts = examAttempts,
                                studyCards = studyCards,
                                onSelectTrack = viewModel::setTargetTrack,
                                onSpeakJapanese = { jp, slow -> ttsManager.speak(jp, slow) },
                                onBookmarkVocab = viewModel::bookmarkToFlashcard,
                                onOpenLearnTab = { tabIdx ->
                                    learnTabIndex = tabIdx
                                    currentTabIdx = DojoDestination.LEARN.ordinal
                                },
                                onOpenExamTab = { currentTabIdx = DojoDestination.EXAM.ordinal },
                                onOpenGamesTab = { currentTabIdx = DojoDestination.GAMES.ordinal }
                            )

                            DojoDestination.LEARN -> LearnScreen(
                                selectedTabIndex = learnTabIndex,
                                onSelectTab = { learnTabIndex = it },
                                completedLessonIds = profile?.completedLessonIds.orEmpty(),
                                savedCards = studyCards,
                                onToggleLessonCompleted = viewModel::toggleLessonCompleted,
                                onSpeakJapanese = { jp, slow -> ttsManager.speak(jp, slow) },
                                onBookmarkItem = viewModel::bookmarkToFlashcard
                            )

                            DojoDestination.EXAM -> ExamScreen(
                                examAttempts = examAttempts,
                                onSpeakJapanese = { jp, slow -> ttsManager.speak(jp, slow) },
                                onStopAudio = { ttsManager.stop() },
                                onSaveExamAttempt = viewModel::saveExamAttempt
                            )

                            DojoDestination.GAMES -> GamesScreen(
                                studyCards = studyCards,
                                gameScores = gameScores,
                                onSpeakJapanese = { jp, slow -> ttsManager.speak(jp, slow) },
                                onSaveGameScore = viewModel::saveGameScore,
                                onAddCustomCard = viewModel::bookmarkToFlashcard,
                                onReviewCard = viewModel::markFlashcardReview,
                                onDeleteCard = viewModel::deleteFlashcard
                            )
                        }
                    }
                }
            }
        }
    }
}
