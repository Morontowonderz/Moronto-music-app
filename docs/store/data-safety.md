# Play Console "Data safety" — DRAFT answers

> **Draft only. Nothing has been entered or submitted.** These answers describe the release build as of this branch. Re-verify against the exact signed AAB before entering them, and if the app ever gains the INTERNET permission, an SDK, analytics or accounts, every answer below must be redone.

## Evidence these answers rest on

| Fact | Where it is checked |
| --- | --- |
| The merged release manifest requests `POST_NOTIFICATIONS`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK` and `ACCESS_NETWORK_STATE` (added by Media3, see the merger report; it does not allow connections). No `INTERNET`. | CI step "Fail if the merged release manifest requests INTERNET" in `.github/workflows/android-ci.yml` |
| No ads, analytics, crash-reporting, Firebase, billing or account code in the Android app | `app/build.gradle.kts` dependencies are AndroidX, Compose and Media3 only; no Firebase or Google services reference anywhere under `app/src` |
| Cloud backup and device-to-device transfer are off | `android:allowBackup="false"` and `app/src/main/res/xml/data_extraction_rules.xml` |
| Audio is accessed per file through the system picker (SAF) | No storage or media read permission in the manifest |

## Answers

| Play Console question | Draft answer |
| --- | --- |
| Does your app collect or share any of the required user data types? | **No** |
| Is all of the user data collected by your app encrypted in transit? | Not applicable (nothing is collected or transmitted) |
| Do you provide a way for users to request that their data be deleted? | Not applicable (no data leaves the device). Users remove tracks in the app, clear app storage in Android Settings, or uninstall. |
| Data types collected | None |
| Data types shared | None |
| Security practices: independent security review | **No**. Do not claim one. |
| Account creation | None |
| Ads | **No ads** |

## Data that stays on the device (not "collected" under Play's definition)

Links to files you picked and the tags read from them, queues, playlists, favourites, playback position, equalizer and crossfade settings, tag edits, language/theme choice, and any email a user types into a waitlist form (stored only in the app's private storage, never sent).

## Owner checks before submitting

- The in-app waitlist and "notify me" forms store an email locally and show messages like "Waitlist confirmed". Nothing is sent, so the Data safety answer stays "No". But a user may believe they will be contacted. Consider removing these forms before a public release, or making the wording plain that nothing is sent (see `docs/RELEASE-BLOCKERS.md`).
- Submit only after the privacy policy URL is live and returns 200.
