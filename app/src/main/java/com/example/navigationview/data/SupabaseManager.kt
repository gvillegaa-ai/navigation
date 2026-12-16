package com.example.navigationview.data

import com.example.navigationview.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

object SupabaseManager {
    private val url = if (BuildConfig.SUPABASE_URL.isNotBlank()) BuildConfig.SUPABASE_URL else "https://tdwmayyfkybfzxjavxkw.supabase.co"
    private val key = if (BuildConfig.SUPABASE_KEY.isNotBlank()) BuildConfig.SUPABASE_KEY else "sb_publishable_1nAcuTTlBITe1yoH2sHoKA_NHXK3QIf"

    val client = createSupabaseClient(
        supabaseUrl = url,
        supabaseKey = key
    ) {
        install(Postgrest)
    }
}
