package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.playback.SleepTimerPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SleepTimerPolicyTest {
  @Test
  fun countdownRemaining_neverNegative() {
    assertEquals(5_000L, SleepTimerPolicy.countdownRemainingMs(15_000L, 10_000L))
    assertEquals(0L, SleepTimerPolicy.countdownRemainingMs(10_000L, 12_000L))
  }

  @Test
  fun fadeGain_fullUntilFadeWindowThenRampsToZero() {
    assertEquals(1f, SleepTimerPolicy.fadeGain(60_000L), 0f)
    assertEquals(1f, SleepTimerPolicy.fadeGain(SleepTimerPolicy.FADE_MS), 0f)
    assertEquals(0.5f, SleepTimerPolicy.fadeGain(SleepTimerPolicy.FADE_MS / 2), 0.001f)
    assertEquals(0f, SleepTimerPolicy.fadeGain(0L), 0f)
    var last = 1f
    for (ms in SleepTimerPolicy.FADE_MS downTo 0L step 250L) {
      val g = SleepTimerPolicy.fadeGain(ms)
      assertTrue("gain must not rise as time runs out", g <= last)
      last = g
    }
  }

  @Test
  fun endOfTrack_unknownDurationNeverFires_andLeadPausesBeforeEnd() {
    assertNull(SleepTimerPolicy.endOfTrackRemainingMs(-1L, 1_000L))
    assertEquals(0L, SleepTimerPolicy.endOfTrackRemainingMs(10_000L, 9_700L))
    assertEquals(4_600L, SleepTimerPolicy.endOfTrackRemainingMs(10_000L, 5_000L))
  }

  @Test
  fun pauseOnlyAtZero_andRemainingSecRoundsUp() {
    assertTrue(SleepTimerPolicy.shouldPause(0L))
    assertFalse(SleepTimerPolicy.shouldPause(1L))
    assertEquals(900, SleepTimerPolicy.remainingSec(900_000L))
    assertEquals(1, SleepTimerPolicy.remainingSec(10L))
  }
}
