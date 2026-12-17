package com.example.recipesapp.data.local.db.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import androidx.room3.Update
import com.example.recipesapp.data.local.db.entity.RecipeEntity
import com.example.recipesapp.data.local.db.relation.FullSavedRecipe
import com.example.recipesapp.data.local.db.relation.RecipeWithDetails
import com.example.recipesapp.data.local.db.relation.RecipeWithIngredients
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: RecipeEntity)

    @Update
    suspend fun update(recipe: RecipeEntity)

    @Delete
    suspend fun delete(recipe: RecipeEntity)

    @Query("DELETE FROM recipes WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM recipes ORDER BY id ASC")
    fun observeAll(): Flow<List<RecipeEntity>>

    @Query("SELECT id FROM recipes")
    fun observeSavedIds(): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM recipes WHERE id = :id)")
    suspend fun existsById(id: Int): Boolean

    @Transaction
    @Query("SELECT * FROM recipes ORDER BY id ASC")
    fun observeRecipesWithDetails(): Flow<List<RecipeWithDetails>>

    @Transaction
    @Query("SELECT * FROM recipes ORDER BY id ASC")
    fun observeRecipesWithIngredients(): Flow<List<RecipeWithIngredients>>

    @Transaction
    @Query("SELECT * FROM recipes ORDER BY id ASC")
    fun observeFullRecipes(): Flow<List<FullSavedRecipe>>
}