package com.example.mindspark
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.*
import com.example.mindspark.community.communityNavGraph
import com.example.mindspark.consultation.consultationNavGraph
import com.example.mindspark.habit.habitNavGraph
import com.example.mindspark.mood.moodNavGraph
import com.example.mindspark.stress.stressNavGraph
import com.example.mindspark.video.videoNavGraph

/**
 * Main container of the app after login
 * It keeps the bottom navigation bar fixed at the bottom and shows the
 * page that matches the selected tab in the area above it.
 */
@Composable
fun MainScreen() {
    //Controls navigation between pages and remembers the current page
    val navController = rememberNavController()
    //Route of the page currently shown, used to highlight the selected page
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    Scaffold(
        //Bottom navigation bar, always visible
        bottomBar = {
            NavigationBar{
                bottomNavItems.forEach{ item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                //Standard options so that switching tabs does not stack up duplicate pages and keeps each tab's state
                                popUpTo(navController.graph.startDestinationId) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = false
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ){
        padding ->
        //Content area: shows the page that matches the current route
        NavHost(
            navController = navController,
            startDestination = BottomNavItem.Home.route, //first page when the app opens
            modifier = Modifier.padding(padding) //keeps content above the bottom
        ) {
            //Bottom bar pages
            composable(BottomNavItem.Home.route) {
                HomeScreen(onNavigate = { route -> navController.navigate(route) })
            }
            composable(BottomNavItem.Profile.route) {
                PlaceholderScreen("Profile")
            }
            composable(BottomNavItem.Support.route) {
                PlaceholderScreen("Support")
            }

            // Module screens: each teammate edits only their own graph file
            stressNavGraph(navController)
            habitNavGraph(navController)
            moodNavGraph(navController)
            consultationNavGraph(navController)
            videoNavGraph(navController)
            communityNavGraph(navController)
        }
    }
}
//Temporary empty page that only shows the page name, until the real screen is built
@Composable
fun PlaceholderScreen(name: String){
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Text(name)
    }

}