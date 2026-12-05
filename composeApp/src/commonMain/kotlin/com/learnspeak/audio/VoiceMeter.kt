package com.learnspeak.audio

import kotlinx.coroutines.flow.StateFlow

/**
 * Listens to the microphone and reports how loud the child is (0..1). Nothing is recorded or
 * stored: the app only needs to know *that* the child made a sound, so any attempt counts —
 * which is what matters for children who are just starting to talk.
 */
interface VoiceMeter {
    val level: StateFlow<Float>

    /** Asks for microphone access if needed. Returns true when the microphone can be used. */
    suspend fun requestPermission(): Boolean

    fun start()
    fun stop()
}
