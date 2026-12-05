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
 * Modul Template Mensetsu (Wawancara User Jepang) untuk seluruh 5 sektor SSW.
 * Dilengkapi personalisasi nama/usia/kota otomatis, audio TTS normal & 0.7x,
 * salin naskah sekali ketuk, simpan ke Flashcard, dan panduan rahasia rate lolos tinggi.
 */
@Composable
fun SswMensetsuSection(
    savedJapaneseSet: Set<String>,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onBookmarkItem: (japanese: String, reading: String, meaning: String, category: String, level: String, note: String) -> Unit
) {
    val templates = SswMensetsuBank.templates
    var selectedIdx by remember { mutableIntStateOf(0) }
    var candidateName by remember { mutableStateOf("") }
    var candidateAge by remember { mutableStateOf("23") }
    var candidateCity by remember { mutableStateOf("") }
    var copiedLabel by remember { mutableStateOf<String?>(null) }
    val clipboard = LocalClipboardManager.current

    val active = templates[selectedIdx.coerceIn(0, templates.lastIndex)]
    val fmt: (String) -> String = { raw ->
        SswMensetsuBank.formatPersonal(raw, candidateName, candidateAge, candidateCity)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("mensetsu_list")
    ) {
        // 1. Pemilih 5 Bidang SSW
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(templates.indices.toList()) { idx ->
                    val t = templates[idx]
                    FilterChip(
                        selected = idx == selectedIdx,
                        onClick = {
                            selectedIdx = idx
                            copiedLabel = null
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

        // 2. Banner Strategi Lolos Mensetsu Bidang Aktif
        item {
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
                        LevelBadge(text = active.sectorJp)
                        LevelBadge(
                            text = "RATE LOLOS TINGGI",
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
                }
            }
        }

        // 3. Form Personalisasi Otomatis Naskah
        item {
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 2.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Personalisasi Naskah Anda (Otomatis Terisi)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = candidateName,
                            onValueChange = { candidateName = it },
                            label = { Text("Nama (Katakana/Latin)") },
                            placeholder = { Text("リファ / Budi") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.outline,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .testTag("mensetsu_input_name")
                        )
                        OutlinedTextField(
                            value = candidateAge,
                            onValueChange = { candidateAge = it.filter { c -> c.isDigit() }.take(2) },
                            label = { Text("Usia") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.outline,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                            ),
                            modifier = Modifier
                                .weight(0.65f)
                                .testTag("mensetsu_input_age")
                        )
                    }
                    OutlinedTextField(
                        value = candidateCity,
                        onValueChange = { candidateCity = it },
                        label = { Text("Asal Kota/Provinsi (opsional)") },
                        placeholder = { Text("ジャワ / Bandung / Surabaya") },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.outline,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mensetsu_input_city")
                    )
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

        // 4. Script Jikoshoukai Pembuka 60 Detik
        item {
            val introJp = fmt(active.introJp)
            val introRead = fmt(active.introReading)
            val introRom = fmt(active.introRomaji)
            val introId = fmt(active.introId)
            MensetsuScriptBlockCard(
                badge = "1. JIKOSHOUKAI PEMBUKA (60 DETIK)",
                title = "Perkenalan Diri Pemikat User Jepang",
                jpText = introJp,
                readingText = introRead,
                romajiText = introRom,
                meaningId = introId,
                tipText = "Tersenyumlah 2 detik sebelum mulai berbicara, jaga kontak mata ke lensa kamera, dan bungkukkan badan ringan (~30°) saat mengucapkan 「よろしくお願いいたします」.",
                isSaved = introJp in savedJapaneseSet,
                onSpeakNormal = { onSpeakJapanese(introJp, false) },
                onSpeakSlow = { onSpeakJapanese(introJp, true) },
                onCopy = {
                    clipboard.setText(AnnotatedString("$introJp\n\n$introRom\n\n$introId"))
                    copiedLabel = "Naskah Jikoshoukai ${active.sectorLabel}"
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

        // 5. Pertanyaan Wajib Penentu Kelulusan & Jawaban Model
        item {
            Text(
                text = "2. Pertanyaan Wajib & Jawaban Model Pewawancara",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(active.qaList, key = { it.id }) { qa ->
            val ansJp = fmt(qa.answerJp)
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
                                    qa.answerRomaji,
                                    "Mensetsu (${qa.questionId}): ${qa.answerId}",
                                    "SSW",
                                    "SSW",
                                    "Tanya: ${qa.questionJp}"
                                )
                            },
                            testTagName = "bookmark_${qa.id}"
                        )
                    }

                    // Kotak Pertanyaan User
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

                    // Jawaban Model
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("JAWABAN MODEL (KESAN TERBAIK):", style = MaterialTheme.typography.labelSmall, color = MatchaGreen, fontWeight = FontWeight.Bold)
                        Text(ansJp, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Text(qa.answerReading, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            qa.answerRomaji,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = MonoFontFamily, fontStyle = FontStyle.Italic),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(qa.answerId, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                    }

                    // Tips Pewawancara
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
                        Button(
                            onClick = { onSpeakJapanese(ansJp, false) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Dengar", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onSpeakJapanese(ansJp, true) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.height(40.dp)
                        ) {
                            Icon(Icons.Outlined.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("0.7x", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString("Q: ${qa.questionJp}\nA: $ansJp\n(${qa.answerRomaji})"))
                                copiedLabel = "Jawaban ${qa.tag}"
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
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

        // 6. Pertanyaan Balik Berkelas (Gyaku-Shitsumon)
        item {
            MensetsuScriptBlockCard(
                badge = "3. GYAKU-SHITSUMON (PERTANYAAN BALIK)",
                title = "Saat Ditanya: 「何か質問はありますか？」",
                jpText = active.reverseQuestionJp,
                readingText = active.reverseQuestionReading,
                romajiText = active.reverseQuestionRomaji,
                meaningId = active.reverseQuestionId,
                tipText = "WAJIB bertanya 1 pertanyaan balik! Menjawab 'tidak ada' sering membuat user merasa Anda kurang berminat. Pertanyaan persiapan kerja ini selalu menaikkan skor antusiasme!",
                isSaved = active.reverseQuestionJp in savedJapaneseSet,
                onSpeakNormal = { onSpeakJapanese(active.reverseQuestionJp, false) },
                onSpeakSlow = { onSpeakJapanese(active.reverseQuestionJp, true) },
                onCopy = {
                    clipboard.setText(AnnotatedString("${active.reverseQuestionJp}\n${active.reverseQuestionRomaji}"))
                    copiedLabel = "Pertanyaan Balik"
                },
                onBookmark = {
                    onBookmarkItem(
                        active.reverseQuestionJp,
                        active.reverseQuestionRomaji,
                        "Pertanyaan Balik Mensetsu ${active.sectorLabel}: ${active.reverseQuestionId}",
                        "SSW",
                        "SSW",
                        active.reverseQuestionReading
                    )
                }
            )
        }

        // 7. Penutup Berkesan (Closing & Ojigi)
        item {
            MensetsuScriptBlockCard(
                badge = "4. SALAM PENUTUP & OJIGI 45°",
                title = "Kesan Akhir yang Sopan & Profesional",
                jpText = active.closingJp,
                readingText = active.closingReading,
                romajiText = active.closingRomaji,
                meaningId = active.closingId,
                tipText = "Tunggu hingga pewawancara selesai berbicara, ucapkan salam penutup dengan senyum tulus, bungkuk sopan (~45°), dan jangan tutup Zoom duluan sebelum pewawancara menutup atau melambaikan tangan.",
                isSaved = active.closingJp in savedJapaneseSet,
                onSpeakNormal = { onSpeakJapanese(active.closingJp, false) },
                onSpeakSlow = { onSpeakJapanese(active.closingJp, true) },
                onCopy = {
                    clipboard.setText(AnnotatedString("${active.closingJp}\n${active.closingRomaji}"))
                    copiedLabel = "Salam Penutup"
                },
                onBookmark = {
                    onBookmarkItem(
                        active.closingJp,
                        active.closingRomaji,
                        "Penutup Mensetsu ${active.sectorLabel}: ${active.closingId}",
                        "SSW",
                        "SSW",
                        active.closingReading
                    )
                }
            )
        }

        // 8. Checklist Penilaian & Pantangan NG
        item {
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
    onSpeakNormal: () -> Unit,
    onSpeakSlow: () -> Unit,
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
                Button(
                    onClick = onSpeakNormal,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Putar", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onSpeakSlow,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.height(40.dp)
                ) {
                    Icon(Icons.Outlined.SlowMotionVideo, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("0.7x", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.1.dp, MaterialTheme.colorScheme.outline),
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
