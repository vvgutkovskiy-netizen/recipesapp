package com.example.recipesapp.data.local.db

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

actual fun getDatabaseBuilder(): RoomDatabase.Builder<RecipesDatabase> {
    val dbDir = File(System.getProperty("user.home"), ".recipesapp")
    if (!dbDir.exists()) {
        dbDir.mkdirs()
    }
    val dbFile = File(dbDir, RECIPES_DB_NAME)
    return Room.databaseBuilder<RecipesDatabase>(
        name = dbFile.absolutePath
    )
}