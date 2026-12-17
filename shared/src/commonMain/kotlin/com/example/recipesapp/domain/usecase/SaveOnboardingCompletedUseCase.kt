package com.example.recipesapp.domain.usecase

import com.example.recipesapp.domain.repository.SettingsRepository

class SaveOnboardingCompletedUseCase(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(completed: Boolean = true) {
        settingsRepository.setOnboardingCompleted(completed)
    }
}