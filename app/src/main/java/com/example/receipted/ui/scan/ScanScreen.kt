package com.example.receipted.ui.scan

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun ScanScreen(onPhotoUsed: () -> Unit) {
    Column {
        Text("Scan")
        Button(onClick = onPhotoUsed) { Text("Use photo") }
    }
}