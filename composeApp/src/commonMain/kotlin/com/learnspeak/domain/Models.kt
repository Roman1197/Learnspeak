package com.learnspeak.domain

/** Unicode range of Hebrew cantillation and vowel points (nikud). */
private val NIKUD_RANGE = '֑'..'ׇ'

/** Removes nikud so a word can be shown without vowel marks or split into plain letters. */
fun String.withoutNikud(): String = filterNot { it in NIKUD_RANGE }

/**
 * One letter of the Aleph-Bet. Final (sofit) forms are separate entries with [isFinal] = true
 * and [baseLetterId] pointing at the regular form.
 */
data class HebrewLetter(
    val id: String,
    val char: String,
    val nameHe: String,
    val nameEn: String,
    val transliteration: String,
    /** Text the TTS engine reads to demonstrate the letter's sound (e.g. "בַּ"). */
    val soundText: String,
    val exampleWordId: String,
    val isFinal: Boolean = false,
    val baseLetterId: String? = null,
    /** Optional bundled recordings (paths under composeResources/files). */
    val nameAudio: String? = null,
    val soundAudio: String? = null,
)

/** A vowel mark (nikud) used by the Nikud Sound Lab. */
data class NikudMark(
    val id: String,
    val mark: String,
    val nameHe: String,
    val nameEn: String,
    val sound: String,
)

enum class WordCategory(val nameHe: String, val nameEn: String, val emoji: String) {
    ANIMALS("חַיּוֹת", "Animals", "🐾"),
    COLORS("צְבָעִים", "Colors", "🎨"),
    FOOD("אֹכֶל", "Food", "🍎"),
    NUMBERS("מִסְפָּרִים", "Numbers", "🔢"),
    FAMILY("מִשְׁפָּחָה", "Family", "👨‍👩‍👧"),
    AROUND_US("מִסָּבִיב", "Around us", "🌍"),
}

/**
 * A vocabulary word. [nikud] is the fully pointed spelling (written in "ktiv male" so that
 * removing the points gives the everyday spelling). [emoji] is the picture shown to the child.
 */
data class VocabularyWord(
    val id: String,
    val nikud: String,
    val english: String,
    val emoji: String,
    val category: WordCategory,
    /** Optional bundled recording (path under composeResources/files), e.g. "files/audio/lion.mp3". */
    val audioFile: String? = null,
) {
    val plain: String get() = nikud.withoutNikud()

    /** Plain letters of the word, in reading order (first letter = rightmost). */
    val letters: List<String> get() = plain.filter { !it.isWhitespace() }.map { it.toString() }
}

/** Everything the child has achieved so far. Saved on the device. */
data class GameProgress(
    val stars: Int = 0,
    val practicedLetters: Set<String> = emptySet(),
    val practicedWords: Set<String> = emptySet(),
    val unlockedStickers: List<String> = emptyList(),
) {
    val nextStickerAt: Int get() = (unlockedStickers.size + 1) * STARS_PER_STICKER

    companion object {
        const val STARS_PER_STICKER = 5
    }
}

enum class UiLanguage { HEBREW, ENGLISH }

data class ParentSettings(
    val showNikud: Boolean = true,
    val language: UiLanguage = UiLanguage.HEBREW,
    /** 0 = no limit. */
    val sessionMinutes: Int = 0,
)
