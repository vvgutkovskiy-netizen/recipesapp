package com.example.recipesapp.domain.repository

import com.example.recipesapp.domain.model.RecipesPage

interface RecipesRepository {
    suspend fun getRecipesPage(limit: Int, skip: Int): Result<RecipesPage>
}