package com.learnspeak

import com.learnspeak.audio.BaseHebrewAudioPlayer
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.AVFAudio.AVAudioPlayer
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance
import platform.AVFAudio.AVSpeechUtteranceDefaultSpeechRate
import platform.AVFAudio.setActive
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.create

/** iOS player: AVAudioPlayer for bundled clips, AVSpeechSynthesizer (he-IL) as the fallback. */
@OptIn(ExperimentalForeignApi::class)
class IosHebrewAudioPlayer : BaseHebrewAudioPlayer() {

    private val synthesizer = AVSpeechSynthesizer()
    private var audioPlayer: AVAudioPlayer? = null
    private var rate = 0.85f

    init {
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayback, error = null)
        session.setActive(true, error = null)
    }

    override fun speak(text: String) {
        audioPlayer?.stop()
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        val utterance = AVSpeechUtterance(string = text)
        utterance.voice = AVSpeechSynthesisVoice.voiceWithLanguage("he-IL")
        utterance.rate = AVSpeechUtteranceDefaultSpeechRate * rate
        utterance.pitchMultiplier = 1.1f
        synthesizer.speakUtterance(utterance)
    }

    override fun setSpeechRate(rate: Float) {
        this.rate = rate
    }

    override fun playFile(path: String) {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        audioPlayer?.stop()
        audioPlayer = AVAudioPlayer(contentsOfURL = NSURL.fileURLWithPath(path), error = null).also {
            it.prepareToPlay()
            it.play()
        }
    }

    override fun playBytes(bytes: ByteArray) {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        audioPlayer?.stop()
        audioPlayer = AVAudioPlayer(data = bytes.toNSData(), error = null).also {
            it.prepareToPlay()
            it.play()
        }
    }

    override fun isSpeaking(): Boolean = synthesizer.speaking || (audioPlayer?.playing == true)

    override fun stop() {
        synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
        audioPlayer?.stop()
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
private fun ByteArray.toNSData(): NSData = usePinned { pinned ->
    NSData.create(bytes = pinned.addressOf(0), length = size.toULong())
}
