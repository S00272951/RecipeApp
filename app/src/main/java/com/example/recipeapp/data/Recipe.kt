package com.example.recipeapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/*
 * RECIPE (Room entity)
 *
 * @Entity maps this data class to the "recipes" table.
 * Each property becomes a column.
 *
 * Ingredients and steps are stored as plain text,
 * one per line, so the user can type them into a
 * normal text field.
 */
@Entity(tableName = "recipes")
data class Recipe(
    @PrimaryKey(autoGenerate = true)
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
