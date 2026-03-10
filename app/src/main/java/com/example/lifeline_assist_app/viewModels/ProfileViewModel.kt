package com.example.lifeline_assist_app.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lifeline_assist_app.LifelineApp
import com.example.lifeline_assist_app.SessionManager
import com.example.lifeline_assist_app.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch


class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as LifelineApp).container

    val user: Flow<UserEntity?> = container.sessionManager.loggedInUserId
        .flatMapLatest { id ->
            if (id == SessionManager.NO_USER) flowOf(null)
            else container.userRepository.getUserById(id)
        }

    fun updateProfile(updated: UserEntity) {
        viewModelScope.launch { container.userRepository.updateUser(updated) }
    }

    fun logout() {
        viewModelScope.launch { container.sessionManager.clearSession() }
    }
}