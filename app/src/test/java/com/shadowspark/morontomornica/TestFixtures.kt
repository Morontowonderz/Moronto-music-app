package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.model.CustomPlaylist
import com.shadowspark.morontomornica.model.OfflineTrack
import com.shadowspark.morontomornica.model.PlaybackQueue
import com.shadowspark.morontomornica.model.TrackSourceType

// Test-only fixtures (the app no longer ships bundled demo tracks or audio).
const val SAMPLE_DURATION_MS = 2_000L

fun sampleTracks(): List<OfflineTrack> {
  val uri = "content://test.fixture/audio/sample.wav"
  return listOf(
    OfflineTrack(
      id = "track-eko-neon",
      title = "Eko Neon Pulse",
      artist = "Teniola Blaze",
      album = "Lagos Midnight Sessions",
      folderName = "Afrobeats",
      durationMs = SAMPLE_DURATION_MS,
      uri = uri,
      releaseYear = 2026,
      sourceType = TrackSourceType.BUNDLED,
      lyricsText = """
        [00:00.00] Third Mainland bridge lights reflecting on the water
        [00:05.00] Midnight rhythm rolling through Victoria Island
        [00:10.00] Zero data needed when the bassline hits the speakers
        [00:16.00] Moronto Music groove, keep the queue alive
        [00:22.00] Eko never sleeps, turn the dial up one more time
      """.trimIndent(),
    ),
    OfflineTrack(
      id = "track-lekki-logdrum",
      title = "Lekki Sunrise Log-Drum",
      artist = "Kofi & The LogDrums",
      album = "Amapiano Pilot Tapes",
      folderName = "Amapiano",
      durationMs = SAMPLE_DURATION_MS,
      uri = uri,
      releaseYear = 2025,
      sourceType = TrackSourceType.BUNDLED,
      lyricsText = """
        [00:00.00] Early morning breeze off the Lekki coast
        [00:07.00] Log-drums knocking steady in the back seat
        [00:14.00] Save the queue, switch the groove, never lose your spot
        [00:21.00] Pure offline percussion for the morning commute
      """.trimIndent(),
    ),
    OfflineTrack(
      id = "track-grace-overflow",
      title = "Grace Overflow (Choir Live)",
      artist = "Korede Worship",
      album = "Sunday Sanctuary Tapes",
      folderName = "Gospel",
      durationMs = SAMPLE_DURATION_MS,
      uri = uri,
      releaseYear = 2026,
      sourceType = TrackSourceType.BUNDLED,
      lyricsText = """
        [00:00.00] Morning harmonies rising across the hall
        [00:08.00] Grateful hearts singing loud with zero cloud buffer
        [00:16.00] Lift the chorus higher in crystal offline clarity
      """.trimIndent(),
    ),
    OfflineTrack(
      id = "track-yaba-strings",
      title = "Yaba Midnight Strings",
      artist = "Zainab Soul",
      album = "Afro-Soul Showcase",
      folderName = "Afrobeats",
      durationMs = SAMPLE_DURATION_MS,
      uri = uri,
      releaseYear = 2024,
      sourceType = TrackSourceType.BUNDLED,
      lyricsText = """
        [00:00.00] Warm acoustic strings over Yaba rooftops
        [00:08.00] Rain tapping softly on the studio window
        [00:16.00] Slow down the tempo, breathe in the melody
      """.trimIndent(),
    ),
    OfflineTrack(
      id = "track-abuja-highlife",
      title = "Abuja Sunset Highlife",
      artist = "Chinedu Brass",
      album = "Golden Palm Collective",
      folderName = "Highlife",
      durationMs = SAMPLE_DURATION_MS,
      uri = uri,
      releaseYear = 2025,
      sourceType = TrackSourceType.BUNDLED,
      lyricsText = """
        [00:00.00] Brass horns echoing across Aso Rock at dusk
        [00:09.00] Classic highlife guitar lines woven into modern drums
      """.trimIndent(),
    ),
    OfflineTrack(
      id = "track-ibadan-groove",
      title = "Ibadan Acoustic Groove",
      artist = "Teniola Blaze",
      album = "Lagos Midnight Sessions",
      folderName = "Afrobeats",
      durationMs = SAMPLE_DURATION_MS,
      uri = uri,
      releaseYear = 2026,
      sourceType = TrackSourceType.BUNDLED,
      lyricsText = "",
    ),
  )
}

val SAMPLE_QUEUES = listOf(
  PlaybackQueue(
    id = "queue-1",
    name = "Queue 1 · Main Mix",
    trackIds = listOf(
      "track-eko-neon",
      "track-lekki-logdrum",
      "track-grace-overflow",
      "track-yaba-strings",
      "track-abuja-highlife",
      "track-ibadan-groove",
    ),
    currentTrackId = "track-eko-neon",
    positionMs = 0L,
  ),
  PlaybackQueue(
    id = "queue-2",
    name = "Queue 2 · Lagos Commute",
    trackIds = listOf("track-lekki-logdrum", "track-eko-neon"),
    currentTrackId = "track-lekki-logdrum",
    positionMs = 0L,
  ),
  PlaybackQueue(
    id = "queue-3",
    name = "Queue 3 · Sunday Praise & Soul",
    trackIds = listOf("track-grace-overflow", "track-yaba-strings", "track-abuja-highlife"),
    currentTrackId = "track-grace-overflow",
    positionMs = 0L,
  ),
)

val SAMPLE_PLAYLISTS = listOf(
  CustomPlaylist(
    id = "pl-roadtrip",
    name = "Roadtrip Essentials",
    trackIds = listOf("track-eko-neon", "track-abuja-highlife"),
  ),
)
