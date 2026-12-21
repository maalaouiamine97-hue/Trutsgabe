package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GabeMood
import com.example.ui.theme.GabeGold
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkSurface

@Composable
fun GabeNarratorBar(
  mood: GabeMood,
  typedText: String,
  lineToken: Long,
  isMuted: Boolean,
  modifier: Modifier = Modifier,
) {
  val bounce = remember { Animatable(1f) }
  LaunchedEffect(lineToken, isMuted) {
    if (!isMuted) {
      bounce.snapTo(1.12f)
      bounce.animateTo(
        1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
      )
    }
  }

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(InkSurface)
        .border(1.5.dp, if (isMuted) InkOutline else GabeGold.copy(alpha = 0.65f), RoundedCornerShape(14.dp))
        .padding(horizontal = 10.dp, vertical = 8.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    Crossfade(
      targetState = mood,
      label = "gabe_mood",
      modifier =
        Modifier
          .size(46.dp)
          .graphicsLayer {
            scaleX = bounce.value
            scaleY = bounce.value
            alpha = if (isMuted) 0.45f else 1f
          }
          .clip(RoundedCornerShape(10.dp))
          .border(1.5.dp, if (isMuted) InkOutline else GabeGold, RoundedCornerShape(10.dp)),
    ) { targetMood ->
      val resId =
        when (targetMood) {
          GabeMood.SMUG -> R.drawable.img_gabe_smug_1797855503731
          GabeMood.LAUGHING -> R.drawable.img_gabe_laugh_1797855504351
          GabeMood.SHOCKED -> R.drawable.img_gabe_shocked_1797855506306
        }
      Image(
        painter = painterResource(id = resId),
        contentDescription = stringResource(R.string.gabe_name),
        contentScale = ContentScale.Crop,
        modifier = Modifier.size(46.dp),
      )
    }

    Column(
      modifier = Modifier.weight(1f),
      verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
      Text(
        text = stringResource(R.string.gabe_name),
        style = MaterialTheme.typography.labelSmall,
        color = if (isMuted) MaterialTheme.colorScheme.onSurfaceVariant else GabeGold,
      )
      Text(
        text = if (isMuted) stringResource(R.string.gabe_muted_label) else typedText.ifEmpty { "…" },
        style = MaterialTheme.typography.bodyMedium,
        color =
          if (isMuted) MaterialTheme.colorScheme.onSurfaceVariant
          else MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
