package com.example.model

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.example.R

enum class MatrixPalette(
  val id: String,
  @StringRes val labelRes: Int,
  val primary: Color,
  val secondary: Color,
  val tail: Color,
  val head: Color,
  val background: Color,
  val surface: Color,
  val surfaceVariant: Color,
  val onSurface: Color,
  val isPrism: Boolean = false,
) {
  EMERALD(
    id = "emerald",
    labelRes = R.string.theme_emerald,
    primary = Color(0xFF00FF41),
    secondary = Color(0xFF00C832),
    tail = Color(0xFF004D14),
    head = Color(0xFFE8FFF0),
    background = Color(0xFF010803),
    surface = Color(0xCC041409),
    surfaceVariant = Color(0xE0082311),
    onSurface = Color(0xFFD9FFE2),
  ),
  CYAN(
    id = "cyan",
    labelRes = R.string.theme_cyan,
    primary = Color(0xFF00E5FF),
    secondary = Color(0xFF00A3CC),
    tail = Color(0xFF003B52),
    head = Color(0xFFE6FCFF),
    background = Color(0xFF01060A),
    surface = Color(0xCC04111A),
    surfaceVariant = Color(0xE0081F2E),
    onSurface = Color(0xFFD6F9FF),
  ),
  CRIMSON(
    id = "crimson",
    labelRes = R.string.theme_crimson,
    primary = Color(0xFFFF2A4D),
    secondary = Color(0xFFD41639),
    tail = Color(0xFF4D0614),
    head = Color(0xFFFFE8EC),
    background = Color(0xFF0A0103),
    surface = Color(0xCC170408),
    surfaceVariant = Color(0xE0290810),
    onSurface = Color(0xFFFFD6DD),
  ),
  AMBER(
    id = "amber",
    labelRes = R.string.theme_amber,
    primary = Color(0xFFFFB000),
    secondary = Color(0xFFD98200),
    tail = Color(0xFF4D2900),
    head = Color(0xFFFFF6DC),
    background = Color(0xFF0A0600),
    surface = Color(0xCC170E02),
    surfaceVariant = Color(0xE0261804),
    onSurface = Color(0xFFFFECC2),
  ),
  ULTRAVIOLET(
    id = "ultraviolet",
    labelRes = R.string.theme_ultraviolet,
    primary = Color(0xFFB347FF),
    secondary = Color(0xFF8A2BE2),
    tail = Color(0xFF2D0A4D),
    head = Color(0xFFF5E6FF),
    background = Color(0xFF07010D),
    surface = Color(0xCC120420),
    surfaceVariant = Color(0xE01F0836),
    onSurface = Color(0xFFECD6FF),
  ),
  FROST(
    id = "frost",
    labelRes = R.string.theme_frost,
    primary = Color(0xFFDDE6F0),
    secondary = Color(0xFF9FB0C4),
    tail = Color(0xFF2C3642),
    head = Color(0xFFFFFFFF),
    background = Color(0xFF040507),
    surface = Color(0xCC0D1014),
    surfaceVariant = Color(0xE0181D24),
    onSurface = Color(0xFFEEF3F8),
  ),
  PRISM(
    id = "prism",
    labelRes = R.string.theme_prism,
    primary = Color(0xFF00FFB3),
    secondary = Color(0xFF6B5BFF),
    tail = Color(0xFF1A1440),
    head = Color(0xFFFFFFFF),
    background = Color(0xFF030308),
    surface = Color(0xCC0B0B17),
    surfaceVariant = Color(0xE015152B),
    onSurface = Color(0xFFF0F2FF),
    isPrism = true,
  );

  companion object {
    fun fromId(id: String?): MatrixPalette = entries.find { it.id == id } ?: EMERALD
  }
}

enum class GlyphSet(
  val id: String,
  @StringRes val labelRes: Int,
  val preview: String,
  val rawChars: String,
) {
  MATRIX_MIX(
    id = "matrix_mix",
    labelRes = R.string.glyph_matrix_mix,
    preview = "ｱｲｳ01ZЖΩ",
    rawChars = "アイウエオカキクケコサシスセソタチツテトナニヌネノハヒフヘホマミムメモヤユヨラリルレロワヲン0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ:=*+-<>¦｜",
  ),
  KATAKANA(
    id = "katakana",
    labelRes = R.string.glyph_katakana,
    preview = "ｱｲｳｴｵｶｷｸ",
    rawChars = "アイウエオカキクケコサシスセソタチツテトナニヌネノハヒフヘホマミムメモヤユヨラリルレロワヲンガギグゲゴザジズゼゾダヂヅデド",
  ),
  BINARY(
    id = "binary",
    labelRes = R.string.glyph_binary,
    preview = "01011001",
    rawChars = "010101101001",
  ),
  HEX(
    id = "hex",
    labelRes = R.string.glyph_hex,
    preview = "0F9A3C7E",
    rawChars = "0123456789ABCDEF",
  ),
  CYBER_RUNES(
    id = "cyber_runes",
    labelRes = R.string.glyph_cyber_runes,
    preview = "ΩΔΨΦ∑λΞ≡",
    rawChars = "ΩΔΨΦΣΛΞΘΠΓαβγδεζηθλμξπρστφχψω∑∏√∞≈≠≡≤≥⊕⊗∆∇◊◈✦",
  );

  val glyphs: Array<String> = rawChars.map { it.toString() }.toTypedArray()

  companion object {
    fun fromId(id: String?): GlyphSet = entries.find { it.id == id } ?: MATRIX_MIX
  }
}

data class MatrixConfig(
  val palette: MatrixPalette = MatrixPalette.EMERALD,
  val glyphSet: GlyphSet = GlyphSet.MATRIX_MIX,
  val speed: Float = 1.0f,
  val density: Float = 1.0f,
  val trailLength: Float = 1.0f,
  val fontSizeSp: Float = 16f,
  val glowIntensity: Float = 1.0f,
  val mutationRate: Float = 1.0f,
  val parallaxDepth: Boolean = true,
  val scanlines: Boolean = true,
  val mirrorGlyphs: Boolean = true,
  val touchRipples: Boolean = true,
  val showClock: Boolean = false,
  val showFps: Boolean = false,
  val isPaused: Boolean = false,
  val isZenMode: Boolean = false,
)

enum class StudioTab(@StringRes val labelRes: Int) {
  THEME(R.string.tab_theme),
  GLYPHS(R.string.tab_glyphs),
  MOTION(R.string.tab_motion),
  FX(R.string.tab_fx),
}
