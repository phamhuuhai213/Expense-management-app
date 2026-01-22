package com.example.a23iteb030.ViewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a23iteb030.Model.UserProfile
import com.example.a23iteb030.Repository.AuthRepository
import com.example.a23iteb030.ViewModel.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


class AuthViewModel(
    private val repository: AuthRepository = AuthRepository()
) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState>(UiState.Idle)
    val loginState: StateFlow<UiState> = _loginState

    private val _registerState = MutableStateFlow<UiState>(UiState.Idle)
    val registerState: StateFlow<UiState> = _registerState

    private val _currentUser = MutableStateFlow<UserProfile?>(null)
    val currentUser: StateFlow<UserProfile?> = _currentUser

    fun login(email: String, password: String) {
        _loginState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.login(email, password)
            if (result.isSuccess) {
                _currentUser.value = result.getOrNull()
                _loginState.value = UiState.Success
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Đăng nhập thất bại. Vui lòng thử lại."
                _loginState.value = UiState.Error(errorMsg)
            }
        }
    }


    fun register(user: UserProfile, email: String, password: String) {
        _registerState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.register(user, email, password)
            if (result.isSuccess) {
                _registerState.value = UiState.Success
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Đăng ký thất bại. Vui lòng thử lại."
                _registerState.value = UiState.Error(errorMsg)
            }
        }
    }

    fun resetStates() {
        _loginState.value = UiState.Idle
        _registerState.value = UiState.Idle
    }
}

