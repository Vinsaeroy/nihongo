package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.ConversationBank
import com.example.data.curriculum.ConversationScenario
import com.example.data.curriculum.DialogueLine
import com.example.ui.components.EmptyDojoCard
import com.example.ui.components.LevelBadge
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.components.StudyActionBar
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ToriiVermilion

@Composable
fun ConversationSection(
    query: String,
    onClearSearch: () -> Unit,
    completedLessonIds: List<String>,
    savedJapaneseSet: Set<String>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakWithRate: (String, Float) -> Unit,
    onSpeakDialogue: (List<String>, Float) -> Unit,
    isAudioPlaying: Boolean = false,
    onStopAudio: () -> Unit = {},
    onBookmarkItem: (japanese: String, reading: String, meaning: String, category: String, level: String, note: String) -> Unit
) {
    val categories = listOf("Semua", "Harian", "Transportasi", "Kesehatan", "Kerja & SSW")
    var selectedCategory by remember { mutableStateOf("Semua") }
    var expandedScenarioId by remember { mutableStateOf(ConversationBank.scenarios.first().id) }
    // Default pelan (0.64x) agar pengucapan percakapan jelas & mudah diikuti pemula
    var speechRate by remember { mutableFloatStateOf(0.64f) }
    val q = query.trim().lowercase()

    val speedOptions = remember {
        listOf(
            0.50f to "Sangat Pelan (0.5x)",
            0.64f to "Pelan • Jelas (0.65x)",
            0.85f to "Normal (0.85x)"
        )
    }

    val filteredScenarios = remember(selectedCategory, q) {
        ConversationBank.scenarios.filter { scenario ->
            val matchCategory = selectedCategory == "Semua" || scenario.category == selectedCategory
            val matchQuery = q.isEmpty() ||
                scenario.titleId.lowercase().contains(q) ||
                scenario.titleJp.contains(q) ||
                scenario.titleRomaji.lowercase().contains(q) ||
                scenario.situationId.lowercase().contains(q) ||
                scenario.category.lowercase().contains(q) ||
                scenario.lines.any { line ->
                    line.japanese.contains(q) ||
                        line.reading.contains(q) ||
                        line.romaji.lowercase().contains(q) ||
                        line.meaningId.lowercase().contains(q)
                }
            matchCategory && matchQuery
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("conversation_section_list")
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedCategory == category,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("kaiwa_cat_${category.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        // Kontrol Kecepatan Suara Percakapan (Default Pelan & Berjeda)
        item {
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LevelBadge(text = "KAIWA • AUDIO PELAN & BERJEDA")
                        LevelBadge(
                            text = "${(speechRate * 100).toInt()}%",
                            containerColor = MatchaGreen.copy(alpha = 0.16f),
                            contentColor = MatchaGreen
                        )
                    }
                    Text(
                        text = "Dialog Praktis Harian & Kerja (${filteredScenarios.size} Skenario)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Pengucapan percakapan otomatis dibuat pelan dan memberi jeda antar kalimat agar mudah didengar, dipahami, dan ditirukan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(speedOptions) { (rateValue, label) ->
                            val selected = kotlin.math.abs(speechRate - rateValue) < 0.02f
                            FilterChip(
                                selected = selected,
                                onClick = { speechRate = rateValue },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.testTag("kaiwa_speed_${(rateValue * 100).toInt()}")
                            )
                        }
                    }
                }
            }
        }

        if (filteredScenarios.isEmpty()) {
            item {
                EmptyDojoCard(
                    icon = Icons.Outlined.SearchOff,
                    title = "Dialog Tidak Ditemukan",
                    body = "Coba kata kunci lain atau pilih kategori 'Semua'.",
                    action = {
                        OutlinedButton(
                            onClick = {
                                selectedCategory = "Semua"
                                onClearSearch()
                            },
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Text("Reset Filter")
                        }
                    }
                )
            }
        } else {
            items(
                items = filteredScenarios,
                key = { it.id },
                contentType = { "conversation_scenario" }
            ) { scenario ->
                val isExpanded = expandedScenarioId == scenario.id || q.isNotEmpty()
                val isDone = scenario.id in completedLessonIds
                ConversationScenarioCard(
                    scenario = scenario,
                    isExpanded = isExpanded,
                    isDone = isDone,
                    speechRate = speechRate,
                    savedJapaneseSet = savedJapaneseSet,
                    onToggleExpand = {
                        expandedScenarioId = if (expandedScenarioId == scenario.id) "" else scenario.id
                    },
                    onToggleDone = { onToggleLessonCompleted(scenario.id) },
                    onSpeakWithRate = onSpeakWithRate,
                    onSpeakDialogue = onSpeakDialogue,
                    isAudioPlaying = isAudioPlaying,
                    onStopAudio = onStopAudio,
                    onBookmarkItem = onBookmarkItem
                )
            }
        }
    }
}

