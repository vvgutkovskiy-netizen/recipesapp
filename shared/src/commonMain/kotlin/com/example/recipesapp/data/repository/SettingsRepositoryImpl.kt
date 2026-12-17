package com.example.recipesapp.data.repository

import com.example.recipesapp.domain.repository.SettingsRepository
import com.russhwolf.settings.Settings

class SettingsRepositoryImpl(
    private val settings: Settings
) : SettingsRepository {

    override fun isOnboardingCompleted(): Boolean {
        return settings.getBoolean(KEY_ONBOARDING_DONE, false)
    }

    override fun setOnboardingCompleted(completed: Boolean) {
        settings.putBoolean(KEY_ONBOARDING_DONE, completed)
    }

    companion object {
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
    }
}