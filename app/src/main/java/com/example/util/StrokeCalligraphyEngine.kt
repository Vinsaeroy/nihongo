package com.example.util

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.data.curriculum.StrokeGuide
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Result of real-time single-stroke evaluation as soon as the learner lifts their finger
 * (inspired by minnanihongo.id / KanjiVG Kakijun interactive quiz).
 */
data class SingleStrokeEvaluation(
    val isMatch: Boolean,
    val scorePercent: Int,
    val feedbackId: String,
    val isReversedDirection: Boolean = false
)

/**
 * Smooth Japanese calligraphy spline & stroke-matching engine:
 * - Converts sparse control points into silky Catmull-Rom curves (zero angular polylines).
 * - Draws tapered sumi-ink calligraphy strokes supporting Tome, Hane, and Harai endings.
 * - Evaluates each drawn stroke in real time for start/end accuracy, direction, and curve shape.
 */
object StrokeCalligraphyEngine {

    /**
     * Generates a smooth dense curve from normalized [0..1] guide control points
     * using Catmull-Rom interpolation so curved Hiragana/Katakana render gracefully.
     */
    fun sampleSmoothCurve(
        points: List<Pair<Float, Float>>,
        samplesPerSegment: Int = 14
    ): List<Offset> {
        if (points.isEmpty()) return emptyList()
        val raw = points.map { Offset(it.first, it.second) }
        if (raw.size == 1) return raw
        if (raw.size == 2) {
            val out = ArrayList<Offset>(samplesPerSegment + 1)
            for (i in 0..samplesPerSegment) {
                val t = i.toFloat() / samplesPerSegment.toFloat()
                out.add(
                    Offset(
                        raw[0].x + (raw[1].x - raw[0].x) * t,
                        raw[0].y + (raw[1].y - raw[0].y) * t
                    )
                )
            }
            return out
        }

        val out = ArrayList<Offset>((raw.size - 1) * samplesPerSegment + 1)
        for (i in 0 until raw.size - 1) {
            val p0 = raw[(i - 1).coerceAtLeast(0)]
            val p1 = raw[i]
            val p2 = raw[i + 1]
            val p3 = raw[(i + 2).coerceAtMost(raw.lastIndex)]

            // Detect sharp corner (> 65 deg turn, e.g. Katakana corners コ, ア, ユ, ヌ, フ)
            // and keep corner crisp while smoothly curving gentle bends.
            val prevSharp = isSharpCorner(p0, p1, p2)
            val nextSharp = isSharpCorner(p1, p2, p3)
            val c0 = if (prevSharp) p1 else p0
            val c3 = if (nextSharp) p2 else p3

            val steps = if (i == raw.size - 2) samplesPerSegment else samplesPerSegment - 1
            for (step in 0..steps) {
                val t = step.toFloat() / samplesPerSegment.toFloat()
                out.add(catmullRom(c0, p1, p2, c3, t))
            }
        }
        return out
    }

    private fun isSharpCorner(a: Offset, b: Offset, c: Offset): Boolean {
        val v1x = b.x - a.x
        val v1y = b.y - a.y
        val v2x = c.x - b.x
        val v2y = c.y - b.y
        val len1 = hypot(v1x.toDouble(), v1y.toDouble())
        val len2 = hypot(v2x.toDouble(), v2y.toDouble())
        if (len1 < 0.01 || len2 < 0.01) return false
        val dot = (v1x * v2x + v1y * v2y) / (len1 * len2)
        // cos(65 deg) ~ 0.42; smaller dot means sharper turn
        return dot < 0.35
    }

