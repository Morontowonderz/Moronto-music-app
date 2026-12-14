package com.shadowspark.morontomornica

import androidx.media3.session.MediaSession
import com.shadowspark.morontomornica.playback.PlaybackPolicies
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ControllerAccessTest {
  private val own = "com.shadowspark.morontomornica"

  @Test
  fun acceptsOwnTrustedSystemUiAndLegacyPlatformControllers() {
    assertTrue(PlaybackPolicies.shouldAcceptController(own, own, isTrusted = false))
    assertTrue(PlaybackPolicies.shouldAcceptController("com.android.bluetooth", own, isTrusted = true))
    assertTrue(PlaybackPolicies.shouldAcceptController("com.android.systemui", own, isTrusted = false))
    assertTrue(PlaybackPolicies.shouldAcceptController(PlaybackPolicies.LEGACY_CONTROLLER_PACKAGE, own, isTrusted = false))
  }

  @Test
  fun rejectsUntrustedThirdPartyApps() {
    assertFalse(PlaybackPolicies.shouldAcceptController("com.example.snoop", own, isTrusted = false))
    assertFalse(PlaybackPolicies.shouldAcceptController("", own, isTrusted = false))
  }

  @Test
  fun legacyPlaceholderMatchesMedia3() {
    assertEquals(MediaSession.ControllerInfo.LEGACY_CONTROLLER_PACKAGE_NAME, PlaybackPolicies.LEGACY_CONTROLLER_PACKAGE)
  }
}
