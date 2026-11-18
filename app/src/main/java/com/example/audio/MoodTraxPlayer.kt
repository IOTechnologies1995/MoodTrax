package com.example.audio

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.audio.TeeAudioProcessor
import com.example.model.TrackItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PlaybackState(
    val currentTrack: TrackItem? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 30_000L,
    val audioEnergy: Float = 0f,
    val frequencyBands: List<Float> = List(AudioSpectrumSnapshot.BAND_COUNT) { 0f },
    val errorMessage: String? = null
)

@OptIn(UnstableApi::class)
class MoodTraxPlayer(context: Context) {

    private val appContext = context.applicationContext
    private val spectrumProcessor = AudioSpectrumProcessor()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var progressJob: Job? = null

    private val _playbackState = MutableStateFlow(PlaybackState())
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val exoPlayer: ExoPlayer

    init {
        val teeProcessor = TeeAudioProcessor(spectrumProcessor)
        val renderersFactory = object : DefaultRenderersFactory(appContext) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink {
                return DefaultAudioSink.Builder(context)
                    .setAudioProcessors(arrayOf(teeProcessor))
                    .setEnableFloatOutput(enableFloatOutput)
                    .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                    .build()
            }
        }

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        exoPlayer = ExoPlayer.Builder(appContext, renderersFactory)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playbackState.update { it.copy(isPlaying = isPlaying) }
                if (!isPlaying) {
                    spectrumProcessor.reset()
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                val buffering = playbackState == Player.STATE_BUFFERING
                val duration = exoPlayer.duration.takeIf { it > 0 } ?: 30_000L
                _playbackState.update {
                    it.copy(
                        isBuffering = buffering,
                        durationMs = duration,
                        errorMessage = null
                    )
                }
                if (playbackState == Player.STATE_ENDED) {
                    exoPlayer.seekTo(0L)
                    exoPlayer.pause()
                    spectrumProcessor.reset()
                    _playbackState.update { it.copy(positionMs = 0L, isPlaying = false) }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                spectrumProcessor.reset()
                _playbackState.update {
                    it.copy(
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Preview unavailable right now. Try another track."
                    )
                }
            }
        })

        // Collect real-time PCM audio spectrum snapshot
        scope.launch {
            spectrumProcessor.spectrum.collect { snapshot ->
                val active = _playbackState.value.isPlaying
                _playbackState.update {
                    it.copy(
                        audioEnergy = if (active) snapshot.energy else 0f,
                        frequencyBands = if (active) snapshot.bands else List(AudioSpectrumSnapshot.BAND_COUNT) { 0f }
                    )
                }
            }
        }

        // Poll smooth playback progress at ~30fps while playing
        progressJob = scope.launch {
            while (isActive) {
                if (exoPlayer.isPlaying) {
                    val dur = exoPlayer.duration.takeIf { it > 0 } ?: _playbackState.value.durationMs
                    _playbackState.update {
                        it.copy(
                            positionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                            durationMs = dur
                        )
                    }
                }
                delay(33L)
            }
        }
    }

    fun playTrack(track: TrackItem) {
        val url = track.previewUrl
        if (url.isNullOrBlank()) {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
            spectrumProcessor.reset()
            _playbackState.update {
                it.copy(
                    currentTrack = track,
                    isPlaying = false,
                    isBuffering = false,
                    positionMs = 0L,
                    errorMessage = "No 30s audio preview provided for this track."
                )
            }
            return
        }

        val current = _playbackState.value.currentTrack
        if (current?.id == track.id && exoPlayer.mediaItemCount > 0) {
            togglePlayPause()
            return
        }

        spectrumProcessor.reset()
        _playbackState.update {
            it.copy(
                currentTrack = track,
                isBuffering = true,
                positionMs = 0L,
                durationMs = 30_000L,
                errorMessage = null
            )
        }
        exoPlayer.setMediaItem(MediaItem.fromUri(url))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun updateCurrentTrackMetadata(updatedTrack: TrackItem) {
        if (_playbackState.value.currentTrack?.id == updatedTrack.id) {
            _playbackState.update { it.copy(currentTrack = updatedTrack) }
        }
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                exoPlayer.seekTo(0L)
            }
            exoPlayer.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _playbackState.value.durationMs)
        exoPlayer.seekTo(clamped)
        _playbackState.update { it.copy(positionMs = clamped) }
    }

    fun release() {
        progressJob?.cancel()
        scope.cancel()
        exoPlayer.release()
    }
}
