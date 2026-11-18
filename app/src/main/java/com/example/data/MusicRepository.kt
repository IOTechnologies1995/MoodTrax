package com.example.data

import com.example.model.Mood
import com.example.model.PlatformLink
import com.example.model.ResonancePreference
import com.example.model.StreamingPlatform
import com.example.model.TrackItem
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class MusicRepository {

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    private val iTunesApi: ITunesApiService = Retrofit.Builder()
        .baseUrl("https://itunes.apple.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(ITunesApiService::class.java)

    private val odesliApi: OdesliApiService = Retrofit.Builder()
        .baseUrl("https://api.song.link/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(OdesliApiService::class.java)

    private val recommendationCache = ConcurrentHashMap<Pair<Mood, ResonancePreference>, List<TrackItem>>()
    private val enrichedPlatformCache = ConcurrentHashMap<String, List<PlatformLink>>()

    suspend fun getRecommendations(
        mood: Mood,
        preference: ResonancePreference
    ): Result<List<TrackItem>> {
        val cacheKey = mood to preference
        recommendationCache[cacheKey]?.let { cached ->
            if (cached.isNotEmpty()) return Result.success(cached)
        }

        return runCatching {
            val seeds = MoodCatalog.seedsFor(mood, preference)
            val resolvedTracks = coroutineScope {
                seeds.map { seed ->
                    async {
                        runCatching {
                            val response = iTunesApi.searchSongs(term = seed.query, limit = 3)
                            val dto = response.results.firstOrNull { !it.previewUrl.isNullOrBlank() }
                            dto?.toTrackItem(seed.moodNote)
                        }.getOrNull()
                    }
                }.awaitAll().filterNotNull().distinctBy { it.id }
            }

            val finalTracks = if (resolvedTracks.isNotEmpty()) {
                resolvedTracks
            } else {
                // Secondary fallback query to iTunes Search API by mood descriptor
                val fallbackTerm = MoodCatalog.fallbackSearchTerm(mood, preference)
                val fallbackResponse = iTunesApi.searchSongs(term = fallbackTerm, limit = 8)
                val fallbackNote = if (preference == ResonancePreference.MATCH) {
                    mood.matchDescription
                } else {
                    mood.counterDescription
                }
                fallbackResponse.results
                    .filter { !it.previewUrl.isNullOrBlank() }
                    .mapNotNull { it.toTrackItem(fallbackNote) }
                    .distinctBy { it.id }
            }

            if (finalTracks.isEmpty()) {
                throw IllegalStateException("No playable song previews found for this selection.")
            }

            recommendationCache[cacheKey] = finalTracks
            finalTracks
        }
    }

    suspend fun searchSongsByTitleAndArtist(
        titleQuery: String,
        bandOrArtistQuery: String
    ): Result<List<TrackItem>> {
        val cleanTitle = titleQuery.trim()
        val cleanArtist = bandOrArtistQuery.trim()
        val combined = listOf(cleanTitle, cleanArtist)
            .filter { it.isNotBlank() }
            .joinToString(" ")
        if (combined.isBlank()) {
            return Result.failure(IllegalArgumentException("Enter a song title or band name to search."))
        }

        return runCatching {
            val response = iTunesApi.searchSongs(term = combined, limit = 15)
            val lowerArtist = cleanArtist.lowercase()
            val lowerTitle = cleanTitle.lowercase()

            val mapped = response.results
                .mapNotNull { it.toTrackItem(moodNote = "", requirePreview = false) }
                .distinctBy { it.id }
                .sortedByDescending { track ->
                    var score = 0
                    if (!track.previewUrl.isNullOrBlank()) score += 1
                    if (lowerTitle.isNotEmpty() && track.title.lowercase().contains(lowerTitle)) score += 3
                    if (lowerArtist.isNotEmpty() && track.artist.lowercase().contains(lowerArtist)) score += 3
                    score
                }

            mapped
        }
    }

    fun createManualTrack(titleQuery: String, bandOrArtistQuery: String): TrackItem {
        val cleanTitle = titleQuery.trim().ifBlank { bandOrArtistQuery.trim() }.ifBlank { "Untitled Song" }
        val cleanArtist = bandOrArtistQuery.trim().ifBlank { "Unknown Artist" }
        val slug = "${cleanTitle.lowercase()}_${cleanArtist.lowercase()}"
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(80)
            .ifBlank { System.currentTimeMillis().toString() }
        val manualId = "manual_$slug"

        return TrackItem(
            id = manualId,
            title = cleanTitle,
            artist = cleanArtist,
            album = "Manual Entry",
            genre = "Custom Song",
            artworkUrl = null,
            previewUrl = null,
            appleMusicUrl = null,
            durationMillis = 0L,
            moodNote = "",
            platforms = buildDefaultPlatformLinks(
                title = cleanTitle,
                artist = cleanArtist,
                appleMusicUrl = null
            ),
            isPlatformEnriched = false
        )
    }

    suspend fun enrichPlatformsForTrack(track: TrackItem): TrackItem {
        enrichedPlatformCache[track.id]?.let { cachedLinks ->
            return track.copy(platforms = cachedLinks, isPlatformEnriched = true)
        }

        val sourceUrl = track.appleMusicUrl ?: return track
        val enriched = runCatching {
            val response = odesliApi.getLinks(sourceUrl = sourceUrl)
            val map = response.linksByPlatform ?: emptyMap()
            val mergedLinks = StreamingPlatform.entries.mapNotNull { platform ->
                val directUrl = map[platform.odesliKey]?.url
                when {
                    !directUrl.isNullOrBlank() -> PlatformLink(
                        platform = platform,
                        url = directUrl,
                        isDirectVerified = true
                    )
                    platform == StreamingPlatform.APPLE_MUSIC && !track.appleMusicUrl.isNullOrBlank() -> PlatformLink(
                        platform = platform,
                        url = track.appleMusicUrl,
                        isDirectVerified = true
                    )
                    else -> null
                }
            }
            if (mergedLinks.isNotEmpty()) mergedLinks else track.platforms
        }.getOrDefault(track.platforms)

        enrichedPlatformCache[track.id] = enriched
        return track.copy(platforms = enriched, isPlatformEnriched = true)
    }

    private fun ITunesTrackDto.toTrackItem(
        moodNote: String,
        requirePreview: Boolean = true
    ): TrackItem? {
        val idStr = trackId?.toString() ?: return null
        val name = trackName?.takeIf { it.isNotBlank() } ?: return null
        val artist = artistName?.takeIf { it.isNotBlank() } ?: "Unknown Artist"
        val preview = previewUrl?.takeIf { it.isNotBlank() }
        if (requirePreview && preview == null) return null
        val highResArt = artworkUrl100
            ?.replace("100x100bb", "600x600bb")
            ?.replace("100x100", "600x600")

        val initialPlatforms = buildDefaultPlatformLinks(
            title = name,
            artist = artist,
            appleMusicUrl = trackViewUrl
        )

        return TrackItem(
            id = idStr,
            title = name,
            artist = artist,
            album = collectionName ?: "Single",
            genre = primaryGenreName ?: "Music",
            artworkUrl = highResArt,
            previewUrl = preview,
            appleMusicUrl = trackViewUrl,
            durationMillis = trackTimeMillis ?: 30_000L,
            moodNote = moodNote,
            platforms = initialPlatforms,
            isPlatformEnriched = false
        )
    }

    private fun buildDefaultPlatformLinks(
        title: String,
        artist: String,
        appleMusicUrl: String?
    ): List<PlatformLink> {
        val query = URLEncoder.encode("$title $artist", "UTF-8")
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
}
