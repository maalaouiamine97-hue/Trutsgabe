package com.example.game

import kotlin.random.Random

object GabeCommentary {

  private val genericDeaths =
    listOf(
      "Bold strategy. Didn't work.",
      "Gravity sends its regards.",
      "That looked expensive.",
      "I didn't even blink and you exploded.",
      "Have you considered NOT doing that?",
      "Classic. Truly a museum-grade fail.",
      "10/10 landing. On your face.",
      "Don't worry, the respawn is free.",
      "Ouch. Even my pixels winced.",
      "Pro tip: avoid the sharp pointy bits.",
      "My grandma jumps better than that.",
      "That jump was legally classified as optimism.",
    )

  private val streakThree =
    listOf(
      "Three deaths already? I'm grabbing popcorn.",
      "Same spot? Really? Consistency is key, I guess.",
      "You know the definition of insanity, right?",
    )

  private val streakSix =
    listOf(
      "Six deaths. Should I draw you a map?",
      "I'm genuinely starting to feel bad. Wait—no I'm not.",
      "Are you speedrunning the death counter?",
    )

  private val streakTen =
    listOf(
      "Double digits! Do you want a trophy?",
      "Ten deaths on ONE room. Frame this moment.",
      "Okay, I respect the stubbornness.",
    )

  private val streakTwenty =
    listOf(
      "Twenty deaths. The spikes are asking for a raise.",
      "You are my favorite source of entertainment.",
    )

  private val restartTaunts =
    listOf(
      "Rage-restarting already?",
      "Wiping the slate clean? The floor remembers.",
      "Aha! Tactical do-over.",
    )

  private val trapSpikeTaunts =
    listOf(
      "Surprise! Floor acupuncture.",
      "Oh, were you using that landing spot?",
      "Spikes go boing.",
    )

  private val trapDropTaunts =
    listOf(
      "Oops. Forgot to bolt that floor down.",
      "Going down? Basement level.",
      "Budget cuts hit that tile hard.",
    )

  fun onDeath(levelDeaths: Int, trapHint: String?): GabeLine {
    if (trapHint != null && Random.nextFloat() < 0.72f) {
      return GabeLine(trapHint, GabeMood.LAUGHING)
    }
    return when {
      levelDeaths == 3 -> GabeLine(streakThree.random(), GabeMood.LAUGHING)
      levelDeaths == 6 -> GabeLine(streakSix.random(), GabeMood.SMUG)
      levelDeaths == 10 -> GabeLine(streakTen.random(), GabeMood.LAUGHING)
      levelDeaths == 20 -> GabeLine(streakTwenty.random(), GabeMood.SHOCKED)
      else -> GabeLine(genericDeaths.random(), if (Random.nextBoolean()) GabeMood.LAUGHING else GabeMood.SMUG)
    }
  }

  fun onTrapTriggered(specificTaunt: String?, isSpike: Boolean, isDrop: Boolean): GabeLine? {
    val line =
      when {
        specificTaunt != null -> specificTaunt
        isSpike && Random.nextFloat() < 0.6f -> trapSpikeTaunts.random()
        isDrop && Random.nextFloat() < 0.6f -> trapDropTaunts.random()
        else -> return null
      }
    return GabeLine(line, GabeMood.LAUGHING)
  }

  fun onRestart(): GabeLine = GabeLine(restartTaunts.random(), GabeMood.SMUG)

  fun onVictory(): GabeLine =
    GabeLine(
      "Wait... you actually beat ALL 10 rooms?! Impossible. I'm calling IT.",
      GabeMood.SHOCKED,
    )
}
