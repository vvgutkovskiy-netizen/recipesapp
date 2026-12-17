package com.example.recipesapp.navigation

sealed interface AppRoute {
    data object Onboarding : AppRoute
    data object Auth : AppRoute
    data class Home(val username: String = "") : AppRoute
}