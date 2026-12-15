package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.domain.MusicoletEngine
import com.shadowspark.morontomornica.model.OfflineTrack
import com.shadowspark.morontomornica.model.TrackSourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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

  @Test
  fun importTrackId_isStableSha256AndCannotClashWithLegacyIds() {
    val uri = "content://com.android.providers.media.documents/document/audio%3A42"
    val id = MusicoletEngine.importTrackId(uri)
    assertEquals(id, MusicoletEngine.importTrackId(uri))
    assertTrue(id.matches(Regex("device-[0-9a-f]{24}")))
    val legacy = "device-" + uri.hashCode()
    assertTrue(legacy.length < id.length)
    assertTrue(id != MusicoletEngine.importTrackId(uri + "x"))
  }

  @Test
  fun reimportOfLegacyTrack_isStillDeduped_byUri() {
    val uri = "content://docs/audio/7"
    val legacy = OfflineTrack(
      id = "device-" + uri.hashCode(), title = "Song", artist = "A", album = "B", folderName = "Device Audio",
      durationMs = 1_000L, uri = uri, releaseYear = 2026, sourceType = TrackSourceType.DEVICE,
    )
    val reimport = legacy.copy(id = MusicoletEngine.importTrackId(uri))
    assertTrue(MusicoletEngine.dedupeImportedTracks(listOf(legacy), listOf(reimport)).isEmpty())
  }
}
