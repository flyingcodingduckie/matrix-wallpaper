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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MatrixViewModel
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
  var currentFps by remember { mutableIntStateOf(0) }
  var showZenHint by remember { mutableStateOf(false) }

  LaunchedEffect(config.isZenMode) {
    if (config.isZenMode) {
      showZenHint = true
      delay(2200L)
      showZenHint = false
    } else {
      showZenHint = false
    }
  }

  BackHandler(enabled = uiState.isControlsOpen || config.isZenMode) {
    when {
      uiState.isControlsOpen -> viewModel.setControlsOpen(false)
      config.isZenMode -> viewModel.exitZenMode()
    }
  }

  MatrixRainTheme(palette = config.palette) {
    Box(modifier = Modifier.fillMaxSize()) {
      MatrixRainCanvas(
        config = config,
        burstSequence = uiState.burstSequence,
        onCanvasTap = {
          when {
            config.isZenMode -> viewModel.exitZenMode()
            uiState.isControlsOpen -> viewModel.setControlsOpen(false)
          }
        },
        onFpsSample = { fps -> currentFps = fps },
      )

      MatrixHudOverlay(
        config = config,
        isControlsOpen = uiState.isControlsOpen,
        currentFps = currentFps,
        showZenHint = showZenHint,
        onSelectPalette = viewModel::selectPalette,
        onToggleClock = viewModel::toggleClock,
        onTriggerBurst = viewModel::triggerBurst,
        onTogglePaused = viewModel::togglePaused,
        onToggleControls = { viewModel.setControlsOpen(!uiState.isControlsOpen) },
        onEnterZen = viewModel::toggleZenMode,
      )

      MatrixControlsSheet(
        visible = uiState.isControlsOpen && !config.isZenMode,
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
        onClose = { viewModel.setControlsOpen(false) },
      )
    }
  }
}
