package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.Mood
import com.example.model.MoodPlaylist
import com.example.model.PlaylistTrackEntry
import com.example.model.SavedSong
import com.example.model.SongMoodAnalysis
import com.example.model.TrackItem
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LibraryRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireAuthenticatedUid(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to sync your saved songs and playlists.")
        check(uid == expectedUserId) { "Authenticated user mismatch; refusing cross-user access." }
        return uid
    }

    private fun sanitizeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { "track_${System.currentTimeMillis()}" }
    }

    fun observeSavedSongs(userId: String): Flow<List<SavedSong>> = flow {
        val uid = requireAuthenticatedUid(userId)
        val path = "users/$uid/saved_songs"
        emitAll(
            db.collection("users").document(uid).collection("saved_songs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedSong::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePlaylists(userId: String): Flow<List<MoodPlaylist>> = flow {
        val uid = requireAuthenticatedUid(userId)
        val path = "users/$uid/playlists"
        emitAll(
            db.collection("users").document(uid).collection("playlists")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(MoodPlaylist::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observePlaylistTracks(userId: String, playlistId: String): Flow<List<PlaylistTrackEntry>> = flow {
        val uid = requireAuthenticatedUid(userId)
        require(playlistId.isNotBlank()) { "Playlist ID cannot be blank." }
        val path = "users/$uid/playlists/$playlistId/tracks"
        emitAll(
            db.collection("users").document(uid)
                .collection("playlists").document(playlistId)
                .collection("tracks")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(PlaylistTrackEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveSong(
        userId: String,
        track: TrackItem,
        mood: Mood,
        analysis: SongMoodAnalysis? = null
    ): Result<Unit> {
        val docId = sanitizeDocId(track.id)
        val path = "users/$userId/saved_songs/$docId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            val safeTitle = track.title.trim().take(200).ifBlank { "Untitled" }
            val safeArtist = track.artist.trim().take(200).ifBlank { "Unknown Artist" }
            val safeAlbum = track.album.trim().take(200)
            val safeGenre = track.genre.trim().take(100)
            val safeNote = (analysis?.reasoning ?: track.moodNote).trim().take(300)
            val energy = (analysis?.energyScore ?: mood.energyLevel).toDouble().coerceIn(0.0, 1.0)
            val valence = (analysis?.valenceScore ?: mood.valenceLevel).toDouble().coerceIn(0.0, 1.0)
            val confidence = (analysis?.confidence ?: 0.90f).toDouble().coerceIn(0.0, 1.0)

            val docRef = db.collection("users").document(uid)
                .collection("saved_songs").document(docId)

            val existingSnap = docRef.get().await()
            if (existingSnap.exists()) {
                docRef.update(
                    mapOf(
                        "moodId" to mood.id,
                        "moodConfidence" to confidence,
                        "moodNote" to safeNote,
                        "energyScore" to energy,
                        "valenceScore" to valence,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "trackId" to docId,
                    "title" to safeTitle,
                    "artist" to safeArtist,
                    "album" to safeAlbum,
                    "genre" to safeGenre,
                    "artworkUrl" to track.artworkUrl?.take(500),
                    "previewUrl" to track.previewUrl?.take(500),
                    "appleMusicUrl" to track.appleMusicUrl?.take(500),
                    "durationMillis" to track.durationMillis.coerceAtLeast(0L),
                    "moodId" to mood.id,
                    "moodConfidence" to confidence,
                    "moodNote" to safeNote,
                    "energyScore" to energy,
                    "valenceScore" to valence,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeSavedSong(userId: String, songId: String): Result<Unit> {
        val docId = sanitizeDocId(songId)
        val path = "users/$userId/saved_songs/$docId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            db.collection("users").document(uid)
                .collection("saved_songs").document(docId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun createPlaylist(
        userId: String,
        name: String,
        description: String,
        targetMood: Mood?
    ): Result<String> {
        var docPath = "users/$userId/playlists"
        return try {
            val uid = requireAuthenticatedUid(userId)
            val safeName = name.trim().take(80)
            require(safeName.isNotEmpty()) { "Playlist name cannot be empty." }
            val safeDesc = description.trim().take(240)

            val docRef = db.collection("users").document(uid)
                .collection("playlists").document()
            docPath = docRef.path

            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "name" to safeName,
                "description" to safeDesc,
                "targetMoodId" to targetMood?.id,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePlaylist(userId: String, playlistId: String): Result<Unit> {
        val path = "users/$userId/playlists/$playlistId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            require(playlistId.isNotBlank()) { "Playlist ID cannot be blank." }
            val playlistRef = db.collection("users").document(uid)
                .collection("playlists").document(playlistId)
            // Delete child tracks first so no orphaned tracks linger
            val trackDocs = playlistRef.collection("tracks").get().await()
            trackDocs.documents.forEach { it.reference.delete().await() }
            playlistRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addTrackToPlaylist(
        userId: String,
        playlistId: String,
        track: TrackItem,
        mood: Mood,
        analysis: SongMoodAnalysis? = null
    ): Result<Unit> {
        val docId = sanitizeDocId(track.id)
        val path = "users/$userId/playlists/$playlistId/tracks/$docId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            require(playlistId.isNotBlank()) { "Playlist ID cannot be blank." }
            val safeTitle = track.title.trim().take(200).ifBlank { "Untitled" }
            val safeArtist = track.artist.trim().take(200).ifBlank { "Unknown Artist" }
            val safeAlbum = track.album.trim().take(200)
            val safeGenre = track.genre.trim().take(100)
            val safeNote = (analysis?.reasoning ?: track.moodNote).trim().take(300)
            val energy = (analysis?.energyScore ?: mood.energyLevel).toDouble().coerceIn(0.0, 1.0)
            val valence = (analysis?.valenceScore ?: mood.valenceLevel).toDouble().coerceIn(0.0, 1.0)

            val trackRef = db.collection("users").document(uid)
                .collection("playlists").document(playlistId)
                .collection("tracks").document(docId)

            val existingSnap = trackRef.get().await()
            if (existingSnap.exists()) {
                trackRef.update(
                    mapOf(
                        "moodId" to mood.id,
                        "moodNote" to safeNote,
                        "energyScore" to energy,
                        "valenceScore" to valence,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf<String, Any?>(
                    "userId" to uid,
                    "playlistId" to playlistId,
                    "trackId" to docId,
                    "title" to safeTitle,
                    "artist" to safeArtist,
                    "album" to safeAlbum,
                    "genre" to safeGenre,
                    "artworkUrl" to track.artworkUrl?.take(500),
                    "previewUrl" to track.previewUrl?.take(500),
                    "appleMusicUrl" to track.appleMusicUrl?.take(500),
                    "durationMillis" to track.durationMillis.coerceAtLeast(0L),
                    "moodId" to mood.id,
                    "moodNote" to safeNote,
                    "energyScore" to energy,
                    "valenceScore" to valence,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                trackRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun removeTrackFromPlaylist(
        userId: String,
        playlistId: String,
        trackEntryId: String
    ): Result<Unit> {
        val docId = sanitizeDocId(trackEntryId)
        val path = "users/$userId/playlists/$playlistId/tracks/$docId"
        return try {
            val uid = requireAuthenticatedUid(userId)
            require(playlistId.isNotBlank()) { "Playlist ID cannot be blank." }
            db.collection("users").document(uid)
                .collection("playlists").document(playlistId)
                .collection("tracks").document(docId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
