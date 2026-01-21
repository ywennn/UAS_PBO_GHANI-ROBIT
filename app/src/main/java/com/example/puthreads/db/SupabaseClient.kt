package com.example.puthreads.db

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.createSupabaseClient

import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest // Tambahkan ini
import io.github.jan.supabase.storage.Storage
import io.github.jan.supabase.storage.storage // Tambahkan ini
import io.github.jan.supabase.compose.auth.ComposeAuth
object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://anmnlwmrcsiqlndsmyqm.supabase.co",
        supabaseKey = "sb_publishable_fb5vdwhNTCVn2e8NWFsiaw_P3F-WsuK" // Gunakan Anon Key lengkap kamu
    ) {
        install(Auth){
            alwaysAutoRefresh = true

        }
        install(ComposeAuth)
        install(Postgrest)
        install(Storage)
    }

    val auth = client.auth
    val db = client.postgrest
    val storage = client.storage
}