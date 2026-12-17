package com.example.recipesapp.data.repository

import co.touchlab.kermit.Logger
import com.example.recipesapp.data.local.db.dao.IngredientDao
import com.example.recipesapp.data.local.db.dao.RecipeDao
import com.example.recipesapp.data.local.db.dao.RecipeDetailsDao
import com.example.recipesapp.data.local.db.entity.IngredientEntity
import com.example.recipesapp.data.local.db.entity.RecipeDetailsEntity
import com.example.recipesapp.data.local.db.entity.RecipeEntity
import com.example.recipesapp.data.local.db.relation.FullSavedRecipe
import com.example.recipesapp.domain.model.Recipe
import com.example.recipesapp.domain.repository.SavedRecipesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SavedRecipesRepositoryImpl(
    private val recipeDao: RecipeDao,
    private val recipeDetailsDao: RecipeDetailsDao,
    private val ingredientDao: IngredientDao
) : SavedRecipesRepository {

    override fun observeSavedRecipes(): Flow<List<Recipe>> {
        return recipeDao.observeFullRecipes().map { rows ->
            rows.map { it.toDomain() }
        }
    }

    override fun observeSavedRecipeIds(): Flow<Set<Int>> {
        return recipeDao.observeSavedIds().map { it.toSet() }
    }

    override suspend fun toggleSaveRecipe(recipe: Recipe) {
        if (recipeDao.existsById(recipe.id)) {
            recipeDao.deleteById(recipe.id)
            Logger.i("SavedRecipesRepository") { "Removed recipe id=${recipe.id} (${recipe.name}) from DB" }
        } else {
            recipeDao.insert(recipe.toEntity())
            recipeDetailsDao.insert(recipe.toDetailsEntity())
            ingredientDao.deleteByRecipeId(recipe.id)
            if (recipe.ingredients.isNotEmpty()) {
                ingredientDao.insertAll(recipe.toIngredientEntities())
            }
            Logger.i("SavedRecipesRepository") { "Saved recipe id=${recipe.id} (${recipe.name}) to DB" }
        }
    }

    private fun Recipe.toEntity(): RecipeEntity = RecipeEntity(
        id = id,
        name = name,
        prepTimeMinutes = prepTimeMinutes,
        cookTimeMinutes = cookTimeMinutes,
        servings = servings,
        difficulty = difficulty,
        cuisine = cuisine,
        rating = rating
    )

    private fun Recipe.toDetailsEntity(): RecipeDetailsEntity = RecipeDetailsEntity(
        recipeId = id,
        image = image,
        reviewCount = reviewCount,
        tagsJoined = tags.joinToString(LIST_SEPARATOR),
        mealTypeJoined = mealType.joinToString(LIST_SEPARATOR),
        instructionsJoined = instructions.joinToString(LIST_SEPARATOR)
    )

    private fun Recipe.toIngredientEntities(): List<IngredientEntity> =
        ingredients.mapIndexed { index, item ->
            IngredientEntity(
                recipeId = id,
                name = item,
                orderIndex = index
            )
        }

    private fun FullSavedRecipe.toDomain(): Recipe = Recipe(
        id = recipe.id,
        name = recipe.name,
        ingredients = ingredients.sortedBy { it.orderIndex }.map { it.name },
        instructions = details?.instructionsJoined.splitNonBlank(),
        prepTimeMinutes = recipe.prepTimeMinutes,
        cookTimeMinutes = recipe.cookTimeMinutes,
        servings = recipe.servings,
        difficulty = recipe.difficulty,
        cuisine = recipe.cuisine,
        caloriesPerServing = 0, // Пропущено у схемі v1 для міграції у наступній лабораторній
        tags = details?.tagsJoined.splitNonBlank(),
        image = details?.image.orEmpty(),
        rating = recipe.rating,
        reviewCount = details?.reviewCount ?: 0,
        mealType = details?.mealTypeJoined.splitNonBlank()
    )

    private fun String?.splitNonBlank(): List<String> {
        if (this.isNullOrBlank()) return emptyList()
        return split(LIST_SEPARATOR).filter { it.isNotBlank() }
    }

    companion object {
        private const val LIST_SEPARATOR = "\u001F"
    }
}