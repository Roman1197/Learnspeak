package com.learnspeak.practice

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/*
 * Local persistence schema (all on-device, key-value store via multiplatform-settings:
 * SharedPreferences on Android, NSUserDefaults on iOS). JSON values use kotlinx.serialization.
 *
 *   practice.settings      -> PracticeSettings (JSON)
 *   practice.progress      -> PracticeProgress (JSON)
 *   curriculum.custom      -> List<PracticeTarget> (JSON) — targets added by the parent/therapist
 *   curriculum.disabled    -> Set<String> (JSON) — ids of targets switched off
 *   progress.* / settings.* -> stars, stickers, nikud, UI language, session minutes (see data/Repositories.kt)
 *
 * Voice recordings are files in the app's private storage: <files>/recordings/<key>.wav,
 * where key = RecordingKeys.keyFor(text). See audio/VoiceRecorder.kt.
 */

private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

@Serializable
enum class InputMode { VOICE_AND_TAP, TAP_ONLY }

/** How a spoken answer is judged. */
@Serializable
enum class AnswerCheck { ANY_SOUND, CLOSE_MATCH }

/** How close (0..1, see Pronunciation.score) an answer must be in CLOSE_MATCH mode. */
@Serializable
enum class Strictness(val threshold: Float) { LENIENT(0.45f), MEDIUM(0.6f), STRICT(0.8f) }

@Serializable
enum class MicSensitivity(val threshold: Float) { LOW(0.25f), MEDIUM(0.15f), HIGH(0.08f) }

/** Pacing and input controls for the practice loop (Parent Zone). */
@Serializable
data class PracticeSettings(
    /** How long the child gets to answer before a gentle cue (seconds). */
    val listenSeconds: Int = 8,
    /** Text-to-speech speed: 1.0 = normal. Slower is clearer for modelling. */
    val speechRate: Float = 0.75f,
    /** Pause between syllables when modelling a word beat by beat. */
    val syllablePauseMs: Int = 800,
    val inputMode: InputMode = InputMode.VOICE_AND_TAP,
    val micSensitivity: MicSensitivity = MicSensitivity.MEDIUM,
    /** CLOSE_MATCH uses on-device speech recognition; falls back to ANY_SOUND where unavailable. */
    val answerCheck: AnswerCheck = AnswerCheck.CLOSE_MATCH,
    val strictness: Strictness = Strictness.LENIENT,
    /** Near misses before the app helps ("together") and moves on. */
    val maxTries: Int = 3,
    /** Targets per round. */
    val roundSize: Int = 5,
)

class PracticeSettingsRepository(private val settings: Settings) {
    private val _state = MutableStateFlow(
        settings.getStringOrNull(KEY)?.let { runCatching { json.decodeFromString<PracticeSettings>(it) }.getOrNull() }
            ?: PracticeSettings()
    )
    val state: StateFlow<PracticeSettings> = _state.asStateFlow()

    fun update(block: (PracticeSettings) -> PracticeSettings) {
        _state.update(block)
        settings.putString(KEY, json.encodeToString(PracticeSettings.serializer(), _state.value))
    }

    private companion object { const val KEY = "practice.settings" }
}

/** How a turn was completed. All of them are successes — the split only helps the therapist. */
enum class Response { VOICE, TAP, TOGETHER, TRIED }

@Serializable
data class TargetStats(
    val turns: Int = 0,
    val voice: Int = 0,
    val tap: Int = 0,
    /** Turns where the app modelled it "together" after cues (no response needed). */
    val together: Int = 0,
    val completed: Int = 0,
    /** Spoken answers that were close enough (CLOSE_MATCH mode). Subset of [voice]. */
    val close: Int = 0,
    /** Turns that ended after several near misses (the child tried, the app helped). */
    val tried: Int = 0,
    val bestScore: Float = 0f,
    val lastHeard: String? = null,
)

@Serializable
data class PracticeProgress(
    val sessionsCompleted: Int = 0,
    val perTarget: Map<String, TargetStats> = emptyMap(),
)

class PracticeProgressRepository(private val settings: Settings) {
    private val _state = MutableStateFlow(
        settings.getStringOrNull(KEY)?.let { runCatching { json.decodeFromString<PracticeProgress>(it) }.getOrNull() }
            ?: PracticeProgress()
    )
    val state: StateFlow<PracticeProgress> = _state.asStateFlow()

