# LearnSpeak · לומדים לדבר

A Hebrew speech game for young children who are just starting to talk (no reading needed),
set in a world of tractors and big vehicles. Built with **Kotlin Multiplatform** and
**Compose Multiplatform** (Android + iOS from one codebase).

## Construction Site (main game, ages ~2–3)

Speech practice in a construction site — no reading needed. The phone says a syllable or word
first, the child gets an unhurried turn (voice attempt or a tap), and a machine does something fun.

* 🏗️ **Syllable Crane** – each syllable lifts the crate one floor.
* 🚚 **Little Words Garage** – each short word tips a load of sand onto the pile.
* 🚜 **Big Words Builder** – each syllable hooks a trailer to the tractor; the whole word drives it away.
* 🦺 **Free Play** – tap any machine to hear its name, beat by beat.
* 🔒 **Parent Zone** – wait time, speech speed, pause between syllables, voice or tap-only,
  mic sensitivity, round size, word packs, custom words, **recording your own voice**, progress.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) for the layout, the state machine and the storage schema.
Earlier games (Vehicle World, letters for older kids) are under Parent Zone → More games.

## Install on an Android phone

1. On the phone, open **https://github.com/Roman1197/learnspeak/releases/latest/download/learnspeak.apk**
2. When the download finishes, tap it. If Android asks, allow your browser to **install unknown apps**.
3. Tap **Install**, then **Open**.

New versions are built automatically on every push; install the new APK over the old one (progress is kept).

**No sound?** The app speaks through the phone's text-to-speech voice. Open
*Settings → Accessibility → Text-to-speech*, choose *Google Speech Services*, and install the **Hebrew** voice.

## What's inside

| Area | Status |
| --- | --- |
| 🏝️ Aleph-Bet Islands — all 22 letters + 5 final forms, name/sound audio, picture word card, bubble-pop game | ✅ |
| 🧩 Word Builder — drag or tap letter tiles into right-to-left slots | ✅ |
| 🖼️ Picture Match — 6 themed categories (animals, colors, food, numbers, family, around us) | ✅ |
| 🧪 Nikud Sound Lab — combine consonant + vowel mark, hear the syllable | ✅ (tap-based) |
| ✏️ Letter Tracing | coming soon |
| ⭐ Stars, sticker book, owl mascot, zero-penalty feedback (gentle wobble + replay) | ✅ |
| 🔒 Parent Zone — hold-to-open + math gate; nikud toggle, Hebrew/English UI, session timer, progress | ✅ |

## Project layout

```
composeApp/src/
  commonMain/kotlin/com/learnspeak/
    domain/      HebrewLetter, NikudMark, VocabularyWord, GameProgress, settings models
    data/        SampleData (letters, words, nikud), Progress & Settings repositories
    audio/       HebrewAudioPlayer interface + shared clip/TTS fallback logic
    di/          Koin modules
    ui/          theme, components, navigation routes, screens + ViewModels (MVVM, StateFlow)
  commonMain/composeResources/font/   Rubik (OFL) – Hebrew with nikud
  androidMain/   MediaPlayer + TextToSpeech (he-IL), MainActivity
  iosMain/       AVAudioPlayer + AVSpeechSynthesizer (he-IL), MainViewController
```

### Adding content

* **Words:** add a `VocabularyWord(...)` line in `data/SampleData.kt` (write the nikud spelling in
  *ktiv male* so removing the nikud gives the everyday spelling).
* **Real voice recordings:** drop an mp3 into `composeApp/src/commonMain/composeResources/files/audio/`
  and set `audioFile = "files/audio/<name>.mp3"` on the word (or `nameAudio` / `soundAudio` on a letter).
  The app plays the recording and falls back to text-to-speech when there is none.

## Building

* Android: `./gradlew :composeApp:assembleRelease` (needs JDK 17 and the Android SDK).
  CI (`.github/workflows/build.yml`) builds the APK and publishes it as a GitHub Release.
* iOS: the shared code compiles for iOS in CI. To run it on an iPhone, create an Xcode app that
  calls `MainViewControllerKt.MainViewController()` from the `ComposeApp` framework
  (`./gradlew :composeApp:embedAndSignAppleFrameworkForXcode`).

The APK is signed with `keystore/sideload.keystore`, a deliberately public key used only so that new
builds install over old ones. Use a private key before publishing to Google Play.
