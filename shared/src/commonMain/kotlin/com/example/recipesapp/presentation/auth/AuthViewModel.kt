package com.example.recipesapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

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
        Logger.i("Auth") { "Sign in succeeded for user: $cleanUsername" }
        viewModelScope.launch {
            _effect.emit(AuthEffect.SignInSuccess(cleanUsername))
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