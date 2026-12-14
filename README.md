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

- A calendar coloured by the number of approaches each day. The brightest colour is 5 approaches, or the month's best day if higher.
- Monthly stats: number of approaches, success rate and good-open rate.
- A **Streak** of consecutive days, whose flame changes colour at each tier. It dims while today has no approach yet.

<p align="center"><img src="docs/streak.png" width="590" alt="Streak tiers"></p>

### Approaches

Each approach has a result, a date and notes. A successful one also stores a first name, a number or Instagram handle and a first date.

| Result | Counts as |
|---|---|
| Instant date | instant date, success and good open |
| Success | success and good open |
| Good open | good open |
| Rejection | approach only |

**Audio debrief**: import an audio file or record one with the microphone, then play it, seek through it or export it. Deleting a debrief asks for confirmation.

<p align="center"><img src="docs/approach.png" width="300" alt="Approach with audio debrief"></p>

### Goals

- **Number goals** tracked automatically from the journal, per day, week or month (for example *10 approaches this week* or *2 successes this week*).
- A **checklist** of things to work on.
- Free **notes**.

### Settings

- 4 colour themes, square or round calendar days.
- Heading font (Manrope, Inter, Sora, Playfair, Cinzel) and text font (Manrope, Inter, Sora).
- Language: English (default), French or Spanish.
- Backup: export and import everything as JSON (audio files excluded).

<p align="center"><img src="docs/themes.png" alt="The four colour themes"></p>

Swipe left or right to move between the three tabs.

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
