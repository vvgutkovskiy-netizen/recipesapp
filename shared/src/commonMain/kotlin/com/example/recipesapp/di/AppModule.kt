package com.example.recipesapp.di

import com.example.recipesapp.data.remote.AuthApi
import com.example.recipesapp.data.remote.RecipesApi
import com.example.recipesapp.data.remote.createHttpClient
import com.example.recipesapp.data.repository.AuthRepositoryImpl
import com.example.recipesapp.data.repository.RecipesRepositoryImpl
import com.example.recipesapp.data.repository.SettingsRepositoryImpl
import com.example.recipesapp.data.storage.KSafeTokenStorage
import com.example.recipesapp.data.storage.TokenStorage
import com.example.recipesapp.data.storage.createKSafe
import com.example.recipesapp.domain.repository.AuthRepository
import com.example.recipesapp.domain.repository.RecipesRepository
import com.example.recipesapp.domain.repository.SettingsRepository
import com.example.recipesapp.domain.usecase.GetCurrentUserUseCase
import com.example.recipesapp.domain.usecase.GetRecipesPageUseCase
import com.example.recipesapp.domain.usecase.GetSavedUsernameUseCase
import com.example.recipesapp.domain.usecase.IsOnboardingCompletedUseCase
import com.example.recipesapp.domain.usecase.IsUserAuthenticatedUseCase
import com.example.recipesapp.domain.usecase.LoginUseCase
import com.example.recipesapp.domain.usecase.LogoutUseCase
import com.example.recipesapp.domain.usecase.SaveOnboardingCompletedUseCase
import com.example.recipesapp.presentation.auth.AuthViewModel
import com.example.recipesapp.presentation.home.HomeViewModel
import com.example.recipesapp.presentation.main.MainViewModel
import com.example.recipesapp.presentation.onboarding.OnboardingViewModel
import com.russhwolf.settings.Settings
import eu.anifantakis.lib.ksafe.KSafe
import io.ktor.client.HttpClient
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single<Settings> { Settings() }
    single<SettingsRepository> { SettingsRepositoryImpl(get()) }

    single<KSafe> { createKSafe() }
    single<TokenStorage> { KSafeTokenStorage(get()) }
    single<HttpClient> { createHttpClient(get()) }
    single { AuthApi(get()) }
    single { RecipesApi(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
    single<RecipesRepository> { RecipesRepositoryImpl(get()) }

    factory { SaveOnboardingCompletedUseCase(get()) }
    factory { IsOnboardingCompletedUseCase(get()) }
    factory { LoginUseCase(get()) }
    factory { IsUserAuthenticatedUseCase(get()) }
    factory { GetCurrentUserUseCase(get()) }
    factory { GetSavedUsernameUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { GetRecipesPageUseCase(get()) }

    viewModel { MainViewModel(get(), get(), get(), get(), get()) }
    viewModel { OnboardingViewModel(get()) }
    viewModel { AuthViewModel(get()) }
    viewModel { HomeViewModel(get()) }
}