package com.example.tasmee

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Continuous, non-interrupting Arabic SpeechRecognizer engine.
 * Automatically restarts listening across pauses, end-of-speech windows, and transient
 * errors so the microphone NEVER shuts off while Tasmee' mode is active.
 */
class ContinuousArabicSpeechEngine(
    private val context: Context,
    private val onPartialTranscript: (String) -> Unit,
    private val onFinalTranscript: (String) -> Unit,
    private val onRmsChangedCallback: (Float) -> Unit,
    private val onFatalError: (String) -> Unit
) {

    private val mainHandler = Handler(Looper.getMainLooper())
    private var speechRecognizer: SpeechRecognizer? = null
    private var isActive = false
    private var isRestartScheduled = false

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening.asStateFlow()

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun start() {
        if (!isAvailable()) {
            onFatalError("خدمة التعرف على الكلام غير متوفرة على هذا الجهاز.")
            return
        }
        isActive = true
        _isListening.value = true
        mainHandler.post {
            createAndStartRecognizer()
        }
    }

    fun stop() {
        isActive = false
        isRestartScheduled = false
        _isListening.value = false
        mainHandler.removeCallbacksAndMessages(null)
        mainHandler.post {
            destroyRecognizer()
        }
    }

    private fun createRecognizerIntent(): Intent {
        return Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar-SA")
            putExtra(RecognizerIntent.EXTRA_ONLY_RETURN_LANGUAGE_PREFERENCE, true)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            // Extend silence thresholds so natural recitation pauses don't cut the recognizer
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 10_000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 10_000L)
            putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 60_000L)
        }
    }

    private fun createAndStartRecognizer() {
        if (!isActive) return
        isRestartScheduled = false
        destroyRecognizer()

        val recognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
            setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {}
                override fun onBeginningOfSpeech() {}

                override fun onRmsChanged(rmsdB: Float) {
                    val normalized = ((rmsdB + 2f) / 12f).coerceIn(0f, 1f)
                    onRmsChangedCallback(normalized)
                }

                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() {
                    // Do NOT stop — onResults or onError will immediately restart seamlessly
                }

                override fun onError(error: Int) {
                    if (!isActive) return
                    when (error) {
                        SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                            isActive = false
                            _isListening.value = false
                            onFatalError("يرجى منح إذن الميكروفون للاستمرار في التسميع.")
                        }
                        SpeechRecognizer.ERROR_CLIENT,
                        SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> {
                            scheduleRestart(delayMs = 200L, recreate = true)
                        }
                        else -> {
                            // ERROR_NO_MATCH, ERROR_SPEECH_TIMEOUT, ERROR_AUDIO, ERROR_NETWORK:
                            // Seamlessly keep microphone listening without interrupting the reciter
                            scheduleRestart(delayMs = 90L, recreate = false)
                        }
                    }
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty()
                    if (best.isNotBlank()) {
                        onFinalTranscript(best)
                    }
                    if (isActive) {
                        scheduleRestart(delayMs = 60L, recreate = false)
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    val best = matches?.firstOrNull().orEmpty()
                    if (best.isNotBlank()) {
                        onPartialTranscript(best)
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        }

        speechRecognizer = recognizer
        runCatching {
            recognizer.startListening(createRecognizerIntent())
        }.onFailure {
            scheduleRestart(delayMs = 250L, recreate = true)
        }
    }

    private fun scheduleRestart(delayMs: Long, recreate: Boolean) {
        if (!isActive || isRestartScheduled) return
        isRestartScheduled = true
        mainHandler.postDelayed({
            if (!isActive) return@postDelayed
            isRestartScheduled = false
            if (recreate || speechRecognizer == null) {
                createAndStartRecognizer()
            } else {
                runCatching {
                    speechRecognizer?.startListening(createRecognizerIntent())
                }.onFailure {
                    createAndStartRecognizer()
                }
            }
        }, delayMs)
    }

    private fun destroyRecognizer() {
        speechRecognizer?.let { rec ->
            runCatching { rec.cancel() }
            runCatching { rec.destroy() }
        }
        speechRecognizer = null
    }
}
