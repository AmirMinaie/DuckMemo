
package kpt.core.network.auth

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import kpt.core.auth.AuthCredentials
import kpt.core.auth.AuthFailureReason
import kpt.core.auth.AuthProvider
import kpt.core.auth.AuthResult
import kpt.core.auth.AuthState
import kpt.core.network.DuckMemoSupabaseClient
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class SupabaseAuthProvider(
    private val supabase: DuckMemoSupabaseClient,
) : AuthProvider {

    private val _authState = MutableStateFlow<AuthState>(
        if (supabase.isConfigured) {
            AuthState.Loading("Initializing session")
        } else {
            AuthState.Unauthenticated
        }
    )

    override val authState: StateFlow<AuthState> =
        _authState.asStateFlow()

    override val isConfigured: Boolean
        get() = supabase.isConfigured

    private val scope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)

    init {
        if (isConfigured) {
            scope.launch {
                try {
                    supabase.client.auth.sessionStatus.collect { status ->
                        _authState.value = when (status) {
                            SessionStatus.Initializing ->
                                AuthState.Loading("Initializing session")

                            is SessionStatus.Authenticated ->
                                AuthState.Authenticated

                            is SessionStatus.NotAuthenticated ->
                                AuthState.Unauthenticated

                            is SessionStatus.RefreshFailure ->
                                AuthState.Loading("Refreshing session")
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    _authState.value = AuthState.Unauthenticated
                }
            }
        }
    }

    override suspend fun signIn(
        credentials: AuthCredentials,
    ): AuthResult {
        if (!isConfigured) {
            _authState.value = AuthState.Unauthenticated
            return AuthResult.Failure(
                AuthFailureReason.Unknown,
                "Supabase is not configured.",
            )
        }

        val previousState = _authState.value
        _authState.value = AuthState.Loading("Signing in")

        return try {
            supabase.client.auth.signInWith(Email) {
                email = credentials.identifier.trim()
                password = credentials.secret
            }

            _authState.value = AuthState.Authenticated
            AuthResult.Success
        } catch (e: CancellationException) {
            _authState.value = previousState
            throw e
        } catch (e: Exception) {
            _authState.value = AuthState.Unauthenticated
            AuthResult.Failure(
                AuthFailureReason.Unknown,
                e.message,
            )
        }
    }

    override suspend fun signOut() {
        if (!isConfigured) {
            _authState.value = AuthState.Unauthenticated
            return
        }

        try {
            supabase.client.auth.signOut()
        } finally {
            _authState.value = AuthState.Unauthenticated
        }
    }
}
