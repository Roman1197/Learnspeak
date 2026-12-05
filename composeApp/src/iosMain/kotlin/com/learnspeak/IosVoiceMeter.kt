package com.learnspeak

import com.learnspeak.audio.VoiceMeter
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.get
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionDefaultToSpeaker
import platform.AVFAudio.AVAudioSessionCategoryPlayAndRecord
import platform.AVFAudio.setActive
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine
import kotlin.math.sqrt

/** Reads the microphone level with AVAudioEngine. Needs NSMicrophoneUsageDescription in Info.plist. */
@OptIn(ExperimentalForeignApi::class)
class IosVoiceMeter : VoiceMeter {
    private val _level = MutableStateFlow(0f)
    override val level: StateFlow<Float> = _level.asStateFlow()
    private var engine: AVAudioEngine? = null

    override suspend fun requestPermission(): Boolean = suspendCoroutine { cont ->
        AVAudioSession.sharedInstance().requestRecordPermission { granted -> cont.resume(granted) }
    }

    override fun start() {
        if (engine != null) return
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayAndRecord, AVAudioSessionCategoryOptionDefaultToSpeaker, null)
        session.setActive(true, null)
        val newEngine = AVAudioEngine()
        val input = newEngine.inputNode
        val format = input.outputFormatForBus(0u)
        input.installTapOnBus(0u, 1024u, format) { buffer, _ ->
            val channel = buffer?.floatChannelData?.get(0) ?: return@installTapOnBus
            val frames = buffer.frameLength.toInt()
            if (frames <= 0) return@installTapOnBus
            var sum = 0.0
            for (i in 0 until frames) {
                val v = channel[i].toDouble()
                sum += v * v
            }
            _level.value = (sqrt(sum / frames) * 12.0).coerceIn(0.0, 1.0).toFloat()
        }
        newEngine.prepare()
        if (newEngine.startAndReturnError(null)) engine = newEngine else input.removeTapOnBus(0u)
    }

    override fun stop() {
        engine?.let {
            it.inputNode.removeTapOnBus(0u)
            it.stop()
        }
        engine = null
        _level.value = 0f
    }
}
