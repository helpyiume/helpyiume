package com.example.data

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface VoiceUiState {
    data object Idle : VoiceUiState
    data class Listening(val partialText: String = "", val rmsLevel: Float = 0f) : VoiceUiState
    data class Error(val message: String) : VoiceUiState
}

class VoiceInputHelper(private val context: Context) {

    private var recognizer: SpeechRecognizer? = null

    private val _state = MutableStateFlow<VoiceUiState>(VoiceUiState.Idle)
    val state: StateFlow<VoiceUiState> = _state.asStateFlow()

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun startListening(
        languageTag: String = "ro-RO",
        onFinalResult: (String) -> Unit,
    ) {
        if (!isAvailable()) {
            _state.value = VoiceUiState.Error("Recunoașterea vocală nu este disponibilă pe acest dispozitiv.")
            return
        }

        stopListening()
        _state.value = VoiceUiState.Listening()

        val sr = SpeechRecognizer.createSpeechRecognizer(context.applicationContext)
        recognizer = sr

        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                _state.value = VoiceUiState.Listening()
            }

            override fun onBeginningOfSpeech() {}

            override fun onRmsChanged(rmsdB: Float) {
                val current = _state.value
                if (current is VoiceUiState.Listening) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    _state.value = current.copy(rmsLevel = normalized)
                }
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {}

            override fun onError(error: Int) {
                val message = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH -> "Nu te-am auzit clar. Încearcă din nou."
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Nu s-a detectat voce. Apasă și vorbește!"
                    SpeechRecognizer.ERROR_AUDIO -> "Eroare la microfon. Verifică permisiunea."
                    SpeechRecognizer.ERROR_NETWORK,
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Ai nevoie de internet pentru recunoașterea vocală."
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Permisiunea pentru microfon este necesară."
                    else -> "Recunoașterea vocală s-a oprit. Încearcă din nou."
                }
                _state.value = VoiceUiState.Error(message)
            }

            override fun onResults(results: Bundle?) {
                val spoken = results
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                _state.value = VoiceUiState.Idle
                if (spoken.isNotEmpty()) {
                    onFinalResult(spoken)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val partial = partialResults
                    ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()
                    ?.trim()
                    .orEmpty()
                val current = _state.value
                if (current is VoiceUiState.Listening) {
                    _state.value = current.copy(partialText = partial)
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        sr.startListening(intent)
    }

    fun stopListening() {
        try {
            recognizer?.stopListening()
            recognizer?.cancel()
            recognizer?.destroy()
        } catch (_: Exception) {
        } finally {
            recognizer = null
        }
        _state.value = VoiceUiState.Idle
    }

    fun clearError() {
        if (_state.value is VoiceUiState.Error) {
            _state.value = VoiceUiState.Idle
        }
    }
}
