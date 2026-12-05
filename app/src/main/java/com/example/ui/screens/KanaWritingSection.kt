package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.curriculum.KanaStrokeBank
import com.example.data.curriculum.KanaStrokeSpec
import com.example.data.curriculum.StrokeGuide
import com.example.data.model.KanaChar
import com.example.ui.components.AnswerFeedbackBanner
import com.example.ui.components.LevelBadge
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.components.rememberShakeOffsetPx
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ToriiVermilion
import com.example.util.JapaneseReadingHelper
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

private val GuideDashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)

private data class WritingCheckFeedback(
    val isCorrect: Boolean,
    val message: String,
    val triggerId: Int
)

/**
 * Interactive Japanese Kana Writing Studio (Cara Menulis Huruf Jepang).
 * Includes animated stroke-order playback, numbered start points, direction arrows,
 * interactive finger-tracing canvas, accuracy check with sound/animations, and 4 golden rules.
 */
@Composable
fun KanaWritingStudio(
    activeList: List<KanaChar>,
    selectedKana: KanaChar,
    showKatakana: Boolean,
    onSelectKana: (KanaChar) -> Unit,
    onToggleKatakana: (Boolean) -> Unit,
    onSpeakJapanese: (String, Boolean) -> Unit,
    onPlayCorrect: (Int) -> Unit,
    onPlayWrong: () -> Unit,
    onPlayStrokeChime: () -> Unit,
    onBackToChart: () -> Unit
) {
    val activeChar = if (showKatakana) selectedKana.katakana else selectedKana.hiragana
    val spec = remember(activeChar) { KanaStrokeBank.getSpecFor(activeChar) }
    val currentIndex = remember(activeList, selectedKana) {
        activeList.indexOfFirst { it.id == selectedKana.id }.coerceAtLeast(0)
    }

    var showGhostChar by remember { mutableStateOf(true) }
    var showStrokeGuides by remember { mutableStateOf(true) }
    var focusedStrokeIdx by remember(activeChar) { mutableIntStateOf(-1) } // -1 = all
    var animPlaySeed by remember(activeChar) { mutableIntStateOf(1) }
    var feedback by remember(activeChar) { mutableStateOf<WritingCheckFeedback?>(null) }
    var wrongShakeCount by remember(activeChar) { mutableIntStateOf(0) }
    var practicedChars by remember { mutableStateOf(setOf<String>()) }
    var showGoldenRules by remember { mutableStateOf(false) }

    // User-drawn strokes in normalized [0..1] coordinates
    val userStrokes = remember(activeChar) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(activeChar) { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasPixelSize by remember { mutableStateOf(IntSize.Zero) }

    // Animated progress across all strokes (0f .. strokeCount)
    val animProgress = remember(activeChar, animPlaySeed, focusedStrokeIdx) { Animatable(0f) }
    LaunchedEffect(activeChar, animPlaySeed, focusedStrokeIdx) {
        val total = spec.strokes.size.coerceAtLeast(1)
        if (focusedStrokeIdx in spec.strokes.indices) {
            animProgress.snapTo(focusedStrokeIdx.toFloat())
            animProgress.animateTo(
                targetValue = (focusedStrokeIdx + 1).toFloat(),
                animationSpec = tween(durationMillis = 850, easing = LinearEasing)
            )
        } else {
            animProgress.snapTo(0f)
            animProgress.animateTo(
                targetValue = total.toFloat(),
                animationSpec = tween(durationMillis = total * 780, easing = LinearEasing)
            )
        }
    }

    val shakeOffsetPx = rememberShakeOffsetPx(wrongShakeCount)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("kana_writing_studio")
    ) {
        // Top navigation & mode bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBackToChart,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("writing_back_to_chart")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Tabel Kana", style = MaterialTheme.typography.labelMedium)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = !showKatakana,
                        onClick = { onToggleKatakana(false) },
                        label = { Text("Hiragana", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("writing_mode_hiragana")
                    )
                    FilterChip(
                        selected = showKatakana,
                        onClick = { onToggleKatakana(true) },
                        label = { Text("Katakana", style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("writing_mode_katakana")
                    )
                }
            }
        }

        // Quick Kana Strip for seamless switching
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                itemsIndexed(activeList) { _, item ->
                    val glyph = if (showKatakana) item.katakana else item.hiragana
                    val isSelected = item.id == selectedKana.id
                    val isPracticed = glyph in practicedChars
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isSelected -> MaterialTheme.colorScheme.primary
                            isPracticed -> MatchaGreen.copy(alpha = 0.16f)
                            else -> MaterialTheme.colorScheme.surface
                        },
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isPracticed && !isSelected) MatchaGreen else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .size(width = 48.dp, height = 52.dp)
                            .clickable {
                                onSelectKana(item)
                                onSpeakJapanese(item.hiragana, false)
                            }
                            .testTag("writing_pick_${item.romaji}")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = glyph, fontSize = if (glyph.length > 1) 14.sp else 19.sp, fontWeight = FontWeight.Bold)
                            Text(
                                text = item.romaji,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = MonoFontFamily, fontSize = 9.sp),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Main Character Info + Interactive Genkouyoushi Canvas
        item {
            SketchCard(
                cornerRadius = 16.dp,
                shadowOffset = 3.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header row: Character label + stroke count + audio
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "$activeChar  (${selectedKana.romaji.uppercase()})",
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                                LevelBadge(
                                    text = "${spec.strokes.size} Goresan",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = JapaneseReadingHelper.kanaPronunciationGuideId(selectedKana.romaji.substringBefore(" ")),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { onSpeakJapanese(selectedKana.hiragana, true) },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("writing_speak_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Putar suara huruf",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = spec.overallTipId,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Interactive Genkouyoushi Tracing Square
                    val outlineColor = MaterialTheme.colorScheme.outline
                    val inkColor = MaterialTheme.colorScheme.onSurface
                    val guideColor = ToriiVermilion
                    val activeAccent = MaterialTheme.colorScheme.primary

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset { IntOffset(shakeOffsetPx.roundToInt(), 0) }
                            .fillMaxWidth()
                            .widthIn(max = 280.dp)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                            .onSizeChanged { canvasPixelSize = it }
                    ) {
                        // Ghost watermark character behind strokes
                        if (showGhostChar) {
                            Text(
                                text = activeChar,
                                fontSize = if (activeChar.length > 1) 120.sp else 188.sp,
                                fontWeight = FontWeight.Normal,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.13f),
                                textAlign = TextAlign.Center
                            )
                        }

                        // Stroke-order animation + user finger tracing canvas
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("kana_drawing_canvas")
                                .pointerInput(activeChar) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        down.consume()
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        val startPt = Offset(
                                            (down.position.x / w).coerceIn(0f, 1f),
                                            (down.position.y / h).coerceIn(0f, 1f)
                                        )
                                        val activePts = mutableListOf(startPt)
                                        currentStroke = activePts.toList()
                                        feedback = null

                                        drag(down.id) { change ->
                                            change.consume()
                                            val pt = Offset(
                                                (change.position.x / w).coerceIn(0f, 1f),
                                                (change.position.y / h).coerceIn(0f, 1f)
                                            )
                                            val last = activePts.lastOrNull()
                                            if (last == null || hypot((pt.x - last.x).toDouble(), (pt.y - last.y).toDouble()) > 0.008) {
                                                activePts.add(pt)
                                                currentStroke = activePts.toList()
                                            }
                                        }

                                        if (activePts.size >= 2) {
                                            userStrokes.add(activePts.toList())
                                            onPlayStrokeChime()
                                        }
                                        currentStroke = emptyList()
                                    }
                                }
                        ) {
                            val w = size.width
                            val h = size.height

                            // 1. Traditional Genkouyoushi 4-quadrant crosshairs + outer frame
                            drawLine(
                                color = outlineColor.copy(alpha = 0.30f),
                                start = Offset(w / 2f, 0f),
                                end = Offset(w / 2f, h),
                                strokeWidth = 1.2.dp.toPx(),
                                pathEffect = GuideDashEffect
                            )
                            drawLine(
                                color = outlineColor.copy(alpha = 0.30f),
                                start = Offset(0f, h / 2f),
                                end = Offset(w, h / 2f),
                                strokeWidth = 1.2.dp.toPx(),
                                pathEffect = GuideDashEffect
                            )
                            drawRect(
                                color = outlineColor.copy(alpha = 0.7f),
                                style = Stroke(width = 2.dp.toPx())
                            )

                            // 2. Animated stroke-order guide paths & start badges
                            if (showStrokeGuides) {
                                val progress = animProgress.value
                                spec.strokes.forEachIndexed { idx, strokeGuide ->
                                    val isFocused = focusedStrokeIdx == -1 || focusedStrokeIdx == idx
                                    val strokeProgress = (progress - idx.toFloat()).coerceIn(0f, 1f)
                                    val baseAlpha = if (isFocused) 0.25f else 0.09f

                                    // Faint full guide line
                                    drawNormalizedPolyline(
                                        points = strokeGuide.points,
                                        fraction = 1f,
                                        color = guideColor.copy(alpha = baseAlpha),
                                        strokeWidthPx = 4.dp.toPx()
                                    )

                                    // Animated active guide stroke
                                    if (isFocused && strokeProgress > 0f) {
                                        val tip = drawNormalizedPolyline(
                                            points = strokeGuide.points,
                                            fraction = strokeProgress,
                                            color = if (focusedStrokeIdx == idx) activeAccent else guideColor.copy(alpha = 0.85f),
                                            strokeWidthPx = 6.dp.toPx(),
                                            drawArrowAtTip = strokeProgress > 0.15f
                                        )
                                        if (strokeProgress < 0.99f && tip != null) {
                                            drawCircle(
                                                color = KintsugiGold,
                                                radius = 6.5.dp.toPx(),
                                                center = tip
                                            )
                                        }
                                    }

                                    // Start dot marker
                                    val startNorm = strokeGuide.points.firstOrNull()
                                    if (startNorm != null && isFocused) {
                                        val startPx = Offset(startNorm.first * w, startNorm.second * h)
                                        drawCircle(
                                            color = if (idx == userStrokes.size) MatchaGreen else guideColor,
                                            radius = 7.dp.toPx(),
                                            center = startPx
                                        )
                                        drawCircle(
                                            color = Color.White,
                                            radius = 3.dp.toPx(),
                                            center = startPx
                                        )
                                    }
                                }
                            }

                            // 3. User-drawn freehand sumi brush strokes
                            userStrokes.forEach { pts ->
                                drawUserStroke(pts, inkColor, 11.dp.toPx())
                            }
                            if (currentStroke.size >= 2) {
                                drawUserStroke(currentStroke, inkColor.copy(alpha = 0.88f), 11.dp.toPx())
                            }
                        }

                        // Stroke number overlay labels at start points (clean crisp Compose text)
                        if (showStrokeGuides && canvasPixelSize.width > 0) {
                            spec.strokes.forEachIndexed { idx, strokeGuide ->
                                val isFocused = focusedStrokeIdx == -1 || focusedStrokeIdx == idx
                                val startNorm = strokeGuide.points.firstOrNull()
                                if (isFocused && startNorm != null) {
                                    val xPx = (startNorm.first * canvasPixelSize.width).roundToInt() - 18
                                    val yPx = (startNorm.second * canvasPixelSize.height).roundToInt() - 34
                                    Surface(
                                        shape = CircleShape,
                                        color = if (idx == userStrokes.size) MatchaGreen else ToriiVermilion,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .offset {
                                                IntOffset(
                                                    xPx.coerceIn(4, (canvasPixelSize.width - 42).coerceAtLeast(4)),
                                                    yPx.coerceIn(4, (canvasPixelSize.height - 42).coerceAtLeast(4))
                                                )
                                            }
                                            .size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${idx + 1}",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = MonoFontFamily,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Live status strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Goresan Anda: ${userStrokes.size} / ${spec.strokes.size}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (userStrokes.size == spec.strokes.size) MatchaGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Gambar dengan jari di kotak atas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Primary Canvas Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                focusedStrokeIdx = -1
                                showStrokeGuides = true
                                animPlaySeed += 1
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("writing_play_anim")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Animasi", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = {
                                if (userStrokes.isNotEmpty()) {
                                    userStrokes.removeAt(userStrokes.lastIndex)
                                    feedback = null
                                }
                            },
                            enabled = userStrokes.isNotEmpty(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("writing_undo_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo goresan", modifier = Modifier.size(17.dp))
                        }
                        OutlinedButton(
                            onClick = {
                                userStrokes.clear()
                                currentStroke = emptyList()
                                feedback = null
                            },
                            enabled = userStrokes.isNotEmpty(),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("writing_clear_btn")
                        ) {
                            Icon(Icons.Filled.CleaningServices, contentDescription = "Hapus kanvas", modifier = Modifier.size(17.dp))
                        }
                        OutlinedButton(
                            onClick = {
                                showGhostChar = !showGhostChar
                                showStrokeGuides = showGhostChar
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("writing_toggle_guide_btn")
                        ) {
                            Icon(
                                imageVector = if (showGhostChar) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                contentDescription = "Tampilkan/sembunyikan panduan",
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }

                    // Evaluate Writing Button + Prev/Next
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val result = evaluateUserDrawing(userStrokes.toList(), spec)
                                val nextTrigger = (feedback?.triggerId ?: 0) + 1
                                feedback = WritingCheckFeedback(
                                    isCorrect = result.first,
                                    message = result.second,
                                    triggerId = nextTrigger
                                )
                                if (result.first) {
                                    practicedChars = practicedChars + activeChar
                                    onPlayCorrect(practicedChars.size.coerceAtMost(5))
                                } else {
                                    wrongShakeCount += 1
                                    onPlayWrong()
                                }
                            },
                            enabled = userStrokes.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MatchaGreen,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("writing_check_btn")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cek Tulisan", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = {
                                val prevIdx = if (currentIndex > 0) currentIndex - 1 else activeList.lastIndex
                                onSelectKana(activeList[prevIdx])
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.height(46.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Huruf sebelumnya", modifier = Modifier.size(18.dp))
                        }

                        OutlinedButton(
                            onClick = {
                                val nextIdx = (currentIndex + 1) % activeList.size.coerceAtLeast(1)
                                onSelectKana(activeList[nextIdx])
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier
                                .height(46.dp)
                                .testTag("writing_next_char_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Huruf berikutnya", modifier = Modifier.size(18.dp))
                        }
                    }

                    // Animated feedback banner
                    AnswerFeedbackBanner(
                        visible = feedback != null,
                        isCorrect = feedback?.isCorrect == true,
                        explanation = feedback?.message.orEmpty(),
                        triggerKey = feedback?.triggerId ?: 0
                    )
                }
            }
        }

        // Step-by-step Stroke Breakdown Card
        item {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Urutan Goresan ($activeChar)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Ketuk nomor untuk fokus",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    spec.strokes.forEachIndexed { idx, strokeGuide ->
                        val isSelectedStep = focusedStrokeIdx == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelectedStep) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                            },
                            border = BorderStroke(
                                width = if (isSelectedStep) 1.4.dp else 1.dp,
                                color = if (isSelectedStep) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showStrokeGuides = true
                                    focusedStrokeIdx = if (focusedStrokeIdx == idx) -1 else idx
                                    animPlaySeed += 1
                                }
                                .testTag("writing_step_${idx + 1}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelectedStep) MaterialTheme.colorScheme.primary else ToriiVermilion,
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = MonoFontFamily,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = strokeGuide.tipId,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Akhiran: ${strokeGuide.endingStyle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4 Golden Rules of Writing Japanese Characters
        item {
            SketchCard(
                cornerRadius = 14.dp,
                shadowOffset = 2.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showGoldenRules = !showGoldenRules }
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lightbulb,
                                contentDescription = null,
                                tint = KintsugiGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "4 Aturan Emas Menulis Huruf Jepang",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (showGoldenRules) "Tutup" else "Lihat",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (showGoldenRules) {
                        SketchDivider()
                        KanaStrokeBank.goldenRules.forEach { rule ->
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LevelBadge(text = "${rule.number}")
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = rule.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = rule.detail,
                                        style = MaterialTheme.typography.bodySmall,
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

private fun DrawScope.drawNormalizedPolyline(
    points: List<Pair<Float, Float>>,
    fraction: Float,
    color: Color,
    strokeWidthPx: Float,
    drawArrowAtTip: Boolean = false
): Offset? {
    if (points.size < 2 || fraction <= 0f) return null
    val scaled = points.map { (x, y) -> Offset(x * size.width, y * size.height) }

    val segmentLengths = FloatArray(scaled.size - 1)
    var totalLen = 0f
    for (i in 0 until scaled.size - 1) {
        val len = hypot((scaled[i + 1].x - scaled[i].x).toDouble(), (scaled[i + 1].y - scaled[i].y).toDouble()).toFloat()
        segmentLengths[i] = len
        totalLen += len
    }
    if (totalLen <= 0.01f) return scaled.first()

    val targetLen = totalLen * fraction.coerceIn(0f, 1f)
    val path = Path().apply { moveTo(scaled[0].x, scaled[0].y) }
    var accumulated = 0f
    var tip = scaled[0]
    var prevForAngle = scaled[0]

    for (i in 0 until scaled.size - 1) {
        val segLen = segmentLengths[i]
        val start = scaled[i]
        val end = scaled[i + 1]
        if (accumulated + segLen >= targetLen) {
            val remain = (targetLen - accumulated).coerceAtLeast(0f)
            val t = if (segLen > 0f) (remain / segLen).coerceIn(0f, 1f) else 0f
            tip = Offset(start.x + (end.x - start.x) * t, start.y + (end.y - start.y) * t)
            prevForAngle = start
            path.lineTo(tip.x, tip.y)
            break
        } else {
            path.lineTo(end.x, end.y)
            prevForAngle = start
            tip = end
            accumulated += segLen
        }
    }

    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    if (drawArrowAtTip && hypot((tip.x - prevForAngle.x).toDouble(), (tip.y - prevForAngle.y).toDouble()) > 6.0) {
        val angle = atan2((tip.y - prevForAngle.y).toDouble(), (tip.x - prevForAngle.x).toDouble())
        val arrowLen = 11.dp.toPx()
        val spread = 0.52
        val wing1 = Offset(
            tip.x - (arrowLen * cos(angle - spread)).toFloat(),
            tip.y - (arrowLen * sin(angle - spread)).toFloat()
        )
        val wing2 = Offset(
            tip.x - (arrowLen * cos(angle + spread)).toFloat(),
            tip.y - (arrowLen * sin(angle + spread)).toFloat()
        )
        drawLine(color = color, start = tip, end = wing1, strokeWidth = strokeWidthPx * 0.72f, cap = StrokeCap.Round)
        drawLine(color = color, start = tip, end = wing2, strokeWidth = strokeWidthPx * 0.72f, cap = StrokeCap.Round)
    }

    return tip
}

private fun DrawScope.drawUserStroke(
    normalizedPoints: List<Offset>,
    color: Color,
    strokeWidthPx: Float
) {
    if (normalizedPoints.size < 2) return
    val path = Path()
    val first = Offset(normalizedPoints[0].x * size.width, normalizedPoints[0].y * size.height)
    path.moveTo(first.x, first.y)
    for (i in 1 until normalizedPoints.size) {
        val prev = Offset(normalizedPoints[i - 1].x * size.width, normalizedPoints[i - 1].y * size.height)
        val curr = Offset(normalizedPoints[i].x * size.width, normalizedPoints[i].y * size.height)
        val midX = (prev.x + curr.x) / 2f
        val midY = (prev.y + curr.y) / 2f
        path.quadraticTo(prev.x, prev.y, midX, midY)
    }
    val last = Offset(normalizedPoints.last().x * size.width, normalizedPoints.last().y * size.height)
    path.lineTo(last.x, last.y)

    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/**
 * Evaluates user's freehand strokes against the official stroke guide.
 * Checks stroke count first, then verifies that each drawn stroke starts/ends reasonably near
 * the guide stroke path so beginners receive fair, motivating, and constructive coaching.
 */
private fun evaluateUserDrawing(
    userStrokes: List<List<Offset>>,
    spec: KanaStrokeSpec
): Pair<Boolean, String> {
    val expected = spec.strokes.size
    if (userStrokes.isEmpty()) {
        return false to "Silakan gambar huruf ${spec.character} terlebih dahulu mengikuti nomor goresan."
    }
    if (userStrokes.size != expected) {
        return false to "Huruf ${spec.character} membutuhkan $expected goresan (Anda menggambar ${userStrokes.size}). Ikuti urutan nomor ① sampai ${expected} lalu coba lagi!"
    }

    var matchedCount = 0
    for (i in 0 until expected) {
        val uPts = userStrokes[i]
        val gPts = spec.strokes[i].points
        if (uPts.size < 2 || gPts.size < 2) continue

        val uStart = uPts.first()
        val uEnd = uPts.last()
        val gStart = Offset(gPts.first().first, gPts.first().second)
        val gEnd = Offset(gPts.last().first, gPts.last().second)

        val startDist = hypot((uStart.x - gStart.x).toDouble(), (uStart.y - gStart.y).toDouble())
        val endDist = hypot((uEnd.x - gEnd.x).toDouble(), (uEnd.y - gEnd.y).toDouble())

        // Generous tolerance suitable for finger drawing on phones
        if (startDist <= 0.34 && endDist <= 0.38) {
            matchedCount += 1
        }
    }

    val passRatio = matchedCount.toDouble() / expected.coerceAtLeast(1).toDouble()
    return if (passRatio >= 0.65) {
        true to "Rapi sekali! Urutan $expected goresan huruf ${spec.character} sudah tepat. Lanjut ke huruf berikutnya!"
    } else {
        false to "Arah atau posisi goresan masih sedikit melenceng. Tekan 'Animasi' untuk melihat titik mulai ①→$expected lalu ikuti garis merahnya."
    }
}
