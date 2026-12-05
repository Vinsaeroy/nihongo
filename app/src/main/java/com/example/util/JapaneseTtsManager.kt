package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

/**
 * Lifecycle-safe wrapper around Android's built-in TextToSpeech engine
 * configured for Japanese pronunciation (Locale.JAPANESE) with adjustable speed
 * and natural inter-line pauses for slow beginner dialogue shadowing.
 */
class JapaneseTtsManager(context: Context) {
    private var tts: TextToSpeech? = null

    @Volatile
    var isReady: Boolean = false
        private set

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = try {
                        tts?.setLanguage(Locale.JAPANESE) ?: TextToSpeech.LANG_NOT_SUPPORTED
                    } catch (_: Exception) {
                        TextToSpeech.LANG_NOT_SUPPORTED
                    }
                    isReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                    if (!isReady) {
                        Log.w("JapaneseTTS", "Japanese TTS voice unavailable on device; falling back to default")
                        isReady = true
                    }
                } else {
                    Log.w("JapaneseTTS", "TextToSpeech init failed with status=$status")
                }
            }
        } catch (e: Exception) {
            Log.w("JapaneseTTS", "TextToSpeech unavailable on device: ${e.message}")
            tts = null
            isReady = false
        }
    }

    fun speak(japaneseText: String, slow: Boolean = false) {
        speakWithRate(japaneseText, if (slow) 0.62f else 0.90f)
    }

    fun speakWithRate(japaneseText: String, rate: Float) {
        val engine = tts ?: return
        if (!isReady || japaneseText.isBlank()) return
        try {
            engine.setSpeechRate(rate.coerceIn(0.42f, 1.15f))
            engine.speak(japaneseText, TextToSpeech.QUEUE_FLUSH, null, "jp_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.w("JapaneseTTS", "Failed to speak Japanese text: ${e.message}")
        }
    }

    /**
     * Speaks a multi-turn dialogue line-by-line at a clear learner speed with a
     * breathing pause between each speaker turn so beginners can easily follow and shadow.
     */
    fun speakDialogueLines(
        lines: List<String>,
        rate: Float = 0.62f,
        pauseMs: Long = 700L
    ) {
        val engine = tts ?: return
        val cleanLines = lines.map { it.trim() }.filter { it.isNotEmpty() }
        if (!isReady || cleanLines.isEmpty()) return
        try {
            engine.stop()
            engine.setSpeechRate(rate.coerceIn(0.42f, 1.15f))
            val baseId = System.currentTimeMillis()
            cleanLines.forEachIndexed { idx, line ->
                val queueMode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                engine.speak(line, queueMode, null, "jp_dlg_${baseId}_$idx")
                if (idx < cleanLines.lastIndex && pauseMs > 0L) {
                    engine.playSilentUtterance(pauseMs, TextToSpeech.QUEUE_ADD, "jp_pause_${baseId}_$idx")
                }
            }
        } catch (e: Exception) {
            Log.w("JapaneseTTS", "Failed to speak Japanese dialogue: ${e.message}")
        }
    }

    fun stop() {
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        isReady = false
    }
}
