package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.InputState
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.GabeGold
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkSurfaceHigh
import com.example.ui.theme.PortalMint

/**
 * Multi-touch arcade controls. Each pad tracks its own pointer stream independently so the
 * player can slide seamlessly between Left and Right while simultaneously tapping Jump.
 */
@Composable
fun TouchControlsOverlay(
  input: InputState,
  compact: Boolean,
  modifier: Modifier = Modifier,
) {
  val haptics = LocalHapticFeedback.current
  var leftPressed by remember { mutableStateOf(false) }
  var rightPressed by remember { mutableStateOf(false) }
  var jumpPressed by remember { mutableStateOf(false) }

  val dirWidth = if (compact) 148.dp else 168.dp
  val padHeight = if (compact) 68.dp else 82.dp
  val jumpSize = if (compact) 74.dp else 90.dp
  val alphaBase = if (compact) 0.78f else 1f

  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Combined Left/Right sliding touch rocker so rolling a thumb between directions feels instant
    Box(
      modifier =
        Modifier
          .width(dirWidth)
          .height(padHeight)
          .testTag("dpad_move")
          .pointerInput(Unit) {
            awaitPointerEventScope {
              while (true) {
                val event = awaitPointerEvent()
                val activeChanges = event.changes.filter { it.pressed }
                val midX = size.width * 0.5f
                val wantLeft = activeChanges.any { it.position.x < midX }
                val wantRight = activeChanges.any { it.position.x >= midX }

                if (wantLeft != leftPressed || wantRight != rightPressed) {
                  if ((wantLeft && !leftPressed) || (wantRight && !rightPressed)) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  }
                  leftPressed = wantLeft
                  rightPressed = wantRight
                  input.left = wantLeft
                  input.right = wantRight
                }
                event.changes.forEach { it.consume() }
              }
            }
          },
    ) {
      Row(
        modifier = Modifier.matchParentSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        val leftDesc = stringResource(R.string.ctrl_left)
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(padHeight)
              .graphicsLayer {
                scaleX = if (leftPressed) 0.94f else 1f
                scaleY = if (leftPressed) 0.94f else 1f
                alpha = alphaBase
              }
              .clip(RoundedCornerShape(18.dp))
              .background(if (leftPressed) GabeGold else InkSurfaceHigh)
              .border(2.dp, if (leftPressed) GabeGold else InkOutline, RoundedCornerShape(18.dp))
              .semantics { contentDescription = leftDesc }
              .testTag("btn_move_left"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            contentDescription = null,
            tint = if (leftPressed) InkDark else ChalkWhite,
            modifier = Modifier.size(38.dp),
          )
        }

        val rightDesc = stringResource(R.string.ctrl_right)
        Box(
          modifier =
            Modifier
              .weight(1f)
              .height(padHeight)
              .graphicsLayer {
                scaleX = if (rightPressed) 0.94f else 1f
                scaleY = if (rightPressed) 0.94f else 1f
                alpha = alphaBase
              }
              .clip(RoundedCornerShape(18.dp))
              .background(if (rightPressed) GabeGold else InkSurfaceHigh)
              .border(2.dp, if (rightPressed) GabeGold else InkOutline, RoundedCornerShape(18.dp))
              .semantics { contentDescription = rightDesc }
              .testTag("btn_move_right"),
          contentAlignment = Alignment.Center,
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = if (rightPressed) InkDark else ChalkWhite,
            modifier = Modifier.size(38.dp),
          )
        }
      }
    }

    // Crisp Jump button
    val jumpDesc = stringResource(R.string.ctrl_jump)
    Box(
      modifier =
        Modifier
          .size(jumpSize)
          .graphicsLayer {
            scaleX = if (jumpPressed) 0.91f else 1f
            scaleY = if (jumpPressed) 0.91f else 1f
            alpha = alphaBase
          }
          .clip(CircleShape)
          .background(if (jumpPressed) PortalMint else InkSurfaceHigh)
          .border(2.5.dp, if (jumpPressed) Color.White else PortalMint, CircleShape)
          .semantics { contentDescription = jumpDesc }
          .testTag("btn_jump")
          .pointerInput(Unit) {
            awaitPointerEventScope {
              while (true) {
                val event = awaitPointerEvent()
                val pressed = event.changes.any { it.pressed }
                if (pressed && !jumpPressed) {
                  jumpPressed = true
                  input.jumpHeld = true
                  input.jumpJustPressed = true
                  haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                } else if (!pressed && jumpPressed) {
                  jumpPressed = false
                  input.jumpHeld = false
                  input.jumpJustReleased = true
                }
                event.changes.forEach { it.consume() }
              }
            }
          },
      contentAlignment = Alignment.Center,
    ) {
      Icon(
        imageVector = Icons.Rounded.KeyboardArrowUp,
        contentDescription = null,
        tint = if (jumpPressed) InkDark else PortalMint,
        modifier = Modifier.size(if (compact) 34.dp else 40.dp),
      )
      if (!compact) {
        Text(
          text = "JUMP",
          style = MaterialTheme.typography.labelSmall,
          color = if (jumpPressed) InkDark else ChalkWhite.copy(alpha = 0.72f),
          modifier = Modifier.align(Alignment.BottomCenter).graphicsLayer { translationY = -12f },
        )
      }
    }
  }
}
