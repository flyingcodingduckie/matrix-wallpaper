package com.example.engine

import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.model.GlyphSet
import com.example.model.MatrixConfig
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

private const val MAX_TRAIL_CELLS = 64
private const val MAX_RIPPLES = 10

class ActiveRipple(
  var x: Float = 0f,
  var y: Float = 0f,
  var radius: Float = 0f,
  var maxRadius: Float = 400f,
  var alpha: Float = 0f,
  var active: Boolean = false,
)

private class RainStream(
  var x: Float,
  var headY: Float,
  var speedPx: Float,
  var trailCount: Int,
  var brightness: Float,
  var pauseTimer: Float,
  var hueOffset: Float,
  var lastRow: Int,
  val glyphIndices: IntArray = IntArray(MAX_TRAIL_CELLS),
)

class MatrixRainEngine(
  private val typeface: Typeface = Typeface.MONOSPACE,
) {
  private val random = Random(System.nanoTime())

  private val bgStreams = ArrayList<RainStream>(128)
  private val fgStreams = ArrayList<RainStream>(128)
  private val ripples = Array(MAX_RIPPLES) { ActiveRipple() }
  private var rippleCursor = 0

  private var viewWidth = 0f
  private var viewHeight = 0f
  private var lastDensity = -1f
  private var lastFontSizePx = -1f
  private var lastGlyphSet: GlyphSet? = null

  private var fgCellSize = 48f
  private var bgCellSize = 32f
  private var burstBoost = 1f
  private var prismTime = 0f

  // Pre-allocated paints (zero per-frame GC churn)
  private val glyphPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      this.typeface = this@MatrixRainEngine.typeface
      textAlign = Paint.Align.CENTER
    }
  private val headPaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      this.typeface = this@MatrixRainEngine.typeface
      textAlign = Paint.Align.CENTER
      isFakeBoldText = true
    }
  private val glowCirclePaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private val ripplePaint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3f
    }
  private val scanlinePaint =
    Paint().apply {
      color = AndroidColor.argb(38, 0, 0, 0)
      strokeWidth = 2f
    }
  private val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG)
  private var vignetteBgColor = 0

  private val hsvScratch = FloatArray(3)
  private var lastBgArgB = 0
  private var lastPrimaryArgB = 0
  private var lastSecondaryArgB = 0
  private var lastTailArgB = 0
  private var lastHeadArgB = 0

  fun setTypeface(newTypeface: Typeface) {
    glyphPaint.typeface = newTypeface
    headPaint.typeface = newTypeface
  }

  fun spawnRipple(x: Float, y: Float, maxRadius: Float = min(viewWidth, viewHeight).coerceAtLeast(320f) * 0.45f) {
    if (viewWidth <= 0f || viewHeight <= 0f) return
    val ripple = ripples[rippleCursor]
    rippleCursor = (rippleCursor + 1) % MAX_RIPPLES
    ripple.x = x
    ripple.y = y
    ripple.radius = 12f
    ripple.maxRadius = maxRadius
    ripple.alpha = 1f
    ripple.active = true
  }

  fun triggerBurst() {
    burstBoost = 2.75f
    val maxIdx = (lastGlyphSet ?: GlyphSet.MATRIX_MIX).glyphs.size
    for (i in fgStreams.indices) {
      val s = fgStreams[i]
      if (s.pauseTimer > 0f || s.headY > viewHeight * 0.85f) {
        s.pauseTimer = 0f
        s.headY = -random.nextFloat() * viewHeight * 0.25f
        s.lastRow = Int.MIN_VALUE
        s.brightness = 0.85f + random.nextFloat() * 0.15f
        randomizeIndices(s.glyphIndices, maxIdx)
      }
    }
    spawnRipple(viewWidth * 0.5f, viewHeight * 0.38f, max(viewWidth, viewHeight) * 0.72f)
  }

  fun ensureLayout(width: Float, height: Float, fontSizePx: Float, config: MatrixConfig) {
    if (width <= 1f || height <= 1f) return
    val sizeChanged = abs(width - viewWidth) > 2f || abs(height - viewHeight) > 2f
    val densityChanged = abs(config.density - lastDensity) > 0.01f
    val fontChanged = abs(fontSizePx - lastFontSizePx) > 0.5f
    val glyphChanged = config.glyphSet != lastGlyphSet

    if (sizeChanged || densityChanged || fontChanged) {
      val prevBg = viewWidth
      viewWidth = width
      viewHeight = height
      lastDensity = config.density
      lastFontSizePx = fontSizePx
      fgCellSize = fontSizePx.coerceIn(18f, 120f)
      bgCellSize = (fgCellSize * 0.68f).coerceAtLeast(14f)
      rebuildStreams(bgStreams, bgCellSize, config.density * 1.15f, config.glyphSet, isBackground = true, initialSpread = prevBg <= 1f || sizeChanged)
      rebuildStreams(fgStreams, fgCellSize, config.density, config.glyphSet, isBackground = false, initialSpread = prevBg <= 1f || sizeChanged)
      rebuildVignette()
    } else if (glyphChanged) {
      val maxIdx = config.glyphSet.glyphs.size
      for (i in bgStreams.indices) clampOrRandomize(bgStreams[i].glyphIndices, maxIdx)
      for (i in fgStreams.indices) clampOrRandomize(fgStreams[i].glyphIndices, maxIdx)
    }
    lastGlyphSet = config.glyphSet
  }

  private fun rebuildVignette() {
    if (viewWidth <= 1f || viewHeight <= 1f) return
    val cx = viewWidth * 0.5f
    val cy = viewHeight * 0.5f
    val radius = max(viewWidth, viewHeight) * 0.78f
    val edgeColor = AndroidColor.argb(145, AndroidColor.red(vignetteBgColor), AndroidColor.green(vignetteBgColor), AndroidColor.blue(vignetteBgColor))
    vignettePaint.shader =
      RadialGradient(
        cx,
        cy,
        radius,
        intArrayOf(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT, edgeColor),
        floatArrayOf(0f, 0.52f, 1f),
        Shader.TileMode.CLAMP,
      )
  }

  private fun rebuildStreams(
    target: ArrayList<RainStream>,
    cellSize: Float,
    densityScale: Float,
    glyphSet: GlyphSet,
    isBackground: Boolean,
    initialSpread: Boolean,
  ) {
    val spacing = (cellSize * (1.02f / densityScale.coerceIn(0.45f, 1.85f))).coerceAtLeast(cellSize * 0.62f)
    val count = ((viewWidth / spacing).toInt() + 1).coerceIn(8, if (isBackground) 110 else 90)
    val maxIdx = glyphSet.glyphs.size
    target.clear()

    for (i in 0 until count) {
      val x = i * spacing + spacing * 0.5f
      val speedBase =
        if (isBackground) {
          cellSize * (3.6f + random.nextFloat() * 4.2f)
        } else {
          cellSize * (6.0f + random.nextFloat() * 9.5f)
        }
      val baseTrail =
        if (isBackground) {
          random.nextInt(8, 22)
        } else {
          random.nextInt(12, 34)
        }
      val startY =
        if (initialSpread) {
          random.nextFloat() * (viewHeight + baseTrail * cellSize * 0.7f) - baseTrail * cellSize * 0.25f
        } else {
          random.nextFloat() * viewHeight
        }
      val indices = IntArray(MAX_TRAIL_CELLS)
      randomizeIndices(indices, maxIdx)
      target.add(
        RainStream(
          x = x,
          headY = startY,
          speedPx = speedBase,
          trailCount = baseTrail,
          brightness = if (isBackground) 0.28f + random.nextFloat() * 0.24f else 0.70f + random.nextFloat() * 0.30f,
          pauseTimer = if (initialSpread) 0f else random.nextFloat() * 1.4f,
          hueOffset = (i.toFloat() / count.coerceAtLeast(1)) * 360f,
          lastRow = (startY / cellSize).toInt(),
          glyphIndices = indices,
        )
      )
    }
  }

  private fun randomizeIndices(arr: IntArray, maxIdx: Int) {
    for (i in arr.indices) {
      arr[i] = random.nextInt(maxIdx)
    }
  }

  private fun clampOrRandomize(arr: IntArray, maxIdx: Int) {
    for (i in arr.indices) {
      if (arr[i] >= maxIdx) {
        arr[i] = random.nextInt(maxIdx)
      }
    }
  }

  fun step(rawDtSeconds: Float, config: MatrixConfig) {
    if (viewWidth <= 1f || viewHeight <= 1f) return
    val dt = rawDtSeconds.coerceIn(0f, 0.05f)
    if (config.isPaused) return

    prismTime += dt * 42f
    if (burstBoost > 1f) {
      burstBoost = max(1f, burstBoost - dt * 1.35f)
    }

    val glyphsLen = config.glyphSet.glyphs.size
    val effectiveSpeed = config.speed * burstBoost

    if (config.parallaxDepth) {
      updateStreamLayer(bgStreams, bgCellSize, dt, effectiveSpeed * 0.65f, config, glyphsLen, isBackground = true)
    }
    updateStreamLayer(fgStreams, fgCellSize, dt, effectiveSpeed, config, glyphsLen, isBackground = false)

    // Advance touch ripples
    for (i in ripples.indices) {
      val r = ripples[i]
      if (!r.active) continue
      r.radius += dt * max(viewWidth, viewHeight) * 0.62f
      val progress = r.radius / r.maxRadius.coerceAtLeast(1f)
      if (progress >= 1f) {
        r.active = false
        r.alpha = 0f
      } else {
        r.alpha = (1f - progress).pow(1.4f)
      }
    }
  }

  private fun updateStreamLayer(
    streams: ArrayList<RainStream>,
    cellSize: Float,
    dt: Float,
    speedMultiplier: Float,
    config: MatrixConfig,
    glyphsLen: Int,
    isBackground: Boolean,
  ) {
    val trailScale = config.trailLength
    val mutationProb = (config.mutationRate * dt * (if (isBackground) 1.6f else 3.2f)).coerceIn(0f, 0.35f)

    for (sIdx in streams.indices) {
      val s = streams[sIdx]
      if (s.pauseTimer > 0f) {
        s.pauseTimer -= dt
        continue
      }

      s.headY += s.speedPx * speedMultiplier * dt
      val currentRow = (s.headY / cellSize).toInt()
      if (currentRow != s.lastRow) {
        s.lastRow = currentRow
        // Shift a fresh glyph into the new head position
        val headCell = ((currentRow % MAX_TRAIL_CELLS) + MAX_TRAIL_CELLS) % MAX_TRAIL_CELLS
        s.glyphIndices[headCell] = random.nextInt(glyphsLen)
      }

      // Asynchronous in-trail character mutation
      if (mutationProb > 0f) {
        val visibleLen = (s.trailCount * trailScale).roundToInt().coerceIn(5, MAX_TRAIL_CELLS - 1)
        val checks = if (isBackground) 1 else 2
        for (c in 0 until checks) {
          if (random.nextFloat() < mutationProb) {
            val offset = random.nextInt(1, visibleLen)
            val cell = (((currentRow - offset) % MAX_TRAIL_CELLS) + MAX_TRAIL_CELLS) % MAX_TRAIL_CELLS
            s.glyphIndices[cell] = random.nextInt(glyphsLen)
          }
        }
      }

      val tailLenPx = (s.trailCount * trailScale).coerceIn(5f, MAX_TRAIL_CELLS.toFloat()) * cellSize
      if (s.headY - tailLenPx > viewHeight + cellSize) {
        s.headY = -random.nextFloat() * cellSize * 8f
        s.lastRow = Int.MIN_VALUE
        s.speedPx =
          if (isBackground) {
            cellSize * (3.6f + random.nextFloat() * 4.2f)
          } else {
            cellSize * (6.0f + random.nextFloat() * 9.5f)
          }
        s.trailCount = if (isBackground) random.nextInt(8, 22) else random.nextInt(12, 34)
        s.brightness = if (isBackground) 0.28f + random.nextFloat() * 0.24f else 0.70f + random.nextFloat() * 0.30f
        s.pauseTimer = if (burstBoost > 1.2f) 0f else random.nextFloat() * 1.1f
      }
    }
  }

  fun draw(
    canvas: Canvas,
    config: MatrixConfig,
    bgColor: Color,
    primaryColor: Color,
    secondaryColor: Color,
    tailColor: Color,
    headColor: Color,
  ) {
    if (viewWidth <= 1f || viewHeight <= 1f) return

    lastBgArgB = bgColor.toArgb()
    lastPrimaryArgB = primaryColor.toArgb()
    lastSecondaryArgB = secondaryColor.toArgb()
    lastTailArgB = tailColor.toArgb()
    lastHeadArgB = headColor.toArgb()

    if (lastBgArgB != vignetteBgColor) {
      vignetteBgColor = lastBgArgB
      rebuildVignette()
    }

    // Solid OLED void base
    canvas.drawColor(lastBgArgB)

    val glyphs = config.glyphSet.glyphs
    val isPrism = config.palette.isPrism

    // Layer 1: Background depth rain
    if (config.parallaxDepth) {
      drawStreamLayer(
        canvas = canvas,
        streams = bgStreams,
        cellSize = bgCellSize,
        glyphs = glyphs,
        config = config,
        isBackground = true,
        isPrism = isPrism,
      )
    }

    // Layer 2: Foreground vivid rain
    drawStreamLayer(
      canvas = canvas,
      streams = fgStreams,
      cellSize = fgCellSize,
      glyphs = glyphs,
      config = config,
      isBackground = false,
      isPrism = isPrism,
    )

    // Interactive touch ripple rings
    if (config.touchRipples) {
      for (i in ripples.indices) {
        val r = ripples[i]
        if (!r.active || r.alpha <= 0.01f) continue
        val color = if (isPrism) prismColor(prismTime * 1.8f, 0.75f, 1f) else lastPrimaryArgB
        ripplePaint.color = withAlpha(color, (r.alpha * 0.42f * 255f).toInt())
        ripplePaint.strokeWidth = 2f + r.alpha * 4f
        canvas.drawCircle(r.x, r.y, r.radius, ripplePaint)
      }
    }

    // Subtle CRT scanlines
    if (config.scanlines) {
      val step = 6f
      var y = 0f
      while (y < viewHeight) {
        canvas.drawLine(0f, y, viewWidth, y, scanlinePaint)
        y += step
      }
    }

    // Soft OLED radial vignette
    if (vignettePaint.shader != null) {
      canvas.drawRect(0f, 0f, viewWidth, viewHeight, vignettePaint)
    }
  }

  private fun drawStreamLayer(
    canvas: Canvas,
    streams: ArrayList<RainStream>,
    cellSize: Float,
    glyphs: Array<String>,
    config: MatrixConfig,
    isBackground: Boolean,
    isPrism: Boolean,
  ) {
    glyphPaint.textSize = cellSize * 0.94f
    headPaint.textSize = cellSize * 0.98f

    val glyphsLen = glyphs.size
    val trailScale = config.trailLength
    val glow = config.glowIntensity
    val mirror = config.mirrorGlyphs
    val checkRipples = config.touchRipples && !isBackground
    val headGlowRadius = cellSize * (0.85f + glow * 0.55f)
    val basePrimary = lastPrimaryArgB
    val baseSecondary = lastSecondaryArgB
    val baseTail = lastTailArgB
    val baseHead = lastHeadArgB
    val hasRipples = checkRipples && anyRippleActive()

    for (sIdx in streams.indices) {
      val s = streams[sIdx]
      if (s.pauseTimer > 0f) continue

      val visibleCount = (s.trailCount * trailScale).roundToInt().coerceIn(5, MAX_TRAIL_CELLS - 1)
      val headRow = (s.headY / cellSize).toInt()
      val streamPrimary = if (isPrism) prismColor(s.hueOffset + prismTime, 0.88f, 1f) else basePrimary
      val streamSecondary = if (isPrism) prismColor(s.hueOffset + prismTime + 18f, 0.92f, 0.82f) else baseSecondary
      val streamTail = if (isPrism) prismColor(s.hueOffset + prismTime + 36f, 0.95f, 0.35f) else baseTail

      // Mirror column once via canvas transform (much faster than per-glyph save/restore)
      val doMirror = mirror && !isBackground
      if (doMirror) {
        canvas.save()
        canvas.scale(-1f, 1f, s.x, 0f)
      }

      val drawX = s.x

      for (j in 0 until visibleCount) {
        val row = headRow - j
        val cellY = row * cellSize
        if (cellY < -cellSize || cellY > viewHeight + cellSize) continue

        val cellIdx = ((row % MAX_TRAIL_CELLS) + MAX_TRAIL_CELLS) % MAX_TRAIL_CELLS
        val glyph = glyphs[s.glyphIndices[cellIdx] % glyphsLen]

        val normalized = j.toFloat() / visibleCount.toFloat()
        val fade = (1f - normalized).pow(if (isBackground) 1.25f else 1.45f)

        var rippleBoost = 0f
        if (hasRipples) {
          rippleBoost = rippleEnergyAt(s.x, cellY)
        }

        if (j == 0 && !isBackground) {
          // Draw soft phosphor bloom behind head glyph
          if (glow > 0.05f) {
            glowCirclePaint.color = withAlpha(streamPrimary, ((0.22f * glow * s.brightness).coerceIn(0f, 0.55f) * 255f).toInt())
            canvas.drawCircle(drawX, cellY - cellSize * 0.32f, headGlowRadius, glowCirclePaint)
            glowCirclePaint.color = withAlpha(baseHead, ((0.16f * glow * s.brightness).coerceIn(0f, 0.42f) * 255f).toInt())
            canvas.drawCircle(drawX, cellY - cellSize * 0.32f, headGlowRadius * 0.46f, glowCirclePaint)
          }
          headPaint.color = withAlpha(baseHead, (s.brightness * 255f).toInt().coerceIn(140, 255))
          canvas.drawText(glyph, drawX, cellY, headPaint)
        } else {
          val rawColor =
            when {
              rippleBoost > 0.35f -> lerpColor(streamPrimary, baseHead, rippleBoost.coerceIn(0f, 0.9f))
              j <= 2 && !isBackground -> lerpColor(baseHead, streamPrimary, j * 0.36f)
              normalized < 0.48f -> lerpColor(streamPrimary, streamSecondary, normalized / 0.48f)
              else -> lerpColor(streamSecondary, streamTail, (normalized - 0.48f) / 0.52f)
            }
          val alphaFactor = ((fade * s.brightness) + rippleBoost * 0.55f).coerceIn(0f, 1f)
          val alphaInt = (alphaFactor * (if (isBackground) 175f else 255f)).toInt().coerceIn(0, 255)
          if (alphaInt > 6) {
            if (!isBackground && glow > 0.2f && (j <= 2 || rippleBoost > 0.4f)) {
              glowCirclePaint.color = withAlpha(rawColor, ((alphaFactor * 0.14f * glow).coerceIn(0f, 0.28f) * 255f).toInt())
              canvas.drawCircle(drawX, cellY - cellSize * 0.32f, cellSize * 0.65f, glowCirclePaint)
            }
            glyphPaint.color = withAlpha(rawColor, alphaInt)
            canvas.drawText(glyph, drawX, cellY, glyphPaint)
          }
        }
      }

      if (doMirror) {
        canvas.restore()
      }
    }
  }

  private fun anyRippleActive(): Boolean {
    for (i in ripples.indices) {
      if (ripples[i].active) return true
    }
    return false
  }

  private fun rippleEnergyAt(x: Float, y: Float): Float {
    var energy = 0f
    for (i in ripples.indices) {
      val r = ripples[i]
      if (!r.active) continue
      val dx = x - r.x
      val dy = y - r.y
      val dist = kotlin.math.sqrt(dx * dx + dy * dy)
      val band = abs(dist - r.radius)
      if (band < 78f) {
        val local = (1f - band / 78f) * r.alpha
        if (local > energy) energy = local
      }
    }
    return energy
  }

  private fun prismColor(hueDeg: Float, saturation: Float, value: Float): Int {
    hsvScratch[0] = ((hueDeg % 360f) + 360f) % 360f
    hsvScratch[1] = saturation
    hsvScratch[2] = value
    return AndroidColor.HSVToColor(hsvScratch)
  }

  private fun lerpColor(start: Int, end: Int, t: Float): Int {
    val clamped = t.coerceIn(0f, 1f)
    val r = (AndroidColor.red(start) + (AndroidColor.red(end) - AndroidColor.red(start)) * clamped).toInt()
    val g = (AndroidColor.green(start) + (AndroidColor.green(end) - AndroidColor.green(start)) * clamped).toInt()
    val b = (AndroidColor.blue(start) + (AndroidColor.blue(end) - AndroidColor.blue(start)) * clamped).toInt()
    return AndroidColor.rgb(r, g, b)
  }

  private fun withAlpha(color: Int, alpha: Int): Int {
    val a = alpha.coerceIn(0, 255)
    return (a shl 24) or (color and 0x00FFFFFF)
  }
}