    fun recordTurn(targetId: String, response: Response) = edit { p ->
        val s = p.perTarget[targetId] ?: TargetStats()
        val updated = when (response) {
            Response.VOICE -> s.copy(turns = s.turns + 1, voice = s.voice + 1)
            Response.TAP -> s.copy(turns = s.turns + 1, tap = s.tap + 1)
            Response.TOGETHER -> s.copy(turns = s.turns + 1, together = s.together + 1)
            Response.TRIED -> s.copy(turns = s.turns + 1, tried = s.tried + 1)
        }
        p.copy(perTarget = p.perTarget + (targetId to updated))
    }

    /** Records what the recogniser heard and how close it was. */
    fun recordHeard(targetId: String, heard: String, score: Float, close: Boolean) = edit { p ->
        val s = p.perTarget[targetId] ?: TargetStats()
        p.copy(
            perTarget = p.perTarget + (targetId to s.copy(
                lastHeard = heard,
                bestScore = maxOf(s.bestScore, score),
                close = if (close) s.close + 1 else s.close,
            ))
        )
    }

    fun recordTargetCompleted(targetId: String) = edit { p ->
        val s = p.perTarget[targetId] ?: TargetStats()
        p.copy(perTarget = p.perTarget + (targetId to s.copy(completed = s.completed + 1)))
    }

    fun recordSession() = edit { it.copy(sessionsCompleted = it.sessionsCompleted + 1) }

    fun reset() = edit { PracticeProgress() }

    private fun edit(block: (PracticeProgress) -> PracticeProgress) {
        _state.update(block)
        settings.putString(KEY, json.encodeToString(PracticeProgress.serializer(), _state.value))
    }

    private companion object { const val KEY = "practice.progress" }
}

/** Built-in + custom targets, and which ones are switched on. */
class CurriculumRepository(private val settings: Settings) {
    private val _custom = MutableStateFlow(
        settings.getStringOrNull(KEY_CUSTOM)?.let { runCatching { json.decodeFromString<List<PracticeTarget>>(it) }.getOrNull() }
            ?: emptyList()
    )
    private val _disabled = MutableStateFlow(
        settings.getStringOrNull(KEY_DISABLED)?.let { runCatching { json.decodeFromString<Set<String>>(it) }.getOrNull() }
            ?: emptySet()
    )
    val custom: StateFlow<List<PracticeTarget>> = _custom.asStateFlow()
    val disabled: StateFlow<Set<String>> = _disabled.asStateFlow()

    fun all(): List<PracticeTarget> = BuiltInCurriculum.targets + _custom.value
    fun all(level: PracticeLevel): List<PracticeTarget> = all().filter { it.level == level }

    /** Enabled targets of a level; falls back to all of them so a round is never empty. */
    fun enabled(level: PracticeLevel): List<PracticeTarget> =
        all(level).filter { it.id !in _disabled.value }.ifEmpty { all(level) }

    fun setEnabled(id: String, enabled: Boolean) {
        _disabled.update { if (enabled) it - id else it + id }
        settings.putString(KEY_DISABLED, json.encodeToString(_disabled.value))
    }

    /**
     * Adds a parent/therapist target. [syllablesText] is the word split with "-" (e.g. "טְרַק-טוֹר");
     * leave it empty for a single syllable or a word practised whole.
     */
    fun addCustom(level: PracticeLevel, word: String, syllablesText: String, emoji: String): PracticeTarget {
        val syllables = syllablesText.split('-', '–', '·').map { it.trim() }.filter { it.isNotEmpty() }
            .ifEmpty { listOf(word.trim()) }
        val target = PracticeTarget(
            id = "c_${word.hashCode().toUInt().toString(16)}_${_custom.value.size}",
            level = level,
            word = word.trim(),
            syllables = syllables,
            emoji = emoji,
            custom = true,
        )
        _custom.update { it + target }
        saveCustom()
        return target
    }

    fun removeCustom(id: String) {
        _custom.update { list -> list.filterNot { it.id == id } }
        saveCustom()
    }

    private fun saveCustom() = settings.putString(KEY_CUSTOM, json.encodeToString(_custom.value))

    private companion object {
        const val KEY_CUSTOM = "curriculum.custom"
        const val KEY_DISABLED = "curriculum.disabled"
    }
}
