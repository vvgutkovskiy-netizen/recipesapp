package com.example.recipesapp.domain.usecase

import com.example.recipesapp.domain.model.AuthUser
import com.example.recipesapp.domain.repository.AuthRepository

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): Result<AuthUser> {
        return authRepository.login(username, password)
    }
}