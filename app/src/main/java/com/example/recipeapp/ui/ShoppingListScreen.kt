package com.example.recipeapp.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.recipeapp.data.ShoppingItem

/*
 * SHOPPING LIST SCREEN (Room: full CRUD)
 *
 * Create: add an item with the text box
 * Read:   items are split into To buy and Bought
 * Update: tick the checkbox to mark as bought
 * Delete: bin icon, or clear all bought items
 */
@Composable
fun ShoppingListScreen(
    items: List<ShoppingItem>,
    onAddItem: (String) -> Unit,
    onToggleBought: (ShoppingItem) -> Unit,
    onDeleteItem: (ShoppingItem) -> Unit,
    onClearBought: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 1. Text typed into the "Add an item" box
    var newItem by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }

    // 2. Split the list in two
    val toBuy = items.filter { !it.isBought }
    val bought = items.filter { it.isBought }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {

        // 3. Add item row
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {

                OutlinedTextField(
                    value = newItem,
                    onValueChange = {
                        newItem = it
                        showError = false
                    },
                    label = { Text("Add an item") },
                    isError = showError,
                    supportingText = if (showError) {
                        { Text("Enter an item name") }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                FilledIconButton(
                    onClick = {
                        if (newItem.isBlank()) {
                            showError = true
                        } else {
                            onAddItem(newItem.trim())
                            newItem = ""
                        }
                    }
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add item")
                }
            }
        }

        // 4. Empty state
        if (items.isEmpty()) {
            item {
                Text(
                    text = "Your shopping list is empty. Add an item above, or add the ingredients from a recipe.",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(vertical = 24.dp)
                )
            }
        }

        // 5. Items still to buy
        if (toBuy.isNotEmpty()) {
            item { SectionTitle("To buy") }
            items(toBuy, key = { it.id }) { item ->
                ShoppingRow(item, onToggleBought, onDeleteItem)
            }
        }

        // 6. Items already bought
        if (bought.isNotEmpty()) {
            item { SectionTitle("Bought") }
            items(bought, key = { it.id }) { item ->
                ShoppingRow(item, onToggleBought, onDeleteItem)
            }
            item {
                OutlinedButton(
                    onClick = onClearBought,
                    modifier = Modifier.padding(vertical = 16.dp)
                ) {
                    Text("Clear bought items")
                }
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}

// One item with a checkbox and a delete button
@Composable
fun ShoppingRow(
    item: ShoppingItem,
    onToggleBought: (ShoppingItem) -> Unit,
    onDeleteItem: (ShoppingItem) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = item.isBought,
            onCheckedChange = { onToggleBought(item) }
        )
        Text(
            text = item.name,
            style = MaterialTheme.typography.bodyLarge,
            textDecoration = if (item.isBought) TextDecoration.LineThrough else TextDecoration.None,
            color = if (item.isBought) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurface
            },
            modifier = Modifier.weight(1f)
        )
        IconButton(onClick = { onDeleteItem(item) }) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete ${item.name}")
        }
    }
    HorizontalDivider()
}
