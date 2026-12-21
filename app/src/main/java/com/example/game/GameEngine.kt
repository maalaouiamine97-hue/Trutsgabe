package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundEffect
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sign
import kotlin.math.sin
import kotlin.random.Random

interface GameEventListener {
  fun onPlaySound(effect: SoundEffect)
  fun onGabeLine(line: GabeLine)
  fun onDeath()
  fun onLevelCleared()
}

class GameEngine(
  private val listener: GameEventListener,
) {
  var currentLevel: LevelDefinition = LevelDefinitions.levels.first()
    private set

  var player: PlayerState = PlayerState(currentLevel.spawnX, currentLevel.spawnY)
    private set

  var platforms: List<RuntimePlatform> = emptyList()
    private set
  var spikes: List<RuntimeSpike> = emptyList()
    private set
  var flags: List<RuntimeFlag> = emptyList()
    private set
  var bouncePads: List<RuntimeBouncePad> = emptyList()
    private set
  var gravityGates: List<RuntimeGravityGate> = emptyList()
    private set
  var doors: List<RuntimeDoor> = emptyList()
    private set

  val particles = mutableListOf<Particle>()

  var shakeX: Float = 0f
    private set
  var shakeY: Float = 0f
    private set
  private var shakeIntensity: Float = 0f

  var elapsedTime: Float = 0f
    private set
  private var accumulator: Float = 0f

  var levelDeaths: Int = 0
  var activeColors: Pair<Color, Color> = Color.White to Color(0xFFFF3B4E) // player, hazard
  private var lastTrapTaunt: String? = null
  private var lastTrapTauntCooldown: Float = 0f
  var levelClearedFlag: Boolean = false
    private set

  // Render frame tick bumped whenever physics advances so Canvas redraws smoothly at 60Hz+
  var renderTick: Long = 0L
    private set

  fun loadLevel(level: LevelDefinition, resetDeathCount: Boolean = true, announceStart: Boolean = true) {
    currentLevel = level
    if (resetDeathCount) {
      levelDeaths = 0
    }
    levelClearedFlag = false
    resetEntities()
    if (announceStart) {
      listener.onGabeLine(GabeLine(level.startTaunt, GabeMood.SMUG))
    }
  }

  fun restartLevel(manualTrigger: Boolean) {
    levelClearedFlag = false
    resetEntities()
    if (manualTrigger) {
      listener.onGabeLine(GabeCommentary.onRestart())
      listener.onPlaySound(SoundEffect.TRAP_TRIGGER)
    }
  }

  private fun resetEntities() {
    player = PlayerState(currentLevel.spawnX, currentLevel.spawnY).apply {
      gravityDir = currentLevel.startGravity
    }
    platforms = currentLevel.platforms.map { RuntimePlatform(it) }
    spikes = currentLevel.spikes.map { RuntimeSpike(it) }
    flags = currentLevel.baitFlags.map { RuntimeFlag(it) }
    bouncePads = currentLevel.bouncePads.map { RuntimeBouncePad(it) }
    gravityGates = currentLevel.gravityGates.map { RuntimeGravityGate(it) }
    doors = currentLevel.doors.map { RuntimeDoor(it) }
    particles.clear()
    accumulator = 0f
    lastTrapTaunt = null
    lastTrapTauntCooldown = 0f
    shakeIntensity = 0f
    shakeX = 0f
    shakeY = 0f
  }

  fun update(rawDt: Float, input: InputState) {
    val dt = rawDt.coerceIn(0f, MAX_FRAME_DT)
    elapsedTime += dt
    accumulator += dt
    if (lastTrapTauntCooldown > 0f) lastTrapTauntCooldown -= dt

    while (accumulator >= FIXED_DT) {
      stepPhysics(FIXED_DT, input)
      input.jumpJustPressed = false
      input.jumpJustReleased = false
      accumulator -= FIXED_DT
    }

    updateShake(dt)
    updateParticles(dt)
    renderTick++
  }

  private fun stepPhysics(dt: Float, input: InputState) {
    // Update idle door sparkle particles
    if (!levelClearedFlag && Random.nextFloat() < 0.22f) {
      doors.firstOrNull { it.visible && !it.def.isFake }?.let { door ->
        particles.add(
          Particle(
            x = door.x + Random.nextFloat() * door.def.w,
            y = door.y + Random.nextFloat() * door.def.h,
            vx = (Random.nextFloat() - 0.5f) * 32f,
            vy = -25f - Random.nextFloat() * 45f,
            size = 2.5f + Random.nextFloat() * 3f,
            life = 0.55f,
            maxLife = 0.55f,
            color = Color(0xFF00F0C2),
            gravityScale = -0.15f,
          )
        )
      }
    }

    if (levelClearedFlag) {
      return
    }

    if (!player.alive) {
      player.deathTimer -= dt
      if (player.deathTimer <= 0f) {
        resetEntities()
      }
      return
    }

    // Eye blinking & squash-stretch recovery
    player.blinkTimer -= dt
    if (player.blinkTimer <= 0f) {
      if (player.isBlinking) {
        player.isBlinking = false
        player.blinkTimer = 2.1f + Random.nextFloat() * 2.5f
      } else {
        player.isBlinking = true
        player.blinkTimer = 0.11f
      }
    }
    player.scaleX += (1f - player.scaleX) * (dt * 16f).coerceAtMost(1f)
    player.scaleY += (1f - player.scaleY) * (dt * 16f).coerceAtMost(1f)
    if (player.invulnBounceTimer > 0f) player.invulnBounceTimer -= dt

    val pRectBefore = player.rect()

    // 1. Update platforms & triggers BEFORE moving player so carry/crush works cleanly
    updatePlatforms(dt, pRectBefore)

    // 2. Update hidden spikes & doors
    updateSpikes(dt, pRectBefore)
    updateDoors(dt, pRectBefore)

    // 3. Horizontal movement
    val moveInput = (if (input.right) 1f else 0f) - (if (input.left) 1f else 0f)
    if (moveInput != 0f) {
      val accel = if (player.onGround) MOVE_ACCEL_GROUND else MOVE_ACCEL_AIR
      player.vx += moveInput * accel * dt
      player.vx = player.vx.coerceIn(-MAX_VX, MAX_VX)
      player.facing = moveInput
      if (player.onGround) {
        player.runBob += dt * 14f
      }
    } else {
      val friction = if (player.onGround) MOVE_FRICTION_GROUND else MOVE_FRICTION_AIR
      if (abs(player.vx) <= friction * dt) {
        player.vx = 0f
      } else {
        player.vx -= sign(player.vx) * friction * dt
      }
      player.runBob = 0f
    }

    // 4. Jump buffering & coyote time
    if (input.jumpJustPressed) {
      player.jumpBufferTimer = JUMP_BUFFER_TIME
    } else if (player.jumpBufferTimer > 0f) {
      player.jumpBufferTimer -= dt
    }
    if (player.onGround) {
      player.coyoteTimer = COYOTE_TIME
    } else if (player.coyoteTimer > 0f) {
      player.coyoteTimer -= dt
    }

    if (player.jumpBufferTimer > 0f && player.coyoteTimer > 0f) {
      player.vy = -JUMP_VY * player.gravityDir
      player.onGround = false
      player.coyoteTimer = 0f
      player.jumpBufferTimer = 0f
      player.scaleX = 0.72f
      player.scaleY = 1.32f
      listener.onPlaySound(SoundEffect.JUMP)
      spawnDustBurst(player.x + PLAYER_W * 0.5f, if (player.gravityDir == 1) player.y + PLAYER_H else player.y, 6, player.gravityDir)
    }

    // Variable jump height cut when player releases jump mid-ascent
    if (input.jumpJustReleased) {
      val ascending = (player.gravityDir == 1 && player.vy < -140f) || (player.gravityDir == -1 && player.vy > 140f)
      if (ascending) {
        player.vy *= 0.45f
      }
    }

    // Gravity with subtle apex hang
    val gravScale = if (abs(player.vy) < 68f && !player.onGround) 0.78f else 1f
    player.vy += GRAVITY * gravScale * player.gravityDir * dt
    player.vy = player.vy.coerceIn(-MAX_FALL_SPEED, MAX_FALL_SPEED)

    // 5. Move & resolve X axis
    player.x += player.vx * dt
    if (player.x < 0f) {
      player.x = 0f
      player.vx = 0f
    } else if (player.x + PLAYER_W > WORLD_W) {
      player.x = WORLD_W - PLAYER_W
      player.vx = 0f
    }

    for (plat in platforms) {
      if (!plat.active) continue
      val pr = plat.rect()
      val pl = player.rect()
      if (pl.intersects(pr)) {
        if (player.vx > 0f) {
          player.x = pr.x - PLAYER_W
          player.vx = 0f
        } else if (player.vx < 0f) {
          player.x = pr.right
          player.vx = 0f
        } else {
          // Moving platform pushed into player
          if (plat.vx > 0f) player.x = pr.right
          else if (plat.vx < 0f) player.x = pr.x - PLAYER_W
        }
      }
    }

    // 6. Move & resolve Y axis
    val wasOnGround = player.onGround
    val preImpactVy = player.vy
    player.onGround = false
    player.y += player.vy * dt

    for (plat in platforms) {
      if (!plat.active) continue
      val pr = plat.rect()
      val pl = player.rect()
      if (pl.intersects(pr)) {
        if (plat.def.killsOnCrush && plat.def.kind == PlatformKind.CEILING_SLAM && plat.slamPhase == 1) {
          killPlayer(plat.def.taunt ?: "Pancaked! That ceiling really likes you.")
          return
        }

        if (player.gravityDir == 1) {
          if (player.vy >= 0f && pl.bottom - player.vy * dt <= pr.y + 14f) {
            player.y = pr.y - PLAYER_H
            player.vy = 0f
            player.onGround = true
            // Carry player with sliding platform
            player.x = (player.x + plat.vx * dt).coerceIn(0f, WORLD_W - PLAYER_W)
            triggerCrumbleIfNeeded(plat)
          } else if (player.vy < 0f) {
            player.y = pr.bottom
            player.vy = 0f
            if (plat.def.killsOnCrush && plat.slamPhase == 1) {
              killPlayer(plat.def.taunt ?: "Bonk! Flat as a tortilla.")
              return
            }
          }
        } else {
          // Inverted gravity: floor is above player (vy <= 0 lands on bottom of platform)
          if (player.vy <= 0f && pl.y - player.vy * dt >= pr.bottom - 14f) {
            player.y = pr.bottom
            player.vy = 0f
            player.onGround = true
            player.x = (player.x + plat.vx * dt).coerceIn(0f, WORLD_W - PLAYER_W)
            triggerCrumbleIfNeeded(plat)
          } else if (player.vy > 0f) {
            player.y = pr.y - PLAYER_H
            player.vy = 0f
          }
        }
      }
    }

    if (player.onGround && !wasOnGround && abs(preImpactVy) > 150f) {
      player.scaleX = 1.28f
      player.scaleY = 0.74f
      listener.onPlaySound(SoundEffect.LAND)
      spawnDustBurst(player.x + PLAYER_W * 0.5f, if (player.gravityDir == 1) player.y + PLAYER_H else player.y, 5, player.gravityDir)
    }

    // 7. Out of bounds pit death (top or bottom depending on gravity)
    if (player.y > WORLD_H + 38f || player.y + PLAYER_H < -48f) {
      killPlayer(lastTrapTaunt ?: "Mind the gap! Oh wait, it moved.")
      return
    }

    val pRect = player.rect()

    // 8. Check bounce pads
    for (pad in bouncePads) {
      if (pad.compress > 0f) pad.compress = (pad.compress - dt * 5f).coerceAtLeast(0f)
      val bRect = Rect2D(pad.def.x, pad.def.y, pad.def.w, pad.def.h)
      if (pRect.intersects(bRect)) {
        player.vy = -pad.def.launchVy * player.gravityDir
        player.onGround = false
        player.scaleX = 0.68f
        player.scaleY = 1.38f
        pad.compress = 1f
        listener.onPlaySound(SoundEffect.BOUNCE)
        spawnDustBurst(pad.def.x + pad.def.w * 0.5f, pad.def.y, 8, player.gravityDir)
      }
    }

    // 9. Check gravity flip gates
    for (gate in gravityGates) {
      gate.pulse += dt * 4f
      if (gate.cooldown > 0f) gate.cooldown -= dt
      val gRect = Rect2D(gate.def.x, gate.def.y, gate.def.w, gate.def.h)
      if (gate.cooldown <= 0f && pRect.intersects(gRect)) {
        if (player.gravityDir != gate.def.targetGravity) {
          player.gravityDir = gate.def.targetGravity
          player.vy = 180f * player.gravityDir
          player.onGround = false
          player.scaleX = 0.72f
          player.scaleY = 1.34f
          gate.cooldown = 0.45f
          shake(4.5f)
          listener.onPlaySound(SoundEffect.GRAVITY_FLIP)
          spawnColorBurst(player.x + PLAYER_W * 0.5f, player.y + PLAYER_H * 0.5f, Color(0xFF38D4FF), 12)
          gate.def.taunt?.let { triggerGabeOnce(it, GabeMood.SMUG) }
        }
      }
    }

    // 10. Check bait checkpoint flags
    for (flag in flags) {
      if (flag.wobble > 0f) flag.wobble = (flag.wobble - dt * 4f).coerceAtLeast(0f)
      val fRect = Rect2D(flag.def.x - 10f, flag.def.y - 44f, 36f, 48f)
      if (!flag.triggered && pRect.intersects(fRect)) {
        flag.triggered = true
        flag.wobble = 1f
        listener.onPlaySound(SoundEffect.FAKE_CHECKPOINT)
        listener.onGabeLine(GabeLine(flag.def.taunt, GabeMood.LAUGHING))
        lastTrapTaunt = flag.def.taunt
        lastTrapTauntCooldown = 1.8f
        shake(6f)
        // Boing player & trigger connected traps
        player.vx = flag.def.bounceVx
        player.vy = flag.def.bounceVy * player.gravityDir
        player.onGround = false
        flag.def.popsSpikeIds.forEach { sid ->
          spikes.firstOrNull { it.def.id == sid }?.let { sp ->
            sp.triggered = true
            listener.onPlaySound(SoundEffect.SPIKE_POP)
          }
        }
        flag.def.dropsPlatformIds.forEach { pid ->
          platforms.firstOrNull { it.def.id == pid }?.let { pl ->
            pl.triggered = true
          }
        }
        spawnColorBurst(flag.def.x + 8f, flag.def.y - 26f, Color(0xFFFF3B4E), 12)
      }
    }

    // 11. Check spikes
    for (sp in spikes) {
      if (sp.isLethal() && pRect.intersects(sp.hitbox())) {
        killPlayer(sp.def.taunt ?: lastTrapTaunt)
        return
      }
    }

    // 12. Check doors (fake & real)
    for (door in doors) {
      if (!door.visible) continue
      if (pRect.intersects(door.rect())) {
        if (door.def.isFake) {
          if (!door.fakeTriggered) {
            door.fakeTriggered = true
            door.shakeTimer = 0.45f
            listener.onPlaySound(SoundEffect.FAKE_CHECKPOINT)
            shake(7.5f)
            player.vx = door.def.fakeBounceVx
            player.vy = door.def.fakeBounceVy * player.gravityDir
            player.onGround = false
            player.invulnBounceTimer = 0.25f
            spawnColorBurst(door.x + door.def.w * 0.5f, door.y + door.def.h * 0.5f, Color(0xFFFF3B4E), 16)
            door.def.popsSpikeIdsOnFake.forEach { sid ->
              spikes.firstOrNull { it.def.id == sid }?.triggered = true
            }
            // Reveal any linked real door!
            doors.filter { it.def.revealOnDoorId == door.def.id }.forEach { hiddenDoor ->
              hiddenDoor.visible = true
              spawnColorBurst(hiddenDoor.x + hiddenDoor.def.w * 0.5f, hiddenDoor.y + hiddenDoor.def.h * 0.5f, Color(0xFF00F0C2), 18)
            }
            val taunt = door.def.fakeTaunt ?: "SIKE! That door was cardboard."
            lastTrapTaunt = taunt
            lastTrapTauntCooldown = 2.0f
            listener.onGabeLine(GabeLine(taunt, GabeMood.LAUGHING))
          }
        } else {
          // Real portal reached — LEVEL CLEAR!
          levelClearedFlag = true
          door.openAnim = 1f
          listener.onPlaySound(SoundEffect.LEVEL_CLEAR)
          spawnConfetti(door.x + door.def.w * 0.5f, door.y + door.def.h * 0.5f, 36)
          listener.onGabeLine(GabeLine(currentLevel.clearTaunt, GabeMood.SHOCKED))
          listener.onLevelCleared()
          return
        }
      }
    }
  }

  private fun triggerCrumbleIfNeeded(plat: RuntimePlatform) {
    if (plat.def.kind == PlatformKind.CRUMBLE && plat.crumbleTimer < 0f && plat.active) {
      plat.crumbleTimer = plat.def.crumbleDelay
      plat.shakeAmount = 3.5f
      listener.onPlaySound(SoundEffect.TRAP_TRIGGER)
      if (!plat.tauntFired && plat.def.taunt != null) {
        plat.tauntFired = true
        lastTrapTaunt = plat.def.taunt
        lastTrapTauntCooldown = 1.6f
        GabeCommentary.onTrapTriggered(plat.def.taunt, isSpike = false, isDrop = true)?.let { listener.onGabeLine(it) }
      }
    }
  }

  private fun updatePlatforms(dt: Float, pRect: Rect2D) {
    for (plat in platforms) {
      plat.vx = 0f
      plat.vy = 0f
      when (plat.def.kind) {
        PlatformKind.SOLID -> Unit
        PlatformKind.CRUMBLE -> {
          if (plat.crumbleTimer >= 0f && plat.active) {
            plat.crumbleTimer -= dt
            plat.shakeAmount = 3.5f
            if (plat.crumbleTimer <= 0f) {
              plat.active = false
              plat.shakeAmount = 0f
              spawnDebris(plat.x, plat.y, plat.def.w, plat.def.h, 8)
            }
          }
        }
        PlatformKind.DROP_TRAP -> {
          if (!plat.triggered && plat.def.triggerZone != null && pRect.intersects(plat.def.triggerZone)) {
            plat.triggered = true
            listener.onPlaySound(SoundEffect.TRAP_TRIGGER)
            shake(3.5f)
            if (!plat.tauntFired) {
              plat.tauntFired = true
              plat.def.taunt?.let {
                lastTrapTaunt = it
                lastTrapTauntCooldown = 1.8f
                listener.onGabeLine(GabeLine(it, GabeMood.LAUGHING))
              }
            }
          }
          if (plat.triggered && plat.active) {
            plat.vy = plat.def.dropSpeed
            plat.y += plat.vy * dt
            if (plat.y > WORLD_H + 140f) {
              plat.active = false
            }
          }
        }
        PlatformKind.SLIDE_TRAP -> {
          if (!plat.triggered && plat.def.triggerZone != null && pRect.intersects(plat.def.triggerZone)) {
            plat.triggered = true
            listener.onPlaySound(SoundEffect.TRAP_TRIGGER)
            if (!plat.tauntFired) {
              plat.tauntFired = true
              plat.def.taunt?.let {
                lastTrapTaunt = it
                lastTrapTauntCooldown = 1.8f
                listener.onGabeLine(GabeLine(it, GabeMood.LAUGHING))
              }
            }
          }
          if (plat.triggered) {
            val dx = plat.def.targetX - plat.x
            val dy = plat.def.targetY - plat.y
            val dist = kotlin.math.sqrt(dx * dx + dy * dy)
            val step = plat.def.moveSpeed * dt
            if (dist > 0.5f) {
              if (dist <= step) {
                plat.vx = dx / dt
                plat.vy = dy / dt
                plat.x = plat.def.targetX
                plat.y = plat.def.targetY
              } else {
                plat.vx = (dx / dist) * plat.def.moveSpeed
                plat.vy = (dy / dist) * plat.def.moveSpeed
                plat.x += plat.vx * dt
                plat.y += plat.vy * dt
              }
            }
          }
        }
        PlatformKind.CEILING_SLAM -> {
          when (plat.slamPhase) {
            0 -> {
              if (plat.def.triggerZone != null && pRect.intersects(plat.def.triggerZone)) {
                plat.slamPhase = 1
                listener.onPlaySound(SoundEffect.TRAP_TRIGGER)
                if (!plat.tauntFired && plat.def.taunt != null) {
                  plat.tauntFired = true
                  lastTrapTaunt = plat.def.taunt
                  lastTrapTauntCooldown = 1.8f
                }
              }
            }
            1 -> {
              val step = plat.def.moveSpeed * dt
              val remaining = plat.def.targetY - plat.y
              if (remaining <= step) {
                plat.vy = remaining / dt
                plat.y = plat.def.targetY
                plat.slamPhase = 2
                plat.slamTimer = plat.def.slamRetractDelay
                shake(6.5f)
                listener.onPlaySound(SoundEffect.LAND)
                spawnDustBurst(plat.x + plat.def.w * 0.5f, plat.y + plat.def.h, 8, 1)
              } else {
                plat.vy = plat.def.moveSpeed
                plat.y += step
              }
            }
            2 -> {
              plat.slamTimer -= dt
              if (plat.slamTimer <= 0f) {
                plat.slamPhase = 3
              }
            }
            3 -> {
              val step = (plat.def.moveSpeed * 0.42f) * dt
              val remaining = plat.y - plat.def.y
              if (remaining <= step) {
                plat.y = plat.def.y
                plat.slamPhase = 0
              } else {
                plat.vy = -step / dt
                plat.y -= step
              }
            }
          }
        }
      }
    }
  }

  private fun updateSpikes(dt: Float, pRect: Rect2D) {
    for (sp in spikes) {
      if (!sp.triggered && sp.def.triggerZone != null && pRect.intersects(sp.def.triggerZone)) {
        sp.triggered = true
        listener.onPlaySound(SoundEffect.SPIKE_POP)
        shake(3.0f)
        if (!sp.tauntFired && sp.def.taunt != null) {
          sp.tauntFired = true
          lastTrapTaunt = sp.def.taunt
          lastTrapTauntCooldown = 1.8f
          listener.onGabeLine(GabeLine(sp.def.taunt, GabeMood.LAUGHING))
        }
      }
      if (sp.triggered && sp.revealProgress < 1f) {
        sp.revealProgress = (sp.revealProgress + dt * 11f).coerceAtMost(1f)
      }
    }
  }

  private fun updateDoors(dt: Float, pRect: Rect2D) {
    for (door in doors) {
      if (door.shakeTimer > 0f) door.shakeTimer -= dt
      if (!door.visible && door.def.revealOnTrigger != null && pRect.intersects(door.def.revealOnTrigger)) {
        door.visible = true
        listener.onPlaySound(SoundEffect.BOUNCE)
        spawnColorBurst(door.x + door.def.w * 0.5f, door.y + door.def.h * 0.5f, Color(0xFF00F0C2), 16)
      }
      if (door.visible && !door.def.isFake) {
        if (door.scootStage == 0 && door.def.scootTrigger != null && pRect.intersects(door.def.scootTrigger)) {
          door.scootStage = 1
          listener.onPlaySound(SoundEffect.TRAP_TRIGGER)
          door.def.scootTaunt?.let { triggerGabeOnce(it, GabeMood.LAUGHING) }
        }
        if (door.scootStage == 1 && door.def.secondScootTrigger != null && pRect.intersects(door.def.secondScootTrigger)) {
          door.scootStage = 2
          listener.onPlaySound(SoundEffect.TRAP_TRIGGER)
        }
        val targetX =
          when (door.scootStage) {
            1 -> door.def.scootTargetX
            2 -> door.def.secondScootTargetX
            else -> door.def.x
          }
        val targetY =
          when (door.scootStage) {
            1 -> door.def.scootTargetY
            2 -> door.def.secondScootTargetY
            else -> door.def.y
          }
        door.x += (targetX - door.x) * (dt * 12f).coerceAtMost(1f)
        door.y += (targetY - door.y) * (dt * 12f).coerceAtMost(1f)
      }
    }
  }

  private fun triggerGabeOnce(text: String, mood: GabeMood) {
    if (lastTrapTauntCooldown <= 0f) {
      lastTrapTaunt = text
      lastTrapTauntCooldown = 1.4f
      listener.onGabeLine(GabeLine(text, mood))
    }
  }

  private fun killPlayer(trapHint: String?) {
    if (!player.alive) return
    player.alive = false
    player.deathTimer = DEATH_RESPAWN_DELAY
    levelDeaths++
    listener.onDeath()
    listener.onPlaySound(SoundEffect.DEATH_CRUNCH)
    shake(11f)
    spawnDeathBurst(player.x + PLAYER_W * 0.5f, player.y + PLAYER_H * 0.5f)
    listener.onGabeLine(GabeCommentary.onDeath(levelDeaths, trapHint))
  }

  private fun shake(amount: Float) {
    shakeIntensity = maxOf(shakeIntensity, amount)
  }

  private fun updateShake(dt: Float) {
    if (shakeIntensity > 0.1f) {
      shakeX = (Random.nextFloat() * 2f - 1f) * shakeIntensity
      shakeY = (Random.nextFloat() * 2f - 1f) * shakeIntensity
      shakeIntensity *= (1f - dt * 13f).coerceAtLeast(0f)
    } else {
      shakeX = 0f
      shakeY = 0f
      shakeIntensity = 0f
    }
  }

  private fun spawnDustBurst(x: Float, y: Float, count: Int, gravDir: Int) {
    repeat(count) {
      particles.add(
        Particle(
          x = x + (Random.nextFloat() - 0.5f) * 18f,
          y = y,
          vx = (Random.nextFloat() - 0.5f) * 120f,
          vy = (-40f - Random.nextFloat() * 80f) * gravDir,
          size = 3f + Random.nextFloat() * 4f,
          life = 0.25f + Random.nextFloat() * 0.15f,
          maxLife = 0.4f,
          color = Color(0xCCFFFFFF),
          gravityScale = 0.25f * gravDir,
        )
      )
    }
  }

  private fun spawnDebris(x: Float, y: Float, w: Float, h: Float, count: Int) {
    repeat(count) {
      particles.add(
        Particle(
          x = x + Random.nextFloat() * w,
          y = y + Random.nextFloat() * h,
          vx = (Random.nextFloat() - 0.5f) * 150f,
          vy = -40f + Random.nextFloat() * 140f,
          size = 5f + Random.nextFloat() * 6f,
          life = 0.5f + Random.nextFloat() * 0.25f,
          maxLife = 0.75f,
          color = Color(0xCC24202C),
          gravityScale = 1.0f,
          vRot = (Random.nextFloat() - 0.5f) * 14f,
        )
      )
    }
  }

  private fun spawnDeathBurst(cx: Float, cy: Float) {
    val (playerColor, hazardColor) = activeColors
    repeat(24) { idx ->
      val angle = (idx / 24f) * (2f * PI.toFloat()) + (Random.nextFloat() - 0.5f) * 0.4f
      val speed = 130f + Random.nextFloat() * 320f
      particles.add(
        Particle(
          x = cx,
          y = cy,
          vx = cos(angle) * speed,
          vy = sin(angle) * speed - 90f,
          size = 4f + Random.nextFloat() * 7f,
          life = 0.45f + Random.nextFloat() * 0.28f,
          maxLife = 0.73f,
          color = if (idx % 3 == 0) hazardColor else playerColor,
          gravityScale = 0.85f,
          vRot = (Random.nextFloat() - 0.5f) * 18f,
        )
      )
    }
  }

  private fun spawnColorBurst(cx: Float, cy: Float, color: Color, count: Int) {
    repeat(count) {
      val angle = Random.nextFloat() * 2f * PI.toFloat()
      val speed = 70f + Random.nextFloat() * 220f
      particles.add(
        Particle(
          x = cx,
          y = cy,
          vx = cos(angle) * speed,
          vy = sin(angle) * speed,
          size = 3.5f + Random.nextFloat() * 4.5f,
          life = 0.35f + Random.nextFloat() * 0.25f,
          maxLife = 0.6f,
          color = color,
          gravityScale = 0.3f,
        )
      )
    }
  }

  private fun spawnConfetti(cx: Float, cy: Float, count: Int) {
    val colors = listOf(Color(0xFFF5B638), Color(0xFF00F0BE), Color(0xFFFF3B4E), Color(0xFF38D4FF), Color(0xFFFFFFFF))
    repeat(count) {
      val angle = -PI.toFloat() * 0.85f + Random.nextFloat() * PI.toFloat() * 0.7f
      val speed = 160f + Random.nextFloat() * 340f
      particles.add(
        Particle(
          x = cx,
          y = cy,
          vx = cos(angle) * speed,
          vy = sin(angle) * speed - 60f,
          size = 5f + Random.nextFloat() * 5f,
          life = 1.0f + Random.nextFloat() * 0.6f,
          maxLife = 1.6f,
          color = colors[it % colors.size],
          gravityScale = 0.45f,
          vRot = (Random.nextFloat() - 0.5f) * 16f,
        )
      )
    }
  }

  private fun updateParticles(dt: Float) {
    val iter = particles.iterator()
    while (iter.hasNext()) {
      val pt = iter.next()
      pt.life -= dt
      if (pt.life <= 0f) {
        iter.remove()
        continue
      }
      pt.vy += GRAVITY * pt.gravityScale * dt
      pt.x += pt.vx * dt
      pt.y += pt.vy * dt
      pt.rotation += pt.vRot * dt
    }
  }
}
