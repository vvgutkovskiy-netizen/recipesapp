package com.example.recipesapp.data.local.db.entity

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

@Entity(
    tableName = "recipe_details",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class RecipeDetailsEntity(
    @PrimaryKey val recipeId: Int,
    val image: String,
    val reviewCount: Int,
    val tagsJoined: String,
    val mealTypeJoined: String,
    val instructionsJoined: String
)