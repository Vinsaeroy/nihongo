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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.Timer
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.ExamBank
import com.example.data.curriculum.ExamEvaluation
import com.example.data.model.ExamAttempt
import com.example.data.model.ExamBlueprint
import com.example.ui.components.AnimatedResultStamp
import com.example.ui.components.AnswerFeedbackBanner
import com.example.ui.components.CelebrationBurstCanvas
import com.example.ui.components.EmptyDojoCard
import com.example.ui.components.ExamCertificateBuilder
import com.example.ui.components.ExamCertificateDialog
import com.example.ui.components.ExamCertificateSpec
import com.example.ui.components.LevelBadge
import com.example.ui.components.OfficialJapaneseCertificatePaper
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.components.rememberShakeOffsetPx
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ToriiVermilion
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private sealed interface ExamScreenMode {
    data object Hub : ExamScreenMode
    data class Running(val blueprint: ExamBlueprint) : ExamScreenMode
    data class Result(
        val blueprint: ExamBlueprint,
        val answers: Map<Int, Int>,
        val evaluation: ExamEvaluation,
        val durationSeconds: Int
    ) : ExamScreenMode
}

@Composable
fun ExamScreen(
    examAttempts: List<ExamAttempt>,
    candidateName: String = "Pelajar Nihongo",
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
    ) -> Unit,
    onPlayCorrect: (Int) -> Unit = {},
    onPlayWrong: () -> Unit = {},
    onPlayVictory: () -> Unit = {}
) {
    var mode by remember { mutableStateOf<ExamScreenMode>(ExamScreenMode.Hub) }

    when (val current = mode) {
        is ExamScreenMode.Hub -> ExamHubContent(
            examAttempts = examAttempts,
            candidateName = candidateName,
            onStartExam = { blueprint -> mode = ExamScreenMode.Running(blueprint) }
        )

        is ExamScreenMode.Running -> ExamRunnerContent(
            blueprint = current.blueprint,
            onSpeakJapanese = onSpeakJapanese,
            onPlayCorrect = onPlayCorrect,
            onPlayWrong = onPlayWrong,
            onExit = {
                onStopAudio()
                mode = ExamScreenMode.Hub
            },
            onSubmit = { answers, elapsedSeconds ->
                onStopAudio()
                val evaluation = ExamBank.evaluateAttempt(current.blueprint, answers)

                onSaveExamAttempt(
                    current.blueprint.examType,
                    current.blueprint.title,
                    evaluation.totalScore,
                    evaluation.maxScore,
                    evaluation.correctCount,
                    evaluation.totalQuestions,
                    evaluation.passed,
                    elapsedSeconds
                )
                mode = ExamScreenMode.Result(
                    blueprint = current.blueprint,
                    answers = answers,
                    evaluation = evaluation,
                    durationSeconds = elapsedSeconds
                )
            }
        )

        is ExamScreenMode.Result -> ExamResultContent(
            result = current,
            candidateName = candidateName,
            onSpeakJapanese = onSpeakJapanese,
            onPlayVictory = onPlayVictory,
            onPlayWrong = onPlayWrong,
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
    candidateName: String,
    onStartExam: (ExamBlueprint) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    var activeCertificateSpec by remember { mutableStateOf<ExamCertificateSpec?>(null) }

    activeCertificateSpec?.let { spec ->
        ExamCertificateDialog(
            spec = spec,
            initialCandidateName = candidateName,
            onDismiss = { activeCertificateSpec = null }
        )
    }
    val filters = listOf(
        "ALL" to "Semua (${ExamBank.allExams.size})",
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
        // Full-Width Graphite Sketchbook Exam Arena Header
        item {
            SketchCard(
                cornerRadius = 16.dp,
                shadowOffset = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sketch_desk_full_1796450686881),
                        contentDescription = "Sketsa meja belajar simulasi ujian Jepang",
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
                        LevelBadge(text = "KISI-KISI RESMI TERBARU")
                        Text(
                            text = "Ruang Simulasi Ujian",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Simulasi sesuai format resmi JFT-Basic A2 (4 sesi CBT), SSW Tokutei Ginou & JLPT N5–N1 terbaru lengkap dengan penilaian per seksi dan CEFR.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { (key, label) ->
                    FilterChip(
                        selected = selectedFilter == key,
                        onClick = { selectedFilter = key },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == key,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("exam_filter_$key")
                    )
                }
            }
        }

        items(exams, key = { it.examType }, contentType = { "exam_card" }) { exam ->
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LevelBadge(text = exam.shortBadge)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Timer,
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
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(text = exam.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = exam.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (exam.officialBlueprintNote.isNotBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = exam.officialBlueprintNote,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    SketchDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Lulus >= ${exam.passingScore}/${exam.maxScore}",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                            color = MatchaGreen
                        )
                        Button(
                            onClick = { onStartExam(exam) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("start_exam_${exam.examType.lowercase()}")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Mulai", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            SectionHeader(
                title = "Riwayat Simulasi",
                subtitle = "Tersimpan otomatis di Cloud"
            )
        }

        if (examAttempts.isEmpty()) {
            item {
                EmptyDojoCard(
                    icon = Icons.Outlined.History,
                    title = "Belum Ada Riwayat Ujian",
                    body = "Selesaikan satu simulasi di atas untuk melihat perkembangan skor Anda di sini."
                )
            }
        } else {
            items(examAttempts.take(10), key = { it.id.ifEmpty { "${it.examType}_${it.score}_${it.durationSeconds}" } }) { attempt ->
                SketchCard(
                    cornerRadius = 12.dp,
                    shadowOffset = 2.5.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attempt.examTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Benar ${attempt.correctCount}/${attempt.totalQuestions} • ${attempt.durationSeconds / 60}m ${attempt.durationSeconds % 60}d",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${attempt.score}/${attempt.maxScore}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                    color = if (attempt.passed) MatchaGreen else ToriiVermilion
                                )
                                LevelBadge(
                                    text = if (attempt.passed) "LULUS" else "ULANG",
                                    containerColor = if (attempt.passed) MatchaGreen.copy(alpha = 0.16f) else ToriiVermilion.copy(alpha = 0.16f),
                                    contentColor = if (attempt.passed) MatchaGreen else ToriiVermilion
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                activeCertificateSpec = ExamCertificateBuilder.fromHistoricalAttempt(attempt)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                                .testTag("open_history_certificate_${attempt.id.ifEmpty { attempt.examType }}")
                        ) {
                            Text(
                                text = "Lihat Sertifikat Hasil Ujian (合否結果通知書)",
                                style = MaterialTheme.typography.labelMedium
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
    onPlayCorrect: (Int) -> Unit = {},
    onPlayWrong: () -> Unit = {},
    onExit: () -> Unit,
    onSubmit: (Map<Int, Int>, Int) -> Unit
) {
    val totalDurationSec = blueprint.durationMinutes * 60
    var remainingSec by remember(blueprint.examType) { mutableIntStateOf(totalDurationSec) }
    var currentIndex by remember(blueprint.examType) { mutableIntStateOf(0) }
    val selectedAnswers = remember(blueprint.examType) { mutableStateMapOf<Int, Int>() }
    val audioPlayCounts = remember(blueprint.examType) { mutableStateMapOf<Int, Int>() }
    var showTranscript by remember(currentIndex) { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var hasSubmitted by remember(blueprint.examType) { mutableStateOf(false) }
    var instantCheckMode by remember(blueprint.examType) { mutableStateOf(true) }
    var wrongShakeTrigger by remember(blueprint.examType) { mutableIntStateOf(0) }
    var feedbackTrigger by remember(blueprint.examType) { mutableIntStateOf(0) }
    val shakeOffsetPx = rememberShakeOffsetPx(wrongShakeTrigger)
    val pillListState = rememberLazyListState()

    BackHandler { showExitConfirm = true }

    LaunchedEffect(currentIndex) {
        pillListState.animateScrollToItem((currentIndex - 2).coerceAtLeast(0))
    }

    LaunchedEffect(blueprint.examType) {
        while (remainingSec > 0 && !hasSubmitted) {
            delay(1000L)
            remainingSec -= 1
        }
        if (!hasSubmitted) {
            hasSubmitted = true
            onSubmit(selectedAnswers.toMap(), totalDurationSec)
        }
    }

    val question = blueprint.questions[currentIndex]
    val timerLabel = String.format("%02d:%02d", remainingSec / 60, remainingSec % 60)

    if (showSubmitConfirm) {
        val unanswered = blueprint.questions.size - selectedAnswers.size
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Kumpulkan Jawaban Ujian?") },
            text = {
                Text(
                    if (unanswered > 0) {
                        "Anda telah menjawab ${selectedAnswers.size} dari ${blueprint.questions.size} soal ($unanswered soal belum dijawab). Kumpulkan dan lihat hasil penilaian resmi sekarang?"
                    } else {
                        "Seluruh ${blueprint.questions.size} soal telah terjawab. Kumpulkan dan lihat hasil penilaian resmi sekarang?"
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showSubmitConfirm = false
                    if (!hasSubmitted) {
                        hasSubmitted = true
                        onSubmit(selectedAnswers.toMap(), totalDurationSec - remainingSec)
                    }
                }) { Text("Kumpulkan", color = MatchaGreen, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) { Text("Periksa Lagi") }
            }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text("Keluar dari Simulasi?") },
            text = { Text("Jawaban pada sesi ini belum disimpan jika Anda keluar sekarang.") },
            confirmButton = {
                TextButton(onClick = {
                    showExitConfirm = false
                    onExit()
                }) { Text("Keluar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) { Text("Lanjutkan") }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = MaterialTheme.colorScheme.surface) {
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = if (remainingSec < 120) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Timer,
                                    contentDescription = "Sisa waktu",
                                    tint = if (remainingSec < 120) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = timerLabel,
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                    color = if (remainingSec < 120) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        Surface(
                            color = MatchaGreen,
                            contentColor = Color.White,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .clickable { showSubmitConfirm = true }
                                .testTag("exam_quick_submit_button")
                        ) {
                            Text(
                                text = "Selesai",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (instantCheckMode) "Suara & koreksi langsung aktif" else "Mode ujian asli (cek di akhir)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (instantCheckMode) MatchaGreen.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (instantCheckMode) MatchaGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clickable { instantCheckMode = !instantCheckMode }
                            .testTag("exam_instant_check_toggle")
                    ) {
                        Text(
                            text = if (instantCheckMode) "Cek Langsung: ON" else "Cek Langsung: OFF",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (instantCheckMode) MatchaGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { (currentIndex + 1f) / blueprint.questions.size.coerceAtLeast(1) },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }
        SketchDivider()

        LazyRow(
            state = pillListState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(blueprint.questions) { idx, qItem ->
                val isCurrent = idx == currentIndex
                val pickedIdx = selectedAnswers[idx]
                val isAnswered = pickedIdx != null
                val pillColor = when {
                    isCurrent -> MaterialTheme.colorScheme.primary
                    isAnswered && instantCheckMode && pickedIdx == qItem.correctIndex -> MatchaGreen
                    isAnswered && instantCheckMode && pickedIdx != qItem.correctIndex -> ToriiVermilion
                    isAnswered -> MatchaGreen
                    else -> MaterialTheme.colorScheme.surface
                }
                Surface(
                    shape = CircleShape,
                    color = pillColor,
                    contentColor = if (isCurrent || isAnswered) Color.White else MaterialTheme.colorScheme.onSurface,
                    border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .size(36.dp)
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

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SketchCard(
                    cornerRadius = 14.dp,
                    shadowOffset = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LevelBadge(text = question.section)
                            if (question.subTypeLabel.isNotBlank()) {
                                Text(
                                    text = question.subTypeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(start = 8.dp)
                                )
                            }
                        }
                        Text(
                            text = question.promptId,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = question.japanesePrompt,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(14.dp)
                            )
                        }

                        if (!question.audioScriptJp.isNullOrBlank()) {
                            val playCount = audioPlayCounts[currentIndex] ?: 0
                            val officialLimit = blueprint.officialAudioPlayLimit
                            val exceededOfficialLimit = officialLimit != null && playCount > officialLimit
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Audio Choukai (TTS Jepang)",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (officialLimit != null) {
                                            Text(
                                                text = "Diputar $playCount/${officialLimit}x resmi",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                                color = if (exceededOfficialLimit) KintsugiGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                audioPlayCounts[currentIndex] = playCount + 1
                                                onSpeakJapanese(question.audioScriptJp, false)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .height(42.dp)
                                                .testTag("exam_play_audio_normal")
                                        ) {
                                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(17.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Putar Normal")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                audioPlayCounts[currentIndex] = playCount + 1
                                                onSpeakJapanese(question.audioScriptJp, true)
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                            modifier = Modifier
                                                .height(42.dp)
                                                .testTag("exam_play_audio_slow")
                                        ) {
                                            Icon(Icons.Outlined.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(17.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("0.7x")
                                        }
                                    }
                                    if (exceededOfficialLimit) {
                                        Text(
                                            text = "Catatan kisi-kisi: pada ujian asli audio hanya diputar ${officialLimit}x (tetap bisa diulang di mode latihan ini).",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = KintsugiGold
                                        )
                                    }
                                    TextButton(
                                        onClick = { showTranscript = !showTranscript },
                                        contentPadding = PaddingValues(horizontal = 4.dp)
                                    ) {
                                        Text(if (showTranscript) "Sembunyikan Transkrip" else "Lihat Transkrip")
                                    }
                                    if (showTranscript) {
                                        Text(
                                            text = question.audioScriptJp,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            itemsIndexed(question.options) { optIdx, optionText ->
                val pickedForQuestion = selectedAnswers[currentIndex]
                val isQuestionLocked = pickedForQuestion != null
                val isSelected = pickedForQuestion == optIdx
                val showFeedbackColors = instantCheckMode && isQuestionLocked
                val isCorrectOpt = optIdx == question.correctIndex
                val isWrongPicked = showFeedbackColors && isSelected && !isCorrectOpt
                val optionLetter = listOf("A", "B", "C", "D").getOrElse(optIdx) { "${optIdx + 1}" }

                val cardContainerColor = when {
                    showFeedbackColors && isCorrectOpt -> MatchaGreen.copy(alpha = 0.16f)
                    isWrongPicked -> MaterialTheme.colorScheme.errorContainer
                    isSelected -> MaterialTheme.colorScheme.primaryContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val cardBorderColor = when {
                    showFeedbackColors && isCorrectOpt -> MatchaGreen
                    isWrongPicked -> ToriiVermilion
                    isSelected -> MaterialTheme.colorScheme.outline
                    isQuestionLocked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                }

                SketchCard(
                    cornerRadius = 12.dp,
                    shadowOffset = if (isSelected) 3.dp else 2.dp,
                    containerColor = cardContainerColor,
                    borderColor = cardBorderColor,
                    onClick = if (!isQuestionLocked) {
                        {
                            if (!selectedAnswers.containsKey(currentIndex)) {
                                selectedAnswers[currentIndex] = optIdx
                                if (instantCheckMode) {
                                    feedbackTrigger += 1
                                    if (optIdx == question.correctIndex) {
                                        onPlayCorrect(1)
                                    } else {
                                        wrongShakeTrigger += 1
                                        onPlayWrong()
                                    }
                                }
                            }
                        }
                    } else null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset { IntOffset(if (isWrongPicked) shakeOffsetPx.roundToInt() else 0, 0) }
                        .testTag("exam_option_$optIdx")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = when {
                                showFeedbackColors && isCorrectOpt -> MatchaGreen
                                isWrongPicked -> ToriiVermilion
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (showFeedbackColors && (isCorrectOpt || isWrongPicked)) {
                                    Icon(
                                        imageVector = if (isCorrectOpt) Icons.Filled.Check else Icons.Filled.Close,
                                        contentDescription = if (isCorrectOpt) "Benar" else "Salah",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                } else {
                                    Text(
                                        text = optionLetter,
                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = MonoFontFamily),
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (isQuestionLocked && !isSelected && !(showFeedbackColors && isCorrectOpt)) {
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }

            if (selectedAnswers[currentIndex] != null) {
                item {
                    if (instantCheckMode) {
                        val wasCorrect = selectedAnswers[currentIndex] == question.correctIndex
                        AnswerFeedbackBanner(
                            visible = true,
                            isCorrect = wasCorrect,
                            explanation = question.explanationId,
                            triggerKey = feedbackTrigger
                        )
                    } else {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Jawaban sudah dikunci • Tekan Berikutnya untuk lanjut ke soal selanjutnya.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        SketchDivider()
        Surface(color = MaterialTheme.colorScheme.surface) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { if (currentIndex > 0) currentIndex -= 1 },
                    enabled = currentIndex > 0,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Sebelumnya")
                }

                if (currentIndex < blueprint.questions.lastIndex) {
                    Button(
                        onClick = { currentIndex += 1 },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("exam_next_button")
                    ) {
                        Text("Berikutnya")
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                    }
                } else {
                    Button(
                        onClick = { showSubmitConfirm = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.buttonColors(containerColor = MatchaGreen, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("exam_submit_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(17.dp))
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
    candidateName: String,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onPlayVictory: () -> Unit = {},
    onPlayWrong: () -> Unit = {},
    onBackToHub: () -> Unit,
    onRetry: () -> Unit
) {
    BackHandler { onBackToHub() }

    val eval = result.evaluation
    var showCertificateDialog by remember { mutableStateOf(false) }
    val certificateSpec = remember(result) {
        ExamCertificateBuilder.fromLiveResult(
            blueprint = result.blueprint,
            evaluation = result.evaluation,
            durationSeconds = result.durationSeconds
        )
    }

    if (showCertificateDialog) {
        ExamCertificateDialog(
            spec = certificateSpec,
            initialCandidateName = candidateName,
            onDismiss = { showCertificateDialog = false }
        )
    }

    LaunchedEffect(result) {
        if (eval.passed) onPlayVictory() else onPlayWrong()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("exam_result_list"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SketchCard(
                    cornerRadius = 16.dp,
                    shadowOffset = 4.dp,
                    borderColor = if (eval.passed) MatchaGreen else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedResultStamp(
                            passed = eval.passed,
                            label = if (eval.passed) "合格 • LULUS" else "不合格 • PERLU LATIHAN"
                        )
                    if (!eval.cefrBadge.isNullOrBlank()) {
                        LevelBadge(
                            text = "Referensi Resmi: ${eval.cefrBadge}",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(
                        text = "${eval.totalScore} / ${eval.maxScore}",
                        style = MaterialTheme.typography.displayLarge.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = result.blueprint.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Benar ${eval.correctCount}/${eval.totalQuestions} soal • Syarat >= ${result.blueprint.passingScore} • ${result.durationSeconds / 60}m ${result.durationSeconds % 60}d",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (eval.failedBySectionalMinimum) {
                        Surface(
                            color = ToriiVermilion.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ToriiVermilion.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Skor total Anda sudah mencapai batas lulus, namun ada seksi di bawah nilai minimum resmi JLPT (aturan penilaian ganda).",
                                style = MaterialTheme.typography.bodySmall,
                                color = ToriiVermilion,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = { showCertificateDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (eval.passed) MatchaGreen else MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_exam_certificate_button")
                    ) {
                        Text(
                            text = "Buka Sertifikat Hasil Ujian Resmi (合否結果通知書)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onBackToHub,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Daftar Ujian")
                        }
                        Button(
                            onClick = onRetry,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Text("Ulangi")
                        }
                    }
                }
            }
        }

        // Embedded Official Japanese Result Certificate Preview
        item {
            SectionHeader(
                title = "Lembar Sertifikat Hasil Ujian",
                subtitle = "Ketuk sertifikat untuk ubah nama peserta, salin, atau bagikan"
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showCertificateDialog = true }
            ) {
                OfficialJapaneseCertificatePaper(
                    spec = certificateSpec,
                    candidateName = candidateName
                )
            }
        }

        if (eval.sectionBreakdowns.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Rincian Skor per Seksi",
                    subtitle = "Sesuai bobot & batas minimum kisi-kisi resmi"
                )
                Spacer(modifier = Modifier.height(8.dp))
                SketchCard(
                    cornerRadius = 14.dp,
                    shadowOffset = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        eval.sectionBreakdowns.forEachIndexed { idx, sec ->
                            val ratio = (sec.scaledScore.toFloat() / sec.maxScore.coerceAtLeast(1)).coerceIn(0f, 1f)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sec.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (sec.passingScore > 0) {
                                                "Benar ${sec.correctCount}/${sec.totalCount} • Min. lulus seksi ${sec.passingScore}/${sec.maxScore}"
                                            } else {
                                                "Benar ${sec.correctCount}/${sec.totalCount} soal (Diagnostik sesi CBT)"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${sec.scaledScore}/${sec.maxScore}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoFontFamily),
                                        color = if (sec.passedSection) MatchaGreen else ToriiVermilion
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = if (sec.passedSection) MatchaGreen else ToriiVermilion,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                            if (idx < eval.sectionBreakdowns.lastIndex) {
                                SketchDivider()
                            }
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Pembahasan Jawaban",
                subtitle = "Evaluasi setiap soal untuk pemahaman menyeluruh"
            )
        }

        itemsIndexed(
            items = result.blueprint.questions,
            key = { idx, q -> "${q.id}_$idx" },
            contentType = { _, _ -> "exam_review_card" }
        ) { idx, q ->
            val userAns = result.answers[idx]
            val isRight = userAns == q.correctIndex
            SketchCard(
                cornerRadius = 13.dp,
                shadowOffset = 2.5.dp,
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
                            containerColor = if (isRight) MatchaGreen.copy(alpha = 0.16f) else ToriiVermilion.copy(alpha = 0.16f),
                            contentColor = if (isRight) MatchaGreen else ToriiVermilion
                        )
                    }
                    if (q.subTypeLabel.isNotBlank()) {
                        Text(
                            text = q.subTypeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(text = q.japanesePrompt, style = MaterialTheme.typography.titleSmall)
                    if (!q.audioScriptJp.isNullOrBlank()) {
                        TextButton(
                            onClick = { onSpeakJapanese(q.audioScriptJp, false) },
                            contentPadding = PaddingValues(horizontal = 4.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Putar Audio Choukai")
                        }
                    }
                    Text(
                        text = "Jawaban Anda: ${userAns?.let { q.options.getOrNull(it) } ?: "Tidak dijawab"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isRight) MatchaGreen else MaterialTheme.colorScheme.error
                    )
                    if (!isRight) {
                        Text(
                            text = "Kunci Jawaban: ${q.options[q.correctIndex]}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MatchaGreen
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = q.explanationId,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
        }
        CelebrationBurstCanvas(
            isSuccess = eval.passed,
            triggerKey = eval.totalScore + 1,
            modifier = Modifier.fillMaxSize()
        )
    }
}
