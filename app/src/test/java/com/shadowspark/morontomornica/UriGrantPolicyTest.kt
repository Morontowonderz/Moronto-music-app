package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.domain.UriGrantPolicy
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
}
