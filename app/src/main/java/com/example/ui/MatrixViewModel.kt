package com.example.ui

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.MatrixPreferencesRepository
import com.example.model.GlyphSet
import com.example.model.MatrixConfig
import com.example.model.MatrixPalette
import com.example.model.StudioTab
import com.example.wallpaper.ApplyLaunchResult
import com.example.wallpaper.WallpaperApplyHelper
import com.example.wallpaper.WallpaperTarget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MatrixUiState(
  val config: MatrixConfig = MatrixConfig(),
  val isControlsOpen: Boolean = false,
  val isApplySheetOpen: Boolean = false,
  val isLiveWallpaperActive: Boolean = false,
  val isApplyingSnapshot: Boolean = false,
  @StringRes val statusMessageRes: Int? = null,
  val statusMessageId: Int = 0,
  val selectedTab: StudioTab = StudioTab.THEME,
  val burstSequence: Int = 0,
)

class MatrixViewModel(application: Application) : AndroidViewModel(application) {
  private val repository = MatrixPreferencesRepository(application.applicationContext)

  private val _uiState = MutableStateFlow(MatrixUiState())
  val uiState: StateFlow<MatrixUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      val saved = repository.configFlow.first()
      _uiState.update { it.copy(config = saved) }
    }
    refreshWallpaperStatus()
  }

  private fun updateConfig(persist: Boolean = true, transform: (MatrixConfig) -> MatrixConfig) {
    _uiState.update { current ->
      val updated = transform(current.config)
      if (persist) {
        viewModelScope.launch { repository.saveConfig(updated) }
      }
      current.copy(config = updated)
    }
  }

  private fun postMessage(@StringRes resId: Int) {
    _uiState.update { it.copy(statusMessageRes = resId, statusMessageId = it.statusMessageId + 1) }
  }

  fun clearStatusMessage() {
    _uiState.update { it.copy(statusMessageRes = null) }
  }

  fun refreshWallpaperStatus() {
    val active = WallpaperApplyHelper.isLiveWallpaperActive(getApplication())
    _uiState.update { it.copy(isLiveWallpaperActive = active) }
  }

  fun setApplySheetOpen(open: Boolean) {
    if (open) refreshWallpaperStatus()
    _uiState.update { current ->
      current.copy(
        isApplySheetOpen = open,
        isControlsOpen = if (open) false else current.isControlsOpen,
        config = if (open) current.config.copy(isZenMode = false) else current.config,
      )
    }
  }

  fun applyLiveWallpaper() {
    val result = WallpaperApplyHelper.openLiveWallpaperPreview(getApplication())
    when (result) {
      ApplyLaunchResult.OPENED_DIRECT -> {
        _uiState.update { it.copy(isApplySheetOpen = false) }
      }
      ApplyLaunchResult.OPENED_CHOOSER -> {
        _uiState.update { it.copy(isApplySheetOpen = false) }
        postMessage(R.string.msg_picker_fallback)
      }
      ApplyLaunchResult.UNSUPPORTED -> {
        postMessage(R.string.msg_picker_unavailable)
      }
    }
  }

  fun openSystemPicker() {
    val result = WallpaperApplyHelper.openSystemWallpaperChooser(getApplication())
    if (result == ApplyLaunchResult.UNSUPPORTED) {
      postMessage(R.string.msg_picker_unavailable)
    }
  }

  fun applyStaticSnapshot(target: WallpaperTarget) {
    if (_uiState.value.isApplyingSnapshot) return
    val currentConfig = _uiState.value.config
    _uiState.update { it.copy(isApplyingSnapshot = true) }
    viewModelScope.launch {
      val result = WallpaperApplyHelper.applyStaticSnapshot(getApplication(), currentConfig, target)
      _uiState.update { it.copy(isApplyingSnapshot = false) }
      if (result.isSuccess) {
        val msg =
          when (target) {
            WallpaperTarget.HOME -> R.string.msg_snapshot_home_applied
            WallpaperTarget.LOCK -> R.string.msg_snapshot_lock_applied
            WallpaperTarget.BOTH -> R.string.msg_snapshot_both_applied
          }
        refreshWallpaperStatus()
        postMessage(msg)
      } else {
        postMessage(R.string.msg_snapshot_failed)
      }
    }
  }

  fun selectPalette(palette: MatrixPalette) = updateConfig { it.copy(palette = palette) }

  fun selectGlyphSet(glyphSet: GlyphSet) = updateConfig { it.copy(glyphSet = glyphSet) }

  fun setSpeed(speed: Float) = updateConfig { it.copy(speed = speed.coerceIn(0.3f, 3.0f)) }

  fun setDensity(density: Float) = updateConfig { it.copy(density = density.coerceIn(0.5f, 1.6f)) }

  fun setTrailLength(length: Float) = updateConfig { it.copy(trailLength = length.coerceIn(0.4f, 1.8f)) }

  fun setFontSizeSp(sizeSp: Float) = updateConfig { it.copy(fontSizeSp = sizeSp.coerceIn(10f, 28f)) }

  fun setGlowIntensity(glow: Float) = updateConfig { it.copy(glowIntensity = glow.coerceIn(0f, 1.5f)) }

  fun setMutationRate(rate: Float) = updateConfig { it.copy(mutationRate = rate.coerceIn(0f, 2.0f)) }

  fun toggleParallax() = updateConfig { it.copy(parallaxDepth = !it.parallaxDepth) }

  fun toggleScanlines() = updateConfig { it.copy(scanlines = !it.scanlines) }

  fun toggleMirrorGlyphs() = updateConfig { it.copy(mirrorGlyphs = !it.mirrorGlyphs) }

  fun toggleTouchRipples() = updateConfig { it.copy(touchRipples = !it.touchRipples) }

  fun toggleClock() = updateConfig { it.copy(showClock = !it.showClock) }

  fun toggleFps() = updateConfig { it.copy(showFps = !it.showFps) }

  fun togglePaused() = updateConfig(persist = false) { it.copy(isPaused = !it.isPaused) }

  fun toggleZenMode() {
    _uiState.update { current ->
      val enteringZen = !current.config.isZenMode
      current.copy(
        config = current.config.copy(isZenMode = enteringZen),
        isControlsOpen = if (enteringZen) false else current.isControlsOpen,
        isApplySheetOpen = if (enteringZen) false else current.isApplySheetOpen,
      )
    }
  }

  fun exitZenMode() {
    _uiState.update { current ->
      if (!current.config.isZenMode) current
      else current.copy(config = current.config.copy(isZenMode = false))
    }
  }

  fun setControlsOpen(open: Boolean) {
    _uiState.update { current ->
      current.copy(
        isControlsOpen = open,
        isApplySheetOpen = if (open) false else current.isApplySheetOpen,
        config = if (open) current.config.copy(isZenMode = false) else current.config,
      )
    }
  }

  fun selectTab(tab: StudioTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun triggerBurst() {
    _uiState.update { it.copy(burstSequence = it.burstSequence + 1) }
  }

  fun resetDefaults() {
    updateConfig { prev ->
      MatrixConfig(
        isPaused = false,
        isZenMode = prev.isZenMode,
      )
    }
  }
}
