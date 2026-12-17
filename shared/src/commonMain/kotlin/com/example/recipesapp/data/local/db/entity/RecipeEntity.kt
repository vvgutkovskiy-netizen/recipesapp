package com.example.recipesapp.data.local.db.entity

import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Version 1 навмисно не містить поля caloriesPerServing,
 * щоб додати його через міграцію бази даних у наступній лабораторній роботі.
 */
@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val difficulty: String,
    val cuisine: String,
    val rating: Double
)