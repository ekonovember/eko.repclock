<p align="center">
  <img src="icon/preview.png" width="128" alt="RepClock icon">
</p>

<h1 align="center">eko.repclock</h1>

<p align="center">
  <a href="https://github.com/ekonovember/eko.repclock/actions/workflows/build.yml"><img src="https://github.com/ekonovember/eko.repclock/actions/workflows/build.yml/badge.svg" alt="build"></a>
  <a href="https://github.com/ekonovember/eko.repclock/releases/latest"><img src="https://img.shields.io/github/v/release/ekonovember/eko.repclock" alt="latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ekonovember/eko.repclock" alt="MIT licence"></a>
</p>

<p align="center">
  A one-screen Android app for calisthenics sessions: a <b>set counter</b> and a <b>rest stopwatch</b>,<br>
  readable from across the room. Shown on the phone as <b>RepClock</b>.
</p>

<p align="center">
  <img src="docs/screenshot.png" width="270" alt="RepClock: set counter at 3, stopwatch at 00:17 with the minute bar a quarter of the way round">
</p>

## Features

- **Set counter (top half, labelled `SETS`)** — big white number; tap = +1 (starts at 0), `RESET` → 0.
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
./build.sh            # → build/eko.repclock.apk
./build.sh install    # build, adb install -r, launch on the connected phone
```

Signing (first match wins): `KEYSTORE` + `KS_PASS` + `KEY_ALIAS` from the environment (CI),
then `~/.config/eko.repclock/signing.env` (the release key on the maintainer's laptop),
then `~/.android/debug.keystore`. A debug-signed APK does **not** install over the release build.
javac runs with `-Xlint:all -Werror`, so any compiler warning fails the build.

> d8 from `build-tools;34.0.0` crashes on classes compiled by javac 21; the script uses the d8
> from `cmdline-tools/latest`, which works.

## Project layout

| Path | What |
|---|---|
| `src/pl/eko/repclock/MainActivity.java` | The whole app (views are built in code, no layouts) |
| `AndroidManifest.xml` | Package `pl.eko.repclock`, `versionCode` / `versionName` |
| `res/` | Launcher icons (generated) and colours |
| `docs/screenshot.png` | README screenshot (OnePlus 8 Pro, status and navigation bars cropped) |
| `icon/make_icon.py` | Icon generator (Pillow, Noto Sans Black) → `res/mipmap-*`, `icon/preview.png` |
| `build.sh` | Build / install script |
| `release-cert.sha256` | SHA-256 of the release signing certificate (public); CI refuses to publish anything else |

The application id `pl.eko.repclock` and the signing key must never change: Android installs an
update only over an app with the same id **and** the same signing certificate.

## Development

- `main` is always buildable; work on a branch and open a PR. CI (`.github/workflows/build.yml`)
  builds the APK on every push and PR and uploads it as an artifact (debug-signed).
- Commit messages: imperative, short subject (`Add lap button`, `Fix reset while running`).
- Every user-visible change gets a line in [CHANGELOG.md](CHANGELOG.md) under *Unreleased*.
- Dependabot opens monthly PRs for GitHub Actions versions.

### Releasing

Releases are built, signed and published by CI from a tag:

1. Bump `android:versionCode` (+1) and `android:versionName` in `AndroidManifest.xml`.
2. Move the *Unreleased* entries in `CHANGELOG.md` to a new `## [X.Y] - YYYY-MM-DD` section.
3. Commit, then tag and push:
   ```bash
   git commit -am "Release vX.Y" && git tag -a vX.Y -m "vX.Y" && git push --follow-tags
   ```
4. CI checks tag = `versionName` and that the changelog has the section, signs with the release key
   (repository secrets `RELEASE_KEYSTORE_B64`, `RELEASE_KEYSTORE_PASSWORD`, `RELEASE_KEY_ALIAS`),
   verifies the certificate against `release-cert.sha256`, and creates the GitHub release with
   `eko.repclock-vX.Y.apk` and the changelog section as notes.
5. On the phone: download the APK from the release and install it (it updates in place).

### Signing key

The release keystore is `~/.config/eko.repclock/release.jks`, password in `signing.env` next to it
(both `chmod 600`, never committed). Keep an offline copy of both: **losing the key means no more
updates** — the next build would need a new application id and a fresh install.

## License

[MIT](LICENSE) © 2026 Maciej Welchar
