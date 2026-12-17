package com.example.recipeapp.data

/*
 * DATA SOURCE
 *
 * Sample data so the screens have something to show.
 * This is only used until Room is added in Part 2.
 */
object DataSource {

    val recipes = listOf(
        Recipe(
            id = 1,
            name = "Pasta carbonara",
            minutes = 20,
            ingredients = "200g pasta\n2 eggs\n50g cheese\n100g bacon",
            steps = "Boil the pasta\nFry the bacon\nMix the eggs and cheese in a bowl\nCombine everything off the heat and serve"
        ),
        Recipe(
            id = 2,
            name = "Pancakes",
            minutes = 15,
            ingredients = "100g flour\n2 eggs\n300ml milk\nButter for the pan",
            steps = "Whisk the flour, eggs and milk\nHeat a little butter in a pan\nCook each pancake for 1 minute per side"
        ),
        Recipe(
            id = 3,
            name = "Tomato soup",
            minutes = 30,
            ingredients = "6 tomatoes\n1 onion\n500ml stock",
            steps = "Chop the onion and tomatoes\nSoften the onion in a pot\nAdd the tomatoes and stock and simmer for 20 minutes\nBlend until smooth"
        )
    )

    val shoppingItems = listOf(
        ShoppingItem(id = 1, name = "Milk"),
        ShoppingItem(id = 2, name = "Bread", isBought = true)
    )
}
