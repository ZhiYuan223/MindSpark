package com.example.mindspark.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

//Sign up page
@Composable
fun RegisterScreen(onBack: () -> Unit) {
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        TextButton(
            onClick = onBack
        ){
            Text(
                text = "Sign Up (TODO) - tap to go back"
            )
        }
    }
}