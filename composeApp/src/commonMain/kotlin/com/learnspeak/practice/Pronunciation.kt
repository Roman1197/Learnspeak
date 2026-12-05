package com.learnspeak.practice

import com.learnspeak.domain.withoutNikud

/**
 * Scores how close what the recogniser heard is to the target (0..1).
 *
 * Speech-therapy notes behind the scoring:
 *  - Young children (and recognisers) blur vowels and silent letters, so the main comparison is on a
 *    consonant "skeleton": א ה ו י are dropped and letters that sound alike are merged
 *    (ק=כ, ת=ט, ש=ס, ע=א, ח=כ, final forms = regular forms).
 *  - Repetitions ("בּוּם בּוּם") and extra words are fine: the best-matching part of what was heard counts.
 *  - The comparison still notices real sound changes (מָה vs בָּה), which is what "closest to true" means.
 */
object Pronunciation {
    private val finals = mapOf('ך' to 'כ', 'ם' to 'מ', 'ן' to 'נ', 'ף' to 'פ', 'ץ' to 'צ')
    private val alike = mapOf('ק' to 'כ', 'ת' to 'ט', 'ש' to 'ס', 'ע' to 'א', 'ח' to 'כ')
    private val vowelLetters = setOf('א', 'ה', 'ו', 'י')

    /** Hebrew letters only, final forms normalised. */
    fun normalize(text: String): String = text.withoutNikud()
        .map { finals[it] ?: it }
        .filter { it in 'א'..'ת' || it == ' ' }
        .joinToString("")
        .trim()

    fun skeleton(text: String): String = normalize(text)
        .map { alike[it] ?: it }
        .filter { it != ' ' && it !in vowelLetters }
        .joinToString("")

    fun similarity(a: String, b: String): Float {
        if (a.isEmpty() && b.isEmpty()) return 1f
        if (a.isEmpty() || b.isEmpty()) return 0f
        val d = levenshtein(a, b)
        return 1f - d.toFloat() / maxOf(a.length, b.length)
    }

    /** Best score over all guesses and over every run of 1–3 consecutive heard words. */
    fun score(target: String, heard: List<String>): Float {
        val t = normalize(target).replace(" ", "")
        val tSkeleton = skeleton(target)
        var best = 0f
        for (guess in heard) {
            val words = normalize(guess).split(' ').filter { it.isNotEmpty() }
            val segments = buildList {
                add(words.joinToString(""))
                for (i in words.indices) for (len in 1..3) {
                    if (i + len <= words.size) add(words.subList(i, i + len).joinToString(""))
                }
            }
            for (seg in segments) {
                val s = 0.65f * similarity(tSkeleton, skeleton(seg)) + 0.35f * similarity(t, seg)
                if (s > best) best = s
            }
        }
        return best
    }

    private fun levenshtein(a: String, b: String): Int {
        var prev = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val cur = IntArray(b.length + 1)
            cur[0] = i
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                cur[j] = minOf(prev[j] + 1, cur[j - 1] + 1, prev[j - 1] + cost)
            }
            prev = cur
        }
        return prev[b.length]
    }
}
