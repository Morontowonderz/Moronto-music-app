package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.playback.PlaybackPolicies
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ControllerAccessTest {
  private val ownUid = 10_499

  @Test
  fun acceptsTrustedControllers() {
    assertTrue(PlaybackPolicies.shouldAcceptController(controllerUid = 1_000, ownUid = ownUid, isTrusted = true))
  }

  @Test
  fun acceptsOurOwnProcessUid() {
    assertTrue(PlaybackPolicies.shouldAcceptController(controllerUid = ownUid, ownUid = ownUid, isTrusted = false))
  }

  @Test
  fun rejectsUntrustedOtherUids_whatever_theyClaimToBeCalled() {
    // The decision takes no package name at all, so a caller claiming "com.android.systemui", our
    // package or the legacy placeholder gets no extra access: only uid and isTrusted count.
    assertFalse(PlaybackPolicies.shouldAcceptController(controllerUid = 10_777, ownUid = ownUid, isTrusted = false))
    assertFalse(PlaybackPolicies.shouldAcceptController(controllerUid = 0, ownUid = ownUid, isTrusted = false))
  }
}
