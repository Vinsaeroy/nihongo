package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.KintsugiGold
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.ToriiVermilion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Computes a crisp horizontal shake offset (in px) whenever [shakeTrigger] increments.
 * Used for wrong-answer feedback to give unmistakable tactile motion.
 */
@Composable
fun rememberShakeOffsetPx(shakeTrigger: Int): Float {
    val anim = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            val keyframes = listOf(-26f, 26f, -18f, 18f, -10f, 10f, -4f, 0f)
            for (target in keyframes) {
                anim.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 42, easing = LinearEasing)
                )
            }
        }
    }
    return anim.value
}

/**
 * Animated Japanese Maru (○) / Batsu (✕) feedback banner with celebratory sparkle burst on correct
 * or crisp shake stamp on wrong answers.
 */
@Composable
fun AnswerFeedbackBanner(
    visible: Boolean,
    isCorrect: Boolean,
    combo: Int = 0,
    pointsEarned: Int = 0,
    explanation: String,
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    val burstProgress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey, visible) {
        if (visible) {
            burstProgress.snapTo(0f)
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
            )
        }
    }

    val badgeScale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "feedback_badge_scale"
    )

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)) + scaleIn(
            initialScale = 0.88f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
        ),
        exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.94f),
        modifier = modifier
    ) {
        val accentColor = if (isCorrect) MatchaGreen else ToriiVermilion
        val bgColor = if (isCorrect) {
            MatchaGreen.copy(alpha = 0.13f)
        } else {
            ToriiVermilion.copy(alpha = 0.12f)
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                color = bgColor,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, accentColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Animated Japanese Maru / Batsu stamp
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(46.dp)
                    ) {
                        if (isCorrect) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val progress = burstProgress.value
                                val alpha = (1f - progress).coerceIn(0f, 1f)
                                val center = Offset(size.width / 2f, size.height / 2f)
                                val maxR = size.minDimension * 0.65f
                                // Expanding ring
                                drawCircle(
                                    color = MatchaGreen.copy(alpha = alpha * 0.55f),
                                    radius = size.minDimension * 0.25f + maxR * progress,
                                    center = center,
                                    style = Stroke(width = 2.5.dp.toPx())
                                )
                                // Sparkle particles
                                val particleColors = listOf(MatchaGreen, KintsugiGold, MatchaGreen, KintsugiGold)
                                for (i in 0 until 8) {
                                    val angle = (i * 45.0) * PI / 180.0
                                    val dist = (size.minDimension * 0.28f) + (maxR * 0.85f * progress)
                                    val px = center.x + (cos(angle) * dist).toFloat()
                                    val py = center.y + (sin(angle) * dist).toFloat()
                                    drawCircle(
                                        color = particleColors[i % particleColors.size].copy(alpha = alpha),
                                        radius = (3.4.dp.toPx() * (1f - progress * 0.5f)).coerceAtLeast(1f),
                                        center = Offset(px, py)
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = accentColor,
                            modifier = Modifier
                                .size(36.dp)
                                .scale(badgeScale)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Filled.Check else Icons.Filled.Close,
                                    contentDescription = if (isCorrect) "Jawaban benar" else "Jawaban salah",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isCorrect) "ピンポン！ Benar!" else "ブブー！ Kurang Tepat",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                            if (isCorrect && pointsEarned > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MatchaGreen.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "+$pointsEarned pt",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = MatchaGreen,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            if (isCorrect && combo >= 2) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = KintsugiGold.copy(alpha = 0.22f)
                                ) {
                                    Text(
                                        text = "KOMBO x$combo",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = KintsugiGold,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        if (explanation.isNotBlank()) {
                            Text(
                                text = explanation,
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

/**
 * Lightweight celebratory confetti burst overlay drawn behind result cards when passing an exam
 * or completing a quiz mission.
 */
@Composable
fun CelebrationBurstCanvas(
    isSuccess: Boolean,
    triggerKey: Int = 1,
    modifier: Modifier = Modifier
) {
    val progress = remember(triggerKey) { Animatable(0f) }
    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
        )
    }

    if (!isSuccess || progress.value >= 1f) return

    Canvas(modifier = modifier) {
        val p = progress.value
        val alpha = (1f - p * 0.85f).coerceIn(0f, 1f)
        val cx = size.width / 2f
        val cy = size.height * 0.35f
        val colors = listOf(MatchaGreen, KintsugiGold, ToriiVermilion, Color(0xFF4A6FA5))

        for (i in 0 until 18) {
            val angleDeg = (i * 20.0) - 90.0
            val rad = angleDeg * PI / 180.0
            val speed = 0.55f + (i % 4) * 0.18f
            val dist = size.minDimension * 0.65f * p * speed
            val gravity = 60.dp.toPx() * p * p
            val x = cx + (cos(rad) * dist).toFloat()
            val y = cy + (sin(rad) * dist).toFloat() + gravity
            val color = colors[i % colors.size].copy(alpha = alpha)

            if (i % 2 == 0) {
                drawCircle(
                    color = color,
                    radius = (4.5.dp.toPx() * (1f - p * 0.35f)).coerceAtLeast(1.5f),
                    center = Offset(x, y)
                )
            } else {
                val len = 8.dp.toPx()
                drawLine(
                    color = color,
                    start = Offset(x - len / 2f, y - len / 3f),
                    end = Offset(x + len / 2f, y + len / 3f),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

/**
 * Compact celebratory badge with spring pop animation for Exam/Quiz result headers.
 */
@Composable
fun AnimatedResultStamp(
    passed: Boolean,
    label: String,
    modifier: Modifier = Modifier
) {
    val scaleAnim = remember(passed, label) { Animatable(0.4f) }
    LaunchedEffect(passed, label) {
        scaleAnim.snapTo(0.4f)
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val accent = if (passed) MatchaGreen else ToriiVermilion
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = accent.copy(alpha = 0.16f),
        border = BorderStroke(1.3.dp, accent),
        modifier = modifier.scale(scaleAnim.value)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (passed) Icons.Filled.EmojiEvents else Icons.Filled.Close,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent
            )
        }
    }
}
