package com.example.recipesapp.domain.model

data class AuthUser(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val image: String
)