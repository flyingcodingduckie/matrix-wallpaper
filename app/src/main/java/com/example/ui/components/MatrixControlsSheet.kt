package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.GlyphSet
import com.example.model.MatrixConfig
import com.example.model.MatrixPalette
import com.example.model.StudioTab
import kotlin.math.roundToInt

@Composable
fun MatrixControlsSheet(
  visible: Boolean,
  config: MatrixConfig,
  selectedTab: StudioTab,
  onSelectTab: (StudioTab) -> Unit,
  onSelectPalette: (MatrixPalette) -> Unit,
  onSelectGlyphSet: (GlyphSet) -> Unit,
  onSpeedChange: (Float) -> Unit,
  onDensityChange: (Float) -> Unit,
  onTrailChange: (Float) -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onGlowChange: (Float) -> Unit,
  onMutationChange: (Float) -> Unit,
  onToggleParallax: () -> Unit,
  onToggleScanlines: () -> Unit,
  onToggleMirror: () -> Unit,
  onToggleRipples: () -> Unit,
  onToggleClock: () -> Unit,
  onToggleFps: () -> Unit,
  onTriggerBurst: () -> Unit,
  onResetDefaults: () -> Unit,
  onOpenApplySheet: () -> Unit,
  onClose: () -> Unit,
  modifier: Modifier = Modifier,
) {
  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val useSidePane = maxWidth >= 680.dp

    if (useSidePane) {
      AnimatedVisibility(
        visible = visible,
        enter =
          fadeIn() +
            slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it },
        exit =
          fadeOut() +
            slideOutHorizontally(spring(stiffness = Spring.StiffnessMedium)) { it },
        modifier =
          Modifier.align(Alignment.CenterEnd)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(top = 68.dp, bottom = 14.dp, end = 14.dp)
            .width(348.dp)
            .fillMaxHeight(),
      ) {
        StudioPanelContent(
          config = config,
          selectedTab = selectedTab,
          onSelectTab = onSelectTab,
          onSelectPalette = onSelectPalette,
          onSelectGlyphSet = onSelectGlyphSet,
          onSpeedChange = onSpeedChange,
          onDensityChange = onDensityChange,
          onTrailChange = onTrailChange,
          onFontSizeChange = onFontSizeChange,
          onGlowChange = onGlowChange,
          onMutationChange = onMutationChange,
          onToggleParallax = onToggleParallax,
          onToggleScanlines = onToggleScanlines,
          onToggleMirror = onToggleMirror,
          onToggleRipples = onToggleRipples,
          onToggleClock = onToggleClock,
          onToggleFps = onToggleFps,
          onTriggerBurst = onTriggerBurst,
          onResetDefaults = onResetDefaults,
          onOpenApplySheet = onOpenApplySheet,
          onClose = onClose,
        )
      }
    } else {
      AnimatedVisibility(
        visible = visible,
        enter =
          fadeIn() +
            slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it },
        exit =
          fadeOut() +
            slideOutVertically(spring(stiffness = Spring.StiffnessMedium)) { it },
        modifier =
          Modifier.align(Alignment.BottomCenter)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .heightIn(max = (maxHeight * 0.56f).coerceIn(300.dp, 460.dp)),
      ) {
        StudioPanelContent(
          config = config,
          selectedTab = selectedTab,
          onSelectTab = onSelectTab,
          onSelectPalette = onSelectPalette,
          onSelectGlyphSet = onSelectGlyphSet,
          onSpeedChange = onSpeedChange,
          onDensityChange = onDensityChange,
          onTrailChange = onTrailChange,
          onFontSizeChange = onFontSizeChange,
          onGlowChange = onGlowChange,
          onMutationChange = onMutationChange,
          onToggleParallax = onToggleParallax,
          onToggleScanlines = onToggleScanlines,
          onToggleMirror = onToggleMirror,
          onToggleRipples = onToggleRipples,
          onToggleClock = onToggleClock,
          onToggleFps = onToggleFps,
          onTriggerBurst = onTriggerBurst,
          onResetDefaults = onResetDefaults,
          onOpenApplySheet = onOpenApplySheet,
          onClose = onClose,
        )
      }
    }
  }
}

