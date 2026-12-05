package com.learnspeak.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Cheerful sound effects generated in code (no asset files, works offline).
 * Each function returns a complete mono 16-bit WAV file.
 */
object SoundFx {
    private const val RATE = 22_050

    /** Happy two-note truck horn: "beep-beep". */
    val honk: ByteArray by lazy {
        wav(tone(440.0, 0.16, square = true) + silence(0.07) + tone(554.0, 0.22, square = true))
    }

    /** Rising "boop" for a block clicking into place. */
    val pop: ByteArray by lazy { wav(sweep(300.0, 900.0, 0.14)) }

    /** Bright chime for a finished word. */
    val chime: ByteArray by lazy {
        wav(mix(bell(784.0, 0.6), bell(988.0, 0.6), bell(1175.0, 0.6)))
    }

    /** Sand pouring / engine rumble. */
    val rumble: ByteArray by lazy { wav(noise(0.55, lowPass = 0.08)) }

    /** A little fanfare for the end of a round. */
    val fanfare: ByteArray by lazy {
        wav(bell(523.0, 0.15) + bell(659.0, 0.15) + bell(784.0, 0.15) + bell(1047.0, 0.5))
    }

    // ---- synthesis helpers (samples are Doubles in -1..1)

    private fun samples(seconds: Double) = (RATE * seconds).toInt()

    private fun envelope(i: Int, n: Int): Double {
        val attack = (n * 0.05).coerceAtLeast(1.0)
        val release = (n * 0.2).coerceAtLeast(1.0)
        return when {
            i < attack -> i / attack
            i > n - release -> (n - i) / release
            else -> 1.0
        }
    }

    private fun tone(freq: Double, seconds: Double, square: Boolean = false): DoubleArray {
        val n = samples(seconds)
        return DoubleArray(n) { i ->
            val s = sin(2 * PI * freq * i / RATE)
            val v = if (square) (if (s >= 0) 0.6 else -0.6) * 0.5 + s * 0.5 else s
            v * envelope(i, n) * 0.5
        }
    }

    private fun bell(freq: Double, seconds: Double): DoubleArray {
        val n = samples(seconds)
        return DoubleArray(n) { i ->
            val t = i.toDouble() / RATE
            (sin(2 * PI * freq * t) + 0.3 * sin(4 * PI * freq * t)) * exp(-5 * t) * 0.35
        }
    }

    private fun sweep(from: Double, to: Double, seconds: Double): DoubleArray {
        val n = samples(seconds)
        var phase = 0.0
        return DoubleArray(n) { i ->
            val f = from + (to - from) * i / n
            phase += 2 * PI * f / RATE
            sin(phase) * envelope(i, n) * 0.5
        }
    }

    private fun noise(seconds: Double, lowPass: Double): DoubleArray {
        val n = samples(seconds)
        val rnd = Random(7)
        var y = 0.0
        return DoubleArray(n) { i ->
            y += lowPass * ((rnd.nextDouble() * 2 - 1) - y)
            y * 3.0 * envelope(i, n)
        }
    }

    private fun silence(seconds: Double) = DoubleArray(samples(seconds))

    private fun mix(vararg parts: DoubleArray): DoubleArray {
        val n = parts.maxOf { it.size }
        return DoubleArray(n) { i -> parts.sumOf { if (i < it.size) it[i] else 0.0 } / parts.size * 1.5 }
    }

    private fun wav(data: DoubleArray): ByteArray {
        val pcm = ByteArray(data.size * 2)
        data.forEachIndexed { i, v ->
            val s = (v.coerceIn(-1.0, 1.0) * 32767).toInt()
            pcm[2 * i] = (s and 0xFF).toByte()
            pcm[2 * i + 1] = ((s shr 8) and 0xFF).toByte()
        }
        return wavHeader(pcm.size, RATE) + pcm
    }
}

/** Standard 44-byte RIFF/WAVE header for mono 16-bit PCM. Shared with the Android recorder. */
fun wavHeader(dataSize: Int, sampleRate: Int): ByteArray {
    val h = ByteArray(44)
    fun str(at: Int, s: String) = s.forEachIndexed { i, c -> h[at + i] = c.code.toByte() }
    fun int(at: Int, v: Int) { for (b in 0..3) h[at + b] = ((v shr (8 * b)) and 0xFF).toByte() }
    fun short(at: Int, v: Int) { h[at] = (v and 0xFF).toByte(); h[at + 1] = ((v shr 8) and 0xFF).toByte() }
    str(0, "RIFF"); int(4, 36 + dataSize); str(8, "WAVE")
    str(12, "fmt "); int(16, 16); short(20, 1); short(22, 1)
    int(24, sampleRate); int(28, sampleRate * 2); short(32, 2); short(34, 16)
    str(36, "data"); int(40, dataSize)
    return h
}
