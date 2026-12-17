package com.example.recipesapp.data.remote

import com.example.recipesapp.data.remote.dto.ApiErrorDto
import com.example.recipesapp.data.remote.dto.LoginRequestDto
import com.example.recipesapp.data.remote.dto.LoginResponseDto
import com.example.recipesapp.data.remote.dto.UserResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.authProvider
import io.ktor.client.plugins.auth.providers.BearerAuthProvider
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.isSuccess

class AuthApiException(
    message: String,
    val statusCode: Int? = null
) : Exception(message)

class AuthApi(
    private val httpClient: HttpClient
) {
    suspend fun login(request: LoginRequestDto): LoginResponseDto {
        val response = httpClient.post("auth/login") {
            setBody(request)
        }
        if (response.status.isSuccess()) {
            return response.body()
        } else {
            val serverMessage = runCatching { response.body<ApiErrorDto>().message }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
            throw AuthApiException(
                message = serverMessage ?: "HTTP ${response.status.value}",
                statusCode = response.status.value
            )
        }
    }

    suspend fun getCurrentUser(): UserResponseDto {
        val response = httpClient.get("auth/me")
        if (response.status.isSuccess()) {
            return response.body()
        } else {
            val serverMessage = runCatching { response.body<ApiErrorDto>().message }
                .getOrNull()
                ?.takeIf { it.isNotBlank() }
            throw AuthApiException(
                message = serverMessage ?: "HTTP ${response.status.value}",
                statusCode = response.status.value
            )
        }
    }

    fun clearTokenCache() {
        httpClient.authProvider<BearerAuthProvider>()?.clearToken()
    }
}