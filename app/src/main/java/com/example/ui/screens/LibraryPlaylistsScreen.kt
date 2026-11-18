package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.audio.PlaybackState
import com.example.model.Mood
import com.example.model.PlaylistMoodSummary
import com.example.model.SavedSong
import com.example.model.TrackItem
import com.example.ui.LibraryUiState
import com.example.ui.components.AmbientHeaderWave
import com.example.ui.components.MiniWaveBars
import com.example.ui.theme.DeepCyan
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorRose
import com.example.ui.theme.LuminousPurple
import com.example.ui.theme.MidnightCyan
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.MistCyan
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import kotlin.math.roundToInt

private enum class LibraryTab {
    SAVED_SONGS,
    PLAYLISTS
}

@Composable
fun LibraryPlaylistsScreen(
    savedSongsState: LibraryUiState<List<SavedSong>>,
    playlistsState: LibraryUiState<List<PlaylistMoodSummary>>,
    playbackState: PlaybackState,
    onPlayTrack: (TrackItem, List<TrackItem>) -> Unit,
    onOpenPlayerTrack: (TrackItem, List<TrackItem>) -> Unit,
    onRemoveSavedSong: (String) -> Unit,
    onAddToPlaylist: (TrackItem, Mood) -> Unit,
    onCreatePlaylist: (name: String, description: String, targetMood: Mood?) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveTrackFromPlaylist: (playlistId: String, trackEntryId: String) -> Unit,
    onSignOut: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(LibraryTab.PLAYLISTS) }
    var moodFilter by remember { mutableStateOf<Mood?>(null) }
    var showCreatePlaylistDialog by remember { mutableStateOf(false) }
    var activePlaylistId by remember { mutableStateOf<String?>(null) }

    val playlistsList = (playlistsState as? LibraryUiState.Success)?.data.orEmpty()
    val activePlaylistSummary = activePlaylistId?.let { id ->
        playlistsList.firstOrNull { it.playlist.id == id }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MidnightPlum.copy(alpha = 0.25f),
                        ObsidianBlack,
                        MidnightCyan.copy(alpha = 0.2f)
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .statusBarsPadding()
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                AmbientHeaderWave(
                    moodFrequency = 2.1f,
                    isPlaying = playbackState.isPlaying,
                    audioEnergy = playbackState.audioEnergy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .align(Alignment.Center)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Your Sound Library",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureWhite
                        )
                        Text(
                            text = "Saved tracks, mood playlists & average playlist mood",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                    IconButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(SurfaceCard)
                            .testTag("sign_out_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Sign out",
                            tint = MutedSilver
                        )
                    }
                }
            }

            // Segmented Tabs: Playlists vs Saved Songs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceDark)
                    .border(1.dp, OutlineSubtle, RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LibrarySegmentChip(
                    label = "Mood Playlists",
                    selected = selectedTab == LibraryTab.PLAYLISTS,
                    onClick = { selectedTab = LibraryTab.PLAYLISTS },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_playlists")
                )
                LibrarySegmentChip(
                    label = "Saved Songs",
                    selected = selectedTab == LibraryTab.SAVED_SONGS,
                    onClick = { selectedTab = LibraryTab.SAVED_SONGS },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tab_saved_songs")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "libraryTabSwitch"
            ) { tab ->
                when (tab) {
                    LibraryTab.PLAYLISTS -> {
                        PlaylistsTabContent(
                            playlistsState = playlistsState,
                            onCreateClick = { showCreatePlaylistDialog = true },
                            onOpenPlaylist = { summary -> activePlaylistId = summary.playlist.id },
                            onDeletePlaylist = onDeletePlaylist,
                            bottomContentPadding = bottomContentPadding
                        )
                    }

                    LibraryTab.SAVED_SONGS -> {
                        SavedSongsTabContent(
                            savedSongsState = savedSongsState,
                            moodFilter = moodFilter,
                            onSelectFilter = { moodFilter = it },
                            playbackState = playbackState,
                            onPlayToggle = onPlayTrack,
                            onOpenPlayer = onOpenPlayerTrack,
                            onRemoveSavedSong = onRemoveSavedSong,
                            onAddToPlaylist = onAddToPlaylist,
                            bottomContentPadding = bottomContentPadding
                        )
                    }
                }
            }
        }
    }

    if (showCreatePlaylistDialog) {
        CreateMoodPlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
            onCreate = { name, desc, targetMood ->
                onCreatePlaylist(name, desc, targetMood)
                showCreatePlaylistDialog = false
            }
        )
    }

    if (activePlaylistSummary != null) {
        PlaylistDetailSheet(
            summary = activePlaylistSummary,
            playbackState = playbackState,
            onDismiss = { activePlaylistId = null },
            onPlayTrack = { track ->
                val queue = activePlaylistSummary.tracks.map { it.toTrackItem() }
                onOpenPlayerTrack(track, queue)
            },
            onTogglePlay = { track ->
                val queue = activePlaylistSummary.tracks.map { it.toTrackItem() }
                onPlayTrack(track, queue)
            },
            onRemoveTrack = { trackEntryId ->
                onRemoveTrackFromPlaylist(activePlaylistSummary.playlist.id, trackEntryId)
            }
        )
    }
}

