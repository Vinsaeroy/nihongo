package com.example

import androidx.compose.ui.geometry.Offset
import com.example.data.curriculum.KanaCurriculum
import com.example.data.curriculum.KanaStrokeBank
import com.example.util.StrokeCalligraphyEngine
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrokeCalligraphyEngineTest {

    @Test
    fun smoothCurveGeneratesValidPointsForAllHiraganaAndKatakana() {
        val allGlyphs = KanaCurriculum.seionList.flatMap { listOf(it.hiragana, it.katakana) } +
            listOf("が", "ぱ", "きゃ", "シャ")

        allGlyphs.forEach { glyph ->
            val spec = KanaStrokeBank.getSpecFor(glyph)
            assertTrue("Spec for $glyph must have strokes", spec.strokes.isNotEmpty())
            spec.strokes.forEach { stroke ->
                val sampled = StrokeCalligraphyEngine.sampleSmoothCurve(stroke.points)
                assertTrue("Sampled curve for $glyph should have >= 2 points", sampled.size >= 2)
                sampled.forEach { pt ->
                    assertFalse("X must not be NaN for $glyph", pt.x.isNaN())
                    assertFalse("Y must not be NaN for $glyph", pt.y.isNaN())
                    assertTrue("X in [0..1] for $glyph", pt.x in 0f..1f)
                    assertTrue("Y in [0..1] for $glyph", pt.y in 0f..1f)
                }
            }
        }
    }

    @Test
    fun singleStrokeEvaluationMatchesCorrectTraceAndCatchesReversedStroke() {
        val spec = KanaStrokeBank.getSpecFor("あ")
        val firstGuide = spec.strokes.first()
        val smooth = StrokeCalligraphyEngine.sampleSmoothCurve(firstGuide.points)

        // Slight natural human offset (+0.02) along correct direction should pass
        val goodTrace = smooth.map { Offset((it.x + 0.02f).coerceIn(0f, 1f), (it.y - 0.015f).coerceIn(0f, 1f)) }
        val goodEval = StrokeCalligraphyEngine.evaluateSingleStroke(goodTrace, firstGuide, strokeNumber = 1)
        assertTrue("Good trace should pass: ${goodEval.feedbackId}", goodEval.isMatch)
        assertTrue("Good trace score should be >= 72", goodEval.scorePercent >= 72)

        // Drawing the exact same line backwards must be caught as reversed direction
        val reversedTrace = smooth.reversed()
        val revEval = StrokeCalligraphyEngine.evaluateSingleStroke(reversedTrace, firstGuide, strokeNumber = 1)
        assertFalse("Reversed stroke must fail", revEval.isMatch)
        assertTrue("Reversed flag must be true", revEval.isReversedDirection)

        // Drawing far away at the bottom must fail
        val wrongPlace = listOf(Offset(0.15f, 0.90f), Offset(0.85f, 0.90f))
        val wrongEval = StrokeCalligraphyEngine.evaluateSingleStroke(wrongPlace, firstGuide, strokeNumber = 1)
        assertFalse("Far off-path stroke must fail", wrongEval.isMatch)
    }

    @Test
    fun shortTenTenStrokePassesWhenDrawnAccurately() {
        val spec = KanaStrokeBank.getSpecFor("が")
        val tenTen = spec.strokes.last()
        val trace = StrokeCalligraphyEngine.sampleSmoothCurve(tenTen.points)
        val eval = StrokeCalligraphyEngine.evaluateSingleStroke(trace, tenTen, strokeNumber = spec.strokes.size)
        assertTrue("Ten-ten stroke should pass: ${eval.feedbackId}", eval.isMatch)
    }
}
