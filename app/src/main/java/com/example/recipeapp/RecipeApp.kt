package com.example.recipeapp

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.recipeapp.ui.AddEditRecipeScreen
import com.example.recipeapp.ui.CameraScreen
import com.example.recipeapp.ui.CookingModeScreen
import com.example.recipeapp.ui.OnboardingScreen
import com.example.recipeapp.ui.RecipeDetailScreen
import com.example.recipeapp.ui.RecipeListScreen
import com.example.recipeapp.ui.RecipeViewModel
import com.example.recipeapp.ui.SettingsScreen
import com.example.recipeapp.ui.ShoppingListScreen
import com.example.recipeapp.ui.theme.RecipeAppTheme

/*
 * RECIPE APP - NAVIGATION
 *
 * 1. RecipeScreen gives every screen one route and a title
 * 2. rememberNavController keeps the navigation state
 * 3. NavHost maps each route to a screen
 * 4. Screens get data and callbacks, not the NavController
 *
 * The three main screens (Recipes, Shopping, Settings) use
 * a bottom bar in portrait and a navigation rail in landscape.
 * Other screens use the back arrow in the top app bar.
 */
enum class RecipeScreen(val title: String) {
    Onboarding("Welcome"),
    RecipeList("Recipes"),
    RecipeDetail("Recipe"),
    AddEditRecipe("Add or edit recipe"),
    ShoppingList("Shopping list"),
    Settings("Settings"),
    CookingMode("Cooking mode"),
    Camera("Take photo")
}

// Screens that show the bottom bar / rail
private val topLevelScreens = listOf(
    RecipeScreen.RecipeList,
    RecipeScreen.ShoppingList,
    RecipeScreen.Settings
)

