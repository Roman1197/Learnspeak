package com.learnspeak.practice

import com.learnspeak.audio.HebrewAudioPlayer
import com.learnspeak.audio.SoundFx
import com.learnspeak.audio.SpeechListener
import com.learnspeak.audio.VoiceMeter
import com.learnspeak.audio.VoiceRecorder
import com.learnspeak.audio.awaitQuiet
import com.learnspeak.data.ProgressRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * The practice loop, as a small state machine shared by every mode:
 *
 *   ARRIVING ──► MODELING ──► LISTENING ──(voice / tap)──► ACTING ──► next step / next target
 *                  ▲              │
 *                  └── cue ◄──────┘ (no response in the window)
 *
 * Cueing hierarchy (least to most support), used when the child doesn't respond in time:
 *   cue 0  normal model
 *   cue 1  slower model with longer pauses between syllables
 *   cue 2  slower model + visual prompt (the machine and a pointing hand pulse, inviting a tap)
 *   cue 3  "let's say it together" — the app models once more and the machine acts anyway
 * The child is never told "wrong": every turn ends with the machine acting and praise for trying.
 */
enum class PracticePhase { IDLE, ARRIVING, MODELING, LISTENING, ACTING, ROUND_DONE }

/** Outcome of one imitation window. */
sealed interface ListenResult {
    data class Responded(val response: Response) : ListenResult
    /** The child spoke, but it wasn't close enough yet. */
    data object NearMiss : ListenResult
    /** No answer in the window. */
    data object NoAnswer : ListenResult
}

data class PracticeState(
    val level: PracticeLevel,
    val phase: PracticePhase = PracticePhase.IDLE,
    val targets: List<PracticeTarget> = emptyList(),
    val targetIndex: Int = 0,
    val steps: List<PracticeStep> = emptyList(),
    val stepIndex: Int = 0,
    /** Syllable being spoken in the model (for the beat highlight); -1 = the whole word; null = none. */
    val activeBeat: Int? = null,
    /** Increments on every spoken beat, to drive a pulse animation. */
    val beatPulse: Int = 0,
    val cueLevel: Int = 0,
    /** 0..1 of the imitation window that has passed. */
    val listenProgress: Float = 0f,
    val voiceLevel: Float = 0f,
    val micActive: Boolean = false,
    val tapOnly: Boolean = false,
    /** Increments each time the machine performs its action. */
    val actionCount: Int = 0,
    /** Turns completed in this round (drives the scene: crate height, sand pile, ...). */
    val turnsDone: Int = 0,
    val totalTurns: Int = 0,
    val lastResponse: Response? = null,
    /** True when answers are checked with on-device speech recognition. */
    val checking: Boolean = false,
    /** What the recogniser heard last (shown small, for the grown-up). */
    val lastHeard: String? = null,
    /** How close the last answer was, 0..1. */
    val lastScore: Float? = null,
    val scorePulse: Int = 0,
    val celebrate: Int = 0,
    val starsEarned: Int = 0,
    val newSticker: String? = null,
) {
    val target: PracticeTarget? get() = targets.getOrNull(targetIndex)
    val step: PracticeStep? get() = steps.getOrNull(stepIndex)
}

