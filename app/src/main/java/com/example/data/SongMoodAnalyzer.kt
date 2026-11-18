package com.example.data

import android.util.Log
import com.example.model.Mood
import com.example.model.SongMoodAnalysis
import com.example.model.TrackItem
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "SongMoodAnalyzer"

class SongMoodAnalyzer {

    private val moodSchema = Schema.obj(
        properties = mapOf(
            "mood" to Schema.enumeration(
                values = Mood.entries.map { it.id },
                description = "Primary mood category of the song"
            ),
            "confidence" to Schema.double(
                description = "Confidence score from 0.0 to 1.0"
            ),
            "energyScore" to Schema.double(
                description = "Musical energy intensity from 0.0 (still/ambient) to 1.0 (explosive/high-tempo)"
            ),
            "valenceScore" to Schema.double(
                description = "Emotional brightness from 0.0 (dark/heavy/melancholic) to 1.0 (bright/joyful/uplifting)"
            ),
            "reasoning" to Schema.string(
                description = "Concise one-sentence explanation of the song's instrumentation, vocal tone, and emotional mood (max 140 characters)."
            )
        )
    )

    private val model by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = moodSchema
            }
        )
    }

    suspend fun analyzeSongMood(track: TrackItem): Result<SongMoodAnalysis> {
        val prompt = buildString {
            append("Classify the emotional and sonic mood of this song.\n")
            append("Song Title: ${track.title}\n")
            append("Band / Artist: ${track.artist}\n")
            if (track.album.isNotBlank()) append("Album: ${track.album}\n")
            if (track.genre.isNotBlank()) append("Genre: ${track.genre}\n")
            append("\nChoose the single best fitting mood from: ")
            append("calm, melancholic, anxious, energized, euphoric, late_night. ")
            append("Return structured JSON with mood, confidence, energyScore, valenceScore, and a concise 1-sentence reasoning.")
        }

        return try {
            val response = withTimeout(60_000L) {
                model.generateContent(prompt)
            }
            val jsonText = response.text?.takeIf { it.isNotBlank() }
                ?: return Result.failure(IllegalStateException("Gemini returned an empty mood analysis."))

            val json = JSONObject(jsonText)
            val moodId = json.optString("mood", Mood.CALM.id)
            val confidence = json.optDouble("confidence", 0.85).toFloat().coerceIn(0f, 1f)
            val energyScore = json.optDouble("energyScore", 0.5).toFloat().coerceIn(0f, 1f)
            val valenceScore = json.optDouble("valenceScore", 0.5).toFloat().coerceIn(0f, 1f)
            val reasoning = json.optString("reasoning", "Mood derived from track instrumentation and tone.")
                .take(260)

            Result.success(
                SongMoodAnalysis(
                    mood = Mood.fromId(moodId),
                    confidence = confidence,
                    energyScore = energyScore,
                    valenceScore = valenceScore,
                    reasoning = reasoning
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Song mood analysis timed out", e)
            Result.failure(IllegalStateException("Mood analysis timed out after 60 seconds. Please try again.", e))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Song mood analysis failed", e)
            Result.failure(e)
        }
    }
}
