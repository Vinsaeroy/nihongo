package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.outlined.SlowMotionVideo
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.ExamBank
import com.example.data.model.ExamAttempt
import com.example.data.model.ExamBlueprint
import com.example.ui.components.EmptyDojoCard
import com.example.ui.components.LevelBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.trackBadgeColor
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SumiIndigo
import com.example.ui.theme.ToriiVermilion
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private sealed interface ExamScreenMode {
    data object Hub : ExamScreenMode
    data class Running(val blueprint: ExamBlueprint) : ExamScreenMode
    data class Result(
        val blueprint: ExamBlueprint,
        val answers: Map<Int, Int>,
        val score: Int,
        val correctCount: Int,
        val passed: Boolean,
        val durationSeconds: Int
    ) : ExamScreenMode
}

@Composable
fun ExamScreen(
    examAttempts: List<ExamAttempt>,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onStopAudio: () -> Unit,
    onSaveExamAttempt: (
        examType: String,
        examTitle: String,
        score: Int,
        maxScore: Int,
        correctCount: Int,
        totalQuestions: Int,
        passed: Boolean,
        durationSeconds: Int
    ) -> Unit
) {
    var mode by remember { mutableStateOf<ExamScreenMode>(ExamScreenMode.Hub) }

    when (val current = mode) {
        is ExamScreenMode.Hub -> ExamHubContent(
            examAttempts = examAttempts,
            onStartExam = { blueprint -> mode = ExamScreenMode.Running(blueprint) }
        )

        is ExamScreenMode.Running -> ExamRunnerContent(
            blueprint = current.blueprint,
            onSpeakJapanese = onSpeakJapanese,
            onExit = {
                onStopAudio()
                mode = ExamScreenMode.Hub
            },
            onSubmit = { answers, elapsedSeconds ->
                onStopAudio()
                val total = current.blueprint.questions.size
                val correct = current.blueprint.questions.indices.count { idx ->
                    answers[idx] == current.blueprint.questions[idx].correctIndex
                }
                val scaledScore = ((correct.toDouble() / total.coerceAtLeast(1)) * current.blueprint.maxScore)
                    .roundToInt()
                    .coerceIn(0, current.blueprint.maxScore)
                val passed = scaledScore >= current.blueprint.passingScore

                onSaveExamAttempt(
                    current.blueprint.examType,
                    current.blueprint.title,
                    scaledScore,
                    current.blueprint.maxScore,
                    correct,
                    total,
                    passed,
                    elapsedSeconds
                )
                mode = ExamScreenMode.Result(
                    blueprint = current.blueprint,
                    answers = answers,
                    score = scaledScore,
                    correctCount = correct,
                    passed = passed,
                    durationSeconds = elapsedSeconds
                )
            }
        )

        is ExamScreenMode.Result -> ExamResultContent(
            result = current,
            onSpeakJapanese = onSpeakJapanese,
            onBackToHub = {
                onStopAudio()
                mode = ExamScreenMode.Hub
            },
            onRetry = {
                onStopAudio()
                mode = ExamScreenMode.Running(current.blueprint)
            }
        )
    }
}

