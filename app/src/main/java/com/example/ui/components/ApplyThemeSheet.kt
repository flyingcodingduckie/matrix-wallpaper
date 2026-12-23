package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.wallpaper.WallpaperTarget

@Composable
fun ApplyThemeSheet(
  visible: Boolean,
  isLiveWallpaperActive: Boolean,
  isApplyingSnapshot: Boolean,
  onApplyLive: () -> Unit,
  onApplyStatic: (WallpaperTarget) -> Unit,
  onOpenChooser: () -> Unit,
  onDismiss: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val primary = MaterialTheme.colorScheme.primary
  val surface = MaterialTheme.colorScheme.surface
  val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
  val onSurface = MaterialTheme.colorScheme.onSurface
  val outline = MaterialTheme.colorScheme.outline

  Box(modifier = modifier.fillMaxSize()) {
    // Scrim backdrop to dismiss on outside tap
    AnimatedVisibility(
      visible = visible,
      enter = fadeIn(),
      exit = fadeOut(),
    ) {
      Box(
        modifier =
          Modifier.fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .clickable(
              interactionSource = remember { MutableInteractionSource() },
              indication = null,
              onClick = onDismiss,
            )
      )
    }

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
          .padding(horizontal = 14.dp, vertical = 14.dp)
          .widthIn(max = 520.dp)
          .fillMaxWidth(),
    ) {
      Surface(
        shape = RoundedCornerShape(26.dp),
        color = surface.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, outline),
        tonalElevation = 8.dp,
        modifier = Modifier.fillMaxWidth().testTag("apply_theme_sheet"),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          // Header
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Wallpaper,
                contentDescription = null,
                tint = primary,
                modifier = Modifier.size(19.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = stringResource(R.string.apply_sheet_title),
                style = MaterialTheme.typography.titleMedium,
                color = primary,
              )
            }
            IconButton(
              onClick = onDismiss,
              modifier = Modifier.testTag("apply_sheet_close"),
            ) {
              Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = stringResource(R.string.cd_close_controls),
                tint = onSurface.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
              )
            }
          }

          // Live status banner
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isLiveWallpaperActive) primary.copy(alpha = 0.14f) else surfaceVariant.copy(alpha = 0.6f),
            border = BorderStroke(1.dp, if (isLiveWallpaperActive) primary.copy(alpha = 0.55f) else outline),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.Top,
            ) {
              Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(top = 2.dp),
              ) {
                if (isLiveWallpaperActive) {
                  Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = primary,
                    modifier = Modifier.size(18.dp),
                  )
                } else {
                  Box(
                    modifier = Modifier.size(10.dp).clip(CircleShape).background(primary)
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text =
                    stringResource(
                      if (isLiveWallpaperActive) R.string.apply_status_active
                      else R.string.apply_status_inactive
                    ),
                  style = MaterialTheme.typography.labelLarge,
                  color = if (isLiveWallpaperActive) primary else onSurface,
                )
                Text(
                  text =
                    stringResource(
                      if (isLiveWallpaperActive) R.string.apply_status_active_desc
                      else R.string.apply_status_inactive_desc
                    ),
                  style = MaterialTheme.typography.bodySmall,
                  color = onSurface.copy(alpha = 0.78f),
                )
              }
            }
          }

          // Primary CTA: Live Wallpaper
          Button(
            onClick = onApplyLive,
            colors = ButtonDefaults.buttonColors(containerColor = primary, contentColor = Color(0xFF010803)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).testTag("apply_live_wallpaper_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Wallpaper,
              contentDescription = null,
              modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text =
                stringResource(
                  if (isLiveWallpaperActive) R.string.apply_live_reapply_button
                  else R.string.apply_live_button
                ),
              style = MaterialTheme.typography.labelLarge,
              maxLines = 1,
              softWrap = false,
            )
          }

          // Static Snapshot Wallpaper section
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = stringResource(R.string.apply_static_title),
                  style = MaterialTheme.typography.bodyMedium,
                  color = onSurface,
                )
                Text(
                  text = stringResource(R.string.apply_static_subtitle),
                  style = MaterialTheme.typography.bodySmall,
                  color = onSurface.copy(alpha = 0.65f),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              if (isApplyingSnapshot) {
                CircularProgressIndicator(
                  color = primary,
                  strokeWidth = 2.dp,
                  modifier = Modifier.size(18.dp),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              SnapshotTargetButton(
                label = stringResource(R.string.apply_target_home),
                icon = Icons.Filled.Home,
                enabled = !isApplyingSnapshot,
                onClick = { onApplyStatic(WallpaperTarget.HOME) },
                testTag = "apply_snapshot_home",
                modifier = Modifier.weight(1f),
              )
              SnapshotTargetButton(
                label = stringResource(R.string.apply_target_lock),
                icon = Icons.Filled.Lock,
                enabled = !isApplyingSnapshot,
                onClick = { onApplyStatic(WallpaperTarget.LOCK) },
                testTag = "apply_snapshot_lock",
                modifier = Modifier.weight(1f),
              )
              SnapshotTargetButton(
                label = stringResource(R.string.apply_target_both),
                icon = Icons.Filled.Smartphone,
                enabled = !isApplyingSnapshot,
                onClick = { onApplyStatic(WallpaperTarget.BOTH) },
                testTag = "apply_snapshot_both",
                modifier = Modifier.weight(1f),
              )
            }
          }

          // Fallback system wallpaper chooser
          TextButton(
            onClick = onOpenChooser,
            modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 48.dp).testTag("apply_open_chooser_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.OpenInNew,
              contentDescription = null,
              tint = primary,
              modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = stringResource(R.string.apply_open_chooser),
              style = MaterialTheme.typography.labelLarge,
              color = primary,
              maxLines = 1,
              softWrap = false,
            )
          }

          Spacer(modifier = Modifier.height(0.dp))
          Text(
            text = stringResource(R.string.apply_note_material_you),
            style = MaterialTheme.typography.bodySmall,
            color = onSurface.copy(alpha = 0.56f),
          )
        }
      }
    }
  }
}

@Composable
private fun SnapshotTargetButton(
  label: String,
  icon: ImageVector,
  enabled: Boolean,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  val primary = MaterialTheme.colorScheme.primary
  val onSurface = MaterialTheme.colorScheme.onSurface
  OutlinedButton(
    onClick = onClick,
    enabled = enabled,
    border = BorderStroke(1.dp, primary.copy(alpha = 0.38f)),
    colors = ButtonDefaults.outlinedButtonColors(contentColor = onSurface),
    shape = RoundedCornerShape(12.dp),
    modifier = modifier.heightIn(min = 48.dp).testTag(testTag),
  ) {
    Icon(imageVector = icon, contentDescription = null, tint = primary, modifier = Modifier.size(16.dp))
    Spacer(modifier = Modifier.width(4.dp))
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      maxLines = 1,
      softWrap = false,
    )
  }
}
