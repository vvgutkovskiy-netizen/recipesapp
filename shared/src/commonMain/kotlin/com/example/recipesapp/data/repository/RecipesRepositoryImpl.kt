package com.example.recipesapp.data.repository

import co.touchlab.kermit.Logger
import com.example.recipesapp.data.remote.RecipesApi
import com.example.recipesapp.data.remote.dto.RecipeDto
import com.example.recipesapp.domain.model.Recipe
import com.example.recipesapp.domain.model.RecipesPage
import com.example.recipesapp.domain.repository.RecipesRepository
import kotlinx.coroutines.CancellationException

class RecipesRepositoryImpl(
    private val recipesApi: RecipesApi
) : RecipesRepository {

    override suspend fun getRecipesPage(limit: Int, skip: Int): Result<RecipesPage> {
        return try {
            val response = recipesApi.getRecipes(limit = limit, skip = skip)
            val page = RecipesPage(
                items = response.recipes.map { it.toDomain() },
                total = response.total,
                skip = response.skip,
                limit = response.limit
            )
            Logger.d("RecipesRepository") {
                "Loaded ${page.items.size} recipes (skip=${page.skip}, total=${page.total})"
            }
            Result.success(page)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("RecipesRepository", e) { "Failed to load recipes page: ${e.message}" }
            Result.failure(e)
        }
    }

    private fun RecipeDto.toDomain(): Recipe = Recipe(
        id = id,
        name = name,
        ingredients = ingredients,
        instructions = instructions,
        prepTimeMinutes = prepTimeMinutes,
        cookTimeMinutes = cookTimeMinutes,
        servings = servings,
        difficulty = difficulty,
        cuisine = cuisine,
        caloriesPerServing = caloriesPerServing,
        tags = tags,
        image = image,
        rating = rating,
        reviewCount = reviewCount,
        mealType = mealType
    )
}