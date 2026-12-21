package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SpeakerNotesOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.GameScreen
import com.example.game.LevelDefinitions
import com.example.ui.components.GabeNarratorBar
import com.example.ui.components.GameCanvasViewport
import com.example.ui.components.LevelSelectDialog
import com.example.ui.components.TouchControlsOverlay
import com.example.ui.theme.ChalkMuted
import com.example.ui.theme.ChalkWhite
import com.example.ui.theme.GabeGold
import com.example.ui.theme.HazardRed
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkDeep
import com.example.ui.theme.InkOutline
import com.example.ui.theme.InkSurface
import com.example.ui.theme.InkSurfaceHigh
import com.example.ui.theme.LevelPalettes
import com.example.ui.theme.PortalMint

@Composable
fun GameRootScreen(viewModel: GameViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val focusRequester = remember { FocusRequester() }

  LaunchedEffect(uiState.screen, uiState.showLevelSelect) {
    if (uiState.screen == GameScreen.PLAYING && !uiState.showLevelSelect) {
      focusRequester.requestFocus()
    }
  }

  // Handle system back cleanly across overlays / sub-screens
  BackHandler(enabled = uiState.showLevelSelect || uiState.screen != GameScreen.TITLE) {
    when {
      uiState.showLevelSelect -> viewModel.setLevelSelectVisible(false)
      uiState.screen == GameScreen.PLAYING ||
        uiState.screen == GameScreen.LEVEL_CLEAR ||
        uiState.screen == GameScreen.VICTORY -> viewModel.returnToTitle()
    }
  }

  val input = viewModel.inputState

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(colors = listOf(InkDeep, InkDark)),
        )
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .focusRequester(focusRequester)
        .focusable()
        .onPreviewKeyEvent { event ->
          val isDown = event.type == KeyEventType.KeyDown
          val isUp = event.type == KeyEventType.KeyUp
          when (event.key) {
            Key.A, Key.DirectionLeft -> {
              if (isDown) input.left = true
              else if (isUp) input.left = false
              true
            }
            Key.D, Key.DirectionRight -> {
              if (isDown) input.right = true
              else if (isUp) input.right = false
              true
            }
            Key.W, Key.DirectionUp, Key.Spacebar -> {
              if (isDown) {
                if (uiState.screen == GameScreen.TITLE) {
                  viewModel.startGame()
                } else if (uiState.screen == GameScreen.LEVEL_CLEAR) {
                  viewModel.nextLevel()
                } else if (!input.jumpHeld) {
                  input.jumpHeld = true
                  input.jumpJustPressed = true
                }
              } else if (isUp) {
                if (input.jumpHeld) {
                  input.jumpHeld = false
                  input.jumpJustReleased = true
                }
              }
              true
            }
            Key.R -> {
              if (isDown && uiState.screen != GameScreen.TITLE) {
                viewModel.restartLevel()
              }
              true
            }
            Key.M -> {
              if (isDown) viewModel.toggleSfxMute()
              true
            }
            else -> false
          }
        },
  ) {
    when (uiState.screen) {
      GameScreen.TITLE -> {
        TitleLandingScreen(
          uiState = uiState,
          onPlay = { viewModel.startGame(uiState.currentLevelIndex) },
          onOpenLevels = { viewModel.setLevelSelectVisible(true) },
          onToggleSfx = { viewModel.toggleSfxMute() },
        )
      }
      GameScreen.PLAYING, GameScreen.LEVEL_CLEAR, GameScreen.VICTORY -> {
        val levelPalette = LevelPalettes[uiState.currentLevelIndex % LevelPalettes.size]
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
          val isLandscape = maxWidth > maxHeight
          if (isLandscape) {
            LandscapePlayLayout(
              uiState = uiState,
              viewModel = viewModel,
              palette = levelPalette,
            )
          } else {
            PortraitPlayLayout(
              uiState = uiState,
              viewModel = viewModel,
              palette = levelPalette,
            )
          }

          // Clear / Victory modal overlay
          AnimatedVisibility(
            visible = uiState.screen == GameScreen.LEVEL_CLEAR || uiState.screen == GameScreen.VICTORY,
            enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.9f),
            exit = fadeOut(tween(120)),
            modifier = Modifier.align(Alignment.Center),
          ) {
            LevelOutcomeCard(
              isVictory = uiState.screen == GameScreen.VICTORY,
              levelIndex = uiState.currentLevelIndex,
              levelName = uiState.levelName,
              deathsThisRun = uiState.levelDeaths,
              totalDeaths = uiState.progress.totalDeaths,
              gabeQuote = uiState.gabeLine.text,
              onNext = { viewModel.nextLevel() },
              onReplay = { viewModel.restartLevel() },
              onLevels = { viewModel.setLevelSelectVisible(true) },
            )
          }
        }
      }
    }

    if (uiState.showLevelSelect) {
      LevelSelectDialog(
        currentLevelIndex = uiState.currentLevelIndex,
        progress = uiState.progress,
        onSelectLevel = { idx -> viewModel.startGame(idx) },
        onDismiss = { viewModel.setLevelSelectVisible(false) },
      )
    }
  }
}

