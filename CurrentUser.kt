package com.example.mindspark.data

//The user who is currently using the app
object CurrentUser {
    //TODO: replace with supabase.auth.currentOrNull()?.id once login is built
    //For now this is the test user (Alex) created in the Supabase dashboard.
    const val id = "f95b188c-8a52-427b-9e7e-efaf52c2e96c"
}