@Composable
private fun StudioPanelContent(
  config: MatrixConfig,
  selectedTab: StudioTab,
  onSelectTab: (StudioTab) -> Unit,
  onSelectPalette: (MatrixPalette) -> Unit,
  onSelectGlyphSet: (GlyphSet) -> Unit,
  onSpeedChange: (Float) -> Unit,
  onDensityChange: (Float) -> Unit,
  onTrailChange: (Float) -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onGlowChange: (Float) -> Unit,
  onMutationChange: (Float) -> Unit,
  onToggleParallax: () -> Unit,
  onToggleScanlines: () -> Unit,
  onToggleMirror: () -> Unit,
  onToggleRipples: () -> Unit,
  onToggleClock: () -> Unit,
  onToggleFps: () -> Unit,
  onTriggerBurst: () -> Unit,
  onResetDefaults: () -> Unit,
  onOpenApplySheet: () -> Unit,
  onClose: () -> Unit,
) {
  val primary = MaterialTheme.colorScheme.primary
  val surface = MaterialTheme.colorScheme.surface
  val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
  val onSurface = MaterialTheme.colorScheme.onSurface
  val outline = MaterialTheme.colorScheme.outline

  Surface(
    shape = RoundedCornerShape(24.dp),
    color = surface.copy(alpha = 0.90f),
    border = BorderStroke(1.dp, outline),
    tonalElevation = 6.dp,
    modifier = Modifier.fillMaxWidth().testTag("studio_controls_panel"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      // Header
      Row(
        modifier = Modifier.fillMaxWidth().padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier.size(6.dp).clip(CircleShape).background(primary)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = stringResource(R.string.studio_title),
            style = MaterialTheme.typography.titleMedium,
            color = primary,
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onOpenApplySheet,
            modifier = Modifier.testTag("studio_apply_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Wallpaper,
              contentDescription = stringResource(R.string.cd_apply_android_theme),
              tint = primary,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onClose,
            modifier = Modifier.testTag("studio_close_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = stringResource(R.string.cd_close_controls),
              tint = onSurface.copy(alpha = 0.85f),
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }

      // Segmented Tabs
      Row(
        modifier =
          Modifier.fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(surfaceVariant.copy(alpha = 0.7f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        StudioTab.entries.forEach { tab ->
          val active = tab == selectedTab
          Box(
            contentAlignment = Alignment.Center,
            modifier =
              Modifier.weight(1f)
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (active) primary.copy(alpha = 0.22f) else Color.Transparent)
                .then(
                  if (active) Modifier.border(1.dp, primary.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                  else Modifier
                )
                .testTag("studio_tab_${tab.name.lowercase()}")
                .clickable(role = Role.Tab) { onSelectTab(tab) }
                .padding(vertical = 8.dp),
          ) {
            Text(
              text = stringResource(tab.labelRes).uppercase(),
              style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
              color = if (active) primary else onSurface.copy(alpha = 0.72f),
              maxLines = 1,
              softWrap = false,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      // Tab Content
      Column(
        modifier =
          Modifier.fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        when (selectedTab) {
          StudioTab.THEME -> ThemeTabContent(config.palette, onSelectPalette)
          StudioTab.GLYPHS -> GlyphsTabContent(config.glyphSet, config.mirrorGlyphs, onSelectGlyphSet, onToggleMirror)
          StudioTab.MOTION ->
            MotionTabContent(
              config = config,
              onSpeedChange = onSpeedChange,
              onDensityChange = onDensityChange,
              onTrailChange = onTrailChange,
              onFontSizeChange = onFontSizeChange,
              onGlowChange = onGlowChange,
              onMutationChange = onMutationChange,
            )
          StudioTab.FX ->
            FxTabContent(
              config = config,
              onToggleParallax = onToggleParallax,
              onToggleScanlines = onToggleScanlines,
              onToggleMirror = onToggleMirror,
              onToggleRipples = onToggleRipples,
              onToggleClock = onToggleClock,
              onToggleFps = onToggleFps,
              onTriggerBurst = onTriggerBurst,
              onResetDefaults = onResetDefaults,
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
      }
    }
  }
}

@Composable
private fun ThemeTabContent(
  selectedPalette: MatrixPalette,
  onSelectPalette: (MatrixPalette) -> Unit,
) {
  val palettes = MatrixPalette.entries
  val rows = palettes.chunked(2)
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    rows.forEach { rowItems ->
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        rowItems.forEach { palette ->
          PaletteCard(
            palette = palette,
            selected = palette == selectedPalette,
            onClick = { onSelectPalette(palette) },
            modifier = Modifier.weight(1f),
          )
        }
        if (rowItems.size == 1) {
          Spacer(modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
private fun PaletteCard(
  palette: MatrixPalette,
  selected: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val borderColor =
    if (selected) {
      if (palette.isPrism) Color.White else palette.primary
    } else {
      palette.primary.copy(alpha = 0.24f)
    }
  val swatchBrush =
    if (palette.isPrism) {
      Brush.horizontalGradient(
        listOf(
          Color(0xFFFF3B6B),
          Color(0xFFFFD60A),
          Color(0xFF00FF94),
          Color(0xFF00C2FF),
          Color(0xFFB347FF),
        )
      )
    } else {
      Brush.horizontalGradient(listOf(palette.tail, palette.primary, palette.head))
    }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = palette.background.copy(alpha = 0.92f),
    border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
    modifier =
      modifier
        .heightIn(min = 58.dp)
        .clip(RoundedCornerShape(14.dp))
        .testTag("theme_card_${palette.id}")
        .clickable(role = Role.RadioButton, onClick = onClick),
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(palette.labelRes),
          style = MaterialTheme.typography.labelLarge,
          color = palette.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (selected) {
          Icon(
            imageVector = Icons.Filled.Check,
            contentDescription = null,
            tint = if (palette.isPrism) Color.White else palette.primary,
            modifier = Modifier.size(16.dp),
          )
        }
      }
      Box(
        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(swatchBrush)
      )
    }
  }
}

@Composable
private fun GlyphsTabContent(
  selectedSet: GlyphSet,
  mirrorGlyphs: Boolean,
  onSelectGlyphSet: (GlyphSet) -> Unit,
  onToggleMirror: () -> Unit,
) {
  val primary = MaterialTheme.colorScheme.primary
  val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
  val onSurface = MaterialTheme.colorScheme.onSurface

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    GlyphSet.entries.forEach { set ->
      val active = set == selectedSet
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (active) primary.copy(alpha = 0.14f) else surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) primary else primary.copy(alpha = 0.18f)),
        modifier =
          Modifier.fillMaxWidth()
            .heightIn(min = 54.dp)
            .clip(RoundedCornerShape(14.dp))
            .testTag("glyph_set_${set.id}")
            .clickable(role = Role.RadioButton) { onSelectGlyphSet(set) },
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(set.labelRes),
              style = MaterialTheme.typography.labelLarge,
              color = if (active) primary else onSurface,
            )
            Text(
              text = set.preview,
              style = MaterialTheme.typography.bodyMedium.copy(letterSpacing = 3.sp),
              color = onSurface.copy(alpha = 0.72f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          if (active) {
            Icon(
              imageVector = Icons.Filled.Check,
              contentDescription = null,
              tint = primary,
              modifier = Modifier.size(18.dp),
            )
          }
        }
      }
    }

    FxToggleRow(
      icon = Icons.Filled.Flip,
      title = stringResource(R.string.label_mirror),
      subtitle = stringResource(R.string.desc_mirror),
      checked = mirrorGlyphs,
      onToggle = onToggleMirror,
      testTag = "toggle_mirror_glyphs_quick",
    )
  }
}

@Composable
private fun MotionTabContent(
  config: MatrixConfig,
  onSpeedChange: (Float) -> Unit,
  onDensityChange: (Float) -> Unit,
  onTrailChange: (Float) -> Unit,
  onFontSizeChange: (Float) -> Unit,
  onGlowChange: (Float) -> Unit,
  onMutationChange: (Float) -> Unit,
) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    MatrixSliderRow(
      label = stringResource(R.string.label_speed),
      valueLabel = stringResource(R.string.value_speed_format, config.speed),
      value = config.speed,
      valueRange = 0.3f..3.0f,
      onValueChange = onSpeedChange,
      testTag = "slider_speed",
    )
    MatrixSliderRow(
      label = stringResource(R.string.label_density),
      valueLabel = stringResource(R.string.value_percent_format, (config.density * 100).roundToInt()),
      value = config.density,
      valueRange = 0.5f..1.6f,
      onValueChange = onDensityChange,
      testTag = "slider_density",
    )
    MatrixSliderRow(
      label = stringResource(R.string.label_trail),
      valueLabel = stringResource(R.string.value_percent_format, (config.trailLength * 100).roundToInt()),
      value = config.trailLength,
      valueRange = 0.4f..1.8f,
      onValueChange = onTrailChange,
      testTag = "slider_trail",
    )
    MatrixSliderRow(
      label = stringResource(R.string.label_font_size),
      valueLabel = stringResource(R.string.value_sp_format, config.fontSizeSp.roundToInt()),
      value = config.fontSizeSp,
      valueRange = 10f..28f,
      onValueChange = onFontSizeChange,
      testTag = "slider_font_size",
    )
    MatrixSliderRow(
      label = stringResource(R.string.label_glow),
      valueLabel = stringResource(R.string.value_percent_format, (config.glowIntensity * 100).roundToInt()),
      value = config.glowIntensity,
      valueRange = 0f..1.5f,
      onValueChange = onGlowChange,
      testTag = "slider_glow",
    )
    MatrixSliderRow(
      label = stringResource(R.string.label_mutation),
      valueLabel = stringResource(R.string.value_speed_format, config.mutationRate),
      value = config.mutationRate,
      valueRange = 0f..2.0f,
      onValueChange = onMutationChange,
      testTag = "slider_mutation",
    )
  }
}

@Composable
private fun MatrixSliderRow(
  label: String,
  valueLabel: String,
  value: Float,
  valueRange: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
  testTag: String,
) {
  val primary = MaterialTheme.colorScheme.primary
  val onSurface = MaterialTheme.colorScheme.onSurface
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.bodyMedium,
        color = onSurface.copy(alpha = 0.90f),
      )
      Text(
        text = valueLabel,
        style = MaterialTheme.typography.labelLarge,
        color = primary,
      )
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = valueRange,
      colors =
        SliderDefaults.colors(
          thumbColor = primary,
          activeTrackColor = primary,
          inactiveTrackColor = primary.copy(alpha = 0.22f),
        ),
      modifier = Modifier.fillMaxWidth().testTag(testTag),
    )
  }
}

@Composable
private fun FxTabContent(
  config: MatrixConfig,
  onToggleParallax: () -> Unit,
  onToggleScanlines: () -> Unit,
  onToggleMirror: () -> Unit,
  onToggleRipples: () -> Unit,
  onToggleClock: () -> Unit,
  onToggleFps: () -> Unit,
  onTriggerBurst: () -> Unit,
  onResetDefaults: () -> Unit,
) {
  val primary = MaterialTheme.colorScheme.primary
  val onSurface = MaterialTheme.colorScheme.onSurface

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    FxToggleRow(
      icon = Icons.Filled.Layers,
      title = stringResource(R.string.label_parallax),
      subtitle = stringResource(R.string.desc_parallax),
      checked = config.parallaxDepth,
      onToggle = onToggleParallax,
      testTag = "toggle_parallax",
    )
    FxToggleRow(
      icon = Icons.Filled.Tv,
      title = stringResource(R.string.label_scanlines),
      subtitle = stringResource(R.string.desc_scanlines),
      checked = config.scanlines,
      onToggle = onToggleScanlines,
      testTag = "toggle_scanlines",
    )
    FxToggleRow(
      icon = Icons.Filled.Flip,
      title = stringResource(R.string.label_mirror),
      subtitle = stringResource(R.string.desc_mirror),
      checked = config.mirrorGlyphs,
      onToggle = onToggleMirror,
      testTag = "toggle_mirror",
    )
    FxToggleRow(
      icon = Icons.Filled.TouchApp,
      title = stringResource(R.string.label_ripples),
      subtitle = stringResource(R.string.desc_ripples),
      checked = config.touchRipples,
      onToggle = onToggleRipples,
      testTag = "toggle_ripples",
    )
    FxToggleRow(
      icon = Icons.Filled.Schedule,
      title = stringResource(R.string.label_clock),
      subtitle = stringResource(R.string.desc_clock),
      checked = config.showClock,
      onToggle = onToggleClock,
      testTag = "toggle_clock",
    )
    FxToggleRow(
      icon = Icons.Filled.Speed,
      title = stringResource(R.string.label_fps),
      subtitle = stringResource(R.string.desc_fps),
      checked = config.showFps,
      onToggle = onToggleFps,
      testTag = "toggle_fps",
    )

    Spacer(modifier = Modifier.height(4.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Button(
        onClick = onTriggerBurst,
        colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = Color(0xFF010803)),
        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("action_burst_button"),
      ) {
        Icon(imageVector = Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.label_burst),
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          softWrap = false,
        )
      }
      OutlinedButton(
        onClick = onResetDefaults,
        border = BorderStroke(1.dp, primary.copy(alpha = 0.45f)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = onSurface),
        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("action_reset_button"),
      ) {
        Icon(imageVector = Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = stringResource(R.string.label_reset),
          style = MaterialTheme.typography.labelLarge,
          maxLines = 1,
          softWrap = false,
        )
      }
    }
  }
}

@Composable
private fun FxToggleRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  checked: Boolean,
  onToggle: () -> Unit,
  testTag: String,
) {
  val primary = MaterialTheme.colorScheme.primary
  val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
  val onSurface = MaterialTheme.colorScheme.onSurface

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = surfaceVariant.copy(alpha = 0.48f),
    border = BorderStroke(1.dp, if (checked) primary.copy(alpha = 0.40f) else primary.copy(alpha = 0.14f)),
    modifier =
      Modifier.fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .testTag(testTag)
        .clickable(role = Role.Switch, onClick = onToggle),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = if (checked) primary else onSurface.copy(alpha = 0.56f),
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = title,
          style = MaterialTheme.typography.bodyMedium,
          color = onSurface,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = onSurface.copy(alpha = 0.65f),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.width(8.dp))
      Switch(
        checked = checked,
        onCheckedChange = { onToggle() },
        colors =
          SwitchDefaults.colors(
            checkedThumbColor = Color(0xFF010803),
            checkedTrackColor = primary,
            uncheckedThumbColor = onSurface.copy(alpha = 0.72f),
            uncheckedTrackColor = surfaceVariant,
            uncheckedBorderColor = primary.copy(alpha = 0.3f),
          ),
      )
    }
  }
}
