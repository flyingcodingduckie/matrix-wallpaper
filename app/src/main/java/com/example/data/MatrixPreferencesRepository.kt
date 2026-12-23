package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.GlyphSet
import com.example.model.MatrixConfig
import com.example.model.MatrixPalette
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.matrixDataStore: DataStore<Preferences> by preferencesDataStore(name = "matrix_settings")

class MatrixPreferencesRepository(private val context: Context) {

  private object Keys {
    val PALETTE_ID = stringPreferencesKey("palette_id")
    val GLYPH_SET_ID = stringPreferencesKey("glyph_set_id")
    val SPEED = floatPreferencesKey("speed")
    val DENSITY = floatPreferencesKey("density")
    val TRAIL_LENGTH = floatPreferencesKey("trail_length")
    val FONT_SIZE_SP = floatPreferencesKey("font_size_sp")
    val GLOW_INTENSITY = floatPreferencesKey("glow_intensity")
    val MUTATION_RATE = floatPreferencesKey("mutation_rate")
    val PARALLAX_DEPTH = booleanPreferencesKey("parallax_depth")
    val SCANLINES = booleanPreferencesKey("scanlines")
    val MIRROR_GLYPHS = booleanPreferencesKey("mirror_glyphs")
    val TOUCH_RIPPLES = booleanPreferencesKey("touch_ripples")
    val SHOW_CLOCK = booleanPreferencesKey("show_clock")
    val SHOW_FPS = booleanPreferencesKey("show_fps")
  }

  val configFlow: Flow<MatrixConfig> =
    context.matrixDataStore.data.map { prefs ->
      MatrixConfig(
        palette = MatrixPalette.fromId(prefs[Keys.PALETTE_ID]),
        glyphSet = GlyphSet.fromId(prefs[Keys.GLYPH_SET_ID]),
        speed = (prefs[Keys.SPEED] ?: 1.0f).coerceIn(0.3f, 3.0f),
        density = (prefs[Keys.DENSITY] ?: 1.0f).coerceIn(0.5f, 1.6f),
        trailLength = (prefs[Keys.TRAIL_LENGTH] ?: 1.0f).coerceIn(0.4f, 1.8f),
        fontSizeSp = (prefs[Keys.FONT_SIZE_SP] ?: 16f).coerceIn(10f, 28f),
        glowIntensity = (prefs[Keys.GLOW_INTENSITY] ?: 1.0f).coerceIn(0f, 1.5f),
        mutationRate = (prefs[Keys.MUTATION_RATE] ?: 1.0f).coerceIn(0f, 2.0f),
        parallaxDepth = prefs[Keys.PARALLAX_DEPTH] ?: true,
        scanlines = prefs[Keys.SCANLINES] ?: true,
        mirrorGlyphs = prefs[Keys.MIRROR_GLYPHS] ?: true,
        touchRipples = prefs[Keys.TOUCH_RIPPLES] ?: true,
        showClock = prefs[Keys.SHOW_CLOCK] ?: false,
        showFps = prefs[Keys.SHOW_FPS] ?: false,
      )
    }

  suspend fun saveConfig(config: MatrixConfig) {
    context.matrixDataStore.edit { prefs ->
      prefs[Keys.PALETTE_ID] = config.palette.id
      prefs[Keys.GLYPH_SET_ID] = config.glyphSet.id
      prefs[Keys.SPEED] = config.speed
      prefs[Keys.DENSITY] = config.density
      prefs[Keys.TRAIL_LENGTH] = config.trailLength
      prefs[Keys.FONT_SIZE_SP] = config.fontSizeSp
      prefs[Keys.GLOW_INTENSITY] = config.glowIntensity
      prefs[Keys.MUTATION_RATE] = config.mutationRate
      prefs[Keys.PARALLAX_DEPTH] = config.parallaxDepth
      prefs[Keys.SCANLINES] = config.scanlines
      prefs[Keys.MIRROR_GLYPHS] = config.mirrorGlyphs
      prefs[Keys.TOUCH_RIPPLES] = config.touchRipples
      prefs[Keys.SHOW_CLOCK] = config.showClock
      prefs[Keys.SHOW_FPS] = config.showFps
    }
  }
}
