package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.JftSswCurriculum
import com.example.data.curriculum.JlptCurriculum
import com.example.data.curriculum.KanaCurriculum
import com.example.data.model.GrammarEntry
import com.example.data.model.KanaChar
import com.example.data.model.KanjiEntry
import com.example.data.model.StudyCard
import com.example.data.model.VocabEntry
import com.example.ui.components.AudioSpeakButtons
import com.example.ui.components.BookmarkFlashcardButton
import com.example.ui.components.LevelBadge
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ToriiVermilion

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LearnScreen(
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    completedLessonIds: List<String>,
    savedCards: List<StudyCard>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkItem: (japanese: String, reading: String, meaning: String, category: String, level: String, note: String) -> Unit
) {
    val tabs = listOf("Kana", "JLPT N5–N1", "JFT-Basic", "SSW Kerja")
    var searchQuery by remember { mutableStateOf("") }
    val savedJapaneseSet = remember(savedCards) { savedCards.map { it.japanese }.toSet() }

    Column(modifier = Modifier.fillMaxSize()) {
        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex.coerceIn(0, tabs.lastIndex),
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { onSelectTab(index) },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    modifier = Modifier.testTag("learn_tab_$index")
                )
            }
        }

        // Quick Search Bar for JLPT / JFT / SSW
        if (selectedTabIndex > 0) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Cari kanji, kosakata, bunpou, atau arti...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Cari materi") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .testTag("learn_search_input")
            )
        }

        when (selectedTabIndex) {
            0 -> KanaMasterSection(
                completedLessonIds = completedLessonIds,
                onToggleLessonCompleted = onToggleLessonCompleted,
                onSpeakJapanese = onSpeakJapanese
            )
            1 -> JlptSection(
                query = searchQuery,
                completedLessonIds = completedLessonIds,
                savedJapaneseSet = savedJapaneseSet,
                onToggleLessonCompleted = onToggleLessonCompleted,
                onSpeakJapanese = onSpeakJapanese,
                onBookmarkItem = onBookmarkItem
            )
            2 -> JftBasicSection(
                query = searchQuery,
                completedLessonIds = completedLessonIds,
                savedJapaneseSet = savedJapaneseSet,
                onToggleLessonCompleted = onToggleLessonCompleted,
                onSpeakJapanese = onSpeakJapanese,
                onBookmarkItem = onBookmarkItem
            )
            else -> SswSection(
                query = searchQuery,
                completedLessonIds = completedLessonIds,
                savedJapaneseSet = savedJapaneseSet,
                onToggleLessonCompleted = onToggleLessonCompleted,
                onSpeakJapanese = onSpeakJapanese,
                onBookmarkItem = onBookmarkItem
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KanaMasterSection(
    completedLessonIds: List<String>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit
) {
    var showKatakana by remember { mutableStateOf(false) }
    var kanaGroup by remember { mutableIntStateOf(0) } // 0=Seion, 1=Dakuten, 2=Yoon
    var selectedKana by remember { mutableStateOf<KanaChar>(KanaCurriculum.seionList.first()) }

    val activeList = when (kanaGroup) {
        0 -> KanaCurriculum.seionList
        1 -> KanaCurriculum.dakutenList
        else -> KanaCurriculum.yoonList
    }
    val lessonId = when (kanaGroup) {
        0 -> "kana_seion"
        1 -> "kana_dakuten"
        else -> "kana_yoon"
    }
    val isCompleted = lessonId in completedLessonIds

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Script & Group Switchers
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !showKatakana,
                    onClick = { showKatakana = false },
                    label = { Text("ひらがな Hiragana") },
                    modifier = Modifier.testTag("kana_mode_hiragana")
                )
                FilterChip(
                    selected = showKatakana,
                    onClick = { showKatakana = true },
                    label = { Text("カタカナ Katakana") },
                    modifier = Modifier.testTag("kana_mode_katakana")
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Dasar (46)", "Dakuten (23)", "Yoon (14)").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = kanaGroup == idx,
                        onClick = { kanaGroup = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                }
            }
        }

        // Selected Kana Detail Banner with Audio & Mnemonic
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { onSpeakJapanese(selectedKana.hiragana, false) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (showKatakana) selectedKana.katakana else selectedKana.hiragana,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = selectedKana.romaji.uppercase(),
                                style = MaterialTheme.typography.headlineSmall.copy(fontFamily = MonoFontFamily),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            LevelBadge(
                                text = "${selectedKana.hiragana} / ${selectedKana.katakana}",
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tips hafal: ${selectedKana.mnemonic}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    AudioSpeakButtons(
                        japaneseText = selectedKana.hiragana,
                        onSpeak = onSpeakJapanese,
                        showSlowButton = false,
                        tagPrefix = "kana_detail"
                    )
                }
            }
        }

        // Interactive Kana Grid (5 columns via FlowRow)
        item {
            Text(
                text = "Ketuk huruf untuk mendengar pelafalan Jepang asli:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                activeList.forEach { kana ->
                    val isSelected = kana.id == selectedKana.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) ToriiVermilion else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .width(62.dp)
                            .height(68.dp)
                            .clickable {
                                selectedKana = kana
                                onSpeakJapanese(kana.hiragana, false)
                            }
                            .testTag("kana_cell_${kana.romaji}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = if (showKatakana) kana.katakana else kana.hiragana,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = kana.romaji,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily),
                                color = if (isSelected) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Mark Kana Group Complete Button
        item {
            LessonCompleteButton(
                completed = isCompleted,
                label = if (isCompleted) "Modul Kana Ini Sudah Selesai" else "Tandai Modul Kana Selesai (+30 XP)",
                onClick = { onToggleLessonCompleted(lessonId) },
                testTagName = "complete_$lessonId"
            )
        }
    }
}

