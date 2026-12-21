package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffect
import com.example.audio.SoundEngine
import com.example.data.GameProgressRepository
import com.example.data.SavedProgress
import com.example.game.GabeCommentary
import com.example.game.GabeLine
import com.example.game.GabeMood
import com.example.game.GameEngine
import com.example.game.GameEventListener
import com.example.game.GameScreen
import com.example.game.InputState
import com.example.game.LevelDefinition
import com.example.game.LevelDefinitions
import com.example.ui.theme.LevelPalettes
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameUiState(
  val screen: GameScreen = GameScreen.TITLE,
  val currentLevelIndex: Int = 0,
  val levelName: String = LevelDefinitions.levels.first().name,
  val levelDeaths: Int = 0,
  val progress: SavedProgress = SavedProgress(),
  val showLevelSelect: Boolean = false,
  val gabeLine: GabeLine = GabeLine("Totally fair game. I promise. Hit Play.", GabeMood.SMUG),
  val gabeTypedText: String = "",
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = GameProgressRepository(application.applicationContext)
  val soundEngine = SoundEngine()
  val inputState = InputState()

  private val _uiState = MutableStateFlow(GameUiState())
  val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

  private var typewriterJob: Job? = null

  private val eventListener: GameEventListener =
    object : GameEventListener {
      override fun onPlaySound(effect: SoundEffect) {
        soundEngine.play(effect)
      }

      override fun onGabeLine(line: GabeLine) {
        showGabeLine(line)
      }

      override fun onDeath() {
        val current = _uiState.value
        val newTotal = current.progress.totalDeaths + 1
        repo.recordDeath(newTotal)
        _uiState.update {
          it.copy(
            levelDeaths = engine.levelDeaths,
            progress = it.progress.copy(totalDeaths = newTotal),
          )
        }
      }

      override fun onLevelCleared() {
        val current = _uiState.value
        val idx = current.currentLevelIndex
        val updatedProgress = repo.recordLevelClear(idx, engine.levelDeaths, current.progress)
        val isFinal = idx == LevelDefinitions.levels.lastIndex
        _uiState.update {
          it.copy(
            progress = updatedProgress,
            screen = if (isFinal) GameScreen.VICTORY else GameScreen.LEVEL_CLEAR,
          )
        }
        if (isFinal) {
          showGabeLine(GabeCommentary.onVictory())
        }
      }
    }

  val engine: GameEngine = GameEngine(eventListener)

  init {
    val loaded = repo.load()
    soundEngine.isMuted = loaded.sfxMuted
    _uiState.update {
      it.copy(
        progress = loaded,
        gabeTypedText = if (loaded.gabeMuted) "" else it.gabeLine.text,
      )
    }
    syncEnginePalette(0)
    engine.loadLevel(LevelDefinitions.levels.first(), resetDeathCount = true, announceStart = false)
  }

  private fun syncEnginePalette(levelIndex: Int) {
    val pal = LevelPalettes[levelIndex % LevelPalettes.size]
    engine.activeColors = pal.player to pal.hazard
  }

  fun startGame(levelIndex: Int = _uiState.value.currentLevelIndex) {
    val clamped = levelIndex.coerceIn(0, LevelDefinitions.levels.lastIndex)
    val level: LevelDefinition = LevelDefinitions.levels[clamped]
    syncEnginePalette(clamped)
    clearHeldInputs()
    _uiState.update {
      it.copy(
        screen = GameScreen.PLAYING,
        currentLevelIndex = clamped,
        levelName = level.name,
        levelDeaths = 0,
        showLevelSelect = false,
      )
    }
    engine.loadLevel(level, resetDeathCount = true, announceStart = true)
    soundEngine.play(SoundEffect.JUMP)
  }

  fun nextLevel() {
    val nextIdx = _uiState.value.currentLevelIndex + 1
    if (nextIdx <= LevelDefinitions.levels.lastIndex) {
      startGame(nextIdx)
    } else {
      startGame(0)
    }
  }

  fun restartLevel() {
    clearHeldInputs()
    if (_uiState.value.screen == GameScreen.LEVEL_CLEAR || _uiState.value.screen == GameScreen.VICTORY) {
      startGame(_uiState.value.currentLevelIndex)
      return
    }
    _uiState.update { it.copy(screen = GameScreen.PLAYING, showLevelSelect = false) }
    engine.restartLevel(manualTrigger = true)
  }

  fun returnToTitle() {
    clearHeldInputs()
    _uiState.update {
      it.copy(
        screen = GameScreen.TITLE,
        showLevelSelect = false,
      )
    }
    showGabeLine(GabeLine("Taking a breather? The spikes will wait.", GabeMood.SMUG))
  }

  fun setLevelSelectVisible(visible: Boolean) {
    _uiState.update { it.copy(showLevelSelect = visible) }
  }

  fun toggleSfxMute() {
    val next = !_uiState.value.progress.sfxMuted
    soundEngine.isMuted = next
    repo.setSfxMuted(next)
    _uiState.update { it.copy(progress = it.progress.copy(sfxMuted = next)) }
    if (!next) soundEngine.play(SoundEffect.GABE_BLIP)
  }

  fun toggleGabeMute() {
    val next = !_uiState.value.progress.gabeMuted
    repo.setGabeMuted(next)
    _uiState.update { it.copy(progress = it.progress.copy(gabeMuted = next)) }
    if (next) {
      typewriterJob?.cancel()
    } else {
      showGabeLine(GabeLine("Oh, you missed my voice? Smart choice.", GabeMood.SMUG))
    }
  }

  private fun clearHeldInputs() {
    inputState.left = false
    inputState.right = false
    inputState.jumpHeld = false
    inputState.jumpJustPressed = false
    inputState.jumpJustReleased = false
  }

  private fun showGabeLine(line: GabeLine) {
    _uiState.update { it.copy(gabeLine = line) }
    typewriterJob?.cancel()
    if (_uiState.value.progress.gabeMuted) {
      _uiState.update { it.copy(gabeTypedText = "") }
      return
    }
    typewriterJob =
      viewModelScope.launch {
        _uiState.update { it.copy(gabeTypedText = "") }
        val chars = line.text
        for (i in 1..chars.length) {
          _uiState.update { it.copy(gabeTypedText = chars.substring(0, i)) }
          if (i % 3 == 1 && chars[i - 1] != ' ') {
            soundEngine.play(SoundEffect.GABE_BLIP)
          }
          delay(18L)
        }
      }
  }

  override fun onCleared() {
    typewriterJob?.cancel()
    soundEngine.release()
    super.onCleared()
  }
}
