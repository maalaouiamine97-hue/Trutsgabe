package com.example.game

import androidx.compose.ui.graphics.Color

const val WORLD_W = 1000f
const val WORLD_H = 560f
const val TILE = 40f

const val PLAYER_W = 24f
const val PLAYER_H = 30f

const val FIXED_DT = 1f / 120f
const val MAX_FRAME_DT = 0.05f

const val GRAVITY = 1650f
const val MAX_FALL_SPEED = 780f
const val MOVE_ACCEL_GROUND = 2600f
const val MOVE_ACCEL_AIR = 1900f
const val MOVE_FRICTION_GROUND = 2500f
const val MOVE_FRICTION_AIR = 520f
const val MAX_VX = 285f
const val JUMP_VY = 570f
const val BOUNCE_VY = 790f
const val COYOTE_TIME = 0.115f
const val JUMP_BUFFER_TIME = 0.125f
const val DEATH_RESPAWN_DELAY = 0.38f

enum class SpikeDir {
  UP,
  DOWN,
  LEFT,
  RIGHT,
}

enum class GabeMood {
  SMUG,
  LAUGHING,
  SHOCKED,
}

enum class GameScreen {
  TITLE,
  PLAYING,
  LEVEL_CLEAR,
  VICTORY,
}

enum class PlatformKind {
  SOLID,
  CRUMBLE,       // Shakes when stepped on, then vanishes & drops
  DROP_TRAP,     // Drops straight down when triggerZone is crossed
  SLIDE_TRAP,    // Slides to (targetX, targetY) when triggerZone is crossed
  CEILING_SLAM,  // Heavy block that slams downward when player enters zone, then retracts
}

data class Rect2D(
  val x: Float,
  val y: Float,
  val w: Float,
  val h: Float,
) {
  val right: Float get() = x + w
  val bottom: Float get() = y + h
  val centerX: Float get() = x + w * 0.5f
  val centerY: Float get() = y + h * 0.5f

  fun intersects(other: Rect2D): Boolean {
    return x < other.right && right > other.x && y < other.bottom && bottom > other.y
  }
}

data class PlatformDef(
  val id: String,
  val x: Float,
  val y: Float,
  val w: Float,
  val h: Float,
  val kind: PlatformKind = PlatformKind.SOLID,
  val triggerZone: Rect2D? = null,
  val targetX: Float = x,
  val targetY: Float = y,
  val moveSpeed: Float = 520f,
  val crumbleDelay: Float = 0.24f,
  val slamRetractDelay: Float = 0.55f,
  val dropSpeed: Float = 620f,
  val taunt: String? = null,
  val killsOnCrush: Boolean = false,
)

data class SpikeDef(
  val id: String,
  val x: Float,
  val y: Float,
  val w: Float = TILE,
  val h: Float = 26f,
  val dir: SpikeDir = SpikeDir.UP,
  val hidden: Boolean = false,
  val triggerZone: Rect2D? = null,
  val taunt: String? = null,
)

data class BaitFlagDef(
  val id: String,
  val x: Float,
  val y: Float,
  val taunt: String = "Nice checkpoint! Just kidding, it does nothing.",
  val popsSpikeIds: List<String> = emptyList(),
  val dropsPlatformIds: List<String> = emptyList(),
  val bounceVx: Float = -240f,
  val bounceVy: Float = -360f,
)

data class BouncePadDef(
  val id: String,
  val x: Float,
  val y: Float,
  val w: Float = TILE,
  val h: Float = 14f,
  val launchVy: Float = BOUNCE_VY,
)

data class GravityGateDef(
  val id: String,
  val x: Float,
  val y: Float,
  val w: Float = 28f,
  val h: Float = 120f,
  val targetGravity: Int, // 1 = normal down, -1 = inverted up
  val taunt: String? = null,
)

data class DoorDef(
  val id: String,
  val x: Float,
  val y: Float,
  val w: Float = 38f,
  val h: Float = 56f,
  val isFake: Boolean = false,
  val initiallyHidden: Boolean = false,
  val revealOnDoorId: String? = null,
  val revealOnTrigger: Rect2D? = null,
  val scootTrigger: Rect2D? = null,
  val scootTargetX: Float = x,
  val scootTargetY: Float = y,
  val secondScootTrigger: Rect2D? = null,
  val secondScootTargetX: Float = x,
  val secondScootTargetY: Float = y,
  val fakeBounceVx: Float = -360f,
  val fakeBounceVy: Float = -360f,
  val fakeTaunt: String? = null,
  val scootTaunt: String? = null,
  val popsSpikeIdsOnFake: List<String> = emptyList(),
)

data class SignHintDef(
  val x: Float,
  val y: Float,
  val label: String,
)

