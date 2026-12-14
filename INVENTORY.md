# Moronto Music / Mornica — Phase 0 Inventory

**Audit date:** 2026-12-14
**State:** Source inventory accepted with conditions on 2026-12-14. Local Android build toolchain is established and active documentation is reconciled. Equal-power crossfade and the local MediaSession service skeleton are implemented and build-verified; emulator playback verification remains blocked.

## Checkout and working-tree identity

| Item | Evidence |
| --- | --- |
| Repository | `Morontowonderz/Moronto-music-app` |
| Branch / HEAD | `main` / `bdc2b5c7be4941d7802683a2a4b3ca1acfad205a` |
| Upstream | `origin/main`; checkout reports `main...origin/main` |
| Worktrees | One worktree, repository root |
| Dirty state before this inventory | Existing staged and unstaged web-prototype changes listed below; preserved |

Pre-existing dirty paths at audit start:

```text
 M .agents/skills/moronto-music-web/SKILL.md
A  firebase.json
 M src/App.tsx
M  src/components/AuthGateScreen.tsx
 M src/components/MusicoletHeader.tsx
 M src/components/MusicoletModals.tsx
 M src/components/MusicoletPlayer.tsx
 M src/domain/musicoletStore.ts
 M src/domain/webAudioPlayer.ts
 M src/index.css
?? src/domain/webAudioPlayer.test.ts
```

These are not Phase 0 changes. In particular, the React equal-power crossfade changes are in the dirty web tree, not evidence that native Android uses equal-power fading.

## Project shape

- **Native Android:** Kotlin, Jetpack Compose and Media3 are present under `app/`. The current Android identity is `com.shadowspark.morontomornica`, `minSdk 26`, `targetSdk 36`, `versionCode 2`, `versionName 1.0.1-musicolet` (`app/build.gradle.kts`).
- **Web prototype:** The root README/package scripts describe a separate React/TypeScript/Vite application, with Express and Firebase integration. It is not the native Android shell.
- **Documentation drift:** `README.md` emphasizes the web prototype while `AGENTS.md` and the newer Mornica Nigeria-first specification govern native Android. Product, privacy, Play declaration, and decision docs have since been reconciled to the accepted external-only direction. Older handoffs and execution evidence remain explicitly historical; they do not establish what is in this `main` checkout.

## Feature inventory — current Android source

“Source present” means code was found in this checkout; it does not mean the feature was built or device-tested during this audit.

| Area | Status | Evidence and gap |
| --- | --- | --- |
| Local audio import and playback | **PARTIAL — source present** | Compose uses `OpenMultipleDocuments`; selected URIs are passed to `MusicoletViewModel`, metadata is read, and ExoPlayer loads local URIs (`ui/MornicaApp.kt:151`; `domain/MusicoletViewModel.kt:913–920, 1336–1416`). Imports use persisted URI permissions and SharedPreferences JSON. No device scan or format-by-format playback proof was run. |
| Library browser | **SOURCE PRESENT** | Six primary views are defined: Tracks, Queues, Playlists, Folders, Albums and Artists (`model/MusicoletModels.kt:5–12`). Sort options include title, artist, album, duration and year. Other utility tabs also exist. |
| Resumable queues | **SOURCE PRESENT** | `MAX_QUEUES = 20` and queue add/limit logic exist (`model/MusicoletModels.kt:365`; `domain/MusicoletEngine.kt:157–161`). Queue IDs, track IDs, current track and position are persisted in SharedPreferences (`domain/MusicoletViewModel.kt:1418+`). Only three default queues are seeded. Runtime resume behavior was not tested here. |
| Equalizer | **PARTIAL** | Native source exposes a 10-band EQ and device audio effects; the supplied vision asks for a 5-band EQ. Five named presets are described in the UI, but output/device behavior is unverified. |
| Crossfade | **IMPLEMENTED; UNIT-VERIFIED; DEVICE-UNVERIFIED** | The existing two ExoPlayer decks use cosine/sine equal-power gains over the configured 0–12 second overlap (`domain/MusicoletEngine.kt`, `domain/MusicoletViewModel.kt`). Pure JVM tests cover endpoints, clamping, and constant combined power. |
| Tags, lyrics, playback controls and themes | **SOURCE PRESENT; unverified** | Tag overrides, LRC parsing/editing, sleep timer, playback speed, shuffle, repeat and four studio themes are represented in app/model code. No interaction audit was run in this checkout. |
| Background playback, notification and lock-screen controls | **SERVICE SKELETON PRESENT; DEVICE-UNVERIFIED** | `playback/MornicaPlaybackService.kt` exposes the active local ExoPlayer deck through Media3 `MediaSessionService`; `MornicaPlaybackDecks` shares the existing two decks and switches the session player when the active deck changes. Track title/artist/album metadata and standard play/pause commands are available; remote controllers cannot replace media items. Manifest declares the media-playback foreground-service type and permissions. No emulator playback proof was possible. |
| Licensed streaming and authorized downloads | **MISSING on this checkout** | No catalog, entitlement/territory/expiry model, `LicensedCatalogRights`, download manager/service, or licensed source type was found under `app/src`. `TrackSourceType` has only `BUNDLED` and `DEVICE` (`model/MusicoletModels.kt:36–39`). The manifest has no Internet permission. Draft PR branches are not current-main implementation evidence. |
| Rights provenance of bundled audio | **UNKNOWN / BLOCKING FOR RELEASE** | `app/src/main/res/raw/mornica_afrobeats_demo.wav` exists and bundled tracks use `TrackSourceType.BUNDLED`; the current track model carries no license reference, territory, expiry or entitlement metadata. This inventory does not infer a license. |
| Account and sync | **PARTIAL across products** | Firebase Auth/Firestore code belongs to the web prototype. No native Android optional-auth or sync flow was found in the current Android source. |
| Local contact forms | **SOURCE PRESENT; privacy behavior needs review** | Android persists sponsor name/email/tier/billing/amount/note and Blog/Live/Pro waitlist email fields in SharedPreferences (`domain/MusicoletViewModel.kt:635–715, 1565+`). No remote submission endpoint was found. Waitlist UI says “subscribed,” but source only stores locally; this is not a real email subscription. |
| Design system | **PARTIAL** | The Emerald Console Android palette matches the supplied core hex tokens, and four themes exist (`ui/MornicaTheme.kt`). Typography does not set Plus Jakarta Sans, and UI icons use Compose Material icons rather than Lucide. Visual/accessibility review was not performed. |
| Tests and CI | **LIMITED** | Current Android test source contains one JVM test file with 11 `@Test` cases; all 11 pass. No `app/src/androidTest` tree or `.github/workflows` files were found, so connected playback instrumentation remains unavailable. |

