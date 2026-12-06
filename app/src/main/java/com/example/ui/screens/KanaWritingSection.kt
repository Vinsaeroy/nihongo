package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material.icons.outlined.TipsAndUpdates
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
import androidx.compose.ui.graphics.PathEffect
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
import com.example.data.model.KanaChar
import com.example.ui.components.LevelBadge
import com.example.ui.components.SketchCard
import com.example.ui.components.SketchDivider
import com.example.ui.components.rememberShakeOffsetPx
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ToriiVermilion
import com.example.util.JapaneseReadingHelper
import com.example.util.StrokeCalligraphyEngine
import com.example.util.StrokeCalligraphyEngine.drawCalligraphyStroke
import com.example.util.StrokeCalligraphyEngine.drawLiveFingerStroke
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt

private val GenkouDashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
private val DiagonalDashEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 10f), 0f)

private enum class WritingPracticeMode(val labelId: String) {
    GUIDED("Panduan"),
    TRACE("Jiplak"),
    QUIZ("Kuis Tulis")
}

private enum class AnimPlaybackMode {
    NONE,
    FULL_CHARACTER,
    SINGLE_STROKE_HINT
}

/**
 * Interactive Japanese Kakijun (筆順) Writing & Quiz Studio inspired by minnanihongo.id:
 * - Smooth calligraphy spline rendering (Tome / Hane / Harai brush taper) with unified silhouette.
 * - Real-time stroke-by-stroke validation & instant snap-to-sumi-ink on lift (zero clunky check button).
 * - 3 practice modes: Panduan (guided arrow), Jiplak (silhouette trace), and Kuis Tulis (blank memory test).
 * - Visual horizontal Kakijun step-by-step diagram cards (1 -> N) with tappable single-stroke replay.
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
    val smoothStrokes = remember(spec) {
        spec.strokes.map { StrokeCalligraphyEngine.sampleSmoothCurve(it.points, samplesPerSegment = 14) }
    }
    val currentIndex = remember(activeList, selectedKana) {
        activeList.indexOfFirst { it.id == selectedKana.id }.coerceAtLeast(0)
    }

    var practiceMode by remember { mutableStateOf(WritingPracticeMode.GUIDED) }
    var slowAnimSpeed by remember { mutableStateOf(false) }
    var practicedChars by remember { mutableStateOf(setOf<String>()) }
    var showGoldenRules by remember { mutableStateOf(false) }

    // Real-time stroke-by-stroke progress state (resets per character)
    var completedCount by remember(activeChar) { mutableIntStateOf(0) }
    val strokeScores = remember(activeChar) { mutableStateListOf<Int>() }
    var consecutiveMisses by remember(activeChar) { mutableIntStateOf(0) }
    var currentFingerStroke by remember(activeChar) { mutableStateOf<List<Offset>>(emptyList()) }
    var wrongFlashStroke by remember(activeChar) { mutableStateOf<List<Offset>>(emptyList()) }
    var wrongShakeCount by remember(activeChar) { mutableIntStateOf(0) }
    var statusMessage by remember(activeChar) { mutableStateOf<String?>(null) }
    var statusIsError by remember(activeChar) { mutableStateOf(false) }
    var canvasPixelSize by remember { mutableStateOf(IntSize.Zero) }

    // Animation playback state (full Kakijun demo OR single-stroke hint)
    var animMode by remember(activeChar) { mutableStateOf(AnimPlaybackMode.FULL_CHARACTER) }
    var animTargetStroke by remember(activeChar) { mutableIntStateOf(0) }
    var animPlaySeed by remember(activeChar) { mutableIntStateOf(1) }

    val animProgress = remember(activeChar, animPlaySeed, animMode, animTargetStroke) { Animatable(0f) }

    LaunchedEffect(activeChar, animPlaySeed, animMode, animTargetStroke, slowAnimSpeed) {
        val total = spec.strokes.size.coerceAtLeast(1)
        val perStrokeMs = if (slowAnimSpeed) 1050 else 650
        when (animMode) {
            AnimPlaybackMode.NONE -> Unit
            AnimPlaybackMode.FULL_CHARACTER -> {
                animProgress.snapTo(0f)
                animProgress.animateTo(
                    targetValue = total.toFloat(),
                    animationSpec = tween(durationMillis = total * perStrokeMs, easing = LinearEasing)
                )
                delay(320)
                animMode = AnimPlaybackMode.NONE
            }
            AnimPlaybackMode.SINGLE_STROKE_HINT -> {
                val target = animTargetStroke.coerceIn(0, (total - 1).coerceAtLeast(0))
                animProgress.snapTo(target.toFloat())
                animProgress.animateTo(
                    targetValue = (target + 1).toFloat(),
                    animationSpec = tween(durationMillis = perStrokeMs + 150, easing = LinearEasing)
                )
                delay(280)
                animMode = AnimPlaybackMode.NONE
            }
        }
    }

    // Clear brief red error stroke automatically
    LaunchedEffect(wrongFlashStroke) {
        if (wrongFlashStroke.isNotEmpty()) {
            delay(520)
            wrongFlashStroke = emptyList()
        }
    }

    // Continuous subtle pulse & directional flow for active stroke in Guided mode
    val infiniteTransition = rememberInfiniteTransition(label = "kakijun_guide_flow")
    val guideFlowProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "guide_flow"
    )
    val startPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "start_pulse"
    )

    val shakeOffsetPx = rememberShakeOffsetPx(wrongShakeCount)
    val totalStrokes = spec.strokes.size
    val isCharCompleted = totalStrokes > 0 && completedCount >= totalStrokes
    val averageAccuracy = remember(strokeScores.size) {
        if (strokeScores.isEmpty()) 0 else strokeScores.average().roundToInt()
    }

    fun resetCurrentCharacter(replayAnim: Boolean = false) {
        completedCount = 0
        strokeScores.clear()
        consecutiveMisses = 0
        currentFingerStroke = emptyList()
        wrongFlashStroke = emptyList()
        statusMessage = null
        statusIsError = false
        if (replayAnim) {
            animMode = AnimPlaybackMode.FULL_CHARACTER
            animPlaySeed += 1
        } else {
            animMode = AnimPlaybackMode.NONE
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("kana_writing_studio")
    ) {
        // 1. Top bar: Back to Chart + Hiragana/Katakana switch
        item(key = "writing_top_bar") {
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

        // 2. Quick Kana Picker Strip with mastery checkmarks
        item(key = "writing_kana_strip") {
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
                            .size(width = 48.dp, height = 54.dp)
                            .clickable {
                                onSelectKana(item)
                                onSpeakJapanese(item.hiragana, false)
                            }
                            .testTag("writing_pick_${item.romaji}")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Text(
                                    text = glyph,
                                    fontSize = if (glyph.length > 1) 14.sp else 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = item.romaji,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = MonoFontFamily,
                                        fontSize = 9.sp
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                                )
                            }
                            if (isPracticed && !isSelected) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Sudah dikuasai",
                                    tint = MatchaGreen,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(2.dp)
                                        .size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Main Kakijun Calligraphy & Real-Time Quiz Card
        item(key = "writing_main_card") {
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
                    // Header: Big Kana + Romaji + Stroke progress pill + Audio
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
                                    text = if (isCharCompleted) {
                                        "✓ Selesai ($averageAccuracy%)"
                                    } else {
                                        "Goresan $completedCount/$totalStrokes"
                                    },
                                    containerColor = if (isCharCompleted) {
                                        MatchaGreen.copy(alpha = 0.18f)
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    contentColor = if (isCharCompleted) {
                                        MatchaGreen
                                    } else {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    }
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

                    // 3 Practice Modes: Panduan / Jiplak / Kuis Tulis (like minnanihongo.id)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        WritingPracticeMode.entries.forEach { mode ->
                            val selected = practiceMode == mode
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    practiceMode = mode
                                    resetCurrentCharacter(replayAnim = mode == WritingPracticeMode.GUIDED)
                                },
                                label = {
                                    Text(
                                        text = mode.labelId,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("writing_practice_${mode.name.lowercase()}")
                            )
                        }
                    }

                    // Interactive Calligraphy Genkouyoushi Canvas (Unified smooth brush geometry)
                    val outlineColor = MaterialTheme.colorScheme.outline
                    val inkColor = MaterialTheme.colorScheme.onSurface
                    val surfacePaper = MaterialTheme.colorScheme.surface
                    val silhouetteColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.13f)
                    val activeStrokeIdx = completedCount.coerceAtMost((totalStrokes - 1).coerceAtLeast(0))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset { IntOffset(shakeOffsetPx.roundToInt(), 0) }
                            .fillMaxWidth()
                            .widthIn(max = 296.dp)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(surfacePaper)
                            .onSizeChanged { canvasPixelSize = it }
                    ) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("kana_drawing_canvas")
                                .pointerInput(activeChar, practiceMode) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        down.consume()
                                        if (completedCount >= spec.strokes.size) {
                                            return@awaitEachGesture
                                        }
                                        // Stop demo animation immediately when user begins writing
                                        if (animMode != AnimPlaybackMode.NONE) {
                                            animMode = AnimPlaybackMode.NONE
                                        }
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        val startPt = Offset(
                                            (down.position.x / w).coerceIn(0f, 1f),
                                            (down.position.y / h).coerceIn(0f, 1f)
                                        )
                                        val activePts = mutableListOf(startPt)
                                        currentFingerStroke = activePts.toList()
                                        wrongFlashStroke = emptyList()

                                        drag(down.id) { change ->
                                            change.consume()
                                            val pt = Offset(
                                                (change.position.x / w).coerceIn(0f, 1f),
                                                (change.position.y / h).coerceIn(0f, 1f)
                                            )
                                            val last = activePts.lastOrNull()
                                            if (last == null || hypot((pt.x - last.x).toDouble(), (pt.y - last.y).toDouble()) > 0.006) {
                                                activePts.add(pt)
                                                currentFingerStroke = activePts.toList()
                                            }
                                        }

                                        val drawn = activePts.toList()
                                        currentFingerStroke = emptyList()

                                        val expectedIdx = completedCount
                                        if (drawn.size >= 2 && expectedIdx in spec.strokes.indices) {
                                            val eval = StrokeCalligraphyEngine.evaluateSingleStroke(
                                                userStroke = drawn,
                                                guide = spec.strokes[expectedIdx],
                                                strokeNumber = expectedIdx + 1
                                            )
                                            if (eval.isMatch) {
                                                completedCount = expectedIdx + 1
                                                strokeScores.add(eval.scorePercent)
                                                consecutiveMisses = 0
                                                statusIsError = false
                                                if (completedCount >= spec.strokes.size) {
                                                    val avg = strokeScores.average().roundToInt()
                                                    statusMessage = "Sempurna! Huruf $activeChar selesai dengan akurasi $avg%."
                                                    practicedChars = practicedChars + activeChar
                                                    onPlayCorrect(practicedChars.size.coerceAtMost(5))
                                                    onSpeakJapanese(selectedKana.hiragana, false)
                                                } else {
                                                    statusMessage = "${eval.feedbackId} Lanjut ke goresan ${completedCount + 1}."
                                                    onPlayStrokeChime()
                                                }
                                            } else {
                                                wrongFlashStroke = drawn
                                                wrongShakeCount += 1
                                                consecutiveMisses += 1
                                                statusIsError = true
                                                statusMessage = eval.feedbackId
                                                onPlayWrong()
                                                // Auto-play single-stroke brush hint after 2 misses (just like minnanihongo.id)
                                                if (consecutiveMisses >= 2) {
                                                    animTargetStroke = expectedIdx
                                                    animMode = AnimPlaybackMode.SINGLE_STROKE_HINT
                                                    animPlaySeed += 1
                                                }
                                            }
                                        }
                                    }
                                }
                        ) {
                            val w = size.width
                            val h = size.height
                            val brushWidth = (w * 0.072f).coerceIn(14f, 26f)

                            // 1. Authentic Japanese Genkouyoushi square grid (crosshairs + subtle diagonals)
                            drawGenkouyoushiGrid(outlineColor)

                            // 2. Unified Calligraphy Silhouette (exact 1:1 alignment with stroke paths!)
                            val showSilhouette = practiceMode != WritingPracticeMode.QUIZ || animMode == AnimPlaybackMode.FULL_CHARACTER
                            if (showSilhouette) {
                                smoothStrokes.forEachIndexed { idx, pts ->
                                    drawCalligraphyStroke(
                                        smoothNormPoints = pts,
                                        fraction = 1f,
                                        color = silhouetteColor,
                                        baseWidthPx = brushWidth,
                                        endingStyle = spec.strokes[idx].endingStyle
                                    )
                                }
                            }

                            // 3. Completed user strokes snapped to crisp sumi-ink calligraphy!
                            if (animMode != AnimPlaybackMode.FULL_CHARACTER) {
                                for (idx in 0 until completedCount.coerceAtMost(smoothStrokes.size)) {
                                    drawCalligraphyStroke(
                                        smoothNormPoints = smoothStrokes[idx],
                                        fraction = 1f,
                                        color = if (isCharCompleted) MatchaGreen else inkColor,
                                        baseWidthPx = brushWidth,
                                        endingStyle = spec.strokes[idx].endingStyle
                                    )
                                }
                            }

                            // 4. Active stroke live guided animation (Panduan mode) OR Hint / Full Demo playback
                            when (animMode) {
                                AnimPlaybackMode.FULL_CHARACTER -> {
                                    val prog = animProgress.value
                                    smoothStrokes.forEachIndexed { idx, pts ->
                                        val frac = (prog - idx.toFloat()).coerceIn(0f, 1f)
                                        if (frac > 0f) {
                                            val isCurrent = frac < 0.999f
                                            val tip = drawCalligraphyStroke(
                                                smoothNormPoints = pts,
                                                fraction = frac,
                                                color = if (isCurrent) ToriiVermilion else inkColor,
                                                baseWidthPx = brushWidth,
                                                endingStyle = spec.strokes[idx].endingStyle,
                                                drawArrowAtTip = isCurrent && frac > 0.10f
                                            )
                                            if (isCurrent && tip != null) {
                                                drawCircle(
                                                    color = KintsugiGold,
                                                    radius = brushWidth * 0.42f,
                                                    center = tip
                                                )
                                            }
                                        }
                                    }
                                }

                                AnimPlaybackMode.SINGLE_STROKE_HINT -> {
                                    val idx = animTargetStroke.coerceIn(0, (smoothStrokes.lastIndex).coerceAtLeast(0))
                                    val frac = (animProgress.value - idx.toFloat()).coerceIn(0f, 1f)
                                    if (idx in smoothStrokes.indices && frac > 0f) {
                                        val tip = drawCalligraphyStroke(
                                            smoothNormPoints = smoothStrokes[idx],
                                            fraction = frac,
                                            color = ToriiVermilion.copy(alpha = 0.92f),
                                            baseWidthPx = brushWidth * 0.92f,
                                            endingStyle = spec.strokes[idx].endingStyle,
                                            drawArrowAtTip = frac > 0.12f
                                        )
                                        if (tip != null && frac < 0.99f) {
                                            drawCircle(
                                                color = KintsugiGold,
                                                radius = brushWidth * 0.40f,
                                                center = tip
                                            )
                                        }
                                    }
                                }

                                AnimPlaybackMode.NONE -> {
                                    // In Guided mode, show gentle flowing vermilion arrow along ONLY the next stroke
                                    if (practiceMode == WritingPracticeMode.GUIDED && !isCharCompleted && activeStrokeIdx in smoothStrokes.indices) {
                                        val pts = smoothStrokes[activeStrokeIdx]
                                        // Faint guide rail for next stroke
                                        drawCalligraphyStroke(
                                            smoothNormPoints = pts,
                                            fraction = 1f,
                                            color = ToriiVermilion.copy(alpha = 0.22f),
                                            baseWidthPx = brushWidth * 0.65f,
                                            endingStyle = spec.strokes[activeStrokeIdx].endingStyle
                                        )
                                        // Animated flowing brush direction indicator
                                        drawCalligraphyStroke(
                                            smoothNormPoints = pts,
                                            fraction = guideFlowProgress,
                                            color = ToriiVermilion.copy(alpha = 0.78f),
                                            baseWidthPx = brushWidth * 0.36f,
                                            endingStyle = spec.strokes[activeStrokeIdx].endingStyle,
                                            drawArrowAtTip = guideFlowProgress > 0.15f
                                        )
                                        // Pulsing start ring at stroke origin
                                        val startNorm = pts.firstOrNull()
                                        if (startNorm != null) {
                                            val startPx = Offset(startNorm.x * w, startNorm.y * h)
                                            drawCircle(
                                                color = ToriiVermilion.copy(alpha = 0.22f),
                                                radius = 16.dp.toPx() * startPulse,
                                                center = startPx
                                            )
                                        }
                                    }
                                }
                            }

                            // 5. Brief red flash for an incorrect stroke
                            if (wrongFlashStroke.size >= 2) {
                                drawLiveFingerStroke(
                                    normalizedPoints = wrongFlashStroke,
                                    color = ToriiVermilion.copy(alpha = 0.72f),
                                    strokeWidthPx = brushWidth * 0.85f
                                )
                            }

                            // 6. Live sumi ink while user's finger is drawing
                            if (currentFingerStroke.size >= 2) {
                                drawLiveFingerStroke(
                                    normalizedPoints = currentFingerStroke,
                                    color = inkColor.copy(alpha = 0.92f),
                                    strokeWidthPx = brushWidth * 0.90f
                                )
                            }
                        }

                        // Clean single active stroke start number badge (only when drawing in Panduan mode)
                        if (practiceMode == WritingPracticeMode.GUIDED &&
                            animMode == AnimPlaybackMode.NONE &&
                            !isCharCompleted &&
                            canvasPixelSize.width > 0 &&
                            activeStrokeIdx in smoothStrokes.indices
                        ) {
                            val startNorm = smoothStrokes[activeStrokeIdx].firstOrNull()
                            if (startNorm != null) {
                                val badgeSizePx = 24.dp
                                val xPx = (startNorm.x * canvasPixelSize.width).roundToInt() - 30
                                val yPx = (startNorm.y * canvasPixelSize.height).roundToInt() - 30
                                Surface(
                                    shape = CircleShape,
                                    color = ToriiVermilion,
                                    shadowElevation = 2.dp,
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .offset {
                                            IntOffset(
                                                xPx.coerceIn(6, (canvasPixelSize.width - 68).coerceAtLeast(6)),
                                                yPx.coerceIn(6, (canvasPixelSize.height - 68).coerceAtLeast(6))
                                            )
                                        }
                                        .size(badgeSizePx)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${activeStrokeIdx + 1}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = MonoFontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Active Coaching / Status Strip
                    val activeTip = if (!isCharCompleted && activeStrokeIdx in spec.strokes.indices) {
                        "Goresan ${activeStrokeIdx + 1}: ${spec.strokes[activeStrokeIdx].tipId}"
                    } else {
                        spec.overallTipId
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isCharCompleted -> MatchaGreen.copy(alpha = 0.14f)
                            statusIsError -> ToriiVermilion.copy(alpha = 0.12f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            width = 1.dp,
                            color = when {
                                isCharCompleted -> MatchaGreen.copy(alpha = 0.5f)
                                statusIsError -> ToriiVermilion.copy(alpha = 0.55f)
                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = statusMessage ?: activeTip,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isCharCompleted || statusIsError) FontWeight.SemiBold else FontWeight.Normal,
                            color = when {
                                isCharCompleted -> MatchaGreen
                                statusIsError -> ToriiVermilion
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }

                    // Primary Canvas Controls (Animasi, Kecepatan, Petunjuk, Ulangi)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                animMode = AnimPlaybackMode.FULL_CHARACTER
                                animPlaySeed += 1
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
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
                                slowAnimSpeed = !slowAnimSpeed
                                animMode = AnimPlaybackMode.FULL_CHARACTER
                                animPlaySeed += 1
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.2.dp,
                                if (slowAnimSpeed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("writing_speed_btn")
                        ) {
                            Icon(
                                Icons.Outlined.SlowMotionVideo,
                                contentDescription = "Kecepatan animasi",
                                tint = if (slowAnimSpeed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (slowAnimSpeed) "0.6x" else "1x",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                animTargetStroke = activeStrokeIdx
                                animMode = AnimPlaybackMode.SINGLE_STROKE_HINT
                                animPlaySeed += 1
                            },
                            enabled = !isCharCompleted,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .testTag("writing_hint_btn")
                        ) {
                            Icon(Icons.Outlined.TipsAndUpdates, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Petunjuk", style = MaterialTheme.typography.labelMedium)
                        }

                        OutlinedButton(
                            onClick = { resetCurrentCharacter(replayAnim = false) },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .height(44.dp)
                                .testTag("writing_clear_btn")
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Ulangi huruf", modifier = Modifier.size(18.dp))
                        }
                    }

                    // Bottom Action Row: Previous / Next Character (highlights green when completed!)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val prevIdx = if (currentIndex > 0) currentIndex - 1 else activeList.lastIndex
                                onSelectKana(activeList[prevIdx])
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sebelumnya", style = MaterialTheme.typography.labelMedium)
                        }

                        Button(
                            onClick = {
                                val nextIdx = (currentIndex + 1) % activeList.size.coerceAtLeast(1)
                                onSelectKana(activeList[nextIdx])
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCharCompleted) MatchaGreen else MaterialTheme.colorScheme.primary,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .height(46.dp)
                                .testTag("writing_next_char_btn")
                        ) {
                            Text(
                                text = if (isCharCompleted) "Lanjut Huruf Berikutnya" else "Huruf Berikutnya",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(17.dp))
                        }
                    }
                }
            }
        }

        // 4. Signature Visual Kakijun Step-by-Step Mini Diagrams (like minnanihongo.id)
        item(key = "writing_kakijun_strip") {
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
                            text = "Diagram Urutan Goresan (筆順) • $activeChar",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Ketuk kotak untuk putar",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    val activeStepIndex = completedCount.coerceAtMost((totalStrokes - 1).coerceAtLeast(0))
                    val inkColor = MaterialTheme.colorScheme.onSurface
                    val outlineColor = MaterialTheme.colorScheme.outline

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        itemsIndexed(spec.strokes) { idx, strokeGuide ->
                            val isDoneStep = idx < completedCount
                            val isCurrentStep = idx == activeStepIndex && !isCharCompleted
                            val borderColor = when {
                                isCurrentStep -> ToriiVermilion
                                isDoneStep -> MatchaGreen
                                else -> outlineColor.copy(alpha = 0.45f)
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .width(86.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        animTargetStroke = idx
                                        animMode = AnimPlaybackMode.SINGLE_STROKE_HINT
                                        animPlaySeed += 1
                                    }
                                    .testTag("writing_step_${idx + 1}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(82.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.surface)
                                        .border(
                                            width = if (isCurrentStep) 2.dp else 1.2.dp,
                                            color = borderColor,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawGenkouyoushiGrid(outlineColor, drawOuterRect = false)
                                        val miniWidth = (size.width * 0.085f).coerceIn(5.5f, 9f)
                                        // Previous strokes in dark ink
                                        for (p in 0 until idx) {
                                            drawCalligraphyStroke(
                                                smoothNormPoints = smoothStrokes[p],
                                                fraction = 1f,
                                                color = inkColor.copy(alpha = 0.82f),
                                                baseWidthPx = miniWidth,
                                                endingStyle = spec.strokes[p].endingStyle
                                            )
                                        }
                                        // Highlighted step stroke in Vermilion with arrow & start dot
                                        drawCalligraphyStroke(
                                            smoothNormPoints = smoothStrokes[idx],
                                            fraction = 1f,
                                            color = ToriiVermilion,
                                            baseWidthPx = miniWidth * 1.08f,
                                            endingStyle = strokeGuide.endingStyle,
                                            drawArrowAtTip = true
                                        )
                                        smoothStrokes[idx].firstOrNull()?.let { st ->
                                            drawCircle(
                                                color = ToriiVermilion,
                                                radius = 4.dp.toPx(),
                                                center = Offset(st.x * size.width, st.y * size.height)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(bottomEnd = 6.dp),
                                        color = if (isDoneStep) MatchaGreen else ToriiVermilion,
                                        modifier = Modifier.align(Alignment.TopStart)
                                    ) {
                                        Text(
                                            text = "${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = MonoFontFamily,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = strokeGuide.endingStyle.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = if (isCurrentStep) ToriiVermilion else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (isCurrentStep) FontWeight.Bold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Selected / Active Stroke Technique Tip
                    val inspectedIdx = if (animMode == AnimPlaybackMode.SINGLE_STROKE_HINT) {
                        animTargetStroke.coerceIn(0, (spec.strokes.lastIndex).coerceAtLeast(0))
                    } else {
                        activeStepIndex
                    }
                    if (inspectedIdx in spec.strokes.indices) {
                        val guide = spec.strokes[inspectedIdx]
                        SketchDivider()
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LevelBadge(
                                text = "Goresan ${inspectedIdx + 1}",
                                containerColor = ToriiVermilion.copy(alpha = 0.14f),
                                contentColor = ToriiVermilion
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = guide.tipId,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "Teknik akhiran: ${guide.endingStyle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 5. Collapsible 4 Golden Rules of Japanese Writing
        item(key = "writing_golden_rules") {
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

                    AnimatedVisibility(
                        visible = showGoldenRules,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
}

private fun DrawScope.drawGenkouyoushiGrid(
    outlineColor: Color,
    drawOuterRect: Boolean = true
) {
    val w = size.width
    val h = size.height
    // Subtle diagonals (traditional Japanese writing square guide)
    drawLine(
        color = outlineColor.copy(alpha = 0.10f),
        start = Offset(0f, 0f),
        end = Offset(w, h),
        strokeWidth = 1.dp.toPx(),
        pathEffect = DiagonalDashEffect
    )
    drawLine(
        color = outlineColor.copy(alpha = 0.10f),
        start = Offset(w, 0f),
        end = Offset(0f, h),
        strokeWidth = 1.dp.toPx(),
        pathEffect = DiagonalDashEffect
    )
    // Center crosshairs
    drawLine(
        color = outlineColor.copy(alpha = 0.28f),
        start = Offset(w / 2f, 0f),
        end = Offset(w / 2f, h),
        strokeWidth = 1.1.dp.toPx(),
        pathEffect = GenkouDashEffect
    )
    drawLine(
        color = outlineColor.copy(alpha = 0.28f),
        start = Offset(0f, h / 2f),
        end = Offset(w, h / 2f),
        strokeWidth = 1.1.dp.toPx(),
        pathEffect = GenkouDashEffect
    )
    if (drawOuterRect) {
        drawRect(
            color = outlineColor.copy(alpha = 0.72f),
            style = Stroke(width = 2.dp.toPx())
        )
    }
}
