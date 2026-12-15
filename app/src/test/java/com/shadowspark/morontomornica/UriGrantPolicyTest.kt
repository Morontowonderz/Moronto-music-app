package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.domain.GrantCapStatus
import com.shadowspark.morontomornica.domain.UriGrantPolicy
import com.shadowspark.morontomornica.model.OfflineTrack
import com.shadowspark.morontomornica.model.TrackSourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UriGrantPolicyTest {
  @Test
  fun staleTrackIds_flagsContentUrisWithoutPersistedGrant() {
    val tracks = listOf(
      "a" to "content://docs/a",
      "b" to "content://docs/b",
      "c" to "android.resource://pkg/raw/x",
    )
    assertEquals(setOf("b"), UriGrantPolicy.staleTrackIds(tracks, setOf("content://docs/a")))
    assertEquals(setOf("a", "b"), UriGrantPolicy.staleTrackIds(tracks, emptySet()))
  }

  @Test
  fun shouldReleaseGrant_onlyWhenNoOtherTrackUsesTheUri() {
    assertTrue(UriGrantPolicy.shouldReleaseGrant("content://docs/a", listOf("content://docs/b")))
    assertFalse(UriGrantPolicy.shouldReleaseGrant("content://docs/a", listOf("content://docs/a")))
    assertFalse(UriGrantPolicy.shouldReleaseGrant("file:///x", emptyList()))
  }

  @Test
  fun staleTrackIds_flagsNothingWhenGrantListCouldNotBeRead() {
    val tracks = listOf("a" to "content://docs/a", "b" to "content://docs/b")
    assertEquals(emptySet<String>(), UriGrantPolicy.staleTrackIds(tracks, null))
  }

  private fun device(id: String, uri: String, key: String? = null, flagged: Boolean = false) = OfflineTrack(
    id = id, title = id, artist = "A", album = "B", folderName = "F", durationMs = 1_000L, uri = uri,
    releaseYear = 2026, sourceType = TrackSourceType.DEVICE, contentKey = key, needsReimport = flagged,
  )

  @Test
  fun persistedGrantLimit_is128UpToApi29And512From30() {
    assertEquals(128, UriGrantPolicy.persistedGrantLimit(26))
    assertEquals(128, UriGrantPolicy.persistedGrantLimit(29))
    assertEquals(512, UriGrantPolicy.persistedGrantLimit(30))
    assertEquals(512, UriGrantPolicy.persistedGrantLimit(36))
  }

  @Test
  fun grantCapStatus_warnsFromNinetyPercentAndFlagsTheLimit() {
    assertEquals(GrantCapStatus.OK, UriGrantPolicy.grantCapStatus(0, 29))
    assertEquals(GrantCapStatus.OK, UriGrantPolicy.grantCapStatus(115, 29)) // 115*10 = 1150 < 1152
    assertEquals(GrantCapStatus.NEAR_LIMIT, UriGrantPolicy.grantCapStatus(116, 29))
    assertEquals(GrantCapStatus.NEAR_LIMIT, UriGrantPolicy.grantCapStatus(127, 29))
    assertEquals(GrantCapStatus.AT_LIMIT, UriGrantPolicy.grantCapStatus(128, 29))
    assertEquals(GrantCapStatus.OK, UriGrantPolicy.grantCapStatus(460, 30))
    assertEquals(GrantCapStatus.NEAR_LIMIT, UriGrantPolicy.grantCapStatus(461, 30))
    assertEquals(GrantCapStatus.AT_LIMIT, UriGrantPolicy.grantCapStatus(512, 34))
    // 128 grants is fine on Android 11+.
    assertEquals(GrantCapStatus.OK, UriGrantPolicy.grantCapStatus(128, 30))
  }

  @Test
  fun markNeedsReimport_flagsStaleTracksAndRemovesNothing() {
    val tracks = listOf(device("a", "content://docs/a"), device("b", "content://docs/b"))
    val stale = UriGrantPolicy.staleTrackIds(tracks.map { it.id to it.uri }, setOf("content://docs/a"))
    val marked = UriGrantPolicy.markNeedsReimport(tracks, stale)
    assertEquals(listOf("a", "b"), marked.map { it.id })
    assertFalse(marked[0].needsReimport)
    assertTrue(marked[1].needsReimport)
    assertEquals("content://docs/b", marked[1].uri)
  }

  @Test
  fun markNeedsReimport_marksNothingWhenGrantListCouldNotBeRead() {
    val tracks = listOf(device("a", "content://docs/a"), device("b", "content://docs/b"))
    val stale = UriGrantPolicy.staleTrackIds(tracks.map { it.id to it.uri }, null)
    assertEquals(tracks, UriGrantPolicy.markNeedsReimport(tracks, stale))
  }

  @Test
  fun reconcileReimports_restoresFlaggedTrackInPlaceKeepingItsId() {
    val existing = listOf(
      device("a", "content://docs/a", key = "a.mp3|10|1000", flagged = true),
      device("b", "content://docs/b"),
    )
    val incoming = listOf(
      device("new-a", "content://other/a", key = "a.mp3|10|1000"),
      device("c", "content://docs/c"),
    )
    val res = UriGrantPolicy.reconcileReimports(existing, incoming)
    assertEquals(setOf("a"), res.restoredIds)
    assertEquals(listOf("a", "b"), res.tracks.map { it.id })
    assertEquals("content://other/a", res.tracks[0].uri)
    assertFalse(res.tracks[0].needsReimport)
    assertEquals(listOf("c"), res.remainingIncoming.map { it.id })
  }

  @Test
  fun reconcileReimports_sameUriRestoresAndUnflaggedTracksAreUntouched() {
    val existing = listOf(device("a", "content://docs/a", flagged = true), device("b", "content://docs/b"))
    val res = UriGrantPolicy.reconcileReimports(existing, listOf(device("a2", "content://docs/a"), device("b2", "content://docs/b")))
    assertEquals(setOf("a"), res.restoredIds)
    // b was never flagged, so its duplicate is left for the normal dedupe step.
    assertEquals(listOf("b2"), res.remainingIncoming.map { it.id })
    val none = UriGrantPolicy.reconcileReimports(listOf(device("b", "content://docs/b")), listOf(device("x", "content://docs/x")))
    assertTrue(none.restoredIds.isEmpty())
    assertEquals(listOf("x"), none.remainingIncoming.map { it.id })
  }
}
