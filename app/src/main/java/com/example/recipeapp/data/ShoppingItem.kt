package com.example.recipeapp.data

/*
 * SHOPPING ITEM
 *
 * One line on the shopping list.
 * recipeId links the item back to the recipe it came from.
 * It is null when the user adds the item by hand.
 */
data class ShoppingItem(
    val id: Int = 0,
    val name: String,
    val isBought: Boolean = false,
    val recipeId: Int? = null
)
