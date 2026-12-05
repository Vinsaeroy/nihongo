package com.example.ui.screens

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
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.JftSswCurriculum
import com.example.data.curriculum.JlptCurriculum
import com.example.data.curriculum.KanaCurriculum
import com.example.data.curriculum.KanaStrokeBank
import com.example.data.curriculum.KotobaBank
import com.example.data.model.GrammarEntry
import com.example.data.model.KanaChar
import com.example.data.model.KanjiEntry
import com.example.data.model.StudyCard
import com.example.data.model.VocabEntry
import com.example.ui.components.EmptyDojoCard
import com.example.ui.components.LevelBadge
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.components.StudyActionBar
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.util.JapaneseReadingHelper

private val LearnExampleShape = RoundedCornerShape(10.dp)
private val LearnFormulaShape = RoundedCornerShape(8.dp)

@Composable
fun LearnScreen(
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    completedLessonIds: List<String>,
    savedCards: List<StudyCard>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onSpeakWithRate: (String, Float) -> Unit = { text, rate -> onSpeakJapanese(text, rate < 0.8f) },
    onSpeakDialogue: (List<String>, Float) -> Unit = { lines, rate ->
        onSpeakJapanese(lines.joinToString("。"), rate < 0.8f)
    },
    isAudioPlaying: Boolean = false,
    onStopAudio: () -> Unit = {},
    onBookmarkItem: (japanese: String, reading: String, meaning: String, category: String, level: String, note: String) -> Unit,
    onPlayCorrect: (Int) -> Unit = {},
    onPlayWrong: () -> Unit = {},
    onPlayStrokeChime: () -> Unit = {}
) {
    // Urutan belajar otodidak yang benar dari nol sampai siap wawancara kerja Jepang:
    // 1. Kana -> 2. Kosakata -> 3. JLPT (Kanji & Tata Bahasa) -> 4. Percakapan -> 5. JFT-Basic -> 6. SSW -> 7. Mensetsu
    val tabs = listOf(
        "1. Kana",
        "2. Kosakata",
        "3. JLPT & Kanji",
        "4. Percakapan",
        "5. JFT A2",
        "6. SSW Kerja",
        "7. Mensetsu"
    )
    val stageHints = listOf(
        "Tahap 1/7 • Kuasai huruf Hiragana & Katakana dulu agar bisa membaca semua materi.",
        "Tahap 2/7 • Kumpulkan kosakata dasar sehari-hari + dengar pelafalan aslinya.",
        "Tahap 3/7 • Pelajari pola kalimat (Bunpou) & Kanji bertahap dari N5 sampai N1.",
        "Tahap 4/7 • Latihan percakapan pelan-pelan memakai kosakata & pola yang sudah dipelajari.",
        "Tahap 5/7 • Siapkan materi resmi JFT-Basic A2 (Irodori) untuk syarat bahasa kerja Jepang.",
        "Tahap 6/7 • Kuasai istilah kerja & SOP bidang keahlian SSW Tokutei Ginou.",
        "Tahap 7/7 • Tahap akhir: siapkan naskah & latihan Mensetsu wawancara user Jepang."
    )
    val safeTab = selectedTabIndex.coerceIn(0, tabs.lastIndex)
    var searchQuery by remember { mutableStateOf("") }
    val savedJapaneseSet = remember(savedCards) { savedCards.map { it.japanese }.toSet() }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = safeTab,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.onSurface,
            divider = { SketchDivider() }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = safeTab == index,
                    onClick = { onSelectTab(index) },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (safeTab == index) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.testTag("learn_tab_$index")
                )
            }
        }

        // Panduan Alur Belajar agar pengguna tidak bingung urutan yang harus dipelajari
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stageHints[safeTab],
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (safeTab < tabs.lastIndex) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Lanjut →",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable { onSelectTab(safeTab + 1) }
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("learn_next_stage_btn")
                    )
                }
            }
        }
        SketchDivider()

        if (safeTab in 1..5) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        when (safeTab) {
                            1 -> "Cari kosakata (Jepang, romaji, arti Indonesia)..."
                            2 -> "Cari kanji, bunpou, kosakata JLPT N5–N1..."
                            3 -> "Cari percakapan, situasi, romaji, atau arti..."
                            else -> "Cari materi, istilah kerja, atau arti..."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Cari materi") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.outline,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("learn_search_input")
            )
        }

        when (safeTab) {
            0 -> KanaMasterSection(
                completedLessonIds = completedLessonIds,
                onToggleLessonCompleted = onToggleLessonCompleted,
                onSpeakJapanese = onSpeakJapanese,
                onPlayCorrect = onPlayCorrect,
                onPlayWrong = onPlayWrong,
                onPlayStrokeChime = onPlayStrokeChime
            )
            1 -> KotobaDictionarySection(
                query = searchQuery,
                onClearSearch = { searchQuery = "" },
                completedLessonIds = completedLessonIds,
                savedJapaneseSet = savedJapaneseSet,
                onToggleLessonCompleted = onToggleLessonCompleted,
                onSpeakJapanese = onSpeakJapanese,
                onBookmarkItem = onBookmarkItem
            )
            2 -> JlptSection(
                query = searchQuery,
                onClearSearch = { searchQuery = "" },
                completedLessonIds = completedLessonIds,
                savedJapaneseSet = savedJapaneseSet,
                onToggleLessonCompleted = onToggleLessonCompleted,
                onSpeakJapanese = onSpeakJapanese,
                onBookmarkItem = onBookmarkItem
            )
            3 -> ConversationSection(
                query = searchQuery,
                onClearSearch = { searchQuery = "" },
                completedLessonIds = completedLessonIds,
                savedJapaneseSet = savedJapaneseSet,
                onToggleLessonCompleted = onToggleLessonCompleted,
                onSpeakWithRate = onSpeakWithRate,
                onSpeakDialogue = onSpeakDialogue,
                isAudioPlaying = isAudioPlaying,
                onStopAudio = onStopAudio,
                onBookmarkItem = onBookmarkItem
            )
            4 -> JftBasicSection(
                query = searchQuery,
                onClearSearch = { searchQuery = "" },
                completedLessonIds = completedLessonIds,
                savedJapaneseSet = savedJapaneseSet,
                onToggleLessonCompleted = onToggleLessonCompleted,
                onSpeakJapanese = onSpeakJapanese,
                onBookmarkItem = onBookmarkItem
            )
            5 -> SswSection(
                query = searchQuery,
                onClearSearch = { searchQuery = "" },
                completedLessonIds = completedLessonIds,
                savedJapaneseSet = savedJapaneseSet,
                onToggleLessonCompleted = onToggleLessonCompleted,
                onSpeakJapanese = onSpeakJapanese,
                onBookmarkItem = onBookmarkItem,
                onOpenMensetsu = { onSelectTab(6) }
            )
            else -> SswMensetsuSection(
                savedJapaneseSet = savedJapaneseSet,
                onSpeakJapanese = onSpeakJapanese,
                isAudioPlaying = isAudioPlaying,
                onStopAudio = onStopAudio,
                onBookmarkItem = onBookmarkItem
            )
        }
    }
}

