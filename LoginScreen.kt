package com.example.mindspark.auth

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Login page.
 *
 * @param onLoginSuccess called with the user's role ("Student" or "Counsellor")
 * @param onRegister called when the user taps the sign up link*/
@Composable
fun LoginScreen(onLoginSuccess: (role:String) -> Unit, onRegister: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = "MINDSPARK Login" //TODO: replace with the real login form
        )
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { onLoginSuccess("Student") }
        ){
            Text("log in as Student")
        }
        Button(
            onClick = { onLoginSuccess("Counsellor") }
        ){
            Text(
                text = "log in as Counsellor"
            )
        }
        TextButton(
            onClick = onRegister
        ){
            Text(
                text = "Sign up"
            )
        }
    }
}