@Composable
private fun ExamHubContent(
    examAttempts: List<ExamAttempt>,
    onStartExam: (ExamBlueprint) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    val filters = listOf(
        "ALL" to "Semua (9)",
        "JFT" to "JFT-Basic",
        "SSW" to "SSW Kerja",
        "JLPT" to "JLPT N5–N1"
    )
    val exams = remember(selectedFilter) {
        if (selectedFilter == "ALL") ExamBank.allExams
        else ExamBank.allExams.filter { it.categoryGroup == selectedFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("exam_hub_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Serene Study Hall Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_exam_arena_1796437395948),
                    contentDescription = "Ruang simulasi ujian Nihongo Dojo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    SumiIndigo.copy(alpha = 0.92f),
                                    SumiIndigo.copy(alpha = 0.55f),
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
                        text = "CBT EXAM SIMULATOR",
                        containerColor = MatchaGreen,
                        contentColor = Color.White
                    )
                    Column {
                        Text(
                            text = "Simulasi Ujian Resmi",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = "JFT-Basic A2, SSW Tokutei Ginou & JLPT N5–N1 lengkap dengan timer, audio Choukai & pembahasan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("exam_filter_$key")
                    )
                }
            }
        }

        // Exam Blueprint Cards
        items(exams, key = { it.examType }) { exam ->
            val accent = trackBadgeColor(exam.examType)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LevelBadge(
                            text = exam.shortBadge,
                            containerColor = accent.copy(alpha = 0.14f),
                            contentColor = accent
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${exam.durationMinutes} mnt • ${exam.questions.size} soal",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(text = exam.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = exam.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lulus: >= ${exam.passingScore}/${exam.maxScore}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = MatchaGreen
                        )
                        Button(
                            onClick = { onStartExam(exam) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White),
                            modifier = Modifier.testTag("start_exam_${exam.examType.lowercase()}")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mulai")
                        }
                    }
                }
            }
        }

        // Cloud Exam History
        item {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeader(
                title = "Riwayat Ujian Anda",
                subtitle = "Tersimpan otomatis di Cloud Firestore"
            )
        }

        if (examAttempts.isEmpty()) {
            item {
                EmptyDojoCard(
                    icon = Icons.Filled.History,
                    title = "Belum Ada Riwayat Simulasi",
                    body = "Selesaikan simulasi JFT-Basic, SSW, atau JLPT pertama Anda untuk melihat progres skor di sini."
                )
            }
        } else {
            items(examAttempts.take(10), key = { it.id.ifEmpty { "${it.examType}_${it.score}_${it.durationSeconds}" } }) { attempt ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = attempt.examTitle, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Benar ${attempt.correctCount}/${attempt.totalQuestions} • ${attempt.durationSeconds / 60}m ${attempt.durationSeconds % 60}d",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${attempt.score}/${attempt.maxScore}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                                color = if (attempt.passed) MatchaGreen else ToriiVermilion
                            )
                            LevelBadge(
                                text = if (attempt.passed) "LULUS" else "ULANGI",
                                containerColor = if (attempt.passed) MatchaGreen.copy(alpha = 0.14f) else ToriiVermilion.copy(alpha = 0.14f),
                                contentColor = if (attempt.passed) MatchaGreen else ToriiVermilion
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamRunnerContent(
    blueprint: ExamBlueprint,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onExit: () -> Unit,
    onSubmit: (Map<Int, Int>, Int) -> Unit
) {
    val totalDurationSec = blueprint.durationMinutes * 60
    var remainingSec by remember(blueprint.examType) { mutableIntStateOf(totalDurationSec) }
    var currentIndex by remember(blueprint.examType) { mutableIntStateOf(0) }
    val selectedAnswers = remember(blueprint.examType) { mutableStateMapOf<Int, Int>() }
    var showTranscript by remember(currentIndex) { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    BackHandler { showExitConfirm = true }

    LaunchedEffect(blueprint.examType) {
        while (remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
        }
        onSubmit(selectedAnswers.toMap(), totalDurationSec)
    }

    val question = blueprint.questions[currentIndex]
    val minutesLeft = remainingSec / 60
    val secondsLeft = remainingSec % 60
    val timerLabel = String.format("%02d:%02d", minutesLeft, secondsLeft)

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Keluar dari Simulasi?") },
            text = { Text("Progres jawaban pada sesi ini tidak akan disimpan jika Anda keluar sekarang.") },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirm = false
                    onExit()
                }) { Text("Keluar", color = ToriiVermilion) }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Lanjutkan Ujian") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Exam Top Control Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showExitConfirm = true }) {
                            Icon(Icons.Filled.Close, contentDescription = "Keluar ujian")
                        }
                        Column {
                            Text(text = blueprint.shortBadge, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Soal ${currentIndex + 1} dari ${blueprint.questions.size}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        color = if (remainingSec < 120) ToriiVermilion.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = "Sisa waktu",
                                tint = if (remainingSec < 120) ToriiVermilion else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = timerLabel,
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                color = if (remainingSec < 120) ToriiVermilion else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (currentIndex + 1f) / blueprint.questions.size.coerceAtLeast(1) },
                    color = ToriiVermilion,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(99.dp))
                )
            }
        }

        // Question Navigator Pills
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(blueprint.questions) { idx, _ ->
                val isCurrent = idx == currentIndex
                val isAnswered = selectedAnswers.containsKey(idx)
                Surface(
                    shape = CircleShape,
                    color = when {
                        isCurrent -> ToriiVermilion
                        isAnswered -> MatchaGreen
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    },
                    contentColor = if (isCurrent || isAnswered) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(34.dp)
                        .clickable { currentIndex = idx }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily)
                        )
                    }
                }
            }
        }

        // Question Body + Options
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LevelBadge(text = question.section)
                        Text(
                            text = question.promptId,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = question.japanesePrompt,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        // Choukai Audio Player (Japanese TTS)
                        if (!question.audioScriptJp.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "Audio Choukai (Bahasa Jepang TTS)",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { onSpeakJapanese(question.audioScriptJp, false) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ToriiVermilion, contentColor = Color.White),
                                            modifier = Modifier.testTag("exam_play_audio_normal")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Putar 1x")
                                        }
                                        OutlinedButton(
                                            onClick = { onSpeakJapanese(question.audioScriptJp, true) },
                                            modifier = Modifier.testTag("exam_play_audio_slow")
                                        ) {
                                            Icon(Icons.Outlined.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Lambat")
                                        }
                                    }
                                    TextButton(onClick = { showTranscript = !showTranscript }) {
                                        Text(if (showTranscript) "Sembunyikan Transkrip" else "Lihat Transkrip Latihan")
                                    }
                                    if (showTranscript) {
                                        Text(
                                            text = question.audioScriptJp,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(question.options) { optIdx, optionText ->
                val isSelected = selectedAnswers[currentIndex] == optIdx
                val optionLetter = listOf("A", "B", "C", "D").getOrElse(optIdx) { "${optIdx + 1}" }
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    ),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedAnswers[currentIndex] = optIdx }
                        .testTag("exam_option_$optIdx")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = optionLetter,
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = MonoFontFamily),
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Bottom Navigation Buttons
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex -= 1 },
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sebelumnya")
                }

                if (currentIndex < blueprint.questions.lastIndex) {
                    Button(
                        onClick = { currentIndex += 1 },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("exam_next_button")
                    ) {
                        Text("Berikutnya")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = { onSubmit(selectedAnswers.toMap(), totalDurationSec - remainingSec) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MatchaGreen, contentColor = Color.White),
                        modifier = Modifier.testTag("exam_submit_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Kumpulkan (${selectedAnswers.size}/${blueprint.questions.size})")
                    }
                }
            }
        }
    }
}

