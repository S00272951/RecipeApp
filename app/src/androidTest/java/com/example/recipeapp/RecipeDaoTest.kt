package com.example.recipeapp

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.recipeapp.data.Recipe
import com.example.recipeapp.data.RecipeDao
import com.example.recipeapp.data.RecipeDatabase
import com.example.recipeapp.data.ShoppingDao
import com.example.recipeapp.data.ShoppingItem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/*
 * INSTRUMENTED ROOM TESTS (run on the emulator)
 *
 * Uses an in-memory database, so the real app data is
 * not touched and every test starts empty.
 * Checks Create, Read, Update and Delete for recipes,
 * and the "delete bought items" query used by WorkManager.
 */
@RunWith(AndroidJUnit4::class)
class RecipeDaoTest {

    private lateinit var database: RecipeDatabase
    private lateinit var recipeDao: RecipeDao
    private lateinit var shoppingDao: ShoppingDao

    // 1. Create a fresh in-memory database before each test
    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, RecipeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        recipeDao = database.recipeDao()
        shoppingDao = database.shoppingDao()
    }

    // 2. Close it after each test
    @After
    fun closeDatabase() {
        database.close()
    }

    @Test
    fun insertRecipe_canBeReadBack() {
        runBlocking {
            recipeDao.insert(Recipe(name = "Soup", minutes = 30, ingredients = "Water", steps = "Boil"))

            val recipes = recipeDao.getAllRecipes().first()

            assertEquals(1, recipes.size)
            assertEquals("Soup", recipes[0].name)
        }
    }

    @Test
    fun updateRecipe_changesTheName() {
        runBlocking {
            recipeDao.insert(Recipe(name = "Soup", minutes = 30, ingredients = "Water", steps = "Boil"))
            val saved = recipeDao.getAllRecipes().first()[0]

            recipeDao.update(saved.copy(name = "Tomato soup"))

            assertEquals("Tomato soup", recipeDao.getAllRecipes().first()[0].name)
        }
    }

    @Test
    fun deleteRecipe_removesIt() {
        runBlocking {
            recipeDao.insert(Recipe(name = "Soup", minutes = 30, ingredients = "Water", steps = "Boil"))
            val saved = recipeDao.getAllRecipes().first()[0]

            recipeDao.delete(saved)

            assertTrue(recipeDao.getAllRecipes().first().isEmpty())
        }
    }

    @Test
    fun deleteBought_onlyRemovesBoughtItems() {
        runBlocking {
            shoppingDao.insert(ShoppingItem(name = "Milk"))
            shoppingDao.insert(ShoppingItem(name = "Bread", isBought = true))

            val removed = shoppingDao.deleteBought()
            val left = shoppingDao.getAllItems().first()

            assertEquals(1, removed)
            assertEquals(1, left.size)
            assertEquals("Milk", left[0].name)
        }
    }
}
