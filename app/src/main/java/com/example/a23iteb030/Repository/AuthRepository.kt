package com.example.a23iteb030.Repository

import com.example.a23iteb030.Model.UserProfile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
) {
    private val usersRef = database.getReference("users")

    suspend fun register(user: UserProfile, email: String, password: String): Result<Unit> {
        return try {
            val ketquaAuth = auth.createUserWithEmailAndPassword(email, password).await()
            val userId = ketquaAuth.user?.uid ?: throw Exception("Không lấy được UID người dùng")

            val userWithUid = user.copy(userId = userId)
            usersRef.child(userId).setValue(userWithUid).await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<UserProfile> {
        return try {
            val ketquaAuth = auth.signInWithEmailAndPassword(email, password).await()
            val userId = ketquaAuth.user?.uid ?: throw Exception("Không lấy được UID người dùng")

            val snapshot = usersRef.child(userId).get().await()
            val userProfile = snapshot.getValue(UserProfile::class.java)
                ?: throw Exception("Không tìm thấy dữ liệu người dùng")

            Result.success(userProfile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
