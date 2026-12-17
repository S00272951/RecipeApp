package com.example.recipeapp.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.example.recipeapp.data.Recipe
import com.example.recipeapp.data.ingredientList
import com.example.recipeapp.data.stepList

/*
 * RECIPE DETAIL SCREEN (Room: Read and Delete)
 *
 * Portrait: photo on top, details underneath.
 * Landscape: photo on the left, details on the right,
 * so the screen uses the extra width instead of stretching.
 */
@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    onEditClicked: () -> Unit,
    onDeleteConfirmed: () -> Unit,
    onAddToShoppingClicked: () -> Unit,
    onStartCookingClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 1. Is the delete dialog open? (saved across rotation)
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    // 2. Check the orientation
    val isLandscape =
        LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    if (isLandscape) {

        // 3a. Landscape layout: two columns
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RecipePhoto(
                photoPath = recipe.photoPath,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                RecipeInfo(recipe = recipe)
                RecipeActions(
                    onAddToShoppingClicked = onAddToShoppingClicked,
                    onStartCookingClicked = onStartCookingClicked,
                    onEditClicked = onEditClicked,
                    onDeleteClicked = { showDeleteDialog = true }
                )
            }
        }

    } else {

        // 3b. Portrait layout: one column
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            RecipePhoto(
                photoPath = recipe.photoPath,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            RecipeInfo(recipe = recipe)
            RecipeActions(
                onAddToShoppingClicked = onAddToShoppingClicked,
                onStartCookingClicked = onStartCookingClicked,
                onEditClicked = onEditClicked,
                onDeleteClicked = { showDeleteDialog = true }
            )
        }
    }

    // 4. Ask before deleting
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete recipe?") },
            text = { Text("${recipe.name} will be removed for good.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteConfirmed()
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Name, time, ingredients and steps
@Composable
fun RecipeInfo(
    recipe: Recipe,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {

        Text(
            text = recipe.name,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "${recipe.minutes} min",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Ingredients",
            style = MaterialTheme.typography.titleMedium
        )
        recipe.ingredientList().forEach { ingredient ->
            Text(
                text = "- $ingredient",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Steps",
            style = MaterialTheme.typography.titleMedium
        )
        recipe.stepList().forEachIndexed { index, step ->
            Text(
                text = "${index + 1}. $step",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// The buttons under the recipe
@Composable
fun RecipeActions(
    onAddToShoppingClicked: () -> Unit,
    onStartCookingClicked: () -> Unit,
    onEditClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Button(
            onClick = onAddToShoppingClicked,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Add to shopping list")
        }

        OutlinedButton(
            onClick = onStartCookingClicked,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Start cooking")
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            OutlinedButton(
                onClick = onEditClicked,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Edit")
            }

            OutlinedButton(
                onClick = onDeleteClicked,
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Delete")
            }
        }
    }
}
