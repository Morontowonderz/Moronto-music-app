package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.domain.MusicoletEngine
import com.shadowspark.morontomornica.model.OfflineTrack
import com.shadowspark.morontomornica.model.TrackSourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ImportDedupeTest {
  private fun device(id: String, key: String?) = OfflineTrack(
    id = id,
    title = id,
    artist = "a",
    album = "b",
    folderName = "Device Audio",
    durationMs = 200_000L,
    uri = "content://x/" + id,
    releaseYear = 2026,
    sourceType = TrackSourceType.DEVICE,
    contentKey = key,
  )

  @Test
  fun contentKey_normalisesNameAndNeedsAllParts() {
    assertEquals("my love.mp3|5000000|333", MusicoletEngine.importContentKey("  My Love.MP3 ", 5_000_000L, 333_900L))
    assertNull(MusicoletEngine.importContentKey(null, 5_000_000L, 333_900L))
    assertNull(MusicoletEngine.importContentKey("  ", 5_000_000L, 333_900L))
    assertNull(MusicoletEngine.importContentKey("a.mp3", null, 333_900L))
    assertNull(MusicoletEngine.importContentKey("a.mp3", 0L, 333_900L))
    assertNull(MusicoletEngine.importContentKey("a.mp3", 5_000_000L, null))
  }

  @Test
  fun dedupe_dropsSameUriSameContentAndRepeatsInBatch() {
    val existing = listOf(device("device-1", "song.mp3|10|200"), device("device-2", null))
    val incoming = listOf(
      device("device-1", null), // same URI id
      device("device-9", "song.mp3|10|200"), // same file via another provider
      device("device-3", "new.mp3|11|180"),
      device("device-4", "new.mp3|11|180"), // repeated in this batch
      device("device-5", null), // unknown content: kept, URI is new
    )
    val kept = MusicoletEngine.dedupeImportedTracks(existing, incoming)
    assertEquals(listOf("device-3", "device-5"), kept.map { it.id })
  }
}
