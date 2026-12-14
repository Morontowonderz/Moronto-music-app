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
- Apply EQ and crossfade through `WebAudioPlayer`; do not create a second audio graph.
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
