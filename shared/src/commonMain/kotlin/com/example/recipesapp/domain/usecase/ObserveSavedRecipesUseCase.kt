package com.example.recipesapp.domain.usecase

import com.example.recipesapp.domain.model.Recipe
import com.example.recipesapp.domain.repository.SavedRecipesRepository
import kotlinx.coroutines.flow.Flow

class ObserveSavedRecipesUseCase(
    private val savedRecipesRepository: SavedRecipesRepository
) {
    operator fun invoke(): Flow<List<Recipe>> {
        return savedRecipesRepository.observeSavedRecipes()
    }
}