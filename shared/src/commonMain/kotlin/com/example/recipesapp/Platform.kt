package com.example.recipesapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
