package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.audio.MoodTraxPlayer
import com.example.audio.PlaybackState
import com.example.data.LibraryRepository
import com.example.data.MusicRepository
import com.example.data.SongMoodAnalyzer
import com.example.firebase.authStateFlow
import com.example.firebase.configureAppCheck
import com.example.firebase.signOut
import com.example.model.Mood
import com.example.model.TrackItem
import com.example.ui.LibraryUiState
import com.example.ui.MoodTraxViewModel
import com.example.ui.SearchMoodUiState
import com.example.ui.components.AddToPlaylistSheet
import com.example.ui.components.MiniWaveBars
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LibraryPlaylistsScreen
import com.example.ui.screens.MoodStudioScreen
import com.example.ui.screens.PlaybackScreen
import com.example.ui.screens.SearchMoodScreen
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LuminousPurple
import com.example.ui.theme.MistCyan
import com.example.ui.theme.MoodTraxTheme
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val ROUTE_MAIN_TABS = "main_tabs"
private const val ROUTE_PLAYER = "player"

private enum class MainTab {
    DISCOVER,
    ANALYZE,
    LIBRARY
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            MoodTraxTheme {
                AppNavigation()
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val auth = remember { Firebase.auth }
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            AuthenticatedMoodTraxApp(currentUserId = user.uid)
        }
    }
}

