package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.example.game.GameEngine
import com.example.game.InputState
import com.example.game.PLAYER_H
import com.example.game.PLAYER_W
import com.example.game.PlatformKind
import com.example.game.RuntimeBouncePad
import com.example.game.RuntimeDoor
import com.example.game.RuntimeFlag
import com.example.game.RuntimeGravityGate
import com.example.game.RuntimePlatform
import com.example.game.RuntimeSpike
import com.example.game.SpikeDir
import com.example.game.TILE
import com.example.game.WORLD_H
import com.example.game.WORLD_W
import com.example.ui.theme.InkOutline
import com.example.ui.theme.LevelPalette
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun GameCanvasViewport(
  engine: GameEngine,
  input: InputState,
  palette: LevelPalette,
  isActive: Boolean,
  modifier: Modifier = Modifier,
) {
  var frameTick by remember { mutableLongStateOf(0L) }

  LaunchedEffect(isActive, engine) {
    var lastNanos = 0L
    while (true) {
      withFrameNanos { nanos ->
        if (lastNanos == 0L) {
          lastNanos = nanos
        }
        val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
        lastNanos = nanos
        if (isActive) {
          engine.update(dt, input)
        }
        frameTick++
      }
    }
  }

  val signPaint =
    remember(palette.wall) {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = palette.wall.toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 14f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
      }
    }

  val doorIconPaint =
    remember {
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color(0xFF1A1820).toArgb()
        textAlign = Paint.Align.CENTER
        textSize = 11f
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
      }
    }

  Box(
    modifier =
      modifier
        .aspectRatio(WORLD_W / WORLD_H)
        .clip(RoundedCornerShape(16.dp))
        .border(2.dp, InkOutline, RoundedCornerShape(16.dp))
        .background(palette.background),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      // Subscribe to 60fps tick inside DrawScope only
      @Suppress("UNUSED_VARIABLE")
      val tick = frameTick

      val scaleX = size.width / WORLD_W
      val scaleY = size.height / WORLD_H
      val uniformScale = minOf(scaleX, scaleY)
      val offsetX = (size.width - WORLD_W * uniformScale) * 0.5f
      val offsetY = (size.height - WORLD_H * uniformScale) * 0.5f

      // Fill background cleanly
      drawRect(
        brush =
          Brush.verticalGradient(
            colors = listOf(palette.background, palette.backgroundAccent),
          ),
      )

      withTransform({
        translate(offsetX + engine.shakeX * uniformScale, offsetY + engine.shakeY * uniformScale)
        scale(scaleX = uniformScale, scaleY = uniformScale, pivot = Offset.Zero)
      }) {
        drawStageBackdrop(palette)
        drawSigns(engine, signPaint, palette)
        engine.gravityGates.forEach { drawGravityGate(it, engine.elapsedTime) }
        engine.spikes.forEach { drawSpike(it, palette) }
        engine.flags.forEach { drawBaitFlag(it, engine.elapsedTime) }
        engine.bouncePads.forEach { drawBouncePad(it, palette) }
        engine.platforms.forEach { drawPlatform(it, palette) }
        engine.doors.forEach { drawDoor(it, engine.elapsedTime, palette, doorIconPaint) }
        drawPlayer(engine, palette)
        drawParticles(engine)
      }
    }
  }
}

private fun DrawScope.drawStageBackdrop(palette: LevelPalette) {
  // Subtle crisp 40px architectural tile grid
  var gx = TILE
  while (gx < WORLD_W) {
    drawLine(
      color = palette.gridLine,
      start = Offset(gx, 0f),
      end = Offset(gx, WORLD_H),
      strokeWidth = 1f,
    )
    gx += TILE
  }
  var gy = TILE
  while (gy < WORLD_H) {
    drawLine(
      color = palette.gridLine,
      start = Offset(0f, gy),
      end = Offset(WORLD_W, gy),
      strokeWidth = 1f,
    )
    gy += TILE
  }
}