@Composable
private fun KotobaDictionarySection(
    query: String,
    onClearSearch: () -> Unit,
    completedLessonIds: List<String>,
    savedJapaneseSet: Set<String>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkItem: (String, String, String, String, String, String) -> Unit
) {
    val levelFilters = listOf("SEMUA", "N5", "N4", "N3", "N2", "N1", "JFT_A2", "SSW", "UNGKAPAN")
    var selectedLevel by remember { mutableStateOf("SEMUA") }
    val normalizedQuery = query.trim().lowercase()

    val filteredVocab = remember(selectedLevel, normalizedQuery) {
        KotobaBank.allVocab.filter { v ->
            val matchLevel = when (selectedLevel) {
                "SEMUA" -> true
                "UNGKAPAN" -> v.category == "UNGKAPAN"
                else -> v.level == selectedLevel
            }
            val matchQuery = normalizedQuery.isEmpty() ||
                v.japanese.lowercase().contains(normalizedQuery) ||
                v.reading.lowercase().contains(normalizedQuery) ||
                v.romaji.lowercase().contains(normalizedQuery) ||
                v.meaningId.lowercase().contains(normalizedQuery) ||
                v.exampleSentenceJp.lowercase().contains(normalizedQuery) ||
                v.exampleSentenceId.lowercase().contains(normalizedQuery)
            matchLevel && matchQuery
        }
    }

    val lessonId = "kotoba_${selectedLevel.lowercase()}"
    val isDone = lessonId in completedLessonIds

    val totalVocabCount = remember { KotobaBank.allVocab.size }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("kotoba_dictionary_list")
    ) {
        item(key = "kotoba_filters", contentType = "filter_bar") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(levelFilters, key = { it }) { lvl ->
                    val label = when (lvl) {
                        "SEMUA" -> "Semua ($totalVocabCount)"
                        "JFT_A2" -> "JFT A2"
                        "UNGKAPAN" -> "Ungkapan"
                        else -> lvl
                    }
                    FilterChip(
                        selected = selectedLevel == lvl,
                        onClick = { selectedLevel = lvl },
                        label = { Text(label) },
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
                        modifier = Modifier.testTag("kotoba_filter_${lvl.lowercase()}")
                    )
                }
            }
        }

        item(key = "kotoba_summary", contentType = "summary_card") {
            SketchCard(
                cornerRadius = 12.dp,
                shadowOffset = 2.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kamus Kosakata (${filteredVocab.size} kata)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Dilengkapi furigana, romaji, contoh kalimat & audio TTS Jepang.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { onToggleLessonCompleted(lessonId) },
                        shape = LearnExampleShape,
                        border = BorderStroke(1.2.dp, if (isDone) MatchaGreen else MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("kotoba_mark_done")
                    ) {
                        Icon(
                            imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = if (isDone) MatchaGreen else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isDone) "Selesai" else "+30 XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDone) MatchaGreen else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        if (filteredVocab.isEmpty()) {
            item(key = "kotoba_empty", contentType = "empty_card") {
                EmptyDojoCard(
                    icon = Icons.Outlined.SearchOff,
                    title = "Kosakata Tidak Ditemukan",
                    body = "Coba kata kunci lain atau ubah filter level.",
                    action = {
                        OutlinedButton(
                            onClick = onClearSearch,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                        ) { Text("Reset Pencarian") }
                    }
                )
            }
        } else {
            items(
                items = filteredVocab,
                key = { it.id },
                contentType = { "kotoba_card" }
            ) { vocab ->
                KotobaListCard(
                    vocab = vocab,
                    isSaved = vocab.japanese in savedJapaneseSet,
                    onSpeakJapanese = onSpeakJapanese,
                    onBookmarkItem = onBookmarkItem
                )
            }
        }
    }
}

