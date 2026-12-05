package com.learnspeak.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspeak.audio.HebrewAudioPlayer
import com.learnspeak.audio.VoiceMeter
import com.learnspeak.data.ProgressRepository
import com.learnspeak.data.SpeechData
import com.learnspeak.data.SpeechItem
import com.learnspeak.data.SpeechPack
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

private val PRAISE = listOf("יוֹפִי!", "כָּל הַכָּבוֹד!", "מְצֻיָּן!", "וָאוּ!", "אַלּוּף!")

/** Waits until the app has finished talking, so its own voice isn't mistaken for the child's. */
private suspend fun HebrewAudioPlayer.awaitQuiet(maxMillis: Long = 8000) {
    delay(350) // give the speech engine a moment to start
    var waited = 0L
    while (isSpeaking() && waited < maxMillis) {
        delay(100)
        waited += 100
    }
}

// ---------------------------------------------------------------- Sound Garage

data class SoundGarageUiState(
    val pack: SpeechPack = SpeechPack.VEHICLES,
    val activeId: String? = null,
    val tapCount: Int = 0,
)

/** Tap a vehicle or animal to hear its name and sound. */
class SoundGarageViewModel(private val audio: HebrewAudioPlayer) : ViewModel() {
    private val _state = MutableStateFlow(SoundGarageUiState())
    val state: StateFlow<SoundGarageUiState> = _state.asStateFlow()

    val items: List<SpeechItem> get() = SpeechData.inPack(_state.value.pack)

    fun selectPack(pack: SpeechPack) = _state.update { it.copy(pack = pack, activeId = null) }

    fun onTap(item: SpeechItem) {
        _state.update { it.copy(activeId = item.id, tapCount = it.tapCount + 1) }
        audio.play(item.prompt, item.audioFile)
    }

    override fun onCleared() = audio.stop()
}

// ---------------------------------------------------------------- Say & Drive

enum class DrivePhase { CHOOSE_PACK, PROMPTING, LISTENING, DRIVING, DONE }

data class SayAndDriveUiState(
    val phase: DrivePhase = DrivePhase.CHOOSE_PACK,
    val pack: SpeechPack = SpeechPack.VEHICLES,
    val items: List<SpeechItem> = emptyList(),
    /** How many stops the vehicle has passed (the vehicle's position along the road). */
    val position: Int = 0,
    val voiceLevel: Float = 0f,
    /** 0..1 — how close the current attempt is to counting. */
    val voiceProgress: Float = 0f,
    val micAvailable: Boolean = false,
    val celebrate: Int = 0,
    val starsEarned: Int = 0,
    val newSticker: String? = null,
) {
    val current: SpeechItem? get() = items.getOrNull(position)
}

/**
 * The child hears a sound or word and makes any sound back: their voice drives the vehicle to the
 * next stop. Any attempt counts. A grown-up can also tap 👍 (or the mic may be unavailable).
 */
