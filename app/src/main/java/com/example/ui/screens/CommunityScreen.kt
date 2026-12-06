package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.example.util.ChatAttachmentHelper
import com.example.util.PendingAttachment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

private val JAPANESE_CHAR_REGEX = Regex("[\\u3040-\\u309F\\u30A0-\\u30FF\\u4E00-\\u9FFF]")

@Composable
fun CommunityScreen(
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    isSuperAdmin: Boolean,
    isMuted: Boolean,
    isOfflineMode: Boolean,
    messages: List<CommunityMessage>,
    announcements: List<CommunityAnnouncement>,
    leaderboard: List<LeaderboardEntry>,
    onSendMessage: (CommunityChannel, String, PendingAttachment?) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onOpenSuperadmin: () -> Unit,
    onRequireLogin: () -> Unit
) {
    // Wajib login akun Google untuk mengakses Komunitas & Top Player Global
    val isAuthenticatedCloudUser = !isOfflineMode && currentUserId.isNotBlank() && currentUserId != "local_user"
    if (!isAuthenticatedCloudUser) {
        CommunityLoginRequiredGate(onRequireLogin = onRequireLogin)
        return
    }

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
                userDisplayName = userDisplayName,
                userEmail = userEmail,
                isSuperAdmin = isSuperAdmin,
                isMuted = isMuted,
                messages = messages,
                announcements = announcements.filter { it.active },
                onSendMessage = onSendMessage,
                onDeleteMessage = onDeleteMessage,
                onSpeakJapanese = onSpeakJapanese,
                onOpenSuperadmin = onOpenSuperadmin
            )

            else -> TopPlayerLeaderboardTab(
                currentUserId = currentUserId,
                leaderboard = leaderboard
            )
        }
    }
}

