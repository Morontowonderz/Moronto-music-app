package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.playback.AudioFocusPolicy
import com.shadowspark.morontomornica.playback.FocusAction
import com.shadowspark.morontomornica.playback.FocusDecision
import com.shadowspark.morontomornica.playback.FocusSignal
import com.shadowspark.morontomornica.playback.FocusState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AudioFocusPolicyTest {
  private val playing = FocusState(playing = true)

  private fun step(state: FocusState, vararg signals: FocusSignal): FocusDecision {
    var current = FocusDecision(state, emptyList())
    for (s in signals) current = AudioFocusPolicy.decide(current.state, s)
    return current
  }

  @Test
  fun userPlay_requestsFocusOnce() {
    val d = step(FocusState(), FocusSignal.USER_PLAY)
    assertEquals(listOf(FocusAction.REQUEST_FOCUS), d.actions)
    assertTrue(d.state.playing)
  }

  @Test
  fun transientLoss_pausesAndGainResumes() {
    val lost = step(playing, FocusSignal.LOSS_TRANSIENT)
    assertEquals(listOf(FocusAction.PAUSE), lost.actions)
    assertTrue(lost.state.resumeOnGain)
    val back = AudioFocusPolicy.decide(lost.state, FocusSignal.GAIN)
    assertEquals(listOf(FocusAction.RESUME), back.actions)
    assertFalse(back.state.resumeOnGain)
    assertTrue(back.state.playing)
  }

  @Test
  fun canDuckLoss_ducksAndGainRestoresWithoutPauseOrResume() {
    val ducked = step(playing, FocusSignal.LOSS_TRANSIENT_CAN_DUCK)
    assertEquals(listOf(FocusAction.DUCK), ducked.actions)
    assertTrue(ducked.state.ducked)
    assertTrue(ducked.state.playing)
    val back = AudioFocusPolicy.decide(ducked.state, FocusSignal.GAIN)
    assertEquals(listOf(FocusAction.UNDUCK), back.actions)
    assertFalse(back.state.ducked)
  }

  @Test
  fun permanentLoss_pausesAbandonsAndNeverAutoResumes() {
    val lost = step(playing, FocusSignal.LOSS)
    assertEquals(listOf(FocusAction.PAUSE, FocusAction.ABANDON_FOCUS), lost.actions)
    assertFalse(lost.state.resumeOnGain)
    val back = AudioFocusPolicy.decide(lost.state, FocusSignal.GAIN)
    assertTrue(back.actions.isEmpty())
    assertFalse(back.state.playing)
  }

  @Test
  fun userPausedDuringTransientLoss_gainDoesNotResume() {
    val d = step(playing, FocusSignal.LOSS_TRANSIENT, FocusSignal.USER_PAUSE)
    assertFalse(d.state.resumeOnGain)
    assertEquals(listOf(FocusAction.ABANDON_FOCUS), d.actions)
    val back = AudioFocusPolicy.decide(d.state, FocusSignal.GAIN)
    assertTrue(back.actions.isEmpty())
  }

  @Test
  fun userPausedWhileDucked_unducksAndAbandons() {
    val d = step(playing, FocusSignal.LOSS_TRANSIENT_CAN_DUCK, FocusSignal.USER_PAUSE)
    assertEquals(listOf(FocusAction.UNDUCK, FocusAction.ABANDON_FOCUS), d.actions)
    assertEquals(FocusState(), d.state)
  }

  @Test
  fun transientLossWhilePaused_doesNotScheduleResume() {
    val d = step(FocusState(), FocusSignal.LOSS_TRANSIENT)
    assertTrue(d.actions.isEmpty())
    assertFalse(d.state.resumeOnGain)
  }

  @Test
  fun transientLossWhileDucked_gainUnducksAndResumes() {
    val d = step(playing, FocusSignal.LOSS_TRANSIENT_CAN_DUCK, FocusSignal.LOSS_TRANSIENT, FocusSignal.GAIN)
    assertEquals(listOf(FocusAction.UNDUCK, FocusAction.RESUME), d.actions)
  }

  @Test
  fun delayedOrDeniedRequest_pausesInsteadOfPlayingOverACall() {
    val delayed = step(playing, FocusSignal.REQUEST_DELAYED)
    assertEquals(listOf(FocusAction.PAUSE), delayed.actions)
    assertEquals(listOf(FocusAction.RESUME), AudioFocusPolicy.decide(delayed.state, FocusSignal.GAIN).actions)
    val denied = step(playing, FocusSignal.REQUEST_DENIED)
    assertEquals(listOf(FocusAction.PAUSE, FocusAction.ABANDON_FOCUS), denied.actions)
  }
}
