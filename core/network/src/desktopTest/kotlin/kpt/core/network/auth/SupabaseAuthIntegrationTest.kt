package kpt.core.network.auth

import kpt.core.auth.AuthCredentials
import kpt.core.auth.AuthResult
import kpt.core.auth.AuthState
import kpt.core.network.DuckMemoSupabaseClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SupabaseAuthIntegrationTest {

    @Test
    fun signInAndSignOutAgainstLocalSupabase() = runBlocking {

        val email = checkNotNull(
            System.getenv("DUCKMEMO_TEST_EMAIL")
        ) {
            "DUCKMEMO_TEST_EMAIL environment variable is missing."
        }

        val password = checkNotNull(
            System.getenv("DUCKMEMO_TEST_PASSWORD")
        ) {
            "DUCKMEMO_TEST_PASSWORD environment variable is missing."
        }

        val supabase = DuckMemoSupabaseClient()

        assertTrue(
            supabase.isConfigured,
            "Supabase configuration is missing."
        )

        val authProvider = SupabaseAuthProvider(supabase)

        // Wait for the initial session state.
        val initialState = withTimeout(30_000) {
            authProvider.authState.first {
                it !is AuthState.Loading
            }
        }

        // Clear a previously persisted session if one exists.
        if (initialState == AuthState.Authenticated) {
            authProvider.signOut()
        }

        // Sign in.
        val result = authProvider.signIn(
            AuthCredentials(
                identifier = email,
                secret = password,
            )
        )

        assertEquals(
            AuthResult.Success,
            result,
            "Supabase sign-in failed."
        )

        assertEquals(
            AuthState.Authenticated,
            authProvider.authState.value,
            "Authentication state was not updated."
        )

        // Sign out.
        authProvider.signOut()

        assertEquals(
            AuthState.Unauthenticated,
            authProvider.authState.value,
            "Authentication state was not cleared."
        )
    }
}