## YouTube / unauthorized-source audit

**VERIFIED for current app source:** a case-insensitive search for `youtube.com`, `youtu.be`, `googlevideo.com`, YouTube, IFrame, WebView and YouTube downloader references returned no matches under `app/src` or `src`. No active YouTube player, embed, stream extraction or download route was found in those runtime trees.

**Current policy:** active product, privacy, Play declaration, and ADR documents now specify external-only discovery and no YouTube playback or media routing. Older sprint/handoff records retain historical embed references but are marked archived/superseded. The precise conclusion is: **no unauthorized YouTube runtime path found in current app source; remaining mentions are historical or explicit prohibitions.**

## GitHub context reviewed

- Open issues **#7**, **#8** and **#16** cover execution/workflow, licensed streaming and offline readiness, and design/release readiness respectively.
- Draft PRs **#5**, **#9**, **#10**, **#14**, **#15** and **#17** describe work on other candidate branches. In particular, PRs #14/#17 make catalog, download and device-verification claims for their branch; those claims are not present or independently verified in this `main` checkout.
- Older state/log entries that claim MediaSession, catalog downloads, offline playback or a 73-test suite refer to other commits/branches. Current source evidence and the checkout SHA above take precedence for this inventory.

## Build and device environment

| Check | Result |
| --- | --- |
| Java | **PASS** — Temurin 21.0.13.1+2 at `~/.cache/mornica-android/jdks/jdk-21.0.13.1+2` |
| System Gradle | Not required; the project wrapper is used |
| Gradle wrapper | **PASS** — Gradle 9.3.1; official distribution SHA-256 pinned in `gradle-wrapper.properties`; `gradlew` is executable (mode `100755`) |
| Android SDK | **PASS** — API 36, Build Tools 36.0.0, Platform Tools 37.0.3, Emulator 37.3.10, Google APIs x86_64 image; ignored `local.properties` points to the local SDK |
| Emulator | **BLOCKED** — `mornica_loop2` AVD was created, but emulator startup exited 139 under both `swiftshader_indirect` and `swiftshader` with audio disabled; ADB had no connected device |
| Unit tests | **PASS** — `:app:testDebugUnitTest`, 11 tests / 0 failures |
| Lint | **PASS** — `:app:lintDebug`, 0 errors / 44 warnings |
| Debug APK | **PASS** — `:app:assembleDebug`; `app/build/outputs/apk/debug/app-debug.apk`, SHA-256 `82a9ed4d12bb735e02d030d0f27d8012fe8564df9559e5b26ba9bdd636a8d02b` |
| Instrumented playback | **BLOCKED / NOT VERIFIED** — required connected test could not resolve the Android test host artifact because `dl.google.com` DNS lookup failed; this checkout also has no Android instrumentation test source or `LicensedCatalogPlaybackInstrumentedTest` class |

Toolchain downloads and Gradle caches are local to the user account; no application dependency manifests changed. No branch/worktree operations, signing changes, release, deployment or Play Console action were performed.

## Phase 0 gate

- **Inventory deliverable:** complete and accepted with conditions.
- **Runtime YouTube source scan:** pass; no matching path found under current app source.
- **Active documentation reconciliation:** complete; historical branch records are labeled as such.
- **Android build baseline:** pass — 11 unit tests, lint and debug APK assembly completed successfully with the local toolchain.
- **Emulator/playback verification:** blocked — emulator exits 139; connected instrumentation is also blocked by Google Maven DNS failure and no matching test source.
- **Equal-power crossfade:** implemented and unit-verified; runtime loudness behavior remains device-unverified.
- **MediaSession service:** manifest and service skeleton build; background/lock-screen behavior remains device-unverified.
- **Rights gate:** catalog/download implementation remains prohibited until a default-deny rights scaffold is implemented and tested.

Bundled audio provenance remains unknown and must be resolved before release. Catalog and download implementation remains prohibited until a default-deny rights scaffold is implemented and tested.
