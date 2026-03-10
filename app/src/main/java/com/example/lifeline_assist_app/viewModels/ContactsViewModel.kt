package com.example.lifeline_assist_app.viewModels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.lifeline_assist_app.EmergencyContactEntity
import com.example.lifeline_assist_app.LifelineApp
import com.example.lifeline_assist_app.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ContactsViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as LifelineApp).container
    private var currentUserId = SessionManager.NO_USER

    private val _contacts = MutableStateFlow<List<EmergencyContactEntity>>(emptyList())
    val contacts: StateFlow<List<EmergencyContactEntity>> = _contacts

    init {
        viewModelScope.launch {
            container.sessionManager.loggedInUserId.collect { id ->
                currentUserId = id
                if (id != SessionManager.NO_USER) {
                    container.contactRepository.getContacts(id).collect { list ->
                        _contacts.value = list
                    }
                }
            }
        }
    }

    fun addContact(name: String, phone: String, relationship: String, priority: Int = 1) {
        if (currentUserId == SessionManager.NO_USER) return
        viewModelScope.launch {
            container.contactRepository.addContact(
                EmergencyContactEntity(
                    userId = currentUserId,
                    name = name.trim(),
                    phone = phone.trim(),
                    relationship = relationship.trim(),
                    priority = priority
                )
            )
        }
    }

    fun updateContact(contact: EmergencyContactEntity) {
        viewModelScope.launch { container.contactRepository.updateContact(contact) }
    }

    fun deleteContact(contact: EmergencyContactEntity) {
        viewModelScope.launch { container.contactRepository.deleteContact(contact) }
    }
}