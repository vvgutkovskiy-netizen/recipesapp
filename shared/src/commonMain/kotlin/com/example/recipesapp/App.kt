package com.example.recipesapp

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import co.touchlab.kermit.Logger
import com.example.recipesapp.theme.AppTheme
import com.russhwolf.settings.Settings
import org.jetbrains.compose.resources.stringResource
import recipesapp.shared.generated.resources.Res
import recipesapp.shared.generated.resources.btn_reset_onboarding
import recipesapp.shared.generated.resources.home_title

@Composable
fun App() {
    val settings = remember { Settings() }
    var isOnboardingDone by remember {
        mutableStateOf(settings.getBoolean("onboarding_done", false))
    }

    AppTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            if (!isOnboardingDone) {
                OnboardingScreen(
                    settings = settings,
                    onFinish = { isOnboardingDone = true }
                )
            } else {
                // Тимчасовий головний екран (сюди в наступних лабах додадуться рецепти з DummyJSON)
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(Res.string.home_title),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = {
                        settings.putBoolean("onboarding_done", false)
                        Logger.d("App") { "Onboarding reset" }
                        isOnboardingDone = false
                    }) {
                        Text(stringResource(Res.string.btn_reset_onboarding))
                    }
                }
            }
        }
    }
}