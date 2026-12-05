package com.learnspeak.audio

import com.learnspeak.resources.Res
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi

/**
 * Speaks Hebrew to the child. Plays a bundled recording when one exists and otherwise
 * falls back to the device's Hebrew (he-IL) text-to-speech voice.
 */
interface HebrewAudioPlayer {
    /** Reads [text] aloud with text-to-speech. Text with nikud is pronounced more accurately. */
    fun speak(text: String)

    /**
     * Plays the recording at [clipPath] (relative to composeResources, e.g. "files/audio/lion.mp3")
     * or, when there is none or it can't be loaded, speaks [fallbackText].
     */
    fun play(fallbackText: String, clipPath: String? = null)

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
