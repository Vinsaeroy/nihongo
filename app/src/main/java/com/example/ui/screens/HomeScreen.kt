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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.example.data.curriculum.JftSswCurriculum
import com.example.data.curriculum.JlptCurriculum
import com.example.data.model.ExamAttempt
import com.example.data.model.StudyCard
import com.example.data.model.StudyTrack
import com.example.data.model.UserProfile
import com.example.ui.components.AudioSpeakButtons
import com.example.ui.components.BookmarkFlashcardButton
import com.example.ui.components.LevelBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SumiIndigo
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

    // Deterministic Word of the Day from curated JFT + JLPT bank
    val dailyVocab = remember {
        val pool = JftSswCurriculum.jftModules.flatMap { it.keyExpressions } + JlptCurriculum.vocabList
        val dayIndex = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % pool.size
        pool[dayIndex]
    }
    val isDailyBookmarked = studyCards.any { it.japanese == dailyVocab.japanese }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Editorial Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(188.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_dojo_1796437394928),
                    contentDescription = "Banner Gunung Fuji Nihongo Dojo",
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
                                    SumiIndigo.copy(alpha = 0.65f),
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LevelBadge(
                            text = "TARGET: ${activeTrack.label}",
                            containerColor = ToriiVermilion,
                            contentColor = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "がんばろう、${profile?.displayName?.split(" ")?.firstOrNull() ?: "Sensei"}！",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = activeTrack.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { roadmapProgress },
                            color = KintsugiGold,
                            trackColor = Color.White.copy(alpha = 0.25f),
                            modifier = Modifier
                                .fillMaxWidth(0.68f)
                                .height(7.dp)
                                .clip(RoundedCornerShape(99.dp))
                        )
                    }
                }
            }
        }

        // Stats Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMetricCard(
                    icon = Icons.Filled.Bolt,
                    value = "${profile?.totalXp ?: 0}",
                    label = "Total XP",
                    accentColor = KintsugiGold,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    icon = Icons.Filled.LocalFireDepartment,
                    value = "${profile?.streakDays ?: 1}h",
                    label = "Streak",
                    accentColor = ToriiVermilion,
                    modifier = Modifier.weight(1f)
                )
                StatMetricCard(
                    icon = Icons.Filled.CheckCircle,
                    value = "${completedLessons.size}",
                    label = "Selesai",
                    accentColor = MatchaGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Target Track Switcher
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SectionHeader(
                    title = "Pilih Target Ujian Anda",
                    subtitle = "Sesuaikan fokus belajar otodidak (tersimpan otomatis)"
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(StudyTrack.entries) { track ->
                        val selected = track == activeTrack
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectTrack(track) },
                            label = { Text(track.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("track_chip_${track.code.lowercase()}")
                        )
                    }
                }
            }
        }

        // Daily Word with Japanese TTS Audio
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LevelBadge(
                                text = "KOTOBA HARIAN",
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            LevelBadge(text = dailyVocab.level)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AudioSpeakButtons(
                                japaneseText = dailyVocab.japanese,
                                onSpeak = onSpeakJapanese,
                                showSlowButton = true,
                                tagPrefix = "daily_vocab"
                            )
                            BookmarkFlashcardButton(
                                isSaved = isDailyBookmarked,
                                onClick = {
                                    onBookmarkVocab(
                                        dailyVocab.japanese,
                                        "${dailyVocab.reading} (${dailyVocab.romaji})",
                                        dailyVocab.meaningId,
                                        dailyVocab.category,
                                        dailyVocab.level,
                                        dailyVocab.exampleSentenceJp
                                    )
                                },
                                testTagName = "daily_vocab_bookmark"
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = dailyVocab.japanese,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${dailyVocab.reading}  •  ${dailyVocab.romaji}",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = dailyVocab.meaningId,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp),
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
                }
            }
        }

        // Quick Actions (Simulasi & Game)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionTile(
                    icon = Icons.Filled.Quiz,
                    title = "Simulasi Ujian",
                    subtitle = "JFT, SSW & JLPT N5–N1",
                    accent = ToriiVermilion,
                    onClick = onOpenExamTab,
                    testTagName = "home_quick_exam",
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    icon = Icons.Filled.SportsEsports,
                    title = "Game & Kartu",
                    subtitle = "5 Kuis + ${studyCards.size} Flashcard",
                    accent = MatchaGreen,
                    onClick = onOpenGamesTab,
                    testTagName = "home_quick_games",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Structured Otodidak Learning Roadmap
        item {
            SectionHeader(
                title = "Peta Belajar Otodidak",
                subtitle = "Ikuti tahapan dari huruf dasar hingga siap kerja di Jepang"
            )
        }

        val roadmapSteps = listOf(
            RoadmapStep("1", "Kana Master", "46 Hiragana, 46 Katakana, Dakuten & Yoon + Audio", "kana_seion" in completedLessons, 0),
            RoadmapStep("2", "Fondasi JLPT N5 & N4", "Kanji inti, 1.500 kosakata dasar & pola kalimat wajib", "jlpt_n5_core" in completedLessons, 1),
            RoadmapStep("3", "JFT-Basic A2 (Irodori)", "4 modul resmi: Moji-Goi, Kaiwa, Choukai & Dokkai", "jft_mod_1" in completedLessons, 2),
            RoadmapStep("4", "SSW / Tokutei Ginou", "Kaigo, Restoran, Pertanian, Pabrik K3 & Perhotelan", "ssw_kaigo" in completedLessons, 3),
            RoadmapStep("5", "JLPT N3 → N1 Mahir", "Tata bahasa menengah-bisnis, bacaan & audio cepat", "jlpt_n3_core" in completedLessons, 1)
        )

        items(roadmapSteps) { step ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (step.completed) MatchaGreen.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenLearnTab(step.learnTabIndex) }
                    .testTag("roadmap_step_${step.number}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (step.completed) MatchaGreen else MaterialTheme.colorScheme.primaryContainer
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (step.completed) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Selesai",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        } else {
                            Text(
                                text = step.number,
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = step.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Buka materi",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Latest Exam Attempt Preview
        if (examAttempts.isNotEmpty()) {
            item {
                val latest = examAttempts.first()
                SectionHeader(
                    title = "Simulasi Terakhir",
                    subtitle = "Tersimpan otomatis di Cloud"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenExamTab() }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = latest.examTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Benar ${latest.correctCount}/${latest.totalQuestions} soal",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${latest.score}/${latest.maxScore}",
                                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                color = if (latest.passed) MatchaGreen else ToriiVermilion
                            )
                            LevelBadge(
                                text = if (latest.passed) "LULUS" else "LATIHAN LAGI",
                                containerColor = if (latest.passed) MatchaGreen.copy(alpha = 0.14f) else ToriiVermilion.copy(alpha = 0.14f),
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
private fun QuickActionTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTagName),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
