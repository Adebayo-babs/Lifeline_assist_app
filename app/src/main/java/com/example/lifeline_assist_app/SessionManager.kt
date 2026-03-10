package com.example.lifeline_assist_app

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionManager(private val context: Context) {
    companion object {
        val USER_ID_KEY = intPreferencesKey("logged_in_user_id")
        const val NO_USER = -1
    }

    val loggedInUserId: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[USER_ID_KEY] ?: NO_USER }

    suspend fun saveUserId(id: Int) {
        context.dataStore.edit { prefs -> prefs[USER_ID_KEY] = id }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs -> prefs.remove(USER_ID_KEY) }
    }
}

class AppContainer(context: Context) {
    private val db = LifelineDatabase.getInstance(context)

    val userRepository        = UserRepository(db.userDao())
    val contactRepository     = EmergencyContactRepository(db.emergencyContactDao())
    val sosLogRepository      = SosLogRepository(db.sosLogDao())
    val firstAidRepository    = FirstAidRepository(db.firstAidGuideDao())
    val nearbyLocationRepository = NearbyLocationRepository(db.nearbyLocationDao())
    val sessionManager        = SessionManager(context)
}

