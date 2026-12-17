package com.example.recipesapp.presentation.auth

enum class UsernameError {
    EMPTY,
    TOO_SHORT,
    CONTAINS_SPACES
}

enum class PasswordError {
    EMPTY,
    TOO_SHORT
}

sealed interface AuthError {
    data object InvalidCredentials : AuthError
    data object Network : AuthError
    data class Server(val message: String) : AuthError
    data object Unknown : AuthError
}

sealed interface AuthIntent {
    data class UsernameChanged(val value: String) : AuthIntent
    data class PasswordChanged(val value: String) : AuthIntent
    data object TogglePasswordVisibility : AuthIntent
    data object SignInClicked : AuthIntent
}

data class AuthState(
    val username: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val usernameError: UsernameError? = null,
    val passwordError: PasswordError? = null
)

sealed interface AuthEffect {
    data class SignInSuccess(val username: String) : AuthEffect
    data class ShowError(val error: AuthError) : AuthEffect
}