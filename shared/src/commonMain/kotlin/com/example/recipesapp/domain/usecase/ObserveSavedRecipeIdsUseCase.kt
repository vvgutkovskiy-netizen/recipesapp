package com.example.recipesapp.domain.usecase

import com.example.recipesapp.domain.repository.SavedRecipesRepository
import kotlinx.coroutines.flow.Flow

class ObserveSavedRecipeIdsUseCase(
    private val savedRecipesRepository: SavedRecipesRepository
) {
    operator fun invoke(): Flow<Set<Int>> {
        return savedRecipesRepository.observeSavedRecipeIds()
    }
}