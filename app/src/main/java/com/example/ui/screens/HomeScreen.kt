package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.curriculum.JftSswCurriculum
import com.example.data.curriculum.JlptCurriculum
import com.example.data.model.ExamAttempt
import com.example.data.model.StudyCard
import com.example.data.model.StudyTrack
import com.example.data.model.UserProfile
import com.example.ui.components.LevelBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.components.StatMetricCard
import com.example.ui.components.StudyActionBar
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ToriiVermilion
import java.util.Calendar

@Composable
fun HomeScreen(
    profile: UserProfile?,
    examAttempts: List<ExamAttempt>,
    studyCards: List<StudyCard>,
    onSelectTrack: (StudyTrack) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkVocab: (japanese: String, reading: String, meaning: String, category: String, level: String, note: String) -> Unit,
    onOpenLearnTab: (Int) -> Unit,
    onOpenExamTab: () -> Unit,
    onOpenGamesTab: () -> Unit
) {
    val activeTrack = StudyTrack.fromCode(profile?.targetTrack ?: StudyTrack.JFT_BASIC.code)
    val completedLessons = profile?.completedLessonIds.orEmpty()
    val totalRoadmapModules = 14
    val roadmapProgress = (completedLessons.size.toFloat() / totalRoadmapModules).coerceIn(0f, 1f)
    val progressPercent = (roadmapProgress * 100).toInt()
    var showTrackPicker by remember { mutableStateOf(false) }

    val dailyVocab = remember {
        val pool = JftSswCurriculum.jftModules.flatMap { it.keyExpressions } + JlptCurriculum.vocabList
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % pool.size
        pool[dayIndex]
    }
    val isDailyBookmarked = studyCards.any { it.japanese == dailyVocab.japanese }

    val activeLearnTab = when (activeTrack) {
        StudyTrack.JFT_BASIC -> 2
        StudyTrack.SSW -> 3
        else -> 1
    }

    if (showTrackPicker) {
        AlertDialog(
            onDismissRequest = { showTrackPicker = false },
            title = { Text("Pilih Target Belajar") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    StudyTrack.entries.forEach { track ->
                        val selected = track == activeTrack
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onSelectTrack(track)
                                    showTrackPicker = false
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp)
                                .testTag("track_chip_${track.code.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onSelectTrack(track)
                                    showTrackPicker = false
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = track.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTrackPicker = false }) { Text("Tutup") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // 1. Sketchbook Greeting & Target Track Selector
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Catatan belajar hari ini,",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = profile?.displayName?.split(" ")?.firstOrNull() ?: "Pelajar Nihongo",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = { showTrackPicker = true },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("open_track_picker_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = activeTrack.label,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        // 2. Graphite Pencil Sketch Hero Card
        item {
            val surfaceColor = MaterialTheme.colorScheme.surface
            SketchCard(
                cornerRadius = 16.dp,
                shadowOffset = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sketch_hero_dojo_1796442549568),
                        contentDescription = "Sketsa pensil Gunung Fuji dan Torii",
                        contentScale = ContentScale.Crop,
                        alpha = 0.42f,
                        modifier = Modifier.matchParentSize()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to surfaceColor,
                                    0.54f to surfaceColor.copy(alpha = 0.92f),
                                    1.0f to surfaceColor.copy(alpha = 0.14f)
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LevelBadge(
                                text = activeTrack.label,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "$progressPercent% selesai",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth(0.75f)) {
                            Text(
                                text = "Fokus Jalur Otodidak",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = activeTrack.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LinearProgressIndicator(
                            progress = { roadmapProgress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth(0.70f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )

                        Button(
                            onClick = { onOpenLearnTab(activeLearnTab) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("hero_continue_learn")
                        ) {
                            Text("Lanjutkan Materi", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. 3-Metric Graphite Sketch Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    icon = Icons.Outlined.Bolt,
                    value = "${profile?.totalXp ?: 0}",
                    label = "Total XP",
                    accentColor = KintsugiGold,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    icon = Icons.Outlined.LocalFireDepartment,
                    value = "${profile?.streakDays ?: 1} hr",
                    label = "Streak",
                    accentColor = ToriiVermilion,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    icon = Icons.Outlined.CheckCircle,
                    value = "${completedLessons.size}/$totalRoadmapModules",
                    label = "Modul",
                    accentColor = MatchaGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Symmetric 2x3 Sketch Quick Access Grid
        item {
            SectionHeader(
                title = "Akses Cepat",
                subtitle = "Pilih langsung modul atau latihan harian"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SketchQuickCard(
                        icon = Icons.Outlined.Translate,
                        badge = "01",
                        title = "Huruf Kana",
                        subtitle = "Hiragana & Katakana",
                        onClick = { onOpenLearnTab(0) },
                        testTagName = "home_quick_kana",
                        modifier = Modifier.weight(1f)
                    )
                    SketchQuickCard(
                        icon = Icons.Outlined.School,
                        badge = "02",
                        title = "JLPT N5–N1",
                        subtitle = "Kanji, Kotoba, Bunpou",
                        onClick = { onOpenLearnTab(1) },
                        testTagName = "home_quick_jlpt",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SketchQuickCard(
                        icon = Icons.Outlined.MenuBook,
                        badge = "03",
                        title = "JFT-Basic A2",
                        subtitle = "4 Modul Irodori",
                        onClick = { onOpenLearnTab(2) },
                        testTagName = "home_quick_jft",
                        modifier = Modifier.weight(1f)
                    )
                    SketchQuickCard(
                        icon = Icons.Outlined.WorkOutline,
                        badge = "04",
                        title = "SSW Kerja",
                        subtitle = "5 Bidang Tokutei Ginou",
                        onClick = { onOpenLearnTab(3) },
                        testTagName = "home_quick_ssw",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SketchQuickCard(
                        icon = Icons.Outlined.Assignment,
                        badge = "CBT",
                        title = "Simulasi Ujian",
                        subtitle = "JFT, SSW & JLPT",
                        onClick = onOpenExamTab,
                        testTagName = "home_quick_exam",
                        modifier = Modifier.weight(1f)
                    )
                    SketchQuickCard(
                        icon = Icons.Outlined.SportsEsports,
                        badge = "SRS",
                        title = "Game & Kartu",
                        subtitle = "5 Kuis • ${studyCards.size} Kartu",
                        onClick = onOpenGamesTab,
                        testTagName = "home_quick_games",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Sketchbook Kotoba Hari Ini Card
        item {
            SectionHeader(title = "Kotoba Hari Ini")
            Spacer(modifier = Modifier.height(10.dp))
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LevelBadge(text = dailyVocab.level)
                        Text(
                            text = dailyVocab.romaji,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = dailyVocab.japanese,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${dailyVocab.reading}  —  ${dailyVocab.meaningId}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSpeakJapanese(dailyVocab.exampleSentenceJp, false) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = dailyVocab.exampleSentenceJp,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = dailyVocab.exampleSentenceId,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    StudyActionBar(
                        japaneseText = dailyVocab.japanese,
                        isBookmarked = isDailyBookmarked,
                        onSpeak = onSpeakJapanese,
                        onBookmark = {
                            onBookmarkVocab(
                                dailyVocab.japanese,
                                "${dailyVocab.reading} (${dailyVocab.romaji})",
                                dailyVocab.meaningId,
                                dailyVocab.category,
                                dailyVocab.level,
                                dailyVocab.exampleSentenceJp
                            )
                        },
                        tagPrefix = "daily_vocab"
                    )
                }
            }
        }

        // 6. Sketchbook Roadmap Card
        item {
            SectionHeader(
                title = "Tahapan Belajar",
                subtitle = "Urutan terstruktur untuk belajar mandiri"
            )
            Spacer(modifier = Modifier.height(10.dp))

            val roadmapSteps = listOf(
                RoadmapStep("01", "Kana Master", "46 Hiragana, 46 Katakana, Dakuten & Yoon", "kana_seion" in completedLessons, 0),
                RoadmapStep("02", "Fondasi JLPT N5–N4", "Kanji dasar, kosakata harian & pola kalimat", "jlpt_n5_core" in completedLessons, 1),
                RoadmapStep("03", "JFT-Basic A2", "Moji-Goi, Kaiwa, Choukai & Dokkai", "jft_mod_1" in completedLessons, 2),
                RoadmapStep("04", "SSW Tokutei Ginou", "Kaigo, Restoran, Pertanian, Pabrik & Hotel", "ssw_kaigo" in completedLessons, 3),
                RoadmapStep("05", "JLPT N3–N1", "Menengah, bisnis & akademik tingkat lanjut", "jlpt_n3_core" in completedLessons, 1)
            )

            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                roadmapSteps.forEachIndexed { idx, step ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenLearnTab(step.learnTabIndex) }
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                            .testTag("roadmap_step_${step.number}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (step.completed) MatchaGreen else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (step.completed) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "Selesai",
                                        tint = Color.White,
                                        modifier = Modifier.size(17.dp)
                                    )
                                } else {
                                    Text(
                                        text = step.number,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = step.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Buka materi",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (idx < roadmapSteps.lastIndex) {
                        SketchDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }
            }
        }

        // 7. Latest Exam Summary
        if (examAttempts.isNotEmpty()) {
            item {
                val latest = examAttempts.first()
                SectionHeader(
                    title = "Simulasi Terakhir",
                    trailing = {
                        TextButton(onClick = onOpenExamTab) {
                            Text("Semua")
                        }
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                SketchCard(
                    cornerRadius = 14.dp,
                    shadowOffset = 3.dp,
                    onClick = onOpenExamTab,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = latest.examTitle,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Benar ${latest.correctCount}/${latest.totalQuestions} soal",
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
                                text = "${latest.score}/${latest.maxScore}",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                                color = if (latest.passed) MatchaGreen else ToriiVermilion
                            )
                            LevelBadge(
                                text = if (latest.passed) "LULUS" else "ULANG",
                                containerColor = if (latest.passed) MatchaGreen.copy(alpha = 0.16f) else ToriiVermilion.copy(alpha = 0.16f),
                                contentColor = if (latest.passed) MatchaGreen else ToriiVermilion
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class RoadmapStep(
    val number: String,
    val title: String,
    val subtitle: String,
    val completed: Boolean,
    val learnTabIndex: Int
)

@Composable
private fun SketchQuickCard(
    icon: ImageVector,
    badge: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    SketchCard(
        cornerRadius = 13.dp,
        shadowOffset = 2.5.dp,
        onClick = onClick,
        modifier = modifier.testTag(testTagName)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