@Composable
private fun TitleLandingScreen(
  uiState: GameUiState,
  onPlay: () -> Unit,
  onOpenLevels: () -> Unit,
  onToggleSfx: () -> Unit,
) {
  val floatAnim = rememberInfiniteTransition(label = "title_float")
  val bobY by
    floatAnim.animateFloat(
      initialValue = -7f,
      targetValue = 7f,
      animationSpec = infiniteRepeatable(tween(1500), RepeatMode.Reverse),
      label = "bob_y",
    )

  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .padding(horizontal = 24.dp, vertical = 18.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    // Top subtle utility row
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Surface(
        color = InkSurface,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.border(1.dp, InkOutline, RoundedCornerShape(10.dp)),
      ) {
        Text(
          text = "☠ ${uiState.progress.totalDeaths}  ·  ★ ${uiState.progress.clearedLevels.size}/${LevelDefinitions.levels.size}",
          style = MaterialTheme.typography.labelMedium,
          color = ChalkMuted,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
      }

      IconButton(
        onClick = onToggleSfx,
        modifier = Modifier.testTag("title_sfx_toggle"),
      ) {
        Icon(
          imageVector =
            if (uiState.progress.sfxMuted) Icons.AutoMirrored.Rounded.VolumeOff
            else Icons.AutoMirrored.Rounded.VolumeUp,
          contentDescription = stringResource(R.string.btn_sfx_toggle),
          tint = if (uiState.progress.sfxMuted) ChalkMuted else GabeGold,
        )
      }
    }

    // Hero Centerpiece
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Box(
        modifier =
          Modifier
            .size(132.dp)
            .graphicsLayer { translationY = bobY }
            .clip(RoundedCornerShape(28.dp))
            .border(3.dp, GabeGold, RoundedCornerShape(28.dp)),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_gabe_smug_1797855503731),
          contentDescription = stringResource(R.string.gabe_name),
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxSize(),
        )
      }

      Text(
        text = stringResource(R.string.game_title),
        style = MaterialTheme.typography.displayLarge,
        color = GabeGold,
        textAlign = TextAlign.Center,
      )

      Text(
        text = stringResource(R.string.game_subtitle),
        style = MaterialTheme.typography.bodyLarge,
        color = ChalkMuted,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(6.dp))

      Button(
        onClick = onPlay,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = PortalMint,
            contentColor = InkDeep,
          ),
        shape = RoundedCornerShape(16.dp),
        modifier =
          Modifier
            .widthIn(min = 220.dp, max = 300.dp)
            .height(58.dp)
            .testTag("play_button"),
      ) {
        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.size(6.dp))
        Text(text = stringResource(R.string.play_button), style = MaterialTheme.typography.titleMedium)
      }

      OutlinedButton(
        onClick = onOpenLevels,
        shape = RoundedCornerShape(14.dp),
        modifier =
          Modifier
            .widthIn(min = 220.dp, max = 300.dp)
            .height(50.dp)
            .testTag("title_levels_button"),
      ) {
        Icon(Icons.Rounded.GridView, contentDescription = null, tint = ChalkWhite, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.size(8.dp))
        Text(
          text = stringResource(R.string.level_select_title),
          style = MaterialTheme.typography.labelLarge,
          color = ChalkWhite,
        )
      }
    }

    Text(
      text = stringResource(R.string.controls_hint),
      style = MaterialTheme.typography.labelSmall,
      color = ChalkMuted.copy(alpha = 0.72f),
      textAlign = TextAlign.Center,
    )
  }
}