@Composable
private fun CommunityLoginRequiredGate(
    onRequireLogin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        SketchCard(
            cornerRadius = 16.dp,
            shadowOffset = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .testTag("community_login_gate")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Login Diperlukan",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                LevelBadge(text = "WAJIB LOGIN KOMUNITAS")
                Text(
                    text = "Masuk Terlebih Dahulu untuk Komunitas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Chat antar pelajar, berbagi gambar/PDF/file materi, dan papan peringkat Top Player Global hanya tersedia untuk pengguna yang sudah masuk dengan akun Google.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onRequireLogin,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("community_login_gate_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Login,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ke Halaman Login",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}

@Composable
private fun CommunityChatTab(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    isSuperAdmin: Boolean,
    isMuted: Boolean,
    messages: List<CommunityMessage>,
    announcements: List<CommunityAnnouncement>,
    onSendMessage: (CommunityChannel, String, PendingAttachment?) -> Unit,
    onDeleteMessage: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onOpenSuperadmin: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedChannelIndex by rememberSaveable { mutableIntStateOf(0) }
    val selectedChannel = CommunityChannel.entries[selectedChannelIndex.coerceIn(0, CommunityChannel.entries.lastIndex)]
    var messageDraft by rememberSaveable { mutableStateOf("") }
    var pendingAttachment by remember { mutableStateOf<PendingAttachment?>(null) }
    var isProcessingAttachment by remember { mutableStateOf(false) }
    var previewImageMessage by remember { mutableStateOf<CommunityMessage?>(null) }

    // Zero-permission Photo Picker (Google Play compliant)
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isProcessingAttachment = true
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    ChatAttachmentHelper.readImageAttachment(context, uri)
                }
                isProcessingAttachment = false
                res.onSuccess { pendingAttachment = it }
                    .onFailure { err ->
                        Toast.makeText(context, err.message ?: "Gagal memuat gambar", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }

    // Zero-permission Document Picker (SAF) for PDF & study files
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            isProcessingAttachment = true
            scope.launch {
                val res = withContext(Dispatchers.IO) {
                    ChatAttachmentHelper.readDocumentAttachment(context, uri)
                }
                isProcessingAttachment = false
                res.onSuccess { pendingAttachment = it }
                    .onFailure { err ->
                        Toast.makeText(context, err.message ?: "Gagal memuat file", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }

    val channelMessages = remember(messages, selectedChannel) {
        messages.filter { it.channel == selectedChannel.code }
    }
    val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.forLanguageTag("id-ID")) }
    val dateFormatter = remember { SimpleDateFormat("dd MMM • HH:mm", Locale.forLanguageTag("id-ID")) }

    // Full-screen Image Preview Dialog when user taps a shared photo in chat
    previewImageMessage?.let { imgMsg ->
        val fullBmp = remember(imgMsg.id, imgMsg.attachmentData) {
            ChatAttachmentHelper.decodeBitmap(imgMsg.attachmentData)
        }
        AlertDialog(
            onDismissRequest = { previewImageMessage = null },
            title = {
                Text(
                    text = imgMsg.attachmentName.ifBlank { "Gambar dari ${imgMsg.authorName}" },
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (fullBmp != null) {
                        Image(
                            bitmap = fullBmp.asImageBitmap(),
                            contentDescription = imgMsg.attachmentName,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 360.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                    if (imgMsg.text.isNotBlank()) {
                        Text(text = imgMsg.text, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        ChatAttachmentHelper.openOrShareAttachment(context, imgMsg).onFailure {
                            Toast.makeText(context, "Gagal membuka gambar", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Buka / Bagikan")
                }
            },
            dismissButton = {
                TextButton(onClick = { previewImageMessage = null }) {
                    Text("Tutup")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Verified Logged-In Member Strip + Superadmin Moderation Shortcut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Outlined.VerifiedUser,
                    contentDescription = "Akun terverifikasi",
                    tint = MatchaGreen,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Masuk sebagai $userDisplayName${if (userEmail.isNotBlank()) " ($userEmail)" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isSuperAdmin) {
                TextButton(
                    onClick = onOpenSuperadmin,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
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

        // Pinned Active Announcements from Superadmin
        if (announcements.isNotEmpty()) {
            val latestAnnouncement = announcements.first()
            SketchCard(
                cornerRadius = 12.dp,
                shadowOffset = 2.dp,
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = "Pengumuman",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            LevelBadge(text = "INFO")
                            Text(
                                text = latestAnnouncement.title,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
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

        // Neat Chat Bubbles Stream (reverseLayout = true -> newest anchored right above composer)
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
                        body = "Mulai diskusi atau bagikan foto catatan, PDF modul, dan file latihan dengan sesama pelajar Nihongo!"
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("community_chat_list"),
                    reverseLayout = true,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = channelMessages,
                        key = { it.id.ifBlank { "${it.authorId}_${it.text.hashCode()}_${it.attachmentName.hashCode()}" } }
                    ) { msg ->
                        val isOwn = msg.authorId == currentUserId
                        val canDelete = isOwn || isSuperAdmin
                        val hasJapanese = msg.text.isNotBlank() && JAPANESE_CHAR_REGEX.containsMatchIn(msg.text)
                        val timeText = msg.createdAt?.toDate()?.let { date ->
                            val now = System.currentTimeMillis()
                            if (now - date.time < 24 * 60 * 60 * 1000L) timeFormatter.format(date)
                            else dateFormatter.format(date)
                        } ?: "Baru saja"

                        ChatMessageBubble(
                            msg = msg,
                            isOwn = isOwn,
                            canDelete = canDelete,
                            hasJapanese = hasJapanese,
                            timeText = timeText,
                            onSpeakJapanese = { onSpeakJapanese(msg.text, true) },
                            onDelete = { onDeleteMessage(msg.id) },
                            onClickImage = { previewImageMessage = msg },
                            onOpenFile = {
                                ChatAttachmentHelper.openOrShareAttachment(context, msg).onFailure { err ->
                                    Toast.makeText(
                                        context,
                                        err.message ?: "Gagal membuka lampiran",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                    }
                }
            }
        }

        // Message & Attachment Composer Bar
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
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Pending attachment preview chip above composer
                    if (pendingAttachment != null || isProcessingAttachment) {
                        val att = pendingAttachment
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 12.dp, top = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = when (att?.type) {
                                        "IMAGE" -> Icons.Outlined.Image
                                        "PDF" -> Icons.Outlined.PictureAsPdf
                                        else -> Icons.Outlined.Description
                                    },
                                    contentDescription = null,
                                    tint = if (att?.type == "PDF") ToriiVermilion else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isProcessingAttachment) "Memproses lampiran..." else att?.name.orEmpty(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (att != null) {
                                        Text(
                                            text = "${att.type} • ${ChatAttachmentHelper.formatSize(att.sizeBytes)} siap dikirim",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (!isProcessingAttachment) {
                                    IconButton(
                                        onClick = { pendingAttachment = null },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Batalkan lampiran",
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isProcessingAttachment,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .testTag("community_attach_image")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Image,
                                contentDescription = "Kirim gambar",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = {
                                filePickerLauncher.launch(
                                    arrayOf(
                                        "application/pdf",
                                        "text/*",
                                        "application/msword",
                                        "application/vnd.openxmlformats-officedocument.*",
                                        "image/*"
                                    )
                                )
                            },
                            enabled = !isProcessingAttachment,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(44.dp)
                                .testTag("community_attach_file")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AttachFile,
                                contentDescription = "Kirim PDF atau file",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = messageDraft,
                            onValueChange = { if (it.length <= 500) messageDraft = it },
                            placeholder = {
                                Text(
                                    text = if (pendingAttachment != null) "Tulis keterangan (opsional)..." else "Tulis pesan di ${selectedChannel.label}...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            maxLines = 3,
                            shape = RoundedCornerShape(22.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.outline,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("community_message_input")
                        )
                        val canSend = !isProcessingAttachment &&
                            (messageDraft.trim().isNotEmpty() || pendingAttachment != null)
                        FilledIconButton(
                            onClick = {
                                val trimmed = messageDraft.trim()
                                val att = pendingAttachment
                                if (trimmed.isNotEmpty() || att != null) {
                                    onSendMessage(selectedChannel, trimmed, att)
                                    messageDraft = ""
                                    pendingAttachment = null
                                }
                            },
                            enabled = canSend,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(46.dp)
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
}

@Composable
private fun ChatMessageBubble(
    msg: CommunityMessage,
    isOwn: Boolean,
    canDelete: Boolean,
    hasJapanese: Boolean,
    timeText: String,
    onSpeakJapanese: () -> Unit,
    onDelete: () -> Unit,
    onClickImage: () -> Unit,
    onOpenFile: () -> Unit
) {
    val bubbleShape = if (isOwn) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    } else {
        RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    }
    val bubbleBg = if (isOwn) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val bubbleBorder = if (isOwn) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = if (isOwn) 44.dp else 0.dp,
                end = if (isOwn) 0.dp else 44.dp
            ),
        horizontalArrangement = if (isOwn) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        // Compact initial avatar for other members
        if (!isOwn) {
            val initial = msg.authorName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "P"
            Surface(
                shape = CircleShape,
                color = if (msg.authorRole == "SUPERADMIN") KintsugiGold.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                modifier = Modifier
                    .padding(top = 2.dp, end = 8.dp)
                    .size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Surface(
            shape = bubbleShape,
            color = bubbleBg,
            border = BorderStroke(1.1.dp, bubbleBorder),
            shadowElevation = 0.dp,
            modifier = Modifier.widthIn(min = 128.dp, max = 320.dp)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Sender Header (compact single line)
                if (!isOwn || msg.authorRole == "SUPERADMIN") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = if (isOwn) "Anda" else msg.authorName,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "Lv.${msg.authorLevel}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontSize = 10.sp
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (msg.authorRole == "SUPERADMIN") {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = KintsugiGold.copy(alpha = 0.30f)
                            ) {
                                Text(
                                    text = "ADMIN",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }

                // Inline Attachment (IMAGE / PDF / FILE) — decoded off the UI thread
                if (msg.attachmentType == "IMAGE" && msg.attachmentData.isNotBlank()) {
                    val bitmap by produceState<android.graphics.Bitmap?>(
                        initialValue = null,
                        key1 = msg.id,
                        key2 = msg.attachmentData
                    ) {
                        value = withContext(Dispatchers.Default) {
                            ChatAttachmentHelper.decodeBitmap(msg.attachmentData)
                        }
                    }
                    val loadedBitmap = bitmap
                    if (loadedBitmap != null) {
                        Image(
                            bitmap = loadedBitmap.asImageBitmap(),
                            contentDescription = msg.attachmentName.ifBlank { "Gambar dibagikan" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 120.dp, max = 210.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(onClick = onClickImage)
                                .testTag("chat_img_${msg.id}")
                        )
                    }
                } else if ((msg.attachmentType == "PDF" || msg.attachmentType == "FILE") && msg.attachmentData.isNotBlank()) {
                    val isPdf = msg.attachmentType == "PDF"
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onOpenFile)
                            .testTag("chat_file_${msg.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isPdf) ToriiVermilion.copy(alpha = 0.14f)
                                        else SumiIndigo.copy(alpha = 0.14f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPdf) Icons.Outlined.PictureAsPdf else Icons.Outlined.Description,
                                    contentDescription = msg.attachmentType,
                                    tint = if (isPdf) ToriiVermilion else SumiIndigo,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = msg.attachmentName.ifBlank { "Dokumen Belajar" },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${if (isPdf) "PDF" else "FILE"} • ${ChatAttachmentHelper.formatSize(msg.attachmentSizeBytes)} • Ketuk buka",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = "Buka lampiran",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Message Text Body
                if (msg.text.isNotBlank()) {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Clean Compact Footer: Timestamp + Optional TTS & Delete Actions
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (hasJapanese) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onSpeakJapanese)
                                .padding(4.dp)
                                .testTag("speak_msg_${msg.id}")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Dengar pelafalan pesan Jepang",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    if (canDelete) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(onClick = onDelete)
                                .padding(4.dp)
                                .testTag("delete_msg_${msg.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "Hapus pesan",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontSize = 10.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TopPlayerLeaderboardTab(
    currentUserId: String,
    leaderboard: List<LeaderboardEntry>
) {
    var sortByQuizPoints by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val sortedPlayers = remember(leaderboard, sortByQuizPoints) {
        if (sortByQuizPoints) {
            leaderboard.sortedWith(
                compareByDescending<LeaderboardEntry> { it.bestQuizScore }
                    .thenByDescending { it.totalXp }
                    .thenByDescending { it.completedCount }
                    .thenBy { it.userId }
            )
        } else {
            leaderboard.sortedWith(
                compareByDescending<LeaderboardEntry> { it.totalXp }
                    .thenByDescending { it.bestQuizScore }
                    .thenByDescending { it.completedCount }
                    .thenBy { it.userId }
            )
        }
    }
    val myRankIdx = remember(sortedPlayers, currentUserId) {
        sortedPlayers.indexOfFirst { it.userId == currentUserId }
    }
    val trimmedQuery = searchQuery.trim()
    val filteredRankedPlayers = remember(sortedPlayers, trimmedQuery) {
        if (trimmedQuery.isEmpty()) {
            sortedPlayers.mapIndexed { idx, entry -> (idx + 1) to entry }
        } else {
            sortedPlayers.mapIndexedNotNull { idx, entry ->
                val trackLabel = StudyTrack.fromCode(entry.targetTrack).label
                if (entry.displayName.contains(trimmedQuery, ignoreCase = true) ||
                    trackLabel.contains(trimmedQuery, ignoreCase = true)
                ) {
                    (idx + 1) to entry
                } else {
                    null
                }
            }
        }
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
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { if (it.length <= 60) searchQuery = it },
                placeholder = { Text("Cari nama pelajar atau jalur (JFT/SSW/JLPT)...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "Cari pemain"
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Hapus pencarian"
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("leaderboard_search_input")
            )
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

            if (filteredRankedPlayers.isEmpty()) {
                item {
                    EmptyDojoCard(
                        icon = Icons.Outlined.Search,
                        title = "Pelajar tidak ditemukan",
                        body = "Tidak ada nama atau jalur belajar yang cocok dengan \"$trimmedQuery\"."
                    )
                }
            } else {
                val topSection = if (trimmedQuery.isEmpty()) filteredRankedPlayers.take(3) else emptyList()
                val listSection = if (trimmedQuery.isEmpty()) filteredRankedPlayers.drop(3) else filteredRankedPlayers

                if (topSection.isNotEmpty()) {
                    items(topSection, key = { (rank, e) -> "top_${rank}_${e.userId}" }) { (rank, entry) ->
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
                            containerColor = if (rank == 1) KintsugiGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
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
                }

                if (listSection.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = if (trimmedQuery.isEmpty()) "Peringkat Lainnya" else "Hasil Pencarian (${listSection.size})"
                        )
                    }
                    items(listSection, key = { (rank, e) -> "rank_${rank}_${e.userId}" }) { (rank, entry) ->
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
                                    modifier = Modifier.width(44.dp)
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
                                        if (entry.role == "SUPERADMIN") {
                                            LevelBadge(text = "ADMIN")
                                        }
                                    }
                                    Text(
                                        text = "Lv.$entryLevel • ${entry.completedCount} modul • ${entry.streakDays} hr • ${StudyTrack.fromCode(entry.targetTrack).label}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
