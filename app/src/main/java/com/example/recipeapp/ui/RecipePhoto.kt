package com.example.recipeapp.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale

/*
 * RECIPE PHOTO
 *
 * Shows the recipe photo if one was saved.
 * Otherwise shows a grey placeholder box.
 * Used on the recipe cards and the detail screen.
 */
@Composable
fun RecipePhoto(
    photoPath: String?,
    modifier: Modifier = Modifier
) {
    // 1. Load the photo from the file (only when the path changes)
    val bitmap = remember(photoPath) {
        if (photoPath != null) BitmapFactory.decodeFile(photoPath) else null
    }

    if (bitmap != null) {

        // 2. Show the saved photo
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Recipe photo",
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(MaterialTheme.shapes.medium)
        )

    } else {

        // 3. No photo yet, show a placeholder
        Box(
            modifier = modifier
                .clip(MaterialTheme.shapes.medium)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No photo",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
