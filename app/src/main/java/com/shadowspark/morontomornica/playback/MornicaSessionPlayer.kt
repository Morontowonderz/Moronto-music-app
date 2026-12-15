package com.shadowspark.morontomornica.playback

import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player

/**
 * Wraps one deck for the MediaSession. Each deck only ever holds a single item, so on its own the
 * session could not skip. This wrapper advertises next/previous and sends them to the app's queue
 * skip logic (same path as the in-app buttons, including crossfade). Everything else, including
 * audio focus and play/pause, is delegated to the real deck untouched.
 */
class MornicaSessionPlayer(
  player: Player,
  private val bridge: MediaSkipBridge = MediaSkipBridge,
) : ForwardingPlayer(player) {

  override fun getAvailableCommands(): Player.Commands = withSkipCommands(super.getAvailableCommands())

  override fun isCommandAvailable(command: Int): Boolean =
    command in SKIP_COMMANDS || super.isCommandAvailable(command)

  override fun hasNextMediaItem(): Boolean = true

  override fun hasPreviousMediaItem(): Boolean = true

  override fun seekToNext() {
    bridge.skipNext()
  }

  override fun seekToNextMediaItem() {
    bridge.skipNext()
  }

  override fun seekToPrevious() {
    bridge.skipPrevious()
  }

  override fun seekToPreviousMediaItem() {
    bridge.skipPrevious()
  }

  companion object {
    val SKIP_COMMANDS: List<Int> = listOf(
      Player.COMMAND_SEEK_TO_NEXT,
      Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
      Player.COMMAND_SEEK_TO_PREVIOUS,
      Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM,
    )

    fun withSkipCommands(commands: Player.Commands): Player.Commands =
      commands.buildUpon()
        .add(Player.COMMAND_SEEK_TO_NEXT)
        .add(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
        .add(Player.COMMAND_SEEK_TO_PREVIOUS)
        .add(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
        .build()
  }
}
