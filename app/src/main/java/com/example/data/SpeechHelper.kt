package com.example.data

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

private const val TAG = "SpeechHelper"

class SpeechHelper(context: Context) {
    private var tts: TextToSpeech? = null
    private var isReady = false
    private var currentLanguageTag = "ro-RO"

    private val _speakingId = MutableStateFlow<String?>(null)
    val speakingId: StateFlow<String?> = _speakingId.asStateFlow()

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engine = tts ?: return@TextToSpeech
                val roLocale = Locale.forLanguageTag("ro-RO")
                val roResult = engine.setLanguage(roLocale)
                if (roResult == TextToSpeech.LANG_MISSING_DATA ||
                    roResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    Log.w(TAG, "Romanian TTS not available, falling back to default locale")
                    engine.setLanguage(Locale.getDefault())
                }
                engine.setSpeechRate(0.95f)
                engine.setPitch(1.06f)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        if (_speakingId.value == utteranceId) {
                            _speakingId.value = null
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (_speakingId.value == utteranceId) {
                            _speakingId.value = null
                        }
                    }
                })
                isReady = true
            } else {
                Log.w(TAG, "TextToSpeech init failed with status=$status")
            }
        }
    }

    fun setLanguageTag(bcp47Tag: String) {
        currentLanguageTag = bcp47Tag.ifBlank { "ro-RO" }
        val engine = tts ?: return
        if (!isReady) return
        val locale = Locale.forLanguageTag(currentLanguageTag)
        val result = engine.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA ||
            result == TextToSpeech.LANG_NOT_SUPPORTED
        ) {
            Log.w(TAG, "TTS language $currentLanguageTag not available, keeping fallback")
        }
    }

    fun setRegionalVoiceRhythm(rate: Float, pitch: Float) {
        val engine = tts ?: return
        if (!isReady) return
        engine.setSpeechRate(rate.coerceIn(0.75f, 1.25f))
        engine.setPitch(pitch.coerceIn(0.85f, 1.20f))
    }

    fun toggleSpeak(id: String, text: String) {
        if (_speakingId.value == id) {
            stop()
            return
        }
        speakNow(id, text)
    }

    fun speakNow(id: String, text: String) {
        val engine = tts
        if (!isReady || engine == null || text.isBlank()) return
        val cleanText = text.replace(Regex("[*_#`]+"), "")
        _speakingId.value = id
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, id)
    }

    fun stop() {
        tts?.stop()
        _speakingId.value = null
    }

    fun release() {
        stop()
        tts?.shutdown()
        tts = null
    }
}
