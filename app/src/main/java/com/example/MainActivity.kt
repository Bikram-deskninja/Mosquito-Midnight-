package com.example

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.game.GameScreen
import com.example.game.GameViewModel
import com.example.game.PowerUpType
import com.example.ui.canvas.BedroomSceneCanvas
import com.example.ui.canvas.MosquitoLayerCanvas
import com.example.ui.screens.ClassroomEndingOverlay
import com.example.ui.screens.GameOverOverlay
import com.example.ui.screens.GameplayHud
import com.example.ui.screens.NightSelectScreen
import com.example.ui.screens.NightVictoryOverlay
import com.example.ui.screens.PauseOverlay
import com.example.ui.screens.StoryCutsceneOverlay
import com.example.ui.screens.TitleScreen
import com.example.ui.screens.TutorialOverlay
import com.example.ui.theme.MosquitoMidnightTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        setContent {
            MosquitoMidnightTheme {
                MosquitoMidnightApp()
            }
        }
    }
}

@Composable
fun MosquitoMidnightApp(
    viewModel: GameViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context.findActivity()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> viewModel.onAppPaused()
                Lifecycle.Event.ON_RESUME -> viewModel.onAppResumed()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    viewModel.onFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.toastEvents.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    // Back navigation across overlays and secondary screens
    val overlayOpen = state.showStory || state.showTutorial
    BackHandler(enabled = state.showStory) {
        viewModel.onFinishStory(openTutorialIfFirst = false)
    }
    BackHandler(enabled = !state.showStory && state.showTutorial) {
        viewModel.onFinishTutorial(startPlaying = false)
    }
    BackHandler(enabled = !overlayOpen && state.screen == GameScreen.NIGHT_SELECT) {
        viewModel.onGoHome()
    }
    BackHandler(enabled = !overlayOpen && state.screen == GameScreen.PLAYING) {
        viewModel.onPause()
    }
    BackHandler(enabled = !overlayOpen && state.screen == GameScreen.PAUSED) {
        viewModel.onResume()
    }
    BackHandler(
        enabled = !overlayOpen && (
            state.screen == GameScreen.GAME_OVER ||
                state.screen == GameScreen.NIGHT_VICTORY ||
                state.screen == GameScreen.CLASSROOM_ENDING
            )
    ) {
        viewModel.onGoHome()
    }

    val canvasCd = stringResource(R.string.cd_game_canvas)
    val onPowerUpClick: (PowerUpType) -> Unit = { type ->
        viewModel.onTriggerPowerUpAd(type, activity) { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Layer 1: Animated bedroom, Strict Teacher, lamp cone, rain, cat & blackout
        BedroomSceneCanvas(
            state = state,
            modifier = Modifier
                .fillMaxSize()
                .semantics { contentDescription = canvasCd }
                .testTag("game_scene_canvas")
        )

        // Layer 2: Mosquito Boy hero, smoke rings, particles, popups & confetti
        MosquitoLayerCanvas(
            state = state,
            modifier = Modifier.fillMaxSize()
        )

        // Layer 3: Pure 1-finger HOLD to bite / RELEASE to dodge gesture layer
        // requireUnconsumed = true prevents taps on the bottom 5 power-up buttons or HUD controls from diving onto the teacher.
        if (state.screen == GameScreen.PLAYING && !overlayOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = true)
                            viewModel.onHoldChange(true)
                            waitForUpOrCancellation()
                            viewModel.onHoldChange(false)
                        }
                    }
                    .testTag("gameplay_hold_surface")
            )
        }

        // Layer 4: Screen UI Overlays
        when (state.screen) {
            GameScreen.TITLE -> TitleScreen(
                state = state,
                onPlayClick = viewModel::onQuickPlay,
                onNightsClick = viewModel::onOpenNightSelect,
                onEndlessClick = viewModel::onStartEndless,
                onStoryClick = viewModel::onShowStory,
                onTutorialClick = viewModel::onShowTutorial,
                onToggleMute = viewModel::onToggleMute,
                onSelectSkin = viewModel::onSelectSkin,
                onWatchShieldAdClick = { viewModel.onWatchShieldBoostAd(activity) }
            )

            GameScreen.NIGHT_SELECT -> NightSelectScreen(
                state = state,
                onSelectNight = viewModel::onStartNight,
                onSelectEndless = viewModel::onStartEndless,
                onToggleGoldenKing = viewModel::onToggleGoldenKingSkin,
                onWatchShieldAdClick = { viewModel.onWatchShieldBoostAd(activity) },
                onBackClick = viewModel::onGoHome
            )

            GameScreen.PLAYING -> GameplayHud(
                state = state,
                onToggleMute = viewModel::onToggleMute,
                onPauseClick = viewModel::onPause,
                onPowerUpClick = onPowerUpClick
            )

            GameScreen.PAUSED -> {
                if (state.isPausedForPowerUpAd) {
                    GameplayHud(
                        state = state,
                        onToggleMute = viewModel::onToggleMute,
                        onPauseClick = viewModel::onPause,
                        onPowerUpClick = onPowerUpClick
                    )
                } else {
                    PauseOverlay(
                        state = state,
                        onResumeClick = viewModel::onResume,
                        onRetryClick = viewModel::onRetryCurrent,
                        onHomeClick = viewModel::onGoHome,
                        onToggleMute = viewModel::onToggleMute,
                        onToggleMusic = viewModel::onToggleMusic
                    )
                }
            }

            GameScreen.NIGHT_VICTORY -> NightVictoryOverlay(
                state = state,
                onNextNightClick = viewModel::onStartNextNight,
                onReplayClick = viewModel::onRetryCurrent,
                onNightsListClick = viewModel::onOpenNightSelect,
                onSkipBreakdownClick = viewModel::onSkipBreakdown
            )

            GameScreen.CLASSROOM_ENDING -> ClassroomEndingOverlay(
                state = state,
                onStartNextSeasonClick = viewModel::onStartNextSeason,
                onPlayEndlessClick = viewModel::onPlayEndlessAsGoldenKing,
                onHomeClick = viewModel::onGoHome,
                onAdvanceBeatClick = viewModel::onAdvanceEndingBeat,
                onSkipToNewspaperClick = viewModel::onSkipEndingToNewspaper
            )

            GameScreen.GAME_OVER -> GameOverOverlay(
                state = state,
                onRetryClick = viewModel::onRetryCurrent,
                onRetryFromNight1Click = viewModel::onRetryFromNight1,
                onWatchAdClick = { viewModel.onWatchRewardedAd(activity) },
                onHomeClick = viewModel::onGoHome
            )
        }

        // Layer 5: 4-card Intro Story cutscene (first launch + replayable from STORY icon)
        if (state.showStory) {
            StoryCutsceneOverlay(
                onSkip = { viewModel.onFinishStory(openTutorialIfFirst = true) },
                onComplete = { viewModel.onFinishStory(openTutorialIfFirst = true, forceOpenTutorial = true) }
            )
        }

        // Layer 6: 3-card visual "How to Play" tutorial (right after story on first launch + "?" button)
        if (state.showTutorial) {
            TutorialOverlay(
                onSkip = { viewModel.onFinishTutorial(startPlaying = false) },
                onStartPlaying = { viewModel.onFinishTutorial(startPlaying = true) }
            )
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