private fun DrawScope.drawSigns(engine: GameEngine, paint: Paint, palette: LevelPalette) {
  engine.currentLevel.signs.forEach { sign ->
    val w = (sign.label.length * 9.5f + 22f).coerceAtLeast(80f)
    drawRoundRect(
      color = Color(0x28000000),
      topLeft = Offset(sign.x - w * 0.5f, sign.y - 16f),
      size = Size(w, 26f),
      cornerRadius = CornerRadius(6f, 6f),
    )
    drawRoundRect(
      color = palette.wall,
      topLeft = Offset(sign.x - w * 0.5f, sign.y - 16f),
      size = Size(w, 26f),
      cornerRadius = CornerRadius(6f, 6f),
      style = Stroke(width = 2f),
    )
    drawContext.canvas.nativeCanvas.drawText(
      sign.label,
      sign.x,
      sign.y + 2f,
      paint,
    )
  }
}

private fun DrawScope.drawPlatform(plat: RuntimePlatform, palette: LevelPalette) {
  if (!plat.active) return
  val jitterX = if (plat.shakeAmount > 0f) (Random.nextFloat() * 2f - 1f) * plat.shakeAmount else 0f
  val jitterY = if (plat.shakeAmount > 0f) (Random.nextFloat() * 2f - 1f) * plat.shakeAmount else 0f
  val px = plat.x + jitterX
  val py = plat.y + jitterY
  val w = plat.def.w
  val h = plat.def.h

  // Soft crisp drop shadow
  drawRect(
    color = Color(0x22000000),
    topLeft = Offset(px + 4f, py + 5f),
    size = Size(w, h),
  )

  // Main body
  val bodyColor =
    when (plat.def.kind) {
      PlatformKind.CRUMBLE -> if (plat.crumbleTimer >= 0f) Color(0xFF423640) else palette.wall
      else -> palette.wall
    }
  drawRect(
    color = bodyColor,
    topLeft = Offset(px, py),
    size = Size(w, h),
  )

  // Top bevel highlight
  drawRect(
    color = palette.wallHighlight,
    topLeft = Offset(px, py),
    size = Size(w, 5f.coerceAtMost(h)),
  )

  // Subtle visual character per trap kind (sharp eyes can spot clues!)
  when (plat.def.kind) {
    PlatformKind.CRUMBLE -> {
      val crackPath = Path().apply {
        moveTo(px + w * 0.28f, py)
        lineTo(px + w * 0.42f, py + h * 0.55f)
        lineTo(px + w * 0.34f, py + h)
        moveTo(px + w * 0.72f, py)
        lineTo(px + w * 0.62f, py + h * 0.48f)
        lineTo(px + w * 0.76f, py + h)
      }
      drawPath(crackPath, color = palette.background.copy(alpha = 0.45f), style = Stroke(width = 2.2f))
    }
    PlatformKind.DROP_TRAP, PlatformKind.SLIDE_TRAP -> {
      // Subtle seam rivets
      val dotColor = palette.wallHighlight.copy(alpha = 0.85f)
      drawCircle(dotColor, radius = 2.5f, center = Offset(px + 8f, py + 11f))
      drawCircle(dotColor, radius = 2.5f, center = Offset(px + w - 8f, py + 11f))
    }
    PlatformKind.CEILING_SLAM -> {
      // Bold caution stripes along smashing bottom edge
      val stripeH = 14f
      val bottomY = py + h - stripeH
      drawRect(color = palette.hazard, topLeft = Offset(px, bottomY), size = Size(w, stripeH))
      var sx = px - 10f
      while (sx < px + w + 10f) {
        val stripe = Path().apply {
          moveTo(sx, bottomY + stripeH)
          lineTo(sx + 8f, bottomY + stripeH)
          lineTo(sx + 18f, bottomY)
          lineTo(sx + 10f, bottomY)
          close()
        }
        drawPath(stripe, color = palette.wall)
        sx += 20f
      }
    }
    PlatformKind.SOLID -> Unit
  }
}

