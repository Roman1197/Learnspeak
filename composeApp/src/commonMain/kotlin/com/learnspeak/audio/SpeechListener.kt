package com.learnspeak.audio

/**
 * On-device speech recognition used to check how close the child's answer is to the target.
 * Implementations must keep audio on the device (no cloud recognition).
 */
interface SpeechListener {
    /** True if on-device Hebrew recognition can be used on this device right now. */
    fun isAvailable(): Boolean

    /**
     * Listens once. Returns the recogniser's guesses (best first), an empty list when it heard
     * nothing it could recognise, or null when recognition isn't available (callers then fall back
     * to plain voice-activity detection). [onLevel] reports loudness 0..1 while listening.
     */
    suspend fun listen(maxMillis: Long, onLevel: (Float) -> Unit): List<String>?

    fun cancel()

    /** Asks the system to download the offline Hebrew speech pack, where supported. */
    fun requestOfflinePack(): Boolean
}
