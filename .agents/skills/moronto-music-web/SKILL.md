---
name: moronto-music-web
description: Work on the Moronto Mornica React, TypeScript, Web Audio, IndexedDB, and Firebase web prototype. Use for browser UI, playback, local-library, queue, or account changes.
---

# Moronto Mornica web prototype

Use this skill for the React/TypeScript web app in `src/`, `server.ts`, `vite.config.ts`, and `package.json`.

## Project shape

- `src/App.tsx` is the application shell and tab routing entry point.
- `src/components/` contains UI views and modals.
- `src/domain/musicoletStore.ts` is the external-store and application orchestration layer.
- `src/domain/musicoletEngine.ts` contains pure queue, playlist, filtering, validation, and clamp logic.
- `src/domain/webAudioPlayer.ts` owns Web Audio and the dual-deck HTML audio playback graph.
- `src/domain/localLibraryDb.ts` persists imported device audio as Blobs in IndexedDB.
- `src/model/musicoletModels.ts` owns shared types and static catalog/theme/config data.
- `src/i18n/translations.ts` owns English, Pidgin, Yoruba, Igbo, and Hausa copy.
- `src/firebase.ts` owns Firebase initialization and Firestore/Auth operations.

The app has mixed repository context: this web tree is the browser prototype, while native Mornica Android work is governed separately by `AGENTS.md` and the `mornica-*` skills.

## State and persistence

- Keep `musicoletStore` as the central mutable state source for UI-wide playback and library behavior.
- Use `useMusicoletState()` for React subscriptions to store changes.
- Put pure transformations and business rules in `musicoletEngine.ts`; do not duplicate them in components.
- Persist user preferences and resumable queues in `localStorage` through the store's existing safe read/write helpers.
- Persist imported audio Blobs in the `mornica_musicolet_library_v1` IndexedDB database.
- Use object URLs only for the lifetime of the loaded browser session and revoke/replace them carefully when importing or deleting tracks.
- Preserve queue state: switching queues saves the outgoing queue's current track and position.

Example:

```ts
// Good: pure queue logic stays in the engine
const updatedQueues = addTracksToQueue(queues, queueId, trackIds, true);

// Avoid: implementing queue insertion and ordering independently in a component
```

## Audio rules

- `WebAudioPlayer` owns playback. Components should call store methods, not directly manipulate `HTMLAudioElement` or AudioContext nodes.
- The player uses two decks for crossfade and gapless-style transitions. Preserve the active-deck index and callback wiring.
- Apply EQ and crossfade through `WebAudioPlayer`; do not create a second audio graph. Use equal-power cosine/sine gain curves for both the Web Audio and HTML media-volume fallback paths, capped to the existing 0–12s crossfade setting. If a fade is interrupted by pause, seek, or a new track, cancel pending automation/timers and snap to the active deck; defer Media Session metadata until fade completion or cancellation.
- Update playback position only through the player's timeupdate callback.
- Imported audio must remain usable after reload through IndexedDB. A successful import should still have a graceful current-session fallback if IndexedDB writes fail.
- Media Session actions should remain wired to store callbacks for play, pause, previous, next, and seek.

## UI conventions

- Keep the 6 primary library views and compact navigation understandable at mobile widths.
- The Nigeria-first experience includes Pidgin and supported Nigerian languages; add translatable copy through `src/i18n/translations.ts`.
- Use existing Lucide icons and existing CSS variables/components instead of inventing a second visual system.
- Keep loading, empty, permission, storage, auth, and playback-error states visible and actionable.
- Escape must dismiss the highest-priority open modal and not close unrelated state.
- Preserve the mini-player and full Now Playing modal behavior for active tracks.

### Moronto Music component system

Treat the live Moronto Music UI tokens as the canonical web palette. `src/index.css` defines the semantic variables; use those variables in components so the four existing studio themes continue to work. Do not introduce ad-hoc colors or a parallel component style system.

| Token | Canonical value | Intended use |
| --- | --- | --- |
| Midnight | `#071321` | Page background |
| Slate header | `#0b1727` | Top bars and elevated panels |
| Slate card | `#14243a` | Cards, inputs, and list rows |
| Elevated | `#1b2f4d` | Hover and selected surfaces |
| Border | `#24344d` | Surface separation and control borders |
| Emerald | `#12d9a1` | Active states, focus, and default interactive actions |
| Cyan | `#20b6eb` | Secondary accents |
| Amber gradient | `#ffbe55` → `#ea580c` | One highest-priority CTA per screen |
| Text light | `#f4fafe` | Primary text |
| Text muted | `#a5b6ca` | Secondary text and labels |
| Danger | `#ff6479` | Errors and destructive actions |

Use Plus Jakarta Sans for app UI text, 1.5rem container radii, and 0.75rem control radii. Buttons and interactive controls need at least a 46px hit area; use Lucide icons at 16–24px. Use emerald for secondary and ordinary actions. Keep the amber gradient to a single primary CTA on each screen; when several actions are present, visually demote the rest.

### Navigation and responsive layout