private fun DrawScope.drawSpike(spike: RuntimeSpike, palette: LevelPalette) {
  if (spike.revealProgress <= 0.02f) return
  val def = spike.def
  val p = spike.revealProgress
  val count = (if (def.dir == SpikeDir.UP || def.dir == SpikeDir.DOWN) def.w / 18f else def.h / 18f).toInt().coerceAtLeast(1)

  when (def.dir) {
    SpikeDir.UP -> {
      val sw = def.w / count
      val sh = def.h * p
      val baseY = def.y + def.h
      for (i in 0 until count) {
        val sx = def.x + i * sw
        val path = Path().apply {
          moveTo(sx, baseY)
          lineTo(sx + sw * 0.5f, baseY - sh)
          lineTo(sx + sw, baseY)
          close()
        }
        drawPath(path, color = palette.hazard)
        drawPath(path, color = Color(0x44000000), style = Stroke(width = 1.6f))
      }
    }
    SpikeDir.DOWN -> {
      val sw = def.w / count
      val sh = def.h * p
      val baseY = def.y
      for (i in 0 until count) {
        val sx = def.x + i * sw
        val path = Path().apply {
          moveTo(sx, baseY)
          lineTo(sx + sw * 0.5f, baseY + sh)
          lineTo(sx + sw, baseY)
          close()
        }
        drawPath(path, color = palette.hazard)
        drawPath(path, color = Color(0x44000000), style = Stroke(width = 1.6f))
      }
    }
    SpikeDir.LEFT -> {
      val sh = def.h / count
      val sw = def.w * p
      val baseX = def.x + def.w
      for (i in 0 until count) {
        val sy = def.y + i * sh
        val path = Path().apply {
          moveTo(baseX, sy)
          lineTo(baseX - sw, sy + sh * 0.5f)
          lineTo(baseX, sy + sh)
          close()
        }
        drawPath(path, color = palette.hazard)
      }
    }
    SpikeDir.RIGHT -> {
      val sh = def.h / count
      val sw = def.w * p
      val baseX = def.x
      for (i in 0 until count) {
        val sy = def.y + i * sh
        val path = Path().apply {
          moveTo(baseX, sy)
          lineTo(baseX + sw, sy + sh * 0.5f)
          lineTo(baseX, sy + sh)
          close()
        }
        drawPath(path, color = palette.hazard)
      }
    }
  }
}

private fun DrawScope.drawBaitFlag(flag: RuntimeFlag, time: Float) {
  val fx = flag.def.x
  val fy = flag.def.y
  val wave = sin(time * 7f) * 3f + flag.wobble * sin(time * 32f) * 8f
  val flagColor = if (flag.triggered) Color(0xFFFF3B4E) else Color(0xFF00E5B4)

  // Pole
  drawLine(
    color = Color(0xFF1A1820),
    start = Offset(fx, fy),
    end = Offset(fx, fy - 46f),
    strokeWidth = 4f,
  )
  // Top knob
  drawCircle(color = Color(0xFFF5B638), radius = 4.5f, center = Offset(fx, fy - 47f))
  // Pennant triangle
  val pennant = Path().apply {
    moveTo(fx + 1f, fy - 45f)
    lineTo(fx + 28f, fy - 36f + wave)
    lineTo(fx + 1f, fy - 25f)
    close()
  }
  drawPath(pennant, color = flagColor)
  drawPath(pennant, color = Color(0xFF1A1820), style = Stroke(width = 1.8f))
}

private fun DrawScope.drawBouncePad(pad: RuntimeBouncePad, palette: LevelPalette) {
  val squash = pad.compress * 6f
  val bx = pad.def.x
  val by = pad.def.y + squash
  val bw = pad.def.w
  val bh = (pad.def.h - squash).coerceAtLeast(6f)

  drawRect(color = palette.wall, topLeft = Offset(bx + 4f, by + bh * 0.45f), size = Size(bw - 8f, bh * 0.55f))
  drawRoundRect(
    color = Color(0xFF00E5B4),
    topLeft = Offset(bx, by),
    size = Size(bw, bh * 0.65f),
    cornerRadius = CornerRadius(4f, 4f),
  )
  drawRoundRect(
    color = palette.wall,
    topLeft = Offset(bx, by),
    size = Size(bw, bh * 0.65f),
    cornerRadius = CornerRadius(4f, 4f),
    style = Stroke(width = 2f),
  )
}

