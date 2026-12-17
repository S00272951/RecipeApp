package com.example.recipeapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.recipeapp.worker.ClearBoughtWorker
import java.util.concurrent.TimeUnit

/*
 * MAIN ACTIVITY
 *
 * Starts the app and shows RecipeApp.
 * The theme is applied inside RecipeApp so the
 * Settings screen can switch between light and dark.
 *
 * Also schedules the daily WorkManager cleanup.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        scheduleDailyCleanup()

        setContent {
            RecipeApp()
        }
    }

    // Schedule ClearBoughtWorker to run once a day
    private fun scheduleDailyCleanup() {

        // 1. Only run when the battery is not low
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        // 2. Repeat every 1 day
        val request = PeriodicWorkRequestBuilder<ClearBoughtWorker>(1, TimeUnit.DAYS)
            .setConstraints(constraints)
            .build()

        // 3. KEEP = do not schedule it twice if it already exists
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            ClearBoughtWorker.DAILY_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }
}
