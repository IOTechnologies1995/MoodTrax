package com.example.model

enum class Mood(
    val id: String,
    val label: String,
    val tagline: String,
    val matchDescription: String,
    val counterDescription: String,
    val waveFrequency: Float,
    val energyLevel: Float
) {
    CALM(
        id = "calm",
        label = "Calm",
        tagline = "Still waters & quiet focus",
        matchDescription = "Ambient textures and gentle acoustics to preserve your stillness.",
        counterDescription = "Kinetic beats and bright rhythms to awaken your momentum.",
        waveFrequency = 1.6f,
        energyLevel = 0.28f
    ),
    MELANCHOLIC(
        id = "melancholic",
        label = "Melancholic",
        tagline = "Rain-lit windows & soft ache",
        matchDescription = "Reflective melodies that sit beside you in the quiet.",
        counterDescription = "Luminous grooves and warm hooks to lift the clouds.",
        waveFrequency = 2.0f,
        energyLevel = 0.38f
    ),
    ANXIOUS(
        id = "anxious",
        label = "Anxious",
        tagline = "Racing thoughts & static",
        matchDescription = "Driving pulses and tense synths that channel restless energy.",
        counterDescription = "Slow-breathing harmonics designed to settle your nervous system.",
        waveFrequency = 3.4f,
        energyLevel = 0.72f
    ),
    ENERGIZED(
        id = "energized",
        label = "Energized",
        tagline = "Electric pulse & motion",
        matchDescription = "High-voltage anthems that amplify your forward drive.",
        counterDescription = "Hypnotic downtempo layers to cool the engine down.",
        waveFrequency = 3.8f,
        energyLevel = 0.85f
    ),
    EUPHORIC(
        id = "euphoric",
        label = "Euphoric",
        tagline = "Weightless glow & open skies",
        matchDescription = "Soaring dream-pop and radiant melodies to ride the high.",
        counterDescription = "Grounded noir jazz and minimal indie to anchor the moment.",
        waveFrequency = 2.9f,
        energyLevel = 0.76f
    ),
    LATE_NIGHT(
        id = "late_night",
        label = "Late Night",
        tagline = "Neon shadows & midnight drift",
        matchDescription = "Velvet R&B, vapor synths, and nocturnal lo-fi after dark.",
        counterDescription = "Crisp morning folk and sunlit chords to clear the haze.",
        waveFrequency = 2.3f,
        energyLevel = 0.45f
    )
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
