package com.example.lifeline_assist_app

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore by preferencesDataStore(name = "lifeline_prefs")