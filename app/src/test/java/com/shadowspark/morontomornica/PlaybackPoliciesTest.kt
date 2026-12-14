package com.shadowspark.morontomornica

import androidx.media3.common.Player
import com.shadowspark.morontomornica.playback.PlaybackPolicies
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackPoliciesTest {
  @Test
  fun notificationPermission_isOnlyRequestedOnApi33PlusOnceWhenMissing() {
    assertFalse(PlaybackPolicies.shouldRequestNotificationPermission(32, granted = false, alreadyAsked = false))
    assertTrue(PlaybackPolicies.shouldRequestNotificationPermission(33, granted = false, alreadyAsked = false))
    assertTrue(PlaybackPolicies.shouldRequestNotificationPermission(36, granted = false, alreadyAsked = false))
    assertFalse(PlaybackPolicies.shouldRequestNotificationPermission(36, granted = true, alreadyAsked = false))
    assertFalse(PlaybackPolicies.shouldRequestNotificationPermission(36, granted = false, alreadyAsked = true))
  }

  @Test
  fun taskRemoved_keepsServiceOnlyWhilePlaying() {
    assertFalse(PlaybackPolicies.shouldStopServiceOnTaskRemoved(true, Player.STATE_READY, 1))
    assertFalse(PlaybackPolicies.shouldStopServiceOnTaskRemoved(true, Player.STATE_BUFFERING, 1))
    assertTrue(PlaybackPolicies.shouldStopServiceOnTaskRemoved(false, Player.STATE_READY, 1))
    assertTrue(PlaybackPolicies.shouldStopServiceOnTaskRemoved(true, Player.STATE_ENDED, 1))
    assertTrue(PlaybackPolicies.shouldStopServiceOnTaskRemoved(true, Player.STATE_IDLE, 1))
    assertTrue(PlaybackPolicies.shouldStopServiceOnTaskRemoved(true, Player.STATE_READY, 0))
  }

  @Test
  fun queueCheckpoint_firesFirstTimeThenEveryIntervalWhilePlaying() {
    assertTrue(PlaybackPolicies.shouldCheckpointQueuePosition(nowMs = 1_000L, lastCheckpointMs = -1L))
    assertFalse(PlaybackPolicies.shouldCheckpointQueuePosition(nowMs = 5_999L, lastCheckpointMs = 1_000L))
    assertTrue(PlaybackPolicies.shouldCheckpointQueuePosition(nowMs = 6_000L, lastCheckpointMs = 1_000L))
    assertTrue(PlaybackPolicies.shouldCheckpointQueuePosition(nowMs = 500L, lastCheckpointMs = 1_000L))
    assertFalse(PlaybackPolicies.shouldCheckpointQueuePosition(nowMs = 2_000L, lastCheckpointMs = 1_000L, intervalMs = 2_000L))
  }
}
