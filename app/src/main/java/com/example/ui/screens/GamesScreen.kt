package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.KotobaBank
import com.example.data.curriculum.QuizGameBank
import com.example.data.model.DojoRankSystem
import com.example.data.model.GameScore
import com.example.data.model.QuizGameMode
import com.example.data.model.QuizPrompt
import com.example.data.model.StudyCard
import com.example.ui.components.AnimatedResultStamp
import com.example.ui.components.AnswerFeedbackBanner
import com.example.ui.components.AudioSpeakButtons
import com.example.ui.components.CelebrationBurstCanvas
import com.example.ui.components.EmptyDojoCard
import com.example.ui.components.LevelBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.components.rememberShakeOffsetPx
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ToriiVermilion
import com.example.util.JapaneseImeConverter
import com.example.util.JapaneseInputMode
import com.example.util.JapaneseReadingHelper
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun GamesScreen(
    studyCards: List<StudyCard>,
    gameScores: List<GameScore>,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onSaveGameScore: (gameMode: String, score: Int, accuracyPercent: Int, maxCombo: Int, xpEarned: Int) -> Unit,
    onAddCustomCard: (japanese: String, reading: String, meaning: String, category: String, level: String, note: String) -> Unit,
    onReviewCard: (StudyCard, Boolean) -> Unit,
    onDeleteCard: (String) -> Unit,
    onPlayCorrect: (Int) -> Unit = {},
    onPlayWrong: () -> Unit = {},
    onPlayVictory: () -> Unit = {},
    onPlayStrokeChime: () -> Unit = {}
) {
    var activeSubTab by remember { mutableIntStateOf(0) }
    var activeGameMode by remember { mutableStateOf<QuizGameMode?>(null) }

    if (activeGameMode != null) {
        QuizGameArena(
            mode = activeGameMode!!,
            onSpeakJapanese = onSpeakJapanese,
            onPlayCorrect = onPlayCorrect,
            onPlayWrong = onPlayWrong,
            onPlayVictory = onPlayVictory,
            onFinishAndSave = { score, accuracy, maxCombo, xp ->
                onSaveGameScore(activeGameMode!!.code, score, accuracy, maxCombo, xp)
            },
            onExit = { activeGameMode = null }
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = activeSubTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            divider = { SketchDivider() }
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Arena Kuis", maxLines = 1, fontWeight = if (activeSubTab == 0) FontWeight.Bold else FontWeight.Medium) },
                modifier = Modifier.testTag("games_subtab_quiz")
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("Flashcard Kanji", maxLines = 1, fontWeight = if (activeSubTab == 1) FontWeight.Bold else FontWeight.Medium) },
                modifier = Modifier.testTag("games_subtab_kanji_flashcards")
            )
            Tab(
                selected = activeSubTab == 2,
                onClick = { activeSubTab = 2 },
                text = { Text("Kartu Saya (${studyCards.size})", maxLines = 1, fontWeight = if (activeSubTab == 2) FontWeight.Bold else FontWeight.Medium) },
                modifier = Modifier.testTag("games_subtab_flashcards")
            )
        }

        when (activeSubTab) {
            0 -> QuizHubContent(
                gameScores = gameScores,
                onStartGame = { activeGameMode = it }
            )
            1 -> KanjiFlashcardSection(
                savedCards = studyCards,
                onSpeakJapanese = onSpeakJapanese,
                onBookmarkKanji = onAddCustomCard,
                onPlayStrokeChime = onPlayStrokeChime
            )
            else -> FlashcardDeckContent(
                cards = studyCards,
                onSpeakJapanese = onSpeakJapanese,
                onAddCustomCard = onAddCustomCard,
                onReviewCard = onReviewCard,
                onDeleteCard = onDeleteCard,
                onPlayStrokeChime = onPlayStrokeChime
            )
        }
    }
}

