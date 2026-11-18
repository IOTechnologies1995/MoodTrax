package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.PlaybackState
import com.example.model.Mood
import com.example.model.ResonancePreference
import com.example.model.TrackItem
import com.example.ui.MoodTraxUiState
import com.example.ui.TracksUiState
import com.example.ui.components.AmbientHeaderWave
import com.example.ui.components.CompactPlatformStrip
import com.example.ui.components.MiniWaveBars
import com.example.ui.theme.DeepCyan
import com.example.ui.theme.DeepPlum
import com.example.ui.theme.DimSlate
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.LuminousPurple
import com.example.ui.theme.MidnightCyan
import com.example.ui.theme.MidnightPlum
import com.example.ui.theme.MistCyan
import com.example.ui.theme.MutedSilver
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.OutlineGlow
import com.example.ui.theme.OutlineSubtle
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftViolet
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated

@Composable
fun MoodStudioScreen(
    uiState: MoodTraxUiState,
    playbackState: PlaybackState,
    onToggleMoodMenu: (Boolean) -> Unit,
    onSelectMood: (Mood) -> Unit,
    onSelectPreference: (ResonancePreference) -> Unit,
    onTrackClick: (TrackItem) -> Unit,
    onTrackPlayToggle: (TrackItem) -> Unit,
    onMiniPlayerClick: () -> Unit,
    onMiniPlayerTogglePlay: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ObsidianBlack,
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MidnightPlum.copy(alpha = 0.28f),
                            ObsidianBlack,
                            MidnightCyan.copy(alpha = 0.16f)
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
                // Header + subtle reactive ambient wave
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    AmbientHeaderWave(
                        moodFrequency = uiState.selectedMood.waveFrequency,
                        isPlaying = playbackState.isPlaying,
                        audioEnergy = playbackState.audioEnergy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .align(Alignment.Center)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.displaySmall,
                                color = PureWhite
                            )
                            Text(
                                text = stringResource(R.string.tagline),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSilver
                            )
                        }
                        Surface(
                            color = SurfaceCard.copy(alpha = 0.85f),
                            shape = CircleShape,
                            border = BorderStroke(
                                1.dp,
                                if (playbackState.isPlaying) ElectricCyan.copy(alpha = 0.6f) else OutlineSubtle
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Waves,
                                    contentDescription = null,
                                    tint = if (playbackState.isPlaying) ElectricCyan else SoftViolet,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (playbackState.isPlaying) "LIVE WAVE" else uiState.selectedMood.label.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (playbackState.isPlaying) MistCyan else PureWhite
                                )
                            }
                        }
                    }
                }

                // Primary Menu: Current Mood Selector + Quick Pills
                MoodPrimaryMenuSection(
                    selectedMood = uiState.selectedMood,
                    isExpanded = uiState.isMoodMenuExpanded,
                    onToggleMenu = onToggleMoodMenu,
                    onSelectMood = onSelectMood
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Secondary Menu: Fit Mood vs. Fight Mood
                PreferenceSecondaryMenuSection(
                    selectedMood = uiState.selectedMood,
                    selectedPreference = uiState.selectedPreference,
                    onSelectPreference = onSelectPreference
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Track Recommendations List
                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = Triple(uiState.selectedMood, uiState.selectedPreference, uiState.tracksState),
                        transitionSpec = {
                            (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 16 })
                                .togetherWith(fadeOut(tween(180)))
                        },
                        label = "tracksCrossfade"
                    ) { (_, _, state) ->
                        when (state) {
                            is TracksUiState.Loading -> {
                                LoadingTracksPlaceholder(mood = uiState.selectedMood)
                            }
                            is TracksUiState.Error -> {
                                ErrorTracksState(
                                    message = state.message,
                                    onRetry = onRetry
                                )
                            }
                            is TracksUiState.Success -> {
                                val bottomInset = if (playbackState.currentTrack != null) 104.dp else 24.dp
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    contentPadding = PaddingValues(
                                        start = 20.dp,
                                        end = 20.dp,
                                        top = 4.dp,
                                        bottom = bottomInset
                                    ),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(
                                        items = state.tracks,
                                        key = { it.id }
                                    ) { track ->
                                        val isCurrent = playbackState.currentTrack?.id == track.id
                                        val isPlayingThis = isCurrent && playbackState.isPlaying
                                        val isBufferingThis = isCurrent && playbackState.isBuffering
                                        TrackRecommendationCard(
                                            track = track,
                                            isSelected = isCurrent,
                                            isPlaying = isPlayingThis,
                                            isBuffering = isBufferingThis,
                                            audioEnergy = playbackState.audioEnergy,
                                            frequencyBands = playbackState.frequencyBands,
                                            preference = uiState.selectedPreference,
                                            onCardClick = { onTrackClick(track) },
                                            onPlayButtonClick = { onTrackPlayToggle(track) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Floating Mini-Player Bar
                    this@Column.AnimatedVisibility(
                        visible = playbackState.currentTrack != null,
                        enter = slideInVertically(
                            initialOffsetY = { it },
                            animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.85f)
                        ) + fadeIn(tween(220)),
                        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(tween(180)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        playbackState.currentTrack?.let { current ->
                            MiniPlayerBar(
                                track = current,
                                isPlaying = playbackState.isPlaying,
                                isBuffering = playbackState.isBuffering,
                                audioEnergy = playbackState.audioEnergy,
                                frequencyBands = playbackState.frequencyBands,
                                onOpenPlayer = onMiniPlayerClick,
                                onTogglePlayPause = onMiniPlayerTogglePlay
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoodPrimaryMenuSection(
    selectedMood: Mood,
    isExpanded: Boolean,
    onToggleMenu: (Boolean) -> Unit,
    onSelectMood: (Mood) -> Unit
) {
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "moodChevronRotation"
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.mood_menu_label).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = SoftViolet
            )
            Text(
                text = selectedMood.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = MutedSilver,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Interactive Primary Dropdown Menu Anchor
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onToggleMenu(!isExpanded) }
                    .testTag("mood_menu_button"),
                color = SurfaceCard,
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        listOf(LuminousPurple.copy(alpha = 0.65f), ElectricCyan.copy(alpha = 0.55f))
                    )
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(DeepPlum, DeepCyan)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedMood.label,
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite
                        )
                        Text(
                            text = "Tap to choose your mood from menu",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Open mood menu",
                        tint = PureWhite,
                        modifier = Modifier
                            .size(24.dp)
                            .rotate(chevronRotation)
                    )
                }
            }

            DropdownMenu(
                expanded = isExpanded,
                onDismissRequest = { onToggleMenu(false) },
                modifier = Modifier
                    .background(SurfaceDark)
                    .border(1.dp, OutlineGlow, RoundedCornerShape(16.dp))
                    .widthIn(min = 260.dp)
            ) {
                Mood.entries.forEach { mood ->
                    val isSelected = mood == selectedMood
                    DropdownMenuItem(
                        modifier = Modifier.testTag("mood_menu_item_${mood.id}"),
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) ElectricCyan else LuminousPurple.copy(alpha = 0.5f))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = mood.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isSelected) ElectricCyan else PureWhite
                                    )
                                    Text(
                                        text = mood.tagline,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MutedSilver
                                    )
                                }
                            }
                        },
                        trailingIcon = {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        },
                        onClick = { onSelectMood(mood) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick-access Mood Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(Mood.entries, key = { it.id }) { mood ->
                val isSelected = mood == selectedMood
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelectMood(mood) }
                        .testTag("mood_chip_${mood.id}"),
                    color = if (isSelected) DeepPlum.copy(alpha = 0.85f) else SurfaceDark,
                    shape = CircleShape,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isSelected) LuminousPurple else OutlineSubtle
                    )
                ) {
                    Text(
                        text = mood.label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) PureWhite else MutedSilver,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PreferenceSecondaryMenuSection(
    selectedMood: Mood,
    selectedPreference: ResonancePreference,
    onSelectPreference: (ResonancePreference) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Text(
            text = stringResource(R.string.preference_menu_label).uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = ElectricCyan
        )
        Spacer(modifier = Modifier.height(8.dp))

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceDark)
                .border(1.dp, OutlineSubtle, RoundedCornerShape(16.dp))
                .padding(4.dp)
        ) {
            val segmentWidth = maxWidth / 2f
            val indicatorOffset by animateDpAsState(
                targetValue = if (selectedPreference == ResonancePreference.MATCH) 0.dp else segmentWidth,
                animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.8f),
                label = "preferenceIndicator"
            )

            // Sliding Gradient Indicator
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segmentWidth)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            if (selectedPreference == ResonancePreference.MATCH) {
                                listOf(DeepPlum, MidnightCyan)
                            } else {
                                listOf(DeepCyan, DeepPlum)
                            }
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = if (selectedPreference == ResonancePreference.MATCH) {
                            LuminousPurple.copy(alpha = 0.7f)
                        } else {
                            ElectricCyan.copy(alpha = 0.7f)
                        },
                        shape = RoundedCornerShape(12.dp)
                    )
            )

            Row(modifier = Modifier.fillMaxSize()) {
                PreferenceSegmentButton(
                    title = stringResource(R.string.preference_match),
                    icon = Icons.Rounded.AutoAwesome,
                    isSelected = selectedPreference == ResonancePreference.MATCH,
                    accent = SoftViolet,
                    testTag = "pref_match_button",
                    onClick = { onSelectPreference(ResonancePreference.MATCH) },
                    modifier = Modifier.weight(1f)
                )
                PreferenceSegmentButton(
                    title = stringResource(R.string.preference_counter),
                    icon = Icons.Rounded.Bolt,
                    isSelected = selectedPreference == ResonancePreference.COUNTER,
                    accent = ElectricCyan,
                    testTag = "pref_counter_button",
                    onClick = { onSelectPreference(ResonancePreference.COUNTER) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val description = if (selectedPreference == ResonancePreference.MATCH) {
            selectedMood.matchDescription
        } else {
            selectedMood.counterDescription
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSilver,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PreferenceSegmentButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .testTag(testTag),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isSelected) accent else MutedSilver,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = if (isSelected) PureWhite else MutedSilver
        )
    }
}

