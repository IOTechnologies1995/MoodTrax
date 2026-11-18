package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.MoodCatalog
import com.example.model.Mood
import com.example.model.ResonancePreference
import org.junit.Assert.assertEquals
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
}
