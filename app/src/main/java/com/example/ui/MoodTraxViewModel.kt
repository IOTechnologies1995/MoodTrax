package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.MoodTraxPlayer
import com.example.audio.PlaybackState
import com.example.data.LibraryRepository
import com.example.data.MusicRepository
import com.example.data.SongMoodAnalyzer
import com.example.model.AnalyzedSearchTrack
import com.example.model.Mood
import com.example.model.PlaylistMoodSummary
import com.example.model.ResonancePreference
import com.example.model.SavedSong
import com.example.model.SongMoodAnalysis
import com.example.model.TrackItem
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "MoodTraxVM"
private const val STOP_TIMEOUT_MILLIS = 5000L

sealed interface TracksUiState {
    data object Loading : TracksUiState
    data class Success(val tracks: List<TrackItem>) : TracksUiState
    data class Error(val message: String) : TracksUiState
}

sealed interface SearchMoodUiState {
    data object Idle : SearchMoodUiState
    data object Searching : SearchMoodUiState
    data class Results(val items: List<AnalyzedSearchTrack>) : SearchMoodUiState
    data class Error(val message: String) : SearchMoodUiState
}

sealed interface LibraryUiState<out T> {
    data object Loading : LibraryUiState<Nothing>
    data class Success<T>(val data: T) : LibraryUiState<T>
    data class Error(val message: String) : LibraryUiState<Nothing>
}

data class PlaylistPickerTarget(
    val track: TrackItem,
    val mood: Mood,
    val analysis: SongMoodAnalysis?
)

