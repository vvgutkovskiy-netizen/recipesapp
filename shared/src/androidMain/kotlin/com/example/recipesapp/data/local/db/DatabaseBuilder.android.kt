package com.example.recipesapp.data.local.db

import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.example.recipesapp.data.storage.getAndroidContext

actual fun getDatabaseBuilder(): RoomDatabase.Builder<RecipesDatabase> {
    val appContext = getAndroidContext()
    val dbFile = appContext.getDatabasePath(RECIPES_DB_NAME)
    return Room.databaseBuilder<RecipesDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}