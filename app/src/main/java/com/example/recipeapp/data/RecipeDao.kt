package com.example.recipeapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/*
 * RECIPE DAO
 *
 * Declares the reads and writes for the recipes table.
 * Room generates the code that runs them.
 *
 * Flow = the list updates by itself when the table changes.
 * suspend = runs in a coroutine, off the main thread.
 */
@Dao
interface RecipeDao {

    // READ - all recipes, A to Z
    @Query("SELECT * FROM recipes ORDER BY name ASC")
    fun getAllRecipes(): Flow<List<Recipe>>

    // CREATE
    @Insert
    suspend fun insert(recipe: Recipe)

    // UPDATE
    @Update
    suspend fun update(recipe: Recipe)

    // DELETE
    @Delete
    suspend fun delete(recipe: Recipe)
}
