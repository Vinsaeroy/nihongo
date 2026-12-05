package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.MensetsuProfileInput
import com.example.data.curriculum.MensetsuScriptGenerator
import com.example.data.curriculum.SswMensetsuBank
import com.example.ui.components.BookmarkFlashcardButton
import com.example.ui.components.LevelBadge
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ToriiVermilion

/**
 * Modul Template Mensetsu Lengkap untuk 6 Bidang SSW (termasuk Pengolahan Makanan).
 * Dilengkapi pengisian profil lengkap: Nama Lengkap, Nama Panggilan (〇〇と呼んでください),
 * Usia, Kota Asal, Hobi (pilihan cepat JP + ketik bebas), Keluarga & Restu, Pendidikan/Pengalaman,
 * 6 Q&A mendalam, 2 Gyaku-Shitsumon, audio pelan/normal, salin, dan simpan flashcard.
 */
@Composable
fun SswMensetsuSection(
    savedJapaneseSet: Set<String>,
    onSpeakJapanese: (String, Boolean) -> Unit,
    isAudioPlaying: Boolean = false,
    onStopAudio: () -> Unit = {},
    onBookmarkItem: (japanese: String, reading: String, meaning: String, category: String, level: String, note: String) -> Unit
) {
    val templates = SswMensetsuBank.templates
    var selectedIdx by remember { mutableIntStateOf(0) }
    var candidateName by remember { mutableStateOf("") }
    var candidateNickname by remember { mutableStateOf("") }
    var candidateAge by remember { mutableStateOf("23") }
    var candidateCity by remember { mutableStateOf("") }
    var selectedHobbyIdx by remember { mutableIntStateOf(0) }
    var customHobbyJp by remember { mutableStateOf("") }
    var selectedFamilyIdx by remember { mutableIntStateOf(0) }
    var selectedBgIdx by remember { mutableIntStateOf(0) }
    var variationSeed by remember { mutableLongStateOf(MensetsuScriptGenerator.createFreshSeed()) }
    var conciseMode by remember { mutableStateOf(true) }
    var copiedLabel by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current

    val hobbyPreset = SswMensetsuBank.hobbyPresets[selectedHobbyIdx.coerceIn(0, SswMensetsuBank.hobbyPresets.lastIndex)]
    val familyPreset = SswMensetsuBank.familyPresets[selectedFamilyIdx.coerceIn(0, SswMensetsuBank.familyPresets.lastIndex)]
    val bgPreset = SswMensetsuBank.backgroundPresets[selectedBgIdx.coerceIn(0, SswMensetsuBank.backgroundPresets.lastIndex)]

    val customHobbyClean = customHobbyJp.trim()
    val profileInput = remember(
        candidateName,
        candidateNickname,
        candidateAge,
        candidateCity,
        hobbyPreset,
        customHobbyClean,
        familyPreset,
        bgPreset
    ) {
        MensetsuProfileInput(
            fullName = candidateName,
            nickname = candidateNickname,
            age = candidateAge,
            city = candidateCity,
            hobbyJp = customHobbyClean.ifEmpty { hobbyPreset.jp },
            hobbyReading = customHobbyClean.ifEmpty { hobbyPreset.reading },
            hobbyRomaji = customHobbyClean.ifEmpty { hobbyPreset.romaji },
            hobbyId = customHobbyClean.ifEmpty { hobbyPreset.meaningId },
            familyJp = familyPreset.jp,
            familyReading = familyPreset.reading,
            familyRomaji = familyPreset.romaji,
            familyId = familyPreset.meaningId,
            backgroundJp = bgPreset.jp,
            backgroundReading = bgPreset.reading,
            backgroundRomaji = bgPreset.romaji,
            backgroundId = bgPreset.meaningId
        )
    }

    val active = templates[selectedIdx.coerceIn(0, templates.lastIndex)]
    val generated = remember(active.sectorCode, profileInput, variationSeed, conciseMode) {
        MensetsuScriptGenerator.generate(
            template = active,
            profile = profileInput,
            seed = variationSeed,
            conciseMode = conciseMode
        )
    }
    val introJp = generated.intro.jp
    val introRead = generated.intro.reading
    val introRom = generated.intro.romaji
    val introId = generated.intro.meaningId

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("mensetsu_list")
    ) {
        // 1. Pemilih 6 Bidang SSW (termasuk Pengolahan Makanan)
        item(key = "sector_picker") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(templates.indices.toList()) { idx ->
                    val t = templates[idx]
                    FilterChip(
                        selected = idx == selectedIdx,
                        onClick = {
                            selectedIdx = idx
                            copiedLabel = null
                            onStopAudio()
                        },
                        label = { Text(t.sectorLabel.substringBefore(" (")) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = idx == selectedIdx,
                            borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                        ),
                        modifier = Modifier.testTag("mensetsu_sector_chip_$idx")
                    )
                }
            }
        }

        // 2. Banner Strategi & Kontrol Generator Unik Ringkas
        item(key = "sector_banner_${active.sectorCode}") {
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LevelBadge(text = active.sectorJp)
                        LevelBadge(
                            text = "VERSI UNIK ${generated.variationCode}",
                            containerColor = MatchaGreen.copy(alpha = 0.16f),
                            contentColor = MatchaGreen
                        )
                    }
                    Text(
                        text = "Template Mensetsu • ${active.sectorLabel}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = active.passRateFormulaId,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    SketchDivider()
                    Text(
                        text = "Gaya Naskah (Otomatis Berbeda Tiap Pengguna & Tiap Generate):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = conciseMode,
                            onClick = {
                                conciseMode = true
                                copiedLabel = null
                                onStopAudio()
                            },
                            label = {
                                Text(
                                    "Ringkas & Berkesan (35 dtk)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("mensetsu_mode_concise")
                        )
                        FilterChip(
                            selected = !conciseMode,
                            onClick = {
                                conciseMode = false
                                copiedLabel = null
                                onStopAudio()
                            },
                            label = {
                                Text(
                                    "Lebih Detail (60 dtk)",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("mensetsu_mode_detail")
                        )
                    }
                    Button(
                        onClick = {
                            variationSeed = MensetsuScriptGenerator.createFreshSeed()
                            copiedLabel = null
                            onStopAudio()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("mensetsu_regenerate_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Generate Versi Unik Baru (${generated.variationCode})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 3. Form Personalisasi Lengkap (Nama Lengkap, Panggilan, Usia, Kota, Hobi, Keluarga, Pendidikan)
        item(key = "personalizer_form") {
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 2.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Isi Data Diri Lengkap (Otomatis Masuk Naskah)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = candidateName,
                            onValueChange = { candidateName = it },
                            label = { Text("Nama Lengkap") },
                            placeholder = { Text("リファ・プラタマ / Budi") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.outline,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .weight(1.35f)
                                .testTag("mensetsu_input_name")
                        )
                        OutlinedTextField(
                            value = candidateAge,
                            onValueChange = { candidateAge = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("Umur") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.outline,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .weight(0.6f)
                                .testTag("mensetsu_input_age")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = candidateNickname,
                            onValueChange = { candidateNickname = it },
                            label = { Text("Nama Panggilan") },
                            placeholder = { Text("リファ / Budi") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.outline,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mensetsu_input_nickname")
                        )
                        OutlinedTextField(
                            value = candidateCity,
                            onValueChange = { candidateCity = it },
                            label = { Text("Asal Kota/Provinsi") },
                            placeholder = { Text("バンドン / Jawa") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.outline,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mensetsu_input_city")
                        )
                    }

                    SketchDivider()
                    Text(
                        text = "Hobi Anda (趣味) — Pilih Cepat atau Ketik Sendiri:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SswMensetsuBank.hobbyPresets.indices.toList()) { idx ->
                            val opt = SswMensetsuBank.hobbyPresets[idx]
                            val selected = idx == selectedHobbyIdx && customHobbyClean.isEmpty()
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedHobbyIdx = idx
                                    customHobbyJp = ""
                                },
                                label = { Text(opt.labelId, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("mensetsu_hobby_$idx")
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customHobbyJp,
                        onValueChange = { customHobbyJp = it },
                        label = { Text("Atau ketik hobi lain (opsional)") },
                        placeholder = { Text("Contoh: 釣り (memancing) / ギター") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.outline,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mensetsu_input_custom_hobby")
                    )

                    Text(
                        text = "Keluarga & Restu (家族):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SswMensetsuBank.familyPresets.indices.toList()) { idx ->
                            val opt = SswMensetsuBank.familyPresets[idx]
                            FilterChip(
                                selected = idx == selectedFamilyIdx,
                                onClick = { selectedFamilyIdx = idx },
                                label = { Text(opt.labelId, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("mensetsu_family_$idx")
                            )
                        }
                    }

                    Text(
                        text = "Kesan / Keunggulan Pribadi (自己PR・Nilai Jual Utama):",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SswMensetsuBank.backgroundPresets.indices.toList()) { idx ->
                            val opt = SswMensetsuBank.backgroundPresets[idx]
                            FilterChip(
                                selected = idx == selectedBgIdx,
                                onClick = { selectedBgIdx = idx },
                                label = { Text(opt.labelId, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("mensetsu_bg_$idx")
                            )
                        }
                    }

                    if (!copiedLabel.isNullOrBlank()) {
                        Text(
                            text = "✓ $copiedLabel berhasil disalin ke clipboard!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MatchaGreen
                        )
                    }
                }
            }
        }

        // 4. Script Jikoshoukai Pembuka Ringkas/Detail & Unik
        item(key = "intro_${active.sectorCode}") {
            MensetsuScriptBlockCard(
                badge = if (conciseMode) {
                    "1. JIKOSHOUKAI RINGKAS (35 DTK) • ${generated.variationCode}"
                } else {
                    "1. JIKOSHOUKAI DETAIL (60 DTK) • ${generated.variationCode}"
                },
                title = if (conciseMode) {
                    "Perkenalan Singkat, Sopan & Berkesan (4 Kalimat Padat)"
                } else {
                    "Perkenalan Lengkap (Keluarga, Latar Belakang, Hobi & Tekad)"
                },
                jpText = introJp,
                readingText = introRead,
                romajiText = introRom,
                meaningId = introId,
                tipText = "Tersenyumlah 2 detik sebelum berbicara, ucapkan dengan tempo stabil tanpa terburu-buru, dan bungkuk sopan (~30°) saat menutup dengan 「よろしくお願いいたします」. Tekan 'Generate Versi Unik Baru' kapan saja untuk susunan kalimat baru yang berbeda dari peserta lain.",
                isSaved = introJp in savedJapaneseSet,
                isAudioPlaying = isAudioPlaying,
                onSpeakSlow = { onSpeakJapanese(introJp, true) },
                onSpeakNormal = { onSpeakJapanese(introJp, false) },
                onStopAudio = onStopAudio,
                onCopy = {
                    clipboard.setText(AnnotatedString("$introJp\n\n$introRom\n\n$introId"))
                    copiedLabel = "Naskah Jikoshoukai ${active.sectorLabel} (${generated.variationCode})"
                },
                onBookmark = {
                    onBookmarkItem(
                        introJp,
                        introRom,
                        "Jikoshoukai Mensetsu ${active.sectorLabel}: $introId",
                        "SSW",
                        "SSW",
                        introRead
                    )
                }
            )
        }

        // 5. 6 Pertanyaan Wajib Pewawancara (termasuk Hobi/Hari Libur & Target 5 Tahun)
        item(key = "qa_header_${active.sectorCode}") {
            Text(
                text = "2. ${active.qaList.size} Pertanyaan Wajib & Jawaban Unik (${generated.variationCode})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(active.qaList, key = { it.id }) { qa ->
            val generatedQa = generated.qaAnswers[qa.id]
            val ansJp = generatedQa?.jp ?: SswMensetsuBank.formatPersonal(qa.answerJp, profileInput)
            val ansRead = generatedQa?.reading ?: SswMensetsuBank.formatPersonal(qa.answerReading, profileInput)
            val ansRom = generatedQa?.romaji ?: SswMensetsuBank.formatPersonal(qa.answerRomaji, profileInput)
            val ansId = generatedQa?.meaningId ?: SswMensetsuBank.formatPersonal(qa.answerId, profileInput)

            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LevelBadge(text = qa.tag)
                        BookmarkFlashcardButton(
                            isSaved = ansJp in savedJapaneseSet,
                            onClick = {
                                onBookmarkItem(
                                    ansJp,
                                    ansRom,
                                    "Mensetsu (${qa.questionId}): $ansId",
                                    "SSW",
                                    "SSW",
                                    "Tanya: ${qa.questionJp}"
                                )
                            },
                            testTagName = "bookmark_${qa.id}"
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("PERTANYAAN PEWAWANCARA:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(qa.questionJp, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(qa.questionReading, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                qa.questionRomaji,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily, fontStyle = FontStyle.Italic),
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text("“${qa.questionId}”", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("JAWABAN MODEL (KESAN TERBAIK):", style = MaterialTheme.typography.labelSmall, color = MatchaGreen, fontWeight = FontWeight.Bold)
                        Text(ansJp, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(ansRead, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            ansRom,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily, fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(ansId, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Surface(
                        color = KintsugiGold.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, KintsugiGold.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = KintsugiGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(qa.impressionTipId, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }

                    SketchDivider()
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isAudioPlaying) {
                            Button(
                                onClick = onStopAudio,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ToriiVermilion,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .height(40.dp)
                                    .testTag("mensetsu_qa_stop_${qa.id}")
                            ) {
                                Icon(Icons.Filled.StopCircle, contentDescription = "Berhenti putar audio", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Berhenti", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Button(
                                onClick = { onSpeakJapanese(ansJp, true) },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(40.dp)
                            ) {
                                Icon(Icons.Outlined.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Dengar Pelan", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        OutlinedButton(
                            onClick = { onSpeakJapanese(ansJp, false) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Normal", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString("Q: ${qa.questionJp}\nA: $ansJp\n($ansRom)"))
                                copiedLabel = "Jawaban ${qa.tag}"
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Salin jawaban", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Salin", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // 6. Dua Pilihan Gyaku-Shitsumon Unik (Pertanyaan Balik)
        item(key = "reverse_1_${active.sectorCode}") {
            val rev1 = generated.reverseQuestion1
            MensetsuScriptBlockCard(
                badge = "3A. GYAKU-SHITSUMON (OPSI 1)",
                title = "Saat Ditanya: 「何か質問はありますか？」",
                jpText = rev1.jp,
                readingText = rev1.reading,
                romajiText = rev1.romaji,
                meaningId = rev1.meaningId,
                tipText = "WAJIB bertanya minimal 1 pertanyaan balik! Menjawab 'tidak ada' membuat pewawancara mengira Anda kurang antusias.",
                isSaved = rev1.jp in savedJapaneseSet,
                isAudioPlaying = isAudioPlaying,
                onSpeakSlow = { onSpeakJapanese(rev1.jp, true) },
                onSpeakNormal = { onSpeakJapanese(rev1.jp, false) },
                onStopAudio = onStopAudio,
                onCopy = {
                    clipboard.setText(AnnotatedString("${rev1.jp}\n${rev1.romaji}"))
                    copiedLabel = "Pertanyaan Balik 1"
                },
                onBookmark = {
                    onBookmarkItem(
                        rev1.jp,
                        rev1.romaji,
                        "Pertanyaan Balik 1 (${active.sectorLabel}): ${rev1.meaningId}",
                        "SSW",
                        "SSW",
                        rev1.reading
                    )
                }
            )
        }

        item(key = "reverse_2_${active.sectorCode}") {
            val rev2 = generated.reverseQuestion2
            MensetsuScriptBlockCard(
                badge = "3B. GYAKU-SHITSUMON (OPSI 2)",
                title = "Alternatif Pertanyaan Balik Berkelas",
                jpText = rev2.jp,
                readingText = rev2.reading,
                romajiText = rev2.romaji,
                meaningId = rev2.meaningId,
                tipText = "Gunakan Opsi 2 ini jika pertanyaan Opsi 1 sudah dijelaskan oleh pewawancara sebelumnya.",
                isSaved = rev2.jp in savedJapaneseSet,
                isAudioPlaying = isAudioPlaying,
                onSpeakSlow = { onSpeakJapanese(rev2.jp, true) },
                onSpeakNormal = { onSpeakJapanese(rev2.jp, false) },
                onStopAudio = onStopAudio,
                onCopy = {
                    clipboard.setText(AnnotatedString("${rev2.jp}\n${rev2.romaji}"))
                    copiedLabel = "Pertanyaan Balik 2"
                },
                onBookmark = {
                    onBookmarkItem(
                        rev2.jp,
                        rev2.romaji,
                        "Pertanyaan Balik 2 (${active.sectorLabel}): ${rev2.meaningId}",
                        "SSW",
                        "SSW",
                        rev2.reading
                    )
                }
            )
        }

        // 7. Salam Penutup & Ojigi 45° (Unik & Ringkas)
        item(key = "closing_${active.sectorCode}") {
            val closing = generated.closing
            MensetsuScriptBlockCard(
                badge = "4. SALAM PENUTUP & OJIGI 45°",
                title = "Kesan Akhir yang Sopan & Profesional",
                jpText = closing.jp,
                readingText = closing.reading,
                romajiText = closing.romaji,
                meaningId = closing.meaningId,
                tipText = "Tunggu hingga pewawancara selesai berbicara, ucapkan salam penutup dengan senyum tulus, bungkuk sopan (~45°), dan jangan tutup Zoom duluan sebelum pewawancara menutup.",
                isSaved = closing.jp in savedJapaneseSet,
                isAudioPlaying = isAudioPlaying,
                onSpeakSlow = { onSpeakJapanese(closing.jp, true) },
                onSpeakNormal = { onSpeakJapanese(closing.jp, false) },
                onStopAudio = onStopAudio,
                onCopy = {
                    clipboard.setText(AnnotatedString("${closing.jp}\n${closing.romaji}"))
                    copiedLabel = "Salam Penutup"
                },
                onBookmark = {
                    onBookmarkItem(
                        closing.jp,
                        closing.romaji,
                        "Penutup Mensetsu ${active.sectorLabel}: ${closing.meaningId}",
                        "SSW",
                        "SSW",
                        closing.reading
                    )
                }
            )
        }

        // 8. Checklist Penilaian & Pantangan NG
        item(key = "checklist_${active.sectorCode}") {
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "5. Rahasia Penilaian User & Hal Wajib Dihindari",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    active.keyScoringPoints.forEach { point ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = MatchaGreen, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(point, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    SketchDivider()
                    Text(
                        text = "Pantangan (NG) yang Menurunkan Peluang Lolos:",
                        style = MaterialTheme.typography.labelMedium,
                        color = ToriiVermilion,
                        fontWeight = FontWeight.Bold
                    )
                    active.avoidNgPoints.forEach { ng ->
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = ToriiVermilion, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(ng, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MensetsuScriptBlockCard(
    badge: String,
    title: String,
    jpText: String,
    readingText: String,
    romajiText: String,
    meaningId: String,
    tipText: String,
    isSaved: Boolean,
    isAudioPlaying: Boolean,
    onSpeakSlow: () -> Unit,
    onSpeakNormal: () -> Unit,
    onStopAudio: () -> Unit,
    onCopy: () -> Unit,
    onBookmark: () -> Unit
) {
    SketchCard(
        cornerRadius = 14.dp,
        shadowOffset = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LevelBadge(text = badge)
                BookmarkFlashcardButton(
                    isSaved = isSaved,
                    onClick = onBookmark
                )
            }
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = jpText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                    Text(text = readingText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = romajiText,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily, fontStyle = FontStyle.Italic),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(text = meaningId, style = MaterialTheme.typography.bodyMedium)
            Surface(
                color = MatchaGreen.copy(alpha = 0.10f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MatchaGreen.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = MatchaGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = tipText, style = MaterialTheme.typography.bodySmall)
                }
            }
            SketchDivider()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isAudioPlaying) {
                    Button(
                        onClick = onStopAudio,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ToriiVermilion,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("mensetsu_block_stop_audio_btn")
                    ) {
                        Icon(Icons.Filled.StopCircle, contentDescription = "Berhenti putar audio", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Berhenti", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = onSpeakSlow,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Outlined.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Putar Pelan", style = MaterialTheme.typography.labelMedium)
                    }
                }
                OutlinedButton(
                    onClick = onSpeakNormal,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Normal", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = "Salin naskah", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Salin", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
