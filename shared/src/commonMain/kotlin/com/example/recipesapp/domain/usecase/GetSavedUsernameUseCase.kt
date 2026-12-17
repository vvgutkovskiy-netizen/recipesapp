package com.example.recipesapp.domain.usecase

import com.example.recipesapp.domain.repository.AuthRepository

class GetSavedUsernameUseCase(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): String {
        return authRepository.getSavedUsername().orEmpty()
    }
}