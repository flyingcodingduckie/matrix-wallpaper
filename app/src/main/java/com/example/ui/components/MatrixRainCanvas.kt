package com.example.ui.components

import android.graphics.Typeface
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.engine.MatrixRainEngine
import com.example.model.MatrixConfig

@Composable
fun MatrixRainCanvas(
  config: MatrixConfig,
  burstSequence: Int,
  onCanvasTap: () -> Unit,
  onFpsSample: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val canvasDesc = stringResource(R.string.cd_matrix_canvas)

  val engine = remember {
    val loadedTypeface =
      try {
        ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
      } catch (_: Exception) {
        Typeface.MONOSPACE
      }
    MatrixRainEngine(loadedTypeface)
  }

  val colorAnimSpec = tween<Color>(durationMillis = 420)
  val bgColor by animateColorAsState(config.palette.background, colorAnimSpec, label = "rain_bg")
  val primaryColor by animateColorAsState(config.palette.primary, colorAnimSpec, label = "rain_primary")
  val secondaryColor by animateColorAsState(config.palette.secondary, colorAnimSpec, label = "rain_secondary")
  val tailColor by animateColorAsState(config.palette.tail, colorAnimSpec, label = "rain_tail")
  val headColor by animateColorAsState(config.palette.head, colorAnimSpec, label = "rain_head")

  val latestConfig by rememberUpdatedState(config)
  val latestOnTap by rememberUpdatedState(onCanvasTap)
  val latestOnFps by rememberUpdatedState(onFpsSample)

  var frameTick by remember { mutableLongStateOf(0L) }
  var lastDragRippleTimeNs by remember { mutableLongStateOf(0L) }

  LaunchedEffect(burstSequence) {
    if (burstSequence > 0) {
      engine.triggerBurst()
    }
  }

  LaunchedEffect(Unit) {
    var prevNanos = 0L
    var fpsAccumNanos = 0L
    var fpsFrames = 0
    while (true) {
      withFrameNanos { frameNanos ->
        val dt =
          if (prevNanos == 0L) {
            0.016f
          } else {
            ((frameNanos - prevNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
          }
        if (prevNanos != 0L) {
          fpsAccumNanos += (frameNanos - prevNanos)
          fpsFrames++
          if (fpsAccumNanos >= 500_000_000L) {
            val fps = ((fpsFrames * 1_000_000_000L) / fpsAccumNanos).toInt().coerceIn(0, 240)
            latestOnFps(fps)
            fpsAccumNanos = 0L
            fpsFrames = 0
          }
        }
        prevNanos = frameNanos
        engine.step(dt, latestConfig)
        frameTick = frameNanos
      }
    }
  }

  val fontSizePx = with(density) { config.fontSizeSp.sp.toPx() }

  Canvas(
    modifier =
      modifier
        .fillMaxSize()
        .testTag("matrix_rain_canvas")
        .semantics { contentDescription = canvasDesc }
        .pointerInput(Unit) {
          detectTapGestures(
            onTap = { offset ->
              if (latestConfig.touchRipples) {
                engine.spawnRipple(offset.x, offset.y)
              }
              latestOnTap()
            }
          )
        }
        .pointerInput(Unit) {
          detectDragGestures(
            onDragStart = { offset ->
              if (latestConfig.touchRipples) {
                engine.spawnRipple(offset.x, offset.y)
                lastDragRippleTimeNs = System.nanoTime()
              }
            },
            onDrag = { change, _ ->
              if (latestConfig.touchRipples) {
                val now = System.nanoTime()
                if (now - lastDragRippleTimeNs > 95_000_000L) {
                  engine.spawnRipple(change.position.x, change.position.y)
                  lastDragRippleTimeNs = now
                }
              }
            },
          )
        },
  ) {
    // Subscribe to animation ticks
    @Suppress("UNUSED_VARIABLE")
    val tick = frameTick

    engine.ensureLayout(
      width = size.width,
      height = size.height,
      fontSizePx = fontSizePx,
      config = latestConfig,
    )

    drawIntoCanvas { composeCanvas ->
      engine.draw(
        canvas = composeCanvas.nativeCanvas,
        config = latestConfig,
        bgColor = bgColor,
        primaryColor = primaryColor,
        secondaryColor = secondaryColor,
        tailColor = tailColor,
        headColor = headColor,
      )
    }
  }
}