    private fun catmullRom(
        p0: Offset,
        p1: Offset,
        p2: Offset,
        p3: Offset,
        t: Float
    ): Offset {
        val t2 = t * t
        val t3 = t2 * t
        val x = 0.5f * (
            (2f * p1.x) +
                (-p0.x + p2.x) * t +
                (2f * p0.x - 5f * p1.x + 4f * p2.x - p3.x) * t2 +
                (-p0.x + 3f * p1.x - 3f * p2.x + p3.x) * t3
            )
        val y = 0.5f * (
            (2f * p1.y) +
                (-p0.y + p2.y) * t +
                (2f * p0.y - 5f * p1.y + 4f * p2.y - p3.y) * t2 +
                (-p0.y + 3f * p1.y - 3f * p2.y + p3.y) * t3
            )
        return Offset(x.coerceIn(0.02f, 0.98f), y.coerceIn(0.02f, 0.98f))
    }

    /**
     * Resamples a polyline to [targetCount] evenly-spaced points by arc length.
     */
    fun resample(points: List<Offset>, targetCount: Int = 18): List<Offset> {
        if (points.size < 2 || targetCount < 2) return points
        val cumLen = FloatArray(points.size)
        var total = 0f
        for (i in 1 until points.size) {
            total += dist(points[i - 1], points[i])
            cumLen[i] = total
        }
        if (total < 1e-4f) return List(targetCount) { points.first() }

        val res = ArrayList<Offset>(targetCount)
        var segIdx = 0
        for (k in 0 until targetCount) {
            val targetDist = total * (k.toFloat() / (targetCount - 1).toFloat())
            while (segIdx < cumLen.size - 2 && cumLen[segIdx + 1] < targetDist) {
                segIdx++
            }
            val segStart = cumLen[segIdx]
            val segEnd = cumLen[segIdx + 1]
            val segLen = (segEnd - segStart).coerceAtLeast(1e-5f)
            val localT = ((targetDist - segStart) / segLen).coerceIn(0f, 1f)
            val a = points[segIdx]
            val b = points[segIdx + 1]
            res.add(Offset(a.x + (b.x - a.x) * localT, a.y + (b.y - a.y) * localT))
        }
        return res
    }

    /**
     * Evaluates a single drawn user stroke in real time against the target [StrokeGuide].
     * Detects wrong direction ("Arah terbalik"), off-start, off-path, and returns a fair
     * learner-friendly accuracy score suitable for phone touchscreens.
     */
    fun evaluateSingleStroke(
        userStroke: List<Offset>,
        guide: StrokeGuide,
        strokeNumber: Int
    ): SingleStrokeEvaluation {
        if (userStroke.size < 2 || guide.points.size < 2) {
            return SingleStrokeEvaluation(
                isMatch = false,
                scorePercent = 0,
                feedbackId = "Tarik goresan ke-$strokeNumber lebih jelas mengikuti alur."
            )
        }

        val smoothGuide = sampleSmoothCurve(guide.points, samplesPerSegment = 10)
        val guideLen = pathLength(smoothGuide)
        val userLen = pathLength(userStroke)

        // Short dot / ten-ten / maru stroke handling
        if (guideLen < 0.16f) {
            val gMid = smoothGuide[smoothGuide.size / 2]
            val uMid = userStroke[userStroke.size / 2]
            val midDist = dist(gMid, uMid)
            val isOk = midDist <= 0.24f && userLen <= 0.42f
            val score = ((1f - (midDist / 0.30f)).coerceIn(0.65f, 1f) * 100f).toInt()
            return if (isOk) {
                SingleStrokeEvaluation(
                    isMatch = true,
                    scorePercent = score,
                    feedbackId = "Goresan $strokeNumber tepat!"
                )
            } else {
                SingleStrokeEvaluation(
                    isMatch = false,
                    scorePercent = 35,
                    feedbackId = "Titik/goresan pendek ke-$strokeNumber agak melenceng. Coba tepat di tanda nomor $strokeNumber."
                )
            }
        }

        // Prevent tiny accidental taps from passing long strokes
        if (userLen < guideLen * 0.32f) {
            return SingleStrokeEvaluation(
                isMatch = false,
                scorePercent = 25,
                feedbackId = "Goresan ke-$strokeNumber terlalu pendek. Tarik sampai selesai."
            )
        }

        val uSampled = resample(userStroke, 18)
        val gSampled = resample(smoothGuide, 18)

        val forwardAvgDist = averagePairwiseDist(uSampled, gSampled)
        val reverseAvgDist = averagePairwiseDist(uSampled.reversed(), gSampled)

        val startDist = dist(uSampled.first(), gSampled.first())
        val endDist = dist(uSampled.last(), gSampled.last())

        // Check overall direction (only meaningful when guide is not a closed loop like の/maru)
        val guideChord = dist(gSampled.first(), gSampled.last())
        val isOpenStroke = guideChord > 0.16f
        val isReversed = isOpenStroke && (reverseAvgDist + 0.045f < forwardAvgDist)

        if (isReversed) {
            return SingleStrokeEvaluation(
                isMatch = false,
                scorePercent = 30,
                feedbackId = "Arah goresan ke-$strokeNumber terbalik! Mulai dari titik $strokeNumber lalu ikuti arah panah.",
                isReversedDirection = true
            )
        }

        // Forgiving phone-friendly thresholds while still enforcing true stroke order & path
        val passes = forwardAvgDist <= 0.21f && startDist <= 0.27f && endDist <= 0.30f

        val rawScore = (1f - (forwardAvgDist / 0.28f)).coerceIn(0f, 1f)
        val scorePercent = (rawScore * 100f).toInt().coerceIn(if (passes) 72 else 20, 100)

        return if (passes) {
            SingleStrokeEvaluation(
                isMatch = true,
                scorePercent = scorePercent,
                feedbackId = "Goresan $strokeNumber mantap!"
            )
        } else if (startDist > 0.27f) {
            SingleStrokeEvaluation(
                isMatch = false,
                scorePercent = scorePercent,
                feedbackId = "Titik awal goresan ke-$strokeNumber melenceng. Mulai tepat dari lingkaran $strokeNumber."
            )
        } else {
            SingleStrokeEvaluation(
                isMatch = false,
                scorePercent = scorePercent,
                feedbackId = "Bentuk goresan ke-$strokeNumber belum pas. Tekan 'Petunjuk' untuk melihat gerakannya."
            )
        }
    }

