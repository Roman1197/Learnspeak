package com.learnspeak

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import com.learnspeak.audio.SpeechListener
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Hebrew recognition with Android's on-device recogniser (Android 12+). Audio never leaves the
 * phone. If the device has no on-device Hebrew model, [listen] returns null and the game falls
 * back to "any sound counts".
 */
class AndroidSpeechListener(private val context: Context) : SpeechListener {
    private var recognizer: SpeechRecognizer? = null
    /** Set when the device tells us Hebrew isn't available on-device. */
    @Volatile private var languageMissing = false

    override fun isAvailable(): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            !languageMissing &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(context)

    private fun intent() = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "he-IL")
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 900L)
        putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 900L)
    }

    override suspend fun listen(maxMillis: Long, onLevel: (Float) -> Unit): List<String>? {
        if (!isAvailable()) return null
        val result = CompletableDeferred<List<String>?>()
        val partials = mutableListOf<String>()
        val sr = runCatching { SpeechRecognizer.createOnDeviceSpeechRecognizer(context) }.getOrNull() ?: return null
        recognizer = sr
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) = onLevel(((rmsdB + 2f) / 12f).coerceIn(0f, 1f))
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
            override fun onPartialResults(partialResults: Bundle?) {
                partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.filter { it.isNotBlank() }?.let { partials.addAll(it) }
            }
            override fun onResults(results: Bundle?) {
                val list = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty().filter { it.isNotBlank() }
                result.complete((list + partials).distinct())
            }
            override fun onError(error: Int) {
                Log.i("SpeechListener", "recognition error $error")
                when (error) {
                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED,
                    SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> {
                        languageMissing = true
                        result.complete(null)
                    }
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> result.complete(null)
                    // NO_MATCH, SPEECH_TIMEOUT, etc.: heard nothing usable — use any partial guesses.
                    else -> result.complete(partials.distinct())
                }
            }
        })
        return try {
            sr.startListening(intent())
            withTimeoutOrNull(maxMillis) { result.await() } ?: run {
                sr.stopListening()
                withTimeoutOrNull(1500) { result.await() } ?: partials.distinct()
            }
        } finally {
            onLevel(0f)
            sr.destroy()
            if (recognizer === sr) recognizer = null
        }
    }

    override fun cancel() {
        recognizer?.cancel()
    }

    override fun requestOfflinePack(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return false
        return runCatching {
            val sr = SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            sr.triggerModelDownload(intent())
            sr.destroy()
            languageMissing = false
            true
        }.getOrDefault(false)
    }
}
