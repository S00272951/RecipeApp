package com.example.recipeapp.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.recipeapp.data.Recipe
import com.example.recipeapp.data.stepList

/*
 * COOKING MODE SCREEN (Room: Read + 2 Android sensors)
 *
 * Shows one step at a time in big text,
 * with big Previous and Next buttons for messy hands.
 *
 * SENSORS:
 * 1. Light sensor (lux)
 *    In a dim kitchen (below 10 lux) the screen switches
 *    to dark colours so it is easier to read.
 *
 * 2. Proximity sensor
 *    Wave a hand over the phone to go to the next step,
 *    so the user does not have to touch the screen.
 *
 * Listeners are registered when the screen opens and
 * unregistered when it closes (DisposableEffect).
 * If a sensor is missing, the screen still works with
 * the buttons and shows "not available".
 */

// Below this many lux the kitchen counts as dim
private const val DIM_LIGHT_LUX = 10f

@Composable
fun CookingModeScreen(
    recipe: Recipe,
    onFinishClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // 1. All the steps (fallback text if there are none)
    val steps = recipe.stepList().ifEmpty { listOf("No steps added for this recipe.") }

    // 2. Current step, kept when the phone rotates
    var currentStep by rememberSaveable { mutableIntStateOf(0) }
    val isLastStep = currentStep == steps.lastIndex

    // Latest last-step index for the sensor listener
    val lastIndex by rememberUpdatedState(steps.lastIndex)

    // 3. Get Android's SensorManager and the two sensors
    val manager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val lightSensor = remember { manager.getDefaultSensor(Sensor.TYPE_LIGHT) }
    val proximitySensor = remember { manager.getDefaultSensor(Sensor.TYPE_PROXIMITY) }

    // 4. Store the latest sensor readings
    var lightLevel by remember { mutableStateOf<Float?>(null) }
    var isNear by remember { mutableStateOf(false) }

    // 5. Set up the sensor listeners
    DisposableEffect(Unit) {

        val listener = object : SensorEventListener {

            // Called when a sensor reports new data
            override fun onSensorChanged(event: SensorEvent) {

                when (event.sensor.type) {

                    // Light reading in lux
                    Sensor.TYPE_LIGHT -> {
                        lightLevel = event.values[0]
                    }

                    // Proximity: "near" when below the sensor's max range
                    Sensor.TYPE_PROXIMITY -> {
                        val nowNear = event.values[0] < event.sensor.maximumRange

                        // Hand just moved over the phone -> next step
                        if (nowNear && !isNear && currentStep < lastIndex) {
                            currentStep++
                        }
                        isNear = nowNear
                    }
                }
            }

            // Required by the interface. Not used here.
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        // Register the light sensor (if the device has one)
        lightSensor?.let {
            manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        // Register the proximity sensor (if the device has one)
        proximitySensor?.let {
            manager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        // 6. Stop listening when the screen is closed
        onDispose {
            manager.unregisterListener(listener)
        }
    }

    // 7. Dim kitchen -> use dark colours for this screen
    val isDim = lightLevel?.let { it < DIM_LIGHT_LUX } ?: false
    val colors = if (isDim) darkColorScheme() else MaterialTheme.colorScheme

    MaterialTheme(colorScheme = colors) {
        Surface(modifier = modifier.fillMaxSize()) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {

                // 8. Progress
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

                // 9. The step text (scrolls if it is long or in landscape)
                Text(
                    text = steps[currentStep],
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 16.dp)
                )

                // 10. Live sensor status
                Text(
                    text = if (lightSensor == null) {
                        "Light sensor: not available"
                    } else {
                        "Light: ${lightLevel?.toInt() ?: "-"} lux" +
                            if (isDim) " (dim, dark mode on)" else ""
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = if (proximitySensor == null) {
                        "Proximity sensor: not available, use the buttons"
                    } else {
                        "Wave over the phone to go to the next step"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // 11. Big buttons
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
    }
}
