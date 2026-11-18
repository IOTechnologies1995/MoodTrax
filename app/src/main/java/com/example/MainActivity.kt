package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.MoodTraxViewModel
import com.example.ui.screens.MoodStudioScreen
import com.example.ui.screens.PlaybackScreen
import com.example.ui.theme.MoodTraxTheme

private const val ROUTE_MOOD_STUDIO = "mood_studio"
private const val ROUTE_PLAYER = "player"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MoodTraxTheme {
                MoodTraxApp()
            }
        }
    }
}

@Composable
fun MoodTraxApp(
    viewModel: MoodTraxViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = ROUTE_MOOD_STUDIO
    ) {
        composable(
            route = ROUTE_MOOD_STUDIO,
            enterTransition = {
                fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.96f, animationSpec = tween(340, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                fadeOut(tween(260, easing = FastOutSlowInEasing)) +
                    scaleOut(targetScale = 0.95f, animationSpec = tween(260, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.96f, animationSpec = tween(340, easing = FastOutSlowInEasing))
            },
            popExitTransition = {
                fadeOut(tween(260))
            }
        ) {
            MoodStudioScreen(
                uiState = uiState,
                playbackState = playbackState,
                onToggleMoodMenu = viewModel::toggleMoodMenu,
                onSelectMood = viewModel::selectMood,
                onSelectPreference = viewModel::selectPreference,
                onTrackClick = { track ->
                    viewModel.playTrack(track)
                    navController.navigate(ROUTE_PLAYER) {
                        launchSingleTop = true
                    }
                },
                onTrackPlayToggle = viewModel::playTrack,
                onMiniPlayerClick = {
                    navController.navigate(ROUTE_PLAYER) {
                        launchSingleTop = true
                    }
                },
                onMiniPlayerTogglePlay = viewModel::togglePlayPause,
                onRetry = viewModel::retryLoad
            )
        }

        composable(
            route = ROUTE_PLAYER,
            enterTransition = {
                slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = tween(380, easing = FastOutSlowInEasing)
                ) + fadeIn(tween(340, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                slideOutVertically(
                    targetOffsetY = { it / 3 },
                    animationSpec = tween(300, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(260))
            },
            popEnterTransition = {
                fadeIn(tween(320))
            },
            popExitTransition = {
                slideOutVertically(
                    targetOffsetY = { it / 3 },
                    animationSpec = tween(320, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(260))
            }
        ) {
            PlaybackScreen(
                mood = uiState.selectedMood,
                preference = uiState.selectedPreference,
                playbackState = playbackState,
                onBack = { navController.popBackStack() },
                onTogglePlayPause = viewModel::togglePlayPause,
                onPrevious = viewModel::skipPrevious,
                onNext = viewModel::skipNext,
                onSeek = viewModel::seekTo
            )
        }
    }
}
