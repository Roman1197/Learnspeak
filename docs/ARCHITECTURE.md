# LearnSpeak – developer guide

A Hebrew speech-practice game for toddlers (≈2.5 years) who are starting to talk. Theme: a
construction site with heavy machines. **100% local**: no backend, no accounts, no network. Every
setting, progress record and voice recording stays on the device.

## Project layout

```
composeApp/src/
  commonMain/kotlin/com/learnspeak/
    practice/
      Curriculum.kt            PracticeLevel, Machine, PracticeTarget, PracticeStep, BuiltInCurriculum, Praise
      PracticeEngine.kt        the practice state machine (model → listen → cue → act)
      PracticeRepositories.kt  local persistence: settings, progress, custom words (schema below)
    audio/
      HebrewAudioPlayer.kt     playback interface + clip/TTS fallback + awaitQuiet()
      VoiceMeter.kt            microphone level (voice-attempt detection; nothing recorded)
      VoiceRecorder.kt         parent/therapist recordings, saved as local WAV files
      SoundFx.kt               honk / pop / chime / rumble / fanfare synthesised in code (no assets)
      PlatformModule.kt        expect val platformModule (Koin bindings per platform)
    ui/machines/Machines.kt    Canvas-drawn crane, dump truck, tractor, excavator, loader
    ui/screens/PracticeScreens.kt       construction home, the 3 practice modes, free play
    ui/screens/ParentPracticeScreens.kt pacing/sensitivity settings, progress, words & recordings
    ui/…                       theme, shared components, navigation, earlier games
    di/Modules.kt              Koin graph
  androidMain/   AndroidHebrewAudioPlayer (TextToSpeech he-IL + MediaPlayer), AndroidVoiceMeter
                 (AudioRecord RMS), AndroidVoiceRecorder (AudioRecord → WAV), MainActivity
  iosMain/       IosHebrewAudioPlayer (AVSpeechSynthesizer he-IL + AVAudioPlayer), IosVoiceMeter
                 (AVAudioEngine tap), IosVoiceRecorder (AVAudioRecorder), MainViewController
```

## Speech-therapy design

* **Progression** – single syllables (CV / closed CVC) → short 1–2 syllable words → long words
  split into beats and then blended. Built-in syllables are ordered by typical acquisition:
  lip sounds (מ ב פ) and open vowels first, tongue-tip sounds (ט ד נ ת) next, back sounds (ק ג) last.
* **Model first** – the phone always says the target first, slowly (default 0.75× TTS), with a
  visible beat (the syllable chip lights up and the picture pulses on each syllable).
* **Unhurried turn** – a 5 s imitation window by default (3–10 s in settings), shown as a calm ring,
  never a countdown sound.
* **Reward effort** – any vocal attempt counts (voice activity, not speech recognition), and a tap
  counts too. There are no "wrong" sounds, red marks or scores.
* **Cueing hierarchy** when the child doesn't respond in the window:
  1. re-model more slowly with longer pauses between syllables;
  2. re-model + visual prompt (pointing hand pulses, inviting a tap);
  3. "בּוֹאוּ נַגִּיד בְּיַחַד" – model together, then the machine acts anyway with praise for trying.
* **Therapist's voice** – any syllable/word can be recorded in the Parent Zone; recordings replace
  text-to-speech wherever that exact text is modelled.

## Answer checking (closest to the target)

`PracticeSettings.answerCheck`:
* `CLOSE_MATCH` (default) – Android 12+ on-device speech recognition (`AndroidSpeechListener`,
  `SpeechRecognizer.createOnDeviceSpeechRecognizer`, he-IL; audio never leaves the phone). The guesses
  are scored by `Pronunciation.score()` (0..1): a consonant-skeleton comparison that ignores vowel
  letters, merges sound-alike letters and accepts repetitions, plus a plain-spelling comparison.
  Thresholds: lenient 0.45 · medium 0.6 · strict 0.8. Examples: "טקטו" for טְרַקְטוֹר = 0.62,
  "דלדל" for גַּלְגַּל (velar fronting) = 0.5, "בה" for מָה = 0.17.
  A near miss → "כִּמְעַט! עוֹד פַּעַם:" + a slower model; after `maxTries` near misses the app models
  "together" and moves on (`Response.TRIED`). No failure feedback, ever.
* `ANY_SOUND` – voice-activity detection only. Used automatically when the phone has no on-device
  Hebrew model (Parent Zone offers to download it on Android 13+). iOS currently uses this mode
  (`IosSpeechListener` is a stub; next step: SFSpeechRecognizer with requiresOnDeviceRecognition).

## Practice state machine (`PracticeEngine`)

```
           ┌──────────────── next step / next target ────────────────┐
           ▼                                                          │
ARRIVING ─► MODELING ─► LISTENING ──voice ≥250 ms or tap──► ACTING ──┘
 (machine     (phone       (window,           │               (machine acts, sfx,
  drives in)   speaks)      mic/tap)          │                praise; honk+chime
               ▲                              │ timeout         on the last step)
               └──── cue 1 (slower) ◄─────────┤
               └──── cue 2 (slower + visual) ◄┤
                     cue 3 (together) ────────┴──► ACTING (Response.TOGETHER)
after the last target ─► ROUND_DONE (stars, sticker, session counted)
```

Steps per target (`PracticeTarget.steps()`):
* syllable / short word → one step (short words are modelled beat-by-beat when cueing);
* big word → one step per syllable, then a **blend** step ("וְעַכְשָׁו בְּיַחַד: טְרַק… טוֹר… טְרַקְטוֹר").

The engine ignores the microphone while the app itself is speaking (`HebrewAudioPlayer.isSpeaking()`).
`PracticeState` exposes everything the scenes animate from: `phase`, `activeBeat`, `beatPulse`,
`cueLevel`, `listenProgress`, `voiceLevel`, `actionCount`, `turnsDone/totalTurns`.

## Local persistence schema

Key-value store via multiplatform-settings (SharedPreferences / NSUserDefaults):

| key | type | content |
| --- | --- | --- |
| `practice.settings` | JSON `PracticeSettings` | listenSeconds, speechRate, syllablePauseMs, inputMode, micSensitivity, roundSize |
| `practice.progress` | JSON `PracticeProgress` | sessionsCompleted, perTarget{id → turns, voice, tap, together, completed} |
| `curriculum.custom` | JSON `List<PracticeTarget>` | words added by the parent/therapist |
| `curriculum.disabled` | JSON `Set<String>` | target ids switched off |
| `progress.stars`, `progress.stickers`, … | primitives | rewards (stars every turn round, a sticker per 5 stars) |
| `settings.nikud`, `settings.lang`, `settings.session` | primitives | UI language, nikud display, session timer |

Recordings: `<app files>/recordings/<key>.wav` (Android `filesDir`, iOS `Documents`), where
`key = RecordingKeys.keyFor(text)` – a stable hash of the nikud text.

## Adding content

* Built-in targets: `BuiltInCurriculum.targets` in `practice/Curriculum.kt`
  (`t(id, level, word, emoji, *syllables)` – always write nikud).
* Bundled professional recordings: put files in `composeResources/files/audio/` and extend
  `PracticeEngine.say()` to look them up (it already prefers local recordings over TTS).

## Building

* Android: GitHub Actions (`.github/workflows/build.yml`) builds the APK on every push and publishes it
  to the latest GitHub Release. Locally: `./gradlew :composeApp:assembleRelease`.
* iOS: CI compiles the shared code for iOS. To ship, create an Xcode app hosting
  `MainViewControllerKt.MainViewController()` and add `NSMicrophoneUsageDescription` to Info.plist.
