package com.shadowspark.morontomornica.ui

import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shadowspark.morontomornica.R
import com.shadowspark.morontomornica.domain.MusicoletUiState
import com.shadowspark.morontomornica.model.EQ_PRESETS
import com.shadowspark.morontomornica.model.MAX_QUEUES
import com.shadowspark.morontomornica.model.TrackSourceType
import kotlinx.coroutines.launch

// Locked Moronto design tokens (onboarding only).
private val OnboardingMidnight = Color(0xFF071321)
private val OnboardingSlateHeader = Color(0xFF0B1727)
private val OnboardingSlateCard = Color(0xFF14243A)
private val OnboardingSlateElevated = Color(0xFF1B2F4D)
private val OnboardingBorder = Color(0xFF24344D)
private val OnboardingEmerald = Color(0xFF12D9A1)
private val OnboardingCyan = Color(0xFF20B6EB)
private val OnboardingTextLight = Color(0xFFF4FAFE)
private val OnboardingTextMuted = Color(0xFFA5B6CA)
private val OnboardingAmberStart = Color(0xFFFFBE55)
private val OnboardingAmberEnd = Color(0xFFEA580C)
private val OnEmerald = Color(0xFF04130E)
private val OnAmber = Color(0xFF1B1203)

private val ContainerRadius = 24.dp
private val ControlRadius = 12.dp
private val MinTouchTarget = 48.dp

/** Pure step arithmetic for the onboarding pager, kept free of Compose so it is unit-testable. */
object OnboardingSteps {
  const val COUNT = 3

  fun clamp(index: Int): Int = index.coerceIn(0, COUNT - 1)

  fun next(index: Int): Int = clamp(clamp(index) + 1)

  fun previous(index: Int): Int = clamp(clamp(index) - 1)

  fun isFirst(index: Int): Boolean = clamp(index) == 0

  fun isLast(index: Int): Boolean = clamp(index) == COUNT - 1

  fun stepLabel(index: Int): String = "Step ${clamp(index) + 1} / $COUNT"

  fun primaryLabel(index: Int): String = if (isLast(index)) "Start listening" else "Next"
}

/**
 * Full-screen, swipeable 3-step onboarding. It is drawn inside the activity window (not a Dialog)
 * so system-bar insets are applied and the Back / Next / Skip controls are never hidden under the
 * navigation bar.
 */
@Composable
fun OnboardingScreen(
  state: MusicoletUiState,
  onImportAudio: () -> Unit,
  onPickEqPreset: (String) -> Unit,
  onFinish: () -> Unit,
) {
  val pagerState = rememberPagerState(pageCount = { OnboardingSteps.COUNT })
  val scope = rememberCoroutineScope()
  val context = LocalContext.current
  // Reduced motion: when the system animator duration scale is 0, jump instead of animating.
  val reduceMotion = remember {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
  }
  val page = pagerState.currentPage

  fun goTo(target: Int) {
    val clamped = OnboardingSteps.clamp(target)
    scope.launch {
      if (reduceMotion) pagerState.scrollToPage(clamped) else pagerState.animateScrollToPage(clamped)
    }
  }

  BackHandler(enabled = true) {
    if (!OnboardingSteps.isFirst(page)) goTo(OnboardingSteps.previous(page))
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(OnboardingMidnight)
      // Swallow taps so nothing underneath the overlay can be touched during onboarding.
      .clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = {},
      ),
  ) {
    Image(
      painter = painterResource(R.drawable.onboarding_bg),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colorStops = arrayOf(
              0.0f to OnboardingMidnight.copy(alpha = 0.85f),
              0.5f to OnboardingMidnight.copy(alpha = 0.70f),
              1.0f to OnboardingMidnight.copy(alpha = 0.85f),
            ),
          ),
        ),
    )

    Column(
      modifier = Modifier
        .fillMaxSize()
        .safeDrawingPadding()
        .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(ContainerRadius))
          .background(OnboardingSlateHeader.copy(alpha = 0.88f))
          .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text("Welcome to Moronto Music", color = OnboardingEmerald, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
          Text(OnboardingSteps.stepLabel(page), color = OnboardingCyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        if (!OnboardingSteps.isLast(page)) {
          TextButton(
            onClick = onFinish,
            shape = RoundedCornerShape(ControlRadius),
            modifier = Modifier
              .heightIn(min = MinTouchTarget)
              .semantics { contentDescription = "Skip onboarding" },
          ) {
            Text("Skip", color = OnboardingTextMuted, fontWeight = FontWeight.Bold)
          }
        }
      }

      HorizontalPager(
        state = pagerState,
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
      ) { index ->
        Column(
          modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          when (index) {
            0 -> ImportStep(state = state, onImportAudio = onImportAudio)
            1 -> SoundStep(state = state, onPickEqPreset = onPickEqPreset)
            else -> PlaybackStep()
          }
        }
      }

      PageDots(current = page, onSelect = { goTo(it) })
      Spacer(modifier = Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (OnboardingSteps.isFirst(page)) {
          Spacer(modifier = Modifier.width(96.dp))
        } else {
          OutlinedButton(
            onClick = { goTo(OnboardingSteps.previous(page)) },
            shape = RoundedCornerShape(ControlRadius),
            border = BorderStroke(1.dp, OnboardingBorder),
            modifier = Modifier
              .width(96.dp)
              .height(52.dp)
              .semantics { contentDescription = "Back to previous step" },
          ) {
            Text("Back", color = OnboardingTextLight, fontWeight = FontWeight.Bold)
          }
        }
        if (OnboardingSteps.isLast(page)) {
          // Amber gradient is reserved for this primary call to action.
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .weight(1f)
              .height(52.dp)
              .clip(RoundedCornerShape(ControlRadius))
              .background(Brush.horizontalGradient(listOf(OnboardingAmberStart, OnboardingAmberEnd)))
              .clickable(
                role = Role.Button,
                onClickLabel = "Finish onboarding and open the library",
                onClick = onFinish,
              ),
          ) {
            Text(OnboardingSteps.primaryLabel(page), color = OnAmber, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
          }
        } else {
          Button(
            onClick = { goTo(OnboardingSteps.next(page)) },
            colors = ButtonDefaults.buttonColors(containerColor = OnboardingEmerald, contentColor = OnEmerald),
            shape = RoundedCornerShape(ControlRadius),
            modifier = Modifier
              .weight(1f)
              .height(52.dp)
              .semantics { contentDescription = "Next step" },
          ) {
            Text(OnboardingSteps.primaryLabel(page), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
          }
        }
      }
    }
  }
}

