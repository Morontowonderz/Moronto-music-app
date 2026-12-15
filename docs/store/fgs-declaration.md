# Foreground service declaration — `mediaPlayback` (DRAFT)

> **Draft only. Nothing has been submitted to Play Console.**

## Service

- Component: `.playback.MornicaPlaybackService` (Media3 `MediaSessionService`)
- Foreground service type: `mediaPlayback`
- Permissions: `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_MEDIA_PLAYBACK`
- Declared in: `app/src/main/AndroidManifest.xml`

## Declaration text (paste into the "Foreground service permissions" form)

> Moronto Music is an offline music player. When the user presses play on their own audio files, a Media3 MediaSessionService runs as a foreground service of type mediaPlayback so audio continues while the screen is off or the app is in the background. The service shows a persistent media notification with play/pause, next and previous controls, and exposes the media session to the lock screen and to Bluetooth headsets. It is started only by the user pressing play, and it stops when playback is stopped.

## Why a foreground service is required (user-impact answer)

Music is the core function. If the system could stop the service, playback would stop when the screen turns off or the user opens another app, which breaks normal listening on a phone in a pocket, in a vehicle or at night with the sleep timer.

## Task the user starts and can see

The user starts playback in the app; a persistent notification shows the current track and the controls. Nothing starts at boot and nothing plays without a user action.

## Demo video

- Required by Play for the declaration: upload as an unlisted YouTube link or other accepted link when the form asks.
- A recording is being made separately as `~/mornica-shots/1215-fgs-declaration.mp4` (outside this repository). **Review it before using it:** it must not show the notification shade with private content, other apps' notifications, or any one-time code, and the audio shown must be music you have the right to show.
- What the video should show: start a track; lock the screen; show the playback controls on the lock screen; skip a track; unlock and stop playback.

## Not claimed

No Play review outcome is claimed. Device behaviour was tested on one phone (Infinix, XOS); other makers' battery managers were not tested.
