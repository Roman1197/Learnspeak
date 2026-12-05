package com.learnspeak

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.util.Log
import com.learnspeak.audio.BaseHebrewAudioPlayer
import java.io.File
import java.util.Locale

/** Android player: MediaPlayer for bundled clips, TextToSpeech (he-IL) as the fallback. */
class AndroidHebrewAudioPlayer(private val context: Context) : BaseHebrewAudioPlayer() {

    private var ready = false
    private var pending: String? = null
    private var mediaPlayer: MediaPlayer? = null
    private var rate = 0.85f

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
            ready = selectHebrewVoice()
            if (ready) pending?.let { speak(it) }
            pending = null
        } else {
            Log.w(TAG, "TextToSpeech init failed: $status")
        }
    }

    private fun selectHebrewVoice(): Boolean {
        // Android historically uses the old "iw" code for Hebrew; try both.
        val candidates = listOf(Locale("he", "IL"), Locale("iw", "IL"), Locale("he"), Locale("iw"))
        for (locale in candidates) {
            val result = tts.setLanguage(locale)
            if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setSpeechRate(rate) // a little slower for young listeners
                tts.setPitch(1.1f)
                return true
            }
        }
        Log.w(TAG, "No Hebrew TTS voice installed on this device")
        return false
    }

    override fun speak(text: String) {
        if (!ready) {
            pending = text
            return
        }
        releaseMediaPlayer()
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "learnspeak-${text.hashCode()}")
    }

    override fun setSpeechRate(rate: Float) {
        this.rate = rate
        if (ready) tts.setSpeechRate(rate)
    }

    override fun playBytes(bytes: ByteArray) {
        val file = File(context.cacheDir, "clip-${bytes.contentHashCode()}.audio")
        if (!file.exists()) file.writeBytes(bytes)
        playFile(file.absolutePath)
    }

    override fun playFile(path: String) {
        tts.stop()
        releaseMediaPlayer()
        mediaPlayer = MediaPlayer().apply {
            setDataSource(path)
            setOnCompletionListener { it.release(); if (mediaPlayer === it) mediaPlayer = null }
            prepare()
            start()
        }
    }

    override fun isSpeaking(): Boolean =
        (ready && tts.isSpeaking) || pending != null || runCatching { mediaPlayer?.isPlaying == true }.getOrDefault(false)

    override fun stop() {
        tts.stop()
        releaseMediaPlayer()
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.let { runCatching { it.stop() }; it.release() }
        mediaPlayer = null
    }

    private companion object {
        const val TAG = "HebrewAudio"
    }
}
