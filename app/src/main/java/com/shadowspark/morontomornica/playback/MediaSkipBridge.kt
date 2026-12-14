package com.shadowspark.morontomornica.playback

/** Queue-level skip actions the app owns. The media session routes notification Next/Previous here. */
interface QueueSkipHandler {
  fun onSkipNext()

  fun onSkipPrevious()
}

/**
 * Process-wide hand-off between the media session (service) and the queue logic (ViewModel).
 * Skips are dropped silently when no ViewModel is attached, so a notification tap can never crash.
 */
object MediaSkipBridge {
  @Volatile
  var handler: QueueSkipHandler? = null

  fun skipNext(): Boolean = handler?.also { it.onSkipNext() } != null

  fun skipPrevious(): Boolean = handler?.also { it.onSkipPrevious() } != null
}