    private fun averagePairwiseDist(a: List<Offset>, b: List<Offset>): Float {
        val n = min(a.size, b.size).coerceAtLeast(1)
        var sum = 0f
        for (i in 0 until n) {
            sum += dist(a[i], b[i])
        }
        return sum / n.toFloat()
    }

    private fun pathLength(pts: List<Offset>): Float {
        var total = 0f
        for (i in 1 until pts.size) {
            total += dist(pts[i - 1], pts[i])
        }
        return total
    }

    private fun dist(a: Offset, b: Offset): Float =
        hypot((a.x - b.x).toDouble(), (a.y - b.y).toDouble()).toFloat()

    /**
     * Draws a smooth calligraphic Japanese brush stroke with natural pressure tapering
     * (thicker entry *iri*, graceful body, and tapered *Harai* / *Hane* / crisp *Tome* ending).
     * Returns the current tip [Offset] in pixel coordinates (for animating brush cursor / arrow).
     */
    fun DrawScope.drawCalligraphyStroke(
        smoothNormPoints: List<Offset>,
        fraction: Float,
        color: Color,
        baseWidthPx: Float,
        endingStyle: String = "Tome",
        drawArrowAtTip: Boolean = false
    ): Offset? {
        if (smoothNormPoints.size < 2 || fraction <= 0f) return null
        val w = size.width
        val h = size.height
        val scaled = smoothNormPoints.map { Offset(it.x * w, it.y * h) }

        val cumLen = FloatArray(scaled.size)
        var totalLen = 0f
        for (i in 1 until scaled.size) {
            totalLen += dist(scaled[i - 1], scaled[i])
            cumLen[i] = totalLen
        }
        if (totalLen < 0.5f) {
            drawCircle(color = color, radius = baseWidthPx * 0.55f, center = scaled.first())
            return scaled.first()
        }

        val targetLen = totalLen * fraction.coerceIn(0f, 1f)
        val isHarai = endingStyle.contains("Harai", ignoreCase = true)
        val isHane = endingStyle.contains("Hane", ignoreCase = true)

        var tip = scaled.first()
        var prevForAngle = scaled.first()

        // Draw segmented calligraphy ribbon with subtle brush-width variation
        for (i in 0 until scaled.size - 1) {
            val segStartDist = cumLen[i]
            if (segStartDist >= targetLen) break
            val segEndDist = cumLen[i + 1]
            val segLen = (segEndDist - segStartDist).coerceAtLeast(1e-4f)

            val start = scaled[i]
            val end = if (segEndDist <= targetLen) {
                scaled[i + 1]
            } else {
                val localT = ((targetLen - segStartDist) / segLen).coerceIn(0f, 1f)
                Offset(start.x + (scaled[i + 1].x - start.x) * localT, start.y + (scaled[i + 1].y - start.y) * localT)
            }

            val normPos = ((segStartDist + segEndDist) * 0.5f / totalLen).coerceIn(0f, 1f)
            val widthFactor = calligraphyWidthFactor(normPos, isHarai = isHarai, isHane = isHane)

            drawLine(
                color = color,
                start = start,
                end = end,
                strokeWidth = baseWidthPx * widthFactor,
                cap = StrokeCap.Round
            )

            prevForAngle = start
            tip = end
        }

        if (drawArrowAtTip && dist(tip, prevForAngle) > 2f) {
            val angle = atan2((tip.y - prevForAngle.y).toDouble(), (tip.x - prevForAngle.x).toDouble())
            val arrowLen = max(baseWidthPx * 1.15f, 11f)
            val spread = 0.55
            val wing1 = Offset(
                tip.x - (arrowLen * cos(angle - spread)).toFloat(),
                tip.y - (arrowLen * sin(angle - spread)).toFloat()
            )
            val wing2 = Offset(
                tip.x - (arrowLen * cos(angle + spread)).toFloat(),
                tip.y - (arrowLen * sin(angle + spread)).toFloat()
            )
            drawLine(color = color, start = tip, end = wing1, strokeWidth = baseWidthPx * 0.48f, cap = StrokeCap.Round)
            drawLine(color = color, start = tip, end = wing2, strokeWidth = baseWidthPx * 0.48f, cap = StrokeCap.Round)
        }

        return tip
    }

