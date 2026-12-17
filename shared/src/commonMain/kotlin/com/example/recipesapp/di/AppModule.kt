package com.example.recipesapp.di

import com.example.recipesapp.data.repository.SettingsRepositoryImpl
import com.example.recipesapp.domain.repository.SettingsRepository
import com.example.recipesapp.domain.usecase.IsOnboardingCompletedUseCase
import com.example.recipesapp.domain.usecase.SaveOnboardingCompletedUseCase
import com.example.recipesapp.presentation.auth.AuthViewModel
import com.example.recipesapp.presentation.main.MainViewModel
import com.example.recipesapp.presentation.onboarding.OnboardingViewModel
import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<Settings> { Settings() }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }

    factory { SaveOnboardingCompletedUseCase(get()) }
    factory { IsOnboardingCompletedUseCase(get()) }

    viewModel { MainViewModel(get(), get()) }
    viewModel { OnboardingViewModel(get()) }
    viewModel { AuthViewModel() }
}