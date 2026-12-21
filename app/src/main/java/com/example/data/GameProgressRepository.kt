package com.example.data

import android.content.Context
import android.content.SharedPreferences

data class SavedProgress(
  val clearedLevels: Set<Int> = emptySet(),
  val bestDeaths: Map<Int, Int> = emptyMap(),
  val totalDeaths: Int = 0,
  val sfxMuted: Boolean = false,
  val gabeMuted: Boolean = false,
)

class GameProgressRepository(context: Context) {
  private val prefs: SharedPreferences =
    context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun load(): SavedProgress {
    val cleared =
      prefs
        .getStringSet(KEY_CLEARED, emptySet())
        .orEmpty()
        .mapNotNull { it.toIntOrNull() }
        .toSet()

    val bestMap = mutableMapOf<Int, Int>()
    prefs.all.forEach { (key, value) ->
      if (key.startsWith(PREFIX_BEST) && value is Int) {
        key.removePrefix(PREFIX_BEST).toIntOrNull()?.let { levelId ->
          bestMap[levelId] = value
        }
      }
    }

    return SavedProgress(
      clearedLevels = cleared,
      bestDeaths = bestMap,
      totalDeaths = prefs.getInt(KEY_TOTAL_DEATHS, 0),
      sfxMuted = prefs.getBoolean(KEY_SFX_MUTED, false),
      gabeMuted = prefs.getBoolean(KEY_GABE_MUTED, false),
    )
  }

  fun recordDeath(totalDeaths: Int) {
    prefs.edit().putInt(KEY_TOTAL_DEATHS, totalDeaths).apply()
  }

  fun recordLevelClear(levelIndex: Int, deathsInRun: Int, current: SavedProgress): SavedProgress {
    val updatedCleared = current.clearedLevels + levelIndex
    val prevBest = current.bestDeaths[levelIndex]
    val newBest = if (prevBest == null || deathsInRun < prevBest) deathsInRun else prevBest
    val updatedBest = current.bestDeaths + (levelIndex to newBest)

    prefs
      .edit()
      .putStringSet(KEY_CLEARED, updatedCleared.map { it.toString() }.toSet())
      .putInt("$PREFIX_BEST$levelIndex", newBest)
      .apply()

    return current.copy(clearedLevels = updatedCleared, bestDeaths = updatedBest)
  }

  fun setSfxMuted(muted: Boolean) {
    prefs.edit().putBoolean(KEY_SFX_MUTED, muted).apply()
  }

  fun setGabeMuted(muted: Boolean) {
    prefs.edit().putBoolean(KEY_GABE_MUTED, muted).apply()
  }

  companion object {
    private const val PREFS_NAME = "trust_gabe_prefs"
    private const val KEY_CLEARED = "cleared_levels"
    private const val KEY_TOTAL_DEATHS = "total_deaths"
    private const val KEY_SFX_MUTED = "sfx_muted"
    private const val KEY_GABE_MUTED = "gabe_muted"
    private const val PREFIX_BEST = "best_deaths_"
  }
}