    /**
     * Subtle calligraphy brush width curve along stroke progress t in [0..1]:
     * - Iri (entry): slight expressive press (1.12x)
     * - Body: balanced ink width (0.94x..1.02x)
     * - Harai (sweep): smooth taper down to 0.30x
     * - Hane (hook): taper down to 0.48x
     * - Tome (stop): firm rounded finish (1.04x)
     */
    private fun calligraphyWidthFactor(t: Float, isHarai: Boolean, isHane: Boolean): Float {
        return when {
            t < 0.12f -> 1.12f - (t / 0.12f) * 0.12f
            isHarai && t > 0.68f -> {
                val u = ((t - 0.68f) / 0.32f).coerceIn(0f, 1f)
                1.0f - u * 0.70f
            }
            isHane && t > 0.80f -> {
                val u = ((t - 0.80f) / 0.20f).coerceIn(0f, 1f)
                1.0f - u * 0.52f
            }
            !isHarai && !isHane && t > 0.88f -> 1.04f
            else -> 0.94f + 0.06f * sin(t * PI).toFloat()
        }
    }

    /**
     * Smooth freehand ink stroke renderer while the user's finger is actively moving.
     */
    fun DrawScope.drawLiveFingerStroke(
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
            path.quadraticTo(prev.x, prev.y, (prev.x + curr.x) / 2f, (prev.y + curr.y) / 2f)
        }
        val last = Offset(normalizedPoints.last().x * size.width, normalizedPoints.last().y * size.height)
        path.lineTo(last.x, last.y)

        drawPath(
            path = path,
            color = color,
            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
