package com.shadowspark.morontomornica.playback

import androidx.media3.common.Player
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

class MornicaPlaybackService : MediaSessionService() {
  private lateinit var playbackDecks: MornicaPlaybackDecks
  private var mediaSession: MediaSession? = null

  override fun onCreate() {
    super.onCreate()
    playbackDecks = MornicaPlaybackDecks.acquire(this)

    val session = MediaSession.Builder(this, playbackDecks.activePlayer)
      .setCallback(
        object : MediaSession.Callback {
          override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
          ): MediaSession.ConnectionResult {
            val playerCommands =
              MediaSession.ConnectionResult.DEFAULT_PLAYER_COMMANDS.buildUpon()
                .remove(Player.COMMAND_SET_MEDIA_ITEM)
                .remove(Player.COMMAND_CHANGE_MEDIA_ITEMS)
                .build()
            return MediaSession.ConnectionResult.accept(
              MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS,
              playerCommands,
            )
          }
        },
      )
      .build()
    mediaSession = session
    playbackDecks.attachSession(session)
  }

  override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
    mediaSession

  override fun onDestroy() {
    mediaSession?.let { session ->
      playbackDecks.detachSession(session)
      session.release()
    }
    mediaSession = null
    if (::playbackDecks.isInitialized) playbackDecks.releaseOwner()
    super.onDestroy()
  }
}
