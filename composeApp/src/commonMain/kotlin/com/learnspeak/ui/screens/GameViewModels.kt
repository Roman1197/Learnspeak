package com.learnspeak.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspeak.audio.HebrewAudioPlayer
import com.learnspeak.data.ProgressRepository
import com.learnspeak.data.SampleData
import com.learnspeak.data.SettingsRepository
import com.learnspeak.domain.GameProgress
import com.learnspeak.domain.NikudMark
import com.learnspeak.domain.ParentSettings
import com.learnspeak.domain.UiLanguage
import com.learnspeak.domain.VocabularyWord
import com.learnspeak.domain.WordCategory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ---------------------------------------------------------------- Word Builder

data class LetterTile(val id: Int, val char: String, val used: Boolean = false, val wobble: Int = 0)

data class WordBuilderUiState(
    val word: VocabularyWord,
    val wordIndex: Int,
    val roundSize: Int,
    val slots: List<String?>,
    val tiles: List<LetterTile>,
    val wordSolved: Boolean = false,
    val celebrate: Int = 0,
    val roundComplete: Boolean = false,
    val starsEarned: Int = 0,
    val newSticker: String? = null,
)

/** Build a 2–4 letter word right-to-left from shuffled letter tiles. */
class WordBuilderViewModel(
    private val audio: HebrewAudioPlayer,
    private val progress: ProgressRepository,
) : ViewModel() {

    private var roundWords: List<VocabularyWord> = emptyList()
    private val _state = MutableStateFlow(stateFor(pickRound().first(), 0))
    val state: StateFlow<WordBuilderUiState> = _state.asStateFlow()
    private var advanceJob: Job? = null

    init {
        sayWord()
    }

    private fun pickRound(): List<VocabularyWord> {
        roundWords = SampleData.builderWords.shuffled().take(ROUND_SIZE)
        return roundWords
    }

    private fun stateFor(word: VocabularyWord, index: Int, celebrate: Int = 0, stars: Int = 0): WordBuilderUiState {
        val letters = word.letters
        val distractors = SampleData.plainLetterChars.filter { it !in letters }.shuffled().take(2)
        val tiles = (letters + distractors).shuffled().mapIndexed { i, c -> LetterTile(i, c) }
        return WordBuilderUiState(
            word = word,
            wordIndex = index,
            roundSize = roundWords.size,
            slots = List(letters.size) { null },
            tiles = tiles,
            celebrate = celebrate,
            starsEarned = stars,
        )
    }

    fun sayWord() {
        val w = _state.value.word
        audio.play(w.nikud, w.audioFile)
    }

    /** Child tapped (or dropped) a tile: place it if it is the next letter, otherwise wobble. */
    fun onTile(tileId: Int) {
        val s = _state.value
        if (s.wordSolved || s.roundComplete) return
        val tile = s.tiles.firstOrNull { it.id == tileId && !it.used } ?: return
        val nextIndex = s.slots.indexOfFirst { it == null }
        if (nextIndex < 0) return
        if (s.word.letters[nextIndex] == tile.char) {
            val slots = s.slots.toMutableList().also { it[nextIndex] = tile.char }
            val tiles = s.tiles.map { if (it.id == tileId) it.copy(used = true) else it }
            val solved = slots.none { it == null }
            _state.value = s.copy(slots = slots, tiles = tiles, wordSolved = solved)
            if (solved) onSolved() else audio.speak(tile.char)
        } else {
            _state.value = s.copy(tiles = s.tiles.map { if (it.id == tileId) it.copy(wobble = it.wobble + 1) else it })
            sayWord()
        }
    }

    private fun onSolved() {
        val s = _state.value
        progress.markWordPracticed(s.word.id)
        val sticker = progress.addStars(1)
        _state.update { it.copy(celebrate = it.celebrate + 1, starsEarned = it.starsEarned + 1, newSticker = sticker ?: it.newSticker) }
        sayWord()
        advanceJob?.cancel()
        advanceJob = viewModelScope.launch {
            delay(1800)
            val cur = _state.value
            val next = cur.wordIndex + 1
            if (next >= roundWords.size) {
                _state.value = cur.copy(roundComplete = true)
            } else {
                _state.value = stateFor(roundWords[next], next, cur.celebrate, cur.starsEarned)
                    .copy(newSticker = cur.newSticker)
                sayWord()
            }
        }
    }

    fun playAgain() {
        advanceJob?.cancel()
        _state.value = stateFor(pickRound().first(), 0)
        sayWord()
    }

    private companion object {
        const val ROUND_SIZE = 5
    }
}

// ---------------------------------------------------------------- Picture Match

