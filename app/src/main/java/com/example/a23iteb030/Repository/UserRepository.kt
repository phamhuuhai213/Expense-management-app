package com.example.a23iteb030.Repository

import com.example.a23iteb030.Model.ImageUser
import com.example.a23iteb030.Model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class UserRepository {

    private val database = FirebaseDatabase.getInstance().reference
    private val firestore = Firebase.firestore

    // Realtime Database: UserProfile
    suspend fun getUserProfile(userId: String): UserProfile? {
        val snapshot = suspendCancellableCoroutine<DataSnapshot> { continuation ->
            database.child("users").child(userId)
                .get()
                .addOnSuccessListener { continuation.resume(it) }
                .addOnFailureListener { continuation.resumeWithException(it) }
        }
        return snapshot.getValue(UserProfile::class.java)
    }

    suspend fun updateUserProfile(userProfile: UserProfile) {
        suspendCancellableCoroutine<Unit> { continuation ->
            database.child("users").child(userProfile.userId)
                .setValue(userProfile)
                .addOnSuccessListener { continuation.resume(Unit) }
                .addOnFailureListener { continuation.resumeWithException(it) }
        }
    }

    // Firestore: ImageUser (avatar)
    suspend fun getUserAvatar(userId: String): ImageUser? {
        val snapshot = firestore.collection("users").document(userId).get().await()
        return snapshot.toObject(ImageUser::class.java)
    }

    suspend fun updateUserAvatar(userId: String, base64: String) {
        firestore.collection("users").document(userId)
            .set(ImageUser(userId, base64))
            .await()
    }

}
