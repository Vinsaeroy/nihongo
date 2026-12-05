package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.StudyTrack
import com.example.ui.components.EmptyDojoCard
import com.example.ui.components.LevelBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SumiIndigo
import com.example.ui.theme.ToriiVermilion
import java.text.SimpleDateFormat
import java.util.Locale

private val JAPANESE_CHAR_REGEX = Regex("[\\u3040-\\u309F\\u30A0-\\u30FF\\u4E00-\\u9FFF]")

@Composable
fun CommunityScreen(
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    currentUserId: String,
    isSuperAdmin: Boolean,
    isMuted: Boolean,
    isOfflineMode: Boolean,
    messages: List<CommunityMessage>,
    announcements: List<CommunityAnnouncement>,
    leaderboard: List<LeaderboardEntry>,
    onSendMessage: (CommunityChannel, String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onOpenSuperadmin: () -> Unit
) {
    val safeTab = selectedTabIndex.coerceIn(0, 1)

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = safeTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface
        ) {
            Tab(
                selected = safeTab == 0,
                onClick = { onSelectTab(0) },
                text = { Text("Chat Komunitas", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = {
                    Icon(
                        imageVector = if (safeTab == 0) Icons.Filled.Forum else Icons.Outlined.Forum,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("community_tab_chat")
            )
            Tab(
                selected = safeTab == 1,
                onClick = { onSelectTab(1) },
                text = { Text("Top Player", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                icon = {
                    Icon(
                        imageVector = if (safeTab == 1) Icons.Filled.EmojiEvents else Icons.Outlined.EmojiEvents,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                modifier = Modifier.testTag("community_tab_leaderboard")
            )
        }
        SketchDivider()

        when (safeTab) {
            0 -> CommunityChatTab(
                currentUserId = currentUserId,
                isSuperAdmin = isSuperAdmin,
                isMuted = isMuted,
                isOfflineMode = isOfflineMode,
                messages = messages,
                announcements = announcements.filter { it.active },
                onSendMessage = onSendMessage,
                onDeleteMessage = onDeleteMessage,
                onSpeakJapanese = onSpeakJapanese,
                onOpenSuperadmin = onOpenSuperadmin
            )

            else -> TopPlayerLeaderboardTab(
                currentUserId = currentUserId,
                isOfflineMode = isOfflineMode,
                leaderboard = leaderboard
            )
        }
    }
}

@Composable
private fun CommunityChatTab(
    currentUserId: String,
    isSuperAdmin: Boolean,
    isMuted: Boolean,
    isOfflineMode: Boolean,
    messages: List<CommunityMessage>,
    announcements: List<CommunityAnnouncement>,
    onSendMessage: (CommunityChannel, String) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onOpenSuperadmin: () -> Unit
) {
    var selectedChannelIndex by rememberSaveable { mutableIntStateOf(0) }
    val selectedChannel = CommunityChannel.entries[selectedChannelIndex.coerceIn(0, CommunityChannel.entries.lastIndex)]
    var messageDraft by rememberSaveable { mutableStateOf("") }

    val channelMessages = remember(messages, selectedChannel) {
        messages.filter { it.channel == selectedChannel.code }
    }
    val timeFormatter = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.forLanguageTag("id-ID")) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Optional Offline info + Superadmin quick button
        if (isOfflineMode || isSuperAdmin) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isOfflineMode) {
                        "Mode Offline: chat tersimpan di perangkat."
                    } else {
                        "Ruang diskusi pelajar Nihongo Dojo"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                if (isSuperAdmin) {
                    TextButton(
                        onClick = onOpenSuperadmin,
                        modifier = Modifier.testTag("community_open_superadmin")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Moderasi", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Pinned Active Announcements from Superadmin
        if (announcements.isNotEmpty()) {
            val latestAnnouncement = announcements.first()
            SketchCard(
                cornerRadius = 12.dp,
                shadowOffset = 2.dp,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = "Pengumuman",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LevelBadge(text = "PENGUMUMAN")
                            Text(
                                text = latestAnnouncement.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = latestAnnouncement.body,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Channel Selector Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(CommunityChannel.entries) { idx, channel ->
                val count = messages.count { it.channel == channel.code }
                FilterChip(
                    selected = idx == selectedChannelIndex,
                    onClick = { selectedChannelIndex = idx },
                    label = {
                        Text(
                            text = if (count > 0) "${channel.label} ($count)" else channel.label,
                            style = MaterialTheme.typography.labelMedium
                        )
                    },
                    modifier = Modifier.testTag("channel_chip_${channel.code.lowercase()}")
                )
            }
        }

        // Chat Messages Stream (reverseLayout = true so newest is anchored at bottom above composer)
        Box(modifier = Modifier.weight(1f)) {
            if (channelMessages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyDojoCard(
                        icon = Icons.Outlined.Forum,
                        title = "Belum ada obrolan di ${selectedChannel.label}",
                        body = "Mulai percakapan dengan sesama pelajar! Anda bisa menyapa dengan おはようございます atau bertanya kisi-kisi JFT/JLPT."
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("community_chat_list"),
                    reverseLayout = true,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(channelMessages, key = { it.id.ifBlank { "${it.authorId}_${it.text.hashCode()}" } }) { msg ->
                        val isOwn = msg.authorId == currentUserId
                        val canDelete = isOwn || isSuperAdmin
                        val hasJapanese = JAPANESE_CHAR_REGEX.containsMatchIn(msg.text)
                        val timeText = msg.createdAt?.toDate()?.let { timeFormatter.format(it) } ?: "Baru saja"

                        SketchCard(
                            cornerRadius = 12.dp,
                            shadowOffset = 2.dp,
                            containerColor = if (isOwn) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = if (isOwn) "${msg.authorName} (Anda)" else msg.authorName,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        LevelBadge(text = "Lv.${msg.authorLevel}")
                                        if (msg.authorRole == "SUPERADMIN") {
                                            LevelBadge(
                                                text = "ADMIN",
                                                containerColor = KintsugiGold.copy(alpha = 0.25f),
                                                contentColor = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                    Text(
                                        text = timeText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                if (hasJapanese || canDelete) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (hasJapanese) {
                                            IconButton(
                                                onClick = { onSpeakJapanese(msg.text, false) },
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .testTag("speak_msg_${msg.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = "Dengar pelafalan pesan Jepang",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        if (canDelete) {
                                            IconButton(
                                                onClick = { onDeleteMessage(msg.id) },
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .testTag("delete_msg_${msg.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = "Hapus pesan",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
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

        // Message Composer Bar
        SketchDivider()
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isMuted) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VolumeOff,
                        contentDescription = null,
                        tint = ToriiVermilion
                    )
                    Text(
                        text = "Akun Anda sedang dibisukan oleh Superadmin. Anda tetap bisa membaca obrolan komunitas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ToriiVermilion
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = messageDraft,
                        onValueChange = { if (it.length <= 500) messageDraft = it },
                        placeholder = {
                            Text(
                                text = "Kirim pesan ke ${selectedChannel.label}...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("community_message_input")
                    )
                    FilledIconButton(
                        onClick = {
                            val trimmed = messageDraft.trim()
                            if (trimmed.isNotEmpty()) {
                                onSendMessage(selectedChannel, trimmed)
                                messageDraft = ""
                            }
                        },
                        enabled = messageDraft.trim().isNotEmpty(),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .testTag("community_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Kirim pesan"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopPlayerLeaderboardTab(
    currentUserId: String,
    isOfflineMode: Boolean,
    leaderboard: List<LeaderboardEntry>
) {
    var sortByQuizPoints by rememberSaveable { mutableStateOf(false) }

    val sortedPlayers = remember(leaderboard, sortByQuizPoints) {
        if (sortByQuizPoints) {
            leaderboard.sortedWith(
                compareByDescending<LeaderboardEntry> { it.bestQuizScore }
                    .thenByDescending { it.totalXp }
            )
        } else {
            leaderboard.sortedWith(
                compareByDescending<LeaderboardEntry> { it.totalXp }
                    .thenByDescending { it.bestQuizScore }
            )
        }
    }
    val myRankIdx = remember(sortedPlayers, currentUserId) {
        sortedPlayers.indexOfFirst { it.userId == currentUserId }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("leaderboard_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Top Player Nihongo Dojo",
                subtitle = "Peringkat pelajar berdasarkan XP, Level & Point Kuis Tertinggi"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !sortByQuizPoints,
                    onClick = { sortByQuizPoints = false },
                    label = { Text("Top XP & Level") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("leaderboard_sort_xp")
                )
                FilterChip(
                    selected = sortByQuizPoints,
                    onClick = { sortByQuizPoints = true },
                    label = { Text("Point Kuis Tertinggi") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.SportsEsports,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("leaderboard_sort_points")
                )
            }
        }

        if (isOfflineMode) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Mode Offline: menampilkan skor perangkat Anda. Login dengan Google pada versi Cloud untuk bersaing dengan pelajar lain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        if (sortedPlayers.isEmpty()) {
            item {
                EmptyDojoCard(
                    icon = Icons.Outlined.EmojiEvents,
                    title = "Belum ada data peringkat",
                    body = "Selesaikan materi, kuis, atau simulasi ujian untuk mulai mengumpulkan XP dan masuk daftar Top Player!"
                )
            }
        } else {
            // Current user quick standing summary
            if (myRankIdx >= 0) {
                val me = sortedPlayers[myRankIdx]
                val myLevel = DojoRankSystem.levelForXp(me.totalXp)
                item {
                    SketchCard(
                        cornerRadius = 12.dp,
                        shadowOffset = 2.5.dp,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Posisi Anda Saat Ini: #${myRankIdx + 1}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Lv.$myLevel (${DojoRankSystem.rankTitle(myLevel)}) • ${me.totalXp} XP • Best ${me.bestQuizScore} pts",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            LevelBadge(
                                text = "#${myRankIdx + 1}/${sortedPlayers.size}",
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Top 3 Podium Cards
            val topThree = sortedPlayers.take(3)
            itemsIndexed(topThree, key = { _, e -> "top_${e.userId}" }) { idx, entry ->
                val rank = idx + 1
                val isMe = entry.userId == currentUserId
                val entryLevel = DojoRankSystem.levelForXp(entry.totalXp)
                val accentColor = when (rank) {
                    1 -> KintsugiGold
                    2 -> SumiIndigo
                    else -> ToriiVermilion
                }
                val medalLabel = when (rank) {
                    1 -> "JUARA #1"
                    2 -> "JUARA #2"
                    else -> "JUARA #3"
                }

                SketchCard(
                    cornerRadius = 14.dp,
                    shadowOffset = 3.dp,
                    containerColor = if (rank == 1) {
                        KintsugiGold.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("leaderboard_top_$rank")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = accentColor.copy(alpha = 0.2f),
                                border = BorderStroke(1.3.dp, accentColor),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (rank == 1) Icons.Filled.EmojiEvents else Icons.Filled.MilitaryTech,
                                        contentDescription = medalLabel,
                                        tint = accentColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    LevelBadge(
                                        text = medalLabel,
                                        containerColor = accentColor.copy(alpha = 0.18f),
                                        contentColor = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (isMe) {
                                        LevelBadge(
                                            text = "ANDA",
                                            containerColor = MatchaGreen.copy(alpha = 0.2f),
                                            contentColor = MatchaGreen
                                        )
                                    }
                                    if (entry.role == "SUPERADMIN") {
                                        LevelBadge(text = "ADMIN")
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = entry.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Lv.$entryLevel • ${DojoRankSystem.rankTitle(entryLevel)} • ${StudyTrack.fromCode(entry.targetTrack).label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        SketchDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            PlayerMiniStat(
                                icon = Icons.Outlined.Bolt,
                                label = "Total XP",
                                value = "${entry.totalXp} XP",
                                highlighted = !sortByQuizPoints
                            )
                            PlayerMiniStat(
                                icon = Icons.Outlined.SportsEsports,
                                label = "Point Tertinggi",
                                value = "${entry.bestQuizScore} pts",
                                highlighted = sortByQuizPoints
                            )
                            PlayerMiniStat(
                                icon = Icons.Outlined.LocalFireDepartment,
                                label = "Streak",
                                value = "${entry.streakDays} hr",
                                highlighted = false
                            )
                        }
                    }
                }
            }

            // Remaining Ranked Players (#4+)
            val restPlayers = sortedPlayers.drop(3)
            if (restPlayers.isNotEmpty()) {
                item {
                    SectionHeader(title = "Peringkat Lainnya")
                }
                itemsIndexed(restPlayers, key = { _, e -> "rank_${e.userId}" }) { idx, entry ->
                    val rank = idx + 4
                    val isMe = entry.userId == currentUserId
                    val entryLevel = DojoRankSystem.levelForXp(entry.totalXp)

                    SketchCard(
                        cornerRadius = 12.dp,
                        shadowOffset = 2.dp,
                        containerColor = if (isMe) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "#$rank",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = MonoFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.width(42.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = entry.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (isMe) {
                                        LevelBadge(
                                            text = "ANDA",
                                            containerColor = MatchaGreen.copy(alpha = 0.2f),
                                            contentColor = MatchaGreen
                                        )
                                    }
                                }
                                Text(
                                    text = "Lv.$entryLevel • ${entry.completedCount} modul • ${entry.streakDays} hr",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (sortByQuizPoints) "${entry.bestQuizScore} pts" else "${entry.totalXp} XP",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (sortByQuizPoints) "${entry.totalXp} XP" else "${entry.bestQuizScore} pts",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerMiniStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    highlighted: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Column {
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
