package com.example.receipted.ui.scan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil3.compose.AsyncImage
import java.io.File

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
        Box(modifier = Modifier.fillMaxSize()) {
            AndroidView(
                factory = { viewContext ->
                    PreviewView(viewContext).apply {
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        controller = cameraController
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            Button(
                onClick = { takePhoto(context, cameraController, onSaved = { path -> capturedPath = path }) },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(32.dp)
            ) {
                Text("Capture")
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
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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