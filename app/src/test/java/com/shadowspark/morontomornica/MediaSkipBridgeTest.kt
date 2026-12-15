package com.shadowspark.morontomornica

import androidx.media3.common.Player
import com.shadowspark.morontomornica.playback.MediaSkipBridge
import com.shadowspark.morontomornica.playback.MornicaSessionPlayer
import com.shadowspark.morontomornica.playback.QueueSkipHandler
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaSkipBridgeTest {
  private class Recorder : QueueSkipHandler {
    val calls = mutableListOf<String>()

    override fun onSkipNext() {
      calls += "next"
    }

    override fun onSkipPrevious() {
      calls += "previous"
    }
  }

  @After
  fun detach() {
    MediaSkipBridge.handler = null
  }

  @Test
  fun bridge_routesNextAndPreviousToTheAttachedHandler() {
    val recorder = Recorder()
    MediaSkipBridge.handler = recorder
    assertTrue(MediaSkipBridge.skipNext())
    assertTrue(MediaSkipBridge.skipPrevious())
    assertTrue(MediaSkipBridge.skipNext())
    assertEquals(listOf("next", "previous", "next"), recorder.calls)
  }

  @Test
  fun bridge_withoutHandlerDropsSkipsAndReportsFalse() {
    MediaSkipBridge.handler = null
    assertFalse(MediaSkipBridge.skipNext())
    assertFalse(MediaSkipBridge.skipPrevious())
  }

  @Test
  fun skipCommandList_coversNextPreviousAndMediaItemVariants() {
    assertEquals(
      setOf(
        Player.COMMAND_SEEK_TO_NEXT,
        Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
        Player.COMMAND_SEEK_TO_PREVIOUS,
        Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM,
      ),
      MornicaSessionPlayer.SKIP_COMMANDS.toSet(),
    )
  }
}
