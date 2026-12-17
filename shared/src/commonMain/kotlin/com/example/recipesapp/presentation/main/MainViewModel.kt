package com.example.recipesapp.presentation.main

import androidx.lifecycle.ViewModel
import co.touchlab.kermit.Logger
import com.example.recipesapp.domain.usecase.IsOnboardingCompletedUseCase
import com.example.recipesapp.domain.usecase.SaveOnboardingCompletedUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class MainState(
    val isOnboardingCompleted: Boolean = false
)

class MainViewModel(
    private val isOnboardingCompletedUseCase: IsOnboardingCompletedUseCase,
    private val saveOnboardingCompletedUseCase: SaveOnboardingCompletedUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        MainState(isOnboardingCompleted = isOnboardingCompletedUseCase())
    )
    val state: StateFlow<MainState> = _state.asStateFlow()

    init {
        Logger.d("MainViewModel") {
            "Initial onboarding completed: ${_state.value.isOnboardingCompleted}"
        }
    }

    fun checkOnboardingStatus() {
        val completed = isOnboardingCompletedUseCase()
        _state.update { it.copy(isOnboardingCompleted = completed) }
        Logger.d("MainViewModel") { "Checked onboarding completed: $completed" }
    }

    fun resetOnboarding() {
        saveOnboardingCompletedUseCase(false)
        _state.update { it.copy(isOnboardingCompleted = false) }
        Logger.i("MainViewModel") { "Onboarding reset to false" }
    }
}