package kpt.core.network

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

class DuckMemoSupabaseClient(
    private val url: String = BuildKonfig.SUPABASE_URL.trim(),
    private val publishableKey: String =
        BuildKonfig.SUPABASE_PUBLISHABLE_KEY.trim(),
) {
    val isConfigured: Boolean
        get() = url.isNotBlank() &&
                publishableKey.isNotBlank() &&
                !url.contains("YOUR_") &&
                !publishableKey.contains("YOUR_")

    val client: SupabaseClient by lazy {
        check(isConfigured) {
            "Supabase is not configured. Check SUPABASE_URL and SUPABASE_PUBLISHABLE_KEY."
        }

        createSupabaseClient(
            supabaseUrl = url,
            supabaseKey = publishableKey,
        ) {
            install(Auth)
            install(Postgrest)
        }
    }
}