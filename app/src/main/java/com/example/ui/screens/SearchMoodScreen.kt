package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.PlaybackState
import com.example.model.AnalyzedSearchTrack
import com.example.model.Mood
import com.example.model.SongMoodAnalysis
import com.example.model.TrackItem
import com.example.ui.SearchMoodUiState
import com.example.ui.components.AmbientHeaderWave
import com.example.ui.components.CompactPlatformStrip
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

@Composable
fun SearchMoodScreen(
    titleQuery: String,
    bandQuery: String,
    searchState: SearchMoodUiState,
    savedTrackIds: Set<String>,
    playbackState: PlaybackState,
    onTitleChange: (String) -> Unit,
    onBandChange: (String) -> Unit,
    onSearch: () -> Unit,
    onAnalyzeManualSong: () -> Unit,
    onDetectMood: (String) -> Unit,
    onTrackClick: (TrackItem, List<TrackItem>) -> Unit,
    onTrackPlayToggle: (TrackItem, List<TrackItem>) -> Unit,
    onToggleSave: (TrackItem, Mood, SongMoodAnalysis?) -> Unit,
    onAddToPlaylist: (TrackItem, Mood, SongMoodAnalysis?) -> Unit,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MidnightCyan.copy(alpha = 0.22f),
                        ObsidianBlack,
                        MidnightPlum.copy(alpha = 0.24f)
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
                    moodFrequency = 2.6f,
                    isPlaying = playbackState.isPlaying,
                    audioEnergy = playbackState.audioEnergy,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .align(Alignment.Center)
                )
                Column {
                    Text(
                        text = "Song Mood Detector",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureWhite
                    )
                    Text(
                        text = "Search any song by title & band to uncover its mood",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver
                    )
                }
            }

            // Search Inputs Card
            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        listOf(ElectricCyan.copy(alpha = 0.45f), LuminousPurple.copy(alpha = 0.45f))
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    OutlinedTextField(
                        value = titleQuery,
                        onValueChange = onTitleChange,
                        label = { Text(stringResource(R.string.search_title_hint)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = ElectricCyan
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedLabelColor = ElectricCyan,
                            unfocusedLabelColor = MutedSilver
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_song_title_input")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = bandQuery,
                        onValueChange = onBandChange,
                        label = { Text(stringResource(R.string.search_band_hint)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = SoftViolet
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = {
                            keyboardController?.hide()
                            onSearch()
                        }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuminousPurple,
                            unfocusedBorderColor = OutlineSubtle,
                            focusedTextColor = PureWhite,
                            unfocusedTextColor = PureWhite,
                            focusedLabelColor = SoftViolet,
                            unfocusedLabelColor = MutedSilver
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_band_input")
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            keyboardController?.hide()
                            onSearch()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LuminousPurple,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("search_analyze_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Search & Analyze Mood",
                            style = MaterialTheme.typography.titleSmall
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            keyboardController?.hide()
                            onAnalyzeManualSong()
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MistCyan
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("analyze_manual_song_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Analyze Entered Song Directly",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Results Area
            AnimatedContent(
                targetState = searchState,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier.weight(1f),
                label = "searchMoodState"
            ) { state ->
                when (state) {
                    is SearchMoodUiState.Idle -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = ElectricCyan.copy(alpha = 0.8f),
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Find the mood of any track",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureWhite,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Enter a song title and band name above. We'll fetch its 30s preview, streaming links, and analyze its emotional mood.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    is SearchMoodUiState.Searching -> {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = ElectricCyan)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Searching catalog & tuning mood resonance…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver
                            )
                        }
                    }

                    is SearchMoodUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodyLarge,
                                color = ErrorRose,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    is SearchMoodUiState.Results -> {
                        val allTracks = state.items.map { it.track }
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
                            items(state.items, key = { it.track.id }) { item ->
                                val isCurrent = playbackState.currentTrack?.id == item.track.id
                                val isSaved = savedTrackIds.contains(item.track.id)
                                SearchAnalyzedTrackCard(
                                    item = item,
                                    isCurrent = isCurrent,
                                    isPlaying = isCurrent && playbackState.isPlaying,
                                    isBuffering = isCurrent && playbackState.isBuffering,
                                    isSaved = isSaved,
                                    audioEnergy = playbackState.audioEnergy,
                                    frequencyBands = playbackState.frequencyBands,
                                    onDetectMood = { onDetectMood(item.track.id) },
                                    onCardClick = { onTrackClick(item.track, allTracks) },
                                    onPlayToggle = { onTrackPlayToggle(item.track, allTracks) },
                                    onToggleSave = {
                                        val resolvedMood = item.analysis?.mood ?: Mood.CALM
                                        onToggleSave(item.track, resolvedMood, item.analysis)
                                    },
                                    onAddToPlaylist = {
                                        val resolvedMood = item.analysis?.mood ?: Mood.CALM
                                        onAddToPlaylist(item.track, resolvedMood, item.analysis)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchAnalyzedTrackCard(
    item: AnalyzedSearchTrack,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isSaved: Boolean,
    audioEnergy: Float,
    frequencyBands: List<Float>,
    onDetectMood: () -> Unit,
    onCardClick: () -> Unit,
    onPlayToggle: () -> Unit,
    onToggleSave: () -> Unit,
    onAddToPlaylist: () -> Unit
) {
    val track = item.track
    val analysis = item.analysis

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onCardClick() }
            .testTag("search_result_${track.id}"),
        color = if (isCurrent) SurfaceElevated else SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (analysis != null) 1.1.dp else 0.8.dp,
            color = if (analysis != null) ElectricCyan.copy(alpha = 0.55f) else OutlineSubtle
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(MidnightPlum, MidnightCyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = SoftViolet,
                        modifier = Modifier.size(24.dp)
                    )
                    if (!track.artworkUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = track.artworkUrl,
                            contentDescription = "${track.title} album art",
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
                                audioEnergy = audioEnergy,
                                frequencyBands = frequencyBands
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${track.artist} · ${track.genre}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    CompactPlatformStrip(platforms = track.platforms)
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("search_save_${track.id}")
                ) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove saved song" else "Save song",
                        tint = if (isSaved) ElectricCyan else MutedSilver
                    )
                }

                IconButton(
                    onClick = onAddToPlaylist,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("search_playlist_${track.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                        contentDescription = "Add to playlist",
                        tint = SoftViolet
                    )
                }

                if (!track.previewUrl.isNullOrBlank()) {
                    Surface(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { onPlayToggle() },
                        color = if (isCurrent) ElectricCyan else SurfaceElevated,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = ObsidianBlack,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play preview",
                                    tint = if (isCurrent) ObsidianBlack else PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // AI Mood Classification Block
            when {
                item.isAnalyzing -> {
                    Surface(
                        color = SurfaceDark,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(0.8.dp, OutlineSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = LuminousPurple,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = "Analyzing song mood with AI…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistCyan
                            )
                        }
                    }
                }

                analysis != null -> {
                    Surface(
                        color = SurfaceDark,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            Brush.horizontalGradient(
                                listOf(LuminousPurple.copy(alpha = 0.55f), ElectricCyan.copy(alpha = 0.55f))
                            )
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = DeepPlum,
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, LuminousPurple)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = ElectricCyan,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Mood: ${analysis.mood.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = PureWhite
                                        )
                                    }
                                }
                                Text(
                                    text = "${(analysis.confidence * 100).roundToInt()}% confidence",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MistCyan
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = analysis.reasoning,
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureWhite.copy(alpha = 0.9f)
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                MoodMetricBar(
                                    label = "Energy",
                                    value = analysis.energyScore,
                                    color = LuminousPurple,
                                    modifier = Modifier.weight(1f)
                                )
                                MoodMetricBar(
                                    label = "Brightness",
                                    value = analysis.valenceScore,
                                    color = ElectricCyan,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                else -> {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (!item.analysisError.isNullOrBlank()) {
                            Text(
                                text = item.analysisError,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ErrorRose,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = onDetectMood,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MistCyan
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("detect_mood_btn_${track.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.detect_mood),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodMetricBar(
    label: String,
    value: Float,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MutedSilver)
            Text(
                text = "${(value * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { value.coerceIn(0f, 1f) },
            color = color,
            trackColor = DeepCyan.copy(alpha = 0.35f),
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape)
        )
    }
}