@Composable
private fun PortraitPlayLayout(
  uiState: GameUiState,
  viewModel: GameViewModel,
  palette: com.example.ui.theme.LevelPalette,
) {
  Column(
    modifier =
      Modifier
        .fillMaxSize()
        .padding(horizontal = 12.dp, vertical = 8.dp),
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      GameHudBar(
        uiState = uiState,
        onLevelsClick = { viewModel.setLevelSelectVisible(true) },
        onRestartClick = { viewModel.restartLevel() },
        onToggleGabe = { viewModel.toggleGabeMute() },
        onToggleSfx = { viewModel.toggleSfxMute() },
      )
      GabeNarratorBar(
        mood = uiState.gabeLine.mood,
        typedText = uiState.gabeTypedText,
        lineToken = uiState.gabeLine.token,
        isMuted = uiState.progress.gabeMuted,
      )
    }

    // Crisp 16:9 Stage Viewport
    GameCanvasViewport(
      engine = viewModel.engine,
      input = viewModel.inputState,
      palette = palette,
      isActive = uiState.screen == GameScreen.PLAYING && !uiState.showLevelSelect,
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(vertical = 8.dp),
    )

    // Touch Controls Area + keyboard tip
    Column(
      modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      TouchControlsOverlay(
        input = viewModel.inputState,
        compact = false,
      )
      Text(
        text = stringResource(R.string.controls_hint),
        style = MaterialTheme.typography.labelSmall,
        color = ChalkMuted.copy(alpha = 0.55f),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
private fun LandscapePlayLayout(
  uiState: GameUiState,
  viewModel: GameViewModel,
  palette: com.example.ui.theme.LevelPalette,
) {
  Box(
    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 6.dp),
  ) {
    GameCanvasViewport(
      engine = viewModel.engine,
      input = viewModel.inputState,
      palette = palette,
      isActive = uiState.screen == GameScreen.PLAYING && !uiState.showLevelSelect,
      modifier = Modifier.align(Alignment.Center).fillMaxSize(),
    )

    Column(
      modifier = Modifier.align(Alignment.TopCenter).fillMaxWidth().padding(horizontal = 4.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      GameHudBar(
        uiState = uiState,
        onLevelsClick = { viewModel.setLevelSelectVisible(true) },
        onRestartClick = { viewModel.restartLevel() },
        onToggleGabe = { viewModel.toggleGabeMute() },
        onToggleSfx = { viewModel.toggleSfxMute() },
      )
      if (!uiState.progress.gabeMuted) {
        GabeNarratorBar(
          mood = uiState.gabeLine.mood,
          typedText = uiState.gabeTypedText,
          lineToken = uiState.gabeLine.token,
          isMuted = false,
          modifier = Modifier.widthIn(max = 500.dp),
        )
      }
    }

    TouchControlsOverlay(
      input = viewModel.inputState,
      compact = true,
      modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 6.dp, vertical = 4.dp),
    )
  }
}

@Composable
private fun GameHudBar(
  uiState: GameUiState,
  onLevelsClick: () -> Unit,
  onRestartClick: () -> Unit,
  onToggleGabe: () -> Unit,
  onToggleSfx: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(14.dp))
        .background(InkSurface.copy(alpha = 0.94f))
        .border(1.dp, InkOutline, RoundedCornerShape(14.dp))
        .padding(start = 10.dp, end = 2.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Level Badge + Death Counter
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f),
    ) {
      Column {
        Text(
          text = "LV ${uiState.currentLevelIndex + 1}/${LevelDefinitions.levels.size}",
          style = MaterialTheme.typography.labelMedium,
          color = GabeGold,
        )
        Text(
          text = uiState.levelName,
          style = MaterialTheme.typography.labelSmall,
          color = ChalkMuted,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }

      Surface(
        color = InkSurfaceHigh,
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.border(1.dp, HazardRed.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
      ) {
        Text(
          text = "☠ ${uiState.levelDeaths}",
          style = MaterialTheme.typography.labelLarge,
          color = HazardRed,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp).testTag("death_counter"),
        )
      }
    }

    // Action icon buttons (minimum 48dp touch target preserved on each IconButton)
    Row(verticalAlignment = Alignment.CenterVertically) {
      IconButton(onClick = onRestartClick, modifier = Modifier.testTag("hud_restart_button")) {
        Icon(
          imageVector = Icons.Rounded.Refresh,
          contentDescription = stringResource(R.string.btn_restart),
          tint = ChalkWhite,
          modifier = Modifier.size(21.dp),
        )
      }
      IconButton(onClick = onLevelsClick, modifier = Modifier.testTag("hud_levels_button")) {
        Icon(
          imageVector = Icons.Rounded.GridView,
          contentDescription = stringResource(R.string.btn_levels),
          tint = ChalkWhite,
          modifier = Modifier.size(21.dp),
        )
      }
      IconButton(onClick = onToggleGabe, modifier = Modifier.testTag("hud_gabe_mute_button")) {
        Icon(
          imageVector =
            if (uiState.progress.gabeMuted) Icons.Rounded.SpeakerNotesOff
            else Icons.Rounded.ChatBubbleOutline,
          contentDescription = stringResource(R.string.btn_gabe_toggle),
          tint = if (uiState.progress.gabeMuted) ChalkMuted else GabeGold,
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(onClick = onToggleSfx, modifier = Modifier.testTag("hud_sfx_mute_button")) {
        Icon(
          imageVector =
            if (uiState.progress.sfxMuted) Icons.AutoMirrored.Rounded.VolumeOff
            else Icons.AutoMirrored.Rounded.VolumeUp,
          contentDescription = stringResource(R.string.btn_sfx_toggle),
          tint = if (uiState.progress.sfxMuted) ChalkMuted else PortalMint,
          modifier = Modifier.size(21.dp),
        )
      }
    }
  }
}

@Composable
private fun LevelOutcomeCard(
  isVictory: Boolean,
  levelIndex: Int,
  levelName: String,
  deathsThisRun: Int,
  totalDeaths: Int,
  gabeQuote: String,
  onNext: () -> Unit,
  onReplay: () -> Unit,
  onLevels: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(22.dp),
    color = InkDark,
    modifier =
      Modifier
        .fillMaxWidth(0.88f)
        .widthIn(max = 380.dp)
        .border(2.5.dp, if (isVictory) GabeGold else PortalMint, RoundedCornerShape(22.dp)),
  ) {
    Column(
      modifier = Modifier.padding(22.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Image(
        painter = painterResource(id = R.drawable.img_gabe_shocked_1797855506306),
        contentDescription = stringResource(R.string.gabe_name),
        contentScale = ContentScale.Crop,
        modifier =
          Modifier
            .size(72.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, GabeGold, RoundedCornerShape(16.dp)),
      )

      Text(
        text =
          if (isVictory) stringResource(R.string.victory_title)
          else stringResource(R.string.level_clear_title),
        style = MaterialTheme.typography.headlineMedium,
        color = if (isVictory) GabeGold else PortalMint,
        textAlign = TextAlign.Center,
      )

      Text(
        text = if (isVictory) stringResource(R.string.victory_subtitle) else "Level ${levelIndex + 1} · $levelName",
        style = MaterialTheme.typography.labelLarge,
        color = ChalkWhite,
        textAlign = TextAlign.Center,
      )

      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(color = InkSurface, shape = RoundedCornerShape(10.dp)) {
          Text(
            text = "${stringResource(R.string.label_deaths)}: $deathsThisRun",
            style = MaterialTheme.typography.labelMedium,
            color = HazardRed,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
        Surface(color = InkSurface, shape = RoundedCornerShape(10.dp)) {
          Text(
            text = "TOTAL: $totalDeaths",
            style = MaterialTheme.typography.labelMedium,
            color = ChalkMuted,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
          )
        }
      }

      Text(
        text = "“$gabeQuote”",
        style = MaterialTheme.typography.bodyMedium,
        color = ChalkMuted,
        textAlign = TextAlign.Center,
      )

      Button(
        onClick = onNext,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = if (isVictory) GabeGold else PortalMint,
            contentColor = InkDeep,
          ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("outcome_next_button"),
      ) {
        Text(
          text = if (isVictory) stringResource(R.string.btn_replay) else stringResource(R.string.btn_next_level),
          style = MaterialTheme.typography.titleMedium,
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onReplay,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("outcome_replay_button"),
        ) {
          Text(stringResource(R.string.btn_replay), style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
        OutlinedButton(
          onClick = onLevels,
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.weight(1f).height(48.dp).testTag("outcome_levels_button"),
        ) {
          Text(stringResource(R.string.btn_menu), style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
      }
    }
  }
}
