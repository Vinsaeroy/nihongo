package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.MatchaGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SumiIndigo
import com.example.ui.theme.ToriiVermilion

/**
 * Tactile dot-grid sketchbook background painted directly on Canvas so the grey
 * canvas feels like an architectural Japanese study notebook rather than flat grey.
 */
fun Modifier.sketchDotGridBackground(): Modifier = composed {
    val bgColor = MaterialTheme.colorScheme.background
    val dotColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.14f)
    this
        .background(bgColor)
        .drawBehind {
            val stepPx = 22.dp.toPx()
            val radiusPx = 1.dp.toPx()
            var y = stepPx / 2f
            while (y < size.height) {
                var x = stepPx / 2f
                while (x < size.width) {
                    drawCircle(
                        color = dotColor,
                        radius = radiusPx,
                        center = Offset(x, y)
                    )
                    x += stepPx
                }
                y += stepPx
            }
        }
}

/**
 * Signature hand-sketched card with a graphite offset shadow, subtle 45-degree
 * pencil hatching along the offset edge, and a crisp double-inked sketch frame.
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
    val hatchColor = borderColor.copy(alpha = 0.22f)
    val shadowFill = borderColor.copy(alpha = 0.10f)
    val secondaryInk = borderColor.copy(alpha = 0.28f)
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .padding(end = shadowOffset, bottom = shadowOffset)
            .drawBehind {
                val r = cornerRadius.toPx()
                val off = shadowOffset.toPx()

                // Offset graphite paper shadow
                drawRoundRect(
                    color = shadowFill,
                    topLeft = Offset(off, off),
                    size = Size(size.width, size.height),
                    cornerRadius = CornerRadius(r, r)
                )

                // Diagonal pencil hatching inside the offset shadow strip
                clipRect(
                    left = off,
                    top = off,
                    right = size.width + off,
                    bottom = size.height + off
                ) {
                    val step = 6.dp.toPx()
                    var i = -size.height
                    while (i < size.width + size.height) {
                        drawLine(
                            color = hatchColor,
                            start = Offset(i, off),
                            end = Offset(i - size.height, size.height + off),
                            strokeWidth = 0.8.dp.toPx()
                        )
                        i += step
                    }
                }

                // Crisp main card fill
                drawRoundRect(
                    color = containerColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(r, r)
                )

                // Secondary subtle hand-drawn over-stroke for sketch authenticity
                drawRoundRect(
                    color = secondaryInk,
                    topLeft = Offset(1.dp.toPx(), -0.7.dp.toPx()),
                    size = Size(size.width - 1.dp.toPx(), size.height + 0.5.dp.toPx()),
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 0.9.dp.toPx())
                )

                // Primary ink outline
                drawRoundRect(
                    color = borderColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = CornerRadius(r, r),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Column(content = content)
    }
}

/**
 * Hand-sketched dashed graphite rule line for separating notebook sections.
 */
@Composable
fun SketchDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp)
    ) {
        val path = Path().apply {
            moveTo(0f, size.height / 2f)
            lineTo(size.width, size.height / 2f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = 1.1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 8f), 0f)
            )
        )
    }
}

@Composable
fun LevelBadge(
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = MonoFontFamily,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
        IconButton(
            onClick = { onSpeak(japaneseText, false) },
            modifier = Modifier
                .minimumInteractiveComponentSize()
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
            IconButton(
                onClick = { onSpeak(japaneseText, true) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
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

@Composable
fun StudyActionBar(
    japaneseText: String,
    isBookmarked: Boolean,
    onSpeak: (String, Boolean) -> Unit,
    onBookmark: () -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "study"
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        FilledTonalButton(
            onClick = { onSpeak(japaneseText, false) },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            modifier = Modifier
                .height(40.dp)
                .testTag("${tagPrefix}_speak_btn")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Dengar", style = MaterialTheme.typography.labelMedium)
        }

        OutlinedButton(
            onClick = { onSpeak(japaneseText, true) },
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            modifier = Modifier
                .height(40.dp)
                .testTag("${tagPrefix}_slow_btn")
        ) {
            Icon(
                imageVector = Icons.Outlined.SlowMotionVideo,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("0.7x", style = MaterialTheme.typography.labelMedium)
        }

        Spacer(modifier = Modifier.weight(1f))

        IconButton(
            onClick = onBookmark,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("${tagPrefix}_bookmark_btn")
        ) {
            Icon(
                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = if (isBookmarked) "Batal simpan dari Flashcard" else "Simpan ke Flashcard",
                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .minimumInteractiveComponentSize()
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
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 4f), 0f)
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
                    .drawBehind {
                        drawCircle(
                            color = dashedStroke,
                            radius = size.minDimension / 2f,
                            style = Stroke(
                                width = 1.3.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(9f, 6f), 0f)
                            )
                        )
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