@Composable
fun AuthenticatedMoodTraxApp(currentUserId: String) {
    val viewModel: MoodTraxViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MoodTraxViewModel(
                    player = MoodTraxPlayer(app),
                    musicRepository = MusicRepository(),
                    songMoodAnalyzer = SongMoodAnalyzer(),
                    libraryRepository = LibraryRepository(db),
                    currentUserId = currentUserId
                )
            }
        }
    )

    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val savedSongsState by viewModel.savedSongsState.collectAsStateWithLifecycle()
    val playlistsState by viewModel.playlistsState.collectAsStateWithLifecycle()

    val savedSongs = (savedSongsState as? LibraryUiState.Success)?.data.orEmpty()
    val savedTrackIds = remember(savedSongs) {
        savedSongs.map { it.trackId.ifBlank { it.id } }.toSet()
    }
    val playlists = (playlistsState as? LibraryUiState.Success)?.data.orEmpty()

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    NavHost(
        navController = navController,
        startDestination = ROUTE_MAIN_TABS
    ) {
        composable(
            route = ROUTE_MAIN_TABS,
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
            var activeTab by rememberSaveable { mutableStateOf(MainTab.DISCOVER) }
            val hasMiniPlayer = playbackState.currentTrack != null
            val listBottomPadding = if (hasMiniPlayer) 96.dp else 20.dp

            Scaffold(
                containerColor = ObsidianBlack,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    NavigationBar(
                        containerColor = SurfaceDark.copy(alpha = 0.97f),
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 0.dp
                    ) {
                        NavigationBarItem(
                            selected = activeTab == MainTab.DISCOVER,
                            onClick = { activeTab = MainTab.DISCOVER },
                            icon = { Icon(Icons.Rounded.Waves, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_discover)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricCyan,
                                selectedTextColor = PureWhite,
                                indicatorColor = DeepPlum,
                                unselectedIconColor = MutedSilver,
                                unselectedTextColor = MutedSilver
                            ),
                            modifier = Modifier.testTag("nav_discover_tab")
                        )
                        NavigationBarItem(
                            selected = activeTab == MainTab.ANALYZE,
                            onClick = { activeTab = MainTab.ANALYZE },
                            icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_analyze)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricCyan,
                                selectedTextColor = PureWhite,
                                indicatorColor = DeepPlum,
                                unselectedIconColor = MutedSilver,
                                unselectedTextColor = MutedSilver
                            ),
                            modifier = Modifier.testTag("nav_analyze_tab")
                        )
                        NavigationBarItem(
                            selected = activeTab == MainTab.LIBRARY,
                            onClick = { activeTab = MainTab.LIBRARY },
                            icon = { Icon(Icons.Rounded.LibraryMusic, contentDescription = null) },
                            label = { Text(stringResource(R.string.nav_library)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ElectricCyan,
                                selectedTextColor = PureWhite,
                                indicatorColor = DeepPlum,
                                unselectedIconColor = MutedSilver,
                                unselectedTextColor = MutedSilver
                            ),
                            modifier = Modifier.testTag("nav_library_tab")
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when (activeTab) {
                        MainTab.DISCOVER -> {
                            MoodStudioScreen(
                                uiState = uiState,
                                playbackState = playbackState,
                                savedTrackIds = savedTrackIds,
                                onToggleMoodMenu = viewModel::toggleMoodMenu,
                                onSelectMood = viewModel::selectMood,
                                onSelectPreference = viewModel::selectPreference,
                                onTrackClick = { track, queue ->
                                    viewModel.playTrack(track, queue)
                                    navController.navigate(ROUTE_PLAYER) { launchSingleTop = true }
                                },
                                onTrackPlayToggle = { track, queue -> viewModel.playTrack(track, queue) },
                                onToggleSave = { track, mood -> viewModel.toggleSaveSong(track, mood) },
                                onAddToPlaylist = { track, mood -> viewModel.openPlaylistPicker(track, mood) },
                                onRetry = viewModel::retryLoad,
                                bottomContentPadding = listBottomPadding
                            )
                        }

                        MainTab.ANALYZE -> {
                            SearchMoodScreen(
                                titleQuery = uiState.searchTitleQuery,
                                bandQuery = uiState.searchBandQuery,
                                searchState = uiState.searchState,
                                savedTrackIds = savedTrackIds,
                                playbackState = playbackState,
                                onTitleChange = viewModel::updateSearchTitle,
                                onBandChange = viewModel::updateSearchBand,
                                onSearch = viewModel::searchSongsAndDetectMood,
                                onAnalyzeManualSong = viewModel::analyzeManualSong,
                                onDetectMood = viewModel::analyzeTrackMood,
                                onTrackClick = { track, queue ->
                                    viewModel.analyzeTrackMood(track.id)
                                    viewModel.playTrack(track, queue)
                                    navController.navigate(ROUTE_PLAYER) { launchSingleTop = true }
                                },
                                onTrackPlayToggle = { track, queue -> viewModel.playTrack(track, queue) },
                                onToggleSave = viewModel::toggleSaveSong,
                                onAddToPlaylist = viewModel::openPlaylistPicker,
                                bottomContentPadding = listBottomPadding
                            )
                        }

                        MainTab.LIBRARY -> {
                            LibraryPlaylistsScreen(
                                savedSongsState = savedSongsState,
                                playlistsState = playlistsState,
                                playbackState = playbackState,
                                onPlayTrack = { track, queue -> viewModel.playTrack(track, queue) },
                                onOpenPlayerTrack = { track, queue ->
                                    viewModel.playTrack(track, queue)
                                    navController.navigate(ROUTE_PLAYER) { launchSingleTop = true }
                                },
                                onRemoveSavedSong = { songId ->
                                    val matching = savedSongs.firstOrNull { it.trackId == songId || it.id == songId }
                                    val track = matching?.toTrackItem()
                                    if (track != null) {
                                        viewModel.toggleSaveSong(track, matching.mood)
                                    }
                                },
                                onAddToPlaylist = { track, mood -> viewModel.openPlaylistPicker(track, mood) },
                                onCreatePlaylist = viewModel::createPlaylist,
                                onDeletePlaylist = viewModel::deletePlaylist,
                                onRemoveTrackFromPlaylist = viewModel::removeTrackFromPlaylist,
                                onSignOut = {
                                    signOut(credentialManager = credentialManager, scope = scope)
                                },
                                bottomContentPadding = listBottomPadding
                            )
                        }
                    }

                    // Floating Mini-Player Bar above NavigationBar
                    AnimatedVisibility(
                        visible = playbackState.currentTrack != null,
                        enter = slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f)
                        ) + fadeIn(tween(220)),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(180)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .widthIn(max = 640.dp)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        playbackState.currentTrack?.let { current ->
                            FloatingMiniPlayerBar(
                                track = current,
                                playbackState = playbackState,
                                onOpenPlayer = {
                                    navController.navigate(ROUTE_PLAYER) { launchSingleTop = true }
                                },
                                onTogglePlayPause = viewModel::togglePlayPause
                            )
                        }
                    }
                }
            }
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
            val currentTrack = playbackState.currentTrack
            val currentSaved = currentTrack != null && savedTrackIds.contains(currentTrack.id)
            val analyzedSearchMatch = (uiState.searchState as? SearchMoodUiState.Results)
                ?.items
                ?.firstOrNull { it.track.id == currentTrack?.id }
            val resolvedMood: Mood = analyzedSearchMatch?.analysis?.mood
                ?: savedSongs.firstOrNull { it.trackId == currentTrack?.id }?.mood
                ?: uiState.selectedMood

            PlaybackScreen(
                mood = resolvedMood,
                preference = uiState.selectedPreference,
                playbackState = playbackState,
                isSaved = currentSaved,
                onBack = { navController.popBackStack() },
                onTogglePlayPause = viewModel::togglePlayPause,
                onPrevious = viewModel::skipPrevious,
                onNext = viewModel::skipNext,
                onSeek = viewModel::seekTo,
                onToggleSave = {
                    currentTrack?.let {
                        viewModel.toggleSaveSong(it, resolvedMood, analyzedSearchMatch?.analysis)
                    }
                },
                onAddToPlaylist = {
                    currentTrack?.let {
                        viewModel.openPlaylistPicker(it, resolvedMood, analyzedSearchMatch?.analysis)
                    }
                },
                snackbarHostState = snackbarHostState
            )
        }
    }

    // Shared Add-to-Playlist Modal Sheet
    uiState.playlistPickerTarget?.let { target ->
        AddToPlaylistSheet(
            target = target,
            playlists = playlists,
            onDismiss = viewModel::dismissPlaylistPicker,
            onSelectPlaylist = { playlistId ->
                viewModel.addTrackToPlaylist(playlistId, target.track, target.mood, target.analysis)
            },
            onCreateAndAdd = { name, desc, targetMood ->
                viewModel.createPlaylist(name, desc, targetMood)
            }
        )
    }
}

@Composable
private fun FloatingMiniPlayerBar(
    track: TrackItem,
    playbackState: PlaybackState,
    onOpenPlayer: () -> Unit,
    onTogglePlayPause: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onOpenPlayer() }
            .testTag("mini_player_bar"),
        color = SurfaceElevated.copy(alpha = 0.96f),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(listOf(LuminousPurple.copy(alpha = 0.7f), ElectricCyan.copy(alpha = 0.7f)))
        ),
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MiniWaveBars(
                isPlaying = playbackState.isPlaying,
                audioEnergy = playbackState.audioEnergy,
                frequencyBands = playbackState.frequencyBands
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${track.artist} · Tap for wave view",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistCyan,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onTogglePlayPause,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mini_player_toggle")
            ) {
                if (playbackState.isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = ElectricCyan,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = if (playbackState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (playbackState.isPlaying) "Pause" else "Play",
                        tint = PureWhite
                    )
                }
            }
        }
    }
}
