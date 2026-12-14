package com.shadowspark.morontomornica.playback

import androidx.media3.common.Player

/** Pure rules for the playback service and notification permission, kept testable on the JVM. */
object PlaybackPolicies {
  /** Android 13 (API 33) introduced the runtime POST_NOTIFICATIONS permission. */
  const val NOTIFICATION_PERMISSION_MIN_SDK = 33

  /** Ask once, only when the permission is runtime-gated, still missing and not yet requested. */
  fun shouldRequestNotificationPermission(sdkInt: Int, granted: Boolean, alreadyAsked: Boolean): Boolean =
    sdkInt >= NOTIFICATION_PERMISSION_MIN_SDK && !granted && !alreadyAsked

  /** When the user swipes the app away, keep the service only while audio is actually playing. */
  fun shouldStopServiceOnTaskRemoved(playWhenReady: Boolean, playbackState: Int, mediaItemCount: Int): Boolean {
    val playing = playWhenReady &&
      mediaItemCount > 0 &&
      playbackState != Player.STATE_IDLE &&
      playbackState != Player.STATE_ENDED
    return !playing
  }

  /** How often the playing queue's track and position are written to disk while audio plays. */
  const val QUEUE_CHECKPOINT_INTERVAL_MS = 5_000L

  /**
   * Checkpoint the active queue periodically so a process death (force-stop, low-memory kill)
   * resumes within a few seconds of where playback was, not from the last pause or queue switch.
   */
  fun shouldCheckpointQueuePosition(
    nowMs: Long,
    lastCheckpointMs: Long,
    intervalMs: Long = QUEUE_CHECKPOINT_INTERVAL_MS,
  ): Boolean = lastCheckpointMs < 0L || nowMs < lastCheckpointMs || nowMs - lastCheckpointMs >= intervalMs

  /** After this many tracks fail in a row, stop instead of skipping (every file may be unreadable). */
  const val MAX_CONSECUTIVE_PLAY_FAILURES = 3

  data class PlaybackFailureDecision(val consecutiveFailures: Int, val skipToNext: Boolean, val message: String)

  /**
   * A track failed to play. Skip to the next one while there is one and we have not hit the
   * consecutive-failure limit; otherwise stop. Never silent: always returns a message.
   */
  fun onPlaybackFailure(
    previousConsecutiveFailures: Int,
    queueSize: Int,
    maxConsecutive: Int = MAX_CONSECUTIVE_PLAY_FAILURES,
  ): PlaybackFailureDecision {
    val failures = previousConsecutiveFailures.coerceAtLeast(0) + 1
    val canSkip = queueSize > 1 && failures < maxConsecutive
    val message = when {
      canSkip -> "Can't play this file. Skipping to the next track."
      failures >= maxConsecutive -> "Can't play these files. Stopped after " + failures + " tracks failed in a row."
      else -> "Can't play this file."
    }
    return PlaybackFailureDecision(failures, canSkip, message)
  }

  /** Media3's placeholder package for platform/legacy controllers it cannot identify. */
  const val LEGACY_CONTROLLER_PACKAGE = "android.media.session.MediaController"
  const val SYSTEM_UI_PACKAGE = "com.android.systemui"

  /**
   * Who may connect to the exported media session. The service stays exported because System UI
   * (notification and lock-screen controls, media resumption) and Bluetooth/car controllers bind to it.
   * Allowed: this app (incl. Media3's own notification controller), callers Android marks trusted
   * (system apps, MEDIA_CONTENT_CONTROL holders, enabled notification listeners), System UI, and
   * unidentified platform controllers (they arrive through the framework session, not a direct bind).
   * Every other installed app is rejected, so it can neither control playback nor read track titles.
   */
  fun shouldAcceptController(callerPackage: String, ownPackage: String, isTrusted: Boolean): Boolean =
    callerPackage == ownPackage ||
      isTrusted ||
      callerPackage == SYSTEM_UI_PACKAGE ||
      callerPackage == LEGACY_CONTROLLER_PACKAGE
}
