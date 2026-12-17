package com.example.recipesapp.data.local.db.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import com.example.recipesapp.data.local.db.entity.IngredientEntity
import com.example.recipesapp.data.local.db.entity.RecipeDetailsEntity
import com.example.recipesapp.data.local.db.entity.RecipeEntity

// Зв'язок 1:1 (Recipe -> RecipeDetails)
data class RecipeWithDetails(
    @Embedded val recipe: RecipeEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["recipeId"]
    )
    val details: RecipeDetailsEntity?
)

// Зв'язок 1:N (Recipe -> List<Ingredient>)
data class RecipeWithIngredients(
    @Embedded val recipe: RecipeEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["recipeId"]
    )
    val ingredients: List<IngredientEntity>
)

// Повний збережений рецепт для відображення в UI (1:1 + 1:N)
data class FullSavedRecipe(
    @Embedded val recipe: RecipeEntity,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["recipeId"]
    )
    val details: RecipeDetailsEntity?,
    @Relation(
        parentColumns = ["id"],
        entityColumns = ["recipeId"]
    )
    val ingredients: List<IngredientEntity>
)