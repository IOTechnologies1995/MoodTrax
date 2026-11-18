package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.net.URLEncoder
import kotlin.math.pow
import kotlin.math.sqrt

enum class Mood(
    val id: String,
    val label: String,
    val tagline: String,
    val matchDescription: String,
    val counterDescription: String,
    val waveFrequency: Float,
    val energyLevel: Float,
    val valenceLevel: Float
) {
    CALM(
        id = "calm",
        label = "Calm",
        tagline = "Still waters & quiet focus",
        matchDescription = "Ambient textures and gentle acoustics to preserve your stillness.",
        counterDescription = "Kinetic beats and bright rhythms to awaken your momentum.",
        waveFrequency = 1.6f,
        energyLevel = 0.25f,
        valenceLevel = 0.65f
    ),
    MELANCHOLIC(
        id = "melancholic",
        label = "Melancholic",
        tagline = "Rain-lit windows & soft ache",
        matchDescription = "Reflective melodies that sit beside you in the quiet.",
        counterDescription = "Luminous grooves and warm hooks to lift the clouds.",
        waveFrequency = 2.0f,
        energyLevel = 0.30f,
        valenceLevel = 0.22f
    ),
    ANXIOUS(
        id = "anxious",
        label = "Anxious",
        tagline = "Racing thoughts & static",
        matchDescription = "Driving pulses and tense synths that channel restless energy.",
        counterDescription = "Slow-breathing harmonics designed to settle your nervous system.",
        waveFrequency = 3.4f,
        energyLevel = 0.74f,
        valenceLevel = 0.24f
    ),
    ENERGIZED(
        id = "energized",
        label = "Energized",
        tagline = "Electric pulse & motion",
        matchDescription = "High-voltage anthems that amplify your forward drive.",
        counterDescription = "Hypnotic downtempo layers to cool the engine down.",
        waveFrequency = 3.8f,
        energyLevel = 0.88f,
        valenceLevel = 0.72f
    ),
    EUPHORIC(
        id = "euphoric",
        label = "Euphoric",
        tagline = "Weightless glow & open skies",
        matchDescription = "Soaring dream-pop and radiant melodies to ride the high.",
        counterDescription = "Grounded noir jazz and minimal indie to anchor the moment.",
        waveFrequency = 2.9f,
        energyLevel = 0.82f,
        valenceLevel = 0.92f
    ),
    LATE_NIGHT(
        id = "late_night",
        label = "Late Night",
        tagline = "Neon shadows & midnight drift",
        matchDescription = "Velvet R&B, vapor synths, and nocturnal lo-fi after dark.",
        counterDescription = "Crisp morning folk and sunlit chords to clear the haze.",
        waveFrequency = 2.3f,
        energyLevel = 0.45f,
        valenceLevel = 0.42f
    );

    companion object {
        fun fromId(raw: String?): Mood {
            return entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: CALM
        }

        fun nearestMood(energy: Float, valence: Float): Mood {
            return entries.minByOrNull { mood ->
                val dE = (mood.energyLevel - energy).toDouble()
                val dV = (mood.valenceLevel - valence).toDouble()
                sqrt(dE.pow(2.0) + dV.pow(2.0))
            } ?: CALM
        }
    }
}

enum class ResonancePreference(
    val label: String,
    val shortAction: String
) {
    MATCH(
        label = "Fit My Mood",
        shortAction = "Resonate"
    ),
    COUNTER(
        label = "Fight My Mood",
        shortAction = "Rebalance"
    )
}

enum class StreamingPlatform(
    val displayName: String,
    val shortBadge: String,
    val odesliKey: String
) {
    SPOTIFY("Spotify", "Spotify", "spotify"),
    APPLE_MUSIC("Apple Music", "Apple Music", "appleMusic"),
    YOUTUBE_MUSIC("YouTube Music", "YT Music", "youtubeMusic"),
    DEEZER("Deezer", "Deezer", "deezer"),
    TIDAL("Tidal", "Tidal", "tidal"),
    SOUNDCLOUD("SoundCloud", "SoundCloud", "soundcloud")
}

data class PlatformLink(
    val platform: StreamingPlatform,
    val url: String,
    val isDirectVerified: Boolean
)

data class TrackItem(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: String,
    val artworkUrl: String?,
    val previewUrl: String?,
    val appleMusicUrl: String?,
    val durationMillis: Long,
    val moodNote: String,
    val platforms: List<PlatformLink>,
    val isPlatformEnriched: Boolean = false
)

data class SongMoodAnalysis(
    val mood: Mood,
    val confidence: Float,
    val energyScore: Float,
    val valenceScore: Float,
    val reasoning: String
)

data class AnalyzedSearchTrack(
    val track: TrackItem,
    val analysis: SongMoodAnalysis? = null,
    val isAnalyzing: Boolean = false,
    val analysisError: String? = null
)

