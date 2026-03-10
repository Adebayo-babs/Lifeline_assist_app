package com.example.lifeline_assist_app.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.lifeline_assist_app.LifelineApp
import com.example.lifeline_assist_app.SessionManager
import com.example.lifeline_assist_app.UserEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as LifelineApp).container

    val currentUser: Flow<UserEntity?> = container.sessionManager.loggedInUserId
        .flatMapLatest { id ->
            if (id == SessionManager.NO_USER) flowOf(null)
            else container.userRepository.getUserById(id)
        }

    val contactCount: Flow<Int> = container.sessionManager.loggedInUserId
        .flatMapLatest { id ->
            if (id == SessionManager.NO_USER) flowOf(0)
            else container.contactRepository.getContactCount(id)
        }

    val recentSosLogs = container.sosLogRepository.getRecentLogs()
}