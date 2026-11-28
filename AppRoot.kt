package com.example.mindspark

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.mindspark.auth.LoginScreen
import com.example.mindspark.auth.RegisterScreen
import com.example.mindspark.counsellor.CounsellorMainScreen

/**
 * Top-level navigation of the whole app.
 * Decides whether to show the login page, the student app or the counsellor app.
 */

@Composable
fun AppRoot() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login"
    ){
        composable("login"){
            LoginScreen(
                onLoginSuccess = { role ->
                    //Go to the student or counsellor side and remove the login page from the back stack
                    val destination = if (role == "Counsellor") "counsellor" else "student"
                    navController.navigate(destination){
                        popUpTo("login"){ inclusive = true}
                    }
                },
                onRegister = { navController.navigate("register") }
            )
        }
        composable("register"){
            RegisterScreen(onBack = {navController.popBackStack()})
        }
        composable("student"){MainScreen()}
        composable("counsellor"){CounsellorMainScreen()}
    }
}