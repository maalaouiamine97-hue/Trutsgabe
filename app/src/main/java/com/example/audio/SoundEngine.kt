package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

enum class SoundEffect {
  JUMP,
  LAND,
  SPIKE_POP,
  TRAP_TRIGGER,
  DEATH_CRUNCH,
  LEVEL_CLEAR,
  GABE_BLIP,
  GRAVITY_FLIP,
  BOUNCE,
  FAKE_CHECKPOINT,
}

/**
 * Lightweight zero-asset synthesized PCM sound engine mimicking crisp retro Web Audio SFX.
 * Pre-renders short 16-bit mono clips on initialization and plays them on a dedicated executor.
 */
class SoundEngine {
  private val sampleRate = 22050
  private val executor = Executors.newSingleThreadExecutor()
  private val clipCache = mutableMapOf<SoundEffect, ShortArray>()

  @Volatile var isMuted: Boolean = false

  init {
    try {
      clipCache[SoundEffect.JUMP] = synthSweep(190.0, 560.0, 95, 0.24, Wave.SQUARE)
      clipCache[SoundEffect.LAND] = synthSweep(120.0, 48.0, 50, 0.22, Wave.TRIANGLE)
      clipCache[SoundEffect.SPIKE_POP] = synthNoiseSweep(950.0, 220.0, 70, 0.26)
      clipCache[SoundEffect.TRAP_TRIGGER] = synthSweep(460.0, 170.0, 85, 0.22, Wave.TRIANGLE)
      clipCache[SoundEffect.DEATH_CRUNCH] = synthDeathCrunch()
      clipCache[SoundEffect.LEVEL_CLEAR] = synthLevelClear()
      clipCache[SoundEffect.GABE_BLIP] = synthSweep(430.0, 490.0, 26, 0.09, Wave.SQUARE)
      clipCache[SoundEffect.GRAVITY_FLIP] = synthGravityFlip()
      clipCache[SoundEffect.BOUNCE] = synthBounce()
      clipCache[SoundEffect.FAKE_CHECKPOINT] = synthFakeCheckpoint()
    } catch (_: Throwable) {
      // Safe guard on environments without audio hardware
    }
  }

  fun play(sfx: SoundEffect) {
    if (isMuted) return
    val base = clipCache[sfx] ?: return
    val samples =
      if (sfx == SoundEffect.GABE_BLIP) {
        val pitch = 360.0 + Random.nextDouble() * 210.0
        synthSweep(pitch, pitch * 1.08, 24, 0.08, Wave.SQUARE)
      } else {
        base
      }
    executor.execute { playPcm(samples) }
  }

  private fun playPcm(samples: ShortArray) {
    var track: AudioTrack? = null
    try {
      val byteSize = samples.size * 2
      track =
        AudioTrack.Builder()
          .setAudioAttributes(
            AudioAttributes.Builder()
              .setUsage(AudioAttributes.USAGE_GAME)
              .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
              .build()
          )
          .setAudioFormat(
            AudioFormat.Builder()
              .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
              .setSampleRate(sampleRate)
              .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
              .build()
          )
          .setTransferMode(AudioTrack.MODE_STATIC)
          .setBufferSizeInBytes(byteSize)
          .build()
      track.write(samples, 0, samples.size)
      track.play()
      // Sleep slightly longer than clip duration before releasing
      val ms = (samples.size * 1000L) / sampleRate + 20L
      Thread.sleep(ms)
    } catch (_: Throwable) {
      // Ignore audio failures gracefully (e.g., headless tests)
    } finally {
      try {
        track?.stop()
        track?.release()
      } catch (_: Throwable) {}
    }
  }

  fun release() {
    executor.shutdownNow()
  }

  private enum class Wave {
    SINE,
    SQUARE,
    TRIANGLE,
  }

