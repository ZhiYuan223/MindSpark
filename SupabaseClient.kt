package com.example.mindspark.data

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

/** Shared Supabase client. Every module uses this one object to talk to the database. */
val supabase = createSupabaseClient(
    supabaseUrl = //TYPE IN URL,
    supabaseKey = //TYPE IN KEY
) {
    install(Auth)        // login and registration
    install(Postgrest)   // read and write tables
    install(Realtime)    // live chat updates
}
