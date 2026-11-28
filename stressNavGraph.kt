package com.example.mindspark.stress

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

/** All routes of the Stress Assessment module. Add more pages here when needed. */
fun NavGraphBuilder.stressNavGraph(navController: NavController) {
    composable("stress") {
        StressScreen(onBack = { navController.popBackStack() })
    }
    // Example: composable("stress_history") { StressHistoryScreen() }
}