package com.example.receipted.ui.recurring

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun RecurringScreen(onBack: () -> Unit) {
    Column {
        Text("Recurring")
        Button(onClick = onBack) { Text("Cancel") }
    }
}