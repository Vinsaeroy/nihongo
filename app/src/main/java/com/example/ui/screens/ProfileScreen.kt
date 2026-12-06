package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DojoRankSystem
import com.example.data.model.ExamAttempt
import com.example.data.model.GameScore
import com.example.data.model.LeaderboardEntry
import com.example.data.model.QuizGameMode
import com.example.data.model.StudyCard
import com.example.data.model.StudyTrack
import com.example.data.model.UserProfile
import com.example.ui.components.LevelBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SumiIndigo
import com.example.ui.theme.ToriiVermilion

@Composable
fun ProfileScreen(
    profile: UserProfile?,
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    isOfflineMode: Boolean,
    isSuperAdmin: Boolean,
    leaderboard: List<LeaderboardEntry>,
    examAttempts: List<ExamAttempt>,
    studyCards: List<StudyCard>,
    gameScores: List<GameScore>,
    onUpdateDisplayName: (String) -> Unit,
    onSelectTrack: (StudyTrack) -> Unit,
    onOpenSuperadmin: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    onReconcileXp: () -> Unit = {},
    onSignOut: (() -> Unit)?,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val displayName = profile?.displayName?.takeIf { it.isNotBlank() } ?: userDisplayName
    val totalXp = profile?.totalXp ?: 0L
    val level = DojoRankSystem.levelForXp(totalXp)
    val rankTitle = DojoRankSystem.rankTitle(level)
    val xpIntoLevel = DojoRankSystem.xpIntoLevel(totalXp)
    val xpToNext = DojoRankSystem.xpToNextLevel(totalXp)
    val levelProgress = DojoRankSystem.levelProgress(totalXp)
    val streakDays = profile?.streakDays ?: 1L
    val bestQuizScore = maxOf(
        profile?.bestQuizScore ?: 0L,
        gameScores.maxOfOrNull { it.score } ?: 0L
    )
    val completedCount = profile?.completedLessonIds?.distinct()?.size ?: 0
    val pureEarnedXp = remember(completedCount, examAttempts, gameScores) {
        DojoRankSystem.calculatePureEarnedXp(completedCount, examAttempts, gameScores)
    }
    val passedExams = examAttempts.count { it.passed }
    val masteredCards = studyCards.count { it.mastered }
    val activeTrack = StudyTrack.fromCode(profile?.targetTrack ?: StudyTrack.JFT_BASIC.code)
    val isMuted = profile?.muted == true

    val rankedPlayers = remember(leaderboard) {
        leaderboard.sortedWith(
            compareByDescending<LeaderboardEntry> { it.totalXp }
                .thenByDescending { it.bestQuizScore }
                .thenByDescending { it.completedCount }
                .thenBy { it.userId }
        )
    }
    val myRankIndex = remember(rankedPlayers, currentUserId) {
        rankedPlayers.indexOfFirst { it.userId == currentUserId }
    }

    val initials = remember(displayName) {
        displayName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "ND" }
    }

    var showEditNameDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(displayName) { mutableStateOf(displayName) }

    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Ubah Nama Profil") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Nama ini akan tampil di profil, chat komunitas, dan papan peringkat Top Player.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { if (it.length <= 60) nameDraft = it },
                        label = { Text("Nama Tampilan") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_edit_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val cleaned = nameDraft.trim()
                        if (cleaned.isNotEmpty()) {
                            onUpdateDisplayName(cleaned)
                            showEditNameDialog = false
                        }
                    },
                    enabled = nameDraft.trim().isNotEmpty(),
                    modifier = Modifier.testTag("profile_save_name_button")
                ) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Sub-screen header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("profile_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali ke halaman utama"
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Profil Pelajar",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "XP, level, peringkat & statistik belajar",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LevelBadge(
                    text = "Lv.$level",
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        // 2. Hero Identity & XP Level Progress Card
        item {
            SketchCard(
                cornerRadius = 16.dp,
                shadowOffset = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.6.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.size(62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                IconButton(
                                    onClick = {
                                        nameDraft = displayName
                                        showEditNameDialog = true
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("profile_edit_name_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = "Ubah nama profil",
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                            if (userEmail.isNotBlank()) {
                                Text(
                                    text = userEmail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                LevelBadge(
                                    text = if (isSuperAdmin) "SUPERADMIN" else "PELAJAR",
                                    containerColor = if (isSuperAdmin) {
                                        KintsugiGold.copy(alpha = 0.22f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    },
                                    contentColor = if (isSuperAdmin) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                if (isMuted) {
                                    LevelBadge(
                                        text = "CHAT DIBISUKAN",
                                        containerColor = ToriiVermilion.copy(alpha = 0.18f),
                                        contentColor = ToriiVermilion
                                    )
                                }
                                LevelBadge(
                                    text = "AKUN GOOGLE",
                                    containerColor = MatchaGreen.copy(alpha = 0.16f),
                                    contentColor = MatchaGreen
                                )
                            }
                        }
                    }

                    SketchDivider()

                    // Level & XP Progress bar
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Level $level  •  $rankTitle",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$xpIntoLevel / ${DojoRankSystem.XP_PER_LEVEL} XP",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        LinearProgressIndicator(
                            progress = { levelProgress },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(
                            text = "Total $totalXp XP terkumpul • Butuh $xpToNext XP lagi menuju Level ${level + 1}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (totalXp != pureEarnedXp) {
                            OutlinedButton(
                                onClick = onReconcileXp,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_reconcile_xp_button")
                            ) {
                                Text(
                                    text = "Sinkronkan XP Sesuai Progres Murni ($pureEarnedXp XP)",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }

                    // Current Leaderboard Rank strip
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onOpenLeaderboard)
                            .testTag("profile_leaderboard_strip")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.EmojiEvents,
                                contentDescription = "Peringkat Top Player",
                                tint = KintsugiGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (myRankIndex >= 0) {
                                        "Peringkat #${myRankIndex + 1} dari ${rankedPlayers.size} Pelajar"
                                    } else {
                                        "Papan Peringkat Top Player"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Lihat top XP, level, dan point kuis tertinggi",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Superadmin Quick Access Card (only for verified Superadmin)
        if (isSuperAdmin) {
            item {
                SketchCard(
                    cornerRadius = 14.dp,
                    shadowOffset = 3.dp,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Dashboard Superadmin",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Kelola pengumuman komunitas, moderasi chat, bonus XP, status bisu & role admin.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Button(
                            onClick = onOpenSuperadmin,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_superadmin_dashboard")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buka Dashboard Superadmin")
                        }
                    }
                }
            }
        }

        // 4. Stats 2x3 Metric Grid
        item {
            SectionHeader(
                title = "Statistik & Pencapaian",
                subtitle = "Ringkasan poin, kuis, ujian & hafalan"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricCard(
                        icon = Icons.Outlined.Bolt,
                        value = "$totalXp",
                        label = "Total XP",
                        accentColor = KintsugiGold,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        icon = Icons.Outlined.SportsEsports,
                        value = "$bestQuizScore",
                        label = "Point Kuis Tertinggi",
                        accentColor = SumiIndigo,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricCard(
                        icon = Icons.Outlined.LocalFireDepartment,
                        value = "$streakDays hari",
                        label = "Streak Harian",
                        accentColor = ToriiVermilion,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        icon = Icons.Outlined.CheckCircle,
                        value = "$completedCount/14",
                        label = "Modul Selesai",
                        accentColor = MatchaGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricCard(
                        icon = Icons.Outlined.AssignmentTurnedIn,
                        value = "$passedExams/${examAttempts.size}",
                        label = "Ujian Lulus",
                        accentColor = MatchaGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricCard(
                        icon = Icons.Outlined.Style,
                        value = "$masteredCards/${studyCards.size}",
                        label = "Flashcard Hafal",
                        accentColor = KintsugiGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Target Jalur Belajar Selector
        item {
            SectionHeader(
                title = "Target Jalur Belajar",
                subtitle = "Sesuaikan fokus kurikulum otodidak Anda"
            )
            Spacer(modifier = Modifier.height(10.dp))
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    StudyTrack.entries.forEachIndexed { idx, track ->
                        val selected = track == activeTrack
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectTrack(track) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("profile_track_${track.code.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { onSelectTrack(track) }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = track.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                                Text(
                                    text = track.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (idx < StudyTrack.entries.lastIndex) {
                            SketchDivider(modifier = Modifier.padding(horizontal = 14.dp))
                        }
                    }
                }
            }
        }

        // 6. Recent Scores & Exams Summary
        if (examAttempts.isNotEmpty() || gameScores.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Riwayat Terbaru",
                    subtitle = "Catatan simulasi ujian dan kuis terakhir"
                )
                Spacer(modifier = Modifier.height(10.dp))
                SketchCard(
                    cornerRadius = 14.dp,
                    shadowOffset = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        examAttempts.take(3).forEach { attempt ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = attempt.examTitle.ifBlank { attempt.examType },
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Ujian • Benar ${attempt.correctCount}/${attempt.totalQuestions}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LevelBadge(
                                    text = "${attempt.score}/${attempt.maxScore}",
                                    containerColor = if (attempt.passed) MatchaGreen.copy(alpha = 0.16f) else ToriiVermilion.copy(alpha = 0.16f),
                                    contentColor = if (attempt.passed) MatchaGreen else ToriiVermilion
                                )
                            }
                        }
                        if (examAttempts.isNotEmpty() && gameScores.isNotEmpty()) {
                            SketchDivider()
                        }
                        gameScores.take(3).forEach { gs ->
                            val modeLabel = QuizGameMode.entries.firstOrNull { it.code == gs.gameMode }?.title
                                ?: gs.gameMode
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = modeLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Kuis • Akurasi ${gs.accuracyPercent}% • Combo ${gs.maxCombo}x",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LevelBadge(
                                    text = "${gs.score} pts (+${gs.xpEarned} XP)",
                                    containerColor = KintsugiGold.copy(alpha = 0.16f),
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Sign Out from Google Account
        item {
            if (onSignOut != null) {
                OutlinedButton(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_sign_out_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Keluar dari Akun Google")
                }
            }
        }
    }
}
