# Play Store listing — DRAFT

> **Draft only. Nothing here has been submitted to Google Play.** Written from what the app does today (README and source); re-check every line against the signed release build before pasting into Play Console. No ratings, download counts, awards or store links are claimed.

## App name (max 30 characters)

`Moronto Music` (13 characters)

## Short description (max 80 characters)

```
Offline player for your own music files. Crossfade, equalizer, sleep timer.
```

Length: 75 characters.

## Full description (max 4000 characters)

```
Moronto Music (Mornica) is an offline music player for Android. It plays the audio files you choose on your own phone, with no account to create and no internet connection needed.

WHAT YOU CAN DO
• Add music with Android's file picker. You pick the files; the app keeps permission to read each one and never copies or uploads your audio.
• Keep playing in the background. Playback continues with the screen off, with controls in the notification, on the lock screen and from Bluetooth headsets.
• Crossfade between tracks. Two-deck equal-power crossfade from 0 to 12 seconds, with an optional gapless mode.
• Shape the sound. A 10-band equalizer with presets (Afrobeats Bass, Afrobeats Punch, Amapiano Log Drum, Gospel, Highlife, Flat), plus bass boost, spatial widening and preamp.
• Fall asleep to your music. Sleep timer for 15, 30, 45 or 60 minutes, or at the end of the current track.
• Organise your library. Resumable queues, playlists, favourites, search and sorting, and tag editing.
• Use it in your language. The language selector includes English, Naija Pidgin, Yoruba, Igbo and Hausa.

PRIVATE BY DESIGN
• No account, no sign-in, no ads.
• The app does not request the INTERNET permission, so it cannot send your data anywhere.
• Your library and settings stay on your phone.

If Android removes access to a file, the track stays in your library marked "Needs re-import" so you can add it again.

Moronto Music plays files you already have. It does not stream music and does not include a music catalog.
```

Length: 1517 characters.

## Graphics

- App icon, 512 x 512 PNG: [`graphics/icon-512.png`](graphics/icon-512.png)
- Feature graphic, 1024 x 500 PNG: [`graphics/feature-graphic-1024x500.png`](graphics/feature-graphic-1024x500.png)
- Both are generated from the shipped launcher icon by `scripts/gen-store-graphics.py`.
- **Phone screenshots (2 to 8) are still needed.** Capture them from the signed release build on a real device. Do not capture the notification shade or status bar (a one-time-code can show there), and use only audio you have the right to show: no ripped or pirated tracks.

## Do-not-say list (so the listing matches the build)

- Do not mention streaming, a music catalog, downloads, Pro/premium, payments, sponsors or supporter tiers. None of these exist in this build.
- Do not use another company's trademark, and do not claim "No.1", "best" or any user count.
- Do not claim lock-screen, Bluetooth or Assistant behaviour on specific devices until the manual device tests in `docs/RELEASE-BLOCKERS.md` are done.

## Contact details for Play Console

- Support email: `support@morontomusic.app` (**unconfirmed**: the owner must confirm the mailbox exists and is monitored).
- Privacy policy URL: https://morontowonderz.github.io/Moronto-music-app/privacy-policy.html (live only after the owner enables Pages; see `docs/RELEASE-BLOCKERS.md`).