@Composable
private fun KotobaListCard(
    vocab: VocabEntry,
    isSaved: Boolean,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkItem: (String, String, String, String, String, String) -> Unit
) {
    val sentenceRomaji = remember(vocab.exampleSentenceJp) {
        JapaneseReadingHelper.readingForJapanese(vocab.exampleSentenceJp)
    }
    val exampleBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
    val exampleBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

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
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vocab.japanese,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${vocab.reading}  •  ${vocab.romaji}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LevelBadge(text = vocab.level)
            }
            Text(
                text = vocab.meaningId,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (vocab.exampleSentenceJp.isNotBlank()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(LearnExampleShape)
                        .background(exampleBg)
                        .border(1.dp, exampleBorder, LearnExampleShape)
                        .clickable { onSpeakJapanese(vocab.exampleSentenceJp, false) }
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = vocab.exampleSentenceJp,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!sentenceRomaji.isNullOrBlank()) {
                        Text(
                            text = sentenceRomaji,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = MonoFontFamily,
                                fontStyle = FontStyle.Italic
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = vocab.exampleSentenceId,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            StudyActionBar(
                japaneseText = vocab.japanese,
                isBookmarked = isSaved,
                onSpeak = onSpeakJapanese,
                onBookmark = {
                    onBookmarkItem(
                        vocab.japanese,
                        "${vocab.reading} (${vocab.romaji})",
                        vocab.meaningId,
                        vocab.category,
                        vocab.level,
                        vocab.exampleSentenceJp
                    )
                },
                tagPrefix = "kotoba_${vocab.id}"
            )
        }
    }
}