- Keep the app shell responsive: slate-header top bar around 56–64px, brand on the left and actions on the right; scrollable midnight content; persistent mini-player at the bottom when audio is loaded, including safe-area padding.
- Use a mobile drawer or compact secondary navigation for the six library tabs: Queues, Tracks, Folders, Albums, Artists, and Playlists. Tabs may scroll horizontally or wrap into a grid; active is emerald with dark text, inactive is muted/transparent, and hover/selected surfaces use the elevated token.
- Section headers use a clear title hierarchy and may include count, search, sort, and filter controls. Do not crowd these actions into narrow mobile headers.
- Keep media grids at two columns on mobile and expand to three to five columns on wider screens where artwork and labels remain readable.

### Media, player, and audio tools

- Track rows are about 64–72px high: 40–48px artwork or a music placeholder, bold title, muted artist/album, duration, and overflow action. Selected/hovered rows use the elevated surface; playing rows use an emerald indicator.
- Queue rows follow the track-row pattern and add a drag handle and position. Clearly identify the active queue and current item.
- Album, artist, folder, and playlist cards prioritize square or 4:3 artwork, with title and muted count below. Preserve custom playlist covers.
- Keep `MiniPlayerBar` persistent whenever a track is loaded: fixed above the safe area, 64–72px content height, 48px artwork, one-line title/artist, direct transport buttons, and a 2px emerald progress line. Expose it as a labelled region; announce track metadata/playback state and status errors politely, but never put progress updates in a live region. Keep the native range slider keyboard-operable with human-readable valuetext; mouse/keyboard seeks directly and touch opens Now Playing. Hide the mini-player while the full-screen modal is open and return focus to its open button when the modal closes. At very narrow widths (including 200% zoom), wrap metadata and transport rather than clipping controls.
- `NowPlayingFullModal` uses a 56px header and centered square fallback artwork (up to 400px), then title/artist, an emerald-thumb progress range, 72px emerald play/pause, and secondary speed/shuffle/repeat/sleep/queue controls. Keep lyrics collapsed by default, highlight the current timed line, and allow tapping a timed line to seek.
- Open the queue as a safe-area-aware bottom sheet on mobile and a centered panel on desktop. Move focus into the queue when it opens and back to its trigger when it closes; keep Tab within the active dialog, including nested sheets. Escape closes the topmost local overlay (queue, action menu, or speed picker) before the Now Playing modal; a downward swipe and the close control dismiss the modal.
- Transport controls: 72px Now Playing play/pause, at least 46px interactive targets, speed choices, shuffle, repeat state, sleep timer, and queue. Show the current sleep countdown in the player when active.
- Scrubbers use a 4–6px rounded elevated track, emerald progress, and a visible 12–16px thumb on hover/focus. Keep the existing Web Audio player and store as the only playback path.
- EQ controls retain their existing engine wiring. Show frequency labels, bass boost, named presets, and reset; active presets use emerald. Crossfade communicates its 0–12s range and current duration.

### Forms, editors, and actions

- Inputs use slate-card, a border, 0.75rem radius, visible labels, and an emerald focus border; optional leading icons are Lucide. Keep the touch area at least 46px even if a visual design uses a shorter input height. Error states use danger border and a nearby message; disabled controls use reduced opacity.
- Tag editors cover title, artist, album, folder, and year, with save/cancel and a live track-row preview. Lyrics editing supports LRC timestamps and click-to-seek preview with the current line highlighted during playback.
- Search uses a rounded input, leading search icon, clear action, live filtering, and the placeholder “Search tracks, artists…”. Sort and filter options should be usable as dropdowns on desktop or sheets on mobile.
- Button variants: amber-gradient primary (one per screen), emerald secondary, transparent ghost, danger destructive, and elevated/transparent icon buttons with at least a 46px hit area.
- Overflow actions (queue, edit tags, favorite, share, delete) use a desktop popover or mobile bottom sheet. Destructive actions are visually distinct and require clear intent.

### States, feedback, and importing

- Every list or collection has explicit loading, empty, and error states. Empty states pair a muted icon with a clear heading, helpful next step, and an appropriate emerald action; reserve amber for the screen's single highest-priority action.
- Empty and import states must explain the offline-first behavior. Import UI names supported formats, reports progress while writing to IndexedDB, and surfaces actionable failures without hiding a successful current-session import fallback.
- Toasts/snackbars use slate-card with a border and semantic emerald success, danger error, or cyan info accents. Loading rows match the corresponding media-row dimensions; small spinners are emerald.
- Modals use a black/50 backdrop, slate surfaces, and a reachable close control. On mobile, use a bottom-sheet treatment with rounded top corners and safe-area spacing.
- Theme previews show the four existing studio themes and their color swatches; applying a theme remains immediate and uses existing theme state.

## Firebase and privacy

- Firebase Auth and Firestore operations belong in `src/firebase.ts`; do not scatter initialization or direct SDK calls across components.
- Never place credentials or secrets in source or `localStorage`.
- Protect account operations with clear network, verification, and popup-blocked error states.
- User support and profile writes should use existing mapped Firestore helpers and error reporting.

## Verification

Run the smallest relevant checks:

```bash
npm run lint
npm run build
npm run dev
```

For browser behavior, verify in a real browser at mobile and desktop widths:

- Import, reload, play, pause, seek, and delete a local audio file.
- Switch queues and confirm track position resumes correctly.
- Verify crossfade/EQ without creating clipping or an extra audio context.
- Verify auth states and all active library tabs.
- Confirm localization and theme changes do not break layout.

The web skill is separate from native Android rights enforcement. Do not assume Android-specific Media3 or offline-download invariants apply to browser playback unless the requested change explicitly bridges both products.
