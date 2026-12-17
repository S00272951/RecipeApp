package com.example.recipeapp

import com.example.recipeapp.data.Recipe
import com.example.recipeapp.data.ingredientList
import com.example.recipeapp.data.stepList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/*
 * LOCAL UNIT TESTS (run on the computer, no emulator needed)
 *
 * Check that the ingredients and steps text is turned
 * into lists correctly. These lists are used by the
 * detail screen, cooking mode and "Add to shopping list".
 */
class RecipeTest {

    // Helper to make a recipe with only the fields we care about
    private fun recipe(ingredients: String = "", steps: String = "") =
        Recipe(name = "Test", minutes = 10, ingredients = ingredients, steps = steps)

    @Test
    fun ingredientList_splitsOnePerLine() {
        val result = recipe(ingredients = "200g pasta\n2 eggs\n50g cheese").ingredientList()
        assertEquals(listOf("200g pasta", "2 eggs", "50g cheese"), result)
    }

    @Test
    fun ingredientList_ignoresBlankLinesAndSpaces() {
        val result = recipe(ingredients = "  flour  \n\n   \nmilk").ingredientList()
        assertEquals(listOf("flour", "milk"), result)
    }

    @Test
    fun stepList_keepsStepsInOrder() {
        val result = recipe(steps = "Boil\nMix\nServe").stepList()
        assertEquals("Boil", result[0])
        assertEquals("Serve", result[2])
    }

    @Test
    fun stepList_emptyText_givesEmptyList() {
        assertTrue(recipe(steps = "").stepList().isEmpty())
    }
}
