package com.example.recipesapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.recipesapp.presentation.auth.AuthScreen
import com.example.recipesapp.presentation.auth.AuthViewModel
import com.example.recipesapp.presentation.home.HomeScreen
import com.example.recipesapp.presentation.main.MainViewModel
import com.example.recipesapp.presentation.onboarding.OnboardingScreen
import com.example.recipesapp.presentation.onboarding.OnboardingViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppNavigation(
    mainViewModel: MainViewModel = koinViewModel()
) {
    val mainState by mainViewModel.state.collectAsState()

    val backStack = remember {
        val startRoute = when {
            !mainState.isOnboardingCompleted -> AppRoute.Onboarding
            mainState.isUserAuthenticated -> AppRoute.Home(mainState.savedUsername)
            else -> AppRoute.Auth
        }
        mutableStateListOf<AppRoute>(startRoute)
    }

    NavDisplay(
        backStack = backStack,
        entryProvider = { route ->
            when (route) {
                AppRoute.Onboarding -> NavEntry(route) {
                    val onboardingViewModel: OnboardingViewModel = koinViewModel()
                    OnboardingScreen(
                        viewModel = onboardingViewModel,
                        onNavigateToAuth = {
                            mainViewModel.refreshSessionState()
                            val nextRoute = if (mainViewModel.state.value.isUserAuthenticated) {
                                AppRoute.Home(mainViewModel.state.value.savedUsername)
                            } else {
                                AppRoute.Auth
                            }
                            backStack.clear()
                            backStack.add(nextRoute)
                        }
                    )
                }

                AppRoute.Auth -> NavEntry(route) {
                    val authViewModel: AuthViewModel = koinViewModel()
                    AuthScreen(
                        viewModel = authViewModel,
                        onSignInSuccess = { username ->
                            mainViewModel.refreshSessionState()
                            backStack.clear()
                            backStack.add(AppRoute.Home(username))
                        },
                        onResetOnboarding = {
                            mainViewModel.resetOnboarding()
                            backStack.clear()
                            backStack.add(AppRoute.Onboarding)
                        }
                    )
                }

                is AppRoute.Home -> NavEntry(route) {
                    HomeScreen(
                        username = route.username,
                        onLogout = {
                            mainViewModel.logout()
                            backStack.clear()
                            backStack.add(AppRoute.Auth)
                        },
                        onResetOnboarding = {
                            mainViewModel.resetOnboarding()
                            backStack.clear()
                            backStack.add(AppRoute.Onboarding)
                        }
                    )
                }
            }
        }
    )
}