@Composable
fun RecipeApp(
    viewModel: RecipeViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    // 1. Collect state from the ViewModel
    val uiState by viewModel.uiState.collectAsState()
    val recipes by viewModel.recipes.collectAsState()
    val shoppingItems by viewModel.shoppingItems.collectAsState()

    // 2. Work out the current screen from the back stack
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentScreen = RecipeScreen.valueOf(
        backStackEntry?.destination?.route ?: RecipeScreen.Onboarding.name
    )

    // 3. Portrait or landscape?
    val isLandscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val showTabs = currentScreen in topLevelScreens

    // 4. Light or dark theme from Settings
    val darkTheme = when (uiState.themeMode) {
        "Light" -> false
        "Dark" -> true
        else -> isSystemInDarkTheme()
    }

    RecipeAppTheme(darkTheme = darkTheme) {

        Scaffold(
            topBar = {
                if (currentScreen != RecipeScreen.Onboarding) {
                    RecipeAppBar(
                        currentScreen = currentScreen,
                        canNavigateBack = !showTabs && navController.previousBackStackEntry != null,
                        navigateUp = { navController.navigateUp() }
                    )
                }
            },
            bottomBar = {
                if (showTabs && !isLandscape) {
                    RecipeBottomBar(
                        currentScreen = currentScreen,
                        onTabSelected = { navigateToTab(navController, it) }
                    )
                }
            }
        ) { innerPadding ->

            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {

                // 5. Navigation rail in landscape
                if (showTabs && isLandscape) {
                    RecipeNavigationRail(
                        currentScreen = currentScreen,
                        onTabSelected = { navigateToTab(navController, it) }
                    )
                }

                // 6. NavHost: Onboarding opens first
                NavHost(
                    navController = navController,
                    startDestination = RecipeScreen.Onboarding.name,
                    modifier = Modifier.weight(1f)
                ) {

                    composable(route = RecipeScreen.Onboarding.name) {
                        OnboardingScreen(
                            onGetStartedClicked = {
                                // Remove Onboarding so Back does not return to it
                                navController.navigate(RecipeScreen.RecipeList.name) {
                                    popUpTo(RecipeScreen.Onboarding.name) { inclusive = true }
                                }
                            }
                        )
                    }

                    composable(route = RecipeScreen.RecipeList.name) {
                        RecipeListScreen(
                            recipes = recipes.filter {
                                it.name.contains(uiState.searchQuery, ignoreCase = true)
                            },
                            searchQuery = uiState.searchQuery,
                            onSearchChanged = { viewModel.updateSearch(it) },
                            onRecipeClicked = { recipe ->
                                viewModel.selectRecipe(recipe.id)
                                navController.navigate(RecipeScreen.RecipeDetail.name)
                            },
                            onAddClicked = {
                                viewModel.selectRecipe(null)
                                viewModel.setPendingPhoto(null)
                                navController.navigate(RecipeScreen.AddEditRecipe.name)
                            }
                        )
                    }

                    composable(route = RecipeScreen.RecipeDetail.name) {
                        val recipe = recipes.find { it.id == uiState.selectedRecipeId }
                        if (recipe != null) {
                            RecipeDetailScreen(
                                recipe = recipe,
                                onEditClicked = {
                                    viewModel.setPendingPhoto(null)
                                    navController.navigate(RecipeScreen.AddEditRecipe.name)
                                },
                                onDeleteConfirmed = {
                                    navController.navigateUp()
                                    viewModel.deleteRecipe(recipe)
                                },
                                onAddToShoppingClicked = {
                                    viewModel.addRecipeToShoppingList(recipe)
                                    navigateToTab(navController, RecipeScreen.ShoppingList)
                                },
                                onStartCookingClicked = {
                                    navController.navigate(RecipeScreen.CookingMode.name)
                                }
                            )
                        }
                    }

                    composable(route = RecipeScreen.AddEditRecipe.name) {
                        val recipe = recipes.find { it.id == uiState.selectedRecipeId }
                        AddEditRecipeScreen(
                            recipe = recipe,
                            // New photo from the camera, or the saved one
                            photoPath = uiState.pendingPhotoPath ?: recipe?.photoPath,
                            onTakePhotoClicked = {
                                navController.navigate(RecipeScreen.Camera.name)
                            },
                            onSaveClicked = { newRecipe ->
                                viewModel.saveRecipe(newRecipe)
                                viewModel.setPendingPhoto(null)
                                navController.navigateUp()
                            },
                            onCancelClicked = { navController.navigateUp() }
                        )
                    }

                    composable(route = RecipeScreen.ShoppingList.name) {
                        ShoppingListScreen(
                            items = shoppingItems,
                            onAddItem = { viewModel.addShoppingItem(it) },
                            onToggleBought = { viewModel.toggleBought(it) },
                            onDeleteItem = { viewModel.deleteShoppingItem(it) },
                            onClearBought = { viewModel.clearBought() }
                        )
                    }

                    composable(route = RecipeScreen.Settings.name) {
                        SettingsScreen(
                            themeMode = uiState.themeMode,
                            onThemeChanged = { viewModel.setThemeMode(it) }
                        )
                    }

                    composable(route = RecipeScreen.Camera.name) {
                        CameraScreen(
                            onPhotoSaved = { path ->
                                viewModel.setPendingPhoto(path)
                                navController.navigateUp()
                            },
                            onCancelClicked = { navController.navigateUp() }
                        )
                    }

                    composable(route = RecipeScreen.CookingMode.name) {
                        val recipe = recipes.find { it.id == uiState.selectedRecipeId }
                        if (recipe != null) {
                            CookingModeScreen(
                                recipe = recipe,
                                onFinishClicked = { navController.navigateUp() }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Go to one of the three main screens without stacking copies
private fun navigateToTab(navController: NavHostController, screen: RecipeScreen) {
    navController.navigate(screen.name) {
        popUpTo(RecipeScreen.RecipeList.name)
        launchSingleTop = true
    }
}

// Icon and label for each main screen
private fun tabIcon(screen: RecipeScreen): ImageVector = when (screen) {
    RecipeScreen.ShoppingList -> Icons.Filled.ShoppingCart
    RecipeScreen.Settings -> Icons.Filled.Settings
    else -> Icons.AutoMirrored.Filled.List
}

private fun tabLabel(screen: RecipeScreen): String = when (screen) {
    RecipeScreen.ShoppingList -> "Shopping"
    RecipeScreen.Settings -> "Settings"
    else -> "Recipes"
}

/*
 * TOP APP BAR
 * Shows the screen title, and a back arrow when
 * there is a screen to go back to.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeAppBar(
    currentScreen: RecipeScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(currentScreen.title) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back"
                    )
                }
            }
        },
        modifier = modifier
    )
}

// Bottom bar (portrait)
@Composable
fun RecipeBottomBar(
    currentScreen: RecipeScreen,
    onTabSelected: (RecipeScreen) -> Unit
) {
    NavigationBar {
        topLevelScreens.forEach { screen ->
            NavigationBarItem(
                selected = currentScreen == screen,
                onClick = { onTabSelected(screen) },
                icon = { Icon(tabIcon(screen), contentDescription = null) },
                label = { Text(tabLabel(screen)) }
            )
        }
    }
}

// Navigation rail (landscape)
@Composable
fun RecipeNavigationRail(
    currentScreen: RecipeScreen,
    onTabSelected: (RecipeScreen) -> Unit
) {
    NavigationRail {
        topLevelScreens.forEach { screen ->
            NavigationRailItem(
                selected = currentScreen == screen,
                onClick = { onTabSelected(screen) },
                icon = { Icon(tabIcon(screen), contentDescription = null) },
                label = { Text(tabLabel(screen)) }
            )
        }
    }
}
