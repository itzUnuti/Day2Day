<p align="center"><img src="docs/icon.png" width="96" alt="Day2Day icon"></p>

<h1 align="center">Day2Day</h1>

<p align="center">A private Android journal to track your approaches, day after day.<br>Everything stays on the phone: the app has no Internet access.</p>

<p align="center">
  <img src="docs/journal.png" width="240" alt="Journal">
  <img src="docs/goals.png" width="240" alt="Goals">
  <img src="docs/settings.png" width="240" alt="Settings">
</p>

## Features

### Journal

- Calendar coloured by activity: the more approaches, the brighter.
- Monthly stats and a daily **Streak**.

<p align="center"><img src="docs/streak.png" width="590" alt="Streak tiers"></p>

### Approaches

- Four results: Instant date, Success, Good open, Rejection.
- Contact, first date and notes.
- Audio debrief: import or record, then play or export.

<p align="center"><img src="docs/approach.png" width="300" alt="Approach with audio debrief"></p>

### Goals

- Number goals tracked from the journal.
- Checklist and free notes.

### Settings

- Colour themes, square or round days, fonts.
- English, French or Spanish.
- JSON backup.

<p align="center"><img src="docs/themes.png" alt="The four colour themes"></p>

## Project layout

| Path | Contents |
|---|---|
| `assets/index.html` | The whole interface (HTML, CSS, JavaScript) |
| `assets/fonts/` | Bundled fonts (SIL Open Font License, via Fontsource) |
| `src/fr/day2day/journal/MainActivity.java` | WebView and native bridge: data file, microphone, audio playback, import and export |
| `res/` | Icon (adaptive and legacy) and Android theme |
| `tools/make_icon.py` | Generates the icons in `res/` (`pip install cairocffi`) |
| `docs/` | Images for this README |
| `build.sh` | Builds and signs the APK without Gradle |

## Build

On Debian or Ubuntu:

```sh
sudo apt install default-jdk aapt apksigner zipalign dalvik-exchange android-sdk-platform-23
./build.sh
```

The signed APK is written to `build/Day2Day.apk`. It needs Android 7.0 or later.

## Signing

`build.sh` signs with `release.keystore`, which it creates on the first build if it is missing. Set the password with the `KEYSTORE_PASS` environment variable.

**Keep this file safe and never publish it.** Android only installs an update over the previous version if both are signed with the same key. With a new key you have to uninstall the app first, which erases its data, so export a backup before.

## Data and privacy

- Approaches, goals, notes and settings are stored in `data.json`, in the app's private storage.
- Audio debriefs are `debrief_*` files in the same folder.
- The app requests no Internet permission, and screenshots of it are blocked.
- The JSON export contains everything except the audio files.
