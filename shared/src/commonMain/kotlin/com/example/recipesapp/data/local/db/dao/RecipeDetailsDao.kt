package com.example.recipesapp.data.local.db.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.recipesapp.data.local.db.entity.RecipeDetailsEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDetailsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(details: RecipeDetailsEntity)

    @Update
    suspend fun update(details: RecipeDetailsEntity)

    @Query("DELETE FROM recipe_details WHERE recipeId = :recipeId")
    suspend fun deleteById(recipeId: Int)

    @Query("SELECT * FROM recipe_details")
    fun observeAll(): Flow<List<RecipeDetailsEntity>>
}