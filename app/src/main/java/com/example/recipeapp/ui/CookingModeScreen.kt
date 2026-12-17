package com.example.recipeapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.recipeapp.data.Recipe
import com.example.recipeapp.data.stepList

/*
 * COOKING MODE SCREEN (Room: Read)
 *
 * Shows one step at a time in big text,
 * with big Previous and Next buttons for messy hands.
 * Sensors are added to this screen in Part 6.
 */
@Composable
fun CookingModeScreen(
    recipe: Recipe,
    onFinishClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 1. All the steps (fallback text if there are none)
    val steps = recipe.stepList().ifEmpty { listOf("No steps added for this recipe.") }

    // 2. Current step, kept when the phone rotates
    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    val isLastStep = currentStep == steps.lastIndex

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {

        // 3. Progress
        Text(
            text = "Step ${currentStep + 1} of ${steps.size}",
            style = MaterialTheme.typography.labelLarge
        )
        LinearProgressIndicator(
            progress = { (currentStep + 1f) / steps.size },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        // 4. The step text (scrolls if it is long or in landscape)
        Text(
            text = steps[currentStep],
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp)
        )

        // 5. Big buttons
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {

            OutlinedButton(
                onClick = { currentStep-- },
                enabled = currentStep > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
            ) {
                Text("Previous")
            }

            Button(
                onClick = {
                    if (isLastStep) onFinishClicked() else currentStep++
                },
                modifier = Modifier
                    .weight(1f)
                    .height(64.dp)
            ) {
                Text(if (isLastStep) "Finish" else "Next")
            }
        }
    }
}
