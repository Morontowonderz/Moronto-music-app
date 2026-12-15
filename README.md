# Moronto Music (Mornica)

[![Android CI](https://github.com/Morontowonderz/Moronto-music-app/actions/workflows/android-ci.yml/badge.svg?branch=main)](https://github.com/Morontowonderz/Moronto-music-app/actions/workflows/android-ci.yml)

**Mornica** is an offline-first, local music player for Android. It plays audio files you choose on your own phone. It has no account, no sign-in and no ads, and the release build does not request the `INTERNET` permission.

> **Status: internal testing.** There is no store release yet. Builds are for the project team and named testers.

## What it does

- **Guest / local mode.** The app works with no account. Your library is stored on the device.
- **Import with the system file picker (SAF).** You choose files with Android's picker; the app keeps a read permission for each file and never copies or uploads your audio. If Android later drops a permission, the track stays in your library marked *Needs re-import*.
- **Background playback.** Media3 `MediaSessionService` with a foreground media notification, media-session transport controls, and audio-focus handling.
- **Equal-power crossfade.** Two-deck playback with a 0–12 s crossfade, optional fade on manual skip, and a gapless option.
- **10-band equalizer and presets.** Afrobeats Bass, Afrobeats Punch, Amapiano Log Drum, Gospel, Highlife and Flat, with bass boost, spatial widening and preamp.
- **Sleep timer.** 15, 30, 45 and 60 minutes, or end of track (plus a 1-minute option in debug builds).
- **Library tools.** Multiple resumable queues, playlists, favourites, search and sorting, tag editing, and synced lyrics.
- **Languages.** The language selector includes English, Naija Pidgin, Yorùbá, Igbo and Hausa.
- **Accessibility.** Labelled controls, semantic roles and 48 dp touch targets are being worked through; a full TalkBack review is still pending.

Features that are not built yet are shown as *Coming soon* in the app and are not part of this build (for example Pro and supporter options). No payments are taken in the app.

## Privacy

The app stores your library, queues and settings on your phone only. See the in-app policy: [`app/src/main/assets/privacy_policy.md`](app/src/main/assets/privacy_policy.md). The hosted copy (published from [`site/`](site/) once the owner enables GitHub Pages) will be at <https://morontowonderz.github.io/Moronto-music-app/privacy-policy.html>.

## Build

Requirements: **JDK 21** and the Android SDK (compile and target SDK 36, min SDK 26). The Gradle wrapper (9.3.1) is included.

```bash
export JAVA_HOME=/path/to/jdk-21
export ANDROID_HOME=/path/to/android-sdk   # or set sdk.dir in local.properties (not committed)

./gradlew assembleDebug testDebugUnitTest lintDebug   # build, unit tests, lint
./gradlew assembleRelease                              # unsigned release build (R8)
```

The debug APK is written to `app/build/outputs/apk/debug/`. Release signing is optional: put a `keystore.properties` (gitignored; keys `storeFile`, `storePassword`, `keyAlias`, `keyPassword`) in the repo root, or set `MORNICA_KEYSTORE_PATH`, `MORNICA_KEYSTORE_PASSWORD`, `MORNICA_KEY_ALIAS` and `MORNICA_KEY_PASSWORD`. Without them the release build is unsigned. No keystore or signing secret is committed. `./gradlew bundleRelease` builds the Play bundle.

CI (GitHub Actions, [`android-ci.yml`](.github/workflows/android-ci.yml)) runs the build, unit tests and lint, builds an unsigned release, and **fails if the merged release manifest requests `INTERNET`**.

## Project structure

| Path | Contents |
| --- | --- |
| `app/src/main/java/com/shadowspark/morontomornica/playback/` | Media3 session service, two-deck player, audio focus, sleep timer, playback policies |
| `app/src/main/java/com/shadowspark/morontomornica/domain/` | View model, engine logic, SAF grant policy, logging |
| `app/src/main/java/com/shadowspark/morontomornica/ui/` | Jetpack Compose screens, theme, onboarding |
| `app/src/main/java/com/shadowspark/morontomornica/model/`, `i18n/` | Data models and UI strings |
| `app/src/test/` | JVM unit tests |
| `.github/` | CI workflow, issue and pull-request templates, code owners |
| `docs/` | Project notes and planning documents (historical; the code is the source of truth) |
| `src/`, `server.ts`, `index.html` | Web prototype (see below) |

## Web prototype

The repository also contains an earlier React / TypeScript / Vite prototype of the player (`src/`, `server.ts`). It is kept for reference and is **not** the Android app and not part of the Android build. To run it: `npm install && npm run dev`.

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md). Do not open public issues for security problems.

Open items before a public release are listed in [docs/RELEASE-BLOCKERS.md](docs/RELEASE-BLOCKERS.md).

## License

See [LICENSE](LICENSE).
