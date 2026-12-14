package com.shadowspark.morontomornica

import android.app.Application
import androidx.core.content.res.ResourcesCompat

class MornicaApplication : Application() {
  override fun onCreate() {
    super.onCreate()
    // Warm the bundled Plus Jakarta Sans faces off the main thread so the first Compose frame
    // finds them in the resource typeface cache instead of decoding them during first draw.
    Thread(
      {
        runCatching { ResourcesCompat.getFont(this, R.font.plusjakartasans_extrabold) }
        runCatching { ResourcesCompat.getFont(this, R.font.plusjakartasans_regular) }
      },
      "mornica-font-warmup",
    ).start()
  }
}
