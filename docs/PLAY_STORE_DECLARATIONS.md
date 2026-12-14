> **Supersession notice (2026-12-14):** Older embedded-YouTube playback requirements are historical and no longer authorized. The [Nigeria-first native spec](agent-loop/MORNICA_NIGERIA_FIRST_STREAMING_OFFLINE_SPEC.md) governs; YouTube is external discovery only.

# Google Play Declarations — Not Ready for Submission

**Status:** Historical declarations in this file were stale and are replaced by this gate notice. Do not copy these notes into Play Console. Current source evidence is in root `INVENTORY.md`.

## Current checkout facts (source-verified only)

- Android package: `com.shadowspark.morontomornica`.
- Current source version: `versionCode = 2`, `versionName = 1.0.1-musicolet`, target SDK 36.
- Current manifest declares audio-read permissions, the launcher activity, and a Media3 `MediaSessionService` with `mediaPlayback` foreground type and required foreground-service permissions. It does **not** declare Internet access.
- No YouTube embed/player, catalog stream, licensed download, account/sync, or rights-backed entitlement flow was found in current Android source.
- A bundled audio demo fixture exists, but its license provenance is not established by this inventory.

## Declaration gates — unresolved

| Play Console area | Status |
| --- | --- |
| Data Safety | **UNKNOWN** — determine from the exact release build and all connected services; do not reuse old questionnaire answers. |
| Privacy policy | **BLOCKED** — `docs/PRIVACY_POLICY.md` is an internal draft, not a published/legal-reviewed policy. |
| Foreground service | **DECLARED; RUNTIME NOT DEVICE-VERIFIED** — local MediaSession playback service is in the manifest; reassess service behavior and current Play requirements against the exact release build. |
| Media/YouTube disclosure | **No in-app YouTube player is present.** Any future discovery must remain an explicit external link and be disclosed accurately. |
| Content rating, store listing, app access, signing, release eligibility | **UNKNOWN** — not assessed in this inventory. |

Do not claim internal-test readiness, submit an APK/AAB, change signing, or mutate Play Console based on this document. Reassess every declaration against a verified release candidate and obtain explicit owner approval.
