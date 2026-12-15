package com.shadowspark.morontomornica.domain

import com.shadowspark.morontomornica.model.OfflineTrack

enum class GrantCapStatus { OK, NEAR_LIMIT, AT_LIMIT }

data class ReimportResult(
  /** Existing tracks, with re-imported ones pointing at the new URI and no longer flagged. */
  val tracks: List<OfflineTrack>,
  val restoredIds: Set<String>,
  /** Incoming files that did not match a flagged track (still to be deduped and added). */
  val remainingIncoming: List<OfflineTrack>,
)

/** Pure rules for persisted SAF read grants on imported files (no Android types, unit-tested). */
object UriGrantPolicy {
  /**
   * Imported tracks whose content:// URI no longer has a persisted read grant (revoked, lost after a
   * restore, or never persisted because the grant limit was hit). Non-content URIs are left alone.
   * A null grant list (the read failed) means nothing is flagged.
   */
  fun staleTrackIds(tracks: List<Pair<String, String>>, persistedReadUris: Set<String>?): Set<String> =
    if (persistedReadUris == null) {
      // The grant list could not be read: never guess. Pruning (and re-saving the library) on a
      // failed read would wipe every import.
      emptySet()
    } else tracks
      .filter { (_, uri) -> uri.startsWith("content://") && uri !in persistedReadUris }
      .map { it.first }
      .toSet()

  /**
   * Android keeps a limited number of persisted URI grants per app and silently drops the oldest
   * when more are taken: 128 up to Android 10 (API 29), 512 from Android 11 (API 30).
   */
  fun persistedGrantLimit(sdkInt: Int): Int = if (sdkInt >= 30) 512 else 128

  /** NEAR_LIMIT from 90% of the limit; AT_LIMIT once the count reaches it (older grants may be gone). */
  fun grantCapStatus(persistedCount: Int, sdkInt: Int): GrantCapStatus {
    val limit = persistedGrantLimit(sdkInt)
    return when {
      persistedCount >= limit -> GrantCapStatus.AT_LIMIT
      persistedCount * 10 >= limit * 9 -> GrantCapStatus.NEAR_LIMIT
      else -> GrantCapStatus.OK
    }
  }

  /** Flag the given tracks as needing re-import. Nothing is removed. */
  fun markNeedsReimport(tracks: List<OfflineTrack>, staleIds: Set<String>): List<OfflineTrack> =
    if (staleIds.isEmpty()) tracks
    else tracks.map { if (it.id in staleIds && !it.needsReimport) it.copy(needsReimport = true) else it }

  /**
   * A newly picked file that matches a flagged track (same URI, same content key, or same id) restores
   * that track in place: same id, new URI, flag cleared, so playlists and favourites keep pointing at it.
   */
  fun reconcileReimports(existing: List<OfflineTrack>, incoming: List<OfflineTrack>): ReimportResult {
    val flagged = existing.filter { it.needsReimport }
    if (flagged.isEmpty()) return ReimportResult(existing, emptySet(), incoming)
    val replacements = mutableMapOf<String, OfflineTrack>()
    val remaining = mutableListOf<OfflineTrack>()
    for (t in incoming) {
      val match = flagged.firstOrNull { f ->
        f.id !in replacements &&
          (f.uri == t.uri || f.id == t.id || (f.contentKey != null && f.contentKey == t.contentKey))
      }
      if (match == null) remaining += t
      else replacements[match.id] = match.copy(uri = t.uri, contentKey = t.contentKey ?: match.contentKey, needsReimport = false)
    }
    return ReimportResult(existing.map { replacements[it.id] ?: it }, replacements.keys.toSet(), remaining)
  }

  /** Release the grant only when no remaining track still plays from the same URI. */
  fun shouldReleaseGrant(removedUri: String, remainingTrackUris: Collection<String>): Boolean =
    removedUri.startsWith("content://") && removedUri !in remainingTrackUris
}
