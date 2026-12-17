package com.example.recipeapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.recipeapp.data.Recipe

/*
 * ADD / EDIT RECIPE SCREEN (Room: Create and Update)
 *
 * recipe == null  -> new recipe
 * recipe != null  -> edit that recipe
 *
 * photoPath is the photo to show (a new one from the
 * Camera screen, or the recipe's saved one).
 *
 * The form uses rememberSaveable so typed text
 * is kept when the phone is rotated.
 * Errors only show after the user presses Save.
 */
@Composable
fun AddEditRecipeScreen(
    recipe: Recipe?,
    photoPath: String?,
    onTakePhotoClicked: () -> Unit,
    onSaveClicked: (Recipe) -> Unit,
    onCancelClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 1. Form fields, filled in when editing
    var name by rememberSaveable { mutableStateOf(recipe?.name ?: "") }
    var minutes by rememberSaveable { mutableStateOf(recipe?.minutes?.toString() ?: "") }
    var ingredients by rememberSaveable { mutableStateOf(recipe?.ingredients ?: "") }
    var steps by rememberSaveable { mutableStateOf(recipe?.steps ?: "") }
    var showErrors by rememberSaveable { mutableStateOf(false) }

    // 2. Validation rules
    val nameError = name.isBlank()
    val minutesError = minutes.toIntOrNull() == null
    val ingredientsError = ingredients.isBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // 3. Photo of the dish (optional, uses CameraX)
        RecipePhoto(
            photoPath = photoPath,
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
        )
        OutlinedButton(
            onClick = onTakePhotoClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (photoPath == null) "Take photo" else "Retake photo")
        }

        // Recipe name (required)
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Recipe name") },
            isError = showErrors && nameError,
            supportingText = if (showErrors && nameError) {
                { Text("Name is required") }
            } else null,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // 4. Time in minutes (number only)
        OutlinedTextField(
            value = minutes,
            onValueChange = { minutes = it },
            label = { Text("Time (minutes)") },
            isError = showErrors && minutesError,
            supportingText = if (showErrors && minutesError) {
                { Text("Enter the time as a number") }
            } else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        // 5. Ingredients, one per line (at least one)
        OutlinedTextField(
            value = ingredients,
            onValueChange = { ingredients = it },
            label = { Text("Ingredients (one per line)") },
            isError = showErrors && ingredientsError,
            supportingText = if (showErrors && ingredientsError) {
                { Text("Add at least one ingredient") }
            } else null,
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        // 6. Steps, one per line
        OutlinedTextField(
            value = steps,
            onValueChange = { steps = it },
            label = { Text("Steps (one per line)") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        // 7. Cancel and Save
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

            OutlinedButton(
                onClick = onCancelClicked,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Cancel")
            }

            Button(
                onClick = {
                    if (nameError || minutesError || ingredientsError) {
                        showErrors = true
                    } else {
                        onSaveClicked(
                            Recipe(
                                id = recipe?.id ?: 0,
                                name = name.trim(),
                                minutes = minutes.toInt(),
                                ingredients = ingredients.trim(),
                                steps = steps.trim(),
                                photoPath = photoPath
                            )
                        )
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Save recipe")
            }
        }
    }
}
