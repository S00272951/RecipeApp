package com.example.recipeapp.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.recipeapp.data.savePhoto

/*
 * CAMERA SCREEN (CameraX)
 *
 * 1. Checks the device has a camera
 * 2. Asks for camera permission
 * 3. Shows a live CameraX preview
 * 4. Takes a photo and fixes its rotation
 * 5. Saves it to a file and shows it on screen
 * 6. "Use photo" sends the file path back to Add / Edit recipe
 *
 * The camera is tied to this screen's lifecycle, so it
 * turns off when the user leaves the screen.
 */
@Composable
fun CameraScreen(
    onPhotoSaved: (String) -> Unit,
    onCancelClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // 1. Does this device have a camera?
    val hasCamera = remember {
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
    }

    // 2. Check camera permission
    var allowed by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    // 3. Path of the photo just taken (kept when the phone rotates)
    var photoPath by rememberSaveable { mutableStateOf<String?>(null) }

    var message by remember { mutableStateOf("") }

    // 4. Create CameraX controller
    val camera = remember { LifecycleCameraController(context) }

    // 5. Request camera permission
    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        allowed = granted
        if (!granted) {
            message = "Camera permission denied"
        }
    }

    // 6. Connect CameraX to this screen's lifecycle
    LaunchedEffect(allowed) {
        if (allowed && hasCamera) {
            try {
                camera.bindToLifecycle(lifecycleOwner)
            } catch (e: Exception) {
                message = "Camera unavailable"
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {

        when {

            // 7a. No camera on this device
            !hasCamera -> {
                CameraMessage(
                    text = "This device has no camera. You can still save the recipe without a photo.",
                    onCancelClicked = onCancelClicked
                )
            }

            // 7b. Permission not given yet
            !allowed -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Allow the camera to take a photo of your dish.",
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { permission.launch(Manifest.permission.CAMERA) }) {
                        Text("Allow camera")
                    }
                    TextButton(onClick = onCancelClicked) {
                        Text("Cancel")
                    }
                    if (message.isNotEmpty()) {
                        Text(message, color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            // 7c. Photo taken: show it with Retake / Use photo
            photoPath != null -> {
                RecipePhoto(
                    photoPath = photoPath,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                        .padding(bottom = 80.dp)
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = { photoPath = null },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Retake")
                    }
                    Button(
                        onClick = { photoPath?.let { onPhotoSaved(it) } },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Use photo")
                    }
                }
            }

            // 7d. Live CameraX preview
            else -> {
                AndroidView(
                    factory = { ctx ->
                        PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            controller = camera
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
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
                            message = ""

                            // 8. Capture photograph
                            camera.takePicture(
                                ContextCompat.getMainExecutor(context),
                                object : ImageCapture.OnImageCapturedCallback() {

                                    override fun onCaptureSuccess(image: ImageProxy) {
                                        try {
                                            // 9. Convert image to Bitmap
                                            val bitmap = image.toBitmap()

                                            // Correct image rotation
                                            val rotation = image.imageInfo.rotationDegrees
                                            val matrix = Matrix().apply {
                                                postRotate(rotation.toFloat())
                                            }
                                            val rotated = Bitmap.createBitmap(
                                                bitmap, 0, 0,
                                                bitmap.width, bitmap.height,
                                                matrix, true
                                            )

                                            // 10. Save to a file and show it
                                            photoPath = savePhoto(context, rotated)

                                        } catch (e: Exception) {
                                            message = "Could not save the photo"
                                        } finally {
                                            // 11. Release image resources
                                            image.close()
                                        }
                                    }

                                    // Handle capture errors
                                    override fun onError(exception: ImageCaptureException) {
                                        message = "Photo capture failed"
                                    }
                                }
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("Take photo")
                    }
                }
            }
        }

        // Status / error messages at the top
        if (message.isNotEmpty() && allowed) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
            ) {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}

// Message shown when the camera cannot be used
@Composable
fun CameraMessage(
    text: String,
    onCancelClicked: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = text, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onCancelClicked) {
            Text("Go back")
        }
    }
}