@Composable
private fun ImportStep(state: MusicoletUiState, onImportAudio: () -> Unit) {
  val bundled = state.tracks.count { it.sourceType == TrackSourceType.BUNDLED }
  StepTitle("1. Import your offline music")
  StepBody("Afrobeats, Amapiano, Highlife, Gospel: bring your own files. No data, no wahala.")
  Button(
    onClick = onImportAudio,
    colors = ButtonDefaults.buttonColors(containerColor = OnboardingEmerald, contentColor = OnEmerald),
    shape = RoundedCornerShape(ControlRadius),
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = MinTouchTarget),
  ) {
    Icon(Icons.Rounded.CreateNewFolder, contentDescription = null)
    Spacer(modifier = Modifier.width(8.dp))
    Text("Select Local Audio Files (${state.tracks.size} in library)", fontWeight = FontWeight.Bold)
  }
  BulletCard(
    listOf(
      "Import MP3, WAV, FLAC, M4A or OGG files from your device",
      "$bundled studio tracks come bundled, so you can press play right away",
      "Up to $MAX_QUEUES queues remember where you stopped, so you can resume later",
    ),
  )
}

@Composable
private fun SoundStep(state: MusicoletUiState, onPickEqPreset: (String) -> Unit) {
  StepTitle("2. Shape your sound")
  StepBody("Pick a preset and hear your music the way you like it. You can change it any time.")
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    EQ_PRESETS.chunked(3).forEach { rowPresets ->
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        rowPresets.forEach { preset ->
          val selected = state.equalizer.presetId == preset.id
          Surface(
            onClick = { onPickEqPreset(preset.id) },
            shape = RoundedCornerShape(ControlRadius),
            color = if (selected) OnboardingSlateElevated else OnboardingSlateCard,
            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) OnboardingEmerald else OnboardingBorder),
            modifier = Modifier
              .weight(1f)
              .heightIn(min = MinTouchTarget)
              .semantics {
                contentDescription = "${preset.name} equalizer preset" + if (selected) ", selected" else ""
              },
          ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp)) {
              Text(
                preset.name,
                color = if (selected) OnboardingEmerald else OnboardingTextLight,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
              )
            }
          }
        }
        repeat(3 - rowPresets.size) { Spacer(modifier = Modifier.weight(1f)) }
      }
    }
  }
  BulletCard(
    listOf(
      "10-band equalizer with ${EQ_PRESETS.size} presets, from Afrobeats Bass to Flat",
      "Equal-power crossfade between tracks, adjustable from 0 to 12 seconds",
      "Synced .lrc lyrics, editable tags and 4 colour themes",
    ),
  )
}

@Composable
private fun PlaybackStep() {
  StepTitle("3. Listen your way")
  StepBody("No sign-up, no cloud. Your music, your phone.")
  BulletCard(
    listOf(
      "Guest mode: no account or sign-in is needed to use the app",
      "Playback runs through a media session service for background listening",
      "Set a sleep timer and let the music stop on its own",
    ),
  )
}

@Composable
private fun StepTitle(text: String) {
  Text(text, color = OnboardingTextLight, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
}

@Composable
private fun StepBody(text: String) {
  Text(text, color = OnboardingTextMuted, fontSize = 14.sp)
}

@Composable
private fun BulletCard(lines: List<String>) {
  Surface(
    shape = RoundedCornerShape(ContainerRadius),
    color = OnboardingSlateCard.copy(alpha = 0.90f),
    border = BorderStroke(1.dp, OnboardingBorder),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      lines.forEach { line ->
        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Box(
            modifier = Modifier
              .padding(top = 6.dp)
              .size(8.dp)
              .clip(CircleShape)
              .background(OnboardingEmerald),
          )
          Text(line, color = OnboardingTextLight, fontSize = 14.sp)
        }
      }
    }
  }
}

/** Page dots double as a tap fallback: each dot is a 48dp tab-role target. */
@Composable
private fun PageDots(current: Int, onSelect: (Int) -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .semantics { contentDescription = "Onboarding progress, step ${current + 1} of ${OnboardingSteps.COUNT}" },
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    repeat(OnboardingSteps.COUNT) { index ->
      val active = index == current
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(MinTouchTarget)
          .clickable(
            role = Role.Tab,
            onClickLabel = "Go to step ${index + 1}",
            onClick = { onSelect(index) },
          )
          .semantics {
            contentDescription = "Step ${index + 1} of ${OnboardingSteps.COUNT}" + if (active) ", current" else ""
          },
      ) {
        Box(
          modifier = Modifier
            .height(8.dp)
            .width(if (active) 24.dp else 8.dp)
            .clip(CircleShape)
            .background(if (active) OnboardingEmerald else OnboardingTextMuted.copy(alpha = 0.5f)),
        )
      }
    }
  }
}