@Composable
private fun QuizHubContent(
    gameScores: List<GameScore>,
    onStartGame: (QuizGameMode) -> Unit
) {
    val bestByMode = remember(gameScores) {
        gameScores.groupBy { it.gameMode }.mapValues { entry -> entry.value.maxOfOrNull { it.score } ?: 0L }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("quiz_hub_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SketchCard(
                cornerRadius = 16.dp,
                shadowOffset = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sketch_desk_full_1796450686881),
                        contentDescription = "Sketsa pensil meja belajar bahasa Jepang",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(116.dp)
                    )
                    SketchDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LevelBadge(text = "LATIHAN INTERAKTIF")
                        Text(
                            text = "Asah Refleks Nihongo",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "5 mode kuis dinamis anti-ulang dengan kombo XP, 3 nyawa, dan pelafalan audio Jepang.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        items(
            items = QuizGameMode.entries,
            key = { it.code },
            contentType = { "quiz_mode_card" }
        ) { mode ->
            val bestScore = bestByMode[mode.code] ?: 0L
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LevelBadge(text = mode.badge)
                            if (bestScore > 0L) {
                                Text(
                                    text = "Rekor $bestScore",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = MatchaGreen
                                )
                            }
                        }
                        Text(text = mode.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = mode.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { onStartGame(mode) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .height(42.dp)
                            .testTag("play_game_${mode.code.lowercase()}")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Main")
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizGameArena(
    mode: QuizGameMode,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onPlayCorrect: (Int) -> Unit = {},
    onPlayWrong: () -> Unit = {},
    onPlayVictory: () -> Unit = {},
    onFinishAndSave: (score: Int, accuracyPercent: Int, maxCombo: Int, xpEarned: Int) -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    var sessionSeed by remember(mode) { mutableIntStateOf(0) }
    val questions = remember(mode, sessionSeed) { QuizGameBank.buildSession(mode, count = 8) }
    var currentIdx by remember(mode, sessionSeed) { mutableIntStateOf(0) }
    var score by remember(mode, sessionSeed) { mutableIntStateOf(0) }
    var combo by remember(mode, sessionSeed) { mutableIntStateOf(0) }
    var maxCombo by remember(mode, sessionSeed) { mutableIntStateOf(0) }
    var correctCount by remember(mode, sessionSeed) { mutableIntStateOf(0) }
    var hearts by remember(mode, sessionSeed) { mutableIntStateOf(3) }
    var selectedOption by remember(currentIdx, sessionSeed) { mutableStateOf<Int?>(null) }
    var finished by remember(mode, sessionSeed) { mutableStateOf(false) }
    var hasSavedResult by remember(mode, sessionSeed) { mutableStateOf(false) }
    var wrongShakeTrigger by remember(mode, sessionSeed) { mutableIntStateOf(0) }
    var feedbackTrigger by remember(mode, sessionSeed) { mutableIntStateOf(0) }
    var lastPointsEarned by remember(currentIdx, sessionSeed) { mutableIntStateOf(0) }

    val shakeOffsetPx = rememberShakeOffsetPx(wrongShakeTrigger)
    val currentQuestion: QuizPrompt? = questions.getOrNull(currentIdx)

    LaunchedEffect(currentIdx, finished, sessionSeed) {
        if (!finished && mode == QuizGameMode.CHOUKAI_EAR && currentQuestion?.speakTextJp != null) {
            delay(250L)
            onSpeakJapanese(currentQuestion.speakTextJp, false)
        }
    }

    if (finished || currentQuestion == null) {
        val accuracy = ((correctCount.toDouble() / questions.size.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)
        val xpEarned = DojoRankSystem.calculateGameXp(score, correctCount)

        LaunchedEffect(finished, sessionSeed) {
            if (hearts > 0) onPlayVictory() else onPlayWrong()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            CelebrationBurstCanvas(
                isSuccess = hearts > 0,
                triggerKey = sessionSeed + 1,
                modifier = Modifier.fillMaxSize()
            )
            SketchCard(
                cornerRadius = 16.dp,
                shadowOffset = 4.dp,
                borderColor = if (hearts > 0) MatchaGreen else ToriiVermilion,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    AnimatedResultStamp(
                        passed = hearts > 0,
                        label = if (hearts > 0) "MISI SELESAI" else "NYAWA HABIS"
                    )
                    Text(
                        text = "$score pt",
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = mode.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Akurasi $accuracy%  •  Kombo x$maxCombo  •  +$xpEarned XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onExit,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("game_finish_exit_button")
                        ) {
                            Text("Kembali")
                        }
                        Button(
                            onClick = { sessionSeed += 1 },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("game_play_again_button")
                        ) {
                            Text("Main Lagi")
                        }
                    }
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onExit) {
                    Icon(Icons.Filled.Close, contentDescription = "Keluar game")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Nyawa",
                            tint = if (idx < hearts) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (combo >= 2) {
                        LevelBadge(
                            text = "x$combo",
                            containerColor = KintsugiGold.copy(alpha = 0.18f),
                            contentColor = KintsugiGold
                        )
                    }
                    Text(
                        text = "$score pt",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { (currentIdx + 1f) / questions.size.coerceAtLeast(1) },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
            )
        }

        item {
            SketchCard(
                cornerRadius = 15.dp,
                shadowOffset = 3.5.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .offset { IntOffset(if (selectedOption != null && selectedOption != currentQuestion.correctIndex) shakeOffsetPx.roundToInt() else 0, 0) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LevelBadge(
                            text = currentQuestion.questionTypeBadge.ifBlank { mode.badge }
                        )
                        Text(
                            text = "${currentIdx + 1}/${questions.size}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = currentQuestion.subPromptId,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = currentQuestion.headlineJp,
                        fontSize = when {
                            currentQuestion.headlineJp.length <= 3 -> 52.sp
                            currentQuestion.headlineJp.length <= 8 -> 32.sp
                            else -> 22.sp
                        },
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    if (!currentQuestion.speakTextJp.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onSpeakJapanese(currentQuestion.speakTextJp, false) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Putar Suara")
                        }
                    }
                }
            }
        }

        itemsIndexed(currentQuestion.options) { optIdx, optText ->
            val isAnswered = selectedOption != null
            val isCorrectOpt = optIdx == currentQuestion.correctIndex
            val isPicked = optIdx == selectedOption
            val optScale by animateFloatAsState(
                targetValue = when {
                    isAnswered && isCorrectOpt -> 1.02f
                    else -> 1f
                },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                ),
                label = "quiz_opt_scale_$optIdx"
            )
            val bgColor = when {
                !isAnswered -> MaterialTheme.colorScheme.surface
                isCorrectOpt -> MatchaGreen.copy(alpha = 0.18f)
                isPicked && !isCorrectOpt -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surface
            }
            val borderColor = when {
                !isAnswered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                isCorrectOpt -> MatchaGreen
                isPicked && !isCorrectOpt -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
            }
            SketchCard(
                cornerRadius = 12.dp,
                shadowOffset = 2.5.dp,
                containerColor = bgColor,
                borderColor = borderColor,
                onClick = if (!isAnswered) {
                    {
                        selectedOption = optIdx
                        feedbackTrigger += 1
                        if (optIdx == currentQuestion.correctIndex) {
                            combo += 1
                            if (combo > maxCombo) maxCombo = combo
                            correctCount += 1
                            val gained = 100 + (combo * 20)
                            lastPointsEarned = gained
                            score += gained
                            onPlayCorrect(combo)
                        } else {
                            combo = 0
                            lastPointsEarned = 0
                            hearts = (hearts - 1).coerceAtLeast(0)
                            wrongShakeTrigger += 1
                            onPlayWrong()
                        }
                    }
                } else null,
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(optScale)
                    .offset { IntOffset(if (isPicked && !isCorrectOpt) shakeOffsetPx.roundToInt() else 0, 0) }
                    .testTag("game_option_$optIdx")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = optText,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (isAnswered && (isCorrectOpt || isPicked)) {
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = CircleShape,
                            color = if (isCorrectOpt) MatchaGreen else ToriiVermilion,
                            modifier = Modifier.size(26.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isCorrectOpt) Icons.Filled.Check else Icons.Filled.Close,
                                    contentDescription = if (isCorrectOpt) "Benar" else "Salah",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (selectedOption != null) {
            item {
                val wasCorrect = selectedOption == currentQuestion.correctIndex
                AnswerFeedbackBanner(
                    visible = true,
                    isCorrect = wasCorrect,
                    combo = combo,
                    pointsEarned = lastPointsEarned,
                    explanation = currentQuestion.hintId,
                    triggerKey = feedbackTrigger
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val isDone = hearts <= 0 || currentIdx >= questions.lastIndex
                        if (isDone) {
                            if (!hasSavedResult) {
                                hasSavedResult = true
                                val accuracy = ((correctCount.toDouble() / questions.size.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)
                                val xpEarned = DojoRankSystem.calculateGameXp(score, correctCount)
                                onFinishAndSave(score, accuracy, maxCombo, xpEarned)
                            }
                            finished = true
                        } else {
                            currentIdx += 1
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("game_next_button")
                ) {
                    Text(if (hearts <= 0 || currentIdx >= questions.lastIndex) "Lihat Hasil" else "Lanjut")
                }
            }
        }
    }
}

@Composable
private fun FlashcardDeckContent(
    cards: List<StudyCard>,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onAddCustomCard: (String, String, String, String, String, String) -> Unit,
    onReviewCard: (StudyCard, Boolean) -> Unit,
    onDeleteCard: (String) -> Unit,
    onPlayStrokeChime: () -> Unit = {}
) {
    var filterMode by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var activeDeckIdx by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    val filteredCards = remember(cards, filterMode) {
        when (filterMode) {
            1 -> cards.filter { !it.mastered }
            2 -> cards.filter { it.mastered }
            else -> cards
        }
    }
    val safeDeckIdx = if (filteredCards.isEmpty()) 0 else activeDeckIdx.coerceIn(0, filteredCards.lastIndex)

    if (showAddDialog) {
        AddFlashcardDialog(
            onDismiss = { showAddDialog = false },
            onSave = { jp, reading, meaning, level, note ->
                onAddCustomCard(jp, reading, meaning, "CUSTOM", level, note)
                showAddDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("flashcard_deck_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    itemsIndexed(listOf("Semua", "Ulangi", "Hafal")) { idx, label ->
                        FilterChip(
                            selected = filterMode == idx,
                            onClick = {
                                filterMode = idx
                                activeDeckIdx = 0
                                isFlipped = false
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = filterMode == idx,
                                borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("add_custom_flashcard_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kartu")
                }
            }
        }

        if (filteredCards.isEmpty()) {
            item {
                EmptyDojoCard(
                    icon = Icons.Outlined.Style,
                    title = "Belum Ada Flashcard",
                    body = "Simpan kosakata dari tab Materi atau buat kartu pribadi Anda sendiri.",
                    action = {
                        Button(
                            onClick = { showAddDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Buat Kartu Pertama")
                        }
                    }
                )
            }
        } else {
            val activeCard = filteredCards[safeDeckIdx]
            item {
                SketchCard(
                    cornerRadius = 16.dp,
                    shadowOffset = 4.dp,
                    onClick = { isFlipped = !isFlipped },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_flip_surface")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LevelBadge(text = "${activeCard.level} • ${safeDeckIdx + 1}/${filteredCards.size}")
                            AudioSpeakButtons(japaneseText = activeCard.japanese, onSpeak = onSpeakJapanese)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        AnimatedContent(targetState = isFlipped, label = "card_flip") { flipped ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = activeCard.japanese,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                if (flipped) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    if (activeCard.reading.isNotBlank()) {
                                        Text(
                                            text = activeCard.reading,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = activeCard.meaning,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MatchaGreen,
                                        textAlign = TextAlign.Center
                                    )
                                    if (activeCard.note.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = activeCard.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.TouchApp,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Ketuk kartu untuk balik",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onReviewCard(activeCard, false)
                                    isFlipped = false
                                    activeDeckIdx = (safeDeckIdx + 1) % filteredCards.size
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ulangi")
                            }
                            Button(
                                onClick = {
                                    onPlayStrokeChime()
                                    onReviewCard(activeCard, true)
                                    isFlipped = false
                                    activeDeckIdx = (safeDeckIdx + 1) % filteredCards.size
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MatchaGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hafal")
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Daftar Kartu (${filteredCards.size})")
            }

            items(
                items = filteredCards,
                key = { it.id.ifEmpty { it.japanese } },
                contentType = { "study_card_row" }
            ) { card ->
                SketchCard(
                    cornerRadius = 12.dp,
                    shadowOffset = 2.5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = card.japanese, style = MaterialTheme.typography.titleSmall)
                                LevelBadge(
                                    text = if (card.mastered) "HAFAL" else card.level,
                                    containerColor = if (card.mastered) MatchaGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (card.mastered) MatchaGreen else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Text(
                                text = card.meaning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AudioSpeakButtons(japaneseText = card.japanese, onSpeak = onSpeakJapanese)
                        IconButton(onClick = { onDeleteCard(card.id) }) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Hapus flashcard",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddFlashcardDialog(
    onDismiss: () -> Unit,
    onSave: (japanese: String, reading: String, meaning: String, level: String, note: String) -> Unit
) {
    var inputMode by remember { mutableStateOf(JapaneseInputMode.HIRAGANA) }
    var japaneseField by remember { mutableStateOf(TextFieldValue("")) }
    var reading by remember { mutableStateOf("") }
    var readingManuallyEdited by remember { mutableStateOf(false) }
    var meaning by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf("JFT_A2") }

    val japaneseText = japaneseField.text
    val finalizedPreview = remember(japaneseText, inputMode) {
        JapaneseImeConverter.finalizeInput(japaneseText, inputMode)
    }

    // Saran Kanji/Kosakata otomatis dari kamus lokal saat pengguna mengetik Kana/Romaji
    val kanjiSuggestions = remember(finalizedPreview) {
        val q = finalizedPreview.trim()
        if (q.length < 2) emptyList()
        else {
            val qHira = JapaneseImeConverter.katakanaToHiragana(q)
            val qLower = q.lowercase()
            KotobaBank.allVocab
                .asSequence()
                .filter { v ->
                    v.japanese != q && (
                        v.reading.startsWith(qHira) ||
                            v.japanese.startsWith(q) ||
                            v.romaji.lowercase().startsWith(qLower)
                        )
                }
                .take(5)
                .toList()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Flashcard Baru") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Pemilih mode ketik otomatis huruf Jepang (default: Hiragana)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    JapaneseInputMode.entries.forEach { mode ->
                        val isSelected = inputMode == mode
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (inputMode != mode) {
                                    // Finalisasi huruf 'n' tertunda sebelum pindah mode
                                    val flushed = JapaneseImeConverter.finalizeInput(japaneseField.text, inputMode)
                                    japaneseField = TextFieldValue(
                                        text = flushed,
                                        selection = TextRange(flushed.length)
                                    )
                                    inputMode = mode
                                }
                            },
                            label = {
                                Text(
                                    text = "${mode.badge} ${mode.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("flashcard_mode_${mode.name.lowercase()}")
                        )
                    }
                }

                OutlinedTextField(
                    value = japaneseField,
                    onValueChange = { incoming ->
                        val converted = JapaneseImeConverter.convertTextFieldValue(
                            value = incoming,
                            mode = inputMode,
                            maxLength = 120
                        )
                        japaneseField = converted
                        if (!readingManuallyEdited && inputMode != JapaneseInputMode.DIRECT) {
                            val clean = JapaneseImeConverter.finalizeInput(converted.text, inputMode)
                            reading = if (clean.isBlank()) {
                                ""
                            } else {
                                JapaneseReadingHelper.readingForJapanese(clean)
                                    ?: JapaneseReadingHelper.kanaToRomaji(clean)
                            }
                        }
                    },
                    label = {
                        Text(
                            when (inputMode) {
                                JapaneseInputMode.HIRAGANA -> "Kata / Kalimat Jepang * (ketik romaji → あ)"
                                JapaneseInputMode.KATAKANA -> "Kata / Kalimat Jepang * (ketik romaji → ア)"
                                JapaneseInputMode.DIRECT -> "Kata / Kalimat Jepang *"
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            when (inputMode) {
                                JapaneseInputMode.HIRAGANA -> "Contoh ketik: arigatou → ありがとう"
                                JapaneseInputMode.KATAKANA -> "Contoh ketik: ko-hi- → コーヒー"
                                JapaneseInputMode.DIRECT -> "Ketik atau tempel Kanji / Kana"
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    supportingText = {
                        if (inputMode != JapaneseInputMode.DIRECT) {
                            Text(
                                text = "Otomatis jadi ${inputMode.label}. Ketik 'nn' untuk ${if (inputMode == JapaneseInputMode.KATAKANA) "ン" else "ん"}, '-' untuk ー.",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        autoCorrectEnabled = inputMode == JapaneseInputMode.DIRECT,
                        capitalization = KeyboardCapitalization.None
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_input_japanese")
                )

                // Saran Kanji/Kosakata cepat (ketuk untuk langsung isi Kanji + cara baca + arti)
                if (kanjiSuggestions.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(kanjiSuggestions, key = { it.id }) { suggestion ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    japaneseField = TextFieldValue(
                                        text = suggestion.japanese,
                                        selection = TextRange(suggestion.japanese.length)
                                    )
                                    reading = "${suggestion.reading} (${suggestion.romaji})"
                                    readingManuallyEdited = true
                                    if (meaning.isBlank()) {
                                        meaning = suggestion.meaningId
                                    }
                                },
                                label = {
                                    Text(
                                        text = "${suggestion.japanese} (${suggestion.reading})",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                modifier = Modifier.testTag("flashcard_suggest_${suggestion.id}")
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = reading,
                    onValueChange = {
                        reading = it.take(120)
                        readingManuallyEdited = it.isNotBlank()
                    },
                    label = { Text("Cara Baca (Hiragana / Romaji)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_input_reading")
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it.take(200) },
                    label = { Text("Arti Bahasa Indonesia *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_input_meaning")
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(400) },
                    label = { Text("Catatan / Contoh Kalimat") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("flashcard_input_note")
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("JFT_A2", "SSW", "N5", "N4", "N3", "N2", "N1")) { lvl ->
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = { selectedLevel = lvl },
                            label = { Text(lvl) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalJp = JapaneseImeConverter.finalizeInput(japaneseField.text, inputMode)
                    val finalReading = reading.trim().ifBlank {
                        JapaneseReadingHelper.readingForJapanese(finalJp)
                            ?: JapaneseReadingHelper.kanaToRomaji(finalJp)
                    }
                    onSave(finalJp, finalReading, meaning.trim(), selectedLevel, note.trim())
                },
                enabled = finalizedPreview.isNotBlank() && meaning.isNotBlank(),
                modifier = Modifier.testTag("flashcard_save_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
