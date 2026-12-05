package com.example.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Lifecycle-safe wrapper around Android's built-in TextToSpeech engine
 * configured for Japanese pronunciation (Locale.JAPANESE) with adjustable speed,
 * natural inter-line pauses for dialogue shadowing, and live playback state
 * tracking so users can stop audio playback at any moment.
 */
class JapaneseTtsManager(context: Context) {
    private var tts: TextToSpeech? = null
    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    @Volatile
    private var lastUtteranceId: String? = null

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
                    tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            if (utteranceId != null) {
                                _isSpeaking.value = true
                            }
                        }

                        override fun onDone(utteranceId: String?) {
                            if (utteranceId == lastUtteranceId) {
                                _isSpeaking.value = false
                            }
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            if (utteranceId == lastUtteranceId) {
                                _isSpeaking.value = false
                            }
                        }

                        override fun onError(utteranceId: String?, errorCode: Int) {
                            if (utteranceId == lastUtteranceId) {
                                _isSpeaking.value = false
                            }
                        }

                        override fun onStop(utteranceId: String?, interrupted: Boolean) {
                            if (interrupted || utteranceId == lastUtteranceId) {
                                _isSpeaking.value = false
                            }
                        }
                    })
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
            val utteranceId = "jp_${System.nanoTime()}"
            lastUtteranceId = utteranceId
            _isSpeaking.value = true
            engine.setSpeechRate(rate.coerceIn(0.42f, 1.15f))
            val status = engine.speak(japaneseText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
            if (status == TextToSpeech.ERROR) {
                _isSpeaking.value = false
            }
        } catch (e: Exception) {
            _isSpeaking.value = false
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
            val baseId = System.nanoTime()
            val finalId = "jp_dlg_${baseId}_${cleanLines.lastIndex}"
            lastUtteranceId = finalId
            _isSpeaking.value = true
            cleanLines.forEachIndexed { idx, line ->
                val queueMode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                val lineId = "jp_dlg_${baseId}_$idx"
                engine.speak(line, queueMode, null, lineId)
                if (idx < cleanLines.lastIndex && pauseMs > 0L) {
                    engine.playSilentUtterance(pauseMs, TextToSpeech.QUEUE_ADD, "jp_pause_${baseId}_$idx")
                }
            }
        } catch (e: Exception) {
            _isSpeaking.value = false
            Log.w("JapaneseTTS", "Failed to speak Japanese dialogue: ${e.message}")
        }
    }

    fun stop() {
        lastUtteranceId = null
        _isSpeaking.value = false
        try {
            tts?.stop()
        } catch (_: Exception) {
        }
    }

    fun shutdown() {
        lastUtteranceId = null
        _isSpeaking.value = false
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {
        }
        tts = null
        isReady = false
    }
}