data class PictureMatchUiState(
    val category: WordCategory?,
    val target: VocabularyWord,
    val options: List<VocabularyWord>,
    val questionIndex: Int,
    val roundSize: Int,
    val wobble: Map<String, Int> = emptyMap(),
    val solved: Boolean = false,
    val celebrate: Int = 0,
    val roundComplete: Boolean = false,
    val starsEarned: Int = 0,
    val newSticker: String? = null,
)

/** Hear and read a word, then tap the matching picture. */
class PictureMatchViewModel(
    private val audio: HebrewAudioPlayer,
    private val progress: ProgressRepository,
) : ViewModel() {

    private var category: WordCategory? = null
    private var questions: List<VocabularyWord> = emptyList()
    private val _state = MutableStateFlow(newRoundState())
    val state: StateFlow<PictureMatchUiState> = _state.asStateFlow()
    private var advanceJob: Job? = null

    init {
        sayWord()
    }

    private fun newRoundState(): PictureMatchUiState {
        questions = SampleData.wordsIn(category).shuffled().take(ROUND_SIZE)
        return questionState(0, PictureMatchUiState(category, questions[0], emptyList(), 0, questions.size))
    }

    private fun questionState(index: Int, base: PictureMatchUiState): PictureMatchUiState {
        val target = questions[index]
        val pool = SampleData.wordsIn(category).filter { it.id != target.id }
            .ifEmpty { SampleData.words.filter { it.id != target.id } }
        val options = (pool.shuffled().take(2) + target).shuffled()
        return base.copy(target = target, options = options, questionIndex = index, wobble = emptyMap(), solved = false)
    }

    fun sayWord() {
        val t = _state.value.target
        audio.play(t.nikud, t.audioFile)
    }

    fun selectCategory(newCategory: WordCategory?) {
        advanceJob?.cancel()
        category = newCategory
        _state.value = newRoundState()
        sayWord()
    }

    fun onOption(wordId: String) {
        val s = _state.value
        if (s.solved || s.roundComplete) return
        if (wordId == s.target.id) {
            progress.markWordPracticed(wordId)
            val sticker = progress.addStars(1)
            _state.value = s.copy(
                solved = true,
                celebrate = s.celebrate + 1,
                starsEarned = s.starsEarned + 1,
                newSticker = sticker ?: s.newSticker,
            )
            sayWord()
            advanceJob = viewModelScope.launch {
                delay(1500)
                val cur = _state.value
                _state.value = if (cur.questionIndex + 1 >= questions.size) {
                    cur.copy(roundComplete = true)
                } else {
                    questionState(cur.questionIndex + 1, cur)
                }
                if (!_state.value.roundComplete) sayWord()
            }
        } else {
            _state.value = s.copy(wobble = s.wobble + (wordId to ((s.wobble[wordId] ?: 0) + 1)))
            sayWord()
        }
    }

    fun playAgain() = selectCategory(category)

    private companion object {
        const val ROUND_SIZE = 6
    }
}

// ---------------------------------------------------------------- Nikud Sound Lab

data class NikudLabUiState(
    val consonant: String = NikudLabViewModel.CONSONANTS.first(),
    val mark: NikudMark = SampleData.nikud.first(),
) {
    /** The consonant combined with the vowel mark, e.g. "בָּ". */
    val syllable: String get() = consonant + mark.mark
}

class NikudLabViewModel(private val audio: HebrewAudioPlayer) : ViewModel() {
    private val _state = MutableStateFlow(NikudLabUiState())
    val state: StateFlow<NikudLabUiState> = _state.asStateFlow()

    fun selectConsonant(c: String) {
        _state.update { it.copy(consonant = c) }
        say()
    }

    fun selectMark(mark: NikudMark) {
        _state.update { it.copy(mark = mark) }
        say()
    }

    fun say() = audio.speak(_state.value.syllable)

    companion object {
        /** Consonants with the dagesh where it changes the sound (בּ כּ פּ) and the shin dot. */
        val CONSONANTS = listOf("בּ", "גּ", "דּ", "ל", "מ", "נ", "ס", "פּ", "ק", "ר", "שׁ", "תּ", "כּ", "ז", "ט", "י")
    }
}

// ---------------------------------------------------------------- Parent Zone

class ParentViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository,
) : ViewModel() {
    val settings: StateFlow<ParentSettings> = settingsRepository.parentSettings
    val progress: StateFlow<GameProgress> = progressRepository.progress

    fun setShowNikud(show: Boolean) = settingsRepository.setShowNikud(show)
    fun setLanguage(language: UiLanguage) = settingsRepository.setLanguage(language)
    fun setSessionMinutes(minutes: Int) = settingsRepository.setSessionMinutes(minutes)
    fun resetProgress() = progressRepository.reset()
}
