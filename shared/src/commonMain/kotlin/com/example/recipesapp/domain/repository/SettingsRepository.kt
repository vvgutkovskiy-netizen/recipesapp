package com.example.recipesapp.domain.repository

interface SettingsRepository {
    fun isOnboardingCompleted(): Boolean
    fun setOnboardingCompleted(completed: Boolean)
}