package com.learnspeak

import com.learnspeak.audio.RecordingKeys
import com.learnspeak.audio.VoiceRecorder
import kotlinx.cinterop.ExperimentalForeignApi
import platform.AVFAudio.AVAudioRecorder
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryOptionDefaultToSpeaker
import platform.AVFAudio.AVAudioSessionCategoryPlayAndRecord
import platform.AVFAudio.AVFormatIDKey
import platform.AVFAudio.AVLinearPCMBitDepthKey
import platform.AVFAudio.AVLinearPCMIsFloatKey
import platform.AVFAudio.AVNumberOfChannelsKey
import platform.AVFAudio.AVSampleRateKey
import platform.AVFAudio.setActive
import platform.CoreAudioTypes.kAudioFormatLinearPCM
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSUserDomainMask
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

/** Records WAV files into the app's private Documents/recordings folder with AVAudioRecorder. */
@OptIn(ExperimentalForeignApi::class)
class IosVoiceRecorder : VoiceRecorder {
    private var recorder: AVAudioRecorder? = null
    private var currentPath: String? = null

    private val dir: String by lazy {
        val docs = NSFileManager.defaultManager.URLsForDirectory(NSDocumentDirectory, NSUserDomainMask).first() as NSURL
        val path = docs.path + "/recordings"
        NSFileManager.defaultManager.createDirectoryAtPath(path, withIntermediateDirectories = true, attributes = null, error = null)
        path
    }

    private fun pathFor(text: String) = "$dir/${RecordingKeys.keyFor(text)}.wav"

    override suspend fun requestPermission(): Boolean = suspendCoroutine { cont ->
        AVAudioSession.sharedInstance().requestRecordPermission { granted -> cont.resume(granted) }
    }

    override fun start(text: String): Boolean {
        if (recorder != null) return false
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryPlayAndRecord, AVAudioSessionCategoryOptionDefaultToSpeaker, null)
        session.setActive(true, null)
        val path = pathFor(text)
        val settings = mapOf<Any?, Any?>(
            AVFormatIDKey to kAudioFormatLinearPCM.toInt(),
            AVSampleRateKey to 16_000.0,
            AVNumberOfChannelsKey to 1,
            AVLinearPCMBitDepthKey to 16,
            AVLinearPCMIsFloatKey to false,
        )
        val r = AVAudioRecorder(uRL = NSURL.fileURLWithPath(path), settings = settings, error = null)
        if (!r.record()) return false
        recorder = r
        currentPath = path
        return true
    }

    override fun stop(): String? {
        val r = recorder ?: return null
        r.stop()
        recorder = null
        return currentPath.also { currentPath = null }
    }

    override fun isRecording(): Boolean = recorder != null

    override fun recordingFor(text: String): String? =
        pathFor(text).takeIf { NSFileManager.defaultManager.fileExistsAtPath(it) }

    override fun delete(text: String) {
        NSFileManager.defaultManager.removeItemAtPath(pathFor(text), error = null)
    }
}
