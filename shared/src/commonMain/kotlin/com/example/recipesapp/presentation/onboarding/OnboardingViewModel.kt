package com.example.recipesapp.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import co.touchlab.kermit.Logger
import com.example.recipesapp.domain.usecase.SaveOnboardingCompletedUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class OnboardingViewModel(
    private val saveOnboardingCompletedUseCase: SaveOnboardingCompletedUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    private val _effect = MutableSharedFlow<OnboardingEffect>()
    val effect: SharedFlow<OnboardingEffect> = _effect.asSharedFlow()

    fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            is OnboardingIntent.PageChanged -> {
                if (intent.page in 0 until _state.value.totalPages && intent.page != _state.value.currentPage) {
                    _state.update { it.copy(currentPage = intent.page) }
                    Logger.d("Onboarding") { "Current slide: ${intent.page + 1}/${_state.value.totalPages}" }
                }
            }

            OnboardingIntent.NextClicked -> {
                val current = _state.value
                if (!current.isLastPage) {
                    val nextPage = current.currentPage + 1
                    _state.update { it.copy(currentPage = nextPage) }
                    Logger.d("Onboarding") { "Next clicked -> slide: ${nextPage + 1}/${current.totalPages}" }
                } else {
                    completeOnboarding("Onboarding finished and saved")
                }
            }

            OnboardingIntent.SkipClicked -> {
                completeOnboarding("Onboarding skipped and saved")
            }

            OnboardingIntent.FinishClicked -> {
                completeOnboarding("Onboarding finished and saved")
            }
        }
    }

    private fun completeOnboarding(logMessage: String) {
        saveOnboardingCompletedUseCase(true)
        Logger.i("Onboarding") { logMessage }
        viewModelScope.launch {
            _effect.emit(OnboardingEffect.NavigateToAuth)
        }
    }
}