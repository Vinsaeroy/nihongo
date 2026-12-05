package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Paint
import android.graphics.Shader
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.SlowMotionVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SumiIndigo
import com.example.ui.theme.ToriiVermilion
import kotlin.math.roundToInt

private val SketchDashEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f)
private val SectionAccentDashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 4f), 0f)
private val EmptyBadgeDashEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 6f), 0f)

private val BadgeShape = RoundedCornerShape(6.dp)
private val ActionPillShape = RoundedCornerShape(10.dp)
private val CardShape12 = RoundedCornerShape(12.dp)
private val CardShape13 = RoundedCornerShape(13.dp)
private val CardShape14 = RoundedCornerShape(14.dp)
private val CardShape16 = RoundedCornerShape(16.dp)

private fun cachedCardShape(cornerRadius: Dp): RoundedCornerShape = when (cornerRadius) {
    12.dp -> CardShape12
    13.dp -> CardShape13
    14.dp -> CardShape14
    16.dp -> CardShape16
    else -> RoundedCornerShape(cornerRadius)
}

/**
 * GPU-friendly tiled dot-grid sketchbook background rendered in a single
 * textured quad (BitmapShader tile) instead of hundreds of per-frame point draws.
 */
@Composable
fun Modifier.sketchDotGridBackground(): Modifier {
    val bgColor = MaterialTheme.colorScheme.background
    val dotColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
    return this.drawWithCache {
        val stepPx = 28.dp.toPx().roundToInt().coerceAtLeast(8)
        val dotRadiusPx = 1.1.dp.toPx().coerceAtLeast(1f)
        val tileBitmap = Bitmap.createBitmap(stepPx, stepPx, Bitmap.Config.ARGB_8888)
        val tileCanvas = android.graphics.Canvas(tileBitmap)
        tileCanvas.drawColor(bgColor.toArgb())
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = dotColor.toArgb()
            style = Paint.Style.FILL
        }
        val center = stepPx / 2f
        tileCanvas.drawCircle(center, center, dotRadiusPx, dotPaint)
        val tileBrush = ShaderBrush(
            BitmapShader(tileBitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        )
        onDrawBehind {
            drawRect(brush = tileBrush)
        }
    }
}

/**
 * Single-node hand-sketched card with cached graphite offset shadow and crisp
 * ink outline — eliminates nested Box+Column overhead and per-frame allocations
 * for silky 60fps LazyColumn scrolling.
 */
@Composable
fun SketchCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    cornerRadius: Dp = 14.dp,
    shadowOffset: Dp = 3.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shadowFill = borderColor.copy(alpha = 0.14f)
    val shape = remember(cornerRadius) { cachedCardShape(cornerRadius) }

    Column(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawWithCache {
                val r = cornerRadius.toPx()
                val cr = CornerRadius(r, r)
                val off = shadowOffset.toPx()
                val shadowTopLeft = Offset(off, off)
                val primaryStroke = Stroke(width = 1.4.dp.toPx())
                onDrawBehind {
                    drawRoundRect(
                        color = shadowFill,
                        topLeft = shadowTopLeft,
                        size = size,
                        cornerRadius = cr
                    )
                    drawRoundRect(
                        color = containerColor,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = cr
                    )
                    drawRoundRect(
                        color = borderColor,
                        topLeft = Offset.Zero,
                        size = size,
                        cornerRadius = cr,
                        style = primaryStroke
                    )
                }
            }
            .clip(shape)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick)
                else Modifier
            ),
        content = content
    )
}

/**
 * Hand-sketched dashed graphite rule line for separating notebook sections.
 */
@Composable
fun SketchDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
) {
    Spacer(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
            .drawWithCache {
                val midY = size.height / 2f
                val strokePx = 1.1.dp.toPx()
                onDrawBehind {
                    drawLine(
                        color = color,
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = strokePx,
                        pathEffect = SketchDashEffect
                    )
                }
            }
    )
}

