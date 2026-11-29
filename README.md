<p align="center">
  <img src="icon/preview.png" width="128" alt="RepClock icon">
</p>

<h1 align="center">RepClock</h1>

<p align="center">
  <a href="https://github.com/ekonovember/eko.repclock/actions/workflows/build.yml"><img src="https://github.com/ekonovember/eko.repclock/actions/workflows/build.yml/badge.svg" alt="build"></a>
  <a href="https://github.com/ekonovember/eko.repclock/releases/latest"><img src="https://img.shields.io/github/v/release/ekonovember/eko.repclock" alt="latest release"></a>
  <a href="LICENSE"><img src="https://img.shields.io/github/license/ekonovember/eko.repclock" alt="MIT licence"></a>
</p>

<p align="center">
  <b>A set counter and a rest timer on one screen — big enough to read from the floor.</b><br>
  For calisthenics, strength training, or anything where you count sets and time the breaks.
</p>

<p align="center">
  <img src="docs/screenshot.png" width="270" alt="RepClock: set counter at 3, stopwatch at 00:17 with the minute bar a quarter of the way round">
</p>

## Why

During a workout you want two numbers: *which set am I on* and *how long have I been resting*.
Generic stopwatch apps have small digits, lap buttons and menus, and the screen goes dark
between sets. RepClock shows just those two numbers, huge, and keeps the screen on.

## How to use

1. Put the phone where you can see it from your training spot.
2. **Finished a set? Tap the top half** — the set count goes up by one.
3. **Tap the timer** to start your rest. A red bar runs round the timer once per minute,
   so you can judge the break at a glance without reading the digits.
4. Tap the timer again to stop it, or press its **RESET** to start the next rest from zero
   (if it is running, it keeps running from zero).
5. **RESET** under the counter starts a new exercise from 0.

The **ON / OFF** button in the corner keeps the screen awake (ON) or lets it sleep normally (OFF).

Close the app or lock the phone whenever you like — the set count and the timer are still
there when you come back, and the timer keeps counting in the meantime.

## Install

1. On your Android phone, open the [latest release](https://github.com/ekonovember/eko.repclock/releases/latest)
   and download **`eko.repclock-vX.Y.apk`**.
2. Open the downloaded file. Android will ask you to allow installing apps from your browser
   or file manager — allow it for this install.
3. Open **RepClock** from your app list.

New versions install over the old one; your phone keeps the app's state.

Requirements: Android 8.0 or newer. The app asks for **no permissions**, has **no internet
access**, no ads and no tracking.

<details>
<summary>Verify the download (optional)</summary>

Every release is built and signed by GitHub Actions from the tagged source. The signing
certificate's SHA-256 is:

```
ba84e9f1da4baba0a7cce28b2ce98145d3effc00534e16e27c9564c30075f777
```

Check it with `apksigner verify --print-certs eko.repclock-vX.Y.apk` from the Android SDK.
</details>

## Feedback

Found a bug or have an idea? [Open an issue](https://github.com/ekonovember/eko.repclock/issues).
Want to build it yourself or send a change? See [CONTRIBUTING.md](CONTRIBUTING.md).
What changed in each version: [CHANGELOG.md](CHANGELOG.md).

## License

[MIT](LICENSE) © 2026 Maciej Welchar
