package com.example.recipesapp.domain.model

data class Recipe(
    val id: Int,
    val name: String,
    val ingredients: List<String>,
    val instructions: List<String>,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val difficulty: String,
    val cuisine: String,
    val caloriesPerServing: Int,
    val tags: List<String>,
    val image: String,
    val rating: Double,
    val reviewCount: Int,
    val mealType: List<String>
) {
    val totalTimeMinutes: Int
        get() = prepTimeMinutes + cookTimeMinutes
}

data class RecipesPage(
    val items: List<Recipe>,
    val total: Int,
    val skip: Int,
    val limit: Int
) {
    val hasMore: Boolean
        get() = skip + items.size < total
}