@Composable
private fun KanaMasterSection(
    completedLessonIds: List<String>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onPlayCorrect: (Int) -> Unit = {},
    onPlayWrong: () -> Unit = {},
    onPlayStrokeChime: () -> Unit = {}
) {
    var showKatakana by remember { mutableStateOf(false) }
    var kanaGroup by remember { mutableIntStateOf(0) }
    var selectedKana by remember { mutableStateOf<KanaChar>(KanaCurriculum.seionList.first()) }
    var isWritingMode by remember { mutableStateOf(false) }

    val activeList = when (kanaGroup) {
        0 -> KanaCurriculum.seionList
        1 -> KanaCurriculum.dakutenList
        else -> KanaCurriculum.yoonList
    }
    val kanaRows = remember(activeList) { activeList.chunked(5) }
    val lessonId = when (kanaGroup) {
        0 -> "kana_seion"
        1 -> "kana_dakuten"
        else -> "kana_yoon"
    }
    val isCompleted = lessonId in completedLessonIds

    if (isWritingMode) {
        BackHandler { isWritingMode = false }
        KanaWritingStudio(
            activeList = activeList,
            selectedKana = selectedKana,
            showKatakana = showKatakana,
            onSelectKana = { selectedKana = it },
            onToggleKatakana = { showKatakana = it },
            onSpeakJapanese = onSpeakJapanese,
            onPlayCorrect = onPlayCorrect,
            onPlayWrong = onPlayWrong,
            onPlayStrokeChime = onPlayStrokeChime,
            onBackToChart = { isWritingMode = false }
        )
        return
    }

    val activeCharGlyph = if (showKatakana) selectedKana.katakana else selectedKana.hiragana
    val strokeSpec = remember(activeCharGlyph) { KanaStrokeBank.getSpecFor(activeCharGlyph) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isWritingMode,
                        onClick = { isWritingMode = false },
                        label = { Text("Tabel & Suara") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = !isWritingMode,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kana_view_chart")
                    )
                    FilterChip(
                        selected = isWritingMode,
                        onClick = { isWritingMode = true },
                        leadingIcon = {
                            Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        label = { Text("Cara Tulis & Latihan") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isWritingMode,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kana_view_writing")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !showKatakana,
                        onClick = { showKatakana = false },
                        label = { Text("ひらがな Hiragana") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = !showKatakana,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kana_mode_hiragana")
                    )
                    FilterChip(
                        selected = showKatakana,
                        onClick = { showKatakana = true },
                        label = { Text("カタカナ Katakana") },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = showKatakana,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("kana_mode_katakana")
                    )
                }
                val kanaGroupLabels = listOf(
                    "Dasar (${KanaCurriculum.seionList.size})",
                    "Dakuten (${KanaCurriculum.dakutenList.size})",
                    "Yoon (${KanaCurriculum.yoonList.size})"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(kanaGroupLabels.indices.toList()) { idx ->
                        val label = kanaGroupLabels[idx]
                        FilterChip(
                            selected = kanaGroup == idx,
                            onClick = {
                                kanaGroup = idx
                                selectedKana = when (idx) {
                                    0 -> KanaCurriculum.seionList.first()
                                    1 -> KanaCurriculum.dakutenList.first()
                                    else -> KanaCurriculum.yoonList.first()
                                }
                            },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = kanaGroup == idx,
                                borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            )
                        )
                    }
                }
            }
        }

        // Selected Kana Sketch Detail Card
        item {
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .size(74.dp)
                                .clickable { onSpeakJapanese(selectedKana.hiragana, false) }
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = if (showKatakana) selectedKana.katakana else selectedKana.hiragana,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = selectedKana.romaji,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = selectedKana.romaji.uppercase(),
                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoFontFamily),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                LevelBadge(text = "${selectedKana.hiragana} / ${selectedKana.katakana}")
                            }
                            Text(
                                text = JapaneseReadingHelper.kanaPronunciationGuideId(selectedKana.romaji.substringBefore(" ")),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = selectedKana.mnemonic,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { onSpeakJapanese(selectedKana.hiragana, false) },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("kana_detail_speak_normal")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Putar suara Kana",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    SketchDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Urutan Tulis: ${strokeSpec.strokes.size} Goresan",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strokeSpec.overallTipId,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = { isWritingMode = true },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(42.dp)
                                .testTag("kana_open_writing_btn")
                        ) {
                            Icon(Icons.Filled.Draw, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Latihan Tulis", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Responsive 5-Column Sketched Gojuon Grid (lightweight cells for smooth scrolling)
        items(
            items = kanaRows,
            key = { row -> row.first().id },
            contentType = { "kana_row" }
        ) { rowChars ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowChars.forEach { kana ->
                    val isSelected = kana.id == selectedKana.id
                    val bgColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                    val fgColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    val borderWidth = if (isSelected) 1.6.dp else 1.1.dp
                    val borderColor = if (isSelected) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(70.dp)
                            .clip(LearnExampleShape)
                            .background(bgColor)
                            .border(borderWidth, borderColor, LearnExampleShape)
                            .clickable {
                                selectedKana = kana
                                onSpeakJapanese(kana.hiragana, false)
                            }
                            .testTag("kana_cell_${kana.romaji}")
                    ) {
                        Text(
                            text = if (showKatakana) kana.katakana else kana.hiragana,
                            fontSize = if (kana.hiragana.length > 1) 18.sp else 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = fgColor,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = kana.romaji,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (showKatakana) kana.hiragana else kana.katakana,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                repeat(5 - rowChars.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(4.dp))
            LessonCompleteButton(
                completed = isCompleted,
                label = if (isCompleted) "Modul Kana Selesai" else "Tandai Modul Selesai (+30 XP)",
                onClick = { onToggleLessonCompleted(lessonId) },
                testTagName = "complete_$lessonId"
            )
        }
    }
}

@Composable
private fun JlptSection(
    query: String,
    onClearSearch: () -> Unit,
    completedLessonIds: List<String>,
    savedJapaneseSet: Set<String>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkItem: (String, String, String, String, String, String) -> Unit
) {
    var selectedLevel by remember { mutableStateOf("N5") }
    var subCategory by remember { mutableIntStateOf(0) }
    val q = query.trim().lowercase()

    val kanjiItems = remember(selectedLevel, q) {
        JlptCurriculum.kanjiList.filter {
            it.level == selectedLevel && (q.isEmpty() ||
                it.character.contains(q) ||
                it.meaningId.lowercase().contains(q) ||
                it.exampleJp.contains(q) ||
                it.exampleReading.contains(q))
        }
    }
    val vocabItems = remember(selectedLevel, q) {
        JlptCurriculum.vocabList.filter {
            it.level == selectedLevel && (q.isEmpty() ||
                it.japanese.contains(q) ||
                it.reading.contains(q) ||
                it.romaji.lowercase().contains(q) ||
                it.meaningId.lowercase().contains(q))
        }
    }
    val grammarItems = remember(selectedLevel, q) {
        JlptCurriculum.grammarList.filter {
            it.level == selectedLevel && (q.isEmpty() ||
                it.pattern.contains(q) ||
                it.meaningId.lowercase().contains(q) ||
                it.explanationId.lowercase().contains(q))
        }
    }

    val lessonId = "jlpt_${selectedLevel.lowercase()}_core"
    val activeEmpty = (subCategory == 0 && kanjiItems.isEmpty()) ||
        (subCategory == 1 && vocabItems.isEmpty()) ||
        (subCategory == 2 && grammarItems.isEmpty())

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(JlptCurriculum.levels) { lvl ->
                        FilterChip(
                            selected = selectedLevel == lvl,
                            onClick = { selectedLevel = lvl },
                            label = { Text("JLPT $lvl") },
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
                            modifier = Modifier.testTag("jlpt_level_$lvl")
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Kanji (${kanjiItems.size})", "Kotoba (${vocabItems.size})", "Bunpou (${grammarItems.size})").forEachIndexed { idx, label ->
                        FilterChip(
                            selected = subCategory == idx,
                            onClick = { subCategory = idx },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = subCategory == idx,
                                borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (activeEmpty) {
            item {
                EmptyDojoCard(
                    icon = Icons.Outlined.SearchOff,
                    title = "Tidak ditemukan di JLPT $selectedLevel",
                    body = "Coba kata kunci lain atau pindah ke level JLPT lainnya.",
                    action = {
                        OutlinedButton(
                            onClick = onClearSearch,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                        ) { Text("Hapus Pencarian") }
                    }
                )
            }
        } else {
            when (subCategory) {
                0 -> items(
                    items = kanjiItems,
                    key = { it.id },
                    contentType = { "kanji_card" }
                ) { kanji ->
                    KanjiCard(
                        kanji = kanji,
                        isSaved = kanji.character in savedJapaneseSet,
                        onSpeak = onSpeakJapanese,
                        onBookmark = {
                            onBookmarkItem(
                                kanji.character,
                                "On: ${kanji.onyomi} | Kun: ${kanji.kunyomi}",
                                kanji.meaningId,
                                "KANJI",
                                kanji.level,
                                "Contoh: ${kanji.exampleJp} (${kanji.exampleReading}) = ${kanji.exampleMeaning}"
                            )
                        }
                    )
                }
                1 -> items(
                    items = vocabItems,
                    key = { it.id },
                    contentType = { "vocab_card" }
                ) { vocab ->
                    VocabCard(
                        vocab = vocab,
                        isSaved = vocab.japanese in savedJapaneseSet,
                        onSpeak = onSpeakJapanese,
                        onBookmark = {
                            onBookmarkItem(
                                vocab.japanese,
                                "${vocab.reading} (${vocab.romaji})",
                                vocab.meaningId,
                                "KOTOBA",
                                vocab.level,
                                vocab.exampleSentenceJp
                            )
                        }
                    )
                }
                else -> items(
                    items = grammarItems,
                    key = { it.id },
                    contentType = { "grammar_card" }
                ) { grammar ->
                    GrammarCard(
                        grammar = grammar,
                        isSaved = grammar.pattern in savedJapaneseSet,
                        onSpeak = onSpeakJapanese,
                        onBookmark = {
                            onBookmarkItem(
                                grammar.pattern,
                                grammar.reading,
                                grammar.meaningId,
                                "BUNPOU",
                                grammar.level,
                                "Rumus: ${grammar.formula}\n${grammar.exampleJp}"
                            )
                        }
                    )
                }
            }
        }

        item {
            LessonCompleteButton(
                completed = lessonId in completedLessonIds,
                label = if (lessonId in completedLessonIds) "Materi Inti JLPT $selectedLevel Selesai" else "Tandai JLPT $selectedLevel Selesai (+30 XP)",
                onClick = { onToggleLessonCompleted(lessonId) },
                testTagName = "complete_$lessonId"
            )
        }
    }
}

@Composable
private fun JftBasicSection(
    query: String,
    onClearSearch: () -> Unit,
    completedLessonIds: List<String>,
    savedJapaneseSet: Set<String>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkItem: (String, String, String, String, String, String) -> Unit
) {
    val q = query.trim().lowercase()
    val modules = remember(q) {
        if (q.isEmpty()) JftSswCurriculum.jftModules
        else JftSswCurriculum.jftModules.filter { mod ->
            mod.title.lowercase().contains(q) ||
                mod.descriptionId.lowercase().contains(q) ||
                mod.keyExpressions.any { it.japanese.contains(q) || it.meaningId.lowercase().contains(q) }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    LevelBadge(text = "JFT-BASIC A2 • IRODORI")
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Syarat Bahasa Visa Tokutei Ginou",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Target lulus >= 200/250 poin dalam 4 bagian CBT (Moji-Goi, Kaiwa, Choukai, Dokkai).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (modules.isEmpty()) {
            item {
                EmptyDojoCard(
                    icon = Icons.Outlined.SearchOff,
                    title = "Materi JFT tidak ditemukan",
                    body = "Coba hapus pencarian untuk melihat 8 modul lengkap JFT-Basic.",
                    action = {
                        OutlinedButton(
                            onClick = onClearSearch,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                        ) { Text("Reset Pencarian") }
                    }
                )
            }
        } else {
            items(modules, key = { it.id }, contentType = { "jft_module" }) { mod ->
                val done = mod.id in completedLessonIds
                SketchCard(
                    cornerRadius = 14.dp,
                    shadowOffset = 3.dp,
                    borderColor = if (done) MatchaGreen else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LevelBadge(text = mod.sectionTag)
                            IconButton(
                                onClick = { onToggleLessonCompleted(mod.id) },
                                modifier = Modifier.testTag("toggle_${mod.id}")
                            ) {
                                Icon(
                                    imageVector = if (done) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                    contentDescription = if (done) "Modul selesai" else "Tandai modul selesai",
                                    tint = if (done) MatchaGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        val topicRomaji = remember(mod.topicJp) {
                            JapaneseReadingHelper.readingForJapanese(mod.topicJp)
                        }
                        Text(text = mod.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = mod.topicJp,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (!topicRomaji.isNullOrBlank()) {
                                Text(
                                    text = topicRomaji,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontStyle = FontStyle.Italic
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Text(
                            text = mod.descriptionId,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        mod.keyExpressions.forEach { vocab ->
                            VocabCard(
                                vocab = vocab,
                                isSaved = vocab.japanese in savedJapaneseSet,
                                onSpeak = onSpeakJapanese,
                                onBookmark = {
                                    onBookmarkItem(
                                        vocab.japanese,
                                        "${vocab.reading} (${vocab.romaji})",
                                        vocab.meaningId,
                                        "JFT",
                                        "JFT_A2",
                                        vocab.exampleSentenceJp
                                    )
                                }
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Outlined.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = mod.tipsId,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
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
private fun SswSection(
    query: String,
    onClearSearch: () -> Unit,
    completedLessonIds: List<String>,
    savedJapaneseSet: Set<String>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkItem: (String, String, String, String, String, String) -> Unit,
    onOpenMensetsu: () -> Unit = {}
) {
    var selectedSectorIdx by remember { mutableIntStateOf(0) }
    val sectors = JftSswCurriculum.sswSectors
    val activeSector = sectors[selectedSectorIdx.coerceIn(0, sectors.lastIndex)]
    val q = query.trim().lowercase()
    val filteredVocab = remember(activeSector, q) {
        if (q.isEmpty()) activeSector.vocabList
        else activeSector.vocabList.filter {
            it.japanese.contains(q) || it.reading.contains(q) || it.meaningId.lowercase().contains(q)
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sectors.indices.toList()) { idx ->
                    val s = sectors[idx]
                    FilterChip(
                        selected = idx == selectedSectorIdx,
                        onClick = { selectedSectorIdx = idx },
                        label = { Text(s.titleId.substringBefore(" (")) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = idx == selectedSectorIdx,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("ssw_sector_chip_$idx")
                    )
                }
            }
        }

        item {
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                val sectorRomaji = remember(activeSector.titleJp) {
                    JapaneseReadingHelper.readingForJapanese(activeSector.titleJp)
                }
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    LevelBadge(text = activeSector.titleJp)
                    if (!sectorRomaji.isNullOrBlank()) {
                        Text(
                            text = sectorRomaji,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = MonoFontFamily,
                                fontStyle = FontStyle.Italic
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Text(
                        text = activeSector.titleId,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = activeSector.descriptionId,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = activeSector.examInfo,
                        style = MaterialTheme.typography.labelSmall,
                        color = MatchaGreen
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onOpenMensetsu,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("ssw_open_mensetsu_cta")
                    ) {
                        Text(
                            text = "Buka Template Mensetsu (面接) Bidang Ini",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        if (filteredVocab.isEmpty()) {
            item {
                EmptyDojoCard(
                    icon = Icons.Outlined.SearchOff,
                    title = "Istilah SSW tidak ditemukan",
                    body = "Coba kata kunci lain atau pilih sektor kerja SSW lainnya.",
                    action = {
                        OutlinedButton(
                            onClick = onClearSearch,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline)
                        ) { Text("Reset Pencarian") }
                    }
                )
            }
        } else {
            items(filteredVocab, key = { it.id }, contentType = { "ssw_vocab" }) { vocab ->
                VocabCard(
                    vocab = vocab,
                    isSaved = vocab.japanese in savedJapaneseSet,
                    onSpeak = onSpeakJapanese,
                    onBookmark = {
                        onBookmarkItem(
                            vocab.japanese,
                            "${vocab.reading} (${vocab.romaji})",
                            vocab.meaningId,
                            "SSW",
                            "SSW",
                            vocab.exampleSentenceJp
                        )
                    }
                )
            }
        }

        item {
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Frasa SOP & Keselamatan Kerja",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    activeSector.safetyPhrases.forEach { (jp, idMeaning) ->
                        val phraseRomaji = remember(jp) {
                            JapaneseReadingHelper.readingForJapanese(jp)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSpeakJapanese(jp, false) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(text = jp, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                    if (!phraseRomaji.isNullOrBlank()) {
                                        Text(
                                            text = phraseRomaji,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = MonoFontFamily,
                                                fontStyle = FontStyle.Italic
                                            ),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(text = idMeaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onSpeakJapanese(jp, false) }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "Putar frasa SOP",
                                        tint = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            LessonCompleteButton(
                completed = activeSector.id in completedLessonIds,
                label = if (activeSector.id in completedLessonIds) "Bidang SSW Selesai" else "Tandai Bidang SSW Selesai (+30 XP)",
                onClick = { onToggleLessonCompleted(activeSector.id) },
                testTagName = "complete_${activeSector.id}"
            )
        }
    }
}

@Composable
private fun KanjiCard(
    kanji: KanjiEntry,
    isSaved: Boolean,
    onSpeak: (String, Boolean) -> Unit,
    onBookmark: () -> Unit
) {
    val onyomiRomaji = remember(kanji.onyomi) { JapaneseReadingHelper.kanaToRomaji(kanji.onyomi) }
    val kunyomiRomaji = remember(kanji.kunyomi) { JapaneseReadingHelper.kanaToRomaji(kanji.kunyomi) }
    val exampleRomaji = remember(kanji.exampleReading) { JapaneseReadingHelper.kanaToRomaji(kanji.exampleReading) }

    SketchCard(
        cornerRadius = 13.dp,
        shadowOffset = 2.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .size(66.dp)
                        .clip(LearnExampleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.2.dp, MaterialTheme.colorScheme.outline, LearnExampleShape)
                        .clickable { onSpeak(kanji.exampleJp, false) }
                ) {
                    Text(
                        text = kanji.character,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = onyomiRomaji.substringBefore(" / "),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = kanji.meaningId, style = MaterialTheme.typography.titleMedium)
                        LevelBadge(text = "${kanji.strokes} gor")
                    }
                    Text(
                        text = "On: ${kanji.onyomi} ($onyomiRomaji)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (kanji.kunyomi != "—") {
                        Text(
                            text = "Kun: ${kanji.kunyomi} ($kunyomiRomaji)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${kanji.exampleJp}  (${kanji.exampleReading} • $exampleRomaji)",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Arti contoh: ${kanji.exampleMeaning}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            StudyActionBar(
                japaneseText = kanji.exampleJp,
                isBookmarked = isSaved,
                onSpeak = onSpeak,
                onBookmark = onBookmark,
                tagPrefix = "kanji_${kanji.id}"
            )
        }
    }
}

@Composable
private fun VocabCard(
    vocab: VocabEntry,
    isSaved: Boolean,
    onSpeak: (String, Boolean) -> Unit,
    onBookmark: () -> Unit
) {
    val sentenceRomaji = remember(vocab.exampleSentenceJp) {
        JapaneseReadingHelper.readingForJapanese(vocab.exampleSentenceJp)
    }
    val exampleBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    val exampleBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    SketchCard(
        cornerRadius = 13.dp,
        shadowOffset = 2.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vocab.japanese,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${vocab.reading}  •  ${vocab.romaji}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                LevelBadge(text = vocab.level)
            }
            Text(
                text = vocab.meaningId,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(LearnExampleShape)
                    .background(exampleBg)
                    .border(1.dp, exampleBorder, LearnExampleShape)
                    .clickable { onSpeak(vocab.exampleSentenceJp, false) }
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(text = vocab.exampleSentenceJp, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                if (!sentenceRomaji.isNullOrBlank()) {
                    Text(
                        text = sentenceRomaji,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = MonoFontFamily,
                            fontStyle = FontStyle.Italic
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(text = vocab.exampleSentenceId, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StudyActionBar(
                japaneseText = vocab.japanese,
                isBookmarked = isSaved,
                onSpeak = onSpeak,
                onBookmark = onBookmark,
                tagPrefix = "vocab_${vocab.id}"
            )
        }
    }
}

@Composable
private fun GrammarCard(
    grammar: GrammarEntry,
    isSaved: Boolean,
    onSpeak: (String, Boolean) -> Unit,
    onBookmark: () -> Unit
) {
    val exampleRomaji = remember(grammar.exampleJp) {
        JapaneseReadingHelper.readingForJapanese(grammar.exampleJp)
    }
    val formulaBg = MaterialTheme.colorScheme.surfaceVariant
    val formulaBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    val exampleBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    val exampleBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)

    SketchCard(
        cornerRadius = 13.dp,
        shadowOffset = 2.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = grammar.pattern, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                if (grammar.reading.isNotBlank()) {
                    Text(
                        text = grammar.reading,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(text = grammar.meaningId, style = MaterialTheme.typography.titleSmall)
            Box(
                modifier = Modifier
                    .background(formulaBg, LearnFormulaShape)
                    .border(1.dp, formulaBorder, LearnFormulaShape)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Rumus: ${grammar.formula}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = grammar.explanationId,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(LearnExampleShape)
                    .background(exampleBg)
                    .border(1.dp, exampleBorder, LearnExampleShape)
                    .clickable { onSpeak(grammar.exampleJp, false) }
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(text = grammar.exampleJp, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                if (!exampleRomaji.isNullOrBlank()) {
                    Text(
                        text = exampleRomaji,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = MonoFontFamily,
                            fontStyle = FontStyle.Italic
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(text = grammar.exampleId, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            StudyActionBar(
                japaneseText = grammar.exampleJp,
                isBookmarked = isSaved,
                onSpeak = onSpeak,
                onBookmark = onBookmark,
                tagPrefix = "grammar_${grammar.id}"
            )
        }
    }
}

@Composable
private fun LessonCompleteButton(
    completed: Boolean,
    label: String,
    onClick: () -> Unit,
    testTagName: String
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (completed) MatchaGreen else MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ),
        border = BorderStroke(1.3.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag(testTagName)
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}
