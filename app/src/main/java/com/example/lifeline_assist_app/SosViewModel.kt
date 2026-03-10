package com.example.lifeline_assist_app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SosViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as LifelineApp).container

    sealed class SosState {
        object Idle : SosState()
        object Locating : SosState()
        object Sending : SosState()
        data class Sent(val contactCount: Int, val logId: Long) : SosState()
        data class Error(val message: String) : SosState()
    }

    private val _sosState = MutableStateFlow<SosState>(SosState.Idle)
    val sosState: StateFlow<SosState> = _sosState

    private val _currentLat  = MutableStateFlow(0.0)
    private val _currentLng  = MutableStateFlow(0.0)
    val currentLat: StateFlow<Double> = _currentLat
    val currentLng: StateFlow<Double> = _currentLng

    fun updateLocation(lat: Double, lng: Double) {
        _currentLat.value = lat
        _currentLng.value = lng
    }

    // Called by the screen after location is obtained and SMS are sent
    fun recordSosEvent(lat: Double, lng: Double, contactCount: Int, address: String = "") {
        viewModelScope.launch {
            _sosState.value = SosState.Sending
            val userId = container.sessionManager.loggedInUserId.first()
            val log = SosLogEntity(
                userId = userId,
                latitude = lat,
                longitude = lng,
                address = address,
                status = "SENT",
                contactsNotified = contactCount
            )
            val id = container.sosLogRepository.logSos(log)
            _sosState.value = SosState.Sent(contactCount, id)
        }
    }

    suspend fun getEmergencyContacts(): List<EmergencyContactEntity> {
        val userId = container.sessionManager.loggedInUserId.first()
        return container.contactRepository.getContactsOnce(userId)
    }

    fun resetState() { _sosState.value = SosState.Idle }

    val sosHistory = container.sosLogRepository.getRecentLogs()
}