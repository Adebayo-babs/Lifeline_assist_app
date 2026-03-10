package com.example.lifeline_assist_app

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.lifeline_assist_app.ui.screen.EmergencyContactsScreen
import com.example.lifeline_assist_app.ui.screen.FirstAidDetailScreen
import com.example.lifeline_assist_app.ui.screen.FirstAidListScreen
import com.example.lifeline_assist_app.ui.screen.HomeScreen
import com.example.lifeline_assist_app.ui.screen.LoginScreen
import com.example.lifeline_assist_app.ui.screen.NearbyHospitalScreen
import com.example.lifeline_assist_app.ui.screen.OnboardingScreen
import com.example.lifeline_assist_app.ui.screen.ProfileScreen
import com.example.lifeline_assist_app.ui.screen.RegisterScreen
import com.example.lifeline_assist_app.ui.screen.SosHistoryScreen
import com.example.lifeline_assist_app.ui.screen.SosScreen
import com.example.lifeline_assist_app.ui.screen.SplashScreen

@Composable
fun LifelineGraph(
    navController: NavHostController,
    startDestination: String
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable(Routes.SPLASH) {
            SplashScreen(navController = navController)
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(navController = navController)
        }

        composable(Routes.LOGIN) {
            LoginScreen(navController = navController)
        }

        composable(Routes.REGISTER) {
            RegisterScreen(navController = navController)
        }

        composable(Routes.HOME) {
            HomeScreen(navController = navController)
        }

        composable(Routes.FIRST_AID_LIST) {
            FirstAidListScreen(navController = navController)
        }

        composable(
            route = Routes.FIRST_AID_DETAIL,
            arguments = listOf(navArgument("guideId") { type = NavType.IntType })
        ) { backStackEntry ->
            val guideId = backStackEntry.arguments?.getInt("guideId") ?: return@composable
            FirstAidDetailScreen(navController = navController, guideId = guideId)
        }

        composable(Routes.SOS) {
            SosScreen(navController = navController)
        }

        composable(Routes.CONTACTS) {
            EmergencyContactsScreen(navController = navController)
        }

        composable(Routes.NEARBY) {
            NearbyHospitalScreen(navController = navController)
        }

        composable(Routes.PROFILE) {
            ProfileScreen(navController = navController)
        }

        composable(Routes.SOS_HISTORY) {
            SosHistoryScreen(navController = navController)
        }
    }
}