> **Current scope:** offline-first local playback (SAF import, Media3, crossfade, EQ, sleep timer, guest mode). Catalog/download/streaming direction is abandoned; documents below kept for history only.
>
> **ARCHIVED:** do not follow the catalog, download, streaming or external-discovery instructions in this file. The YouTube / WebView / scraper prohibitions still apply.

> **Supersession notice (2026-12-14):** Older embedded-YouTube playback requirements are historical and no longer authorized. The [Nigeria-first native spec](agent-loop/MORNICA_NIGERIA_FIRST_STREAMING_OFFLINE_SPEC.md) governs; YouTube is external discovery only.

# Google Play Declarations — Draft answers for the next release build

**Status:** Draft answers derived from source on branch `fix/onboarding-swipe` (14 Dec 2026). Re-check them against the exact signed release AAB before entering anything in Play Console. Older answers for versionCode 1/2 (builds that had INTERNET and catalog code) are stale and must be replaced, not reused.

## Build facts these answers depend on

- Package `com.shadowspark.morontomornica`, targetSdk 36, minSdk 26.
- Manifest permissions: `POST_NOTIFICATIONS`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` only. **No `INTERNET`**, no storage/media read permissions (import is the system file picker, per-file grants).
- `allowBackup="false"` plus data-extraction rules that exclude all data from cloud backup and device transfer.
- No ads SDK, analytics, crash reporting, Firebase, billing or account code in the Android app. Pro is shown as "Coming soon" and cannot be bought or unlocked.
- No bundled third-party audio: the demo track and demo audio were removed; the library starts empty.

## Data safety

| Question | Answer |
| --- | --- |
| Does your app collect or share any of the required user data types? | **No.** The app has no network access; nothing is transmitted off the device. |
| Is all user data encrypted in transit? | Not applicable (no data is transmitted). |
| Do you provide a way for users to request that their data is deleted? | Data stays on the device. Users delete it by removing tracks in the app, clearing app storage in Android Settings, or uninstalling. |
| Data stored only on the device (not "collected" under Play's definition) | Imported file links and tags, queues/playlists/favourites, settings, and optional sponsor-pledge / notify-me form entries (name, email, note) typed by the user. |
| Ads | **No ads.** |
| Account creation | None. |

## Foreground service declaration (mediaPlayback)

- **Foreground service type:** `mediaPlayback` (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`).
- **Declaration text (draft):** "Moronto Music is an offline music player. When the user starts playing their own audio files, a Media3 MediaSessionService runs as a foreground service of type mediaPlayback so playback continues with the screen off or the app in the background. The service shows a persistent media notification with play/pause, next and previous controls, and also serves lock-screen and Bluetooth controls. It stops when playback is stopped and the app is swiped away. The service is only started by the user pressing play."
- **User impact if deferred or interrupted:** music would stop when the screen turns off or the user leaves the app.
- **Demo video:** still to record (owner action): start a track, lock the screen, show the notification and lock-screen controls, skip a track.

## Other Play Console areas

| Area | Status |
| --- | --- |
| Privacy policy | Text final in `docs/PRIVACY_POLICY.md` and readable offline in the app (Privacy tab). **Still needs a public URL** for the store listing (hosting is owner-only) and owner/legal sign-off on the developer name and contact address. |
| Content rating (IARC) | Not done. Expected low rating: user-supplied audio, no user-to-user features, no purchases. |
| Target audience | Not decided (owner). |
| App access | No login; all features available without credentials. |
| Store listing assets | 512×512 icon and 1024×500 feature graphic still needed. |
| Signing | Release signing / Play App Signing not set up (owner). |

Do not submit an AAB or change Play Console without explicit owner approval.
