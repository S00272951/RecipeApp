package com.example.recipeapp.ui

import androidx.lifecycle.ViewModel
import com.example.recipeapp.data.DataSource
import com.example.recipeapp.data.Recipe
import com.example.recipeapp.data.ShoppingItem
import com.example.recipeapp.data.ingredientList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/*
 * RECIPE UI STATE
 *
 * Small bits of screen state shared across the app.
 * Defaults describe the first screen the user sees.
 */
data class RecipeUiState(
    val selectedRecipeId: Int? = null,
    val searchQuery: String = "",
    val themeMode: String = "System"
)

/*
 * RECIPE VIEWMODEL
 *
 * Holds the app state so it survives rotation.
 * State goes down to the screens, events come back up
 * through the functions below.
 *
 * Part 1: data is kept in memory.
 * Part 2: the same functions will use Room instead.
 */
class RecipeViewModel : ViewModel() {

    // 1. Screen state (only the ViewModel can change it)
    private val _uiState = MutableStateFlow(RecipeUiState())
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    // 2. Recipes
    private val _recipes = MutableStateFlow(DataSource.recipes)
    val recipes: StateFlow<List<Recipe>> = _recipes.asStateFlow()

    // 3. Shopping list
    private val _shoppingItems = MutableStateFlow(DataSource.shoppingItems)
    val shoppingItems: StateFlow<List<ShoppingItem>> = _shoppingItems.asStateFlow()

    // 4. Remember which recipe was opened (null = new recipe)
    fun selectRecipe(id: Int?) {
        _uiState.update { it.copy(selectedRecipeId = id) }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setThemeMode(mode: String) {
        _uiState.update { it.copy(themeMode = mode) }
    }

    // 5. Create or update a recipe (id 0 means it is new)
    fun saveRecipe(recipe: Recipe) {
        _recipes.update { list ->
            if (recipe.id == 0) {
                val newId = (list.maxOfOrNull { it.id } ?: 0) + 1
                list + recipe.copy(id = newId)
            } else {
                list.map { if (it.id == recipe.id) recipe else it }
            }
        }
    }

    // 6. Delete a recipe
    fun deleteRecipe(recipe: Recipe) {
        _recipes.update { list -> list.filter { it.id != recipe.id } }
    }

    // 7. Copy a recipe's ingredients into the shopping list
    fun addRecipeToShoppingList(recipe: Recipe) {
        _shoppingItems.update { list ->
            var nextId = (list.maxOfOrNull { it.id } ?: 0) + 1
            list + recipe.ingredientList().map { ingredient ->
                ShoppingItem(id = nextId++, name = ingredient, recipeId = recipe.id)
            }
        }
    }

    // 8. Shopping list create, update and delete
    fun addShoppingItem(name: String) {
        _shoppingItems.update { list ->
            val newId = (list.maxOfOrNull { it.id } ?: 0) + 1
            list + ShoppingItem(id = newId, name = name)
        }
    }

    fun toggleBought(item: ShoppingItem) {
        _shoppingItems.update { list ->
            list.map { if (it.id == item.id) it.copy(isBought = !it.isBought) else it }
        }
    }

    fun deleteShoppingItem(item: ShoppingItem) {
        _shoppingItems.update { list -> list.filter { it.id != item.id } }
    }

    fun clearBought() {
        _shoppingItems.update { list -> list.filter { !it.isBought } }
    }
}