@Composable
private fun JlptSection(
    query: String,
    completedLessonIds: List<String>,
    savedJapaneseSet: Set<String>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkItem: (String, String, String, String, String, String) -> Unit
) {
    var selectedLevel by remember { mutableStateOf("N5") }
    var subCategory by remember { mutableIntStateOf(0) } // 0=Kanji, 1=Kotoba, 2=Bunpou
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

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(JlptCurriculum.levels) { lvl ->
                    FilterChip(
                        selected = selectedLevel == lvl,
                        onClick = { selectedLevel = lvl },
                        label = { Text("JLPT $lvl") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("jlpt_level_$lvl")
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Kanji (${kanjiItems.size})", "Kotoba (${vocabItems.size})", "Bunpou (${grammarItems.size})").forEachIndexed { idx, label ->
                    FilterChip(
                        selected = subCategory == idx,
                        onClick = { subCategory = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                }
            }
        }

        when (subCategory) {
            0 -> items(kanjiItems, key = { it.id }) { kanji ->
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
            1 -> items(vocabItems, key = { it.id }) { vocab ->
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
            else -> items(grammarItems, key = { it.id }) { grammar ->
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
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Standar JFT-Basic A2 (Japan Foundation)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Syarat bahasa resmi Visa SSW / Tokutei Ginou. Target skor minimal 200 dari 250 poin dalam 4 sesi CBT berbasis materi Irodori.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        items(modules, key = { it.id }) { mod ->
            val done = mod.id in completedLessonIds
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, if (done) MatchaGreen else MaterialTheme.colorScheme.outlineVariant),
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
                    Text(text = mod.title, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = mod.topicJp,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ToriiVermilion,
                        fontWeight = FontWeight.SemiBold
                    )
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
                        color = KintsugiGold.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Filled.Lightbulb,
                                contentDescription = null,
                                tint = KintsugiGold,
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

@Composable
private fun SswSection(
    query: String,
    completedLessonIds: List<String>,
    savedJapaneseSet: Set<String>,
    onToggleLessonCompleted: (String) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkItem: (String, String, String, String, String, String) -> Unit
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
                            selectedContainerColor = MatchaGreen,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("ssw_sector_chip_$idx")
                    )
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "${activeSector.titleId} • ${activeSector.titleJp}",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeSector.descriptionId,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LevelBadge(
                        text = activeSector.examInfo,
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            Text(
                text = "Kosakata Wajib Bidang ${activeSector.titleId.substringBefore(" (")}",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(filteredVocab, key = { it.id }) { vocab ->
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

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = ToriiVermilion,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Frasa SOP & Keselamatan Kerja",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    activeSector.safetyPhrases.forEach { (jp, idMeaning) ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSpeakJapanese(jp, false) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = jp, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text(text = idMeaning, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                AudioSpeakButtons(japaneseText = jp, onSpeak = onSpeakJapanese)
                            }
                        }
                    }
                }
            }
        }

        item {
            LessonCompleteButton(
                completed = activeSector.id in completedLessonIds,
                label = if (activeSector.id in completedLessonIds) "Bidang SSW Ini Selesai" else "Tandai Bidang SSW Selesai (+30 XP)",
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
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable { onSpeak(kanji.exampleJp, false) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = kanji.character,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(text = kanji.meaningId, style = MaterialTheme.typography.titleMedium)
                    LevelBadge(text = "${kanji.strokes} goresan")
                }
                Text(
                    text = "On: ${kanji.onyomi}  •  Kun: ${kanji.kunyomi}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${kanji.exampleJp} (${kanji.exampleReading}) — ${kanji.exampleMeaning}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AudioSpeakButtons(japaneseText = kanji.exampleJp, onSpeak = onSpeak)
                BookmarkFlashcardButton(isSaved = isSaved, onClick = onBookmark)
            }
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
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = vocab.japanese,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${vocab.reading}  •  ${vocab.romaji}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily),
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AudioSpeakButtons(
                        japaneseText = vocab.japanese,
                        onSpeak = onSpeak,
                        showSlowButton = true
                    )
                    BookmarkFlashcardButton(isSaved = isSaved, onClick = onBookmark)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = vocab.meaningId,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(6.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSpeak(vocab.exampleSentenceJp, false) }
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(text = vocab.exampleSentenceJp, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    Text(text = vocab.exampleSentenceId, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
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
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = grammar.pattern, style = MaterialTheme.typography.titleLarge, color = ToriiVermilion)
                    Text(text = grammar.meaningId, style = MaterialTheme.typography.titleSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AudioSpeakButtons(japaneseText = grammar.exampleJp, onSpeak = onSpeak)
                    BookmarkFlashcardButton(isSaved = isSaved, onClick = onBookmark)
                }
            }
            LevelBadge(
                text = "Rumus: ${grammar.formula}",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = grammar.explanationId,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSpeak(grammar.exampleJp, false) }
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(text = grammar.exampleJp, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    Text(text = grammar.exampleId, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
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
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (completed) MatchaGreen else MaterialTheme.colorScheme.primary,
            contentColor = Color.White
        ),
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
