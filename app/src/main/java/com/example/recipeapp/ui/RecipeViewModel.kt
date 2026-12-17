package com.example.recipeapp.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.recipeapp.data.Recipe
import com.example.recipeapp.data.RecipeDatabase
import com.example.recipeapp.data.ShoppingItem
import com.example.recipeapp.data.ingredientList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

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
 * Connects the screens to the Room database.
 * State goes down to the screens as StateFlow,
 * events come back up through the functions below.
 *
 * AndroidViewModel gives us the Application,
 * which Room needs to open the database.
 */
class RecipeViewModel(application: Application) : AndroidViewModel(application) {

    // 1. Get the database and the DAOs
    private val database = RecipeDatabase.getDatabase(application)
    private val recipeDao = database.recipeDao()
    private val shoppingDao = database.shoppingDao()

    // 2. Screen state (only the ViewModel can change it)
    private val _uiState = MutableStateFlow(RecipeUiState())
    val uiState: StateFlow<RecipeUiState> = _uiState.asStateFlow()

    // 3. READ - recipes from Room, turned into a StateFlow for Compose
    val recipes: StateFlow<List<Recipe>> =
        recipeDao.getAllRecipes().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // 4. READ - shopping items from Room
    val shoppingItems: StateFlow<List<ShoppingItem>> =
        shoppingDao.getAllItems().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // 5. Remember which recipe was opened (null = new recipe)
    fun selectRecipe(id: Int?) {
        _uiState.update { it.copy(selectedRecipeId = id) }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setThemeMode(mode: String) {
        _uiState.update { it.copy(themeMode = mode) }
    }

    // 6. CREATE or UPDATE a recipe (id 0 means it is new)
    fun saveRecipe(recipe: Recipe) {
        viewModelScope.launch {
            if (recipe.id == 0) {
                recipeDao.insert(recipe)
            } else {
                recipeDao.update(recipe)
            }
        }
    }

    // 7. DELETE a recipe
    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            recipeDao.delete(recipe)
        }
    }

    // 8. CREATE shopping items from a recipe's ingredients
    fun addRecipeToShoppingList(recipe: Recipe) {
        viewModelScope.launch {
            val items = recipe.ingredientList().map { ingredient ->
                ShoppingItem(name = ingredient, recipeId = recipe.id)
            }
            shoppingDao.insertAll(items)
        }
    }

    // 9. Shopping list CREATE, UPDATE and DELETE
    fun addShoppingItem(name: String) {
        viewModelScope.launch {
            shoppingDao.insert(ShoppingItem(name = name))
        }
    }

    fun toggleBought(item: ShoppingItem) {
        viewModelScope.launch {
            shoppingDao.update(item.copy(isBought = !item.isBought))
        }
    }

    fun deleteShoppingItem(item: ShoppingItem) {
        viewModelScope.launch {
            shoppingDao.delete(item)
        }
    }

    fun clearBought() {
        viewModelScope.launch {
            shoppingDao.deleteBought()
        }
    }
}
