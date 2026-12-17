package com.example.recipeapp.ui

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.example.recipeapp.data.Recipe
import com.example.recipeapp.data.RecipeDatabase
import com.example.recipeapp.data.ShoppingItem
import com.example.recipeapp.data.ingredientList
import com.example.recipeapp.worker.ClearBoughtWorker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
    val themeMode: String = "System",
    val pendingPhotoPath: String? = null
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

    // WorkManager runs the background cleanup task
    private val workManager = WorkManager.getInstance(application)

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

    // Photo taken with CameraX, waiting to be saved with the recipe
    fun setPendingPhoto(path: String?) {
        _uiState.update { it.copy(pendingPhotoPath = path) }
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

    // 10. Clear bought items using WorkManager (ClearBoughtWorker)
    fun clearBought() {

        // a) Create a request to run the Worker once
        val request = OneTimeWorkRequestBuilder<ClearBoughtWorker>().build()

        // b) Send the request to WorkManager
        workManager.enqueue(request)

        // c) Wait for the result and tell the user how many were removed
        viewModelScope.launch {
            val info = workManager.getWorkInfoByIdFlow(request.id)
                .first { it?.state?.isFinished == true }

            val message = if (info != null && info.state == WorkInfo.State.SUCCEEDED) {
                val removed = info.outputData.getInt(ClearBoughtWorker.KEY_REMOVED, 0)
                "Removed $removed bought items"
            } else {
                "Could not clear bought items"
            }
            Toast.makeText(getApplication(), message, Toast.LENGTH_SHORT).show()
        }
    }
}
