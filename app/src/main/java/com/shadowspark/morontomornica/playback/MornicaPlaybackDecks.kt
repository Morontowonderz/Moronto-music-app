package com.shadowspark.morontomornica.playback

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession

class MornicaPlaybackDecks private constructor(context: Context) {
  val players: List<ExoPlayer> = List(2) {
    ExoPlayer.Builder(context.applicationContext).build().apply {
      setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(C.USAGE_MEDIA)
          .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
          .build(),
        // handleAudioFocus=false: focus is owned once, app-wide, by MornicaAudioFocus (see below).
        false,
      )
      setHandleAudioBecomingNoisy(true)
    }
  }

  /** What the MediaSession sees: each deck wrapped so next/previous reach the queue skip logic. */
  val sessionPlayers: List<Player> = players.map { MornicaSessionPlayer(it) }

  var activeDeckIndex: Int = 0
    private set

  /** The single audio focus owner for both decks; lives as long as the decks, with or without an Activity. */
  val focus = MornicaAudioFocus(context, players) { activePlayer }

  /** Sleep timer lives here (not in the Activity/ViewModel) so it survives backgrounding. */
  val sleepTimer = MornicaSleepTimer(players, { activePlayer })

  private var ownerCount = 0
  private var mediaSession: MediaSession? = null

  val activePlayer: ExoPlayer
    get() = players[activeDeckIndex]

  val activeSessionPlayer: Player
    get() = sessionPlayers[activeDeckIndex]

  val hasMediaSession: Boolean
    get() = mediaSession != null

  fun setActiveDeck(index: Int) {
    activeDeckIndex = index.coerceIn(players.indices)
    mediaSession?.player = activeSessionPlayer
  }

  fun attachSession(session: MediaSession) {
    mediaSession = session
    session.player = activeSessionPlayer
  }

  fun detachSession(session: MediaSession) {
    if (mediaSession === session) mediaSession = null
  }

  fun releaseOwner() {
    val shouldRelease = synchronized(lock) {
      check(ownerCount > 0) { "Playback deck owner released more than once." }
      ownerCount -= 1
      if (ownerCount == 0) {
        check(mediaSession == null) { "Detach the MediaSession before releasing playback decks." }
        if (instance === this) instance = null
        true
      } else {
        false
      }
    }
    if (shouldRelease) {
      sleepTimer.release()
      focus.release()
      players.forEach(ExoPlayer::release)
    }
  }

  companion object {
    private val lock = Any()
    private var instance: MornicaPlaybackDecks? = null

    fun acquire(context: Context): MornicaPlaybackDecks = synchronized(lock) {
      (instance ?: MornicaPlaybackDecks(context.applicationContext).also { instance = it })
        .also { it.ownerCount += 1 }
    }
  }
}
