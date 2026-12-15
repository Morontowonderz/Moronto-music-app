package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.playback.PlaybackPolicies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaybackFailureGuardTest {
  @Test
  fun firstFailure_withNextTrack_skipsAndSaysSo() {
    val d = PlaybackPolicies.onPlaybackFailure(previousConsecutiveFailures = 0, queueSize = 5)
    assertTrue(d.skipToNext)
    assertEquals(1, d.consecutiveFailures)
    assertTrue(d.message.startsWith("Can't play this file"))
  }

  @Test
  fun everyTrackFailing_stopsAtLimit_noInfiniteLoop() {
    var failures = 0
    var skips = 0
    repeat(100) {
      val d = PlaybackPolicies.onPlaybackFailure(failures, queueSize = 50)
      if (!d.skipToNext) {
        assertEquals(PlaybackPolicies.MAX_CONSECUTIVE_PLAY_FAILURES, d.consecutiveFailures)
        assertTrue(d.message.contains("Stopped"))
        assertEquals(PlaybackPolicies.MAX_CONSECUTIVE_PLAY_FAILURES - 1, skips)
        return
      }
      skips += 1
      failures = d.consecutiveFailures
    }
    throw AssertionError("guard never stopped skipping")
  }

  @Test
  fun singleTrackQueue_neverSkips_butStillReports() {
    val d = PlaybackPolicies.onPlaybackFailure(previousConsecutiveFailures = 0, queueSize = 1)
    assertFalse(d.skipToNext)
    assertEquals("Can't play this file.", d.message)
  }
}
