package com.example

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MatrixViewModel
import com.example.ui.components.ApplyThemeSheet
import com.example.ui.components.MatrixControlsSheet
import com.example.ui.components.MatrixHudOverlay
import com.example.ui.components.MatrixRainCanvas
import com.example.ui.theme.MatrixRainTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
    )
    setContent { MatrixRainApp() }
  }
}

@Composable
fun MatrixRainApp(viewModel: MatrixViewModel = viewModel()) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val config = uiState.config
  val lifecycleOwner = LocalLifecycleOwner.current
  var currentFps by remember { mutableIntStateOf(0) }
  var showZenHint by remember { mutableStateOf(false) }

  // Refresh live wallpaper active status whenever user returns from system wallpaper preview
  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        viewModel.refreshWallpaperStatus()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  LaunchedEffect(config.isZenMode) {
    if (config.isZenMode) {
      showZenHint = true
      delay(2200L)
      showZenHint = false
    } else {
      showZenHint = false
    }
  }

  LaunchedEffect(uiState.statusMessageId) {
    if (uiState.statusMessageRes != null) {
      delay(2800L)
      viewModel.clearStatusMessage()
    }
  }

  BackHandler(enabled = uiState.isApplySheetOpen || uiState.isControlsOpen || config.isZenMode) {
    when {
      uiState.isApplySheetOpen -> viewModel.setApplySheetOpen(false)
      uiState.isControlsOpen -> viewModel.setControlsOpen(false)
      config.isZenMode -> viewModel.exitZenMode()
    }
  }

  val statusMessage = uiState.statusMessageRes?.let { stringResource(it) }

  MatrixRainTheme(palette = config.palette) {
    Box(modifier = Modifier.fillMaxSize()) {
      MatrixRainCanvas(
        config = config,
        burstSequence = uiState.burstSequence,
        onCanvasTap = {
          when {
            config.isZenMode -> viewModel.exitZenMode()
            uiState.isApplySheetOpen -> viewModel.setApplySheetOpen(false)
            uiState.isControlsOpen -> viewModel.setControlsOpen(false)
          }
        },
        onFpsSample = { fps -> currentFps = fps },
      )

      MatrixHudOverlay(
        config = config,
        isControlsOpen = uiState.isControlsOpen,
        isApplySheetOpen = uiState.isApplySheetOpen,
        isLiveWallpaperActive = uiState.isLiveWallpaperActive,
        currentFps = currentFps,
        showZenHint = showZenHint,
        statusMessage = statusMessage,
        onSelectPalette = viewModel::selectPalette,
        onToggleClock = viewModel::toggleClock,
        onOpenApplySheet = { viewModel.setApplySheetOpen(true) },
        onTogglePaused = viewModel::togglePaused,
        onToggleControls = { viewModel.setControlsOpen(!uiState.isControlsOpen) },
        onEnterZen = viewModel::toggleZenMode,
      )

      MatrixControlsSheet(
        visible = uiState.isControlsOpen && !config.isZenMode && !uiState.isApplySheetOpen,
        config = config,
        selectedTab = uiState.selectedTab,
        onSelectTab = viewModel::selectTab,
        onSelectPalette = viewModel::selectPalette,
        onSelectGlyphSet = viewModel::selectGlyphSet,
        onSpeedChange = viewModel::setSpeed,
        onDensityChange = viewModel::setDensity,
        onTrailChange = viewModel::setTrailLength,
        onFontSizeChange = viewModel::setFontSizeSp,
        onGlowChange = viewModel::setGlowIntensity,
        onMutationChange = viewModel::setMutationRate,
        onToggleParallax = viewModel::toggleParallax,
        onToggleScanlines = viewModel::toggleScanlines,
        onToggleMirror = viewModel::toggleMirrorGlyphs,
        onToggleRipples = viewModel::toggleTouchRipples,
        onToggleClock = viewModel::toggleClock,
        onToggleFps = viewModel::toggleFps,
        onTriggerBurst = viewModel::triggerBurst,
        onResetDefaults = viewModel::resetDefaults,
        onOpenApplySheet = { viewModel.setApplySheetOpen(true) },
        onClose = { viewModel.setControlsOpen(false) },
      )

      ApplyThemeSheet(
        visible = uiState.isApplySheetOpen && !config.isZenMode,
        isLiveWallpaperActive = uiState.isLiveWallpaperActive,
        isApplyingSnapshot = uiState.isApplyingSnapshot,
        onApplyLive = viewModel::applyLiveWallpaper,
        onApplyStatic = viewModel::applyStaticSnapshot,
        onOpenChooser = viewModel::openSystemPicker,
        onDismiss = { viewModel.setApplySheetOpen(false) },
      )
    }
  }
}
