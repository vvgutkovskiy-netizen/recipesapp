package com.example.recipesapp.domain.usecase

import com.example.recipesapp.domain.repository.SettingsRepository

class IsOnboardingCompletedUseCase(
    private val settingsRepository: SettingsRepository
) {
    operator fun invoke(): Boolean {
        return settingsRepository.isOnboardingCompleted()
    }
}