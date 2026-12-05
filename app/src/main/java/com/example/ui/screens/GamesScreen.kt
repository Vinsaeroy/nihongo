package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.curriculum.QuizGameBank
import com.example.data.model.GameScore
import com.example.data.model.QuizGameMode
import com.example.data.model.QuizPrompt
import com.example.data.model.StudyCard
import com.example.ui.components.AudioSpeakButtons
import com.example.ui.components.EmptyDojoCard
import com.example.ui.components.LevelBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SumiIndigo
import com.example.ui.theme.ToriiVermilion
import kotlinx.coroutines.delay

@Composable
fun GamesScreen(
    studyCards: List<StudyCard>,
    gameScores: List<GameScore>,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onSaveGameScore: (gameMode: String, score: Int, accuracyPercent: Int, maxCombo: Int, xpEarned: Int) -> Unit,
    onAddCustomCard: (japanese: String, reading: String, meaning: String, category: String, level: String, note: String) -> Unit,
    onReviewCard: (StudyCard, Boolean) -> Unit,
    onDeleteCard: (String) -> Unit
) {
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Quiz Games, 1 = Flashcards SRS
    var activeGameMode by remember { mutableStateOf<QuizGameMode?>(null) }

    if (activeGameMode != null) {
        QuizGameArena(
            mode = activeGameMode!!,
            onSpeakJapanese = onSpeakJapanese,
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
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            Tab(
                selected = activeSubTab == 0,
                onClick = { activeSubTab = 0 },
                text = { Text("Arena Game Kuis") },
                modifier = Modifier.testTag("games_subtab_quiz")
            )
            Tab(
                selected = activeSubTab == 1,
                onClick = { activeSubTab = 1 },
                text = { Text("Flashcard (${studyCards.size})") },
                modifier = Modifier.testTag("games_subtab_flashcards")
            )
        }

        if (activeSubTab == 0) {
            QuizHubContent(
                gameScores = gameScores,
                onStartGame = { activeGameMode = it }
            )
        } else {
            FlashcardDeckContent(
                cards = studyCards,
                onSpeakJapanese = onSpeakJapanese,
                onAddCustomCard = onAddCustomCard,
                onReviewCard = onReviewCard,
                onDeleteCard = onDeleteCard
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
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Daruma Playful Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(158.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_quiz_dojo_1796437397617),
                    contentDescription = "Banner Daruma Arena Kuis Bahasa Jepang",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    SumiIndigo.copy(alpha = 0.90f),
                                    SumiIndigo.copy(alpha = 0.45f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    LevelBadge(
                        text = "QUIZ DOJO • COMBO XP",
                        containerColor = KintsugiGold,
                        contentColor = SumiIndigo
                    )
                    Column {
                        Text(
                            text = "Asah Refleks Nihongo",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "5 mode mini-game dengan sistem kombo, 3 nyawa, dan suara Jepang TTS.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        items(QuizGameMode.entries) { mode ->
            val bestScore = bestByMode[mode.code] ?: 0L
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LevelBadge(
                                text = mode.badge,
                                containerColor = ToriiVermilion.copy(alpha = 0.14f),
                                contentColor = ToriiVermilion
                            )
                            if (bestScore > 0L) {
                                Text(
                                    text = "Rekor: $bestScore",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = MatchaGreen
                                )
                            }
                        }
                        Text(text = mode.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = mode.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = { onStartGame(mode) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SumiIndigo, contentColor = Color.White),
                        modifier = Modifier.testTag("play_game_${mode.code.lowercase()}")
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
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
    onFinishAndSave: (score: Int, accuracyPercent: Int, maxCombo: Int, xpEarned: Int) -> Unit,
    onExit: () -> Unit
) {
    BackHandler { onExit() }

    val questions = remember(mode) { QuizGameBank.buildSession(mode, count = 8) }
    var currentIdx by remember(mode) { mutableIntStateOf(0) }
    var score by remember(mode) { mutableIntStateOf(0) }
    var combo by remember(mode) { mutableIntStateOf(0) }
    var maxCombo by remember(mode) { mutableIntStateOf(0) }
    var correctCount by remember(mode) { mutableIntStateOf(0) }
    var hearts by remember(mode) { mutableIntStateOf(3) }
    var selectedOption by remember(currentIdx) { mutableStateOf<Int?>(null) }
    var finished by remember(mode) { mutableStateOf(false) }

    val currentQuestion: QuizPrompt? = questions.getOrNull(currentIdx)

    // Auto-speak audio on Choukai Ear game mode when advancing
    LaunchedEffect(currentIdx, finished) {
        if (!finished && mode == QuizGameMode.CHOUKAI_EAR && currentQuestion?.speakTextJp != null) {
            delay(250L)
            onSpeakJapanese(currentQuestion.speakTextJp, false)
        }
    }

    if (finished || currentQuestion == null) {
        val accuracy = ((correctCount.toDouble() / questions.size.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)
        val xpEarned = (score / 10).coerceAtLeast(25)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = SumiIndigo),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LevelBadge(
                        text = if (hearts > 0) "MISI SELESAI!" else "NYAWA HABIS",
                        containerColor = if (hearts > 0) MatchaGreen else ToriiVermilion,
                        contentColor = Color.White
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "$score",
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily),
                        color = KintsugiGold
                    )
                    Text(
                        text = "POIN • ${mode.title}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Akurasi $accuracy%  •  Kombo Maks x$maxCombo  •  +$xpEarned XP",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = onExit,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = SumiIndigo),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("game_finish_exit_button")
                    ) {
                        Text("Kembali ke Arena Game", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // HUD Bar: Exit, Hearts, Score, Combo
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
                        tint = if (idx < hearts) ToriiVermilion else MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.size(22.dp)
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
                        containerColor = KintsugiGold,
                        contentColor = SumiIndigo
                    )
                }
                Text(
                    text = "$score pt",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        LinearProgressIndicator(
            progress = { (currentIdx + 1f) / questions.size.coerceAtLeast(1) },
            color = ToriiVermilion,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(99.dp))
        )

        // Prompt Card
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = currentQuestion.subPromptId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = currentQuestion.headlineJp,
                    fontSize = if (mode == QuizGameMode.KANA_SPRINT) 54.sp else 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center
                )
                if (!currentQuestion.speakTextJp.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = { onSpeakJapanese(currentQuestion.speakTextJp, false) },
                        colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Putar Suara Jepang")
                    }
                }
            }
        }

        // Answer Options
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            currentQuestion.options.forEachIndexed { optIdx, optText ->
                val isAnswered = selectedOption != null
                val isCorrectOpt = optIdx == currentQuestion.correctIndex
                val isPicked = optIdx == selectedOption
                val bgColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrectOpt -> MatchaGreen.copy(alpha = 0.18f)
                    isPicked && !isCorrectOpt -> ToriiVermilion.copy(alpha = 0.18f)
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                    isCorrectOpt -> MatchaGreen
                    isPicked && !isCorrectOpt -> ToriiVermilion
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = bgColor),
                    border = BorderStroke(if (isAnswered && (isCorrectOpt || isPicked)) 2.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isAnswered) {
                            selectedOption = optIdx
                            if (optIdx == currentQuestion.correctIndex) {
                                combo += 1
                                if (combo > maxCombo) maxCombo = combo
                                correctCount += 1
                                score += 100 + (combo * 20)
                            } else {
                                combo = 0
                                hearts = (hearts - 1).coerceAtLeast(0)
                            }
                        }
                        .testTag("game_option_$optIdx")
                ) {
                    Text(
                        text = optText,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }
        }

        // Feedback & Next Button
        if (selectedOption != null) {
            val wasCorrect = selectedOption == currentQuestion.correctIndex
            Surface(
                color = if (wasCorrect) MatchaGreen.copy(alpha = 0.12f) else ToriiVermilion.copy(alpha = 0.12f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = (if (wasCorrect) "Benar! " else "Kurang tepat. ") + currentQuestion.hintId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = {
                    val isDone = hearts <= 0 || currentIdx >= questions.lastIndex
                    if (isDone) {
                        val accuracy = ((correctCount.toDouble() / questions.size.coerceAtLeast(1)) * 100).toInt().coerceIn(0, 100)
                        val xpEarned = (score / 10).coerceAtLeast(25)
                        onFinishAndSave(score, accuracy, maxCombo, xpEarned)
                        finished = true
                    } else {
                        currentIdx += 1
                    }
                },
                shape = RoundedCornerShape(14.dp),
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

@Composable
private fun FlashcardDeckContent(
    cards: List<StudyCard>,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onAddCustomCard: (String, String, String, String, String, String) -> Unit,
    onReviewCard: (StudyCard, Boolean) -> Unit,
    onDeleteCard: (String) -> Unit
) {
    var filterMode by remember { mutableIntStateOf(0) } // 0=All, 1=ToReview, 2=Mastered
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
                    itemsIndexed(listOf("Semua", "Perlu Ulang", "Hafal")) { idx, label ->
                        FilterChip(
                            selected = filterMode == idx,
                            onClick = {
                                filterMode = idx
                                activeDeckIdx = 0
                                isFlipped = false
                            },
                            label = { Text(label) }
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { showAddDialog = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("add_custom_flashcard_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kartu")
                }
            }
        }

        if (filteredCards.isEmpty()) {
            item {
                EmptyDojoCard(
                    icon = Icons.Filled.Style,
                    title = "Deck Flashcard Masih Kosong",
                    body = "Tekan ikon bookmark pada materi JLPT, JFT-Basic, atau SSW, atau buat kartu belajar pribadi lewat tombol + Kartu."
                )
            }
        } else {
            // Interactive Flip Card Trainer
            val activeCard = filteredCards[safeDeckIdx]
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isFlipped = !isFlipped }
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
                        Spacer(modifier = Modifier.height(14.dp))
                        AnimatedContent(targetState = isFlipped, label = "card_flip") { flipped ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = activeCard.japanese,
                                    fontSize = 32.sp,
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
                                            color = ToriiVermilion,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = activeCard.meaning,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MatchaGreen,
                                        textAlign = TextAlign.Center
                                    )
                                    if (activeCard.note.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = activeCard.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.TouchApp,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Ketuk kartu untuk melihat arti",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(18.dp))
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
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ulangi")
                            }
                            Button(
                                onClick = {
                                    onReviewCard(activeCard, true)
                                    isFlipped = false
                                    activeDeckIdx = (safeDeckIdx + 1) % filteredCards.size
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MatchaGreen, contentColor = Color.White),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sudah Hafal")
                            }
                        }
                    }
                }
            }

            item {
                SectionHeader(title = "Daftar Kartu Tersimpan", subtitle = "Tersinkronisasi otomatis ke Cloud")
            }

            items(filteredCards, key = { it.id.ifEmpty { it.japanese } }) { card ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(text = card.japanese, style = MaterialTheme.typography.titleMedium)
                                LevelBadge(
                                    text = if (card.mastered) "HAFAL" else card.level,
                                    containerColor = if (card.mastered) MatchaGreen.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = if (card.mastered) MatchaGreen else MaterialTheme.colorScheme.onPrimaryContainer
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
    var japanese by remember { mutableStateOf("") }
    var reading by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedLevel by remember { mutableStateOf("JFT_A2") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Flashcard Baru") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = japanese,
                    onValueChange = { japanese = it.take(120) },
                    label = { Text("Kata / Kalimat Jepang *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = reading,
                    onValueChange = { reading = it.take(120) },
                    label = { Text("Cara Baca (Hiragana / Romaji)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it.take(200) },
                    label = { Text("Arti Bahasa Indonesia *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(400) },
                    label = { Text("Catatan / Contoh Kalimat") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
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
                onClick = { onSave(japanese, reading, meaning, selectedLevel, note) },
                enabled = japanese.isNotBlank() && meaning.isNotBlank()
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
