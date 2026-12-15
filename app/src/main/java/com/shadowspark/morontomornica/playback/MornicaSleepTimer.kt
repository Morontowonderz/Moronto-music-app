package com.shadowspark.morontomornica.playback

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** What the sleep timer is doing, for the UI. remainingSec is null when it is off or unknown. */
data class SleepTimerState(
  val presetMinutes: Int? = null,
  val endOfTrack: Boolean = false,
  val remainingSec: Int? = null,
  val firedCount: Int = 0,
) {
  val active: Boolean get() = presetMinutes != null || endOfTrack
}

/** Pure sleep-timer maths, unit-tested; no Android types. */
object SleepTimerPolicy {
  const val FADE_MS = 8_000L
  /** Pause this far before the end of a track so the player does not auto-advance first. */
  const val END_OF_TRACK_LEAD_MS = 400L
  /** A track change while waiting for end-of-track shortens the rest of the fade to this. */
  const val TRACK_CHANGE_FADE_MS = 2_000L

  fun countdownRemainingMs(endAtMs: Long, nowMs: Long): Long = (endAtMs - nowMs).coerceAtLeast(0L)

  /** Track time left for end-of-track mode; null when the duration is unknown (do not fire). */
  fun endOfTrackRemainingMs(durationMs: Long, positionMs: Long): Long? {
    if (durationMs <= 0L) return null
    return (durationMs - positionMs - END_OF_TRACK_LEAD_MS).coerceAtLeast(0L)
  }

  /** Volume multiplier: 1 until the last FADE_MS, then a smooth (cosine) ramp to 0. */
  fun fadeGain(remainingMs: Long, fadeMs: Long = FADE_MS): Float {
    if (fadeMs <= 0L || remainingMs >= fadeMs) return 1f
    if (remainingMs <= 0L) return 0f
    val x = remainingMs.toDouble() / fadeMs.toDouble()
    return (0.5 - 0.5 * Math.cos(Math.PI * x)).toFloat().coerceIn(0f, 1f)
  }

  fun shouldPause(remainingMs: Long): Boolean = remainingMs <= 0L

  fun remainingSec(remainingMs: Long): Int = ((remainingMs + 999L) / 1_000L).toInt()
}

/**
 * Process-wide sleep timer owned by the playback decks, so it keeps running with the
 * MediaSessionService while the Activity is in the background or gone. It fades the volume
 * (through [gain], applied by whoever owns deck volumes) and then pauses both decks.
 */
class MornicaSleepTimer(
  private val players: List<ExoPlayer>,
  private val activePlayer: () -> ExoPlayer,
  private val clock: () -> Long = { SystemClock.elapsedRealtime() },
) {
  private val handler = Handler(Looper.getMainLooper())
  private val _state = MutableStateFlow(SleepTimerState())
  val state: StateFlow<SleepTimerState> = _state.asStateFlow()

  /** Current fade multiplier (1 = no fade). */
  var gain: Float = 1f
    private set

  /** Set by the volume owner (the ViewModel) to reapply deck volume; when null we scale the active deck ourselves. */
  var onGainChanged: (() -> Unit)? = null

  private var countdownEndAtMs: Long = 0L
  private var endOfTrackMediaId: String? = null
  private var trackChangeEndAtMs: Long = 0L

  private val tick = object : Runnable {
    override fun run() {
      step()
      if (_state.value.active) handler.postDelayed(this, TICK_MS)
    }
  }

  fun startCountdown(minutes: Int) {
    if (minutes <= 0) return cancel()
    resetRun()
    countdownEndAtMs = clock() + minutes * 60_000L
    _state.value = _state.value.copy(presetMinutes = minutes, endOfTrack = false, remainingSec = minutes * 60)
    handler.post(tick)
  }

  fun startEndOfTrack() {
    resetRun()
    endOfTrackMediaId = activePlayer().currentMediaItem?.mediaId
    _state.value = _state.value.copy(presetMinutes = null, endOfTrack = true, remainingSec = null)
    handler.post(tick)
  }

  fun cancel() {
    resetRun()
    _state.value = _state.value.copy(presetMinutes = null, endOfTrack = false, remainingSec = null)
  }

  fun release() {
    cancel()
    onGainChanged = null
  }

  private fun resetRun() {
    handler.removeCallbacks(tick)
    countdownEndAtMs = 0L
    endOfTrackMediaId = null
    trackChangeEndAtMs = 0L
    setGain(1f)
  }

  private fun step() {
    val s = _state.value
    val now = clock()
    val remainingMs: Long? = when {
      s.presetMinutes != null -> SleepTimerPolicy.countdownRemainingMs(countdownEndAtMs, now)
      s.endOfTrack -> {
        val p = activePlayer()
        if (trackChangeEndAtMs == 0L && p.currentMediaItem?.mediaId != endOfTrackMediaId) {
          trackChangeEndAtMs = now + SleepTimerPolicy.TRACK_CHANGE_FADE_MS
        }
        if (trackChangeEndAtMs != 0L) {
          SleepTimerPolicy.countdownRemainingMs(trackChangeEndAtMs, now)
        } else {
          val d = p.duration
          SleepTimerPolicy.endOfTrackRemainingMs(if (d == C.TIME_UNSET) -1L else d, p.currentPosition)
        }
      }
      else -> return
    }
    if (remainingMs == null) return
    val fadeMs = if (trackChangeEndAtMs != 0L) SleepTimerPolicy.TRACK_CHANGE_FADE_MS else SleepTimerPolicy.FADE_MS
    if (SleepTimerPolicy.shouldPause(remainingMs)) {
      fire()
      return
    }
    // Only fade while something is actually playing; a paused player just waits for the timer.
    setGain(if (players.any { it.isPlaying }) SleepTimerPolicy.fadeGain(remainingMs, fadeMs) else 1f)
    _state.value = s.copy(remainingSec = SleepTimerPolicy.remainingSec(remainingMs))
  }

  private fun fire() {
    players.forEach { it.pause() }
    resetRun()
    _state.value = SleepTimerState(firedCount = _state.value.firedCount + 1)
  }

  private fun setGain(value: Float) {
    if (value == gain) return
    gain = value
    val owner = onGainChanged
    if (owner != null) owner() else activePlayer().volume = value
  }

  private companion object {
    const val TICK_MS = 250L
  }
}
