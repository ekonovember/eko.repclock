# Contributing

Thanks for taking a look. RepClock is deliberately small: one screen, no permissions, no
dependencies. Changes that keep it that way are the easiest to accept.

## Build from source

No Gradle — [`build.sh`](build.sh) calls the Android SDK tools directly
(aapt2 → javac → d8 → zipalign → apksigner).

You need JDK 17+ and an Android SDK with `platforms;android-34`, `build-tools;34.0.0` and
`cmdline-tools;latest`. The SDK is found via `$ANDROID_SDK_ROOT`, then `$ANDROID_HOME`, then
`~/Android/Sdk`.

```bash
./build.sh            # → build/eko.repclock.apk
./build.sh install    # build, install on the phone connected over adb, and launch it
```

Your build is signed with your local debug key, so it cannot update the released app (Android
only updates an app signed with the same key). If you have the released app installed,
uninstall it first.

javac runs with `-Xlint:all -Werror` — any compiler warning fails the build.

> d8 from `build-tools;34.0.0` crashes on classes compiled by javac 21, so the script uses the
> d8 from `cmdline-tools/latest`.

## Project layout

| Path | What |
|---|---|
| `src/pl/eko/repclock/MainActivity.java` | The whole app; views are built in code, no XML layouts |
| `AndroidManifest.xml` | Application id `pl.eko.repclock`, `versionCode` / `versionName` |
| `res/` | Launcher icons (generated) and colours |
| `icon/make_icon.py` | Icon generator (Pillow, Noto Sans Black) → `res/mipmap-*`, `icon/preview.png` |
| `docs/screenshot.png` | README screenshot |
| `build.sh` | Build / install script |
| `release-cert.sha256` | SHA-256 of the release signing certificate; CI refuses to publish anything else |

## Making a change

1. Fork, create a branch, make the change.
2. Make sure `./build.sh` passes with no warnings.
3. Add a line to [CHANGELOG.md](CHANGELOG.md) under *Unreleased* if users will notice the change.
4. Open a pull request. CI builds the APK and attaches it to the run, so the change can be tried
   on a phone.

Commit messages: short, imperative subject (`Add lap button`, `Fix reset while running`).

Releases are made by the maintainer — see [docs/RELEASING.md](docs/RELEASING.md).