@Composable
fun LevelBadge(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    val borderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    Box(
        modifier = modifier
            .background(color = containerColor, shape = BadgeShape)
            .border(width = 1.dp, color = borderColor, shape = BadgeShape)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun AudioSpeakButtons(
    japaneseText: String,
    onSpeak: (String, Boolean) -> Unit,
    showSlowButton: Boolean = false,
    tagPrefix: String = "audio"
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button) { onSpeak(japaneseText, false) }
                .testTag("${tagPrefix}_speak_normal")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "Putar pelafalan Jepang normal",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(21.dp)
            )
        }
        if (showSlowButton) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { onSpeak(japaneseText, true) }
                    .testTag("${tagPrefix}_speak_slow")
            ) {
                Icon(
                    imageVector = Icons.Outlined.SlowMotionVideo,
                    contentDescription = "Putar pelafalan Jepang lambat",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Ultra-lightweight action bar for high-frequency list cards (900+ Kotoba,
 * 378 Kanji, 120 Bunpou). Avoids Material3 Button elevation state animations
 * during scroll while keeping identical visuals and 48dp touch accessibility.
 */
@Composable
fun StudyActionBar(
    japaneseText: String,
    isBookmarked: Boolean,
    onSpeak: (String, Boolean) -> Unit,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "study"
) {
    val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurface = MaterialTheme.colorScheme.onSurface
    val primary = MaterialTheme.colorScheme.primary
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .height(40.dp)
                .clip(ActionPillShape)
                .background(surfaceVariant)
                .border(1.dp, outlineColor, ActionPillShape)
                .clickable(role = Role.Button) { onSpeak(japaneseText, false) }
                .padding(horizontal = 12.dp)
                .testTag("${tagPrefix}_speak_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = null,
                tint = onSurface,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Dengar",
                style = MaterialTheme.typography.labelMedium,
                color = onSurface
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .height(40.dp)
                .clip(ActionPillShape)
                .border(1.dp, outlineColor, ActionPillShape)
                .clickable(role = Role.Button) { onSpeak(japaneseText, true) }
                .padding(horizontal = 10.dp)
                .testTag("${tagPrefix}_slow_btn")
        ) {
            Icon(
                imageVector = Icons.Outlined.SlowMotionVideo,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "0.7x",
                style = MaterialTheme.typography.labelMedium,
                color = primary
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onBookmark)
                .testTag("${tagPrefix}_bookmark_btn")
        ) {
            Icon(
                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = if (isBookmarked) "Batal simpan dari Flashcard" else "Simpan ke Flashcard",
                tint = if (isBookmarked) primary else onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun BookmarkFlashcardButton(
    isSaved: Boolean,
    onClick: () -> Unit,
    testTagName: String = "bookmark_card_button"
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(testTagName)
    ) {
        Icon(
            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
            contentDescription = if (isSaved) "Batal simpan dari Flashcard" else "Simpan ke Flashcard",
            tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val accentLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.width(8.dp))
                Canvas(
                    modifier = Modifier
                        .width(28.dp)
                        .height(3.dp)
                ) {
                    drawLine(
                        color = accentLineColor,
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 1.6.dp.toPx(),
                        pathEffect = SectionAccentDashEffect
                    )
                }
            }
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun StatMetricCard(
    icon: ImageVector,
    value: String,
    label: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    SketchCard(
        modifier = modifier,
        cornerRadius = 12.dp,
        shadowOffset = 2.5.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmptyDojoCard(
    icon: ImageVector,
    title: String,
    body: String,
    action: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val dashedStroke = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
    SketchCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 14.dp,
        shadowOffset = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .drawWithCache {
                        val stroke = Stroke(
                            width = 1.3.dp.toPx(),
                            pathEffect = EmptyBadgeDashEffect
                        )
                        val radius = size.minDimension / 2f
                        onDrawBehind {
                            drawCircle(
                                color = dashedStroke,
                                radius = radius,
                                style = stroke
                            )
                        }
                    }
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (action != null) {
                Spacer(modifier = Modifier.height(16.dp))
                action()
            }
        }
    }
}

fun trackBadgeColor(levelOrTrack: String): Color = when {
    levelOrTrack.contains("JFT") -> ToriiVermilion
    levelOrTrack.contains("SSW") -> MatchaGreen
    else -> SumiIndigo
}
