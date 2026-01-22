package com.example.a23iteb030.ViewModel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a23iteb030.Model.ImageUser
import com.example.a23iteb030.Model.UserProfile
import com.example.a23iteb030.Repository.UserRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val repository = UserRepository()

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile = _userProfile.asStateFlow()

    private val _imageUser = MutableStateFlow<ImageUser?>(null)
    val imageUser = _imageUser.asStateFlow()

    fun loadUserData() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        viewModelScope.launch {
            try {
                val profile = repository.getUserProfile(userId)
                val avatar = repository.getUserAvatar(userId)
                _userProfile.value = profile
                _imageUser.value = avatar
            } catch (e: Exception) {
            }
        }
    }

    fun signOut() {
        FirebaseAuth.getInstance().signOut()
        _userProfile.value = null
        _imageUser.value = null
    }

    fun updateUserProfile(updatedUser: UserProfile) {
        viewModelScope.launch {
            try {
                repository.updateUserProfile(updatedUser)
                _userProfile.value = updatedUser
            } catch (_: Exception) { }
        }
    }

    fun updateAvatar(base64: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return

        viewModelScope.launch {
            try {
                repository.updateUserAvatar(userId, base64)
                _imageUser.value = ImageUser(userId, base64)
            } catch (_: Exception) { }
        }
    }


}


