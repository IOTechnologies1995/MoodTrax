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

    private val advancedModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = moodSchema
            }
        )
    }

    private val fallbackFlashModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = moodSchema
            }
        )
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
            }
        )
    }

    suspend fun analyzeSongMood(track: TrackItem): Result<SongMoodAnalysis> {
        val prompt = buildString {
            append("Classify the emotional and sonic mood of this song.\n")
            append("Song Title: ${track.title}\n")
            append("Band / Artist: ${track.artist}\n")
            if (track.album.isNotBlank() && track.album != "Manual Entry") {
                append("Album: ${track.album}\n")
            }
            if (track.genre.isNotBlank() && track.genre != "Custom Song") {
                append("Genre: ${track.genre}\n")
            }
            append("\nChoose the single best fitting mood from: ")
            append("calm, melancholic, anxious, energized, euphoric, late_night. ")
            append("Return ONLY valid JSON with keys: ")
            append("mood (one of calm|melancholic|anxious|energized|euphoric|late_night), ")
            append("confidence (number 0.0-1.0), ")
            append("energyScore (number 0.0-1.0), ")
            append("valenceScore (number 0.0-1.0), ")
            append("reasoning (concise 1-sentence explanation under 140 characters).")
        }

        val candidates = listOf(
            "gemini-3.5-flash-lite" to { primaryModel },
            "gemini-3.5-flash" to { fallbackFlashModel },
            "gemini-3.8-flash" to { advancedModel }
        )

        var lastError: Exception? = null
        for ((modelName, model) in candidates) {
            try {
                val response = withTimeout(25_000L) {
                    model().generateContent(prompt)
                }
                val rawText = response.text?.trim()?.takeIf { it.isNotBlank() }
                    ?: throw IllegalStateException("Model $modelName returned an empty mood analysis.")
                return Result.success(parseMoodJson(rawText))
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Song mood analysis timed out on $modelName", e)
                lastError = IllegalStateException("Mood analysis timed out. Please try again.", e)
                continue
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Song mood analysis failed on $modelName: ${e::class.java.simpleName}: ${e.message}", e)
                lastError = e
                val msg = e.message.orEmpty().lowercase()
                val shouldTryFallback = msg.contains("high demand") ||
                    msg.contains("overloaded") || msg.contains("unavailable") ||
                    msg.contains("503") || msg.contains("429") ||
                    msg.contains("quota") || msg.contains("resource exhausted") ||
                    msg.contains("resource_exhausted") || msg.contains("too many requests") ||
                    msg.contains("not found") ||
                    msg.contains("not supported") ||
                    msg.contains("404") ||
                    msg.contains("schema") ||
                    msg.contains("invalid argument") ||
                    msg.contains("400") ||
                    msg.contains("empty mood analysis")
                if (!shouldTryFallback) {
                    break
                }
            }
        }

        return Result.failure(
            lastError ?: IllegalStateException("Mood analysis failed. Please try again.")
        )
    }

    companion object {
        fun parseMoodJson(rawText: String): SongMoodAnalysis {
            val cleaned = rawText
                .trim()
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()

            val jsonStart = cleaned.indexOf('{')
            val jsonEnd = cleaned.lastIndexOf('}')
            val jsonSlice = if (jsonStart >= 0 && jsonEnd > jsonStart) {
                cleaned.substring(jsonStart, jsonEnd + 1)
            } else {
                cleaned
            }

            val json = JSONObject(jsonSlice)
            val moodId = json.optString("mood", Mood.CALM.id)
            val confidence = json.optDouble("confidence", 0.85).toFloat().coerceIn(0f, 1f)
            val energyScore = json.optDouble("energyScore", 0.5).toFloat().coerceIn(0f, 1f)
            val valenceScore = json.optDouble("valenceScore", 0.5).toFloat().coerceIn(0f, 1f)
            val reasoning = json.optString("reasoning", "Mood derived from track instrumentation and tone.")
                .ifBlank { "Mood derived from track instrumentation and tone." }
                .take(260)

            return SongMoodAnalysis(
                mood = Mood.fromId(moodId),
                confidence = confidence,
                energyScore = energyScore,
                valenceScore = valenceScore,
                reasoning = reasoning
            )
        }
    }
}
