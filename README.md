# kali-timer

[![build](https://github.com/ekonovember/kali-timer/actions/workflows/build.yml/badge.svg)](https://github.com/ekonovember/kali-timer/actions/workflows/build.yml)

A one-screen Android app for calisthenics sessions: a **set counter** and a **rest stopwatch**,
readable from across the room. Shown on the phone as **Seria**.

<img src="icon/preview.png" width="128" alt="App icon">

## Features

- **Set counter (top half)** — big yellow number; tap = +1 (starts at 0), `RESET` → 0.
- **Stopwatch (bottom half)** — `mm:ss` (`h:mm:ss` after an hour); tap the panel = start/stop.
  A red bar travels around the panel border once per minute. `RESET` always goes back to zero;
  if the stopwatch is running it keeps counting from 0 (no laps).
- **Screen-on toggle (top-left, `ON`/`OFF`)** — keeps the display awake (`FLAG_KEEP_SCREEN_ON`).
  Resets to `ON` on every app start.
- State (set count, stopwatch) survives closing the app; the stopwatch runs on the system clock,
  so it keeps time in the background.
- Black background, muted red accents, orange digits while the stopwatch runs. Portrait only.

Requires Android 8.0 (API 26) or newer; targets API 34. No permissions, no network, no dependencies.

## Build

No Gradle — `build.sh` calls the SDK tools directly (aapt2 → javac → d8 → zipalign → apksigner).

Requirements: JDK 17+ and an Android SDK with `platforms;android-34`, `build-tools;34.0.0`
and `cmdline-tools;latest`. The SDK is taken from `$ANDROID_SDK_ROOT`, then `$ANDROID_HOME`,
then `~/Android/Sdk`.

```bash
./build.sh            # → build/kali-timer.apk
./build.sh install    # build, adb install -r, launch on the connected phone
```

The APK is signed with `~/.android/debug.keystore` (override with `KEYSTORE=…`), created if missing.
javac runs with `-Xlint:all -Werror`, so any compiler warning fails the build.

> d8 from `build-tools;34.0.0` crashes on classes compiled by javac 21; the script uses the d8
> from `cmdline-tools/latest`, which works.

## Project layout

| Path | What |
|---|---|
| `src/pl/eko/licznik/MainActivity.java` | The whole app (views are built in code, no layouts) |
| `AndroidManifest.xml` | Package `pl.eko.licznik`, `versionCode` / `versionName` |
| `res/` | Launcher icons (generated) and colours |
| `icon/make_icon.py` | Icon generator (Pillow, Noto Sans Black) → `res/mipmap-*`, `icon/preview.png` |
| `build.sh` | Build / install script |

The package name stays `pl.eko.licznik` (the app's original name) so updates install over the
existing app on the phone. Changing it would mean a fresh install and lost state.

## Development

- `main` is always buildable; work on a branch and open a PR. CI (`.github/workflows/build.yml`)
  builds the APK on every push and PR and uploads it as an artifact.
- Commit messages: imperative, short subject (`Add lap button`, `Fix reset while running`).
- Every user-visible change gets a line in [CHANGELOG.md](CHANGELOG.md) under *Unreleased*.

### Releasing

1. Bump `android:versionCode` (+1) and `android:versionName` in `AndroidManifest.xml`.
2. Move the *Unreleased* entries in `CHANGELOG.md` under the new version with today's date.
3. Build locally and install: `./build.sh install`.
4. Commit, tag and publish:
   ```bash
   git commit -am "Release vX.Y" && git tag vX.Y && git push --follow-tags
   gh release create vX.Y build/kali-timer.apk --notes-from-tag   # or --notes "…"
   ```
   CI checks that the tag matches `versionName`.

Release APKs are built **locally**, signed with the same key as the app on the phone. The CI
artifact is signed with a throwaway debug key, so it will not install over the existing app.
