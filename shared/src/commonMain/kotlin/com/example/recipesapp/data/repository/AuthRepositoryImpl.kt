package com.example.recipesapp.data.repository

import co.touchlab.kermit.Logger
import com.example.recipesapp.data.remote.AuthApi
import com.example.recipesapp.data.remote.dto.LoginRequestDto
import com.example.recipesapp.data.storage.TokenStorage
import com.example.recipesapp.domain.model.AuthUser
import com.example.recipesapp.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException

class AuthRepositoryImpl(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<AuthUser> {
        return try {
            val response = authApi.login(
                LoginRequestDto(
                    username = username.trim(),
                    password = password
                )
            )
            tokenStorage.saveTokens(
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                username = response.username
            )
            authApi.clearTokenCache()
            Logger.i("AuthRepository") { "Login succeeded, tokens saved securely via KSafe" }

            Result.success(
                AuthUser(
                    id = response.id,
                    username = response.username,
                    email = response.email,
                    firstName = response.firstName,
                    lastName = response.lastName,
                    image = response.image
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("AuthRepository", e) { "Login request failed: ${e.message}" }
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): Result<AuthUser> {
        return try {
            val response = authApi.getCurrentUser()
            Result.success(
                AuthUser(
                    id = response.id,
                    username = response.username,
                    email = response.email,
                    firstName = response.firstName,
                    lastName = response.lastName,
                    image = response.image
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("AuthRepository", e) { "Failed to fetch current user: ${e.message}" }
            Result.failure(e)
        }
    }

    override fun isUserAuthenticated(): Boolean {
        return tokenStorage.hasTokens()
    }

    override fun getSavedUsername(): String? {
        return tokenStorage.getSavedUsername()
    }

    override fun logout() {
        tokenStorage.clearTokens()
        authApi.clearTokenCache()
        Logger.i("AuthRepository") { "User logged out, tokens cleared from KSafe" }
    }
}