@Composable
private fun TrackRecommendationCard(
    track: TrackItem,
    isSelected: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    audioEnergy: Float,
    frequencyBands: List<Float>,
    preference: ResonancePreference,
    onCardClick: () -> Unit,
    onPlayButtonClick: () -> Unit
) {
    val activeAccent = if (preference == ResonancePreference.MATCH) LuminousPurple else ElectricCyan

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onCardClick() }
            .testTag("track_card_${track.id}"),
        color = if (isSelected) SurfaceElevated else SurfaceCard,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(
            width = if (isSelected) 1.2.dp else 0.8.dp,
            color = if (isSelected) activeAccent.copy(alpha = 0.75f) else OutlineSubtle
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Artwork with soft obsidian fallback
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.linearGradient(listOf(MidnightPlum, MidnightCyan))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = SoftViolet.copy(alpha = 0.7f),
                    modifier = Modifier.size(26.dp)
                )
                if (!track.artworkUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = track.artworkUrl,
                        contentDescription = "${track.title} album art",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (isSelected) {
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

            Spacer(modifier = Modifier.width(14.dp))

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
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = track.moodNote,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSelected) MistCyan else DimSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                CompactPlatformStrip(platforms = track.platforms)
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Preview Play/Pause button (>= 48dp touch target)
            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable { onPlayButtonClick() }
                    .testTag("track_play_button_${track.id}"),
                color = if (isSelected) activeAccent else SurfaceElevated,
                shape = CircleShape,
                border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.5f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    when {
                        isBuffering -> {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = PureWhite,
                                strokeWidth = 2.dp
                            )
                        }
                        isPlaying -> {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = "Pause preview",
                                tint = ObsidianBlack,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        else -> {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play preview",
                                tint = PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPlayerBar(
    track: TrackItem,
    isPlaying: Boolean,
    isBuffering: Boolean,
    audioEnergy: Float,
    frequencyBands: List<Float>,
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
                isPlaying = isPlaying,
                audioEnergy = audioEnergy,
                frequencyBands = frequencyBands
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
                if (isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = ElectricCyan,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = PureWhite
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadingTracksPlaceholder(mood: Mood) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        AmbientHeaderWave(
            moodFrequency = mood.waveFrequency,
            isPlaying = true,
            audioEnergy = 0.55f,
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(68.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.loading_tracks),
            style = MaterialTheme.typography.titleMedium,
            color = PureWhite
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Fetching live 30s previews & platform links",
            style = MaterialTheme.typography.bodyMedium,
            color = MutedSilver
        )
    }
}

@Composable
private fun ErrorTracksState(
    message: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.GraphicEq,
            contentDescription = null,
            tint = SoftViolet,
            modifier = Modifier.size(44.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = PureWhite
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = LuminousPurple,
                contentColor = PureWhite
            ),
            modifier = Modifier.testTag("retry_tracks_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = stringResource(R.string.retry_label))
        }
    }
}
