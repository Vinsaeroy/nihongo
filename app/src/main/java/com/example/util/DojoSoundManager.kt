package com.example.util

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Lightweight, zero-dependency synthesized sound effect engine using Android AudioTrack.
 * Generates classic Japanese quiz chimes ("Pin-Pon!" for correct, "Bu-Buu!" for wrong,
 * celebratory fanfare for victory, and soft koto chime for strokes & flashcards).
 */
class DojoSoundManager {
    private val sampleRate = 22050
    private val enabled = AtomicBoolean(true)
    private val released = AtomicBoolean(false)
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    @Volatile
    private var currentTrack: AudioTrack? = null

    val isEnabled: Boolean
        get() = enabled.get()

    fun setEnabled(value: Boolean) {
        enabled.set(value)
        if (!value) {
            stopCurrent()
        }
    }

    /**
     * Japanese quiz "Pin-Pon!" (ピンポン！) bell chime.
     * Pitch gently ascends with combo streak for extra satisfaction.
     */
    fun playCorrect(combo: Int = 1) {
        if (!enabled.get() || released.get()) return
        val semitoneBoost = (combo - 1).coerceIn(0, 5)
        val pitchMultiplier = 2.0.pow(semitoneBoost / 12.0)
        val pinFreq = 783.99 * pitchMultiplier   // G5 base
        val ponFreq = 1046.50 * pitchMultiplier  // C6 base
        executor.execute {
            val pcm = buildSequence(
                listOf(
                    ToneSegment(freqHz = pinFreq, durationMs = 115, volume = 0.55, timbre = Timbre.BELL),
                    ToneSegment(freqHz = 0.0, durationMs = 28, volume = 0.0, timbre = Timbre.SILENCE),
                    ToneSegment(freqHz = ponFreq, durationMs = 270, volume = 0.62, timbre = Timbre.BELL)
                )
            )
            playPcm(pcm)
        }
    }

    /**
     * Japanese quiz "Bu-Buu!" (ブブー！) soft buzzer for wrong answers.
     */
    fun playWrong() {
        if (!enabled.get() || released.get()) return
        executor.execute {
            val pcm = buildSequence(
                listOf(
                    ToneSegment(freqHz = 185.0, durationMs = 125, volume = 0.48, timbre = Timbre.SOFT_BUZZ),
                    ToneSegment(freqHz = 0.0, durationMs = 45, volume = 0.0, timbre = Timbre.SILENCE),
                    ToneSegment(freqHz = 146.83, durationMs = 250, volume = 0.52, timbre = Timbre.SOFT_BUZZ)
                )
            )
            playPcm(pcm)
        }
    }

    /**
     * Celebratory rising fanfare for passing an exam or finishing a quiz mission.
     */
    fun playVictory() {
        if (!enabled.get() || released.get()) return
        executor.execute {
            val pcm = buildSequence(
                listOf(
                    ToneSegment(freqHz = 523.25, durationMs = 105, volume = 0.50, timbre = Timbre.BELL),
                    ToneSegment(freqHz = 659.25, durationMs = 105, volume = 0.54, timbre = Timbre.BELL),
                    ToneSegment(freqHz = 783.99, durationMs = 115, volume = 0.58, timbre = Timbre.BELL),
                    ToneSegment(freqHz = 1046.50, durationMs = 340, volume = 0.64, timbre = Timbre.BELL)
                )
            )
            playPcm(pcm)
        }
    }

    /**
     * Gentle Japanese koto pluck / chime for completed writing strokes or mastered flashcards.
     */
    fun playStrokeChime() {
        if (!enabled.get() || released.get()) return
        executor.execute {
            val pcm = buildSequence(
                listOf(
                    ToneSegment(freqHz = 880.0, durationMs = 140, volume = 0.42, timbre = Timbre.BELL)
                )
            )
            playPcm(pcm)
        }
    }

    fun release() {
        released.set(true)
        stopCurrent()
        runCatching { executor.shutdownNow() }
    }

    private fun stopCurrent() {
        val old = currentTrack
        currentTrack = null
        if (old != null) {
            runCatching {
                if (old.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    old.stop()
                }
                old.release()
            }
        }
    }

    private fun playPcm(pcm: ShortArray) {
        if (released.get() || pcm.isEmpty()) return
        stopCurrent()
        runCatching {
            val bufferBytes = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(pcm, 0, pcm.size)
            currentTrack = track
            track.play()
        }
    }

    private enum class Timbre { BELL, SOFT_BUZZ, SILENCE }

    private data class ToneSegment(
        val freqHz: Double,
        val durationMs: Int,
        val volume: Double,
        val timbre: Timbre
    )

    private fun buildSequence(segments: List<ToneSegment>): ShortArray {
        val totalSamples = segments.sumOf { (sampleRate * it.durationMs) / 1000 }
        val buffer = ShortArray(totalSamples)
        var offset = 0

        for (seg in segments) {
            val count = (sampleRate * seg.durationMs) / 1000
            if (seg.timbre == Timbre.SILENCE || seg.freqHz <= 0.0) {
                offset += count
                continue
            }
            val attackSamples = (sampleRate * 0.008).toInt().coerceAtLeast(1)
            val releaseSamples = (sampleRate * 0.025).toInt().coerceAtLeast(1)

            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate.toDouble()
                val rawWave = when (seg.timbre) {
                    Timbre.BELL -> {
                        val fundamental = sin(2.0 * PI * seg.freqHz * t)
                        val harmonic2 = 0.32 * sin(2.0 * PI * seg.freqHz * 2.0 * t)
                        val harmonic3 = 0.12 * sin(2.0 * PI * seg.freqHz * 3.0 * t)
                        val decay = exp(-6.5 * t)
                        (fundamental + harmonic2 + harmonic3) * decay
                    }
                    Timbre.SOFT_BUZZ -> {
                        val f1 = sin(2.0 * PI * seg.freqHz * t)
                        val f2 = 0.45 * sin(2.0 * PI * seg.freqHz * 2.0 * t)
                        val f3 = 0.25 * sin(2.0 * PI * seg.freqHz * 3.0 * t)
                        val f4 = 0.12 * sin(2.0 * PI * seg.freqHz * 4.0 * t)
                        val decay = exp(-2.2 * t)
                        (f1 + f2 + f3 + f4) * 0.62 * decay
                    }
                    Timbre.SILENCE -> 0.0
                }

                val attackEnv = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
                val remaining = count - 1 - i
                val releaseEnv = if (remaining < releaseSamples) remaining.toDouble() / releaseSamples else 1.0
                val sampleVal = (rawWave * attackEnv * releaseEnv * seg.volume * Short.MAX_VALUE)
                    .toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())

                if (offset + i < buffer.size) {
                    buffer[offset + i] = sampleVal.toShort()
                }
            }
            offset += count
        }
        return buffer
    }
}
