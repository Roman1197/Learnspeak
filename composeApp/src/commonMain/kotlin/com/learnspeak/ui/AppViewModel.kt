package com.learnspeak.ui

import androidx.lifecycle.ViewModel
import com.learnspeak.data.ProgressRepository
import com.learnspeak.data.SettingsRepository
import com.learnspeak.domain.GameProgress
import com.learnspeak.domain.ParentSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** App-wide state: settings, progress and the parent's session timer. */
class AppViewModel(
    settingsRepository: SettingsRepository,
    progressRepository: ProgressRepository,
) : ViewModel() {
    private val settingsRepo = settingsRepository

    val settings: StateFlow<ParentSettings> = settingsRepository.parentSettings
    val progress: StateFlow<GameProgress> = progressRepository.progress

    private var secondsPlayed = 0
    private val _isBreakTime = MutableStateFlow(false)
    val isBreakTime: StateFlow<Boolean> = _isBreakTime.asStateFlow()

    /** Called once per second while the app is on screen. */
    fun tick() {
        val limit = settingsRepo.parentSettings.value.sessionMinutes
        if (limit <= 0 || _isBreakTime.value) return
        secondsPlayed++
        if (secondsPlayed >= limit * 60) _isBreakTime.value = true
    }

    /** A parent unlocked the break screen: start a fresh session. */
    fun continueAfterBreak() {
        secondsPlayed = 0
        _isBreakTime.value = false
    }
}
