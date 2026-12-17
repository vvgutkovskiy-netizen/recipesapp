package com.example.recipesapp.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(
    val username: String,
    val password: String,
    val expiresInMins: Int = 30
)

@Serializable
data class LoginResponseDto(
    val id: Int,
    val username: String,
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val image: String = "",
    val accessToken: String,
    val refreshToken: String
)

@Serializable
data class RefreshTokenRequestDto(
    val refreshToken: String,
    val expiresInMins: Int = 30
)

@Serializable
data class RefreshTokenResponseDto(
    val accessToken: String,
    val refreshToken: String
)

@Serializable
data class UserResponseDto(
    val id: Int,
    val username: String,
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val image: String = ""
)

@Serializable
data class ApiErrorDto(
    val message: String = ""
)