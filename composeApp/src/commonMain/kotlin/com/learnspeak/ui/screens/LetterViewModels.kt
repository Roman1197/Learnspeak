package com.learnspeak.ui.screens

import androidx.lifecycle.ViewModel
import com.learnspeak.audio.HebrewAudioPlayer
import com.learnspeak.data.ProgressRepository
import com.learnspeak.data.SampleData
import com.learnspeak.domain.HebrewLetter
import com.learnspeak.domain.VocabularyWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.random.Random

class LetterViewModel(
    letterId: String,
    private val audio: HebrewAudioPlayer,
    private val progress: ProgressRepository,
) : ViewModel() {
    val letter: HebrewLetter = SampleData.letter(letterId)
    val example: VocabularyWord = SampleData.word(letter.exampleWordId)

    init {
        progress.markLetterPracticed(letter.id)
        speakName()
    }

    fun speakName() = audio.play(letter.nameHe, letter.nameAudio)
    fun speakSound() = audio.play(letter.soundText, letter.soundAudio)
    fun speakWord() = audio.play(example.nikud, example.audioFile)
}

data class Bubble(
    val id: Int,
    val char: String,
    val colorIndex: Int,
    /** Position inside the play area, as fractions 0..1. */
    val x: Float,
    val y: Float,
    val popped: Boolean = false,
    val wobble: Int = 0,
)

data class BubbleUiState(
    val target: HebrewLetter,
    val bubbles: List<Bubble> = emptyList(),
    val mistakes: Int = 0,
    val complete: Boolean = false,
    val starsEarned: Int = 0,
    val newSticker: String? = null,
)

/** "Pop the letter" mini game: find every bubble that holds the target letter. */
class BubblePopViewModel(
    letterId: String,
    private val audio: HebrewAudioPlayer,
    private val progress: ProgressRepository,
) : ViewModel() {
    private val target = SampleData.letter(letterId)
    private val _state = MutableStateFlow(BubbleUiState(target))
    val state: StateFlow<BubbleUiState> = _state.asStateFlow()

    init {
        newRound()
    }

    fun newRound() {
        val others = SampleData.letters.filter { it.char != target.char }.shuffled().take(5).map { it.char }
        val chars = (List(TARGET_COUNT) { target.char } + others).shuffled()
        // Lay bubbles out on a loose 3x3 grid with a little random jitter.
        val cells = (0 until 9).shuffled().take(chars.size)
        val bubbles = chars.mapIndexed { i, c ->
            val cell = cells[i]
            Bubble(
                id = i,
                char = c,
                colorIndex = Random.nextInt(7),
                x = ((cell % 3) + 0.5f + Random.nextFloat() * 0.3f - 0.15f) / 3f,
                y = ((cell / 3) + 0.5f + Random.nextFloat() * 0.3f - 0.15f) / 3f,
            )
        }
        _state.value = BubbleUiState(target, bubbles)
        audio.play(target.nameHe, target.nameAudio)
    }

    fun onBubbleTapped(id: Int) {
        val current = _state.value
        val bubble = current.bubbles.firstOrNull { it.id == id } ?: return
        if (bubble.popped || current.complete) return
        if (bubble.char == target.char) {
            val bubbles = current.bubbles.map { if (it.id == id) it.copy(popped = true) else it }
            val done = bubbles.count { it.popped } == TARGET_COUNT
            audio.play(target.soundText, target.soundAudio)
            if (done) {
                val stars = if (current.mistakes <= 1) 3 else 2
                val sticker = progress.addStars(stars)
                progress.markLetterPracticed(target.id)
                _state.value = current.copy(bubbles = bubbles, complete = true, starsEarned = stars, newSticker = sticker)
            } else {
                _state.value = current.copy(bubbles = bubbles)
            }
        } else {
            // No penalty sound: wobble the bubble and say the target letter again.
            _state.update { s ->
                s.copy(
                    mistakes = s.mistakes + 1,
                    bubbles = s.bubbles.map { if (it.id == id) it.copy(wobble = it.wobble + 1) else it },
                )
            }
            audio.play(target.nameHe, target.nameAudio)
        }
    }

    fun repeatPrompt() = audio.play(target.nameHe, target.nameAudio)

    private companion object {
        const val TARGET_COUNT = 3
    }
}
