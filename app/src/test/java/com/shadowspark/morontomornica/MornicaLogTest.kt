package com.shadowspark.morontomornica

import com.shadowspark.morontomornica.domain.MornicaLog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class MornicaLogTest {
  @Test
  fun describe_isClassNameOnly_neverTheMessage() {
    val e = SecurityException("Permission Denial: content://docs/My Private Song.mp3")
    assertEquals(" (SecurityException)", MornicaLog.describe(e))
    assertFalse(MornicaLog.describe(e).contains("Private"))
    assertEquals("", MornicaLog.describe(null))
  }
}
