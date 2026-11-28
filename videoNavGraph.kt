package com.example.mindspark.video

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

/** All routes of the Stress Assessment module. Add more pages here when needed. */
fun NavGraphBuilder.videoNavGraph(navController: NavController) {
    composable("video") {
        VideoScreen(onBack = { navController.popBackStack() })
    }
    // Example: composable("stress_history") { StressHistoryScreen() }
}