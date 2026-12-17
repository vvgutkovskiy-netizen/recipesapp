package com.example.recipesapp.presentation.main

import androidx.lifecycle.ViewModel
import co.touchlab.kermit.Logger
import com.example.recipesapp.domain.usecase.GetSavedUsernameUseCase
import com.example.recipesapp.domain.usecase.IsOnboardingCompletedUseCase
import com.example.recipesapp.domain.usecase.IsUserAuthenticatedUseCase
import com.example.recipesapp.domain.usecase.LogoutUseCase
import com.example.recipesapp.domain.usecase.SaveOnboardingCompletedUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MainState(
    val isOnboardingCompleted: Boolean = false,
    val isUserAuthenticated: Boolean = false,
    val savedUsername: String = ""
)

class MainViewModel(
    private val isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase,
    private val saveOnboardingCompletedUseCase: SaveOnboardingCompletedUseCase,
    private val isUserAuthenticatedUseCase: IsUserAuthenticatedUseCase,
    private val getSavedUsernameUseCase: GetSavedUsernameUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(readCurrentState())
    val state: StateFlow<MainState> = _state.asStateFlow()

    init {
        Logger.d("MainViewModel") {
            "Initial state -> onboardingCompleted=${_state.value.isOnboardingCompleted}, " +
                "authenticated=${_state.value.isUserAuthenticated}"
        }
    }

    fun refreshSessionState() {
        val updated = readCurrentState()
        _state.update { updated }
        Logger.d("MainViewModel") {
            "Refreshed state -> onboardingCompleted=${updated.isOnboardingCompleted}, " +
                "authenticated=${updated.isUserAuthenticated}"
        }
    }

    fun resetOnboarding() {
        saveOnboardingCompletedUseCase(false)
        _state.update { it.copy(isOnboardingCompleted = false) }
        Logger.i("MainViewModel") { "Onboarding reset to false" }
    }

    fun logout() {
        logoutUseCase()
        _state.update {
            it.copy(
                isUserAuthenticated = false,
                savedUsername = ""
            )
        }
        Logger.i("MainViewModel") { "User logged out" }
    }

    private fun readCurrentState(): MainState {
        val isAuthenticated = isUserAuthenticatedUseCase()
        return MainState(
            isOnboardingCompleted = isOnboardingCompletedUseCase(),
            isUserAuthenticated = isAuthenticated,
            savedUsername = if (isAuthenticated) getSavedUsernameUseCase() else ""
        )
    }
}