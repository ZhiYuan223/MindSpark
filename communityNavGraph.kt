package com.example.mindspark.community

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

/** All routes of the Stress Assessment module. Add more pages here when needed. */
fun NavGraphBuilder.communityNavGraph(navController: NavController) {
    composable("community") {
        CommunityScreen(onBack = { navController.popBackStack() })
    }
}