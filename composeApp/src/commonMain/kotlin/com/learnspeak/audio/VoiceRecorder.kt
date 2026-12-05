package com.learnspeak.audio

/**
 * Records the parent's / therapist's own voice for a syllable or word, stored only on the device
 * (private app storage, never uploaded). When a recording exists for a text, the game plays it
 * instead of text-to-speech.
 */
interface VoiceRecorder {
    suspend fun requestPermission(): Boolean

    /** Starts recording the model for [text]. Returns false if the microphone isn't available. */
    fun start(text: String): Boolean

    /** Stops and saves. Returns the file path, or null if nothing was recorded. */
    fun stop(): String?

    fun isRecording(): Boolean

    /** Path of the saved recording for [text], or null. */
    fun recordingFor(text: String): String?

    fun delete(text: String)
}

object RecordingKeys {
    /** A stable, file-name-safe key for a (nikud) text. */
    fun keyFor(text: String): String {
        var h = 1125899906842597L // simple 64-bit string hash, stable across platforms
        for (c in text.trim()) h = 31 * h + c.code
        return "rec_" + h.toULong().toString(16)
    }
}
