package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class ITunesSearchResponse(
    val resultCount: Int = 0,
    val results: List<ITunesTrackDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ITunesTrackDto(
    val trackId: Long? = null,
    val trackName: String? = null,
    val artistName: String? = null,
    val collectionName: String? = null,
    val artworkUrl100: String? = null,
    val previewUrl: String? = null,
    val trackViewUrl: String? = null,
    val trackTimeMillis: Long? = null,
    val primaryGenreName: String? = null
)

interface ITunesApiService {
    @GET("search")
    suspend fun searchSongs(
        @Query("term") term: String,
        @Query("media") media: String = "music",
        @Query("entity") entity: String = "song",
        @Query("limit") limit: Int = 3
    ): ITunesSearchResponse
}

@JsonClass(generateAdapter = true)
data class OdesliResponse(
    val pageUrl: String? = null,
    val linksByPlatform: Map<String, OdesliPlatformEntry>? = null
)

@JsonClass(generateAdapter = true)
data class OdesliPlatformEntry(
    val url: String? = null,
    @Json(name = "entityUniqueId") val entityUniqueId: String? = null
)

interface OdesliApiService {
    @GET("v1-alpha.1/links")
    suspend fun getLinks(
        @Query("url") sourceUrl: String,
        @Query("userCountry") userCountry: String = "US"
    ): OdesliResponse
}