private fun DrawScope.drawGravityGate(gate: RuntimeGravityGate, time: Float) {
  val def = gate.def
  val isUp = def.targetGravity == -1
  val gateColor = if (isUp) Color(0xFF38D4FF) else Color(0xFFF5B638)

  drawRoundRect(
    color = gateColor.copy(alpha = 0.22f + 0.08f * sin(time * 5f)),
    topLeft = Offset(def.x, def.y),
    size = Size(def.w, def.h),
    cornerRadius = CornerRadius(8f, 8f),
  )
  drawRoundRect(
    color = gateColor,
    topLeft = Offset(def.x, def.y),
    size = Size(def.w, def.h),
    cornerRadius = CornerRadius(8f, 8f),
    style = Stroke(width = 2.5f),
  )

  // Scrolling directional chevrons
  val step = 28f
  val dirSign = if (isUp) -1f else 1f
  val animOffset = (time * 56f) % step
  var cy = def.y + 16f
  while (cy < def.y + def.h - 10f) {
    val yPos = if (isUp) (def.y + def.h - 14f - ((cy - def.y + animOffset) % (def.h - 24f)))
    else (def.y + 14f + ((cy - def.y + animOffset) % (def.h - 24f)))
    val cx = def.x + def.w * 0.5f
    val chevron = Path().apply {
      moveTo(cx - 7f, yPos - 4f * dirSign)
      lineTo(cx, yPos + 4f * dirSign)
      lineTo(cx + 7f, yPos - 4f * dirSign)
    }
    drawPath(chevron, color = Color.White.copy(alpha = 0.9f), style = Stroke(width = 2.5f))
    cy += step
  }
}

private fun DrawScope.drawDoor(
  door: RuntimeDoor,
  time: Float,
  palette: LevelPalette,
  paint: Paint,
) {
  if (!door.visible) return
  val shakeX = if (door.shakeTimer > 0f) sin(time * 65f) * 5f else 0f
  val dx = door.x + shakeX
  val dy = door.y
  val dw = door.def.w
  val dh = door.def.h

  // Outer glow halo
  val glowColor = if (door.fakeTriggered) Color(0xFFFF3B4E) else palette.portal
  drawRoundRect(
    color = glowColor.copy(alpha = 0.25f + 0.1f * sin(time * 6f)),
    topLeft = Offset(dx - 6f, dy - 6f),
    size = Size(dw + 12f, dh + 10f),
    cornerRadius = CornerRadius(12f, 12f),
  )

  // Solid frame
  drawRoundRect(
    color = palette.wall,
    topLeft = Offset(dx - 3f, dy - 3f),
    size = Size(dw + 6f, dh + 3f),
    cornerRadius = CornerRadius(8f, 8f),
  )

  // Swirling portal interior
  drawRoundRect(
    brush =
      Brush.verticalGradient(
        colors = listOf(glowColor, glowColor.copy(alpha = 0.65f)),
        startY = dy,
        endY = dy + dh,
      ),
    topLeft = Offset(dx + 1f, dy + 1f),
    size = Size(dw - 2f, dh - 2f),
    cornerRadius = CornerRadius(6f, 6f),
  )

  // Animated concentric ring
  val ringR = (dw * 0.22f) + sin(time * 5.5f) * 3.5f
  drawCircle(
    color = Color.White.copy(alpha = 0.75f),
    radius = ringR,
    center = Offset(dx + dw * 0.5f, dy + dh * 0.45f),
    style = Stroke(width = 2.5f),
  )

  // Small humorous label if fake door was sprung
  if (door.fakeTriggered) {
    drawContext.canvas.nativeCanvas.drawText("NOPE", dx + dw * 0.5f, dy - 10f, paint)
  } else {
    // Handle dot
    drawCircle(
      color = palette.wall,
      radius = 3f,
      center = Offset(dx + dw - 9f, dy + dh * 0.55f),
    )
  }
}

