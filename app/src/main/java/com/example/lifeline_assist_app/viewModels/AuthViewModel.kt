package com.example.lifeline_assist_app.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lifeline_assist_app.LifelineApp
import com.example.lifeline_assist_app.UserEntity
import com.example.lifeline_assist_app.hashPassword
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel (application: Application) : AndroidViewModel(application) {

    private val container = (application as LifelineApp).container

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val userId: Int) : AuthState()
        data class Error(val message: String) : AuthState()
    }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun register(name: String, email: String, phone: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            val existing = container.userRepository.getUserByEmail(email)
            if (existing != null) {
                _authState.value = AuthState.Error("Email already registered.")
                return@launch
            }

            val user = UserEntity(
                name = name.trim(),
                email = email.trim().lowercase(),
                phone = phone.trim(),
                passwordHash = hashPassword(password)
            )
            val id = container.userRepository.registerUser(user)
            container.sessionManager.saveUserId(id.toInt())
            container.firstAidRepository.seedIfEmpty()
            _authState.value = AuthState.Success(id.toInt())
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val user = container.userRepository.getUserByEmail(email.trim().lowercase())
            if (user == null || user.passwordHash != hashPassword(password)) {
                _authState.value = AuthState.Error("Invalid email or password.")
                return@launch
            }
            container.sessionManager.saveUserId(user.id)
            _authState.value = AuthState.Success(user.id)
        }
    }

    fun resetState() { _authState.value = AuthState.Idle
    }
}