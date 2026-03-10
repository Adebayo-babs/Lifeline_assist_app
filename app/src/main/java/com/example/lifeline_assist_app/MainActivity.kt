package com.example.lifeline_assist_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.lifeline_assist_app.ui.theme.Lifeline_Assist_AppTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {

        // Splash Screen
        val splashScreen = installSplashScreen()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val app = application as LifelineApp
        var startDestination = Routes.SPLASH

        var isReady = false
        splashScreen.setKeepOnScreenCondition { !isReady }

        lifecycleScope.launch {
            val userId = app.container.sessionManager.loggedInUserId.first()
            startDestination = if (userId != SessionManager.NO_USER) {
                app.container.firstAidRepository.seedIfEmpty()
                Routes.HOME
            } else {
                Routes.ONBOARDING
            }
            isReady = true
        }
        setContent {
            Lifeline_Assist_AppTheme {
                val navController = rememberNavController()
                LifelineNavGraph(
                    navController = navController,
                    startDestination = startDestination
                )

            }
        }
    }
}

