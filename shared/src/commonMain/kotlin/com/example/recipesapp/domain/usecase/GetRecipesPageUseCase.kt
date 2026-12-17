package com.example.recipesapp.domain.usecase

import com.example.recipesapp.domain.model.RecipesPage
import com.example.recipesapp.domain.repository.RecipesRepository

class GetRecipesPageUseCase(
    private val recipesRepository: RecipesRepository
) {
    suspend operator fun invoke(limit: Int, skip: Int): Result<RecipesPage> {
        return recipesRepository.getRecipesPage(limit = limit, skip = skip)
    }
}