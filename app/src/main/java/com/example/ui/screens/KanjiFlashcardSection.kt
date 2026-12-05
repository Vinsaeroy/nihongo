package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.TouchApp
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.JlptCurriculum
import com.example.data.model.KanjiEntry
import com.example.data.model.StudyCard
import com.example.ui.components.AudioSpeakButtons
import com.example.ui.components.LevelBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.util.JapaneseReadingHelper

@Composable
fun KanjiFlashcardSection(
    savedCards: List<StudyCard>,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkKanji: (japanese: String, reading: String, meaning: String, category: String, level: String, note: String) -> Unit,
    onPlayStrokeChime: () -> Unit = {}
) {
    val levelFilters = remember { listOf("SEMUA", "N5", "N4", "N3", "N2", "N1") }
    val levelCounts = remember {
        val all = JlptCurriculum.kanjiList
        buildMap {
            put("SEMUA", all.size)
            all.groupingBy { it.level }.eachCount().forEach { (k, v) -> put(k, v) }
        }
    }
    val romajiHintById = remember {
        JlptCurriculum.kanjiList.associate { k ->
            k.id to JapaneseReadingHelper.kanaToRomaji(k.onyomi).substringBefore(" / ")
        }
    }
    var selectedLevel by rememberSaveable { mutableStateOf("SEMUA") }
    var shuffleSeed by rememberSaveable { mutableIntStateOf(0) }
    var activeIndex by rememberSaveable { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var masteredIds by remember { mutableStateOf(setOf<String>()) }

    val savedJapaneseSet = remember(savedCards) { savedCards.map { it.japanese }.toSet() }

    val deck: List<KanjiEntry> = remember(selectedLevel, shuffleSeed) {
        val base = if (selectedLevel == "SEMUA") {
            JlptCurriculum.kanjiList
        } else {
            JlptCurriculum.kanjiList.filter { it.level == selectedLevel }
        }
        if (shuffleSeed == 0) base else base.shuffled(kotlin.random.Random(shuffleSeed))
    }
    val deckRows = remember(deck) { deck.chunked(4) }
    val indexById = remember(deck) { deck.withIndex().associate { (i, k) -> k.id to i } }
    val cellShape = remember { RoundedCornerShape(10.dp) }

    val safeIdx = if (deck.isEmpty()) 0 else activeIndex.coerceIn(0, deck.lastIndex)
    val masteredInDeck = remember(deck, masteredIds) { deck.count { it.id in masteredIds } }
    val progress = if (deck.isEmpty()) 0f else masteredInDeck.toFloat() / deck.size.toFloat()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("kanji_flashcard_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Level filter chips + Shuffle button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(levelFilters, key = { it }) { lvl ->
                        val count = levelCounts[lvl] ?: 0
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = {
                                selectedLevel = lvl
                                activeIndex = 0
                                isFlipped = false
                            },
                            label = {
                                Text(if (lvl == "SEMUA") "Semua ($count)" else "$lvl ($count)")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedLevel == lvl,
                                borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag("kanji_fc_filter_${lvl.lowercase()}")
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        shuffleSeed += 1
                        activeIndex = 0
                        isFlipped = false
                    },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("kanji_fc_shuffle")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = "Acak kartu Kanji",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Acak", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Session Mastery Progress Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hafalan Kanji Sesi Ini",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "$masteredInDeck / ${deck.size} Kanji",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                        color = MatchaGreen
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    color = MatchaGreen,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
            }
        }

        // Main Interactive Flip Card
        if (deck.isNotEmpty()) {
            val activeKanji = deck[safeIdx]
            val isSaved = activeKanji.character in savedJapaneseSet
            val isMastered = activeKanji.id in masteredIds

            item(key = "active_kanji_card", contentType = "active_kanji") {
                val onyomiRomaji = remember(activeKanji.onyomi) { JapaneseReadingHelper.kanaToRomaji(activeKanji.onyomi) }
                val kunyomiRomaji = remember(activeKanji.kunyomi) { JapaneseReadingHelper.kanaToRomaji(activeKanji.kunyomi) }
                val exampleRomaji = remember(activeKanji.exampleReading) { JapaneseReadingHelper.kanaToRomaji(activeKanji.exampleReading) }
                SketchCard(
                    cornerRadius = 16.dp,
                    shadowOffset = 4.dp,
                    borderColor = if (isMastered) MatchaGreen else MaterialTheme.colorScheme.outline,
                    onClick = { isFlipped = !isFlipped },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kanji_flashcard_flip_surface")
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LevelBadge(text = "JLPT ${activeKanji.level} • ${safeIdx + 1}/${deck.size}")
                                LevelBadge(text = "${activeKanji.strokes} gor")
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AudioSpeakButtons(
                                    japaneseText = activeKanji.exampleJp,
                                    onSpeak = onSpeakJapanese,
                                    tagPrefix = "kanji_fc"
                                )
                                IconButton(
                                    onClick = {
                                        onBookmarkKanji(
                                            activeKanji.character,
                                            "On: ${activeKanji.onyomi} ($onyomiRomaji) | Kun: ${activeKanji.kunyomi}",
                                            activeKanji.meaningId,
                                            "KANJI",
                                            activeKanji.level,
                                            "${activeKanji.exampleJp} (${activeKanji.exampleReading} • $exampleRomaji) = ${activeKanji.exampleMeaning}"
                                        )
                                    },
                                    modifier = Modifier.testTag("kanji_fc_bookmark")
                                ) {
                                    Icon(
                                        imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = if (isSaved) "Batal simpan dari Kartu Saya" else "Simpan ke Kartu Saya",
                                        tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        AnimatedContent(targetState = isFlipped, label = "kanji_card_flip") { flipped ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                                    border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier.size(116.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = activeKanji.character,
                                            fontSize = 62.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }

                                if (flipped) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Text(
                                        text = activeKanji.meaningId,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MatchaGreen,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "On-yomi: ${activeKanji.onyomi} ($onyomiRomaji)",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    if (activeKanji.kunyomi != "—") {
                                        Text(
                                            text = "Kun-yomi: ${activeKanji.kunyomi} ($kunyomiRomaji)",
                                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = MonoFontFamily),
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSpeakJapanese(activeKanji.exampleJp, false) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = activeKanji.exampleJp,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "${activeKanji.exampleReading}  •  $exampleRomaji",
                                                    style = MaterialTheme.typography.bodySmall.copy(
                                                        fontFamily = MonoFontFamily,
                                                        fontWeight = FontWeight.SemiBold
                                                    ),
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = activeKanji.exampleMeaning,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(onClick = { onSpeakJapanese(activeKanji.exampleJp, false) }) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                    contentDescription = "Putar pelafalan contoh Kanji",
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Outlined.TouchApp,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Ketuk kartu untuk lihat bacaan On/Kun & arti",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        SketchDivider()
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    masteredIds = masteredIds - activeKanji.id
                                    isFlipped = false
                                    activeIndex = (safeIdx + 1) % deck.size
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("kanji_fc_repeat")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ulangi")
                            }
                            Button(
                                onClick = {
                                    onPlayStrokeChime()
                                    masteredIds = masteredIds + activeKanji.id
                                    isFlipped = false
                                    activeIndex = (safeIdx + 1) % deck.size
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MatchaGreen,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                                    .testTag("kanji_fc_mastered")
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Hafal")
                            }
                        }
                    }
                }
            }
        }

        // Quick-Jump Kanji Grid
        item {
            SectionHeader(
                title = "Pilih Cepat Kanji (${deck.size})",
                subtitle = "Ketuk Kanji untuk langsung latihan kartu tersebut"
            )
        }

        items(
            items = deckRows,
            key = { row -> row.first().id },
            contentType = { "kanji_grid_row" }
        ) { rowKanji ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowKanji.forEach { kanji ->
                    val idxInDeck = indexById[kanji.id] ?: -1
                    val isCurrent = idxInDeck == safeIdx
                    val isDone = kanji.id in masteredIds
                    val romajiHint = romajiHintById[kanji.id].orEmpty()
                    val cellBg = when {
                        isCurrent -> MaterialTheme.colorScheme.primary
                        isDone -> MatchaGreen.copy(alpha = 0.16f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val cellFg = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    val borderWidth = if (isCurrent) 1.6.dp else 1.1.dp
                    val borderColor = if (isDone && !isCurrent) MatchaGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(74.dp)
                            .clip(cellShape)
                            .background(cellBg)
                            .border(borderWidth, borderColor, cellShape)
                            .clickable {
                                if (idxInDeck >= 0) {
                                    activeIndex = idxInDeck
                                    isFlipped = false
                                }
                            }
                            .padding(horizontal = 4.dp)
                            .testTag("kanji_fc_cell_${kanji.id}")
                    ) {
                        Text(
                            text = kanji.character,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = cellFg
                        )
                        Text(
                            text = romajiHint,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.SemiBold
                            ),
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (isCurrent) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = kanji.level,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.sp,
                            color = if (isCurrent) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                repeat(4 - rowKanji.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
