package com.learnspeak

import com.learnspeak.audio.SpeechListener

/**
 * Not implemented on iOS yet: returns null so the game uses "any sound counts".
 * Next step: SFSpeechRecognizer(locale = he-IL) with requiresOnDeviceRecognition = true and an
 * AVAudioEngine input tap (needs NSSpeechRecognitionUsageDescription in Info.plist).
 */
class IosSpeechListener : SpeechListener {
    override fun isAvailable(): Boolean = false
    override suspend fun listen(maxMillis: Long, onLevel: (Float) -> Unit): List<String>? = null
    override fun cancel() {}
    override fun requestOfflinePack(): Boolean = false
}
