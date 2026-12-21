package com.example

import com.example.audio.SoundEffect
import com.example.game.DEATH_RESPAWN_DELAY
import com.example.game.GabeLine
import com.example.game.GameEngine
import com.example.game.GameEventListener
import com.example.game.InputState
import com.example.game.LevelDefinitions
import com.example.game.WORLD_H
import com.example.game.WORLD_W
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineUnitTest {

  private class RecordingListener : GameEventListener {
    val sounds = mutableListOf<SoundEffect>()
    val lines = mutableListOf<GabeLine>()
    var deaths = 0
    var clears = 0

    override fun onPlaySound(effect: SoundEffect) {
      sounds.add(effect)
    }

    override fun onGabeLine(line: GabeLine) {
      lines.add(line)
    }

    override fun onDeath() {
      deaths++
    }

    override fun onLevelCleared() {
      clears++
    }
  }

  @Test
  fun allTenLevelsHaveValidBoundsAndUniqueIds() {
    val levels = LevelDefinitions.levels
    assertEquals(10, levels.size)
    levels.forEach { level ->
      assertTrue("Level ${level.name} spawnX out of bounds", level.spawnX in 0f..WORLD_W)
      assertTrue("Level ${level.name} spawnY out of bounds", level.spawnY in 0f..WORLD_H)
      assertTrue("Level ${level.name} must contain a real door", level.doors.any { !it.isFake })
      val platIds = level.platforms.map { it.id }
      assertEquals("Duplicate platform IDs in ${level.name}", platIds.size, platIds.toSet().size)
      val spikeIds = level.spikes.map { it.id }
      assertEquals("Duplicate spike IDs in ${level.name}", spikeIds.size, spikeIds.toSet().size)
    }
  }

  @Test
  fun instantDeathRespawnsUnderHalfSecondAndIncrementsDeaths() {
    val listener = RecordingListener()
    val engine = GameEngine(listener)
    engine.loadLevel(LevelDefinitions.levels[0])

    val input = InputState(right = true)
    // Walk right into Level 1's dropping floor trap and fall out of bounds
    var steps = 0
    while (listener.deaths == 0 && steps < 400) {
      engine.update(1f / 60f, input)
      steps++
    }

    assertEquals(1, listener.deaths)
    assertEquals(1, engine.levelDeaths)
    assertFalse(engine.player.alive)
    assertTrue("Respawn must be under 0.5s", DEATH_RESPAWN_DELAY < 0.5f)

    // Advance past respawn delay
    repeat(30) { engine.update(1f / 60f, InputState()) }
    assertTrue("Player should respawn alive", engine.player.alive)
    assertEquals(LevelDefinitions.levels[0].spawnX, engine.player.x, 1f)
  }

  @Test
  fun jumpAndCoyoteTimeFeelResponsive() {
    val listener = RecordingListener()
    val engine = GameEngine(listener)
    engine.loadLevel(LevelDefinitions.levels[0])

    // Settle onto floor
    repeat(10) { engine.update(1f / 60f, InputState()) }
    assertTrue(engine.player.onGround)
    val groundY = engine.player.y

    val jumpInput = InputState(jumpHeld = true, jumpJustPressed = true)
    engine.update(1f / 60f, jumpInput)
    repeat(15) { engine.update(1f / 60f, InputState(jumpHeld = true)) }

    assertTrue("Player should ascend cleanly on jump", engine.player.y < groundY - 40f)
    assertTrue(listener.sounds.contains(SoundEffect.JUMP))
  }

  @Test
  fun level5FakeDoorRevealsRealPortal() {
    val listener = RecordingListener()
    val engine = GameEngine(listener)
    engine.loadLevel(LevelDefinitions.levels[4])

    val fakeDoor = engine.doors.first { it.def.isFake }
    val realDoor = engine.doors.first { !it.def.isFake }
    assertFalse("Real portal should start hidden", realDoor.visible)

    engine.player.x = fakeDoor.x
    engine.player.y = fakeDoor.y + 10f
    engine.update(1f / 60f, InputState())

    assertTrue("Fake door must be triggered", fakeDoor.fakeTriggered)
    assertTrue("Real portal must be revealed after fake door", realDoor.visible)
    assertTrue(listener.sounds.contains(SoundEffect.FAKE_CHECKPOINT))
  }

  @Test
  fun level7GravityGateInvertsGravity() {
    val listener = RecordingListener()
    val engine = GameEngine(listener)
    engine.loadLevel(LevelDefinitions.levels[6])

    val gate = engine.gravityGates.first()
    engine.player.x = gate.def.x
    engine.player.y = gate.def.y + 40f
    engine.update(1f / 60f, InputState())

    assertEquals(-1, engine.player.gravityDir)
    assertTrue(listener.sounds.contains(SoundEffect.GRAVITY_FLIP))
  }

  @Test
  fun reachingRealDoorClearsLevel() {
    val listener = RecordingListener()
    val engine = GameEngine(listener)
    engine.loadLevel(LevelDefinitions.levels[1])

    val door = engine.doors.first { !it.def.isFake }
    engine.player.x = door.x + 4f
    engine.player.y = door.y + 10f
    engine.update(1f / 60f, InputState())

    assertEquals(1, listener.clears)
    assertTrue(engine.levelClearedFlag)
    assertTrue(listener.sounds.contains(SoundEffect.LEVEL_CLEAR))
  }
}
