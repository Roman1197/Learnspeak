package com.learnspeak.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.learnspeak.audio.HebrewAudioPlayer
import com.learnspeak.audio.SoundFx
import com.learnspeak.audio.SpeechListener
import com.learnspeak.audio.VoiceMeter
import com.learnspeak.audio.VoiceRecorder
import com.learnspeak.audio.awaitQuiet
import com.learnspeak.data.ProgressRepository
import com.learnspeak.practice.CurriculumRepository
import com.learnspeak.practice.Machine
import com.learnspeak.practice.PracticeEngine
import com.learnspeak.practice.PracticeLevel
import com.learnspeak.practice.PracticeProgress
import com.learnspeak.practice.PracticeProgressRepository
import com.learnspeak.practice.PracticeSettings
import com.learnspeak.practice.PracticeSettingsRepository
import com.learnspeak.practice.PracticeState
import com.learnspeak.practice.PracticeTarget
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Runs one practice mode (syllables / short words / big words) through the shared [PracticeEngine]. */
class PracticeViewModel(
    level: PracticeLevel,
    audio: HebrewAudioPlayer,
    voice: VoiceMeter,
    speech: SpeechListener,
    recorder: VoiceRecorder,
    curriculum: CurriculumRepository,
    settings: PracticeSettingsRepository,
    practiceProgress: PracticeProgressRepository,
    rewards: ProgressRepository,
) : ViewModel() {
    private val engine = PracticeEngine(
        level, viewModelScope, audio, voice, speech, recorder, curriculum, settings, practiceProgress, rewards,
    )
    val state: StateFlow<PracticeState> = engine.state

    init {
        engine.start()
    }

    fun onTap() = engine.onTap()
    fun replay() = engine.replay()
    fun playAgain() = engine.start()

    override fun onCleared() = engine.stop()
}

data class FreePlayUiState(val active: Machine? = null, val activeBeat: Int? = null, val tapCount: Int = 0)

/** Free play: tap a machine to hear its name beat by beat, then whole. No goals, no pressure. */
class FreePlayViewModel(
    private val audio: HebrewAudioPlayer,
    private val recorder: VoiceRecorder,
    private val settings: PracticeSettingsRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(FreePlayUiState())
    val state: StateFlow<FreePlayUiState> = _state.asStateFlow()
    private var job: Job? = null

    fun onMachine(machine: Machine) {
        job?.cancel()
        audio.stop()
        _state.update { FreePlayUiState(machine, null, it.tapCount + 1) }
        job = viewModelScope.launch {
            audio.setSpeechRate(settings.state.value.speechRate)
            audio.playEffect(SoundFx.honk)
            audio.awaitQuiet(1200)
            if (machine.syllables.size > 1) {
                machine.syllables.forEachIndexed { i, syllable ->
                    _state.update { it.copy(activeBeat = i) }
                    say(syllable)
                    delay(settings.state.value.syllablePauseMs.toLong())
                }
            }
            _state.update { it.copy(activeBeat = -1) }
            say(machine.nameHe)
            _state.update { it.copy(activeBeat = null) }
        }
    }

    private suspend fun say(text: String) {
        val rec = recorder.recordingFor(text)
        if (rec != null) audio.playFile(rec) else audio.speak(text)
        audio.awaitQuiet()
    }

    override fun onCleared() = audio.stop()
}

/** Parent Zone: pacing settings, progress summary, word packs and recordings. */
class PracticeParentViewModel(
    private val settingsRepo: PracticeSettingsRepository,
    private val progressRepo: PracticeProgressRepository,
    private val curriculum: CurriculumRepository,
    private val recorder: VoiceRecorder,
    private val audio: HebrewAudioPlayer,
    private val speech: SpeechListener,
) : ViewModel() {
    val settings: StateFlow<PracticeSettings> = settingsRepo.state

    /** Whether on-device Hebrew speech recognition works on this phone. */
    fun speechCheckAvailable(): Boolean = speech.isAvailable()
    fun downloadSpeechPack(): Boolean = speech.requestOfflinePack()
    val progress: StateFlow<PracticeProgress> = progressRepo.state
    val disabled: StateFlow<Set<String>> = curriculum.disabled
    val custom: StateFlow<List<PracticeTarget>> = curriculum.custom

    private val _recordingText = MutableStateFlow<String?>(null)
    val recordingText: StateFlow<String?> = _recordingText.asStateFlow()
    /** Bumped after a recording is saved or deleted, so the list refreshes. */
    private val _recordingsVersion = MutableStateFlow(0)
    val recordingsVersion: StateFlow<Int> = _recordingsVersion.asStateFlow()

    fun targets(level: PracticeLevel): List<PracticeTarget> = curriculum.all(level)
    fun allTargets(): List<PracticeTarget> = curriculum.all()

    fun updateSettings(block: (PracticeSettings) -> PracticeSettings) = settingsRepo.update(block)
    fun setEnabled(id: String, enabled: Boolean) = curriculum.setEnabled(id, enabled)
    fun addWord(level: PracticeLevel, word: String, syllables: String, emoji: String) {
        if (word.isNotBlank()) curriculum.addCustom(level, word, syllables, emoji.ifBlank { "📦" })
    }
    fun removeCustom(id: String) = curriculum.removeCustom(id)
    fun resetPracticeProgress() = progressRepo.reset()

    fun hasRecording(text: String): Boolean = recorder.recordingFor(text) != null

    fun toggleRecording(text: String) {
        viewModelScope.launch {
            if (_recordingText.value == text) {
                recorder.stop()
                _recordingText.value = null
                _recordingsVersion.update { it + 1 }
                return@launch
            }
            if (_recordingText.value != null) recorder.stop()
            audio.stop()
            if (recorder.requestPermission() && recorder.start(text)) _recordingText.value = text
        }
    }

    fun play(text: String) {
        val rec = recorder.recordingFor(text)
        audio.setSpeechRate(settings.value.speechRate)
        if (rec != null) audio.playFile(rec) else audio.speak(text)
    }

    fun deleteRecording(text: String) {
        recorder.delete(text)
        _recordingsVersion.update { it + 1 }
    }

    override fun onCleared() {
        if (_recordingText.value != null) recorder.stop()
    }
}