@Keep
@IgnoreExtraProperties
data class SavedSong(
    @DocumentId val id: String = "",
    val userId: String = "",
    val trackId: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val genre: String = "",
    val artworkUrl: String? = null,
    val previewUrl: String? = null,
    val appleMusicUrl: String? = null,
    val durationMillis: Long = 0L,
    val moodId: String = Mood.CALM.id,
    val moodConfidence: Double = 0.85,
    val moodNote: String = "",
    val energyScore: Double = 0.5,
    val valenceScore: Double = 0.5,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val mood: Mood get() = Mood.fromId(moodId)

    fun toTrackItem(): TrackItem {
        return TrackItem(
            id = trackId.ifBlank { id },
            title = title,
            artist = artist,
            album = album,
            genre = genre,
            artworkUrl = artworkUrl,
            previewUrl = previewUrl,
            appleMusicUrl = appleMusicUrl,
            durationMillis = durationMillis,
            moodNote = moodNote,
            platforms = buildSearchPlatforms(title, artist, appleMusicUrl)
        )
    }
}

@Keep
@IgnoreExtraProperties
data class MoodPlaylist(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val targetMoodId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val targetMood: Mood? get() = targetMoodId?.let { raw ->
        Mood.entries.firstOrNull { it.id == raw }
    }
}

@Keep
@IgnoreExtraProperties
data class PlaylistTrackEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playlistId: String = "",
    val trackId: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val genre: String = "",
    val artworkUrl: String? = null,
    val previewUrl: String? = null,
    val appleMusicUrl: String? = null,
    val durationMillis: Long = 0L,
    val moodId: String = Mood.CALM.id,
    val moodNote: String = "",
    val energyScore: Double = 0.5,
    val valenceScore: Double = 0.5,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val mood: Mood get() = Mood.fromId(moodId)

    fun toTrackItem(): TrackItem {
        return TrackItem(
            id = trackId.ifBlank { id },
            title = title,
            artist = artist,
            album = album,
            genre = genre,
            artworkUrl = artworkUrl,
            previewUrl = previewUrl,
            appleMusicUrl = appleMusicUrl,
            durationMillis = durationMillis,
            moodNote = moodNote,
            platforms = buildSearchPlatforms(title, artist, appleMusicUrl)
        )
    }
}

data class PlaylistMoodSummary(
    val playlist: MoodPlaylist,
    val tracks: List<PlaylistTrackEntry>,
    val averageMood: Mood?,
    val averageEnergy: Float,
    val averageValence: Float,
    val moodShares: List<Pair<Mood, Float>>
) {
    companion object {
        fun compute(playlist: MoodPlaylist, tracks: List<PlaylistTrackEntry>): PlaylistMoodSummary {
            if (tracks.isEmpty()) {
                return PlaylistMoodSummary(
                    playlist = playlist,
                    tracks = emptyList(),
                    averageMood = playlist.targetMood,
                    averageEnergy = playlist.targetMood?.energyLevel ?: 0.5f,
                    averageValence = playlist.targetMood?.valenceLevel ?: 0.5f,
                    moodShares = emptyList()
                )
            }
            val avgEnergy = tracks.map { it.energyScore.toFloat() }.average().toFloat().coerceIn(0f, 1f)
            val avgValence = tracks.map { it.valenceScore.toFloat() }.average().toFloat().coerceIn(0f, 1f)
            val counts = tracks.groupingBy { it.mood }.eachCount()
            val total = tracks.size.toFloat()
            val shares = counts.entries
                .sortedByDescending { it.value }
                .map { it.key to (it.value / total) }
            val topMood = shares.firstOrNull()?.first
            val topShare = shares.firstOrNull()?.second ?: 0f
            // If one mood clearly leads (>50%), or else use nearest (energy, valence) centroid for true blended average
            val avgMood = if (topMood != null && topShare > 0.5f) {
                topMood
            } else {
                Mood.nearestMood(avgEnergy, avgValence)
            }
            return PlaylistMoodSummary(
                playlist = playlist,
                tracks = tracks,
                averageMood = avgMood,
                averageEnergy = avgEnergy,
                averageValence = avgValence,
                moodShares = shares
            )
        }
    }
}

fun buildSearchPlatforms(
    title: String,
    artist: String,
    appleMusicUrl: String?
): List<PlatformLink> {
    val query = runCatching { URLEncoder.encode("$title $artist", "UTF-8") }.getOrDefault(title)
    return buildList {
        if (!appleMusicUrl.isNullOrBlank()) {
            add(PlatformLink(StreamingPlatform.APPLE_MUSIC, appleMusicUrl, isDirectVerified = true))
        } else {
            add(PlatformLink(StreamingPlatform.APPLE_MUSIC, "https://music.apple.com/us/search?term=$query", isDirectVerified = false))
        }
        add(PlatformLink(StreamingPlatform.SPOTIFY, "https://open.spotify.com/search/$query", isDirectVerified = false))
        add(PlatformLink(StreamingPlatform.YOUTUBE_MUSIC, "https://music.youtube.com/search?q=$query", isDirectVerified = false))
        add(PlatformLink(StreamingPlatform.DEEZER, "https://www.deezer.com/search/$query", isDirectVerified = false))
        add(PlatformLink(StreamingPlatform.SOUNDCLOUD, "https://soundcloud.com/search?q=$query", isDirectVerified = false))
    }
}
