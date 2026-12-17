package com.example.recipesapp.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.ui.NavDisplay
import com.example.recipesapp.presentation.auth.AuthScreen
import com.example.recipesapp.presentation.auth.AuthViewModel
import com.example.recipesapp.presentation.main.MainViewModel
import com.example.recipesapp.presentation.onboarding.OnboardingScreen
import com.example.recipesapp.presentation.onboarding.OnboardingViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import recipesapp.shared.generated.resources.Res
import recipesapp.shared.generated.resources.auth_success_message
import recipesapp.shared.generated.resources.auth_title
import recipesapp.shared.generated.resources.btn_reset_onboarding
import recipesapp.shared.generated.resources.home_title

@Composable
fun AppNavigation(
    mainViewModel: MainViewModel = koinViewModel()
) {
    val mainState by mainViewModel.state.collectAsState()

    val backStack = remember {
        mutableStateListOf<AppRoute>(
            if (mainState.isOnboardingCompleted) AppRoute.Auth else AppRoute.Onboarding
        )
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
                            mainViewModel.checkOnboardingStatus()
                            backStack.clear()
                            backStack.add(AppRoute.Auth)
                        }
                    )
                }

                AppRoute.Auth -> NavEntry(route) {
                    val authViewModel: AuthViewModel = koinViewModel()
                    AuthScreen(
                        viewModel = authViewModel,
                        onSignInSuccess = { username ->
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
                    Column(
                        modifier = Modifier.fillMaxSize().padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stringResource(Res.string.home_title),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(Res.string.auth_success_message, route.username),
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(onClick = {
                            mainViewModel.resetOnboarding()
                            backStack.clear()
                            backStack.add(AppRoute.Onboarding)
                        }) {
                            Text(stringResource(Res.string.btn_reset_onboarding))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(onClick = {
                            backStack.clear()
                            backStack.add(AppRoute.Auth)
                        }) {
                            Text(stringResource(Res.string.auth_title))
                        }
                    }
                }
            }
        }
    )
}