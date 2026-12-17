package com.example.recipeapp

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.navigation.NavController
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/*
 * COMPOSE UI / NAVIGATION TESTS (run on the emulator)
 *
 * Same set-up as the Cupcake navigation tests:
 * TestNavHostController replaces the real NavController
 * so we can check which screen is showing.
 */
class RecipeNavigationTest {

    // 1. Create the test activity
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    // 2. Store the test controller
    private lateinit var navController: TestNavHostController

    // 3. Set up the app before each test
    @Before
    fun setupRecipeNavHost() {
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            RecipeApp(navController = navController)
        }
    }

    @Test
    fun recipeNavHost_verifyStartDestination() {
        navController.assertCurrentRouteName(RecipeScreen.Onboarding.name)
    }

    @Test
    fun recipeNavHost_clickGetStarted_navigatesToRecipeList() {
        composeTestRule.onNodeWithText("Get started").performClick()
        navController.assertCurrentRouteName(RecipeScreen.RecipeList.name)
    }

    @Test
    fun recipeNavHost_clickAdd_navigatesToAddRecipe() {
        composeTestRule.onNodeWithText("Get started").performClick()
        composeTestRule.onNodeWithContentDescription("Add recipe").performClick()
        navController.assertCurrentRouteName(RecipeScreen.AddEditRecipe.name)
    }

    @Test
    fun addRecipe_saveWithEmptyName_showsErrorAndStays() {
        composeTestRule.onNodeWithText("Get started").performClick()
        composeTestRule.onNodeWithContentDescription("Add recipe").performClick()

        composeTestRule.onNodeWithText("Save recipe").performScrollTo().performClick()

        composeTestRule.onNodeWithText("Name is required").assertExists()
        navController.assertCurrentRouteName(RecipeScreen.AddEditRecipe.name)
    }

    @Test
    fun recipeList_clickShoppingTab_navigatesToShoppingList() {
        composeTestRule.onNodeWithText("Get started").performClick()
        composeTestRule.onNodeWithText("Shopping").performClick()
        navController.assertCurrentRouteName(RecipeScreen.ShoppingList.name)
    }
}

// Helper: check the current screen in one line
fun NavController.assertCurrentRouteName(expectedRouteName: String) {
    assertEquals(expectedRouteName, currentBackStackEntry?.destination?.route)
}
