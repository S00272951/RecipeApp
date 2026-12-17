package com.example.recipeapp.data

/*
 * RECIPE
 *
 * One saved recipe.
 * Ingredients and steps are stored as plain text,
 * one per line, so the user can type them into a
 * normal text field.
 */
data class Recipe(
    val id: Int = 0,
    val name: String,
    val minutes: Int,
    val ingredients: String,
    val steps: String,
    val photoPath: String? = null
)

// Turns the ingredients text into a list (one per line).
fun Recipe.ingredientList(): List<String> =
    ingredients.lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }

// Turns the steps text into a list (one per line).
fun Recipe.stepList(): List<String> =
    steps.lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