data class MoodTraxUiState(
    val selectedMood: Mood = Mood.CALM,
    val selectedPreference: ResonancePreference = ResonancePreference.MATCH,
    val tracksState: TracksUiState = TracksUiState.Loading,
    val isMoodMenuExpanded: Boolean = false,
    val searchTitleQuery: String = "",
    val searchBandQuery: String = "",
    val searchState: SearchMoodUiState = SearchMoodUiState.Idle,
    val playlistPickerTarget: PlaylistPickerTarget? = null,
    val snackbarMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class MoodTraxViewModel(
    private val player: MoodTraxPlayer,
    private val musicRepository: MusicRepository,
    private val songMoodAnalyzer: SongMoodAnalyzer,
    private val libraryRepository: LibraryRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(MoodTraxUiState())
    val uiState: StateFlow<MoodTraxUiState> = _uiState.asStateFlow()

    val playbackState: StateFlow<PlaybackState> = player.playbackState

    val savedSongsState: StateFlow<LibraryUiState<List<SavedSong>>> =
        libraryRepository.observeSavedSongs(currentUserId)
            .map<List<SavedSong>, LibraryUiState<List<SavedSong>>> { LibraryUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing saved songs", rootError)
                emit(LibraryUiState.Error(rootError.message ?: "Failed to load saved songs."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = LibraryUiState.Loading
            )

    val playlistsState: StateFlow<LibraryUiState<List<PlaylistMoodSummary>>> =
        libraryRepository.observePlaylists(currentUserId)
            .flatMapLatest { playlists ->
                if (playlists.isEmpty()) {
                    flowOf(emptyList())
                } else {
                    val trackFlows = playlists.map { playlist ->
                        libraryRepository.observePlaylistTracks(currentUserId, playlist.id)
                            .map { tracks -> PlaylistMoodSummary.compute(playlist, tracks) }
                            .catch { error ->
                                if (error is CancellationException) throw error
                                Log.w(TAG, "Failed observing tracks for playlist ${playlist.id}", error)
                                emit(PlaylistMoodSummary.compute(playlist, emptyList()))
                            }
                    }
                    combine(trackFlows) { summaries -> summaries.toList() }
                }
            }
            .map<List<PlaylistMoodSummary>, LibraryUiState<List<PlaylistMoodSummary>>> {
                LibraryUiState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing playlists", rootError)
                emit(LibraryUiState.Error(rootError.message ?: "Failed to load playlists."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = LibraryUiState.Loading
            )

    private var activeQueue: List<TrackItem> = emptyList()
    private var fetchJob: Job? = null
    private var searchJob: Job? = null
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
            val result = musicRepository.getRecommendations(mood, preference)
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

    fun updateSearchTitle(query: String) {
        _uiState.update { it.copy(searchTitleQuery = query) }
    }

    fun updateSearchBand(query: String) {
        _uiState.update { it.copy(searchBandQuery = query) }
    }

    fun searchSongsAndDetectMood() {
        val title = _uiState.value.searchTitleQuery.trim()
        val band = _uiState.value.searchBandQuery.trim()
        if (title.isBlank() && band.isBlank()) {
            _uiState.update {
                it.copy(searchState = SearchMoodUiState.Error("Enter a song title, band name, or both."))
            }
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.update { it.copy(searchState = SearchMoodUiState.Searching) }
            val result = musicRepository.searchSongsByTitleAndArtist(title, band)
            val catalogTracks = result.getOrElse { emptyList() }
            val tracks = if (catalogTracks.isNotEmpty()) {
                catalogTracks
            } else {
                listOf(musicRepository.createManualTrack(title, band))
            }

            val initialItems = tracks.mapIndexed { index, track ->
                AnalyzedSearchTrack(track = track, isAnalyzing = index == 0)
            }
            _uiState.update { it.copy(searchState = SearchMoodUiState.Results(initialItems)) }
            tracks.firstOrNull()?.let { topTrack ->
                analyzeTrackMood(topTrack.id)
            }
        }
    }

    fun analyzeManualSong() {
        val title = _uiState.value.searchTitleQuery.trim()
        val band = _uiState.value.searchBandQuery.trim()
        if (title.isBlank() && band.isBlank()) {
            _uiState.update {
                it.copy(searchState = SearchMoodUiState.Error("Enter a song title, band name, or both."))
            }
            return
        }

        searchJob?.cancel()
        val manualTrack = musicRepository.createManualTrack(title, band)
        _uiState.update {
            it.copy(
                searchState = SearchMoodUiState.Results(
                    listOf(AnalyzedSearchTrack(track = manualTrack, isAnalyzing = true))
                )
            )
        }
        analyzeTrackMood(manualTrack.id)
    }

    fun analyzeTrackMood(trackId: String) {
        val currentResults = (_uiState.value.searchState as? SearchMoodUiState.Results)?.items ?: return
        val target = currentResults.firstOrNull { it.track.id == trackId } ?: return
        if (target.analysis != null) return

        viewModelScope.launch {
            updateSearchItem(trackId) { it.copy(isAnalyzing = true, analysisError = null) }
            val result = songMoodAnalyzer.analyzeSongMood(target.track)
            result.fold(
                onSuccess = { analysis ->
                    val updatedTrack = target.track.copy(moodNote = analysis.reasoning)
                    updateSearchItem(trackId) {
                        it.copy(
                            track = updatedTrack,
                            analysis = analysis,
                            isAnalyzing = false,
                            analysisError = null
                        )
                    }
                    player.updateCurrentTrackMetadata(updatedTrack)
                },
                onFailure = { error ->
                    updateSearchItem(trackId) {
                        it.copy(
                            isAnalyzing = false,
                            analysisError = error.localizedMessage ?: error.message ?: "Mood analysis failed."
                        )
                    }
                }
            )
        }
    }

    private fun updateSearchItem(
        trackId: String,
        transform: (AnalyzedSearchTrack) -> AnalyzedSearchTrack
    ) {
        _uiState.update { state ->
            val current = state.searchState as? SearchMoodUiState.Results ?: return@update state
            val updated = current.items.map { item ->
                if (item.track.id == trackId) transform(item) else item
            }
            state.copy(searchState = SearchMoodUiState.Results(updated))
        }
    }

    fun toggleSaveSong(
        track: TrackItem,
        mood: Mood,
        analysis: SongMoodAnalysis? = null
    ) {
        val currentSaved = (savedSongsState.value as? LibraryUiState.Success)?.data.orEmpty()
        val alreadySaved = currentSaved.any { it.trackId == track.id || it.id == track.id }
        viewModelScope.launch {
            if (alreadySaved) {
                val res = libraryRepository.removeSavedSong(currentUserId, track.id)
                res.fold(
                    onSuccess = { showMessage("Removed \"${track.title}\" from Saved Songs") },
                    onFailure = { e -> showMessage(e.localizedMessage ?: "Failed to remove song") }
                )
            } else {
                val res = libraryRepository.saveSong(currentUserId, track, mood, analysis)
                res.fold(
                    onSuccess = { showMessage("Saved \"${track.title}\" as ${mood.label}") },
                    onFailure = { e -> showMessage(e.localizedMessage ?: "Failed to save song") }
                )
            }
        }
    }

    fun openPlaylistPicker(track: TrackItem, mood: Mood, analysis: SongMoodAnalysis? = null) {
        _uiState.update {
            it.copy(playlistPickerTarget = PlaylistPickerTarget(track, mood, analysis))
        }
    }

    fun dismissPlaylistPicker() {
        _uiState.update { it.copy(playlistPickerTarget = null) }
    }

    fun createPlaylist(name: String, description: String, targetMood: Mood?) {
        viewModelScope.launch {
            val res = libraryRepository.createPlaylist(currentUserId, name, description, targetMood)
            res.fold(
                onSuccess = { newId ->
                    val pending = _uiState.value.playlistPickerTarget
                    if (pending != null) {
                        addTrackToPlaylist(newId, pending.track, pending.mood, pending.analysis)
                    } else {
                        showMessage("Created playlist \"$name\"")
                    }
                },
                onFailure = { e -> showMessage(e.localizedMessage ?: "Failed to create playlist") }
            )
        }
    }

    fun addTrackToPlaylist(
        playlistId: String,
        track: TrackItem,
        mood: Mood,
        analysis: SongMoodAnalysis? = null
    ) {
        viewModelScope.launch {
            val res = libraryRepository.addTrackToPlaylist(currentUserId, playlistId, track, mood, analysis)
            res.fold(
                onSuccess = {
                    _uiState.update { it.copy(playlistPickerTarget = null) }
                    showMessage("Added \"${track.title}\" to playlist")
                },
                onFailure = { e -> showMessage(e.localizedMessage ?: "Failed to add song to playlist") }
            )
        }
    }

    fun removeTrackFromPlaylist(playlistId: String, trackEntryId: String) {
        viewModelScope.launch {
            val res = libraryRepository.removeTrackFromPlaylist(currentUserId, playlistId, trackEntryId)
            res.onFailure { e -> showMessage(e.localizedMessage ?: "Failed to remove track") }
        }
    }

    fun deletePlaylist(playlistId: String) {
        viewModelScope.launch {
            val res = libraryRepository.deletePlaylist(currentUserId, playlistId)
            res.fold(
                onSuccess = { showMessage("Playlist deleted") },
                onFailure = { e -> showMessage(e.localizedMessage ?: "Failed to delete playlist") }
            )
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun playTrack(track: TrackItem, queue: List<TrackItem>? = null) {
        if (!queue.isNullOrEmpty()) {
            activeQueue = queue
        } else if (activeQueue.none { it.id == track.id }) {
            val discoverTracks = (_uiState.value.tracksState as? TracksUiState.Success)?.tracks.orEmpty()
            activeQueue = if (discoverTracks.any { it.id == track.id }) discoverTracks else listOf(track)
        }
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
        val queue = activeQueue.ifEmpty {
            (_uiState.value.tracksState as? TracksUiState.Success)?.tracks.orEmpty()
        }
        if (queue.isEmpty()) return
        val currentId = playbackState.value.currentTrack?.id
        val currentIndex = queue.indexOfFirst { it.id == currentId }
        val nextTrack = if (currentIndex == -1) queue.first() else queue[(currentIndex + 1) % queue.size]
        playTrack(nextTrack, queue)
    }

    fun skipPrevious() {
        val queue = activeQueue.ifEmpty {
            (_uiState.value.tracksState as? TracksUiState.Success)?.tracks.orEmpty()
        }
        if (queue.isEmpty()) return
        val currentId = playbackState.value.currentTrack?.id
        val currentIndex = queue.indexOfFirst { it.id == currentId }
        val prevTrack = if (currentIndex <= 0) queue.last() else queue[currentIndex - 1]
        playTrack(prevTrack, queue)
    }

    private fun enrichTrackPlatforms(track: TrackItem) {
        enrichJob?.cancel()
        enrichJob = viewModelScope.launch {
            val enriched = musicRepository.enrichPlatformsForTrack(track)
            player.updateCurrentTrackMetadata(enriched)
            _uiState.update { state ->
                val currentList = (state.tracksState as? TracksUiState.Success)?.tracks
                val updatedDiscover = currentList?.map { if (it.id == enriched.id) enriched else it }
                val updatedSearch = (state.searchState as? SearchMoodUiState.Results)?.items?.map { item ->
                    if (item.track.id == enriched.id) item.copy(track = enriched) else item
                }
                state.copy(
                    tracksState = if (updatedDiscover != null) TracksUiState.Success(updatedDiscover) else state.tracksState,
                    searchState = if (updatedSearch != null) SearchMoodUiState.Results(updatedSearch) else state.searchState
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        player.release()
    }
}
