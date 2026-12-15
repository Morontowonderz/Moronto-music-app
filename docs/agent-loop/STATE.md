> **Current scope:** offline-first local playback (SAF import, Media3, crossfade, EQ, sleep timer, guest mode). Catalog/download/streaming direction is abandoned; documents below kept for history only.
>
> **ARCHIVED:** do not follow the catalog, download, streaming or external-discovery instructions in this file. The YouTube / WebView / scraper prohibitions still apply.

# Mornica — Agent State (persistent working memory)

Maintained by agents across sessions. **Update after every verified change.** If you cannot see
proof (branch, SHA, passing command output), mark it stale — a note is not evidence.

## Phase 0 — current checkout audit (2026-12-14)
- Current checkout observed: `main`, HEAD `bdc2b5c7be4941d7802683a2a4b3ca1acfad205a`, tracking `origin/main`.
- Source inventory: root `INVENTORY.md`. Current Android source contains local playback/import and UI/queue features, an equal-power two-deck crossfade, and a local MediaSession foreground-service skeleton; no licensed catalog/rights/download path is present.
- YouTube source scan: no matching runtime references under `app/src` or `src`; active product/privacy/store documents are reconciled to external-only discovery, and historical embed instructions are marked superseded.
- Local toolchain: Temurin JDK 21.0.13.1+2, checksum-pinned Gradle 9.3.1 wrapper, Android API 36 / Build Tools 36.0.0 / Emulator 37.3.10 installed under `~/.cache/mornica-android`.
- Build verification: `:app:testDebugUnitTest` **PASS (11/11)**; `:app:lintDebug` **PASS (0 errors, 44 warnings)**; `:app:assembleDebug` **PASS**, APK SHA-256 `82a9ed4d12bb735e02d030d0f27d8012fe8564df9559e5b26ba9bdd636a8d02b`.
- Device verification: **BLOCKED**. The `mornica_loop2` API 36 AVD exits 139 with two software-rendering configurations. The requested connected playback test is blocked by DNS resolution for an Android test artifact; current `app` has no instrumentation test source or matching test class.
- Inventory accepted with conditions. Crossfade and the service skeleton are build-verified, but neither has device playback evidence. The older state below records a different commit/branch and must be treated as historical, not as evidence for this checkout.

## Active loop
Phase 0 inventory was accepted with conditions on 2026-12-14. Local build-toolchain and documentation
reconciliation are complete; equal-power crossfade and the local MediaSession service skeleton are
implemented, and JVM tests, lint, and APK assembly pass. Emulator playback verification remains
blocked as recorded above. Licensed-catalog and download implementation is blocked until
`LicensedCatalogRights` exists and its fail-closed behavior is tested.
Authoritative target docs: `docs/PRODUCT_SPEC.md` and
`docs/agent-loop/MORNICA_NIGERIA_FIRST_STREAMING_OFFLINE_SPEC.md`; current source evidence: root
`INVENTORY.md`.

## Historical state record (2026-11-08; branch-specific, not current-main evidence)
- `main` = `7c6ade8` — PRs #11, #12, #13 MERGED.
- Branch `agent/antigravity-mornica-ui-polish-20261108` — UI polish + download persistence + P0 offline
  readiness closure; PRs #17 (this branch, DRAFT) targeting the Loop-4 chain head
  `agent/mornica-loop4-catalog-ui-20261107`. HEAD after P0 closure recorded in the completion report.
- WORKING TREE RECORD: UI polish recovered & refined; offline persistence
  invariant corrected (download store saves snapshot ONLY upon COMPLETED; interrupted/incomplete downloads
  never surface as completed on restart); **73/73 unit tests + 0 lint errors + debug APK build re-verified
  live** (SHA `dad1b417…` after P0 closure; earlier runs SHA `3f22b58f…`/`90105a…` — all build-run-specific,
  not source-drift claims).
- **Loop 5 airplane-mode offline playback DEVICE-VERIFIED** (2026-11-08, this session): with Wi-Fi + mobile
  data disabled (`svc wifi/data disable`; `ping` → Network is unreachable), the previously-downloaded
  afrobeat demo track renders `1 track saved · ready offline` + `Ready offline`, plays to 18.2s+ `PLAYING(3)`
  with zero network errors in logcat (bytes from the local SimpleCache), streaming-only track stays
  `Streaming only`, and `ready offline` survives force-stop + full-offline relaunch. Evidence in
  `docs/EXECUTION_LOG.md` 2026-11-08 Loop-5 entry + `screenshots/loop5-offline-ready.png`.

## Verification ledger (as of 2026-11-08)
- [x] unit-verified: `:app:testDebugUnitTest` 73/73 — gate 7, playback 7, catalog-download 8,
      download-store 6, acceptance 12, accessibility 7, download-control 11, catalog-section 4,
      offline-readiness 8 (P0 closure).
- [x] build-verified: `:app:assembleDebug` produces debug APK (SHA-256 dad1b417c225836bff81df08db39e402338f29f3deacb94eef7f129a527eed23, P0-closure build; run-specific)
- [x] lint-verified: `:app:lintDebug` green (0 errors)
- [x] device-verified: screencaps pulled at 360dp (`screenshots/mornica_360dp.png`), 412dp (`screenshots/mornica_412dp.png`), & default density (`screenshots/mornica_ui_polish_device.png`); uiautomator tree dumped on API 37 x86_64 emulator showing Mornica brand header ("Mornica" / "Your music, your way"), "Ready to play" catalog section, Wi-Fi downloads toggle, and bottom navigation.
- [ ] unverified now: physical speaker audible sound (needs human listen); real physical airplane-mode hardware toggle; real licensed catalogue backend (present is demo fixtures); independent QA + release candidate (loop 6).

