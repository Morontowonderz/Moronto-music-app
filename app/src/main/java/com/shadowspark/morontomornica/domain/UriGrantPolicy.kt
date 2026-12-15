package com.shadowspark.morontomornica.domain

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

  /** Release the grant only when no remaining track still plays from the same URI. */
  fun shouldReleaseGrant(removedUri: String, remainingTrackUris: Collection<String>): Boolean =
    removedUri.startsWith("content://") && removedUri !in remainingTrackUris
}
