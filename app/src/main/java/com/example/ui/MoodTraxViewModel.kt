package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MoodTraxPlayer
import com.example.audio.PlaybackState
import com.example.data.MusicRepository
import com.example.model.Mood
import com.example.model.ResonancePreference
import com.example.model.TrackItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TracksUiState {
    data object Loading : TracksUiState
    data class Success(val tracks: List<TrackItem>) : TracksUiState
    data class Error(val message: String) : TracksUiState
}

data class MoodTraxUiState(
    val selectedMood: Mood = Mood.CALM,
    val selectedPreference: ResonancePreference = ResonancePreference.MATCH,
    val tracksState: TracksUiState = TracksUiState.Loading,
    val isMoodMenuExpanded: Boolean = false
)

class MoodTraxViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MusicRepository()
    private val player = MoodTraxPlayer(application)

    private val _uiState = MutableStateFlow(MoodTraxUiState())
    val uiState: StateFlow<MoodTraxUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = player.playbackState

    private var fetchJob: Job? = null
    private var enrichJob: Job? = null

    init {
        loadRecommendations(Mood.CALM, ResonancePreference.MATCH)
    }

    fun toggleMoodMenu(expanded: Boolean) {
        _uiState.update { it.copy(isMoodMenuExpanded = expanded) }
    }

    fun selectMood(mood: Mood) {
        val current = _uiState.value
        _uiState.update { it.copy(selectedMood = mood, isMoodMenuExpanded = false) }
        if (current.selectedMood != mood || current.tracksState !is TracksUiState.Success) {
            loadRecommendations(mood, current.selectedPreference)
        }
    }

    fun selectPreference(preference: ResonancePreference) {
        val current = _uiState.value
        if (current.selectedPreference == preference && current.tracksState is TracksUiState.Success) {
            return
        }
        _uiState.update { it.copy(selectedPreference = preference) }
        loadRecommendations(current.selectedMood, preference)
    }

    fun retryLoad() {
        val current = _uiState.value
        loadRecommendations(current.selectedMood, current.selectedPreference)
    }

    private fun loadRecommendations(mood: Mood, preference: ResonancePreference) {
        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            _uiState.update { it.copy(tracksState = TracksUiState.Loading) }
            val result = repository.getRecommendations(mood, preference)
            result.fold(
                onSuccess = { tracks ->
                    _uiState.update { it.copy(tracksState = TracksUiState.Success(tracks)) }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            tracksState = TracksUiState.Error(
                                error.message ?: "Unable to tune into recommendations right now."
                            )
                        )
                    }
                }
            )
        }
    }

    fun playTrack(track: TrackItem) {
        player.playTrack(track)
        if (!track.isPlatformEnriched) {
            enrichTrackPlatforms(track)
        }
    }

    fun togglePlayPause() {
        player.togglePlayPause()
    }

    fun seekTo(positionMs: Long) {
        player.seekTo(positionMs)
    }

    fun skipNext() {
        val tracks = (_uiState.value.tracksState as? TracksUiState.Success)?.tracks ?: return
        if (tracks.isEmpty()) return
        val currentId = playbackState.value.currentTrack?.id
        val currentIndex = tracks.indexOfFirst { it.id == currentId }
        val nextTrack = if (currentIndex == -1) tracks.first() else tracks[(currentIndex + 1) % tracks.size]
        playTrack(nextTrack)
    }

    fun skipPrevious() {
        val tracks = (_uiState.value.tracksState as? TracksUiState.Success)?.tracks ?: return
        if (tracks.isEmpty()) return
        val currentId = playbackState.value.currentTrack?.id
        val currentIndex = tracks.indexOfFirst { it.id == currentId }
        val prevTrack = if (currentIndex <= 0) tracks.last() else tracks[currentIndex - 1]
        playTrack(prevTrack)
    }

    private fun enrichTrackPlatforms(track: TrackItem) {
        enrichJob?.cancel()
        enrichJob = viewModelScope.launch {
            val enriched = repository.enrichPlatformsForTrack(track)
            player.updateCurrentTrackMetadata(enriched)
            _uiState.update { state ->
                val currentList = (state.tracksState as? TracksUiState.Success)?.tracks
                if (currentList != null) {
                    val updatedList = currentList.map { if (it.id == enriched.id) enriched else it }
                    state.copy(tracksState = TracksUiState.Success(updatedList))
                } else {
                    state
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}