@Composable
private fun LibrarySegmentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = if (selected) DeepPlum else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        border = if (selected) BorderStroke(1.dp, LuminousPurple.copy(alpha = 0.7f)) else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) PureWhite else MutedSilver
            )
        }
    }
}

@Composable
private fun PlaylistsTabContent(
    playlistsState: LibraryUiState<List<PlaylistMoodSummary>>,
    onCreateClick: () -> Unit,
    onOpenPlaylist: (PlaylistMoodSummary) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    bottomContentPadding: Dp
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Button(
            onClick = onCreateClick,
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ElectricCyan,
                contentColor = ObsidianBlack
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .height(48.dp)
                .testTag("create_playlist_button")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("New Mood Playlist", style = MaterialTheme.typography.titleSmall)
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (playlistsState) {
            is LibraryUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = ElectricCyan)
                }
            }

            is LibraryUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = playlistsState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ErrorRose,
                        textAlign = TextAlign.Center
                    )
                }
            }

            is LibraryUiState.Success -> {
                val items = playlistsState.data
                if (items.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.QueueMusic,
                            contentDescription = null,
                            tint = SoftViolet,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No mood playlists yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Create a playlist anchored to a mood or add songs from Discover & Analyze to see your playlist's average mood.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 2.dp,
                            bottom = bottomContentPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items, key = { it.playlist.id }) { summary ->
                            PlaylistSummaryCard(
                                summary = summary,
                                onClick = { onOpenPlaylist(summary) },
                                onDelete = { onDeletePlaylist(summary.playlist.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistSummaryCard(
    summary: PlaylistMoodSummary,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val avgMood = summary.averageMood
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag("playlist_card_${summary.playlist.id}"),
        color = SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            1.dp,
            Brush.horizontalGradient(
                listOf(LuminousPurple.copy(alpha = 0.45f), ElectricCyan.copy(alpha = 0.45f))
            )
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(listOf(DeepPlum, DeepCyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Waves,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.playlist.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append("${summary.tracks.size} songs")
                            summary.playlist.targetMood?.let { append(" · Target: ${it.label}") }
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver
                    )
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete playlist",
                        tint = MutedSilver
                    )
                }
            }

            if (summary.playlist.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = summary.playlist.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Average Mood Banner & Distribution Bar
            Surface(
                color = SurfaceDark,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(0.8.dp, OutlineSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (summary.tracks.isEmpty()) {
                                "AVERAGE MOOD: ${avgMood?.label?.uppercase() ?: "ADD TRACKS"}"
                            } else {
                                "AVERAGE MOOD: ${avgMood?.label?.uppercase() ?: "MIXED"}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                        if (summary.tracks.isNotEmpty()) {
                            Text(
                                text = "Energy ${(summary.averageEnergy * 100).roundToInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = SoftViolet
                            )
                        }
                    }

                    if (summary.moodShares.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(CircleShape)
                        ) {
                            summary.moodShares.forEach { (mood, share) ->
                                Box(
                                    modifier = Modifier
                                        .weight(share.coerceAtLeast(0.05f))
                                        .fillMaxHeight()
                                        .background(moodColor(mood))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        val breakdown = summary.moodShares.take(3).joinToString(" · ") { (mood, share) ->
                            "${(share * 100).roundToInt()}% ${mood.label}"
                        }
                        Text(
                            text = breakdown,
                            style = MaterialTheme.typography.bodyMedium,
                            color = PureWhite.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedSongsTabContent(
    savedSongsState: LibraryUiState<List<SavedSong>>,
    moodFilter: Mood?,
    onSelectFilter: (Mood?) -> Unit,
    playbackState: PlaybackState,
    onPlayToggle: (TrackItem, List<TrackItem>) -> Unit,
    onOpenPlayer: (TrackItem, List<TrackItem>) -> Unit,
    onRemoveSavedSong: (String) -> Unit,
    onAddToPlaylist: (TrackItem, Mood) -> Unit,
    bottomContentPadding: Dp
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Mood filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                val active = moodFilter == null
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onSelectFilter(null) },
                    color = if (active) DeepCyan else SurfaceDark,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (active) ElectricCyan else OutlineSubtle)
                ) {
                    Text(
                        text = "All",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) PureWhite else MutedSilver,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
            items(Mood.entries, key = { it.id }) { mood ->
                val active = moodFilter == mood
                Surface(
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable { onSelectFilter(mood) },
                    color = if (active) DeepPlum else SurfaceDark,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, if (active) LuminousPurple else OutlineSubtle)
                ) {
                    Text(
                        text = mood.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) PureWhite else MutedSilver,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (savedSongsState) {
            is LibraryUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = LuminousPurple)
                }
            }

            is LibraryUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = savedSongsState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ErrorRose,
                        textAlign = TextAlign.Center
                    )
                }
            }

            is LibraryUiState.Success -> {
                val filtered = savedSongsState.data.filter { song ->
                    moodFilter == null || song.mood == moodFilter
                }
                if (filtered.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (moodFilter == null) "No saved songs yet" else "No saved ${moodFilter.label} songs",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Bookmark songs from Discover or Analyze to keep them synced here.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    val queue = filtered.map { it.toTrackItem() }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 2.dp,
                            bottom = bottomContentPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filtered, key = { it.id }) { song ->
                            val track = song.toTrackItem()
                            val isCurrent = playbackState.currentTrack?.id == track.id
                            val isPlaying = isCurrent && playbackState.isPlaying
                            val isBuffering = isCurrent && playbackState.isBuffering

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onOpenPlayer(track, queue) },
                                color = if (isCurrent) SurfaceElevated else SurfaceCard,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isCurrent) ElectricCyan.copy(alpha = 0.65f) else OutlineSubtle
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Brush.linearGradient(listOf(MidnightPlum, MidnightCyan))),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MusicNote,
                                            contentDescription = null,
                                            tint = SoftViolet
                                        )
                                        if (!song.artworkUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = song.artworkUrl,
                                                contentDescription = "${song.title} cover",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                        if (isCurrent) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(ObsidianBlack.copy(alpha = 0.45f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                MiniWaveBars(
                                                    isPlaying = isPlaying,
                                                    audioEnergy = playbackState.audioEnergy,
                                                    frequencyBands = playbackState.frequencyBands
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = song.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PureWhite,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = song.artist,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSilver,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(
                                            color = DeepPlum,
                                            shape = CircleShape
                                        ) {
                                            Text(
                                                text = song.mood.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MistCyan,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    IconButton(
                                        onClick = { onAddToPlaylist(track, song.mood) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                                            contentDescription = "Add to playlist",
                                            tint = SoftViolet
                                        )
                                    }

                                    IconButton(
                                        onClick = { onRemoveSavedSong(song.trackId.ifBlank { song.id }) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove saved song",
                                            tint = MutedSilver
                                        )
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .clickable { onPlayToggle(track, queue) },
                                        color = if (isCurrent) ElectricCyan else SurfaceElevated,
                                        shape = CircleShape
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isBuffering) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    color = ObsidianBlack,
                                                    strokeWidth = 2.dp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                    contentDescription = "Play preview",
                                                    tint = if (isCurrent) ObsidianBlack else PureWhite,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateMoodPlaylistDialog(
    onDismiss: () -> Unit,
    onCreate: (name: String, description: String, targetMood: Mood?) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var targetMood by remember { mutableStateOf<Mood?>(Mood.CALM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        titleContentColor = PureWhite,
        textContentColor = MutedSilver,
        title = {
            Text("Create Mood Playlist", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 80) name = it },
                    label = { Text("Playlist name") },
                    placeholder = { Text("e.g. Purple Drift") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ElectricCyan,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedLabelColor = ElectricCyan,
                        unfocusedLabelColor = MutedSilver
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { if (it.length <= 240) description = it },
                    label = { Text("Description (optional)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuminousPurple,
                        unfocusedBorderColor = OutlineSubtle,
                        focusedTextColor = PureWhite,
                        unfocusedTextColor = PureWhite,
                        focusedLabelColor = SoftViolet,
                        unfocusedLabelColor = MutedSilver
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "TARGET MOOD (OPTIONAL)",
                    style = MaterialTheme.typography.labelSmall,
                    color = SoftViolet
                )
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { targetMood = null },
                        color = if (targetMood == null) DeepCyan else SurfaceCard,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, if (targetMood == null) ElectricCyan else OutlineSubtle)
                    ) {
                        Text(
                            text = "Mixed",
                            style = MaterialTheme.typography.labelMedium,
                            color = PureWhite,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Mood.entries.forEach { mood ->
                        val active = targetMood == mood
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { targetMood = mood },
                            color = if (active) DeepPlum else SurfaceCard,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, if (active) LuminousPurple else OutlineSubtle)
                        ) {
                            Text(
                                text = mood.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) PureWhite else MutedSilver,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.trim().isNotEmpty()) onCreate(name.trim(), description.trim(), targetMood) },
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = LuminousPurple, contentColor = PureWhite)
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = MutedSilver)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlaylistDetailSheet(
    summary: PlaylistMoodSummary,
    playbackState: PlaybackState,
    onDismiss: () -> Unit,
    onPlayTrack: (TrackItem) -> Unit,
    onTogglePlay: (TrackItem) -> Unit,
    onRemoveTrack: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        contentColor = PureWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = summary.playlist.name,
                style = MaterialTheme.typography.headlineSmall,
                color = PureWhite
            )
            if (summary.playlist.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = summary.playlist.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Average Mood Summary Card
            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "AVERAGE PLAYLIST MOOD",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = summary.averageMood?.label ?: "Empty Playlist",
                                style = MaterialTheme.typography.titleLarge,
                                color = PureWhite
                            )
                        }
                        if (summary.tracks.isNotEmpty()) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Energy ${(summary.averageEnergy * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftViolet
                                )
                                Text(
                                    text = "Brightness ${(summary.averageValence * 100).roundToInt()}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistCyan
                                )
                            }
                        }
                    }

                    if (summary.moodShares.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        ) {
                            summary.moodShares.forEach { (mood, share) ->
                                Box(
                                    modifier = Modifier
                                        .weight(share.coerceAtLeast(0.05f))
                                        .fillMaxHeight()
                                        .background(moodColor(mood))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = summary.moodShares.joinToString(" · ") { (mood, share) ->
                                "${(share * 100).roundToInt()}% ${mood.label}"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (summary.tracks.isEmpty()) {
                Text(
                    text = "Add songs from Discover, Analyze, or Saved Songs to calculate this playlist's live average mood.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSilver,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 340.dp)
                ) {
                    items(summary.tracks, key = { it.id }) { entry ->
                        val track = entry.toTrackItem()
                        val isCurrent = playbackState.currentTrack?.id == track.id
                        val isPlaying = isCurrent && playbackState.isPlaying

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onPlayTrack(track) },
                            color = if (isCurrent) SurfaceElevated else SurfaceCard,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(0.8.dp, if (isCurrent) ElectricCyan else OutlineSubtle)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${entry.artist} · ${entry.mood.label}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MistCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveTrack(entry.id) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove from playlist",
                                        tint = MutedSilver
                                    )
                                }
                                IconButton(
                                    onClick = { onTogglePlay(track) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause" else "Play",
                                        tint = ElectricCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

private fun moodColor(mood: Mood): Color {
    return when (mood) {
        Mood.CALM -> ElectricCyan
        Mood.MELANCHOLIC -> SoftViolet
        Mood.ANXIOUS -> ErrorRose
        Mood.ENERGIZED -> PureWhite
        Mood.EUPHORIC -> MistCyan
        Mood.LATE_NIGHT -> LuminousPurple
    }
}