@Composable
private fun ExamResultContent(
    result: ExamScreenMode.Result,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBackToHub: () -> Unit,
    onRetry: () -> Unit
) {
    BackHandler { onBackToHub() }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("exam_result_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (result.passed) MatchaGreen else SumiIndigo
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LevelBadge(
                        text = if (result.passed) "合格 • LULUS SIMULASI" else "不合格 • PERLU LATIHAN",
                        containerColor = if (result.passed) KintsugiGold else ToriiVermilion,
                        contentColor = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "${result.score} / ${result.blueprint.maxScore}",
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily),
                        color = Color.White
                    )
                    Text(
                        text = result.blueprint.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Benar ${result.correctCount} dari ${result.blueprint.questions.size} soal • Syarat lulus >= ${result.blueprint.passingScore} • Waktu ${result.durationSeconds / 60}m ${result.durationSeconds % 60}d",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = onBackToHub,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f))
                        ) {
                            Text("Daftar Ujian")
                        }
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = SumiIndigo)
                        ) {
                            Text("Ulangi Simulasi")
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Pembahasan Lengkap",
                subtitle = "Pelajari alasan jawaban benar untuk memperkuat pemahaman"
            )
        }

        itemsIndexed(result.blueprint.questions) { idx, q ->
            val userAns = result.answers[idx]
            val isRight = userAns == q.correctIndex
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (isRight) MatchaGreen else ToriiVermilion.copy(alpha = 0.7f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LevelBadge(text = "No. ${idx + 1} • ${q.section}")
                        LevelBadge(
                            text = if (isRight) "BENAR" else "SALAH",
                            containerColor = if (isRight) MatchaGreen.copy(alpha = 0.14f) else ToriiVermilion.copy(alpha = 0.14f),
                            contentColor = if (isRight) MatchaGreen else ToriiVermilion
                        )
                    }
                    Text(text = q.japanesePrompt, style = MaterialTheme.typography.titleSmall)
                    if (!q.audioScriptJp.isNullOrBlank()) {
                        TextButton(onClick = { onSpeakJapanese(q.audioScriptJp, false) }) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Putar Ulang Audio Choukai")
                        }
                    }
                    Text(
                        text = "Jawaban Anda: ${userAns?.let { q.options.getOrNull(it) } ?: "Tidak dijawab"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isRight) MatchaGreen else ToriiVermilion
                    )
                    if (!isRight) {
                        Text(
                            text = "Kunci Jawaban: ${q.options[q.correctIndex]}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MatchaGreen
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Pembahasan: ${q.explanationId}",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}
