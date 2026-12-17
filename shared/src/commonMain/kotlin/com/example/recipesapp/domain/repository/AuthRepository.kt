package com.example.recipesapp.domain.repository

import com.example.recipesapp.domain.model.AuthUser

interface AuthRepository {
    suspend fun login(username: String, password: String): Result<AuthUser>
    suspend fun getCurrentUser(): Result<AuthUser>
    fun isUserAuthenticated(): Boolean
    fun getSavedUsername(): String?
    fun logout()
}