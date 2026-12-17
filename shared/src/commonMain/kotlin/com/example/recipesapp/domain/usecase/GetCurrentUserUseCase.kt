package com.example.recipesapp.domain.usecase

import com.example.recipesapp.domain.model.AuthUser
import com.example.recipesapp.domain.repository.AuthRepository

class GetCurrentUserUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<AuthUser> {
        return authRepository.getCurrentUser()
    }
}