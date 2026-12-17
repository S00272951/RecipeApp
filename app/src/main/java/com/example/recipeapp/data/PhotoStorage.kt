package com.example.recipeapp.data

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream

/*
 * PHOTO STORAGE
 *
 * CameraX gives us the photo as a Bitmap in memory.
 * To keep it after the app closes, we save it as a JPEG
 * in the app's private folder and store the file path
 * in Room (Recipe.photoPath).
 *
 * The photo is made smaller first (max 1280 px) so it
 * does not use too much storage or memory.
 */
fun savePhoto(context: Context, bitmap: Bitmap): String {

    // 1. Make a "photos" folder inside the app's private storage
    val folder = File(context.filesDir, "photos")
    folder.mkdirs()

    // 2. Give the file a unique name
    val file = File(folder, "recipe_${System.currentTimeMillis()}.jpg")

    // 3. Scale the photo down if it is bigger than 1280 px
    val maxSide = maxOf(bitmap.width, bitmap.height)
    val smallBitmap = if (maxSide > 1280) {
        val scale = 1280f / maxSide
        Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).toInt(),
            (bitmap.height * scale).toInt(),
            true
        )
    } else {
        bitmap
    }

    // 4. Write the JPEG file
    FileOutputStream(file).use { output ->
        smallBitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)
    }

    // 5. Return the path so it can be saved in Room
    return file.absolutePath
}
