package com.learnspeak

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import com.learnspeak.audio.VoiceMeter
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.concurrent.thread
import kotlin.math.sqrt

/** Connects the permission dialog (owned by the Activity) to code that needs it. */
object MicPermissionBridge {
    var launcher: ActivityResultLauncher<String>? = null
    private var pending: CompletableDeferred<Boolean>? = null

    suspend fun request(): Boolean {
        val l = launcher ?: return false
        val deferred = CompletableDeferred<Boolean>()
        pending = deferred
        l.launch(Manifest.permission.RECORD_AUDIO)
        return deferred.await()
    }

    fun onResult(granted: Boolean) {
        pending?.complete(granted)
        pending = null
    }
}

/** Reads the microphone level with AudioRecord. Audio is analysed in memory and discarded. */
class AndroidVoiceMeter(private val context: Context) : VoiceMeter {
    private val _level = MutableStateFlow(0f)
    override val level: StateFlow<Float> = _level.asStateFlow()

    @Volatile private var running = false
    private var worker: Thread? = null

    private fun hasPermission() =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

    override suspend fun requestPermission(): Boolean =
        if (hasPermission()) true else MicPermissionBridge.request()

    @SuppressLint("MissingPermission")
    override fun start() {
        if (running || !hasPermission()) return
        val sampleRate = 16_000
        val minBuffer = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        if (minBuffer <= 0) return
        val recorder = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuffer * 2,
            )
        }.getOrNull() ?: return
        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return
        }
        running = true
        worker = thread(name = "voice-meter", isDaemon = true) {
            val buffer = ShortArray(sampleRate / 20) // 50 ms
            try {
                recorder.startRecording()
                while (running) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read <= 0) continue
                    var sum = 0.0
                    for (i in 0 until read) sum += buffer[i] * buffer[i].toDouble()
                    val rms = sqrt(sum / read)
                    _level.value = (rms / 2500.0).coerceIn(0.0, 1.0).toFloat()
                }
            } catch (_: Exception) {
            } finally {
                runCatching { recorder.stop() }
                recorder.release()
                _level.value = 0f
            }
        }
    }

    override fun stop() {
        running = false
        worker = null
    }
}