## Loop 4 interaction audit (2026-11-08, branch agent/mornica-loop4-as-inspect-20261107)
`./gradlew --no-daemon :app:testDebugUnitTest :app:lintDebug :app:assembleDebug` = BUILD SUCCESSFUL:
**56/56 unit tests** (added `LicensedCatalogSectionTest.streamOnlyTrackHidesDownloadControl`),
**0 lint errors** (35 warnings: GradleDependency/UseKtx/NewerVersion/UnusedResources/MonochromeIcon/
OldTargetApi/ObsoleteSdkInt), debug APK 20.4 MB.
Device (API 36/37 x86_64 emulator, `Medium_Phone`, 1080x2400@420 = ~411dp, headless, ADB-driven):
- [x] device-verified bottom nav: Explore Videos (external-YouTube cards, no embed), Creator Hub,
      My Music — all 3 reachable; evidence screenshots under `screenshots/audit-20261108/`.
- [x] device-verified library tabs ×5: Tracks/Queues/Albums/Artists/Folders switch content
      (Queue · Afrobeats Offline Queue / Album · Mornica Creator Sessions / Artist · Teniola Blaze /
      Folder · Mornica Demos).
- [x] device-verified Stream: banner "Streaming licensed demo…"; MediaSession logged PLAYING(3)
      progressing 0:00→0:21+ on the live SoundHelix source (audio focus + ExoPlayer Init).
- [x] device-verified persistent player: catalog playback now shows the mini player (my fix:
      bottom-bar shows when activeCatalogTrack != null) — "Demo Afrobeats Instrumental · 0:53 / 6:12".
- [x] device-verified Download: tap "Download for later" → banner "Download queued for offline" +
      CatalogDownloadService foreground service started + button → "Downloading…"/"Cancel".
- [x] device-verified Cancel: tap Cancel → banner "Download cancelled…" + CatalogDownloadService
      FGS stopped + button reverts to "Download for later".
- [x] device-verified streaming-only download control hidden: "Demo Streaming-Only Track" shows
      "Streaming only · offline not licensed" and NO download/cancel control (my fix).
- [x] device-verified Back: Creator Hub → My Music (app stays foreground); My Music home (sheet
      collapsed) → system default, foreground becomes launcher (app exits).
- [ ] OFFline REady runtime gap (DEVICE BLOCKED): a completed download does NOT flip the card to
      "Offline ready" / "downloaded · ready offline". Root cause: `MornicaRuntime.router` builds
      `PlaybackRouter` WITHOUT a `downloadStore` (ctor default null) and nothing observes
      DownloadManager completion to set `catalogDownloadStates[id]=COMPLETED`. So
      `offlinePlaybackAllowed` is always false at runtime and the UI stays "Downloading…" forever.
      The offline pipeline is proven by the Loop-3 instrumented tests, but the running app cannot
      surface "Offline ready". Needs: persist a real `DownloadStore` + observe
      `DownloadManager.Listener` completion → update router COMPLETED. NOT implemented (scope).


## Loop 4 implementation notes (important for the next worker)
- `LicensedCatalogSection` (ui/LicensedCatalogSection.kt) is mounted at the top of My Music. It renders
  as a plain **Column**, intentionally NOT a nested LazyColumn: a second scrollable breaks
  `MornicaAccessibilityTest` (its `performScrollToNode` assumes a single scrollable). If a real
  catalogue grows past ~10 rows, switch to a LazyColumn AND scope the accessibility test's scrollable.
- Wi-Fi-only: `router.setWifiOnlyDownloads(Boolean)` persists in state + calls
  `CatalogDownloadController.setWifiOnlyDownload`, which sets
  `DownloadManager.setRequirements(NETWORK_UNMETERED | NETWORK)`. Wired via `MornicaRuntime.wireCatalogDownloads`
  with `NETWORK` default (the Loop-3 note below says tighten to unmetered — it's now a user setting).
- Cancel: `router.cancelCatalogDownload(trackId)` → `CatalogDownloadController.cancelDownload(mediaId)`
  backed by the real `DownloadManager.removeDownload(...)`.
- Enablement: `MainActivity.onCreate` calls `MornicaRuntime.wireCatalogDownloads(appContext)` (idempotent),
  which attaches the gate-backed `CatalogDownloadManager` + a real download controller and sets
  `downloadServiceStarter` to start `CatalogDownloadService` via `buildAddDownloadIntent`.
- Demo catalogue is 2 tracks (afrobeat offlineAllowed + stream-only). `LicensedCatalogConfig.DEMO_TRUSTED_AUDIO_HOSTS`
  still `setOf("soundhelix.com")` — the only verified demo host (Google test bucket is 403).
- `@OptIn(UnstableApi::class)` has NO effect here (UnstableApi is a marker annotation, not @RequiresOptIn) —
  produces harmless compiler warnings; `UnsafeOptInUsageError` is disabled in app/build.gradle.kts.

## Loop 3 implementation notes (important for the next worker)
- Media3 1.5.x: download classes live in `androidx.media3.exoplayer.offline` (NOT `.download`).
- A standalone `DownloadManager` does NOT auto-run downloads — drive them through `CatalogDownloadService`
  (foreground `DownloadService`).
- `DownloadRequest` has no `setMediaId`; builder is `DownloadRequest.Builder(mediaId, Uri)`.
- Do NOT set `customCacheKey` on download requests — playback's CacheDataSource keys by URI, so both must
  share the URI key for offline reads.
- `DownloadStore` is a JSON store (no Room) — a deliberate, flagged deviation from the Loop-3 contract;
  switch to Room behind KSP only if a release candidate needs it.
