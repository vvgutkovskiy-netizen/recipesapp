package com.example.recipesapp.domain.usecase

import com.example.recipesapp.domain.model.Recipe
import com.example.recipesapp.domain.repository.SavedRecipesRepository

class ToggleSaveRecipeUseCase(
    private val savedRecipesRepository: SavedRecipesRepository
) {
    suspend operator fun invoke(recipe: Recipe) {
        savedRecipesRepository.toggleSaveRecipe(recipe)
    }
}