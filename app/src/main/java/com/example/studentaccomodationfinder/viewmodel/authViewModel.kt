package com.example.studentaccomodationfinder.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.studentaccomodationfinder.data.database.entities.User
import com.example.studentaccomodationfinder.data.repository.UserRepository
import com.example.studentaccomodationfinder.utils.PreferenceManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val userRepository: UserRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Initial)
    val uiState: StateFlow<AuthUiState> = _uiState

    fun register(email: String, password: String, name: String, role: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val user = User(email = email, password = password, name = name, role = role)
            val id = userRepository.register(user).toInt()
            if (id > 0) {
                preferenceManager.saveUserData(email, role, id)
                _uiState.value = AuthUiState.Success(role)
            } else {
                _uiState.value = AuthUiState.Error("Registration failed")
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            val user = userRepository.login(email, password)
            if (user != null) {
                preferenceManager.saveUserData(user.email, user.role, user.id)
                _uiState.value = AuthUiState.Success(user.role)
            } else {
                _uiState.value = AuthUiState.Error("Invalid email or password")
            }
        }
    }

    fun resetState() {
        _uiState.value = AuthUiState.Initial
    }

    sealed class AuthUiState {
        object Initial : AuthUiState()
        object Loading : AuthUiState()
        data class Success(val role: String) : AuthUiState()
        data class Error(val message: String) : AuthUiState()
    }

    companion object {
        fun provideFactory(userRepository: UserRepository, preferenceManager: PreferenceManager) =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(userRepository, preferenceManager) as T
                }
            }
    }
}