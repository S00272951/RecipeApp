package com.example.recipeapp.worker

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.recipeapp.data.RecipeDatabase

/*
 * CLEAR BOUGHT WORKER (WorkManager)
 *
 * Background task that deletes every shopping item
 * already ticked as bought.
 *
 * It runs:
 * 1. Once a day (scheduled in MainActivity), only when
 *    the battery is not low.
 * 2. Straight away when the user taps "Clear bought items".
 *
 * The number of removed items is sent back as output data
 * and written to Logcat (filter by "ClearBoughtWorker").
 */
class ClearBoughtWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {

            // 1. Get the Room database
            val database = RecipeDatabase.getDatabase(applicationContext)

            // 2. Delete all bought items
            val removed = database.shoppingDao().deleteBought()

            // 3. Show the result in Logcat
            Log.d(TAG, "Removed $removed bought items")

            // 4. Tell WorkManager it worked, and send back the count
            Result.success(workDataOf(KEY_REMOVED to removed))

        } catch (e: Exception) {

            // Something went wrong, WorkManager will try again later
            Log.e(TAG, "Cleanup failed", e)
            Result.retry()
        }
    }

    companion object {
        const val TAG = "ClearBoughtWorker"
        const val KEY_REMOVED = "removed"
        const val DAILY_WORK_NAME = "daily_clear_bought"
    }
}