@Composable
private fun ConversationScenarioCard(
    scenario: ConversationScenario,
    isExpanded: Boolean,
    isDone: Boolean,
    speechRate: Float,
    savedJapaneseSet: Set<String>,
    onToggleExpand: () -> Unit,
    onToggleDone: () -> Unit,
    onSpeakWithRate: (String, Float) -> Unit,
    onSpeakDialogue: (List<String>, Float) -> Unit,
    isAudioPlaying: Boolean,
    onStopAudio: () -> Unit,
    onBookmarkItem: (String, String, String, String, String, String) -> Unit
) {
    val dialogueLinesJp = remember(scenario.id) {
        scenario.lines.map { it.japanese }
    }
    val bookmarkCategory = if (scenario.category == "Kerja & SSW") "SSW" else "JFT"
    val bookmarkLevel = if (scenario.category == "Kerja & SSW") "SSW" else "JFT_A2"

    SketchCard(
        cornerRadius = 14.dp,
        shadowOffset = 3.dp,
        borderColor = if (isDone) MatchaGreen else MaterialTheme.colorScheme.outline,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kaiwa_scenario_${scenario.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LevelBadge(text = scenario.category)
                        LevelBadge(
                            text = scenario.level,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Skenario selesai",
                                tint = MatchaGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = if (isExpanded) "Tutup dialog" else "Buka dialog",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = scenario.titleId,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${scenario.titleJp}  •  ${scenario.titleRomaji}",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = scenario.situationId,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isExpanded) {
                SketchDivider()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Full dialogue slow audio controls (line-by-line with pauses)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isAudioPlaying) onStopAudio()
                                else onSpeakDialogue(dialogueLinesJp, speechRate)
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            colors = if (isAudioPlaying) {
                                ButtonDefaults.buttonColors(
                                    containerColor = ToriiVermilion,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                ButtonDefaults.buttonColors()
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("kaiwa_play_all_${scenario.id}")
                        ) {
                            Icon(
                                imageVector = if (isAudioPlaying) Icons.Filled.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isAudioPlaying) "Berhenti Audio" else "Putar Dialog (${(speechRate * 100).toInt()}%)",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        OutlinedButton(
                            onClick = { onSpeakDialogue(dialogueLinesJp, 0.50f) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("kaiwa_play_slow_${scenario.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SlowMotionVideo,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("0.5x", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    // Individual dialogue turns (always spoken at slow learner speed by default)
                    scenario.lines.forEachIndexed { idx, line ->
                        DialogueTurnBubble(
                            line = line,
                            isSaved = line.japanese in savedJapaneseSet,
                            speechRate = speechRate,
                            onSpeakWithRate = onSpeakWithRate,
                            onBookmark = {
                                onBookmarkItem(
                                    line.japanese,
                                    "${line.reading} (${line.romaji})",
                                    line.meaningId,
                                    bookmarkCategory,
                                    bookmarkLevel,
                                    "Dialog: ${scenario.titleId} (${line.speaker})"
                                )
                            },
                            tagPrefix = "kaiwa_${scenario.id}_line_$idx"
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = "Tips etika Jepang",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Tips Etika & Budaya Jepang",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = scenario.culturalTipId,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onToggleDone,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, if (isDone) MatchaGreen else MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("complete_${scenario.id}")
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (isDone) MatchaGreen else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isDone) "Dialog Selesai Dipelajari" else "Tandai Dialog Selesai (+30 XP)",
                            color = if (isDone) MatchaGreen else MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogueTurnBubble(
    line: DialogueLine,
    isSaved: Boolean,
    speechRate: Float,
    onSpeakWithRate: (String, Float) -> Unit,
    onBookmark: () -> Unit,
    tagPrefix: String
) {
    val isUserSpeaker = line.speaker.equals("Anda", ignoreCase = true) ||
        line.speaker.equals("Perawat", ignoreCase = true) ||
        line.speaker.equals("Staf Hotel", ignoreCase = true)

    val bubbleShape = remember { RoundedCornerShape(12.dp) }
    val bubbleBg = if (isUserSpeaker) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    }
    val bubbleBorder = if (isUserSpeaker) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bubbleBg, bubbleShape)
            .border(1.dp, bubbleBorder, bubbleShape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
            LevelBadge(
                text = line.speaker,
                containerColor = if (isUserSpeaker) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                },
                contentColor = if (isUserSpeaker) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = line.japanese,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = line.reading,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = line.romaji,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontStyle = FontStyle.Italic
                ),
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = line.meaningId,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            StudyActionBar(
                japaneseText = line.japanese,
                isBookmarked = isSaved,
                onSpeak = { text, extraSlow ->
                    val rate = if (extraSlow) 0.48f else speechRate
                    onSpeakWithRate(text, rate)
                },
                onBookmark = onBookmark,
                tagPrefix = tagPrefix
            )
    }
}
