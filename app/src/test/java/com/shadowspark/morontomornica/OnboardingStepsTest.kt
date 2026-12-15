package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.ui.OnboardingSteps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingStepsTest {
  @Test
  fun stepBounds_neverLeaveZeroToTwo() {
    assertEquals(3, OnboardingSteps.COUNT)
    assertEquals(0, OnboardingSteps.clamp(-5))
    assertEquals(2, OnboardingSteps.clamp(99))
    assertEquals(0, OnboardingSteps.previous(0))
    assertEquals(2, OnboardingSteps.next(2))
  }

  @Test
  fun nextAndPrevious_walkAllThreeStepsInOrder() {
    assertEquals(1, OnboardingSteps.next(0))
    assertEquals(2, OnboardingSteps.next(1))
    assertEquals(1, OnboardingSteps.previous(2))
    assertEquals(0, OnboardingSteps.previous(1))
  }

  @Test
  fun onlyTheFinalStepCompletesOnboarding_withStartListeningLabel() {
    assertTrue(OnboardingSteps.isFirst(0))
    assertFalse(OnboardingSteps.isLast(0))
    assertFalse(OnboardingSteps.isLast(1))
    assertTrue(OnboardingSteps.isLast(2))
    assertEquals("Next", OnboardingSteps.primaryLabel(0))
    assertEquals("Next", OnboardingSteps.primaryLabel(1))
    assertEquals("Start listening", OnboardingSteps.primaryLabel(2))
    assertEquals("Step 1 / 3", OnboardingSteps.stepLabel(0))
    assertEquals("Step 3 / 3", OnboardingSteps.stepLabel(7))
  }
}
