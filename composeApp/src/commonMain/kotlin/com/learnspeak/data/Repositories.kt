package com.learnspeak.data

import com.learnspeak.domain.GameProgress
import com.learnspeak.domain.ParentSettings
import com.learnspeak.domain.UiLanguage
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val SEP = ","

/** Child progress (stars, practiced letters/words, stickers), stored offline on the device. */
class ProgressRepository(private val settings: Settings) {

    private val _progress = MutableStateFlow(load())
    val progress: StateFlow<GameProgress> = _progress.asStateFlow()

    /** Adds stars and unlocks stickers. Returns the sticker newly unlocked, if any. */
    fun addStars(count: Int): String? {
        var unlocked: String? = null
        _progress.update { current ->
            val stars = current.stars + count
            val stickers = current.unlockedStickers.toMutableList()
            while (stars >= (stickers.size + 1) * GameProgress.STARS_PER_STICKER &&
                stickers.size < SampleData.stickers.size
            ) {
                val next = SampleData.stickers[stickers.size]
                stickers += next
                unlocked = next
            }
            current.copy(stars = stars, unlockedStickers = stickers)
        }
        save()
        return unlocked
    }

    fun markLetterPracticed(letterId: String) {
        _progress.update { it.copy(practicedLetters = it.practicedLetters + letterId) }
        save()
    }

    fun markWordPracticed(wordId: String) {
        _progress.update { it.copy(practicedWords = it.practicedWords + wordId) }
        save()
    }

    fun reset() {
        _progress.value = GameProgress()
        save()
    }

    private fun load() = GameProgress(
        stars = settings.getInt(KEY_STARS, 0),
        practicedLetters = settings.getString(KEY_LETTERS, "").split(SEP).filter { it.isNotBlank() }.toSet(),
        practicedWords = settings.getString(KEY_WORDS, "").split(SEP).filter { it.isNotBlank() }.toSet(),
        unlockedStickers = settings.getString(KEY_STICKERS, "").split(SEP).filter { it.isNotBlank() },
    )

    private fun save() {
        val p = _progress.value
        settings.putInt(KEY_STARS, p.stars)
        settings.putString(KEY_LETTERS, p.practicedLetters.joinToString(SEP))
        settings.putString(KEY_WORDS, p.practicedWords.joinToString(SEP))
        settings.putString(KEY_STICKERS, p.unlockedStickers.joinToString(SEP))
    }

    private companion object {
        const val KEY_STARS = "progress.stars"
        const val KEY_LETTERS = "progress.letters"
        const val KEY_WORDS = "progress.words"
        const val KEY_STICKERS = "progress.stickers"
    }
}

/** Parent preferences (nikud, UI language, session timer), stored offline on the device. */
class SettingsRepository(private val settings: Settings) {

    private val _settings = MutableStateFlow(
        ParentSettings(
            showNikud = settings.getBoolean(KEY_NIKUD, true),
            language = runCatching { UiLanguage.valueOf(settings.getString(KEY_LANG, UiLanguage.HEBREW.name)) }
                .getOrDefault(UiLanguage.HEBREW),
            sessionMinutes = settings.getInt(KEY_SESSION, 0),
        )
    )
    val parentSettings: StateFlow<ParentSettings> = _settings.asStateFlow()

    fun setShowNikud(show: Boolean) = edit { it.copy(showNikud = show) }
    fun setLanguage(language: UiLanguage) = edit { it.copy(language = language) }
    fun setSessionMinutes(minutes: Int) = edit { it.copy(sessionMinutes = minutes) }

    private fun edit(block: (ParentSettings) -> ParentSettings) {
        _settings.update(block)
        val s = _settings.value
        settings.putBoolean(KEY_NIKUD, s.showNikud)
        settings.putString(KEY_LANG, s.language.name)
        settings.putInt(KEY_SESSION, s.sessionMinutes)
    }

    private companion object {
        const val KEY_NIKUD = "settings.nikud"
        const val KEY_LANG = "settings.lang"
        const val KEY_SESSION = "settings.session"
    }
}
