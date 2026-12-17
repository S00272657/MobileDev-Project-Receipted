package com.example.receipted.ui.scan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import com.example.receipted.logic.SensorLogic
import java.io.File
import androidx.compose.material3.ButtonDefaults

val scanBackground = Color(0xFF141717)    // dark bar under the camera
private val warningText = Color(0xFFFFD27A)       // amber text for too dark
@Composable
fun ScanScreen(onPhotoUsed: (String) -> Unit) {
    val context = LocalContext.current

    // has the user already allowed the camera?
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    // shows androids allow camera popup; the users answer comes back in 'granted'
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
    }

    // ask straight away when the screen first opens, if we dont have permission yet
    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    if (hasPermission) {
        CameraContent(onPhotoUsed = onPhotoUsed)
    } else {
        PermissionDenied(onTryAgain = { permissionLauncher.launch(Manifest.permission.CAMERA) })
    }
}

// live camera, then the photo with retake / use photo
@Composable
private fun CameraContent(onPhotoUsed: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // path of the photo just taken, or null while the live camera is showing
    // rememberSaveable keeps it through rotation.
    var capturedPath by rememberSaveable { mutableStateOf<String?>(null) }

    // true if the device has no working camera
    var cameraError by remember { mutableStateOf(false) }

    // cameraX ready-made controller: runs the preview and takes pictures
    val cameraController = remember { LifecycleCameraController(context) }

    // latest readings from the light sensor and accelerometer
    val readings = rememberSensorReadings()

    // too dark means we have a light reading and it's below the limit
    val lightLevel = readings.lightLevel
    val tooDark = lightLevel != null && SensorLogic.isTooDark(lightLevel)

    // turn the torch on when it's too dark, off when it isn't
    LaunchedEffect(tooDark) {
        cameraController.enableTorch(tooDark)
    }

    // capture is allowed once the phone is steady, or straight away if there's no accelerometer
    val canCapture = !readings.hasAccelerometer || readings.isSteady


    // turn the camera on, tied to this screen's lifecycle (it switches off when you leave or the app goes to the background)
    // if the device has no working camera, show a message instead of crashing
    LaunchedEffect(Unit) {
        try {
            cameraController.bindToLifecycle(lifecycleOwner)
        } catch (e: Exception) {
            cameraError = true
        }
    }

    if (cameraError) {
        // --- no camera available ---
        Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
            Text(
                "Camera unavailable on this device.",
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val photoPath = capturedPath
    if (photoPath == null) {
        // --- live camera ---
        // portrait: camera on top, button underneath. landscape: camera on the left, button on the right
        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        val onCapture = { takePhoto(context, cameraController, onSaved = { path -> capturedPath = path }) }

        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize().background(scanBackground)) {
                CameraPreview(cameraController, readings, tooDark, Modifier.weight(1f).fillMaxHeight())
                CaptureControls(canCapture, onCapture, Modifier.width(200.dp).fillMaxHeight())
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().background(scanBackground)) {
                CameraPreview(cameraController, readings, tooDark, Modifier.weight(1f).fillMaxWidth())
                CaptureControls(canCapture, onCapture, Modifier.fillMaxWidth().height(170.dp))
            }
        }
    } else {
        // --- check the photo ---
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                model = File(photoPath),
                contentDescription = "Photo of the receipt",
                contentScale = ContentScale.Fit,
                modifier = Modifier.weight(1f).fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        File(photoPath).delete()     // throw this photo away
                        capturedPath = null          // back to the live camera
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),   // white so it shows on the dark background
                    modifier = Modifier.weight(1f)
                ) { Text("Retake") }
                Button(onClick = { onPhotoUsed(photoPath) }, modifier = Modifier.weight(1f)) {
                    Text("Use photo")
                }
            }
        }
    }
}

// shown if the user said no to the camera
@Composable
private fun PermissionDenied(onTryAgain: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Receipted needs the camera to photograph your receipts.",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Text(
            "If you chose \"Don't allow\" twice, Android stops asking. Turn it on in Settings > Apps > Receipted > Permissions.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f),     // soft white on the dark background
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )
        Button(onClick = { onTryAgain() }, modifier = Modifier.padding(top = 16.dp)) {
            Text("Try again")
        }
    }
}

// saves a photo into the apps own storage, in a "receipts" folder, and gives back its path
private fun takePhoto(context: Context, controller: LifecycleCameraController, onSaved: (String) -> Unit) {
    val folder = File(context.filesDir, "receipts")
    folder.mkdirs() // make the folder if it isn't there yet
    val file =
        File(folder, "receipt_${System.currentTimeMillis()}.jpg") // a unique name using the time

    val options = ImageCapture.OutputFileOptions.Builder(file).build()
    controller.takePicture(
        options,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                onSaved(file.absolutePath)
            }
            override fun onError(exception: ImageCaptureException) {
                Toast.makeText(context, "Couldn't take the photo, try again", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

// words for the light chip
private fun lightText(readings: SensorReadings, tooDark: Boolean): String {
    if (!readings.hasLightSensor) return "Light sensor not available"
    if (readings.lightLevel == null) return "Checking light…"
    if (tooDark) return "Too dark · torch on"
    return "Light OK"
}

// words for the motion chip
private fun steadyText(readings: SensorReadings): String {
    if (!readings.hasAccelerometer) return "Motion sensor not available"
    if (readings.isSteady) return "Steady"
    return "Hold steady"
}

// small dark pill shown on top of the camera
@Composable
private fun SensorChip(text: String, highlight: Boolean) {
    Surface(
        color = Color.Black.copy(alpha = 0.6f),
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = text,
            color = if (highlight) warningText else Color.White,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

// big round capture button, solid white when it can be pressed, see-through when locked
@Composable
private fun CaptureButton(enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(76.dp)
            .clip(CircleShape)
            .background(if (enabled) Color.White else Color.White.copy(alpha = 0.18f))
            .border(4.dp, Color.White.copy(alpha = 0.35f), CircleShape)
            .clickable(enabled = enabled) { onClick() }
            .semantics { contentDescription = if (enabled) "Capture" else "Capture, locked until the phone is steady" }
    )
}

// camera preview with the two sensor chips on top
@Composable
private fun CameraPreview(
    cameraController: LifecycleCameraController,
    readings: SensorReadings,
    tooDark: Boolean,
    modifier: Modifier
) {
    Box(modifier = modifier.clipToBounds()) {
        AndroidView(
            factory = { viewContext ->
                PreviewView(viewContext).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                    controller = cameraController
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SensorChip(text = lightText(readings, tooDark), highlight = tooDark)
            SensorChip(text = steadyText(readings), highlight = false)
        }
    }
}

// the round capture button with the hint underneath
@Composable
private fun CaptureControls(canCapture: Boolean, onCapture: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CaptureButton(enabled = canCapture, onClick = onCapture)
        Text(
            text = if (canCapture) "Tap to capture" else "Capture unlocks when the phone is steady",
            color = Color(0xFFC9D1D1),
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}