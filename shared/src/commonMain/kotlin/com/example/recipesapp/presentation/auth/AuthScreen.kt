package com.example.recipesapp.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowHeightSizeClass
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import recipesapp.shared.generated.resources.Res
import recipesapp.shared.generated.resources.auth_btn_sign_in
import recipesapp.shared.generated.resources.auth_demo_hint
import recipesapp.shared.generated.resources.auth_error_invalid_credentials
import recipesapp.shared.generated.resources.auth_error_network
import recipesapp.shared.generated.resources.auth_error_password_empty
import recipesapp.shared.generated.resources.auth_error_password_short
import recipesapp.shared.generated.resources.auth_error_unknown
import recipesapp.shared.generated.resources.auth_error_username_empty
import recipesapp.shared.generated.resources.auth_error_username_short
import recipesapp.shared.generated.resources.auth_error_username_spaces
import recipesapp.shared.generated.resources.auth_hide_password
import recipesapp.shared.generated.resources.auth_password_label
import recipesapp.shared.generated.resources.auth_password_placeholder
import recipesapp.shared.generated.resources.auth_show_password
import recipesapp.shared.generated.resources.auth_subtitle
import recipesapp.shared.generated.resources.auth_title
import recipesapp.shared.generated.resources.auth_username_label
import recipesapp.shared.generated.resources.auth_username_placeholder
import recipesapp.shared.generated.resources.btn_reset_onboarding

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onSignInSuccess: (String) -> Unit = {},
    onResetOnboarding: () -> Unit = {},
    windowSizeClass: WindowSizeClass = currentWindowAdaptiveInfo().windowSizeClass
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val passwordFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is AuthEffect.SignInSuccess -> {
                    onSignInSuccess(effect.username)
                }

                is AuthEffect.ShowError -> {
                    val message = when (val error = effect.error) {
                        AuthError.InvalidCredentials -> getString(Res.string.auth_error_invalid_credentials)
                        AuthError.Network -> getString(Res.string.auth_error_network)
                        is AuthError.Server -> error.message
                        AuthError.Unknown -> getString(Res.string.auth_error_unknown)
                    }
                    snackbarHostState.showSnackbar(
                        message = message,
                        duration = SnackbarDuration.Short
                    )
                }
            }
        }
    }

    val usernameErrorText = when (state.usernameError) {
        UsernameError.EMPTY -> stringResource(Res.string.auth_error_username_empty)
        UsernameError.TOO_SHORT -> stringResource(Res.string.auth_error_username_short)
        UsernameError.CONTAINS_SPACES -> stringResource(Res.string.auth_error_username_spaces)
        null -> null
    }

    val passwordErrorText = when (state.passwordError) {
        PasswordError.EMPTY -> stringResource(Res.string.auth_error_password_empty)
        PasswordError.TOO_SHORT -> stringResource(Res.string.auth_error_password_short)
        null -> null
    }

    val onSubmit = {
        if (!state.isLoading) {
            keyboardController?.hide()
            viewModel.onIntent(AuthIntent.SignInClicked)
        }
    }

    val widthClass = windowSizeClass.windowWidthSizeClass
    val heightClass = windowSizeClass.windowHeightSizeClass
    val isTwoPane = widthClass == WindowWidthSizeClass.EXPANDED ||
        heightClass == WindowHeightSizeClass.COMPACT
    val isMedium = widthClass == WindowWidthSizeClass.MEDIUM && !isTwoPane

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center
        ) {
            if (isTwoPane) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 960.dp)
                        .padding(horizontal = 32.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.Center
                    ) {
                        AuthHeader(centered = false)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(Res.string.auth_demo_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            enabled = !state.isLoading,
                            onClick = onResetOnboarding
                        ) {
                            Text(stringResource(Res.string.btn_reset_onboarding))
                        }
                    }

                    Box(
                        modifier = Modifier.weight(1.2f),
                        contentAlignment = Alignment.Center
                    ) {
                        AuthFormCard(
                            modifier = Modifier.widthIn(max = 460.dp),
                            state = state,
                            usernameErrorText = usernameErrorText,
                            passwordErrorText = passwordErrorText,
                            passwordFocusRequester = passwordFocusRequester,
                            onIntent = viewModel::onIntent,
                            onSubmit = onSubmit
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isMedium) Modifier.widthIn(max = 480.dp) else Modifier)
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    AuthHeader(centered = true)
                    Spacer(modifier = Modifier.height(28.dp))

                    AuthFormCard(
                        state = state,
                        usernameErrorText = usernameErrorText,
                        passwordErrorText = passwordErrorText,
                        passwordFocusRequester = passwordFocusRequester,
                        onIntent = viewModel::onIntent,
                        onSubmit = onSubmit
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = stringResource(Res.string.auth_demo_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    TextButton(
                        enabled = !state.isLoading,
                        onClick = onResetOnboarding
                    ) {
                        Text(stringResource(Res.string.btn_reset_onboarding))
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthHeader(centered: Boolean) {
    val alignment = if (centered) Alignment.CenterHorizontally else Alignment.Start
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start

    Column(
        horizontalAlignment = alignment
    ) {
        Text(text = "🍽️", fontSize = 56.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(Res.string.auth_title),
            style = MaterialTheme.typography.headlineMedium,
            textAlign = textAlign
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(Res.string.auth_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            textAlign = textAlign
        )
    }
}

@Composable
private fun AuthFormCard(
    state: AuthState,
    usernameErrorText: String?,
    passwordErrorText: String?,
    passwordFocusRequester: FocusRequester,
    onIntent: (AuthIntent) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.username,
                onValueChange = { onIntent(AuthIntent.UsernameChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading,
                label = { Text(stringResource(Res.string.auth_username_label)) },
                placeholder = { Text(stringResource(Res.string.auth_username_placeholder)) },
                singleLine = true,
                isError = usernameErrorText != null,
                supportingText = usernameErrorText?.let { error ->
                    { Text(text = error) }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(
                    onNext = {
                        passwordFocusRequester.requestFocus()
                    }
                ),
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = state.password,
                onValueChange = { onIntent(AuthIntent.PasswordChanged(it)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(passwordFocusRequester),
                enabled = !state.isLoading,
                label = { Text(stringResource(Res.string.auth_password_label)) },
                placeholder = { Text(stringResource(Res.string.auth_password_placeholder)) },
                singleLine = true,
                isError = passwordErrorText != null,
                supportingText = passwordErrorText?.let { error ->
                    { Text(text = error) }
                },
                visualTransformation = if (state.isPasswordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        enabled = !state.isLoading,
                        onClick = { onIntent(AuthIntent.TogglePasswordVisibility) }
                    ) {
                        Text(
                            text = stringResource(
                                if (state.isPasswordVisible) {
                                    Res.string.auth_hide_password
                                } else {
                                    Res.string.auth_show_password
                                }
                            )
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onSubmit() }
                ),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                enabled = !state.isLoading,
                onClick = onSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = stringResource(Res.string.auth_btn_sign_in),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}