package com.shadowspark.morontomornica.playback

import android.content.Intent
import androidx.media3.common.Player
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService

/**
 * Foreground media service. The session wraps the shared two-deck player holder; the holder keeps
 * the session pointed at whichever deck is active, so the notification follows crossfades.
 */
class MornicaPlaybackService : MediaSessionService() {
  private lateinit var playbackDecks: MornicaPlaybackDecks
  private var mediaSession: MediaSession? = null

  override fun onCreate() {
    super.onCreate()
    playbackDecks = MornicaPlaybackDecks.acquire(this)

    val session = MediaSession.Builder(this, playbackDecks.activeSessionPlayer)
      .setCallback(
        object : MediaSession.Callback {
          override fun onConnect(
            session: MediaSession,
            controller: MediaSession.ControllerInfo,
          ): MediaSession.ConnectionResult {
            if (
              !PlaybackPolicies.shouldAcceptController(
                controllerUid = controller.uid,
                ownUid = android.os.Process.myUid(),
                isTrusted = controller.isTrusted,
              )
            ) {
              return MediaSession.ConnectionResult.reject()
            }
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
    // Register the session with the service right away so the default notification manager
    // watches it and promotes the service to the foreground when playback starts, even before
    // any controller has bound.
    addSession(session)
  }

  override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? =
    mediaSession

  override fun onTaskRemoved(rootIntent: Intent?) {
    val player = playbackDecks.activePlayer
    if (
      PlaybackPolicies.shouldStopServiceOnTaskRemoved(
        playWhenReady = player.playWhenReady,
        playbackState = player.playbackState,
        mediaItemCount = player.mediaItemCount,
      )
    ) {
      stopSelf()
    }
  }

  override fun onDestroy() {
    mediaSession?.let { session ->
      removeSession(session)
      playbackDecks.detachSession(session)
      session.release()
    }
    mediaSession = null
    if (::playbackDecks.isInitialized) playbackDecks.releaseOwner()
    super.onDestroy()
  }
}
