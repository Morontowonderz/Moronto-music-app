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
}
