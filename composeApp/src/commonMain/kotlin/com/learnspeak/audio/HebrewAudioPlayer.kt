package com.learnspeak.audio

import com.learnspeak.resources.Res
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Speaks Hebrew to the child, fully offline. Priority for any text:
 *   1. a local recording made by the parent/therapist (see [VoiceRecorder]),
 *   2. a bundled clip (composeResources/files/...),
 *   3. the device's Hebrew (he-IL) text-to-speech voice.
 */
interface HebrewAudioPlayer {
    /** Reads [text] aloud with text-to-speech. Text with nikud is pronounced more accurately. */
    fun speak(text: String)

    /**
     * Plays the recording at [clipPath] (relative to composeResources, e.g. "files/audio/lion.mp3")
     * or, when there is none or it can't be loaded, speaks [fallbackText].
     */
    fun play(fallbackText: String, clipPath: String? = null)

    /** Plays an audio file from the device's private storage (a parent/therapist recording). */
    fun playFile(path: String)

    /** Plays a short generated sound effect (WAV bytes, see [SoundFx]). */
    fun playEffect(wavBytes: ByteArray)

    /** Text-to-speech speed; 1.0 is normal, lower is slower and clearer. */
    fun setSpeechRate(rate: Float)

    fun stop()

    /** True while speech or a clip is playing (used to ignore the app's own voice on the microphone). */
    fun isSpeaking(): Boolean
}

/** Shared logic for the platform players: loads bundled clips and handles the TTS fallback. */
abstract class BaseHebrewAudioPlayer : HebrewAudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var clipJob: Job? = null

    /** Platform playback of an encoded audio file (mp3/m4a/wav). */
    protected abstract fun playBytes(bytes: ByteArray)

    override fun playEffect(wavBytes: ByteArray) {
        runCatching { playBytes(wavBytes) }
    }

    @OptIn(ExperimentalResourceApi::class)
    override fun play(fallbackText: String, clipPath: String?) {
        clipJob?.cancel()
        if (clipPath == null) {
            speak(fallbackText)
            return
        }
        clipJob = scope.launch {
            val bytes = runCatching { Res.readBytes(clipPath) }.getOrNull()
            if (bytes != null && bytes.isNotEmpty()) {
                runCatching { playBytes(bytes) }.onFailure { speak(fallbackText) }
            } else {
                speak(fallbackText)
            }
        }
    }
}

/**
 * Waits (suspending) until the player has finished, so turns never overlap: first waits for the
 * speech engine to actually start (it can take a moment), then for it to stop.
 */
suspend fun HebrewAudioPlayer.awaitQuiet(maxMillis: Long = 10_000, startTimeoutMillis: Long = 1_200) {
    var waited = 0L
    while (!isSpeaking() && waited < startTimeoutMillis) {
        delay(50)
        waited += 50
    }
    waited = 0L
    while (isSpeaking() && waited < maxMillis) {
        delay(80)
        waited += 80
    }
}
