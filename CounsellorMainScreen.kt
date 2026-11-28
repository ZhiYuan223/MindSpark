package com.example.mindspark.counsellor

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Main container for counsellors after login.
 * Will have its own button navigation bar and the Counsellor Dashboard.
 */
@Composable
fun CounsellorMainScreen() {
    Box(
        Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ){
        Text(
            text = "Counsellor Dashboard" //TODO: build from the Figma counsellor dashboard
        )
    }
}