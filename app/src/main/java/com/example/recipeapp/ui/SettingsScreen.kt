package com.example.recipeapp.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

/*
 * SETTINGS SCREEN
 *
 * Lets the user pick Light, Dark or System theme.
 * The choice is held in the ViewModel and applied
 * to the whole app in RecipeApp.kt.
 */
@Composable
fun SettingsScreen(
    themeMode: String,
    onThemeChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val themeOptions = listOf("System", "Light", "Dark")

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        // 1. Theme choice
        Text(
            text = "Theme",
            style = MaterialTheme.typography.titleMedium
        )

        themeOptions.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = themeMode == option,
                        onClick = { onThemeChanged(option) },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = themeMode == option,
                    onClick = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(option)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        // 2. Background cleanup (WorkManager)
        Text(
            text = "Shopping list",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Bought items are cleared automatically once a day, when the battery is not low.",
            style = MaterialTheme.typography.bodyMedium
        )

        HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

        // 3. About
        Text(
            text = "About",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Recipe App, version 1.0",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
