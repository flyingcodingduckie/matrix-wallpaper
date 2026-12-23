package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.MatrixConfig
import com.example.model.MatrixPalette
import com.example.ui.theme.ShareTechMonoFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun MatrixHudOverlay(
  config: MatrixConfig,
  isControlsOpen: Boolean,
  isApplySheetOpen: Boolean,
  isLiveWallpaperActive: Boolean,
  currentFps: Int,
  showZenHint: Boolean,
  statusMessage: String?,
  onSelectPalette: (MatrixPalette) -> Unit,
  onToggleClock: () -> Unit,
  onOpenApplySheet: () -> Unit,
  onTogglePaused: () -> Unit,
  onToggleControls: () -> Unit,
  onEnterZen: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primary = MaterialTheme.colorScheme.primary
  val surface = MaterialTheme.colorScheme.surface
  val onSurface = MaterialTheme.colorScheme.onSurface
  val outline = MaterialTheme.colorScheme.outline

  Box(modifier = modifier.fillMaxSize()) {
    // Optional floating digital clock overlay (stays visible even in Zen mode!)
    AnimatedVisibility(
      visible = config.showClock,
      enter = fadeIn(tween(320)),
      exit = fadeOut(tween(260)),
      modifier = Modifier.align(Alignment.Center).padding(horizontal = 24.dp),
    ) {
      FloatingMatrixClock(
        palette = config.palette,
        primaryColor = primary,
        backgroundColor = config.palette.background,
      )
    }

    // Subtle ephemeral hint when entering Zen mode
    AnimatedVisibility(
      visible = config.isZenMode && showZenHint,
      enter = fadeIn(tween(220)),
      exit = fadeOut(tween(500)),
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(bottom = 28.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = surface.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, outline),
      ) {
        Text(
          text = stringResource(R.string.hud_zen_hint),
          style = MaterialTheme.typography.labelMedium,
          color = onSurface.copy(alpha = 0.85f),
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        )
      }
    }

    // Top Floating HUD Bar
    AnimatedVisibility(
      visible = !config.isZenMode,
      enter = fadeIn(tween(220)) + slideInVertically(tween(260)) { -it / 2 },
      exit = fadeOut(tween(180)) + slideOutVertically(tween(200)) { -it / 2 },
      modifier =
        Modifier.align(Alignment.TopCenter)
          .fillMaxWidth()
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        // Left status pill
        StatusBadge(
          config = config,
          currentFps = currentFps,
          primary = primary,
          surface = surface,
          onSurface = onSurface,
          outline = outline,
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Right floating quick-action bar
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = surface.copy(alpha = 0.80f),
          border = BorderStroke(1.dp, outline),
          tonalElevation = 2.dp,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 2.dp),
          ) {
            IconButton(
              onClick = onToggleClock,
              modifier = Modifier.testTag("hud_clock_button"),
            ) {
              Icon(
                imageVector = if (config.showClock) Icons.Filled.Schedule else Icons.Outlined.Schedule,
                contentDescription = stringResource(R.string.cd_toggle_clock),
                tint = if (config.showClock) primary else onSurface.copy(alpha = 0.82f),
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = onTogglePaused,
              modifier = Modifier.testTag("hud_play_pause_button"),
            ) {
              Icon(
                imageVector = if (config.isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                contentDescription =
                  stringResource(
                    if (config.isPaused) R.string.cd_play_rain else R.string.cd_pause_rain
                  ),
                tint = onSurface,
                modifier = Modifier.size(21.dp),
              )
            }
            IconButton(
              onClick = onToggleControls,
              modifier = Modifier.testTag("hud_controls_button"),
            ) {
              Icon(
                imageVector = if (isControlsOpen) Icons.Filled.Close else Icons.Filled.Tune,
                contentDescription =
                  stringResource(
                    if (isControlsOpen) R.string.cd_close_controls else R.string.cd_open_controls
                  ),
                tint = if (isControlsOpen) primary else onSurface,
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = onEnterZen,
              modifier = Modifier.testTag("hud_zen_button"),
            ) {
              Icon(
                imageVector = Icons.Outlined.VisibilityOff,
                contentDescription = stringResource(R.string.cd_enter_zen),
                tint = onSurface.copy(alpha = 0.80f),
                modifier = Modifier.size(19.dp),
              )
            }
          }
        }
      }
    }

    // Ephemeral feedback toast banner
    AnimatedVisibility(
      visible = statusMessage != null && !config.isZenMode,
      enter = fadeIn(tween(220)) + slideInVertically(tween(240)) { -it / 2 },
      exit = fadeOut(tween(260)),
      modifier =
        Modifier.align(Alignment.TopCenter)
          .windowInsetsPadding(WindowInsets.statusBars)
          .padding(top = 72.dp, start = 16.dp, end = 16.dp),
    ) {
      Surface(
        shape = RoundedCornerShape(50),
        color = surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, primary.copy(alpha = 0.65f)),
        tonalElevation = 6.dp,
        modifier = Modifier.testTag("status_toast_pill"),
      ) {
        Text(
          text = statusMessage.orEmpty(),
          style = MaterialTheme.typography.labelMedium,
          color = onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
      }
    }

    // Bottom Dock: Apply Theme Pill + Quick Theme Switcher Rail
    AnimatedVisibility(
      visible = !config.isZenMode && !isControlsOpen && !isApplySheetOpen,
      enter = fadeIn(tween(240)) + slideInVertically(tween(280)) { it / 2 },
      exit = fadeOut(tween(160)) + slideOutVertically(tween(180)) { it / 2 },
      modifier =
        Modifier.align(Alignment.BottomCenter)
          .windowInsetsPadding(WindowInsets.navigationBars)
          .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        val applyDesc = stringResource(R.string.cd_apply_android_theme)
        Surface(
          shape = RoundedCornerShape(50),
          color = if (isLiveWallpaperActive) primary.copy(alpha = 0.20f) else primary,
          border = if (isLiveWallpaperActive) BorderStroke(1.dp, primary.copy(alpha = 0.72f)) else null,
          tonalElevation = 4.dp,
          modifier =
            Modifier.heightIn(min = 48.dp)
              .clip(RoundedCornerShape(50))
              .testTag("hud_apply_theme_button")
              .semantics { contentDescription = applyDesc }
              .clickable(role = Role.Button, onClick = onOpenApplySheet),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
          ) {
            Icon(
              imageVector = if (isLiveWallpaperActive) Icons.Filled.CheckCircle else Icons.Filled.Wallpaper,
              contentDescription = null,
              tint = if (isLiveWallpaperActive) primary else Color(0xFF010803),
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text =
                stringResource(
                  if (isLiveWallpaperActive) R.string.apply_pill_active
                  else R.string.apply_pill_cta
                ).uppercase(Locale.US),
              style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 1.2.sp),
              color = if (isLiveWallpaperActive) primary else Color(0xFF010803),
              maxLines = 1,
              softWrap = false,
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(30.dp),
          color = surface.copy(alpha = 0.84f),
          border = BorderStroke(1.dp, outline),
          tonalElevation = 4.dp,
          modifier = Modifier.widthIn(max = 560.dp),
        ) {
          Row(
            modifier =
              Modifier.horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
          ) {
            MatrixPalette.entries.forEach { palette ->
              val selected = palette == config.palette
              val label = stringResource(palette.labelRes)
              val selectCd = stringResource(R.string.cd_select_theme, label)
              Box(
                contentAlignment = Alignment.Center,
                modifier =
                  Modifier.size(48.dp)
                    .clip(CircleShape)
                    .testTag("quick_theme_${palette.id}")
                    .semantics { contentDescription = selectCd }
                    .clickable(role = Role.RadioButton) { onSelectPalette(palette) },
              ) {
                val outerModifier =
                  if (selected) {
                    Modifier.size(32.dp)
                      .border(
                        width = 2.dp,
                        color = if (palette.isPrism) Color.White else palette.primary,
                        shape = CircleShape,
                      )
                      .padding(4.dp)
                  } else {
                    Modifier.size(20.dp)
                  }
                val orbBrush =
                  if (palette.isPrism) {
                    Brush.sweepGradient(
                      listOf(
                        Color(0xFFFF3B6B),
                        Color(0xFFFFD60A),
                        Color(0xFF00FF94),
                        Color(0xFF00C2FF),
                        Color(0xFFB347FF),
                        Color(0xFFFF3B6B),
                      )
                    )
                  } else {
                    Brush.radialGradient(listOf(palette.head, palette.primary, palette.tail))
                  }
                Box(modifier = outerModifier.clip(CircleShape).background(orbBrush))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatusBadge(
  config: MatrixConfig,
  currentFps: Int,
  primary: Color,
  surface: Color,
  onSurface: Color,
  outline: Color,
) {
  val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
  val dotAlpha by
    pulseTransition.animateFloat(
      initialValue = 0.45f,
      targetValue = 1f,
      animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
      label = "dot_alpha",
    )

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = surface.copy(alpha = 0.80f),
    border = BorderStroke(1.dp, outline),
    tonalElevation = 2.dp,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
      Box(
        modifier =
          Modifier.size(7.dp)
            .alpha(if (config.isPaused) 0.5f else dotAlpha)
            .clip(CircleShape)
            .background(if (config.isPaused) onSurface.copy(alpha = 0.6f) else primary)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Column {
        Text(
          text = stringResource(R.string.hud_brand_prefix),
          style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp, letterSpacing = 1.6.sp),
          color = primary,
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
        val subText =
          if (config.showFps && currentFps > 0) {
            "${stringResource(config.palette.labelRes).uppercase(Locale.US)} · ${stringResource(R.string.hud_fps_format, currentFps)}"
          } else if (config.isPaused) {
            stringResource(R.string.hud_status_paused)
          } else {
            stringResource(config.palette.labelRes).uppercase(Locale.US)
          }
        Text(
          text = subText,
          style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.9.sp),
          color = onSurface.copy(alpha = 0.72f),
          maxLines = 1,
          softWrap = false,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun FloatingMatrixClock(
  palette: MatrixPalette,
  primaryColor: Color,
  backgroundColor: Color,
) {
  var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

  LaunchedEffect(Unit) {
    while (true) {
      nowMillis = System.currentTimeMillis()
      val nextDelay = 1000L - (nowMillis % 1000L)
      delay(nextDelay.coerceAtLeast(100L))
    }
  }

  val timeFormatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
  val secFormatter = remember { SimpleDateFormat(":ss", Locale.getDefault()) }
  val dateFormatter = remember { SimpleDateFormat("EEEE · MMM d", Locale.getDefault()) }
  val date = Date(nowMillis)

  val glowShadow =
    Shadow(
      color = primaryColor.copy(alpha = 0.75f),
      offset = Offset.Zero,
      blurRadius = 26f,
    )

  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier =
      Modifier.clip(RoundedCornerShape(28.dp))
        .background(
          Brush.radialGradient(
            listOf(
              backgroundColor.copy(alpha = 0.72f),
              backgroundColor.copy(alpha = 0.25f),
              Color.Transparent,
            )
          )
        )
        .padding(horizontal = 32.dp, vertical = 20.dp)
        .testTag("floating_clock_overlay"),
  ) {
    Row(verticalAlignment = Alignment.Bottom) {
      Text(
        text = timeFormatter.format(date),
        fontFamily = ShareTechMonoFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 64.sp,
        letterSpacing = 3.sp,
        color = palette.head,
        style = MaterialTheme.typography.displayLarge.copy(shadow = glowShadow),
        maxLines = 1,
        softWrap = false,
      )
      Text(
        text = secFormatter.format(date),
        fontFamily = ShareTechMonoFamily,
        fontSize = 28.sp,
        letterSpacing = 1.sp,
        color = primaryColor,
        style = MaterialTheme.typography.titleLarge.copy(shadow = glowShadow),
        modifier = Modifier.padding(bottom = 10.dp),
        maxLines = 1,
        softWrap = false,
      )
    }
    Text(
      text = dateFormatter.format(date).uppercase(Locale.getDefault()),
      style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 2.4.sp),
      color = primaryColor.copy(alpha = 0.88f),
      maxLines = 1,
      softWrap = false,
    )
  }
}