class SayAndDriveViewModel(
    private val audio: HebrewAudioPlayer,
    private val voice: VoiceMeter,
    private val progress: ProgressRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(SayAndDriveUiState())
    val state: StateFlow<SayAndDriveUiState> = _state.asStateFlow()
    private var flowJob: Job? = null
    private var voicedMillis = 0L

    init {
        viewModelScope.launch {
            val granted = runCatching { voice.requestPermission() }.getOrDefault(false)
            _state.update { it.copy(micAvailable = granted) }
            if (granted) voice.start()
        }
        viewModelScope.launch {
            var last = TimeSource.Monotonic.markNow()
            voice.level.collect { level ->
                val dt = last.elapsedNow().inWholeMilliseconds.coerceAtMost(100)
                last = TimeSource.Monotonic.markNow()
                onLevel(level, dt)
            }
        }
    }

    private fun onLevel(level: Float, dt: Long) {
        val s = _state.value
        if (s.phase != DrivePhase.LISTENING || audio.isSpeaking()) {
            _state.update { it.copy(voiceLevel = if (s.phase == DrivePhase.LISTENING) level else 0f) }
            return
        }
        if (level > VOICE_THRESHOLD) voicedMillis += dt
        _state.update {
            it.copy(voiceLevel = level, voiceProgress = (voicedMillis / NEEDED_MILLIS.toFloat()).coerceAtMost(1f))
        }
        if (voicedMillis >= NEEDED_MILLIS) onSaid()
    }

    fun choosePack(pack: SpeechPack) {
        val items = SpeechData.inPack(pack).shuffled().take(STOPS)
        _state.update {
            it.copy(pack = pack, items = items, position = 0, starsEarned = 0, newSticker = null, phase = DrivePhase.PROMPTING)
        }
        prompt()
    }

    /** Plays the current sound/word, then waits for the child's turn. */
    fun prompt() {
        val item = _state.value.current ?: return
        flowJob?.cancel()
        flowJob = viewModelScope.launch {
            _state.update { it.copy(phase = DrivePhase.PROMPTING, voiceProgress = 0f) }
            audio.play(item.prompt, item.audioFile)
            audio.awaitQuiet()
            delay(300)
            voicedMillis = 0
            _state.update { it.copy(phase = DrivePhase.LISTENING, voiceProgress = 0f) }
        }
    }

    /** The child said it (detected by the mic, or a grown-up tapped 👍). */
    fun onSaid() {
        val s = _state.value
        if (s.phase != DrivePhase.LISTENING && s.phase != DrivePhase.PROMPTING) return
        flowJob?.cancel()
        voicedMillis = 0
        val next = s.position + 1
        _state.update { it.copy(phase = DrivePhase.DRIVING, position = next, celebrate = it.celebrate + 1, voiceProgress = 0f) }
        audio.speak(PRAISE.random())
        flowJob = viewModelScope.launch {
            delay(1900)
            if (next >= s.items.size) {
                val sticker = progress.addStars(3)
                _state.update { it.copy(phase = DrivePhase.DONE, starsEarned = 3, newSticker = sticker) }
            } else {
                prompt()
            }
        }
    }

    fun backToPacks() {
        flowJob?.cancel()
        audio.stop()
        _state.update { it.copy(phase = DrivePhase.CHOOSE_PACK, items = emptyList(), position = 0) }
    }

    fun playAgain() = choosePack(_state.value.pack)

    override fun onCleared() {
        voice.stop()
        audio.stop()
    }

    private companion object {
        const val STOPS = 5
        const val VOICE_THRESHOLD = 0.12f
        const val NEEDED_MILLIS = 300L
    }
}

// ---------------------------------------------------------------- Where is it?

data class WhereIsItUiState(
    val target: SpeechItem,
    val options: List<SpeechItem>,
    val questionIndex: Int = 0,
    val roundSize: Int = 6,
    val solved: Boolean = false,
    val wobble: Map<String, Int> = emptyMap(),
    val celebrate: Int = 0,
    val roundComplete: Boolean = false,
    val starsEarned: Int = 0,
    val newSticker: String? = null,
)

/** Listening game: "Where is the tractor?" — tap the right picture. Starts with 2 choices, then 3. */
class WhereIsItViewModel(
    private val audio: HebrewAudioPlayer,
    private val progress: ProgressRepository,
) : ViewModel() {
    private var questions: List<SpeechItem> = emptyList()
    private val _state = MutableStateFlow(newRound())
    val state: StateFlow<WhereIsItUiState> = _state.asStateFlow()
    private var advanceJob: Job? = null

    init {
        ask()
    }

    private fun newRound(): WhereIsItUiState {
        questions = SpeechData.listenable.shuffled().take(6)
        return question(0, WhereIsItUiState(questions[0], emptyList(), roundSize = questions.size))
    }

    private fun question(index: Int, base: WhereIsItUiState): WhereIsItUiState {
        val target = questions[index]
        val count = if (index < 3) 2 else 3
        val others = SpeechData.listenable.filter { it.id != target.id }.shuffled().take(count - 1)
        return base.copy(target = target, options = (others + target).shuffled(), questionIndex = index, solved = false, wobble = emptyMap())
    }

    fun ask() {
        val word = _state.value.target.word
        val article = if (word.first() in "אער") "הָ" else "הַ"
        audio.speak("אֵיפֹה $article$word?")
    }

    fun onOption(item: SpeechItem) {
        val s = _state.value
        if (s.solved || s.roundComplete) return
        if (item.id == s.target.id) {
            val sticker = progress.addStars(1)
            _state.value = s.copy(solved = true, celebrate = s.celebrate + 1, starsEarned = s.starsEarned + 1, newSticker = sticker ?: s.newSticker)
            audio.play(item.prompt, item.audioFile)
            advanceJob = viewModelScope.launch {
                audio.awaitQuiet()
                delay(500)
                val cur = _state.value
                if (cur.questionIndex + 1 >= questions.size) {
                    _state.value = cur.copy(roundComplete = true)
                } else {
                    _state.value = question(cur.questionIndex + 1, cur)
                    ask()
                }
            }
        } else {
            _state.value = s.copy(wobble = s.wobble + (item.id to ((s.wobble[item.id] ?: 0) + 1)))
            ask()
        }
    }

    fun playAgain() {
        advanceJob?.cancel()
        _state.value = newRound().copy(celebrate = _state.value.celebrate)
        ask()
    }

    override fun onCleared() = audio.stop()
}
