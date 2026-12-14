> **Supersession notice (2026-12-14):** Older embedded-YouTube playback requirements are historical and no longer authorized. The [Nigeria-first native spec](agent-loop/MORNICA_NIGERIA_FIRST_STREAMING_OFFLINE_SPEC.md) governs; YouTube is external discovery only.

# Moronto Mornica — Privacy Notice Draft

**Status:** Internal draft, not approved for public or Play Store use. The developer/contact identity, legal text, and every statement must be reviewed against the release build before publication.

**Scope:** Native Android source in the current repository checkout only. The separate React/Firebase web prototype is not covered by this notice and needs its own verified disclosure before release.

## Current source-based observations

The current Android manifest declares `READ_MEDIA_AUDIO`, `READ_EXTERNAL_STORAGE` (up to API 32), and the foreground-service permissions for a local Media3 `MediaSessionService`. The import UI uses Android's multiple-document picker and stores selected URI metadata and playback preferences locally. The manifest does not declare `INTERNET`; no Android Firebase integration, catalog API, upload endpoint, or YouTube player was found in the current source audit. The service is build-verified but has not been device-tested.

These are source observations, not a network-capture audit or a promise about a future build. The current app has not been approved for distribution.

## Local audio and preferences

When a user selects audio files, the app reads metadata needed to display and play those files. Selected file access, queue state, tags, and preferences are intended to remain on the device. The app does not need to upload local audio to provide the current local-player experience. Users can revoke access through Android settings or clear local app data through system settings.

The import flow, permissions, URI persistence, and deletion behavior must be rechecked on the release candidate. Do not claim that a full device library is scanned: the current UI uses the system document picker.

## Optional local forms

The current native app includes local-only sponsor pledge and launch-notification forms. Source code stores sponsor name, email, selected tier, billing preference, amount, and note in app preferences; it also stores email addresses entered for Blog, Live, and Pro launch notices. These values are not submitted to a server by the current Android source. The UI's “subscribed” wording does not represent an actual remote mailing-list subscription; no email is sent and no notification service was verified. This wording and behavior must be reconciled before release.

Clearing app data removes locally persisted app state. The exact user-facing removal flow for sponsor-pledge records must be verified before publication of a final notice.

## Accounts, analytics, and third parties

No native Android account, sync, analytics SDK, catalog-network flow, or remote form-submission endpoint was verified in the current checkout. The web prototype has separate Firebase code; its collection, processing, retention, and sharing behavior must be audited and disclosed separately before that service is offered.

## External discovery and licensed content

The approved product direction permits only clearly labeled, user-initiated external discovery links; YouTube embedding, API playback, stream extraction, downloads, and YouTube background playback are not permitted. No such YouTube runtime feature was found in the current Android source. The MediaSession service is intended to support local audio playback in the background; that behavior is build-verified but not device-tested. If an external link is added, disclose that it opens a third-party app/site and that the destination's privacy terms apply.

Licensed streaming or offline downloads are not present in the current Android checkout. If introduced later, publish an updated notice describing the actual provider, data flow, rights/entitlement checks, download retention, and deletion behavior before release. Never imply rights or a license that is not documented.

## Release publication checklist

- Verify the legal developer name and a monitored privacy contact.
- Inspect the exact release APK/AAB and network behavior.
- Reconcile the disclosure with actual permissions, Firebase services, catalog providers, and SDKs.
- Complete the applicable Play Data Safety and content-rating forms from verified behavior.
- Obtain appropriate legal/privacy review and owner approval before publishing this notice.
