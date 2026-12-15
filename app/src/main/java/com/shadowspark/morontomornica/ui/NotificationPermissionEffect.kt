package com.shadowspark.morontomornica.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.shadowspark.morontomornica.playback.PlaybackPolicies

/**
 * Requests POST_NOTIFICATIONS once (API 33+) the first time music is playing after onboarding.
 * Playback never waits on the answer; denying only hides the media notification.
 */
@Composable
fun NotificationPermissionEffect(playingAfterOnboarding: Boolean) {
  val context = LocalContext.current
  var asked by rememberSaveable { mutableStateOf(false) }
  val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
  LaunchedEffect(playingAfterOnboarding) {
    if (!playingAfterOnboarding) return@LaunchedEffect
    val granted = Build.VERSION.SDK_INT < PlaybackPolicies.NOTIFICATION_PERMISSION_MIN_SDK ||
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
      PackageManager.PERMISSION_GRANTED
    if (PlaybackPolicies.shouldRequestNotificationPermission(Build.VERSION.SDK_INT, granted, asked)) {
      asked = true
      launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
  }
}
