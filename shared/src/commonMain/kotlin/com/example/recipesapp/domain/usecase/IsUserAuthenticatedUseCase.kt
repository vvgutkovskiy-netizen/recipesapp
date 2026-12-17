package com.example.recipesapp.domain.usecase

import com.example.recipesapp.domain.repository.AuthRepository

class IsUserAuthenticatedUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Boolean {
        return authRepository.isUserAuthenticated()
    }
}