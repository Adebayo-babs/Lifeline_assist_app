package com.example.lifeline_assist_app

import android.app.Application
import com.google.android.libraries.places.api.Places

class LifelineApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        // Initialize Places SDK
        if (!Places.isInitialized()) {
            Places.initialize(applicationContext, BuildConfig.MAPS_API_KEY)
        }
        container = AppContainer(this)
    }
}