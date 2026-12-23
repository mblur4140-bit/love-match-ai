package com.lovematchai

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.realtime.Realtime

/**
 * Creates an isolated Realtime-capable client for the currently authenticated member.
 *
 * The existing AuthGate remains the source of truth for sessions and token refresh.
 * World channels will be attached in the following implementation steps.
 */
internal object WorldRealtimeClientFactory {
    fun create(connection: SupabaseConnection) = createSupabaseClient(
        supabaseUrl = connection.baseUrl,
        supabaseKey = connection.anonKey
    ) {
        install(Realtime) {
            jwtToken = connection.accessToken
        }
    }
}
