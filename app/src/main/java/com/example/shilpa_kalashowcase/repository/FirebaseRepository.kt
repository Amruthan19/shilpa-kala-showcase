package com.example.shilpa_kalashowcase.repository

import android.util.Log
import com.example.shilpa_kalashowcase.model.Artwork
import com.example.shilpa_kalashowcase.model.TimelineStep
import com.example.shilpa_kalashowcase.model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

object FirebaseRepository {
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private const val TAG = "FirebaseRepository"
    private const val TIMEOUT_MS = 10000L

    // --- Authentication ---
    fun getCurrentUserId(): String? = auth.currentUser?.uid
    fun getCurrentUserName(): String? = auth.currentUser?.displayName
    fun getCurrentUserEmail(): String? = auth.currentUser?.email

    suspend fun signInWithGoogle(idToken: String): Result<UserProfile?> {
        return try {
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(credential).await()
            val user = authResult.user
            if (user != null) {
                val profile = getUserProfile(user.uid)
                Result.success(profile)
            } else {
                Result.failure(Exception("Login failed"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // ── Email Registration ────────────────────────────────────────────────────
    suspend fun registerWithEmail(email: String, password: String): Result<String> {
        return try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid ?: return Result.failure(Exception("Registration failed"))
            Result.success(uid)
        } catch (e: Exception) {
            Log.e(TAG, "Registration failed", e)
            Result.failure(e)
        }
    }

    // ── Email Sign-In ─────────────────────────────────────────────────────────
    suspend fun signInWithEmail(email: String, password: String): Result<UserProfile?> {
        return try {
            auth.signInWithEmailAndPassword(email, password).await()
            val uid = auth.currentUser?.uid
                ?: return Result.failure(Exception("Sign-in failed"))
            val profile = getUserProfile(uid)
            Result.success(profile)
        } catch (e: Exception) {
            Log.e(TAG, "Email sign-in failed", e)
            Result.failure(e)
        }
    }
    suspend fun sendPasswordResetEmail(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Password reset failed", e)
            Result.failure(e)
        }
    }
    fun signOut() {
        auth.signOut()
    }

    // --- User Profile CRUD ---
    suspend fun getUserProfile(userId: String): UserProfile? {
        return try {
            withTimeout(TIMEOUT_MS) {
                firestore.collection("users").document(userId).get().await()
                    .toObject(UserProfile::class.java)
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveUserProfile(profile: UserProfile): Result<Unit> {
        return try {
            firestore.collection("users").document(profile.id).set(profile).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- Real-time Listeners ---
    fun getArtistArtworksFlow(artistId: String): Flow<List<Artwork>> = callbackFlow {
        val subscription = firestore.collection("artworks")
            .whereEqualTo("artistId", artistId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "getArtistArtworksFlow error: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    trySend(snapshot.toObjects(Artwork::class.java))
                }
            }
        awaitClose { subscription.remove() }
    }

    fun getAllArtworksFlow(): Flow<List<Artwork>> = callbackFlow {
        val subscription = firestore.collection("artworks")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "getAllArtworksFlow error: ${error.message}")
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val artworks = snapshot.toObjects(Artwork::class.java)
                    Log.d(TAG, "getAllArtworksFlow: received ${artworks.size} artworks")
                    trySend(artworks)
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Artwork CRUD ---
    suspend fun getArtworks(): List<Artwork> {
        return try {
            firestore.collection("artworks").get().await().toObjects(Artwork::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getArtwork(artworkId: String): Artwork? {
        return try {
            firestore.collection("artworks").document(artworkId).get().await()
                .toObject(Artwork::class.java)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun saveArtwork(artwork: Artwork): Result<String> {
        return try {
            val docRef = if (artwork.id.isEmpty()) {
                firestore.collection("artworks").document()
            } else {
                firestore.collection("artworks").document(artwork.id)
            }
            val finalArtwork = artwork.copy(id = docRef.id)
            docRef.set(finalArtwork).await()
            Result.success(docRef.id)
        } catch (e: Exception) {
            Log.e(TAG, "Save failed", e)
            Result.failure(e)
        }
    }

    suspend fun deleteArtwork(artworkId: String): Result<Unit> {
        return try {
            val timelineRefs = firestore.collection("artworks").document(artworkId)
                .collection("timeline").get().await()
            timelineRefs.documents.forEach { it.reference.delete().await() }
            firestore.collection("artworks").document(artworkId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Delete failed", e)
            Result.failure(e)
        }
    }

    suspend fun updateArtwork(artwork: Artwork): Result<Unit> {
        return try {
            firestore.collection("artworks").document(artwork.id).set(artwork).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Update failed", e)
            Result.failure(e)
        }
    }

    // --- TimelineStep CRUD ---
    suspend fun getTimelineSteps(artworkId: String): List<TimelineStep> {
        return try {
            firestore.collection("artworks").document(artworkId)
                .collection("timeline")
                .orderBy("order", Query.Direction.ASCENDING)
                .get().await()
                .toObjects(TimelineStep::class.java)
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun saveTimelineStep(artworkId: String, step: TimelineStep): Result<Unit> {
        return try {
            val docRef = firestore.collection("artworks").document(artworkId)
                .collection("timeline").document()
            val order = getTimelineSteps(artworkId).size + 1
            val finalStep = step.copy(id = docRef.id, artworkId = artworkId, order = order)
            docRef.set(finalStep).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}