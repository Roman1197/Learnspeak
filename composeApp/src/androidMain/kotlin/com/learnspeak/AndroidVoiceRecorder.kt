package com.learnspeak

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import com.learnspeak.audio.RecordingKeys
import com.learnspeak.audio.VoiceRecorder
import com.learnspeak.audio.wavHeader
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.concurrent.thread

/** Records 16 kHz mono WAV files into the app's private files directory. */
class AndroidVoiceRecorder(private val context: Context) : VoiceRecorder {
    private val dir = File(context.filesDir, "recordings").apply { mkdirs() }
    @Volatile private var recording = false
    private var worker: Thread? = null
    private var buffer = ByteArrayOutputStream()
    private var currentText: String? = null

    private fun fileFor(text: String) = File(dir, RecordingKeys.keyFor(text) + ".wav")

    override suspend fun requestPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED ||
            MicPermissionBridge.request()

    @SuppressLint("MissingPermission")
    override fun start(text: String): Boolean {
        if (recording) return false
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) return false
        val minBuffer = AudioRecord.getMinBufferSize(RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (minBuffer <= 0) return false
        val recorder = runCatching {
            AudioRecord(MediaRecorder.AudioSource.MIC, RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, minBuffer * 2)
        }.getOrNull() ?: return false
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return false
        }
        buffer = ByteArrayOutputStream()
        currentText = text
        recording = true
        worker = thread(name = "voice-recorder", isDaemon = true) {
            val chunk = ByteArray(minBuffer)
            try {
                recorder.startRecording()
                while (recording) {
                    val n = recorder.read(chunk, 0, chunk.size)
                    if (n > 0) buffer.write(chunk, 0, n)
                }
            } catch (_: Exception) {
            } finally {
                runCatching { recorder.stop() }
                recorder.release()
            }
        }
        return true
    }

    override fun stop(): String? {
        if (!recording) return null
        recording = false
        worker?.join(1000)
        worker = null
        val text = currentText ?: return null
        val pcm = buffer.toByteArray()
        if (pcm.size < RATE / 5) return null // shorter than ~0.1 s: ignore
        val file = fileFor(text)
        file.writeBytes(wavHeader(pcm.size, RATE) + pcm)
        return file.absolutePath
    }

    override fun isRecording(): Boolean = recording

    override fun recordingFor(text: String): String? = fileFor(text).takeIf { it.exists() }?.absolutePath

    override fun delete(text: String) {
        fileFor(text).delete()
    }

    private companion object {
        const val RATE = 16_000
    }
}
