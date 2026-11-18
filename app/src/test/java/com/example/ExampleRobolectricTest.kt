package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.MoodCatalog
import com.example.data.MusicRepository
import com.example.data.SongMoodAnalyzer
import com.example.model.Mood
import com.example.model.MoodPlaylist
import com.example.model.PlaylistMoodSummary
import com.example.model.PlaylistTrackEntry
import com.example.model.ResonancePreference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("MoodTrax", appName)
  }

  @Test
  fun `all mood and preference combinations have curated seeds`() {
    Mood.entries.forEach { mood ->
      val matchSeeds = MoodCatalog.seedsFor(mood, ResonancePreference.MATCH)
      val counterSeeds = MoodCatalog.seedsFor(mood, ResonancePreference.COUNTER)
      assertTrue("Match seeds missing for $mood", matchSeeds.isNotEmpty())
      assertTrue("Counter seeds missing for $mood", counterSeeds.isNotEmpty())
      assertTrue(
        "Match and counter seeds should differ for $mood",
        matchSeeds.map { it.query }.toSet() != counterSeeds.map { it.query }.toSet()
      )
    }
  }

  @Test
  fun `playlist mood summary calculates majority and blended average mood`() {
    val playlist = MoodPlaylist(id = "pl1", name = "Evening Mix", targetMoodId = Mood.CALM.id)

    val emptySummary = PlaylistMoodSummary.compute(playlist, emptyList())
    assertEquals(Mood.CALM, emptySummary.averageMood)
    assertTrue(emptySummary.moodShares.isEmpty())

    val majorityTracks = listOf(
      PlaylistTrackEntry(id = "t1", trackId = "t1", title = "A", artist = "X", moodId = Mood.LATE_NIGHT.id, energyScore = 0.45, valenceScore = 0.42),
      PlaylistTrackEntry(id = "t2", trackId = "t2", title = "B", artist = "Y", moodId = Mood.LATE_NIGHT.id, energyScore = 0.48, valenceScore = 0.40),
      PlaylistTrackEntry(id = "t3", trackId = "t3", title = "C", artist = "Z", moodId = Mood.CALM.id, energyScore = 0.25, valenceScore = 0.65)
    )
    val majoritySummary = PlaylistMoodSummary.compute(playlist, majorityTracks)
    assertEquals(Mood.LATE_NIGHT, majoritySummary.averageMood)
    assertEquals(Mood.LATE_NIGHT, majoritySummary.moodShares.first().first)

    // Equal split between Melancholic (low valence, low energy) and Euphoric (high valence, high energy) -> blends near Late Night / Calm centroid
    val balancedTracks = listOf(
      PlaylistTrackEntry(id = "t4", trackId = "t4", title = "D", artist = "X", moodId = Mood.MELANCHOLIC.id, energyScore = 0.30, valenceScore = 0.22),
      PlaylistTrackEntry(id = "t5", trackId = "t5", title = "E", artist = "Y", moodId = Mood.EUPHORIC.id, energyScore = 0.82, valenceScore = 0.92)
    )
    val balancedSummary = PlaylistMoodSummary.compute(playlist, balancedTracks)
    assertEquals(Mood.nearestMood(0.56f, 0.57f), balancedSummary.averageMood)
  }

  @Test
  fun `mood fromId resolves case insensitively and falls back safely`() {
    assertEquals(Mood.LATE_NIGHT, Mood.fromId("late_night"))
    assertEquals(Mood.EUPHORIC, Mood.fromId("EUPHORIC"))
    assertEquals(Mood.CALM, Mood.fromId("unknown_mood"))
    assertEquals(Mood.CALM, Mood.fromId(null))
  }

  @Test
  fun `manual track creation builds valid track with streaming search links`() {
    val repo = MusicRepository()
    val track = repo.createManualTrack("Midnight Rain", "The Echoes")
    assertEquals("Midnight Rain", track.title)
    assertEquals("The Echoes", track.artist)
    assertTrue(track.id.startsWith("manual_"))
    assertNull(track.previewUrl)
    assertTrue(track.platforms.isNotEmpty())
  }

  @Test
  fun `mood json parser handles clean and fenced json responses`() {
    val raw = """
      ```json
      {
        "mood": "late_night",
        "confidence": 0.91,
        "energyScore": 0.42,
        "valenceScore": 0.35,
        "reasoning": "Hazy synth pads and muted percussion evoke a quiet midnight drive."
      }
      ```
    """.trimIndent()
    val analysis = SongMoodAnalyzer.parseMoodJson(raw)
    assertEquals(Mood.LATE_NIGHT, analysis.mood)
    assertEquals(0.91f, analysis.confidence, 0.001f)
    assertEquals(0.42f, analysis.energyScore, 0.001f)
    assertEquals(0.35f, analysis.valenceScore, 0.001f)
    assertTrue(analysis.reasoning.contains("midnight"))
  }
}
