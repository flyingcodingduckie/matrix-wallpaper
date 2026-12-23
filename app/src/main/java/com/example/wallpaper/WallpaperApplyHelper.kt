package com.example.wallpaper

import android.app.WallpaperManager
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.util.TypedValue
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.engine.MatrixRainEngine
import com.example.model.MatrixConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class WallpaperTarget(val flags: Int) {
  HOME(WallpaperManager.FLAG_SYSTEM),
  LOCK(WallpaperManager.FLAG_LOCK),
  BOTH(WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK),
}

enum class ApplyLaunchResult {
  OPENED_DIRECT,
  OPENED_CHOOSER,
  UNSUPPORTED,
}

object WallpaperApplyHelper {

  fun isLiveWallpaperActive(context: Context): Boolean {
    return try {
      val info = WallpaperManager.getInstance(context).wallpaperInfo ?: return false
      info.packageName == context.packageName &&
        info.serviceName == MatrixWallpaperService::class.java.name
    } catch (_: Exception) {
      false
    }
  }

  fun openLiveWallpaperPreview(context: Context): ApplyLaunchResult {
    val component = ComponentName(context, MatrixWallpaperService::class.java)
    val directIntent =
      Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
        putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, component)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return try {
      context.startActivity(directIntent)
      ApplyLaunchResult.OPENED_DIRECT
    } catch (_: Exception) {
      val chooserIntent =
        Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
          addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
      try {
        context.startActivity(chooserIntent)
        ApplyLaunchResult.OPENED_CHOOSER
      } catch (_: ActivityNotFoundException) {
        ApplyLaunchResult.UNSUPPORTED
      } catch (_: Exception) {
        ApplyLaunchResult.UNSUPPORTED
      }
    }
  }

  fun openSystemWallpaperChooser(context: Context): ApplyLaunchResult {
    val intent =
      Intent(Intent.ACTION_SET_WALLPAPER).let {
        Intent.createChooser(it, context.getString(R.string.apply_open_chooser))
          .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    return try {
      context.startActivity(intent)
      ApplyLaunchResult.OPENED_CHOOSER
    } catch (_: Exception) {
      ApplyLaunchResult.UNSUPPORTED
    }
  }

  suspend fun applyStaticSnapshot(
    context: Context,
    config: MatrixConfig,
    target: WallpaperTarget,
  ): Result<Unit> =
    withContext(Dispatchers.IO) {
      runCatching {
        val metrics = context.resources.displayMetrics
        val maxW = 1440
        val maxH = 3200
        val rawW = metrics.widthPixels.coerceAtLeast(720)
        val rawH = metrics.heightPixels.coerceAtLeast(1280)
        val scale = minOf(1f, maxW.toFloat() / rawW, maxH.toFloat() / rawH)
        val width = (rawW * scale).toInt().coerceAtLeast(540)
        val height = (rawH * scale).toInt().coerceAtLeast(960)

        val typeface =
          try {
            ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
          } catch (_: Exception) {
            Typeface.MONOSPACE
          }

        val engine = MatrixRainEngine(typeface)
        val fontSizePx =
          TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_SP,
            config.fontSizeSp,
            metrics,
          ) * scale

        val renderConfig = config.copy(isPaused = false)
        engine.ensureLayout(width.toFloat(), height.toFloat(), fontSizePx, renderConfig)
        repeat(48) { engine.step(0.045f, renderConfig) }

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
          val canvas = Canvas(bitmap)
          engine.draw(
            canvas = canvas,
            config = renderConfig,
            bgColor = renderConfig.palette.background,
            primaryColor = renderConfig.palette.primary,
            secondaryColor = renderConfig.palette.secondary,
            tailColor = renderConfig.palette.tail,
            headColor = renderConfig.palette.head,
          )
          val manager = WallpaperManager.getInstance(context)
          manager.setBitmap(bitmap, null, true, target.flags)
          Unit
        } finally {
          bitmap.recycle()
        }
      }
    }
}
