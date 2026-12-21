package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.SavedProgress
import com.example.game.LevelDefinitions
import com.example.ui.theme.GabeGold
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkSurface
import com.example.ui.theme.InkSurfaceHigh
import com.example.ui.theme.LevelPalettes
import com.example.ui.theme.PortalMint

@Composable
fun LevelSelectDialog(
  currentLevelIndex: Int,
  progress: SavedProgress,
  onSelectLevel: (Int) -> Unit,
  onDismiss: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier =
        Modifier
          .fillMaxWidth(0.92f)
          .widthIn(max = 520.dp)
          .border(2.dp, InkOutline, RoundedCornerShape(22.dp)),
      shape = RoundedCornerShape(22.dp),
      color = InkDark,
    ) {
      Column(modifier = Modifier.padding(18.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column {
            Text(
              text = stringResource(R.string.level_select_title),
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text =
                "${stringResource(R.string.label_cleared)}: ${progress.clearedLevels.size}/${LevelDefinitions.levels.size}  ·  ${stringResource(R.string.label_total_deaths)}: ${progress.totalDeaths}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("level_select_close"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = stringResource(R.string.btn_close),
              tint = MaterialTheme.colorScheme.onSurface,
            )
          }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyVerticalGrid(
          columns = GridCells.Fixed(2),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          contentPadding = PaddingValues(bottom = 4.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          items(LevelDefinitions.levels, key = { it.index }) { level ->
            val palette = LevelPalettes[level.paletteIndex % LevelPalettes.size]
            val isCleared = progress.clearedLevels.contains(level.index)
            val isCurrent = level.index == currentLevelIndex
            val best = progress.bestDeaths[level.index]

            Box(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(14.dp))
                  .background(if (isCurrent) InkSurfaceHigh else InkSurface)
                  .border(
                    width = if (isCurrent) 2.dp else 1.5.dp,
                    color = if (isCurrent) GabeGold else InkOutline,
                    shape = RoundedCornerShape(14.dp),
                  )
                  .clickable { onSelectLevel(level.index) }
                  .testTag("level_card_${level.index + 1}")
                  .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
              Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                  ) {
                    Box(
                      modifier =
                        Modifier
                          .size(12.dp)
                          .clip(RoundedCornerShape(3.dp))
                          .background(palette.background),
                    )
                    Text(
                      text = "0${level.index + 1}".takeLast(2),
                      style = MaterialTheme.typography.labelLarge,
                      color = if (isCurrent) GabeGold else MaterialTheme.colorScheme.onSurface,
                    )
                  }
                  if (isCleared) {
                    Icon(
                      imageVector = Icons.Rounded.CheckCircle,
                      contentDescription = stringResource(R.string.label_cleared),
                      tint = PortalMint,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }

                Text(
                  text = level.name,
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )

                Text(
                  text = if (best != null) "${stringResource(R.string.label_best)}: $best ☠" else "UNTESTED",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (best != null) PortalMint else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    }
  }
}
