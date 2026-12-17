package com.example.recipeapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/*
 * SHOPPING ITEM (Room entity)
 *
 * One line on the shopping list, stored in the
 * "shopping_items" table.
 *
 * recipeId links the item back to the recipe it came from.
 * It is null when the user adds the item by hand.
 * Deleting a recipe does not delete its shopping items.
 */
@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val isBought: Boolean = false,
    val recipeId: Int? = null
)
