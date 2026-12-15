> **Current scope:** offline-first local playback (SAF import, Media3, crossfade, EQ, sleep timer, guest mode). Catalog/download/streaming direction is abandoned; documents below kept for history only.
>
> **ARCHIVED:** do not follow the catalog, download, streaming or external-discovery instructions in this file. The YouTube / WebView / scraper prohibitions still apply.

> **Supersession notice (2026-12-14):** Older embedded-YouTube playback requirements are historical and no longer authorized. The [Nigeria-first native spec](agent-loop/MORNICA_NIGERIA_FIRST_STREAMING_OFFLINE_SPEC.md) governs; YouTube is external discovery only.

# Moronto Mornica — Active Product Specification

**Status:** Approved target direction as of 2026-12-14. This is a product specification, not proof of implementation. See root `INVENTORY.md` for current-checkout evidence.

## Product outcome

Moronto Mornica is a Nigeria-first, offline-capable native music player. Local/guest use must work without an account. The app plays user-owned local files and, only when a real authorized catalog is supplied, licensed streams and offline-authorized downloads.

## Non-negotiable source and rights boundaries

1. **YouTube is external discovery only.** A clearly labeled, user-initiated external link may open the YouTube app or browser. Do not embed a player, call YouTube APIs for playback, scrape, extract, proxy, cache, download, background-play, or route YouTube URLs/IDs/media into Media3.
2. **Local audio:** allow user-selected files the device can access. Do not upload, redistribute, or represent a local file as licensed catalog content.
3. **Licensed catalog:** do not implement catalog playback or downloads until the rights scaffold is present and tested. `LicensedCatalogRights.evaluate()` must default-deny and check source, exact HTTPS host, authenticated rights confirmation, territory, expiry, entitlement, and action-specific permission before any catalog `MediaItem`, stream, or download request is used.
4. `rightsConfirmed` may come only from an authenticated backend with a real agreement. Never fabricate licenses, entitlements, catalog tracks, listen counts, or artist verification.
5. A stream-only grant never permits saving offline. Offline playback must be limited to user-owned files or content with explicit offline authorization and a valid entitlement.
6. Demo fixtures must be conspicuously labeled `DEMO` and use `licenseReference = DEMO-*` only when their provenance is actually established. Unknown provenance is a blocker, not a demo license.

## Local-first feature vision

- Six library views: Queues, Tracks, Folders, Albums, Artists, and Playlists; search, sorting, and local-file import.
- Up to 20 resumable queues with track and position restoration.
- Five-band EQ and named Naija-aware presets; equal-power cosine/sine crossfade adjustable from 0–12 seconds.
- Metadata/tag editing, LRC lyrics with click-to-seek, sleep timer, playback speed, shuffle, and repeat.
- Persistent mini-player and Now Playing experience; four studio themes.
- Native Media3 playback with foreground service, MediaSession, notification/lock-screen/headset controls, audio focus, and correct lifecycle handling for local content.
- Optional account and sync may be added later; guest/local mode remains fully functional.

## Nigeria-first UX and visual system

Use clear English by default, with optional natural Nigerian Pidgin guidance. Do not assume every Nigerian user speaks Pidgin. Keep offline status, network/data use, source labels, rights limits, and empty/error states clear and accessible.

Use the established tokens:

| Token | Value |
| --- | --- |
| Midnight background | `#071321` |
| Slate header | `#0b1727` |
| Slate card | `#14243a` |
| Elevated surface | `#1b2f4d` |
| Border | `#24344d` |
| Emerald | `#12d9a1` |
| Cyan | `#20b6eb` |
| Text light / muted | `#f4fafe` / `#a5b6ca` |
| Primary CTA gradient only | `#ffbe55` → `#ea580c` |
| Danger | `#ff6479` |

Use Plus Jakarta Sans, 1.5rem container radii, 0.75rem control radii, and Lucide icons in the web experience. Native Android should follow the same token semantics while using accessible platform-native controls.

## Ordered gates

1. **Inventory and toolchain:** source/branch inventory and working Android build/test environment.
2. **Local player:** import and play user-owned audio offline; queues, library, EQ, crossfade, tags, lyrics, controls, and focused unit tests.
3. **Native shell:** Media3 service and MediaSession for local audio; prove background and lock-screen behavior on an emulator/device.
4. **Rights scaffold:** implement the pure fail-closed rights model and test all allow/deny paths before any catalog or download implementation.
5. **Licensed catalog/offline:** only after gate 4 and a real authenticated rights source; test expiry, territory, entitlement, stream-only denial, and authorized offline playback.
6. **UX/readiness:** reconcile privacy and store disclosures with actual behavior, complete accessibility/device review, then prepare an internal-test checklist. No public release or Play Console mutation without explicit approval.

## Acceptance principles

- No URL outside the approved local-source or future rights-gated catalog path reaches Media3.
- Selecting an external YouTube link never starts Mornica playback or a download.
- Local playback works with no account and no network.
- Tests and device evidence are reported separately. A build alone does not prove playback.
- Do not claim a feature, license, privacy property, or release readiness without current evidence.
