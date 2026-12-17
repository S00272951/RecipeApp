package com.example.recipeapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/*
 * SHOPPING DAO
 *
 * Declares the reads and writes for the shopping_items table.
 */
@Dao
interface ShoppingDao {

    // READ - all items, oldest first
    @Query("SELECT * FROM shopping_items ORDER BY id ASC")
    fun getAllItems(): Flow<List<ShoppingItem>>

    // CREATE - one item typed by the user
    @Insert
    suspend fun insert(item: ShoppingItem)

    // CREATE - many items at once (a recipe's ingredients)
    @Insert
    suspend fun insertAll(items: List<ShoppingItem>)

    // UPDATE - tick or untick an item
    @Update
    suspend fun update(item: ShoppingItem)

    // DELETE - one item
    @Delete
    suspend fun delete(item: ShoppingItem)

    // DELETE - every bought item, returns how many were removed
    // (also used by the WorkManager task, ClearBoughtWorker)
    @Query("DELETE FROM shopping_items WHERE isBought = 1")
    suspend fun deleteBought(): Int
}
