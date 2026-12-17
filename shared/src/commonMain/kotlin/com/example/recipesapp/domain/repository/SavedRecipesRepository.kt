package com.example.recipesapp.domain.repository

import com.example.recipesapp.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

interface SavedRecipesRepository {
    fun observeSavedRecipes(): Flow<List<Recipe>>
    fun observeSavedRecipeIds(): Flow<Set<Int>>
    suspend fun toggleSaveRecipe(recipe: Recipe)
}