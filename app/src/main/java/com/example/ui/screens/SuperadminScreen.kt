package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.CommunityAnnouncement
import com.example.data.model.CommunityChannel
import com.example.data.model.CommunityMessage
import com.example.data.model.DojoRankSystem
import com.example.data.model.LeaderboardEntry
import com.example.ui.components.EmptyDojoCard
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
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun SuperadminScreen(
    currentUserId: String,
    isSuperAdmin: Boolean,
    isBootstrappedOwner: Boolean,
    isOfflineMode: Boolean,
    leaderboard: List<LeaderboardEntry>,
    messages: List<CommunityMessage>,
    announcements: List<CommunityAnnouncement>,
    onCreateAnnouncement: (title: String, body: String) -> Unit,
    onToggleAnnouncementActive: (announcementId: String, active: Boolean) -> Unit,
    onDeleteAnnouncement: (announcementId: String) -> Unit,
    onDeleteMessage: (messageId: String) -> Unit,
    onModerateUser: (target: LeaderboardEntry, muted: Boolean, bonusXpDelta: Long) -> Unit,
    onSetUserAdminRole: (target: LeaderboardEntry, promote: Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    if (!isSuperAdmin || isOfflineMode) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EmptyDojoCard(
                icon = Icons.Filled.Lock,
                title = "Akses Terbatas Superadmin",
                body = "Halaman ini hanya dapat diakses oleh akun Superadmin Nihongo Dojo yang terverifikasi.",
                action = {
                    Button(onClick = onBack) {
                        Text("Kembali")
                    }
                }
            )
        }
        return
    }

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var titleDraft by rememberSaveable { mutableStateOf("") }
    var bodyDraft by rememberSaveable { mutableStateOf("") }

    val totalUsers = leaderboard.size
    val totalCommunityXp = remember(leaderboard) { leaderboard.sumOf { it.totalXp } }
    val activeAnnouncementsCount = remember(announcements) { announcements.count { it.active } }
    val sortedUsers = remember(leaderboard) {
        leaderboard.sortedByDescending { it.totalXp }
    }
    val timeFormatter = remember { SimpleDateFormat("dd MMM HH:mm", Locale.forLanguageTag("id-ID")) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("superadmin_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Dashboard Superadmin",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Kontrol penuh komunitas & pengguna",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LevelBadge(
                text = "SUPERADMIN",
                containerColor = KintsugiGold.copy(alpha = 0.25f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Pengumuman", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("superadmin_tab_announcements")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Moderasi Chat", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("superadmin_tab_chat")
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("Kelola User", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("superadmin_tab_users")
            )
        }
        SketchDivider()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("superadmin_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Platform KPI Summary 2x2 Grid
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricCard(
                            icon = Icons.Outlined.Group,
                            value = "$totalUsers",
                            label = "Total Pelajar",
                            accentColor = SumiIndigo,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricCard(
                            icon = Icons.Outlined.Bolt,
                            value = "$totalCommunityXp",
                            label = "Total XP Dojo",
                            accentColor = KintsugiGold,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMetricCard(
                            icon = Icons.Outlined.Forum,
                            value = "${messages.size}",
                            label = "Pesan Aktif",
                            accentColor = MatchaGreen,
                            modifier = Modifier.weight(1f)
                        )
                        StatMetricCard(
                            icon = Icons.Outlined.Campaign,
                            value = "$activeAnnouncementsCount/${announcements.size}",
                            label = "Pengumuman Aktif",
                            accentColor = ToriiVermilion,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            when (selectedTab) {
                // TAB 0: PENGUMUMAN KOMUNITAS
                0 -> {
                    item {
                        SectionHeader(
                            title = "Buat Pengumuman Baru",
                            subtitle = "Tampil langsung di bagian atas Chat Komunitas"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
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
                                OutlinedTextField(
                                    value = titleDraft,
                                    onValueChange = { if (it.length <= 100) titleDraft = it },
                                    label = { Text("Judul Pengumuman") },
                                    placeholder = { Text("Contoh: Jadwal Tryout JFT-Basic Minggu Ini") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("superadmin_announcement_title")
                                )
                                OutlinedTextField(
                                    value = bodyDraft,
                                    onValueChange = { if (it.length <= 400) bodyDraft = it },
                                    label = { Text("Isi Pengumuman") },
                                    placeholder = { Text("Tulis informasi penting untuk seluruh pelajar...") },
                                    minLines = 3,
                                    maxLines = 5,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("superadmin_announcement_body")
                                )
                                Button(
                                    onClick = {
                                        val cleanTitle = titleDraft.trim()
                                        val cleanBody = bodyDraft.trim()
                                        if (cleanTitle.isNotEmpty() && cleanBody.isNotEmpty()) {
                                            onCreateAnnouncement(cleanTitle, cleanBody)
                                            titleDraft = ""
                                            bodyDraft = ""
                                        }
                                    },
                                    enabled = titleDraft.trim().isNotEmpty() && bodyDraft.trim().isNotEmpty(),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("superadmin_publish_announcement")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Campaign,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Terbitkan Pengumuman")
                                }
                            }
                        }
                    }

                    item {
                        SectionHeader(title = "Daftar Pengumuman (${announcements.size})")
                    }

                    if (announcements.isEmpty()) {
                        item {
                            EmptyDojoCard(
                                icon = Icons.Outlined.Campaign,
                                title = "Belum ada pengumuman",
                                body = "Buat pengumuman pertama di atas untuk menyapa atau memberi info penting kepada pelajar."
                            )
                        }
                    } else {
                        items(announcements, key = { it.id.ifBlank { it.title } }) { ann ->
                            SketchCard(
                                cornerRadius = 12.dp,
                                shadowOffset = 2.dp,
                                modifier = Modifier.fillMaxWidth()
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
                                        LevelBadge(
                                            text = if (ann.active) "AKTIF" else "NONAKTIF",
                                            containerColor = if (ann.active) MatchaGreen.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = if (ann.active) MatchaGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Switch(
                                                checked = ann.active,
                                                onCheckedChange = { onToggleAnnouncementActive(ann.id, it) },
                                                modifier = Modifier.testTag("toggle_ann_${ann.id}")
                                            )
                                            IconButton(
                                                onClick = { onDeleteAnnouncement(ann.id) },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("delete_ann_${ann.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = "Hapus pengumuman",
                                                    tint = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = ann.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = ann.body,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                // TAB 1: MODERASI CHAT KOMUNITAS
                1 -> {
                    item {
                        SectionHeader(
                            title = "Moderasi Pesan Komunitas",
                            subtitle = "Pantau dan hapus pesan yang melanggar aturan di semua channel"
                        )
                    }
                    if (messages.isEmpty()) {
                        item {
                            EmptyDojoCard(
                                icon = Icons.Outlined.Forum,
                                title = "Belum ada pesan komunitas",
                                body = "Pesan dari seluruh channel komunitas akan tampil di sini untuk dimoderasi."
                            )
                        }
                    } else {
                        items(messages, key = { it.id.ifBlank { "${it.authorId}_${it.text.hashCode()}" } }) { msg ->
                            val channelLabel = CommunityChannel.fromCode(msg.channel).label
                            val timeText = msg.createdAt?.toDate()?.let { timeFormatter.format(it) } ?: "Baru saja"

                            SketchCard(
                                cornerRadius = 12.dp,
                                shadowOffset = 2.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            LevelBadge(text = channelLabel)
                                            Text(
                                                text = "${msg.authorName} (Lv.${msg.authorLevel})",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = timeText,
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteMessage(msg.id) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("superadmin_delete_msg_${msg.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "Hapus pesan komunitas",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // TAB 2: KELOLA PENGGUNA
                else -> {
                    item {
                        SectionHeader(
                            title = "Manajemen Pengguna (${sortedUsers.size})",
                            subtitle = "Berikan bonus XP, bisukan chat, atau atur hak Superadmin"
                        )
                    }
                    if (sortedUsers.isEmpty()) {
                        item {
                            EmptyDojoCard(
                                icon = Icons.Outlined.Group,
                                title = "Belum ada pengguna terdaftar",
                                body = "Data pelajar yang aktif di papan peringkat akan tampil di sini."
                            )
                        }
                    } else {
                        items(sortedUsers, key = { it.userId }) { user ->
                            val isSelf = user.userId == currentUserId
                            val userLevel = DojoRankSystem.levelForXp(user.totalXp)
                            val isTargetAdmin = user.role == "SUPERADMIN"

                            SketchCard(
                                cornerRadius = 12.dp,
                                shadowOffset = 2.dp,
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
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = if (isSelf) "${user.displayName} (Anda)" else user.displayName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (isTargetAdmin) {
                                                    LevelBadge(
                                                        text = "ADMIN",
                                                        containerColor = KintsugiGold.copy(alpha = 0.25f),
                                                        contentColor = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "Lv.$userLevel • ${user.totalXp} XP • Best ${user.bestQuizScore} pts • ${user.completedCount} modul",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        LevelBadge(
                                            text = if (user.muted) "DIBISUKAN" else "AKTIF",
                                            containerColor = if (user.muted) ToriiVermilion.copy(alpha = 0.18f) else MatchaGreen.copy(alpha = 0.18f),
                                            contentColor = if (user.muted) ToriiVermilion else MatchaGreen
                                        )
                                    }

                                    if (!isSelf) {
                                        SketchDivider()

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilledTonalButton(
                                                onClick = { onModerateUser(user, user.muted, 100L) },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .testTag("superadmin_bonus_xp_${user.userId}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Bolt,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("+100 XP", style = MaterialTheme.typography.labelMedium)
                                            }

                                            OutlinedButton(
                                                onClick = { onModerateUser(user, !user.muted, 0L) },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(44.dp)
                                                    .testTag("superadmin_mute_${user.userId}")
                                            ) {
                                                Icon(
                                                    imageVector = if (user.muted) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = if (user.muted) "Aktifkan Chat" else "Bisukan",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    if (isBootstrappedOwner && !isSelf && !isOfflineMode) {
                                        OutlinedButton(
                                            onClick = { onSetUserAdminRole(user, !isTargetAdmin) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp)
                                                .testTag("superadmin_role_${user.userId}")
                                        ) {
                                            Icon(
                                                imageVector = if (isTargetAdmin) Icons.Outlined.Shield else Icons.Filled.AdminPanelSettings,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isTargetAdmin) "Cabut Hak Superadmin" else "Promosikan jadi Superadmin",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
