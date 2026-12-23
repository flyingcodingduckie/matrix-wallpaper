package com.example.wallpaper

import android.app.WallpaperColors
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.os.Build
import android.service.wallpaper.WallpaperService
import android.util.TypedValue
import android.view.Choreographer
import android.view.MotionEvent
import android.view.SurfaceHolder
import androidx.annotation.RequiresApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.MatrixPreferencesRepository
import com.example.engine.MatrixRainEngine
import com.example.model.MatrixConfig
import com.example.model.MatrixPalette
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class MatrixWallpaperService : WallpaperService() {

  override fun onCreateEngine(): Engine = MatrixEngine()

  private inner class MatrixEngine : Engine(), Choreographer.FrameCallback {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val repository = MatrixPreferencesRepository(applicationContext)
    private val choreographer = Choreographer.getInstance()

    private val loadedTypeface: Typeface by lazy {
      try {
        ResourcesCompat.getFont(applicationContext, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
      } catch (_: Exception) {
        Typeface.MONOSPACE
      }
    }

    private val rainEngine by lazy { MatrixRainEngine(loadedTypeface) }

    @Volatile
    private var config: MatrixConfig = MatrixConfig()
    private var lastPaletteId: String = MatrixPalette.EMERALD.id

    // Smoothly interpolated live colors
    private var currentBg: Color = MatrixPalette.EMERALD.background
    private var currentPrimary: Color = MatrixPalette.EMERALD.primary
    private var currentSecondary: Color = MatrixPalette.EMERALD.secondary
    private var currentTail: Color = MatrixPalette.EMERALD.tail
    private var currentHead: Color = MatrixPalette.EMERALD.head

    private var surfaceWidth = 0
    private var surfaceHeight = 0
    private var isVisibleToUser = false
    private var isFrameScheduled = false
    private var prevFrameNanos = 0L
    private var lastDragRippleNanos = 0L
    private var parallaxOffsetX = 0f

    override fun onCreate(surfaceHolder: SurfaceHolder?) {
      super.onCreate(surfaceHolder)
      setTouchEventsEnabled(true)

      scope.launch {
        repository.configFlow.collect { updated ->
          val paletteChanged = updated.palette.id != lastPaletteId
          config = updated
          if (paletteChanged) {
            lastPaletteId = updated.palette.id
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
              notifyColorsChanged()
            }
          }
        }
      }
    }

    override fun onDestroy() {
      stopRendering()
      scope.cancel()
      super.onDestroy()
    }

    override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
      super.onSurfaceChanged(holder, format, width, height)
      surfaceWidth = width
      surfaceHeight = height
      prevFrameNanos = 0L
      if (isVisibleToUser) {
        drawFrame(0.016f)
        startRendering()
      }
    }

    override fun onSurfaceDestroyed(holder: SurfaceHolder?) {
      stopRendering()
      surfaceWidth = 0
      surfaceHeight = 0
      super.onSurfaceDestroyed(holder)
    }

    override fun onVisibilityChanged(visible: Boolean) {
      super.onVisibilityChanged(visible)
      isVisibleToUser = visible
      if (visible) {
        prevFrameNanos = 0L
        startRendering()
      } else {
        stopRendering()
      }
    }

    override fun onOffsetsChanged(
      xOffset: Float,
      yOffset: Float,
      xOffsetStep: Float,
      yOffsetStep: Float,
      xPixelOffset: Int,
      yPixelOffset: Int,
    ) {
      super.onOffsetsChanged(xOffset, yOffset, xOffsetStep, yOffsetStep, xPixelOffset, yPixelOffset)
      parallaxOffsetX = (xOffset - 0.5f) * -32f
    }

    override fun onTouchEvent(event: MotionEvent?) {
      super.onTouchEvent(event)
      if (event == null || !config.touchRipples || !isVisibleToUser) return
      when (event.actionMasked) {
        MotionEvent.ACTION_DOWN -> {
          rainEngine.spawnRipple(event.x - parallaxOffsetX, event.y)
          lastDragRippleNanos = System.nanoTime()
        }
        MotionEvent.ACTION_MOVE -> {
          val now = System.nanoTime()
          if (now - lastDragRippleNanos > 110_000_000L) {
            rainEngine.spawnRipple(event.x - parallaxOffsetX, event.y)
            lastDragRippleNanos = now
          }
        }
      }
    }

    @RequiresApi(Build.VERSION_CODES.O_MR1)
    override fun onComputeColors(): WallpaperColors {
      val palette = config.palette
      val primary = android.graphics.Color.valueOf(palette.primary.toArgb())
      val secondary = android.graphics.Color.valueOf(palette.secondary.toArgb())
      val tertiary = android.graphics.Color.valueOf(palette.background.toArgb())
      return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        WallpaperColors(primary, secondary, tertiary, WallpaperColors.HINT_SUPPORTS_DARK_THEME)
      } else {
        WallpaperColors(primary, secondary, tertiary)
      }
    }

    private fun startRendering() {
      if (!isFrameScheduled && isVisibleToUser && surfaceWidth > 0 && surfaceHeight > 0) {
        isFrameScheduled = true
        choreographer.postFrameCallback(this)
      }
    }

    private fun stopRendering() {
      if (isFrameScheduled) {
        choreographer.removeFrameCallback(this)
        isFrameScheduled = false
      }
      prevFrameNanos = 0L
    }

    override fun doFrame(frameTimeNanos: Long) {
      isFrameScheduled = false
      if (!isVisibleToUser || surfaceWidth <= 0 || surfaceHeight <= 0) return

      val dt =
        if (prevFrameNanos == 0L) {
          0.016f
        } else {
          ((frameTimeNanos - prevFrameNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
        }
      prevFrameNanos = frameTimeNanos

      drawFrame(dt)
      startRendering()
    }

    private fun drawFrame(dt: Float) {
      val holder = surfaceHolder ?: return
      val currentConfig = config.copy(isPaused = false)

      // Smoothly lerp toward active theme palette colors
      val target = currentConfig.palette
      val t = (dt * 4.5f).coerceIn(0f, 1f)
      currentBg = lerp(currentBg, target.background, t)
      currentPrimary = lerp(currentPrimary, target.primary, t)
      currentSecondary = lerp(currentSecondary, target.secondary, t)
      currentTail = lerp(currentTail, target.tail, t)
      currentHead = lerp(currentHead, target.head, t)

      val fontSizePx =
        TypedValue.applyDimension(
          TypedValue.COMPLEX_UNIT_SP,
          currentConfig.fontSizeSp,
          resources.displayMetrics,
        )

      rainEngine.ensureLayout(
        width = surfaceWidth.toFloat(),
        height = surfaceHeight.toFloat(),
        fontSizePx = fontSizePx,
        config = currentConfig,
      )
      rainEngine.step(dt, currentConfig)

      var canvas: Canvas? = null
      try {
        canvas =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
              holder.lockHardwareCanvas()
            } catch (_: Exception) {
              holder.lockCanvas()
            }
          } else {
            holder.lockCanvas()
          }

        if (canvas != null) {
          canvas.drawColor(AndroidColor.rgb((currentBg.red * 255).toInt(), (currentBg.green * 255).toInt(), (currentBg.blue * 255).toInt()))
          val shift = parallaxOffsetX
          if (shift != 0f) {
            canvas.save()
            canvas.translate(shift, 0f)
          }
          rainEngine.draw(
            canvas = canvas,
            config = currentConfig,
            bgColor = currentBg,
            primaryColor = currentPrimary,
            secondaryColor = currentSecondary,
            tailColor = currentTail,
            headColor = currentHead,
          )
          if (shift != 0f) {
            canvas.restore()
          }
        }
      } catch (_: Exception) {
        // Surface can disappear during configuration transitions
      } finally {
        if (canvas != null) {
          try {
            holder.unlockCanvasAndPost(canvas)
          } catch (_: Exception) {
            // Ignore if surface was torn down concurrently
          }
        }
      }
    }
  }
}