data class LevelDefinition(
  val index: Int,
  val name: String,
  val paletteIndex: Int,
  val spawnX: Float,
  val spawnY: Float,
  val startGravity: Int = 1,
  val startTaunt: String,
  val clearTaunt: String,
  val platforms: List<PlatformDef>,
  val spikes: List<SpikeDef> = emptyList(),
  val baitFlags: List<BaitFlagDef> = emptyList(),
  val bouncePads: List<BouncePadDef> = emptyList(),
  val gravityGates: List<GravityGateDef> = emptyList(),
  val doors: List<DoorDef>,
  val signs: List<SignHintDef> = emptyList(),
)

// --- Runtime mutable simulation state ---

class RuntimePlatform(val def: PlatformDef) {
  var x: Float = def.x
  var y: Float = def.y
  var vx: Float = 0f
  var vy: Float = 0f
  var active: Boolean = true
  var triggered: Boolean = false
  var crumbleTimer: Float = -1f
  var shakeAmount: Float = 0f
  // For ceiling slam cycle: 0=idle, 1=slamming, 2=holding, 3=retracting
  var slamPhase: Int = 0
  var slamTimer: Float = 0f
  var tauntFired: Boolean = false

  fun rect(): Rect2D = Rect2D(x, y, def.w, def.h)
}

class RuntimeSpike(val def: SpikeDef) {
  var revealProgress: Float = if (def.hidden) 0f else 1f
  var triggered: Boolean = !def.hidden
  var tauntFired: Boolean = false

  fun isLethal(): Boolean = revealProgress > 0.38f

  fun hitbox(): Rect2D {
    // Forgiving inner hitbox inside the spike triangle for crisp fair feel
    val padX = def.w * 0.2f
    val padTip = 5f
    return when (def.dir) {
      SpikeDir.UP -> {
        val visibleH = def.h * revealProgress
        Rect2D(def.x + padX, def.y + def.h - visibleH + padTip, (def.w - padX * 2).coerceAtLeast(4f), (visibleH - padTip).coerceAtLeast(2f))
      }
      SpikeDir.DOWN -> {
        val visibleH = def.h * revealProgress
        Rect2D(def.x + padX, def.y, (def.w - padX * 2).coerceAtLeast(4f), (visibleH - padTip).coerceAtLeast(2f))
      }
      SpikeDir.LEFT -> {
        val visibleW = def.w * revealProgress
        Rect2D(def.x + def.w - visibleW + padTip, def.y + def.h * 0.2f, (visibleW - padTip).coerceAtLeast(2f), (def.h * 0.6f).coerceAtLeast(4f))
      }
      SpikeDir.RIGHT -> {
        val visibleW = def.w * revealProgress
        Rect2D(def.x, def.y + def.h * 0.2f, (visibleW - padTip).coerceAtLeast(2f), (def.h * 0.6f).coerceAtLeast(4f))
      }
    }
  }
}

class RuntimeFlag(val def: BaitFlagDef) {
  var triggered: Boolean = false
  var wobble: Float = 0f
}

class RuntimeBouncePad(val def: BouncePadDef) {
  var compress: Float = 0f
}

class RuntimeGravityGate(val def: GravityGateDef) {
  var cooldown: Float = 0f
  var pulse: Float = 0f
}

class RuntimeDoor(val def: DoorDef) {
  var x: Float = def.x
  var y: Float = def.y
  var visible: Boolean = !def.initiallyHidden
  var scootStage: Int = 0
  var fakeTriggered: Boolean = false
  var shakeTimer: Float = 0f
  var openAnim: Float = 0f

  fun rect(): Rect2D = Rect2D(x, y, def.w, def.h)
}

class Particle(
  var x: Float,
  var y: Float,
  var vx: Float,
  var vy: Float,
  var size: Float,
  var life: Float,
  var maxLife: Float,
  var color: Color,
  var gravityScale: Float = 1f,
  var rotation: Float = 0f,
  var vRot: Float = 0f,
)

class PlayerState(
  var x: Float,
  var y: Float,
) {
  var vx: Float = 0f
  var vy: Float = 0f
  var onGround: Boolean = false
  var coyoteTimer: Float = 0f
  var jumpBufferTimer: Float = 0f
  var gravityDir: Int = 1 // 1 = down, -1 = up
  var facing: Float = 1f
  var scaleX: Float = 1f
  var scaleY: Float = 1f
  var alive: Boolean = true
  var deathTimer: Float = 0f
  var blinkTimer: Float = 2.4f
  var isBlinking: Boolean = false
  var runBob: Float = 0f
  var invulnBounceTimer: Float = 0f

  fun rect(): Rect2D = Rect2D(x, y, PLAYER_W, PLAYER_H)
}

data class InputState(
  var left: Boolean = false,
  var right: Boolean = false,
  var jumpHeld: Boolean = false,
  var jumpJustPressed: Boolean = false,
  var jumpJustReleased: Boolean = false,
)

data class GabeLine(
  val text: String,
  val mood: GabeMood,
  val token: Long = System.nanoTime(),
)
