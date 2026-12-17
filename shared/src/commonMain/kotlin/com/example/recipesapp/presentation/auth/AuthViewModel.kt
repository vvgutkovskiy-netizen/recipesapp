package com.example.recipesapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.example.recipesapp.data.remote.AuthApiException
import com.example.recipesapp.domain.usecase.LoginUseCase
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AuthEffect>()
    val effect: SharedFlow<AuthEffect> = _effect.asSharedFlow()

    fun onIntent(intent: AuthIntent) {
        when (intent) {
            is AuthIntent.UsernameChanged -> {
                _state.update {
                    it.copy(
                        username = intent.value,
                        usernameError = null
                    )
                }
            }

            is AuthIntent.PasswordChanged -> {
                _state.update {
                    it.copy(
                        password = intent.value,
                        passwordError = null
                    )
                }
            }

            AuthIntent.TogglePasswordVisibility -> {
                _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }

            AuthIntent.SignInClicked -> {
                submitSignIn()
            }
        }
    }

    private fun submitSignIn() {
        val current = _state.value
        if (current.isLoading) return

        val usernameError = validateUsername(current.username)
        val passwordError = validatePassword(current.password)

        _state.update {
            it.copy(
                usernameError = usernameError,
                passwordError = passwordError
            )
        }

        if (usernameError != null || passwordError != null) {
            Logger.w("Auth") {
                "Validation failed: usernameError=$usernameError, passwordError=$passwordError"
            }
            return
        }

        val cleanUsername = current.username.trim()
        val password = current.password

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            loginUseCase(cleanUsername, password)
                .onSuccess { user ->
                    _state.update { it.copy(isLoading = false) }
                    Logger.i("Auth") { "Sign in succeeded for user: ${user.username}" }
                    _effect.emit(AuthEffect.SignInSuccess(user.username))
                }
                .onFailure { throwable ->
                    _state.update { it.copy(isLoading = false) }
                    val authError = mapError(throwable)
                    Logger.w("Auth") { "Sign in failed with error: $authError (${throwable.message})" }
                    _effect.emit(AuthEffect.ShowError(authError))
                }
        }
    }

    private fun mapError(throwable: Throwable): AuthError {
        return when (throwable) {
            is AuthApiException -> when {
                throwable.statusCode == 400 || throwable.statusCode == 401 -> AuthError.InvalidCredentials
                !throwable.message.isNullOrBlank() -> AuthError.Server(throwable.message!!)
                else -> AuthError.Unknown
            }

            is HttpRequestTimeoutException -> AuthError.Network

            else -> {
                val className = throwable::class.simpleName.orEmpty()
                if (className.contains("UnresolvedAddress") ||
                    className.contains("Connect") ||
                    className.contains("IOException") ||
                    className.contains("Socket") ||
                    className.contains("UnknownHost")
                ) {
                    AuthError.Network
                } else {
                    AuthError.Unknown
                }
            }
        }
    }

    private fun validateUsername(username: String): UsernameError? {
        val trimmed = username.trim()
        return when {
            trimmed.isEmpty() -> UsernameError.EMPTY
            trimmed.contains(" ") -> UsernameError.CONTAINS_SPACES
            trimmed.length < 3 -> UsernameError.TOO_SHORT
            else -> null
        }
    }

    private fun validatePassword(password: String): PasswordError? {
        return when {
            password.isEmpty() -> PasswordError.EMPTY
            password.length < 6 -> PasswordError.TOO_SHORT
            else -> null
        }
    }
}