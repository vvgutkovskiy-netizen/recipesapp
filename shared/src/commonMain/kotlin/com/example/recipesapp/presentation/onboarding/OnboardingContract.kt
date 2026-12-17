package com.example.recipesapp.presentation.onboarding

sealed interface OnboardingIntent {
    data class PageChanged(val page: Int) : OnboardingIntent
    data object NextClicked : OnboardingIntent
    data object SkipClicked : OnboardingIntent
    data object FinishClicked : OnboardingIntent
}

data class OnboardingState(
    val currentPage: Int = 0,
    val totalPages: Int = 3
) {
    val isLastPage: Boolean
        get() = currentPage >= totalPages - 1
}

sealed interface OnboardingEffect {
    data object NavigateToAuth : OnboardingEffect
}