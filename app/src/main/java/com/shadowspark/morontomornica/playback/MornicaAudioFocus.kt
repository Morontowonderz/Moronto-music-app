package com.shadowspark.morontomornica.playback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

/** What happened to audio focus, or what the user did, as seen by [AudioFocusPolicy]. */
enum class FocusSignal {
  GAIN,
  LOSS,
  LOSS_TRANSIENT,
  LOSS_TRANSIENT_CAN_DUCK,

  /** The active deck started or resumed (playWhenReady became true). */
  USER_PLAY,

  /** The user (or becoming-noisy) paused the active deck. Not our own focus-driven pause. */
  USER_PAUSE,

  /** AudioManager answered the focus request with DELAYED (e.g. a call is in progress). */
  REQUEST_DELAYED,

  /** AudioManager answered the focus request with FAILED. */
  REQUEST_DENIED,
}

enum class FocusAction { PAUSE, RESUME, DUCK, UNDUCK, REQUEST_FOCUS, ABANDON_FOCUS }

/**
 * @property playing the active deck wants to play (playWhenReady).
 * @property resumeOnGain we paused it for a transient loss, so GAIN should resume it.
 * @property ducked playback is currently ducked by a CAN_DUCK loss.
 */
data class FocusState(
  val playing: Boolean = false,
  val resumeOnGain: Boolean = false,
  val ducked: Boolean = false,
)

data class FocusDecision(val state: FocusState, val actions: List<FocusAction>)

/** Pure focus rules: (state, signal) gives the next state and the actions to run. No Android types. */
object AudioFocusPolicy {
  const val DUCK_FACTOR = 0.2f

  fun decide(state: FocusState, signal: FocusSignal): FocusDecision = when (signal) {
    FocusSignal.USER_PLAY -> FocusDecision(
      state.copy(playing = true, resumeOnGain = false),
      listOf(FocusAction.REQUEST_FOCUS),
    )

    FocusSignal.USER_PAUSE -> FocusDecision(
      FocusState(),
      listOfNotNull(FocusAction.UNDUCK.takeIf { state.ducked }, FocusAction.ABANDON_FOCUS),
    )

    FocusSignal.LOSS -> FocusDecision(
      FocusState(),
      listOfNotNull(
        FocusAction.PAUSE.takeIf { state.playing },
        FocusAction.UNDUCK.takeIf { state.ducked },
        FocusAction.ABANDON_FOCUS,
      ),
    )

    FocusSignal.LOSS_TRANSIENT -> FocusDecision(
      state.copy(playing = false, resumeOnGain = state.resumeOnGain || state.playing),
      listOfNotNull(FocusAction.PAUSE.takeIf { state.playing }),
    )

    FocusSignal.LOSS_TRANSIENT_CAN_DUCK -> FocusDecision(
      state.copy(ducked = true),
      listOf(FocusAction.DUCK),
    )

    FocusSignal.GAIN -> FocusDecision(
      state.copy(playing = state.playing || state.resumeOnGain, resumeOnGain = false, ducked = false),
      listOfNotNull(
        FocusAction.UNDUCK.takeIf { state.ducked },
        FocusAction.RESUME.takeIf { state.resumeOnGain },
      ),
    )

    FocusSignal.REQUEST_DELAYED -> FocusDecision(
      state.copy(playing = false, resumeOnGain = true),
      listOfNotNull(FocusAction.PAUSE.takeIf { state.playing }),
    )

    FocusSignal.REQUEST_DENIED -> FocusDecision(
      FocusState(),
      listOfNotNull(FocusAction.PAUSE.takeIf { state.playing }, FocusAction.ABANDON_FOCUS),
    )
  }
}

/**
 * The one app-level audio focus owner. Both decks run with handleAudioFocus=false, so ExoPlayer never
 * requests focus itself and the decks cannot fight. This holds a single request for the whole session
 * (a crossfade or skip only moves the active-deck pointer) and drives the active deck from
 * [AudioFocusPolicy]. Ducking is exposed as [duckFactor] and multiplied into the deck volume by the
 * volume owner, so it composes with the equal-power crossfade gains instead of overwriting them.
 */
class MornicaAudioFocus(
  context: Context,
  private val players: List<ExoPlayer>,
  private val activePlayer: () -> ExoPlayer,
) {
  private val audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
  private val handler = Handler(Looper.getMainLooper())
  private var request: AudioFocusRequest? = null
  private var state = FocusState()
  private var selfPausing = false

  /** 1.0 normally, [AudioFocusPolicy.DUCK_FACTOR] while another app asked us to duck. */
  @Volatile
  var duckFactor: Float = 1f
    private set

  /** Called after [duckFactor] changes so the volume owner can reapply the deck volume. */
  var onDuckFactorChanged: (() -> Unit)? = null

  private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
    when (change) {
      AudioManager.AUDIOFOCUS_GAIN -> dispatch(FocusSignal.GAIN)
      AudioManager.AUDIOFOCUS_LOSS -> dispatch(FocusSignal.LOSS)
      AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> dispatch(FocusSignal.LOSS_TRANSIENT)
      AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> dispatch(FocusSignal.LOSS_TRANSIENT_CAN_DUCK)
    }
  }

  private val playerListeners = players.map { deck ->
    object : Player.Listener {
      override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
        // Only the active deck speaks for the session; the outgoing deck pausing after a crossfade is not a user pause.
        if (deck !== activePlayer() || selfPausing) return
        dispatch(if (playWhenReady) FocusSignal.USER_PLAY else FocusSignal.USER_PAUSE)
      }
    }
  }

  init {
    players.forEachIndexed { i, deck -> deck.addListener(playerListeners[i]) }
  }

  fun release() {
    players.forEachIndexed { i, deck -> deck.removeListener(playerListeners[i]) }
    abandon()
    onDuckFactorChanged = null
  }

  private fun dispatch(signal: FocusSignal) {
    val decision = AudioFocusPolicy.decide(state, signal)
    state = decision.state
    decision.actions.forEach(::run)
  }

  private fun run(action: FocusAction) {
    when (action) {
      FocusAction.PAUSE -> {
        selfPausing = true
        try {
          activePlayer().pause()
        } finally {
          selfPausing = false
        }
      }
      FocusAction.RESUME -> activePlayer().play()
      FocusAction.DUCK -> setDuck(AudioFocusPolicy.DUCK_FACTOR)
      FocusAction.UNDUCK -> setDuck(1f)
      FocusAction.REQUEST_FOCUS -> requestIfNeeded()
      FocusAction.ABANDON_FOCUS -> abandon()
    }
  }

  private fun setDuck(factor: Float) {
    if (duckFactor == factor) return
    duckFactor = factor
    val listener = onDuckFactorChanged
    if (listener != null) listener() else activePlayer().volume = factor
  }

  private fun requestIfNeeded() {
    if (request != null) return
    val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_MEDIA)
          .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
          .build(),
      )
      .setAcceptsDelayedFocusGain(true)
      .setWillPauseWhenDucked(false)
      .setOnAudioFocusChangeListener(focusListener, handler)
      .build()
    request = req
    when (audioManager.requestAudioFocus(req)) {
      AudioManager.AUDIOFOCUS_REQUEST_DELAYED -> dispatch(FocusSignal.REQUEST_DELAYED)
      AudioManager.AUDIOFOCUS_REQUEST_FAILED -> dispatch(FocusSignal.REQUEST_DENIED)
    }
  }

  private fun abandon() {
    val req = request ?: return
    request = null
    audioManager.abandonAudioFocusRequest(req)
  }
}
