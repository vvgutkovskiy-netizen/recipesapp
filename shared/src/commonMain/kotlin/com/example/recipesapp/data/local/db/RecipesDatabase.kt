package com.example.recipesapp.data.local.db

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.example.recipesapp.data.local.db.dao.IngredientDao
import com.example.recipesapp.data.local.db.dao.RecipeDao
import com.example.recipesapp.data.local.db.dao.RecipeDetailsDao
import com.example.recipesapp.data.local.db.entity.IngredientEntity
import com.example.recipesapp.data.local.db.entity.RecipeDetailsEntity
import com.example.recipesapp.data.local.db.entity.RecipeEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO

const val RECIPES_DB_NAME = "recipes_app.db"

@Database(
    entities = [
        RecipeEntity::class,
        RecipeDetailsEntity::class,
        IngredientEntity::class
    ],
    version = 1
)
@ConstructedBy(RecipesDatabaseConstructor::class)
abstract class RecipesDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun recipeDetailsDao(): RecipeDetailsDao
    abstract fun ingredientDao(): IngredientDao
}

@Suppress("NO_ACTUAL_FOR_EXPECT", "KotlinNoActualForExpect")
expect object RecipesDatabaseConstructor : RoomDatabaseConstructor<RecipesDatabase> {
    override fun initialize(): RecipesDatabase
}

expect fun getDatabaseBuilder(): RoomDatabase.Builder<RecipesDatabase>

fun getRoomDatabase(
    builder: RoomDatabase.Builder<RecipesDatabase>
): RecipesDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
}