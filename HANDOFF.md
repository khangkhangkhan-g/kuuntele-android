# Kuuntele: handover brief for an AI coding assistant

Paste this whole file into GitHub Copilot or Gemini, together with the project folder, before asking for anything.

## What the app is

Kuuntele ("listen" in Finnish) is a listening drill for learners of Finnish. The phone reads a random number, clock time or price aloud in Finnish, the learner types the digits they heard, and the app shows the correct answer with the Finnish words (for example 253 and "kaksisataaviisikymmentäkolme").

- Owner: a Vietnamese student living in Finland, learning Finnish. Interface language: English.
- Platform: Android phone, installed as an APK (sideloaded, not from the Play Store).
- Modes: Numbers (range up to 20, 100, 1 000 or 10 000), Times (24-hour, read as "kello on neljätoista kolmekymmentä"), Prices ("kolme euroa viisikymmentä senttiä").
- Features: big play button, replay by tapping again, Slower 0.7× toggle, Show answer, score shown as "correct", "streak" and "best", a three-step first-run tutorial reopened with the ? button. Settings and best streak are kept in localStorage.

## How it is built

The whole app is one self-contained web page, `app/src/main/assets/index.html` (HTML, CSS and plain JavaScript, no build step, no framework). A minimal native Android wrapper shows it:

- `MainActivity.java` opens the page in a WebView from `file:///android_asset/index.html`, with JavaScript and DOM storage on.
- Android WebView does not support the Web Speech API (`speechSynthesis`). So the wrapper exposes Android's own `TextToSpeech` engine to the page as `window.AndroidTTS`, set to Finnish (`fi-FI`).
  - Page calls: `AndroidTTS.speak(text, rate)`, `AndroidTTS.stop()`, `AndroidTTS.isReady()`, `AndroidTTS.hasFinnish()`.
  - Wrapper calls back into the page: `window.__ttsReady(hasFinnish)`, `window.__ttsStart()`, `window.__ttsEnd()`.
  - In a normal browser the page falls back to `speechSynthesis`, so the same file also works as a web page.
- The manifest includes a `<queries>` entry for `android.intent.action.TTS_SERVICE`; without it, Android 11+ cannot find the speech engine.
- No third-party dependencies. Plain `Activity`, framework Material theme, adaptive vector icon (white circle with a blue play triangle on #0B47C2).

## Environment

| Item | Version |
|---|---|
| Language | Java 17 (wrapper), plain JavaScript (page) |
| Android Gradle Plugin | 8.5.2 |
| Gradle | 8.9 (no wrapper is included; the CI step installs it) |
| compileSdk and targetSdk | 34 |
| minSdk | 26 (Android 8.0) |
| Package name | fi.kuuntele.app |

Project layout:

```
settings.gradle, build.gradle, gradle.properties
app/build.gradle
app/src/main/AndroidManifest.xml
app/src/main/java/fi/kuuntele/app/MainActivity.java
app/src/main/assets/index.html
app/src/main/res/values/themes.xml, values-night/themes.xml
app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml, drawable/ic_launcher_foreground.xml
.github/workflows/build-apk.yml
```

## How to get the APK

### Option 1: GitHub Actions (nothing to install)
1. Create a new GitHub repository and upload every file in this folder, including the hidden `.github` folder.
2. GitHub builds automatically on every push (Actions tab, workflow "Build APK").
3. When the run is green, open it and download the artifact "Kuuntele-apk". Unzip it to get `app-debug.apk`.

### Option 2: Android Studio
1. Open this folder in Android Studio (latest stable). Accept any prompt to add a Gradle wrapper.
2. Build, Build App Bundle(s) or APK(s), Build APK(s).
3. The file appears in `app/build/outputs/apk/debug/app-debug.apk`.

### Installing on the phone
Copy the APK to the phone, open it, and allow "Install unknown apps" for the app used to open it. For speech, the phone needs a Finnish voice: Settings, Text-to-speech output, Speech Services by Google, Install voice data, Suomi.

## Status

- The web page is tested in Chrome: no script errors; number, time and price checking works; light and dark themes render.
- The Android wrapper has NOT been compiled yet (it was written without an Android SDK). Expect possibly small build fixes. If the build fails, read the error, fix the smallest thing, and keep the structure.

## Rules for any change

1. Keep the interface free of bullet characters (•, ·) and slashes (/) in visible text. The owner asked for this.
2. Keep the plain, unslopped look: no gradients, glassmorphism, emoji icons or decorative extras. One blue (#0B47C2), white, dark ink, a red (#C8243C) only for wrong answers.
3. Keep tap targets at least 44 px and input text at least 16 px. Keep the tutorial to three short steps.
4. Do not change the Finnish number function `fi(n)` unless fixing a real error. It is correct for 0 to 99 999 (compound words written together, "sata" and "tuhat" for 100 and 1 000, partitive "sataa" and "tuhatta" above that).
5. Edit `index.html` in place; do not add a bundler, framework or npm build.
6. Speech must keep working offline through Android's engine.

## Ideas for later (only if asked)

- A spoken-clock mode ("puoli kolme", "varttia yli kaksi").
- Phone numbers and dates.
- A history of missed items to practise again.
- A release build signed with the owner's own key.
