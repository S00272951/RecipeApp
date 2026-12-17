package com.example.recipeapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/*
 * RECIPE DATABASE
 *
 * Lists the tables (entities) and gives access to the DAOs.
 * getDatabase() makes sure only one copy of the database
 * is ever opened (singleton).
 */
@Database(
    entities = [Recipe::class, ShoppingItem::class],
    version = 1,
    exportSchema = false
)
abstract class RecipeDatabase : RoomDatabase() {

    abstract fun recipeDao(): RecipeDao
    abstract fun shoppingDao(): ShoppingDao

    companion object {

        @Volatile
        private var INSTANCE: RecipeDatabase? = null

        fun getDatabase(context: Context): RecipeDatabase {
            // Return the database if it already exists, otherwise create it
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    RecipeDatabase::class.java,
                    "recipe_database"
                )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