  private fun sampleWave(phase: Double, wave: Wave): Double {
    val norm = phase % (2.0 * PI)
    return when (wave) {
      Wave.SINE -> sin(norm)
      Wave.SQUARE -> if (sin(norm) >= 0.0) 0.7 else -0.7
      Wave.TRIANGLE -> (2.0 / PI) * kotlin.math.asin(sin(norm))
    }
  }

  private fun synthSweep(
    startHz: Double,
    endHz: Double,
    durationMs: Int,
    volume: Double,
    wave: Wave,
  ): ShortArray {
    val count = (sampleRate * durationMs) / 1000
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val freq = startHz + (endHz - startHz) * t
      phase += 2.0 * PI * freq / sampleRate
      val env = (1.0 - t) * (if (i < 60) i / 60.0 else 1.0)
      val v = sampleWave(phase, wave) * env * volume
      out[i] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthNoiseSweep(
    startHz: Double,
    endHz: Double,
    durationMs: Int,
    volume: Double,
  ): ShortArray {
    val count = (sampleRate * durationMs) / 1000
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val freq = startHz + (endHz - startHz) * t
      phase += 2.0 * PI * freq / sampleRate
      val noise = (Random.nextDouble() * 2.0 - 1.0) * 0.45
      val tone = sampleWave(phase, Wave.SQUARE) * 0.55
      val env = 1.0 - t * t
      val v = (noise + tone) * env * volume
      out[i] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthDeathCrunch(): ShortArray {
    val count = (sampleRate * 195) / 1000
    val out = ShortArray(count)
    var phase = 0.0
    var heldNoise = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val freq = 260.0 * (1.0 - t * 0.85)
      phase += 2.0 * PI * freq / sampleRate
      if (i % 6 == 0) heldNoise = Random.nextDouble() * 2.0 - 1.0 // bitcrushed crunch
      val sub = sampleWave(phase, Wave.SQUARE) * 0.55
      val env = (1.0 - t)
      val v = (heldNoise * 0.55 + sub) * env * 0.34
      out[i] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthLevelClear(): ShortArray {
    val notes = doubleArrayOf(523.25, 659.25, 783.99, 1046.5)
    val noteSamples = (sampleRate * 85) / 1000
    val out = ShortArray(notes.size * noteSamples)
    var phase = 0.0
    notes.forEachIndexed { idx, freq ->
      for (j in 0 until noteSamples) {
        val t = j.toDouble() / noteSamples
        phase += 2.0 * PI * freq / sampleRate
        val env = (1.0 - t * 0.6) * (if (j < 40) j / 40.0 else 1.0)
        val v = (sampleWave(phase, Wave.TRIANGLE) * 0.7 + sampleWave(phase, Wave.SINE) * 0.3) * env * 0.28
        out[idx * noteSamples + j] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
      }
    }
    return out
  }

  private fun synthGravityFlip(): ShortArray {
    val count = (sampleRate * 160) / 1000
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val freq = if (t < 0.5) 220.0 + t * 1200.0 else 820.0 - (t - 0.5) * 840.0
      phase += 2.0 * PI * freq / sampleRate
      val env = sin(t * PI)
      val v = sampleWave(phase, Wave.SINE) * env * 0.26
      out[i] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthBounce(): ShortArray {
    val count = (sampleRate * 135) / 1000
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count
      val wobble = sin(t * 28.0) * 60.0
      val freq = 230.0 + t * 440.0 + wobble
      phase += 2.0 * PI * freq / sampleRate
      val env = 1.0 - t * 0.85
      val v = sampleWave(phase, Wave.TRIANGLE) * env * 0.30
      out[i] = (v.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
    }
    return out
  }

  private fun synthFakeCheckpoint(): ShortArray {
    // Happy note followed immediately by sarcastic sad flat drop
    val seg1 = synthSweep(523.25, 587.33, 70, 0.22, Wave.SQUARE)
    val seg2 = synthSweep(392.0, 196.0, 160, 0.24, Wave.SQUARE)
    return seg1 + seg2
  }
}
