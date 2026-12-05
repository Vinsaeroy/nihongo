package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import java.util.Locale

/**
 * Lifecycle-safe wrapper around Android's built-in TextToSpeech engine
 * configured for Japanese pronunciation (Locale.JAPANESE) with adjustable speed.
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
        val engine = tts ?: return
        if (!isReady || japaneseText.isBlank()) return
        try {
            engine.setSpeechRate(if (slow) 0.68f else 0.96f)
            engine.speak(japaneseText, TextToSpeech.QUEUE_FLUSH, null, "jp_${System.currentTimeMillis()}")
        } catch (e: Exception) {
            Log.w("JapaneseTTS", "Failed to speak Japanese text: ${e.message}")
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