class PracticeEngine(
    level: PracticeLevel,
    private val scope: CoroutineScope,
    private val audio: HebrewAudioPlayer,
    private val voice: VoiceMeter,
    private val speech: SpeechListener,
    private val recorder: VoiceRecorder,
    private val curriculum: CurriculumRepository,
    private val settingsRepo: PracticeSettingsRepository,
    private val practiceProgress: PracticeProgressRepository,
    private val rewards: ProgressRepository,
) {
    private val _state = MutableStateFlow(PracticeState(level))
    val state: StateFlow<PracticeState> = _state.asStateFlow()

    private var roundJob: Job? = null
    private var response: CompletableDeferred<Response>? = null
    private var useRecognition = false
    private var tappedDuringRecognition = false
    private val settings get() = settingsRepo.state.value

    fun start() {
        roundJob?.cancel()
        roundJob = scope.launch {
            val tapOnly = settings.inputMode == InputMode.TAP_ONLY
            var mic = false
            if (!tapOnly) {
                mic = runCatching { voice.requestPermission() }.getOrDefault(false)
                useRecognition = mic && settings.answerCheck == AnswerCheck.CLOSE_MATCH && speech.isAvailable()
                if (mic && !useRecognition) voice.start()
            }
            _state.update { it.copy(micActive = mic, tapOnly = tapOnly || !mic, checking = useRecognition) }
            runRound()
        }
    }

    /** The child (or a grown-up) tapped the machine: counts as a turn while listening. */
    fun onTap() {
        if (_state.value.phase != PracticePhase.LISTENING) return
        if (useRecognition) {
            tappedDuringRecognition = true
            speech.cancel()
        }
        response?.complete(Response.TAP)
    }

    /** Hear the current model again (tap on the picture). */
    fun replay() {
        val s = _state.value
        if (s.phase != PracticePhase.LISTENING) return
        val step = s.step ?: return
        scope.launch { say(step.text) }
    }

    fun stop() {
        roundJob?.cancel()
        speech.cancel()
        audio.stop()
        voice.stop()
    }

    // ------------------------------------------------------------------ the loop

    private suspend fun runRound() {
        val level = _state.value.level
        val targets = curriculum.enabled(level).shuffled().take(settings.roundSize)
        val total = targets.sumOf { it.steps().size }
        _state.update {
            it.copy(targets = targets, targetIndex = 0, turnsDone = 0, totalTurns = total, starsEarned = 0, newSticker = null)
        }
        for ((i, target) in targets.withIndex()) {
            val steps = target.steps()
            _state.update { it.copy(phase = PracticePhase.ARRIVING, targetIndex = i, steps = steps, stepIndex = 0, cueLevel = 0) }
            audio.playEffect(SoundFx.rumble)
            delay(1400) // the machine drives in / the hook lowers
            for ((j, step) in steps.withIndex()) {
                _state.update { it.copy(stepIndex = j) }
                val how = practiceTurn(step)
                practiceProgress.recordTurn(target.id, how)
                act(isLastStep = j == steps.lastIndex, how = how)
                delay(PAUSE_BETWEEN_TURNS_MS)
            }
            practiceProgress.recordTargetCompleted(target.id)
            delay(500)
        }
        practiceProgress.recordSession()
        val sticker = rewards.addStars(3)
        _state.update { it.copy(phase = PracticePhase.ROUND_DONE, starsEarned = 3, newSticker = sticker, celebrate = it.celebrate + 1) }
        audio.playEffect(SoundFx.fanfare)
        audio.awaitQuiet()
        audio.speak(Praise.bigPraise.first())
    }

    /**
     * Model → listen, climbing the cue hierarchy until the child responds (or we say it together).
     * With answer checking on, a spoken answer that isn't close enough is a "near miss": the app says
     * "כִּמְעַט!" and models again, slower. After [PracticeSettings.maxTries] near misses it helps
     * ("together") and moves on — effort is always rewarded.
     */
    private suspend fun practiceTurn(step: PracticeStep): Response {
        var cue = 0
        var misses = 0
        while (true) {
            _state.update { it.copy(cueLevel = cue, lastScore = null) }
            if (cue >= 3 || misses >= settings.maxTries) {
                _state.update { it.copy(phase = PracticePhase.MODELING) }
                say(Praise.TOGETHER)
                model(step, slow = true)
                delay(settings.listenSeconds * 600L) // a moment to join in, no pressure
                return if (misses > 0) Response.TRIED else Response.TOGETHER
            }
            model(step, slow = cue >= 1 || misses >= 1)
            when (val result = listen(step)) {
                is ListenResult.Responded -> return result.response
                ListenResult.NearMiss -> {
                    misses++
                    if (misses < settings.maxTries) say(Praise.ALMOST)
                }
                ListenResult.NoAnswer -> cue++
            }
        }
    }

    private suspend fun model(step: PracticeStep, slow: Boolean) {
        _state.update { it.copy(phase = PracticePhase.MODELING) }
        val s = settings
        audio.setSpeechRate(if (slow) s.speechRate * 0.8f else s.speechRate)
        val pause = if (slow) (s.syllablePauseMs * 1.5f).toLong() else s.syllablePauseMs.toLong()
        val beatByBeat = step.isBlend || (slow && step.syllables.size > 1)
        if (beatByBeat) {
            if (step.isBlend) say(Praise.ALL_TOGETHER_NOW)
            step.syllables.forEachIndexed { i, syllable ->
                _state.update { it.copy(activeBeat = i, beatPulse = it.beatPulse + 1) }
                say(syllable)
                delay(pause)
            }
        }
        _state.update { it.copy(activeBeat = if (step.syllables.size > 1) -1 else 0, beatPulse = it.beatPulse + 1) }
        say(step.text)
        _state.update { it.copy(activeBeat = null) }
    }

    /**
     * The child's turn. Waits for a voice attempt or a tap during the imitation window.
     * Null = no response yet.
     *
     * Turn-taking rules (so the app never talks over the child):
     *  - a short quiet "hand-over" pause first, during which the mic only measures the room's noise;
     *  - the voice threshold adapts to that noise (so echo / background sound doesn't count);
     *  - once the child starts making sound, the app waits until they have *finished*
     *    (a short silence) before reacting, and the window is extended while they talk.
     */
    private suspend fun listen(step: PracticeStep): ListenResult {
        if (useRecognition) {
            val checked = listenWithRecognition(step)
            if (checked != null) return checked
            // Recognition not available after all: fall back to "any sound counts" from now on.
            useRecognition = false
            _state.update { it.copy(checking = false) }
            voice.start()
        }
        return when (val r = listenForAnySound()) {
            null -> ListenResult.NoAnswer
            else -> ListenResult.Responded(r)
        }
    }

    /**
     * Listens with on-device speech recognition and scores the answer against [step].
     * Returns null when recognition turns out to be unavailable.
     */
    private suspend fun listenWithRecognition(step: PracticeStep): ListenResult? {
        val s = settings
        tappedDuringRecognition = false
        val deferred = CompletableDeferred<Response>()
        response = deferred
        _state.update { it.copy(phase = PracticePhase.LISTENING, listenProgress = 0f) }
        delay(HANDOVER_MS)
        val windowMs = s.listenSeconds * 1000L
        var elapsed = 0L
        val ticker = scope.launch {
            while (true) {
                delay(TICK)
                elapsed += TICK
                _state.update { it.copy(listenProgress = (elapsed / windowMs.toFloat()).coerceAtMost(1f)) }
            }
        }
        try {
            // The recogniser may stop early on silence; keep listening until the window is over.
            while (elapsed < windowMs) {
                val heard = speech.listen(windowMs - elapsed + 3000) { level ->
                    _state.update { it.copy(voiceLevel = level) }
                } ?: return null
                if (tappedDuringRecognition || deferred.isCompleted) return ListenResult.Responded(Response.TAP)
                if (heard.isEmpty()) continue
                val score = Pronunciation.score(step.text, heard)
                val close = score >= s.strictness.threshold
                _state.value.target?.let { practiceProgress.recordHeard(it.id, heard.first(), score, close) }
                _state.update { it.copy(lastHeard = heard.first(), lastScore = score, scorePulse = it.scorePulse + 1) }
                return if (close) ListenResult.Responded(Response.VOICE) else ListenResult.NearMiss
            }
            return if (tappedDuringRecognition) ListenResult.Responded(Response.TAP) else ListenResult.NoAnswer
        } finally {
            ticker.cancel()
            response = null
            _state.update { it.copy(voiceLevel = 0f) }
        }
    }

    /** "Any sound counts" listening (voice-activity detection). Null = no response. */
    private suspend fun listenForAnySound(): Response? {
        val s = settings
        val deferred = CompletableDeferred<Response>()
        response = deferred
        _state.update { it.copy(phase = PracticePhase.LISTENING, listenProgress = 0f) }
        val windowMs = s.listenSeconds * 1000L
        val useVoice = _state.value.micActive && s.inputMode == InputMode.VOICE_AND_TAP
        var elapsed = 0L
        var voiced = 0L
        var heard = false
        var silenceAfterVoice = 0L
        var sinceFirstVoice = 0L
        var noiseSum = 0f
        var noiseSamples = 0
        try {
            while (!deferred.isCompleted) {
                delay(TICK)
                elapsed += TICK
                val raw = if (useVoice && !audio.isSpeaking()) voice.level.value else 0f
                if (elapsed <= HANDOVER_MS) {
                    // Hand-over pause: learn the room's noise level, don't react yet.
                    noiseSum += raw; noiseSamples++
                    _state.update { it.copy(listenProgress = 0f, voiceLevel = raw) }
                    continue
                }
                val noise = if (noiseSamples > 0) noiseSum / noiseSamples else 0f
                val threshold = maxOf(s.micSensitivity.threshold, noise * 2.2f + 0.03f)
                val loud = raw > threshold
                if (!heard) {
                    if (loud) voiced += TICK else voiced = (voiced - TICK / 2).coerceAtLeast(0)
                    if (voiced >= VOICE_NEEDED_MS) heard = true
                } else {
                    // The child is talking: wait until they stop (or talk for a long time).
                    sinceFirstVoice += TICK
                    silenceAfterVoice = if (loud) 0 else silenceAfterVoice + TICK
                    if (silenceAfterVoice >= END_OF_SPEECH_MS || sinceFirstVoice >= MAX_UTTERANCE_MS) {
                        deferred.complete(Response.VOICE)
                    }
                }
                val turnElapsed = elapsed - HANDOVER_MS
                _state.update { it.copy(listenProgress = (turnElapsed / windowMs.toFloat()).coerceAtMost(1f), voiceLevel = raw) }
                if (turnElapsed >= windowMs && !heard) break
            }
        } finally {
            response = null
            _state.update { it.copy(voiceLevel = 0f) }
        }
        return if (deferred.isCompleted) deferred.await() else null
    }

    /** The machine performs its action, then warm praise. */
    private suspend fun act(isLastStep: Boolean, how: Response) {
        _state.update {
            it.copy(
                phase = PracticePhase.ACTING,
                actionCount = it.actionCount + 1,
                turnsDone = it.turnsDone + 1,
                lastResponse = how,
                celebrate = if (isLastStep) it.celebrate + 1 else it.celebrate,
            )
        }
        audio.playEffect(if (isLastStep) SoundFx.honk else SoundFx.pop)
        delay(450)
        audio.awaitQuiet(maxMillis = 1500)
        audio.setSpeechRate(settings.speechRate)
        val praise = when {
            how == Response.TOGETHER || how == Response.TRIED -> Praise.GREAT_EFFORT
            isLastStep -> Praise.bigPraise.random()
            else -> Praise.smallPraise.random()
        }
        say(praise)
        if (isLastStep) {
            audio.playEffect(SoundFx.chime)
            delay(700)
        }
    }

    /** Speaks [text] using the therapist's recording if there is one, then waits until quiet. */
    private suspend fun say(text: String) {
        val recording = recorder.recordingFor(text)
        if (recording != null) audio.playFile(recording) else audio.speak(text)
        audio.awaitQuiet()
    }

    private companion object {
        const val TICK = 50L
        /** Quiet pause between the app's model and the child's turn. */
        const val HANDOVER_MS = 700L
        /** Breathing room after praise, before the next model. */
        const val PAUSE_BETWEEN_TURNS_MS = 1200L
        /** Sound needed before we treat it as the child talking. */
        const val VOICE_NEEDED_MS = 300L
        /** Silence that means the child has finished. */
        const val END_OF_SPEECH_MS = 800L
        const val MAX_UTTERANCE_MS = 6000L
    }
}