private fun DrawScope.drawPlayer(engine: GameEngine, palette: LevelPalette) {
  val p = engine.player
  if (!p.alive) return

  val bob = if (p.onGround && abs(p.vx) > 20f) abs(sin(p.runBob)) * 3.5f else 0f
  val pivotX = p.x + PLAYER_W * 0.5f
  val pivotY = if (p.gravityDir == 1) p.y + PLAYER_H else p.y

  withTransform({
    scale(scaleX = p.scaleX, scaleY = p.scaleY, pivot = Offset(pivotX, pivotY))
    translate(left = 0f, top = -bob * p.gravityDir)
  }) {
    // Ground contact shadow
    if (p.onGround) {
      drawOval(
        color = Color(0x28000000),
        topLeft = Offset(p.x - 2f, if (p.gravityDir == 1) p.y + PLAYER_H - 3f else p.y - 2f),
        size = Size(PLAYER_W + 4f, 6f),
      )
    }

    // Crisp character body
    drawRoundRect(
      color = palette.player,
      topLeft = Offset(p.x, p.y),
      size = Size(PLAYER_W, PLAYER_H),
      cornerRadius = CornerRadius(6f, 6f),
    )
    drawRoundRect(
      color = palette.wall,
      topLeft = Offset(p.x, p.y),
      size = Size(PLAYER_W, PLAYER_H),
      cornerRadius = CornerRadius(6f, 6f),
      style = Stroke(width = 2.6f),
    )

    // Expressive eyes looking in facing direction + flipped vertically when gravity inverted
    val lookX = p.facing * 3f
    val eyeY = if (p.gravityDir == 1) p.y + 10.5f else p.y + PLAYER_H - 10.5f
    val leftEyeX = p.x + 7.5f + lookX * 0.7f
    val rightEyeX = p.x + PLAYER_W - 7.5f + lookX * 0.7f

    if (p.isBlinking) {
      drawLine(palette.wall, Offset(leftEyeX - 2.5f, eyeY), Offset(leftEyeX + 2.5f, eyeY), strokeWidth = 2.2f)
      drawLine(palette.wall, Offset(rightEyeX - 2.5f, eyeY), Offset(rightEyeX + 2.5f, eyeY), strokeWidth = 2.2f)
    } else {
      drawCircle(palette.wall, radius = 2.8f, center = Offset(leftEyeX, eyeY))
      drawCircle(palette.wall, radius = 2.8f, center = Offset(rightEyeX, eyeY))
      // Determined tiny mouth
      val mouthY = if (p.gravityDir == 1) eyeY + 7.5f else eyeY - 7.5f
      drawLine(
        color = palette.wall,
        start = Offset(p.x + 9f + lookX * 0.4f, mouthY),
        end = Offset(p.x + 15f + lookX * 0.4f, mouthY),
        strokeWidth = 2f,
      )
    }

    // Gravity inversion crown indicator dot when upside-down
    if (p.gravityDir == -1) {
      drawCircle(
        color = Color(0xFF38D4FF),
        radius = 3.5f,
        center = Offset(pivotX, p.y - 5f),
      )
    }
  }
}

private fun DrawScope.drawParticles(engine: GameEngine) {
  for (pt in engine.particles) {
    val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
    val c = pt.color.copy(alpha = pt.color.alpha * alpha)
    if (pt.rotation != 0f) {
      rotate(degrees = pt.rotation * 57.2958f, pivot = Offset(pt.x, pt.y)) {
        drawRect(
          color = c,
          topLeft = Offset(pt.x - pt.size * 0.5f, pt.y - pt.size * 0.5f),
          size = Size(pt.size, pt.size),
        )
      }
    } else {
      drawRect(
        color = c,
        topLeft = Offset(pt.x - pt.size * 0.5f, pt.y - pt.size * 0.5f),
        size = Size(pt.size, pt.size),
      )
    }
  }
}
